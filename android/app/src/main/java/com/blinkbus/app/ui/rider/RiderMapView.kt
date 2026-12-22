package com.blinkbus.app.ui.rider

import android.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.blinkbus.app.data.model.FilteredVehicle
import com.blinkbus.app.data.model.MatchedVehicle
import com.blinkbus.app.data.model.RouteInfo
import com.blinkbus.app.data.model.StopInfo
import com.blinkbus.app.ui.common.MapStyles
import kotlinx.coroutines.delay
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression.eq
import org.maplibre.android.style.expressions.Expression.get
import org.maplibre.android.style.expressions.Expression.literal
import org.maplibre.android.style.expressions.Expression.switchCase
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory.circleColor
import org.maplibre.android.style.layers.PropertyFactory.circleOpacity
import org.maplibre.android.style.layers.PropertyFactory.circleRadius
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeColor
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeWidth
import org.maplibre.android.style.layers.PropertyFactory.lineCap
import org.maplibre.android.style.layers.PropertyFactory.lineColor
import org.maplibre.android.style.layers.PropertyFactory.lineJoin
import org.maplibre.android.style.layers.PropertyFactory.lineOpacity
import org.maplibre.android.style.layers.PropertyFactory.lineWidth
import org.maplibre.android.style.layers.PropertyFactory.textAllowOverlap
import org.maplibre.android.style.layers.PropertyFactory.textColor
import org.maplibre.android.style.layers.PropertyFactory.textField
import org.maplibre.android.style.layers.PropertyFactory.textFont
import org.maplibre.android.style.layers.PropertyFactory.textHaloColor
import org.maplibre.android.style.layers.PropertyFactory.textHaloWidth
import org.maplibre.android.style.layers.PropertyFactory.textOffset
import org.maplibre.android.style.layers.PropertyFactory.textSize
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point

private const val SRC_ROUTES = "rider-routes-src"
private const val LYR_ROUTES = "rider-routes-line"

private const val SRC_STOPS = "rider-stops-src"
private const val LYR_STOPS = "rider-stops-circle"
private const val LYR_STOP_LABELS = "rider-stops-label"

private const val SRC_MATCHED = "rider-matched-src"
private const val LYR_MATCHED = "rider-matched-circle"
private const val LYR_MATCHED_LABELS = "rider-matched-label"

private const val SRC_FILTERED = "rider-filtered-src"
private const val LYR_FILTERED = "rider-filtered-circle"
private const val LYR_FILTERED_LABELS = "rider-filtered-label"

private data class LerpPoint(
    val startLat: Double,
    val startLng: Double,
    val targetLat: Double,
    val targetLng: Double,
    val startMs: Long,
    val curLat: Double,
    val curLng: Double
)

@Composable
fun RiderMapView(
    routes: List<RouteInfo>,
    stops: List<StopInfo>,
    selectedPickupStopId: String,
    selectedDropStopId: String,
    matchedVehicles: List<MatchedVehicle>,
    filteredVehicles: List<FilteredVehicle>,
    showFiltered: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        MapView(context).apply {
            onCreate(null)
        }
    }
    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var styleReady by remember { mutableStateOf(false) }

    // Smooth ~1.0s coordinate interpolation state for matched & filtered vehicles
    val interpMap = remember { mutableMapOf<String, LerpPoint>() }
    val latestMatched by rememberUpdatedState(matchedVehicles)
    val latestFiltered by rememberUpdatedState(filteredVehicles)
    val latestShowFiltered by rememberUpdatedState(showFiltered)

    DisposableEffect(lifecycleOwner, mapView) {
        var destroyed = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> {
                    if (!destroyed) {
                        destroyed = true
                        mapView.onDestroy()
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (!destroyed) {
                destroyed = true
                mapView.onPause()
                mapView.onStop()
                mapView.onDestroy()
            }
        }
    }

    // Recompute interpolation targets when vehicle lists update
    LaunchedEffect(matchedVehicles, filteredVehicles) {
        val now = System.currentTimeMillis()
        val seenIds = mutableSetOf<String>()
        matchedVehicles.forEach { v ->
            seenIds.add(v.tripId)
            val prev = interpMap[v.tripId]
            if (prev == null) {
                interpMap[v.tripId] = LerpPoint(v.lat, v.lng, v.lat, v.lng, now, v.lat, v.lng)
            } else if (prev.targetLat != v.lat || prev.targetLng != v.lng) {
                interpMap[v.tripId] = LerpPoint(prev.curLat, prev.curLng, v.lat, v.lng, now, prev.curLat, prev.curLng)
            }
        }
        filteredVehicles.forEach { f ->
            seenIds.add(f.tripId)
            val prev = interpMap[f.tripId]
            if (prev == null) {
                interpMap[f.tripId] = LerpPoint(f.lat, f.lng, f.lat, f.lng, now, f.lat, f.lng)
            } else if (prev.targetLat != f.lat || prev.targetLng != f.lng) {
                interpMap[f.tripId] = LerpPoint(prev.curLat, prev.curLng, f.lat, f.lng, now, prev.curLat, prev.curLng)
            }
        }
        interpMap.keys.retainAll(seenIds)
    }

    // Update routes and stops when data or selection changes
    LaunchedEffect(styleReady, routes, stops, selectedPickupStopId, selectedDropStopId) {
        val style = mapLibreMap?.style ?: return@LaunchedEffect
        if (!styleReady) return@LaunchedEffect
        updateRoutesSource(style, routes, selectedPickupStopId, selectedDropStopId)
        updateStopsSource(style, stops, selectedPickupStopId, selectedDropStopId)
    }

    // Smooth animation loop updating vehicle GeoJsonSources
    LaunchedEffect(styleReady) {
        if (!styleReady) return@LaunchedEffect
        val durationMs = 1100.0
        while (true) {
            val style = mapLibreMap?.style
            if (style != null) {
                val now = System.currentTimeMillis()
                interpMap.replaceAll { _, lp ->
                    val t = ((now - lp.startMs) / durationMs).coerceIn(0.0, 1.0)
                    val curLat = lp.startLat + (lp.targetLat - lp.startLat) * t
                    val curLng = lp.startLng + (lp.targetLng - lp.startLng) * t
                    lp.copy(curLat = curLat, curLng = curLng)
                }
                updateMatchedSource(style, latestMatched, interpMap)
                updateFilteredSource(
                    style,
                    if (latestShowFiltered) latestFiltered else emptyList(),
                    interpMap
                )
            }
            delay(100L)
        }
    }

    AndroidView(
        factory = {
            mapView.apply {
                getMapAsync { map ->
                    mapLibreMap = map
                    map.cameraPosition = CameraPosition.Builder()
                        .target(LatLng(MapStyles.DEFAULT_LAT, MapStyles.DEFAULT_LNG))
                        .zoom(MapStyles.DEFAULT_ZOOM)
                        .build()
                    map.setStyle(MapStyles.LIBERTY) { style ->
                        ensureSourcesAndLayers(style)
                        updateRoutesSource(style, routes, selectedPickupStopId, selectedDropStopId)
                        updateStopsSource(style, stops, selectedPickupStopId, selectedDropStopId)
                        styleReady = true
                    }
                }
            }
        },
        modifier = modifier
    )
}

private fun ensureSourcesAndLayers(style: Style) {
    if (style.getSource(SRC_ROUTES) == null) {
        style.addSource(GeoJsonSource(SRC_ROUTES))
    }
    if (style.getLayer(LYR_ROUTES) == null) {
        style.addLayer(
            LineLayer(LYR_ROUTES, SRC_ROUTES).withProperties(
                lineCap(Property.LINE_CAP_ROUND),
                lineJoin(Property.LINE_JOIN_ROUND),
                lineWidth(switchCase(eq(get("selected"), literal(1)), literal(5f), literal(2.5f))),
                lineColor(switchCase(eq(get("selected"), literal(1)), literal("#0B3D91"), literal("#94A3B8"))),
                lineOpacity(switchCase(eq(get("selected"), literal(1)), literal(0.9f), literal(0.45f)))
            )
        )
    }

    if (style.getSource(SRC_STOPS) == null) {
        style.addSource(GeoJsonSource(SRC_STOPS))
    }
    if (style.getLayer(LYR_STOPS) == null) {
        style.addLayer(
            CircleLayer(LYR_STOPS, SRC_STOPS).withProperties(
                circleRadius(
                    switchCase(
                        eq(get("role"), literal("pickup")), literal(8f),
                        eq(get("role"), literal("drop")), literal(8f),
                        literal(5f)
                    )
                ),
                circleColor(Color.WHITE),
                circleStrokeWidth(3f),
                circleStrokeColor(
                    switchCase(
                        eq(get("role"), literal("pickup")), literal("#0E9F6E"),
                        eq(get("role"), literal("drop")), literal("#0B3D91"),
                        literal("#64748B")
                    )
                )
            )
        )
    }
    if (style.getLayer(LYR_STOP_LABELS) == null) {
        style.addLayer(
            SymbolLayer(LYR_STOP_LABELS, SRC_STOPS).withProperties(
                textField(get("name")),
                textFont(arrayOf("Noto Sans Regular")),
                textSize(11f),
                textOffset(arrayOf(0f, 1.4f)),
                textColor(Color.parseColor("#0F172A")),
                textHaloColor(Color.WHITE),
                textHaloWidth(1.5f)
            )
        )
    }

    if (style.getSource(SRC_FILTERED) == null) {
        style.addSource(GeoJsonSource(SRC_FILTERED))
    }
    if (style.getLayer(LYR_FILTERED) == null) {
        style.addLayer(
            CircleLayer(LYR_FILTERED, SRC_FILTERED).withProperties(
                circleRadius(9f),
                circleColor("#64748B"),
                circleOpacity(0.42f),
                circleStrokeWidth(2f),
                circleStrokeColor("#E2E8F0")
            )
        )
    }
    if (style.getLayer(LYR_FILTERED_LABELS) == null) {
        style.addLayer(
            SymbolLayer(LYR_FILTERED_LABELS, SRC_FILTERED).withProperties(
                textField(get("label")),
                textFont(arrayOf("Noto Sans Regular")),
                textSize(10f),
                textOffset(arrayOf(0f, -1.5f)),
                textColor("#475569"),
                textHaloColor(Color.WHITE),
                textHaloWidth(1.2f)
            )
        )
    }

    if (style.getSource(SRC_MATCHED) == null) {
        style.addSource(GeoJsonSource(SRC_MATCHED))
    }
    if (style.getLayer(LYR_MATCHED) == null) {
        style.addLayer(
            CircleLayer(LYR_MATCHED, SRC_MATCHED).withProperties(
                circleRadius(11f),
                circleColor(
                    switchCase(
                        eq(get("freshness"), literal("delayed")), literal("#D97706"),
                        literal("#0E9F6E")
                    )
                ),
                circleOpacity(
                    switchCase(
                        eq(get("freshness"), literal("delayed")), literal(0.65f),
                        literal(1.0f)
                    )
                ),
                circleStrokeWidth(2.5f),
                circleStrokeColor(Color.WHITE)
            )
        )
    }
    if (style.getLayer(LYR_MATCHED_LABELS) == null) {
        style.addLayer(
            SymbolLayer(LYR_MATCHED_LABELS, SRC_MATCHED).withProperties(
                textField(get("label")),
                textFont(arrayOf("Noto Sans Regular")),
                textSize(11f),
                textOffset(arrayOf(0f, -1.6f)),
                textColor("#0F172A"),
                textHaloColor(Color.WHITE),
                textHaloWidth(1.6f),
                textAllowOverlap(true)
            )
        )
    }
}

private fun updateRoutesSource(
    style: Style,
    routes: List<RouteInfo>,
    pickupId: String,
    dropId: String
) {
    val features = routes.mapNotNull { route ->
        if (route.polyline.size < 2) return@mapNotNull null
        val stopIds = route.stops.map { it.stopId }
        val pIdx = stopIds.indexOf(pickupId)
        val dIdx = stopIds.indexOf(dropId)
        val isSelected = pIdx >= 0 && dIdx >= 0 && pIdx < dIdx
        val pts = route.polyline.mapNotNull { pair ->
            if (pair.size >= 2) Point.fromLngLat(pair[1], pair[0]) else null
        }
        Feature.fromGeometry(LineString.fromLngLats(pts)).apply {
            addNumberProperty("selected", if (isSelected) 1 else 0)
        }
    }
    style.getSourceAs<GeoJsonSource>(SRC_ROUTES)?.setGeoJson(FeatureCollection.fromFeatures(features))
}

private fun updateStopsSource(
    style: Style,
    stops: List<StopInfo>,
    pickupId: String,
    dropId: String
) {
    val features = stops.map { stop ->
        val role = when (stop.stopId) {
            pickupId -> "pickup"
            dropId -> "drop"
            else -> "other"
        }
        Feature.fromGeometry(Point.fromLngLat(stop.lng, stop.lat)).apply {
            addStringProperty("name", stop.name)
            addStringProperty("role", role)
        }
    }
    style.getSourceAs<GeoJsonSource>(SRC_STOPS)?.setGeoJson(FeatureCollection.fromFeatures(features))
}

private fun updateMatchedSource(
    style: Style,
    vehicles: List<MatchedVehicle>,
    interp: Map<String, LerpPoint>
) {
    val features = vehicles.map { v ->
        val pos = interp[v.tripId]
        val lat = pos?.curLat ?: v.lat
        val lng = pos?.curLng ?: v.lng
        val shortCode = v.vehicleCode.takeLast(4)
        val tag = if (v.vehicleType == "cab") "CAB" else "BUS"
        Feature.fromGeometry(Point.fromLngLat(lng, lat)).apply {
            addStringProperty("freshness", v.freshness)
            addStringProperty("label", "$tag $shortCode")
        }
    }
    style.getSourceAs<GeoJsonSource>(SRC_MATCHED)?.setGeoJson(FeatureCollection.fromFeatures(features))
}

private fun updateFilteredSource(
    style: Style,
    vehicles: List<FilteredVehicle>,
    interp: Map<String, LerpPoint>
) {
    val features = vehicles.map { f ->
        val pos = interp[f.tripId]
        val lat = pos?.curLat ?: f.lat
        val lng = pos?.curLng ?: f.lng
        Feature.fromGeometry(Point.fromLngLat(lng, lat)).apply {
            addStringProperty("label", "${f.vehicleCode.takeLast(4)} (${f.filterReason})")
        }
    }
    style.getSourceAs<GeoJsonSource>(SRC_FILTERED)?.setGeoJson(FeatureCollection.fromFeatures(features))
}

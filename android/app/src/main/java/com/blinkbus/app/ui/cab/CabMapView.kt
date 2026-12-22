package com.blinkbus.app.ui.cab

import android.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.blinkbus.app.data.model.ClusterItem
import com.blinkbus.app.data.model.RouteInfo
import com.blinkbus.app.service.location.LocationSnapshot
import com.blinkbus.app.ui.common.MapStyles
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

private const val SRC_ROUTE = "cab-route-src"
private const val LYR_ROUTE = "cab-route-line"

private const val SRC_CAB = "cab-pos-src"
private const val LYR_CAB = "cab-pos-circle"

private const val SRC_CLUSTERS = "cab-clusters-src"
private const val LYR_CLUSTER_RING = "cab-cluster-focus-ring"
private const val LYR_CLUSTERS = "cab-clusters-circle"
private const val LYR_CLUSTER_COUNT = "cab-clusters-count"
private const val LYR_CLUSTER_LABEL = "cab-clusters-label"

@Composable
fun CabMapView(
    activeRoute: RouteInfo?,
    cabLocation: LocationSnapshot?,
    clusters: List<ClusterItem>,
    focusedClusterId: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapView = remember { MapView(context).apply { onCreate(null) } }
    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var styleReady by remember { mutableStateOf(false) }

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

    LaunchedEffect(styleReady, activeRoute) {
        val style = mapLibreMap?.style ?: return@LaunchedEffect
        if (!styleReady) return@LaunchedEffect
        val features = activeRoute?.polyline?.takeIf { it.size >= 2 }?.let { poly ->
            val pts = poly.mapNotNull { if (it.size >= 2) Point.fromLngLat(it[1], it[0]) else null }
            listOf(Feature.fromGeometry(LineString.fromLngLats(pts)))
        }.orEmpty()
        style.getSourceAs<GeoJsonSource>(SRC_ROUTE)?.setGeoJson(FeatureCollection.fromFeatures(features))
    }

    LaunchedEffect(styleReady, cabLocation) {
        val style = mapLibreMap?.style ?: return@LaunchedEffect
        if (!styleReady) return@LaunchedEffect
        val features = cabLocation?.let {
            listOf(Feature.fromGeometry(Point.fromLngLat(it.lng, it.lat)))
        }.orEmpty()
        style.getSourceAs<GeoJsonSource>(SRC_CAB)?.setGeoJson(FeatureCollection.fromFeatures(features))
    }

    LaunchedEffect(styleReady, clusters, focusedClusterId) {
        val style = mapLibreMap?.style ?: return@LaunchedEffect
        if (!styleReady) return@LaunchedEffect
        val features = clusters.map { c ->
            Feature.fromGeometry(Point.fromLngLat(c.lng, c.lat)).apply {
                addStringProperty("count", c.waitingCount.toString())
                addStringProperty("label", "${c.stopName} · ${"%.1f".format(c.distanceAheadKm)} km")
                addNumberProperty("focused", if (c.clusterId == focusedClusterId) 1 else 0)
            }
        }
        style.getSourceAs<GeoJsonSource>(SRC_CLUSTERS)?.setGeoJson(FeatureCollection.fromFeatures(features))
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
                    map.setStyle(MapStyles.DARK) { style ->
                        ensureCabLayers(style)
                        styleReady = true
                    }
                }
            }
        },
        modifier = modifier
    )
}

private fun ensureCabLayers(style: Style) {
    if (style.getSource(SRC_ROUTE) == null) style.addSource(GeoJsonSource(SRC_ROUTE))
    if (style.getLayer(LYR_ROUTE) == null) {
        style.addLayer(
            LineLayer(LYR_ROUTE, SRC_ROUTE).withProperties(
                lineCap(Property.LINE_CAP_ROUND),
                lineJoin(Property.LINE_JOIN_ROUND),
                lineWidth(5f),
                lineColor("#38BDF8")
            )
        )
    }

    if (style.getSource(SRC_CLUSTERS) == null) style.addSource(GeoJsonSource(SRC_CLUSTERS))
    if (style.getLayer(LYR_CLUSTER_RING) == null) {
        style.addLayer(
            CircleLayer(LYR_CLUSTER_RING, SRC_CLUSTERS).withProperties(
                circleRadius(switchCase(eq(get("focused"), literal(1)), literal(28f), literal(0f))),
                circleColor("#F8FAFC"),
                circleOpacity(0.28f),
                circleStrokeWidth(switchCase(eq(get("focused"), literal(1)), literal(3f), literal(0f))),
                circleStrokeColor("#F8FAFC")
            )
        )
    }
    if (style.getLayer(LYR_CLUSTERS) == null) {
        style.addLayer(
            CircleLayer(LYR_CLUSTERS, SRC_CLUSTERS).withProperties(
                circleRadius(20f),
                circleColor(switchCase(eq(get("focused"), literal(1)), literal("#D97706"), literal("#0E9F6E"))),
                circleStrokeWidth(3f),
                circleStrokeColor("#FFFFFF")
            )
        )
    }
    if (style.getLayer(LYR_CLUSTER_COUNT) == null) {
        style.addLayer(
            SymbolLayer(LYR_CLUSTER_COUNT, SRC_CLUSTERS).withProperties(
                textField(get("count")),
                textFont(arrayOf("Noto Sans Regular")),
                textSize(16f),
                textColor(Color.WHITE),
                textAllowOverlap(true)
            )
        )
    }
    if (style.getLayer(LYR_CLUSTER_LABEL) == null) {
        style.addLayer(
            SymbolLayer(LYR_CLUSTER_LABEL, SRC_CLUSTERS).withProperties(
                textField(get("label")),
                textFont(arrayOf("Noto Sans Regular")),
                textSize(12f),
                textOffset(arrayOf(0f, 2.3f)),
                textColor("#F8FAFC"),
                textHaloColor("#0F172A"),
                textHaloWidth(2f),
                textAllowOverlap(true)
            )
        )
    }

    if (style.getSource(SRC_CAB) == null) style.addSource(GeoJsonSource(SRC_CAB))
    if (style.getLayer(LYR_CAB) == null) {
        style.addLayer(
            CircleLayer(LYR_CAB, SRC_CAB).withProperties(
                circleRadius(12f),
                circleColor("#0E9F6E"),
                circleStrokeWidth(3f),
                circleStrokeColor("#FFFFFF")
            )
        )
    }
}

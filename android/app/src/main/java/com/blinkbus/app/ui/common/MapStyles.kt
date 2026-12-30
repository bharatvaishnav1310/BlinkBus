package com.blinkbus.app.ui.common

object MapStyles {
    const val LIBERTY = "https://tiles.openfreemap.org/styles/liberty"
    const val DARK = "https://tiles.openfreemap.org/styles/dark"

    // Latest Esri World Imagery satellite base + crisp HD OpenFreeMap GPU vector roads, highway shields, and place labels
    const val SATELLITE_JSON = """
        {
          "version": 8,
          "glyphs": "https://tiles.openfreemap.org/fonts/{fontstack}/{range}.pbf",
          "sprite": "https://tiles.openfreemap.org/sprites/ofm_f384/ofm",
          "sources": {
            "esri-satellite": {
              "type": "raster",
              "tiles": [
                "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"
              ],
              "tileSize": 256,
              "maxzoom": 17
            },
            "openmaptiles": {
              "type": "vector",
              "url": "https://tiles.openfreemap.org/planet"
            }
          },
          "layers": [
            {
              "id": "esri-satellite-layer",
              "type": "raster",
              "source": "esri-satellite",
              "paint": {
                "raster-saturation": 0.08,
                "raster-contrast": 0.06
              }
            },
            {
              "id": "sat-roads-minor",
              "type": "line",
              "source": "openmaptiles",
              "source-layer": "transportation",
              "minzoom": 12,
              "filter": ["match", ["get", "class"], ["secondary", "tertiary", "minor", "service"], true, false],
              "layout": { "line-cap": "round", "line-join": "round" },
              "paint": {
                "line-color": "rgba(255,255,255,0.28)",
                "line-width": ["interpolate", ["linear"], ["zoom"], 12, 0.7, 16, 2.6]
              }
            },
            {
              "id": "sat-roads-major-casing",
              "type": "line",
              "source": "openmaptiles",
              "source-layer": "transportation",
              "minzoom": 7,
              "filter": ["match", ["get", "class"], ["motorway", "trunk", "primary"], true, false],
              "layout": { "line-cap": "round", "line-join": "round" },
              "paint": {
                "line-color": "rgba(0,0,0,0.45)",
                "line-width": ["interpolate", ["linear"], ["zoom"], 7, 1.8, 12, 4.0, 16, 7.5]
              }
            },
            {
              "id": "sat-roads-major",
              "type": "line",
              "source": "openmaptiles",
              "source-layer": "transportation",
              "minzoom": 7,
              "filter": ["match", ["get", "class"], ["motorway", "trunk", "primary"], true, false],
              "layout": { "line-cap": "round", "line-join": "round" },
              "paint": {
                "line-color": "rgba(255,244,214,0.68)",
                "line-width": ["interpolate", ["linear"], ["zoom"], 7, 0.9, 12, 2.2, 16, 4.8]
              }
            },
            {
              "id": "sat-road-names-minor",
              "type": "symbol",
              "source": "openmaptiles",
              "source-layer": "transportation_name",
              "minzoom": 14,
              "filter": ["match", ["get", "class"], ["minor", "tertiary", "service"], true, false],
              "layout": {
                "symbol-placement": "line",
                "text-field": ["coalesce", ["get", "name:latin"], ["get", "name_en"], ["get", "name"]],
                "text-font": ["Noto Sans Regular"],
                "text-size": ["interpolate", ["linear"], ["zoom"], 14, 10.5, 17, 13]
              },
              "paint": {
                "text-color": "#FFFFFF",
                "text-halo-color": "rgba(8,16,28,0.92)",
                "text-halo-width": 2.0
              }
            },
            {
              "id": "sat-road-names-major",
              "type": "symbol",
              "source": "openmaptiles",
              "source-layer": "transportation_name",
              "minzoom": 11,
              "filter": ["match", ["get", "class"], ["motorway", "trunk", "primary", "secondary"], true, false],
              "layout": {
                "symbol-placement": "line",
                "text-field": ["coalesce", ["get", "name:latin"], ["get", "name_en"], ["get", "name"]],
                "text-font": ["Noto Sans Bold"],
                "text-size": ["interpolate", ["linear"], ["zoom"], 11, 11.5, 15, 14]
              },
              "paint": {
                "text-color": "#FFF6D6",
                "text-halo-color": "rgba(8,16,28,0.95)",
                "text-halo-width": 2.2
              }
            },
            {
              "id": "sat-highway-shields",
              "type": "symbol",
              "source": "openmaptiles",
              "source-layer": "transportation_name",
              "minzoom": 8,
              "filter": ["all", ["has", "ref"], ["match", ["get", "class"], ["motorway", "trunk", "primary"], true, false]],
              "layout": {
                "symbol-placement": "line",
                "symbol-spacing": 260,
                "text-field": ["get", "ref"],
                "text-font": ["Noto Sans Bold"],
                "text-size": 10.5,
                "text-padding": 6
              },
              "paint": {
                "text-color": "#0B213A",
                "text-halo-color": "#FDE68A",
                "text-halo-width": 2.6
              }
            },
            {
              "id": "sat-label-village",
              "type": "symbol",
              "source": "openmaptiles",
              "source-layer": "place",
              "minzoom": 9,
              "filter": ["match", ["get", "class"], ["village", "hamlet", "suburb", "neighbourhood"], true, false],
              "layout": {
                "text-field": ["coalesce", ["get", "name:latin"], ["get", "name_en"], ["get", "name"]],
                "text-font": ["Noto Sans Regular"],
                "text-size": ["interpolate", ["linear"], ["zoom"], 9, 11, 13, 13.5, 16, 15],
                "text-max-width": 8,
                "text-padding": 3
              },
              "paint": {
                "text-color": "#FFFFFF",
                "text-halo-color": "rgba(7,15,26,0.96)",
                "text-halo-width": 2.4
              }
            },
            {
              "id": "sat-label-town",
              "type": "symbol",
              "source": "openmaptiles",
              "source-layer": "place",
              "minzoom": 7,
              "filter": ["==", ["get", "class"], "town"],
              "layout": {
                "text-field": ["coalesce", ["get", "name:latin"], ["get", "name_en"], ["get", "name"]],
                "text-font": ["Noto Sans Bold"],
                "text-size": ["interpolate", ["linear"], ["zoom"], 7, 12.5, 11, 15, 14, 17],
                "text-max-width": 8,
                "text-padding": 4
              },
              "paint": {
                "text-color": "#FFFFFF",
                "text-halo-color": "rgba(7,15,26,0.98)",
                "text-halo-width": 2.8
              }
            },
            {
              "id": "sat-label-city",
              "type": "symbol",
              "source": "openmaptiles",
              "source-layer": "place",
              "minzoom": 4,
              "filter": ["==", ["get", "class"], "city"],
              "layout": {
                "text-field": ["coalesce", ["get", "name:latin"], ["get", "name_en"], ["get", "name"]],
                "text-font": ["Noto Sans Bold"],
                "text-size": ["interpolate", ["linear"], ["zoom"], 4, 13, 9, 17, 13, 21],
                "text-max-width": 8
              },
              "paint": {
                "text-color": "#FFFFFF",
                "text-halo-color": "rgba(7,15,26,1.0)",
                "text-halo-width": 3.0
              }
            }
          ]
        }
    """

    // Default NH 58 corridor center (Udaipur ↔ Nathdwara)
    const val DEFAULT_LAT = 24.75
    const val DEFAULT_LNG = 73.76
    const val DEFAULT_ZOOM = 10.1
}

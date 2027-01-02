package tw.pamogug.manager.map

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RectF
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas as ComposeCanvas
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.graphics.createBitmap
import com.google.gson.JsonObject
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.style.expressions.Expression.all
import org.maplibre.android.style.expressions.Expression.color
import org.maplibre.android.style.expressions.Expression.exponential
import org.maplibre.android.style.expressions.Expression.get
import org.maplibre.android.style.expressions.Expression.has
import org.maplibre.android.style.expressions.Expression.interpolate
import org.maplibre.android.style.expressions.Expression.match
import org.maplibre.android.style.expressions.Expression.not
import org.maplibre.android.style.expressions.Expression.stop
import org.maplibre.android.style.expressions.Expression.toString
import org.maplibre.android.style.expressions.Expression.zoom
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.FillLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory.circleColor
import org.maplibre.android.style.layers.PropertyFactory.circleRadius
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeColor
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeWidth
import org.maplibre.android.style.layers.PropertyFactory.fillColor
import org.maplibre.android.style.layers.PropertyFactory.iconAllowOverlap
import org.maplibre.android.style.layers.PropertyFactory.iconAnchor
import org.maplibre.android.style.layers.PropertyFactory.iconIgnorePlacement
import org.maplibre.android.style.layers.PropertyFactory.iconImage
import org.maplibre.android.style.layers.PropertyFactory.iconRotate
import org.maplibre.android.style.layers.PropertyFactory.iconRotationAlignment
import org.maplibre.android.style.layers.PropertyFactory.lineColor
import org.maplibre.android.style.layers.PropertyFactory.textAllowOverlap
import org.maplibre.android.style.layers.PropertyFactory.textColor
import org.maplibre.android.style.layers.PropertyFactory.textField
import org.maplibre.android.style.layers.PropertyFactory.textFont
import org.maplibre.android.style.layers.PropertyFactory.textHaloColor
import org.maplibre.android.style.layers.PropertyFactory.textHaloWidth
import org.maplibre.android.style.layers.PropertyFactory.textIgnorePlacement
import org.maplibre.android.style.layers.PropertyFactory.textSize
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonOptions
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point
import org.maplibre.geojson.Polygon
import tw.pamogug.manager.points.MapPoint
import tw.pamogug.manager.report.Fix

/** What this app draws on a base map that has been loaded. Points have the colours of the signs in Maps, all else those of the [theme]. */
class PointsMap(private val map: MapLibreMap, private val style: Style, private val density: Float, dark: Boolean, chinese: Boolean, theme: ColorScheme) {
    init {
        // The base map writes names twice, in Latin letters too. "name" is the one on the road signs.
        if (chinese) style.layers.filterIsInstance<SymbolLayer>().filter { it.textField.expression.toString().contains("name") }.forEach { it.setProperties(textField(get("name"))) }
        // The dark base map hardly shows its roads, and this is looked at outdoors.
        if (dark) for (layer in style.layers) when {
            layer is LineLayer && layer.id.startsWith("highway") && "casing" !in layer.id ->
                layer.setProperties(lineColor(if ("major" in layer.id || "motorway" in layer.id) 0xFF5A5E54.toInt() else 0xFF3A3D36.toInt()))
            layer is SymbolLayer -> layer.setProperties(textColor(0xFFC9CCBE.toInt()), textHaloColor(Color.BLACK), textHaloWidth(1f))
        }
        style.addImage(ARROW, arrow(if (dark) 0xFFE8EAED.toInt() else 0xFF3C4043.toInt(), if (dark) Color.BLACK else Color.WHITE))
        style.addSource(GeoJsonSource(ME, NOTHING))
        style.addSource(GeoJsonSource(NEAR, NOTHING))
        style.addSource(GeoJsonSource(POINTS, NOTHING, GeoJsonOptions().withCluster(true).withClusterMaxZoom(CLUSTERED).withClusterRadius(46)))
        style.addSource(GeoJsonSource(WAYS, NOTHING))
        style.addSource(GeoJsonSource(CHOSEN, NOTHING))
        style.addImage(PIN, pin(theme))
        style.addSource(GeoJsonSource(PIN, NOTHING))
        val halo = if (dark) Color.BLACK else Color.WHITE
        val colour = match(get(KIND), color(ENFORCEMENT), stop("speed", color(SPEED)), stop("zone", color(ZONE)))
        style.addLayer(FillLayer(NEAR, NEAR).withProperties(fillColor(0x2E1A73E8)))
        style.addLayer(
            CircleLayer("many", POINTS).withFilter(has(COUNT)).withProperties(
                circleColor(theme.primaryContainer.toArgb()), circleStrokeColor(theme.primary.toArgb()), circleStrokeWidth(1.5f),
                // Grows ever slower: there are groups of two and of more than a thousand.
                circleRadius(interpolate(exponential(1f), get(COUNT), stop(2, 11f), stop(10, 13f), stop(100, 17f), stop(1000, 22f))),
            ),
        )
        style.addLayer(
            SymbolLayer("many-count", POINTS).withFilter(has(COUNT)).withProperties(
                textField(toString(get(COUNT))), textFont(FONT), textSize(12f), textColor(theme.onPrimaryContainer.toArgb()), textAllowOverlap(true), textIgnorePlacement(true),
            ),
        )
        style.addLayer(
            CircleLayer(CHOSEN, CHOSEN).withProperties(
                circleColor(Color.TRANSPARENT), circleRadius(21f), circleStrokeWidth(3f), circleStrokeColor(theme.primary.toArgb()),
            ),
        )
        style.addLayer(
            SymbolLayer(WAYS, WAYS).withProperties(
                iconImage(ARROW), iconRotate(get(TO)), iconRotationAlignment(Property.ICON_ROTATION_ALIGNMENT_MAP), iconAllowOverlap(true), iconIgnorePlacement(true),
            ).apply { minZoom = DETAILED },
        )
        style.addLayer(
            CircleLayer(DOTS, POINTS).withFilter(not(has(COUNT))).withProperties(
                circleColor(colour), circleStrokeColor(halo), circleStrokeWidth(1.5f),
                circleRadius(interpolate(exponential(1f), zoom(), stop(9, 5f), stop(DETAILED, 13f))),
            ),
        )
        style.addLayer(
            SymbolLayer("limits", POINTS).withFilter(all(not(has(COUNT)), has(LIMIT))).withProperties(
                textField(get(LIMIT)), textFont(FONT), textSize(12f), textColor(Color.WHITE), textAllowOverlap(true), textIgnorePlacement(true),
            ).apply { minZoom = DETAILED },
        )
        style.addLayer(CircleLayer(ME, ME).withProperties(circleColor(0xFF1A73E8.toInt()), circleRadius(8f), circleStrokeColor(Color.WHITE), circleStrokeWidth(3f)))
        style.addLayer(
            SymbolLayer(PIN, PIN).withProperties(iconImage(PIN), iconAnchor(Property.ICON_ANCHOR_BOTTOM), iconAllowOverlap(true), iconIgnorePlacement(true)),
        )
    }

    fun show(points: List<MapPoint>) {
        style.source(POINTS).setGeoJson(FeatureCollection.fromFeatures(points.map { point ->
            Feature.fromGeometry(point.place(), JsonObject().apply {
                addProperty(ID, point.id)
                addProperty(KIND, point.kind)
                point.limit?.let { addProperty(LIMIT, it.toString()) }
            })
        }))
        style.source(WAYS).setGeoJson(FeatureCollection.fromFeatures(points.flatMap { point ->
            point.to.map { to -> Feature.fromGeometry(point.place(), JsonObject().apply { addProperty(TO, to) }) }
        }))
    }

    fun choose(point: MapPoint?) = style.source(CHOSEN).setGeoJson(FeatureCollection.fromFeatures(listOfNotNull(point?.let { Feature.fromGeometry(it.place()) })))

    /** Puts a pin at [at], where nothing is yet, or takes it away. */
    fun mark(at: LatLng?) = style.source(PIN).setGeoJson(FeatureCollection.fromFeatures(listOfNotNull(at?.let { Feature.fromGeometry(Point.fromLngLat(it.longitude, it.latitude)) })))

    fun locate(fix: Fix?) {
        style.source(ME).setGeoJson(FeatureCollection.fromFeatures(listOfNotNull(fix?.let { Feature.fromGeometry(Point.fromLngLat(it.lng, it.lat)) })))
        style.source(NEAR).setGeoJson(FeatureCollection.fromFeatures(listOfNotNull(fix?.let { Feature.fromGeometry(it.circle()) })))
    }

    /** The id of the point at [where], or null after going closer to a group that is there, and for nothing. */
    fun tapped(where: LatLng): String? {
        val at = map.projection.toScreenLocation(where)
        val reach = 22 * density
        val box = RectF(at.x - reach, at.y - reach, at.x + reach, at.y + reach)
        val near = map.queryRenderedFeatures(box, DOTS).minByOrNull { it.away(at) }
        if (near != null) return near.getStringProperty(ID)
        map.queryRenderedFeatures(box, "many").minByOrNull { it.away(at) }?.let {
            val place = it.geometry() as Point
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(place.latitude(), place.longitude()), map.cameraPosition.zoom + 2))
        }
        return null
    }

    private fun Feature.away(at: PointF) = (geometry() as Point).let { map.projection.toScreenLocation(LatLng(it.latitude(), it.longitude())) }.let { PointF(it.x - at.x, it.y - at.y).length() }

    /** Points away from the dot in the middle, so that it is seen on the side the traffic goes to. */
    private fun arrow(fill: Int, edge: Int): Bitmap {
        val size = (56 * density).toInt()
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val middle = size / 2f
        val path = Path().apply {
            moveTo(middle, 1 * density)
            lineTo(middle + 9 * density, 13 * density)
            lineTo(middle - 9 * density, 13 * density)
            close()
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = fill
        Canvas(bitmap).drawPath(path, paint)
        paint.color = edge
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f * density
        paint.strokeJoin = Paint.Join.ROUND
        Canvas(bitmap).drawPath(path, paint)
        return bitmap
    }

    /** The same as in the middle of the PositionPicker, down to its tip. */
    private fun pin(theme: ColorScheme): Bitmap {
        val bitmap = createBitmap((PIN_WIDTH * density).toInt(), (PIN_HEIGHT * density).toInt())
        CanvasDrawScope().draw(Density(density), LayoutDirection.Ltr, ComposeCanvas(bitmap.asImageBitmap()), Size(bitmap.width.toFloat(), bitmap.height.toFloat())) {
            pin(Offset(center.x, size.height), theme.primary, theme.surface)
        }
        return bitmap
    }

    companion object {
        const val SPEED = 0xFFD45E00.toInt()
        const val ENFORCEMENT = 0xFF8430CE.toInt()
        const val ZONE = 0xFF007982.toInt()
        private const val POINTS = "pamogug-points"
        private const val DOTS = "pamogug-dots"
        private const val WAYS = "pamogug-ways"
        private const val CHOSEN = "pamogug-chosen"
        private const val ME = "pamogug-me"
        private const val NEAR = "pamogug-near"
        private const val PIN = "pamogug-pin"
        private const val ARROW = "pamogug-arrow"
        private const val COUNT = "point_count"
        private const val ID = "id"
        private const val KIND = "kind"
        private const val LIMIT = "limit"
        private const val TO = "to"
        private const val CLUSTERED = 11
        private const val DETAILED = 13f
        /** One that the base map has too. */
        private val FONT = arrayOf("Noto Sans Bold")
        private val NOTHING = FeatureCollection.fromFeatures(emptyList())

        fun base(dark: Boolean) = "https://tiles.openfreemap.org/styles/" + if (dark) "dark" else "positron"
    }
}

private fun Style.source(id: String) = getSourceAs<GeoJsonSource>(id)!!

private fun MapPoint.place() = Point.fromLngLat(lng, lat)

/** As far around as the phone may be off. */
private fun Fix.circle(): Polygon {
    val north = accuracy / 111_320.0
    val east = north / cos(lat * PI / 180)
    return Polygon.fromLngLats(listOf((0..48).map { (it % 48) * PI / 24 }.map { Point.fromLngLat(lng + east * sin(it), lat + north * cos(it)) }))
}

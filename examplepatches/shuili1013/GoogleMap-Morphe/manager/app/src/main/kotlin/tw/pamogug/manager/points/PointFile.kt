package tw.pamogug.manager.points

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import tw.pamogug.core.PointsContract
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest
import java.time.DateTimeException
import java.time.LocalDate
import java.time.ZoneId
import java.util.zip.GZIPInputStream

/** A file of enforcement points that may be handed to Maps, see the end of patch/tools/camera_points/FORMAT.md. */
class PointFile private constructor(val bytes: ByteArray, val made: String, private val since: List<Long>, val pending: Int) {
    val hash = hash(bytes)

    /** How many Maps announces by now: some begin on a day to come, and some are out of use. */
    val count get() = System.currentTimeMillis().let { now -> since.count { it <= now } }

    /** Those that Maps announces by now. Reads the file again, so not for the main thread. */
    fun points(): List<MapPoint> {
        val file = open(bytes)
        val layer = file.optString("layer", PointsContract.LAYER_OFFICIAL)
        val points = file.getJSONArray("points")
        val now = System.currentTimeMillis()
        return (0 until points.length()).mapNotNull { points.optJSONObject(it) }.filter { announced(it) && since(it.optJSONObject("active")) <= now }.map { point ->
            val dir = point.optJSONObject("dir")
            val lists = point.optJSONObject("lists")
            fun number(name: String) = if (point.isNull(name)) null else point.optInt(name).takeIf { it > 0 }
            MapPoint(
                point.getString("id"), layer, point.optString("kind"), point.optJSONArray("items").texts(), point.getDouble("lat"), point.getDouble("lng"),
                dir?.optJSONArray("to").let { to -> (0 until (to?.length() ?: 0)).map { to!!.getInt(it) } }, dir?.optString("way") == "both",
                number("limit"), number("limit_slow"), point.optString("lane").ifEmpty { null }, point.optString("address"), point.optString("status", "official"),
                point.optBoolean("reported"), lists?.has("npa") == true, lists?.has("local") == true || point.optBoolean("county"),
            )
        }
    }

    companion object {
        const val VERSION = 1
        const val FORMAT = "tw-enforcement-points"
        const val MAX_BYTES = 4_000_000
        private const val MAX_TEXT = 24_000_000
        /** Of the official ones. Of reports there may be few, or none. */
        private const val MIN_POINTS = 1000
        val MADE = Regex("\\d{4}-\\d\\d-\\d\\dT\\d\\d:\\d\\d:\\d\\dZ")
        /** The same as in Maps, which leaves out any other. */
        private val ANNOUNCED = setOf("official", "confirmed", "maybe_removed")

        /** The file of a [layer]. Throws an [IOException] unless Maps can use it. */
        fun read(bytes: ByteArray, layer: String = PointsContract.LAYER_OFFICIAL): PointFile {
            if (bytes.size > MAX_BYTES) throw IOException("Too large")
            try {
                val file = open(bytes)
                if (file.optString("format") != FORMAT || file.optInt("version") != VERSION) throw IOException("Another format")
                if (file.optString("layer", PointsContract.LAYER_OFFICIAL) != layer) throw IOException("Another layer")
                val made = file.getString("made")
                if (!MADE.matches(made)) throw IOException("No date")
                val points = file.getJSONArray("points")
                val since = mutableListOf<Long>()
                var pending = 0
                for (i in 0 until points.length()) {
                    val point = points.optJSONObject(i) ?: continue
                    val status = point.optString("status", "official")
                    if (status == "pending") pending++
                    if (announced(point)) since += since(point.optJSONObject("active"))
                }
                if (layer == PointsContract.LAYER_OFFICIAL && since.size < MIN_POINTS) throw IOException("Only ${since.size} points")
                return PointFile(bytes, made, since, pending)
            } catch (e: JSONException) {
                throw IOException("Not readable", e)
            } catch (e: StackOverflowError) {
                throw IOException("Not readable", e)
            }
        }

        private fun open(bytes: ByteArray) = JSONObject(GZIPInputStream(ByteArrayInputStream(bytes)).use { it.upTo(MAX_TEXT) }.decodeToString())

        private fun announced(point: JSONObject) =
            point.optString("status", "official") in ANNOUNCED && point.optDouble("lat") in 21.5..26.6 && point.optDouble("lng") in 118.0..122.6

        private fun JSONArray?.texts() = (0 until (this?.length() ?: 0)).map { this!!.getString(it) }

        /** When a point begins to enforce, as Maps reads it: what cannot be read counts as in use. */
        private fun since(active: JSONObject?): Long = when {
            active == null -> 0
            active.optBoolean("suspended") -> Long.MAX_VALUE
            else -> try {
                LocalDate.parse(active.optString("from")).atStartOfDay(ZoneId.of("Asia/Taipei")).toInstant().toEpochMilli()
            } catch (_: DateTimeException) {
                0
            }
        }

        fun hash(bytes: ByteArray) = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
    }
}

/** All of it, or an [IOException] as soon as there is more than [most]. */
internal fun InputStream.upTo(most: Int): ByteArray {
    val out = ByteArrayOutputStream()
    val buffer = ByteArray(1 shl 14)
    while (true) {
        val n = read(buffer)
        if (n < 0) return out.toByteArray()
        out.write(buffer, 0, n)
        if (out.size() > most) throw IOException("Too large")
    }
}

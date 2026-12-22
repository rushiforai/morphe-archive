package arpit.morphe.extension.tovo

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.IsoFields
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Builds the stats payload Tovo only sends to subscribers, from the drives the phone recorded.
 *
 * `TovoApplication` keeps the recorded drives in `filesDir/Drives`, one `<id>.drive.json` per
 * drive, holding `RecordedDrives$Saved`: `id`, `from`/`to` as ISO dates and `fixes`, a list of
 * `TrackFix(t, lat, lon, speed, accuracy, …)`. Neither distance nor duration is stored, so both
 * are derived here — meters summed with the haversine formula over consecutive fixes, seconds from
 * the fix timestamps.
 *
 * The result is the JSON shape `ServerStats` deserializes, with `locked` empty so the six
 * Statistiche cards render. Buckets the app expects: `bars` is 30 `Bar`s of the last month,
 * `hourSeconds` 24 numbers, `weekdaySeconds` 7 numbers, `drivingDays` a `Day` per ridden day and
 * `A`-`E` the best-effort records.
 */
object DriveStats {

    private val DAY = DateTimeFormatter.ISO_LOCAL_DATE
    /** Fixes faster than this or jumps this big are GPS noise, not riding. */
    private const val MAX_SPEED_MPS = 60.0
    /**
     * `speedSeconds` is the time spent at each integer speed in m/s: index 0 is skipped by the
     * card, and everything above 110 km/h (30.6 m/s) lands in the last slice, so 48 entries cover
     * the whole scale. The card re-buckets with `ff6.a`.
     */
    private const val SPEED_BANDS = 48
    private val EARTH_RADIUS_M = 6_371_000.0

    private class Drive(
        val id: String,
        val meters: Double,
        val seconds: Double,
        val start: Instant,
        val hourSeconds: Map<Int, Double>,
        val climbed: Double,
        val speedSeconds: DoubleArray,
    )

    /**
     * [cached] is the payload the app stored for this period. Its aggregates already include the
     * rides the app recorded on its own, so they win on conflict; the values computed here fill
     * whatever it left blank, which is the whole payload on a fresh install.
     */
    @JvmStatic
    fun json(context: Context, period: Any?, cached: String?): String = try {
        val zone = ZoneId.systemDefault()
        val drives = load(context, zone)
        val computed = render(drives, zone, (period as? Enum<*>)?.ordinal ?: 3)
        android.util.Log.i(
            TAG,
            "device drives=${drives.size} meters=${drives.sumOf { it.meters }} " +
                "climbed=${drives.sumOf { it.climbed }}",
        )
        preferred(computed, cached)
    } catch (t: Throwable) {
        // A payload the app cannot parse would blank every card; an empty one is harmless.
        android.util.Log.e(TAG, "stats payload failed", t)
        """{"locked":[]}"""
    }

    private const val TAG = "TovoStats"

    /** Aggregates the app keeps on its own; the rest of the payload is always computed here. */
    private val CACHE_ONLY_FIELDS = listOf("joinedAt")
    /** Aggregates only the service can know: no device source, so the server value is kept. */
    private val SERVER_ONLY_FIELDS = listOf("secondsPerCar", "passengerSeconds", "passengerDrives", "change", "joinedAt")

    /**
     * Replaces the state write the refreshed payload triggers: the server's entry wins when it
     * carries data, and the entry computed from this phone's drives fills whatever the server left
     * blank (or everything, when the account gets an empty payload).
     */
    @JvmStatic
    fun merge(state: Map<Any?, Any?>?, entry: Any?): Map<Any?, Any?> {
        if (state == null || entry == null) return state ?: emptyMap()
        return try {
            val key = readField(entry, "a")
            val incoming = readField(entry, "b")
            val existing = state[key]
            val merged = when {
                existing == null -> incoming
                incoming == null -> existing
                else -> mergeStats(existing, incoming)
            }
            LinkedHashMap(state).apply { put(key, merged) }
        } catch (t: Throwable) {
            android.util.Log.e(TAG, "stats merge failed", t)
            state
        }
    }

    private fun readField(target: Any, name: String): Any? =
        target.javaClass.getField(name).get(target)

    private fun appClass(name: String): Class<*> = Class.forName(name)

    private fun mergeStats(existing: Any, incoming: Any): Any {
        val json = readField00("j17", "h") ?: return incoming
        val companion = appClass("com.worldexia.convoy.main.ServerStats")
            .getField("Companion").get(null) ?: return incoming
        val serializer = companion.javaClass.getMethod("serializer").invoke(companion) ?: return incoming
        val encode = json.javaClass.methods.firstOrNull { it.name == "d" && it.parameterCount == 2 }
            ?: return incoming
        val decode = json.javaClass.methods.firstOrNull { it.name == "b" && it.parameterCount == 2 }
            ?: return incoming

        val device = org.json.JSONObject(encode.invoke(json, serializer, existing) as String)
        val server = org.json.JSONObject(encode.invoke(json, serializer, incoming) as String)

        // Whichever side knows about more drives is the fresher one: the server is authoritative
        // when it has been synced past the phone, the phone when it recorded drives the server
        // has not seen yet. A free account's empty payload never wins.
        val serverDrives = server.optInt("drives")
        val deviceDrives = device.optInt("drives")
        val deviceWins = deviceDrives >= serverDrives && deviceDrives > 0
        val base = org.json.JSONObject((if (deviceWins) device else server).toString())
        val fill = if (deviceWins) server else device
        for (key in fill.keys()) {
            if (isBlank(base.opt(key))) base.put(key, fill.opt(key))
        }
        // Server-known aggregates survive even when the device wins the drive-derived counters.
        for (key in SERVER_ONLY_FIELDS) {
            val value = server.opt(key)
            if (!isBlank(value)) base.put(key, value)
        }
        // The locked list marks the cards the account has not paid for; the cards are always shown.
        base.put("locked", org.json.JSONArray())

        android.util.Log.i(
            TAG,
            "merged source=${if (deviceWins) "device" else "server"} " +
                "drives=${base.optInt("drives")}/$deviceDrives " +
                "meters=${base.optDouble("meters")}",
        )
        return decode.invoke(json, serializer, base.toString()) ?: incoming
    }

    /** Absent, zero, blank or empty collection: a value the other side should fill in. */
    private fun isBlank(value: Any?): Boolean = when (value) {
        null, org.json.JSONObject.NULL -> true
        is Number -> value.toDouble() == 0.0
        is String -> value.isBlank()
        is Boolean -> false
        is org.json.JSONArray -> value.length() == 0
        is org.json.JSONObject -> value.length() == 0
        else -> false
    }

    /**
     * Everything derived from drives is computed here, so the cache only supplies the one value it
     * alone knows (the join date). Streak, drivenToday, lastSeven and firstDay are recomputed from
     * the drives on disk: a cache that lags behind new trips would otherwise freeze them.
     */
    private fun preferred(computed: String, cached: String?): String {
        if (cached.isNullOrBlank()) return computed
        val ours = JSONObject(computed)
        val theirs = runCatching { JSONObject(cached) }.getOrNull() ?: return computed
        val merged = JSONObject(ours.toString())
        for (key in CACHE_ONLY_FIELDS) {
            val value = theirs.opt(key)
            if (!isBlank(value) && isBlank(ours.opt(key))) merged.put(key, value)
        }
        val cachedFirst = theirs.optString("firstDay")
        val ourFirst = ours.optString("firstDay")
        if (cachedFirst.isNotEmpty() && (ourFirst.isEmpty() || cachedFirst < ourFirst)) {
            merged.put("firstDay", cachedFirst)
        }
        merged.put("locked", JSONArray())
        return merged.toString()
    }

    private fun readField00(className: String, name: String): Any? =
        Class.forName(className).getDeclaredField(name).apply { isAccessible = true }.get(null)

    private fun load(context: Context, zone: ZoneId): List<Drive> {
        val dir = File(context.filesDir, "Drives")
        val files = dir.listFiles { file -> file.isFile && file.name.endsWith(".drive.json") }
            ?: return emptyList()
        return files.mapNotNull { file -> parse(file, zone) }.sortedBy { it.start }
    }

    private fun parse(file: File, zone: ZoneId): Drive? = try {
        val root = JSONObject(file.readText())
        val fixes = root.optJSONArray("fixes") ?: JSONArray()
        val first = fixes.optJSONObject(0)?.let { time(it.optDouble("t", Double.NaN)) } ?: return null
        val last = (fixes.length() - 1 downTo 0).firstNotNullOfOrNull { index ->
            fixes.optJSONObject(index)?.let { time(it.optDouble("t", Double.NaN)) }
        } ?: return null
        val start = Instant.ofEpochMilli((first * 1000).toLong())
        val end = Instant.ofEpochMilli((last * 1000).toLong())
        var meters = 0.0
        var climbed = 0.0
        val buckets = DoubleArray(SPEED_BANDS)
        val hours = HashMap<Int, Double>()
        var previous: Triple<Double, Double, Double>? = null
        var previousAltitude: Double? = null
        for (i in 0 until fixes.length()) {
            val fix = fixes.optJSONObject(i) ?: continue
            val lat = fix.optDouble("lat", Double.NaN)
            val lon = fix.optDouble("lon", Double.NaN)
            val stamp = time(fix.optDouble("t", Double.NaN))
            if (lat.isNaN() || lon.isNaN() || stamp == null) continue
            val altitude = fix.optDouble("altitude", Double.NaN)
            val altitudeAccuracy = fix.optDouble("altitudeAccuracy", Double.NaN)
            if (!altitude.isNaN() && (altitudeAccuracy.isNaN() || altitudeAccuracy < 30.0)) {
                val prior = previousAltitude
                if (prior != null && altitude > prior) climbed += altitude - prior
                previousAltitude = altitude
            }
            val reported = fix.optDouble("speed", Double.NaN)
            val last = previous
            if (last != null) {
                val deltaSeconds = stamp - last.third
                if (deltaSeconds > 0.0) {
                    val step = distance(last.first, last.second, lat, lon)
                    if (step / deltaSeconds <= MAX_SPEED_MPS) {
                        meters += step
                        val hour = LocalDateTime.ofInstant(Instant.ofEpochMilli((stamp * 1000).toLong()), zone).hour
                        hours[hour] = (hours[hour] ?: 0.0) + deltaSeconds
                        // Index is the speed in m/s, value the seconds spent at it.
                        val mps = if (reported.isNaN() || reported < 0.0) step / deltaSeconds else reported
                        buckets[mps.toInt().coerceIn(0, SPEED_BANDS - 1)] += deltaSeconds
                    }
                }
            }
            previous = Triple(lat, lon, stamp)
        }
        val seconds = (end.toEpochMilli() - start.toEpochMilli()).coerceAtLeast(0) / 1000.0
        Drive(root.optString("id"), meters, seconds, start, hours, climbed, buckets)
    } catch (t: Throwable) {
        null
    }

    /** `TrackFix.t` is a double whose unit is not declared; epoch millis and seconds both occur. */
    private fun time(raw: Double): Double? = when {
        raw.isNaN() -> null
        raw > 1e11 -> raw / 1000.0
        raw > 1e8 -> raw
        else -> null
    }

    private fun instant(text: String): Instant? = try {
        when {
            text.isEmpty() -> null
            text.endsWith("Z") -> Instant.parse(text)
            else -> OffsetDateTime.parse(text).toInstant()
        }
    } catch (t: Throwable) {
        try {
            LocalDateTime.parse(text).atZone(ZoneId.systemDefault()).toInstant()
        } catch (t2: Throwable) {
            null
        }
    }

    private fun distance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2) * sin(dLon / 2)
        return 2 * EARTH_RADIUS_M * asin(min(1.0, sqrt(a)))
    }

    private fun render(drives: List<Drive>, zone: ZoneId, period: Int = 3): String {
        val today = LocalDate.now(zone)
        // The app keeps a stored payload only when its `from` is exactly the first day of the
        // period being asked for; anything else is swapped for an all-zero copy before rendering.
        val earliest = drives.minOfOrNull { LocalDateTime.ofInstant(it.start, zone).toLocalDate() }
        val start = when (period) {
            0 -> today.with(java.time.temporal.TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            1 -> today.withDayOfMonth(1)
            2 -> today.withDayOfYear(1)
            else -> earliest ?: today
        }
        val byDay = HashMap<LocalDate, Double>()
        val byWeek = HashMap<Int, Double>()
        val byMonth = HashMap<Int, Double>()
        val hour = DoubleArray(24)
        val weekday = DoubleArray(7)
        var night = 0
        var climbed = 0.0
        val speeds = DoubleArray(SPEED_BANDS)
        for (drive in drives) {
            val date = LocalDateTime.ofInstant(drive.start, zone).toLocalDate()
            byDay[date] = (byDay[date] ?: 0.0) + drive.meters
            val week = date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR) + date.year * 100
            byWeek[week] = (byWeek[week] ?: 0.0) + drive.meters
            val month = date.year * 100 + date.monthValue
            byMonth[month] = (byMonth[month] ?: 0.0) + drive.meters
            val startHour = LocalDateTime.ofInstant(drive.start, zone).hour
            if (startHour >= 22 || startHour < 6) night++
            climbed += drive.climbed
            weekday[DayOfWeek.from(date).value - 1] += drive.seconds
            drive.hourSeconds.forEach { (key, value) -> hour[key] += value }
            for (band in speeds.indices) speeds[band] += drive.speedSeconds[band]
        }
        val totalMeters = drives.sumOf { it.meters }
        val totalSeconds = drives.sumOf { it.seconds }
        val longest = drives.maxByOrNull { it.meters }
        val longestTime = drives.maxByOrNull { it.seconds }
        val bestDay = byDay.maxByOrNull { it.value }
        val bestWeek = byWeek.maxByOrNull { it.value }
        val bestMonth = byMonth.maxByOrNull { it.value }

        val bars = (29 downTo 0).joinToString(",") { back ->
            val date = today.minusDays(back.toLong())
            """{"label":"${date.format(DAY)}","meters":${byDay[date] ?: 0.0},"ahead":false}"""
        }
        val drivingDays = byDay.entries
            .sortedBy { it.key }
            .joinToString(",") { """{"date":"${it.key.format(DAY)}","meters":${it.value}}""" }
        val streak = streak(byDay.keys, today)
        val lastSeven = (6 downTo 0).joinToString(",") { back ->
            (byDay[today.minusDays(back.toLong())] ?: 0.0).let { if (it > 0.0) "true" else "false" }
        }
        fun best(meters: Double, seconds: Double, date: LocalDate, id: String) =
            """{"meters":$meters,"seconds":$seconds,"date":"${date.format(DAY)}","driveID":"$id","shape":[]}"""

        return buildString(4096) {
            append("""{"from":"${start.format(DAY)}"""")
            // `firstDay` and `joinedAt` have no default in the serializer: a null there makes the
            // whole object fail to deserialize and the entry is dropped from the cache.
            append(""","to":"${today.format(DAY)}","today":"${today.format(DAY)}","firstDay":"${(start).format(DAY)}",""")
            append(""""joinedAt":${drives.firstOrNull()?.start?.epochSecond ?: 0},""")
            append(""""meters":$totalMeters,"seconds":$totalSeconds,"drives":${drives.size},""")
            append(""""daysDriven":${byDay.size},"nightDrives":$night,""")
            append(""""climbedMeters":$climbed,""")
            append(""""averageMeters":${if (drives.isEmpty()) 0.0 else totalMeters / drives.size},""")
            append(""""averageSeconds":${if (drives.isEmpty()) 0.0 else totalSeconds / drives.size},""")
            append(""""longestDrive":${longest?.let { best(it.meters, it.seconds, LocalDateTime.ofInstant(it.start, zone).toLocalDate(), it.id) } ?: "null"},""")
            append(""""change":${change(drives, start, today, zone, totalMeters)},"streak":$streak,"drivenToday":${(byDay[today] ?: 0.0) > 0.0},""")
            append(""""lastSeven":[$lastSeven],"secondsPerCar":{},"passengerSeconds":0.0,"passengerDrives":0,""")
            append(""""bars":[$bars],""")
            append(""""hourSeconds":[${hour.joinToString(",") { it.toString() }}],""")
            append(""""weekdaySeconds":[${weekday.joinToString(",") { it.toString() }}],""")
            append(""""speedSeconds":[${speeds.joinToString(",") { it.toString() }}],""")
            append(""""drivingDays":[$drivingDays],""")
            append(""""longestEver":${longest?.let { best(it.meters, it.seconds, LocalDateTime.ofInstant(it.start, zone).toLocalDate(), it.id) } ?: "null"},""")
            append(""""longestTime":${longestTime?.let { best(it.meters, it.seconds, LocalDateTime.ofInstant(it.start, zone).toLocalDate(), it.id) } ?: "null"},""")
            append(""""biggestDay":${bestDay?.let { best(it.value, 0.0, it.key, "day") } ?: "null"},""")
            append(""""biggestWeek":${bestWeek?.let { best(it.value, 0.0, today, "week") } ?: "null"},""")
            append(""""biggestMonth":${bestMonth?.let { best(it.value, 0.0, today, "month") } ?: "null"},""")
            append(""""locked":[]}""")
        }
    }

    /** Percent the current window moved against the preceding one of the same length. */
    private fun change(drives: List<Drive>, start: LocalDate, today: LocalDate, zone: ZoneId, current: Double): Double {
        val from = start.atStartOfDay(zone).toInstant()
        val length = java.time.Duration.between(from, today.plusDays(1).atStartOfDay(zone).toInstant())
        val previousStart = from.minus(length)
        val previous = drives
            .filter { it.start.isBefore(from) && !it.start.isBefore(previousStart) }
            .sumOf { it.meters }
        if (previous <= 0.0) return 0.0
        return (current - previous) / previous * 100.0
    }

    private fun streak(days: Set<LocalDate>, today: LocalDate): Int {
        var cursor = if (days.contains(today)) today else today.minusDays(1)
        var count = 0
        while (days.contains(cursor)) {
            count++
            cursor = cursor.minusDays(1)
        }
        return count
    }
}

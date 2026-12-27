package com.turboready.core

/**
 * Public contract between TurboReady and other apps (the YT Music patch).
 *
 * Two ways to read the same data:
 *  - ContentProvider  content://com.turboready.state/current   (pull, one row; plus ContentObserver for changes)
 *  - Broadcast        action com.turboready.action.STATE        (push, extras = the same keys)
 * Both are guarded by the normal-level permission com.turboready.permission.READ_STATE.
 *
 * This file is self-contained (no Android, no other TurboReady classes): it is compiled into the app, into the
 * Probe test app, and copied verbatim into the YT Music patch extension, so all sides agree on keys and text.
 */
object TurboStateContract {
    const val AUTHORITY = "com.turboready.state"
    const val PATH = "current"
    const val URI = "content://$AUTHORITY/$PATH"
    const val ACTION = "com.turboready.action.STATE"
    const val PERMISSION = "com.turboready.permission.READ_STATE"
    const val VERSION = 2

    // keys (cursor columns and broadcast extras)
    const val K_VERSION = "v"
    const val K_STATE = "state"          // TurboPublicState.name
    const val K_COLOR = "color"          // ARGB int of the state colour
    const val K_TEMP = "temp"            // °C, int, absent = no data
    const val K_SOURCE = "src"           // "OIL" | "COOL"
    const val K_LABEL = "label"          // JEMNE / SKORO / ŠLIAP / MÔŽEŠ VYPNÚŤ … (already localised)
    const val K_COOLDOWN = "cd"          // seconds left, absent = no countdown
    const val K_COOLDOWN_TOTAL = "cdTotal"
    const val K_TIME = "ts"              // wall-clock ms when produced; consumers drop data older than MAX_AGE_MS
    const val K_CONNECTED = "conn"       // 1 = live data (car or demo)
    // version 2 (the engine panel): absent = no data
    const val K_OIL = "oil"              // oil °C, int
    const val K_COOLANT = "cool"         // coolant °C, int
    const val K_BOOST = "boost"          // boost now, centibar (bar × 100), int
    const val K_BOOST_PEAK = "boostMax"  // highest boost since engine start, centibar
    const val K_READY_AT = "readyAt"     // °C at which the shown temperature counts as warm (warm-up ring)

    val COLUMNS = arrayOf(K_VERSION, K_STATE, K_COLOR, K_TEMP, K_SOURCE, K_LABEL, K_COOLDOWN, K_COOLDOWN_TOTAL, K_TIME, K_CONNECTED,
        K_OIL, K_COOLANT, K_BOOST, K_BOOST_PEAK, K_READY_AT)

    /** Producer sends a heartbeat every few seconds; anything older means TurboReady is gone. */
    const val MAX_AGE_MS = 10_000L
}

/** Coarse state for consumers: one value, one colour. */
enum class TurboPublicState { UNKNOWN, COLD, WARM, READY, COOLDOWN, DONE }

data class TurboPayload(
    val state: TurboPublicState,
    val color: Int,
    val temp: Int?,
    val source: String?,
    val label: String,
    val cooldownSec: Int?,
    val cooldownTotal: Int?,
    val timeMs: Long,
    val connected: Boolean,
    val version: Int = TurboStateContract.VERSION,
    val oil: Int? = null,
    val coolant: Int? = null,
    val boostCbar: Int? = null,
    val boostPeakCbar: Int? = null,
    val readyAt: Int? = null,
) {
    /** True when the data is recent and worth showing. Old / missing data must leave the music app untouched. */
    fun usable(nowMs: Long): Boolean =
        connected && state != TurboPublicState.UNKNOWN && nowMs - timeMs in -5_000L..TurboStateContract.MAX_AGE_MS

    /** Same payload without the timestamp: used to send only real changes (+ heartbeat). */
    fun content() = copy(timeMs = 0)

    fun toMap(): Map<String, Any?> = linkedMapOf(
        TurboStateContract.K_VERSION to version,
        TurboStateContract.K_STATE to state.name,
        TurboStateContract.K_COLOR to color,
        TurboStateContract.K_TEMP to temp,
        TurboStateContract.K_SOURCE to source,
        TurboStateContract.K_LABEL to label,
        TurboStateContract.K_COOLDOWN to cooldownSec,
        TurboStateContract.K_COOLDOWN_TOTAL to cooldownTotal,
        TurboStateContract.K_TIME to timeMs,
        TurboStateContract.K_CONNECTED to if (connected) 1 else 0,
        TurboStateContract.K_OIL to oil,
        TurboStateContract.K_COOLANT to coolant,
        TurboStateContract.K_BOOST to boostCbar,
        TurboStateContract.K_BOOST_PEAK to boostPeakCbar,
        TurboStateContract.K_READY_AT to readyAt,
    )

    companion object {
        /** Tolerant reader: [get] returns the raw value of a key (cursor column or intent extra) or null. */
        fun read(get: (String) -> Any?): TurboPayload? {
            fun int(k: String) = (get(k) as? Number)?.toInt() ?: (get(k) as? String)?.toIntOrNull()
            fun long(k: String) = (get(k) as? Number)?.toLong() ?: (get(k) as? String)?.toLongOrNull()
            val st = (get(TurboStateContract.K_STATE) as? String)
                ?.let { n -> TurboPublicState.entries.firstOrNull { it.name == n } } ?: return null
            return TurboPayload(
                state = st,
                color = int(TurboStateContract.K_COLOR) ?: 0,
                temp = int(TurboStateContract.K_TEMP),
                source = get(TurboStateContract.K_SOURCE) as? String,
                label = get(TurboStateContract.K_LABEL) as? String ?: "",
                cooldownSec = int(TurboStateContract.K_COOLDOWN),
                cooldownTotal = int(TurboStateContract.K_COOLDOWN_TOTAL),
                timeMs = long(TurboStateContract.K_TIME) ?: 0L,
                connected = int(TurboStateContract.K_CONNECTED) == 1,
                version = int(TurboStateContract.K_VERSION) ?: 0,
                oil = int(TurboStateContract.K_OIL),
                coolant = int(TurboStateContract.K_COOLANT),
                boostCbar = int(TurboStateContract.K_BOOST),
                boostPeakCbar = int(TurboStateContract.K_BOOST_PEAK),
                readyAt = int(TurboStateContract.K_READY_AT),
            )
        }

    }
}

/**
 * Text that the patch puts into the artist line shown by Android Auto, e.g.
 *   "🟢 85 °C PUSH · Daft Punk"
 *   "🔵 TURBO 45 s · 93 °C · Daft Punk"
 *   "🔵 SAFE TO SWITCH OFF · Daft Punk"
 * The engine text comes FIRST: the line is cut with "…" when it is too long, and a long artist list
 * must not push the engine state out of view. During cooldown the countdown leads for the same reason.
 * The coloured circle carries the state colour, because Android Auto draws text in one colour only.
 * Coolant instead of oil is marked "H2O". Unusable data -> the artist unchanged.
 */
object TurboSubtitle {
    fun dot(s: TurboPublicState) = when (s) {
        TurboPublicState.COLD -> "🔴"
        TurboPublicState.WARM -> "🟠"
        TurboPublicState.READY -> "🟢"
        TurboPublicState.COOLDOWN, TurboPublicState.DONE -> "🔵"
        TurboPublicState.UNKNOWN -> ""
    }

    /** Only the engine part ("🟢 85 °C PUSH" or "🔵 TURBO 45 s · 93 °C"), or null when nothing should be shown. */
    fun engine(p: TurboPayload?, nowMs: Long): String? {
        if (p == null || !p.usable(nowMs)) return null
        if (p.state == TurboPublicState.DONE) return "${dot(p.state)} ${p.label}"
        val t = p.temp ?: return null
        val src = if (p.source == "COOL") "H2O " else ""
        if (p.cooldownSec != null) return "${dot(p.state)} TURBO ${p.cooldownSec} s · $src$t °C"
        return "${dot(p.state)} $src$t °C ${p.label}".trimEnd()
    }

    /** "engine · artist" (default), or "artist · engine" with [engineFirst] = false. */
    fun withArtist(artist: CharSequence?, p: TurboPayload?, nowMs: Long, engineFirst: Boolean = true): CharSequence? {
        val e = engine(p, nowMs) ?: return artist
        return when {
            artist.isNullOrBlank() -> e
            engineFirst -> "$e · $artist"
            else -> "$artist · $e"
        }
    }
}

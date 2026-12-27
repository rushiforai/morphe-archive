package com.turboready.core

enum class ConnStatus { STOPPED, DEMO, NO_DEVICE, NO_PERMISSION, BT_OFF, CONNECTING, INIT, WAITING_FOR_CAR, CONNECTED, ERROR }

enum class TempSource(val short: String) { OIL("OIL"), COOLANT("COOL") }

enum class TempLevel { COLD, WARM, READY, UNKNOWN }

/** Language of the short status words (on the badge, dashboard and in the data sent to the YT Music patch). */
enum class Lang { SK, EN }

/** All user-visible status words in one place, so the language switch covers everything. */
object Labels {
    fun level(l: TempLevel, lang: Lang): String = when (lang) {
        Lang.SK -> when (l) { TempLevel.COLD -> "JEMNE"; TempLevel.WARM -> "SKORO"; TempLevel.READY -> "ŠLIAP"; TempLevel.UNKNOWN -> "--" }
        Lang.EN -> when (l) { TempLevel.COLD -> "EASY"; TempLevel.WARM -> "ALMOST"; TempLevel.READY -> "PUSH"; TempLevel.UNKNOWN -> "--" }
    }
    fun cooling(lang: Lang) = if (lang == Lang.SK) "TURBO CHLADNE" else "TURBO COOLING"
    fun done(lang: Lang) = if (lang == Lang.SK) "MÔŽEŠ VYPNÚŤ" else "SAFE TO SWITCH OFF"
    fun noData(lang: Lang) = if (lang == Lang.SK) "BEZ DÁT" else "NO DATA"
}

fun tempLevel(t: Double?, coldBelow: Int, readyFrom: Int): TempLevel = when {
    t == null -> TempLevel.UNKNOWN
    t < coldBelow -> TempLevel.COLD
    t < readyFrom -> TempLevel.WARM
    else -> TempLevel.READY
}

data class Snapshot(
    val oilTemp: Double? = null,
    val coolantTemp: Double? = null,
    val rpm: Int? = null,
    val speed: Int? = null,
    val load: Int? = null,
    val oilFrom: String? = null,
    val t: Long = 0,
    /** Intake manifold absolute pressure (PID 0B), kPa. */
    val mapKpa: Int? = null,
    /** Outside air pressure (PID 33), kPa. */
    val baroKpa: Int? = null,
) {
    /** Boost in bar (MAP − outside pressure), null without MAP. 100 kPa assumed when the car has no PID 33. */
    val boostBar: Double? get() = mapKpa?.let { ((it - (baroKpa ?: 100)) / 100.0).coerceAtLeast(0.0) }
}

data class LiveState(
    val status: ConnStatus = ConnStatus.STOPPED,
    val statusText: String = "Service stopped",
    val snapshot: Snapshot = Snapshot(),
    val displayTemp: Double? = null,
    val source: TempSource? = null,
    val level: TempLevel = TempLevel.UNKNOWN,
    val cooldown: CooldownState = CooldownState.Idle,
    val loadScore: Double = 0.0,
    val adapterInfo: String = "",
    val oilInfo: String = "",
    /** Highest boost since the engine was started (bar). Shown next to the cooldown: how hard the turbo worked. */
    val boostPeakBar: Double? = null,
)

sealed interface EngineEvent {
    data object CooldownFinished : EngineEvent
}

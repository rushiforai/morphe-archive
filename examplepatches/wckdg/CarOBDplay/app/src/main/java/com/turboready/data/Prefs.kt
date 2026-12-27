package com.turboready.data

import android.content.Context
import android.content.SharedPreferences
import com.turboready.core.CooldownConfig
import com.turboready.core.Lang
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** AUTO = decide from the paired/selected device (LE-only -> BLE, otherwise Classic, then BLE as fallback). */
enum class ConnType { AUTO, CLASSIC, BLE }
enum class BubbleShape { CIRCLE, PILL }

/** Colours of the floating badge (ARGB). solid = whole badge filled with the state colour. */
@Serializable
data class BadgeTheme(
    val body: Long = 0xFF0B0B0E,
    val text: Long = 0xFFFFFFFF,
    val cold: Long = 0xFFE1251B,
    val warm: Long = 0xFFFF8A80,
    val ready: Long = 0xFFFFFFFF,
    val cooldown: Long = 0xFF8FD8FF,
    val solid: Boolean = false,
)

enum class ThemePreset(val title: String, val desc: String, val theme: BadgeTheme) {
    SIGNATURE("Signature", "Black · red · white", BadgeTheme()),
    STEALTH("Stealth", "Black · deep red · silver",
        BadgeTheme(0xFF050506, 0xFFD6D6DA, 0xFF9E1B14, 0xFF8E8E96, 0xFFF2F2F4, 0xFF7E8C9C)),
    M_SPORT("M Sport", "Black · red · M blues",
        BadgeTheme(0xFF08090C, 0xFFFFFFFF, 0xFFE1251B, 0xFF2B5FC9, 0xFF6EC3F4, 0xFFFFFFFF)),
    ALPINE("Alpine White", "White · black · red",
        BadgeTheme(0xFFF4F4F6, 0xFF111114, 0xFFD11A12, 0xFFE0663A, 0xFF111114, 0xFF1E7FD8)),
    CARBON_GOLD("Carbon & Gold", "Black · red · champagne",
        BadgeTheme(0xFF0C0C0E, 0xFFF3EEE4, 0xFFC4231B, 0xFFB08D57, 0xFFE8D3A8, 0xFF9FC9E8)),
    TRAFFIC("Traffic light", "Solid red · orange · green",
        BadgeTheme(0xFF202024, 0xFFFFFFFF, 0xFFE53935, 0xFFFB8C00, 0xFF2E9D3A, 0xFF1E88E5, solid = true)),
}

/** What can be shown on the pill (max 5). */
enum class PillItem(val title: String, val label: String) {
    TEMP("Main temperature (oil, or coolant)", "TEMP"),
    OIL("Oil temperature", "OIL"),
    COOLANT("Coolant temperature", "H2O"),
    RPM("Engine RPM", "RPM"),
    TURBO("Turbo load / cooldown", "TRB"),
    LOAD("Engine load", "LOAD"),
    SPEED("Speed", "KMH"),
    STATUS("Status word (EASY / ALMOST / PUSH)", ""),
}

enum class LabelMode { ICONS, TEXT, NONE }

const val MAX_PILL_ITEMS = 5

@Serializable
data class AppSettings(
    val serviceEnabled: Boolean = false,
    val demoMode: Boolean = false,
    // adaptér
    val connType: ConnType = ConnType.AUTO,
    val deviceAddress: String = "",
    val deviceName: String = "",
    val protocol: String = "6",
    val pollMs: Int = 250,
    // teploty
    val oilColdBelow: Int = 60,
    val oilReadyFrom: Int = 80,
    val coolColdBelow: Int = 70,
    val coolReadyFrom: Int = 85,
    val forceCoolant: Boolean = false,
    // turbo
    val loadThreshold: Int = 70,
    val rpmThreshold: Int = 3500,
    val speedThreshold: Int = 150,
    val windowMin: Int = 5,
    val cooldownMinSec: Int = 30,
    val cooldownMaxSec: Int = 90,
    val minHardSec: Int = 10,
    val fullHardSec: Int = 120,
    val idleRpmMax: Int = 1300,
    // bublina
    /** Floating badge over other apps. Off by default: on the phone the data goes to Android Auto via the YT Music patch. */
    val overlayEnabled: Boolean = false,
    val shape: BubbleShape = BubbleShape.PILL,
    val themeName: String = ThemePreset.TRAFFIC.name,
    val theme: BadgeTheme = ThemePreset.TRAFFIC.theme,
    /** Language of the status words (EASY/ALMOST/PUSH, or Slovak JEMNE/SKORO/ŠLIAP). */
    val lang: Lang = Lang.EN,
    /** True once the user picked the language. Settings saved by 2.0 (Slovak default) lack it and switch to English. */
    val langChosen: Boolean = false,
    /** Share the live state with other apps (YT Music patch) via broadcast + ContentProvider. */
    val publishState: Boolean = true,
    /** Adapter registered with Android's companion-device manager: Android wakes the app when it shows up. */
    val companionAddress: String = "",
    val pillItems: List<PillItem> = listOf(PillItem.TEMP, PillItem.RPM, PillItem.TURBO),
    val labelMode: LabelMode = LabelMode.ICONS,
    val hideBadgeOnDashboard: Boolean = true,
    val keepScreenOn: Boolean = true,
    val bubbleSizeDp: Int = 52,
    val opacity: Int = 85,
    val snapToEdge: Boolean = true,
    val posX: Int = -1,
    val posY: Int = -1,
    val vibrate: Boolean = true,
    val sound: Boolean = true,
    // autoštart
    val autoStartBoot: Boolean = true,
    val autoStartPower: Boolean = false,
    val autoStartBt: Boolean = false,
    // vlastný PID oleja
    val customEnabled: Boolean = false,
    val customHeader: String = "",
    val customCea: String = "",
    val customCra: String = "",
    val customRequest: String = "",
    val customRespPrefix: String = "",
    val customFormula: String = "A-40",
    // diagnostika
    val verboseLog: Boolean = false,
) {
    fun cooldownConfig() = CooldownConfig(
        loadThreshold = loadThreshold,
        rpmThreshold = rpmThreshold,
        speedThreshold = speedThreshold,
        windowSec = windowMin * 60,
        minSec = cooldownMinSec,
        maxSec = cooldownMaxSec.coerceAtLeast(cooldownMinSec),
        minHardSec = minHardSec,
        fullHardSec = fullHardSec,
        idleRpmMax = idleRpmMax,
    )
}

/** Nastavenia v SharedPreferences (JSON), sprístupnené ako StateFlow. */
object Prefs {
    private const val KEY = "settings_json"
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private var sp: SharedPreferences? = null
    private val _flow = MutableStateFlow(AppSettings())
    val flow: StateFlow<AppSettings> = _flow
    val current: AppSettings get() = _flow.value

    @Synchronized
    fun init(ctx: Context) {
        if (sp != null) return
        val p = ctx.getSharedPreferences("turboready", Context.MODE_PRIVATE)
        sp = p
        _flow.value = p.getString(KEY, null)
            ?.let { runCatching { json.decodeFromString(AppSettings.serializer(), it) }.getOrNull() }
            ?.let { if (it.langChosen) it else it.copy(lang = Lang.EN) }
            ?: AppSettings()
    }

    @Synchronized
    fun update(f: (AppSettings) -> AppSettings) {
        val n = f(_flow.value)
        if (n == _flow.value) return
        _flow.value = n
        sp?.edit()?.putString(KEY, json.encodeToString(AppSettings.serializer(), n))?.apply()
    }
}

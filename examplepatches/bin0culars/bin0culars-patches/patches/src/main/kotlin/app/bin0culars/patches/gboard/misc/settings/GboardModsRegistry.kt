package app.bin0culars.patches.gboard.misc.settings

import app.morphe.patcher.patch.PatchException

enum class GboardModsSection(val id: String, val title: String, val summary: String) {
    VOICE("voice", "Voice typing", "Rambler and voice typing"),
    TYPING("typing", "Typing", "Keys, correction and gestures"),
    LAYOUT("layout", "Layout", "Keyboard size and position"),
    CLIPBOARD("clipboard", "Clipboard", "Clipboard history and pasting"),
    PRIVACY("privacy", "Privacy", "Telemetry and data Gboard keeps"),
    APPEARANCE("appearance", "Appearance", "How the keyboard looks"),
    MISC("misc", "Other", "Everything else"),
}

enum class GboardSliderType { STRING, LONG, DOUBLE }

data class GboardSlider(
    val min: Int,
    val max: Int,
    val step: Int,
    val default: Int,
    val format: String,
)

data class GboardSliderValue(
    val type: GboardSliderType,
    val scale: Double = 1.0,
)

data class GboardFlagOverride(
    val name: String,
    val value: Any,
)

data class GboardModsSetting(
    val key: String,
    val section: GboardModsSection,
    val title: String,
    val summary: String,
    val aiHint: String = "",
    val default: Boolean = false,
    val order: Int = 100,
    val textPref: String? = null,
    val textTitle: String = "",
    val textHint: String = "",
    val slider: GboardSlider? = null,
    val flags: List<GboardFlagOverride>,
)

private val identifierRegex = Regex("^[a-z0-9_]+$")
private val forbiddenStringChars = charArrayOf('|', ';', '=', '\n', '\r')
private val forbiddenFormatChars = charArrayOf('|', ';', '\n', '\r')
internal val registeredSettings = mutableListOf<GboardModsSetting>()

private fun flagError(flag: GboardFlagOverride): String? = when {
    !identifierRegex.matches(flag.name) ->
        "Flag name '${flag.name}' must match [a-z0-9_]+"

    flag.value !is Boolean &&
        flag.value !is Long &&
        flag.value !is Double &&
        flag.value !is String &&
        flag.value !is GboardSliderValue ->
        "Flag '${flag.name}' has unsupported value type ${flag.value::class.simpleName}"

    flag.value is String && flag.value.any { it in forbiddenStringChars } ->
        "String flag '${flag.name}' cannot contain '|', ';', '=' or newline"

    flag.value is GboardSliderValue && (!flag.value.scale.isFinite() || flag.value.scale <= 0.0) ->
        "Slider flag '${flag.name}' must have scale > 0"

    else -> null
}

private fun sliderError(key: String, slider: GboardSlider): String? = when {
    slider.min >= slider.max ->
        "Slider for '$key' must have min < max"

    slider.step <= 0 ->
        "Slider for '$key' must have step > 0"

    (slider.max - slider.min) % slider.step != 0 ->
        "Slider range for '$key' must be divisible by step"

    slider.default !in slider.min..slider.max || (slider.default - slider.min) % slider.step != 0 ->
        "Slider default for '$key' must be in range and aligned to step"

    !slider.format.contains("%d") ->
        "Slider format for '$key' must contain '%d'"

    slider.format.any { it in forbiddenFormatChars } ->
        "Slider format for '$key' cannot contain '|', ';' or newline"

    else -> null
}

private fun sliderBindingError(setting: GboardModsSetting): String? = when {
    setting.slider == null && setting.flags.any { it.value is GboardSliderValue } ->
        "Setting '${setting.key}' uses GboardSliderValue without a slider"

    setting.slider != null && setting.flags.none { it.value is GboardSliderValue } ->
        "Setting '${setting.key}' defines a slider without any GboardSliderValue flag"

    else -> null
}

private fun settingError(setting: GboardModsSetting): String? = when {
    !identifierRegex.matches(setting.key) ->
        "Setting key '${setting.key}' must match [a-z0-9_]+"

    registeredSettings.any { it.key == setting.key } ->
        "Duplicate setting key: '${setting.key}'"

    setting.textPref != null && !identifierRegex.matches(setting.textPref) ->
        "Text pref '${setting.textPref}' must match [a-z0-9_]+"

    setting.aiHint.isNotEmpty() && setting.aiHint.any { it == '\n' || it == '\r' } ->
        "AI hint for '${setting.key}' cannot contain newline characters"

    setting.flags.isEmpty() ->
        "Setting '${setting.key}' must declare at least one flag override"

    else ->
        sliderBindingError(setting)
            ?: setting.slider?.let { sliderError(setting.key, it) }
            ?: setting.flags.firstNotNullOfOrNull(::flagError)
}

fun addGboardModsSetting(setting: GboardModsSetting) {
    settingError(setting)?.let { throw PatchException(it) }
    registeredSettings.add(setting)
}

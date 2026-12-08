package app.bin0culars.patches.reddit.misc.settings

import app.morphe.patcher.patch.PatchException

enum class BinocularsModsSection(val id: String, val title: String, val summary: String) {
    FEED("feed", "Feed", "Filters, grid and feed layout"),
    POSTS("posts", "Posts and comments", "Post screen, side panel and comments"),
    MEDIA("media", "Media viewer", "Full-screen images, galleries and videos"),
    NAVIGATION("navigation", "Navigation bar", "Style, buttons, search and tabs"),
    APPEARANCE("appearance", "Appearance", "Colours and the look of the app"),
    LINKS("links", "Links and sharing", "Opening links and sharing posts"),
    PRIVACY("privacy", "Privacy", "Private browsing and tracking"),
    MISC("misc", "Other", "Everything else"),
    ABOUT("about", "About", "AI search switch and source code"),
}

enum class BinocularsModsGroup(val section: BinocularsModsSection, val id: String, val title: String) {
    NAV_LOOK(BinocularsModsSection.NAVIGATION, "nav_look", "Look"),
    NAV_SIZE(BinocularsModsSection.NAVIGATION, "nav_size", "Size and position"),
    NAV_SEARCH_TABS(BinocularsModsSection.NAVIGATION, "nav_search_tabs", "Search and tabs"),
    NAV_BUTTONS(BinocularsModsSection.NAVIGATION, "nav_buttons", "Buttons"),
    NAV_BEHAVIOUR(BinocularsModsSection.NAVIGATION, "nav_behaviour", "Behaviour"),
}

data class BinocularsModsChoice(val value: String, val label: String)

data class BinocularsModsTextChoice(val value: String, val hint: String)

data class BinocularsModsSlider(
    val min: Int,
    val max: Int,
    val step: Int,
    val unit: String,
    val default: Int,
)

data class BinocularsModsSetting(
    val key: String,
    val section: BinocularsModsSection,
    val title: String,
    val summary: String,
    val aiHint: String? = null,
    val default: Boolean = false,
    val parentKey: String? = null,
    val choices: List<BinocularsModsChoice> = emptyList(),
    val defaultChoice: String? = null,
    val textChoice: BinocularsModsTextChoice? = null,
    val slider: BinocularsModsSlider? = null,
    val group: BinocularsModsGroup? = null,
    val customRow: String? = null,
    val restartRequired: Boolean = true,
)

private val keyRegex = Regex("^[a-z0-9_]+$")
private val classNameRegex = Regex("^[A-Za-z0-9_.\$]+$")
internal val registeredSettings = mutableListOf<BinocularsModsSetting>()
internal val registeredStrings = linkedMapOf<String, String>()

private fun customRowError(customRow: String, setting: BinocularsModsSetting): String? = when {
    setting.choices.isNotEmpty() || setting.slider != null -> "Custom row setting cannot have choices or slider"
    !classNameRegex.matches(customRow) -> "Invalid custom row class name '$customRow'"
    else -> null
}

private fun sliderError(setting: BinocularsModsSetting, slider: BinocularsModsSlider): String? = when {
    setting.choices.isNotEmpty() -> "Slider setting cannot have choices"
    slider.step <= 0 -> "Slider step must be greater than 0"
    slider.min >= slider.max -> "Slider min must be less than max"
    (slider.max - slider.min) % slider.step != 0 -> "Slider range (max - min) must be divisible by step"
    slider.default !in slider.min..slider.max -> "Slider default must be within min..max"
    slider.unit.contains('|') || slider.unit.contains(',') -> "Slider unit cannot contain '|' or ','"
    else -> null
}

private fun settingError(setting: BinocularsModsSetting): String? = when {
    !keyRegex.matches(setting.key) -> "Setting key '${setting.key}' must match [a-z0-9_]+"

    registeredSettings.any { it.key == setting.key } -> "Duplicate setting key: '${setting.key}'"

    setting.group != null && setting.group.section != setting.section ->
        "Group '${setting.group.id}' belongs to another section: '${setting.key}'"

    setting.textChoice != null && setting.choices.none { it.value == setting.textChoice.value } ->
        "Text choice must be one of the choices: '${setting.key}'"

    else -> setting.customRow?.let { customRowError(it, setting) }?.let { "$it: '${setting.key}'" }
        ?: setting.slider?.let { sliderError(setting, it) }?.let { "$it: '${setting.key}'" }
}

fun addBinocularsModsSetting(setting: BinocularsModsSetting) {
    settingError(setting)?.let { throw PatchException(it) }
    registeredSettings.add(setting)
}

fun addBinocularsModsString(name: String, value: String) {
    if (!name.startsWith("bin0culars_")) {
        throw PatchException("String name '$name' must start with 'bin0culars_'")
    }
    if (name in registeredStrings) {
        throw PatchException("Duplicate string name: '$name'")
    }
    registeredStrings[name] = value
}

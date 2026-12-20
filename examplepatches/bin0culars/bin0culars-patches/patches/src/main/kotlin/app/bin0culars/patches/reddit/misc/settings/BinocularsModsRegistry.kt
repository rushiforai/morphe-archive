package app.bin0culars.patches.reddit.misc.settings

import app.morphe.patcher.patch.PatchException

enum class BinocularsModsSection(
    val id: String,
    val title: String,
    val summary: String,
    val parent: BinocularsModsSection? = null,
) {
    FEED("feed", "Feed", "Home tabs, refresh, layout and filters"),
    POSTS("posts", "Posts", "Buttons, gestures and reading"),
    COMMENTS("comments", "Comments", "Bots, indent lines, collapsing and replying"),
    MEDIA("media", "Media", "Media viewer, video and downloads"),
    NAVIGATION("navigation", "Navigation bar", "Style, buttons, search, top bar and sidebar"),
    APPEARANCE("appearance", "Appearance", "Colours, screen, popups and banners"),
    THEME_COLORS(
        "theme_colors",
        "Advanced colors",
        "Each color on its own, Material You strength and the wallpaper button",
        APPEARANCE,
    ),
    LINKS("links", "Links and sharing", "Opening links and sharing posts"),
    PRIVACY("privacy", "Privacy", "Private browsing and tracking"),
    INBOX("inbox", "Inbox and chat", "Chats and notifications"),
    MISC("misc", "Other", "Everything else"),
    ABOUT("about", "About", "AI search, settings name and source code"),
}

enum class BinocularsModsGroup(val section: BinocularsModsSection, val id: String, val title: String) {
    FEED_TABS(BinocularsModsSection.FEED, "feed_tabs", "Home tabs"),
    FEED_REFRESH(BinocularsModsSection.FEED, "feed_refresh", "Refresh and scrolling"),
    FEED_LAYOUT(BinocularsModsSection.FEED, "feed_layout", "Layout"),
    FEED_FILTERS(BinocularsModsSection.FEED, "feed_filters", "Filters"),
    POSTS_BUTTONS(BinocularsModsSection.POSTS, "posts_buttons", "Buttons"),
    POSTS_GESTURES(BinocularsModsSection.POSTS, "posts_gestures", "Gestures and controls"),
    POSTS_READING(BinocularsModsSection.POSTS, "posts_reading", "Reading"),
    COMMENTS_DISPLAY(BinocularsModsSection.COMMENTS, "comments_display", "Display"),
    COMMENTS_COLLAPSING(BinocularsModsSection.COMMENTS, "comments_collapsing", "Collapsing"),
    COMMENTS_REPLYING(BinocularsModsSection.COMMENTS, "comments_replying", "Replying"),
    MEDIA_VIEWER(BinocularsModsSection.MEDIA, "media_viewer", "Media viewer"),
    MEDIA_VIDEO(BinocularsModsSection.MEDIA, "media_video", "Video"),
    MEDIA_DOWNLOADS(BinocularsModsSection.MEDIA, "media_downloads", "Downloads"),
    NAV_LOOK(BinocularsModsSection.NAVIGATION, "nav_look", "Look"),
    NAV_SIZE(BinocularsModsSection.NAVIGATION, "nav_size", "Size and position"),
    NAV_SEARCH_TABS(BinocularsModsSection.NAVIGATION, "nav_search_tabs", "Search and tabs"),
    NAV_BUTTONS(BinocularsModsSection.NAVIGATION, "nav_buttons", "Buttons"),
    NAV_BEHAVIOUR(BinocularsModsSection.NAVIGATION, "nav_behaviour", "Behaviour"),
    NAV_TOP_BAR(BinocularsModsSection.NAVIGATION, "nav_top_bar", "Top bar"),
    NAV_SIDEBAR(BinocularsModsSection.NAVIGATION, "nav_sidebar", "Sidebar"),
    APPEARANCE_THEME(BinocularsModsSection.APPEARANCE, "appearance_theme", "Theme"),
    APPEARANCE_SCREEN(BinocularsModsSection.APPEARANCE, "appearance_screen", "Screen"),
    APPEARANCE_POPUPS(BinocularsModsSection.APPEARANCE, "appearance_popups", "Popups and banners"),
    THEME_COLORS_WALLPAPER(BinocularsModsSection.THEME_COLORS, "theme_colors_wallpaper", "Wallpaper colors"),
    THEME_COLORS_BACKGROUNDS(BinocularsModsSection.THEME_COLORS, "theme_colors_backgrounds", "Backgrounds"),
    THEME_COLORS_ACCENT(BinocularsModsSection.THEME_COLORS, "theme_colors_accent", "Accent"),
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
    val blockedByKey: String? = null,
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

fun addBinocularsModsSetting(setting: BinocularsModsSetting, afterKey: String? = null) {
    settingError(setting)?.let { throw PatchException(it) }
    val index = afterKey?.let { key -> registeredSettings.indexOfFirst { it.key == key } } ?: -1
    if (index >= 0) {
        registeredSettings.add(index + 1, setting)
    } else {
        registeredSettings.add(setting)
    }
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

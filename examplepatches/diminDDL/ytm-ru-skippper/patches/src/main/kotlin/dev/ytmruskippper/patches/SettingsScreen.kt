package dev.ytmruskippper.patches

import app.morphe.patcher.patch.resourceFile

/**
 * The official Morphe Settings patch merges this file into Settings > Morphe while it finalizes,
 * then deletes it. That is how a separate bundle adds preferences to the Morphe screen.
 */
private const val ADD_ON_PREFERENCES = "morphe_addon_prefs.xml"
private const val ROOT_TAG = "morphe-add-on-preferences"
private const val EXTENSION_CLASSES = "dev.ytmruskippper.skipper"
private const val MORPHE_PREFERENCES = "app.morphe.extension.shared.settings.preference"

/**
 * Declares the Settings > Morphe > Auto-skip screen. The keys match MorpheSettings.java,
 * which registers the settings the preferences read and write.
 */
internal fun addSettingsScreen() {
    val screen = element(
        "PreferenceScreen", "ytm_ru_skip_screen", "Auto-skip",
        // Also shows the icon of the screen.
        element(
            "$EXTENSION_CLASSES.IconCategory", "ytm_ru_skip_category_general", "General",
            switch(
                "ytm_ru_skip_enabled", "Enable auto-skip",
                on = "Tracks that match the rules below are skipped",
                off = "Tracks are not skipped",
            ),
            switch(
                "ytm_ru_skip_toast", "Show skip toast",
                on = "A toast names each skipped track and why",
                off = "Tracks are skipped silently",
            ),
            switch(
                "ytm_ru_skip_flags", "Show artist flags",
                on = "Now Playing shows a flag beside each artist, using MusicBrainz",
                off = "Now Playing shows artists without flags",
            ),
            switch(
                "ytm_ru_skip_status_icons", "Show lookup status icons",
                on = "An icon shows a lookup in progress, an unknown artist or country, or a failed lookup",
                off = "Artists without a known country show nothing",
            ),
        ),
        category(
            "ytm_ru_skip_category_rules", "Rules",
            switch(
                "ytm_ru_skip_title_markers", "Skip russian titles",
                on = "Titles containing ы, э or ъ are skipped",
                off = "Titles are not checked for russian letters",
            ),
            switch(
                "ytm_ru_skip_keep_ukrainian", "Keep Ukrainian titles",
                on = "Titles containing і, ї, є or ґ are never skipped by country",
                off = "Ukrainian titles are checked like any other",
            ),
            switch(
                "ytm_ru_skip_country_lookup", "Skip by artist country",
                on = "Artists are looked up on MusicBrainz",
                off = "Artist countries are not checked",
            ),
            text(
                "ytm_ru_skip_blocked_countries", "Blocked countries",
                "Country codes, separated by commas. For example: RU, BY", inputType = "textCapCharacters",
            ),
        ),
        category(
            "ytm_ru_skip_category_lists", "Artist lists",
            text(
                "ytm_ru_skip_always_keep", "Never skip",
                "Artist names, one per line. Overrides every other rule", inputType = "textMultiLine",
            ),
            text(
                "ytm_ru_skip_always_skip", "Always skip",
                "Artist names, one per line, skipped regardless of country", inputType = "textMultiLine",
            ),
        ),
        category(
            "ytm_ru_skip_category_timing", "Timing",
            text(
                "ytm_ru_skip_delay_seconds", "Skip delay",
                "Seconds to play a matching track before skipping it (0 to 60)", inputType = "number",
            ),
            text(
                "ytm_ru_skip_lookup_window_seconds", "Country lookup time limit",
                "Seconds into a track after which a late country result no longer skips it (3 to 120)",
                inputType = "number",
            ),
        ),
        category(
            "ytm_ru_skip_category_back", "Going back",
            switch(
                "ytm_ru_skip_allow_back", "Play tracks you go back to",
                on = "Going back to a skipped track repeatedly plays it",
                off = "Matching tracks are skipped every time",
            ),
            text(
                "ytm_ru_skip_backs_to_allow", "Times to go back",
                "How many times to go back to a skipped track before it plays (1 to 10)", inputType = "number",
            ),
        ),
        category(
            "ytm_ru_skip_category_cache", "Artist cache",
            switch(
                "ytm_ru_skip_cache", "Remember artists",
                on = "MusicBrainz results are stored on this device",
                off = "MusicBrainz results are forgotten when the app closes",
            ),
            switch(
                "ytm_ru_skip_cache_prefill", "Prepare my playlists",
                on = "Artists in your library's playlists are looked up in the background over several days, on Wi-Fi",
                off = "Artists are only looked up when they play",
            ),
            text(
                "ytm_ru_skip_cache_ttl_days", "Forget unused artists",
                "Days after an artist last played. Playing the artist again restarts the time (1 to 3650)",
                inputType = "number",
            ),
            text(
                "ytm_ru_skip_cache_max_age_days", "Confirm artists again",
                "Days after which a stored country is checked with MusicBrainz again (1 to 3650)",
                inputType = "number",
            ),
            element(
                "PreferenceScreen", "ytm_ru_skip_stats_screen", "Statistics and clearing",
                category(
                    "ytm_ru_skip_category_stats_cache", "Artist cache",
                    status("ytm_ru_skip_stats_artists", "Stored artists"),
                    status("ytm_ru_skip_stats_countries", "Countries"),
                    status("ytm_ru_skip_stats_lookups", "Lookups"),
                    status("ytm_ru_skip_stats_storage", "Storage"),
                ),
                category(
                    "ytm_ru_skip_category_stats_prefill", "Prepare my playlists",
                    status("ytm_ru_skip_stats_prefill_state", "Status"),
                    status("ytm_ru_skip_stats_prefill_progress", "Progress"),
                    status("ytm_ru_skip_stats_prefill_pace", "Pace"),
                ),
                category(
                    "ytm_ru_skip_category_stats_clear", "Clearing",
                    element(
                        "$EXTENSION_CLASSES.ClearCachePreference", "ytm_ru_skip_clear_cache", "Clear the cache",
                        attributes = mapOf("summary" to "Deletes all stored artists and the statistics"),
                    ),
                ),
                attributes = mapOf("summary" to "What is stored, and how far your playlists are"),
            ),
        ),
    )
    // IconCategory shows one of these, depending on the icon style in the Morphe settings.
    listOf("ytm_ru_skip_screen.xml", "ytm_ru_skip_screen_bold.xml").forEach { icon ->
        val source = checkNotNull(IconResources.javaClass.getResourceAsStream("/skipper/drawable/$icon"))
        source.use { resourceFile("res/drawable/$icon").writeBytes(it.readBytes()) }
    }

    // A <screen> without a key or "after" attribute is added to the root of Settings > Morphe.
    val declaration = "<screen>$screen</screen>"

    // Another add-on bundle may have declared its preferences already.
    val file = resourceFile(ADD_ON_PREFERENCES)
    val closingTag = "</$ROOT_TAG>"
    val existing = if (file.exists()) file.readText() else ""
    file.writeText(
        if (closingTag in existing) {
            existing.replace(closingTag, "$declaration$closingTag")
        } else {
            """<?xml version="1.0" encoding="utf-8"?>""" +
                """<$ROOT_TAG xmlns:android="http://schemas.android.com/apk/res/android">$declaration$closingTag"""
        }
    )
}

private object IconResources

private fun category(key: String, title: String, vararg children: String) =
    element("PreferenceCategory", key, title, *children)

private fun status(key: String, title: String) = element("$EXTENSION_CLASSES.StatusPreference", key, title)

private fun switch(key: String, title: String, on: String, off: String) =
    element(
        "$MORPHE_PREFERENCES.BooleanSettingPreference", key, title,
        attributes = mapOf("summaryOn" to on, "summaryOff" to off),
    )

private fun text(key: String, title: String, summary: String, inputType: String) =
    element(
        "$MORPHE_PREFERENCES.ResettableEditTextPreference", key, title,
        attributes = mapOf("summary" to summary, "inputType" to inputType),
    )

private fun element(
    tag: String,
    key: String,
    title: String,
    vararg children: String,
    attributes: Map<String, String> = emptyMap(),
): String {
    val allAttributes = mapOf("key" to key, "title" to title) + attributes
    val attributeText = allAttributes.entries.joinToString("") { (name, value) ->
        """ android:$name="${escapeXml(value)}""""
    }
    return if (children.isEmpty()) "<$tag$attributeText/>"
    else "<$tag$attributeText>${children.joinToString("")}</$tag>"
}

private fun escapeXml(value: String) = value
    .replace("&", "&amp;")
    .replace("<", "&lt;")
    .replace(">", "&gt;")
    .replace("\"", "&quot;")

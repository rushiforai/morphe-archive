package io.github.forsigh.waze

/**
 * Which patches this build actually carries.
 *
 * Each patch marks itself as it runs; `forsighSettingsPatch` emits the collected set as
 * `ConfigManager.uaPresent()`. The screen lists the whole catalogue and greys out anything this APK
 * does not contain, so a row can never pretend to be a switch it cannot act on.
 */
internal object Presence {
    val ids = LinkedHashSet<String>()
}

internal fun markPresent(id: String) {
    Presence.ids += id
}

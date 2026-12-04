package app.morphe.patches.music.utils.settings

internal enum class CategoryType(val value: String, var added: Boolean) {
    GENERAL("general", false),
    ACCOUNT("account", false),
    ACTION_BAR("action_bar", false),
    ADS("ads", false),
    FEED("feed", false),
    FLYOUT("flyout", false),
    LYRICS("lyrics", false),
    NAVIGATION("navigation", false),
    PLAYER("player", false),
    VIDEO("video", false),
    RETURN_YOUTUBE_DISLIKE("ryd", false),
    RETURN_YOUTUBE_USERNAME("return_youtube_username", false),
    SPONSOR_BLOCK("sb", false),
    // modified by lavinhoque33, 2026-10-17: own top level screen for the Morphe Scrobbling port.
    SCROBBLING("scrobbling", false),
    // modified by lavinhoque33, 2026-12-02: own top level screen for the Morphe Discord Rich Presence port.
    DISCORD_RPC("discord_rpc", false),
    MISC("misc", false)
}
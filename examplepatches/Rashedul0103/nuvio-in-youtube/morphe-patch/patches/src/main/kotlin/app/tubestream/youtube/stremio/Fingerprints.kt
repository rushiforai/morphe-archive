package app.tubestream.youtube.stremio

/**
 * YouTube's main activity class name is unobfuscated across YouTube 19.x / 20.x / 21.x.
 * Hooking MainActivity lifecycle guarantees our logo tap listener + Window.Callback
 * top-left logo interceptor and theme sync attach reliably on EVERY branding variant
 * (YouTube, Premium, Music, or any custom Morphe header image/text) — including
 * Litho/Canvas headers where no standalone ImageView exists.
 *
 * Placement strategy: Top-Left Logo Tap (zero visual change; survives Morphe Custom Branding)
 *
 * Note: Former string-based fingerprints (TopBarLogoFingerprint, PlayerCaptionButtonFingerprint,
 * PlayerSettingsMenuFingerprint, YouTubeThemeCheckFingerprint) were removed because their
 * guessed string literals did not exist in YouTube 21.35.448 and they passed the wrong
 * Smali register ({p0} instead of {p1}). Theme sync now runs inside onHostActivityResume,
 * and CC/Settings/Next controls are wired directly inside YouTubeStyledPlayerActivity.
 */
internal object MainActivityTargets {
    val ACTIVITY_DESCRIPTORS = listOf(
        "Lcom/google/android/apps/youtube/app/watchwhile/MainActivity;",
        "Lcom/google/android/apps/youtube/app/watchwhile/WatchWhileActivity;",
    )

    val LIFECYCLE_METHODS = listOf(
        Triple("onResume", emptyList<String>(), "V"),
        Triple("onPostCreate", listOf("Landroid/os/Bundle;"), "V"),
        Triple("onStart", emptyList<String>(), "V"),
        Triple("onCreate", listOf("Landroid/os/Bundle;"), "V"),
    )
}


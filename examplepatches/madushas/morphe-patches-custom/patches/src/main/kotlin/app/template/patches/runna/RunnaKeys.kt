package app.template.patches.runna

/**
 * Runna Morphe switch keys. Mirrors the Java constants in
 * extensions/extension/src/main/java/app/template/extension/runna/RunnaSettings.java —
 * keep both sides in sync (the Java side is what the runtime reads, this side is what
 * the patch stamps).
 */
internal object RunnaKeys {
    const val PRO_UNLOCK = "runna_pro_unlock"
    const val EMBRACE = "runna_disable_embrace"
    const val ITERABLE = "runna_disable_iterable"
    const val APPSFLYER = "runna_disable_appsflyer"
    const val MIXPANEL = "runna_disable_mixpanel"
    const val SENTRY = "runna_disable_sentry"
    const val EXPO_OTA = "runna_disable_expo_ota"
    const val FIREBASE_ANALYTICS = "runna_firebase_analytics"
    const val FACEBOOK_EVENTS = "runna_facebook_events"
    const val INTERCOM_EVENTS = "runna_intercom_events"
    const val THEME_COLORS = "runna_theme_colors"
    const val OVERLAY_COLORS = "runna_overlay_colors"
}

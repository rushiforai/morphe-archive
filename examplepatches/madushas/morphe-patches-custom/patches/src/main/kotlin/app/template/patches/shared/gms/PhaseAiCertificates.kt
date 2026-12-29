package app.template.patches.shared.gms

/**
 * Current original signing certificates for Phase AI targets.
 *
 * Morphe's merge step can expose only a rotated app's legacy signer. MicroG must receive
 * the current API 33+ signer instead, so these app-specific values take precedence over
 * best-effort extraction from the merged input APK.
 */
internal val PHASE_AI_ORIGINAL_CERT_SHA1 = mapOf(
    "ai.x.grok" to "42CDE14DA713B364F9713357CD88B04AD4C03534",
    "com.deepseek.chat" to "CA2378D73740D0010D2C4BCE7EEF948B32FEF14B",
    "com.getliner.liner" to "1274C2CD750EDFCBBCA3C108B3B22F47D2795764",
    "com.google.android.apps.pixel.creativeassistant" to "7E0780659ACF87D33F371C18ABE78FB456BB4FED",
    "com.moonshot.kimichat" to "719C4F188025E46059B9A24686B23AC3B7D91319",
    "com.minimax.ai" to "7925E44ED9B8AEEC12D03983CAA9F335FCA0AC84",
    "com.strava" to "0B2B63B14D04BD13FC14C75AADC1B1FA0E446337",
    "com.runbuddy.prod" to "0B2B63B14D04BD13FC14C75AADC1B1FA0E446337",
    "com.vmi.apneo.android" to "C2E8028009669D02C25BFE775A62328191F3C6C2",
    "pdb.app" to "C2E08ED0BC51BAFE0576E317336F2C244335577E",
)

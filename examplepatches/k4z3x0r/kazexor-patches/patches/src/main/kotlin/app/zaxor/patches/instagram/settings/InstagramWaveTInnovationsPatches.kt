// patches/src/main/kotlin/app/zaxor/patches/instagram/settings/InstagramWaveTInnovationsPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 10 Brand-New Original Wave T Instagram X0R Flagship Innovations
// Zero hardcoded obfuscated class names and zero hardcoded resource hex IDs.

package app.zaxor.patches.instagram.settings

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_MEDIA
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_PRIVACY
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_REELS
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_SETTINGS
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureInstagramLifecycleHooked
import app.zaxor.patches.instagram.shared.ensureMediaBridges
import app.zaxor.patches.instagram.shared.ensureParsedFeedItemFilterHook
import app.zaxor.patches.instagram.shared.ensureReelsPageFilterHook
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.ensureWaveOAbrQualityHook
import app.zaxor.patches.instagram.shared.ensureWaveODirectThreadHooks
import app.zaxor.patches.instagram.shared.ensureWaveOMediaExtraBridges
import app.zaxor.patches.instagram.shared.ensureWaveOPlayerHooks
import app.zaxor.patches.instagram.shared.ensureWaveTSavedCollectionHook
import app.zaxor.patches.instagram.shared.ensureWaveTUrlHandlerHook
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

// ── Innovation T1: Reels Audio-Only Focus & Podcast Mode ─────────────────────

@Suppress("unused")
val reelsAudioOnlyFocusPatch = bytecodePatch(
    name = "Reels Audio-Only Focus and Podcast mode",
    description = "Steps video ABR bitrate down to minimum while preserving crisp full-fidelity audio so you can listen to podcast/music Reels with up to 75% less data and battery. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOAbrQualityHook()
        ensureWaveOPlayerHooks()
        markInstagramFeatureApplied(InstagramFeatureId.REELS_AUDIO_ONLY_FOCUS)
    }
}

// ── Innovation T2: Smart Daily Reels Time Budget ─────────────────────────────

@Suppress("unused")
val dailyReelsTimeBudgetPatch = bytecodePatch(
    name = "Smart Daily Reels time budget",
    description = "Tracks your daily Reels minutes on-device and softly blocks Reels discovery once your allowance is spent while keeping Direct Messages 100% open. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        ensureReelsPageFilterHook()
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.DAILY_REELS_TIME_BUDGET)
    }
}

// ── Innovation T3: Media Resolution, Codec & CDN Metadata Inspector ──────────

@Suppress("unused")
val mediaMetadataInspectorPatch = bytecodePatch(
    name = "Media resolution, codec and CDN metadata inspector",
    description = "Captures live media width/height, aspect ratio, video codec, duration, and CDN host for inspection inside your X0R Diagnostics Hub. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureMediaBridges()
        ensureWaveOMediaExtraBridges()
        markInstagramFeatureApplied(InstagramFeatureId.MEDIA_METADATA_INSPECTOR)
    }
}

// ── Innovation T4: DM Link Phishing & Lookalike Domain Shield ────────────────

@Suppress("unused")
val dmPhishingLinkShieldPatch = bytecodePatch(
    name = "DM link phishing and lookalike domain shield",
    description = "Inspects incoming deep-links and shared URLs in linear time O(N) for Punycode, mixed-script homoglyphs, raw IP hosts, shorteners, and impersonated Meta login paths. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveTUrlHandlerHook()
        ensureWaveODirectThreadHooks()
        markInstagramFeatureApplied(InstagramFeatureId.DM_PHISHING_LINK_SHIELD)
    }
}

// ── Innovation T5: DM Sensitive Secret & Token Leak Guard ────────────────────

@Suppress("unused")
val dmSecretLeakGuardPatch = bytecodePatch(
    name = "DM sensitive secret and token leak guard",
    description = "Locally scans outbound DM text in linear time O(N) for AWS keys, GitHub tokens, API secrets, Bearer JWTs, PEM keys, and Luhn payment card numbers before you accidentally leak them. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveODirectThreadHooks()
        markInstagramFeatureApplied(InstagramFeatureId.DM_SECRET_LEAK_GUARD)
    }
}

// ── Innovation T6: Comment & Caption Keyword Mute Filter ─────────────────────

@Suppress("unused")
val commentKeywordMuteFilterPatch = bytecodePatch(
    name = "Comment and caption keyword mute filter",
    description = "Hides spam, spoilers, and unwanted comments or posts matching your custom linear-time keyword mute rules (ReDoS-proof, zero regex backtracking). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureParsedFeedItemFilterHook()
        ensureWaveOMediaExtraBridges()
        markInstagramFeatureApplied(InstagramFeatureId.COMMENT_KEYWORD_MUTE_FILTER)
    }
}

// ── Innovation T7: High-Contrast Dyslexia & Reader Caption Typography ────────

@Suppress("unused")
val dyslexiaReaderCaptionsPatch = bytecodePatch(
    name = "High-contrast reader spacing for long captions",
    description = "Applies generous 1.28x line spacing and subtle letter spacing to multi-line captions for comfortable, low-fatigue reading accessibility. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.DYSLEXIA_READER_CAPTIONS)
    }
}

// ── Innovation T8: Offline Saved-Collections Markdown Exporter ───────────────

@Suppress("unused")
val savedCollectionsExporterPatch = bytecodePatch(
    name = "Offline Saved-Collections Markdown exporter",
    description = "Hooks SavedCollection structurally to record viewed Saved Collection items locally and export clean Markdown lists with sanitized URLs directly from X0R Tools. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureMediaBridges()
        ensureWaveTSavedCollectionHook()
        markInstagramFeatureApplied(InstagramFeatureId.SAVED_COLLECTIONS_EXPORTER)
    }
}

// ── Innovation T9: Hardware ColorMatrix Grayscale Bedtime Filter ─────────────

@Suppress("unused")
val grayscaleBedtimeFilterPatch = bytecodePatch(
    name = "Grayscale bedtime wind-down color filter",
    description = "Applies a reversible hardware-accelerated ColorMatrix monochrome filter to Instagram windows to reduce late-night visual overstimulation. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.GRAYSCALE_BEDTIME_FILTER)
    }
}

// ── Innovation T10: One-Tap Curated X0R Quick-Profile Preset Switcher ────────

@Suppress("unused")
val quickProfilePresetsEnginePatch = bytecodePatch(
    name = "One-tap X0R Quick-Profile preset switcher",
    description = "Atomically switches Instagram X0R between Minimalist, Stealth Ghost Max, Creator HD Studio, and Balanced X0R curated profiles with instant snapshot rollback. [Toggle in Settings: Live]",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.QUICK_PROFILE_PRESETS_ENGINE)
    }
}

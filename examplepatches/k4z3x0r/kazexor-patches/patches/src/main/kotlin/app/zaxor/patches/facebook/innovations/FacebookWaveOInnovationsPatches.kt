// patches/src/main/kotlin/app/zaxor/patches/facebook/innovations/FacebookWaveOInnovationsPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 12 Original KazeXor Facebook Innovations (100% Local, Non-Root, Zero-Redex)

package app.zaxor.patches.facebook.innovations

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.zaxor.patches.facebook.settings.facebookSettingsMenuPatch
import app.zaxor.patches.facebook.shared.FacebookConstants.CATEGORY_INNOVATIONS
import app.zaxor.patches.facebook.shared.FacebookConstants.COMPATIBILITY_FACEBOOK
import app.zaxor.patches.facebook.shared.FacebookConstants.WAVE_O_INNOVATIONS_HOOKS_CLASS
import app.zaxor.patches.facebook.shared.FacebookFeatureId
import app.zaxor.patches.facebook.shared.ensureFacebookBrowserLiteHooked
import app.zaxor.patches.facebook.shared.ensureFacebookDispatchTouchHooked
import app.zaxor.patches.facebook.shared.ensureFacebookFeedFunnelHooked
import app.zaxor.patches.facebook.shared.ensureFacebookGrootPlayerHooked
import app.zaxor.patches.facebook.shared.ensureFacebookJewelCountHooked
import app.zaxor.patches.facebook.shared.ensureFacebookLifecycleHooked
import app.zaxor.patches.facebook.shared.ensureFacebookPostMenuHooked
import app.zaxor.patches.facebook.shared.ensureFacebookReelPagesHooked
import app.zaxor.patches.facebook.shared.fbHookObjectReturns
import app.zaxor.patches.facebook.shared.findMutableFbMethod
import app.zaxor.patches.facebook.shared.markFacebookFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags

// ==================== 87. Local Reading & Focus Mode ====================

@Suppress("unused")
val facebookFocusReadingModePatch = patch(
    name = "Local Reading & Focus Mode",
    description = "Distraction-free Quiet Feed preset hiding Stories, Reels, and PYMK alongside an optional grayscale ColorMatrix layer on active Activities.",
    default = false,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookLifecycleHooked()
        ensureFacebookFeedFunnelHooked()
        markFacebookFeatureApplied(FacebookFeatureId.FB_FOCUS_READING_MODE)
    }
}

// ==================== 88. Offline Private Bookmark Vault ====================

@Suppress("unused")
val facebookLocalBookmarkVaultPatch = patch(
    name = "Offline Private Bookmark Vault",
    description = "Adds a 'Save to Private Vault (X0R)' action to post menus storing bookmarks locally with JSON export — completely invisible to Meta's Saved graph.",
    default = true,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookLifecycleHooked()
        ensureFacebookPostMenuHooked()
        markFacebookFeatureApplied(FacebookFeatureId.FB_LOCAL_BOOKMARK_VAULT)
    }
}

// ==================== 89. Anti-Doomscroll Session Budget & Reel Limiter ====================

@Suppress("unused")
val facebookDoomscrollGuardPatch = patch(
    name = "Anti-Doomscroll Session Budget & Reel Limiter",
    description = "Tracks daily foreground minutes and Reels played locally via lifecycle & FbGrootPlayer hooks with configurable break reminders.",
    default = false,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookLifecycleHooked()
        ensureFacebookGrootPlayerHooked()
        markFacebookFeatureApplied(FacebookFeatureId.FB_DOOMSCROLL_GUARD)
    }
}

// ==================== 90. Quiet Hours & Scheduled Profile Automator ====================

@Suppress("unused")
val facebookQuietHoursSchedulerPatch = patch(
    name = "Quiet Hours & Scheduled Profile Automator",
    description = "Local time-of-day policy engine automatically elevating quiet-feed, muted videos, hidden Reels dots, and HDR clamping during scheduled hours.",
    default = false,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookLifecycleHooked()
        ensureFacebookFeedFunnelHooked()
        ensureFacebookJewelCountHooked()
        markFacebookFeatureApplied(FacebookFeatureId.FB_QUIET_HOURS_SCHEDULER)
    }
}

// ==================== 91. Spoiler Shield & Auto-Expiring Regex Mutes ====================

@Suppress("unused")
val facebookSpoilerShieldMutesPatch = patch(
    name = "Spoiler Shield & Auto-Expiring Regex Mutes",
    description = "Enhances feed filtering with /regex/i, AND, NOT rules and auto-expiring timestamps (24h/72h/7d) for sports and TV spoiler protection.",
    default = false,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookFeedFunnelHooked()
        markFacebookFeatureApplied(FacebookFeatureId.FB_SPOILER_SHIELD_MUTES)
    }
}

// ==================== 92. Pre-Upload Photo EXIF & GPS Stripper ====================

@Suppress("unused")
val facebookUploadExifStripperPatch = patch(
    name = "Pre-Upload Photo EXIF & GPS Stripper",
    description = "Strips GPS coordinates, camera model, timestamps, and APP1/COM EXIF segments from JPEG bytes before DefaultMediaTranscoder uploads images.",
    default = true,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        val transcoderDesc = "Lcom/facebook/msys/mci/transcoder/DefaultMediaTranscoder;"
        val imageParams = "Ljava/lang/String;DDLjava/lang/String;Ljava/util/Map;"
        val transcoder = classDefByOrNull(transcoderDesc)
            ?: throw PatchException("Facebook EXIF Stripper: $transcoderDesc not found.")
        val photoMethod = transcoder.methods.singleOrNull { m ->
            m.name == "transcodeImage" &&
                m.returnType == "[B" &&
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.joinToString("") { it.toString() } == imageParams &&
                m.implementation != null
        } ?: throw PatchException("Facebook EXIF Stripper: transcodeImage not found on $transcoderDesc.")

        val hooked = fbHookObjectReturns(
            findMutableFbMethod(photoMethod),
            "$WAVE_O_INNOVATIONS_HOOKS_CLASS->stripExifFromUploadedJpegBytes([B)[B",
        )
        if (hooked == 0) {
            throw PatchException("Facebook EXIF Stripper: transcodeImage had no byte[] return sites.")
        }
        markFacebookFeatureApplied(FacebookFeatureId.FB_UPLOAD_EXIF_STRIPPER)
    }
}

// ==================== 93. Video Audio Loudness Normalizer, A-B Loop & Sleep Timer ====================

@Suppress("unused")
val facebookMediaAudioToolsPatch = patch(
    name = "Video Audio Loudness Normalizer & Sleep Timer",
    description = "Attaches Android LoudnessEnhancer to reduce sudden Reels volume blasts and enforces a configurable playback sleep timer on FbGrootPlayer.",
    default = false,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookGrootPlayerHooked()
        markFacebookFeatureApplied(FacebookFeatureId.FB_MEDIA_AUDIO_TOOLS)
    }
}

// ==================== 94. Link Forensics & Clean-URL Preview Sheet ====================

@Suppress("unused")
val facebookLinkForensicsSheetPatch = patch(
    name = "Link Forensics & Clean-URL Preview Sheet",
    description = "Intercepts BrowserLite external links to display unwrapped destination URLs and stripped trackers (fbclid/utm_*/mibextid) before opening.",
    default = false,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookBrowserLiteHooked()
        markFacebookFeatureApplied(FacebookFeatureId.FB_LINK_FORENSICS_SHEET)
    }
}

// ==================== 95. Local Per-Group & VIP Priority Feed Lenses ====================

@Suppress("unused")
val facebookFeedFocusLensesPatch = patch(
    name = "Local Per-Group & VIP Priority Feed Lenses",
    description = "Instant client-side feed lens switcher (All / VIP Authors / Groups Only / Text & Links Only) inside the News Feed funnel with zero signals to Meta.",
    default = false,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookFeedFunnelHooked()
        markFacebookFeatureApplied(FacebookFeatureId.FB_FEED_FOCUS_LENSES)
    }
}

// ==================== 96. Thermal & Low-Battery Adaptive Governor ====================

@Suppress("unused")
val facebookBatteryThermalGovernorPatch = patch(
    name = "Thermal & Low-Battery Adaptive Governor",
    description = "Monitors BatteryManager & Android thermal status to automatically cap video bitrate/resolution, disable autoplay, clamp HDR, and throttle GC under load.",
    default = false,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookLifecycleHooked()
        ensureFacebookGrootPlayerHooked()
        markFacebookFeatureApplied(FacebookFeatureId.FB_BATTERY_THERMAL_GOVERNOR)
    }
}

// ==================== 97. Smart Cache & Media Disk Budget Trimmer ====================

@Suppress("unused")
val facebookSmartCacheTrimmerPatch = patch(
    name = "Smart Cache & Media Disk Budget Trimmer",
    description = "Background LRU cache trimmer keeping Facebook's cacheDir under your configurable MB budget (default 250 MB) while strictly preserving login and prefs.",
    default = true,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookLifecycleHooked()
        markFacebookFeatureApplied(FacebookFeatureId.FB_SMART_CACHE_TRIMMER)
    }
}

// ==================== 98. Accessibility Contrast & One-Handed Touch-Target Enlarger ====================

@Suppress("unused")
val facebookA11yErgonomicsPatch = patch(
    name = "Accessibility Contrast & Touch-Target Enlarger",
    description = "Expands cramped clickable controls smaller than 48dp via Android TouchDelegate for comfortable one-handed accessibility.",
    default = false,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)

    execute {
        ensureFacebookLifecycleHooked()
        ensureFacebookDispatchTouchHooked()
        markFacebookFeatureApplied(FacebookFeatureId.FB_A11Y_ERGONOMICS)
    }
}

// ==================== Wave P Fresh Upstream Sync (HushFacebook Dec 7-8, 2026) (+7) ====================

@Suppress("unused")
val facebookHideLowLikeReelsPatch = patch(
    name = "Hide Reels with fewer than N likes",
    description = "Filters low-engagement Reels below your chosen minimum like threshold (default 100, range 1..999,999) out of the Reels tab (HushFacebook #693 upstream sync).",
    default = false,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)
    execute {
        ensureFacebookFeedFunnelHooked()
        ensureFacebookReelPagesHooked()
        markFacebookFeatureApplied(FacebookFeatureId.FB_HIDE_LOW_LIKE_REELS)
    }
}

@Suppress("unused")
val facebookAppIconInRecentsPatch = patch(
    name = "App icon in Android recent apps",
    description = "Sets your chosen Facebook X0R launcher icon on Android Recents cards instead of Facebook's default gray badge (HushFacebook #697 upstream sync).",
    default = false,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)
    execute {
        ensureFacebookLifecycleHooked()
        markFacebookFeatureApplied(FacebookFeatureId.FB_APP_ICON_IN_RECENTS)
    }
}

@Suppress("unused")
val facebookViewOnlyCommentsPatch = patch(
    name = "View-only comments reading mode",
    description = "Turns comment sections into calm read-only threads by hiding Like, Reply, and comment composer controls while preserving Copy and Share (HushFacebook #694 upstream sync).",
    default = false,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)
    execute {
        ensureFacebookLifecycleHooked()
        markFacebookFeatureApplied(FacebookFeatureId.FB_VIEW_ONLY_COMMENTS)
    }
}

@Suppress("unused")
val facebookHideStarsSupportPillPatch = patch(
    name = "Hide Show your support Stars pill on Reels",
    description = "Removes Facebook's Stars tipping promotional pill ('Show your support') below Reel and Watch captions while preserving organic labels (HushFacebook #689 upstream sync).",
    default = false,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)
    execute {
        ensureFacebookLifecycleHooked()
        ensureFacebookFeedFunnelHooked()
        markFacebookFeatureApplied(FacebookFeatureId.FB_HIDE_STARS_SUPPORT_PILL)
    }
}

@Suppress("unused")
val facebookLikesReactionsShortcutPatch = patch(
    name = "Likes and reactions Activity Log shortcut",
    description = "Adds a one-tap shortcut straight to Facebook's Likes & Reactions Activity Log inside the X0R Hub and launcher quick actions (HushFacebook #677 upstream sync).",
    default = false,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)
    execute {
        ensureFacebookLifecycleHooked()
        markFacebookFeatureApplied(FacebookFeatureId.FB_LIKES_REACTIONS_SHORTCUT)
    }
}

@Suppress("unused")
val facebookRouteIgLinksToClonePatch = patch(
    name = "Route Instagram links to installed clone",
    description = "Resolves instagram.com links via Android's user-chosen Instagram handler (including com.instagram.x0r side-by-side clones) instead of forcing stock com.instagram.android (HushFacebook upstream sync).",
    default = true,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)
    execute {
        ensureFacebookBrowserLiteHooked()
        markFacebookFeatureApplied(FacebookFeatureId.FB_ROUTE_IG_LINKS_TO_CLONE)
    }
}

@Suppress("unused")
val facebookMetaVisibilityAuditListPatch = patch(
    name = "Switches Meta can see transparency panel",
    description = "Groups all toggles that can affect server-visible network behavior separately from strictly local UI patches for full privacy transparency (HushFacebook upstream sync).",
    default = true,
) {
    category(CATEGORY_INNOVATIONS)
    dependsOn(facebookSettingsMenuPatch)
    compatibleWith(COMPATIBILITY_FACEBOOK)
    execute {
        ensureFacebookLifecycleHooked()
        markFacebookFeatureApplied(FacebookFeatureId.FB_META_VISIBILITY_AUDIT_LIST)
    }
}

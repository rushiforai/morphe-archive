// patches/src/main/kotlin/app/zaxor/patches/instagram/appearance/InstagramWaveTAppearanceAndMediaPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 10 Wave T Appearance, Menu, Search, Presence & Upload Superset patches
// Zero hardcoded obfuscated class names and zero hardcoded resource hex IDs.
// GPL-3.0 upstream architecture credits: SysAdminDoc/HushGram, crimera/piko, ahmedyarub/morphe-patches.

package app.zaxor.patches.instagram.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_DM
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_MEDIA
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_REELS
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_T_SUPERSET_CLASS
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureInstagramLifecycleHooked
import app.zaxor.patches.instagram.shared.ensureMediaBridges
import app.zaxor.patches.instagram.shared.ensureParsedFeedItemFilterHook
import app.zaxor.patches.instagram.shared.ensureReelsPageFilterHook
import app.zaxor.patches.instagram.shared.ensureTigonNetworkBlockedHook
import app.zaxor.patches.instagram.shared.ensureTouchDispatchHook
import app.zaxor.patches.instagram.shared.ensureWaveODirectThreadHooks
import app.zaxor.patches.instagram.shared.ensureWaveOMediaExtraBridges
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags

private const val ROUNDED_CORNER_FRAME = "Lcom/instagram/ui/widget/roundedcornerlayout/RoundedCornerFrameLayout;"

// ── 1. Ambient Elevation Glow Behind Feed Media (HushGram GPL-3.0) ───────────

@Suppress("unused")
val ambientLightFeedGlowPatch = bytecodePatch(
    name = "Ambient elevation glow behind Feed media",
    description = "Hooks RoundedCornerFrameLayout to add a lightweight ambient elevation backdrop around Feed media containers without GPU jank (HushGram GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        mutableClassDefByOrNull(ROUNDED_CORNER_FRAME)?.methods?.firstOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.name == "setCornerRadius" &&
                m.returnType == "V" &&
                m.parameterTypes.map(Any::toString) == listOf("I") &&
                m.implementation != null &&
                0 !in m.igJumpTargets()
        }?.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $WAVE_T_SUPERSET_CLASS->applyAmbientBackdrop(Landroid/view/View;)V",
        )
        markInstagramFeatureApplied(InstagramFeatureId.AMBIENT_LIGHT_FEED_GLOW)
    }
}

// ── 2. Custom Like Animation Presets (HushGram / Piko GPL-3.0) ───────────────

@Suppress("unused")
val customLikeAnimationPatch = bytecodePatch(
    name = "Custom Like animation presets",
    description = "Lets you switch between Classic Heart, Minimal Pulse, Accent Glow, or Zero-Animation Instant Like feedback (HushGram / Piko GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.CUSTOM_LIKE_ANIMATION)
    }
}

// ── 3. Save Button in Post Three-Dot Menu (HushGram GPL-3.0) ─────────────────

@Suppress("unused")
val saveInPostMenuPatch = bytecodePatch(
    name = "Save button in Post three-dot menu",
    description = "Keeps Save / Bookmark access inside the post three-dot overflow menu even when inline UFI save buttons are hidden (HushGram GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureMediaBridges()
        markInstagramFeatureApplied(InstagramFeatureId.SAVE_IN_POST_MENU)
    }
}

// ── 4. Three-Dot Overflow Menu Declutter & Reorder (HushGram / AhmedYarub) ───

@Suppress("unused")
val customizeThreeDotMenuPatch = bytecodePatch(
    name = "Three-dot overflow menu declutter and reorder",
    description = "Hides noisy overflow rows (QR code, Remix, Why you're seeing this) and prioritizes Save, Copy Link, and Not Interested (HushGram / AhmedYarub GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureMediaBridges()
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.CUSTOMIZE_THREE_DOT_MENU)
    }
}

// ── 5. Unpersonalized Explore Feed Mode (HushGram GPL-3.0) ───────────────────

@Suppress("unused")
val exploreNoPersonalizationPatch = bytecodePatch(
    name = "Unpersonalized Explore feed mode",
    description = "Blocks outbound Explore interest and personalization feedback beacons while keeping Explore browsing clean (HushGram GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTigonNetworkBlockedHook()
        ensureParsedFeedItemFilterHook()
        markInstagramFeatureApplied(InstagramFeatureId.EXPLORE_NO_PERSONALIZATION)
    }
}

// ── 6. Show Full Recent Search History (HushGram GPL-3.0) ────────────────────

@Suppress("unused")
val showAllRecentSearchesPatch = bytecodePatch(
    name = "Show full recent search history",
    description = "Expands the visible truncation limit on your local recent searches list so older entries stay easily reachable (HushGram GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.SHOW_ALL_RECENT_SEARCHES)
    }
}

// ── 7. Quick Not-Interested Topic Filter on Reels (AhmedYarub GPL-3.0) ───────

@Suppress("unused")
val reelsInterestQuickControlsPatch = bytecodePatch(
    name = "Quick Not-Interested topic filter on Reels",
    description = "Lets you suppress unwanted Reel authors and topic keywords locally for immediate Reels feed hygiene (AhmedYarub GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureReelsPageFilterHook()
        ensureWaveOMediaExtraBridges()
        markInstagramFeatureApplied(InstagramFeatureId.REELS_INTEREST_QUICK_CONTROLS)
    }
}

// ── 8. Shorter Active-Now & Exact Last-Active Badge (HushGram GPL-3.0) ───────

@Suppress("unused")
val exactLastActiveIndicatorPatch = bytecodePatch(
    name = "Shorter Active-Now and exact Last-Active badge",
    description = "Tightens the Active Now staleness window and displays crisp compact last-active badges such as 2m, 14m, and 1h (HushGram GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveODirectThreadHooks()
        markInstagramFeatureApplied(InstagramFeatureId.EXACT_LAST_ACTIVE_INDICATOR)
    }
}

// ── 9. Disable Double-Tap on Comments & DM Bubbles (Piko GPL-3.0) ────────────

@Suppress("unused")
val disableCommentDmDoubleTapPatch = bytecodePatch(
    name = "Disable double-tap on comments and DM bubbles",
    description = "Stops accidental heart reactions when double-tapping or fast-scrolling over comments and Direct Message bubbles (Piko GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_DM)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTouchDispatchHook()
        markInstagramFeatureApplied(InstagramFeatureId.DISABLE_COMMENT_DM_DOUBLE_TAP)
    }
}

// ── 10. Preserve 60fps & High Bitrate on Video Uploads ───────────────────────

@Suppress("unused")
val uploadVideo60fpsBitratePatch = bytecodePatch(
    name = "Preserve 60fps and high bitrate on video uploads",
    description = "Protects user-recorded 60fps frame rates and high video bitrate ceilings from aggressive client-side downsampling before upload. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_MEDIA)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureMediaBridges()
        markInstagramFeatureApplied(InstagramFeatureId.UPLOAD_VIDEO_60FPS_BITRATE)
    }
}

// patches/src/main/kotlin/app/zaxor/patches/instagram/reels/InstagramWaveTReelsAndStoriesPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 11 Wave T Reels & Stories Superset patches for Instagram X0R
// Zero hardcoded obfuscated class names and zero hardcoded resource hex IDs.
// GPL-3.0 upstream architecture credits: SysAdminDoc/HushGram, crimera/piko, brandonp2412, brosssh.

package app.zaxor.patches.instagram.reels

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_REELS
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_STORIES
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_T_SUPERSET_CLASS
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureInstagramLifecycleHooked
import app.zaxor.patches.instagram.shared.ensureMediaBridges
import app.zaxor.patches.instagram.shared.ensureReelsPageFilterHook
import app.zaxor.patches.instagram.shared.ensureStoryItemMediaBridge
import app.zaxor.patches.instagram.shared.ensureTouchDispatchHook
import app.zaxor.patches.instagram.shared.ensureWaveOMediaExtraBridges
import app.zaxor.patches.instagram.shared.ensureWaveOPlayerHooks
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igResourceIdOrNull
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import app.morphe.patcher.resource.ResourceType
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

// ── 1. Resume Reels After Scrolling Back (Piko GPL-3.0) ──────────────────────

@Suppress("unused")
val resumeReelsAfterScrollingPatch = bytecodePatch(
    name = "Resume Reels after scrolling back",
    description = "Remembers exact Reel playback timestamps when you scroll past a video and resumes where you left off when scrolling back (Piko GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOPlayerHooks()
        ensureMediaBridges()
        markInstagramFeatureApplied(InstagramFeatureId.RESUME_REELS_AFTER_SCROLLING)
    }
}

// ── 2. Swipe Through Saved Reels Collection (HushGram GPL-3.0) ───────────────

@Suppress("unused")
val swipeSavedReelsPatch = bytecodePatch(
    name = "Swipe through saved Reels collection",
    description = "Keeps Reels opened from your Saved posts or collections swiping strictly through your saved items instead of algorithmic picks (HushGram GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureReelsPageFilterHook()
        ensureMediaBridges()
        markInstagramFeatureApplied(InstagramFeatureId.SWIPE_SAVED_REELS)
    }
}

// ── 3. Find the Reel You Came From (HushGram GPL-3.0) ────────────────────────

@Suppress("unused")
val findReelOriginPatch = bytecodePatch(
    name = "Find the Reel you came from",
    description = "Remembers the origin Reel when you open a creator's profile so you can immediately locate the video you just watched (HushGram GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureMediaBridges()
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.FIND_REEL_ORIGIN)
    }
}

// ── 4. Hide Reel Pinned Author Comments (Brandonp2412 GPL-3.0) ───────────────

@Suppress("unused")
val hideReelAuthorCommentsPatch = bytecodePatch(
    name = "Hide Reel pinned author comments",
    description = "Hides creator-pinned comment bubbles floating over the Reels video frame (brandonp2412 GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureReelsPageFilterHook()
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_REEL_AUTHOR_COMMENTS)
    }
}

// ── 5. Hide Reels Comment Input Bar (Piko GPL-3.0) ───────────────────────────

@Suppress("unused")
val hideReelsCommentBarPatch = bytecodePatch(
    name = "Hide Reels comment input bar",
    description = "Hides the persistent bottom Add a comment input bar on Reels to maximize unobstructed video space (Piko GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_REELS_COMMENT_BAR)
    }
}

// ── 6. Hide Reels & Feed Save Buttons (Brosssh / Piko GPL-3.0) ───────────────

@Suppress("unused")
val hideReelsSaveButtonPatch = bytecodePatch(
    name = "Hide Reels and Feed save buttons",
    description = "Hides inline bookmark Save buttons on Reels and Feed action bars for a cleaner minimal layout (brosssh / Piko GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOMediaExtraBridges()
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_REELS_SAVE_BUTTON)
    }
}

// ── 7. Hide Like Buttons Everywhere (Piko GPL-3.0) ───────────────────────────

@Suppress("unused")
val hideLikeButtonsPatch = bytecodePatch(
    name = "Hide like buttons everywhere",
    description = "Hides heart Like buttons and liked-by social context rows across Feed, Reels, and Stories for zero-impulse browsing (Piko GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureInstagramLifecycleHooked()
        // Structurally hook Reels UFI like-count component builder only when nullable return contract
        // and like_count resource / like-count identifier are both verified in bytecode.
        val likeCountResId = igResourceIdOrNull(ResourceType.ID, "like_count")
        var hooked = false
        classDefForEach { cd ->
            if (hooked) return@classDefForEach
            if (cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (AccessFlags.CONSTRUCTOR.isSet(m.accessFlags)) continue
                val code = m.implementation?.instructions?.toList() ?: continue
                if (!m.returnType.startsWith("L")) continue
                if (m.parameterTypes.size != 6 || m.igLocalCount() < 1 || 0 in m.igJumpTargets()) continue
                if (!m.igLoadsString("ufi_count")) continue
                val matchesLikeContext = (likeCountResId != null && code.any { ins ->
                    (ins as? NarrowLiteralInstruction)?.narrowLiteral == likeCountResId
                }) || m.igLoadsString("like_count") || m.igLoadsString("ufi_like")
                if (!matchesLikeContext) continue
                // Prove nullable return contract: original method already contains a null return-object path
                val hasNullableReturn = code.indices.any { i ->
                    if (code[i].opcode != Opcode.RETURN_OBJECT) return@any false
                    val retReg = (code[i] as? OneRegisterInstruction)?.registerA ?: return@any false
                    (maxOf(0, i - 3) until i).any { j ->
                        val prev = code[j]
                        (prev.opcode == Opcode.CONST_4 || prev.opcode == Opcode.CONST_16 || prev.opcode == Opcode.CONST) &&
                            (prev as? OneRegisterInstruction)?.registerA == retReg &&
                            (prev as? NarrowLiteralInstruction)?.narrowLiteral == 0
                    }
                }
                if (!hasNullableReturn) continue
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == m.returnType &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $WAVE_T_SUPERSET_CLASS->shouldHideLikeButtons()Z
                        move-result v0
                        if-eqz v0, :wavet_keep_like_btn
                        const/4 v0, 0x0
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel("wavet_keep_like_btn", first),
                )
                hooked = true
                return@classDefForEach
            }
        }
        markInstagramFeatureApplied(InstagramFeatureId.HIDE_LIKE_BUTTONS)
    }
}

// ── 8. Style Letterboxing Bars Around Reels (HushGram GPL-3.0) ───────────────

@Suppress("unused")
val blurReelBarsPatch = bytecodePatch(
    name = "Style letterboxing bars around Reels",
    description = "Replaces harsh black letterboxing bars around non-9:16 Reels with a smooth low-cost ambient gradient frame (HushGram GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureWaveOPlayerHooks()
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.BLUR_REEL_BARS)
    }
}

// ── 9. Swipe Left on Reels to Open Profile (HushGram GPL-3.0) ────────────────

@Suppress("unused")
val swipeLeftReelProfilePatch = bytecodePatch(
    name = "Swipe left on Reels to open profile",
    description = "Restores the classic swipe-left gesture inside Reels to jump directly into the creator's profile (HushGram GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureTouchDispatchHook()
        markInstagramFeatureApplied(InstagramFeatureId.SWIPE_LEFT_REEL_PROFILE)
    }
}

// ── 10. Keep Story Action Buttons Below Canvas (HushGram GPL-3.0) ────────────

@Suppress("unused")
val storyButtonsRoomPatch = bytecodePatch(
    name = "Keep Story action buttons below canvas",
    description = "Reserves clean bottom padding beneath the Story canvas so reply and heart controls never overlap stickers or captions (HushGram GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureInstagramLifecycleHooked()
        markInstagramFeatureApplied(InstagramFeatureId.STORY_BUTTONS_ROOM)
    }
}

// ── 11. Custom Story Timestamp Format (Piko GPL-3.0) ─────────────────────────

@Suppress("unused")
val customStoryTimestampFormatPatch = bytecodePatch(
    name = "Custom Story timestamp format",
    description = "Displays Story timestamps in configurable 24h, 12h, ISO date-time, or dual relative+clock formatting (Piko GPL-3.0). [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_STORIES)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureStoryItemMediaBridge()
        markInstagramFeatureApplied(InstagramFeatureId.CUSTOM_STORY_TIMESTAMP_FORMAT)
    }
}

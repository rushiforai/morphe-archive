// patches/src/main/kotlin/app/zaxor/patches/instagram/wavev/InstagramWaveVReclamationPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 2 Unique Wave V Reclamation Patches on top of Wave T (300 -> 302)
// Zero hardcoded obfuscated class names, zero hardcoded resource hex IDs, zero unguarded return-void param hooks.

package app.zaxor.patches.instagram.wavev

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.instagram.settings.instagramSettingsMenuPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_FEED
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_REELS
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_PREFIX
import app.zaxor.patches.instagram.shared.InstagramConstants.WAVE_V_HELPERS_CLASS
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.ensureInstagramLifecycleHooked
import app.zaxor.patches.instagram.shared.ensureReelsFollowButtonFlagHook
import app.zaxor.patches.instagram.shared.ensureUserBridges
import app.zaxor.patches.instagram.shared.igJumpTargets
import app.zaxor.patches.instagram.shared.igLoadsLiteral
import app.zaxor.patches.instagram.shared.igLoadsString
import app.zaxor.patches.instagram.shared.igLocalCount
import app.zaxor.patches.instagram.shared.igParamPReg
import app.zaxor.patches.instagram.shared.igResourceIdOrNull
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied
import app.zaxor.patches.shared.insertSafeReturnVoidHook
import app.zaxor.patches.shared.isParamRegisterClobbered
import com.android.tools.smali.dexlib2.AccessFlags

// ── 1. Hide Followers and Following Counts on Profiles (HushGram) ────────────

@Suppress("unused")
val hideProfileFollowerCountsPatch = bytecodePatch(
    name = "Hide Followers and Following counts on profiles",
    description = "Hides Followers and Following stat counters on profile headers for cleaner distraction-free browsing. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_FEED)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureInstagramLifecycleHooked()
        ensureUserBridges()

        // Verified structural anchor: ProfileHeaderBinderGroup.bindView — guarded by isParamRegisterClobbered + insertSafeReturnVoidHook.
        val bindViewMethod = Fingerprint(
            name = "bindView",
            strings = listOf("ProfileHeaderBinderGroup.bindView"),
            custom = { m, cls ->
                m.returnType == "V" && cls.methods.any { it.igLoadsString("ProfileHeaderBinderGroup.createView") }
            },
        ).methodOrNull
        if (bindViewMethod != null) {
            val viewParamIdx = bindViewMethod.parameterTypes.indexOfFirst { it.toString() == "Landroid/view/View;" }
            if (viewParamIdx >= 0) {
                val pReg = bindViewMethod.igParamPReg(viewParamIdx)
                val paramIdxWithThis = if (AccessFlags.STATIC.isSet(bindViewMethod.accessFlags)) viewParamIdx else viewParamIdx + 1
                if (!isParamRegisterClobbered(bindViewMethod, paramIdxWithThis)) {
                    insertSafeReturnVoidHook(
                        bindViewMethod,
                        "invoke-static/range { p$pReg .. p$pReg }, $WAVE_V_HELPERS_CLASS->applyProfileFollowerCountsVisibility(Landroid/view/View;)V",
                        "Hide profile follower counts",
                        paramIdxWithThis,
                    )
                }
            }
        }

        // Gate boolean visibility helpers referencing dynamically resolved followers count resource IDs.
        val countResIds = listOfNotNull(
            igResourceIdOrNull(ResourceType.ID, "profile_header_followers_stacked_familiar"),
            igResourceIdOrNull(ResourceType.ID, "profile_header_following_stacked_familiar"),
            igResourceIdOrNull(ResourceType.ID, "row_profile_header_textview_followers_count"),
        )
        if (countResIds.isNotEmpty()) {
            var hooked = 0
            classDefForEach { cd ->
                if (hooked >= 2 || cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
                for (m in cd.methods) {
                    if (m.implementation == null || m.returnType != "Z" || m.igLocalCount() < 1 || 0 in m.igJumpTargets()) continue
                    if (countResIds.none { m.igLoadsLiteral(it) }) continue
                    val mut = mutableClassDefBy(cd.type).methods.single {
                        it.name == m.name && it.returnType == "Z" &&
                            it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                    }
                    val first = mut.getInstruction(0)
                    mut.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static { }, $WAVE_V_HELPERS_CLASS->shouldHideProfileFollowerCounts()Z
                            move-result v0
                            if-eqz v0, :wavev_prof_cnt_orig
                            const/4 v0, 0x0
                            return v0
                        """.trimIndent(),
                        ExternalLabel("wavev_prof_cnt_orig", first),
                    )
                    hooked++
                    break
                }
            }
        }

        markInstagramFeatureApplied(InstagramFeatureId.HIDE_PROFILE_FOLLOWER_COUNTS)
    }
}

// ── 2. Hide Reels Follow Button (Piko) ───────────────────────────────────────

@Suppress("unused")
val hideReelsFollowButtonPatch = bytecodePatch(
    name = "Hide Reels Follow button",
    description = "Hides the inline Follow action chip next to creator handles inside the Reels player overlay. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_REELS)
    dependsOn(instagramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        ensureInstagramLifecycleHooked()
        ensureReelsFollowButtonFlagHook()

        val followResId = igResourceIdOrNull(ResourceType.ID, "clips_author_follow_button")
        var hooked = 0
        classDefForEach { cd ->
            if (hooked >= 2 || cd.type.startsWith(EXTENSION_PREFIX) || cd.type.startsWith("Lapp/zaxor/")) return@classDefForEach
            for (m in cd.methods) {
                if (m.implementation == null || m.returnType != "Z" || m.igLocalCount() < 1 || 0 in m.igJumpTargets()) continue
                val matches = m.igLoadsString("clips_viewer_follow_button") ||
                    m.igLoadsString("clips_author_follow_button") ||
                    (followResId != null && m.igLoadsLiteral(followResId))
                if (!matches) continue
                val mut = mutableClassDefBy(cd.type).methods.single {
                    it.name == m.name && it.returnType == "Z" &&
                        it.parameterTypes.map(Any::toString) == m.parameterTypes.map(Any::toString)
                }
                val first = mut.getInstruction(0)
                mut.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static { }, $WAVE_V_HELPERS_CLASS->shouldHideReelsFollowButton()Z
                        move-result v0
                        if-eqz v0, :wavev_rfb_orig
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("wavev_rfb_orig", first),
                )
                hooked++
                break
            }
        }

        markInstagramFeatureApplied(InstagramFeatureId.HIDE_REELS_FOLLOW_BUTTON)
    }
}

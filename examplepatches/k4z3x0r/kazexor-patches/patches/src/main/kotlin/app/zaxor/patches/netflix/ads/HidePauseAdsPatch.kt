/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/ads/HidePauseAdsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Suppress pause-screen ads

package app.zaxor.patches.netflix.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_ADS
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.shared.availableLocalScratchRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PAUSE_ADS_VIDEO_RESULT_IFACE =
    "Lcom/netflix/mediaclient/ui/pauseads/api/backend/PauseAdsVideoDataResult;"
private const val PAUSE_ADS_VIDEO_RESULT_VIDEO =
    "Lcom/netflix/mediaclient/ui/pauseads/api/backend/PauseAdsVideoDataResult\$Video;"

@Suppress("unused")
val hidePauseAdsPatch = patch(
    name = "Hide Pause-Screen Ads",
    description = "Suppresses advertisements displayed when video playback is paused.",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.HIDE_PAUSE_ADS)

        var patchedCount = 0
        classDefForEach { classDef ->
            for (method in classDef.methods) {
                val impl = method.implementation ?: continue
                if (method.returnType != "Ljava/lang/Object;" || method.parameterTypes.size != 1) continue
                val referencesPauseAds = impl.instructions.any { ins ->
                    if (ins.opcode != Opcode.INVOKE_DIRECT && ins.opcode != Opcode.INVOKE_DIRECT_RANGE) return@any false
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                    ref.name == "<init>" && (
                        ref.definingClass.endsWith("/PauseAdsScreen;") ||
                            ref.definingClass.endsWith("/ModularPauseAdsScreen;")
                        )
                }
                if (!referencesPauseAds) continue

                val mutableMethod = mutableClassDefBy(classDef).methods.first {
                    it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
                }
                val insns = mutableMethod.implementation!!.instructions.toList()
                val returnIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
                if (returnIdx <= 0) continue

                // Local v0 is safe before any instruction executes when registerCount > paramCount + 1 (p0 + p1).
                if (mutableMethod.implementation!!.registerCount <= 2) continue

                val returnReg = (insns[returnIdx] as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction)?.registerA
                val prevInsn = insns[returnIdx - 1]
                val prevDefinesReturnReg = prevInsn.opcode == Opcode.SGET_OBJECT &&
                    (prevInsn as? com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction)?.registerA == returnReg

                if (prevDefinesReturnReg) {
                    mutableMethod.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $RUNTIME_CLASS->shouldHidePauseAds()Z
                            move-result v0
                            if-eqz v0, :zaxor_show_pause_ads
                            goto :zaxor_skip_pause_ads
                            :zaxor_show_pause_ads
                            nop
                        """.trimIndent(),
                        ExternalLabel("zaxor_skip_pause_ads", mutableMethod.getInstruction(returnIdx - 1)),
                    )
                } else {
                    mutableMethod.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $RUNTIME_CLASS->shouldHidePauseAds()Z
                            move-result v0
                            if-eqz v0, :zaxor_show_pause_ads
                            const/4 v0, 0x0
                            return-object v0
                            :zaxor_show_pause_ads
                            nop
                        """.trimIndent(),
                    )
                }
                patchedCount++
            }
        }

        if (patchedCount == 0) {
            throw PatchException("Netflix pause-ads presenter coroutine not found")
        }

        // V2 Video Pause-Ads Guard (Netflix 9.95.0+):
        // Structurally resolve the empty/disabled singleton implementing PauseAdsVideoDataResult,
        // then short-circuit coroutine/repository builders constructing PauseAdsVideoDataResult$Video
        // so video pause ads neither render nor waste bandwidth pre-buffering on pause.
        var noVideoSingletonType: String? = null
        var noVideoSingletonField: String? = null
        classDefForEach { cls ->
            if (noVideoSingletonType != null) return@classDefForEach
            if (PAUSE_ADS_VIDEO_RESULT_IFACE !in cls.interfaces) return@classDefForEach
            if (cls.type == PAUSE_ADS_VIDEO_RESULT_VIDEO) return@classDefForEach
            val instanceField = cls.staticFields.firstOrNull { f ->
                AccessFlags.PUBLIC.isSet(f.accessFlags) &&
                    AccessFlags.FINAL.isSet(f.accessFlags) &&
                    f.type == cls.type
            }
            if (instanceField != null) {
                noVideoSingletonType = cls.type
                noVideoSingletonField = instanceField.name
            }
        }

        val v2Targets = mutableListOf<Triple<String, String, List<CharSequence>>>()
        classDefForEach { classDef ->
            if (classDef.type == PAUSE_ADS_VIDEO_RESULT_VIDEO) return@classDefForEach
            for (method in classDef.methods) {
                val impl = method.implementation ?: continue
                if (method.returnType != "Ljava/lang/Object;" && method.returnType != PAUSE_ADS_VIDEO_RESULT_IFACE) {
                    continue
                }
                val constructsVideoPauseAd = impl.instructions.any { ins ->
                    if (ins.opcode != Opcode.INVOKE_DIRECT && ins.opcode != Opcode.INVOKE_DIRECT_RANGE) return@any false
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                    ref.name == "<init>" && ref.definingClass == PAUSE_ADS_VIDEO_RESULT_VIDEO
                }
                if (constructsVideoPauseAd) {
                    v2Targets += Triple(classDef.type, method.name, method.parameterTypes)
                }
            }
        }

        for ((ownerType, methodName, paramTypes) in v2Targets) {
            val mutMethod = mutableClassDefBy(ownerType).methods.firstOrNull {
                it.name == methodName && it.parameterTypes == paramTypes
            } ?: continue
            if (mutMethod.availableLocalScratchRegisters() < 1) continue
            val existingInsns = mutMethod.implementation?.instructions ?: continue
            if (existingInsns.any { it.toString().contains("shouldHidePauseAds") }) continue
            val singletonOwner = noVideoSingletonType
            val singletonField = noVideoSingletonField
            if (singletonOwner != null && singletonField != null) {
                mutMethod.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $RUNTIME_CLASS->shouldHidePauseAds()Z
                        move-result v0
                        if-eqz v0, :zaxor_allow_v2_pause_video_ad
                        sget-object v0, $singletonOwner->$singletonField:$singletonOwner
                        return-object v0
                        :zaxor_allow_v2_pause_video_ad
                        nop
                    """.trimIndent(),
                )
            } else if (mutMethod.returnType == "Ljava/lang/Object;") {
                mutMethod.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $RUNTIME_CLASS->shouldHidePauseAds()Z
                        move-result v0
                        if-eqz v0, :zaxor_allow_v2_pause_video_ad
                        const/4 v0, 0x0
                        return-object v0
                        :zaxor_allow_v2_pause_video_ad
                        nop
                    """.trimIndent(),
                )
            }
        }
    }
}

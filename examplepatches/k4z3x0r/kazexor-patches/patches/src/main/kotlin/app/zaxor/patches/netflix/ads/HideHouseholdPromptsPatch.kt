/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/ads/HideHouseholdPromptsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room CLCS & UMA Household/Travel prompt guard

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
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixConstants.RUNTIME_CLASS
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.NetflixPolicyBinder
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags

@Suppress("unused")
val hideHouseholdPromptsPatch = patch(
    name = "Hide Household Verification Prompts",
    description = "Suppresses Netflix Household, misdetection, and travel verification prompts across CLCS interstitials and UMA alerts.",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.HOUSEHOLD_PROMPT_GUARD)

        var clcsPresenterHooked = 0
        var mhuNudgeHooked = 0

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach

            // 1. CLCS Interstitial Screen Presenter: d(Screen, ..., FragmentManager)Z
            // Identified structurally by CLCS flow/screen lifecycle strings (0 hardcoded obfuscated names).
            val allStrings = cls.methods.asSequence().flatMap { it.stringConstants().asSequence() }.toSet()
            val isClcsPresenter = "CLCS flow ended" in allStrings &&
                "CLCS screen appeared: %s" in allStrings &&
                "webViewLauncher" in allStrings
            if (isClcsPresenter) {
                val mutCls = mutableClassDefBy(cls.type)
                for (m in mutCls.methods) {
                    if (AccessFlags.STATIC.isSet(m.accessFlags)) continue
                    if (m.returnType != "Z" || m.parameterTypes.size != 4) continue
                    if (m.parameterTypes[3].toString() != "Landroidx/fragment/app/FragmentManager;") continue
                    val impl = m.implementation ?: continue
                    if (impl.registerCount < 6) continue
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {p1}, $RUNTIME_CLASS->shouldSuppressClcsScreen(Ljava/lang/Object;)Z
                            move-result v0
                            if-eqz v0, :zaxor_allow_clcs
                            const/4 v0, 0x0
                            return v0
                        """.trimIndent(),
                        ExternalLabel("zaxor_allow_clcs", m.getInstruction(0)),
                    )
                    clcsPresenterHooked++
                }
            }

            // 2. MultihouseholdNudgeImpl UMA CTA modal handler: b(String, String, ..., ...)V
            val isMhuNudge = "MultihouseholdNudgeImpl" in allStrings &&
                "Error while parsing CTA params for Multihousehold nudge UMA" in allStrings
            if (isMhuNudge) {
                val mutCls = mutableClassDefBy(cls.type)
                for (m in mutCls.methods) {
                    if (AccessFlags.STATIC.isSet(m.accessFlags)) continue
                    if (m.returnType != "V" || m.parameterTypes.size != 4) continue
                    if (m.parameterTypes[0].toString() != "Ljava/lang/String;") continue
                    if (m.parameterTypes[1].toString() != "Ljava/lang/String;") continue
                    val impl = m.implementation ?: continue
                    if (impl.registerCount <= 2) continue
                    NetflixPolicyBinder.bindInstanceVoidEntryGuard(
                        method = m,
                        runtimePredicateMethod = "shouldSuppressMultihouseholdNudge",
                        bypassLabel = "zaxor_allow_mhu_nudge",
                    )
                    mhuNudgeHooked++
                }
            }
        }

        if (clcsPresenterHooked == 0 && mhuNudgeHooked == 0) {
            throw PatchException("Netflix CLCS Household/Travel presenter hooks not found")
        }
    }
}

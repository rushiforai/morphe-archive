/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/AutoSkipPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Auto-skip Intro & Recap (version-resilient)
// Portions derived from semicoloncolonel/mobile-morphe-patches (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.AUTO_SKIPPER_CLASS
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_PREFIX
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.ensureApplicationOnCreateHooked
import app.zaxor.patches.netflix.shared.escapeSmali
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.stringConstantOrNull
import app.zaxor.patches.netflix.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal object SkipButtonFingerprint : Fingerprint(
    strings = listOf("skipCreditsButtonTestTag"),
)

@Suppress("unused")
val autoSkipPatch = bytecodePatch(
    name = "Auto-skip intros & recaps",
    description = "Automatically taps Skip Intro and Skip Recap in Netflix's player. Individually toggleable in Netflix X0R Settings. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val skipIntros by booleanOption(
        key = "skipIntros",
        default = true,
        title = "Skip intros",
        description = "Automatically tap Skip Intro.",
        required = true,
    )
    val skipRecaps by booleanOption(
        key = "skipRecaps",
        default = true,
        title = "Skip recaps",
        description = "Automatically tap Skip Recap.",
        required = true,
    )
    val autoNextEpisode by booleanOption(
        key = "autoNextEpisode",
        default = false,
        title = "Auto-play Next Episode immediately",
        description = "Automatically tap Next Episode as soon as the Post-Play CTA appears (skips countdown).",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.AUTO_SKIP)
        applyNetflixDefault("nf_skip_intros", (skipIntros == true).toString())
        applyNetflixDefault("nf_skip_recaps", (skipRecaps == true).toString())
        applyNetflixDefault("nf_auto_next_episode", (autoNextEpisode == true).toString())

        val method = SkipButtonFingerprint.methodOrNull
            ?: throw PatchException("Netflix skip button method not found")
        val insns = method.implementation!!.instructions.toList()

        // Find the onClick lambda: <init>(interface, Object, B)
        val initIndex = insns.indexOfFirst { ins ->
            ins.opcode == Opcode.INVOKE_DIRECT &&
                ((ins as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                    ref.name == "<init>" &&
                        ref.parameterTypes.map { it.toString() }.let { params ->
                            params.size == 3 &&
                                params[1] == "Ljava/lang/Object;" &&
                                params[2] == "B"
                        }
                } == true
        }
        if (initIndex < 0) throw PatchException("Netflix skip onClick lambda not found")

        val init = insns[initIndex] as FiveRegisterInstruction
        val onClickRegister = init.registerC
        val lambdaType = ((insns[initIndex] as ReferenceInstruction).reference as MethodReference).definingClass

        // Resolve the two singleton state classes (Recap & Intro) loaded via SGET_OBJECT in the
        // equals(...) checks inside the skipCreditsButtonTestTag method, independent of R8 field names
        // or shifting R.string hex IDs.
        val tagIndex = insns.indexOfFirst {
            it.opcode == Opcode.CONST_STRING &&
                ((it as ReferenceInstruction).reference as? com.android.tools.smali.dexlib2.iface.reference.StringReference)?.string == "skipCreditsButtonTestTag"
        }.coerceAtLeast(0)

        val singletonClasses = mutableListOf<String>()
        for (i in tagIndex until initIndex) {
            val ins = insns[i]
            if (ins.opcode == Opcode.SGET_OBJECT) {
                val field = (ins as ReferenceInstruction).reference as FieldReference
                if (field.type == field.definingClass) {
                    val runtimeName = field.definingClass.removePrefix("L").removeSuffix(";").replace('/', '.')
                    if (runtimeName !in singletonClasses) {
                        singletonClasses += runtimeName
                    }
                }
            }
        }
        if (singletonClasses.size < 2) {
            throw PatchException("Expected >=2 skip state singletons, found ${singletonClasses.size}")
        }
        // In 9.95.0 branch 0 is Recap (0x7f140905) and branch 1 is Intro (0x7f140904); if both are enabled
        // order doesn't matter, and if one is disabled, configure both distinctly.
        val recapClass = singletonClasses[0]
        val introClass = singletonClasses[1]

        val stateFieldName = classDefBy(lambdaType).fields
            .singleOrNull { it.type == "Ljava/lang/Object;" }
            ?.name
            ?: throw PatchException("Netflix skip lambda state field not found")

        method.addInstruction(
            initIndex + 1,
            "invoke-static/range { v$onClickRegister .. v$onClickRegister }, $AUTO_SKIPPER_CLASS->onSkipCta(Ljava/lang/Object;)V",
        )

        val onCreate = ensureApplicationOnCreateHooked()
        val insertAt = onCreate.instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_STATIC_RANGE &&
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "onApplicationCreate"
        }.let { if (it >= 0) it + 1 else 0 }

        onCreate.addInstruction(
            insertAt,
            "invoke-static {v0, v1, v2}, $AUTO_SKIPPER_CLASS->configure(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V",
        )
        // Put const-strings right before the invoke-static we just inserted
        onCreate.addInstruction(insertAt, "const-string v2, \"${escapeSmali(stateFieldName)}\"")
        onCreate.addInstruction(insertAt, "const-string v1, \"${escapeSmali(recapClass)}\"")
        onCreate.addInstruction(insertAt, "const-string v0, \"${escapeSmali(introClass)}\"")

        // Also hook Post-Play Next Episode CTA so binge-watchers can skip the countdown immediately
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val strings = m.stringConstants()
                if ("NextEpisodeButtonTestTag" !in strings || "WatchCreditsButtonTestTag" !in strings) continue
                val mutMethod = mutableClassDefBy(cls.type).methods.first {
                    it.name == m.name && it.parameterTypes == m.parameterTypes && it.returnType == m.returnType
                }
                val mInsns = mutMethod.implementation?.instructions?.toList() ?: continue
                val tagIdx = mInsns.indexOfFirst { it.stringConstantOrNull() == "WatchCreditsButtonTestTag" }
                if (tagIdx < 0) continue
                for (i in (tagIdx + 1) until minOf(mInsns.size, tagIdx + 18)) {
                    val ins = mInsns[i]
                    if (ins.opcode != Opcode.INVOKE_STATIC_RANGE) continue
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    if (ref.parameterTypes.size < 12) continue
                    val nextEpReg = (ins as RegisterRangeInstruction).startRegister + 1
                    mutMethod.addInstruction(
                        i,
                        "invoke-static/range { v$nextEpReg .. v$nextEpReg }, $AUTO_SKIPPER_CLASS->onNextEpisodeCta(Ljava/lang/Object;)V",
                    )
                    break
                }
            }
        }
    }
}

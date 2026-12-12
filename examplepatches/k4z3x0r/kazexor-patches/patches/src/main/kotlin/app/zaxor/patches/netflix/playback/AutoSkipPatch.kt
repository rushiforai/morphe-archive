/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/playback/AutoSkipPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor Compose CTA auto-skipper

package app.zaxor.patches.netflix.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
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

private const val TAG_SKIP_CREDITS = "skipCreditsButtonTestTag"
private const val TAG_NEXT_EPISODE = "NextEpisodeButtonTestTag"
private const val TAG_WATCH_CREDITS = "WatchCreditsButtonTestTag"

private data class SkipCtaBinding(
    val method: MutableMethod,
    val lambdaInitIndex: Int,
    val lambdaInstanceRegister: Int,
    val introStateRuntimeName: String,
    val recapStateRuntimeName: String,
    val stateFieldName: String,
)

private fun resolveSkipCtaBinding(): SkipCtaBinding {
    var ownerType: String? = null
    var targetSignature: Triple<String, List<String>, String>? = null

    classDefForEach { cls ->
        if (ownerType != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            if (TAG_SKIP_CREDITS in m.stringConstants() && m.implementation != null) {
                ownerType = cls.type
                targetSignature = Triple(m.name, m.parameterTypes.map { it.toString() }, m.returnType)
                break
            }
        }
    }

    val resolvedOwner = ownerType ?: throw PatchException("Netflix Compose skip CTA composable not found")
    val sig = targetSignature!!
    val method = mutableClassDefBy(resolvedOwner).methods.first {
        it.name == sig.first && it.parameterTypes.map { p -> p.toString() } == sig.second && it.returnType == sig.third
    }
    val insns = method.implementation!!.instructions.toList()

    val initIdx = insns.indexOfFirst { ins ->
        ins.opcode == Opcode.INVOKE_DIRECT &&
            ((ins as ReferenceInstruction).reference as? MethodReference)?.let { ref ->
                ref.name == "<init>" &&
                    ref.parameterTypes.size == 3 &&
                    ref.parameterTypes[1].toString() == "Ljava/lang/Object;" &&
                    ref.parameterTypes[2].toString() == "B"
            } == true
    }
    if (initIdx < 0) {
        throw PatchException("Netflix skip CTA click-handler lambda constructor not found")
    }

    val lambdaInit = insns[initIdx] as FiveRegisterInstruction
    val lambdaType = ((insns[initIdx] as ReferenceInstruction).reference as MethodReference).definingClass
    val anchorIdx = insns.indexOfFirst { it.stringConstantOrNull() == TAG_SKIP_CREDITS }.coerceAtLeast(0)

    val discoveredSingletons = linkedSetOf<String>()
    for (idx in anchorIdx until initIdx) {
        val ins = insns[idx]
        if (ins.opcode != Opcode.SGET_OBJECT) continue
        val ref = (ins as ReferenceInstruction).reference as FieldReference
        if (ref.type == ref.definingClass) {
            discoveredSingletons += ref.definingClass.removePrefix("L").removeSuffix(";").replace('/', '.')
        }
    }
    val states = discoveredSingletons.toList()
    if (states.size < 2) {
        throw PatchException("Expected >=2 skip CTA state singletons, found ${states.size}")
    }

    val stateField = classDefBy(lambdaType).fields
        .singleOrNull { it.type == "Ljava/lang/Object;" }
        ?.name
        ?: throw PatchException("Unable to isolate state field on skip lambda $lambdaType")

    return SkipCtaBinding(
        method = method,
        lambdaInitIndex = initIdx,
        lambdaInstanceRegister = lambdaInit.registerC,
        introStateRuntimeName = states[1],
        recapStateRuntimeName = states[0],
        stateFieldName = stateField,
    )
}

private fun bindPostPlayNextEpisodeCtas() {
    val owners = mutableListOf<Pair<String, String>>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            val lits = m.stringConstants()
            if (TAG_NEXT_EPISODE in lits && TAG_WATCH_CREDITS in lits) {
                owners += cls.type to m.name
            }
        }
    }
    for ((ownerType, methodName) in owners.distinct()) {
        mutableClassDefBy(ownerType).methods.filter {
            it.name == methodName && TAG_WATCH_CREDITS in it.stringConstants()
        }.forEach { mutMethod ->
            val insns = mutMethod.implementation?.instructions?.toList() ?: return@forEach
            val watchIdx = insns.indexOfFirst { it.stringConstantOrNull() == TAG_WATCH_CREDITS }
            if (watchIdx < 0) return@forEach
            for (idx in (watchIdx + 1) until minOf(insns.size, watchIdx + 18)) {
                val ins = insns[idx]
                if (ins.opcode != Opcode.INVOKE_STATIC_RANGE) continue
                val ref = (ins as ReferenceInstruction).reference as? MethodReference ?: continue
                if (ref.parameterTypes.size < 12) continue
                val nextEpReg = (ins as RegisterRangeInstruction).startRegister + 1
                mutMethod.addInstruction(
                    idx,
                    "invoke-static/range { v$nextEpReg .. v$nextEpReg }, $AUTO_SKIPPER_CLASS->onNextEpisodeCta(Ljava/lang/Object;)V",
                )
                break
            }
        }
    }
}

@Suppress("unused")
val autoSkipPatch = patch(
    name = "Smart Auto-Skip Intros & Recaps",
    description = "Automatically taps Skip Intro, Skip Recap, and Skip Credits buttons during playback.",
    default = true,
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

        val binding = resolveSkipCtaBinding()
        binding.method.addInstruction(
            binding.lambdaInitIndex + 1,
            "invoke-static/range { v${binding.lambdaInstanceRegister} .. v${binding.lambdaInstanceRegister} }, $AUTO_SKIPPER_CLASS->onSkipCta(Ljava/lang/Object;)V",
        )

        val onCreate = ensureApplicationOnCreateHooked()
        val afterInit = onCreate.instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_STATIC_RANGE &&
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "onApplicationCreate"
        }.let { if (it >= 0) it + 1 else 0 }

        onCreate.addInstructions(
            afterInit,
            """
                const-string v0, "${escapeSmali(binding.introStateRuntimeName)}"
                const-string v1, "${escapeSmali(binding.recapStateRuntimeName)}"
                const-string v2, "${escapeSmali(binding.stateFieldName)}"
                invoke-static {v0, v1, v2}, $AUTO_SKIPPER_CLASS->configure(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
            """.trimIndent(),
        )

        bindPostPlayNextEpisodeCtas()
    }
}

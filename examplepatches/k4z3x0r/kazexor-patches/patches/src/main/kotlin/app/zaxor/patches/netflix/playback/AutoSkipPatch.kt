/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.netflix.playback

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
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
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val TAG_SKIP_CREDITS = "skipCreditsButtonTestTag"
private const val TAG_NEXT_EPISODE = "NextEpisodeButtonTestTag"
private const val TAG_WATCH_CREDITS = "WatchCreditsButtonTestTag"

internal data class SkipCta(
    val introState: String,
    val recapState: String,
    val stateRegister: Int,
    val clickInitIndex: Int,
    val clickRegister: Int,
)

private class Guard(val index: Int, val state: String, val stateRegister: Int)

/** `state.equals(Singleton)`: the only shape that names a skip state. */
private fun guardAt(insns: List<Instruction>, index: Int): Guard? {
    val load = insns[index]
    if (load.opcode != Opcode.SGET_OBJECT) return null
    val field = (load as ReferenceInstruction).reference as FieldReference
    if (field.type != field.definingClass) return null
    val test = insns.getOrNull(index + 1) as? Instruction35c ?: return null
    val target = test.reference as? MethodReference ?: return null
    if (target.definingClass != "Ljava/lang/Object;" || target.name != "equals") return null
    if (test.registerD != (load as OneRegisterInstruction).registerA) return null
    val name = field.type.removePrefix("L").removeSuffix(";").replace('/', '.')
    return Guard(index, name, test.registerC)
}

/**
 * Finds the intro and recap states by the button text each branch loads, so neither load
 * order nor per-build resource ids matter. [label] maps a resource id to its string value.
 */
internal fun locateSkipCta(insns: List<Instruction>, label: (Long) -> String?): SkipCta {
    val guards = insns.indices.mapNotNull { guardAt(insns, it) }
    fun stateShowing(text: String): String = guards.withIndex().filter { (n, guard) ->
        val end = guards.getOrNull(n + 1)?.index ?: insns.size
        insns.subList(guard.index, end).any { it is WideLiteralInstruction && label(it.wideLiteral) == text }
    }.map { it.value.state }.distinct().singleOrNull()
        ?: error("No single skip state shows \"$text\"")

    val intro = stateShowing("SKIP INTRO")
    val recap = stateShowing("SKIP RECAP")
    check(intro != recap) { "Intro and recap resolve to the same state" }

    val stateRegister = guards.map { it.stateRegister }.distinct().singleOrNull()
        ?: error("Skip guards test different registers")
    // The click handler is the first object built from the state itself.
    val init = (guards.first().index until insns.size).firstOrNull { index ->
        val call = insns[index] as? Instruction35c ?: return@firstOrNull false
        call.opcode == Opcode.INVOKE_DIRECT &&
            (call.reference as MethodReference).name == "<init>" &&
            stateRegister in listOf(call.registerD, call.registerE, call.registerF, call.registerG)
                .take(call.registerCount - 1)
    } ?: error("Skip click handler not found")
    return SkipCta(intro, recap, stateRegister, init, (insns[init] as Instruction35c).registerC)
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
    description = "Presses Skip Intro and Skip Recap for you, and can jump to the next episode.",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val skipIntros by booleanOption(
        key = "skipIntros",
        default = true,
        title = "Intros",
        description = "Press Skip Intro when it shows.",
        required = true,
    )
    val skipRecaps by booleanOption(
        key = "skipRecaps",
        default = true,
        title = "Recaps",
        description = "Press Skip Recap when it shows.",
        required = true,
    )
    val autoNextEpisode by booleanOption(
        key = "autoNextEpisode",
        default = false,
        title = "Next episode",
        description = "Press Next Episode without waiting for the countdown.",
        required = true,
    )

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.AUTO_SKIP)
        applyNetflixDefault("nf_skip_intros", (skipIntros == true).toString())
        applyNetflixDefault("nf_skip_recaps", (skipRecaps == true).toString())
        applyNetflixDefault("nf_auto_next_episode", (autoNextEpisode == true).toString())

        // Netflix strips resource names, so map id -> name -> text.
        val textByName = mutableMapOf<String, String>()
        document("res/values/strings.xml").use { doc ->
            val nodes = doc.getElementsByTagName("string")
            for (i in 0 until nodes.length) {
                val node = nodes.item(i) as Element
                textByName[node.getAttribute("name")] = node.textContent.trim().removeSurrounding("\"")
            }
        }
        val textById = mutableMapOf<Long, String>()
        document("res/values/public.xml").use { doc ->
            val nodes = doc.getElementsByTagName("public")
            for (i in 0 until nodes.length) {
                val node = nodes.item(i) as Element
                if (node.getAttribute("type") != "string") continue
                val text = textByName[node.getAttribute("name")] ?: continue
                textById[node.getAttribute("id").removePrefix("0x").toLong(16)] = text
            }
        }

        var owner: String? = null
        var signature: String? = null
        classDefForEach { cls ->
            if (owner != null || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            cls.methods.firstOrNull { TAG_SKIP_CREDITS in it.stringConstants() }?.let {
                owner = cls.type
                signature = it.toString()
            }
        }
        val method = owner?.let { type -> mutableClassDefBy(type).methods.first { it.toString() == signature } }
            ?: throw PatchException("Netflix skip button composable not found")
        val cta = try {
            locateSkipCta(method.instructions.toList()) { textById[it] }
        } catch (e: IllegalStateException) {
            throw PatchException("Netflix skip button: ${e.message}")
        }
        method.addInstruction(
            cta.clickInitIndex + 1,
            "invoke-static { v${cta.clickRegister}, v${cta.stateRegister} }, " +
                "$AUTO_SKIPPER_CLASS->onSkipCta(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        val onCreate = ensureApplicationOnCreateHooked()
        val afterInit = onCreate.instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_STATIC_RANGE &&
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "onApplicationCreate"
        }.let { if (it >= 0) it + 1 else 0 }
        onCreate.addInstructions(
            afterInit,
            """
                const-string v0, "${escapeSmali(cta.introState)}"
                const-string v1, "${escapeSmali(cta.recapState)}"
                invoke-static {v0, v1}, $AUTO_SKIPPER_CLASS->configure(Ljava/lang/String;Ljava/lang/String;)V
            """.trimIndent(),
        )

        bindPostPlayNextEpisodeCtas()
    }
}

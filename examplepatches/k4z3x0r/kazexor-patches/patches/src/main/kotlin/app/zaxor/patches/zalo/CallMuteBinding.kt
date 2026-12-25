/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** Recognize the two opposing buttons' commands without invoking a UI toggle. */
private fun Instruction?.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction?.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun String.binaryName() = removePrefix("L").removeSuffix(";").replace('/', '.')

internal fun resolveMuteBinding(): String {
    val activity = classDefByOrNull("Lzm/voip/ui/incall/ZmInCallActivity;") ?: return ""
    val peer = ZaloVoipAndMessageAnchor.resolvePeerHolderChain()
    val matches = activity.methods.mapNotNull { method ->
        if (method.returnType != "V" || method.parameterTypes.map { it.toString() } != listOf("I")) return@mapNotNull null
        val code = method.implementation?.instructions?.toList() ?: return@mapNotNull null
        val pairs = code.indices.filter { i ->
            val ctor = code[i].methodRef()
            code[i].opcode == Opcode.INVOKE_DIRECT && ctor?.name == "<init>" &&
                ctor.parameterTypes.joinToString("") == "Ljava/lang/Object;ZI" &&
                code.getOrNull(i + 1)?.methodRef()?.parameterTypes?.joinToString("") == "Ljava/lang/Runnable;" &&
                code.getOrNull(i + 3)?.opcode == Opcode.IPUT_BOOLEAN
        }
        if (pairs.size != 2) return@mapNotNull null
        val (off, on) = pairs
        val ctor = code[on].methodRef() ?: return@mapNotNull null
        val send = code[on + 1].methodRef() ?: return@mapNotNull null
        val getter = code.getOrNull(on - 4).methodRef() ?: return@mapNotNull null
        if (code[off].methodRef() != ctor || code[off + 1].methodRef() != send ||
            code.getOrNull(off - 4).methodRef() != getter || getter.parameterTypes.isNotEmpty() ||
            getter.returnType != getter.definingClass || code[on - 4].opcode != Opcode.INVOKE_STATIC ||
            code[on + 1].opcode != Opcode.INVOKE_STATIC || send.returnType != "V" ||
            code[off + 3].fieldRef() != code[on + 3].fieldRef()) return@mapNotNull null
        val zero = code[off] as? FiveRegisterInstruction ?: return@mapNotNull null
        val one = code[on] as? FiveRegisterInstruction ?: return@mapNotNull null
        fun hasLiteral(reg: Int, value: Int) = code.take(off).any {
            it.opcode == Opcode.CONST_4 && (it as? OneRegisterInstruction)?.registerA == reg &&
                (it as? NarrowLiteralInstruction)?.narrowLiteral == value
        }
        if (zero.registerE != zero.registerF || one.registerF != zero.registerF || one.registerE == one.registerF ||
            !hasLiteral(one.registerE, 1) || !hasLiteral(one.registerF, 0) ||
            (code[on + 3] as? TwoRegisterInstruction)?.registerA != one.registerE) return@mapNotNull null
        val task = classDefByOrNull(ctor.definingClass) ?: return@mapNotNull null
        val body = task.methods.mapNotNull { it.implementation?.instructions?.toList() }.singleOrNull { ins ->
            ins.any { it.methodRef()?.name == "zrtc_peer_mute_audio" }
        } ?: return@mapNotNull null
        val index = body.indexOfFirst { it.methodRef()?.name == "zrtc_peer_mute_audio" }
        if (body.getOrNull(index - 1).fieldRef() != peer.pointerField ||
            body.getOrNull(index - 2).fieldRef() != peer.peerField) return@mapNotNull null
        val active = body.take(index).mapNotNull { it.methodRef() }.singleOrNull {
            it.definingClass == peer.holderGetter.definingClass && it.parameterTypes.isEmpty() && it.returnType == "Z"
        } ?: return@mapNotNull null
        val holder = classDefByOrNull(active.definingClass) ?: return@mapNotNull null
        if (holder.methods.none { it.name == active.name && it.parameterTypes.isEmpty() &&
                it.implementation?.instructions?.any { ins -> ins.methodRef()?.name == "zrtc_peer_is_in_call" } == true
            }) return@mapNotNull null
        val muted = body.take(index).filter { it.opcode == Opcode.IPUT_BOOLEAN }.mapNotNull { it.fieldRef() }
            .singleOrNull { it.definingClass == getter.definingClass } ?: return@mapNotNull null
        val group = body.drop(index).filter { it.opcode == Opcode.SGET_BOOLEAN }.mapNotNull { it.fieldRef() }
            .distinct().singleOrNull() ?: return@mapNotNull null
        val binding = listOf(getter.definingClass.binaryName(), getter.name, muted.name, ctor.definingClass.binaryName(),
            send.definingClass.binaryName(), send.name, active.definingClass.binaryName(), peer.holderGetter.name,
            active.name, peer.peerField.name, peer.pointerField.name, group.definingClass.binaryName(), group.name,
            code[on + 3].fieldRef()?.name ?: return@mapNotNull null).joinToString(",")
        Triple(method, pairs, binding)
    }
    val (method, sites, binding) = matches.singleOrNull() ?: return ""
    val target = mutableClassDefBy(activity.type).methods.single {
        it.name == method.name && it.returnType == method.returnType && it.parameterTypes == method.parameterTypes
    }
    // Cancel the pending request on either manual choice, before the host queues its own action.
    sites.asReversed().forEach { index ->
        target.addInstruction(index + 1, "invoke-static {}, Lapp/zaxor/extension/zalo/call/CallMute;->manualChoice()V")
    }
    registerTouched(PatchId.CALL_AUTOMATION, target)
    return binding
}

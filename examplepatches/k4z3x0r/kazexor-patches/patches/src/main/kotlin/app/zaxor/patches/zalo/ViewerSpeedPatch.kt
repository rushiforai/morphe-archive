/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val VIEWER = "Lcom/zing/zalo/ui/zviews/MinimizableVideoPlayerView;"
private const val SURFACE = "Lcom/zing/zalo/zmedia/view/ZVideoView;"
private const val BACKEND = "Lcom/zing/zalo/zmedia/player/ZMediaPlayer;"
private const val SPEED = "Lapp/zaxor/extension/zalo/settings/ViewerSpeed;"

private fun Method.refs() = implementation?.instructions?.mapNotNull { (it as? ReferenceInstruction)?.reference }.orEmpty()

/** Optional binding. Never rewrite the shared video start path used by live streams and editors. */
internal fun installViewerSpeed() {
    val surface = classDefByOrNull(SURFACE) ?: return
    val viewer = classDefByOrNull(VIEWER) ?: return
    val backend = classDefByOrNull(BACKEND) ?: return
    val (method, fields) = viewerBinding(surface, viewer, backend) ?: return
    val target = mutableClassDefBy(VIEWER).methods.single { it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == "V" }
    target.addInstructions(0, "invoke-static/range {p0 .. p1}, $SPEED->state(Ljava/lang/Object;I)V")
    bakeStringStub(SPEED, "binding", fields)
    registerTouched(PatchId.HIDDEN_ZALO_FEATURES, target)
}

internal fun viewerBinding(surface: ClassDef, viewer: ClassDef, backend: ClassDef): Pair<Method, String>? {
    if (surface.type != SURFACE || viewer.type != VIEWER || backend.type != BACKEND) return null
    for ((name, result) in listOf("getSpeed" to "F", "setSpeed" to "V")) {
        if (backend.methods.none { it.name == name && it.returnType == result && it.parameterTypes == listOf("F") &&
                AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) }) return null
    }
    val setter = surface.methods.singleOrNull { it.name == "setSpeed" && it.parameterTypes == listOf("F") && it.returnType == "V" } ?: return null
    if (setter.refs().filterIsInstance<MethodReference>().none {
            it.definingClass == BACKEND && it.name == "setSpeed" && it.parameterTypes == listOf("F")
        }) return null
    val player = setter.refs().filterIsInstance<FieldReference>().singleOrNull { it.definingClass == SURFACE } ?: return null
    val listener = surface.methods.singleOrNull { it.name == "setOnPlayerStateChangedListener" && it.parameterTypes.size == 1 }
        ?.parameterTypes?.single()?.toString() ?: return null
    val change = surface.methods.singleOrNull { it.name == "setCurrentState" && it.parameterTypes == listOf("I") } ?: return null
    val callback = change.refs().filterIsInstance<MethodReference>().singleOrNull {
        it.definingClass == listener && it.parameterTypes == listOf("I") && it.returnType == "V"
    } ?: return null
    val method = viewer.methods.singleOrNull {
        it.name == callback.name && it.parameterTypes == callback.parameterTypes && it.returnType == "V" &&
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
    } ?: return null
    val field = method.refs().filterIsInstance<FieldReference>().filter { it.definingClass == VIEWER && it.type == SURFACE }
        .distinct().singleOrNull() ?: return null
    val start = surface.methods.singleOrNull { it.name == "start" && it.parameterTypes.isEmpty() } ?: return null
    if (start.refs().none { it == change } || start.implementation?.instructions?.none { it.opcode == Opcode.INVOKE_INTERFACE } != false) return null
    return method to "${field.name},${player.name}"
}

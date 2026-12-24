/*
 * Portions adapted from Lustx Patches (https://codeberg.org/10kx/lustx-patches,
 * originally by sqzass, GPLv3) for ChapChap / Snapchat. See LUSTX_PORT.md.
 */
package fr.josselinonduty.snapchat.lustx

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.findMutableMethodOf
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import fr.josselinonduty.snapchat.snapBytecodePatch

private const val FLAG_SECURE = 0x2000

/** True for any invoke of Window.addFlags / Window.setFlags. */
private fun Instruction.isWindowFlagCall(): Boolean {
    val ref = getReference<MethodReference>() ?: return false
    return ref.definingClass == "Landroid/view/Window;" &&
        (ref.name == "addFlags" || ref.name == "setFlags")
}

private fun clearSecureBit(method: MutableMethod, invokeIndex: Int, reg: Int) {
    for (j in invokeIndex - 1 downTo 0) {
        val ins = method.getInstruction(j)
        val op = ins.opcode

        if (ins is NarrowLiteralInstruction && ins is OneRegisterInstruction && ins.registerA == reg) {
            val value = ins.narrowLiteral
            if (value and FLAG_SECURE != 0) {
                method.replaceInstruction(j, "const v$reg, ${value and FLAG_SECURE.inv()}")
            }
            return
        }

        if (isControlFlowOp(op)) return

        if (ins is OneRegisterInstruction && ins.registerA == reg) return
    }
}

/**
 * Lustx "Allow screenshots": strips FLAG_SECURE from Window.addFlags/setFlags calls so
 * screenshots and screen recording are not blocked by secure windows.
 */
val lustxAllowScreenshotsPatch = snapBytecodePatch(
    name = "Allow screenshots",
    description = "Safe: Lustx port: clears FLAG_SECURE from Window.addFlags/setFlags calls so Snapchat windows allow screenshots.",
    default = false,
) {
    execute {
        var patched = 0
        classDefForEach { classDef ->
            val mutable by lazy { mutableClassDefBy(classDef) }
            classDef.methods.forEach { method ->
                val impl = method.implementation ?: return@forEach
                val callIndices = impl.instructions.withIndex()
                    .filter { (_, ins) -> ins.isWindowFlagCall() }
                    .map { (i, _) -> i }
                if (callIndices.isEmpty()) return@forEach
                val mm = mutable.findMutableMethodOf(method)
                for (idx in callIndices) {
                    val ins = mm.getInstruction(idx)
                    val ref = ins.getReference<MethodReference>() ?: continue
                    val regs = argRegistersOf(ins) ?: continue
                    if (regs.size < 2) continue
                    clearSecureBit(mm, idx, regs[1]) // flags
                    if (ref.name == "setFlags" && regs.size >= 3) {
                        clearSecureBit(mm, idx, regs[2]) // mask
                    }
                    patched++
                }
            }
        }
        println("ChapChapLustx: Allow screenshots processed $patched Window flag call(s)")
    }
}

private fun Instruction.isSetSecureCall(): Boolean {
    val ref = getReference<MethodReference>() ?: return false
    return ref.definingClass == "Landroid/view/SurfaceView;" && ref.name == "setSecure"
}

private fun forceFalse(method: MutableMethod, invokeIndex: Int, reg: Int) {
    for (j in invokeIndex - 1 downTo 0) {
        val ins = method.getInstruction(j)
        val op = ins.opcode

        if (ins is NarrowLiteralInstruction && ins is OneRegisterInstruction && ins.registerA == reg) {
            if (ins.narrowLiteral != 0) method.replaceInstruction(j, "const/4 v$reg, 0x0")
            return
        }

        if (isControlFlowOp(op)) return

        if (ins is OneRegisterInstruction && ins.registerA == reg) return
    }
}

/** Lustx "Allow screen recording": clears SurfaceView.setSecure(true). */
val lustxAllowScreenRecordingPatch = snapBytecodePatch(
    name = "Allow screen recording",
    description = "Safe: Lustx port: clears SurfaceView.setSecure so Snapchat surfaces can be captured by screen recorders.",
    default = false,
) {
    dependsOn(lustxAllowScreenshotsPatch)

    execute {
        var patched = 0
        classDefForEach { classDef ->
            val mutable by lazy { mutableClassDefBy(classDef) }
            classDef.methods.forEach { method ->
                val impl = method.implementation ?: return@forEach
                if (impl.instructions.none { it.isSetSecureCall() }) return@forEach
                val mm = mutable.findMutableMethodOf(method)
                val idxs = mm.instructions.withIndex()
                    .filter { it.value.isSetSecureCall() }.map { it.index }
                for (idx in idxs) {
                    val regs = argRegistersOf(mm.getInstruction(idx)) ?: continue
                    if (regs.size >= 2) {
                        forceFalse(mm, idx, regs[1])
                        patched++
                    }
                }
            }
        }
        println("ChapChapLustx: Allow screen recording processed $patched SurfaceView.setSecure call(s)")
    }
}

private fun forceTrueBool(method: MutableMethod, invokeIndex: Int, reg: Int) {
    for (j in invokeIndex - 1 downTo 0) {
        val ins = method.getInstruction(j)
        val op = ins.opcode

        if (ins is NarrowLiteralInstruction && ins is OneRegisterInstruction && ins.registerA == reg) {
            if (ins.narrowLiteral != 1) method.replaceInstruction(j, "const/4 v$reg, 0x1")
            return
        }

        if (isControlFlowOp(op)) return

        if (ins is OneRegisterInstruction && ins.registerA == reg) return
    }
}

private val TEXT_SELECTION_METHODS = setOf("setTextIsSelectable", "setLongClickable")

/** Lustx "Allow text selection": forces setTextIsSelectable(true) / setLongClickable(true). */
val lustxAllowTextSelectionPatch = snapBytecodePatch(
    name = "Allow text selection",
    description = "Safe: Lustx port: forces setTextIsSelectable/setLongClickable true so more text can be selected and copied.",
    default = false,
) {
    execute {
        var patched = 0
        classDefForEach { classDef ->
            val mutable by lazy { mutableClassDefBy(classDef) }
            classDef.methods.forEach { method ->
                val impl = method.implementation ?: return@forEach
                val callIndices = impl.instructions.withIndex()
                    .filter { (_, ins) ->
                        val ref = ins.getReference<MethodReference>() ?: return@filter false
                        ref.name in TEXT_SELECTION_METHODS &&
                            ref.parameterTypes.size == 1 &&
                            ref.parameterTypes[0] == "Z" &&
                            ref.returnType == "V" &&
                            (
                                ref.definingClass == "Landroid/widget/TextView;" ||
                                    ref.definingClass == "Landroid/view/View;" ||
                                    ref.definingClass == "Landroid/widget/EditText;" ||
                                    ref.definingClass == "Landroid/widget/Button;"
                                )
                    }
                    .map { (i, _) -> i }
                if (callIndices.isEmpty()) return@forEach
                val mm = mutable.findMutableMethodOf(method)
                for (idx in callIndices) {
                    val regs = argRegistersOf(mm.getInstruction(idx)) ?: continue
                    if (regs.size >= 2) {
                        forceTrueBool(mm, idx, regs[1])
                        patched++
                    }
                }
            }
        }
        println("ChapChapLustx: Allow text selection processed $patched selection call(s)")
    }
}

/** Lustx "Bypass screenshot detection": early-returns ContentObserver/FileObserver callbacks. */
val lustxBypassScreenshotDetectionPatch = snapBytecodePatch(
    name = "Bypass screenshot detection",
    description = "Safe: Lustx port: blocks MediaStore ContentObserver and FileObserver screenshot detection callbacks.",
    default = false,
) {
    val blockContentObservers by booleanOption(
        key = "blockContentObservers",
        default = true,
        title = "Block MediaStore observers",
        description = "Block screenshot detection via media changes. Can break UI updates.",
    )
    val blockFileObservers by booleanOption(
        key = "blockFileObservers",
        default = true,
        title = "Block file observers",
        description = "Block screenshot detection via file watching.",
    )

    execute {
        var patched = 0
        classDefForEach { classDef ->
            val sc = classDef.superclass ?: return@classDefForEach
            val mc by lazy { mutableClassDefBy(classDef) }

            if (blockContentObservers == true && sc == "Landroid/database/ContentObserver;") {
                classDef.methods
                    .filter { it.name == "onChange" && it.returnType == "V" && it.implementation != null }
                    .forEach {
                        mc.findMutableMethodOf(it).returnEarly()
                        patched++
                    }
            }

            if (blockFileObservers == true && sc == "Landroid/os/FileObserver;") {
                classDef.methods
                    .filter { it.name == "onEvent" && it.returnType == "V" && it.implementation != null }
                    .forEach {
                        mc.findMutableMethodOf(it).returnEarly()
                        patched++
                    }
            }
        }
        println("ChapChapLustx: Bypass screenshot detection patched $patched observer method(s)")
    }
}

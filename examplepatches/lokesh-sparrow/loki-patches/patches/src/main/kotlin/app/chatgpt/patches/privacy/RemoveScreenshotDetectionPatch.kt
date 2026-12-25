/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.chatgpt.patches.privacy

import app.chatgpt.patches.shared.Constants.COMPATIBILITY_CHATGPT
import app.loki.patches.universal.menuFlagPatch
import app.loki.patches.universal.menuPatch
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/*
 * On Android 14 and newer ChatGPT registers Activity.registerScreenCaptureCallback (its "ScreenshotObserver", zj41.a
 * in 1.2026.335). When you take a screenshot the callback fires, ChatGPT shows its "Share screenshot" popup and logs a
 * ChatgptScreenshotObserved event. Removing the register call (and its matching unregister) means Android never tells
 * ChatGPT a screenshot was taken: no popup, no event. Screenshots themselves keep working as before.
 *
 * The DETECT_SCREEN_CAPTURE permission is left in the manifest on purpose: without it a register call that a later
 * release adds somewhere else would throw a SecurityException instead of just doing nothing.
 */

private val CALLBACKS = setOf("registerScreenCaptureCallback", "unregisterScreenCaptureCallback")

@Suppress("unused")
val removeScreenshotDetectionPatch = bytecodePatch(
    name = "Remove screenshot detection (ChatGPT)",
    description = "Taking a screenshot no longer opens ChatGPT's \"Share screenshot\" popup, and ChatGPT is not told " +
        "a screenshot was taken. Android 14 and newer.",
    default = true,
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_CHATGPT)
    dependsOn(menuPatch)
    dependsOn(menuFlagPatch("app.loki.menu.noscreenshot"))

    execute {
        var registers = 0
        classDefForEach { def ->
            if (def.type.startsWith("Lapp/")) return@classDefForEach
            val targets = def.methods.mapNotNull { method ->
                val hits = method.implementation?.instructions?.withIndex()?.filter { (_, insn) ->
                    (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ((insn as ReferenceInstruction).reference as? MethodReference)?.let {
                            it.name in CALLBACKS && it.parameterTypes.lastOrNull() == "Landroid/app/Activity\$ScreenCaptureCallback;"
                        } == true
                }?.map { it.index to (((it.value as ReferenceInstruction).reference as MethodReference).name) }.orEmpty()
                if (hits.isEmpty()) null else method to hits
            }
            if (targets.isEmpty()) return@classDefForEach
            val mutable = mutableClassDefBy(def)
            targets.forEach { (method, hits) ->
                val target = mutable.methods.first {
                    it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
                }
                // Both calls return void, so a nop in their place leaves the surrounding code untouched.
                hits.forEach { (index, name) ->
                    target.replaceInstruction(index, "nop")
                    if (name == "registerScreenCaptureCallback") registers++
                }
            }
        }
        if (registers == 0) throw PatchException("ChatGPT: the screen capture callback registration was not found")
        java.util.logging.Logger.getLogger("Loki")
            .info("Remove screenshot detection (ChatGPT): $registers registration(s) removed")
    }
}

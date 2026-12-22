/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure

import app.fakh.patches.shared.methodsWith
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val DYNAMIC_POPUP_PACKAGE = "Lcom/apkpure/aegon/popups/dynamic/"

/**
 * The dynamic popup manager shows the server's image popups (a game's artwork with a download button) from the one
 * method of its package that also releases the popup queue with the "DynamicPopup" key.
 */
internal val hidePromoPopupsPatch = patch {
    execute {
        val shows = methodsWith(string("DynamicPopup")) { _, classDef -> classDef.type.startsWith(DYNAMIC_POPUP_PACKAGE) }
            .flatMap { (classDef, method) ->
                val mutable = mutableClassDefBy(classDef).methods.first { it == method }
                mutable.instructions.withIndex().filter { (_, instruction) ->
                    instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                        (instruction as ReferenceInstruction).reference.toString().endsWith("->show()V")
                }.map { mutable to it.index }
            }
        if (shows.size != 1) throw PatchException("APKPure: expected 1 dynamic popup show(), found ${shows.size}")
        shows.single().let { (method, index) -> method.replaceInstruction(index, "nop") }
    }
}

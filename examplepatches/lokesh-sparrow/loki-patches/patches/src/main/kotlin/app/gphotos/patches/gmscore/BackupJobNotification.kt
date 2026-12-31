/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.gphotos.patches.gmscore

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val PARAMETERS = listOf("Landroid/app/job/JobParameters;", "I", "Landroid/app/Notification;", "I")

private fun isJobNotification(instruction: Any): Boolean {
    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ref.name == "setNotification" && ref.parameterTypes.map(CharSequence::toString) == PARAMETERS
}

private fun Method.posts() = implementation?.instructions?.any(::isJobNotification) == true

/**
 * Android 14+ kills an app whose background job shows a notification on a channel that does not exist. Photos' backup
 * job can run before the patched copy has created it (issue #51), so the call goes through Loki, which makes it first.
 */
internal fun BytecodePatchContext.keepBackupJobNotification() {
    val found = mutableListOf<com.android.tools.smali.dexlib2.iface.ClassDef>()
    classDefForEach { def -> if (!def.type.startsWith("Lapp/") && def.methods.any { it.posts() }) found += def }

    var replaced = 0
    found.forEach { def ->
        mutableClassDefBy(def).methods.filter { it.posts() }.forEach { method ->
            method.implementation!!.instructions.toList().forEachIndexed { index, instruction ->
                if (!isJobNotification(instruction) || instruction.opcode != Opcode.INVOKE_VIRTUAL) return@forEachIndexed
                val call = instruction as FiveRegisterInstruction
                method.replaceInstruction(
                    index,
                    "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE}, v${call.registerF}, " +
                        "v${call.registerG} }, Lapp/loki/extension/PhotosJobs;->setNotification(" +
                        "Landroid/app/job/JobService;Landroid/app/job/JobParameters;ILandroid/app/Notification;I)V",
                )
                replaced++
            }
        }
    }
    if (replaced == 0) throw PatchException("Google Photos' backup notification call was not found")
}

/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.gphotos.patches.gmscore

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** The Play services version from which Photos reads account profiles through "profile sync". */
private const val PROFILE_SYNC_VERSION = 19621000

/** Where Photos picks its account profile loader: the index of the version it compares with, or -1. */
private fun Method.profileLoaderCheck(): Int {
    val code = implementation?.instructions?.toList() ?: return -1
    val named = code.any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "OneGoogle" }
    return if (named) code.indexOfFirst { (it as? NarrowLiteralInstruction)?.narrowLiteral == PROFILE_SYNC_VERSION } else -1
}

/**
 * Photos has two loaders for the account's name, picture and Google One ring. The newer one, "profile sync", gets a
 * profile from MicroG-RE 8.0.2 that comes two starts late and never says who is a Google One member, so the ring is
 * missing. The older one asks for both directly and works with every MicroG-RE 8, so the version check always picks it.
 */
internal fun BytecodePatchContext.useDirectAccountProfiles() {
    val found = mutableListOf<ClassDef>()
    classDefForEach { def -> if (def.methods.any { it.profileLoaderCheck() >= 0 }) found += def }

    var changed = 0
    found.forEach { def ->
        mutableClassDefBy(def).methods.filter { it.profileLoaderCheck() >= 0 }.forEach { method ->
            val code = method.implementation!!.instructions.toList()
            val from = method.profileLoaderCheck()
            val result = (from..minOf(from + 3, code.lastIndex)).firstOrNull { code[it].opcode == Opcode.MOVE_RESULT }
                ?: throw PatchException("Google Photos' account profile check has changed")
            val register = (code[result] as OneRegisterInstruction).registerA
            // Any answer but 0 means "this Play services is too old for profile sync".
            method.addInstructions(result + 1, "const/16 v$register, 0x1")
            changed++
        }
    }
    if (changed != 1) throw PatchException("Google Photos' account profile check: expected one, found $changed")
}

/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.dopaminetv

import app.fakh.patches.dopaminetv.shared.Constants.COMPATIBILITY_DOPAMINETV
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * The trial state comes from `GET /api/v1/license/status`. The client asks whether the device is
 * subject to enforcement with `JSONObject.optBoolean("enforced", false)`; when that returns false
 * the mapper returns `LicenseStatus(enforced=false, ...)` and `LicenseGate` plays the content
 * without ever showing the activation screen. Overwriting the `move-result` of that call with
 * `const/4 0` makes the server's trial countdown irrelevant.
 *
 * The mapper's own class name is R8-obfuscated, so it is located through the request path string.
 */
private const val STATUS_PATH = "/api/v1/license/status"

@Suppress("unused")
val removeTrialLimitPatch = patch(
    name = "Remove trial limit",
    description = "Removes the trial countdown, so the app never asks for a donation to stay activated.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DOPAMINETV)
    category("Premium")

    execute {
        val licenseClassDef = classDefByStrings(STATUS_PATH).singleOrNull()
            ?: throw PatchException("DopamineTV: license client class not found.")
        val licenseClient = mutableClassDefBy(licenseClassDef)
        val method = licenseClient.methods.firstOrNull { impl ->
            val body = impl.implementation ?: return@firstOrNull false
            impl.parameterTypes.isNotEmpty() &&
                body.instructions.any { inst ->
                    ((inst as? ReferenceInstruction)?.reference as? StringReference)?.string == "enforced"
                }
        } ?: throw PatchException("DopamineTV: license status mapper method not found.")

        val instructions = method.implementation!!.instructions.toList()
        val enforcedIndexes = instructions.withIndex().mapNotNull { (index, inst) ->
            if (((inst as? ReferenceInstruction)?.reference as? StringReference)?.string != "enforced") {
                return@mapNotNull null
            }
            (index + 1..index + 3).firstOrNull { offset ->
                val candidate = instructions.getOrNull(offset) ?: return@firstOrNull false
                val reference = (candidate as? ReferenceInstruction)?.reference as? MethodReference
                candidate.opcode == Opcode.INVOKE_VIRTUAL &&
                    reference?.definingClass == "Lorg/json/JSONObject;" && reference.name == "optBoolean"
            }
        }
        if (enforcedIndexes.isEmpty()) {
            throw PatchException("DopamineTV: optBoolean(\"enforced\") call not found in the license status mapper.")
        }

        val patched = enforcedIndexes.count { index ->
            val moveResult = instructions.getOrNull(index + 1)
            if (moveResult?.opcode != Opcode.MOVE_RESULT) {
                false
            } else {
                val register = (moveResult as OneRegisterInstruction).registerA
                method.replaceInstruction(index + 1, "const/4 v$register, 0x0")
                true
            }
        }
        if (patched == 0) {
            throw PatchException("DopamineTV: no move-result follows the optBoolean(\"enforced\") call.")
        }
    }
}

package app.template.patches.fctv33

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_FCTV33
import app.template.patches.shared.patching.replaceWithCleanBody
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * fctv33 3.0.325 — never show the update dialog as mandatory.
 *
 * `AppUpdate` decides the flag as `minCode > installed versionCode` and passes it to
 * `UpdateAppDialog.setForce(Z)`. The dialog then reads `isForce` in four places: it hides the
 * "later" option, consumes the back key, blocks dismissal, and turns off cancelling. Forcing the
 * argument to `false` in `setForce` covers both update entry points (`showUpdate` and
 * `showUpdateByApp`) in one edit, because `setForce` is the only writer of that field.
 *
 * The version check itself is left alone: the update is still offered when a newer build exists,
 * and the user may dismiss it.
 */
@Suppress("unused")
val fctv33NoForcedUpdatePatch = bytecodePatch(
    name = "Remove forced update",
    description = "Stops the app from requiring an update before it opens. " +
        "The update prompt can be dismissed and the app keeps working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FCTV33)

    execute {
        val setForce = SetForceFingerprint.method

        // Idempotency: a previous run leaves `const/4 v0, 0x0` / `iput-boolean v0, v1` / `return-void`.
        val body = setForce.implementation?.instructions?.toList().orEmpty()
        if (body.size == 3 && body[0].opcode == Opcode.CONST_4 &&
            (body[0] as? NarrowLiteralInstruction)?.narrowLiteral == 0
        ) {
            println("fctv33: forced update already removed — nothing to do.")
            return@execute
        }

        // ---- guard 1: setForce is still a bare field write ------------------------------------
        // Stock is `iput-boolean p1, p0, isForce:Z` / `return-void`. Anything more means the setter
        // has grown logic, and replacing it could skip work.
        val writesIsForce = body.size == 2 &&
            body[0].let { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference
                insn.opcode == Opcode.IPUT_BOOLEAN &&
                    ref != null && ref.definingClass == UPDATE_APP_DIALOG_CLASS && ref.name == "isForce"
            }
        if (!writesIsForce) {
            throw PatchException(
                "UpdateAppDialog.setForce is no longer a bare write of isForce " +
                    "(${body.size} instructions). Re-audit before forcing it to false.",
            )
        }

        // ---- guard 2: nothing else decides the flag -------------------------------------------
        // A second writer of isForce would bypass the forced-to-false argument. Count them.
        var fieldWriters = 0
        classDefForEach { classDef ->
            for (method in classDef.methods) {
                val insns = method.implementation?.instructions ?: continue
                for (insn in insns) {
                    val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                    if (ref.definingClass == UPDATE_APP_DIALOG_CLASS && ref.name == "isForce" &&
                        insn.opcode == Opcode.IPUT_BOOLEAN
                    ) {
                        fieldWriters++
                    }
                }
            }
        }
        if (fieldWriters != 1) {
            throw PatchException(
                "Expected 1 writer of UpdateAppDialog->isForce (setForce itself), found $fieldWriters. " +
                    "Another path can set the flag. Re-audit.",
            )
        }

        // ---- the patch ------------------------------------------------------------------------
        // Frame: v0 = scratch, v1 = this, v2 = the Z argument. `const/4 v0, 0x0` / `iput-boolean
        // v0, v1, isForce` / `return-void`.
        val mutableDialog = mutableClassDefBy(UPDATE_APP_DIALOG_CLASS)
        val mutableSetForce = mutableDialog.methods.firstOrNull { candidate ->
            candidate.name == setForce.name && candidate.parameterTypes == setForce.parameterTypes
        } ?: throw PatchException("UpdateAppDialog->setForce is not mutable in this build.")
        mutableSetForce.replaceWithCleanBody(
            owner = mutableDialog,
            registerCount = 3,
            smaliBody = """
                const/4 v0, 0x0
                iput-boolean v0, v1, $UPDATE_APP_DIALOG_CLASS->isForce:Z
                return-void
            """,
        )

        println("fctv33: forced update removed — setForce now always clears isForce.")
    }
}

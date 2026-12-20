/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.gboard.patches.privileged

import app.gboard.patches.flags.gboardMenuEntryPatch
import app.gboard.patches.shared.Constants
import app.jigar.patches.universal.menuFlagPatch
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Gboard decides whether a package is Google's own by comparing its signature digest with three certificates it
 * carries inside itself (SignatureUtils). The features Google only turns on for its own build are gated behind
 * that answer, and a patched copy can never match: Morphe signs the APK with this bundle's key.
 *
 * The check is `static boolean a(Context, String)`: it asks its own class for the package's digest
 * (`static byte[] c(Context, String)`) and compares it with the three arrays through `Arrays.equals`. Neither the
 * class nor the method name survives R8, so it is found by that shape: the parameter pair, one `Arrays.equals`
 * call, one `getSignatureSha256DigestForPackage` log string. The injected call answers true for this app and hands
 * every other question back to the original code, so nothing else changes its answer.
 */
private val signatureCheck = Fingerprint(
    returnType = "Z",
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes.map { it.toString() } ==
            listOf("Landroid/content/Context;", "Ljava/lang/String;") &&
            method.implementation?.instructions?.any { instruction ->
                val ref = (instruction as? ReferenceInstruction)?.reference
                ref is MethodReference && ref.definingClass == "Ljava/util/Arrays;" && ref.name == "equals"
            } == true
    },
)

internal val gboardSignaturePatch = bytecodePatch(
    name = "Signature check (Gboard)",
    description = "Tells Gboard it is Google's own build, so the Pixel-only features reach a patched copy. Only " +
        "Gboard's check about itself is answered.",
) {
    category("Install")
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(menuPatch, gboardMenuEntryPatch, menuFlagPatch("app.jigar.menu.signature"))
    execute {
        val method = signatureCheck.method
        // A static method taking two references has locals up to v0; refuse rather than assemble nonsense.
        if (method.implementation!!.registerCount < 3) {
            throw PatchException("Gboard: the signature check has no free register")
        }
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p1}, Lapp/jigar/extension/GboardSignature;->trusted(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/Boolean;
                move-result-object v0
                if-eqz v0, :jigar_real
                invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
                move-result v0
                return v0
            """.trimIndent(),
            ExternalLabel("jigar_real", method.getInstruction(0)),
        )
    }
}

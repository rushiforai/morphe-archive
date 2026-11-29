/*
 * Copyright (C) 2026 gogamid
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Appearance backups are laid out as `key material (16) | IV (16) | AES-CBC
 * ciphertext`, but the decryptor derives the material length from a static byte
 * in ProjectivyAccessibilityService:
 *
 *   4.73: `s0:B = 2`      4.74: `r0:B = 2`
 *
 * That makes it consume 18 + 16 bytes, leaving ciphertext that is not block
 * aligned, so every preset import throws
 * `IllegalBlockSizeException: WRONG_FINAL_BLOCK_LENGTH` and the UI only shows
 * "An error occurred".
 *
 * The patch discovers the decryptor by its own key-derivation string, reads the
 * offset field from its first instruction, and initialises that field to 0.
 * No class or field names are hard-coded, so R8 renames between builds do not
 * break it.
 */
package app.gogamid.morphed.patches.projectivy

import app.gogamid.morphed.patches.shared.Constants.COMPATIBILITY_PROJECTIVY
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val fixThemePresetImportPatch = bytecodePatch(
    name = "Fix theme preset import",
    description = "Fixes importing appearance presets (Settings > Appearance > Themes > Import), which fails with an error because the appearance decryptor uses a wrong key-material offset.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PROJECTIVY)

    execute {
        val decryptor = ThemeDecryptorFingerprint.method
        val offsetField = (decryptor.instructions.first() as? ReferenceInstruction)?.reference
            as? FieldReference
        check(offsetField != null && offsetField.type == "B") {
            "Projectivy appearance decryptor no longer starts with a byte offset field"
        }
        val reference = "${offsetField.definingClass}->${offsetField.name}:B"

        val clinit = Fingerprint(
            definingClass = offsetField.definingClass,
            name = "<clinit>",
            returnType = "V",
        ).method
        val index = clinit.instructions.indexOfFirst { instruction ->
            (instruction as? ReferenceInstruction)?.reference?.toString() == reference
        }
        check(index > 0) { "Projectivy offset initialiser not found" }

        val sput = clinit.instructions[index] as OneRegisterInstruction
        val previous = clinit.instructions[index - 1]
        val alreadyFixed = previous is NarrowLiteralInstruction && previous.narrowLiteral == 0
        if (!alreadyFixed) {
            clinit.replaceInstruction(index - 1, "const/4 v${sput.registerA}, 0x0")
        }
    }
}

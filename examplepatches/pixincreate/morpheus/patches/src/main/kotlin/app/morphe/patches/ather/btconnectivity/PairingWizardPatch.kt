/*
 * Ather Morphe patches.
 * Copyright 2026 pixincreate.
 * SPDX-License-Identifier: Apache-2.0
 */

package app.morphe.patches.ather.btconnectivity

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val PERMISSION_TYPE = "Lcom/ather/btconnectivity/ui/permission/v0;"
private const val PERMISSION_TYPE_ARRAY = "[$PERMISSION_TYPE"

// Ather 13.5.0 ships the same constructor under the z0 name and fills a u0 array.
private const val PERMISSION_TYPE_1350 = "Lcom/ather/btconnectivity/ui/permission/u0;"
private const val PERMISSION_TYPE_ARRAY_1350 = "[$PERMISSION_TYPE_1350"

// Ather 13.6.0 moved the wizard to a0 and its entry type to a0$b.
private const val PERMISSION_TYPE_1360 = "Lcom/ather/btconnectivity/ui/permission/a0\$b;"
private const val PERMISSION_TYPE_ARRAY_1360 = "[$PERMISSION_TYPE_1360"

// Ather 14.0.0 moved the wizard to f0 and its entry type to f0$b.
private const val PERMISSION_TYPE_1400 = "Lcom/ather/btconnectivity/ui/permission/f0\$b;"
private const val PERMISSION_TYPE_ARRAY_1400 = "[$PERMISSION_TYPE_1400"

/**
 * Matches the constructor that builds the pairing wizard's permission list.
 *
 * ```
 * public a1(Application, SessionManager, e, l)
 * ```
 *
 * The constructor builds a five-element `v0[]` with `filled-new-array`:
 * call logs, manage calls, contacts, SMS and Nearby device. The wizard then walks
 * that array and asks for each entry.
 *
 * Both names are obfuscated, and the 13.5.1 build renamed them (`z0` -> `a1`,
 * `u0` -> `v0`), so the fingerprint pins the defining class and the array type the
 * constructor fills.
 */
internal object PairingWizardPermissionFingerprint : Fingerprint(
    definingClass = "Lcom/ather/btconnectivity/ui/permission/a1;",
    name = "<init>",
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            instruction.opcode == Opcode.FILLED_NEW_ARRAY &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == PERMISSION_TYPE_ARRAY
        } == true
    },
)

/**
 * Matches the same constructor in the 13.5.0 build (`z0` filling a `u0[]`).
 */
internal object PairingWizardPermissionFingerprint1350 : Fingerprint(
    definingClass = "Lcom/ather/btconnectivity/ui/permission/z0;",
    name = "<init>",
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            instruction.opcode == Opcode.FILLED_NEW_ARRAY &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == PERMISSION_TYPE_ARRAY_1350
        } == true
    },
)

/**
 * Matches the same constructor in the 13.6.0 build (`a0` filling an `a0$b[]`).
 */
internal object PairingWizardPermission1360Fingerprint : Fingerprint(
    definingClass = "Lcom/ather/btconnectivity/ui/permission/a0;",
    name = "<init>",
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            instruction.opcode == Opcode.FILLED_NEW_ARRAY &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == PERMISSION_TYPE_ARRAY_1360
        } == true
    },
)

/** Matches the 14.0.0 wizard (`f0` filling an `f0$b[]`). */
internal object PairingWizardPermission1400Fingerprint : Fingerprint(
    definingClass = "Lcom/ather/btconnectivity/ui/permission/f0;",
    name = "<init>",
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            instruction.opcode == Opcode.FILLED_NEW_ARRAY &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == PERMISSION_TYPE_ARRAY_1400
        } == true
    },
)

/**
 * Narrows the pairing wizard to the permission it actually needs.
 *
 * The wizard asks for call logs, manage calls, contacts, SMS and Nearby device in one
 * pass. Only Nearby device access is required to pair a scooter; the rest back optional
 * dashboard features. The build shrinks the array to the Nearby device entry, so the
 * wizard stops asking for permissions that have no use on a de-Googled or work phone.
 * Nothing is faked: the app simply never requests the other permissions.
 *
 * Equivalent smali (verified against 13.5.1, versionCode 324):
 * ```
 * filled-new-array {v1}, [Lcom/ather/btconnectivity/ui/permission/v0;
 * ```
 *
 * `v1` holds the Nearby device entry (`PermissionType.NEARBY_DEVICE`).
 */
@Suppress("unused")
val pairingWizardPatch = bytecodePatch(
    name = "Pairing wizard",
    description = "Makes the setup wizard ask only for Nearby device access, so scooter " +
        "pairing completes without call log, contact or SMS permissions.",
) {
    compatibleWith(Compatibility(name = "Ather", packageName = "com.athermobileapp"))

    execute {
        val match = PairingWizardPermission1400Fingerprint.matchOrNull()
            ?: PairingWizardPermission1360Fingerprint.matchOrNull()
            ?: PairingWizardPermissionFingerprint.matchOrNull()
            ?: PairingWizardPermissionFingerprint1350.matchOrNull()
            ?: throw IllegalStateException("Pairing wizard permission list was not found.")

        val array = when (match.originalClassDef.type) {
            "Lcom/ather/btconnectivity/ui/permission/f0;" -> PERMISSION_TYPE_ARRAY_1400
            "Lcom/ather/btconnectivity/ui/permission/a1;" -> PERMISSION_TYPE_ARRAY
            "Lcom/ather/btconnectivity/ui/permission/a0;" -> PERMISSION_TYPE_ARRAY_1360
            else -> PERMISSION_TYPE_ARRAY_1350
        }

        match.method.apply {
            val body = implementation ?: throw IllegalStateException(
                "Pairing wizard permission list has no body to patch.",
            )

            val index = body.instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.FILLED_NEW_ARRAY &&
                    (instruction as? ReferenceInstruction)?.reference?.toString() == array
            }
            if (index < 0) {
                throw IllegalStateException("Pairing wizard permission array was not found.")
            }

            replaceInstruction(index, "filled-new-array {v1}, $array")
        }
    }
}

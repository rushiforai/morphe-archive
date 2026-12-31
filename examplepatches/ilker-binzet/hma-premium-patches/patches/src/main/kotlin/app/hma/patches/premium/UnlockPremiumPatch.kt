package app.hma.patches.premium

import app.hma.patches.shared.Constants.COMPATIBILITY_HIDEMYANDROID
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.retainOriginalV2Signature
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Unlocks premium.
 *
 * Hide My Android keeps its premium state in a single global flag (`<class>;-><flag>:Z`,
 * `public volatile`). The flag has a single reader (a getter); its writes come from the native
 * license validation (`validateLicenseNative`, `evalBlobNative`) and from an offline fallback.
 * The Java side has no expiry comparison at all (the expiry lives in native code), so pinning the
 * flag also removes the time limit.
 *
 * Layers applied:
 *  1. The getter always returns `true`
 *  2. Both native wrappers always return `true`
 *  3. Every write to the flag is forced to `1` (re-validation cannot flip it back)
 *  4. The constructor of the flag's class initialises it to `true` (the app counts as premium from launch)
 */
@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock premium",
    description = "Unlocks premium: license validation, the offline decision, every write to the " +
        "premium flag and its default value are pinned to true.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HIDEMYANDROID)

    execute {
        // 1) The getter that reads the flag always returns true.
        PremiumFlagGetterFingerprint.method.returnEarly(true)

        // 2) The native license wrappers always return true.
        ValidateLicenseFingerprint.method.returnEarly(true)
        EvalBlobFingerprint.method.returnEarly(true)

        // 3) Take the owning class and the flag name from the getter match.
        val flag = PremiumFlagGetterFingerprint.instructionMatches
            .first { it.fieldReference?.type == "Z" }
            .fieldReference!!
        val owner = flag.definingClass
        require(flag.type == "Z") { "Premium flag is not a boolean: $flag" }

        // 4) Force every write to the flag to 1 (all classes, all methods).
        fieldAccess(opcode = Opcode.IPUT_BOOLEAN, definingClass = owner, name = flag.name)
            .matchAllMethodIndicesForEach { index ->
                val register = getInstruction<OneRegisterInstruction>(index).registerA
                val opcode = if (register < 16) "const/4" else "const/16"
                addInstructions(index, "$opcode v$register, 0x1")
            }

        // 5) Default value in the constructor: set the flag to true before every exit.
        val ownerClass = mutableClassDefBy(owner)
        ownerClass.methods
            .filter { it.name == "<init>" }
            .forEach { method ->
                method.implementation?.instructions
                    ?.mapIndexedNotNull { index, instruction ->
                        index.takeIf { instruction.opcode == Opcode.RETURN_VOID }
                    }
                    ?.reversed()
                    ?.forEach { index ->
                        method.addInstructions(
                            index,
                            """
                                const/4 t0, 0x1
                                iput-boolean t0, p0, $owner->${flag.name}:Z
                            """,
                        )
                    }
            }
    }
}

/**
 * Keeps the original (v2) APK signature.
 *
 * The app sends `signing_cert_sha256` to the license server, so a re-signed install is recognised
 * server-side only if the original signature is kept. Keeping v2 requires minSdk 28 (Hide My
 * Android is minSdk 28). Turn this patch off if installation misbehaves.
 */
@Suppress("unused")
val keepOriginalSignaturePatch = patch(
    name = "Keep original signature",
    description = "Keeps the original v2 signature so the app is not treated as re-signed " +
        "(the certificate digest sent to the license server stays unchanged).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HIDEMYANDROID)

    execute {
        retainOriginalV2Signature()
    }
}

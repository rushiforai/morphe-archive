package app.leoo0x1.patches.pixelcamera.privacy

import app.leoo0x1.patches.pixelcamera.shared.Constants.COMPATIBILITY_PIXEL_CAMERA
import app.leoo0x1.patches.pixelcamera.shared.implementationOrThrow
import app.leoo0x1.patches.pixelcamera.shared.mutableMethod
import app.leoo0x1.patches.pixelcamera.shared.replaceConstString
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Camera Coach (Gemini / Pixel Daimon) is controlled by the Phenotype flag
 * `camera.enable_coach`. Its key is registered in `Lkpk.<clinit>` and its default value
 * is set to true in `Lkpk.a(Ksv)` before being read from the google_camera_app config.
 *
 * Renaming the key to `camera.enable_coach.disabled` prevents the shipped Phenotype
 * config from enabling it, and flipping the registered default from true to false makes
 * `Lkpk.b` false. `jbw.a()` then returns an empty Coach config and the Coach UI and
 * Daimon/Aratea request paths stay off.
 */
@Suppress("unused")
val disableCameraCoachPatch = patch(
    name = "Disable Camera Coach",
    description = "Disables Pixel Camera's Camera Coach (Gemini / Pixel Daimon) at its " +
        "master feature flag: the Phenotype key is renamed so the shipped config cannot " +
        "override it, and its default is changed from true to false. The Coach guidance UI " +
        "and its AI request paths stay off."
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA)

    execute {
        // Lkpk.<clinit>: rename the master flag key so the Phenotype config cannot enable it.
        mutableMethod("Lkpk;", "<clinit>")
            .replaceConstString("camera.enable_coach", "camera.enable_coach.disabled")

        // Lkpk.a(Ksv): the default registration for Lkpk.b is
        // `sget-object v0, Lkpk->b; const/4 v1, 0x1`. Change that constant to 0.
        val registerDefaults = mutableMethod("Lkpk;", "a", "Lksv;")
        val instructions = registerDefaults.implementationOrThrow.instructions
        val flagIndex = instructions.indexOfFirst { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? FieldReference)?.let { reference ->
                    reference.definingClass == "Lkpk;" && reference.name == "b"
                } == true
        }
        if (flagIndex < 0) {
            throw PatchException("Lkpk.a(Lksv;) does not read the camera.enable_coach flag.")
        }

        val constIndex = flagIndex + 1
        val constInstruction = registerDefaults.getInstruction(constIndex)
        if (constInstruction.opcode != Opcode.CONST_4) {
            throw PatchException("Lkpk.a(Lksv;) does not register a constant default after Lkpk.b.")
        }

        val register = registerDefaults.getInstruction<OneRegisterInstruction>(constIndex).registerA
        registerDefaults.replaceInstruction(constIndex, "const/4 v$register, 0x0")
    }
}

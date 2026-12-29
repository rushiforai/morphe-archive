package app.aapam.patches.zee5.ads

import app.aapam.patches.zee5.shared.Constants
import app.aapam.patches.zee5.shared.MediaSourceFactoryFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x

@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disable ads",
    description = "Removes Google IMA ad insertion (client-side and " +
        "server-side DAI) from the ZEE5 player. The media source factory is " +
        "returned DRM-configured but with ad-insertion components never attached, " +
        "so content and DRM playback are unaffected.",
) {
    compatibleWith(Constants.COMPATIBILITY_ZEE5_TV)

    execute {
        val method = MediaSourceFactoryFingerprint.method

        // First instruction filter in MediaSourceFactoryFingerprint matches
        // setLocalAdInsertionComponents(...), directly after DRM setup.
        val index = MediaSourceFactoryFingerprint.instructionMatches.first().index

        // At this point v0 holds the DefaultMediaSourceFactory already configured
        // with the DRM session manager provider, so returning it is safe.
        method.addInstruction(index, BuilderInstruction11x(Opcode.RETURN_OBJECT, 0))
    }
}

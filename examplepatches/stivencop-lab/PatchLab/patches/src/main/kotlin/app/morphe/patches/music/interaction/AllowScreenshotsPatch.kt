package app.morphe.patches.music.interaction

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patches.music.settings.PATCHLAB_MUSIC_PREFS_DESCRIPTOR
import app.morphe.patches.music.settings.patchLabMusicSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructions
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

internal object MusicSecureSurfaceViewCtorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    filters = listOf(
        methodCall(definingClass = "Landroid/view/SurfaceView;", name = "setSecure"),
    ),
)

@Suppress("unused")
val allowMusicScreenshotsPatch = patch(
    name = "Allow screenshots and screen recording",
    description = "Routes SurfaceView.setSecure(true) through PatchLab Music settings so screenshots and " +
        "screen recordings work on non-DRM surfaces. Hardware Widevine L1 restrictions remain enforced by Android.",
    default = true,
) {
    category("Interaction")
    compatibleWith(*AppCompatibilities.youtubeMusic())
    dependsOn(patchLabMusicSettingsPatch)

    execute {
        val match = MusicSecureSurfaceViewCtorFingerprint
        val idx = match.instructionMatches.first().index
        val call = match.method.instructions[idx] as? FiveRegisterInstruction
            ?: throw PatchException("Unexpected setSecure call format")
        val boolReg = call.registerD
        match.method.addInstructions(
            idx,
            """
                invoke-static/range { v$boolReg .. v$boolReg }, $PATCHLAB_MUSIC_PREFS_DESCRIPTOR->effectiveSurfaceSecure(Z)Z
                move-result v$boolReg
            """.trimIndent(),
        )
    }
}

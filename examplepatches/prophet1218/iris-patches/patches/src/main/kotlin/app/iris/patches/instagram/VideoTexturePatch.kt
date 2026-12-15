package app.iris.patches.instagram

import app.iris.patches.shared.Constants.COMPATIBILITY_INSTAGRAM
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import java.util.logging.Logger

private const val USER_SESSION = "Lcom/instagram/common/session/UserSession;"
private const val SDK_INT = "Landroid/os/Build\$VERSION;->SDK_INT:I"

/** Whether [method] is static and reads Build.VERSION.SDK_INT. */
private fun readsSdkInt(method: Method): Boolean =
    AccessFlags.STATIC.isSet(method.accessFlags) &&
        method.implementation?.instructions?.any { instruction ->
            instruction.opcode == Opcode.SGET &&
                (instruction as? ReferenceInstruction)?.reference?.toString() == SDK_INT
        } == true

/**
 * Instagram's choice between a SurfaceView and a TextureView for a video: the static
 * (UserSession, String) -> boolean method that reads the phone model (found thanks to HushGram's
 * VideoSurfacePatch, GPLv3). LX/06As;->A01 in 457.0.0.55.73.
 */
object VideoSurfaceChoiceFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(USER_SESSION, "Ljava/lang/String;"),
    filters = listOf(
        fieldAccess(definingClass = "Landroid/os/Build;", name = "MODEL")
    )
)

/**
 * The same choice from Instagram 459 on: it also takes the player's own demand for a TextureView
 * (a third, boolean parameter) and no longer loads a phone model name, so it is told apart by
 * reading both Build.MODEL and Build.VERSION.SDK_INT (as HushGram finds it on 459.0.0.47.68).
 */
object VideoSurfaceChoiceWithDemandFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(USER_SESSION, "Ljava/lang/String;", "Z"),
    filters = listOf(
        fieldAccess(definingClass = "Landroid/os/Build;", name = "MODEL")
    ),
    custom = { method, _ -> readsSdkInt(method) }
)

@Suppress("unused")
val videoTexturePatch = patch(
    name = "Glass over videos",
    description = "Plays videos on a TextureView instead of a SurfaceView, so the liquid glass bars " +
        "refract videos too instead of looking solid over them. HDR videos play at normal brightness.",
    default = true
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    execute {
        // A newer Instagram may have changed this method: then videos stay as they are (the glass
        // looks solid over them) instead of the whole patching failing.
        // The newer shape first: it only exists from 459 on, where the older shape no longer
        // names the choice.
        val method = VideoSurfaceChoiceWithDemandFingerprint.methodOrNull
            ?: VideoSurfaceChoiceFingerprint.methodOrNull
        if (method == null) {
            Logger.getLogger("GlassOverVideos").warning(
                "Glass over videos: Instagram's video surface choice was not found in this version, skipped"
            )
            return@execute
        }
        // always answer "no SurfaceView"
        method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )
    }
}

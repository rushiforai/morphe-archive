package me.toidicakhia.patches.locket.camera

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val VIDEO_UPLOAD =
    "Lme/toidicakhia/extension/locket/camera/LocketVideoUpload;"

/**
 * Lets Locket's gallery button pick videos as well as photos and sends them
 * through the recorded-video pipeline.
 *
 * <p>The stock camera picker requests images only
 * (`PickVisualMediaRequest(ImageOnly)` built by `fy9.c()` at the camera
 * import launch site in `h7`); widening that one request to
 * images+videos is enough to offer videos. A picked video is intercepted
 * in the result dispatcher (`gl.d`, mode 6) before the stock handler
 * would launch the image cropper: the extension copies it into a fresh
 * draft directory, writes the poster frame, finalizes the draft through
 * the stock draft store and installs it as the capture state's draft, so
 * review, captions and sending treat it like a recorded video. Photos
 * keep the stock cropper flow untouched.
 */
@Suppress("unused")
val locketVideoUploadPatch = bytecodePatch(
    name = "Upload videos from camera roll",
    description = "Lets Locket's gallery button pick videos and sends them through the " +
        "recorded-video crop, preview and upload pipeline.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAMERA)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
        }

        // Widen only the camera import request to images+videos: the
        // returned request's media type is swapped from ImageOnly (vn) to
        // ImageAndVideo (un) right before the launch call. (In 2.4.1 the
        // contract's mime-type mapper returns "image/*" for vn and null
        // for un, so vn is ImageOnly and un is ImageAndVideo; setting vn
        // here would be a no-op identical to the stock request.)
        val launchMethod = LocketLibraryImportLaunchFingerprint.matchSingle().method
        val launchImplementation = launchMethod.implementation
            ?: throw PatchException("Library import launch has no mutable implementation.")
        val launchBody = launchImplementation.instructions.toList()
        val launchSites = launchBody.indices.filter { index ->
            (launchBody[index] as? ReferenceInstruction)
                ?.reference
                ?.toString()
                ?.contains("Lcy9;->c()") == true
        }
        if (launchSites.size != 1) {
            throw PatchException(
                "Expected 1 library import launch in h7.invokeSuspend, " +
                    "found ${launchSites.size}."
            )
        }
        val callIndex = launchSites.single()
        if (launchBody[callIndex + 1].opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Unexpected library import launch shape in h7.invokeSuspend.")
        }
        val requestRegister =
            (launchBody[callIndex + 1] as OneRegisterInstruction).registerA
        launchMethod.addInstructions(
            callIndex + 2,
            """
                sget-object v2, Lyo;->a:Lyo;
                iput-object v2, v$requestRegister, Lmdb;->a:Lap;
            """.trimIndent()
        )

        // Intercept picker results at the dispatcher entry: video picks are
        // handled by the extension, everything else falls through to stock.
        LocketLibraryPickResultFingerprint.matchSingle().method.apply {
            addInstructions(
                0,
                """
                    invoke-static {p0, p1}, $VIDEO_UPLOAD->onPickResult(Ljava/lang/Object;Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :stock
                    return-void
                    :stock
                    nop
                """.trimIndent()
            )
        }
    }
}

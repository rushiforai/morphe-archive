package app.tvpatches.patches.youtubetv.misc.scripts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.resourceXml
import app.tvpatches.patches.youtubetv.misc.gms.youtubeTvExtensionPatch
import app.tvpatches.patches.youtubetv.shared.Constants.COBALT_ACTIVITY
import app.tvpatches.patches.youtubetv.shared.Constants.COMPATIBILITY_YOUTUBE_TV
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val BACKGROUND_PLAY = "Lapp/tvpatches/extension/youtubetv/BackgroundPlay;"
private const val BACKGROUND_PLAY_SERVICE = "app.tvpatches.extension.youtubetv.BackgroundPlayService"

private object UpdateShellActivityVisibleFingerprint : Fingerprint(
    definingClass = COBALT_ACTIVITY,
    name = "updateShellActivityVisible",
    returnType = "V",
    parameters = listOf("Z"),
)

private object ShouldFreezeOnBackgroundFingerprint : Fingerprint(
    definingClass = COBALT_ACTIVITY,
    name = "shouldFreezeOnBackground\$ar\$ds",
    returnType = "Z",
    parameters = emptyList(),
)

private object CobaltActivityOnPauseFingerprint : Fingerprint(
    definingClass = COBALT_ACTIVITY,
    name = "onPause",
    returnType = "V",
    parameters = emptyList(),
)

private object CobaltActivityOnResumeFingerprint : Fingerprint(
    definingClass = COBALT_ACTIVITY,
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
)

private object CobaltActivityOnCreateFingerprint : Fingerprint(
    definingClass = COBALT_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    strings = listOf("--enable-h5vcc-settings="),
)

private object VideoSurfaceDestroyedFingerprint : Fingerprint(
    definingClass = "Ldev/cobalt/media/VideoSurfaceView\$SurfaceHolderCallback;",
    name = "surfaceDestroyed",
    returnType = "V",
    parameters = listOf("Landroid/view/SurfaceHolder;"),
)

/** Declares the mediaPlayback foreground service that keeps the process alive in the background. */
private val backgroundPlayManifestPatch = resourcePatch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            listOf(
                "android.permission.FOREGROUND_SERVICE",
                "android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK",
            ).forEach { permission ->
                val exists = manifest.root.children("uses-permission").any { it.attribute("android:name") == permission }
                if (!exists) {
                    manifest.root.appendChild("uses-permission") { setAttribute("android:name", permission) }
                }
            }
            val application = manifest.elements("application").first()
            application.appendChild("service") {
                setAttribute("android:name", BACKGROUND_PLAY_SERVICE)
                setAttribute("android:exported", "false")
                setAttribute("android:foregroundServiceType", "mediaPlayback")
            }
        }
    }
}

/**
 * Keeps a video's audio playing after leaving the app (Home button, another app), while the
 * "Play in the background" switch in BirdyTV > Player is on.
 *
 * When the activity stops, Cobalt marks the page hidden (updateShellActivityVisible(false)) and can
 * freeze the WebContents (shouldFreezeOnBackground); both stop the web player. BackgroundPlay
 * skips them while a video plays, and starts a foreground service from onPause so Android does
 * not freeze the process once it is in the background. While in the background, the video decodes
 * to an off-screen surface, and Chromium runs without low-end device mode (see BackgroundPlay).
 */
internal val backgroundPlaySupportPatch = bytecodePatch {
    dependsOn(youtubeTvExtensionPatch, backgroundPlayManifestPatch)

    execute {
        UpdateShellActivityVisibleFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $BACKGROUND_PLAY->visibility(Z)Z
                move-result p1
            """,
        )

        ShouldFreezeOnBackgroundFingerprint.method.apply {
            check(implementation!!.registerCount > 0) { "No scratch register in $name" }
            addInstructions(
                0,
                """
                    invoke-static { }, $BACKGROUND_PLAY->allowFreeze()Z
                    move-result v0
                    if-nez v0, :freeze_original
                    return v0
                    :freeze_original
                    nop
                """,
            )
        }

        // When the video surface goes away, Cobalt hands the player a null surface and the rebuilt
        // player can no longer decode video, so the audio stops once its buffer runs out. While
        // playing in the background, hand it an off-screen surface instead.
        VideoSurfaceDestroyedFingerprint.method.apply {
            val index = instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.IPUT_OBJECT &&
                    ((instruction as ReferenceInstruction).reference as FieldReference).name == "mVideoSurface"
            }
            check(index >= 0) { "surfaceDestroyed does not clear mVideoSurface" }
            val register = getInstruction<TwoRegisterInstruction>(index).registerA
            addInstructions(
                index,
                """
                    invoke-static { v$register }, $BACKGROUND_PLAY->videoSurfaceFallback(Landroid/view/Surface;)Landroid/view/Surface;
                    move-result-object v$register
                """,
            )
        }

        // Chromium command line: with background play on, leave out low-end device mode, which
        // drops all graphics contexts 5 s after the screen goes away and stalls the page.
        CobaltActivityOnCreateFingerprint.method.apply {
            val stringIndex = instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.CONST_STRING &&
                    ((instruction as ReferenceInstruction).reference as StringReference).string == "--enable-h5vcc-settings="
            }
            val toArrayIndex = instructions.withIndex().indexOfFirst { (i, instruction) ->
                i > stringIndex && instruction.opcode == Opcode.INVOKE_INTERFACE &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).let {
                        it.definingClass == "Ljava/util/List;" && it.name == "toArray"
                    }
            }
            check(stringIndex >= 0 && toArrayIndex >= 0) { "Command line arguments not found in onCreate" }
            val listRegister = getInstruction<FiveRegisterInstruction>(toArrayIndex).registerC
            addInstructions(
                toArrayIndex,
                "invoke-static { v$listRegister }, $BACKGROUND_PLAY->addCommandLineSwitches(Ljava/util/List;)V",
            )
        }

        CobaltActivityOnPauseFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $BACKGROUND_PLAY->onPause(Landroid/app/Activity;)V",
        )
        CobaltActivityOnResumeFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $BACKGROUND_PLAY->onResume(Landroid/app/Activity;)V",
        )
    }
}

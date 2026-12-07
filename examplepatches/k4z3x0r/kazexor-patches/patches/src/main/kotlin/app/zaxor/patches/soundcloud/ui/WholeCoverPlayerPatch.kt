// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/WholeCoverPlayerPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Full uncropped rounded-square cover art on blurred backdrop
// Portions derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.GuardExit
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.WHOLE_COVER_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethod
import app.zaxor.patches.soundcloud.shared.indexOfLastOrThrow
import app.zaxor.patches.soundcloud.shared.insertGuard
import app.zaxor.patches.soundcloud.shared.localRegisterCount
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.methodRefOrNull

@Suppress("unused")
val wholeCoverPlayerPatch = patch(
    name = "Whole square cover in player",
    description = "Displays the complete rounded-square album cover centered on a soft blurred backdrop instead of a zoomed, side-cropped strip.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.WHOLE_COVER_PLAYER)

        val controllerType = "${SC_ROOT}playback/ui/PlayerArtworkController;"
        val artworkViewType = "${SC_ROOT}artwork/PlayerTrackArtworkView;"
        val widthListenerType = "${SC_ROOT}artwork/PlayerTrackArtworkView\$OnWidthChangedListener;"

        val controllerCls = mutableClassDefBy(controllerType)
        val widthChanged = controllerCls.methods.singleOrNull { m ->
            m.name == "a" && m.returnType == "V" && m.parameterTypes.isEmpty() &&
                m.implementation?.instructions?.any { insn ->
                    val ref = insn.methodRefOrNull()
                    ref?.definingClass == "${SC_ROOT}player/progress/ProgressHelper;" && ref.name == "<init>"
                } == true
        } ?: throw PatchException("SoundCloud PlayerArtworkController.a() not found")

        widthChanged.insertGuard(
            call = "invoke-static { v0 }, $WHOLE_COVER_CLASS->skipSlide(Landroid/view/View;)Z",
            exit = GuardExit.ReturnVoid,
            prelude = "iget-object v0, p0, $controllerType->a:$artworkViewType",
        )

        exactMethod(artworkViewType, name = "onSizeChanged").apply {
            val locals = localRegisterCount()
            val retIdx = indexOfLastOrThrow(what = "onSizeChanged return-void") {
                it.opcode == com.android.tools.smali.dexlib2.Opcode.RETURN_VOID
            }
            if (locals >= 1) {
                addInstructions(
                    retIdx,
                    """
                        iget-object v0, p0, $artworkViewType->b:$widthListenerType
                        invoke-static { p0, v0 }, $WHOLE_COVER_CLASS->onArtworkSized(Landroid/view/View;Ljava/lang/Object;)V
                    """.trimIndent(),
                )
            } else {
                // Zero local registers: invoke only right before return-void where primitive p1 is dead and never live across any handler.
                addInstructions(
                    retIdx,
                    """
                        iget-object p1, p0, $artworkViewType->b:$widthListenerType
                        invoke-static { p0, p1 }, $WHOLE_COVER_CLASS->onArtworkSized(Landroid/view/View;Ljava/lang/Object;)V
                    """.trimIndent(),
                )
            }
        }
    }
}

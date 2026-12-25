package app.template.patches.samsungmusic

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.SAMSUNG_MUSIC

private const val FULL_PLAYER_LAYOUT_EXTENSION =
    "Lapp/template/extension/FullPlayerLayoutRefinementExtension;"

/**
 * Adds one reversible, measured glass capsule behind Samsung Music's native playback controls.
 *
 * The extension leaves every native control in its original parent with its original
 * dimensions and LayoutParams. It only replaces the backing surface within the measured
 * transport-row bounds.
 * The independent lyrics overlay and all lyrics / playback / seek callbacks are untouched.
 */
private val fullPlayerLayoutRefinementPatch = patch(default = false) {
    compatibleWith(SAMSUNG_MUSIC)
    extendWith("extensions/extension.mpe")

    execute {
        FullPlayerCreateUiFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $FULL_PLAYER_LAYOUT_EXTENSION->attachAfter(Ljava/lang/Object;Landroid/view/ViewGroup;)V"
        )

        FullPlayerMetadataChangedFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $FULL_PLAYER_LAYOUT_EXTENSION->onTrackChanged(Ljava/lang/Object;)V"
        )

        FullPlayerDetachFingerprint.method.addInstructions(
            0,
            "invoke-static { p0, p1 }, $FULL_PLAYER_LAYOUT_EXTENSION->detach(Ljava/lang/Object;Landroid/view/ViewGroup;)V"
        )

        FullPlayerReleaseFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $FULL_PLAYER_LAYOUT_EXTENSION->release(Ljava/lang/Object;)V"
        )
    }
}

internal fun fullPlayerLayoutDependency() = fullPlayerLayoutRefinementPatch

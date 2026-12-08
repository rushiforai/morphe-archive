package app.zaxor.patches.maps.home

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.maps.ui.SHAPES
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.markPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS

internal val hideNavigationTabsPatch = bytecodePatch(
    description = "Hides the Explore / Contribute / You strip at the bottom of the home screen. Can be " +
        "switched back on on the Customization screen.",
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch)

    execute {
        markPatched("hideTabsPatched")

        // Right after the strip's view holder is stored, hide its root view while
        // the switch is on. The map's bottom inset follows the strip's own laid-out
        // height, so nothing is left reserved for it. v2 is free here: both paths
        // on from this point write it before reading it.
        //
        // The skip target is bound to the real instruction that follows, via
        // addInstructionsWithLabels. An earlier version wrote it as a label inside
        // the snippet passed to plain addInstructions, which never rebinds such a
        // label: the branch kept its snippet-relative address (0xb), landed in the
        // middle of an instruction, and the verifier rejected the home screen's
        // whole class, so Maps crashed on launch.
        val is2647 = packageMetadata.versionName == "26.47.00.1022347503"
        val is2649 = packageMetadata.versionName == "26.49.00.1032234246"
        val bind = when {
            is2647 -> BottomTabStripBindFingerprint2647
            is2649 -> BottomTabStripBindFingerprint2649
            else -> BottomTabStripBindFingerprint
        }
        val holderType = when {
            is2647 -> "Lbzsx;"
            is2649 -> "Lbvtc;"
            else -> "Lbvgo;"
        }
        val method = bind.method
        val insertAt = bind.instructionMatches.last().index + 1
        method.addInstructionsWithLabels(
            insertAt,
            """
                sget-boolean v2, $SHAPES->HIDE_TABS:Z
                if-eqz v2, :tabs_done
                invoke-virtual {v1}, $holderType->a()Landroid/view/View;
                move-result-object v2
                if-eqz v2, :tabs_done
                const/16 v1, 0x8
                invoke-virtual {v2, v1}, Landroid/view/View;->setVisibility(I)V
            """,
            ExternalLabel("tabs_done", method.implementation!!.instructions[insertAt]),
        )
    }
}

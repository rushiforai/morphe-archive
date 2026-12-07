package app.fyfix.patches.hidive.player

import app.fyfix.patches.hidive.shared.Constants.COMPATIBILITY_HIDIVE
import app.fyfix.patches.hidive.shared.Fingerprints.SetActiveMarkerFingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SKIP_MARKER_VIEW =
    "Lcom/diceplatform/doris/ui/view/components/shared/skipmarker/base/BaseSkipMarkerView;"
private const val SKIP_MARKER_OUTPUT =
    "Lcom/diceplatform/doris/ui/view/components/shared/skipmarker/base/ISkipMarkerComponent${'$'}Output;"
private const val SKIP_MARKER = "Lcom/diceplatform/doris/ui/entity/marker/SkipMarker;"
private const val SKIP_MARKER_TYPE = "Lcom/diceplatform/doris/ui/entity/marker/SkipMarker${'$'}Type;"

/**
 * Taps the skip button for the player, as soon as it would appear.
 *
 * setActiveMarker only reaches its show branch when a marker becomes
 * active, so the code added there runs once per marker. Tapping sends the
 * same events as a real tap, which seeks to the end of the marker, and the
 * button is hidden right away so it does not flash on screen.
 */
@Suppress("unused")
val autoSkipPatch = patch(
    name = "Auto-skip intro & credits",
    description = "Skips intros, credits and recaps as soon as their skip button would appear, " +
        "instead of waiting for a tap. Which kinds of markers are skipped can be chosen in the " +
        "patch options. Episodes without markers are not affected, and the 'Watch from start' " +
        "prompt is left alone.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HIDIVE)

    val skipIntro by booleanOption(
        key = "Skip intro",
        default = true,
        description = "Skip markers of the intro type.",
    )
    val skipCredits by booleanOption(
        key = "Skip credits",
        default = true,
        description = "Skip markers of the credits type.",
    )
    val skipRecap by booleanOption(
        key = "Skip recaps",
        default = true,
        description = "Skip markers of the recap type.",
    )
    val skipCustom by booleanOption(
        key = "Skip custom markers",
        default = false,
        description = "Skip markers of the custom type, whatever the publisher uses them for.",
    )

    execute {
        val method = SetActiveMarkerFingerprint.method
        val instructions = method.implementation!!.instructions

        // The method reports that a marker became active with its last
        // onSkipMarkerActive call. The earlier call reports a marker that ended.
        val markerActiveIndex = instructions.indexOfLast { instruction ->
            instruction is ReferenceInstruction &&
                (instruction.reference as? MethodReference)?.let {
                    it.definingClass == SKIP_MARKER_OUTPUT && it.name == "onSkipMarkerActive"
                } == true
        }

        if (markerActiveIndex < 0) {
            throw PatchException("Could not find where the skip marker becomes active.")
        }

        val skippedTypes = buildList {
            if (skipIntro == true) add("INTRO")
            if (skipCredits == true) add("CREDITS")
            if (skipRecap == true) add("RECAP")
            if (skipCustom == true) add("CUSTOM")
        }

        val typeChecks = skippedTypes.joinToString("\n") { type ->
            """
                sget-object t2, $SKIP_MARKER_TYPE->$type:$SKIP_MARKER_TYPE
                if-eq t1, t2, :auto_skip
            """.trimIndent()
        }

        method.addInstructions(
            markerActiveIndex + 1,
            """
                iget-object t0, p0, $SKIP_MARKER_VIEW->activeMarker:Ljava/lang/Object;
                instance-of t1, t0, $SKIP_MARKER
                if-eqz t1, :auto_skip_done
                invoke-virtual { t0 }, $SKIP_MARKER->getType()$SKIP_MARKER_TYPE
                move-result-object t1
                $typeChecks
                goto :auto_skip_done
                :auto_skip
                iget-object t1, p0, $SKIP_MARKER_VIEW->output:$SKIP_MARKER_OUTPUT
                if-eqz t1, :auto_skip_done
                invoke-interface { t1, t0 }, $SKIP_MARKER_OUTPUT->onSkipMarkerTap($SKIP_MARKER)V
                iget-object t1, p0, $SKIP_MARKER_VIEW->skipButton:Landroid/widget/TextView;
                if-eqz t1, :auto_skip_done
                const/16 t0, 0x8
                invoke-virtual { t1, t0 }, Landroid/view/View;->setVisibility(I)V
                :auto_skip_done
            """.trimIndent(),
        )
    }
}

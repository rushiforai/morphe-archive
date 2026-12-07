package app.dutchpharaoh.patches.gearslip.waze

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_GEARSLIP
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val WAZE_PACKAGE = "com.waze"

/**
 * Makes pinch to zoom work in Waze.
 *
 * Waze turns `onScale` into an emulated two-finger touch on its map, and every `onScroll`
 * ends that touch. Gearslip sends `onScroll` and `onScale` for every step of a pinch, because
 * the centroid always moves a little, so Waze restarts the pinch on every step and never zooms.
 * Android Auto sends only `onScale` while pinching.
 *
 * For Waze only, this patch skips `onScroll` in a step whose zoom is not 1, as Android Auto does.
 * Other apps keep receiving both.
 */
@Suppress("unused")
val wazePinchZoomPatch = patch(
    name = "Waze pinch to zoom",
    description = "Lets you zoom the Waze map by pinching, as in Android Auto. " +
        "Gearslip sends only the zoom, not the scroll, to Waze while you pinch.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEARSLIP)

    execute {
        val (scrollMatch, scaleMatch) = SurfaceTransformFingerprint.instructionMatches

        SurfaceTransformFingerprint.method.apply {
            val scrollIndex = scrollMatch.index
            val scroll = getInstruction<FiveRegisterInstruction>(scrollIndex)
            val scale = scaleMatch.getInstruction<FiveRegisterInstruction>()

            // invoke-virtual {connection, dx, dy} and invoke-virtual {connection, x, y, zoom}.
            val connectionRegister = scroll.registerC
            val zoomRegister = scale.registerF
            if (scale.registerC != connectionRegister) {
                throw PatchException("Scroll and scale use different connection registers")
            }

            val registers = getFreeRegisterProvider(
                scrollIndex,
                2,
                connectionRegister,
                zoomRegister,
                scroll.registerD,
                scroll.registerE,
            )
            val flag = registers.getFreeRegister4Bit()
            val text = registers.getFreeRegister4Bit()

            addInstructionsWithLabels(
                scrollIndex,
                """
                    const/high16 v$flag, 0x3f800000
                    cmpl-float v$flag, v$zoomRegister, v$flag
                    if-eqz v$flag, :scroll
                    iget-object v$flag, v$connectionRegister, $CAR_APP_CONNECTION->component:Landroid/content/ComponentName;
                    if-eqz v$flag, :scroll
                    invoke-virtual { v$flag }, Landroid/content/ComponentName;->getPackageName()Ljava/lang/String;
                    move-result-object v$flag
                    const-string v$text, "$WAZE_PACKAGE"
                    invoke-virtual { v$flag, v$text }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result v$flag
                    if-nez v$flag, :skip
                """,
                ExternalLabel("scroll", getInstruction(scrollIndex)),
                ExternalLabel("skip", getInstruction(scrollIndex + 1)),
            )
        }
    }
}

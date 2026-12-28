package app.schweizerle.patches.beeper.corners

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.schweizerle.patches.beeper.settings.EXTENSION_PACKAGE
import app.schweizerle.patches.beeper.settings.settingsPatch
import app.schweizerle.patches.shared.Constants.COMPATIBILITY_BEEPER
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val CORNERS_CLASS = "${EXTENSION_PACKAGE}Corners;"

@Suppress("unused")
val scaleCornerRadiusPatch = patch(
    name = "Scale corner radius",
    description = "Makes the corners of bubbles, cards, fields and buttons rounder or sharper. " +
        "The amount is set in the patch settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    dependsOn(settingsPatch)

    extendWith("extensions/extension.mpe")

    execute {
        // Every corner declared in dp goes through this method, so scaling its result scales them all.
        // Corners declared in percent, such as circles, use another class and stay as they are.
        val method = DpCornerSizeToPxFingerprint.method
        method.instructions
            .withIndex()
            .filter { it.value.opcode == Opcode.RETURN }
            .map { it.index to (it.value as OneRegisterInstruction).registerA }
            .reversed()
            .forEach { (index, register) ->
                method.addInstructions(
                    index,
                    """
                        invoke-static { v$register }, $CORNERS_CLASS->scale(F)F
                        move-result v$register
                    """,
                )
            }
    }
}

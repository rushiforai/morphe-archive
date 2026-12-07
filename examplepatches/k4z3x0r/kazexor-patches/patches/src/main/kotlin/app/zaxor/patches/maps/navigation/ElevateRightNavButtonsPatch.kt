package app.zaxor.patches.maps.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intOption
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.setZaxorIntMethod
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val RIGHT_NAV_BUTTONS = "Lapp/zaxor/extension/maps/MapsRightNavButtons;"

/**
 * Matches the navigation right-side FAB bottom margin calculation (`Laogx;->a(Lbhui;)Ljava/lang/Object;` on 26.47):
 * reads DisplayMetrics.density, divides inset px by density (DIV_FLOAT_2ADDR), and rounds with Math.round(F)I.
 * Uniquely excludes unrelated 2-parameter MUL_FLOAT_2ADDR layout methods.
 */
private object NavFabBottomMarginFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        fieldAccess(
            definingClass = "Landroid/util/DisplayMetrics;",
            name = "density",
            type = "F",
        ),
        opcode(Opcode.DIV_FLOAT_2ADDR),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            definingClass = "Ljava/lang/Math;",
            name = "round",
            returnType = "I",
            parameters = listOf("F"),
        ),
    ),
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

/**
 * Elevates right-side navigation buttons (Search, Sound, Report, Media) above the media bar in
 * portrait mode, with both runtime ON/OFF and live dp height configuration in Customization Hub.
 * Based on bartlomiejfornalczyk/morphe-patches (GPL-3.0), ported & upgraded for 26.47.
 */
@Suppress("unused")
val elevateRightNavButtonsPatch = bytecodePatch(
    name = "Elevate right navigation buttons",
    description = "Elevates the right-side navigation buttons (Search, Sound, Report, Media) above the media player " +
        "and bottom sheet during portrait turn-by-turn navigation. Toggleable and adjustable (dp) live in Customization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch)

    val elevationDp by intOption(
        key = "elevationDp",
        default = 165,
        title = "Default elevation (dp)",
        description = "Default portrait bottom margin in dp (0–400; also adjustable live inside Customization).",
        required = true,
    ) { it != null && it in 0..400 }

    execute {
        val method = NavFabBottomMarginFingerprint.method
        val instructions = method.implementation!!.instructions
        val densityIndex = NavFabBottomMarginFingerprint.instructionMatches[0].index
        val roundIndex = NavFabBottomMarginFingerprint.instructionMatches[2].index

        // Locate the Phenotype flag branch (IF_EQZ) right before the landscape check + DisplayMetrics.density.
        // On 26.47: idx 28 MOVE_RESULT vX, idx 29 IF_EQZ vX (experiment flag), idx 33 IF_NEZ (landscape).
        val flagBranchIndex = (densityIndex - 1 downTo maxOf(0, densityIndex - 20))
            .firstOrNull { i ->
                instructions[i].opcode == Opcode.IF_EQZ &&
                    i > 0 && instructions[i - 1].opcode == Opcode.MOVE_RESULT
            } ?: throw PatchException("Could not find experiment flag IF_EQZ before DisplayMetrics.density in ${method.definingClass}")
        val flagReg = (instructions[flagBranchIndex] as OneRegisterInstruction).registerA

        val moveResultIndex = roundIndex + 1
        val moveResult = instructions.getOrNull(moveResultIndex)
        if (moveResult?.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("Expected move-result after Math.round(F) at $moveResultIndex, found ${moveResult?.opcode}")
        }
        val dpReg = (moveResult as OneRegisterInstruction).registerA

        // Apply later insertion first so earlier index stays unchanged.
        val dpInvoke = if (dpReg <= 15) {
            "invoke-static { v$dpReg }, $RIGHT_NAV_BUTTONS->applyElevationDp(I)I"
        } else {
            "invoke-static/range { v$dpReg .. v$dpReg }, $RIGHT_NAV_BUTTONS->applyElevationDp(I)I"
        }
        method.addInstructions(
            roundIndex + 2,
            """
                $dpInvoke
                move-result v$dpReg
            """,
        )

        val flagInvoke = if (flagReg <= 15) {
            "invoke-static { v$flagReg }, $RIGHT_NAV_BUTTONS->shouldElevate(Z)Z"
        } else {
            "invoke-static/range { v$flagReg .. v$flagReg }, $RIGHT_NAV_BUTTONS->shouldElevate(Z)Z"
        }
        method.addInstructions(
            flagBranchIndex,
            """
                $flagInvoke
                move-result v$flagReg
            """,
        )

        setZaxorIntMethod("defaultElevateNavDp", elevationDp ?: 165)
        markZaxorPatched("elevateNavButtonsPatched")
    }
}

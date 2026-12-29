package app.template.patches.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val EXTENSION_CLASS = "Lapp/template/extension/waze/MapControls;"

private const val PRE_DRIVE_CLASS = "Lcom/waze/main_screen/t/al;"
private const val MID_DRIVE_CLASS = "Lcom/waze/main_screen/p/ba;"

/** The composable that draws the compass. */
private const val DRAW_COMPASS_CLASS = "Lcom/waze/main_screen/b/d/f;"
private const val DRAW_COMPASS = "$DRAW_COMPASS_CLASS->b(Lcom/waze/main_screen/c/a/f;" +
    "Landroidx/compose/ui/Modifier;ZILandroidx/compose/runtime/Composer;I)V"

/**
 * Draws the compass.
 */
private object CompassFingerprint : Fingerprint(
    definingClass = DRAW_COMPASS_CLASS,
    returnType = "V",
    strings = listOf("com.waze.main_screen.compass.presentation.Compass (Compass.kt:48)"),
)

/**
 * Draws the column of buttons that holds the compass in portrait, when no route is active.
 */
private object PreDrivePortraitFingerprint : Fingerprint(
    definingClass = PRE_DRIVE_CLASS,
    returnType = "V",
    strings = listOf("com.waze.main_screen.pre_drive.PortraitPreDrive (PreDriveScreen.kt:621)"),
)

/**
 * Draws what is over the map when no route is active, including the compass in landscape.
 */
private object PreDriveOverMapFingerprint : Fingerprint(
    definingClass = PRE_DRIVE_CLASS,
    returnType = "V",
    strings = listOf(
        "com.waze.main_screen.pre_drive.PreDriveOverMapComponents (PreDriveScreen.kt:1028)"
    ),
)

/**
 * Draws what is over the map during a drive, including the compass in landscape.
 */
private object MidDriveOverMapFingerprint : Fingerprint(
    definingClass = MID_DRIVE_CLASS,
    returnType = "V",
    strings = listOf(
        "com.waze.main_screen.mid_drive.MidDriveOverMapComponents (MidDriveScreen.kt:1002)"
    ),
)

/**
 * Draws the screen with the compass in portrait, during a drive.
 */
private object MidDrivePortraitFingerprint : Fingerprint(
    definingClass = MID_DRIVE_CLASS,
    strings = listOf(
        "com.waze.main_screen.mid_drive.PortraitMidDrive.<anonymous> (MidDriveScreen.kt:255)"
    ),
)

/**
 * Whether the controls include the vehicle dropdown. Changed by the patch for it.
 */
internal object HasVehicleDropdownFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "hasVehicleDropdown",
    returnType = "Z",
)

/**
 * Whether the controls include the 2D/3D switch. Changed by the patch for it.
 */
internal object HasMapViewFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "hasMapView",
    returnType = "Z",
)

/** Makes one of the methods above return true. */
internal const val RETURN_TRUE = """
    const/4 v0, 0x1
    return v0
"""

/**
 * Draws the controls of the other patches under the compass, in a fixed order. Not a patch to choose:
 * the patches that add a control depend on it.
 */
internal val mapControlsPatch = patch {
    extendWith("extensions/extension.mpe")

    execute {
        // Waze skips the compass if it is turned off. The controls must stay, so instead Waze always
        // goes on to the compass, and the compass itself draws nothing if it is off.
        CompassFingerprint.method.addInstructions(
            0,
            """
                if-nez p0, :original
                return-void
                :original
                nop
            """
        )

        mapOf(
            PreDrivePortraitFingerprint to "drawInColumn",
            MidDrivePortraitFingerprint to "drawBelow",
            PreDriveOverMapFingerprint to "drawBelowInLandscape",
            MidDriveOverMapFingerprint to "drawBelowInLandscape",
        ).forEach { (fingerprint, draw) ->
            fingerprint.method.apply {
                val instructions = implementation!!.instructions.toList()
                val compassIndex = instructions.indexOfFirst {
                    (it as? ReferenceInstruction)?.reference?.toString() == DRAW_COMPASS
                }
                if (compassIndex < 0) throw PatchException("Could not find where Waze draws the compass")
                val call = instructions[compassIndex] as RegisterRangeInstruction
                val first = call.startRegister
                val last = first + call.registerCount - 1

                val checkIndex = instructions.take(compassIndex).indexOfLast {
                    it.opcode == Opcode.IF_NEZ && (it as OneRegisterInstruction).registerA == first
                }
                if (checkIndex < 0) throw PatchException("Could not find where Waze skips the compass")

                addInstructions(
                    compassIndex + 1,
                    """
                        invoke-static/range { v$first .. v$last }, $EXTENSION_CLASS->$draw(Ljava/lang/Object;Ljava/lang/Object;ZILjava/lang/Object;I)V
                    """
                )
                val target = (instructions[checkIndex] as BuilderOffsetInstruction).target
                replaceInstruction(checkIndex, BuilderInstruction20t(Opcode.GOTO_16, target))
            }
        }
    }
}

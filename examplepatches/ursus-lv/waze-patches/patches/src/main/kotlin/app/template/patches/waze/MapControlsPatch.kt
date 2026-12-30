package app.template.patches.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val EXTENSION_CLASS = "Lapp/template/extension/waze/MapControls;"

/**
 * The text that Compose has for a function in Waze's source. It ends with a file and a line, which
 * differ between versions.
 */
internal fun composable(name: String) = listOf(string("$name (", StringComparisonType.STARTS_WITH))

/**
 * Draws the compass. The patch passes all of its parameters on, so these must stay the same.
 */
internal object CompassFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", MODIFIER, "Z", "I", COMPOSER, "I"),
    strings = composable("com.waze.main_screen.compass.presentation.Compass"),
)

/** A function that draws the compass. */
internal open class CompassParentFingerprint(name: String) : Fingerprint(
    filters = listOf(methodCall(reference = { CompassFingerprint.originalMethod })),
    strings = composable(name),
)

/**
 * Draws the column of buttons that holds the compass in portrait, when no route is active.
 */
internal object PreDrivePortraitFingerprint :
    CompassParentFingerprint("com.waze.main_screen.pre_drive.PortraitPreDrive")

/**
 * Draws what is over the map when no route is active, including the compass in landscape.
 */
internal object PreDriveOverMapFingerprint :
    CompassParentFingerprint("com.waze.main_screen.pre_drive.PreDriveOverMapComponents")

/**
 * Draws what is over the map during a drive, including the compass in landscape.
 */
internal object MidDriveOverMapFingerprint :
    CompassParentFingerprint("com.waze.main_screen.mid_drive.MidDriveOverMapComponents")

/**
 * Draws the screen with the compass in portrait, during a drive.
 */
internal object MidDrivePortraitFingerprint :
    CompassParentFingerprint("com.waze.main_screen.mid_drive.PortraitMidDrive.<anonymous>")

/** Returns the colors of Waze's current theme. */
private object ThemeColorsFingerprint : Fingerprint(
    isStatic = true,
    returnType = "L",
    parameters = listOf(COMPOSER),
    strings = composable("com.waze.ui.mobile.infra.theme.WazeTheme.<get-colors>"),
)

/** Opens a page of the quick settings. */
private object OpenQuickSettingsFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    parameters = listOf(STRING, STRING),
    strings = listOf("pageName"),
)

/** Waze's texts, in the language that is chosen in Waze. */
private fun texts() = SettingsBuilderFingerprint.originalMethod.typeOfParameter("stringProvider")

/** Returns the texts from Waze's dependency injection. */
private object TextsInstanceFingerprint : Fingerprint(
    isStatic = true,
    returnType = { texts() },
    parameters = listOf(),
)

/** The names that the extension needs for the controls. */
internal fun mapControlNames(): Map<String, String> {
    val configManager = classDefBy("Lcom/waze/ConfigManager;")
    val colors = dataClass("WazeColors", "isDarkMode")
    val texts = classDefBy(texts())
    val textsInstance = TextsInstanceFingerprint.originalMethod
    return mapOf(
        "CoroutineContext" to CollectAsStateFingerprint.originalMethod.typeList[1].className,
        "ConfigManager.instance" to ConfigManagerInstanceFingerprint.originalMethod.name,
        "ConfigManager.getText" to configManager.method(STRING, textConfig()).name,
        "ConfigManager.setText" to configManager.method("V", textConfig(), STRING).name,
        "Theme" to ThemeColorsFingerprint.originalClassDef.type.className,
        "Theme.colors" to ThemeColorsFingerprint.originalMethod.name,
        "Texts" to texts.type.className,
        "Texts.get" to texts.method(STRING, "I", "[$OBJECT").name,
        "TextsInstance" to textsInstance.definingClass.className,
        "TextsInstance.get" to textsInstance.name,
        "QuickSettings" to OpenQuickSettingsFingerprint.originalClassDef.type.className,
        "QuickSettings.open" to OpenQuickSettingsFingerprint.originalMethod.name,
    ) + colors.names("backgroundHighContrast", "contentDefault")
}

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
    dependsOn(commonNamesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        addNames(mapControlNames())

        val drawCompass = CompassFingerprint.method.smali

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
                    (it as? ReferenceInstruction)?.reference?.toString() == drawCompass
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

package app.template.patches.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val EXTENSION_CLASS = "Lapp/template/extension/waze/PatchSettings;"

private val COMPATIBILITY_WAZE = Compatibility(
    name = "Waze",
    packageName = "com.waze",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x34CCFF,
    // The class names used here are minified, so other versions need to be checked first.
    targets = listOf(AppTarget(version = "5.29.5.0"))
)

/**
 * Creates the main page of Waze's settings, with everything on it.
 */
internal object MainSettingsPageFingerprint : Fingerprint(
    definingClass = "Lcom/waze/settings/gf;",
    returnType = "Lcom/waze/settings/tree/f;",
    strings = listOf("settings_main", "SETTINGS_MAIN_SETTINGS"),
)

/**
 * Draws the rows of Waze's main menu, such as Inbox and Settings.
 */
internal object MainMenuRowsFingerprint : Fingerprint(
    definingClass = "Lcom/waze/ui/n/ac;",
    returnType = "V",
    strings = listOf("com.waze.ui.main_menu.MainMenuActions (MainMenu.kt:237)"),
)

/** The icon of the "Settings" row. */
private const val SETTINGS_ICON =
    "Lcom/waze/design_components/b/d;->k:Lcom/waze/design_components/b/d;"

private const val MENU_ICON = "Lcom/waze/ab/a/a/a;"

/** The composable of a menu row: text, modifier, two booleans, color, icon, description, tap action. */
private const val MENU_ROW = "Lcom/waze/ab/a/a/g;->a(Ljava/lang/String;" +
    "Landroidx/compose/ui/Modifier;ZZJ${MENU_ICON}Lcom/waze/ab/a/a/j;Lg/h/a/a;" +
    "Landroidx/compose/runtime/Composer;II)V"

@Suppress("unused")
val patchSettingsPatch = patch(
    name = "Patch settings",
    description = "Adds \"Ursus patch settings\" to the main menu of Waze. It only has the switches and pages of " +
        "the other selected patches.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WAZE)

    extendWith("extensions/extension.mpe")

    execute {
        // Add a row below "Settings". The registers still hold what the "Settings" row was drawn with,
        // and Waze sets all of them again for the next row.
        MainMenuRowsFingerprint.method.apply {
            val references = implementation!!.instructions.map {
                (it as? ReferenceInstruction)?.reference?.toString()
            }
            val iconIndex = references.indexOf(SETTINGS_ICON)
            val rowIndex = iconIndex +
                references.drop(iconIndex.coerceAtLeast(0)).indexOf(MENU_ROW)
            if (iconIndex < 0 || rowIndex < iconIndex) {
                throw PatchException("Could not find the settings row of Waze's main menu")
            }
            val row = implementation!!.instructions.elementAt(rowIndex) as RegisterRangeInstruction
            val title = row.startRegister
            // The color takes two registers.
            val icon = title + 6
            val action = title + 8
            val last = title + row.registerCount - 1

            addInstructions(
                rowIndex + 1,
                """
                    invoke-static { }, $EXTENSION_CLASS->menuTitle()Ljava/lang/String;
                    move-result-object v$title
                    invoke-static/range { v$icon .. v$icon }, $EXTENSION_CLASS->menuIcon(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$icon
                    check-cast v$icon, $MENU_ICON
                    invoke-static { }, $EXTENSION_CLASS->menuAction()Ljava/lang/Object;
                    move-result-object v$action
                    check-cast v$action, Lg/h/a/a;
                    invoke-static/range { v$title .. v$last }, $MENU_ROW
                """
            )
        }

        MainSettingsPageFingerprint.method.apply {
            val returns = implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
            val (index, instruction) = returns.singleOrNull()
                ?: throw PatchException("Could not find where Waze creates its settings page")
            val page = (instruction as OneRegisterInstruction).registerA

            addInstruction(
                index,
                "invoke-static/range { v$page .. v$page }, " +
                    "$EXTENSION_CLASS->addPage(Ljava/lang/Object;)V"
            )
        }
    }
}

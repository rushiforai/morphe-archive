package app.schweizerle.patches.beeper.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.getReference
import app.schweizerle.patches.shared.Constants.COMPATIBILITY_BEEPER
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val EXTENSION_PACKAGE = "Lapp/schweizerle/extension/beeper/"
private const val SETTINGS_CLASS = "${EXTENSION_PACKAGE}PatchSettings;"
private const val SETTINGS_ACTIVITY = "app.schweizerle.extension.beeper.settings.PatchSettingsActivity"
private const val ROW_TITLE = "Schweizerle patches"
private const val PAINTER_PACKAGE = "Landroidx/compose/ui/graphics/painter/"
private const val MARK_DRAWABLE = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp" android:viewportWidth="120" android:viewportHeight="120">
    <path android:pathData="M92,18H52A20,20 0 0 0 52,58H68A20,20 0 0 1 68,98H40"
        android:strokeColor="#FFFFFFFF" android:strokeWidth="18"
        android:strokeLineCap="round" android:strokeLineJoin="round" />
    <path android:fillColor="#FFFFFFFF"
        android:pathData="M24,98m-15,0a15,15 0 1,0 30,0a15,15 0 1,0 -30,0" />
</vector>
"""
private const val STRING_TYPE = "Ljava/lang/String;"
private const val COMPOSER_PARAMETERS_AFTER_CLICK = 4

/**
 * Adds a "Schweizerle patches" row below "Labs" in the settings of Beeper. The row opens
 * [SETTINGS_ACTIVITY], where every other patch of this bundle keeps its options.
 */
val settingsPatch = patch(
    name = "Patch settings",
    description = "Adds a \"Schweizerle patches\" entry to the settings of the app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    extendWith("extensions/extension.mpe")

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first().appendChild("activity") {
                setAttribute("android:name", SETTINGS_ACTIVITY)
                setAttribute("android:exported", "false")
                setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            }
        }

        // The SchweizerleLab mark as a vector drawable. The row tints it like its other icons.
        resourceFile("res/drawable/schweizerle_mark.xml", false).apply {
            parentFile?.mkdirs()
            writeText(MARK_DRAWABLE)
        }

        val painterCall = SettingsRowsFingerprint.instructionMatches.first()
        val rowCall = SettingsRowsFingerprint.instructionMatches.last()
        val row = rowCall.getInstruction<RegisterRangeInstruction>()
        val parameters = rowCall.instruction.getReference<MethodReference>()!!.parameterTypes.map { it.toString() }

        // All parameters are one register wide, so a parameter index is also a register offset.
        val titleIndex = parameters.indexOf(STRING_TYPE)
        val clickIndex = parameters.size - COMPOSER_PARAMETERS_AFTER_CLICK - 1
        if (titleIndex < 0 || clickIndex <= titleIndex || parameters.any { it == "J" || it == "D" }) {
            throw PatchException("Unexpected settings row signature: $parameters")
        }
        val clickType = parameters[clickIndex]
        val titleRegister = row.startRegister + titleIndex
        val clickRegister = row.startRegister + clickIndex
        val lastRegister = row.startRegister + row.registerCount - 1

        val start = row.startRegister
        val iconRegister = start + parameters.indexOfFirst { it.startsWith(PAINTER_PACKAGE) }
        val composerRegister = clickRegister + 1
        if (iconRegister != start + 2 || parameters[1].startsWith("Landroid") || !parameters[0].endsWith("Modifier;")) {
            throw PatchException("Unexpected settings row signature: $parameters")
        }

        // Right after the Labs row its argument registers are still set, so only the icon, the title
        // and the click handler are replaced and the same call is made again. The first three
        // registers are borrowed to load the icon; the first two are null arguments and set back.
        SettingsRowsFingerprint.method.addInstructionsWithLabels(
            rowCall.index + 1,
            """
                invoke-static { }, $SETTINGS_CLASS->iconId()I
                move-result v$start
                if-eqz v$start, :keep_icon
                move-object/from16 v${start + 1}, v$composerRegister
                const/16 v${start + 2}, 0x0
                invoke-static/range { v$start .. v${start + 2} }, ${painterCall.instruction.getReference<MethodReference>()}
                move-result-object v$iconRegister
                :keep_icon
                const/16 v$start, 0x0
                const/16 v${start + 1}, 0x0
                const-string v$titleRegister, "$ROW_TITLE"
                const-class v$clickRegister, $clickType
                invoke-static/range { v$clickRegister .. v$clickRegister }, $SETTINGS_CLASS->clickHandler(Ljava/lang/Class;)Ljava/lang/Object;
                move-result-object v$clickRegister
                check-cast v$clickRegister, $clickType
                invoke-static/range { v$start .. v$lastRegister }, ${rowCall.instruction.getReference<MethodReference>()}
            """,
        )
    }
}

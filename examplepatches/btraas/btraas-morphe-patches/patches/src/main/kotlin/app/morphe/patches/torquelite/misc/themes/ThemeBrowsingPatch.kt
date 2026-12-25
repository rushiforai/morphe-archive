package app.morphe.patches.torquelite.misc.themes

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.torquelite.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.torquelite.misc.extension.torqueLiteExtensionPatch
import app.morphe.patches.torquelite.shared.Constants.COMPATIBILITY_TORQUE_LITE
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/ThemesPatch;"
private const val OLD_THEME_LIST_URL = "http://ian-hawkins.com/torque/themes.txt"
private const val THEME_LIST_LOADER = "Lorg/prowl/torquefree/theme/ThemeManagement\$3;"

@Suppress("unused")
val themeBrowsingPatch = bytecodePatch(
    name = "Fix theme browsing",
    description = "Switch to newer URL for themes that Torque Pro uses that was never backfilled to Torque Lite.",
) {
    compatibleWith(COMPATIBILITY_TORQUE_LITE)

    dependsOn(torqueLiteExtensionPatch)

    execute {
        var fixed = 0
        mutableClassDefBy(THEME_LIST_LOADER).methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            val index = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                    ((it as ReferenceInstruction).reference as StringReference).string == OLD_THEME_LIST_URL
            }
            if (index < 0) return@forEach

            val urlRegister = (instructions[index] as OneRegisterInstruction).registerA
            method.replaceInstruction(
                index,
                "sget-object v$urlRegister, $EXTENSION_CLASS->THEME_LIST_URL:Ljava/lang/String;",
            )

            // The download call, then the move-result holding the list.
            val resultIndex = (index + 1 until instructions.size).first {
                instructions[it].opcode == Opcode.MOVE_RESULT_OBJECT
            }
            val listRegister = (instructions[resultIndex] as OneRegisterInstruction).registerA
            method.addInstructions(
                resultIndex + 1,
                """
                    invoke-static { v$listRegister }, $EXTENSION_CLASS->fixList(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$listRegister
                """,
            )
            fixed++
        }
        check(fixed == 1) { "Theme list download changed" }
    }
}

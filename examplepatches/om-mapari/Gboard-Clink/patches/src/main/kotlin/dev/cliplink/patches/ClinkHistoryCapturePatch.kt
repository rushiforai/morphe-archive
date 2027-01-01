package dev.cliplink.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val PROVIDER =
    "Lcom/google/android/apps/inputmethod/libs/clipboard/ClipboardContentProvider;"
private const val INSERT =
    "Landroid/database/sqlite/SQLiteDatabase;->insertWithOnConflict(Ljava/lang/String;Ljava/lang/String;Landroid/content/ContentValues;I)J"
private const val CAPTURE =
    "Ldev/cliplink/extension/android/ClinkService;->onHistoryImageInserted(Landroid/content/ContentValues;)V"

internal val clinkHistoryCapturePatch = bytecodePatch(
    description = "Captures newly added images from Gboard's clipboard history.",
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(clinkExtensionPatch)

    execute {
        val method = mutableClassDefBy(PROVIDER).methods.single {
            it.name == "insert" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/net/Uri;", "Landroid/content/ContentValues;") &&
                it.returnType == "Landroid/net/Uri;" &&
                it.accessFlags == (AccessFlags.PUBLIC.value or AccessFlags.FINAL.value)
        }
        val implementation = requireNotNull(method.implementation)
        val instructions = implementation.instructions.toList()
        val insertIndex = instructions.indices.single {
            (instructions[it] as? ReferenceInstruction)?.reference?.toString() == INSERT
        }
        val insert = instructions[insertIndex] as? FiveRegisterInstruction
            ?: error("Unexpected Gboard clipboard insert instruction")
        check(insert.opcode == Opcode.INVOKE_VIRTUAL && insert.registerCount == 5 &&
            insert.registerF == implementation.registerCount - 1) {
            "Gboard clipboard insert no longer uses its ContentValues parameter"
        }

        // Other patches may attach a static callback immediately after the
        // insert. Keep it in place and add our callback on the same success path.
        var end = insertIndex + 1
        val callbacks = mutableListOf<String>()
        while (instructions.getOrNull(end)?.opcode == Opcode.INVOKE_STATIC) {
            callbacks += (instructions[end] as ReferenceInstruction).reference.toString()
            end++
        }
        check(instructions.getOrNull(end)?.opcode in setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)) {
            "Unexpected continuation after the Gboard clipboard insert"
        }
        if (CAPTURE !in callbacks) {
            method.addInstructions(end, "invoke-static {p2}, $CAPTURE")
        }
    }
}

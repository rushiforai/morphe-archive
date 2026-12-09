package app.jofslash.patches.googledrive.gemini

import app.jofslash.patches.googledrive.shared.Constants.COMPATIBILITY_GOOGLE_DRIVE
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val GEN_AI_SETTINGS = "Lcom/google/apps/drive/dataservice/GenAiSettings;"

/**
 * The account's settings to read as off, by their position among the message's field names: the bit
 * field, an enum, whether the account can use Gemini at all (2), four more, of which the last two are for
 * Gemini's answers in search (5, 6).
 */
private val SETTINGS_OFF = listOf(2, 5, 6)

@Suppress("unused")
val hideGeminiPatch = bytecodePatch(
    name = "Hide Gemini",
    description = "Hides Ask Gemini, summaries and Gemini's other features, as in accounts that don't have them.",
    default = false
) {
    category("Ads and promos")
    compatibleWith(COMPATIBILITY_GOOGLE_DRIVE)

    execute {
        // The names are obfuscated; protobuf lists them in the order of the field numbers.
        val names = mutableClassDefBy(GEN_AI_SETTINGS).methods.flatMap { method ->
            method.implementation?.instructions?.mapNotNull {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
            }.orEmpty()
        }.filter { it.length <= 2 }
        if (names.size <= SETTINGS_OFF.max()) throw PatchException("Unexpected Gemini settings: $names")
        val off = SETTINGS_OFF.map { names[it] }

        fun Instruction.readsSetting() = opcode == Opcode.IGET_BOOLEAN &&
                ((this as ReferenceInstruction).reference as FieldReference).let {
                    it.definingClass == GEN_AI_SETTINGS && it.name in off
                }

        val readers = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (classDef.methods.any { m -> m.implementation?.instructions?.any { it.readsSetting() } == true }) {
                readers += classDef
            }
        }
        if (readers.isEmpty()) throw PatchException("Couldn't find where Gemini's settings are read")

        readers.forEach { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                method.implementation?.instructions?.toList()?.forEachIndexed { i, insn ->
                    if (insn.readsSetting()) {
                        // Both take one 4-bit destination register, so nothing else has to change.
                        method.replaceInstruction(i, "const/4 v${(insn as TwoRegisterInstruction).registerA}, 0x0")
                    }
                }
            }
        }
    }
}

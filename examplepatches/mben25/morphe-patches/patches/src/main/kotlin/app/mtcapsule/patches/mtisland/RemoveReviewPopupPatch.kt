package app.mtcapsule.patches.mtisland

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.mtcapsule.patches.shared.Constants.COMPATIBILITY_MT_CAPSULE
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.MethodUtil

/**
 * Constructor of the DataStore preference-keys holder (`Ljy1;` in 20.8), which builds every
 * key from its name: `new Key("USER_HAVE_SEEN_REVIEW")` → `iput-object` into one field.
 */
private object PreferenceKeysFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("USER_HAVE_SEEN_REVIEW", "CONFIGURATION_FINISHED")
)

/**
 * The "Leave positive review?" dialog is shown until `USER_HAVE_SEEN_REVIEW` is true. The app
 * reads it in a single flow mapper (`w02.b` in 20.8) as
 *     iget-object vK, keys->field
 *     invoke-virtual {prefs, vK}, Preferences.get(Key)Object
 *     move-result-object vR
 * and writes it (`Preferences.set(Key, TRUE)`) once the dialog is handled. Overwriting vR with
 * `Boolean.TRUE` at every read makes the app believe the review was already seen.
 */
@Suppress("unused")
val removeReviewPopupPatch = bytecodePatch(
    name = "Remove Review Popup",
    description = "Never shows the \"Leave positive review?\" dialog.",
    default = true
) {
    compatibleWith(COMPATIBILITY_MT_CAPSULE)

    execute {
        val keyField = PreferenceKeysFingerprint.method.implementation!!.instructions.toList().let { init ->
            val name = init.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                    ((it as ReferenceInstruction).reference as StringReference).string == "USER_HAVE_SEEN_REVIEW"
            }
            init.subList(name, init.size).first { it.opcode == Opcode.IPUT_OBJECT }
                .let { (it as ReferenceInstruction).reference as FieldReference }
        }

        fun readsKey(instruction: Instruction) =
            instruction.opcode == Opcode.IGET_OBJECT &&
                ((instruction as ReferenceInstruction).reference as FieldReference).let {
                    it.definingClass == keyField.definingClass && it.name == keyField.name
                }

        // Index of the `move-result-object` of the getter call that follows each key read.
        fun getterResults(method: Method): List<Int> {
            val instructions = method.implementation?.instructions?.toList() ?: return emptyList()
            return instructions.indices.filter { readsKey(instructions[it]) }.mapNotNull { read ->
                val call = (read + 1 until minOf(read + 4, instructions.size)).firstOrNull {
                    (instructions[it] as? ReferenceInstruction)?.reference is MethodReference
                } ?: return@mapNotNull null
                val ref = (instructions[call] as ReferenceInstruction).reference as MethodReference
                if (ref.returnType != "Ljava/lang/Object;" || ref.parameterTypes.size != 1) return@mapNotNull null
                (call + 1).takeIf { it < instructions.size && instructions[it].opcode == Opcode.MOVE_RESULT_OBJECT }
            }
        }

        // Collected first, patched afterwards: classDefForEach walks the immutable classes.
        val sites = buildList<Pair<ClassDef, Method>> {
            classDefForEach { classDef ->
                classDef.methods.forEach { if (getterResults(it).isNotEmpty()) add(classDef to it) }
            }
        }
        if (sites.isEmpty()) throw PatchException("USER_HAVE_SEEN_REVIEW read not found")

        sites.forEach { (classDef, method) ->
            val mutable = mutableClassDefBy(classDef).methods.first { MethodUtil.methodSignaturesMatch(it, method) }
            // Descending, so earlier indices stay valid after each insert.
            getterResults(method).sortedDescending().forEach { result ->
                val register = (mutable.implementation!!.instructions[result] as OneRegisterInstruction).registerA
                mutable.addInstruction(result + 1, "sget-object v$register, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;")
            }
        }
    }
}

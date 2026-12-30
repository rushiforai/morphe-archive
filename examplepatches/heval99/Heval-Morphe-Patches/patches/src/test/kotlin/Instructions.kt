import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element

// What a smoke test asks of an instruction, a method or a manifest element, once for all tests. Only names for a lookup:
// none of them asserts anything or picks a method. Shared checks are in SmokeTestSupport.kt and the other *TestSupport.kt.

/** The method this instruction calls, or null. */
internal fun Instruction.methodRef(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference

/** The field this instruction reads or writes, or null. */
internal fun Instruction.fieldRef(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference

/** The text this instruction loads, or null. */
internal fun Instruction.stringRef(): String? = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

/** The type this instruction names (new-instance, check-cast, instance-of, const-class), or null. */
internal fun Instruction.typeRef(): String? = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type

/** Every text the method loads, in order. */
internal fun Method.strings(): List<String> = instructions().mapNotNull { it.stringRef() }

/** The parameter types as text, without `this`. */
internal fun Method.params(): List<String> = parameterTypes.map(CharSequence::toString)

/** The parameter types as text, without `this`. */
internal fun MethodReference.params(): List<String> = parameterTypes.map(CharSequence::toString)

internal fun Method.isStatic(): Boolean = AccessFlags.STATIC.isSet(accessFlags)

/** Every element called [tag] below this one, at any depth. */
internal fun Element.children(tag: String): List<Element> =
    getElementsByTagName(tag).let { list -> (0 until list.length).map { list.item(it) as Element } }

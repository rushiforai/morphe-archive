package io.github.wunderwungiel.patches.niagara

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction22c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

/**
 * On the way home Niagara slides its list in with a spring that sets the list's offset on every frame for about
 * 0.5 s. Dragging the list past its end changes the same offset, so the spring undid every drag in that time.
 * This makes a drag cancel the spring and go on from where the list is. Niagara's other spring brings the list
 * back when the finger lifts, as always.
 */
internal object ReturnSpringEdits {
    const val listType = "Lbitpit/launcher/ui/RubberBandLayout;"
    // Renamed with every build.
    const val springType = "Lb/d8mS6YxCB3iz;"
    const val springField = "f8V8W0YX0thtyYGMV7XHs9AaqIzr"
    const val cancelMethod = "Ie1DenQ09xJIHfCFXgchk"

    /** [lookup] gives the class to edit and [find] any other class. */
    fun apply(lookup: (String) -> MutableClass, find: (String) -> ClassDef?) {
        val list = lookup(listType)
        if (list.type != listType || list.fields.none { it.name == springField && it.type == springType }) throw failure()
        val canCancel = find(springType)?.methods?.any {
            it.name == cancelMethod && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: false
        if (!canCancel) throw failure()
        // Drags use this overload. The springs set the offset through the one that takes a float.
        val body = list.methods.singleOrNull {
            it.name == "setOverscroll" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("I")
        }?.implementation ?: throw failure()
        // The last two registers are `this` and the parameter; the edit needs one more.
        if (body.registerCount !in 3..16) throw failure()
        val alreadyPatched = body.instructions.any {
            ((it as? ReferenceInstruction)?.reference as? FieldReference)?.name == springField
        }
        if (alreadyPatched) throw PatchException("Niagara is already patched; the input is not the analyzed original.")
        body.addInstruction(0, BuilderInstruction22c(
            Opcode.IGET_OBJECT, 0, body.registerCount - 2, ImmutableFieldReference(listType, springField, springType),
        ))
        body.addInstruction(1, BuilderInstruction35c(
            Opcode.INVOKE_VIRTUAL, 1, 0, 0, 0, 0, 0,
            ImmutableMethodReference(springType, cancelMethod, emptyList(), "V"),
        ))
    }

    private fun failure() = PatchException("Unexpected Niagara list; the input is not the analyzed original.")
}

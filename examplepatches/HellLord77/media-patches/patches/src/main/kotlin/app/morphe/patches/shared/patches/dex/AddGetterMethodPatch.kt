package app.morphe.patches.shared.patches.dex

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.shared.Type
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22c

private fun returnOpcode(type: String) =
    when (type.take(1)) {
        Type.VOID -> Opcode.RETURN_VOID
        Type.BOOLEAN, Type.CHAR, Type.BYTE, Type.SHORT, Type.INT, Type.FLOAT -> Opcode.RETURN
        Type.LONG, Type.DOUBLE -> Opcode.RETURN_WIDE
        "L", "[" -> Opcode.RETURN_OBJECT
        else -> throw PatchException("Unsupported type: $type")
    }

private fun igetOpcode(type: String) =
    when (type.take(1)) {
        Type.INT, Type.FLOAT -> Opcode.IGET
        Type.LONG, Type.DOUBLE -> Opcode.IGET_WIDE
        "L", "[" -> Opcode.IGET_OBJECT
        Type.BOOLEAN -> Opcode.IGET_BOOLEAN
        Type.BYTE -> Opcode.IGET_BYTE
        Type.CHAR -> Opcode.IGET_CHAR
        Type.SHORT -> Opcode.IGET_SHORT
        else -> throw PatchException("Unsupported type: $type")
    }

fun addGetterMethodPatch(
    fieldReference: MutableFieldReference,
    methodName: String? = null,
    moduleName: String? = null,
) = patch {
    finalize {
        val classDef = mutableClassDefBy(fieldReference.definingClass)
        val locals = registerCount(fieldReference.type)
        val method =
            ImmutableMethod(
                classDef.toString(),
                methodName ?: "get${fieldReference.methodNameSuffix(moduleName)}",
                emptyList(),
                fieldReference.type,
                AccessFlags.PUBLIC.value or AccessFlags.FINAL.value,
                null,
                null,
                ImmutableMethodImplementation(
                    1 + locals,
                    listOf(
                        ImmutableInstruction22c(
                            igetOpcode(fieldReference.type),
                            0,
                            locals,
                            fieldReference.toImmutable(),
                        ),
                        if (fieldReference.type == Type.VOID) {
                            ImmutableInstruction10x(Opcode.RETURN_VOID)
                        } else {
                            ImmutableInstruction11x(
                                returnOpcode(fieldReference.type),
                                0,
                            )
                        },
                    ),
                    null,
                    null,
                ),
            )
        classDef.methods.add(method.toMutable())
    }
}

fun addGetterMethodPatch(
    fieldReferenceProvider: () -> FieldReference,
    methodName: String? = null,
    moduleName: String? = null,
) = patch {
    val fieldReference = MutableFieldReference("", "", "")

    dependsOn(addGetterMethodPatch(fieldReference, methodName, moduleName))

    execute {
        fieldReferenceProvider().apply {
            fieldReference.definingClass = definingClass
            fieldReference.name = name
            fieldReference.type = type
        }
    }
}

fun addGetterMethodPatch(
    fingerprint: Fingerprint,
    methodName: String? = null,
    moduleName: String? = null,
) = addGetterMethodPatch({
    fingerprint
        .matchSingle()
        .instructionMatches
        .first()
        .instruction
        .getReference<FieldReference>()!!
}, methodName, moduleName)

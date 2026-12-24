// Adapted from kveld9 Extra Patches for vi11ain Patches, 2026-12-20.
package app.morphe.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.Reference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.util.MethodUtil

/**
 * Cleans Dalvik type descriptor strings to plain class names (e.g. 'Lcom/example/Foo;' -> 'Foo', 'Lfnr;' -> 'fnr').
 */
fun cleanClassName(type: String): String =
    type.substringAfterLast('/').removePrefix("L").removeSuffix(";")

/**
 * Clears exception try-catch blocks from a method implementation before replacing instructions.
 * Prevents Dalvik / ART VerifyError caused by dangling try blocks referencing wiped instruction offsets.
 */
fun Method.clearTryBlocks() {
    val impl = implementation ?: return
    var clazz: Class<*>? = impl.javaClass
    while (clazz != null) {
        try {
            val field = clazz.getDeclaredField("tryBlocks")
            field.isAccessible = true
            val list = field.get(impl) as? MutableList<*>
            if (list != null) {
                try {
                    list.clear()
                } catch (_: Exception) {
                    field.set(impl, mutableListOf<Any>())
                }
            }
            break
        } catch (_: NoSuchFieldException) {
            clazz = clazz.superclass
        } catch (_: Exception) {
            break
        }
    }
}

fun Method.ensureRegisterCount(min: Int) {
    val impl = implementation ?: return
    if (impl.registerCount < min) {
        var clazz: Class<*>? = impl.javaClass
        while (clazz != null) {
            try {
                val field = clazz.getDeclaredField("registerCount")
                field.isAccessible = true
                field.setInt(impl, min)
                break
            } catch (_: NoSuchFieldException) {
                clazz = clazz.superclass
            } catch (_: Exception) {
                break
            }
        }
    }
}

/**
 * Safely purges try-catch ranges and replaces the entire method body with a boolean return value.
 */
fun MutableMethod.replaceWithReturnBoolean(value: Boolean) {
    val impl = implementation ?: return
    clearTryBlocks()
    ensureRegisterCount(1)
    removeInstructions(0, impl.instructions.count())
    addInstructions(0, "const/4 v0, ${if (value) "0x1" else "0x0"}\nreturn v0")
}

/**
 * Safely purges try-catch ranges and replaces the entire method body with a void return.
 */
fun MutableMethod.replaceWithReturnVoid() {
    val impl = implementation ?: return
    clearTryBlocks()
    removeInstructions(0, impl.instructions.count())
    addInstructions(0, "return-void")
}

/**
 * Safely purges try-catch ranges and replaces the entire method body with an integer return value.
 */
fun MutableMethod.replaceWithReturnInt(value: Int) {
    val impl = implementation ?: return
    clearTryBlocks()
    ensureRegisterCount(1)
    removeInstructions(0, impl.instructions.count())
    addInstructions(0, "const/4 v0, $value\nreturn v0")
}

/**
 * Safely purges try-catch ranges and replaces the entire method body with a null object return.
 */
fun MutableMethod.replaceWithReturnNull() {
    val impl = implementation ?: return
    clearTryBlocks()
    ensureRegisterCount(1)
    removeInstructions(0, impl.instructions.count())
    addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")
}

/**
 * Safely purges try-catch ranges and replaces the entire method body with a boxed Integer return.
 */
fun MutableMethod.replaceWithReturnIntegerObject(value: Int) {
    val impl = implementation ?: return
    clearTryBlocks()
    ensureRegisterCount(1)
    removeInstructions(0, impl.instructions.count())
    addInstructions(0, """
        const/4 v0, $value
        invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
        move-result-object v0
        return-object v0
    """.trimIndent())
}

/**
 * Safely purges try-catch ranges and replaces the entire method body with a boxed Boolean return.
 */
fun MutableMethod.replaceWithReturnBooleanObject(value: Boolean) {
    val impl = implementation ?: return
    clearTryBlocks()
    ensureRegisterCount(1)
    removeInstructions(0, impl.instructions.count())
    addInstructions(0, """
        sget-object v0, Ljava/lang/Boolean;->${if (value) "TRUE" else "FALSE"}:Ljava/lang/Boolean;
        return-object v0
    """.trimIndent())
}

/**
 * Safely purges try-catch ranges and replaces the entire method body with an empty List return.
 */
fun MutableMethod.replaceWithReturnEmptyList() {
    val impl = implementation ?: return
    clearTryBlocks()
    ensureRegisterCount(1)
    removeInstructions(0, impl.instructions.count())
    addInstructions(0, """
        invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
        move-result-object v0
        return-object v0
    """.trimIndent())
}

/**
 * Wraps a method that has fewer than [scratch] free local registers so an injected prologue can use
 * scratch registers without overwriting the method parameters (which breaks ART verification).
 *
 * The original body is moved verbatim into a new synthetic sibling method and the original method
 * becomes a wrapper whose whole body is [wrapperSmali]; the wrapper runs with [scratch] extra local
 * registers and delegates to the synthetic method for the untouched behavior.
 *
 * [wrapperSmali] must be injected with the label-aware API because another patch may insert its own
 * prologue at index 0 of the same method afterwards, which shifts the wrapper body.
 *
 * Returns false when the method already has at least [scratch] free local registers, in which case the
 * caller injects the prologue inline (the scratch registers are then real locals).
 */
fun MutableMethod.wrapWithScratchRegisters(
    classDef: MutableClass,
    syntheticName: String,
    scratch: Int,
    wrapperSmali: String,
): Boolean {
    val impl = implementation ?: return false
    if (impl.registerCount - numberOfParameterRegisters >= scratch) {
        return false
    }

    val originalRegisterCount = impl.registerCount
    val originalInstructionCount = impl.instructions.count()

    val synthetic = MutableMethod(ImmutableMethod.of(this))
    synthetic.setName(syntheticName)
    classDef.methods.add(synthetic)

    clearTryBlocks()
    ensureRegisterCount(originalRegisterCount + scratch)
    removeInstructions(0, originalInstructionCount)
    addInstructions(0, wrapperSmali)
    return true
}

inline fun <reified T : Reference> Instruction.getReference(): T? =
    (this as? ReferenceInstruction)?.reference as? T

fun MutableClass.findMutableMethodOf(method: MethodReference): MutableMethod =
    this.methods.first { MethodUtil.methodSignaturesMatch(it, method) }

fun MutableMethod.addInstructionsAtControlFlowLabel(
    insertIndex: Int,
    instructions: String,
    vararg externalLabels: ExternalLabel,
) {
    addInstruction(insertIndex + 1, getInstruction(insertIndex))
    addInstructions(insertIndex + 1, instructions, *externalLabels)
    removeInstruction(insertIndex)
}

val Method.numberOfParameterRegisters: Int
    get() {
        var count = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
        for (param in parameters) {
            count += if (param.type == "J" || param.type == "D") 2 else 1
        }
        return count
    }

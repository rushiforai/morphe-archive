package app.jofslash.patches.listonic.navigation

import app.jofslash.patches.listonic.shared.Constants.COMPATIBILITY_LISTONIC
import app.jofslash.patches.listonic.shared.methodsWithStrings
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// The name of the icon of the bottom bar's Food facts tab ("ProductHub").
private const val PRODUCT_HUB_ICON = "Producthub"

@Suppress("unused")
val hideFoodFactsPatch = bytecodePatch(
    name = "Hide Food facts",
    description = "Hides the Food facts tab that shows up in the bottom bar.",
    default = false
) {
    category("App")
    compatibleWith(COMPATIBILITY_LISTONIC)

    execute {
        // The tab is an object with its own icon, drawn under the name "Producthub".
        val tabs = methodsWithStrings(PRODUCT_HUB_ICON).filter { method ->
            method.name == "<clinit>" && method.parameterTypes.isEmpty()
        }.map { it.definingClass }.distinct()
        if (tabs.size != 1) throw PatchException("Expected one Food facts tab, found ${tabs.size}")
        val tab = tabs.single()
        if (mutableClassDefBy(tab).fields.none { it.name == "INSTANCE" && it.type == tab }) {
            throw PatchException("$tab isn't the Food facts tab object")
        }

        // The tabs the app turns on are mapped to the bar's items in a loop (add to an ArrayList) and
        // emitted as one list: take the Food facts item out of that list before it's emitted. Up to
        // 9.26.1 the loop reads the tab objects itself; from 9.27.1 it calls a static mapper that
        // returns them. R8 merges many collectors into one emit method, so the emit is the one
        // right after the loop, not the method's first.
        fun Method.readsTab() = implementation?.instructions?.any { insn ->
            insn.opcode == Opcode.SGET_OBJECT &&
                    ((insn as ReferenceInstruction).reference as FieldReference).definingClass == tab
        } == true
        fun Instruction.method() = (this as ReferenceInstruction).reference as MethodReference
        fun MethodReference.key() = "$definingClass->$name${parameterTypes.joinToString("", "(", ")")}$returnType"

        val mapperKeys = mutableSetOf<String>()
        classDefForEach { classDef ->
            classDef.methods.filter { method ->
                AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType.startsWith("L") &&
                        method.parameterTypes.size == 1 && method.readsTab()
            }.forEach { mapperKeys += it.key() }
        }
        fun Instruction.mapsTab() = when (opcode) {
            Opcode.SGET_OBJECT -> ((this as ReferenceInstruction).reference as FieldReference).definingClass == tab
            Opcode.INVOKE_STATIC -> method().key() in mapperKeys
            else -> false
        }
        fun Instruction.isAdd() = opcode == Opcode.INVOKE_VIRTUAL && method().let {
            it.name == "add" && it.definingClass == "Ljava/util/ArrayList;" && it.parameterTypes.size == 1
        }

        // Each emit whose last few instructions map a tab and add it to a list.
        data class Emit(val type: String, val method: String, val index: Int)
        val window = 24
        val emits = mutableListOf<Emit>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach
                instructions.withIndex().filter { (_, insn) ->
                    insn.opcode == Opcode.INVOKE_INTERFACE && insn.method().name == "emit"
                }.forEach { (index, _) ->
                    val before = instructions.subList(maxOf(0, index - window), index)
                    if (before.any { it.mapsTab() } && before.any { it.isAdd() }) {
                        emits += Emit(classDef.type, method.name + method.parameterTypes.joinToString("", "(", ")"), index)
                    }
                }
            }
        }
        if (emits.size != 1) throw PatchException("Expected one tab list emit, found ${emits.size}")
        val emit = emits.single()

        mutableClassDefBy(emit.type).methods.single {
            it.name + it.parameterTypes.joinToString("", "(", ")") == emit.method
        }.apply {
            val instructions = implementation!!.instructions.toList()
            val call = instructions[emit.index] as Instruction35c
            val list = call.registerD
            // The register the item was mapped into is free once the loop is over.
            val add = instructions.subList(maxOf(0, emit.index - window), emit.index).last { it.isAdd() } as Instruction35c
            val temp = add.registerD
            if (add.registerC != list || temp == list || temp > 15 || list > 15) {
                throw PatchException("Unexpected registers in the tab list emit ${emit.type}->${emit.method}")
            }
            addInstructions(
                emit.index,
                """
                    sget-object v$temp, $tab->INSTANCE:$tab
                    invoke-interface {v$list, v$temp}, Ljava/util/List;->remove(Ljava/lang/Object;)Z
                """
            )
        }
    }
}

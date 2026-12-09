package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

// Charging stops Maps adds by itself, part of the BYD battery patch. On a route longer than the battery Maps adds
// charging stops (its "daisy chain"). Google turns that feature on with one flag of its client parameters: Maps' route
// screens build their EV features from it (and, when the features say no, Maps' no-op manager, whose dump says
// "NoopAddChargingStopStateManager", instead of the one that adds stops), and the route overview, the route requests'
// results and a few screens read it directly or through aliases of it. The flag's getter passes its value through
// ChargingStops.daisyChain at each return, so "Don't add" gives every reader the flag's off state, Google's own Maps
// without automatic charging stops.
// Anchors: the no-op manager; the EV features check the route screens branch on before creating it; the one EV
// features class whose check returns its own field; the one flag call in that class's constructor; the one class that
// implements the flag's interface method.
// Required: a missing anchor, an ambiguity or another shape fails the patch.

private const val CHARGING_STOPS_CLASS = "Lapp/morphe/extension/mapsautomotive/patches/ChargingStops;"
private const val NOOP_MANAGER_DUMP = "NoopAddChargingStopStateManager"
private val chargingLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.ChargingStopsHooks")
// Instructions that leave a block (dexlib2's Opcode.name is the smali mnemonic, so opcodes are compared, not names).
private val CHARGING_EXITS = setOf(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW)

private fun Instruction.chargingString() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Instruction.chargingMethod() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.chargingField() = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun Instruction.chargingType() = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type

internal fun BytecodePatchContext.useChargingStops() {
    requireExtensionMethod(CHARGING_STOPS_CLASS, "daisyChain", listOf("Z"), "Z")
    val noop = noopManager()
    val getter = daisyChainGetter(noop)
    val field = daisyChainField(getter)
    val flag = daisyChainFlag(field)
    passDaisyChainFlag(flag)
}

// The no-op manager: the class whose method dumps NOOP_MANAGER_DUMP.
private fun BytecodePatchContext.noopManager(): String {
    val classes = mutableSetOf<String>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
        if (classDef.methods.any { method -> method.implementation?.instructions?.any { it.chargingString() == NOOP_MANAGER_DUMP } == true }) {
            classes += classDef.type
        }
    }
    return classes.singleOrNull() ?: throw PatchException("Expected one class that dumps '$NOOP_MANAGER_DUMP', found $classes")
}

// The EV features check the route screens branch on: invoke-interface F->m()Z, move-result vR, if-eqz vR to a
// straight-line block that creates the no-op manager. One interface method across all screens.
private fun BytecodePatchContext.daisyChainGetter(noop: String): MethodReference {
    val getters = mutableMapOf<String, MethodReference>()
    val screens = mutableSetOf<Method>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/extension/")) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            val creations = code.indices.filter { code[it].opcode == Opcode.NEW_INSTANCE && code[it].chargingType() == noop }
            if (creations.isEmpty()) return@forEach
            val addresses = IntArray(code.size)
            var position = 0
            code.forEachIndexed { i, instruction -> addresses[i] = position; position += instruction.codeUnits }
            val indexAt = addresses.withIndex().associate { (i, address) -> address to i }
            for (i in 2 until code.size) {
                val branch = code[i]
                if (branch.opcode != Opcode.IF_EQZ) continue
                val result = code[i - 1]
                val call = code[i - 2]
                val reference = call.chargingMethod()
                if (result.opcode != Opcode.MOVE_RESULT || (result as OneRegisterInstruction).registerA != (branch as OneRegisterInstruction).registerA ||
                    call.opcode != Opcode.INVOKE_INTERFACE || reference == null || reference.parameterTypes.isNotEmpty() || reference.returnType != "Z"
                ) {
                    continue
                }
                val target = indexAt[addresses[i] + (branch as OffsetInstruction).codeOffset] ?: continue
                val creation = creations.firstOrNull { it >= target } ?: continue
                val straight = (target until creation).none { j ->
                    code[j] is OffsetInstruction || code[j].opcode in CHARGING_EXITS || code[j].chargingMethod() != null
                }
                if (!straight) continue
                getters["${reference.definingClass}->${reference.name}()Z"] = reference
                screens += method
            }
        }
    }
    val getter = getters.values.singleOrNull()
        ?: throw PatchException("Expected one EV features check before the no-op charging stop manager, found ${getters.keys}")
    chargingLogger.info("Charging stops: route screens ${screens.joinToString()} check ${getters.keys.single()}")
    return getter
}

// The EV features class whose check is `iget-boolean v, p0, own field; return v`: one class.
private fun BytecodePatchContext.daisyChainField(getter: MethodReference): FieldReference {
    val fields = mutableListOf<FieldReference>()
    classDefForEach { classDef ->
        if (getter.definingClass !in classDef.interfaces) return@classDefForEach
        val method = classDef.methods.singleOrNull {
            it.name == getter.name && it.parameterTypes.isEmpty() && it.returnType == "Z" && !AccessFlags.STATIC.isSet(it.accessFlags)
        } ?: return@classDefForEach
        val code = method.implementation?.instructions?.toList() ?: return@classDefForEach
        if (code.size != 2 || code[0].opcode != Opcode.IGET_BOOLEAN || code[1].opcode != Opcode.RETURN) return@classDefForEach
        val field = code[0].chargingField() ?: return@classDefForEach
        if (field.definingClass != classDef.type || (code[0] as TwoRegisterInstruction).registerA != (code[1] as OneRegisterInstruction).registerA) {
            return@classDefForEach
        }
        fields += field
    }
    return fields.singleOrNull()
        ?: throw PatchException("Expected one EV features class whose ${getter.name}() returns its own field, found ${fields.map { it.definingClass }}")
}

// Google's flag: the one no-argument boolean interface call in the EV features class's only constructor, before the
// field's one write there.
private fun BytecodePatchContext.daisyChainFlag(field: FieldReference): MethodReference {
    val owner = classDefByOrNull(field.definingClass) ?: throw PatchException("Missing ${field.definingClass}")
    val constructors = owner.methods.filter { it.name == "<init>" }
    val constructor = constructors.singleOrNull() ?: throw PatchException("Expected one constructor in ${owner.type}, found ${constructors.size}")
    val code = constructor.implementation!!.instructions.toList()
    val key = "${field.definingClass}->${field.name}:Z"
    val writes = code.indices.filter {
        code[it].opcode == Opcode.IPUT_BOOLEAN && code[it].chargingField()?.let { f -> "${f.definingClass}->${f.name}:${f.type}" } == key
    }
    val write = writes.singleOrNull() ?: throw PatchException("Expected one write of $key in $constructor, found ${writes.size}")
    val calls = code.indices.filter {
        val reference = code[it].chargingMethod()
        code[it].opcode == Opcode.INVOKE_INTERFACE && reference != null && reference.parameterTypes.isEmpty() && reference.returnType == "Z"
    }
    val call = calls.singleOrNull() ?: throw PatchException("Expected one flag call in $constructor, found ${calls.size}")
    if (call > write) throw PatchException("The flag call in $constructor comes after the write of $key")
    return code[call].chargingMethod()!!
}

// The one class that implements the flag: before each of its returns, ChargingStops.daisyChain takes the value and
// gives the one returned. The return keeps its labels, so every path to it goes through the call.
private fun BytecodePatchContext.passDaisyChainFlag(flag: MethodReference) {
    val implementations = mutableListOf<Method>()
    classDefForEach { classDef ->
        if (flag.definingClass !in classDef.interfaces) return@classDefForEach
        classDef.methods.filter {
            it.name == flag.name && it.parameterTypes.isEmpty() && it.returnType == "Z" && it.implementation != null &&
                !AccessFlags.STATIC.isSet(it.accessFlags)
        }.forEach { implementations += it }
    }
    val implementation = implementations.singleOrNull()
        ?: throw PatchException("Expected one implementation of ${flag.definingClass}->${flag.name}()Z, found $implementations")
    val code = implementation.implementation!!.instructions.toList()
    val returns = code.indices.filter { code[it].opcode == Opcode.RETURN }
    if (returns.isEmpty() || code.any { it.opcode == Opcode.THROW }) throw PatchException("Unexpected flag getter $implementation")
    val method = mutableMethodOf(implementation)
    returns.sortedDescending().forEach { index ->
        val register = (code[index] as OneRegisterInstruction).registerA
        method.replaceInstruction(index, "invoke-static/range { v$register .. v$register }, $CHARGING_STOPS_CLASS->daisyChain(Z)Z")
        method.addInstructions(
            index + 1,
            """
                move-result v$register
                return v$register
            """.trimIndent(),
        )
    }
    chargingLogger.info("Charging stops: Google's flag $implementation returns through ChargingStops.daisyChain (${returns.size} returns)")
}

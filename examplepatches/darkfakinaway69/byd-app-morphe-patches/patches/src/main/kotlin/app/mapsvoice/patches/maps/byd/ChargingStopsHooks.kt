package app.mapsvoice.patches.maps.byd

import app.mapsvoice.patches.maps.fieldRef
import app.mapsvoice.patches.maps.isMapsCode
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.maps.stringRef
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import java.util.logging.Logger

// Charging stops Maps adds by itself on a route longer than the battery. One Google flag turns that on. Maps' route
// screens read it through their EV features: when the features say no, they create the manager that does nothing (its
// dump names it "NoopAddChargingStopStateManager"). Other screens read the flag itself, so the flag is what changes:
// HybridBattery.daisyChain takes its value before each return, and "Don't add" gives every reader Google's own "off".
//
// Followed from the do-nothing manager to the flag, in Maps' own structure:
// 1. the class that dumps that name;
// 2. where it is created: the boolean interface call whose branch (either way) leads straight to it (the EV features'
//    check);
// 3. the class implementing that check by returning one of its own boolean fields;
// 4. that class's constructor, which sets the field from one boolean interface call: Google's flag;
// 5. the one class implementing the flag.
// Each step must find exactly one; otherwise the patch fails.

private const val NOOP_MANAGER = "NoopAddChargingStopStateManager"
private val EXITS = setOf(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW)
private val logger = Logger.getLogger("app.mapsvoice.patches.maps.byd.ChargingStopsHooks")

private fun booleanInterfaceCall(instruction: com.android.tools.smali.dexlib2.iface.instruction.Instruction): MethodReference? =
    instruction.methodRef()?.takeIf {
        instruction.opcode == Opcode.INVOKE_INTERFACE && it.parameterTypes.isEmpty() && it.returnType == "Z"
    }

internal fun passChargingStops(hybrid: String) {
    // 1 and 2 in one pass: the manager's class, then the methods creating it.
    val noop = mutableSetOf<String>()
    classDefForEach { classDef ->
        if (!isMapsCode(classDef.type)) return@classDefForEach
        if (classDef.methods.any { m -> m.implementation?.instructions?.any { it.stringRef() == NOOP_MANAGER } == true }) {
            noop += classDef.type
        }
    }
    val manager = noop.singleOrNull() ?: throw PatchException("Expected one class naming '$NOOP_MANAGER', found $noop")

    val checks = mutableSetOf<String>()
    var check: MethodReference? = null
    classDefForEach { classDef ->
        if (!isMapsCode(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            val code = method.implementation?.instructions?.toList() ?: return@forEach
            val creations = code.indices.filter {
                code[it].opcode == Opcode.NEW_INSTANCE &&
                    ((code[it] as ReferenceInstruction).reference as? TypeReference)?.type == manager
            }
            if (creations.isEmpty()) return@forEach
            // Code-unit address of each instruction, to follow branches.
            val address = IntArray(code.size + 1)
            code.forEachIndexed { i, instruction -> address[i + 1] = address[i] + instruction.codeUnits }
            val indexAt = address.withIndex().associate { (i, a) -> a to i }
            // A block that only leads to the creation: no call, branch or exit before it.
            fun leadsToCreation(from: Int): Boolean {
                val creation = creations.firstOrNull { it >= from } ?: return false
                return creation - from <= 8 && (from until creation).none {
                    code[it].methodRef() != null || code[it] is OffsetInstruction || code[it].opcode in EXITS
                }
            }
            for (i in 2 until code.size) {
                if (code[i].opcode != Opcode.IF_EQZ && code[i].opcode != Opcode.IF_NEZ) continue
                val call = booleanInterfaceCall(code[i - 2]) ?: continue
                val result = code[i - 1] as? OneRegisterInstruction
                if (code[i - 1].opcode != Opcode.MOVE_RESULT || result?.registerA != (code[i] as OneRegisterInstruction).registerA) continue
                // Either way of the branch: its target or the next instruction.
                val target = indexAt[address[i] + (code[i] as OffsetInstruction).codeOffset] ?: continue
                if (leadsToCreation(target) || leadsToCreation(i + 1)) {
                    checks += "${call.definingClass}->${call.name}"
                    check = call
                }
            }
        }
    }
    val features = check?.takeIf { checks.size == 1 }
        ?: throw PatchException("Expected one EV features check before $manager is created, found $checks")

    // 3. The features class whose check returns its own boolean field.
    val owners = mutableListOf<Pair<ClassDef, String>>()
    classDefForEach { classDef ->
        if (features.definingClass !in classDef.interfaces) return@classDefForEach
        val method = classDef.methods.singleOrNull { it.name == features.name && it.parameterTypes.isEmpty() && it.returnType == "Z" }
        val code = method?.implementation?.instructions?.toList() ?: return@classDefForEach
        val field = code.firstOrNull()?.fieldRef()
        if (code.size == 2 && code[0].opcode == Opcode.IGET_BOOLEAN && code[1].opcode == Opcode.RETURN &&
            field?.definingClass == classDef.type
        ) {
            owners += classDef to field.name
        }
    }
    val (owner, fieldName) = owners.singleOrNull()
        ?: throw PatchException("Expected one EV features class returning its own field, found ${owners.map { it.first.type }}")

    // 4. Its constructor: the one boolean interface call, before the field is set.
    val constructor = owner.methods.singleOrNull { it.name == "<init>" }
        ?: throw PatchException("Expected one constructor in ${owner.type}")
    val code = constructor.implementation!!.instructions.toList()
    val set = code.indexOfFirst { it.opcode == Opcode.IPUT_BOOLEAN && it.fieldRef()?.name == fieldName && it.fieldRef()?.definingClass == owner.type }
    val calls = code.indices.filter { booleanInterfaceCall(code[it]) != null }
    val flag = calls.singleOrNull()?.takeIf { set > it }?.let { booleanInterfaceCall(code[it])!! }
        ?: throw PatchException("Expected one flag call before the field is set in $constructor (calls at $calls, set at $set)")

    // 5. The flag's one implementation: every return goes through HybridBattery.daisyChain.
    val implementations = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        if (flag.definingClass !in classDef.interfaces) return@classDefForEach
        classDef.methods.filter {
            it.name == flag.name && it.parameterTypes.isEmpty() && it.returnType == "Z" && it.implementation != null &&
                !AccessFlags.STATIC.isSet(it.accessFlags)
        }.forEach { implementations += classDef to it }
    }
    val (classDef, getter) = implementations.singleOrNull()
        ?: throw PatchException("Expected one implementation of ${flag.definingClass}->${flag.name}, found ${implementations.size}")
    val returns = getter.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN }
    if (returns.isEmpty()) throw PatchException("No return in $getter")
    val method = mutable(classDef, getter)
    returns.reversed().forEach { (at, instruction) ->
        val register = (instruction as OneRegisterInstruction).registerA
        method.addInstructionsAtControlFlowLabel(
            at,
            """
                invoke-static/range { v$register .. v$register }, $hybrid->daisyChain(Z)Z
                move-result v$register
            """,
        )
    }
    logger.info("Charging stops: Google's flag $getter (${returns.size} returns), from ${owner.type} and $manager")
}

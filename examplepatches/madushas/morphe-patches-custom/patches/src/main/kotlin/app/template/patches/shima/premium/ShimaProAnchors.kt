package app.template.patches.shima.premium

import app.morphe.patcher.patch.PatchException
import app.template.patches.shared.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * Structural anchors for Shima+'s 0.7.0 Pro mechanism.
 *
 * 0.7.0 centralises the entitlement: `ProStore` (obfuscated, `Li͂;` in 0.7.0) owns
 * the status int and a `StateFlow<Plan?>`; every feature gate reads
 * `ProStore.isPro()` (31 call sites in 0.7.0), and the Pro screen reads the plan
 * state. The plan enum carries `"pro_monthly"` (subs) and `"pro_unlock"` (inapp,
 * the lifetime product), and the persisted purchase lives in the `"island_pro"`
 * SharedPreferences file behind an AndroidKeyStore HMAC.
 *
 * None of the anchors below depends on an obfuscated class, field or method name:
 * they are the stable string literals the app needs for Play Billing, plus the
 * instruction shape that moves the entitlement state. A build that reshapes any
 * of it fails with a re-audit message instead of patching the wrong method.
 */
internal const val SHIMA_PRO_MONTHLY = "pro_monthly"
internal const val SHIMA_PRO_UNLOCK = "pro_unlock"
internal const val SHIMA_PRO_PREFS = "island_pro"

/** The plan enum and the field that holds the lifetime (`pro_unlock`) plan. */
internal data class ShimaPlanAnchor(
    val enumType: String,
    val lifetimeField: String,
)

/**
 * Everything the Pro unlock needs from the 0.7.0 state store.
 *
 * Instruction indices are recorded against the unmodified method; the patch
 * applies the higher index first so an insertion never shifts a pending one.
 */
internal data class ShimaProStoreAnchor(
    val storeType: String,
    val constructor: Method,
    val updateMethod: Method,
    val statusField: String,
    val planStateField: String,
    val constructorStatusIndex: Int,
    val constructorStatusRegister: Int,
    val constructorPlanFactoryIndex: Int,
    val constructorPlanFactoryRegister: Int,
    val updateStatusIndex: Int,
    val updateStatusRegister: Int,
    val updatePlanIndex: Int,
    val updatePlanRegister: Int,
)

private fun Method.instructions(): List<Instruction> =
    implementation?.instructions?.toList().orEmpty()

private fun Instruction.registers(): List<Int> = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction ->
        listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> emptyList()
}

private val IGET_OPS = setOf(
    Opcode.IGET, Opcode.IGET_OBJECT, Opcode.IGET_BOOLEAN, Opcode.IGET_BYTE,
    Opcode.IGET_CHAR, Opcode.IGET_SHORT, Opcode.IGET_WIDE,
)

private fun ClassDef.referencesType(type: String): Boolean =
    methods.any { method ->
        method.instructions().any { instruction ->
            when (val reference = (instruction as? ReferenceInstruction)?.reference) {
                is TypeReference -> reference.type == type
                is MethodReference -> reference.definingClass == type
                is FieldReference -> reference.definingClass == type
                else -> false
            }
        }
    }

private fun Method.hasString(value: String): Boolean =
    instructions().any { it.getReference<StringReference>()?.string == value }

/**
 * Finds the Pro plan enum from the two Play product-id literals and returns the
 * static field assigned to the lifetime product.
 *
 * Returns null when the build has no `"pro_monthly"`/`"pro_unlock"` pair at all
 * (0.5.1 had a single lifetime product), so the caller can fall back to the
 * legacy membership scan.
 */
internal fun resolveShimaPlanAnchor(classes: Iterable<ClassDef>): ShimaPlanAnchor? {
    val matches = classes.filter { classDef ->
        val clinit = classDef.methods.firstOrNull { it.name == "<clinit>" } ?: return@filter false
        clinit.hasString(SHIMA_PRO_MONTHLY) && clinit.hasString(SHIMA_PRO_UNLOCK)
    }
    if (matches.isEmpty()) return null
    if (matches.size > 1) {
        throw PatchException(
            "Shima Pro plan: ${matches.size} classes declare both product ids; expected 1. Re-audit.",
        )
    }

    val planClass = matches.single()
    val instructions = planClass.methods.first { it.name == "<clinit>" }.instructions()
    val unlockIndex = instructions.indexOfFirst {
        it.getReference<StringReference>()?.string == SHIMA_PRO_UNLOCK
    }
    if (unlockIndex < 0) {
        throw PatchException("Shima Pro plan: pro_unlock literal vanished from ${planClass.type}. Re-audit.")
    }
    val lifetimeField = instructions.drop(unlockIndex).firstNotNullOfOrNull { instruction ->
        val field = instruction.getReference<FieldReference>()
        field?.takeIf { it.definingClass == planClass.type && it.type == planClass.type }?.name
    } ?: throw PatchException(
        "Shima Pro plan: no static plan field is assigned after pro_unlock in ${planClass.type} <clinit>. Re-audit.",
    )
    return ShimaPlanAnchor(planClass.type, lifetimeField)
}

/**
 * Finds the SharedPreferences-backed purchase store: the class whose
 * `(Context, int)` constructor contains the `"island_pro"` file name.
 *
 * This is a class-level anchor only; it is never patched directly.
 */
internal fun resolveShimaPrefsStore(classes: Iterable<ClassDef>): String {
    val matches = classes.filter { classDef ->
        classDef.methods.any { method ->
            method.name == "<init>" &&
                method.parameterTypes == listOf("Landroid/content/Context;", "I") &&
                method.hasString(SHIMA_PRO_PREFS)
        }
    }
    if (matches.size != 1) {
        throw PatchException(
            "Shima Pro store: ${matches.size} classes hold the island_pro preferences; expected 1. Re-audit.",
        )
    }
    return matches.single().type
}

private fun constructsPrefsStore(classDef: ClassDef, prefsStoreType: String): Boolean =
    classDef.methods.any { method ->
        val instructions = method.instructions()
        instructions.indices.any { index ->
            val newInstance = instructions[index]
            newInstance.opcode == Opcode.NEW_INSTANCE &&
                (newInstance as? ReferenceInstruction)?.reference?.toString() == prefsStoreType &&
                instructions.subList(index + 1, minOf(index + 10, instructions.size)).any { next ->
                    val called = next.getReference<MethodReference>()
                    called != null &&
                        called.definingClass == prefsStoreType &&
                        called.name == "<init>" &&
                        called.parameterTypes == listOf("Landroid/content/Context;", "I")
                }
        }
    }

/**
 * Resolves the 0.7.0 Pro state store and the four edit points used by the
 * unlock. Throws [PatchException] when any anchor is missing or ambiguous.
 */
internal fun resolveShimaProStoreAnchor(
    classes: Iterable<ClassDef>,
    plan: ShimaPlanAnchor,
): ShimaProStoreAnchor {
    val prefsStoreType = resolveShimaPrefsStore(classes)

    val candidates = classes.filter { classDef ->
        val constructor = classDef.methods.any {
            it.name == "<init>" && it.parameterTypes == listOf("Landroid/content/Context;") && it.returnType == "V"
        }
        val boolGetter = classDef.methods.any {
            it.name != "<init>" && it.name != "<clinit>" &&
                it.parameterTypes.isEmpty() && it.returnType == "Z"
        }
        val updater = classDef.methods.any {
            it.name != "<init>" && it.name != "<clinit>" &&
                it.parameterTypes == listOf("I") && it.returnType == "V"
        }
        constructor && boolGetter && updater &&
            constructsPrefsStore(classDef, prefsStoreType) && classDef.referencesType(plan.enumType)
    }
    if (candidates.size != 1) {
        throw PatchException(
            "Shima Pro store: ${candidates.size} classes construct the island_pro store with a " +
                "boolean getter and an (I)V updater; expected 1. Re-audit.",
        )
    }
    val store = candidates.single()

    val constructor = store.methods.first {
        it.name == "<init>" && it.parameterTypes == listOf("Landroid/content/Context;")
    }
    val updateMethod = store.methods.first {
        it.name != "<init>" && it.name != "<clinit>" &&
            it.parameterTypes == listOf("I") && it.returnType == "V"
    }

    // ── (I)V updater: status field, plan state field and their write points ──
    val updateInstructions = updateMethod.instructions()
    val statusWrites = updateInstructions.mapIndexedNotNull { index, instruction ->
        val field = instruction.getReference<FieldReference>() ?: return@mapIndexedNotNull null
        if (instruction.opcode == Opcode.IPUT && field.definingClass == store.type && field.type == "I") {
            index to field.name
        } else {
            null
        }
    }
    if (statusWrites.map { it.second }.distinct().size != 1 || statusWrites.size != 1) {
        throw PatchException(
            "Shima Pro store: ${statusWrites.size} int writes in ${store.type} updater; expected exactly 1. Re-audit.",
        )
    }
    val (updateStatusIndex, statusField) = statusWrites.single()
    val updateStatusRegister = (updateInstructions[updateStatusIndex] as? TwoRegisterInstruction)
        ?.registerA
        ?: throw PatchException("Shima Pro store: status write is not a two-register iput. Re-audit.")

    // A register may load another state field between the plan-state load and its
    // setter (0.7.0 reloads the preferences-store field on the purchase branch), so
    // keep every field ever loaded into a register, not just the most recent one.
    val stateRegisters = HashMap<Int, String>()
    val planSetters = ArrayList<Triple<Int, Int, String>>()
    updateInstructions.forEachIndexed { index, instruction ->
        val field = instruction.getReference<FieldReference>()
        if (instruction.opcode in IGET_OPS && field?.definingClass == store.type) {
            stateRegisters[(instruction as OneRegisterInstruction).registerA] = field.name
        }
        val called = instruction.getReference<MethodReference>() ?: return@forEachIndexed
        if (instruction.opcode !in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE) || called.parameterTypes.size != 1) {
            return@forEachIndexed
        }
        val registers = instruction.registers()
        val stateField = stateRegisters[registers.firstOrNull() ?: -1] ?: return@forEachIndexed
        planSetters.add(Triple(index, registers.getOrNull(1) ?: -1, stateField))
    }
    if (planSetters.size != 1 || planSetters.single().second < 0) {
        throw PatchException(
            "Shima Pro store: ${planSetters.size} plan-state setters in ${store.type} updater; expected 1. Re-audit.",
        )
    }
    val (updatePlanIndex, updatePlanRegister, planStateField) = planSetters.single()

    // ── constructor: force status 0 and the lifetime plan ──
    val constructorInstructions = constructor.instructions()
    val constructorStatusWrites = constructorInstructions.mapIndexedNotNull { index, instruction ->
        val field = instruction.getReference<FieldReference>() ?: return@mapIndexedNotNull null
        if (instruction.opcode == Opcode.IPUT && field.definingClass == store.type &&
            field.name == statusField && field.type == "I"
        ) {
            index
        } else {
            null
        }
    }
    if (constructorStatusWrites.size != 1) {
        throw PatchException(
            "Shima Pro store: ${constructorStatusWrites.size} status writes in the constructor; expected 1. Re-audit.",
        )
    }
    val constructorStatusIndex = constructorStatusWrites.single()
    val constructorStatusRegister = (constructorInstructions[constructorStatusIndex]
        as? TwoRegisterInstruction)?.registerA
        ?: throw PatchException("Shima Pro store: constructor status write is not a two-register iput. Re-audit.")

    val planStateWrites = constructorInstructions.mapIndexedNotNull { index, instruction ->
        val field = instruction.getReference<FieldReference>() ?: return@mapIndexedNotNull null
        if (instruction.opcode == Opcode.IPUT_OBJECT && field.definingClass == store.type &&
            field.name == planStateField
        ) {
            index to (instruction as OneRegisterInstruction).registerA
        } else {
            null
        }
    }
    if (planStateWrites.size != 1) {
        throw PatchException(
            "Shima Pro store: ${planStateWrites.size} plan-state writes in the constructor; expected 1. Re-audit.",
        )
    }
    val (planStateIp, planStateRegister) = planStateWrites.single()
    val moveResultIndex = (planStateIp - 1 downTo maxOf(0, planStateIp - 4)).firstOrNull { index ->
        constructorInstructions[index].opcode == Opcode.MOVE_RESULT_OBJECT &&
            (constructorInstructions[index] as OneRegisterInstruction).registerA == planStateRegister
    } ?: throw PatchException(
        "Shima Pro store: plan-state write has no matching move-result-object. Re-audit.",
    )
    val planFactoryIndex = (moveResultIndex - 1 downTo maxOf(0, moveResultIndex - 4)).firstOrNull { index ->
        constructorInstructions[index].opcode == Opcode.INVOKE_STATIC &&
            constructorInstructions[index].registers().size == 1
    } ?: throw PatchException(
        "Shima Pro store: plan-state factory call not found before the move-result. Re-audit.",
    )
    val planFactoryRegister = constructorInstructions[planFactoryIndex].registers().single()

    return ShimaProStoreAnchor(
        storeType = store.type,
        constructor = constructor,
        updateMethod = updateMethod,
        statusField = statusField,
        planStateField = planStateField,
        constructorStatusIndex = constructorStatusIndex,
        constructorStatusRegister = constructorStatusRegister,
        constructorPlanFactoryIndex = planFactoryIndex,
        constructorPlanFactoryRegister = planFactoryRegister,
        updateStatusIndex = updateStatusIndex,
        updateStatusRegister = updateStatusRegister,
        updatePlanIndex = updatePlanIndex,
        updatePlanRegister = updatePlanRegister,
    )
}

package app.morphe.patches.moovit

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import com.android.tools.smali.dexlib2.AccessFlags
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import app.morphe.patches.shared.Constants.COMPATIBILITY_MOOVIT
import app.morphe.patches.shared.sharedExtensionPatch

private val updateProducts = Fingerprint(
    name = "invokeSuspend",
    strings = listOf(string("SubscriptionBridgeImpl"), string("Subscription state changed: productIds=%s.")),
)

private val initialProducts = Fingerprint(
    name = "<init>",
    strings = listOf(string("subscribed_skus"), string("Observing the entitlements stream to persist subscribed_skus.")),
)

private fun MutableMethod.applyLocalProducts(resultIndex: Int) {
    val result = implementation!!.instructions[resultIndex]
    check(result.opcode == Opcode.MOVE_RESULT_OBJECT)
    val products = (result as OneRegisterInstruction).registerA
    addInstructions(resultIndex + 1, """
        invoke-static/range {v$products .. v$products}, Lapp/morphe/extension/Subscription;->withAdFree(Ljava/util/Set;)Ljava/util/Set;
        move-result-object v$products
    """.trimIndent())
}

// The live stream and the one-shot read both derive the same Boolean from
// Entitlements.entitlements. Resolve the model by its toString, not its R8 name.
private val entitlementModel = Fingerprint(
    name = "toString",
    strings = listOf(string("Entitlements(entitlements=")),
)

private const val EMPTY = "Ljava/util/Collection;->isEmpty()Z"

private fun Method.stateRead(model: String): Int? {
    val code = implementation?.instructions?.toList() ?: return null
    return code.indices.singleOrNull { i ->
        val field = (code[i] as? ReferenceInstruction)?.reference as? FieldReference
        field?.definingClass == model && field.type == "Ljava/util/List;" &&
            (code.getOrNull(i + 1) as? ReferenceInstruction)?.reference.toString() == EMPTY &&
            code.getOrNull(i + 2)?.opcode == Opcode.MOVE_RESULT &&
            code.getOrNull(i + 3)?.opcode == Opcode.XOR_INT_2ADDR
    }?.plus(1)
}

private fun stateReader(model: String, parameterCount: Int) = Fingerprint(
    returnType = "Ljava/lang/Object;",
    custom = { method, _ ->
        method.parameterTypes.size == parameterCount &&
            (parameterCount != 2 || method.name == "emit") && method.stateRead(model) != null
    },
)

private val plusTab = Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf(string("my_moovit_plus")),
    custom = { method, _ ->
        method.parameterTypes.size == 5 && method.parameterTypes.first().toString() == "Ljava/util/List;"
    },
)

// Keep each caller's original branch and coroutine resume handling. Only the
// subscription predicate changes, never the contents of the owned plans list.
private fun MutableMethod.useLocalState(index: Int) {
    val code = implementation!!.instructions
    val call = code[index]
    check((call as ReferenceInstruction).reference.toString() == EMPTY)
    check(code[index + 1].opcode == Opcode.MOVE_RESULT && code[index + 2].opcode in setOf(Opcode.XOR_INT_2ADDR, Opcode.XOR_INT_LIT8))
    val receiver = when (call) {
        is FiveRegisterInstruction -> call.registerC
        is RegisterRangeInstruction -> call.startRegister
        else -> throw PatchException("Unexpected subscription predicate instruction")
    }
    replaceInstruction(index,
        "invoke-static/range {v$receiver .. v$receiver}, Lapp/morphe/extension/Subscription;->isInactive(Ljava/util/Collection;)Z")
}

private fun MutableMethod.useSingleSubscriptionCheck() {
    val index = implementation!!.instructions.withIndex().single { (_, instruction) ->
        (instruction as? ReferenceInstruction)?.reference.toString() == EMPTY
    }.index
    useLocalState(index)
}

private val subscriptionStateFingerprint = Fingerprint(
    classFingerprint = Fingerprint(
        strings = listOf(string("subscribed_skus", StringComparisonType.EQUALS)),
    ),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

// Port of the local state changes from vi11ain's original SubscriptionPatch.
val moovitSubscriptionPatch = patch(
    name = "Unlock Moovit+",
    description = "Uses the same local subscription state for startup, live updates, one-time checks and the Moovit+ tab. Does not grant server-side access.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MOOVIT)
    dependsOn(sharedExtensionPatch)

    execute {
        subscriptionStateFingerprint.method.useSingleSubscriptionCheck()
        val update = updateProducts.method
        val code = update.implementation!!.instructions
        // Locate the product set before it is compared with the persisted subscription.
        val buildSet = code.indices.singleOrNull { i ->
            val ref = (code[i] as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == "Lkotlin/collections/CollectionsKt;" &&
                ref.returnType == "Ljava/util/Set;" && ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/Iterable;") &&
                code.getOrNull(i + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
                (code.getOrNull(i + 2) as? ReferenceInstruction)?.reference.toString()
                    .endsWith("(Landroid/content/SharedPreferences;)Ljava/util/Set;")
        } ?: throw PatchException("Expected a unique subscription product set before the preferences read")
        update.applyLocalProducts(buildSet + 1)

        // Seed the observable used by the Ad Free menu before the first refresh.
        // Only transform the value in memory here. The normal update still owns cache writes.
        val initial = initialProducts.method
        val initCode = initial.implementation!!.instructions
        val read = initCode.indices.singleOrNull { i ->
            (initCode[i] as? ReferenceInstruction)?.reference.toString()
                .endsWith("(Landroid/content/SharedPreferences;)Ljava/util/Set;")
        } ?: throw PatchException("Expected one initial subscription preference read")
        initial.applyLocalProducts(read + 1)

        val model = entitlementModel.method.definingClass
        for (arity in 1..2) {
            val reader = stateReader(model, arity).method
            reader.useLocalState(checkNotNull(reader.stateRead(model)))
        }

        plusTab.method.useSingleSubscriptionCheck()
    }
}

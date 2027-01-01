package app.prism.integration.twitter.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.checkCast
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField

internal const val SAVED_POSTS = "Lapp/prism/integration/twitter/api/PrismSavedPosts;"
private const val STRING = "Ljava/lang/String;"
private const val BOOLEAN = "Ljava/lang/Boolean;"
private const val RUNTIME = "Landroidx/compose/runtime/"

/** Capture the state in the icon lambda before NewX hands it to Compose. */
internal fun bindPrismSavedState(iconClass: String, postId: FieldReference, wrapper: MethodReference): FieldReference {
    val producer = Fingerprint(
        name = "invoke",
        isStatic = false,
        parameters = List(4) { OBJECT },
        returnType = OBJECT,
        filters = listOf(
            checkCast(postId.definingClass),
            opcode(Opcode.NEW_INSTANCE, MatchAfterWithin(72)),
            methodCall(
                definingClass = iconClass,
                name = "<init>",
                parameters = listOf("Landroidx/compose/foundation/layout/", "Landroidx/compose/ui/unit/", "B"),
                opcode = Opcode.INVOKE_DIRECT,
                location = MatchAfterImmediately(),
            ),
            methodCall(
                definingClass = "${RUNTIME}internal/",
                parameters = listOf("I", "Lkotlin/Function;", COMPOSER),
                returnType = "${RUNTIME}internal/",
                opcode = Opcode.INVOKE_STATIC,
                location = MatchAfterWithin(4),
            ),
            opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
            methodCall(wrapper, MatchAfterWithin(6)),
        ),
    ).matchAllOrNull()?.singleOrNull()
        ?: throw PatchException("Expected one NewX inline icon lambda created for the same post as its action")

    val (postCast, allocation, constructor, composeLambda, lambdaResult) = producer.instructionMatches
    val call = producer.instructionMatches.last()
    if (call.instruction.opcode != Opcode.INVOKE_STATIC_RANGE) {
        throw PatchException("Expected the NewX inline icon lambda to pass its arguments in a register range")
    }
    val postRegister = call.getInstruction<RegisterRangeInstruction>().startRegister
    val iconRegister = allocation.getInstruction<OneRegisterInstruction>().registerA
    val overwritesPost = producer.originalMethod.instructions.withIndex().any { (index, instruction) ->
        if (index <= postCast.index || index >= call.index || !instruction.opcode.setsRegister()) return@any false
        val destination = (instruction as? OneRegisterInstruction)?.registerA ?: return@any false
        destination == postRegister || (instruction.opcode.setsWideRegister() && destination + 1 == postRegister)
    }
    if (postCast.getInstruction<OneRegisterInstruction>().registerA != postRegister || overwritesPost ||
        allocation.instruction.getReference<TypeReference>()?.type != iconClass ||
        constructor.getInstruction<FiveRegisterInstruction>().registerC != iconRegister ||
        composeLambda.getInstruction<FiveRegisterInstruction>().registerD != iconRegister ||
        lambdaResult.getInstruction<OneRegisterInstruction>().registerA != postRegister + 3
    ) {
        throw PatchException("NewX inline icon lambda does not use the verified post and renderer")
    }

    bindSnapshotState()
    val owner = mutableClassDefBy(iconClass)
    val field = ImmutableField(iconClass, "prismSavedState", OBJECT,
        AccessFlags.PUBLIC.value or AccessFlags.SYNTHETIC.value, null, emptySet(), emptySet()).toMutable()
    owner.fields.add(field)
    producer.method.addInstructions(
        constructor.index + 1,
        """
            iget-object t0, v$postRegister, $postId
            invoke-static {t0}, Ljava/lang/String;->valueOf($OBJECT)$STRING
            move-result-object t0
            invoke-static {t0}, $SAVED_POSTS->stateFor($STRING)$OBJECT
            move-result-object t0
            iput-object t0, v$iconRegister, $field
        """,
    )
    return field
}

internal fun bindSnapshotState() {
    val factory = Fingerprint(
        definingClass = RUNTIME,
        isStatic = true,
        parameters = listOf(OBJECT, COMPOSER),
        returnType = RUNTIME,
        filters = listOf(
            methodCall(parameters = listOf(OBJECT), returnType = RUNTIME, opcode = Opcode.INVOKE_STATIC),
            opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately()),
            methodCall(
                definingClass = RUNTIME,
                name = "setValue",
                parameters = listOf(OBJECT),
                returnType = "V",
                opcode = Opcode.INVOKE_INTERFACE,
                location = MatchAfterWithin(4),
            ),
        ),
    ).matchAllOrNull()?.singleOrNull()?.instructionMatches?.first()?.methodReference
        ?: throw PatchException("Expected one NewX Compose snapshot-state factory in rememberUpdatedState")
    val type = factory.returnType
    val state = classDefByOrNull(type) ?: throw PatchException("NewX Compose snapshot state class is missing")
    val getter = state.methods.singleOrNull {
        it.name == "getValue" && it.parameterTypes.isEmpty() && it.returnType == OBJECT &&
            AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: throw PatchException("NewX Compose snapshot state does not expose getValue")
    val setter = state.methods.singleOrNull {
        it.name == "setValue" && it.parameterTypes.map(CharSequence::toString) == listOf(OBJECT) &&
            it.returnType == "V" && AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: throw PatchException("NewX Compose snapshot state does not expose setValue")

    bindStateMethod("newState", listOf("Z"), OBJECT, """
        invoke-static {p0}, $BOOLEAN->valueOf(Z)$BOOLEAN
        move-result-object p0
        invoke-static {p0}, $factory
        move-result-object p0
        return-object p0
    """)
    bindStateMethod("readState", listOf(OBJECT), "Z", """
        check-cast p0, $type
        invoke-virtual {p0}, $getter
        move-result-object p0
        check-cast p0, $BOOLEAN
        invoke-virtual {p0}, $BOOLEAN->booleanValue()Z
        move-result p0
        return p0
    """)
    bindStateMethod("writeState", listOf(OBJECT, "Z"), "V", """
        check-cast p0, $type
        invoke-static {p1}, $BOOLEAN->valueOf(Z)$BOOLEAN
        move-result-object p1
        invoke-virtual {p0, p1}, $setter
        return-void
    """)
}

private fun bindStateMethod(name: String, parameters: List<String>, result: String, code: String) {
    val method = mutableClassDefBy(SAVED_POSTS).methods.singleOrNull {
        it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters && it.returnType == result
    } ?: throw PatchException("The Prism bundle is missing the $name snapshot-state bridge")
    val oldSize = method.instructions.size
    method.addInstructions(0, code)
    method.removeInstructions(method.instructions.size - oldSize, oldSize)
}

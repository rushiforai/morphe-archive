package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.tweakbox.patches.shared.body
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val READ_ONLY = "Lapp/tweakbox/extension/reddit/ReadOnlyCommunities;->readOnly(Ljava/lang/Object;)Z"
private const val SUBSCRIPTION_STATE = "Lcom/reddit/subscriptions/state/SubscriptionViewModel\$viewState\$1\$1\$1;"
private const val JOIN_BUTTON_STATE = "Lcom/reddit/subscriptions/JoinButtonState;"

/** The community header state's toString; its label order names the Join visibility flag without obfuscated names. */
private object HeaderStateToStringFingerprint : Fingerprint(
    name = "toString",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
    strings = listOf("SubredditHeaderState(displayName=", ", showJoinButton="),
)

/** The decision lambda behind every Join button outside the community header (post detail and feed cards). */
private object JoinButtonStateFingerprint : Fingerprint(
    definingClass = SUBSCRIPTION_STATE,
    name = "invokeSuspend",
    filters = listOf(
        methodCall(definingClass = "Lkotlin/jvm/internal/Intrinsics;", name = "areEqual"),
        opcode(Opcode.MOVE_RESULT),
        opcode(Opcode.IF_EQZ),
        opcode(Opcode.NEW_INSTANCE),
        fieldAccess(definingClass = JOIN_BUTTON_STATE, name = "GONE"),
    ),
)

/**
 * Hides Reddit's Join button for communities shown read-only from the archive. Reddit draws no button when its own
 * state says so, so the hooks feed that state: the community header's showJoinButton flag, and the "promoted" branch
 * of the shared join-button decision, which already resolves to the hidden state.
 */
internal fun installReadOnlyJoin() {
    hookHeader()
    hookJoinButtonState()
}

private fun hookHeader() {
    val toString = HeaderStateToStringFingerprint.match()
    val header = toString.classDef.type
    val label = toString.method.instructions.toList()
    val labelIndex = label.indexOfFirst {
        it.opcode == Opcode.CONST_STRING &&
            ((it as ReferenceInstruction).reference as StringReference).string == ", showJoinButton="
    }
    check(labelIndex >= 0) { "No showJoinButton label in $header toString" }
    val showJoin = label.drop(labelIndex).first { it.opcode == Opcode.IGET_BOOLEAN }
        .let { (it as ReferenceInstruction).reference as FieldReference }
    check(showJoin.definingClass == header) { "showJoinButton is not a field of $header" }

    val constructor = Fingerprint(
        definingClass = header,
        name = "<init>",
        filters = listOf(fieldAccess(definingClass = header, name = showJoin.name, opcode = Opcode.IPUT_BOOLEAN)),
    ).match().method
    val types = constructor.parameterTypes.map { it.toString() }
    // Parameters sit in the last registers; p0 is this. The state's first strings are displayName, displayNamePrefixed,
    // kindWithId (the t5_ id) in constructor order, stored by the first iput of each parameter register.
    val firstParameter = constructor.body.registerCount - (1 + types.size)
    fun stored(parameter: Int): FieldReference {
        val register = firstParameter + 1 + parameter
        check(types[parameter] == "Ljava/lang/String;") { "Unexpected header constructor shape in $header" }
        return constructor.instructions.first {
            it.opcode == Opcode.IPUT_OBJECT && (it as TwoRegisterInstruction).registerA == register &&
                it.registerB == firstParameter
        }.let { (it as ReferenceInstruction).reference as FieldReference }
    }
    val displayName = stored(0)
    val kindWithId = stored(2)

    // Every copy() ends in this constructor. At each return the parameters are spent, so p1 and p2 are free scratch.
    // showJoinButton = showJoinButton && !(readOnly(kindWithId) || readOnly(displayName)), without any branch.
    val returns = constructor.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
    check(returns.isNotEmpty()) { "No return in $header constructor" }
    returns.map { it.index }.sortedDescending().forEach { index ->
        constructor.addInstructions(
            index,
            """
                iget-object p1, p0, $kindWithId
                invoke-static {p1}, $READ_ONLY
                move-result p1
                iget-object p2, p0, $displayName
                invoke-static {p2}, $READ_ONLY
                move-result p2
                or-int/2addr p1, p2
                xor-int/lit8 p1, p1, 0x1
                iget-boolean p2, p0, $showJoin
                and-int/2addr p2, p1
                iput-boolean p2, p0, $showJoin
            """.trimIndent(),
        )
    }
}

private fun hookJoinButtonState() {
    val match = JoinButtonStateFingerprint.match()
    val method = match.method
    val areEqual = match.instructionMatches[0].index
    val moveResult = match.instructionMatches[1].index
    val result = (method.instructions.toList()[moveResult] as OneRegisterInstruction).registerA
    val instructions = method.instructions.toList()

    // The subscribable's subreddit id is wrapped for the state map lookup (new-instance, <init>(String), Map.get);
    // the id is then copied to a high register that stays live until the promoted check.
    val lookup = (areEqual downTo 0).first {
        val reference = (instructions[it] as? ReferenceInstruction)?.reference as? MethodReference
        instructions[it].opcode == Opcode.INVOKE_INTERFACE && reference?.definingClass == "Ljava/util/Map;" &&
            reference.name == "get"
    }
    val wrap = (lookup downTo 0).first {
        val reference = (instructions[it] as? ReferenceInstruction)?.reference as? MethodReference
        instructions[it].opcode == Opcode.INVOKE_DIRECT && reference?.name == "<init>" &&
            reference.parameterTypes == listOf("Ljava/lang/String;")
    }
    val source = (instructions[wrap] as FiveRegisterInstruction).registerD
    val copy = (lookup..areEqual).first {
        instructions[it].opcode == Opcode.MOVE_OBJECT_FROM16 && (instructions[it] as TwoRegisterInstruction).registerB == source
    }
    val id = (instructions[copy] as TwoRegisterInstruction).registerA
    check((copy + 1 until areEqual).none { i ->
        val instruction = instructions[i]
        instruction.opcode.setsRegister() && instruction is OneRegisterInstruction && instruction.registerA == id
    }) { "Subreddit id register is overwritten before the promoted check in $method" }

    // Reddit hides the button when the post is promoted; a read-only community takes the same branch. The inserted
    // code sits after move-result, before the branch, and leaves every other register untouched.
    method.addInstructions(
        moveResult + 1,
        """
            if-nez v$result, :tweakbox_join_decided
            invoke-static/range {v$id .. v$id}, $READ_ONLY
            move-result v$result
            :tweakbox_join_decided
            nop
        """.trimIndent(),
    )
}

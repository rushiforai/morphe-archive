package app.aqua.patches.messenger

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal object MessengerMainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/messenger/neue/MainActivity;",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("MainActivity_onCreate_end"),
    ),
)

internal object MessengerMePreferenceOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/messaging/settings/mesettings/surface/MessengerMePreferenceActivity;",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(name = "setContentView", parameters = listOf("I")),
        string("toolbarContainer"),
        string("containerLayout"),
    ),
)

/** Ensures MessengerEnv.init(activity) is invoked early in MainActivity onCreate. */
internal fun ensureMessengerEnvInit() {
    check(MessengerMainActivityOnCreateFingerprint.matchAll(1..1).size == 1)
    val method = MessengerMainActivityOnCreateFingerprint.method
    val callSig = "$MESSENGER_ENV->init(Landroid/content/Context;)V"
    if (method.implementation!!.instructions.any {
            (it as? ReferenceInstruction)?.reference?.toString() == callSig
        }
    ) return
    val superIdx = method.implementation!!.instructions.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
    val insertIdx = if (superIdx >= 0) superIdx + 1 else 0
    method.addInstructions(
        insertIdx,
        "invoke-static {p0}, $callSig",
    )
}

/** Attaches the single Aqua Settings entry card inside MessengerMePreferenceActivity. */
internal fun attachMessengerSettings(methodName: String) {
    ensureMessengerEnvInit()
    check(MessengerMePreferenceOnCreateFingerprint.matchAll(1..1).size == 1)
    val onCreate = MessengerMePreferenceOnCreateFingerprint.method
    val callSig = "$MESSENGER_SETTINGS->$methodName(Landroid/app/Activity;Landroid/view/ViewGroup;)V"
    if (onCreate.implementation!!.instructions.any {
            (it as? ReferenceInstruction)?.reference?.toString() == callSig
        }
    ) return

    val insns = onCreate.implementation!!.instructions.toList()
    // Find the CustomLinearLayout field stored right before "containerLayout" null-check.
    val containerPutIdx = insns.indexOfFirst { insn ->
        insn.opcode == Opcode.IPUT_OBJECT &&
            ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.type ==
            "Lcom/facebook/widget/CustomLinearLayout;"
    }
    check(containerPutIdx >= 0) { "Could not locate CustomLinearLayout field in MessengerMePreferenceActivity" }
    val containerField = ((insns[containerPutIdx] as ReferenceInstruction).reference as FieldReference)
    val containerReg = (insns[containerPutIdx] as TwoRegisterInstruction).registerA

    // Insert right after the containerLayout null-check branch (or right before every return-void).
    val returnIndices = insns.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_VOID }
        .map { it.index }
    check(returnIndices.isNotEmpty()) { "No return-void in MessengerMePreferenceActivity" }

    // Safe register: use v0 (local registers count is 8, p0 is v8) to load container field before return-void.
    val invokeReg = if (containerReg < 16) 0 else 0
    returnIndices.asReversed().forEach { retIdx ->
        onCreate.addInstructions(
            retIdx,
            """
                iget-object v$invokeReg, p0, $containerField
                invoke-static {p0, v$invokeReg}, $callSig
            """.trimIndent(),
        )
    }
}

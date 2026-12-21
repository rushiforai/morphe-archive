package app.template.patches.mydialog


import app.template.patches.shared.patchLog
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.ensureRegisters
import app.template.patches.shared.findFreeRegister
import com.android.tools.smali.dexlib2.Opcode

internal const val HOOKS = "Lapp/template/extension/mydialog/MyDialogHooks;"

/**
 * Inserts a runtime boolean gate at the start of [method]. When [hook] answers true the
 * [returnBlock] runs; otherwise execution falls through to the original body. The helper
 * intentionally uses a fresh label name so unrelated gates in one method do not collide.
 *
 * The gate result lives in a register proven free by liveness analysis
 * ([findFreeRegister]) — never a hard-coded v0 (live-register clobber trips ART
 * verifier merges) and never an ensureRegisters bump (that shifts parameter slots
 * for instance methods). When no register can be proven free the gate fails open:
 * the body is left exactly as stock (the feature becomes unavailable rather than
 * the app broken). A clearBody wipe is NOT a safe fallback here — several gated
 * methods return values (`callSdkInternal` is String), so a void no-op would be
 * a verifier error, and a wiped body could never honour the switch again.
 */
internal fun MutableMethod.insertBooleanGate(hook: String, returnBlock: String) {
    val resultRegister = runCatching {
        findFreeRegister(0)
    }.getOrElse {
        patchLog("[MyDialog] no provably-free register for gate $hook in $this — leaving body stock")
        return
    }
    addInstructions(
        0,
        """
        invoke-static {}, $hook
        move-result v$resultRegister
        if-eqz v$resultRegister, :morphe_gate_continue
        $returnBlock
        :morphe_gate_continue
        """.trimIndent(),
    )
}

/** Marks a MyDialog feature as installed for the native settings page. */
internal fun markMyDialogStatus(key: String) {
    val status = mutableClassDefByOrNull(
        "Lapp/template/extension/mydialog/MyDialogSettingsStatus;",
    ) ?: throw PatchException("MyDialog settings status class is missing")
    val clinit = status.methods.singleOrNull {
        it.name == "<clinit>" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: throw PatchException("MyDialog settings status <clinit> is missing")

    clinit.insertStatusEnable(key)
}

/**
 * Stamps one installed-feature key into MyDialogSettingsStatus. The stamp must be
 * REACHABLE — a <clinit> ends in return-void, so appending at the end lands in
 * dead code and every switch would render permanently disabled. The call is
 * inserted immediately before the trailing return instead.
 */
internal fun MutableMethod.insertStatusEnable(key: String) {
    val returnIndex = implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    val insertAt = if (returnIndex >= 0) returnIndex else implementation!!.instructions.count()

    val resultRegister = runCatching {
        findFreeRegister(insertAt)
    }.getOrElse {
        // No provably-free register: grow the frame by one local. <clinit> is
        // static with no parameters, so a registerCount bump cannot shift pN
        // references (that trap only exists for instance methods).
        ensureRegisters(implementation!!.registerCount + 1)
        implementation!!.registerCount - 1
    }

    addInstructions(
        insertAt,
        """
        const-string v$resultRegister, "$key"
        invoke-static { v$resultRegister }, Lapp/template/extension/mydialog/MyDialogSettingsStatus;->enable(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

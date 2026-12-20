package app.patches.crex

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private fun unlockFanCode() {
    val trialEnd = FanCodeTrialEnd.match().method
    val listenerCall = trialEnd.instructions
        .withIndex()
        .firstOrNull { (_, instruction) ->
            instruction.opcode == Opcode.INVOKE_INTERFACE &&
                ((instruction as ReferenceInstruction).reference as? MethodReference)
                    ?.definingClass == "Lcom/fancode/livestream/controls/IFreeTrialListener;"
        }
        ?: throw PatchException("CREX: FanCode trial listener call was not found.")
    trialEnd.addInstructions(listenerCall.index, "return-void")

    val guard = FanCodeTrialGuard.match()
    val instructions = guard.method.instructions.toList()
    val availabilityRead = instructions.withIndex().firstOrNull { (index, instruction) ->
        instruction.opcode == Opcode.IGET_OBJECT &&
            ((instruction as ReferenceInstruction).reference as? FieldReference)?.type == "Ljava/lang/Boolean;" &&
            instructions.getOrNull(index + 1)?.let { next ->
                next.opcode == Opcode.SGET_OBJECT &&
                    ((next as ReferenceInstruction).reference as? FieldReference)?.let {
                        it.definingClass == "Ljava/lang/Boolean;" && it.name == "TRUE"
                    } == true
            } == true
    } ?: throw PatchException("CREX: FanCode trial availability check was not found.")
    val availability = (availabilityRead.value as TwoRegisterInstruction).registerA
    guard.method.addInstructions(availabilityRead.index + 1, "const/4 v$availability, 0x0")

    val uid = FanCodeTrialUid.match()
    val uidInstructions = uid.method.instructions.toList()
    val uidKey = uidInstructions.withIndex().firstOrNull { (_, instruction) ->
        instruction.opcode == Opcode.CONST_STRING &&
            ((instruction as ReferenceInstruction).reference as? StringReference)?.string == "tp-uid"
    } ?: throw PatchException("CREX: FanCode trial uid header was not found.")
    val uidHeader = uidInstructions.withIndex().firstOrNull { (index, instruction) ->
        index > uidKey.index &&
            instruction.opcode == Opcode.INVOKE_DIRECT &&
            ((instruction as ReferenceInstruction).reference as? MethodReference)?.let {
                it.definingClass == "Lcom/apollographql/apollo/api/http/HttpHeader;" &&
                    it.name == "<init>" &&
                    it.parameterTypes.map(CharSequence::toString) ==
                    listOf("Ljava/lang/String;", "Ljava/lang/String;")
            } == true
    } ?: throw PatchException("CREX: FanCode trial uid header constructor was not found.")
    val uidHeaderInvoke = uidHeader.value as? FiveRegisterInstruction
        ?: throw PatchException("CREX: FanCode trial uid header uses unexpected registers.")
    if (uidHeaderInvoke.registerCount != 3) {
        throw PatchException("CREX: FanCode trial uid header has unexpected arguments.")
    }
    val uidRegister = uidHeaderInvoke.registerE
    uid.method.addInstructions(
        uidHeader.index,
        """
            invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;
            move-result-object v$uidRegister
            invoke-virtual {v$uidRegister}, Ljava/util/UUID;->toString()Ljava/lang/String;
            move-result-object v$uidRegister
        """.trimIndent(),
    )

    FanCodeTrialStart.match().method.addInstructions(0, "return-void")

    val trialView = FanCodeTrialView.match().method
    trialView.addInstructions(
        trialView.instructions.lastIndex,
        "invoke-virtual {p0}, Landroid/view/ViewGroup;->removeAllViews()V",
    )
    FanCodeTrialOverlay.match().method.addInstructions(0, "return-void")

    val error = FanCodeError.match()
    val errorView = error.method.instructions
        .mapNotNull { instruction ->
            if (instruction.opcode != Opcode.IGET_OBJECT) return@mapNotNull null
            ((instruction as ReferenceInstruction).reference as? FieldReference)
                ?.takeIf {
                    it.definingClass == error.method.definingClass &&
                        it.type == "Lcom/fancode/livestream/container/FCLiveStreamErrorView;"
                }
        }
        .firstOrNull()
        ?: throw PatchException("CREX: FanCode stream error view was not found.")
    error.method.addInstructions(
        0,
        """
            const-string v0, "ERROR_CODE_IO_BAD_HTTP_STATUS"
            invoke-static {p3, v0}, Lkotlin/jvm/internal/Intrinsics;->areEqual(Ljava/lang/Object;Ljava/lang/Object;)Z
            move-result v0
            if-eqz v0, :unlock_fan_code_continue
            iget-object v0, p0, ${errorView.definingClass}->${errorView.name}:${errorView.type}
            invoke-virtual {v0}, Lcom/fancode/livestream/container/FCLiveStreamErrorView;->getOnButtonClicked()Lkotlin/jvm/functions/Function0;
            move-result-object v0
            invoke-interface {v0}, Lkotlin/jvm/functions/Function0;->invoke()Ljava/lang/Object;
            return-void
            :unlock_fan_code_continue
        """.trimIndent(),
    )
}

@Suppress("unused")
val unlockFanCodePatch = patch(
    name = "Unlock FanCode",
    description = "Removes the 5-minute FanCode watch limit.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY)
    execute { unlockFanCode() }
}

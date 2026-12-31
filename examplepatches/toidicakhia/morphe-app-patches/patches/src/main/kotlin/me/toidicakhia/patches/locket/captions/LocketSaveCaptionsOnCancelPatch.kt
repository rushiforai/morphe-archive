package me.toidicakhia.patches.locket.captions

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import me.toidicakhia.patches.locket.LocketCameraReviewContentFingerprint
import me.toidicakhia.patches.locket.LocketCameraReviewOwnerInitFingerprint
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketReviewCaptionInitFingerprint
import me.toidicakhia.patches.locket.LocketReviewCaptureChangedFingerprint
import me.toidicakhia.patches.locket.LocketReviewRemovedFingerprint
import me.toidicakhia.patches.locket.LocketReviewRetakeFingerprint
import me.toidicakhia.patches.locket.LocketReviewSendFingerprint
import me.toidicakhia.patches.locket.LocketSendViewModelInitFingerprint
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val MODEL = "Lr2e;"
private const val STRING = "Ljava/lang/String;"
private const val SLOT = "Lme/toidicakhia/extension/locket/captions/LocketCancelledCaption;"
private const val FIELD = "$MODEL->locketCancelledCaption:$SLOT"
private const val INIT = "$MODEL->locketInitializeReview()V"
private const val SAVE = "$MODEL->locketSaveCaption()V"
private const val CLEAR = "$MODEL->locketClearCaption()V"

val locketSaveCaptionsOnCancelPatch = patch(
    name = "Save captions on cancel",
    description = "Restores your typed caption on the next Moment when you cancel a capture.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CAPTIONS)
    extendWith("extensions/extension.mpe")

    execute {
        val (constructor, model) = LocketSendViewModelInitFingerprint.matchSingle().let { it.method to it.classDef }
        val reset = LocketReviewCaptionInitFingerprint.matchSingle().method
        val retake = LocketReviewRetakeFingerprint.matchSingle().method
        val removed = LocketReviewRemovedFingerprint.matchSingle().method
        val changed = LocketReviewCaptureChangedFingerprint.matchSingle().method
        val send = LocketReviewSendFingerprint.matchSingle().method
        val owner = LocketCameraReviewOwnerInitFingerprint.matchSingle().classDef
        val content = LocketCameraReviewContentFingerprint.matchSingle().method

        val ctorReturn = constructor.singleAnchor(Opcode.RETURN_VOID)
        val blank = reset.singleAnchor(Opcode.CONST_STRING, "")
        val caption = (reset.instructions[blank] as OneRegisterInstruction).registerA
        val retakeReset = retake.singleAnchor(Opcode.INVOKE_VIRTUAL, "$MODEL->d()V")
        val removedReset = removed.singleAnchor(Opcode.INVOKE_VIRTUAL, "$MODEL->e()V")
        val newReview = changed.singleAnchor(Opcode.INVOKE_VIRTUAL, "$MODEL->d()V")
        val sendState = send.singleAnchor(Opcode.IGET_OBJECT, "$MODEL->i:Lbwe;")
        val sendModel = (send.instructions[sendState] as TwoRegisterInstruction).registerB
        val access = content.singleAnchor(Opcode.IGET_OBJECT, "${owner.type}->g:$MODEL")
        val review = (content.instructions[access] as TwoRegisterInstruction).registerA
        // The review-model load follows collection of the capture flow in the same composition.
        val flowRead = content.instructions.subList(0, access).lastOrNull {
            (it as? ReferenceInstruction)?.reference?.toString() == "Lzs2;->w(Lzve;Lso6;)Lsea;"
        } as? FiveRegisterInstruction ?: throw PatchException("Could not locate the Locket camera composer.")
        val composer = flowRead.registerD
        if (owner.methods.any { it.name == "d" && it.parameterTypes.isEmpty() }) {
            throw PatchException("Expected the Locket review owner to inherit ViewModel.onCleared.")
        }

        model.fields.add(MutableField(ImmutableField(MODEL, "locketCancelledCaption", SLOT,
            AccessFlags.PRIVATE.value or AccessFlags.FINAL.value, null, emptySet(), emptySet())))
        constructor.addInstructions(ctorReturn, """
            new-instance v0, $SLOT
            invoke-direct {v0}, $SLOT-><init>()V
            iput-object v0, p0, $FIELD
        """)

        model.methods.add(captionMethod(MODEL, "locketSaveCaption", 3, """
            iget-object v0, p0, $MODEL->r:Ljava/util/UUID;
            if-eqz v0, :done
            iget-object v1, p0, $MODEL->t:Ljava/util/UUID;
            invoke-virtual {v0, v1}, Ljava/util/UUID;->equals(Ljava/lang/Object;)Z
            move-result v0
            if-nez v0, :done
            iget-object v0, p0, $MODEL->i:Lbwe;
            invoke-virtual {v0}, Lbwe;->getValue()Ljava/lang/Object;
            move-result-object v0
            check-cast v0, La5e;
            iget-boolean v1, v0, La5e;->h:Z
            if-nez v1, :done
            iget-object v0, v0, La5e;->i:$STRING
            iget-object v1, p0, $FIELD
            invoke-virtual {v1, v0}, $SLOT->save($STRING)V
            :done
            return-void
        """))
        model.methods.add(captionMethod(MODEL, "locketClearCaption", 2, """
            iget-object v0, p0, $FIELD
            invoke-virtual {v0}, $SLOT->clear()V
            return-void
        """))

        // Only the new-UUID path consumes the pending caption. The same native reset also runs on retake and draft exit.
        val initialize = ImmutableMethod(MODEL, "locketInitializeReview", emptyList(), "V",
            AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null, reset.implementation).toMutable()
        initialize.addInstructions(blank + 1, """
            iget-object v3, v0, $FIELD
            invoke-virtual {v3, v$caption}, $SLOT->take($STRING)$STRING
            move-result-object v$caption
        """)
        model.methods.add(initialize)
        changed.replaceInstruction(newReview, "invoke-virtual {v${changed.receiver(newReview)}}, $INIT")
        retake.captureBefore(retakeReset)
        removed.captureBefore(removedReset)
        send.addInstructions(sendState + 1, "invoke-virtual/range {v$sendModel .. v$sendModel}, $CLEAR")
        // Read camera focus even when the stock camera-settle flag skips its own read.
        content.addInstructions(access + 1,
            "invoke-static {v$review, v$composer}, $MODEL->locketClearIfUnfocused(${MODEL}Lso6;)V")
        model.methods.add(ImmutableMethod(MODEL, "locketClearIfUnfocused",
            listOf(ImmutableMethodParameter(MODEL, null, null), ImmutableMethodParameter("Lso6;", null, null)),
            "V", AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null,
            MutableMethodImplementation(3)).toMutable().apply {
            addInstructions(0, """
                if-eqz p0, :done
                sget-object v0, Lyu7;->b:Lct4;
                invoke-virtual {p1, v0}, Lso6;->k(Ln4c;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Ljava/lang/Boolean;
                invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
                move-result v0
                if-nez v0, :done
                invoke-virtual {p0}, $CLEAR
                :done
                return-void
            """)
        })

        owner.methods.add(captionMethod(owner.type, "d", 2, """
            iget-object v0, p0, ${owner.type}->g:$MODEL
            if-eqz v0, :done
            invoke-virtual {v0}, $CLEAR
            :done
            invoke-super {p0}, ${owner.superclass}->d()V
            return-void
        """))
    }
}

private fun MutableMethod.singleAnchor(opcode: Opcode, reference: String? = null): Int =
    instructions.indices.filter { index ->
        val instruction = instructions[index]
        val target = (instruction as? ReferenceInstruction)?.reference
        instruction.opcode == opcode && (reference == null ||
            (if (target is StringReference) target.string else target?.toString()) == reference)
    }.singleOrNull() ?: throw PatchException("Expected one $opcode $reference in $definingClass->$name.")

private fun MutableMethod.receiver(index: Int) = (instructions[index] as FiveRegisterInstruction).registerC

private fun MutableMethod.captureBefore(index: Int) {
    val receiver = receiver(index)
    addInstructions(index, "invoke-virtual/range {v$receiver .. v$receiver}, $SAVE")
}

private fun captionMethod(type: String, name: String, registers: Int, body: String): MutableMethod =
    ImmutableMethod(type, name, emptyList<ImmutableMethodParameter>(), "V", AccessFlags.PUBLIC.value,
        null, null, MutableMethodImplementation(registers)).toMutable().apply {
        addInstructions(0, body)
    }

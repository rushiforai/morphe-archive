package io.github.xxlc.patches.grok

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val OBJECT = "Ljava/lang/Object;"

// Builders of the usage state (`Ld8/l6;`) for the media viewer and the Imagine feed; they run for
// every mode, unlike the chip itself.
private object MediaQuotaStateFingerprint : Fingerprint(
    definingClass = GrokNames.MEDIA_QUOTA_MAPPER,
    name = GrokNames.MEDIA_QUOTA_MAPPER_METHOD,
    isStatic = true,
    returnType = GrokNames.QUOTA_STATE,
    parameters = listOf(GrokNames.POST_STATE),
)

private object FeedQuotaStateFingerprint : Fingerprint(
    definingClass = GrokNames.FEED_QUOTA_MAPPER,
    name = GrokNames.FEED_QUOTA_MAPPER_METHOD,
    isStatic = true,
    returnType = GrokNames.QUOTA_STATE,
    parameters = listOf(GrokNames.FEED_STATE),
)

// Media viewer (lightbox) composer: draws the usage chip with the `lightbox` surface.
private object LightboxComposerFingerprint : Fingerprint(
    definingClass = GrokNames.LIGHTBOX_COMPOSER,
    name = GrokNames.LIGHTBOX_COMPOSER_METHOD,
    returnType = "V",
    filters = listOf(methodCall(definingClass = GrokNames.QUOTA_CHIP_CLASS, name = "f")),
)

// Imagine feed composer: keeps its chip and supplies the usage state for the library header.
private object FeedComposerFingerprint : Fingerprint(
    definingClass = GrokNames.FEED_COMPOSER_LAMBDA,
    name = "invoke",
    returnType = OBJECT,
    parameters = listOf(OBJECT, OBJECT, OBJECT),
    filters = listOf(methodCall(definingClass = GrokNames.QUOTA_CHIP_CLASS, name = "f")),
)

// Actions of the library header (the Select/Cancel button), used only by the library screen.
private object LibraryHeaderActionsFingerprint : Fingerprint(
    definingClass = GrokNames.LIBRARY_HEADER_ACTIONS,
    name = GrokNames.LIBRARY_HEADER_ACTIONS_METHOD,
    returnType = OBJECT,
    parameters = listOf(OBJECT, OBJECT, OBJECT, OBJECT, OBJECT),
    filters = listOf(methodCall(definingClass = GrokNames.LIBRARY_SELECT_BUTTON_CLASS, name = "w")),
)

private const val CAPTURE = "Lio/github/xxlc/extension/grok/QuotaChip;->capture(Ljava/lang/Object;Ljava/lang/Object;)V"

@Suppress("unused")
val quotaChipPatch = bytecodePatch(
    name = "Move usage quota chip",
    description = "Show the Imagine usage chip (percent left) in the library header and hide it in the media viewer's prompt bar. The library chip uses the usage state of the last Imagine screen that was shown and does not update until one is shown again.",
    default = true,
) {
    compatibleWith(grokCompatibility)
    extendWith("extensions/extension.mpe")

    val enabled by enabledOption(default = true)

    execute {
        if (enabled != true) return@execute

        // The usage state is built right before it is returned in v0; record it for the library header.
        listOf(MediaQuotaStateFingerprint, FeedQuotaStateFingerprint).forEach { fingerprint ->
            fingerprint.method.apply {
                val constructorIndex = indexOfReference(Opcode.INVOKE_DIRECT_RANGE, GrokNames.QUOTA_STATE_CONSTRUCTOR)
                requireRegisters(constructorIndex, 0, 1, 2, 3, 4, 5, 6)
                addInstruction(
                    constructorIndex + 1,
                    "invoke-static {v0}, Lio/github/xxlc/extension/grok/QuotaChip;->captureState(Ljava/lang/Object;)V",
                )
            }
        }

        // Media viewer: capture the usage state on every composition (the chip call itself only runs in
        // video mode), then skip drawing the chip. The surrounding replace group (opened before and
        // closed after the call) stays balanced.
        LightboxComposerFingerprint.method.apply {
            val chipIndex = indexOfReference(Opcode.INVOKE_STATIC_RANGE, GrokNames.QUOTA_CHIP)
            // Arguments v12..v17: v12 = usage state (copy of p5), v14 = event callback (copy of p6).
            requireRegisters(chipIndex, 12, 13, 14, 15, 16, 17)
            replaceInstruction(chipIndex, "nop")
            // .locals 30: v0 and v1 are assigned by the original code before they are first read.
            addInstructions(
                0,
                """
                    move-object/from16 v0, p5
                    move-object/from16 v1, p6
                    invoke-static {v0, v1}, $CAPTURE
                """,
            )
        }

        // Imagine feed: keep the chip, remember its state and callback.
        FeedComposerFingerprint.method.apply {
            requireRegisterCount(25) // .locals 21, this and three parameters.
            indexOfReference(Opcode.INVOKE_STATIC_RANGE, GrokNames.QUOTA_CHIP)
            check(implementation!!.instructions[0].opcode == Opcode.MOVE_OBJECT_FROM16) {
                "Feed composer start does not match original smali: $this"
            }
            requireRegisters(0, 0, 21)
            // v1 and v2 are assigned by the original code (indexes 1 and 5) before they are read.
            addInstructions(
                1,
                """
                    iget-object v1, v0, ${GrokNames.FEED_COMPOSER_LAMBDA}->e:${GrokNames.QUOTA_STATE}
                    iget-object v2, v0, ${GrokNames.FEED_COMPOSER_LAMBDA}->f:Lkotlin/jvm/functions/Function1;
                    invoke-static {v1, v2}, $CAPTURE
                """,
            )
        }

        // Library header: draw the chip before the Select button, inside its own replace group.
        LibraryHeaderActionsFingerprint.method.apply {
            // .locals 26 plus this and five parameters; v3 = composer, v20..v25 are unused scratch.
            requireRegisterCount(32)
            val activeIndex = indexOfReference(Opcode.IGET_BOOLEAN, GrokNames.LIBRARY_SELECTION_STATE_ACTIVE)
            val before = implementation!!.instructions[activeIndex - 1]
            check(
                before.opcode == Opcode.INVOKE_VIRTUAL &&
                    (before as ReferenceInstruction).reference.toString() == "${GrokNames.COMPOSER}->i0(I)V",
            ) {
                "Library header group start does not match original smali: $this"
            }
            requireRegisters(activeIndex, 13, 0)
            addInstructionsWithLabels(
                activeIndex,
                """
                    invoke-static {}, Lio/github/xxlc/extension/grok/QuotaChip;->state()Ljava/lang/Object;
                    move-result-object v20
                    if-eqz v20, :no_quota_chip
                    const v4, 0x2d5f2530
                    invoke-virtual {v3, v4}, ${GrokNames.COMPOSER}->i0(I)V
                    check-cast v20, ${GrokNames.QUOTA_STATE}
                    sget-object v21, ${GrokNames.QUOTA_SURFACE}->b:${GrokNames.QUOTA_SURFACE}
                    invoke-static {}, Lio/github/xxlc/extension/grok/QuotaChip;->events()Ljava/lang/Object;
                    move-result-object v22
                    check-cast v22, Lkotlin/jvm/functions/Function1;
                    sget-object v23, Lzo/m;->a:Lzo/m;
                    move-object/from16 v24, v3
                    const/16 v25, 0x0
                    invoke-static/range {v20 .. v25}, ${GrokNames.QUOTA_CHIP}
                    const/4 v4, 0x0
                    invoke-virtual {v3, v4}, ${GrokNames.COMPOSER}->s(Z)V
                    :no_quota_chip
                """,
            )
        }
    }
}

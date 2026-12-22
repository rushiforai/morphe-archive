package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.newInstance
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.opcode
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val SHAREABLE_DATA = "Lcom/reddit/sharing/custom/ShareableData;"
internal const val SHAREABLE_COMMENT = "Lcom/reddit/sharing/custom/ShareableData\$ShareableCommentData;"
internal const val SHARE_ENTRY_POINT = "Lcom/reddit/sharing/custom/model/ShareEntryPoint;"
internal const val SHARE_TRIGGER = "Lcom/reddit/sharing/SharingNavigator\$ShareTrigger;"

internal object ShareActionSheetFactoryFingerprint : Fingerprint(
    parameters = listOf(
        SHAREABLE_DATA, SHARE_ENTRY_POINT, "Ljava/util/List;", "L", "Z",
        SHARE_TRIGGER, "Z", CARD_LISTING_TYPE, CARD_STRING, CARD_STRING, "I",
    ),
)

/** The share sheet's own buttons, in order. Its Save slot follows the saved state of a post. */
private object ShareSheetButtonsFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = SHAREABLE_DATA),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = "Lcom/reddit/sharing/ShareSheetBrandingV1Variant;"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = "Ljava/lang/Boolean;", name = "TRUE"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, location = MatchAfterWithin(6)),
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = "Ljava/lang/Boolean;", name = "FALSE"),
        fieldAccess(opcode = Opcode.SGET_OBJECT, location = MatchAfterWithin(6)),
        opcode(Opcode.NEW_ARRAY),
    ),
)

internal object ShareCommentHandlerFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/comments/events/handler/OnClickShareCommentEventHandler\$handle\$2\$2;",
    name = "invokeSuspend",
)

/**
 * Reddit builds its share sheet's button row from a fixed list whose Save slot stays empty for anything but a post.
 * Fill that slot for the shared comment, and answer its tap before Reddit's post-only handler does.
 */
internal fun hookShareSave() {
    val sheet = ShareSheetButtonsFingerprint.match()
    val (dataRead, unsaveRead, saveRead, slots) = listOf(0, 3, 5, 6).map { sheet.instructionMatches[it] }
    val unsave = (unsaveRead.instruction as ReferenceInstruction).reference as FieldReference
    val save = (saveRead.instruction as ReferenceInstruction).reference as FieldReference
    val insns = sheet.method.instructions.toList()
    val saved = (unsaveRead.instruction as OneRegisterInstruction).registerA
    require(saved == (saveRead.instruction as OneRegisterInstruction).registerA) { "Share save slot is not shared" }
    // The filled slot is the only store of that register into the button array.
    val array = (slots.instruction as TwoRegisterInstruction).registerA
    val store = (slots.index until insns.size).first {
        insns[it].opcode == Opcode.APUT_OBJECT && insns[it].registersUsed.let { used -> used[0] == saved && used[1] == array }
    }
    val args = (dataRead.instruction as TwoRegisterInstruction).registerB
    val data = (dataRead.instruction as ReferenceInstruction).reference
    require(saved < 16 && args < 16) { "Share sheet registers moved" }
    // Branches land on the array's size, so run between the size and the array and put the size back.
    val size = insns[slots.index - 1]
    require(size is NarrowLiteralInstruction && (size as OneRegisterInstruction).registerA == array) {
        "Share button array moved"
    }
    sheet.method.addInstructionsWithLabels(
        slots.index,
        """
            iget-object v$array, v$args, $data
            invoke-static/range {v$array .. v$array}, $DETAILED->shareSaveButton(Ljava/lang/Object;)I
            move-result v$array
            if-eqz v$array, :tbx_slot_ready
            sget-object v$saved, $save
            add-int/lit8 v$array, v$array, -0x1
            if-eqz v$array, :tbx_slot_ready
            sget-object v$saved, $unsave
            :tbx_slot_ready
            const/16 v$array, ${size.narrowLiteral}
        """,
    )
    require(store > slots.index) { "Share save slot moved" }

    val dataField = data as FieldReference
    for ((button, saving) in listOf(save to 1, unsave to 0)) {
        val handler = Fingerprint(
            parameters = listOf(button.type, "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
            returnType = "Ljava/lang/Object;",
            filters = listOf(newInstance(
                "Lcom/reddit/sharing/actions/handler/action/SaveUnsaveActionHandler\$" +
                    (if (saving == 1) "handleSave" else "handleUnsave") + "\$1;",
            )),
        ).match()
        val sheetArgs = handler.classDef.instanceFields.single { it.type == dataField.definingClass }
        handler.method.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p0, $sheetArgs
                iget-object v0, v0, $data
                const/4 v1, 0x$saving
                invoke-static {v0, v1}, $DETAILED->shareSaveTapped(Ljava/lang/Object;Z)Z
                move-result v0
                if-eqz v0, :tbx_reddit_save
                sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;
                return-object v0
                :tbx_reddit_save
                nop
            """,
        )
    }
}

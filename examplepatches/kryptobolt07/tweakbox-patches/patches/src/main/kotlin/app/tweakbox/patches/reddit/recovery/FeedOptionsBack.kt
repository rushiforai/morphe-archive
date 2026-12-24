package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import app.tweakbox.patches.shared.body
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val FILTERS = "Lapp/tweakbox/extension/reddit/ActivityFilters;"
private const val FEED_OPTIONS_SCREEN = "Lcom/reddit/screens/feedoptions/SubredditFeedOptionsBottomSheetScreen;"

/** Bottom sheets ask this before system Back closes them. */
private object CanDismissOnBackFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("canDismissOnBack", "canDismissOnBack()Z"),
)

/** The Feed Options header's back arrow: shows the menu the current submenu came from. */
private object FeedOptionsNavigateBackFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/screens/feedoptions/SubredditFeedOptionsBottomSheetScreen\$sheetHeaderLeading\$1\$1\$1;",
    name = "invoke",
    returnType = "V",
)

private object FeedOptionsViewModelGetterFingerprint : Fingerprint(
    definingClass = FEED_OPTIONS_SCREEN,
    returnType = FEED_OPTIONS_VM,
    parameters = listOf(),
)

/**
 * System Back in a Feed Options submenu goes back to the main menu, as the sheet's own back arrow does, instead of
 * closing the sheet. On the main menu, and on every other sheet, Back is unchanged.
 */
internal fun installFeedOptionsBack() {
    val backLambda = CanDismissOnBackFingerprint.match().classDef
    val canDismiss = backLambda.methods.first { it.name == "invoke" && it.returnType == "Ljava/lang/Boolean;" }
        .body.instructions
        .firstNotNullOf { insn ->
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)
                ?.takeIf { insn.opcode == Opcode.INVOKE_VIRTUAL && it.returnType == "Z" && it.parameterTypes.isEmpty() }
        }

    val navigate = FeedOptionsNavigateBackFingerprint.match()
    val navigateInsns = navigate.method.instructions.toList()
    val prevIdx = navigateInsns.indexOfFirst { insn ->
        insn.opcode == Opcode.IGET_OBJECT && ((insn as ReferenceInstruction).reference as FieldReference)
            .let { it.definingClass == FEED_OPTIONS_VM && it.type != "Ljava/util/List;" }
    }
    require(prevIdx >= 0) { "Feed Options back arrow: previous-menu state not found" }
    val prevField = (navigateInsns[prevIdx] as ReferenceInstruction).reference as FieldReference
    val stateType = navigateInsns.drop(prevIdx).first { it.opcode == Opcode.CHECK_CAST }
        .let { ((it as ReferenceInstruction).reference as TypeReference).type }
    val getValue = navigateInsns.drop(prevIdx).firstNotNullOf { insn ->
        ((insn as? ReferenceInstruction)?.reference as? MethodReference)
            ?.takeIf { insn.opcode == Opcode.INVOKE_VIRTUAL && it.name == "getValue" }
    }
    // The arrow's lambda is package-private; it shows the previous menu by passing its id to the view model.
    val showMenu = navigateInsns.firstNotNullOf { insn ->
        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
            insn.opcode == Opcode.INVOKE_VIRTUAL && it.definingClass == FEED_OPTIONS_VM && it.parameterTypes == listOf("I")
        }
    }
    val vmGetter = FeedOptionsViewModelGetterFingerprint.match().method

    replaceSignedOutBridge(FILTERS, "submenuBack", locals = 2) {
        """
            instance-of v0, p0, $FEED_OPTIONS_SCREEN
            if-eqz v0, :keep
            check-cast p0, $FEED_OPTIONS_SCREEN
            invoke-virtual {p0}, $FEED_OPTIONS_SCREEN->${vmGetter.name}()$FEED_OPTIONS_VM
            move-result-object p0
            iget-object v0, p0, $prevField
            check-cast v0, $stateType
            invoke-virtual {v0}, $getValue
            move-result-object v0
            if-eqz v0, :keep
            check-cast v0, Ljava/lang/Integer;
            invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I
            move-result v0
            invoke-virtual {p0, v0}, $showMenu
            const/4 v0, 0x1
            return v0
            :keep
            const/4 v0, 0x0
            return v0
        """
    }

    Fingerprint(definingClass = canDismiss.definingClass, name = canDismiss.name, returnType = "Z", parameters = listOf())
        .match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, $FILTERS->submenuBack(Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :sheet
                const/4 v0, 0x0
                return v0
                :sheet
                nop
            """,
        )
}

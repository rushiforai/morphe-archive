package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.tweakbox.patches.reddit.settings.kotlinUnitField
import app.tweakbox.patches.reddit.signedout.replaceSignedOutBridge
import app.tweakbox.patches.shared.body
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val DROPDOWNS = "Lapp/tweakbox/extension/reddit/SearchDropdowns;"
private const val STRING = "Ljava/lang/String;"
private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val MODIFIER_CLICK = "Lcom/reddit/search/combined/ui/composables/SearchModifiersKt\$SearchModifier\$1\$1\$1\$1;"

/** Reddit's state of one Search dropdown: its title, button text, choices, modifier type and modifier id. */
private object DropdownStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = STRING,
    strings = listOf("DropdownViewState(title="),
)

/** One choice of a Search dropdown: its text, secondary text, selected flag and behaviour id. */
private object DropdownItemToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = STRING,
    strings = listOf("DropdownItemViewState(text="),
)

/** The event Reddit sends when a dropdown choice is tapped. */
private object DropdownItemClickedToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = STRING,
    strings = listOf("OnDropdownItemClickedEvent(modifierTypename="),
)

/** The composable that hosts a dropdown's choice sheet, given its state, sheet state and event consumer. */
private object DropdownSheetFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "L", FUNCTION1, "L", "L", "I"),
    strings = listOf("dropdown_bottom_sheet"),
)

/** The button tap of a Search dropdown: it opens that dropdown's choice sheet. */
private object DropdownButtonTapFingerprint : Fingerprint(
    definingClass = MODIFIER_CLICK,
    name = "invokeSuspend",
)

private fun fieldReads(method: com.android.tools.smali.dexlib2.iface.Method, opcode: Opcode): List<FieldReference> =
    method.body.instructions
        .filter { it.opcode == opcode }
        .map { (it as ReferenceInstruction).reference as FieldReference }

/**
 * Opens the community picker for the Subreddit dropdown of private-list Search. Reddit's button, selected value
 * and result handling stay as they are; only the text-only choice sheet is replaced for that one dropdown.
 */
internal fun installSearchDropdownPicker() {
    val state = DropdownStateToStringFingerprint.classDef
    val stateReads = fieldReads(DropdownStateToStringFingerprint.method, Opcode.IGET_OBJECT).filter { it.definingClass == state.type }
    val stateStrings = stateReads.filter { it.type == STRING }
    check(stateStrings.size == 4) { "Dropdown state fields changed" }
    val stateItems = stateReads.single { it.type != STRING }
    val stateType = stateStrings[2]
    val stateId = stateStrings[3]

    val item = DropdownItemToStringFingerprint.classDef
    val itemReads = DropdownItemToStringFingerprint.method.body.instructions
        .filter { it.opcode == Opcode.IGET_OBJECT || it.opcode == Opcode.IGET_BOOLEAN }
        .map { (it as ReferenceInstruction).reference as FieldReference }
        .filter { it.definingClass == item.type }
    val itemStrings = itemReads.filter { it.type == STRING }
    check(itemStrings.size == 3) { "Dropdown item fields changed" }
    val itemSelected = itemReads.single { it.type == "Z" }

    val clicked = DropdownItemClickedToStringFingerprint.classDef
    val clickedInit = clicked.methods.single {
        it.name == "<init>" && it.parameterTypes == listOf(STRING, STRING, STRING)
    }

    replaceSignedOutBridge(DROPDOWNS, "stateId", locals = 1) {
        "check-cast p0, ${state.type}\niget-object v0, p0, $stateId\nreturn-object v0"
    }
    replaceSignedOutBridge(DROPDOWNS, "stateType", locals = 1) {
        "check-cast p0, ${state.type}\niget-object v0, p0, $stateType\nreturn-object v0"
    }
    replaceSignedOutBridge(DROPDOWNS, "stateItems", locals = 1) {
        "check-cast p0, ${state.type}\niget-object v0, p0, $stateItems\nreturn-object v0"
    }
    replaceSignedOutBridge(DROPDOWNS, "itemText", locals = 1) {
        "check-cast p0, ${item.type}\niget-object v0, p0, ${itemStrings[0]}\nreturn-object v0"
    }
    replaceSignedOutBridge(DROPDOWNS, "itemBehavior", locals = 1) {
        "check-cast p0, ${item.type}\niget-object v0, p0, ${itemStrings[2]}\nreturn-object v0"
    }
    replaceSignedOutBridge(DROPDOWNS, "itemSelected", locals = 1) {
        "check-cast p0, ${item.type}\niget-boolean v0, p0, $itemSelected\nreturn v0"
    }
    replaceSignedOutBridge(DROPDOWNS, "dispatch", locals = 1) {
        """
            new-instance v0, ${clicked.type}
            invoke-direct {v0, p1, p2, p3}, ${clicked.type}-><init>($STRING$STRING$STRING)V
            check-cast p0, $FUNCTION1
            invoke-interface {p0, v0}, $FUNCTION1->invoke(Ljava/lang/Object;)Ljava/lang/Object;
            return-void
        """
    }
    check(clickedInit.parameterTypes.size == 3)

    // The sheet is composed for every dropdown, so it is where the event consumer is found.
    DropdownSheetFingerprint.method.addInstruction(0, "invoke-static/range {p0 .. p2}, $DROPDOWNS->bind(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V")

    // First tap only: a resumed tap must not reopen. A refused tap falls through to Reddit's own sheet.
    val tap = DropdownButtonTapFingerprint
    val tapClass = tap.classDef
    val constructor = tapClass.methods.single { it.name == "<init>" }
    val viewStateType = constructor.parameterTypes[2].toString()
    val viewState = tapClass.fields.single { it.type == viewStateType }
    val disabled = tapClass.fields.single { it.type == "Z" }
    val label = tapClass.fields.single { it.type == "I" }
    val unit = kotlinUnitField()
    tap.method.addInstructions(
        0,
        """
            iget v0, p0, $label
            if-nez v0, :tweakbox_native_sheet
            iget-boolean v0, p0, $disabled
            iget-object v1, p0, $viewState
            invoke-static {v1, v0}, $DROPDOWNS->open(Ljava/lang/Object;Z)Z
            move-result v0
            if-eqz v0, :tweakbox_native_sheet
            sget-object v0, $unit
            return-object v0
            :tweakbox_native_sheet
            nop
        """,
    )
}

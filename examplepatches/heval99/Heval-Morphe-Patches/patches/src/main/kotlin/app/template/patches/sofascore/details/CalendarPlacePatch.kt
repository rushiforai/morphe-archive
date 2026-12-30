package app.template.patches.sofascore.details

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.SOFASCORE_COPY_MATCH
import app.template.patches.sofascore.controls.sofascoreControls
import app.template.patches.sofascore.countries.methodReference
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val EVENT = "Lcom/sofascore/model/mvvm/model/Event;"
private const val INTENT = "Landroid/content/Intent;"

// The match page's "Add to calendar" button (26.12.07: uye.onClick): it fills an insert intent for the calendar app.
internal object AddToCalendarFingerprint : Fingerprint(
    name = "onClick",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        string("add_to_calendar_button"),
        string("android.intent.action.INSERT"),
        methodCall(definingClass = EVENT, name = "getStartTimestamp"),
        string("endTime"),
        methodCall(definingClass = INTENT, name = "putExtra", parameters = listOf("Ljava/lang/String;", "J")),
    ),
)

// Sofascore's calendar entry has the teams, a link and the time, but no place. Right after the end time is set, the
// stadium's name is added as the entry's place; a match without a known stadium keeps the stock entry.
@Suppress("unused")
val calendarPlacePatch = bytecodePatch(
    name = "Add the stadium to calendar entries",
    description = "Fills in the stadium when you add a match to your calendar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch)

    execute {
        requireGetters(
            "Calendar place",
            mapOf(
                EVENT to listOf("getVenue"),
                "Lcom/sofascore/model/mvvm/model/Venue;" to listOf("getStadium", "getName"),
                "Lcom/sofascore/model/mvvm/model/Stadium;" to listOf("getName"),
            ),
        )
        addCalendarStep("Calendar place", "$SOFASCORE_COPY_MATCH->addPlace")
    }
}

/**
 * Calls the extension's [hook] (match, calendar intent) right after the calendar entry's end time is set. Each call goes
 * to that same place, so patches that add one work alone and together, in any order.
 */
internal fun BytecodePatchContext.addCalendarStep(what: String, hook: String) {
    val matches = AddToCalendarFingerprint.instructionMatches
    val click = AddToCalendarFingerprint.method
    val put = matches.last().index
    val event = (click.instructions[matches[2].index] as FiveRegisterInstruction).registerC
    val intent = (click.instructions[put] as FiveRegisterInstruction).registerC
    val instructions = click.instructions
    // The last read of the match before the end time: its register still holds it.
    if ((put downTo 0).first { instructions[it].methodReference()?.definingClass == EVENT }
            .let { (instructions[it] as FiveRegisterInstruction).registerC } != event
    ) throw PatchException("the calendar button reads the match from different registers")
    click.requireNoBranchTargetAt(put + 1, what)
    click.addInstructionsChecked(put + 1, "invoke-static { v$event, v$intent }, $hook(Ljava/lang/Object;$INTENT)V")
}

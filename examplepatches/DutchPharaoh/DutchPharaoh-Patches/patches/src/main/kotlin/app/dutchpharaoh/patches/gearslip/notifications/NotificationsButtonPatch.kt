package app.dutchpharaoh.patches.gearslip.notifications

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_GEARSLIP
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/dutchpharaoh/extension/gearslip/NotificationsButtonPatch;"
private const val CAR = "Lapp/seb3thehacker/gearslip/car"

/**
 * The nav bar's clock chip (time, temperature, battery), which opens the dashboard:
 * `NavChip(selected, { navigator.push(Dashboard) }, content, composer, changed)`.
 */
internal object ClockChipFingerprint : Fingerprint(
    filters = listOf(
        // Rules out NavChip's own restart lambda, which also calls NavChip.
        // onClick = { navigator.dashboard() }: new CarUiKt$$ExternalSyntheticLambda12(navigator, 7).
        methodCall(
            definingClass = "$CAR/CarUiKt\$\$ExternalSyntheticLambda12;",
            name = "<init>",
            parameters = listOf("$CAR/CarNavigator;", "I"),
        ),
        methodCall(
            definingClass = "$CAR/CarNavBarKt;",
            name = "NavChip",
            location = MatchAfterWithin(12),
        ),
    ),
)

/**
 * `CarDashboardScreen(changed, composer)`: title, weather card, agenda card and notifications.
 * R8 merges it, and the functions it calls, into an unrelated `*Kt` class.
 */
internal object DashboardFingerprint : Fingerprint(
    name = "CarDashboardScreen",
    parameters = listOf("I", "Landroidx/compose/runtime/GapComposer;"),
    filters = listOf(
        methodCall(name = "WeatherCard"),
        methodCall(name = "AgendaCard"),
        methodCall(name = "NotificationsSection"),
    ),
)

/** Gearslip 0.5.4-alpha string resource notif_title ("Notifications", "Meldingen"). */
private const val NOTIF_TITLE_STRING_ID = 0x7f100392

/**
 * `NotificationsSection(changed, composer)`: the label "Notifications" above the list,
 * with "Clear all" beside it.
 */
internal object NotificationsSectionTitleFingerprint : Fingerprint(
    name = "NotificationsSection",
    parameters = listOf("I", "Landroidx/compose/runtime/GapComposer;"),
    filters = listOf(
        literal(NOTIF_TITLE_STRING_ID),
        methodCall(name = "stringResource", location = MatchAfterWithin(2)),
    ),
)

/**
 * Gearslip still has a Notifications screen that nothing opens; without a reply target it shows
 * the dashboard. A bell in the nav bar now opens it, and there it shows only the notifications.
 */
@Suppress("unused")
val notificationsButtonPatch = patch(
    name = "Notifications button",
    description = "Adds a bell to the car's nav bar, left of the clock, that opens a screen with only " +
        "the phone's notifications and lights up when a new one comes in. The dashboard stays as it is.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEARSLIP)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. The bell, just before the clock chip in the nav bar.
        ClockChipFingerprint.let { fingerprint ->
            val chipMatch = fingerprint.instructionMatches.last()
            // NavChip(selected, onClick, content, composer, changed).
            val chip = chipMatch.getInstruction<FiveRegisterInstruction>()
            val onClickRegister = chip.registerD
            val composerRegister = chip.registerF

            fingerprint.method.apply {
                // onClick = new CarUiKt$$ExternalSyntheticLambda0(navigator, 6), just before.
                val navigatorRegister = (chipMatch.index - 1 downTo 0).firstNotNullOfOrNull { index ->
                    val instruction = getInstruction(index)
                    if (instruction.opcode != Opcode.INVOKE_DIRECT) return@firstNotNullOfOrNull null
                    val reference = instruction.getReference<MethodReference>() ?: return@firstNotNullOfOrNull null
                    val init = instruction as FiveRegisterInstruction
                    if (reference.name == "<init>" && init.registerC == onClickRegister &&
                        reference.parameterTypes.firstOrNull()?.toString() == "$CAR/CarNavigator;"
                    ) {
                        init.registerD
                    } else {
                        null
                    }
                } ?: throw PatchException("Clock chip navigator not found")

                // The clock chip stays dark on the Notifications screen: that one is the bell's now.
                val selectedRegister = chip.registerC
                addInstructions(
                    chipMatch.index,
                    """
                        invoke-static { v$selectedRegister, v$navigatorRegister }, $EXTENSION_CLASS->clockSelected(ZLjava/lang/Object;)Z
                        move-result v$selectedRegister
                    """,
                )

                addInstruction(
                    chipMatch.index,
                    "invoke-static { v$navigatorRegister, v$composerRegister }, " +
                        "$EXTENSION_CLASS->bellButton(Ljava/lang/Object;Ljava/lang/Object;)V",
                )
            }
        }

        // 3. On the Notifications screen, drop the list's "Notifications" label: the screen's
        //    title says it already. "Clear all" stays.
        NotificationsSectionTitleFingerprint.let { fingerprint ->
            val stringMatch = fingerprint.instructionMatches.last()
            val moveResultIndex = stringMatch.index + 1
            val titleRegister = fingerprint.method.getInstruction<OneRegisterInstruction>(moveResultIndex).registerA
            fingerprint.method.addInstructions(
                moveResultIndex + 1,
                """
                    invoke-static { v$titleRegister }, $EXTENSION_CLASS->sectionTitle(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$titleRegister
                """,
            )
        }

        // 2. The dashboard: on the Notifications screen, a "Notifications" title and no weather or agenda.
        DashboardFingerprint.let { fingerprint ->
            val (weatherMatch, _, sectionMatch) = fingerprint.instructionMatches

            fingerprint.method.apply {
                // Skip the weather and agenda cards. Highest index first.
                val skipIndex = weatherMatch.index
                val flag = getFreeRegisterProvider(skipIndex, 1).getFreeRegister()
                addInstructionsWithLabels(
                    skipIndex,
                    """
                        invoke-static { }, $EXTENSION_CLASS->showDashboardCards()Z
                        move-result v$flag
                        if-eqz v$flag, :notifications
                    """,
                    ExternalLabel("notifications", getInstruction(sectionMatch.index)),
                )

                // The title: the screen header's string resource (dash_today, 0x7f10....), the
                // nearest resource-id constant before the weather card.
                val titleIndex = (skipIndex - 1 downTo 0).firstOrNull { index ->
                    val literal = (getInstruction(index) as? WideLiteralInstruction)?.wideLiteral
                    literal != null && (literal ushr 16) == 0x7f10L
                } ?: throw PatchException("Dashboard title not found")
                val titleRegister = getInstruction<OneRegisterInstruction>(titleIndex).registerA
                addInstructions(
                    titleIndex + 1,
                    """
                        invoke-static { v$titleRegister }, $EXTENSION_CLASS->dashboardTitle(I)I
                        move-result v$titleRegister
                    """,
                )

                // Note whether this dashboard belongs to the Notifications screen.
                // p1 is the composer; at the start no local is in use.
                addInstructions(
                    0,
                    """
                        move-object/from16 v0, p1
                        invoke-static { v0 }, $EXTENSION_CLASS->dashboardStart(Ljava/lang/Object;)V
                    """,
                )
            }
        }
    }
}

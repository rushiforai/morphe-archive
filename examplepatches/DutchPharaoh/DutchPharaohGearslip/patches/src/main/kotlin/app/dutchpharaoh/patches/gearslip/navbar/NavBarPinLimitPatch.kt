package app.dutchpharaoh.patches.gearslip.navbar

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_GEARSLIP
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val DEFAULT_PIN_LIMIT = 3

/** Gearslip 0.4.0-alpha string resource "Nav bar is full (%1$d pinned)". */
private const val NAV_BAR_FULL_STRING_ID = 0x7f10032b

/**
 * The app menu on the car: `pinned.size() >= 3` disables "Pin to nav bar".
 */
internal object PinLimitCheckFingerprint : Fingerprint(
    definingClass = "Lapp/seb3thehacker/gearslip/car/NavAppsKt;",
    name = "AppMenu",
    filters = listOf(
        fieldAccess(
            definingClass = "Lapp/seb3thehacker/gearslip/car/CarSettings;",
            name = "pinnedApps",
            opcode = Opcode.SGET_OBJECT,
        ),
        methodCall(
            definingClass = "Ljava/util/Set;",
            name = "size",
        ),
        literal(DEFAULT_PIN_LIMIT, location = MatchAfterWithin(3)),
    ),
)

/**
 * Pinning an app: `if (pinned.size() < 3) pinned + app`. Past the limit the tap is ignored.
 */
internal object PinToggleFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(
            definingClass = "Lapp/seb3thehacker/gearslip/car/CarSettings;",
            name = "pinnedFlow",
            opcode = Opcode.SGET_OBJECT,
        ),
        methodCall(
            definingClass = "Ljava/util/Set;",
            name = "size",
        ),
        literal(DEFAULT_PIN_LIMIT, location = MatchAfterWithin(3)),
        methodCall(
            definingClass = "Lkotlin/collections/SetsKt;",
            name = "plus",
        ),
    ),
)

/**
 * The "Nav bar is full (3 pinned)" message: `stringResource(navapps_full, 3)`.
 */
internal object PinLimitMessageFingerprint : Fingerprint(
    filters = listOf(
        literal(DEFAULT_PIN_LIMIT),
        methodCall(
            definingClass = "Ljava/lang/Integer;",
            name = "valueOf",
            location = MatchAfterWithin(3),
        ),
        literal(NAV_BAR_FULL_STRING_ID, location = MatchAfterWithin(6)),
    ),
)

@Suppress("unused")
val navBarPinLimitPatch = patch(
    name = "Nav bar pin limit",
    description = "Lets you pin more apps to the car's nav bar. Gearslip allows 3.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEARSLIP)

    val pinLimit by intOption(
        key = "pinLimit",
        default = 5,
        values = mapOf("4" to 4, "5" to 5, "6" to 6),
        title = "Pinned apps",
        description = "How many apps you can pin to the nav bar.",
        required = true,
    ) { it != null && it in 1..15 }

    execute {
        val limit = pinLimit!!

        listOf(PinLimitCheckFingerprint, PinToggleFingerprint, PinLimitMessageFingerprint).forEach { fingerprint ->
            val match = fingerprint.instructionMatches.first { it.instruction.opcode == Opcode.CONST_4 }
            val register = match.getInstruction<OneRegisterInstruction>().registerA

            // const/4 holds -8..7. Use const/16 above that.
            val instruction = if (limit <= 7) "const/4 v$register, $limit" else "const/16 v$register, $limit"
            fingerprint.method.replaceInstruction(match.index, instruction)
        }
    }
}

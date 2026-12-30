package app.template.patches.livescore.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_LIVESCORE
import app.template.patches.shared.addInstructionsChecked
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PATCH = "Open on Favourites"
private const val ACTIVITY = "Lcom/livescore/architecture/NavActivity;"
private const val ROUTER = "Lcom/livescore/architecture/AppRouter;"
private const val SPORT = "Lcom/livescore/domain/base/Sport;"
private const val TAB = "Lcom/livescore/fragments/screenoptions/BottomMenuItemType;"

/** Opens the first page once the app's configuration is there: Scores, unless a link asked for another page. */
internal object StartWorldFingerprint : Fingerprint(
    definingClass = ACTIVITY,
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("NavActivity_onStartWorld"),
)

private fun Instruction.mentions(register: Int): Boolean = when (this) {
    is FiveRegisterInstruction -> register in listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> register in startRegister until startRegister + registerCount
    is ThreeRegisterInstruction -> register in listOf(registerA, registerB, registerC)
    is TwoRegisterInstruction -> register == registerA || register == registerB
    is OneRegisterInstruction -> register == registerA
    else -> false
}

// 2026-12-24, 10.6: Scores still opens, then Favourites on top of it the way a tap on the tab does, so back goes
// to Scores. A link or notification that opens its own page skips both. The app only comes here when it starts
// (or after an update, maintenance or age check screen), where it goes to Scores itself, so returning to the app
// keeps the open page.
@Suppress("unused")
val openOnFavouritesPatch = bytecodePatch(
    name = PATCH,
    description = "Opens the app on Favourites instead of Scores.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LIVESCORE)

    execute {
        if (classDefBy(TAB).fields.none { it.name == "FAVORITES" && it.type == TAB && AccessFlags.STATIC.isSet(it.accessFlags) }) {
            throw PatchException("$PATCH: $TAB has no FAVORITES")
        }
        val switch = classDefBy(ACTIVITY).methods.singleOrNull {
            it.name == "switchScreen" && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(SPORT, TAB, "Z")
        } ?: throw PatchException("$PATCH: $ACTIVITY has no switchScreen(sport, tab, boolean)")
        val invoke = if (AccessFlags.PRIVATE.isSet(switch.accessFlags)) "invoke-direct" else "invoke-virtual"

        val start = StartWorldFingerprint.method
        val code = start.instructions.toList()
        val scores = code.indices.singleOrNull { index ->
            ((code[index] as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                it.definingClass == ROUTER && it.name == "openScores\$default" && it.parameterTypes.take(2).map(CharSequence::toString) == listOf(ROUTER, SPORT)
            } == true
        } ?: throw PatchException("$PATCH: ${start.name} does not open Scores once")
        if (code[scores].opcode != Opcode.INVOKE_STATIC_RANGE) throw PatchException("$PATCH: Scores is opened with ${code[scores].opcode}")

        // Scores was opened with (router, sport, ...): the sport is reused, the two registers after it are spare.
        val sport = (code[scores] as RegisterRangeInstruction).startRegister + 1
        val tab = sport + 1
        val keepOpen = sport + 2
        val page = start.implementation!!.registerCount - 2
        val spare = listOf(sport, tab, keepOpen)
        if (code.drop(scores + 1).any { later -> spare.any { later.mentions(it) } } || page > 15 || keepOpen >= page) {
            throw PatchException("$PATCH: ${start.name} still uses the registers $spare after it opened Scores")
        }
        // The instruction after the call is where a start with a link continues. Its label stays there, so that
        // start jumps past the new code.
        if (code[scores + 1].location.labels.isEmpty()) throw PatchException("$PATCH: a start with a link does not continue after Scores")
        start.addInstructionsChecked(
            scores + 1,
            """
                sget-object v$tab, $TAB->FAVORITES:$TAB
                const/4 v$keepOpen, 0x0
                $invoke { p0, v$sport, v$tab, v$keepOpen }, $ACTIVITY->switchScreen($SPORT${TAB}Z)V
            """,
        )
    }
}

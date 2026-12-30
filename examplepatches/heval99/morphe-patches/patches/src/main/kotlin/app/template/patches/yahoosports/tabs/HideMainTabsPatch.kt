package app.template.patches.yahoosports.tabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COMPATIBILITY_YAHOO_SPORTS
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Hide main tabs"
private const val APP = "Lcom/yahoo/mobile/ysports"
internal const val WATCH_TOPIC = "$APP/manager/topicmanager/topics/WatchTabRootTopic;"
internal const val GAMES_TOPIC = "$APP/features/casual_games/api/topic/CasualGamesRootTopic;"
internal const val DAILY_DRAW_TOPIC = "$APP/dailydraw/sports/manager/topicmanager/topics/DailyDrawRootTopic;"
internal const val BETTING_TOPIC = "$APP/manager/topicmanager/topics/SportsbookHubRootTopic;"

// Builds the list of tabs: Home and Scores always, then every other tab behind its own switch.
internal object TabListFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
    strings = listOf("The number of tabs in bottom navigation is "),
)

/** A bottom tab "Hide main tabs" can remove: its topics and its option. Home and Scores always stay. */
private class HideableTab(val topics: List<String>, key: String, title: String, default: Boolean = false, note: String = "") {
    val option = booleanOption(
        key = key,
        default = default,
        title = "Hide $title",
        description = "Removes the $title tab from the bottom bar.$note",
        required = true,
    )
}

// Games, Daily Draw and Betting share one place in the bar; the app shows the first that is on.
private val HIDEABLE_TABS = listOf(
    HideableTab(listOf(WATCH_TOPIC), "hideWatch", "Watch"),
    HideableTab(listOf(GAMES_TOPIC, DAILY_DRAW_TOPIC), "hideGames", "Games", default = true,
        note = " Betting can take its place unless you hide it too."),
    HideableTab(listOf(BETTING_TOPIC), "hideBetting", "Betting", default = true),
)

private fun Instruction.type() = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type

/** Sets the register of the test at [index] so that it always takes the "tab is off" way. */
private fun MutableMethod.force(index: Int, value: Int) {
    val register = (implementation!!.instructions[index] as OneRegisterInstruction).registerA
    if (register > 15) throw PatchException("$PATCH: the tab switch is in v$register")
    addInstructionsAtControlFlowLabelChecked(index, "const/4 v$register, $value")
}

// 2026-12-23, 12.31.0: the bottom bar shows the list as it is. Every optional tab has a remote switch that
// is read twice: where the list is built, and where the app checks a page it is asked to open (a page whose
// tab is off becomes Home). Both reads get "off" for the chosen tabs, as when Yahoo turns the tab off.
@Suppress("unused")
val hideMainTabsPatch = bytecodePatch(
    name = PATCH,
    description = "Hides the tabs you choose from the bottom bar. Links to a hidden tab open Home.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YAHOO_SPORTS)
    HIDEABLE_TABS.forEach { it.option() }

    execute {
        val topics = HIDEABLE_TABS.filter { it.option.value == true }.flatMap { it.topics }
        if (topics.isEmpty()) {
            throw PatchException("$PATCH: no tab is chosen; turn on at least one option or leave the patch off")
        }

        val list = TabListFingerprint.method
        val resolve = TabListFingerprint.classDef.methods.singleOrNull { method ->
            method.parameterTypes.singleOrNull()?.toString() == method.returnType &&
                method.implementation?.instructions?.any { it.opcode == Opcode.INSTANCE_OF && it.type() == WATCH_TOPIC } == true
        } ?: throw PatchException("$PATCH: the page check was not found in ${list.definingClass}")

        // List: `if (switch) { last = this.last; topic = T.class; ... add }`, or `if (!other) {` for Daily Draw.
        val listCode = list.implementation!!.instructions.toList()
        val listTests = topics.map { topic ->
            val at = listCode.indices.filter { listCode[it].opcode == Opcode.CONST_CLASS && listCode[it].type() == topic }.singleOrNull()
                ?: throw PatchException("$PATCH: $topic is not in the tab list once")
            val test = at - 2
            val value = when (listCode.getOrNull(test)?.opcode) {
                Opcode.IF_EQZ -> 0
                Opcode.IF_NEZ -> 1
                else -> throw PatchException("$PATCH: no switch right before $topic")
            }
            if (listCode[at - 1].opcode != Opcode.IGET_OBJECT || listCode[test - 1].opcode != Opcode.MOVE_RESULT) {
                throw PatchException("$PATCH: the switch of $topic is read differently")
            }
            test to value
        }

        // Page check: `if (page is T && !switch) page = Home`.
        val resolveCode = resolve.implementation!!.instructions.toList()
        val resolveTests = topics.map { topic ->
            val at = resolveCode.indices.filter { resolveCode[it].opcode == Opcode.INSTANCE_OF && resolveCode[it].type() == topic }.singleOrNull()
                ?: throw PatchException("$PATCH: $topic is not checked once")
            val next = (at + 1 until resolveCode.size).firstOrNull { resolveCode[it].opcode == Opcode.INSTANCE_OF } ?: resolveCode.size
            val test = (at + 1 until next).filter { resolveCode[it].opcode == Opcode.IF_NEZ }.singleOrNull()
                ?: throw PatchException("$PATCH: no single switch in the check of $topic")
            if (resolveCode[at + 1].opcode != Opcode.IF_EQZ || resolveCode[test - 1].opcode != Opcode.MOVE_RESULT) {
                throw PatchException("$PATCH: $topic is checked differently")
            }
            test
        }

        listTests.sortedByDescending { it.first }.forEach { (test, value) -> list.force(test, value) }
        resolveTests.sortedDescending().forEach { resolve.force(it, 0) }
    }
}

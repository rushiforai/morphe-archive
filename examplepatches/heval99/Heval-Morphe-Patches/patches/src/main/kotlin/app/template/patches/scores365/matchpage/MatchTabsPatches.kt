package app.template.patches.scores365.matchpage

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.scores365.controls.SCORES365_EXTENSION
import app.template.patches.scores365.controls.Scores365ControlsCategory
import app.template.patches.scores365.controls.scores365Controls
import app.template.patches.shared.Constants.COMPATIBILITY_365SCORES
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val SCORES365_MATCH_TABS = "Lapp/template/extension/scores365/MatchTabs;"
internal const val GAME_CENTER = "Lcom/scores365/gameCenter/GameCenterBaseActivity;"
private const val GAME = "Lcom/scores365/entitys/GameObj;"
private const val COMPETITION = "Lcom/scores365/entitys/CompetitionObj;"

/**
 * The match page tabs with a switch: the app's tab enum name (MatchTabs.TABS lists the same ones) and the
 * name shown in Patch settings. Details always stays; odds and player props follow the app's own setting.
 */
internal val MATCH_TABS: List<Pair<String, String>> = listOf(
    "LINEUPS" to "Lineups",
    "PLAYER_STATISTICS" to "Box score",
    "STATISTICS" to "Stats",
    "STANDINGS" to "Standings",
    "PLAY_BY_PLAY" to "Play by play",
    "POINT_BY_POINT" to "Point by point",
    "HEAD_2_HEAD" to "Head to head",
    "HIGHLIGHTS" to "Highlights",
    "NEWS" to "News",
    "BUZZ" to "Social",
    "SENDBIRD" to "Chat",
    "TRENDS" to "Trends",
)

internal val HIDE_MATCH_TAB_FEATURES: List<HevalFeature> = MATCH_TABS.map { (name, label) ->
    HevalFeature(
        id = "scores365.hide_match_tab_${name.lowercase()}",
        name = "Hide $label tab",
        description = "Hides the $label tab on match pages.",
        checklist = "Hide match page tabs",
        label = label,
        category = Scores365ControlsCategory.MATCH_PAGE,
        default = false,
    )
}

internal val DEFAULT_MATCH_TAB_FEATURES: List<HevalFeature> = MATCH_TABS.map { (name, label) ->
    HevalFeature(
        id = "scores365.match_tab_${name.lowercase()}",
        name = label,
        description = "Match pages open on the $label tab when the match has it.",
        category = Scores365ControlsCategory.MATCH_PAGE,
        default = false,
        icon = "tabs",
        choice = "Default match tab",
    )
}

/**
 * The match page's tab list builder (15.0.4: m08.I2(startTab, game, competition)): fills a LinkedHashMap
 * (group to its tabs) and makes one pager page per group that has tabs. The page is built and refreshed
 * through this method only.
 */
internal object MatchTabsBuilderFingerprint : Fingerprint(
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("L", GAME, COMPETITION),
    strings = listOf("SUB_TAB_NAVIGATION_GC_DETAILS", "SUB_TAB_NAVIGATION_GC_LINEUPS", "SUB_TAB_NAVIGATION_GC_HIGHLIGHTS"),
)

/** The first build of the match page (15.0.4: GameCenterBaseActivity.O0). */
internal object MatchPageFingerprint : Fingerprint(
    definingClass = GAME_CENTER,
    returnType = "V",
    parameters = listOf(GAME),
    strings = listOf("creating UI for game=", "created adapter, items="),
)

/** Reads the match page's intent (15.0.4: GameCenterBaseActivity.H0): the tab asked for and "from a notification". */
internal object MatchPageIntentFingerprint : Fingerprint(
    definingClass = GAME_CENTER,
    returnType = "V",
    parameters = listOf("Z", "Landroid/os/Bundle;"),
    strings = listOf("gc_starting_tab", "isNotificationActivity"),
)

/** Moves the match page to a tab a card or the back key asks for (15.0.4: GameCenterBaseActivity.g(tab, group, boolean, tab)). */
internal object MatchTabLinkFingerprint : Fingerprint(
    definingClass = GAME_CENTER,
    returnType = "V",
    parameters = listOf("L", "L", "Z", "L"),
    strings = listOf("recent_form_card"),
)

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.stringRef() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private val FieldReference.smali get() = "$definingClass->$name:$type"
private val MethodReference.parameters get() = parameterTypes.map(CharSequence::toString)

private fun MutableMethod.fail(what: String): Nothing = throw PatchException("$definingClass->$name: $what")
private fun MutableMethod.fourBit(vararg registers: Int) {
    if (registers.any { it > 15 }) fail("registers ${registers.toList()} do not fit a 35c call")
}

private fun <T> Iterable<T>.only(what: String): T = toList().let { it.singleOrNull() ?: throw PatchException("${it.size} $what, expected one") }

/** Writes [smali] into the empty stub [name] of [extension]. */
internal fun BytecodePatchContext.fillStub(extension: String, name: String, smali: String) {
    val stub = mutableClassDefBy(extension).methods.singleOrNull { it.name == name } ?: throw PatchException("$extension->$name is gone")
    if (stub.instructions.size > 2) throw PatchException("$extension->$name is not an empty stub")
    stub.addInstructionsChecked(0, smali)
}

/** The tab enum: the type of the builder's first parameter, checked for the names the switches use. */
internal fun BytecodePatchContext.tabEnum(): String {
    val type = MatchTabsBuilderFingerprint.method.parameterTypes[0].toString()
    val names = classDefBy(type).methods.single { it.name == "<clinit>" }.implementation!!.instructions.mapNotNull { it.stringRef() }.toSet()
    val missing = (MATCH_TABS.map { it.first } + "DETAILS").filter { it !in names }
    if (missing.isNotEmpty()) throw PatchException("the match tab enum $type has no $missing")
    return type
}

/** Where the match page's tab groups are complete: before instruction [index] of [builder] register [groups] holds the map. */
internal class MatchTabFilter(val builder: MutableMethod, val index: Int, val groups: Int, private val entryTab: FieldReference) {
    /** The body of an extension stub that reads the tab of a group's entry. */
    val tabOf
        get() = """
            check-cast p0, ${entryTab.definingClass}
            iget-object p0, p0, ${entryTab.smali}
            return-object p0
        """.trimIndent()
}

/** Finds the [MatchTabFilter] for the tab enum [tab]; look it up right before the edit, as it holds an index. */
internal fun BytecodePatchContext.matchTabFilter(tab: String): MatchTabFilter {
    val builder = MatchTabsBuilderFingerprint.method
    val code = builder.instructions.toList()
    val entrySet = code.indices.filter { index ->
        code[index].opcode == Opcode.INVOKE_VIRTUAL && code[index].methodRef()?.let { it.definingClass == "Ljava/util/LinkedHashMap;" && it.name == "entrySet" } == true
    }.only("reads of the tab groups in ${builder.definingClass}->${builder.name}")
    val groups = (code[entrySet] as FiveRegisterInstruction).registerC
    val entry = code.mapNotNull { it.methodRef()?.takeIf { ref -> ref.name == "<init>" && ref.parameters == listOf(tab, "Ljava/lang/String;") } }
        .map { it.definingClass }.distinct().only("tab entry classes")
    val entryTab = classDefBy(entry).fields.filter { it.type == tab }.only("tab fields in $entry")
    builder.fourBit(groups)
    builder.requireNoBranchTargetAt(entrySet, "match tab filter")
    return MatchTabFilter(builder, entrySet, groups, entryTab)
}

/** Links to a tab [refuses] names (an extension method taking [arguments] and answering a boolean) do nothing. */
internal fun BytecodePatchContext.refuseTabLinks(tab: String, arguments: String, refuses: String) {
    val link = MatchTabLinkFingerprint.method
    if (link.parameterTypes[0].toString() != tab) link.fail("its first parameter is not the tab")
    val scratch = link.findFreeRegister(0)
    val asked = link.implementation!!.registerCount - link.parameterTypes.size
    link.fourBit(scratch, asked)
    link.requireNoBranchTargetAt(0, "link to a hidden tab")
    link.addInstructionsWithLabelsChecked(
        0,
        """
            invoke-static { $arguments }, $refuses
            move-result v$scratch
            if-eqz v$scratch, :stock
            return-void
        """.trimIndent(),
        ExternalLabel("stock", link.getInstruction(0)),
    )
}

// The groups are filtered in the builder right before it turns them into pages, so a hidden tab looks like
// one the match does not have, which every other reader of the pages handles. The exception is the method a
// Details card uses to open another tab: it does not look whether the page has it, so it returns early for a
// hidden one.
@Suppress("unused")
val hideMatchTabs365Patch = bytecodePatch(
    name = "Hide match tabs",
    description = "Adds switches to hide tabs on the match page.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_365SCORES)

    dependsOn(scores365Controls.patch)

    extendWith(SCORES365_EXTENSION)

    execute {
        val tab = tabEnum()
        val filter = matchTabFilter(tab)
        fillStub(SCORES365_MATCH_TABS, "tabOf", filter.tabOf)
        filter.builder.addInstructionsChecked(filter.index, "invoke-static { v${filter.groups} }, $SCORES365_MATCH_TABS->hide(Ljava/util/Map;)V")
        refuseTabLinks(tab, "p1", "$SCORES365_MATCH_TABS->isHidden(Ljava/lang/Enum;)Z")

        HIDE_MATCH_TAB_FEATURES.forEach { scores365Controls.register(it) }
    }
}

// The page keeps the tab it was opened for in two fields (the activity's start tab and its view model's
// current tab) and selects it once its pages exist, or its first page when none has it. Right after the first
// build of the pages, a page opened on plain Details gets the chosen tab in both fields. Pages that already
// exist, tabs restored after a recreation and notifications keep the stock path.
@Suppress("unused")
val defaultMatchTab365Patch = bytecodePatch(
    name = "Default match tab",
    description = "Adds a setting to open match pages on the tab you choose.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_365SCORES)

    dependsOn(scores365Controls.patch)

    extendWith(SCORES365_EXTENSION)

    execute {
        val tab = tabEnum()
        val builder = MatchTabsBuilderFingerprint.method

        // 1. The fields, from the method that reads the intent.
        val intentCode = MatchPageIntentFingerprint.method.instructions.toList()
        fun after(key: String, opcode: Opcode, matches: (FieldReference) -> Boolean): FieldReference {
            val from = intentCode.indexOfFirst { it.stringRef() == key }
            return (from + 1..minOf(from + 24, intentCode.lastIndex)).firstNotNullOfOrNull { index ->
                intentCode[index].takeIf { it.opcode == opcode }?.fieldRef()?.takeIf(matches)
            } ?: throw PatchException("the match page's intent reader does not store \"$key\"")
        }
        val start = after("gc_starting_tab", Opcode.IPUT_OBJECT) { it.definingClass == GAME_CENTER && it.type == tab }
        val current = after("gc_starting_tab", Opcode.IPUT_OBJECT) { it.definingClass != GAME_CENTER && it.type == tab }
        val notification = after("isNotificationActivity", Opcode.IPUT_BOOLEAN) { it.definingClass == current.definingClass }
        val model = classDefBy(GAME_CENTER).fields.filter { it.type == current.definingClass }.only("${current.definingClass} fields in $GAME_CENTER")

        // 2. The first build: the builder's call, then the adapter and the restored tabs it checks.
        val page = MatchPageFingerprint.method
        val code = page.instructions.toList()
        val call = code.indices.filter { index ->
            code[index].methodRef()?.let { it.definingClass == builder.definingClass && it.name == builder.name && it.parameters == builder.parameterTypes.map(CharSequence::toString) } == true
        }.only("calls of the tab builder in the page's first build")
        val arguments = code[call] as FiveRegisterInstruction
        val startRead = (0 until call).lastOrNull { code[it].opcode == Opcode.IGET_OBJECT && code[it].fieldRef()?.smali == start.smali }
            ?: page.fail("the builder does not get the start tab")
        if ((code[startRead] as TwoRegisterInstruction).registerA != arguments.registerD) page.fail("the builder does not get the start tab first")
        val activity = (code[startRead] as TwoRegisterInstruction).registerB
        if (code.getOrNull(call + 1)?.opcode != Opcode.MOVE_RESULT_OBJECT) page.fail("the built pages are not kept")
        val pages = (code[call + 1] as OneRegisterInstruction).registerA
        val reads = (call + 2..minOf(call + 12, code.lastIndex)).filter { code[it].opcode == Opcode.IGET_OBJECT && code[it].fieldRef()?.definingClass == GAME_CENTER }
        if (reads.size < 2 || code[reads[0] + 1].opcode != Opcode.IF_NEZ) page.fail("it does not check for an adapter after building the pages")
        val adapter = code[reads[0]].fieldRef()!!
        val restored = code[reads[1]].fieldRef()!!
        if (restored.type != "Ljava/util/List;") page.fail("the restored tabs are not read after the adapter (${restored.smali})")

        val at = call + 2
        val value = page.findFreeRegister(at, activity, pages, arguments.registerE)
        val holder = page.findFreeRegister(at, activity, pages, arguments.registerE, value)
        page.fourBit(value, holder, activity, pages, arguments.registerE)
        page.requireNoBranchTargetAt(at, "default match tab")

        // 3. MatchTabs reads the tabs of a page.
        val pageClass = builder.instructions.mapNotNull { insn ->
            insn.methodRef()?.takeIf { it.name == "<init>" && it.parameters.size == 4 && it.parameters[1] == "Ljava/util/LinkedHashSet;" && it.parameters[2] == tab }
        }.map { it.definingClass }.distinct().only("page classes")
        val pageTabs = classDefBy(pageClass).fields.filter { it.type == "Ljava/util/LinkedHashMap;" }.only("tab maps in $pageClass")
        fillStub(
            SCORES365_MATCH_TABS, "tabsOf",
            """
                check-cast p0, $pageClass
                iget-object p0, p0, ${pageTabs.smali}
                return-object p0
            """.trimIndent(),
        )

        val v = "v$value"
        val h = "v$holder"
        val a = "v$activity"
        page.addInstructionsWithLabelsChecked(
            at,
            """
                iget-object $v, $a, ${adapter.smali}
                if-nez $v, :stock
                iget-object $v, $a, ${restored.smali}
                if-nez $v, :stock
                iget-object $h, $a, ${model.smali}
                iget-boolean $v, $h, ${notification.smali}
                if-nez $v, :stock
                iget-object $v, $a, ${start.smali}
                invoke-static { $v, v$pages, v${arguments.registerE} }, $SCORES365_MATCH_TABS->start(Ljava/lang/Enum;Ljava/util/List;Ljava/lang/Object;)Ljava/lang/Enum;
                move-result-object $v
                check-cast $v, $tab
                iput-object $v, $a, ${start.smali}
                iput-object $v, $h, ${current.smali}
            """.trimIndent(),
            ExternalLabel("stock", page.getInstruction(at)),
        )

        DEFAULT_MATCH_TAB_FEATURES.forEach { scores365Controls.register(it) }
    }
}

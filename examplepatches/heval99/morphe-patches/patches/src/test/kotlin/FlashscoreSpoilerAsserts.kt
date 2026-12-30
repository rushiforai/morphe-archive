import app.template.patches.flashscore.spoiler.CONFIG_EVENT_ID
import app.template.patches.flashscore.spoiler.DETAIL_FRAGMENTS
import app.template.patches.flashscore.spoiler.DETAIL_HEADER_HOLDER
import app.template.patches.flashscore.spoiler.DUEL_HOLDER
import app.template.patches.flashscore.spoiler.HEADER_VIEW_FIELDS
import app.template.patches.flashscore.spoiler.MATCH_TAB_FRAGMENTS
import app.template.patches.flashscore.spoiler.ON_CREATE_VIEW_PARAMS
import app.template.patches.flashscore.spoiler.PUSH_HANDLERS
import app.template.patches.flashscore.spoiler.SPOILER_FREE
import app.template.patches.flashscore.spoiler.SPOILER_NOTIFICATIONS
import app.template.patches.flashscore.spoiler.STAGE_TYPE_NAMES
import app.template.patches.flashscore.spoiler.STANDINGS_FRAGMENTS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

/**
 * Nothing writes the holder in p0 before SpoilerFree.headerView's last field read. The 2026-12-15 defect loaded each
 * index into v0, which is p0, and passed a check that every instruction names p0 or p1.
 */
private fun assertHeaderHolderKept(code: List<Instruction>, holder: Int) {
    val overwritten = code.take(code.indexOfLast { it.opcode == Opcode.IGET_OBJECT }).filter {
        it.opcode.setsRegister() && it.opcode != Opcode.CHECK_CAST && it.opcode != Opcode.IGET_OBJECT &&
            (it as OneRegisterInstruction).registerA == holder
    }
    assertTrue(overwritten.isEmpty(), "SpoilerFree.headerView overwrites the holder before its last field read: ${overwritten.map { it.opcode }}")
}

internal fun FlashscoreRun.assertSpoilerRowsMasked() {
    // Spoiler-free mode (2026-11-14): the duel row binder (found by the patch's shape) calls
    // SpoilerFree.unmaskRow(p2) first and SpoilerFree.maskRow(p1, p2) right before its only
    // return-void; the three push validators return false at entry for a marked event id; the
    // stub accessors are rewritten with the resolved R8 fields.

    val binderInsns = rowBinder.instructions()
    val binderRegs = rowBinder.implementation!!.registerCount
    assertEquals(Opcode.RETURN_VOID, binderInsns.last().opcode)
    assertEquals(1, binderInsns.count { it.opcode == Opcode.RETURN_VOID }, "the binder gained a return-void")
    val maskCall = binderInsns[binderInsns.size - 2]
    assertTrue(
        maskCall.opcode == Opcode.INVOKE_STATIC_RANGE && maskCall.callsSpoiler("maskRow") &&
            (maskCall as RegisterRangeInstruction).startRegister == binderRegs - 2 && maskCall.registerCount == 2,
        "SpoilerFree.maskRow(p1, p2) is not right before the binder's return-void",
    )
    val unmaskCall = binderInsns.first()
    assertTrue(
        unmaskCall.opcode == Opcode.INVOKE_STATIC_RANGE && unmaskCall.callsSpoiler("unmaskRow") &&
            (unmaskCall as RegisterRangeInstruction).startRegister == binderRegs - 1 && unmaskCall.registerCount == 1,
        "SpoilerFree.unmaskRow(p2) is not the binder's first instruction",
    )
    assertEquals(2, binderInsns.count { it.callsSpoiler("maskRow") || it.callsSpoiler("unmaskRow") }, "extra SpoilerFree calls in the binder")
}

internal fun FlashscoreRun.assertLegacyListsGate() {
    // The "new updater" gate (found by the call the patch put in it): SpoilerFree.legacyListsWanted()
    // at entry, true returns false (legacy lists), false falls to the unchanged stock body.
    val gateSites = appClasses.flatMap { c -> c.methods.map { c to it } }.filter { (_, m) ->
        m.implementation != null && m.instructions().any { it.callsSpoiler("legacyListsWanted") }
    }
    assertEquals(1, gateSites.size, "expected one method calling legacyListsWanted, found ${gateSites.map { "${it.first.type}->${it.second.name}" }}")
    val gate = gateSites.single().second
    val gateInsns = gate.instructions()
    assertTrue(
        gate.returnType == "Z" && gate.params() == listOf("I") && AccessFlags.PUBLIC.isSet(gate.accessFlags) &&
            AccessFlags.FINAL.isSet(gate.accessFlags) && !AccessFlags.STATIC.isSet(gate.accessFlags),
        "the new updater gate is not a public final (I)Z instance method",
    )
    val wantedCall = gateInsns[0]
    assertTrue(
        wantedCall.opcode == Opcode.INVOKE_STATIC && wantedCall.callsSpoiler("legacyListsWanted") &&
            (wantedCall as FiveRegisterInstruction).registerCount == 0 &&
            ((wantedCall as ReferenceInstruction).reference as MethodReference).let { it.returnType == "Z" && it.parameterTypes.isEmpty() },
        "legacyListsWanted()Z is not the gate's first instruction",
    )
    val wantedResult = gateInsns[1] as OneRegisterInstruction
    val gateLocal = wantedResult.registerA
    val gateRegs = gate.implementation!!.registerCount
    assertTrue(
        gateInsns[1].opcode == Opcode.MOVE_RESULT && gateLocal < gateRegs - 2,
        "the gate hook result is not in a local register (v$gateLocal of $gateRegs registers, 2 ins)",
    )
    assertTrue(
        gateInsns[2].opcode == Opcode.IF_EQZ && (gateInsns[2] as OneRegisterInstruction).registerA == gateLocal &&
            gateInsns.indexOfInstruction(gateInsns.branchTarget(2)) == 5,
        "the gate hook does not branch to the stock body at instruction 5",
    )
    assertTrue(
        gateInsns[3].opcode == Opcode.CONST_4 && (gateInsns[3] as NarrowLiteralInstruction).narrowLiteral == 0 &&
            (gateInsns[3] as OneRegisterInstruction).registerA == gateLocal &&
            gateInsns[4].opcode == Opcode.RETURN && (gateInsns[4] as OneRegisterInstruction).registerA == gateLocal,
        "the gate hook does not return false (const/4 v$gateLocal 0; return v$gateLocal)",
    )
    // Behind the label the stock body is unchanged: same opcodes, registers and references.
    val stockGate = original.values.single { it.type == gate.definingClass }.methods.single {
        it.name == gate.name && it.params() == gate.params() && it.returnType == gate.returnType
    }
    assertEquals(stockGate.implementation!!.registerCount, gateRegs, "the gate's register count changed")
    val stockShape = stockGate.instructions().map { it.shapeWithoutJump() }
    assertEquals(stockShape, gateInsns.drop(5).map { it.shapeWithoutJump() }, "the gate's stock body changed behind the hook")
    assertEquals(1, gateInsns.count { it.callsSpoiler("legacyListsWanted") })
}

/** What an instruction does, without where it jumps to: code added behind a jump moves its target. */
private fun Instruction.shapeWithoutJump() = Triple(
    opcode, (this as? OneRegisterInstruction)?.registerA, (this as? ReferenceInstruction)?.reference?.toString(),
)

internal fun FlashscoreRun.assertSpoilerStubsAndPush() {
    val configToString = config.method("toString", emptyList()).instructions()
    val eventIdAt = configToString.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == CONFIG_EVENT_ID }
    assertTrue(eventIdAt >= 0, "NotificationConfig.toString has no \"$CONFIG_EVENT_ID\"")
    val configEventId = configToString.drop(eventIdAt + 1).firstNotNullOf { insn ->
        ((insn as? ReferenceInstruction)?.reference as? FieldReference)
            ?.takeIf { insn.opcode == Opcode.IGET_OBJECT && it.definingClass == config.type && it.type == "Ljava/lang/String;" }
    }

    val eventIdStub = spoiler.method("eventId", listOf("Ljava/lang/Object;")).instructions()
    assertTrue(
        eventIdStub.size >= 4 && eventIdStub[0].opcode == Opcode.CHECK_CAST &&
            eventIdStub[1].fieldRef()?.let { it.definingClass == rowBinder.params()[0] && it.type == eventModel.type } == true &&
            eventIdStub[2].fieldRef()?.let { it.definingClass == eventModel.type && it.type == "Ljava/lang/String;" } == true &&
            eventIdStub[3].opcode == Opcode.RETURN_OBJECT,
        "SpoilerFree.eventId was not rewritten to read the row's EventModel id",
    )
    val highlightStub = spoiler.method("highlightView", listOf("Ljava/lang/Object;"))
    assertTrue(highlightStub.calls(DUEL_HOLDER, "getHighlighterHolder"), "SpoilerFree.highlightView was not rewritten")
    val styleStub = spoiler.method("neutralNameStyle", emptyList()).instructions()
    val neutralStyle = (styleStub.first() as? NarrowLiteralInstruction)?.narrowLiteral ?: 0
    assertTrue(styleStub.first().opcode == Opcode.CONST && neutralStyle != 0, "SpoilerFree.neutralNameStyle was not rewritten")

    for (type in PUSH_HANDLERS) {
        val isValid = klass(type).method("isValid", listOf(config.type))
        val gate = isValid.instructions().take(10)
        assertTrue(
            ((gate.first() as? ReferenceInstruction)?.reference as? StringReference)?.string == SPOILER_NOTIFICATIONS.id &&
                gate.any { it.opcode == Opcode.IGET_OBJECT && it.fieldRef() == configEventId } &&
                gate.any { it.callsSpoiler("blocksPush") },
            "$type.isValid does not start with the spoiler-free push gate on ${configEventId.name}",
        )
    }

    // The push id field is also the String field HandlerEventDuel.isValid logs as "eventId:".
    assertTrue(
        klass(PUSH_HANDLERS.first()).method("isValid", listOf(config.type)).instructions()
            .count { it.opcode == Opcode.IGET_OBJECT && it.fieldRef() == configEventId } >= 2,
        "HandlerEventDuel.isValid does not read ${configEventId.name} in its stock code besides the gate",
    )
    // Every kept member SpoilerFree reaches by reflection is public (getMethod/getField see only those).
    fun assertPublicGetter(type: String, name: String): String {
        val m = klass(type).methods.singleOrNull { it.name == name && it.parameterTypes.isEmpty() }
        assertTrue(m != null && AccessFlags.PUBLIC.isSet(m.accessFlags), "$type.$name() is missing or not public")
        return m!!.returnType
    }
    assertPublicGetter(DUEL_HOLDER, "getRoot")
    val eventViewType = assertPublicGetter(DUEL_HOLDER, "getEventViewHolder")
    for (name in listOf("homeName", "awayName")) {
        val field = klass(eventViewType).fields.singleOrNull { it.name == name }
        assertTrue(field != null && AccessFlags.PUBLIC.isSet(field.accessFlags), "$eventViewType.$name is missing or not public")
    }
    assertPublicGetter(assertPublicGetter(DUEL_HOLDER, "getEventExtraRowHolder"), "getExtraRowLayout")
    val indicatorsType = assertPublicGetter(DUEL_HOLDER, "getEventListIndicatorsHolder")
    assertPublicGetter(indicatorsType, "getRedCardsHome")
    assertPublicGetter(indicatorsType, "getRedCardsAway")
    // The mask reaches the extra row and the red cards through those getters.
    val spoilerStrings = spoiler.methods.filter { it.implementation != null }.flatMap { it.strings() }
    for (name in listOf("getEventExtraRowHolder", "getExtraRowLayout", "getEventListIndicatorsHolder", "getRedCardsHome", "getRedCardsAway")) {
        assertTrue(name in spoilerStrings, "SpoilerFree no longer names $name")
    }
    // Row taps keep working (2026-11-14 emulator regression): rows made long-clickable without a
    // click listener of their own get one that forwards the tap to the list's item click, and the
    // install checks for an existing listener first.
    val spoilerNested = classes.filter { it.type.startsWith(SPOILER_FREE.removeSuffix(";") + "$") }
    assertTrue(
        spoilerNested.any { c ->
            c.interfaces.contains("Landroid/view/View\$OnClickListener;") &&
                c.methods.any { it.implementation != null && it.calls("Landroid/widget/AbsListView;", "performItemClick") }
        },
        "SpoilerFree has no OnClickListener that forwards the tap to AbsListView.performItemClick",
    )
    val install = spoiler.method("installListeners", listOf("Landroid/view/View;", SPOILER_FREE.removeSuffix(";") + "\$Row;"))
    assertTrue(
        install.calls("Landroid/view/View;", "hasOnClickListeners") && install.calls("Landroid/view/View;", "setOnLongClickListener"),
        "SpoilerFree.installListeners no longer checks for an existing click listener",
    )
}

internal fun FlashscoreRun.assertSpoilerMatchPage() {
    // Spoiler-free stage C (2026-12-15): match page tabs, standings screens and the match page fragments
    // start with SpoilerFree.enterView(p0) and pass every returned view through SpoilerFree.<hook>(view); the
    // four header fillers call SpoilerFree.onHeader(p2) before every return-void. Stock registers and bodies are kept.
    fun Instruction.reg() = (this as OneRegisterInstruction).registerA
    fun assertViewHook(type: String, hook: String) {
        val patched = klass(type).method("onCreateView", ON_CREATE_VIEW_PARAMS)
        val stock = original.getValue(type).method("onCreateView", ON_CREATE_VIEW_PARAMS)
        val insns = patched.instructions()
        val stockInsns = stock.instructions()
        val registers = patched.implementation!!.registerCount
        assertEquals(stock.implementation!!.registerCount, registers, "$type.onCreateView register count changed")
        val p0 = registers - 4
        val enter = insns[0]
        val enterRef = (enter as? ReferenceInstruction)?.reference as? MethodReference
        assertTrue(
            enter.opcode == Opcode.INVOKE_STATIC_RANGE && enterRef?.definingClass == SPOILER_FREE && enterRef.name == "enterView" &&
                (enter as RegisterRangeInstruction).startRegister == p0 && enter.registerCount == 1,
            "$type.onCreateView does not start with SpoilerFree.enterView(p0)",
        )
        val returns = insns.indices.filter { insns[it].opcode == Opcode.RETURN_OBJECT }
        assertEquals(stockInsns.filter { it.opcode == Opcode.RETURN_OBJECT }.map { it.reg() }, returns.map { insns[it].reg() }, "$type.onCreateView returns other registers")
        assertEquals(1, insns.count { it.callsSpoiler("enterView") }, "$type.onCreateView: extra enterView calls")
        assertEquals(returns.size, insns.count { it.callsSpoiler(hook) }, "$type.onCreateView: $hook calls are not one per return")
        val added = mutableSetOf(0)
        for (r in returns) {
            val v = insns[r].reg()
            val call = insns[r - 2]
            val ref = (call as? ReferenceInstruction)?.reference as? MethodReference
            assertTrue(
                insns[r - 1].opcode == Opcode.MOVE_RESULT_OBJECT && insns[r - 1].reg() == v &&
                    call.opcode == Opcode.INVOKE_STATIC_RANGE && ref?.definingClass == SPOILER_FREE && ref.name == hook &&
                    ref.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;") &&
                    (call as RegisterRangeInstruction).startRegister == v && call.registerCount == 1,
                "$type.onCreateView: return v$v does not go through SpoilerFree.$hook(v$v)",
            )
            added += listOf(r - 2, r - 1)
        }
        assertEquals(stockInsns.filter { it.opcode != Opcode.NOP }.map { it.shapeWithoutJump() }, insns.indices.filter { it !in added && insns[it].opcode != Opcode.NOP }.map { insns[it].shapeWithoutJump() }, "$type.onCreateView stock body changed (alignment nops aside)")
    }
    MATCH_TAB_FRAGMENTS.forEach { assertViewHook(it, "tabView") }
    STANDINGS_FRAGMENTS.forEach { assertViewHook(it, "standingsView") }
    DETAIL_FRAGMENTS.forEach { assertViewHook(it, "detailView") }

    val fillers = appClasses.flatMap { c -> c.methods.filter { m -> m.implementation != null && m.instructions().any { it.callsSpoiler("onHeader") } } }
    assertEquals(4, fillers.size, "header fillers calling SpoilerFree.onHeader: ${fillers.map { "${it.definingClass}->${it.name}" }}")
    for (filler in fillers) {
        assertEquals(listOf("Landroid/content/Context;", "Ljava/lang/Object;", "Ljava/lang/Object;"), filler.params())
        val insns = filler.instructions()
        val stockInsns = original.getValue(filler.definingClass).methods.single { it.name == filler.name && it.params() == filler.params() }.instructions()
        assertTrue(insns.any { it.fieldRef()?.name == "homeResult" }, "${filler.definingClass}->${filler.name} does not read homeResult")
        assertEquals(filler.implementation!!.registerCount, original.getValue(filler.definingClass).methods.single { it.name == filler.name && it.params() == filler.params() }.implementation!!.registerCount)
        val p2 = filler.implementation!!.registerCount - 2
        val enter = insns[0] as? RegisterRangeInstruction
        assertTrue(insns[0].callsSpoiler("enterHeader") && enter != null && enter.startRegister == p2 && enter.registerCount == 1,
            "${filler.definingClass}->${filler.name} does not start with SpoilerFree.enterHeader(p2)")
        val calls = insns.indices.filter { insns[it].callsSpoiler("onHeader") }
        val voids = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }
        assertEquals(voids.map { it - 1 }, calls, "${filler.definingClass}->${filler.name}: SpoilerFree.onHeader() is not right before every return-void")
        assertEquals(1, insns.count { it.callsSpoiler("enterHeader") })
        assertEquals(stockInsns.filter { it.opcode != Opcode.NOP }.map { it.shapeWithoutJump() }, insns.indices.filter { it != 0 && it !in calls && insns[it].opcode != Opcode.NOP }.map { insns[it].shapeWithoutJump() }, "${filler.definingClass}->${filler.name} stock body changed")
    }
}

internal fun FlashscoreRun.assertSpoilerMatchPageStubs() {
    // The stubs: the stage type, the league chain and its three ids, the fragment arguments, the header holder and views.
    val stageStub = spoiler.method("stageType", listOf("Ljava/lang/Object;")).instructions()
    assertTrue(stageStub[0].opcode == Opcode.CHECK_CAST && stageStub[1].opcode == Opcode.IGET &&
        stageStub[1].fieldRef()?.let { it.definingClass == eventModel.type && it.type == "I" } == true && stageStub[2].opcode == Opcode.RETURN,
        "SpoilerFree.stageType was not rewritten to read EventModel's stage type")
    // That field is the one an EventModel ()Z method passes to the stage-type enum lookup (Finished = 3).
    val stageField = stageStub[1].fieldRef()!!
    assertTrue(eventModel.methods.any { m ->
        val insns = m.implementation?.instructions?.toList() ?: return@any false
        val lookup = insns.indexOfFirst { insn -> insn.opcode == Opcode.INVOKE_STATIC && ((insn as ReferenceInstruction).reference as MethodReference).parameterTypes.map(CharSequence::toString) == listOf("I") &&
            appClasses.singleOrNull { c -> c.type == (insn.reference as MethodReference).returnType }?.methods?.firstOrNull { it.name == "<clinit>" }?.strings()?.take(3) == STAGE_TYPE_NAMES }
        lookup > 0 && insns.take(lookup).lastOrNull { it.opcode == Opcode.IGET }?.fieldRef() == stageField
    }, "EventModel never passes ${stageField.name} to the stage-type lookup")
    val leagueStub = spoiler.method("eventLeague", listOf("Ljava/lang/Object;")).instructions()
    assertTrue(leagueStub.count { it.opcode == Opcode.IGET_OBJECT } == 2 && leagueStub[1].fieldRef()?.definingClass == eventModel.type, "SpoilerFree.eventLeague was not rewritten")
    val spoilerLeague = leagueStub.filter { it.opcode == Opcode.IGET_OBJECT }[1].fieldRef()!!.type
    val idFields = listOf("leagueStage", "leagueTournament", "leagueTemplate").map { name ->
        val stub = spoiler.method(name, listOf("Ljava/lang/Object;")).instructions()
        stub[1].fieldRef()?.takeIf { stub[0].opcode == Opcode.CHECK_CAST && stub[1].opcode == Opcode.IGET_OBJECT && it.definingClass == spoilerLeague && it.type == "Ljava/lang/String;" }
            ?: error("SpoilerFree.$name was not rewritten to read a $spoilerLeague String field")
    }
    assertEquals(3, idFields.map { it.name }.toSet().size, "the stage, season and template stubs read the same field")
    assertTrue(spoiler.method("fragmentArguments", listOf("Ljava/lang/Object;")).calls("Landroidx/fragment/app/Fragment;", "getArguments"), "SpoilerFree.fragmentArguments was not rewritten")
    val headerStub = spoiler.method("isDetailHeader", listOf("Ljava/lang/Object;")).instructions()
    assertTrue(headerStub[0].opcode == Opcode.INSTANCE_OF && (headerStub[0] as ReferenceInstruction).reference.toString() == DETAIL_HEADER_HOLDER, "SpoilerFree.isDetailHeader was not rewritten")
    val headerMethod = spoiler.method("headerView", listOf("Ljava/lang/Object;", "I"))
    val headerInsns = headerMethod.instructions()
    val headerViews = headerInsns.filter { it.opcode == Opcode.IGET_OBJECT }.map { it.fieldRef()!!.name }
    assertEquals(HEADER_VIEW_FIELDS, headerViews, "SpoilerFree.headerView does not read the header views in order")
    // The stub has exactly its two parameter registers (p0 = holder, p1 = index). A scratch register would be
    // p0 or an out-of-range one: it overwrote the holder and read a field from an int (found by the bytecode
    // comparison, 2026-12-15). So every instruction may only name p0 or p1, and each field read is p0.f -> p0.
    val headerRegs = headerMethod.implementation!!.registerCount
    assertEquals(2, headerRegs, "SpoilerFree.headerView register count")
    val headerP0 = headerRegs - 2
    val headerP1 = headerRegs - 1
    headerInsns.forEach { insn ->
        val a = (insn as OneRegisterInstruction).registerA
        assertTrue(a == headerP0 || a == headerP1, "SpoilerFree.headerView names register v$a (only p0 and p1 exist): ${insn.opcode}")
        if (insn.opcode == Opcode.IGET_OBJECT) {
            assertEquals(headerP0, a, "SpoilerFree.headerView field read destination")
            assertEquals(headerP0, (insn as TwoRegisterInstruction).registerB, "SpoilerFree.headerView field read source")
        }
    }
    assertHeaderHolderKept(headerInsns, headerP0)
    // The rules use the stage: rows hide via SpoilerMarks.hides and keep the record current.
    val maskRow = spoiler.method("maskRow", listOf("Ljava/lang/Object;", "Ljava/lang/Object;"))
    assertTrue(maskRow.calls(SPOILER_FREE, "remember") && maskRow.calls("Lapp/template/extension/flashscore/SpoilerMarks;", "hides"), "SpoilerFree.maskRow does not use the stage rule")
    assertTrue(spoiler.method("standingsView", listOf("Landroid/view/View;")).calls("Lapp/template/extension/flashscore/SpoilerMarks;", "hidesTable"), "SpoilerFree.standingsView does not use the table rule")
}

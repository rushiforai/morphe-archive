package app.template.patches.firefox.misc.tabs

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.firefox.shared.concreteMethod
import app.template.patches.firefox.shared.fieldRef
import app.template.patches.firefox.shared.firefoxClass
import app.template.patches.firefox.shared.insns
import app.template.patches.firefox.shared.methodRef
import app.template.patches.firefox.shared.params
import app.template.patches.firefox.shared.readClass
import app.template.patches.firefox.shared.smali
import app.template.patches.firefox.shared.typeRef
import app.template.patches.shared.Constants.COMPATIBILITY_FIREFOX
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val EXTENSION = "Lapp/template/extension/firefox/TabSearch;"
private const val CLOSE = "Lapp/template/extension/firefox/TabSearch\$Close;"

private const val SCREEN = "$TABS_TRAY/ui/tabsearch/TabSearchScreenKt;"
private const val ROW = "$TABS_TRAY/ui/tabitems/BasicTabListItemKt;"
private const val TABS_TRAY_SCREEN = "$TABS_TRAY/ui/tabstray/TabsTrayKt;"
private const val FRAGMENT = "$TABS_TRAY/ui/TabManagementFragment;"
private const val MIDDLEWARE = "$TABS_TRAY/redux/middleware/TabSearchMiddleware;"
private const val TAB = "$TABS_TRAY/data/TabsTrayItem\$Tab;"
private const val GROUP = "$TABS_TRAY/data/TabsTrayItem\$TabGroup;"
private const val ACTION = "$TABS_TRAY/redux/action/TabsTrayAction;"
private const val TABS_CHANGED = "$TABS_TRAY/redux/action/TabsTrayAction\$TabDataUpdateReceived;"
private const val QUERY_CHANGED = "$TABS_TRAY/redux/action/TabSearchAction\$SearchQueryChanged;"
private const val GROUP_TAB_CLOSED = "$TABS_TRAY/redux/action/TabGroupAction\$TabClosed;"
private const val SEARCH_STATE = "$TABS_TRAY/redux/state/TabSearchState;"

private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"
private const val LIST = "Ljava/util/List;"
private const val CONTEXT = "Landroid/content/Context;"

/** `BasicTabListItem(title, address, modifier, shape, icon, open, show the cross, close, …)`: its place is its default bit. */
private const val SHOW_CLOSE = 6
private const val ON_CLOSE = 7

/** `Scaffold(modifier, top bar, bottom bar, messages, …)`. */
private const val MESSAGES = 3
private const val MESSAGES_KEY = 0x5b72a235

/** Everything of the app the extension reads (extensions/firefox/stub), as class to "name:type". */
private val READ_BY_EXTENSION = mapOf(
    STATE to listOf("getTabSearchState:$SEARCH_STATE", "getNormalTabsState:$TABS_TRAY/redux/state/TabsTrayState\$NormalTabsState;"),
    "$TABS_TRAY/redux/state/TabsTrayState\$NormalTabsState;" to listOf("getItems:$LIST"),
    SEARCH_STATE to listOf("getQuery:$STRING"),
    TAB to listOf("getId:$STRING"),
    GROUP to listOf("getTabs:$LIST"),
)

@Suppress("unused")
val closeTabsFromSearchPatch = bytecodePatch(
    name = "Close tabs from tab search",
    description = "Adds a close button to each result of the tab search.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FIREFOX)

    dependsOn(tabManagerControllerPatch)
    extendWith("extensions/firefox.mpe")

    execute {
        // ── 1. The tab data the extension reads is still there ──────────────────────────────
        READ_BY_EXTENSION.forEach { (type, getters) ->
            val methods = readClass(type).methods.filter { it.params().isEmpty() && AccessFlags.PUBLIC.isSet(it.accessFlags) }
                .map { "${it.name}:${it.returnType}" }
            getters.filter { it !in methods }.let { if (it.isNotEmpty()) throw PatchException("$type has no $it") }
        }
        if (ACTION !in readClass(TABS_CHANGED).interfaces) throw PatchException("$TABS_CHANGED is no $ACTION")

        // ── 2. The cross: the result's row can draw one, stock leaves it out ────────────────
        addCross()

        // ── 3. Closing: the app's own "close this tab", with its undo message and questions ─
        addCloseMethod()

        // ── 4. The results follow the tabs: a closed tab goes, one that Undo brought back returns ──
        repeatSearchWhenTabsChange()

        // ── 5. The undo message: stock only draws it on the tab list, not on the search screen ──
        showMessagesOnSearchScreen()
    }
}

/** The constant [register] holds at [before], or null when the last write is something else. */
private fun Method.constantAt(before: Int, register: Int): Int? = insns().take(before)
    .lastOrNull { it.opcode.setsRegister() && it is OneRegisterInstruction && it.registerA == register }
    .let { it as? NarrowLiteralInstruction }?.narrowLiteral

private fun Instruction.range() = this as? RegisterRangeInstruction

private fun Method.fail(what: String): Nothing = throw PatchException("$definingClass->$name: $what")

private fun staticHelper(type: String, name: String, parameters: List<String>, returnType: String, registers: Int, smali: String): MutableMethod =
    ImmutableMethod(
        type, name, parameters.map { ImmutableMethodParameter(it, null, null) }, returnType,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(registers),
    ).toMutable().apply { addInstructionsWithLabelsChecked(0, smali) }

private fun BytecodePatchContext.addCross() {
    val result = firefoxClass(SCREEN).methods.singleOrNull { it.name == "TabItemSearchResult" }
        ?: throw PatchException("$SCREEN has not exactly one TabItemSearchResult")
    if (result.params().last() != TAB || !AccessFlags.STATIC.isSet(result.accessFlags)) result.fail("the tab is not the last parameter")
    val insns = result.insns()
    val draw = insns.indices.singleOrNull { insns[it].methodRef()?.let { ref -> ref.definingClass == ROW && ref.name == "BasicTabListItem" } == true }
        ?: result.fail("draws no single row")
    val row = insns[draw].methodRef()!!
    val types = row.parameterTypes.map(CharSequence::toString)
    val call = insns[draw].range()
    if (call == null || types.size != 11 || types.any { it == "J" || it == "D" } || types[SHOW_CLOSE] != "Z" ||
        types[ON_CLOSE] != types[ON_CLOSE - 2] || types.takeLast(2) != listOf("I", "I")
    ) {
        result.fail("the row takes $types")
    }
    // The row itself says which argument each left-out bit stands for.
    val body = readClass(ROW).methods.single { it.name == row.name && it.params() == types }.insns()
    val leftOut = (1 shl SHOW_CLOSE) or (1 shl ON_CLOSE)
    if (listOf(SHOW_CLOSE, ON_CLOSE).any { bit -> body.none { it.opcode.name.startsWith("and-int/lit") && (it as NarrowLiteralInstruction).narrowLiteral == 1 shl bit } } ||
        body.none { it.fieldRef()?.name == "mozac_ic_cross_24" }
    ) {
        result.fail("the row has no close button to turn on")
    }
    val show = call.startRegister + SHOW_CLOSE
    val close = call.startRegister + ON_CLOSE
    val maskRegister = call.startRegister + call.registerCount - 1
    val mask = result.constantAt(draw, maskRegister) ?: result.fail("the left-out arguments are not a constant")
    if (mask and leftOut != leftOut) result.fail("the close button is no longer left out ($mask)")

    val function = types[ON_CLOSE]
    val invoke = readClass(function).methods.singleOrNull()
    if (invoke?.name != "invoke" || invoke.params().isNotEmpty() || invoke.returnType != OBJECT) result.fail("$function is no () -> Unit")
    firefoxClass(CLOSE).interfaces.add(function)

    // The tab is still in its parameter: nothing writes there.
    val tab = result.implementation!!.registerCount - 1
    if (insns.any { it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.registerA == tab }) result.fail("the tab's parameter is reused")
    result.requireNoBranchTargetAt(draw, "Close tabs from tab search")
    result.addInstructionsChecked(
        draw,
        """
            invoke-static/range {v$tab .. v$tab}, $EXTENSION->closeButton($TAB)$CLOSE
            move-result-object v$close
            const/16 v$show, 0x1
            const/16 v$maskRegister, ${mask and leftOut.inv()}
        """,
    )
}

/** `controller.morpheCloseSearchResult(tab)`. */
private fun BytecodePatchContext.addCloseMethod() {
    val delete = concreteMethod(CONTROLLER, "handleTabDeletion", listOf(TAB))
    // R8 renames the store's base class and its action type: they are read from a stock method that uses both.
    val stock = concreteMethod(CONTROLLER, "handleDeleteSelectedTabsClicked", emptyList())
    val insns = stock.insns()
    val store = insns.firstNotNullOfOrNull { insn -> insn.fieldRef()?.takeIf { it.name == "tabsTrayStore" } } ?: stock.fail("no store")
    val getState = insns.firstNotNullOfOrNull { insn -> insn.methodRef()?.takeIf { it.name == "getState" && it.parameterTypes.isEmpty() } }
        ?: stock.fail("no getState")
    val dispatch = insns.mapNotNull { it.methodRef() }
        .singleOrNull { it.name == "dispatch" && it.definingClass == getState.definingClass && it.parameterTypes.size == 1 && it.returnType == "V" }
        ?: stock.fail("no dispatch")
    if (readClass(GROUP_TAB_CLOSED).methods.none { it.name == "<init>" && it.params() == listOf(TAB, GROUP) && AccessFlags.PUBLIC.isSet(it.accessFlags) }) {
        throw PatchException("$GROUP_TAB_CLOSED is not made of a tab and a group")
    }

    val close = ImmutableMethod(
        CONTROLLER, "morpheCloseSearchResult", listOf(ImmutableMethodParameter(TAB, null, null)), "V",
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null, MutableMethodImplementation(5),
    ).toMutable()
    close.addInstructionsWithLabelsChecked(
        0,
        """
            iget-object v0, p0, ${store.smali()}
            invoke-virtual {v0}, ${getState.smali()}
            move-result-object v1
            check-cast v1, $STATE
            invoke-static {v1, p1}, $EXTENSION->groupWithOnly($STATE$TAB)$GROUP
            move-result-object v1
            if-eqz v1, :close
            new-instance v2, $GROUP_TAB_CLOSED
            invoke-direct {v2, p1, v1}, $GROUP_TAB_CLOSED-><init>($TAB$GROUP)V
            invoke-virtual {v0, v2}, ${dispatch.smali()}
            return-void
            :close
            invoke-virtual {p0, p1}, ${delete.smali()}
            return-void
        """,
    )
    firefoxClass(CONTROLLER).methods.add(close)
}

private fun BytecodePatchContext.repeatSearchWhenTabsChange() {
    val invoke = concreteMethod(MIDDLEWARE, "invoke", List(3) { OBJECT })
    val insns = invoke.insns()
    // (store, next, action): next(action), then "is it a new query?".
    val check = insns.indices.singleOrNull { insns[it].opcode == Opcode.INSTANCE_OF && insns[it].typeRef() == QUERY_CHANGED }
        ?: invoke.fail("no single check for a new query")
    val action = (insns[check] as TwoRegisterInstruction).registerB
    val self = invoke.implementation!!.registerCount - 4
    val store = insns.firstOrNull { it.opcode == Opcode.CHECK_CAST && (it as OneRegisterInstruction).registerA == self + 1 }?.typeRef()
        ?: invoke.fail("no store")
    val getState = insnsOf(CONTROLLER, "handleDeleteSelectedTabsClicked").firstNotNullOf { insn -> insn.methodRef()?.takeIf { it.name == "getState" } }
    if (getState.definingClass != store || action != self + 3 || insns.getOrNull(check - 1)?.opcode != Opcode.INVOKE_INTERFACE ||
        insns.take(check).any { it.opcode.setsRegister() && it.opcode != Opcode.CHECK_CAST && (it as? OneRegisterInstruction)?.registerA in self..action }
    ) {
        invoke.fail("the search starts in another way")
    }
    val again = staticHelper(
        MIDDLEWARE, "morpheSearchAgain", listOf(store, ACTION), ACTION, 3,
        """
            invoke-virtual {p0}, ${getState.smali()}
            move-result-object v0
            check-cast v0, $STATE
            invoke-static {v0, p1}, $EXTENSION->queryToRepeat($STATE$OBJECT)$STRING
            move-result-object v0
            if-eqz v0, :stock
            new-instance p1, $QUERY_CHANGED
            invoke-direct {p1, v0}, $QUERY_CHANGED-><init>($STRING)V
            :stock
            return-object p1
        """,
    )
    invoke.requireNoBranchTargetAt(check, "Close tabs from tab search")
    invoke.addInstructionsChecked(
        check,
        """
            invoke-static {p1, p3}, ${again.smali()}
            move-result-object p3
        """,
    )
    firefoxClass(MIDDLEWARE).methods.add(again)
}

private fun BytecodePatchContext.insnsOf(type: String, name: String) = readClass(type).methods.single { it.name == name }.insns()

private fun BytecodePatchContext.showMessagesOnSearchScreen() {
    // How the tab list does it: Scaffold(…, snackbarHost = composableLambda(key, Host(snackbarHostState), composer), …).
    val list = readClass(TABS_TRAY_SCREEN).methods.singleOrNull { it.name == "TabsTray" }
        ?: throw PatchException("$TABS_TRAY_SCREEN has not exactly one TabsTray")
    val messages = readClass(FRAGMENT).fields.singleOrNull { it.name == "snackbarHostState" } ?: throw PatchException("$FRAGMENT has no messages")
    if (list.params().getOrNull(1) != messages.type) list.fail("takes no ${messages.type}")
    val host = list.insns().mapNotNull { it.methodRef() }
        .singleOrNull { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf(messages.type) }
        ?: list.fail("makes no single message host")

    val screen = firefoxClass(SCREEN).methods.singleOrNull { it.name == "TabSearchScreen" }
        ?: throw PatchException("$SCREEN has not exactly one TabSearchScreen")
    val insns = screen.insns()
    val inList = list.insns().filter { it.opcode == Opcode.INVOKE_STATIC_RANGE }.mapNotNull { it.methodRef()?.smali() }.toSet()
    val scaffold = insns.indices.singleOrNull { insns[it].opcode == Opcode.INVOKE_STATIC_RANGE && insns[it].methodRef()!!.smali() in inList }
        ?: screen.fail("shares no single frame with the tab list")
    val types = insns[scaffold].methodRef()!!.parameterTypes.map(CharSequence::toString)
    val content = types[MESSAGES]
    // (modifier, top bar, bottom bar, messages, button, …, composer, two masks)
    if (types.size < 8 || types.subList(1, 5).any { it != content } || types.takeLast(2) != listOf("I", "I")) screen.fail("the frame takes $types")
    val composer = types[types.size - 3]
    val makeContent = insns.mapNotNull { it.methodRef() }.distinctBy(MethodReference::smali)
        .singleOrNull { it.returnType == content && it.parameterTypes.size == 3 && it.parameterTypes[0].toString() == "I" && it.parameterTypes[2].toString() == composer }
        ?: screen.fail("makes no content")

    val call = insns[scaffold].range()!!
    val slot = call.startRegister + MESSAGES
    val last = call.startRegister + call.registerCount - 1
    val composerRegister = last - 2
    val mask = screen.constantAt(scaffold, last) ?: screen.fail("the left-out arguments are not a constant")
    if (mask and (1 shl MESSAGES) == 0 || screen.constantAt(scaffold, slot) != 0) screen.fail("the frame already has messages ($mask)")
    if (readClass(messages.type).methods.none { it.name == "<init>" && it.params().isEmpty() && AccessFlags.PUBLIC.isSet(it.accessFlags) }) {
        throw PatchException("${messages.type} cannot be made")
    }

    val helper = staticHelper(
        SCREEN, "morpheMessages", listOf(composer), content, 4,
        """
            invoke-static {}, $EXTENSION->messages()$OBJECT
            move-result-object v0
            if-nez v0, :shown
            new-instance v0, ${messages.type}
            invoke-direct {v0}, ${messages.type}-><init>()V
            :shown
            check-cast v0, ${messages.type}
            new-instance v1, ${host.definingClass}
            invoke-direct {v1, v0}, ${host.smali()}
            const v2, $MESSAGES_KEY
            invoke-static {v2, v1, p0}, ${makeContent.smali()}
            move-result-object v0
            return-object v0
        """,
    )
    screen.requireNoBranchTargetAt(scaffold, "Close tabs from tab search")
    screen.addInstructionsChecked(
        scaffold,
        """
            invoke-static/range {v$composerRegister .. v$composerRegister}, ${helper.smali()}
            move-result-object v$slot
            const/16 v$last, ${mask and (1 shl MESSAGES).inv()}
        """,
    )
    firefoxClass(SCREEN).methods.add(helper)

    // The search screen is drawn by a lambda of the tab manager's screen, which has the messages.
    val getContext = generateSequence(readClass(FRAGMENT)) { it.superclass?.let(::classDefByOrNull) }
        .flatMap { it.methods }.firstOrNull { it.name == "getContext" && it.params().isEmpty() && it.returnType == CONTEXT }
        ?: throw PatchException("$FRAGMENT has no getContext")
    val shown = staticHelper(
        FRAGMENT, "morpheSearchShown", listOf(FRAGMENT), "V", 3,
        """
            iget-object v0, p0, $FRAGMENT->snackbarHostState:${messages.type}
            invoke-virtual {p0}, ${getContext.smali()}
            move-result-object v1
            invoke-static {v0, v1}, $EXTENSION->shown($OBJECT$CONTEXT)V
            return-void
        """,
    )
    fun Method.drawsSearch() = insns().any { it.methodRef()?.let { ref -> ref.definingClass == SCREEN && ref.name == screen.name } == true }
    val owners = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.fields.any { it.type == FRAGMENT } && classDef.methods.any { it.drawsSearch() }) owners += classDef.type
    }
    val owner = owners.singleOrNull() ?: throw PatchException("The search screen is drawn by $owners")
    val drawn = firefoxClass(owner).methods.single { it.drawsSearch() }
    val drawnInsns = drawn.insns()
    val load = drawnInsns.indices.singleOrNull { drawnInsns[it].opcode == Opcode.IGET_OBJECT && drawnInsns[it].fieldRef()?.type == FRAGMENT }
        ?: drawn.fail("no single read of the fragment")
    val fragment = (drawnInsns[load] as TwoRegisterInstruction).registerA
    drawn.requireNoBranchTargetAt(load + 1, "Close tabs from tab search")
    drawn.addInstructionsChecked(load + 1, "invoke-static/range {v$fragment .. v$fragment}, ${shown.smali()}")
    firefoxClass(FRAGMENT).methods.add(shown)
}

package app.template.patches.firefox.misc.tabs

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.firefox.shared.concreteMethod
import app.template.patches.firefox.shared.fieldRef
import app.template.patches.firefox.shared.firefoxClass
import app.template.patches.firefox.shared.implementersOf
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
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val EXTENSION = "Lapp/template/extension/firefox/CloseDuplicateTabs;"
private const val CLICK = "Lapp/template/extension/firefox/CloseDuplicateTabs\$Click;"

private const val TOOLBAR = "$TABS_TRAY/ui/fab/TabManagerFloatingToolbarKt;"
private const val PAGE = "$TABS_TRAY/redux/state/Page;"

private const val TAG_PREFIX = "tabstray.banner.threeDotButton."
private const val STOCK_ENTRY = "${TAG_PREFIX}tabSettings"
private const val ICON = "mozac_ic_cross_24"

private const val MENU_HELPER = "morpheWithDuplicatesEntry"
private const val CLOSE_METHOD = "morpheCloseDuplicateTabs"
private const val LIST = "Ljava/util/List;"
private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"

/** Everything of the app the extension reads (extensions/firefox/stub), as class to "name:type". */
private val READ_BY_EXTENSION = mapOf(
    STATE to listOf(
        "getSelectedPage:$PAGE",
        "getSelectedTabId:$STRING",
        "getNormalTabsState:$TABS_TRAY/redux/state/TabsTrayState\$NormalTabsState;",
        "getInactiveTabs:$TABS_TRAY/redux/state/TabsTrayState\$InactiveTabsState;",
        "getPrivateBrowsing:$TABS_TRAY/redux/state/TabsTrayState\$PrivateBrowsingState;",
    ),
    "$TABS_TRAY/redux/state/TabsTrayState\$NormalTabsState;" to listOf("getItems:$LIST"),
    "$TABS_TRAY/redux/state/TabsTrayState\$InactiveTabsState;" to listOf("getTabs:$LIST"),
    "$TABS_TRAY/redux/state/TabsTrayState\$PrivateBrowsingState;" to listOf("getTabs:$LIST", "isLocked:Z"),
    "$TABS_TRAY/data/TabsTrayItem\$Tab;" to listOf("getId:$STRING", "getUrl:$STRING", "getLastAccess:J", "isMediaActive:Z"),
    "$TABS_TRAY/data/TabsTrayItem\$TabGroup;" to listOf("getTabs:$LIST"),
)

@Suppress("unused")
val closeDuplicateTabsPatch = bytecodePatch(
    name = "Close duplicate tabs",
    description = "Adds an option to the tab list menu that closes tabs with the same address.",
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
        listOf("NormalTabs", "PrivateTabs").forEach { page ->
            if (readClass(PAGE).fields.none { it.name == page && it.type == PAGE }) throw PatchException("$PAGE has no $page")
        }

        // ── 2. Closing: the app's own bulk close and its undo message, like "close selected tabs" ──
        addCloseMethod()

        // ── 3. The menu entry ───────────────────────────────────────────────────────────────
        addMenuEntry()
    }
}

/** `controller.morpheCloseDuplicateTabs()`: asks the extension for the ids as the tabs are now, closes them, shows undo. */
private fun BytecodePatchContext.addCloseMethod() {
    // R8 renames the store's base class, the use cases and the function type: they are read from the stock bulk close.
    val stock = concreteMethod(CONTROLLER, "handleDeleteSelectedTabsClicked", emptyList())
    val insns = stock.insns()
    fun missing(what: String): Nothing = throw PatchException("$CONTROLLER->${stock.name}: $what not found")

    val store = insns.firstNotNullOfOrNull { insn -> insn.fieldRef()?.takeIf { it.name == "tabsTrayStore" } } ?: missing("the store")
    val getState = insns.firstNotNullOfOrNull { insn ->
        insn.methodRef()?.takeIf { insn.opcode == Opcode.INVOKE_VIRTUAL && it.name == "getState" && it.parameterTypes.isEmpty() }
    } ?: missing("getState")
    val useCases = insns.indices.singleOrNull { insns[it].opcode == Opcode.IGET_OBJECT && insns[it].fieldRef()?.name == "tabsUseCases" }
        ?: missing("the tab use cases")
    // tabsUseCases.<lazy>.getValue() as RemoveTabsUseCase
    val lazy = insns.getOrNull(useCases + 1)?.takeIf { it.opcode == Opcode.IGET_OBJECT }?.fieldRef()
        ?.takeIf { it.definingClass == insns[useCases].fieldRef()!!.type } ?: missing("the lazy use case")
    val getValue = insns.getOrNull(useCases + 2)?.takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }?.methodRef()
        ?.takeIf { it.parameterTypes.isEmpty() && it.returnType == OBJECT } ?: missing("the lazy value")
    val removeTabs = insns.getOrNull(useCases + 4)?.takeIf { it.opcode == Opcode.CHECK_CAST }?.typeRef() ?: missing("the use case type")
    val remove = insns.mapNotNull { it.methodRef() }
        .singleOrNull { it.definingClass == removeTabs && it.parameterTypes.map(CharSequence::toString) == listOf(LIST, "Ljava/util/Set;") && it.returnType == "V" }
        ?: missing("the bulk close")
    val undo = insns.indices.singleOrNull { insns[it].fieldRef()?.name == "showUndoSnackbarForMultipleTabs" } ?: missing("the undo message")
    val showUndo = insns.getOrNull(undo + 1)?.takeIf { it.opcode == Opcode.INVOKE_INTERFACE }?.methodRef()
        ?.takeIf { it.parameterTypes.map(CharSequence::toString) == listOf(OBJECT, OBJECT) && it.returnType == OBJECT }
        ?: missing("the undo call")
    // (private?, how many), in that order: both are boxed right before, so swapped arguments would crash.
    val boxed = insns.subList(useCases, undo).mapNotNull { it.methodRef() }.filter { it.name == "valueOf" }.map { it.definingClass }
    if (boxed != listOf("Ljava/lang/Boolean;", "Ljava/lang/Integer;")) throw PatchException("The undo message takes $boxed")

    val close = ImmutableMethod(
        CONTROLLER, CLOSE_METHOD, emptyList(), "V",
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null, MutableMethodImplementation(5),
    ).toMutable()
    // The selected tab is never closed, so there is no next tab to choose: nothing to exclude (the empty set).
    close.addInstructionsWithLabelsChecked(
        0,
        """
            iget-object v0, p0, ${store.smali()}
            invoke-virtual {v0}, ${getState.smali()}
            move-result-object v0
            check-cast v0, $STATE
            invoke-static {v0}, $EXTENSION->tabsToClose($STATE)$LIST
            move-result-object v1
            invoke-interface {v1}, $LIST->isEmpty()Z
            move-result v2
            if-nez v2, :nothing
            iget-object v2, p0, ${insns[useCases].fieldRef()!!.smali()}
            iget-object v2, v2, ${lazy.smali()}
            invoke-virtual {v2}, ${getValue.smali()}
            move-result-object v2
            check-cast v2, $removeTabs
            invoke-static {}, Ljava/util/Collections;->emptySet()Ljava/util/Set;
            move-result-object v3
            invoke-virtual {v2, v1, v3}, ${remove.smali()}
            invoke-static {v0}, $EXTENSION->onPrivatePage($STATE)Z
            move-result v0
            invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
            move-result-object v0
            invoke-interface {v1}, $LIST->size()I
            move-result v1
            invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v1
            iget-object v2, p0, ${insns[undo].fieldRef()!!.smali()}
            invoke-interface {v2, v0, v1}, ${showUndo.smali()}
            :nothing
            return-void
        """,
    )
    firefoxClass(CONTROLLER).methods.add(close)
}

/** The tab manager's three-dot menu is a List of entries that one composable builds: it gets one more. */
private fun BytecodePatchContext.addMenuEntry() {
    val actions = firefoxClass(TOOLBAR).methods.singleOrNull { it.name == "FloatingToolbarActions" }
        ?: throw PatchException("$TOOLBAR has not exactly one FloatingToolbarActions")
    val insns = actions.insns()
    fun fail(what: String): Nothing = throw PatchException("$TOOLBAR->${actions.name}: $what")

    // How the stock entries are made: IconItem(Text, drawable, test tag, Text.String?, () -> Unit, which arguments are left out).
    val tag = insns.indices.singleOrNull { ((insns[it] as? ReferenceInstruction)?.reference as? StringReference)?.string == STOCK_ENTRY }
        ?: fail("no single $STOCK_ENTRY")
    val made = (tag until insns.size).first { insns[it].methodRef()?.name == "<init>" }
    val entry = insns[made].methodRef()!!
    val parts = entry.parameterTypes.map(CharSequence::toString)
    if (insns[made].opcode != Opcode.INVOKE_DIRECT_RANGE || parts.size != 6 || parts[1] != "I" || parts[2] != STRING || parts[5] != "I") {
        fail("the entries are made with $parts")
    }
    val (text, function) = parts[0] to parts[4]
    val maskRegister = (insns[made] as RegisterRangeInstruction).let { it.startRegister + it.registerCount - 1 }
    val mask = (made - 1 downTo 0).map { insns[it] }
        .first { it.opcode.setsRegister() && it is OneRegisterInstruction && it.registerA == maskRegister }
        .let { it as? NarrowLiteralInstruction }?.narrowLiteral ?: fail("the left-out arguments are not a constant")
    val plainText = implementersOf(text).singleOrNull { type -> readClass(type).methods.any { it.isConstructor(STRING) } }
        ?: fail("no single plain text type for $text")
    val drawables = insns.mapNotNull { it.fieldRef() }.first { it.name == "mozac_ic_settings_24" }.definingClass
    if (readClass(drawables).fields.none { it.name == ICON && it.type == "I" }) fail("$drawables has no $ICON")

    // The extension's click becomes one of the app's click functions.
    val invoke = readClass(function).methods.singleOrNull()
    if (invoke?.name != "invoke" || invoke.params().isNotEmpty() || invoke.returnType != OBJECT) fail("$function is no () -> Unit")
    firefoxClass(CLICK).interfaces.add(function)

    val helper = ImmutableMethod(
        TOOLBAR, MENU_HELPER,
        listOf(STATE, LIST).map { ImmutableMethodParameter(it, null, null) }, LIST,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(9),
    ).toMutable()
    helper.addInstructionsWithLabelsChecked(
        0,
        """
            invoke-static {p0}, $EXTENSION->label($STATE)$STRING
            move-result-object v0
            if-eqz v0, :stock
            new-instance v1, $plainText
            invoke-direct {v1, v0}, $plainText-><init>($STRING)V
            sget v2, $drawables->$ICON:I
            const-string v3, "${TAG_PREFIX}closeDuplicateTabs"
            const/4 v4, 0x0
            sget-object v5, $CLICK->INSTANCE:$CLICK
            const/16 v6, $mask
            new-instance v0, ${entry.definingClass}
            invoke-direct/range {v0 .. v6}, ${entry.smali()}
            invoke-static {p1, v0}, $EXTENSION->withEntry($LIST$OBJECT)$LIST
            move-result-object p1
            :stock
            return-object p1
        """,
    )

    // The finished list goes with the state into the lambda that draws the buttons: hand it over with our entry.
    val drawn = insns.indices.singleOrNull { i ->
        val call = insns[i].methodRef()
        call?.name == "<init>" && call.parameterTypes.firstOrNull()?.toString() == STATE && call.parameterTypes.last().toString() == LIST
    } ?: fail("the menu list goes into no single lambda")
    val call = insns[drawn] as? RegisterRangeInstruction ?: fail("the lambda takes no register range")
    // All parameters are objects, so each has one register after the new lambda's own.
    if (insns[drawn].methodRef()!!.parameterTypes.any { it.toString() in listOf("J", "D") }) fail("the lambda takes a wide value")
    val state = call.startRegister + 1
    val list = call.startRegister + call.registerCount - 1
    actions.requireNoBranchTargetAt(drawn, "Close duplicate tabs")
    actions.addInstructionsChecked(
        drawn,
        """
            invoke-static {v$state, v$list}, ${helper.smali()}
            move-result-object v$list
        """,
    )
    firefoxClass(TOOLBAR).methods.add(helper)
}

private fun Method.isConstructor(vararg parameters: String) = name == "<init>" && params() == parameters.toList()

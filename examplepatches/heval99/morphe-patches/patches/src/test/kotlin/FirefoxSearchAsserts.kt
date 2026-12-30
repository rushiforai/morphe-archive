import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

private const val TRAY = "Lorg/mozilla/fenix/tabstray"
private const val CONTROLLER = "$TRAY/controller/DefaultTabManagerController;"
private const val STATE = "$TRAY/redux/state/TabsTrayState;"
private const val TAB = "$TRAY/data/TabsTrayItem\$Tab;"
private const val GROUP = "$TRAY/data/TabsTrayItem\$TabGroup;"
private const val SCREEN = "$TRAY/ui/tabsearch/TabSearchScreenKt;"
private const val ROW = "$TRAY/ui/tabitems/BasicTabListItemKt;"
private const val FRAGMENT = "$TRAY/ui/TabManagementFragment;"
private const val MIDDLEWARE = "$TRAY/redux/middleware/TabSearchMiddleware;"
private const val QUERY_CHANGED = "$TRAY/redux/action/TabSearchAction\$SearchQueryChanged;"
private const val TAB_CLOSED = "$TRAY/redux/action/TabGroupAction\$TabClosed;"
private const val SEARCH = "Lapp/template/extension/firefox/TabSearch;"
private const val CLOSE = "Lapp/template/extension/firefox/TabSearch\$Close;"
private const val STRING = "Ljava/lang/String;"
private const val OBJECT = "Ljava/lang/Object;"

/** "Close tabs from tab search": the cross, its tap, the refreshed results and the undo message on the search screen. */
internal fun assertSearchCloseButtons(classes: Collection<ClassDef>, classDef: (String) -> ClassDef) {
    assertEquals(false, app.template.patches.firefox.misc.tabs.closeTabsFromSearchPatch.default, "Manager default")
    val screen = classDef(SCREEN)

    // ── 1. The row gets "show the close button" and its tap; both were left out in stock ──
    val result = screen.methods.single { it.name == "TabItemSearchResult" }
    val stock = stockOf(result).instructions()
    val draw = stock.indices.single { stock[it].methodRef()?.name == "BasicTabListItem" }
    val row = stock[draw].methodRef()!!
    val function = row.params()[7]
    assertEquals(listOf("Z", function, "I", "I"), row.params().let { listOf(it[6], it[5], it[9], it[10]) }, "the row's arguments")
    val first = (stock[draw] as RegisterRangeInstruction).startRegister
    val tab = stockOf(result).implementation!!.registerCount - 1
    assertEquals(TAB, result.params().last(), "the last parameter")
    assertEquals(200, constantBefore(stockOf(result), draw, first + 10), "the arguments the stock row leaves out: shape (8), show the cross (64), close (128)")
    assertInserted(
        "search result",
        result,
        mapOf(
            draw to listOf(
                "invoke-static/range v$tab..+1 $SEARCH->closeButton($TAB)$CLOSE",
                "move-result-object v${first + 7}",
                "const/16 v${first + 6} #1",
                "const/16 v${first + 10} #8",
            ),
        ),
        takesJumps = false,
    )
    // What the bits mean, from the row: bit 64 replaces the boolean, and the boolean decides about the cross.
    val body = classDef(ROW).methods.single { it.name == "BasicTabListItem" }
    val insns = body.instructions()
    val parameter = body.implementation!!.registerCount - 11
    val masks = insns.filter { it.opcode == Opcode.AND_INT_LIT8 || it.opcode == Opcode.AND_INT_LIT16 }.map { (it as NarrowLiteralInstruction).narrowLiteral }
    assertTrue(64 in masks && 128 in masks, "the row's default bits: $masks")
    val shown = insns.indices.first { insns[it].opcode == Opcode.MOVE_FROM16 && (insns[it] as TwoRegisterInstruction).registerB == parameter + 6 }
    assertEquals("a", insns[shown + 1].methodRef()?.name.takeIf { insns[shown + 1].methodRef()?.params() == listOf("Z") } ?: "", "the boolean is not compared")
    val used = insns.indices.last { insns[it].opcode == Opcode.MOVE_FROM16 && (insns[it] as TwoRegisterInstruction).registerB == parameter + 6 && it < insns.indexOfFirst { insn -> insn.fieldRef()?.name == "mozac_ic_cross_24" } }
    val flag = (insns[used] as TwoRegisterInstruction).registerA
    val cross = insns.indexOfFirst { it.fieldRef()?.name == "mozac_ic_cross_24" }
    assertTrue(
        (used until cross).any { insns[it].opcode == Opcode.IF_EQZ && (insns[it] as OneRegisterInstruction).registerA == flag && branchTargetOf(insns, it) > cross },
        "the boolean does not decide about the cross",
    )

    // ── 2. The tap is one of the app's click functions and reaches the controller ──
    val close = classDef(CLOSE)
    assertTrue(function in close.interfaces, "the tap is no $function")
    assertTrue(close.method("invoke", emptyList()).instructions().any { it.methodRef()?.toString() == "$CONTROLLER->morpheCloseSearchResult($TAB)V" }, "the tap closes nothing")

    // ── 3. Closing: the only tab of a group asks first, every other tab is closed like in the tab list ──
    val controller = classDef(CONTROLLER)
    val model = controller.method("handleDeleteSelectedTabsClicked", emptyList()).instructions()
    val store = model.first { it.fieldRef()?.name == "tabsTrayStore" }.fieldRef()
    val getState = model.first { it.methodRef()?.name == "getState" }.methodRef()!!
    val dispatch = model.first { it.methodRef()?.name == "dispatch" }.methodRef()
    val closeResult = controller.method("morpheCloseSearchResult", listOf(TAB))
    assertTrue(AccessFlags.PUBLIC.isSet(closeResult.accessFlags) && !closeResult.isStatic(), "the tap cannot call the close method")
    assertEquals(
        listOf(
            "iget-object v0 v3 $store",
            "invoke-virtual[0] $getState",
            "move-result-object v1",
            "check-cast v1 $STATE",
            "invoke-static[1, 4] $SEARCH->groupWithOnly($STATE$TAB)$GROUP",
            "move-result-object v1",
            "if-eqz v1",
            "new-instance v2 $TAB_CLOSED",
            "invoke-direct[2, 4, 1] $TAB_CLOSED-><init>($TAB$GROUP)V",
            "invoke-virtual[0, 2] $dispatch",
            "return-void",
            "invoke-virtual[3, 4] $CONTROLLER->handleTabDeletion($TAB)V",
            "return-void",
        ),
        closeResult.code(),
        "close a search result",
    )
    assertEquals(11, branchTargetOf(closeResult.instructions(), 6), "a tab outside a group is not closed")
    val delete = controller.method("handleTabDeletion", listOf(TAB))
    assertEquals(stockOf(delete).code(), delete.code(), "the app's own close changed")

    // ── 4. When the tabs change, the search runs again with the same text ──
    val middleware = classDef(MIDDLEWARE)
    val invoke = middleware.method("invoke", List(3) { OBJECT })
    val middle = stockOf(invoke).instructions()
    val check = middle.indices.single { middle[it].opcode == Opcode.INSTANCE_OF && middle[it].typeRef() == QUERY_CHANGED }
    val self = stockOf(invoke).implementation!!.registerCount - 4
    assertEquals(self + 3, (middle[check] as TwoRegisterInstruction).registerB, "the action's register")
    assertInserted(
        "tab search",
        invoke,
        mapOf(
            check to listOf(
                "invoke-static[${self + 1}, ${self + 3}] $MIDDLEWARE->morpheSearchAgain(${getState.definingClass}$TRAY/redux/action/TabsTrayAction;)$TRAY/redux/action/TabsTrayAction;",
                "move-result-object v${self + 3}",
            ),
        ),
        takesJumps = false,
    )
    val again = middleware.methods.single { it.name == "morpheSearchAgain" }
    assertEquals(
        listOf(
            "invoke-virtual[1] $getState",
            "move-result-object v0",
            "check-cast v0 $STATE",
            "invoke-static[0, 2] $SEARCH->queryToRepeat($STATE$OBJECT)$STRING",
            "move-result-object v0",
            "if-eqz v0",
            "new-instance v2 $QUERY_CHANGED",
            "invoke-direct[2, 0] $QUERY_CHANGED-><init>($STRING)V",
            "return-object v2",
        ),
        again.code(),
        "search again",
    )
    assertEquals(8, branchTargetOf(again.instructions(), 5), "without a search the action changes")

    // ── 5. The search screen draws the tab manager's messages, as the tab list does ──
    val open = screen.methods.single { it.name == "TabSearchScreen" }
    val frames = stockOf(open).instructions()
    val list = classDef("$TRAY/ui/tabstray/TabsTrayKt;").methods.single { it.name == "TabsTray" }
    val messages = list.params()[1]
    val listCode = list.instructions()
    val host = listCode.single { it.methodRef()?.let { ref -> ref.name == "<init>" && ref.params() == listOf(messages) } == true }.methodRef()!!
    val frame = listCode.last { it.opcode == Opcode.INVOKE_STATIC_RANGE && it.methodRef()!!.params().count { type -> type == it.methodRef()!!.params()[3] } >= 5 }.methodRef()!!
    val at = frames.indices.single { frames[it].methodRef() == frame }
    val range = frames[at] as RegisterRangeInstruction
    val last = range.startRegister + range.registerCount - 1
    val content = frame.params()[3]
    val composer = frame.params()[frame.params().size - 3]
    assertEquals(509, constantBefore(stockOf(open), at, last), "the frame's left-out arguments")
    assertInserted(
        "search screen",
        open,
        mapOf(
            at to listOf(
                "invoke-static/range v${last - 2}..+1 $SCREEN->morpheMessages($composer)$content",
                "move-result-object v${range.startRegister + 3}",
                "const/16 v$last #501",
            ),
        ),
        takesJumps = false,
    )
    val makeContent = frames.first { it.methodRef()?.let { ref -> ref.returnType == content && ref.params().firstOrNull() == "I" } == true }.methodRef()
    val helper = screen.methods.single { it.name == "morpheMessages" }
    val key = (helper.instructions().first { it.opcode == Opcode.CONST } as NarrowLiteralInstruction).narrowLiteral
    assertEquals(
        listOf(
            "invoke-static[] $SEARCH->messages()$OBJECT",
            "move-result-object v0",
            "if-nez v0",
            "new-instance v0 $messages",
            "invoke-direct[0] $messages-><init>()V",
            "check-cast v0 $messages",
            "new-instance v1 ${host.definingClass}",
            "invoke-direct[1, 0] $host",
            "const v2 #$key",
            "invoke-static[2, 1, 3] $makeContent",
            "move-result-object v0",
            "return-object v0",
        ),
        helper.code(),
        "the messages of the search screen",
    )
    assertEquals(5, branchTargetOf(helper.instructions(), 2), "the tab manager's own messages are not used")

    // ── 6. They are the open tab manager's, handed over right before the search screen is drawn ──
    val drawer = classes.flatMap { it.methods }.single { it.definingClass.startsWith("Lapp/").not() && it.implementation != null && it.instructions().any { insn -> insn.methodRef()?.toString()?.startsWith("$FRAGMENT->morpheSearchShown(") == true } }
    val before = stockOf(drawer).instructions()
    val load = before.indices.single { before[it].opcode == Opcode.IGET_OBJECT && before[it].fieldRef()?.type == FRAGMENT }
    assertTrue(before.drop(load).any { it.methodRef()?.let { ref -> ref.definingClass == SCREEN && ref.name == "TabSearchScreen" } == true }, "this does not draw the search screen")
    val fragment = (before[load] as TwoRegisterInstruction).registerA
    assertInserted("search destination", drawer, mapOf(load + 1 to listOf("invoke-static/range v$fragment..+1 $FRAGMENT->morpheSearchShown($FRAGMENT)V")), takesJumps = false)
    val handOver = classDef(FRAGMENT).methods.single { it.name == "morpheSearchShown" }.code()
    assertEquals("iget-object v0 v2 $FRAGMENT->snackbarHostState:$messages", handOver[0])
    assertTrue(handOver[1].startsWith("invoke-virtual[2] ") && handOver[1].endsWith("->getContext()Landroid/content/Context;"), handOver[1])
    assertEquals(listOf("move-result-object v1", "invoke-static[0, 1] $SEARCH->shown(${OBJECT}Landroid/content/Context;)V", "return-void"), handOver.drop(2))
}

private fun constantBefore(method: Method, index: Int, register: Int): Int? = method.instructions().take(index)
    .last { it.opcode.setsRegister() && it is OneRegisterInstruction && it.registerA == register }
    .let { it as? NarrowLiteralInstruction }?.narrowLiteral

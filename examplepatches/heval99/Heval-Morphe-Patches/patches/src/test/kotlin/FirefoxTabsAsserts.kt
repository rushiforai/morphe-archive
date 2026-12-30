import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

private const val CONTROLLER = "Lorg/mozilla/fenix/tabstray/controller/DefaultTabManagerController;"
private const val TOOLBAR = "Lorg/mozilla/fenix/tabstray/ui/fab/TabManagerFloatingToolbarKt;"
private const val STATE = "Lorg/mozilla/fenix/tabstray/redux/state/TabsTrayState;"
private const val EXTENSION = "Lapp/template/extension/firefox/CloseDuplicateTabs;"
private const val CLICK = "Lapp/template/extension/firefox/CloseDuplicateTabs\$Click;"
private const val LIST = "Ljava/util/List;"

/** "Close duplicate tabs": one more menu entry, whose tap closes tabs with the app's own bulk close and undo message. */
internal fun assertDuplicatesEntry(classDef: (String) -> ClassDef) {
    assertEquals(false, app.template.patches.firefox.misc.tabs.closeDuplicateTabsPatch.default, "Manager default")
    // ── 1. The finished menu list passes through the helper on its way into the lambda that draws it ──
    val toolbar = classDef(TOOLBAR)
    val actions = toolbar.methods.single { it.name == "FloatingToolbarActions" }
    val stock = stockOf(actions).instructions()
    val drawn = stock.indices.single { i ->
        stock[i].methodRef()?.let { it.name == "<init>" && it.params().firstOrNull() == STATE && it.params().last() == LIST } == true
    }
    val range = stock[drawn] as RegisterRangeInstruction
    assertEquals(stock[drawn].methodRef()!!.params().size + 1, range.registerCount, "the lambda's registers")
    val state = range.startRegister + 1
    val list = range.startRegister + range.registerCount - 1
    assertInserted(
        "tab manager menu",
        actions,
        mapOf(drawn to listOf("invoke-static[$state, $list] $TOOLBAR->morpheWithDuplicatesEntry($STATE$LIST)$LIST", "move-result-object v$list")),
        takesJumps = false,
    )

    // ── 2. The entry is made like the stock "Tab settings" one ──
    val tag = stock.indices.single { stock[it].stringRef() == "tabstray.banner.threeDotButton.tabSettings" }
    val made = stock.drop(tag).first { it.methodRef()?.name == "<init>" }
    val entry = made.methodRef()!!
    val (text, _, _, _, function) = entry.params()
    val icons = stock.first { it.fieldRef()?.name == "mozac_ic_settings_24" }.fieldRef()!!.definingClass
    val helper = toolbar.methods.single { it.name == "morpheWithDuplicatesEntry" }
    val insns = helper.instructions()
    assertTrue(helper.isStatic() && AccessFlags.PUBLIC.isSet(helper.accessFlags), "the menu helper is not public static")
    val plainText = insns.first { it.opcode == Opcode.NEW_INSTANCE }.typeRef()!!
    assertTrue(text in classDef(plainText).interfaces, "$plainText is no $text")
    assertTrue("String(value=" in classDef(plainText).method("toString", emptyList()).strings(), "$plainText is not the app's plain text")
    assertEquals(
        listOf(
            "invoke-static[7] $EXTENSION->label($STATE)Ljava/lang/String;",
            "move-result-object v0",
            "if-eqz v0",
            "new-instance v1 $plainText",
            "invoke-direct[1, 0] $plainText-><init>(Ljava/lang/String;)V",
            "sget v2 $icons->mozac_ic_cross_24:I",
            "const-string v3 tabstray.banner.threeDotButton.closeDuplicateTabs",
            "const/4 v4 #0",
            "sget-object v5 $CLICK->INSTANCE:$CLICK",
            "const/16 v6 #52",
            "new-instance v0 ${entry.definingClass}",
            "invoke-direct/range v0..+7 $entry",
            "invoke-static[8, 0] $EXTENSION->withEntry(${LIST}Ljava/lang/Object;)$LIST",
            "move-result-object v8",
            "return-object v8",
        ),
        helper.code(),
        "the menu helper",
    )
    assertEquals(insns.lastIndex, branchTargetOf(insns, 2), "without duplicates the stock list is not returned")
    // 52: level, supporting text and enabled keep their defaults, as in the stock entry.
    val mask = (made as RegisterRangeInstruction).let { it.startRegister + it.registerCount - 1 }
    val stockMask = stock.take(tag).last { it.opcode.setsRegister() && it is OneRegisterInstruction && it.registerA == mask }
    assertEquals(52, (stockMask as? NarrowLiteralInstruction)?.narrowLiteral, "the stock entry's left-out arguments")

    // ── 3. The tap is one of the app's click functions and reaches the open tab manager's controller ──
    val click = classDef(CLICK)
    assertTrue(function in click.interfaces, "the click is no $function")
    assertTrue(click.method("invoke", emptyList()).instructions().calls(CONTROLLER, "morpheCloseDuplicateTabs"), "the click closes nothing")
    val controller = classDef(CONTROLLER)
    val constructor = controller.methods.single { it.name == "<init>" }
    val self = constructor.implementation!!.registerCount - constructor.params().size - 1
    assertInserted(
        "tab manager controller",
        constructor,
        mapOf(stockOf(constructor).instructions().lastIndex to listOf("invoke-static/range v$self..+1 Lapp/template/extension/firefox/TabManager;->opened($CONTROLLER)V")),
        takesJumps = false,
    )

    // ── 4. Closing: the calls of the stock "close selected tabs", which stays as it is ──
    val closeSelected = controller.method("handleDeleteSelectedTabsClicked", emptyList())
    assertEquals(stockOf(closeSelected).code(), closeSelected.code(), "close selected tabs changed")
    val model = closeSelected.instructions()
    fun field(name: String) = model.first { it.fieldRef()?.name == name }.fieldRef()!!
    val useCases = model.indexOfFirst { it.fieldRef()?.name == "tabsUseCases" }
    val removeTabs = model[useCases + 4].typeRef()!!
    val remove = model.single { it.methodRef()?.definingClass == removeTabs }.methodRef()!!
    assertEquals(listOf(LIST, "Ljava/util/Set;"), remove.params(), "the bulk close")
    val showUndo = model[model.indexOfFirst { it.fieldRef()?.name == "showUndoSnackbarForMultipleTabs" } + 1].methodRef()!!
    val close = controller.method("morpheCloseDuplicateTabs", emptyList())
    assertTrue(AccessFlags.PUBLIC.isSet(close.accessFlags) && !close.isStatic(), "the click cannot call the close method")
    assertEquals(
        listOf(
            "iget-object v0 v4 ${field("tabsTrayStore")}",
            "invoke-virtual[0] ${model.first { it.methodRef()?.name == "getState" }.methodRef()}",
            "move-result-object v0",
            "check-cast v0 $STATE",
            "invoke-static[0] $EXTENSION->tabsToClose($STATE)$LIST",
            "move-result-object v1",
            "invoke-interface[1] $LIST->isEmpty()Z",
            "move-result v2",
            "if-nez v2",
            "iget-object v2 v4 ${field("tabsUseCases")}",
            "iget-object v2 v2 ${model[useCases + 1].fieldRef()}",
            "invoke-virtual[2] ${model[useCases + 2].methodRef()}",
            "move-result-object v2",
            "check-cast v2 $removeTabs",
            "invoke-static[] Ljava/util/Collections;->emptySet()Ljava/util/Set;",
            "move-result-object v3",
            "invoke-virtual[2, 1, 3] $remove",
            "invoke-static[0] $EXTENSION->onPrivatePage($STATE)Z",
            "move-result v0",
            "invoke-static[0] Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;",
            "move-result-object v0",
            "invoke-interface[1] $LIST->size()I",
            "move-result v1",
            "invoke-static[1] Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;",
            "move-result-object v1",
            "iget-object v2 v4 ${field("showUndoSnackbarForMultipleTabs")}",
            "invoke-interface[2, 0, 1] $showUndo",
            "return-void",
        ),
        close.code(),
        "close duplicate tabs",
    )
    assertEquals(close.instructions().lastIndex, branchTargetOf(close.instructions(), 8), "without duplicates something still happens")
}

private fun List<Instruction>.calls(type: String, name: String) = any { insn -> insn.methodRef()?.let { it.definingClass == type && it.name == name } == true }

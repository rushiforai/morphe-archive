package app.hushmessenger.patches.controls

import app.hushmessenger.patches.stockApksByProfile
import app.hushmessenger.patches.CompatMirror
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import kotlin.test.*
import org.junit.jupiter.api.Tag
import app.hushmessenger.patches.StockFixtureCache


/**
 * The AI sticker cell under the names the fixtures build it with: 591's own on 348119500, the synthetic profile's GTb,
 * and an armeabi-v7a build's own, which carries its Generate label two resources on. Discovery reads these names off the
 * DEX, so the rows only tell the fixtures what to build and the tests what to expect back.
 */
internal val aiCells = listOf(
    AiCell("LX/TZ1;", "LX/1Rh;", "LX/2KW;", "LX/1HM;"),
    AiCell("LX/GTb;", "LX/1Nx;", "LX/2ND;", "LX/1J7;"),
    AiCell("LX/V7aCell;", "LX/V7aBase;", "LX/V7aScope;", "LX/V7aComponent;", menu = GENERATE_MENU_LABEL_V7A),
)

/** The row for [render], or for a build's own cell 591's arm64 numbers under the names its profile holds. */
internal fun aiCellFor(render: String) = aiCells.singleOrNull { it.render == render }
    ?: AiCell(render.substringBefore("->"), "LX/CellBase;", render.substringAfter('(').substringBefore(')'), render.substringAfter(')'))

/**
 * [resumeTail] pads onResume after the guarded part: 27 instructions in 591. 590's 22, and its frame one register
 * smaller ([resumeRegisters]), are refused. The guarded part starts at 8, as it did in 590. [quickHoisted] builds 587's Quicksnap prefix, with the session checked between the window and its null check
 * and a missing dialog's tail jumping back to that check; false builds 586's straight prefix.
 */
internal fun screenshotViewerFixture(
    id: String, quickSize: Int = 446, resumeTail: Int = 27, quickSite: Int = 32, quickRegisters: Int = QUICKSNAP_REGISTERS,
    quickHoisted: Boolean = true, resumeRegisters: Int = 6,
): MutableMethod {
    val body: String
    val registers: Int
    when {
        id.contains("->onResume(") -> {
            registers = resumeRegisters
            body = List(8) { "nop" }.joinToString("\n") + "\n" + """
                invoke-virtual {p0}, LX/Fragment;->getActivity()Landroid/app/Activity;
                move-result-object v0
                const/16 v1, 0x2000
                if-eqz v0, :dialog
                invoke-virtual {v0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                move-result-object v0
                if-eqz v0, :dialog
                :activity_flags
                invoke-virtual {v0, v1, v1}, Landroid/view/Window;->setFlags(II)V
                :dialog
                invoke-virtual {p0}, LX/Fragment;->getDialog()Landroid/app/Dialog;
                move-result-object v0
                if-eqz v0, :resume
                invoke-virtual {v0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;
                move-result-object v0
                if-eqz v0, :resume
                invoke-virtual {v0, v1, v1}, Landroid/view/Window;->setFlags(II)V
                :resume
                invoke-static {}, LX/Lifecycle;->resume()V
            """.trimIndent() + "\n" + List(resumeTail) { "nop" }.joinToString("\n") + "\nreturn-void"
        }
        id.contains("->onCreateView(") && quickHoisted -> {
            registers = quickRegisters
            body = List(quickSite - 10) { "nop" }.joinToString("\n") + "\n" + """
                invoke-virtual {v8}, LX/Fragment;->getDialog()Landroid/app/Dialog;
                move-result-object v0
                if-eqz v0, :no_dialog
                invoke-virtual {v0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;
                move-result-object v1
                :session
                iget-object v0, v8, LX/Fragment;->session:Lcom/facebook/auth/usersession/FbUserSession;
                move-object v2, v0
                invoke-static {v2}, LX/Checks;->notNull(Ljava/lang/Object;)V
                if-eqz v1, :inflate
                const/16 v0, 0x2000
                invoke-virtual {v1, v0}, Landroid/view/Window;->addFlags(I)V
                :inflate
                invoke-static {}, LX/Lifecycle;->inflate()V
                const/4 v0, 0x0
            """.trimIndent() + "\n" + List(quickSize - quickSite - 6) { "nop" }.joinToString("\n") + "\n" + """
                return-object v0
                :no_dialog
                const/4 v1, 0x0
                goto :session
            """.trimIndent()
        }
        id.contains("->onCreateView(") -> {
            registers = quickRegisters
            body = List(quickSite - 7) { "nop" }.joinToString("\n") + "\n" + """
                invoke-virtual {v8}, LX/Fragment;->getDialog()Landroid/app/Dialog;
                move-result-object v0
                if-eqz v0, :inflate
                invoke-virtual {v0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;
                move-result-object v1
                if-eqz v1, :inflate
                const/16 v0, 0x2000
                invoke-virtual {v1, v0}, Landroid/view/Window;->addFlags(I)V
                :inflate
                invoke-static {}, LX/Lifecycle;->inflate()V
                const/4 v0, 0x0
            """.trimIndent() + "\n" + List(quickSize - quickSite - 4) { "nop" }.joinToString("\n") + "\nreturn-object v0"
        }
        // 588's secure-window helper, which its Quicksnap viewer hands the dialog's window and yes.
        id.endsWith("(${QUICKSNAP_SECURE_PARAMS.joinToString("")})V") -> {
            registers = 7
            body = """
                invoke-static {v5}, LX/Checks;->notNull(Ljava/lang/Object;)V
                if-eqz v4, :done
                invoke-static {}, LX/Flags;->allowed()Z
                move-result v0
                if-nez v0, :done
                const/16 v0, 0x2000
                if-eqz v6, :clear
                invoke-virtual {v4, v0}, Landroid/view/Window;->addFlags(I)V
                :done
                return-void
                :clear
                invoke-virtual {v4, v0}, Landroid/view/Window;->clearFlags(I)V
                return-void
            """.trimIndent()
        }
        else -> {
            registers = 5
            body = """
                nop
                nop
                nop
                invoke-super {p0, p1}, LX/Fragment;->createDialog(Landroid/os/Bundle;)Landroid/app/Dialog;
                move-result-object v2
                invoke-virtual {v2}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;
                move-result-object v1
                if-eqz v1, :listeners
                const/16 v0, 0x2000
                invoke-virtual {v1, v0, v0}, Landroid/view/Window;->setFlags(II)V
                :listeners
                const/4 v1, 0x0
                new-instance v0, LX/Listener;
                invoke-direct {v0}, LX/Listener;-><init>()V
                invoke-static {}, LX/Lifecycle;->dialogListeners()V
                return-object v2
            """.trimIndent()
        }
    }
    return fixtureMethod(id, body, registers)
}

internal fun aiStickerCellFixture(
    id: String = activeProfile.hooks.getValue("ai_sticker_cell").single(),
    label: Int = aiCellFor(id).label,
    sourceCount: Int = aiCellFor(id).sources,
    superclass: String = aiCellFor(id).superclass,
    size: Int = aiCellFor(id).size,
    registers: Int = aiCellFor(id).registers,
    menu: Int = aiCellFor(id).menu,
    menuSources: Int = aiCellFor(id).menuSources,
    // The first menu source as the Suggested grid loop instead of a bare render, whether it keeps 584's Generate AI
    // branch, and what to break in it.
    grid: Boolean = false,
    gridAi: Boolean = false,
    gridChange: String? = null,
    // What to break in the Litho base the cell extends.
    baseChange: String? = null,
): List<MutableClass> {
    val type = id.substringBefore("->")
    val scope = id.substringAfter('(').substringBefore(')')
    val component = id.substringAfter(')')
    val abstract = AccessFlags.PUBLIC.value or AccessFlags.ABSTRACT.value
    val baseRender = ImmutableMethod(superclass, "render", listOf(ImmutableMethodParameter(if (baseChange == "scope") "LX/OtherScope;" else scope, null, null)),
        component, if (baseChange == "concrete_render") AccessFlags.PUBLIC.value else abstract, null, null, null)
    val base = fixtureClass(superclass, if (baseChange == "no_render") emptyList() else listOf(baseRender),
        superclass = if (baseChange == "parent") "LX/OtherComponent;" else component,
        flags = if (baseChange == "concrete") AccessFlags.PUBLIC.value else abstract)
    val render = fixtureMethod(id, "const/4 v0, 0x0\n" + List(size - 2) { "nop" }.joinToString("\n") + "\nreturn-object v0", registers)
    render.implementation!!.run {
        for (at in listOf(1, 3, 5, 7)) addCatch(newLabelForIndex(at), newLabelForIndex(at + 1), newLabelForIndex(size - 1))
    }
    val ctorId = "$type-><init>(Lcom/facebook/auth/usersession/FbUserSession;LX/Icon;LX/Style;LX/Style;LX/Theme;LX/Layout;Ljava/lang/Float;Ljava/lang/Integer;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;LX/Click;FI)V"
    val ctor = fixtureMethod(ctorId, List(5) { "nop" }.joinToString("\n") + "\niput p13, p0, $type->$AI_CELL_LABEL_FIELD:I\n" +
        List(10) { "nop" }.joinToString("\n") + "\nreturn-void", AI_CELL_PARAMETERS + 1)
    val cell = fixtureClass(type, listOf(ctor, render), superclass = superclass,
        extraFields = listOf(ImmutableField(type, "A00", "F", AccessFlags.PUBLIC.value, null, null, null),
            ImmutableField(type, AI_CELL_LABEL_FIELD, "I", AccessFlags.PUBLIC.value, null, null, null)))
    val sources = (0 until sourceCount).map { index ->
        val source = "LX/CellSource$index;"
        fixtureClass(source, listOf(fixtureMethod("$source->render(LX/Scope;)LX/Component;", """
            const v13, 0x${label.toString(16)}
            new-instance v0, $type
            invoke-direct/range {v0 .. v13}, $ctorId
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(), 16)))
    }
    // As in the Suggested grid, the music sticker branch jumps into the Generate menu cell's constructor call.
    val menus = (0 until menuSources).map { index ->
        if (index == 0 && (grid || gridAi || gridChange != null))
            return@map aiStickerGridClass(type, ctorId, menu, label, gridAi || gridChange in setOf("ai_entered", "unfed"), gridChange)
        val source = "LX/MenuSource$index;"
        fixtureClass(source, listOf(fixtureMethod("$source->render(LX/Scope;)LX/Component;", """
            if-eqz p1, :music
            const v13, 0x${menu.toString(16)}
            :joined
            new-instance v0, $type
            invoke-direct/range {v0 .. v13}, $ctorId
            const/4 v0, 0x0
            return-object v0
            :music
            const v13, 0x7f14398b
            goto :joined
        """.trimIndent(), 16)))
    }
    return listOf(cell) + sources + base + menus
}

/**
 * The Suggested grid's render (E1C in 586): a plain iterator loop over the items whose instance-of chain builds the Generate
 * menu cell straight from its label, the custom cell and the music cell (it jumps into the menu cell's constructor call),
 * then throws on an unknown item. [ai] adds 584's Generate AI branch, whose label jumps into the custom cell's constructor
 * call. [change] breaks one part of that for the refusal tests.
 */
private fun aiStickerGridClass(type: String, ctorId: String, menu: Int, label: Int, ai: Boolean, change: String?): MutableClass {
    val id = activeProfile.hooks.getValue("ai_sticker_grid").single()
    val menuFlag = if (change == "flag") "v5" else "v4"
    val aiBranch = if (!ai) "" else """
        :ai_item
        instance-of v4, v1, LX/AiItem;
        if-eqz v4, :music_item
        :ai_site
        const v13, 0x${(if (change == "ai_label") 0x7f140559 else label).toString(16)}
        ${if (change == "unfed") "const/4 v13, 0x0" else ""}
        goto :custom_cell
    """.trimIndent()
    val body = """
        invoke-static {}, LX/GridItems;->get()Ljava/util/List;
        move-result-object v14
        invoke-interface {v14}, Ljava/util/List;->iterator()Ljava/util/Iterator;
        move-result-object v14
        :head
        invoke-interface {v14}, Ljava/util/Iterator;->hasNext()Z
        move-result v1
        if-eqz v1, :done
        invoke-interface {v14}, Ljava/util/Iterator;->next()Ljava/lang/Object;
        move-result-object v1
        ${if (change == "cast") "nop" else ""}
        check-cast v1, LX/GridItem;
        instance-of v4, v1, LX/StickerItem;
        if-eqz v4, :menu_item
        invoke-static {v1}, LX/Grid;->add(Ljava/lang/Object;)V
        goto :head
        :menu_item
        instance-of $menuFlag, v1, LX/MenuItem;
        if-eqz $menuFlag, :custom_item
        :menu_site
        const v13, 0x${(if (change == "menu_label") 0x7f14128f else menu).toString(16)}
        :menu_cell
        new-instance v0, $type
        invoke-direct/range {v0 .. v13}, $ctorId
        :added
        invoke-static {v0}, LX/Grid;->add(Ljava/lang/Object;)V
        goto :head
        :custom_item
        instance-of v4, v1, LX/CustomItem;
        if-eqz v4, ${if (ai) ":ai_item" else ":music_item"}
        const v13, 0x7f14128f
        :custom_cell
        new-instance v0, $type
        invoke-direct/range {v0 .. v13}, $ctorId
        ${if (change == "back_edge") "if-nez v0, :head" else ""}
        goto :added
        $aiBranch
        :music_item
        instance-of v4, v1, LX/MusicItem;
        if-eqz v4, :unknown
        const v13, 0x7f14398b
        ${when (change) { "entered" -> "goto :menu_site"; "ai_entered" -> "goto :ai_site"; else -> "goto :menu_cell" }}
        :unknown
        invoke-static {}, LX/Grid;->unknown()Ljava/lang/IllegalStateException;
        move-result-object v0
        throw v0
        :done
        ${if (change == "stray") "const v13, 0x${menu.toString(16)}" else ""}
        const/4 v0, 0x0
        return-object v0
    """.lines().map { it.trim() }.filter { it.isNotBlank() }.joinToString("\n")
    return fixtureClass(id.substringBefore("->"), listOf(fixtureMethod(id, body, 18)))
}

private fun MethodImplementation.tryLocations() = tryBlocks.map { block ->
    Triple(block.startCodeAddress, block.codeUnitCount, block.exceptionHandlers.map { it.exceptionType to it.handlerCodeAddress })
}

private fun assertShiftedTries(before: List<Triple<Int, Int, List<Pair<String?, Int>>>>, method: MutableMethod, shift: Int) {
    assertEquals(before.map { (start, length, handlers) -> Triple(start + shift, length, handlers.map { (type, at) -> type to at + shift }) },
        method.implementation!!.tryLocations())
}

class NativeMediaControlsTest {
    @AfterTest fun reset() { activeProfile = SYNTHETIC_PROFILE }

    @Test fun allMappingsReplaceOnlyTheFourCallsAndRetainTheirMasksAndLifecycle() {
        for (profile in controlProfiles.values.toSet()) {
            activeProfile = profile
            for (size in listOf(451)) {
                val methods = profile.hooks.getValue("screenshot_viewers").map { screenshotViewerFixture(it, size) }
                for (method in methods) {
                    val before = method.implementation!!.instructions.toList()
                    val sites = method.screenshotViewerSites()
                    method.injectScreenshotViewer()
                    val after = method.implementation!!.instructions.toList()
                    assertEquals(before.size, after.size)
                    assertEquals(before.filterIndexed { i, _ -> i !in sites }, after.filterIndexed { i, _ -> i !in sites })
                    for (at in sites) {
                        assertEquals(before[at].codeUnits, after[at].codeUnits)
                        val old = before[at] as FiveRegisterInstruction
                        val new = after[at] as FiveRegisterInstruction
                        assertEquals(listOf(old.registerCount, old.registerC, old.registerD, old.registerE),
                            listOf(new.registerCount, new.registerC, new.registerD, new.registerE))
                        assertTrue((after[at] as ReferenceInstruction).reference.toString().startsWith("$SETTINGS->"))
                    }
                }
            }
        }
    }

    @Test fun changedFlagsMasksReceiversNullBranchesAndExtraSettersAreRefused() {
        val id = "$EPHEMERAL_VIEWER->onResume()V"
        val mutations = listOf(
            10 to "const/16 v1, 0x80",
            15 to "invoke-virtual {v0, v1, v2}, Landroid/view/Window;->setFlags(II)V",
            22 to "invoke-virtual {v2, v1, v1}, Landroid/view/Window;->setFlags(II)V",
            19 to "invoke-virtual {v1}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;",
            20 to "const/4 v0, 0x0",
            17 to "const/4 v1, 0x0",
            21 to "nop",
            31 to "invoke-virtual {v0, v1, v1}, Landroid/view/Window;->setFlags(II)V",
        )
        for ((at, change) in mutations) {
            val method = screenshotViewerFixture(id).apply { replaceInstruction(at, change) }
            val before = method.implementation!!.instructions.toList()
            assertFailsWith<PatchException>(change) { method.injectScreenshotViewer() }
            assertEquals(before, method.implementation!!.instructions.toList())
        }
        val branch = screenshotViewerFixture(id).apply {
            val target = implementation!!.newLabelForIndex(15)
            implementation!!.replaceInstruction(0, com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10t(com.android.tools.smali.dexlib2.Opcode.GOTO, target))
        }
        assertFailsWith<PatchException> { branch.injectScreenshotViewer() }
        val caught = screenshotViewerFixture(id).apply { implementation!!.addCatch(implementation!!.newLabelForIndex(8), implementation!!.newLabelForIndex(10), implementation!!.newLabelForIndex(15)) }
        assertFailsWith<PatchException> { caught.injectScreenshotViewer() }
    }

    @Test fun olderViewerShapesAreRefusedAndTheDialogKeepsItsCall() {
        val resume = "$EPHEMERAL_VIEWER->onResume()V"
        assertEquals(listOf(15, 22), screenshotViewerFixture(resume).screenshotViewerSites())
        assertEquals(listOf(15, 22), CompatMirror.screenshotViewerSites(screenshotViewerFixture(resume)))
        // 590's onResume ran five instructions shorter in a frame one register smaller. Neither half of it is read now.
        for (old in listOf(screenshotViewerFixture(resume, resumeTail = 22), screenshotViewerFixture(resume, resumeRegisters = 5),
            screenshotViewerFixture(resume, resumeTail = 22, resumeRegisters = 5))) {
            assertFailsWith<PatchException> { old.screenshotViewerSites() }
            assertEquals(emptyList(), CompatMirror.screenshotViewerSites(old))
        }
        val mask = screenshotViewerFixture(resume).apply { replaceInstruction(10, "const/16 v1, 0x80") }
        assertFailsWith<PatchException> { mask.screenshotViewerSites() }
        // 591's build groups name the dialog override A1b, A1a and, on armeabi-v7a, A1U, so it's known by its signature.
        for (name in listOf("A1b", "A1a", "A1U")) {
            val dialog = screenshotViewerFixture("$EPHEMERAL_VIEWER->$name(Landroid/os/Bundle;)Landroid/app/Dialog;")
            assertEquals(listOf(9), dialog.screenshotViewerSites(), name)
            assertEquals(listOf(9), CompatMirror.screenshotViewerSites(dialog), name)
        }
        // The same body under another signature or on another class isn't the override.
        for (other in listOf("$EPHEMERAL_VIEWER->A1b(Landroid/os/Bundle;)Landroid/app/AlertDialog;", "$EPHEMERAL_VIEWER->A1b(Landroid/content/Context;)Landroid/app/Dialog;",
            "$QUICKSNAP_VIEWER->A1b(Landroid/os/Bundle;)Landroid/app/Dialog;")) {
            val override = screenshotViewerFixture(other)
            assertFailsWith<PatchException>(other) { override.screenshotViewerSites() }
            assertEquals(emptyList(), CompatMirror.screenshotViewerSites(override), other)
        }
        val quick = "$QUICKSNAP_VIEWER->onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;"
        // Builds have put the flag anywhere from 29 to 35. The one addFlags call is the site, with a guarded prefix ahead
        // of it, in 589's 40-register frame. 588's arm64 39-register frame, 586's armv7 38-register one and 584's
        // 23-register one are refused.
        assertEquals(listOf(30), screenshotViewerFixture(quick, quickSite = 30).screenshotViewerSites())
        assertEquals(listOf(30), CompatMirror.screenshotViewerSites(screenshotViewerFixture(quick, quickSite = 30)))
        assertEquals(listOf(32), screenshotViewerFixture(quick).screenshotViewerSites())
        assertEquals(listOf(32), CompatMirror.screenshotViewerSites(screenshotViewerFixture(quick)))
        // 586's straight prefix, with the window checked right after it's loaded, still reads the same.
        for (site in listOf(29, 32)) {
            assertEquals(listOf(site), screenshotViewerFixture(quick, quickSite = site, quickHoisted = false).screenshotViewerSites())
            assertEquals(listOf(site), CompatMirror.screenshotViewerSites(screenshotViewerFixture(quick, quickSite = site, quickHoisted = false)))
        }
        for (frame in listOf(39, 38, 23)) {
            assertFailsWith<PatchException>("$frame") { screenshotViewerFixture(quick, quickRegisters = frame).screenshotViewerSites() }
            assertEquals(emptyList(), CompatMirror.screenshotViewerSites(screenshotViewerFixture(quick, quickRegisters = frame)), "$frame")
        }
        // 586's body has try blocks past the site, which leave it alone. One that covers the guarded prefix is refused.
        fun quickCaught(from: Int, to: Int) = screenshotViewerFixture(quick).apply {
            implementation!!.addCatch(implementation!!.newLabelForIndex(from), implementation!!.newLabelForIndex(to), implementation!!.newLabelForIndex(40))
        }
        assertEquals(listOf(32), quickCaught(34, 36).screenshotViewerSites())
        assertEquals(listOf(32), CompatMirror.screenshotViewerSites(quickCaught(34, 36)))
        for ((from, to) in listOf(10 to 12, 31 to 33, 32 to 34)) {
            assertFailsWith<PatchException>("$from..$to") { quickCaught(from, to).screenshotViewerSites() }
            assertEquals(emptyList(), CompatMirror.screenshotViewerSites(quickCaught(from, to)), "$from..$to")
        }
        assertEquals(listOf(32), screenshotViewerFixture(quick, 446).screenshotViewerSites())
        assertEquals(listOf(29), screenshotViewerFixture(quick, 444, quickSite = 29).screenshotViewerSites())
        assertEquals(listOf(32), screenshotViewerFixture(quick, 445).screenshotViewerSites())
        assertEquals(listOf(29), CompatMirror.screenshotViewerSites(screenshotViewerFixture(quick, 444, quickSite = 29)))
        assertEquals(listOf(32), CompatMirror.screenshotViewerSites(screenshotViewerFixture(quick, 445)))
        val twice = screenshotViewerFixture(quick, 445).apply { replaceInstruction(40, "invoke-virtual {v1, v0}, Landroid/view/Window;->addFlags(I)V") }
        assertFailsWith<PatchException> { twice.screenshotViewerSites() }
        assertEquals(emptyList(), CompatMirror.screenshotViewerSites(twice))
        val bare = screenshotViewerFixture(quick, 445, quickHoisted = false).apply { replaceInstruction(28, "nop") }
        assertFailsWith<PatchException> { bare.screenshotViewerSites() }
        assertEquals(emptyList(), CompatMirror.screenshotViewerSites(bare))
        // 587's session check between the window and its null check may not touch the window or leave, its tail has to
        // null the window and come back to that check, and nothing else may land there.
        val hoisted = listOf(
            "no window" to screenshotViewerFixture(quick, 445).apply { replaceInstruction(25, "nop") },
            "window overwritten" to screenshotViewerFixture(quick, 445).apply { replaceInstruction(28, "move-object v1, v0") },
            // int-to-long writes v0 and v1, and its name doesn't say wide.
            "window overwritten by a wide write" to screenshotViewerFixture(quick, 445).apply { replaceInstruction(28, "int-to-long v0, v2") },
            "session check returns" to screenshotViewerFixture(quick, 445).apply { replaceInstruction(28, "return-object v0") },
            "tail keeps a value" to screenshotViewerFixture(quick, 445).apply { replaceInstruction(443, "const/4 v1, 0x1") },
            "tail goes on" to screenshotViewerFixture(quick, 445).apply { replaceInstruction(444, "return-object v0") },
            "second way in" to screenshotViewerFixture(quick, 445).apply {
                addInstructionsWithLabels(5, "if-eqz v3, :session", ExternalLabel("session", getInstruction(27)))
            },
            "handler on the check" to screenshotViewerFixture(quick, 445).apply {
                implementation!!.addCatch(implementation!!.newLabelForIndex(40), implementation!!.newLabelForIndex(42), implementation!!.newLabelForIndex(27))
            },
        )
        for ((name, method) in hoisted) {
            assertFailsWith<PatchException>(name) { method.screenshotViewerSites() }
            assertEquals(emptyList(), CompatMirror.screenshotViewerSites(method), name)
        }
    }

    @Test fun eachAiCellNeedsItsOwnLabelAndAllItsSources() {
        for (cell in aiCells) {
            assertEquals(listOf(cell.render), findAiStickerCells(aiStickerCellFixture(cell.render)).map { it.hookId() })
            // Discovery reads the cell's names off the classes, so it hands the switch the same row the build has.
            assertEquals(listOf(cell), aiStickerCells, cell.type)
            assertTrue(findAiStickerCells(aiStickerCellFixture(cell.render, sourceCount = cell.sources - 1)).isEmpty())
            assertTrue(findAiStickerCells(aiStickerCellFixture(cell.render, sourceCount = cell.sources + 1)).isEmpty())
            // An older release's label for the same row (590's, 587's, 586's, 585's, 584's and 582's), or one of 590's,
            // 587's, 586's or 585's Generate menu labels.
            for (old in listOf(0x7f14054c, 0x7f140566, 0x7f14055d, 0x7f140560, 0x7f140559, 0x7f14051c))
                assertTrue(findAiStickerCells(aiStickerCellFixture(cell.render, label = old)).isEmpty(), old.toString(16))
            for (old in listOf(0x7f141cad, 0x7f141cb0, 0x7f141c62, 0x7f141c64, 0x7f141c4e, 0x7f141c50, 0x7f141c2d, 0x7f141c2f))
                assertTrue(findAiStickerCells(aiStickerCellFixture(cell.render, menu = old)).isEmpty(), old.toString(16))
            assertTrue(findAiStickerCells(aiStickerCellFixture(cell.render, menuSources = cell.menuSources - 1)).isEmpty())
            assertTrue(findAiStickerCells(aiStickerCellFixture(cell.render, menuSources = cell.menuSources + 1)).isEmpty())
            // The other pack's Generate label from one more render: no build's cell offers both.
            val other = if (cell.menu == GENERATE_MENU_LABEL) GENERATE_MENU_LABEL_V7A else GENERATE_MENU_LABEL
            val both = aiStickerCellFixture(cell.render) + aiStickerCellFixture(cell.render, menu = other).last()
            assertTrue(findAiStickerCells(both).isEmpty(), cell.type)
            assertTrue(mirroredControls(both)["ai_sticker_cell"].orEmpty().isEmpty(), cell.type)
            // "Generate custom stickers" in the menu label's place: the custom sticker cell isn't the AI menu.
            assertTrue(findAiStickerCells(aiStickerCellFixture(cell.render, menu = 0x7f14128f)).isEmpty())
            // 590's render, 124 instructions in 33 registers, is no 591 build's with either Generate label, nor is a
            // render an instruction or a register off.
            for (menu in listOf(GENERATE_MENU_LABEL, GENERATE_MENU_LABEL_V7A))
                assertTrue(findAiStickerCells(aiStickerCellFixture(cell.render, size = 124, registers = 33, menu = menu)).isEmpty(), menu.toString(16))
            for (size in listOf(cell.size - 1, cell.size + 1))
                assertTrue(findAiStickerCells(aiStickerCellFixture(cell.render, size = size)).isEmpty(), "${cell.type} $size")
            for (registers in listOf(cell.registers - 1, cell.registers + 1))
                assertTrue(findAiStickerCells(aiStickerCellFixture(cell.render, registers = registers)).isEmpty(), "${cell.type} $registers")
        }
        // 591's cell offers its AI label from four renders and its Generate menu label from one, in every build.
        // The armeabi-v7a Generate label sits two resources on; its render is the same 126 instructions in 34 registers.
        val shapes = listOf(listOf(GENERATE_AI_LABEL, 4, 126, GENERATE_MENU_LABEL, 1, 34), listOf(GENERATE_AI_LABEL, 4, 126, GENERATE_MENU_LABEL_V7A, 1, 34))
        assertEquals(shapes, aiCellShapes.map { listOf(it.label, it.sources, it.size, it.menu, it.menuSources, it.registers) })
        assertEquals(shapes, aiCells.map { listOf(it.label, it.sources, it.size, it.menu, it.menuSources, it.registers) }.distinct())
    }

    @Test fun theCellWithTheOtherGenerateLabelIsFoundByItsShapeUnderItsOwnNames() {
        // An armeabi-v7a cell: its own Generate label on the same 126-instruction render in 34 registers.
        val other = aiCells.first { it.menu == GENERATE_MENU_LABEL_V7A }
        val fixture = aiStickerCellFixture(other.render)
        assertEquals(listOf(other.render), findAiStickerCells(fixture).map { it.hookId() })
        assertEquals(listOf(other), aiStickerCells)
        // The cell and the grid around it both come out of the mirrored discovery under these names.
        val base = SYNTHETIC_PROFILE
        activeProfile = ControlProfile(base.hooks + ("ai_sticker_cell" to setOf(other.render)), base.pluginSentinel, base.preferenceGetter,
            base.peopleKey, base.peopleFlagCheck, base.subtabsSupplier, base.browserPreferenceKey, base.browserPreferenceIndex,
            base.bubbleCapabilityGetter, base.bubbleRolloutGetter, base.nativeBubbleRoutes, base.nativeCommunityInbox)
        validateControls(mirroredControls(aiStickerCellFixture(other.render, grid = true)), setOf("ai_sticker_cell", "ai_sticker_grid"))
        val method = findAiStickerCells(fixture).single() as MutableMethod
        method.injectAiStickerCell()
        val after = method.implementation!!.instructions.toList()
        assertEquals("${other.type}->A01:I", (after[1] as ReferenceInstruction).reference.toString())
        assertEquals(GENERATE_AI_LABEL, (after[2] as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(GENERATE_MENU_LABEL_V7A, (after[4] as NarrowLiteralInstruction).narrowLiteral)
        // The base has to be the abstract Litho component the render overrides; anything else is some other cell.
        for (change in listOf("concrete", "concrete_render", "no_render", "scope", "parent")) {
            val broken = aiStickerCellFixture(other.render, baseChange = change)
            assertTrue(findAiStickerCells(broken).isEmpty(), change)
            assertFailsWith<PatchException>(change) { validateControls(mirroredControls(broken), setOf("ai_sticker_cell")) }
        }
    }

    @Test fun aMenuLabelThatBranchesBeforeTheCellIsNotASource() {
        val fixture = aiStickerCellFixture().toMutableList()
        val menu = fixture.last().methods.single()
        // A branch between the menu label and the constructor call means the label may not reach the cell.
        menu.addInstructionsWithLabels(2, "if-eqz p1, :skip\nnop\n:skip\nnop")
        assertTrue(findAiStickerCells(fixture).isEmpty())
        assertFailsWith<PatchException> { validateControls(mirroredControls(fixture), setOf("ai_sticker_cell")) }
    }

    @Test fun a582CellIsNoLongerFound() {
        // 582's CoQ under LX/1N9; offered its own label from five renders, and its render ran 105 instructions.
        val cell = aiStickerCellFixture("LX/CoQ;->render(LX/2Cg;)LX/1GU;", label = 0x7f14051c, sourceCount = 5,
            superclass = "LX/1N9;", size = 105)
        assertTrue(findAiStickerCells(cell).isEmpty())
        assertFailsWith<PatchException> { validateControls(mirroredControls(cell), setOf("ai_sticker_cell")) }
    }

    @Test fun aQuicksnapViewerThatHandsItsWindowToASecureHelperHooksTheHelper() {
        // The base profile pins the helper under this name, and the patch only proves a viewer its profile names.
        activeProfile = BASE_PROFILE
        val helperId = BASE_PROFILE.hooks.getValue("screenshot_viewers").single { it.endsWith("(${QUICKSNAP_SECURE_PARAMS.joinToString("")})V") }
        val helperType = helperId.substringBefore("->")
        val quick = "$QUICKSNAP_VIEWER->onCreateView(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;"
        // As 591 has it: a missing dialog's tail hands the helper a null window, which the helper checks itself.
        fun viewer(window: String = "Landroid/app/Dialog;->getWindow()Landroid/view/Window;", yes: String = "const/4 v4, 0x1", extra: String = "",
                   missing: String = "const/4 v1, 0x0") =
            fixtureMethod(quick, """
                invoke-virtual {v8}, LX/Fragment;->getDialog()Landroid/app/Dialog;
                move-result-object v0
                if-eqz v0, :no_dialog
                invoke-virtual {v0}, $window
                move-result-object v1
                :asked
                iget-object v2, v8, LX/Fragment;->session:Lcom/facebook/auth/usersession/FbUserSession;
                iget-object v3, v8, LX/Fragment;->secure:$helperType
                $yes
                invoke-virtual {v3, v1, v2, v4}, $helperId
                $extra
                const/4 v0, 0x0
                return-object v0
                :no_dialog
                $missing
                goto :asked
            """.trimIndent(), registers = 12)
        fun found(viewer: Method, helper: Method = screenshotViewerFixture(helperId)) =
            mirroredControls(listOf(fixtureClass(QUICKSNAP_VIEWER, listOf(viewer)), fixtureClass(helperType, listOf(helper))))
                .getValue("screenshot_viewers").map { it.hookId() }
        assertEquals(listOf(helperId), found(viewer()))
        // As 591's armeabi-v7a builds have it: a static helper given the viewer hands back its dialog's window, or null
        // without one. The real body hands over the copy of this it made at the top.
        fun staticWindow(arg: String = "v5", copy: String = "move-object/from16 v5, v8") = fixtureMethod(quick, """
            $copy
            invoke-static {$arg}, LX/Sqw;->A0C(LX/Fragment;)Landroid/view/Window;
            move-result-object v1
            iget-object v2, v8, LX/Fragment;->session:Lcom/facebook/auth/usersession/FbUserSession;
            iget-object v3, v8, LX/Fragment;->secure:$helperType
            const/4 v4, 0x1
            invoke-virtual {v3, v1, v2, v4}, $helperId
            const/4 v0, 0x0
            return-object v0
        """.trimIndent(), registers = 12)
        assertEquals(listOf(helperId), found(staticWindow()))
        assertEquals(listOf(helperId), found(staticWindow("v8", "nop")), "this itself")
        val helper = screenshotViewerFixture(helperId)
        assertEquals(listOf(7), helper.screenshotViewerSites())
        assertEquals(listOf(7), CompatMirror.screenshotViewerSites(helper))
        // The viewer asks with another window, a no, or twice; the helper changes its mask or loses its clear.
        val refused = mapOf(
            "a static window for another object" to found(staticWindow("v9", "nop")),
            "a static window for a copy of another object" to found(staticWindow(copy = "move-object/from16 v5, v9")),
            "a static window for an overwritten copy" to found(staticWindow(copy = "move-object/from16 v5, v8\nconst/4 v5, 0x0")),
            "the activity's window" to found(viewer(window = "Landroid/app/Activity;->getWindow()Landroid/view/Window;")),
            "the fragment for a missing window" to found(viewer(missing = "move-object v1, v8")),
            "no instead of yes" to found(viewer(yes = "const/4 v4, 0x0")),
            "asked twice" to found(viewer(extra = "invoke-virtual {v3, v1, v2, v4}, $helperId")),
            "another mask" to found(viewer(), screenshotViewerFixture(helperId).apply { replaceInstruction(5, "const/16 v0, 0x80") }),
            "no clear" to found(viewer(), screenshotViewerFixture(helperId).apply { replaceInstruction(9, "nop") }),
        )
        for ((case, hooks) in refused) assertEquals(emptyList(), hooks, case)
    }

    @Test fun paymentWindowsCleanupAndWrongProfileDialogNeverBecomeViewerHooks() {
        val payment = fixtureMethod("Lcom/facebook/payments/paymentmethods/cardform/CardFormActivity;->onResume()V", """
            const/16 v0, 0x2000
            invoke-virtual {v1, v0, v0}, Landroid/view/Window;->setFlags(II)V
            return-void
        """.trimIndent())
        val cleanup = fixtureMethod("$QUICKSNAP_VIEWER->onDestroyView()V", "const/16 v0, 0x2000\ninvoke-virtual {v1, v0}, Landroid/view/Window;->clearFlags(I)V\nreturn-void")
        val before = listOf(payment, cleanup).map { it.implementation!!.instructions.toList() }
        val found = mirroredControls(listOf(fixtureClass(payment.definingClass, listOf(payment)), fixtureClass(cleanup.definingClass, listOf(cleanup))))
        assertTrue(found.getValue("screenshot_viewers").isEmpty())
        assertEquals(before, listOf(payment, cleanup).map { it.implementation!!.instructions.toList() })
        activeProfile = BASE_PROFILE
        assertFailsWith<PatchException> { screenshotViewerFixture("$EPHEMERAL_VIEWER->A1D(Landroid/os/Bundle;)Landroid/app/Dialog;").injectScreenshotViewer() }
    }

    @Test fun aLateViewerFailureCannotMutateAnExistingScreenshotHook() {
        val original = fixtureMethod("LX/N2h;->run()V", "return-void")
        val viewer = screenshotViewerFixture("$EPHEMERAL_VIEWER->onResume()V").apply { replaceInstruction(10, "const/16 v1, 0x80") }
        val before = listOf(original, viewer).map { it.implementation!!.instructions.toList() }
        assertFailsWith<PatchException> { injectControl("allow_screenshot", linkedMapOf("allow_screenshot" to listOf(original), "screenshot_viewers" to listOf(viewer))) }
        assertEquals(before, listOf(original, viewer).map { it.implementation!!.instructions.toList() })
    }

    @Test fun theProtectedViewerWindowHelperOffersSaveBeforeSkippingItsLock() {
        // 588's MediaViewFragment (encrypted view-once) locks its window through this (Window)V helper, never through
        // the viewer hooks, so the switch has to hand the window to Settings before it skips the lock (#254).
        val helper = fixtureMethod("LX/4nW;->A00(Landroid/view/Window;)V",
            "const/16 v0, 0x2000\ninvoke-virtual {p1, v0}, Landroid/view/Window;->addFlags(I)V\nreturn-void", registers = 4)
        val other = fixtureMethod("LX/N2h;->run()V", "return-void")
        val stock = helper.implementation!!.instructions.toList()
        injectControl("allow_screenshot", mapOf("allow_screenshot" to listOf(helper, other)))
        val after = helper.implementation!!.instructions.toList()
        assertEquals(stock.size + 4, after.size)
        assertEquals(Opcode.INVOKE_STATIC, after[0].opcode)
        assertEquals("$SETTINGS->protectedViewerWindow(Landroid/view/Window;)Z", (after[0] as ReferenceInstruction).reference.toString())
        assertEquals(3, (after[0] as FiveRegisterInstruction).registerC)
        assertEquals(Opcode.MOVE_RESULT, after[1].opcode)
        assertEquals(0, (after[1] as OneRegisterInstruction).registerA)
        assertEquals(Opcode.IF_EQZ, after[2].opcode)
        assertEquals(4, (after[2] as com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction).target.location.index)
        assertEquals(Opcode.RETURN_VOID, after[3].opcode)
        assertStockKept(stock, after.drop(4), "helper")
        assertEquals("$SETTINGS->allowScreenshot()Z", (other.implementation!!.instructions.first() as ReferenceInstruction).reference.toString())
    }

    @Test fun onlyAnInstanceWindowHelperTakesTheSaveOffer() {
        val static = fixtureMethod("LX/4nW;->A01(Landroid/view/Window;)V", "return-void", registers = 3,
            flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
        val twoParams = fixtureMethod("LX/4nW;->A02(Landroid/view/Window;I)V", "return-void", registers = 4)
        injectControl("allow_screenshot", mapOf("allow_screenshot" to listOf(static, twoParams)))
        for (method in listOf(static, twoParams)) assertEquals("$SETTINGS->allowScreenshot()Z",
            (method.implementation!!.instructions.first() as ReferenceInstruction).reference.toString(), method.hookId())
    }

    @Test fun onlyTheProvenAiLabelsCanBypassTheOriginalCellRender() {
        for (profile in controlProfiles.values.toSet()) {
            activeProfile = profile
            val fixture = aiStickerCellFixture()
            val methods = findAiStickerCells(fixture)
            assertEquals(profile.hooks.getValue("ai_sticker_cell"), methods.map { it.hookId() }.toSet())
            val method = methods.single() as MutableMethod
            val before = method.implementation!!.instructions.toList()
            val tries = method.implementation!!.tryLocations()
            method.injectAiStickerCell()
            val after = method.implementation!!.instructions.toList()
            val cell = aiCellFor(method.hookId())
            assertEquals(before, after.drop(12))
            assertEquals("${method.definingClass}->$AI_CELL_LABEL_FIELD:I", (after[1] as ReferenceInstruction).reference.toString())
            // The AI label goes to the switch check, the Generate menu label too, any other label straight to the stock render.
            assertEquals(cell.label, (after[2] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(Opcode.IF_EQ, after[3].opcode)
            assertEquals(6, after.branchTarget(3))
            assertEquals(cell.menu, (after[4] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(Opcode.IF_NE, after[5].opcode)
            assertEquals(12, after.branchTarget(5))
            assertEquals("ai_stickers", ((after[6] as ReferenceInstruction).reference as StringReference).string)
            assertEquals("$SETTINGS->enabled(Ljava/lang/String;)Z", (after[7] as ReferenceInstruction).reference.toString())
            assertEquals(Opcode.IF_EQZ, after[9].opcode)
            assertEquals(12, after.branchTarget(9))
            assertEquals(Opcode.RETURN_OBJECT, after[11].opcode)
            assertShiftedTries(tries, method, after.take(12).sumOf { it.codeUnits })
        }
    }

    /** Each cell under its own name, to check the injection compares that cell's labels. */
    @Test fun eachCellComparesItsOwnLabels() {
        for (cell in aiCells) {
            val base = SYNTHETIC_PROFILE
            activeProfile = ControlProfile(base.hooks + ("ai_sticker_cell" to setOf(cell.render)), base.pluginSentinel, base.preferenceGetter,
                base.peopleKey, base.peopleFlagCheck, base.subtabsSupplier, base.browserPreferenceKey, base.browserPreferenceIndex,
                base.bubbleCapabilityGetter, base.bubbleRolloutGetter, base.nativeBubbleRoutes,
                base.nativeCommunityInbox)
            val method = findAiStickerCells(aiStickerCellFixture(cell.render)).single() as MutableMethod
            val before = method.implementation!!.instructions.toList()
            method.injectAiStickerCell()
            val after = method.implementation!!.instructions.toList()
            assertEquals(before, after.drop(12), cell.type)
            assertEquals(cell.label, (after[2] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(cell.menu, (after[4] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(6, after.branchTarget(3))
            assertEquals(12, after.branchTarget(5))
            assertEquals(12, after.branchTarget(9))
        }
    }

    @Test fun disconnectedOrChangedAiLabelSourcesAndFieldsFailDiscovery() {
        for (change in listOf("label", "argument", "store", "ctor_argument", "ctor_receiver", "field", "superclass", "extra", "duplicate")) {
            val fixture = aiStickerCellFixture().toMutableList()
            val cell = fixture.first()
            when (change) {
                "label" -> fixture[1].methods.single().replaceInstruction(0, "const v13, 0x7f14115e")
                "argument" -> fixture[1].methods.single().replaceInstruction(1, "const/4 v13, 0x0")
                "store" -> cell.methods.single { it.name == "<init>" }.replaceInstruction(5, "iput p12, p0, ${cell.type}->$AI_CELL_LABEL_FIELD:I")
                "ctor_argument" -> cell.methods.single { it.name == "<init>" }.replaceInstruction(4, "const/4 p13, 0x0")
                "ctor_receiver" -> cell.methods.single { it.name == "<init>" }.replaceInstruction(4, "const/4 p0, 0x0")
                "field" -> fixture[0] = fixtureClass(cell.type, cell.methods.toList(), superclass = cell.superclass!!,
                    extraFields = listOf(ImmutableField(cell.type, AI_CELL_LABEL_FIELD, "Ljava/lang/String;", AccessFlags.PUBLIC.value, null, null, null)))
                "superclass" -> fixture[0] = fixtureClass(cell.type, cell.methods.toList(), extraFields = cell.fields.toList())
                "extra" -> fixture.add(fixtureClass("LX/ExtraSource;", fixture[1].methods.toList()))
                "duplicate" -> fixture.add(cell)
            }
            assertTrue(findAiStickerCells(fixture).isEmpty(), change)
            assertFailsWith<PatchException>(change) { validateControls(mirroredControls(fixture), setOf("ai_sticker_cell")) }
        }
    }

    /** Checks [method]'s grid injection keeps every original instruction in order and every original branch on its target. */
    private fun assertGridInjected(method: MutableMethod, where: String, sites: Int) {
        val before = method.implementation!!.instructions.toList()
        val targets = before.indices.filter { before[it] is OffsetInstruction }.associateWith { before.branchTarget(it) }
        val grid = method.validateAiStickerGrid()
        assertEquals(sites, grid.sites.size, where)
        for (site in grid.sites) assertEquals(Opcode.INSTANCE_OF, before[site - 2].opcode, where)
        method.injectAiStickerGrid()
        val after = method.implementation!!.instructions.toList()
        fun moved(at: Int) = at + 7 * grid.sites.count { it <= at }
        assertEquals(before.size + 7 * sites, after.size, where)
        val addresses = after.runningFold(0) { sum, instruction -> sum + instruction.codeUnits }
        for (at in before.indices) {
            val now = after[moved(at)]
            // dexlib2 widens a goto whose jump grew past 8 bits (584 has one), and only that one; the target check below still pins it.
            if (before[at].opcode == Opcode.GOTO && now.opcode in setOf(Opcode.GOTO_16, Opcode.GOTO_32)) {
                assertTrue(addresses[after.branchTarget(moved(at))] - addresses[moved(at)] !in -128..127, "$where goto $at widened")
                continue
            }
            assertSame(before[at], now, "$where instruction $at")
        }
        for ((at, target) in targets) assertEquals(moved(target), after.branchTarget(moved(at)), "$where branch $at")
        for (site in grid.sites) {
            val block = site + 7 * grid.sites.count { it < site }
            assertEquals("ai_stickers", ((after[block] as ReferenceInstruction).reference as StringReference).string, where)
            assertEquals(grid.flag, (after[block] as OneRegisterInstruction).registerA, where)
            assertEquals("$SETTINGS->enabled(Ljava/lang/String;)Z", (after[block + 1] as ReferenceInstruction).reference.toString(), where)
            assertEquals(Opcode.MOVE_RESULT, after[block + 2].opcode, where)
            assertEquals(Opcode.IF_EQZ, after[block + 3].opcode, where)
            assertEquals(block + 6, after.branchTarget(block + 3), where)
            assertEquals(0, (after[block + 4] as NarrowLiteralInstruction).narrowLiteral, where)
            // On: straight back to the loop's hasNext, so the item never reaches the grid.
            assertEquals(Opcode.GOTO_16, after[block + 5].opcode, where)
            assertEquals(moved(grid.skip), after.branchTarget(block + 5), where)
            // Off: the flag gets back the instance-of result it held, then the branch runs as it shipped.
            assertEquals(1, (after[block + 6] as NarrowLiteralInstruction).narrowLiteral, where)
            assertSame(before[site], after[block + 7], where)
        }
    }

    @Test fun theGridSkipsOnlyTheGenerateItemsAndEveryOtherBranchKeepsItsTarget() {
        for (profile in controlProfiles.values.toSet()) for (ai in listOf(false, true)) {
            activeProfile = profile
            val fixture = aiStickerCellFixture(grid = true, gridAi = ai)
            val discovered = mirroredControls(fixture)
            // The grid stays the cell's one Generate menu source, so the cell hook is found alongside it.
            validateControls(discovered, setOf("ai_sticker_cell", "ai_sticker_grid"))
            val method = discovered.getValue("ai_sticker_grid").single() as MutableMethod
            val code = method.implementation!!.instructions.toList()
            val grid = method.validateAiStickerGrid()
            assertEquals(4, grid.flag)
            assertEquals("Ljava/util/Iterator;->hasNext()Z", (code[grid.skip] as ReferenceInstruction).reference.toString())
            val cell = aiCellFor(activeProfile.hooks.getValue("ai_sticker_cell").single())
            // 586 doesn't list the Generate AI item in the grid; a build that still lists it under its own label gets that branch skipped too.
            assertEquals(listOf(cell.menu) + listOfNotNull(cell.label.takeIf { ai }),
                grid.sites.map { (code[it] as NarrowLiteralInstruction).narrowLiteral })
            assertGridInjected(method, "fixture", if (ai) 2 else 1)
        }
        // A bare render that builds the menu cell with no loop around it is no grid.
        assertTrue(findAiStickerGrids(aiStickerCellFixture()).isEmpty())
        // An item branch whose label isn't a Generate label is no Generate item: the grid is found, and only its menu branch is skipped.
        activeProfile = SYNTHETIC_PROFILE
        val relabelled = mirroredControls(aiStickerCellFixture(gridAi = true, gridChange = "ai_label")).getValue("ai_sticker_grid").single() as MutableMethod
        val relabelledCode = relabelled.implementation!!.instructions.toList()
        assertEquals(listOf(aiCellFor(activeProfile.hooks.getValue("ai_sticker_cell").single()).menu),
            relabelled.validateAiStickerGrid().sites.map { (relabelledCode[it] as NarrowLiteralInstruction).narrowLiteral })
    }

    @Test fun aGridThatChangesShapeIsRefused() {
        for (change in listOf("menu_label", "flag", "cast", "back_edge", "entered", "ai_entered", "unfed", "stray")) {
            val fixture = aiStickerCellFixture(gridChange = change)
            assertTrue(findAiStickerGrids(fixture).isEmpty(), change)
            assertFailsWith<PatchException>(change) { validateControls(mirroredControls(fixture), setOf("ai_sticker_grid")) }
        }
        // The stock grid passes the same checks, so each refusal above is the change's own.
        validateControls(mirroredControls(aiStickerCellFixture(grid = true)), setOf("ai_sticker_grid"))
    }

    @Tag("native") @Test fun exactStockGridSkipsOnlyItsGenerateMenuBranch() {
        val apks = stockApksByProfile()
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val grids = findAiStickerGrids(StockFixtureCache.classes(apk))
            assertEquals(activeProfile.hooks.getValue("ai_sticker_grid"), grids.map { it.hookId() }.toSet(), code)
            assertGridInjected(MutableMethod(grids.single()), code, 1)
        }
    }

    @Tag("native") @Test fun exactStockInputsKeepEveryLifecycleInstructionAndNativeCellBody() {
        val apks = stockApksByProfile()
        assertEquals(controlProfiles.values.toSet().size, apks.size)
        for (apk in apks) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val expectedHash = Files.readAllLines(Path.of("../scripts/profiles/$code.txt")).single { it.startsWith("sha256 ") }.substringAfter(' ')
            val digest = MessageDigest.getInstance("SHA-256")
            Files.newInputStream(apk).use { input -> val buffer = ByteArray(1024 * 1024); while (true) { val n = input.read(buffer); if (n < 0) break; digest.update(buffer, 0, n) } }
            assertEquals(expectedHash, digest.digest().joinToString("") { "%02x".format(it) })
            val classes = StockFixtureCache.classes(apk)
            val discovered = mirroredControls(classes)
            validateControls(discovered, setOf("ai_sticker_cell", "screenshot_viewers", EMOJI_DRAWER, ANALYTICS_UPLOADS, MESSAGE_LOG))
            // The emoji drawer rides on the same discovery: every flag read takes the helper and nothing else moves.
            val drawerReads = discovered.getValue(EMOJI_DRAWER).sumOf { assertEmojiDrawerInjected(it, "$code ${it.hookId()}") }
            // 586's family B asked one shared getter for all of them. Since 587 each hook reads the flag once (587 and 588
            // had three hooks, 590 has its getter alone), so the reads follow the build's own hook count.
            assertEquals(activeProfile.hooks.getValue(EMOJI_DRAWER).size, drawerReads, code)
            // So do the analytics uploads: each entry point keeps every original instruction after the switch's guard.
            for (native in discovered.getValue(ANALYTICS_UPLOADS)) {
                val method = MutableMethod(native)
                val before = method.implementation!!.instructions.toList()
                method.injectAnalyticsUpload()
                val after = method.implementation!!.instructions.toList()
                assertEquals(before, after.drop(after.size - before.size), "$code ${native.hookId()}")
            }
            // The message log lands on the one new-message notification constructor and keeps its body after the guard.
            val notification = discovered.getValue(MESSAGE_LOG).single()
            assertEquals(activeProfile.hooks.getValue(MESSAGE_LOG).single(), notification.hookId(), code)
            val logMethod = MutableMethod(notification)
            val logBefore = logMethod.implementation!!.instructions.toList()
            logMethod.injectMessageLog()
            val logAfter = logMethod.implementation!!.instructions.toList()
            assertEquals(logBefore, logAfter.drop(logAfter.size - logBefore.size), "$code ${notification.hookId()}")
            val cell = discovered.getValue("ai_sticker_cell").single()
            assertEquals(activeProfile.hooks.getValue("ai_sticker_cell").single(), cell.hookId())
            val viewers = discovered.getValue("screenshot_viewers")
            assertEquals(4, viewers.sumOf { it.screenshotViewerSites().size })
            for (native in viewers) {
                val method = MutableMethod(native)
                val before = method.implementation!!.instructions.toList()
                val sites = method.screenshotViewerSites()
                method.injectScreenshotViewer()
                val after = method.implementation!!.instructions.toList()
                assertEquals(before.filterIndexed { i, _ -> i !in sites }, after.filterIndexed { i, _ -> i !in sites }, code)
            }
            val render = MutableMethod(cell)
            val before = render.implementation!!.instructions.toList()
            val tries = render.implementation!!.tryLocations()
            render.injectAiStickerCell()
            val after = render.implementation!!.instructions.toList()
            assertEquals(before, after.drop(12), code)
            assertShiftedTries(tries, render, after.take(12).sumOf { it.codeUnits })
            assertEquals(4, render.implementation!!.tryBlocks.size)
        }
    }
}

package app.hushmessenger.patches.controls

import app.hushmessenger.patches.useClasses
import app.hushmessenger.patches.withPatcherContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

private const val FRAGMENT = "LX/HAs;"
private const val MENU = "LX/Idm;"
private const val ICON = "LX/1hJ;"
private const val HANDLER = "LX/Jlk;"
private const val BUILDER = "LX/JgG;->onClick(Landroid/view/View;)V"
/** Where 589's onClick hands the tap, with the case it picked. */
private const val MERGED_BUILDER = "LX/JgG;->A02(LX/JgG;Landroid/view/View;I)V"
private const val SWAPPED_BUILDER = "LX/JgG;->A01(Landroid/view/View;LX/JgG;I)V"
private const val LABEL_OF = "LX/CW2;->A0w(Landroidx/fragment/app/Fragment;I)Ljava/lang/String;"
private const val ADD_ITEM = "$FRAGMENT->A0f($ICON$FRAGMENT${MENU}Ljava/lang/String;I)V"
private const val CONTROLLER = "$FRAGMENT->A0D($FRAGMENT)LX/JQP;"
private const val SAVE_ID = 0x7f0b0652L

/** The card controllers Save works for, listed as 580 (346013440) first did and every 583 build still does. */
private val CARD_TYPES = """
    instance-of v1, v2, LX/HBq;
    if-nez v1, :save
    instance-of v1, v2, LX/IVH;
    if-nez v1, :save
    instance-of v1, v2, LX/IVG;
    if-eqz v1, :own_rest
""".trimIndent()

/** The story viewer's More options menu, cut down to the check, one item for anyone's story and your own story's first two. */
private fun builderBody() = """
    iget-object v6, p0, LX/JgG;->A00:Ljava/lang/Object;
    check-cast v6, $FRAGMENT
    const-string v3, "$STORY_MENU_TAG"
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;
    move-result-object v7
    invoke-static {v7}, LX/JXT;->A01(Landroid/content/Context;)$MENU
    move-result-object v5
    invoke-virtual {v6}, $FRAGMENT->A1p()Z
    move-result v3
    const/4 v4, 0x1
    const-string v13, "Required value was null."
    if-nez v3, :own
    iget-boolean v1, v6, $FRAGMENT->A10:Z
    if-nez v1, :own
    iget-object v1, v6, $FRAGMENT->A0R:$MONTAGE_CARD
    const/4 v4, 0x0
    if-eqz v1, :handler
    const v3, 0x7f0b142e
    const v1, 0x7f142dfc
    invoke-static {v6, v1}, $LABEL_OF
    move-result-object v2
    sget-object v1, $ICON->A6q:$ICON
    invoke-static {v1, v6, v5, v2, v3}, $ADD_ITEM
    goto :handler
    :own
    invoke-static {v6}, $FRAGMENT->A0l($FRAGMENT)V
    if-eqz v3, :own_rest
    invoke-static {v6}, $CONTROLLER
    move-result-object v2
""".trimIndent() + "\n" + CARD_TYPES + "\n" + """
    :save
    const v3, 0x7f0b0652
    const v1, 0x7f142dff
    invoke-static {v6, v1}, $LABEL_OF
    move-result-object v2
    sget-object v1, $ICON->A2f:$ICON
    invoke-static {v1, v6, v5, v2, v3}, $ADD_ITEM
    :own_rest
    const v3, 0x7f0b05d2
    const v1, 0x7f142dfe
    invoke-static {v6, v1}, $LABEL_OF
    move-result-object v2
    sget-object v1, $ICON->A78:$ICON
    invoke-static {v1, v6, v5, v2, v3}, $ADD_ITEM
    :handler
    new-instance v1, $HANDLER
    invoke-direct {v1, v6}, $HANDLER-><init>($FRAGMENT)V
    invoke-virtual {v5, v1}, LX/Ntp;->A0P(LX/Q2E;)V
    return-void
""".trimIndent()

class SaveStoriesTest {
    private fun builder(body: String = builderBody()) = fixtureMethod(BUILDER, body, registers = 16)

    @Test fun helperSurvivesAnAlreadyMaterializedDirectMethodSet(@TempDir temporary: Path) {
        val classes = listOf(fixtureClass("LX/JgG;", listOf(builder())), handlerClass()) + screenHostClasses()
        val previousProfile = activeProfile
        val previousControls = discoveredControls
        try {
            activeProfile = SYNTHETIC_PROFILE
            withPatcherContext(lifecycleApk(temporary.resolve("input"), classes), temporary.resolve("work")) { _, context ->
                context.useClasses(classes.toSet())
                val owner = context.mutableClassDefBy("LX/JgG;")
                assertTrue(owner.directMethods.isEmpty())
                discoveredControls = mirroredControls(classes)
                saveStoriesPatch.execute(context)
                assertEquals(1, owner.methods.count { it.name == STORY_SAVE_HELPER })
                assertEquals(1, owner.directMethods.count { it.name == STORY_SAVE_HELPER })
                val emitted = DexBackedDexFile(Opcodes.forApi(28), java.nio.ByteBuffer.wrap(lifecycleDex(listOf(owner)))).classes.single()
                assertEquals(1, emitted.methods.count { it.name == STORY_SAVE_HELPER })
                assertEquals(1, emitted.directMethods.count { it.name == STORY_SAVE_HELPER })
            }
        } finally {
            activeProfile = previousProfile
            discoveredControls = previousControls
            bundledControls.clear()
        }
    }

    private fun handlerClass(id: String = "0x7f0b0652", tag: String = STORY_SAVE_TAG, extra: List<Method> = emptyList()) =
        fixtureClass(HANDLER, listOf(fixtureMethod("$HANDLER->CX9(Landroid/view/MenuItem;)V", """
            invoke-interface {p1}, Landroid/view/MenuItem;->getItemId()I
            move-result v4
            const v3, $id
            const/4 v9, 0x0
            if-ne v4, v3, :other
            const-string v3, "$tag"
            return-void
            :other
            return-void
        """.trimIndent(), registers = 12)) + extra)

    private fun reference(instruction: Instruction) = (instruction as ReferenceInstruction).reference.toString()

    private fun args(instruction: Instruction) = (instruction as FiveRegisterInstruction).let {
        listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG).take(it.registerCount)
    }

    @Test fun yourOwnStorysSaveItemAndTheOtherPathAreFound() {
        val save = builder().validateStorySave()
        assertEquals(14, save.others)
        assertEquals(6, save.fragment)
        assertEquals(5, save.menu)
        assertEquals(FRAGMENT, save.fragmentType)
        assertEquals(MENU, save.menuType)
        assertEquals(CONTROLLER, save.controller)
        assertEquals(listOf("LX/HBq;", "LX/IVH;", "LX/IVG;"), save.saveable)
        assertEquals(SAVE_ID, save.id)
        assertEquals(0x7f142dffL, save.label)
        assertEquals(LABEL_OF, save.labelOf)
        assertEquals("$ICON->A2f:$ICON", save.icon)
        assertEquals(ADD_ITEM, save.addItem)
        assertEquals(HANDLER, save.handler)
    }

    @Test fun helperAddsTheSameItemOnlyWhileTheSwitchIsOn() {
        val helper = storySaveHelper("LX/JgG;", builder().validateStorySave())
        assertEquals(STORY_SAVE_HELPER, helper.name)
        assertEquals(listOf(FRAGMENT, MENU), helper.parameterTypes.map { it.toString() })
        assertTrue(AccessFlags.STATIC.isSet(helper.accessFlags))
        val code = helper.implementation!!.instructions.toList()
        val done = code.lastIndex
        assertEquals(Opcode.RETURN_VOID, code[done].opcode)
        assertEquals("$SETTINGS->saveAnyStory()Z", reference(code[0]))
        assertEquals(done, code.branchTarget(2))
        // Six registers with two parameters: p0, the fragment, is v4 and p1, the menu, is v5.
        assertEquals(CONTROLLER, reference(code[3]))
        assertEquals(listOf(4), args(code[3]))
        assertEquals(done, code.branchTarget(5))
        assertEquals(listOf("LX/HBq;", "LX/IVH;", "LX/IVG;"), listOf(6, 8, 10).map { reference(code[it]) })
        val add = code.indexOfFirst { it is WideLiteralInstruction && it.wideLiteral == SAVE_ID }
        assertEquals(listOf(add, add, done), listOf(7, 9, 11).map { code.branchTarget(it) })
        assertEquals(LABEL_OF, reference(code[add + 2]))
        assertEquals(listOf(4, 1), args(code[add + 2]))
        assertEquals(ADD_ITEM, reference(code[done - 1]))
        assertEquals(listOf(1, 4, 5, 2, 3), args(code[done - 1]))
    }

    @Test fun otherPeoplesStoriesCallTheHelperBeforeTheirOwnItems() {
        val method = builder()
        val save = method.validateStorySave()
        val before = method.implementation!!.instructions.toList()
        method.injectStorySave(save)
        val code = method.implementation!!.instructions.toList()
        assertEquals("LX/JgG;->$STORY_SAVE_HELPER($FRAGMENT$MENU)V", reference(code[14]))
        assertEquals(listOf(6, 5), args(code[14]))
        assertEquals(before.take(14), code.take(14))
        assertEquals(before.drop(14), code.drop(15))
        // Both branches to your own story's items still go past the helper.
        val own = code.indexOfFirst { it is ReferenceInstruction && reference(it) == "$FRAGMENT->A0l($FRAGMENT)V" }
        assertEquals(listOf(own, own), listOf(11, 13).map { code.branchTarget(it) })
    }

    @Test fun aMenuThatChangedShapeIsRejected() {
        fun rejects(body: String) = assertFailsWith<PatchException> { builder(body).validateStorySave() }
        val body = builderBody()
        rejects(body.replace("return-void", "invoke-static {v7}, LX/JXT;->A01(Landroid/content/Context;)$MENU\nmove-result-object v5\n" +
            "invoke-virtual {v6}, $FRAGMENT->A1p()Z\nmove-result v3\nif-nez v3, :own\n" +
            "iget-boolean v1, v6, $FRAGMENT->A10:Z\nif-nez v1, :own\nreturn-void"))
        rejects(body.replace("const/4 v4, 0x1\n", "const/4 v5, 0x1\n"))
        rejects(body.replace("iget-object v1, v6, $FRAGMENT->A0R", ":others\niget-object v1, v6, $FRAGMENT->A0R")
            .replace("goto :handler\n", "goto :others\n"))
        rejects(body.replace("if-eqz v3, :own_rest", "if-eqz v4, :own_rest"))
        rejects(body.replace("move-result-object v2\ninstance-of v1, v2, LX/HBq;", "move-result-object v2\nconst/4 v1, 0x0\ninstance-of v1, v2, LX/HBq;"))
        rejects(body.replace("instance-of v1, v2, LX/IVH;", "instance-of v1, v7, LX/IVH;"))
        rejects(body.replace("if-nez v1, :save\ninstance-of v1, v2, LX/IVG;", "if-nez v1, :own_rest\ninstance-of v1, v2, LX/IVG;"))
        rejects(body.replace("const v1, 0x7f142dff\ninvoke-static {v6, v1}", "const v1, 0x7f142dff\ninvoke-static {v7, v1}"))
        rejects(body.replace("sget-object v1, $ICON->A2f:$ICON\ninvoke-static {v1, v6, v5, v2, v3}",
            "sget-object v1, $ICON->A2f:$ICON\ninvoke-static {v1, v6, v7, v2, v3}"))
        rejects(body.replace("invoke-virtual {v5, v1}, LX/Ntp;->A0P(LX/Q2E;)V\n", ""))
        rejects(body.replace("return-void", "new-instance v1, $HANDLER\ninvoke-direct {v1, v6}, $HANDLER-><init>($FRAGMENT)V\n" +
            "invoke-virtual {v5, v1}, LX/Ntp;->A0P(LX/Q2E;)V\nreturn-void"))
        assertFailsWith<PatchException> { fixtureMethod("LX/JgG;->A01(Landroid/view/View;)V", body, registers = 16).validateStorySave() }
    }

    // 589 moves the button's body out of onClick into a static (owner, View, int) method onClick hands the tap to.
    @Test fun a589MenuInTheMethodOnClickHandsTheTapToReadsTheSame() {
        val static = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value
        val method = fixtureMethod(MERGED_BUILDER, builderBody(), registers = 16, flags = static)
        assertTrue(method.isStoryMenuBuilderShape())
        val save = method.validateStorySave()
        assertEquals(listOf(14, 6, 5), listOf(save.others, save.fragment, save.menu))
        method.injectStorySave(save)
        val code = method.implementation!!.instructions.toList()
        assertEquals("LX/JgG;->$STORY_SAVE_HELPER($FRAGMENT$MENU)V", reference(code[14]))
        assertEquals(listOf(6, 5), args(code[14]))
        // The same method as an instance one, or a static one taking another class, isn't it.
        assertFailsWith<PatchException> { fixtureMethod(MERGED_BUILDER, builderBody(), registers = 16).validateStorySave() }
        assertFailsWith<PatchException> {
            fixtureMethod(MERGED_BUILDER.replace("A02(LX/JgG;", "A02(LX/Other;"), builderBody(), registers = 16, flags = static).validateStorySave()
        }
        // 347826144 hands the view first and the owner second. The menu reads the same; another class there still isn't it.
        val swapped = fixtureMethod(SWAPPED_BUILDER, builderBody(), registers = 16, flags = static)
        assertTrue(swapped.isStoryMenuBuilderShape())
        assertEquals(listOf(14, 6, 5), swapped.validateStorySave().let { listOf(it.others, it.fragment, it.menu) })
        assertFailsWith<PatchException> {
            fixtureMethod(SWAPPED_BUILDER.replace("View;LX/JgG;", "View;LX/Other;"), builderBody(), registers = 16, flags = static).validateStorySave()
        }
    }

    @Test fun a587MenuAsksTheCardsControllerAndTheHelperAsksTheSame() {
        val canSave = "LX/JQP;->A0B()Z"
        val ask = "invoke-virtual {v2}, $canSave\nmove-result v1\nif-eqz v1, :own_rest"
        val body = builderBody().replace(CARD_TYPES, ask)
        val save = builder(body).validateStorySave()
        assertEquals(canSave, save.canSave)
        assertEquals(emptyList<String>(), save.saveable)
        assertEquals(listOf(14, 6, 5), listOf(save.others, save.fragment, save.menu))
        assertEquals(SAVE_ID, save.id)
        assertEquals(ADD_ITEM, save.addItem)
        assertEquals(HANDLER, save.handler)

        val code = storySaveHelper("LX/JgG;", save).implementation!!.instructions.toList()
        val done = code.lastIndex
        assertEquals(CONTROLLER, reference(code[3]))
        assertEquals(done, code.branchTarget(5))
        assertEquals(canSave, reference(code[6]))
        assertEquals(listOf(0), args(code[6]))
        assertEquals(Opcode.MOVE_RESULT, code[7].opcode)
        assertEquals(done, code.branchTarget(8))
        assertTrue(code[9] is WideLiteralInstruction && (code[9] as WideLiteralInstruction).wideLiteral == SAVE_ID)
        assertEquals(ADD_ITEM, reference(code[done - 1]))

        val method = builder(body)
        method.injectStorySave(save)
        assertEquals("LX/JgG;->$STORY_SAVE_HELPER($FRAGMENT$MENU)V", reference(method.implementation!!.instructions.toList()[14]))

        fun rejects(changed: String) = assertFailsWith<PatchException> { builder(body.replace(ask, changed)).validateStorySave() }
        // Another class's question, another register's card, the answer read elsewhere, and a no that lands somewhere else.
        rejects(ask.replace("LX/JQP;", "LX/JQQ;"))
        rejects(ask.replace("{v2}", "{v6}"))
        rejects(ask.replace("if-eqz v1", "if-eqz v3"))
        rejects(ask.replace(":own_rest", ":handler"))
    }

    @Test fun aLaterCheckOfTheSameShapeWithoutAMenuIsSkipped() {
        // A merged onClick can ask its fragment manager the same way later on, with no menu built first. That
        // question is skipped, and the same question asked right after a second menu build is refused.
        val decoy = listOf(
            "invoke-virtual {p1}, Landroidx/fragment/app/Fragment;->getParentFragmentManager()LX/0XE;",
            "move-result-object v8",
            "invoke-virtual {v8}, LX/0XE;->A1V()Z",
            "move-result v1",
            "if-nez v1, :done",
            "iget-boolean v1, v8, LX/0XE;->A0B:Z",
            "if-nez v1, :done",
            "const-string v4, \"SpectraGamesPickerFragment\"",
            ":done",
            "return-void",
        ).joinToString("\n")
        val save = builder(builderBody().replace("return-void", decoy)).validateStorySave()
        assertEquals(listOf(14, 6, 5), listOf(save.others, save.fragment, save.menu))
        assertEquals(MENU, save.menuType)
        val menuBuilt = decoy.replace("invoke-virtual {p1}, Landroidx/fragment/app/Fragment;->getParentFragmentManager()LX/0XE;",
            "invoke-static {v7}, LX/JXT;->A01(Landroid/content/Context;)$MENU")
        assertFailsWith<PatchException> { builder(builderBody().replace("return-void", menuBuilt)).validateStorySave() }
        // With no menu built before the real question either, nothing is left to patch.
        assertFailsWith<PatchException> { builder(builderBody().replace("return-void", decoy).replace(
            "invoke-static {v7}, LX/JXT;->A01(Landroid/content/Context;)$MENU", "invoke-virtual {v6}, $FRAGMENT->A1q()$MENU")).validateStorySave() }
    }

    @Test fun everySupportedBuildGetsSaveFromItsOwnMenu() {
        val root = System.getenv("HUSH_NATIVE_FIXTURES")
        assumeTrue(root != null, "Set HUSH_NATIVE_FIXTURES to the exact stock fixture directory")
        val apks = Files.list(Path.of(root!!)).use { it.filter { p -> p.toString().endsWith(".apk") }.sorted().toList() }
        assertEquals(controlProfiles.size, apks.size)
        try {
            for (apk in apks) {
                val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
                activeProfile = controlProfileFor(code)
                val dex = DexFileFactory.loadDexContainer(apk.toFile(), Opcodes.forApi(35))
                val classes = dex.dexEntryNames.flatMap { dex.getEntry(it)!!.dexFile.classes }
                val discovered = mirroredControls(classes)
                validateControls(discovered, setOf("save_stories"))
                val original = discovered.getValue("save_stories").single()
                assertEquals(activeProfile.hooks.getValue("save_stories"), setOf(original.hookId()), code)
                val builder = MutableMethod(original)
                val save = builder.validateStorySave()
                classes.single { it.type == save.handler }.validateStoryMenuHandler(save)
                // Most 587 builds ask the card's controller where 586 listed the card types; each build does one or the other.
                assertTrue(save.saveable.isEmpty() == (save.canSave != null), code)
                storySaveHelper(original.definingClass, save)
                val before = builder.implementation!!.instructions.toList()
                builder.injectStorySave(save)
                val after = builder.implementation!!.instructions.toList()
                assertEquals("${original.definingClass}->$STORY_SAVE_HELPER(${save.fragmentType}${save.menuType})V", reference(after[save.others]), code)
                val call = after[save.others] as FiveRegisterInstruction
                assertEquals(listOf(2, save.fragment, save.menu), listOf(call.registerCount, call.registerC, call.registerD), code)
                // The call can drop the nop that pads a switch table further down, so padding isn't stock code here.
                fun List<Instruction>.unpadded() = filter { it.opcode != Opcode.NOP }
                assertStockKept(before.unpadded(), after.filterIndexed { i, _ -> i != save.others }.unpadded(), code)
            }
        } finally {
            activeProfile = SYNTHETIC_PROFILE
        }
    }

    @Test fun theHandlerMustSaveTheItemTheMenuAdds() {
        val save = builder().validateStorySave()
        handlerClass().validateStoryMenuHandler(save)
        assertFailsWith<PatchException> { handlerClass(id = "0x7f0b05d2").validateStoryMenuHandler(save) }
        assertFailsWith<PatchException> { handlerClass(tag = "menu_item_delete").validateStoryMenuHandler(save) }
        val second = fixtureMethod("$HANDLER->A00()V", "const-string v0, \"$STORY_SAVE_TAG\"\nreturn-void", registers = 2)
        assertFailsWith<PatchException> { handlerClass(extra = listOf(second)).validateStoryMenuHandler(save) }
    }
}

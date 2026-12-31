/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.maintabs

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.util.names.addInstruction
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.util.names.origType
import app.morphe.util.names.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.branchTarget
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.TelegramNames
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import app.morphe.util.names.origName
import app.morphe.util.names.tgMutableClassDefBy

/** Plus keeps its own bottom bar, whose sides aren't padded by one size, so the compact bar stays out there. */
private const val PLUS_COMPACT = "the bar's four sides are no longer padded by one size"

/** Telegram's main screen, its bar and tab views, its pager and the runtime. */
class HideContactsTabFixtureTest {
    @Test fun `Hide News tab hooks all four tab call sites and refuses cleanly when changed`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val plan = context.resolveMainTabs()
            val news = context.resolveHideNewsTab(plan)
            assertNull("$name: ${news.missing}", news.missing)
            assertEquals("$name: 4 tab sites", 4, news.sites.size)
            assertEquals(name, compactWarnings(build), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })
            for (site in news.sites) {
                val body = site.method.controlBody()
                val hooks = body.indices.filter { body[it].controlRef() == NEWS_TAB_ALLOWED }
                assertEquals("$name: ${site.method.definingClass}->${site.method.name}", 1, hooks.size)
                val at = hooks.single()
                assertEquals("$name: move-result after hook", Opcode.MOVE_RESULT, body[at + 1].opcode)
                assertEquals("$name: same register", body[at].namedRegisters(), body[at + 1].namedRegisters())
            }
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "hideNewsTab" }.controlBody()
            assertEquals("$name: hideNewsTab", 1L, (status.first() as WideLiteralInstruction).wideLiteral)

            // Refusal: without MessagesController, Hide News tab logs a warning and leaves MainTabs untouched.
            val missingCtx = PatchContexts.of(ExtensionDex.classes() + hosts(build, leaveOut = setOf("Lorg/telegram/messenger/MessagesController;")))
            val warnings = PatchLogCapture.warnings { hideContactsTabPatch.execute(missingCtx) }
            assertTrue("$name: $warnings", warnings.any { it.endsWith("The patch goes on without Hide News tab.") })
            val disabled = missingCtx.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "hideNewsTab" }.controlBody()
            assertEquals("$name: hideNewsTab disabled", 0L, (disabled.first() as WideLiteralInstruction).wideLiteral)
        }
    }

    @Test fun `the Contacts tab is hidden each time the bar is set, and the stubs reach the bar and the pager`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val plan = context.resolveMainTabs()
            assertEquals("$name: one swipe question each way", listOf(true, false), plan.gates.map { it.forward })
            assertEquals("$name: Contacts comes after Chats and News", 2, plan.contactsTab)
            assertTrue("$name: no later setting of the Contacts tab", plan.setAgain.isEmpty())

            // News off, Contacts is the second page; News on, there's no Contacts page.
            val screen = context.tgMutableClassDefBy(plan.screen)
            assertEquals(name, listOf(CONTACTS), pagesBuilt(screen, CONTACTS_SCREEN, plan.folds + (plan.news to 0)))
            assertEquals(name, emptyList<Int>(), pagesBuilt(screen, CONTACTS_SCREEN, plan.folds + (plan.news to 1)))

            val oldShown = ImmutableMethod.of(plan.shown)
            val shownBefore = oldShown.controlBody()
            assertEquals("$name: the hook follows the Contacts tab's setting", plan.setTab, shownBefore[plan.shownAt - 1].controlRef())
            assertTrue("$name: which follows the News choice", shownBefore.take(plan.shownAt).any {
                it.opcode == Opcode.IGET_BOOLEAN && it.controlRef() == plan.news
            })
            assertTrue("$name: and only falls into the hook's place", onlyFallsInto(oldShown, plan.shownAt))
            // Plus's own Contacts switch reads off where these read it: the stock index, which the pin keeps.
            fun pinsIn(method: Any) = plan.pins.filter { it.first === method }.map { it.second }
            assertEquals(name, compactWarnings(build), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })

            // The tab method: the hook right after the Contacts tab is set, with this and the animated flag.
            val shownAfter = plan.shown.controlBody()
            assertEquals("$name: one instruction", shownBefore.size + 1, shownAfter.size)
            val hook = shownAfter[plan.shownAt]
            assertEquals(Opcode.INVOKE_STATIC, hook.opcode)
            assertEquals(TABS_SHOWN, hook.controlRef())
            assertEquals("$name: this and the animated flag",
                listOf(oldShown.localRegisterCount(), oldShown.localRegisterCount() + 1), hook.namedRegisters())
            assertStock(name, shownBefore, shownAfter, pinsIn(plan.shown)) { if (it < plan.shownAt) it else it + 1 }
            assertBranchesKept(name, oldShown, plan.shown) { if (it < plan.shownAt) it else it + 1 }

            // The stubs reach the bar, the kept tabs and the pager the way Telegram does.
            val runtime = context.tgMutableClassDefBy(MAIN_TABS).methods
            fun stub(method: String) = runtime.single { it.origName == method }.controlBody()
            val hide = stub("hideContacts")
            assertEquals(plan.screen, hide.first().controlRef())
            assertEquals(Opcode.CHECK_CAST, hide.first().opcode)
            assertEquals(listOf(plan.bar, plan.tabs), hide.filter { it.opcode == Opcode.IGET_OBJECT }.map { it.controlRef() })
            // The tab taken from the kept tabs is the Contacts one.
            val aget = hide.indexOfFirst { it.opcode == Opcode.AGET_OBJECT }
            val contactsIndex = hide[(aget - 1 downTo 0).first { hide[it].namedRegisters().firstOrNull() == hide[aget].namedRegisters()[2] }]
            assertEquals(Opcode.CONST_4, contactsIndex.opcode)
            assertEquals(plan.contactsTab, (contactsIndex as NarrowLiteralInstruction).narrowLiteral)
            val call = hide.indexOfFirst { it.opcode == Opcode.INVOKE_VIRTUAL }
            assertEquals(plan.setTab, hide[call].controlRef())
            assertEquals(hide[aget].namedRegisters()[0], hide[call].namedRegisters()[1])
            // Hidden, with the animation the bar's own change has (p1, the last of six registers).
            val visible = (aget + 1 until call).single { hide[it].opcode == Opcode.CONST_4 && hide[it].namedRegisters()[0] == hide[call].namedRegisters()[2] }
            assertEquals(0, (hide[visible] as NarrowLiteralInstruction).narrowLiteral)
            assertEquals(5, hide[call].namedRegisters()[3])

            val page = stub("page")
            assertEquals(listOf(Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.IF_EQZ, Opcode.IGET, Opcode.RETURN, Opcode.CONST_4, Opcode.RETURN),
                page.map { it.opcode })
            assertEquals(listOf(plan.screen, plan.pager, plan.position), listOf(page[0], page[1], page[3]).map { it.controlRef() })
            assertEquals(-1, (page[5] as NarrowLiteralInstruction).narrowLiteral)

            val chats = stub("showChats")
            assertEquals(plan.screen, chats.first().controlRef())
            assertEquals(plan.pager, chats.single { it.opcode == Opcode.IGET_OBJECT }.controlRef())
            assertEquals(listOf(plan.slide, plan.set, plan.mark), chats.filter { it.opcode == Opcode.INVOKE_VIRTUAL }.map { it.controlRef() })
            val first = chats.single { it.opcode == Opcode.CONST_4 }
            assertEquals(0, (first as NarrowLiteralInstruction).narrowLiteral)
            for (call in chats.filter { it.opcode == Opcode.INVOKE_VIRTUAL }) assertEquals(first.namedRegisters()[0], call.namedRegisters()[1])
            // The screen marks Chats with the animation it was given (p0 and p1, the last of four registers).
            assertEquals(listOf(2, first.namedRegisters()[0], 3), chats.filter { it.opcode == Opcode.INVOKE_VIRTUAL }.last().namedRegisters())

            // Contacts shows where News doesn't, read off the screen's own field.
            val shownStub = stub("contactsShown")
            assertEquals(listOf(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.IGET_BOOLEAN, Opcode.XOR_INT_LIT8, Opcode.RETURN,
                Opcode.CONST_4, Opcode.RETURN), shownStub.map { it.opcode })
            assertEquals(listOf(plan.screen, plan.screen, plan.news), shownStub.take(4).mapNotNull { it.controlRef() })
            assertEquals(1, (shownStub[4] as NarrowLiteralInstruction).narrowLiteral)

            // The pager hands back its main screen, and nothing for anything else.
            val pagerType = plan.pager.substringAfter(":")
            val behind = stub("pagerScreen")
            assertEquals(listOf(pagerType, plan.screen), behind.filter { it.opcode == Opcode.INSTANCE_OF }.map { it.controlRef() })
            assertEquals(listOf(plan.pagerScreen), behind.filter { it.opcode == Opcode.IGET_OBJECT }.map { it.controlRef() })

            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "hideContactsTab" }.controlBody()
            assertEquals(1L, (status.first() as WideLiteralInstruction).wideLiteral)
        }
    }

    @Test fun `a swipe that would land on the hidden Contacts page asks the runtime for its page, and the bar's highlight follows`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val plan = context.resolveMainTabs()
            val base = plan.swipeStart.substringBefore("->")
            val start = context.tgMutableClassDefBy(base).methods
                .single { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == plan.swipeStart }
            val stockStart = ImmutableMethod.of(start)
            val startBefore = stockStart.controlBody()
            // Read independently: the start's one write of a page number other than the page showing,
            // the page showing plus or minus one.
            val flow = ControlFlow.of(stockStart)
            val writes = startBefore.indices.filter { at ->
                val field = startBefore[at].controlField()
                startBefore[at].opcode == Opcode.IPUT && field?.definingClass == start.definingClass && field.type == "I" &&
                    startBefore[at].controlRef() != plan.position &&
                    flow.instructions.indices.any { from -> at in flow.normal[from] && startBefore[from].opcode == Opcode.ADD_INT_2ADDR &&
                        startBefore[from].namedRegisters()[0] == startBefore[at].namedRegisters()[0] }
            }
            assertEquals("$name: the next page is written once", 1, writes.size)
            val nextAt = writes.single()
            val (value, self) = startBefore[nextAt].namedRegisters()
            assertEquals("$name: by the pager itself", stockStart.localRegisterCount(), self)
            val nextField = startBefore[nextAt].controlRef()
            // The pager's own update after each move, which hands the screen where its pages are.
            val pagerType = plan.pager.substringAfter(":")
            val updates = context.tgMutableClassDefBy(pagerType).methods.filter { m ->
                m.controlBody().any { it.opcode == Opcode.INVOKE_VIRTUAL && it.call()?.let { c ->
                    c.definingClass == plan.screen && c.parameterTypes.map(Any::toString) == listOf("Z", "F") } == true } &&
                    m.controlBody().any { it.call()?.let { c -> c.returnType == "F" && c.parameterTypes.isEmpty() } == true }
            }
            assertEquals("$name: one update reads the animated position", 1, updates.size)
            val update = updates.single()
            val stockUpdate = ImmutableMethod.of(update)
            val updateBefore = stockUpdate.controlBody()
            val positionAt = updateBefore.indexOfFirst { it.call()?.let { c -> c.returnType == "F" && c.parameterTypes.isEmpty() } == true } + 1
            assertEquals(name, Opcode.MOVE_RESULT, updateBefore[positionAt].opcode)
            val position = updateBefore[positionAt].namedRegisters().single()
            val handed = updateBefore.first { it.call()?.let { c -> c.definingClass == plan.screen && c.parameterTypes.map(Any::toString) == listOf("Z", "F") } == true }
            assertEquals("$name: the position goes to the screen", position, handed.namedRegisters()[2])
            val screenRegister = handed.namedRegisters()[0]
            val gatesBefore = plan.gates.map { ImmutableMethod.of(it.method).controlBody().map(::operands) }
            assertEquals(name, compactWarnings(build), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })

            // The start: right after the write, the runtime's page goes back into the same field. The side menu's hook is first.
            val startAfter = start.controlBody()
            val at = nextAt + 2
            assertEquals("$name: three instructions after the write", startBefore.size + 4, startAfter.size)
            assertEquals(name, listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IPUT), startAfter.subList(at, at + 3).map { it.opcode })
            assertEquals(name, "$MAIN_TABS->swipeTarget(Ljava/lang/Object;I)I", startAfter[at].controlRef())
            assertEquals("$name: the pager and the page Telegram worked out", listOf(self, value), startAfter[at].namedRegisters())
            assertEquals(name, listOf(value), startAfter[at + 1].namedRegisters())
            assertEquals("$name: written back where Telegram wrote it", listOf(value, self), startAfter[at + 2].namedRegisters())
            assertEquals(name, nextField, startAfter[at + 2].controlRef())
            assertStock("$name swipe start", startBefore, startAfter) { if (it <= nextAt) it + 1 else it + 4 }
            assertTrue("$name: nothing jumps into the hook", onlyFallsInto(stockStart, nextAt + 1))

            // The swipe questions stay Telegram's: the page past Contacts is where the swipe goes, not a stop.
            assertEquals("$name: the swipe questions are untouched", gatesBefore, plan.gates.map { it.method.controlBody().map(::operands) })

            // The update: the position the screen gets for the bar goes past the runtime first.
            val updateAfter = update.controlBody()
            assertEquals(name, updateBefore.size + 2, updateAfter.size)
            assertEquals(name, "$MAIN_TABS->barPosition(Ljava/lang/Object;F)F", updateAfter[positionAt + 1].controlRef())
            assertEquals("$name: the screen and the position", listOf(screenRegister, position), updateAfter[positionAt + 1].namedRegisters())
            assertEquals(name, Opcode.MOVE_RESULT, updateAfter[positionAt + 2].opcode)
            assertEquals(name, listOf(position), updateAfter[positionAt + 2].namedRegisters())
            assertStock("$name update", updateBefore, updateAfter) { if (it <= positionAt) it else it + 2 }
            assertTrue("$name: nothing jumps into the hook", onlyFallsInto(stockUpdate, positionAt + 1))
        }
    }

    @Test fun `each of the bar's sizes goes through the runtime right after Telegram sets it`() {
        for (build in Fixtures.declaredBuilds().filterNot(::isPlus)) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val compact = context.resolveCompactBar(context.resolveMainTabs())
            assertNull("$name: ${compact.missing}", compact.missing)
            val outline = context.resolveBarOutline(context.resolveMainTabs())
            assertNull("$name: ${outline.missing}", outline.missing)
            assertEquals("$name: padding, corner and height as the main screen builds, then the width as the bar measures",
                listOf(BAR_PADDING, BAR_CORNER, BAR_HEIGHT, BAR_MIN_WIDTH), compact.sizes.map { it.hook })
            assertEquals(name, listOf("createView", "createView", "createView", "onMeasure"), compact.sizes.map { it.method.name })
            val before = compact.sizes.map { it.method }.distinct().associateWith { ImmutableMethod.of(it).controlBody() }
            assertEquals("$name: Telegram's own 12 dp, 28 dp, 72 dp and 320 dp", listOf(STOCK_PADDING, STOCK_CORNER, STOCK_HEIGHT, STOCK_MIN_WIDTH),
                compact.sizes.map { (before.getValue(it.method)[it.at - 1] as NarrowLiteralInstruction).narrowLiteral })
            for (size in compact.sizes) {
                val stock = before.getValue(size.method)
                assertEquals("$name ${size.hook}", listOf(size.register), stock[size.at - 1].namedRegisters())
                // The next thing to name the register is the call Telegram hands the size to.
                val read = (size.at until stock.size).first { size.register in stock[it].namedRegisters() }
                assertEquals("$name ${size.hook}", Opcode.INVOKE_STATIC, stock[read].opcode)
            }
            assertEquals(name, compactWarnings(build), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })

            for ((method, stock) in before) {
                val what = "$name ${method.name}"
                val own = compact.sizes.filter { it.method === method }.sortedBy { it.at }
                // The bar's colors are registered in the same build, one instruction ahead of stock[glassAt].
                val glassAt = if (method.name == outline.build!!.name && method.definingClass == outline.build.definingClass) outline.at else Int.MAX_VALUE
                val glass = if (glassAt == Int.MAX_VALUE) 0 else 1
                val after = method.controlBody()
                assertEquals("$what: two instructions a size", stock.size + 2 * own.size + glass, after.size)
                val flow = ControlFlow.of(method)
                own.forEachIndexed { earlier, size ->
                    val hook = size.at + 2 * earlier + if (size.at > glassAt) 1 else 0
                    assertEquals(what, listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT), listOf(after[hook].opcode, after[hook + 1].opcode))
                    assertEquals(what, size.hook, after[hook].controlRef())
                    assertEquals(what, listOf(size.register), after[hook].namedRegisters())
                    assertEquals(what, listOf(size.register), after[hook + 1].namedRegisters())
                    // Only Telegram's constant leads into the hook.
                    assertEquals(what, listOf(hook - 1), after.indices.filter { hook in flow.normal[it] || hook in flow.exceptional[it] })
                }
                assertStock(what, stock, after) { i -> i + 2 * own.count { it.at <= i } + if (i >= glassAt) 1 else 0 }
            }
            for (flag in listOf("hideContactsTab", "compactTabBar", "hideNewMessage", "barOutline")) {
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
                assertEquals("$name: $flag", 1L, (status.first() as WideLiteralInstruction).wideLiteral)
            }
        }
    }

    @Test fun `the bar glass's colors are registered as the main screen makes them, and their outline answers ask the runtime`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val plan = context.resolveMainTabs()
            val outline = context.resolveBarOutline(plan)
            assertNull("$name: ${outline.missing}", outline.missing)
            val compactInBuild = context.resolveCompactBar(plan).let { bar ->
                if (bar.missing == null) bar.sizes.count { it.method.name == outline.build!!.name } else 0
            }
            val stock = ImmutableMethod.of(outline.build!!).controlBody()
            // One static call makes the colors, and the next instruction hands them to the call that makes the glass.
            assertEquals(name, listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT), listOf(stock[outline.at - 2].opcode, stock[outline.at - 1].opcode))
            assertEquals(name, outline.factory, stock[outline.at - 2].controlRef())
            val colors = stock[outline.at - 1].namedRegisters().single()
            assertTrue(name, colors in stock[outline.at].namedRegisters())
            assertEquals(name, outline.factory.substringAfterLast(')'), stock[outline.at - 2].call()!!.returnType.toString())
            // Both answers are Telegram's zero, a color and a width.
            assertEquals(name, listOf("I", "F"), listOf(outline.color!!.returnType, outline.width!!.returnType))
            for (answer in listOf(outline.color, outline.width)) {
                assertEquals(name, listOf(Opcode.CONST_4, Opcode.RETURN), answer.controlBody().map { it.opcode })
                assertEquals(name, outline.factory.substringAfterLast(')'), answer.definingClass)
            }
            assertEquals(name, compactWarnings(build), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })

            val after = outline.build.controlBody()
            assertEquals("$name: one instruction besides the compact bar's and the tab's hide", stock.size + 1 + 2 * compactInBuild + plan.setAgain.size, after.size)
            val hook = after.indices.single { after[it].controlRef() == BAR_GLASS }
            assertEquals(name, Opcode.INVOKE_STATIC_RANGE, after[hook].opcode)
            assertEquals(name, listOf(colors), after[hook].namedRegisters())
            assertEquals(name, outline.factory, after[hook - 2].controlRef())
            assertEquals(name, listOf(Opcode.MOVE_RESULT_OBJECT), listOf(after[hook - 1].opcode))
            assertEquals(name, listOf(colors), after[hook - 1].namedRegisters())
            for ((answer, runtime) in listOf(outline.color to BAR_OUTLINE_COLOR, outline.width to BAR_OUTLINE_WIDTH)) {
                // 13.4 puts the zero in this's own register, so the answer comes back one register wider.
                val stockRegisters = answer.implementation!!.registerCount
                val installed = installed(context, answer)
                assertEquals(name, stockRegisters + 1, installed.implementation!!.registerCount)
                val zero = answer.controlBody()[0].namedRegisters().single()
                val body = installed.controlBody()
                assertEquals(name, listOf(Opcode.MOVE_OBJECT, Opcode.CONST_4, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.RETURN), body.map { it.opcode })
                // p0, the colors themselves, arrives in the added register and is copied where Telegram's code had it.
                assertEquals(name, listOf(stockRegisters - 1, stockRegisters), body[0].namedRegisters())
                assertEquals(name, runtime, body[2].controlRef())
                // Then p0 and Telegram's own answer go to the runtime.
                assertEquals(name, listOf(stockRegisters, zero), body[2].namedRegisters())
                assertEquals(name, listOf(listOf(zero), listOf(zero)), listOf(body[3].namedRegisters(), body[4].namedRegisters()))
            }
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "barOutline" }.controlBody()
            assertEquals("$name: barOutline", 1L, (status.first() as WideLiteralInstruction).wideLiteral)
        }
    }

    @Test fun `the colors' subclasses hand their own outline answers to the runtime at every return`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val colorsType = PatchContexts.of(ExtensionDex.classes() + hosts(build)).let { it.resolveBarOutline(it.resolveMainTabs()) }.color!!.definingClass
            val subclasses = subclassesOf(build, colorsType)
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build) + subclasses)
            val outline = context.resolveBarOutline(context.resolveMainTabs())
            assertNull("$name: ${outline.missing}", outline.missing)
            // From the stock classes: each instance method with no parameters that answers the same question.
            val stock = subclasses.flatMap { cls ->
                cls.methods.filter { m ->
                    m.parameterTypes.isEmpty() && m.implementation != null && !AccessFlags.STATIC.isSet(m.accessFlags) &&
                        !AccessFlags.PRIVATE.isSet(m.accessFlags) &&
                        (m.name == outline.color!!.name && m.returnType == "I" || m.name == outline.width!!.name && m.returnType == "F")
                }
            }.associateBy { "${it.definingClass}->${it.name}()${it.returnType}" }
            assertTrue("$name: a subclass of the bar's colors answers the outline itself", stock.isNotEmpty())
            assertEquals(name, stock.keys.sorted(), outline.overrides.map { (m, _) -> "${m.definingClass}->${m.name}()${m.returnType}" }.sorted())
            assertEquals(name, compactWarnings(build), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })

            for ((answer, runtime) in outline.overrides) {
                val what = "$name: ${answer.definingClass}->${answer.name}"
                assertEquals(what, if (answer.returnType == "I") BAR_OUTLINE_COLOR else BAR_OUTLINE_WIDTH, runtime)
                val before = stock.getValue("${answer.definingClass}->${answer.name}()${answer.returnType}")
                // One register wider: p0 arrives in the added one, which Telegram's code never names.
                val self = before.implementation!!.registerCount
                val beforeBody = before.controlBody()
                val returns = beforeBody.indices.filter { beforeBody[it].opcode == Opcode.RETURN }
                assertTrue(what, returns.isNotEmpty())
                val installed = installed(context, answer)
                assertEquals(what, self + 1, installed.implementation!!.registerCount)
                val after = installed.controlBody()
                assertEquals("$what: this copied first, then two instructions before each return", beforeBody.size + 1 + 2 * returns.size, after.size)
                assertEquals(what, Opcode.MOVE_OBJECT, after[0].opcode)
                assertEquals(what, listOf(self - 1, self), after[0].namedRegisters())
                assertTrue("$what: Telegram's code never names the added register", beforeBody.none { self in it.namedRegisters() })
                val moved = { i: Int -> i + 1 + 2 * returns.count { it <= i } }
                assertStock(what, beforeBody, after, moved = moved)
                for (r in returns) {
                    val value = beforeBody[r].namedRegisters().single()
                    val at = moved(r)
                    assertEquals(what, listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT), listOf(after[at - 2].opcode, after[at - 1].opcode))
                    assertEquals(what, runtime, after[at - 2].controlRef())
                    assertEquals(what, listOf(self, value), after[at - 2].namedRegisters())
                    assertEquals(what, listOf(value), after[at - 1].namedRegisters())
                }
            }
        }
    }

    @Test fun `colors that already draw an outline leave the outline switch out and the others in`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val outline = context.resolveBarOutline(context.resolveMainTabs())
            assertNull("$name: ${outline.missing}", outline.missing)
            outline.color!!.replaceInstruction(0, "const/4 v0, 0x1")
            assertEquals(name, compactWarnings(build) + listOf("Hide Contacts tab: the bar's colors no longer leave the outline color at zero. " +
                "The patch goes on without the bar outline."), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })
            assertTrue("$name: the colors aren't registered", outline.build!!.controlBody().none { it.controlRef() == BAR_GLASS })
            assertEquals("$name: the width keeps Telegram's zero", 2, outline.width!!.controlBody().size)
            assertEquals("$name: the color keeps its own answer", 2, outline.color.controlBody().size)
            for ((flag, value) in listOf("hideContactsTab" to 1L, "compactTabBar" to compactStatus(build), "sideMenu" to 1L, "hideNewMessage" to 1L, "barOutline" to 0L)) {
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
                assertEquals("$name: $flag", value, (status.first() as WideLiteralInstruction).wideLiteral)
            }
        }
    }

    @Test fun `a changed bar leaves the compact switch out and the Contacts tab switch in`() {
        val cases = listOf<Triple<String, String, (BytecodePatchContext, CompactBar) -> Unit>>(
            Triple("padding", "the bar's padding is no longer Telegram's own size") { _, bar ->
                bar.sizes[0].let { it.method.replaceInstruction(it.at - 1, "const/high16 v${it.register}, 0x41800000") }
            },
            Triple("padding read twice", "the bar's padding is read by something else too") { _, bar ->
                bar.sizes[0].let { it.method.addInstruction(it.at, "invoke-static {v${it.register}}, Ljava/lang/Float;->isNaN(F)Z") }
            },
            Triple("corner", "the bar's corner is no longer Telegram's own size") { _, bar ->
                bar.sizes[1].let { it.method.replaceInstruction(it.at - 1, "const/high16 v${it.register}, 0x41a00000") }
            },
            Triple("inset", "the bar's background no longer starts 7.67 dp inside the bar") { _, bar ->
                val build = bar.sizes[0].method
                val body = build.controlBody()
                val inset = body.indices.single { body[it].opcode == Opcode.CONST && (body[it] as NarrowLiteralInstruction).narrowLiteral == 0x40f54fdf }
                build.replaceInstruction(inset, "const v${body[inset].namedRegisters()[0]}, 0x41000000")
            },
            Triple("gravity", "the bar no longer sits at the bottom in the middle") { _, bar ->
                bar.sizes[2].let {
                    val gravity = it.method.controlBody()[it.at]
                    assertEquals(0x51, (gravity as NarrowLiteralInstruction).narrowLiteral)
                    it.method.replaceInstruction(it.at, "const/16 v${gravity.namedRegisters()[0]}, 0x50")
                }
            },
            Triple("height", "the bar's height is no longer Telegram's own size") { _, bar ->
                bar.sizes[2].let { it.method.replaceInstruction(it.at - 1, "const/16 v${it.register}, 0x40") }
            },
            Triple("width", "the bar's tab width is no longer Telegram's own size") { _, bar ->
                bar.sizes[3].let { it.method.replaceInstruction(it.at - 1, "const/high16 v${it.register}, 0x43800000") }
            },
            Triple("tab height", "the bar no longer fits its tabs inside its padding") { _, bar ->
                val measure = bar.sizes[3].method
                val bottom = measure.controlBody().indexOfFirst { it.call()?.origName == "getPaddingBottom" }
                val self = measure.controlBody()[bottom].namedRegisters().single()
                measure.replaceInstruction(bottom, "invoke-virtual {v$self}, Landroid/view/View;->getPaddingRight()I")
            },
        )
        for (build in Fixtures.declaredBuilds().filterNot(::isPlus)) {
            val hosts = hosts(build)
            for ((name, reason, change) in cases) {
                val what = "${build.name}: $name"
                val context = PatchContexts.of(ExtensionDex.classes() + hosts)
                val plan = context.resolveMainTabs()
                val found = context.resolveCompactBar(plan)
                assertNull("$what: ${found.missing}", found.missing)
                change(context, found)
                val sized = found.sizes.map { it.method }.distinct()
                val before = sized.map { method -> method.controlBody().map(::operands) }
                val shown = plan.shown.controlBody().size
                assertEquals(what, listOf("Hide Contacts tab: $reason. The patch goes on without the compact bar."),
                    PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })
                // The outline still registers the bar's colors in the main screen's build, its one instruction there.
                assertEquals("$what: the bar's sizes stay Telegram's", before,
                    sized.map { method -> method.controlBody().filterNot { it.controlRef() == BAR_GLASS }.map(::operands) })
                assertEquals("$what: the Contacts tab is still hidden each time the bar is set", shown + 1, plan.shown.controlBody().size)
                for ((flag, value) in listOf("hideContactsTab" to 1L, "compactTabBar" to 0L, "sideMenu" to 1L, "hideNewMessage" to 1L, "barOutline" to 1L)) {
                    val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
                    assertEquals("$what: $flag", value, (status.first() as WideLiteralInstruction).wideLiteral)
                }
            }
        }
    }

    @Test fun `a swipe back from the first page reaches the side menu, and Back asks it first`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val plan = context.resolveMainTabs()
            val side = context.resolveSideMenu(plan)
            assertNull("$name: ${side.missing}", side.missing)
            val start = side.start!!
            val back = side.back!!
            assertEquals("$name: the swipe starts in the pager's base class", plan.swipeStart.substringBefore("->"), start.definingClass)
            assertEquals(name, "onBackPressed", back.name)
            val oldStart = ImmutableMethod.of(start)
            val oldBack = ImmutableMethod.of(back)
            val startBefore = oldStart.controlBody()
            val backBefore = oldBack.controlBody()
            assertEquals(name, compactWarnings(build), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })

            // The swipe start: the pager, the event and the way, before anything else. The Contacts
            // page's three come after the page the swipe turns to is kept.
            val startAfter = start.controlBody()
            assertEquals(name, startBefore.size + 4, startAfter.size)
            assertEquals(Opcode.INVOKE_STATIC, startAfter[0].opcode)
            assertEquals(SWIPE_STARTS, startAfter[0].controlRef())
            val self = oldStart.localRegisterCount()
            assertEquals("$name: this, the event and the way", listOf(self, self + 1, self + 2), startAfter[0].namedRegisters())
            assertEquals(name, SWIPE_TARGET, startAfter[plan.next.at + 2].controlRef())
            assertStock("$name swipe start", startBefore, startAfter) { if (it <= plan.next.at) it + 1 else it + 4 }

            // Back: the menu's answer first, Telegram's "handled" when it took Back, Telegram's own answer otherwise.
            val backAfter = back.controlBody()
            assertEquals(name, backBefore.size + 5, backAfter.size)
            assertEquals(name, listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_4, Opcode.RETURN),
                backAfter.take(5).map { it.opcode })
            val screen = oldBack.localRegisterCount()
            assertEquals(MENU_BACK, backAfter[0].controlRef())
            assertEquals("$name: the screen and whether Back happened", listOf(screen, screen + 1), backAfter[0].namedRegisters())
            for (at in 1..4) assertEquals("$name back $at", listOf(side.borrowed), backAfter[at].namedRegisters())
            assertTrue("$name: a local", side.borrowed < screen)
            assertEquals("$name: false goes on to Telegram's Back", 5, backAfter.branchTarget(2) { throw AssertionError(it) })
            assertEquals(name, 0, (backAfter[3] as NarrowLiteralInstruction).narrowLiteral)
            assertStock("$name back", backBefore, backAfter) { it + 5 }

            // The stubs reach the pager's screen, its backward question, the page turn, the switcher and Telegram's words.
            val runtime = context.tgMutableClassDefBy(SIDE_MENU).methods
            fun stub(method: String) = runtime.single { it.origName == method }.controlBody()
            val pagerType = plan.pager.substringAfter(":")
            val screenStub = stub("screen")
            assertEquals(listOf(pagerType, plan.screen), screenStub.filter { it.opcode == Opcode.INSTANCE_OF }.map { it.controlRef() })
            assertEquals(listOf(side.screenField), screenStub.filter { it.opcode == Opcode.IGET_OBJECT }.map { it.controlRef() })
            assertEquals("$name: the same field the swipe questions' stub reads", plan.pagerScreen, side.screenField)
            assertEquals(listOf(side.backward), stub("mayOpen").filter { it.opcode == Opcode.INVOKE_VIRTUAL }.map { it.controlRef() })
            assertEquals(plan.gates.single { !it.forward }.method.name, side.backward.substringAfter("->").substringBefore("("))
            assertEquals(listOf(plan.slide, plan.mark), stub("turnTo").filter { it.opcode == Opcode.INVOKE_VIRTUAL }.map { it.controlRef() })
            assertEquals(listOf(side.accounts), stub("accounts").filter { it.opcode == Opcode.INVOKE_VIRTUAL }.map { it.controlRef() })
            assertEquals("$name: Telegram's word for each row, in order", LABELS.map { "Lorg/telegram/messenger/R\$string;->$it:I" },
                // A build that inlines its string ids loads each one as a number instead.
                stub("labels").filter { it.opcode == Opcode.SGET || it.opcode == Opcode.CONST }.mapNotNull { it.controlRef() })
            assertEquals(side.currentAccount, stub("selfId").first { it.opcode == Opcode.INVOKE_VIRTUAL }.controlRef())
            assertEquals(Opcode.RETURN_WIDE, stub("selfId").last().opcode)
            assertTrue(name, stub("selfName").any { it.controlRef()?.startsWith("Lorg/telegram/messenger/UserObject;->getUserName(") == true })

            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "sideMenu" }.controlBody()
            assertEquals(1L, (status.first() as WideLiteralInstruction).wideLiteral)
        }
    }

    @Test fun `a build without what the side menu needs keeps the other two switches`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build, leaveOut = setOf(LAUNCHER)))
            val plan = context.resolveMainTabs()
            val start = context.tgMutableClassDefBy(plan.swipeStart.substringBefore("->")).methods
                .single { "${it.definingClass}->${it.name}(${it.parameterTypes.joinToString("")})${it.returnType}" == plan.swipeStart }
            val before = start.controlBody().map(::operands)
            assertEquals(name, compactWarnings(build) + listOf("Hide Contacts tab: Telegram's main activity is gone. The patch goes on without the side menu."),
                PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })
            // Only the Contacts page's hook goes into the swipe start, right after the page it turns to is kept.
            val after = start.controlBody()
            val kept = plan.next.at + 1
            assertEquals("$name: the swipe start up to the kept page", before.take(kept), after.take(kept).map(::operands))
            assertEquals(name, SWIPE_TARGET, after[kept].controlRef())
            assertEquals("$name: and on from there", before.drop(kept), after.drop(kept + 3).map(::operands))
            for ((flag, value) in listOf("hideContactsTab" to 1L, "compactTabBar" to compactStatus(build), "sideMenu" to 0L, "hideNewMessage" to 1L)) {
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
                assertEquals("$name: $flag", value, (status.first() as WideLiteralInstruction).wideLiteral)
            }
        }
    }

    @Test fun `compose and Done roles scope the native animation visibility guard to the right button`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val found = context.resolveNewMessageButton()
            assertNull("$name: ${found.missing}", found.missing)
            val method = found.method!!
            val stock = ImmutableMethod.of(method).controlBody()
            val animation = found.animation!!
            val animationStock = ImmutableMethod.of(animation).controlBody()
            val buttonClass = context.tgMutableClassDefBy(animation.definingClass)
            val neighboringMethods = buttonClass.methods.filter { it != animation }.associateWith { it.controlBody().map(::operands) }
            assertEquals("$name: the compose icon", COMPOSE_ICON, stock[found.at].controlRef())
            assertEquals("$name: the picture is set on the button right after", listOf(found.register),
                stock[found.at + 1].namedRegisters().take(1))
            // The Done branch clears the registration if Telegram ever reuses a compose instance.
            assertTrue("$name: the check mark branch comes first", stock.take(found.at).any { it.controlRef()?.endsWith("->floating_check:I") == true })
            assertEquals(name, compactWarnings(build), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })

            val after = method.controlBody()
            val hook = found.at + 1
            assertEquals("$name: two role hooks", stock.count { it.opcode != Opcode.NOP } + 2, after.count { it.opcode != Opcode.NOP })
            assertEquals(name, Opcode.INVOKE_STATIC_RANGE, after[hook].opcode)
            assertEquals(name, NEW_MESSAGE_BUTTON, after[hook].controlRef())
            assertEquals("$name: the icon load follows the hook", COMPOSE_ICON, after[hook + 1].controlRef())
            assertEquals("$name: Done clears the compose role", NEW_MESSAGE_DONE, after[found.doneAt].controlRef())
            assertEquals("$name: Done keeps its icon", DONE_ICON, after[found.doneAt + 1].controlRef())
            // The way into the pencil's branch now lands on the hook, and nothing else leads into it.
            val flow = ControlFlow.of(method)
            val into = after.indices.filter { hook in flow.normal[it] || hook in flow.exceptional[it] }
            assertEquals("$name: one way in", 1, into.size)
            assertTrue("$name: a branch, not the check mark's return", after[into.single()].opcode != Opcode.RETURN_VOID)
            assertStock(name, stock, after) { it + (if (it >= found.doneAt) 1 else 0) + (if (it >= found.at) 1 else 0) }
            val animated = animation.controlBody()
            assertEquals("$name: the animator keeps all instructions", animationStock.size, animated.size)
            assertEquals(name, Opcode.INVOKE_STATIC, animated[found.visibilityAt].opcode)
            assertEquals(name, NEW_MESSAGE_VISIBILITY, animated[found.visibilityAt].controlRef())
            assertEquals("$name: the same view and native visibility", animationStock[found.visibilityAt].namedRegisters(),
                animated[found.visibilityAt].namedRegisters())
            for (index in animationStock.indices.filter { it != found.visibilityAt }) {
                assertEquals("$name: animator instruction $index", operands(animationStock[index]), operands(animated[index]))
            }
            for ((other, before) in neighboringMethods) {
                assertEquals("$name: ${other.name} stays native", before, other.controlBody().map(::operands))
            }
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "hideNewMessage" }.controlBody()
            assertEquals("$name: hideNewMessage", 1L, (status.first() as WideLiteralInstruction).wideLiteral)
        }
    }

    @Test fun `a changed native visibility writer disables only new message hiding before any role hook is added`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val found = context.resolveNewMessageButton()
            assertNull("$name: ${found.missing}", found.missing)
            val animation = found.animation!!
            val registers = animation.controlBody()[found.visibilityAt].namedRegisters()
            animation.replaceInstruction(found.visibilityAt, "invoke-virtual {v${registers[0]}, v${registers[1]}}, Landroid/view/View;->setMinimumHeight(I)V")
            val role = found.method!!
            val beforeRole = role.controlBody().map(::operands)
            val beforeAnimation = animation.controlBody().map(::operands)
            assertEquals(name, compactWarnings(build) + listOf("Hide Contacts tab: the compose button no longer has one native visibility animator (0). " +
                "The patch goes on without the new message switch."), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })
            assertEquals("$name: no compose or Done hook", beforeRole, role.controlBody().map(::operands))
            assertEquals("$name: no partial animator edit", beforeAnimation, animation.controlBody().map(::operands))
            assertNewMessageUnavailable(context, build)
        }
    }

    @Test fun `a changed Done role disables new message hiding rather than hiding selection controls`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val found = context.resolveNewMessageButton()
            assertNull("$name: ${found.missing}", found.missing)
            val method = found.method!!
            val iconRegister = method.controlBody()[found.doneAt].namedRegisters().first()
            method.replaceInstruction(found.doneAt, "const/4 v$iconRegister, 0x0")
            val before = method.controlBody().map(::operands)
            assertEquals(name, compactWarnings(build) + listOf("Hide Contacts tab: the chat list no longer sets one Done button role. " +
                "The patch goes on without the new message switch."), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })
            assertEquals("$name: no partial role edit", before, method.controlBody().map(::operands))
            assertNewMessageUnavailable(context, build)
        }
    }

    private fun assertNewMessageUnavailable(context: BytecodePatchContext, build: File) {
        val name = build.name
        for ((flag, value) in listOf("hideContactsTab" to 1L, "compactTabBar" to compactStatus(build), "sideMenu" to 1L, "hideNewMessage" to 0L)) {
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
            assertEquals("$name: $flag", value, (status.first() as WideLiteralInstruction).wideLiteral)
        }
    }

    @Test fun `a chat list whose button changed leaves the new message switch out and keeps the others`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val found = context.resolveNewMessageButton()
            assertNull("$name: ${found.missing}", found.missing)
            val method = found.method!!
            val view = found.register
            method.replaceInstruction(found.at + 1, "invoke-virtual {v$view}, Landroid/view/View;->getVisibility()I")
            val before = method.controlBody().map(::operands)
            assertEquals(name, compactWarnings(build) + listOf("Hide Contacts tab: the new message button's picture is no longer set right after the icon loads. " +
                "The patch goes on without the new message switch."), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })
            assertEquals("$name: the chat list stays Telegram's", before, method.controlBody().map(::operands))
            for ((flag, value) in listOf("hideContactsTab" to 1L, "compactTabBar" to compactStatus(build), "sideMenu" to 1L, "hideNewMessage" to 0L)) {
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
                assertEquals("$name: $flag", value, (status.first() as WideLiteralInstruction).wideLiteral)
            }
        }
    }

    @Test fun `the Downloads button's one animated visibility call asks the runtime for its factor first`() {
        val redrawn = mutableListOf<String>()
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val found = context.resolveDownloadsButton()
            assertNull("$name: ${found.missing}", found.missing)
            assertNull("$name: ${found.redrawMissing}", found.redrawMissing)
            val method = found.method!!
            val shown = context.resolveDownloadsShown(found)
            assertNull("$name: ${shown.missing}", shown.missing)
            val stock = ImmutableMethod.of(method).controlBody()
            val label = context.tgMutableClassDefBy(method.definingClass).methods.single { m ->
                m.controlBody().any { it.controlRef() == DOWNLOADS_TABS }
            }
            val labelStock = label.controlBody().map(::operands)
            // Telegram reads the button off the chat list and hands it, with the factor, to the animator.
            val read = stock[found.at - 1]
            assertEquals(name, Opcode.IGET_OBJECT, read.opcode)
            assertEquals("$name: the chat list's own button", method.localRegisterCount(), read.namedRegisters()[1])
            assertEquals("$name: the button and its factor", listOf(read.namedRegisters()[0], found.factor), stock[found.at].namedRegisters())
            assertEquals(name, listOf("Landroid/view/View;", "F"), stock[found.at].call()!!.parameterTypes.map { it.toString() })
            assertEquals(name, compactWarnings(build), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })

            // Always show's flag hook sits higher up the same method, so the rest moves down by its two.
            val self = method.localRegisterCount()
            val drawn = found.at - 1 + 2
            val after = method.controlBody()
            assertEquals("$name: three calls, two answers and a second read of the button", stock.count { it.opcode != Opcode.NOP } + 6,
                after.count { it.opcode != Opcode.NOP })
            // 13.4 reads the button over the chat list's own register, so first the button is read into a spare
            // register and goes to the runtime with the chat list, so the settings closing can have it draw again.
            assertEquals("$name: Telegram's read takes the chat list's register", self, read.namedRegisters()[0])
            assertEquals(name, Opcode.IGET_OBJECT, after[drawn].opcode)
            assertEquals(name, read.controlRef(), after[drawn].controlRef())
            val spare = after[drawn].namedRegisters()[0]
            assertEquals("$name: off this", self, after[drawn].namedRegisters()[1])
            assertTrue("$name: a spare local, not the factor", spare < self && spare != found.factor)
            assertTrue("$name: nothing from Telegram's read on names the spare register", stock.drop(found.at - 1).none { spare in it.namedRegisters() })
            assertEquals(name, Opcode.INVOKE_STATIC, after[drawn + 1].opcode)
            assertEquals(name, DOWNLOADS_DRAWN, after[drawn + 1].controlRef())
            assertEquals("$name: this and the button", listOf(self, spare), after[drawn + 1].namedRegisters())
            // Then Telegram's own read, and the factor's answer right before the call.
            val at = found.at + 4
            assertEquals(name, Opcode.INVOKE_STATIC_RANGE, after[at].opcode)
            assertEquals(name, DOWNLOADS_BUTTON, after[at].controlRef())
            assertEquals(name, listOf(found.factor), after[at].namedRegisters())
            assertEquals(name, Opcode.MOVE_RESULT, after[at + 1].opcode)
            assertEquals(name, listOf(found.factor), after[at + 1].namedRegisters())
            assertStock(name, stock, after) { it + (if (it >= shown.wanted) 2 else 0) + (if (it >= found.at - 1) 2 else 0) + (if (it >= found.at) 2 else 0) }
            assertEquals("$name: the button's label stays Telegram's", labelStock, label.controlBody().map(::operands))
            // The runtime's stub runs the same method on the chat list it was handed.
            val stub = context.tgMutableClassDefBy(MAIN_TABS).methods.single { it.origName == "redrawDownloads" }.controlBody()
            assertEquals(name, listOf(Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID), stub.map { it.opcode })
            assertEquals("$name: the chat list", method.definingClass, (stub[0] as ReferenceInstruction).reference.toString())
            assertEquals("$name: its Downloads button method", "${method.definingClass}->${method.name}()V",
                (stub[1] as ReferenceInstruction).reference.toString())
            assertEquals(name, listOf(0), stub[1].namedRegisters())
            // Always show's second stub has Telegram's Downloads icon, a view made with the looping
            // arrow, work its progress out, and says whether the view it was handed was that icon.
            val icon = context.resolveDownloadsIcon()
            assertNull("$name: ${icon.missing}", icon.missing)
            val iconClass = context.tgMutableClassDefBy(icon.icon!!)
            assertEquals("$name: the icon is a view", "Landroid/view/View;", iconClass.superclass)
            assertTrue("$name: made with the download arrow", iconClass.methods.any { m ->
                m.name == "<init>" && m.controlBody().any { it.controlRef() == DOWNLOAD_PROGRESS }
            })
            val settle = context.tgMutableClassDefBy(MAIN_TABS).methods.single { it.origName == "settleDownloadsIcon" }.controlBody()
            assertEquals(name, listOf(Opcode.INSTANCE_OF, Opcode.IF_EQZ, Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.CONST_4, Opcode.RETURN,
                Opcode.CONST_4, Opcode.RETURN), settle.map { it.opcode })
            assertEquals("$name: only the icon", icon.icon, (settle[0] as ReferenceInstruction).reference.toString())
            assertEquals("$name: its progress method", "${icon.icon}->${icon.progress}()V", (settle[3] as ReferenceInstruction).reference.toString())
            val progress = iconClass.methods.single { it.name == icon.progress && it.parameterTypes.isEmpty() }.controlBody()
            assertTrue("$name: it turns byte counts into a fraction", progress.any { it.opcode == Opcode.LONG_TO_FLOAT })
            assertEquals("$name: and redraws", "invalidate", progress.mapNotNull { it.call() }.last().name)
            redrawn += name
            for ((flag, value) in listOf("hideContactsTab" to 1L, "hideNewMessage" to 1L, "barOutline" to 1L, "hideDownloadsButton" to 1L,
                "alwaysShowDownloadsButton" to 1L)) {
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
                assertEquals("$name: $flag", value, (status.first() as WideLiteralInstruction).wideLiteral)
            }
        }
        assertTrue("$redrawn", listOf("telegram-web-13.4.6-", "telegram-play-13.4.6-").all { build -> redrawn.any { it.startsWith(build) } })
    }

    @Test fun `a Downloads button that no longer animates leaves both Downloads switches out and the rest in`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val found = context.resolveDownloadsButton()
            assertNull("$name: ${found.missing}", found.missing)
            val method = found.method!!
            val writer = context.resolveDownloadsShown(found).writer!!
            val writerBefore = writer.controlBody().map(::operands)
            val view = method.controlBody()[found.at].namedRegisters().first()
            method.replaceInstruction(found.at, "invoke-virtual {v$view}, Landroid/view/View;->getVisibility()I")
            val before = method.controlBody().map(::operands)
            assertEquals(name, compactWarnings(build) + listOf("Hide Contacts tab: the Downloads button no longer shows through one " +
                "animated visibility call (0). The patch goes on without the Downloads switch.", "Hide Contacts tab: the Downloads " +
                "button no longer shows through one animated visibility call (0). The patch goes on without Always show Downloads button."),
                PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })
            assertEquals("$name: the chat list stays Telegram's", before, method.controlBody().map(::operands))
            assertEquals("$name: so does the flag's writer", writerBefore, writer.controlBody().map(::operands))
            assertEquals("$name: the settings closing has nothing to draw again", listOf(Opcode.RETURN_VOID),
                context.tgMutableClassDefBy(MAIN_TABS).methods.single { it.origName == "redrawDownloads" }.controlBody().map { it.opcode })
            for ((flag, value) in listOf("hideContactsTab" to 1L, "compactTabBar" to compactStatus(build), "sideMenu" to 1L,
                "hideNewMessage" to 1L, "barOutline" to 1L, "hideDownloadsButton" to 0L, "alwaysShowDownloadsButton" to 0L)) {
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
                assertEquals("$name: $flag", value, (status.first() as WideLiteralInstruction).wideLiteral)
            }
        }
    }

    @Test fun `Always show answers the chat list's Downloads flag right after its one read, and the flag's keep check too`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val found = context.resolveDownloadsButton()
            assertNull("$name: ${found.missing}", found.missing)
            val shown = context.resolveDownloadsShown(found)
            assertNull("$name: ${shown.missing}", shown.missing)
            val method = shown.method!!
            val writer = shown.writer!!
            val stockMethod = ImmutableMethod.of(method)
            val stockWriter = ImmutableMethod.of(writer)
            val stock = stockMethod.controlBody()
            val written = stockWriter.controlBody()

            // The button's method reads the chat list's own flag off this once and tests it straight away.
            val read = stock[shown.wanted - 1]
            assertEquals(name, Opcode.IGET_BOOLEAN, read.opcode)
            assertEquals("$name: the flag and this", listOf(shown.flag, method.localRegisterCount()), read.namedRegisters())
            assertEquals("$name: one flag read", 1, stock.count { it.opcode == Opcode.IGET_BOOLEAN })
            val flagField = read.controlField().toString()
            val test = stock.withIndex().first { (index, instruction) -> index >= shown.wanted && shown.flag in instruction.namedRegisters() }
            assertTrue("$name: ${test.value.opcode}", test.value.opcode == Opcode.IF_EQZ || test.value.opcode == Opcode.IF_NEZ)
            assertTrue("$name: only falling through reaches the instruction after the read", onlyFallsInto(stockMethod, shown.wanted))
            // The flag's one writer, in the chat list too, reads the button's visibility once and tests it.
            assertTrue(name, written.any { it.opcode == Opcode.IPUT_BOOLEAN && it.controlField().toString() == flagField })
            assertEquals(name, Opcode.MOVE_RESULT, written[shown.kept - 1].opcode)
            assertEquals(name, listOf(shown.visibility), written[shown.kept - 1].namedRegisters())
            assertEquals(name, "getVisibility", written[shown.kept - 2].call()!!.name)
            assertEquals("$name: the button", found.button, written[shown.kept - 3].controlField().toString())
            assertEquals("$name: off this", writer.localRegisterCount(), written[shown.kept - 3].namedRegisters()[1])
            assertTrue("$name: ${written[shown.kept].opcode}", written[shown.kept].opcode == Opcode.IF_EQZ || written[shown.kept].opcode == Opcode.IF_NEZ)
            assertEquals(name, listOf(shown.visibility), written[shown.kept].namedRegisters())
            assertTrue("$name: only falling through reaches the visibility test", onlyFallsInto(stockWriter, shown.kept))
            assertEquals(name, compactWarnings(build), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })

            val after = method.controlBody()
            assertEquals(name, Opcode.INVOKE_STATIC_RANGE, after[shown.wanted].opcode)
            assertEquals(name, DOWNLOADS_WANTED, after[shown.wanted].controlRef())
            assertEquals(name, listOf(shown.flag), after[shown.wanted].namedRegisters())
            assertEquals(name, Opcode.MOVE_RESULT, after[shown.wanted + 1].opcode)
            assertEquals(name, listOf(shown.flag), after[shown.wanted + 1].namedRegisters())
            val moved = { index: Int -> index + (if (index >= shown.wanted) 2 else 0) + (if (index >= found.at - 1) 2 else 0) + (if (index >= found.at) 2 else 0) }
            assertStock(name, stock, after, moved = moved)
            assertBranchesKept(name, stockMethod, method, moved)
            assertTrue("$name: only the read reaches the hook", onlyFallsInto(method, shown.wanted))

            val keptAfter = writer.controlBody()
            assertEquals("$name: one call and its answer", written.count { it.opcode != Opcode.NOP } + 2, keptAfter.count { it.opcode != Opcode.NOP })
            assertEquals(name, Opcode.INVOKE_STATIC_RANGE, keptAfter[shown.kept].opcode)
            assertEquals(name, DOWNLOADS_KEPT, keptAfter[shown.kept].controlRef())
            assertEquals(name, listOf(shown.visibility), keptAfter[shown.kept].namedRegisters())
            assertEquals(name, Opcode.MOVE_RESULT, keptAfter[shown.kept + 1].opcode)
            assertEquals(name, listOf(shown.visibility), keptAfter[shown.kept + 1].namedRegisters())
            val keptMoved = { index: Int -> index + if (index >= shown.kept) 2 else 0 }
            assertStock(name, written, keptAfter, moved = keptMoved)
            assertBranchesKept(name, stockWriter, writer, keptMoved)
            assertTrue("$name: only the visibility's answer reaches the hook", onlyFallsInto(writer, shown.kept))
            for ((flag, value) in listOf("hideDownloadsButton" to 1L, "alwaysShowDownloadsButton" to 1L)) {
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
                assertEquals("$name: $flag", value, (status.first() as WideLiteralInstruction).wideLiteral)
            }
        }
    }

    @Test fun `a Downloads flag with another reader leaves only Always show out`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val found = context.resolveDownloadsButton()
            val shown = context.resolveDownloadsShown(found)
            assertNull("$name: ${shown.missing}", shown.missing)
            val method = shown.method!!
            val writer = shown.writer!!
            val flagField = method.controlBody()[shown.wanted - 1].controlField().toString()
            // Something else on the chat list now reads the flag as it stands, and would think the button hidden.
            writer.addInstruction(0, "iget-boolean v0, p0, $flagField")
            val writerBefore = writer.controlBody().map(::operands)
            val stock = ImmutableMethod.of(method).controlBody()
            assertEquals(name, compactWarnings(build) + listOf("Hide Contacts tab: the chat list's Downloads flag has other readers now (2). " +
                "The patch goes on without Always show Downloads button."), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })
            assertEquals("$name: the flag's writer stays as it was", writerBefore, writer.controlBody().map(::operands))
            val after = method.controlBody()
            assertEquals("$name: only the Downloads switch's calls", stock.count { it.opcode != Opcode.NOP } + 4, after.count { it.opcode != Opcode.NOP })
            assertEquals(name, DOWNLOADS_DRAWN, after[found.at].controlRef())
            assertEquals(name, DOWNLOADS_BUTTON, after[found.at + 2].controlRef())
            for ((flag, value) in listOf("hideContactsTab" to 1L, "hideDownloadsButton" to 1L, "alwaysShowDownloadsButton" to 0L)) {
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
                assertEquals("$name: $flag", value, (status.first() as WideLiteralInstruction).wideLiteral)
            }
        }
    }

    @Test fun `a jump past the Downloads flag's read leaves only Always show out`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val found = context.resolveDownloadsButton()
            val shown = context.resolveDownloadsShown(found)
            assertNull("$name: ${shown.missing}", shown.missing)
            val method = shown.method!!
            val free = (0 until method.localRegisterCount()).first { it != shown.flag }
            // A way into the method's flag test that skips the read: a hook there would run on it too.
            method.addInstructionsWithLabels(0, """
                const/4 v$free, 0x0
                if-eqz v$free, :past
            """, ExternalLabel("past", method.getInstruction(shown.wanted)))
            assertTrue(name, !onlyFallsInto(method, shown.wanted + 2))
            val before = method.controlBody().map(::operands)
            assertEquals(name, compactWarnings(build) + listOf("Hide Contacts tab: the chat list's code jumps past its read of the Downloads flag. " +
                "The patch goes on without Always show Downloads button."), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })
            val after = method.controlBody()
            assertEquals("$name: only the Downloads switch's calls", before.size + 4, after.size)
            assertEquals(name, before.subList(0, found.at + 1), after.subList(0, found.at + 1).map(::operands))
            assertEquals(name, DOWNLOADS_DRAWN, after[found.at + 2].controlRef())
            assertEquals(name, DOWNLOADS_BUTTON, after[found.at + 4].controlRef())
            for ((flag, value) in listOf("hideDownloadsButton" to 1L, "alwaysShowDownloadsButton" to 0L)) {
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
                assertEquals("$name: $flag", value, (status.first() as WideLiteralInstruction).wideLiteral)
            }
        }
    }

    @Test fun `Keep the search field showing asks the runtime at the top of the chat list's offset setter`() {
        val pinned = mutableListOf<String>()
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val found = context.resolveSearchFieldPin()
            assertNull("$name: ${found.missing}", found.missing)
            assertNull("$name: ${found.againMissing}", found.againMissing)
            val setter = found.setter!!
            val stockMethod = ImmutableMethod.of(setter)
            val stock = stockMethod.controlBody()
            val self = setter.localRegisterCount()
            val screen = context.tgMutableClassDefBy(setter.definingClass)
            // Telegram's setScrollY: it keeps the offset it's handed, off this, in a float field of the chat list's.
            val puts = stock.indices.filter { stock[it].opcode == Opcode.IPUT && stock[it].controlField()?.definingClass == setter.definingClass }
            assertEquals("$name: one offset kept", 1, puts.size)
            val offsetField = stock[puts.single()].controlField()!!
            assertEquals(name, "F", offsetField.type)
            assertEquals("$name: the offset and this", listOf(self + 1, self), stock[puts.single()].namedRegisters())
            assertTrue("$name: nothing jumps to the first instruction", onlyFallsInto(stockMethod, 0))
            // Then it fades the search field by the new offset (checkUi_searchFieldVisibility).
            val fades = stock.mapNotNull { it.call() }.filter { c ->
                c.definingClass == setter.definingClass && c.parameterTypes.isEmpty() && c.returnType == "V"
            }.mapNotNull { c -> screen.methods.singleOrNull { it.name == c.name && it.parameterTypes.isEmpty() && it.returnType == "V" } }
                .filter { m -> m.controlBody().any { it.controlField()?.toString() == offsetField.toString() } &&
                    m.controlBody().any { it.call()?.name == "setAlpha" } }
            assertEquals("$name: the setter fades the search field once", 1, fades.size)
            // The stories row's height: 81 dp while there are stories (getMaxScrollYOffsetWithoutSearch).
            val limit = screen.methods.single { "${it.definingClass}->${it.name}()I" == found.limit }
            assertTrue("$name: 81 dp", limit.controlBody().any { it.opcode == Opcode.CONST_HIGH16 &&
                (it as NarrowLiteralInstruction).narrowLiteral == 0x42a20000 })
            assertTrue("$name: the fade asks it", fades.single().controlBody().any { it.call()?.toString() == found.limit })
            assertEquals(name, compactWarnings(build), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })

            val after = setter.controlBody()
            assertEquals("$name: two calls and their answers", stock.count { it.opcode != Opcode.NOP } + 4, after.count { it.opcode != Opcode.NOP })
            val asked = if (found.limitCall == Opcode.INVOKE_DIRECT) Opcode.INVOKE_DIRECT_RANGE else Opcode.INVOKE_VIRTUAL_RANGE
            assertEquals(name, asked, after[0].opcode)
            assertEquals(name, found.limit, (after[0] as ReferenceInstruction).reference.toString())
            assertEquals("$name: off this", listOf(self), after[0].namedRegisters())
            assertEquals(name, Opcode.MOVE_RESULT, after[1].opcode)
            assertEquals("$name: into the last local", listOf(self - 1), after[1].namedRegisters())
            assertEquals(name, Opcode.INVOKE_STATIC_RANGE, after[2].opcode)
            assertEquals(name, PINNED_OFFSET, after[2].controlRef())
            assertEquals("$name: the height, the chat list and the offset", listOf(self - 1, self, self + 1), after[2].namedRegisters())
            assertEquals(name, Opcode.MOVE_RESULT, after[3].opcode)
            assertEquals("$name: the answer takes the offset's place", listOf(self + 1), after[3].namedRegisters())
            val moved = { index: Int -> index + 4 }
            assertStock(name, stock, after, moved = moved)
            assertBranchesKept(name, stockMethod, setter, moved)
            // The runtime's stub runs the same setter on the chat list it was handed.
            val stub = context.tgMutableClassDefBy(PINNED_SEARCH).methods.single { it.origName == "scrollAgain" }.controlBody()
            assertEquals(name, listOf(Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID), stub.map { it.opcode })
            assertEquals("$name: the chat list", setter.definingClass, (stub[0] as ReferenceInstruction).reference.toString())
            assertEquals("$name: its offset setter", "${setter.definingClass}->${setter.name}(F)V", (stub[1] as ReferenceInstruction).reference.toString())
            assertEquals(name, listOf(0, 1), stub[1].namedRegisters())
            for ((flag, value) in listOf("hideContactsTab" to 1L, "hideDownloadsButton" to 1L, "alwaysShowDownloadsButton" to 1L, "keepSearchField" to 1L)) {
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
                assertEquals("$name: $flag", value, (status.first() as WideLiteralInstruction).wideLiteral)
            }
            pinned += name
        }
        assertTrue("$pinned", listOf("telegram-web-13.4.6-", "telegram-play-13.4.6-", "plus-").all { build -> pinned.any { it.startsWith(build) } })
    }

    @Test fun `an offset setter something jumps back into leaves only Keep the search field showing out`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val found = context.resolveSearchFieldPin()
            assertNull("$name: ${found.missing}", found.missing)
            val setter = found.setter!!
            // A way back to the top: the hook there would run again on whatever the registers hold.
            setter.addInstructionsWithLabels(setter.controlBody().lastIndex, """
                const/4 v0, 0x0
                if-eqz v0, :top
            """, ExternalLabel("top", setter.getInstruction(0)))
            assertTrue(name, !onlyFallsInto(setter, 0))
            val before = setter.controlBody().map(::operands)
            assertEquals(name, compactWarnings(build) + listOf("Hide Contacts tab: the chat list's setter jumps back to its first instruction. " +
                "The patch goes on without Keep the search field showing."), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })
            assertEquals("$name: the setter stays as it was", before, setter.controlBody().map(::operands))
            assertEquals("$name: the settings closing has nothing to move", listOf(Opcode.RETURN_VOID),
                context.tgMutableClassDefBy(PINNED_SEARCH).methods.single { it.origName == "scrollAgain" }.controlBody().map { it.opcode })
            for ((flag, value) in listOf("hideContactsTab" to 1L, "hideDownloadsButton" to 1L, "alwaysShowDownloadsButton" to 1L, "keepSearchField" to 0L)) {
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
                assertEquals("$name: $flag", value, (status.first() as WideLiteralInstruction).wideLiteral)
            }
        }
    }

    @Test fun `a second writer of the top bar's offset leaves only Keep the search field showing out`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val found = context.resolveSearchFieldPin()
            assertNull("$name: ${found.missing}", found.missing)
            val setter = found.setter!!
            val field = setter.controlBody().first { it.opcode == Opcode.IPUT && it.controlField()?.definingClass == setter.definingClass }.controlField()
            // Something else now moves the bar without asking the setter, so the hook there wouldn't see every move.
            setter.addInstruction(setter.controlBody().lastIndex, "iput p1, p0, $field")
            val before = setter.controlBody().map(::operands)
            assertEquals(name, compactWarnings(build) + listOf("Hide Contacts tab: the chat list's top bar offset is no longer written in one " +
                "place of its own (2). The patch goes on without Keep the search field showing."), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })
            assertEquals("$name: the setter stays as it was", before, setter.controlBody().map(::operands))
            for ((flag, value) in listOf("hideContactsTab" to 1L, "alwaysShowDownloadsButton" to 1L, "keepSearchField" to 0L)) {
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
                assertEquals("$name: $flag", value, (status.first() as WideLiteralInstruction).wideLiteral)
            }
        }
    }

    @Test fun `a build with no chat list keeps the other three switches`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build, withChatList = false))
            assertEquals(name, compactWarnings(build) + listOf("Hide Contacts tab: the chat list no longer sets its new message button in one place (0). " +
                "The patch goes on without the new message switch.", "Hide Contacts tab: the chat list no longer labels one Downloads button (0). " +
                "The patch goes on without the Downloads switch.", "Hide Contacts tab: the chat list no longer labels one Downloads button (0). " +
                "The patch goes on without Always show Downloads button.", "Hide Contacts tab: the chat list no longer hints its search field " +
                "with Search Chats (0). The patch goes on without Keep the search field showing."),
                PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })
            for ((flag, value) in listOf("hideContactsTab" to 1L, "compactTabBar" to compactStatus(build), "sideMenu" to 1L, "hideNewMessage" to 0L,
                "hideDownloadsButton" to 0L, "alwaysShowDownloadsButton" to 0L, "keepSearchField" to 0L)) {
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
                assertEquals("$name: $flag", value, (status.first() as WideLiteralInstruction).wideLiteral)
            }
        }
    }

    @Test fun `Plus keeps its own bar, so the compact switch stays out there and no bar size goes through the runtime`() {
        for (build in Fixtures.declaredBuilds().filter(::isPlus)) {
            val name = build.name
            val hosts = hosts(build)
            val context = PatchContexts.of(ExtensionDex.classes() + hosts)
            assertEquals(name, PLUS_COMPACT, context.resolveCompactBar(context.resolveMainTabs()).missing)
            assertEquals(name, compactWarnings(build), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })
            val sized = hosts.flatMap { context.tgMutableClassDefBy(it.type).methods }.filter { m ->
                m.controlBody().any { it.controlRef() in listOf(BAR_PADDING, BAR_CORNER, BAR_HEIGHT, BAR_MIN_WIDTH) }
            }
            assertEquals(name, emptyList<String>(), sized.map { "${it.definingClass}->${it.name}" })
            for ((flag, value) in listOf("hideContactsTab" to 1L, "compactTabBar" to 0L, "sideMenu" to 1L, "hideNewMessage" to 1L, "barOutline" to 1L)) {
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
                assertEquals("$name: $flag", value, (status.first() as WideLiteralInstruction).wideLiteral)
            }
        }
    }

    @Test fun `Plus's own Contacts switch reads off on the main screen and hides the tab through the runtime instead`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val hosts = hosts(build)
            val context = PatchContexts.of(ExtensionDex.classes() + hosts)
            val plan = context.resolveMainTabs()
            fun answer() = context.tgMutableClassDefBy(MAIN_TABS).methods.single { it.origName == "hostHidesContacts" }.controlBody()
            if (!isPlus(build)) {
                assertNull(name, plan.hostFlag)
                assertTrue(name, plan.pins.isEmpty())
                PatchLogCapture.warnings { hideContactsTabPatch.execute(context) }
                assertEquals("$name: Telegram has no switch of its own", listOf(Opcode.CONST_4, Opcode.RETURN), answer().map { it.opcode })
                assertTrue("$name: nothing sets the Contacts tab again after the hook, so the build needs none",
                    context.tgMutableClassDefBy(plan.screen).methods.single(::isBuild).controlBody().none { it.controlRef() == TABS_SHOWN })
                continue
            }
            val flag = plan.hostFlag!!
            assertEquals(name, "Z", flag.substringAfterLast(':'))
            // Read off, the switch leaves Contacts second (News off) and Profile fourth. Read as it comes, Profile could be third too.
            val screen = context.tgMutableClassDefBy(plan.screen)
            assertEquals(name, mapOf(flag to 0), plan.folds)
            assertEquals(name, CONTACTS, pageBuilt(screen, CONTACTS_SCREEN, plan.folds + (plan.news to 0)))
            assertEquals(name, PROFILE, pageBuilt(screen, PROFILE_SCREEN, plan.folds))
            assertNull(name, pageBuilt(screen, PROFILE_SCREEN))

            fun reads() = hosts.associate { cls ->
                cls.type to context.tgMutableClassDefBy(cls.type).methods.sumOf { m ->
                    m.controlBody().count { it.opcode == Opcode.SGET_BOOLEAN && it.controlRef() == flag }
                }
            }.filterValues { it > 0 }
            val before = reads()
            val pinned = plan.pins.map { it.first.definingClass }.toSet()
            // 13.4 reads it in the main screen's own checks alone, not its pager or page adapter.
            assertEquals("$name: the main screen", setOf(screen.type), pinned)
            assertEquals("$name: every read in them", pinned.sumOf { before.getValue(it) }, plan.pins.size)
            assertTrue("$name: the switch's own class reads it too", before.keys.any { it !in pinned })
            val zeros = plan.pins.map { it.first }.distinct().associateWith { m -> m.controlBody().count(::zero) }
            assertEquals(name, compactWarnings(build), PatchLogCapture.warnings { hideContactsTabPatch.execute(context) })

            assertEquals("$name: the reads elsewhere stay", before.filterKeys { it !in pinned }, reads())
            for ((method, count) in zeros) {
                assertEquals("$name ${method.name}: a zero for each read", count + plan.pins.count { it.first === method }, method.controlBody().count(::zero))
            }
            val own = answer()
            assertEquals(name, listOf(Opcode.SGET_BOOLEAN, Opcode.RETURN), own.map { it.opcode })
            assertEquals(name, flag, own[0].controlRef())

            // Plus's build sets every tab before the tab method runs, so the hook in that method has the last word.
            assertTrue(name, plan.setAgain.isEmpty())
            assertTrue("$name: the build needs no hook of its own",
                screen.methods.single(::isBuild).controlBody().none { it.controlRef() == TABS_SHOWN })
        }
    }

    /** Every way into [index] of [method] is falling through from the instruction before it. */
    private fun onlyFallsInto(method: Method, index: Int): Boolean {
        val flow = ControlFlow.of(method)
        return flow.exceptional.none { index in it } && flow.normal.indices.all { from ->
            val fallsThrough = from == index - 1 && flow.instructions[from].opcode.canContinue()
            flow.normal[from].count { it == index } <= (if (fallsThrough) 1 else 0)
        }
    }

    /** Each of [stock]'s branches still lands on the same instruction, now at [moved] of its old index. */
    private fun assertBranchesKept(what: String, stock: Method, after: Method, moved: (Int) -> Int) {
        val before = ControlFlow.of(stock)
        val now = ControlFlow.of(after)
        for (from in before.instructions.indices) {
            if (before.instructions[from] !is OffsetInstruction) continue
            for (to in before.normal[from]) assertTrue("$what: stock $from to $to", moved(to) in now.normal[moved(from)])
        }
    }

    private fun zero(instruction: Instruction) = instruction.opcode == Opcode.CONST_16 && (instruction as NarrowLiteralInstruction).narrowLiteral == 0

    private fun isPlus(build: File) = build.name.startsWith("plus-")

    /** Plus draws its own smaller bar, so the compact switch stays out there with this warning. */
    private fun compactWarnings(build: File) =
        if (isPlus(build)) listOf("Hide Contacts tab: $PLUS_COMPACT. The patch goes on without the compact bar.") else emptyList()

    private fun compactStatus(build: File) = if (isPlus(build)) 0L else 1L

    /**
     * Plus's own Contacts switch: the class that holds it, and what the main screen's superclass
     * builds (its page adapter), where the patch reads the switch off too. Nothing for Telegram.
     */
    private fun ownSwitch(build: File, screen: ClassDef?, holder: ClassDef?): List<String> = FixtureDex.namedBy(build) {
        val methods = screen?.methods?.toList().orEmpty()
        // The page builder, and the screen's own checks it calls, where 13.4 reads the switch.
        val checked = methods.filter { m ->
            m.parameterTypes.map { it.toString() } == listOf("I") &&
                m.controlBody().any { it.opcode == Opcode.NEW_INSTANCE && it.controlRef() == CONTACTS_SCREEN }
        }.toMutableSet()
        repeat(3) {
            checked += checked.flatMap { m -> m.controlBody().mapNotNull { it.call() } }.filter { c ->
                c.definingClass == screen?.type && c.parameterTypes.isEmpty() && c.returnType in setOf("Z", "I")
            }.mapNotNull { c -> methods.singleOrNull { it.name == c.name && it.parameterTypes.isEmpty() && it.returnType == c.returnType } }
        }
        val reads = checked.flatMap { m -> m.controlBody().filter { it.opcode == Opcode.SGET_BOOLEAN } }
        if (reads.isEmpty()) return@namedBy emptyList<String>()
        val owners = reads.map { ((it as ReferenceInstruction).reference as FieldReference).definingClass }
        val built = holder?.methods?.toList().orEmpty().filter(::isBuild).flatMap { m ->
            m.controlBody().filter { it.opcode == Opcode.NEW_INSTANCE }.map { ((it as ReferenceInstruction).reference as TypeReference).type }
        }
        owners + built
    }

    private fun operands(instruction: Instruction): List<Any?> = listOf(instruction.opcode, instruction.namedRegisters(),
        instruction.controlRef(), (instruction as? NarrowLiteralInstruction)?.narrowLiteral)

    /**
     * Every stock instruction is still there, at [moved] of its old index, unchanged, but for the
     * [pinned] reads of Plus's own Contacts switch, which read a zero into the same register.
     */
    private fun assertStock(what: String, before: List<Instruction>, after: List<Instruction>, pinned: Collection<Int> = emptyList(),
        moved: (Int) -> Int) {
        for (i in before.indices) {
            val j = moved(i)
            val expected = if (i in pinned) listOf(Opcode.CONST_16, before[i].namedRegisters(), null)
                else listOf(before[i].opcode, before[i].namedRegisters(), before[i].controlRef())
            assertEquals("$what: stock $i", expected, listOf(after[j].opcode, after[j].namedRegisters(), after[j].controlRef()))
        }
    }

    /** The method the patch put in [answer]'s place, an outline answer the bar's colors class hands the runtime. */
    private fun installed(context: BytecodePatchContext, answer: Method): Method =
        context.tgMutableClassDefBy(answer.definingClass).methods.single { m ->
            m.name == answer.name && m.parameterTypes.isEmpty() && m.returnType == answer.returnType
        }.also { assertTrue("${answer.definingClass}->${answer.name}: replaced", it !== answer) }

    /**
     * The main screen, found the way the patch finds it, with the classes it names that the patch
     * reads: its superclass, the types of their fields, the tab views, and each one's superclasses.
     */
    private fun hosts(build: File, leaveOut: Set<String> = emptySet(), withChatList: Boolean = true): Collection<ClassDef> {
        val screens = FixtureDex.classesWhere(build, { true }, ::isMainBuild)
        assertEquals("${build.name}: one main screen", 1, screens.size)
        val loaded = LinkedHashMap<String, ClassDef>()
        screens.forEach { loaded[it.type] = it }
        val made = FixtureDex.namedBy(build) {
            screens.single().methods.filter(::isMainBuild).flatMap { method ->
                method.controlBody().filter { it.opcode == Opcode.INVOKE_STATIC }.mapNotNull { it.call()?.returnType }
            }.filter { it.startsWith("L") && isAppType(it) }.toSet()
        }
        loaded.putAll(FixtureDex.classes(build, made))
        if (withChatList) {
            val chatLists = FixtureDex.classesWhere(build, { true }, ::isChatListButton)
            chatLists.forEach { loaded[it.type] = it }
            val buttonTypes = FixtureDex.namedBy(build) {
                chatLists.flatMap { cls -> cls.methods.filter(::isChatListButton).map { method ->
                    val body = method.controlBody()
                    body[body.indexOfFirst { it.controlRef() == COMPOSE_ICON } + 1].call()!!.definingClass
                } }.toSet()
            }
            loaded.putAll(FixtureDex.classes(build, buttonTypes))
            // The Downloads icon the chat list's button holds, which Always show settles.
            FixtureDex.classesWhere(build, { true }, ::isDownloadsIcon).forEach { loaded[it.type] = it }
        }
        val asked = HashSet<String>(leaveOut)
        var wanted = setOfNotNull(screens.single().superclass) + (SIDE_MENU_HOSTS - leaveOut)
        // MessagesController and CallLogActivity's Calls-tab lambda for Hide News tab.
        if ("Lorg/telegram/messenger/MessagesController;" !in leaveOut) {
            wanted = wanted + "Lorg/telegram/messenger/MessagesController;"
        }
        FixtureDex.classesWhere(build, { true }) { m -> m.controlBody().any { it.controlRef() == CALLS_TAB_LABEL } }
            .forEach { loaded[it.type] = it }
        while (wanted.isNotEmpty()) {
            asked += wanted
            loaded.putAll(FixtureDex.classes(build, wanted))
            val holders = listOfNotNull(loaded[screens.single().type], loaded[screens.single().superclass])
            val named = holders.flatMap { cls -> cls.fields.map { it.type.trimStart('[') } } +
                loaded.values.mapNotNull { it.superclass } + ownSwitch(build, loaded[screens.single().type], loaded[screens.single().superclass])
            wanted = named.filter { it.startsWith("L") && isAppType(it) && it !in asked && it !in loaded }.toSet()
        }
        // The dex names a class by its short name, so what's left out goes by the source name each copy knows.
        FixtureDex.namedBy(build) { loaded.values.removeIf { it.origType in leaveOut } }
        return if (withChatList) loaded.values else FixtureDex.namedBy(build) { loaded.values.filterNot { cls -> cls.methods.any(::isChatListButton) } }
    }

    /** Every class under [type] in the build, found by the parent constructor each one calls. */
    private fun subclassesOf(build: File, type: String): List<ClassDef> = FixtureDex.namedBy(build) {
        val table = TelegramNames.forVersionCode(build.nameWithoutExtension.substringAfterLast('-'))
        val found = ArrayList<ClassDef>()
        var parents = setOf(type)
        while (parents.isNotEmpty()) {
            val names = parents + parents.map { table?.type(it) ?: it }
            val children = FixtureDex.classesWhere(build, { true }) { m ->
                m.name == "<init>" && m.controlBody().any { i ->
                    i.opcode == Opcode.INVOKE_DIRECT && i.call()?.let { it.name == "<init>" && it.definingClass in names } == true
                }
            }.filter { it.superclass in parents && found.none { seen -> seen.type == it.type } }
            found += children
            parents = children.map { it.type }.toSet()
        }
        found
    }

    /** What the side menu reads beyond the main screen: the activity its links go to, and Telegram's account, name and words. */
    private val SIDE_MENU_HOSTS = setOf(LAUNCHER, "Lorg/telegram/messenger/UserConfig;", "Lorg/telegram/messenger/UserObject;",
        "Lorg/telegram/messenger/LocaleController;", "Lorg/telegram/messenger/R\$string;")

    private fun isAppType(type: String) = !type.startsWith("Landroid") && !type.startsWith("Ljava") && !type.startsWith("Lkotlin")

    private fun isChatListButton(method: Method) = method.controlBody().let { body ->
        body.any { it.controlRef() == COMPOSE_ICON } && body.any { it.controlRef() == NEW_MESSAGE_TITLE }
    }

    private fun isDownloadsIcon(method: Method) = method.name == "<init>" && method.controlBody().any { it.controlRef() == DOWNLOAD_PROGRESS }

    private fun isMainBuild(method: Method) = method.origName == "createView" && method.controlBody().let { body ->
        listOf(CONTACTS_LABEL, CALLS_LABEL).all { ref -> body.any { it.controlRef() == ref } }
    }
}

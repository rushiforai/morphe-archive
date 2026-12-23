/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.channelbar

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.util.names.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.commerce.COMMERCE
import app.morphe.patches.telegram.misc.commerce.PROFILE_GIFTS
import app.morphe.patches.telegram.misc.commerce.hideCommercePatch
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.translate.OutsideTranslateFixtureTest
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy

/** A channel's bottom bar, the chat screen that fills it, the Recent actions log that reuses it, and the runtime. */
class HideChannelBarButtonsFixtureTest {
    @Test fun `the chat screen hands each bar button to the extension and Recent actions keeps its own Search`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val plan = context.resolveChannelBarButtons()
            // Search 0, Direct messages 2 and Info 3; Gift, 1, stays with Hide Premium, gifts and Stars.
            assertEquals("$name: side buttons", 1 or (1 shl 2) or (1 shl 3), plan.mask)
            val before = ImmutableMethod.of(plan.update).controlBody()
            val elsewhere = placeCallers(context, plan.place) - signature(plan.update)
            assertTrue("$name: Recent actions places a button of the same bar", elsewhere.isNotEmpty())
            val stockShare = ImmutableMethod.of(shareDecision(context)).controlBody()
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { hideChannelBarButtonsPatch.execute(context) })

            val afterAll = plan.update.controlBody()
            val hooks = setOf(MUTE_BEGIN, MUTE_LABELLED, MUTE_FINISH)
            val newsHooks = setOf(TREAT_AS_NOT_IN_CHAT, STILL_REQUESTING)
            // The Mute switch adds four calls and nothing else; Classic channel bar adds two two-instruction checks.
            assertEquals("$name: the Mute switch's calls", listOf(MUTE_BEGIN, MUTE_LABELLED, MUTE_LABELLED, MUTE_FINISH),
                afterAll.mapNotNull { it.controlRef() }.filter { it in hooks }.sortedBy { listOf(MUTE_BEGIN, MUTE_LABELLED, MUTE_FINISH).indexOf(it) })
            assertEquals("$name: Classic channel bar overlay hooks", listOf(TREAT_AS_NOT_IN_CHAT, STILL_REQUESTING),
                afterAll.mapNotNull { it.controlRef() }.filter { it in newsHooks })
            val skipNews = afterAll.indices.filter { afterAll[it].controlRef() in newsHooks }.flatMap { listOf(it, it + 1) }.toSet()
            val after = afterAll.indices.filter { it !in skipNews && afterAll[it].controlRef() !in hooks && afterAll[it].opcode != Opcode.NOP }.map { afterAll[it] }
            val stock = before.filter { it.opcode != Opcode.NOP }
            val calls = plan.calls.map { at -> before.take(at).count { it.opcode != Opcode.NOP } }
            assertEquals("$name: one for one", stock.size, after.size)
            assertEquals("$name: every button of the bar", barButtons(build), plan.calls.size)
            for (i in stock.indices) {
                if (i in calls) {
                    assertEquals("$name: $i", Opcode.INVOKE_STATIC, after[i].opcode)
                    assertEquals("$name: $i", SET_BUTTON, after[i].controlRef())
                    assertEquals("$name: $i keeps its operands", stock[i].namedRegisters(), after[i].namedRegisters())
                } else {
                    assertEquals("$name: stock $i", listOf(stock[i].opcode, stock[i].namedRegisters(), stock[i].controlRef()),
                        listOf(after[i].opcode, after[i].namedRegisters(), after[i].controlRef()))
                }
            }
            // Begin leads the update, the labelled call follows each Mute and Unmute text call, and the
            // bar goes to finish right after its last button.
            assertEquals("$name: begin first", MUTE_BEGIN, afterAll.first().controlRef())
            val finishAt = afterAll.indexOfFirst { it.controlRef() == MUTE_FINISH }
            assertEquals("$name: finish follows the last button", SET_BUTTON, afterAll[finishAt - 1].controlRef())
            assertEquals("$name: finish gets the bar the last button was set on", afterAll[finishAt - 1].namedRegisters().first(), afterAll[finishAt].namedRegisters().single())
            for (labelled in afterAll.indices.filter { afterAll[it].controlRef() == MUTE_LABELLED }) {
                assertTrue("$name: $labelled follows the text call", SET_TEXT.any(afterAll[labelled - 1].controlRef()!!::endsWith))
            }
            val visible = mutableListOf<Method>()
            context.classDefForEach { cls ->
                if (cls.origType.startsWith("Lapp/hushtelegram/")) return@classDefForEach
                cls.methods.filterTo(visible) { m -> m.origName == "setVisibility" && m.controlBody().firstOrNull()?.controlRef() == MUTE_VISIBILITY }
            }
            assertEquals("$name: one bar setVisibility hooked", 1, visible.size)
            val visibility = visible.single().controlBody()
            assertEquals("$name: the bar's setVisibility asks the extension first",
                listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT), visibility.take(2).map { it.opcode })
            // The bubble behind the bar asks too: its flag goes through the extension between its read and its test.
            val drawn = mutableListOf<Method>()
            context.classDefForEach { cls ->
                if (cls.origType.startsWith("Lapp/hushtelegram/")) return@classDefForEach
                cls.methods.filterTo(drawn) { m -> m.controlBody().any { it.controlRef() == MUTE_BUBBLE } }
            }
            assertEquals("$name: one bubble draw hooked", listOf("dispatchDraw"), drawn.map { it.name })
            val draw = drawn.single().controlBody()
            val self = drawn.single().implementation!!.registerCount - 2
            // 13.3.1 tests the same flag again for what it draws inside the bubble: each test asks.
            val askedAt = draw.indices.filter { draw[it].controlRef() == MUTE_BUBBLE }
            val shown = draw[askedAt.first() - 1].controlField()
            assertEquals("$name: every test of the bubble's flag asks", draw.count { it.opcode == Opcode.IGET_BOOLEAN && it.controlField() == shown },
                askedAt.size)
            for (asked in askedAt) {
                assertEquals("$name: the flag is read first", Opcode.IGET_BOOLEAN, draw[asked - 1].opcode)
                assertEquals("$name: the same flag", shown, draw[asked - 1].controlField())
                val (flag, holder) = draw[asked - 1].namedRegisters()
                assertEquals("$name: the holder and its flag", listOf(holder, flag), draw[asked].namedRegisters())
                assertTrue("$name: the holder is this or the copy of it made first", holder == self ||
                    draw.take(asked).any {
                        it.opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16) && it.namedRegisters() == listOf(holder, self)
                    })
                assertEquals("$name: the answer replaces the flag", listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ), draw.subList(asked + 1, asked + 3).map { it.opcode })
                assertEquals("$name: the guard tests the answer", listOf(flag, flag), listOf(draw[asked + 1], draw[asked + 2]).map { it.namedRegisters().single() })
            }
            val asked = askedAt.first()
            // 13.2 calls draw on the bubble field's own class rather than on Drawable.
            assertEquals("$name: the guard reads the bubble", Opcode.IGET_OBJECT, draw[asked + 3].opcode)
            assertTrue("$name: the guard keeps the bubble's draw", drawsBubble(draw[asked + 4], draw[asked + 3].controlField()!!))
            val muteStatus = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "hideChannelMute" }.controlBody()
            assertEquals("$name: the Mute capability", 1L, (muteStatus.first() as WideLiteralInstruction).wideLiteral)
            // The share button's decision asks Telegram's own answer, kept whole and private, before the switch and the extension.
            val asks = shareDecision(context).controlBody().mapNotNull { it.controlRef() }
            assertEquals("$name: the share decision's order", listOf("$SHARE_MESSAGE->$STOCK_SHARE()Z", SHARE_ON, SHARE_SHOWN),
                asks.filter { it == "$SHARE_MESSAGE->$STOCK_SHARE()Z" || it.startsWith(CHANNEL_SHARE) })
            assertEquals("$name: asked first", "$SHARE_MESSAGE->$STOCK_SHARE()Z", asks.first())
            val kept = context.tgMutableClassDefBy(SHARE_MESSAGE).methods.single { it.origName == STOCK_SHARE }
            assertTrue("$name: the copy is private", AccessFlags.PRIVATE.isSet(kept.accessFlags))
            assertEquals("$name: the copy keeps Telegram's code", shape(stockShare), shape(kept.controlBody()))
            val shareStatus = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "hideChannelShare" }.controlBody()
            assertEquals("$name: the share capability", 1L, (shareStatus.first() as WideLiteralInstruction).wideLiteral)
            assertEquals("$name: Recent actions untouched", elsewhere, placeCallers(context, plan.place) - signature(plan.update))

            val sides = stub(context, "sideButtons")
            assertEquals(plan.mask, (sides[0] as NarrowLiteralInstruction).narrowLiteral)
            val place = stub(context, "place")
            assertEquals(listOf(Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID), place.map { it.opcode })
            assertEquals(plan.bar, place[0].controlRef())
            assertEquals(plan.place, place[1].controlRef())
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "hideChannelButtons" }.controlBody()
            assertEquals(1L, (status.first() as WideLiteralInstruction).wideLiteral)
            val classicStatus = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "classicChannelBar" }.controlBody()
            assertEquals("$name: classicChannelBar", 1L, (classicStatus.first() as WideLiteralInstruction).wideLiteral)
        }
    }

    @Test fun `Classic channel bottom bar wraps isNewsChannel, preserves stock callers, hooks Join click and adds header menu`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val plan = context.resolveChannelBarButtons()
            val classic = context.resolveClassicChannelBar(plan)
            assertEquals("$name: ${classic.missing}", null, classic.missing)
            assertEquals("$name: 3 stock redirects", 3, classic.stockRedirectSites.size)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { hideChannelBarButtonsPatch.execute(context) })

            val chatClass = classic.chatClass!!
            val stockCopy = chatClass.methods.single { it.name == STOCK_IS_NEWS_CHANNEL }
            assertTrue("$name: stock copy public final", AccessFlags.PUBLIC.isSet(stockCopy.accessFlags) && AccessFlags.FINAL.isSet(stockCopy.accessFlags))
            val wrapped = chatClass.methods.single { it.name == classic.isNewsMethod!!.name && it.parameterTypes.isEmpty() && it.returnType == "Z" }
            assertTrue("$name: wrapper calls useNewsBar", wrapped.controlBody().any { it.controlRef() == USE_NEWS_BAR })
            for (site in classic.stockRedirectSites) {
                assertTrue("$name: stock redirect in ${site.method.name}",
                    site.method.controlBody().any { it.controlRef()?.endsWith("->$STOCK_IS_NEWS_CHANNEL()Z") == true })
            }
            assertTrue("$name: click hook", classic.joinClick!!.controlBody().any { it.controlRef() == CLASSIC_NEWS_CLICK })
            assertEquals("$name: header menu hook", NEWS_HEADER_MENU, classic.header!!.visibility.controlBody().first().controlRef())
            assertEquals("$name: header click hook", NEWS_HEADER_CLICK, classic.header.delegate.controlBody().first().controlRef())

            // Refusal: dropping TL_channels_editChannelNews leaves classicChannelBar off and keeps the rest.
            val brokenCtx = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val brokenPlan = brokenCtx.resolveChannelBarButtons()
            val brokenClassic = brokenCtx.resolveClassicChannelBar(brokenPlan)
            val changeMethod = brokenClassic.stockRedirectSites.first().method
            val body = changeMethod.controlBody()
            val newInst = body.indexOfFirst { it.controlRef() == "Lorg/telegram/tgnet/TLRPC\$TL_channels_editChannelNews;" }
            changeMethod.replaceInstruction(newInst, "new-instance v${body[newInst].namedRegisters().first()}, Ljava/lang/Object;")
            val warnings = PatchLogCapture.warnings { hideChannelBarButtonsPatch.execute(brokenCtx) }
            assertEquals("$name: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), warnings.single().endsWith("The patch goes on without the classic channel bottom bar."))
            val off = brokenCtx.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "classicChannelBar" }.controlBody()
            assertEquals("$name: classicChannelBar off", 0L, (off.first() as WideLiteralInstruction).wideLiteral)
            val barOn = brokenCtx.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "hideChannelButtons" }.controlBody()
            assertEquals("$name: hideChannelButtons still on", 1L, (barOn.first() as WideLiteralInstruction).wideLiteral)
        }
    }

    @Test fun `a build whose Mute sites changed keeps the side buttons and logs why`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val plan = context.resolveChannelBarButtons()
            val body = plan.update.controlBody()
            val placed = body.count { it.controlRef() == plan.place }
            // The update names a joined channel's button Unmute nowhere now.
            for (at in body.indices.filter { body[it].controlRef() == "Lorg/telegram/messenger/R\$string;->ChannelUnmuteNoCaps:I" }) {
                plan.update.replaceInstruction(at, "const/16 v${body[at].namedRegisters().first()}, 0x0")
            }
            val warnings = PatchLogCapture.warnings { hideChannelBarButtonsPatch.execute(context) }
            assertEquals("${build.name}: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), warnings.single().endsWith("The patch goes on without the Mute switch."))
            val after = plan.update.controlBody()
            assertEquals("${build.name}: every button", placed, after.count { it.controlRef() == SET_BUTTON })
            assertTrue(after.none { it.controlRef() in setOf(MUTE_BEGIN, MUTE_LABELLED, MUTE_FINISH) })
            val side = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "hideChannelButtons" }.controlBody()
            assertEquals(1L, (side.first() as WideLiteralInstruction).wideLiteral)
            val mute = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "hideChannelMute" }.controlBody()
            assertEquals(0L, (mute.first() as WideLiteralInstruction).wideLiteral)
        }
    }

    @Test fun `a build whose share decision reads differently keeps the button and logs why`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val decision = shareDecision(context)
            val body = decision.controlBody()
            // The decision no longer reads whether the message is in Saved Messages.
            for (at in body.indices.filter { body[it].controlRef() == "$SHARE_MESSAGE->isSaved:Z" }) {
                decision.replaceInstruction(at, "const/16 v${body[at].namedRegisters().first()}, 0x0")
            }
            val warnings = PatchLogCapture.warnings { hideChannelBarButtonsPatch.execute(context) }
            assertEquals("${build.name}: $warnings", 1, warnings.size)
            assertTrue(warnings.single(), warnings.single().endsWith("The patch goes on without the share button switch."))
            assertTrue(shareDecision(context).controlBody().none { it.controlRef()?.startsWith(CHANNEL_SHARE) == true })
            assertTrue(context.tgMutableClassDefBy(SHARE_MESSAGE).methods.none { it.origName == STOCK_SHARE })
            val share = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "hideChannelShare" }.controlBody()
            assertEquals(0L, (share.first() as WideLiteralInstruction).wideLiteral)
            val mute = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "hideChannelMute" }.controlBody()
            assertEquals(1L, (mute.first() as WideLiteralInstruction).wideLiteral)
        }
    }

    @Test fun `Hide Premium's Gift guard and this patch both land in either order`() {
        for (build in Fixtures.declaredBuilds()) {
            for (commerceFirst in listOf(true, false)) {
                val name = "${build.name} commerce first=$commerceFirst"
                val context = PatchContexts.of(ExtensionDex.classes() + commerceReads(build, hosts(build)))
                val plan = context.resolveChannelBarButtons()
                val placed = plan.update.controlBody().count { it.controlRef() == plan.place }
                if (commerceFirst) PatchLogCapture.warnings { hideCommercePatch.execute(context) }
                assertEquals(emptyList<String>(), PatchLogCapture.warnings { hideChannelBarButtonsPatch.execute(context) })
                if (!commerceFirst) PatchLogCapture.warnings { hideCommercePatch.execute(context) }
                val placer = context.tgMutableClassDefBy(plan.bar).methods.single { "${it.definingClass}->${it.name}(IZZ)V" == plan.place }
                assertTrue("$name: Gift guard", placer.controlBody().take(2).any { it.controlRef() == "$COMMERCE->showChannelGiftButton(IZ)Z" })
                assertEquals("$name: bar calls", placed, plan.update.controlBody().count { it.controlRef() == SET_BUTTON })
            }
        }
    }

    /** The bar's classes and every class that places one of its buttons. */
    private fun hosts(build: File): List<ClassDef> {
        val bars = FixtureDex.classesWhere(build, { true }) { m ->
            m.parameterTypes.map { it.toString() } == listOf("I", "Z", "Z") && m.controlBody().any { it.controlRef() in SIDE_LABELS }
        }
        val places = bars.flatMap { bar -> bar.methods.filter { it.parameterTypes.map { p -> p.toString() } == listOf("I", "Z", "Z") } }
            .map { "${it.definingClass}->${it.name}(IZZ)V" }.toSet()
        val users = FixtureDex.classesWhere(build, { true }) { m -> m.controlBody().any { it.controlRef() in places } }
        // The chat screen's bar is a field of one of those users, and its class has a setVisibility of its own.
        val fieldTypes = users.flatMap { it.methods }.flatMap { it.controlBody() }.mapNotNull { it.controlField()?.type }.toSet()
        val views = FixtureDex.classesWhere(build, { true }) { m -> m.origName == "setVisibility" && m.origDefiningClass in fieldTypes }
        // The view holding the bar draws the bubble behind it.
        val holder = FixtureDex.classesWhere(build, { true }) { m -> m.origName == "getInputIslandBubbleContainer" }
        // A message decides whether it gets the round share button.
        val message = FixtureDex.classesWhere(build, { true }) { m -> m.origDefiningClass == SHARE_MESSAGE && m.origName == SHARE_DECISION }
        // Chat header + News host classes for Classic channel bottom bar.
        val headerAndNews = OutsideTranslateFixtureTest().hosts(build) +
            FixtureDex.classes(build, setOf("Lorg/telegram/tgnet/TLRPC\$Chat;", "Lorg/telegram/messenger/ChatObject;")).values
        return (bars + users + views + holder + message + headerAndNews).distinctBy { it.type }
    }

    /**
     * How many buttons the chat screen places on the bar: Search, Gift, Direct messages and Info, and on
     * Plus Messenger a fifth of its own, 5, for a joined channel's linked discussion group.
     */
    private fun barButtons(build: File) = if (build.name.startsWith("plus-")) 5 else 4

    private fun shareDecision(context: BytecodePatchContext) =
        context.tgMutableClassDefBy(SHARE_MESSAGE).methods.single { it.origName == SHARE_DECISION }

    /** Each instruction's opcode, registers and reference, padding nops left out. */
    private fun shape(body: List<Instruction>) =
        body.filter { it.opcode != Opcode.NOP }.map { listOf(it.opcode, it.namedRegisters(), it.controlRef()) }

    private fun placeCallers(context: BytecodePatchContext, place: String): Set<String> {
        val found = mutableSetOf<String>()
        context.classDefForEach { cls ->
            if (cls.origType.startsWith("Lapp/hushtelegram/")) return@classDefForEach
            cls.methods.filter { m -> m.controlBody().any { it.controlRef() == place } }.forEach { found += signature(it) }
        }
        return found
    }

    private fun signature(m: Method) = "${m.definingClass}->${m.name}(${m.parameterTypes.joinToString("")})${m.returnType}"

    private fun stub(context: BytecodePatchContext, name: String) =
        context.tgMutableClassDefBy(CHANNEL_BUTTONS).methods.single { it.origName == name }.controlBody()
}

/**
 * What Hide Premium, gifts and Stars reads beside a slice on 13.2: LocaleController, whose getString wrapper
 * 13.2 inlined into the title sites, the class 13.2 merges the slice's walletAvailable flag into, and the
 * profile tab strip when the slice carries shared media's Gifts tab builder.
 */
internal fun commerceReads(build: File, slice: List<ClassDef>): List<ClassDef> {
    val body = slice.flatMap { it.methods }.flatMap { it.controlBody() }
    val flags = body.mapNotNull { it.controlField() }
        .filter { it.origDefiningClass == "Lorg/telegram/messenger/AppGlobalConfig;" && it.origName == "walletAvailable" }
        .map { it.type }.toSet()
    val tabs = if (body.any { it.controlRef() == PROFILE_GIFTS }) setOf("Lorg/telegram/ui/Components/ScrollSlidingTextTabStrip;") else emptySet()
    val found = FixtureDex.classes(build, setOf("Lorg/telegram/messenger/LocaleController;") + flags + tabs).values
    return (slice + found).distinctBy { it.type }
}

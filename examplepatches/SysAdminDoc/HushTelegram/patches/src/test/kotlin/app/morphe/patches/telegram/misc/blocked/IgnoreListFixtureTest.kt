/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.blocked

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.hostsOf
import app.morphe.patches.telegram.misc.deleted.NOTIFICATION_CENTER
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.TelegramNames
import app.morphe.util.names.inTelegramPackage
import app.morphe.util.names.origName
import app.morphe.util.names.origRef
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.dexbacked.DexBackedMethod
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The ignore list's own places (#127): reaction pictures, typing, the chat list's preview and the long press on a picture. */
class IgnoreListFixtureTest {
    private fun Instruction.buildRef() = (this as? ReferenceInstruction)?.reference?.toString()
    private fun Instruction.hook() = listOf(controlRef(), namedRegisters())
    private val invokes = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)

    @Test fun `each of the ignore list's places goes through the extension on every build`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + ignoreHosts(build))
            val chips = context.resolveReactionChips()
            val list = context.resolveWhoReacted()
            val typing = context.resolveTyping()
            val preview = context.resolvePreview()
            val avatar = context.resolveAvatar()
            val oldChips = ImmutableMethod.of(chips.method)
            val oldSorts = list.sorts.map { it.first }.distinct().associateWith { ImmutableMethod.of(it) }
            val oldTyping = ImmutableMethod.of(typing.method)
            val oldPreview = ImmutableMethod.of(preview.method)
            val oldHandler = ImmutableMethod.of(avatar.handler)
            val oldFill = ImmutableMethod.of(avatar.preview)
            assertEquals("$name: every place fits", emptyList<String>(), PatchLogCapture.warnings { context.applyIgnoreListPlaces() })

            // A message's reaction chips: the message first, then each chip's pictures.
            val chipsBefore = oldChips.controlBody()
            val chipsAfter = chips.method.controlBody()
            assertEquals("$name: the layout takes the message", MESSAGE_OBJECT, TelegramNames.of(context).origType(chips.method.parameterTypes[0].toString()))
            assertEquals("$name: the message noted first", listOf(Opcode.INVOKE_STATIC_RANGE, REACTIONS_OF, listOf(oldChips.localRegisterCount() + 1)),
                listOf(chipsAfter[0].opcode) + chipsAfter[0].hook())
            val chipHooks = mutableListOf(0..0)
            var shift = 1
            for (call in chips.calls.sorted()) {
                val at = call + shift
                val users = chipsBefore[call].namedRegisters()[1]
                assertEquals("$name: chip call $call's pictures", listOf(Opcode.INVOKE_STATIC_RANGE, REACTORS, listOf(users)),
                    listOf(chipsAfter[at].opcode) + chipsAfter[at].hook())
                assertEquals(listOf(Opcode.MOVE_RESULT_OBJECT, listOf(users)), listOf(chipsAfter[at + 1].opcode, chipsAfter[at + 1].namedRegisters()))
                assertEquals("$name: the chip's own call follows", chipsBefore[call].origRef(), chipsAfter[at + 2].origRef())
                chipHooks += at..at + 1
                shift += 2
            }
            assertHooked("$name: reaction chips", oldChips, chips.method, chipHooks, entered = chipHooks.drop(1))

            // The list of who reacted: its rows before each sort.
            list.sorts.groupBy({ it.first }, { it.second }).forEach { (method, sorts) ->
                val stock = oldSorts.getValue(method)
                val before = stock.controlBody()
                val after = method.controlBody()
                val hooks = sorts.sorted().mapIndexed { n, sort ->
                    val at = sort + n
                    assertTrue("$name: a static call", after[at].opcode in invokes)
                    assertEquals("$name: the list and its rows", listOf(REACTED, listOf(stock.localRegisterCount()) + before[sort].namedRegisters().take(1)),
                        after[at].hook())
                    assertEquals("$name: the sort follows", before[sort].origRef(), after[at + 1].origRef())
                    at..at
                }
                assertHooked("$name: who reacted ${method.name}", stock, method, hooks, entered = hooks)
            }

            // Typing: each thread's list right after its cast, with the chat it's in.
            val typingBefore = oldTyping.controlBody()
            val typingAfter = typing.method.controlBody()
            val typed = typing.cast + 1
            assertTrue("$name: a static call", typingAfter[typed].opcode in invokes)
            assertEquals("$name: the chat and its typing list", listOf(TYPING, listOf(typing.dialog, typing.list)), typingAfter[typed].hook())
            assertEquals(listOf(Opcode.MOVE_RESULT_OBJECT, listOf(typing.list)), listOf(typingAfter[typed + 1].opcode, typingAfter[typed + 1].namedRegisters()))
            assertEquals("$name: the list is a thread entry's value", ENTRY_VALUE, typingBefore[typing.cast - 2].controlRef())
            assertHooked("$name: typing", oldTyping, typing.method, listOf(typed..typed + 1), entered = emptyList())

            // The chat list's preview: each read of the chat's newest messages.
            val previewBefore = oldPreview.controlBody()
            val previewAfter = preview.method.controlBody()
            assertTrue("$name: the row reads the typing line", previewBefore.any { it.controlRef() == PRINTING_STRING })
            val previewHooks = preview.casts.sorted().mapIndexed { n, cast ->
                val at = cast + 1 + 2 * n
                val (messages) = previewBefore[cast].namedRegisters()
                assertEquals("$name: the newest messages", listOf(Opcode.INVOKE_STATIC_RANGE, PREVIEW, listOf(messages)),
                    listOf(previewAfter[at].opcode) + previewAfter[at].hook())
                assertEquals(listOf(Opcode.MOVE_RESULT_OBJECT, listOf(messages)), listOf(previewAfter[at + 1].opcode, previewAfter[at + 1].namedRegisters()))
                at..at + 1
            }
            assertTrue("$name: at least one read", previewHooks.isNotEmpty())
            assertHooked("$name: chat list preview", oldPreview, preview.method, previewHooks, entered = emptyList())

            // The long press on a picture: the press first, and the picture's own menu before it shows.
            val handlerBefore = oldHandler.controlBody()
            val handlerAfter = avatar.handler.controlBody()
            val self = oldHandler.localRegisterCount()
            assertEquals("$name: the delegate, the cell and the person", listOf(Opcode.INVOKE_STATIC_RANGE, AVATAR_PRESSED, listOf(self, self + 1, self + 2)),
                listOf(handlerAfter[0].opcode) + handlerAfter[0].hook())
            val handlerHooks = mutableListOf(0..0)
            assertEquals("$name: the picture's own menu on Telegram's own builds", !name.startsWith("plus-"), avatar.show != null)
            assertEquals("$name: a menu has its row adder", avatar.show != null, avatar.addOption != null)
            avatar.show?.let { show ->
                assertEquals("$name: shown right before the return", Opcode.RETURN, handlerBefore[show + 1].opcode)
                val (menu) = handlerBefore[show].namedRegisters()
                assertEquals("$name: the menu's rows", listOf(Opcode.INVOKE_STATIC_RANGE, AVATAR_OPTIONS, listOf(menu)),
                    listOf(handlerAfter[show + 1].opcode) + handlerAfter[show + 1].hook())
                handlerHooks += show + 1..show + 1
            }
            assertHooked("$name: picture press", oldHandler, avatar.handler, handlerHooks, entered = handlerHooks.drop(1))
            val fillBefore = oldFill.controlBody()
            val fillAfter = avatar.preview.controlBody()
            val layout = oldFill.localRegisterCount()
            assertEquals("$name: the preview and its data", listOf(Opcode.INVOKE_STATIC_RANGE, AVATAR_PREVIEW, listOf(layout, layout + 1)),
                listOf(fillAfter[0].opcode) + fillAfter[0].hook())
            assertEquals("$name: it ends on showing itself", Opcode.RETURN_VOID, fillBefore[avatar.showing + 1].opcode)
            val (shown) = fillBefore[avatar.showing].namedRegisters()
            assertEquals("$name: the preview's rows", listOf(Opcode.INVOKE_STATIC_RANGE, AVATAR_ROWS, listOf(shown)),
                listOf(fillAfter[avatar.showing + 1].opcode) + fillAfter[avatar.showing + 1].hook())
            assertEquals("$name: then it shows", avatar.showingCall, fillAfter[avatar.showing + 2].buildRef())
            val fillHooks = listOf(0..0, avatar.showing + 1..avatar.showing + 1)
            assertHooked("$name: picture preview", oldFill, avatar.preview, fillHooks, entered = fillHooks.drop(1))

            // The stubs read what each place found.
            fun stub(type: String, stub: String) = context.tgMutableClassDefBy(type).methods
                .single { it.origName == stub && AccessFlags.STATIC.isSet(it.accessFlags) }.controlBody()
            fun built(type: String, stub: String) = stub(type, stub).map { it.buildRef() }
            fun source(type: String, stub: String) = stub(type, stub).map { it.controlRef() }
            assertTrue("$name: a user's ID", "$USER->id:J" in source(BLOCKED_SENDERS, "userOf"))
            assertTrue("$name: the list's message", built(BLOCKED_SENDERS, "reactedMessage").containsAll(listOf(list.owner, list.message)))
            assertTrue("$name: a reaction's person", source(BLOCKED_SENDERS, "peerUser").containsAll(listOf("$PEER_REACTION->peer_id:$PEER", "$PEER->user_id:J")))
            assertTrue("$name: who's typing", "$PRINTING_USER->userId:J" in source(BLOCKED_SENDERS, "typingUser"))
            assertTrue("$name: a message's account", "$MESSAGE_OBJECT->currentAccount:I" in source(BLOCKED_SENDERS, "account"))
            assertTrue("$name: a message's ID", "$MESSAGE_OBJECT->getId()I" in source(BLOCKED_SENDERS, "messageId"))
            assertTrue("$name: the chat the picture is in", built(IGNORED_USERS, "avatarGroup").containsAll(listOf(avatar.outer, avatar.chat)))
            assertTrue("$name: no channel is a group", source(IGNORED_USERS, "avatarGroup").containsAll(listOf("$CHAT->broadcast:Z", "$CHAT->monoforum:Z", "$CHAT->id:J")))
            assertTrue("$name: a group's dialog ID is its chat ID negated", stub(IGNORED_USERS, "avatarGroup").any { it.opcode == Opcode.NEG_LONG })
            assertTrue("$name: the preview's person", avatar.data in built(IGNORED_USERS, "previewObject"))
            assertTrue("$name: a row the preview's own way", built(IGNORED_USERS, "addPreviewRow").containsAll(listOf(avatar.popup, avatar.theme, avatar.addRow)))
            assertTrue("$name: the preview closes its own way", avatar.showingCall in built(IGNORED_USERS, "closePreview"))
            val option = avatar.addOption
            if (option == null) assertEquals("$name: no menu, no row", listOf(Opcode.RETURN_VOID), stub(IGNORED_USERS, "addOption").map { it.opcode })
            else assertTrue("$name: the menu's own row adder", option.toString() in built(IGNORED_USERS, "addOption"))

            // Hidden voice messages (#177): the message's own answers, and the press may offer them.
            assertEquals("$name: a voice message or a round video", listOf(IS_VOICE, IS_ROUND_VIDEO),
                source(BLOCKED_SENDERS, "voiceOrRound").filter { it == IS_VOICE || it == IS_ROUND_VIDEO })
            assertEquals("$name: voice messages are told apart", listOf(1), stub(BLOCKED_SENDERS, "voicesKnown")
                .filterIsInstance<NarrowLiteralInstruction>().map { it.narrowLiteral })
        }
    }

    @Test fun `a build whose messages can't say they're voice keeps every other place and never hides one`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + ignoreHosts(build))
            context.tgMutableClassDefBy(MESSAGE_OBJECT).methods.removeAll { it.origName == "isRoundVideo" && it.parameterTypes.isEmpty() }
            val warnings = PatchLogCapture.warnings { context.applyIgnoreListPlaces() }
            assertEquals("$name: only the voice messages go", listOf("voice messages."),
                warnings.map { it.substringAfter("without the ignore list's ") })
            fun stub(stub: String) = context.tgMutableClassDefBy(BLOCKED_SENDERS).methods.single { it.origName == stub }.controlBody()
            assertTrue("$name: no message is a voice message", stub("voiceOrRound").none { it.controlRef() == IS_VOICE })
            assertEquals("$name: and none is offered", listOf(0), stub("voicesKnown").filterIsInstance<NarrowLiteralInstruction>().map { it.narrowLiteral })
            assertTrue("$name: the picture's press still goes in", context.tgMutableClassDefBy(IGNORED_USERS).methods
                .single { it.origName == "avatarGroup" }.controlBody().any { it.opcode == Opcode.NEG_LONG })
        }
    }

    @Test fun `a build without the list of who reacted or the preview's data keeps the ignore list's other places`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val hosts = ignoreHosts(build)
            val full = PatchContexts.of(ExtensionDex.classes() + hosts)
            val owner = full.resolveWhoReacted().owner
            val avatar = full.resolveAvatar()
            val data = avatar.data.substringBefore("->")
            val chips = full.resolveReactionChips().method.definingClass
            val handler = avatar.handler.definingClass
            val context = PatchContexts.of(ExtensionDex.classes() + hosts.filter { it.type != owner && it.type != data })
            val warnings = PatchLogCapture.warnings { context.applyIgnoreListPlaces() }
            assertTrue("$name: $warnings", warnings.all { it.startsWith("Hide blocked users in groups: ") })
            assertEquals("$name: only those two places go", listOf("reaction pictures.", "picture long press."),
                warnings.map { it.substringAfter("without the ignore list's ") })
            fun calls(type: String) = context.tgMutableClassDefBy(type).methods.flatMap { m -> m.controlBody().mapNotNull { it.controlRef() } }
            assertTrue("$name: the chips are left as they are", calls(chips).none { it == REACTIONS_OF || it == REACTORS })
            assertTrue("$name: the handler is left as it is", calls(handler).none { it == AVATAR_PRESSED || it == AVATAR_OPTIONS })
            assertTrue("$name: typing still goes in", TYPING in calls(CONTROLLER))
            fun stub(stub: String) = context.tgMutableClassDefBy(BLOCKED_SENDERS).methods.single { it.origName == stub }.controlBody()
            assertTrue("$name: the list's stub is the extension's own", stub("reactedMessage").none { it.opcode == Opcode.CHECK_CAST })
            assertTrue("$name: the preview's stub is written", stub("account").any { it.opcode == Opcode.CHECK_CAST })
        }
    }

    /**
     * [stock] kept in [changed] around the [hooks], runs of instructions in [changed], operands,
     * branches and handlers alike, with NOPs left out of both. Each hook runs straight through; an
     * [entered] hook takes every way onto the stock instruction after it, and any other is reached
     * only from the instruction before it, or from nothing at the method's start.
     */
    private fun assertHooked(case: String, stock: Method, changed: Method, hooks: List<IntRange>, entered: List<IntRange>) {
        val before = shape(stock, emptyList())
        val after = shape(changed, hooks)
        assertEquals("$case: stock instructions", before.size, after.size)
        for (i in before.indices) assertEquals("$case: stock instruction $i", before[i], after[i])
        assertEquals("$case: handlers", handlers(stock), handlers(changed))
        val flow = ControlFlow.of(changed)
        for (hook in hooks) {
            for (at in hook) assertEquals("$case: the hook at $at runs straight on", listOf(at + 1), flow.normal[at])
            assertTrue("$case: nothing throws onto the hook at ${hook.first}", flow.exceptional.none { hook.first in it })
            if (hook in entered) {
                val past = flow.normal.indices.filter { hook.last + 1 in flow.normal[it] }
                assertEquals("$case: every way onto ${hook.last + 1} goes through the hook", listOf(hook.last), past)
            } else {
                val onto = flow.normal.indices.filter { hook.first in flow.normal[it] }
                assertEquals("$case: only the step before reaches the hook at ${hook.first}", if (hook.first == 0) emptyList() else listOf(hook.first - 1), onto)
            }
        }
    }

    private fun shape(method: Method, skip: List<IntRange>): List<List<Any?>> {
        val body = method.controlBody()
        val flow = ControlFlow.of(method)
        val kept = body.indices.filter { i -> skip.none { i in it } && body[i].opcode != Opcode.NOP }
        val place = kept.withIndex().associate { (at, index) -> index to at }
        fun at(target: Int): Any {
            skip.firstOrNull { target in it }?.let { return at(it.last + 1) }
            return place[target] ?: "a nop before ${kept.firstOrNull { it > target }?.let { place[it] } ?: "the end"}"
        }
        return kept.map { i ->
            val instruction = body[i]
            listOf(kind(instruction.opcode), instruction.namedRegisters(), instruction.origRef(), (instruction as? WideLiteralInstruction)?.wideLiteral,
                (instruction as? SwitchPayload)?.switchElements?.map { it.key }, flow.normal[i].map(::at), flow.exceptional[i].map(::at))
        }
    }

    private fun handlers(method: Method) = method.implementation!!.tryBlocks.map { block -> block.exceptionHandlers.map { it.exceptionType } }

    private fun kind(opcode: Opcode) = if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode

    companion object {
        private const val USER = "Lorg/telegram/tgnet/TLRPC\$User;"
        private const val CHAT = "Lorg/telegram/tgnet/TLRPC\$Chat;"
        private const val PEER = "Lorg/telegram/tgnet/TLRPC\$Peer;"
        private const val PEER_REACTION = "Lorg/telegram/tgnet/TLRPC\$MessagePeerReaction;"
        private const val REACTIONS = "Lorg/telegram/tgnet/TLRPC\$MessageReactions;"
        private const val REACTIONS_LIST = "Lorg/telegram/tgnet/TLRPC\$TL_messages_messageReactionsList;"
        private const val RECENT = "$REACTIONS->recent_reactions:Ljava/util/ArrayList;"
        private const val ROWS = "$REACTIONS_LIST->reactions:Ljava/util/ArrayList;"
        private const val CONTROLLER = "Lorg/telegram/messenger/MessagesController;"
        private const val PRINTING_USER = "Lorg/telegram/messenger/MessagesController\$PrintingUser;"
        private const val PRINTING_STRING = "$CONTROLLER->getPrintingString(JJZ)Ljava/lang/CharSequence;"
        private const val ENTRY_VALUE = "Ljava/util/Map\$Entry;->getValue()Ljava/lang/Object;"
        private const val POPUP = "Lorg/telegram/ui/ActionBar/ActionBarPopupWindow\$ActionBarPopupWindowLayout;"
        /** Hide replies to hidden people, in the same patch, reads this one off a message. */
        private const val REPLY_HEADER = "Lorg/telegram/tgnet/TLRPC\$MessageReplyHeader;"
        private val FIXED = setOf(MESSAGE_OBJECT, CONTROLLER, PRINTING_USER, USER, CHAT, PEER, PEER_REACTION, REACTIONS, REACTIONS_LIST, POPUP, REPLY_HEADER,
            NOTIFICATION_CENTER)

        private val cache = KeptClasses<String, ClassDef>()

        /**
         * Every class that could hold one of the places, read off the whole build so the patch's own
         * one-of-a-kind checks see what they'd see in the app, with the classes the picture's press
         * and preview reach, the ones the stubs read, and their Telegram superclasses. A whole-APK
         * search, so once per build. Hide blocked users in groups needs these too, or it goes on
         * without the ignore list's places and logs it.
         */
        internal fun ignoreHosts(build: File): List<ClassDef> = cache.hostsOf(build.path) {
            FixtureDex.namedBy(build) {
                val found = FixtureDex.classesWhere(build, { true }) { it.mayHoldIgnorePlace() }
                val reached = found.flatMap { cls -> cls.methods.filter { m -> m.isPress() || m.isFillIn() && cls.fields.any { it.type == POPUP } } }
                    .flatMap { m -> m.controlBody().flatMap { it.reached() } }.toSet()
                val loaded = (found + FixtureDex.classes(build, FIXED + reached).values).distinctBy { it.type }.toMutableList()
                var next = loaded.mapNotNull { it.superclass }.filter { it.inTelegramPackage("Lorg/telegram/") }.toSet() - loaded.map { it.type }.toSet()
                while (next.isNotEmpty()) {
                    val more = FixtureDex.classes(build, next).values
                    loaded += more
                    next = more.mapNotNull { it.superclass }.filter { it.inTelegramPackage("Lorg/telegram/") }.toSet() - loaded.map { it.type }.toSet()
                }
                // Unblock all goes on the list of blocked users the same patch looks for.
                (loaded + UnblockAllFixtureTest.blockedListHosts(build)).distinctBy { it.type }.map(ImmutableClassDef::of)
            }
        }

        /** A press handler's shape: (a cell, a user) to a boolean. */
        private fun Method.isPress(): Boolean {
            val types = parameterTypes.map(CharSequence::toString)
            return !AccessFlags.STATIC.isSet(accessFlags) && types.size == 2 && types[0].startsWith("L") && types[1] == USER && returnType == "Z"
        }

        /** A fill-in's shape: one object in, nothing out. */
        private fun Method.isFillIn(): Boolean {
            val types = parameterTypes.map(CharSequence::toString)
            return !AccessFlags.STATIC.isSet(accessFlags) && types.size == 1 && types[0].startsWith("L") && returnType == "V"
        }

        /** A superset of what each place's search looks at, so a second fit anywhere in the app shows. */
        private fun Method.mayHoldIgnorePlace(): Boolean {
            val types = parameterTypes.map(CharSequence::toString)
            if (AccessFlags.STATIC.isSet(accessFlags) && types.size == 3 && types[0] == USER && types[1] == "I" &&
                types[2].startsWith("[") && returnType == definingClass) return true
            if (isPress() || name == LAYS_OUT) return true
            if (isFillIn() && (this as? DexBackedMethod)?.classDef?.fields?.any { it.type == POPUP } == true) return true
            return controlBody().any { it.controlRef().let { ref -> ref == RECENT || ref == ROWS || ref == PRINTING_STRING } }
        }

        /** The Telegram classes an instruction names, as the build names them. */
        private fun Instruction.reached(): List<String> = when (val ref = (this as? ReferenceInstruction)?.reference) {
            is MethodReference -> listOf(ref.definingClass)
            is FieldReference -> listOf(ref.definingClass, ref.type)
            is TypeReference -> listOf(ref.type)
            else -> emptyList()
        }.map { it.trimStart('[') }.filter { it.startsWith("L") && it.inTelegramPackage("Lorg/telegram/") }
    }
}

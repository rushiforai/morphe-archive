/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.translate

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.util.names.inTelegramPackage
import app.morphe.util.names.origRef
import app.morphe.util.names.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.forward.FORWARDS
import app.morphe.patches.telegram.misc.forward.IS_PREMIUM
import app.morphe.patches.telegram.misc.forward.NAME_HIDE
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.patches.telegram.misc.messagemenu.CHOSEN
import app.morphe.patches.telegram.misc.messagemenu.FILL
import app.morphe.patches.telegram.misc.messagemenu.isSelectionCanCopy
import app.morphe.patches.telegram.misc.messagemenu.messageMenuPatch
import app.morphe.patches.telegram.misc.messagemenu.MessageMenuFixtureTest
import app.morphe.patches.telegram.misc.messagemenu.VIEW_THREAD_HOOK
import app.morphe.patches.telegram.misc.messagemenu.VIEW_THREAD_ROOT_HOOK
import app.morphe.patches.telegram.misc.messagemenu.VIEW_THREAD_SCROLL_HOOK
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.superclassChain
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import app.morphe.patches.telegram.misc.analytics.READS_MENU_ITEM
import app.morphe.patches.telegram.misc.blocked.IGNORED_IN_GROUP_ITEM
import app.morphe.patches.telegram.misc.channelbar.CHANNEL_NEWS_ITEM
import app.morphe.patches.telegram.misc.mymessages.ADMIN_TOOLS_ITEM
import app.morphe.patches.telegram.misc.mymessages.BOT_TOPICS_ITEM
import app.morphe.patches.telegram.misc.mymessages.MY_MESSAGES_ITEM
import app.morphe.patches.telegram.misc.notifications.READ_NOTICES_ITEM
import app.morphe.patches.telegram.misc.spoilers.QUOTES_ITEM
import app.morphe.patches.telegram.misc.spoilers.SPOILERS_ITEM
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origReturnType
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy

/** The message's translation decision, the menu builder and choice, the header item and its click, and the runtime. */
class OutsideTranslateFixtureTest {
    private val list = "Ljava/util/ArrayList;"
    private val fixed = setOf(
        "Lorg/telegram/messenger/MessageObject;", "Lorg/telegram/tgnet/TLRPC\$Message;", "Lorg/telegram/tgnet/TLRPC\$TL_textWithEntities;",
        "Lorg/telegram/messenger/TranslateController;", "Lorg/telegram/messenger/NotificationCenter;", "Lorg/telegram/messenger/UserConfig;",
        "Lorg/telegram/messenger/LocaleController;", "Lorg/telegram/messenger/R\$drawable;", "Lorg/telegram/messenger/MessagesController;",
    )

    /** What the message menu family reads besides the chat screen, for the shared-method test. */
    private val menuFixed = setOf(
        "Lorg/telegram/messenger/MessageObject\$GroupedMessages;", "Lorg/telegram/tgnet/TLRPC\$MessageFwdHeader;",
        "Lorg/telegram/tgnet/TLRPC\$MessageMedia;", "Lorg/telegram/tgnet/TLRPC\$Photo;", "Lorg/telegram/tgnet/TLRPC\$PhotoSize;",
        "Lorg/telegram/tgnet/TLRPC\$Document;", "Lorg/telegram/tgnet/TLRPC\$TL_messageMediaPaidMedia;",
        "Lorg/telegram/tgnet/TLRPC\$TL_messageActionEmpty;", "Lorg/telegram/messenger/MessagesController;",
        "Lorg/telegram/messenger/ChatObject;", "Lorg/telegram/messenger/UserObject;", "Lorg/telegram/messenger/DialogObject;",
        "Lorg/telegram/messenger/FileLoader;", "Lorg/telegram/messenger/ApplicationLoader;", "Landroidx/core/content/FileProvider;",
        "Lorg/telegram/messenger/SendMessagesHelper;", "Lorg/telegram/messenger/AccountInstance;", "Lorg/telegram/tgnet/TLRPC\$Dialog;",
        "Lorg/telegram/tgnet/TLRPC\$Chat;", "Lorg/telegram/messenger/R\$string;", "Lorg/telegram/messenger/BaseController;",
    )

    private fun Instruction.shape() = listOf(opcode, namedRegisters(), origRef())
    private fun signature(m: Method) = "${m.definingClass}->${m.name}(${m.parameterTypes.joinToString("")})${m.returnType}"

    /** The chat screen, the header delegate and the item adder, plus what the message menu family reads when [neighbours]. */
    fun hosts(build: File, neighbours: Boolean = false): List<ClassDef> {
        val found = FixtureDex.classesWhere(build, { true }) { m ->
            val params = m.parameterTypes.map(CharSequence::toString)
            m.origParameterTypes == listOf("Lorg/telegram/messenger/MessageObject;", list, list, list) && m.controlBody().any { it.controlRef() == "Lorg/telegram/messenger/R\$string;->Forward:I" } ||
                params == listOf("I") && m.origReturnType == "V" && m.controlBody().any { it.controlRef() == "Lorg/telegram/messenger/TranslateController;->toggleTranslatingDialog(JZ)Z" } ||
                params.size == 3 && params[0] == "I" && params[1] == "I" && params[2] in setOf("Ljava/lang/String;", "Ljava/lang/CharSequence;") &&
                m.origReturnType.inTelegramPackage("Lorg/telegram/ui/ActionBar/") ||
                neighbours && (AccessFlags.STATIC.isSet(m.accessFlags) && params == listOf("I", "I", list, list) && m.origReturnType == "V" ||
                    AccessFlags.STATIC.isSet(m.accessFlags) && params == listOf("I", list, "I", list, "I") && m.origReturnType == "Ljava/lang/Integer;" ||
                    m.origName == "getParentActivity" && params.isEmpty() || m.isSelectionCanCopy() ||
                    m.controlBody().map { it.controlRef() }.let { IS_PREMIUM in it && FORWARDS in it && NAME_HIDE in it } ||
                    // The translate bar's tap, close and label, which Hide translate bar's Always show switch reads.
                    m.name == "onClick" && params == listOf("Landroid/view/View;") && m.controlBody().any { it.controlString() == "dialog_show_translate_count" } ||
                    params.isEmpty() && m.returnType == "V" && m.controlBody().map { it.controlRef() }.let {
                        TRANSLATING in it && "$TRANSLATE_CONTROLLER->getDialogTranslateTo(J)Ljava/lang/String;" in it })
        }
        val items = found.flatMap { it.methods }.filter { m ->
            m.parameterTypes.map(CharSequence::toString) in listOf(listOf("I", "I", "Ljava/lang/String;"), listOf("I", "I", "Ljava/lang/CharSequence;")) &&
                m.origReturnType.inTelegramPackage("Lorg/telegram/ui/ActionBar/")
        }.map { it.returnType }.toSet()
        val types = (if (neighbours) fixed + menuFixed else fixed) + items
        // The screens' base classes, where the chat screen's account getter is declared.
        val bases = mutableListOf<ClassDef>()
        var next = found.mapNotNull { it.superclass }.filter { it.inTelegramPackage("Lorg/telegram/") }.toSet()
        while (next.isNotEmpty()) {
            val loaded = FixtureDex.classes(build, next).values
            bases += loaded
            next = loaded.mapNotNull { it.superclass }.filter { it.inTelegramPackage("Lorg/telegram/") }.toSet() - bases.map { it.type }.toSet()
        }
        val base = (FixtureDex.classes(build, types).values + found + bases + typedTextHosts(build)).distinctBy { it.type }.map(ImmutableClassDef::of)
        // The message menu reads its tools' classes too, so the neighbours take its whole slice.
        return if (neighbours) (base + MessageMenuFixtureTest().hosts(build)).distinctBy { it.type } else base
    }

    @Test fun `each site calls the extension first and Telegram's own code follows unchanged`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val site = context.resolveOutsideTranslate()
            // 13.1's R8 gave both builds v0, x0 and u. 13.4's moves them to the root package: 13.4.6 names them
            // p7, r7 and A on telegram.org's build and o7, q7 and A on Google Play's, and Plus Messenger's are u8, w8 and C.
            val (itemType, menuType, adder) = when {
                name.contains("-74219") -> Triple("Lp7;", "Lr7;", "A")
                name.contains("-74211") -> Triple("Lo7;", "Lq7;", "A")
                name.startsWith("plus-") -> Triple("Lu8;", "Lw8;", "C")
                else -> Triple("Lorg/telegram/ui/ActionBar/v0;", "Lorg/telegram/ui/ActionBar/x0;", "u")
            }
            assertEquals("$name: the stock lazy item adder", "$menuType->$adder(IILjava/lang/String;)$itemType", site.lazyAdd.toString())
            assertEquals("$name: the wrapper's renamed text setter", "$itemType->d(Ljava/lang/CharSequence;)V", site.setHeaderText.toString())
            assertEquals("$name: the stock Translate item uses the same wrapper", itemType, site.translateItem.type)
            val oldUpdate = ImmutableMethod.of(site.update)
            val oldFill = ImmutableMethod.of(site.fill)
            val oldChoose = ImmutableMethod.of(site.choose)
            val oldVisibility = ImmutableMethod.of(site.visibility)
            val oldDelegate = ImmutableMethod.of(site.delegate)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { outsideTranslatePatch.execute(context) })

            // The message's decision: the extension's answer first, a yes returns true, a no runs Telegram's own.
            val updateTop = site.update.implementation!!.registerCount - 2
            val before = oldUpdate.controlBody()
            val after = site.update.controlBody()
            assertEquals("$name: five instructions", before.size + 5, after.size)
            assertEquals(listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_4, Opcode.RETURN), after.take(5).map { it.opcode })
            assertEquals("$OUTSIDE_TRANSLATE->show(Ljava/lang/Object;)Z", after[0].controlRef())
            assertEquals("$name: the message", listOf(updateTop), after[0].namedRegisters())
            assertEquals("$name: a no runs Telegram's code", listOf(3, 5), ControlFlow.of(site.update).normal[2].sorted())
            for (i in before.indices) assertEquals("$name: stock update $i", before[i].shape(), after[i + 5].shape())

            // The menu builder: the call sits where its one return was, and every branch to that return lands on the call.
            val builtBefore = oldFill.controlBody()
            val builtAfter = site.fill.controlBody()
            val end = builtBefore.size - 1
            val top = site.fill.implementation!!.registerCount
            assertEquals("$name: one instruction", builtBefore.size + 1, builtAfter.size)
            assertEquals(Opcode.INVOKE_STATIC_RANGE, builtAfter[end].opcode)
            assertEquals("$OUTSIDE_TRANSLATE->fill(Ljava/lang/Object;Ljava/lang/Object;Ljava/util/ArrayList;Ljava/util/ArrayList;Ljava/util/ArrayList;)V", builtAfter[end].controlRef())
            assertEquals("$name: the chat and the four arguments", (top - 5 until top).toList(), builtAfter[end].namedRegisters())
            assertEquals(Opcode.RETURN_VOID, builtAfter[end + 1].opcode)
            for (i in 0 until end) assertEquals("$name: stock $i", builtBefore[i].shape(), builtAfter[i].shape())
            val into = { flow: ControlFlow, at: Int -> flow.normal.indices.filter { at in flow.normal[it] } }
            assertEquals("$name: the branches land on the call", into(ControlFlow.of(oldFill), end), into(ControlFlow.of(site.fill), end))

            // The choice handler: the call first, Telegram's own code after it (switch padding comes and goes).
            val stock = oldChoose.controlBody().filter { it.opcode != Opcode.NOP }
            val chosen = site.choose.controlBody().filter { it.opcode != Opcode.NOP }
            val chooseTop = site.choose.implementation!!.registerCount
            assertEquals(stock.size + 1, chosen.size)
            assertEquals(Opcode.INVOKE_STATIC_RANGE, chosen[0].opcode)
            assertEquals("$OUTSIDE_TRANSLATE->chosen(Ljava/lang/Object;I)V", chosen[0].controlRef())
            assertEquals("$name: the chat and the number", listOf(chooseTop - 2, chooseTop - 1), chosen[0].namedRegisters())
            for (i in stock.indices) assertEquals("$name: stock choice $i", stock[i].shape(), chosen[i + 1].shape())

            // The chat's translate item updater gains one call at its top.
            val shownBefore = oldVisibility.controlBody()
            val shownAfter = site.visibility.controlBody()
            val visibilityTop = site.visibility.implementation!!.registerCount - 1
            assertEquals("$name: one instruction", shownBefore.size + 1, shownAfter.size)
            assertEquals("$OUTSIDE_TRANSLATE->headerMenu(Ljava/lang/Object;)V", shownAfter[0].controlRef())
            assertEquals("$name: the chat", listOf(visibilityTop), shownAfter[0].namedRegisters())
            for (i in shownBefore.indices) assertEquals("$name: stock updater $i", shownBefore[i].shape(), shownAfter[i + 1].shape())

            // The header's click delegate: the extension first, its own item returns, anything else runs Telegram's code.
            val delegateTop = site.delegate.implementation!!.registerCount - 2
            val clickBefore = oldDelegate.controlBody().filter { it.opcode != Opcode.NOP }
            val clickAfter = site.delegate.controlBody().filter { it.opcode != Opcode.NOP }
            assertEquals("$name: four instructions", clickBefore.size + 4, clickAfter.size)
            assertEquals(listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID), clickAfter.take(4).map { it.opcode })
            assertEquals("$OUTSIDE_TRANSLATE->headerClick(Ljava/lang/Object;I)Z", clickAfter[0].controlRef())
            assertEquals("$name: the delegate and the ID", listOf(delegateTop, delegateTop + 1), clickAfter[0].namedRegisters())
            assertEquals(listOf(0), clickAfter[1].namedRegisters())
            for (i in clickBefore.indices) assertEquals("$name: stock click $i", clickBefore[i].shape(), clickAfter[i + 4].shape())

            // The stubs reach what Telegram's own translation reads, and nothing of its Premium path.
            val stub = { n: String -> context.tgMutableClassDefBy(OUTSIDE_TRANSLATE).methods.single { it.origName == n }.controlBody() }
            val everything = listOf("selected", "original", "translatable", "messageType", "dialog", "id", "entities", "isTranslated", "applyTranslated",
                "notifyTranslated", "notifyDialog", "translateIcon", "appLocale", "dialogTarget", "hasTranslateItem", "addHeaderItem", "setHeaderText", "chatOf",
                "chatDialog", "owner", "chatOwner")
                .flatMap { stub(it) }.mapNotNull { it.controlRef() }
            assertFalse("$name: Telegram's Premium and availability stay untouched",
                everything.any { it.contains("isFeatureAvailable") || it.contains("isPremium") || it.contains("setHideTranslateDialog") || it.contains("toggleTranslatingDialog") })
            // Build names on both sides: the site holds the build's own field reference.
            assertTrue("$name: the selected message", stub("selected").any { (it as? ReferenceInstruction)?.reference?.toString() == site.selected.toString() })
            assertTrue("$name: Telegram's content check", stub("translatable").any { it.controlRef() == "Lorg/telegram/messenger/TranslateController;->isTranslatable(Lorg/telegram/messenger/MessageObject;)Z" })
            assertTrue("$name: the translation goes in Telegram's fields", stub("applyTranslated").any { it.controlRef() == "Lorg/telegram/tgnet/TLRPC\$Message;->translatedText:Lorg/telegram/tgnet/TLRPC\$TL_textWithEntities;" })
            assertTrue("$name: the formatting carried over goes in the translation's entities", stub("applyTranslated").any {
                it.opcode == Opcode.IPUT_OBJECT && it.controlRef() == "Lorg/telegram/tgnet/TLRPC\$TL_textWithEntities;->entities:Ljava/util/ArrayList;" })
            assertTrue("$name: the flag is set", stub("applyTranslated").any { it.opcode == Opcode.IPUT_BOOLEAN && it.controlRef() == "Lorg/telegram/messenger/MessageObject;->translated:Z" })
            assertTrue("$name: the chat is told through Telegram's own notice", stub("notifyTranslated").any { it.controlRef() == "Lorg/telegram/messenger/NotificationCenter;->messageTranslated:I" })
            assertEquals("Lorg/telegram/messenger/R\$drawable;->msg_translate:I", stub("translateIcon").first().controlRef())
            // The translate bar's language comes from the message's own account and chat, as Telegram reads it there.
            assertEquals("$name: Telegram's translate bar language", listOf("Lorg/telegram/messenger/MessageObject;",
                "Lorg/telegram/messenger/MessageObject;->currentAccount:I",
                "Lorg/telegram/messenger/MessagesController;->getInstance(I)Lorg/telegram/messenger/MessagesController;",
                "Lorg/telegram/messenger/MessagesController;->translateController:Lorg/telegram/messenger/TranslateController;",
                "Lorg/telegram/messenger/MessageObject;->getDialogId()J",
                "Lorg/telegram/messenger/TranslateController;->getDialogTranslateTo(J)Ljava/lang/String;"),
                stub("dialogTarget").mapNotNull { it.controlRef() })
            assertEquals(Opcode.RETURN_OBJECT, stub("dialogTarget").last().opcode)
            assertEquals("$name: adds through the item adder Telegram's own Translate uses", site.lazyAdd.toString(), stub("addHeaderItem").single { it.opcode == Opcode.INVOKE_VIRTUAL }.controlRef())
            assertEquals("$name: the native item is returned for later updates", listOf(Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT),
                stub("addHeaderItem").takeLast(2).map { it.opcode })
            assertTrue("$name: the returned item stays in the same register", stub("addHeaderItem").takeLast(2).all { it.namedRegisters() == listOf(0) })
            assertEquals("$name: the bridge returns an object", "Ljava/lang/Object;",
                context.tgMutableClassDefBy(OUTSIDE_TRANSLATE).methods.single { it.origName == "addHeaderItem" }.returnType)
            val setter = stub("setHeaderText")
            assertEquals(listOf(Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID), setter.map { it.opcode })
            assertEquals("$name: the cast uses the resolved native item", itemType, setter[0].controlRef())
            assertEquals("$name: the label is changed on that item", site.setHeaderText.toString(), setter[1].controlRef())
            assertEquals(listOf(0, 1), setter[1].namedRegisters())
            assertEquals("$name: the delegate's chat", site.outer.toString(), stub("chatOf").single { it.opcode == Opcode.IGET_OBJECT }.controlRef())
            // Both owners end at the account's user ID, never at its slot number.
            val userId = "Lorg/telegram/messenger/UserConfig;->getClientUserId()J"
            val accountConfig = "Lorg/telegram/messenger/UserConfig;->getInstance(I)Lorg/telegram/messenger/UserConfig;"
            assertEquals("$name: a message's account", listOf("Lorg/telegram/messenger/MessageObject;->currentAccount:I", accountConfig, userId),
                stub("owner").mapNotNull { it.controlRef() }.filter { it.contains("->") })
            assertEquals(Opcode.RETURN_WIDE, stub("owner").last().opcode)
            val chatOwner = stub("chatOwner").mapNotNull { it.controlRef() }.filter { it.contains("->") }
            assertEquals("$name: the chat screen's account", listOf(site.accountGetter, accountConfig, userId), chatOwner)
            val base = site.accountGetter.substringBefore("->")
            assertTrue("$name: the getter is on the chat screen or a class above it", site.accountGetter.endsWith(";->getCurrentAccount()I") &&
                context.tgClassDefByOrNull(base) != null && base in context.superclassChain(site.chat).toList())
            assertEquals(Opcode.RETURN_WIDE, stub("chatOwner").last().opcode)
            assertTrue("$name: the delegate is public", site.delegate.definingClass.isNotEmpty() && AccessFlags.PUBLIC.isSet(site.delegate.accessFlags))
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "outsideTranslate" }.controlBody()
            assertEquals(1L, (status.first() as WideLiteralInstruction).wideLiteral)
        }
    }

    /**
     * Telegram 13.4's R8 keeps a lazily added header item's number in a byte, so every number the
     * extension gives a chat menu item has to come back from it unchanged and stay off Telegram's
     * own. The old ones came back as 6 to 15: Translate this chat did nothing and Expand all quotes
     * opened the self-destruct timer, which crashed any chat that isn't secret (#162, #156).
     */
    @Test fun `every chat menu number comes back from the item's number field unchanged`() {
        val numbers = listOf(TRANSLATE_NUMBERS[1], TRANSLATE_NUMBERS[2], MY_MESSAGES_ITEM, SPOILERS_ITEM, QUOTES_ITEM, READS_MENU_ITEM,
            ADMIN_TOOLS_ITEM, IGNORED_IN_GROUP_ITEM, CHANNEL_NEWS_ITEM, BOT_TOPICS_ITEM,
            READ_NOTICES_ITEM)
        assertEquals("the patch checks the same numbers", numbers, CHAT_HEADER_ITEMS)
        val stores = setOf(Opcode.IPUT, Opcode.IPUT_BYTE, Opcode.IPUT_SHORT, Opcode.IPUT_CHAR)
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val site = context.resolveOutsideTranslate()
            val adder = context.tgClassDefByOrNull(site.lazyAdd.definingClass)!!.methods.single { signature(it) == site.lazyAdd.toString() }
            // The adder's first argument after this is the number.
            val number = adder.implementation!!.registerCount - 3
            val store = adder.controlBody().single { it.opcode in stores && it.namedRegisters().first() == number }
            assertEquals("$name: R8 keeps the item's number in a byte", Opcode.IPUT_BYTE, store.opcode)
            assertEquals("$name: the patch reads the same store", store.opcode, itemNumberStore(adder))
            val clicks = site.delegate.controlBody()
            val telegrams = clicks.filterIsInstance<SwitchPayload>().flatMap { p -> p.switchElements.map { it.key } } +
                clicks.mapNotNull { (it as? NarrowLiteralInstruction)?.narrowLiteral }
            assertTrue("$name: the delegate's own numbers were read", 10 in telegrams)
            for (n in numbers) {
                assertEquals("$name: 0x${Integer.toHexString(n)} as the delegate gets it", n, n.toByte().toInt())
                assertFalse("$name: $n is Telegram's own", n in telegrams)
            }
        }
    }

    /** The patch's own check: a number a narrowed field changes is refused, one it keeps passes. */
    @Test fun `a number the item's field can't hold comes back changed`() {
        assertEquals("0.0.28's Translate this chat became Telegram's 6", 6, keptAs(Opcode.IPUT_BYTE, 0x48545406))
        assertEquals("0.0.28's Expand all quotes became Telegram's 13", 13, keptAs(Opcode.IPUT_BYTE, 0x4854540D))
        assertEquals(0x540D, keptAs(Opcode.IPUT_SHORT, 0x4854540D))
        assertEquals(0x540D, keptAs(Opcode.IPUT_CHAR, 0x4854540D))
        assertEquals(0x4854540D, keptAs(Opcode.IPUT, 0x4854540D))
        for (store in listOf(Opcode.IPUT_BYTE, Opcode.IPUT_SHORT, Opcode.IPUT)) {
            for (n in CHAT_HEADER_ITEMS) assertEquals(n, keptAs(store, n))
        }
        assertFalse("a char field can't hold a negative number", CHAT_HEADER_ITEMS.all { keptAs(Opcode.IPUT_CHAR, it) == it })
    }

    @Test fun `missing or inaccessible native text updates refuse before hooks stubs or status change`() {
        for (build in Fixtures.declaredBuilds()) {
            val hostClasses = hosts(build)
            val types = hostClasses.map { it.type } + listOf(OUTSIDE_TRANSLATE, SETTINGS_STATUS)
            for (mutation in listOf("missing setter", "private setter", "static setter", "no visible text update", "missing bridge")) {
                val context = PatchContexts.of(ExtensionDex.classes() + hostClasses)
                val site = context.resolveOutsideTranslate()
                val owner = context.tgMutableClassDefBy(site.setHeaderText.definingClass)
                val setter = owner.methods.single { signature(it) == site.setHeaderText.toString() }
                when (mutation) {
                    "missing setter" -> owner.methods.remove(setter)
                    "private setter" -> setter.accessFlags = setter.accessFlags and AccessFlags.PUBLIC.value.inv() or AccessFlags.PRIVATE.value
                    "static setter" -> setter.accessFlags = setter.accessFlags or AccessFlags.STATIC.value
                    "no visible text update" -> setter.controlBody().mapIndexedNotNull { index, instruction ->
                        index.takeIf { instruction.controlRef()?.contains("->setText(Ljava/lang/CharSequence;)V") == true }
                    }.asReversed().forEach { setter.replaceInstruction(it, "nop") }
                    "missing bridge" -> context.tgMutableClassDefBy(OUTSIDE_TRANSLATE).methods.removeAll { it.origName == "setHeaderText" }
                }
                val before = state(context, types)
                assertThrows("${build.name}: $mutation", PatchException::class.java) { outsideTranslatePatch.execute(context) }
                assertEquals("${build.name}: $mutation leaves all host methods, runtime bridges and build flags unchanged",
                    before, state(context, types))
            }
        }
    }

    private fun state(context: BytecodePatchContext, types: List<String>) = types.associateWith { type ->
        context.tgMutableClassDefBy(type).let { cls ->
            listOf(cls.accessFlags, cls.methods.associate { method -> signature(method) to listOf(
                method.accessFlags, method.implementation?.registerCount,
                method.controlBody().map { instruction -> instruction.shape() + listOf(
                    (instruction as? WideLiteralInstruction)?.wideLiteral, (instruction as? OffsetInstruction)?.codeOffset) },
                method.implementation?.tryBlocks?.map { block -> listOf(block.startCodeAddress, block.codeUnitCount,
                    block.exceptionHandlers.map { listOf(it.exceptionType, it.handlerCodeAddress) }) },
            ) })
        }
    }

    /**
     * Hide translate bar swaps the item updater's hidden-bar read for its own, and the message menu
     * adds its own calls to the same builder and choice handler, whichever patch runs first.
     */
    @Test fun `Hide translate bar and the message menu share the chat's methods in either order`() {
        for (build in Fixtures.declaredBuilds()) for (translateFirst in listOf(true, false)) {
            val name = "${build.name} (${if (translateFirst) "translate first" else "translate last"})"
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build, neighbours = true))
            val site = context.resolveOutsideTranslate()
            val shownBefore = ImmutableMethod.of(site.visibility).controlBody()
            val builtBefore = ImmutableMethod.of(site.fill).controlBody()
            val chosenBefore = ImmutableMethod.of(site.choose).controlBody().filter { it.opcode != Opcode.NOP }
            val neighbours = listOf(hideTranslateBarPatch, messageMenuPatch)
            for (patch in if (translateFirst) listOf(outsideTranslatePatch) + neighbours else neighbours + outsideTranslatePatch) {
                assertEquals("$name: ${patch.name}", emptyList<String>(), PatchLogCapture.warnings { patch.execute(context) })
            }

            val shown = site.visibility.controlBody()
            assertEquals("$name: one call more in the item updater", shownBefore.size + 1, shown.size)
            assertEquals("$name: the header menu call comes first", "$OUTSIDE_TRANSLATE->headerMenu(Ljava/lang/Object;)V", shown[0].controlRef())
            assertEquals("$name: the bar read is Hide translate bar's", listOf(BAR_HIDDEN_HOOK),
                shown.mapNotNull { it.controlRef() }.filter { it == BAR_HIDDEN || it == BAR_HIDDEN_HOOK })
            assertEquals("$name: the offer is Always show translate bar's", listOf("$TRANSLATE_BAR->offered(Ljava/lang/Object;J)Z"),
                shown.mapNotNull { it.controlRef() }.filter { it.endsWith("isDialogTranslatable(J)Z") || it.endsWith("->offered(Ljava/lang/Object;J)Z") })

            val built = site.fill.controlBody()
            // The message menu's View Thread also answers the builder's two linked-chat reads, a call and its result each.
            assertEquals("$name: View Thread's answers", 2, built.count { it.controlRef() == VIEW_THREAD_HOOK })
            assertEquals("$name: both builder calls, View Thread's answers and nothing else", builtBefore.size + 2 + 2 * 2, built.size)
            assertEquals(Opcode.RETURN_VOID, built.last().opcode)
            assertEquals("$name: both calls sit right before the return",
                setOf(FILL, "$OUTSIDE_TRANSLATE->fill(Ljava/lang/Object;Ljava/lang/Object;Ljava/util/ArrayList;Ljava/util/ArrayList;Ljava/util/ArrayList;)V"),
                built.takeLast(3).dropLast(1).map { it.controlRef() }.toSet())

            val chosen = site.choose.controlBody().filter { it.opcode != Opcode.NOP }
            assertEquals("$name: View Thread open-thread hooks", 1, chosen.count { it.controlRef() == VIEW_THREAD_SCROLL_HOOK })
            assertEquals("$name: View Thread root hook", 1, chosen.count { it.controlRef() == VIEW_THREAD_ROOT_HOOK })
            assertEquals("$name: both choice calls, View Thread's 8-instruction open hook and nothing else", chosenBefore.size + 2 + 8, chosen.size)
            assertEquals("$name: both choice calls come first", setOf(CHOSEN, "$OUTSIDE_TRANSLATE->chosen(Ljava/lang/Object;I)V"),
                chosen.take(2).map { it.controlRef() }.toSet())

            for (flag in listOf("outsideTranslate", "hideTranslateBar", "messageMenuRepeat")) {
                val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody()
                assertEquals("$name: $flag", 1L, (status.first() as WideLiteralInstruction).wideLiteral)
            }
        }
    }
}

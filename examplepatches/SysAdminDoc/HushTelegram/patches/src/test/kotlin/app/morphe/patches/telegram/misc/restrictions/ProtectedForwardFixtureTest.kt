/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.restrictions

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.messagemenu.FORWARD_SEND
import app.morphe.patches.telegram.misc.messagemenu.copyCall
import app.morphe.util.namedRegisters
import app.morphe.util.names.TelegramNames
import app.morphe.util.names.origDescriptor
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origRef
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Telegram's forward hands its messages to the extension first, the video send the stub calls is the
 * right one, and photos, videos and files can go by reference (#84), or by download on a build that lacks it.
 */
class ProtectedForwardFixtureTest {
    private val helper = "Lorg/telegram/messenger/SendMessagesHelper;"

    @Test fun `every forward asks the extension which messages Telegram still forwards in every declared build`() {
        val builds = Fixtures.declaredBuilds()
        for (build in builds) {
            val name = build.name
            val hosts = FixtureDex.classes(build, setOf("Lorg/telegram/messenger/MessagesController;") + FORWARD_HOSTS).values
            val storyOwners = FixtureDex.classesWhere(build, { true }) { it.isStoryCheck() }
            val context = PatchContexts.of((ExtensionDex.classes() + hosts + storyOwners + bannedAlertHosts(build) +
                forwardGateOwners(build)).distinctBy { it.type })
            val forwardName = FORWARD_SEND.substringAfter("->")
            fun forward() = context.tgMutableClassDefBy(helper).methods.single { "${it.origName}${it.origDescriptor}" == forwardName }
            val before = ImmutableMethod.of(forward()).implementation!!.instructions.toList()
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { bypassChannelRestrictionsPatch.execute(context) })

            val method = forward()
            val body = method.implementation!!.instructions.toList()
            val list = method.localRegisterCount() + 1
            assertEquals("$name: the list", listOf(Opcode.MOVE_OBJECT_FROM16, listOf(0, list)), listOf(body[0].opcode, body[0].namedRegisters()))
            assertEquals("$name: the chat", listOf(Opcode.MOVE_WIDE_FROM16, listOf(1, list + 1)), listOf(body[1].opcode, body[1].namedRegisters()))
            assertEquals("$name: asks the extension", HELD, body[2].origRef())
            assertEquals(listOf(0, 1, 2), body[2].namedRegisters())
            assertEquals(Opcode.MOVE_RESULT_OBJECT, body[3].opcode)
            assertEquals("$name: nothing left answers sent", listOf(Opcode.IF_NEZ, Opcode.CONST_4, Opcode.RETURN), body.subList(4, 7).map { it.opcode })
            assertEquals("$name: the rest goes on as the list", listOf(Opcode.MOVE_OBJECT_16, listOf(list, 0)), listOf(body[7].opcode, body[7].namedRegisters()))
            assertEquals("$name: then Telegram's own forward", before.map { it.opcode }, body.drop(8).map { it.opcode })

            // The video stub fills the chat, the path, the caption and the sound flag where the send reads them.
            val site = context.resolveProtectedForward()
            val video = site.video.method
            assertTrue("$name: the video send is static", AccessFlags.STATIC.isSet(video.accessFlags))
            // Chat, caption, path, account and sound by parameter, as each build's dex has them: 13.3 sorts
            // three ints first, 13.4 two ints, then the longs, the account and the quote.
            val params = video.origParameterTypes
            val slots = checkNotNull(video.videoSlots()) { "$name: the video send's slots" }
            val pinned = mapOf(24 to listOf(3, 7, 8, 11, 21), 23 to listOf(2, 14, 15, 6, 20))[params.size]
            assertEquals("$name: the video send's slots in $params", pinned,
                listOf(slots.chat, slots.caption, slots.path, site.videoAccount, slots.sound))
            fun reg(i: Int) = params.take(i).sumOf { if (it == "J") 2 else 1 }
            val (smali, registers) = copyCall(site.video, 5, site.videoAccount)
            assertEquals("$name: registers", reg(params.size) + 5, registers)
            for (line in listOf(
                "move-wide/from16 v${reg(slots.chat)}, p1",
                "move-object/from16 v${reg(slots.caption)}, p4",
                "move-object/from16 v${reg(slots.path)}, p3",
                "invoke-static/range {p0 .. p0}, Lorg/telegram/messenger/AccountInstance;->getInstance(I)Lorg/telegram/messenger/AccountInstance;\nmove-result-object v${reg(site.videoAccount)}",
                "const/16 v${reg(slots.sound)}, 0x1",
                "const/16 v${reg(slots.sound + 1)}, 0x0",
                "const-wide/16 v${reg(slots.chat + 1)}, 0x0",
            )) assertTrue("$name: $line in\n$smali", smali.contains(line))
            assertEquals("$name: the path is the string the send checks first", "Ljava/lang/String;", params[slots.path])
            val translated = TelegramNames.of(context).translate(smali, context)
            assertTrue("$name: calls the build's own video send",
                translated.contains("->${video.name}(${video.parameterTypes.joinToString("")})V"))

            fun calls(stub: String) = context.tgMutableClassDefBy(PROTECTED_FORWARD).methods.single { it.origName == stub }
                .implementation!!.instructions.mapNotNull { it.origRef() }
            val loader = "Lorg/telegram/messenger/FileLoader;"
            val load = calls("load")
            assertTrue("$name: load starts the document's download",
                "$loader->loadFile(Lorg/telegram/tgnet/TLRPC\$Document;Ljava/lang/Object;II)V" in load)
            assertTrue("$name: load starts the photo's download",
                "$loader->loadFile(Lorg/telegram/messenger/ImageLocation;Ljava/lang/Object;Ljava/lang/String;II)V" in load)
            val priorities = context.tgMutableClassDefBy(PROTECTED_FORWARD).methods.single { it.origName == "load" }
                .implementation!!.instructions.filter { it.opcode == Opcode.CONST_4 }.map { (it as NarrowLiteralInstruction).narrowLiteral }
            assertEquals("$name: both downloads at the priority of a tap", 2, priorities.count { it == 2 })

            // A video's chosen quality first (#84): the message's own document is another file.
            val file = calls("messageFile")
            val shown = file.indexOf("Lorg/telegram/messenger/MessageObject;->getDocument()Lorg/telegram/tgnet/TLRPC\$Document;")
            val attach = file.indexOf("$loader->getPathToAttach(Lorg/telegram/tgnet/TLObject;Z)Ljava/io/File;")
            val original = file.indexOf("$loader->getPathToMessage(Lorg/telegram/tgnet/TLRPC\$Message;)Ljava/io/File;")
            assertTrue("$name: the shown document, its file, then the message's: $file", shown in 0 until attach && attach < original)

            val loading = calls("loading")
            assertTrue("$name: loading asks Telegram", "$loader->isLoadingFile(Ljava/lang/String;)Z" in loading)
            val closest = "$loader->getClosestPhotoSizeWithSize(Ljava/util/ArrayList;IZLorg/telegram/tgnet/TLRPC\$PhotoSize;Z)Lorg/telegram/tgnet/TLRPC\$PhotoSize;"
            assertTrue("$name: load and loading pick the photo size alike", closest in load && closest in loading)
            assertTrue("$name: restricted asks the chat", "Lorg/telegram/messenger/MessagesController;->isPeerNoForwards(J)Z" in calls("restricted"))
            assertTrue("$name: secret asks Telegram", "Lorg/telegram/messenger/DialogObject;->isEncryptedDialog(J)Z" in calls("secret"))
            for ((stub, send) in listOf("sendText" to site.text, "sendPhoto" to site.photo, "sendVideo" to site.video, "sendFile" to site.document)) {
                assertTrue("$name: $stub sends", calls(stub).any { it.startsWith("$helper->${send.method.origName}(") })
            }

            // Photos, videos and files go by reference first (#84): the extension builds the request,
            // and the stubs reach the message, the chat and the server's answer.
            assertEquals("$name: nothing a send by reference needs is missing", null, site.referenceMissing)
            assertEquals("$name: byReference answers yes", 1, literal(context, "byReference"))
            val controller = "Lorg/telegram/messenger/MessagesController;"
            assertTrue("$name: owner reads the message's own",
                "Lorg/telegram/messenger/MessageObject;->messageOwner:Lorg/telegram/tgnet/TLRPC\$Message;" in calls("owner"))
            assertTrue("$name: inputPeer asks Telegram for the chat",
                "$controller->getInputPeer(J)Lorg/telegram/tgnet/TLRPC\$InputPeer;" in calls("inputPeer"))
            assertTrue("$name: processUpdates hands Telegram the server's answer",
                "$controller->processUpdates(Lorg/telegram/tgnet/TLRPC\$Updates;Z)V" in calls("processUpdates"))

            if (build != builds.last()) continue
            // The refusal path: a build without part of it still sends protected media again, downloading it first.
            val single = "Lorg/telegram/tgnet/TLRPC\$TL_inputSingleMedia;"
            val without = PatchContexts.of((ExtensionDex.classes() + hosts.filter { it.type != single } + storyOwners +
                bannedAlertHosts(build) + forwardGateOwners(build)).distinctBy { it.type })
            val warnings = PatchLogCapture.warnings { bypassChannelRestrictionsPatch.execute(without) }
            assertEquals("$name: $warnings", 1, warnings.size)
            assertTrue("$name: ${warnings[0]}", "TL_inputSingleMedia" in warnings[0] && "downloaded before" in warnings[0])
            assertEquals("$name: byReference stays no", 0, literal(without, "byReference"))
            for (stub in listOf("owner", "inputPeer", "processUpdates")) {
                assertTrue("$name: $stub stays empty", without.tgMutableClassDefBy(PROTECTED_FORWARD).methods.single { it.origName == stub }
                    .implementation!!.instructions.none { it.origRef() != null })
            }
            val kept = without.tgMutableClassDefBy(helper).methods.single { "${it.origName}${it.origDescriptor}" == forwardName }
            assertEquals("$name: the forward still asks the extension", HELD, kept.implementation!!.instructions.toList()[2].origRef())
        }
    }

    private fun literal(context: BytecodePatchContext, stub: String): Int {
        val body = context.tgMutableClassDefBy(PROTECTED_FORWARD).methods.single { it.origName == stub }.implementation!!.instructions.toList()
        assertEquals("$stub answers a constant", Opcode.RETURN, body[1].opcode)
        return (body[0] as NarrowLiteralInstruction).narrowLiteral
    }
}

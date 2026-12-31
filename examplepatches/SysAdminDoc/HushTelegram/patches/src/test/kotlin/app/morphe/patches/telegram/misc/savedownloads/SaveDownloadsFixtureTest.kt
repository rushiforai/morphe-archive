/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.savedownloads

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.util.names.addInstructions
import app.morphe.util.names.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegram.misc.downloadspeed.LOAD_OPERATION
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.origString
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy

private const val FILE_LOADER_OPERATIONS = "Lorg/telegram/messenger/FileLoader\$2;"
private val downloadExtras = HashMap<String, Set<String>>()

/**
 * The classes the save-downloads resolvers read on [build] besides the named hosts: FileLoader's
 * operation callback, where the build inlines the delegate's call; the delegate, an anonymous class
 * ImageLoader names where it hands FileLoader its delegate; and the classes MediaController creates,
 * where the build moves Save to Gallery's lambdas; the list of saved files; and the file cells whose
 * icons the patch hooks; and Shared media with its lists, for the types on the Files tab.
 */
internal fun downloadHosts(build: File): Set<String> = synchronized(downloadExtras) {
    downloadExtras.getOrPut(build.path) {
        val named = FixtureDex.classes(build, setOf(IMAGE_LOADER, GALLERY_MEDIA_CONTROLLER))
        FixtureDex.namedBy(build) {
            setOf(FILE_LOADER_OPERATIONS, TL_MESSAGE_MEDIA) + SAME_NAME_TYPES + named.getValue(IMAGE_LOADER).delegateCandidates { FixtureDex.classes(build, setOf(it))[it] } +
                named.getValue(GALLERY_MEDIA_CONTROLLER).createdTypes()
        } + fileIconHosts(build) + fileTypeHosts(build)
    }
}

/** FileLoader's finished-download callback on every declared build, and the checks the stubs borrow. */
class SaveDownloadsFixtureTest {
    private val hosts = setOf(IMAGE_LOADER, FILE_LOADER, MESSAGE_OBJECT, TL_MESSAGE, DOCUMENT, DIALOG_OBJECT, MESSAGES_CONTROLLER,
        MESSAGES_STORAGE, GALLERY_MEDIA_CONTROLLER, ANDROID_UTILITIES, LOAD_OPERATION)

    private fun context(build: File): BytecodePatchContext {
        val host = FixtureDex.classes(build, hosts + downloadHosts(build)).values.map(ImmutableClassDef::of)
        assertEquals("${build.name}: Telegram's download classes", emptySet<String>(), hosts - host.map { it.origType }.toSet())
        return PatchContexts.of(ExtensionDex.classes() + host)
    }

    private fun ClassDef.method(name: String) = methods.single { it.origName == name }
    private fun BytecodePatchContext.stub(name: String) = tgMutableClassDefBy(SAVE_DOWNLOADS).method(name).controlBody()
    private fun List<Instruction>.refs() = mapNotNull { it.controlRef() }

    @Test fun `every finished download goes past the extension first, and the stubs reach Telegram's own checks`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val callback = context.resolveSaveDownloads()
            val method = callback.method
            // Plus Messenger keeps the delegate's own fileDidLoaded, where Telegram inlines it into FileLoader.
            val plus = name.startsWith("plus-")
            assertTrue("$name: ${method.definingClass}", if (plus) method.origDefiningClass == "Lorg/telegram/messenger/ImageLoader\$5;"
                else method.origDefiningClass.startsWith("Lorg/telegram/messenger/FileLoader$"))
            val old = ImmutableMethod.of(method)
            val finishing = context.resolveFoundFiles()
            assertEquals("$name: ${finishing.definingClass}", LOAD_OPERATION, finishing.origDefiningClass)
            val oldFinishing = ImmutableMethod.of(finishing)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { saveDownloadsPatch.execute(context) })

            // Ahead of the state check, the operation's account, its name and the two fields that say whether the finished file was downloaded.
            val finish = finishing.controlBody()
            val operation = finishing.localRegisterCount()
            assertTrue("$name: five locals below p0", operation >= 5)
            // The last argument is the preload flag, the second of the build's (increment, preload), a boolean in the stock method's last register.
            assertEquals("$name: the preload flag", "Z", oldFinishing.parameterTypes.last().toString())
            val preload = oldFinishing.implementation!!.registerCount - 1
            assertEquals(listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.IGET_BOOLEAN, Opcode.MOVE_FROM16, Opcode.OR_INT_2ADDR, Opcode.IGET,
                Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC), finish.take(9).map { it.opcode })
            assertEquals(listOf(PRELOAD_VIDEO, LOAD_ACCOUNT, LOAD_FILE_NAME, CACHE_FILE_TEMP, STORAGE_CACHE_FINAL,
                "$SAVE_DOWNLOADS->finishing(ILjava/lang/String;Ljava/io/File;Ljava/io/File;I)V"), finish.take(9).refs())
            assertEquals(listOf(listOf(2, operation), listOf(3, 2), listOf(1, preload), listOf(3, 1), listOf(4, 2), listOf(0, 2),
                listOf(1, 2), listOf(2, 2), listOf(4, 0, 1, 2, 3)), finish.take(9).map { it.namedRegisters() })
            val stockFinish = oldFinishing.controlBody().filter { it.opcode != Opcode.NOP }
            assertEquals("$name: onFinishLoadingFile's own code", stockFinish.map { it.opcode to it.controlRef() },
                finish.drop(9).filter { it.opcode != Opcode.NOP }.map { it.opcode to it.controlRef() })

            // The build inlines the delegate's fileDidLoaded: it builds the delegate's runnable, then posts it to the UI.
            val before = old.controlBody()
            val after = method.controlBody()
            val at = callback.at
            assertEquals("$name: one instruction in front of the post", before.size + 1, after.size)
            val runnable = before[at - 1]
            assertTrue("$name: ${runnable.opcode}", runnable.opcode == Opcode.INVOKE_DIRECT || runnable.opcode == Opcode.INVOKE_DIRECT_RANGE)
            assertEquals("$name: the delegate's runnable", listOf("Lorg/telegram/messenger/ImageLoader\$5;", "Ljava/io/File;",
                "Ljava/lang/String;", "I", "Ljava/lang/Object;", "I"), runnable.call()!!.origParameterTypes)
            val args = runnable.namedRegisters()
            assertEquals(RUN_ON_UI_THREAD, before[at].controlRef())
            assertEquals(listOf(args[0]), before[at].namedRegisters())
            // The delegate's own account, read off the delegate past its null check, or off `this` on Plus
            // Messenger, which hands the runnable a copy of it.
            val handed = (at - 2 downTo 0).first { before[it].opcode.setsRegister() && before[it].namedRegisters().first() == args[1] }
            val delegate = if (plus) before[handed].namedRegisters()[1] else args[1]
            val account = (at - 2 downTo 0).first { before[it].opcode.setsRegister() && before[it].namedRegisters().first() == args[4] }
            assertEquals(Opcode.IGET, before[account].opcode)
            assertEquals("Lorg/telegram/messenger/ImageLoader\$5;->val\$currentAccount:I", before[account].controlRef())
            assertEquals(listOf(args[4], delegate), before[account].namedRegisters())
            if (plus) {
                assertEquals("$name: the copy", Opcode.MOVE_OBJECT, before[handed].opcode)
                assertEquals("$name: this", old.implementation!!.registerCount - 5, delegate)
            } else {
                val read = (account - 1 downTo 0).first { before[it].opcode.setsRegister() && before[it].namedRegisters().first() == delegate }
                assertEquals(Opcode.IGET_OBJECT, before[read].opcode)
                assertTrue("$name: ${before[read].controlRef()}", before[read].controlRef()!!.startsWith("$FILE_LOADER->delegate:"))
            }
            assertEquals(Opcode.INVOKE_STATIC, after[at].opcode)
            assertEquals("$SAVE_DOWNLOADS->fileLoaded(ILjava/lang/String;Ljava/io/File;Ljava/lang/Object;)V", after[at].controlRef())
            // The account, then the name, the file and the parent the runnable carries.
            assertEquals(listOf(args[4], args[3], args[2], args[5]), after[at].namedRegisters())
            for (i in before.indices) {
                val j = if (i < at) i else i + 1
                assertEquals("$name: stock $i", listOf(before[i].opcode, before[i].namedRegisters(), before[i].controlRef()),
                    listOf(after[j].opcode, after[j].namedRegisters(), after[j].controlRef()))
            }

            // A background download's message, read back the way MessagesStorage wraps one.
            assertEquals(listOf(STORAGE_INSTANCE, STORED_MESSAGE, MESSAGE_OBJECT, NEW_MESSAGE_OBJECT), context.stub("storedMessage").refs())
            assertEquals(listOf(MESSAGE_OBJECT, MESSAGE_OBJECT, GET_DOCUMENT), context.stub("messageDocument").refs())
            assertEquals(listOf(MESSAGE_OBJECT, IS_SECRET_MEDIA, IS_MUSIC, IS_DOCUMENT, IS_GIF, IS_ROUND_VIDEO, IS_VOICE),
                context.stub("fileOrSong").refs())
            assertEquals(listOf(MESSAGE_OBJECT, MESSAGE_OWNER, NO_FORWARDS, GET_DIALOG_ID, IS_ENCRYPTED, CURRENT_ACCOUNT,
                CONTROLLER_INSTANCE, PEER_NO_FORWARDS), context.stub("savingForbidden").refs())
            // The switch for chats that don't allow saving never reaches a secret chat.
            assertEquals(listOf(MESSAGE_OBJECT, MESSAGE_OWNER, GET_DIALOG_ID, IS_ENCRYPTED), context.stub("secretChat").refs())
            // A photo's size goes through attachName too, so it takes any TLObject (#29).
            assertEquals(listOf(TL_OBJECT, ATTACH_NAME), context.stub("attachName").refs())
            assertEquals(listOf(DOCUMENT, DOCUMENT_NAME), context.stub("documentName").refs())
            assertEquals(listOf(MESSAGE_OBJECT, IS_SECRET_MEDIA, IS_GIF, IS_ROUND_VIDEO, IS_PHOTO, IS_VIDEO),
                context.stub("photoOrVideo").refs())
            // A profile photo's or a sticker's parent isn't a message: the two asked first check before casting (#27).
            val photo = context.stub("photo")
            assertEquals(listOf(MESSAGE_OBJECT, MESSAGE_OBJECT, PHOTO_THUMBS, PHOTO_SIZE, context.closestPhotoSize()), photo.refs())
            assertEquals(Opcode.INSTANCE_OF, photo.first().opcode)
            if (context.closestPhotoSize() == CLOSEST_PHOTO_SIZE_FULL) {
                // Where the two-argument form is inlined, the full one gets its defaults: false, null, false.
                val call = photo.indexOfFirst { it.controlRef() == CLOSEST_PHOTO_SIZE_FULL }
                val zero = photo[call - 1]
                assertEquals("$name: the defaults", listOf(Opcode.CONST_4, 0L), listOf(zero.opcode, (zero as WideLiteralInstruction).wideLiteral))
                assertEquals("$name: the defaults' registers", List(3) { zero.namedRegisters().single() }, photo[call].namedRegisters().drop(2))
            }
            // View-once and timed media in any chat; the extension turns a secret chat's away (#9).
            assertEquals(listOf(MESSAGE_OBJECT, MESSAGE_OBJECT, IS_SECRET_MEDIA), context.stub("timedMedia").refs())
            assertEquals(Opcode.INSTANCE_OF, context.stub("timedMedia").first().opcode)
            // A video Telegram plays in other qualities: its own document, then each other quality, the list MessageObject picks from.
            val qualities = context.stub("qualities")
            assertEquals(listOf(MESSAGE_OBJECT, MESSAGE_OBJECT, MESSAGE_OWNER, OWNER_MEDIA, MEDIA_OWN_DOCUMENT, MEDIA_QUALITIES),
                qualities.refs().filterNot { it.startsWith("Ljava/") })
            assertEquals(Opcode.INSTANCE_OF, qualities.first().opcode)
            for (stub in listOf("messageDocument", "fileOrSong", "savingForbidden", "secretChat", "attachName", "documentName",
                "storedMessage", "photoOrVideo", "photo", "timedMedia", "qualities")) {
                val method = context.tgMutableClassDefBy(SAVE_DOWNLOADS).method(stub)
                assertTrue("$name: $stub", AccessFlags.PUBLIC.isSet(method.accessFlags) && AccessFlags.STATIC.isSet(method.accessFlags))
            }
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).method("saveDownloads").controlBody()
            assertEquals(1L, (status.first() as WideLiteralInstruction).wideLiteral)
        }
    }

    @Test fun `a changed callback or changed saving rules refuse before anything is edited`() {
        val build = Fixtures.declaredBuilds().first()
        val shapes = listOf<Pair<String, (BytecodePatchContext) -> Unit>>(
            "ImageLoader's download callback is missing or ambiguous" to { context ->
                // Where ImageLoader hands FileLoader its delegate: setDelegate, or the field write the build inlines it to.
                fun Instruction.handsOver() = controlRef() == "$FILE_LOADER->setDelegate(Lorg/telegram/messenger/FileLoader\$FileLoaderDelegate;)V" ||
                    opcode == Opcode.IPUT_OBJECT && controlRef()!!.startsWith("$FILE_LOADER->delegate:")
                val images = context.tgMutableClassDefBy(IMAGE_LOADER)
                val handOver = images.methods.single { method -> method.controlBody().any { it.handsOver() } }
                val at = handOver.controlBody().indexOfFirst { it.handsOver() }
                handOver.replaceInstruction(at, "nop")
            },
            "Telegram's rules for saving a file outside the app changed" to { context ->
                val loader = context.tgMutableClassDefBy(FILE_LOADER)
                val rules = loader.methods.single { method -> method.controlBody().refs().containsAll(listOf(PEER_NO_FORWARDS, NO_FORWARDS)) }
                val at = rules.controlBody().indexOfFirst { it.controlRef() == NO_FORWARDS }
                rules.replaceInstruction(at, "nop")
            },
            "$PEER_NO_FORWARDS isn't reachable from the extension" to { context ->
                val controller = context.tgMutableClassDefBy(MESSAGES_CONTROLLER)
                val check = controller.methods.single { it.origString() == PEER_NO_FORWARDS }
                check.accessFlags = check.accessFlags and AccessFlags.PUBLIC.value.inv() or AccessFlags.PRIVATE.value
            },
            "the background download key changed" to { context ->
                val loader = context.tgMutableClassDefBy(FILE_LOADER)
                val parser = loader.methods.single { method -> method.controlBody().any { it.controlString() == SENT_KEY } }
                val at = parser.controlBody().indexOfFirst { it.controlString() == SENT_KEY }
                val register = (parser.controlBody()[at] as OneRegisterInstruction).registerA
                parser.replaceInstruction(at, "const-string v$register, \"sent_.*_([0-9]+)_([0-9]+)_([0-9]+)\"")
            },
            "$STORED_MESSAGE isn't reachable from the extension" to { context ->
                val storage = context.tgMutableClassDefBy(MESSAGES_STORAGE)
                val read = storage.methods.single { it.origString() == STORED_MESSAGE }
                read.accessFlags = read.accessFlags and AccessFlags.PUBLIC.value.inv() or AccessFlags.PRIVATE.value
            },
            "FileLoadOperation's download file isn't set in start alone" to { context ->
                val operation = context.tgMutableClassDefBy(LOAD_OPERATION)
                val start = operation.methods.single { method ->
                    method.controlBody().any { it.opcode == Opcode.IPUT_OBJECT && it.controlRef() == CACHE_FILE_TEMP }
                }
                val at = start.controlBody().indexOfFirst { it.opcode == Opcode.IPUT_OBJECT && it.controlRef() == CACHE_FILE_TEMP }
                start.replaceInstruction(at, "nop")
            },
            "FileLoadOperation's name isn't set in setPaths alone" to { context ->
                val operation = context.tgMutableClassDefBy(LOAD_OPERATION)
                val loader = context.tgMutableClassDefBy(FILE_LOADER)
                val paths = (operation.methods + loader.methods).single { method ->
                    method.controlBody().any { it.opcode == Opcode.IPUT_OBJECT && it.controlRef() == LOAD_FILE_NAME }
                }
                val at = paths.controlBody().indexOfFirst { it.opcode == Opcode.IPUT_OBJECT && it.controlRef() == LOAD_FILE_NAME }
                paths.replaceInstruction(at, "nop")
            },
            // A second place that names the operation could give it a name fileDidLoaded never gets.
            "FileLoadOperation's name isn't set in setPaths alone" to { context ->
                val operation = context.tgMutableClassDefBy(LOAD_OPERATION)
                operation.methods.single { it.origName == "setIsPreloadVideoOperation" }.addInstructions(0, """
                    const/4 v0, 0x0
                    iput-object v0, p0, $LOAD_FILE_NAME
                """)
            },
            "FileLoadOperation's file fields changed" to { context ->
                context.tgMutableClassDefBy(LOAD_OPERATION).fields.removeIf { it.origName == "currentAccount" }
            },
        )
        for ((why, change) in shapes) {
            val context = context(build)
            val callback = context.resolveSaveDownloads().method
            val untouched = callback.controlBody().map { it.opcode to it.namedRegisters() }
            val finishing = context.resolveFoundFiles()
            val finishUntouched = finishing.controlBody().map { it.opcode to it.namedRegisters() }
            val stub = context.stub("attachName").map { it.opcode }
            change(context)
            try {
                saveDownloadsPatch.execute(context)
                fail("$why: the patch went ahead")
            } catch (refused: PatchException) {
                assertTrue("$why: ${refused.message}", refused.message!!.contains(why))
            }
            assertEquals(why, untouched, callback.controlBody().map { it.opcode to it.namedRegisters() })
            assertEquals(why, finishUntouched, finishing.controlBody().map { it.opcode to it.namedRegisters() })
            assertEquals(why, stub, context.stub("attachName").map { it.opcode })
            assertEquals(why, 0L, (context.tgMutableClassDefBy(SETTINGS_STATUS).method("saveDownloads").controlBody().first()
                as WideLiteralInstruction).wideLiteral)
        }
    }
}

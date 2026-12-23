/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.savedownloads

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.PatcherConfig
import app.morphe.util.names.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.util.names.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.downloadspeed.LOAD_OPERATION
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.origParameterTypes
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.reandroid.apk.ApkModule
import com.reandroid.arsc.chunk.xml.AndroidManifestBlock
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.w3c.dom.Document
import org.w3c.dom.Element
import app.morphe.util.names.origName
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy

/** ImageLoader's Android 11 folder for Telegram's own files on both declared builds, where the storage folder switch reaches it (#7). */
class StorageFolderFixtureTest {
    @Rule @JvmField val temporary = TemporaryFolder()

    private val hosts = setOf(IMAGE_LOADER, FILE_LOADER, MESSAGE_OBJECT, TL_MESSAGE, DOCUMENT, DIALOG_OBJECT, MESSAGES_CONTROLLER,
        MESSAGES_STORAGE, GALLERY_MEDIA_CONTROLLER, ANDROID_UTILITIES, LOAD_OPERATION)

    private fun context(build: File): BytecodePatchContext {
        // Keyed by source names, and kept as read, so the context takes this build's name table.
        val host = FixtureDex.classes(build, hosts + downloadHosts(build))
        assertTrue("${build.name}: Telegram's download and folder classes", host.keys.containsAll(hosts))
        return PatchContexts.of(ExtensionDex.classes() + host.values)
    }

    private fun Instruction.shape() = listOf(opcode, namedRegisters(), controlRef())

    // start's own check for a downloaded file, which files that share a name swap for the extension's.
    private fun Instruction.startShape() = if (controlRef() == SAME_NAME_EXISTS)
        listOf(Opcode.INVOKE_VIRTUAL, namedRegisters().take(1), "Ljava/io/File;->exists()Z") else shape()

    private fun BytecodePatchContext.flag(name: String) = (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }
        .controlBody().first() as WideLiteralInstruction).wideLiteral

    private fun BytecodePatchContext.mediaPaths() = tgMutableClassDefBy(IMAGE_LOADER).methods.single { it.origName == "createMediaPaths" }

    private fun BytecodePatchContext.attachPaths() = tgMutableClassDefBy(FILE_LOADER).methods.filter { it.origName == "getPathToAttach" }

    // (object, ext, ext, boolean, boolean), or (object, ext, boolean, boolean) where the build drops the unused ext.
    private fun BytecodePatchContext.attachPath() = attachPaths().single { it.parameterTypes.size >= 4 }

    // The start that keeps cacheFileFinal: start(stream, offset, priority), or the plain start() the build merges it into.
    private fun BytecodePatchContext.loadStart() = tgMutableClassDefBy(LOAD_OPERATION).methods.single { method ->
        method.origName == "start" && method.controlBody().any { it.opcode == Opcode.IPUT_OBJECT && it.controlRef() == STORAGE_CACHE_FINAL }
    }

    private fun BytecodePatchContext.olderLoads() = tgMutableClassDefBy(LOAD_OPERATION).methods.sumOf { m ->
        m.controlBody().count { it.controlRef() == STORAGE_OLDER_FILE }
    }

    @Test fun `the Android 11 folder goes past the extension right before Telegram keeps it`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val stock = context.mediaPaths().controlBody().map { it.shape() }
            val stockPath = context.attachPath().controlBody().map { it.shape() }
            val stockStart = context.loadStart().controlBody().map { it.shape() }
            if (name.startsWith("plus-")) {
                // Plus Messenger moves its folder to Internal storage itself, so the hooks that follow the folder stay out.
                assertTrue(name, context.resolveStorageFolder().ownFolder)
                assertEquals(emptyList<String>(), PatchLogCapture.warnings { saveDownloadsPatch.execute(context) })
                assertEquals(name, stock, context.mediaPaths().controlBody().map { it.shape() })
                assertEquals(name, stockStart, context.loadStart().controlBody().map { it.startShape() })
                assertEquals(name, 0, context.attachPaths().sumOf { m -> m.controlBody().count { it.controlRef() == STORAGE_OLDER_FILE } })
                assertEquals(name, 1, context.attachPaths().sumOf { m -> m.controlBody().count { it.controlRef() == KNOWN_FILE } })
                assertEquals(name, 0L, context.flag("storageFolder"))
                assertEquals(name, 0L, context.flag("storageKinds"))
                assertEquals(name, 1L, context.flag("galleryFolder"))
                assertEquals(name, 1L, context.flag("knownFiles"))
                assertEquals(name, 1L, context.flag("saveDownloads"))
                continue
            }
            assertEquals(name, false, context.resolveStorageFolder().ownFolder)
            // telegramPath is written on the older Android path and the fallback too. Only the Android 11 one is moved.
            assertTrue(name, stock.count { it[2] == STORAGE_TELEGRAM_PATH } > 1)
            assertEquals("$name: nothing missing", null, context.resolveStorageFolder().missing)
            assertEquals("$name: nothing missing", null, context.resolveOlderFiles().missing)
            assertEquals("$name: nothing missing", null, context.resolveOlderLoads().missing)
            // getPathToAttach returns a File in several places. Only the one in Telegram's own folders is checked.
            assertTrue(name, stockPath.count { it[0] == Opcode.RETURN_OBJECT } > 3)
            // start keeps cacheFileFinal for a theme and a secret chat's file too. Only the plain one is checked.
            assertTrue(name, stockStart.count { it[0] == Opcode.IPUT_OBJECT && it[2] == STORAGE_CACHE_FINAL } > 2)

            assertEquals(emptyList<String>(), PatchLogCapture.warnings { saveDownloadsPatch.execute(context) })

            val path = context.attachPath().controlBody()
            val older = path.indices.filter { path[it].controlRef() == STORAGE_OLDER_FILE }
            assertEquals(name, 1, older.size)
            assertEquals(name, 1, context.attachPaths().sumOf { m -> m.controlBody().count { it.controlRef() == STORAGE_OLDER_FILE } })
            val k = older.single()
            // Files you already have are looked for after the older folder has had its say.
            val q = k + 2
            val file = path[q + 2].namedRegisters().single()
            assertEquals(name, Opcode.INVOKE_STATIC_RANGE, path[k].opcode)
            assertEquals(name, listOf(file), path[k].namedRegisters())
            assertEquals(name, Opcode.MOVE_RESULT_OBJECT, path[k + 1].opcode)
            assertEquals(name, listOf(file), path[k + 1].namedRegisters())
            assertEquals(name, Opcode.RETURN_OBJECT, path[q + 2].opcode)
            assertEquals(name, GALLERY_FILE_IN, path[k - 1].controlRef())
            assertEquals(name, file, path[k - 1].namedRegisters().first())
            assertTrue(name, path[k - 3].callsAttachName())
            // The name call writes over the object, so a register nothing else names keeps it from right before.
            val named = path[k - 3]
            val attach = named.namedRegisters()[named.call()!!.origParameterTypes.indexOf(TL_OBJECT)]
            assertEquals(name, Opcode.MOVE_OBJECT_FROM16, path[k - 4].opcode)
            val spare = path[k - 4].namedRegisters().first()
            assertEquals(name, listOf(spare, attach), path[k - 4].namedRegisters())
            assertTrue(name, (k - 3..q + 2).none { spare in path[it].namedRegisters() && it != q })
            assertEquals(name, KNOWN_FILE, path[q].controlRef())
            assertEquals(name, listOf(spare, file), path[q].namedRegisters())
            assertEquals(name, Opcode.MOVE_RESULT_OBJECT, path[q + 1].opcode)
            assertEquals(name, listOf(file), path[q + 1].namedRegisters())
            assertEquals(name, 1, context.attachPaths().sumOf { m -> m.controlBody().count { it.controlRef() == KNOWN_FILE } })
            assertEquals(name, stockPath.filter { it[0] != Opcode.NOP },
                path.filterIndexed { i, _ -> i !in setOf(k - 4, k, k + 1, q, q + 1) }.map { it.shape() }.filter { it[0] != Opcode.NOP })

            val start = context.loadStart().controlBody()
            val loads = start.indices.filter { start[it].controlRef() == STORAGE_OLDER_FILE }
            assertEquals(name, 1, loads.size)
            assertEquals(name, 1, context.olderLoads())
            val n = loads.single()
            val kept = start[n + 2].namedRegisters().first()
            assertEquals(name, Opcode.INVOKE_STATIC_RANGE, start[n].opcode)
            assertEquals(name, listOf(kept), start[n].namedRegisters())
            assertEquals(name, Opcode.MOVE_RESULT_OBJECT, start[n + 1].opcode)
            assertEquals(name, listOf(kept), start[n + 1].namedRegisters())
            assertEquals(name, Opcode.IPUT_OBJECT, start[n + 2].opcode)
            assertEquals(name, STORAGE_CACHE_FINAL, start[n + 2].controlRef())
            assertEquals(name, GALLERY_FILE_IN, start[n - 1].controlRef())
            assertEquals(name, kept, start[n - 1].namedRegisters().first())
            assertEquals(name, STORAGE_STORE_NAME, start[n - 2].controlRef())
            assertEquals(name, STORAGE_STORE_PATH, start[n - 3].controlRef())
            assertEquals(name, stockStart.filter { it[0] != Opcode.NOP },
                start.filterIndexed { i, _ -> i != n && i != n + 1 }.map { it.startShape() }.filter { it[0] != Opcode.NOP })

            val edits = context.mediaPaths().controlBody()
            val calls = edits.indices.filter { edits[it].controlRef() == STORAGE_TELEGRAM_FOLDER }
            assertEquals(name, 1, calls.size)
            val j = calls.single()
            val folder = edits[j - 1].namedRegisters().first()
            assertEquals(name, GALLERY_FILE_IN, edits[j - 1].controlRef())
            assertEquals(name, STORAGE_FILES_DIR, edits[j - 4].controlRef())
            // The Android 11 branch's call, ahead of the older Android path's.
            assertEquals(name, j - 4, edits.indexOfFirst { it.controlRef() == STORAGE_FILES_DIR })
            assertEquals(name, Opcode.INVOKE_STATIC_RANGE, edits[j].opcode)
            assertEquals(name, listOf(folder), edits[j].namedRegisters())
            assertEquals(name, Opcode.MOVE_RESULT_OBJECT, edits[j + 1].opcode)
            assertEquals(name, listOf(folder), edits[j + 1].namedRegisters())
            assertEquals(name, Opcode.IPUT_OBJECT, edits[j + 2].opcode)
            assertEquals(name, STORAGE_TELEGRAM_PATH, edits[j + 2].controlRef())
            assertEquals(name, folder, edits[j + 2].namedRegisters().first())

            // Each of Telegram's six folders goes past the extension right after new File(telegramPath, name) (#164).
            val kinds = edits.indices.filter { edits[it].controlRef() == STORAGE_KIND_FOLDER }
            assertEquals(name, 6, kinds.size)
            val folderNames = kinds.map { k ->
                val made = edits[k - 1]
                val (kept, parent, folderName) = made.namedRegisters()
                assertEquals(name, GALLERY_FILE_IN, made.controlRef())
                assertEquals(name, Opcode.INVOKE_STATIC_RANGE, edits[k].opcode)
                assertEquals(name, listOf(kept), edits[k].namedRegisters())
                assertEquals(name, Opcode.MOVE_RESULT_OBJECT, edits[k + 1].opcode)
                assertEquals(name, listOf(kept), edits[k + 1].namedRegisters())
                assertTrue(name, k > j + 2)
                val read = (k - 3..k - 2).single { edits[it].controlRef() == STORAGE_TELEGRAM_PATH }
                assertEquals(name, parent, edits[read].namedRegisters().first())
                assertEquals(name, Opcode.NEW_INSTANCE, edits[read - 1].opcode)
                (k - 2 downTo 0).first { edits[it].opcode == Opcode.CONST_STRING && edits[it].namedRegisters().single() == folderName }
                    .let { edits[it].controlString() }
            }
            assertEquals(name, STORAGE_KIND_NAMES.sorted(), folderNames.map { it.toString() }.sorted())
            // The public Pictures and Movies copies make Telegram Images and Video from another folder, and stay.
            assertTrue(name, stock.count { it[0] == Opcode.INVOKE_DIRECT && it[2] == GALLERY_FILE_IN } > 8)
            val hooked = setOf(j, j + 1) + kinds.flatMap { listOf(it, it + 1) }
            assertEquals(name, stock.filter { it[0] != Opcode.NOP },
                edits.filterIndexed { i, _ -> i !in hooked }.map { it.shape() }.filter { it[0] != Opcode.NOP })
            assertEquals(name, 1L, context.flag("storageKinds"))
            assertEquals(name, 1L, context.flag("storageFolder"))
            assertEquals(name, 1L, context.flag("galleryFolder"))
            assertEquals(name, 1L, context.flag("knownFiles"))
            assertEquals(name, 1L, context.flag("saveDownloads"))
        }
    }

    @Test fun `a changed Android 11 folder keeps Android data and Save downloaded files goes on`() {
        val build = Fixtures.declaredBuilds().first()
        fun BytecodePatchContext.filesDir() = mediaPaths().controlBody().indexOfFirst { it.controlRef() == STORAGE_FILES_DIR }
        val shapes = listOf<Pair<String, (BytecodePatchContext) -> Unit>>(
            // Every files dir call, since the Play build has a second one on the older Android path.
            "Telegram's Android 11 folder changed (0 places)" to { context ->
                val method = context.mediaPaths()
                for (at in method.controlBody().indices.filter { method.getInstruction(it).controlRef() == STORAGE_FILES_DIR }) {
                    val owner = method.getInstruction(at).namedRegisters().first()
                    method.replaceInstruction(at, "invoke-virtual/range {v$owner .. v$owner}, Landroid/content/Context;->getFilesDir()Ljava/io/File;")
                }
            },
            // A jump onto Telegram's iput would skip the hook on that path.
            "ImageLoader.createMediaPaths makes its Android 11 folder differently" to { context ->
                val method = context.mediaPaths()
                val keep = method.getInstruction(context.filesDir() + 4)
                method.addInstructionsWithLabels(0, "goto :hush_keep", ExternalLabel("hush_keep", keep))
            },
            "ImageLoader.createMediaPaths changed" to { context ->
                context.tgMutableClassDefBy(IMAGE_LOADER).methods.removeAll { it.origName == "createMediaPaths" }
            },
        )
        for ((why, change) in shapes) {
            val context = context(build)
            change(context)
            val untouched = context.tgMutableClassDefBy(IMAGE_LOADER).methods.filter { it.origName == "createMediaPaths" }
                .map { m -> m.controlBody().map { it.shape() } }
            val warnings = PatchLogCapture.warnings { saveDownloadsPatch.execute(context) }
            assertEquals(why, 1, warnings.size)
            assertEquals(why, "Save downloaded files: $why. The patch goes on without the storage folder.", warnings.single())
            assertEquals(why, untouched, context.tgMutableClassDefBy(IMAGE_LOADER).methods.filter { it.origName == "createMediaPaths" }
                .map { m -> m.controlBody().map { it.shape() } })
            assertEquals(why, 0L, context.flag("storageFolder"))
            assertEquals(why, 1L, context.flag("galleryFolder"))
            assertEquals(why, 1L, context.flag("saveDownloads"))
            // With Telegram's folder where it was, its paths are left alone too.
            assertEquals(why, 0, context.attachPaths().sumOf { m -> m.controlBody().count { it.controlRef() == STORAGE_OLDER_FILE } })
            assertEquals(why, 0, context.olderLoads())
            // Another account's files don't need the storage folder.
            assertEquals(why, 1, context.attachPath().controlBody().count { it.controlRef() == KNOWN_FILE })
            assertEquals(why, 1L, context.flag("knownFiles"))
        }
    }

    @Test fun `changed folders inside Telegram's own keep every folder moving and the storage folder goes on`() {
        val build = Fixtures.declaredBuilds().first()
        fun BytecodePatchContext.loads(folder: String) = mediaPaths().controlBody().let { body ->
            body.indices.single { body[it].opcode == Opcode.CONST_STRING && body[it].controlString() == folder }
        }
        val shapes = listOf<Pair<String, (BytecodePatchContext) -> Unit>>(
            // Stories made under another name leaves five of the six.
            "Telegram's folders inside its own changed (5 places)" to { context ->
                val at = context.loads("Telegram Stories")
                val register = context.mediaPaths().getInstruction(at).namedRegisters().single()
                context.mediaPaths().replaceInstruction(at, "const-string v$register, \"Telegram Tales\"")
            },
            // A jump onto the instruction after a make would skip that folder's hook.
            "ImageLoader.createMediaPaths makes Telegram's folders differently" to { context ->
                val method = context.mediaPaths()
                val body = method.controlBody()
                val after = (context.loads("Telegram Audio") until body.size).first { body[it].controlRef() == GALLERY_FILE_IN } + 1
                method.addInstructionsWithLabels(0, "goto :hush_after", ExternalLabel("hush_after", method.getInstruction(after)))
            },
        )
        for ((why, change) in shapes) {
            val context = context(build)
            change(context)
            val warnings = PatchLogCapture.warnings { saveDownloadsPatch.execute(context) }
            assertEquals(why, listOf("Save downloaded files: $why. The patch goes on without Folders to keep in shared storage."), warnings)
            assertEquals(why, 0, context.mediaPaths().controlBody().count { it.controlRef() == STORAGE_KIND_FOLDER })
            assertEquals(why, 1, context.mediaPaths().controlBody().count { it.controlRef() == STORAGE_TELEGRAM_FOLDER })
            assertEquals(why, 1L, context.flag("storageFolder"))
            assertEquals(why, 0L, context.flag("storageKinds"))
        }
    }

    @Test fun `a changed download path keeps the moved folder and older files download again`() {
        val build = Fixtures.declaredBuilds().first()
        val shapes = listOf<Pair<String, (BytecodePatchContext) -> Unit>>(
            "Telegram's download path changed (0 places)" to { context ->
                val method = context.attachPath()
                val at = context.resolveOlderFiles().at - 3
                // The object's register, wherever the build puts it among the call's two.
                val call = method.getInstruction(at)
                val attached = call.namedRegisters()[call.call()!!.origParameterTypes.indexOf(TL_OBJECT)]
                method.replaceInstruction(at, "invoke-static/range {v$attached .. v$attached}, $ATTACH_NAME")
            },
            "FileLoader.getPathToAttach changed" to { context ->
                context.tgMutableClassDefBy(FILE_LOADER).methods.removeAll { it.origName == "getPathToAttach" && it.parameterTypes.size >= 4 }
            },
        )
        for ((why, change) in shapes) {
            val context = context(build)
            change(context)
            val untouched = context.attachPaths().map { m -> m.controlBody().map { it.shape() } }
            val warnings = PatchLogCapture.warnings { saveDownloadsPatch.execute(context) }
            assertEquals(why, listOf("Save downloaded files: $why. Files from before the storage folder moved download again.",
                "Save downloaded files: $why. The patch goes on without recognizing files you already have."), warnings)
            assertEquals(why, untouched, context.attachPaths().map { m -> m.controlBody().map { it.shape() } })
            assertEquals(why, 0L, context.flag("knownFiles"))
            assertEquals(why, 1, context.mediaPaths().controlBody().count { it.controlRef() == STORAGE_TELEGRAM_FOLDER })
            // Photos and videos still find theirs.
            assertEquals(why, 1, context.olderLoads())
            assertEquals(why, 1L, context.flag("storageFolder"))
            assertEquals(why, 1L, context.flag("saveDownloads"))
        }
    }

    @Test fun `a changed file loader keeps the moved folder and older photos download again`() {
        val build = Fixtures.declaredBuilds().first()
        val shapes = listOf<Pair<String, (BytecodePatchContext) -> Unit>>(
            "Telegram's file loader changed (0 places)" to { context ->
                val method = context.loadStart()
                val at = context.resolveOlderLoads().at - 2
                val name = method.getInstruction(at).namedRegisters().first()
                method.replaceInstruction(at, "const-string v$name, \"hush\"")
            },
            // Still the one place the download file is set, so the found-file hook goes in.
            "FileLoadOperation.start changed" to { context ->
                val start = context.loadStart()
                val methods = context.tgMutableClassDefBy(LOAD_OPERATION).methods
                methods.remove(start)
                // Its result flipped (the build's start() returns nothing), under the source name so it's still start.
                methods.add(MutableMethod(ImmutableMethod(start.definingClass, "start", start.parameters,
                    if (start.returnType == "V") "Z" else "V", start.accessFlags, null, null, start.implementation)))
            },
        )
        fun BytecodePatchContext.loader() = tgMutableClassDefBy(LOAD_OPERATION).methods.filter { it.origName != "onFinishLoadingFile" }
            .map { m -> m.controlBody().map { it.startShape() } }
        for ((why, change) in shapes) {
            val context = context(build)
            change(context)
            val untouched = context.loader()
            val warnings = PatchLogCapture.warnings { saveDownloadsPatch.execute(context) }
            assertEquals(why, listOf("Save downloaded files: $why. Photos and videos from before the storage folder moved download again."), warnings)
            assertEquals(why, untouched, context.loader())
            val finishing = context.tgMutableClassDefBy(LOAD_OPERATION).methods.single { it.origName == "onFinishLoadingFile" }
            assertEquals(why, 1, finishing.controlBody().count { it.controlRef() == "$SAVE_DOWNLOADS->finishing(ILjava/lang/String;Ljava/io/File;Ljava/io/File;I)V" })
            assertEquals(why, 1, context.mediaPaths().controlBody().count { it.controlRef() == STORAGE_TELEGRAM_FOLDER })
            assertEquals(why, 1, context.attachPath().controlBody().count { it.controlRef() == STORAGE_OLDER_FILE })
            assertEquals(why, 1L, context.flag("storageFolder"))
            assertEquals(why, 1L, context.flag("saveDownloads"))
        }
    }

    @Test fun `a jump onto the path Telegram returns or keeps reaches the extension first`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            // Neither declared build jumps onto these, so one jump is added ahead of each.
            for (plan in listOf(context.resolveOlderFiles(), context.resolveOlderLoads())) {
                val method = plan.method!!
                method.addInstructionsWithLabels(0, "goto/32 :hush_site", ExternalLabel("hush_site", method.getInstruction(plan.at)))
            }
            // The jump doesn't pass the object's copy, so files you already have are left as Telegram shows them.
            assertEquals(listOf("Save downloaded files: Telegram's download path is reached another way. The patch goes on without recognizing files you already have."),
                PatchLogCapture.warnings { saveDownloadsPatch.execute(context) })
            // Plus Messenger keeps its own folder, so nothing older is looked for there.
            val older = if (build.name.startsWith("plus-")) 0 else 1
            for (method in listOf(context.attachPath(), context.loadStart())) {
                val target = method.getInstruction<BuilderOffsetInstruction>(0).target.location.index
                if (older == 1) assertEquals("${build.name}: ${method.name}", STORAGE_OLDER_FILE, method.getInstruction(target).controlRef())
                assertEquals("${build.name}: ${method.name}", older, method.controlBody().count { it.controlRef() == STORAGE_OLDER_FILE })
            }
            assertEquals(build.name, 0, context.attachPath().controlBody().count { it.controlRef() == KNOWN_FILE })
            assertEquals(build.name, 0L, context.flag("knownFiles"))
        }
    }

    @Test fun `files you already have are read by name and size`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { saveDownloadsPatch.execute(context) })
            fun body(method: String) = context.tgMutableClassDefBy(KNOWN_FILES).methods.single { it.origName == method }
                .controlBody().map { it.controlRef() }
            assertTrue(build.name, DOCUMENT_NAME in body("documentName"))
            assertTrue(build.name, "$DOCUMENT->size:J" in body("size"))
            assertTrue(build.name, "$KNOWN_PHOTO_SIZE->size:I" in body("size"))
        }
    }

    @Test fun `a changed known files runtime refuses before anything is edited`() {
        val build = Fixtures.declaredBuilds().first()
        for (method in listOf("knownFile", "documentName", "size")) {
            val why = "$method runtime hook is missing or ambiguous"
            val context = context(build)
            context.tgMutableClassDefBy(KNOWN_FILES).methods.removeAll { it.origName == method }
            val stock = context.attachPath().controlBody().map { it.shape() }
            try {
                saveDownloadsPatch.execute(context)
                fail("$why: the patch went ahead")
            } catch (refused: PatchException) {
                assertTrue("$why: ${refused.message}", refused.message!!.contains(why))
            }
            assertEquals(why, stock, context.attachPath().controlBody().map { it.shape() })
            assertEquals(why, 0L, context.flag("saveDownloads"))
        }
    }

    @Test fun `a changed storage runtime refuses before anything is edited`() {
        val build = Fixtures.declaredBuilds().first()
        val shapes = listOf<Pair<String, (BytecodePatchContext) -> Unit>>(
            // The extension ships with the patch, so a mismatch there is a build bug, not a Telegram change.
            "telegramFolder runtime hook is missing or ambiguous" to { context ->
                context.tgMutableClassDefBy(STORAGE_FOLDER).methods.removeAll { it.origName == "telegramFolder" }
            },
            "olderFile runtime hook is missing or ambiguous" to { context ->
                context.tgMutableClassDefBy(STORAGE_FOLDER).methods.removeAll { it.origName == "olderFile" }
            },
            "SettingsStatus has no boolean method storageFolder()" to { context ->
                context.tgMutableClassDefBy(SETTINGS_STATUS).methods.removeAll { it.origName == "storageFolder" }
            },
        )
        for ((why, change) in shapes) {
            val context = context(build)
            change(context)
            val stock = context.mediaPaths().controlBody().map { it.shape() }
            try {
                saveDownloadsPatch.execute(context)
                fail("$why: the patch went ahead")
            } catch (refused: PatchException) {
                assertTrue("$why: ${refused.message}", refused.message!!.contains(why))
            }
            assertEquals(why, stock, context.mediaPaths().controlBody().map { it.shape() })
            assertEquals(why, 0L, context.flag("saveDownloads"))
        }
    }

    @Test fun `the manifest asks for All files access once`() {
        val added = manifest("<uses-permission android:name=\"android.permission.WRITE_EXTERNAL_STORAGE\" />")
        assertEquals(listOf("android.permission.WRITE_EXTERNAL_STORAGE", STORAGE_MANAGE_PERMISSION), permissions(added))
        // Ahead of the application element, where Android reads permissions.
        val root = added.documentElement
        val order = (0 until root.childNodes.length).map { root.childNodes.item(it) }.filterIsInstance<Element>().map { it.tagName }
        assertTrue(order.toString(), order.lastIndexOf("uses-permission") < order.indexOf("application"))
        assertEquals("false", (added.getElementsByTagName("application").item(0) as Element).getAttribute("android:enabled"))

        val kept = manifest("<uses-permission android:name=\"$STORAGE_MANAGE_PERMISSION\" />")
        assertEquals(listOf(STORAGE_MANAGE_PERMISSION), permissions(kept))
    }

    private fun permissions(document: Document) = document.getElementsByTagName("uses-permission").let { list ->
        (0 until list.length).map { (list.item(it) as Element).getAttribute("android:name") }
    }

    private fun manifest(permissions: String): Document {
        val work = temporary.newFolder()
        val apk = File(work, "input.apk")
        ApkModule().use { module ->
            module.setManifest(AndroidManifestBlock.empty().apply {
                setPackageName("org.telegram.messenger.web")
                setVersionName("13.1.0")
                setVersionCode(72299)
            })
            module.writeApk(apk)
        }
        val config = PatcherConfig(apkFile = apk, temporaryFilesPath = File(work, "patcher"))
        ResourcePatchContext::class.java.getConstructor(PatcherConfig::class.java).newInstance(config).use { context ->
            val manifest = context["AndroidManifest.xml"]
            manifest.parentFile.mkdirs()
            manifest.writeText("<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\" package=\"org.telegram.messenger.web\">" +
                "<uses-sdk android:minSdkVersion=\"28\" android:targetSdkVersion=\"36\" />$permissions<application android:enabled=\"false\" /></manifest>")
            storageFolderManifestPatch.execute(context)
            return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(manifest)
        }
    }
}

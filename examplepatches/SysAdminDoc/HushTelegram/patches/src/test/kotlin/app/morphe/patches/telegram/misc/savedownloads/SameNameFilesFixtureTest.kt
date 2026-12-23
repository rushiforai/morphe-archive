/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.savedownloads

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegram.misc.downloadspeed.LOAD_OPERATION
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** FileLoadOperation.start's own check for a downloaded file, where a document takes another's file of the same name and size. */
class SameNameFilesFixtureTest {
    private val hosts = setOf(IMAGE_LOADER, FILE_LOADER, MESSAGE_OBJECT, TL_MESSAGE, DOCUMENT, DIALOG_OBJECT, MESSAGES_CONTROLLER,
        MESSAGES_STORAGE, GALLERY_MEDIA_CONTROLLER, ANDROID_UTILITIES, LOAD_OPERATION)
    private val exists = "Ljava/io/File;->exists()Z"

    private fun context(build: File): BytecodePatchContext =
        PatchContexts.of(ExtensionDex.classes() + FixtureDex.classes(build, hosts + downloadHosts(build)).values)

    private fun Instruction.shape() = listOf(opcode, namedRegisters(), controlRef())

    private fun BytecodePatchContext.flag(name: String) = (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }
        .controlBody().first() as WideLiteralInstruction).wideLiteral

    private fun BytecodePatchContext.stub(name: String) =
        tgMutableClassDefBy(SAME_NAME_FILES).methods.single { it.origName == name }.controlBody()

    private fun BytecodePatchContext.calls() = tgMutableClassDefBy(LOAD_OPERATION).methods.sumOf { m ->
        m.controlBody().count { it.controlRef() == SAME_NAME_EXISTS }
    }

    @Test fun `the check for a downloaded file also gets the operation, and nothing after it moves`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val plan = context.resolveSameNameFiles()
            assertEquals("$name: nothing missing", null, plan.missing)
            val method = plan.method!!
            val stock = method.controlBody().map { it.shape() }
            assertEquals(name, exists, stock[plan.at][2])
            // The other two exists() in there are on files Telegram is about to delete or read, and it keeps neither answer.
            assertTrue(name, stock.count { it[2] == exists } > 1)

            assertEquals(emptyList<String>(), PatchLogCapture.warnings { saveDownloadsPatch.execute(context) })

            val body = method.controlBody()
            // The storage folder's own two instructions sit above it, where that hook goes in.
            val at = body.indices.single { body[it].controlRef() == SAME_NAME_EXISTS }
            val older = body.indices.filter { body[it].controlRef() == STORAGE_OLDER_FILE }
            assertEquals(name, if (name.startsWith("plus-")) 0 else 1, older.size)
            assertTrue(name, older.all { it < at })
            assertEquals(name, plan.at + 2 * older.size, at)
            assertEquals(name, Opcode.INVOKE_STATIC, body[at].opcode)
            assertEquals(name, listOf(plan.file, plan.operation), body[at].namedRegisters())
            assertEquals(name, Opcode.MOVE_RESULT, body[at + 1].opcode)
            // Telegram keeps the answer in the operation and then branches on it.
            assertEquals(name, Opcode.IPUT_BOOLEAN, body[at + 2].opcode)
            assertEquals(name, listOf(body[at + 1].namedRegisters().single(), plan.operation), body[at + 2].namedRegisters())
            assertEquals(name, Opcode.IF_EQZ, body[at + 3].opcode)
            assertEquals(name, stock[plan.at + 1], body[at + 1].shape())
            assertEquals(name, stock.drop(plan.at + 1).filter { it[0] != Opcode.NOP }, body.drop(at + 1).map { it.shape() }.filter { it[0] != Opcode.NOP })
            assertEquals(name, 1, context.calls())
            assertEquals(name, 1L, context.flag("sameNameFiles"))
            assertEquals(name, 1L, context.flag("saveDownloads"))
        }
    }

    @Test fun `the stubs read the download and ask the account's own list`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { saveDownloadsPatch.execute(context) })
            fun refs(stub: String) = context.stub(stub).mapNotNull { it.controlRef() }
            assertEquals(name, listOf(LOAD_OPERATION, LOAD_ACCOUNT), refs("account"))
            assertEquals(name, listOf(LOAD_OPERATION, "$LOAD_OPERATION->pathSaveData:Lorg/telegram/messenger/FilePathDatabase\$PathData;",
                "$LOAD_OPERATION->ungzip:Z", "$LOAD_OPERATION->totalBytesCount:J"), refs("expected"))
            assertEquals(name, listOf(LOAD_OPERATION, STORAGE_CACHE_FINAL), refs("keepAs"))
            assertEquals(name, listOf("$FILE_LOADER->getInstance(I)$FILE_LOADER", "$FILE_LOADER->filePathDatabase:$PATH_DATABASE",
                "$PATH_DATABASE->ensureQueueExist()V", "$PATH_DATABASE->dispatchQueue:$PATH_QUEUE"), refs("queue"))
            assertEquals(name, 1, refs("post").count { it.startsWith("$PATH_QUEUE->postRunnable(Ljava/lang/Runnable;)") })
            val recorded = refs("recorded")
            for (wanted in listOf("$FILE_LOADER->filePathDatabase:$PATH_DATABASE", "$PATH_DATABASE->ensureDatabaseCreated()V",
                "$PATH_DATABASE->database:$PATH_SQLITE", "$PATH_CURSOR->next()Z", "$PATH_CURSOR->dispose()V")) {
                assertTrue("$name: $wanted in $recorded", wanted in recorded)
            }
            assertEquals(name, listOf(PATH_OWNER_QUERY), context.stub("recorded").mapNotNull { it.controlString() })
            // Each member the stubs name is one this build has, not a source name it left behind.
            for (stub in listOf("account", "expected", "keepAs", "queue", "post", "recorded")) {
                for (instruction in context.stub(stub)) {
                    val reference = (instruction as? ReferenceInstruction)?.reference?.toString() ?: continue
                    assertTrue("$name: $reference", !reference.startsWith("Lorg/telegram/messenger/File") && !reference.startsWith("Lorg/telegram/messenger/Dispatch"))
                }
            }
        }
    }

    @Test fun `a changed check or list leaves the download alone and says so`() {
        val build = Fixtures.declaredBuilds().first()
        val shapes = listOf<Pair<String, (BytecodePatchContext) -> Unit>>(
            "Telegram's check for a downloaded file changed (0 places)" to { context ->
                val plan = context.resolveSameNameFiles()
                val answer = plan.method!!.getInstruction(plan.at + 1).namedRegisters().single()
                plan.method.replaceInstruction(plan.at + 1, "const/4 v$answer, 0x0")
            },
            "Telegram checks another file than the one it keeps" to { context ->
                val plan = context.resolveSameNameFiles()
                plan.method!!.replaceInstruction(plan.at - 1, "iget-object v${plan.file}, v${plan.operation}, $STORAGE_CACHE_FINAL")
            },
            "Telegram's list of saved files changed" to { context ->
                for (method in context.tgMutableClassDefBy(PATH_DATABASE).methods) {
                    val at = method.controlBody().indexOfFirst { it.controlString()?.startsWith("CREATE TABLE paths(") == true }
                    if (at < 0) continue
                    val into = method.getInstruction(at).namedRegisters().single()
                    method.replaceInstruction(at, "const-string v$into, \"CREATE TABLE paths(file_id INTEGER);\"")
                }
            },
        )
        for ((why, change) in shapes) {
            val context = context(build)
            change(context)
            val warnings = PatchLogCapture.warnings { saveDownloadsPatch.execute(context) }
            // Dropping the write above also moves the older photos' place, which has its own warning.
            assertTrue("$why: $warnings", "Save downloaded files: $why. Two files with the same name and size keep sharing one." in warnings)
            assertEquals(why, 0, context.calls())
            assertEquals(why, 0L, context.flag("sameNameFiles"))
            assertTrue(why, context.stub("queue").none { it.controlRef() != null })
            assertEquals(why, 1L, context.flag("knownFiles"))
            assertEquals(why, 1L, context.flag("saveDownloads"))
        }
    }

    @Test fun `a changed runtime refuses before anything is edited`() {
        val build = Fixtures.declaredBuilds().first()
        for (method in listOf("exists", "account", "expected", "keepAs", "queue", "post", "recorded")) {
            val why = "$method runtime hook is missing or ambiguous"
            val context = context(build)
            context.tgMutableClassDefBy(SAME_NAME_FILES).methods.removeAll { it.origName == method }
            try {
                saveDownloadsPatch.execute(context)
                fail("$why: the patch went ahead")
            } catch (refused: PatchException) {
                assertTrue("$why: ${refused.message}", refused.message!!.contains(why))
            }
            assertEquals(why, 0, context.calls())
            assertEquals(why, 0L, context.flag("saveDownloads"))
        }
    }
}

/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.savedownloads

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.downloadspeed.LOAD_OPERATION
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Plus Messenger's own storage folder rows (#125, #7): Use external main folder, Use Telegram data
 * path and Move files now in Plus Settings > Shared Media. Plus hides them, the settings search
 * entries for them, its count of files to move, and the preference behind the first, wherever its
 * build check says this is the Play build, which it says for every APK whose version code ends in 0,
 * the one APKMirror carries included. The switch answers that check as "no" at those places only.
 */
class PlusStorageRowsFixtureTest {
    private val hosts = setOf(IMAGE_LOADER, FILE_LOADER, MESSAGE_OBJECT, TL_MESSAGE, DOCUMENT, DIALOG_OBJECT, MESSAGES_CONTROLLER,
        MESSAGES_STORAGE, GALLERY_MEDIA_CONTROLLER, ANDROID_UTILITIES, LOAD_OPERATION)

    /** Plus's settings screen, its settings search and its settings store: every class naming the rows or the preference. */
    private fun plusClasses(build: File): List<ClassDef> = FixtureDex.classesWhere(build, { true }) { method ->
        method.implementation?.instructions?.any { instruction ->
            when (val reference = (instruction as? ReferenceInstruction)?.reference) {
                is StringReference -> reference.string == "useExternalStorage" || reference.string == "useExternalStorageRow"
                is FieldReference -> reference.name == "useExternalStorageRow"
                else -> false
            }
        } == true
    }

    private fun context(build: File, plus: List<ClassDef>): BytecodePatchContext {
        val host = FixtureDex.classes(build, hosts + downloadHosts(build))
        assertTrue("${build.name}: Telegram's download and folder classes", host.keys.containsAll(hosts))
        val named = host.values.map { it.type }.toSet()
        return PatchContexts.of(ExtensionDex.classes() + host.values + plus.filter { it.type !in named })
    }

    private fun BytecodePatchContext.flag(name: String) = (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }
        .controlBody().first() as WideLiteralInstruction).wideLiteral

    private fun Instruction.shape() = listOf(opcode, namedRegisters(), controlRef())

    private fun BytecodePatchContext.bodies(types: Set<String>) = types.associateWith { type ->
        tgMutableClassDefBy(type).methods.associate { m -> m.key() to m.controlBody().filter { it.opcode != Opcode.NOP }.map { it.shape() } }
    }

    private fun Method.key() = "$name${parameterTypes.map { it.toString() }}$returnType"

    /** The body without the hook's call and the move-result after it, payload nops left out on both sides. */
    private fun Method.unhooked(): List<List<Any?>> {
        val body = controlBody()
        val hook = body.indices.filter { body[it].controlRef() == STORAGE_PLUS_ROWS }.flatMap { listOf(it, it + 1) }.toSet()
        return body.filterIndexed { at, it -> at !in hook && it.opcode != Opcode.NOP }.map { it.shape() }
    }

    private fun gateCalls(method: Method) = method.controlBody().withIndex().filter { (at, it) ->
        val call = it.call()
        it.opcode == Opcode.INVOKE_STATIC && call != null && call.parameterTypes.isEmpty() && call.returnType == "Z" &&
            method.controlBody().getOrNull(at + 1)?.opcode == Opcode.MOVE_RESULT
    }

    @Test fun `Plus's storage rows answer to the switch and the Telegram builds have none`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val plus = plusClasses(build)
            val context = context(build, plus)
            if (!name.startsWith("plus-")) {
                assertEquals("$name: Telegram has no such rows", emptyList<String>(), plus.map { it.type })
                assertNull(name, context.resolvePlusStorageRows())
                assertEquals(emptyList<String>(), PatchLogCapture.warnings { saveDownloadsPatch.execute(context) })
                assertEquals(name, 0L, context.flag("plusStorageRows"))
                continue
            }
            val plan = context.resolvePlusStorageRows()
            assertNotNull(name, plan)
            assertEquals(name, null, plan!!.missing)
            // Three rows on the screen, two search entries, the count of files to move, and the startup reset.
            assertEquals(name, 7, plan.sites.size)
            val types = plus.map { it.type }.toSet()
            val stock = context.bodies(types)
            val gate = plan.gate
            assertNotNull(name, gate)

            assertEquals(emptyList<String>(), PatchLogCapture.warnings { saveDownloadsPatch.execute(context) })
            assertEquals(name, 1L, context.flag("plusStorageRows"))
            assertEquals(name, 1L, context.flag("saveDownloads"))
            var hooked = 0
            for (type in types) for (method in context.tgMutableClassDefBy(type).methods) {
                val body = method.controlBody()
                for (at in body.indices.filter { body[it].controlRef() == STORAGE_PLUS_ROWS }) {
                    hooked++
                    val answer = body[at - 1].namedRegisters().single()
                    assertEquals("$name ${method.name}", Opcode.MOVE_RESULT, body[at - 1].opcode)
                    assertEquals("$name ${method.name}", gate, body[at - 2].call().toString())
                    assertEquals("$name ${method.name}", Opcode.INVOKE_STATIC_RANGE, body[at].opcode)
                    assertEquals("$name ${method.name}", listOf(answer), body[at].namedRegisters())
                    assertEquals("$name ${method.name}", Opcode.MOVE_RESULT, body[at + 1].opcode)
                    assertEquals("$name ${method.name}", listOf(answer), body[at + 1].namedRegisters())
                    assertTrue("$name ${method.name}", body[at + 2].opcode == Opcode.IF_NEZ || body[at + 2].opcode == Opcode.IF_EQZ)
                    assertEquals("$name ${method.name}", listOf(answer), body[at + 2].namedRegisters())
                }
                // Everything else in the method is as Plus wrote it.
                assertEquals("$name $type ${method.key()}", stock.getValue(type).getValue(method.key()), method.unhooked())
            }
            assertEquals(name, 7, hooked)
            // The same check stays as it was everywhere else: update channel, ads, Disable restrictions and the rest.
            val left = types.sumOf { type ->
                context.tgMutableClassDefBy(type).methods.sumOf { m -> gateCalls(m).count { (_, it) -> it.call().toString() == gate } }
            }
            assertTrue("$name: other readers of the build check are left alone ($left)", left > 7)
        }
    }

    @Test fun `a changed Plus settings screen keeps the rows hidden and the patch goes on`() {
        val build = Fixtures.declaredBuilds().firstOrNull { it.name.startsWith("plus-") } ?: return
        val shapes = listOf<Pair<String, (BytecodePatchContext, List<ClassDef>) -> Unit>>(
            "Plus's storage rows changed (0 places)" to { context, plus ->
                val screen = plus.single { cls -> cls.fields.any { it.name == "useExternalStorageRow" } }
                context.tgMutableClassDefBy(screen.type).methods.removeAll { m ->
                    m.controlBody().any { (it as? ReferenceInstruction)?.reference.let { r -> r is FieldReference && r.name == "migrateFilesRow" } &&
                        it.opcode == Opcode.IPUT }
                }
            },
            "Plus's storage folder check at startup changed (0 places)" to { context, plus ->
                for (cls in plus) context.tgMutableClassDefBy(cls.type).methods.removeAll { m ->
                    m.controlBody().any { it.controlRef() == STORAGE_MANAGER_CHECK } &&
                        m.controlBody().any { (it as? ReferenceInstruction)?.reference.let { r -> r is StringReference && r.string == "useExternalStorage" } }
                }
            },
        )
        for ((why, change) in shapes) {
            val plus = plusClasses(build)
            val context = context(build, plus)
            change(context, plus)
            val types = plus.map { it.type }.toSet()
            val before = context.bodies(types)
            val warnings = PatchLogCapture.warnings { saveDownloadsPatch.execute(context) }
            assertEquals(why, listOf("Save downloaded files: $why. Plus's own storage folder rows stay hidden."), warnings)
            assertEquals(why, before, context.bodies(types))
            assertEquals(why, 0L, context.flag("plusStorageRows"))
            assertEquals(why, 1L, context.flag("saveDownloads"))
        }
    }
}

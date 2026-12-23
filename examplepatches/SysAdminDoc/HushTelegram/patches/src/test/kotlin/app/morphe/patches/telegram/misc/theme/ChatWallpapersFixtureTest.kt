/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.theme

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.origRef
import app.morphe.util.names.replaceInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Ignore wallpapers others set: the three answers of Telegram's lookup on every build, and a lookup that changed. */
class ChatWallpapersFixtureTest {
    private fun context(build: File): BytecodePatchContext =
        PatchContexts.of(ExtensionDex.classes() + FixtureDex.classes(build, setOf(THEME_CONTROLLER)).values.map(ImmutableClassDef::of))

    private fun shapes(body: List<Instruction>) = body.map { listOf(it.opcode, it.namedRegisters(), it.origRef()) }

    @Test fun `each answer goes through the extension and Telegram's lookup stays as it was`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val site = context(build).resolveChatWallpapers()
            val stock = ImmutableMethod.of(site.method)
            val before = stock.controlBody()
            site.rehearse()
            assertEquals("$name: a rehearsal leaves it alone", shapes(before), shapes(site.method.controlBody()))
            site.apply()
            val after = site.method.controlBody()
            assertEquals("$name: registers", stock.implementation!!.registerCount, site.method.implementation!!.registerCount)

            val added = mutableSetOf<Int>()
            for ((field, hook) in listOf(PERSON_WALLPAPER to PERSON_HOOK, GROUP_WALLPAPER to GROUP_HOOK)) {
                val at = after.indices.single { after[it].controlRef() == field }
                val (into, from) = after[at].namedRegisters()
                assertEquals("$name $field", listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.CHECK_CAST, Opcode.RETURN_OBJECT),
                    after.subList(at + 1, at + 5).map { it.opcode })
                assertEquals("$name $field", hook, after[at + 1].controlRef())
                // The profile comes first, since only it says who picked the wallpaper.
                assertEquals("$name $field: handed over", if (hook == PERSON_HOOK) listOf(from, into) else listOf(into), after[at + 1].namedRegisters())
                assertEquals("$name $field: the answer is what's returned", List(3) { listOf(into) }, after.subList(at + 2, at + 5).map { it.namedRegisters() })
                added += at + 1..at + 3
            }
            val copy = after.indices.single { after[it].controlRef() == SAVED_HOOK }
            assertEquals("$name: the saved copy's text", listOf(Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.IF_EQZ),
                after.subList(copy - 1, copy + 3).map { it.opcode })
            assertEquals("$name: in one register", 1, after.subList(copy - 1, copy + 3).map { it.namedRegisters() }.distinct().size)
            // No copy is Telegram's own way to no wallpaper.
            val none = ControlFlow.of(site.method).normal[copy + 2].single { it != copy + 3 }
            assertEquals("$name: no copy answers none", Opcode.RETURN_OBJECT, after[none].opcode)
            added += listOf(copy, copy + 1)
            assertEquals("$name: Telegram's code as it was", shapes(before), shapes(after.filterIndexed { i, _ -> i !in added }))
        }
    }

    @Test fun `a lookup that changed is refused before anything is written`() {
        for (build in Fixtures.declaredBuilds()) {
            for ((field, why) in listOf(PERSON_WALLPAPER to "a person's wallpaper isn't answered right after it's read any more",
                    GROUP_WALLPAPER to "a group's wallpaper isn't answered right after it's read any more")) {
                val context = context(build)
                val method = context.resolveChatWallpapers().method
                val at = method.controlBody().indexOfFirst { it.controlRef() == field }
                method.replaceInstruction(at + 1, "nop")
                val changed = shapes(method.controlBody())
                val refused = assertThrows(PatchException::class.java) { context.resolveChatWallpapers() }
                assertEquals(build.name, why, refused.message)
                assertEquals("${build.name}: untouched", changed, shapes(method.controlBody()))
            }
            val context = context(build)
            val method = context.resolveChatWallpapers().method
            val read = method.controlBody().indexOfFirst { it.controlRef()?.startsWith("Landroid/content/SharedPreferences;->getString") == true }
            assertTrue(build.name, read > 0)
            method.replaceInstruction(read + 1, "nop")
            assertEquals(build.name, "the saved copy of a chat's wallpaper isn't read any more",
                assertThrows(PatchException::class.java) { context.resolveChatWallpapers() }.message)
        }
    }
}

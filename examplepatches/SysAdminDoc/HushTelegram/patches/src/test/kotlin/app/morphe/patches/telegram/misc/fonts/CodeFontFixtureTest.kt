/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.fonts

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.origRef
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.lang.ref.SoftReference

/**
 * Code in messages on the real builds. Every class that reads the phone's monospace face is here,
 * so the reads that must stay Telegram's (a style's own getter, and Plus comparing against it when
 * it collects a message's formatting) are checked along with the ones that draw.
 */
class CodeFontFixtureTest {
    @Test fun `code is drawn in the picked face and nothing that tells code apart changes`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val before = snapshot(build, context)
            val getters = before.values.filter { it.returnType == FACE && it.parameterTypes.isEmpty() && it.reads() }
            assertEquals("$name: one style names the face", 1, getters.size)
            val getter = getters.single().toString()
            assertEquals(name, emptyList<String>(), PatchLogCapture.warnings { useSystemFontPatch.execute(context) })
            assertEquals("$name: the build says it has it", 1L, flag(context, "codeFont"))

            val hooked = mutableSetOf<String>()
            for ((key, now) in snapshot(build, context)) {
                val old = before.getValue(key)
                val body = now.controlBody()
                val hooks = body.indices.filter { body[it].controlRef() == HOOK }
                if (hooks.isEmpty()) {
                    // The font loaders take the switch's own hook. Everything else is as Telegram wrote it.
                    if (body.none { it.controlRef()?.startsWith("$SYSTEM_FONT->") == true }) {
                        assertEquals("$name: $key", old.controlBody().map { it.operand() }, body.map { it.operand() })
                    }
                    continue
                }
                hooked += key
                for (at in hooks) {
                    val face = body[at].namedRegisters().single()
                    val source = body[at - 1]
                    assertEquals("$name: $key hands on the face it has", listOf(face), source.namedRegisters())
                    assertTrue("$name: $key hooks a monospace read or the style's answer",
                        source.controlRef() == PHONE_MONOSPACE ||
                            source.opcode == Opcode.MOVE_RESULT_OBJECT && body[at - 2].controlRef() == getter)
                    assertEquals("$name: $key", Opcode.MOVE_RESULT_OBJECT, body[at + 1].opcode)
                    assertEquals("$name: $key takes the answer in its place", listOf(face), body[at + 1].namedRegisters())
                }
                val without = body.filterIndexed { i, _ -> hooks.none { i == it || i == it + 1 } }
                assertEquals("$name: $key is otherwise the same", old.controlBody().stock(), without.stock())
            }

            val spans = before.filter { (_, m) -> m.reads() && m.superclass(build) in SPANS }.keys
            val run = before.filter { (_, m) -> m.controlBody().any { it.controlRef() == getter } && m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("Landroid/text/TextPaint;") }.keys
            val shared = before.filter { (_, m) -> m.reads() && m.returnType == "V" && m.parameterTypes.isEmpty() &&
                m.controlBody().count { it.controlRef() == PAINT_SET_FACE } >= 3 }.keys
            assertTrue("$name: text spans draw code", spans.size >= 4)
            assertEquals("$name: one styled run", 1, run.size)
            assertEquals("$name: one set of shared paints", 1, shared.size)
            assertEquals("$name: every place code is drawn, and no other", spans + run + shared, hooked)
            assertTrue("$name: the style still says it's monospace", getters.single().toString() !in hooked)
        }
    }

    @Test fun `a build that draws code another way goes on without the choice`() {
        for (build in Fixtures.declaredBuilds()) {
            val changes: List<Pair<String, (BytecodePatchContext) -> Unit>> = listOf(
                "no hook in the runtime" to { c ->
                    c.tgMutableClassDefBy(SYSTEM_FONT).methods.removeAll { it.origName == "monospace" } },
                "the style names another face" to { c ->
                    val getter = snapshot(build, c).values.single { it.returnType == FACE && it.parameterTypes.isEmpty() && it.reads() }
                    val method = c.tgMutableClassDefBy(getter.definingClass).methods.single { it.toString() == getter.toString() }
                    val read = method.controlBody().indexOfFirst { it.controlRef() == PHONE_MONOSPACE }
                    method.replaceInstruction(read, "sget-object v${method.controlBody()[read].namedRegisters().single()}, $FACE->SERIF:$FACE") },
            )
            for ((what, change) in changes) {
                val name = "${build.name}: $what"
                val context = context(build)
                change(context)
                val warnings = PatchLogCapture.warnings { useSystemFontPatch.execute(context) }
                assertEquals("$name: $warnings", 1, warnings.size)
                assertTrue("$name: $warnings", "The patch goes on without the Code font choice." in warnings.single())
                assertTrue("$name: no hook", snapshot(build, context).values.none { m -> m.controlBody().any { it.controlRef() == HOOK } })
                assertEquals("$name: the choice stays off", 0L, flag(context, "codeFont"))
                assertEquals("$name: the switch stays on", 1L, flag(context, "useSystemFont"))
            }
        }
    }

    // The emoji classes let Use system emoji resolve too, outside the snapshot of what code changes.
    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() + hosts(build) + emojiClassDefs(build))

    private fun snapshot(build: File, c: BytecodePatchContext): Map<String, Method> = hosts(build)
        .flatMap { c.tgMutableClassDefBy(it.type).methods }.associate { it.toString() to ImmutableMethod.of(it) }

    private fun flag(c: BytecodePatchContext, name: String) = (c.tgMutableClassDefBy(SETTINGS_STATUS).methods
        .single { it.origName == name }.controlBody().first() as WideLiteralInstruction).wideLiteral

    private fun Method.reads() = controlBody().any { it.controlRef() == PHONE_MONOSPACE }
    private fun Method.superclass(build: File) = hosts(build).single { it.type == definingClass }.superclass

    // A hook can push a branch past a plain goto's reach, and payload padding moves with it.
    private fun List<Instruction>.stock() = filter { it.opcode != Opcode.NOP }.map { it.operand() }
    private fun Instruction.operand() = listOf(if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode,
        namedRegisters(), origRef(), (this as? WideLiteralInstruction)?.wideLiteral)

    private fun hosts(build: File): List<ClassDef> {
        val identity = FixtureDex.inputIdentity(build)
        return HOSTS[identity]?.get() ?: load(build).also {
            if (HOSTS.size >= 2) HOSTS.clear()
            HOSTS[identity] = SoftReference(it)
        }
    }

    /** AndroidUtilities and the font loaders the switch needs, and every class that reads the monospace face. */
    private fun load(build: File): List<ClassDef> {
        val named = FixtureDex.classesWhere(build, { true }) { method ->
            method.controlBody().any { it.controlString()?.startsWith("fonts/") == true || it.controlRef() == PHONE_MONOSPACE } }
        val utilities = FixtureDex.classes(build, setOf(ANDROID_UTILITIES)).values
        return (named + utilities).associateBy { it.type }.values.map(ImmutableClassDef::of)
    }

    companion object {
        private const val FACE = "Landroid/graphics/Typeface;"
        private const val HOOK = "$SYSTEM_FONT->monospace($FACE)$FACE"
        private val SPANS = setOf("Landroid/text/style/MetricAffectingSpan;", "Landroid/text/style/CharacterStyle;")
        private val HOSTS = mutableMapOf<String, SoftReference<List<ClassDef>>>()
        @AfterClass @JvmStatic fun releaseFixtures() { HOSTS.clear() }
    }
}

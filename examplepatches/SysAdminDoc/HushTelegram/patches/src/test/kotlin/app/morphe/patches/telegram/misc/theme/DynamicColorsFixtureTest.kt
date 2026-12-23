/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.theme

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.PlusPending
import app.morphe.hostsOf
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.stateDigest
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.origRef
import app.morphe.util.names.origType
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Telegram's theme class, the list of its color names, and the runtime. */
@PlusPending
class DynamicColorsFixtureTest {
    @Test fun `the finished colors, every lookup and the classic background go through the runtime`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val site = context.resolveDynamicColors()
            val stockRefresh = ImmutableMethod.of(site.refresh)
            val stockLookup = ImmutableMethod.of(site.lookup)
            val stockWallpaper = ImmutableMethod.of(site.wallpaper)
            val hooked = setOf(key(site.refresh), key(site.lookup), key(site.wallpaper))
            val untouched = hostState(build, context, hooked)
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { dynamicColorsPatch.execute(context) })
            assertEquals("$name: every other method", untouched, hostState(build, context, hooked))

            // The copy goes to the extension with the theme's asset name, right before Telegram puts it to use.
            val at = site.publish
            val refresh = site.refresh.controlBody()
            assertStockAround("$name: refresh", stockRefresh, site.refresh, at, 3)
            assertEquals(listOf(Opcode.SGET_OBJECT, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC, Opcode.SPUT_OBJECT),
                refresh.subList(at, at + 4).map { it.opcode })
            val asset = refresh[at].namedRegisters().single()
            assertTrue("$name: a local of its own", asset != site.set)
            assertEquals(listOf(asset, asset), refresh[at + 1].namedRegisters())
            assertEquals("$DYNAMIC_COLORS->recolor(Landroid/util/SparseIntArray;Ljava/lang/String;)V", refresh[at + 2].controlRef())
            assertEquals("$name: the copy, then the name", listOf(site.set, asset), refresh[at + 2].namedRegisters())
            assertEquals("$name: the copy goes to use", listOf(site.set), refresh[at + 3].namedRegisters())
            // The theme read is the one whose accent the refresh applies, and the name is the one Telegram writes for its own themes.
            val applied = stockRefresh.controlBody().first { it.opcode == Opcode.SGET_OBJECT && it.controlField()!!.type != SPARSE_INT_ARRAY }
            assertEquals(applied.controlRef(), refresh[at].controlRef())
            val named = theme(build).methods.flatMap { m ->
                val body = m.controlBody()
                body.indices.filter { body[it].controlString() == "night.attheme" }.mapNotNull { i ->
                    body.subList(i, minOf(body.size, i + 4)).firstOrNull { it.opcode == Opcode.IPUT_OBJECT }?.controlRef()
                }
            }.distinct()
            assertEquals("$name: the field Telegram names Night's asset in", listOf(refresh[at + 1].controlRef()), named)

            // The lookup asks first, and 0 goes on to Telegram's own first instruction.
            val lookup = site.lookup.controlBody()
            assertStockAround("$name: lookup", stockLookup, site.lookup, 0, 4)
            assertEquals(listOf(Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN), lookup.take(4).map { it.opcode })
            assertEquals("$DYNAMIC_COLORS->color(Landroid/util/SparseIntArray;I)I", lookup[0].controlRef())
            val first = stockLookup.implementation!!.registerCount - 3
            assertEquals("$name: the set and the key", listOf(first, first + 1), lookup[0].namedRegisters())
            assertEquals(1, lookup.subList(1, 4).flatMap { it.namedRegisters() }.distinct().size)
            assertEquals(4, (lookup[2] as BuilderOffsetInstruction).target.location.index)

            // Each green goes through the extension in the register the drawable is handed it in.
            val wallpaper = site.wallpaper.controlBody()
            assertStockAround("$name: wallpaper", stockWallpaper, site.wallpaper, site.drawn, 8)
            assertEquals(4, site.greens.size)
            for ((i, green) in site.greens.withIndex()) {
                val call = wallpaper[site.drawn + 2 * i]
                assertEquals("$DYNAMIC_COLORS->wallpaper(I)I", call.controlRef())
                assertEquals(listOf(green), call.namedRegisters())
                assertEquals(Opcode.MOVE_RESULT, wallpaper[site.drawn + 2 * i + 1].opcode)
                assertEquals(listOf(green), wallpaper[site.drawn + 2 * i + 1].namedRegisters())
            }

            // The stubs reach Telegram's list, its lookup without the "is it the theme's own" answer, and the refresh.
            fun stub(named: String) = context.tgMutableClassDefBy(DYNAMIC_COLORS).methods.single { it.origName == named }.controlBody()
            assertEquals(key(site.names), stub("colorNames")[0].controlRef())
            val asked = stub("telegramColor")
            assertEquals(key(site.lookup), asked[1].controlRef())
            assertEquals(0L, (asked[0] as WideLiteralInstruction).wideLiteral)
            assertEquals("$name: the set, the key, then null", asked[0].namedRegisters().single(), asked[1].namedRegisters()[2])
            assertEquals(key(site.refresh), stub("refresh")[1].controlRef())
            val status = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "dynamicColors" }.controlBody()
            assertEquals(1L, (status.first() as WideLiteralInstruction).wideLiteral)
        }
    }

    /** A key the runtime spells differently from Telegram would quietly do nothing. */
    @Test fun `Telegram's list has every key the runtime names`() {
        val runtime = ExtensionDex.classes().single { it.origType == PALETTE_COLORS }.methods.single { it.origName == "<clinit>" }
            .controlBody().mapNotNull { it.controlString() }.toSet()
        assertTrue("$runtime", runtime.size > 30 && "chat_outPollWrongAnswer" in runtime && "windowBackgroundWhite" in runtime)
        for (build in Fixtures.declaredBuilds()) {
            val list = context(build).resolveDynamicColors().names.controlBody().mapNotNull { it.controlString() }.toSet()
            assertTrue("${build.name}: ${list.size} keys", list.size > 700)
            assertEquals(build.name, emptyList<String>(), runtime.filter { start -> list.none { it.startsWith(start) } })
            assertTrue(build.name, listOf("featuredStickers_addButton", "chat_outBubble", "chat_messageTextOut", "chat_messageLinkOut", "chat_wallpaper").all { it in list })
        }
    }

    @Test fun `a changed theme class or runtime refuses before any method changes`() {
        val mutations: List<Pair<String, (BytecodePatchContext, DynamicColorsSite) -> Unit>> = listOf(
            "copy replaced before it's used" to { _, s -> s.refresh.replaceInstruction(s.publish - 1, "const/4 v${s.set}, 0x0") },
            "copy never put to use" to { _, s -> s.refresh.replaceInstruction(s.publish, "nop") },
            "lookup no longer public" to { _, s -> s.lookup.accessFlags = private(s.lookup) },
            "color list no longer public" to { c, s ->
                val list = c.tgMutableClassDefBy(s.names.definingClass).methods.single { it.toString() == s.names.toString() }
                list.accessFlags = private(list)
            },
            "a green changed" to { _, s ->
                val at = s.wallpaper.controlBody().indexOfFirst { (it as? WideLiteralInstruction)?.wideLiteral?.toInt() == CLASSIC_WALLPAPER[1] }
                s.wallpaper.replaceInstruction(at, "const v${s.greens[1]}, -0x1")
            },
            "missing build flag" to { c, _ -> c.tgMutableClassDefBy(SETTINGS_STATUS).methods.removeAll { it.origName == "dynamicColors" } },
            "missing recolor hook" to { c, _ -> c.tgMutableClassDefBy(DYNAMIC_COLORS).methods.removeAll { it.origName == "recolor" } },
            "missing stub" to { c, _ -> c.tgMutableClassDefBy(DYNAMIC_COLORS).methods.removeAll { it.origName == "telegramColor" } },
        )
        for (build in Fixtures.declaredBuilds()) for ((case, change) in mutations) {
            val c = context(build)
            change(c, c.resolveDynamicColors())
            val before = completeState(build, c)
            assertThrows("${build.name}: $case", PatchException::class.java) { dynamicColorsPatch.execute(c) }
            assertEquals("${build.name}: $case preserves every method and build fact", before, completeState(build, c))
        }
    }

    /** [size] instructions went in at [at], nothing else changed, and the only way to them is the one that led to [at]. */
    private fun assertStockAround(what: String, stock: Method, patched: Method, at: Int, size: Int) {
        val before = stock.controlBody()
        val after = patched.controlBody()
        assertEquals("$what: register count", stock.implementation!!.registerCount, patched.implementation!!.registerCount)
        assertEquals("$what: length", before.size + size, after.size)
        assertEquals("$what: stock code", before.map { it.operand() }, (after.take(at) + after.drop(at + size)).map { it.operand() })
        val a = ControlFlow.of(stock)
        val b = ControlFlow.of(patched)
        fun moved(i: Int) = if (i < at) i else i + size
        for (i in before.indices) {
            // Falling into the hook is the one path that changes.
            val expected = a.normal[i].map { if (it == at && i == at - 1) at else moved(it) }
            assertEquals("$what: path from $i", expected, b.normal[moved(i)])
            assertEquals("$what: handlers of $i", a.exceptional[i].map(::moved), b.exceptional[moved(i)])
        }
    }

    private fun private(method: Method) = method.accessFlags and AccessFlags.PUBLIC.value.inv() or AccessFlags.PRIVATE.value

    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() + hosts(build))
    private fun theme(build: File) = hosts(build).first { cls -> cls.methods.any { m -> m.controlBody().any { it.controlString() == "WLS=" } } }

    private fun completeState(build: File, c: BytecodePatchContext) =
        (hosts(build).map { it.type } + listOf(DYNAMIC_COLORS, SETTINGS_STATUS)).associateWith { type ->
            c.tgMutableClassDefBy(type).methods.map { key(it) to stateDigest(it.state()) }
        }

    private fun hostState(build: File, c: BytecodePatchContext, except: Set<String>) = hosts(build)
        .flatMap { c.tgMutableClassDefBy(it.type).methods }.filter { key(it) !in except }.associate { key(it) to stateDigest(it.state()) }

    /** The class that reads theme files, which holds the colors in use, and the one that names every color key. */
    private fun hosts(build: File): List<ClassDef> = HOSTS.hostsOf(FixtureDex.inputIdentity(build)) {
        FixtureDex.classesWhere(build, { true }) { method ->
            val strings = method.controlBody().mapNotNull { it.controlString() }
            "WLS=" in strings && method.returnType == SPARSE_INT_ARRAY || "featuredStickers_addButton" in strings && "chat_outBubble" in strings
        }
    }

    private fun Method.state(): List<Any?> = listOf(accessFlags, implementation?.registerCount, controlBody().map { it.operand() })
    private fun Instruction.operand() = listOf(opcode, namedRegisters(), origRef(), (this as? WideLiteralInstruction)?.wideLiteral)
    private fun key(m: Method) = "${m.definingClass}->${m.name}(${m.parameterTypes.joinToString("")})${m.returnType}"

    companion object {
        private const val PALETTE_COLORS = "Lapp/hushtelegram/extension/telegram/misc/PaletteColors;"
        private val HOSTS = KeptClasses<String, ClassDef>()
        @AfterClass @JvmStatic fun releaseFixtures() { HOSTS.kept.clear() }
    }
}

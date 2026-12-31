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
import app.morphe.patches.telegram.misc.extension.liveAcrossInjection
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.util.namedRegisters
import app.morphe.util.names.TelegramNames
import app.morphe.util.names.origName
import app.morphe.util.names.origRef
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.refusedByVerifier
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.lang.ref.SoftReference

/**
 * Use system emoji on the real builds: the one task that unpacks Telegram's emoji pictures hands
 * each one to the switch before it's kept, with the emoji it shows, and nothing else in the emoji
 * classes changes.
 */
class SystemEmojiFixtureTest {
    @Test fun `each unpacked emoji picture goes through the switch before it is kept`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val before = snapshot(build, context)
            assertEquals(name, emptyList<String>(), PatchLogCapture.warnings { useSystemFontPatch.execute(context) })
            assertEquals("$name: the build says it has it", 1L, flag(context, "systemEmoji"))
            assertEquals("$name: the font switch is there too", 1L, flag(context, "useSystemFont"))

            val hooked = mutableListOf<String>()
            for ((key, now) in snapshot(build, context)) {
                val old = before.getValue(key)
                val body = now.controlBody()
                val hook = body.indexOfFirst { it.controlRef() == HOOK }
                if (hook < 0) {
                    assertEquals("$name: $key is as Telegram wrote it", old.controlBody().stock(), body.stock())
                    continue
                }
                hooked += key
                val stock = old.controlBody()
                val call = stock.indexOfFirst { it.controlRef() == GET_EMOJI }
                val (page, index) = stock[call].namedRegisters().drop(1)
                val picture = stock[call + 1].namedRegisters().single()
                val store = stock.indexOfFirst { it.opcode == Opcode.SGET_OBJECT && it.controlRef() == EMOJI_PICTURES }

                val start = hook - 5
                val code = body[start].namedRegisters().single()
                assertEquals("$name: reads the emoji table", EMOJI_CODES, body[start].controlRef())
                assertEquals("$name: at the page", listOf(Opcode.AGET_OBJECT, listOf(code, code, page)), body[start + 1].shape())
                assertEquals("$name: and the place", listOf(Opcode.AGET_OBJECT, listOf(code, code, index)), body[start + 2].shape())
                assertEquals("$name: as the keyboard shows it", FIX_EMOJI, body[start + 3].controlRef())
                assertEquals(name, listOf(Opcode.MOVE_RESULT_OBJECT, listOf(code)), body[start + 4].shape())
                assertEquals("$name: hands the emoji and the picture", listOf(code, picture), body[hook].namedRegisters())
                assertEquals("$name: keeps the answer", listOf(Opcode.MOVE_RESULT_OBJECT, listOf(picture)), body[hook + 1].shape())
                assertEquals("$name: right before the store", EMOJI_PICTURES, body[hook + 2].controlRef())
                assertEquals("$name: past the null check", listOf(Opcode.IF_EQZ, listOf(picture)), body[start - 1].shape())
                assertFalse("$name: borrows a register nothing reads", code in old.liveAcrossInjection(store) || code in setOf(page, index, picture))
                assertEquals("$name: $key is otherwise the same", stock.stock(),
                    body.filterIndexed { i, _ -> i !in start..hook + 1 }.stock())
                assertEquals("$name: the verifier's answer", context.refusals(old), context.refusals(now))
            }
            assertEquals("$name: one loader", 1, hooked.size)
        }
    }

    @Test fun `a build that keeps its emoji pictures another way goes on without the switch`() {
        for (build in Fixtures.declaredBuilds()) {
            val changes: List<Pair<String, (BytecodePatchContext) -> Unit>> = listOf(
                "no hook in the runtime" to { c ->
                    c.tgMutableClassDefBy(SYSTEM_EMOJI).methods.removeAll { it.origName == "image" } },
                "the picture is kept somewhere other than where it came from" to { c ->
                    val loader = emojiClassDefs(build).flatMap { c.tgMutableClassDefBy(it.type).methods }
                        .single { m -> m.controlBody().any { it.controlRef() == GET_EMOJI } }
                    val body = loader.controlBody()
                    val page = body.single { it.controlRef() == GET_EMOJI }.namedRegisters()[1]
                    val put = body.indexOfFirst { it.opcode == Opcode.APUT_OBJECT }
                    val (picture, row) = body[put].namedRegisters()
                    loader.replaceInstruction(put, "aput-object v$picture, v$row, v$page") },
            )
            for ((what, change) in changes) {
                val name = "${build.name}: $what"
                val context = context(build)
                change(context)
                val before = snapshot(build, context).mapValues { (_, m) -> m.controlBody().stock() }
                val warnings = PatchLogCapture.warnings { useSystemFontPatch.execute(context) }
                assertEquals("$name: $warnings", 1, warnings.size)
                assertTrue("$name: $warnings", "The patch goes on without Use system emoji." in warnings.single())
                assertEquals("$name: the emoji classes are untouched", before,
                    snapshot(build, context).mapValues { (_, m) -> m.controlBody().stock() })
                assertEquals("$name: the switch stays off", 0L, flag(context, "systemEmoji"))
                assertEquals("$name: the font switch stays on", 1L, flag(context, "useSystemFont"))
            }
        }
    }

    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() + fontHosts(build) + emojiClassDefs(build))

    private fun snapshot(build: File, c: BytecodePatchContext): Map<String, Method> = emojiClassDefs(build)
        .flatMap { c.tgMutableClassDefBy(it.type).methods }.associate { it.toString() to ImmutableMethod.of(it) }

    private fun flag(c: BytecodePatchContext, name: String) = (c.tgMutableClassDefBy(SETTINGS_STATUS).methods
        .single { it.origName == name }.controlBody().first() as WideLiteralInstruction).wideLiteral

    private fun BytecodePatchContext.refusals(method: Method) = refusedByVerifier(method, { tgClassDefByOrNull(it)?.superclass },
        { type -> tgClassDefByOrNull(type)?.let { AccessFlags.INTERFACE.isSet(it.accessFlags) } }).size

    private fun Instruction.shape() = listOf(opcode, namedRegisters())

    // A hook can push a branch past a plain goto's reach, and payload padding moves with it.
    private fun List<Instruction>.stock() = filter { it.opcode != Opcode.NOP }.map { it.operand() }
    private fun Instruction.operand() = listOf(if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode,
        namedRegisters(), origRef(), (this as? WideLiteralInstruction)?.wideLiteral)

    private fun fontHosts(build: File): List<ClassDef> {
        val identity = FixtureDex.inputIdentity(build)
        return FONT_HOSTS[identity]?.get() ?: FixtureDex.classesWhere(build, { true }) { method ->
            method.controlBody().any { it.controlString()?.startsWith("fonts/") == true || it.controlRef() == PHONE_MONOSPACE }
        }.plus(FixtureDex.classes(build, setOf(ANDROID_UTILITIES)).values).associateBy { it.type }.values
            .map(ImmutableClassDef::of).also {
                if (FONT_HOSTS.size >= 2) FONT_HOSTS.clear()
                FONT_HOSTS[identity] = SoftReference(it)
            }
    }

    companion object {
        private const val HOOK = "$SYSTEM_EMOJI->image(Ljava/lang/String;Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;"
        private val FONT_HOSTS = mutableMapOf<String, SoftReference<List<ClassDef>>>()
        @AfterClass @JvmStatic fun releaseFixtures() {
            FONT_HOSTS.clear()
            EMOJI_CLASSES.clear()
        }
    }
}

private val EMOJI_CLASSES = mutableMapOf<String, SoftReference<List<ClassDef>>>()

/**
 * Emoji, EmojiData, EmojiPack and its holder, and the task that unpacks the pictures: what Use
 * system emoji needs, so every test that runs the font patch carries them. Only the dex files that
 * call EmojiPack.getEmoji are read for the task.
 */
internal fun emojiClassDefs(build: File): List<ClassDef> {
    val identity = FixtureDex.inputIdentity(build)
    EMOJI_CLASSES[identity]?.get()?.let { return it }
    val loaders = FixtureDex.classesWhere(build, { dex ->
        val call = TelegramNames.forDex(dex).reference(GET_EMOJI)
        dex.methodSection.any { it.toString() == call }
    }) { method -> method.controlBody().any { it.controlRef() == GET_EMOJI } }
    val owners = FixtureDex.classes(build, setOf(EMOJI, EMOJI_DATA, EMOJI_PACK, EMOJI_PACK_HOLDER)).values
    return (loaders + owners).associateBy { it.type }.values.map(ImmutableClassDef::of).also {
        if (EMOJI_CLASSES.size >= 2) EMOJI_CLASSES.clear()
        EMOJI_CLASSES[identity] = SoftReference(it)
    }
}

private const val EMOJI_PACK_HOLDER = "Lorg/telegram/messenger/EmojiPack\$Holder;"

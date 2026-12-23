/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.messagemenu

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.patches.telegram.misc.blocked.MESSAGE_OBJECT
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

private val HOSTS = KeptClasses<String, ClassDef>()

/** Read as text (#124): the stubs that tell a voice message or round video apart, and the message row that makes room for the text, or a clean refusal. */
class VoiceTextFixtureTest {
    companion object {
        @AfterClass @JvmStatic fun letGo() = HOSTS.kept.clear()
    }

    private fun hosts(build: File) = HOSTS.getOrPut(build.name) { MessageMenuFixtureTest().hosts(build) }
    private fun Instruction.shape() = listOf(opcode, namedRegisters(), controlRef())

    @Test fun `the stubs ask Telegram's own voice and round video checks, view-once first, and the build flag goes on`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            assertEquals(name, emptyList<String>(), PatchLogCapture.warnings { messageMenuPatch.execute(context) })
            val body = { owner: String, stub: String -> context.tgMutableClassDefBy(owner).methods.single { it.origName == stub }.controlBody() }
            assertEquals("$name: view-once voice and round first, then voice, then round video",
                listOf("$MESSAGE_OBJECT->isVoiceOnce()Z", "$MESSAGE_OBJECT->isRoundOnce()Z", "$MESSAGE_OBJECT->isVoice()Z", "$MESSAGE_OBJECT->isRoundVideo()Z"),
                body(VOICE_TEXT, "kind").mapNotNull { it.controlRef() }.filter { it.startsWith("$MESSAGE_OBJECT->") })
            assertEquals("$name: the answers it can give", listOf(2, 1, 0),
                body(VOICE_TEXT, "kind").filter { it.opcode == Opcode.CONST_4 }.map { (it as NarrowLiteralInstruction).narrowLiteral })
            assertEquals(name, listOf("$MESSAGE_OBJECT->getDocument()Lorg/telegram/tgnet/TLRPC\$Document;", "Lorg/telegram/tgnet/TLRPC\$Document;->id:J"),
                body(VOICE_TEXT, "sound").mapNotNull { it.controlRef() }.filter { "->" in it })
            assertEquals("Lorg/telegram/messenger/R\$drawable;->msg_text_outlined:I", body(VOICE_TEXT, "icon").mapNotNull { it.controlRef() }.first())
            for ((stub, getter) in listOf("message" to "getMessageObject", "left" to "getBackgroundDrawableLeft", "right" to "getBackgroundDrawableRight", "outgoing" to "isOutOwner")) {
                assertTrue("$name: $stub", body(VOICE_TEXT_BUBBLE, stub).mapNotNull { it.controlRef() }.single { "->" in it }.contains("->$getter()"))
            }
            for (flag in listOf("readAsText", "messageMenuRepeat")) {
                val status = body(SETTINGS_STATUS, flag)
                assertEquals("$name: $flag", 1L, (status.first() as WideLiteralInstruction).wideLiteral)
            }
        }
    }

    @Test fun `the row asks for its height before it works out its empty space, on every way there, and draws the text first`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val cell = context.chatMessageRow(context.resolveMessageMenu().chat).type
            val method = { n: String -> context.tgMutableClassDefBy(cell).methods.single { it.origName == n && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == if (n == "onMeasure") listOf("I", "I") else listOf("Landroid/graphics/Canvas;") } }
            val measure: Method = ImmutableMethod.of(method("onMeasure"))
            val draw: Method = ImmutableMethod.of(method("onDraw"))
            assertEquals(name, emptyList<String>(), PatchLogCapture.warnings { messageMenuPatch.execute(context) })

            val before = measure.controlBody()
            val after = method("onMeasure").controlBody()
            val at = after.indexOfFirst { it.controlRef() == VOICE_TEXT_MEASURED }
            assertTrue("$name: the row asks", at > 0)
            // Everything but the two new instructions is as it was, in the same registers.
            assertEquals(name, before.map { it.shape() }, (after.subList(0, at) + after.subList(at + 2, after.size)).map { it.shape() })
            val space = after[at + 2]
            assertEquals("$name: the empty space comes next", Opcode.SUB_INT, space.opcode)
            val (_, height, natural) = space.namedRegisters()
            val taken = after.last { it.controlRef()?.endsWith("->setMeasuredDimension(II)V") == true }.namedRegisters()
            val width = after.subList(at, after.size).single { it.controlRef() == "Landroid/view/View\$MeasureSpec;->getSize(I)I" }.namedRegisters().single()
            assertEquals("$name: the row, its own height, the height it takes and its width", listOf(taken[0], natural, height, width), after[at].namedRegisters())
            assertEquals("$name: the answer is the height it takes", listOf(height), after[at + 1].namedRegisters())
            assertEquals("$name: and the one it sets", height, taken[2])
            val old = ControlFlow.of(measure).normal
            val new = ControlFlow.of(method("onMeasure")).normal
            val into = old.indices.filter { at in old[it] }
            assertTrue("$name: both ways to the height join there", into.size == 2)
            assertEquals("$name: every one of them reaches the hook", into, new.indices.filter { at in new[it] })
            assertEquals("$name: and none gets past it", listOf(at + 1), new.indices.filter { at + 2 in new[it] })

            val drawn = method("onDraw").controlBody()
            assertEquals(name, VOICE_TEXT_DRAW, drawn.first().controlRef())
            val top = draw.implementation!!.registerCount
            assertEquals("$name: the row and its canvas", listOf(top - 2, top - 1), drawn.first().namedRegisters())
            assertEquals(name, draw.controlBody().map { it.shape() }, drawn.drop(1).map { it.shape() })
        }
    }

    @Test fun `a build without the round video check or the row's height leaves Read as text out and the menu goes on`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val stock = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val message = stock.tgMutableClassDefBy(MESSAGE_OBJECT)
            val round = message.methods.single { it.origName == "isRoundVideo" && it.parameterTypes.isEmpty() }
            val chat = stock.resolveMessageMenu().chat
            val cell = stock.chatMessageRow(chat).type
            val broken = mapOf(
                "the round video check" to hosts(build).map { if (it.type == message.type) it.with { methods -> methods.filter { m -> m.name != round.name || m.parameterTypes.isNotEmpty() || m.returnType != "Z" } } else it },
                "the row's height" to hosts(build).map { if (it.type == cell) it.with { methods -> methods.filter { m -> m.name != "onMeasure" } } else it },
            )
            for ((what, classes) in broken) {
                val context = PatchContexts.of(ExtensionDex.classes() + classes)
                val warnings = PatchLogCapture.warnings { messageMenuPatch.execute(context) }
                assertEquals("$name without $what: $warnings", 1, warnings.size)
                assertTrue(warnings.single(), "goes on without Read as text" in warnings.single())
                val status = { flag: String -> (context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == flag }.controlBody().first() as? WideLiteralInstruction)?.wideLiteral }
                assertTrue("$name: the build flag stays off", status("readAsText") != 1L)
                assertEquals(1L, status("messageMenuRepeat"))
                assertTrue("$name: nothing went into the row", context.tgMutableClassDefBy(cell).methods.flatMap { it.controlBody() }
                    .none { it.controlRef() == VOICE_TEXT_MEASURED || it.controlRef() == VOICE_TEXT_DRAW })
            }
        }
    }

    /** This class with other methods, still read through its build's name table. */
    private fun ClassDef.with(change: (List<Method>) -> List<Method>): ClassDef {
        val copy = ImmutableClassDef(type, accessFlags, superclass, interfaces, sourceFile, annotations, fields, change(methods.toList()))
        return if (this is FixtureDex.FixtureClassDef) FixtureDex.FixtureClassDef(versionCode, copy) else copy
    }
}

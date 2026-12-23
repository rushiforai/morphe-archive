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
import app.morphe.hostsOf
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.names.origName
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import java.io.File
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private const val BAR = "Lorg/telegram/ui/Components/ChatActivityEnterView;"
private const val STYLED = ")Ljava/lang/CharSequence;"

/** Combine into my message box: a message's formatting and the message box's way of showing it, or a clean refusal. */
class MessageCombineFixtureTest {
    private fun hosts(build: File): List<ClassDef> = HOSTS.hostsOf(build.name) { MessageMenuFixtureTest().hosts(build) }

    private fun BytecodePatchContext.flag(name: String) =
        (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }.controlBody().first() as? WideLiteralInstruction)?.wideLiteral

    private fun BytecodePatchContext.stub(type: String, name: String) =
        tgMutableClassDefBy(type).methods.single { it.origName == name }.controlBody()

    @Test fun `the text goes through the formatting Telegram opens a message for editing with`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val plan = context.resolveMessageMenu().chat.let { context.resolveMessageCombine(it) }
            assertEquals(name, null, plan.missing)
            assertEquals(name, emptyList<String>(), PatchLogCapture.warnings { messageMenuPatch.execute(context) })

            val styled = context.stub(MESSAGE_COMBINE, "styled")
            assertEquals("$name: the chat's own box, then its size, then Telegram's method",
                listOf(context.stub(ASSISTANT, "boxText")[1].controlRef(), COMBINE_EDITOR, "Landroid/widget/TextView;->getPaint()Landroid/text/TextPaint;",
                    "Landroid/graphics/Paint;->getFontMetricsInt()Landroid/graphics/Paint\$FontMetricsInt;", plan.styles),
                styled.drop(1).mapNotNull { it.controlRef() })
            assertTrue("$name: ${plan.styles}", plan.styles.startsWith("$BAR->") && plan.styles.endsWith(STYLED))
            // It's the method that knows every kind of formatting a message can have.
            val made = context.tgMutableClassDefBy(BAR).methods.single { "$BAR->${it.name}(${it.parameterTypes.joinToString("")}$STYLED" == plan.styles }
            val kinds = made.controlBody().filter { it.opcode == Opcode.INSTANCE_OF }.mapNotNull { it.controlRef()?.substringAfter("TL_messageEntity", "") }
            assertTrue("$name: $kinds", kinds.containsAll(listOf("Bold;", "Italic;", "Code;", "Pre;", "TextUrl;", "Spoiler;", "CustomEmoji;", "Blockquote;")))

            assertEquals("$name: the message's own formatting", COMBINE_ENTITIES,
                context.stub(MESSAGE_COMBINE, "entities").mapNotNull { it.controlRef() }.last())
            assertTrue("$name: the button has Telegram's icon",
                (context.stub(MESSAGE_COMBINE, "icon").first() as WideLiteralInstruction).wideLiteral ushr 24 == 0x7fL)
            assertEquals(name, 1L, context.flag("messageCombine"))
        }
    }

    @Test fun `without that method the button is left out and the rest of the message menu goes on`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build).map { if (it.origType == BAR) withoutStyles(it) else it })
            val warnings = PatchLogCapture.warnings { messageMenuPatch.execute(context) }
            assertEquals("$name: $warnings", 1, warnings.count { "goes on without Combine into my message box" in it })
            assertTrue("$name: the build flag stays off", context.flag("messageCombine") != 1L)
            assertEquals("$name: Ask assistant doesn't need it", 1L, context.flag("assistant"))
            for (stub in listOf("entities", "styled", "icon")) {
                assertTrue("$name: $stub stays empty", context.stub(MESSAGE_COMBINE, stub).none { it.controlRef()?.contains("telegram/") == true })
            }
        }
    }

    private fun withoutStyles(owner: ClassDef): ClassDef {
        val copy = ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile, owner.annotations, owner.fields,
            owner.methods.filterNot { it.returnType == "Ljava/lang/CharSequence;" && it.parameterTypes.size == 3 && it.parameterTypes.any { p -> p.toString().endsWith("FontMetricsInt;") } })
        return if (owner is FixtureDex.FixtureClassDef) FixtureDex.FixtureClassDef(owner.versionCode, copy) else copy
    }

    companion object {
        private val HOSTS = KeptClasses<String, ClassDef>()

        @JvmStatic @AfterClass fun forget() {
            HOSTS.kept.clear()
        }
    }
}

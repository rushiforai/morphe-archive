/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.translate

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
import app.morphe.patches.telegram.misc.messagemenu.messageBoxStyles
import app.morphe.patches.telegram.misc.paste.MESSAGE_BOX
import app.morphe.patches.telegram.misc.paste.MESSAGE_BOX_MADE
import app.morphe.patches.telegram.misc.paste.messageBarHosts
import app.morphe.patches.telegram.misc.paste.messageBoxHosts
import app.morphe.patches.telegram.misc.paste.pasteHosts
import app.morphe.patches.telegram.misc.paste.plainPasteEditors
import app.morphe.patches.telegram.misc.paste.resolveMessageBox
import app.morphe.util.names.origName
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

private const val MEDIA_DATA = "Lorg/telegram/messenger/MediaDataController;"
private const val CONFIG = "Lorg/telegram/messenger/UserConfig;"
private const val GET_ENTITIES = "$MEDIA_DATA->getEntities([Ljava/lang/CharSequence;ZZ)Ljava/util/ArrayList;"
private val TYPED_HOSTS = KeptClasses<String, ClassDef>()

/** The message box, the bar it sits in and what reads its formatting: what Translate what I type needs. */
internal fun typedTextHosts(build: File): List<ClassDef> = TYPED_HOSTS.hostsOf(build.path) {
    (messageBoxHosts(build) + pasteHosts(build) + messageBarHosts(build) + FixtureDex.classes(build, setOf(MEDIA_DATA, CONFIG)).values)
        .distinctBy { it.type }
}

/** Translate what I type in the message box's text menu, or a build that goes on without it. */
class TranslateTypedFixtureTest {
    private fun BytecodePatchContext.flag(name: String) =
        (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }.controlBody().first() as? WideLiteralInstruction)?.wideLiteral

    private fun BytecodePatchContext.refs(type: String, name: String) =
        tgMutableClassDefBy(type).methods.single { it.origName == name }.controlBody().mapNotNull { it.controlRef() }

    @Test fun `the box is handed over once however many patches ask and its formatting goes both ways`() {
        for (build in Fixtures.declaredBuilds()) for (pasteFirst in listOf(true, false)) {
            val name = "${build.name} (${if (pasteFirst) "after" else "before"} Use normal paste)"
            val context = PatchContexts.of(ExtensionDex.classes() + typedTextHosts(build))
            val editor = context.plainPasteEditors().second.definingClass
            val steps = listOf({ context.resolveMessageBox(editor).insert(context) }, { context.resolveTranslateTyped().insert(context) })
            for (step in if (pasteFirst) steps else steps.reversed()) step()
            val made = context.tgMutableClassDefBy(editor).methods.filter { it.origName == "<init>" }.flatMap { it.controlBody() }
            assertEquals("$name: one call", 1, made.count { it.controlRef() == MESSAGE_BOX_MADE })

            assertEquals("$name: the account in front, and who that is", listOf("$CONFIG->selectedAccount:I", "$CONFIG->getInstance(I)$CONFIG",
                "$CONFIG->getClientUserId()J"), context.refs(TRANSLATE_TYPED, "user"))
            assertEquals("$name: the way Telegram reads it to send", listOf("$MEDIA_DATA->getInstance(I)$MEDIA_DATA", GET_ENTITIES),
                context.refs(TRANSLATE_TYPED, "entities"))
            assertEquals("$name: the way Telegram shows it", context.messageBoxStyles().signature, context.refs(TRANSLATE_TYPED, "styled").last())
            assertTrue("$name: which chat", context.refs(MESSAGE_BOX, "barDialog").size > 1)
        }
    }

    @Test fun `without a way to read the formatting only this switch is left out`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val hosts = OutsideTranslateFixtureTest().hosts(build).map { if (it.origType == MEDIA_DATA) withoutEntities(it) else it }
            val context = PatchContexts.of(ExtensionDex.classes() + hosts)
            val warnings = PatchLogCapture.warnings { outsideTranslatePatch.execute(context) }
            assertEquals("$name: $warnings", 1, warnings.size)
            assertTrue("$name: $warnings", warnings.single().contains("Translate what I type is left out"))
            assertTrue("$name: the switch isn't offered", context.flag("translateTyped") != 1L)
            assertEquals("$name: the rest is", 1L, context.flag("outsideTranslate"))
            assertTrue("$name: the box is Telegram's own", hosts.filter { it.type == context.plainPasteEditors().second.definingClass }
                .flatMap { context.tgMutableClassDefBy(it.type).methods }.none { m -> m.controlBody().any { it.controlRef() == MESSAGE_BOX_MADE } })
        }
    }

    private fun withoutEntities(owner: ClassDef): ClassDef {
        val copy = ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile, owner.annotations, owner.fields,
            owner.methods.filterNot { it.origName == "getEntities" })
        return if (owner is FixtureDex.FixtureClassDef) FixtureDex.FixtureClassDef(owner.versionCode, copy) else copy
    }
}

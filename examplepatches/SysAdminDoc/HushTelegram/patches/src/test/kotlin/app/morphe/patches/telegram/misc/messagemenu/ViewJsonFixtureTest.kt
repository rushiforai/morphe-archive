/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.messagemenu

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.names.origName
import app.morphe.util.names.origParameterTypes
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** View JSON (#144): the stubs that read a message's TL message and a profile's stored objects, or a clean refusal. */
class ViewJsonFixtureTest {
    private fun hosts(build: File): List<ClassDef> = MessageMenuFixtureTest().hosts(build)

    private fun BytecodePatchContext.flag(name: String) =
        (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }.controlBody().first() as? WideLiteralInstruction)?.wideLiteral

    private fun BytecodePatchContext.stub(name: String) =
        tgMutableClassDefBy(VIEW_JSON).methods.single { it.origName == name }.controlBody()

    @Test fun `each stub reads Telegram's own object and the build flag goes on`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            assertEquals("$name: ${context.resolveViewJson().missing}", null, context.resolveViewJson().missing)
            assertEquals("$name", emptyList<String>(), PatchLogCapture.warnings { messageMenuPatch.execute(context) })

            val owner = context.stub("owner")
            assertEquals("$name: the owner stub reads messageOwner", listOf(Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.RETURN_OBJECT),
                owner.map { it.opcode })
            assertEquals("$name", VJ_OWNER, owner[1].controlRef())
            for ((stub, call) in listOf("user" to VJ_GET_USER, "userFull" to VJ_GET_USER_FULL, "chat" to VJ_GET_CHAT, "chatFull" to VJ_GET_CHAT_FULL)) {
                val refs = context.stub(stub).mapNotNull { it.controlRef() }
                assertEquals("$name: $stub gets the account's controller first",
                    "Lorg/telegram/messenger/MessagesController;->getInstance(I)Lorg/telegram/messenger/MessagesController;", refs.first())
                assertEquals("$name: $stub asks the controller", call, refs.last())
                val boxed = call == VJ_GET_USER || call == VJ_GET_CHAT
                assertEquals("$name: $stub boxes the id only for the Long getters", boxed, "Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;" in refs)
            }
            assertEquals("$name: viewJson", 1L, context.flag("viewJson"))
            assertEquals("$name: messageMenuRepeat", 1L, context.flag("messageMenuRepeat"))
        }
    }

    @Test fun `a build without the full user getter leaves View JSON out and the message menu goes on`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build).map { cls ->
                if (cls.methods.any { it.isUserFullGetter() }) withoutUserFull(cls) else cls
            })
            val missing = context.resolveViewJson().missing
            assertTrue("$name: $missing", missing != null && "getUserFull" in missing)
            val warnings = PatchLogCapture.warnings { messageMenuPatch.execute(context) }
            // Ask assistant about unread messages reads the user's no-saving marks through the same getter.
            assertEquals("$name: $warnings", listOf("goes on without View JSON", "goes on without Ask assistant about unread messages"),
                warnings.map { it.substringAfter("The patch ").removeSuffix(".") })
            assertTrue("$name: $warnings", warnings.all { "getUserFull" in it })
            assertTrue("$name: the build flag stays off", context.flag("viewJson") != 1L)
            assertTrue("$name: the unread flag stays off", context.flag("assistantUnread") != 1L)
            assertEquals("$name: the menu's own flag", 1L, context.flag("messageMenuRepeat"))
            assertTrue("$name: the stub stays empty", context.stub("userFull").none { it.controlRef() == VJ_GET_USER_FULL })
        }
    }

    private fun Method.isUserFullGetter() = origName == "getUserFull" && origParameterTypes == listOf("J")

    /** [owner] without getUserFull, still read through its build's name table. */
    private fun withoutUserFull(owner: ClassDef): ClassDef {
        val copy = ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile, owner.annotations,
            owner.fields, owner.methods.filter { !it.isUserFullGetter() })
        return if (owner is FixtureDex.FixtureClassDef) FixtureDex.FixtureClassDef(owner.versionCode, copy) else copy
    }
}

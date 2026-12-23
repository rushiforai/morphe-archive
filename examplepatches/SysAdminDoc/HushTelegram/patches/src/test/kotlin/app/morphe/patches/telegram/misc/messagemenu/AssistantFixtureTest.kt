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
import app.morphe.patches.telegram.misc.blocked.SERVER_CALL_HOSTS
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.names.origName
import app.morphe.util.names.origString
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import java.io.File
import org.junit.AfterClass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private const val BOX = "Lorg/telegram/ui/Components/ChatActivityEnterView;"

/** The chat screen's own subclass of the message box, which its field is typed as. */
internal fun assistantHosts(build: File, base: List<ClassDef>): List<ClassDef> {
    val have = base.map { it.type }.toSet()
    val fields = base.flatMap { it.fields }.map { it.type }.toSet() - have
    val boxes = mutableSetOf<String>()
    return FixtureDex.classesWhere(build, { dex ->
        dex.classes.filter { it.type in fields && it.superclass == BOX }.mapTo(boxes) { it.type }
        true
    }) { it.definingClass in boxes }.distinctBy { it.type }.map(ImmutableClassDef::of)
}

private const val HISTORY = "Lorg/telegram/tgnet/TLRPC\$TL_messages_getHistory;"

/** What Ask assistant about unread messages is checked against, so every test that runs the message menu needs these. */
internal fun assistantUnreadHosts(build: File, base: List<ClassDef>): List<ClassDef> {
    val have = base.map { it.origType }.toSet()
    val needed = SERVER_CALL_HOSTS + "Lorg/telegram/messenger/support/LongSparseIntArray;" +
        listOf("TL_messages_getHistory", "messages_Messages", "Message", "MessageMedia", "Dialog", "Chat", "User", "UserFull", "TL_users_getFullUser",
            "TL_users_userFull").map { "Lorg/telegram/tgnet/TLRPC\$$it;" }
    return FixtureDex.classes(build, needed - have).values.map(ImmutableClassDef::of)
}

/** Ask assistant (#133): the stubs that read and fill the chat's own message box, or a clean refusal. */
class AssistantFixtureTest {
    private fun hosts(build: File): List<ClassDef> = HOSTS.hostsOf(build.name) { MessageMenuFixtureTest().hosts(build) }

    private fun BytecodePatchContext.flag(name: String) =
        (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }.controlBody().first() as? WideLiteralInstruction)?.wideLiteral

    private fun BytecodePatchContext.stub(name: String) =
        tgMutableClassDefBy(ASSISTANT).methods.single { it.origName == name }.controlBody()

    @Test fun `the stubs read and fill the chat's one message box and the build flag goes on`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build))
            val chat = context.resolveMessageMenu().chat
            assertEquals(name, null, context.resolveAssistant(chat).missing)
            assertEquals(name, emptyList<String>(), PatchLogCapture.warnings { messageMenuPatch.execute(context) })

            val screen = context.tgMutableClassDefBy(chat)
            val read = context.stub("boxText")
            val fill = context.stub("fillBox")
            for ((stub, body) in listOf("boxText" to read, "fillBox" to fill)) {
                assertEquals("$name: $stub reads the box and checks it's there before the call",
                    listOf(Opcode.CHECK_CAST, Opcode.IGET_OBJECT, Opcode.IF_EQZ, Opcode.INVOKE_VIRTUAL), body.take(4).map { it.opcode })
                assertEquals("$name: $stub casts to the menu's chat screen", screen.origType, body[0].controlRef())
                assertEquals("$name: $stub's field is one of the chat screen's", 1,
                    screen.fields.count { it.origString() == body[1].controlRef() })
            }
            assertEquals("$name: both use the same box", read[1].controlRef(), fill[1].controlRef())
            assertEquals(name, AS_GET_TEXT, read[3].controlRef())
            assertEquals(name, AS_SET_TEXT, fill[3].controlRef())
            assertEquals("$name: nothing in the box stub sends", listOf(AS_SET_TEXT), fill.drop(2).mapNotNull { it.controlRef() })
            assertTrue("$name: the row has Telegram's icon", (context.stub("icon").first() as WideLiteralInstruction).wideLiteral ushr 24 == 0x7fL)
            assertEquals(name, 1L, context.flag("assistant"))
            assertEquals(name, 1L, context.flag("assistantUnread"))
            assertEquals(name, 1L, context.flag("messageMenuRepeat"))
        }
    }

    @Test fun `a message box that can't be filled leaves Ask assistant out and the message menu goes on`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build).map { cls ->
                if (cls.origType == BOX) withoutFill(cls) else cls
            })
            refused(context, name)
        }
    }

    @Test fun `a chat screen with a second message box leaves Ask assistant out rather than picking one`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val chat = PatchContexts.of(ExtensionDex.classes() + hosts(build)).resolveMessageMenu().chat
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build).map { cls ->
                if (cls.type == chat || cls.origType == chat) withSecondBox(cls) else cls
            })
            refused(context, name)
        }
    }

    @Test fun `a server request that can't stop at the last read message leaves only the unread question out`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + hosts(build).map { cls ->
                if (cls.origType == HISTORY) without(cls, "min_id") else cls
            })
            val warnings = PatchLogCapture.warnings { messageMenuPatch.execute(context) }
            assertEquals("$name: $warnings", 1, warnings.size)
            assertTrue("$name: $warnings", "min_id" in warnings.single() && "goes on without Ask assistant about unread messages" in warnings.single())
            assertTrue("$name: the build flag stays off", context.flag("assistantUnread") != 1L)
            assertEquals("$name: Ask assistant itself", 1L, context.flag("assistant"))
            assertEquals("$name: the menu's own flag", 1L, context.flag("messageMenuRepeat"))
        }
    }

    private fun refused(context: BytecodePatchContext, name: String) {
        val warnings = PatchLogCapture.warnings { messageMenuPatch.execute(context) }
        assertEquals("$name: $warnings", 1, warnings.count { "goes on without Ask assistant" in it })
        assertTrue("$name: the build flag stays off", context.flag("assistant") != 1L)
        assertEquals("$name: the menu's own flag", 1L, context.flag("messageMenuRepeat"))
        for (stub in listOf("boxText", "fillBox", "icon")) {
            assertTrue("$name: $stub stays empty", context.stub(stub).none { it.controlRef()?.contains("telegram/") == true })
        }
    }

    private fun kept(owner: ClassDef, copy: ImmutableClassDef): ClassDef =
        if (owner is FixtureDex.FixtureClassDef) FixtureDex.FixtureClassDef(owner.versionCode, copy) else copy

    private fun withoutFill(owner: ClassDef): ClassDef = kept(owner, ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass,
        owner.interfaces, owner.sourceFile, owner.annotations, owner.fields, owner.methods.filter { it.origName != "setFieldText" }))

    private fun without(owner: ClassDef, field: String): ClassDef = kept(owner, ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass,
        owner.interfaces, owner.sourceFile, owner.annotations, owner.fields.filter { it.origName != field }, owner.methods))

    private fun withSecondBox(owner: ClassDef): ClassDef = kept(owner, ImmutableClassDef(owner.type, owner.accessFlags,
        owner.superclass, owner.interfaces, owner.sourceFile, owner.annotations,
        owner.fields + ImmutableField(owner.type, "anotherBox", BOX, 1, null, null, null), owner.methods))

    companion object {
        private val HOSTS = KeptClasses<String, ClassDef>()

        @JvmStatic @AfterClass fun forget() {
            HOSTS.kept.clear()
        }
    }
}

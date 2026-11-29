package io.github.sabopura.violatv.hooks

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.immutable.ImmutableDexFile
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.writer.io.FileDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

private const val BRIDGE_EXT = "Lio/github/sabopura/violatv/test/Rows;"
private const val ROW = "LRows;->row(Ljava/lang/String;LClick;I)V"

/** The app side: a renamed row function and a renamed click interface, as in Twitch's settings. */
private val APP_ROWS = """
    .class public LRows;
    .super Ljava/lang/Object;
    .method public static row(Ljava/lang/String;LClick;I)V
        .registers 3
        return-void
    .end method
"""

/** A renamed enum-like class with a constant and an instance field, as Twitch's route decision. */
private val ROUTE = """
    .class public final LRoute;
    .super Ljava/lang/Object;
    .field public static final Refuse:LRoute;
    .field public final code:I
    .field final hidden:I
    .method final shut(I)V
        .registers 2
        return-void
    .end method
    .method public final open(I)V
        .registers 2
        return-void
    .end method
    .method public final next()LRoute;
        .registers 1
        return-object p0
    .end method
    .method public constructor <init>(LClick;I)V
        .registers 3
        invoke-direct {p0}, Ljava/lang/Object;-><init>()V
        return-void
    .end method
"""

private val CLICK = """
    .class public interface abstract LClick;
    .super Ljava/lang/Object;
    .method public abstract invoke()Ljava/lang/Object;
    .end method
"""

/** The extension side: an empty stub and a class that declares invoke() in Java. */
private val EXT_ROWS = """
    .class public final $BRIDGE_EXT
    .super Ljava/lang/Object;
    .method public static drawRow(Ljava/lang/String;Ljava/lang/Object;I)V
        .registers 3
        return-void
    .end method
    .method public static wrong(Ljava/lang/String;I)V
        .registers 2
        return-void
    .end method
    .method public static refused()Ljava/lang/Object;
        .registers 1
        const/4 v0, 0x0
        return-object v0
    .end method
    .method public static code(Ljava/lang/Object;)I
        .registers 1
        const/4 v0, 0x0
        return v0
    .end method
    .method public static open(Ljava/lang/Object;I)V
        .registers 2
        return-void
    .end method
    .method public static next(Ljava/lang/Object;)Ljava/lang/Object;
        .registers 1
        const/4 v0, 0x0
        return-object v0
    .end method
    .method public static nextCode(Ljava/lang/Object;)I
        .registers 1
        const/4 v0, 0x0
        return v0
    .end method
    .method public static make(Ljava/lang/Object;I)Ljava/lang/Object;
        .registers 3
        const/4 v0, 0x0
        return-object v0
    .end method
    .method public static makeTight(Ljava/lang/Object;I)Ljava/lang/Object;
        .registers 2
        const/4 p0, 0x0
        return-object p0
    .end method
    .method public static found()I
        .registers 1
        const/4 v0, 0x0
        return v0
    .end method
    .method public static makeWrong(I)Ljava/lang/Object;
        .registers 2
        const/4 v0, 0x0
        return-object v0
    .end method
"""

private val EXT_CLICK = """
    .class public final Lio/github/sabopura/violatv/test/Open;
    .super Ljava/lang/Object;
    .method public invoke()Ljava/lang/Object;
        .registers 2
        const/4 v0, 0x0
        return-object v0
    .end method
"""

private val EXT_NO_INVOKE = """
    .class public final Lio/github/sabopura/violatv/test/Mute;
    .super Ljava/lang/Object;
"""

class BridgeTest {
    private val host = TestHost(APP_ROWS, ROUTE, CLICK, EXT_ROWS, EXT_CLICK, EXT_NO_INVOKE)

    @Test
    fun `a bridge casts Object arguments to the app's types and calls the target`() {
        host.fillBridge(Ext(BRIDGE_EXT, "drawRow"), ROW)
        val body = host.method(BRIDGE_EXT, "drawRow").instructions.toList()
        assertEquals(listOf(Opcode.CHECK_CAST, Opcode.INVOKE_STATIC_RANGE, Opcode.RETURN_VOID), body.map { it.opcode })
        assertEquals("LClick;", ((body[0] as ReferenceInstruction).reference as TypeReference).type)
        assertEquals("row", ((body[1] as ReferenceInstruction).reference as MethodReference).name)
    }

    @Test
    fun `a bridge reads a static or an instance field`() {
        host.fillBridge(Ext(BRIDGE_EXT, "refused"), "LRoute;->Refuse:LRoute;")
        assertEquals(listOf(Opcode.SGET_OBJECT, Opcode.RETURN_OBJECT), host.method(BRIDGE_EXT, "refused").instructions.map { it.opcode })
        host.fillBridge(Ext(BRIDGE_EXT, "code"), "LRoute;->code:I")
        assertEquals(listOf(Opcode.CHECK_CAST, Opcode.IGET, Opcode.RETURN), host.method(BRIDGE_EXT, "code").instructions.map { it.opcode })
        assertFailsWith<PatchException> { host.checkBridge(Ext(BRIDGE_EXT, "refused"), "LRoute;->code:I") }
        assertFailsWith<PatchException> { host.checkBridge(Ext(BRIDGE_EXT, "refused"), "LRoute;->missing:LRoute;") }
        val hidden = assertFailsWith<PatchException> { host.checkBridge(Ext(BRIDGE_EXT, "code"), "LRoute;->hidden:I") }
        assertContains(hidden.message!!, "not public")
    }

    @Test
    fun `a bridge calls an instance method with the receiver first`() {
        host.fillBridge(Ext(BRIDGE_EXT, "open"), "LRoute;->open(I)V")
        val body = host.method(BRIDGE_EXT, "open").instructions.toList()
        assertEquals(listOf(Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.RETURN_VOID), body.map { it.opcode })
        assertFailsWith<PatchException> { host.checkBridge(Ext(BRIDGE_EXT, "drawRow"), "LRoute;->open(I)V") }
        val shut = assertFailsWith<PatchException> { host.checkBridge(Ext(BRIDGE_EXT, "open"), "LRoute;->shut(I)V") }
        assertContains(shut.message!!, "not public")
    }

    @Test
    fun `a bridge hands a renamed type back as Object`() {
        host.fillBridge(Ext(BRIDGE_EXT, "next"), "LRoute;->next()LRoute;")
        val body = host.method(BRIDGE_EXT, "next").instructions.toList()
        assertEquals(listOf(Opcode.CHECK_CAST, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.MOVE_RESULT_OBJECT, Opcode.RETURN_OBJECT), body.map { it.opcode })
        assertFailsWith<PatchException> { host.checkBridge(Ext(BRIDGE_EXT, "nextCode"), "LRoute;->next()LRoute;") }
    }

    @Test
    fun `a bridge makes a new object of the app's class and hands it back`() {
        host.fillBridge(Ext(BRIDGE_EXT, "make"), "LRoute;-><init>(LClick;I)V")
        val body = host.method(BRIDGE_EXT, "make").instructions.toList()
        assertEquals(listOf(Opcode.CHECK_CAST, Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT_RANGE, Opcode.RETURN_OBJECT), body.map { it.opcode })
        assertFailsWith<PatchException> { host.checkBridge(Ext(BRIDGE_EXT, "makeWrong"), "LRoute;-><init>(LClick;I)V") }
        // A stub D8 left without a local gets one.
        host.fillBridge(Ext(BRIDGE_EXT, "makeTight"), "LRoute;-><init>(LClick;I)V")
        val tight = host.method(BRIDGE_EXT, "makeTight")
        assertEquals(3, tight.implementation!!.registerCount)
        assertEquals(listOf(Opcode.CHECK_CAST, Opcode.NEW_INSTANCE, Opcode.INVOKE_DIRECT_RANGE, Opcode.RETURN_OBJECT), tight.instructions.map { it.opcode })
        assertFailsWith<PatchException> { host.checkBridge(Ext(BRIDGE_EXT, "make"), "LRoute;-><init>(LClick;)V") }
    }

    @Test
    fun `a bridge returns a number the patch found`() {
        host.fillBridge(Ext(BRIDGE_EXT, "found"), "=7")
        val body = host.method(BRIDGE_EXT, "found").instructions.toList()
        assertEquals(listOf(Opcode.CONST, Opcode.RETURN), body.map { it.opcode })
        assertFailsWith<PatchException> { host.checkBridge(Ext(BRIDGE_EXT, "code"), "=7") }
        assertFailsWith<PatchException> { host.checkBridge(Ext(BRIDGE_EXT, "found"), "=seven") }
    }

    @Test
    fun `a stub that cannot take the target's arguments is refused`() {
        val error = assertFailsWith<PatchException> { host.checkBridge(Ext(BRIDGE_EXT, "wrong"), ROW) }
        assertContains(error.message!!, "cannot bridge")
        assertFailsWith<PatchException> { host.checkBridge(Ext(BRIDGE_EXT, "drawRow"), "LRows;->missing()V") }
    }

    @Test
    fun `an extension class gets the app's interface when it declares its methods`() {
        host.implement("Lio/github/sabopura/violatv/test/Open;", "LClick;")
        assertEquals(listOf("LClick;"), host.mutableClass("Lio/github/sabopura/violatv/test/Open;").interfaces.toList())
        val error = assertFailsWith<PatchException> { host.checkImplements("Lio/github/sabopura/violatv/test/Mute;", "LClick;") }
        assertContains(error.message!!, "must declare public invoke()Ljava/lang/Object;")
        assertFailsWith<PatchException> { host.checkImplements("Lio/github/sabopura/violatv/test/Open;", "LRows;") }
    }

    /** The bridged classes go through the ART verifier gate with the other hooked code. */
    @Test
    fun `bridged classes are written for the verifier gate`() {
        host.fillBridge(Ext(BRIDGE_EXT, "drawRow"), ROW)
        host.fillBridge(Ext(BRIDGE_EXT, "refused"), "LRoute;->Refuse:LRoute;")
        host.fillBridge(Ext(BRIDGE_EXT, "code"), "LRoute;->code:I")
        host.fillBridge(Ext(BRIDGE_EXT, "open"), "LRoute;->open(I)V")
        host.fillBridge(Ext(BRIDGE_EXT, "next"), "LRoute;->next()LRoute;")
        host.implement("Lio/github/sabopura/violatv/test/Open;", "LClick;")
        val out = File("build/layer-check").apply { mkdirs() }
        DexPool.writeTo(FileDataStore(out.resolve("bridged.dex")), ImmutableDexFile(Opcodes.getDefault(), host.classes.values))
    }
}

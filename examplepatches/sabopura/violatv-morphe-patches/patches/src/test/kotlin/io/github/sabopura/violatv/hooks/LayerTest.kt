package io.github.sabopura.violatv.hooks

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.immutable.ImmutableDexFile
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.writer.io.FileDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotSame
import kotlin.test.assertSame

internal const val EXT = "Lio/github/sabopura/violatv/test/Ext;"
internal const val APP = "LApp;"
internal const val TO_STRING = "Ljava/lang/Object;->toString()Ljava/lang/String;"

internal val EXT_CLASS = """
    .class public final $EXT
    .super Ljava/lang/Object;
    .method public static skip(Ljava/lang/Object;)Z
        .registers 1
        const/4 v0, 0x0
        return v0
    .end method
    .method public static both(Ljava/lang/Object;Ljava/lang/String;)Z
        .registers 2
        const/4 v0, 0x0
        return v0
    .end method
    .method public static value(Z)Z
        .registers 1
        return p0
    .end method
    .method public static text(Ljava/lang/Object;)Ljava/lang/String;
        .registers 1
        const-string v0, "x"
        return-object v0
    .end method
    .method public static same(Ljava/lang/Object;)Ljava/lang/Object;
        .registers 1
        return-object p0
    .end method
    .method public static hash(Ljava/lang/Object;)I
        .registers 1
        const/4 v0, 0x0
        return v0
    .end method
"""

/** Methods shaped like the hard cases found in Twitch: no locals, `this` reused, results to replace. */
internal val APP_CLASS = """
    .class public $APP
    .super Ljava/lang/Object;
    .method public constructor <init>()V
        .registers 1
        invoke-direct {p0}, Ljava/lang/Object;-><init>()V
        return-void
    .end method
    .method public run(Ljava/lang/String;)V
        .registers 4
        const/4 v0, 0x1
        return-void
    .end method
    .method public flag()Z
        .registers 1
        const/4 v0, 0x1
        if-eqz v0, :other
        return v0
        :other
        return v0
    .end method
    .method public name()Ljava/lang/String;
        .registers 2
        invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;
        move-result-object v0
        return-object v0
    .end method
    .method public twice()Ljava/lang/String;
        .registers 2
        invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;
        move-result-object v0
        invoke-virtual {v0}, Ljava/lang/Object;->hashCode()I
        invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;
        move-result-object v0
        return-object v0
    .end method
    .method public wide(Ljava/lang/Object;)V
        .registers 20
        return-void
    .end method
"""

private val BROKEN_CLASS = """
    .class public LBroken;
    .super Ljava/lang/Object;
    .method public static claimableOf(Ljava/lang/Object;)Ljava/lang/Object;
        .registers 2
        const/4 v0, 0x1
        return-object v0
    .end method
"""

private val RETRY_CLASS = """
    .class public LRetry;
    .super Ljava/lang/Object;
    .method public static cast(Ljava/lang/Object;)Ljava/lang/Thread;
        .registers 2
        check-cast p0, LMissing;
        return-object p0
    .end method
"""

class LayerTest {
    private val host = TestHost(EXT_CLASS, APP_CLASS)
    private fun ops(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) = method.instructions.map { it.opcode }

    @Test
    fun `SkipIf at entry uses free locals and keeps the method`() {
        val method = host.method(APP, "run")
        val hooked = host.inject(method, Hook.SkipIf(Ext(EXT, "skip"), listOf(Arg.This), Result.Void))
        assertSame(method, hooked)
        assertEquals(
            listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_EQZ,
                Opcode.RETURN_VOID, Opcode.CONST_4, Opcode.RETURN_VOID),
            ops(hooked),
        )
    }

    @Test
    fun `SkipIf is refused in a constructor, which must call its superclass's first`() {
        val error = assertFailsWith<PatchException> {
            host.inject(host.method(APP, "<init>"), Hook.SkipIf(Ext(EXT, "skip"), listOf(Arg.This), Result.Void))
        }
        assertContains(error.message!!, "cannot go into a constructor")
    }

    @Test
    fun `ReplaceReturn on a method whose return reuses this gets fresh registers`() {
        val method = host.method(APP, "flag")
        val hooked = host.inject(method, Hook.ReplaceReturn(Ext(EXT, "value")))
        assertNotSame(method, hooked)
        assertSame(hooked, host.method(APP, "flag"))
        assertEquals(3, hooked.implementation!!.registerCount)
        val returns = hooked.instructions.filter { it.opcode == Opcode.RETURN }
        assertEquals(2, returns.size)
        returns.forEach { assertEquals(1, (it as OneRegisterInstruction).registerA, "returns the scratch register") }
    }

    @Test
    fun `ReplaceResult casts an Object answer back to the app's type`() {
        val hooked = host.inject(host.method(APP, "name"), Hook.ReplaceResult(1, Ext(EXT, "same")))
        assertContains(ops(hooked), Opcode.CHECK_CAST)
        assertEquals(Opcode.MOVE_OBJECT_FROM16, ops(hooked)[ops(hooked).indexOf(Opcode.CHECK_CAST) + 1])
    }

    @Test
    fun `ReplaceCalls swaps every matching call and leaves the others`() {
        val method = host.method(APP, "twice")
        val hooked = host.inject(method, Hook.ReplaceCalls(TO_STRING, Ext(EXT, "text")))
        assertSame(method, hooked)
        val calls = hooked.instructions.filter { (it as? ReferenceInstruction)?.reference is MethodReference }
            .map { ((it as ReferenceInstruction).reference as MethodReference).let { r -> "${it.opcode} ${r.definingClass}->${r.name}" } }
        assertEquals(listOf("INVOKE_STATIC $EXT->text", "INVOKE_VIRTUAL Ljava/lang/Object;->hashCode", "INVOKE_STATIC $EXT->text"), calls)
        assertEquals(2, hooked.implementation!!.registerCount, "no register added")
    }

    @Test
    fun `ReplaceCalls needs a call to replace and an exact return type`() {
        assertFailsWith<PatchException> { host.inject(host.method(APP, "flag"), Hook.ReplaceCalls(TO_STRING, Ext(EXT, "text"))) }
        val error = assertFailsWith<PatchException> {
            host.inject(host.method(APP, "twice"), Hook.ReplaceCalls(TO_STRING, Ext(EXT, "same")))
        }
        assertContains(error.message!!, "must return Ljava/lang/String; exactly")
    }

    @Test
    fun `an extension method with the wrong shape is refused at patch time`() {
        val error = assertFailsWith<PatchException> {
            host.inject(host.method(APP, "flag"), Hook.ReplaceReturn(Ext(EXT, "skip")))
        }
        assertContains(error.message!!, "found: (Ljava/lang/Object;)Z")
    }

    @Test
    fun `an anchor that is not a move-result is refused`() {
        assertFailsWith<PatchException> { host.inject(host.method(APP, "name"), Hook.ReplaceResult(0, Ext(EXT, "same"))) }
    }

    @Test
    fun `smali that would silently lose an instruction is refused`() {
        val method = host.method(APP, "wide")
        val error = assertFailsWith<PatchException> {
            compileChecked("invoke-static {p0}, $EXT->skip(Ljava/lang/Object;)Z", method)
        }
        assertContains(error.message!!, "would lose instructions")
    }

    @Test
    fun `a write to this is refused`() {
        val method = host.method(APP, "wide")
        val write = compileChecked("const/16 p0, 0x0", method).single()
        val error = assertFailsWith<PatchException> { method.checkInstruction(write, writable = setOf(0), frame = null) }
        assertContains(error.message!!, "(this)")
    }

    /** Writes the classes before and after hooking, so the ART verifier gate can compare them on a device. */
    @Test
    fun `hooked classes are written for the verifier gate`() {
        val out = File("build/layer-check").apply { mkdirs() }
        val original = TestHost(EXT_CLASS, APP_CLASS)
        DexPool.writeTo(FileDataStore(out.resolve("original.dex")), ImmutableDexFile(Opcodes.getDefault(), original.classes.values))
        host.inject(host.method(APP, "run"), Hook.SkipIf(Ext(EXT, "both"), listOf(Arg.This, Arg.Param(0)), Result.Void))
        host.inject(host.method(APP, "flag"), Hook.ReplaceReturn(Ext(EXT, "value")))
        host.inject(host.method(APP, "name"), Hook.ReplaceResult(1, Ext(EXT, "same")))
        host.inject(host.method(APP, "twice"), Hook.ReplaceCalls(TO_STRING, Ext(EXT, "text")))
        DexPool.writeTo(FileDataStore(out.resolve("hooked.dex")), ImmutableDexFile(Opcodes.getDefault(), host.classes.values))
        // What the gate must catch: a hard failure (an int returned as an object) and a soft one (an unknown type).
        val broken = original.classes.values + listOf(BROKEN_CLASS, RETRY_CLASS).map { assemble(it) }
        DexPool.writeTo(FileDataStore(out.resolve("broken.dex")), ImmutableDexFile(Opcodes.getDefault(), broken))
    }
}

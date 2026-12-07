package io.github.sabopura.violatv.hooks

import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.immutable.ImmutableDexFile
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import io.github.sabopura.violatv.registry.Control
import io.github.sabopura.violatv.registry.Feature
import io.github.sabopura.violatv.registry.Group
import io.github.sabopura.violatv.registry.Mismatch
import io.github.sabopura.violatv.registry.Part
import io.github.sabopura.violatv.registry.Restart
import io.github.sabopura.violatv.registry.Text
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertSame

/**
 * Q11c-2: a hook whose method is not shaped as it needs (a newer Twitch) is found out while the feature is checked, before
 * anything is injected: only that feature, or that part, is left out, the class keeps every byte, and the features
 * already in stay in. Injecting used to find it out halfway, and stopped patching with the feature's bridges and its
 * first hooks already in.
 */
class TrialTest {
    private val host = TestHost(EXT_CLASS, SHAPES_CLASS)
    private val kept = Hook.SkipIf(Ext(EXT, "skip"), listOf(Arg.This), Result.Void)

    private fun feature(id: String, onMismatch: Mismatch = Mismatch.SKIP, vararg parts: String) = Feature(
        id, Group.ADS, Text("T", "題"), Text("D", "す"), Text("N", "な"), emptyList(), Control.SWITCH, true, Restart.NONE, onMismatch,
        parts = parts.map { Part(it, Text("P", "部")) },
    )

    /** [host]'s classes as dex bytes. */
    private fun bytes(host: TestHost = this.host): ByteArray {
        val store = MemoryDataStore()
        DexPool.writeTo(store, ImmutableDexFile(Opcodes.getDefault(), host.classes.values))
        return store.data.copyOf(store.size)
    }

    @BeforeTest
    fun reset() = Ledger.reset()

    /** Each hook's shape that a newer Twitch can break, on a method that doesn't have it, and what the layer says. */
    private val misfits = listOf(
        Triple("a static method has no this", Hook.SkipIf(Ext(EXT, "skip"), listOf(Arg.This), Result.Null) to "unbound", "is static and has no this"),
        Triple("a constructor can't be skipped", Hook.SkipIf(Ext(EXT, "skip"), listOf(Arg.This), Result.Void) to "<init>", "cannot go into a constructor"),
        Triple("a skip that returns what the method doesn't", Hook.SkipIf(Ext(EXT, "skip"), listOf(Arg.This), Result.Bool(false)) to "run", "returns V, not"),
        Triple("no return to replace", Hook.ReplaceReturn(Ext(EXT, "same")) to "run", "needs a return value"),
        Triple("an anchor that is no move-result", Hook.ReplaceResult(0, Ext(EXT, "same")) to "name", "not a move-result"),
        Triple("no instruction at the anchor", Hook.ReplaceResult(9, Ext(EXT, "same")) to "name", "no instruction 9"),
        Triple("no call to replace", Hook.ReplaceCalls(TO_STRING, Ext(EXT, "text")) to "run", "has no call of"),
        Triple("no call at the index", Hook.ReplaceCalls(TO_STRING, Ext(EXT, "text"), at = 1) to "name", "at instruction 1"),
        Triple("this from a static method", Hook.ReplaceCalls(TO_STRING, Ext(EXT, "textOf"), withThis = true) to "unbound", "is static and has no this"),
        Triple("this in a constructor", Hook.ReplaceCalls(HASH_CODE, Ext(EXT, "hashOf"), withThis = true) to "<init>", "not initialized yet"),
        Triple("a return past v255", Hook.ReplaceReturn(Ext(EXT, "same")) to "huge", "exceeds v255"),
        Triple("a result past v255", Hook.ReplaceResult(1, Ext(EXT, "same")) to "huge", "exceeds v255"),
        Triple("a call with this past v255", Hook.ReplaceCalls(TO_STRING, Ext(EXT, "textOf"), withThis = true) to "huge", "exceeds v255"),
    )

    @Test
    fun `a hook its method doesn't fit leaves out only its feature, before any byte changes`() {
        for ((case, hooked, says) in misfits) {
            Ledger.reset()
            val host = TestHost(EXT_CLASS, SHAPES_CLASS)
            host.applyFeature(feature("ads.before")) { hook(host.method(SHAPES, "first"), kept) }
            val before = bytes(host)
            host.applyFeature(feature("ads.misfit")) {
                bridge(Ext(EXT, "text"), "$SHAPES->name()Ljava/lang/String;")
                hook(host.method(SHAPES, "flag"), Hook.ReplaceReturn(Ext(EXT, "value")))
                hook(host.method(SHAPES, hooked.second), hooked.first)
            }
            assertContains(Ledger.skippedFeatures.getValue("ads.misfit"), says, message = case)
            assertContentEquals(before, bytes(host), "$case: nothing of the feature went in")
            assertEquals(listOf("ads.before"), Ledger.recorded.map { it.feature }.distinct(), case)
        }
    }

    @Test
    fun `a misfit in a feature that must not be left out stops patching before any byte changes`() {
        val before = bytes()
        assertFailsWith<PatchException> {
            host.applyFeature(feature("core.misfit", Mismatch.FAIL)) {
                hook(host.method(SHAPES, "flag"), Hook.ReplaceReturn(Ext(EXT, "value")))
                hook(host.method(SHAPES, "run"), Hook.ReplaceReturn(Ext(EXT, "same")))
            }
        }
        assertContentEquals(before, bytes())
    }

    @Test
    fun `a part whose second hook doesn't fit is left out alone, its first hook with it`() {
        host.applyFeature(feature("chat.a", Mismatch.SKIP, "live", "kept")) {
            part("live") {
                hook(host.method(SHAPES, "flag"), Hook.ReplaceReturn(Ext(EXT, "value")))
                hook(host.method(SHAPES, "run"), Hook.ReplaceReturn(Ext(EXT, "same")))
            }
            part("kept") { hook(host.method(SHAPES, "name"), Hook.ReplaceResult(1, Ext(EXT, "same"))) }
            hook(host.method(SHAPES, "first"), kept)
        }
        assertContains(Ledger.skippedFeatures.getValue("chat.a.live"), "needs a return value")
        assertEquals(setOf("chat.a.live"), Ledger.skippedFeatures.keys)
        assertEquals(
            listOf(Injection("chat.a", "SkipIf", "$SHAPES->first()V"), Injection("chat.a", "ReplaceResult", "$SHAPES->name()Ljava/lang/String;")),
            Ledger.recorded,
        )
        val flag = TestHost(EXT_CLASS, SHAPES_CLASS).method(SHAPES, "flag")
        assertEquals(flag.implementation!!.registerCount, host.method(SHAPES, "flag").implementation!!.registerCount, "the part's first hook is out")
    }

    @Test
    fun `a part tries its hooks on the method as the feature's hooks leave it`() {
        // The feature's ReplaceCalls with this clones the method; the part's ReplaceCalls of another call goes into the clone.
        host.applyFeature(feature("chat.a", Mismatch.SKIP, "hash")) {
            part("hash") { hook(host.method(SHAPES, "twice"), Hook.ReplaceCalls(HASH_CODE, Ext(EXT, "hash"))) }
            hook(host.method(SHAPES, "twice"), Hook.ReplaceCalls(TO_STRING, Ext(EXT, "textOf"), withThis = true))
        }
        assertEquals(emptyMap(), Ledger.skippedFeatures)
        assertEquals(listOf("ReplaceCalls", "ReplaceCalls"), Ledger.recorded.map { it.kind })
    }

    @Test
    fun `a part's hook that misfits only after the feature's hooks is left out while checked`() {
        // The feature's hook takes fresh registers; on the method as that leaves it the part's would pass v255. Tried on
        // the method as Twitch has it, the part would pass, and injecting would stop patching.
        host.applyFeature(feature("chat.a", Mismatch.SKIP, "hash")) {
            part("hash") { hook(host.method(SHAPES, "nearly"), Hook.ReplaceCalls(HASH_CODE, Ext(EXT, "hashOf"), withThis = true)) }
            hook(host.method(SHAPES, "nearly"), Hook.ReplaceCalls(TO_STRING, Ext(EXT, "textOf"), withThis = true))
        }
        assertContains(Ledger.skippedFeatures.getValue("chat.a.hash"), "exceeds v255")
        assertEquals(setOf("chat.a.hash"), Ledger.skippedFeatures.keys)
        assertEquals(listOf("chat.a"), Ledger.recorded.map { it.feature })
    }

    @Test
    fun `a method with too many registers keeps its place in its class`() {
        val method = host.method(SHAPES, "huge")
        assertFailsWith<PatchException> { host.inject(method, Hook.ReplaceReturn(Ext(EXT, "same"))) }
        assertSame(method, host.method(SHAPES, "huge"), "the class still holds the method, not a clone")
    }
}

private const val SHAPES = "LShapes;"

/** Methods a newer Twitch could reshape under a hook. */
private val SHAPES_CLASS = """
    .class public $SHAPES
    .super Ljava/lang/Object;
    .method public constructor <init>()V
        .registers 1
        invoke-direct {p0}, Ljava/lang/Object;-><init>()V
        invoke-virtual {p0}, Ljava/lang/Object;->hashCode()I
        return-void
    .end method
    .method public first()V
        .registers 2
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
    .method public static unbound(Ljava/lang/Object;)Ljava/lang/String;
        .registers 2
        invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;
        move-result-object v0
        return-object v0
    .end method
    .method public nearly()Ljava/lang/String;
        .registers 253
        invoke-virtual/range {p0 .. p0}, Ljava/lang/Object;->hashCode()I
        invoke-virtual/range {p0 .. p0}, Ljava/lang/Object;->toString()Ljava/lang/String;
        move-result-object v0
        return-object v0
    .end method
    .method public huge()Ljava/lang/String;
        .registers 256
        invoke-virtual/range {p0 .. p0}, Ljava/lang/Object;->toString()Ljava/lang/String;
        move-result-object v0
        return-object v0
    .end method
"""

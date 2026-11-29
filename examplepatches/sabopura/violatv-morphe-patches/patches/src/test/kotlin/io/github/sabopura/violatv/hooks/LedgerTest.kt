package io.github.sabopura.violatv.hooks

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import io.github.sabopura.violatv.registry.Control
import io.github.sabopura.violatv.registry.Feature
import io.github.sabopura.violatv.registry.Group
import io.github.sabopura.violatv.registry.Mismatch
import io.github.sabopura.violatv.registry.Restart
import io.github.sabopura.violatv.registry.Text
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class LedgerTest {
    private val host = TestHost(EXT_CLASS, APP_CLASS)
    private val skipRun = Hook.SkipIf(Ext(EXT, "skip"), listOf(Arg.This), Result.Void)

    private fun feature(id: String, onMismatch: Mismatch = Mismatch.SKIP) = Feature(
        id, Group.ADS, Text("T", "題"), Text("D", "す"), Text("N", "な"), emptyList(), Control.SWITCH, true, Restart.NONE, onMismatch,
    )

    @BeforeTest
    fun reset() = Ledger.reset()

    @Test
    fun `an applied feature is recorded`() {
        host.applyFeature(feature("ads.a")) { hook(host.method(APP, "run"), skipRun) }
        assertEquals(listOf(Injection("ads.a", "SkipIf", "LApp;->run(Ljava/lang/String;)V")), Ledger.recorded)
        assertEquals(
            """{"twitch":"32.2.0","applied":{"ads.a":["SkipIf LApp;->run(Ljava/lang/String;)V"]},"skipped":{}}""",
            Ledger.json("32.2.0"),
        )
    }

    @Test
    fun `a feature whose place is not found is left out whole`() {
        val before = host.method(APP, "run").instructions.size
        host.applyFeature(feature("ads.a")) {
            hook(host.method(APP, "run"), skipRun)
            throw PatchException("fingerprint X matched 2 methods")
        }
        assertEquals(before, host.method(APP, "run").instructions.size, "nothing injected")
        assertEquals(mapOf("ads.a" to "fingerprint X matched 2 methods"), Ledger.skippedFeatures)
        assertContains(Ledger.json("32.2.0"), """"skipped":{"ads.a":"fingerprint X matched 2 methods"}""")
    }

    @Test
    fun `a feature that must not be left out stops patching`() {
        assertFailsWith<PatchException> {
            host.applyFeature(feature("core.a", Mismatch.FAIL)) { throw PatchException("not found") }
        }
    }

    @Test
    fun `a second hook on the same method is refused before anything is injected`() {
        host.applyFeature(feature("ads.a")) { hook(host.method(APP, "run"), skipRun) }
        val size = host.method(APP, "run").instructions.size
        val error = assertFailsWith<PatchException> {
            host.applyFeature(feature("chat.b")) { hook(host.method(APP, "run"), skipRun) }
        }
        assertContains(error.message!!, "ads.a already hooks")
        assertEquals(size, host.method(APP, "run").instructions.size)
    }

    @Test
    fun `two features may each replace a different call in one method`() {
        host.applyFeature(feature("ads.a")) { hook(host.method(APP, "twice"), Hook.ReplaceCalls(TO_STRING, Ext(EXT, "text"))) }
        host.applyFeature(feature("privacy.b")) {
            hook(host.method(APP, "twice"), Hook.ReplaceCalls("Ljava/lang/Object;->hashCode()I", Ext(EXT, "hash")))
        }
        assertEquals(setOf("ads.a", "privacy.b"), Ledger.recorded.map { it.feature }.toSet())
        assertContains(Ledger.json("32.2.0"), "ReplaceCalls LApp;->twice()Ljava/lang/String; of Ljava/lang/Object;->hashCode()I")
    }

    @Test
    fun `replacing the same call twice, or a call in a method another hook holds, is refused`() {
        host.applyFeature(feature("ads.a")) { hook(host.method(APP, "twice"), Hook.ReplaceCalls(TO_STRING, Ext(EXT, "text"))) }
        val same = assertFailsWith<PatchException> {
            host.applyFeature(feature("privacy.b")) { hook(host.method(APP, "twice"), Hook.ReplaceCalls(TO_STRING, Ext(EXT, "text"))) }
        }
        assertContains(same.message!!, "ads.a already hooks")
        host.applyFeature(feature("chat.c")) { hook(host.method(APP, "name"), Hook.ReplaceResult(1, Ext(EXT, "same"))) }
        val other = assertFailsWith<PatchException> {
            host.applyFeature(feature("chat.d")) { hook(host.method(APP, "name"), Hook.ReplaceCalls(TO_STRING, Ext(EXT, "text"))) }
        }
        assertContains(other.message!!, "chat.c already hooks")
    }
}

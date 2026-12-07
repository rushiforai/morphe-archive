package io.github.sabopura.violatv.hooks

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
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
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class LedgerTest {
    private val host = TestHost(EXT_CLASS, APP_CLASS, HIDDEN_CLASS)
    private val skipRun = Hook.SkipIf(Ext(EXT, "skip"), listOf(Arg.This), Result.Void)

    private fun feature(id: String, onMismatch: Mismatch = Mismatch.SKIP, vararg parts: String) = Feature(
        id, Group.ADS, Text("T", "題"), Text("D", "す"), Text("N", "な"), emptyList(), Control.SWITCH, true, Restart.NONE, onMismatch,
        parts = parts.map { Part(it, Text("P", "部")) },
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
    fun `any failure while finding leaves only that feature out`() {
        // A newer Twitch whose code is shaped differently fails a search in other ways than a missed fingerprint
        // (here a list that is empty), and that stopped the whole patching run (2026-11-25).
        host.applyFeature(feature("ads.a")) {
            hook(host.method(APP, "run"), skipRun)
            listOf<String>().single()
        }
        host.applyFeature(feature("chat.b")) { hook(host.method(APP, "flag"), Hook.ReplaceReturn(Ext(EXT, "value"))) }
        assertContains(Ledger.skippedFeatures.getValue("ads.a"), "List is empty")
        assertEquals(listOf("chat.b"), Ledger.recorded.map { it.feature })
    }

    @Test
    fun `a feature that must not be left out stops patching`() {
        assertFailsWith<PatchException> {
            host.applyFeature(feature("core.a", Mismatch.FAIL)) { throw PatchException("not found") }
        }
    }

    @Test
    fun `a second hook on the same method leaves the later feature out and keeps the first`() {
        // A newer Twitch where R8 merged two features' lambdas into one class: only the later one goes.
        host.applyFeature(feature("ads.a")) { hook(host.method(APP, "run"), skipRun) }
        val size = host.method(APP, "run").instructions.size
        host.applyFeature(feature("chat.b")) { hook(host.method(APP, "run"), skipRun) }
        assertContains(Ledger.skippedFeatures.getValue("chat.b"), "ads.a already hooks")
        assertEquals(listOf("ads.a"), Ledger.recorded.map { it.feature })
        assertEquals(size, host.method(APP, "run").instructions.size, "nothing of chat.b injected")
    }

    @Test
    fun `a second hook on the same method stops patching when the feature must not be left out`() {
        host.applyFeature(feature("ads.a")) { hook(host.method(APP, "run"), skipRun) }
        val error = assertFailsWith<PatchException> {
            host.applyFeature(feature("core.b", Mismatch.FAIL)) { hook(host.method(APP, "run"), skipRun) }
        }
        assertContains(error.message!!, "ads.a already hooks")
        assertEquals(emptyMap(), Ledger.skippedFeatures)
    }

    @Test
    fun `a feature whose places merged into one method is left out`() {
        host.applyFeature(feature("ads.a")) {
            hook(host.method(APP, "run"), skipRun)
            hook(host.method(APP, "run"), skipRun)
        }
        assertContains(Ledger.skippedFeatures.getValue("ads.a"), "more than once")
        assertEquals(emptyList(), Ledger.recorded)
    }

    @Test
    fun `every place is checked before any is injected, so a later collision leaves the earlier place as it was`() {
        host.applyFeature(feature("ads.a")) { hook(host.method(APP, "run"), skipRun) }
        val flag = host.method(APP, "flag").instructions.size
        host.applyFeature(feature("chat.b")) {
            hook(host.method(APP, "flag"), Hook.ReplaceReturn(Ext(EXT, "value")))
            hook(host.method(APP, "run"), skipRun)
        }
        assertEquals(flag, host.method(APP, "flag").instructions.size)
        assertEquals(setOf("chat.b"), Ledger.skippedFeatures.keys)
        assertEquals(listOf("ads.a"), Ledger.recorded.map { it.feature })
    }

    @Test
    fun `a bridge or an interface the app no longer fits leaves only that feature out`() {
        host.applyFeature(feature("ads.a")) { hook(host.method(APP, "run"), skipRun) }
        val name = host.method(APP, "name").instructions.size
        host.applyFeature(feature("chat.b")) {
            hook(host.method(APP, "name"), Hook.ReplaceResult(1, Ext(EXT, "same")))
            bridge(Ext(EXT, "hash"), "LHidden;->code()I")
        }
        assertContains(Ledger.skippedFeatures.getValue("chat.b"), "not public")
        assertEquals(name, host.method(APP, "name").instructions.size, "nothing of chat.b injected")
        assertEquals(listOf(Opcode.CONST_4, Opcode.RETURN), host.method(EXT, "hash").instructions.map { it.opcode }, "stub left empty")
        host.applyFeature(feature("chat.c")) { implement(EXT, APP) }
        assertContains(Ledger.skippedFeatures.getValue("chat.c"), "is not an interface")
        assertEquals(listOf("ads.a"), Ledger.recorded.map { it.feature })
        assertFailsWith<PatchException> {
            host.applyFeature(feature("core.d", Mismatch.FAIL)) { bridge(Ext(EXT, "hash"), "LHidden;->code()I") }
        }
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
        host.applyFeature(feature("privacy.b")) { hook(host.method(APP, "twice"), Hook.ReplaceCalls(TO_STRING, Ext(EXT, "text"))) }
        assertContains(Ledger.skippedFeatures.getValue("privacy.b"), "ads.a already hooks")
        host.applyFeature(feature("chat.c")) { hook(host.method(APP, "name"), Hook.ReplaceResult(1, Ext(EXT, "same"))) }
        host.applyFeature(feature("chat.d")) { hook(host.method(APP, "name"), Hook.ReplaceCalls(TO_STRING, Ext(EXT, "text"))) }
        assertContains(Ledger.skippedFeatures.getValue("chat.d"), "chat.c already hooks")
        assertEquals(setOf("ads.a", "chat.c"), Ledger.recorded.map { it.feature }.toSet())
    }

    @Test
    fun `a missing shared part leaves out only the features that use it, and its targets count as theirs`() {
        // Q4-2: the chat line builder's targets were looked for between the features, so one missing stopped the chat.
        val builder = shared<String> {
            Ledger.looksFor("chat.line_builder")
            throw PatchException("chat.line_builder matched 0 methods")
        }
        val rows = shared { Ledger.looksFor("chat.row"); "rows" }
        host.applyFeature(feature("chat.a")) {
            rows.get()
            builder.get()
            hook(host.method(APP, "run"), skipRun)
        }
        host.applyFeature(feature("chat.b")) {
            Ledger.looksFor("chat.own")
            hook(host.method(APP, "flag"), Hook.ReplaceReturn(Ext(EXT, "value")))
        }
        assertEquals(mapOf("chat.a" to "chat.line_builder matched 0 methods"), Ledger.skippedFeatures)
        assertEquals(listOf("chat.b"), Ledger.recorded.map { it.feature })
        assertEquals(mapOf("chat.a" to setOf("chat.row", "chat.line_builder"), "chat.b" to setOf("chat.own")), Ledger.targetsFound)
    }

    @Test
    fun `a target looked for outside every feature is noted as such`() {
        Ledger.looksFor("chat.line_builder")
        assertEquals(mapOf(Ledger.OUTSIDE to setOf("chat.line_builder")), Ledger.targetsFound)
        Ledger.reset()
        assertEquals(emptyMap(), Ledger.targetsFound)
    }

    @Test
    fun `a part the feature works without is left out alone, and its targets count apart`() {
        host.applyFeature(feature("chat.a", Mismatch.SKIP, "repeats", "history")) {
            Ledger.looksFor("chat.join")
            part("repeats") {
                Ledger.looksFor("chat.repeats")
                throw PatchException("chat.repeats matched 2 methods")
            }
            part("history") {
                Ledger.looksFor("chat.history")
                hook(host.method(APP, "flag"), Hook.ReplaceReturn(Ext(EXT, "value")))
            }
            hook(host.method(APP, "run"), skipRun)
        }
        assertEquals(listOf("SkipIf", "ReplaceReturn"), Ledger.recorded.filter { it.feature == "chat.a" }.map { it.kind })
        assertEquals(mapOf("chat.a.repeats" to "chat.repeats matched 2 methods"), Ledger.skippedFeatures)
        assertEquals(
            mapOf("chat.a" to setOf("chat.join"), "chat.a.repeats" to setOf("chat.repeats"), "chat.a.history" to setOf("chat.history")),
            Ledger.targetsFound,
        )
    }

    @Test
    fun `a part that fails any other way, or whose bridge or hook would not go in, is left out alone`() {
        // Q11b-4: only a PatchException was the part's; any other error, and its bridges and hooks checked after it, took
        // the whole feature out.
        host.applyFeature(feature("ads.held")) { hook(host.method(APP, "name"), Hook.ReplaceResult(1, Ext(EXT, "same"))) }
        host.applyFeature(feature("ads.a", Mismatch.SKIP, "cast", "hidden", "taken", "twice", "kept")) {
            part("cast") { listOf<String>().single() }
            part("hidden") { bridge(Ext(EXT, "hash"), "LHidden;->code()I") }
            part("taken") { hook(host.method(APP, "name"), Hook.ReplaceReturn(Ext(EXT, "same"))) }
            part("twice") { hook(host.method(APP, "run"), skipRun) }
            part("kept") { hook(host.method(APP, "flag"), Hook.ReplaceReturn(Ext(EXT, "value"))) }
            hook(host.method(APP, "run"), skipRun)
        }
        val skipped = Ledger.skippedFeatures
        assertEquals(setOf("ads.a.cast", "ads.a.hidden", "ads.a.taken", "ads.a.twice"), skipped.keys)
        assertContains(skipped.getValue("ads.a.cast"), "List is empty")
        assertContains(skipped.getValue("ads.a.hidden"), "LHidden;->code()I")
        assertContains(skipped.getValue("ads.a.taken"), "ads.held already hooks")
        assertContains(skipped.getValue("ads.a.twice"), "more than once")
        assertEquals(
            listOf(Injection("ads.a", "SkipIf", "LApp;->run(Ljava/lang/String;)V"), Injection("ads.a", "ReplaceReturn", "LApp;->flag()Z")),
            Ledger.recorded.filter { it.feature == "ads.a" },
        )
    }

    @Test
    fun `a feature left out whole says nothing of its parts`() {
        // A part that failed while planned was noted at once; when the feature then failed its own check, the health list
        // told the features working through the part that it was gone, of a feature that was not in at all.
        host.applyFeature(feature("ads.a", Mismatch.SKIP, "cast")) {
            part("cast") { listOf<String>().single() }
            bridge(Ext(EXT, "hash"), "LHidden;->code()I")
        }
        assertEquals(setOf("ads.a"), Ledger.skippedFeatures.keys)
    }

    @Test
    fun `a part the registry doesn't name stops patching`() {
        // Q11c-3: the health list shows each part by the name the registry gives it.
        val error = assertFailsWith<AssertionError> {
            host.applyFeature(feature("chat.a", Mismatch.SKIP, "named")) { part("unnamed") { hook(host.method(APP, "run"), skipRun) } }
        }
        assertContains(error.message!!, "chat.a has no part unnamed in the registry")
        assertEquals(emptyList(), Ledger.recorded)
    }

    @Test
    fun `a feature that needs another goes in with its resource only while the other is in`() {
        // Q4-3: the danmaku button counted as working where danmaku itself was left out.
        host.applyFeature(feature("danmaku.button")) {
            usesSharedHooks("danmaku.chat")
            resource("layout/controls: +Button")
        }
        assertContains(Ledger.skippedFeatures.getValue("danmaku.button"), "danmaku.chat")
        Ledger.reset()
        host.applyFeature(feature("danmaku.chat")) { hook(host.method(APP, "run"), skipRun) }
        host.applyFeature(feature("danmaku.button")) {
            usesSharedHooks("danmaku.chat")
            resource("layout/controls: +Button")
        }
        assertEquals(
            listOf(Injection("danmaku.button", "UsesSharedHooks", "danmaku.chat"), Injection("danmaku.button", "Resource", "layout/controls: +Button")),
            Ledger.recorded.filter { it.feature == "danmaku.button" },
        )
    }

    @Test
    fun `a hook after one that cloned the method goes into the clone`() {
        // ReplaceCalls with this puts a clone in the method's place; the method found before it is then stale.
        val found = host.method(APP, "twice")
        host.applyFeature(feature("ads.a")) {
            hook(found, Hook.ReplaceCalls(TO_STRING, Ext(EXT, "textOf"), withThis = true))
            hook(found, Hook.ReplaceCalls("Ljava/lang/Object;->hashCode()I", Ext(EXT, "hash")))
        }
        val calls = host.method(APP, "twice").instructions.mapNotNull {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name
        }
        assertEquals(listOf("textOf", "hash", "textOf"), calls)
    }
}

/** An app class whose method the extension cannot reach: a newer Twitch that made it package-private. */
private val HIDDEN_CLASS = """
    .class public LHidden;
    .super Ljava/lang/Object;
    .method code()I
        .registers 2
        const/4 v0, 0x0
        return v0
    .end method
"""

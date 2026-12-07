package io.github.sabopura.violatv.hooks

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.sabopura.violatv.registry.Control
import io.github.sabopura.violatv.registry.Feature
import io.github.sabopura.violatv.registry.Group
import io.github.sabopura.violatv.registry.Mismatch
import io.github.sabopura.violatv.registry.Restart
import io.github.sabopura.violatv.registry.Text
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

/**
 * Q11b-2: every pair of hook shapes on one method, in either order, from two features and from one. A pair either goes
 * in with each hook where it meant to be, or the later is refused before anything of it is injected: a hook that moves
 * the method's instructions never comes with one that counts them ([Hook.ReplaceCalls.at], [Hook.ReplaceResult.anchor]),
 * whichever goes first.
 */
class HookPairTest {
    private fun feature(id: String) = Feature(
        id, Group.ADS, Text("T", "題"), Text("D", "す"), Text("N", "な"), emptyList(), Control.SWITCH, true, Restart.NONE, Mismatch.SKIP,
    )

    /** A shape of hook on LApp;->mixed: the first of a pair replaces toString's calls (at: its second), the second hashCode's. */
    private class Shape(val name: String, val make: (first: Boolean) -> Hook)

    private val shapes = listOf(
        Shape("SkipIf") { Hook.SkipIf(Ext(EXT, "skip"), listOf(Arg.This), Result.Null) },
        Shape("ReplaceReturn") { Hook.ReplaceReturn(Ext(EXT, "same")) },
        Shape("ReplaceResult") { Hook.ReplaceResult(4, Ext(EXT, "same")) },
        Shape("ReplaceCalls") { first -> if (first) Hook.ReplaceCalls(TO_STRING, Ext(EXT, "text")) else Hook.ReplaceCalls(HASH_CODE, Ext(EXT, "hash")) },
        Shape("ReplaceCalls at") { first ->
            if (first) Hook.ReplaceCalls(TO_STRING, Ext(EXT, "text"), at = 7) else Hook.ReplaceCalls(HASH_CODE, Ext(EXT, "hash"), at = 5)
        },
        Shape("ReplaceCalls with this") { first ->
            if (first) Hook.ReplaceCalls(TO_STRING, Ext(EXT, "textOf"), withThis = true)
            else Hook.ReplaceCalls(HASH_CODE, Ext(EXT, "hashOf"), withThis = true)
        },
        Shape("ReplaceCalls with this at") { first ->
            if (first) Hook.ReplaceCalls(TO_STRING, Ext(EXT, "textOf"), at = 7, withThis = true)
            else Hook.ReplaceCalls(HASH_CODE, Ext(EXT, "hashOf"), at = 5, withThis = true)
        },
    )

    /** The calls LApp;->mixed makes, in order, once [hooks] (each a ReplaceCalls) went in. */
    private fun expectedCalls(vararg hooks: Hook.ReplaceCalls): List<String> {
        val original = listOf(1 to HASH_CODE, 3 to TO_STRING, 5 to HASH_CODE, 7 to TO_STRING)
        return original.map { (index, call) ->
            hooks.firstOrNull { it.target == call && (it.at == null || it.at == index) }?.ext?.name
                ?: call.substringAfter("->").substringBefore("(")
        }
    }

    private fun calls(host: TestHost) = host.method(APP, "mixed").instructions.mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name
    }

    @Test
    fun `every pair of hook shapes on one method goes in right or is refused whole`() {
        val outcomes = mutableListOf<String>()
        for (a in shapes) for (b in shapes) for (together in listOf(false, true)) {
            Ledger.reset()
            val host = TestHost(EXT_CLASS, APP_CLASS)
            val first = a.make(true)
            val second = b.make(false)
            val pair = "${a.name} then ${b.name}"
            val before: Int
            if (together) {
                before = host.method(APP, "mixed").instructions.size
                host.applyFeature(feature("ads.a")) {
                    hook(host.method(APP, "mixed"), first)
                    hook(host.method(APP, "mixed"), second)
                }
            } else {
                host.applyFeature(feature("ads.a")) { hook(host.method(APP, "mixed"), first) }
                assertEquals(emptyMap(), Ledger.skippedFeatures, pair)
                before = host.method(APP, "mixed").instructions.size
                host.applyFeature(feature("ads.b")) { hook(host.method(APP, "mixed"), second) }
            }
            val refused = Ledger.skippedFeatures.values.singleOrNull()
            if (refused == null) {
                assertEquals(2, Ledger.recorded.size, pair)
                assertEquals(expectedCalls(first as Hook.ReplaceCalls, second as Hook.ReplaceCalls), calls(host), pair)
                outcomes += "$pair: both"
            } else {
                assertContains(refused, "hooks LApp;->mixed", message = pair)
                assertEquals(before, host.method(APP, "mixed").instructions.size, "$pair: nothing of the refused hook injected")
                outcomes += "$pair: refused"
            }
        }
        // Only calls of different methods share one; a call kept by its place never shares it with a hook that moves code.
        assertEquals(shapes.size * shapes.size * 2, outcomes.size)
        val both = outcomes.filter { it.endsWith(": both") }.map { it.substringBefore(":") }
        assertEquals(
            listOf(
                "ReplaceCalls then ReplaceCalls", "ReplaceCalls then ReplaceCalls at", "ReplaceCalls then ReplaceCalls with this",
                "ReplaceCalls then ReplaceCalls with this at", "ReplaceCalls at then ReplaceCalls", "ReplaceCalls at then ReplaceCalls at",
                "ReplaceCalls with this then ReplaceCalls", "ReplaceCalls with this then ReplaceCalls with this",
                "ReplaceCalls with this at then ReplaceCalls",
            ).flatMap { listOf(it, it) },
            both,
        )
    }
}

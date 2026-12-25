/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class InboxRowPlanTest {
    @Test fun distinguishesPreviewFromTitleRegardlessOfNamesOrOrder() {
        val calls = linkedMapOf("other" to emptyList(), "title" to listOf("a"), "body" to List(7) { "b" })
        assertEquals("body" to "b", InboxRowPlan.preview(calls))
        assertEquals("body" to "b", InboxRowPlan.preview(calls.entries.reversed().associate { it.toPair() }))
    }

    @Test fun rejectsMissingOrAmbiguousBodiesAndUnrelatedDelegates() {
        val body = listOf("b", "b")
        for (calls in listOf(
            mapOf("title" to listOf("a"), "trampoline" to emptyList()),
            mapOf("title" to listOf("a"), "mixed" to listOf("a", "b")),
            mapOf("title" to listOf("a"), "first" to body, "second" to body),
            mapOf("title" to listOf("b"), "first" to body), mapOf("first" to body),
        )) assertFailsWith<IllegalStateException> { InboxRowPlan.preview(calls) }
    }

    @Test fun allConsumerOrdersInstallEachCallbackOnce() {
        for (order in listOf("ctd", "cdt", "tcd", "tdc", "dct", "dtc", "t", "c", "d", "ct")) {
            val code = mutableListOf("original", "return")
            for (consumer in order) {
                val compact = consumer == 'd'
                val callback = if (compact) "density" else "preview"
                InboxRowPlan.insertionIndex(compact, callback in code, code.size)?.let { code.add(it, callback) }
            }
            assertEquals(listOfNotNull("original", "preview".takeUnless { order == "d" },
                "density".takeIf { 'd' in order }, "return"), code)
        }
    }
}

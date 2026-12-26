package io.github.ayushtnm.microg.dex

import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.util.MethodUtil
import io.github.ayushtnm.microg.core.since19
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import io.github.ayushtnm.microg.dex.CodeSites as Release

/**
 * The raw code_item headers of the actual written output against the input, over every member of every DEX file in
 * both directions (CONTRACT G1 *Writer-derived outs of relocated unmapped methods*, ruling bytecode-8 §5). The token
 * view does not hold raw outs or ins, so this is their guard.
 */
class CodeRawDexTest {
    private val input: Map<String, RawEntry> by lazy { rawTable(DexHarness.input) }
    private val output: Map<String, RawEntry> by lazy { rawTable(DexHarness.output.classes) }

    private fun outputMethod(rule: OutsRule): Method = DexHarness.output.classes.getValue(rule.type).second.methods.single { memberKey(it) == rule.member }

    /** Test 1: raw outs (and registers, ins, tries, units) equal the input except exactly the frozen rules. */
    @Test
    fun rawOutsMatchInputExceptFrozenList() {
        assertEquals(listOf("classes.dex", "classes3.dex", "classes4.dex", "classes5.dex", RawOuts.RELOCATED_DEX), DexHarness.output.dexNames.sorted())
        assertEquals(emptyList<String>(), RawOuts.findings(input, output))

        // The raw outs differences found are exactly the frozen differing rules.
        val differing =
            input.keys.filter { key -> output[key]?.raw != null && input.getValue(key).raw != null && input.getValue(key).raw!!.outs != output.getValue(key).raw!!.outs }.sorted()
        val allowed = RawOuts.RULES.filter { it.input != null && it.input != it.output }.map { it.key }.sorted()
        assertEquals(allowed, differing)
        assertEquals(since19(15, 14), differing.size) // A1, A3 and A7 again retain their upstream frames.

        RawOuts.OUTPUT_DEXES.forEach { dex ->
            val inputMembers = input.values.filter { it.dex == dex }
            val outputMembers = output.values.filter { it.dex == dex }
            println("RAW-COVERAGE $dex input members=${inputMembers.size} code=${inputMembers.count { it.raw != null }} output members=${outputMembers.size} code=${outputMembers.count { it.raw != null }}")
        }
        println("RAW-COVERAGE total input members=${input.size} code=${input.values.count { it.raw != null }} output members=${output.size} code=${output.values.count { it.raw != null }}")
        println("RAW-COVERAGE input->output compared=${input.keys.count { it in output }} output->input compared=${output.keys.count { it in input }} added=${output.keys.count { it !in input }}")
        differing.forEach { key ->
            val rule = RawOuts.RULES.single { it.key == key }
            println("RAW-OUTS-DIFF ${rule.kind} $key ${input.getValue(key).dex}->${output.getValue(key).dex} ${input.getValue(key).raw!!.outs}->${output.getValue(key).raw!!.outs}")
        }
        RawOuts.ADDED.forEach { println("RAW-OUTS-ADDED ${it.key} ${output.getValue(it.key).dex} outs=${output.getValue(it.key).raw!!.outs}") }

        // The added members' raw headers hold their pinned values, and the raw reads agree with dexlib2's decode.
        assertEquals(listOf(Triple(7, 1, 3), Triple(5, 2, 4), Triple(10, 5, 3), Triple(6, 2, 2), Triple(4, 2, 2), Triple(6, 2, 2), Triple(3, 2, 2), Triple(9, 4, 5), Triple(6, 2, 3), Triple(3, 2, 2), Triple(6, 4, 3), Triple(3, 2, 2), Triple(4, 1, 3)), RawOuts.ADDED.map { Triple(it.registers, it.ins, it.output) })
        RawOuts.ADDED.forEach { rule ->
            val method = outputMethod(rule)
            val raw = rawCode(method)!!
            assertEquals(rule.key, output.getValue(rule.key).raw, raw)
            assertEquals("${rule.key} raw registers", rule.registers, raw.registers)
            assertEquals("${rule.key} raw ins", rule.ins, raw.ins)
            assertEquals("${rule.key} raw outs", rule.output, raw.outs)
            rule.tries?.let { assertEquals("${rule.key} raw tries", it, raw.tries) }
            assertEquals("${rule.key} dexlib2 registers", method.implementation!!.registerCount, raw.registers)
            assertEquals("${rule.key} dexlib2 parameter registers", MethodUtil.getParameterRegisterCount(method), raw.ins)
            println("RAW-ADDED-HEADER ${rule.key} registers=${raw.registers} ins=${raw.ins} outs=${raw.outs} tries=${raw.tries} units=${raw.units}")
        }
    }

    /** Test 2: each of the five has its pinned values, writer-derived from the unchanged body; all else is exact. */
    @Test
    fun relocatedUnmappedOutsAreWriterDerived() {
        assertEquals(5, RawOuts.RELOCATED.size)
        RawOuts.RELOCATED.forEach { rule ->
            val before = DexHarness.inputMethod(rule.type, rule.member)
            val after = outputMethod(rule)
            assertEquals(rule.key, rule.sourceDex, DexHarness.input.getValue(rule.type).first)
            assertEquals(rule.key, RawOuts.RELOCATED_DEX, DexHarness.output.classes.getValue(rule.type).first)
            val a = rawCode(before)!!
            val b = rawCode(after)!!
            assertEquals("${rule.key} raw input outs", rule.input, a.outs)
            assertEquals("${rule.key} raw output outs", rule.output, b.outs)

            val invokeIn = instructions(before).mapNotNull(::invokeWords).maxOrNull() ?: 0
            val invokeOut = instructions(after).mapNotNull(::invokeWords).maxOrNull() ?: 0
            val filledIn = instructions(before).mapNotNull(::filledNewArrayWords).maxOrNull() ?: 0
            assertEquals("${rule.key} output outs = max invoke words", invokeOut, b.outs)
            assertEquals("${rule.key} invoke words unchanged", invokeIn, invokeOut)
            assertEquals("${rule.key} input outs = max(invoke, filled-new-array) words", maxOf(invokeIn, filledIn), a.outs)
            assertTrue("${rule.key} input outs strictly larger", a.outs > b.outs)
            assertTrue("${rule.key} excess from filled-new-array only", filledIn > invokeIn)

            // Every other raw field is equal, and the body equals the input modulo the approved rename rows.
            assertEquals("${rule.key} other raw fields", a.copy(outs = 0), b.copy(outs = 0))
            val body = Body.of(before)
            assertEquals(rule.key, Composer(body).renamed(body, rule.type, rule.member).tokens().joinToString("\n"), methodTokens(after).joinToString("\n"))

            println(
                "RAW-FIVE ${rule.key} ${rule.sourceDex}->${RawOuts.RELOCATED_DEX} raw-in=${a.outs} raw-out=${b.outs} " +
                    "max-invoke-in=$invokeIn max-invoke-out=$invokeOut max-filled-new-array-in=$filledIn renames=${renames(rule.type, rule.member).size} " +
                    "registers=${a.registers}/${b.registers} ins=${a.ins}/${b.ins} tries=${a.tries}/${b.tries} units=${a.units}/${b.units}",
            )
            instructions(before).forEachIndexed { index, instruction ->
                val words = invokeWords(instruction) ?: filledNewArrayWords(instruction) ?: return@forEachIndexed
                println("RAW-FIVE-INSN ${rule.key} $index words=$words ${instructionText(instruction)}")
            }
        }
    }

    /** Placement: exactly the edited classes move, all into classes7.dex, from their pinned sources. */
    @Test
    fun theEditedClassesRelocateToClasses7() {
        val moved = DexHarness.output.classes.filter { (type, located) -> DexHarness.input.getValue(type).first != located.first }
        assertEquals(CodeLedgerDexTest.EDITED.sorted(), moved.keys.sorted())
        assertEquals(since19(86, 88), moved.size)
        assertTrue(moved.values.all { it.first == RawOuts.RELOCATED_DEX })
        val sources = moved.keys.groupingBy { DexHarness.input.getValue(it).first }.eachCount().toSortedMap()
        assertEquals(mapOf("classes.dex" to 10, "classes3.dex" to since19(13, 14), "classes4.dex" to 1, "classes5.dex" to since19(62, 63)), sources)
        RawOuts.RELOCATED.forEach { assertTrue(it.key, it.type in moved) }
        println("RAW-RELOCATION ${moved.size} -> ${RawOuts.RELOCATED_DEX} $sources")
    }

    // Negative controls on copies of the real output table: each must fail with its own specific finding.

    private fun changed(
        key: String,
        change: (RawCode) -> RawCode,
    ): Map<String, RawEntry> = output.toMutableMap().also { table ->
        val entry = table.getValue(key)
        table[key] = entry.copy(raw = change(entry.raw!!))
    }

    private fun assertOnly(
        expected: String,
        table: Map<String, RawEntry>,
    ) = assertEquals(listOf(expected), RawOuts.findings(input, table))

    private fun unlisted(relocated: Boolean): String = output.keys.sorted().first { key ->
        val entry = output.getValue(key)
        key in input && entry.raw != null && key !in RawOuts.RULES.map { it.key } && (entry.dex == RawOuts.RELOCATED_DEX) == relocated
    }

    @Test
    fun aWrongValueForAnyOfTheFiveFails() {
        RawOuts.RELOCATED.forEach { rule ->
            assertOnly("outs/relocated-output ${rule.key} expected ${rule.output} actual ${rule.output + 1}", changed(rule.key) { it.copy(outs = rule.output + 1) })
            // Restored to the input value.
            assertOnly("outs/relocated-output ${rule.key} expected ${rule.output} actual ${rule.input}", changed(rule.key) { it.copy(outs = rule.input!!) })
        }
    }

    @Test
    fun aSixthUnmappedDriftFails() {
        val key = unlisted(relocated = true)
        val raw = output.getValue(key).raw!!
        assertOnly("outs/unlisted-relocated $key ${input.getValue(key).dex}->${RawOuts.RELOCATED_DEX} ${raw.outs}->${raw.outs + 1}", changed(key) { it.copy(outs = it.outs + 1) })
    }

    @Test
    fun anUnexpectedOutsOnAnUnrelocatedClassFails() {
        val key = unlisted(relocated = false)
        val entry = output.getValue(key)
        assertOnly("outs/unlisted-unrelocated $key ${entry.dex}->${entry.dex} ${entry.raw!!.outs}->${entry.raw.outs + 1}", changed(key) { it.copy(outs = it.outs + 1) })
    }

    @Test
    fun aRootOutsDriftFails() {
        RawOuts.ROOTS.forEach { rule ->
            assertOnly("outs/root-output ${rule.key} expected 2 actual 3", changed(rule.key) { it.copy(outs = 3) })
        }
    }

    @Test
    fun aMappedOrAddedOutsDriftFails() {
        (RawOuts.MAPPED + RawOuts.ADDED).forEach { rule ->
            assertOnly("outs/${rule.kind}-output ${rule.key} expected ${rule.output} actual ${rule.output + 1}", changed(rule.key) { it.copy(outs = it.outs + 1) })
        }
        val admit = RawOuts.ADDED.first().key
        assertEquals(listOf("outs/added-absent $admit"), RawOuts.findings(input, output - admit))
    }

    @Test
    fun aMissingMemberFails() {
        val key = unlisted(relocated = false)
        assertOnly("outs/missing $key", output - key)
        val five = RawOuts.RELOCATED.first().key
        assertEquals(listOf("outs/missing $five", "outs/relocated-absent $five"), RawOuts.findings(input, output - five))
    }

    @Test
    fun anExtraMemberFails() {
        val extra = rawKey(Release.LOGIN, "onExtra()V")
        assertOnly("outs/extra $extra", output + (extra to RawEntry(RawOuts.RELOCATED_DEX, RawCode(1, 1, 0, 0, 1))))
    }

    @Test
    fun aSkippedDexFails() {
        val skipped = output.filterValues { it.dex != "classes6.dex" }
        val findings = RawOuts.findings(input, skipped)
        assertEquals("outs/dex-uncovered output classes6.dex", findings.first())
        assertEquals(input.values.count { it.dex == "classes6.dex" }, findings.count { it.startsWith("outs/missing ") })
        assertEquals(1 + input.values.count { it.dex == "classes6.dex" }, findings.size)
    }

    @Test
    fun aSkippedInputDexFails() {
        val skipped = input.filterValues { it.dex != "classes6.dex" }
        val findings = RawOuts.findings(skipped, output)
        assertEquals("outs/dex-uncovered input classes6.dex", findings.first())
        assertEquals(input.values.count { it.dex == "classes6.dex" }, findings.count { it.startsWith("outs/extra ") })
        assertEquals(1 + input.values.count { it.dex == "classes6.dex" }, findings.size)
    }

    @Test
    fun aWrongInputValueForAnyRuleFails() {
        (RawOuts.ROOTS + RawOuts.MAPPED + RawOuts.RELOCATED).forEach { rule ->
            val pinned = rule.input!!
            val table =
                input.toMutableMap().also { copy ->
                    val entry = copy.getValue(rule.key)
                    copy[rule.key] = entry.copy(raw = entry.raw!!.copy(outs = pinned + 1))
                }
            assertEquals(listOf("outs/${rule.kind}-input ${rule.key} expected $pinned actual ${pinned + 1}"), RawOuts.findings(table, output))
        }
    }

    @Test
    fun rawHeaderDriftFails() {
        val key = unlisted(relocated = true)
        assertOnly("raw/registers $key ${output.getValue(key).raw!!.registers}->${output.getValue(key).raw!!.registers + 1}", changed(key) { it.copy(registers = it.registers + 1) })
        assertOnly("raw/ins $key ${output.getValue(key).raw!!.ins}->${output.getValue(key).raw!!.ins + 1}", changed(key) { it.copy(ins = it.ins + 1) })
        assertOnly("raw/tries $key ${output.getValue(key).raw!!.tries}->${output.getValue(key).raw!!.tries + 1}", changed(key) { it.copy(tries = it.tries + 1) })
        assertOnly("raw/units $key ${output.getValue(key).raw!!.units}->${output.getValue(key).raw!!.units + 1}", changed(key) { it.copy(units = it.units + 1) })
        val five = RawOuts.RELOCATED.last().key
        assertOnly("raw/units $five ${output.getValue(five).raw!!.units}->${output.getValue(five).raw!!.units + 1}", changed(five) { it.copy(units = it.units + 1) })
        assertOnly("raw/ins $five ${output.getValue(five).raw!!.ins}->${output.getValue(five).raw!!.ins + 1}", changed(five) { it.copy(ins = it.ins + 1) })
    }

    @Test
    fun anAddedLoginInsDriftFails() {
        val admit = RawOuts.ADDED.single { it.member == Release.ADMIT }.key
        assertOnly("raw/added-ins $admit expected 1 actual 2", changed(admit) { it.copy(ins = 2) })
    }

    @Test
    fun anAddedGInsDriftFails() {
        val g = RawOuts.ADDED.single { it.member == Release.GCM_G }.key
        assertOnly("raw/added-ins $g expected 4 actual 5", changed(g) { it.copy(ins = 5) })
    }

    @Test
    fun anAddedRegistersOrTriesDriftFails() {
        val admit = RawOuts.ADDED.single { it.member == Release.ADMIT }.key
        val g = RawOuts.ADDED.single { it.member == Release.GCM_G }.key
        assertOnly("raw/added-registers $admit expected 7 actual 8", changed(admit) { it.copy(registers = 8) })
        assertOnly("raw/added-registers $g expected 9 actual 10", changed(g) { it.copy(registers = 10) })
        assertOnly("raw/added-tries $admit expected 0 actual 1", changed(admit) { it.copy(tries = 1) })
    }

    @Test
    fun anOmittedRuleFails() {
        RawOuts.RELOCATED.forEach { rule ->
            val key = rule.key
            val findings = RawOuts.findings(input, output, RawOuts.RULES - rule)
            assertEquals(listOf("outs/unlisted-relocated $key ${rule.sourceDex}->${RawOuts.RELOCATED_DEX} ${rule.input}->${rule.output}"), findings)
        }
    }
}

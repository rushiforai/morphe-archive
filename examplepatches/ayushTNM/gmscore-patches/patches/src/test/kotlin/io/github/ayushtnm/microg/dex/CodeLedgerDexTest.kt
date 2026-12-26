package io.github.ayushtnm.microg.dex

import io.github.ayushtnm.microg.core.Namespace
import io.github.ayushtnm.microg.core.StandardInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.MessageDigest
import io.github.ayushtnm.microg.dex.CodeSites as Release

/**
 * The immutable expectations against the frozen inventory (a cross-check, not the oracle) and against an
 * independent decode of the input APK; the logical after counts and relocation of the actual output.
 */
class CodeLedgerDexTest {
    private val ledger: Json by lazy { Json.parse(StandardInput.inventory("sites.json").readText()) }

    @Test
    fun sitesAreTheFrozenLedgerRows() {
        assertEquals(StandardInput.release.sha256, ledger.getString("inputSha256"))
        val rows = ledger.getJSONArray("sites")
        assertEquals(rows.length(), Release.SITES.size)
        (0 until rows.length()).forEach { index ->
            val row = rows.getJSONObject(index)
            val site = Release.SITES[index]
            assertEquals(row.getString("dex"), site.dex)
            assertEquals(row.getString("class"), site.type)
            assertEquals(row.getString("member"), site.member)
            assertEquals(row.getString("kind"), site.kind)
            assertEquals(row.getInt("ordinal"), site.ordinal)
            assertEquals(row.getString("locator"), site.locator)
            assertEquals(row.getString("before"), site.before)
            assertEquals(row.getString("after"), site.after)
            assertEquals(row.getString("decision") == "rename", site.rename)
        }
    }

    @Test
    fun domainAndBeforeCountsAreTheFrozenLedger() {
        val counts = ledger.getJSONArray("counts")
        val domain = (0 until counts.length()).map { counts.getJSONObject(it).getString("value") }.toSortedSet()
        assertEquals(domain, Release.DOMAIN.toSortedSet())
        assertEquals(114, Release.DOMAIN.size)
        val before =
            (0 until counts.length()).map { counts.getJSONObject(it) }
                .filter { it.getString("kind") in Release.PHYSICAL_KINDS && it.getInt("before") > 0 }
                .associate { countKey(it.getString("dex"), it.getString("kind"), it.getString("value")) to it.getInt("before") }
        assertEquals(before, Release.BEFORE_COUNTS)
    }

    /** The baseline and partition, rescanned from the APK's own six DEX files. */
    @Test
    fun beforeCountsAndPartitionMatchAnIndependentScan() {
        val counts = HashMap<String, Int>()
        val holders = HashMap<String, String>()
        DexHarness.input.forEach { (type, source) ->
            val (dex, classDef) = source
            physicalUses(classDef).filter { it.second in Release.DOMAIN }.forEach { (kind, value) ->
                counts.merge(countKey(dex, kind, value), 1, Int::plus)
                holders[type] = dex
            }
        }
        assertEquals(Release.BEFORE_COUNTS, counts)
        assertEquals(Release.CLASS_DEX, holders.toSortedMap().toMap())
        Release.CLASS_DEX.forEach { (type, dex) -> assertEquals(dex, DexHarness.input.getValue(type).first) }
    }

    @Test
    fun everyRenameIsANamespaceTarget() {
        Release.SITES.filter { it.rename && it.kind != "constructed" }.forEach { assertEquals(it.toString(), Namespace.dexTargets[it.before], it.after) }
        Release.SITES.filter { !it.rename }.forEach { assertEquals(it.before, it.after) }
        assertTrue(Release.SITES.containsAll(Release.ERASED_SITES))
    }

    @Test
    fun fingerprintsAreTheDecodedInput() {
        Release.FINGERPRINTS.forEach { (type, member, expected) -> assertEquals("$type->$member", expected, fingerprint(DexHarness.inputMethod(type, member))) }
        assertEquals(18, Release.FINGERPRINTS.size)
    }

    /** Restore the personal type load and remove the notification permission from the Phase 1 counts. */
    @Test
    fun afterCountsMatchTheLedger() {
        val output = DexHarness.output
        val observed = HashMap<String, Int>()
        output.classes.forEach { (type, located) ->
            physicalUses(located.second).filter { it.second in Release.DOMAIN }.forEach { (kind, value) ->
                val dex = Release.CLASS_DEX[type] ?: DexHarness.input[type]?.first ?: "?"
                observed.merge(countKey(dex, kind, value), 1, Int::plus)
            }
        }
        val counts = ledger.getJSONArray("counts")
        val expected =
            (0 until counts.length()).map { counts.getJSONObject(it) }
                .filter { it.getString("kind") in Release.PHYSICAL_KINDS && it.getInt("after") > 0 }
                .associate { countKey(it.getString("dex"), it.getString("kind"), it.getString("value")) to it.getInt("after") }
        val notification = countKey("classes5.dex", "const-string", "app.revanced.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE")
        assertEquals(1, expected[notification])
        val personal = countKey("classes5.dex", "const-string", "app.revanced")
        assertEquals((expected - notification + (personal to expected.getValue(personal) + 1)).toSortedMap(), observed.toSortedMap())
    }

    /** Every surviving site keeps its locator in the output: keeps hold their value, renames their target, sinks are intact. */
    @Test
    fun sitesHoldTheirAfterValuesInTheOutput() {
        val output = DexHarness.output
        val view = CodeObservation(output.classes.values.map { it.second })
        Release.SITES.filter { it !in Release.ERASED_SITES }.forEach { site ->
            when (site.kind) {
                "const-string" -> {
                    val index = outputIndex(site, instructionIndex(site.locator))
                    val text = instructionText(instructions(view.method(site.type, site.member)!!)[index])
                    assertTrue("$site: $text", text.startsWith("const-string") && text.endsWith(" " + referenceQuoted(site.after)))
                }
                "static-value" -> assertEquals(1, view.fields(site.type, site.member).count { valueText(it.initialValue!!) == referenceQuoted(site.after) })
                "annotation" -> {
                    val values = view.classDef(site.type)!!.annotations.flatMap { a -> a.elements.map { valueText(it.value) } }
                    assertTrue(site.toString(), referenceQuoted(site.after) in values)
                }
                "constructed" -> {
                    val text = instructionText(instructions(view.method(site.type, site.member)!!)[instructionIndex(site.locator)])
                    assertEquals(Release.SINKS[site.type], text)
                }
                "split" -> {
                    val at = site.locator.split("/")[1].toInt()
                    assertEquals("const-string v6 " + referenceQuoted(site.after), instructionText(instructions(view.method(site.type, site.member)!!)[at]))
                }
            }
        }
    }

    /** The output index of input [index] in the composed maps that shift indexes; identity elsewhere. */
    private fun outputIndex(
        site: Site,
        index: Int,
    ): Int = when {
        site.type == Release.LOGIN && site.member == Release.A2 -> index + 5
        site.type == Release.CLIENT && site.member == Release.CLIENT_MEMBER ->
            Release.CLIENT_ADDED.let { added ->
                index + (if (index >= 16) 1 else 0) + (if (index >= 170 + added) 36 else 0) + (if (index >= 183 + added) 1 else 0) + (if (index >= 198 + added) 1 else 0)
            }
        site.type == Release.ACCOUNT_PROVIDER && site.member == Release.PROVIDER_CALL -> index + (if (index >= 21) 2 else 0) + (if (index >= 57) 7 else 0) + (if (index >= 70) 8 else 0)
        site.type == Release.SERVICE && site.member == Release.GCM_S1 -> index + if (index >= 221) 1 else 0
        site.type == Release.LOOKUP && site.member == Release.GCM_K1 -> index + if (index >= 38) 3 else 0
        Release.SITES.any { it.kind == "split" && it.type == site.type && it.member == site.member } -> index + if (index >= 141) 1 else 0
        else -> index
    }

    private fun referenceQuoted(value: String) = valueText(com.android.tools.smali.dexlib2.immutable.value.ImmutableStringEncodedValue(value))

    /**
     * Placement: only edited classes may move. Prints the relocation prediction (edited class, source DEX, written DEX)
     * so per-DEX profile parts are predictable from verified placement.
     */
    @Test
    fun onlyEditedClassesRelocate() {
        val output = DexHarness.output
        val moved = output.classes.filter { (type, located) -> DexHarness.input.getValue(type).first != located.first }
        println("DEX-NAMES ${output.dexNames}")
        val edited = EDITED
        moved.keys.sorted().forEach { println("RELOCATED $it ${DexHarness.input.getValue(it).first} -> ${moved.getValue(it).first}") }
        edited.sorted().forEach { println("EDITED $it ${DexHarness.input.getValue(it).first} -> ${output.classes.getValue(it).first}") }
        assertTrue((moved.keys - edited).toString(), (moved.keys - edited).isEmpty())
        val digest = MessageDigest.getInstance("SHA-256")
        edited.sorted().forEach { digest.update("$it ${output.classes.getValue(it).first}\n".toByteArray()) }
        println("EDITED-PLACEMENT-SHA256 " + digest.digest().joinToString("") { "%02x".format(it) })
    }

    companion object {
        /** Every class the stage edits: renamed sites, route, login-off, W, GCM, version and legacy visibility. */
        val EDITED: Set<String> =
            Release.SITES.filter { it.rename && it.kind != "constructed" && it !in Release.ERASED_SITES }.map { it.type }.toSet() +
                setOf(Release.ABOUT, Release.LOGIN_CALLBACK, Release.HISTORY, Release.CLIENT, Release.SHARING, Release.AUTHENTICATOR, Release.LOGIN, Release.PAYMENT, Release.SERVICE, Release.LOOKUP) +
                Release.PUSH.map { it.first }
    }
}

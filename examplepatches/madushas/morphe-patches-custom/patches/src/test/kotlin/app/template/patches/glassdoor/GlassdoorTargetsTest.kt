package app.template.patches.glassdoor

import app.morphe.patcher.patch.ApkFileType
import app.template.patches.glassdoor.pairip.glassdoorPairIpResourceDir
import app.template.patches.shared.Constants.GLASSDOOR_COMPATIBILITY
import java.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GlassdoorTargetsTest {
    @Test
    fun `compatibility targets the analyzed Glassdoor builds`() {
        assertEquals("com.glassdoor.app", GLASSDOOR_COMPATIBILITY.packageName)
        assertEquals(ApkFileType.APKS, GLASSDOOR_COMPATIBILITY.apkFileType)
        val targets = GLASSDOOR_COMPATIBILITY.targets.associateBy { it.version }
        assertEquals(setOf("13.15.1", "13.16.0", "13.18.1"), targets.keys)
        val target = targets.getValue("13.18.1")
        assertTrue(target.versionCodes.orEmpty().containsValue(125682))
        assertEquals(32, target.minSdk)
        assertEquals(
            "417fbc259ee23a858641efaed3229cdca31cd9b514086c91fbe041b5c15fa952",
            GLASSDOOR_COMPATIBILITY.signatures.orEmpty().single(),
        )
        assertTrue(targets.getValue("13.16.0").versionCodes.orEmpty().containsValue(125340))
        assertTrue(targets.getValue("13.15.1").versionCodes.orEmpty().containsValue(125125))
    }

    @Test
    fun `13_18_1 selects its own PairIP holder capture`() {
        assertEquals("glassdoor-13.18.1", glassdoorPairIpResourceDir("13.18.1"))
        assertEquals("glassdoor", glassdoorPairIpResourceDir("13.16.0"))
        assertEquals("glassdoor", glassdoorPairIpResourceDir("13.15.1"))
        assertEquals("glassdoor", glassdoorPairIpResourceDir(null))
    }

    @Test
    fun `13_18_1 capture bakes the VM strings and method bindings for its holders`() {
        val holders = readCapture("glassdoor-13.18.1")
        assertEquals(35, holders.size)
        val allBody = holders.values.joinToString("\n")
        val strings = Regex("""sput-object v0, L[^;]+;->(\w+):Ljava/lang/String;""")
            .findAll(allBody).count()
        val methods = Regex("""sput-object v0, L[^;]+;->(\w+):Ljava/lang/reflect/Method;""")
            .findAll(allBody).count()
        assertEquals(1549, strings)
        assertEquals(3, methods)

        val regexHolder = holders.getValue("Lkotlin/sequences/oPQ/xXtqHqiKmyB;")
        assertTrue(
            "ahp.<clinit> needs xXtqHqiKmyB.KrQmdfo populated before Pattern.compile",
            regexHolder.contains(expectedPatternLine()) &&
                regexHolder.contains("sput-object v0, Lkotlin/sequences/oPQ/xXtqHqiKmyB;->KrQmdfo:Ljava/lang/String;"),
        )
        for (field in listOf("UHyWBVpFjbR", "kJPQpclMfkIARF", "sdRGIt")) {
            assertTrue("missing Method binding $field", allBody.contains("->$field:Ljava/lang/reflect/Method;"))
        }
    }

    @Test
    fun `13_18_1 holder types are disjoint from the legacy 13_16 capture`() {
        val old = readCapture("glassdoor").keys
        val current = readCapture("glassdoor-13.18.1").keys
        assertTrue(
            "13.18.1 holders must not reuse the stale 13.16 capture",
            old.intersect(current).isEmpty(),
        )
        assertFalse(current.isEmpty())
    }

    private fun readCapture(dir: String): Map<String, String> {
        val text = javaClass.getResourceAsStream("/$dir/depairip_methods.tsv")
            ?.bufferedReader()?.use { it.readText() }
            ?: error("missing /$dir/depairip_methods.tsv")
        return text.lineSequence().filter { it.isNotBlank() }.associate { line ->
            val (type, _, encoded) = line.split('\t', limit = 3)
            type to String(Base64.getDecoder().decode(encoded))
        }
    }

    private fun expectedPatternLine(): String =
        "const-string v0, \"\\\\\$\\\\{(.*?)\\\\}\""

}

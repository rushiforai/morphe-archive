package app.template.patches.glassdoor

import java.io.File
import java.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/**
 * Opt-in decoder fixture check for the Glassdoor 13.18.1 PairIP crash fix:
 *
 *   apktool d -f -o /tmp/glassdoor-13.18.1 <base.apk>
 *   GLASSDOOR_DECODED=/tmp/glassdoor-13.18.1 ./gradlew :patches:test --tests '*Glassdoor*'
 *
 * Proves the committed 13.18.1 capture matches the real dex:
 *  - `ahp.<clinit>` reads `xXtqHqiKmyB.KrQmdfo` (the field that was null at runtime),
 *  - every holder baked by the capture exists in this build,
 *  - the three reflective trampolines resolve to real synthetic bridges,
 *  - none of the stale 13.16 holder names are present in 13.18.1.
 */
class GlassdoorPairIpFixtureTest {
    private val decoded: File? = System.getenv("GLASSDOOR_DECODED")
        ?.let(::File)
        ?.takeIf { it.isDirectory }

    private val classesByType: Map<String, String> by lazy {
        val root = decoded ?: return@lazy emptyMap()
        val map = HashMap<String, String>()
        root.walkTopDown()
            .filter { it.isFile && it.extension == "smali" }
            .forEach { file ->
                val text = file.readText()
                val type = Regex("""^\.class[^\n]*?(L[^;\s]+;)""", RegexOption.MULTILINE)
                    .find(text)?.groupValues?.get(1)
                if (type != null) map[type] = text
            }
        map
    }

    private fun capture(dir: String): Map<String, String> {
        val text = javaClass.getResourceAsStream("/$dir/depairip_methods.tsv")
            ?.bufferedReader()?.use { it.readText() }
            ?: error("missing /$dir/depairip_methods.tsv")
        return text.lineSequence().filter { it.isNotBlank() }.associate { line ->
            val (type, _, encoded) = line.split('\t', limit = 3)
            type to String(Base64.getDecoder().decode(encoded))
        }
    }

    @Test
    fun `fixture 13_18_1 ahp clinit reads the captured KrQmdfo regex`() {
        assumeTrue("GLASSDOOR_DECODED not set - fixture verification skipped", decoded != null)
        val ahp = classesByType["Lahp;"]
            ?: error("Lahp; not found in the decoded 13.18.1 fixture")
        assertTrue(ahp.contains("Lkotlin/sequences/oPQ/xXtqHqiKmyB;->KrQmdfo:Ljava/lang/String;"))
        assertFalse(ahp.contains("const-string"))

        val holders = capture("glassdoor-13.18.1")
        val kotlinHolder = holders.getValue("Lkotlin/sequences/oPQ/xXtqHqiKmyB;")
        assertTrue(kotlinHolder.contains(expectedPatternLine()))
        val field = classesByType.getValue("Lkotlin/sequences/oPQ/xXtqHqiKmyB;")
        assertTrue(field.contains(".field public static KrQmdfo:Ljava/lang/String;"))

        // Empty-string holder fields were the secondary crash (URL parser NPE on null).
        val work = holders.getValue("Landroidx/work/impl/diagnostics/iat/JSwpJJkCTTrCKO;")
        assertTrue(work.contains("const-string v0, \"\"\nsput-object v0, Landroidx/work/impl/diagnostics/iat/JSwpJJkCTTrCKO;->gSjIUnACuIODyph:Ljava/lang/String;"))
        assertTrue(work.contains("const-string v0, \"\"\nsput-object v0, Landroidx/work/impl/diagnostics/iat/JSwpJJkCTTrCKO;->aQaHY:Ljava/lang/String;"))
    }

    @Test
    fun `fixture 13_18_1 contains every captured holder and none of the stale ones`() {
        assumeTrue("GLASSDOOR_DECODED not set - fixture verification skipped", decoded != null)
        val current = capture("glassdoor-13.18.1").keys
        val stale = capture("glassdoor").keys
        assertEquals(35, current.size)
        assertTrue("missing holders: ${current.filter { it !in classesByType }}", classesByType.keys.containsAll(current))
        assertTrue(
            "13.18.1 fixture unexpectedly still has a 13.16 holder: ${stale.intersect(classesByType.keys)}",
            stale.intersect(classesByType.keys).isEmpty(),
        )
    }

    @Test
    fun `fixture 13_18_1 has the three synthetic bridges used by Method bindings`() {
        assumeTrue("GLASSDOOR_DECODED not set - fixture verification skipped", decoded != null)
        val app = classesByType.getValue("Lcom/glassdoor/app/MainApplication;")
        assertTrue(app.contains(".method public static synthetic onCreate\$4hwIUwEG("))
        val activity = classesByType.getValue("Lcom/glassdoor/app/presentation/ui/MainActivity;")
        assertTrue(activity.contains(".method public static synthetic z\$4B70bQJY("))
        assertTrue(activity.contains(".method public static synthetic A\$LUAFiHur("))
    }

    private fun expectedPatternLine(): String =
        "const-string v0, \"\\\\\$\\\\{(.*?)\\\\}\""

}

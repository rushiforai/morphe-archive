import app.template.patches.shared.misc.gms.GMS_CORE_PACKAGE
import app.template.patches.shared.misc.gms.GMS_CORE_VENDOR_GROUP_ID
import app.template.patches.shared.misc.gms.OLD_GMS_CORE_PACKAGE
import app.template.patches.shared.misc.gms.gmsContentUriReplacement
import app.template.patches.shared.misc.gms.gmsStringReplacements
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File

/**
 * "GmsCore support" writes the names MicroG really answers to (no APK needed). The recorded
 * interface is read from a MicroG release by .github/scripts/check_microg.py, which also runs daily (from main)
 * against the newest ones: patch = record here, record = MicroG there (docs/microg.md).
 */
class MicroGInterfaceTest {
    private val record = File(repoRoot(), ".github/scripts/microg-interface.json").readText()

    private fun text(key: String) = Regex("\"$key\": \"([^\"]+)\"").find(record)!!.groupValues[1]

    private fun names(key: String) = Regex("\"$key\": \\[([^\\]]*)]").find(record)!!.groupValues[1]
        .let { list -> Regex("\"([^\"]+)\"").findAll(list).map { it.groupValues[1] }.toList() }

    @Test
    fun `the patch targets the recorded MicroG`() {
        assertEquals(text("vendor"), GMS_CORE_VENDOR_GROUP_ID)
        assertEquals("${text("vendor")}.android.gms", GMS_CORE_PACKAGE)
        assertEquals(MICROG_PACKAGE, GMS_CORE_PACKAGE)
    }

    // The app smoke tests check the built extension, but they need APKs and so do not run in CI.
    @Test
    fun `the extension looks for the same packages`() {
        val source = File(repoRoot(), "extensions/gmscore/src/main/java/app/template/extension/gmscore/GmsCoreSupport.java").readText()
        fun constant(name: String) = Regex("String $name = \"([^\"]+)\"").find(source)!!.groupValues[1]
        assertEquals(GMS_CORE_PACKAGE, constant("MICROG_PACKAGE"))
        assertEquals(OLD_GMS_CORE_PACKAGE, constant("OLD_MICROG_PACKAGE"))
    }

    @Test
    fun `every recorded name is rewritten to the one MicroG declares`() {
        val replacements = gmsStringReplacements()
        val recorded = names("actions") + names("permissions") + names("authorities")
        assertTrue(recorded.size > 200, "only ${recorded.size} names recorded")
        val wrong = recorded.filter { replacements[it] != it.replace("com.google", text("vendor")) }
        assertTrue(wrong.isEmpty(), "not rewritten to MicroG's name: $wrong")
        for (authority in names("authorities")) {
            assertEquals(
                "content://${authority.replace("com.google", text("vendor"))}/x",
                gmsContentUriReplacement("content://$authority/x"),
            )
        }
    }

    @Test
    fun `no name of the old MicroG is written into an app`() {
        assertTrue(gmsStringReplacements().values.none { it.startsWith("app.revanced") })
    }
}

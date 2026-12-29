package app.template.patches.pdb

import app.template.patches.pdb.login.PDB_GOOGLE_SIGNIN_ANCHOR_STRINGS
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

/**
 * Opt-in fixture verification against the decoded Pdb 2.145.0 base APK
 * (`PDB_DECODED=<apktool output dir> ./gradlew :patches:test --tests '*Pdb*'`).
 * The fixture stays local and is never committed.
 */
class PdbFixtureTest {
    private val decoded: File? = System.getenv("PDB_DECODED")
        ?.let(::File)
        ?.takeIf { it.isDirectory }

    private fun findFile(suffix: String): File? =
        decoded?.walkTopDown()?.firstOrNull {
            it.isFile && it.path.replace('\\', '/').endsWith(suffix)
        }

    @Test
    fun `fixture keeps classic SignInHubActivity manifest and availability anchors`() {
        assumeTrue("PDB_DECODED not set - fixture verification skipped", decoded != null)
        val manifest = findFile("/AndroidManifest.xml")
            ?: error("AndroidManifest.xml not found under ${decoded!!.path}")
        val manifestText = manifest.readText()
        assertTrue(manifestText.contains("package=\"pdb.app\""))
        assertTrue(manifestText.contains(
            "com.google.android.gms.auth.api.signin.internal.SignInHubActivity",
        ))

        val availability = findFile("/com/google/android/gms/common/a.smali")
            ?: error("R8 availability class not found under ${decoded!!.path}")
        val smali = availability.readText()
        assertTrue(smali.contains(".method public b(ILandroid/content/Context;)I"))
        PDB_GOOGLE_SIGNIN_ANCHOR_STRINGS.forEach { literal ->
            assertTrue("availability anchor '$literal' missing from fixture", smali.contains(literal))
        }
    }
}

import app.template.patches.wenote.nags.WENOTE_AFTER_SAVE
import app.template.patches.wenote.nags.WENOTE_MAIN
import app.template.patches.wenote.nags.WENOTE_RATER
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class WeNoteInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Disable nags stops the rating prompt and the sync reminder`() {
        val root = repoRoot()
        val apk = File(root, "apks/wenote/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "com.yocto.wenote", version = "6.95",
            patchNames = setOf("Disable nags"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        val rating = classes.theMethod("rating dialog") { WENOTE_RATER in it.strings() }
        assertAnswersFalse("rating dialog", rating)
        val afterSave = classes.theMethod("after a save") { it.returnType == "V" && it.strings().containsAll(WENOTE_AFTER_SAVE) }
        assertInserted("after a save", afterSave, mapOf(0 to listOf("return-void")))

        // Stock: the only thing a save asks before the sync reminder is the rating dialog, so nothing else is lost.
        val first = stockOf(afterSave).instructions().first { it.methodRef() != null }.methodRef()!!
        assertTrue(first.definingClass == rating.definingClass && first.name == rating.name, "after a save stock first calls $first")
        assertTrue(afterSave.parameterTypes.single().toString() == WENOTE_MAIN, "parameters")
    }
}

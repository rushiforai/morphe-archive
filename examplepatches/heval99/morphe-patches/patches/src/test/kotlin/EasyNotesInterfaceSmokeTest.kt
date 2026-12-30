import app.template.patches.easynotes.nags.EASYNOTES_EDITOR
import app.template.patches.easynotes.nags.EASYNOTES_MAIN
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class EasyNotesInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Disable nags stops the popups and keeps the permission request for reminders`() {
        val root = repoRoot()
        val apk = File(root, "apks/easynotes/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "easynotes.notes.notepad.notebook.privatenotes.note", version = "1.3.69.1223",
            patchNames = setOf("Disable nags"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        for (name in listOf("promoteOnEditExit", "whatsNew")) {
            assertInserted(name, classes.theMethod(name) { it.definingClass == EASYNOTES_MAIN && it.name == name }, mapOf(0 to listOf("return-void")))
        }
        assertAnswersFalse("promoteOnExit", classes.theMethod("promoteOnExit") { it.definingClass == EASYNOTES_EDITOR && it.name == "promoteOnExit" })

        // Stock: the reminder dialog asks for the notification permission itself.
        val asks = classes.flatMap { it.methods }.filter { m -> m.instructions().any { it.methodRef()?.name == "requestNotificationPermissionWithDialog" } }
        assertTrue(asks.any { "ReminderAddDialogFragment" in it.definingClass }, "nothing asks for notifications when a reminder is set: ${asks.map { it.definingClass }}")
        // Untouched: the editor passes this answer on to the ad after a note.
        val rate = classes.theMethod("checkRateUs") { it.definingClass.endsWith("/EasyNoteManager;") && it.name == "checkRateUs" }
        assertEquals(stockOf(rate).code(), rate.code(), "checkRateUs")
    }
}

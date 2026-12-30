import app.template.patches.taskito.nags.TASKITO_FEATURES
import app.template.patches.taskito.nags.TASKITO_REVIEW_SHEET
import app.template.patches.taskito.nags.TASKITO_TIPS
import app.template.patches.taskito.nags.isReviewCard
import app.template.patches.taskito.nags.isTimelinePageButton
import app.template.patches.taskito.nags.isTimelinePageState
import app.template.patches.taskito.nags.isWhatsNewCheck
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class TaskitoInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Disable nags stops the tips, the review prompts and the What is new sheet`() {
        val root = repoRoot()
        val apk = File(root, "apks/taskito/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "com.fenchtose.reflog", version = "26.12.3",
            patchNames = setOf("Disable nags"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        val tip = classes.theMethod("tip check") { it.strings().containsAll(TASKITO_TIPS) }
        assertInserted("tip check", tip, mapOf(0 to listOf("sget-object v0 Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;", "return-object v0")))
        // The analytics question is not among the tips this check answers for.
        assertTrue("data_consent" !in stockOf(tip).strings(), "the consent question went with the tips")
        assertInserted("What's new", classes.theMethod("What's new") { it.isWhatsNewCheck() }, mapOf(0 to listOf("return-void")))
        assertInserted("review card", classes.theMethod("review card") { it.isReviewCard() }, mapOf(0 to listOf("return-void")))
        assertInserted(
            "review sheet",
            classes.theMethod("review sheet") { it.returnType == "V" && it.definingClass.startsWith("${TASKITO_FEATURES}user/onboarding/") && it.strings().containsAll(TASKITO_REVIEW_SHEET) },
            mapOf(0 to listOf("return-void")),
        )
        // The introduction's button: reviewEligible is always no, so it goes to the next page.
        val state = classes.single { it.isTimelinePageState() }.type
        assertInserted("timeline page button", classes.theMethod("timeline page button") { it.isTimelinePageButton(state) }, mapOf(6 to listOf("const/4 v2 #0")))
    }
}

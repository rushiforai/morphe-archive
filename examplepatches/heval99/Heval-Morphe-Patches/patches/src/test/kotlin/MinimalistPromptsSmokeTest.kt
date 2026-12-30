import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class MinimalistPromptsSmokeTest {

    @TempDir
    lateinit var workDir: File

    /** Where the config value [key] is read in this method, or null: the index of the key. */
    private fun Method.readOf(key: String, type: String): Int? {
        val insns = instructions()
        return insns.indices.singleOrNull { i ->
            insns[i].stringRef() == key && insns.getOrNull(i + 1)?.methodRef()
                ?.let { it.returnType == type && it.params() == listOf("Ljava/lang/String;") } == true
        }
    }

    @Test
    fun `Disable rating prompts turns off every review, recommend and survey prompt`() {
        assertEquals(true, app.template.patches.minimalist.misc.rating.disableRatingPromptsPatch.default, "Manager default")
        val root = repoRoot()
        val apk = File(root, "apks/minimalist/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "com.qqlabs.minimalistlauncher", version = "2.0.2v243",
            patchNames = setOf("Disable rating prompts", "Enable Premium", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        // The days: overwritten right behind the read, with a number of days that never passes.
        val days = listOf(
            "ASK_FOR_REVIEW_AT_DAY_X", "ASK_FOR_REVIEW_AT_DAY_X_2ND_TIME", "ASK_RECOMMEND_TO_FRIEND_AT_DAY_X", "ASK_FOR_SURVEY_AT_DAY_X",
        ).map { key ->
            val method = classes.theMethod(key) { it.readOf(key, "J") != null }
            val stock = stockOf(method).instructions()
            val result = stockOf(method).readOf(key, "J")!! + 2
            assertEquals(Opcode.MOVE_RESULT_WIDE, stock[result].opcode, key)
            Triple(method, result + 1, "const-wide/32 v${stock[result].registerOf()} #1000000")
        }

        // The switches: off where the fetched value and the value for a missing config (on) come together.
        val switches = listOf("ASK_FOR_REVIEW_AFTER_ADDING_FAVORITE", "ASK_FOR_REVIEW_AFTER_BLOCKING_APP").map { key ->
            val method = classes.theMethod(key) { it.readOf(key, "Z") != null }
            val stock = stockOf(method).instructions()
            val result = stockOf(method).readOf(key, "Z")!! + 2
            assertEquals(listOf(Opcode.MOVE_RESULT, Opcode.GOTO), stock.subList(result, result + 2).map { it.opcode }, key)
            val answered = branchTargetOf(stock, result + 1)
            assertEquals(result + 3, answered, "$key: one instruction sets the value for a missing config")
            assertEquals(stock[result].registerOf(), (stock[result + 2] as OneRegisterInstruction).registerA, "$key: both ways set one register")
            Triple(method, answered, "const/16 v${stock[result].registerOf()} #0")
        }

        // Some prompts share a method: nothing but their lines changed in it.
        (days + switches).groupBy { it.first }.forEach { (method, inserts) ->
            assertInserted("${method.definingClass}->${method.name}", method, inserts.associate { it.second to listOf(it.third) })
        }
    }
}

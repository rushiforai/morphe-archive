import app.template.patches.yahoosports.nags.REVIEW_MANAGER
import app.template.patches.yahoosports.nags.SURVEY_MANAGER
import app.template.patches.yahoosports.tabs.BETTING_TOPIC
import app.template.patches.yahoosports.tabs.DAILY_DRAW_TOPIC
import app.template.patches.yahoosports.tabs.GAMES_TOPIC
import app.template.patches.yahoosports.tabs.WATCH_TOPIC
import com.android.tools.smali.dexlib2.Opcode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class YahooSportsInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Disable nags and Hide main tabs switch off the prompts and every optional tab`() {
        val root = repoRoot()
        val apk = File(root, "apks/yahoosports/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        // Games and Betting are the defaults; Watch is added.
        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "com.yahoo.mobile.client.android.sportacular", version = "12.31.0",
            patchNames = setOf("Disable nags", "Hide main tabs"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            options = mapOf("Hide main tabs" to mapOf("hideWatch" to true)),
        )

        // Survey: both no-argument booleans answer false at once.
        val survey = classes.single { it.type == SURVEY_MANAGER }.methods.filter { it.returnType == "Z" && it.parameterTypes.isEmpty() }
        assertEquals(2, survey.size, "survey enabled and survey shown")
        for (method in survey) {
            val code = method.code()
            assertTrue(Regex("const/4 v(\\d+) #0").matches(code[0]) && code[1] == "return v" + code[0].substringAfter('v').substringBefore(' '), "${method.name}: $code")
            assertEquals(stockOf(method).code(), code.drop(2), "the rest of ${method.name}")
        }
        // Rating prompt: both entry points return at once.
        val review = classes.single { it.type == REVIEW_MANAGER }.methods.filter { m -> m.returnType == "V" && m.strings().any { "eview" in it } && !m.name.startsWith("<") }
        assertEquals(2, review.size, "review entry points: ${review.map { it.name }}")
        review.forEach { assertInserted("review ${it.name}", it, mapOf(0 to listOf("return-void"))) }

        // Tab list: the switch in front of each tab says off (0 for if-eqz, 1 for Daily Draw's if-nez).
        val topics = listOf(WATCH_TOPIC, GAMES_TOPIC, DAILY_DRAW_TOPIC, BETTING_TOPIC)
        val list = classes.theMethod("tab list") { "The number of tabs in bottom navigation is " in it.strings() }
        val stockList = stockOf(list).instructions()
        val listEdits = topics.associate { topic ->
            val at = stockList.indices.single { stockList[it].opcode == Opcode.CONST_CLASS && stockList[it].typeRef() == topic }
            val off = if (stockList[at - 2].opcode == Opcode.IF_NEZ) 1 else 0
            assertEquals(if (topic == DAILY_DRAW_TOPIC) 1 else 0, off, "switch of $topic")
            // Off really skips the tab.
            assertTrue(branchTargetOf(stockList, at - 2) > at, "the switch of $topic does not skip it")
            at - 2 to listOf("const/4 v${stockList[at - 2].registerOf()} #$off")
        }
        assertInserted("tab list", list, listEdits)

        // Page check: a hidden tab's page becomes Home, as when its remote switch is off.
        val resolve = classes.single { it.type == list.definingClass }.methods.single { m ->
            m.implementation != null && m.instructions().any { it.opcode == Opcode.INSTANCE_OF && it.typeRef() == WATCH_TOPIC } &&
                m.parameterTypes.singleOrNull()?.toString() == m.returnType
        }
        val stockResolve = stockOf(resolve).instructions()
        val resolveEdits = topics.associate { topic ->
            val at = stockResolve.indices.single { stockResolve[it].opcode == Opcode.INSTANCE_OF && stockResolve[it].typeRef() == topic }
            val test = (at..at + 14).first { stockResolve[it].opcode == Opcode.IF_NEZ }
            assertEquals(branchTargetOf(stockResolve, at + 1), branchTargetOf(stockResolve, test), "$topic: both tests go on with the next page type")
            assertEquals(Opcode.GOTO, stockResolve[test + 1].opcode, "$topic: off does not lead to Home")
            test to listOf("const/4 v${stockResolve[test].registerOf()} #0")
        }
        assertEquals(4, resolveEdits.size, "one switch per page type")
        assertInserted("page check", resolve, resolveEdits)
    }
}

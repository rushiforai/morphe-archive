import app.template.patches.tv2play.misc.update.TV2PLAY_MAIN_MODEL
import app.template.patches.tv2play.tabs.TV2PLAY_BAR
import app.template.patches.tv2play.tabs.TV2PLAY_TAB
import com.android.tools.smali.dexlib2.Opcode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class Tv2PlayInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Hide main tabs passes over the chosen tabs and Disable update prompts ends the check`() {
        val root = repoRoot()
        val apk = File(root, "apks/tv2play/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "dk.tv2.tv2play", version = "2026.12-1",
            patchNames = setOf("Hide main tabs", "Disable update prompts"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            options = mapOf("Hide main tabs" to mapOf("hideLive" to true)),
        )

        assertInserted(
            "update check", classes.theMethod("update check") { it.definingClass == TV2PLAY_MAIN_MODEL && it.name == "checkUpdatePrompt" },
            mapOf(0 to listOf("sget-object v0 Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;", "return-object v0")),
        )

        // Search is the default; Live is added.
        val bar = classes.theMethod("bar") { m -> m.definingClass == TV2PLAY_BAR && m.instructions().any { it.methodRef()?.name == "getBottomNavigationItems" } }
        val stock = stockOf(bar).instructions()
        val cast = stock.indexOfFirst { it.opcode == Opcode.CHECK_CAST && it.typeRef() == TV2PLAY_TAB }
        val tab = stock[cast].registerOf()
        val screen = stock[cast + 2].registerOf()
        assertEquals("getScreen", stock[cast + 1].methodRef()?.name, "stock reads the screen first")
        assertTrue(tab != screen, "the scratch register holds the tab")
        assertInserted(
            "bar", bar,
            mapOf(cast + 1 to listOf("LIVE", "SEARCH").flatMap { listOf("sget-object v$screen $TV2PLAY_TAB->$it:$TV2PLAY_TAB", "if-eq v$tab v$screen") }),
            takesJumps = false,
        )
        // A hidden tab lands on the loop's own "index = next", one step before it goes round.
        val patched = bar.instructions()
        val tail = patched.indexOfLast { it.methodRef()?.name == "BottomNavigationContent" } + 2
        assertEquals(listOf(Opcode.MOVE, Opcode.CONST_4), patched.subList(tail, tail + 2).map { it.opcode }, "the end of the loop")
        assertEquals(patched.indexOfFirst { it.methodRef()?.name == "hasNext" }, branchTargetOf(patched, tail + 2), "the end of the loop does not go round")
        assertEquals(listOf(tail, tail), listOf(cast + 2, cast + 4).map { branchTargetOf(patched, it) }, "where a hidden tab goes on")
    }
}

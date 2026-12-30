import com.android.tools.smali.dexlib2.Opcode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class EurosportInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Disable update prompts keeps the blocking update and Hide main tabs skips the chosen tabs`() {
        val root = repoRoot()
        val apk = File(root, "apks/eurosport/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        // Watch is the default; Sports is added.
        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "com.eurosport", version = "8.36.0",
            patchNames = setOf("Disable update prompts", "Hide main tabs"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            options = mapOf("Hide main tabs" to mapOf("hideSports" to true)),
        )

        // Update type: Integer(0), the optional dialog, becomes null; Integer(1), the blocking one, stays.
        val update = classes.theMethod("update type") { "No update available" in it.strings() }
        val stockUpdate = stockOf(update).instructions()
        val boxes = stockUpdate.indices.filter { stockUpdate[it].opcode == Opcode.NEW_INSTANCE && stockUpdate[it].typeRef() == "Ljava/lang/Integer;" }
        assertEquals(2, boxes.size, "optional and blocking")
        val optional = boxes.single { stockUpdate[it + 1].code().endsWith(" #0") }
        val result = stockUpdate[optional].registerOf()
        assertInserted("update type", update, mapOf(optional to listOf("const/4 v$result #0", "return-object v$result")))

        // Bar: in the loop, a chosen tab goes on with the next one before anything is drawn.
        val tab = classes.single { c ->
            c.superclass == "Ljava/lang/Enum;" && c.methods.any { it.name == "<clinit>" && it.strings().containsAll(listOf("HOME", "watch", "WATCH", "RESULTS", "SPORTS")) }
        }
        val entries = tab.staticFields.single { it.type != tab.type && it.type != "[${tab.type}" }
        val bar = classes.theMethod("bottom bar") { m ->
            m.name == "invoke" && m.parameterTypes.size == 3 &&
                m.instructions().any { it.fieldRef()?.let { f -> f.definingClass == tab.type && f.name == entries.name } == true }
        }
        val stockBar = stockOf(bar).instructions()
        val read = stockBar.indexOfFirst { it.fieldRef()?.let { f -> f.definingClass == tab.type && f.name == entries.name } == true }
        assertEquals("hasNext", stockBar[read + 3].methodRef()?.name, "the loop's head")
        assertEquals(tab.type, stockBar[read + 8].typeRef(), "the loop's tab")
        val item = stockBar[read + 8].registerOf()
        val name = stockBar[read + 9].registerOf()
        val test = stockBar[read + 10].registerOf()
        val lines = listOf("invoke-virtual[$item] Ljava/lang/Enum;->name()Ljava/lang/String;", "move-result-object v$name") +
            listOf("WATCH", "SPORTS").flatMap {
                listOf(
                    "const-string v$test $it", "invoke-virtual[$test, $name] Ljava/lang/String;->equals(Ljava/lang/Object;)Z",
                    "move-result v$test", "if-nez v$test",
                )
            }
        assertInserted("bottom bar", bar, mapOf(read + 9 to lines), takesJumps = false)
        val insns = bar.instructions()
        val skips = (read + 9 until read + 9 + lines.size).filter { insns[it].opcode == Opcode.IF_NEZ }
        assertEquals(2, skips.size, "one test per hidden tab")
        skips.forEach { assertEquals(read + 3, branchTargetOf(insns, it), "a hidden tab does not go on with the next one") }
        // The scratch registers are written again before the stock code reads them.
        assertTrue(listOf(read + 9, read + 10).all { stockBar[it].opcode == Opcode.SGET_OBJECT } && setOf(item, name, test).size == 3, "scratch registers")
    }
}

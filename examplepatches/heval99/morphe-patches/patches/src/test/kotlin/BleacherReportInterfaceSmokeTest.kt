import app.template.patches.bleacherreport.tabs.TAB_FILTER
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val LIST = "Ljava/util/List;"

class BleacherReportInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun List<ClassDef>.method(label: String, predicate: (Method) -> Boolean): Method =
        flatMap { it.methods }.filter { it.implementation != null && predicate(it) }.let {
            assertEquals(1, it.size, "$label: ${it.map { m -> "${m.definingClass}->${m.name}" }}")
            it.single()
        }

    private fun stock(method: Method) = StockMethods.find(method) ?: error("no stock ${method.definingClass}->${method.name}")

    @Test
    fun `Hide main tabs filters the bottom list and Disable update prompts skips the optional update`() {
        val root = repoRoot()
        val apk = File(root, "apks/bleacherreport/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        // Search is the default; Alerts is added.
        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "com.bleacherreport.android.teamstream", version = "11.16.0.40",
            patchNames = setOf("Hide main tabs", "Disable update prompts"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            options = mapOf("Hide main tabs" to mapOf("hideAlerts" to true)),
        )

        // The bar's items are built from the filtered list, in the register the stock code reads.
        val bar = classes.method("bottom bar items") { m ->
            m.name == "invokeSuspend" && m.strings().containsAll(listOf("/home", "/alerts", "/following", "/mybr", "/scores", "/search", "/profile"))
        }
        val before = stock(bar).code()
        val after = bar.code()
        val read = stock(bar).instructions().indexOfFirst {
            it.opcode == Opcode.IGET_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).type == LIST
        }
        val readInsn = stock(bar).instructions()[read]
        val list = (readInsn as TwoRegisterInstruction).registerA
        val menu = ((readInsn as ReferenceInstruction).reference as FieldReference).definingClass
        assertEquals(before, after.take(read + 1) + after.drop(read + 3), "the rest of the bottom bar method")
        assertEquals("invoke-static/range v$list..+1 $menu->$TAB_FILTER($LIST)$LIST", after[read + 1])
        assertEquals("move-result-object v$list", after[read + 2])

        val filter = classes.single { it.type == menu }.methods.single { it.name == TAB_FILTER }
        assertTrue(AccessFlags.STATIC.isSet(filter.accessFlags) && AccessFlags.PUBLIC.isSet(filter.accessFlags), "$TAB_FILTER flags")
        assertEquals(listOf("/search", "/alerts"), filter.strings(), "the hidden routes")
        val insns = filter.instructions()
        val loop = insns.indexOfFirst { it.methodRef()?.name == "hasNext" }
        val add = insns.indexOfFirst { it.methodRef()?.name == "add" }
        val exits = insns.indices.filter { insns[it].opcode == Opcode.IF_NEZ }
        assertEquals(2, exits.size, "one check per hidden tab")
        exits.forEach { assertEquals(loop, branchTargetOf(insns, it), "a hidden tab does not go on with the next one") }
        assertTrue(exits.all { it < add } && branchTargetOf(insns, add + 1) == loop, "a kept tab is not added to the new list")
        // It compares the item field that the bar itself compares with the routes.
        val route = filter.instructions().single { it.opcode == Opcode.IGET_OBJECT }.let { (it as ReferenceInstruction).reference as FieldReference }
        val barInsns = stock(bar).instructions()
        val equals = barInsns.indexOfFirst { it.opcode == Opcode.INVOKE_VIRTUAL && it.methodRef()?.name == "equals" }
        assertTrue((equals downTo read).any { barInsns[it].opcode == Opcode.IGET_OBJECT && (barInsns[it] as ReferenceInstruction).reference == route }, "wrong route field $route")

        // Update task: the comparison with the latest version counts as equal; the minimum version test is stock.
        val task = classes.method("update task") { m -> m.strings().containsAll(listOf("br-force-upgrade", "Error parsing version information")) }
        val stockTask = stock(task).instructions()
        val patched = task.instructions()
        val tests = stockTask.indices.filter { stockTask[it].opcode == Opcode.IF_GEZ }
        assertEquals(2, tests.size, "minimum and latest version tests")
        assertEquals(stock(task).code(), task.code().filterIndexed { i, _ -> i != tests[1] }, "the rest of the update task")
        val register = (stockTask[tests[1]] as OneRegisterInstruction).registerA
        assertEquals("const/4 v$register #0", patched[tests[1]].code())
        assertEquals(stockTask[tests[1]].code(), patched[tests[1] + 1].code())
        val optional = classes.method("optional update") { m -> m.name == "toString" && "OptionalAppUpdate(playStoreUrl=" in m.strings() }.definingClass
        val created = patched.indices.single { patched[it].opcode == Opcode.NEW_INSTANCE && patched[it].code().endsWith(" $optional") }
        assertTrue(created > tests[1] && branchTargetOf(patched, tests[1] + 1) > created, "the test does not jump over the optional update")
    }
}

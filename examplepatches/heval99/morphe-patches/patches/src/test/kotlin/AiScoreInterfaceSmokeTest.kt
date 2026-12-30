import app.template.patches.aiscore.nags.RATE_EVENT
import app.template.patches.aiscore.nags.UPDATE_CHECK
import app.template.patches.aiscore.nags.UPDATE_TRY
import app.template.patches.aiscore.tabs.TAB_LABEL
import com.android.tools.smali.dexlib2.Opcode
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class AiScoreInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Disable nags and Hide main tabs leave out the prompts and the chosen tabs`() {
        val root = repoRoot()
        val apk = File(root, "apks/aiscore/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        // Tips (with World Cup) is the default; Live is added.
        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "com.onesports.score", version = "4.3.5",
            patchNames = setOf("Disable nags", "Hide main tabs"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            options = mapOf("Hide main tabs" to mapOf("hideLive" to true)),
        )

        assertInserted("rating prompt", classes.theMethod("rating prompt") { RATE_EVENT in it.strings() }, mapOf(0 to listOf("return-void")))

        // Update check: "due" reads false right before its test; the required type 2 jumps over that test.
        val update = classes.theMethod("update check") { it.strings().containsAll(listOf(UPDATE_CHECK, UPDATE_TRY)) }
        val stockUpdate = stockOf(update).instructions()
        val attempt = stockUpdate.indexOfFirst { it.stringRef() == UPDATE_TRY }
        assertEquals(Opcode.IF_NEZ, stockUpdate[attempt - 2].opcode, "the due test")
        assertEquals(Opcode.RETURN_VOID, stockUpdate[attempt - 1].opcode, "not due does not end the check")
        assertEquals(attempt, branchTargetOf(stockUpdate, attempt - 3), "a required update does not skip the due test")
        assertInserted("update check", update, mapOf(attempt - 2 to listOf("const/4 v${stockUpdate[attempt - 2].registerOf()} #0")))

        // Tab map: the chosen icons go on with the loop before the tab is put in the map.
        val model = classes.theMethod("tab model") { it.name == "toString" && TAB_LABEL in it.strings() }.definingClass
        val list = classes.theMethod("tab list") { m ->
            m.returnType == "Ljava/util/LinkedHashMap;" && m.instructions().any { it.opcode == Opcode.NEW_INSTANCE && it.typeRef() == model }
        }
        val stock = stockOf(list).instructions()
        val put = stock.indexOfLast { it.methodRef()?.name == "put" }
        val head = stock.indexOfLast { it.opcode == Opcode.IF_GE }
        assertEquals(head, branchTargetOf(stock, put + 1), "the loop's head")
        val item = stock[put - 2].registerOf()

        val patched = list.instructions()
        val added = patched.subList(put - 1, patched.size - (stock.size - (put - 1)))
        val hiddenIcons = added.filter { it.opcode == Opcode.CONST }.map { it.code().substringAfter('#').toInt() }
        assertEquals(3, hiddenIcons.distinct().size, "Live, Tips and World Cup")
        val (icon, id) = added[0].registerOf() to added[1].registerOf()
        assertEquals(3, setOf(item, icon, id).size, "scratch registers")
        val field = added[0].fieldRef()!!
        assertEquals("$model I", "${field.definingClass} ${field.type}", "icon field")
        assertInserted(
            "tab list", list,
            mapOf(put - 1 to listOf("iget v$icon v$item $field") + hiddenIcons.flatMap { listOf("const v$id #$it", "if-eq v$icon v$id") }),
            takesJumps = false,
        )
        added.indices.filter { added[it].opcode == Opcode.IF_EQ }.forEach {
            assertEquals(head, branchTargetOf(patched, put - 1 + it), "a hidden tab does not go on with the next one")
        }
        // The hidden ids are icons of this very list.
        val icons = stock.filter { it.opcode == Opcode.CONST }.map { it.code().substringAfter('#').toInt() }
        assertTrue(icons.containsAll(hiddenIcons), "hidden ids are not in the tab list")
        // The scratch registers and the loop: nothing after the insert reads them before writing them.
        val rest = stock.drop(head).map { it.code() }
        assertTrue(rest.none { line -> listOf(icon, id).any { Regex("\\bv$it\\b|\\[(.*, )?$it(, .*)?]").containsMatchIn(line) } }, "scratch registers are used in the loop: $rest")
        // The constructor stores the drawable, its first int, in the compared field.
        val constructor = classes.single { it.type == model }.methods.single { it.name == "<init>" }
        val stored = constructor.instructions().single { it.opcode == Opcode.IPUT && it.registerOf() == constructor.implementation!!.registerCount - 3 }
        assertEquals(field.toString(), stored.fieldRef().toString(), "icon field")
    }
}

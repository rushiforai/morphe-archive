import app.template.patches.myfitnesspal.misc.streaks.MFP_PENDING_STREAK
import app.template.patches.myfitnesspal.misc.streaks.showsStreak
import app.template.patches.myfitnesspal.tabs.isTabListBuilder
import com.android.tools.smali.dexlib2.Opcode
import com.reandroid.arsc.chunk.TableBlock
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.util.zip.ZipFile

class MyFitnessPalInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Hide main tabs, Disable streak popups and Compact food diary change only their places`() {
        val root = repoRoot()
        val apk = File(root, "apks/myfitnesspal/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        fun table(file: File) = ZipFile(file).use { zip -> zip.getInputStream(zip.getEntry("resources.arsc")).use { TableBlock.load(it) } }
        // As stored: the number in the upper 24 bits, unit 1 (dp) in the lowest four.
        fun dimens(table: TableBlock, name: String) =
            (table.getLocalResource("dimen", name) ?: error("dimen/$name is not in resources.arsc")).mapNotNull { it?.resValue?.data }
        fun dp(value: Int) = listOf((value shl 8) or 1)
        var patchedTable: TableBlock? = null
        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "com.myfitnesspal.android", version = "26.50.0",
            patchNames = setOf("Hide main tabs", "Disable streak popups", "Compact food diary"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            onPatchedApk = { patchedTable = table(it) },
            options = mapOf("Hide main tabs" to mapOf("hideCoach" to true)),
        )

        // Plan is the default; Coach is added.
        val builder = classes.theMethod("tab list") { it.isTabListBuilder() }
        assertTrue(classes.single { it.type == builder.returnType }.methods.any { m -> m.strings().any { it.startsWith("MainUiState(") } }, "not the main screen's state")
        val stock = stockOf(builder).instructions()
        val store = stock.indexOfFirst { it.opcode == Opcode.IPUT_OBJECT && it.fieldRef()!!.type == "Ljava/util/ArrayList;" }
        val list = (stock[store] as TwoRegisterInstruction).registerA
        fun tab(id: String) = stock.mapNotNull { it.fieldRef() }.first { field ->
            field.type == field.definingClass && classes.single { it.type == field.type }.methods.any { it.name == "<init>" && id in it.strings() }
        }
        assertInserted(
            "tab list", builder,
            mapOf(store to listOf("meal_planner", "coach").flatMap { listOf("sget-object v0 ${tab(it)}", "invoke-virtual[$list, 0] Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z") }),
            takesJumps = false,
        )
        assertTrue(stock.drop(store).none { line -> Regex("""\bv?0\b""").containsMatchIn(line.code().substringBefore(" L").substringAfter(' ')) }, "stock still reads v0 after the list")

        val save = classes.theMethod("save") { it.returnType == "V" && it.parameterTypes.size == 1 && it.strings().containsAll(MFP_PENDING_STREAK) }
        assertInserted("celebration", classes.theMethod("celebration") { it.definingClass == save.definingClass && stockOf(it).showsStreak(save) }, mapOf(0 to listOf("return-void")))
        assertEquals(stockOf(save).code(), save.code(), "the saved celebration")

        // Diary rows: lower, but still 48dp to tap; a neighbour keeps its size.
        val stockTable = table(apk)
        for ((name, stockSize, size) in listOf(Triple("diary_entry_height", 64, 48), Triple("diary_entry_vertical_padding", 8, 3))) {
            assertEquals(dp(stockSize), dimens(stockTable, name), "stock dimen/$name")
            assertEquals(dp(size), dimens(patchedTable!!, name), "patched dimen/$name")
        }
        fun others(table: TableBlock) = table.pickOne().getResources("dimen").asSequence()
            .mapNotNull { it.name } // unused slots of the table have no name
            .filter { it !in setOf("diary_entry_height", "diary_entry_vertical_padding") }.associateWith { dimens(table, it) }
        assertEquals(others(stockTable), others(patchedTable!!), "the other sizes")
    }
}

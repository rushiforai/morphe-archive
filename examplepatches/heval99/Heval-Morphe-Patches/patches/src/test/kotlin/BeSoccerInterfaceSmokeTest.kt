import app.template.patches.besoccer.news.FIRST_NEWS_TAB
import app.template.patches.besoccer.news.SHOWN_NEWS_TABS
import app.template.patches.besoccer.nags.FEATURES_DIALOG
import app.template.patches.besoccer.nags.REVIEWED_KEY
import app.template.patches.besoccer.nags.SUBSCRIPTION_DIALOG
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val HOME = "Lcom/rdf/resultados_futbol/ui/home/BeSoccerHomeActivity;"
private const val MENU_ITEM = "Landroid/view/MenuItem;"

class BeSoccerInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun List<ClassDef>.method(label: String, predicate: (Method) -> Boolean): Method =
        flatMap { it.methods }.filter { it.implementation != null && predicate(it) }.let {
            assertEquals(1, it.size, "$label: ${it.map { m -> "${m.definingClass}->${m.name}" }}")
            it.single()
        }

    private fun stock(method: Method) = StockMethods.find(method) ?: error("no stock ${method.definingClass}->${method.name}")

    @Test
    fun `Disable nags and Hide main tabs change only the popup tests and the tab loop`() {
        val root = repoRoot()
        val apk = File(root, "apks/besoccer/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        // News and Transfers are the defaults; Explore is added, Favorites stays.
        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "com.resultadosfutbol.mobile", version = "6.8.0",
            patchNames = setOf("Disable nags", "Hide main tabs"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
            options = mapOf("Hide main tabs" to mapOf("hideExplore" to true)),
        )

        // Home popups: each test's own register is false right before the test, and a jump to the test runs that too.
        val markers = listOf(FEATURES_DIALOG, SUBSCRIPTION_DIALOG, REVIEWED_KEY)
        val home = classes.method("home popups") { m -> m.name == "invoke" && m.strings().containsAll(markers) }
        val stockCode = stock(home).instructions()
        val patched = home.instructions()
        val added = markers.map { marker ->
            val stockAt = stockCode.indexOfFirst { it.stringRef() == marker }
            val stockTest = (stockAt downTo 0).first { stockCode[it].opcode == Opcode.IF_EQZ }
            val at = patched.indexOfFirst { it.stringRef() == marker }
            val test = (at downTo 0).first { patched[it].opcode == Opcode.IF_EQZ }
            assertEquals(stockCode[stockTest].code(), patched[test].code(), "$marker: the test changed")
            val register = (stockCode[stockTest] as OneRegisterInstruction).registerA
            val force = patched[test - 1]
            assertTrue(
                force.opcode == Opcode.CONST_4 && (force as OneRegisterInstruction).registerA == register &&
                    (force as NarrowLiteralInstruction).narrowLiteral == 0,
                "$marker: v$register is not set to false before its test: ${force.code()}",
            )
            assertEquals(emptyList<Int>(), branchesTo(patched, test), "$marker: a jump skips the change")
            assertEquals(branchesTo(stockCode, stockTest).size, branchesTo(patched, test - 1).size, "$marker: jumps to the test")
            test - 1
        }
        assertEquals(3, added.toSet().size, "each popup has its own test")
        assertEquals(stock(home).code(), patched.filterIndexed { i, _ -> i !in added }.let { rest ->
            rest.filterIndexed { i, insn -> insn.opcode != Opcode.NOP || rest.getOrNull(i + 1)?.opcode?.name?.endsWith("-payload") != true }
        }.map { it.code() }, "the rest of the home popups method")
        // The skipped subscription popup still leads to the write that marks the home screen as ready.
        val ready = patched.indices.filter { patched[it].opcode == Opcode.IPUT_BOOLEAN && HOME in patched[it].code() }
        val skip = branchTargetOf(patched, added[1] + 1)
        assertTrue(ready.any { it in skip..skip + 8 }, "the skipped popup does not reach the ready flag: $ready, $skip")

        val survey = classes.method("survey") { m -> m.returnType == "V" && m.parameterTypes.isEmpty() && "SurveyDialogFragment" in m.strings() }
        assertEquals(Opcode.RETURN_VOID, survey.instructions().first().opcode, "the survey is still shown")
        assertEquals(stock(survey).code(), survey.code().drop(1), "the rest of the survey method")

        // Tabs: a block in front of the loop's title lookup, built from the loop's own registers.
        val onCreate = classes.single { it.type == HOME }.methods.single { it.name == "onCreate" }
        val before = stock(onCreate).code()
        val after = onCreate.code()
        val get = before.indexOfFirst { it.startsWith("invoke-interface") && "Landroid/view/Menu;->getItem(I)" in it }
        val item = before[get + 1].substringAfter(" v").toInt()
        val a = before[get + 3].substringAfter(" v").substringBefore(' ').toInt()
        val b = before[get + 5].substringAfter(" v").toInt()
        val size = after.size - before.size
        val block = after.subList(get + 2, get + 2 + size)
        assertEquals(before, after.take(get + 2) + after.drop(get + 2 + size), "the rest of onCreate")
        assertEquals("invoke-interface[$item] $MENU_ITEM->getItemId()I", block[0])
        assertEquals("move-result v$a", block[1])
        val ids = Regex("const v$b #(-?\\d+)").let { r -> block.mapNotNull { r.matchEntire(it)?.groupValues?.get(1)?.toInt() } }
        assertEquals(3, ids.toSet().size, "Explore, Transfers and News: $block")
        assertTrue(ids.all { it ushr 24 == 0x7f }, "not app resource ids: $ids")
        assertEquals(3, block.count { it == "if-ne v$a v$b" }, "one comparison per tab: $block")
        assertEquals(3, block.count { it == "invoke-interface[$item, $b] $MENU_ITEM->setVisible(Z)$MENU_ITEM" }, "one hide per tab: $block")
        // An item that is no match skips exactly its own hide.
        val insns = onCreate.instructions()
        val start = insns.indexOfFirst { it.methodRef()?.let { m -> m.definingClass == MENU_ITEM && m.name == "getItemId" } == true }
        insns.indices.filter { it > start && it < start + size && insns[it].opcode == Opcode.IF_NE }.forEach { test ->
            assertEquals(test + 3, branchTargetOf(insns, test), "a tab that is kept does not skip its hide")
        }
    }

    /**
     * Hide news tabs: the page list, the server's or the built-in one, is filtered right before its one store, and the
     * fallback start index becomes the place of "Featured" in what is left.
     */
    @Test
    fun `Hide news tabs filters the page list and fixes the start page`() {
        val root = repoRoot()
        val apk = File(root, "apks/besoccer/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")
        val classes = applyPatches(
            apk = apk, workDir = File(workDir, "news"), pkg = "com.resultadosfutbol.mobile", version = "6.8.0",
            patchNames = setOf("Hide news tabs"), allPatches = loadAllPatches(newestPatchBundle(root)),
            options = mapOf("Hide news tabs" to mapOf("hideFeatured" to true, "hideOtherSports" to true)),
        )
        val news = "Lcom/rdf/resultados_futbol/ui/news/NewsPagerFragment;"
        val pageType = "Lcom/rdf/resultados_futbol/core/models/Page;"
        val list = "Ljava/util/List;"
        val fragment = classes.single { it.type == news }
        val onCreate = fragment.method("onCreate", listOf("Landroid/os/Bundle;"))
        val stockCreate = stock(onCreate)
        val before = stockCreate.code()
        val store = before.indices.single { before[it].startsWith("iput-object") && before[it].endsWith(":$list") && "$news->" in before[it] }
        val start = before.indices.single { before[it].startsWith("iput v") && "$news->" in before[it] }
        val (pages, self) = Regex("v(\\d+) v(\\d+)").find(before[store])!!.destructured
        val index = Regex("iput v(\\d+)").find(before[start])!!.groupValues[1]
        assertTrue(before[start - 1].startsWith("move v$index "), "the stock fallback: ${before[start - 1]}")
        assertEquals(
            before.take(store) + listOf("invoke-static[$pages] $news->$SHOWN_NEWS_TABS($list)$list", "move-result-object v$pages") +
                before.subList(store, start - 1) +
                listOf("iget-object v$index v$self ${before[store].substringAfterLast(' ')}", "invoke-static[$index] $news->$FIRST_NEWS_TAB($list)I", "move-result v$index") +
                before.drop(start),
            onCreate.code(), "onCreate",
        )
        // The server's list jumps to the filter, both failed lookups to the new fallback, a found page past it.
        val stockCode = stockCreate.instructions()
        val code = onCreate.instructions()
        assertEquals(1, branchesTo(stockCode, store).size, "the server's list")
        assertEquals(branchesTo(stockCode, store), branchesTo(code, store), "the server's list is not filtered")
        assertEquals(emptyList<Int>(), branchesTo(code, store + 2), "a list skips the filter")
        assertEquals(branchesTo(stockCode, start - 1).map { it + 2 }, branchesTo(code, start + 1), "no page or an unknown page asked for")
        assertEquals(branchesTo(stockCode, start).map { it + 2 }, branchesTo(code, start + 4), "a found page")

        // The filter: a page without an id stays, a hidden id goes on to the next page, nothing left gives the whole list.
        val getId = code.mapNotNull { it.methodRef() }.first { it.definingClass == pageType && it.returnType == "Ljava/lang/Integer;" }
        val filter = fragment.method(SHOWN_NEWS_TABS, listOf(list))
        val filterCode = filter.instructions()
        assertEquals(
            listOf(
                "new-instance v0 Ljava/util/ArrayList;", "invoke-direct[0] Ljava/util/ArrayList;-><init>()V",
                "invoke-interface[5] $list->iterator()Ljava/util/Iterator;", "move-result-object v1",
                "invoke-interface[1] Ljava/util/Iterator;->hasNext()Z", "move-result v2", "if-eqz v2",
                "invoke-interface[1] Ljava/util/Iterator;->next()Ljava/lang/Object;", "move-result-object v2", "check-cast v2 $pageType",
                "invoke-virtual[2] $getId", "move-result-object v3", "if-eqz v3",
                "invoke-virtual[3] Ljava/lang/Integer;->intValue()I", "move-result v3",
                "const/16 v4 #1", "if-eq v3 v4", "const/16 v4 #9", "if-eq v3 v4",
                "invoke-virtual[0, 2] Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z", "goto",
                "invoke-virtual[0] Ljava/util/ArrayList;->isEmpty()Z", "move-result v1", "if-eqz v1", "return-object v5", "return-object v0",
            ),
            filter.code(), "the filter",
        )
        assertEquals(
            mapOf(6 to 21, 12 to 19, 16 to 4, 18 to 4, 20 to 4, 23 to 25),
            listOf(6, 12, 16, 18, 20, 23).associateWith { branchTargetOf(filterCode, it) }, "the filter's jumps",
        )

        // The start page: the place of page 1, else 0.
        val first = fragment.method(FIRST_NEWS_TAB, listOf(list))
        val firstCode = first.instructions()
        assertEquals(
            listOf(
                "const/4 v0 #0", "invoke-interface[4] $list->size()I", "move-result v1", "if-ge v0 v1",
                "invoke-interface[4, 0] $list->get(I)Ljava/lang/Object;", "move-result-object v2", "check-cast v2 $pageType",
                "invoke-virtual[2] $getId", "move-result-object v2", "if-eqz v2",
                "invoke-virtual[2] Ljava/lang/Integer;->intValue()I", "move-result v2", "const/4 v3 #1", "if-ne v2 v3", "return v0",
                "add-int/lit8 v0 v0 #1", "goto", "const/4 v0 #0", "return v0",
            ),
            first.code(), "the start page",
        )
        assertEquals(
            mapOf(3 to 17, 9 to 15, 13 to 15, 16 to 1),
            listOf(3, 9, 13, 16).associateWith { branchTargetOf(firstCode, it) }, "the start page's jumps",
        )
    }
}

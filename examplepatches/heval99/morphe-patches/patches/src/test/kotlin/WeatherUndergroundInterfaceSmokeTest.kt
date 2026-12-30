import app.template.patches.wunderground.news.NEWS_CARD
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class WeatherUndergroundInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Hide news card leaves only the news card out`() {
        val root = repoRoot()
        val apk = File(root, "apks/wunderground/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "com.wunderground.android.weather", version = "6.20.1",
            patchNames = setOf("Hide news card"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        val cards = classes.theMethod("cards") { it.name == "createInitialCardsList" }
        val stock = stockOf(cards).instructions()
        val news = stock.indexOfFirst { (it as? NarrowLiteralInstruction)?.narrowLiteral == NEWS_CARD }
        assertEquals("add", stock[news + 3].methodRef()?.name, "the news card's add")
        assertRemoved("cards", cards, setOf(news + 3))
    }

    @Test
    fun `Hide home cards leaves the chosen cards out and takes the smart forecast out by its number`() {
        val root = repoRoot()
        val apk = File(root, "apks/wunderground/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        fun check(folder: String, names: Set<String>, options: Map<String, Any>, hidden: List<Int>) {
            val classes = applyPatches(
                apk = apk, workDir = File(workDir, folder), pkg = "com.wunderground.android.weather", version = "6.20.1",
                patchNames = names, allPatches = loadAllPatches(newestPatchBundle(root)),
                options = mapOf("Hide home cards" to options),
            )
            val cards = classes.theMethod("cards") { it.name == "createInitialCardsList" }
            val stock = stockOf(cards).instructions()
            // The stock list: 1 first, 9 last, and each hidden card is one of the eight others or the news.
            val adds = stock.indices.filter { stock[it].methodRef()?.name == "add" }
            val order = adds.map { (stock[it - 3] as NarrowLiteralInstruction).narrowLiteral }
            assertEquals(listOf(1, 5, 2, 3, 4, 7, 6, NEWS_CARD, 9), order, "stock cards")
            assertRemoved("cards", cards, adds.filterIndexed { n, _ -> order[n] in hidden }.toSet())

            // Same instruction count and registers for the list; the card itself instead of the position 6.
            val update = classes.theMethod("update") { it.name == "updateCardsList" }
            val before = stockOf(update).code()
            val list = "Ljava/util/List;"
            val at = before.indexOf("invoke-interface[0, 1] $list->remove(I)Ljava/lang/Object;")
            assertEquals(
                listOf(
                    "const/4 v1 #6", "invoke-static[1] Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;", "move-result-object v2",
                    "invoke-interface[0, 2] $list->contains(Ljava/lang/Object;)Z",
                ),
                before.subList(at - 7, at - 3), "the stock check for card 6",
            )
            assertEquals(before.toMutableList().also { it[at] = "invoke-interface[0, 2] $list->remove(Ljava/lang/Object;)Z" }, update.code(), "updateCardsList")
        }

        check("default", setOf("Hide home cards"), emptyMap(), hidden = listOf(6))
        val all = listOf("hideMap", "hideDailyForecast", "hideHourly", "hideAirQuality", "hideSunAndMoon", "hideSmartForecast")
        check("all", setOf("Hide home cards", "Hide news card"), all.associateWith { true }, hidden = listOf(5, 2, 3, 4, 7, 6, NEWS_CARD))
    }
}

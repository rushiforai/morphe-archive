import app.template.patches.hevy.layout.HIDE_FEED_CARDS
import app.template.patches.hevy.pro.HEVY_BUNDLE
import app.template.patches.hevy.pro.HermesBytecode
import app.template.patches.hevy.pro.findIsProGetter
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile

/** The patches that change Hevy's script, alone and together: each change is there, and nothing else differs. */
class HevyInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun bytes(code: String) = code.split(' ').map { it.toInt(16).toByte() }.toByteArray()

    @Test
    fun `Disable rating prompts and Hide feed cards change their functions, also next to Unlock Pro`() {
        assertEquals(true, app.template.patches.hevy.misc.rating.disableRatingPromptsPatch.default, "Manager default")
        assertEquals(false, app.template.patches.hevy.layout.hideFeedCardsPatch.default, "Manager default")
        val root = repoRoot()
        val apk = File(root, "apks/hevy/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val stock = ZipFile(apk).use { zip -> zip.getInputStream(zip.getEntry(HEVY_BUNDLE)).use { it.readBytes() } }
        val script = HermesBytecode(stock)
        fun function(name: String) = script.functions.single { script.string(it.nameId) == name }
        fun id(text: String) = script.stringIds(text).single()

        // Written out here, not taken from the patches. v99: LoadConstTrue 95, Ret 76, LoadConstString (u32 id) 91,
        // Jmp af, GetByIndex 5e.
        val doNothing = id("do-nothing").let { id -> bytes("91 01 " + (0..3).joinToString(" ") { "%02x".format((id ushr (8 * it)) and 0xFF) } + " 76 01") }
        val rating = mapOf(
            function("nthWorkoutRatingPromptBehaviour").offset to doNothing,
            function("get hasDisabledReviewRequests").offset to bytes("95 00 76 00"),
        )
        val topCard = function("get topCell").offset
        val cards = mapOf(topCard + 7 to bytes("af 19"), topCard + 57 to bytes("5e 03 05 00 76 03"))
        val pro = mapOf(script.findIsProGetter().offset to bytes("95 00 76 00"))

        // Where the feed's changes sit: the jump leads from the promotion (7) to "isInGracePeriod" (32), and the new return
        // stands at the next question (57), which the jump of "isInGracePeriod" (38, 19 on) leads to.
        fun name(at: Int) = script.string((stock[topCard + at].toInt() and 0xFF) or ((stock[topCard + at + 1].toInt() and 0xFF) shl 8))
        assertEquals(listOf("promoCell", "isInGracePeriod", "gracePeriodCell", "isYearInReviewActive"), listOf(11, 36, 50, 61).map(::name), "the first cards")
        assertArrayEquals(bytes("b3 13 04"), stock.copyOfRange(topCard + 38, topCard + 41), "no payment problem leads to the new return")
        // The list is made in register 5, and the stock function returns its first entry in register 3.
        assertArrayEquals(bytes("09 05 00 00"), stock.copyOfRange(topCard + 3, topCard + 7), "the list")
        val end = topCard + function("get topCell").bytecodeSize
        assertArrayEquals(bytes("5e 03 03 00 76 03"), stock.copyOfRange(end - 6, end), "the stock return")

        val patches = loadAllPatches(newestPatchBundle(root))
        val runs = listOf(
            setOf("Disable rating prompts") to rating,
            setOf(HIDE_FEED_CARDS) to cards,
            setOf("Unlock Pro", "Disable rating prompts", HIDE_FEED_CARDS) to pro + rating + cards,
        )
        for ((index, run) in runs.withIndex()) {
            val (names, edits) = run
            val dir = workDir.resolve("run$index").apply { mkdirs() }
            applyPatches(apk = apk, workDir = dir, pkg = "com.hevy", version = "3.6.2", patchNames = names, allPatches = patches, expectDex = false)
            val patched = dir.walkTopDown().single { it.isFile && it.invariantSeparatorsPath.endsWith(HEVY_BUNDLE) }.readBytes()

            val expected = stock.copyOf()
            edits.forEach { (offset, code) -> code.copyInto(expected, offset) }
            val footer = expected.size - 20
            MessageDigest.getInstance("SHA-1").digest(expected.copyOfRange(0, footer)).copyInto(expected, footer)
            assertEquals(expected.size, patched.size, "$names: the script's length")
            assertEquals(emptyList<Int>(), expected.indices.filter { expected[it] != patched[it] }.take(10), "$names: offsets that are not as expected")
        }
    }
}

import app.template.patches.shazam.nags.POPUP_CARD
import app.template.patches.shazam.nags.QUICK_TILE_CARD
import app.template.patches.shazam.nags.REVIEW_SHOWN_KEY
import app.template.patches.shazam.nags.SURVEY_CARD
import app.template.patches.shazam.songpage.HIDE_SONG_PAGE_SECTIONS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class ShazamInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Disable nags takes the nothing to show way for the rating prompt and three home cards and Hide song page sections drops every section`() {
        val root = repoRoot()
        val apk = File(root, "apks/shazam/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "com.shazam.android", version = "17.3.0-261203",
            patchNames = setOf("Disable nags", HIDE_SONG_PAGE_SECTIONS),
            options = mapOf(
                HIDE_SONG_PAGE_SECTIONS to listOf("hideConcerts", "hideTopSongs", "hideVideo", "hideRelatedSongs", "hideAnnouncement").associateWith { true },
            ),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        val review = classes.theMethod("rating prompt") { it.name == "invoke" && REVIEW_SHOWN_KEY in it.strings() }
        val stockReview = stockOf(review).instructions()
        val key = stockReview.indexOfFirst { it.stringRef() == REVIEW_SHOWN_KEY }
        val switch = (key..key + 8).first { stockReview[it].opcode == Opcode.IGET_BOOLEAN } + 1
        // "Already shown" and "switched off" lead to the same answer.
        val shown = (key..switch).first { stockReview[it].opcode == Opcode.IF_NEZ }
        assertEquals(branchTargetOf(stockReview, shown), branchTargetOf(stockReview, switch), "the switch does not mean not due")
        assertInserted("rating prompt", review, mapOf(switch to listOf("const/4 v${stockReview[switch].registerOf()} #0")))

        // Each card: the check that decides about it reads false, and that way jumps over the card.
        val edits = listOf(SURVEY_CARD to 6, QUICK_TILE_CARD to 1, POPUP_CARD to 1).map { (text, distance) ->
            val type = classes.theMethod(text) { it.name == "toString" && text in it.strings() }.definingClass
            val source = classes.theMethod("source of $text") { m -> m.name == "invoke" && m.instructions().any { it.opcode == Opcode.NEW_INSTANCE && it.typeRef() == type } }
            val stock = stockOf(source).instructions()
            val create = stock.indexOfFirst { it.opcode == Opcode.NEW_INSTANCE && it.typeRef() == type }
            val test = create - distance
            assertEquals(Opcode.IF_EQZ, stock[test].opcode, "$text: the check")
            assertTrue(branchTargetOf(stock, test) > create, "$text: no does not jump over the card")
            source to (test to listOf("const/4 v${stock[test].registerOf()} #0"))
        }
        // Two of the cards share one merged lambda.
        edits.groupBy({ it.first.definingClass }, { it }).values.forEach { group ->
            assertInserted("cards in ${group.first().first.definingClass}", group.first().first, group.associate { it.second })
        }

        // Hide song page sections: the one method making all five models sets each to null right behind its constructor.
        val models = listOf(
            "ArtistEventsUiModel(localArtistEvents=", "AppleMusicTopSongsUiModel(artistAdamId=", "VideoUiModel(url=",
            "RelatedSongsUiModel(musicDetailsTrackKey=", "TrackPageAnnouncementUiModel(title=",
        ).map { text -> classes.theMethod(text) { m -> m.name == "toString" && m.strings().any { it.startsWith(text) } }.definingClass }
        assertEquals(5, models.toSet().size, "the section models: $models")
        val page = classes.theMethod("song page") { m ->
            m.definingClass !in models && m.instructions().mapNotNull { insn -> insn.typeRef().takeIf { insn.opcode == Opcode.NEW_INSTANCE } }.containsAll(models)
        }
        val stock = stockOf(page).instructions()
        val inserted = models.associate { model ->
            val make = stock.indices.single { i ->
                stock[i].opcode.name.startsWith("invoke-direct") && stock[i].code().contains(" $model-><init>(")
            }
            val register = when (val call = stock[make]) {
                is RegisterRangeInstruction -> call.startRegister
                else -> (call as FiveRegisterInstruction).registerC
            }
            // The register's next use puts it into the array that is then stripped of its nulls.
            val next = (make + 1 until stock.size).first { stock[it].opcode == Opcode.APUT_OBJECT }
            assertEquals(register, stock[next].registerOf(), "$model: the array takes another register")
            assertEquals(Opcode.GOTO, stock[make + 1].opcode, "$model: the code behind the constructor")
            assertEquals(next, generateSequence(branchTargetOf(stock, make + 1)) { it + 1 }.first { stock[it].opcode !in setOf(Opcode.CONST_4, Opcode.CONST_16) }, "$model: the way to the array")
            make + 1 to listOf("const/16 v$register #0")
        }
        assertEquals(5, inserted.size, "the sections")
        assertInserted("song page", page, inserted, takesJumps = false)
        // The track details, the first entry, are made in the same method and stay.
        val details = stock.first { it.opcode == Opcode.APUT_OBJECT }
        assertTrue(inserted.keys.all { it > stock.indexOf(details) }, "the first entry of the page is touched")
    }
}

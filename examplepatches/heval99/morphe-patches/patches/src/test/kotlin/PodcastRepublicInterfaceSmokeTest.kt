import app.template.patches.castbox.player.LET_SCREEN_TURN_OFF
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class PodcastRepublicInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Let the screen turn off in the player clears the switch of both audio players`() {
        val root = repoRoot()
        val apk = File(root, "apks/podcastrepublic/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "com.podcast.podcasts", version = "9.17.0-260909124",
            patchNames = setOf(LET_SCREEN_TURN_OFF),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        // Every reader of the remote value is one of the two players.
        val players = classes.flatMap { it.methods }.filter { "player_keep_screen_on" in it.strings() }
        assertEquals(
            setOf("Lfm/castbox/ui/podcast/player/AudioSubPlayerActivity;", "Lfm/castbox/ui/account/caster/player/AudioOnlinePlayerActivity;"),
            players.map { it.definingClass }.toSet(), "the audio players",
        )
        assertEquals(2, players.size, "the audio players")
        for (player in players) {
            assertKeepScreenOnOff(player.definingClass, player)
            // onDestroy unregisters the receiver only while the field is true, so it needs no change.
            val destroy = classes.theMethod("onDestroy") { it.definingClass == player.definingClass && it.name == "onDestroy" }
            assertEquals(stockOf(destroy).code(), destroy.code(), "${player.definingClass}->onDestroy changed")
        }
        val video = classes.theMethod("video") { it.definingClass == "Lcom/podcast/podcasts/activity/VideoplayerActivity;" && it.name == "setScreenOn" }
        assertEquals(stockOf(video).code(), video.code(), "the video player changed")
    }
}

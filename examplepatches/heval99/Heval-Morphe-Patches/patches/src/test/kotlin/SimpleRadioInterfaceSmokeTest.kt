import app.template.patches.simpleradio.misc.rating.SIMPLERADIO_RATER
import app.template.patches.simpleradio.player.CONSENT_INFORMATION
import app.template.patches.simpleradio.player.CONSENT_PLATFORM
import app.template.patches.simpleradio.player.DECIDE_HELPER
import app.template.patches.simpleradio.player.LAUNCH_DECIDED
import app.template.patches.simpleradio.player.MAIN_ACTIVITY
import app.template.patches.simpleradio.player.ON_CREATE_HELPER
import app.template.patches.simpleradio.player.ON_START_INTENT_HELPER
import app.template.patches.simpleradio.player.ONBOARDING_DUE
import app.template.patches.simpleradio.player.PLAYER_SERVICE
import app.template.patches.simpleradio.player.PLAYER_STATE
import app.template.patches.simpleradio.player.PLAY_LAST_HELPER
import app.template.patches.simpleradio.player.PLAY_LAST_STATION
import app.template.patches.simpleradio.player.RADIO
import app.template.patches.simpleradio.player.STARTED_FROM_ICON
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

class SimpleRadioInterfaceSmokeTest {

    @TempDir
    lateinit var workDir: File

    @Test
    fun `Disable rating prompts stops every rating prompt and Play last station plays once per screen and only from the icon`() {
        assertEquals(false, app.template.patches.simpleradio.player.playLastStationPatch.default, "Manager default")
        val root = repoRoot()
        val apk = File(root, "apks/simpleradio/base.apk")
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk, workDir = workDir, pkg = "com.streema.simpleradio", version = "6.3.2",
            patchNames = setOf("Disable rating prompts", PLAY_LAST_STATION),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )

        assertInserted("rating prompt", classes.theMethod("rating prompt") { it.parameterTypes.size == 1 && it.strings().containsAll(SIMPLERADIO_RATER) }, mapOf(0 to listOf("return-void")))

        // Play last station: two stock methods get one call, onPostResume two: behind the loading of the station and behind the consent request.
        val main = classes.single { it.type == MAIN_ACTIVITY }
        fun Method.p0() = implementation!!.registerCount - parameterTypes.size - 1
        val create = main.method("onCreate", listOf("Landroid/os/Bundle;"))
        assertInserted("onCreate", create, mapOf(0 to listOf("invoke-static/range v${create.p0()}..+2 $MAIN_ACTIVITY->$ON_CREATE_HELPER(${MAIN_ACTIVITY}Landroid/os/Bundle;)V")))
        val newIntent = main.method("onNewIntent", listOf("Landroid/content/Intent;"))
        assertInserted("onNewIntent", newIntent, mapOf(0 to listOf("invoke-static/range v${newIntent.p0() + 1}..+1 $MAIN_ACTIVITY->$ON_START_INTENT_HELPER(Landroid/content/Intent;)V")))
        val postResume = main.method("onPostResume", emptyList())
        val load = stockOf(postResume).instructions().indexOfFirst { it.methodRef()?.name == "loadLastPlayedRadio" }
        assertInserted("onPostResume", postResume, stockOf(postResume).instructions().lastIndex.let { end ->
            fun call(name: String) = listOf("invoke-static/range v${postResume.p0()}..+1 $MAIN_ACTIVITY->$name($MAIN_ACTIVITY)V")
            mapOf(load + 1 to call(DECIDE_HELPER), end to call(PLAY_LAST_HELPER))
        })
        // The stock call in front of the play is the consent request: only after it Android's library gives out its status.
        val request = stockOf(postResume).instructions().let { it[it.lastIndex - 1] }.methodRef()!!
        val asks = classes.single { it.type == request.definingClass }.method(request.name, request.params()).instructions()
        assertTrue(asks.any { it.methodRef()?.let { ref -> ref.definingClass == CONSENT_INFORMATION && ref.name == "requestConsentInfoUpdate" } == true }, "$request asks for no consent")
        for (field in listOf(STARTED_FROM_ICON, LAUNCH_DECIDED)) {
            assertEquals("Z", main.staticFields.single { it.name == field }.type, field)
        }

        // A new screen decides again; one made again from a saved state does not, and has no start intent.
        val onCreate = main.method(ON_CREATE_HELPER).instructions()
        assertEquals(listOf("const/4 v0 #0", "if-nez v2", "sput-boolean v0 $MAIN_ACTIVITY->$LAUNCH_DECIDED:Z"), onCreate.take(3).map { it.code() }, "new screen")
        assertEquals(onCreate.indexOfFirst { it.methodRef()?.name == ON_START_INTENT_HELPER }, branchTargetOf(onCreate, 1), "saved state: the way past the intent")

        // The start intent: the flag is cleared first, every check leaves to the return, and only the end sets it.
        val start = main.method(ON_START_INTENT_HELPER).instructions()
        assertLeavesUnlessAllHold(start, listOf(Opcode.IF_EQZ, Opcode.IF_EQZ, Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_NEZ, Opcode.IF_NEZ, Opcode.IF_NEZ))
        assertEquals(
            listOf("android.intent.action.MAIN", "android.intent.category.LAUNCHER", "google.message_id", "extra_radio_id"),
            start.mapNotNull { it.stringRef() }, "start intent",
        )
        assertEquals(listOf(1, start.lastIndex - 1), start.indices.filter { start[it].opcode == Opcode.SPUT_BOOLEAN }, "start intent: the flag")
        assertEquals(listOf("const/4 v0 #0", "const/4 v0 #1"), listOf(start[0].code(), start[start.lastIndex - 2].code()), "start intent: its values")

        // The decision: once per screen, and an onboarding ends it. Both "no" ways clear the start, the other one keeps it.
        val decide = main.method(DECIDE_HELPER).instructions()
        assertEquals(
            listOf(
                "sget-boolean v0 $MAIN_ACTIVITY->$LAUNCH_DECIDED:Z", "if-nez v0", "const/4 v0 #1", "sput-boolean v0 $MAIN_ACTIVITY->$LAUNCH_DECIDED:Z",
                "invoke-virtual[1] $MAIN_ACTIVITY->$ONBOARDING_DUE()Z", "move-result v0", "if-eqz v0",
                "const/4 v0 #0", "sput-boolean v0 $MAIN_ACTIVITY->$STARTED_FROM_ICON:Z", "return-void",
            ),
            decide.map { it.code() }, "the decision",
        )
        assertEquals(listOf(7, 9), listOf(branchTargetOf(decide, 1), branchTargetOf(decide, 6)), "the decision's ways")

        // The play: asks for the start, a consent form, a call, other sound, a station, and whether it already plays.
        val play = main.method(PLAY_LAST_HELPER).instructions()
        assertLeavesUnlessAllHold(play, listOf(Opcode.IF_EQZ, Opcode.IF_EQ, Opcode.IF_EQZ, Opcode.IF_NEZ, Opcode.IF_NEZ, Opcode.IF_EQZ, Opcode.IF_EQZ, Opcode.IF_NEZ))
        assertEquals(
            listOf(
                "sget-boolean v0 $MAIN_ACTIVITY->$STARTED_FROM_ICON:Z", "if-eqz v0", "const/4 v0 #0", "sput-boolean v0 $MAIN_ACTIVITY->$STARTED_FROM_ICON:Z",
                "invoke-static[3] $CONSENT_PLATFORM->getConsentInformation(Landroid/content/Context;)$CONSENT_INFORMATION", "move-result-object v0",
                "invoke-interface[0] $CONSENT_INFORMATION->getConsentStatus()I", "move-result v0", "const/4 v1 #2", "if-eq v0 v1",
            ),
            play.take(10).map { it.code() }, "a start is used once, and not behind a consent form",
        )
        val calls = play.drop(10).mapNotNull { it.methodRef() }
        assertEquals(
            listOf("getSystemService", "getMode", "isMusicActive"), calls.take(3).map { it.name }, "the questions to Android",
        )
        val (state, radio, active, toggle) = calls.drop(3)
        assertEquals(4, calls.drop(3).size, "calls: $calls")
        assertEquals(PLAYER_SERVICE to PLAYER_STATE, state.definingClass to state.returnType, "state")
        assertEquals("$PLAYER_STATE->getRadio()$RADIO", radio.toString(), "station")
        // The toggle is the play button's and asks the same question itself.
        val button = classes.theMethod("play button") { m -> m.definingClass == PLAYER_SERVICE && m.strings().containsAll(listOf("com.streema.stop", "com.streema.play", "extra.selected.radio")) }
        assertEquals("${button.definingClass}->${button.name}", "${toggle.definingClass}->${toggle.name}", "play")
        assertTrue(button.instructions().any { it.methodRef()?.toString() == active.toString() }, "the play button does not ask $active")
        assertEquals("Z", active.returnType, "already playing")
        // The end: this screen, the station, and false for "by the user", which would make stock ask for the audio ad.
        assertEquals(
            listOf(
                "invoke-virtual[0] $radio", "move-result-object v0", "if-eqz v0", "invoke-static[0] $active", "move-result v1", "if-nez v1",
                "const/4 v1 #0", "invoke-static[3, 0, 1] $toggle", "return-void",
            ),
            play.takeLast(9).map { it.code() }, "the play call",
        )
        assertEquals(4, main.method(PLAY_LAST_HELPER).implementation!!.registerCount, "the play's registers (v3 is the screen)")
        assertEquals(listOf("Landroid/content/Context;", RADIO, "Z"), toggle.params(), "the play call's parameters")
    }

    /** The [branches] are all there are, each leads to the return at the end. */
    private fun assertLeavesUnlessAllHold(insns: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>, branches: List<Opcode>) {
        val at = insns.indices.filter { insns[it].opcode.name.startsWith("if-") || insns[it].opcode.name.startsWith("goto") }
        assertEquals(branches, at.map { insns[it].opcode }, "branches")
        assertTrue(at.all { branchTargetOf(insns, it) == insns.lastIndex }, "a check does not leave")
        assertEquals(Opcode.RETURN_VOID, insns.last().opcode, "the end")
    }
}

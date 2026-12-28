package app.hushmessenger.patches.controls

import app.hushmessenger.patches.StockFixtureCache
import app.hushmessenger.patches.stockApksByProfile
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.junit.jupiter.api.Tag
import org.w3c.dom.Element

private const val VOICE_PLAYER = "LX/e7N;"
private const val VOICE_MANAGER = "LX/79v;"
private const val VOICE_CONTROLLER = "LX/96D;"
internal const val SYNTHETIC_VOICE_KEEP_PLAYING = "$VOICE_MANAGER->A04()V"
internal const val SYNTHETIC_VOICE_KEEP_BUBBLE = "$VOICE_CONTROLLER->A04()V"
internal const val SYNTHETIC_VOICE_KEEP_STOP = "$VOICE_MANAGER->A05()V"
private const val CHAT_SCREEN = "Lcom/facebook/orca/threadview/ThreadViewActivity;"
private const val PLAYER_PAUSE = "$VOICE_PLAYER->A08()V"

/** The player's pause, cut down to the wrapper's pause and the line it logs when the clip already ended. */
private val PLAYER_PAUSE_BODY = """
    iget-object v0, p0, LX/e7N;->A02:LX/fQr;
    invoke-interface {v0}, LX/fQr;->pause()V
    const-string v1, "$VOICE_PAUSE_MARK"
    return-void
""".trimIndent()

/** The manager's pause of its current player as 591 writes it (three registers, so p0 is v2). */
private val MANAGER_PAUSE_BODY = """
    iget-object v1, p0, LX/79v;->A02:LX/e7N;
    if-eqz v1, :done
    const/4 v0, 0x0
    iput-boolean v0, p0, LX/79v;->A03:Z
    invoke-virtual {v1}, $PLAYER_PAUSE
    :done
    return-void
""".trimIndent()

/**
 * The manager's stop as 591 writes it, cut down: it stops and releases its current player, which the chat's pause
 * handler and the chat screen's onPause call right after the pause (four registers, so p0 is v3).
 */
private val MANAGER_STOP_BODY = """
    iget-object v1, p0, LX/79v;->A02:LX/e7N;
    if-eqz v1, :done
    const/4 v0, 0x0
    invoke-virtual {v1}, LX/e7N;->A0B()V
    iput-object v0, p0, LX/79v;->A02:LX/e7N;
    :done
    return-void
""".trimIndent()

/** The chat screen's onPause: its fragments' pause first, then the manager's stop. */
private val CHAT_SCREEN_PAUSE_BODY = """
    iget-object v0, p0, $CHAT_SCREEN->A0A:LX/79v;
    invoke-virtual {v0}, $SYNTHETIC_VOICE_KEEP_STOP
    return-void
""".trimIndent()

/** The bubble controller's pause of its clip as it leaves the screen (two registers, so p0 is v1). */
private val CONTROLLER_PAUSE_BODY = """
    iget-object v0, p0, LX/96D;->A01:Landroid/net/Uri;
    if-eqz v0, :done
    iget-object v0, p0, LX/96D;->A03:LX/e7N;
    if-eqz v0, :done
    invoke-virtual {v0}, $PLAYER_PAUSE
    :done
    return-void
""".trimIndent()

private fun field(owner: String, name: String, type: String) =
    ImmutableField(owner, name, type, AccessFlags.PUBLIC.value, null, null, null)

private fun managerPause(body: String = MANAGER_PAUSE_BODY) = fixtureMethod(SYNTHETIC_VOICE_KEEP_PLAYING, body, 3)
private fun controllerPause(body: String = CONTROLLER_PAUSE_BODY) = fixtureMethod(SYNTHETIC_VOICE_KEEP_BUBBLE, body, 2)
private fun managerStop(body: String = MANAGER_STOP_BODY) = fixtureMethod(SYNTHETIC_VOICE_KEEP_STOP, body, 4)

/**
 * The player with its pause, the manager holding it and a focus listener, a bubble's controller holding it and a Uri,
 * and the chat screen whose onPause calls the manager's stop.
 */
internal fun voiceKeepPlayingFixture(
    manager: MutableMethod = managerPause(),
    controller: MutableMethod = controllerPause(),
    stop: MutableMethod = managerStop(),
    focus: Boolean = true,
    extraPause: Boolean = false,
    screenStops: Boolean = true,
): List<MutableClass> = listOf(
    fixtureClass(VOICE_PLAYER, listOf(fixtureMethod(PLAYER_PAUSE, PLAYER_PAUSE_BODY, 3)) +
        if (extraPause) listOf(fixtureMethod("$VOICE_PLAYER->A0B()V", PLAYER_PAUSE_BODY, 3)) else emptyList(),
        extraFields = listOf(field(VOICE_PLAYER, "A02", "LX/fQr;"))),
    fixtureClass(VOICE_MANAGER, listOf(manager, stop), extraFields = listOfNotNull(field(VOICE_MANAGER, "A02", VOICE_PLAYER),
        field(VOICE_MANAGER, "A03", "Z"), if (focus) field(VOICE_MANAGER, "A05", "Landroid/media/AudioManager\$OnAudioFocusChangeListener;") else null)),
    fixtureClass(VOICE_CONTROLLER, listOf(controller), extraFields = listOf(field(VOICE_CONTROLLER, "A01", "Landroid/net/Uri;"),
        field(VOICE_CONTROLLER, "A03", VOICE_PLAYER))),
    fixtureClass(CHAT_SCREEN, listOf(fixtureMethod("$CHAT_SCREEN->onPause()V",
        if (screenStops) CHAT_SCREEN_PAUSE_BODY else "return-void", 1)), extraFields = listOf(field(CHAT_SCREEN, "A0A", VOICE_MANAGER))),
)

private fun MutableMethod.keepCode(): List<Instruction> = implementation!!.instructions.toList()

/** The question went in first, a yes returns, and a no goes on to the first stock instruction, all of them kept. */
private fun assertKeepHook(method: MutableMethod, before: List<Instruction>, label: String) {
    val after = method.keepCode()
    val ask = after[0]
    assertEquals(Opcode.INVOKE_STATIC_RANGE, ask.opcode, label)
    assertEquals(VOICE_KEEP_HELPER, (ask as ReferenceInstruction).reference.toString(), label)
    assertEquals(method.implementation!!.registerCount - 1, (ask as RegisterRangeInstruction).startRegister, label)
    assertEquals(Opcode.MOVE_RESULT, after[1].opcode, label)
    assertEquals(0, (after[1] as OneRegisterInstruction).registerA, label)
    assertEquals(Opcode.IF_EQZ, after[2].opcode, label)
    assertEquals(4, (after[2] as BuilderOffsetInstruction).target.location.index, label)
    assertEquals(Opcode.RETURN_VOID, after[3].opcode, label)
    assertStockKept(before, after.drop(4), label)
}

class VoiceKeepPlayingTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
    }

    /** 0.35.0 hooked the two pauses only, and the stop that follows the composer's pause killed the kept clip (#308). */
    @Test fun bothPausesAndTheManagersStopAskTheSwitchFirst() {
        assertEquals(listOf(SYNTHETIC_VOICE_KEEP_PLAYING, SYNTHETIC_VOICE_KEEP_BUBBLE, SYNTHETIC_VOICE_KEEP_STOP),
            findControls(voiceKeepPlayingFixture()).getValue(VOICE_KEEP_PLAYING).map { it.hookId() })
        val manager = managerPause()
        val controller = controllerPause()
        val stop = managerStop()
        val before = listOf(manager.keepCode(), controller.keepCode(), stop.keepCode())
        injectControl(VOICE_KEEP_PLAYING, mapOf(VOICE_KEEP_PLAYING to listOf(manager, controller, stop)))
        assertKeepHook(manager, before[0], "manager")
        assertKeepHook(controller, before[1], "controller")
        assertKeepHook(stop, before[2], "stop")
    }

    @Test fun aChangedPlayerIsNotTakenAndABranchOntoTheStartIsRefusedBeforeAnyEdit() {
        val cases = listOf(
            "two methods log the pause line" to voiceKeepPlayingFixture(extraPause = true),
            "a manager without its focus listener" to voiceKeepPlayingFixture(focus = false),
            "a controller that doesn't start from its Uri" to voiceKeepPlayingFixture(controller = controllerPause(CONTROLLER_PAUSE_BODY.replace(
                "iget-object v0, p0, LX/96D;->A01:Landroid/net/Uri;\nif-eqz v0, :done\n", ""))),
            "a chat screen whose onPause doesn't stop the manager" to voiceKeepPlayingFixture(screenStops = false),
            "a manager stop that leaves the player alone" to voiceKeepPlayingFixture(stop = managerStop(MANAGER_STOP_BODY.replace(
                "invoke-virtual {v1}, LX/e7N;->A0B()V\n", ""))),
        )
        for ((case, fixture) in cases) {
            assertEquals(emptyList(), findVoiceKeepPlaying(fixture).map { it.hookId() }, case)
            assertEquals(emptyList(), findControls(fixture).getValue(VOICE_KEEP_PLAYING), case)
        }
        // A loop back to the start would ask again on every pass, so the patch stops first.
        val looping = managerPause(MANAGER_PAUSE_BODY.replace("iget-object v1, p0, LX/79v;->A02:LX/e7N;\n",
            ":top\niget-object v1, p0, LX/79v;->A02:LX/e7N;\nif-nez v0, :top\n"))
        val before = looping.keepCode()
        assertEquals(listOf(SYNTHETIC_VOICE_KEEP_PLAYING, SYNTHETIC_VOICE_KEEP_BUBBLE, SYNTHETIC_VOICE_KEEP_STOP),
            findControls(voiceKeepPlayingFixture(manager = looping)).getValue(VOICE_KEEP_PLAYING).map { it.hookId() })
        assertFailsWith<PatchException> { injectControl(VOICE_KEEP_PLAYING, mapOf(VOICE_KEEP_PLAYING to listOf(looping))) }
        assertEquals(before, looping.keepCode())
    }

    @Test fun theManifestGetsTheServiceAndItsPermissionOnce() {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse("""
            <manifest package="com.facebook.orca"><uses-permission android:name="android.permission.FOREGROUND_SERVICE"/><application/></manifest>
        """.trimIndent().byteInputStream())
        document.addVoiceKeep()
        val permissions = document.getElementsByTagName("uses-permission")
        assertEquals(listOf("android.permission.FOREGROUND_SERVICE", "android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK"),
            (0 until permissions.length).map { (permissions.item(it) as Element).getAttribute("android:name") })
        val service = document.getElementsByTagName("service").item(0) as Element
        assertEquals(VOICE_KEEP_SERVICE, service.getAttribute("android:name"))
        assertEquals("false", service.getAttribute("android:exported"))
        assertEquals("mediaPlayback", service.getAttribute("android:foregroundServiceType"))
        assertEquals("application", service.parentNode.nodeName)
    }

    @Tag("native") @Test fun everySupportedBuildGetsTheQuestionOnItsTwoPausesAndItsStop() {
        for (apk in stockApksByProfile()) {
            val code = apk.fileName.toString().substringBeforeLast(".apk").substringAfterLast('-')
            activeProfile = controlProfileFor(code)
            val hooks = findVoiceKeepPlaying(StockFixtureCache.classes(apk))
            assertEquals(3, hooks.size, code)
            assertEquals(activeProfile.hooks.getValue(VOICE_KEEP_PLAYING), hooks.map { it.hookId() }.toSet(), code)
            val methods = hooks.map { MutableMethod(it) }
            val before = methods.map { it.keepCode() }
            injectControl(VOICE_KEEP_PLAYING, mapOf(VOICE_KEEP_PLAYING to methods))
            methods.forEachIndexed { i, method -> assertKeepHook(method, before[i], "$code ${method.hookId()}") }
        }
    }
}

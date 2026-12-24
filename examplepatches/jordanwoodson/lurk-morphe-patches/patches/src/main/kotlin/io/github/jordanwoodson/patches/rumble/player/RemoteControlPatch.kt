package io.github.jordanwoodson.patches.rumble.player

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.rumble.settings.rumbleSettings
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.rumble.shared.Constants.COMPATIBILITY_RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.RUMBLE_REMOTE
import io.github.jordanwoodson.patches.shared.Dispatch
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.askBefore
import io.github.jordanwoodson.patches.shared.bridge
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting

/** Video info while paused sits under this switch. */
internal const val REMOTE_KEYS = "remote_keys"
private const val MAIN_ACTIVITY = "Lcom/rumble/battles/landing/RumbleMainActivity;"

@Suppress("unused")
val remoteControlPatch = bytecodePatch(
    name = "Remote control",
    description = "Controls playback with a TV remote, gamepad or keyboard.",
) {
    compatibleWith(COMPATIBILITY_RUMBLE)
    dependsOn(settingsPatch, pagePlayerPatch)

    execute {
        val page = pagePlayer ?: throw RUMBLE.error("the video page's player wasn't matched")
        val player = page.type
        val play = page.call(MEDIA_PLAY, "()V", "play")
        val pause = page.call(MEDIA_PAUSE, "()V", "pause")
        val canSeek = page.canSeek
        val seekForward = page.call(MEDIA_FAST_FORWARD, "(I)V", "seek forward")
        val seekBack = page.call(MEDIA_REWIND, "(I)V", "seek back")
        if (play == pause || seekForward == seekBack || page.call(MEDIA_REWIND, "()Z", "can seek") != canSeek) {
            throw PatchException("Rumble: the TV key handler's branches no longer match play, pause and seek")
        }

        bridge(
            RUMBLE_REMOTE,
            "canSeek",
            "check-cast p0, ${player.type}\ninvoke-virtual { p0 }, ${page.ref(canSeek)}\nmove-result v0\nreturn v0",
            locals = 1,
        )
        mapOf("play" to play, "pause" to pause).forEach { (stub, method) ->
            bridge(RUMBLE_REMOTE, stub, "check-cast p0, ${player.type}\ninvoke-virtual { p0 }, ${page.ref(method)}\nreturn-void")
        }
        mapOf("seekBack" to seekBack, "seekForward" to seekForward).forEach { (stub, method) ->
            bridge(RUMBLE_REMOTE, stub, "check-cast p0, ${player.type}\ninvoke-virtual { p0, p1 }, ${page.ref(method)}\nreturn-void")
        }

        // Keys reach the main activity (named in the manifest) before its views: it gets a dispatchKeyEvent that
        // asks the extension first and otherwise dispatches as Activity does.
        mutableClassDefBy(MAIN_ACTIVITY).askBefore(Dispatch.KEY, RUMBLE_REMOTE, "Rumble")

        leaveFixedLandscape()

        Locators.record("rumble.remote_keys.play", play)
        Locators.record("rumble.remote_keys.pause", pause)
        Locators.record("rumble.remote_keys.can_seek", canSeek)
        Locators.record("rumble.remote_keys.seek_back", seekBack)
        Locators.record("rumble.remote_keys.seek_forward", seekForward)

        rumbleSettings.add(
            SwitchSetting(
                REMOTE_KEYS,
                "Remote control",
                "Press OK or Space to pause, left or right to skip, and Back to leave the player.",
                Section.PLAYBACK,
                default = true,
            ),
        )
    }
}

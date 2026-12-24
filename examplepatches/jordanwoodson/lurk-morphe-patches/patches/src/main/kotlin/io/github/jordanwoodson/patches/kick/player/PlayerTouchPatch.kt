package io.github.jordanwoodson.patches.kick.player

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.kick.settings.kickMatch
import io.github.jordanwoodson.patches.kick.settings.kickSettingsPatch
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.shared.Dispatch
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.askBefore

/** Smali descriptor of the extension's player touch class. */
internal const val KICK_TOUCH = "Lio/github/jordanwoodson/extension/shared/kick/KickTouch;"
private const val SCREEN_STACK = "Lcom/swmansion/rnscreens/ScreenStack;"

/**
 * Kick's player controls are React Native views over the native player view, and they take the touches, so Lurk's
 * player touches (Player gestures) are taken where a touch enters the app: MainActivity gets a
 * dispatchTouchEvent that asks KickTouch first and otherwise dispatches as its superclass does. KickTouch does
 * nothing unless a switch of a patch that depends on this one is on.
 */
internal val kickPlayerTouchPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_KICK)
    dependsOn(kickSettingsPatch)

    execute {
        val activity = MainActivityCreateFingerprint.kickMatch("MainActivity.onCreate").classDef
        // The touch counts when it starts on Kick's player view; the extension gets the class, not its name.
        val playerView = PlayerViewSetPlayerFingerprint.kickMatch("player view setVideoPlayer").classDef.type
        activity.askBefore(Dispatch.TOUCH, KICK_TOUCH, "Kick", target = playerView)
        // KickTouch finds an open sheet by the name of the view that holds Kick's screens.
        classDefByOrNull(SCREEN_STACK) ?: throw PatchException("Kick: React Native's ScreenStack is missing or renamed")
        Locators.record("kick.player_touch.activity", activity.type)
        Locators.record("kick.player_touch.player_view", playerView)
    }
}

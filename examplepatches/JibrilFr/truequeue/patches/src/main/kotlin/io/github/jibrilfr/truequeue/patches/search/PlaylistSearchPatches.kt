package io.github.jibrilfr.truequeue.patches.search

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import io.github.jibrilfr.truequeue.patches.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import io.github.jibrilfr.truequeue.patches.shared.EXTENSION
import io.github.jibrilfr.truequeue.patches.shared.changeMessage
import io.github.jibrilfr.truequeue.patches.shared.settingsPatch
import io.github.jibrilfr.truequeue.patches.shared.showSetting

private const val SEARCH_BUTTON = "$EXTENSION/search/SearchButton;"
private const val SEARCH_KEYBOARD = "$EXTENSION/search/SearchKeyboard;"

@Suppress("unused")
val playlistSearchButtonPatch = patch(
    name = "Playlist search button",
    description =
    "Shows a search button at the top of playlists. It takes the place of the \"Share\" or comments button, " +
        "which goes in the menu.",
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    dependsOn(settingsPatch)

    execute {
        showSetting("hasSearchButton")
        ShowHeaderFingerprint.method.changeMessage(1, "$SEARCH_BUTTON->changeHeader")
        OpenMenuFingerprint.method.changeMessage(0, "$SEARCH_BUTTON->changeMenu")
    }
}

@Suppress("unused")
val playlistSearchKeyboardPatch = patch(
    name = "Keep keyboard in playlist search",
    description = "Going back while searching in a playlist closes the keyboard first, and not the search. " +
        "Touching the results does not close the keyboard anymore, scrolling them does.",
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    dependsOn(settingsPatch)

    execute {
        showSetting("hasSearchKeyboard")
        val getAction = TouchResultsFingerprint.instructionMatches.first()
        val event = getAction.getInstruction<FiveRegisterInstruction>().registerC
        TouchResultsFingerprint.method.replaceInstruction(
            getAction.index,
            "invoke-static { p1, v$event }, $SEARCH_KEYBOARD->action(Landroid/view/View;Landroid/view/MotionEvent;)I",
        )
    }
}

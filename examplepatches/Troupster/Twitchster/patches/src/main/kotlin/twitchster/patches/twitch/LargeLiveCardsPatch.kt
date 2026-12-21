package twitchster.patches.twitch

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import twitchster.patches.twitch.Constants.EXTENSION
import twitchster.patches.twitch.Constants.HOME_LAYOUT
import twitchster.patches.twitch.Constants.TWITCH_CHECKED

/**
 * The method that builds the Following list takes a boolean: true makes each live channel a
 * large card (picture on top, details below), false a compact row. The parameter is set to
 * true at the start of the method.
 */
@Suppress("unused")
val largeLiveCardsPatch = patch(
    name = "Large live channel cards",
    description = "On the Following tab, shows each live channel as a large card with the picture on top " +
        "instead of a compact row. With \"Live channels in columns\" this gives a grid of cards in landscape.",
) {
    compatibleWith(TWITCH_CHECKED)

    extendWith(EXTENSION)

    dependsOn(applicationHookPatch, classicHomePatch)

    execute {
        val page = findFollowingPage()
        val (type, name) = page.listBuilder
        val method = mutableClassDefBy(type).methods.single { candidate ->
            candidate.name == name && candidate.parameters().count { it == "Z" } == 1 &&
                candidate.implementation?.instructions?.any { true } == true
        }
        val parameters = method.parameters()
        if (parameters.any { it == "J" || it == "D" }) throw PatchException("List builder changed: wide parameters")
        val self = if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
        val flag = self + parameters.indexOf("Z")
        method.addInstructions(
            0,
            """
                invoke-static/range {p$flag .. p$flag}, $HOME_LAYOUT->largeCards(Z)Z
                move-result p$flag
            """,
        )
        enableFeature("enableLargeCards")
    }
}

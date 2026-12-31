package app.crack.patches.misc

import app.crack.patches.palace.CHAT_PLUGIN
import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch

/**
 * Small changes to Crack's tabs, story pages, chat modes, chat images, notifications, daily attendance,
 * presses after a scroll, and launcher icon, each with a setting in the app's settings, and the web
 * checkout in the Cracker shop and the fixes for comments posted several times and for an empty sheet
 * over the chat input on foldables, which have none.
 *
 * The Palace plugin `qol` in `crack/plugins` does the work, and `third-tab` that of the tab in 쿠지's
 * place, whose setting `qol` shows. The seasonal launcher aliases, such as
 * `MainActivityChristmas`, stay in the manifest: removing one would leave a phone that already shows
 * that icon with no launcher entry, since `MainActivityDefault` is disabled there until Crack
 * switches back.
 */
@Suppress("unused")
val qualityOfLifePatch = patch(
    name = "Quality of life",
    description = "Makes small improvements across Crack, with settings under \"편의 기능\" in the app's settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)

    dependsOn(palacePatch)

    execute {
        embedPalacePlugin(CHAT_PLUGIN)
        embedPalacePlugin("qol")
        embedPalacePlugin("third-tab")
    }
}

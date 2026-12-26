package app.crack.patches.misc

import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch

/**
 * Small changes to Crack's tabs, story pages, chat modes, chat images, notifications, daily attendance,
 * presses after a scroll, and launcher icon, each with a setting in the app's settings, and the web
 * checkout in the Cracker shop, which has none.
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
    description = "Stops the 홈 tab from switching homes, lets you put 내 작품 or the feeds of the creators you follow in place of the 쿠지 tab, shows the unsafety badge on story pages, opens story thumbnails, shows how each chat mode's model is doing, edits the parameters of a chat's SVG images on a long press, makes the tabs of a creator's page work after scrolling, keeps the default app icon, can bring back the older story page, can list new works in place of likes in the notifications, and can claim the daily free crackers when you open Crack. Each has a setting in the app's settings. Also buys crackers through the web shop's checkout at its prices, which is always on.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)

    dependsOn(palacePatch)

    execute {
        embedPalacePlugin("qol")
        embedPalacePlugin("third-tab")
    }
}

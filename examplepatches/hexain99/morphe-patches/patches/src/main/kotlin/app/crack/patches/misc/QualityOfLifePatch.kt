package app.crack.patches.misc

import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch

/**
 * Small changes to Crack's tabs, story pages, notifications, Cracker shop, daily attendance, and launcher
 * icon, each with a switch in the app's settings.
 *
 * The Palace plugin `qol` in `crack/plugins` does the work. The seasonal launcher aliases, such as
 * `MainActivityChristmas`, stay in the manifest: removing one would leave a phone that already shows
 * that icon with no launcher entry, since `MainActivityDefault` is disabled there until Crack
 * switches back.
 */
@Suppress("unused")
val qualityOfLifePatch = patch(
    name = "Quality of life",
    description = "Stops the 홈 tab from switching homes, puts 내 작품 in place of the 쿠지 tab, shows the unsafety badge on story pages, opens story thumbnails, opens the Cracker shop on the web, keeps the default app icon, can bring back the older story page, can list new works in place of likes in the notifications, and can claim the daily free crackers when you open Crack. Each has a switch in the app's settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)

    dependsOn(palacePatch)

    execute {
        embedPalacePlugin("qol")
    }
}

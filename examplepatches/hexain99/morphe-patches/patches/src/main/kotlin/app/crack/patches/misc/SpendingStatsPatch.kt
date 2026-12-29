package app.crack.patches.misc

import app.crack.patches.palace.embedPalacePlugin
import app.crack.patches.palace.palacePatch
import app.crack.patches.shared.Constants.COMPATIBILITY_CRACK
import app.morphe.patcher.patch.patch

/**
 * Adds statistics of the crackers and money the account spent, and of when the crackers it has left expire, to MY.
 *
 * The Palace plugin `spending-stats` in `crack/plugins` adds the row and draws the screens it opens.
 */
@Suppress("unused")
val spendingStatsPatch = patch(
    name = "Spending statistics",
    description = "Adds a page to MY that charts the crackers and money you spent, with your top stories, chat modes, and extras, and lists when the crackers you have left expire.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CRACK)

    dependsOn(palacePatch)

    execute {
        embedPalacePlugin("spending-stats")
    }
}

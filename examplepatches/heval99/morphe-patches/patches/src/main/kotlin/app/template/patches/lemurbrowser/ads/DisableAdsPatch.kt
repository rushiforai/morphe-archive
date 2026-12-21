package app.template.patches.lemurbrowser.ads

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_LEMUR_BROWSER
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked

/**
 * Lemur has no ad SDK; its ads come from its own bootstrap server:
 *  1. Placement banners and the app pop-up: the placement lookup returns an empty list, which is what
 *     it returns for VIP members, so no banner row or pop-up is built.
 *  2. Discover feed: an article whose type is "ad" is not renderable, so the feed skips it.
 *  3. Sponsored home tiles: no server tile is displayable, so none is merged into the speed dial.
 *     The user's own speed-dial entries are not home tiles and stay.
 */
@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "Disable ads",
    description = "Removes Lemur's banners, pop-ups, sponsored tiles and feed ads.",
) {
    compatibleWith(COMPATIBILITY_LEMUR_BROWSER)

    execute {
        PlacementBannersFingerprint.method.addInstructionsChecked(
            0,
            """
                invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                move-result-object v0
                return-object v0
            """,
        )

        NewsArticleRenderableFingerprint.method.addInstructionsWithLabelsChecked(
            0,
            """
                invoke-virtual {p0}, $NEWS_ARTICLE_BEAN->isAd()Z
                move-result v0
                if-eqz v0, :morphe_not_ad
                const/4 v0, 0x0
                return v0
                :morphe_not_ad
                nop
            """,
        )

        HomeTileDisplayableFingerprint.method.returnEarly(false)
    }
}

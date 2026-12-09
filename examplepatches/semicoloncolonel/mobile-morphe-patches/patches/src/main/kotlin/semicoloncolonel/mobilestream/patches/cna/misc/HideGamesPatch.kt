package semicoloncolonel.mobilestream.patches.cna.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.cna.shared.Constants
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod

// CNA (Channel NewsAsia) 4.5.2. CNA inserts a "CNA Games" card in the middle of
// a news article: a title, a horizontal list of mini games, and a "Show more"
// button, laid out by item_article_game_card. The card is a RecyclerView item,
// and three view holders bind it, one per article style: the regular article
// (r), the branded luxury article, and the branded lifestyle article. Each is a
// RecyclerView.ViewHolder whose bind method is named "u" and takes that style's
// game-card item, and each holder also has a helper that takes a Game, which no
// other view holder does, so that pair identifies exactly the three.
//
// The bind now hides the card's item view and returns before it is populated.
// The holder's other methods read the item through a null check, so leaving it
// unbound is safe. GameCardHider collapses the item view to zero height, which
// a RecyclerView keeps for a GONE item root, so no empty space is left where
// the card used to be.

private const val GAME = "Lcom/channelnewsasia/content/model/Game;"
private const val GAME_CARD_HIDER = "Lsemicoloncolonel/mobilestream/extension/cna/GameCardHider;"
private const val VIEW_HOLDER = "Landroidx/recyclerview/widget/RecyclerView\$ViewHolder;"

@Suppress("unused")
val hideGamesPatch = bytecodePatch(
    name = "Hide games",
    description = "Hides the CNA Games card that appears in the middle of news articles.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val hidden = forEachMatchingMethod(
            // The three game-card view holders: each declares a helper that
            // takes a Game, which the game tab's holders do not.
            { classDef -> classDef.methods.any { method -> GAME in method.parameterTypes.map { it.toString() } } },
            // Its bind method: u(gameCardItem) returning void.
            {
                it.name == "u" &&
                    it.returnType == "V" &&
                    it.parameterTypes.size == 1 &&
                    it.parameterTypes.first().toString().startsWith("L")
            },
        ) {
            // p0 is "this"; read the holder's itemView, collapse it, and return
            // before the original bind runs. Only p0 is touched, so the method
            // needs no extra register.
            it.addInstructions(
                0,
                """
                    iget-object p0, p0, $VIEW_HOLDER->itemView:Landroid/view/View;
                    invoke-static { p0 }, $GAME_CARD_HIDER->hide(Landroid/view/View;)V
                    return-void
                """,
            )
        }
        if (hidden == 0) throw PatchException("CNA in-article game card view holders not found")
    }
}

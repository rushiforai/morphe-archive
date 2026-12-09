package semicoloncolonel.mobilestream.extension.cna;

import android.view.View;
import android.view.ViewGroup;

/**
 * CNA "Hide games": collapses the "CNA Games" card that CNA inserts in the
 * middle of a news article. The card is a RecyclerView item whose root is a
 * ConstraintLayout; setting it to GONE is not enough, because a RecyclerView
 * measures each item by its layout params and keeps the reserved height, so
 * the card's row is also given zero height and zero margins. Article text,
 * images, and other blocks are left untouched.
 */
@SuppressWarnings("unused")
public final class GameCardHider {
    private GameCardHider() {
    }

    /** Collapses a game card's item view. Called from each game-card view holder's bind. */
    public static void hide(View card) {
        if (card == null) return;
        card.setVisibility(View.GONE);
        ViewGroup.LayoutParams params = card.getLayoutParams();
        if (params != null) {
            params.height = 0;
            if (params instanceof ViewGroup.MarginLayoutParams) {
                ((ViewGroup.MarginLayoutParams) params).setMargins(0, 0, 0, 0);
            }
            card.setLayoutParams(params);
        }
    }
}

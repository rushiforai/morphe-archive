package dev.syrup.tekelsilen.extension;

import android.view.View;
import android.view.ViewParent;
import android.widget.LinearLayout;

import app.reseam.runtime.Export;

/** Hides views of the app that hold nothing but promotions. */
@SuppressWarnings("unused")
public final class Views {
    private Views() {
    }

    @Export
    public static void hide(View view) {
        if (view != null) view.setVisibility(View.GONE);
    }

    /**
     * Hides the column with the two small cards next to the bill. Without a fixed sum of weights, the bill
     * shares the row with whatever is still visible next to it.
     */
    @Export
    public static void hideOfferColumn(View offerCard) {
        if (offerCard == null || !(offerCard.getParent() instanceof View)) return;
        View column = (View) offerCard.getParent();
        column.setVisibility(View.GONE);
        ViewParent row = column.getParent();
        if (row instanceof LinearLayout) ((LinearLayout) row).setWeightSum(0f);
    }
}

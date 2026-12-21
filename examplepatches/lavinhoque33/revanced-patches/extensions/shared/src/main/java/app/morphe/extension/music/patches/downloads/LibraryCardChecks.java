/*
 * Modified by lavin33, 2026-12-04.
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-01.
 */
package app.morphe.extension.music.patches.downloads;

import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;

/**
 * The green check on a stream-downloaded playlist shown as a card of the Library's grid view. A card has no end
 * slot like a list row, so the same check sits on the thumbnail's bottom-end corner, in the overlay container
 * the card already has: nothing around it moves. Main thread only; the cards and their models are held weakly.
 */
final class LibraryCardChecks {
    private static final int CHECK_DP = 22;
    private static final int CHECK_PADDING_DP = 1;
    private static final int CHECK_MARGIN_DP = 8;

    private static final Map<View, Card> cards = new WeakHashMap<>();

    private static final class Card {
        @Nullable String sourceId;
        WeakReference<DownloadedCheck> check = new WeakReference<>(null);
    }

    private LibraryCardChecks() {}

    /** A card was bound with its model; the check follows the playlist the model opens. */
    static void onBound(View card, Object model) {
        boolean possible = DownloadedMarkers.mayCheckLibraryPlaylists();
        Card state = cards.get(card);
        if (state == null) {
            if (!possible) return;

            state = new Card();
            cards.put(card, state);
        }

        byte[] bytes = possible ? DownloadedModels.serialize(model) : null;
        state.sourceId = bytes == null ? null : LibraryPlaylistId.of(bytes);
        apply(card, state);
    }

    /** Re-evaluates every known card, after a stream copy or a playlist changed. */
    static void refreshAll() {
        for (Map.Entry<View, Card> entry : new ArrayList<>(cards.entrySet())) {
            View card = entry.getKey();
            if (card == null) continue;

            try {
                apply(card, entry.getValue());
            } catch (Exception ex) {
                Logger.printException(() -> "Could not refresh a downloaded card", ex);
            }
        }
    }

    private static void apply(View card, Card state) {
        StreamIndicators.hide(card);
        FrameLayout overlay = overlayOf(card);
        if (overlay != null && DownloadedMarkers.enabled()
                && StreamIndicators.bind(card, overlay, state.sourceId, true)) {
            hide(state);
            return;
        }
        boolean saved = DownloadedMarkers.enabled() && DownloadedMarkers.isStreamPlaylistSaved(state.sourceId)
                && LibraryPageScope.contains(card, () -> recheck(card));
        if (saved) show(card, state);
        else hide(state);
    }

    private static void recheck(View card) {
        Card state = cards.get(card);
        if (state != null) apply(card, state);
    }

    private static void show(View card, Card state) {
        DownloadedCheck check = state.check.get();
        FrameLayout overlay = overlayOf(card);
        if (overlay == null) return;

        if (check == null || check.getParent() != overlay) {
            check = DownloadedCheck.create(card.getContext(), true);
            if (check == null) return;

            int size = DownloadedCheck.dp(CHECK_DP);
            int padding = DownloadedCheck.dp(CHECK_PADDING_DP);
            int margin = DownloadedCheck.dp(CHECK_MARGIN_DP);
            check.setPadding(padding, padding, padding, padding);
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size, Gravity.BOTTOM | Gravity.END);
            params.setMargins(margin, margin, margin, margin);
            overlay.addView(check, params);
            state.check = new WeakReference<>(check);
        }
        check.restyle();
        check.setShown(true);
    }

    private static void hide(Card state) {
        DownloadedCheck check = state.check.get();
        if (check != null) check.setShown(false);
    }

    @Nullable
    private static FrameLayout overlayOf(View card) {
        int id = ResourceUtils.getIdIdentifier("thumbnail_corner_overlay_container");
        return id != 0 && card.findViewById(id) instanceof FrameLayout overlay ? overlay : null;
    }
}

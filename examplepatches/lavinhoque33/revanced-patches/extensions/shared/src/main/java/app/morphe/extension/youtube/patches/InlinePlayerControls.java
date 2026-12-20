/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-19.
 */

package app.morphe.extension.youtube.patches;

import android.graphics.Rect;
import android.view.View;
import android.view.ViewTreeObserver;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.utils.ResourceUtils;

/**
 * Tells if the inline player of a feed card shows its mute and captions buttons over the thumbnail.
 * <p>
 * The app decides per feed: Home shows the buttons, the Subscriptions feed does not. Both layouts contain
 * the two buttons, which stay {@code gone} where the app does not show them (or are not inflated yet), so
 * what counts is if one of them is visible over the card, not the name of the feed.
 * <p>
 * The buttons are not part of the card, and they appear after the card started to play, so while a card
 * plays inline this watches the layout of the window and redraws the card when the buttons appear or go.
 */
final class InlinePlayerControls implements ViewTreeObserver.OnGlobalLayoutListener {
    private static final String[] BUTTON_IDS = {"audio_toggle", "caption_toggle"};

    private final WeakReference<View>[] buttonRefs = newButtonRefs();
    private final Rect cardBounds = new Rect();
    private final Rect buttonBounds = new Rect();
    private final int[] location = new int[2];
    private int[] buttonIds;
    private boolean known;
    private boolean shown;
    private WeakReference<View> watchedCard = new WeakReference<>(null);
    @Nullable
    private ViewTreeObserver observer;

    /**
     * @return If a mute or captions button of the inline player is visible over the card.
     */
    boolean areShown(View card) {
        if (!known) {
            shown = findShownButton(card);
            known = true;
        }
        return shown;
    }

    /**
     * Redraws the card when the buttons appear or go, until {@link #stopWatching()}.
     */
    void watch(View card) {
        if (watchedCard.get() == card && observer != null) return;

        stopWatching();
        watchedCard = new WeakReference<>(card);
        observer = card.getViewTreeObserver();
        observer.addOnGlobalLayoutListener(this);
    }

    void stopWatching() {
        if (observer != null && observer.isAlive()) observer.removeOnGlobalLayoutListener(this);
        observer = null;
        watchedCard.clear();
        known = false;
    }

    @Override
    public void onGlobalLayout() {
        View card = watchedCard.get();
        if (card == null) {
            stopWatching();
            return;
        }
        final boolean wasShown = known && shown;
        shown = findShownButton(card);
        known = true;
        if (shown != wasShown) card.invalidate();
    }

    private boolean findShownButton(View card) {
        View root = card.getRootView();
        if (buttonIds == null) buttonIds = resolveButtonIds();

        for (int i = 0; i < buttonIds.length; i++) {
            View button = buttonRefs[i].get();
            if (button == null || button.getRootView() != root) {
                button = buttonIds[i] > 0 ? root.findViewById(buttonIds[i]) : null;
                buttonRefs[i] = new WeakReference<>(button);
            }
            if (button != null && button.isShown() && isOver(card, button)) return true;
        }
        return false;
    }

    private boolean isOver(View card, View button) {
        card.getLocationInWindow(location);
        cardBounds.set(location[0], location[1], location[0] + card.getWidth(), location[1] + card.getHeight());
        button.getLocationInWindow(location);
        buttonBounds.set(location[0], location[1], location[0] + button.getWidth(), location[1] + button.getHeight());
        return Rect.intersects(cardBounds, buttonBounds);
    }

    private static int[] resolveButtonIds() {
        int[] ids = new int[BUTTON_IDS.length];
        for (int i = 0; i < ids.length; i++) {
            ids[i] = ResourceUtils.getIdIdentifier(BUTTON_IDS[i]);
        }
        return ids;
    }

    @SuppressWarnings("unchecked")
    private static WeakReference<View>[] newButtonRefs() {
        WeakReference<View>[] refs = new WeakReference[BUTTON_IDS.length];
        for (int i = 0; i < refs.length; i++) {
            refs[i] = new WeakReference<>(null);
        }
        return refs;
    }
}

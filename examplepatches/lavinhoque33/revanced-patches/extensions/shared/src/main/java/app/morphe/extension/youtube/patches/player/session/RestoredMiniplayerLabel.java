/*
 * Copyright (C) 2026 lavinhoque33
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-11.
 *
 * Ported from Morphe's "Continue watching on startup":
 * Copyright 2026 Morphe. https://github.com/MorpheApp/morphe-patches/pull/5436
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.player.session;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.LocaleList;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.ui.Dim;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.player.MiniplayerPatch;

/**
 * The "Continue watching" label of the restored session (YouTube's own translated string). It is a view of the
 * window of the app, placed over the bottom of the floating miniplayer and moved with it, and the Minimal bars say
 * it in front of the channel name instead, as they have no room above the video.
 */
public final class RestoredMiniplayerLabel implements ViewTreeObserver.OnPreDrawListener,
        View.OnAttachStateChangeListener {
    private static final int LABEL_TEXT_SIZE_SP = 10;
    private static final int LABEL_BACKGROUND_COLOR = 0xE6212121;
    private static final String SEPARATOR = " \u00B7 ";

    @Nullable
    private static volatile RestoredMiniplayerLabel current;

    private final FrameLayout decor;
    private final ViewTreeObserver observer;
    private final int watchPlayerId;
    private final android.graphics.Rect playerBounds = new android.graphics.Rect();
    private final TextView label;
    @Nullable
    private LocaleList displayLocales;
    private int availableWidth;
    private boolean added;

    private RestoredMiniplayerLabel(FrameLayout decor) {
        this.decor = decor;
        observer = decor.getViewTreeObserver();
        watchPlayerId = ResourceUtils.getIdIdentifier("watch_player");
        label = createLabel();
    }

    /**
     * The label of the Premium "Continue watching" miniplayer of the app, which the app translates.
     */
    public static String resumeLabel() {
        return ResourceUtils.getString("continue_watching_ready_to_resume");
    }

    /**
     * @return What the subtitle of a Minimal bar says while the restored session waits to be played, which keeps
     * the channel the video is of.
     */
    public static String subtitle(String label, String channel) {
        return channel.isEmpty() ? label : label + SEPARATOR + channel;
    }

    static void refresh() {
        if (current == null && !PlaybackSessionPatch.isRestoredAwaitingPlayback()) return;

        Utils.runOnMainThreadNowOrLater(() -> {
            View decor = PlaybackSessionPatch.restoredMiniplayerDecor();
            RestoredMiniplayerLabel label = current;
            if (label != null && label.decor != decor) label.stop();
            if (current != null || !(decor instanceof FrameLayout root) || !root.isAttachedToWindow()) return;

            // The bars say it in their subtitle.
            MiniplayerPatch.MiniplayerType type = MiniplayerPatch.getCurrentMiniplayerType();
            if (type == MiniplayerPatch.MiniplayerType.MINIMAL_BAR
                    || type == MiniplayerPatch.MiniplayerType.MINIMAL_BAR_2) {
                return;
            }

            RestoredMiniplayerLabel presenter = new RestoredMiniplayerLabel(root);
            current = presenter;
            root.addOnAttachStateChangeListener(presenter);
            presenter.observer.addOnPreDrawListener(presenter);
            root.invalidate();
        });
    }

    private TextView createLabel() {
        TextView view = new TextView(decor.getContext());
        view.setTextColor(Color.WHITE);
        view.setTextSize(LABEL_TEXT_SIZE_SP);
        view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        view.setSingleLine(true);
        view.setEllipsize(TextUtils.TruncateAt.END);
        view.setIncludeFontPadding(false);
        view.setPadding(Dim.dp4, Dim.dp2, Dim.dp4, Dim.dp2);
        GradientDrawable background = new GradientDrawable();
        background.setColor(LABEL_BACKGROUND_COLOR);
        background.setCornerRadius(Dim.dp4);
        view.setBackground(background);
        // Touches go to the miniplayer below.
        view.setClickable(false);
        view.setFocusable(false);
        view.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.LEFT));
        view.setVisibility(View.INVISIBLE);

        return view;
    }

    @Override
    public boolean onPreDraw() {
        if (PlaybackSessionPatch.restoredMiniplayerDecor() != decor) {
            stop();
            return true;
        }

        View player = watchPlayerId == 0 ? null : decor.findViewById(watchPlayerId);
        if (!getPlayerBounds(player)) {
            player = PlaybackSessionPatch.observedWatchPlayer();
            if (!getPlayerBounds(player)) {
                removeLabel();
                return true;
            }
        }

        final int margin = Dim.dp6;
        final int width = playerBounds.width() - 2 * margin;
        if (width <= 0 || playerBounds.height() <= 2 * margin) {
            removeLabel();
            return true;
        }

        LocaleList locales = player.getResources().getConfiguration().getLocales();
        if (!locales.equals(displayLocales)) {
            label.setText(resumeLabel());
            displayLocales = locales;
        }
        if (width != availableWidth) {
            label.setMaxWidth(width);
            availableWidth = width;
        }
        if (!added) {
            decor.addView(label);
            added = true;
            Logger.printDebug(() -> "Showing restored miniplayer label over " + playerBounds);
        }

        // The size is known once the label was laid out, which the next pass does.
        final int labelWidth = label.getWidth();
        final int labelHeight = label.getHeight();
        if (labelWidth > 0) {
            final boolean rtl = player.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            label.setTranslationX(rtl ? playerBounds.right - margin - labelWidth : playerBounds.left + margin);
            label.setTranslationY(playerBounds.bottom - margin - labelHeight);
            label.setVisibility(View.VISIBLE);
        }

        return true;
    }

    private boolean getPlayerBounds(@Nullable View player) {
        return player != null && player.getRootView() == decor && player.isShown()
                && player.getGlobalVisibleRect(playerBounds);
    }

    private void removeLabel() {
        label.setVisibility(View.INVISIBLE);
        if (!added) return;

        decor.removeView(label);
        added = false;
    }

    private void stop() {
        removeLabel();
        if (observer.isAlive()) observer.removeOnPreDrawListener(this);
        decor.removeOnAttachStateChangeListener(this);
        if (current == this) current = null;
    }

    @Override
    public void onViewAttachedToWindow(View view) {
    }

    @Override
    public void onViewDetachedFromWindow(View view) {
        stop();
    }
}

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

import android.graphics.drawable.Drawable;
import android.os.LocaleList;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;

import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.videoplayer.PlayPauseIcons;
import app.morphe.extension.youtube.videoplayer.PlayerIcons;

/**
 * Keeps the play button of the floating miniplayer shown, with the play icon, while the restored session has not
 * played. The app hides the controls of a player that has not started, and shows a pause icon for one that was
 * told to play.
 */
final class RestoredMiniplayerControls implements ViewTreeObserver.OnPreDrawListener,
        View.OnAttachStateChangeListener {
    private static final String[] PLAY_ICONS = {
            "yt_fill_experimental_play_vd_theme_24", "yt_fill_play_arrow_vd_theme_24", "player_play"
    };

    private static volatile WeakReference<RestoredMiniplayerControls> current = new WeakReference<>(null);

    private final View overlay;
    private final ImageView action;
    @Nullable
    private ViewTreeObserver observer;
    @Nullable
    private Drawable playIcon;
    @Nullable
    private Drawable nativeIcon;
    @Nullable
    private CharSequence nativeDescription;
    private int nativeOverlayVisibility;
    private int nativeActionVisibility;
    private float nativeActionAlpha;
    private boolean forcingPlay;
    private String playDescription = "";
    @Nullable
    private LocaleList displayLocales;

    private RestoredMiniplayerControls(View overlay, ImageView action) {
        this.overlay = overlay;
        this.action = action;
    }

    /**
     * @param actionView The action button of the modern miniplayer overlay.
     */
    static void bind(@Nullable View actionView) {
        if (!(actionView instanceof ImageView action) || !(action.getParent() instanceof View parent)) return;

        RestoredMiniplayerControls previous = current.get();
        if (previous != null && previous.action == action) return;
        if (previous != null) {
            previous.stop();
            previous.action.removeOnAttachStateChangeListener(previous);
        }

        RestoredMiniplayerControls controls = new RestoredMiniplayerControls(parent, action);
        current = new WeakReference<>(controls);
        action.addOnAttachStateChangeListener(controls);
        controls.update();
    }

    static void refresh() {
        if (current.get() == null) return;

        Utils.runOnMainThreadNowOrLater(() -> {
            RestoredMiniplayerControls controls = current.get();
            if (controls != null) controls.update();
        });
    }

    private void update() {
        if (!canShowPlaybackControls()) {
            stop();
            return;
        }

        if (observer == null) {
            playIcon = findPlayIcon();
            updatePlayDescription();
            nativeOverlayVisibility = overlay.getVisibility();
            nativeActionVisibility = action.getVisibility();
            nativeActionAlpha = action.getAlpha();
            observer = action.getViewTreeObserver();
            observer.addOnPreDrawListener(this);
        }
        onPreDraw();
    }

    @Nullable
    private Drawable findPlayIcon() {
        Drawable styled = PlayerIcons.styledDrawable(PlayPauseIcons.PLAY);
        if (styled != null) return styled;

        for (String name : PLAY_ICONS) {
            int id = ResourceUtils.getDrawableIdentifier(name);
            if (id != 0) return action.getContext().getDrawable(id);
        }

        return null;
    }

    private boolean canShowPlaybackControls() {
        return PlaybackSessionPatch.isRestoredAwaitingPlayback() && PlaybackSessionPatch.ownsMiniplayerControls(action);
    }

    private void updatePlayDescription() {
        LocaleList locales = action.getResources().getConfiguration().getLocales();
        if (locales.equals(displayLocales)) return;

        playDescription = ResourceUtils.getString("accessibility_play");
        displayLocales = locales;
    }

    @Override
    public boolean onPreDraw() {
        if (!canShowPlaybackControls()) {
            stop();
            return true;
        }

        if (overlay.getVisibility() != View.VISIBLE) nativeOverlayVisibility = overlay.getVisibility();
        if (action.getVisibility() != View.VISIBLE) nativeActionVisibility = action.getVisibility();
        if (action.getAlpha() != 1f) nativeActionAlpha = action.getAlpha();

        if (!forcingPlay || action.getDrawable() != playIcon) nativeIcon = action.getDrawable();
        if (!forcingPlay || !playDescription.equals(action.getContentDescription())) {
            nativeDescription = action.getContentDescription();
        }
        forcingPlay = true;
        updatePlayDescription();
        showControls();

        return true;
    }

    private void showControls() {
        if (overlay.getVisibility() != View.VISIBLE) overlay.setVisibility(View.VISIBLE);
        if (playIcon != null && action.getDrawable() != playIcon) action.setImageDrawable(playIcon);
        if (!playDescription.equals(action.getContentDescription())) action.setContentDescription(playDescription);
        if (action.getVisibility() != View.VISIBLE) action.setVisibility(View.VISIBLE);
        if (action.getAlpha() != 1f) action.setAlpha(1f);
    }

    private void restoreNativeIcon() {
        if (!forcingPlay) return;

        forcingPlay = false;
        if (playIcon != null && action.getDrawable() == playIcon) action.setImageDrawable(nativeIcon);
        if (playDescription.equals(action.getContentDescription())) action.setContentDescription(nativeDescription);
    }

    private void stop() {
        if (observer == null) return;

        if (observer.isAlive()) observer.removeOnPreDrawListener(this);
        observer = null;
        displayLocales = null;
        restoreNativeIcon();
        if (action.getVisibility() == View.VISIBLE) action.setVisibility(nativeActionVisibility);
        if (action.getAlpha() == 1f) action.setAlpha(nativeActionAlpha);
        if (overlay.getVisibility() == View.VISIBLE) overlay.setVisibility(nativeOverlayVisibility);
    }

    @Override
    public void onViewAttachedToWindow(View view) {
        update();
    }

    @Override
    public void onViewDetachedFromWindow(View view) {
        stop();
    }
}

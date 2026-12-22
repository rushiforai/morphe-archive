/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import androidx.annotation.Nullable;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.PatchFamily;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.ResourceType;
import app.hushpinterest.extension.shared.ResourceUtils;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * No tap sound when saving (#67). A pin saved from a board tab, and a board picked on the Save to
 * sheet, make no sound of Pinterest's own: what's heard is the click Android plays for any tapped
 * view, right before its listener runs. So the Save button and the sheet's views have it turned off
 * before they're tapped. An opened pin's Save button also plays a tap sound of Pinterest's, which
 * goes too. Sounds picked for Custom save sound still play.
 */
public final class SilentSaves {
    private SilentSaves() {}

    static final String FAMILY = FamilyNames.CUSTOM_SAVE_SOUND;

    /** The resource name of the sound Pinterest plays as a Save button is tapped. Nothing else plays it. */
    private static final String TAP_SOUND = "button_click_5";

    /** {@link #TAP_SOUND}'s id, 0 for none, or -1 before the first look. */
    private static int tapSound = -1;

    /** True with the switch on and its hooks in the build. */
    static boolean on() {
        try {
            return Utils.settingsReady() && PatchFamily.Capability.SILENT_SAVE_TAPS.installed()
                    && Settings.SILENT_SAVE_TAPS.get();
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "silent taps switch read", failure);
            return false;
        }
    }

    /**
     * A pin's Save button on a board tab is about to get what it does when tapped, or an opened
     * pin's Save button got its look. Its Android click goes with the switch on, and while a picked
     * sound plays for the save, so one save makes one sound. Buttons are reused for other pins, so
     * one that lost its click gets it back once neither is so.
     */
    public static void saveButton(View button) {
        if (button == null) return;
        try {
            HookStatus.invoked(FAMILY);
            boolean quiet = on() || PatchFamily.Capability.SILENT_SAVE_TAPS.installed() && UiHooks.pickedSoundReady(true);
            if (quiet != button.isSoundEffectsEnabled()) return;
            button.setSoundEffectsEnabled(!quiet);
            if (quiet) HookStatus.counted(FAMILY, "Save button's tap silenced");
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "silent Save button", failure);
        }
    }

    /**
     * A Save to sheet, or the sheet for picking a board's section, was built. With the switch on
     * nothing in it clicks, boards that load or scroll in later included.
     */
    public static void sheet(View sheet) {
        if (sheet == null) return;
        try {
            HookStatus.invoked(FAMILY);
            if (!on()) return;
            silence(sheet);
            Quiet quiet = new Quiet(sheet);
            sheet.addOnAttachStateChangeListener(quiet);
            if (sheet.isAttachedToWindow()) quiet.onViewAttachedToWindow(sheet);
            HookStatus.counted(FAMILY, "Save to sheet's taps silenced");
        } catch (Throwable failure) {
            HookStatus.threw(FAMILY, "silent Save to sheet", failure);
        }
    }

    /** True when {@code sound} is Pinterest's own tap sound for a Save button and the switch is on. */
    static boolean quiets(@Nullable Context context, int sound) {
        if (context == null || sound == 0 || !on()) return false;
        if (tapSound < 0) tapSound = ResourceUtils.getIdentifier(context, ResourceType.RAW, TAP_SOUND);
        return sound == tapSound;
    }

    static void silence(View view) {
        if (view.isSoundEffectsEnabled()) view.setSoundEffectsEnabled(false);
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) silence(group.getChildAt(i));
    }

    /**
     * Keeps a sheet's views quiet while it's on screen. A board's row is laid out before it can be
     * tapped, by a layout pass or while the list scrolls, and either ends in one of these calls.
     */
    private static final class Quiet implements View.OnAttachStateChangeListener,
            ViewTreeObserver.OnGlobalLayoutListener, ViewTreeObserver.OnScrollChangedListener {
        private final View sheet;
        @Nullable private ViewTreeObserver observer;

        Quiet(View sheet) {
            this.sheet = sheet;
        }

        @Override public void onViewAttachedToWindow(View view) {
            stop();
            observer = view.getViewTreeObserver();
            observer.addOnGlobalLayoutListener(this);
            observer.addOnScrollChangedListener(this);
        }

        @Override public void onViewDetachedFromWindow(View view) {
            stop();
        }

        @Override public void onGlobalLayout() {
            again();
        }

        @Override public void onScrollChanged() {
            again();
        }

        private void again() {
            try {
                silence(sheet);
            } catch (Throwable failure) {
                HookStatus.threw(FAMILY, "silent Save to sheet row", failure);
            }
        }

        private void stop() {
            if (observer != null && observer.isAlive()) {
                observer.removeOnGlobalLayoutListener(this);
                observer.removeOnScrollChangedListener(this);
            }
            observer = null;
        }
    }

    /** Stands {@code id} in for Pinterest's tap sound, or forgets it with -1. */
    static void tapSoundForTests(int id) {
        tapSound = id;
    }
}

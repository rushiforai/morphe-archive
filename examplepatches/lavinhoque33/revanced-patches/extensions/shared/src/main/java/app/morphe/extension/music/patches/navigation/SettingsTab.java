/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5254
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavinhoque33, 2026-12-02.
 */
package app.morphe.extension.music.patches.navigation;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.music.patches.general.SettingsShortcutPatch;
import app.morphe.extension.music.settings.Settings;
import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.ResourceUtils;
import app.morphe.extension.shared.utils.Utils;

/**
 * Adds a Settings button to the end of the navigation bar.
 * <p>
 * The button is a pivot item the app draws like the tabs the server sends: the Settings icon and the Settings label
 * of the app, and no page. The item is created by the stock pivot item class (see {@link SamplesTab.PivotTabFactory}).
 * The extension handles the touches of the button itself, so the bar never selects a page for it: a tap opens the
 * YouTube Music settings and a long press opens the RVX settings, the same as the settings shortcut of the toolbar.
 */
public final class SettingsTab {
    static final String SETTINGS_TAB_ID = "rvx_settings";
    /** The wire value of the SETTINGS icon type, and the name of its constant in the icon type enum of the app. */
    static final int SETTINGS_ICON = 44;
    static final String SETTINGS_ICON_NAME = "SETTINGS";
    /** The name of the string of the app that holds the Settings label. */
    private static final String SETTINGS_LABEL_NAME = "settings";
    /** The app may set its own touch listener on a tab view after the bind, so the button sets its own again. */
    private static final long REAPPLY_DELAY_MILLIS = 500;

    private SettingsTab() {
    }

    /** The tabs with a Settings tab at the end when the setting asks for one. */
    public static List<?> add(@Nullable List<?> tabs) {
        if (tabs == null || !Settings.SHOW_NAVIGATION_SETTINGS_BUTTON.get()) {
            return tabs;
        }

        try {
            return withSettingsTab(tabs, ResourceUtils.getString(SETTINGS_LABEL_NAME));
        } catch (Exception ex) {
            Logger.printException(() -> "SettingsTab: could not add the Settings tab", ex);
            return tabs;
        }
    }

    /** The tabs with a Settings tab at the end, or the same list when the tab is already there or cannot be made. */
    static List<?> withSettingsTab(@NonNull List<?> tabs, @NonNull String label) throws IOException {
        SamplesTab.PivotTabFactory factory = null;
        for (Object tab : tabs) {
            if (tab instanceof NavigationPatch.PivotTab pivotTab
                    && SETTINGS_TAB_ID.equals(pivotTab.rvxPivotBrowseId())) {
                return tabs;
            }
            if (factory == null && tab instanceof SamplesTab.PivotTabFactory tabFactory) {
                factory = tabFactory;
            }
        }
        if (factory == null) {
            return tabs;
        }

        Object settingsTab = factory.rvxPivotTabFromBytes(settingsTabBytes(label));
        if (settingsTab == null) {
            return tabs;
        }

        List<Object> withSettings = new ArrayList<>(tabs.size() + 1);
        withSettings.addAll(tabs);
        withSettings.add(settingsTab);
        return withSettings;
    }

    /** A serialized pivot item: the Settings icon and label, and no command. */
    static byte[] settingsTabBytes(String label) throws IOException {
        return SamplesTab.concat(
                SamplesTab.string(SamplesTab.TAB_ID, SETTINGS_TAB_ID),
                SamplesTab.message(SamplesTab.TAB_TITLE,
                        SamplesTab.message(SamplesTab.RUNS, SamplesTab.string(SamplesTab.RUN_TEXT, label))),
                SamplesTab.message(SamplesTab.TAB_ICON, SamplesTab.varint(SamplesTab.ICON_TYPE, SETTINGS_ICON)));
    }

    /** If the tab the app binds, which has the given icon type, is the Settings button of this class. */
    static boolean isSettingsTab(@NonNull String iconTypeName) {
        return SETTINGS_ICON_NAME.equals(iconTypeName) && Settings.SHOW_NAVIGATION_SETTINGS_BUTTON.get();
    }

    /** Takes over the touches and the accessibility clicks of the view of the Settings button. */
    @SuppressLint("ClickableViewAccessibility")
    static void bind(@NonNull View tabView) {
        try {
            GestureDetector detector = new GestureDetector(tabView.getContext(),
                    new GestureDetector.SimpleOnGestureListener() {
                        @Override
                        public boolean onSingleTapUp(@NonNull MotionEvent event) {
                            openSettings(tabView.getContext(), false);
                            return true;
                        }

                        @Override
                        public void onLongPress(@NonNull MotionEvent event) {
                            tabView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                            openSettings(tabView.getContext(), true);
                        }
                    });

            View.OnTouchListener touchListener = (view, event) -> {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    view.drawableHotspotChanged(event.getX(), event.getY());
                    view.setPressed(true);
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    view.setPressed(false);
                }
                detector.onTouchEvent(event);
                return true;
            };
            tabView.setOnTouchListener(touchListener);
            Utils.runOnMainThreadDelayed(() -> tabView.setOnTouchListener(touchListener), REAPPLY_DELAY_MILLIS);

            // Accessibility services click the view without touches, which would select a page for it.
            tabView.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override
                public boolean performAccessibilityAction(@NonNull View host, int action, @Nullable Bundle args) {
                    if (action == AccessibilityNodeInfo.ACTION_CLICK) {
                        openSettings(host.getContext(), false);
                        return true;
                    }
                    if (action == AccessibilityNodeInfo.ACTION_LONG_CLICK) {
                        openSettings(host.getContext(), true);
                        return true;
                    }
                    return super.performAccessibilityAction(host, action, args);
                }
            });
        } catch (Exception ex) {
            Logger.printException(() -> "SettingsTab: could not bind the Settings button", ex);
        }
    }

    private static void openSettings(Context context, boolean rvx) {
        try {
            SettingsShortcutPatch.openSettings(context, rvx);
        } catch (Exception ex) {
            Logger.printException(() -> "SettingsTab: could not open the settings", ex);
        }
    }
}

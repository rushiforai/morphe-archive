/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 */
package me.toidicakhia.extension.locket.reply;

import android.content.Context;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

/** Independent, default-off owned switches; no generated settings model is required. */
public final class LocketReplySettings {
    public static final String EDITOR = "locket_reply_reference_editor";
    public static final String CAPTURE = "locket_reply_capture_routes";
    public static final String HANDOFF = "locket_reply_photo_handoff";
    static final String EDITOR_APPLIED = EDITOR + "_applied";
    static final String CAPTURE_APPLIED = CAPTURE + "_applied";
    static final String HANDOFF_APPLIED = HANDOFF + "_applied";
    public static final long MAX_CACHE_BYTES = 24L * 1024 * 1024;
    public static final int MAX_DECODE_DIMENSION = 4096;
    public static final long MAX_TIMESTAMP_MILLIS = 4102444800000L;

    private LocketReplySettings() {}

    public static void init(Context context) {
        LocketPreferences.init(context);
    }

    /** The patcher sets this only when the corresponding catalog entry is selected. */
    public static void markApplied(String featureId) {
        applied(featureId, true);
    }

    public static void applied(String featureId, boolean selected) {
        if (!isKnown(featureId)) {
            throw new IllegalArgumentException("Unknown Reply capability");
        }
        if (LocketPreferences.get() != null) {
            LocketPreferences.get().edit().putBoolean(featureId + "_applied", selected).apply();
        }
        me.toidicakhia.extension.locket.LocketSettings.markApplied(featureId);
    }

    public static void setEnabled(String featureId, boolean enabled) {
        if (!isKnown(featureId)) throw new IllegalArgumentException("Unknown Reply capability");
        if (enabled && !isApplied(featureId)) throw new IllegalStateException("Catalog entry not applied");
        LocketPreferences.get().edit().putBoolean(featureId, enabled).apply();
    }

    static boolean isApplied(String featureId) {
        return LocketPreferences.get() != null &&
            LocketPreferences.get().getBoolean(featureId + "_applied", false);
    }

    public static boolean isEnabled(String featureId) {
        return isKnown(featureId) && isApplied(featureId) && LocketPreferences.get() != null
            && !me.toidicakhia.extension.locket.LocketSettings.isPaused()
            && LocketPreferences.get().getBoolean(featureId, false);
    }

    private static boolean isKnown(String featureId) {
        return EDITOR.equals(featureId) || CAPTURE.equals(featureId) || HANDOFF.equals(featureId);
    }

    public static boolean editorEnabled() { return isEnabled(EDITOR); }
    public static boolean captureEnabled() { return isEnabled(CAPTURE); }
    public static boolean handoffEnabled() { return isEnabled(HANDOFF); }
    public static boolean isReferenceEnabled() { return editorEnabled(); }
    public static boolean isCaptureEnabled() { return captureEnabled(); }
    public static boolean isHandoffEnabled() { return handoffEnabled(); }

    public static String text(String key, String fallback) {
        String value = LocketStrings.t(key);
        return key.equals(value) ? fallback : value;
    }
    public static int editorEnabledValue() { return editorEnabled() ? 0 : 1; }
    public static int captureEnabledValue() { return captureEnabled() ? 0 : 1; }
    public static int handoffEnabledValue() { return handoffEnabled() ? 0 : 1; }

    public static LinearLayout buildSettingsView(Context context) {
        return buildSwitches(context);
    }

    /** Each switch uses the same preference key that the parent's generated model must use. */
    public static LinearLayout buildSwitches(Context context) {
        init(context);
        LinearLayout container = new LinearLayout(context);
        container.setOrientation(LinearLayout.VERTICAL);
        addSwitch(container, EDITOR,
            "Reply by Locket", "Adjust a local original as a reference; not a linked upload.");
        addSwitch(container, CAPTURE,
            "Reply capture routes", "Standard Android camera and gallery; no proprietary camera injection.");
        addSwitch(container, HANDOFF,
            "Reply ordinary photo handoff", "New photo only, or explicitly flatten a composite before sharing.");
        return container;
    }

    private static void addSwitch(LinearLayout parent, String key, String title, String detail) {
        Switch button = new Switch(parent.getContext());
        button.setText(title);
        button.setContentDescription(detail);
        button.setChecked(isEnabled(key));
        button.setOnCheckedChangeListener((view, checked) -> {
            if (!isApplied(key)) {
                view.setChecked(false);
                Toast.makeText(parent.getContext(),
                    "Apply the corresponding Reply to Locket catalog entry first.",
                    Toast.LENGTH_LONG).show();
                return;
            }
            try {
                setEnabled(key, checked);
            } catch (RuntimeException error) {
                view.setChecked(!checked);
                android.util.Log.w("LocketReplySettings", "Could not update capability", error);
            }
        });
        parent.addView(button, new LinearLayout.LayoutParams(-1, -2));
        TextView description = new TextView(parent.getContext());
        description.setText(detail);
        description.setTextSize(11f);
        description.setPadding(0, 0, 0, 20);
        parent.addView(description, new LinearLayout.LayoutParams(-1, -2));
    }
}

package com.akshaykadam.pixelboard.extension.settings;

import android.content.Context;

public final class GboardKeyboardStyleSettings {
    static final String PREF_KEY = "pixelboard_keyboard_style";

    public enum Style {
        CURRENT("current", "Current theme"),
        DARK_3D("dark_3d", "Dark 3D"),
        LIQUID_GLASS("liquid_glass", "Liquid Glass");

        private final String value;
        private final String label;

        Style(String value, String label) {
            this.value = value;
            this.label = label;
        }

        public String getValue() {
            return value;
        }

        public String getLabel() {
            return label;
        }

        static Style fromValue(String value) {
            for (Style style : values()) {
                if (style.value.equals(value)) {
                    return style;
                }
            }
            return CURRENT;
        }
    }

    private static volatile Style cachedStyle;

    private GboardKeyboardStyleSettings() {
    }

    public static Style read(Context context) {
        Style cached = cachedStyle;
        if (cached != null) {
            return cached;
        }
        if (context == null) {
            return Style.CURRENT;
        }
        try {
            Style style = Style.fromValue(GboardPatchesSettings.preferences(context)
                    .getString(PREF_KEY, Style.CURRENT.value));
            cachedStyle = style;
            return style;
        } catch (RuntimeException unavailable) {
            return Style.CURRENT;
        }
    }

    public static boolean write(Context context, String value) {
        if (context == null) {
            return false;
        }
        try {
            Style style = Style.fromValue(value);
            boolean saved = GboardPatchesSettings.preferences(context).edit()
                    .putString(PREF_KEY, style.value)
                    .commit();
            if (saved) {
                cachedStyle = style;
            }
            return saved;
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    public static GboardPatchesSettingsContract.SelectorRow createRow(
            GboardPatchesSettingsContract.FeatureHost host) {
        Context context = host == null ? null : host.getContext();
        Style current = read(context);
        return new GboardPatchesSettingsContract.SelectorRow(
                "Keyboard theme", "Applies when you reopen the keyboard", current.getLabel(),
                context != null,
                () -> {
                    Style[] styles = Style.values();
                    String[] labels = new String[styles.length];
                    String[] values = new String[styles.length];
                    for (int i = 0; i < styles.length; i++) {
                        labels[i] = styles[i].label;
                        values[i] = styles[i].value;
                    }
                    GboardPatchesSettingsContract.showChoiceDialog(host, "Keyboard theme", labels, values,
                            read(context).value, null, null, value -> write(context, value));
                });
    }
}

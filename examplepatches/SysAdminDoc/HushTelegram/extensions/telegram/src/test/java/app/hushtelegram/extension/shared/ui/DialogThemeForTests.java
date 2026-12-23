/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.shared.ui;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** What in an open dialog would be hard to read over a dark app. */
public final class DialogThemeForTests {
    private DialogThemeForTests() {}

    /** Gives the screen a light window theme, which is what Telegram's has even with its own colors dark. */
    public static Activity lightWindow(Activity activity) {
        activity.setTheme(android.R.style.Theme_Material_Light);
        return activity;
    }

    /** Empty for a dark dialog whose words are all light. */
    public static List<String> notDark(Dialog dialog) {
        List<String> found = new ArrayList<>();
        TypedValue light = new TypedValue();
        dialog.getContext().getTheme().resolveAttribute(android.R.attr.isLightTheme, light, true);
        if (light.data != 0) found.add("a light dialog");
        words(dialog.getWindow().getDecorView(), found);
        return found;
    }

    public static void words(View view, List<String> found) {
        if (view.getVisibility() != View.VISIBLE) return;
        if (view instanceof TextView) {
            TextView words = (TextView) view;
            if (words.length() > 0 && Color.luminance(words.getCurrentTextColor()) < 0.2f) {
                found.add("dark words: " + words.getText());
            }
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) words(group.getChildAt(i), found);
    }
}

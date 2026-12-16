/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.goodreads;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Configuration;
import android.os.Build;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.TextView;

import app.fakh.extension.shared.Features;
import app.fakh.extension.shared.I18n;
import app.fakh.extension.shared.RestartBar;

/**
 * Turns the resources of Material You and Material 3 Expressive on and off. The patches put them in folders for a
 * mobile country code (999) and a mobile network code (999) that no network has, and every activity gets those codes
 * on its configuration only while the matching switch is on.
 */
@SuppressWarnings("unused")
public final class Theme {
    /** The id the Material You switch is saved under. */
    public static final String MATERIAL_YOU = "fakh_material_you";

    /** The id the Material 3 Expressive switch is saved under. */
    public static final String EXPRESSIVE = "fakh_material_3_expressive";

    private Theme() {
    }

    /**
     * Adds the codes of the switches that are on to the configuration an activity gets, both the one AppCompat builds
     * for the night mode and the language and the one the app applies to its own activities. The patches put their
     * resources in folders for those codes.
     *
     * @param configuration the override configuration of the activity, or null
     */
    public static void override(Configuration configuration) {
        try {
            if (configuration == null) {
                return;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && Features.on(MATERIAL_YOU)) {
                configuration.mcc = 999;
            }
            if (Features.on(EXPRESSIVE)) {
                configuration.mnc = 999;
            }
        } catch (RuntimeException ignored) {
            // The app keeps its own resources.
        }
    }

    /**
     * Wires the rows under the Theme row of the Settings screen: their titles, their switches and the restart bar.
     * A row of a patch that is not in the app stays hidden.
     *
     * @param root the view of the Settings screen
     */
    public static void rows(View root) {
        try {
            row(root, MATERIAL_YOU, "Material You");
            row(root, EXPRESSIVE, "Material 3 Expressive");
            CustomFont.row(root);
        } catch (RuntimeException ignored) {
            // The screen keeps its own rows.
        }
    }

    private static void row(View root, String id, String title) {
        View row = root.findViewWithTag(id);
        if (row == null || !Features.has(id)) {
            return;
        }
        row.setVisibility(View.VISIBLE);
        View line = ((android.view.ViewGroup) row).getChildAt(0);
        TextView text = (TextView) ((android.view.ViewGroup) line).getChildAt(0);
        CompoundButton toggle = (CompoundButton) ((android.view.ViewGroup) line).getChildAt(1);
        text.setText(I18n.tr(title));
        toggle.setChecked(Features.saved(id));
        toggle.setOnCheckedChangeListener((button, checked) -> {
            Features.set(id, checked);
            Activity activity = activity(button.getContext());
            if (activity != null) {
                RestartBar.show(activity, 0, Features.saved(MATERIAL_YOU) && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S);
            }
        });
        line.setOnClickListener(view -> toggle.toggle());
    }

    private static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) {
                return (Activity) context;
            }
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}

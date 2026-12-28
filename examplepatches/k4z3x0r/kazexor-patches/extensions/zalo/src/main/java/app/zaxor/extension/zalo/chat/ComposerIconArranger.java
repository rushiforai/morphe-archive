/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Hides and reorders the buttons Zalo puts right of the message box. Buttons are identified by
 * their resource entry name, and the list offered in Settings is whatever this device has shown.
 * With no saved order and nothing hidden, the stock row is left alone.
 */
public final class ComposerIconArranger {
    private static final String TAG = "ComposerIconArranger";
    /** View tag marking a button this class hid, so unhiding restores only those. */
    private static final int HIDDEN_BY_US = 0x7a5842c1;

    private ComposerIconArranger() { }

    static List<String> parse(String csv) {
        List<String> out = new ArrayList<>();
        if (csv != null) {
            for (String part : csv.split(",")) {
                if (!part.isEmpty() && !out.contains(part)) out.add(part);
            }
        }
        return out;
    }

    /** Saved order first, then anything not in it, in the order it was found. */
    static List<String> arrange(List<String> present, List<String> order) {
        Set<String> out = new LinkedHashSet<>(order);
        out.retainAll(present);
        out.addAll(present);
        return new ArrayList<>(out);
    }

    /** Hooked at every return of {@code ChatInputBar.setupLayoutRightFunctions}. */
    public static void apply(LinearLayout group) {
        if (group == null) return;
        try {
            Context context = ZaloEnv.appContext(Patch.COMPOSER_ICON_ARRANGER);
            if (context == null || ZaxorPrefs.isMasterPaused(context)) return;
            SharedPreferences prefs = ZaxorPrefs.of(context);
            List<String> present = new ArrayList<>();
            List<View> views = new ArrayList<>();
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                String name = nameOf(child);
                if (name != null) {
                    present.add(name);
                    views.add(child);
                }
            }
            if (present.isEmpty()) return;
            List<String> seen = parse(prefs.getString(ZaxorPrefs.COMPOSER_ICONS_SEEN, ""));
            if (!seen.containsAll(present)) {
                prefs.edit().putString(ZaxorPrefs.COMPOSER_ICONS_SEEN,
                    String.join(",", arrange(present, seen))).apply();
            }
            List<String> hidden = parse(prefs.getString(ZaxorPrefs.COMPOSER_ICONS_HIDDEN, ""));
            for (int i = 0; i < views.size(); i++) {
                View view = views.get(i);
                if (hidden.contains(present.get(i))) {
                    view.setVisibility(View.GONE);
                    view.setTag(HIDDEN_BY_US, Boolean.TRUE);
                } else if (view.getTag(HIDDEN_BY_US) != null) {
                    view.setVisibility(View.VISIBLE);
                    view.setTag(HIDDEN_BY_US, null);
                }
            }
            List<String> wanted = arrange(present, parse(prefs.getString(ZaxorPrefs.COMPOSER_ICONS_ORDER, "")));
            if (!wanted.equals(present)) {
                // Re-add in the slots these buttons occupied; views without a name keep their place.
                int[] slots = new int[views.size()];
                for (int i = 0; i < slots.length; i++) slots[i] = group.indexOfChild(views.get(i));
                for (View view : views) group.removeView(view);
                for (int i = 0; i < slots.length; i++) {
                    View view = views.get(present.indexOf(wanted.get(i)));
                    group.addView(view, slots[i], view.getLayoutParams());
                }
            }
            if (!hidden.isEmpty() || !wanted.equals(present)) Hits.composerIconArranger();
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.COMPOSER_ICON_ARRANGER, TAG, "apply failed", failure);
        }
    }

    private static String nameOf(View view) {
        if (view == null || view.getId() == View.NO_ID) return null;
        try {
            return view.getResources().getResourceEntryName(view.getId());
        } catch (android.content.res.Resources.NotFoundException generated) {
            return null;
        }
    }

    public static void showDialog(Context context, boolean vi) {
        SharedPreferences prefs = ZaxorPrefs.of(context);
        List<String> seen = parse(prefs.getString(ZaxorPrefs.COMPOSER_ICONS_SEEN, ""));
        AlertDialog.Builder builder = new AlertDialog.Builder(context)
            .setTitle(vi ? "Icon thanh nhập tin" : "Composer buttons")
            .setPositiveButton(vi ? "Xong" : "Done", null);
        if (seen.isEmpty()) {
            builder.setMessage(vi ? "Mở một đoạn chat trước để KazeXor nhận diện các nút."
                : "Open a chat first so the buttons can be detected.").show();
            return;
        }
        LinearLayout rows = new LinearLayout(context);
        rows.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16 * context.getResources().getDisplayMetrics().density);
        rows.setPadding(pad, pad / 2, pad, 0);
        fill(context, rows, prefs, arrange(seen, parse(prefs.getString(ZaxorPrefs.COMPOSER_ICONS_ORDER, ""))), vi);
        ScrollView scroll = new ScrollView(context);
        scroll.addView(rows);
        builder.setView(scroll)
            .setNeutralButton(vi ? "Mặc định" : "Reset", (dialog, which) -> prefs.edit()
                .remove(ZaxorPrefs.COMPOSER_ICONS_ORDER).remove(ZaxorPrefs.COMPOSER_ICONS_HIDDEN).apply())
            .show();
    }

    private static void fill(Context context, LinearLayout rows, SharedPreferences prefs, List<String> order, boolean vi) {
        rows.removeAllViews();
        Set<String> hidden = new LinkedHashSet<>(parse(prefs.getString(ZaxorPrefs.COMPOSER_ICONS_HIDDEN, "")));
        for (int i = 0; i < order.size(); i++) {
            final int index = i;
            String name = order.get(i);
            LinearLayout row = new LinearLayout(context);
            CheckBox box = new CheckBox(context);
            box.setText(name.replace("new_chat_input_btn_", "").replace('_', ' '));
            box.setChecked(!hidden.contains(name));
            box.setOnCheckedChangeListener((button, shown) -> {
                Set<String> now = new LinkedHashSet<>(parse(prefs.getString(ZaxorPrefs.COMPOSER_ICONS_HIDDEN, "")));
                if (shown) now.remove(name);
                else now.add(name);
                prefs.edit().putString(ZaxorPrefs.COMPOSER_ICONS_HIDDEN, String.join(",", now)).apply();
            });
            row.addView(box, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            Button up = new Button(context);
            up.setText("\u2191");
            up.setContentDescription((vi ? "Đưa lên: " : "Move up: ") + box.getText());
            up.setEnabled(index > 0);
            up.setOnClickListener(view -> {
                Collections.swap(order, index, index - 1);
                prefs.edit().putString(ZaxorPrefs.COMPOSER_ICONS_ORDER, String.join(",", order)).apply();
                fill(context, rows, prefs, order, vi);
            });
            row.addView(up);
            rows.addView(row);
        }
    }
}

/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.instagram.stories;

import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;

import app.hushgram.extension.shared.Utils;

/** Where HushGram puts its buttons in a story's header. */
final class StoryDownloadButton {
    static final String CONTAINER = "reel_header_extras_container";
    private static final String[] MENU = {"header_menu_button", "header_menu_button_stub"};

    private StoryDownloadButton() {
    }

    /** Adds [button] in front of the story's three dots, or last without them. */
    static void insert(LinearLayout row, View button) {
        int at = row.getChildCount();
        for (int i = row.getChildCount() - 1; i >= 0; i--) {
            for (String name : MENU) {
                int id = row.getResources().getIdentifier(name, "id", Utils.resourcePackage(row.getContext()));
                if (id != 0 && row.getChildAt(i).getId() == id) at = i;
            }
        }
        float density = row.getResources().getDisplayMetrics().density;
        int target = Math.round(48 * density);
        int overhang = -Math.round(4 * density);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(target, target);
        params.topMargin = overhang;
        params.bottomMargin = overhang;
        params.gravity = Gravity.CENTER;
        row.addView(button, at, params);
    }
}

/* SPDX-License-Identifier: GPL-3.0-only */
package io.github.kljjh.flymelyrics;

import android.app.Dialog;
import android.content.Context;
import android.util.Pair;
import android.view.View;
import android.widget.LinearLayout;
import app.morphe.extension.shared.ui.CustomDialog;

final class FlymeDialog {
    // This entire method is replaced when the official release provides the builder API.
    static void show(Context context, CharSequence title, View content, Runnable ok,
                     CharSequence resetLabel, Runnable reset) {
        Pair<Dialog, LinearLayout> dialog = CustomDialog.create(context, title, null, null, null,
                ok, () -> {}, resetLabel, reset, false);
        dialog.second.addView(content, 1);
        dialog.first.show();
    }
    private FlymeDialog() {}
}

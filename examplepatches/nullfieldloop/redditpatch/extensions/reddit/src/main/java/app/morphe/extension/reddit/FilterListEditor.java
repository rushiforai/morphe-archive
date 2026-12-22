/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.util.TypedValue;
import android.widget.EditText;
import android.widget.FrameLayout;

/** A dialog with one multi-line text box for editing a filter list, one entry per line. */
final class FilterListEditor {
    interface OnSave {
        void save(String text);
    }

    private FilterListEditor() {}

    static void show(Context ctx, String title, String message, String hint, String current, OnSave onSave) {
        EditText input = new EditText(ctx);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
            | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setMinLines(4);
        input.setHint(hint);
        input.setText(current);
        int pad = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 20, ctx.getResources().getDisplayMetrics());
        FrameLayout box = new FrameLayout(ctx);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(input);

        new AlertDialog.Builder(ctx)
            .setTitle(title)
            .setMessage(message)
            .setView(box)
            .setPositiveButton("Save", (d, w) -> onSave.save(input.getText().toString()))
            .setNegativeButton("Cancel", null)
            .show();
    }
}

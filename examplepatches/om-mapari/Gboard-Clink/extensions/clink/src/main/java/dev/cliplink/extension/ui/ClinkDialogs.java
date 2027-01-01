package dev.cliplink.extension.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.text.InputType;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;

/** Standard Android dialogs with Clink's accent color. */
public final class ClinkDialogs {
    @FunctionalInterface
    public interface LinkSubmit {
        String validationError(String value);
    }

    private ClinkDialogs() {}

    public static void tintButtons(AlertDialog dialog, ClinkPalette palette) {
        int[] buttons = {DialogInterface.BUTTON_POSITIVE, DialogInterface.BUTTON_NEGATIVE,
                DialogInterface.BUTTON_NEUTRAL};
        for (int which : buttons) {
            Button button = dialog.getButton(which);
            if (button != null) {
                button.setTextColor(palette.accent);
            }
        }
    }

    public static AlertDialog pairWithLink(Context context, ClinkPalette palette, LinkSubmit submit) {
        EditText field = new EditText(context);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        field.setHint("Paste the pairing link from your computer");
        field.setSingleLine(true);
        FrameLayout content = new FrameLayout(context);
        int inset = Math.round(24 * context.getResources().getDisplayMetrics().density);
        content.setPaddingRelative(inset, 0, inset, 0);
        content.addView(field);
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle("Pair with pairing link")
                .setView(content)
                .setPositiveButton("Pair", null)
                .setNegativeButton("Cancel", null)
                .create();
        dialog.show();
        tintButtons(dialog, palette);
        field.requestFocus();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
        }
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(view -> {
            String error = submit.validationError(field.getText().toString());
            if (error == null) {
                dialog.dismiss();
            } else {
                field.setError(error);
            }
        });
        return dialog;
    }

    public static AlertDialog confirmRemoval(Context context, ClinkPalette palette, String desktop,
            Runnable remove) {
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle("Remove " + desktop + "?")
                .setMessage("This computer will no longer sync with this phone until paired again.")
                .setPositiveButton("Remove", (ignored, which) -> remove.run())
                .setNegativeButton("Cancel", null)
                .show();
        tintButtons(dialog, palette);
        return dialog;
    }
}

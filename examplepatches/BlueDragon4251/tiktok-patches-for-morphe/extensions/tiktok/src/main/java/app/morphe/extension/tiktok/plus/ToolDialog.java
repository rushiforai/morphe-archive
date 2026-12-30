package app.morphe.extension.tiktok.plus;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.view.View;

import app.morphe.extension.tiktok.settings.preference.SettingsUi;

import java.util.WeakHashMap;

/** Keep our own modal windows separate from the native views being inspected. UI thread only. */
public final class ToolDialog extends AlertDialog.Builder {
    private static final WeakHashMap<View, Boolean> windows = new WeakHashMap<>();

    public ToolDialog(Context context) {
        super(context);
    }

    public static void register(Dialog dialog) {
        if (dialog.getWindow() != null) windows.put(dialog.getWindow().getDecorView(), true);
    }

    static boolean owns(View root) {
        return windows.containsKey(root);
    }

    public static void style(AlertDialog dialog) {
        register(dialog);
        SettingsUi.styleStandardAlertDialog(dialog);
    }

    @Override public AlertDialog show() {
        AlertDialog dialog = super.show();
        style(dialog);
        return dialog;
    }
}

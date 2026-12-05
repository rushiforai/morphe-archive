package dev.jason.gboardpatches.extension.toolbar;

import android.app.AlertDialog;
import android.content.Context;
import android.util.Log;
import android.view.Gravity;
import android.widget.EditText;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;

/**
 * Import: a paste box with Apply. The clipboard path stays as the fallback for hosts where the
 * dialog cannot be shown at all.
 */
final class GboardHotkeyImportDialog {
    private static final String TAG = "GboardPatches";

    private GboardHotkeyImportDialog() {
    }

    static void show(GboardPatchesSettingsContract.FeatureHost host, Context context, String title,
            String hint, String applyLabel, String cancelLabel, Runnable onApplied) {
        if (host == null || context == null) {
            return;
        }
        GboardPatchesSettingsContract.showManagedDialog(host, onDismiss -> {
            try {
                return showDialog(host, context, title, hint, applyLabel, cancelLabel, onApplied,
                        onDismiss);
            } catch (Throwable throwable) {
                Log.w(TAG, "Failed to open hotkey import dialog", throwable);
                onDismiss.run();
                applyFromClipboard(host, context, onApplied);
                return false;
            }
        });
    }

    private static boolean showDialog(GboardPatchesSettingsContract.FeatureHost host,
            Context context, String title, String hint, String applyLabel, String cancelLabel,
            Runnable onApplied, Runnable onDismiss) {
        EditText field = new EditText(context);
        field.setMinLines(6);
        field.setGravity(Gravity.TOP);
        int pad = dp(context, 16);
        field.setPadding(pad, pad, pad, pad);
        field.setHint(hint);

        final AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(title)
                .setView(field)
                .setNegativeButton(cancelLabel, null)
                .setPositiveButton(applyLabel, null)
                .create();
        dialog.setOnShowListener(ignored ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
                    try {
                        String outcome = Hotkeys.importFromText(
                                context, field.getText().toString());
                        GboardPatchesSettingsContract.showMessage(host, outcome);
                        dialog.dismiss();
                        if (Hotkeys.applied(outcome) && onApplied != null) {
                            onApplied.run();
                        }
                    } catch (Throwable throwable) {
                        // Import may already have completed; never propagate out of a click.
                        Log.w(TAG, "Failed to apply pasted hotkeys", throwable);
                        dialog.dismiss();
                    }
                }));
        dialog.setOnDismissListener(ignored -> onDismiss.run());
        dialog.show();
        return true;
    }

    private static void applyFromClipboard(GboardPatchesSettingsContract.FeatureHost host,
            Context context, Runnable onApplied) {
        String outcome = Hotkeys.importFromClipboard(context);
        GboardPatchesSettingsContract.showMessage(host, outcome);
        if (Hotkeys.applied(outcome) && onApplied != null) {
            onApplied.run();
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
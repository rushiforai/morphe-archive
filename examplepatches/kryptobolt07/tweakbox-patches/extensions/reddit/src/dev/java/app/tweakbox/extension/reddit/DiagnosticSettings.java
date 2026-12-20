package app.tweakbox.extension.reddit;

import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.widget.LinearLayout;
import android.widget.Toast;

/** A user explicitly reviews a snapshot before handing it to another app. */
final class DiagnosticSettings {
    private DiagnosticSettings() {}

    static void fill(SettingsPage page, LinearLayout list) {
        Context context = page.activity;
        LinearLayout actions = new LinearLayout(context);
        actions.setOrientation(LinearLayout.VERTICAL);
        android.view.View toggle = SettingsToggle.create(context, c -> SettingsToggle.label(c,
                text(c, "record"), text(c, "record_summary")), c -> Diagnostics.enabled(),
                (c, on) -> {
                    Diagnostics.record(on);
                    if (on) Diagnostics.delegated(list.getChildAt(0), "diagnostics.record");
                    refresh(page, actions);
                });
        list.addView(toggle);
        list.addView(actions);
        refresh(page, actions);
    }

    private static void refresh(SettingsPage page, LinearLayout actions) {
        actions.removeAllViews();
        if (Diagnostics.enabled()) actions.addView(page.action(text(page.activity, "review_report"),
                "icon_share", () -> review(page)));
    }

    private static String text(Context c, String key) {
        return c.getString(SettingsPage.string(c, key));
    }

    private static void review(SettingsPage page) {
        Context c = page.activity;
        String report = Diagnostics.report(c);
        AlertDialog dialog = new AlertDialog.Builder(c).setTitle(text(c, "review_report")).setMessage(report)
                .setNegativeButton(android.R.string.cancel, null)
                .setNeutralButton(android.R.string.copy, (d, which) -> {
                    try {
                        c.getSystemService(ClipboardManager.class).setPrimaryClip(
                                ClipData.newPlainText("Tweakbox", report));
                        Toast.makeText(c, text(c, "copied"), Toast.LENGTH_SHORT).show();
                    } catch (RuntimeException failure) {
                        Toast.makeText(c, text(c, "copy_failed"), Toast.LENGTH_SHORT).show();
                    }
                })
                .setPositiveButton(text(c, "share_report"), (d, which) -> {
                    try {
                        Intent send = new Intent(Intent.ACTION_SEND).setType("text/plain")
                                .putExtra(Intent.EXTRA_TEXT, report);
                        c.startActivity(Intent.createChooser(send, text(c, "share_report")));
                    } catch (RuntimeException failure) {
                        Toast.makeText(c, text(c, "share_failed"), Toast.LENGTH_SHORT).show();
                    }
                }).create();
        page.onFinish(dialog::dismiss);
        dialog.show();
        if (Diagnostics.RECORDING) Diagnostics.dialog(dialog);
    }
}

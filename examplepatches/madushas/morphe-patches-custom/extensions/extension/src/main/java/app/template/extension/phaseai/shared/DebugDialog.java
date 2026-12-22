package app.template.extension.phaseai.shared;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * TEMPORARY DEBUG helper: a big, non-auto-closing message box that survives long
 * diagnostics. Shows until the user taps OK. Strip every use before the RC.
 */
public final class DebugDialog {
    private DebugDialog() {}

    public interface OnDismiss {
        void run();
    }

    public static void show(Context context, String title, String message, OnDismiss onDismiss) {
        try {
            Activity activity = asActivity(context);
            Runnable build = () -> {
                try {
                    TextView text = new TextView(context);
                    text.setText(message);
                    text.setTextIsSelectable(true);
                    text.setPadding(48, 32, 48, 32);
                    ScrollView scroll = new ScrollView(context);
                    scroll.addView(text);
                    AlertDialog dialog = new AlertDialog.Builder(context)
                            .setTitle(title)
                            .setView(scroll)
                            .setPositiveButton("OK", (d, w) -> {
                                d.dismiss();
                                if (onDismiss != null) onDismiss.run();
                            })
                            .setCancelable(false)
                            .create();
                    dialog.show();
                    dialog.getWindow().setLayout(
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                            (int) (context.getResources().getDisplayMetrics().heightPixels * 0.75));
                } catch (Throwable ignored) {
                    if (onDismiss != null) onDismiss.run();
                }
            };
            if (activity != null) {
                activity.runOnUiThread(build);
            } else {
                new Handler(Looper.getMainLooper()).post(build);
            }
        } catch (Throwable failure) {
            if (onDismiss != null) onDismiss.run();
        }
    }

    private static Activity asActivity(Context context) {
        while (context instanceof android.content.ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((android.content.ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}

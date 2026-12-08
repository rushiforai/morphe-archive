package app.onlynazril.extension.tiktok.ui;

import app.onlynazril.extension.tiktok.internal.Debug;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.Log;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.onlynazril.extension.tiktok.internal.Activities;

/**
 * The one prompt the extension shows: a title, a message, and a confirm/dismiss pair.
 * <p>
 * Built from the screen's own palette instead of a dialog theme, because a theme brings its own
 * corner radius, panel colour and button chrome, and the app decides all three. The shape, the
 * palette and the control style therefore live here once, and every caller supplies only its copy
 * and what confirming does.
 * <p>
 * One at a time: a second request while a prompt is on screen is dropped rather than stacked, which
 * matters for the change prompt, where a run of switches can be flipped in a row.
 */
public final class Prompt {
    private static final String TAG = "tiktokHandle";
    private static final String CONFIRM = "Restart now";
    private static final String DISMISS = "Got it";
    private static volatile boolean showing;

    private Prompt() {}

    /**
     * A message with one way out and nothing to run: what the app bar's information mark opens.
     * <p>
     * The body is scrollable, because this is the one prompt whose text is longer than the panel:
     * a disclaimer that runs off the screen is worse than no disclaimer, and a fixed panel height
     * would clip it on a small window.
     */
    public static void inform(Context context, String title, String message) {
        try {
            if (showing) return;
            Activity activity = Activities.of(context);
            if (activity == null || activity.isFinishing()) return;
            activity.runOnUiThread(() -> display(
                    activity, title, message, DISMISS, () -> {}, true));
        } catch (Throwable t) {
            if (Debug.verbose()) Log.w(TAG, "prompt failed", t);
        }
    }

    /** Shows the prompt, or drops the request when one is already up. Nothing else is required. */
    public static void show(
            Context context,
            String title,
            String message,
            Runnable onConfirm) {
        show(context, title, message, CONFIRM, onConfirm);
    }

    /**
     * Shows the prompt with the caller's own confirm label, for a prompt whose
     * confirm is not the restart the default label names.
     */
    public static void show(
            Context context,
            String title,
            String message,
            String confirmLabel,
            Runnable onConfirm) {
        try {
            if (showing) return;
            Activity activity = Activities.of(context);
            if (activity == null || activity.isFinishing()) return;
            activity.runOnUiThread(
                    () -> display(activity, title, message, confirmLabel, onConfirm, false));
        } catch (Throwable t) {
            if (Debug.verbose()) Log.w(TAG, "prompt failed", t);
        }
    }

    private static void display(
            Activity activity,
            String title,
            String message,
            String confirmLabel,
            Runnable onConfirm,
            boolean scrollable) {
        try {
            Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(
                    panel(activity, dialog, title, message, confirmLabel, onConfirm, scrollable));
            dialog.setOnDismissListener(dismissed -> showing = false);

            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
                WindowManager.LayoutParams attributes = window.getAttributes();
                attributes.dimAmount = 0.6f;
                window.setAttributes(attributes);
                // The one width every dialog uses, so a panel does not change size from one row to
                // the next.
                int width = Math.min(
                        Tokens.dp(activity, Tokens.PANEL_WIDTH_DP),
                        (int) (activity.getResources().getDisplayMetrics().widthPixels
                                * Tokens.PANEL_WIDTH_FRACTION));
                window.setLayout(width, WindowManager.LayoutParams.WRAP_CONTENT);
            }
            showing = true;
            dialog.show();
        } catch (Throwable t) {
            if (Debug.verbose()) Log.w(TAG, "prompt failed", t);
        }
    }

    private static LinearLayout panel(
            Activity activity,
            Dialog dialog,
            String title,
            String message,
            String confirmLabel,
            Runnable onConfirm,
            boolean scrollable) {
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setBackground(panelBackground(activity));
        // The panel's own inset, the same on all four sides. The bottom used to be smaller than the
        // other three, which made the button sit closer to the edge than the text did above it.
        column.setPadding(
                Tokens.dp(activity, Tokens.SPACE_8),
                Tokens.dp(activity, Tokens.SPACE_8),
                Tokens.dp(activity, Tokens.SPACE_8),
                Tokens.dp(activity, Tokens.SPACE_8));

        // Title and message run the panel's full width and centre their text in it, so the content
        // reads as one centred block while the actions keep the bottom-right corner. Either may be
        // left out: a prompt that says everything in one line passes only a title.
        if (title != null && !title.isEmpty()) {
            TextView heading = new TextView(activity);
            heading.setText(title);
            heading.setTextSize(Tokens.PANEL_TITLE_SP);
            heading.setTypeface(Fonts.face(true));
            heading.setTextColor(Tokens.TEXT_PRIMARY);
            heading.setGravity(Gravity.CENTER);
            heading.setLineSpacing(Tokens.dp(activity, Tokens.SPACE_1), 1f);
            heading.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            column.addView(heading);
        }

        if (message != null && !message.isEmpty()) {
            TextView body = new TextView(activity);
            body.setText(message);
            body.setTextSize(Tokens.SUBTITLE_SP);
            body.setTextColor(Tokens.TEXT_SECONDARY);
            body.setTypeface(Fonts.face(false));
            body.setGravity(Gravity.CENTER);
            body.setLineSpacing(Tokens.dp(activity, Tokens.SPACE_2), 1f);
            LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            // The gap between the title and what follows it: the same measure as the panel's own
            // inset, so the dialog has one spacing and not a different one per edge.
            bodyParams.topMargin = title != null && !title.isEmpty()
                    ? Tokens.dp(activity, Tokens.SPACE_8)
                    : 0;
            bodyParams.bottomMargin = 0;
            if (!scrollable) {
                body.setLayoutParams(bodyParams);
                column.addView(body);
            } else {
                // The text keeps its own height inside a scrolling frame, so the panel is never
                // taller than the window and a long disclaimer is reachable instead of clipped. The
                // frame is capped against the window through its layout height: given only
                // WRAP_CONTENT it grows to fit its text and then scrolls nothing, and the dialog
                // runs off the screen instead of scrolling.
                ScrollView frame = new ScrollView(activity);
                frame.setFillViewport(false);
                int windowHeight = activity.getResources().getDisplayMetrics().heightPixels;
                // Half the window, capped: the panel also carries its inset, a title and a button,
                // and the three together have to stay inside the window on a short one.
                bodyParams.height = Math.round(windowHeight * 0.45f);
                frame.setLayoutParams(bodyParams);
                frame.addView(body);
                column.addView(frame);
            }
        }

        // The action row sits a full step below the content, so the button reads as the panel's own
        // footer rather than as the last line of the message.
        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        actions.setPadding(0, Tokens.dp(activity, Tokens.SPACE_8), 0, 0);

        ActionView confirm = new ActionView(
                activity, confirmLabel, Tokens.BG_WHITE, Tokens.TEXT_ON_LIGHT, () -> {
            dialog.dismiss();
            onConfirm.run();
        });
        confirm.setTypeface(null, Typeface.BOLD);

        GradientDrawable confirmBg = new GradientDrawable();
        confirmBg.setColor(Tokens.BG_WHITE);
        confirmBg.setCornerRadius(Tokens.dp(activity, Tokens.ACTION_RADIUS_DP));
        confirm.setBackground(new RippleDrawable(
                ColorStateList.valueOf(Tokens.RIPPLE_DARK), confirmBg, null));

        // The row holds one action, so it takes the full width. It used to carry a left margin meant
        // to separate two buttons, which only pushed a single one off centre.
        actions.addView(confirm, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

        column.addView(actions);
        return column;
    }

    private static Drawable panelBackground(Context context) {
        GradientDrawable panel = new GradientDrawable();
        panel.setShape(GradientDrawable.RECTANGLE);
        panel.setCornerRadius(Tokens.dp(context, Tokens.PANEL_RADIUS_DP));
        panel.setColor(Tokens.PANEL);
        panel.setStroke(Tokens.dp(context, 1), Tokens.HAIRLINE);
        return panel;
    }
}

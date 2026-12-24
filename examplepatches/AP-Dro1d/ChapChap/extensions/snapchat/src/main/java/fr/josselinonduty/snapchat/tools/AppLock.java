package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.BC;

/** AppLock: shows a full-screen PIN gate over Snapchat when the toggle is enabled. */
public final class AppLock {
    private static final long GRACE_MS = 2 * 60 * 1000L;
    private static long unlockedUntil = 0L;
    private static boolean dialogShowing = false;
    private static Dialog currentDialog;

    private AppLock() {}

    public static String getPin() {
        String p = Prefs.getString(Prefs.APP_LOCK_PIN, "1234");
        if (p == null) return "1234";
        String digits = p.replaceAll("[^0-9]", "");
        if (digits.length() < 4 || digits.length() > 8) return "1234";
        return digits;
    }

    public static boolean setPin(String raw) {
        if (raw == null) return false;
        String digits = raw.replaceAll("[^0-9]", "");
        if (digits.length() < 4 || digits.length() > 8) return false;
        Prefs.setString(Prefs.APP_LOCK_PIN, digits);
        return true;
    }

    public static boolean isDefaultPin() {
        return "1234".equals(getPin());
    }

    /** Called from ModOverlay.onActivityResumed for Snapchat activities. */
    public static void onActivityResumed(final Activity activity) {
        try {
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            if (!Prefs.getBool(Prefs.APP_LOCK, false)) return;
            if (dialogShowing) return;
            if (System.currentTimeMillis() < unlockedUntil) return;
            showLock(activity);
        } catch (Throwable ignored) {
        }
    }

    /** Re-locks immediately (used when the toggle is switched on). */
    public static void lockNow() {
        unlockedUntil = 0L;
    }

    private static void showLock(final Activity activity) {
        if (dialogShowing) return;
        final Context c = activity;
        dialogShowing = true;
        final Dialog d = new Dialog(c, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setCancelable(false);
        d.setCanceledOnTouchOutside(false);
        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(0xFF160A14));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.addFlags(WindowManager.LayoutParams.FLAG_SECURE | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
            w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        }

        FrameLayout root = new FrameLayout(c);
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF1F0C1A, 0xFF120811});
        root.setBackground(bg);

        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(BC.dp(c, 26f), BC.dp(c, 30f), BC.dp(c, 26f), BC.dp(c, 26f));
        card.setBackground(BC.round(0xF21A0D18, BC.dpf(c, 28f), 0x44FFFFFF, BC.dpf(c, 1f)));
        card.setElevation(BC.dpf(c, 14f));

        TextView ghost = new TextView(c);
        ghost.setText(Loc.t("\uD83D\uDC7B"));
        ghost.setTextSize(TypedValue.COMPLEX_UNIT_SP, 44f);
        ghost.setGravity(Gravity.CENTER);
        card.addView(ghost, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView title = new TextView(c);
        title.setText(Loc.t("AppLock"));
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = BC.dp(c, 8f);
        card.addView(title, tlp);

        TextView sub = new TextView(c);
        sub.setText(Loc.t("Enter your PIN to open Snapchat"));
        sub.setTextColor(0xFFE6B9CC);
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        sub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = BC.dp(c, 6f);
        slp.bottomMargin = BC.dp(c, 18f);
        card.addView(sub, slp);

        final EditText pin = new EditText(c);
        pin.setHint(Loc.t("PIN"));
        pin.setHintTextColor(0xFFB88CA1);
        pin.setTextColor(0xFFFFFFFF);
        pin.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        pin.setGravity(Gravity.CENTER);
        pin.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        pin.setSingleLine(true);
        pin.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pin.setImeOptions(EditorInfo.IME_ACTION_DONE);
        pin.setBackground(BC.round(0x33FFFFFF, BC.dpf(c, 16f), 0x66FFFFFF, BC.dpf(c, 1f)));
        pin.setPadding(BC.dp(c, 14f), BC.dp(c, 12f), BC.dp(c, 14f), BC.dp(c, 12f));
        card.addView(pin, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 54f)));

        final TextView error = new TextView(c);
        error.setTextColor(0xFFFF6B8A);
        error.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        error.setGravity(Gravity.CENTER);
        error.setVisibility(View.INVISIBLE);
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        elp.topMargin = BC.dp(c, 8f);
        card.addView(error, elp);

        final TextView unlock = new TextView(c);
        unlock.setText(Loc.t("Unlock"));
        unlock.setTextColor(0xFFFFFFFF);
        unlock.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        unlock.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        unlock.setGravity(Gravity.CENTER);
        unlock.setClickable(true);
        unlock.setBackground(BC.pressable(BC.round(0xFFFF299B, BC.dpf(c, 24f)), 0x44FFFFFF));
        LinearLayout.LayoutParams ulp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, BC.dp(c, 48f));
        ulp.topMargin = BC.dp(c, 12f);
        card.addView(unlock, ulp);

        if (isDefaultPin()) {
            TextView hint = new TextView(c);
            hint.setText(Loc.t("Default PIN is 1234 — change it in SnapTweaks → Tools → AppLock PIN"));
            hint.setTextColor(0xFFB88CA1);
            hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            hint.setGravity(Gravity.CENTER);
            hint.setLineSpacing(BC.dpf(c, 1.5f), 1.03f);
            LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hlp.topMargin = BC.dp(c, 12f);
            card.addView(hint, hlp);
        }

        final Runnable submit = () -> {
            String entered = pin.getText() == null ? "" : pin.getText().toString().trim();
            if (entered.equals(getPin())) {
                unlockedUntil = System.currentTimeMillis() + GRACE_MS;
                try {
                    InputMethodManager imm = (InputMethodManager) c.getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) imm.hideSoftInputFromWindow(pin.getWindowToken(), 0);
                } catch (Throwable ignored) {
                }
                dialogShowing = false;
                currentDialog = null;
                try {
                    d.dismiss();
                } catch (Throwable ignored) {
                }
            } else {
                error.setText(Loc.t("Incorrect PIN"));
                error.setVisibility(View.VISIBLE);
                pin.setText(Loc.t(""));
                pin.requestFocus();
            }
        };
        unlock.setOnClickListener(v -> submit.run());
        pin.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                submit.run();
                return true;
            }
            return false;
        });
        d.setOnDismissListener(dialog -> {
            if (currentDialog == d) {
                dialogShowing = false;
                currentDialog = null;
            }
        });

        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.gravity = Gravity.CENTER;
        clp.leftMargin = BC.dp(c, 22f);
        clp.rightMargin = BC.dp(c, 22f);
        root.addView(card, clp);
        d.setContentView(root);
        currentDialog = d;
        try {
            d.show();
            pin.requestFocus();
            if (w != null) w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        } catch (Throwable t) {
            dialogShowing = false;
            currentDialog = null;
        }
    }
}

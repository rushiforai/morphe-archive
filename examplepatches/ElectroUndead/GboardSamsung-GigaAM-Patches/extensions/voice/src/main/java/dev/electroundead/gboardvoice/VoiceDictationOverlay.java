package dev.electroundead.gboardvoice;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

public final class VoiceDictationOverlay {
    private static final String TAG_MODAL = "gigaam_dictation_modal";
    private static final String TAG_STATUS = "gigaam_dictation_status";
    private static final String TAG_LEVEL = "gigaam_dictation_level";
    private static final String TAG_PAUSE = "gigaam_dictation_pause";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private VoiceDictationOverlay() {}

    public static void show(InputMethodService ims) {
        if (ims == null) return;
        MAIN.post(() -> {
            try {
                Dialog window = ims.getWindow();
                if (window == null || window.getWindow() == null) return;
                View decorView = window.getWindow().getDecorView();
                if (!(decorView instanceof ViewGroup)) return;
                ViewGroup decor = (ViewGroup) decorView;
                if (decor.findViewWithTag(TAG_MODAL) != null) {
                    setStatus(ims, "Слушаю… 0 с");
                    return;
                }
                FrameLayout host = findBestFrameHost(decor);
                if (host == null) return;

                boolean dark = isDark(ims);
                int textPrimary = dark ? 0xFFF2F4F7 : 0xFF14161A;
                int textSecondary = dark ? 0xFF9EA4B0 : 0xFF667085;
                int cardColor = dark ? 0xFF1B1D21 : 0xFFFFFFFF;
                int accent = 0xFF5A9BFF;

                FrameLayout modal = new FrameLayout(ims);
                modal.setTag(TAG_MODAL);
                modal.setClickable(true);
                modal.setBackgroundColor(dark ? 0xF516171A : 0xF5F2F3F6);

                LinearLayout card = new LinearLayout(ims);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setGravity(Gravity.CENTER_HORIZONTAL);
                card.setPadding(dp(ims, 24), dp(ims, 24), dp(ims, 24), dp(ims, 20));
                GradientDrawable cardBg = new GradientDrawable();
                cardBg.setColor(cardColor);
                cardBg.setCornerRadius(dp(ims, 24));
                card.setBackground(cardBg);

                TextView title = new TextView(ims);
                title.setText("Диктовка GigaAM");
                title.setTextColor(textPrimary);
                title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
                title.setTypeface(Typeface.DEFAULT_BOLD);
                title.setGravity(Gravity.CENTER);
                card.addView(title);

                TextView status = new TextView(ims);
                status.setTag(TAG_STATUS);
                status.setText("Слушаю… 0 с");
                status.setTextColor(accent);
                status.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
                status.setTypeface(Typeface.DEFAULT_BOLD);
                status.setGravity(Gravity.CENTER);
                LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                statusLp.topMargin = dp(ims, 10);
                card.addView(status, statusLp);

                TextView hint = new TextView(ims);
                hint.setText("Говорите. Когда закончите, нажмите «Готово» — текст вставится в поле.");
                hint.setTextColor(textSecondary);
                hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                hint.setGravity(Gravity.CENTER);
                LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                hintLp.topMargin = dp(ims, 8);
                card.addView(hint, hintLp);

                ProgressBar level = new ProgressBar(
                        ims, null, android.R.attr.progressBarStyleHorizontal);
                level.setTag(TAG_LEVEL);
                level.setMax(100);
                level.setProgress(0);
                level.setProgressTintList(ColorStateList.valueOf(accent));
                level.setProgressBackgroundTintList(ColorStateList.valueOf(
                        dark ? 0xFF2A2D33 : 0xFFE3E6EC));
                LinearLayout.LayoutParams levelLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(ims, 10));
                levelLp.topMargin = dp(ims, 14);
                card.addView(level, levelLp);

                LinearLayout actions = new LinearLayout(ims);
                actions.setOrientation(LinearLayout.HORIZONTAL);
                actions.setGravity(Gravity.CENTER);

                TextView pause = new TextView(ims);
                pause.setTag(TAG_PAUSE);
                pause.setText("Пауза");
                pause.setTextColor(accent);
                pause.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                pause.setTypeface(Typeface.DEFAULT_BOLD);
                pause.setGravity(Gravity.CENTER);
                pause.setClickable(true);
                pause.setFocusable(false);
                GradientDrawable pauseBg = new GradientDrawable();
                pauseBg.setColor(dark ? 0xFF2A3140 : 0xFFE7EEFF);
                pauseBg.setCornerRadius(dp(ims, 18));
                pause.setBackground(pauseBg);
                pause.setOnClickListener(v -> VoiceRuntime.togglePauseFromOverlay());
                LinearLayout.LayoutParams pauseLp = new LinearLayout.LayoutParams(
                        0, dp(ims, 52), 1f);
                pauseLp.rightMargin = dp(ims, 8);
                actions.addView(pause, pauseLp);

                TextView done = new TextView(ims);
                done.setText("Готово");
                done.setTextColor(0xFFFFFFFF);
                done.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                done.setTypeface(Typeface.DEFAULT_BOLD);
                done.setGravity(Gravity.CENTER);
                done.setClickable(true);
                done.setFocusable(false);
                GradientDrawable doneBg = new GradientDrawable();
                doneBg.setColor(accent);
                doneBg.setCornerRadius(dp(ims, 18));
                done.setBackground(doneBg);
                done.setOnClickListener(v -> VoiceRuntime.stopDictationFromOverlay());
                LinearLayout.LayoutParams doneLp = new LinearLayout.LayoutParams(
                        0, dp(ims, 52), 1f);
                doneLp.leftMargin = dp(ims, 8);
                actions.addView(done, doneLp);

                LinearLayout.LayoutParams actionsLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                actionsLp.topMargin = dp(ims, 20);
                card.addView(actions, actionsLp);

                TextView cancel = new TextView(ims);
                cancel.setText("Отмена");
                cancel.setTextColor(textSecondary);
                cancel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                cancel.setGravity(Gravity.CENTER);
                cancel.setClickable(true);
                cancel.setFocusable(false);
                cancel.setPadding(dp(ims, 12), dp(ims, 12), dp(ims, 12), dp(ims, 4));
                cancel.setOnClickListener(v -> VoiceRuntime.cancelDictationFromOverlay());
                LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                cancelLp.topMargin = dp(ims, 6);
                card.addView(cancel, cancelLp);

                FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT);
                cardLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
                cardLp.leftMargin = dp(ims, 20);
                cardLp.rightMargin = dp(ims, 20);
                cardLp.bottomMargin = dp(ims, 16);
                modal.addView(card, cardLp);
                host.addView(modal, new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            } catch (Throwable ignored) {}
        });
    }

    public static void updateLevel(InputMethodService ims, int level, long elapsedMs) {
        if (ims == null) return;
        MAIN.post(() -> {
            try {
                if (!VoiceRuntime.isRecording() || VoiceRuntime.isPaused()) return;
                Dialog window = ims.getWindow();
                if (window == null || window.getWindow() == null) return;
                View decorView = window.getWindow().getDecorView();
                if (!(decorView instanceof ViewGroup)) return;
                View modal = ((ViewGroup) decorView).findViewWithTag(TAG_MODAL);
                if (modal == null) return;
                View bar = modal.findViewWithTag(TAG_LEVEL);
                if (bar instanceof ProgressBar) {
                    ((ProgressBar) bar).setProgress(Math.max(0, Math.min(100, level)));
                }
                View status = modal.findViewWithTag(TAG_STATUS);
                if (status instanceof TextView) {
                    ((TextView) status).setText("Слушаю… " + formatElapsed(elapsedMs));
                }
            } catch (Throwable ignored) {}
        });
    }

    public static void setPaused(InputMethodService ims, boolean paused, long elapsedMs) {
        if (ims == null) return;
        MAIN.post(() -> {
            try {
                Dialog window = ims.getWindow();
                if (window == null || window.getWindow() == null) return;
                View decorView = window.getWindow().getDecorView();
                if (!(decorView instanceof ViewGroup)) return;
                View modal = ((ViewGroup) decorView).findViewWithTag(TAG_MODAL);
                if (modal == null) return;
                View status = modal.findViewWithTag(TAG_STATUS);
                if (status instanceof TextView) {
                    ((TextView) status).setText(
                            (paused ? "Пауза · " : "Слушаю… ") + formatElapsed(elapsedMs));
                }
                View bar = modal.findViewWithTag(TAG_LEVEL);
                if (bar instanceof ProgressBar && paused) {
                    ((ProgressBar) bar).setProgress(0);
                }
                View pause = modal.findViewWithTag(TAG_PAUSE);
                if (pause instanceof TextView) {
                    ((TextView) pause).setText(paused ? "Продолжить" : "Пауза");
                }
            } catch (Throwable ignored) {}
        });
    }

    private static String formatElapsed(long elapsedMs) {
        long totalSec = Math.max(0L, elapsedMs / 1000L);
        if (totalSec < 60L) return totalSec + " с";
        long rem = totalSec % 60L;
        return (totalSec / 60L) + ":" + (rem < 10L ? "0" : "") + rem;
    }

    public static void setStatus(InputMethodService ims, String text) {
        if (ims == null) return;
        MAIN.post(() -> {
            try {
                Dialog window = ims.getWindow();
                if (window == null || window.getWindow() == null) return;
                View decorView = window.getWindow().getDecorView();
                if (!(decorView instanceof ViewGroup)) return;
                View modal = ((ViewGroup) decorView).findViewWithTag(TAG_MODAL);
                if (modal == null) return;
                View status = modal.findViewWithTag(TAG_STATUS);
                if (status instanceof TextView) ((TextView) status).setText(text);
            } catch (Throwable ignored) {}
        });
    }

    public static void dismiss(InputMethodService ims) {
        if (ims == null) return;
        MAIN.post(() -> {
            try {
                Dialog window = ims.getWindow();
                if (window == null || window.getWindow() == null) return;
                View decorView = window.getWindow().getDecorView();
                if (!(decorView instanceof ViewGroup)) return;
                View modal = ((ViewGroup) decorView).findViewWithTag(TAG_MODAL);
                if (modal != null && modal.getParent() instanceof ViewGroup) {
                    ((ViewGroup) modal.getParent()).removeView(modal);
                }
            } catch (Throwable ignored) {}
        });
    }

    private static FrameLayout findBestFrameHost(ViewGroup root) {
        if (root == null) return null;
        View inputArea = root.findViewById(android.R.id.inputArea);
        if (inputArea instanceof FrameLayout) return (FrameLayout) inputArea;
        if (root instanceof FrameLayout) return (FrameLayout) root;
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (child instanceof FrameLayout) return (FrameLayout) child;
        }
        return null;
    }

    private static boolean isDark(Context ctx) {
        int mode = ctx.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }
}

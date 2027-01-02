package dev.electroundead.gboardvoice.tts;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import dev.electroundead.gboardvoice.VoiceSettings;
import dev.electroundead.gboardvoice.VoiceSettingsIcons;

import java.lang.ref.WeakReference;
import java.util.Locale;

/**
 * Compact Material 3 Expressive floating mini-player bar attached at the top of the IME
 * {@code inputArea} while TTS is speaking, offering chunk progress, 1-tap speed cycling, and Stop.
 */
public final class TtsMiniPlayer {
    private static final String TAG_PLAYER = "gboard_asr_tts_mini_player";
    private static volatile Handler sMainHandler;
    private static final int[] SPEED_STEPS = {100, 125, 150, 200, 75};

    private static void postMain(Runnable r) {
        if (r == null) return;
        try {
            Handler h = sMainHandler;
            if (h == null) {
                Looper looper = Looper.getMainLooper();
                if (looper == null) return;
                h = new Handler(looper);
                sMainHandler = h;
            }
            h.post(r);
        } catch (Throwable ignored) {
        }
    }

    private static WeakReference<View> barRef = new WeakReference<>(null);
    private static WeakReference<TextView> statusRef = new WeakReference<>(null);
    private static WeakReference<TextView> speedRef = new WeakReference<>(null);

    private TtsMiniPlayer() {}

    public static int nextSpeedPercent(int currentPercent) {
        for (int i = 0; i < SPEED_STEPS.length; i++) {
            if (currentPercent == SPEED_STEPS[i]) {
                return SPEED_STEPS[(i + 1) % SPEED_STEPS.length];
            }
        }
        return 125;
    }

    public static String formatSpeedLabel(int percent) {
        float val = percent / 100f;
        if (percent % 100 == 0 || percent % 10 == 0) {
            return String.format(Locale.US, "%.1f\u00d7", val);
        }
        return String.format(Locale.US, "%.2f\u00d7", val);
    }

    public static void showOrUpdate(InputMethodService ims, int currentChunkOneBased, int totalChunks) {
        if (ims == null || !VoiceSettings.isTtsMiniPlayerEnabled(ims)) return;
        postMain(() -> {
            try {
                if (!ims.isInputViewShown()) return;
                Dialog dlg = ims.getWindow();
                if (dlg == null || dlg.getWindow() == null) return;
                ViewGroup inputArea = dlg.getWindow().getDecorView().findViewById(android.R.id.inputArea);
                if (inputArea == null) return;

                String label = buildStatusText(currentChunkOneBased, totalChunks);
                String speedText = formatSpeedLabel(VoiceSettings.getTtsSpeechRatePercent(ims));

                View existing = inputArea.findViewWithTag(TAG_PLAYER);
                if (existing != null && existing == barRef.get()) {
                    TextView st = statusRef.get();
                    if (st != null) st.setText(label);
                    TextView sp = speedRef.get();
                    if (sp != null) sp.setText(speedText);
                    return;
                }
                if (existing != null) inputArea.removeView(existing);

                boolean dark = (ims.getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
                int accent = resolveAccentColor(ims, dark);
                int barBg = dark ? 0xFF1A1E29 : 0xFFF5F7FC;
                int barStroke = dark ? 0xFF30384D : 0xFFD1D9EC;
                int chipBg = dark ? 0xFF252B3B : 0xFFE5ECF8;
                int primaryText = dark ? 0xFFECEFF6 : 0xFF191C22;
                int rippleCol = dark ? 0x26FFFFFF : 0x1A000000;

                LinearLayout bar = new LinearLayout(ims);
                bar.setTag(TAG_PLAYER);
                bar.setOrientation(LinearLayout.HORIZONTAL);
                bar.setGravity(Gravity.CENTER_VERTICAL);
                bar.setPadding(dp(ims, 10), dp(ims, 4), dp(ims, 8), dp(ims, 4));
                bar.setBackground(makePill(ims, barBg, 16, 1, barStroke, rippleCol, false));
                bar.setClickable(true);
                bar.setElevation(dp(ims, 4));

                View icon = VoiceSettingsIcons.createIcon(ims, VoiceSettingsIcons.ICON_VOLUME, accent);
                LinearLayout.LayoutParams icLp = new LinearLayout.LayoutParams(dp(ims, 18), dp(ims, 18));
                icLp.setMarginEnd(dp(ims, 8));
                bar.addView(icon, icLp);

                TextView statusTv = new TextView(ims);
                statusTv.setText(label);
                statusTv.setTextColor(primaryText);
                statusTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
                statusTv.setTypeface(Typeface.DEFAULT_BOLD);
                statusTv.setSingleLine(true);
                bar.addView(statusTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView speedBtn = new TextView(ims);
                speedBtn.setText(speedText);
                speedBtn.setGravity(Gravity.CENTER);
                speedBtn.setTextColor(primaryText);
                speedBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                speedBtn.setTypeface(Typeface.DEFAULT_BOLD);
                speedBtn.setPadding(dp(ims, 10), dp(ims, 5), dp(ims, 10), dp(ims, 5));
                speedBtn.setBackground(makePill(ims, chipBg, 11, 1, barStroke, rippleCol, true));
                speedBtn.setOnClickListener(v -> {
                    int next = TtsBridge.cycleSpeedAndRestart(ims);
                    speedBtn.setText(formatSpeedLabel(next));
                });
                LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, dp(ims, 30));
                spLp.setMarginEnd(dp(ims, 6));
                bar.addView(speedBtn, spLp);

                TextView stopBtn = new TextView(ims);
                stopBtn.setText("\u25a0 Стоп");
                stopBtn.setGravity(Gravity.CENTER);
                stopBtn.setTextColor(dark ? 0xFF0A2E6F : Color.WHITE);
                stopBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
                stopBtn.setTypeface(Typeface.DEFAULT_BOLD);
                stopBtn.setPadding(dp(ims, 11), dp(ims, 5), dp(ims, 11), dp(ims, 5));
                stopBtn.setBackground(makePill(ims, accent, 11, 0, 0, rippleCol, true));
                stopBtn.setOnClickListener(v -> TtsBridge.stop());
                bar.addView(stopBtn, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, dp(ims, 30)));

                FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(ims, 40), Gravity.TOP);
                int hMargin = dp(ims, 8);
                bLp.setMargins(hMargin, dp(ims, 4), hMargin, 0);
                inputArea.addView(bar, bLp);

                barRef = new WeakReference<>(bar);
                statusRef = new WeakReference<>(statusTv);
                speedRef = new WeakReference<>(speedBtn);
            } catch (Throwable ignored) {
            }
        });
    }

    public static void hide() {
        postMain(() -> {
            View bar = barRef.get();
            if (bar != null && bar.getParent() instanceof ViewGroup) {
                try {
                    ((ViewGroup) bar.getParent()).removeView(bar);
                } catch (Throwable ignored) {
                }
            }
            barRef = new WeakReference<>(null);
            statusRef = new WeakReference<>(null);
            speedRef = new WeakReference<>(null);
        });
    }

    private static String buildStatusText(int current, int total) {
        String base = "Озвучка";
        if (total > 1) {
            return base + " \u00b7 " + Math.max(1, current) + "/" + total;
        }
        return base;
    }

    private static int resolveAccentColor(Context ctx, boolean dark) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                return ctx.getColor(dark
                        ? android.R.color.system_accent1_200
                        : android.R.color.system_accent1_600);
            } catch (Throwable ignored) {
            }
        }
        return dark ? 0xFFA8C7FA : 0xFF1A5FD1;
    }

    private static Drawable makePill(Context ctx, int fill, int radiusDp, int strokeDp,
                                     int strokeCol, int rippleCol, boolean clickableRipple) {
        GradientDrawable content = new GradientDrawable();
        content.setColor(fill);
        content.setCornerRadius(dp(ctx, radiusDp));
        if (strokeDp > 0) {
            content.setStroke(dp(ctx, strokeDp), strokeCol);
        }
        if (!clickableRipple || Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) {
            return content;
        }
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(ctx, radiusDp));
        return new RippleDrawable(ColorStateList.valueOf(rippleCol), content, mask);
    }

    private static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }
}

package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Harpy floating pill toast/snackbar replacing stock Android Toast.
 * Styled after rby SnackBar: 12dp corners, alternateCard surface, zero elevation.
 * Falls back safely to system Toast when invoked from a non-Activity context.
 */
final class HarpyToast {

    private static final String TAG = "f4t_toast";
    private static final long SHORT_MS = 2200L;
    private static final long LONG_MS = 3200L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static Runnable pendingDismiss;

    private HarpyToast() {
    }

    static void show(Context context, CharSequence text) {
        show(context, HarpyActivity.currentTheme(), text, false);
    }

    static void showLong(Context context, CharSequence text) {
        show(context, HarpyActivity.currentTheme(), text, true);
    }

    static void show(final Context context, final HarpyTheme themeArg,
                     final CharSequence text, final boolean longDuration) {
        if (context == null || text == null || text.length() == 0) return;
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(new Runnable() {
                @Override
                public void run() {
                    show(context, themeArg, text, longDuration);
                }
            });
            return;
        }
        Activity activity = unwrapActivity(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || activity.getWindow() == null) {
            try {
                android.widget.Toast.makeText(context, text,
                        longDuration ? android.widget.Toast.LENGTH_LONG
                                : android.widget.Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {
            }
            return;
        }
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        final ViewGroup group = (ViewGroup) decor;

        if (pendingDismiss != null) {
            MAIN.removeCallbacks(pendingDismiss);
            pendingDismiss = null;
        }
        HarpyOverlays.dismissByTag(activity, TAG);

        HarpyTheme theme = themeArg != null ? themeArg : HarpyTheme.predefined(0);
        final HarpyOverlays.OverlayFrame wrap = new HarpyOverlays.OverlayFrame(activity);
        wrap.setTag(TAG);
        wrap.isToast = true;
        wrap.cancelable = true;
        wrap.setClickable(false);
        wrap.setFocusable(false);

        LinearLayout pill = new LinearLayout(activity);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        int padH = dp(activity, 16);
        int padV = dp(activity, 11);
        pill.setPadding(padH, padV, padH, padV);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.alternateCard);
        bg.setCornerRadius(dp(activity, 12));
        bg.setStroke(Math.max(1, dp(activity, 1)),
                HarpyTheme.withAlpha(theme.divider, 0x38));
        pill.setBackground(bg);

        View dot = new View(activity);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(theme.primary);
        dot.setBackground(dotBg);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                dp(activity, 7), dp(activity, 7));
        dlp.rightMargin = dp(activity, 10);
        pill.addView(dot, dlp);

        TextView msg = new TextView(activity);
        msg.setText(text);
        msg.setTextSize(14);
        msg.setTypeface(Fonts.comfortaa(activity, false));
        msg.setTextColor(theme.text);
        int maxMsgW = HarpyLayout.windowWidthPx(activity) - dp(activity, 72);
        int panelMaxW = HarpyLayout.sheetPanelMaxWidthPx(activity);
        if (panelMaxW > 0) {
            maxMsgW = Math.min(maxMsgW, Math.max(dp(activity, 160),
                    panelMaxW - dp(activity, 48)));
        }
        msg.setMaxWidth(Math.max(dp(activity, 120), maxMsgW));
        pill.addView(msg, new LinearLayout.LayoutParams(-2, -2));

        int navH = resolveNavBarHeight(activity);
        int bottomOffset = navH + dp(activity, activity instanceof HarpyActivity ? 72 : 28);
        FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        plp.bottomMargin = bottomOffset;
        plp.leftMargin = dp(activity, 16);
        plp.rightMargin = dp(activity, 16);
        wrap.addView(pill, plp);

        group.addView(wrap, new FrameLayout.LayoutParams(-1, -1));
        if (!theme.performanceMode) {
            pill.setAlpha(0f);
            pill.setTranslationY(dp(activity, 16));
            pill.animate().alpha(1f).translationY(0f).setDuration(220L)
                    .setInterpolator(new DecelerateInterpolator()).start();
        }

        final boolean animateOut = !theme.performanceMode;
        pendingDismiss = new Runnable() {
            @Override
            public void run() {
                pendingDismiss = null;
                if (wrap.getParent() != group) return;
                if (!animateOut) {
                    group.removeView(wrap);
                    return;
                }
                wrap.animate().alpha(0f).setDuration(180L)
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                group.removeView(wrap);
                            }
                        }).start();
            }
        };
        MAIN.postDelayed(pendingDismiss, longDuration ? LONG_MS : SHORT_MS);
    }

    private static Activity unwrapActivity(Context context) {
        Context cur = context;
        for (int i = 0; i < 8 && cur != null; i++) {
            if (cur instanceof Activity) return (Activity) cur;
            if (cur instanceof ContextWrapper) {
                cur = ((ContextWrapper) cur).getBaseContext();
            } else {
                break;
            }
        }
        return null;
    }

    private static int resolveNavBarHeight(Activity activity) {
        int id = activity.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
        return id > 0 ? activity.getResources().getDimensionPixelSize(id) : 0;
    }

    private static int dp(Context ctx, float v) {
        return HarpySpacing.dp(ctx, v);
    }
}

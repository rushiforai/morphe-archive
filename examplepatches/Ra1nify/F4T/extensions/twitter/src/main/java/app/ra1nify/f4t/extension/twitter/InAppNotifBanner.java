package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Calendar;

/**
 * Floating top in-app notification banner attached to the activity decor view.
 * Respects user preferences ("inAppNotifBanner", "dmReturnBanner", "quietHoursEnabled").
 */
final class InAppNotifBanner {

    private static final String PREFS = "f4t_harpy";
    private static final String TAG = "f4t_in_app_notif_banner";
    private static final long AUTO_DISMISS_MS = 4500L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private InAppNotifBanner() {
    }

    static boolean isBannerEnabled(Context ctx) {
        if (ctx == null) return false;
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return p.getBoolean("inAppNotifBanner", true);
    }

    static boolean isDmReturnBannerEnabled(Context ctx) {
        if (ctx == null) return false;
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return p.getBoolean("dmReturnBanner", true);
    }

    static boolean isInQuietHours(Context ctx) {
        if (ctx == null) return false;
        SharedPreferences p = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (!p.getBoolean("quietHoursEnabled", false)) return false;
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return hour >= 23 || hour < 7;
    }

    static void show(final Activity activity, final HarpyTheme theme,
                     final HarpyIcons.Icon icon, final String title,
                     final String subtitle, final Runnable onTap) {
        if (activity == null || theme == null) return;
        if (activity.isFinishing() || activity.isDestroyed()) return;
        if (isInQuietHours(activity)) return;
        if (activity.getWindow() == null) return;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return;
        final ViewGroup decor = (ViewGroup) decorView;

        View existing = decor.findViewWithTag(TAG);
        if (existing != null && existing.getParent() instanceof ViewGroup) {
            ((ViewGroup) existing.getParent()).removeView(existing);
        }

        final LinearLayout card = new LinearLayout(activity);
        card.setTag(TAG);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        int padH = HarpySpacing.dp(activity, 14);
        int padV = HarpySpacing.dp(activity, 12);
        card.setPadding(padH, padV, padH, padV);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.solidCard1);
        bg.setCornerRadius(HarpySpacing.dp(activity, 14));
        bg.setStroke(Math.max(1, HarpySpacing.dp(activity, 1)),
                HarpyTheme.withAlpha(theme.primary, 0x66));
        card.setBackground(bg);
        card.setElevation(HarpySpacing.dp(activity, 8));

        ImageView iconView = HarpyIcons.create(activity,
                icon != null ? icon : HarpyIcons.Icon.INFO,
                HarpySpacing.dp(activity, 20), theme.primary);
        card.addView(iconView, new LinearLayout.LayoutParams(
                HarpySpacing.dp(activity, 20), HarpySpacing.dp(activity, 20)));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(activity);
        titleView.setText(title != null ? title : "");
        titleView.setTextSize(14);
        titleView.setTypeface(Fonts.comfortaa(activity, true));
        titleView.setTextColor(theme.text);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(titleView);
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView subView = new TextView(activity);
            subView.setText(subtitle);
            subView.setTextSize(12);
            subView.setTypeface(Fonts.openSans(activity, false));
            subView.setTextColor(theme.subtext);
            subView.setSingleLine(true);
            subView.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(subView);
        }
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
        tlp.leftMargin = HarpySpacing.dp(activity, 10);
        tlp.rightMargin = HarpySpacing.dp(activity, 8);
        card.addView(texts, tlp);

        ImageView closeBtn = HarpyIcons.create(activity, HarpyIcons.Icon.CLOSE,
                HarpySpacing.dp(activity, 16), theme.subtext);
        closeBtn.setPadding(HarpySpacing.dp(activity, 6), HarpySpacing.dp(activity, 6),
                HarpySpacing.dp(activity, 6), HarpySpacing.dp(activity, 6));
        card.addView(closeBtn, new LinearLayout.LayoutParams(
                HarpySpacing.dp(activity, 28), HarpySpacing.dp(activity, 28)));

        int statusBarId = activity.getResources().getIdentifier("status_bar_height", "dimen", "android");
        int topMargin = (statusBarId != 0
                ? activity.getResources().getDimensionPixelSize(statusBarId) : 0)
                + HarpySpacing.dp(activity, 10);
        int sideMargin = HarpySpacing.dp(activity, 14);
        int maxW = HarpyLayout.sheetPanelMaxWidthPx(activity);
        FrameLayout.LayoutParams lp;
        if (maxW > 0) {
            lp = new FrameLayout.LayoutParams(maxW, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.CENTER_HORIZONTAL);
            lp.topMargin = topMargin;
        } else {
            lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP);
            lp.leftMargin = sideMargin;
            lp.rightMargin = sideMargin;
            lp.topMargin = topMargin;
        }
        card.setLayoutParams(lp);

        final boolean[] dismissed = new boolean[] { false };
        final Runnable dismissTask = new Runnable() {
            @Override
            public void run() {
                if (dismissed[0]) return;
                dismissed[0] = true;
                card.animate().translationY(-card.getHeight() - topMargin)
                        .alpha(0f).setDuration(180L)
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                if (card.getParent() instanceof ViewGroup) {
                                    ((ViewGroup) card.getParent()).removeView(card);
                                }
                            }
                        }).start();
            }
        };

        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MAIN.removeCallbacks(dismissTask);
                dismissTask.run();
                if (onTap != null) onTap.run();
            }
        });
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                MAIN.removeCallbacks(dismissTask);
                dismissTask.run();
            }
        });

        card.setAlpha(0f);
        card.setTranslationY(-HarpySpacing.dp(activity, 60));
        decor.addView(card);
        card.animate().translationY(0f).alpha(1f).setDuration(220L).start();
        MAIN.postDelayed(dismissTask, AUTO_DISMISS_MS);
    }
}

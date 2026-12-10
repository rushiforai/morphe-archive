package com.zing.zalo.patch;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.HashMap;
import java.util.Map;

/**
 * Tracks restart-required preference keys across the current Zalo process lifetime.
 */
public final class ZaloRestartTracker {
    private static final Map<String, Boolean> STARTUP = new HashMap<String, Boolean>();
    private static final Map<String, Boolean> CURRENT = new HashMap<String, Boolean>();

    private ZaloRestartTracker() {
    }

    public static synchronized void track(String key, boolean startupValue) {
        if (key == null || STARTUP.containsKey(key)) {
            return;
        }
        STARTUP.put(key, startupValue);
        CURRENT.put(key, startupValue);
    }

    public static synchronized void changed(String key, boolean value) {
        if (key == null || !STARTUP.containsKey(key)) {
            return;
        }
        CURRENT.put(key, value);
    }

    public static synchronized boolean isPending(String key) {
        Boolean s = STARTUP.get(key);
        Boolean c = CURRENT.get(key);
        return s != null && !s.equals(c);
    }

    public static synchronized boolean anyPending() {
        for (String key : STARTUP.keySet()) {
            if (isPending(key)) {
                return true;
            }
        }
        return false;
    }

    public static synchronized Map<String, Boolean> snapshot() {
        return new HashMap<String, Boolean>(CURRENT);
    }

    public static synchronized boolean changedSince(Map<String, Boolean> snap) {
        if (snap == null) {
            return false;
        }
        for (String key : STARTUP.keySet()) {
            if (isPending(key)) {
                Boolean oldVal = snap.get(key);
                Boolean curVal = CURRENT.get(key);
                if (oldVal == null || !oldVal.equals(curVal)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void showConfirmDialog(final Context ctx, boolean dark, final Runnable onLater) {
        Activity activity = activityOf(ctx);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onLater != null) {
                onLater.run();
            }
            return;
        }
        try {
            boolean vi = ZaloTweaksUI.isVietnamese(activity);
            ZaloTweaksUI.ThemePalette p = ZaloTweaksUI.ThemePalette.fromDark(dark);

            final Dialog dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setCanceledOnTouchOutside(true);

            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.VERTICAL);
            int padH = ZaloTweaksUI.dp(activity, 20f);
            int padV = ZaloTweaksUI.dp(activity, 20f);
            box.setPadding(padH, padV, padH, ZaloTweaksUI.dp(activity, 16f));

            GradientDrawable cardBg = new GradientDrawable();
            cardBg.setColor(p.cardBg);
            cardBg.setCornerRadius(ZaloTweaksUI.dp(activity, 16f));
            if (p.dark) {
                cardBg.setStroke(1, p.border);
            }
            box.setBackground(cardBg);

            TextView title = new TextView(activity);
            title.setText(vi ? "Khởi động lại Zalo?" : "Restart Zalo?");
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17.5f);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            title.setTextColor(p.title);
            box.addView(title);

            TextView msg = new TextView(activity);
            msg.setText(vi
                ? "Một số thay đổi chỉ áp dụng đầy đủ sau khi khởi động lại. Zalo sẽ đóng và mở lại ngay."
                : "Some changes only take full effect after a restart. Zalo will close and reopen right away.");
            msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            msg.setTextColor(p.body);
            msg.setLineSpacing(0f, 1.25f);
            msg.setPadding(0, ZaloTweaksUI.dp(activity, 8f), 0, ZaloTweaksUI.dp(activity, 18f));
            box.addView(msg);

            LinearLayout actions = new LinearLayout(activity);
            actions.setOrientation(LinearLayout.HORIZONTAL);

            Button laterBtn = ZaloTweaksUI.makeRoundedButton(
                activity,
                vi ? "Để sau" : "Later",
                p.btnMutedBg,
                p.btnMutedFg,
                21f
            );
            laterBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    if (onLater != null) {
                        onLater.run();
                    }
                }
            });
            LinearLayout.LayoutParams laterLp = new LinearLayout.LayoutParams(
                0,
                ZaloTweaksUI.dp(activity, 42f),
                1.0f
            );
            laterLp.rightMargin = ZaloTweaksUI.dp(activity, 10f);
            actions.addView(laterBtn, laterLp);

            Button restartBtn = ZaloTweaksUI.makeRoundedButton(
                activity,
                vi ? "Khởi động lại" : "Restart",
                p.accent,
                Color.WHITE,
                21f
            );
            restartBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dialog.dismiss();
                    ZaloTweaks.restartApp(v.getContext());
                }
            });
            actions.addView(restartBtn, new LinearLayout.LayoutParams(
                0,
                ZaloTweaksUI.dp(activity, 42f),
                1.0f
            ));

            box.addView(actions);
            dialog.setContentView(box);
            dialog.setOnCancelListener(new android.content.DialogInterface.OnCancelListener() {
                @Override
                public void onCancel(android.content.DialogInterface d) {
                    if (onLater != null) {
                        onLater.run();
                    }
                }
            });
            dialog.show();

            Window win = dialog.getWindow();
            if (win != null) {
                int maxW = Math.round(activity.getResources().getDisplayMetrics().widthPixels * 0.88f);
                win.setLayout(maxW, WindowManager.LayoutParams.WRAP_CONTENT);
                win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }
        } catch (Throwable t) {
            ZaloBugLog.e("ZaloRestartTracker", "showConfirmDialog failed", t);
            if (onLater != null) {
                onLater.run();
            }
        }
    }

    static Activity activityOf(Context ctx) {
        Context cur = ctx;
        for (int i = 0; i < 16 && cur != null; i++) {
            if (cur instanceof Activity) {
                return (Activity) cur;
            }
            if (!(cur instanceof ContextWrapper)) {
                return null;
            }
            cur = ((ContextWrapper) cur).getBaseContext();
        }
        return null;
    }
}

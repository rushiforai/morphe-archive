/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

/** Profile is a separate Compose dialog. Its own root owns and removes the entry. */
final class LocketProfileEntry {
    static final String TAG = "locket_aurora_profile_entry";

    static void schedule() {
        if (Build.VERSION.SDK_INT < 29 || !LocketSettings.isApplied(LocketPatchFeature.AURORA_HUB)) return;
        Activity activity = LocketRuntime.foregroundActivity();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        View decor = activity.getWindow().getDecorView();
        decor.post(() -> Api29.attach(activity, decor, true));
    }

    private static final class Api29 {
        static void attach(Activity activity, View decor, boolean retry) {
            if (activity != LocketRuntime.foregroundActivity() || !decor.isAttachedToWindow()) return;
            for (View root : android.view.inspector.WindowInspector.getGlobalWindowViews()) {
                if (root == decor || !(root instanceof FrameLayout) || !root.hasWindowFocus()
                        || !(root.getLayoutParams() instanceof WindowManager.LayoutParams)) continue;
                WindowManager.LayoutParams params = (WindowManager.LayoutParams) root.getLayoutParams();
                if (params.type != WindowManager.LayoutParams.TYPE_APPLICATION
                        || params.width != -1 || params.height != -1
                        || !activity.getPackageName().equals(root.getContext().getPackageName())) continue;
                add(activity, (FrameLayout) root);
                return;
            }
            if (retry) decor.postDelayed(() -> attach(activity, decor, false), 180);
        }
    }

    static void add(Activity activity, FrameLayout host) {
        if (host.findViewWithTag(TAG) != null || !LocketSettings.isApplied(LocketPatchFeature.AURORA_HUB)) return;
        float density = host.getResources().getDisplayMetrics().density;
        TextView entry = new TextView(activity);
        entry.setTag(TAG);
        entry.setText("X0R");
        entry.setContentDescription("Locket X0R");
        entry.setTextColor(Color.BLACK);
        entry.setTextSize(14);
        entry.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        entry.setGravity(Gravity.CENTER);
        GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(22 * density);
        background.setColor(Color.rgb(255, 193, 32));
        entry.setBackground(background);
        entry.setElevation(5 * density);
        entry.setOnClickListener(v -> LocketAppLock.requireUnlock(activity,
                () -> LocketSettingsDialog.show(activity, null)));
        FrameLayout.LayoutParams layout = new FrameLayout.LayoutParams(Math.round(64 * density),
                Math.round(44 * density), Gravity.TOP | Gravity.START);
        layout.setMarginStart(Math.round(16 * density));
        int inset = host.getRootWindowInsets() == null ? 0 : host.getRootWindowInsets().getSystemWindowInsetTop();
        layout.topMargin = inset + Math.round(24 * density);
        host.addView(entry, layout);
    }
}

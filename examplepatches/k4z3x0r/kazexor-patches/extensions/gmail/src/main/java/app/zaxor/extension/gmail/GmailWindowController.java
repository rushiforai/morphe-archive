/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailWindowController.java
// Java / Android API 26+ / OLED Dimmer, Keep Awake, 120Hz+ Refresh Rate, FLAG_SECURE Shield & Draggable X0R Pill

package app.zaxor.extension.gmail;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

public final class GmailWindowController {

    private static final String TAG_DIMMER = "zaxor_gmail_oled_dimmer";
    private static final String TAG_PILL = "zaxor_gmail_floating_pill";

    private GmailWindowController() {
    }

    public static void applyToActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window window = activity.getWindow();
        if (window == null) return;

        // 1. Privacy Recents Shield (FLAG_SECURE)
        boolean secure = GmailSettings.isFeatureActive(GmailPatchFeature.PRIVACY_RECENTS_SHIELD);
        if (secure) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);

        // 2. Keep Screen Awake + preferred max display refresh rate
        boolean comfortActive = GmailSettings.isFeatureActive(GmailPatchFeature.DISPLAY_COMFORT);
        if (comfortActive && GmailSettings.isKeepAwakeEnabled()) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        if (comfortActive && GmailSettings.isMaxRefreshEnabled()) {
            applyBestRefreshRate(activity, window);
        }

        View decor = window.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;

        // 3. Click-through OLED Comfort Dimmer (zero touch interception)
        int dimmerPct = comfortActive ? GmailSettings.getDimmerLevel() : 0;
        View existingDimmer = root.findViewWithTag(TAG_DIMMER);
        if (dimmerPct <= 0) {
            if (existingDimmer != null) root.removeView(existingDimmer);
        } else {
            View dimmer = existingDimmer;
            if (dimmer == null) {
                dimmer = new View(activity);
                dimmer.setTag(TAG_DIMMER);
                dimmer.setClickable(false);
                dimmer.setFocusable(false);
                dimmer.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                root.addView(dimmer, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            }
            int alpha = Math.min(185, (int) (dimmerPct * 2.55f));
            int color = GmailSettings.isDimmerWarm()
                    ? Color.argb(alpha, 24, 14, 4)
                    : Color.argb(alpha, 0, 0, 0);
            dimmer.setBackgroundColor(color);
        }

        // 4. Live Bottom Meet & Chat Tabs visibility sync
        GmailRuntime.applyMeetChatTabVisibility(activity);

        // 5. Draggable non-blocking Floating X0R Pill (skipped inside settings hub and MicroG guidance)
        View existingPill = root.findViewWithTag(TAG_PILL);
        boolean showPill = !(activity instanceof GmailSettingsActivity)
                && !(activity instanceof GmailNeedsMicrogActivity)
                && GmailSettings.isFeatureActive(GmailPatchFeature.FLOATING_PILL_AND_DIAG);
        if (!showPill) {
            if (existingPill != null) root.removeView(existingPill);
        } else if (existingPill == null) {
            attachFloatingPill(activity, root);
        }
    }

    @SuppressWarnings("deprecation")
    private static void applyBestRefreshRate(Activity activity, Window window) {
        try {
            Display display = Build.VERSION.SDK_INT >= 30
                    ? activity.getDisplay()
                    : window.getWindowManager().getDefaultDisplay();
            if (display == null) return;
            Display.Mode current = display.getMode();
            Display.Mode best = current;
            for (Display.Mode m : display.getSupportedModes()) {
                if (m.getPhysicalWidth() == current.getPhysicalWidth()
                        && m.getPhysicalHeight() == current.getPhysicalHeight()
                        && m.getRefreshRate() > best.getRefreshRate()) {
                    best = m;
                }
            }
            if (best != null && best.getModeId() != current.getModeId()) {
                WindowManager.LayoutParams lp = window.getAttributes();
                lp.preferredDisplayModeId = best.getModeId();
                window.setAttributes(lp);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void attachFloatingPill(Activity activity, ViewGroup root) {
        float d = activity.getResources().getDisplayMetrics().density;
        TextView pill = new TextView(activity);
        pill.setTag(TAG_PILL);
        pill.setText("X0R");
        pill.setTextColor(0xFFFFFFFF);
        pill.setTextSize(11f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding((int) (10 * d), (int) (5 * d), (int) (10 * d), (int) (5 * d));
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xE6EA4335, 0xE6D93025}
        );
        bg.setCornerRadius(16 * d);
        bg.setStroke((int) Math.max(1f, d), 0x80FFFFFF);
        pill.setBackground(bg);
        pill.setElevation(8 * d);
        pill.setContentDescription("Gmail X0R Control Hub");

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.TOP | Gravity.END;
        lp.topMargin = (int) (96 * d);
        lp.rightMargin = (int) (12 * d);

        float savedX = GmailSettings.getPillX();
        float savedY = GmailSettings.getPillY();
        if (savedX >= 0f && savedY >= 0f) {
            pill.setX(savedX);
            pill.setY(savedY);
        }

        final float[] downRaw = new float[2];
        final float[] startPos = new float[2];
        final boolean[] moved = new boolean[1];
        pill.setOnTouchListener((v, ev) -> {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downRaw[0] = ev.getRawX();
                    downRaw[1] = ev.getRawY();
                    startPos[0] = v.getX();
                    startPos[1] = v.getY();
                    moved[0] = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = ev.getRawX() - downRaw[0];
                    float dy = ev.getRawY() - downRaw[1];
                    if (Math.hypot(dx, dy) > 8 * d) moved[0] = true;
                    if (moved[0]) {
                        float maxX = Math.max(0f, root.getWidth() - v.getWidth());
                        float maxY = Math.max(0f, root.getHeight() - v.getHeight());
                        float nx = Math.max(0f, Math.min(maxX, startPos[0] + dx));
                        float ny = Math.max(0f, Math.min(maxY, startPos[1] + dy));
                        v.setX(nx);
                        v.setY(ny);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (moved[0]) {
                        GmailSettings.setPillPosition(v.getX(), v.getY());
                    } else {
                        v.performClick();
                        GmailRuntime.openSettingsHub(activity);
                    }
                    return true;
                default:
                    return false;
            }
        });

        root.addView(pill, lp);
    }
}

// extensions/alightmotion/src/main/java/app/zaxor/extension/alightmotion/AlightMotionWindowController.java
package app.zaxor.extension.alightmotion;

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

public final class AlightMotionWindowController {
    private static final String TAG_DIMMER = "zaxor_alightmotion_dimmer";
    private static final String TAG_PILL = "zaxor_alightmotion_pill";

    private AlightMotionWindowController() {}

    public static void applyToActivity(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window window = activity.getWindow();
        if (window == null) return;

        if (AlightMotionSettings.isFeatureActive(AlightMotionPatchFeature.PRIVACY_RECENTS_SHIELD)) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }

        boolean comfort = AlightMotionSettings.isFeatureActive(AlightMotionPatchFeature.DISPLAY_COMFORT);
        if (comfort && AlightMotionSettings.isKeepAwakeEnabled()) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        if (comfort && AlightMotionSettings.isMaxRefreshEnabled()) {
            try {
                Display disp = Build.VERSION.SDK_INT >= 30 ? activity.getDisplay() : window.getWindowManager().getDefaultDisplay();
                if (disp != null) {
                    Display.Mode cur = disp.getMode(), best = cur;
                    for (Display.Mode m : disp.getSupportedModes()) {
                        if (m.getPhysicalWidth() == cur.getPhysicalWidth() && m.getPhysicalHeight() == cur.getPhysicalHeight()
                                && m.getRefreshRate() > best.getRefreshRate()) best = m;
                    }
                    if (best != null && best.getModeId() != cur.getModeId()) {
                        WindowManager.LayoutParams lp = window.getAttributes();
                        lp.preferredDisplayModeId = best.getModeId();
                        window.setAttributes(lp);
                    }
                }
            } catch (Throwable ignored) {}
        }

        View decor = window.getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;

        int lvl = comfort ? AlightMotionSettings.getDimmerLevel() : 0;
        View dim = root.findViewWithTag(TAG_DIMMER);
        if (lvl <= 0) {
            if (dim != null) root.removeView(dim);
        } else {
            if (dim == null) {
                dim = new View(activity);
                dim.setTag(TAG_DIMMER);
                dim.setClickable(false);
                dim.setFocusable(false);
                dim.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                root.addView(dim, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            }
            int alpha = Math.min(185, (int) (lvl * 2.55f));
            dim.setBackgroundColor(AlightMotionSettings.isDimmerWarm() ? Color.argb(alpha, 24, 14, 4) : Color.argb(alpha, 0, 0, 0));
        }

        View pill = root.findViewWithTag(TAG_PILL);
        boolean showPill = !(activity instanceof AlightMotionSettingsActivity)
                && AlightMotionSettings.isFeatureActive(AlightMotionPatchFeature.FLOATING_PILL_AND_DIAG);
        if (!showPill) {
            if (pill != null) root.removeView(pill);
        } else if (pill == null) {
            attachPill(activity, root);
        }

        if (!(activity instanceof AlightMotionSettingsActivity) && AlightMotionHooks.isCleanPromoClutterActive()) {
            root.post(() -> AlightMotionHooks.filterPromoBanners(root));
        }
    }

    private static void attachPill(Activity activity, ViewGroup root) {
        float d = activity.getResources().getDisplayMetrics().density;
        TextView p = new TextView(activity);
        p.setTag(TAG_PILL);
        p.setText("X0R");
        p.setTextColor(0xFFFFFFFF);
        p.setTextSize(11f);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setGravity(Gravity.CENTER);
        p.setPadding((int) (10 * d), (int) (5 * d), (int) (10 * d), (int) (5 * d));
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xE60B2A25, 0xE600B4D8});
        bg.setCornerRadius(16 * d);
        bg.setStroke((int) Math.max(1f, d), 0x80FFFFFF);
        p.setBackground(bg);
        p.setElevation(8 * d);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.TOP | Gravity.END;
        lp.topMargin = (int) (96 * d);
        lp.rightMargin = (int) (12 * d);
        if (AlightMotionSettings.getPillX() >= 0f && AlightMotionSettings.getPillY() >= 0f) {
            p.setX(AlightMotionSettings.getPillX());
            p.setY(AlightMotionSettings.getPillY());
        }
        final float[] down = new float[2], start = new float[2];
        final boolean[] moved = new boolean[1];
        p.setOnTouchListener((v, ev) -> {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    down[0] = ev.getRawX(); down[1] = ev.getRawY();
                    start[0] = v.getX(); start[1] = v.getY();
                    moved[0] = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = ev.getRawX() - down[0], dy = ev.getRawY() - down[1];
                    if (Math.hypot(dx, dy) > 8 * d) moved[0] = true;
                    if (moved[0]) {
                        v.setX(Math.max(0f, Math.min(root.getWidth() - v.getWidth(), start[0] + dx)));
                        v.setY(Math.max(0f, Math.min(root.getHeight() - v.getHeight(), start[1] + dy)));
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (moved[0]) AlightMotionSettings.setPillPosition(v.getX(), v.getY());
                    else { v.performClick(); AlightMotionRuntime.openSettingsHub(activity); }
                    return true;
                default: return false;
            }
        });
        root.addView(p, lp);
    }
}

package fr.josselinonduty.snapchat.filter;

import android.app.Activity;
import android.graphics.Color;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Global Snapchat visual filter: a non-interactive, click-through tint overlay applied to every
 * Snapchat activity's decor view (warm / cool / night / green). It colors the whole app surface
 * client-side (client-side theme filter) without touching layout or consuming touch events.
 */
public final class GlobalTint {
    private static final String TAG = "SnapTweaksTint";
    private static final String VIEW_TAG = "snaptweaks_global_tint";
    private static volatile int lastLoggedMode = -1;

    private GlobalTint() {}

    public static int colorFor(int mode) {
        switch (mode) {
            case 1: return 0x1CFF9D4D; // warm
            case 2: return 0x1C6BB5FF; // cool
            case 3: return 0x40000000; // night dim
            case 4: return 0x1C57D98B; // green
            default: return 0;
        }
    }

    public static void apply(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        try {
            if (activity.getClass().getName().startsWith("fr.josselinonduty.snapchat.")) return;
            Window w = activity.getWindow();
            if (w == null) return;
            View decor = w.getDecorView();
            applyRenderFilter(decor);
            if (!(decor instanceof ViewGroup)) return;
            ViewGroup root = (ViewGroup) decor;
            int preset = AppTheme.preset();
            int mode = Prefs.getInt(Prefs.GLOBAL_TINT, 0);
            int color = preset != 0 ? AppTheme.overlayColor(preset) : colorFor(mode);
            int logKey = preset != 0 ? 100 + preset : mode;
            View existing = root.findViewWithTag(VIEW_TAG);
            if (color == 0) {
                if (existing != null && existing.getParent() == root) root.removeView(existing);
                if (logKey != lastLoggedMode) {
                    lastLoggedMode = logKey;
                    Log.i(TAG, preset != 0 ? ("cleared preset=" + AppTheme.name(preset)) : "cleared mode=0");
                }
                return;
            }
            if (existing == null) {
                View overlay = new View(activity);
                overlay.setTag(VIEW_TAG);
                overlay.setBackgroundColor(color);
                overlay.setClickable(false);
                overlay.setFocusable(false);
                overlay.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                root.addView(overlay, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            } else {
                existing.setBackgroundColor(color);
            }
            if (logKey != lastLoggedMode) {
                lastLoggedMode = logKey;
                String src = preset != 0 ? ("preset=" + AppTheme.name(preset)) : ("mode=" + mode);
                Log.i(TAG, "applied " + src + " color=#" + Integer.toHexString(color) + " activity=" + activity.getClass().getSimpleName());
            }
        } catch (Throwable ignored) {
        }
    }

    private static volatile int lastFilterLogged = -1;

    /** Global render-level Snapchat theme filter (presets or grayscale / sepia / invert / night blue) via RenderEffect. */
    private static void applyRenderFilter(View decor) {
        if (decor == null) return;
        int preset = AppTheme.preset();
        int mode = Prefs.getInt(Prefs.GLOBAL_FILTER, 0);
        int logKey = preset != 0 ? 100 + preset : mode;
        if (android.os.Build.VERSION.SDK_INT < 31) return;
        try {
            android.graphics.RenderEffect effect = null;
            if (preset != 0 || mode != 0) {
                android.graphics.ColorMatrix cm = new android.graphics.ColorMatrix();
                boolean hasMatrix = false;
                float[] presetMatrix = preset != 0 ? AppTheme.matrix(preset) : null;
                if (preset != 0) {
                    if (presetMatrix != null) {
                        cm.set(presetMatrix);
                        hasMatrix = true;
                    }
                } else {
                    switch (mode) {
                        case 1:
                            cm.setSaturation(0f);
                            hasMatrix = true;
                            break;
                        case 2:
                            cm.set(new float[]{
                                    0.393f, 0.769f, 0.189f, 0f, 0f,
                                    0.349f, 0.686f, 0.168f, 0f, 0f,
                                    0.272f, 0.534f, 0.131f, 0f, 0f,
                                    0f, 0f, 0f, 1f, 0f});
                            hasMatrix = true;
                            break;
                        case 3:
                            cm.set(new float[]{
                                    -1f, 0f, 0f, 0f, 255f,
                                    0f, -1f, 0f, 0f, 255f,
                                    0f, 0f, -1f, 0f, 255f,
                                    0f, 0f, 0f, 1f, 0f});
                            hasMatrix = true;
                            break;
                        case 4:
                            cm.setScale(0.78f, 0.88f, 1.08f, 1f);
                            hasMatrix = true;
                            break;
                        default:
                            break;
                    }
                }
                if (hasMatrix) {
                    android.graphics.ColorMatrixColorFilter cf = new android.graphics.ColorMatrixColorFilter(cm);
                    effect = android.graphics.RenderEffect.createColorFilterEffect(cf);
                }
            }
            decor.setRenderEffect(effect);
            if (logKey != lastFilterLogged) {
                lastFilterLogged = logKey;
                Log.i(TAG, "renderFilter " + (preset != 0 ? ("preset=" + AppTheme.name(preset)) : ("mode=" + mode)));
            }
        } catch (Throwable t) {
            if (logKey != lastFilterLogged) {
                lastFilterLogged = logKey;
                Log.w(TAG, "renderFilter failed " + (preset != 0 ? ("preset=" + AppTheme.name(preset)) : ("mode=" + mode)) + ": " + t);
            }
        }
    }
}

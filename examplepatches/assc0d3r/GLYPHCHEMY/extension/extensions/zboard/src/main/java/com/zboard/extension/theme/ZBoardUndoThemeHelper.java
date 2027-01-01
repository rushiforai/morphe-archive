package com.zboard.extension.theme;

import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

/**
 * High-contrast Undo / Redo theming helper for Dark, OLED, and Light modes.
 * Uses ColorStateList keyed on state_enabled with alpha=1.0f so disabled icons
 * stay readable (#9AA4B2, >= 5.2:1 in Dark Mode) instead of being double-dimmed.
 * Non-destructive: never modifies OnClickListener, clickable, focusable, or enabled.
 */
public final class ZBoardUndoThemeHelper {
    // Dark / OLED / Auto-Dark (white for high visibility)
    public static final int DARK_ENABLED_FG = 0xFFFFFFFF;
    public static final int DARK_DISABLED_FG = 0xFFDCE2EC;
    public static final int DARK_ENABLED_BG = 0xFF2E3440;
    public static final int DARK_DISABLED_BG = 0xFF1F242D;
    public static final int DARK_ENABLED_BORDER = 0x38FFFFFF;
    public static final int DARK_DISABLED_BORDER = 0x1FFFFFFF;

    // Light / Auto-Light
    public static final int LIGHT_ENABLED_FG = 0xFF14171D;
    public static final int LIGHT_DISABLED_FG = 0xFF5E6775;
    public static final int LIGHT_ENABLED_BG = 0xFFE6ECF5;
    public static final int LIGHT_DISABLED_BG = 0xFFF0F3F7;
    public static final int LIGHT_ENABLED_BORDER = 0x1F000000;
    public static final int LIGHT_DISABLED_BORDER = 0x14000000;

    // Subtle idle center suggestion slot highlight (replaces muddy dark rectangle)
    public static final int DARK_IDLE_CENTER_HIGHLIGHT = 0x1AFFFFFF;
    public static final int LIGHT_IDLE_CENTER_HIGHLIGHT = 0x0F000000;

    private static final int[][] STATES = new int[][]{
            new int[]{android.R.attr.state_enabled},
            new int[]{-android.R.attr.state_enabled}
    };

    private ZBoardUndoThemeHelper() {}

    public static ColorStateList createForegroundStateList(boolean isDark) {
        int[] colors = isDark
                ? new int[]{DARK_ENABLED_FG, DARK_DISABLED_FG}
                : new int[]{LIGHT_ENABLED_FG, LIGHT_DISABLED_FG};
        return new ColorStateList(STATES, colors);
    }

    public static void applyRecursive(View root, boolean isDark) {
        if (root == null || isEmojiOrMediaView(root)) return;
        try {
            if (isUndoOrRedoView(root)) {
                styleUndoView(root, isDark);
            }
            if (root instanceof ViewGroup vg) {
                for (int i = 0, n = vg.getChildCount(); i < n; i++) {
                    applyRecursive(vg.getChildAt(i), isDark);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Walks {@code scanRoot} and forces crisp white/dark text & icons on any header/candidate/
     * suggestion/clipboard strip AND on any view located in the top 26% header band of {@code boundsRef}.
     */
    public static void forceTopStripContrast(View scanRoot, View boundsRef, boolean isDark) {
        if (scanRoot == null) return;
        View ref = boundsRef != null ? boundsRef : scanRoot;
        int refH = ref.getHeight();
        int[] refLoc = new int[2];
        if (refH > 0) ref.getLocationInWindow(refLoc);
        forceTopStripRecursive(scanRoot, isDark, refLoc[1], refH);
    }

    public static void forceTopStripContrast(View root, boolean isDark) {
        forceTopStripContrast(root, root, isDark);
    }

    private static void forceTopStripRecursive(View view, boolean isDark, int rootTopY, int rootH) {
        if (view == null || "zboard_calc_center_pill".equals(view.getTag())) return;
        if (isDividerView(view) || isEmojiOrMediaView(view)) return;
        try {
            Object rawTag = view.getTag();
            if (rawTag instanceof String tag) {
                String lower = tag.toLowerCase();
                if (lower.contains("header") || lower.contains("candidate")
                        || lower.contains("suggestion") || lower.contains("proactive")
                        || lower.contains("clipboard")) {
                    forceHeaderContrast(view, isDark);
                    return;
                }
            }
            if (rootH > 0 && view.getVisibility() == View.VISIBLE
                    && (view instanceof TextView || view instanceof ImageView)) {
                int[] loc = new int[2];
                view.getLocationInWindow(loc);
                int relBottom = (loc[1] + view.getHeight()) - rootTopY;
                if (relBottom > 0 && relBottom <= rootH * 0.26f) {
                    forceHeaderContrast(view, isDark);
                    return;
                }
            }
            if (view instanceof ViewGroup vg) {
                for (int i = 0, n = vg.getChildCount(); i < n; i++) {
                    forceTopStripRecursive(vg.getChildAt(i), isDark, rootTopY, rootH);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** Forces crisp white/dark text and icon tint on all header/suggestion/action children. */
    public static void forceHeaderContrast(View view, boolean isDark) {
        if (view == null) return;
        int solidColor = isDark ? DARK_ENABLED_FG : LIGHT_ENABLED_FG;
        try {
            if ("zboard_calc_center_pill".equals(view.getTag()) || isDividerView(view) || isEmojiOrMediaView(view)) return;
            if (view.getAlpha() < 0.99f) {
                view.setAlpha(1.0f);
            }
            if (view instanceof TextView tv) {
                if (tv.getCurrentTextColor() != solidColor) {
                    tv.setTextColor(solidColor);
                    tv.getPaint().setColor(solidColor);
                }
                if (tv.getText() instanceof android.text.Spannable sp) {
                    android.text.style.ForegroundColorSpan[] spans = sp.getSpans(0, sp.length(), android.text.style.ForegroundColorSpan.class);
                    for (android.text.style.ForegroundColorSpan s : spans) {
                        sp.removeSpan(s);
                    }
                }
            } else if (view instanceof ImageView iv) {
                Drawable d = iv.getDrawable();
                // Never tint BitmapDrawable (color emojis, stickers, GIFs, clipboard thumbnails)
                if (d instanceof android.graphics.drawable.BitmapDrawable) return;
                ColorStateList curTint = iv.getImageTintList();
                if (curTint == null || curTint.getDefaultColor() != solidColor || iv.getImageTintMode() != PorterDuff.Mode.SRC_IN) {
                    if (d != null) d.clearColorFilter();
                    iv.clearColorFilter();
                    iv.setImageTintMode(PorterDuff.Mode.SRC_IN);
                    iv.setImageTintList(ColorStateList.valueOf(solidColor));
                }
            } else if (view instanceof ViewGroup vg) {
                for (int i = 0, n = vg.getChildCount(); i < n; i++) {
                    forceHeaderContrast(vg.getChildAt(i), isDark);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean isEmojiOrMediaView(View v) {
        if (v == null) return false;
        if (v instanceof ImageView iv
                && iv.getDrawable() instanceof android.graphics.drawable.BitmapDrawable) return true;
        if (v instanceof TextView tv && tv.getText() != null) {
            String text = tv.getText().toString();
            for (int i = 0; i < text.length(); ) {
                int cp = text.codePointAt(i);
                if (cp >= 0x1F000 || (cp >= 0x2600 && cp <= 0x27BF)) {
                    return true;
                }
                i += Character.charCount(cp);
            }
        }
        String cls = v.getClass().getName().toLowerCase();
        if (cls.contains("emoji") || cls.contains("sticker") || cls.contains("gif") || cls.contains("fastaccess")) {
            return true;
        }
        Object rawTag = v.getTag();
        if (rawTag instanceof String tag) {
            String lower = tag.toLowerCase();
            if (lower.contains("emoji") || lower.contains("sticker") || lower.contains("gif") || lower.contains("fast_access")) {
                return true;
            }
        }
        int id = v.getId();
        if (id != View.NO_ID) {
            try {
                String entry = v.getResources().getResourceEntryName(id).toLowerCase();
                if (entry.contains("emoji") || entry.contains("sticker") || entry.contains("gif") || entry.contains("fast_access")) {
                    return true;
                }
            } catch (Resources.NotFoundException ignored) {
            }
        }
        return false;
    }

    private static boolean isDividerView(View v) {
        if (v instanceof ImageView && v.getHeight() > 0 && v.getHeight() <= 6 && v.getWidth() > v.getHeight() * 8) {
            return true;
        }
        Object rawTag = v.getTag();
        if (rawTag instanceof String tag) {
            String lower = tag.toLowerCase();
            return lower.contains("divider") || lower.contains("separator");
        }
        return false;
    }

    private static boolean isUndoOrRedoView(View v) {
        CharSequence desc = v.getContentDescription();
        if (desc != null) {
            String d = desc.toString().toLowerCase();
            if (isActionLabel(d)) return true;
        }
        if (v instanceof TextView tv && tv.getText() != null) {
            String t = tv.getText().toString().trim().toLowerCase();
            if (t.equals("undo") || t.equals("redo") || t.equals("paste")
                    || t.equals("copy") || t.equals("cut") || t.equals("select all")) {
                return true;
            }
        }
        int id = v.getId();
        if (id != View.NO_ID) {
            try {
                String entry = v.getResources().getResourceEntryName(id).toLowerCase();
                if (isActionLabel(entry)) return true;
            } catch (Resources.NotFoundException ignored) {
            }
        }
        return false;
    }

    private static boolean isActionLabel(String s) {
        return s.contains("undo") || s.contains("redo")
                || s.contains("paste") || s.contains("copy") || s.contains("cut");
    }

    private static void styleUndoView(View v, boolean isDark) {
        int solidColor = isDark ? DARK_ENABLED_FG : LIGHT_ENABLED_FG;
        // Prevent double-dimming on both the view and its immediate pill container (no-op if already 1.0f)
        if (v.getAlpha() < 0.99f) {
            v.setAlpha(1.0f);
        }
        if (v.getParent() instanceof View parent && parent.getAlpha() < 0.99f) {
            parent.setAlpha(1.0f);
        }

        if (v instanceof ImageView iv) {
            Drawable d = iv.getDrawable();
            if (d instanceof android.graphics.drawable.BitmapDrawable) return;
            ColorStateList curTint = iv.getImageTintList();
            if (curTint == null || curTint.getDefaultColor() != solidColor || iv.getImageTintMode() != PorterDuff.Mode.SRC_IN) {
                if (d != null) d.clearColorFilter();
                iv.clearColorFilter();
                iv.setImageTintMode(PorterDuff.Mode.SRC_IN);
                iv.setImageTintList(ColorStateList.valueOf(solidColor));
            }
        }

        if (v instanceof TextView tv) {
            if (tv.getCurrentTextColor() != solidColor) {
                tv.setTextColor(solidColor);
            }
            if (tv.getText() instanceof android.text.Spannable sp) {
                android.text.style.ForegroundColorSpan[] spans = sp.getSpans(0, sp.length(), android.text.style.ForegroundColorSpan.class);
                for (android.text.style.ForegroundColorSpan s : spans) {
                    sp.removeSpan(s);
                }
            }
            ColorStateList fg = ColorStateList.valueOf(solidColor);
            for (Drawable d : tv.getCompoundDrawablesRelative()) {
                if (d != null) d.mutate().setTintList(fg);
            }
            for (Drawable d : tv.getCompoundDrawables()) {
                if (d != null) d.mutate().setTintList(fg);
            }
        }
    }
}

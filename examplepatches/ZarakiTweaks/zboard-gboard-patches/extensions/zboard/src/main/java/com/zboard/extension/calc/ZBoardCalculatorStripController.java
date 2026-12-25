package com.zboard.extension.calc;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.TextView;

import com.zboard.extension.drawable.ZBoardCalcCapsuleDrawable;
import com.zboard.extension.theme.ZBoardCorrectionThemeHelper;

/**
 * Manages the reusable "zboard_calc_center_pill" full-stadium capsule inside the
 * recommendation/correction strip using ZBoardCalcCapsuleDrawable (AGSL SDF contour glow
 * on API 33+ with 4-pass Canvas fallback on API 29-32).
 *
 * Uses a 3-tier anchor strategy so the pill centers cleanly over the middle suggestion slot
 * (| I |) without mutating or removing Gboard's native RecyclerView children.
 */
public final class ZBoardCalculatorStripController {
    public static final String CHIP_TAG = "zboard_calc_center_pill";
    private static int sHookHits = 0;
    private static String sLastTail = "";
    private static String sLastResult = "none";
    private static String sAnchorInfo = "NOT FOUND";
    private static Runnable sResetCopyRunnable;

    private ZBoardCalculatorStripController() {}

    public static int getHookHits() { return sHookHits; }
    public static String getLastTail() { return sLastTail; }
    public static String getLastResult() { return sLastResult; }
    public static String getAnchorInfo() { return sAnchorInfo; }

    public static boolean isSensitiveField(EditorInfo info) {
        if (info == null) return false;
        int variation = info.inputType & InputType.TYPE_MASK_VARIATION;
        int cls = info.inputType & InputType.TYPE_MASK_CLASS;
        if (cls == InputType.TYPE_CLASS_TEXT) {
            return variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
        }
        if (cls == InputType.TYPE_CLASS_NUMBER) {
            return variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        }
        return false;
    }

    public static void hideIfPresent(ViewGroup strip) {
        if (strip == null) return;
        try {
            ViewGroup host = findSafeOverlayHost(strip);
            View existing = host != null ? host.findViewWithTag(CHIP_TAG) : strip.findViewWithTag(CHIP_TAG);
            if (existing != null) {
                existing.animate().cancel();
                cancelResetCopyRunnable(existing);
                if (existing.getVisibility() != View.GONE) {
                    existing.setClickable(false);
                    existing.setVisibility(View.GONE);
                }
            }
            restoreStripSiblings(strip);
            sLastTail = "";
            sLastResult = "none";
        } catch (Throwable ignored) {
        }
    }

    public static void updateStrip(ViewGroup strip, InputConnection ic, EditorInfo info,
                                   boolean enabled, boolean showEqualsPrefix, boolean contourEnabled,
                                   boolean shimmerEnabled, int tier, int accentColor,
                                   ZBoardCorrectionThemeHelper.Palette palette) {
        if (strip == null) return;
        sHookHits++;
        try {
            ViewGroup host = findSafeOverlayHost(strip);
            View existing = host != null ? host.findViewWithTag(CHIP_TAG) : strip.findViewWithTag(CHIP_TAG);
            if (!enabled || ic == null || isSensitiveField(info) || strip.getVisibility() != View.VISIBLE) {
                sLastTail = isSensitiveField(info) ? "••••" : "";
                sLastResult = "none";
                restoreStripSiblings(strip);
                if (existing != null && existing.getVisibility() != View.GONE) {
                    existing.animate().cancel();
                    existing.setClickable(false);
                    existing.setVisibility(View.GONE);
                }
                return;
            }

            CharSequence before = ic.getTextBeforeCursor(64, 0);
            String tailStr = before == null ? "" : before.toString();
            String shortTail = tailStr.length() > 24 ? tailStr.substring(tailStr.length() - 24) : tailStr;
            if (shortTail.equals(sLastTail) && existing != null) {
                // Fast exit when text didn't change — still re-hide overlapping strip items if Gboard re-bound
                if (existing.getVisibility() == View.VISIBLE) {
                    hideCenterStripSiblings(strip, existing);
                }
                return;
            }
            sLastTail = shortTail;

            ZBoardCalculatorEngine.CalcResult result = ZBoardCalculatorEngine.evaluateTrailing(tailStr);
            if (result == null) {
                sLastResult = "none";
                restoreStripSiblings(strip);
                if (existing != null && existing.getVisibility() != View.GONE) {
                    existing.animate().cancel();
                    existing.setClickable(false);
                    existing.setVisibility(View.GONE);
                }
                return;
            }

            sLastResult = result.formattedValue;
            sAnchorInfo = "Tier 3 (" + strip.getWidth() + "x" + strip.getHeight() + "px)";

            if (host == null) return;
            float d = strip.getResources().getDisplayMetrics().density;
            TextView chip = existing instanceof TextView ? (TextView) existing : createCapsule(host.getContext(), d);
            boolean newlyAdded = false;
            if (chip.getParent() == null) {
                if (host instanceof android.widget.FrameLayout) {
                    android.widget.FrameLayout.LayoutParams flp = new android.widget.FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            Gravity.TOP | Gravity.CENTER_HORIZONTAL);
                    chip.setLayoutParams(flp);
                }
                host.addView(chip);
                newlyAdded = true;
            }

            ZBoardCalcCapsuleDrawable bg = chip.getBackground() instanceof ZBoardCalcCapsuleDrawable
                    ? (ZBoardCalcCapsuleDrawable) chip.getBackground()
                    : new ZBoardCalcCapsuleDrawable(d);
            boolean isOled = palette == ZBoardCorrectionThemeHelper.OLED_BLACK;
            bg.configure(palette.isDark, isOled, accentColor, tier, contourEnabled, shimmerEnabled);
            if (chip.getBackground() != bg) {
                chip.setBackground(bg);
            }
            int textColor = bg.getRecommendedTextColor();
            if (chip.getCurrentTextColor() != textColor) {
                chip.setTextColor(textColor);
            }
            if (newlyAdded) {
                chip.setElevation(24f * d);
                chip.setTranslationZ(24f * d);
                int padPx = Math.round(bg.getGlowPadPx());
                chip.setPadding(padPx + Math.round(16f * d), padPx + Math.round(4f * d),
                        padPx + Math.round(16f * d), padPx + Math.round(4f * d));
            }

            final String display = showEqualsPrefix ? "= " + result.formattedValue : result.formattedValue;
            final boolean changed = !display.contentEquals(chip.getText() == null ? "" : chip.getText());
            if (changed) {
                chip.setText(display);
            }
            boolean wasHidden = chip.getVisibility() != View.VISIBLE;
            if (wasHidden) {
                chip.setClickable(true);
                chip.setVisibility(View.VISIBLE);
                chip.bringToFront();
            }
            hideCenterStripSiblings(strip, chip);
            positionOverCenter(chip, strip, host);
            if (changed || wasHidden) {
                cancelResetCopyRunnable(chip);
                bg.triggerShimmerOnce();
                strip.post(() -> {
                    if (chip.getVisibility() == View.VISIBLE) {
                        hideCenterStripSiblings(strip, chip);
                    }
                });
            }

            final String expr = result.sourceExpression;
            final String val = result.formattedValue;
            chip.setOnClickListener(v -> {
                cancelResetCopyRunnable(chip);
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                ic.deleteSurroundingText(result.sourceLength, 0);
                ic.commitText(val, 1);
                chip.animate().alpha(0f).setDuration(110L).withEndAction(() -> {
                    chip.setAlpha(1f);
                    chip.setVisibility(View.GONE);
                    restoreStripSiblings(strip);
                }).start();
            });
            chip.setOnLongClickListener(v -> {
                ClipboardManager cm = (ClipboardManager) v.getContext().getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("Z-Board Calculator", val));
                }
                v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                cancelResetCopyRunnable(chip);
                chip.setText("Copied " + val);
                bg.triggerShimmerOnce();
                sResetCopyRunnable = () -> {
                    sResetCopyRunnable = null;
                    if (chip.getVisibility() == View.VISIBLE && val.equals(sLastResult)) {
                        chip.setText(display);
                    }
                };
                chip.postDelayed(sResetCopyRunnable, 900L);
                return true;
            });
        } catch (Throwable t) {
            Log.e("ZBoardCalc", "Calculator strip update failed", t);
        }
    }

    private static void cancelResetCopyRunnable(View chip) {
        if (sResetCopyRunnable != null) {
            if (chip != null) {
                chip.removeCallbacks(sResetCopyRunnable);
            }
            sResetCopyRunnable = null;
        }
    }

    private static void hideCenterStripSiblings(ViewGroup strip, View chip) {
        int[] stripLoc = new int[2];
        strip.getLocationInWindow(stripLoc);
        int stripW = strip.getWidth();
        if (stripW <= 0) return;
        float leftBound = stripLoc[0] + stripW * 0.08f;
        float rightBound = stripLoc[0] + stripW * 0.92f;
        hideCenterRecursive(strip, chip, leftBound, rightBound);
    }

    private static void hideCenterRecursive(ViewGroup group, View chip, float leftBound, float rightBound) {
        int[] loc = new int[2];
        for (int i = 0, n = group.getChildCount(); i < n; i++) {
            View child = group.getChildAt(i);
            if (child == chip || CHIP_TAG.equals(child.getTag())) continue;
            if (child.getVisibility() != View.VISIBLE || child.getWidth() <= 0) continue;
            child.getLocationInWindow(loc);
            int cl = loc[0];
            int cr = cl + child.getWidth();
            // Skip outer left toolbox & right mic buttons
            boolean isOuterEdge = cr <= leftBound || cl >= rightBound;
            if (isOuterEdge) continue;
            boolean fitsInsideCenter = cl >= leftBound && cr <= rightBound;
            if (fitsInsideCenter) {
                child.setTag(0x7A626301, Boolean.TRUE);
                child.setVisibility(View.INVISIBLE);
            } else if (child instanceof ViewGroup sub) {
                hideCenterRecursive(sub, chip, leftBound, rightBound);
            } else {
                // Leaf view straddling the center zone (e.g. Stickers icon): hide it too
                child.setTag(0x7A626301, Boolean.TRUE);
                child.setVisibility(View.INVISIBLE);
            }
        }
    }

    private static void restoreStripSiblings(ViewGroup strip) {
        for (int i = 0, n = strip.getChildCount(); i < n; i++) {
            View child = strip.getChildAt(i);
            if (Boolean.TRUE.equals(child.getTag(0x7A626301))) {
                child.setTag(0x7A626301, null);
                child.setVisibility(View.VISIBLE);
            }
            if (child instanceof ViewGroup sub) {
                restoreStripSiblings(sub);
            }
        }
    }

    private static ViewGroup findSafeOverlayHost(ViewGroup strip) {
        View cur = strip;
        while (cur != null) {
            if (cur instanceof android.widget.FrameLayout || cur instanceof android.widget.RelativeLayout) {
                String cls = cur.getClass().getName();
                if (!cls.contains("RecyclerView") && !(cur instanceof android.widget.AdapterView)) {
                    return (ViewGroup) cur;
                }
            }
            if (!(cur.getParent() instanceof View)) break;
            cur = (View) cur.getParent();
        }
        String stripCls = strip.getClass().getName();
        if (!stripCls.contains("RecyclerView") && !(strip instanceof android.widget.AdapterView)) {
            return strip;
        }
        return null;
    }

    private static void positionOverCenter(TextView chip, ViewGroup strip, ViewGroup host) {
        if (chip == null || strip == null || host == null) return;
        if (host == strip) {
            chip.setTranslationX(0f);
            chip.setTranslationY(0f);
            return;
        }
        Runnable align = () -> {
            try {
                int[] stripLoc = new int[2];
                int[] hostLoc = new int[2];
                strip.getLocationInWindow(stripLoc);
                host.getLocationInWindow(hostLoc);
                chip.measure(
                        View.MeasureSpec.makeMeasureSpec(strip.getWidth(), View.MeasureSpec.AT_MOST),
                        View.MeasureSpec.makeMeasureSpec(strip.getHeight(), View.MeasureSpec.AT_MOST));
                int cw = chip.getMeasuredWidth() > 0 ? chip.getMeasuredWidth() : chip.getWidth();
                int ch = chip.getMeasuredHeight() > 0 ? chip.getMeasuredHeight() : chip.getHeight();
                if (cw <= 0 || ch <= 0 || strip.getWidth() <= 0 || strip.getHeight() <= 0) return;
                float targetX;
                if (host instanceof android.widget.FrameLayout) {
                    float hostCenterX = hostLoc[0] + host.getWidth() * 0.5f;
                    float stripCenterX = stripLoc[0] + strip.getWidth() * 0.5f;
                    targetX = stripCenterX - hostCenterX;
                } else {
                    targetX = (stripLoc[0] - hostLoc[0]) + (strip.getWidth() - cw) * 0.5f;
                }
                float targetY = (stripLoc[1] - hostLoc[1]) + (strip.getHeight() - ch) * 0.5f;
                if (Math.abs(chip.getTranslationX() - targetX) > 0.5f) {
                    chip.setTranslationX(targetX);
                }
                if (Math.abs(chip.getTranslationY() - targetY) > 0.5f) {
                    chip.setTranslationY(targetY);
                }
            } catch (Throwable ignored) {
            }
        };
        align.run();
    }

    private static TextView createCapsule(Context context, float d) {
        TextView tv = new TextView(context);
        tv.setTag(CHIP_TAG);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setIncludeFontPadding(false);
        tv.setTextSize(14f);
        tv.setMinWidth(Math.round(68f * d));
        ViewGroup.MarginLayoutParams lp = new ViewGroup.MarginLayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.leftMargin = Math.round(4f * d);
        lp.rightMargin = Math.round(4f * d);
        tv.setLayoutParams(lp);
        return tv;
    }
}

package dev.jason.gboardpatches.extension.toprownumberhints;

import android.content.Context;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import dev.jason.gboardpatches.extension.longpressquickactions.GboardLongPressQuickActionsReflectionHandles;
import dev.jason.gboardpatches.extension.longpressquickactions.GboardLongPressQuickActionsRuntime;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Controls visibility of native top-row 0..9 digit corner hints on single-letter keys:
 * when disabled (default), behaves like stock Gboard and keeps native digit hints visible;
 * when enabled, hides native Gboard digit hints (GONE) and vertically centers the primary
 * letter label inside the keycap without altering number-row keys or symbol hints on other rows.
 */
public final class GboardTopRowNumberHintsRuntime {
    private static final String TAG = "GboardPatches";
    private static final String LOG_PREFIX = "[gboard-top-row-number-hints] ";
    private static final String HINT_VIEW_TAG = "gboard_patches_top_row_number_hint";

    private static final AtomicInteger ERROR_LOG_COUNT = new AtomicInteger();
    private static final Set<TextView> HIDDEN_NATIVE_HINTS =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final Map<TextView, SavedPrimaryLayout> CENTERED_PRIMARY_LABELS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private GboardTopRowNumberHintsRuntime() {
    }

    public static void afterSoftKeyBind(View softKeyView) {
        if (!(softKeyView instanceof ViewGroup group)) {
            return;
        }
        TextView existingHint = findHintView(group);
        hideHint(existingHint);
        try {
            Context context = group.getContext();
            boolean hideHints = GboardTopRowNumberHintsSettings.isEnabled(context);
            if (!hideHints) {
                restoreNativeHints(group);
                return;
            }

            ClassLoader classLoader = group.getClass().getClassLoader();
            GboardLongPressQuickActionsReflectionHandles handles =
                    GboardLongPressQuickActionsRuntime.reflectionHandles(classLoader);
            Object metadata = handles.extractSoftKeyMetadata(group);
            if (metadata == null) {
                restoreNativeHints(group);
                return;
            }
            String pressText = handles.extractPressText(metadata);
            if (!isSingleLetterKey(pressText)) {
                restoreNativeHints(group);
                return;
            }
            String digit = extractLongPressDigit(handles, metadata);
            if (digit == null) {
                restoreNativeHints(group);
                return;
            }

            hideNativeDigitHintsAndCenter(group, digit, pressText);
        } catch (Throwable throwable) {
            restoreNativeHints(group);
            if (ERROR_LOG_COUNT.getAndIncrement() < 5) {
                Log.w(TAG, LOG_PREFIX + "hint bind failed", throwable);
            }
        }
    }

    private static void hideNativeDigitHintsAndCenter(
            ViewGroup group, String digit, String pressText) {
        int count = group.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = group.getChildAt(i);
            if (child == null || HINT_VIEW_TAG.equals(child.getTag())) {
                continue;
            }
            if (child instanceof TextView tv) {
                CharSequence rawText = tv.getText();
                String trimmed = rawText == null ? "" : rawText.toString().trim();
                if (trimmed.equals(digit) || isSingleDigit(trimmed)) {
                    restorePrimaryLabel(tv);
                    if (tv.getVisibility() == View.VISIBLE) {
                        HIDDEN_NATIVE_HINTS.add(tv);
                        tv.setVisibility(View.GONE);
                    } else if (tv.getVisibility() == View.INVISIBLE && HIDDEN_NATIVE_HINTS.contains(tv)) {
                        tv.setVisibility(View.GONE);
                    }
                } else if (trimmed.equalsIgnoreCase(pressText)) {
                    if (HIDDEN_NATIVE_HINTS.remove(tv)) {
                        tv.setVisibility(View.VISIBLE);
                    }
                    centerPrimaryLabel(tv);
                } else {
                    if (HIDDEN_NATIVE_HINTS.remove(tv)) {
                        tv.setVisibility(View.VISIBLE);
                    }
                    restorePrimaryLabel(tv);
                }
            } else if (child instanceof ViewGroup nested) {
                hideNativeDigitHintsAndCenter(nested, digit, pressText);
            }
        }
    }

    private static void centerPrimaryLabel(TextView tv) {
        if (!CENTERED_PRIMARY_LABELS.containsKey(tv)) {
            CENTERED_PRIMARY_LABELS.put(tv, SavedPrimaryLayout.capture(tv));
        }
        if (tv.getGravity() != Gravity.CENTER) {
            tv.setGravity(Gravity.CENTER);
        }
        int padTop = tv.getPaddingTop();
        int padBottom = tv.getPaddingBottom();
        int symPad = Math.min(padTop, padBottom);
        if (padTop != symPad || padBottom != symPad) {
            tv.setPadding(tv.getPaddingLeft(), symPad, tv.getPaddingRight(), symPad);
        }
        ViewGroup.LayoutParams lp = tv.getLayoutParams();
        if (lp == null) {
            return;
        }
        boolean lpChanged = false;
        if (lp instanceof ViewGroup.MarginLayoutParams mlp) {
            int symMargin = Math.min(mlp.topMargin, mlp.bottomMargin);
            if (mlp.topMargin != symMargin || mlp.bottomMargin != symMargin) {
                mlp.topMargin = symMargin;
                mlp.bottomMargin = symMargin;
                lpChanged = true;
            }
        }
        if (lp instanceof FrameLayout.LayoutParams flp && flp.gravity != Gravity.CENTER) {
            flp.gravity = Gravity.CENTER;
            lpChanged = true;
        } else if (lp instanceof LinearLayout.LayoutParams llp && llp.gravity != Gravity.CENTER) {
            llp.gravity = Gravity.CENTER;
            lpChanged = true;
        } else if (lp instanceof RelativeLayout.LayoutParams rlp) {
            int[] rules = rlp.getRules();
            if (rules[RelativeLayout.ALIGN_PARENT_TOP] != 0
                    || rules[RelativeLayout.ALIGN_PARENT_BOTTOM] != 0
                    || rules[RelativeLayout.BELOW] != 0
                    || rules[RelativeLayout.ABOVE] != 0
                    || rules[RelativeLayout.CENTER_IN_PARENT] == 0) {
                rlp.removeRule(RelativeLayout.ALIGN_PARENT_TOP);
                rlp.removeRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
                rlp.removeRule(RelativeLayout.BELOW);
                rlp.removeRule(RelativeLayout.ABOVE);
                rlp.addRule(RelativeLayout.CENTER_IN_PARENT, RelativeLayout.TRUE);
                lpChanged = true;
            }
        }
        if (lpChanged) {
            tv.setLayoutParams(lp);
        }
    }

    private static void restorePrimaryLabel(TextView tv) {
        SavedPrimaryLayout saved = CENTERED_PRIMARY_LABELS.remove(tv);
        if (saved == null) {
            return;
        }
        saved.restore(tv);
    }

    private static void restoreNativeHints(ViewGroup group) {
        int count = group.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = group.getChildAt(i);
            if (child == null || HINT_VIEW_TAG.equals(child.getTag())) {
                continue;
            }
            if (child instanceof TextView tv) {
                if (HIDDEN_NATIVE_HINTS.remove(tv)) {
                    int vis = tv.getVisibility();
                    if (vis == View.INVISIBLE || vis == View.GONE) {
                        tv.setVisibility(View.VISIBLE);
                    }
                }
                restorePrimaryLabel(tv);
            } else if (child instanceof ViewGroup nested) {
                restoreNativeHints(nested);
            }
        }
    }

    private static final class SavedPrimaryLayout {
        final int gravity;
        final int padLeft;
        final int padTop;
        final int padRight;
        final int padBottom;
        final boolean hasMargins;
        final int marginTop;
        final int marginBottom;
        final int frameGravity;
        final int linearGravity;
        final int[] relRules;

        SavedPrimaryLayout(
                int gravity,
                int padLeft,
                int padTop,
                int padRight,
                int padBottom,
                boolean hasMargins,
                int marginTop,
                int marginBottom,
                int frameGravity,
                int linearGravity,
                int[] relRules) {
            this.gravity = gravity;
            this.padLeft = padLeft;
            this.padTop = padTop;
            this.padRight = padRight;
            this.padBottom = padBottom;
            this.hasMargins = hasMargins;
            this.marginTop = marginTop;
            this.marginBottom = marginBottom;
            this.frameGravity = frameGravity;
            this.linearGravity = linearGravity;
            this.relRules = relRules;
        }

        static SavedPrimaryLayout capture(TextView tv) {
            ViewGroup.LayoutParams lp = tv.getLayoutParams();
            boolean hasMargins = lp instanceof ViewGroup.MarginLayoutParams;
            int mt = hasMargins ? ((ViewGroup.MarginLayoutParams) lp).topMargin : 0;
            int mb = hasMargins ? ((ViewGroup.MarginLayoutParams) lp).bottomMargin : 0;
            int fg = lp instanceof FrameLayout.LayoutParams flp ? flp.gravity : -1;
            int lg = lp instanceof LinearLayout.LayoutParams llp ? llp.gravity : -1;
            int[] rr = lp instanceof RelativeLayout.LayoutParams rlp ? rlp.getRules().clone() : null;
            return new SavedPrimaryLayout(
                    tv.getGravity(),
                    tv.getPaddingLeft(),
                    tv.getPaddingTop(),
                    tv.getPaddingRight(),
                    tv.getPaddingBottom(),
                    hasMargins,
                    mt,
                    mb,
                    fg,
                    lg,
                    rr);
        }

        void restore(TextView tv) {
            tv.setGravity(gravity);
            tv.setPadding(padLeft, padTop, padRight, padBottom);
            ViewGroup.LayoutParams lp = tv.getLayoutParams();
            if (lp == null) {
                return;
            }
            boolean changed = false;
            if (hasMargins && lp instanceof ViewGroup.MarginLayoutParams mlp) {
                if (mlp.topMargin != marginTop || mlp.bottomMargin != marginBottom) {
                    mlp.topMargin = marginTop;
                    mlp.bottomMargin = marginBottom;
                    changed = true;
                }
            }
            if (lp instanceof FrameLayout.LayoutParams flp && flp.gravity != frameGravity) {
                flp.gravity = frameGravity;
                changed = true;
            } else if (lp instanceof LinearLayout.LayoutParams llp && llp.gravity != linearGravity) {
                llp.gravity = linearGravity;
                changed = true;
            } else if (relRules != null && lp instanceof RelativeLayout.LayoutParams rlp) {
                int[] restoreKeys = {
                        RelativeLayout.ALIGN_PARENT_TOP,
                        RelativeLayout.ALIGN_PARENT_BOTTOM,
                        RelativeLayout.BELOW,
                        RelativeLayout.ABOVE,
                        RelativeLayout.CENTER_IN_PARENT
                };
                for (int rule : restoreKeys) {
                    if (rule < relRules.length) {
                        int val = relRules[rule];
                        if (val == 0) {
                            rlp.removeRule(rule);
                        } else {
                            rlp.addRule(rule, val);
                        }
                    }
                }
                changed = true;
            }
            if (changed) {
                tv.setLayoutParams(lp);
            }
        }
    }

    private static boolean isSingleLetterKey(String pressText) {
        if (pressText == null || pressText.isEmpty()) {
            return false;
        }
        int cp = pressText.codePointAt(0);
        return Character.charCount(cp) == pressText.length() && Character.isLetter(cp);
    }

    private static boolean isSingleDigit(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        int cp = value.codePointAt(0);
        return Character.charCount(cp) == value.length() && Character.isDigit(cp);
    }

    private static String extractLongPressDigit(
            GboardLongPressQuickActionsReflectionHandles handles,
            Object metadata) throws Throwable {
        Object longPressAction = handles.extractLongPressAction(metadata);
        if (longPressAction == null) {
            return null;
        }
        Object[] entries = handles.extractLongPressEntries(longPressAction);
        for (Object entry : entries) {
            if (entry == null) {
                continue;
            }
            Object payload = handles.extractEntryPayload(entry);
            if (payload instanceof CharSequence cs && cs.length() == 1) {
                char c = cs.charAt(0);
                if (Character.isDigit(c)) {
                    return String.valueOf(c);
                }
            }
        }
        return null;
    }

    private static TextView findHintView(ViewGroup group) {
        int count = group.getChildCount();
        for (int i = count - 1; i >= 0; i--) {
            View child = group.getChildAt(i);
            if (child instanceof TextView tv && HINT_VIEW_TAG.equals(child.getTag())) {
                return tv;
            }
        }
        return null;
    }

    private static void hideHint(TextView hintView) {
        if (hintView != null && hintView.getVisibility() != View.GONE) {
            hintView.setVisibility(View.GONE);
        }
    }
}

package dev.jason.gboardpatches.extension.toprownumberhints;

import android.content.Context;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import dev.jason.gboardpatches.extension.longpressquickactions.GboardLongPressQuickActionsReflectionHandles;
import dev.jason.gboardpatches.extension.longpressquickactions.GboardLongPressQuickActionsRuntime;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Controls visibility of native top-row 0..9 digit corner hints on single-letter keys:
 * when disabled (default), behaves like stock Gboard and keeps native digit hints visible;
 * when enabled, hides native Gboard digit hints on those letter keys without altering
 * primary letter labels, number-row keys, or symbol hints on other rows.
 */
public final class GboardTopRowNumberHintsRuntime {
    private static final String TAG = "GboardPatches";
    private static final String LOG_PREFIX = "[gboard-top-row-number-hints] ";
    private static final String HINT_VIEW_TAG = "gboard_patches_top_row_number_hint";

    private static final AtomicInteger ERROR_LOG_COUNT = new AtomicInteger();
    private static final Set<TextView> HIDDEN_NATIVE_HINTS =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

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

            hideNativeDigitHints(group, digit);
        } catch (Throwable throwable) {
            restoreNativeHints(group);
            if (ERROR_LOG_COUNT.getAndIncrement() < 5) {
                Log.w(TAG, LOG_PREFIX + "hint bind failed", throwable);
            }
        }
    }

    private static void hideNativeDigitHints(ViewGroup group, String digit) {
        int count = group.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = group.getChildAt(i);
            if (child == null || HINT_VIEW_TAG.equals(child.getTag())) {
                continue;
            }
            if (child instanceof TextView tv) {
                CharSequence text = tv.getText();
                if (text != null && text.toString().trim().equals(digit)) {
                    if (tv.getVisibility() == View.VISIBLE) {
                        HIDDEN_NATIVE_HINTS.add(tv);
                        tv.setVisibility(View.INVISIBLE);
                    }
                } else if (HIDDEN_NATIVE_HINTS.remove(tv)) {
                    tv.setVisibility(View.VISIBLE);
                }
            } else if (child instanceof ViewGroup nested) {
                hideNativeDigitHints(nested, digit);
            }
        }
    }

    private static void restoreNativeHints(ViewGroup group) {
        int count = group.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = group.getChildAt(i);
            if (child == null || HINT_VIEW_TAG.equals(child.getTag())) {
                continue;
            }
            if (child instanceof TextView tv) {
                if (HIDDEN_NATIVE_HINTS.remove(tv) && tv.getVisibility() == View.INVISIBLE) {
                    tv.setVisibility(View.VISIBLE);
                }
            } else if (child instanceof ViewGroup nested) {
                restoreNativeHints(nested);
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
                if (c >= '0' && c <= '9') {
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

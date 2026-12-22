/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.extension.pinedrama.settings.preference;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.graphics.drawable.ColorDrawable;
import android.os.SystemClock;
import android.preference.Preference;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ListView;

/**
 * Scrolls settings lists to a target preference key and flashes an accent overlay once visible.
 * Extracted from {@link PineDramaPreferenceFragment}.
 */
@SuppressWarnings("deprecation")
final class SettingsRowHighlighter {
    private static final int HIGHLIGHT_OWNER = 0x7f7f4005;

    private SettingsRowHighlighter() {}

    static void scrollToPreference(ListView list, String key) {
        scrollToPreference(list, key, true);
    }

    /** A search result's row is flashed; a restart's return row comes back as it was left. */
    static void scrollToPreference(ListView list, String key, boolean highlight) {
        if (list == null) return;
        scrollToPreference(list, key, highlight ? SettingsUi.dp(list.getContext(), 24) : 0, highlight);
    }

    /** Puts [key]'s row [top] pixels under the list's top edge. */
    static void scrollToPreference(ListView list, String key, int top, boolean highlight) {
        if (list == null || list.getAdapter() == null) {
            return;
        }
        for (int position = 0; position < list.getAdapter().getCount(); position++) {
            Object item = list.getAdapter().getItem(position);
            if (item instanceof Preference && key.equals(((Preference) item).getKey())) {
                // Selection skips nonselectable rows outside touch mode, including search
                // and headings. Scrolling still reveals those rows for accessibility callers.
                list.setSelectionFromTop(position, top);
                if (!list.isInTouchMode() && !list.getAdapter().isEnabled(position)) {
                    int target = position;
                    list.post(() -> list.smoothScrollToPositionFromTop(target, top, 0));
                }
                if (highlight) highlightRow(list, position);
                return;
            }
        }
    }

    static void highlightRow(ListView list, int position) {
        if (list.getAdapter() == null || position < 0 || position >= list.getCount()) return;
        Object expected = list.getItemAtPosition(position), token = new Object();
        list.setTag(HIGHLIGHT_OWNER, token);
        long deadline = SystemClock.uptimeMillis() + 1000;
        ViewTreeObserver observer = list.getViewTreeObserver();
        observer.addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override public boolean onPreDraw() {
                ViewTreeObserver current = list.getViewTreeObserver();
                boolean ownsTarget = list.getTag(HIGHLIGHT_OWNER) == token
                        && list.isAttachedToWindow() && list.getAdapter() != null
                        && position < list.getCount() && list.getItemAtPosition(position) == expected;
                int index = position - list.getFirstVisiblePosition();
                // A nonselectable destination can still be scrolling into view on this frame.
                if (ownsTarget && (index < 0 || index >= list.getChildCount())
                        && SystemClock.uptimeMillis() < deadline) return true;
                if (current.isAlive()) current.removeOnPreDrawListener(this);
                if (list.getTag(HIGHLIGHT_OWNER) != token) return true;
                list.setTag(HIGHLIGHT_OWNER, null);
                if (!ownsTarget) return true;
                if (index < 0 || index >= list.getChildCount()) return true;
                View row = list.getChildAt(index);
                if (row == null) return true;
                clearRowHighlight(row);
                float scale = android.provider.Settings.Global.getFloat(
                        list.getContext().getContentResolver(),
                        android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
                if (scale > 0f) {
                    RowHighlight owned = new RowHighlight(row, expected);
                    row.setTag(HIGHLIGHT_OWNER, owned);
                    owned.flash.setBounds(0, 0, row.getWidth(), row.getHeight());
                    row.getOverlay().add(owned.flash);
                    row.postDelayed(() -> {
                        if (row.getTag(HIGHLIGHT_OWNER) != owned) return;
                        ObjectAnimator fade = ObjectAnimator.ofInt(owned.flash, "alpha", 0x26, 0);
                        fade.setDuration(600);
                        fade.addListener(new AnimatorListenerAdapter() {
                            @Override public void onAnimationEnd(Animator a) {
                                owned.clear();
                            }
                        });
                        fade.start();
                    }, 100);
                }
                row.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null);
                return true;
            }
        });
        list.invalidate();
    }

    static void clearRowHighlight(View row) {
        if (row != null && row.getTag(HIGHLIGHT_OWNER) instanceof RowHighlight)
            ((RowHighlight) row.getTag(HIGHLIGHT_OWNER)).clear();
    }

    static void clearRecycledHighlight(View row, Object preference) {
        if (row != null && row.getTag(HIGHLIGHT_OWNER) instanceof RowHighlight
                && ((RowHighlight) row.getTag(HIGHLIGHT_OWNER)).preference != preference)
            clearRowHighlight(row);
    }

    /**
     * Scrolls again after each layout pass until [key]'s row is on screen (e.g., while an opened
     * page's rows arrive or the soft keyboard closes).
     */
    static void scrollUntilLaidOut(ListView list, String key) {
        long deadline = SystemClock.uptimeMillis() + 1000;
        ViewTreeObserver.OnGlobalLayoutListener listener = new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override public void onGlobalLayout() {
                int position = -1;
                if (list.isAttachedToWindow() && list.getAdapter() != null)
                    for (int i = 0; i < list.getCount(); i++) {
                        Object item = list.getItemAtPosition(i);
                        if (item instanceof Preference && key.equals(((Preference) item).getKey())) {
                            position = i;
                            break;
                        }
                    }
                boolean shown = position >= list.getFirstVisiblePosition()
                        && position <= list.getLastVisiblePosition();
                if (shown || !list.isAttachedToWindow()
                        || SystemClock.uptimeMillis() > deadline) {
                    ViewTreeObserver observer = list.getViewTreeObserver();
                    if (observer.isAlive()) observer.removeOnGlobalLayoutListener(this);
                    return;
                }
                // Before the page's rows reach the adapter there is nothing to scroll to yet. The
                // row keeps the room above it the first scroll gave it, without a second flash.
                if (position >= 0) scrollToPreference(list, key, SettingsUi.dp(list.getContext(), 24), false);
            }
        };
        list.getViewTreeObserver().addOnGlobalLayoutListener(listener);
    }

    private static final class RowHighlight {
        final View row;
        final Object preference;
        final ColorDrawable flash = new ColorDrawable(SettingsUi.accent());

        RowHighlight(View row, Object preference) {
            this.row = row;
            this.preference = preference;
            flash.setAlpha(0x26);
        }

        void clear() {
            if (row.getTag(HIGHLIGHT_OWNER) != this) return;
            row.setTag(HIGHLIGHT_OWNER, null);
            row.getOverlay().remove(flash);
        }
    }
}

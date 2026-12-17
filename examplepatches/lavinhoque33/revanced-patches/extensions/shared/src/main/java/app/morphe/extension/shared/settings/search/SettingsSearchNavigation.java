/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.shared.settings.search;

import android.animation.ValueAnimator;
import android.preference.Preference;
import android.preference.PreferenceScreen;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.ListAdapter;
import android.widget.ListView;

import androidx.annotation.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

import app.morphe.extension.shared.settings.preference.CustomDialogListPreference;
import app.morphe.extension.shared.utils.BaseThemeUtils;

@SuppressWarnings("deprecation")
public final class SettingsSearchNavigation {
    @Nullable
    private static PendingEntryHighlight pendingEntryHighlight;

    private SettingsSearchNavigation() {
    }

    /** Number of already open dialogs that can stay open when revealing the target path. */
    public static int commonPageDepth(List<PreferenceScreen> currentPath, List<PreferenceScreen> targetPath) {
        int limit = Math.min(currentPath.size(), targetPath.size());
        int depth = 0;
        while (depth < limit && currentPath.get(depth) == targetPath.get(depth)) {
            depth++;
        }
        return depth;
    }

    static void revealPreference(ListView list, Preference preference, @Nullable Pattern query) {
        afterLayout(list, () -> {
            int position = findPosition(list, preference);
            if (position < 0) return;

            if (query != null && preference instanceof CustomDialogListPreference) {
                offerEntryHighlight(list, preference, query);
            }

            // Move after this layout; ListView may override selection during the layout itself.
            list.post(() -> scrollAndHighlight(list, preference));
        });
        list.invalidate();
    }

    private static void scrollAndHighlight(ListView list, Preference preference) {
        if (!list.isAttachedToWindow()) return;
        int position = findPosition(list, preference);
        if (position < 0) return;

        int accent = BaseThemeUtils.isDarkModeEnabled() ? 0xFF8BB7FF : 0xFF2159A6;
        var highlight = new SettingsSearchRowHighlight(list, preference, position,
                ValueAnimator.areAnimatorsEnabled(), accent);
        if (!highlight.isTargetFullyVisible()) {
            // Keyboard-mode selection skips non-selectable rows, but a positional scroll still shows them.
            if (!list.isInTouchMode() && !list.getAdapter().isEnabled(position)) {
                list.smoothScrollToPositionFromTop(position, 0);
            } else {
                list.setSelectionFromTop(position, 0);
            }
        }

        highlight.start();
    }

    private static void afterLayout(ListView list, Runnable action) {
        list.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                list.getViewTreeObserver().removeOnPreDrawListener(this);
                action.run();
                return true;
            }
        });
    }

    static void offerEntryHighlight(ListView list, Preference preference, Pattern query) {
        clearPendingEntryHighlight();
        pendingEntryHighlight = new PendingEntryHighlight(list, preference, query);
    }

    /** Discards an unopened choice-dialog highlight when another search begins. */
    public static void clearPendingEntryHighlight() {
        PendingEntryHighlight previous = pendingEntryHighlight;
        pendingEntryHighlight = null;
        if (previous != null) previous.stopWatching();
    }

    @Nullable
    private static Pattern takeEntryHighlight(Preference preference) {
        PendingEntryHighlight pending = pendingEntryHighlight;
        clearPendingEntryHighlight();
        return pending != null && pending.preference == preference ? pending.query : null;
    }

    /** Highlights choices once, without changing the entries stored on the preference. */
    @Nullable
    public static CharSequence[] highlightDialogEntries(Preference preference, @Nullable CharSequence[] entries) {
        Pattern query = takeEntryHighlight(preference);
        if (query == null || entries == null) return entries;

        CharSequence[] highlighted = entries;
        for (int index = 0; index < entries.length; index++) {
            CharSequence entry = entries[index];
            CharSequence decorated = BaseSearchResultItem.highlightSearchQuery(entry, query);
            if (decorated != entry) {
                if (highlighted == entries) {
                    // List preferences can supply String[]; spans need a CharSequence[].
                    highlighted = Arrays.copyOf(entries, entries.length, CharSequence[].class);
                }
                highlighted[index] = decorated;
            }
        }
        return highlighted;
    }

    private static final class PendingEntryHighlight
            implements ViewTreeObserver.OnWindowFocusChangeListener, View.OnAttachStateChangeListener {
        private final ListView list;
        private final Preference preference;
        private final Pattern query;
        private final ViewTreeObserver observer;
        private boolean wasFocused;

        PendingEntryHighlight(ListView list, Preference preference, Pattern query) {
            this.list = list;
            this.preference = preference;
            this.query = query;
            observer = list.getViewTreeObserver();
            wasFocused = list.hasWindowFocus();

            observer.addOnWindowFocusChangeListener(this);
            list.addOnAttachStateChangeListener(this);
        }

        @Override
        public void onWindowFocusChanged(boolean focused) {
            if (wasFocused && !focused) clearPendingEntryHighlight();
            wasFocused = focused;
        }

        @Override
        public void onViewAttachedToWindow(View view) {
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            clearPendingEntryHighlight();
        }

        void stopWatching() {
            if (observer.isAlive()) observer.removeOnWindowFocusChangeListener(this);
            list.removeOnAttachStateChangeListener(this);
        }
    }

    static int findPosition(ListView list, Preference preference) {
        return findPosition(list.getAdapter(), preference);
    }

    /** Runs an explicit preference action through its native owning screen, whether its dialog is open or not. */
    public static boolean performPreferenceClick(PreferenceScreen owner, Preference preference) {
        ListAdapter adapter = owner.getRootAdapter();
        int position = findPosition(adapter, preference);
        if (position < 0) return false;

        owner.onItemClick(null, null, position, adapter.getItemId(position));
        return true;
    }

    /** Finds the actual preference instance, even when other rows have the same key or title. */
    public static int findPosition(@Nullable ListAdapter adapter, Preference preference) {
        if (adapter == null) return -1;

        for (int position = 0, count = adapter.getCount(); position < count; position++) {
            if (adapter.getItem(position) == preference) return position;
        }
        return -1;
    }
}

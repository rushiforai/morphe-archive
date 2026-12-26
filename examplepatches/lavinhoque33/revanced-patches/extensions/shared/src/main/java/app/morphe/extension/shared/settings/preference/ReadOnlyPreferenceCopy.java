/*
 * Copyright (C) 2026 lavinhoque33
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-01
 */

package app.morphe.extension.shared.settings.preference;

import static app.morphe.extension.shared.utils.StringRef.str;

import android.preference.Preference;
import android.preference.PreferenceGroup;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.ListAdapter;
import android.widget.ListView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.utils.Logger;
import app.morphe.extension.shared.utils.Utils;

/**
 * Long press to copy for the rows of a preference screen that cannot be selected.
 * <p>
 * A list view reports a long press only on selectable rows, so the item long click listener of the
 * settings screens never fires on read-only rows and section headers. This listener watches the
 * touches of the list itself for those rows. It never consumes a touch, so scrolling, taps and the
 * item long click listener of the selectable rows work as before.
 * <ul>
 *   <li>A row that implements {@link CopyablePreference} copies its own text.</li>
 *   <li>A section header copies its title, followed by the text of each of its copyable rows.</li>
 * </ul>
 */
@SuppressWarnings("deprecation")
public final class ReadOnlyPreferenceCopy {

    /**
     * @return The touch listener that watches the list for long presses on read-only rows.
     */
    static View.OnTouchListener createListener(ListView listView) {
        return new LongPressListener(listView);
    }

    /**
     * @return The text a long press on this list item copies, or null if there is nothing to copy.
     */
    @Nullable
    static String copyText(@Nullable Object item) {
        if (item instanceof CopyablePreference row) {
            return row.getCopyText();
        }
        if (item instanceof PreferenceGroup section) {
            return sectionText(section);
        }
        return null;
    }

    @Nullable
    private static String sectionText(PreferenceGroup section) {
        List<Preference> children = new ArrayList<>();
        for (int i = 0, count = section.getPreferenceCount(); i < count; i++) {
            children.add(section.getPreference(i));
        }

        return sectionText(NewIndicatorSpan.removeFrom(section.getTitle()), children);
    }

    /**
     * @return The heading and the text of each copyable child, one per line, or null if no child has any text.
     */
    @Nullable
    static String sectionText(@Nullable CharSequence heading, List<?> children) {
        List<String> rows = new ArrayList<>();
        for (Object child : children) {
            if (child instanceof CopyablePreference row) {
                String text = row.getCopyText();
                if (text != null) rows.add(text);
            }
        }
        if (rows.isEmpty()) return null;

        String text = String.join("\n", rows);
        return heading == null || heading.length() == 0 ? text : heading + "\n" + text;
    }

    private static String firstLine(String text) {
        int lineEnd = text.indexOf('\n');
        return lineEnd < 0 ? text : text.substring(0, lineEnd);
    }

    private static final class LongPressListener implements View.OnTouchListener {
        private final ListView listView;
        private final int touchSlop;
        private final Runnable longPressCallback = this::copyPressedRow;

        private float downX;
        private float downY;
        private int pressedPosition = ListView.INVALID_POSITION;

        LongPressListener(ListView listView) {
            this.listView = listView;
            touchSlop = ViewConfiguration.get(listView.getContext()).getScaledTouchSlop();
        }

        @Override
        public boolean onTouch(View view, MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN -> startTracking(event);
                case MotionEvent.ACTION_MOVE -> {
                    if (movedBeyondSlop(event)) stopTracking();
                }
                case MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                        stopTracking();
            }

            return false;
        }

        private void startTracking(MotionEvent event) {
            stopTracking();

            ListAdapter adapter = listView.getAdapter();
            int position = listView.pointToPosition((int) event.getX(), (int) event.getY());
            // Selectable rows are handled by the item long click listener.
            if (adapter == null || position == ListView.INVALID_POSITION || adapter.isEnabled(position)) return;

            downX = event.getX();
            downY = event.getY();
            pressedPosition = position;
            listView.postDelayed(longPressCallback, ViewConfiguration.getLongPressTimeout());
        }

        private boolean movedBeyondSlop(MotionEvent event) {
            return Math.abs(event.getX() - downX) > touchSlop || Math.abs(event.getY() - downY) > touchSlop;
        }

        private void stopTracking() {
            pressedPosition = ListView.INVALID_POSITION;
            listView.removeCallbacks(longPressCallback);
        }

        private void copyPressedRow() {
            try {
                int position = pressedPosition;
                pressedPosition = ListView.INVALID_POSITION;
                if (position == ListView.INVALID_POSITION || !listView.isAttachedToWindow()) return;

                String text = copyText(listView.getAdapter().getItem(position));
                if (text == null) return;

                // Android 13 and newer confirms the copy itself, older versions get the toast.
                Utils.setClipboard(text, str("morphe_settings_menu_copy_path", firstLine(text)));
                listView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            } catch (Exception ex) {
                Logger.printException(() -> "copyPressedRow failure", ex);
            }
        }
    }

    private ReadOnlyPreferenceCopy() {
    }
}

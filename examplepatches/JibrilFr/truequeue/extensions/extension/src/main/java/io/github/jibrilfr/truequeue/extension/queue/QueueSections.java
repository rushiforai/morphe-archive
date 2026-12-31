package io.github.jibrilfr.truequeue.extension.queue;

import android.annotation.SuppressLint;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.SoundEffectConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.WeakHashMap;

import io.github.jibrilfr.truequeue.extension.app.Log;
import io.github.jibrilfr.truequeue.extension.app.AppResources;

/**
 * Shows a title above the songs of the user, and another one above the rest of the playlist.
 *
 * <p>The titles are drawn between the rows and are not entries of the list, so dragging and removing songs work as
 * without them. Everything runs on the main thread.
 */
@SuppressWarnings("unused")
public final class QueueSections {

    /**
     * What to show.
     *
     * @param firstMine The first entry of the user, or null if there is none.
     * @param firstRest The entry after the last one of the user, or null.
     * @param count     How many entries the user has.
     * @param canUndo   If the user just cleared the queue.
     */
    record Sections(@Nullable Long firstMine, @Nullable Long firstRest, int count, boolean canUndo) {
        static final Sections NONE = new Sections(null, null, 0, false);

        /**
         * @param next       The entries after the playing one, which start with the ones of the user.
         * @param suggestion The first song that autoplay suggests after them, or null.
         */
        static Sections of(List<Long> next, int count, boolean canUndo, @Nullable Long suggestion) {
            // The rest needs no title when it is alone.
            if (count == 0 && !canUndo) return NONE;
            Long firstRest = count < next.size() ? next.get(count) : null;
            // The suggestions already have their own title.
            if (firstRest == null && canUndo) firstRest = suggestion;
            return new Sections(count == 0 ? null : next.get(0), firstRest, count, canUndo);
        }
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Runnable REFRESH = QueueSections::refresh;

    /** The entry that each row shows. */
    private static final Map<View, Long> ROWS = new WeakHashMap<>();
    private static WeakReference<ViewGroup> shownList = new WeakReference<>(null);
    private static WeakReference<TextView> playlistName = new WeakReference<>(null);
    private static Sections sections = Sections.NONE;
    /** Where the button was last drawn. */
    @Nullable
    private static RectF button;
    private static boolean buttonPressed;

    private QueueSections() {
    }

    /** Hook: the app created the list of the queue. */
    @SuppressLint("ClickableViewAccessibility")
    public static void created(ViewGroup list) {
        try {
            shownList = new WeakReference<>(list);
            playlistName = new WeakReference<>(null);
            ((ListAccess) list).truequeue_addDecoration(new SectionDecoration());
            // Only receives the touches between the rows.
            list.setOnTouchListener((view, event) -> onTouch(view, event));
        } catch (Exception ex) {
            Log.error("created failed", ex);
        }
    }

    /** Hook: a row shows an entry. */
    public static void bound(View row, Object item) {
        try {
            Long id = QueueKeeper.idOf(item);
            if (id != null) ROWS.put(row, id);
        } catch (Exception ex) {
            Log.error("bound failed", ex);
        }
    }

    static void show(Sections shown) {
        if (shown.equals(sections)) return;
        sections = shown;
        // The app does not allow it while the list scrolls or measures its rows, which can be what calls this.
        MAIN.removeCallbacks(REFRESH);
        MAIN.post(REFRESH);
    }

    private static void refresh() {
        try {
            ViewGroup list = shownList.get();
            if (list != null) ((ListAccess) list).truequeue_refreshDecorations();
        } catch (Exception ex) {
            Log.error("refresh failed", ex);
        }
    }

    static int spaceAbove(View row) {
        try {
            return hasTitle(row) ? new SectionTitle(row.getContext()).height() : 0;
        } catch (Exception ex) {
            Log.error("spaceAbove failed", ex);
            return 0;
        }
    }

    private static boolean hasTitle(View row) {
        Long id = ROWS.get(row);
        return id != null && (id.equals(sections.firstMine) || id.equals(sections.firstRest));
    }

    static void draw(Canvas canvas, ViewGroup list) {
        try {
            button = null;
            for (int index = 0; index < list.getChildCount(); index++) {
                View row = list.getChildAt(index);
                if (hasTitle(row)) drawTitle(canvas, list, row);
            }
        } catch (Exception ex) {
            Log.error("draw failed", ex);
        }
    }

    private static void drawTitle(Canvas canvas, ViewGroup list, View row) {
        final boolean isMine = Objects.equals(ROWS.get(row), sections.firstMine);
        final String text;
        final String buttonText;
        if (isMine) {
            text = AppResources.text(list.getContext(), "section_mine", String.valueOf(sections.count));
            buttonText = AppResources.text(list.getContext(), "clear");
        } else if (sections.canUndo) {
            text = AppResources.text(list.getContext(), "cleared");
            buttonText = AppResources.text(list.getContext(), "undo");
        } else {
            text = restTitle(list);
            buttonText = null;
        }

        SectionTitle title = new SectionTitle(list.getContext());
        RectF area = new RectF(0, row.getTop() - title.height(), list.getWidth(), row.getTop());
        RectF drawnButton = title.draw(canvas, area, text, buttonText, findText(row, "title"),
                SectionTitle.isRightToLeft(list));
        if (drawnButton != null) button = drawnButton;
    }

    private static String restTitle(ViewGroup list) {
        TextView name = playlistName.get();
        if (name == null || !name.isAttachedToWindow()) {
            name = findText(list.getRootView(), "player_page_tab_title");
            playlistName = new WeakReference<>(name);
        }
        String text = name == null ? "" : name.getText().toString().trim();
        String next = AppResources.text(list.getContext(), "section_rest");
        // The app shows its own "Up next" when the songs do not come from a playlist.
        if (text.isEmpty() || text.equalsIgnoreCase(next)
                || text.equalsIgnoreCase(AppResources.textOfApp(list.getContext(), "default_queue_title"))) {
            return next;
        }
        return AppResources.text(list.getContext(), "section_rest_from", text);
    }

    @Nullable
    private static TextView findText(View parent, String name) {
        return parent.findViewById(AppResources.viewId(parent.getContext(), name)) instanceof TextView text ? text : null;
    }

    private static boolean onTouch(View list, MotionEvent event) {
        try {
            final boolean inside = button != null && button.contains(event.getX(), event.getY());
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN -> buttonPressed = inside;
                case MotionEvent.ACTION_UP -> {
                    final boolean clicked = buttonPressed && inside;
                    buttonPressed = false;
                    if (!clicked) return false;
                    list.playSoundEffect(SoundEffectConstants.CLICK);
                    if (sections.canUndo) {
                        QueueKeeper.undoClear();
                    } else {
                        QueueKeeper.clear();
                    }
                    return true;
                }
                case MotionEvent.ACTION_CANCEL -> buttonPressed = false;
                default -> {
                }
            }
            return buttonPressed;
        } catch (Exception ex) {
            Log.error("onTouch failed", ex);
            return false;
        }
    }
}

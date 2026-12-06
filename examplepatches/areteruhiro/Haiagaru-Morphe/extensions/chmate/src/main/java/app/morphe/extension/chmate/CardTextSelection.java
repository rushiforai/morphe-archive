package app.morphe.extension.chmate;

import android.os.SystemClock;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewParent;
import android.widget.TextView;
import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

/** Keep native focus and rectangle reveals from moving a response during text selection. */
public final class CardTextSelection {
    private static final long TRANSITION_MS = 350;
    private static final WeakHashMap<TextView, Selection> ACTIVE = new WeakHashMap<>();

    private static final class Selection {
        WeakReference<CharSequence> text;
        final long startUntil = SystemClock.uptimeMillis() + TRANSITION_MS;
        boolean selected;
        long endUntil;

        Selection(TextView view) {
            text = new WeakReference<>(view.getText());
        }

        boolean suppress(TextView view, boolean hasSelection, long now) {
            if (!view.isAttachedToWindow()) return false;
            CharSequence current = view.getText();
            CharSequence original = text.get();
            boolean starting = !selected && endUntil == 0 && now <= startUntil;
            if (original != current && !(starting && TextUtils.equals(original, current))) return false;
            if (hasSelection) {
                if (!selected) text = new WeakReference<>(current);
                selected = true;
                endUntil = 0;
                return true;
            }
            if (selected) {
                // Android clears the range before requesting the cursor/focus rectangle.
                selected = false;
                endUntil = now + TRANSITION_MS;
            }
            return starting || now <= endUntil;
        }
    }

    public static void begin(Object object) {
        if (object instanceof TextView) {
            TextView view = (TextView) object;
            ACTIVE.put(view, new Selection(view));
        }
    }

    static void beginDirect(TextView view) {
        if ("o.zzbhp".equals(view.getClass().getName())) begin(view);
    }

    static void end(TextView view) {
        ACTIVE.remove(view);
    }

    public static void selectionChanged(TextView view, int start, int end) {
        Selection selection = ACTIVE.get(view);
        if (selection != null &&
                !selection.suppress(view, start >= 0 && end >= 0 && start != end, SystemClock.uptimeMillis())) {
            end(view);
        }
    }

    public static boolean suppressScroll(Object object) {
        if (!(object instanceof TextView)) return false;
        TextView view = (TextView) object;
        Selection selection = ACTIVE.get(view);
        if (selection == null) return false;
        if (selection.suppress(view, view.hasSelection(), SystemClock.uptimeMillis())) return true;
        end(view);
        return false;
    }

    public static boolean suppressChildRectangle(View recycler, View child) {
        if (child == null || ACTIVE.isEmpty()) return false;
        long now = SystemClock.uptimeMillis();
        for (Iterator<Map.Entry<TextView, Selection>> iterator = ACTIVE.entrySet().iterator(); iterator.hasNext();) {
            Map.Entry<TextView, Selection> entry = iterator.next();
            TextView body = entry.getKey();
            if (body == null || !entry.getValue().suppress(body, body.hasSelection(), now)) {
                iterator.remove();
                continue;
            }
            // On dismissal the body can already have lost focus, but the reveal still targets its row.
            View node = body;
            while (node != recycler && node != null) {
                if (node == child) return true;
                ViewParent parent = node.getParent();
                node = parent instanceof View ? (View) parent : null;
            }
        }
        return false;
    }

    private CardTextSelection() {}
}

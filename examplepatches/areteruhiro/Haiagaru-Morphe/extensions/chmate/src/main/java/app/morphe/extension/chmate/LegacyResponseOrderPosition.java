package app.morphe.extension.chmate;

import android.util.Log;
import android.view.View;
import android.widget.ListAdapter;
import android.widget.ListView;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

/** Keep a response-number anchor across the 191 native order/tree rebuild. */
public final class LegacyResponseOrderPosition {
    private static final class Anchor {
        final WeakReference<ListView> list;
        final ListAdapter adapter;
        final int response, offset;
        Anchor(ListView list, ListAdapter adapter, int response, int offset) {
            this.list = new WeakReference<>(list);
            this.adapter = adapter;
            this.response = response;
            this.offset = offset;
        }
    }
    private static final Map<Object, Anchor> PENDING = new WeakHashMap<>();

    public static void before191(Object fragment, int requestedOrder) {
        if (fragment == null) return;
        try {
            if (NativeFields.find(fragment.getClass(), "x").getInt(fragment) == requestedOrder) {
                PENDING.remove(fragment);
                return;
            }
            View root = (View) fragment.getClass().getMethod("getView").invoke(fragment);
            View found = FilterPosition.findListForBinding(root);
            if (!(found instanceof ListView) || !found.isShown()) return;
            ListView list = (ListView) found;
            ListAdapter adapter = list.getAdapter();
            if (adapter == null) return;
            for (int i = 0; i < list.getChildCount(); i++) {
                View child = list.getChildAt(i);
                if (child.getBottom() <= list.getPaddingTop()
                        || child.getTop() >= list.getHeight() - list.getPaddingBottom()) continue;
                int position = list.getPositionForView(child);
                if (position < 0 || position >= adapter.getCount()) continue;
                Object response = ReadingPosition.response(adapter.getItem(position));
                int number = ReadingPosition.number(response);
                if (number <= 0) continue;
                PENDING.put(fragment, new Anchor(list, adapter, number,
                        child.getTop() - list.getPaddingTop()));
                return;
            }
            PENDING.remove(fragment);
        } catch (Exception error) {
            PENDING.remove(fragment);
            Log.w("Haiagaru", "Unable to capture response before changing 191 display order", error);
        }
    }

    public static void after191(Object fragment) {
        Anchor anchor = PENDING.remove(fragment);
        if (anchor == null) return;
        ListView list = anchor.list.get();
        if (list == null) return;
        list.post(() -> {
            if (!list.isShown() || list.getAdapter() != anchor.adapter
                    || XPostPreviewPosition.hasUserInteraction(list)) return;
            try {
                FilterPosition.jumpToResponse(list, anchor.response, anchor.offset);
            } catch (Exception error) {
                Log.w("Haiagaru", "Unable to restore response after changing 191 display order", error);
            }
        });
    }

    private LegacyResponseOrderPosition() { }
}

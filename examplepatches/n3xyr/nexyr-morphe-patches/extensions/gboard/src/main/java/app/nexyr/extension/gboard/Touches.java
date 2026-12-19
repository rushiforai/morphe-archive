package app.nexyr.extension.gboard;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;

/** Shared helpers for the patches that change the keyboard's touches. */
final class Touches {
    /** A touch these patches send to the keyboard themselves: every patch lets it through. */
    static boolean injecting;

    private Touches() {
    }

    /** Sends event to the keyboard view as if it came from the screen, past these patches. */
    static void inject(View view, MotionEvent event) {
        boolean was = injecting;
        injecting = true;
        try {
            view.dispatchTouchEvent(event);
        } finally {
            injecting = was;
        }
    }

    /**
     * Sends event, of view, to the keyboard holder around it, which gives every touch to the
     * keyboard shown at that time: one a key switched to on its down gets the rest of the touch, as
     * from the screen. False, and nothing sent, without that holder.
     */
    static boolean injectToHolder(View view, MotionEvent event) {
        if (!(view.getParent() instanceof View)) return false;
        final View holder = (View) view.getParent();
        if (!holder.getClass().getName().endsWith("KeyboardViewHolder")) return false;
        final MotionEvent inHolder = MotionEvent.obtain(event);
        inHolder.offsetLocation(view.getLeft() - holder.getScrollX(), view.getTop() - holder.getScrollY());
        // After the work the switch left for later (the new keyboard, made the first time, gets
        // the touch so far then), as a real touch comes after it.
        holder.post(() -> {
            try {
                inject(holder, inHolder);
            } finally {
                inHolder.recycle();
            }
        });
        return true;
    }

    /**
     * On screen, a little widened, the key right above the key under the screen point, or null.
     * Keys are the views whose id names start with key_pos_.
     */
    static android.graphics.RectF keyAbove(View keyboard, float rawX, float rawY) {
        android.graphics.RectF below = keyRectAt(keyboard, rawX, rawY);
        if (below == null) return null;
        android.graphics.RectF above = keyRectAt(keyboard, below.centerX(), below.top - below.height() / 2);
        if (above == null || above.bottom > below.top + 1) return null;
        // Wider and higher, never lower: the held key stays out.
        float dx = above.width() * 0.3f;
        above.set(above.left - dx, above.top - above.height() * 0.3f, above.right + dx, above.bottom);
        return above;
    }

    private static android.graphics.RectF keyRectAt(View view, float rawX, float rawY) {
        if (!view.isShown()) return null;
        int[] at = new int[2];
        view.getLocationOnScreen(at);
        if (rawX < at[0] || rawX >= at[0] + view.getWidth() || rawY < at[1] || rawY >= at[1] + view.getHeight()) return null;
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                android.graphics.RectF found = keyRectAt(group.getChildAt(i), rawX, rawY);
                if (found != null) return found;
            }
        }
        if (view.getId() == View.NO_ID || view.getWidth() == 0) return null;
        try {
            if (!view.getResources().getResourceEntryName(view.getId()).startsWith("key_pos_")) return null;
        } catch (Exception e) {
            return null;
        }
        return new android.graphics.RectF(at[0], at[1], at[0] + view.getWidth(), at[1] + view.getHeight());
    }

    /** The id name of the key under the screen point, among names, or null. */
    static String keyAt(View keyboard, float rawX, float rawY, String... names) {
        for (String name : names) {
            View key = findKey(keyboard, name);
            if (key == null || !key.isShown() || key.getWidth() == 0) continue;
            int[] location = new int[2];
            key.getLocationOnScreen(location);
            if (rawX >= location[0] && rawX < location[0] + key.getWidth()
                    && rawY >= location[1] && rawY < location[1] + key.getHeight()) {
                return name;
            }
        }
        return null;
    }

    private static View findKey(View keyboard, String name) {
        Context context = keyboard.getContext();
        int id = context.getResources().getIdentifier(name, "id", context.getPackageName());
        if (id == 0) id = context.getResources().getIdentifier(name, "id", "com.google.android.inputmethod.latin");
        return id == 0 ? null : keyboard.findViewById(id);
    }

    /**
     * The event without the pointer removedId, as the rest of the keyboard should see it: its own
     * finger going down or up becomes a move of the others, and null when it was alone.
     */
    static MotionEvent remove(MotionEvent event, int removedId) {
        int removedIndex = event.findPointerIndex(removedId);
        if (removedIndex < 0) return event;
        int others = event.getPointerCount() - 1;
        if (others == 0) return null;
        int action = event.getActionMasked();
        int index = event.getActionIndex();
        switch (action) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN:
                if (index == removedIndex) return TrackpadShiftSelect.without(event, removedId, MotionEvent.ACTION_MOVE, -1);
                return others == 1
                        ? TrackpadShiftSelect.without(event, removedId, MotionEvent.ACTION_DOWN, -1)
                        : TrackpadShiftSelect.without(event, removedId, MotionEvent.ACTION_POINTER_DOWN, index);
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
                if (index == removedIndex) return TrackpadShiftSelect.without(event, removedId, MotionEvent.ACTION_MOVE, -1);
                return others == 1
                        ? TrackpadShiftSelect.without(event, removedId, MotionEvent.ACTION_UP, -1)
                        : TrackpadShiftSelect.without(event, removedId, MotionEvent.ACTION_POINTER_UP, index);
            case MotionEvent.ACTION_CANCEL:
                return TrackpadShiftSelect.without(event, removedId, MotionEvent.ACTION_CANCEL, -1);
            default:
                return TrackpadShiftSelect.without(event, removedId, action, -1);
        }
    }

    /** A copy of the pointer pointerId alone, as action. */
    static MotionEvent only(MotionEvent event, int pointerId, int action) {
        int index = event.findPointerIndex(pointerId);
        return index < 0 ? null : TrackpadShiftSelect.copy(event, new int[] {index}, action);
    }

    /** The same event as a cancel. */
    static MotionEvent asCancel(MotionEvent event) {
        int[] all = new int[event.getPointerCount()];
        for (int i = 0; i < all.length; i++) all[i] = i;
        return TrackpadShiftSelect.copy(event, all, MotionEvent.ACTION_CANCEL);
    }

    static boolean lifts(MotionEvent event, int pointerId) {
        int index = event.findPointerIndex(pointerId);
        if (index < 0) return false;
        int action = event.getActionMasked();
        return action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL
                || (action == MotionEvent.ACTION_POINTER_UP && event.getActionIndex() == index);
    }

    static boolean goesDown(MotionEvent event) {
        int action = event.getActionMasked();
        return action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN;
    }
}

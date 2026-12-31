package app.template.extension.zalo.chat;

import android.content.Context;
import android.content.res.Resources;
import android.view.View;
import android.view.inputmethod.InputMethodManager;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * "Hide keyboard on scroll": a finger drag towards older messages closes the keyboard. Flings, scrolling by Zalo
 * itself (new messages, jumping to a message) and swiping a message to reply never are such a drag.
 */
@SuppressWarnings("unused")
public final class KeyboardOnScroll {
    private KeyboardOnScroll() { }

    private static final String TAG = "KeyboardOnScroll";
    private static final float THRESHOLD_DP = 24;

    private static final Drag DRAG = new Drag();

    /** Start of the chat list's onScrollStateChanged. Zalo shares the listener class with other lists. */
    public static void onScrollState(View list, int state) {
        DRAG.stateChanged(isChatList(list) && NezumiPrefs.bool(ZaloEnv.appContext(Patch.HIDE_KEYBOARD_ON_SCROLL),
            NezumiPrefs.HIDE_KEYBOARD_ON_SCROLL, false) ? state : Drag.IDLE);
    }

    /** Start of the chat list's onScrolled; a negative {@code dy} is towards older messages. */
    public static void onScrolled(View list, int dx, int dy) {
        try {
            if (!DRAG.dragging || !isChatList(list)
                || !DRAG.scrolled(dy, ZaloUi.px(list.getContext(), THRESHOLD_DP))) return;
            View focused = list.getRootView().findFocus();
            if (focused == null || !hasId(focused, "chatinput_text")) return;
            InputMethodManager keyboard =
                (InputMethodManager) list.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            keyboard.hideSoftInputFromWindow(list.getWindowToken(), 0);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(Patch.HIDE_KEYBOARD_ON_SCROLL, TAG, "unable to hide the keyboard", failure);
        }
    }

    private static boolean isChatList(View view) {
        return view != null && hasId(view, "chatlinelist");
    }

    private static boolean hasId(View view, String name) {
        Resources resources = view.getResources();
        return view.getId() != View.NO_ID
            && view.getId() == resources.getIdentifier(name, "id", view.getContext().getPackageName());
    }

    /** One finger drag of a RecyclerView. */
    static final class Drag {
        static final int IDLE = 0;
        static final int DRAGGING = 1;

        boolean dragging;
        private int distance;

        void stateChanged(int state) {
            dragging = state == DRAGGING;
            distance = 0;
        }

        /** True once per drag, when it has gone {@code threshold} pixels towards older messages. */
        boolean scrolled(int dy, int threshold) {
            if (!dragging) return false;
            // Turning around starts the count again.
            distance = dy < 0 ? distance - dy : 0;
            if (distance < threshold) return false;
            dragging = false;
            return true;
        }
    }
}

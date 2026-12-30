package io.github.wunderwungiel.patches.niagara.runtime;

import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;

/**
 * Repeats Niagara's request for the search keyboard once Niagara has window focus.
 *
 * <p>Right after a swipe home, Android still gives the focus to the closing animation and ignores the request.
 * Niagara does not ask again, because its search field already has the focus inside the window. All methods run on
 * the main thread.
 */
public final class SearchKeyboard {
    private static final String TAG = "NiagaraSearchKeyboard";

    /** The search field whose request Android ignores, or null. */
    private static View waiting;

    private SearchKeyboard() {
    }

    /** Called just before Niagara asks for the keyboard. */
    public static void onRequest(View field) {
        try {
            waiting = field.hasWindowFocus() ? null : field;
        } catch (Throwable error) {
            Log.w(TAG, "Cannot check the window focus", error);
        }
    }

    /** Called at the start of {@code HomeActivity.onWindowFocusChanged}. */
    public static void onHomeFocusChanged(boolean hasFocus) {
        try {
            View field = waiting;
            if (!hasFocus || field == null) {
                return;
            }
            waiting = null;
            // Android connects the field to the keyboard only after this callback.
            field.post(() -> show(field));
        } catch (Throwable error) {
            Log.w(TAG, "Cannot handle the focus change", error);
        }
    }

    /** Called at the start of {@code HomeActivity.onPause}: the request is out of date when the user comes back. */
    public static void onHomePause() {
        waiting = null;
    }

    private static void show(View field) {
        try {
            // Niagara disables the field when search closes.
            if (field.hasWindowFocus() && field.isFocused() && field.isEnabled() && field.isShown()) {
                field.getContext().getSystemService(InputMethodManager.class)
                        .showSoftInput(field, InputMethodManager.SHOW_IMPLICIT);
            }
        } catch (Throwable error) {
            Log.w(TAG, "Cannot show the keyboard", error);
        }
    }
}

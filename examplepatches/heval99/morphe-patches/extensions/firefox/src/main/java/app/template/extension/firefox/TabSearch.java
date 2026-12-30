package app.template.extension.firefox;

import org.mozilla.fenix.tabstray.controller.DefaultTabManagerController;
import org.mozilla.fenix.tabstray.data.TabsTrayItem;
import org.mozilla.fenix.tabstray.redux.action.TabsTrayAction;
import org.mozilla.fenix.tabstray.redux.state.TabsTrayState;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;

import java.lang.ref.WeakReference;
import java.util.List;

/** The close cross on the results of the tab search. All calls come from the main thread. */
public final class TabSearch {
    private static final String TAG = "TabSearch";
    private static final TapGuard GUARD = new TapGuard();

    /** The tab manager's own message host (a type that is renamed per version) and its screen. */
    private static WeakReference<Object> messages = new WeakReference<>(null);
    private static WeakReference<Context> screen = new WeakReference<>(null);

    private TabSearch() {
    }

    /** The search screen is being drawn. */
    public static void shown(Object messageHost, Context context) {
        if (messages.get() != messageHost) messages = new WeakReference<>(messageHost);
        if (screen.get() != context) screen = new WeakReference<>(context);
    }

    /** Where the tab manager shows "Tab closed" with Undo. */
    public static Object messages() {
        return messages.get();
    }

    public static Close closeButton(TabsTrayItem.Tab tab) {
        return new Close(tab);
    }

    /**
     * What to search for again, or null. The app only searches when the text changes; when its tabs changed (one was
     * closed, or came back with Undo) the results on the screen are old.
     */
    public static String queryToRepeat(TabsTrayState state, Object action) {
        if (!(action instanceof TabsTrayAction.TabDataUpdateReceived)) return null;
        try {
            String query = state.getTabSearchState().getQuery();
            return query == null || query.trim().isEmpty() ? null : query;
        } catch (RuntimeException e) {
            Log.w(TAG, "The search could not be repeated", e);
            return null;
        }
    }

    /** The open tab group that has only this tab, or null. The app asks before it closes such a tab: the group goes too. */
    public static TabsTrayItem.TabGroup groupWithOnly(TabsTrayState state, TabsTrayItem.Tab tab) {
        for (Object item : state.getNormalTabsState().getItems()) {
            if (!(item instanceof TabsTrayItem.TabGroup)) continue;
            List<?> tabs = ((TabsTrayItem.TabGroup) item).getTabs();
            if (tabs.size() != 1 || !(tabs.get(0) instanceof TabsTrayItem.Tab)) continue;
            if (((TabsTrayItem.Tab) tabs.get(0)).getId().equals(tab.getId())) return (TabsTrayItem.TabGroup) item;
        }
        return null;
    }

    /** The keyboard would cover the message with Undo. */
    private static void hideKeyboard() {
        try {
            Context context = screen.get();
            while (context instanceof ContextWrapper && !(context instanceof Activity)) {
                context = ((ContextWrapper) context).getBaseContext();
            }
            if (!(context instanceof Activity)) return;
            View window = ((Activity) context).getWindow().getDecorView();
            InputMethodManager keyboard = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (keyboard != null) keyboard.hideSoftInputFromWindow(window.getWindowToken(), 0);
        } catch (RuntimeException e) {
            Log.w(TAG, "The keyboard could not be closed", e);
        }
    }

    /** The tap on a cross. The patch makes it one of the app's own click functions, whose type is renamed per version. */
    public static final class Close {
        private final TabsTrayItem.Tab tab;

        Close(TabsTrayItem.Tab tab) {
            this.tab = tab;
        }

        public Object invoke() {
            try {
                DefaultTabManagerController open = TabManager.controller();
                if (open == null || !GUARD.accept(tab.getId(), SystemClock.uptimeMillis())) return null;
                hideKeyboard();
                open.morpheCloseSearchResult(tab);
            } catch (RuntimeException e) {
                Log.w(TAG, "The tab could not be closed", e);
            }
            return null;
        }
    }
}

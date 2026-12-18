package app.patches.extension.instagram;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Instagram, chat details, "shared posts and reels" grid (DirectThreadSharedPostsFragment).
 *
 * 1. Swipe between them: a tap opens Instagram's own scrolling feed (ContextualFeedFragment,
 *    "Static" mode) with every shared post/reel of the chat, starting at the one tapped,
 *    instead of a single post. This is the same recipe Instagram uses for saved places.
 * 2. Keep the place: the grid's scroll position is remembered when the screen pauses and put
 *    back when the grid is shown again, even if Instagram rebuilt or reloaded the list.
 *
 * Instagram's own classes are obfuscated, so everything here goes through names Instagram
 * keeps (Android/androidx public API, Media.getId) and reflection. Any failure falls back to
 * Instagram's normal behaviour.
 */
@SuppressWarnings({"unused", "rawtypes"})
public final class SharedPostsPatch {

    private static final String TAG = "PakonSharedPosts";

    private static final String MEDIA_CLASS = "com.instagram.feed.media.Media";
    private static final String MODAL_ACTIVITY = "com.instagram.modal.ModalActivity";
    private static final String RECYCLER_VIEW = "androidx.recyclerview.widget.RecyclerView";
    private static final String SESSION_KEY = "IgSessionManager.SESSION_TOKEN_KEY";

    /** How long after coming back the grid keeps putting the position back (data may load late). */
    private static final long RESTORE_WINDOW_MS = 8000;

    private static final Map<Object, int[]> SAVED =
            Collections.synchronizedMap(new WeakHashMap<Object, int[]>());
    private static final Map<Object, Restorer> RESTORERS =
            Collections.synchronizedMap(new WeakHashMap<Object, Restorer>());

    private SharedPostsPatch() {
    }

    // ------------------------------------------------------------------------------------------
    // Swipe between shared posts and reels
    // ------------------------------------------------------------------------------------------

    /**
     * Injection point: start of the grid's item tap handler (fragment, view, items, position).
     *
     * @return true when the feed was opened, so Instagram's single-post viewer is skipped.
     */
    public static boolean openFeed(Object fragment, Object view, List items, int index) {
        try {
            if (fragment == null || items == null || index < 0 || index >= items.size()) {
                return false;
            }
            ArrayList<String> ids = new ArrayList<>();
            int start = -1;
            for (int i = 0; i < items.size(); i++) {
                String id = mediaId(items.get(i));
                if (id == null) continue;
                int existing = ids.indexOf(id);
                if (existing < 0) {
                    ids.add(id);
                    existing = ids.size() - 1;
                }
                if (i == index) start = existing;
            }
            // Tapped item is not a post/reel (e.g. a link): leave it to Instagram.
            if (start < 0 || ids.isEmpty()) return false;

            Activity activity = (Activity) call(fragment, "getActivity");
            if (activity == null) return false;
            String token = sessionToken(fragment, activity);
            if (token == null) {
                Log.w(TAG, "no session token, using Instagram's viewer");
                return false;
            }

            Bundle args = new Bundle();
            args.putString(SESSION_KEY, token);
            args.putString("ContextualFeedFragment.ARGUMENT_CONTEXTUAL_FEED_MODE", "Static");
            args.putString("ContextualFeedFragment.ARGUMENT_FEED_TITLE", title(activity));
            args.putString("ContextualFeedFragment.ARGUMENT_MODULE_NAME", moduleName(fragment));
            args.putStringArrayList("ContextualFeedFragment.ARGUMENT_MEDIA_ID_LIST", ids);
            // Instagram reads the starting item as its media ID string, not an index.
            args.putString("ContextualFeedFragment.ARGUMENT_MEDIA_INITIAL_POSITION", ids.get(start));

            Class<?> modal = Class.forName(MODAL_ACTIVITY, false, activity.getClassLoader());
            Intent intent = new Intent(activity, modal);
            intent.putExtra("fragment_name", "contextual_feed");
            intent.putExtra("fragment_arguments", args);
            Intent current = activity.getIntent();
            if (current != null && current.getExtras() != null) {
                intent.putExtra("source_activity_arguments", current.getExtras());
            }
            intent.putExtra("will_fit_system_windows", true);
            intent.putExtra("apply_status_bar_inset", true);
            intent.putExtra("apply_navigation_bar_inset", true);

            // Remember the grid position now, in case Instagram rebuilds the grid meanwhile.
            onPause(fragment);
            activity.startActivity(intent);
            return true;
        } catch (Throwable t) {
            Log.e(TAG, "openFeed failed, using Instagram's viewer", t);
            return false;
        }
    }

    private static String mediaId(Object item) {
        if (item == null) return null;
        try {
            Object media = item;
            if (!MEDIA_CLASS.equals(item.getClass().getName())) {
                media = null;
                for (Method m : item.getClass().getMethods()) {
                    if (m.getParameterTypes().length == 0
                            && MEDIA_CLASS.equals(m.getReturnType().getName())) {
                        media = m.invoke(item);
                        break;
                    }
                }
            }
            if (media == null) return null;
            Object id = media.getClass().getMethod("getId").invoke(media);
            return id instanceof String && !((String) id).isEmpty() ? (String) id : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static String sessionToken(Object fragment, Activity activity) {
        Object f = fragment;
        for (int depth = 0; f != null && depth < 6; depth++) {
            try {
                Bundle b = (Bundle) call(f, "getArguments");
                String token = b != null ? b.getString(SESSION_KEY) : null;
                if (token != null) return token;
                f = call(f, "getParentFragment");
            } catch (Throwable t) {
                break;
            }
        }
        Intent intent = activity.getIntent();
        Bundle extras = intent != null ? intent.getExtras() : null;
        if (extras != null) {
            String token = extras.getString(SESSION_KEY);
            if (token != null) return token;
            Bundle fragmentArgs = extras.getBundle("fragment_arguments");
            if (fragmentArgs != null) return fragmentArgs.getString(SESSION_KEY);
        }
        return null;
    }

    private static String moduleName(Object fragment) {
        try {
            Object name = call(fragment, "getModuleName");
            if (name instanceof String) return (String) name;
        } catch (Throwable ignored) {
        }
        return "direct_thread_shared_posts";
    }

    private static String title(Activity activity) {
        String lang = activity.getResources().getConfiguration().getLocales().get(0).getLanguage();
        return "el".equals(lang) ? "Κοινοποιήσεις" : "Shared";
    }

    // ------------------------------------------------------------------------------------------
    // Keep the scroll position
    // ------------------------------------------------------------------------------------------

    /** Injection point: start of the grid fragment's onPause(). */
    public static void onPause(Object fragment) {
        try {
            stopRestorer(fragment);
            View rv = recyclerView(fragment);
            if (rv == null) return;
            Object lm = call(rv, "getLayoutManager");
            if (lm == null) return;
            int pos = (Integer) call(lm, "findFirstVisibleItemPosition");
            if (pos < 0) return;
            View child = (View) callWith(lm, "findViewByPosition", new Class[]{int.class}, pos);
            int offset = child != null ? child.getTop() - rv.getPaddingTop() : 0;
            SAVED.put(fragment, new int[]{pos, offset});
        } catch (Throwable t) {
            Log.w(TAG, "save position failed", t);
        }
    }

    /** Injection point: start of the grid fragment's onResume(). */
    public static void onResume(Object fragment) {
        try {
            int[] saved = SAVED.get(fragment);
            if (saved == null) return;
            View rv = recyclerView(fragment);
            if (rv == null) return;
            stopRestorer(fragment);
            Restorer r = new Restorer(rv, saved[0], saved[1]);
            RESTORERS.put(fragment, r);
            r.start();
        } catch (Throwable t) {
            Log.w(TAG, "restore position failed", t);
        }
    }

    private static void stopRestorer(Object fragment) {
        Restorer old = RESTORERS.remove(fragment);
        if (old != null) old.stop();
    }

    /**
     * Puts the grid back at the saved item whenever Instagram (re)loads the list, until the
     * user scrolls by hand or the window ends. If fewer items are loaded than needed, it
     * scrolls to the end so the grid's own "load more" fetches the next page.
     */
    private static final class Restorer implements ViewTreeObserver.OnGlobalLayoutListener, Runnable {
        private final View rv;
        private final int pos;
        private final int offset;
        private boolean stopped;
        private int lastPageRequest = -1;

        Restorer(View rv, int pos, int offset) {
            this.rv = rv;
            this.pos = pos;
            this.offset = offset;
        }

        void start() {
            rv.getViewTreeObserver().addOnGlobalLayoutListener(this);
            rv.post(new Runnable() {
                @Override
                public void run() {
                    check();
                }
            });
            rv.postDelayed(this, RESTORE_WINDOW_MS);
        }

        /** Timeout. */
        @Override
        public void run() {
            stop();
        }

        void stop() {
            if (stopped) return;
            stopped = true;
            try {
                rv.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                rv.removeCallbacks(this);
            } catch (Throwable ignored) {
            }
        }

        @Override
        public void onGlobalLayout() {
            check();
        }

        private void check() {
            if (stopped) return;
            try {
                Object state = call(rv, "getScrollState");
                if (state instanceof Integer && (Integer) state == 1) { // SCROLL_STATE_DRAGGING
                    stop();
                    return;
                }
                Object adapter = call(rv, "getAdapter");
                Object lm = call(rv, "getLayoutManager");
                if (adapter == null || lm == null) return;
                int count = (Integer) call(adapter, "getItemCount");
                if (count <= 0) return;
                if (count > pos) {
                    int first = (Integer) call(lm, "findFirstVisibleItemPosition");
                    if (first != pos) {
                        callWith(lm, "scrollToPositionWithOffset",
                                new Class[]{int.class, int.class}, pos, offset);
                    }
                } else if (lastPageRequest != count) {
                    lastPageRequest = count;
                    callWith(lm, "scrollToPosition", new Class[]{int.class}, count - 1);
                }
            } catch (Throwable t) {
                Log.w(TAG, "restore check failed", t);
                stop();
            }
        }
    }

    // ------------------------------------------------------------------------------------------
    // Reflection helpers
    // ------------------------------------------------------------------------------------------

    private static View recyclerView(Object fragment) {
        Class<?> c = fragment.getClass();
        while (c != null && c != Object.class) {
            for (Field f : c.getDeclaredFields()) {
                if (isRecyclerView(f.getType())) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(fragment);
                        if (v instanceof View) return (View) v;
                    } catch (Throwable ignored) {
                    }
                }
            }
            c = c.getSuperclass();
        }
        return null;
    }

    private static boolean isRecyclerView(Class<?> type) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            if (RECYCLER_VIEW.equals(c.getName())) return true;
        }
        return false;
    }

    private static Object call(Object target, String name) throws Exception {
        return callWith(target, name, new Class[0]);
    }

    private static Object callWith(Object target, String name, Class<?>[] types, Object... args)
            throws Exception {
        Method m = findMethod(target.getClass(), name, types);
        if (m == null) throw new NoSuchMethodException(target.getClass().getName() + "." + name);
        return m.invoke(target, args);
    }

    private static Method findMethod(Class<?> c, String name, Class<?>[] types) {
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            try {
                Method m = k.getDeclaredMethod(name, types);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
            }
        }
        try {
            return c.getMethod(name, types);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }
}

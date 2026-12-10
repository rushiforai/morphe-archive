package app.morphe.extension.chmate;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;

/** Limits a confirmed HOME post-history deletion to its posted timestamp. */
public final class PostedHistoryDeletion {
    static final String KEY = "keepBrowsingHistoryOnPostedThreadDelete";
    private static final Map<Object, Boolean> postedDialogs = new WeakHashMap<>();
    private static final ThreadLocal<WeakReference<Object>> legacyOrigin = new ThreadLocal<>();

    private PostedHistoryDeletion() {}

    public static void markDialog(Bundle args, Object home) {
        if (postedHome(home)) args.putBoolean(KEY, true);
    }

    private static boolean postedHome(Object home) {
        if (home != null && home.getClass().getName().equals("jp.syoboi.a2chMate.ui.home.HomeFragment")) {
            try {
                Object lazy = field(home, "o");
                Method getValue = lazy.getClass().getMethod("getValue");
                getValue.setAccessible(true);
                Object mode = field(getValue.invoke(lazy), "j");
                Method read = mode.getClass().getMethod("d");
                read.setAccessible(true);
                Object selection = read.invoke(mode);
                if (selection != null) return NativeFields.find(selection.getClass(), "b").getInt(selection) == 104;
            } catch (ReflectiveOperationException error) {
                android.util.Log.w("Haiagaru", "Post history HOME tab unavailable", error);
            }
        }
        return HomeThreadOrder.mode(home) == 104;
    }

    public static void captureLegacyOrigin(Object home, Object threadUrl) {
        legacyOrigin.remove();
        if (HomeThreadOrder.mode(home) == 104) legacyOrigin.set(new WeakReference<>(threadUrl));
    }

    public static void markLegacyDialog(Bundle args, Object threadUrl) {
        WeakReference<Object> saved = legacyOrigin.get();
        legacyOrigin.remove();
        if (saved != null && saved.get() == threadUrl) args.putBoolean(KEY, true);
    }

    public static void inheritLegacyDialog(Object confirmation, Object properties) {
        try {
            Bundle origin = arguments(properties);
            if (origin == null || !origin.getBoolean(KEY)) return;
            Bundle args = arguments(confirmation);
            if (args == null) {
                args = new Bundle();
                confirmation.getClass().getMethod("setArguments", Bundle.class).invoke(confirmation, args);
            }
            args.putBoolean(KEY, true);
        } catch (ReflectiveOperationException error) {
            android.util.Log.w("Haiagaru", "Post history confirmation origin unavailable", error);
        }
    }

    public static void bindDialog(Object model, Object savedState) {
        bindDialog(model, savedState, true);
    }

    public static void bindLegacyDialog(Object model, Object savedState) {
        bindDialog(model, savedState, false);
    }

    private static void bindDialog(Object model, Object savedState, boolean modern) {
        try {
            Object handle = field(savedState, modern ? "c" : "a");
            Object posted = handle.getClass().getMethod(modern ? "e" : "d", String.class).invoke(handle, KEY);
            if (Boolean.TRUE.equals(posted)) {
                synchronized (postedDialogs) { postedDialogs.put(model, modern); }
            }
        } catch (ReflectiveOperationException error) {
            android.util.Log.w("Haiagaru", "Post history dialog origin unavailable", error);
        }
    }

    public static boolean remove(Object source, Object database, Object board, long threadId) {
        Context context = Haiagaru.applicationContextForExtension();
        if (context == null || !context.getSharedPreferences(Haiagaru.PREFS_NAME, 0).getBoolean(KEY, false)) {
            return false;
        }
        Boolean dialog;
        synchronized (postedDialogs) { dialog = postedDialogs.get(source); }
        try {
            boolean postedConfirmation = false;
            if (source != null && source.getClass().getName().equals("o.r8lambdaBzit5t9eqfA6lP9x96YlsSo49TU")) {
                Bundle args = arguments(source);
                postedConfirmation = args != null && args.getBoolean(KEY);
            }
            if (dialog == null && !postedConfirmation && HomeThreadOrder.mode(source) != 104) return false;
            if (Boolean.TRUE.equals(dialog)) {
                long rowId = (long) database.getClass().getMethod("b", board.getClass(), long.class)
                        .invoke(database, board, threadId);
                if (rowId > 0) {
                    Object queries = field(database, "e");
                    queries.getClass().getMethod("haiagaruClearPostedTimestamp", long.class)
                            .invoke(queries, rowId);
                }
            } else {
                SQLiteDatabase sqlite = (SQLiteDatabase) field(field(database, "b"), "d");
                ContentValues change = new ContentValues(1);
                change.put("posted", 0L);
                int changed = sqlite.update("bookmarks", change, "name=? AND created=? AND posted>0",
                        new String[]{board.toString(), Long.toString(threadId)});
                if (changed != 0) {
                    boolean old = "0.8.10.191 dev".equals(RuntimeVersion.get(context));
                    new Handler(Looper.getMainLooper()).post(() -> refreshLegacy(old));
                }
            }
            return true;
        } catch (ReflectiveOperationException error) {
            // Once the user selected preservation, a failed update must not fall through to full deletion.
            throw new IllegalStateException("書込履歴を更新できませんでした", error);
        }
    }

    private static void refreshLegacy(boolean old) {
        for (Object home : GlobalSearchHome.liveHomes()) {
            if (HomeThreadOrder.mode(home) != 104) continue;
            try {
                Method sort = home.getClass().getDeclaredMethod(old ? "a" : "b", int.class, boolean.class);
                sort.setAccessible(true);
                sort.invoke(home, 104, false);
            } catch (ReflectiveOperationException error) {
                android.util.Log.w("Haiagaru", "Post history refresh unavailable", error);
            }
        }
    }

    private static Bundle arguments(Object fragment) throws ReflectiveOperationException {
        return (Bundle) fragment.getClass().getMethod("getArguments").invoke(fragment);
    }

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        Field field = NativeFields.find(owner.getClass(), name);
        return field.get(owner);
    }
}

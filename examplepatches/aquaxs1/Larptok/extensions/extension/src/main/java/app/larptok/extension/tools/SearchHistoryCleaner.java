package app.larptok.extension.tools;

import android.os.Process;
import android.os.SystemClock;
import android.util.Pair;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.larptok.extension.LarptokLog;
import app.larptok.extension.LarptokSettings;

/**
 * Deletes TikTok's saved searches on the phone by itself. TikTok's search history manager asks
 * {@link #prune} whenever one of its lists is read; old entries (by their own timestamp) leave
 * the manager's lists, and the manager then saves, or clears itself when nothing is left.
 */
public final class SearchHistoryCleaner {
    /** Minutes an entry is kept; 0 = off, -1 = until the next app start. */
    public static final String KEY = "search_history_keep";
    /** Searches before this moment (ms) go too: "Jetzt löschen" in the Hub. */
    public static final String KEY_CLEARED = "search_history_cleared_at";

    public static final int OFF = 0;
    public static final int APP_START = -1;

    private static final String SEARCH_HISTORY = "com.ss.android.ugc.aweme.search.model.SearchHistory";
    private static final long THROTTLE_MS = 2000;
    /** Before Android 7 the process start is unknown; the first history read stands in for it. */
    private static final long LOADED = System.currentTimeMillis();
    private static final Map<Object, Long> CHECKED = new WeakHashMap<Object, Long>();
    private static final Map<Class<?>, List<Field>> LIST_FIELDS = new WeakHashMap<Class<?>, List<Field>>();

    private SearchHistoryCleaner() {
    }

    public static int keepMinutes() {
        return LarptokSettings.getInt(KEY, OFF);
    }

    public static void setKeepMinutes(int minutes) {
        LarptokSettings.setInt(KEY, minutes);
        changed();
    }

    /** Removes every search made until now, the next time TikTok reads its history. */
    public static void clearNow() {
        LarptokSettings.setString(KEY_CLEARED, Long.toString(System.currentTimeMillis()));
        changed();
    }

    private static void changed() {
        synchronized (CHECKED) {
            CHECKED.clear();
        }
    }

    /** The oldest timestamp that stays, or 0 when nothing has to go. */
    static long cutoff() {
        long cutoff = 0;
        int minutes = keepMinutes();
        long now = System.currentTimeMillis();
        if (minutes == APP_START) {
            cutoff = android.os.Build.VERSION.SDK_INT >= 24
                    ? now - (SystemClock.elapsedRealtime() - Process.getStartElapsedRealtime())
                    : LOADED;
        } else if (minutes > 0) {
            cutoff = now - minutes * 60000L;
        }
        try {
            String cleared = LarptokSettings.getString(KEY_CLEARED, null);
            if (cleared != null) cutoff = Math.max(cutoff, Long.parseLong(cleared));
        } catch (Throwable ignored) {
        }
        return cutoff;
    }

    /**
     * Called first in each of the manager's list getters. Answers 0 when nothing changed, 1 when
     * entries were removed (the manager saves), 2 when the account's history is now empty (the
     * manager clears itself, which also saves).
     */
    public static int prune(Object manager) {
        try {
            if (manager == null) return 0;
            long now = SystemClock.elapsedRealtime();
            synchronized (CHECKED) {
                Long last = CHECKED.get(manager);
                if (last != null && now - last < THROTTLE_MS) return 0;
                CHECKED.put(manager, now);
            }
            long cutoff = cutoff();
            if (cutoff <= 0) return 0;

            int removed = 0;
            boolean anyLeft = false;
            boolean sawList = false;
            List<Field> fields = listFields(manager.getClass());
            // First the account's own lists, so an emptied one is told apart from one that was empty.
            for (Field field : fields) {
                Object value = field.get(manager);
                if (!(value instanceof List) || !holdsHistory((List<?>) value)) continue;
                List<?> list = (List<?>) value;
                sawList = true;
                removed += pruneList(list, cutoff);
                if (!list.isEmpty()) anyLeft = true;
            }
            // Then every account's saved lists: (user id, searches) pairs.
            for (Field field : fields) {
                Object value = field.get(manager);
                if (!(value instanceof List)) continue;
                for (Object entry : (List<?>) value) {
                    if (!(entry instanceof Pair)) continue;
                    Object second = ((Pair<?, ?>) entry).second;
                    if (second instanceof List) removed += pruneList((List<?>) second, cutoff);
                }
            }
            if (removed == 0) return 0;
            LarptokLog.i("Search history: " + removed + " old search(es) deleted");
            return sawList && !anyLeft ? 2 : 1;
        } catch (Throwable t) {
            LarptokLog.e("Search history: could not delete old searches", t);
            return 0;
        }
    }

    /** Whether the list is one of search entries (an empty one counts: it may be the account's). */
    private static boolean holdsHistory(List<?> list) {
        for (Object entry : list) {
            return entry != null && entry.getClass().getName().equals(SEARCH_HISTORY);
        }
        return false;
    }

    private static int pruneList(List<?> list, long cutoff) {
        if (list.isEmpty() || !holdsHistory(list)) return 0;
        int removed = 0;
        try {
            Iterator<?> it = list.iterator();
            while (it.hasNext()) {
                Object entry = it.next();
                if (entry == null) continue;
                Field stamp = timestamp(entry.getClass());
                if (stamp == null) continue;
                if (stamp.getLong(entry) < cutoff) {
                    it.remove();
                    removed++;
                }
            }
        } catch (UnsupportedOperationException ignored) {
        } catch (Throwable t) {
            LarptokLog.e("Search history: list", t);
        }
        return removed;
    }

    private static Field timestamp(Class<?> type) {
        try {
            Field field = type.getField("timestamp");
            return field.getType() == long.class ? field : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static List<Field> listFields(Class<?> type) {
        synchronized (LIST_FIELDS) {
            List<Field> fields = LIST_FIELDS.get(type);
            if (fields != null) return fields;
            fields = new ArrayList<Field>();
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || !List.class.isAssignableFrom(field.getType())) continue;
                try {
                    field.setAccessible(true);
                    fields.add(field);
                } catch (Throwable ignored) {
                }
            }
            LIST_FIELDS.put(type, fields);
            return fields;
        }
    }
}

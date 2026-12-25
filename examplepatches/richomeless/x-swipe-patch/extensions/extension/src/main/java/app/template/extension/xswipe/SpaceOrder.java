package app.template.extension.xswipe;

import android.os.SystemClock;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lists speakers with an open mic before muted ones; inside each group, in the order they were
 * first seen as speakers. A mic change moves the speaker only after it has lasted a while.
 * Host and co-hosts keep their places.
 */
public final class SpaceOrder {
    private static final long DELAY_MS = 1000;

    private static final ConcurrentHashMap<Object, Integer> INDEX = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Object, Speaker> SPEAKERS = new ConcurrentHashMap<>();
    private static Object host;
    private static int nextRank;

    private static final class Speaker {
        int rank;
        boolean shownMuted;
        long changedAt;
    }

    private static final class Entry {
        final Object user;
        final Speaker state;

        Entry(Object user, Speaker state) {
            this.user = user;
            this.state = state;
        }
    }

    /** Takes and returns the participant list (com.x.spaces.model.u). */
    public static synchronized Object sort(Object value) {
        try {
            List<?> list = (List<?>) value;
            List<Object> result = new ArrayList<Object>(list);

            // A different host means a different Space: start the order again.
            for (Object user : result) {
                if (!"Host".equals(role(user))) continue;
                Object key = key(user);
                if (host != null && !host.equals(key)) {
                    SPEAKERS.clear();
                    nextRank = 0;
                }
                host = key;
            }

            long now = SystemClock.elapsedRealtime();
            List<Integer> slots = new ArrayList<>();
            List<Entry> speakers = new ArrayList<>();
            for (int i = 0; i < result.size(); i++) {
                Object user = result.get(i);
                if (!"Speaker".equals(role(user))) {
                    // Demoted or made co-host: a later promotion goes to the end.
                    SPEAKERS.remove(key(user));
                    continue;
                }
                slots.add(i);
                speakers.add(new Entry(user, track(user, now)));
            }

            Collections.sort(speakers, new Comparator<Entry>() {
                @Override
                public int compare(Entry a, Entry b) {
                    if (a.state.shownMuted != b.state.shownMuted) return a.state.shownMuted ? 1 : -1;
                    return a.state.rank - b.state.rank;
                }
            });
            for (int i = 0; i < slots.size(); i++) result.set(slots.get(i), speakers.get(i).user);
            for (int i = 0; i < result.size(); i++) INDEX.put(key(result.get(i)), i);
            return result;
        } catch (Throwable t) {
            Log.e("XSpaceOrder", "sort", t);
            return value;
        }
    }

    private static Speaker track(Object user, long now) throws Exception {
        boolean muted = user.getClass().getField("e").getBoolean(user);
        Object key = key(user);
        Speaker state = SPEAKERS.get(key);
        if (state == null) {
            state = new Speaker();
            state.rank = nextRank++;
            state.shownMuted = muted;
            SPEAKERS.put(key, state);
        } else if (muted == state.shownMuted) {
            state.changedAt = 0;
        } else if (state.changedAt == 0) {
            state.changedAt = now;
        } else if (now - state.changedAt >= DELAY_MS) {
            state.shownMuted = muted;
            state.changedAt = 0;
        }
        return state;
    }

    private static String role(Object user) throws Exception {
        return ((Enum<?>) user.getClass().getField("d").get(user)).name();
    }

    private static Object key(Object user) throws Exception {
        Object key = user.getClass().getField("h").get(user);
        return key != null ? key : user.getClass().getField("a").get(user);
    }

    static int indexOf(Object key) {
        Integer index = key == null ? null : INDEX.get(key);
        return index == null ? -1 : index;
    }
}

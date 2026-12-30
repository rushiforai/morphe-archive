package app.morphe.extension.tiktok.plus.comments;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** One timestamp per visit, one entry per watched thread. No comment bodies or author names. */
final class Visits {
    private static final String STORE = "blueit.discussions.v1";
    private final SharedPreferences data;
    private final String scope;
    private final String video;
    private final long previous;
    private final long started;

    Visits(Context context, String account, String id, long now) {
        data = context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
        scope = account + "/";
        video = id;
        String key = scope + "visit/" + id;
        previous = data.getLong(key, 0);
        started = now;
        data.edit().putLong(key, now).apply();
        trim("visit/", 300);
    }

    private void trim(String kind, int limit) {
        int count = 0;
        long oldest = Long.MAX_VALUE;
        String victim = null;
        for (Map.Entry<String, ?> row : data.getAll().entrySet()) {
            if (!row.getKey().startsWith(scope + kind) || !(row.getValue() instanceof Long)) continue;
            count++;
            long time = (long) row.getValue();
            if (time < oldest) { oldest = time; victim = row.getKey(); }
        }
        if (count > limit && victim != null) data.edit().remove(victim).apply();
    }

    private String thread(String root) { return scope + "watch/" + video + "/" + root; }

    boolean watched(String root) { return data.contains(thread(root)); }

    void watch(String root, boolean value) {
        if (value) {
            String seq = scope + "bookmarkOrder";
            long order = Math.max(started * 1000, data.getLong(seq, 0) + 1);
            data.edit().putLong(thread(root), order).putLong(seq, order).apply();
            trim("watch/", 100);
        } else data.edit().remove(thread(root)).apply();
    }

    boolean isNew(long time) {
        // An older item first encountered due to ranking/pagination is not a new comment.
        return previous > 0 && time > previous && time <= started;
    }

    static List<String> bookmarks(Context context, String account) {
        String prefix = account + "/watch/";
        SharedPreferences data = context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
        ArrayList<String> ids = new ArrayList<>();
        for (String key : data.getAll().keySet()) if (key.startsWith(prefix)) ids.add(key.substring(prefix.length()));
        java.util.Collections.sort(ids, (a, b) -> Long.compare(data.getLong(prefix + b, 0), data.getLong(prefix + a, 0)));
        return ids;
    }

    static void remove(Context context, String account, String id) {
        context.getSharedPreferences(STORE, Context.MODE_PRIVATE).edit().remove(account + "/watch/" + id).apply();
    }

    static void clear(Context context) {
        context.getSharedPreferences(STORE, Context.MODE_PRIVATE).edit().clear().apply();
    }
}

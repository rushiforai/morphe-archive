package app.morphe.extension.tiktok.plus.social;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Device-local, bounded index of confirmed shares. No messages, names or media. */
final class ShareLedger {
    static final long DAY = 86_400_000L;
    static final long RETENTION = 30 * DAY;
    static final int CAPACITY = 1000;
    private static long nextSweep;
    private static final String FILE = "blueit_share_history_v1";

    private ShareLedger() {}

    static boolean valid(String id) {
        return id != null && id.length() > 0 && id.length() <= 160
                && !"0".equals(id) && !"-1".equals(id) && !"null".equals(id)
                && id.trim().length() == id.length() && id.indexOf('\0') == -1;
    }

    static String key(String... ids) {
        try {
            MessageDigest hash = MessageDigest.getInstance("SHA-256");
            for (String id : ids) {
                if (!valid(id)) return null;
                hash.update(id.getBytes(StandardCharsets.UTF_8));
                hash.update((byte) 0);
            }
            return Base64.encodeToString(hash.digest(), Base64.NO_WRAP | Base64.URL_SAFE | Base64.NO_PADDING);
        } catch (NoSuchAlgorithmException impossible) {
            return null;
        }
    }

    private static SharedPreferences file(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    static synchronized void clear(Context context) {
        file(context).edit().clear().apply();
        nextSweep = 0;
    }

    static synchronized void prune(Context context, long now) {
        if (now < nextSweep && now >= nextSweep - DAY) return;
        trim(file(context), now, CAPACITY);
        nextSweep = now + DAY;
    }

    private static void trim(SharedPreferences prefs, long now, int limit) {
        Map<String, ?> all = prefs.getAll();
        List<String> keys = new ArrayList<>();
        SharedPreferences.Editor edit = prefs.edit();
        for (Map.Entry<String, ?> item : all.entrySet()) {
            if (!(item.getValue() instanceof Long) || !fresh((Long) item.getValue(), now)) {
                edit.remove(item.getKey());
            } else {
                keys.add(item.getKey());
            }
        }
        if (keys.size() > limit) {
            Collections.sort(keys, (a, b) -> Long.compare((Long) all.get(a), (Long) all.get(b)));
            for (int i = 0; i < keys.size() - limit; ++i) edit.remove(keys.get(i));
        }
        edit.apply();
    }

    private static boolean fresh(long when, long now) {
        return when > 0 && when <= now && now - when < RETENTION;
    }

    private static String entry(String account, String video, String recipient) {
        String group = key(account, video);
        String target = key(account, video, recipient);
        return group == null || target == null ? null : group + "." + target;
    }

    // Only read the bounded index when the user explicitly opens the menu.
    static String summary(Context context, String account, String video, long now) {
        String prefix = key(account, video);
        if (prefix == null) return "";
        long last = 0;
        int count = 0;
        for (Map.Entry<String, ?> item : file(context).getAll().entrySet()) {
            if (!(item.getValue() instanceof Long) || !item.getKey().startsWith(prefix + ".")) continue;
            long time = (Long) item.getValue();
            if (!fresh(time, now)) continue;
            last = Math.max(last, time);
            count++;
        }
        return count == 0 ? "" : relative(last, now) + " · " + count + (count == 1 ? " recipient" : " recipients");
    }

    static synchronized void sent(Context context, String account, String video,
                                  String recipient, long when) {
        String id = entry(account, video, recipient);
        if (id == null || when <= 0) return;
        SharedPreferences prefs = file(context);
        if (prefs.getLong(id, 0) > when) return;
        if (!prefs.contains(id) && prefs.getAll().size() >= CAPACITY)
            trim(prefs, when, CAPACITY - 1);
        prefs.edit().putLong(id, when).apply();
    }

    static long last(Context context, String account, String video, String recipient, long now) {
        String id = entry(account, video, recipient);
        if (id == null) return 0;
        long saved = file(context).getLong(id, 0);
        return fresh(saved, now) ? saved : 0;
    }

    static String relative(long when, long now) {
        if (!fresh(when, now)) return "";
        long elapsed = now - when;
        if (elapsed < 60_000L) return "Sent now";
        if (elapsed < 3_600_000L) return "Sent " + elapsed / 60_000L + "m ago";
        if (elapsed < DAY) return "Sent " + elapsed / 3_600_000L + "h ago";
        return "Sent " + elapsed / DAY + "d ago";
    }
}

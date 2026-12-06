package app.morphe.extension.chmate;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/** Expire only the native ID rule that was registered with the one-day option. */
final class TemporaryIdNg {
    static final String SHOW_OPTION = "temporaryIdNgOption";
    static final boolean DEFAULT = false;
    static final String OPTION_TITLE = "NG登録時に「このIDを1日だけNGにする」を表示";
    static final String OPTION_HELP = "IDのNG登録時に24時間だけ有効にする選択肢を表示します。"
            + "スレ限定と併用できます。期限付きIDは共有NGに送信しません。初期OFFです。";
    private static final String PREFS = "haiagaru_temporary_id_ng";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static Runnable nextExpiry;

    private TemporaryIdNg() {}

    static boolean showOption(Context context) {
        return FeatureSwitches.prefs(context).getBoolean(SHOW_OPTION, DEFAULT);
    }

    private static SharedPreferences expiryPrefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String key(NativeNgStore.Entry entry) {
        return entry.timestamp + ":" + entry.flags + ":" + (entry.board == null ? "" : entry.board)
                + "\n" + entry.pattern;
    }

    static boolean isTemporary(Context context, NativeNgStore.Entry entry) {
        return expiryPrefs(context).contains(key(entry));
    }

    static boolean register(Context context, NativeNgStore store, Object item)
            throws ReflectiveOperationException {
        NativeNgStore.Entry added = new NativeNgStore.Entry(item);
        for (NativeNgStore.Entry existing : store.entries()) {
            if (existing.pattern.equals(added.pattern) && Objects.equals(existing.board, added.board)) return false;
        }
        SharedPreferences prefs = expiryPrefs(context);
        String key = key(added);
        // Record the deadline first so the native save observer cannot share this rule.
        if (!prefs.edit().putLong(key, System.currentTimeMillis() + TimeUnit.DAYS.toMillis(1)).commit())
            throw new IllegalStateException("NGの有効期限を保存できませんでした");
        try {
            store.updateAndVerify(null, item);
        } finally {
            schedule(context);
        }
        return true;
    }

    static void schedule(Context context) {
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        Context owner = app;
        if (Looper.myLooper() == Looper.getMainLooper()) arm(owner, 0);
        else MAIN.post(() -> arm(owner, 0));
    }

    private static void arm(Context context, long delay) {
        if (nextExpiry != null) MAIN.removeCallbacks(nextExpiry);
        nextExpiry = () -> {
            nextExpiry = null;
            try {
                long next = removeExpired(context, System.currentTimeMillis());
                if (next != Long.MAX_VALUE) arm(context, Math.max(1, next - System.currentTimeMillis()));
            } catch (ReflectiveOperationException | RuntimeException error) {
                Log.w("Haiagaru", "Unable to expire temporary NG IDs", error);
                arm(context, TimeUnit.MINUTES.toMillis(1));
            }
        };
        MAIN.postDelayed(nextExpiry, delay);
    }

    static long removeExpired(Context context, long now) throws ReflectiveOperationException {
        SharedPreferences prefs = expiryPrefs(context);
        Set<String> expired = new HashSet<>();
        long next = Long.MAX_VALUE;
        for (Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
            if (!(entry.getValue() instanceof Long) || (Long) entry.getValue() <= now)
                expired.add(entry.getKey());
            else next = Math.min(next, (Long) entry.getValue());
        }
        if (expired.isEmpty()) return next;
        NativeNgStore store = new NativeNgStore(context, "ID");
        List<NativeNgStore.Entry> before = store.entries();
        List<Object> retained = new ArrayList<>(before.size());
        for (NativeNgStore.Entry entry : before) {
            if (!expired.contains(key(entry))) retained.add(entry.nativeItem);
        }
        if (retained.size() != before.size()) store.replace(before, retained);
        SharedPreferences.Editor editor = prefs.edit();
        for (String entry : expired) editor.remove(entry);
        editor.apply();
        return next;
    }
}

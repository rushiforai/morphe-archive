package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

import app.ra1nify.f4t.extension.twitter.backend.BackendServices;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/**
 * Persistent offline queue for idempotent user actions (like, retweet, bookmark, follow).
 * Deduplicates by (action, targetId) so the latest desired state wins, and replays items
 * when connectivity returns or the user refreshes.
 */
final class DurableActionsQueue {

    static final class Entry {
        final String action;
        final String targetId;
        final boolean desiredState;
        final long queuedAtMs;
        int attempts;
        long nextRetryAtMs;

        Entry(String action, String targetId, boolean desiredState,
              long queuedAtMs, int attempts, long nextRetryAtMs) {
            this.action = action != null ? action : "";
            this.targetId = targetId != null ? targetId : "";
            this.desiredState = desiredState;
            this.queuedAtMs = queuedAtMs;
            this.attempts = attempts;
            this.nextRetryAtMs = nextRetryAtMs;
        }
    }

    private static final String TAG = "F4THarpy";
    private static final String PREFS = "f4t_harpy_durable";
    private static final String KEY_QUEUE = "queue_json";
    private static final int MAX_ENTRIES = 120;
    private static final int MAX_ATTEMPTS = 5;
    private static final long[] BACKOFF_MS = {
            5_000L, 15_000L, 45_000L, 120_000L, 300_000L
    };
    private static final String KEY_DROPPED = "dropped_count";
    private static final String KEY_DEAD_PREFIX = "dead_letter_";
    private static final int MAX_DEAD_LETTERS = 50;
    private static final String DROP_SERVER_REJECT = "server_reject";
    private static final String DROP_EXCEPTION = "exception";
    private static final String DROP_EVICTION = "eviction";
    private static final String DROP_RETRY_EXHAUSTED = "retry_exhausted";
    private static final String DROP_UNKNOWN_ACTION = "unknown_action";

    private static final Object QUEUE_LOCK = new Object();
    private static final AtomicBoolean FLUSHING = new AtomicBoolean(false);
    private static long queueGeneration;

    private DurableActionsQueue() {
    }

    private static SharedPreferences prefs(Context ctx) {
        Context app = ctx.getApplicationContext();
        return (app != null ? app : ctx).getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String queueKey(Context ctx) {
        return KEY_QUEUE + "_" + HarpyAccount.activeScopeKey(ctx);
    }

    private static String queueKeyForUser(long uid) {
        return KEY_QUEUE + "_u_" + (uid > 0L ? uid : 0L);
    }

    private static String deadLetterKeyForQueue(String queueKey) {
        return KEY_DEAD_PREFIX + queueKey;
    }

    private static String deadLetterKey(Context ctx) {
        return deadLetterKeyForQueue(queueKey(ctx));
    }

    private static String droppedKeyForQueue(String queueKey, String category) {
        return KEY_DROPPED + "_" + queueKey + "_" + category;
    }

    private static void incrementDroppedLocked(Context ctx, String queueKey,
                                               String category, int by) {
        if (ctx == null || queueKey == null || by <= 0) return;
        try {
            SharedPreferences p = prefs(ctx);
            SharedPreferences.Editor e = p.edit();
            String totalKey = droppedKeyForQueue(queueKey, "total");
            e.putInt(totalKey, p.getInt(totalKey, 0) + by);
            if (category != null && !category.isEmpty()) {
                String catKey = droppedKeyForQueue(queueKey, category);
                e.putInt(catKey, p.getInt(catKey, 0) + by);
            }
            e.apply();
        } catch (Throwable ignored) {
        }
    }

    private static void quarantineCorruptLocked(Context ctx, String key, String raw) {
        if (ctx == null || key == null || raw == null || raw.isEmpty()) return;
        try {
            String deadKey = deadLetterKeyForQueue(key);
            JSONArray dead;
            try {
                dead = new JSONArray(prefs(ctx).getString(deadKey, "[]"));
            } catch (Throwable ignored) {
                dead = new JSONArray();
            }
            dead.put(raw);
            while (dead.length() > MAX_DEAD_LETTERS) {
                JSONArray trimmed = new JSONArray();
                for (int i = 1; i < dead.length(); i++) {
                    trimmed.put(dead.opt(i));
                }
                dead = trimmed;
            }
            prefs(ctx).edit().putString(deadKey, dead.toString()).apply();
        } catch (Throwable ignored) {
        }
        Log.w(TAG, "durable queue corrupt payload quarantined len=" + raw.length());
        try {
            prefs(ctx).edit().remove(key).apply();
        } catch (Throwable ignored) {
        }
    }

    private static long resolveActiveUid(Context ctx) {
        long uid = HarpyAccount.getActiveUserIdValue();
        return uid > 0L ? uid : HarpyAccount.readActiveUserId(ctx);
    }

    static List<Entry> list(Context ctx) {
        if (ctx == null) return new ArrayList<>();
        synchronized (QUEUE_LOCK) {
            return readLocked(ctx, queueKey(ctx));
        }
    }

    private static List<Entry> readLocked(Context ctx, String key) {
        List<Entry> out = new ArrayList<>();
        if (ctx == null || key == null) return out;
        String raw = prefs(ctx).getString(key, "[]");
        if (raw == null || raw.trim().isEmpty()) return out;
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String action = o.optString("a", "");
                String targetId = o.optString("id", "");
                if (action.isEmpty() || targetId.isEmpty()) continue;
                out.add(new Entry(action, targetId, o.optBoolean("s", true),
                        o.optLong("t", 0L), o.optInt("n", 0), o.optLong("nr", 0L)));
            }
        } catch (Throwable t) {
            quarantineCorruptLocked(ctx, key, raw);
            return new ArrayList<Entry>();
        }
        return out;
    }

    static int count(Context ctx) {
        return list(ctx).size();
    }

    public static int droppedCount(Context ctx) {
        if (ctx == null) return 0;
        synchronized (QUEUE_LOCK) {
            try {
                return prefs(ctx).getInt(
                        droppedKeyForQueue(queueKey(ctx), "total"), 0);
            } catch (Throwable ignored) {
                return 0;
            }
        }
    }

    public static int deadLetterCount(Context ctx) {
        if (ctx == null) return 0;
        synchronized (QUEUE_LOCK) {
            try {
                String raw = prefs(ctx).getString(deadLetterKey(ctx), "[]");
                if (raw == null || raw.trim().isEmpty()) return 0;
                try {
                    return new JSONArray(raw).length();
                } catch (Throwable ignored) {
                    return 1;
                }
            } catch (Throwable ignored) {
                return 0;
            }
        }
    }

    static void enqueue(Context ctx, String action, String targetId, boolean desiredState) {
        if (ctx == null || action == null || action.isEmpty()
                || targetId == null || targetId.isEmpty()) {
            return;
        }
        synchronized (QUEUE_LOCK) {
            String key = queueKey(ctx);
            List<Entry> items = readLocked(ctx, key);
            for (int i = items.size() - 1; i >= 0; i--) {
                Entry e = items.get(i);
                if (action.equals(e.action) && targetId.equals(e.targetId)) {
                    items.remove(i);
                }
            }
            items.add(new Entry(action, targetId, desiredState,
                    System.currentTimeMillis(), 0, 0L));
            int evicted = 0;
            while (items.size() > MAX_ENTRIES) {
                items.remove(0);
                evicted++;
            }
            if (evicted > 0) {
                incrementDroppedLocked(ctx, key, DROP_EVICTION, evicted);
                Log.w(TAG, "durable queue evicted oldest entries count=" + evicted
                        + " size=" + items.size());
            }
            saveLocked(ctx, key, items);
            Log.i(TAG, "durable action queued action=" + action + " id=" + targetId
                    + " state=" + desiredState + " size=" + items.size());
        }
    }

    static void clear(Context ctx) {
        if (ctx == null) return;
        synchronized (QUEUE_LOCK) {
            queueGeneration++;
            prefs(ctx).edit().remove(queueKey(ctx)).apply();
        }
    }

    static void clearForUser(Context ctx, long uid) {
        if (ctx == null) return;
        synchronized (QUEUE_LOCK) {
            queueGeneration++;
            prefs(ctx).edit().remove(queueKeyForUser(uid)).apply();
        }
    }

    private static void saveLocked(Context ctx, String key, List<Entry> items) {
        JSONArray arr = new JSONArray();
        for (Entry e : items) {
            try {
                JSONObject o = new JSONObject();
                o.put("a", e.action);
                o.put("id", e.targetId);
                o.put("s", e.desiredState);
                o.put("t", e.queuedAtMs);
                o.put("n", e.attempts);
                o.put("nr", e.nextRetryAtMs);
                arr.put(o);
            } catch (Throwable ignored) {
            }
        }
        prefs(ctx).edit().putString(key, arr.toString()).apply();
    }

    static boolean isRetryableError(BackendTypes.Error err) {
        if (err == null) return false;
        String msg = err.message != null ? err.message.toLowerCase(Locale.ROOT) : "";
        if (err.httpCode == 0 && isPermanentSyntheticMessage(msg)) {
            return false;
        }
        if (err.httpCode == 999 || err.httpCode == 408 || err.httpCode == 429
                || (err.httpCode >= 500 && err.httpCode < 600)) {
            return true;
        }
        if (err.httpCode > 0) {
            return false;
        }
        if (err.kind == BackendTypes.ErrorKind.NETWORK) {
            return true;
        }
        return msg.contains("timeout") || msg.contains("timed out")
                || msg.contains("host") || msg.contains("connect")
                || msg.contains("socket") || msg.contains("network")
                || msg.contains("ioexception") || msg.contains("offline")
                || msg.contains("reset") || msg.contains("broken pipe")
                || msg.contains("eof") || msg.contains("unreachable")
                || msg.contains("dns");
    }

    private static boolean isPermanentSyntheticMessage(String lowerMsg) {
        if (lowerMsg == null || lowerMsg.isEmpty()) return false;
        return lowerMsg.contains("no active user")
                || lowerMsg.contains("invalid")
                || lowerMsg.contains("missing")
                || lowerMsg.contains("unavailable")
                || lowerMsg.contains("not supported")
                || lowerMsg.contains("unsupported")
                || lowerMsg.contains("unauthorized")
                || lowerMsg.contains("forbidden")
                || lowerMsg.contains("not found")
                || lowerMsg.contains("suspended");
    }

    private static long computeBackoffMs(int attempts) {
        int idx = Math.max(0, Math.min(attempts - 1, BACKOFF_MS.length - 1));
        return BACKOFF_MS[idx];
    }

    /** Replays pending durable actions sequentially when the backend is ready. */
    static void flush(final Context ctx) {
        flush(ctx, null);
    }

    static void flush(final Context ctx, final Runnable onComplete) {
        if (ctx == null || !HarpyBackend.isReady()) {
            if (onComplete != null) onComplete.run();
            return;
        }
        if (!FLUSHING.compareAndSet(false, true)) {
            if (onComplete != null) onComplete.run();
            return;
        }
        final Context app = ctx.getApplicationContext() != null
                ? ctx.getApplicationContext() : ctx;
        final long flushUserId;
        final String flushKey;
        final long flushGen;
        final List<Entry> due = new ArrayList<>();
        long now = System.currentTimeMillis();
        synchronized (QUEUE_LOCK) {
            flushUserId = resolveActiveUid(app);
            flushKey = queueKeyForUser(flushUserId);
            flushGen = queueGeneration;
            List<Entry> snapshot = readLocked(app, flushKey);
            for (Entry e : snapshot) {
                if (e.nextRetryAtMs <= now) {
                    due.add(e);
                }
            }
        }
        if (due.isEmpty()) {
            FLUSHING.set(false);
            if (onComplete != null) onComplete.run();
            return;
        }
        replayNext(app, flushUserId, flushKey, flushGen, due, 0, onComplete);
    }

    private static void applyItemOutcome(Context app, String flushKey, long flushGen,
                                         Entry target, boolean drop, String dropCategory) {
        synchronized (QUEUE_LOCK) {
            if (queueGeneration != flushGen) return;
            List<Entry> live = readLocked(app, flushKey);
            boolean changed = false;
            for (int i = live.size() - 1; i >= 0; i--) {
                Entry cur = live.get(i);
                if (!target.action.equals(cur.action)
                        || !target.targetId.equals(cur.targetId)
                        || target.desiredState != cur.desiredState
                        || target.queuedAtMs != cur.queuedAtMs) {
                    continue;
                }
                if (drop || target.attempts >= MAX_ATTEMPTS) {
                    live.remove(i);
                    if (dropCategory != null && !dropCategory.isEmpty()) {
                        incrementDroppedLocked(app, flushKey, dropCategory, 1);
                        Log.w(TAG, "durable action dropped category=" + dropCategory
                                + " action=" + target.action + " id=" + target.targetId);
                    }
                } else {
                    cur.attempts = target.attempts;
                    cur.nextRetryAtMs = target.nextRetryAtMs;
                }
                changed = true;
                break;
            }
            if (changed) {
                saveLocked(app, flushKey, live);
            }
        }
    }

    private static void replayNext(final Context app, final long flushUserId,
                                   final String flushKey, final long flushGen,
                                   final List<Entry> items, final int idx,
                                   final Runnable onComplete) {
        if (idx >= items.size() || !HarpyBackend.isReady()) {
            FLUSHING.set(false);
            if (onComplete != null) onComplete.run();
            return;
        }
        boolean aborted;
        synchronized (QUEUE_LOCK) {
            aborted = queueGeneration != flushGen || resolveActiveUid(app) != flushUserId;
        }
        if (aborted) {
            Log.i(TAG, "durable flush aborted due to account change or clear");
            FLUSHING.set(false);
            if (onComplete != null) onComplete.run();
            return;
        }
        final Entry entry = items.get(idx);
        BackendTypes.Callback<Boolean> cb = new BackendTypes.Callback<Boolean>() {
            @Override
            public void onSuccess(Boolean ok) {
                if (ok == null || !ok.booleanValue()) {
                    Log.w(TAG, "durable action rejected by server action=" + entry.action
                            + " id=" + entry.targetId);
                }
                applyItemOutcome(app, flushKey, flushGen, entry, true,
                        (ok == null || !ok.booleanValue()) ? DROP_SERVER_REJECT : null);
                replayNext(app, flushUserId, flushKey, flushGen, items, idx + 1, onComplete);
            }

            @Override
            public void onError(BackendTypes.Error err) {
                if (isRetryableError(err)) {
                    entry.attempts++;
                    entry.nextRetryAtMs = System.currentTimeMillis()
                            + computeBackoffMs(entry.attempts);
                    boolean exhausted = entry.attempts >= MAX_ATTEMPTS;
                    Log.w(TAG, "durable action retryable failure action=" + entry.action
                            + " id=" + entry.targetId + " attempts=" + entry.attempts
                            + " exhausted=" + exhausted
                            + " http=" + (err != null ? err.httpCode : 0));
                    applyItemOutcome(app, flushKey, flushGen, entry, exhausted,
                            exhausted ? DROP_RETRY_EXHAUSTED : null);
                } else {
                    Log.w(TAG, "durable action non-retryable failure action=" + entry.action
                            + " id=" + entry.targetId
                            + " http=" + (err != null ? err.httpCode : 0));
                    applyItemOutcome(app, flushKey, flushGen, entry, true,
                            DROP_SERVER_REJECT);
                }
                replayNext(app, flushUserId, flushKey, flushGen, items, idx + 1, onComplete);
            }
        };

        try {
            BackendServices.TweetService tweets = HarpyBackend.get().tweets();
            if ("like".equals(entry.action)) {
                tweets.setLiked(Long.parseLong(entry.targetId), entry.desiredState, cb);
            } else if ("retweet".equals(entry.action)) {
                tweets.setRetweeted(Long.parseLong(entry.targetId), entry.desiredState, cb);
            } else if ("bookmark".equals(entry.action)) {
                tweets.setBookmarked(Long.parseLong(entry.targetId), entry.desiredState, cb);
            } else if ("follow".equals(entry.action)) {
                HarpyBackend.get().users().setFollowing(entry.targetId, entry.desiredState, cb);
            } else {
                Log.w(TAG, "durable action dropped unknown action=" + entry.action
                        + " id=" + entry.targetId);
                applyItemOutcome(app, flushKey, flushGen, entry, true,
                        DROP_UNKNOWN_ACTION);
                replayNext(app, flushUserId, flushKey, flushGen, items, idx + 1, onComplete);
            }
        } catch (Throwable t) {
            Log.w(TAG, "durable action dropped after exception action=" + entry.action
                    + " id=" + entry.targetId, t);
            applyItemOutcome(app, flushKey, flushGen, entry, true, DROP_EXCEPTION);
            replayNext(app, flushUserId, flushKey, flushGen, items, idx + 1, onComplete);
        }
    }
}

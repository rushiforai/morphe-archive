package app.template.extension.zalo.schedule;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/** The scheduled messages of every account, one preference per message, with their files in a private folder. */
final class ScheduleStore {
    private ScheduleStore() { }

    private static final String TAG = "ScheduleStore";
    private static final String PREFS = "nezumi_schedule";
    /** A folder without a message is a copy that never finished; a copy in progress is younger than this. */
    private static final long STALE_DIR_MS = 24L * 60 * 60 * 1000;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static Map<String, ScheduledMessage> messages;
    /** Redraws the open list; runs on the main thread after every change. */
    static volatile Runnable listener;

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static Map<String, ScheduledMessage> loaded(Context context) {
        if (messages != null) return messages;
        messages = new LinkedHashMap<>();
        for (Map.Entry<String, ?> entry : prefs(context).getAll().entrySet()) {
            try {
                messages.put(entry.getKey(), ScheduledMessage.fromJson(new JSONObject((String) entry.getValue())));
            } catch (JSONException | ClassCastException damaged) {
                NezumiLog.e(Patch.SCHEDULE_MESSAGES, TAG, "unreadable scheduled message " + entry.getKey(), damaged);
            }
        }
        return messages;
    }

    /** The messages of {@code account}, soonest first. */
    static synchronized List<ScheduledMessage> of(Context context, String account) {
        List<ScheduledMessage> own = new ArrayList<>();
        for (ScheduledMessage message : loaded(context).values()) {
            if (message.account.equals(account)) own.add(message);
        }
        own.sort((left, right) -> Long.compare(left.at, right.at));
        return own;
    }

    static synchronized boolean isEmpty(Context context) {
        return loaded(context).isEmpty();
    }

    static synchronized ScheduledMessage get(Context context, String id) {
        return loaded(context).get(id);
    }

    /** Adds the message or writes its changes. On disk when this returns: a sent message must not come back. */
    static synchronized void save(Context context, ScheduledMessage message) {
        loaded(context).put(message.id, message);
        try {
            if (!prefs(context).edit().putString(message.id, message.toJson().toString()).commit()) {
                NezumiLog.w(Patch.SCHEDULE_MESSAGES, TAG, "could not write " + message.id);
            }
        } catch (JSONException failure) {
            NezumiLog.e(Patch.SCHEDULE_MESSAGES, TAG, "could not write " + message.id, failure);
        }
        changed();
    }

    static synchronized void remove(Context context, ScheduledMessage message) {
        loaded(context).remove(message.id);
        prefs(context).edit().remove(message.id).commit();
        delete(dir(context, message.id));
        changed();
    }

    static File dir(Context context, String id) {
        return new File(root(context), id);
    }

    private static File root(Context context) {
        return new File(context.getFilesDir(), "nezumi_schedule");
    }

    static synchronized void deleteStaleFiles(Context context) {
        File[] folders = root(context).listFiles();
        if (folders == null) return;
        SharedPreferences stored = prefs(context);
        for (File folder : folders) {
            if (!stored.contains(folder.getName())
                    && System.currentTimeMillis() - folder.lastModified() > STALE_DIR_MS) delete(folder);
        }
    }

    static void delete(File file) {
        File[] children = file.listFiles();
        if (children != null) for (File child : children) delete(child);
        if (file.exists() && !file.delete()) NezumiLog.w(Patch.SCHEDULE_MESSAGES, TAG, "could not delete " + file.getName());
    }

    private static void changed() {
        MAIN.post(() -> {
            Runnable open = listener;
            if (open != null) open.run();
        });
    }
}

package app.template.extension.zalo.autoreply;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.messages.OfficialAccounts;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;

/**
 * Auto replies kept and sent by this phone, for personal accounts: the server allows them none. Zalo's own list and
 * editor, still reachable from its settings search, keep working: their requests are applied to Zalo's local table instead of being sent. Accounts with a paid
 * package keep using the server.
 */
public final class AutoReply {
    private AutoReply() { }

    private static final Patch PATCH = Patch.CUSTOM_AUTO_REPLIES;
    private static final String TAG = "AutoReply";

    private static final int SYNC = 2090;

    private static final int LIMIT = 999;

    /** Zalo's recurrence of every template its editor makes. */
    private static final String DAILY = "[\"RRULE:FREQ=DAILY\"]";

    /** List version of a phone-owned list. Higher than any server version, so Zalo drops the server's pushes itself. */
    private static final long LOCAL_VERSION = Long.MAX_VALUE / 2;

    /** Lets Zalo store the incoming message and, after a cold start, load templates and contacts first. */
    private static final long SEND_DELAY_MS = 1500;

    /** Per account and person: when this account last wrote to them, by hand or automatically. */
    private static final String LAST_SENT_FILE = "nezumi_auto_reply_last_sent";

    public static final int[] INTERVAL_MINUTES = { 1, 15, 60, 24 * 60 };
    public static final int INTERVAL_DEFAULT = 60;

    /** Zalo's name for a notification reply. A separate object, so identity tells an automatic reply from a real one. */
    @SuppressWarnings("StringOperationCanBeSimplified")
    private static final String REPLY_SOURCE = new String("chat_send_reply_from_noti");

    private static final Object SENT_LOCK = new Object();

    // ---- settings ----

    public static int intervalMinutes(Context context) {
        int minutes = NezumiPrefs.integer(context, NezumiPrefs.AUTO_REPLY_INTERVAL_MINUTES, INTERVAL_DEFAULT);
        for (int choice : INTERVAL_MINUTES) {
            if (choice == minutes) return minutes;
        }
        return INTERVAL_DEFAULT;
    }

    public static String intervalLabel(int minutes, boolean vietnamese) {
        if (minutes < 60) return minutes + (vietnamese ? " phút" : minutes == 1 ? " minute" : " minutes");
        int hours = minutes / 60;
        return hours + (vietnamese ? " giờ" : hours == 1 ? " hour" : " hours");
    }

    // ---- templates ----

    /** True for a personal account, whose templates live on this phone. */
    public static boolean isLocal() {
        try {
            return AutoReplyBridge.packageId() == 0;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "account package unavailable", failure);
            return false;
        }
    }

    /** Raises the personal package's entry of one of Zalo's per-package limits. */
    public static void liftLimit(Map<String, Integer> limits) {
        Integer limit = limits.get("0");
        if (limit == null || limit != LIMIT) limits.put("0", LIMIT);
    }

    /** The active limit of accounts Zalo has no package table for. */
    public static int activeLimit(int limit) {
        return isLocal() ? LIMIT : limit;
    }

    /** Every request Zalo is about to send; true when it was handled here and must not leave the phone. */
    public static boolean onRequest(int command, Object request, byte[] params) {
        if (command < SYNC || command > AutoReplyRules.DELETE) return false;
        try {
            boolean local = isLocal();
            if (command == SYNC) {
                // The first list still comes from the server: it holds the two presets to edit.
                if (AutoReplyBridge.version() != LOCAL_VERSION) return false;
                if (!local) AutoReplyBridge.fetchFromServer();
                return true;
            }
            if (!local) return false;
            AutoReplyRules.Request change = AutoReplyRules.parse(command, params, System.currentTimeMillis());
            apply(command, change);
            AutoReplyBridge.succeed(request, new JSONObject());
            return true;
        } catch (JSONException | RuntimeException | LinkageError failure) {
            // The server then refuses the change and Zalo shows its error.
            NezumiLog.e(PATCH, TAG, "request " + command + " not handled locally", failure);
            return false;
        }
    }

    private static void apply(int command, AutoReplyRules.Request change) throws JSONException {
        long version = AutoReplyBridge.version();
        long id = change.template.id;
        if (command == AutoReplyRules.CREATE) {
            AutoReplyBridge.applyCreate(json(change), version, LOCAL_VERSION);
        } else if (command == AutoReplyRules.UPDATE) {
            AutoReplyBridge.applyUpdate(id, json(change), version, LOCAL_VERSION);
        } else {
            AutoReplyBridge.applyDelete(id, version, LOCAL_VERSION);
        }
        NezumiLog.i(PATCH, TAG, "template saved locally, command=" + command);
    }

    private static boolean change(int command, AutoReplyRules.Template template) {
        try {
            if (!isLocal()) return false;
            apply(command, new AutoReplyRules.Request(template, DAILY));
            return true;
        } catch (JSONException | RuntimeException | LinkageError failure) {
            NezumiLog.e(PATCH, TAG, "template not saved, command=" + command, failure);
            return false;
        }
    }

    /** Stores {@code template}, as a new one when its id is 0; false when it could not. */
    static boolean save(AutoReplyRules.Template template) {
        if (template.id != 0) return change(AutoReplyRules.UPDATE, template);
        return change(AutoReplyRules.CREATE, new AutoReplyRules.Template(System.currentTimeMillis(), template.enabled,
            template.start, template.end, template.content, (byte) template.scope, template.uids));
    }

    static boolean delete(AutoReplyRules.Template template) {
        return change(AutoReplyRules.DELETE, template);
    }

    /** Asks the server for its presets when this account never had a list. */
    static void fetchIfNeeded() {
        try {
            if (AutoReplyBridge.version() == 0) AutoReplyBridge.fetchFromServer();
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "presets not fetched", failure);
        }
    }

    private static JSONObject json(AutoReplyRules.Request change) throws JSONException {
        AutoReplyRules.Template template = change.template;
        // Zalo's reader appends an empty rule each time it loads this array.
        JSONArray recurrence = new JSONArray();
        JSONArray stored = new JSONArray(change.recurrence);
        for (int i = 0; i < stored.length(); i++) {
            if (!stored.optString(i).isEmpty()) recurrence.put(stored.optString(i));
        }
        return new JSONObject()
            .put("id", template.id)
            .put("enable", template.enabled)
            .put("startTime", template.start)
            .put("endTime", template.end)
            .put("recurrence", recurrence)
            .put("content", template.content)
            .put("customScope", new JSONObject().put("scope", template.scope).put("uids", new JSONArray(template.uids)));
    }

    // ---- replies ----

    /** A message new from the network: someone wrote, or this account wrote from another device. */
    public static void onIncomingMessage(Object message) {
        try {
            if (!isLocal()) return;
            String account = ZaloEnv.currentAccount(PATCH);
            String uid = AutoReplyBridge.thread(message);
            if (account == null || !isPerson(uid) || uid.equals(account)) return;
            long time = AutoReplyBridge.time(message);
            if (AutoReplyBridge.isMine(message) || account.equals(AutoReplyBridge.sender(message))) {
                noteSent(account, uid, time);
                return;
            }
            if (!AutoReplyRules.isAnswered(AutoReplyBridge.type(message))) return;
            if (Math.abs(AutoReplyBridge.now() - time) > AutoReplyRules.MAX_AGE_MS) return;
            // Starts loading the templates after a cold start.
            AutoReplyBridge.templates();
            new Handler(Looper.getMainLooper()).postDelayed(() -> reply(account, uid), SEND_DELAY_MS);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "incoming message not checked", failure);
        }
    }

    /** Send state of any chat message; 2 and up is sent. Only this account's own messages matter here. */
    public static void onMessageState(Object message, int state) {
        if (state < 2) return;
        try {
            if (!AutoReplyBridge.isMine(message)) return;
            String account = ZaloEnv.currentAccount(PATCH);
            String uid = AutoReplyBridge.thread(message);
            if (account != null && isPerson(uid)) noteSent(account, uid, AutoReplyBridge.time(message));
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "sent message not noted", failure);
        }
    }

    /** Read while Zalo stores a message: true keeps the chat unread and its notification. */
    public static boolean isAutoReply(Object message) {
        try {
            return AutoReplyBridge.source(message) == REPLY_SOURCE;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "message source not checked", failure);
            return false;
        }
    }

    private static boolean isPerson(String uid) {
        return uid != null && !uid.isEmpty() && !uid.startsWith("group_");
    }

    private static void reply(String account, String uid) {
        try {
            // The account may have changed during the delay.
            if (!isLocal() || !account.equals(ZaloEnv.currentAccount(PATCH))) return;
            Context context = ZaloEnv.appContext(PATCH);
            if (context == null || OfficialAccounts.isOfficialAccount(context, uid)) return;
            long now = AutoReplyBridge.now();
            if (now - lastSent(context, account, uid) < intervalMinutes(context) * 60_000L) return;
            AutoReplyRules.Template template = AutoReplyRules.pick(templates(), uid, AutoReplyBridge.isFriend(uid), now);
            if (template == null) return;
            // Noted before sending, so a failing send is not retried on every message.
            noteSent(account, uid, now);
            boolean sent = AutoReplyBridge.send(uid, template.content, REPLY_SOURCE);
            NezumiLog.i(PATCH, TAG, "auto reply, scope=" + template.scope + " queued=" + sent);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.e(PATCH, TAG, "auto reply failed", failure);
        }
    }

    /** Copies of the stored templates. */
    static List<AutoReplyRules.Template> templates() {
        List<AutoReplyRules.Template> copies = new ArrayList<>();
        synchronized (AutoReplyBridge.lock()) {
            for (Object item : AutoReplyBridge.templates()) {
                copies.add((AutoReplyRules.Template) AutoReplyBridge.template(item));
            }
        }
        return copies;
    }

    private static long lastSent(Context context, String account, String uid) {
        return context.getSharedPreferences(LAST_SENT_FILE, Context.MODE_PRIVATE).getLong(account + '|' + uid, 0);
    }

    private static void noteSent(String account, String uid, long time) {
        Context context = ZaloEnv.appContext(PATCH);
        if (context == null) return;
        long oldest = AutoReplyBridge.now() - INTERVAL_MINUTES[INTERVAL_MINUTES.length - 1] * 60_000L;
        if (time < oldest) return;
        synchronized (SENT_LOCK) {
            if (time <= lastSent(context, account, uid)) return;
            SharedPreferences prefs = context.getSharedPreferences(LAST_SENT_FILE, Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            for (Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
                if (entry.getValue() instanceof Long && (Long) entry.getValue() < oldest) editor.remove(entry.getKey());
            }
            editor.putLong(account + '|' + uid, time).apply();
        }
    }

    // ---- entry point ----

    /** Adds the auto-reply row under "Quick messages" in Zalo's Settings, Messages. */
    public static void addSettingsRow(LinearLayout root) {
        try {
            if (!isLocal()) return;
            Context context = root.getContext();
            for (int i = 0; i < root.getChildCount(); i++) {
                View anchor = root.getChildAt(i);
                if (anchor.getId() == View.NO_ID
                    || !"itemQuickMsg".equals(context.getResources().getResourceEntryName(anchor.getId()))) continue;
                View row = (View) anchor.getClass().getConstructor(Context.class).newInstance(context);
                row.getClass().getMethod("setTitle", CharSequence.class).invoke(row,
                    ZaloEnv.isVietnamese(PATCH, context) ? "Trả lời tự động" : "Auto replies");
                row.getClass().getMethod("setShowChevronRight", boolean.class).invoke(row, true);
                row.setOnClickListener(view -> AutoReplyPage.open(context));
                root.addView(row, i + 1, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                return;
            }
            NezumiLog.w(PATCH, TAG, "quick messages row not found, no auto-reply row");
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            NezumiLog.e(PATCH, TAG, "auto-reply row failed", failure);
        }
    }
}

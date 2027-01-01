package app.template.extension.zalo.vault;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.RecalledMessages;
import app.template.extension.zalo.vault.crypto.StreamingAead;

/**
 * Message backup: about once an hour, Zalo's rows of new and changed messages, and the deletions since the last
 * run, go to the vault as one or more encrypted packs ({@link TextPack}).
 *
 * <p>Objects, all encrypted with the vault key and named by {@link VaultKeys#objectKey} like media:
 * <ul>
 *   <li>per account, the list of its logs ({@code {"v":1,"logs":[...]}});</li>
 *   <li>per account and app install, a log: packs 0..next-1, and a head ({@code {"v":1,"next":n,"at":millis}}).</li>
 * </ul>
 * Each install writes only its own log, so two phones, or Zalo and its clone, never overwrite each other. A pack is
 * uploaded before the head counts it; nothing is deleted from the server.
 *
 * <p>Same conversations as media ({@link VaultWorker#eligible}). Left out: self-destructing messages, Zalo's hidden
 * chats, and messages not sent yet.
 */
public final class TextBackup {
    private TextBackup() { }

    private static final String TAG = VaultServices.TAG;
    private static final long HOUR = 60 * 60_000L;
    private static final long DAY = 24 * HOUR;
    /** A little under an hour, so hourly jobs do not skip every other run. */
    private static final long INTERVAL = 50 * 60_000L;
    /** Each scan goes back this far before the previous one: recalls and edits change recent rows. */
    private static final long OVERLAP = 2 * DAY;
    /** Rereads everything: messages Zalo restored or synced late are older than the overlap. */
    private static final long FULL_INTERVAL = 7 * DAY;
    private static final long MOBILE_DATA_AFTER = 3 * DAY;
    private static final int PAGE = 200;
    /** Zalo's row status of own messages not sent (0 or 1). Sent ones have 2 to 4, system notices -128. */
    private static final int LAST_UNSENT_STATUS = 1;
    private static final int PACK_BYTES = 2 << 20;
    /** Far above any pack: PACK_BYTES plus one page of rows, compressed. */
    private static final int MAX_OBJECT = 32 << 20;

    private static TextStore store;
    private static Future<?> last;
    private static volatile boolean running;

    /** Why a run stopped early; the next one continues. */
    static final class Aborted extends Exception {
        Aborted(String reason) {
            super(reason, null, false, false);
        }
    }

    static boolean enabled(Context context) {
        return VaultServices.active() && VaultConfig.prefs(context).getBoolean(VaultConfig.TEXT_ENABLED, false);
    }

    static synchronized TextStore store(Context context) {
        if (store == null) store = new TextStore(context);
        return store;
    }

    // ==================== scheduling ====================

    /** Queues a run unless one is queued or running; it does nothing when the last one is under an hour old. */
    static synchronized void schedule() {
        if (last != null && !last.isDone()) return;
        last = VaultServices.BACKFILL.submit(TextBackup::runSafely);
    }

    /** For the background job: waits for the queued run, at most {@code millis}. */
    static void await(long millis) {
        Future<?> current;
        synchronized (TextBackup.class) {
            current = last;
        }
        if (current == null || millis <= 0) return;
        try {
            current.get(millis, TimeUnit.MILLISECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException | TimeoutException unfinished) {
            NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "message backup still running when the job ended");
        }
    }

    private static void runSafely() {
        Context context = VaultServices.context();
        if (context == null || !VaultServices.isMainProcess() || !enabled(context)) return;
        attempt(context, false);
    }

    /**
     * For "Back up now", on the backup thread: runs at once. Without Wi-Fi under "Wi-Fi only" it needs
     * {@code mobileData}. False when messages are on and did not get through.
     */
    static boolean runManual(boolean mobileData) {
        Context context = VaultServices.context();
        if (context == null || !VaultServices.isMainProcess()) return false;
        if (!enabled(context)) return true;
        // Wi-Fi may have gone since the tap, which then asked nothing.
        if (!mobileData && VaultConfig.wifiOnly(context) && !VaultServices.onWifi(context)) return false;
        return attempt(context, true);
    }

    private static boolean attempt(Context context, boolean now) {
        running = true;
        try {
            return run(context, now) != null;
        } catch (Aborted aborted) {
            NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "message backup stopped: " + aborted.getMessage());
        } catch (IOException | GeneralSecurityException failure) {
            VaultWorker.recordFailure(context, failure, failure instanceof IOException);
            NezumiLog.w(Patch.CHAT_FILE_KEEPER, TAG, "message backup failed: " + VaultWorker.describe(failure));
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.e(Patch.CHAT_FILE_KEEPER, TAG, "message backup failed", failure);
        } finally {
            running = false;
        }
        return false;
    }

    // ==================== one run ====================

    /** Returns what was done, for the log; null when it was not time yet. */
    private static String run(Context context, boolean now) throws Aborted, IOException, GeneralSecurityException {
        Remote remote = Remote.open(context);
        if (remote == null) return null;
        String uid = remote.uid;
        TextStore store = store(context);
        TextStore.Log log = store.log(uid, S3Client.hex(remote.salt));
        long started = System.currentTimeMillis();
        if (!now && Math.abs(started - log.scannedAt) < INTERVAL) return null;
        SharedPreferences prefs = VaultConfig.prefs(context);
        long waitingSince = Math.max(log.scannedAt, prefs.getLong(VaultConfig.TEXT_ENABLED_AT, started));
        if (!now && VaultConfig.wifiOnly(context) && !VaultServices.onWifi(context) && started - waitingSince < MOBILE_DATA_AFTER) return null;

        boolean full = Math.abs(started - log.fullScanAt) >= FULL_INTERVAL;
        long since = full ? 0 : log.scannedAt - OVERLAP;
        Set<String> hidden = hiddenChats(context, uid);
        List<?> threads = ZVaultBridge.listThreads();
        if (threads == null) throw new Aborted("thread list unavailable");
        Map<String, VaultConfig.Override> overrides = VaultConfig.overrides(context);
        int groupLimit = VaultConfig.groupLimit(context);

        Writer writer = new Writer(store, log, remote);
        writer.addEvents(store.events(uid));
        int unreadable = 0;
        for (Object thread : threads) {
            String owner = VaultBackfill.ownerOf(thread);
            if (owner == null || hidden.contains(owner)) continue;
            if (!enabled(context)) throw new Aborted("switched off");
            if (!VaultWorker.eligible(context, owner, overrides, groupLimit)) continue;
            // Newest first. A page ends early when Zalo cannot read one of its rows, so only an empty one is the end.
            for (int offset = 0; ; offset += PAGE) {
                long readAt = System.currentTimeMillis();
                List<?> page = ZVaultBridge.newestMessages(owner, offset, PAGE);
                if (page == null) throw new Aborted("message query unavailable");
                if (page.isEmpty()) break;
                long oldest = Long.MAX_VALUE;
                for (Object message : page) {
                    oldest = Math.min(oldest, ZVaultBridge.timestamp(message));
                    try {
                        writer.add(readAt, owner, message);
                    } catch (RuntimeException failure) {
                        if (unreadable++ == 0) NezumiLog.w(Patch.CHAT_FILE_KEEPER, TAG, "message row unreadable", failure);
                    }
                }
                if (writer.bytes >= PACK_BYTES) writer.flush();
                if (oldest < since) break;
            }
        }
        writer.flush();
        // Empty pages also mean "database closed": only a still-open one proves the scan saw everything.
        checkAccount(uid);
        store.setScanned(log, started, full);
        VaultWorker.recordSuccess(context);
        String summary = (full ? "full, " : "") + threads.size() + " chats, " + writer.read + " read, " + writer.messages + " new or changed, "
            + writer.deletions + " deletions, " + writer.packs + " packs; left out: " + writer.unsent + " unsent, "
            + writer.selfDestruct + " self-destruct, " + writer.withoutId + " without id, " + unreadable + " unreadable; "
            + (System.currentTimeMillis() - started) / 1000 + " s";
        NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "message backup done: " + summary);
        return summary;
    }

    static void checkAccount(String uid) throws Aborted {
        if (!ZVaultBridge.chatReady() || !uid.equals(ZVaultBridge.currentUid())) throw new Aborted("account changed or database closed");
    }

    /** Conversations behind Zalo's hidden-chat PIN. Throws rather than guess: they must not be uploaded. */
    public static Set<String> hiddenChats(Context context, String uid) {
        Set<String> hidden = new HashSet<>();
        try (SQLiteDatabase db = SQLiteDatabase.openDatabase(context.getDatabasePath("zalo").getPath(), null,
                SQLiteDatabase.OPEN_READONLY);
             Cursor cursor = db.rawQuery("SELECT uid FROM uid_hidden_chat_table WHERE currentUserUid = ?", new String[] { uid })) {
            while (cursor.moveToNext()) hidden.add(cursor.getString(0));
        }
        return hidden;
    }

    /** Names of every object of this account's message backup, all installs; empty when the vault is not set up. */
    static Set<String> objectKeys(Context context) throws Aborted, IOException, GeneralSecurityException {
        Set<String> keys = new HashSet<>();
        Remote remote = Remote.open(context);
        if (remote == null) return keys;
        keys.add(remote.logsKey());
        for (String install : remote.logs()) {
            keys.add(remote.headKey(install));
            // One more than counted: a pack is uploaded before its head.
            for (int pack = remote.next(install); pack >= 0; pack--) keys.add(remote.packKey(install, pack));
        }
        return keys;
    }

    /** The message objects of one account on the server, decrypted. */
    static final class Remote {
        final String uid;
        final byte[] salt;
        private final S3Client client;
        private final byte[] key;

        private Remote(String uid, S3Client client, byte[] key, byte[] salt) {
            this.uid = uid;
            this.client = client;
            this.key = key;
            this.salt = salt;
        }

        /** For the logged-in account; null when the vault is not set up. */
        static Remote open(Context context) throws Aborted {
            byte[] salt = VaultConfig.vaultSalt(context);
            byte[] key = VaultConfig.vaultKey(context);
            S3Client client = VaultServices.client(context);
            if (salt == null || key == null || client == null) return null;
            if (!ZVaultBridge.chatReady()) throw new Aborted("chat database not ready");
            String uid = ZVaultBridge.currentUid();
            if (uid == null || uid.isEmpty()) throw new Aborted("not logged in");
            return new Remote(uid, client, key, salt);
        }

        String logsKey() {
            return VaultKeys.objectKey(salt, "text|" + uid, "logs", 0);
        }

        String headKey(String install) {
            return VaultKeys.objectKey(salt, "text|" + uid + '|' + install, "head", 0);
        }

        String packKey(String install, int pack) {
            return VaultKeys.objectKey(salt, "text|" + uid + '|' + install, "pack", pack);
        }

        /** The installs that have a log. */
        List<String> logs() throws IOException, GeneralSecurityException {
            byte[] stored = get(logsKey());
            List<String> logs = new ArrayList<>();
            try {
                JSONArray listed = stored == null ? new JSONArray() : parse(stored).getJSONArray("logs");
                for (int index = 0; index < listed.length(); index++) logs.add(listed.getString(index));
            } catch (JSONException invalid) {
                throw new GeneralSecurityException("unreadable message index", invalid);
            }
            return logs;
        }

        /** How many packs a log has. */
        int next(String install) throws IOException, GeneralSecurityException {
            byte[] stored = get(headKey(install));
            try {
                return stored == null ? 0 : parse(stored).getInt("next");
            } catch (JSONException invalid) {
                throw new GeneralSecurityException("unreadable message index", invalid);
            }
        }

        void put(String name, byte[] plain) throws IOException, GeneralSecurityException {
            ByteArrayOutputStream sealed = new ByteArrayOutputStream(plain.length + 128);
            StreamingAead.encrypt(key, name.getBytes(StandardCharsets.UTF_8), new ByteArrayInputStream(plain), sealed);
            client.putBytes(name, sealed.toByteArray());
        }

        byte[] get(String name) throws IOException, GeneralSecurityException {
            byte[] sealed = getSealed(name);
            return sealed == null ? null : open(name, sealed);
        }

        /** Still encrypted; null when the server does not have it. */
        byte[] getSealed(String name) throws IOException {
            return client.getBytes(name, MAX_OBJECT);
        }

        byte[] open(String name, byte[] sealed) throws IOException, GeneralSecurityException {
            ByteArrayOutputStream plain = new ByteArrayOutputStream();
            StreamingAead.decrypt(key, name.getBytes(StandardCharsets.UTF_8), new ByteArrayInputStream(sealed), plain);
            return plain.toByteArray();
        }
    }

    /** Collects records and uploads them as the next packs of this install's log. */
    private static final class Writer {
        private final TextStore store;
        private final TextStore.Log log;
        private final Remote remote;

        private final List<TextPack.Record> records = new ArrayList<>();
        private final List<TextStore.Seen> seen = new ArrayList<>();
        private final List<TextStore.Event> events = new ArrayList<>();
        private boolean opened;
        int bytes;
        int messages;
        int deletions;
        int packs;
        int read;
        int unsent;
        int selfDestruct;
        int withoutId;

        Writer(TextStore store, TextStore.Log log, Remote remote) {
            this.store = store;
            this.log = log;
            this.remote = remote;
        }

        void addEvents(List<TextStore.Event> pending) {
            for (TextStore.Event event : pending) records.add(event.record);
            events.addAll(pending);
        }

        void add(long readAt, String owner, Object message) {
            read++;
            // {clientMsgId, globalMsgId, ownerId, senderId}
            String[] id = ZVaultBridge.messageIdParts(ZVaultBridge.messageId(message));
            String key = id == null ? null : TextPack.key(log.uid, id[0], id[1], id[3]);
            if (key == null) {
                withoutId++;
                return;
            }
            Object row = ZVaultBridge.messageRow(message, log.uid);
            if (ZVaultBridge.rowTtl(row) > 0) {
                selfDestruct++;
                return;
            }
            // Sending or failed; it is picked up once it is sent.
            int status = ZVaultBridge.rowStatus(row);
            if (log.uid.equals(id[3]) && status >= 0 && status <= LAST_UNSENT_STATUS) {
                unsent++;
                return;
            }
            byte[] data = ZVaultBridge.rowBytes(row);
            // Sent/received/read marks change often and do not matter for a restore.
            ZVaultBridge.clearRowState(row);
            boolean recalled = RecalledMessages.isMarkedRecall(message);
            long hash = hash(ZVaultBridge.rowBytes(row), recalled);
            if (store.isSeen(log, owner, key, hash)) return;
            records.add(TextPack.Record.message(readAt, owner, id[0], id[1], id[3], recalled, data));
            seen.add(new TextStore.Seen(owner, key, hash));
            bytes += data.length;
        }

        void flush() throws Aborted, IOException, GeneralSecurityException {
            if (records.isEmpty()) return;
            // The rows above were read for whichever account was logged in: drop them if that changed.
            checkAccount(log.uid);
            if (!opened) open();
            byte[] pack = TextPack.encode(records);
            store.setPending(log, log.next);
            remote.put(remote.packKey(log.install, log.next), pack);
            try {
                remote.put(remote.headKey(log.install), json(new JSONObject().put("v", 1).put("next", log.next + 1).put("at", System.currentTimeMillis())));
            } catch (JSONException impossible) {
                throw new IllegalStateException(impossible);
            }
            store.commit(log, seen, events);
            messages += seen.size();
            deletions += events.size();
            packs++;
            records.clear();
            seen.clear();
            events.clear();
            bytes = 0;
        }

        /** Before the first pack of a run: this log is listed for the account, and nobody else has written to it. */
        private void open() throws Aborted, IOException, GeneralSecurityException {
            int next = remote.next(log.install);
            if (next == log.next + 1 && log.pending == log.next) {
                // The last pack arrived but the app died before noting it; its messages are simply sent again.
                store.setNext(log, next);
            } else if (next != log.next) {
                // Bucket emptied, or this app's data was copied to another phone.
                store.restart(log);
                throw new Aborted("server log does not match (" + next + ", expected " + log.next + "); starting a new one");
            }
            List<String> logs = remote.logs();
            // shortcut: two installs registering at the same moment can drop one entry; every run re-adds its own.
            if (!logs.contains(log.install)) {
                logs.add(log.install);
                try {
                    remote.put(remote.logsKey(), json(new JSONObject().put("v", 1).put("logs", new JSONArray(logs))));
                } catch (JSONException impossible) {
                    throw new IllegalStateException(impossible);
                }
            }
            opened = true;
        }
    }

    private static byte[] json(JSONObject value) {
        return value.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static JSONObject parse(byte[] value) throws JSONException {
        return new JSONObject(new String(value, StandardCharsets.UTF_8));
    }

    private static long hash(byte[] row, boolean recalled) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update((byte) (recalled ? 1 : 0));
            return ByteBuffer.wrap(digest.digest(row)).getLong();
        } catch (GeneralSecurityException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    /**
     * Developer mode: runs now, then downloads this install's packs and replays them; the messages left must be
     * the ones the phone believes are backed up. Blocking, on the backup thread. Returns a report without content.
     */
    static String runAndVerify(Context context) {
        if (!enabled(context)) return "FAIL: switched off";
        try {
            String summary = run(context, true);
            Remote remote = Remote.open(context);
            if (remote == null) return "FAIL: not set up";
            TextStore store = store(context);
            TextStore.Log log = store.log(remote.uid, S3Client.hex(remote.salt));
            TextPack.Index index = new TextPack.Index(remote.uid);
            int records = 0;
            for (int pack = 0; pack < log.next; pack++) {
                byte[] stored = remote.get(remote.packKey(log.install, pack));
                if (stored == null) throw new IOException("pack " + pack + " missing");
                List<TextPack.Record> read = TextPack.decode(stored);
                records += read.size();
                index.add(pack, read);
            }
            int alive = TextPack.count(index.alive());
            long expected = store.seenCount(log);
            return (alive == expected ? "OK" : "FAIL") + ": " + log.next + " packs, " + records + " records, "
                + alive + " messages (want " + expected + "). Last run: " + summary;
        } catch (Aborted | IOException | GeneralSecurityException | RuntimeException failure) {
            NezumiLog.e(Patch.CHAT_FILE_KEEPER, TAG, "message backup check failed", failure);
            return "FAIL: " + (failure instanceof Aborted ? failure.getMessage() : VaultWorker.describe((Exception) failure));
        }
    }

    // ==================== deletions ====================

    /** Messages deleted in Zalo ({@code {clientMsgId, globalMsgId, ownerId, senderId}} each). From Zalo's threads. */
    static void onMessagesDeleted(String owner, List<String[]> ids) {
        String uid = ZVaultBridge.currentUid();
        if (uid == null) return;
        long now = System.currentTimeMillis();
        List<TextPack.Record> deletions = new ArrayList<>();
        for (String[] id : ids) {
            if (id == null || TextPack.key(uid, id[0], id[1], id[3]) == null) continue;
            deletions.add(TextPack.Record.messageDeleted(now, owner, id[0], id[1], id[3]));
        }
        if (!deletions.isEmpty()) record(deletions);
    }

    static void onChatDeleted(String owner) {
        record(Collections.singletonList(TextPack.Record.chatDeleted(System.currentTimeMillis(), owner)));
    }

    private static void record(List<TextPack.Record> deletions) {
        Context context = VaultServices.context();
        String uid = ZVaultBridge.currentUid();
        if (context == null || uid == null || uid.isEmpty() || !enabled(context)) return;
        VaultServices.WORKER.execute(() -> {
            try {
                store(context).addDeletions(uid, deletions);
            } catch (RuntimeException failure) {
                NezumiLog.e(Patch.CHAT_FILE_KEEPER, TAG, "deletion not recorded", failure);
            }
        });
    }

    // ==================== status ====================

    static final class Status {
        boolean running;
        long messages;
        long finishedAt;
    }

    /** Null when switched off or nobody is logged in. Reads SQLite. */
    static Status status(Context context) {
        byte[] salt = VaultConfig.vaultSalt(context);
        String uid = ZVaultBridge.currentUid();
        if (!enabled(context) || salt == null || uid == null || uid.isEmpty()) return null;
        TextStore store = store(context);
        TextStore.Log log = store.log(uid, S3Client.hex(salt));
        Status status = new Status();
        status.running = running;
        status.messages = store.seenCount(log);
        status.finishedAt = log.scannedAt;
        return status;
    }
}

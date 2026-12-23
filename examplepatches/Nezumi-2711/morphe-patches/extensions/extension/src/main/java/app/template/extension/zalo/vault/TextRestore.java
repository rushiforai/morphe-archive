package app.template.extension.zalo.vault;

import android.content.Context;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.chat.RecalledMessages;

/**
 * Message restore: adds the messages of {@link TextBackup}, from every install's log of this account, that Zalo's
 * database does not have. Started by the settings row, or after Zalo's own restore; Zalo's copy always wins.
 *
 * <p>Messages and conversations deleted in Zalo stay deleted. Recalled messages come back, with their label, only
 * while "Keep recalled messages" is on. A stopped run starts over from the packs already downloaded, and what it
 * had inserted counts as present.
 */
final class TextRestore {
    private TextRestore() { }

    private static final String TAG = VaultServices.TAG;
    private static final int PAGE = 200;

    private static volatile boolean running;
    private static volatile boolean failed;
    private static volatile boolean downloading;
    private static volatile int done;
    private static volatile int total;
    /** Outcome of the last run in this process, Vietnamese and English; null before one. */
    private static volatile String[] outcome;

    // ==================== starting ====================

    static void onZaloRestored() {
        Context context = VaultServices.context();
        String uid = ZVaultBridge.currentUid();
        if (context == null || uid == null || uid.isEmpty()) return;
        // Remembered even when the vault is not set up yet, as on a new phone; it runs once message backup is on.
        VaultConfig.prefs(context).edit().putString(VaultConfig.TEXT_RESTORE_PENDING, uid).apply();
        NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "Zalo restored its backup; message restore wanted");
        VaultWorker.kick(5_000);
    }

    /** The settings row. */
    static void request(Context context) {
        String uid = ZVaultBridge.currentUid();
        if (uid != null) VaultConfig.prefs(context).edit().putString(VaultConfig.TEXT_RESTORE_PENDING, uid).apply();
        start(context);
    }

    /** From the worker: runs a wanted restore of the logged-in account. */
    static void resume(Context context) {
        String wanted = VaultConfig.prefs(context).getString(VaultConfig.TEXT_RESTORE_PENDING, null);
        if (wanted == null || !wanted.equals(ZVaultBridge.currentUid())) return;
        if (VaultConfig.wifiOnly(context) && !VaultServices.onWifi(context)) return;
        start(context);
    }

    private static synchronized void start(Context context) {
        if (running) return;
        running = true;
        failed = false;
        downloading = true;
        done = 0;
        total = 0;
        VaultServices.BACKFILL.execute(() -> runSafely(context));
    }

    private static void runSafely(Context context) {
        boolean finished = true;
        try {
            run(context);
        } catch (TextBackup.Aborted aborted) {
            NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "message restore stopped: " + aborted.getMessage());
            finished = false;
            fail("Bị gián đoạn, sẽ tự tiếp tục", "Interrupted, will continue by itself");
        } catch (IOException failure) {
            NezumiLog.w(Patch.CHAT_FILE_KEEPER, TAG, "message restore failed: " + VaultWorker.describe(failure));
            finished = false;
            fail("Lỗi: " + VaultWorker.describe(failure), "Error: " + VaultWorker.describe(failure));
        } catch (GeneralSecurityException | RuntimeException | LinkageError failure) {
            NezumiLog.e(Patch.CHAT_FILE_KEEPER, TAG, "message restore failed", failure);
            fail("Lỗi: không đọc được bản sao lưu — hãy gửi bug log", "Error: backup unreadable — please send a bug log");
        } finally {
            if (finished) VaultConfig.prefs(context).edit().remove(VaultConfig.TEXT_RESTORE_PENDING).apply();
            running = false;
        }
    }

    private static void fail(String vietnamese, String english) {
        failed = true;
        outcome = new String[] { vietnamese, english };
    }

    // ==================== one run ====================

    private static void run(Context context) throws TextBackup.Aborted, IOException, GeneralSecurityException {
        long started = System.currentTimeMillis();
        TextBackup.Remote remote = TextBackup.Remote.open(context);
        if (remote == null) throw new TextBackup.Aborted("not set up");

        List<String> packs = new ArrayList<>();
        for (String install : remote.logs()) {
            int next = remote.next(install);
            for (int pack = 0; pack < next; pack++) packs.add(remote.packKey(install, pack));
        }
        total = packs.size();
        File cache = new File(context.getCacheDir(), "nezumi_message_restore");
        TextPack.Index index = new TextPack.Index(remote.uid);
        int brokenPacks = 0;
        for (int pack = 0; pack < packs.size(); pack++) {
            List<TextPack.Record> records = read(remote, cache, packs.get(pack));
            if (records == null) brokenPacks++;
            else index.add(pack, records);
            done = pack + 1;
        }
        List<TextPack.Record> pending = new ArrayList<>();
        for (TextStore.Event event : TextBackup.store(context).events(remote.uid)) pending.add(event.record);
        index.add(-1, pending);

        Map<String, Map<String, TextPack.Index.Entry>> wanted = index.alive();
        boolean keepRecalled = RecalledMessages.isRecalledMessagesKept(context);
        for (Map<String, TextPack.Index.Entry> chat : wanted.values()) {
            if (!keepRecalled) chat.values().removeIf(entry -> entry.recalled);
        }
        int inBackup = TextPack.count(wanted);
        removePresent(remote.uid, wanted);

        Set<Integer> needed = new HashSet<>();
        for (Map<String, TextPack.Index.Entry> chat : wanted.values()) {
            for (TextPack.Index.Entry entry : chat.values()) needed.add(entry.pack);
        }
        int missing = TextPack.count(wanted);
        done = 0;
        total = missing;
        downloading = false;
        int restored = 0;
        int failures = 0;
        try {
            for (int pack = 0; pack < packs.size(); pack++) {
                if (!needed.contains(pack)) continue;
                List<TextPack.Record> records = read(remote, cache, packs.get(pack));
                if (records == null) throw new IOException("pack no longer readable");
                Map<String, List<TextPack.Record>> chats = new HashMap<>();
                for (TextPack.Record record : records) {
                    if (record.kind != TextPack.MESSAGE) continue;
                    Map<String, TextPack.Index.Entry> chat = wanted.get(record.owner);
                    String key = TextPack.key(remote.uid, record.cid, record.gid, record.sender);
                    TextPack.Index.Entry entry = chat == null ? null : chat.get(key);
                    if (entry == null || entry.pack != pack || entry.at != record.at) continue;
                    chat.remove(key);
                    chats.computeIfAbsent(record.owner, owner -> new ArrayList<>()).add(record);
                }
                for (List<TextPack.Record> chat : chats.values()) {
                    for (int from = 0; from < chat.size(); from += PAGE) {
                        List<TextPack.Record> batch = chat.subList(from, Math.min(chat.size(), from + PAGE));
                        TextBackup.checkAccount(remote.uid);
                        int inserted = insert(batch);
                        restored += inserted;
                        if (inserted < batch.size()) {
                            // A closed database is a reason to stop; a refused message is not.
                            TextBackup.checkAccount(remote.uid);
                            failures += batch.size() - inserted;
                        }
                        done += batch.size();
                    }
                }
            }
        } finally {
            if (restored > 0) ZVaultBridge.refreshChats();
        }
        delete(cache);
        NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "message restore done: " + packs.size() + " packs (" + brokenPacks
            + " unreadable), " + inBackup + " messages in the backup, " + missing + " missing, " + restored + " restored, "
            + failures + " not accepted; " + (System.currentTimeMillis() - started) / 1000 + " s");
        failed = failures > 0 || brokenPacks > 0;
        outcome = new String[] {
            (packs.isEmpty() ? "Chưa có tin nhắn nào trên máy chủ" : restored == 0 && !failed ? "Không thiếu tin nào"
                : "Đã khôi phục " + restored + " tin")
                + (failures > 0 ? " · " + failures + " tin không chèn được" : "")
                + (brokenPacks > 0 ? " · " + brokenPacks + " gói không đọc được" : ""),
            (packs.isEmpty() ? "No messages on the server yet" : restored == 0 && !failed ? "Nothing was missing"
                : "Restored " + restored + " messages")
                + (failures > 0 ? " · " + failures + " could not be added" : "")
                + (brokenPacks > 0 ? " · " + brokenPacks + " packs unreadable" : ""),
        };
    }

    /** Drops from {@code wanted} what Zalo's database has, and labels recalled messages Zalo's own restore put back. */
    private static void removePresent(String uid, Map<String, Map<String, TextPack.Index.Entry>> wanted)
            throws TextBackup.Aborted {
        for (Map.Entry<String, Map<String, TextPack.Index.Entry>> chat : wanted.entrySet()) {
            // A page ends early when Zalo cannot read one of its rows, so only an empty one is the end.
            for (int offset = 0; !chat.getValue().isEmpty(); offset += PAGE) {
                List<?> page = ZVaultBridge.newestMessages(chat.getKey(), offset, PAGE);
                if (page == null) throw new TextBackup.Aborted("message query unavailable");
                if (page.isEmpty()) break;
                for (Object message : page) {
                    Object messageId = ZVaultBridge.messageId(message);
                    String[] id = ZVaultBridge.messageIdParts(messageId);
                    if (id == null) continue;
                    TextPack.Index.Entry entry = chat.getValue().remove(TextPack.key(uid, id[0], id[1], id[3]));
                    if (entry != null && entry.recalled) RecalledMessages.markIncomingRecall(messageId);
                }
            }
        }
        // Empty pages also mean "database closed".
        TextBackup.checkAccount(uid);
    }

    /** One conversation's records, oldest first as Zalo does it; returns how many are new. */
    private static int insert(List<TextPack.Record> records) {
        List<Object> messages = new ArrayList<>();
        for (TextPack.Record record : records) {
            try {
                ByteBuffer row = ByteBuffer.wrap(record.row).order(ByteOrder.LITTLE_ENDIAN);
                Object message = ZVaultBridge.parseRow(row.getInt(0), row);
                if (message == null) continue;
                if (record.recalled) RecalledMessages.markIncomingRecall(ZVaultBridge.messageId(message));
                messages.add(message);
            } catch (RuntimeException unreadable) {
                NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "backed-up row unreadable", unreadable);
            }
        }
        if (messages.isEmpty()) return 0;
        messages.sort(Comparator.comparingLong(ZVaultBridge::timestamp));
        List<?> inserted = ZVaultBridge.insertRestored(messages);
        return inserted == null ? 0 : inserted.size();
    }

    /** A pack, downloaded once per restore (kept encrypted in the cache); null when it is missing or damaged. */
    private static List<TextPack.Record> read(TextBackup.Remote remote, File cache, String name) throws IOException {
        File file = new File(cache, name.replace('/', '_'));
        byte[] sealed;
        if (file.isFile()) {
            sealed = new byte[(int) file.length()];
            try (DataInputStream in = new DataInputStream(new FileInputStream(file))) {
                in.readFully(sealed);
            }
        } else {
            sealed = remote.getSealed(name);
            if (sealed == null) {
                NezumiLog.w(Patch.CHAT_FILE_KEEPER, TAG, "message pack missing on the server");
                return null;
            }
            if (!cache.isDirectory() && !cache.mkdirs()) throw new IOException("cache not writable");
            File partial = new File(file.getPath() + ".tmp");
            try (FileOutputStream out = new FileOutputStream(partial)) {
                out.write(sealed);
            }
            if (!partial.renameTo(file)) throw new IOException("cache not writable");
        }
        try {
            return TextPack.decode(remote.open(name, sealed));
        } catch (IOException | GeneralSecurityException damaged) {
            NezumiLog.w(Patch.CHAT_FILE_KEEPER, TAG, "message pack unreadable", damaged);
            file.delete();
            return null;
        }
    }

    private static void delete(File cache) {
        File[] files = cache.listFiles();
        if (files != null) for (File file : files) file.delete();
        cache.delete();
    }

    // ==================== status ====================

    static boolean running() {
        return running;
    }

    static boolean failed() {
        return failed && !running;
    }

    /** One line for the settings row. */
    static String describe(boolean vi) {
        if (running) {
            if (total == 0) return vi ? "Đang chuẩn bị…" : "Preparing…";
            String progress = done + "/" + total;
            return downloading ? (vi ? "Đang đọc bản sao lưu: gói " : "Reading the backup: pack ") + progress
                : (vi ? "Đang khôi phục: " : "Restoring: ") + progress + (vi ? " tin" : " messages");
        }
        String[] last = outcome;
        if (last != null) return last[vi ? 0 : 1];
        return vi ? "Chỉ thêm những tin Zalo đang thiếu" : "Only adds messages Zalo does not have";
    }
}

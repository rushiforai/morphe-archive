package app.template.extension.zalo.vault;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;

/**
 * What is in the bucket. Object names are hashes, so a listing only gives sizes and upload times. The rest comes from
 * this phone: names computed again from its upload records and from the media messages in Zalo's database are looked up
 * in the listing. What matches neither (deleted messages, another account or phone) stays {@link VaultContent#UNKNOWN}
 * until its content is looked at.
 *
 * <p>The last listing is kept in {@link VaultStore}. Everything here blocks and runs on {@link VaultServices#CATALOG}.
 */
final class VaultCatalog {
    private VaultCatalog() { }

    private static final String TAG = VaultServices.TAG;
    private static final int PAGE = 200;

    private static volatile List<VaultEntry> entries;
    private static volatile boolean refreshing;
    private static volatile String error;

    static boolean refreshing() {
        return refreshing;
    }

    /** Why the last refresh failed; null when it worked. */
    static String error() {
        return error;
    }

    /** When the bucket was last listed; 0 when never (with these server settings and this account). */
    static long listedAt(Context context) {
        SharedPreferences prefs = VaultConfig.prefs(context);
        return target(context).equals(prefs.getString(VaultConfig.CATALOG_TARGET, null))
            ? prefs.getLong(VaultConfig.CATALOG_AT, 0) : 0;
    }

    /** Names belong to one account's conversations, so another account starts over. */
    private static String target(Context context) {
        return VaultConfig.target(context) + '|' + ZVaultBridge.currentUid();
    }

    /** The last listing, not modifiable; empty when there is none. Reads SQLite the first time. */
    static List<VaultEntry> entries(Context context) {
        if (listedAt(context) == 0) return Collections.emptyList();
        List<VaultEntry> current = entries;
        if (current == null) {
            current = Collections.unmodifiableList(VaultServices.store().objects());
            entries = current;
        }
        return current;
    }

    /** Takes deleted objects off the last listing. */
    static void forget(Context context, Set<String> keys) {
        List<VaultEntry> left = new ArrayList<>();
        for (VaultEntry entry : entries(context)) if (!keys.contains(entry.key)) left.add(entry);
        entries = Collections.unmodifiableList(left);
    }

    // ==================== listing ====================

    /** Lists the bucket again. {@code full} also searches Zalo's messages for objects not found there before. */
    static void refresh(Context context, boolean full, Runnable onDone) {
        refreshing = true;
        VaultServices.CATALOG.execute(() -> {
            try {
                list(context, full);
                error = null;
            } catch (IOException failure) {
                error = VaultWorker.describe(failure);
                NezumiLog.w(Patch.CHAT_FILE_KEEPER, TAG, "bucket listing failed: " + error);
            } catch (RuntimeException | LinkageError failure) {
                error = failure.getClass().getSimpleName();
                NezumiLog.e(Patch.CHAT_FILE_KEEPER, TAG, "bucket listing failed", failure);
            } finally {
                refreshing = false;
            }
            VaultServices.MAIN.post(onDone);
        });
    }

    private static void list(Context context, boolean full) throws IOException {
        S3Client client = VaultObjects.client(context);
        byte[] salt = VaultConfig.vaultSalt(context);
        if (salt == null) throw new IOException("not set up");
        String target = target(context);
        Map<String, VaultEntry> known = new HashMap<>();
        for (VaultEntry entry : entries(context)) known.put(entry.key, entry);
        List<S3Listing.Listed> listed = client.list();

        Map<String, VaultEntry> found = new HashMap<>();
        for (S3Listing.Listed object : listed) {
            if (!isObjectName(object.key)) continue;
            VaultEntry entry = known.get(object.key);
            if (entry == null) entry = new VaultEntry();
            entry.key = object.key;
            entry.size = object.size;
            entry.uploadedAt = object.modified;
            found.put(object.key, entry);
        }
        // After the listing, so that packs it contains are counted by the heads read now.
        markMessages(context, found);
        for (VaultStore.Uploaded row : VaultServices.store().recentUploaded(Integer.MAX_VALUE)) {
            VaultEntry entry = found.get(VaultKeys.objectKey(salt, row.owner, row.gid, 0));
            if (entry == null) continue;
            entry.owner = row.owner;
            entry.gid = row.gid;
            entry.type = row.type;
            if (row.path != null) entry.path = row.path;
        }
        if (full) for (VaultEntry entry : found.values()) entry.searched = false;
        search(context, salt, found);

        List<VaultEntry> result = new ArrayList<>(found.values());
        VaultServices.store().replaceObjects(result);
        entries = Collections.unmodifiableList(result);
        VaultConfig.prefs(context).edit().putString(VaultConfig.CATALOG_TARGET, target)
            .putLong(VaultConfig.CATALOG_AT, System.currentTimeMillis()).apply();
        int unknown = 0;
        for (VaultEntry entry : result) if (entry.type == VaultContent.UNKNOWN) unknown++;
        NezumiLog.i(Patch.CHAT_FILE_KEEPER, TAG, "bucket listed: " + result.size() + " objects, " + unknown + " unknown");
    }

    /** Media and message objects are named by {@link VaultKeys#objectKey}; the salt and anything else is not ours to touch. */
    static boolean isObjectName(String key) {
        if (key.length() != 64) return false;
        for (int index = 0; index < 64; index++) {
            if (Character.digit(key.charAt(index), 16) < 0) return false;
        }
        return true;
    }

    /** This account's message backup. What is missed here (another account's) is caught by {@link VaultObjects#identify}. */
    private static void markMessages(Context context, Map<String, VaultEntry> found) {
        try {
            for (String key : TextBackup.objectKeys(context)) {
                VaultEntry entry = found.get(key);
                if (entry != null) entry.type = VaultContent.MESSAGES;
            }
        } catch (IOException | GeneralSecurityException | TextBackup.Aborted | RuntimeException failure) {
            NezumiLog.w(Patch.CHAT_FILE_KEEPER, TAG, "message backup objects not identified: " + failure.getClass().getSimpleName());
        }
    }

    /** Conversation, date and type from Zalo's messages, for objects not searched for yet. */
    private static void search(Context context, byte[] salt, Map<String, VaultEntry> found) {
        Set<String> hidden;
        String uid = ZVaultBridge.currentUid();
        try {
            hidden = uid == null || uid.isEmpty() || !ZVaultBridge.chatReady() ? null : TextBackup.hiddenChats(context, uid);
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "hidden chats unavailable", failure);
            hidden = null;
        }
        Map<String, VaultEntry> open = new HashMap<>();
        for (VaultEntry entry : found.values()) {
            if (!entry.searched && entry.type != VaultContent.MESSAGES) open.put(entry.key, entry);
        }
        List<?> threads = hidden == null || open.isEmpty() ? null : ZVaultBridge.listThreads();
        if (threads != null) {
            boolean complete = true;
            for (Object thread : threads) {
                String owner = VaultBackfill.ownerOf(thread);
                if (owner == null) continue;
                for (int offset = 0; ; offset += PAGE) {
                    List<?> page = ZVaultBridge.messagesSince(owner, offset, PAGE, VaultBackfill.MEDIA_TYPES, 0);
                    if (page == null) {
                        complete = false;
                        break;
                    }
                    for (Object message : page) match(salt, open, message);
                    if (page.size() < PAGE) break;
                }
                if (open.isEmpty()) break;
            }
            // Pages come back empty once the database is closed: then nothing is proven missing.
            if (complete && ZVaultBridge.chatReady() && uid.equals(ZVaultBridge.currentUid())) {
                for (VaultEntry entry : open.values()) entry.searched = true;
            }
        }
        Map<String, String> names = new HashMap<>();
        for (VaultEntry entry : found.values()) {
            if (entry.owner == null) continue;
            // Not knowing which chats are hidden, name none.
            entry.hidden = hidden == null || hidden.contains(entry.owner);
            if (!names.containsKey(entry.owner)) names.put(entry.owner, entry.hidden ? null : VaultChatRow.lookupName(entry.owner));
            entry.name = names.get(entry.owner);
        }
    }

    private static void match(byte[] salt, Map<String, VaultEntry> open, Object message) {
        ZVault.Media media = ZVault.describe(message);
        if (media == null || !ZVault.isMediaType(media.type)) return;
        VaultEntry entry = open.remove(VaultKeys.objectKey(salt, media.owner, media.gid, 0));
        if (entry == null) return;
        entry.owner = media.owner;
        entry.gid = media.gid;
        entry.type = media.type;
        entry.sentAt = media.timestamp;
        entry.searched = true;
        String saved = ZVaultBridge.savedPath(message);
        if (saved != null && !saved.isEmpty()) entry.path = saved;
        if (media.type == VaultContent.FILE) entry.title = title(message);
    }

    /** {@code h04.F1} is the content object ({@code rf4}): a = title, as in ExportMessages. */
    private static String title(Object message) {
        try {
            Object content = message.getClass().getField("F1").get(message);
            return content == null ? null : (String) content.getClass().getField("a").get(content);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.CHAT_FILE_KEEPER, TAG, "document names unavailable (h04.F1, rf4.a)", failure);
            return null;
        }
    }
}

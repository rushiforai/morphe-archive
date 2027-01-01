package app.ra1nify.f4t.extension.twitter;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.util.Log;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Reads the host XChat database for conversations, messages, and attachments. */
final class DmStore {

    private static final String TAG = "F4THarpy";
    private static final String PREFS = "f4t_harpy";
    private static final String READ_SEQ_PREFIX = "dmReadSeq_";
    // Load newest renderable preview message.
    private static final int PREVIEW_SCAN_LIMIT = 20;

    private static final Map<String, java.util.Set<String>> COLUMN_CACHE = new HashMap<>();
    private static final long DANGEROUS_DOMAINS_TTL_MS = 5L * 60L * 1000L;
    private static final int EARLIEST_TS_CACHE_MAX = 256;
    private static final java.util.regex.Pattern FROM_PREFIX_PATTERN =
            java.util.regex.Pattern.compile("^from:@?([^\\s]+)(?:\\s+(.*))?$",
                    java.util.regex.Pattern.CASE_INSENSITIVE | java.util.regex.Pattern.DOTALL);

    private static final Object DANGEROUS_DOMAINS_LOCK = new Object();
    private static final java.util.Set<String> EXTRA_DANGEROUS_DOMAINS =
            new java.util.HashSet<>();
    private static String dangerousDomainsUid = "";
    private static long dangerousDomainsLoadedAtMs;
    private static java.util.Set<String> dangerousDomainsSnapshot = Collections.emptySet();

    private static final Map<String, Long> EARLIEST_TS_CACHE =
            new LinkedHashMap<String, Long>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Long> eldest) {
                    return size() > EARLIEST_TS_CACHE_MAX;
                }
            };

    private static boolean loading;
    private static boolean pendingReload;

    private static final class UserInfo {
        String id = "";
        String screenName = "";
        String name = "";
        String avatarUrl = "";
    }

    private DmStore() {
    }

    static void refresh(final Context context) {
        if (context == null) return;
        final Context app = context.getApplicationContext();
        synchronized (DmStore.class) {
            if (loading) {
                pendingReload = true;
                return;
            }
            loading = true;
        }
        Thread worker = new Thread(new Runnable() {
            @Override
            public void run() {
                while (true) {
                    String expectedUid = resolveUserId(app);
                    List<MessagesModel.Conversation> result = null;
                    try {
                        result = load(app);
                    } catch (Throwable t) {
                        Log.w(TAG, "dm load failed", t);
                        MessagesModel.submitLoadError("load_failed");
                    }
                    String currentUid = resolveUserId(app);
                    boolean sameUser = expectedUid == null
                            ? currentUid == null : expectedUid.equals(currentUid);
                    if (result != null && sameUser) {
                        MessagesModel.submitConversations(result);
                    } else if (result != null) {
                        Log.i(TAG, "dm load dropped after user switch: "
                                + expectedUid + " -> " + currentUid);
                    }
                    synchronized (DmStore.class) {
                        if (pendingReload) {
                            pendingReload = false;
                            continue;
                        }
                        loading = false;
                        break;
                    }
                }
            }
        }, "f4t-dm-load");
        worker.start();
    }

    /** Looks up a decrypted attachment's local file path from dm_local_attachment. */
    static String lookupLocalAttachmentPath(Context context, String messageId,
                                            String attachmentId) {
        if (context == null || messageId == null || messageId.isEmpty()) return null;
        String userId = resolveUserId(context);
        if (userId == null || userId.isEmpty()) return null;
        File dbFile = context.getDatabasePath(userId + "-dmv2.db");
        if (!dbFile.exists()) return null;
        DbHandle db = openDb(dbFile.getAbsolutePath());
        if (db == null) return null;
        Cursor cursor = null;
        try {
            if (attachmentId != null && !attachmentId.isEmpty()) {
                cursor = db.rawQuery(
                        "SELECT local_path FROM dm_local_attachment "
                                + "WHERE message_id = ? AND attachment_id = ? LIMIT 1",
                        new String[]{messageId, attachmentId});
                if (cursor.moveToFirst() && !cursor.isNull(0)) {
                    String path = cursor.getString(0);
                    if (path != null && !path.isEmpty() && new File(path).exists()) return path;
                }
                cursor.close();
                cursor = null;
            }
            cursor = db.rawQuery(
                    "SELECT local_path FROM dm_local_attachment WHERE message_id = ? LIMIT 1",
                    new String[]{messageId});
            if (cursor.moveToFirst() && !cursor.isNull(0)) {
                String path = cursor.getString(0);
                if (path != null && !path.isEmpty() && new File(path).exists()) return path;
            }
        } catch (Throwable ignored) {
        } finally {
            closeQuietly(cursor);
            closeQuietly(db);
        }
        return null;
    }

    static String resolveUserId(Context context) {
        long activeUserId = HarpyAccount.readActiveUserId(context);
        if (activeUserId > 0L) return String.valueOf(activeUserId);
        UserModel user = HarpyAccount.getCurrentUser();
        if (user != null && user.id != null && !user.id.isEmpty()) return user.id;
        try {
            AccountManager am = AccountManager.get(context);
            Account[] accounts = am.getAccounts();
            if (accounts != null) {
                for (Account account : accounts) {
                    if (account == null) continue;
                    String type = account.type != null ? account.type : "";
                    if (!type.contains("twitter") && !type.contains("x.android")) continue;
                    String id = am.getUserData(account, "account_user_id");
                    if (id != null && !id.isEmpty()) return id;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            File dir = context.getDatabasePath("x").getParentFile();
            File[] files = dir != null ? dir.listFiles() : null;
            File best = null;
            if (files != null) {
                for (File file : files) {
                    String name = file.getName();
                    if (!name.endsWith("-dmv2.db")) continue;
                    String prefix = name.substring(0, name.length() - "-dmv2.db".length());
                    if (prefix.isEmpty() || "0".equals(prefix)) continue;
                    if (!prefix.matches("\\d+")) continue;
                    if (file.length() < 4096) continue;
                    if (best == null || file.lastModified() > best.lastModified()) best = file;
                }
            }
            if (best != null) {
                String name = best.getName();
                return name.substring(0, name.length() - "-dmv2.db".length());
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static List<MessagesModel.Conversation> load(Context context) {
        return load(context, false);
    }

    // Null signals load failure (already reported); empty list means a successful empty inbox.
    private static List<MessagesModel.Conversation> load(Context context, boolean archived) {
        String userId = resolveUserId(context);
        if (userId == null || userId.isEmpty()) {
            MessagesModel.submitLoadError("no_user");
            return null;
        }
        File dbFile = context.getDatabasePath(userId + "-dmv2.db");
        if (!dbFile.exists()) {
            MessagesModel.submitLoadError("no_db");
            return null;
        }
        String path = dbFile.getAbsolutePath();

        DbHandle db = openDb(path);
        if (db == null) {
            MessagesModel.submitLoadError("open_failed");
            return null;
        }
        try {
            List<MessagesModel.Conversation> list = read(db, userId, context, archived);
            Log.i(TAG, "dm load engine=" + db.engine + " uid=" + userId
                    + " archived=" + archived + " convs=" + list.size());
            return list;
        } catch (Throwable t) {
            Log.w(TAG, "dm load failed", t);
            MessagesModel.submitLoadError("load_failed");
            return null;
        } finally {
            closeQuietly(db);
        }
    }

    private static DbHandle openDbForUser(Context context, String userId) {
        if (context == null || userId == null || userId.isEmpty()) return null;
        File dbFile = context.getDatabasePath(userId + "-dmv2.db");
        if (!dbFile.exists()) return null;
        return openDb(dbFile.getAbsolutePath());
    }

    private static DbHandle openDb(String path) {
        // 1. Use host live Requery database.
        DbHandle live = borrowLiveRequeryDb(path);
        if (live != null) return live;

        // 2. Open Requery read-only database.
        return openRequeryDb(path);
    }

    private static DbHandle borrowLiveRequeryDb(String targetPath) {
        try {
            Class<?> reqCls = Class.forName(
                    "io.requery.android.database.sqlite.SQLiteDatabase",
                    false, DmStore.class.getClassLoader());
            java.lang.reflect.Method getActive = reqCls.getDeclaredMethod("getActiveDatabases");
            getActive.setAccessible(true);
            Object listObj = getActive.invoke(null);
            if (listObj instanceof List) {
                java.lang.reflect.Method getPath = reqCls.getMethod("getPath");
                java.lang.reflect.Method isOpen = reqCls.getMethod("isOpen");
                String canonicalTarget = safeCanonicalPath(targetPath);
                for (Object cand : (List<?>) listObj) {
                    if (cand == null) continue;
                    Boolean open = (Boolean) isOpen.invoke(cand);
                    if (!Boolean.TRUE.equals(open)) continue;
                    String p = (String) getPath.invoke(cand);
                    if (p == null) continue;
                    if (targetPath.equals(p) || canonicalTarget.equals(safeCanonicalPath(p))) {
                        return new DbHandle(cand, null, false, "requery-live");
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "borrowLiveRequeryDb failed", t);
        }
        return null;
    }

    private static DbHandle openRequeryDb(String path) {
        try {
            Class<?> reqCls = Class.forName(
                    "io.requery.android.database.sqlite.SQLiteDatabase",
                    false, DmStore.class.getClassLoader());
            Class<?> cfCls = Class.forName(
                    "io.requery.android.database.sqlite.SQLiteDatabase$CursorFactory",
                    false, DmStore.class.getClassLoader());
            Class<?> ehCls = Class.forName(
                    "io.requery.android.database.DatabaseErrorHandler",
                    false, DmStore.class.getClassLoader());
            java.lang.reflect.Method openM = reqCls.getMethod(
                    "openDatabase", String.class, cfCls, int.class, ehCls);
            Object db = openM.invoke(null, path, null, Integer.valueOf(1), null); // OPEN_READONLY = 1
            if (db != null) return new DbHandle(db, null, true, "requery-open");
        } catch (Throwable t) {
            Log.w(TAG, "openRequeryDb failed", t);
        }
        return null;
    }

    private static String safeCanonicalPath(String path) {
        if (path == null) return "";
        try {
            return new File(path).getCanonicalPath();
        } catch (Throwable ignored) {
            return path;
        }
    }

    private static final class DbHandle {
        final Object requeryDb;
        final SQLiteDatabase frameworkDb;
        final boolean closeOnExit;
        final String engine;
        private java.lang.reflect.Method requeryRawQuery;

        DbHandle(Object requeryDb, SQLiteDatabase frameworkDb, boolean closeOnExit, String engine) {
            this.requeryDb = requeryDb;
            this.frameworkDb = frameworkDb;
            this.closeOnExit = closeOnExit;
            this.engine = engine;
        }

        Cursor rawQuery(String sql, String[] args) {
            if (requeryDb != null) {
                try {
                    if (requeryRawQuery == null) {
                        requeryRawQuery = requeryDb.getClass()
                                .getMethod("rawQuery", String.class, Object[].class);
                    }
                    Object[] bind = args != null ? (Object[]) args : null;
                    return (Cursor) requeryRawQuery.invoke(requeryDb, sql, bind);
                } catch (Throwable t) {
                    throw new RuntimeException("requery rawQuery failed", t);
                }
            }
            return frameworkDb.rawQuery(sql, args);
        }

        private java.lang.reflect.Method requeryExecSql;

        void execSql(String sql) {
            if (requeryDb != null) {
                try {
                    if (requeryExecSql == null) {
                        requeryExecSql = requeryDb.getClass()
                                .getMethod("execSQL", String.class);
                    }
                    requeryExecSql.invoke(requeryDb, sql);
                } catch (Throwable t) {
                    throw new RuntimeException("requery execSQL failed", t);
                }
                return;
            }
            frameworkDb.execSQL(sql);
        }

        void closeIfOwned() {
            if (!closeOnExit) return;
            if (requeryDb != null) {
                try {
                    requeryDb.getClass().getMethod("close").invoke(requeryDb);
                } catch (Throwable ignored) {
                }
            }
            if (frameworkDb != null) {
                try {
                    frameworkDb.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static final class ConversationMeta {
        String conversationId;
        long lastRead;
        String customTitle;
        String customAvatar;
        long lastReceivedAt;
        boolean markedUnread;
        String groupType;
        int trustState;
        java.util.List<String> memberIds;
        String peerId;
    }

    private static List<MessagesModel.Conversation> read(DbHandle db, String myId,
                                                         Context context, boolean archived) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        List<MessagesModel.Conversation> conversations = new ArrayList<>();
        Cursor cursor = null;
        try {
            boolean hasTrusted = hasColumn(db, "dm_conversation", "trusted");
            String sql = "SELECT conversation_id, last_read_sequence_number, custom_title, "
                    + "custom_avatar_url, last_received_message_at_msec, "
                    + "marked_unread_by_me, group_type"
                    + (hasTrusted ? ", trusted" : "")
                    + " FROM dm_conversation WHERE deleted = 0 AND archived = "
                    + (archived ? 1 : 0)
                    + " ORDER BY last_received_message_at_msec DESC LIMIT 200";
            cursor = db.rawQuery(sql, null);
            java.util.List<ConversationMeta> metas = new java.util.ArrayList<>();
            while (cursor.moveToNext()) {
                ConversationMeta meta = new ConversationMeta();
                meta.conversationId = cursor.getString(0);
                if (meta.conversationId == null || meta.conversationId.isEmpty()) continue;
                meta.lastRead = cursor.isNull(1) ? 0L : cursor.getLong(1);
                meta.customTitle = cursor.isNull(2) ? "" : cursor.getString(2);
                meta.customAvatar = cursor.isNull(3) ? "" : cursor.getString(3);
                meta.lastReceivedAt = cursor.isNull(4) ? 0L : cursor.getLong(4);
                meta.markedUnread = !cursor.isNull(5) && cursor.getInt(5) != 0;
                meta.groupType = cursor.isNull(6) ? null : cursor.getString(6);
                meta.trustState = (hasTrusted && !cursor.isNull(7)) ? cursor.getInt(7) : 1;
                metas.add(meta);
            }
            closeQuietly(cursor);
            cursor = null;
            // Resolve required conversation users.
            java.util.Set<String> neededUserIds = new java.util.HashSet<>();
            for (ConversationMeta meta : metas) {
                meta.memberIds = loadGroupMembers(db, meta.conversationId);
                meta.peerId = pickPeerId(meta.conversationId, myId);
                neededUserIds.addAll(meta.memberIds);
                if (meta.peerId != null && !meta.peerId.isEmpty()) {
                    neededUserIds.add(meta.peerId);
                }
            }
            Map<String, UserInfo> users = loadUsersByIds(db, neededUserIds);
            for (ConversationMeta meta : metas) {
                String conversationId = meta.conversationId;
                long lastRead = meta.lastRead;
                String customTitle = meta.customTitle;
                String customAvatar = meta.customAvatar;
                long lastReceivedAt = meta.lastReceivedAt;
                boolean markedUnread = meta.markedUnread;
                String groupType = meta.groupType;
                int trustState = meta.trustState;
                boolean trusted = trustState != 2;

                MessagesModel.Conversation conv = new MessagesModel.Conversation();
                conv.conversationId = conversationId;
                conv.archived = archived;
                conv.isRequest = (trustState == 2);

                List<String> groupMemberIds = meta.memberIds;
                boolean isGroup = groupMemberIds.size() > 2
                        || conversationId.startsWith("g")
                        || (groupType != null && !groupType.isEmpty() && !"0".equals(groupType));
                conv.isGroup = isGroup;

                if (isGroup) {
                    List<UserInfo> members = new ArrayList<>();
                    for (String memberId : groupMemberIds) {
                        UserInfo info = users.get(memberId);
                        if (info != null) members.add(info);
                    }
                    if (customTitle != null && !customTitle.trim().isEmpty()) {
                        conv.title = customTitle.trim();
                    } else if (!members.isEmpty()) {
                        StringBuilder title = new StringBuilder();
                        for (int i = 0; i < members.size() && i < 3; i++) {
                            if (i > 0) title.append(", ");
                            UserInfo info = members.get(i);
                            title.append(!info.name.isEmpty() ? info.name
                                    : (!info.screenName.isEmpty() ? info.screenName : info.id));
                        }
                        if (members.size() > 3) title.append(" +").append(members.size() - 3);
                        conv.title = title.toString();
                    } else {
                        conv.title = "group";
                    }
                    conv.handle = "";
                    conv.avatarUrl = customAvatar != null ? customAvatar : "";
                    if (conv.avatarUrl.isEmpty() && !members.isEmpty()) {
                        conv.avatarUrl = members.get(0).avatarUrl;
                    }
                } else {
                    String peerId = meta.peerId;
                    conv.peerUserId = peerId != null ? peerId : "";
                    UserInfo peer = users.get(peerId);
                    if (peer == null && peerId != null && peerId.equals(myId)) {
                        peer = users.get(myId);
                    }
                    if (peer != null) {
                        conv.title = !peer.name.isEmpty() ? peer.name
                                : (!peer.screenName.isEmpty() ? peer.screenName : peerId);
                        conv.handle = peer.screenName;
                        conv.avatarUrl = peer.avatarUrl;
                    } else {
                        conv.title = peerId != null ? peerId : conversationId;
                        conv.handle = "";
                        conv.avatarUrl = "";
                    }
                }

                loadEntries(db, conv, users, myId, prefs,
                        lastRead, lastReceivedAt, markedUnread, true);
                conversations.add(conv);
            }
        } finally {
            closeQuietly(cursor);
        }
        return conversations;
    }

    private static boolean hasColumn(DbHandle db, String table, String column) {
        if (db == null || table == null || column == null) return false;
        return tableColumns(db, table).contains(column.toLowerCase(Locale.ROOT));
    }

    // Cache PRAGMA results per table.
    private static java.util.Set<String> tableColumns(DbHandle db, String table) {
        synchronized (COLUMN_CACHE) {
            java.util.Set<String> cached = COLUMN_CACHE.get(table);
            if (cached != null) return cached;
        }
        java.util.Set<String> columns = new java.util.HashSet<>();
        Cursor c = null;
        boolean ok = false;
        try {
            c = db.rawQuery("PRAGMA table_info(" + table + ")", null);
            while (c.moveToNext()) {
                String name = c.isNull(1) ? "" : c.getString(1);
                if (!name.isEmpty()) columns.add(name.toLowerCase(Locale.ROOT));
            }
            ok = true;
        } catch (Throwable ignored) {
        } finally {
            closeQuietly(c);
        }
        if (!ok) return columns;
        synchronized (COLUMN_CACHE) {
            java.util.Set<String> existing = COLUMN_CACHE.get(table);
            if (existing != null) return existing;
            COLUMN_CACHE.put(table, columns);
            return columns;
        }
    }

    private static Map<String, UserInfo> loadUsersByIds(DbHandle db,
                                                        java.util.Collection<String> ids) {
        Map<String, UserInfo> users = new HashMap<>();
        if (ids == null || ids.isEmpty()) return users;
        java.util.List<String> idList = new ArrayList<>(ids);
        for (int start = 0; start < idList.size(); start += 400) {
            java.util.List<String> chunk = idList.subList(start,
                    Math.min(idList.size(), start + 400));
            StringBuilder placeholders = new StringBuilder();
            String[] bind = new String[chunk.size()];
            for (int i = 0; i < chunk.size(); i++) {
                if (i > 0) placeholders.append(',');
                placeholders.append('?');
                bind[i] = chunk.get(i);
            }
            Cursor cursor = null;
            try {
                cursor = db.rawQuery("SELECT id, contents, screen_name FROM dm_user "
                        + "WHERE id IN (" + placeholders + ")", bind);
                while (cursor.moveToNext()) {
                    UserInfo info = new UserInfo();
                    info.id = cursor.isNull(0) ? "" : String.valueOf(cursor.getLong(0));
                    byte[] blob = cursor.isNull(1) ? null : cursor.getBlob(1);
                    String columnScreenName = cursor.isNull(2) ? "" : cursor.getString(2);
                    String screenName = extractString(blob, "screenName");
                    String name = extractString(blob, "name");
                    String avatar = extractString(blob, "profileImageUrl");
                    info.screenName = screenName != null && !screenName.isEmpty()
                            ? screenName : (columnScreenName != null ? columnScreenName : "");
                    info.name = name != null ? name : "";
                    info.avatarUrl = avatar != null ? avatar : "";
                    if (!info.id.isEmpty()) users.put(info.id, info);
                }
            } catch (Throwable t) {
                Log.w(TAG, "dm user query failed", t);
            } finally {
                closeQuietly(cursor);
            }
        }
        return users;
    }

    private static UserInfo loadUserById(DbHandle db, String id) {
        if (id == null || id.isEmpty()) return null;
        return loadUsersByIds(db, java.util.Collections.singletonList(id)).get(id);
    }

    private static Map<String, String> loadLocalAttachmentsByMessageIds(
            DbHandle db, java.util.Collection<String> messageIds) {
        Map<String, String> map = new HashMap<>();
        if (messageIds == null || messageIds.isEmpty()) return map;
        java.util.List<String> idList = new ArrayList<>(messageIds);
        for (int start = 0; start < idList.size(); start += 400) {
            java.util.List<String> chunk = idList.subList(start,
                    Math.min(idList.size(), start + 400));
            StringBuilder placeholders = new StringBuilder();
            String[] bind = new String[chunk.size()];
            for (int i = 0; i < chunk.size(); i++) {
                if (i > 0) placeholders.append(',');
                placeholders.append('?');
                bind[i] = chunk.get(i);
            }
            Cursor cursor = null;
            try {
                cursor = db.rawQuery(
                        "SELECT message_id, attachment_id, local_path FROM dm_local_attachment "
                                + "WHERE message_id IN (" + placeholders + ")", bind);
                while (cursor.moveToNext()) {
                    String msgId = cursor.isNull(0) ? "" : cursor.getString(0);
                    String attId = cursor.isNull(1) ? "" : cursor.getString(1);
                    String path = cursor.isNull(2) ? "" : cursor.getString(2);
                    if (msgId.isEmpty() || path.isEmpty()) continue;
                    if (!attId.isEmpty()) {
                        map.put(msgId + ":" + attId, path);
                    }
                    if (!map.containsKey(msgId)) {
                        map.put(msgId, path);
                    }
                }
            } catch (Throwable ignored) {
            } finally {
                closeQuietly(cursor);
            }
        }
        return map;
    }

    private static Map<String, List<String>> loadReactionsFor(
            DbHandle db, String convId,
            java.util.Collection<String> entryIds, java.util.Collection<Long> seqs) {
        Map<String, List<String>> map = new HashMap<>();
        String keyCol = hasColumn(db, "dm_reaction", "emoji") ? "emoji"
                : (hasColumn(db, "dm_reaction", "reaction_key") ? "reaction_key" : "");
        if (keyCol.isEmpty()) return map;
        boolean hasDeleted = hasColumn(db, "dm_reaction", "deleted");
        boolean newSchema = hasColumn(db, "dm_reaction", "conv_id")
                && hasColumn(db, "dm_reaction", "entry_sequence_number");
        String msgCol = hasColumn(db, "dm_reaction", "message_id") ? "message_id"
                : (hasColumn(db, "dm_reaction", "target_entry_id") ? "target_entry_id" : "");
        if (newSchema) {
            if (seqs == null || seqs.isEmpty()) return map;
            java.util.List<Long> seqList = new ArrayList<>(seqs);
            for (int start = 0; start < seqList.size(); start += 400) {
                java.util.List<Long> chunk = seqList.subList(start,
                        Math.min(seqList.size(), start + 400));
                StringBuilder placeholders = new StringBuilder();
                String[] bind = new String[chunk.size() + 1];
                bind[0] = convId;
                for (int i = 0; i < chunk.size(); i++) {
                    if (i > 0) placeholders.append(',');
                    placeholders.append('?');
                    bind[i + 1] = String.valueOf(chunk.get(i));
                }
                String sql = "SELECT conv_id, entry_sequence_number, " + keyCol
                        + " FROM dm_reaction WHERE conv_id = ?"
                        + " AND entry_sequence_number IN (" + placeholders + ")"
                        + (hasDeleted ? " AND deleted = 0" : "");
                collectReactions(db, sql, bind, map, true);
            }
        } else if (!msgCol.isEmpty() && entryIds != null && !entryIds.isEmpty()) {
            java.util.List<String> idList = new ArrayList<>(entryIds);
            for (int start = 0; start < idList.size(); start += 400) {
                java.util.List<String> chunk = idList.subList(start,
                        Math.min(idList.size(), start + 400));
                StringBuilder placeholders = new StringBuilder();
                String[] bind = new String[chunk.size()];
                for (int i = 0; i < chunk.size(); i++) {
                    if (i > 0) placeholders.append(',');
                    placeholders.append('?');
                    bind[i] = chunk.get(i);
                }
                String sql = "SELECT " + msgCol + ", " + keyCol + " FROM dm_reaction"
                        + " WHERE " + msgCol + " IN (" + placeholders + ")"
                        + (hasDeleted ? " AND deleted = 0" : "");
                collectReactions(db, sql, bind, map, false);
            }
        }
        return map;
    }

    private static void collectReactions(DbHandle db, String sql, String[] bind,
                                         Map<String, List<String>> map, boolean newSchema) {
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(sql, bind);
            while (cursor.moveToNext()) {
                String mapKey;
                String emoji;
                if (newSchema) {
                    String convId = cursor.isNull(0) ? "" : cursor.getString(0);
                    long seq = cursor.isNull(1) ? 0L : cursor.getLong(1);
                    emoji = cursor.isNull(2) ? "" : cursor.getString(2);
                    if (convId.isEmpty() || emoji.isEmpty()) continue;
                    mapKey = convId + "#" + seq;
                } else {
                    mapKey = cursor.isNull(0) ? "" : cursor.getString(0);
                    emoji = cursor.isNull(1) ? "" : cursor.getString(1);
                    if (mapKey.isEmpty() || emoji.isEmpty()) continue;
                }
                List<String> list = map.get(mapKey);
                if (list == null) {
                    list = new ArrayList<>();
                    map.put(mapKey, list);
                }
                list.add(emoji);
            }
        } catch (Throwable ignored) {
        } finally {
            closeQuietly(cursor);
        }
    }

    private static List<String> loadGroupMembers(DbHandle db, String conversationId) {
        List<String> ids = new ArrayList<>();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery(
                    "SELECT user_id FROM dm_group_participant "
                            + "WHERE conversation_id = ? AND is_current_member = 1",
                    new String[]{conversationId});
            while (cursor.moveToNext()) {
                ids.add(String.valueOf(cursor.getLong(0)));
            }
        } catch (Throwable ignored) {
        } finally {
            closeQuietly(cursor);
        }
        return ids;
    }

    private static String pickPeerId(String conversationId, String myId) {
        String sep = conversationId.contains(":") ? ":" : "-";
        String[] parts = conversationId.split(sep);
        if (parts.length == 2) {
            if (parts[0].equals(myId)) return parts[1];
            if (parts[1].equals(myId)) return parts[0];
            return parts[0];
        }
        if (parts.length == 1) return parts[0];
        for (String part : parts) {
            if (!part.equals(myId)) return part;
        }
        return myId;
    }

    private static void loadEntries(DbHandle db, MessagesModel.Conversation conv,
                                    Map<String, UserInfo> users,
                                    String myId, SharedPreferences prefs,
                                    long lastRead, long lastReceivedAt, boolean markedUnread,
                                    boolean previewOnly) {
        Cursor cursor = null;
        try {
            boolean hasEventType = hasColumn(db, "dm_entry", "event_type");
            boolean hasBroadcastId = hasColumn(db, "dm_entry", "broadcast_id");
            cursor = db.rawQuery(
                    "SELECT entry_id, sequence_number, timestamp, entry_type, plain_text, "
                            + "has_attachment, attachment_types, sender_id, sender_is_owner, "
                            + "affects_read_state, message_status, contents"
                            + (hasEventType ? ", event_type" : ", ''")
                            + (hasBroadcastId ? ", broadcast_id" : ", ''")
                            + " FROM dm_entry WHERE conversation_id = ? AND deleted = 0 "
                            + "ORDER BY timestamp DESC, sequence_number DESC LIMIT "
                            + (previewOnly ? PREVIEW_SCAN_LIMIT : 200),
                    new String[]{conv.conversationId});
            long latestSeq = 0L;
            long lastReadSeq = Math.max(lastRead,
                    prefs.getLong(READ_SEQ_PREFIX + conv.conversationId, 0L));
            long lastMessageTs = 0L;
            String lastPreview = "";
            // Buffer newest 200 rows before CBOR decoding.
            java.util.List<Object[]> rows = new java.util.ArrayList<>();
            while (cursor.moveToNext()) {
                rows.add(new Object[]{
                        cursor.isNull(0) ? "" : cursor.getString(0),
                        cursor.isNull(1) ? 0L : cursor.getLong(1),
                        cursor.isNull(2) ? 0L : cursor.getLong(2),
                        cursor.isNull(3) ? "" : cursor.getString(3),
                        cursor.isNull(4) ? "" : cursor.getString(4),
                        !cursor.isNull(5) && cursor.getInt(5) != 0,
                        cursor.isNull(6) ? "" : cursor.getString(6),
                        cursor.isNull(7) ? 0L : cursor.getLong(7),
                        !cursor.isNull(8) && cursor.getInt(8) != 0,
                        !cursor.isNull(9) && cursor.getInt(9) != 0,
                        cursor.isNull(10) ? "" : cursor.getString(10),
                        cursor.isNull(11) ? null : cursor.getBlob(11),
                        cursor.isNull(12) ? "" : cursor.getString(12),
                        cursor.isNull(13) ? "" : cursor.getString(13),
                });
            }
            closeQuietly(cursor);
            cursor = null;
            int previewRowIndex = -1;
            if (previewOnly) {
                for (int i = 0; i < rows.size(); i++) {
                    Object[] candidate = rows.get(i);
                    int kind = detectCallEntryKind((String) candidate[3],
                            (String) candidate[12], (byte[]) candidate[11]);
                    if (kind != MessagesModel.Message.ENTRY_MESSAGE
                            || "message".equalsIgnoreCase((String) candidate[3])) {
                        previewRowIndex = i;
                        break;
                    }
                }
            }
            java.util.List<String> entryIds = new java.util.ArrayList<>();
            java.util.List<Long> seqs = new java.util.ArrayList<>();
            if (previewOnly) {
                if (previewRowIndex >= 0) {
                    Object[] previewRow = rows.get(previewRowIndex);
                    entryIds.add((String) previewRow[0]);
                    seqs.add((Long) previewRow[1]);
                }
            } else {
                for (Object[] buffered : rows) {
                    entryIds.add((String) buffered[0]);
                    seqs.add((Long) buffered[1]);
                }
            }
            Map<String, String> localAttachments =
                    loadLocalAttachmentsByMessageIds(db, entryIds);
            Map<String, List<String>> reactions =
                    loadReactionsFor(db, conv.conversationId, entryIds, seqs);
            for (int ri = rows.size() - 1; ri >= 0; ri--) {
                Object[] row = rows.get(ri);
                String entryId = (String) row[0];
                long sequence = (Long) row[1];
                long timestamp = (Long) row[2];
                String entryType = (String) row[3];
                String plainText = (String) row[4];
                boolean hasAttachment = (Boolean) row[5];
                String attachmentTypes = (String) row[6];
                long senderId = (Long) row[7];
                boolean senderIsOwner = (Boolean) row[8];
                boolean affectsRead = (Boolean) row[9];
                String status = (String) row[10];
                byte[] contentsBlob = (byte[]) row[11];
                String eventType = (String) row[12];
                String broadcastId = (String) row[13];

                if (affectsRead && sequence > latestSeq) latestSeq = sequence;
                int callKind = detectCallEntryKind(entryType, eventType, contentsBlob);
                if (callKind == MessagesModel.Message.ENTRY_MESSAGE
                        && !"message".equalsIgnoreCase(entryType)) {
                    continue;
                }
                // Load newest preview; load history lazily.
                if (previewOnly && ri != previewRowIndex) {
                    continue;
                }

                MessagesModel.Message message = new MessagesModel.Message();
                message.id = entryId;
                message.sequenceNumber = sequence;
                message.entryKind = callKind;
                message.senderId = senderId;
                message.text = plainText != null ? plainText.trim() : "";
                message.timestampMs = timestamp;
                message.outgoing = senderIsOwner || String.valueOf(senderId).equals(myId);
                message.status = status != null ? status : "";
                message.pending = "PendingRetry".equalsIgnoreCase(message.status)
                        || "Sending".equalsIgnoreCase(message.status);
                message.callBroadcastId = broadcastId != null ? broadcastId : "";

                UserInfo sender = users.get(String.valueOf(senderId));
                if (sender == null && senderId != 0L) {
                    sender = loadUserById(db, String.valueOf(senderId));
                    if (sender != null) users.put(String.valueOf(senderId), sender);
                }
                if (sender != null) {
                    message.senderName = sender.name;
                    message.senderHandle = sender.screenName;
                }

                if (callKind != MessagesModel.Message.ENTRY_MESSAGE) {
                    decodeCallEntry(contentsBlob, message);
                } else {
                    if (contentsBlob != null && contentsBlob.length > 0) {
                        decodeMessageContents(contentsBlob, message, localAttachments);
                    }
                    attachSharedPostFromTextIfNeeded(message);
                }

                List<String> msgReactions = reactions.get(entryId);
                if (msgReactions == null) {
                    msgReactions = reactions.get(conv.conversationId + "#" + sequence);
                }
                if (msgReactions != null && !msgReactions.isEmpty()) {
                    message.reactions.addAll(msgReactions);
                }

                // Populate mediaUrl from first media attachment.
                for (MessagesModel.Attachment att : message.attachments) {
                    if (att.kind == MessagesModel.Attachment.KIND_MEDIA) {
                        if (!att.localPath.isEmpty()) {
                            message.mediaUrl = att.localPath;
                            break;
                        }
                        if (!att.url.isEmpty()) {
                            message.mediaUrl = att.url;
                            break;
                        }
                        if (!att.previewUrl.isEmpty()) {
                            message.mediaUrl = att.previewUrl;
                            break;
                        }
                    }
                }

                if (callKind == MessagesModel.Message.ENTRY_MESSAGE
                        && message.text.isEmpty() && message.attachments.isEmpty()) {
                    message.text = renderFallbackBody(hasAttachment, attachmentTypes);
                }
                conv.messages.add(message);

                if (timestamp >= lastMessageTs) {
                    lastMessageTs = timestamp;
                    lastPreview = renderPreview(message, hasAttachment, attachmentTypes);
                }
            }
            if (latestSeq == 0L) {
                Cursor maxCursor = null;
                try {
                    maxCursor = db.rawQuery(
                            "SELECT MAX(sequence_number) FROM dm_entry "
                                    + "WHERE conversation_id = ? AND deleted = 0",
                            new String[]{conv.conversationId});
                    if (maxCursor.moveToFirst() && !maxCursor.isNull(0)) {
                        latestSeq = maxCursor.getLong(0);
                    }
                } catch (Throwable ignored) {
                } finally {
                    closeQuietly(maxCursor);
                }
            }
            conv.latestSequence = latestSeq;
            conv.lastMessage = lastPreview;
            conv.lastTimestampMs = lastMessageTs > 0 ? lastMessageTs : lastReceivedAt;
            conv.unread = markedUnread || (latestSeq > 0 && latestSeq > lastReadSeq);
        } catch (Throwable t) {
            Log.w(TAG, "dm entry query failed", t);
        } finally {
            closeQuietly(cursor);
        }
    }

    /** Loads the newest {@code limit} messages strictly before {@code (beforeTimestampMs, beforeSequenceNumber)}. */
    static void loadOlderMessages(final Context context, final String conversationId,
                                  final long beforeTimestampMs, final int limit,
                                  final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<
                                          java.util.List<MessagesModel.Message>> callback) {
        loadOlderMessages(context, conversationId, beforeTimestampMs, 0L, limit, callback);
    }

    /** Keyset-paginated load strictly before {@code (beforeTimestampMs, beforeSequenceNumber)}. */
    static void loadOlderMessages(final Context context, final String conversationId,
                                  final long beforeTimestampMs, final long beforeSequenceNumber,
                                  final int limit,
                                  final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<
                                          java.util.List<MessagesModel.Message>> callback) {
        if (callback == null) return;
        final android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
        Thread worker = new Thread(new Runnable() {
            @Override
            public void run() {
                java.util.List<MessagesModel.Message> result = new ArrayList<>();
                String error = null;
                DbHandle db = null;
                try {
                    String userId = resolveUserId(context);
                    if (conversationId == null || conversationId.isEmpty()
                            || userId == null || userId.isEmpty()) {
                        throw new IllegalStateException("missing conversation or user");
                    }
                    File dbFile = context.getDatabasePath(userId + "-dmv2.db");
                    if (!dbFile.exists()) throw new IllegalStateException("dm db missing");
                    db = openDb(dbFile.getAbsolutePath());
                    if (db == null) throw new IllegalStateException("dm db open failed");
                    int capped = Math.max(1, Math.min(200, limit));
                    long before = beforeTimestampMs > 0L ? beforeTimestampMs : Long.MAX_VALUE;
                    boolean useKeyset = beforeTimestampMs > 0L && beforeSequenceNumber > 0L;
                    java.util.List<Object[]> rows = new java.util.ArrayList<>();
                    Cursor cursor = null;
                    try {
                        boolean hasEventType = hasColumn(db, "dm_entry", "event_type");
                        boolean hasBroadcastId = hasColumn(db, "dm_entry", "broadcast_id");
                        String whereCursor = useKeyset
                                ? "AND (timestamp < ? OR (timestamp = ? AND sequence_number < ?)) "
                                : "AND timestamp < ? ";
                        String[] args = useKeyset
                                ? new String[]{
                                        conversationId,
                                        String.valueOf(before),
                                        String.valueOf(before),
                                        String.valueOf(beforeSequenceNumber)
                                }
                                : new String[]{conversationId, String.valueOf(before)};
                        cursor = db.rawQuery(
                                "SELECT entry_id, sequence_number, timestamp, entry_type, plain_text, "
                                        + "has_attachment, attachment_types, sender_id, sender_is_owner, "
                                        + "affects_read_state, message_status, contents"
                                        + (hasEventType ? ", event_type" : ", ''")
                                        + (hasBroadcastId ? ", broadcast_id" : ", ''")
                                        + " FROM dm_entry WHERE conversation_id = ? AND deleted = 0 "
                                        + whereCursor
                                        + "ORDER BY timestamp DESC, sequence_number DESC LIMIT " + capped,
                                args);
                        while (cursor.moveToNext()) {
                            rows.add(new Object[]{
                                    cursor.isNull(0) ? "" : cursor.getString(0),
                                    cursor.isNull(1) ? 0L : cursor.getLong(1),
                                    cursor.isNull(2) ? 0L : cursor.getLong(2),
                                    cursor.isNull(3) ? "" : cursor.getString(3),
                                    cursor.isNull(4) ? "" : cursor.getString(4),
                                    !cursor.isNull(5) && cursor.getInt(5) != 0,
                                    cursor.isNull(6) ? "" : cursor.getString(6),
                                    cursor.isNull(7) ? 0L : cursor.getLong(7),
                                    !cursor.isNull(8) && cursor.getInt(8) != 0,
                                    cursor.isNull(9) ? 0 : cursor.getInt(9),
                                    cursor.isNull(10) ? "" : cursor.getString(10),
                                    cursor.isNull(11) ? null : cursor.getBlob(11),
                                    cursor.isNull(12) ? "" : cursor.getString(12),
                                    cursor.isNull(13) ? "" : cursor.getString(13),
                            });
                        }
                    } finally {
                        closeQuietly(cursor);
                    }
                    // Cursor closed before decoding.
                    java.util.List<String> entryIds = new ArrayList<>();
                    java.util.List<Long> seqs = new ArrayList<>();
                    java.util.Set<String> senderIds = new java.util.HashSet<>();
                    for (Object[] row : rows) {
                        entryIds.add((String) row[0]);
                        seqs.add((Long) row[1]);
                        long senderId = (Long) row[7];
                        if (senderId != 0L) senderIds.add(String.valueOf(senderId));
                    }
                    Map<String, UserInfo> users = loadUsersByIds(db, senderIds);
                    Map<String, String> localAttachments =
                            loadLocalAttachmentsByMessageIds(db, entryIds);
                    Map<String, List<String>> reactions =
                            loadReactionsFor(db, conversationId, entryIds, seqs);
                    String myId = userId;
                    for (int ri = rows.size() - 1; ri >= 0; ri--) {
                        Object[] row = rows.get(ri);
                        String entryType = (String) row[3];
                        byte[] contentsBlob = (byte[]) row[11];
                        String eventType = (String) row[12];
                        String broadcastId = (String) row[13];
                        int callKind = detectCallEntryKind(entryType, eventType, contentsBlob);
                        if (callKind == MessagesModel.Message.ENTRY_MESSAGE
                                && !"message".equalsIgnoreCase(entryType)) {
                            continue;
                        }
                        String entryId = (String) row[0];
                        long sequence = (Long) row[1];
                        long senderId = (Long) row[7];
                        boolean senderIsOwner = (Boolean) row[8];
                        boolean hasAttachment = (Boolean) row[5];
                        String attachmentTypes = (String) row[6];
                        MessagesModel.Message message = new MessagesModel.Message();
                        message.id = entryId;
                        message.sequenceNumber = sequence;
                        message.entryKind = callKind;
                        message.senderId = senderId;
                        String plainText = (String) row[4];
                        message.text = plainText != null ? plainText.trim() : "";
                        message.timestampMs = (Long) row[2];
                        message.outgoing = senderIsOwner || String.valueOf(senderId).equals(myId);
                        String status = (String) row[10];
                        message.status = status != null ? status : "";
                        message.pending = "PendingRetry".equalsIgnoreCase(message.status)
                                || "Sending".equalsIgnoreCase(message.status);
                        message.callBroadcastId = broadcastId != null ? broadcastId : "";
                        UserInfo sender = users.get(String.valueOf(senderId));
                        if (sender != null) {
                            message.senderName = sender.name;
                            message.senderHandle = sender.screenName;
                        }
                        if (callKind != MessagesModel.Message.ENTRY_MESSAGE) {
                            decodeCallEntry(contentsBlob, message);
                        } else {
                            if (contentsBlob != null && contentsBlob.length > 0) {
                                decodeMessageContents(contentsBlob, message, localAttachments);
                            }
                            attachSharedPostFromTextIfNeeded(message);
                        }
                        List<String> msgReactions = reactions.get(entryId);
                        if (msgReactions == null) {
                            msgReactions = reactions.get(conversationId + "#" + sequence);
                        }
                        if (msgReactions != null && !msgReactions.isEmpty()) {
                            message.reactions.addAll(msgReactions);
                        }
                        for (MessagesModel.Attachment att : message.attachments) {
                            if (att.kind == MessagesModel.Attachment.KIND_MEDIA) {
                                if (!att.localPath.isEmpty()) {
                                    message.mediaUrl = att.localPath;
                                    break;
                                }
                                if (!att.url.isEmpty()) {
                                    message.mediaUrl = att.url;
                                    break;
                                }
                                if (!att.previewUrl.isEmpty()) {
                                    message.mediaUrl = att.previewUrl;
                                    break;
                                }
                            }
                        }
                        if (callKind == MessagesModel.Message.ENTRY_MESSAGE
                                && message.text.isEmpty() && message.attachments.isEmpty()) {
                            message.text = renderFallbackBody(hasAttachment, attachmentTypes);
                        }
                        result.add(message);
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "dm load older failed", t);
                    error = t.getMessage();
                } finally {
                    closeQuietly(db);
                }
                final String err = error;
                final java.util.List<MessagesModel.Message> out = result;
                main.post(new Runnable() {
                    @Override
                    public void run() {
                        if (err != null) {
                            callback.onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error.of(
                                    app.ra1nify.f4t.extension.twitter.backend.BackendTypes.ErrorKind.UNKNOWN, err));
                        } else {
                            callback.onSuccess(out);
                        }
                    }
                });
            }
        }, "f4t-dm-older");
        worker.start();
    }

    @SuppressWarnings("unchecked")
    private static void decodeMessageContents(byte[] blob, MessagesModel.Message msg,
                                              Map<String, String> localAttachments) {
        try {
            Object decoded = new CborReader(blob).readValue();
            Map<String, Object> root = unwrapCborMap(decoded);
            if (root == null) return;

            if (msg.text.isEmpty()) {
                String cborText = asString(root.get("text"));
                if (!cborText.isEmpty()) msg.text = cborText.trim();
            }
            msg.conversationKeyVersion = extractWrappedLong(root.get("conversationKeyVersion"));
            msg.contentsEncryptionVersion = (int) asLong(root.get("contentsEncryptionVersion"));

            Object replyObj = root.get("replyToMessagePreview");
            Map<String, Object> replyMap = unwrapCborMap(replyObj);
            if (replyMap != null) {
                String rText = asString(replyMap.get("previewText"));
                if (rText.isEmpty()) rText = asString(replyMap.get("text"));
                if (rText.isEmpty()) rText = asString(replyMap.get("plainText"));
                msg.replyToText = rText;
                String rSender = asString(replyMap.get("senderDisplayName"));
                if (rSender.isEmpty()) rSender = asString(replyMap.get("senderName"));
                msg.replyToSender = rSender;
            }

            Object attsObj = root.get("attachments");
            if (attsObj instanceof List) {
                List<Object> list = (List<Object>) attsObj;
                for (Object item : list) {
                    MessagesModel.Attachment att = parseAttachment(item, msg.id, localAttachments);
                    if (att != null) msg.attachments.add(att);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "dm CBOR decode failed for entry " + msg.id, t);
        }
    }

    private static MessagesModel.Attachment parseAttachment(
            Object rawItem, String msgId, Map<String, String> localAttachments) {
        Map<String, Object> map = unwrapCborMap(rawItem);
        if (map == null) return null;

        String attId = extractWrappedString(map.get("attachmentId"));

        // 1. Media.FromServer or Media.Pending
        if (map.containsKey("mediaHashKey") || map.containsKey("legacyMediaUrl")
                || map.containsKey("localUri")) {
            MessagesModel.Attachment att = new MessagesModel.Attachment();
            att.kind = MessagesModel.Attachment.KIND_MEDIA;
            att.attachmentId = attId;
            att.mediaHashKey = asString(map.get("mediaHashKey"));
            att.mediaType = asString(map.get("type"));
            att.filename = asString(map.get("filename"));
            att.fileSize = extractWrappedLong(map.get("fileSize"));
            att.durationMs = asLong(map.get("durationMillis"));
            att.url = asString(map.get("legacyMediaUrl"));
            att.previewUrl = asString(map.get("legacyPreviewUrl"));
            if (att.url.isEmpty() && !att.previewUrl.isEmpty()) {
                att.url = att.previewUrl;
            }
            String localUri = asString(map.get("localUri"));
            if (!localUri.isEmpty()) {
                att.localPath = normalizeLocalPath(localUri);
            }
            if (att.localPath.isEmpty()) {
                String cached = !attId.isEmpty()
                        ? localAttachments.get(msgId + ":" + attId) : null;
                if (cached == null) cached = localAttachments.get(msgId);
                if (cached != null && !cached.isEmpty()) {
                    att.localPath = cached;
                }
            }
            if (!att.isGif() && isGifAttachmentCandidate(att)) {
                att.mediaType = "Gif";
            }
            return att;
        }

        // 2. UrlCard (link preview)
        if (map.containsKey("urlToOpen")) {
            MessagesModel.Attachment att = new MessagesModel.Attachment();
            att.kind = MessagesModel.Attachment.KIND_LINK_CARD;
            att.attachmentId = attId;
            att.title = asString(map.get("displayTitle"));
            att.hostname = asString(map.get("displayHostname"));
            att.url = asString(map.get("urlToOpen"));
            Map<String, Object> banner = unwrapCborMap(map.get("bannerImage"));
            if (banner != null) {
                att.previewUrl = asString(banner.get("imageUrl"));
                if (att.previewUrl.isEmpty()) {
                    att.mediaHashKey = asString(banner.get("mediaHashKey"));
                    att.filename = asString(banner.get("filename"));
                    att.fileSize = extractWrappedLong(banner.get("fileSize"));
                }
            }
            return att;
        }

        // 3. Post (shared X tweet)
        if (map.containsKey("postId")) {
            MessagesModel.Attachment att = new MessagesModel.Attachment();
            att.kind = MessagesModel.Attachment.KIND_POST;
            att.attachmentId = attId;
            att.postId = extractWrappedLong(map.get("postId"));
            att.url = asString(map.get("url"));
            if (att.url.isEmpty() && att.postId > 0L) {
                att.url = "https://x.com/i/status/" + att.postId;
            }
            return att;
        }

        return null;
    }

    private static boolean isGifAttachmentCandidate(MessagesModel.Attachment att) {
        if (att == null) return false;
        if (MediaResolver.resolve(null, att.url, att.previewUrl) == MediaResolver.Kind.GIF) {
            return true;
        }
        if (!att.filename.isEmpty()
                && MediaResolver.classifyUrl(att.filename) == MediaResolver.Kind.GIF) {
            return true;
        }
        return !att.localPath.isEmpty()
                && MediaResolver.classifyUrl(att.localPath) == MediaResolver.Kind.GIF;
    }

    /** Extracts tweet status id from message text. */
    private static void attachSharedPostFromTextIfNeeded(MessagesModel.Message message) {
        if (message == null || message.text == null || message.text.isEmpty()) return;
        for (MessagesModel.Attachment existing : message.attachments) {
            if (existing.kind == MessagesModel.Attachment.KIND_POST) return;
        }
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(
                "https?://(?:www\\.|mobile\\.|m\\.)?(?:x|twitter)\\.com/[^/\\s]+/status/(\\d+)")
                .matcher(message.text);
        if (!m.find()) return;
        long postId;
        try {
            postId = Long.parseLong(m.group(1));
        } catch (NumberFormatException ignored) {
            return;
        }
        if (postId <= 0L) return;
        MessagesModel.Attachment att = new MessagesModel.Attachment();
        att.kind = MessagesModel.Attachment.KIND_POST;
        att.postId = postId;
        att.url = m.group(0);
        message.attachments.add(att);
    }

    private static String normalizeLocalPath(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        if (raw.startsWith("file://")) {
            try {
                String p = Uri.parse(raw).getPath();
                return p != null ? p : raw.substring("file://".length());
            } catch (Throwable ignored) {
                return raw.substring("file://".length());
            }
        }
        return raw;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> unwrapCborMap(Object obj) {
        if (obj instanceof Map) return (Map<String, Object>) obj;
        // Polymorphic CBOR encoding: [typeName, map].
        if (obj instanceof List) {
            List<Object> list = (List<Object>) obj;
            for (int i = list.size() - 1; i >= 0; i--) {
                if (list.get(i) instanceof Map) {
                    return (Map<String, Object>) list.get(i);
                }
            }
        }
        return null;
    }

    private static String extractWrappedString(Object obj) {
        if (obj == null) return "";
        if (obj instanceof String) return (String) obj;
        Map<String, Object> map = unwrapCborMap(obj);
        if (map != null) {
            for (Object v : map.values()) {
                if (v instanceof String && !((String) v).isEmpty()) return (String) v;
            }
        }
        return "";
    }

    private static long extractWrappedLong(Object obj) {
        if (obj instanceof Number) return ((Number) obj).longValue();
        if (obj instanceof String) {
            try {
                return Long.parseLong((String) obj);
            } catch (Throwable ignored) {
            }
        }
        Map<String, Object> map = unwrapCborMap(obj);
        if (map != null) {
            for (Object v : map.values()) {
                if (v instanceof Number) return ((Number) v).longValue();
            }
        }
        return 0L;
    }

    private static String asString(Object obj) {
        return obj instanceof String ? (String) obj : "";
    }

    private static long asLong(Object obj) {
        if (obj instanceof Number) return ((Number) obj).longValue();
        return 0L;
    }

    private static String renderPreview(MessagesModel.Message msg,
                                        boolean hasAttachment, String attachmentTypes) {
        if (msg.isCallEntry()) {
            if (msg.entryKind == MessagesModel.Message.ENTRY_CALL_MISSED) {
                return HarpyI18n.t(msg.callAudioOnly
                        ? "chat.call_missed_audio" : "chat.call_missed_video",
                        msg.callAudioOnly ? "[missed audio call]" : "[missed video call]");
            }
            if (msg.entryKind == MessagesModel.Message.ENTRY_CALL_STARTED) {
                return HarpyI18n.t(msg.callAudioOnly
                        ? "chat.call_started_audio" : "chat.call_started_video",
                        msg.callAudioOnly ? "[audio call started]" : "[video call started]");
            }
            return HarpyI18n.t(msg.callAudioOnly
                    ? "chat.call_ended_audio" : "chat.call_ended_video",
                    msg.callAudioOnly ? "[audio call ended]" : "[video call ended]");
        }
        if (msg.text != null && !msg.text.isEmpty()) return msg.text;
        if (!msg.attachments.isEmpty()) {
            MessagesModel.Attachment first = msg.attachments.get(0);
            if (first.kind == MessagesModel.Attachment.KIND_MEDIA) {
                if (first.isGif()) return HarpyI18n.t("chat.preview_gif", "[GIF]");
                if (first.isVideo()) return HarpyI18n.t("chat.preview_video", "[video]");
                if (first.isAudio()) return HarpyI18n.t("chat.preview_audio", "[audio]");
                return HarpyI18n.t("chat.preview_photo", "[photo]");
            }
            if (first.kind == MessagesModel.Attachment.KIND_LINK_CARD) {
                return !first.title.isEmpty()
                        ? first.title : HarpyI18n.t("chat.preview_link", "[link]");
            }
            if (first.kind == MessagesModel.Attachment.KIND_POST) {
                return HarpyI18n.t("chat.preview_post", "[shared post]");
            }
        }
        return renderFallbackBody(hasAttachment, attachmentTypes);
    }

    private static String renderFallbackBody(boolean hasAttachment, String attachmentTypes) {
        if (hasAttachment || (attachmentTypes != null && !attachmentTypes.isEmpty())) {
            String types = attachmentTypes != null
                    ? attachmentTypes.toLowerCase(Locale.ROOT) : "";
            if (types.contains("media") || types.contains("photo") || types.contains("video")) {
                return HarpyI18n.t("chat.preview_photo", "[media]");
            }
            if (types.contains("link")) return HarpyI18n.t("chat.preview_link", "[link]");
            return HarpyI18n.t("chat.preview_attachment", "[attachment]");
        }
        return "";
    }

    // ---- Lightweight RFC 8949 CBOR decoder ----

    private static final class CborReader {
        private final byte[] data;
        private int pos;

        CborReader(byte[] data) {
            this.data = data;
        }

        Object readValue() {
            if (pos >= data.length) return null;
            int initial = data[pos++] & 0xFF;
            int major = (initial >>> 5) & 0x07;
            int addInfo = initial & 0x1F;
            switch (major) {
                case 0: // unsigned integer
                    return Long.valueOf(readLength(addInfo));
                case 1: // negative integer
                    return Long.valueOf(-1L - readLength(addInfo));
                case 2: // byte string
                    return readBytes(addInfo);
                case 3: // text string
                    return readText(addInfo);
                case 4: // array
                    return readArray(addInfo);
                case 5: // map
                    return readMap(addInfo);
                case 6: // semantic tag: skip tag number, read tagged item
                    readLength(addInfo);
                    return readValue();
                case 7: // simple / float
                    return readSimpleOrFloat(addInfo);
                default:
                    return null;
            }
        }

        private long readLength(int addInfo) {
            if (addInfo < 24) return addInfo;
            if (addInfo == 24) return readU8();
            if (addInfo == 25) return readU16();
            if (addInfo == 26) return readU32();
            if (addInfo == 27) return readU64();
            return 0L;
        }

        private byte[] readBytes(int addInfo) {
            if (addInfo == 31) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                while (pos < data.length && (data[pos] & 0xFF) != 0xFF) {
                    Object chunk = readValue();
                    if (chunk instanceof byte[]) {
                        byte[] b = (byte[]) chunk;
                        out.write(b, 0, b.length);
                    }
                }
                if (pos < data.length && (data[pos] & 0xFF) == 0xFF) pos++;
                return out.toByteArray();
            }
            int len = (int) Math.min(readLength(addInfo), data.length - pos);
            if (len <= 0) return new byte[0];
            byte[] out = new byte[len];
            System.arraycopy(data, pos, out, 0, len);
            pos += len;
            return out;
        }

        private String readText(int addInfo) {
            if (addInfo == 31) {
                StringBuilder sb = new StringBuilder();
                while (pos < data.length && (data[pos] & 0xFF) != 0xFF) {
                    Object chunk = readValue();
                    if (chunk instanceof String) sb.append((String) chunk);
                }
                if (pos < data.length && (data[pos] & 0xFF) == 0xFF) pos++;
                return sb.toString();
            }
            int len = (int) Math.min(readLength(addInfo), data.length - pos);
            if (len <= 0) return "";
            String s = new String(data, pos, len, StandardCharsets.UTF_8);
            pos += len;
            return s;
        }

        private List<Object> readArray(int addInfo) {
            List<Object> list = new ArrayList<>();
            if (addInfo == 31) {
                while (pos < data.length && (data[pos] & 0xFF) != 0xFF) {
                    list.add(readValue());
                }
                if (pos < data.length && (data[pos] & 0xFF) == 0xFF) pos++;
                return list;
            }
            long count = readLength(addInfo);
            for (long i = 0; i < count && pos < data.length; i++) {
                list.add(readValue());
            }
            return list;
        }

        private Map<String, Object> readMap(int addInfo) {
            Map<String, Object> map = new LinkedHashMap<>();
            if (addInfo == 31) {
                while (pos < data.length && (data[pos] & 0xFF) != 0xFF) {
                    Object k = readValue();
                    Object v = readValue();
                    if (k != null) map.put(String.valueOf(k), v);
                }
                if (pos < data.length && (data[pos] & 0xFF) == 0xFF) pos++;
                return map;
            }
            long count = readLength(addInfo);
            for (long i = 0; i < count && pos < data.length; i++) {
                Object k = readValue();
                Object v = readValue();
                if (k != null) map.put(String.valueOf(k), v);
            }
            return map;
        }

        private Object readSimpleOrFloat(int addInfo) {
            if (addInfo == 20) return Boolean.FALSE;
            if (addInfo == 21) return Boolean.TRUE;
            if (addInfo == 22 || addInfo == 23) return null;
            if (addInfo == 24) {
                readU8();
                return null;
            }
            if (addInfo == 25) {
                readU16();
                return Double.valueOf(0.0);
            }
            if (addInfo == 26) {
                int bits = (int) readU32();
                return Float.valueOf(Float.intBitsToFloat(bits));
            }
            if (addInfo == 27) {
                long bits = readU64();
                return Double.valueOf(Double.longBitsToDouble(bits));
            }
            return null;
        }

        private int readU8() {
            return pos < data.length ? (data[pos++] & 0xFF) : 0;
        }

        private int readU16() {
            int b0 = readU8();
            int b1 = readU8();
            return (b0 << 8) | b1;
        }

        private long readU32() {
            long b0 = readU8();
            long b1 = readU8();
            long b2 = readU8();
            long b3 = readU8();
            return (b0 << 24) | (b1 << 16) | (b2 << 8) | b3;
        }

        private long readU64() {
            long hi = readU32();
            long lo = readU32();
            return (hi << 32) | (lo & 0xFFFFFFFFL);
        }
    }

    // ---- Fast string extractor for dm_user CBOR ----

    private static String extractString(byte[] blob, String key) {
        if (blob == null || blob.length == 0 || key == null || key.isEmpty()) return null;
        byte[] keyBytes = key.getBytes(StandardCharsets.UTF_8);
        int expectedTag = 0x60 | keyBytes.length;
        int from = 0;
        while (from < blob.length) {
            int idx = indexOf(blob, keyBytes, from);
            if (idx < 0) return null;
            from = idx + 1;
            if (idx == 0 || (blob[idx - 1] & 0xFF) != expectedTag) continue;
            String value = readStringAt(blob, idx + keyBytes.length);
            if (value != null) return value;
        }
        return null;
    }

    private static int indexOf(byte[] data, byte[] needle, int from) {
        if (needle.length == 0 || from > data.length - needle.length) return -1;
        outer:
        for (int i = Math.max(0, from); i <= data.length - needle.length; i++) {
            for (int j = 0; j < needle.length; j++) {
                if (data[i + j] != needle[j]) continue outer;
            }
            return i;
        }
        return -1;
    }

    private static String readStringAt(byte[] blob, int pos) {
        if (pos < 0 || pos >= blob.length) return null;
        int tag = blob[pos] & 0xFF;
        int len;
        int start;
        if (tag >= 0x60 && tag <= 0x77) {
            len = tag & 0x1F;
            start = pos + 1;
        } else if (tag == 0x78 && pos + 1 < blob.length) {
            len = blob[pos + 1] & 0xFF;
            start = pos + 2;
        } else if (tag == 0x79 && pos + 2 < blob.length) {
            len = ((blob[pos + 1] & 0xFF) << 8) | (blob[pos + 2] & 0xFF);
            start = pos + 3;
        } else {
            return null;
        }
        if (start + len > blob.length) return null;
        return new String(blob, start, len, StandardCharsets.UTF_8);
    }

    private static int detectCallEntryKind(String entryType, String eventType, byte[] contents) {
        String et = eventType != null ? eventType : "";
        String t = entryType != null ? entryType : "";
        if ("AVCallStarted".equalsIgnoreCase(et) || "AVCallStarted".equalsIgnoreCase(t)) {
            return MessagesModel.Message.ENTRY_CALL_STARTED;
        }
        if ("AVCallEnded".equalsIgnoreCase(et) || "AVCallEnded".equalsIgnoreCase(t)) {
            return MessagesModel.Message.ENTRY_CALL_ENDED;
        }
        if ("AVCallMissed".equalsIgnoreCase(et) || "AVCallMissed".equalsIgnoreCase(t)) {
            return MessagesModel.Message.ENTRY_CALL_MISSED;
        }
        if ("message".equalsIgnoreCase(t) && et.isEmpty()) {
            return MessagesModel.Message.ENTRY_MESSAGE;
        }
        if (contents != null && contents.length > 0) {
            if (indexOf(contents, "AVCallStarted".getBytes(StandardCharsets.UTF_8), 0) >= 0) {
                return MessagesModel.Message.ENTRY_CALL_STARTED;
            }
            if (indexOf(contents, "AVCallEnded".getBytes(StandardCharsets.UTF_8), 0) >= 0) {
                return MessagesModel.Message.ENTRY_CALL_ENDED;
            }
            if (indexOf(contents, "AVCallMissed".getBytes(StandardCharsets.UTF_8), 0) >= 0) {
                return MessagesModel.Message.ENTRY_CALL_MISSED;
            }
        }
        return MessagesModel.Message.ENTRY_MESSAGE;
    }

    private static void decodeCallEntry(byte[] blob, MessagesModel.Message msg) {
        if (blob == null || blob.length == 0 || msg == null) return;
        try {
            Object parsed = new CborReader(blob).readValue();
            Map<String, Object> map = unwrapCborMap(parsed);
            if (map != null) {
                Object audioObj = map.get("isAudioOnly");
                if (audioObj == null) audioObj = map.get("is_audio_only");
                if (audioObj instanceof Boolean) {
                    msg.callAudioOnly = (Boolean) audioObj;
                }
                Object durObj = map.get("duration");
                if (durObj == null) durObj = map.get("duration_seconds");
                if (durObj instanceof Number) {
                    msg.callDurationSeconds = Math.max(0L, ((Number) durObj).longValue());
                } else {
                    String durStr = extractWrappedString(durObj);
                    if (!durStr.isEmpty()) {
                        msg.callDurationSeconds = parseIsoDurationSeconds(durStr);
                    }
                }
                Object bidObj = map.get("broadcastId");
                if (bidObj == null) bidObj = map.get("broadcast_id");
                if (bidObj instanceof String && !((String) bidObj).isEmpty()) {
                    msg.callBroadcastId = (String) bidObj;
                }
                if (msg.timestampMs <= 0L) {
                    Object tsObj = map.get("timestamp");
                    if (tsObj == null) tsObj = map.get("sent_at_millis");
                    long ts = asLong(tsObj);
                    if (ts > 0L) msg.timestampMs = ts;
                }
                return;
            }
        } catch (Throwable ignored) {
        }
        // Byte-scan fallback for custom CBOR tags.
        int pos = indexOf(blob, "isAudioOnly".getBytes(StandardCharsets.UTF_8), 0);
        int keyLen = 11;
        if (pos < 0) {
            pos = indexOf(blob, "is_audio_only".getBytes(StandardCharsets.UTF_8), 0);
            keyLen = 13;
        }
        if (pos >= 0 && pos + keyLen < blob.length) {
            int b = blob[pos + keyLen] & 0xFF;
            if (b == 0xF5) msg.callAudioOnly = true;
            else if (b == 0xF4) msg.callAudioOnly = false;
        }
    }

    private static long parseIsoDurationSeconds(String raw) {
        if (raw == null || raw.isEmpty()) return 0L;
        String s = raw.trim().toUpperCase(Locale.US);
        if (!s.startsWith("PT")) {
            try {
                return Math.max(0L, Long.parseLong(s));
            } catch (Throwable ignored) {
                return 0L;
            }
        }
        long total = 0L;
        long current = 0L;
        for (int i = 2; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '0' && c <= '9') {
                current = current * 10L + (c - '0');
            } else if (c == 'H') {
                total += current * 3600L;
                current = 0L;
            } else if (c == 'M') {
                total += current * 60L;
                current = 0L;
            } else if (c == 'S') {
                total += current;
                current = 0L;
            } else if (c == '.') {
                // Ignore fractional seconds after the decimal point.
                while (i + 1 < s.length() && s.charAt(i + 1) >= '0' && s.charAt(i + 1) <= '9') {
                    i++;
                }
            }
        }
        return total;
    }

    /** Reads a local XChat security snapshot from dmv2.db. */
    static MessagesModel.SecurityStatus readLocalSecurityStatus(Context context) {
        MessagesModel.SecurityStatus status = new MessagesModel.SecurityStatus();
        if (context == null) return status;
        String userId = resolveUserId(context);
        if (userId == null || userId.isEmpty()) return status;
        DbHandle db = openDbForUser(context, userId);
        if (db == null) return status;
        try {
            if (hasTable(db, "dm_my_keypair_versions")) {
                Cursor c = null;
                try {
                    c = db.rawQuery(
                            "SELECT version FROM dm_my_keypair_versions ORDER BY version DESC",
                            null);
                    while (c.moveToNext()) {
                        if (!c.isNull(0)) {
                            long v = c.getLong(0);
                            status.localKeypairVersions.add(v);
                            if (v > status.latestLocalKeyVersion) {
                                status.latestLocalKeyVersion = v;
                            }
                        }
                    }
                    status.hasLocalKeypair = !status.localKeypairVersions.isEmpty();
                } finally {
                    closeQuietly(c);
                }
            }
            boolean readBlockedFromConversationKeys = false;
            if (hasTable(db, "dm_conversation_key_versions")) {
                Cursor c = null;
                try {
                    c = db.rawQuery(
                            "SELECT COUNT(DISTINCT conversation_id) "
                                    + "FROM dm_conversation_key_versions",
                            null);
                    if (c.moveToFirst() && !c.isNull(0)) {
                        status.encryptedConversationCount = c.getInt(0);
                    }
                } finally {
                    closeQuietly(c);
                }
                if (hasColumn(db, "dm_conversation_key_versions",
                        "blocked_by_private_key_version")) {
                    readBlockedFromConversationKeys = true;
                    Cursor c2 = null;
                    try {
                        c2 = db.rawQuery(
                                "SELECT DISTINCT blocked_by_private_key_version "
                                        + "FROM dm_conversation_key_versions "
                                        + "WHERE blocked_by_private_key_version IS NOT NULL",
                                null);
                        while (c2.moveToNext()) {
                            if (!c2.isNull(0)) {
                                long v = parseLongSafe(c2.getString(0));
                                if (v > 0L && !status.blockedByVersions.contains(v)) {
                                    status.blockedByVersions.add(v);
                                }
                            }
                        }
                        Collections.sort(status.blockedByVersions,
                                Collections.<Long>reverseOrder());
                    } finally {
                        closeQuietly(c2);
                    }
                    Cursor c3 = null;
                    try {
                        c3 = db.rawQuery(
                                "SELECT COUNT(DISTINCT conversation_id) "
                                        + "FROM dm_conversation_key_versions "
                                        + "WHERE blocked_by_private_key_version IS NOT NULL",
                                null);
                        if (c3.moveToFirst() && !c3.isNull(0)) {
                            status.blockedConversationCount = c3.getInt(0);
                        }
                    } finally {
                        closeQuietly(c3);
                    }
                }
            }
            if (!readBlockedFromConversationKeys
                    && hasTable(db, "dm_raw_message_events")
                    && hasColumn(db, "dm_raw_message_events", "blocked_by_private_key_version")) {
                Cursor c = null;
                try {
                    c = db.rawQuery(
                            "SELECT DISTINCT blocked_by_private_key_version "
                                    + "FROM dm_raw_message_events "
                                    + "WHERE blocked_by_private_key_version IS NOT NULL",
                            null);
                    while (c.moveToNext()) {
                        if (!c.isNull(0)) {
                            long v = parseLongSafe(c.getString(0));
                            if (v > 0L && !status.blockedByVersions.contains(v)) {
                                status.blockedByVersions.add(v);
                            }
                        }
                    }
                    Collections.sort(status.blockedByVersions, Collections.<Long>reverseOrder());
                } finally {
                    closeQuietly(c);
                }
                Cursor c2 = null;
                try {
                    c2 = db.rawQuery(
                            "SELECT COUNT(DISTINCT conversation_id) "
                                    + "FROM dm_raw_message_events "
                                    + "WHERE blocked_by_private_key_version IS NOT NULL",
                            null);
                    if (c2.moveToFirst() && !c2.isNull(0)) {
                        status.blockedConversationCount = c2.getInt(0);
                    }
                } finally {
                    closeQuietly(c2);
                }
            }
            if (hasTable(db, "dm_verified")) {
                Cursor c = null;
                try {
                    c = db.rawQuery(
                            "SELECT COUNT(*) FROM dm_verified WHERE verified = 1",
                            null);
                    if (c.moveToFirst() && !c.isNull(0)) {
                        status.verifiedPeerCount = c.getInt(0);
                    }
                } finally {
                    closeQuietly(c);
                }
            }
            if (hasTable(db, "dm_key_material")) {
                Cursor c = null;
                try {
                    c = db.rawQuery("SELECT COUNT(*) FROM dm_key_material", null);
                    if (c.moveToFirst() && !c.isNull(0)) {
                        status.hasKeyMaterial = c.getInt(0) > 0;
                    }
                } finally {
                    closeQuietly(c);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "readLocalSecurityStatus failed", t);
        } finally {
            closeQuietly(db);
        }
        return status;
    }

    /** Deletes local XChat key rows; returns count, 0 if none, or -1 on failure. */
    static int deleteLocalKeyMaterial(Context context) {
        if (context == null) return -1;
        String userId = resolveUserId(context);
        if (userId == null || userId.isEmpty()) return -1;
        File dbFile = context.getDatabasePath(userId + "-dmv2.db");
        if (!dbFile.exists()) return -1;
        DbHandle db = openDb(dbFile.getAbsolutePath());
        if (db == null || !"requery-live".equals(db.engine)) return -1;
        try {
            int materialRows = 0;
            int versionRows = 0;
            if (hasTable(db, "dm_key_material")) {
                Cursor c = db.rawQuery("SELECT COUNT(*) FROM dm_key_material", null);
                try {
                    if (c.moveToFirst() && !c.isNull(0)) materialRows = c.getInt(0);
                } finally {
                    closeQuietly(c);
                }
            }
            if (hasTable(db, "dm_my_keypair_versions")) {
                Cursor c = db.rawQuery(
                        "SELECT COUNT(*) FROM dm_my_keypair_versions", null);
                try {
                    if (c.moveToFirst() && !c.isNull(0)) versionRows = c.getInt(0);
                } finally {
                    closeQuietly(c);
                }
            }
            int total = materialRows + versionRows;
            if (total <= 0) return 0;
            if (materialRows > 0) db.execSql("DELETE FROM dm_key_material");
            if (versionRows > 0) db.execSql("DELETE FROM dm_my_keypair_versions");
            Log.i(TAG, "dm local key material deleted rows=" + total);
            return total;
        } catch (Throwable t) {
            Log.w(TAG, "deleteLocalKeyMaterial failed", t);
            return -1;
        } finally {
            closeQuietly(db);
        }
    }

    /** Returns archived conversations. */
    static List<MessagesModel.Conversation> loadArchivedConversations(Context context) {
        if (context == null) {
            MessagesModel.submitLoadError("no_user");
            return Collections.emptyList();
        }
        Context app = context.getApplicationContext();
        List<MessagesModel.Conversation> result = load(app != null ? app : context, true);
        return result != null ? result : Collections.emptyList();
    }

    /** Computes 12x5 safety number from cached public keys. */
    static MessagesModel.SafetyNumberResult readCachedSafetyNumber(Context context,
                                                                   String peerUserId) {
        MessagesModel.SafetyNumberResult result = new MessagesModel.SafetyNumberResult();
        result.peerUserId = peerUserId != null ? peerUserId.trim() : "";
        if (context == null || result.peerUserId.isEmpty()) return result;
        String myId = resolveUserId(context);
        if (myId == null || myId.isEmpty()) return result;
        DbHandle db = openDbForUser(context, myId);
        if (db == null) return result;
        try {
            if (hasTable(db, "dm_verified")) {
                Cursor c = null;
                try {
                    c = db.rawQuery(
                            "SELECT verified FROM dm_verified WHERE user_id = ? LIMIT 1",
                            new String[]{result.peerUserId});
                    if (c.moveToFirst() && !c.isNull(0)) {
                        result.verified = c.getInt(0) != 0;
                    }
                } finally {
                    closeQuietly(c);
                }
            }
            if (hasTable(db, "dm_public_key_cache")) {
                byte[] myBytes = null;
                byte[] peerBytes = null;
                long myVer = 0L;
                long peerVer = 0L;
                Cursor c = null;
                try {
                    c = db.rawQuery(
                            "SELECT user_id, version, bytes, purpose FROM dm_public_key_cache "
                                    + "WHERE user_id IN (?, ?) AND LOWER(purpose) = 'signing' "
                                    + "ORDER BY version DESC",
                            new String[]{myId, result.peerUserId});
                    while (c.moveToNext()) {
                        String uid = c.isNull(0) ? "" : String.valueOf(c.getLong(0));
                        long ver = c.isNull(1) ? 0L : c.getLong(1);
                        byte[] bytes = c.isNull(2) ? null : c.getBlob(2);
                        if (bytes == null || bytes.length < 20) continue;
                        if (myId.equals(uid)) {
                            if (myBytes == null || ver > myVer) {
                                myBytes = bytes;
                                myVer = ver;
                            }
                        } else if (result.peerUserId.equals(uid)) {
                            if (peerBytes == null || ver > peerVer) {
                                peerBytes = bytes;
                                peerVer = ver;
                            }
                        }
                    }
                } finally {
                    closeQuietly(c);
                }
                result.myKeyVersion = myVer;
                result.peerKeyVersion = peerVer;
                if (myBytes != null && peerBytes != null) {
                    long myUidNum = parseLongSafe(myId);
                    long peerUidNum = parseLongSafe(result.peerUserId);
                    List<String> blocks = XChatBridge.computeSafetyNumberBlocks(
                            myUidNum, myBytes, peerUidNum, peerBytes);
                    if (!blocks.isEmpty()) {
                        result.blocks.addAll(blocks);
                        result.source = "cache";
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "readCachedSafetyNumber failed", t);
        } finally {
            closeQuietly(db);
        }
        return result;
    }

    /** Searches message text in one conversation, with optional from: filter. */
    static void searchMessagesInConversation(
            final Context context, final String conversationId,
            final String query, final int limit,
            final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<
                    List<MessagesModel.Message>> callback) {
        if (callback == null) return;
        final android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
        final String trimmed = query != null ? query.trim() : "";
        if (context == null || conversationId == null || conversationId.isEmpty()
                || trimmed.isEmpty()) {
            main.post(new Runnable() {
                @Override
                public void run() {
                    callback.onSuccess(Collections.<MessagesModel.Message>emptyList());
                }
            });
            return;
        }
        final Context app = context.getApplicationContext() != null
                ? context.getApplicationContext() : context;
        Thread worker = new Thread(new Runnable() {
            @Override
            public void run() {
                List<MessagesModel.Message> result = new ArrayList<>();
                String error = null;
                DbHandle db = null;
                try {
                    String userId = resolveUserId(app);
                    if (userId == null || userId.isEmpty()) {
                        throw new IllegalStateException("missing user");
                    }
                    File dbFile = app.getDatabasePath(userId + "-dmv2.db");
                    if (!dbFile.exists()) {
                        throw new IllegalStateException("dm db missing");
                    }
                    db = openDb(dbFile.getAbsolutePath());
                    if (db == null) {
                        throw new IllegalStateException("dm db open failed");
                    }

                    String fromHandle = null;
                    String term = trimmed;
                    java.util.regex.Matcher m = FROM_PREFIX_PATTERN.matcher(trimmed);
                    if (m.matches()) {
                        fromHandle = m.group(1);
                        String rest = m.group(2);
                        term = rest != null ? rest.trim() : "";
                    }

                    String filterSenderId = null;
                    if (fromHandle != null && !fromHandle.isEmpty()) {
                        if (hasColumn(db, "dm_user", "screen_name")) {
                            Cursor uc = null;
                            try {
                                uc = db.rawQuery(
                                        "SELECT id FROM dm_user "
                                                + "WHERE LOWER(screen_name) = ? LIMIT 1",
                                        new String[]{fromHandle.toLowerCase(Locale.ROOT)});
                                if (uc.moveToFirst() && !uc.isNull(0)) {
                                    filterSenderId = String.valueOf(uc.getLong(0));
                                }
                            } finally {
                                closeQuietly(uc);
                            }
                        }
                        if (filterSenderId == null) {
                            // Unmatched from: filter returns no messages.
                            postSearchSuccess(main, callback, result);
                            return;
                        }
                    }

                    int capped = Math.max(1, Math.min(100, limit));
                    String likePattern = term.isEmpty()
                            ? "%"
                            : ("%" + escapeLikePattern(term) + "%");
                    String sql = "SELECT entry_id, sequence_number, timestamp, plain_text, "
                            + "sender_id, sender_is_owner FROM dm_entry "
                            + "WHERE conversation_id = ? AND deleted = 0 "
                            + "AND plain_text IS NOT NULL AND plain_text LIKE ? ESCAPE '\\' "
                            + (filterSenderId != null ? "AND sender_id = ? " : "")
                            + "ORDER BY sequence_number DESC LIMIT " + capped;
                    String[] args = filterSenderId != null
                            ? new String[]{conversationId, likePattern, filterSenderId}
                            : new String[]{conversationId, likePattern};

                    List<Object[]> rows = new ArrayList<>();
                    java.util.Set<String> senderIds = new java.util.HashSet<>();
                    Cursor c = null;
                    try {
                        c = db.rawQuery(sql, args);
                        while (c.moveToNext()) {
                            long senderId = c.isNull(4) ? 0L : c.getLong(4);
                            rows.add(new Object[]{
                                    c.isNull(0) ? "" : c.getString(0),
                                    c.isNull(1) ? 0L : c.getLong(1),
                                    c.isNull(2) ? 0L : c.getLong(2),
                                    c.isNull(3) ? "" : c.getString(3),
                                    senderId,
                                    !c.isNull(5) && c.getInt(5) != 0
                            });
                            if (senderId != 0L) senderIds.add(String.valueOf(senderId));
                        }
                    } finally {
                        closeQuietly(c);
                    }

                    Map<String, UserInfo> users = loadUsersByIds(db, senderIds);
                    for (Object[] row : rows) {
                        MessagesModel.Message msg = new MessagesModel.Message();
                        msg.id = (String) row[0];
                        msg.sequenceNumber = (Long) row[1];
                        msg.timestampMs = (Long) row[2];
                        msg.text = ((String) row[3]).trim();
                        long senderId = (Long) row[4];
                        boolean senderIsOwner = (Boolean) row[5];
                        msg.senderId = senderId;
                        msg.outgoing = senderIsOwner || String.valueOf(senderId).equals(userId);
                        UserInfo sender = users.get(String.valueOf(senderId));
                        if (sender != null) {
                            msg.senderName = sender.name;
                            msg.senderHandle = sender.screenName;
                        }
                        result.add(msg);
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "dm search failed", t);
                    error = t.getMessage();
                } finally {
                    closeQuietly(db);
                }
                if (error != null) {
                    final String err = error;
                    main.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onError(
                                    BackendTypes.Error.of(
                                            BackendTypes.ErrorKind.UNKNOWN,
                                            err));
                        }
                    });
                } else {
                    postSearchSuccess(main, callback, result);
                }
            }
        }, "f4t-dm-search");
        worker.start();
    }

    private static void postSearchSuccess(
            android.os.Handler main,
            final app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<
                    List<MessagesModel.Message>> callback,
            final List<MessagesModel.Message> result) {
        main.post(new Runnable() {
            @Override
            public void run() {
                callback.onSuccess(result);
            }
        });
    }

    private static String escapeLikePattern(String raw) {
        StringBuilder sb = new StringBuilder(raw.length() + 8);
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '\\' || c == '%' || c == '_') {
                sb.append('\\');
            }
            sb.append(c);
        }
        return sb.toString();
    }

    /** Returns cached dangerous link domains for the active user. */
    static java.util.Set<String> readDangerousLinkDomains(Context context) {
        String uid = context != null ? resolveUserId(context) : "";
        if (uid == null) uid = "";
        long now = System.currentTimeMillis();
        synchronized (DANGEROUS_DOMAINS_LOCK) {
            if (uid.equals(dangerousDomainsUid)
                    && dangerousDomainsLoadedAtMs > 0L
                    && (now - dangerousDomainsLoadedAtMs) < DANGEROUS_DOMAINS_TTL_MS) {
                return dangerousDomainsSnapshot;
            }
        }

        java.util.Set<String> merged = new java.util.HashSet<>();
        if (context != null && !uid.isEmpty()) {
            DbHandle db = null;
            Cursor c = null;
            try {
                db = openDbForUser(context, uid);
                if (db != null && hasTable(db, "dm_dangerous_link_domains")
                        && hasColumn(db, "dm_dangerous_link_domains", "domains")) {
                    c = db.rawQuery("SELECT domains FROM dm_dangerous_link_domains", null);
                    while (c.moveToNext()) {
                        if (c.isNull(0)) continue;
                        String raw = c.getString(0);
                        if (raw == null || raw.isEmpty()) continue;
                        String[] lines = raw.split("\\r?\\n");
                        for (String line : lines) {
                            String norm = normalizeDomainEntry(line);
                            if (!norm.isEmpty()) merged.add(norm);
                        }
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "readDangerousLinkDomains failed", t);
            } finally {
                closeQuietly(c);
                closeQuietly(db);
            }
        }

        synchronized (DANGEROUS_DOMAINS_LOCK) {
            merged.addAll(EXTRA_DANGEROUS_DOMAINS);
            java.util.Set<String> snapshot = merged.isEmpty()
                    ? Collections.<String>emptySet()
                    : Collections.unmodifiableSet(merged);
            dangerousDomainsUid = uid;
            dangerousDomainsLoadedAtMs = now;
            dangerousDomainsSnapshot = snapshot;
            return snapshot;
        }
    }

    /** Merges domains fetched via GraphQL into the in-memory dangerous-domain cache. */
    static void updateDangerousLinkDomains(java.util.Set<String> domains) {
        if (domains == null || domains.isEmpty()) return;
        synchronized (DANGEROUS_DOMAINS_LOCK) {
            boolean changed = false;
            for (String d : domains) {
                String norm = normalizeDomainEntry(d);
                if (!norm.isEmpty() && EXTRA_DANGEROUS_DOMAINS.add(norm)) {
                    changed = true;
                }
            }
            if (changed && !dangerousDomainsSnapshot.isEmpty()) {
                java.util.Set<String> rebuilt = new java.util.HashSet<>(dangerousDomainsSnapshot);
                rebuilt.addAll(EXTRA_DANGEROUS_DOMAINS);
                dangerousDomainsSnapshot = Collections.unmodifiableSet(rebuilt);
            } else if (changed) {
                dangerousDomainsSnapshot = Collections.unmodifiableSet(
                        new java.util.HashSet<>(EXTRA_DANGEROUS_DOMAINS));
            }
        }
    }

    private static String normalizeDomainEntry(String raw) {
        if (raw == null) return "";
        String s = raw.trim().toLowerCase(Locale.ROOT);
        while (s.startsWith(".")) {
            s = s.substring(1);
        }
        while (s.endsWith(".")) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }

    /** Returns the earliest non-deleted message timestamp (ms) in a conversation, or 0 if unknown. */
    static long readEarliestConversationTimestampMs(Context context, String conversationId) {
        if (context == null || conversationId == null || conversationId.isEmpty()) return 0L;
        String uid = resolveUserId(context);
        if (uid == null || uid.isEmpty()) return 0L;
        String cacheKey = uid + "#" + conversationId;
        synchronized (EARLIEST_TS_CACHE) {
            Long cached = EARLIEST_TS_CACHE.get(cacheKey);
            if (cached != null) return cached.longValue();
        }
        long earliest = 0L;
        DbHandle db = null;
        Cursor c = null;
        try {
            db = openDbForUser(context, uid);
            if (db == null) return 0L;
            c = db.rawQuery(
                    "SELECT MIN(timestamp) FROM dm_entry "
                            + "WHERE conversation_id = ? AND deleted = 0 AND timestamp > 0",
                    new String[]{conversationId});
            if (c.moveToFirst() && !c.isNull(0)) {
                earliest = c.getLong(0);
            }
        } catch (Throwable t) {
            Log.w(TAG, "readEarliestConversationTimestampMs failed", t);
        } finally {
            closeQuietly(c);
            closeQuietly(db);
        }
        if (earliest > 0L) {
            synchronized (EARLIEST_TS_CACHE) {
                EARLIEST_TS_CACHE.put(cacheKey, Long.valueOf(earliest));
            }
        }
        return earliest;
    }

    private static long parseLongSafe(String raw) {
        if (raw == null || raw.isEmpty()) return 0L;
        try {
            return Long.parseLong(raw.trim());
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static boolean hasTable(DbHandle db, String tableName) {
        Cursor c = null;
        try {
            c = db.rawQuery(
                    "SELECT 1 FROM sqlite_master WHERE type='table' AND name=? LIMIT 1",
                    new String[]{tableName});
            return c.moveToFirst();
        } catch (Throwable ignored) {
            return false;
        } finally {
            closeQuietly(c);
        }
    }

    private static void closeQuietly(Cursor cursor) {
        if (cursor == null) return;
        try {
            cursor.close();
        } catch (Throwable ignored) {
        }
    }

    private static void closeQuietly(DbHandle db) {
        if (db == null) return;
        db.closeIfOwned();
    }

    private static void closeQuietly(SQLiteDatabase db) {
        if (db == null) return;
        try {
            db.close();
        } catch (Throwable ignored) {
        }
    }
}

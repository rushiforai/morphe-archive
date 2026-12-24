package fr.josselinonduty.snapchat.tools;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import fr.josselinonduty.snapchat.ModOverlay;
import fr.josselinonduty.snapchat.Prefs;

/**
 * Deleted-message keeper. Hooked from com.snapchat.client.messaging.Message.&lt;init&gt; (see the
 * Deleted messages patch): every message Snapchat builds is fingerprinted by
 * (conversationId, orderKey). Normal messages are cached in memory and recorded in a local
 * SQLite log; when Snapchat later builds the "message deleted / erased" placeholder for the same
 * (conversationId, orderKey), the original content object is put back so the chat shows the
 * original message again. Text (CHAT) messages get a "[deleted] " prefix in the bubble and are
 * also restorable from the local log after a restart. Everything here is reflection-only and
 * wrapped so it can never throw into Snapchat's constructor.
 */
public final class MessageVault {
    private static final String TAG = "SnapTweaksMsg";
    private static final int MAX_MEMORY = 3000;
    private static final String [] NO_COLS = null;

    private static final class MsgEntry {
        long orderKey;
        String conv;
        String sender;
        long createdAt;
        String contentType;
        byte[] contentBytes;
        Object content;
        Object metadata;
        String indicators;
    }

    public static final class Row {
        public String conv = "";
        public String convTitle = "";
        public String sender = "";
        public String contentType = "";
        public String text = "";
        public long createdAt;
        public long orderKey;
        public boolean deleted;
    }

    private static final Map<String, MsgEntry> memory = Collections.synchronizedMap(new LinkedHashMap<String, MsgEntry>(512, 0.75f, true) { @Override protected boolean removeEldestEntry(Map.Entry<String, MsgEntry> eldest) {
                    return size() > MAX_MEMORY;
                }
            });
    private static final Set<String> restored = Collections.synchronizedSet(new HashSet<String>());
    private static final Map<String, String> titles = new ConcurrentHashMap<>();
    private static final Map<String, Boolean> groups = new ConcurrentHashMap<>();
    private static final Map<String, String> latestTitleConv = new ConcurrentHashMap<>();
    private static volatile boolean titlesLoaded;
    private static SQLiteDatabase db;
    private static ExecutorService executor;
    private static int errorCount;

    // Reflection state (all resolved lazily on first built Message).
    private static volatile boolean reflTried;
    private static volatile boolean reflOk;
    private static Field fDescriptor, fSenderId, fContent, fMetadata, fOrderKey;
    private static Field fConvId, fMessageId, fUuidId;
    private static Field fContentType, fContentBytes, fQuoted;
    private static Field fCreatedAt;
    private static Field fIsSaveable, fIsReactable;
    private static Field fPzgA, fPzgB, fM121B, fM121C, fC221A, fC221B, fC221C, fC721A, fC721B, fPom0A, fPom0C;
    private static Method mPzgParse, mNanoToBytes;
    private static Constructor<?> ctorContent;
    private static Class<?> cContentType;
    private static Object enumChat;

    private MessageVault() {}

    private static synchronized boolean ensureReflection() {
        if (reflTried) return reflOk;
        reflTried = true;
        try {
            Class<?> msg = Class.forName("com.snapchat.client.messaging.Message");
            fDescriptor = msg.getDeclaredField("mDescriptor");
            fSenderId = msg.getDeclaredField("mSenderId");
            fContent = msg.getDeclaredField("mMessageContent");
            fMetadata = msg.getDeclaredField("mMetadata");
            fOrderKey = msg.getDeclaredField("mOrderKey");
            setAccessible(fDescriptor, fSenderId, fContent, fMetadata, fOrderKey);

            Class<?> desc = Class.forName("com.snapchat.client.messaging.MessageDescriptor");
            fConvId = desc.getDeclaredField("mConversationId");
            fMessageId = desc.getDeclaredField("mMessageId");
            setAccessible(fConvId, fMessageId);

            Class<?> uuid = Class.forName("com.snapchat.client.messaging.UUID");
            fUuidId = uuid.getDeclaredField("mId");
            setAccessible(fUuidId);

            Class<?> content = Class.forName("com.snapchat.client.messaging.MessageContent");
            fContentType = content.getDeclaredField("mContentType");
            fContentBytes = content.getDeclaredField("mContent");
            fQuoted = content.getDeclaredField("mQuotedMessage");
            setAccessible(fContentType, fContentBytes, fQuoted);

            Class<?> meta = Class.forName("com.snapchat.client.messaging.MessageMetadata");
            fCreatedAt = meta.getDeclaredField("mCreatedAt");
            setAccessible(fCreatedAt);
            try {
                fIsSaveable = meta.getDeclaredField("mIsSaveable");
                fIsReactable = meta.getDeclaredField("mIsReactable");
                setAccessible(fIsSaveable, fIsReactable);
            } catch (Throwable ignored) {
            }

            cContentType = Class.forName("com.snapchat.client.messaging.ContentType");
            @SuppressWarnings({"unchecked", "rawtypes"})
            Object chat = Enum.valueOf((Class<Enum>) cContentType, "CHAT");
            enumChat = chat;

            ctorContent = content.getConstructor(
                    byte[].class, cContentType,
                    ArrayList.class, ArrayList.class, ArrayList.class, ArrayList.class,
                    Class.forName("com.snapchat.client.messaging.QuotedMessage"),
                    Class.forName("com.snapchat.client.messaging.SnapDisplayInfo"),
                    Class.forName("com.snapchat.client.messaging.MessageTypeMetadata"),
                    Class.forName("com.snapchat.client.messaging.SnapModeInfo"),
                    Class.forName("com.snapchat.client.messaging.PublicGroupMessageMetadata"),
                    Class.forName("com.snapchat.client.messaging.MassSnapMessageMetadata"));

            reflOk = true;
        } catch (Throwable t) {
            Log.e(TAG, "reflection init failed", t);
            reflOk = false;
        }
        return reflOk;
    }

    private static void setAccessible(Field... fields) {
        for (Field f : fields) {
            if (f != null) f.setAccessible(true);
        }
    }

    private static Object getField(Object owner, String name) {
        if (owner == null) return null;
        for (Class<?> c = owner.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(owner);
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    private static String uuidHex(Object uuid) {
        if (uuid == null || fUuidId == null) return null;
        try {
            byte[] id = (byte[]) fUuidId.get(uuid);
            if (id == null || id.length == 0) return null;
            StringBuilder sb = new StringBuilder(id.length * 2);
            for (byte b : id) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Throwable t) {
            return null;
        }
    }

    private static Context appContext() {
        try {
            return ModOverlay.getAppContext();
        } catch (Throwable t) {
            return null;
        }
    }

    private static synchronized SQLiteDatabase db() {
        if (db != null && db.isOpen()) return db;
        Context ctx = appContext();
        if (ctx == null) return null;
        try {
            db = ctx.openOrCreateDatabase("snaptweaks_messages.db", Context.MODE_PRIVATE, null);
            db.execSQL("CREATE TABLE IF NOT EXISTS messages ("
                    + "uniq TEXT PRIMARY KEY, conv TEXT, order_key INTEGER, sender TEXT, "
                    + "created_at INTEGER, content_type TEXT, text TEXT, content BLOB, "
                    + "first_seen INTEGER, deleted INTEGER DEFAULT 0)");
            db.execSQL("CREATE TABLE IF NOT EXISTS conversations (conv TEXT PRIMARY KEY, title TEXT, is_group INTEGER DEFAULT 0)");
            try {
                db.execSQL("ALTER TABLE conversations ADD COLUMN is_group INTEGER DEFAULT 0");
            } catch (Throwable ignored) {
            }
            loadTitlesLocked();
            if (executor == null) {
                executor = Executors.newSingleThreadExecutor(r -> {
                    Thread t = new Thread(r, "SnapTweaksMsgVault");
                    t.setDaemon(true);
                    return t;
                });
            }
        } catch (Throwable t) {
            Log.w(TAG, "db open failed", t);
            db = null;
        }
        return db;
    }

    private static void loadTitlesLocked() {
        if (titlesLoaded || db == null) return;
        titlesLoaded = true;
        Cursor c = null;
        try {
            c = db.rawQuery("SELECT conv, title, is_group FROM conversations", null);
            while (c.moveToNext()) {
                String conv = c.getString(0);
                String title = c.getString(1);
                boolean grp = false;
                try { grp = c.getInt(2) != 0; } catch (Throwable ignored) {}
                if (conv != null && title != null) {
                    titles.put(conv, title);
                    groups.put(conv, grp);
                    String liveKey = title.trim().toLowerCase(java.util.Locale.US);
                    if (!liveKey.isEmpty()) latestTitleConv.put(liveKey, conv);
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) try { c.close(); } catch (Throwable ignored) {}
        }
    }

    private static void runAsync(Runnable r) {
        ExecutorService ex = executor;
        if (ex == null) {
            SQLiteDatabase d = db();
            if (d == null) return;
            ex = executor;
        }
        if (ex == null) return;
        try {
            ex.execute(r);
        } catch (Throwable ignored) {
        }
    }

    // ---------------------------------------------------------------- hook entry

    /** Called at the end of every com.snapchat.client.messaging.Message constructor. */
    public static void onMessageBuilt(Object msg) {
        if (msg == null) return;
        try {
            if (!ensureReflection()) return;
            Object preMetadata = fMetadata.get(msg);
            Object preContent = fContent.get(msg);
            // Hollowify port: Bypass Message Action Restrictions - force saveable + reactable metadata.
            if (preMetadata != null) {
                try {
                    boolean master = Prefs.getBool(Prefs.BYPASS_MSG_ACTIONS, true);
                    if (fIsSaveable != null && (master || Prefs.getBool(Prefs.FORCE_MSG_SAVEABLE, false))) {
                        fIsSaveable.setBoolean(preMetadata, true);
                    }
                    if (fIsReactable != null && (master || Prefs.getBool(Prefs.FORCE_MSG_REACTABLE, false))) {
                        fIsReactable.setBoolean(preMetadata, true);
                    }
                } catch (Throwable ignored) {
                }
            }
            // Hollowify port: Unlimited snap view time - SNAP content mediaAttributes proto edit.
            if (preContent != null && Prefs.getBool(Prefs.UNLIMITED_SNAP_VIEW, false)) {
                try {
                    Object preCt = fContentType.get(preContent);
                    String preCtName = preCt instanceof Enum ? ((Enum<?>) preCt).name() : "";
                    if ("SNAP".equals(preCtName)) {
                        Object preBytes = fContentBytes.get(preContent);
                        if (preBytes instanceof byte[]) {
                            byte[] edited = ProtoEdit.unlimitedSnapView((byte[]) preBytes);
                            if (edited != null) fContentBytes.set(preContent, edited);
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            if (!Prefs.getBool(Prefs.KEEP_DELETED_MSGS, true)) return;
            Object descriptor = fDescriptor.get(msg);
            if (descriptor == null) return;
            Object convUuid = fConvId.get(descriptor);
            String conv = uuidHex(convUuid);
            if (conv == null) return;
            String senderHex = uuidHex(fSenderId.get(msg));
            long orderKey = fOrderKey.getLong(msg);
            Object metadata = fMetadata.get(msg);
            long createdAt = 0L;
            if (metadata != null) {
                try {
                    createdAt = fCreatedAt.getLong(metadata);
                } catch (Throwable ignored) {
                }
            }
            String key = conv + ":" + orderKey;
            long messageId = 0L;
            try {
                if (fMessageId != null) messageId = fMessageId.getLong(descriptor);
            } catch (Throwable ignored) {
            }
            boolean inline = Prefs.getBool(Prefs.BC_DELETED_INLINE, true);
            Object content = fContent.get(msg);
            if (content == null) {
                if (inline) {
                    DeletedItems.Record rec = DeletedItems.find(conv, orderKey, messageId);
                    if (rec != null && rec.deleted && !rec.dismissed
                            && DeletedItems.isKindVisible(rec.kind) && "chat".equals(rec.kind)) {
                        MsgEntry e = memory.get(key);
                        if (e != null && e.content != null && "CHAT".equals(e.contentType)) restoreInline(msg, e, key);
                    }
                } else if (Prefs.getBool(Prefs.RESTORE_DELETED_MSGS, true)) {
                    MsgEntry e = memory.get(key);
                    if (e != null && e.content != null) restore(msg, e, key);
                }
                return;
            }
            Object ctObj = fContentType.get(content);
            String ct = ctObj instanceof Enum ? ((Enum<?>) ctObj).name() : "UNKNOWN";
            if (inline) {
                if ("STATUS".equals(ct)) {
                    DeletedItems.Record rec = DeletedItems.markDeleted(conv, orderKey, messageId, senderHex, createdAt, ct);
                    if (rec != null && rec.deleted && !rec.dismissed
                            && DeletedItems.isKindVisible(rec.kind) && "chat".equals(rec.kind)) {
                        MsgEntry e = memory.get(key);
                        if (e != null && e.content != null && "CHAT".equals(e.contentType)) {
                            restoreInline(msg, e, key);
                        } else if (Prefs.getBool(Prefs.RESTORE_FROM_DB, true)) {
                            restoreFromDbInline(msg, rec, key);
                        }
                    }
                    recordDeletedAsync(key, conv, orderKey, senderHex, createdAt, ct);
                    return;
                }
            } else {
                boolean deleted = "STATUS".equals(ct) || isQuotedDeleted(content);
                if (deleted) {
                    boolean restoreOn = Prefs.getBool(Prefs.RESTORE_DELETED_MSGS, true);
                    MsgEntry e = memory.get(key);
                    if (restoreOn && e != null && e.content != null && !"STATUS".equals(e.contentType)) {
                        restore(msg, e, key);
                    } else if (!(restoreOn && Prefs.getBool(Prefs.RESTORE_FROM_DB, true) && restoreFromDb(msg, key))) {
                        recordDeletedAsync(key, conv, orderKey, senderHex, createdAt, ct);
                        return;
                    }
                    recordDeletedAsync(key, conv, orderKey, senderHex, createdAt, ct);
                    return;
                }
            }
            if (Prefs.getBool(Prefs.LOG_ONLY_TEXT, false) && !"CHAT".equals(ct)) return;
            if (Prefs.getBool(Prefs.LOG_SKIP_STATUS, false) && ct.startsWith("STATUS")) return;
            MsgEntry e = new MsgEntry();
            e.orderKey = orderKey;
            e.conv = conv;
            e.sender = senderHex;
            e.createdAt = createdAt;
            e.contentType = ct;
            e.content = content;
            e.metadata = metadata;
            byte[] bytes = null;
            try {
                Object b = fContentBytes.get(content);
                if (b instanceof byte[]) bytes = (byte[]) b;
            } catch (Throwable ignored) {
            }
            if (inline) {
                try {
                    String plain = "CHAT".equals(ct) ? decodeChatText(bytes) : null;
                    DeletedItems.onOriginalBuilt(conv, orderKey, messageId, senderHex, ct, plain, createdAt, bytes,
                            detectSnapKind(content, ct, bytes));
                } catch (Throwable ignored) {
                }
            }
            try {
                e.indicators = computeIndicators(ct, content, metadata, bytes);
            } catch (Throwable ignored) {
            }
            try {
                LocalMessageConverter.onMessageBuilt(msg, content, descriptor, conv, orderKey, ct, bytes);
            } catch (Throwable ignored) {
            }
            if ("CHAT".equals(ct) && bytes != null && Prefs.getBool(Prefs.INSTANT_TRANSLATION, false)) {
                try {
                    String original = decodeChatText(bytes);
                    String translated = translateInstant(original);
                    if (translated != null && !translated.isEmpty() && !translated.equals(original)) {
                        byte[] edited = ProtoEdit.replaceChatText(bytes, translated);
                        if (edited != null) {
                            try {
                                fContentBytes.set(content, edited);
                            } catch (Throwable ignored) {
                            }
                            bytes = edited;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            if ("CHAT".equals(ct)) e.contentBytes = bytes;
            memory.put(key, e);
            try {
                maybeAutoActions(msg, descriptor, conv, senderHex, ct, bytes);
            } catch (Throwable ignored) {
            }
            if ("CHAT".equals(ct) && bytes != null) {
                final byte[] fb = bytes;
                final String fkey = key, fconv = conv, fsender = senderHex, fct = ct;
                final long forder = orderKey, fcreated = createdAt;
                runAsync(() -> insertNormal(fkey, fconv, forder, fsender, fcreated, fct, fb));
            } else {
                final String k2 = key, c2 = conv, s2 = senderHex, t2 = ct;
                final long o2 = orderKey, cr2 = createdAt;
                runAsync(() -> insertNormalNoBody(k2, c2, o2, s2, cr2, t2));
            }
        } catch (Throwable t) {
            if (errorCount++ < 5) Log.w(TAG, "onMessageBuilt error", t);
        }
    }

    private static String translateInstant(String text) {
        try {
            if (text == null) return null;
            String t = text.trim();
            if (t.isEmpty() || t.length() > 1000) return null;
            String target = Prefs.getString(Prefs.TRANSLATE_TARGET, "en");
            if (target == null || target.trim().isEmpty()) target = "en";
            String url = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl="
                    + java.net.URLEncoder.encode(target.trim(), "UTF-8") + "&dt=t&q="
                    + java.net.URLEncoder.encode(t, "UTF-8");
            Net.Response res = Net.get(url, Net.DESKTOP_UA, 128 * 1024, 4000);
            if (res.code != 200 || res.body == null) return null;
            org.json.JSONArray root = new org.json.JSONArray(res.text());
            org.json.JSONArray segs = root.optJSONArray(0);
            if (segs == null) return null;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < segs.length(); i++) {
                org.json.JSONArray pair = segs.optJSONArray(i);
                if (pair != null) sb.append(pair.optString(0, ""));
            }
            return sb.toString().trim();
        } catch (Throwable t) {
            return null;
        }
    }

    private static final java.util.Map<String, Long> lastAutoReply = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Set<String> autoReadDone = Collections.synchronizedSet(new HashSet<>());

    private static void maybeAutoActions(Object msg, Object descriptor, String conv, String senderHex,
                                         String ct, byte[] bytes) {
        if (conv == null || senderHex == null) return;
        boolean own = fr.josselinonduty.snapchat.Hooks.noteOwnSenderIfMatches(
                "CHAT".equals(ct) ? bytes : null, senderHex);
        String ownHex = Prefs.getString(Prefs.OWN_SENDER_HEX, "");
        if (!own && ownHex != null && !ownHex.isEmpty() && ownHex.equalsIgnoreCase(senderHex)) own = true;
        long messageId = 0L;
        try {
            if (fMessageId != null) messageId = fMessageId.getLong(descriptor);
        } catch (Throwable ignored) {
        }
        boolean isChat = "CHAT".equals(ct);
        boolean isSnap = "SNAP".equals(ct) || "EXTERNAL_MEDIA".equals(ct) || "TINY_SNAP".equals(ct);
        if (own) {
            if (messageId != 0L && (isChat || isSnap) && Prefs.getBool(Prefs.AUTO_DELETE_SENT, false)) {
                final String fconv = conv;
                final long fmid = messageId;
                long delayMs = Math.max(0, Prefs.getInt(Prefs.AUTO_DELETE_DELAY_SEC, 3)) * 1000L;
                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                    String err = NativeSender.eraseMessage(fconv, fmid);
                    if (err != null) Log.w(TAG, "auto delete failed: " + err);
                }, delayMs);
            }
            return;
        }
        if (ownHex == null || ownHex.isEmpty()) return; // account id not learned yet; stay safe
        if (messageId == 0L) return;
        String dedupe = conv + ":" + messageId + ":" + ct;
        if (!isChat && !isSnap) return;

        boolean autoRead = Prefs.getBool(Prefs.AUTO_READ, false);
        boolean autoOpen = Prefs.getBool(Prefs.AUTO_OPEN_SNAPS, false);
        boolean ghostChat = Prefs.getBool(Prefs.HIDE_READS, false) || Prefs.getBool(Prefs.HIDE_READS_CHAT, false);
        boolean ghostMedia = Prefs.getBool(Prefs.HIDE_READS, false) || Prefs.getBool(Prefs.HIDE_READS_MEDIA, false);
        boolean doChatReceipt = isChat && autoRead && !ghostChat;
        boolean doSnapRead = isSnap && (autoOpen || (autoRead && !ghostMedia));
        if ((doChatReceipt || doSnapRead) && autoReadDone.add(dedupe)) {
            String err = NativeSender.markRead(conv, messageId, doChatReceipt, doSnapRead);
            if (err != null) {
                autoReadDone.remove(dedupe);
                Log.w(TAG, "auto read failed conv=" + shortId(conv) + " err=" + err);
            }
        }
        if (isChat && Prefs.getBool(Prefs.AUTO_REPLY, false) && bytes != null) {
            String text = decodeChatText(bytes);
            if (text == null || text.trim().isEmpty()) return;
            String reply = Prefs.getString(Prefs.AUTO_REPLY_TEXT, "Auto reply: I'll get back to you soon.");
            if (reply == null || reply.trim().isEmpty()) return;
            if (text.trim().equals(reply.trim())) return;
            long cooldownMs = Math.max(5, Prefs.getInt(Prefs.AUTO_REPLY_COOLDOWN, 60)) * 1000L;
            long now = System.currentTimeMillis();
            Long prev = lastAutoReply.get(conv);
            if (prev != null && now - prev < cooldownMs) return;
            lastAutoReply.put(conv, now);
            String err = NativeSender.sendTextHex(conv, reply, null);
            if (err != null) {
                lastAutoReply.remove(conv);
                Log.w(TAG, "auto reply failed conv=" + shortId(conv) + " err=" + err);
            }
        }
    }

    private static boolean isQuotedDeleted(Object content) {
        try {
            Object quoted = fQuoted.get(content);
            if (quoted == null) return false;
            for (Field f : quoted.getClass().getDeclaredFields()) {
                if (f.getType().getName().endsWith("QuotedMessageContentStatus")) {
                    f.setAccessible(true);
                    Object v = f.get(quoted);
                    if (v instanceof Enum) {
                        String n = ((Enum<?>) v).name();
                        return "DELETED".equals(n) || "STORYMEDIADELETEDBYPOSTER".equals(n);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /** Puts the cached original content (with a "[deleted] " marker on text) back on the message. */
    private static void restore(Object msg, MsgEntry e, String key) {
        try {
            Object newContent = e.content;
            if ("CHAT".equals(e.contentType) && e.contentBytes != null
                    && Prefs.getBool(Prefs.MSG_DELETED_PREFIX, true)) {
                try {
                    byte[] marked = markChatText(e.contentBytes, "[deleted] ");
                    if (marked != null) {
                        Object mc = buildChatContent(marked);
                        if (mc != null) newContent = mc;
                    }
                } catch (Throwable ignored) {
                }
            }
            fContent.set(msg, newContent);
            if (e.metadata != null) {
                try {
                    fMetadata.set(msg, e.metadata);
                } catch (Throwable ignored) {
                }
            }
            restored.add(key);
        } catch (Throwable t) {
            if (errorCount++ < 5) Log.w(TAG, "restore error", t);
        }
    }

    /** ChapChap inline presentation: put the cached original back WITHOUT a "[deleted]" prefix. */
    private static void restoreInline(Object msg, MsgEntry e, String key) {
        try {
            if (e == null || e.content == null) return;
            fContent.set(msg, e.content);
            if (e.metadata != null) {
                try {
                    fMetadata.set(msg, e.metadata);
                } catch (Throwable ignored) {
                }
            }
            restored.add(key);
        } catch (Throwable t) {
            if (errorCount++ < 5) Log.w(TAG, "restoreInline error", t);
        }
    }

    /** ChapChap inline presentation fallback from the already-authorised local record body. */
    private static boolean restoreFromDbInline(Object msg, DeletedItems.Record rec, String key) {
        try {
            if (rec == null || !rec.hasBody()) return false;
            byte[] bytes = encodeChatText(rec.body);
            Object mc = buildChatContent(bytes);
            if (mc == null) return false;
            fContent.set(msg, mc);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** After a restart the in-memory object is gone; text messages can be rebuilt from the log. */
    private static boolean restoreFromDb(Object msg, String key) {
        SQLiteDatabase d = db();
        if (d == null) return false;
        Cursor c = null;
        try {
            c = d.rawQuery("SELECT content_type, content FROM messages WHERE uniq=? AND deleted=0 LIMIT 1", new String[]{key});
            if (!c.moveToFirst()) return false;
            String ct = c.getString(0);
            byte[] bytes = c.isNull(1) ? null : c.getBlob(1);
            if (!"CHAT".equals(ct) || bytes == null) return false;
            byte[] marked = Prefs.getBool(Prefs.MSG_DELETED_PREFIX, true) ? markChatText(bytes, "[deleted] ") : null;
            Object mc = buildChatContent(marked != null ? marked : bytes);
            if (mc == null) return false;
            fContent.set(msg, mc);
            return true;
        } catch (Throwable ignored) {
            return false;
        } finally {
            if (c != null) try { c.close(); } catch (Throwable ignored) {}
        }
    }

    private static Object buildChatContent(byte[] bytes) {
        if (ctorContent == null || enumChat == null) return null;
        try {
            return ctorContent.newInstance(bytes, enumChat,
                    new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(),
                    null, null, null, null, null, null);
        } catch (Throwable t) {
            return null;
        }
    }

    // ---------------------------------------------------------------- CHAT protobuf text

    // Snapchat 14.33.1.0 CHAT text content is a tiny protobuf: field 2 (message) contains a
    // nested message whose field 1 is the UTF-8 text. The rich Java-built content also carries
    // styling runs, but the nested field 1 always holds the full plain text (same layout the
    // native sender uses in hollowify/PurrfectSnap's MessageSender).

    private static int[] readVarint(byte[] b, int pos) {
        int result = 0, shift = 0;
        while (pos < b.length) {
            int x = b[pos++] & 0xFF;
            result |= (x & 0x7F) << shift;
            if ((x & 0x80) == 0) break;
            shift += 7;
            if (shift > 35) return null;
        }
        return new int[]{result, pos};
    }

    private static void writeVarint(java.io.ByteArrayOutputStream out, int value) {
        int v = value;
        while ((v & ~0x7F) != 0) {
            out.write((v & 0x7F) | 0x80);
            v >>>= 7;
        }
        out.write(v);
    }

    /** Reads the first length-delimited field with the wanted number, or null. */
    private static byte[] protoField(byte[] b, int wantedField) {
        if (b == null) return null;
        int pos = 0;
        while (pos < b.length) {
            int[] tag = readVarint(b, pos);
            if (tag == null) return null;
            pos = tag[1];
            int field = tag[0] >>> 3;
            int wire = tag[0] & 7;
            if (wire == 0) {
                int[] v = readVarint(b, pos);
                if (v == null) return null;
                pos = v[1];
            } else if (wire == 2) {
                int[] len = readVarint(b, pos);
                if (len == null) return null;
                pos = len[1];
                int end = pos + len[0];
                if (len[0] < 0 || end > b.length) return null;
                if (field == wantedField) {
                    byte[] out = new byte[len[0]];
                    System.arraycopy(b, pos, out, 0, len[0]);
                    return out;
                }
                pos = end;
            } else if (wire == 5) {
                pos += 4;
            } else if (wire == 1) {
                pos += 8;
            } else {
                return null;
            }
        }
        return null;
    }

    /** Extracts the plain text from CHAT content bytes. */
    public static String decodeChatText(byte[] bytes) {
        try {
            if (bytes == null || bytes.length == 0) return null;
            byte[] inner = protoField(bytes, 2);
            if (inner == null) inner = bytes; // tolerate a bare message body
            byte[] text = protoField(inner, 1);
            if (text == null) return null;
            String s = new String(text, java.nio.charset.StandardCharsets.UTF_8);
            return s.isEmpty() ? null : s;
        } catch (Throwable t) {
            return null;
        }
    }

    /** Rebuilds simple CHAT content bytes around the given text (field 2 { field 1: text }). */
    private static byte[] encodeChatText(String text) {
        try {
            byte[] utf8 = text.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            java.io.ByteArrayOutputStream inner = new java.io.ByteArrayOutputStream(utf8.length + 8);
            inner.write(0x0A); // field 1, wire type 2
            writeVarint(inner, utf8.length);
            inner.write(utf8);
            byte[] sub = inner.toByteArray();
            java.io.ByteArrayOutputStream outer = new java.io.ByteArrayOutputStream(sub.length + 8);
            outer.write(0x12); // field 2, wire type 2
            writeVarint(outer, sub.length);
            outer.write(sub);
            return outer.toByteArray();
        } catch (Throwable t) {
            return null;
        }
    }

    /** Returns CHAT content bytes with prefix added to the text, or null when not decodable. */
    private static byte[] markChatText(byte[] bytes, String prefix) {
        String text = decodeChatText(bytes);
        if (text == null) return null;
        return encodeChatText(prefix + text);
    }

    // ---------------------------------------------------------------- DB writes

    private static void insertNormal(String key, String conv, long order, String sender, long created, String ct, byte[] bytes) {
        try {
            SQLiteDatabase d = db();
            if (d == null) return;
            String text = decodeChatText(bytes);
            ContentValues cv = new ContentValues();
            cv.put("uniq", key);
            cv.put("conv", conv);
            cv.put("order_key", order);
            cv.put("sender", sender == null ? "" : sender);
            cv.put("created_at", created);
            cv.put("content_type", ct);
            cv.put("text", text == null ? "" : text);
            cv.put("content", bytes);
            cv.put("first_seen", System.currentTimeMillis());
            cv.put("deleted", 0);
            d.insertWithOnConflict("messages", null, cv, SQLiteDatabase.CONFLICT_IGNORE);
        } catch (Throwable ignored) {
        }
    }

    private static void insertNormalNoBody(String key, String conv, long order, String sender, long created, String ct) {
        try {
            SQLiteDatabase d = db();
            if (d == null) return;
            ContentValues cv = new ContentValues();
            cv.put("uniq", key);
            cv.put("conv", conv);
            cv.put("order_key", order);
            cv.put("sender", sender == null ? "" : sender);
            cv.put("created_at", created);
            cv.put("content_type", ct);
            cv.put("text", "");
            cv.put("first_seen", System.currentTimeMillis());
            cv.put("deleted", 0);
            d.insertWithOnConflict("messages", null, cv, SQLiteDatabase.CONFLICT_IGNORE);
        } catch (Throwable ignored) {
        }
    }

    private static void recordDeletedAsync(final String key, final String conv, final long order, final String sender, final long created, final String ct) {
        runAsync(() -> {
            try {
                SQLiteDatabase d = db();
                if (d == null) return;
                ContentValues cv = new ContentValues();
                cv.put("deleted", 1);
                int n = d.update("messages", cv, "uniq=?", new String[]{key});
                if (n == 0) {
                    ContentValues row = new ContentValues();
                    row.put("uniq", key);
                    row.put("conv", conv);
                    row.put("order_key", order);
                    row.put("sender", sender == null ? "" : sender);
                    row.put("created_at", created);
                    row.put("content_type", ct);
                    row.put("text", "");
                    row.put("first_seen", System.currentTimeMillis());
                    row.put("deleted", 1);
                    d.insertWithOnConflict("messages", null, row, SQLiteDatabase.CONFLICT_REPLACE);
                }
                if (deleted != null) {
                    // nothing to do; kept for readability
                }
            } catch (Throwable ignored) {
            }
        });
    }

    // A tiny extra set to expose which stored rows were flagged deleted in this process.
    private static final Set<String> deleted = Collections.synchronizedSet(new HashSet<String>());

    // ---------------------------------------------------------------- conversations

    /** Marks the conversation currently bound in the live chat feed as the preferred id for its title. */
    public static void recordLiveTitle(String title, String conv) {
        try {
            if (title == null || conv == null) return;
            String key = title.trim().toLowerCase(java.util.Locale.US);
            if (!key.isEmpty()) latestTitleConv.put(key, conv);
        } catch (Throwable ignored) {
        }
    }

    /** Called from UiChatList.bind with the chat row's view model to learn conversation titles. */
    public static void recordConversation(Object runModel) {
        try {
            if (runModel == null) return;
            if (!Prefs.getBool(Prefs.KEEP_DELETED_MSGS, true)) return;
            String s = runModel.toString();
            int idx = s.indexOf("feedDisplayName=");
            if (idx < 0) return;
            int start = idx + "feedDisplayName=".length();
            int end = s.indexOf(", participantsSize=", start);
            if (end < 0) end = s.indexOf(',', start);
            if (end < 0) end = Math.min(s.length(), start + 80);
            String title = s.substring(start, end).trim();
            if (title.isEmpty() || title.length() > 100) return;
            Object ugm = getField(runModel, "a");
            if (ugm == null) return;
            Object feed = getField(ugm, "a");
            if (feed == null) return;
            Method m = feed.getClass().getMethod("getConversationId");
            Object uuid = m.invoke(feed);
            String conv = uuidHex(uuid);
            if (conv == null) return;
            boolean group = false;
            try {
                Method gm = feed.getClass().getMethod("getConversationType");
                Object ct = gm.invoke(feed);
                if (ct != null && String.valueOf(ct).toUpperCase(java.util.Locale.US).contains("GROUP")) group = true;
            } catch (Throwable ignored) {
            }
            if (!group && s.toUpperCase(java.util.Locale.US).contains("USERCREATEDGROUP")) group = true;
            String prev = titles.get(conv);
            Boolean prevGroup = groups.get(conv);
            boolean groupChanged = prevGroup == null || prevGroup.booleanValue() != group;
            if (title.equals(prev) && !groupChanged) return;
            titles.put(conv, title);
            groups.put(conv, group);
            try {
                String liveKey = title.trim().toLowerCase(java.util.Locale.US);
                if (!liveKey.isEmpty()) latestTitleConv.put(liveKey, conv);
            } catch (Throwable ignored) {
            }
            final String fconv = conv, ftitle = title;
            final boolean fgroup = group;
            runAsync(() -> {
                try {
                    SQLiteDatabase d = db();
                    if (d == null) return;
                    ContentValues cv = new ContentValues();
                    cv.put("conv", fconv);
                    cv.put("title", ftitle);
                    cv.put("is_group", fgroup ? 1 : 0);
                    d.insertWithOnConflict("conversations", null, cv, SQLiteDatabase.CONFLICT_REPLACE);
                } catch (Throwable ignored) {
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static String detectSnapKind(Object content, String ct, byte[] bytes) {
        if (content == null || !("SNAP".equals(ct) || "TINY_SNAP".equals(ct) || "EXTERNAL_MEDIA".equals(ct))) {
            return DeletedItems.cardKindForContentType(ct, bytes);
        }
        boolean sawVideo = false;
        boolean sawImage = false;
        try {
            // MediaReference lists carry MediaType/MediaReferenceType enums (IMAGE/VIDEO); the
            // ASCII scan in DeletedItems.cardKindForContentType misses them because the SNAP
            // content bytes are protobuf metadata, so read them from the live MessageContent object.
            Object rem = getField(content, "mRemoteMediaInfo");
            if (rem instanceof Iterable) {
                for (Object o : (Iterable<?>) rem) {
                    Object mt = getField(o, "mMediaType");
                    String nm = String.valueOf(mt).toUpperCase(java.util.Locale.US);
                    if (nm.contains("VIDEO")) sawVideo = true;
                    else if (nm.contains("IMAGE") || nm.contains("GIF")) sawImage = true;
                }
            }
            Object refs = getField(content, "mRemoteMediaReferences");
            if (refs instanceof Iterable) {
                for (Object list : (Iterable<?>) refs) {
                    Object mrefs = getField(list, "mMediaReferences");
                    if (mrefs instanceof Iterable) {
                        for (Object ref : (Iterable<?>) mrefs) {
                            Object mt = getField(ref, "mMediaType");
                            String nm = String.valueOf(mt).toUpperCase(java.util.Locale.US);
                            if (nm.contains("VIDEO")) sawVideo = true;
                            else if (nm.contains("IMAGE") || nm.contains("ANIMATED_IMAGE")) sawImage = true;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        if (sawVideo) return "video";
        String fallback = DeletedItems.cardKindForContentType(ct, bytes);
        if ("video".equals(fallback)) return "video";
        return sawImage ? "photo" : fallback;
    }

    private static String computeIndicators(String ct, Object content, Object metadata, byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        try {
            if ("SNAP".equals(ct)) sb.append("\uD83D\uDCF7");
            else if ("TINY_SNAP".equals(ct)) sb.append("\u26A1");
            else if ("EXTERNAL_MEDIA".equals(ct)) sb.append("\uD83C\uDF10");
            else if ("NOTE".equals(ct)) sb.append("\uD83C\uDFA4");
            else if ("STICKER".equals(ct)) sb.append("\uD83D\uDE00");
            else if ("LOCATION".equals(ct)) sb.append("\uD83D\uDCCD");
            if (content != null) {
                if (getField(content, "mQuotedMessage") != null) sb.append("\u21A9");
                Object sm = getField(content, "mSnapModeInfo");
                if (sm != null) {
                    Object one = getField(sm, "mOneTimeOnlySnap");
                    if (Boolean.TRUE.equals(one)) sb.append("1\u00D7");
                }
                Object sd = getField(content, "mSnapDisplayInfo");
                if (sd != null && Boolean.TRUE.equals(getField(sd, "mHasAudio"))) sb.append("\uD83D\uDD0A");
                Object mtm = getField(content, "mMessageTypeMetadata");
                if (mtm != null) {
                    if (getField(mtm, "mAudioNoteMetadata") != null) sb.append("\uD83C\uDF99");
                    if (getField(mtm, "mShareMetadata") != null) sb.append("\uD83D\uDD17");
                    if (getField(mtm, "mSnapReplyMetadata") != null) sb.append("\u21A9");
                }
            }
            if (metadata != null) {
                if (getField(metadata, "mBundleMetadata") != null) sb.append("\uD83D\uDCE6");
                if (getField(metadata, "mPollMetadata") != null) sb.append("\uD83D\uDCCA");
                if (getField(metadata, "mTipMetadata") != null) sb.append("\uD83D\uDCB8");
            }
            if ("CHAT".equals(ct) && bytes != null && bytes.length > 0 && decodeChatText(bytes) == null) {
                sb.append("ENC");
            }
        } catch (Throwable ignored) {
        }
        return sb.toString();
    }

    public static String latestIndicators(String convHex) {
        if (convHex == null || convHex.isEmpty()) return "";
        try {
            MsgEntry best = null;
            synchronized (memory) {
                for (MsgEntry e : memory.values()) {
                    if (e == null || !convHex.equals(e.conv)) continue;
                    if (best == null || e.orderKey > best.orderKey) best = e;
                }
            }
            if (best != null && best.indicators != null && !best.indicators.isEmpty()) return best.indicators;
            SQLiteDatabase d = db();
            if (d == null) return best != null && best.indicators != null ? best.indicators : "";
            Cursor c = null;
            try {
                c = d.rawQuery("SELECT content_type FROM messages WHERE conv=? AND deleted=0 ORDER BY order_key DESC LIMIT 1",
                        new String[]{convHex});
                if (c.moveToFirst()) {
                    String ct = c.getString(0);
                    if ("SNAP".equals(ct)) return "\uD83D\uDCF7";
                    if ("NOTE".equals(ct)) return "\uD83C\uDFA4";
                    if ("EXTERNAL_MEDIA".equals(ct)) return "\uD83C\uDF10";
                }
            } finally {
                if (c != null) try { c.close(); } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    /** Latest logged chat preview for a conversation (memory first, then local DB). */
    public static String latestPreview(String convHex) {
        if (convHex == null || convHex.isEmpty()) return "";
        try {
            MsgEntry best = null;
            synchronized (memory) {
                for (MsgEntry e : memory.values()) {
                    if (e == null || !convHex.equals(e.conv)) continue;
                    if (best == null || e.orderKey > best.orderKey) best = e;
                }
            }
            if (best != null) {
                String text = previewOf(best.contentType, best.contentBytes);
                if (text != null && !text.isEmpty()) return text;
            }
            SQLiteDatabase d = db();
            if (d == null) return "";
            Cursor c = null;
            try {
                c = d.rawQuery("SELECT content_type, text FROM messages WHERE conv=? AND deleted=0 AND text!='' ORDER BY order_key DESC LIMIT 1",
                        new String[]{convHex});
                if (c.moveToFirst()) {
                    String ct = c.getString(0);
                    String text = c.getString(1);
                    if (text != null && !text.isEmpty()) return text;
                    return previewOf(ct, null);
                }
            } finally {
                if (c != null) try { c.close(); } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    private static String previewOf(String ct, byte[] bytes) {
        if ("CHAT".equals(ct)) {
            String t = bytes == null ? null : decodeChatText(bytes);
            if (t == null) return "";
            t = t.replace('\n', ' ').replace('\r', ' ').trim();
            return t.length() > 90 ? t.substring(0, 90) + "…" : t;
        }
        if ("SNAP".equals(ct) || "EXTERNAL_MEDIA".equals(ct) || "TINY_SNAP".equals(ct)) return "📷 Snap";
        if ("NOTE".equals(ct)) return "📝 Note";
        if ("STICKER".equals(ct)) return "Sticker";
        if (ct == null || ct.isEmpty() || "STATUS".equals(ct)) return "";
        return "[" + ct + "]";
    }

    // ---------------------------------------------------------------- viewer API

    public static int[] counts() {
        int total = 0, del = 0;
        SQLiteDatabase d = db();
        if (d == null) return new int[]{0, 0};
        Cursor c = null;
        try {
            c = d.rawQuery("SELECT COUNT(*), SUM(CASE WHEN deleted=1 THEN 1 ELSE 0 END) FROM messages", NO_COLS);
            if (c.moveToFirst()) {
                total = c.getInt(0);
                del = c.isNull(1) ? 0 : c.getInt(1);
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) try { c.close(); } catch (Throwable ignored) {}
        }
        return new int[]{total, del};
    }

    public static String summary(Context context) {
        int[] c = counts();
        return c[0] + " kept · " + c[1] + " deleted";
    }

    public static ArrayList<Row> list(boolean deletedOnly, int limit) {
        ArrayList<Row> out = new ArrayList<>();
        SQLiteDatabase d = db();
        if (d == null) return out;
        Cursor c = null;
        try {
            String where = deletedOnly ? " WHERE deleted=1" : "";
            c = d.rawQuery("SELECT conv, sender, created_at, content_type, text, deleted, order_key FROM messages"
                    + where + " ORDER BY deleted DESC, created_at DESC, first_seen DESC LIMIT " + Math.max(1, limit), NO_COLS);
            while (c.moveToNext()) {
                Row r = new Row();
                r.conv = c.isNull(0) ? "" : c.getString(0);
                String t = titles.get(r.conv);
                r.convTitle = t == null ? "" : t;
                r.sender = c.isNull(1) ? "" : c.getString(1);
                r.createdAt = c.getLong(2);
                r.contentType = c.isNull(3) ? "" : c.getString(3);
                r.text = c.isNull(4) ? "" : c.getString(4);
                r.deleted = c.getInt(5) == 1;
                r.orderKey = c.getLong(6);
                out.add(r);
            }
        } catch (Throwable ignored) {
        } finally {
            if (c != null) try { c.close(); } catch (Throwable ignored) {}
        }
        return out;
    }

    public static void clearAll(Context context) {
        memory.clear();
        restored.clear();
        deleted.clear();
        SQLiteDatabase d = db();
        if (d != null) {
            try {
                d.execSQL("DELETE FROM messages");
            } catch (Throwable ignored) {
            }
        }
    }

    /** Resolves a learned chat title (exact, then contains) to its conversation uuid hex. */
    public static String findConversationHex(String recipient) {
        if (recipient == null) return null;
        String q = recipient.trim().toLowerCase(java.util.Locale.US);
        if (q.isEmpty()) return null;
        db(); // make sure titles are loaded
        String live = latestTitleConv.get(q);
        if (live != null) return live;
        String partial = null;
        for (Map.Entry<String, String> e : titles.entrySet()) {
            String t = e.getValue() == null ? "" : e.getValue().trim().toLowerCase(java.util.Locale.US);
            if (t.isEmpty()) continue;
            if (t.equals(q)) return e.getKey();
            if (partial == null && t.contains(q)) partial = e.getKey();
        }
        return partial;
    }

    public static String[] knownTitles() {
        db();
        ArrayList<String> out = new ArrayList<>();
        for (String t : titles.values()) {
            if (t != null && !t.isEmpty() && !out.contains(t)) out.add(t);
        }
        java.util.Collections.sort(out);
        return out.toArray(new String[0]);
    }

    /** True when the learned conversation is a group chat (used for CC03 refresh target flags). */
    public static boolean isGroupConversation(String conv) {
        if (conv == null) return false;
        db();
        Boolean g = groups.get(conv);
        if (g != null) return g.booleanValue();
        String norm = conv.replace("-", "").toLowerCase(java.util.Locale.US);
        for (Map.Entry<String, Boolean> e : groups.entrySet()) {
            String k = e.getKey() == null ? "" : e.getKey().replace("-", "").toLowerCase(java.util.Locale.US);
            if (k.equals(norm)) return Boolean.TRUE.equals(e.getValue());
        }
        return false;
    }

    /** Short hex label for a uuid hex string. */
    public static String titleForConversationHex(String hex) {
        if (hex == null) return null;
        db();
        String t = titles.get(hex);
        if (t != null) return t;
        // Conversation ids may arrive with dashes; compare normalized hex.
        String norm = hex.replace("-", "").toLowerCase(java.util.Locale.US);
        for (Map.Entry<String, String> e : titles.entrySet()) {
            String k = e.getKey() == null ? "" : e.getKey().replace("-", "").toLowerCase(java.util.Locale.US);
            if (k.equals(norm)) return e.getValue();
        }
        return null;
    }

    public static String shortId(String hex) {
        if (hex == null || hex.isEmpty()) return "?";
        return hex.length() <= 6 ? hex : hex.substring(0, 6);
    }
}

package app.zaxor.extension.messenger;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Runtime helpers for Wave 3 Privacy & Contacts capabilities:
 * - Mark-as-Read button + Hide Add Friend top-bar filtering
 * - Persistent Local Read State (split: Mark-as-read stays on phone vs Mark chats read on open) + Unread Badge
 * - Special Contacts online/typing passive tracker (+ Quiet Mode bypass)
 * - Show Remove Contact menu action & removal worker
 * - Unread & Deleted Message Status Badges (clean-room FacebookGoodies non-root port for 589+ Litho)
 */
@SuppressWarnings("unused")
public final class MessengerPrivacyAndContactsHelpers {
    public static final int ROW_ID_SPECIAL_CONTACT = 0x48550002;
    private static final int MAX_HELD_READS = 32;
    private static final int MAX_SPECIAL_CONTACTS = 50;
    private static final int MAX_SPECIAL_EVENTS = 200;
    private static final long LOCAL_READ_TTL_MS = 30L * 24L * 60L * 60L * 1000L;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-privacy-worker");
        t.setDaemon(true);
        return t;
    });

    // ── Mark as Read Button (Held Read Jobs + Replay Guard) ─────────────────
    private static final ThreadLocal<Boolean> REPLAYING_SEEN = new ThreadLocal<>();
    private static final ConcurrentHashMap<String, String> CHAT_SEEN_METHOD_NAMES = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Method> CHAT_SEEN_METHODS = new ConcurrentHashMap<>();
    private static volatile int heldReadEpoch = 0;
    private static volatile boolean e2eeHeldSeenMarker = false;
    private static final Map<String, HeldRead> HELD_READS = Collections.synchronizedMap(
            new LinkedHashMap<String, HeldRead>(40, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, HeldRead> eldest) {
                    return size() > MAX_HELD_READS;
                }
            }
    );

    private static final class HeldRead {
        final Runnable replayAction;
        final long capturedAt;

        HeldRead(Runnable replayAction) {
            this.replayAction = replayAction;
            this.capturedAt = System.currentTimeMillis();
        }
    }

    // ── Persistent Local Read Marks + Settling DiffUtil Cache ───────────────
    private static final ConcurrentHashMap<String, Long> LOCAL_READ_MARKS = new ConcurrentHashMap<>();
    private static final Map<Object, Long> SETTLING_SUMMARIES = Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile boolean localReadsLoaded = false;

    // ── Special Contacts Passive Tracker ────────────────────────────────────
    private static final int EVENT_STARTED = 0;
    private static final int EVENT_ONLINE = 1;
    private static final int EVENT_OFFLINE = 2;
    private static final int EVENT_TYPING = 3;

    private static final class SpecialEvent {
        final long tsMs;
        final String who;
        final int type;

        SpecialEvent(long tsMs, String who, int type) {
            this.tsMs = tsMs;
            this.who = who;
            this.type = type;
        }
    }

    private static final Set<String> TRACKED_CONTACT_IDS = ConcurrentHashMap.newKeySet();
    private static final ConcurrentHashMap<String, String> TRACKED_NAMES = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Boolean> LAST_ACTIVE_STATE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Long> LAST_TYPING_TS = new ConcurrentHashMap<>();
    private static final List<SpecialEvent> SPECIAL_EVENTS = Collections.synchronizedList(new ArrayList<>());
    private static volatile String lastIncomingCallerName = null;
    private static volatile boolean specialContactsLoaded = false;
    private static volatile Field cachedPresenceUserKeyField;
    private static volatile Field cachedPresenceActiveField;
    private static volatile Class<?> cachedPresenceClass;
    private static volatile Field cachedUserKeyIdField;
    private static volatile Class<?> cachedUserKeyClass;
    private static volatile Class<?> cachedImmutableListClass;
    private static volatile Method cachedImmutableCopyOf;

    // ── Unread & Deleted Message Status Markers (589 Litho) ─────────────────
    private static final ConcurrentHashMap<String, Long> CONFIRMED_WATERMARKS = new ConcurrentHashMap<>();
    private static final class CachedViewMarker {
        final String desc;
        final int heldEpoch;
        final int logSize;
        final int style;

        CachedViewMarker(String desc, int heldEpoch, int logSize, int style) {
            this.desc = desc;
            this.heldEpoch = heldEpoch;
            this.logSize = logSize;
            this.style = style;
        }
    }
    private static final Map<View, CachedViewMarker> VIEW_MARKER_CACHE = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<View, Integer> EXPLICIT_VIEW_MARKER = Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile boolean hasAnyMarkers = false;
    private static final Paint MARKER_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);

    private MessengerPrivacyAndContactsHelpers() {}

    public static void resetCaches() {
        synchronized (LOCAL_READ_MARKS) {
            LOCAL_READ_MARKS.clear();
            localReadsLoaded = false;
        }
        synchronized (TRACKED_CONTACT_IDS) {
            TRACKED_CONTACT_IDS.clear();
            TRACKED_NAMES.clear();
            LAST_ACTIVE_STATE.clear();
            LAST_TYPING_TS.clear();
            specialContactsLoaded = false;
        }
        SPECIAL_EVENTS.clear();
    }

    // ── Mark Read Button & Hide Add Friend Top Bar Seam ─────────────────────

    public static boolean isReplayingManualSeen() {
        return Boolean.TRUE.equals(REPLAYING_SEEN.get());
    }

    public static void registerChatSeenMethod(String classAndMethod) {
        if (classAndMethod == null) return;
        int sep = classAndMethod.indexOf('|');
        if (sep <= 0 || sep >= classAndMethod.length() - 1) return;
        String cls = classAndMethod.substring(0, sep);
        String mName = classAndMethod.substring(sep + 1);
        CHAT_SEEN_METHOD_NAMES.put(cls, mName);
        CHAT_SEEN_METHODS.remove(cls);
    }

    public static void recordHeldChatSeen(final Object fbUserSession, final Object owner, final String threadId) {
        if (threadId == null || threadId.isEmpty()) return;
        recordHeldRead(threadId, () -> replayStandardChatSeen(fbUserSession, owner, threadId));
    }

    public static void recordHeldE2eeMarker() {
        e2eeHeldSeenMarker = true;
        heldReadEpoch++;
    }

    private static void replayStandardChatSeen(Object session, Object owner, String threadId) {
        if (session == null || owner == null || threadId == null) return;
        if (CHAT_SEEN_METHOD_NAMES.isEmpty()) return;
        try {
            String resolvedClsName = null;
            String mName = null;
            for (Class<?> c = owner.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                String cand = CHAT_SEEN_METHOD_NAMES.get(c.getName());
                if (cand != null) {
                    resolvedClsName = c.getName();
                    mName = cand;
                    break;
                }
            }
            if (resolvedClsName == null && CHAT_SEEN_METHOD_NAMES.size() == 1) {
                Map.Entry<String, String> only = CHAT_SEEN_METHOD_NAMES.entrySet().iterator().next();
                resolvedClsName = only.getKey();
                mName = only.getValue();
            }
            if (resolvedClsName == null || mName == null) return;
            Method m = CHAT_SEEN_METHODS.get(resolvedClsName);
            if (m == null) {
                Class<?> cls = owner.getClass();
                if (!cls.getName().equals(resolvedClsName)) {
                    cls = Class.forName(resolvedClsName, false, owner.getClass().getClassLoader());
                }
                for (Method cand : cls.getDeclaredMethods()) {
                    if (cand.getName().equals(mName)
                            && java.lang.reflect.Modifier.isStatic(cand.getModifiers())
                            && cand.getParameterTypes().length == 3) {
                        cand.setAccessible(true);
                        m = cand;
                        break;
                    }
                }
                if (m != null) {
                    CHAT_SEEN_METHODS.put(resolvedClsName, m);
                }
            }
            if (m != null) {
                m.invoke(null, session, owner, threadId);
            }
        } catch (Throwable t) {
            MessengerLogger.w("replayStandardChatSeen failed: " + t.getMessage());
        }
    }

    public static void recordHeldRead(String threadKeyStr, Runnable replay) {
        if (threadKeyStr == null || threadKeyStr.isEmpty() || replay == null) return;
        HELD_READS.put(threadKeyStr, new HeldRead(replay));
        heldReadEpoch++;
        if (MessengerSettings.isActive(MessengerPatchFeature.MARK_CHATS_READ_LOCALLY)) {
            markThreadReadLocally(threadKeyStr, System.currentTimeMillis());
        }
    }

    private static String canonicalThreadId(String key) {
        if (key == null) return "";
        String trimmed = key.trim();
        if (trimmed.isEmpty()) return "";
        int colon = trimmed.indexOf(':');
        if (colon >= 0) {
            int nextColon = trimmed.indexOf(':', colon + 1);
            String seg = nextColon >= 0 ? trimmed.substring(colon + 1, nextColon) : trimmed.substring(colon + 1);
            return seg.trim();
        }
        return trimmed;
    }

    static boolean threadIdTokenMatches(String threadKeyA, String threadKeyB) {
        if (threadKeyA == null || threadKeyB == null || threadKeyA.isEmpty() || threadKeyB.isEmpty()) return false;
        if (threadKeyA.equals(threadKeyB)) return true;
        String idA = canonicalThreadId(threadKeyA);
        String idB = canonicalThreadId(threadKeyB);
        return !idA.isEmpty() && idA.equals(idB);
    }

    public static boolean triggerManualMarkAsRead(String threadKeyStr) {
        if (threadKeyStr == null) return false;
        HeldRead held = HELD_READS.remove(threadKeyStr);
        String resolvedKey = threadKeyStr;
        if (held == null) {
            // Match exact ":"-delimited ThreadKey segment (e.g., "ONE_TO_ONE:12345:67890" vs "12345") or latest active entry
            synchronized (HELD_READS) {
                String matchedKey = null;
                for (String k : HELD_READS.keySet()) {
                    if (threadIdTokenMatches(threadKeyStr, k)) {
                        matchedKey = k;
                        break;
                    }
                }
                if (matchedKey == null && "active".equals(threadKeyStr) && !HELD_READS.isEmpty()) {
                    for (String k : HELD_READS.keySet()) matchedKey = k;
                }
                if (matchedKey != null) {
                    held = HELD_READS.remove(matchedKey);
                    resolvedKey = matchedKey;
                }
            }
        }
        if (held == null) return false;
        heldReadEpoch++;
        REPLAYING_SEEN.set(Boolean.TRUE);
        try {
            held.replayAction.run();
            CONFIRMED_WATERMARKS.put(resolvedKey, System.currentTimeMillis());
            return true;
        } catch (Throwable t) {
            MessengerLogger.w("triggerManualMarkAsRead failed: " + t.getMessage());
            return false;
        } finally {
            REPLAYING_SEEN.remove();
        }
    }

    /**
     * Filters "friendship_status_button" (Add friend) out of chat top-bar button lists (older & newer bars).
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static Object filterTitleBarButtons(Object listObj) {
        if (listObj == null) return null;
        if (!MessengerSettings.isActive(MessengerPatchFeature.HIDE_ADD_FRIEND)) return listObj;
        if (!(listObj instanceof List)) return listObj;
        List src = (List) listObj;
        boolean changed = false;
        List filtered = new ArrayList(src.size());
        for (Object item : src) {
            if (hasTagDeep(item, "friendship_status_button", 0)) {
                changed = true;
                continue;
            }
            filtered.add(item);
        }
        if (!changed) return listObj;
        return toImmutableListIfNeeded(listObj, filtered);
    }

    public static void blankAddFriendSlots(List<?> list) {
        if (list == null || !MessengerSettings.isActive(MessengerPatchFeature.HIDE_ADD_FRIEND)) return;
        try {
            for (int i = 0; i < list.size(); i++) {
                if (hasTagDeep(list.get(i), "friendship_status_button", 0)) {
                    @SuppressWarnings("unchecked")
                    List<Object> raw = (List<Object>) list;
                    raw.set(i, null);
                }
            }
        } catch (Throwable ignored) {}
    }

    static boolean hasTagDeep(Object obj, String targetTag, int depth) {
        if (obj == null || depth > 3) return false;
        if (targetTag.equals(obj)) return true;
        Class<?> cls = obj.getClass();
        String clsName = cls.getName();
        if (clsName.startsWith("java.") || clsName.startsWith("android.")) return false;
        for (Field f : cls.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
            try {
                f.setAccessible(true);
                Object v = f.get(obj);
                if (v instanceof String && targetTag.equals(v)) return true;
                if (v != null && depth < 3 && !v.getClass().isPrimitive() && !(v instanceof String)
                        && !(v instanceof Number) && !(v instanceof Boolean)) {
                    if (hasTagDeep(v, targetTag, depth + 1)) return true;
                }
            } catch (Throwable ignored) {}
        }
        return false;
    }

    // ── Persistent Local Read State (Split) & Unread Badge ──────────────────

    private static void ensureLocalReadsLoaded() {
        if (localReadsLoaded) return;
        synchronized (LOCAL_READ_MARKS) {
            if (localReadsLoaded) return;
            try {
                String raw = MessengerSettings.getString(MessengerSettings.KEY_LOCAL_READ_MAP, "");
                if (raw != null && !raw.isEmpty()) {
                    JSONObject obj = new JSONObject(raw);
                    long now = System.currentTimeMillis();
                    Iterator<String> it = obj.keys();
                    while (it.hasNext()) {
                        String k = it.next();
                        long ts = obj.optLong(k, 0L);
                        if (ts > 0 && now - ts < LOCAL_READ_TTL_MS) {
                            LOCAL_READ_MARKS.put(k, ts);
                        }
                    }
                }
            } catch (Throwable ignored) {}
            localReadsLoaded = true;
        }
    }

    private static void persistLocalReadsAsync() {
        final Map<String, Long> snap = new LinkedHashMap<>(LOCAL_READ_MARKS);
        WORKER.execute(() -> {
            try {
                JSONObject obj = new JSONObject();
                for (Map.Entry<String, Long> e : snap.entrySet()) {
                    obj.put(e.getKey(), e.getValue());
                }
                MessengerSettings.putString(MessengerSettings.KEY_LOCAL_READ_MAP, obj.toString());
            } catch (Throwable ignored) {}
        });
    }

    public static void markThreadReadLocally(String threadKeyStr, long timestampMs) {
        if (threadKeyStr == null || threadKeyStr.isEmpty()) return;
        ensureLocalReadsLoaded();
        long ts = timestampMs > 0 ? timestampMs : System.currentTimeMillis();
        if (LOCAL_READ_MARKS.size() >= 256 && !LOCAL_READ_MARKS.containsKey(threadKeyStr)) {
            Iterator<String> it = LOCAL_READ_MARKS.keySet().iterator();
            if (it.hasNext()) {
                it.next();
                it.remove();
            }
        }
        LOCAL_READ_MARKS.put(threadKeyStr, ts);
        persistLocalReadsAsync();
    }

    public static void clearLocalReadMark(String threadKeyStr) {
        if (threadKeyStr == null) return;
        ensureLocalReadsLoaded();
        if (LOCAL_READ_MARKS.remove(threadKeyStr) != null) {
            persistLocalReadsAsync();
        }
    }

    public static boolean isMarkedReadLocally(String threadKeyStr, long latestMessageTs) {
        boolean stayLocal = MessengerSettings.isActive(MessengerPatchFeature.LOCAL_READ_STATE);
        boolean openLocal = MessengerSettings.isActive(MessengerPatchFeature.MARK_CHATS_READ_LOCALLY);
        if (!stayLocal && !openLocal) return false;
        if (threadKeyStr == null) return false;
        ensureLocalReadsLoaded();
        Long marked = LOCAL_READ_MARKS.get(threadKeyStr);
        if (marked == null) return false;
        if (latestMessageTs > 0 && latestMessageTs > marked) {
            LOCAL_READ_MARKS.remove(threadKeyStr);
            persistLocalReadsAsync();
            return false;
        }
        return true;
    }

    public static boolean isAnyLocalReadFeatureActive() {
        return MessengerSettings.isActive(MessengerPatchFeature.LOCAL_READ_STATE)
                || MessengerSettings.isActive(MessengerPatchFeature.MARK_CHATS_READ_LOCALLY);
    }

    public static int getLocalReadHeldCount() {
        if (!isAnyLocalReadFeatureActive()) return 0;
        ensureLocalReadsLoaded();
        return LOCAL_READ_MARKS.size();
    }

    public static void markSummarySettling(Object threadSummary) {
        if (threadSummary != null) {
            SETTLING_SUMMARIES.put(threadSummary, System.currentTimeMillis() + 5000L);
        }
    }

    // ── Special Contacts Tracker ────────────────────────────────────────────

    private static void ensureSpecialContactsLoaded() {
        if (specialContactsLoaded) return;
        synchronized (TRACKED_CONTACT_IDS) {
            if (specialContactsLoaded) return;
            try {
                String raw = MessengerSettings.getString(MessengerSettings.KEY_SPECIAL_CONTACT_IDS, "");
                if (raw != null && !raw.isEmpty()) {
                    JSONObject obj = new JSONObject(raw);
                    Iterator<String> it = obj.keys();
                    while (it.hasNext()) {
                        String id = it.next();
                        String name = obj.optString(id, id);
                        TRACKED_CONTACT_IDS.add(id);
                        TRACKED_NAMES.put(id, name);
                    }
                }
            } catch (Throwable ignored) {}
            specialContactsLoaded = true;
        }
    }

    private static void persistSpecialContacts() {
        try {
            JSONObject obj = new JSONObject();
            for (String id : TRACKED_CONTACT_IDS) {
                String name = TRACKED_NAMES.get(id);
                obj.put(id, name != null ? name : id);
            }
            MessengerSettings.putString(MessengerSettings.KEY_SPECIAL_CONTACT_IDS, obj.toString());
        } catch (Throwable ignored) {}
    }

    public static boolean toggleSpecialContact(String id, String displayName) {
        if (id == null || id.isEmpty()) return false;
        ensureSpecialContactsLoaded();
        if (TRACKED_CONTACT_IDS.contains(id)) {
            TRACKED_CONTACT_IDS.remove(id);
            TRACKED_NAMES.remove(id);
            persistSpecialContacts();
            return false;
        }
        if (TRACKED_CONTACT_IDS.size() >= MAX_SPECIAL_CONTACTS) return false;
        TRACKED_CONTACT_IDS.add(id);
        TRACKED_NAMES.put(id, displayName != null && !displayName.isEmpty() ? displayName : id);
        persistSpecialContacts();
        recordSpecialEvent(displayName != null ? displayName : id, EVENT_STARTED);
        return true;
    }

    public static boolean isSpecialContactId(String id) {
        if (id == null || !MessengerSettings.isActive(MessengerPatchFeature.SPECIAL_CONTACTS)) return false;
        ensureSpecialContactsLoaded();
        return TRACKED_CONTACT_IDS.contains(id);
    }

    public static boolean isSpecialContactName(String name) {
        if (name == null || !MessengerSettings.isActive(MessengerPatchFeature.SPECIAL_CONTACTS)) return false;
        ensureSpecialContactsLoaded();
        for (String v : TRACKED_NAMES.values()) {
            if (v != null && v.equalsIgnoreCase(name.trim())) return true;
        }
        return false;
    }

    public static void recordIncomingCallerName(String name) {
        lastIncomingCallerName = name;
    }

    public static boolean isLastIncomingCallerSpecial() {
        return isSpecialContactName(lastIncomingCallerName);
    }

    public static void onPresenceItemCreated(Object presenceItem) {
        if (presenceItem == null || !MessengerSettings.isActive(MessengerPatchFeature.SPECIAL_CONTACTS)) return;
        ensureSpecialContactsLoaded();
        if (TRACKED_CONTACT_IDS.isEmpty()) return;
        try {
            Class<?> cls = presenceItem.getClass();
            if (cachedPresenceClass != cls) {
                Field ukF = null;
                Field actF = null;
                for (Field f : cls.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                    if (ukF == null && f.getType().getName().endsWith("UserKey")) {
                        f.setAccessible(true);
                        ukF = f;
                    } else if (actF == null && f.getType() == boolean.class) {
                        f.setAccessible(true);
                        actF = f;
                    }
                }
                cachedPresenceUserKeyField = ukF;
                cachedPresenceActiveField = actF;
                cachedPresenceClass = cls;
            }
            Field ukF = cachedPresenceUserKeyField;
            if (ukF == null) return;
            Object ukObj = ukF.get(presenceItem);
            if (ukObj == null) return;
            Class<?> ukCls = ukObj.getClass();
            if (cachedUserKeyClass != ukCls) {
                Field idF = null;
                for (Field uf : ukCls.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(uf.getModifiers())) continue;
                    if (uf.getType() == String.class) {
                        uf.setAccessible(true);
                        idF = uf;
                        break;
                    }
                }
                cachedUserKeyIdField = idF;
                cachedUserKeyClass = ukCls;
            }
            String userId = cachedUserKeyIdField != null ? (String) cachedUserKeyIdField.get(ukObj) : null;
            if (userId == null || userId.isEmpty() || !TRACKED_CONTACT_IDS.contains(userId)) return;
            boolean active = cachedPresenceActiveField != null && cachedPresenceActiveField.getBoolean(presenceItem);
            Boolean prev = LAST_ACTIVE_STATE.put(userId, active);
            if (prev == null || prev != active) {
                String name = TRACKED_NAMES.get(userId);
                recordSpecialEvent(name != null ? name : userId, active ? EVENT_ONLINE : EVENT_OFFLINE);
            }
        } catch (Throwable ignored) {}
    }

    public static void onTypingBroadcast(Intent intent) {
        if (intent == null || !MessengerSettings.isActive(MessengerPatchFeature.SPECIAL_CONTACTS)) return;
        ensureSpecialContactsLoaded();
        if (TRACKED_CONTACT_IDS.isEmpty()) return;
        try {
            Bundle extras = intent.getExtras();
            if (extras == null) return;
            int state = extras.getInt("extra_new_state", -1);
            if (state != 1 && state != 2 && state != 5 && state != 6 && state != 11 && state != 12) return;
            Object uk = extras.get("extra_user_key");
            if (uk == null) return;
            String uid = uk.toString().trim();
            for (String tracked : TRACKED_CONTACT_IDS) {
                if (uid.equals(tracked) || uid.endsWith(":" + tracked)) {
                    long now = System.currentTimeMillis();
                    Long last = LAST_TYPING_TS.get(tracked);
                    if (last == null || now - last > 30_000L) {
                        LAST_TYPING_TS.put(tracked, now);
                        String name = TRACKED_NAMES.get(tracked);
                        recordSpecialEvent(name != null ? name : tracked, EVENT_TYPING);
                    }
                    break;
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void recordSpecialEvent(String who, int type) {
        synchronized (SPECIAL_EVENTS) {
            SPECIAL_EVENTS.add(0, new SpecialEvent(System.currentTimeMillis(), who, type));
            while (SPECIAL_EVENTS.size() > MAX_SPECIAL_EVENTS) {
                SPECIAL_EVENTS.remove(SPECIAL_EVENTS.size() - 1);
            }
        }
    }

    public static Map<String, String> snapshotSpecialContacts() {
        ensureSpecialContactsLoaded();
        return new LinkedHashMap<>(TRACKED_NAMES);
    }

    public static List<String> snapshotSpecialEvents() {
        List<SpecialEvent> copy;
        synchronized (SPECIAL_EVENTS) {
            copy = new ArrayList<>(SPECIAL_EVENTS);
        }
        SimpleDateFormat fmt = new SimpleDateFormat("HH:mm:ss dd/MM", Locale.US);
        List<String> out = new ArrayList<>(copy.size());
        for (SpecialEvent ev : copy) {
            String status;
            switch (ev.type) {
                case EVENT_ONLINE:
                    status = MessengerI18n.t("Vừa trực tuyến", "Came online");
                    break;
                case EVENT_OFFLINE:
                    status = MessengerI18n.t("Vừa ngoại tuyến", "Went offline");
                    break;
                case EVENT_TYPING:
                    status = MessengerI18n.t("Đang gõ tin nhắn", "Typing");
                    break;
                default:
                    status = MessengerI18n.t("Bắt đầu theo dõi", "Started tracking");
                    break;
            }
            out.add("[" + fmt.format(new Date(ev.tsMs)) + "] " + ev.who + " — " + status);
        }
        return out;
    }

    public static void clearSpecialEvents() {
        synchronized (SPECIAL_EVENTS) {
            SPECIAL_EVENTS.clear();
        }
    }

    // ── Unread & Deleted Message Status Badges (589 Litho Clean-Room Port) ──

    public static void onConfirmedReadWatermark(String threadKey, long watermarkMs) {
        if (threadKey == null || watermarkMs <= 0) return;
        CONFIRMED_WATERMARKS.compute(threadKey, (k, prev) -> prev == null ? watermarkMs : Math.max(prev, watermarkMs));
        heldReadEpoch++;
    }

    public static int computeMessageMarkerStyle(String threadKey, boolean incoming, long msgTimeMs, boolean deleted) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.SEEN_MESSAGE_BORDERS)) return 0;
        int style = 0;
        if (incoming && MessengerSettings.isActive(MessengerPatchFeature.HIDE_READ_RECEIPTS)) {
            long confirmed = threadKey != null ? CONFIRMED_WATERMARKS.getOrDefault(threadKey, 0L) : 0L;
            if (msgTimeMs > confirmed) {
                style |= 1; // Unread (Seen held back)
            }
        }
        if (deleted) {
            style |= 2; // Deleted / Tombstone
        }
        return style;
    }

    public static void bindViewMarkerStyle(View view, int style) {
        if (view == null) return;
        if (style == 0) {
            EXPLICIT_VIEW_MARKER.remove(view);
            VIEW_MARKER_CACHE.remove(view);
            hasAnyMarkers = !EXPLICIT_VIEW_MARKER.isEmpty();
        } else {
            EXPLICIT_VIEW_MARKER.put(view, style);
            hasAnyMarkers = true;
            view.invalidate();
        }
    }

    public static void onComponentHostDispatchDraw(View host, Canvas canvas) {
        if (host == null || canvas == null) return;
        if (!MessengerSettings.isActive(MessengerPatchFeature.SEEN_MESSAGE_BORDERS)) return;
        Integer explicit = EXPLICIT_VIEW_MARKER.get(host);
        int style;
        if (explicit != null) {
            style = explicit;
        } else {
            CharSequence descCs = host.getContentDescription();
            String descStr = (descCs != null && descCs.length() > 0) ? descCs.toString() : "";
            int epoch = heldReadEpoch;
            int logSz = MessengerMessageLog.size();
            CachedViewMarker cached = VIEW_MARKER_CACHE.get(host);
            if (cached != null && cached.heldEpoch == epoch && cached.logSize == logSz && cached.desc.equals(descStr)) {
                style = cached.style;
            } else {
                int autoStyle = 0;
                boolean checkHeld = MessengerSettings.isActive(MessengerPatchFeature.HIDE_READ_RECEIPTS)
                        && (!HELD_READS.isEmpty() || e2eeHeldSeenMarker);
                boolean checkUnsent = logSz > 0;
                if ((checkHeld || checkUnsent) && !descStr.isEmpty()) {
                    String lower = descStr.toLowerCase(Locale.ROOT);
                    if (checkUnsent && (lower.contains("unsent a message") || lower.contains("đã thu hồi"))) {
                        autoStyle |= 2;
                    }
                    if (checkHeld && host.getWidth() > 0 && host.getHeight() > 0 && host.getHeight() < 420
                            && (lower.contains("sent") || lower.contains("đã gửi"))) {
                        autoStyle |= 1;
                    }
                }
                VIEW_MARKER_CACHE.put(host, new CachedViewMarker(descStr, epoch, logSz, autoStyle));
                if (autoStyle != 0) hasAnyMarkers = true;
                style = autoStyle;
            }
        }
        if (style == 0) return;
        try {
            float d = host.getResources().getDisplayMetrics().density;
            float r = 5f * d;
            float cx = host.getWidth() - 12f * d;
            float cy = host.getHeight() * 0.5f;
            MARKER_PAINT.setStyle(Paint.Style.STROKE);
            MARKER_PAINT.setStrokeWidth(1.6f * d);
            if ((style & 1) != 0) {
                MARKER_PAINT.setColor(0xFF38BDF8); // Sky blue: Seen held back
                canvas.drawCircle(cx, cy, r, MARKER_PAINT);
                canvas.drawLine(cx - r * 0.7f, cy + r * 0.7f, cx + r * 0.7f, cy - r * 0.7f, MARKER_PAINT);
            }
            if ((style & 2) != 0) {
                float ox = (style & 1) != 0 ? cx - 14f * d : cx;
                MARKER_PAINT.setColor(0xFFFB923C); // Amber: Deleted / Unsent
                canvas.drawCircle(ox, cy, r, MARKER_PAINT);
                canvas.drawLine(ox - r * 0.55f, cy - r * 0.55f, ox + r * 0.55f, cy + r * 0.55f, MARKER_PAINT);
                canvas.drawLine(ox - r * 0.55f, cy + r * 0.55f, ox + r * 0.55f, cy - r * 0.55f, MARKER_PAINT);
            }
        } catch (Throwable ignored) {}
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    static Object toImmutableListIfNeeded(Object original, List replacement) {
        if (original == null) return replacement;
        boolean origIsImmutable = original.getClass().getName().contains("ImmutableList");
        try {
            Class<?> imm = cachedImmutableListClass;
            Method copyOf = cachedImmutableCopyOf;
            if (imm == null || copyOf == null) {
                ClassLoader cl = original.getClass().getClassLoader();
                imm = Class.forName("com.google.common.collect.ImmutableList", false,
                        cl != null ? cl : MessengerPrivacyAndContactsHelpers.class.getClassLoader());
                try {
                    copyOf = imm.getMethod("copyOf", java.util.Collection.class);
                } catch (NoSuchMethodException e) {
                    copyOf = imm.getMethod("copyOf", Iterable.class);
                }
                cachedImmutableListClass = imm;
                cachedImmutableCopyOf = copyOf;
            }
            if (imm.isInstance(original)) {
                List cleaned = new ArrayList(replacement.size());
                for (Object item : replacement) {
                    if (item != null) cleaned.add(item);
                }
                Object res = copyOf.invoke(null, cleaned);
                return res != null ? res : original;
            }
        } catch (Throwable ignored) {
            if (origIsImmutable) return original;
        }
        return origIsImmutable ? original : replacement;
    }

    static void clearTestState() {
        HELD_READS.clear();
        LOCAL_READ_MARKS.clear();
        SETTLING_SUMMARIES.clear();
        TRACKED_CONTACT_IDS.clear();
        TRACKED_NAMES.clear();
        LAST_ACTIVE_STATE.clear();
        LAST_TYPING_TS.clear();
        SPECIAL_EVENTS.clear();
        CONFIRMED_WATERMARKS.clear();
        VIEW_MARKER_CACHE.clear();
        EXPLICIT_VIEW_MARKER.clear();
        CHAT_SEEN_METHOD_NAMES.clear();
        CHAT_SEEN_METHODS.clear();
        heldReadEpoch = 0;
        e2eeHeldSeenMarker = false;
        hasAnyMarkers = false;
        localReadsLoaded = false;
        specialContactsLoaded = false;
        lastIncomingCallerName = null;
    }
}

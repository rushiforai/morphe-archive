/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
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

    // ── SDK ThreadId -> ThreadKey mapping (ModularSync MarkReadProcessor) ───
    private static final int MAX_SDK_THREAD_MAP = 512;
    private static final ConcurrentHashMap<String, String> SDK_ID_TO_THREAD_KEY = new ConcurrentHashMap<>();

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
        MessengerPrivacySafetyHelpers.resetLocalReadCaches();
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

    /**
     * Unified read-receipt gate for standard chat seen broadcasts (e.g. {@code broadcastSeenOnIdle}).
     * Receives the real {@code ThreadKey} (not {@code messageId}) so held Seen replay and automatic
     * local read marks share the exact same canonical key as {@code ThreadSummary.threadKey}.
     *
     * @return {@code true} if the remote Seen broadcast was suppressed; {@code false} to proceed normally.
     */
    public static boolean onChatSeenBroadcast(
            final Object fbUserSession, final Object threadKey, final Object owner, final String messageId) {
        if (isReplayingManualSeen()) return false;
        if (!MessengerRuntime.shouldHideReadReceipts()) return false;
        String resolvedKey = resolveThreadKeyFromSeenArgs(threadKey, owner, messageId);
        if (!resolvedKey.isEmpty()) {
            recordHeldRead(resolvedKey, () -> replayStandardChatSeen(fbUserSession, owner, messageId));
        }
        return true;
    }

    private static String resolveThreadKeyFromSeenArgs(Object threadKey, Object owner, String fallbackId) {
        if (threadKey != null) {
            String s = String.valueOf(threadKey).trim();
            if (!s.isEmpty() && !"null".equals(s)) return s;
        }
        if (owner != null) {
            try {
                for (Class<?> c = owner.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                    for (Field f : c.getDeclaredFields()) {
                        if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())
                                && f.getType().getName().endsWith("ThreadKey")) {
                            f.setAccessible(true);
                            Object v = f.get(owner);
                            if (v != null) {
                                String s = String.valueOf(v).trim();
                                if (!s.isEmpty() && !"null".equals(s)) return s;
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        return fallbackId != null ? fallbackId.trim() : "";
    }

    public static void recordHeldChatSeen(final Object fbUserSession, final Object owner, final String threadId) {
        String key = resolveThreadKeyFromSeenArgs(null, owner, threadId);
        if (key.isEmpty()) return;
        recordHeldRead(key, () -> replayStandardChatSeen(fbUserSession, owner, threadId));
    }

    public static void registerSdkThreadMapping(Object threadKey, String sdkThreadId) {
        if (threadKey == null || sdkThreadId == null || sdkThreadId.isEmpty()) return;
        String tk = String.valueOf(threadKey).trim();
        if (tk.isEmpty() || "null".equals(tk)) return;
        if (SDK_ID_TO_THREAD_KEY.size() >= MAX_SDK_THREAD_MAP && !SDK_ID_TO_THREAD_KEY.containsKey(sdkThreadId)) {
            SDK_ID_TO_THREAD_KEY.clear();
        }
        SDK_ID_TO_THREAD_KEY.put(sdkThreadId, tk);
    }

    /**
     * Guards ModularSync's {@code MarkReadProcessor} call into {@code markAsReadThreadWithThreadIdentifier}.
     * When Hide Read Receipts is active, invokes the Kotlin {@code Function0} success callback so
     * ModularSync completes cleanly without stalling or transmitting a remote Seen receipt.
     */
    public static boolean shouldSuppressModularMarkRead(Long readTime, String sdkThreadId, Object onSuccessFn0) {
        if (isReplayingManualSeen()) return false;
        if (!MessengerRuntime.shouldHideReadReceipts()) return false;
        recordHeldE2eeMarker();
        String mappedKey = (sdkThreadId != null) ? SDK_ID_TO_THREAD_KEY.get(sdkThreadId) : null;
        if (mappedKey != null && !mappedKey.isEmpty()) {
            MessengerPrivacySafetyHelpers.onReadReceiptSuppressed(mappedKey);
        }
        if (onSuccessFn0 != null) {
            try {
                Method inv = onSuccessFn0.getClass().getMethod("invoke");
                inv.setAccessible(true);
                inv.invoke(onSuccessFn0);
            } catch (Throwable ignored) {}
        }
        return true;
    }

    public static boolean hasHeldReadForThread(String threadKeyStr) {
        if (threadKeyStr == null || threadKeyStr.isEmpty()) return false;
        if (HELD_READS.containsKey(threadKeyStr)) return true;
        synchronized (HELD_READS) {
            for (String k : HELD_READS.keySet()) {
                if (threadIdTokenMatches(threadKeyStr, k)) return true;
            }
        }
        return false;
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
                    cls = app.zaxor.aurora.AuroraReflectCache.findClass(owner.getClass().getClassLoader(), resolvedClsName);
                    if (cls == null) return;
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
        MessengerPrivacySafetyHelpers.onReadReceiptSuppressed(threadKeyStr);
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
            MessengerPrivacySafetyHelpers.clearThreadLocallyRead(resolvedKey);
            return true;
        } catch (Throwable t) {
            MessengerLogger.w("triggerManualMarkAsRead failed: " + t.getMessage());
            return false;
        } finally {
            REPLAYING_SEEN.remove();
        }
    }

    /** Shared title-bar button list seam: filters compose/new-message button when X0R Hide New Message Button is active. */
    public static Object filterTitleBarButtons(Object listObj) {
        if (!(listObj instanceof List<?>)) return listObj;
        if (!MessengerSettings.isActive(MessengerPatchFeature.X0R_HIDE_NEW_MESSAGE_BUTTON)) {
            return listObj;
        }
        try {
            List<?> orig = (List<?>) listObj;
            List<Object> kept = new ArrayList<>(orig.size());
            boolean removed = false;
            for (Object item : orig) {
                if (hasTagDeep(item, "compose", 0) || hasTagDeep(item, "new_message", 0)
                        || (item != null && item.toString().toLowerCase(Locale.US).contains("compose"))) {
                    removed = true;
                    continue;
                }
                kept.add(item);
            }
            return removed ? MessengerPrivacySafetyHelpers.copyPreservingImmutableList(listObj, kept) : listObj;
        } catch (Throwable ignored) {
            return listObj;
        }
    }

    public static void blankAddFriendSlots(List<?> list) {}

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

    // ── Persistent Local Read State Delegation (Unified in MessengerPrivacySafetyHelpers) ──

    public static void markThreadReadLocally(String threadKeyStr, long timestampMs) {
        MessengerPrivacySafetyHelpers.markThreadLocallyRead(threadKeyStr, timestampMs);
    }

    public static void clearLocalReadMark(String threadKeyStr) {
        MessengerPrivacySafetyHelpers.clearThreadLocallyRead(threadKeyStr);
    }

    public static boolean isMarkedReadLocally(String threadKeyStr, long latestMessageTs) {
        return MessengerPrivacySafetyHelpers.isMarkedReadLocally(threadKeyStr, latestMessageTs);
    }

    public static boolean isAnyLocalReadFeatureActive() {
        return MessengerPrivacySafetyHelpers.isLocalReadActive();
    }

    public static int getLocalReadHeldCount() {
        return MessengerPrivacySafetyHelpers.getLocalReadHeldCount();
    }

    public static void markSummarySettling(Object threadSummary) {
        MessengerPrivacySafetyHelpers.markSummarySettling(threadSummary);
    }

    public static void onConfirmedReadWatermark(String threadKey, long watermarkMs) {
        if (threadKey == null || watermarkMs <= 0) return;
        CONFIRMED_WATERMARKS.compute(threadKey, (k, prev) -> prev == null ? watermarkMs : Math.max(prev, watermarkMs));
        heldReadEpoch++;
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
                imm = app.zaxor.aurora.AuroraReflectCache.findClass(
                        cl != null ? cl : MessengerPrivacyAndContactsHelpers.class.getClassLoader(),
                        "com.google.common.collect.ImmutableList");
                if (imm == null) return replacement;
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
        SDK_ID_TO_THREAD_KEY.clear();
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
        specialContactsLoaded = false;
        lastIncomingCallerName = null;
    }
}

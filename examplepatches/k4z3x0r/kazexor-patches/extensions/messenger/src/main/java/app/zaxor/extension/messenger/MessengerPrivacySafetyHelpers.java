package app.zaxor.extension.messenger;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.RemoteInput;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.service.notification.StatusBarNotification;
import android.view.View;
import android.widget.Toast;

import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Runtime helpers for Passkey Login Bypass, Nearby Scans Blocker, Keep Chat Pop-Ups,
 * Recovery Code Row, Restricted Chat Notifications, Quiet Incoming Calls, Blocked List Pictures,
 * Block Meta AI Chats, Hidden Keyword Messages, Confirm Before Strangers, Hide/Confirm Call Buttons,
 * Local Read State, and E2EE-compatible RemoteInput Auto Reply.
 */
@SuppressWarnings("unused")
public final class MessengerPrivacySafetyHelpers {
    private static final String QUIET_CALL_GROUP = "zaxor_quiet_call";
    private static final String AUTO_REPLY_MARKER = "\u2063";
    private static final int MAX_HIDDEN_IDS = 128;
    private static final long STRANGER_CONFIRM_WINDOW_MS = 5_000L;
    private static final long LOCAL_READ_TTL_MS = 30L * 24L * 60L * 60L * 1000L;
    private static final int MAX_LOCAL_READ_ENTRIES = 512;
    private static final long SETTLING_DURATION_MS = 5_000L;
    private static final int ASKED_LATELY_LIMIT = 4;
    private static final long INBOX_REFRESH_DEBOUNCE_MS = 80L;
    private static final long BADGE_RECOUNT_DEBOUNCE_MS = 200L;

    private static final class AskedEntry {
        final WeakReference<Object> summaryRef;
        final boolean answer;

        AskedEntry(Object summary, boolean answer) {
            this.summaryRef = new WeakReference<>(summary);
            this.answer = answer;
        }
    }

    private static final class SettlingEntry {
        final WeakReference<Object> summaryRef;
        final boolean answer;
        final long expiresAtMs;

        SettlingEntry(Object summary, boolean answer, long expiresAtMs) {
            this.summaryRef = new WeakReference<>(summary);
            this.answer = answer;
            this.expiresAtMs = expiresAtMs;
        }
    }

    private static final class HiddenTermsCache {
        final String csv;
        final List<String> terms;

        HiddenTermsCache(String csv, List<String> terms) {
            this.csv = csv;
            this.terms = terms;
        }
    }

    private static volatile Object cachedInboxFolderEnum;
    private static volatile HiddenTermsCache cachedHidden = new HiddenTermsCache("", Collections.emptyList());
    private static volatile Class<?> cachedImmutableListClass;
    private static volatile Method cachedImmutableListCopyOf;
    private static volatile Object cachedKotlinUnit;

    private static final Map<String, Boolean> HIDDEN_MESSAGE_IDS = Collections.synchronizedMap(
            new LinkedHashMap<String, Boolean>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                    return size() > MAX_HIDDEN_IDS;
                }
            }
    );

    private static final ConcurrentHashMap<String, Long> STRANGER_HOLD_MAP = new ConcurrentHashMap<>();
    private static final Object LOCAL_READ_LOAD_LOCK = new Object();
    private static final ConcurrentHashMap<String, Long> LOCAL_READ_TIMESTAMPS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Long> HELD_UNREAD_BADGE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Long> LAST_OBSERVED_NEWEST_MS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Boolean> LAST_STOCK_UNREAD = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Deque<AskedEntry>> ASKED_LATELY = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Integer, List<SettlingEntry>> SETTLING_ANSWERS =
            new ConcurrentHashMap<>();
    private static volatile boolean localReadStateLoaded = false;
    private static volatile String lastOpenedChatThreadKey = "";
    private static volatile String[] summaryTimestampFieldNames;
    private static volatile Class<?> cachedSummaryTsClass;
    private static volatile Field cachedSummaryTsA;
    private static volatile Field cachedSummaryTsM;
    private static volatile Field cachedSummaryTsD;

    // Live inbox refresh registry (MSYS ThreadListItemSupplierImplementation & ModularSync InboxLoaderCoordinator)
    private static final List<WeakReference<Object>> INBOX_SUPPLIERS =
            Collections.synchronizedList(new ArrayList<>());
    private static final Map<Object, Set<String>> INBOX_COORDINATORS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile String inboxRefreshMethodMeta = "";
    private static volatile String coordinatorNotifyMethodMeta = "";
    private static volatile Method cachedInboxRefreshMethod;
    private static volatile Method cachedCoordinatorNotifyMethod;
    private static final AtomicBoolean INBOX_REFRESH_SCHEDULED = new AtomicBoolean(false);

    // Persistent unread badge calculator recount state
    private static volatile WeakReference<Object> lastBadgeCalculatorRef;
    private static volatile Method cachedBadgeUpdateMethod;
    private static volatile String lastBadgeTrigger;
    private static volatile String lastBadgeSource;
    private static volatile int lastBadgeGroup;
    private static volatile int lastBadgeStockTotal = -1;
    private static volatile int lastBadgeOpen;
    private static volatile int lastBadgeE2ee;
    private static volatile int lastBadgeExtra;
    private static volatile boolean hasBadgeSnapshot = false;
    private static final ThreadLocal<Boolean> RECOUNTING_BADGE = new ThreadLocal<>();
    private static volatile ScheduledFuture<?> pendingBadgeRecount;

    private static final ConcurrentHashMap<String, Long> AUTO_REPLY_COOLDOWNS = new ConcurrentHashMap<>();
    private static final Set<String> AUTO_REPLY_IN_FLIGHT = ConcurrentHashMap.newKeySet();
    private static final List<Long> AUTO_REPLY_BURST_STAMPS = new ArrayList<>();

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final ExecutorService AUTO_REPLY_EXEC = createAutoReplyExecutor();
    private static final ExecutorService LOCAL_READ_IO_EXEC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "ZaxorMessenger-LocalReadIO");
        t.setDaemon(true);
        return t;
    });
    private static final ScheduledExecutorService BADGE_RECOUNT_SCHED = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "ZaxorMessenger-BadgeRecount");
        t.setDaemon(true);
        return t;
    });

    private static ExecutorService createAutoReplyExecutor() {
        ThreadPoolExecutor exec = new ThreadPoolExecutor(
                1, 2, 15L, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(16),
                r -> {
                    Thread t = new Thread(r, "ZaxorMessenger-AutoReply");
                    t.setDaemon(true);
                    return t;
                },
                new ThreadPoolExecutor.AbortPolicy()
        );
        exec.allowCoreThreadTimeOut(true);
        return exec;
    }

    private MessengerPrivacySafetyHelpers() {}

    // ── Skip Passkey Sign-In ────────────────────────────────────────────────

    public static boolean shouldSkipPasskeyLogin() {
        return MessengerSettings.isActive(MessengerPatchFeature.SKIP_PASSKEY_LOGIN);
    }

    // ── Stop Nearby Wi-Fi / BT / Location Scans ─────────────────────────────

    public static boolean shouldStopNearbyScans() {
        return MessengerSettings.isActive(MessengerPatchFeature.STOP_NEARBY_SCANS);
    }

    public static String filterWifiSsid(String stock) {
        if (MessengerSettings.isActive(MessengerPatchFeature.STOP_NEARBY_SCANS)) {
            return "<unknown ssid>";
        }
        return stock;
    }

    public static String filterWifiBssid(String stock) {
        if (MessengerSettings.isActive(MessengerPatchFeature.STOP_NEARBY_SCANS)) {
            return "02:00:00:00:00:00";
        }
        return stock;
    }

    // ── Keep Chat Pop-Ups (Prevent NotificationChannel Demotion) ────────────

    public static boolean shouldKeepChatsChannel(NotificationChannel channel, int wantedImportance) {
        if (channel == null || !MessengerSettings.isActive(MessengerPatchFeature.KEEP_CHAT_POPUPS)) {
            return false;
        }
        try {
            String id = channel.getId();
            if (id != null && id.startsWith("messenger_orca_050_messaging")
                    && wantedImportance < channel.getImportance()) {
                MessengerLogger.i("Blocked chat channel demotion: " + id + " (" + channel.getImportance() + " -> " + wantedImportance + ")");
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static boolean shouldRaiseChatsChannel(NotificationChannel channel) {
        if (channel == null || !MessengerSettings.isActive(MessengerPatchFeature.KEEP_CHAT_POPUPS)) {
            return false;
        }
        try {
            if (Build.VERSION.SDK_INT >= 29 && channel.hasUserSetImportance()) {
                return false;
            }
            if ("chat_heads".equals(MessengerSettings.getBubblesMode())
                    && MessengerSettings.isActive(MessengerPatchFeature.ENABLE_CHAT_HEADS_SPLIT)) {
                return false;
            }
            return channel.getImportance() < NotificationManager.IMPORTANCE_HIGH;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ── Show 40-Character Recovery Code ─────────────────────────────────────

    public static boolean shouldShowRecoveryCodeRow() {
        return MessengerSettings.isActive(MessengerPatchFeature.SHOW_RECOVERY_CODE);
    }

    // ── Notify for Restricted Chats ─────────────────────────────────────────

    public static Object remapNotificationFolder(Object folderEnum) {
        if (folderEnum == null || !MessengerSettings.isActive(MessengerPatchFeature.NOTIFY_RESTRICTED_CHATS)) {
            return folderEnum;
        }
        try {
            if (folderEnum instanceof Enum<?> && "RESTRICTED".equals(((Enum<?>) folderEnum).name())) {
                Object cached = cachedInboxFolderEnum;
                if (cached != null && cached.getClass() == folderEnum.getClass()) {
                    return cached;
                }
                for (Object c : folderEnum.getClass().getEnumConstants()) {
                    if (c instanceof Enum<?> && "INBOX".equals(((Enum<?>) c).name())) {
                        cachedInboxFolderEnum = c;
                        return c;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return folderEnum;
    }

    // ── Quiet Incoming Calls ────────────────────────────────────────────────

    public static boolean shouldQuietIncomingCalls() {
        return MessengerSettings.isActive(MessengerPatchFeature.QUIET_INCOMING_CALLS)
                || MessengerSystemAndCallsHelpers.shouldQuietIncomingCallViaQuietMode();
    }

    public static boolean filterAllowCallAlert(boolean allowed) {
        return allowed && !shouldQuietIncomingCalls();
    }

    public static Notification quietCallNotification(Notification notification, Context context) {
        if (notification == null || context == null) {
            return notification;
        }
        try {
            boolean isIncomingCall = Notification.CATEGORY_CALL.equals(notification.category)
                    && (notification.fullScreenIntent != null
                    || (notification.extras != null && notification.extras.getInt("android.callType", 0) == 1));
            if (isIncomingCall && notification.extras != null) {
                CharSequence title = notification.extras.getCharSequence(Notification.EXTRA_TITLE);
                MessengerPrivacyAndContactsHelpers.recordIncomingCallerName(title != null ? title.toString() : null);
            }
            if (!isIncomingCall || !shouldQuietIncomingCalls()) return notification;
            Notification.Builder b = Notification.Builder.recoverBuilder(context, notification);
            b.setFullScreenIntent(null, false);
            b.setGroup(QUIET_CALL_GROUP);
            b.setGroupAlertBehavior(Notification.GROUP_ALERT_SUMMARY);
            return b.build();
        } catch (Throwable t) {
            MessengerLogger.w("quietCallNotification fallback: " + t.getMessage());
            return notification;
        }
    }

    // ── Hide Pictures on Blocked List ───────────────────────────────────────

    public static Object filterBlockedListPicture(Object picture) {
        if (MessengerSettings.isActive(MessengerPatchFeature.HIDE_BLOCKED_PICTURES)) {
            return null;
        }
        return picture;
    }

    // ── Block Meta AI Chats & Extra Meta AI Hiding ──────────────────────────

    public static boolean filterAiSearchHint(boolean stockShowAiHint) {
        if (MessengerSettings.isActive(MessengerPatchFeature.REMOVE_META_AI)) {
            return false;
        }
        return stockShowAiHint;
    }

    public static boolean shouldHideAiMentionsOrCommands() {
        return MessengerSettings.isActive(MessengerPatchFeature.REMOVE_META_AI);
    }

    public static Object filterAiMentionState(Object state, Object sentinel) {
        return shouldHideAiMentionsOrCommands() ? sentinel : state;
    }

    public static boolean shouldBlockAiChat(Object threadViewParams) {
        if (threadViewParams == null || !MessengerSettings.isActive(MessengerPatchFeature.BLOCK_META_AI_CHATS)) {
            return false;
        }
        try {
            Object threadKey = findFieldByTypeSuffix(threadViewParams, ".ThreadKey");
            if (threadKey == null) return false;
            return isAiThreadKey(threadKey);
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean isAiThreadKey(Object threadKey) {
        if (threadKey == null) return false;
        try {
            for (Class<?> c = threadKey.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (f.getType().isEnum()) {
                        f.setAccessible(true);
                        Object v = f.get(threadKey);
                        if (v instanceof Enum<?>) {
                            String name = ((Enum<?>) v).name();
                            if ("AI_BOT".equals(name) || "BIZ_AI_AGENT".equals(name)
                                    || "AI_PROFILE".equals(name) || "AI_AGENT".equals(name)
                                    || name.startsWith("META_AI_")) {
                                return true;
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    // ── Hide Messages With Chosen Keywords ──────────────────────────────────

    public static String maskHiddenWords(String text) {
        if (text == null || text.isEmpty()
                || !MessengerSettings.isActive(MessengerPatchFeature.HIDE_KEYWORD_MESSAGES)) {
            return text;
        }
        if (matchesHiddenKeyword(text)) {
            return MessengerI18n.t("[đã ẩn]", "[hidden]");
        }
        return text;
    }

    public static boolean matchesHiddenKeyword(String text) {
        if (text == null || text.isEmpty()) return false;
        List<String> terms = parseHiddenTerms();
        if (terms.isEmpty()) return false;
        String hay = MessengerI18n.fold(text);
        for (String term : terms) {
            if (!term.isEmpty() && hay.contains(term)) {
                return true;
            }
        }
        return false;
    }

    private static List<String> parseHiddenTerms() {
        String csv = MessengerSettings.getHiddenWordsCsv();
        HiddenTermsCache snap = cachedHidden;
        if (csv.equals(snap.csv)) return snap.terms;
        if (csv.isEmpty()) {
            HiddenTermsCache empty = new HiddenTermsCache("", Collections.emptyList());
            cachedHidden = empty;
            return empty.terms;
        }
        String[] parts = csv.split("[,;\\n]");
        List<String> out = new ArrayList<>();
        for (String p : parts) {
            String folded = MessengerI18n.fold(p).trim();
            if (!folded.isEmpty()) out.add(folded);
        }
        HiddenTermsCache next = new HiddenTermsCache(csv, Collections.unmodifiableList(out));
        cachedHidden = next;
        return next.terms;
    }

    /**
     * Unified incoming message hook invoked from MessageLogPatch's NewMessageNotification.<init>
     * to feed both Hidden Words notification filtering and RemoteInput Auto Reply without duplicate hooks.
     */
    public static void onIncomingNotificationMessage(String threadKey, String messageId, String bodyText) {
        try {
            if (MessengerSettings.isActive(MessengerPatchFeature.HIDE_KEYWORD_MESSAGES)
                    && messageId != null && !messageId.isEmpty()
                    && matchesHiddenKeyword(bodyText)) {
                HIDDEN_MESSAGE_IDS.put(messageId, Boolean.TRUE);
                return;
            }
            if (MessengerSettings.isActive(MessengerPatchFeature.AUTO_REPLY)) {
                maybeScheduleAutoReply(threadKey, messageId, bodyText);
            }
        } catch (Throwable t) {
            MessengerLogger.w("onIncomingNotificationMessage skipped: " + t.getMessage());
        }
    }

    public static boolean shouldDropNotification(Object messagingNotification) {
        if (messagingNotification == null
                || !MessengerSettings.isActive(MessengerPatchFeature.HIDE_KEYWORD_MESSAGES)) {
            return false;
        }
        if (HIDDEN_MESSAGE_IDS.isEmpty()) return false;
        try {
            Object msg = findFieldByTypeSuffix(messagingNotification, ".Message");
            if (msg != null) {
                for (Field f : msg.getClass().getDeclaredFields()) {
                    if (f.getType() == String.class) {
                        f.setAccessible(true);
                        Object val = f.get(msg);
                        if (val instanceof String && HIDDEN_MESSAGE_IDS.containsKey(val)) {
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    // ── Auto Reply (Public Android RemoteInput Notification Reply, E2EE Safe) ──

    private static void maybeScheduleAutoReply(String threadKey, String messageId, String bodyText) {
        if (threadKey == null || threadKey.isEmpty() || bodyText == null || bodyText.isEmpty()) return;
        if (bodyText.contains(AUTO_REPLY_MARKER)) return; // Anti-loop invisible guard
        final String replyText = MessengerSettings.getAutoReplyText();
        if (replyText.isEmpty()) return;

        String kwCsv = MessengerSettings.getAutoReplyKeywordsCsv();
        if (!kwCsv.isEmpty()) {
            String hay = MessengerI18n.fold(bodyText);
            boolean hit = false;
            for (String raw : kwCsv.split("[,;\\n]")) {
                String k = MessengerI18n.fold(raw).trim();
                if (!k.isEmpty() && hay.contains(k)) {
                    hit = true;
                    break;
                }
            }
            if (!hit) return;
        }

        long now = System.currentTimeMillis();
        long cooldownMs = MessengerSettings.getAutoReplyCooldownSec() * 1000L;
        if (AUTO_REPLY_COOLDOWNS.size() > 64) {
            pruneOldEntries(AUTO_REPLY_COOLDOWNS, now, Math.max(cooldownMs, 300_000L));
        }
        Long last = AUTO_REPLY_COOLDOWNS.get(threadKey);
        if (last != null && (now - last) < cooldownMs) return;

        // Pre-check global burst cap without consuming quota until RemoteInput actually sends
        if (!canSendAutoReplyNow(now, false)) return;
        if (!AUTO_REPLY_IN_FLIGHT.add(threadKey)) return;

        final Context ctx = MessengerSettings.getAppContext();
        if (ctx == null) {
            AUTO_REPLY_IN_FLIGHT.remove(threadKey);
            return;
        }
        final String finalPayload = replyText + AUTO_REPLY_MARKER;
        try {
            AUTO_REPLY_EXEC.execute(() -> dispatchRemoteInputReply(ctx, threadKey, finalPayload, cooldownMs));
        } catch (Throwable t) {
            AUTO_REPLY_IN_FLIGHT.remove(threadKey);
        }
    }

    private static boolean canSendAutoReplyNow(long now, boolean commit) {
        synchronized (AUTO_REPLY_BURST_STAMPS) {
            while (!AUTO_REPLY_BURST_STAMPS.isEmpty() && (now - AUTO_REPLY_BURST_STAMPS.get(0)) > 60_000L) {
                AUTO_REPLY_BURST_STAMPS.remove(0);
            }
            if (AUTO_REPLY_BURST_STAMPS.size() >= 5) return false;
            if (!AUTO_REPLY_BURST_STAMPS.isEmpty()
                    && (now - AUTO_REPLY_BURST_STAMPS.get(AUTO_REPLY_BURST_STAMPS.size() - 1)) < 2_000L) {
                return false;
            }
            if (commit) {
                AUTO_REPLY_BURST_STAMPS.add(now);
            }
            return true;
        }
    }

    private static void dispatchRemoteInputReply(Context ctx, String threadKey, String replyPayload, long cooldownMs) {
        try {
            NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null) return;
            // Poll active notifications briefly (150ms + up to 10 retries * 200ms = ~2.15s)
            Thread.sleep(150L);
            for (int attempt = 0; attempt < 10; attempt++) {
                if (!MessengerSettings.isActive(MessengerPatchFeature.AUTO_REPLY)) return;
                StatusBarNotification[] active = nm.getActiveNotifications();
                if (active != null) {
                    for (StatusBarNotification sbn : active) {
                        String tag = sbn.getTag();
                        if (tag == null || !tag.equals(threadKey)) continue;
                        Notification n = sbn.getNotification();
                        if (n == null || n.actions == null) continue;
                        for (Notification.Action act : n.actions) {
                            RemoteInput[] inputs = act.getRemoteInputs();
                            if (inputs == null || inputs.length == 0 || act.actionIntent == null) continue;
                            boolean isReply = (Build.VERSION.SDK_INT >= 28
                                    && act.getSemanticAction() == Notification.Action.SEMANTIC_ACTION_REPLY)
                                    || inputs.length == 1;
                            if (!isReply) continue;
                            long sendNow = System.currentTimeMillis();
                            Long prev = AUTO_REPLY_COOLDOWNS.get(threadKey);
                            if (prev != null && (sendNow - prev) < cooldownMs) return;
                            if (!canSendAutoReplyNow(sendNow, true)) return;
                            Intent fill = new Intent();
                            Bundle bundle = new Bundle();
                            bundle.putCharSequence(inputs[0].getResultKey(), replyPayload);
                            RemoteInput.addResultsToIntent(inputs, fill, bundle);
                            act.actionIntent.send(ctx, 0, fill);
                            AUTO_REPLY_COOLDOWNS.put(threadKey, sendNow);
                            MessengerLogger.i("Auto-replied via notification RemoteInput to " + threadKey);
                            return;
                        }
                    }
                }
                Thread.sleep(200L);
            }
        } catch (Throwable t) {
            MessengerLogger.w("dispatchRemoteInputReply skipped: " + t.getMessage());
        } finally {
            AUTO_REPLY_IN_FLIGHT.remove(threadKey);
        }
    }

    private static void pruneOldEntries(ConcurrentHashMap<String, Long> map, long now, long maxAgeMs) {
        Iterator<Map.Entry<String, Long>> it = map.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Long> e = it.next();
            if (e.getValue() == null || (now - e.getValue()) > maxAgeMs) {
                it.remove();
            }
        }
    }

    // ── Ask Before Messaging Strangers ──────────────────────────────────────

    public static boolean holdStrangerSend(Object composeParams) {
        if (composeParams == null || !MessengerSettings.isActive(MessengerPatchFeature.CONFIRM_BEFORE_STRANGERS)) {
            return false;
        }
        try {
            Object threadKey = findFieldByTypeSuffix(composeParams, ".ThreadKey");
            Object user = findFieldByTypeSuffix(composeParams, ".User");
            if (threadKey == null || user == null) return false;

            if (!isOneToOneThread(threadKey)) return false;
            if (!isNonFriendRegularUser(user)) return false;

            // If the other user already sent a message in this thread, let it send immediately
            Object collection = findFieldByTypeSuffix(composeParams, ".MessagesCollection");
            if (hasInboundMessageFromOther(collection, user)) return false;

            String key = String.valueOf(threadKey);
            long now = System.currentTimeMillis();
            Long prev = STRANGER_HOLD_MAP.get(key);
            if (prev != null && (now - prev) <= STRANGER_CONFIRM_WINDOW_MS) {
                STRANGER_HOLD_MAP.remove(key);
                return false; // Second tap confirmed -> allow send
            }
            if (STRANGER_HOLD_MAP.size() > 64) {
                pruneOldEntries(STRANGER_HOLD_MAP, now, STRANGER_CONFIRM_WINDOW_MS * 2L);
            }
            STRANGER_HOLD_MAP.put(key, now);
            showToast(MessengerI18n.t(
                    "Người lạ chưa kết bạn — bấm Gửi lần nữa trong 5 giây để xác nhận",
                    "Not friends yet — tap Send again within 5s to confirm"));
            return true;
        } catch (Throwable t) {
            MessengerLogger.w("holdStrangerSend fallback: " + t.getMessage());
            return false;
        }
    }

    private static boolean isOneToOneThread(Object threadKey) {
        try {
            for (Field f : threadKey.getClass().getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && f.getType().isEnum()) {
                    f.setAccessible(true);
                    Object v = f.get(threadKey);
                    if (v instanceof Enum<?>) {
                        String n = ((Enum<?>) v).name();
                        if ("ONE_TO_ONE".equals(n) || n.endsWith("_ONE_TO_ONE")) {
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean isNonFriendRegularUser(Object user) {
        boolean sawNotFriends = false;
        try {
            for (Class<?> c = user.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    Class<?> ft = f.getType();
                    if (!ft.isEnum() && ft != String.class) continue;
                    f.setAccessible(true);
                    Object v = f.get(user);
                    if (v instanceof Enum<?>) {
                        String n = ((Enum<?>) v).name();
                        if ("ARE_FRIENDS".equals(n)) return false;
                        if ("NOT_FRIENDS".equals(n) || "CANNOT_REQUEST".equals(n)
                                || "CAN_REQUEST".equals(n) || "OUTGOING_REQUEST".equals(n)) {
                            sawNotFriends = true;
                        }
                    } else if (v instanceof String && "page".equalsIgnoreCase((String) v)) {
                        return false;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return sawNotFriends;
    }

    private static boolean hasInboundMessageFromOther(Object collection, Object otherUser) {
        if (collection == null) return false;
        try {
            String otherId = extractNumericUserId(otherUser);
            for (Field f : collection.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || !List.class.isAssignableFrom(f.getType())) continue;
                f.setAccessible(true);
                Object val = f.get(collection);
                if (!(val instanceof List<?>)) continue;
                List<?> msgs = (List<?>) val;
                if (msgs.isEmpty()) continue;
                if (otherId != null) {
                    int cap = Math.min(msgs.size(), 20);
                    for (int i = 0; i < cap; i++) {
                        if (messageSenderMatches(msgs.get(i), otherId)) {
                            return true;
                        }
                    }
                    return false;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static String extractNumericUserId(Object user) {
        if (user == null) return null;
        try {
            for (Class<?> c = user.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers()) || f.getType() != String.class) continue;
                    f.setAccessible(true);
                    Object v = f.get(user);
                    if (v instanceof String) {
                        String s = (String) v;
                        if (isNumericId(s)) return s;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static boolean messageSenderMatches(Object msg, String otherId) {
        if (msg == null || otherId == null) return false;
        try {
            for (Class<?> c = msg.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    String tn = f.getType().getName();
                    if (tn.endsWith(".ParticipantInfo") || tn.endsWith(".UserKey")) {
                        f.setAccessible(true);
                        Object sender = f.get(msg);
                        if (sender != null && String.valueOf(sender).contains(otherId)) {
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean isNumericId(String s) {
        if (s == null || s.length() < 5 || s.length() > 22) return false;
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch < '0' || ch > '9') return false;
        }
        return true;
    }

    // ── Hide Call Buttons & Confirm Before Call ─────────────────────────────

    public static boolean shouldHideCallButtons() {
        return MessengerSettings.isActive(MessengerPatchFeature.HIDE_CALL_BUTTONS);
    }

    public static boolean shouldConfirmBeforeCall() {
        return MessengerSettings.isActive(MessengerPatchFeature.CONFIRM_BEFORE_CALL);
    }

    public static Object filterCallButtonsFromList(Object listObj) {
        if (!(listObj instanceof List<?>) || !shouldHideCallButtons()) return listObj;
        try {
            List<?> orig = (List<?>) listObj;
            if (orig.isEmpty()) return listObj;
            List<Object> kept = new ArrayList<>(orig.size());
            boolean removed = false;
            for (Object item : orig) {
                if (isCallButtonObject(item)) {
                    removed = true;
                    continue;
                }
                kept.add(item);
            }
            if (!removed) return listObj;
            return copyPreservingImmutableList(listObj, kept);
        } catch (Throwable t) {
            MessengerLogger.w("filterCallButtonsFromList skipped: " + t.getMessage());
            return listObj;
        }
    }

    static Object copyPreservingImmutableList(Object origList, List<?> items) throws Exception {
        Class<?> imm = cachedImmutableListClass;
        Method copyOf = cachedImmutableListCopyOf;
        if (imm == null || copyOf == null) {
            try {
                ClassLoader cl = origList.getClass().getClassLoader();
                if (cl == null) cl = MessengerPrivacySafetyHelpers.class.getClassLoader();
                imm = Class.forName("com.google.common.collect.ImmutableList", false, cl);
                copyOf = imm.getMethod("copyOf", Iterable.class);
                cachedImmutableListClass = imm;
                cachedImmutableListCopyOf = copyOf;
            } catch (Throwable ignored) {
                return items;
            }
        }
        if (imm.isInstance(origList)) {
            return copyOf.invoke(null, items);
        }
        return items;
    }

    static boolean isCallButtonObject(Object item) {
        return isCallButtonObjectDepth(item, 0);
    }

    private static boolean isCallButtonObjectDepth(Object item, int depth) {
        if (item == null || depth > 2) return false;
        try {
            for (Class<?> c = item.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    Class<?> ft = f.getType();
                    if (ft == String.class) {
                        f.setAccessible(true);
                        Object v = f.get(item);
                        if (v instanceof String) {
                            String s = (String) v;
                            if (s.startsWith("audio_call_button") || s.startsWith("video_call_button")) {
                                return true;
                            }
                        }
                    } else if (depth < 2 && !ft.isPrimitive() && !ft.isArray() && !ft.isEnum()
                            && !ft.getName().startsWith("java.") && !ft.getName().startsWith("android.")) {
                        f.setAccessible(true);
                        Object child = f.get(item);
                        if (child != null && isCallButtonObjectDepth(child, depth + 1)) {
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    /**
     * Wraps single-method click-listener interface fields on a built audio/video call button object
     * (and nested wrapper fields up to depth 2, e.g. LX/63z -> LX/4qx) with a dynamic Proxy.
     */
    public static Object wrapCallButtonConfirm(Object buttonObj, final boolean isVideo) {
        if (buttonObj == null || !shouldConfirmBeforeCall()) return buttonObj;
        try {
            wrapCallButtonConfirmDepth(buttonObj, isVideo, 0);
        } catch (Throwable t) {
            MessengerLogger.w("wrapCallButtonConfirm skipped: " + t.getMessage());
        }
        return buttonObj;
    }

    private static void wrapCallButtonConfirmDepth(Object targetObj, final boolean isVideo, int depth) throws Exception {
        if (targetObj == null || depth > 2) return;
        for (Class<?> c = targetObj.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                Class<?> ft = f.getType();
                if (ft.isInterface()) {
                    f.setAccessible(true);
                    final Object orig = f.get(targetObj);
                    if (orig == null || Proxy.isProxyClass(orig.getClass())) continue;
                    if (!hasViewClickMethod(ft)) continue;
                    ClassLoader cl = ft.getClassLoader();
                    if (cl == null) cl = targetObj.getClass().getClassLoader();
                    Object proxy = Proxy.newProxyInstance(
                            cl,
                            new Class<?>[]{ft},
                            new CallConfirmHandler(orig, isVideo)
                    );
                    f.set(targetObj, proxy);
                } else if (depth < 2 && !ft.isPrimitive() && !ft.isArray() && !ft.isEnum()
                        && !ft.getName().startsWith("java.") && !ft.getName().startsWith("android.")) {
                    f.setAccessible(true);
                    Object child = f.get(targetObj);
                    if (child != null && !Proxy.isProxyClass(child.getClass())) {
                        wrapCallButtonConfirmDepth(child, isVideo, depth + 1);
                    }
                }
            }
        }
    }

    private static boolean hasViewClickMethod(Class<?> iface) {
        for (Method m : iface.getMethods()) {
            Class<?>[] pts = m.getParameterTypes();
            if (pts.length == 1 && View.class.isAssignableFrom(pts[0])) {
                return true;
            }
            if (pts.length == 0 && "invoke".equals(m.getName())) {
                return true;
            }
        }
        return false;
    }

    private static final class CallConfirmHandler implements InvocationHandler {
        private final Object target;
        private final boolean isVideo;

        CallConfirmHandler(Object target, boolean isVideo) {
            this.target = target;
            this.isVideo = isVideo;
        }

        @Override
        public Object invoke(Object proxy, final Method method, final Object[] args) throws Throwable {
            String name = method.getName();
            if ("equals".equals(name)) return proxy == args[0];
            if ("hashCode".equals(name)) return System.identityHashCode(proxy);
            if ("toString".equals(name)) return "ZaxorCallConfirm(" + target + ")";
            boolean isUnitInvoke = "invoke".equals(name)
                    && method.getReturnType() == Object.class
                    && (args == null || args.length == 0);
            if (!shouldConfirmBeforeCall() || (method.getReturnType() != Void.TYPE && !isUnitInvoke)) {
                return invokeUnwrapped(method, target, args);
            }
            Activity act = MessengerRuntime.getCurrentActivity();
            if (act == null || act.isFinishing() || act.isDestroyed()) {
                return invokeUnwrapped(method, target, args);
            }
            MAIN_HANDLER.post(() -> {
                try {
                    if (act.isFinishing() || act.isDestroyed()) return;
                    String title = isVideo
                            ? MessengerI18n.t("Xác nhận gọi video", "Confirm Video Call")
                            : MessengerI18n.t("Xác nhận gọi thoại", "Confirm Audio Call");
                    String msg = isVideo
                            ? MessengerI18n.t("Bạn có chắc muốn bắt đầu cuộc gọi video này không?",
                                    "Start this video call?")
                            : MessengerI18n.t("Bạn có chắc muốn bắt đầu cuộc gọi thoại này không?",
                                    "Start this audio call?");
                    new AlertDialog.Builder(act, android.R.style.Theme_Material_Dialog_Alert)
                            .setTitle(title)
                            .setMessage(msg)
                            .setPositiveButton(MessengerI18n.t("Gọi ngay", "Call"), (d, w) -> {
                                try {
                                    invokeUnwrapped(method, target, args);
                                } catch (Throwable err) {
                                    MessengerLogger.e("Call confirm invoke error", err);
                                }
                            })
                            .setNegativeButton(MessengerI18n.t("Hủy", "Cancel"), null)
                            .show();
                } catch (Throwable err) {
                    MessengerLogger.w("Call confirm dialog error: " + err.getMessage());
                }
            });
            return isUnitInvoke ? resolveKotlinUnit(target.getClass().getClassLoader()) : null;
        }
    }

    private static Object invokeUnwrapped(Method method, Object target, Object[] args) throws Throwable {
        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw e.getTargetException();
        }
    }

    private static Object resolveKotlinUnit(ClassLoader cl) {
        Object cached = cachedKotlinUnit;
        if (cached != null) return cached;
        try {
            Class<?> unitCls = Class.forName("kotlin.Unit", false,
                    cl != null ? cl : MessengerPrivacySafetyHelpers.class.getClassLoader());
            Object inst = unitCls.getField("INSTANCE").get(null);
            cachedKotlinUnit = inst;
            return inst;
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ── Local Read State (Unified Persistent Store + DiffUtil Settling + Inbox Refresh + Badge Recount) ──

    public static boolean isLocalReadActive() {
        return MessengerSettings.isActive(MessengerPatchFeature.LOCAL_READ_STATE)
                || MessengerSettings.isActive(MessengerPatchFeature.MARK_CHATS_READ_LOCALLY)
                || MessengerSettings.isActive(MessengerPatchFeature.MARK_READ_BUTTON);
    }

    public static void setSummaryTimestampFields(String pipeSeparatedFields) {
        if (pipeSeparatedFields == null || pipeSeparatedFields.isEmpty()) return;
        String[] parts = pipeSeparatedFields.split("\\|");
        if (parts.length == 3 && !parts[0].isEmpty() && !parts[1].isEmpty() && !parts[2].isEmpty()) {
            summaryTimestampFieldNames = parts;
            cachedSummaryTsClass = null;
            cachedSummaryTsA = null;
            cachedSummaryTsM = null;
            cachedSummaryTsD = null;
        }
    }

    public static void setInboxRefreshMethodName(String meta) {
        if (meta != null && !meta.isEmpty()) {
            inboxRefreshMethodMeta = meta;
            cachedInboxRefreshMethod = null;
        }
    }

    public static void setInboxCoordinatorNotifyMethodName(String meta) {
        if (meta != null && !meta.isEmpty()) {
            coordinatorNotifyMethodMeta = meta;
            cachedCoordinatorNotifyMethod = null;
        }
    }

    public static void registerInboxSupplier(Object supplier) {
        if (supplier == null) return;
        synchronized (INBOX_SUPPLIERS) {
            boolean found = false;
            Iterator<WeakReference<Object>> it = INBOX_SUPPLIERS.iterator();
            while (it.hasNext()) {
                Object existing = it.next().get();
                if (existing == null) {
                    it.remove();
                } else if (existing == supplier) {
                    found = true;
                }
            }
            if (!found) {
                INBOX_SUPPLIERS.add(new WeakReference<>(supplier));
            }
        }
    }

    public static void registerInboxCoordinator(Object coordinator, String finderKey) {
        if (coordinator == null || finderKey == null || finderKey.isEmpty()) return;
        synchronized (INBOX_COORDINATORS) {
            Set<String> keys = INBOX_COORDINATORS.get(coordinator);
            if (keys == null) {
                keys = new HashSet<>();
                INBOX_COORDINATORS.put(coordinator, keys);
            }
            keys.add(finderKey);
        }
    }

    public static String getLastOpenedChatThreadKey() {
        return lastOpenedChatThreadKey;
    }

    public static void recordLastOpenedChatThreadKey(Object threadKey) {
        String key = normalizeThreadKey(threadKey);
        if (!key.isEmpty()) {
            lastOpenedChatThreadKey = key;
        }
    }

    public static void onChatViewOpened(Object threadKey) {
        String key = normalizeThreadKey(threadKey);
        if (key.isEmpty()) return;
        lastOpenedChatThreadKey = key;
        if (MessengerSettings.isActive(MessengerPatchFeature.MARK_CHATS_READ_LOCALLY)) {
            markThreadLocallyRead(key, System.currentTimeMillis());
        }
    }

    public static boolean markThreadLocallyReadManual(Object threadKey) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.MARK_READ_BUTTON)) return false;
        String key = normalizeThreadKey(threadKey);
        if (key.isEmpty()) return false;
        lastOpenedChatThreadKey = key;
        markThreadLocallyRead(key, System.currentTimeMillis());
        return true;
    }

    public static boolean isThreadCurrentlyMarkedReadLocally(String threadKey) {
        if (!isLocalReadActive()) return false;
        String key = normalizeThreadKey(threadKey);
        if (key.isEmpty()) return false;
        ensureLocalReadLoaded();
        Long markTs = LOCAL_READ_TIMESTAMPS.get(key);
        if (markTs == null) return false;
        Long observed = LAST_OBSERVED_NEWEST_MS.get(key);
        return observed == null || observed <= markTs;
    }

    public static boolean isMarkedReadLocally(String threadKeyStr, long latestMessageTs) {
        if (!isLocalReadActive()) return false;
        String key = normalizeThreadKey(threadKeyStr);
        if (key.isEmpty()) return false;
        ensureLocalReadLoaded();
        Long marked = LOCAL_READ_TIMESTAMPS.get(key);
        if (marked == null) return false;
        if (latestMessageTs > 0L && latestMessageTs > marked) {
            boolean removedMark = LOCAL_READ_TIMESTAMPS.remove(key) != null;
            boolean removedHeld = HELD_UNREAD_BADGE.remove(key) != null;
            if (removedMark || removedHeld) {
                persistLocalReadStateAsync(removedMark, removedHeld);
                if (removedHeld) scheduleBadgeRecount();
            }
            return false;
        }
        return true;
    }

    public static int getLocalReadHeldCount() {
        if (!isLocalReadActive()) return 0;
        ensureLocalReadLoaded();
        return HELD_UNREAD_BADGE.size();
    }

    public static int getLocalReadMarkCount() {
        if (!isLocalReadActive()) return 0;
        ensureLocalReadLoaded();
        return LOCAL_READ_TIMESTAMPS.size();
    }

    public static void markSummarySettling(Object threadSummary) {
        if (threadSummary != null) {
            putSettlingAnswer(threadSummary, false, monotonicMillis() + SETTLING_DURATION_MS);
        }
    }

    public static void markThreadLocallyRead(Object threadKey, long timestampMs) {
        String key = normalizeThreadKey(threadKey);
        if (key.isEmpty()) return;
        ensureLocalReadLoaded();
        long now = System.currentTimeMillis();
        long markTs = Math.max(timestampMs > 0L ? timestampMs : 0L, now);
        Long observedNewest = LAST_OBSERVED_NEWEST_MS.get(key);
        if (observedNewest != null && observedNewest > markTs) {
            markTs = observedNewest; // Guard against server clock ahead of device clock
        }
        if (LOCAL_READ_TIMESTAMPS.size() >= MAX_LOCAL_READ_ENTRIES && !LOCAL_READ_TIMESTAMPS.containsKey(key)) {
            pruneOldEntries(LOCAL_READ_TIMESTAMPS, now, LOCAL_READ_TTL_MS);
            if (LOCAL_READ_TIMESTAMPS.size() >= MAX_LOCAL_READ_ENTRIES) {
                evictOldestEntry(LOCAL_READ_TIMESTAMPS);
            }
        }
        LOCAL_READ_TIMESTAMPS.put(key, markTs);

        boolean heldChanged = false;
        Boolean knownStockUnread = LAST_STOCK_UNREAD.get(key);
        // Only deduct from the unread badge if the thread is unread (or not yet known to be server-read)
        if (knownStockUnread == null || Boolean.TRUE.equals(knownStockUnread)) {
            long holdTs = (observedNewest != null && observedNewest > 0L) ? observedNewest : markTs;
            if (HELD_UNREAD_BADGE.size() >= MAX_LOCAL_READ_ENTRIES && !HELD_UNREAD_BADGE.containsKey(key)) {
                evictOldestEntry(HELD_UNREAD_BADGE);
            }
            Long prevHeld = HELD_UNREAD_BADGE.put(key, holdTs);
            heldChanged = (prevHeld == null || prevHeld != holdTs);
        }

        persistLocalReadStateAsync(true, heldChanged);
        markThreadChangingForDiffUtil(key);
        refreshInboxLists();
        scheduleBadgeRecount();
    }

    public static void clearThreadLocallyRead(Object threadKey) {
        String key = normalizeThreadKey(threadKey);
        if (key.isEmpty()) return;
        ensureLocalReadLoaded();
        boolean removedMark = LOCAL_READ_TIMESTAMPS.remove(key) != null;
        boolean removedHeld = HELD_UNREAD_BADGE.remove(key) != null;
        if (removedMark || removedHeld) {
            persistLocalReadStateAsync(removedMark, removedHeld);
        }
        markThreadChangingForDiffUtil(key);
        refreshInboxLists();
        scheduleBadgeRecount();
    }

    public static void onReadReceiptSuppressed(Object threadKeyOrId) {
        String key = normalizeThreadKey(threadKeyOrId);
        if (key.isEmpty()) return;
        lastOpenedChatThreadKey = key;
        if (MessengerSettings.isActive(MessengerPatchFeature.MARK_CHATS_READ_LOCALLY)) {
            markThreadLocallyRead(key, System.currentTimeMillis());
        }
    }

    /**
     * Hot-path hook invoked directly after Messenger's canonical {@code cmp-long} in the
     * {@code ThreadSummary} unread predicate: {@code stockCmp < 0} means stock Messenger treats
     * the thread as unread ({@code lastRead < newestMessageMs}), {@code stockCmp >= 0} means read.
     */
    public static int evaluateLocalReadComparison(
            Object threadKey, Object summary, long newestMessageMs, int stockCmp) {
        if (threadKey == null) return stockCmp;
        String key = normalizeThreadKey(threadKey);
        if (key.isEmpty()) return stockCmp;

        boolean stockUnread = stockCmp < 0;
        if (newestMessageMs > 0L) {
            LAST_OBSERVED_NEWEST_MS.put(key, newestMessageMs);
        }
        LAST_STOCK_UNREAD.put(key, stockUnread);

        if (!isLocalReadActive()) {
            return stockCmp;
        }

        // DiffUtil settling window: freeze previously-seen old summary answers for 5s by strict
        // object identity (==, never calling ThreadSummary.hashCode()/equals(), which are value-based!)
        // so areContentsTheSame(oldSummary, newSummary) detects the transition and redraws immediately.
        if (summary != null && !SETTLING_ANSWERS.isEmpty()) {
            Boolean settled = lookupSettlingAnswer(summary);
            if (settled != null) {
                return settled ? -1 : 0;
            }
        }

        ensureLocalReadLoaded();

        if (!stockUnread) {
            // Thread is genuinely read server-side -> prune local state so badge math stays exact.
            boolean removedMark = LOCAL_READ_TIMESTAMPS.remove(key) != null;
            boolean removedHeld = HELD_UNREAD_BADGE.remove(key) != null;
            if (removedMark || removedHeld) {
                persistLocalReadStateAsync(removedMark, removedHeld);
                if (removedHeld) scheduleBadgeRecount();
            }
            recordAskedLately(key, summary, false);
            return stockCmp;
        }

        Long markTs = LOCAL_READ_TIMESTAMPS.get(key);
        if (markTs == null) {
            if (HELD_UNREAD_BADGE.remove(key) != null) {
                persistLocalReadStateAsync(false, true);
                scheduleBadgeRecount();
            }
            recordAskedLately(key, summary, true);
            return stockCmp;
        }

        if (newestMessageMs > 0L && newestMessageMs > markTs) {
            // A newer message arrived after the local read mark -> flip back to unread!
            LOCAL_READ_TIMESTAMPS.remove(key);
            boolean removedHeld = HELD_UNREAD_BADGE.remove(key) != null;
            persistLocalReadStateAsync(true, removedHeld);
            if (removedHeld) scheduleBadgeRecount();
            recordAskedLately(key, summary, true);
            return -1;
        }

        long holdTs = newestMessageMs > 0L ? newestMessageMs : markTs;
        Long prevHeld = HELD_UNREAD_BADGE.put(key, holdTs);
        if (prevHeld == null) {
            persistLocalReadStateAsync(false, true);
            scheduleBadgeRecount();
        }
        recordAskedLately(key, summary, false);
        return 0;
    }

    public static boolean overrideCommunityThreadUnread(boolean stockUnread, Object threadSummary) {
        return overrideThreadUnread(stockUnread, threadSummary);
    }

    public static boolean overrideThreadUnread(boolean stockUnread, Object threadSummary) {
        if (threadSummary == null) return stockUnread;
        try {
            Object tk = findFieldByTypeSuffix(threadSummary, ".ThreadKey");
            if (tk == null) return stockUnread;
            long newestMs = extractExactSummaryTimestamp(threadSummary);
            int res = evaluateLocalReadComparison(tk, threadSummary, newestMs, stockUnread ? -1 : 0);
            return res < 0;
        } catch (Throwable ignored) {
            return stockUnread;
        }
    }

    public static boolean interceptMarkThreads(Object threadKey, long watermarkTs, boolean markAsRead) {
        if (!MessengerSettings.isActive(MessengerPatchFeature.LOCAL_READ_STATE)) {
            // Normal Messenger remote Mark as read / unread -> clear any stale local override for this thread.
            clearThreadLocallyRead(threadKey);
            return false;
        }
        if (markAsRead) {
            markThreadLocallyRead(threadKey, watermarkTs > 0L ? watermarkTs : System.currentTimeMillis());
            return true; // Skip remote read report
        } else {
            clearThreadLocallyRead(threadKey);
            return false;
        }
    }

    public static int onUnreadBadgeUpdate(
            Object calculator, String trigger, String source,
            int group, int total, int open, int e2ee, int extra) {
        if (!Boolean.TRUE.equals(RECOUNTING_BADGE.get())) {
            if (calculator != null) {
                lastBadgeCalculatorRef = new WeakReference<>(calculator);
            }
            lastBadgeTrigger = trigger;
            lastBadgeSource = source;
            lastBadgeGroup = group;
            lastBadgeStockTotal = total;
            lastBadgeOpen = open;
            lastBadgeE2ee = e2ee;
            lastBadgeExtra = extra;
            hasBadgeSnapshot = (calculator != null);
            if (total <= 0) {
                ensureLocalReadLoaded();
                if (!HELD_UNREAD_BADGE.isEmpty()) {
                    HELD_UNREAD_BADGE.clear();
                    persistLocalReadStateAsync(false, true);
                }
            }
        }
        return adjustUnreadBadgeCount(total);
    }

    public static int adjustUnreadBadgeCount(int stockTotal) {
        if (stockTotal <= 0 || !isLocalReadActive()) {
            return stockTotal;
        }
        ensureLocalReadLoaded();
        int held = HELD_UNREAD_BADGE.size();
        if (held <= 0) return stockTotal;
        return Math.max(0, stockTotal - held);
    }

    public static void onLocalReadSettingsChanged() {
        SETTLING_ANSWERS.clear();
        ASKED_LATELY.clear();
        refreshInboxLists();
        scheduleBadgeRecount();
    }

    public static void resetLocalReadCaches() {
        synchronized (LOCAL_READ_LOAD_LOCK) {
            LOCAL_READ_TIMESTAMPS.clear();
            HELD_UNREAD_BADGE.clear();
            localReadStateLoaded = false;
        }
        SETTLING_ANSWERS.clear();
        ASKED_LATELY.clear();
        refreshInboxLists();
        scheduleBadgeRecount();
    }

    public static void refreshInboxLists() {
        if (!INBOX_REFRESH_SCHEDULED.compareAndSet(false, true)) return;
        Runnable task = () -> {
            INBOX_REFRESH_SCHEDULED.set(false);
            invokeLiveInboxRefresh();
        };
        try {
            if (!MAIN_HANDLER.postDelayed(task, INBOX_REFRESH_DEBOUNCE_MS)) {
                INBOX_REFRESH_SCHEDULED.set(false);
            }
        } catch (Throwable ignored) {
            INBOX_REFRESH_SCHEDULED.set(false);
        }
    }

    private static void invokeLiveInboxRefresh() {
        int msysRefreshed = 0;
        List<Object> liveSuppliers = new ArrayList<>();
        synchronized (INBOX_SUPPLIERS) {
            Iterator<WeakReference<Object>> it = INBOX_SUPPLIERS.iterator();
            while (it.hasNext()) {
                Object s = it.next().get();
                if (s == null) {
                    it.remove();
                } else {
                    liveSuppliers.add(s);
                }
            }
        }

        String meta = inboxRefreshMethodMeta;
        if (!liveSuppliers.isEmpty() && meta != null && !meta.isEmpty()) {
            String[] parts = meta.split("\\|");
            if (parts.length >= 3) {
                String clsName = parts[0];
                String methodName = parts[1];
                int arity = "2".equals(parts[2]) ? 2 : 3;
                for (Object sup : liveSuppliers) {
                    if (!sup.getClass().getName().equals(clsName)) continue;
                    try {
                        Method m = resolveInboxRefreshMethod(sup.getClass(), methodName, arity);
                        if (m != null) {
                            if (arity == 3) {
                                m.invoke(null, sup, null, Boolean.TRUE);
                            } else {
                                m.invoke(null, sup, Boolean.TRUE);
                            }
                            msysRefreshed++;
                        }
                    } catch (Throwable t) {
                        MessengerLogger.w("Inbox MSYS supplier refresh failed: " + t.getMessage());
                    }
                }
            }
        }

        // Notify InboxLoaderCoordinator for ModularSync (or fallback if no MSYS supplier was active)
        Map<Object, List<String>> snapshot = new LinkedHashMap<>();
        synchronized (INBOX_COORDINATORS) {
            for (Map.Entry<Object, Set<String>> e : INBOX_COORDINATORS.entrySet()) {
                if (e.getKey() != null && e.getValue() != null && !e.getValue().isEmpty()) {
                    snapshot.put(e.getKey(), new ArrayList<>(e.getValue()));
                }
            }
        }
        for (Map.Entry<Object, List<String>> e : snapshot.entrySet()) {
            Object coord = e.getKey();
            try {
                Method notifyM = resolveCoordinatorNotifyMethod(coord.getClass());
                if (notifyM == null) continue;
                for (String finderKey : e.getValue()) {
                    if (msysRefreshed > 0 && "MSYS_THREAD_LIST".equals(finderKey)) {
                        continue; // Already refreshed via MSYS supplier subscribe (fresh ThreadSummary instances)
                    }
                    notifyM.invoke(coord, finderKey, "local_read_update");
                }
            } catch (Throwable t) {
                MessengerLogger.w("Inbox coordinator refresh failed: " + t.getMessage());
            }
        }
    }

    private static Method resolveInboxRefreshMethod(Class<?> cls, String name, int arity) {
        Method cached = cachedInboxRefreshMethod;
        if (cached != null && cached.getDeclaringClass() == cls) return cached;
        for (Method m : cls.getDeclaredMethods()) {
            if (!Modifier.isStatic(m.getModifiers()) || !m.getName().equals(name)) continue;
            Class<?>[] pts = m.getParameterTypes();
            if (pts.length == arity && pts[0] == cls && pts[arity - 1] == boolean.class) {
                m.setAccessible(true);
                cachedInboxRefreshMethod = m;
                return m;
            }
        }
        return null;
    }

    private static Method resolveCoordinatorNotifyMethod(Class<?> cls) {
        Method cached = cachedCoordinatorNotifyMethod;
        if (cached != null && cached.getDeclaringClass() == cls) return cached;
        String expectedName = null;
        String meta = coordinatorNotifyMethodMeta;
        if (meta != null && !meta.isEmpty()) {
            int sep = meta.indexOf('|');
            if (sep > 0 && sep + 1 < meta.length()) {
                String expectedCls = meta.substring(0, sep);
                if (!cls.getName().equals(expectedCls)) {
                    return null;
                }
                expectedName = meta.substring(sep + 1);
            } else {
                expectedName = meta;
            }
        }
        Method match = null;
        int candidateCount = 0;
        for (Method m : cls.getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers()) || m.getReturnType() != Void.TYPE) continue;
            Class<?>[] pts = m.getParameterTypes();
            if (pts.length == 2 && pts[0] == String.class && pts[1] == String.class) {
                if (expectedName != null) {
                    if (m.getName().equals(expectedName)) {
                        m.setAccessible(true);
                        cachedCoordinatorNotifyMethod = m;
                        return m;
                    }
                } else {
                    match = m;
                    candidateCount++;
                }
            }
        }
        if (expectedName == null && candidateCount == 1 && match != null) {
            match.setAccessible(true);
            cachedCoordinatorNotifyMethod = match;
            return match;
        }
        return null;
    }

    public static void scheduleBadgeRecount() {
        if (!hasBadgeSnapshot) return;
        WeakReference<Object> ref = lastBadgeCalculatorRef;
        if (ref == null || ref.get() == null) return;
        ScheduledFuture<?> prev = pendingBadgeRecount;
        if (prev != null && !prev.isDone()) {
            prev.cancel(false);
        }
        try {
            pendingBadgeRecount = BADGE_RECOUNT_SCHED.schedule(
                    MessengerPrivacySafetyHelpers::runBadgeRecountNow,
                    BADGE_RECOUNT_DEBOUNCE_MS,
                    TimeUnit.MILLISECONDS);
        } catch (Throwable ignored) {}
    }

    static void runBadgeRecountNow() {
        if (!hasBadgeSnapshot) return;
        WeakReference<Object> ref = lastBadgeCalculatorRef;
        Object calc = ref != null ? ref.get() : null;
        if (calc == null) return;
        try {
            Method m = resolveBadgeUpdateMethod(calc.getClass());
            if (m == null) return;
            RECOUNTING_BADGE.set(Boolean.TRUE);
            try {
                m.invoke(calc,
                        lastBadgeTrigger,
                        lastBadgeSource,
                        lastBadgeGroup,
                        lastBadgeStockTotal,
                        lastBadgeOpen,
                        lastBadgeE2ee,
                        lastBadgeExtra);
            } finally {
                RECOUNTING_BADGE.remove();
            }
        } catch (Throwable t) {
            MessengerLogger.w("Badge recount failed: " + t.getMessage());
        }
    }

    private static Method resolveBadgeUpdateMethod(Class<?> cls) {
        Method cached = cachedBadgeUpdateMethod;
        if (cached != null && cached.getDeclaringClass() == cls) return cached;
        for (Method m : cls.getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers()) || m.getReturnType() != Void.TYPE) continue;
            Class<?>[] pts = m.getParameterTypes();
            if (pts.length == 7
                    && pts[0] == String.class && pts[1] == String.class
                    && pts[2] == int.class && pts[3] == int.class
                    && pts[4] == int.class && pts[5] == int.class
                    && pts[6] == int.class) {
                m.setAccessible(true);
                cachedBadgeUpdateMethod = m;
                return m;
            }
        }
        return null;
    }

    private static void ensureLocalReadLoaded() {
        if (localReadStateLoaded) return;
        synchronized (LOCAL_READ_LOAD_LOCK) {
            if (localReadStateLoaded) return;
            long now = System.currentTimeMillis();
            loadTimestampMapFromPrefs(MessengerSettings.KEY_LOCAL_READ_MAP, LOCAL_READ_TIMESTAMPS, now);
            loadTimestampMapFromPrefs(MessengerSettings.KEY_LOCAL_READ_HELD, HELD_UNREAD_BADGE, now);
            // Keep HELD_UNREAD_BADGE strictly a subset of active local read marks
            Iterator<String> it = HELD_UNREAD_BADGE.keySet().iterator();
            while (it.hasNext()) {
                if (!LOCAL_READ_TIMESTAMPS.containsKey(it.next())) {
                    it.remove();
                }
            }
            localReadStateLoaded = true;
        }
    }

    private static void loadTimestampMapFromPrefs(String prefKey, ConcurrentHashMap<String, Long> dest, long now) {
        try {
            String raw = MessengerSettings.getString(prefKey, "");
            if (raw == null || raw.isEmpty()) return;
            JSONObject obj = new JSONObject(raw);
            Iterator<String> it = obj.keys();
            while (it.hasNext()) {
                String k = it.next();
                long ts = obj.optLong(k, 0L);
                if (k != null && !k.isEmpty() && ts > 0L && (now - ts) < LOCAL_READ_TTL_MS) {
                    dest.put(k, ts);
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void persistLocalReadStateAsync(boolean saveMarks, boolean saveHeld) {
        if (!saveMarks && !saveHeld) return;
        final Map<String, Long> marksSnap = saveMarks ? new LinkedHashMap<>(LOCAL_READ_TIMESTAMPS) : null;
        final Map<String, Long> heldSnap = saveHeld ? new LinkedHashMap<>(HELD_UNREAD_BADGE) : null;
        try {
            LOCAL_READ_IO_EXEC.execute(() -> {
                if (marksSnap != null) {
                    writeTimestampMapCommit(MessengerSettings.KEY_LOCAL_READ_MAP, marksSnap);
                }
                if (heldSnap != null) {
                    writeTimestampMapCommit(MessengerSettings.KEY_LOCAL_READ_HELD, heldSnap);
                }
            });
        } catch (Throwable ignored) {}
    }

    /** Synchronous flush helper for tests to await pending persistence writes cleanly. */
    static void flushLocalReadIoForTest() {
        try {
            LOCAL_READ_IO_EXEC.submit(() -> {}).get(2, TimeUnit.SECONDS);
        } catch (Throwable ignored) {}
    }

    private static void writeTimestampMapCommit(String prefKey, Map<String, Long> snap) {
        try {
            JSONObject obj = new JSONObject();
            for (Map.Entry<String, Long> e : snap.entrySet()) {
                if (e.getKey() != null && e.getValue() != null) {
                    obj.put(e.getKey(), e.getValue());
                }
            }
            MessengerSettings.putStringCommit(prefKey, obj.toString());
        } catch (Throwable ignored) {}
    }

    private static void recordAskedLately(String key, Object summary, boolean answer) {
        if (summary == null || key == null || key.isEmpty()) return;
        Deque<AskedEntry> dq = ASKED_LATELY.computeIfAbsent(key, k -> new ArrayDeque<>(ASKED_LATELY_LIMIT + 1));
        synchronized (dq) {
            Iterator<AskedEntry> it = dq.iterator();
            while (it.hasNext()) {
                Object existing = it.next().summaryRef.get();
                if (existing == null || existing == summary) {
                    it.remove();
                }
            }
            dq.addLast(new AskedEntry(summary, answer));
            while (dq.size() > ASKED_LATELY_LIMIT) {
                dq.removeFirst();
            }
        }
    }

    private static void markThreadChangingForDiffUtil(String key) {
        if (key == null || key.isEmpty()) return;
        if (isModularSyncOnly()) {
            // Pure ModularSync reuses the same ThreadSummary instance across A03() redraws;
            // freezing it in SETTLING_ANSWERS would pin the old unread state for 5 seconds.
            return;
        }
        Deque<AskedEntry> dq = ASKED_LATELY.remove(key);
        if (dq == null) return;
        long expires = monotonicMillis() + SETTLING_DURATION_MS;
        synchronized (dq) {
            for (AskedEntry entry : dq) {
                Object sum = entry.summaryRef.get();
                if (sum != null) {
                    putSettlingAnswer(sum, entry.answer, expires);
                }
            }
            dq.clear();
        }
    }

    private static void putSettlingAnswer(Object summary, boolean answer, long expiresAtMs) {
        if (summary == null) return;
        long now = monotonicMillis();
        if (SETTLING_ANSWERS.size() > 64) {
            pruneExpiredSettlingAnswers(now);
        }
        int idHash = System.identityHashCode(summary);
        List<SettlingEntry> bucket = SETTLING_ANSWERS.computeIfAbsent(idHash, k -> new ArrayList<>(2));
        synchronized (bucket) {
            Iterator<SettlingEntry> it = bucket.iterator();
            while (it.hasNext()) {
                SettlingEntry e = it.next();
                Object ref = e.summaryRef.get();
                if (ref == null || now >= e.expiresAtMs || ref == summary) {
                    it.remove();
                }
            }
            bucket.add(new SettlingEntry(summary, answer, expiresAtMs));
        }
    }

    private static Boolean lookupSettlingAnswer(Object summary) {
        int idHash = System.identityHashCode(summary);
        List<SettlingEntry> bucket = SETTLING_ANSWERS.get(idHash);
        if (bucket == null) return null;
        long now = monotonicMillis();
        Boolean result = null;
        boolean empty;
        synchronized (bucket) {
            Iterator<SettlingEntry> it = bucket.iterator();
            while (it.hasNext()) {
                SettlingEntry e = it.next();
                Object ref = e.summaryRef.get();
                if (ref == null || now >= e.expiresAtMs) {
                    it.remove();
                } else if (ref == summary) {
                    result = e.answer;
                }
            }
            empty = bucket.isEmpty();
        }
        if (empty) {
            SETTLING_ANSWERS.remove(idHash, bucket);
        }
        return result;
    }

    private static void pruneExpiredSettlingAnswers(long now) {
        for (Map.Entry<Integer, List<SettlingEntry>> e : SETTLING_ANSWERS.entrySet()) {
            List<SettlingEntry> bucket = e.getValue();
            boolean empty;
            synchronized (bucket) {
                Iterator<SettlingEntry> it = bucket.iterator();
                while (it.hasNext()) {
                    SettlingEntry se = it.next();
                    if (se.summaryRef.get() == null || now >= se.expiresAtMs) {
                        it.remove();
                    }
                }
                empty = bucket.isEmpty();
            }
            if (empty) {
                SETTLING_ANSWERS.remove(e.getKey(), bucket);
            }
        }
    }

    private static boolean isModularSyncOnly() {
        boolean hasMsys = false;
        boolean hasModular = false;
        synchronized (INBOX_SUPPLIERS) {
            for (WeakReference<Object> ref : INBOX_SUPPLIERS) {
                Object s = ref.get();
                if (s == null) continue;
                String name = s.getClass().getName();
                if (name.contains("ModularSync")) {
                    hasModular = true;
                } else {
                    hasMsys = true;
                }
            }
        }
        return hasModular && !hasMsys;
    }

    private static void evictOldestEntry(ConcurrentHashMap<String, Long> map) {
        String oldestKey = null;
        long oldestVal = Long.MAX_VALUE;
        for (Map.Entry<String, Long> e : map.entrySet()) {
            long v = e.getValue() != null ? e.getValue() : 0L;
            if (v < oldestVal) {
                oldestVal = v;
                oldestKey = e.getKey();
            }
        }
        if (oldestKey != null) {
            map.remove(oldestKey);
        }
    }

    private static String normalizeThreadKey(Object threadKey) {
        if (threadKey == null) return "";
        String s = String.valueOf(threadKey).trim();
        return "null".equals(s) ? "" : s;
    }

    private static long monotonicMillis() {
        long up = 0L;
        try {
            up = SystemClock.uptimeMillis();
        } catch (Throwable ignored) {}
        return up > 0L ? up : (System.nanoTime() / 1_000_000L);
    }

    private static long extractExactSummaryTimestamp(Object summary) {
        String[] fields = summaryTimestampFieldNames;
        if (fields != null && fields.length == 3) {
            try {
                Class<?> cls = summary.getClass();
                if (cachedSummaryTsClass != cls) {
                    cachedSummaryTsA = findLongField(cls, fields[0]);
                    cachedSummaryTsM = findLongField(cls, fields[1]);
                    cachedSummaryTsD = findLongField(cls, fields[2]);
                    cachedSummaryTsClass = cls;
                }
                if (cachedSummaryTsA != null && cachedSummaryTsM != null && cachedSummaryTsD != null) {
                    long ts = cachedSummaryTsA.getLong(summary);
                    if (ts == -1L) {
                        ts = cachedSummaryTsM.getLong(summary);
                    }
                    long tsD = cachedSummaryTsD.getLong(summary);
                    return Math.max(ts, tsD);
                }
            } catch (Throwable ignored) {}
        }
        return extractMaxTimestamp(summary);
    }

    private static Field findLongField(Class<?> cls, String name) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                if (!Modifier.isStatic(f.getModifiers()) && f.getType() == long.class) {
                    f.setAccessible(true);
                    return f;
                }
            } catch (NoSuchFieldException ignored) {}
        }
        return null;
    }

    private static long extractMaxTimestamp(Object summary) {
        long best = 0L;
        long upperBound = System.currentTimeMillis() + 60_000L; // Reject future muteUntil timestamps
        try {
            for (Field f : summary.getClass().getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers()) && f.getType() == long.class) {
                    f.setAccessible(true);
                    long v = f.getLong(summary);
                    if (v > 1_500_000_000_000L && v <= upperBound && v > best) {
                        best = v;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return best;
    }

    // ── Shared Reflection & Toast Helpers ───────────────────────────────────

    private static Object findFieldByTypeSuffix(Object owner, String suffix) {
        if (owner == null) return null;
        for (Class<?> c = owner.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (f.getType().getName().endsWith(suffix)) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(owner);
                        if (v != null) return v;
                    } catch (Throwable ignored) {}
                }
            }
        }
        return null;
    }

    private static void showToast(final String msg) {
        final Context ctx = MessengerSettings.getAppContext();
        if (ctx == null || msg == null) return;
        MAIN_HANDLER.post(() -> {
            try {
                Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {}
        });
    }

    static void clearTestState() {
        flushLocalReadIoForTest();
        HIDDEN_MESSAGE_IDS.clear();
        STRANGER_HOLD_MAP.clear();
        synchronized (LOCAL_READ_LOAD_LOCK) {
            LOCAL_READ_TIMESTAMPS.clear();
            HELD_UNREAD_BADGE.clear();
            localReadStateLoaded = false;
        }
        LAST_OBSERVED_NEWEST_MS.clear();
        LAST_STOCK_UNREAD.clear();
        ASKED_LATELY.clear();
        SETTLING_ANSWERS.clear();
        lastOpenedChatThreadKey = "";
        summaryTimestampFieldNames = null;
        cachedSummaryTsClass = null;
        cachedSummaryTsA = null;
        cachedSummaryTsM = null;
        cachedSummaryTsD = null;
        INBOX_SUPPLIERS.clear();
        INBOX_COORDINATORS.clear();
        inboxRefreshMethodMeta = "";
        coordinatorNotifyMethodMeta = "";
        cachedInboxRefreshMethod = null;
        cachedCoordinatorNotifyMethod = null;
        INBOX_REFRESH_SCHEDULED.set(false);
        ScheduledFuture<?> f = pendingBadgeRecount;
        if (f != null) f.cancel(false);
        pendingBadgeRecount = null;
        lastBadgeCalculatorRef = null;
        cachedBadgeUpdateMethod = null;
        lastBadgeTrigger = null;
        lastBadgeSource = null;
        lastBadgeGroup = 0;
        lastBadgeStockTotal = -1;
        lastBadgeOpen = 0;
        lastBadgeE2ee = 0;
        lastBadgeExtra = 0;
        hasBadgeSnapshot = false;
        AUTO_REPLY_COOLDOWNS.clear();
        AUTO_REPLY_IN_FLIGHT.clear();
        synchronized (AUTO_REPLY_BURST_STAMPS) {
            AUTO_REPLY_BURST_STAMPS.clear();
        }
        cachedHidden = new HiddenTermsCache("", Collections.emptyList());
    }
}

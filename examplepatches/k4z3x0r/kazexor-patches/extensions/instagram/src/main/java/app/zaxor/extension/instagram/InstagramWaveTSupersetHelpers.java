package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.view.View;
import android.view.ViewGroup;

import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Runtime engines and verified bytecode hook bridges for Wave T Instagram X0R Superset (+42 features).
 *
 * Strictly 100% Non-Root, Android API 26+, zero hardcoded Redex/resource IDs, thread-safe,
 * bounded memory, reversible UI decorators, and Master-Pause / App-Lock aware.
 *
 * GPL-3.0 ecosystem research attributions: SysAdminDoc/HushGram, crimera/piko,
 * ahmedyarub/morphe-patches, brandonp2412/instagram-patches, brosssh/morphe-patches,
 * ineednotitle/Proteus-Patches, SatanMerde/D-moniakPatches.
 */
public final class InstagramWaveTSupersetHelpers {

    private static final int MAX_SAVED_DM_ARCHIVE = 200;
    private static final int MAX_HIDDEN_THREADS = 128;
    private static final int MAX_CHAT_MEDIA_THREADS = 16;
    private static final int MAX_CHAT_MEDIA_PER_THREAD = 64;
    private static final int MAX_REEL_POSITIONS = 128;
    private static final int MAX_FRIENDSHIP_CACHE = 512;
    private static final int MAX_MUTED_TOPICS = 128;
    private static final int MAX_SHORTCUT_CAP = 4;
    private static final int MAX_DECOR_DEPTH = 14;
    private static final int MAX_ENTRY_NAME_CACHE = 1024;
    private static final long MAX_VALID_EPOCH_SEC = 4_102_444_800L; // 2100-01-01T00:00:00Z

    private static final String PREFS_NAME = "zaxor_instagram_wavet";
    private static final String PREF_HIDDEN_THREADS = "wavet_hidden_threads";

    private static final int TAG_WAVET_DECOR_DIRTY = 0x5A585430;   // "ZXT0"
    private static final int TAG_WAVET_ORIG_VIS = 0x5A585431;      // "ZXT1"
    private static final int TAG_WAVET_ORIG_PAD_BOT = 0x5A585432;  // "ZXT2"
    private static final int TAG_WAVET_ORIG_BG = 0x5A585433;       // "ZXT3"
    private static final int TAG_WAVET_ORIG_ELEV = 0x5A585434;     // "ZXT4"
    private static final int TAG_WAVET_BANNER_VIS = 0x5A585435;    // "ZXT5"
    private static final int TAG_WAVET_LIKE_PRESET = 0x5A585436;   // "ZXT6"
    private static final Object SENTINEL_NULL_BG = new Object();

    private static final Pattern EMBEDDED_URL_PATTERN =
            Pattern.compile("(?:https?|instagram)://[^\\s<>\"'\\)\\]]+", Pattern.CASE_INSENSITIVE);
    private static final Set<String> IG_SCHEME_TRACKING_PARAMS = new HashSet<>();
    private static final Set<String> HIDDEN_OVERFLOW_DEFAULTS = new HashSet<>();

    static {
        Collections.addAll(IG_SCHEME_TRACKING_PARAMS,
                "igsh", "igshid", "igsi", "stkn", "ig_rid", "ig_mid", "si",
                "fbclid", "gclid", "dclid", "msclkid", "yclid", "mc_cid", "mc_eid",
                "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content");
        Collections.addAll(HIDDEN_OVERFLOW_DEFAULTS,
                "qr_code", "why_youre_seeing_this", "remix", "sequence",
                "about_this_account", "manage_interested_content");
    }

    private static final Object DM_ARCHIVE_LOCK = new Object();
    private static final Map<String, SavedDmEntry> DM_BUFFER_BY_KEY = new LinkedHashMap<String, SavedDmEntry>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, SavedDmEntry> eldest) {
            return size() > MAX_SAVED_DM_ARCHIVE * 2;
        }
    };
    private static final Deque<SavedDmEntry> DELETED_DM_LOG = new ArrayDeque<>();

    private static final Object HIDDEN_THREADS_LOCK = new Object();
    private static final Set<String> HIDDEN_THREAD_IDS = new LinkedHashSet<>();
    private static volatile boolean hiddenThreadsHydrated = false;

    private static final Map<String, List<String>> CHAT_MEDIA_PLAYLISTS =
            Collections.synchronizedMap(new LinkedHashMap<String, List<String>>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, List<String>> eldest) {
                    return size() > MAX_CHAT_MEDIA_THREADS;
                }
            });
    private static final Map<String, Integer> FRIENDSHIP_STATUS_CACHE =
            Collections.synchronizedMap(new LinkedHashMap<String, Integer>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
                    return size() > MAX_FRIENDSHIP_CACHE;
                }
            });
    private static final Map<String, Integer> REEL_RESUME_POSITIONS_MS =
            Collections.synchronizedMap(new LinkedHashMap<String, Integer>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
                    return size() > MAX_REEL_POSITIONS;
                }
            });
    private static final Set<String> MUTED_REEL_TOPICS = Collections.synchronizedSet(new LinkedHashSet<>());
    private static final ConcurrentHashMap<Integer, String> ENTRY_NAME_CACHE = new ConcurrentHashMap<>();

    private static final class OriginReelState {
        final String creatorHandle;
        final String reelId;
        final long timestampMs;

        OriginReelState(String creatorHandle, String reelId, long timestampMs) {
            this.creatorHandle = creatorHandle;
            this.reelId = reelId;
            this.timestampMs = timestampMs;
        }
    }

    private static final AtomicReference<OriginReelState> PENDING_ORIGIN_REEL = new AtomicReference<>(null);
    private static volatile String customLikeAnimationMode = "minimal_pulse";
    private static volatile String customStoryTimestampStyle = "24h";
    private static volatile int activeNowThresholdSeconds = 180;

    private InstagramWaveTSupersetHelpers() {
    }

    public static final class SavedDmEntry {
        public final String threadId;
        public final String itemId;
        public final String sender;
        public final String preview;
        public final long capturedAtMs;
        public volatile boolean markedDeleted;

        public SavedDmEntry(String threadId, String itemId, String sender, String preview, long capturedAtMs) {
            this.threadId = threadId;
            this.itemId = itemId;
            this.sender = sender;
            this.preview = preview;
            this.capturedAtMs = capturedAtMs;
        }
    }

    private static boolean isActive(String id) {
        InstagramPatchFeature f = InstagramPatchFeature.byId(id);
        return f != null && InstagramSettings.isActive(f);
    }

    private static SharedPreferences prefs() {
        Context ctx = InstagramRuntime.getAppContext();
        if (ctx == null) {
            return null;
        }
        try {
            return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String stripControlChars(String s, int maxLen) {
        if (s == null || s.isEmpty()) {
            return "";
        }
        int lim = Math.min(s.length(), maxLen);
        StringBuilder sb = new StringBuilder(lim);
        for (int i = 0; i < lim; i++) {
            char c = s.charAt(i);
            if (c < 0x20 || c == 0x7F || c == '\u2028' || c == '\u2029') {
                sb.append(' ');
            } else {
                sb.append(c);
            }
        }
        return sb.toString().trim();
    }

    // ── 1. Run Without Google Play Services (Firebase PendingIntent) ───────────

    /**
     * Pure helper exposed for unit tests and PendingIntent.getBroadcast replacement.
     * Clears FLAG_MUTABLE (0x02000000) before setting FLAG_IMMUTABLE (0x04000000) so
     * Android 12+ never throws IllegalArgumentException on conflicting mutability flags.
     */
    public static int sanitizeFirebasePendingIntentFlags(int flags) {
        if (isActive("run_without_play_services")) {
            return (flags & ~0x02000000) | 0x04000000;
        }
        return flags;
    }

    public static PendingIntent getImmutableFirebaseBroadcast(Context ctx, int requestCode, Intent intent, int flags) {
        int safeFlags = Build.VERSION.SDK_INT >= 23 ? sanitizeFirebasePendingIntentFlags(flags) : flags;
        return PendingIntent.getBroadcast(ctx, requestCode, intent, safeFlags);
    }

    // ── 2. Direct Share Shortcut Limit Guard ───────────────────────────────────

    public static int getDynamicShortcutLimit(ShortcutManager manager) {
        int nativeLimit = 4;
        if (manager != null) {
            try {
                nativeLimit = manager.getMaxShortcutCountPerActivity();
            } catch (Throwable ignored) {
                nativeLimit = 4;
            }
        }
        if (isActive("direct_share_shortcut_limit")) {
            return Math.min(Math.max(1, nativeLimit), MAX_SHORTCUT_CAP);
        }
        return nativeLimit;
    }

    // ── 3. Hide DM Audio & Video Call Buttons ──────────────────────────────────

    public static boolean shouldHideChatCallButtons() {
        return isActive("hide_chat_call_buttons");
    }

    public static boolean shouldShowChatCallButton(boolean originalAllowed) {
        if (!originalAllowed) {
            return false;
        }
        return !shouldHideChatCallButtons();
    }

    // ── 4. Save Deleted & Unsent DM Messages (Local FIFO Archive) ──────────────

    public static void archiveIncomingDmMessage(String threadId, String itemId, String sender, String preview) {
        archiveIncomingDmMessage(threadId, itemId, sender, preview, false);
    }

    public static void archiveIncomingDmMessage(
            String threadId, String itemId, String sender, String preview, boolean isEphemeralOrVanish) {
        if (!isActive("save_deleted_dm_messages") || isEphemeralOrVanish) {
            return;
        }
        if (itemId == null || itemId.isEmpty()) {
            return;
        }
        String rawPreview = preview != null ? preview : "";
        String lowerPrev = rawPreview.toLowerCase(Locale.ROOT);
        if (lowerPrev.contains("vanish_mode") || lowerPrev.contains("view_once")
                || lowerPrev.contains("is_ephemeral=true") || lowerPrev.contains("disappearing_mode")) {
            return;
        }
        String safeThread = threadId != null && !threadId.isEmpty() ? stripControlChars(threadId, 96) : "unknown";
        String safeSender = sender != null && !sender.isEmpty() ? stripControlChars(sender, 64) : "sender";
        String safePreview = stripControlChars(rawPreview, 360);
        if (rawPreview.length() > 360) {
            safePreview = safePreview + "...";
        }
        String key = safeThread + ":" + itemId;
        synchronized (DM_ARCHIVE_LOCK) {
            DM_BUFFER_BY_KEY.put(key, new SavedDmEntry(safeThread, itemId, safeSender, safePreview, System.currentTimeMillis()));
        }
    }

    public static boolean onDmUnsendEvent(String threadId, String itemId) {
        if (!isActive("save_deleted_dm_messages") || itemId == null || itemId.isEmpty()) {
            return false;
        }
        String safeThread = threadId != null ? threadId : "unknown";
        String key = safeThread + ":" + itemId;
        synchronized (DM_ARCHIVE_LOCK) {
            SavedDmEntry entry = DM_BUFFER_BY_KEY.get(key);
            if (entry == null) {
                for (SavedDmEntry cand : DM_BUFFER_BY_KEY.values()) {
                    if (itemId.equals(cand.itemId)) {
                        entry = cand;
                        break;
                    }
                }
            }
            if (entry == null) {
                return false;
            }
            if (!entry.markedDeleted) {
                entry.markedDeleted = true;
                while (DELETED_DM_LOG.size() >= MAX_SAVED_DM_ARCHIVE) {
                    DELETED_DM_LOG.pollFirst();
                }
                DELETED_DM_LOG.addLast(entry);
            }
            return true;
        }
    }

    /**
     * Passive observer wired into Tigon request routing: detects DM item delete/unsend endpoints
     * without blocking network delivery and marks matching buffered DM items as unsent locally.
     */
    public static void observeDmUnsendNetworkPath(String lowerPath) {
        if (lowerPath == null || !isActive("save_deleted_dm_messages")) {
            return;
        }
        if (!lowerPath.contains("direct_v2/threads/") || (!lowerPath.contains("/delete") && !lowerPath.contains("/unsend"))) {
            return;
        }
        try {
            int tIdx = lowerPath.indexOf("direct_v2/threads/");
            if (tIdx < 0) return;
            int tStart = tIdx + "direct_v2/threads/".length();
            int tEnd = lowerPath.indexOf('/', tStart);
            String threadId = tEnd > tStart ? lowerPath.substring(tStart, tEnd) : "unknown";
            int iIdx = lowerPath.indexOf("/items/", tStart);
            if (iIdx < 0) return;
            int iStart = iIdx + "/items/".length();
            int iEnd = lowerPath.indexOf('/', iStart);
            String itemId = iEnd > iStart ? lowerPath.substring(iStart, iEnd) : lowerPath.substring(iStart);
            if (!itemId.isEmpty()) {
                onDmUnsendEvent(threadId, itemId);
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean canReadSensitiveDmVault() {
        return isActive("save_deleted_dm_messages")
                && (!InstagramSettings.isAppLockEnforced() || InstagramSettings.isCurrentlyUnlocked());
    }

    public static List<SavedDmEntry> getSavedDeletedMessages() {
        if (!canReadSensitiveDmVault()) {
            return Collections.emptyList();
        }
        synchronized (DM_ARCHIVE_LOCK) {
            return new ArrayList<>(DELETED_DM_LOG);
        }
    }

    public static void clearSavedDeletedMessages() {
        synchronized (DM_ARCHIVE_LOCK) {
            DELETED_DM_LOG.clear();
            DM_BUFFER_BY_KEY.clear();
        }
    }

    public static String getSavedDeletedMessagesSummary() {
        if (!isActive("save_deleted_dm_messages")) {
            return InstagramI18n.t("Lưu tin nhắn thu hồi đang tắt trong X0R Settings.", "Unsent DM archive is disabled in X0R Settings.");
        }
        if (InstagramSettings.isAppLockEnforced() && !InstagramSettings.isCurrentlyUnlocked()) {
            return InstagramI18n.t("Kho tin nhắn thu hồi đang được khóa bởi mã PIN X0R.", "Unsent DM archive is locked by X0R App PIN.");
        }
        List<SavedDmEntry> entries = getSavedDeletedMessages();
        if (entries.isEmpty()) {
            return InstagramI18n.t("Chưa có tin nhắn thu hồi nào được lưu.", "No unsent DMs archived yet.");
        }
        StringBuilder sb = new StringBuilder();
        int start = Math.max(0, entries.size() - 8);
        for (int i = entries.size() - 1; i >= start; i--) {
            SavedDmEntry e = entries.get(i);
            sb.append("• ").append(e.sender).append(": ").append(e.preview).append('\n');
        }
        return sb.toString().trim();
    }

    // ── 5. Hide Hidden Requests (Spam) Row ─────────────────────────────────────

    public static boolean shouldHideHiddenRequestsRow() {
        return isActive("hide_hidden_requests_row");
    }

    public static void hideHiddenRequestsRowView(View row) {
        if (row == null) {
            return;
        }
        applyReversibleGone(row, isActive("hide_hidden_requests_row"));
    }

    // ── 6. Hidden Chats Private Vault (Persisted in SharedPreferences) ─────────

    private static void hydrateHiddenThreadsLocked() {
        if (hiddenThreadsHydrated) {
            return;
        }
        SharedPreferences p = prefs();
        if (p != null) {
            Set<String> stored = p.getStringSet(PREF_HIDDEN_THREADS, null);
            if (stored != null) {
                HIDDEN_THREAD_IDS.addAll(stored);
            }
            hiddenThreadsHydrated = true;
        }
    }

    public static boolean toggleHiddenChatThread(String threadId) {
        if (threadId == null || threadId.trim().isEmpty()) {
            return false;
        }
        String key = threadId.trim();
        Set<String> snapshot;
        boolean hidden;
        synchronized (HIDDEN_THREADS_LOCK) {
            hydrateHiddenThreadsLocked();
            if (HIDDEN_THREAD_IDS.contains(key)) {
                HIDDEN_THREAD_IDS.remove(key);
                hidden = false;
            } else {
                if (HIDDEN_THREAD_IDS.size() >= MAX_HIDDEN_THREADS) {
                    return false;
                }
                HIDDEN_THREAD_IDS.add(key);
                hidden = true;
            }
            snapshot = new LinkedHashSet<>(HIDDEN_THREAD_IDS);
        }
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putStringSet(PREF_HIDDEN_THREADS, snapshot).apply();
        }
        return hidden;
    }

    public static boolean isThreadHiddenInVault(String threadId) {
        if (!isActive("hidden_chats_vault") || threadId == null || threadId.isEmpty()) {
            return false;
        }
        synchronized (HIDDEN_THREADS_LOCK) {
            hydrateHiddenThreadsLocked();
            return HIDDEN_THREAD_IDS.contains(threadId.trim());
        }
    }

    public static Set<String> getHiddenThreadIds() {
        if (!isActive("hidden_chats_vault")
                || (InstagramSettings.isAppLockEnforced() && !InstagramSettings.isCurrentlyUnlocked())) {
            return Collections.emptySet();
        }
        synchronized (HIDDEN_THREADS_LOCK) {
            hydrateHiddenThreadsLocked();
            return new LinkedHashSet<>(HIDDEN_THREAD_IDS);
        }
    }

    // ── 7. Chat Media Walk (Fail-Closed Non-Ephemeral Only) ────────────────────

    public static boolean recordChatMediaItem(
            String threadId,
            String mediaUrl,
            boolean isEphemeralViewOnce,
            boolean isReplayOnly,
            boolean isDisappearingOrVanishMode,
            long ephemeralDurationSec) {
        if (!isActive("chat_media_walk")) {
            return false;
        }
        if (isEphemeralViewOnce || isReplayOnly || isDisappearingOrVanishMode || ephemeralDurationSec > 0L) {
            return false;
        }
        if (threadId == null || threadId.isEmpty() || mediaUrl == null || mediaUrl.isEmpty()) {
            return false;
        }
        String trimmedUrl = mediaUrl.trim();
        if (trimmedUrl.length() > 2048 || !trimmedUrl.toLowerCase(Locale.ROOT).startsWith("https://")) {
            return false;
        }
        for (int i = 0; i < trimmedUrl.length(); i++) {
            char c = trimmedUrl.charAt(i);
            if (c <= 0x20 || c == 0x7F) {
                return false;
            }
        }
        synchronized (CHAT_MEDIA_PLAYLISTS) {
            List<String> list = CHAT_MEDIA_PLAYLISTS.get(threadId);
            if (list == null) {
                list = new ArrayList<>();
                CHAT_MEDIA_PLAYLISTS.put(threadId, list);
            }
            if (!list.contains(trimmedUrl)) {
                if (list.size() >= MAX_CHAT_MEDIA_PER_THREAD) {
                    list.remove(0);
                }
                list.add(trimmedUrl);
            }
            return true;
        }
    }

    public static boolean recordChatMediaItem(String threadId, String mediaUrl, boolean isEphemeral) {
        return recordChatMediaItem(threadId, mediaUrl, isEphemeral, false, false, 0L);
    }

    public static List<String> getChatMediaPlaylist(String threadId) {
        if (!isActive("chat_media_walk") || threadId == null || threadId.isEmpty()) {
            return Collections.emptyList();
        }
        synchronized (CHAT_MEDIA_PLAYLISTS) {
            List<String> list = CHAT_MEDIA_PLAYLISTS.get(threadId);
            return list == null ? Collections.emptyList() : new ArrayList<>(list);
        }
    }

    public static void clearChatMediaPlaylists() {
        synchronized (CHAT_MEDIA_PLAYLISTS) {
            CHAT_MEDIA_PLAYLISTS.clear();
        }
    }

    // ── 8. Preserve Unknown Friendship Status ──────────────────────────────────

    public static int mergeFriendshipStatus(String userId, int incomingStatus) {
        if (userId == null || userId.isEmpty()) {
            return incomingStatus;
        }
        if (incomingStatus > 0) {
            FRIENDSHIP_STATUS_CACHE.put(userId, incomingStatus);
            return incomingStatus;
        }
        if (isActive("preserve_unknown_friendship_state")) {
            Integer prev = FRIENDSHIP_STATUS_CACHE.get(userId);
            if (prev != null && prev > 0) {
                return prev;
            }
        }
        return incomingStatus;
    }

    // ── 9. DM Chat Theme Override & Readability Dim ────────────────────────────

    public static boolean shouldFlattenDmChatTheme() {
        return isActive("dm_chat_theme_override");
    }

    // ── 10. Incoming Share & Deep-Link Intent Sanitizer ────────────────────────

    /**
     * Domain-scoped incoming URL tracking sanitizer:
     * - Strictly limited to http://, https://, and instagram:// schemes.
     * - Delegates http(s) URLs to InstagramPrivacyAndDmHelpers.sanitizeSingleUrl() so
     *   non-tracking params (?t=, ?s=, ?ref=, ?feature=, ?app=) and Meta auth paths stay intact.
     * - Handles # fragments before ? cleanly without corrupting SPA fragment routes.
     */
    public static String sanitizeIncomingUrlString(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty() || !isActive("sanitize_incoming_intents")) {
            return rawUrl;
        }
        String lower = rawUrl.toLowerCase(Locale.ROOT);
        boolean isHttp = lower.startsWith("http://") || lower.startsWith("https://");
        boolean isIgScheme = lower.startsWith("instagram://");
        if (!isHttp && !isIgScheme) {
            return rawUrl;
        }
        int hashIdx = rawUrl.indexOf('#');
        int qIdx = rawUrl.indexOf('?');
        if (qIdx < 0 || (hashIdx >= 0 && hashIdx < qIdx)) {
            return rawUrl;
        }
        if (isHttp) {
            String cleaned = InstagramPrivacyAndDmHelpers.sanitizeSingleUrl(rawUrl, true, false);
            if (cleaned != null && !cleaned.equals(rawUrl)) {
                InstagramSettings.recordLinkCleaned();
                return cleaned;
            }
            return rawUrl;
        }
        // instagram:// deep-link scheme: strip strictly known tracking keys only
        String base = rawUrl.substring(0, qIdx);
        String query = hashIdx >= 0 ? rawUrl.substring(qIdx + 1, hashIdx) : rawUrl.substring(qIdx + 1);
        String fragment = hashIdx >= 0 ? rawUrl.substring(hashIdx) : "";
        if (query.isEmpty()) {
            return base + fragment;
        }
        String[] parts = query.split("&");
        StringBuilder kept = new StringBuilder();
        boolean changed = false;
        for (String part : parts) {
            if (part.isEmpty()) {
                continue;
            }
            int eq = part.indexOf('=');
            String k = (eq >= 0 ? part.substring(0, eq) : part).toLowerCase(Locale.ROOT);
            if (IG_SCHEME_TRACKING_PARAMS.contains(k) || k.startsWith("utm_") || k.startsWith("ig_")) {
                changed = true;
                continue;
            }
            if (kept.length() > 0) {
                kept.append('&');
            }
            kept.append(part);
        }
        if (!changed) {
            return rawUrl;
        }
        InstagramSettings.recordLinkCleaned();
        return kept.length() == 0 ? (base + fragment) : (base + "?" + kept + fragment);
    }

    /** Cleans only embedded URLs inside multi-word prose (e.g. Intent.EXTRA_TEXT) without mutating non-URL text. */
    public static String sanitizeEmbeddedUrlsInText(String text) {
        if (text == null || text.isEmpty() || !isActive("sanitize_incoming_intents")) {
            return text;
        }
        String bounded = text.length() > 16_384 ? text.substring(0, 16_384) : text;
        Matcher m = EMBEDDED_URL_PATTERN.matcher(bounded);
        StringBuffer sb = new StringBuffer();
        boolean changed = false;
        while (m.find()) {
            String orig = m.group();
            String cleaned = sanitizeIncomingUrlString(orig);
            if (cleaned != null && !orig.equals(cleaned)) {
                changed = true;
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(cleaned != null ? cleaned : orig));
        }
        if (!changed) {
            return text;
        }
        m.appendTail(sb);
        if (text.length() > 16_384) {
            sb.append(text.substring(16_384));
        }
        return sb.toString();
    }

    public static void sanitizeIncomingIntent(Activity activity) {
        if (activity == null || !isActive("sanitize_incoming_intents")) {
            return;
        }
        sanitizeRawIntent(activity.getIntent());
    }

    public static void sanitizeRawIntent(Intent intent) {
        if (intent == null || !isActive("sanitize_incoming_intents")) {
            return;
        }
        try {
            Uri data = intent.getData();
            if (data != null) {
                String raw = data.toString();
                String clean = sanitizeIncomingUrlString(raw);
                if (clean != null && !clean.equals(raw)) {
                    String mimeType = intent.getType();
                    if (mimeType != null && !mimeType.isEmpty()) {
                        intent.setDataAndType(Uri.parse(clean), mimeType);
                    } else {
                        intent.setData(Uri.parse(clean));
                    }
                }
            }
            String sharedText = intent.getStringExtra(Intent.EXTRA_TEXT);
            if (sharedText != null && (sharedText.contains("://"))) {
                String cleanText = sanitizeEmbeddedUrlsInText(sharedText);
                if (cleanText != null && !cleanText.equals(sharedText)) {
                    intent.putExtra(Intent.EXTRA_TEXT, cleanText);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void onIgdsBannerSetBody(View banner, CharSequence body) {
        if (banner == null) {
            return;
        }
        boolean shouldHide = false;
        if (body != null && !InstagramSettings.isMasterPaused()) {
            String lower = body.toString().toLowerCase(Locale.ROOT);
            shouldHide = shouldDropWaveTQuickPromotion(lower)
                    || (isActive("hide_carrier_zero_rating_banners")
                    && (lower.contains("free mode") || lower.contains("zero rating") || lower.contains("miễn phí dữ liệu")))
                    || (isActive("hide_schools_prompts")
                    && (lower.contains("add your school") || lower.contains("join your school") || lower.contains("school community")))
                    || (isActive("hide_friend_map") && lower.contains("friend map"))
                    || (isActive("hide_boost_promote_upsells")
                    && (lower.contains("boost post") || lower.contains("boost this post")
                    || lower.contains("promote this post") || lower.contains("promote your post")))
                    || (isActive("hide_avatar_prompts")
                    && (lower.contains("create your avatar") || lower.contains("try avatars")));
        }
        if (shouldHide) {
            if (banner.getTag(TAG_WAVET_BANNER_VIS) == null) {
                banner.setTag(TAG_WAVET_BANNER_VIS, banner.getVisibility());
            }
            banner.setVisibility(View.GONE);
        } else {
            Object prev = banner.getTag(TAG_WAVET_BANNER_VIS);
            if (prev instanceof Integer) {
                banner.setVisibility((Integer) prev);
                banner.setTag(TAG_WAVET_BANNER_VIS, null);
            }
        }
    }

    // ── 11. Resume Reels After Scrolling ───────────────────────────────────────

    public static void onReelScrollOut(String reelId, int positionMs, int durationMs) {
        if (!isActive("resume_reels_after_scrolling") || reelId == null || reelId.isEmpty()) {
            return;
        }
        if (durationMs > 0 && durationMs < 5000) {
            return;
        }
        if (positionMs < 1000 || (durationMs > 0 && positionMs > durationMs - 1500)) {
            REEL_RESUME_POSITIONS_MS.remove(reelId);
            return;
        }
        REEL_RESUME_POSITIONS_MS.put(reelId, positionMs);
    }

    public static int getResumeReelPositionMs(String reelId) {
        if (!isActive("resume_reels_after_scrolling") || reelId == null || reelId.isEmpty()) {
            return 0;
        }
        Integer pos = REEL_RESUME_POSITIONS_MS.get(reelId);
        return pos != null && pos > 0 ? pos : 0;
    }

    // ── 12. Swipe Saved Reels Collection Sequentially ──────────────────────────

    public static boolean shouldKeepSavedReelsSequential() {
        return isActive("swipe_saved_reels");
    }

    // ── 13. Find the Reel You Came From (Atomic Immutable Snapshot) ────────────

    public static void rememberOriginReel(String creatorHandle, String reelId) {
        if (!isActive("find_reel_origin") || reelId == null || reelId.trim().isEmpty()) {
            return;
        }
        String normCreator = creatorHandle != null ? creatorHandle.trim().toLowerCase(Locale.ROOT) : "";
        PENDING_ORIGIN_REEL.set(new OriginReelState(normCreator, reelId.trim(), System.currentTimeMillis()));
    }

    public static String consumePendingOriginReel(String creatorHandle) {
        if (!isActive("find_reel_origin")) {
            return null;
        }
        OriginReelState st = PENDING_ORIGIN_REEL.get();
        if (st == null) {
            return null;
        }
        long ageMs = System.currentTimeMillis() - st.timestampMs;
        if (ageMs < 0L || ageMs > 120_000L) {
            PENDING_ORIGIN_REEL.compareAndSet(st, null);
            return null;
        }
        String norm = creatorHandle != null ? creatorHandle.trim().toLowerCase(Locale.ROOT) : "";
        if (!st.creatorHandle.isEmpty() && !norm.isEmpty() && !st.creatorHandle.equals(norm)) {
            return null;
        }
        return PENDING_ORIGIN_REEL.compareAndSet(st, null) ? st.reelId : null;
    }

    // ── 14–21. Reels & Stories Controls ────────────────────────────────────────

    public static boolean shouldHideReelAuthorCommentOverlay() {
        return isActive("hide_reel_author_comments");
    }

    public static boolean shouldHideReelsCommentBar() {
        return isActive("hide_reels_comment_bar");
    }

    public static boolean shouldHideReelsSaveButton() {
        return isActive("hide_reels_save_button");
    }

    public static boolean shouldHideLikeButtons() {
        return isActive("hide_like_buttons");
    }

    public static boolean shouldBlurReelBars() {
        return isActive("blur_reel_bars");
    }

    public static boolean shouldRestoreReelSwipeLeftProfile() {
        return isActive("swipe_left_reel_profile");
    }

    public static boolean shouldKeepStoryButtonsBelowCanvas() {
        return isActive("story_buttons_room");
    }

    public static void setCustomStoryTimestampStyle(String style) {
        if (style == null) {
            return;
        }
        String s = style.trim().toLowerCase(Locale.ROOT);
        if ("24h".equals(s) || "12h".equals(s) || "iso".equals(s) || "dual".equals(s)) {
            customStoryTimestampStyle = s;
        }
    }

    public static String getCustomStoryTimestampStyle() {
        return customStoryTimestampStyle;
    }

    public static String formatCustomStoryTimestamp(long epochSec) {
        if (!isActive("custom_story_timestamp_format") || epochSec <= 0L || epochSec > MAX_VALID_EPOCH_SEC) {
            return null;
        }
        Date d = new Date(epochSec * 1000L);
        String style = customStoryTimestampStyle;
        if ("12h".equals(style)) {
            return new SimpleDateFormat("h:mm a", Locale.US).format(d);
        }
        if ("iso".equals(style)) {
            return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(d);
        }
        if ("dual".equals(style)) {
            long ageMin = Math.max(0L, (System.currentTimeMillis() / 1000L - epochSec) / 60L);
            String rel = ageMin < 60L ? (ageMin + "m") : ((ageMin / 60L) + "h");
            return rel + " • " + new SimpleDateFormat("HH:mm", Locale.US).format(d);
        }
        return new SimpleDateFormat("HH:mm", Locale.US).format(d);
    }

    // ── 22–32. Dedicated Instagram 457 Surface Blockers (Tigon / JSON / QP) ────

    public static boolean shouldBlockWaveTNetworkPath(String lowerPath) {
        if (lowerPath == null || lowerPath.isEmpty()) {
            return false;
        }
        if (isActive("hide_friend_map")) {
            if (lowerPath.contains("friend_map") || lowerPath.contains("friendmap")
                    || lowerPath.contains("location_sharing/map")) {
                return true;
            }
        }
        if (isActive("hide_schools_prompts")) {
            if (lowerPath.contains("/schools/") || lowerPath.contains("school_directory")
                    || lowerPath.contains("campus_community")) {
                return true;
            }
        }
        if (isActive("block_ai_studio_characters")) {
            if (lowerPath.contains("aistudio") || lowerPath.contains("ai_studio")
                    || lowerPath.contains("ai_characters") || lowerPath.contains("ai_agent_thread")) {
                return true;
            }
        }
        if (isActive("block_genai_prompts")) {
            if (lowerPath.contains("/genai/") || lowerPath.contains("ai_sticker")
                    || lowerPath.contains("imagine_create") || lowerPath.contains("ai_rewrite")) {
                return true;
            }
        }
        if (isActive("hide_threads_crossposts")) {
            if (lowerPath.contains("text_feed/crosspost") || lowerPath.contains("barcelona_in_feed")
                    || lowerPath.contains("threads_feed_unit")) {
                return true;
            }
        }
        if (isActive("hide_boost_promote_upsells")) {
            if (lowerPath.contains("business/promote") || lowerPath.contains("ads/promote")
                    || lowerPath.contains("boost_post_upsell")) {
                return true;
            }
        }
        if (isActive("block_lead_gen_ad_forms")) {
            if (lowerPath.contains("lead_gen") || lowerPath.contains("leadads")
                    || lowerPath.contains("instant_form_ad")) {
                InstagramSettings.recordAdBlocked();
                return true;
            }
        }
        if (isActive("hide_fanclub_subscription_upsells")) {
            if (lowerPath.contains("fan_club/promo") || lowerPath.contains("fan_club/upsell")
                    || lowerPath.contains("creator_subscription_upsell")) {
                return true;
            }
        }
        if (isActive("hide_carrier_zero_rating_banners")) {
            if (lowerPath.contains("zr/token") || lowerPath.contains("zero_rating")
                    || lowerPath.contains("zero_balance") || lowerPath.contains("free_mode_banner")) {
                return true;
            }
        }
        if (isActive("hide_avatar_prompts")) {
            if (lowerPath.contains("avatars/nux") || lowerPath.contains("avatar_sticker_upsell")
                    || lowerPath.contains("avatar_profile_upsell")) {
                return true;
            }
        }
        if (isActive("disable_discover_people")) {
            if (lowerPath.contains("discover/ayml") || lowerPath.contains("discover/people")
                    || lowerPath.contains("discover/chaining")) {
                return true;
            }
        }
        if (isActive("explore_no_personalization")) {
            if (lowerPath.contains("discover/explore_interest_signals")
                    || lowerPath.contains("discover/personalization_feedback")) {
                return true;
            }
        }
        return false;
    }

    public static boolean shouldDropWaveTFeedUnitKey(String key) {
        if (key == null || key.isEmpty()) {
            return false;
        }
        if (isActive("hide_threads_crossposts")
                && ("threads_in_feed_unit".equals(key) || "barcelona_in_feed_unit".equals(key)
                || "text_post_app_unit".equals(key))) {
            return true;
        }
        if (isActive("block_ai_studio_characters")
                && ("ai_agent_netego".equals(key) || "ai_studio_unit".equals(key)
                || "ai_character_tray".equals(key))) {
            return true;
        }
        if (isActive("block_genai_prompts")
                && ("genai_in_feed_unit".equals(key) || "genai_sticker_nudge".equals(key)
                || "imagine_feed_unit".equals(key))) {
            return true;
        }
        if (isActive("hide_schools_prompts")
                && ("schools_upsell_unit".equals(key) || "school_netego".equals(key))) {
            return true;
        }
        if (isActive("hide_friend_map")
                && ("friend_map_unit".equals(key) || "friend_map_tray_unit".equals(key))) {
            return true;
        }
        if (isActive("hide_boost_promote_upsells")
                && ("boost_upsell_unit".equals(key) || "promote_post_netego".equals(key))) {
            return true;
        }
        if (isActive("block_lead_gen_ad_forms")
                && ("lead_gen_ad".equals(key) || "lead_form_unit".equals(key))) {
            InstagramSettings.recordAdBlocked();
            return true;
        }
        if (isActive("hide_fanclub_subscription_upsells")
                && ("fan_club_upsell".equals(key) || "subscription_promo_unit".equals(key))) {
            return true;
        }
        if (isActive("hide_avatar_prompts")
                && ("avatar_upsell_unit".equals(key) || "avatar_nux_card".equals(key))) {
            return true;
        }
        if (isActive("disable_discover_people")
                && ("discover_people".equals(key) || "suggested_users".equals(key)
                || "chaining_users".equals(key))) {
            return true;
        }
        return false;
    }

    public static boolean shouldDropWaveTQuickPromotion(String lowerTrigger) {
        if (lowerTrigger == null || lowerTrigger.isEmpty()) {
            return false;
        }
        if (isActive("hide_carrier_zero_rating_banners")
                && (lowerTrigger.contains("zero_rating") || lowerTrigger.contains("free_mode"))) {
            return true;
        }
        if (isActive("hide_schools_prompts")
                && (lowerTrigger.contains("school_directory") || lowerTrigger.contains("schools_upsell")
                || lowerTrigger.contains("ig_school_") || lowerTrigger.contains("add_school"))) {
            return true;
        }
        if (isActive("hide_friend_map") && lowerTrigger.contains("friend_map")) {
            return true;
        }
        if (isActive("hide_boost_promote_upsells")
                && (lowerTrigger.contains("boost_post") || lowerTrigger.contains("boost_upsell")
                || lowerTrigger.contains("promote_post"))) {
            return true;
        }
        if (isActive("hide_fanclub_subscription_upsells")
                && (lowerTrigger.contains("fan_club") || lowerTrigger.contains("creator_subscription"))) {
            return true;
        }
        if (isActive("hide_avatar_prompts")
                && (lowerTrigger.contains("avatar_nux") || lowerTrigger.contains("avatar_upsell")
                || lowerTrigger.contains("create_avatar"))) {
            return true;
        }
        if (isActive("block_genai_prompts")
                && (lowerTrigger.contains("genai") || lowerTrigger.contains("imagine_create")
                || lowerTrigger.contains("meta_ai_imagine"))) {
            return true;
        }
        if (isActive("block_ai_studio_characters")
                && (lowerTrigger.contains("ai_studio") || lowerTrigger.contains("ai_character"))) {
            return true;
        }
        return false;
    }

    // ── 33–42. Appearance, Menu, Search, Reels Interest, Presence & Upload ─────

    public static boolean shouldApplyAmbientFeedGlow() {
        return isActive("ambient_light_feed_glow");
    }

    public static void applyAmbientBackdrop(View view) {
        if (view == null || Build.VERSION.SDK_INT < 21) {
            return;
        }
        try {
            if (isActive("ambient_light_feed_glow")) {
                if (view.getTag(TAG_WAVET_ORIG_ELEV) == null) {
                    view.setTag(TAG_WAVET_ORIG_ELEV, view.getElevation());
                }
                view.setElevation(Math.max(view.getElevation(), 6f));
            } else {
                Object prev = view.getTag(TAG_WAVET_ORIG_ELEV);
                if (prev instanceof Float) {
                    view.setElevation((Float) prev);
                    view.setTag(TAG_WAVET_ORIG_ELEV, null);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void setCustomLikeAnimationMode(String mode) {
        if (mode == null) {
            return;
        }
        String m = mode.trim().toLowerCase(Locale.ROOT);
        if ("classic".equals(m) || "minimal_pulse".equals(m) || "accent_glow".equals(m) || "instant_none".equals(m)) {
            customLikeAnimationMode = m;
        }
    }

    public static String resolveCustomLikeAnimationMode() {
        if (!isActive("custom_like_animation")) {
            return "default";
        }
        return customLikeAnimationMode;
    }

    public static boolean shouldShowSaveInPostMenu() {
        return isActive("save_in_post_menu");
    }

    public static boolean shouldKeepOverflowMenuOption(String optionName) {
        if (!isActive("customize_three_dot_menu") || optionName == null) {
            return true;
        }
        String lower = optionName.trim().toLowerCase(Locale.ROOT);
        return !HIDDEN_OVERFLOW_DEFAULTS.contains(lower);
    }

    public static int getOverflowOptionPriority(String optionName) {
        if (!isActive("customize_three_dot_menu") || optionName == null) {
            return 100;
        }
        String lower = optionName.trim().toLowerCase(Locale.ROOT);
        if (lower.contains("save") || lower.contains("bookmark")) return 10;
        if (lower.contains("copy") || lower.contains("link")) return 20;
        if (lower.contains("not_interested") || lower.contains("mute")) return 30;
        return 100;
    }

    public static int expandRecentSearchLimit(int defaultLimit) {
        if (!isActive("show_all_recent_searches")) {
            return defaultLimit;
        }
        return Math.max(defaultLimit, 100);
    }

    public static boolean markReelTopicNotInterested(String topicOrAuthor) {
        if (!isActive("reels_interest_quick_controls") || topicOrAuthor == null) {
            return false;
        }
        String norm = topicOrAuthor.trim().toLowerCase(Locale.ROOT);
        if (norm.startsWith("@")) {
            norm = norm.substring(1);
        }
        if (norm.isEmpty()) {
            return false;
        }
        synchronized (MUTED_REEL_TOPICS) {
            if (MUTED_REEL_TOPICS.size() >= MAX_MUTED_TOPICS) {
                return false;
            }
            MUTED_REEL_TOPICS.add(norm);
            return true;
        }
    }

    public static boolean isMutedReelTopicOrAuthor(String author, String caption) {
        if (!isActive("reels_interest_quick_controls") || MUTED_REEL_TOPICS.isEmpty()) {
            return false;
        }
        String a = author != null ? author.trim().toLowerCase(Locale.ROOT) : "";
        if (a.startsWith("@")) {
            a = a.substring(1);
        }
        String c = caption != null ? caption.toLowerCase(Locale.ROOT) : "";
        synchronized (MUTED_REEL_TOPICS) {
            for (String rule : MUTED_REEL_TOPICS) {
                if ((!a.isEmpty() && a.equals(rule)) || (!c.isEmpty() && c.contains(rule))) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void setActiveNowThresholdSeconds(int seconds) {
        activeNowThresholdSeconds = Math.max(30, Math.min(seconds, 900));
    }

    public static int getActiveNowThresholdSeconds() {
        return activeNowThresholdSeconds;
    }

    public static String formatExactActiveStatus(long lastActiveEpochSec, long nowEpochSec) {
        if (!isActive("exact_last_active_indicator") || lastActiveEpochSec <= 0L) {
            return null;
        }
        long diffSec = Math.max(0L, nowEpochSec - lastActiveEpochSec);
        if (diffSec <= activeNowThresholdSeconds) {
            return InstagramI18n.t("Đang hoạt động", "Active now");
        }
        if (diffSec < 3600L) {
            return (diffSec / 60L) + "m";
        }
        if (diffSec < 86400L) {
            return (diffSec / 3600L) + "h";
        }
        return (diffSec / 86400L) + "d";
    }

    public static boolean shouldBlockSecondaryDoubleTap(String surface) {
        if (!isActive("disable_comment_dm_double_tap")) {
            return false;
        }
        if (surface == null) {
            return true;
        }
        String s = surface.toLowerCase(Locale.ROOT);
        return s.contains("comment") || s.contains("direct") || s.contains("message") || s.contains("dm");
    }

    public static int preserveHighFpsClipMetadata(int requestedValue, boolean isFps) {
        if (!isActive("upload_video_60fps_bitrate")) {
            return requestedValue;
        }
        if (isFps) {
            return Math.max(requestedValue, 60);
        }
        return Math.max(requestedValue, 12_000_000);
    }

    // ── Live Reversible Activity View-Tree Pass (Zero Hardcoded 0x7f Hex IDs) ──

    private static String cachedEntryName(Activity act, int id) {
        if (id == View.NO_ID || id <= 0) {
            return "";
        }
        String cached = ENTRY_NAME_CACHE.get(id);
        if (cached != null) {
            return cached;
        }
        String resolved = "";
        try {
            String n = act.getResources().getResourceEntryName(id);
            if (n != null) {
                resolved = n.toLowerCase(Locale.ROOT);
            }
        } catch (Throwable ignored) {
        }
        if (ENTRY_NAME_CACHE.size() < MAX_ENTRY_NAME_CACHE) {
            ENTRY_NAME_CACHE.put(id, resolved);
        }
        return resolved;
    }

    private static void applyReversibleGone(View v, boolean hide) {
        if (hide) {
            if (v.getTag(TAG_WAVET_ORIG_VIS) == null) {
                v.setTag(TAG_WAVET_ORIG_VIS, v.getVisibility());
            }
            v.setVisibility(View.GONE);
        } else {
            Object prev = v.getTag(TAG_WAVET_ORIG_VIS);
            if (prev instanceof Integer) {
                v.setVisibility((Integer) prev);
                v.setTag(TAG_WAVET_ORIG_VIS, null);
            }
        }
    }

    private static void applyReversibleBackground(View v, Drawable overrideDrawable, Integer overrideColor) {
        if (overrideDrawable != null || overrideColor != null) {
            if (v.getTag(TAG_WAVET_ORIG_BG) == null) {
                Drawable orig = v.getBackground();
                v.setTag(TAG_WAVET_ORIG_BG, orig != null ? orig : SENTINEL_NULL_BG);
            }
            if (overrideDrawable != null) {
                v.setBackground(overrideDrawable);
            } else {
                v.setBackgroundColor(overrideColor);
            }
        } else {
            Object prev = v.getTag(TAG_WAVET_ORIG_BG);
            if (prev != null) {
                v.setBackground(prev == SENTINEL_NULL_BG ? null : (Drawable) prev);
                v.setTag(TAG_WAVET_ORIG_BG, null);
            }
        }
    }

    public static void applyWaveTActivityDecor(final Activity act) {
        if (act == null || act.isFinishing() || act.isDestroyed()) {
            return;
        }
        final View decor = act.getWindow() != null ? act.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) {
            return;
        }
        final boolean hideLikes = isActive("hide_like_buttons");
        final boolean hideReelSave = isActive("hide_reels_save_button");
        final boolean hideReelCommentBar = isActive("hide_reels_comment_bar");
        final boolean hideReelAuthorNote = isActive("hide_reel_author_comments");
        final boolean storyRoom = isActive("story_buttons_room");
        final boolean blurBars = isActive("blur_reel_bars");
        final boolean flattenTheme = isActive("dm_chat_theme_override");
        final boolean hideZeroBanner = isActive("hide_carrier_zero_rating_banners");
        final boolean hideHiddenReq = isActive("hide_hidden_requests_row");
        final boolean hideCallBtns = isActive("hide_chat_call_buttons");
        final String likeAnimMode = resolveCustomLikeAnimationMode();
        final boolean customLike = !"default".equals(likeAnimMode);
        final boolean anyActive = hideLikes || hideReelSave || hideReelCommentBar || hideReelAuthorNote
                || storyRoom || blurBars || flattenTheme || hideZeroBanner || hideHiddenReq
                || hideCallBtns || customLike;
        final boolean wasDirty = Boolean.TRUE.equals(decor.getTag(TAG_WAVET_DECOR_DIRTY));
        if (!anyActive && !wasDirty) {
            return;
        }
        decor.setTag(TAG_WAVET_DECOR_DIRTY, anyActive ? Boolean.TRUE : null);
        decor.post(() -> {
            if (act.isFinishing() || act.isDestroyed()) {
                return;
            }
            try {
                walkWaveTDecor(act, (ViewGroup) decor, hideLikes, hideReelSave, hideReelCommentBar,
                        hideReelAuthorNote, storyRoom, blurBars, flattenTheme, hideZeroBanner,
                        hideHiddenReq, hideCallBtns, likeAnimMode, 0);
            } catch (Throwable ignored) {
            }
        });
    }

    private static void walkWaveTDecor(
            Activity act, ViewGroup root, boolean hideLikes, boolean hideReelSave,
            boolean hideReelCommentBar, boolean hideReelAuthorNote, boolean storyRoom,
            boolean blurBars, boolean flattenTheme, boolean hideZeroBanner,
            boolean hideHiddenReq, boolean hideCallBtns, String likeAnimMode, int depth) {
        if (root == null || depth > MAX_DECOR_DEPTH) {
            return;
        }
        int count = root.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = root.getChildAt(i);
            if (child == null) {
                continue;
            }
            String entry = cachedEntryName(act, child.getId());
            boolean isLikeView = entry.equals("row_feed_button_like") || entry.equals("like_button")
                    || entry.contains("clips_like_button") || entry.equals("toolbar_like_button");
            boolean isSaveView = entry.contains("clips_save_button") || entry.equals("row_feed_button_save");
            boolean isReelCommentBar = entry.contains("clips_comment_bar") || entry.contains("clips_inline_comment_composer");
            boolean isReelAuthorNote = entry.contains("clips_author_comment") || entry.contains("pinned_comment_overlay");
            boolean isHiddenReqRow = entry.contains("pending_threads_spam") || entry.contains("hidden_requests_row");
            boolean isZeroBanner = entry.contains("zero_rating_banner") || entry.contains("free_mode_banner");
            boolean isCallBtn = entry.contains("direct_thread_header_call") || entry.equals("video_call_button")
                    || entry.equals("audio_call_button");

            if (isLikeView || isSaveView || isReelCommentBar || isReelAuthorNote
                    || isHiddenReqRow || isZeroBanner || isCallBtn) {
                boolean shouldHide = (isLikeView && hideLikes)
                        || (isSaveView && hideReelSave)
                        || (isReelCommentBar && hideReelCommentBar)
                        || (isReelAuthorNote && hideReelAuthorNote)
                        || (isHiddenReqRow && hideHiddenReq)
                        || (isZeroBanner && hideZeroBanner)
                        || (isCallBtn && hideCallBtns);
                applyReversibleGone(child, shouldHide);
                if (isLikeView && !shouldHide) {
                    if (!"default".equals(likeAnimMode)) {
                        child.setTag(TAG_WAVET_LIKE_PRESET, likeAnimMode);
                        if ("instant_none".equals(likeAnimMode)) {
                            child.animate().cancel();
                            child.setScaleX(1f);
                            child.setScaleY(1f);
                        }
                    } else if (child.getTag(TAG_WAVET_LIKE_PRESET) != null) {
                        child.setTag(TAG_WAVET_LIKE_PRESET, null);
                    }
                }
                if (shouldHide) {
                    continue;
                }
            } else if (child.getTag(TAG_WAVET_ORIG_VIS) != null) {
                applyReversibleGone(child, false);
            }

            if (entry.contains("reel_viewer_media_container")) {
                if (storyRoom) {
                    int bottomPad = (int) (56f * act.getResources().getDisplayMetrics().density);
                    if (child.getTag(TAG_WAVET_ORIG_PAD_BOT) == null) {
                        child.setTag(TAG_WAVET_ORIG_PAD_BOT, child.getPaddingBottom());
                    }
                    if (child.getPaddingBottom() < bottomPad) {
                        child.setPadding(child.getPaddingLeft(), child.getPaddingTop(), child.getPaddingRight(), bottomPad);
                    }
                } else {
                    Object prevPad = child.getTag(TAG_WAVET_ORIG_PAD_BOT);
                    if (prevPad instanceof Integer) {
                        child.setPadding(child.getPaddingLeft(), child.getPaddingTop(), child.getPaddingRight(), (Integer) prevPad);
                        child.setTag(TAG_WAVET_ORIG_PAD_BOT, null);
                    }
                }
            }

            if (entry.contains("clips_viewer_letterbox")) {
                if (blurBars) {
                    GradientDrawable gd = new GradientDrawable(
                            GradientDrawable.Orientation.TOP_BOTTOM,
                            new int[]{0xFF0A0F1A, 0xFF05070D, 0xFF0A0F1A});
                    applyReversibleBackground(child, gd, null);
                } else {
                    applyReversibleBackground(child, null, null);
                }
            } else if (entry.contains("thread_background") || entry.contains("direct_thread_theme_bg")) {
                if (flattenTheme) {
                    applyReversibleBackground(child, null, 0xFF000000);
                } else {
                    applyReversibleBackground(child, null, null);
                }
            } else if (child.getTag(TAG_WAVET_ORIG_BG) != null) {
                applyReversibleBackground(child, null, null);
            }

            if (child instanceof ViewGroup) {
                walkWaveTDecor(act, (ViewGroup) child, hideLikes, hideReelSave, hideReelCommentBar,
                        hideReelAuthorNote, storyRoom, blurBars, flattenTheme, hideZeroBanner,
                        hideHiddenReq, hideCallBtns, likeAnimMode, depth + 1);
            }
        }
    }
}

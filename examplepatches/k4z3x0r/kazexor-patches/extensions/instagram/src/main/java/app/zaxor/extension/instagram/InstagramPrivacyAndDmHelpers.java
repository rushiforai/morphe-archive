package app.zaxor.extension.instagram;

import android.app.Activity;
import android.content.ClipData;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.ClipboardManager;
import android.util.Base64;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;

import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Privacy, Ghost Mode, Share-Link Sanitization, External Browser Guard, and DM helpers for Instagram X0R.
 *
 * Security hardening:
 * - MARK_READ_AFTER_REPLY uses a 1500ms one-shot window so Ghost DM Seen never gets stuck off.
 * - unwrapAndValidateExternalUrl strictly parses via java.net.URI, matches exact host l.instagram.com /
 *   lm.instagram.com with strict query-key parsing (max 2 hops), enforces lowercase http/https + non-empty
 *   host + zero control chars, and launches with Intent.CATEGORY_BROWSABLE excluding Instagram itself.
 */
public final class InstagramPrivacyAndDmHelpers {
    private static final int MAX_LOCAL_SEEN_IDS = 512;
    private static final long REPLY_READ_WINDOW_MS = 1500L;

    private static final Map<String, Boolean> LOCAL_SEEN_ITEMS =
            Collections.synchronizedMap(new LinkedHashMap<String, Boolean>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                    return size() > MAX_LOCAL_SEEN_IDS;
                }
            });

    private static final Object REPLY_WINDOW_LOCK = new Object();
    private static volatile long markReadAfterReplyUntilElapsedMs = 0L;
    private static volatile long tigonReadPermitUntilElapsedMs = 0L;
    private static volatile long skipReplyLayoutScrollUntilMs = 0L;
    private static volatile Object cachedIdlePresenceStatus = null;

    // KeepInChat: weak-identity map immune to Kotlin data-class hashCode()/equals() mutation during deserialization
    private static final class WeakIdentityKey extends WeakReference<Object> {
        final int identityHash;

        WeakIdentityKey(Object referent, ReferenceQueue<Object> queue) {
            super(referent, queue);
            this.identityHash = System.identityHashCode(referent);
        }

        @Override
        public int hashCode() {
            return identityHash;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof WeakIdentityKey)) {
                return false;
            }
            Object a = get();
            Object b = ((WeakIdentityKey) other).get();
            return a != null && a == b;
        }
    }

    private static final ReferenceQueue<Object> KEPT_VISUAL_QUEUE = new ReferenceQueue<>();
    private static final Map<WeakIdentityKey, String> KEPT_VISUAL_MODES = new HashMap<>();
    private static volatile String observedViewerId = null;
    private static volatile boolean multipleViewersObserved = false;

    private static void expungeKeptVisualModesLocked() {
        Reference<?> ref;
        while ((ref = KEPT_VISUAL_QUEUE.poll()) != null) {
            KEPT_VISUAL_MODES.remove(ref);
        }
    }

    private static final Pattern URL_PATTERN = Pattern.compile("https?://[^\\s<>\"'\\)\\]]+", Pattern.CASE_INSENSITIVE);
    private static final Set<String> GLOBAL_TRACKING_PARAMS = new HashSet<>();
    private static final Set<String> IG_TRACKING_PARAMS = new HashSet<>();
    private static final Set<String> REAL_FOUR_LETTER_PARAMS = new HashSet<>(Arrays.asList(
            "page", "type", "size", "lang", "mode", "code", "sort", "view", "feed", "item",
            "user", "from", "next", "prev", "open", "show", "play", "mute", "time", "loop",
            "auto", "list", "post", "reel", "clip", "chat", "note", "link", "name", "text",
            "tags", "hash", "date", "year", "step", "part", "tabs", "menu", "card", "grid",
            "dark", "zoom", "crop", "copy", "save", "send", "edit", "poll", "quiz", "live",
            "shop", "cart", "info", "help", "home", "more", "back", "last", "host", "path",
            "dest", "data", "form", "kind", "role", "rank", "term", "slug", "uuid", "file"
    ));
    private static final Set<String> INTERNAL_META_DOMAINS = new HashSet<>(Arrays.asList(
            "instagram.com", "instagr.am", "ig.me", "facebook.com", "fb.com", "fb.me",
            "fb.watch", "messenger.com", "meta.com", "threads.net", "threads.com",
            "fbcdn.net", "cdninstagram.com", "fbsbx.com", "metapay.com", "facebookpay.com",
            "whatsapp.com", "wa.me", "meta.ai"
    ));

    static {
        // Universal marketing trackers safe to strip across all domains
        GLOBAL_TRACKING_PARAMS.add("fbclid");
        GLOBAL_TRACKING_PARAMS.add("gclid");
        GLOBAL_TRACKING_PARAMS.add("dclid");
        GLOBAL_TRACKING_PARAMS.add("msclkid");
        GLOBAL_TRACKING_PARAMS.add("yclid");
        GLOBAL_TRACKING_PARAMS.add("mc_cid");
        GLOBAL_TRACKING_PARAMS.add("mc_eid");
        GLOBAL_TRACKING_PARAMS.add("mkt_tok");
        GLOBAL_TRACKING_PARAMS.add("_hsenc");
        GLOBAL_TRACKING_PARAMS.add("_hsmi");
        GLOBAL_TRACKING_PARAMS.add("utm_source");
        GLOBAL_TRACKING_PARAMS.add("utm_medium");
        GLOBAL_TRACKING_PARAMS.add("utm_campaign");
        GLOBAL_TRACKING_PARAMS.add("utm_content");
        GLOBAL_TRACKING_PARAMS.add("utm_term");
        GLOBAL_TRACKING_PARAMS.add("ref_src");
        GLOBAL_TRACKING_PARAMS.add("ref_url");
        // Instagram-specific share & session tracking params
        IG_TRACKING_PARAMS.add("igsh");
        IG_TRACKING_PARAMS.add("igshid");
        IG_TRACKING_PARAMS.add("igsi");
        IG_TRACKING_PARAMS.add("stkn");
        IG_TRACKING_PARAMS.add("ig_rid");
        IG_TRACKING_PARAMS.add("ig_mid");
        IG_TRACKING_PARAMS.add("si");
    }

    private InstagramPrivacyAndDmHelpers() {
    }

    private static long nowElapsed() {
        try {
            return SystemClock.elapsedRealtime();
        } catch (Throwable ignored) {
            return System.currentTimeMillis();
        }
    }

    // ── 1. Ghost Mode Checks ───────────────────────────────────────────────────

    public static boolean isStorySeenHidden() {
        return InstagramSettings.isActive(InstagramPatchFeature.GHOST_STORIES);
    }

    /**
     * Mutation-layer DM seen gate: consumes at most ONE reply-triggered permit within 1500ms
     * and arms a single paired Tigon pass so unrelated threads never leak read receipts.
     */
    public static boolean isDmSeenHidden() {
        if (!InstagramSettings.isActive(InstagramPatchFeature.GHOST_DM_SEEN)) {
            return false;
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.MARK_READ_AFTER_REPLY)) {
            long now = nowElapsed();
            synchronized (REPLY_WINDOW_LOCK) {
                long until = markReadAfterReplyUntilElapsedMs;
                if (until > 0L) {
                    markReadAfterReplyUntilElapsedMs = 0L;
                    if (now <= until) {
                        tigonReadPermitUntilElapsedMs = now + REPLY_READ_WINDOW_MS;
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * Network (Tigon)-layer DM seen gate: consumes at most ONE paired reply permit within 1500ms.
     */
    public static boolean isDmSeenHiddenForNetwork() {
        if (!InstagramSettings.isActive(InstagramPatchFeature.GHOST_DM_SEEN)) {
            return false;
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.MARK_READ_AFTER_REPLY)) {
            long now = nowElapsed();
            synchronized (REPLY_WINDOW_LOCK) {
                long tUntil = tigonReadPermitUntilElapsedMs;
                if (tUntil > 0L) {
                    tigonReadPermitUntilElapsedMs = 0L;
                    if (now <= tUntil) {
                        return false;
                    }
                }
                long mUntil = markReadAfterReplyUntilElapsedMs;
                if (mUntil > 0L) {
                    markReadAfterReplyUntilElapsedMs = 0L;
                    if (now <= mUntil) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public static boolean isVisualSeenHidden() {
        if (InstagramSettings.isActive(InstagramPatchFeature.GHOST_DM_VISUAL_MEDIA)) {
            InstagramSettings.recordGhostBlocked();
            return true;
        }
        return false;
    }

    public static boolean isTypingHidden() {
        return InstagramSettings.isActive(InstagramPatchFeature.GHOST_TYPING);
    }

    public static boolean isInstantsSeenHidden() {
        return InstagramSettings.isActive(InstagramPatchFeature.GHOST_INSTANTS);
    }

    public static boolean isScreenshotHidden() {
        return InstagramSettings.isActive(InstagramPatchFeature.BLOCK_SCREENSHOT_DETECTION);
    }

    public static boolean isDisappearingSwipeBlocked() {
        return InstagramSettings.isActive(InstagramPatchFeature.DISABLE_DISAPPEARING_SWIPE);
    }

    /**
     * One-sided Active Status spoof inside PresenceWriteRequest.<init>:
     * rewrites PresenceStatus.ACTIVE to PresenceStatus.IDLE while leaving incoming presence intact.
     */
    public static Object spoofPresenceStatus(Object status) {
        if (status == null || !InstagramSettings.isActive(InstagramPatchFeature.GHOST_ONLINE_STATUS)) {
            return status;
        }
        try {
            if (status instanceof Enum && "ACTIVE".equals(((Enum<?>) status).name())) {
                Object idle = cachedIdlePresenceStatus;
                if (idle != null && idle.getClass() == status.getClass()) {
                    InstagramSettings.recordGhostBlocked();
                    return idle;
                }
                for (Field f : status.getClass().getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers()) && f.getType() == status.getClass()) {
                        f.setAccessible(true);
                        Object val = f.get(null);
                        if (val instanceof Enum && "IDLE".equals(((Enum<?>) val).name())) {
                            cachedIdlePresenceStatus = val;
                            InstagramSettings.recordGhostBlocked();
                            return val;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return status;
    }

    /**
     * Suppresses viewer/guest live heartbeat calls inside IgLiveHeartbeatManager.
     */
    public static boolean shouldHoldLiveHeartbeat(String broadcastId) {
        if (InstagramSettings.isActive(InstagramPatchFeature.GHOST_LIVE)) {
            InstagramSettings.recordGhostBlocked();
            return true;
        }
        return false;
    }

    // ── 1b. KeepInChat (View Once / Disappearing Visual Media Unlimited Replay) ─

    public static String rewriteVisualMediaViewMode(String viewMode, Object visualMedia) {
        if (viewMode == null || visualMedia == null) {
            return viewMode;
        }
        boolean keep = InstagramSettings.isActive(InstagramPatchFeature.MAKE_EPHEMERAL_PERMANENT);
        if (!keep) {
            return viewMode;
        }
        if ("once".equals(viewMode) || "replayable".equals(viewMode)) {
            synchronized (KEPT_VISUAL_MODES) {
                expungeKeptVisualModesLocked();
                KEPT_VISUAL_MODES.put(new WeakIdentityKey(visualMedia, KEPT_VISUAL_QUEUE), viewMode);
            }
            InstagramSettings.recordGhostBlocked();
            return "permanent";
        }
        return viewMode;
    }

    public static String restoreStoredViewMode(String currentMode, Object visualMedia) {
        if (visualMedia == null) {
            return currentMode;
        }
        String orig;
        synchronized (KEPT_VISUAL_MODES) {
            expungeKeptVisualModesLocked();
            orig = KEPT_VISUAL_MODES.get(new WeakIdentityKey(visualMedia, null));
        }
        return orig != null ? orig : currentMode;
    }

    public static boolean isVisualMediaKept(Object visualMedia) {
        if (visualMedia == null) {
            return false;
        }
        synchronized (KEPT_VISUAL_MODES) {
            expungeKeptVisualModesLocked();
            return KEPT_VISUAL_MODES.containsKey(new WeakIdentityKey(visualMedia, null));
        }
    }

    // Patch-filled static bridges for Direct message ownership check (KeepInChat)
    public static boolean sentByYou(Object message) {
        return false;
    }

    public static String senderId(Object message) {
        return null;
    }

    public static String viewerId(Object reader) {
        return null;
    }

    public static Object visualMedia(Object message) {
        return null;
    }

    public static Object itemMedia(Object message) {
        return null;
    }

    public static void setViewMode(Object media, String mode) {
    }

    public static void onDirectMessageParsed(Object message, Object reader) {
        if (message == null) {
            return;
        }
        try {
            String viewer = reader != null ? viewerId(reader) : null;
            if (viewer != null && !viewer.isEmpty()) {
                String prev = observedViewerId;
                if (prev == null) {
                    observedViewerId = viewer;
                } else if (!prev.equals(viewer)) {
                    multipleViewersObserved = true;
                }
            }
            boolean isMine = sentByYou(message);
            if (!isMine) {
                String sender = senderId(message);
                String targetViewer = (viewer != null && !viewer.isEmpty())
                        ? viewer
                        : (!multipleViewersObserved ? observedViewerId : null);
                if (sender != null && !sender.isEmpty() && sender.equals(targetViewer)) {
                    isMine = true;
                }
            }
            if (!isMine) {
                if (visualMedia(message) == null && InstagramSettings.isActive(InstagramPatchFeature.SAVE_DELETED_DM_MESSAGES)) {
                    String sender = senderId(message);
                    String msgDump = message.toString();
                    if (msgDump != null && !msgDump.isEmpty()) {
                        String low = msgDump.toLowerCase(Locale.ROOT);
                        boolean ephemeral = low.contains("view_once") || low.contains("vanish") || low.contains("ephemeral");
                        InstagramWaveTSupersetHelpers.archiveIncomingDmMessage(
                                InstagramWaveODmProfileHelpers.getActiveThreadKey(),
                                "dm_" + Integer.toHexString(msgDump.hashCode()),
                                sender != null ? sender : "dm",
                                msgDump,
                                ephemeral);
                    }
                }
                return;
            }
            restoreIfKept(visualMedia(message));
            restoreIfKept(itemMedia(message));
        } catch (Throwable ignored) {
        }
    }

    private static void restoreIfKept(Object media) {
        if (media == null) {
            return;
        }
        String orig;
        synchronized (KEPT_VISUAL_MODES) {
            expungeKeptVisualModesLocked();
            orig = KEPT_VISUAL_MODES.remove(new WeakIdentityKey(media, null));
        }
        if (orig != null) {
            setViewMode(media, orig);
        }
    }

    public static void onDmReplySent() {
        if (InstagramSettings.isActive(InstagramPatchFeature.MARK_READ_AFTER_REPLY)) {
            synchronized (REPLY_WINDOW_LOCK) {
                markReadAfterReplyUntilElapsedMs = nowElapsed() + REPLY_READ_WINDOW_MS;
                tigonReadPermitUntilElapsedMs = 0L;
            }
        }
        markReplySentForScroll();
    }

    public static void markReplySentForScroll() {
        if (InstagramSettings.isActive(InstagramPatchFeature.KEEP_DM_SCROLL_POSITION)) {
            skipReplyLayoutScrollUntilMs = nowElapsed() + 2500L;
        }
    }

    public static void rememberSeenItem(String itemId) {
        if (itemId == null || itemId.isEmpty() || !InstagramSettings.isActive(InstagramPatchFeature.GHOST_DM_SEEN)) {
            return;
        }
        String clean = itemId;
        int dash = clean.indexOf('-');
        if (dash >= 0 && dash + 1 < clean.length()) {
            clean = clean.substring(dash + 1);
        }
        if (!clean.isEmpty()) {
            LOCAL_SEEN_ITEMS.put(clean, Boolean.TRUE);
        }
    }

    public static boolean isItemSeenLocally(String itemId) {
        if (itemId == null || itemId.isEmpty() || !InstagramSettings.isActive(InstagramPatchFeature.GHOST_DM_SEEN)) {
            return false;
        }
        return Boolean.TRUE.equals(LOCAL_SEEN_ITEMS.get(itemId));
    }

    // ── 2. Bidirectional FLAG_SECURE Arbitration ───────────────────────────────

    public static boolean shouldLiftScreenshotBlock() {
        if (InstagramSettings.isActive(InstagramPatchFeature.APP_BIOMETRIC_LOCK)
                && InstagramSettings.isAppLockSecureShieldEnabled()) {
            return false;
        }
        return InstagramSettings.isActive(InstagramPatchFeature.ALLOW_SCREENSHOTS);
    }

    public static void setWindowFlags(Window window, int flags, int mask) {
        if (window == null) {
            return;
        }
        int safeFlags = flags;
        int safeMask = mask;
        if (shouldLiftScreenshotBlock()) {
            safeFlags &= ~WindowManager.LayoutParams.FLAG_SECURE;
            safeMask &= ~WindowManager.LayoutParams.FLAG_SECURE;
        }
        window.setFlags(safeFlags, safeMask);
    }

    public static void addWindowFlags(Window window, int flags) {
        if (window == null) {
            return;
        }
        int safeFlags = flags;
        if (shouldLiftScreenshotBlock()) {
            safeFlags &= ~WindowManager.LayoutParams.FLAG_SECURE;
        }
        if (safeFlags != 0) {
            window.addFlags(safeFlags);
        }
    }

    public static void setSurfaceSecure(android.view.SurfaceView surfaceView, boolean isSecure) {
        if (surfaceView == null) {
            return;
        }
        if (isSecure && shouldLiftScreenshotBlock()) {
            surfaceView.setSecure(false);
            return;
        }
        surfaceView.setSecure(isSecure);
    }

    private static volatile boolean screenCbMethodsResolved;
    private static volatile java.lang.reflect.Method cachedRegScreenCaptureMethod;
    private static volatile java.lang.reflect.Method cachedAddScreenRecMethod;

    private static void ensureScreenCbMethods() {
        if (screenCbMethodsResolved) return;
        synchronized (InstagramPrivacyAndDmHelpers.class) {
            if (screenCbMethodsResolved) return;
            if (Build.VERSION.SDK_INT >= 34) {
                try {
                    Class<?> cbType = Class.forName("android.app.Activity$ScreenCaptureCallback");
                    cachedRegScreenCaptureMethod = android.app.Activity.class.getMethod(
                            "registerScreenCaptureCallback", java.util.concurrent.Executor.class, cbType);
                } catch (Throwable ignored) {}
            }
            if (Build.VERSION.SDK_INT >= 35) {
                try {
                    cachedAddScreenRecMethod = WindowManager.class.getMethod(
                            "addScreenRecordingCallback", java.util.concurrent.Executor.class, java.util.function.Consumer.class);
                } catch (Throwable ignored) {}
            }
            screenCbMethodsResolved = true;
        }
    }

    /** Intercepts Android 14+ Activity.registerScreenCaptureCallback via cached reflection (API 26 safe). */
    public static void registerScreenCaptureCallback(
            android.app.Activity activity,
            java.util.concurrent.Executor executor,
            Object callback
    ) {
        if (activity == null || executor == null || callback == null) {
            return;
        }
        if (isScreenshotHidden()) {
            InstagramSettings.recordGhostBlocked();
            return;
        }
        if (Build.VERSION.SDK_INT >= 34) {
            ensureScreenCbMethods();
            if (cachedRegScreenCaptureMethod != null) {
                try {
                    cachedRegScreenCaptureMethod.invoke(activity, executor, callback);
                } catch (Throwable ignored) {}
            }
        }
    }

    /** Intercepts Android 15+ WindowManager.addScreenRecordingCallback via cached reflection (API 26 safe). */
    public static int addScreenRecordingCallback(
            WindowManager wm,
            java.util.concurrent.Executor executor,
            java.util.function.Consumer<Integer> listener
    ) {
        if (wm == null || executor == null || listener == null) {
            return 0;
        }
        if (isScreenshotHidden()) {
            InstagramSettings.recordGhostBlocked();
            return 0;
        }
        if (Build.VERSION.SDK_INT >= 35) {
            ensureScreenCbMethods();
            if (cachedAddScreenRecMethod != null) {
                try {
                    Object res = cachedAddScreenRecMethod.invoke(wm, executor, listener);
                    return res instanceof Integer ? (Integer) res : 0;
                } catch (Throwable ignored) {}
            }
        }
        return 0;
    }

    // ── 3. Share-Link Sanitizer & Custom Domain Rewriter ───────────────────────

    public static String cleanLinkText(String input) {
        if (input == null || input.isEmpty() || InstagramSettings.isMasterPaused()) {
            return input;
        }
        boolean strip = InstagramSettings.isActive(InstagramPatchFeature.SANITIZE_SHARE_LINKS);
        boolean rewriteDomain = InstagramSettings.isActive(InstagramPatchFeature.CUSTOM_SHARING_DOMAIN);
        if (!strip && !rewriteDomain) {
            return input;
        }
        Matcher m = URL_PATTERN.matcher(input);
        StringBuffer sb = new StringBuffer();
        boolean changed = false;
        while (m.find()) {
            String orig = m.group();
            String cleaned = sanitizeSingleUrl(orig, strip, rewriteDomain);
            if (!orig.equals(cleaned)) {
                changed = true;
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(cleaned));
        }
        if (!changed) {
            return input;
        }
        m.appendTail(sb);
        InstagramSettings.recordLinkCleaned();
        return sb.toString();
    }

    private static boolean isInstagramHost(String baseUrl) {
        try {
            URI u = new URI(baseUrl);
            String h = u.getHost();
            if (h == null) {
                return false;
            }
            String low = h.toLowerCase(Locale.US);
            return low.equals("instagram.com") || low.endsWith(".instagram.com")
                    || low.equals("instagr.am") || low.equals("ig.me");
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Detects IG 450+ rotating 4-lowercase-letter base64 share IDs (e.g. ?abcd=MTIzNDU2Nzg5MA==)
     * whose decoded bytes are 8-24 alphanumeric ASCII characters.
     */
    public static boolean isRotatingShareId(String key, String value) {
        if (key == null || value == null || key.length() != 4 || value.length() < 8 || value.length() > 40) {
            return false;
        }
        for (int i = 0; i < 4; i++) {
            char c = key.charAt(i);
            if (c < 'a' || c > 'z') {
                return false;
            }
        }
        if (REAL_FOUR_LETTER_PARAMS.contains(key)) {
            return false;
        }
        try {
            String unescaped = URLDecoder.decode(value, "UTF-8");
            byte[] decoded = decodeBase64Flexible(unescaped);
            if (decoded == null || decoded.length < 8 || decoded.length > 24) {
                return false;
            }
            for (byte b : decoded) {
                int ch = b & 0xFF;
                boolean ok = (ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9');
                if (!ok) {
                    return false;
                }
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static byte[] decodeBase64Flexible(String raw) {
        if (raw == null || raw.isEmpty()) {
            return null;
        }
        try {
            byte[] b = Base64.decode(raw, Base64.URL_SAFE);
            if (b != null && b.length > 0) {
                return b;
            }
        } catch (Throwable ignored) {
        }
        try {
            return java.util.Base64.getUrlDecoder().decode(raw);
        } catch (Throwable ignored) {
        }
        try {
            return java.util.Base64.getDecoder().decode(raw);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static String sanitizeSingleUrl(String url, boolean stripTrackers, boolean applyCustomDomain) {
        if (url == null || url.isEmpty()) {
            return url;
        }
        String result = url;
        int hashIdx = result.indexOf('#');
        String fragment = "";
        if (hashIdx >= 0) {
            fragment = result.substring(hashIdx);
            result = result.substring(0, hashIdx);
        }

        int qIdx = result.indexOf('?');
        String base = qIdx >= 0 ? result.substring(0, qIdx) : result;
        String query = qIdx >= 0 ? result.substring(qIdx + 1) : "";
        boolean igHost = isInstagramHost(base);
        String lowerBase = base.toLowerCase(Locale.US);
        boolean isIgAuthPath = igHost && (lowerBase.contains("/accounts/") || lowerBase.contains("/challenge/")
                || lowerBase.contains("/oauth/") || lowerBase.contains("/consent/")
                || lowerBase.contains("/session/") || lowerBase.contains("/two_factor")
                || lowerBase.contains("/login") || lowerBase.contains("/logout"));

        if (applyCustomDomain && !isIgAuthPath) {
            String customDomain = InstagramSettings.getCustomShareDomain();
            if (customDomain != null && !customDomain.isEmpty()) {
                if (lowerBase.startsWith("https://www.instagram.com/")) {
                    base = "https://" + customDomain + base.substring("https://www.instagram.com".length());
                } else if (lowerBase.startsWith("https://instagram.com/")) {
                    base = "https://" + customDomain + base.substring("https://instagram.com".length());
                } else if (lowerBase.startsWith("http://www.instagram.com/")) {
                    base = "https://" + customDomain + base.substring("http://www.instagram.com".length());
                } else if (lowerBase.startsWith("http://instagram.com/")) {
                    base = "https://" + customDomain + base.substring("http://instagram.com".length());
                }
            }
        }

        if (stripTrackers && !query.isEmpty() && !isIgAuthPath) {
            boolean isXHost = lowerBase.startsWith("https://x.com/") || lowerBase.startsWith("http://x.com/")
                    || lowerBase.startsWith("https://twitter.com/") || lowerBase.startsWith("http://twitter.com/")
                    || lowerBase.startsWith("https://www.twitter.com/") || lowerBase.startsWith("https://mobile.twitter.com/");
            boolean isSiTrackerHost = igHost
                    || lowerBase.startsWith("https://youtube.com/") || lowerBase.startsWith("https://www.youtube.com/")
                    || lowerBase.startsWith("https://m.youtube.com/") || lowerBase.startsWith("https://youtu.be/")
                    || lowerBase.startsWith("https://open.spotify.com/")
                    || lowerBase.startsWith("https://threads.net/") || lowerBase.startsWith("https://www.threads.net/")
                    || lowerBase.startsWith("https://threads.com/") || lowerBase.startsWith("https://www.threads.com/");
            StringBuilder kept = new StringBuilder();
            String[] parts = query.split("&");
            for (String part : parts) {
                if (part.isEmpty()) {
                    continue;
                }
                int eq = part.indexOf('=');
                String key = (eq >= 0 ? part.substring(0, eq) : part).toLowerCase(Locale.US);
                String val = eq >= 0 ? part.substring(eq + 1) : "";
                boolean stripKey = GLOBAL_TRACKING_PARAMS.contains(key) || key.startsWith("utm_")
                        || (igHost && (IG_TRACKING_PARAMS.contains(key) || key.startsWith("ig_") || "ref".equals(key) || isRotatingShareId(key, val)))
                        || (isXHost && ("s".equals(key) || "t".equals(key)))
                        || (isSiTrackerHost && "si".equals(key));
                if (stripKey) {
                    continue;
                }
                if (kept.length() > 0) {
                    kept.append('&');
                }
                kept.append(part);
            }
            query = kept.toString();
        }

        if (query.isEmpty()) {
            return base + fragment;
        }
        return base + "?" + query + fragment;
    }

    public static String cleanPermalink(String url) {
        return cleanLinkText(url);
    }

    public static void setPrimaryClip(android.content.ClipboardManager manager, ClipData clip) {
        if (manager == null) {
            return;
        }
        ClipData safe = clip;
        if (clip != null && clip.getItemCount() > 0 && !InstagramSettings.isMasterPaused()
                && (InstagramSettings.isActive(InstagramPatchFeature.SANITIZE_SHARE_LINKS)
                || InstagramSettings.isActive(InstagramPatchFeature.CUSTOM_SHARING_DOMAIN))) {
            try {
                ClipData.Item first = clip.getItemAt(0);
                CharSequence txt = first != null ? first.getText() : null;
                if (txt != null) {
                    String orig = txt.toString();
                    String cleaned = cleanLinkText(orig);
                    if (!orig.equals(cleaned)) {
                        safe = ClipData.newPlainText(
                                clip.getDescription() != null ? clip.getDescription().getLabel() : null,
                                cleaned
                        );
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        manager.setPrimaryClip(safe);
    }

    public static Intent createChooser(Intent target, CharSequence title) {
        sanitizeShareIntent(target);
        return Intent.createChooser(target, title);
    }

    public static Intent createChooserWithSender(Intent target, CharSequence title, IntentSender sender) {
        sanitizeShareIntent(target);
        return Intent.createChooser(target, title, sender);
    }

    private static void sanitizeShareIntent(Intent target) {
        if (target == null || InstagramSettings.isMasterPaused()) {
            return;
        }
        try {
            CharSequence txt = target.getCharSequenceExtra(Intent.EXTRA_TEXT);
            if (txt != null) {
                String orig = txt.toString();
                String cleaned = cleanLinkText(orig);
                if (!orig.equals(cleaned)) {
                    target.putExtra(Intent.EXTRA_TEXT, cleaned);
                }
            }
            String sms = target.getStringExtra("sms_body");
            if (sms != null) {
                String cleaned = cleanLinkText(sms);
                if (!sms.equals(cleaned)) {
                    target.putExtra("sms_body", cleaned);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static ClipData newPlainText(CharSequence label, CharSequence text) {
        CharSequence safe = text != null ? cleanLinkText(text.toString()) : null;
        return ClipData.newPlainText(label, safe);
    }

    @SuppressWarnings("deprecation")
    public static void setClipboardText(ClipboardManager manager, CharSequence text) {
        if (manager == null) {
            return;
        }
        CharSequence safe = text != null ? cleanLinkText(text.toString()) : null;
        manager.setText(safe);
    }

    @SuppressWarnings("deprecation")
    public static void setClipboardTextCompat(android.content.ClipboardManager manager, CharSequence text) {
        if (manager == null) {
            return;
        }
        CharSequence safe = text != null ? cleanLinkText(text.toString()) : null;
        manager.setText(safe);
    }

    public static void cleanShareBundle(Bundle bundle) {
        if (bundle == null || InstagramSettings.isMasterPaused()) {
            return;
        }
        try {
            Object txt = bundle.get(Intent.EXTRA_TEXT);
            if (txt instanceof String) {
                bundle.putString(Intent.EXTRA_TEXT, cleanLinkText((String) txt));
            }
        } catch (Throwable ignored) {
        }
    }

    // ── 4. External Browser Unwrapper & Strict URI Validation ──────────────────

    public static String unwrapAndValidateExternalUrl(String rawUrl) {
        if (rawUrl == null) {
            return null;
        }
        String current = rawUrl.trim();
        for (int hop = 0; hop < 2; hop++) {
            if (current.isEmpty() || containsControlOrWhitespace(current)) {
                return null;
            }
            URI parsed;
            try {
                parsed = new URI(current);
            } catch (Throwable ignored) {
                return null;
            }
            String scheme = parsed.getScheme();
            String host = parsed.getHost();
            if (scheme == null || host == null || host.trim().isEmpty()) {
                return null;
            }
            String lowerScheme = scheme.toLowerCase(Locale.US);
            if (!"http".equals(lowerScheme) && !"https".equals(lowerScheme)) {
                return null;
            }
            String lowerHost = stripTrailingDots(host.toLowerCase(Locale.US));
            if (isRedirectorHost(lowerHost)) {
                String unwrapped = extractQueryParam(parsed.getRawQuery(), "u");
                if (unwrapped == null || unwrapped.isEmpty()) {
                    return null;
                }
                current = unwrapped.trim();
                continue;
            }
            // Rebuild normalized lowercase scheme URL WITHOUT custom-domain rewriting so internal Meta checks stay authoritative
            String normalized = lowerScheme + current.substring(scheme.length());
            if (!isInternalMetaDomain(lowerHost)
                    && InstagramSettings.isActive(InstagramPatchFeature.SANITIZE_SHARE_LINKS)) {
                return sanitizeSingleUrl(normalized, true, false);
            }
            return normalized;
        }
        // After 2 hops, verify final URL is valid non-redirector http/https
        if (containsControlOrWhitespace(current)) {
            return null;
        }
        try {
            URI finalUri = new URI(current);
            String s = finalUri.getScheme();
            String h = finalUri.getHost();
            if (s == null || h == null || h.trim().isEmpty()) {
                return null;
            }
            String ls = s.toLowerCase(Locale.US);
            if (!"http".equals(ls) && !"https".equals(ls)) {
                return null;
            }
            String lh = stripTrailingDots(h.toLowerCase(Locale.US));
            if (isRedirectorHost(lh)) {
                return null;
            }
            String normalized = ls + current.substring(s.length());
            String phishingWarn = InstagramWaveTInnovationsHelpers.inspectLinkSafety(normalized);
            if (phishingWarn != null) {
                InstagramLogger.info("DM phishing shield flagged external link (" + phishingWarn + ")");
            }
            if (!isInternalMetaDomain(lh)
                    && InstagramSettings.isActive(InstagramPatchFeature.SANITIZE_SHARE_LINKS)) {
                return sanitizeSingleUrl(normalized, true, false);
            }
            return normalized;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String stripTrailingDots(String host) {
        String s = host;
        while (s.endsWith(".")) {
            s = s.substring(0, s.length() - 1);
        }
        return s;
    }

    private static boolean isRedirectorHost(String lowerHost) {
        return "l.instagram.com".equals(lowerHost)
                || "lm.instagram.com".equals(lowerHost)
                || "l.facebook.com".equals(lowerHost)
                || "lm.facebook.com".equals(lowerHost);
    }

    private static boolean containsControlOrWhitespace(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c <= 0x20 || c == 0x7F) {
                return true;
            }
        }
        return false;
    }

    private static String extractQueryParam(String rawQuery, String keyName) {
        if (rawQuery == null || rawQuery.isEmpty()) {
            return null;
        }
        String[] pairs = rawQuery.split("&");
        for (String pair : pairs) {
            int eq = pair.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            String k = pair.substring(0, eq);
            if (keyName.equals(k)) {
                try {
                    return URLDecoder.decode(pair.substring(eq + 1), "UTF-8");
                } catch (Throwable ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    private static boolean isInternalMetaDomain(String host) {
        if (host == null || host.isEmpty()) {
            return false;
        }
        String low = stripTrailingDots(host.toLowerCase(Locale.US));
        if (low.isEmpty()) {
            return false;
        }
        for (String dom : INTERNAL_META_DOMAINS) {
            if (low.equals(dom) || low.endsWith("." + dom)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasProtectedIabExtras(Intent intent) {
        if (intent == null) {
            return false;
        }
        try {
            Object iabCtx = intent.getParcelableExtra("EXTRA_IAB_CONTEXT");
            if (iabCtx != null && iabCtx.getClass().getName().endsWith("IABAdsContext")) {
                return true;
            }
            if (intent.hasExtra("EXTRA_POST_DATA") || intent.hasExtra("EXTRA_COOKIES")) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static String resolveExternalBrowserPackage(Context ctx, Intent viewIntent) {
        if (ctx == null || viewIntent == null) {
            return null;
        }
        try {
            PackageManager pm = ctx.getPackageManager();
            if (pm == null) {
                return null;
            }
            String ownPkg = ctx.getPackageName();
            ResolveInfo def = pm.resolveActivity(viewIntent, PackageManager.MATCH_DEFAULT_ONLY);
            if (def != null && def.activityInfo != null && def.activityInfo.packageName != null
                    && !def.activityInfo.packageName.equals(ownPkg)
                    && !"android".equals(def.activityInfo.packageName)) {
                return def.activityInfo.packageName;
            }
            List<ResolveInfo> list = pm.queryIntentActivities(viewIntent, PackageManager.MATCH_DEFAULT_ONLY);
            if (list != null) {
                for (ResolveInfo ri : list) {
                    if (ri != null && ri.activityInfo != null && ri.activityInfo.packageName != null
                            && !ri.activityInfo.packageName.equals(ownPkg)) {
                        return ri.activityInfo.packageName;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /**
     * Hooked inside BrowserLiteInMainProcessIGActivity.onCreate & onNewIntent right after super.
     * Redirects external http/https links directly to the user's system browser while preserving
     * ad checkout/IABAdsContext, POST/cookie flows, and internal Meta domains.
     */
    public static boolean redirectInAppBrowserOnCreate(Activity activity) {
        return activity != null && redirectInAppBrowser(activity, activity.getIntent());
    }

    public static boolean redirectInAppBrowser(Activity activity, Intent incoming) {
        if (activity == null || !InstagramSettings.isActive(InstagramPatchFeature.OPEN_LINKS_EXTERNALLY)) {
            return false;
        }
        Intent intent = incoming != null ? incoming : activity.getIntent();
        if (intent == null) {
            return false;
        }
        try {
            if (hasProtectedIabExtras(intent) || hasProtectedIabExtras(activity.getIntent())) {
                return false;
            }
            Uri data = intent.getData();
            if (data == null) {
                return false;
            }
            String safe = unwrapAndValidateExternalUrl(data.toString());
            if (safe == null) {
                return false;
            }
            URI parsed = new URI(safe);
            if (isInternalMetaDomain(parsed.getHost())) {
                return false;
            }
            Intent ext = new Intent(Intent.ACTION_VIEW, Uri.parse(safe));
            ext.addCategory(Intent.CATEGORY_BROWSABLE);
            ext.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            String browserPkg = resolveExternalBrowserPackage(activity, ext);
            if (browserPkg == null) {
                return false; // No non-Instagram browser handler installed — stay in IAB to avoid self-relaunch loop
            }
            ext.setPackage(browserPkg);
            activity.startActivity(ext);
            activity.finish();
            return true;
        } catch (Throwable t) {
            InstagramLogger.error("redirectInAppBrowser failed", t);
            return false;
        }
    }

    public static boolean openExternally(Context ctx, String rawUrl) {
        if (ctx == null || !InstagramSettings.isActive(InstagramPatchFeature.OPEN_LINKS_EXTERNALLY)) {
            return false;
        }
        String safe = unwrapAndValidateExternalUrl(rawUrl);
        if (safe == null) {
            return false;
        }
        try {
            URI parsed = new URI(safe);
            if (isInternalMetaDomain(parsed.getHost())) {
                return false;
            }
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(safe));
            intent.addCategory(Intent.CATEGORY_BROWSABLE);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            String browserPkg = resolveExternalBrowserPackage(ctx, intent);
            if (browserPkg == null) {
                return false;
            }
            intent.setPackage(browserPkg);
            ctx.startActivity(intent);
            return true;
        } catch (Throwable t) {
            InstagramLogger.error("openExternally failed", t);
            return false;
        }
    }

    /**
     * Static replacement for Context/Activity.startActivity(Intent) inside Instagram classes.
     * Unwraps l.instagram.com redirectors and routes external ACTION_VIEW links to a non-Instagram browser.
     */
    public static void startActivityChecked(Context ctx, Intent intent) {
        if (ctx == null || intent == null) {
            return;
        }
        Intent rewritten = rewriteExternalBrowserIntent(ctx, intent);
        try {
            ctx.startActivity(rewritten);
        } catch (android.content.ActivityNotFoundException ex) {
            if (rewritten != intent) {
                try {
                    ctx.startActivity(intent);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    public static Intent rewriteExternalBrowserIntent(Intent intent) {
        return rewriteExternalBrowserIntent(InstagramRuntime.getAppContext(), intent);
    }

    public static Intent rewriteExternalBrowserIntent(Context ctx, Intent intent) {
        if (intent == null || !InstagramSettings.isActive(InstagramPatchFeature.OPEN_LINKS_EXTERNALLY)) {
            return intent;
        }
        try {
            // Defer explicit component launches (e.g. BrowserLite IAB, internal screens) to dedicated hooks
            if (intent.getComponent() != null || hasProtectedIabExtras(intent)) {
                return intent;
            }
            if (!Intent.ACTION_VIEW.equals(intent.getAction())) {
                return intent;
            }
            Uri data = intent.getData();
            if (data == null) {
                return intent;
            }
            String raw = data.toString();
            String safe = unwrapAndValidateExternalUrl(raw);
            if (safe == null) {
                return intent;
            }
            URI parsed = new URI(safe);
            // Leave ALL internal Meta/Instagram/Facebook/Threads/Accounts Center domains intact
            if (isInternalMetaDomain(parsed.getHost())) {
                return intent;
            }
            Intent ext = new Intent(Intent.ACTION_VIEW, Uri.parse(safe));
            ext.addCategory(Intent.CATEGORY_BROWSABLE);
            ext.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            if (ctx != null) {
                String browserPkg = resolveExternalBrowserPackage(ctx, ext);
                if (browserPkg == null) {
                    return intent;
                }
                ext.setPackage(browserPkg);
            }
            return ext;
        } catch (Throwable ignored) {
            return intent;
        }
    }

    // ── 5. Keep DM Scroll Position, Notes Tray & Inbox Suggestions ─────────────

    @SuppressWarnings("unchecked")
    public static List filterInboxSuggestedUnits(List units) {
        if (units == null || units.isEmpty()
                || !InstagramSettings.isActive(InstagramPatchFeature.HIDE_DM_SUGGESTED_ACCOUNTS)) {
            return units;
        }
        InstagramSettings.recordAdBlocked();
        return new ArrayList<>();
    }

    @SuppressWarnings("unchecked")
    public static List filterDmSearchSuggestions(List accounts) {
        if (accounts == null || accounts.isEmpty()
                || !InstagramSettings.isActive(InstagramPatchFeature.HIDE_DM_SUGGESTED_ACCOUNTS)) {
            return accounts;
        }
        InstagramSettings.recordAdBlocked();
        return new ArrayList<>();
    }

    public static void filterDmSearchSections(List<?> sections) {
        if (sections == null || sections.isEmpty()
                || !InstagramSettings.isActive(InstagramPatchFeature.HIDE_DM_SUGGESTED_ACCOUNTS)) {
            return;
        }
        try {
            java.util.Iterator<?> it = sections.iterator();
            while (it.hasNext()) {
                Object item = it.next();
                if ("SUGGESTED".equals(item)
                        || (item instanceof Enum && "SUGGESTED".equals(((Enum<?>) item).name()))) {
                    it.remove();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean shouldKeepDmScrollPosition(Object replyTarget, boolean atLatest) {
        if (!InstagramSettings.isActive(InstagramPatchFeature.KEEP_DM_SCROLL_POSITION)) {
            return false;
        }
        return !atLatest || replyTarget != null;
    }

    public static void preserveReplyLayout(View view) {
        skipReplyLayoutScrollUntilMs = nowElapsed() + 1200L;
    }

    public static boolean shouldSkipReplyLayoutScroll(WeakReference<?> listRef) {
        if (!InstagramSettings.isActive(InstagramPatchFeature.KEEP_DM_SCROLL_POSITION)) {
            return false;
        }
        return nowElapsed() <= skipReplyLayoutScrollUntilMs;
    }

    public static boolean useComposeInbox(boolean original) {
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_NOTES_TRAY)) {
            return false;
        }
        return original;
    }

    /**
     * Filters Direct Inbox section enum array inside InboxViewModelGenerator.calculateAndApplyDiffUpdate,
     * removing "TRAY" (Notes tray) when HIDE_NOTES_TRAY is active and "SEARCH_BAR" (inbox/Meta AI search)
     * when HIDE_INBOX_SEARCH_AND_COMPOSE is active.
     */
    public static Object[] filterInboxSections(Object[] sections) {
        if (sections == null || sections.length == 0) {
            return sections;
        }
        boolean hideNotes = InstagramSettings.isActive(InstagramPatchFeature.HIDE_NOTES_TRAY);
        boolean hideSearch = InstagramSettings.isActive(InstagramPatchFeature.HIDE_INBOX_SEARCH_AND_COMPOSE);
        boolean hideHiddenReq = InstagramWaveTSupersetHelpers.shouldHideHiddenRequestsRow();
        boolean hideFriendMap = InstagramSettings.isActive(InstagramPatchFeature.HIDE_FRIEND_MAP);
        boolean hideAiAgents = InstagramSettings.isActive(InstagramPatchFeature.BLOCK_AI_STUDIO_CHARACTERS);
        if (!hideNotes && !hideSearch && !hideHiddenReq && !hideFriendMap && !hideAiAgents) {
            return sections;
        }
        try {
            List<Object> kept = new ArrayList<>(sections.length);
            boolean removed = false;
            for (Object sec : sections) {
                if (sec instanceof Enum) {
                    String name = ((Enum<?>) sec).name();
                    if ((hideNotes && "TRAY".equals(name))
                            || (hideSearch && "SEARCH_BAR".equals(name))
                            || (hideHiddenReq && ("HIDDEN_REQUESTS".equals(name) || "SPAM".equals(name) || "PENDING_SPAM".equals(name)))
                            || (hideFriendMap && name.contains("FRIEND_MAP"))
                            || (hideAiAgents && (name.contains("AI_AGENT") || name.contains("AI_STUDIO")))) {
                        removed = true;
                        continue;
                    }
                }
                kept.add(sec);
            }
            if (!removed) {
                return sections;
            }
            Class<?> compType = sections.getClass().getComponentType();
            Object[] out = (Object[]) Array.newInstance(compType != null ? compType : Object.class, kept.size());
            return kept.toArray(out);
        } catch (Throwable ignored) {
            return sections;
        }
    }

    // ── Wave 4: Gallery Photo Locations & Blend Visit Privacy ──────────────────

    private static void recordGhostBlockedSafe() {
        try {
            InstagramSettings.recordGhostBlocked();
        } catch (Throwable ignored) {
        }
    }

    /**
     * APK-wide 1-for-1 bridge replacing MediaStore.setRequireOriginal(Uri): returns the original Uri
     * untouched (keeping Android Scoped Storage GPS redaction intact) while HIDE_GALLERY_LOCATIONS is active.
     */
    public static Uri filterMediaStoreRequireOriginal(Uri uri) {
        if (uri == null) {
            return null;
        }
        boolean hide = false;
        try {
            hide = InstagramSettings.isActive(InstagramPatchFeature.HIDE_GALLERY_LOCATIONS);
        } catch (Throwable ignored) {
        }
        if (hide) {
            recordGhostBlockedSafe();
            return uri;
        }
        if (Build.VERSION.SDK_INT >= 29) {
            return android.provider.MediaStore.setRequireOriginal(uri);
        }
        return uri;
    }

    /** Returns true to make gallery item location extraction answer null when HIDE_GALLERY_LOCATIONS is active. */
    public static boolean shouldHideGalleryItemLocation() {
        boolean hide = false;
        try {
            hide = InstagramSettings.isActive(InstagramPatchFeature.HIDE_GALLERY_LOCATIONS);
        } catch (Throwable ignored) {
        }
        if (hide) {
            recordGhostBlockedSafe();
            return true;
        }
        return false;
    }

    /** Returns true to make EXIF GPS tag reader answer null when HIDE_GALLERY_LOCATIONS is active. */
    public static boolean shouldHideExifLocation() {
        boolean hide = false;
        try {
            hide = InstagramSettings.isActive(InstagramPatchFeature.HIDE_GALLERY_LOCATIONS);
        } catch (Throwable ignored) {
        }
        if (hide) {
            recordGhostBlockedSafe();
            return true;
        }
        return false;
    }

    /** Forces force_disable_visitation_xma=true on clips/get_blend_medias/ while GHOST_BLEND_VISITS is active. */
    public static boolean shouldHideBlendVisitFlag(int originalFlag) {
        boolean orig = originalFlag != 0;
        boolean hide = false;
        try {
            hide = InstagramSettings.isActive(InstagramPatchFeature.GHOST_BLEND_VISITS);
        } catch (Throwable ignored) {
        }
        if (hide) {
            if (!orig) {
                recordGhostBlockedSafe();
            }
            return true;
        }
        return orig;
    }

    /** Returns true to skip sending UpdateBlendLastVisitedTime while GHOST_BLEND_VISITS is active. */
    public static boolean shouldSkipBlendVisitTime() {
        boolean hide = false;
        try {
            hide = InstagramSettings.isActive(InstagramPatchFeature.GHOST_BLEND_VISITS);
        } catch (Throwable ignored) {
        }
        if (hide) {
            recordGhostBlockedSafe();
            return true;
        }
        return false;
    }
}

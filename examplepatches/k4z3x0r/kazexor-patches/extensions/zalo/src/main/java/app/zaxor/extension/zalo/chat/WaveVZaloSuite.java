/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.widget.AbsListView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.media.VoiceNoteTools;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Wave V non-root runtime enhancements for Zalo X0R (+10 modular features).
 * Zero root, zero native ZRTC hooks, API 26+ compile-clean, and 100% live ON/OFF reversible.
 */
public final class WaveVZaloSuite {
    private static final String TAG = "WaveVZaloSuite";
    private static final int MAX_SWEEP_NODES = 180;
    private static final int MAX_DRAFT_ENTRIES = 64;
    private static final int MAX_DESTRUCTIVE_TAP_ENTRIES = 64;
    private static final long DESTRUCTIVE_CONFIRM_WINDOW_MS = 4_000L;
    private static final long SELF_WRITE_GUARD_WINDOW_MS = 1_500L;
    private static final String CALL_HUD_TAG = "zaxor_call_net_hud";
    // App-scoped View tag keys (prefix 0x5A satisfies View.setTag key >>> 24 >= 2, zero 0x7f... IDs)
    static final int TAG_DESTRUCTIVE_GUARD_ATTACHED = 0x5A575601;
    static final int TAG_PINNED_JUMP_ATTACHED = 0x5A575602;
    private static final Pattern TIMESTAMP_PATTERN = Pattern.compile(
            "^(?:\\d{1,2}:\\d{2}(?:\\s?[AaPp][Mm])?|(?:T2|T3|T4|T5|T6|T7|CN|Mon|Tue|Wed|Thu|Fri|Sat|Sun)\\s+\\d{1,2}:\\d{2})$"
    );
    private static final Pattern SENSITIVE_OTP_PURE_PATTERN = Pattern.compile("^\\d{4,8}$");
    private static final Pattern SENSITIVE_OTP_CONTEXT_PATTERN = Pattern.compile(
            "(?i)(?:\\botp\\b|m[aã]\\s*x[aá]c|m[aã]\\s*b[aả]o\\s*m[aậ]t|verification|verify|passcode|2fa|mfa|\\bpin\\b|x[aá]c\\s*th[uự]c)[^\\n]{0,40}\\b\\d{4,8}\\b"
                    + "|\\b\\d{4,8}\\b[^\\n]{0,40}(?:\\botp\\b|m[aã]\\s*x[aá]c|verification|passcode|2fa|mfa)"
    );
    private static final Pattern SENSITIVE_TOKEN_PATTERN = Pattern.compile(
            "(?:eyJ[A-Za-z0-9_\\-]{10,}\\.[A-Za-z0-9_\\-]{10,})"
                    + "|(?i)(?:Bearer\\s+[A-Za-z0-9._~+/\\-=]{12,})"
                    + "|(?:\\b(?:ghp_|gho_|ghu_|ghs_|sk-|AIza|AKIA[0-9A-Z]{16}|xox[baprs]-)[A-Za-z0-9_\\-]{8,})"
                    + "|(?i)(?:(?:api[_-]?key|access[_-]?token|auth[_-]?token|refresh[_-]?token|secret|password|passwd|m[aậ]t\\s*kh[aẩ]u|private[_-]?key|seed\\s*phrase)\\s*[:=]\\s*\\S{4,})"
                    + "|(?:-----BEGIN\\s+[A-Z0-9 ]*PRIVATE KEY-----)"
    );
    private static final Pattern SENSITIVE_CARD_PATTERN = Pattern.compile(
            "(?:\\b(?:\\d{4}[ \\-]?){3}\\d{4}\\b|\\b3[47]\\d{2}[ \\-]?\\d{6}[ \\-]?\\d{5}\\b)"
    );
    private static final String[] CONVERSATION_ID_EXTRA_KEYS = {
            "convId", "conv_id", "conversationId", "conversation_id",
            "threadId", "thread_id", "chatId", "chat_id", "id_chat",
            "groupId", "group_id", "peerId", "peer_id",
            "extra_uid", "uid", "userId", "user_id", "target_uid", "friend_uid"
    };

    private static volatile boolean installed;
    private static final Object INSTALL_LOCK = new Object();
    private static final Object CLIPBOARD_LOCK = new Object();

    private static final Map<String, Long> DESTRUCTIVE_LAST_TAP =
            Collections.synchronizedMap(new LinkedHashMap<String, Long>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Long> eldest) {
                    return size() > MAX_DESTRUCTIVE_TAP_ENTRIES;
                }
            });
    private static final Map<String, String> CHAT_DRAFTS =
            Collections.synchronizedMap(new LinkedHashMap<String, String>(32, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                    return size() > MAX_DRAFT_ENTRIES;
                }
            });
    private static final Map<View, Integer> SAVED_STICKER_BAR_HEIGHTS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<TextView, SavedTimestampStyle> SAVED_TIMESTAMP_STYLES =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Activity, WeakReference<TextView>> CALL_HUD_VIEWS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<View, Boolean> GUARDED_DESTRUCTIVE_VIEWS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<View, SavedPinnedBannerState> PINNED_BANNER_VIEWS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile ClipboardManager.OnPrimaryClipChangedListener clipboardListener;
    private static volatile WeakReference<Context> clipboardAppContextRef = new WeakReference<>(null);
    private static volatile boolean selfWritingClipboard;
    private static volatile String lastSelfWrittenCleanText;
    private static volatile long lastSelfWriteElapsedMs;
    private static volatile float lastNonDefaultVoiceSpeed = 1.0f;

    private static final class SavedPinnedBannerState {
        final boolean wasClickable;
        final WeakReference<View.OnClickListener> originalListenerRef;

        SavedPinnedBannerState(boolean wasClickable, View.OnClickListener originalListener) {
            this.wasClickable = wasClickable;
            this.originalListenerRef = originalListener != null ? new WeakReference<>(originalListener) : null;
        }
    }

    private static final class SavedTimestampStyle {
        final int color;
        final float alpha;

        SavedTimestampStyle(int color, float alpha) {
            this.color = color;
            this.alpha = alpha;
        }
    }

    public static final class CacheBreakdown {
        public final long imageBytes;
        public final long videoBytes;
        public final long voiceBytes;
        public final long stickerBytes;
        public final long otherBytes;
        public final int fileCount;

        public CacheBreakdown(long imageBytes, long videoBytes, long voiceBytes,
                long stickerBytes, long otherBytes, int fileCount) {
            this.imageBytes = imageBytes;
            this.videoBytes = videoBytes;
            this.voiceBytes = voiceBytes;
            this.stickerBytes = stickerBytes;
            this.otherBytes = otherBytes;
            this.fileCount = fileCount;
        }

        public long totalBytes() {
            return imageBytes + videoBytes + voiceBytes + stickerBytes + otherBytes;
        }
    }

    private WaveVZaloSuite() { }

    /** Installed idempotently from {@code MainApplication.attachBaseContext(Context)}. */
    public static void install(Context context) {
        if (installed || context == null) return;
        Application app = context instanceof Application
                ? (Application) context
                : (context.getApplicationContext() instanceof Application
                    ? (Application) context.getApplicationContext() : null);
        if (app == null) return;
        synchronized (INSTALL_LOCK) {
            if (installed) return;
            installed = true;
        }
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity activity, Bundle savedInstanceState) { }
            @Override public void onActivityStarted(Activity activity) { }

            @Override
            public void onActivityResumed(Activity activity) {
                onActivityResumedInternal(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
                captureActiveDraftIfEnabled(activity);
            }

            @Override public void onActivityStopped(Activity activity) { }
            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) { }

            @Override
            public void onActivityDestroyed(Activity activity) {
                CALL_HUD_VIEWS.remove(activity);
            }
        });
        syncClipboardCleanListener(app);
    }

    private static long nowElapsedMs() {
        try {
            long e = SystemClock.elapsedRealtime();
            if (e > 0L) return e;
        } catch (Throwable ignored) { }
        return System.currentTimeMillis();
    }

    // ── 1. Confirm Unfriend / Leave Group ───────────────────────────────────

    public static boolean isConfirmUnfriendLeaveEnabled(Context ctx) {
        return ctx != null && ZaxorPrefs.bool(ctx, ZaxorPrefs.WAVE_V_CONFIRM_UNFRIEND_LEAVE, true);
    }

    public static boolean isDestructiveRelationshipAction(CharSequence rawLabel) {
        if (rawLabel == null) return false;
        String lower = rawLabel.toString().trim().toLowerCase(Locale.ROOT);
        if (lower.isEmpty()) return false;
        return lower.contains("unfriend")
                || lower.contains("xóa bạn")
                || lower.contains("hủy kết bạn")
                || lower.contains("leave group")
                || lower.contains("rời nhóm")
                || lower.contains("delete chat")
                || lower.contains("xóa lịch sử trò chuyện");
    }

    /**
     * Two-tap confirmation guard: returns {@code true} on the first tap (caller should pause and
     * warn), and {@code false} on a confirming second tap within 4 seconds.
     */
    public static boolean shouldInterceptDestructiveAction(
            boolean featureEnabled,
            String actionKey,
            long nowElapsedMs
    ) {
        if (!featureEnabled || actionKey == null || actionKey.isEmpty()) return false;
        Long prev = DESTRUCTIVE_LAST_TAP.get(actionKey);
        if (prev != null && nowElapsedMs >= prev && (nowElapsedMs - prev) <= DESTRUCTIVE_CONFIRM_WINDOW_MS) {
            DESTRUCTIVE_LAST_TAP.remove(actionKey);
            return false;
        }
        DESTRUCTIVE_LAST_TAP.put(actionKey, nowElapsedMs);
        return true;
    }

    static int destructiveTapCacheSizeForTest() {
        return DESTRUCTIVE_LAST_TAP.size();
    }

    // ── 2. Voice Playback Speed Memory ──────────────────────────────────────

    public static boolean isVoiceSpeedMemoryEnabled(Context ctx) {
        return ctx != null && ZaxorPrefs.bool(ctx, ZaxorPrefs.WAVE_V_VOICE_SPEED_MEMORY, true);
    }

    /**
     * Remembers the last non-default voice speed (1.25x / 1.5x / 2.0x) and supplies it whenever
     * a voice message player resets back to 1.0x.
     */
    public static float resolveRememberedVoiceSpeed(Context ctx, float requestedSpeed) {
        if (!isVoiceSpeedMemoryEnabled(ctx)) {
            return VoiceNoteTools.normalizeSpeed(requestedSpeed);
        }
        float norm = VoiceNoteTools.normalizeSpeed(requestedSpeed);
        if (norm > 1.05f) {
            lastNonDefaultVoiceSpeed = norm;
            VoiceNoteTools.setPlaybackSpeed(ctx, norm);
            Hits.voicePlaybackSpeedMemory();
            return norm;
        }
        float persisted = VoiceNoteTools.playbackSpeed(ctx);
        if (persisted > 1.05f) {
            lastNonDefaultVoiceSpeed = persisted;
            return persisted;
        }
        return lastNonDefaultVoiceSpeed > 1.05f ? lastNonDefaultVoiceSpeed : 1.0f;
    }

    public static float resolveRememberedVoiceSpeedPure(
            boolean featureEnabled,
            float requestedSpeed,
            float storedSpeed
    ) {
        float normReq = VoiceNoteTools.normalizeSpeed(requestedSpeed);
        if (!featureEnabled) return normReq;
        if (normReq > 1.05f) return normReq;
        float normStored = VoiceNoteTools.normalizeSpeed(storedSpeed);
        return normStored > 1.05f ? normStored : 1.0f;
    }

    // ── 3. Auto-Save Chat Drafts ────────────────────────────────────────────

    public static boolean isAutoSaveDraftsEnabled(Context ctx) {
        return ctx != null && ZaxorPrefs.bool(ctx, ZaxorPrefs.WAVE_V_AUTO_SAVE_DRAFTS, true);
    }

    public static void saveDraft(String chatKey, String text) {
        if (chatKey == null || chatKey.isEmpty()) return;
        if (text == null || text.trim().isEmpty()) {
            CHAT_DRAFTS.remove(chatKey);
            return;
        }
        String bounded = text.length() > 4096 ? text.substring(0, 4096) : text;
        CHAT_DRAFTS.put(chatKey, bounded);
    }

    public static String getDraft(String chatKey) {
        if (chatKey == null || chatKey.isEmpty()) return null;
        return CHAT_DRAFTS.get(chatKey);
    }

    public static void clearDraft(String chatKey) {
        if (chatKey != null) CHAT_DRAFTS.remove(chatKey);
    }

    /**
     * Resolves an unambiguous per-conversation draft key from Zalo's active chat presenter/view
     * ({@code g2()}) or Activity Intent extras. Fails closed ({@code null}) when no unambiguous
     * conversation ID exists so drafts never leak across unrelated chats or shared Activity titles.
     */
    public static String resolveDraftConversationKey(Activity activity) {
        if (activity == null) return null;
        String fromPresenter = extractConversationIdFromChatHost(activity);
        if (fromPresenter != null) {
            return "conv:" + fromPresenter;
        }
        Intent intent = null;
        try {
            intent = activity.getIntent();
        } catch (Throwable ignored) { }
        if (intent != null) {
            String fromIntent = extractConversationIdFromIntent(intent);
            if (fromIntent != null) return fromIntent;
        }
        try {
            Window w = activity.getWindow();
            View decor = w != null ? w.getDecorView() : null;
            if (decor != null) {
                String fromDecor = extractConversationIdFromViewTree(decor, new int[]{0});
                if (fromDecor != null) return "conv:" + fromDecor;
            }
        } catch (Throwable ignored) { }
        return null;
    }

    static String resolveDraftConversationKey(Map<String, ?> extras, Object chatHost) {
        String fromHost = extractConversationIdFromChatHost(chatHost);
        if (fromHost != null) {
            return "conv:" + fromHost;
        }
        if (extras != null && !extras.isEmpty()) {
            for (String extraKey : CONVERSATION_ID_EXTRA_KEYS) {
                if (!extras.containsKey(extraKey)) continue;
                String norm = normalizeConversationId(extras.get(extraKey));
                if (norm != null) {
                    boolean isGroupKey = "groupId".equals(extraKey) || "group_id".equals(extraKey);
                    if (isGroupKey && !norm.startsWith("group_")) {
                        return "group:" + norm;
                    }
                    return "conv:" + norm;
                }
            }
        }
        return null;
    }

    @SuppressWarnings("deprecation")
    private static String extractConversationIdFromIntent(Intent intent) {
        if (intent == null) return null;
        try {
            Bundle extras = intent.getExtras();
            if (extras == null || extras.isEmpty()) return null;
            for (String extraKey : CONVERSATION_ID_EXTRA_KEYS) {
                if (!extras.containsKey(extraKey)) continue;
                String norm = normalizeConversationId(extras.get(extraKey));
                if (norm != null) {
                    boolean isGroupKey = "groupId".equals(extraKey) || "group_id".equals(extraKey);
                    if (isGroupKey && !norm.startsWith("group_")) {
                        return "group:" + norm;
                    }
                    return "conv:" + norm;
                }
            }
        } catch (Throwable ignored) { }
        return null;
    }

    private static String extractConversationIdFromChatHost(Object host) {
        return extractConversationIdFromChatHost(host, 0);
    }

    private static String extractConversationIdFromChatHost(Object host, int depth) {
        if (host == null || depth > 2) return null;
        String direct = invokeConvIdGetter(host);
        if (direct != null) return direct;
        Class<?> cls = host.getClass();
        String clsName = cls.getName();
        if (clsName.startsWith("java.") || clsName.startsWith("android.")) return null;
        int scanned = 0;
        for (Class<?> cur = cls; cur != null && cur != Object.class && scanned < 24; cur = cur.getSuperclass()) {
            String curName = cur.getName();
            if (curName.startsWith("java.") || curName.startsWith("android.")) break;
            Field[] fields;
            try {
                fields = cur.getDeclaredFields();
            } catch (Throwable ignored) {
                break;
            }
            for (Field f : fields) {
                if (scanned >= 24) break;
                int mods = f.getModifiers();
                if (Modifier.isStatic(mods) || f.getType().isPrimitive() || f.getType() == String.class) continue;
                scanned++;
                try {
                    f.setAccessible(true);
                    Object val = f.get(host);
                    if (val == null || val == host) continue;
                    String vCls = val.getClass().getName();
                    if ("com.zing.zalo.ui.chat.ChatView".equals(vCls)
                            || "H1".equals(f.getName())
                            || vCls.toLowerCase(Locale.ROOT).contains("chatpresenter")
                            || vCls.toLowerCase(Locale.ROOT).contains("chatview")) {
                        String cid = extractConversationIdFromChatHost(val, depth + 1);
                        if (cid != null) return cid;
                    } else if (depth == 0) {
                        String cid = invokeConvIdGetter(val);
                        if (cid != null) return cid;
                    }
                } catch (Throwable ignored) { }
            }
        }
        return null;
    }

    private static String extractConversationIdFromViewTree(View node, int[] visited) {
        if (node == null || visited[0] >= 48) return null;
        visited[0]++;
        Object tag = node.getTag();
        if (tag != null && "com.zing.zalo.ui.chat.ChatView".equals(tag.getClass().getName())) {
            String cid = extractConversationIdFromChatHost(tag, 0);
            if (cid != null) return cid;
        }
        if ("com.zing.zalo.ui.chat.ChatView".equals(node.getClass().getName())) {
            String cid = extractConversationIdFromChatHost(node, 0);
            if (cid != null) return cid;
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount() && visited[0] < 48; i++) {
                String found = extractConversationIdFromViewTree(vg.getChildAt(i), visited);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static String invokeConvIdGetter(Object target) {
        if (target == null) return null;
        try {
            Method m = target.getClass().getMethod("g2");
            if (m.getParameterTypes().length == 0 && m.getReturnType() == String.class) {
                m.setAccessible(true);
                return normalizeConversationId(m.invoke(target));
            }
        } catch (Throwable ignored) { }
        return null;
    }

    static String normalizeConversationId(Object raw) {
        if (raw == null) return null;
        String s;
        if (raw instanceof String) {
            s = ((String) raw).trim();
        } else if (raw instanceof Number) {
            long num = ((Number) raw).longValue();
            if (num <= 0L) return null;
            s = String.valueOf(num);
        } else {
            return null;
        }
        if (s.isEmpty() || s.length() > 128) return null;
        String lower = s.toLowerCase(Locale.ROOT);
        if ("null".equals(lower) || "none".equals(lower) || "unknown".equals(lower)
                || "0".equals(lower) || "-1".equals(lower) || "zalo".equals(lower)) {
            return null;
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isWhitespace(c) || Character.isISOControl(c)) {
                return null;
            }
        }
        return s;
    }

    private static void captureActiveDraftIfEnabled(Activity activity) {
        if (activity == null || !isAutoSaveDraftsEnabled(activity)) return;
        String key = resolveDraftConversationKey(activity);
        if (key == null) return; // Fail closed: never save without an unambiguous conversation ID
        Window window = activity.getWindow();
        if (window == null || window.getDecorView() == null) return;
        try {
            EditText composer = findComposerEditText(window.getDecorView(), new int[]{0});
            if (composer != null) {
                CharSequence txt = composer.getText();
                saveDraft(key, txt != null ? txt.toString() : null);
            }
        } catch (Throwable ignored) { }
    }

    private static EditText findComposerEditText(View node, int[] visited) {
        if (node == null || visited[0] >= MAX_SWEEP_NODES) return null;
        visited[0]++;
        if (node instanceof EditText) {
            String resName = safeResName(node);
            if (resName.contains("chat") || resName.contains("input") || resName.contains("msg")) {
                return (EditText) node;
            }
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount() && visited[0] < MAX_SWEEP_NODES; i++) {
                EditText found = findComposerEditText(vg.getChildAt(i), visited);
                if (found != null) return found;
            }
        }
        return null;
    }

    // ── 4. Clean Text Quick Copy ────────────────────────────────────────────

    public static boolean isCleanTextCopyEnabled(Context ctx) {
        return ctx != null && ZaxorPrefs.bool(ctx, ZaxorPrefs.WAVE_V_CLEAN_TEXT_COPY, true);
    }

    /**
     * Strips zero-width tracking characters, trailing whitespace per line, and redundant blank
     * lines from copied chat messages while preserving meaningful line breaks and Unicode text.
     */
    public static String cleanCopiedChatText(String raw, boolean enabled) {
        if (raw == null || !enabled) return raw;
        String stripped = raw
                .replace("\u200B", "")
                .replace("\u200C", "")
                .replace("\u200D", "")
                .replace("\uFEFF", "")
                .replace("\r\n", "\n");
        String[] lines = stripped.split("\n", -1);
        StringBuilder sb = new StringBuilder(stripped.length());
        boolean pendingBlank = false;
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].replaceAll("[ \\t]+$", "");
            if (line.isEmpty()) {
                if (sb.length() > 0) {
                    pendingBlank = true;
                }
            } else {
                if (sb.length() > 0) {
                    sb.append(pendingBlank ? "\n\n" : "\n");
                }
                pendingBlank = false;
                sb.append(line);
            }
        }
        return sb.toString().trim();
    }

    /**
     * Detects OTP codes, bearer/API tokens, secrets, private keys, or payment card numbers so
     * Android 13+ (API 33+) marks clipboard entries with {@code ClipDescription.EXTRA_IS_SENSITIVE}.
     */
    public static boolean isSensitiveClipboardText(String text) {
        if (text == null) return false;
        String trimmed = text.trim();
        if (trimmed.isEmpty()) return false;
        if (SENSITIVE_OTP_PURE_PATTERN.matcher(trimmed).matches()) return true;
        if (SENSITIVE_OTP_CONTEXT_PATTERN.matcher(trimmed).find()) return true;
        if (SENSITIVE_TOKEN_PATTERN.matcher(trimmed).find()) return true;
        return SENSITIVE_CARD_PATTERN.matcher(trimmed).find();
    }

    static boolean shouldSkipClipboardRewrite(
            String raw,
            String cleaned,
            boolean selfWriting,
            String lastSelfWritten,
            long lastSelfWriteMs,
            long nowMs
    ) {
        if (selfWriting || raw == null || cleaned == null) return true;
        if (raw.equals(cleaned)) return true;
        if (raw.equals(lastSelfWritten)
                && lastSelfWriteMs > 0L
                && nowMs >= lastSelfWriteMs
                && (nowMs - lastSelfWriteMs) <= SELF_WRITE_GUARD_WINDOW_MS) {
            return true;
        }
        return false;
    }

    private static void syncClipboardCleanListener(Context ctx) {
        if (ctx == null) return;
        Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        boolean enabled = isCleanTextCopyEnabled(appCtx);
        synchronized (CLIPBOARD_LOCK) {
            ClipboardManager cm;
            try {
                cm = (ClipboardManager) appCtx.getSystemService(Context.CLIPBOARD_SERVICE);
            } catch (Throwable ignored) {
                return;
            }
            if (cm == null) return;
            if (!enabled) {
                if (clipboardListener != null) {
                    try {
                        cm.removePrimaryClipChangedListener(clipboardListener);
                    } catch (Throwable ignored) { }
                    clipboardListener = null;
                }
                return;
            }
            if (clipboardListener != null) return;
            clipboardAppContextRef = new WeakReference<>(appCtx);
            ClipboardManager.OnPrimaryClipChangedListener listener = () -> onPrimaryClipChangedInternal(appCtx);
            try {
                cm.addPrimaryClipChangedListener(listener);
                clipboardListener = listener;
            } catch (Throwable ignored) { }
        }
    }

    private static void onPrimaryClipChangedInternal(Context appCtx) {
        if (selfWritingClipboard || appCtx == null) return;
        if (!isCleanTextCopyEnabled(appCtx)) {
            syncClipboardCleanListener(appCtx);
            return;
        }
        try {
            ClipboardManager cm = (ClipboardManager) appCtx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) return;
            ClipData primary = cm.getPrimaryClip();
            if (primary == null || primary.getItemCount() == 0) return;
            ClipData.Item first = primary.getItemAt(0);
            if (first == null || first.getUri() != null || first.getIntent() != null) return;
            CharSequence cs = first.getText();
            if (cs == null) return;
            String raw = cs.toString();
            String cleaned = cleanCopiedChatText(raw, true);
            long now = nowElapsedMs();
            if (shouldSkipClipboardRewrite(raw, cleaned, selfWritingClipboard,
                    lastSelfWrittenCleanText, lastSelfWriteElapsedMs, now)) {
                return;
            }
            boolean alreadySensitive = Build.VERSION.SDK_INT >= 33 && Api33.isMarkedSensitive(primary);
            boolean sensitive = alreadySensitive || isSensitiveClipboardText(cleaned);
            ClipData outClip = ClipData.newPlainText("Zalo", cleaned);
            if (Build.VERSION.SDK_INT >= 33 && sensitive) {
                Api33.markSensitive(outClip);
            }
            selfWritingClipboard = true;
            lastSelfWrittenCleanText = cleaned;
            lastSelfWriteElapsedMs = now;
            try {
                cm.setPrimaryClip(outClip);
                Hits.cleanTextQuickCopy();
            } finally {
                selfWritingClipboard = false;
            }
        } catch (Throwable ignored) { }
    }

    public static void copyCleanTextToClipboard(Context ctx, String rawText) {
        if (ctx == null || rawText == null) return;
        String out = cleanCopiedChatText(rawText, isCleanTextCopyEnabled(ctx));
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                ClipData clip = ClipData.newPlainText("Zalo", out);
                if (Build.VERSION.SDK_INT >= 33 && isSensitiveClipboardText(out)) {
                    Api33.markSensitive(clip);
                }
                selfWritingClipboard = true;
                lastSelfWrittenCleanText = out;
                lastSelfWriteElapsedMs = nowElapsedMs();
                try {
                    cm.setPrimaryClip(clip);
                    Hits.cleanTextQuickCopy();
                } finally {
                    selfWritingClipboard = false;
                }
            }
        } catch (Throwable ignored) { }
    }

    private static final class Api33 {
        private static final String EXTRA_IS_SENSITIVE = "android.content.extra.IS_SENSITIVE";

        static void markSensitive(ClipData clip) {
            if (clip == null) return;
            ClipDescription desc = clip.getDescription();
            if (desc == null) return;
            PersistableBundle existing = desc.getExtras();
            PersistableBundle extras = existing != null
                    ? new PersistableBundle(existing)
                    : new PersistableBundle();
            extras.putBoolean(EXTRA_IS_SENSITIVE, true);
            desc.setExtras(extras);
        }

        static boolean isMarkedSensitive(ClipData clip) {
            if (clip == null) return false;
            ClipDescription desc = clip.getDescription();
            if (desc == null) return false;
            PersistableBundle extras = desc.getExtras();
            return extras != null && extras.getBoolean(EXTRA_IS_SENSITIVE, false);
        }
    }

    // ── 5. Quick Jump Pinned Messages ───────────────────────────────────────

    public static boolean isQuickJumpPinnedEnabled(Context ctx) {
        return ctx != null && ZaxorPrefs.bool(ctx, ZaxorPrefs.WAVE_V_QUICK_JUMP_PINNED, true);
    }

    public static boolean isPinnedBannerCandidate(String resName, CharSequence text) {
        if (resName != null && (resName.contains("pin_board") || resName.contains("pinned_msg")
                || resName.contains("pin_banner"))) {
            return true;
        }
        if (text == null) return false;
        String lower = text.toString().toLowerCase(Locale.ROOT);
        return lower.startsWith("tin nhắn đã ghim") || lower.startsWith("pinned message");
    }

    // ── 6. Compact Sticker Picker Bar ───────────────────────────────────────

    public static boolean isCompactStickerBarEnabled(Context ctx) {
        return ctx != null && ZaxorPrefs.bool(ctx, ZaxorPrefs.WAVE_V_COMPACT_STICKER_BAR, false);
    }

    public static int computeCompactTrayHeightPx(int currentHeightPx, float density, boolean enabled) {
        if (!enabled || currentHeightPx <= 0) return currentHeightPx;
        int capPx = Math.max(72, Math.round(92f * Math.max(1f, density)));
        return Math.min(currentHeightPx, capPx);
    }

    // ── 7. Call Network Quality HUD ─────────────────────────────────────────

    public static boolean isCallNetworkHudEnabled(Context ctx) {
        return ctx != null && ZaxorPrefs.bool(ctx, ZaxorPrefs.WAVE_V_CALL_NETWORK_HUD, false);
    }

    public static String classifyCallNetworkLabel(boolean isWifi, boolean isCellular, int downKbps, boolean metered) {
        String transport = isWifi ? "Wi-Fi" : (isCellular ? "4G/5G" : "Net");
        String tier;
        if (downKbps >= 15_000) {
            tier = "HD";
        } else if (downKbps >= 2_500) {
            tier = "OK";
        } else if (downKbps > 0) {
            tier = "LOW";
        } else {
            tier = "--";
        }
        return transport + " • " + tier + (metered ? " (M)" : "");
    }

    private static String buildLiveNetworkLabel(Context ctx) {
        try {
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return "Net • --";
            Network net = cm.getActiveNetwork();
            if (net == null) return "Offline";
            NetworkCapabilities caps = cm.getNetworkCapabilities(net);
            if (caps == null) return "Net • --";
            boolean wifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
            boolean cell = caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR);
            int downKbps = caps.getLinkDownstreamBandwidthKbps();
            boolean metered = !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED);
            return classifyCallNetworkLabel(wifi, cell, downKbps, metered);
        } catch (Throwable ignored) {
            return "Net • --";
        }
    }

    // ── 8. Chat Media Cache Breakdown ───────────────────────────────────────

    public static boolean isCacheBreakdownEnabled(Context ctx) {
        return ctx != null && ZaxorPrefs.bool(ctx, ZaxorPrefs.WAVE_V_CACHE_BREAKDOWN, true);
    }

    public static CacheBreakdown computeCacheBreakdown(File... roots) {
        long img = 0L;
        long vid = 0L;
        long voice = 0L;
        long stk = 0L;
        long other = 0L;
        int[] count = { 0 };
        long[] buckets = { 0L, 0L, 0L, 0L, 0L };
        if (roots != null) {
            for (File root : roots) {
                walkCacheTree(root, 0, buckets, count);
            }
        }
        img = buckets[0];
        vid = buckets[1];
        voice = buckets[2];
        stk = buckets[3];
        other = buckets[4];
        return new CacheBreakdown(img, vid, voice, stk, other, count[0]);
    }

    private static void walkCacheTree(File dir, int depth, long[] buckets, int[] count) {
        if (dir == null || !dir.exists() || depth > 6 || count[0] > 5000) return;
        File[] children = dir.listFiles();
        if (children == null) return;
        for (File f : children) {
            if (count[0] > 5000) break;
            if (f.isDirectory()) {
                walkCacheTree(f, depth + 1, buckets, count);
            } else if (f.isFile()) {
                count[0]++;
                long len = Math.max(0L, f.length());
                String name = f.getName().toLowerCase(Locale.ROOT);
                String parent = dir.getName().toLowerCase(Locale.ROOT);
                if (parent.contains("sticker") || name.endsWith(".webp") || name.endsWith(".tgs")) {
                    buckets[3] += len;
                } else if (name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") || name.endsWith(".heic")) {
                    buckets[0] += len;
                } else if (name.endsWith(".mp4") || name.endsWith(".mkv") || name.endsWith(".mov") || name.endsWith(".webm")) {
                    buckets[1] += len;
                } else if (name.endsWith(".m4a") || name.endsWith(".aac") || name.endsWith(".ogg") || name.endsWith(".amr") || name.endsWith(".mp3")) {
                    buckets[2] += len;
                } else {
                    buckets[4] += len;
                }
            }
        }
    }

    public static String formatByteSize(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        double kb = bytes / 1024.0;
        if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb);
        double mb = kb / 1024.0;
        if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb);
        return String.format(Locale.US, "%.2f GB", mb / 1024.0);
    }

    public static String formatCacheSummary(Context ctx, boolean vietnamese) {
        if (ctx == null) return "";
        CacheBreakdown b = computeCacheBreakdown(ctx.getCacheDir(), ctx.getExternalCacheDir());
        Hits.chatMediaCacheBreakdown();
        if (vietnamese) {
            return "Tổng bộ nhớ đệm: " + formatByteSize(b.totalBytes()) + " (" + b.fileCount + " tệp)\n"
                    + "• Ảnh: " + formatByteSize(b.imageBytes) + "\n"
                    + "• Video: " + formatByteSize(b.videoBytes) + "\n"
                    + "• Thoại: " + formatByteSize(b.voiceBytes) + "\n"
                    + "• Sticker/GIF: " + formatByteSize(b.stickerBytes) + "\n"
                    + "• Khác: " + formatByteSize(b.otherBytes);
        }
        return "Total cache: " + formatByteSize(b.totalBytes()) + " (" + b.fileCount + " files)\n"
                + "• Images: " + formatByteSize(b.imageBytes) + "\n"
                + "• Videos: " + formatByteSize(b.videoBytes) + "\n"
                + "• Voice: " + formatByteSize(b.voiceBytes) + "\n"
                + "• Stickers/GIFs: " + formatByteSize(b.stickerBytes) + "\n"
                + "• Other: " + formatByteSize(b.otherBytes);
    }

    // ── 9. High-Contrast Chat Timestamps ────────────────────────────────────

    public static boolean isHighContrastTimestampsEnabled(Context ctx) {
        return ctx != null && ZaxorPrefs.bool(ctx, ZaxorPrefs.WAVE_V_HIGH_CONTRAST_TIMESTAMPS, false);
    }

    public static boolean isTimestampCandidate(String resName, CharSequence text) {
        if (resName != null && (resName.contains("timestamp") || resName.contains("time_header")
                || resName.contains("chat_time") || resName.contains("date_divider"))) {
            return true;
        }
        if (text == null) return false;
        String s = text.toString().trim();
        return s.length() >= 4 && s.length() <= 16 && TIMESTAMP_PATTERN.matcher(s).matches();
    }

    // ── 10. Mini Chat Bounds & Rotation Guard ───────────────────────────────

    public static boolean isMiniChatBoundsGuardEnabled(Context ctx) {
        return ctx == null || ZaxorPrefs.bool(ctx, ZaxorPrefs.WAVE_V_MINICHAT_BOUNDS_GUARD, true);
    }

    /**
     * Clamps floating Mini Chat coordinates inside current screen dimensions using default
     * TOP|LEFT anchoring. Prefer {@link #clampOverlayCoordinates(int, int, int, int, int, int, int, int)}
     * when {@code WindowManager.LayoutParams.gravity} is known.
     */
    public static int[] clampOverlayCoordinates(
            int x,
            int y,
            int width,
            int height,
            int displayW,
            int displayH,
            int minVisiblePx
    ) {
        return clampOverlayCoordinates(
                x, y, width, height, displayW, displayH, minVisiblePx, Gravity.TOP | Gravity.LEFT);
    }

    /**
     * Gravity-aware display-bounds clamping so portrait/landscape rotation or foldable hinge resizes
     * never strand Mini Chat overlays off-screen without corrupting CENTER or RIGHT/END offsets.
     */
    public static int[] clampOverlayCoordinates(
            int x,
            int y,
            int width,
            int height,
            int displayW,
            int displayH,
            int minVisiblePx,
            int gravity
    ) {
        if (displayW <= 0 || displayH <= 0) return new int[]{x, y};
        if (width == ViewGroup.LayoutParams.MATCH_PARENT || height == ViewGroup.LayoutParams.MATCH_PARENT) {
            return new int[]{x, y};
        }
        int visibleMin = Math.max(24, Math.min(minVisiblePx, Math.min(displayW, displayH) / 2));
        int effH = height > 0 ? height : visibleMin;

        int hGrav = gravity & Gravity.HORIZONTAL_GRAVITY_MASK;
        int clampedX = x;
        if (hGrav == 0 || hGrav == Gravity.LEFT) {
            int maxX = Math.max(0, displayW - visibleMin);
            clampedX = Math.max(0, Math.min(x, maxX));
        } else if (hGrav == Gravity.CENTER_HORIZONTAL) {
            int halfW = Math.max(0, displayW / 2);
            clampedX = Math.max(-halfW, Math.min(x, halfW));
        }
        // Gravity.RIGHT / Gravity.END / FILL_HORIZONTAL: preserve horizontal offsets untouched.

        int vGrav = gravity & Gravity.VERTICAL_GRAVITY_MASK;
        int clampedY = y;
        if (vGrav == 0 || vGrav == Gravity.TOP) {
            int maxY = Math.max(0, displayH - Math.min(effH, visibleMin));
            clampedY = Math.max(0, Math.min(y, maxY));
        } else if (vGrav == Gravity.CENTER_VERTICAL) {
            int halfH = Math.max(0, displayH / 2);
            clampedY = Math.max(-halfH, Math.min(y, halfH));
        }
        // Gravity.BOTTOM / FILL_VERTICAL: preserve vertical offsets untouched.

        return new int[]{clampedX, clampedY};
    }

    // ── Live Activity Sweep (Compact Sticker Bar, High-Contrast Timestamps, Call HUD, Drafts, Guards, Pinned Jump) ──

    private static void onActivityResumedInternal(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        syncClipboardCleanListener(activity);
        Window window = activity.getWindow();
        if (window == null || window.getDecorView() == null) return;
        final View decor = window.getDecorView();
        final String actName = activity.getClass().getName().toLowerCase(Locale.ROOT);
        final boolean isCallActivity = actName.contains("call") || actName.contains("voip");
        final boolean hudOn = isCallActivity && isCallNetworkHudEnabled(activity);
        final boolean compactSticker = isCompactStickerBarEnabled(activity);
        final boolean hiContrast = isHighContrastTimestampsEnabled(activity);
        final boolean confirmUnfriend = isConfirmUnfriendLeaveEnabled(activity);
        final boolean quickJumpPinned = isQuickJumpPinnedEnabled(activity);
        final boolean restoreDraft = isAutoSaveDraftsEnabled(activity);
        final boolean darkMode = (activity.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        final float density = activity.getResources().getDisplayMetrics().density;

        decor.post(() -> {
            try {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                syncCallNetworkHud(activity, decor, hudOn, density);
                if (compactSticker || hiContrast || confirmUnfriend || quickJumpPinned
                        || !SAVED_STICKER_BAR_HEIGHTS.isEmpty()
                        || !SAVED_TIMESTAMP_STYLES.isEmpty()
                        || !GUARDED_DESTRUCTIVE_VIEWS.isEmpty()
                        || !PINNED_BANNER_VIEWS.isEmpty()) {
                    sweepViews(decor, decor, compactSticker, hiContrast, confirmUnfriend, quickJumpPinned,
                            darkMode, density, new int[]{0});
                }
                if (restoreDraft) {
                    String key = resolveDraftConversationKey(activity);
                    if (key != null) {
                        EditText composer = findComposerEditText(decor, new int[]{0});
                        if (composer != null && TextUtils.isEmpty(composer.getText())) {
                            String saved = getDraft(key);
                            if (saved != null && !saved.isEmpty()) {
                                composer.setText(saved);
                                composer.setSelection(saved.length());
                                Hits.autoSaveChatDrafts();
                            }
                        }
                    }
                }
            } catch (Throwable failure) {
                ZaxorLog.swallowedOnce(Patch.HIGH_CONTRAST_CHAT_TIMESTAMPS, TAG, "activity sweep skipped", failure);
            }
        });
    }

    private static void syncCallNetworkHud(Activity activity, View decor, boolean show, float density) {
        WeakReference<TextView> existingRef = CALL_HUD_VIEWS.get(activity);
        TextView existing = existingRef != null ? existingRef.get() : null;
        if (existing == null && decor instanceof ViewGroup) {
            View tagged = decor.findViewWithTag(CALL_HUD_TAG);
            if (tagged instanceof TextView) {
                existing = (TextView) tagged;
            }
        }
        if (!show) {
            if (existing != null && existing.getParent() instanceof ViewGroup) {
                ((ViewGroup) existing.getParent()).removeView(existing);
            }
            CALL_HUD_VIEWS.remove(activity);
            return;
        }
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        if (existing == null) {
            TextView pill = new TextView(activity);
            pill.setTag(CALL_HUD_TAG);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
            pill.setTextColor(0xFFF8FAFC);
            int padH = Math.round(10f * density);
            int padV = Math.round(4f * density);
            pill.setPadding(padH, padV, padH, padV);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xB30F172A);
            bg.setCornerRadius(14f * density);
            bg.setStroke(Math.max(1, Math.round(density)), 0x6638BDF8);
            pill.setBackground(bg);
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.TOP | Gravity.END
            );
            lp.topMargin = Math.round(44f * density);
            lp.rightMargin = Math.round(12f * density);
            root.addView(pill, lp);
            CALL_HUD_VIEWS.put(activity, new WeakReference<>(pill));
            existing = pill;
            Hits.callNetworkQualityHud();
        } else if (existingRef == null || existingRef.get() != existing) {
            CALL_HUD_VIEWS.put(activity, new WeakReference<>(existing));
        }
        existing.setText(buildLiveNetworkLabel(activity));
    }

    static void sweepViews(
            View rootDecor,
            View node,
            boolean compactSticker,
            boolean hiContrast,
            boolean confirmUnfriend,
            boolean quickJumpPinned,
            boolean darkMode,
            float density,
            int[] visited
    ) {
        if (node == null || visited[0] >= MAX_SWEEP_NODES) return;
        visited[0]++;

        String resName = safeResName(node);
        if (resName.contains("sticker_suggest") || resName.contains("sticker_bar")
                || SAVED_STICKER_BAR_HEIGHTS.containsKey(node)) {
            ViewGroup.LayoutParams lp = node.getLayoutParams();
            if (lp != null) {
                if (compactSticker) {
                    if (!SAVED_STICKER_BAR_HEIGHTS.containsKey(node)) {
                        SAVED_STICKER_BAR_HEIGHTS.put(node, lp.height);
                    }
                    int compactH = computeCompactTrayHeightPx(lp.height, density, true);
                    if (compactH > 0 && compactH != lp.height) {
                        lp.height = compactH;
                        node.setLayoutParams(lp);
                        Hits.compactStickerPickerBar();
                    }
                } else {
                    Integer savedH = SAVED_STICKER_BAR_HEIGHTS.remove(node);
                    if (savedH != null && lp.height != savedH) {
                        lp.height = savedH;
                        node.setLayoutParams(lp);
                    }
                }
            }
        }

        CharSequence nodeLabel = node instanceof TextView
                ? ((TextView) node).getText()
                : node.getContentDescription();

        // Wire confirmUnfriendLeaveGroupPatch onto destructive Unfriend / Leave Group / Delete Chat views
        if (GUARDED_DESTRUCTIVE_VIEWS.containsKey(node)
                || Boolean.TRUE.equals(node.getTag(TAG_DESTRUCTIVE_GUARD_ATTACHED))) {
            if (!confirmUnfriend) {
                detachDestructiveActionGuard(node);
            }
        } else if (confirmUnfriend && isDestructiveRelationshipAction(nodeLabel)) {
            View target = resolveClickableActionTarget(node);
            if (target != null) {
                attachDestructiveActionGuard(target, nodeLabel.toString().trim());
            }
        }

        // Wire quickJumpPinnedMessagesPatch onto pinned banner views
        if (PINNED_BANNER_VIEWS.containsKey(node)
                || Boolean.TRUE.equals(node.getTag(TAG_PINNED_JUMP_ATTACHED))) {
            if (!quickJumpPinned) {
                detachPinnedBannerClickListener(node);
            }
        } else if (quickJumpPinned && isPinnedBannerCandidate(resName, nodeLabel)) {
            attachPinnedBannerClickListener(node, rootDecor);
        }

        if (node instanceof TextView) {
            TextView tv = (TextView) node;
            if (SAVED_TIMESTAMP_STYLES.containsKey(tv) || isTimestampCandidate(resName, tv.getText())) {
                if (hiContrast) {
                    if (!SAVED_TIMESTAMP_STYLES.containsKey(tv)) {
                        SAVED_TIMESTAMP_STYLES.put(tv, new SavedTimestampStyle(tv.getCurrentTextColor(), tv.getAlpha()));
                    }
                    tv.setAlpha(1.0f);
                    tv.setTextColor(darkMode ? 0xFFE2E8F0 : 0xFF1E293B);
                    Hits.highContrastChatTimestamps();
                } else {
                    SavedTimestampStyle saved = SAVED_TIMESTAMP_STYLES.remove(tv);
                    if (saved != null) {
                        tv.setTextColor(saved.color);
                        tv.setAlpha(saved.alpha);
                    }
                }
            }
        }

        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount() && visited[0] < MAX_SWEEP_NODES; i++) {
                sweepViews(rootDecor, vg.getChildAt(i), compactSticker, hiContrast,
                        confirmUnfriend, quickJumpPinned, darkMode, density, visited);
            }
        }
    }

    private static View resolveClickableActionTarget(View node) {
        if (node == null) return null;
        if (node.isClickable() || node.hasOnClickListeners()) return node;
        ViewParent parent = node.getParent();
        for (int hops = 0; hops < 2 && parent instanceof View; hops++) {
            View pView = (View) parent;
            if (pView.isClickable() || pView.hasOnClickListeners()) return pView;
            parent = pView.getParent();
        }
        return node;
    }

    static void attachDestructiveActionGuard(View target, String label) {
        if (target == null || Boolean.TRUE.equals(target.getTag(TAG_DESTRUCTIVE_GUARD_ATTACHED))) return;
        final String actionLabel = (label == null || label.isEmpty()) ? "Action" : label;
        final String actionKey = actionLabel.toLowerCase(Locale.ROOT) + "#" + System.identityHashCode(target);
        target.setTag(TAG_DESTRUCTIVE_GUARD_ATTACHED, Boolean.TRUE);
        GUARDED_DESTRUCTIVE_VIEWS.put(target, Boolean.TRUE);
        target.setOnTouchListener((v, event) -> {
            if (event == null || event.getActionMasked() != MotionEvent.ACTION_UP) {
                return false;
            }
            Context ctx = v.getContext();
            if (ctx != null && !isConfirmUnfriendLeaveEnabled(ctx)) {
                detachDestructiveActionGuard(v);
                return false;
            }
            float x = event.getX();
            float y = event.getY();
            if (v.getWidth() > 0 && v.getHeight() > 0
                    && (x < 0f || y < 0f || x > v.getWidth() || y > v.getHeight())) {
                return false;
            }
            if (!shouldInterceptDestructiveAction(true, actionKey, nowElapsedMs())) {
                return false;
            }
            v.setPressed(false);
            Hits.confirmUnfriendLeaveGroup();
            Activity host = ctx != null ? ZaloEnv.activityOf(ctx) : null;
            if (host != null && !host.isFinishing() && !host.isDestroyed()) {
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.CONFIRM_UNFRIEND_LEAVE_GROUP, host);
                    new AlertDialog.Builder(host)
                            .setTitle(vi ? "Xác nhận hành động" : "Confirm action")
                            .setMessage(vi
                                    ? "Bạn có chắc muốn thực hiện: \"" + actionLabel + "\"?"
                                    : "Are you sure you want to proceed with: \"" + actionLabel + "\"?")
                            .setNegativeButton(vi ? "Hủy" : "Cancel", (d, which) -> DESTRUCTIVE_LAST_TAP.remove(actionKey))
                            .setPositiveButton(vi ? "Xác nhận" : "Confirm", (d, which) -> {
                                DESTRUCTIVE_LAST_TAP.remove(actionKey);
                                v.performClick();
                            })
                            .setOnCancelListener(d -> DESTRUCTIVE_LAST_TAP.remove(actionKey))
                            .show();
                    return true;
                } catch (Throwable ignored) { }
            }
            if (ctx != null) {
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.CONFIRM_UNFRIEND_LEAVE_GROUP, ctx);
                    Toast.makeText(
                            ctx,
                            vi ? "Nhấn lại trong 4 giây để xác nhận: " + actionLabel
                                    : "Tap again within 4s to confirm: " + actionLabel,
                            Toast.LENGTH_SHORT
                    ).show();
                } catch (Throwable ignored) { }
            }
            return true;
        });
    }

    static void detachDestructiveActionGuard(View target) {
        if (target == null) return;
        GUARDED_DESTRUCTIVE_VIEWS.remove(target);
        if (Boolean.TRUE.equals(target.getTag(TAG_DESTRUCTIVE_GUARD_ATTACHED))) {
            target.setTag(TAG_DESTRUCTIVE_GUARD_ATTACHED, null);
            target.setOnTouchListener(null);
        }
    }

    static void attachPinnedBannerClickListener(View banner, View rootDecor) {
        if (banner == null || Boolean.TRUE.equals(banner.getTag(TAG_PINNED_JUMP_ATTACHED))) return;
        View.OnClickListener existing = readExistingClickListenerSafe(banner);
        SavedPinnedBannerState saved = new SavedPinnedBannerState(banner.isClickable(), existing);
        PINNED_BANNER_VIEWS.put(banner, saved);
        banner.setTag(TAG_PINNED_JUMP_ATTACHED, Boolean.TRUE);
        final WeakReference<View> rootRef = new WeakReference<>(rootDecor);
        final WeakReference<View.OnClickListener> origRef = existing != null ? new WeakReference<>(existing) : null;
        banner.setClickable(true);
        banner.setOnClickListener(v -> {
            Context ctx = v.getContext();
            if (ctx != null && !isQuickJumpPinnedEnabled(ctx)) {
                detachPinnedBannerClickListener(v);
                View.OnClickListener orig = origRef != null ? origRef.get() : null;
                if (orig != null) orig.onClick(v);
                return;
            }
            View root = rootRef.get();
            if (root == null) root = v.getRootView();
            boolean jumped = jumpChatListToPinnedOrTop(root);
            Hits.quickJumpPinnedMessages();
            if (!jumped) {
                View.OnClickListener orig = origRef != null ? origRef.get() : null;
                if (orig != null) orig.onClick(v);
            }
        });
    }

    static void detachPinnedBannerClickListener(View banner) {
        if (banner == null) return;
        SavedPinnedBannerState saved = PINNED_BANNER_VIEWS.remove(banner);
        if (Boolean.TRUE.equals(banner.getTag(TAG_PINNED_JUMP_ATTACHED))) {
            banner.setTag(TAG_PINNED_JUMP_ATTACHED, null);
            View.OnClickListener orig = (saved != null && saved.originalListenerRef != null)
                    ? saved.originalListenerRef.get()
                    : null;
            banner.setOnClickListener(orig);
            if (saved != null) {
                banner.setClickable(saved.wasClickable);
            }
        }
    }

    private static View.OnClickListener readExistingClickListenerSafe(View view) {
        if (view == null || !view.hasOnClickListeners()) return null;
        try {
            Field liField = View.class.getDeclaredField("mListenerInfo");
            liField.setAccessible(true);
            Object li = liField.get(view);
            if (li == null) return null;
            Field clickField = li.getClass().getDeclaredField("mOnClickListener");
            clickField.setAccessible(true);
            Object listener = clickField.get(li);
            return listener instanceof View.OnClickListener ? (View.OnClickListener) listener : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    static boolean jumpChatListToPinnedOrTop(View root) {
        if (root == null) return false;
        View list = findChatListView(root, new int[]{0});
        if (list == null) return false;
        try {
            if (list instanceof AbsListView) {
                ((AbsListView) list).setSelection(0);
                return true;
            }
            for (String mName : new String[]{"smoothScrollToPosition", "scrollToPosition", "setSelection"}) {
                try {
                    Method m = list.getClass().getMethod(mName, int.class);
                    m.setAccessible(true);
                    m.invoke(list, 0);
                    return true;
                } catch (Throwable ignored) { }
            }
            list.scrollTo(0, 0);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static View findChatListView(View node, int[] visited) {
        if (node == null || visited[0] >= MAX_SWEEP_NODES) return null;
        visited[0]++;
        if (node instanceof AbsListView) return node;
        String clsName = node.getClass().getName().toLowerCase(Locale.ROOT);
        if (clsName.contains("recyclerview") || clsName.contains("swipeitemlistview")
                || clsName.contains("touchlistview") || clsName.contains("chatlistview")) {
            return node;
        }
        if (node instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) node;
            for (int i = 0; i < vg.getChildCount() && visited[0] < MAX_SWEEP_NODES; i++) {
                View found = findChatListView(vg.getChildAt(i), visited);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static String safeResName(View view) {
        int id = view.getId();
        if (id == View.NO_ID || id <= 0) return "";
        try {
            return view.getResources().getResourceEntryName(id).toLowerCase(Locale.ROOT);
        } catch (Throwable ignored) {
            return "";
        }
    }

    static void clearTestState() {
        DESTRUCTIVE_LAST_TAP.clear();
        CHAT_DRAFTS.clear();
        SAVED_STICKER_BAR_HEIGHTS.clear();
        SAVED_TIMESTAMP_STYLES.clear();
        CALL_HUD_VIEWS.clear();
        GUARDED_DESTRUCTIVE_VIEWS.clear();
        PINNED_BANNER_VIEWS.clear();
        clipboardListener = null;
        clipboardAppContextRef = new WeakReference<>(null);
        selfWritingClipboard = false;
        lastSelfWrittenCleanText = null;
        lastSelfWriteElapsedMs = 0L;
        lastNonDefaultVoiceSpeed = 1.0f;
    }
}

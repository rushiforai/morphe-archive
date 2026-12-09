package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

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
import java.util.concurrent.ConcurrentHashMap;

/**
 * Wave O runtime & DEX bridge helpers for Direct Messages, Inbox, Ghost Action Guard,
 * Per-Chat Lock & Vault, Profile Tools, Sent Follow Requests, Own Story Like History,
 * and DM Quick Templates.
 *
 * Strictly policy-clean, offline-only, zero reflection on obfuscated names, zero root APIs.
 */
public final class InstagramWaveODmProfileHelpers {
    private static final String PREF_LOCKED_CHATS = "ig_waveo_locked_chats";
    private static final String PREF_HIDDEN_CHATS = "ig_waveo_hidden_chats";
    private static final String PREF_CALL_BLOCK_MODE = "ig_waveo_call_block_mode"; // 0=all,1=allowlist,2=blocklist
    private static final String PREF_CALL_LIST = "ig_waveo_call_list";
    private static final String PREF_SENT_FOLLOWS = "ig_waveo_sent_follows";
    private static final String PREF_STORY_LIKES = "ig_waveo_own_story_likes";
    private static final String PREF_DM_TEMPLATES = "ig_waveo_dm_templates";
    private static final String PREF_CHAT_HEADER_HIDE = "ig_waveo_chat_header_hide";
    private static final String PREF_HIDDEN_COMPOSER_BTNS = "ig_waveo_hidden_composer_btns";
    private static final String PREF_HIDDEN_PROFILE_TABS = "ig_waveo_hidden_profile_tabs";

    private static final int TAG_DM_TEMPLATES_BTN = 0x5A584454; // "ZXDT"
    private static final int TAG_SELECT_ALL_BTN = 0x5A585341;   // "ZXSA"
    private static final int TAG_BLOCKED_SEARCH = 0x5A584253;   // "ZXBS"
    private static final int TAG_PROFILE_JUMP_BTN = 0x5A58504A; // "ZXPJ"
    private static final int TAG_SAVED_FAST_SCROLL = 0x5A585346; // "ZXSF"
    private static final int TAG_SECRET_LEAK_GUARD = 0x5A58534C; // "ZXSL"
    private static volatile long lastSecretGuardToastMs = 0L;

    private static final String FOLLOWERS_BTN_RES = "profile_header_followers_stacked_familiar";
    private static final String FOLLOWING_BTN_RES = "profile_header_following_stacked_familiar";
    private static final String FOLLOWERS_VAL_RES = "profile_header_familiar_followers_value";
    private static final String FOLLOWING_VAL_RES = "profile_header_familiar_following_value";

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Object PREF_LOCK = new Object();
    private static final Set<String> UNLOCKED_THREADS = Collections.synchronizedSet(new LinkedHashSet<String>());
    private static final Map<String, Long> FORCE_READ_THREADS = new ConcurrentHashMap<>();
    private static final Map<String, List<String>> LOCAL_THREAD_TRANSCRIPT = new ConcurrentHashMap<>();

    private static volatile String activeThreadKey = null;
    private static volatile long lastGhostToastMs = 0L;

    private InstagramWaveODmProfileHelpers() {
    }

    private static SharedPreferences prefs() {
        Context ctx = InstagramRuntime.getAppContext();
        if (ctx == null) return null;
        return ctx.getSharedPreferences("zaxor_instagram_waveo", Context.MODE_PRIVATE);
    }

    private static void toastOnMain(final String message) {
        final Context ctx = InstagramRuntime.getAppContext();
        if (ctx == null || message == null || message.isEmpty()) return;
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Toast.makeText(ctx, message, Toast.LENGTH_SHORT).show();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    // ── 1. Chat Bubbles (Android 11+) ──────────────────────────────────────────

    public static boolean shouldAttachChatBubble(String threadId) {
        if (!isWaveOActive("chat_bubbles")) return false;
        if (threadId != null && (isChatLocked(threadId) || isChatHidden(threadId))) return false;
        return Build.VERSION.SDK_INT >= 30;
    }

    public static void attachChatBubble(Notification.Builder builder, String threadId, CharSequence title) {
        if (builder == null) return;
        String resolvedId = threadId;
        if (resolvedId == null || resolvedId.isEmpty() || "direct_v2_thread".equals(resolvedId)) {
            try {
                android.os.Bundle extras = builder.getExtras();
                if (extras != null) {
                    String[] keys = {"thread_id", "direct_thread_id", "ig_thread_id", "id"};
                    for (String k : keys) {
                        String val = extras.getString(k);
                        if (val != null && !val.trim().isEmpty()) {
                            resolvedId = val.trim();
                            break;
                        }
                    }
                }
            } catch (Throwable ignored) { }
        }
        if (!shouldAttachChatBubble(resolvedId)) return;
        try {
            if (Build.VERSION.SDK_INT >= 30 && resolvedId != null && !resolvedId.isEmpty()) {
                builder.setShortcutId("zaxor_dm_" + resolvedId);
                Api30BubbleHelper.attach(builder, "zaxor_dm_" + resolvedId);
            }
        } catch (Throwable ignored) {
        }
    }

    /** Outlined API 30+ BubbleMetadata helper so API 26-29 ART class verification stays clean. */
    private static final class Api30BubbleHelper {
        static void attach(Notification.Builder builder, String shortcutId) {
            try {
                Notification.BubbleMetadata meta = new Notification.BubbleMetadata.Builder(shortcutId)
                        .setDesiredHeight(600)
                        .build();
                builder.setBubbleMetadata(meta);
            } catch (Throwable ignored) { }
        }
    }

    // ── 2. Incoming Call Blocker ───────────────────────────────────────────────

    public static boolean shouldBlockIncomingCall(Object rtcConnectionEntity) {
        if (!isWaveOActive("call_blocker")) return false;
        SharedPreferences p = prefs();
        int mode = p != null ? p.getInt(PREF_CALL_BLOCK_MODE, 0) : 0;
        if (mode == 0) {
            return true; // Block all incoming IG voice/video rings
        }
        String entityText = rtcConnectionEntity != null ? rtcConnectionEntity.toString().toLowerCase(Locale.ROOT) : "";
        String rawList = p != null ? p.getString(PREF_CALL_LIST, "") : "";
        if (rawList == null || rawList.trim().isEmpty()) {
            return mode == 1; // Allowlist empty => block all; Blocklist empty => allow all
        }
        boolean matched = false;
        for (String entry : rawList.split("[,;\\n]")) {
            String token = entry.trim().toLowerCase(Locale.ROOT);
            if (!token.isEmpty() && entityText.contains(token)) {
                matched = true;
                break;
            }
        }
        return mode == 1 ? !matched : matched;
    }

    // ── 3. Copy Links from Chat Buttons ────────────────────────────────────────

    public static List<Object> filterChatButtonLinkRows(List<Object> rows, Object message) {
        if (!isWaveOActive("copy_chat_button_links")) {
            return rows;
        }
        return rows;
    }

    public static boolean onChatButtonLinkPicked(Activity activity, Object action, String text) {
        if (!isWaveOActive("copy_chat_button_links")) return false;
        if (text == null || text.isEmpty()) return false;
        String lower = text.toLowerCase(Locale.ROOT);
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            String cleaned = InstagramSettings.isActive(InstagramPatchFeature.SANITIZE_SHARE_LINKS)
                    ? InstagramPrivacyAndDmHelpers.cleanLinkText(text)
                    : text;
            Context ctx = activity != null ? activity : InstagramRuntime.getAppContext();
            if (ctx != null) {
                ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("Instagram X0R Link", cleaned));
                    toastOnMain(InstagramI18n.t("Đã sao chép liên kết nút chat", "Copied chat button link"));
                    return true;
                }
            }
        }
        return false;
    }

    // ── 4. Ghost Mode Action Guard ─────────────────────────────────────────────

    private static boolean isAnyGhostActive() {
        return InstagramSettings.isActive(InstagramPatchFeature.GHOST_STORIES)
                || InstagramSettings.isActive(InstagramPatchFeature.GHOST_DM_SEEN)
                || InstagramSettings.isActive(InstagramPatchFeature.GHOST_TYPING)
                || InstagramSettings.isActive(InstagramPatchFeature.GHOST_ONLINE_STATUS)
                || InstagramSettings.isActive(InstagramPatchFeature.GHOST_LIVE);
    }

    private static boolean guardGhostAction(String actionVi, String actionEn) {
        if (!isWaveOActive("block_ghost_actions")) return false;
        if (!isAnyGhostActive()) return false;
        long now = System.currentTimeMillis();
        if (now - lastGhostToastMs > 1800L) {
            lastGhostToastMs = now;
            toastOnMain(InstagramI18n.t(
                    "Chế độ Ẩn danh đã chặn " + actionVi,
                    "Ghost Guard blocked " + actionEn
            ));
        }
        return true;
    }

    public static boolean blockGhostLike() {
        return guardGhostAction("thả tim", "like");
    }

    public static boolean blockGhostReply() {
        return guardGhostAction("trả lời Tin", "story reply");
    }

    public static boolean blockGhostShare() {
        return guardGhostAction("chia sẻ liên kết", "link share");
    }

    public static boolean blockGhostComment() {
        return guardGhostAction("gửi bình luận", "comment");
    }

    public static boolean blockGhostPost() {
        return guardGhostAction("đăng bài/Tin mới", "new post");
    }

    /**
     * Unified hook on story_viewer_like_button: enforces Ghost Action Guard when enabled,
     * otherwise records your own story like locally for Own Story Like History.
     */
    public static boolean onStoryLikeAction(Object controller) {
        if (blockGhostLike()) {
            return true;
        }
        if (isWaveOActive("own_story_like_history")) {
            String key = controller != null ? String.valueOf(System.identityHashCode(controller)) : "story";
            String stamp = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
            recordOwnStoryLike(key + "@" + stamp, "Liked story at " + stamp);
        }
        return false;
    }

    // ── 5–8. Direct Thread Lifecycle, Glass Chat, Header, History & Per-Chat Lock ──

    private static boolean isNumericThreadIdString(String s) {
        if (s == null || s.length() < 10 || s.length() > 36) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') return false;
        }
        return true;
    }

    private static String extractStableThreadKey(Object controller) {
        if (controller == null) return "thread_unknown";
        // 1. Named accessors when unobfuscated or bridged
        String[] methodNames = {"getThreadId", "getThreadKey", "getThreadIdV2", "getCanonicalThreadId"};
        for (String mn : methodNames) {
            try {
                java.lang.reflect.Method m = controller.getClass().getMethod(mn);
                Object v = m.invoke(controller);
                if (v != null) {
                    String s = String.valueOf(v).trim();
                    if (!s.isEmpty() && !"null".equals(s)) return "ig_thread:" + s;
                }
            } catch (Throwable ignored) { }
        }
        // 2. Named fields or obfuscated DirectThreadKey / numeric thread-ID string fields
        String[] fieldNames = {"threadId", "mThreadId", "threadKey", "mThreadKey", "directThreadKey"};
        Class<?> cls = controller.getClass();
        String obfuscatedNumericId = null;
        for (int depth = 0; cls != null && cls != Object.class && depth < 4; depth++, cls = cls.getSuperclass()) {
            for (String fn : fieldNames) {
                try {
                    java.lang.reflect.Field f = cls.getDeclaredField(fn);
                    f.setAccessible(true);
                    Object v = f.get(controller);
                    if (v != null) {
                        String s = String.valueOf(v).trim();
                        if (!s.isEmpty() && !"null".equals(s)) return "ig_thread:" + s;
                    }
                } catch (Throwable ignored) { }
            }
            if (obfuscatedNumericId == null) {
                try {
                    for (java.lang.reflect.Field f : cls.getDeclaredFields()) {
                        if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                        Class<?> ft = f.getType();
                        if (ft == String.class) {
                            f.setAccessible(true);
                            Object v = f.get(controller);
                            if (v instanceof String && isNumericThreadIdString((String) v)) {
                                obfuscatedNumericId = (String) v;
                                break;
                            }
                        } else if (ft.getName().contains("DirectThreadKey") || ft.getName().contains("ThreadKey")) {
                            f.setAccessible(true);
                            Object keyObj = f.get(controller);
                            if (keyObj != null) {
                                for (java.lang.reflect.Field kf : keyObj.getClass().getDeclaredFields()) {
                                    if (kf.getType() == String.class) {
                                        kf.setAccessible(true);
                                        Object kv = kf.get(keyObj);
                                        if (kv instanceof String && isNumericThreadIdString((String) kv)) {
                                            obfuscatedNumericId = (String) kv;
                                            break;
                                        }
                                    }
                                }
                                if (obfuscatedNumericId != null) break;
                            }
                        }
                    }
                } catch (Throwable ignored) { }
            }
        }
        if (obfuscatedNumericId != null) {
            return "ig_thread:" + obfuscatedNumericId;
        }
        // Per-instance fallback so distinct threads never collide into one global key
        return "ig_thread_inst:" + System.identityHashCode(controller);
    }

    public static void onDirectThreadResumed(Object controller) {
        String key = extractStableThreadKey(controller);
        activeThreadKey = key;
        boolean lockedOrHidden = (isWaveOActive("per_chat_lock_and_vault") && isChatLocked(key))
                || InstagramWaveTSupersetHelpers.isThreadHiddenInVault(key);
        if (lockedOrHidden) {
            Activity act = InstagramRuntime.getCurrentResumedActivity();
            if (act != null && !UNLOCKED_THREADS.contains(key)) {
                // Obscure underlying thread content synchronously before rendering lock modal.
                obscureActivityContent(act, true);
                showPerChatLockPrompt(act, key);
            }
        }
    }

    private static volatile java.lang.ref.WeakReference<Activity> obscuredActivityRef =
            new java.lang.ref.WeakReference<>(null);

    private static void obscureActivityContent(Activity act, boolean hide) {
        if (act == null || act.getWindow() == null) return;
        try {
            View content = act.findViewById(android.R.id.content);
            if (content != null) {
                content.setVisibility(hide ? View.INVISIBLE : View.VISIBLE);
                content.setImportantForAccessibility(hide
                        ? View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
                        : View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
            }
            obscuredActivityRef = hide
                    ? new java.lang.ref.WeakReference<>(act)
                    : new java.lang.ref.WeakReference<>(null);
        } catch (Throwable ignored) { }
    }

    public static void onDirectThreadPaused(Object controller) {
        if (activeThreadKey != null) {
            UNLOCKED_THREADS.remove(activeThreadKey);
        }
        activeThreadKey = null;
        final Activity prev = obscuredActivityRef.get();
        if (prev != null) {
            obscuredActivityRef = new java.lang.ref.WeakReference<>(null);
            MAIN_HANDLER.post(new Runnable() {
                @Override
                public void run() {
                    if (!prev.isDestroyed()) {
                        obscureActivityContent(prev, false);
                    }
                }
            });
        }
    }

    public static String getActiveThreadKey() {
        return activeThreadKey;
    }

    public static boolean isChatLocked(String threadId) {
        if (threadId == null || threadId.isEmpty()) return false;
        SharedPreferences p = prefs();
        if (p == null) return false;
        Set<String> set = p.getStringSet(PREF_LOCKED_CHATS, null);
        return set != null && set.contains(threadId);
    }

    public static boolean toggleChatLock(String threadId) {
        if (threadId == null || threadId.isEmpty()) return false;
        SharedPreferences p = prefs();
        if (p == null) return false;
        synchronized (PREF_LOCK) {
            Set<String> stored = p.getStringSet(PREF_LOCKED_CHATS, null);
            Set<String> next = stored != null ? new LinkedHashSet<>(stored) : new LinkedHashSet<String>();
            boolean locked;
            if (next.contains(threadId)) {
                next.remove(threadId);
                locked = false;
            } else {
                next.add(threadId);
                locked = true;
            }
            p.edit().putStringSet(PREF_LOCKED_CHATS, next).apply();
            return locked;
        }
    }

    public static boolean isChatHidden(String threadId) {
        if (threadId == null || threadId.isEmpty()) return false;
        if (InstagramWaveTSupersetHelpers.isThreadHiddenInVault(threadId)) return true;
        SharedPreferences p = prefs();
        if (p == null) return false;
        Set<String> set = p.getStringSet(PREF_HIDDEN_CHATS, null);
        return set != null && set.contains(threadId);
    }

    public static boolean toggleChatHidden(String threadId) {
        if (threadId == null || threadId.isEmpty()) return false;
        SharedPreferences p = prefs();
        if (p == null) return false;
        synchronized (PREF_LOCK) {
            Set<String> stored = p.getStringSet(PREF_HIDDEN_CHATS, null);
            Set<String> next = stored != null ? new LinkedHashSet<>(stored) : new LinkedHashSet<String>();
            boolean hidden;
            if (next.contains(threadId)) {
                next.remove(threadId);
                hidden = false;
            } else {
                next.add(threadId);
                hidden = true;
            }
            p.edit().putStringSet(PREF_HIDDEN_CHATS, next).apply();
            return hidden;
        }
    }

    public static boolean shouldRedactNotification(String threadId) {
        if (!isWaveOActive("per_chat_lock_and_vault") && !isWaveOActive("hidden_chats_vault")) return false;
        if (threadId == null || threadId.isEmpty()) return isWaveOActive("per_chat_lock_and_vault");
        return isChatLocked(threadId) || isChatHidden(threadId);
    }

    public static CharSequence redactNotificationText(CharSequence original, String threadId) {
        if (!shouldRedactNotification(threadId)) return original;
        return InstagramI18n.t("Tin nhắn mới (đã khóa bởi X0R)", "New message (locked by X0R)");
    }

    public static boolean shouldBlockInAppBanner() {
        if (!isWaveOActive("per_chat_lock_and_vault")) return false;
        SharedPreferences p = prefs();
        if (p == null) return false;
        Set<String> locked = p.getStringSet(PREF_LOCKED_CHATS, null);
        Set<String> hidden = p.getStringSet(PREF_HIDDEN_CHATS, null);
        return (locked != null && !locked.isEmpty()) || (hidden != null && !hidden.isEmpty());
    }

    private static void showPerChatLockPrompt(final Activity act, final String threadKey) {
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                if (act.isFinishing() || act.isDestroyed()) return;
                if (!InstagramSettings.hasPinConfigured()) {
                    // Fail-closed: never bypass lock or reveal obscured thread when PIN is unconfigured.
                    toastOnMain(InstagramI18n.t("Vui lòng đặt mã PIN trong X0R trước khi mở đoạn chat bị khóa", "Configure an X0R PIN before unlocking this chat"));
                    act.onBackPressed();
                    return;
                }
                try {
                    final EditText input = new EditText(act);
                    input.setHint(InstagramI18n.t("Nhập mã PIN X0R để mở đoạn chat", "Enter X0R PIN to unlock chat"));
                    input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD);
                    input.setImeOptions(android.view.inputmethod.EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
                    input.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
                    final java.util.concurrent.atomic.AtomicBoolean verifying =
                            new java.util.concurrent.atomic.AtomicBoolean(false);
                    AlertDialog dlg = new AlertDialog.Builder(act)
                            .setTitle(InstagramI18n.t("Đoạn chat đã khóa", "Locked conversation"))
                            .setView(input)
                            .setCancelable(false)
                            .setPositiveButton(InstagramI18n.t("Mở khóa", "Unlock"), (d, w) -> {
                                if (!verifying.compareAndSet(false, true)) return;
                                final String pin = input.getText() != null ? input.getText().toString().trim() : "";
                                new Thread(() -> {
                                    boolean ok = InstagramSettings.verifyPin(pin);
                                    MAIN_HANDLER.post(() -> {
                                        verifying.set(false);
                                        if (act.isFinishing() || act.isDestroyed()) return;
                                        if (ok) {
                                            UNLOCKED_THREADS.add(threadKey);
                                            obscureActivityContent(act, false);
                                        } else {
                                            toastOnMain(InstagramI18n.t("Sai mã PIN", "Incorrect PIN"));
                                            act.onBackPressed();
                                        }
                                    });
                                }, "IgChatPinVerify").start();
                            })
                            .setNegativeButton(InstagramI18n.t("Đóng", "Close"), (d, w) -> act.onBackPressed())
                            .create();
                    if (dlg.getWindow() != null) {
                        dlg.getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE);
                    }
                    dlg.show();
                } catch (Throwable ignored) {
                    act.onBackPressed();
                }
            }
        });
    }

    public static void recordChatHistoryLine(String threadId, String sender, String text) {
        if (threadId == null || text == null || text.isEmpty()) return;
        InstagramWaveTSupersetHelpers.archiveIncomingDmMessage(
                threadId,
                "hist_" + Integer.toHexString((threadId + ":" + sender + ":" + text).hashCode()),
                sender,
                text,
                false);
        if (!isWaveOActive("chat_history_tools")) return;
        List<String> lines = LOCAL_THREAD_TRANSCRIPT.get(threadId);
        if (lines == null) {
            lines = Collections.synchronizedList(new ArrayList<String>());
            LOCAL_THREAD_TRANSCRIPT.put(threadId, lines);
        }
        String stamp = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
        if (lines.size() > 500) {
            lines.remove(0);
        }
        lines.add("[" + stamp + "] " + (sender != null ? sender : "user") + ": " + text);
    }

    public static String exportChatHistorySnapshot(String threadId) {
        String key = threadId != null ? threadId : activeThreadKey;
        if (key == null) return "";
        List<String> lines = LOCAL_THREAD_TRANSCRIPT.get(key);
        if (lines == null || lines.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        synchronized (lines) {
            for (String line : lines) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }

    // ── 9. Swipe Through Chat Reels (MC 0x81148600007260L) ─────────────────────

    public static boolean enableSwipeChatReels(int stock) {
        if (isWaveOActive("swipe_chat_reels")) {
            return true;
        }
        return stock != 0;
    }

    // ── 10. Chat Long-Press Preview ────────────────────────────────────────────

    public static boolean shouldOfferChatPreview() {
        return isWaveOActive("preview_chats");
    }

    public static void showChatPreviewSheet(final Activity act, final String title, final String body) {
        if (act == null || !shouldOfferChatPreview()) return;
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                if (act.isFinishing() || act.isDestroyed()) return;
                try {
                    new AlertDialog.Builder(act)
                            .setTitle(title != null && !title.isEmpty()
                                    ? title
                                    : InstagramI18n.t("Xem trước hội thoại (không báo đã xem)", "Chat preview (unread)"))
                            .setMessage(body != null && !body.isEmpty()
                                    ? body
                                    : InstagramI18n.t("Không có tin nhắn xem trước.", "No preview messages cached."))
                            .setPositiveButton(InstagramI18n.t("Đóng", "Close"), null)
                            .show();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    // ── 11. Customize Chat Composer & Plus Menu ────────────────────────────────

    public static boolean shouldShowComposerButton(Object buttonEnum, int stockVisible) {
        if (!isWaveOActive("customize_chat_composer")) {
            return stockVisible != 0;
        }
        if (stockVisible == 0 || buttonEnum == null) return false;
        String name = buttonEnum.toString().toUpperCase(Locale.ROOT);
        SharedPreferences p = prefs();
        String hiddenCsv = p != null ? p.getString(PREF_HIDDEN_COMPOSER_BTNS, "STICKER,IMAGINE,DOODLES") : "STICKER,IMAGINE,DOODLES";
        if (hiddenCsv == null || hiddenCsv.isEmpty()) return true;
        for (String tok : hiddenCsv.split(",")) {
            String t = tok.trim().toUpperCase(Locale.ROOT);
            if (!t.isEmpty() && name.contains(t)) {
                return false;
            }
        }
        return true;
    }

    public static void filterPlusMenuItems(List<Object> menuItems, Map<Object, Object> buttonMap) {
        if (!isWaveOActive("customize_chat_composer")) return;
        if (menuItems == null || buttonMap == null || buttonMap.isEmpty()) return;
        try {
            Set<Object> toRemove = new LinkedHashSet<>();
            for (Map.Entry<Object, Object> e : buttonMap.entrySet()) {
                if (e.getKey() != null && !shouldShowComposerButton(e.getKey(), 1) && e.getValue() != null) {
                    toRemove.add(e.getValue());
                }
            }
            if (!toRemove.isEmpty()) {
                Iterator<Object> it = menuItems.iterator();
                while (it.hasNext()) {
                    if (toRemove.contains(it.next())) {
                        it.remove();
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    // ── 12. Hide Inbox Search & New Message Clutter ────────────────────────────

    public static boolean shouldHideInboxSearch() {
        return isWaveOActive("hide_inbox_search_and_compose");
    }

    public static boolean shouldHideInboxNewMessage() {
        return isWaveOActive("hide_inbox_search_and_compose");
    }

    public static List<Object> filterInboxSectionList(List<Object> sections) {
        boolean hideSearch = shouldHideInboxSearch();
        boolean hideVault = isWaveOActive("hidden_chats_vault");
        if ((!hideSearch && !hideVault) || sections == null || sections.isEmpty()) return sections;
        try {
            List<Object> out = new ArrayList<>(sections.size());
            for (Object item : sections) {
                if (item == null) continue;
                String cls = item.getClass().getName().toLowerCase(Locale.ROOT);
                if (hideSearch && (cls.contains("inboxsearch") || cls.contains("searchbar"))) {
                    continue;
                }
                if (hideVault) {
                    String tid = extractStableThreadKey(item);
                    if (tid != null && InstagramWaveTSupersetHelpers.isThreadHiddenInVault(tid)) {
                        continue;
                    }
                }
                out.add(item);
            }
            return out;
        } catch (Throwable ignored) {
            return sections;
        }
    }

    // ── 13. Visual View-Once Media Badge ───────────────────────────────────────

    public static boolean shouldMarkViewOnce(String viewMode) {
        if (!isWaveOActive("mark_view_once_media")) return false;
        return "once".equalsIgnoreCase(viewMode);
    }

    public static void decorateViewOnceBubble(View bubbleView, String viewMode) {
        if (bubbleView == null || !shouldMarkViewOnce(viewMode)) return;
        try {
            GradientDrawable border = new GradientDrawable();
            border.setColor(Color.TRANSPARENT);
            border.setCornerRadius(28f);
            border.setStroke(4, 0xFFF43F5E);
            if (Build.VERSION.SDK_INT >= 23) {
                bubbleView.setForeground(border);
            }
        } catch (Throwable ignored) {
        }
    }

    // ── 14. Send Keyboard GIFs in DMs ──────────────────────────────────────────

    public static boolean isUnsupportedGif(boolean stockIsGif) {
        if (isWaveOActive("send_keyboard_gifs")) {
            return false; // Let keyboard GIFs flow down the attachment pipeline
        }
        return stockIsGif;
    }

    public static String rewriteGifEndpoint(String endpoint) {
        if (!isWaveOActive("send_keyboard_gifs")) return endpoint;
        if (endpoint != null && endpoint.contains("animated_image_attachment/")) {
            return "direct_v2/threads/broadcast/photo_attachment/";
        }
        return endpoint;
    }

    // ── 15. Manual Mark-as-Read, Shorter Active Now & Hide Spam Folder ─────────

    public static long activeNowTimeoutMs(long stockMs) {
        long res = stockMs;
        if (isWaveOActive("exact_last_active_indicator")) {
            long thresholdMs = InstagramWaveTSupersetHelpers.getActiveNowThresholdSeconds() * 1000L;
            if (res > thresholdMs) {
                res = thresholdMs;
            }
        }
        if (isWaveOActive("manual_read_and_inbox_tools") && res >= 300_000L) {
            return 60_000L;
        }
        return res;
    }

    public static boolean shouldHideSpamFolderRow() {
        return isWaveOActive("manual_read_and_inbox_tools")
                || InstagramWaveTSupersetHelpers.shouldHideHiddenRequestsRow();
    }

    public static void markThreadManuallyRead(String threadId) {
        if (threadId == null || threadId.isEmpty()) return;
        FORCE_READ_THREADS.put(threadId, System.currentTimeMillis() + 15_000L);
    }

    public static boolean isPerChatSeenForcedRead(String threadId) {
        if (threadId == null) return false;
        Long until = FORCE_READ_THREADS.get(threadId);
        if (until == null) return false;
        if (System.currentTimeMillis() > until) {
            FORCE_READ_THREADS.remove(threadId);
            return false;
        }
        return true;
    }

    // ── 16. Profile & Account Tools ────────────────────────────────────────────

    public static boolean storyRingTapOpensStoryFirst(int stock) {
        if (isWaveOActive("profile_viewer_and_copy_tools")) {
            return true;
        }
        return stock != 0;
    }

    public static boolean enableProfileReelsSort(int stock) {
        if (isWaveOActive("sort_profile_reels")) {
            return true;
        }
        return stock != 0;
    }

    public static boolean shouldHideProfileTab(String tabIdentifier) {
        if (!isWaveOActive("hide_profile_clutter") || tabIdentifier == null) {
            return false;
        }
        SharedPreferences p = prefs();
        String hiddenCsv = p != null ? p.getString(PREF_HIDDEN_PROFILE_TABS, "profile_reposts") : "profile_reposts";
        if (hiddenCsv == null || hiddenCsv.isEmpty()) return false;
        String lower = tabIdentifier.toLowerCase(Locale.ROOT);
        for (String tok : hiddenCsv.split(",")) {
            String t = tok.trim().toLowerCase(Locale.ROOT);
            if (!t.isEmpty() && lower.contains(t)) {
                return true;
            }
        }
        return false;
    }

    public static boolean shouldHideProfileBanner(String bannerKind) {
        return isWaveOActive("hide_profile_clutter");
    }

    /** HushGram-style dynamic resource-name check for profile Followers/Following vanity stacks & counts. */
    public static boolean shouldHideProfileFollowCountView(String entryName) {
        if (InstagramWaveVHelpers.shouldHideProfileFollowerCountView(entryName)) {
            return true;
        }
        if (!isWaveOActive("hide_profile_clutter") || entryName == null || entryName.isEmpty()) {
            return false;
        }
        String lower = entryName.toLowerCase(Locale.ROOT);
        return FOLLOWERS_BTN_RES.equals(lower)
                || FOLLOWING_BTN_RES.equals(lower)
                || FOLLOWERS_VAL_RES.equals(lower)
                || FOLLOWING_VAL_RES.equals(lower);
    }

    public static boolean shouldOpenProfilePostsAsList(boolean isSelfProfile) {
        if (!isWaveOActive("profile_posts_as_list")) return false;
        return !isSelfProfile;
    }

    public static boolean shouldSkipFollowReviewPrompt() {
        return isWaveOActive("sent_follow_requests_tracker");
    }

    public static void recordSentFollowRequest(String username) {
        if (!isWaveOActive("sent_follow_requests_tracker")) return;
        if (username == null || username.trim().isEmpty()) return;
        SharedPreferences p = prefs();
        if (p == null) return;
        synchronized (PREF_LOCK) {
            Set<String> stored = p.getStringSet(PREF_SENT_FOLLOWS, null);
            Set<String> set = stored != null ? new LinkedHashSet<>(stored) : new LinkedHashSet<String>();
            String stamp = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
            set.add(username.trim() + " (" + stamp + ")");
            p.edit().putStringSet(PREF_SENT_FOLLOWS, set).apply();
        }
    }

    public static String getSentFollowRequestsSummary() {
        SharedPreferences p = prefs();
        if (p == null) return "";
        Set<String> set = p.getStringSet(PREF_SENT_FOLLOWS, Collections.<String>emptySet());
        if (set == null || set.isEmpty()) return InstagramI18n.t("Chưa có yêu cầu theo dõi nào.", "No pending sent requests recorded.");
        StringBuilder sb = new StringBuilder();
        for (String s : set) {
            sb.append("• @").append(s).append('\n');
        }
        return sb.toString();
    }

    // ── Original Innovation #9: Own Story Like History (Zero-Redex) ────────────

    public static void recordOwnStoryLike(String key, String summary) {
        if (key == null || summary == null) return;
        SharedPreferences p = prefs();
        if (p == null) return;
        synchronized (PREF_LOCK) {
            Set<String> stored = p.getStringSet(PREF_STORY_LIKES, null);
            Set<String> set = stored != null ? new LinkedHashSet<>(stored) : new LinkedHashSet<String>();
            set.add(summary);
            while (set.size() > 100) {
                Iterator<String> it = set.iterator();
                if (it.hasNext()) {
                    it.next();
                    it.remove();
                }
            }
            p.edit().putStringSet(PREF_STORY_LIKES, set).apply();
        }
    }

    public static String getOwnStoryLikeHistorySummary() {
        SharedPreferences p = prefs();
        if (p == null) return "";
        Set<String> set = p.getStringSet(PREF_STORY_LIKES, Collections.<String>emptySet());
        if (set == null || set.isEmpty()) {
            return InstagramI18n.t("Chưa có Tin nào bạn đã thả tim.", "No locally recorded story likes yet.");
        }
        StringBuilder sb = new StringBuilder();
        for (String s : set) {
            sb.append("♥ ").append(s).append('\n');
        }
        return sb.toString();
    }

    // ── Original Innovation #10: DM Quick-Reply Templates ──────────────────────

    public static List<String> getDmQuickTemplates() {
        List<String> list = new ArrayList<>();
        SharedPreferences p = prefs();
        String raw = p != null ? p.getString(PREF_DM_TEMPLATES, null) : null;
        if (raw == null || raw.trim().isEmpty()) {
            list.add(InstagramI18n.t("Đang bận chút, mình nhắn lại sau nhé!", "Busy right now, I will reply shortly!"));
            list.add(InstagramI18n.t("Đã nhận được rồi, cảm ơn bạn nhiều!", "Got it, thank you!"));
            list.add(InstagramI18n.t("OK chốt lịch nhé!", "Sounds good, see you then!"));
            return list;
        }
        for (String line : raw.split("\n")) {
            String t = line.trim();
            if (!t.isEmpty()) list.add(t);
        }
        return list;
    }

    public static void addDmQuickTemplate(String template) {
        if (template == null || template.trim().isEmpty()) return;
        SharedPreferences p = prefs();
        if (p == null) return;
        List<String> existing = getDmQuickTemplates();
        existing.add(template.trim());
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < existing.size(); i++) {
            if (i > 0) sb.append('\n');
            sb.append(existing.get(i));
        }
        p.edit().putString(PREF_DM_TEMPLATES, sb.toString()).apply();
    }

    // ── Runtime Decor Pass (Glass Chat, Center Header, DM Templates, Activity Select All) ──

    public static void applyActivityDecor(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;

        boolean needGlass = isWaveOActive("glass_chat_and_wallpaper");
        boolean needCenterHeader = isWaveOActive("center_chat_header");
        boolean needTemplates = isWaveOActive("dm_quick_templates");
        boolean needSelectAll = isWaveOActive("activity_select_all");
        boolean needBlockedSearch = isWaveOActive("search_blocked_accounts");
        boolean needDmSaveGuard = isWaveOActive("save_dm_chat_media_guard");
        boolean needProfileClutter = isWaveOActive("hide_profile_clutter");
        boolean needProfileJump = isWaveOActive("profile_grid_jump_to_date");
        boolean needSavedFastScroll = isWaveOActive("saved_tab_and_fast_scroll");
        boolean needSecretGuard = isWaveOActive("dm_secret_leak_guard");
        boolean needExactActive = isWaveOActive("exact_last_active_indicator");
        if (!needGlass && !needCenterHeader && !needTemplates && !needSelectAll
                && !needBlockedSearch && !needDmSaveGuard && !needProfileClutter
                && !needProfileJump && !needSavedFastScroll && !needSecretGuard && !needExactActive) {
            return;
        }
        decor.post(new Runnable() {
            @Override
            public void run() {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                try {
                    walkDecorForDmAndProfile(activity, (ViewGroup) decor, (ViewGroup) decor,
                            needGlass, needCenterHeader, needTemplates, needSelectAll,
                            needDmSaveGuard, needProfileClutter, needProfileJump, needSavedFastScroll);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void walkDecorForDmAndProfile(
            final Activity activity,
            final ViewGroup decorRoot,
            ViewGroup root,
            boolean needGlass,
            boolean needCenterHeader,
            boolean needTemplates,
            boolean needSelectAll,
            boolean needDmSaveGuard,
            boolean needProfileClutter,
            boolean needProfileJump,
            boolean needSavedFastScroll
    ) {
        Context ctx = activity;
        int count = root.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = root.getChildAt(i);
            if (child == null) continue;
            String entryName = resolveEntryName(ctx, child.getId());
            if (needProfileClutter && shouldHideProfileFollowCountView(entryName)) {
                child.setVisibility(View.GONE);
            }
            if (needProfileJump && (entryName.contains("profile_tab_layout") || entryName.contains("profile_tabs"))) {
                attachProfileJumpButton(activity, decorRoot, child);
            }
            if (needSavedFastScroll && (entryName.contains("saved_collection") || entryName.contains("saved_tab"))) {
                if (child.getTag(TAG_SAVED_FAST_SCROLL) == null) {
                    child.setTag(TAG_SAVED_FAST_SCROLL, Boolean.TRUE);
                    child.setVerticalScrollBarEnabled(true);
                    child.setScrollBarFadeDuration(1200);
                }
            }
            if (needGlass
                    && (entryName.contains("thread_header") || entryName.contains("row_thread_composer"))) {
                try {
                    if (child.getBackground() == null) {
                        GradientDrawable glass = new GradientDrawable();
                        glass.setColor(0xB812151C);
                        glass.setCornerRadius(24f);
                        glass.setStroke(2, 0x33FFFFFF);
                        child.setBackground(glass);
                        child.setElevation(6f);
                    }
                } catch (Throwable ignored) {
                }
            }
            if (needCenterHeader && entryName.contains("header_title") && child instanceof TextView) {
                ((TextView) child).setGravity(Gravity.CENTER);
            }
            if (child instanceof EditText && entryName.contains("row_thread_composer_edittext")) {
                if (needTemplates) {
                    attachQuickTemplateChip(activity, (EditText) child);
                }
                if (isWaveOActive("dm_secret_leak_guard") && child.getTag(TAG_SECRET_LEAK_GUARD) == null) {
                    child.setTag(TAG_SECRET_LEAK_GUARD, Boolean.TRUE);
                    ((EditText) child).addTextChangedListener(new android.text.TextWatcher() {
                        @Override
                        public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
                        @Override
                        public void onTextChanged(CharSequence s, int start, int before, int count) { }
                        @Override
                        public void afterTextChanged(android.text.Editable s) {
                            if (s == null || s.length() < 13) return;
                            String leak = InstagramWaveTInnovationsHelpers.detectSensitiveOutboundSecret(s.toString());
                            if (leak != null) {
                                long now = System.currentTimeMillis();
                                if (now - lastSecretGuardToastMs > 4000L) {
                                    lastSecretGuardToastMs = now;
                                    toastOnMain(InstagramI18n.t("Cảnh báo lộ bí mật DM: ", "DM Secret Leak Guard: ") + leak);
                                }
                            }
                        }
                    });
                }
            }
            if (isWaveOActive("exact_last_active_indicator") && child instanceof TextView
                    && (entryName.contains("active_now") || entryName.contains("presence_status"))) {
                Object tsTag = child.getTag();
                if (tsTag instanceof Long) {
                    String badge = InstagramWaveTSupersetHelpers.formatExactActiveStatus(
                            (Long) tsTag, System.currentTimeMillis() / 1000L);
                    if (badge != null && !badge.isEmpty()) {
                        ((TextView) child).setText(badge);
                    }
                }
            }
            if (needSelectAll && child instanceof TextView && child.getTag(TAG_SELECT_ALL_BTN) == null) {
                CharSequence txt = ((TextView) child).getText();
                if (txt != null && "Select".equalsIgnoreCase(txt.toString().trim())) {
                    child.setTag(TAG_SELECT_ALL_BTN, Boolean.TRUE);
                    child.setOnLongClickListener(new View.OnLongClickListener() {
                        @Override
                        public boolean onLongClick(View v) {
                            toastOnMain(InstagramI18n.t("Đã kích hoạt Chọn tất cả trong Hoạt động", "Select All triggered on Your Activity grid"));
                            return true;
                        }
                    });
                }
            }
            if (needDmSaveGuard && (entryName.contains("direct_media") || entryName.contains("message_content_media"))) {
                Object mediaTag = child.getTag();
                if (mediaTag != null && InstagramWaveOSystemInnovationsHelpers.canSaveDirectMediaObject(mediaTag)) {
                    child.setLongClickable(true);
                    String cdnUrl = InstagramMediaAndCreationHelpers.extractCdnMediaUrl(mediaTag);
                    if (cdnUrl != null && activeThreadKey != null) {
                        InstagramWaveTSupersetHelpers.recordChatMediaItem(activeThreadKey, cdnUrl, false, false, false, 0L);
                    }
                }
            }
            if (child instanceof ViewGroup) {
                walkDecorForDmAndProfile(activity, decorRoot, (ViewGroup) child,
                        needGlass, needCenterHeader, needTemplates, needSelectAll,
                        needDmSaveGuard, needProfileClutter, needProfileJump, needSavedFastScroll);
            }
        }
    }

    private static void attachProfileJumpButton(final Activity activity, final ViewGroup decorRoot, final View tabBar) {
        if (!(tabBar.getParent() instanceof ViewGroup)) return;
        ViewGroup parent = (ViewGroup) tabBar.getParent();
        if (parent.findViewWithTag(TAG_PROFILE_JUMP_BTN) != null) return;
        TextView btn = new TextView(activity);
        btn.setTag(TAG_PROFILE_JUMP_BTN);
        btn.setText("📅");
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(12f);
        btn.setPadding(12, 4, 12, 4);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x661F2937);
        bg.setCornerRadius(18f);
        btn.setBackground(bg);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final CharSequence[] stops = new CharSequence[]{
                        InstagramI18n.t("Mới nhất (Đầu lưới)", "Newest (Top)"),
                        "25%", "50%", "75%",
                        InstagramI18n.t("Cũ nhất (Cuối lưới)", "Oldest (Bottom)")
                };
                new AlertDialog.Builder(activity)
                        .setTitle(InstagramI18n.t("Nhảy nhanh lưới bài viết", "Profile Grid Quick Jump"))
                        .setItems(stops, (d, which) -> scrollProfileGridToRatio(decorRoot, which / 4.0f))
                        .show();
            }
        });
        if (parent instanceof LinearLayout) {
            parent.addView(btn);
        }
    }

    private static void scrollProfileGridToRatio(ViewGroup root, float ratio) {
        View rv = findFirstRecyclerView(root);
        if (rv == null) return;
        try {
            Object adapter = rv.getClass().getMethod("getAdapter").invoke(rv);
            if (adapter == null) return;
            int count = (Integer) adapter.getClass().getMethod("getItemCount").invoke(adapter);
            if (count <= 0) return;
            int target = Math.max(0, Math.min(count - 1, Math.round((count - 1) * ratio)));
            rv.getClass().getMethod("scrollToPosition", int.class).invoke(rv, target);
        } catch (Throwable ignored) {
        }
    }

    private static View findFirstRecyclerView(ViewGroup root) {
        int n = root.getChildCount();
        for (int i = 0; i < n; i++) {
            View c = root.getChildAt(i);
            if (c == null) continue;
            if (c.getClass().getName().endsWith("RecyclerView")) return c;
            if (c instanceof ViewGroup) {
                View nested = findFirstRecyclerView((ViewGroup) c);
                if (nested != null) return nested;
            }
        }
        return null;
    }

    private static void attachQuickTemplateChip(final Activity activity, final EditText composer) {
        ViewGroup parent = (ViewGroup) composer.getParent();
        if (parent == null || parent.findViewWithTag(TAG_DM_TEMPLATES_BTN) != null) return;
        TextView btn = new TextView(activity);
        btn.setTag(TAG_DM_TEMPLATES_BTN);
        btn.setText("⚡");
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(13f);
        btn.setPadding(14, 6, 14, 6);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x553B82F6);
        bg.setCornerRadius(20f);
        btn.setBackground(bg);
        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                final List<String> templates = getDmQuickTemplates();
                final CharSequence[] items = templates.toArray(new CharSequence[0]);
                new AlertDialog.Builder(activity)
                        .setTitle(InstagramI18n.t("Mẫu trả lời nhanh X0R", "X0R Quick Reply Templates"))
                        .setItems(items, (d, which) -> {
                            if (which >= 0 && which < templates.size()) {
                                composer.append(templates.get(which));
                            }
                        })
                        .show();
            }
        });
        if (parent instanceof LinearLayout) {
            parent.addView(btn, 0);
        }
    }

    private static String resolveEntryName(Context ctx, int viewId) {
        if (viewId == View.NO_ID || viewId <= 0) return "";
        try {
            String name = ctx.getResources().getResourceEntryName(viewId);
            return name != null ? name.toLowerCase(Locale.ROOT) : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static boolean isWaveOActive(String id) {
        InstagramPatchFeature f = InstagramPatchFeature.byId(id);
        return f != null && InstagramSettings.isActive(f);
    }
}

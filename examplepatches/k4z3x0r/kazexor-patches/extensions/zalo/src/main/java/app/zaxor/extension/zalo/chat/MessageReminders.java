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
import android.app.AlarmManager;
import android.app.Application;
import android.app.Dialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.BroadcastReceiver;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PersistableBundle;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.InputFilter;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.messages.NotificationPrivacyShield;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.SimpleJson;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Local per-account scheduled message reminders with 1-tap notification open & composer auto-prefill.
 * Uses Android {@link AlarmManager} without privileged exact-alarm permissions (gracefully falling
 * back to {@code setAndAllowWhileIdle} on exact-alarm denial/TOCTOU), survives cold-start alarms via
 * explicit per-account store lookup, and enforces {@link BiometricLock} + {@link NotificationPrivacyShield}
 * across notifications, banner prompts, vault UI, and composer pre-fill.
 */
public final class MessageReminders {
    private static final String TAG = "MessageReminders";
    public static final int MENU_ITEM_ID = 0x5A58524D; // "ZXRM"
    public static final int CHAT_INFO_ROW_ID = 0x4e83;
    public static final String ACTION_FIRE_REMINDER = "app.zaxor.extension.zalo.ACTION_FIRE_REMINDER";
    public static final String EXTRA_REMINDER_ID = "zaxor_reminder_id";
    public static final String EXTRA_ACCOUNT_SUFFIX = "zaxor_reminder_acct";
    private static final String CHANNEL_ID = "zaxor_msg_reminders";
    private static final String FILE_PREFIX = "zaxor_reminders_";
    private static final String FILE_SUFFIX = ".json";
    private static final int MAX_ENTRIES = 200;
    private static final int MAX_TEXT_LENGTH = 2000;
    private static final int MAX_STORE_BYTES = 2_000_000;
    private static final int MAX_CUSTOM_TEMPLATES = 24;
    private static final int MAX_TEMPLATE_TITLE_LENGTH = 36;
    private static final int MAX_TEMPLATE_BODY_LENGTH = 600;
    public static final long PENDING_DRAFT_TTL_MS = 5 * 60_000L;

    private static final Object LOCK = new Object();
    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-reminders-io");
        t.setDaemon(true);
        return t;
    });

    private static volatile boolean installed;
    private static final Map<String, List<ReminderEntry>> CACHE_BY_ACCOUNT = new HashMap<>();

    // Pending pre-fill state armed ONLY after biometric clearance for locked chats/apps.
    private static volatile String pendingDraftAccount;
    private static volatile String pendingDraftConvId;
    private static volatile String pendingDraftText;
    private static volatile long pendingDraftSetElapsedMs;
    private static volatile String lastHandledReminderId;

    private MessageReminders() { }

    public static String bakedChatPresenterField() { return "H1"; }
    public static String bakedPresenterConvIdMethod() { return "g2"; }
    public static String bakedComposerEditTextField() { return "V1"; }

    public static final class ReminderEntry {
        public final String id;
        public final String convId;
        public final String label;
        public final String text;
        public final long triggerAtMs;
        public final boolean fired;
        public final long createdAtMs;

        public ReminderEntry(String id, String convId, String label, String text,
                long triggerAtMs, boolean fired, long createdAtMs) {
            this.id = id == null ? "" : id;
            this.convId = convId == null ? "" : convId;
            this.label = label == null ? "" : label;
            this.text = text == null ? "" : text;
            this.triggerAtMs = triggerAtMs;
            this.fired = fired;
            this.createdAtMs = createdAtMs;
        }
    }

    /** Quick reusable template card for 1-tap scheduled reminder pre-fill. */
    public static final class TemplateItem {
        public final String title;
        public final String body;
        public final boolean builtIn;

        public TemplateItem(String title, String body, boolean builtIn) {
            this.title = title == null ? "" : title;
            this.body = body == null ? "" : body;
            this.builtIn = builtIn;
        }
    }

    /** Built-in VN/EN quick template cards (pure-JVM). */
    public static List<TemplateItem> defaultTemplates(boolean vi) {
        List<TemplateItem> list = new ArrayList<>();
        if (vi) {
            list.add(new TemplateItem("🎂 Sinh nhật", "Chúc mừng sinh nhật! Chúc bạn tuổi mới thật nhiều sức khỏe, niềm vui và thành công nhé!", true));
            list.add(new TemplateItem("📅 Nhắc họp", "Nhắc nhẹ mình có lịch họp sắp tới nhé, chuẩn bị vào đúng giờ nha!", true));
            list.add(new TemplateItem("💸 Thanh toán", "Gửi bạn nhắc nhẹ thanh toán hóa đơn / chuyển khoản đợt này nhé. Cảm ơn bạn!", true));
            list.add(new TemplateItem("📋 Báo cáo", "Em gửi báo cáo tiến độ công việc hôm nay ạ. Anh/chị xem qua giúp em nhé!", true));
            list.add(new TemplateItem("🙏 Cảm ơn", "Cảm ơn bạn đã hỗ trợ rất nhiệt tình hôm nay nhé!", true));
        } else {
            list.add(new TemplateItem("🎂 Birthday", "Happy Birthday! Wishing you a wonderful year ahead filled with health and joy!", true));
            list.add(new TemplateItem("📅 Meeting", "Quick reminder about our upcoming meeting — see you shortly!", true));
            list.add(new TemplateItem("💸 Payment", "Friendly reminder regarding the pending invoice / payment. Thank you!", true));
            list.add(new TemplateItem("📋 Report", "Sharing today's progress update — please let me know if you need anything else.", true));
            list.add(new TemplateItem("🙏 Thanks", "Thank you so much for your help today!", true));
        }
        return list;
    }

    /** Pure JSON serializer for custom reminder templates (unit-tested). */
    public static String serializeTemplates(List<TemplateItem> templates) {
        List<Object> arr = new ArrayList<>();
        if (templates != null) {
            for (TemplateItem t : templates) {
                if (t == null || t.builtIn) continue;
                String title = sanitizeSnippet(t.title, MAX_TEMPLATE_TITLE_LENGTH);
                String body = t.body == null ? "" : t.body.trim();
                if (body.length() > MAX_TEMPLATE_BODY_LENGTH) {
                    body = body.substring(0, MAX_TEMPLATE_BODY_LENGTH);
                }
                if (title.isEmpty() || body.isEmpty()) continue;
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("t", title);
                m.put("b", body);
                arr.add(m);
                if (arr.size() >= MAX_CUSTOM_TEMPLATES) break;
            }
        }
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("tpl", arr);
        return SimpleJson.stringify(root, false);
    }

    /** Pure JSON parser for custom reminder templates (unit-tested). */
    @SuppressWarnings("unchecked")
    public static List<TemplateItem> parseTemplates(String raw) {
        List<TemplateItem> out = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) return out;
        try {
            Map<String, Object> root = SimpleJson.parseObject(raw);
            Object arrObj = root.get("tpl");
            if (!(arrObj instanceof List)) return out;
            for (Object itemObj : (List<?>) arrObj) {
                if (out.size() >= MAX_CUSTOM_TEMPLATES) break;
                if (!(itemObj instanceof Map)) continue;
                Map<String, Object> m = (Map<String, Object>) itemObj;
                String title = sanitizeSnippet(str(m.get("t"), MAX_TEMPLATE_TITLE_LENGTH), MAX_TEMPLATE_TITLE_LENGTH);
                String body = str(m.get("b"), MAX_TEMPLATE_BODY_LENGTH);
                if (title.isEmpty() || body.isEmpty()) continue;
                out.add(new TemplateItem(title, body, false));
            }
        } catch (Exception ignored) { }
        return out;
    }

    public static List<TemplateItem> loadCustomTemplates(Context context) {
        if (context == null) return new ArrayList<>();
        return parseTemplates(ZaxorPrefs.string(context, ZaxorPrefs.REMINDER_CUSTOM_TEMPLATES_JSON, ""));
    }

    public static boolean saveCustomTemplate(Context context, String rawTitle, String rawBody) {
        if (context == null || rawBody == null) return false;
        String body = rawBody.trim();
        if (body.isEmpty()) return false;
        if (body.length() > MAX_TEMPLATE_BODY_LENGTH) body = body.substring(0, MAX_TEMPLATE_BODY_LENGTH);
        String title = sanitizeSnippet(rawTitle == null || rawTitle.trim().isEmpty() ? body : rawTitle, MAX_TEMPLATE_TITLE_LENGTH);
        if (title.isEmpty()) return false;
        List<TemplateItem> list = loadCustomTemplates(context);
        list.add(0, new TemplateItem(title, body, false));
        while (list.size() > MAX_CUSTOM_TEMPLATES) list.remove(list.size() - 1);
        ZaxorPrefs.of(context).edit()
            .putString(ZaxorPrefs.REMINDER_CUSTOM_TEMPLATES_JSON, serializeTemplates(list))
            .apply();
        return true;
    }

    public static void deleteCustomTemplate(Context context, int index) {
        if (context == null || index < 0) return;
        List<TemplateItem> list = loadCustomTemplates(context);
        if (index >= list.size()) return;
        list.remove(index);
        ZaxorPrefs.of(context).edit()
            .putString(ZaxorPrefs.REMINDER_CUSTOM_TEMPLATES_JSON, serializeTemplates(list))
            .apply();
    }

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.LOCAL_MESSAGE_REMINDERS, true);
    }

    /** Strict reminder ID validator for exported launcher intents and broadcast extras. */
    public static boolean isValidReminderId(String id) {
        if (id == null || id.isEmpty() || id.length() > 64) return false;
        for (int i = 0; i < id.length(); i++) {
            char c = id.charAt(i);
            boolean ok = (c >= '0' && c <= '9') || (c >= 'a' && c <= 'z')
                || (c >= 'A' && c <= 'Z') || c == '_' || c == '-';
            if (!ok) return false;
        }
        return true;
    }

    /** Pure JSON serializer (unit-tested). */
    public static String serializeList(List<ReminderEntry> entries) {
        List<Object> arr = new ArrayList<>();
        if (entries != null) {
            for (ReminderEntry e : entries) {
                if (e == null || e.id.isEmpty() || e.convId.isEmpty() || e.text.trim().isEmpty()) continue;
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", e.id);
                m.put("convId", e.convId);
                m.put("label", e.label);
                m.put("text", e.text);
                m.put("triggerAtMs", e.triggerAtMs);
                m.put("fired", e.fired);
                m.put("createdAtMs", e.createdAtMs);
                arr.add(m);
            }
        }
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("items", arr);
        return SimpleJson.stringify(root);
    }

    /** Pure JSON parser (unit-tested). */
    @SuppressWarnings("unchecked")
    public static List<ReminderEntry> parseList(String raw) {
        List<ReminderEntry> out = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) return out;
        try {
            Map<String, Object> root = SimpleJson.parseObject(raw);
            Object itemsObj = root.get("items");
            if (!(itemsObj instanceof List)) return out;
            for (Object itemObj : (List<?>) itemsObj) {
                if (out.size() >= MAX_ENTRIES) break;
                if (!(itemObj instanceof Map)) continue;
                Map<String, Object> m = (Map<String, Object>) itemObj;
                String id = str(m.get("id"), 64);
                String convId = str(m.get("convId"), 160);
                String label = str(m.get("label"), 120);
                String text = str(m.get("text"), MAX_TEXT_LENGTH);
                long triggerAtMs = lng(m.get("triggerAtMs"));
                boolean fired = Boolean.TRUE.equals(m.get("fired"));
                long createdAtMs = lng(m.get("createdAtMs"));
                if (!isValidReminderId(id) || convId.isEmpty() || text.isEmpty() || triggerAtMs <= 0L) continue;
                out.add(new ReminderEntry(id, convId, label, text, triggerAtMs, fired, createdAtMs));
            }
        } catch (Exception ignored) { }
        return out;
    }

    /** Pure helper: next morning 08:00 local time strictly after {@code nowMs}. */
    public static long nextMorning8Am(long nowMs) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(nowMs);
        cal.set(Calendar.HOUR_OF_DAY, 8);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        if (cal.getTimeInMillis() <= nowMs + 60_000L) {
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        return cal.getTimeInMillis();
    }

    /** Pure helper: checks whether a pending composer pre-fill draft matches account, convId, and TTL. */
    public static boolean shouldConsumePendingDraft(String pendingAccount, String currentAccount,
            String pendingConvId, String openedConvId, long setAtElapsedMs, long nowElapsedMs) {
        if (pendingAccount == null || pendingAccount.isEmpty() || !pendingAccount.equals(currentAccount)) {
            return false;
        }
        if (pendingConvId == null || pendingConvId.isEmpty() || openedConvId == null || openedConvId.isEmpty()) {
            return false;
        }
        if (!pendingConvId.equals(openedConvId)) return false;
        if (setAtElapsedMs <= 0L || nowElapsedMs < setAtElapsedMs) return false;
        return (nowElapsedMs - setAtElapsedMs) <= PENDING_DRAFT_TTL_MS;
    }

    /** Pure helper: strips ISO control & Unicode Bidi format characters and truncates safely. */
    public static String sanitizeSnippet(String raw, int maxChars) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder(Math.min(raw.length(), maxChars + 4));
        boolean prevSpace = false;
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (Character.getType(c) == Character.FORMAT) continue;
            if (Character.isISOControl(c)) {
                if (!prevSpace && sb.length() > 0) {
                    sb.append(' ');
                    prevSpace = true;
                }
                continue;
            }
            sb.append(c);
            prevSpace = (c == ' ');
            if (sb.length() >= maxChars) break;
        }
        String s = sb.toString().trim();
        if (raw.trim().length() > maxChars && s.length() >= maxChars) {
            return s.substring(0, Math.max(1, maxChars - 1)) + "…";
        }
        return s;
    }

    /** Pure human-readable schedule formatter. */
    public static String formatTriggerTime(long triggerAtMs, long nowMs, boolean vi) {
        SimpleDateFormat fmt = new SimpleDateFormat("HH:mm dd/MM", Locale.getDefault());
        String abs = fmt.format(new Date(triggerAtMs));
        long diffMin = (triggerAtMs - nowMs) / 60_000L;
        if (diffMin < 0L) return abs + (vi ? " (đã đến hạn)" : " (due)");
        if (diffMin < 60L) return abs + (vi ? " (còn " + Math.max(1L, diffMin) + " phút)" : " (in " + Math.max(1L, diffMin) + "m)");
        long hours = diffMin / 60L;
        if (hours < 24L) return abs + (vi ? " (còn " + hours + " giờ)" : " (in " + hours + "h)");
        return abs;
    }

    public static int alarmRequestCode(String reminderId) {
        int h = reminderId == null ? 0 : reminderId.hashCode();
        return 0x21000000 | (h & 0x00FFFFFF);
    }

    private static String str(Object o, int maxLen) {
        if (!(o instanceof String)) return "";
        String s = ((String) o).trim();
        return s.length() > maxLen ? s.substring(0, maxLen) : s;
    }

    private static long lng(Object o) {
        return o instanceof Number ? ((Number) o).longValue() : 0L;
    }

    private static String sanitizeAccountSuffix(String raw) {
        if (raw == null || raw.isEmpty()) return "default";
        String clean = raw.replaceAll("[^a-zA-Z0-9_-]", "_");
        return clean.isEmpty() ? "default" : (clean.length() > 64 ? clean.substring(0, 64) : clean);
    }

    private static String accountSuffix() {
        return sanitizeAccountSuffix(ZaloEnv.currentAccount(Patch.LOCAL_MESSAGE_REMINDERS));
    }

    private static File storeFile(Context context, String suffix) {
        return new File(context.getFilesDir(), FILE_PREFIX + sanitizeAccountSuffix(suffix) + FILE_SUFFIX);
    }

    private static boolean isMainProcess(Context context) {
        if (context == null) return false;
        String pkg = context.getPackageName();
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                Method m = Application.class.getMethod("getProcessName");
                Object name = m.invoke(null);
                if (name instanceof String) return pkg.equals(name);
            } catch (Throwable ignored) { }
        }
        try (FileInputStream in = new FileInputStream("/proc/self/cmdline")) {
            byte[] buf = new byte[256];
            int n = in.read(buf);
            if (n > 0) {
                int end = 0;
                while (end < n && buf[end] != 0) end++;
                String proc = new String(buf, 0, end, StandardCharsets.UTF_8).trim();
                if (!proc.isEmpty()) return pkg.equals(proc);
            }
        } catch (Throwable ignored) { }
        return true;
    }

    /** Hooked from {@code MainApplication.attachBaseContext(Context)}. */
    public static void install(Context context) {
        if (installed || context == null) return;
        if (!isMainProcess(context)) return;
        Application app = context instanceof Application
            ? (Application) context
            : (context.getApplicationContext() instanceof Application
                ? (Application) context.getApplicationContext()
                : null);
        if (app == null) return;
        synchronized (MessageReminders.class) {
            if (installed) return;
            installed = true;
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity a, Bundle b) { handleActivityIntent(a, a == null ? null : a.getIntent()); }
                @Override public void onActivityStarted(Activity a) { }
                @Override public void onActivityResumed(Activity a) { handleActivityIntent(a, a == null ? null : a.getIntent()); }
                @Override public void onActivityPaused(Activity a) { }
                @Override public void onActivityStopped(Activity a) { }
                @Override public void onActivitySaveInstanceState(Activity a, Bundle b) { }
                @Override public void onActivityDestroyed(Activity a) { }
            });
        }
        // Scan ALL per-account store files in background so real accounts reschedule even before CoreUtility.i is ready.
        IO_EXECUTOR.execute(() -> rescheduleAllAccountsPending(app));
    }

    /** Hooked from {@code ZaloLauncherActivity.onNewIntent(Intent)} so SINGLE_TOP notification taps never drop extras. */
    public static void onLauncherNewIntent(Activity activity, Intent intent) {
        handleActivityIntent(activity, intent);
    }

    private static void handleActivityIntent(Activity activity, Intent intent) {
        if (activity == null || intent == null) return;
        String reminderId = intent.getStringExtra(EXTRA_REMINDER_ID);
        if (!isValidReminderId(reminderId)) return;
        if (reminderId.equals(lastHandledReminderId)) return;
        lastHandledReminderId = reminderId;
        String acctHint = intent.getStringExtra(EXTRA_ACCOUNT_SUFFIX);
        intent.removeExtra(EXTRA_REMINDER_ID);
        intent.removeExtra(EXTRA_ACCOUNT_SUFFIX);

        final Context appCtx = activity.getApplicationContext();
        final String targetId = reminderId;
        IO_EXECUTOR.execute(() -> {
            FoundReminder found = findByIdAcrossStores(appCtx, targetId, acctHint);
            if (found == null) return;
            new Handler(Looper.getMainLooper()).post(() -> onReminderNotificationTappedOnMain(activity, found.accountSuffix, found.entry));
        });
    }

    private static void onReminderNotificationTappedOnMain(Activity activity, String entryAccount, ReminderEntry entry) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        // Require matching logged-in account when Zalo has already initialized CoreUtility.i.
        String curAcct = accountSuffix();
        if (!"default".equals(curAcct) && !"default".equals(entryAccount) && !curAcct.equals(entryAccount)) {
            return;
        }
        boolean lockedChat = BiometricLock.shouldRedactNotificationForChat(activity, entryAccount, entry.convId);
        boolean lockedApp = BiometricLock.locksApp(activity);
        if (lockedChat || lockedApp) {
            // NEVER arm pendingDraft before biometric clearance! Wait if AppLock overlay is currently up.
            clearPendingDraft();
            deferUntilAppLockCleared(activity, 0, () -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (BiometricLock.isChatCurrentlyLocked(activity, entryAccount, entry.convId)) {
                    boolean viPrompt = ZaloEnv.isVietnamese(Patch.LOCAL_MESSAGE_REMINDERS, activity);
                    BiometricLock.guardSensitiveAction(activity,
                        viPrompt ? "Mở lịch nhắc gửi tin nhắn" : "View scheduled message reminder",
                        () -> {
                            armPendingDraft(entryAccount, entry);
                            showReminderReadyBannerUnlocked(activity, entry);
                        });
                } else {
                    armPendingDraft(entryAccount, entry);
                    scheduleFallbackBanner(activity, entryAccount, entry);
                }
            });
            return;
        }
        armPendingDraft(entryAccount, entry);
        scheduleFallbackBanner(activity, entryAccount, entry);
    }

    private static void deferUntilAppLockCleared(Activity activity, int attempts, Runnable action) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!BiometricLock.isLockOverlayShowing()) {
            action.run();
            return;
        }
        if (attempts >= 30) return; // Stop after 15s if user abandoned app lock.
        new Handler(Looper.getMainLooper()).postDelayed(
            () -> deferUntilAppLockCleared(activity, attempts + 1, action), 500L);
    }

    private static void scheduleFallbackBanner(Activity activity, String entryAccount, ReminderEntry entry) {
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (pendingDraftText == null || !entry.convId.equals(pendingDraftConvId)) return;
            Activity top = ZaloEnv.topActivity(activity);
            if (top != null && !top.isFinishing() && !top.isDestroyed() && !BiometricLock.isLockOverlayShowing()) {
                if (BiometricLock.shouldRedactNotificationForChat(top, entryAccount, entry.convId)
                        && BiometricLock.isChatCurrentlyLocked(top, entryAccount, entry.convId)) {
                    clearPendingDraft();
                    return;
                }
                showReminderReadyBannerUnlocked(top, entry);
            }
        }, 1200L);
    }

    private static void armPendingDraft(String acctSuffix, ReminderEntry entry) {
        pendingDraftAccount = sanitizeAccountSuffix(acctSuffix);
        pendingDraftConvId = entry.convId;
        pendingDraftText = entry.text;
        pendingDraftSetElapsedMs = SystemClock.elapsedRealtime();
    }

    private static void clearPendingDraft() {
        pendingDraftAccount = null;
        pendingDraftConvId = null;
        pendingDraftText = null;
        pendingDraftSetElapsedMs = 0L;
    }

    private static String consumePendingDraft(String openedConvId) {
        long now = SystemClock.elapsedRealtime();
        String curAcct = accountSuffix();
        String expectedAcct = pendingDraftAccount;
        if (expectedAcct != null && !"default".equals(curAcct) && !"default".equals(expectedAcct) && !curAcct.equals(expectedAcct)) {
            clearPendingDraft();
            return null;
        }
        String effectiveCur = "default".equals(curAcct) && expectedAcct != null ? expectedAcct : curAcct;
        if (!shouldConsumePendingDraft(expectedAcct, effectiveCur, pendingDraftConvId, openedConvId,
                pendingDraftSetElapsedMs, now)) {
            return null;
        }
        String draft = pendingDraftText;
        clearPendingDraft();
        return draft;
    }

    /** Hooked right after {@code super.I5(View, Bundle)} in {@code ChatView.I5}. */
    public static void onChatViewCreated(Object chatView, View root) {
        if (chatView == null || root == null) return;
        if (pendingDraftText == null) return;
        root.postDelayed(() -> applyPendingDraftToChatView(chatView, root), 280L);
    }

    private static void applyPendingDraftToChatView(Object chatView, View root) {
        try {
            Context context = root.getContext();
            if (context == null) return;
            String convId = extractConvIdFromChatView(chatView);
            if (convId == null || convId.isEmpty()) return;
            // Fail-closed security guard: never pre-fill or copy into clipboard while app or chat is locked!
            String draftAccount = pendingDraftAccount;
            if (BiometricLock.isChatCurrentlyLocked(context, draftAccount, convId)) {
                return;
            }
            String draft = consumePendingDraft(convId);
            if (draft == null || draft.isEmpty()) return;
            boolean vi = ZaloEnv.isVietnamese(Patch.LOCAL_MESSAGE_REMINDERS, context);
            EditText composer = extractComposerEditText(chatView);
            if (composer != null && (composer.getText() == null || composer.getText().toString().trim().isEmpty())) {
                composer.setText(draft);
                composer.setSelection(draft.length());
                composer.requestFocus();
                Hits.localMessageReminders();
                Toast.makeText(context,
                    vi ? "Đã điền sẵn tin nhắn hẹn nhắc — kiểm tra rồi bấm Gửi!"
                        : "Scheduled draft pre-filled — review and tap Send!",
                    Toast.LENGTH_LONG).show();
            } else if (!BiometricLock.shouldRedactNotificationForChat(context, draftAccount, convId)) {
                // Only copy to clipboard automatically for non-biometrically-locked chats.
                copySensitive(context, draft);
                Hits.localMessageReminders();
                Toast.makeText(context,
                    vi ? "Đã chép tin nhắn hẹn nhắc vào bộ nhớ tạm để dán!"
                        : "Scheduled draft copied to clipboard!",
                    Toast.LENGTH_LONG).show();
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.LOCAL_MESSAGE_REMINDERS, TAG, "applyPendingDraft failed", failure);
        }
    }

    private static void showReminderReadyBannerUnlocked(Activity activity, ReminderEntry entry) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean darkMode = ZaloUi.isDarkMode(activity,
            activity.getWindow() == null ? null : activity.getWindow().getDecorView());
        boolean vi = ZaloEnv.isVietnamese(Patch.LOCAL_MESSAGE_REMINDERS, activity);
        Dialog d = new Dialog(activity);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 18),
            ZaloUi.px(activity, 20), ZaloUi.px(activity, 14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ZaloUi.dialogColor(activity, darkMode));
        bg.setCornerRadius(ZaloUi.px(activity, 16));
        box.setBackground(bg);

        String who = sanitizeSnippet(entry.label.isEmpty() ? entry.convId : entry.label, 80);
        TextView title = ZaloUi.text(activity,
            vi ? "⏰ Đến giờ gửi tin cho " + who : "⏰ Scheduled draft for " + who, darkMode);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);

        TextView body = ZaloUi.text(activity, entry.text, darkMode);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        body.setTextColor(ZaloUi.secondaryText(darkMode));
        body.setPadding(0, ZaloUi.px(activity, 10), 0, ZaloUi.px(activity, 14));
        box.addView(body);

        TextView copyBtn = makeActionBtn(activity, vi ? "Chép nội dung & mở chat sau" : "Copy draft to clipboard",
            ZaloUi.accentColor(darkMode), darkMode);
        copyBtn.setOnClickListener(v -> {
            copySensitive(activity, entry.text);
            Toast.makeText(activity, vi ? "Đã chép tin nhắn mẫu — mở chat sẽ tự điền nếu ô trống" : "Draft copied", Toast.LENGTH_SHORT).show();
            d.dismiss();
        });
        box.addView(copyBtn);

        TextView closeBtn = makeActionBtn(activity, vi ? "Đóng" : "Close", ZaloUi.secondaryText(darkMode), darkMode);
        closeBtn.setOnClickListener(v -> d.dismiss());
        box.addView(closeBtn);

        d.setContentView(box);
        if (d.getWindow() != null) {
            d.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            d.getWindow().setLayout((int) (activity.getResources().getDisplayMetrics().widthPixels * 0.88f),
                ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        d.show();
    }

    /** Called asynchronously from {@link ReminderReceiver#onReceive} via {@code goAsync()}. */
    public static void onAlarmFiredAsync(Context appContext, String reminderId, String accountHint,
            BroadcastReceiver.PendingResult pendingResult) {
        IO_EXECUTOR.execute(() -> {
            try {
                if (appContext == null || !isValidReminderId(reminderId) || !isEnabled(appContext)) return;
                FoundReminder found = markFiredAcrossStores(appContext, reminderId, accountHint);
                if (found == null) return;
                // Do not leak another account's alarm when Zalo is actively signed into a different account.
                String curAcct = accountSuffix();
                if (!"default".equals(curAcct) && !"default".equals(found.accountSuffix)
                        && !curAcct.equals(found.accountSuffix)) {
                    return;
                }
                Hits.localMessageReminders();
                postReminderNotification(appContext, found.accountSuffix, found.entry);
            } catch (Throwable failure) {
                ZaxorLog.w(Patch.LOCAL_MESSAGE_REMINDERS, TAG, "onAlarmFiredAsync failed", failure);
            } finally {
                if (pendingResult != null) {
                    try { pendingResult.finish(); } catch (Throwable ignored) { }
                }
            }
        });
    }

    private static void postReminderNotification(Context context, String entryAccount, ReminderEntry entry) {
        NotificationManager nm = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        boolean vi = ZaloEnv.isVietnamese(Patch.LOCAL_MESSAGE_REMINDERS, context);
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(
                CHANNEL_ID,
                vi ? "Nhắc lịch gửi tin (Zalo Aurora)" : "Scheduled message reminders (Zalo Aurora)",
                NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription(vi ? "Thông báo khi tới giờ gửi tin nhắn đã hẹn lịch cục bộ"
                : "Alerts when a local scheduled message reminder is due");
            nm.createNotificationChannel(ch);
        }

        boolean chatLocked = BiometricLock.shouldRedactNotificationForChat(context, entryAccount, entry.convId);
        boolean appLocked = BiometricLock.locksApp(context);
        int privacyMode = NotificationPrivacyShield.currentMode(context);
        boolean redactAll = chatLocked || appLocked || privacyMode == NotificationPrivacyShield.MODE_STEALTH_ALL;
        boolean hideLockScreen = redactAll || privacyMode == NotificationPrivacyShield.MODE_LOCK_SCREEN;

        String who = sanitizeSnippet(entry.label.isEmpty() ? entry.convId : entry.label, 80);
        String title = redactAll
            ? (vi ? "⏰ Nhắc lịch gửi tin nhắn" : "⏰ Scheduled message reminder")
            : (vi ? "⏰ Nhắc gửi tin cho " + who : "⏰ Reminder: message " + who);
        String body = redactAll
            ? (vi ? "Nội dung được ẩn bảo mật — chạm để mở Zalo" : "Protected content — tap to open Zalo")
            : sanitizeSnippet(entry.text, 160);

        Intent launch = new Intent();
        launch.setClassName(context.getPackageName(), "com.zing.zalo.ui.ZaloLauncherActivity");
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        launch.putExtra(EXTRA_REMINDER_ID, entry.id);
        launch.putExtra(EXTRA_ACCOUNT_SUFFIX, entryAccount);

        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) piFlags |= PendingIntent.FLAG_IMMUTABLE;
        int reqCode = alarmRequestCode(entry.id);
        PendingIntent pi = PendingIntent.getActivity(context, reqCode, launch, piFlags);

        int visibility;
        if (hideLockScreen) {
            boolean osAllowsPrivate = true;
            try {
                osAllowsPrivate = Settings.Secure.getInt(
                    context.getContentResolver(), "lock_screen_allow_private_notifications", 1) != 0;
            } catch (Throwable ignored) { }
            visibility = redactAll
                ? Notification.VISIBILITY_SECRET
                : NotificationPrivacyShield.resolveLockScreenVisibility(osAllowsPrivate);
        } else {
            visibility = Notification.VISIBILITY_PRIVATE;
        }

        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(context, CHANNEL_ID)
            : new Notification.Builder(context);
        int smallIcon = context.getResources().getIdentifier("ic_stat_notify_zalo", "drawable", context.getPackageName());
        if (smallIcon == 0) smallIcon = context.getApplicationInfo().icon;
        builder.setSmallIcon(smallIcon)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .setCategory(Notification.CATEGORY_REMINDER)
            .setVisibility(visibility);
        if (Build.VERSION.SDK_INT < 26) {
            //noinspection deprecation
            builder.setPriority(Notification.PRIORITY_HIGH);
        }
        if (!redactAll) {
            builder.setStyle(new Notification.BigTextStyle().bigText(body));
        }
        nm.notify(reqCode, builder.build());
    }

    private static final class FoundReminder {
        final String accountSuffix;
        final ReminderEntry entry;
        FoundReminder(String accountSuffix, ReminderEntry entry) {
            this.accountSuffix = accountSuffix;
            this.entry = entry;
        }
    }

    public static List<ReminderEntry> loadAll(Context context) {
        return loadForAccount(context, accountSuffix());
    }

    private static List<ReminderEntry> loadForAccount(Context context, String rawSuffix) {
        if (context == null) return new ArrayList<>();
        String suffix = sanitizeAccountSuffix(rawSuffix);
        synchronized (LOCK) {
            List<ReminderEntry> cached = CACHE_BY_ACCOUNT.get(suffix);
            if (cached != null) return new ArrayList<>(cached);
            File f = storeFile(context, suffix);
            // Do not cache nonexistent stores (prevents unbounded map growth from untrusted intent extras).
            if (!f.isFile() || f.length() <= 0L) {
                return new ArrayList<>();
            }
            List<ReminderEntry> loaded = readStoreFile(f);
            CACHE_BY_ACCOUNT.put(suffix, new ArrayList<>(loaded));
            return loaded;
        }
    }

    private static List<ReminderEntry> readStoreFile(File f) {
        List<ReminderEntry> loaded = new ArrayList<>();
        if (f == null || !f.isFile() || f.length() <= 0L) return loaded;
        if (f.length() > 4L * 1024L * 1024L) {
            backupCorrupt(f);
            return loaded;
        }
        try (FileInputStream in = new FileInputStream(f)) {
            byte[] buf = new byte[(int) f.length()];
            int read = 0;
            while (read < buf.length) {
                int n = in.read(buf, read, buf.length - read);
                if (n < 0) break;
                read += n;
            }
            String raw = new String(buf, 0, read, StandardCharsets.UTF_8);
            loaded = parseList(raw);
            if (loaded.isEmpty() && raw.trim().length() > 16) backupCorrupt(f);
        } catch (Exception failure) {
            ZaxorLog.swallowedOnce(Patch.LOCAL_MESSAGE_REMINDERS, TAG, "load reminders failed", failure);
        }
        return loaded;
    }

    private static List<String> listAccountSuffixes(Context context) {
        List<String> suffixes = new ArrayList<>();
        if (context == null || context.getFilesDir() == null) return suffixes;
        File[] files = context.getFilesDir().listFiles();
        if (files == null) return suffixes;
        for (File f : files) {
            String name = f.getName();
            if (name.startsWith(FILE_PREFIX) && name.endsWith(FILE_SUFFIX)
                    && name.length() > FILE_PREFIX.length() + FILE_SUFFIX.length()) {
                suffixes.add(name.substring(FILE_PREFIX.length(), name.length() - FILE_SUFFIX.length()));
            }
        }
        return suffixes;
    }

    private static FoundReminder findByIdAcrossStores(Context context, String id, String acctHint) {
        if (acctHint != null && !acctHint.isEmpty()) {
            String s = sanitizeAccountSuffix(acctHint);
            if (storeFile(context, s).isFile()) {
                for (ReminderEntry e : loadForAccount(context, s)) {
                    if (id.equals(e.id)) return new FoundReminder(s, e);
                }
            }
        }
        String cur = accountSuffix();
        for (ReminderEntry e : loadForAccount(context, cur)) {
            if (id.equals(e.id)) return new FoundReminder(cur, e);
        }
        for (String s : listAccountSuffixes(context)) {
            if (s.equals(cur)) continue;
            for (ReminderEntry e : loadForAccount(context, s)) {
                if (id.equals(e.id)) return new FoundReminder(s, e);
            }
        }
        return null;
    }

    private static FoundReminder markFiredAcrossStores(Context context, String id, String acctHint) {
        synchronized (LOCK) {
            List<String> candidates = new ArrayList<>();
            if (acctHint != null && !acctHint.isEmpty()) {
                String s = sanitizeAccountSuffix(acctHint);
                if (storeFile(context, s).isFile()) candidates.add(s);
            }
            String cur = accountSuffix();
            if (!candidates.contains(cur)) candidates.add(cur);
            for (String s : listAccountSuffixes(context)) {
                if (!candidates.contains(s)) candidates.add(s);
            }
            for (String s : candidates) {
                List<ReminderEntry> list = loadForAccount(context, s);
                for (int i = 0; i < list.size(); i++) {
                    ReminderEntry e = list.get(i);
                    if (id.equals(e.id)) {
                        ReminderEntry updated = new ReminderEntry(
                            e.id, e.convId, e.label, e.text, e.triggerAtMs, true, e.createdAtMs);
                        list.set(i, updated);
                        saveAccountLocked(context, s, list);
                        return new FoundReminder(s, updated);
                    }
                }
            }
            return null;
        }
    }

    public static int pendingCountForChat(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return 0;
        int n = 0;
        for (ReminderEntry e : loadAll(context)) {
            if (!e.fired && convId.equals(e.convId)) n++;
        }
        return n;
    }

    public static int totalPendingCount(Context context) {
        if (context == null) return 0;
        String suffix = accountSuffix();
        synchronized (LOCK) {
            List<ReminderEntry> cached = CACHE_BY_ACCOUNT.get(suffix);
            if (cached != null) {
                int n = 0;
                for (ReminderEntry e : cached) if (!e.fired) n++;
                return n;
            }
        }
        return 0;
    }

    /** Warms the reminder cache off-main-thread and invokes {@code onWarmed} on main if pending > 0. */
    public static void warmPendingCountAsync(Context context, Runnable onWarmed) {
        if (context == null) return;
        String suffix = accountSuffix();
        synchronized (LOCK) {
            if (CACHE_BY_ACCOUNT.containsKey(suffix)) return;
        }
        final Context appCtx = context.getApplicationContext();
        IO_EXECUTOR.execute(() -> {
            List<ReminderEntry> loaded = loadForAccount(appCtx, suffix);
            int pending = 0;
            for (ReminderEntry e : loaded) if (!e.fired) pending++;
            if (pending > 0 && onWarmed != null) {
                new Handler(Looper.getMainLooper()).post(onWarmed);
            }
        });
    }

    public static ReminderEntry scheduleReminder(Context context, String convId, String label,
            String text, long triggerAtMs) {
        if (context == null || convId == null || convId.trim().isEmpty()) return null;
        String cleanText = text == null ? "" : text.trim();
        if (cleanText.isEmpty()) return null;
        if (cleanText.length() > MAX_TEXT_LENGTH) cleanText = cleanText.substring(0, MAX_TEXT_LENGTH);
        String cleanLabel = label == null ? "" : sanitizeSnippet(label, 120);
        long now = System.currentTimeMillis();
        long fireAt = Math.max(now + 10_000L, triggerAtMs);
        String suffix = accountSuffix();
        ReminderEntry entry = new ReminderEntry(
            UUID.randomUUID().toString().replace("-", "").substring(0, 16),
            convId.trim(), cleanLabel, cleanText, fireAt, false, now);
        synchronized (LOCK) {
            List<ReminderEntry> list = loadForAccount(context, suffix);
            list.add(0, entry);
            while (list.size() > MAX_ENTRIES) {
                ReminderEntry dropped = list.remove(list.size() - 1);
                cancelAlarm(context, dropped.id);
            }
            saveAccountLocked(context, suffix, list);
        }
        scheduleAlarm(context, suffix, entry);
        Hits.localMessageReminders();
        return entry;
    }

    public static void deleteReminder(Context context, String reminderId) {
        if (context == null || reminderId == null) return;
        cancelAlarm(context, reminderId);
        String suffix = accountSuffix();
        synchronized (LOCK) {
            List<ReminderEntry> list = loadForAccount(context, suffix);
            list.removeIf(e -> reminderId.equals(e.id));
            saveAccountLocked(context, suffix, list);
        }
    }

    private static void rescheduleAllAccountsPending(Context context) {
        if (context == null || !isEnabled(context)) return;
        long now = System.currentTimeMillis();
        for (String suffix : listAccountSuffixes(context)) {
            for (ReminderEntry e : loadForAccount(context, suffix)) {
                if (!e.fired && e.triggerAtMs > now - 60_000L) {
                    scheduleAlarm(context, suffix, e);
                }
            }
        }
    }

    private static void scheduleAlarm(Context context, String acctSuffix, ReminderEntry entry) {
        try {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            PendingIntent pi = buildAlarmPendingIntent(context, entry.id, acctSuffix);
            if (Build.VERSION.SDK_INT >= 23) {
                if (canScheduleExactAlarmsSafe(am)) {
                    try {
                        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, entry.triggerAtMs, pi);
                        return;
                    } catch (SecurityException exactDenied) {
                        // Android 12-17 TOCTOU revocation: gracefully fall back to inexact idle-safe alarm.
                        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, entry.triggerAtMs, pi);
                        return;
                    }
                }
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, entry.triggerAtMs, pi);
            } else {
                am.set(AlarmManager.RTC_WAKEUP, entry.triggerAtMs, pi);
            }
        } catch (Throwable failure) {
            ZaxorLog.w(Patch.LOCAL_MESSAGE_REMINDERS, TAG, "scheduleAlarm failed", failure);
        }
    }

    private static void cancelAlarm(Context context, String reminderId) {
        try {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            am.cancel(buildAlarmPendingIntent(context, reminderId, null));
        } catch (Throwable ignored) { }
    }

    private static PendingIntent buildAlarmPendingIntent(Context context, String reminderId, String acctSuffix) {
        Intent i = new Intent(context, ReminderReceiver.class);
        i.setAction(ACTION_FIRE_REMINDER);
        i.putExtra(EXTRA_REMINDER_ID, reminderId);
        if (acctSuffix != null && !acctSuffix.isEmpty()) {
            i.putExtra(EXTRA_ACCOUNT_SUFFIX, sanitizeAccountSuffix(acctSuffix));
        }
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= 23) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(context, alarmRequestCode(reminderId), i, flags);
    }

    private static boolean canScheduleExactAlarmsSafe(AlarmManager am) {
        if (Build.VERSION.SDK_INT < 31) return true;
        try {
            Method m = AlarmManager.class.getMethod("canScheduleExactAlarms");
            Object res = m.invoke(am);
            return Boolean.TRUE.equals(res);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void saveAccountLocked(Context context, String rawSuffix, List<ReminderEntry> list) {
        final Context appCtx = context.getApplicationContext();
        final String suffix = sanitizeAccountSuffix(rawSuffix);
        List<ReminderEntry> copy = new ArrayList<>(list);
        byte[] encoded = serializeList(copy).getBytes(StandardCharsets.UTF_8);
        while (encoded.length > MAX_STORE_BYTES && !copy.isEmpty()) {
            ReminderEntry dropped = copy.remove(copy.size() - 1);
            cancelAlarm(appCtx, dropped.id);
            encoded = serializeList(copy).getBytes(StandardCharsets.UTF_8);
        }
        CACHE_BY_ACCOUNT.put(suffix, copy);
        final byte[] bytes = encoded;
        IO_EXECUTOR.execute(() -> {
            File target = storeFile(appCtx, suffix);
            File tmp = new File(target.getParentFile(), target.getName() + ".tmp");
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                out.write(bytes);
                out.getFD().sync();
            } catch (Exception failure) {
                ZaxorLog.w(Patch.LOCAL_MESSAGE_REMINDERS, TAG, "write reminders failed", failure);
                return;
            }
            if (!tmp.renameTo(target)) {
                //noinspection ResultOfMethodCallIgnored
                target.delete();
                //noinspection ResultOfMethodCallIgnored
                tmp.renameTo(target);
            }
        });
    }

    private static void backupCorrupt(File f) {
        try {
            File bak = new File(f.getParentFile(), f.getName() + ".bak");
            if (bak.exists()) {
                //noinspection ResultOfMethodCallIgnored
                bak.delete();
            }
            //noinspection ResultOfMethodCallIgnored
            f.renameTo(bak);
        } catch (Throwable ignored) { }
    }

    /** Opens the schedule-a-reminder dialog for a specific conversation. */
    public static void showScheduleDialog(Context context, String convId, String label, Runnable onSaved) {
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null || convId == null || convId.isEmpty()) return;
        Runnable open = () -> showScheduleDialogUnlocked(activity, convId, label, onSaved);
        if (BiometricLock.isChatLocked(activity, convId)) {
            boolean viPrompt = ZaloEnv.isVietnamese(Patch.LOCAL_MESSAGE_REMINDERS, activity);
            BiometricLock.guardSensitiveAction(activity,
                viPrompt ? "Hẹn nhắc cho hội thoại đã khóa" : "Schedule reminder for locked chat",
                open);
        } else {
            open.run();
        }
    }

    private static void showScheduleDialogUnlocked(Activity activity, String convId, String label, Runnable onSaved) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        boolean darkMode = ZaloUi.isDarkMode(activity,
            activity.getWindow() == null ? null : activity.getWindow().getDecorView());
        boolean vi = ZaloEnv.isVietnamese(Patch.LOCAL_MESSAGE_REMINDERS, activity);

        Dialog d = new Dialog(activity);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 18),
            ZaloUi.px(activity, 20), ZaloUi.px(activity, 14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ZaloUi.dialogColor(activity, darkMode));
        bg.setCornerRadius(ZaloUi.px(activity, 16));
        box.setBackground(bg);

        String who = sanitizeSnippet((label == null || label.trim().isEmpty()) ? convId : label, 80);
        TextView title = ZaloUi.text(activity,
            vi ? "⏰ Hẹn nhắc gửi tin — " + who : "⏰ Schedule reminder — " + who, darkMode);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);

        final long[] selectedTime = { System.currentTimeMillis() + 15 * 60_000L };
        TextView timeStatus = ZaloUi.text(activity, "", darkMode);
        timeStatus.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        timeStatus.setTextColor(ZaloUi.accentColor(darkMode));
        timeStatus.setPadding(0, ZaloUi.px(activity, 6), 0, ZaloUi.px(activity, 8));
        Runnable refreshTime = () -> timeStatus.setText(
            (vi ? "Thời gian nhắc: " : "Remind at: ")
                + formatTriggerTime(selectedTime[0], System.currentTimeMillis(), vi));
        refreshTime.run();
        box.addView(timeStatus);

        LinearLayout row1 = new LinearLayout(activity);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        addPresetChip(activity, row1, vi ? "+15 phút" : "+15m", darkMode, () -> {
            selectedTime[0] = System.currentTimeMillis() + 15 * 60_000L;
            refreshTime.run();
        });
        addPresetChip(activity, row1, vi ? "+1 giờ" : "+1h", darkMode, () -> {
            selectedTime[0] = System.currentTimeMillis() + 60 * 60_000L;
            refreshTime.run();
        });
        addPresetChip(activity, row1, vi ? "+3 giờ" : "+3h", darkMode, () -> {
            selectedTime[0] = System.currentTimeMillis() + 3 * 60 * 60_000L;
            refreshTime.run();
        });
        box.addView(row1);

        LinearLayout row2 = new LinearLayout(activity);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams r2lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r2lp.topMargin = ZaloUi.px(activity, 6);
        r2lp.bottomMargin = ZaloUi.px(activity, 10);
        addPresetChip(activity, row2, vi ? "8:00 sáng mai" : "Tomorrow 8:00", darkMode, () -> {
            selectedTime[0] = nextMorning8Am(System.currentTimeMillis());
            refreshTime.run();
        });
        addPresetChip(activity, row2, vi ? "Chọn giờ…" : "Pick time…", darkMode, () -> {
            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(selectedTime[0]);
            new TimePickerDialog(activity, (view, hourOfDay, minute) -> {
                Calendar picked = Calendar.getInstance();
                picked.set(Calendar.HOUR_OF_DAY, hourOfDay);
                picked.set(Calendar.MINUTE, minute);
                picked.set(Calendar.SECOND, 0);
                picked.set(Calendar.MILLISECOND, 0);
                if (picked.getTimeInMillis() <= System.currentTimeMillis() + 15_000L) {
                    picked.add(Calendar.DAY_OF_YEAR, 1);
                }
                selectedTime[0] = picked.getTimeInMillis();
                refreshTime.run();
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
        });
        box.addView(row2, r2lp);

        EditText ed = new EditText(activity);
        ed.setHint(vi ? "Nhập nội dung tin nhắn cần nhắc gửi..." : "Enter draft message to pre-fill...");
        ed.setHintTextColor(ZaloUi.secondaryText(darkMode));
        ed.setTextColor(ZaloUi.primaryText(activity, darkMode));
        ed.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        ed.setMinLines(3);
        ed.setMaxLines(6);
        ed.setGravity(Gravity.TOP | Gravity.START);
        ed.setFilters(new InputFilter[] { new InputFilter.LengthFilter(MAX_TEXT_LENGTH) });
        ed.setPadding(ZaloUi.px(activity, 12), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 12), ZaloUi.px(activity, 10));
        GradientDrawable edBg = new GradientDrawable();
        edBg.setColor(darkMode ? 0xFF1F2228 : 0xFFF3F5F8);
        edBg.setCornerRadius(ZaloUi.px(activity, 10));
        ed.setBackground(edBg);

        // Quick 1-tap template cards bar (built-in VN/EN templates + user saved templates).
        HorizontalScrollView tplScroll = new HorizontalScrollView(activity);
        tplScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout tplRow = new LinearLayout(activity);
        tplRow.setOrientation(LinearLayout.HORIZONTAL);
        tplScroll.addView(tplRow);
        LinearLayout.LayoutParams tplLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tplLp.bottomMargin = ZaloUi.px(activity, 8);
        Runnable[] rebuildTemplates = new Runnable[1];
        rebuildTemplates[0] = () -> {
            tplRow.removeAllViews();
            List<TemplateItem> custom = loadCustomTemplates(activity);
            for (int idx = 0; idx < custom.size(); idx++) {
                final int customIdx = idx;
                final TemplateItem item = custom.get(idx);
                TextView chip = buildTemplateChip(activity, "★ " + item.title, true, darkMode);
                chip.setOnClickListener(v -> {
                    ed.setText(item.body);
                    ed.setSelection(item.body.length());
                });
                chip.setOnLongClickListener(v -> {
                    deleteCustomTemplate(activity, customIdx);
                    rebuildTemplates[0].run();
                    Toast.makeText(activity, vi ? "Đã xóa mẫu nhắc nhở" : "Template deleted", Toast.LENGTH_SHORT).show();
                    return true;
                });
                tplRow.addView(chip);
            }
            for (TemplateItem item : defaultTemplates(vi)) {
                TextView chip = buildTemplateChip(activity, item.title, false, darkMode);
                chip.setOnClickListener(v -> {
                    ed.setText(item.body);
                    ed.setSelection(item.body.length());
                });
                tplRow.addView(chip);
            }
            TextView saveTplChip = buildTemplateChip(activity, vi ? "+ Lưu mẫu" : "+ Save template", true, darkMode);
            saveTplChip.setOnClickListener(v -> {
                String current = ed.getText() == null ? "" : ed.getText().toString().trim();
                if (current.isEmpty()) {
                    Toast.makeText(activity,
                        vi ? "Nhập nội dung tin nhắn trước để lưu thành mẫu" : "Type a message first to save as template",
                        Toast.LENGTH_SHORT).show();
                    return;
                }
                String autoTitle = sanitizeSnippet(current, 18);
                if (saveCustomTemplate(activity, autoTitle, current)) {
                    rebuildTemplates[0].run();
                    Toast.makeText(activity, vi ? "Đã lưu mẫu tin nhắn nhanh (giữ lâu để xóa)" : "Saved quick template (long-press to remove)",
                        Toast.LENGTH_SHORT).show();
                }
            });
            tplRow.addView(saveTplChip);
        };
        rebuildTemplates[0].run();
        box.addView(tplScroll, tplLp);

        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        elp.bottomMargin = ZaloUi.px(activity, 12);
        box.addView(ed, elp);

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);
        TextView cancel = ZaloUi.text(activity, vi ? "Hủy" : "Cancel", darkMode);
        cancel.setTextColor(ZaloUi.secondaryText(darkMode));
        cancel.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 14), ZaloUi.px(activity, 10));
        cancel.setOnClickListener(v -> d.dismiss());

        TextView save = ZaloUi.text(activity, vi ? "Đặt lịch nhắc" : "Schedule", darkMode);
        save.setTextColor(ZaloUi.accentColor(darkMode));
        save.setTypeface(Typeface.DEFAULT_BOLD);
        save.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 10), ZaloUi.px(activity, 10));
        final boolean[] submitted = { false };
        save.setOnClickListener(v -> {
            if (submitted[0]) return;
            String draft = ed.getText().toString().trim();
            if (draft.isEmpty()) {
                Toast.makeText(activity, vi ? "Hãy nhập nội dung tin nhắn trước" : "Enter a draft message first",
                    Toast.LENGTH_SHORT).show();
                return;
            }
            submitted[0] = true;
            final long triggerAt = selectedTime[0];
            final Context appCtx = activity.getApplicationContext();
            IO_EXECUTOR.execute(() -> {
                ReminderEntry created = scheduleReminder(appCtx, convId, who, draft, triggerAt);
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (created != null) {
                        Toast.makeText(appCtx,
                            (vi ? "Đã hẹn nhắc lúc " : "Reminder set for ")
                                + formatTriggerTime(created.triggerAtMs, System.currentTimeMillis(), vi),
                            Toast.LENGTH_LONG).show();
                        if (onSaved != null) onSaved.run();
                    }
                });
            });
            d.dismiss();
        });
        actions.addView(cancel);
        actions.addView(save);
        box.addView(actions);

        d.setContentView(box);
        if (d.getWindow() != null) {
            d.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            d.getWindow().setLayout((int) (activity.getResources().getDisplayMetrics().widthPixels * 0.90f),
                ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        d.show();
    }

    /** Opens the full-screen Reminders Vault manager in Zaxor Settings. */
    public static void showVaultPage(Context context, boolean darkMode, boolean vi, Runnable onChanged) {
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null) return;
        BiometricLock.guardSensitiveAction(activity,
            vi ? "Quản lý lịch nhắc gửi tin" : "Manage scheduled reminders",
            () -> showVaultPageUnlocked(activity, darkMode, vi, onChanged));
    }

    private static void showVaultPageUnlocked(Activity activity, boolean darkMode, boolean vi, Runnable onChanged) {
        Dialog page = ZaloUi.page(activity, vi ? "Lịch nhắc gửi tin nhắn" : "Scheduled message reminders", darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");
        Runnable[] reload = new Runnable[1];
        reload[0] = () -> {
            final Context appCtx = activity.getApplicationContext();
            IO_EXECUTOR.execute(() -> {
                List<ReminderEntry> items = loadAll(appCtx);
                Collections.sort(items, (a, b) -> {
                    if (a.fired != b.fired) return a.fired ? 1 : -1;
                    return Long.compare(a.triggerAtMs, b.triggerAtMs);
                });
                new Handler(Looper.getMainLooper()).post(() -> {
                    if (!page.isShowing()) return;
                    renderVaultItems(activity, list, items, darkMode, vi, reload[0], onChanged);
                });
            });
        };
        if (onChanged != null) page.setOnDismissListener(d -> onChanged.run());
        page.show();
        if (page.getWindow() != null) {
            page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
        reload[0].run();
    }

    private static void renderVaultItems(Activity activity, LinearLayout list, List<ReminderEntry> items,
            boolean darkMode, boolean vi, Runnable reload, Runnable onChanged) {
        list.removeAllViews();
        if (items.isEmpty()) {
            TextView empty = ZaloUi.text(activity,
                vi ? "Chưa có lịch nhắc gửi tin nào.\nMở Tùy chọn (⋮) trong khung chat hoặc nhấn giữ bất kỳ hội thoại nào để hẹn giờ nhắc kèm nội dung soạn sẵn."
                    : "No scheduled reminders yet.\nOpen Chat Info or long-press any conversation to schedule a reminder with a pre-filled draft.",
                darkMode);
            empty.setTextColor(ZaloUi.secondaryText(darkMode));
            empty.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 24),
                ZaloUi.px(activity, 20), ZaloUi.px(activity, 24));
            list.addView(empty);
            return;
        }
        long now = System.currentTimeMillis();
        for (ReminderEntry entry : items) {
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 12),
                ZaloUi.px(activity, 14), ZaloUi.px(activity, 12));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(darkMode ? 0xFF1D2026 : 0xFFF7F8FA);
            bg.setCornerRadius(ZaloUi.px(activity, 12));
            card.setBackground(bg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(ZaloUi.px(activity, 16), ZaloUi.px(activity, 5),
                ZaloUi.px(activity, 16), ZaloUi.px(activity, 5));

            String who = sanitizeSnippet(entry.label.isEmpty() ? entry.convId : entry.label, 80);
            String statusTag = entry.fired ? (vi ? "✓ Đã nhắc • " : "✓ Sent • ") : "⏰ ";
            TextView hdr = ZaloUi.text(activity, statusTag + who + " • " + formatTriggerTime(entry.triggerAtMs, now, vi), darkMode);
            hdr.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            hdr.setTypeface(Typeface.DEFAULT_BOLD);
            hdr.setTextColor(entry.fired ? ZaloUi.secondaryText(darkMode) : ZaloUi.accentColor(darkMode));
            card.addView(hdr);

            TextView txt = ZaloUi.text(activity, sanitizeSnippet(entry.text, 180), darkMode);
            txt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            txt.setPadding(0, ZaloUi.px(activity, 6), 0, ZaloUi.px(activity, 8));
            card.addView(txt);

            LinearLayout btnRow = new LinearLayout(activity);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            btnRow.setGravity(Gravity.END);

            TextView copy = ZaloUi.text(activity, vi ? "Chép" : "Copy", darkMode);
            copy.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            copy.setTypeface(Typeface.DEFAULT_BOLD);
            copy.setTextColor(ZaloUi.accentColor(darkMode));
            copy.setPadding(ZaloUi.px(activity, 10), ZaloUi.px(activity, 4), ZaloUi.px(activity, 10), ZaloUi.px(activity, 4));
            copy.setOnClickListener(v -> {
                copySensitive(activity, entry.text);
                Toast.makeText(activity, vi ? "Đã chép nội dung" : "Copied", Toast.LENGTH_SHORT).show();
            });
            btnRow.addView(copy);

            TextView snooze = ZaloUi.text(activity, vi ? "+15p" : "+15m", darkMode);
            snooze.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            snooze.setTypeface(Typeface.DEFAULT_BOLD);
            snooze.setTextColor(ZaloUi.primaryText(activity, darkMode));
            snooze.setPadding(ZaloUi.px(activity, 10), ZaloUi.px(activity, 4), ZaloUi.px(activity, 10), ZaloUi.px(activity, 4));
            snooze.setOnClickListener(v -> IO_EXECUTOR.execute(() -> {
                Context appCtx = activity.getApplicationContext();
                deleteReminder(appCtx, entry.id);
                scheduleReminder(appCtx, entry.convId, entry.label, entry.text, System.currentTimeMillis() + 15 * 60_000L);
                new Handler(Looper.getMainLooper()).post(() -> {
                    reload.run();
                    if (onChanged != null) onChanged.run();
                });
            }));
            btnRow.addView(snooze);

            TextView del = ZaloUi.text(activity, vi ? "Xóa" : "Delete", darkMode);
            del.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            del.setTypeface(Typeface.DEFAULT_BOLD);
            del.setTextColor(0xFFE53935);
            del.setPadding(ZaloUi.px(activity, 10), ZaloUi.px(activity, 4), ZaloUi.px(activity, 4), ZaloUi.px(activity, 4));
            del.setOnClickListener(v -> IO_EXECUTOR.execute(() -> {
                deleteReminder(activity.getApplicationContext(), entry.id);
                new Handler(Looper.getMainLooper()).post(() -> {
                    reload.run();
                    if (onChanged != null) onChanged.run();
                });
            }));
            btnRow.addView(del);

            card.addView(btnRow);
            list.addView(card, lp);
        }
    }

    private static TextView buildTemplateChip(Activity activity, String label, boolean accent, boolean darkMode) {
        TextView chip = new TextView(activity);
        chip.setText(label);
        chip.setSingleLine(true);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        chip.setTypeface(Typeface.DEFAULT_BOLD);
        chip.setTextColor(accent ? ZaloUi.accentColor(darkMode) : ZaloUi.primaryText(activity, darkMode));
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(ZaloUi.px(activity, 10), ZaloUi.px(activity, 6),
            ZaloUi.px(activity, 10), ZaloUi.px(activity, 6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(accent
            ? (darkMode ? 0xFF1A2940 : 0xFFE6F0FF)
            : (darkMode ? 0xFF232833 : 0xFFEEF2F8));
        bg.setCornerRadius(ZaloUi.px(activity, 14));
        chip.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginEnd(ZaloUi.px(activity, 6));
        chip.setLayoutParams(lp);
        return chip;
    }

    private static void addPresetChip(Activity activity, LinearLayout row, String label, boolean darkMode, Runnable action) {
        TextView chip = new TextView(activity);
        chip.setText(label);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        chip.setTypeface(Typeface.DEFAULT_BOLD);
        chip.setTextColor(ZaloUi.primaryText(activity, darkMode));
        chip.setGravity(Gravity.CENTER);
        chip.setMinimumHeight(ZaloUi.px(activity, 36));
        chip.setPadding(ZaloUi.px(activity, 10), ZaloUi.px(activity, 6),
            ZaloUi.px(activity, 10), ZaloUi.px(activity, 6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(darkMode ? 0xFF232833 : 0xFFEEF2F8);
        bg.setCornerRadius(ZaloUi.px(activity, 10));
        chip.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMarginEnd(ZaloUi.px(activity, 6));
        chip.setOnClickListener(v -> action.run());
        row.addView(chip, lp);
    }

    private static TextView makeActionBtn(Activity activity, String label, int color, boolean darkMode) {
        TextView btn = new TextView(activity);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(color);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 10),
            ZaloUi.px(activity, 14), ZaloUi.px(activity, 10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(darkMode ? 0xFF20252E : 0xFFF2F4F8);
        bg.setCornerRadius(ZaloUi.px(activity, 10));
        btn.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = ZaloUi.px(activity, 8);
        btn.setLayoutParams(lp);
        return btn;
    }

    private static void copySensitive(Context context, String text) {
        ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm == null) return;
        ClipData clip = ClipData.newPlainText("Zalo reminder", text);
        if (Build.VERSION.SDK_INT >= 24) {
            PersistableBundle extras = new PersistableBundle();
            extras.putBoolean("android.content.extra.IS_SENSITIVE", true);
            clip.getDescription().setExtras(extras);
        }
        cm.setPrimaryClip(clip);
    }

    private static String extractConvIdFromChatView(Object chatView) {
        try {
            Field pf = findField(chatView.getClass(), bakedChatPresenterField());
            if (pf == null) return null;
            Object presenter = pf.get(chatView);
            if (presenter == null) return null;
            Method m = findNoArgMethod(presenter.getClass(), bakedPresenterConvIdMethod());
            if (m == null) return null;
            Object val = m.invoke(presenter);
            return val instanceof String ? (String) val : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static EditText extractComposerEditText(Object chatView) {
        try {
            Field ef = findField(chatView.getClass(), bakedComposerEditTextField());
            if (ef != null) {
                Object val = ef.get(chatView);
                if (val instanceof EditText) return (EditText) val;
            }
        } catch (Throwable ignored) { }
        return null;
    }

    private static Field findField(Class<?> cls, String name) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) { }
        }
        return null;
    }

    private static Method findNoArgMethod(Class<?> cls, String name) {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) { }
        }
        return null;
    }

    public static void registerConversationMenu() {
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object row) {
                if (!isEnabled(context)) return;
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.LOCAL_MESSAGE_REMINDERS, context);
                    Drawable icon = ZaloUi.zdsIcon(context, "calendar", ZaloUi.isDarkMode(context, null));
                    items.add(ConversationMenuRegistry.createItem(menuView, MENU_ITEM_ID, icon,
                        vi ? "Hẹn nhắc gửi tin" : "Schedule message reminder"));
                } catch (Exception failure) {
                    ZaxorLog.swallowedOnce(Patch.LOCAL_MESSAGE_REMINDERS, TAG, "append conv menu failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object row) {
                if (itemId != MENU_ITEM_ID) return false;
                if (context != null) {
                    String title = ConversationMenuRegistry.extractConversationTitle(row, convId);
                    showScheduleDialog(context, convId, title, null);
                }
                return true;
            }
        });
    }

    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override public Patch patch() { return Patch.LOCAL_MESSAGE_REMINDERS; }
            @Override public int[] ids() { return new int[] { CHAT_INFO_ROW_ID }; }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                Context context = ZaloEnv.appContext(Patch.LOCAL_MESSAGE_REMINDERS);
                if (context == null || !isEnabled(context)) return;
                boolean vi = ZaloEnv.isVietnamese(Patch.LOCAL_MESSAGE_REMINDERS, context);
                int count = pendingCountForChat(context, chat.uid);
                String pkg = context.getPackageName();
                int icon = MessageMenuRegistry.resolveDrawableId(context, "zds_ic_calendar_line_24");
                int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
                String sub = count > 0
                    ? (vi ? "Đang có " + count + " lịch nhắc chờ gửi" : count + " pending reminder(s)")
                    : (vi ? "Đặt giờ nhắc kèm nội dung tự điền vào ô chat" : "Set a reminder with auto-prefilled draft");
                rows.add(new ChatInfoRows.Row(CHAT_INFO_ROW_ID, icon, tint,
                    vi ? "Hẹn nhắc gửi tin (Aurora)" : "Schedule reminder (Aurora)", sub, null));
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                Context context = ZaloEnv.appContext(Patch.LOCAL_MESSAGE_REMINDERS);
                if (context != null) {
                    showScheduleDialog(context, chat.uid, chat.name(), chat::refresh);
                }
                return false;
            }
        });
    }
}

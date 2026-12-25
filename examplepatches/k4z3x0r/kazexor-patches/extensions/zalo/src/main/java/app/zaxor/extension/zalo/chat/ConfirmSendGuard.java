/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.chat;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.media.VoiceCopyEditor;
import app.zaxor.extension.zalo.settings.PhotoTextReview;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Per-conversation accidental-send guard. When a conversation is marked protected (via Chat Info
 * or Conversation long-press menu), sending text messages — and optionally photos, videos, files,
 * and voice messages — pops a 1-tap confirmation dialog before dispatching, with an optional
 * 60-second temporary unlock for rapid replies.
 */
public final class ConfirmSendGuard {
    private static final String TAG = "ConfirmSendGuard";
    public static final int MENU_ITEM_ID = 0x5A585347; // "ZXSG"
    public static final int CHAT_INFO_ROW_ID = 0x4e80;
    public static final long TEMP_UNLOCK_MS = 60_000L;
    private static final long IN_FLIGHT_REDISPATCH_GRACE_MS = 2_500L;
    private static final String CONVERSATION_CLASS = "com.zing.zalo.data.chat.model.tabmessage.Conversation";

    private static final ThreadLocal<Boolean> BYPASS_ONCE = new ThreadLocal<>();
    private static final Map<String, Long> TEMP_UNLOCKED_UNTIL = new ConcurrentHashMap<>();
    private static final Map<String, Long> IN_FLIGHT_UNTIL = new ConcurrentHashMap<>();

    private ConfirmSendGuard() { }

    public static String bakedSendMethodName() { return "u7"; }
    public static String bakedConvIdMethodName() { return "g2"; }
    public static String bakedViewFieldName() { return "a"; }
    public static String bakedComposerTextMethod() { return "v8"; }
    public static String bakedFileSendMethodName() { return "g7"; }
    public static String bakedGallerySendMethodName() { return "a7"; }
    public static String bakedCameraSendMethodName() { return "M2"; }
    public static String bakedVoiceSendMethodName() { return "e"; }
    public static String bakedQuickMediaSendMethodName() { return "u"; }
    public static String bakedNr4SessionFieldName() { return "i"; }
    public static String bakedChatPresenterFieldName() { return "H1"; }

    public static boolean isMediaVoiceGuardEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.SEND_GUARD_MEDIA_VOICE, true);
    }

    private static String accountSuffix() {
        String acct = ZaloEnv.currentAccount(Patch.CONFIRM_SEND_GUARD);
        return (acct == null || acct.isEmpty()) ? "default" : acct;
    }

    private static String prefsKey() {
        return ZaxorPrefs.SEND_GUARD_CHAT_IDS + accountSuffix();
    }

    private static String unlockKey(String convId) {
        return accountSuffix() + ":" + convId;
    }

    public static Set<String> guardedChats(Context context) {
        if (context == null) return Collections.emptySet();
        Set<String> stored = ZaxorPrefs.of(context).getStringSet(prefsKey(), null);
        return stored == null ? Collections.emptySet() : new HashSet<>(stored);
    }

    public static boolean isChatGuarded(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return false;
        return guardedChats(context).contains(convId);
    }

    public static boolean toggleChatGuarded(Context context, String convId) {
        if (context == null || convId == null || convId.isEmpty()) return false;
        Set<String> set = new HashSet<>(guardedChats(context));
        boolean added;
        if (set.contains(convId)) {
            set.remove(convId);
            String key = unlockKey(convId);
            TEMP_UNLOCKED_UNTIL.remove(key);
            IN_FLIGHT_UNTIL.remove(key);
            added = false;
        } else {
            set.add(convId);
            added = true;
        }
        ZaxorPrefs.of(context).edit().putStringSet(prefsKey(), set).apply();
        return added;
    }

    public static void clearAll(Context context) {
        TEMP_UNLOCKED_UNTIL.clear();
        IN_FLIGHT_UNTIL.clear();
        if (context == null) return;
        ZaxorPrefs.of(context).edit().remove(prefsKey()).apply();
    }

    /** Pure decision helper for unit tests. */
    public static boolean shouldPromptConfirmation(boolean guarded, boolean bypassOnce, long unlockedUntilMs, long nowMs) {
        if (!guarded || bypassOnce) return false;
        return unlockedUntilMs <= 0L || nowMs >= unlockedUntilMs;
    }

    /** Pure helper for media/file/voice interception decisions. */
    public static boolean shouldPromptMediaConfirmation(boolean mediaGuardEnabled, boolean guarded,
            boolean bypassOnce, long unlockedUntilMs, long inFlightUntilMs, long nowMs) {
        if (!mediaGuardEnabled) return false;
        if (inFlightUntilMs > 0L && nowMs < inFlightUntilMs) return false;
        return shouldPromptConfirmation(guarded, bypassOnce, unlockedUntilMs, nowMs);
    }

    /** Pure human-readable summary helper for media/file/voice confirmation dialogs. */
    public static String describeMediaPayload(String kind, int itemCount, String nameOrPath, boolean vi) {
        String baseName = extractSafeDisplayName(nameOrPath);
        if ("voice".equals(kind)) {
            return vi ? "Tin nhắn thoại" : "Voice message";
        }
        if ("file".equals(kind)) {
            if (itemCount > 1) return vi ? "Tệp đính kèm (" + itemCount + " tệp)" : "File attachments (" + itemCount + " files)";
            if (!baseName.isEmpty()) return (vi ? "Tệp: " : "File: ") + baseName;
            return vi ? "Tệp đính kèm" : "File attachment";
        }
        if ("camera".equals(kind)) {
            if (!baseName.isEmpty()) return (vi ? "Ảnh / Video từ Camera: " : "Camera media: ") + baseName;
            return vi ? "Ảnh / Video từ Camera" : "Camera photo / video";
        }
        if (itemCount > 1) {
            return vi ? "Ảnh / Video (" + itemCount + " mục)" : "Photos / Videos (" + itemCount + " items)";
        }
        if (!baseName.isEmpty()) {
            return (vi ? "Ảnh / Video: " : "Photo / Video: ") + baseName;
        }
        return vi ? "Ảnh / Video" : "Photo / Video";
    }

    public static String extractSafeDisplayName(String path) {
        if (path == null) return "";
        String trimmed = path.trim();
        int query = trimmed.indexOf('?');
        if (query >= 0) trimmed = trimmed.substring(0, query);
        int fragment = trimmed.indexOf('#');
        if (fragment >= 0) trimmed = trimmed.substring(0, fragment);
        if (trimmed.isEmpty()) return "";
        int slash = Math.max(trimmed.lastIndexOf('/'), trimmed.lastIndexOf('\\'));
        String name = slash >= 0 ? trimmed.substring(slash + 1) : trimmed;
        StringBuilder sb = new StringBuilder(Math.min(name.length(), 64));
        for (int i = 0; i < name.length() && sb.length() < 64; i++) {
            char c = name.charAt(i);
            if (!Character.isISOControl(c) && Character.getType(c) != Character.FORMAT) {
                sb.append(c);
            }
        }
        return sb.toString().trim();
    }

    /** Strips ISO control and Unicode Bidi format characters from arbitrary preview snippets. */
    public static String sanitizePreviewSnippet(String raw, int maxLen) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder(Math.min(raw.length(), maxLen + 2));
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (Character.getType(c) == Character.FORMAT) continue;
            if (Character.isISOControl(c)) {
                if (sb.length() > 0 && sb.charAt(sb.length() - 1) != ' ') sb.append(' ');
                continue;
            }
            sb.append(c);
            if (sb.length() >= maxLen) break;
        }
        String s = sb.toString().trim();
        if (raw.trim().length() > maxLen && s.length() >= maxLen) {
            return s.substring(0, Math.max(1, maxLen - 1)) + "…";
        }
        return s;
    }

    /** Hooked at entry of {@code ChatPresenter.u7()V}. Returns true when intercepted for confirmation. */
    public static boolean interceptSend(Object presenter) {
        if (presenter == null) return false;
        if (Boolean.TRUE.equals(BYPASS_ONCE.get())) return false;
        if (app.zaxor.extension.zalo.settings.ScheduledDrafts.intercept(presenter)) return true;
        if (app.zaxor.extension.zalo.settings.ComposerTools.delay(presenter) || app.zaxor.extension.zalo.settings.ConversationTools.draft(presenter)) return true;
        try {
            Context appContext = ZaloEnv.appContext(Patch.CONFIRM_SEND_GUARD);
            String convId = extractConvId(presenter);
            if (convId == null || convId.isEmpty()) return false;
            boolean guarded = app.zaxor.extension.zalo.settings.LocalPolicy.recipient(isChatGuarded(appContext, convId), convId);
            long now = SystemClock.elapsedRealtime();
            Long untilObj = TEMP_UNLOCKED_UNTIL.get(unlockKey(convId));
            long until = untilObj != null ? untilObj : 0L;
            String preview = extractComposerText(presenter);
            boolean wrongGroupAlert = false;
            String wrongGroupReason = null;
            if (ZaloEliteChatGuards.isWrongGroupGuardEnabled(appContext) && preview != null && !preview.trim().isEmpty()) {
                ZaloEliteChatGuards.SendRiskVerdict verdict = ZaloEliteChatGuards.evaluateSendRisk(
                    convId, preview, convId.startsWith("g") || convId.contains("_"), System.currentTimeMillis());
                if (verdict.shouldWarn) {
                    wrongGroupAlert = true;
                    boolean viCheck = ZaloEnv.isVietnamese(Patch.CONFIRM_SEND_GUARD, appContext);
                    wrongGroupReason = viCheck ? verdict.messageVi : verdict.messageEn;
                }
            }
            if (!wrongGroupAlert && !shouldPromptConfirmation(guarded, false, until, now)) {
                return false;
            }
            Activity activity = ZaloEnv.topActivity(appContext);
            if (activity == null) return false;
            if (preview != null && preview.trim().isEmpty()) {
                // Empty composer (e.g., voice hold / no text): don't block empty clicks.
                return false;
            }
            Hits.confirmSendGuard();
            boolean vi = ZaloEnv.isVietnamese(Patch.CONFIRM_SEND_GUARD, activity);
            String snippet = sanitizePreviewSnippet(preview, 100);
            String dialogTitle = wrongGroupAlert
                ? (vi ? "Cảnh báo gửi nhầm / nội dung nhạy cảm!" : "Wrong-Group / Sensitive Send Warning!")
                : (vi ? "Xác nhận gửi tin nhắn?" : "Confirm sending message?");
            String dialogBody = wrongGroupAlert && wrongGroupReason != null
                ? (wrongGroupReason + "\n\n" + (vi ? "Nội dung: \"" : "Message: \"") + snippet + "\"")
                : (vi ? "Nội dung: \"" + snippet + "\"" : "Message: \"" + snippet + "\"");
            postConfirmDialog(activity, convId, null, () -> extractConvId(presenter),
                dialogTitle,
                dialogBody,
                () -> invokeOriginalSend(presenter));
            return true;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CONFIRM_SEND_GUARD, TAG, "interceptSend failed", failure);
            return false;
        }
    }

    /** Hooked at entry of {@code ChatPresenter.g7(Lchn;)V} (FileSelectView attachment send). */
    public static boolean interceptFileSend(Object presenter, Object filePayload) {
        if (presenter == null || filePayload == null) return false;
        if (Boolean.TRUE.equals(BYPASS_ONCE.get())) return false;
        try {
            Context appContext = ZaloEnv.appContext(Patch.CONFIRM_SEND_GUARD);
            String convId = extractConvId(presenter);
            if (!app.zaxor.extension.zalo.settings.LocalPolicy.guardFile(shouldGuardMediaNow(appContext, convId), convId)) return false;
            Activity activity = ZaloEnv.topActivity(appContext);
            if (activity == null) return false;
            int count = extractCollectionSizeFromObject(filePayload);
            String firstPath = extractFirstStringFromObject(filePayload);
            Hits.confirmSendGuard();
            boolean vi = ZaloEnv.isVietnamese(Patch.CONFIRM_SEND_GUARD, activity);
            String desc = app.zaxor.extension.zalo.settings.LocalPolicy.fileInfo(describeMediaPayload("file", count, firstPath, vi), filePayload);
            postConfirmDialog(activity, convId, null, () -> extractConvId(presenter),
                vi ? "Xác nhận gửi tệp đính kèm?" : "Confirm sending file?",
                desc,
                () -> {
                    markInFlight(convId);
                    invokeWithBypass(presenter, bakedFileSendMethodName(), new Object[] { filePayload });
                });
            return true;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CONFIRM_SEND_GUARD, TAG, "interceptFileSend failed", failure);
            return false;
        }
    }

    /** Hooked at entry of {@code ChatPresenter.a7(ArrayList, Z)V} (GalleryPickerView send). */
    public static boolean interceptGallerySend(Object presenter, ArrayList<?> items, boolean flag) {
        if (presenter == null || !flag || items == null || items.isEmpty()) return false;
        if (Boolean.TRUE.equals(BYPASS_ONCE.get())) return false;
        try {
            Context appContext = ZaloEnv.appContext(Patch.CONFIRM_SEND_GUARD);
            String convId = extractConvId(presenter);
            if (!shouldGuardMediaNow(appContext, convId)) return false;
            Activity activity = ZaloEnv.topActivity(appContext);
            if (activity == null) return false;
            ArrayList<Object> snapshot = new ArrayList<>(items);
            String firstName = snapshot.isEmpty() ? "" : extractFirstStringFromObject(snapshot.get(0));
            Hits.confirmSendGuard();
            boolean vi = ZaloEnv.isVietnamese(Patch.CONFIRM_SEND_GUARD, activity);
            String desc = reviewMedia(snapshot, firstName, vi);
            postConfirmDialog(activity, convId, snapshot.size() == 1 ? firstName : null, () -> extractConvId(presenter),
                vi ? "Xác nhận gửi ảnh / video?" : "Confirm sending media?",
                desc,
                () -> {
                    markInFlight(convId);
                    invokeWithBypass(presenter, bakedGallerySendMethodName(), new Object[] { snapshot, flag });
                });
            return true;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CONFIRM_SEND_GUARD, TAG, "interceptGallerySend failed", failure);
            return false;
        }
    }

    /** Hooked at entry of {@code ChatPresenter.M2(Z, Lcv;, I)V} (in-app Camera send). */
    public static boolean interceptCameraSend(Object presenter, boolean flag, Object cameraPayload, int src) {
        if (presenter == null || !flag || cameraPayload == null) return false;
        if (Boolean.TRUE.equals(BYPASS_ONCE.get())) return false;
        try {
            Context appContext = ZaloEnv.appContext(Patch.CONFIRM_SEND_GUARD);
            String convId = extractConvId(presenter);
            if (!shouldGuardMediaNow(appContext, convId)) return false;
            Activity activity = ZaloEnv.topActivity(appContext);
            if (activity == null) return false;
            String firstName = extractFirstStringFromObject(cameraPayload);
            Hits.confirmSendGuard();
            boolean vi = ZaloEnv.isVietnamese(Patch.CONFIRM_SEND_GUARD, activity);
            String desc = needsReview(firstName) ? reviewWarning(vi) : describeMediaPayload("camera", 1, firstName, vi);
            postConfirmDialog(activity, convId, firstName, () -> extractConvId(presenter),
                vi ? "Xác nhận gửi ảnh / video từ Camera?" : "Confirm sending camera media?",
                desc,
                () -> {
                    markInFlight(convId);
                    invokeWithBypass(presenter, bakedCameraSendMethodName(), new Object[] { flag, cameraPayload, src });
                });
            return true;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CONFIRM_SEND_GUARD, TAG, "interceptCameraSend failed", failure);
            return false;
        }
    }

    /** Hooked at entry of {@code Lnr4;->e(String)V} (Voice message send). */
    public static boolean interceptVoiceSend(Object nr4, String voicePath) {
        if (nr4 == null || voicePath == null || voicePath.trim().isEmpty()) return false;
        if (Boolean.TRUE.equals(BYPASS_ONCE.get())) return false;
        try {
            Context appContext = ZaloEnv.appContext(Patch.CONFIRM_SEND_GUARD);
            String convId = extractConvIdFromNr4(nr4);
            if (!shouldGuardMediaNow(appContext, convId)) return false;
            Activity activity = ZaloEnv.topActivity(appContext);
            if (activity == null) return false;
            Hits.confirmSendGuard();
            boolean vi = ZaloEnv.isVietnamese(Patch.CONFIRM_SEND_GUARD, activity);
            String desc = describeMediaPayload("voice", 1, voicePath, vi);
            postConfirmDialog(activity, convId, null, () -> extractConvIdFromNr4(nr4),
                vi ? "Xác nhận gửi tin nhắn thoại?" : "Confirm sending voice note?",
                desc,
                () -> {
                    markInFlight(convId);
                    invokeWithBypass(nr4, bakedVoiceSendMethodName(), new Object[] { voicePath });
                }, voicePath, nr4);
            return true;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CONFIRM_SEND_GUARD, TAG, "interceptVoiceSend failed", failure);
            return false;
        }
    }

    /** Hooked at entry of {@code Lnr4;->u(List, I, I)V} (inline Quick-Picker photo/video send). */
    public static boolean interceptQuickMediaSend(Object nr4, List<?> items, int arg1, int arg2) {
        if (nr4 == null || items == null || items.isEmpty()) return false;
        if (Boolean.TRUE.equals(BYPASS_ONCE.get())) return false;
        try {
            Context appContext = ZaloEnv.appContext(Patch.CONFIRM_SEND_GUARD);
            String convId = extractConvIdFromNr4(nr4);
            if (!shouldGuardMediaNow(appContext, convId)) return false;
            Activity activity = ZaloEnv.topActivity(appContext);
            if (activity == null) return false;
            ArrayList<Object> snapshot = new ArrayList<>(items);
            String firstName = snapshot.isEmpty() ? "" : extractFirstStringFromObject(snapshot.get(0));
            Hits.confirmSendGuard();
            boolean vi = ZaloEnv.isVietnamese(Patch.CONFIRM_SEND_GUARD, activity);
            String desc = reviewMedia(snapshot, firstName, vi);
            postConfirmDialog(activity, convId, snapshot.size() == 1 ? firstName : null, () -> extractConvIdFromNr4(nr4),
                vi ? "Xác nhận gửi ảnh / video?" : "Confirm sending media?",
                desc,
                () -> {
                    markInFlight(convId);
                    invokeWithBypass(nr4, bakedQuickMediaSendMethodName(), new Object[] { snapshot, arg1, arg2 });
                });
            return true;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.CONFIRM_SEND_GUARD, TAG, "interceptQuickMediaSend failed", failure);
            return false;
        }
    }

    private static boolean shouldGuardMediaNow(Context appContext, String convId) {
        if (app.zaxor.extension.zalo.settings.Studio.guard(appContext, convId)) return true;
        if (appContext == null || convId == null || convId.isEmpty()) return false;
        String key = unlockKey(convId);
        long now = SystemClock.elapsedRealtime();
        Long unlocked = TEMP_UNLOCKED_UNTIL.get(key);
        Long inFlight = IN_FLIGHT_UNTIL.get(key);
        return shouldPromptMediaConfirmation(
            isMediaVoiceGuardEnabled(appContext),
            isChatGuarded(appContext, convId),
            false,
            unlocked != null ? unlocked : 0L,
            inFlight != null ? inFlight : 0L,
            now);
    }

    private static void markInFlight(String convId) {
        if (convId == null || convId.isEmpty()) return;
        IN_FLIGHT_UNTIL.put(unlockKey(convId), SystemClock.elapsedRealtime() + IN_FLIGHT_REDISPATCH_GRACE_MS);
    }

    // Filename hints only. Never open a URI or send a selected image to a recognizer.
    static boolean needsReview(String raw) {
        String name = extractSafeDisplayName(raw);
        String normalized = java.text.Normalizer.normalize(name, java.text.Normalizer.Form.NFD)
                .toLowerCase(java.util.Locale.ROOT).replaceAll("\\p{M}+", "").replaceAll("[^a-z]+", " ");
        return REVIEW_NAME.matcher(normalized).find();
    }

    private static final java.util.regex.Pattern REVIEW_NAME = java.util.regex.Pattern.compile(
            "\\b(?:cccd|cmnd|passport|can cuoc|ho chieu|sao ke|bank statement|screen ?shot|anh chup man hinh|chup man hinh)\\b");

    static String reviewMedia(List<?> items, String firstName, boolean vi) {
        if (needsReview(firstName)) return reviewWarning(vi);
        for (int i = 1; i < items.size() && i < 100; i++) {
            if (needsReview(extractFirstStringFromObject(items.get(i)))) return reviewWarning(vi);
        }
        if (items.size() > 100) return vi ? "Kiểm tra ảnh trước khi gửi. Chỉ xét tên 100 mục đầu."
                : "Review your photos before sending. Only the first 100 names were checked.";
        return describeMediaPayload("media", items.size(), firstName, vi);
    }

    private static String reviewWarning(boolean vi) {
        return vi ? "Kiểm tra ảnh trước khi gửi. Tên tệp gợi ý có giấy tờ, sao kê hoặc ảnh chụp màn hình."
                : "Review before sending. A filename suggests an ID, a statement or a screenshot.";
    }

    static boolean sameRecipient(String account, String current, String chat, String target) {
        return account != null && !account.isEmpty() && account.equals(current)
                && chat != null && !chat.isEmpty() && chat.equals(target);
    }

    private static final ThreadLocal<Integer> EDITED_MS = new ThreadLocal<>();
    public static String voiceEditBinding() { return ""; }
    public static int editedDuration(int original) {
        Integer duration = EDITED_MS.get();
        return duration == null ? original : duration;
    }
    public static List<?> editedWaveform(List<?> original) {
        // The board samples describe the untrimmed recording. Zalo accepts an empty list when no board exists.
        return EDITED_MS.get() == null ? original : new ArrayList<>();
    }
    static boolean withEditedDuration(int ms, java.util.function.BooleanSupplier dispatch) {
        if (ms < 100 || ms > 91000 || EDITED_MS.get() != null) return false;
        EDITED_MS.set(ms);
        try { return dispatch.getAsBoolean(); }
        finally { EDITED_MS.remove(); }
    }

    private static void postConfirmDialog(Activity activity, String convId, String photo, java.util.function.Supplier<String> target,
            String dialogTitle, String detailLine, Runnable onConfirmed) {
        postConfirmDialog(activity, convId, photo, target, dialogTitle, detailLine, onConfirmed, null, null);
    }

    private static void postConfirmDialog(Activity activity, String convId, String photo, java.util.function.Supplier<String> target,
            String dialogTitle, String detailLine, Runnable onConfirmed, String recording, Object voiceOwner) {
        String account = ZaloEnv.currentAccount(Patch.CONFIRM_SEND_GUARD);
        java.util.function.BooleanSupplier valid = () -> !activity.isFinishing() && !activity.isDestroyed()
                && ZaloEnv.resumedActivity(activity.getApplicationContext()) == activity
                && sameRecipient(account, ZaloEnv.currentAccount(Patch.CONFIRM_SEND_GUARD), convId, target.get());
        Runnable show = () -> {
            java.util.function.BooleanSupplier check = () -> {
                if (valid.getAsBoolean()) return true;
                if (ZaloEnv.resumedActivity(activity.getApplicationContext()) == activity) {
                    Toast.makeText(activity, ZaloEnv.isVietnamese(Patch.CONFIRM_SEND_GUARD, activity)
                            ? "Không xác minh được người nhận. Hãy mở lại cuộc trò chuyện."
                            : "Could not verify the recipient. Reopen the chat.", Toast.LENGTH_SHORT).show();
                }
                return false;
            };
            if (check.getAsBoolean()) showConfirmDialog(activity, account, convId, photo, dialogTitle,
                    detailLine, check, onConfirmed, recording, voiceOwner);
        };
        if (Looper.myLooper() == Looper.getMainLooper()) show.run();
        else new Handler(Looper.getMainLooper()).post(show);
    }

    private static void showConfirmDialog(Activity activity, String account, String convId, String photo, String dialogTitle,
            String detailLine, java.util.function.BooleanSupplier valid, Runnable onConfirmed, String recording, Object voiceOwner) {
        boolean darkMode = ZaloUi.isDarkMode(activity,
            activity.getWindow() == null ? null : activity.getWindow().getDecorView());
        boolean vi = ZaloEnv.isVietnamese(Patch.CONFIRM_SEND_GUARD, activity);
        String msg = (vi
            ? "Đoạn chat này đang bật Chốt chống gửi nhầm.\n\n" + detailLine + "\n\nBạn có chắc chắn muốn gửi?"
            : "This conversation has Accidental Send Guard active.\n\n" + detailLine + "\n\nSend anyway?");

        // Custom dialog where Back press, outside tap, and Cancel are strict NO-OPs (never sends!).
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 18),
            ZaloUi.px(activity, 20), ZaloUi.px(activity, 14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ZaloUi.dialogColor(activity, darkMode));
        bg.setCornerRadius(ZaloUi.px(activity, 16));
        box.setBackground(bg);

        TextView title = ZaloUi.text(activity, dialogTitle, darkMode);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        box.addView(title);

        TextView body = ZaloUi.text(activity, msg, darkMode);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        body.setTextColor(ZaloUi.secondaryText(darkMode));
        body.setPadding(0, ZaloUi.px(activity, 8), 0, ZaloUi.px(activity, 14));
        box.addView(body);

        if (PhotoTextReview.available(activity, account, convId, photo)) {
            addDialogButton(activity, box, darkMode, vi ? "Kiểm tra chữ trên ảnh" : "Check photo text",
                    ZaloUi.primaryText(activity, darkMode),
                    () -> PhotoTextReview.scan(activity, dialog, body, account, convId, photo, valid, vi, msg));
        }
        final boolean[] acted = { false };
        if (recording != null && voiceOwner != null && "ready".equals(voiceEditBinding())
                && VoiceCopyEditor.canEditRecording(activity, convId)) {
            addDialogButton(activity, box, darkMode, vi ? "Cắt và nghe thử trước khi gửi" : "Trim and preview before sending",
                    ZaloUi.primaryText(activity, darkMode), () -> {
                        if (acted[0] || !valid.getAsBoolean()) return;
                        acted[0] = true;
                        dialog.dismiss();
                        VoiceCopyEditor.recording(activity, convId, recording, valid, (file, ms) ->
                            withEditedDuration(ms, () -> invokeWithBypass(voiceOwner, bakedVoiceSendMethodName(),
                                new Object[] { file.getAbsolutePath() })));
                    });
        }
        addDialogButton(activity, box, darkMode, vi ? "Gửi ngay mục này" : "Send this now",
            ZaloUi.accentColor(darkMode), () -> {
                if (acted[0]) return;
                acted[0] = true;
                dialog.dismiss();
                if (valid.getAsBoolean()) onConfirmed.run();
            });
        addDialogButton(activity, box, darkMode, vi ? "Mở khóa 60 giây & Gửi" : "Unlock 60s & Send",
            ZaloUi.primaryText(activity, darkMode), () -> {
                if (acted[0]) return;
                acted[0] = true;
                dialog.dismiss();
                if (!valid.getAsBoolean()) return;
                TEMP_UNLOCKED_UNTIL.put(account + ":" + convId, SystemClock.elapsedRealtime() + TEMP_UNLOCK_MS);
                onConfirmed.run();
            });
        addDialogButton(activity, box, darkMode, vi ? "Hủy (không gửi)" : "Cancel (do not send)",
            0xFFE53935, () -> {
                acted[0] = true;
                dialog.dismiss();
            });

        android.widget.ScrollView scroll = new android.widget.ScrollView(activity);
        scroll.addView(box);
        dialog.setContentView(scroll);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            int width = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.88f);
            dialog.getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private static void addDialogButton(Activity activity, LinearLayout parent, boolean darkMode,
            String label, int color, Runnable action) {
        TextView btn = new TextView(activity);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(color);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(ZaloUi.px(activity, 14), ZaloUi.px(activity, 11),
            ZaloUi.px(activity, 14), ZaloUi.px(activity, 11));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(darkMode ? 0xFF20252E : 0xFFF2F4F8);
        bg.setCornerRadius(ZaloUi.px(activity, 10));
        btn.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = ZaloUi.px(activity, 8);
        btn.setOnClickListener(v -> action.run());
        parent.addView(btn, lp);
    }

    /** Opens a management sheet in Zaxor Settings listing protected chats with 1-tap unguard. */
    public static void showGuardedChatsDialog(Context context, boolean darkMode, boolean vi, Runnable onChanged) {
        Activity activity = ZaloEnv.topActivity(context);
        if (activity == null) return;
        Dialog page = ZaloUi.page(activity, vi ? "Hội thoại đang bật chốt gửi" : "Protected chats (Send guard)", darkMode);
        LinearLayout list = page.findViewById(android.R.id.content).findViewWithTag("zaxor-list");
        Runnable[] render = new Runnable[1];
        render[0] = () -> {
            list.removeAllViews();
            Set<String> ids = guardedChats(activity);
            if (ids.isEmpty()) {
                TextView empty = ZaloUi.text(activity,
                    vi ? "Chưa có hội thoại nào bật chốt chống gửi nhầm.\nMở Tùy chọn (⋮) trong nhóm/người cần bảo vệ hoặc nhấn giữ hội thoại để bật."
                        : "No protected chats yet.\nOpen any chat's Options or long-press a conversation to enable Confirm before send.",
                    darkMode);
                empty.setTextColor(ZaloUi.secondaryText(darkMode));
                empty.setPadding(ZaloUi.px(activity, 20), ZaloUi.px(activity, 24),
                    ZaloUi.px(activity, 20), ZaloUi.px(activity, 24));
                list.addView(empty);
                return;
            }
            for (String cid : ids) {
                LinearLayout card = new LinearLayout(activity);
                card.setOrientation(LinearLayout.HORIZONTAL);
                card.setGravity(Gravity.CENTER_VERTICAL);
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

                TextView label = ZaloUi.text(activity, cid, darkMode);
                label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                label.setTypeface(Typeface.DEFAULT_BOLD);
                card.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView remove = new TextView(activity);
                remove.setText(vi ? "Gỡ chốt" : "Remove");
                remove.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                remove.setTypeface(Typeface.DEFAULT_BOLD);
                remove.setTextColor(0xFFE53935);
                remove.setPadding(ZaloUi.px(activity, 10), ZaloUi.px(activity, 6),
                    ZaloUi.px(activity, 4), ZaloUi.px(activity, 6));
                remove.setOnClickListener(v -> {
                    toggleChatGuarded(activity, cid);
                    render[0].run();
                    if (onChanged != null) onChanged.run();
                });
                card.addView(remove);
                list.addView(card, lp);
            }
        };
        if (onChanged != null) page.setOnDismissListener(d -> onChanged.run());
        render[0].run();
        page.show();
        if (page.getWindow() != null) {
            page.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }
    }

    private static void invokeOriginalSend(Object presenter) {
        invokeWithBypass(presenter, bakedSendMethodName(), new Object[0]);
    }

    private static boolean invokeWithBypass(Object target, String methodName, Object[] args) {
        if (target == null || methodName == null) return false;
        BYPASS_ONCE.set(Boolean.TRUE);
        try {
            Method m = findMethodByArity(target.getClass(), methodName, args);
            if (m == null) {
                ZaxorLog.w(Patch.CONFIRM_SEND_GUARD, TAG, "re-dispatch target missing: "
                    + target.getClass().getName() + "." + methodName);
                return false;
            }
            m.invoke(target, args);
            return true;
        } catch (Throwable failure) {
            ZaxorLog.e(Patch.CONFIRM_SEND_GUARD, TAG, "re-dispatch " + methodName + " failed", failure);
            return false;
        } finally {
            BYPASS_ONCE.remove();
        }
    }

    private static Method findMethodByArity(Class<?> cls, String name, Object[] args) {
        int arity = args == null ? 0 : args.length;
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (!m.getName().equals(name)) continue;
                Class<?>[] params = m.getParameterTypes();
                if (params.length != arity) continue;
                if (paramsMatch(params, args)) {
                    m.setAccessible(true);
                    return m;
                }
            }
        }
        return null;
    }

    private static boolean paramsMatch(Class<?>[] params, Object[] args) {
        for (int i = 0; i < params.length; i++) {
            Object arg = args[i];
            Class<?> p = params[i];
            if (arg == null) {
                if (p.isPrimitive()) return false;
                continue;
            }
            if (p.isPrimitive()) {
                if (p == boolean.class && arg instanceof Boolean) continue;
                if (p == int.class && arg instanceof Integer) continue;
                if (p == long.class && arg instanceof Long) continue;
                return false;
            }
            if (!p.isAssignableFrom(arg.getClass())) return false;
        }
        return true;
    }

    private static String extractConvId(Object presenter) {
        try {
            Method m = findNoArgMethod(presenter.getClass(), bakedConvIdMethodName());
            if (m == null) return null;
            Object val = m.invoke(presenter);
            return val instanceof String ? (String) val : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String extractConvIdFromNr4(Object nr4) {
        if (nr4 == null) return null;
        try {
            Field sessionField = findField(nr4.getClass(), bakedNr4SessionFieldName());
            if (sessionField != null) {
                Object session = sessionField.get(nr4);
                String cid = extractConvIdFromSession(session);
                if (cid != null && !cid.isEmpty()) return cid;
            }
        } catch (Throwable ignored) { }
        // Fallback: scan nr4 fields for any ChatSession/Conversation or ChatView -> H1 presenter.
        try {
            for (Field f : nr4.getClass().getDeclaredFields()) {
                if (f.getType().isPrimitive()) continue;
                f.setAccessible(true);
                Object v = f.get(nr4);
                if (v == null) continue;
                String cid = extractConvIdFromSession(v);
                if (cid != null && !cid.isEmpty()) return cid;
                if ("com.zing.zalo.ui.chat.ChatView".equals(v.getClass().getName())) {
                    Field presField = findField(v.getClass(), bakedChatPresenterFieldName());
                    if (presField != null) {
                        Object pres = presField.get(v);
                        if (pres != null) {
                            cid = extractConvId(pres);
                            if (cid != null && !cid.isEmpty()) return cid;
                        }
                    }
                }
            }
        } catch (Throwable ignored) { }
        return null;
    }

    private static String extractConvIdFromSession(Object obj) {
        if (obj == null) return null;
        if (CONVERSATION_CLASS.equals(obj.getClass().getName())) {
            try {
                Field b = findField(obj.getClass(), "b");
                Object val = b == null ? null : b.get(obj);
                if (val instanceof String && !((String) val).isEmpty()) return (String) val;
            } catch (Throwable ignored) { }
            return null;
        }
        try {
            for (Field f : obj.getClass().getDeclaredFields()) {
                if (CONVERSATION_CLASS.equals(f.getType().getName())) {
                    f.setAccessible(true);
                    Object conv = f.get(obj);
                    if (conv != null) {
                        Field b = findField(conv.getClass(), "b");
                        Object val = b == null ? null : b.get(conv);
                        if (val instanceof String && !((String) val).isEmpty()) return (String) val;
                    }
                }
            }
        } catch (Throwable ignored) { }
        return null;
    }

    private static int extractCollectionSizeFromObject(Object obj) {
        if (obj == null) return 1;
        if (obj instanceof Collection) return Math.max(1, ((Collection<?>) obj).size());
        for (Class<?> c = obj.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Collection.class.isAssignableFrom(f.getType())) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(obj);
                        if (v instanceof Collection && !((Collection<?>) v).isEmpty()) {
                            return ((Collection<?>) v).size();
                        }
                    } catch (Throwable ignored) { }
                }
            }
        }
        return 1;
    }

    /** Depth-capped reflective extractor for filenames/URIs inside Zalo send payload wrappers (unit-tested). */
    public static String extractFirstStringFromObject(Object obj) {
        return extractFirstStringFromObject(obj, 0);
    }

    private static String extractFirstStringFromObject(Object obj, int depth) {
        if (obj == null || depth > 3) return "";
        if (obj instanceof String) return (String) obj;
        if (obj instanceof File) return ((File) obj).getName();
        if (obj instanceof android.net.Uri) {
            android.net.Uri u = (android.net.Uri) obj;
            String last = u.getLastPathSegment();
            return (last != null && !last.isEmpty()) ? last : u.toString();
        }
        if (obj instanceof Collection) {
            for (Object item : (Collection<?>) obj) {
                String s = extractFirstStringFromObject(item, depth + 1);
                if (!s.isEmpty()) return s;
            }
            return "";
        }
        for (Class<?> c = obj.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                Class<?> ft = f.getType();
                if (ft == String.class) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(obj);
                        if (v instanceof String) {
                            String s = ((String) v).trim();
                            if (!s.isEmpty() && (s.contains("/") || s.contains("."))) return s;
                        }
                    } catch (Throwable ignored) { }
                } else if (android.net.Uri.class.isAssignableFrom(ft) || File.class.isAssignableFrom(ft)
                        || Collection.class.isAssignableFrom(ft)) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(obj);
                        String s = extractFirstStringFromObject(v, depth + 1);
                        if (!s.isEmpty()) return s;
                    } catch (Throwable ignored) { }
                }
            }
        }
        return "";
    }

    private static String extractComposerText(Object presenter) {
        try {
            Field viewField = findField(presenter.getClass(), bakedViewFieldName());
            if (viewField == null) return null;
            Object view = viewField.get(presenter);
            if (view == null) return null;
            Method m = findNoArgMethod(view.getClass(), bakedComposerTextMethod());
            if (m == null) return null;
            Object txt = m.invoke(view);
            return txt instanceof String ? (String) txt : null;
        } catch (Throwable ignored) { }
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

    public static void registerConversationMenu() {
        ConversationMenuRegistry.register(new ConversationMenuRegistry.Contributor() {
            @Override
            public void appendItems(List<Object> items, Object menuView, Context context, String convId, Object row) {
                try {
                    boolean vi = ZaloEnv.isVietnamese(Patch.CONFIRM_SEND_GUARD, context);
                    boolean guarded = isChatGuarded(context, convId);
                    Drawable icon = ZaloUi.zdsIcon(context, "shield", ZaloUi.isDarkMode(context, null));
                    String title = guarded
                        ? (vi ? "Tắt chốt chống gửi nhầm" : "Disable send confirmation guard")
                        : (vi ? "Bật chốt chống gửi nhầm" : "Protect against accidental send");
                    items.add(ConversationMenuRegistry.createItem(menuView, MENU_ITEM_ID, icon, title));
                } catch (Exception failure) {
                    ZaxorLog.swallowedOnce(Patch.CONFIRM_SEND_GUARD, TAG, "append conv menu failed", failure);
                }
            }

            @Override
            public boolean handleClick(int itemId, Object menuView, Context context, String convId, Object row) {
                if (itemId != MENU_ITEM_ID) return false;
                if (context != null) {
                    boolean added = toggleChatGuarded(context, convId);
                    boolean vi = ZaloEnv.isVietnamese(Patch.CONFIRM_SEND_GUARD, context);
                    Toast.makeText(context,
                        added
                            ? (vi ? "Đã bật chốt chống gửi nhầm (tin nhắn + ảnh/tệp/thoại)" : "Accidental send guard enabled (text + media/file/voice)")
                            : (vi ? "Đã tắt chốt chống gửi nhầm" : "Accidental send guard disabled"),
                        Toast.LENGTH_SHORT).show();
                }
                return true;
            }
        });
    }

    public static void registerChatInfoRows() {
        ChatInfoRows.register(new ChatInfoRows.Feature() {
            @Override public Patch patch() { return Patch.CONFIRM_SEND_GUARD; }
            @Override public int[] ids() { return new int[] { CHAT_INFO_ROW_ID }; }

            @Override
            public void addRows(ChatInfoRows.Chat chat, List<ChatInfoRows.Row> rows) {
                Context context = ZaloEnv.appContext(Patch.CONFIRM_SEND_GUARD);
                if (context == null) return;
                boolean vi = ZaloEnv.isVietnamese(Patch.CONFIRM_SEND_GUARD, context);
                boolean guarded = isChatGuarded(context, chat.uid);
                String pkg = context.getPackageName();
                int icon = MessageMenuRegistry.resolveDrawableId(context, "zds_ic_shield_line_24", "zds_ic_lock_line_24");
                int tint = icon == 0 ? 0 : context.getResources().getIdentifier("TextColor2", "attr", pkg);
                rows.add(new ChatInfoRows.Row(CHAT_INFO_ROW_ID, icon, tint,
                    vi ? "Chốt chống gửi nhầm (Aurora)" : "Confirm before send (Aurora)",
                    vi ? "Hỏi xác nhận trước khi gửi tin nhắn, ảnh, tệp hoặc ghi âm"
                        : "Ask confirmation before sending text, photos, files, or voice notes",
                    guarded));
            }

            @Override
            public boolean onClick(int id, ChatInfoRows.Chat chat) {
                Context context = ZaloEnv.appContext(Patch.CONFIRM_SEND_GUARD);
                if (context != null) toggleChatGuarded(context, chat.uid);
                return true;
            }
        });
    }
}

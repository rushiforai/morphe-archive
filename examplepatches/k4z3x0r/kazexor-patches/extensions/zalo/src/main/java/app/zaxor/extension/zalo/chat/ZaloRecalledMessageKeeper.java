/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches (RecalledMessages.java, GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * Attribution updated 2026-12-20.
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ZaloRecalledMessageKeeper.java
// Java / Android API 26+ / incoming recalled-message keeper & 120Hz chat badge renderer

package app.zaxor.extension.zalo.chat;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.util.Base64;
import android.view.View;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Opt-in runtime engine that preserves incoming recalled messages on-device, records snapshots
 * into {@link ZaloRecalledVaultStore}, and renders a 120Hz zero-allocation highlighted capsule
 * badge inside Zalo chat bubbles and non-ChatRow timestamp surfaces.
 */
public final class ZaloRecalledMessageKeeper {
    private ZaloRecalledMessageKeeper() { }

    private static final String TAG = "ZaloRecalledKeeper";
    static final String BADGE_SEPARATOR = "  \u00b7  ";
    private static final String LABEL_SEPARATOR = " - ";
    private static final int MAX_RECALLED_KEYS = 2000;

    private static final Object RECALL_LOCK = new Object();
    private static final WeakHashMap<View, Boolean> TRACKED_ROWS = new WeakHashMap<>();
    private static final WeakHashMap<View, String> LABELED_ROWS = new WeakHashMap<>();

    /** Pre-allocated UI-thread drawing objects to prevent GC pressure during 120Hz chat scrolling. */
    private static final Paint BADGE_FILL_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint BADGE_STROKE_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint BADGE_TEXT_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF BADGE_RECT = new RectF();

    static {
        BADGE_FILL_PAINT.setStyle(Paint.Style.FILL);
        BADGE_STROKE_PAINT.setStyle(Paint.Style.STROKE);
    }

    private static final ThreadLocal<View> ACTIVE_TIME_ROW = new ThreadLocal<>();
    private static View activeFooterRow;

    private static String loadedAccountKey;
    private static Set<String> recalledKeys = new HashSet<>();
    private static volatile Context cachedLabelContext;

    /** Baked by {@code RecalledMessageVaultPatch}: sender UID String field on message entity. */
    private static String bakedSenderField() { return ""; }

    /** Baked by {@code RecalledMessageVaultPatch}: {@code MessageId} field on message entity. */
    private static String bakedMsgIdField() { return ""; }

    /** Baked by {@code RecalledMessageVaultPatch}: delete-control payload field on message entity. */
    private static String bakedPayloadField() { return ""; }

    /** Baked by {@code RecalledMessageVaultPatch}: targets Collection field on control payload. */
    private static String bakedBatchTargetsField() { return ""; }

    /** Baked by {@code RecalledMessageVaultPatch}: {@code MessageId} field on control event item. */
    private static String bakedControlEventMsgIdField() { return ""; }

    /** Baked by {@code RecalledMessageVaultPatch}: style-binding field on {@code ChatRow}. */
    private static String bakedChatRowStyleField() { return ""; }

    /** Baked by {@code RecalledMessageVaultPatch}: rebind method name on {@code ChatRow}. */
    private static String bakedChatRowBindMethod() { return ""; }

    /** Owner-authorized default-ON live-toggleable anti-recall keeper & local vault (honors Master Pause). */
    public static final boolean DEFAULT_ENABLED = true;
    public static final boolean DEFAULT_BADGE_ENABLED = true;
    public static final boolean DEFAULT_VAULT_LOG_ENABLED = true;
    public static final boolean DEFAULT_MEDIA_ARCHIVE_ENABLED = true;
    public static final boolean DEFAULT_KEEP_OWN_ENABLED = false;

    public static boolean isEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.RECALLED_MESSAGE_VAULT, DEFAULT_ENABLED);
    }

    /** Child toggle: whether to draw the crimson 'Đã thu hồi' / 'Recalled' capsule badge in chat. */
    public static boolean isBadgeEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.RECALLED_MESSAGE_BADGE, DEFAULT_BADGE_ENABLED);
    }

    /** Child toggle: whether to record recalled message snapshots into the local searchable vault. */
    public static boolean isVaultLoggingEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.RECALLED_MESSAGE_VAULT_LOG, DEFAULT_VAULT_LOG_ENABLED);
    }

    /** Child toggle: whether to preserve local copies of recalled photos, voice notes, stickers & files. */
    public static boolean isMediaArchiveEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.RECALLED_MEDIA_ARCHIVE, DEFAULT_MEDIA_ARCHIVE_ENABLED);
    }

    /** Opt-in child toggle: also keep & archive messages recalled by the signed-in account itself. */
    public static boolean isKeepOwnEnabled(Context context) {
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.RECALLED_KEEP_OWN, DEFAULT_KEEP_OWN_ENABLED);
    }

    /**
     * Pure decision helper for unit tests and single recall/delete-control interception:
     * preserves incoming messages from another user by default (preserves own recalls only when
     * {@code keepOwn} is explicitly enabled).
     */
    public static boolean shouldKeepIncoming(boolean enabled, String senderId, String currentAccount) {
        return shouldKeepIncoming(enabled, false, senderId, currentAccount);
    }

    /** Pure decision helper supporting optional self-recall retention ({@code keepOwn}). */
    public static boolean shouldKeepIncoming(boolean enabled, boolean keepOwn, String senderId, String currentAccount) {
        if (!enabled || currentAccount == null || currentAccount.isEmpty()) return false;
        if (senderId == null || senderId.isEmpty() || "0".equals(senderId)) return false;
        return keepOwn || !currentAccount.equals(senderId);
    }

    /**
     * Pure decision helper for unit tests and deferred batch delete interception:
     * intercepts only when {@code deferred == true}, feature is enabled, and sender matches policy.
     */
    public static boolean shouldInterceptDeferredBatch(
            boolean deferred, boolean keepEnabled, String senderId, String currentAccount) {
        return shouldInterceptDeferredBatch(deferred, keepEnabled, false, senderId, currentAccount);
    }

    public static boolean shouldInterceptDeferredBatch(
            boolean deferred, boolean keepEnabled, boolean keepOwn, String senderId, String currentAccount) {
        return deferred && shouldKeepIncoming(keepEnabled, keepOwn, senderId, currentAccount);
    }

    /** Hooked at entry of Zalo's incoming undo (eventType=0) and delete-control (eventType=1) handlers. */
    public static boolean shouldKeepIncomingRecall(String senderId, int eventType) {
        Context context = ZaloEnv.appContext(Patch.RECALLED_MESSAGE_VAULT);
        boolean enabled = isEnabled(context);
        boolean keepOwn = isKeepOwnEnabled(context);
        String account = ZaloEnv.currentAccount(Patch.RECALLED_MESSAGE_VAULT);
        boolean keep = shouldKeepIncoming(enabled, keepOwn, senderId, account);
        if (keep) {
            ZaxorLog.i(Patch.RECALLED_MESSAGE_VAULT, TAG,
                "keeping recall event=" + eventName(eventType) + " own=" + keepOwn);
        }
        return keep;
    }

    /**
     * Hooked at entry of Zalo's delete-control batch handler ({@code SpecialMessageProcessor.b(msg, deferred)})
     * after socket auth/ACK/parsing. Intercepts BOTH deferred and immediate delete-for-everyone batches so
     * neither deferred queues nor unhooked sub-handlers ({@code Lprr;.c}) can wipe kept incoming messages.
     */
    public static boolean interceptDeferredDeleteBatch(Object processor, Object message, boolean deferred) {
        try {
            if (message == null) return false;
            Context context = ZaloEnv.appContext(Patch.RECALLED_MESSAGE_VAULT);
            boolean enabled = isEnabled(context);
            if (!enabled) return false;
            boolean keepOwn = isKeepOwnEnabled(context);

            String senderField = bakedSenderField();
            String sender = readStringField(message, senderField.isEmpty() ? "c" : senderField);
            String account = ZaloEnv.currentAccount(Patch.RECALLED_MESSAGE_VAULT);
            if (!shouldKeepIncoming(true, keepOwn, sender, account)) return false;

            Collection<?> targets = extractBatchTargets(message);
            String eventMsgIdField = bakedControlEventMsgIdField();
            int marked = 0;
            if (targets != null) {
                for (Object item : targets) {
                    if (item == null) continue;
                    Object msgId = readObjectField(item, eventMsgIdField.isEmpty() ? "b" : eventMsgIdField);
                    if (msgId != null) {
                        markIncomingRecall(processor, msgId, message, deferred ? 2 : 1);
                        marked++;
                    }
                }
            }
            ZaxorLog.i(Patch.RECALLED_MESSAGE_VAULT, TAG,
                "intercepted delete batch deferred=" + deferred + " targets=" + marked);
            return true;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.RECALLED_MESSAGE_VAULT, TAG, "interceptDeferredDeleteBatch failed", failure);
            return false;
        }
    }

    /** Records the recalled message into both the hashed ID set (for chat badges) and local Vault. */
    public static void markIncomingRecall(Object processor, Object messageId, Object eventMessage, int eventType) {
        Context context = ZaloEnv.appContext(Patch.RECALLED_MESSAGE_VAULT);
        if (context != null && isVaultLoggingEnabled(context)) {
            ZaloRecalledVaultStore.recordFromProcessor(processor, messageId, eventMessage, eventType);
        }
        markIncomingRecall(messageId);
    }

    public static void markIncomingRecall(Object messageId) {
        Context context = ZaloEnv.appContext(Patch.RECALLED_MESSAGE_VAULT);
        if (context == null || messageId == null) return;
        Set<String> keys = recallKeys(messageId);
        if (keys.isEmpty()) return;

        ArrayList<View> visibleRows;
        synchronized (RECALL_LOCK) {
            String accountKey = ensureAccountLoadedLocked(context);
            if (accountKey == null) return;
            if (!recalledKeys.addAll(keys)) return;
            enforceKeyCapLocked();
            ZaxorPrefs.of(context).edit()
                .putStringSet(accountKey, new HashSet<>(recalledKeys))
                .apply();
            visibleRows = new ArrayList<>(TRACKED_ROWS.keySet());
        }
        for (View row : visibleRows) {
            if (row != null) {
                row.post(() -> {
                    refreshRecallRow(row);
                    if (isRowOf(row, keys)) InstantDeleteEffect.dustRecalledRow(row);
                });
            }
        }
    }

    public static boolean isIncomingRecall(Object message) {
        Context context = ZaloEnv.appContext(Patch.RECALLED_MESSAGE_VAULT);
        if (context == null || message == null) return false;
        if (!isBadgeEnabled(context)) return false;
        try {
            String fieldName = bakedMsgIdField();
            Object msgId = readObjectField(message, fieldName.isEmpty() ? "b" : fieldName);
            if (msgId == null) return false;
            Set<String> keys = recallKeys(msgId);
            if (keys.isEmpty()) return false;
            synchronized (RECALL_LOCK) {
                if (ensureAccountLoadedLocked(context) == null) return false;
                for (String key : keys) {
                    if (recalledKeys.contains(key)) return true;
                }
                return false;
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.RECALLED_MESSAGE_VAULT, TAG, "isIncomingRecall failed", failure);
            return false;
        }
    }

    public static boolean hasRecallLabel(Object row) {
        if (row == null) return false;
        try {
            Method getMessage = ZaloReflectCache.findPublicMethod(row.getClass(), "getMessage");
            if (getMessage == null) return false;
            return isIncomingRecall(getMessage.invoke(row));
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.RECALLED_MESSAGE_VAULT, TAG, "hasRecallLabel failed", failure);
            return false;
        }
    }

    /** Captures the active {@code ChatRow} right before {@link #formatActiveRecallTime(String)}. */
    public static void beginTimeFormat(View row) {
        ACTIVE_TIME_ROW.set(row);
    }

    /** Formats the timestamp string for the active {@code ChatRow}, caching recalled rows for Canvas draw. */
    public static String formatActiveRecallTime(String original) {
        View row = ACTIVE_TIME_ROW.get();
        ACTIVE_TIME_ROW.remove();
        return formatRecallTime(row, original);
    }

    public static String formatRecallTime(View row, String original) {
        if (row == null || !hasRecallLabel(row)) {
            if (row != null) {
                synchronized (RECALL_LOCK) {
                    LABELED_ROWS.remove(row);
                }
            }
            return original;
        }
        String label = recalledLabel(row.getContext());
        String formatted = formatFooterString(original, label);
        synchronized (RECALL_LOCK) {
            LABELED_ROWS.put(row, formatted);
        }
        return formatted;
    }

    /** Formats the measured footer text so Zalo allocates exact horizontal width for the capsule badge. */
    public static String formatFooterString(String original, String label) {
        if (label == null || label.isEmpty()) return original == null ? "" : original;
        if (original == null || original.isEmpty()) return " " + label + " ";
        return original + BADGE_SEPARATOR + label + " ";
    }

    /** Splits a formatted footer into {@code [timePrefix, badgeLabel]}, or {@code null} if not recalled. */
    public static String[] splitFooter(String text, String label) {
        if (text == null || label == null || label.isEmpty()) return null;
        String trimmed = text.trim();
        if (trimmed.equals(label)) return new String[] { "", label };
        String marker = BADGE_SEPARATOR + label;
        int idx = text.lastIndexOf(marker);
        if (idx >= 0) {
            return new String[] { text.substring(0, idx), label };
        }
        String legacyMarker = LABEL_SEPARATOR + label;
        int legacyIdx = text.lastIndexOf(legacyMarker);
        if (legacyIdx >= 0) {
            return new String[] { text.substring(0, legacyIdx), label };
        }
        return null;
    }

    /** Hooked at index 0 of ChatRow's footer draw method; zero scratch registers touched. */
    public static void beginFooterDraw(View row) {
        activeFooterRow = row;
    }

    /** Hooked before every RETURN_VOID of ChatRow's footer draw method to release the UI ref immediately. */
    public static void endFooterDraw() {
        activeFooterRow = null;
    }

    /** In-place replacement for Canvas.drawText on standard chat bubbles (branch 0). */
    public static void drawBubbleFooterText(Canvas canvas, String text, float x, float y, Paint paint) {
        drawFooterTextInternal(canvas, text, x, y, paint, false);
    }

    /** In-place replacement for Canvas.drawText on dark translucent media pills (branch 1). */
    public static void drawMediaPillFooterText(Canvas canvas, String text, float x, float y, Paint paint) {
        drawFooterTextInternal(canvas, text, x, y, paint, true);
    }

    private static void drawFooterTextInternal(
            Canvas canvas, String text, float x, float y, Paint paint, boolean onPill) {
        if (canvas == null || paint == null || text == null || text.isEmpty()) return;
        View row = activeFooterRow;
        if (row == null) {
            canvas.drawText(text, x, y, paint);
            return;
        }
        String cached;
        synchronized (RECALL_LOCK) {
            cached = LABELED_ROWS.get(row);
        }
        if (cached == null || !cached.equals(text)) {
            canvas.drawText(text, x, y, paint);
            return;
        }
        try {
            Context context = row.getContext();
            String label = recalledLabel(context);
            String[] parts = splitFooter(text, label);
            if (parts == null) {
                canvas.drawText(text, x, y, paint);
                return;
            }
            String timePrefix = parts[0];
            String badgeLabel = parts[1];
            float density = context.getResources().getDisplayMetrics().density;
            float totalAllocated = paint.measureText(text);
            float cursorX = x;
            if (!timePrefix.isEmpty()) {
                canvas.drawText(timePrefix, cursorX, y, paint);
                cursorX += paint.measureText(timePrefix);
            }

            BADGE_TEXT_PAINT.set(paint);
            BADGE_TEXT_PAINT.setFakeBoldText(true);
            BADGE_TEXT_PAINT.setTextSize(paint.getTextSize() * 0.96f);
            float badgeTextWidth = BADGE_TEXT_PAINT.measureText(badgeLabel);

            float gap = timePrefix.isEmpty() ? 0f : 4.5f * density;
            float desiredPadH = 5.0f * density;
            float available = Math.max(badgeTextWidth + 2f * density, (x + totalAllocated) - cursorX);
            float padH = Math.min(desiredPadH, Math.max(1.5f * density, (available - gap - badgeTextWidth) * 0.5f));
            if (cursorX + gap + badgeTextWidth + 2f * padH > x + totalAllocated) {
                gap = Math.max(2f * density, (x + totalAllocated) - cursorX - badgeTextWidth - 2f * padH);
            }

            float pillLeft = cursorX + gap;
            float pillRight = pillLeft + badgeTextWidth + 2f * padH;
            Paint.FontMetrics fm = BADGE_TEXT_PAINT.getFontMetrics();
            float padV = 1.6f * density;
            float pillTop = y + fm.ascent - padV;
            float pillBottom = y + fm.descent + padV * 0.75f;
            float radius = (pillBottom - pillTop) * 0.5f;
            BADGE_RECT.set(pillLeft, pillTop, pillRight, pillBottom);

            if (onPill) {
                BADGE_FILL_PAINT.setColor(0xF2D92638);
                canvas.drawRoundRect(BADGE_RECT, radius, radius, BADGE_FILL_PAINT);
                BADGE_TEXT_PAINT.setColor(Color.WHITE);
            } else {
                boolean dark = ZaloUi.isDarkMode(context, row);
                if (dark) {
                    BADGE_FILL_PAINT.setColor(0x4DFF3355);
                    BADGE_STROKE_PAINT.setColor(0xD9FF4D6A);
                    BADGE_TEXT_PAINT.setColor(0xFFFF6B81);
                } else {
                    BADGE_FILL_PAINT.setColor(0x2CE52B44);
                    BADGE_STROKE_PAINT.setColor(0xC2E52B44);
                    BADGE_TEXT_PAINT.setColor(0xFFC8102E);
                }
                canvas.drawRoundRect(BADGE_RECT, radius, radius, BADGE_FILL_PAINT);
                BADGE_STROKE_PAINT.setStrokeWidth(0.85f * density);
                canvas.drawRoundRect(BADGE_RECT, radius, radius, BADGE_STROKE_PAINT);
            }
            canvas.drawText(badgeLabel, pillLeft + padH, y, BADGE_TEXT_PAINT);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.RECALLED_MESSAGE_VAULT, TAG, "badge draw failed", failure);
            canvas.drawText(text, x, y, paint);
        }
    }

    public static void trackRecallRow(View row) {
        if (row == null) return;
        synchronized (RECALL_LOCK) {
            TRACKED_ROWS.put(row, Boolean.TRUE);
        }
    }

    /** Non-ChatRow footer labeler (ChatLeftRichMessageMC). */
    public static void setLabeledRecallTime(Object message, TextView view, CharSequence original) {
        if (view != null) {
            view.setText(isIncomingRecall(message) ? buildSpannedRecallFooter(original) : original);
        }
    }

    /** Non-ChatRow footer labeler exposing getMessage() (ChatRowWebContentPlus). */
    public static void setLabeledRecallRowTime(Object row, TextView view, CharSequence original) {
        if (view != null) {
            view.setText(hasRecallLabel(row) ? buildSpannedRecallFooter(original) : original);
        }
    }

    public static String recalledLabel(Context context) {
        return ZaloEnv.isVietnamese(Patch.RECALLED_MESSAGE_VAULT, context) ? "\u0110\u00e3 thu h\u1ed3i" : "Recalled";
    }

    private static CharSequence buildSpannedRecallFooter(CharSequence original) {
        try {
            Context context = cachedLabelContext;
            if (context == null) {
                context = ZaloEnv.appContext(Patch.RECALLED_MESSAGE_VAULT);
                cachedLabelContext = context;
            }
            if (context == null) return original;
            String label = recalledLabel(context);
            String prefix = (original == null || original.length() == 0) ? "" : original + LABEL_SEPARATOR;
            SpannableString spanned = new SpannableString(prefix + label);
            boolean dark = ZaloUi.isDarkMode(context);
            spanned.setSpan(new ForegroundColorSpan(dark ? 0xFFFF6B81 : 0xFFC8102E),
                prefix.length(), spanned.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            return spanned;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.RECALLED_MESSAGE_VAULT, TAG, "spanned footer failed", failure);
            return original;
        }
    }

    /** True when {@code row} shows one of the messages that were just recalled. */
    private static boolean isRowOf(View row, Set<String> keys) {
        if (!row.isAttachedToWindow()) return false;
        try {
            Method getMessage = ZaloReflectCache.findPublicMethod(row.getClass(), "getMessage");
            Object message = getMessage == null ? null : getMessage.invoke(row);
            if (message == null) return false;
            String fieldName = bakedMsgIdField();
            Object msgId = readObjectField(message, fieldName.isEmpty() ? "b" : fieldName);
            return msgId != null && !Collections.disjoint(recallKeys(msgId), keys);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.RECALLED_MESSAGE_VAULT, TAG, "recall row match failed", failure);
            return false;
        }
    }

    private static void refreshRecallRow(View row) {
        if (!row.isAttachedToWindow() || !hasRecallLabel(row)) return;
        try {
            Class<?> base = ZaloReflectCache.findClass(row.getClass().getClassLoader(),
                "com.zing.zalo.ui.chat.chatrow.ChatRow");
            if (base == null) return;
            Method getMessage = ZaloReflectCache.findPublicMethod(base, "getMessage");
            String styleFieldName = bakedChatRowStyleField();
            Field styleField = ZaloReflectCache.findField(base, styleFieldName.isEmpty() ? "j" : styleFieldName);
            if (getMessage == null || styleField == null) return;
            Object message = getMessage.invoke(row);
            Object style = styleField.get(row);
            if (message == null || style == null) return;
            String bindName = bakedChatRowBindMethod();
            if (!bindName.isEmpty()) {
                Method bind = ZaloReflectCache.findMethod(base, bindName, message.getClass(), style.getClass());
                if (bind != null) {
                    bind.invoke(row, message, style);
                }
            }
            row.requestLayout();
            row.invalidate();
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.RECALLED_MESSAGE_VAULT, TAG, "row refresh failed", failure);
        }
    }

    private static Collection<?> extractBatchTargets(Object message) {
        String payloadField = bakedPayloadField();
        String listField = bakedBatchTargetsField();
        Object payload = readObjectField(message, payloadField.isEmpty() ? "I1" : payloadField);
        if (payload == null) return null;
        Object list = readObjectField(payload, listField.isEmpty() ? "e" : listField);
        return list instanceof Collection ? (Collection<?>) list : null;
    }

    private static Set<String> recallKeys(Object messageId) {
        Set<String> keys = new HashSet<>();
        if (messageId == null) return keys;
        try {
            String clientId = readStringField(messageId, "a");
            String globalId = readStringField(messageId, "b");
            String ownerId = readStringField(messageId, "c");
            if (ownerId.isEmpty()) return keys;
            if (!clientId.isEmpty() && !"0".equals(clientId)) {
                keys.add(sha256Key(ownerId + "|client|" + clientId));
            }
            if (!globalId.isEmpty() && !"0".equals(globalId)) {
                keys.add(sha256Key(ownerId + "|global|" + globalId));
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.RECALLED_MESSAGE_VAULT, TAG, "recallKeys failed", failure);
        }
        return keys;
    }

    private static String ensureAccountLoadedLocked(Context context) {
        String account = ZaloEnv.currentAccount(Patch.RECALLED_MESSAGE_VAULT);
        if (account == null || account.isEmpty()) return null;
        String key = "recalled_ids_" + sha256Key(account);
        if (!key.equals(loadedAccountKey)) {
            recalledKeys = new HashSet<>(ZaxorPrefs.of(context)
                .getStringSet(key, Collections.emptySet()));
            loadedAccountKey = key;
        }
        return key;
    }

    private static void enforceKeyCapLocked() {
        if (recalledKeys.size() <= MAX_RECALLED_KEYS) return;
        Iterator<String> it = recalledKeys.iterator();
        int excess = recalledKeys.size() - MAX_RECALLED_KEYS;
        while (excess > 0 && it.hasNext()) {
            it.next();
            it.remove();
            excess--;
        }
    }

    private static String sha256Key(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(value.getBytes(StandardCharsets.UTF_8));
            return Base64.encodeToString(digest, Base64.NO_WRAP | Base64.URL_SAFE | Base64.NO_PADDING);
        } catch (NoSuchAlgorithmException failure) {
            throw new IllegalStateException(failure);
        }
    }

    private static Object readObjectField(Object target, String fieldName) {
        if (target == null || fieldName == null || fieldName.isEmpty()) return null;
        return ZaloReflectCache.readField(target, fieldName);
    }

    private static String readStringField(Object target, String fieldName) {
        Object val = readObjectField(target, fieldName);
        return val instanceof String ? (String) val : "";
    }

    private static String eventName(int eventType) {
        if (eventType == 0) return "undo";
        if (eventType == 1) return "delete-control";
        if (eventType == 2) return "deferred-batch";
        return String.valueOf(eventType);
    }
}

package app.aqua.extension.zalo.chat;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.Base64;
import android.util.Log;
import android.view.View;

import org.json.JSONArray;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

import app.aqua.extension.zalo.settings.AquaPrefs;
import app.aqua.extension.zalo.shared.ZaloEnv;

/**
 * Keeps incoming recalled messages (live and offline/deferred batches) restored in chat
 * and renders a clear recalled pill badge right next to the message timestamp.
 */
@SuppressWarnings("unused")
public final class RecalledMessages {
    private static final String TAG = "AquaRecalled";
    private static final String MESSAGE_ID_CLASS = "com.zing.zalo.data.entity.chat.message.MessageId";
    private static final char BADGE_MARKER = '\u200B';

    private RecalledMessages() { }

    private static final Object RECALL_LOCK = new Object();
    private static final WeakHashMap<View, Boolean> RECALL_ROWS = new WeakHashMap<>();

    private static String recallAccount;
    private static Set<String> recalledMessages = new HashSet<>();

    private static volatile Field cachedMessageIdField;
    private static volatile Field cachedDeleteItemIdField;

    private static final Paint BADGE_BG_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint BADGE_STROKE_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint BADGE_TEXT_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF BADGE_RECT = new RectF();

    static {
        BADGE_BG_PAINT.setStyle(Paint.Style.FILL);
        BADGE_STROKE_PAINT.setStyle(Paint.Style.STROKE);
    }

    public static boolean shouldKeepIncomingRecall(String senderId, int eventType) {
        Context context = ZaloEnv.appContext();
        boolean enabled = isRecalledMessagesKept(context);
        String account = ZaloEnv.currentAccount();
        boolean incoming = account != null && !account.isEmpty()
            && senderId != null && !senderId.isEmpty() && !account.equals(senderId);
        return enabled && incoming;
    }

    public static void traceDeleteBatch(Object message, boolean deferred) {
        // Diagnostic hook point retained for compatibility.
    }

    /**
     * Handles incoming DELETE_FOR_EVERYONE batches (both live and offline deferred sync).
     * Marks all targeted messages as recalled and blocks deletion when enabled.
     */
    public static boolean handleIncomingDeleteBatch(String senderId, List<?> items) {
        if (!shouldKeepIncomingRecall(senderId, 1)) return false;
        if (items != null) {
            for (Object item : items) {
                if (item == null) continue;
                Object targetId = readMessageIdField(item, true);
                if (targetId != null) {
                    markIncomingRecall(targetId);
                }
            }
        }
        return true;
    }

    private static Object readMessageIdField(Object owner, boolean deleteItem) {
        if (owner == null) return null;
        try {
            Field field = deleteItem ? cachedDeleteItemIdField : cachedMessageIdField;
            if (field != null && field.getDeclaringClass().isInstance(owner)) {
                return field.get(owner);
            }
            for (Field candidate : owner.getClass().getFields()) {
                if (MESSAGE_ID_CLASS.equals(candidate.getType().getName())) {
                    if (deleteItem) {
                        cachedDeleteItemIdField = candidate;
                    } else {
                        cachedMessageIdField = candidate;
                    }
                    return candidate.get(owner);
                }
            }
            Field fallback = owner.getClass().getField("b");
            return fallback.get(owner);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "MessageId lookup failed", failure);
            return null;
        }
    }

    private static String recallDigest(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return Base64.encodeToString(digest, Base64.NO_WRAP | Base64.URL_SAFE);
        } catch (NoSuchAlgorithmException failure) {
            throw new IllegalStateException(failure);
        }
    }

    private static Set<String> recallKeys(Object messageId) {
        Set<String> keys = new HashSet<>();
        if (messageId == null) return keys;
        try {
            String clientId = (String) messageId.getClass().getField("a").get(messageId);
            String globalId = (String) messageId.getClass().getField("b").get(messageId);
            String ownerId = (String) messageId.getClass().getField("c").get(messageId);
            if (ownerId == null || ownerId.isEmpty()) return keys;
            if (clientId != null && !clientId.isEmpty() && !"0".equals(clientId)) {
                keys.add(recallDigest(new JSONArray().put(ownerId).put("client").put(clientId).toString()));
            }
            if (globalId != null && !globalId.isEmpty() && !"0".equals(globalId)) {
                keys.add(recallDigest(new JSONArray().put(ownerId).put("global").put(globalId).toString()));
            }
            return keys;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Recall keys unavailable", failure);
            return keys;
        }
    }

    private static String loadRecallAccount(Context context) {
        String account = ZaloEnv.currentAccount();
        if (account == null || account.isEmpty()) return null;
        String key = "recalled_ids_" + recallDigest(account);
        if (!key.equals(recallAccount)) {
            recalledMessages = new HashSet<>(AquaPrefs.of(context)
                .getStringSet(key, Collections.emptySet()));
            recallAccount = key;
        }
        return key;
    }

    public static void markIncomingRecall(Object messageId) {
        Context context = ZaloEnv.appContext();
        if (messageId == null || context == null) return;
        Set<String> keys = recallKeys(messageId);
        if (keys.isEmpty()) return;
        ArrayList<View> rows;
        synchronized (RECALL_LOCK) {
            String accountKey = loadRecallAccount(context);
            if (accountKey == null) return;
            if (!recalledMessages.addAll(keys)) return;
            AquaPrefs.of(context).edit()
                .putStringSet(accountKey, new HashSet<>(recalledMessages)).apply();
            rows = new ArrayList<>(RECALL_ROWS.keySet());
        }
        for (View row : rows) {
            row.post(() -> refreshRecallRow(row));
        }
    }

    public static boolean isIncomingRecall(Object message) {
        Context context = ZaloEnv.appContext();
        if (context == null || message == null) return false;
        Object messageId = readMessageIdField(message, false);
        if (messageId == null) return false;
        Set<String> keys = recallKeys(messageId);
        synchronized (RECALL_LOCK) {
            if (keys.isEmpty() || loadRecallAccount(context) == null) return false;
            for (String key : keys) {
                if (recalledMessages.contains(key)) return true;
            }
            return false;
        }
    }

    public static boolean hasRecallLabel(Object row) {
        try {
            return row != null && isIncomingRecall(row.getClass().getMethod("getMessage").invoke(row));
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Recall label check failed", failure);
            return false;
        }
    }

    /**
     * Formats the footer timestamp with an invisible marker so {@code ChatRow} reserves exact
     * horizontal space for the sent time plus the recalled pill badge, and {@link #drawTimeText}
     * renders the badge cleanly right next to the timestamp.
     */
    public static String formatRecallTime(View row, String original) {
        if (!hasRecallLabel(row)) return original;
        String label = recalledLabel(row.getContext());
        if (original == null || original.isEmpty()) {
            return BADGE_MARKER + " " + label + " ";
        }
        return original + BADGE_MARKER + "  " + label + " ";
    }

    /**
     * Replaces {@code Canvas.drawText} for {@code ChatRow}'s timestamp string. Normal messages draw
     * untouched; recalled messages render their sent time followed by a tinted rounded pill badge.
     */
    public static void drawTimeText(Canvas canvas, String text, float x, float y, Paint paint) {
        if (canvas == null || text == null || paint == null) return;
        int marker = text.indexOf(BADGE_MARKER);
        if (marker < 0) {
            canvas.drawText(text, x, y, paint);
            return;
        }

        String timePart = text.substring(0, marker);
        String badgeText = text.substring(marker + 1).trim();
        if (!timePart.isEmpty()) {
            canvas.drawText(timePart, x, y, paint);
        }
        if (badgeText.isEmpty()) return;

        float timeWidth = timePart.isEmpty() ? 0f : paint.measureText(timePart);
        float spaceWidth = Math.max(paint.measureText(" "), paint.getTextSize() * 0.25f);
        float gap = timePart.isEmpty() ? 0f : spaceWidth * 1.25f;
        float padH = Math.max(spaceWidth * 0.9f, paint.getTextSize() * 0.34f);

        BADGE_TEXT_PAINT.set(paint);
        BADGE_TEXT_PAINT.setTextSize(paint.getTextSize() * 0.9f);
        BADGE_TEXT_PAINT.setFakeBoldText(true);

        int baseColor = paint.getColor();
        int red = (baseColor >> 16) & 0xFF;
        int green = (baseColor >> 8) & 0xFF;
        int blue = baseColor & 0xFF;
        int lum = (red * 299 + green * 587 + blue * 114) / 1000;

        if (lum > 235) {
            // White timestamp on dark media/photo pill overlay
            BADGE_BG_PAINT.setColor(0xE6DC2626);
            BADGE_STROKE_PAINT.setColor(0x52FFFFFF);
            BADGE_TEXT_PAINT.setColor(0xFFFFFFFF);
        } else if (lum > 155) {
            // Dark mode chat bubble
            BADGE_BG_PAINT.setColor(0x3DFF5A5F);
            BADGE_STROKE_PAINT.setColor(0x70FF7A7E);
            BADGE_TEXT_PAINT.setColor(0xFFFF8084);
        } else {
            // Light mode chat bubble
            BADGE_BG_PAINT.setColor(0x20E53935);
            BADGE_STROKE_PAINT.setColor(0x52E53935);
            BADGE_TEXT_PAINT.setColor(0xFFD32F2F);
        }

        Paint.FontMetrics baseFm = paint.getFontMetrics();
        Paint.FontMetrics badgeFm = BADGE_TEXT_PAINT.getFontMetrics();
        float badgeTextWidth = BADGE_TEXT_PAINT.measureText(badgeText);
        float padV = Math.max(1f, paint.getTextSize() * 0.08f);

        float pillLeft = x + timeWidth + gap;
        float pillRight = pillLeft + badgeTextWidth + padH * 2f;
        float pillTop = y + baseFm.ascent - padV;
        float pillBottom = y + baseFm.descent + padV;
        float radius = (pillBottom - pillTop) * 0.5f;

        BADGE_RECT.set(pillLeft, pillTop, pillRight, pillBottom);
        canvas.drawRoundRect(BADGE_RECT, radius, radius, BADGE_BG_PAINT);

        BADGE_STROKE_PAINT.setStrokeWidth(Math.max(1f, paint.getTextSize() * 0.055f));
        canvas.drawRoundRect(BADGE_RECT, radius, radius, BADGE_STROKE_PAINT);

        float pillCenterY = (pillTop + pillBottom) * 0.5f;
        float textBaseline = pillCenterY - (badgeFm.ascent + badgeFm.descent) * 0.5f;
        canvas.drawText(badgeText, pillLeft + padH, textBaseline, BADGE_TEXT_PAINT);
    }

    public static void trackRecallRow(View row) {
        if (row == null) return;
        synchronized (RECALL_LOCK) {
            RECALL_ROWS.put(row, Boolean.TRUE);
        }
    }

    private static void refreshRecallRow(View row) {
        if (!row.isAttachedToWindow() || !hasRecallLabel(row)) return;
        try {
            Class<?> base = Class.forName("com.zing.zalo.ui.chat.chatrow.ChatRow");
            Object message = base.getMethod("getMessage").invoke(row);
            Object binding = base.getField("j").get(row);
            if (message == null || binding == null) return;
            Method bind = null;
            for (Method candidate : base.getMethods()) {
                Class<?>[] types = candidate.getParameterTypes();
                if (candidate.getName().equals("p2") && types.length == 2
                    && types[0].isInstance(message) && types[1].isInstance(binding)) {
                    bind = candidate;
                    break;
                }
            }
            if (bind == null) throw new NoSuchMethodException("p2");
            bind.invoke(row, message, binding);
            row.requestLayout();
            row.invalidate();
        } catch (ReflectiveOperationException | RuntimeException failure) {
            Log.w(TAG, "Row refresh unavailable", failure);
        }
    }

    public static String recalledLabel(Context context) {
        return ZaloEnv.isVietnamese(context) ? "Đã thu hồi" : "Recalled";
    }

    public static boolean isRecalledMessagesKept(Context context) {
        return AquaPrefs.bool(context, AquaPrefs.KEEP_RECALLED_MESSAGES, AquaPrefs.DEFAULT_KEEP_RECALLED_MESSAGES);
    }
}

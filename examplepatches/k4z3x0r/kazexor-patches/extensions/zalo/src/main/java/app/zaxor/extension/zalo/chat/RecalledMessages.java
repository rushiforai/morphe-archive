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
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.WeakHashMap;

import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.ui.ZaloUi;

/** Keeps incoming recalled messages visible and draws a vivid highlighted badge in the chat footer. */
public final class RecalledMessages {
    private RecalledMessages() { }

    static final String BADGE_SEPARATOR = "  ·  ";

    private static final Object RECALL_LOCK = new Object();

    private static final WeakHashMap<View, Boolean> RECALL_ROWS = new WeakHashMap<>();

    /** Fast UI-thread cache mapping ChatRow instances currently displaying a recalled footer to their formatted text. */
    private static final WeakHashMap<View, String> LABELED_ROWS = new WeakHashMap<>();

    /** Pre-allocated UI-thread drawing objects to avoid allocations during 120Hz scrolling. */
    private static final Paint BADGE_FILL_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint BADGE_STROKE_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Paint BADGE_TEXT_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final RectF BADGE_RECT = new RectF();

    private static View pendingDrawRow;
    private static boolean pendingDrawOnPill;

    static {
        BADGE_FILL_PAINT.setStyle(Paint.Style.FILL);
        BADGE_STROKE_PAINT.setStyle(Paint.Style.STROKE);
    }

    private static final int MAX_RECALLED_KEYS = 2000;

    private static String recallAccount;

    private static Set<String> recalledMessages = new HashSet<>();

    public static boolean shouldKeepIncomingRecall(String senderId, int eventType) {
        Context context = ZaloEnv.appContext(Patch.KEEP_RECALLED_MESSAGES);
        boolean enabled = isRecalledMessagesKept(context);
        String account = ZaloEnv.currentAccount(Patch.KEEP_RECALLED_MESSAGES);
        boolean incoming = account != null && !account.isEmpty()
            && senderId != null && !senderId.isEmpty() && !account.equals(senderId);
        boolean keep = enabled && incoming;
        String reason = keep ? "keep"
            : context == null ? "no-app-context"
            : !enabled ? "setting-off"
            : account == null || account.isEmpty() ? "no-current-account"
            : senderId == null || senderId.isEmpty() ? "no-sender"
            : "own-message";
        ZaxorLog.i(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "event=" + eventName(eventType) + " enabled=" + enabled
            + " incoming=" + incoming + " kept=" + keep + " reason=" + reason);
        return keep;
    }

    private static String eventName(int eventType) {
        return eventType == 0 ? "undo" : eventType == 1 ? "delete-control" : String.valueOf(eventType);
    }

    /**
     * Pure decision helper for unit tests and deferred batch delete interception:
     * only intercepts when {@code deferred=true}, the user enabled Keep Recalled Messages,
     * and the delete-control sender is another user (never our own account).
     */
    public static boolean shouldInterceptDeferredBatch(
            boolean deferred, boolean keepEnabled, String senderId, String currentAccount) {
        return deferred && keepEnabled
            && senderId != null && !senderId.isEmpty() && !"0".equals(senderId)
            && currentAccount != null && !currentAccount.isEmpty()
            && !currentAccount.equals(senderId);
    }

    /**
     * Hooked at entry of {@code SpecialMessageProcessor.b(Lh04;, Z)V} (after Zalo has already
     * authenticated, ACKed, and parsed the server delete-control event).
     * For {@code deferred=true} incoming batches, records every {@code Lkh7.b} target into
     * {@link RecallHistory} and our local recall store and returns {@code true} so the batch is
     * NOT queued for deferred deletion. Non-deferred batches fall through to the existing per-target
     * {@code d()} hook.
     */
    public static boolean interceptDeferredDeleteBatch(Object processor, Object message, boolean deferred) {
        try {
            if (message == null) return false;
            String sender = null;
            java.util.Collection<?> targets = null;
            try {
                Object rawSender = message.getClass().getField("c").get(message);
                if (rawSender instanceof String) sender = (String) rawSender;
                Object payload = message.getClass().getField("I1").get(message);
                if (payload != null) {
                    Object list = payload.getClass().getField("e").get(payload);
                    if (list instanceof java.util.Collection) targets = (java.util.Collection<?>) list;
                }
            } catch (ReflectiveOperationException | RuntimeException failure) {
                ZaxorLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages",
                    "delete batch fields unavailable", failure);
            }
            Context context = ZaloEnv.appContext(Patch.KEEP_RECALLED_MESSAGES);
            boolean keepEnabled = isRecalledMessagesKept(context);
            String account = ZaloEnv.currentAccount(Patch.KEEP_RECALLED_MESSAGES);
            boolean intercept = shouldInterceptDeferredBatch(deferred, keepEnabled, sender, account);
            int targetCount = targets == null ? -1 : targets.size();
            ZaxorLog.i(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages",
                "delete-control batch deferred=" + deferred + " intercept=" + intercept + " targets=" + targetCount);
            if (!intercept) return false;
            if (targets != null) {
                for (Object item : targets) {
                    if (item == null) continue;
                    try {
                        Object msgId = item.getClass().getField("b").get(item);
                        if (msgId != null) {
                            markIncomingRecall(processor, msgId, message, 1);
                        }
                    } catch (ReflectiveOperationException | RuntimeException failure) {
                        ZaxorLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages",
                            "batch target mark failed", failure);
                    }
                }
            }
            return true;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages",
                "interceptDeferredDeleteBatch failed", failure);
            return false;
        }
    }

    /** Caps stored recall keys to bound SharedPreferences memory & disk footprint. */
    private static void enforceRecallCapLocked() {
        if (recalledMessages.size() <= MAX_RECALLED_KEYS) return;
        java.util.Iterator<String> it = recalledMessages.iterator();
        int excess = recalledMessages.size() - MAX_RECALLED_KEYS;
        while (excess > 0 && it.hasNext()) {
            it.next();
            it.remove();
            excess--;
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
                keys.add(recallDigest(new org.json.JSONArray().put(ownerId).put("client").put(clientId).toString()));
            }
            if (globalId != null && !globalId.isEmpty() && !"0".equals(globalId)) {
                keys.add(recallDigest(new org.json.JSONArray().put(ownerId).put("global").put(globalId).toString()));
            }
            return keys;
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "recall keys unavailable", failure);
            return keys;
        }
    }

    private static String loadRecallAccount(Context context) {
        String account = ZaloEnv.currentAccount(Patch.KEEP_RECALLED_MESSAGES);
        if (account == null || account.isEmpty()) return null;
        String key = "recalled_ids_" + recallDigest(account);
        if (!key.equals(recallAccount)) {
            recalledMessages = new HashSet<>(ZaxorPrefs.of(context)
                .getStringSet(key, java.util.Collections.emptySet()));
            recallAccount = key;
        }
        return key;
    }

    public static void markIncomingRecall(Object processor, Object messageId, Object eventMessage, int eventType) {
        RecallHistory.recordFromProcessor(processor, messageId, eventMessage, eventType);
        markIncomingRecall(messageId);
    }

    public static void markIncomingRecall(Object messageId) {
        Context context = ZaloEnv.appContext(Patch.KEEP_RECALLED_MESSAGES);
        if (messageId == null) {
            ZaxorLog.w(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "mark skipped: no target id");
            return;
        }
        Set<String> keys = recallKeys(messageId);
        if (context == null || keys.isEmpty()) {
            ZaxorLog.w(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "mark skipped: " + (context == null ? "no app context" : "no usable target keys"));
            return;
        }
        ArrayList<View> rows;
        int stored;
        synchronized (RECALL_LOCK) {
            String accountKey = loadRecallAccount(context);
            if (accountKey == null) {
                ZaxorLog.w(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "mark skipped: no current account");
                return;
            }
            if (!recalledMessages.addAll(keys)) {
                ZaxorLog.i(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "target already marked");
                return;
            }
            enforceRecallCapLocked();
            ZaxorPrefs.of(context).edit()
                .putStringSet(accountKey, new HashSet<>(recalledMessages)).apply();
            rows = new ArrayList<>(RECALL_ROWS.keySet());
            stored = recalledMessages.size();
        }
        for (View row : rows) {
            row.post(() -> refreshRecallRow(row));
        }
        ZaxorLog.i(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "target marked keys=" + keys.size() + " stored=" + stored
            + " visibleRows=" + rows.size());
    }

    public static boolean isIncomingRecall(Object message) {
        Context context = ZaloEnv.appContext(Patch.KEEP_RECALLED_MESSAGES);
        if (context == null || message == null) {
            ZaxorLog.d(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "lookup miss no-context-or-message");
            return false;
        }
        try {
            Set<String> keys = recallKeys(message.getClass().getField("b").get(message));
            synchronized (RECALL_LOCK) {
                boolean hit = !keys.isEmpty() && loadRecallAccount(context) != null
                    && keys.stream().anyMatch(recalledMessages::contains);
                ZaxorLog.d(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "lookup " + (hit ? "hit" : "miss"));
                return hit;
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "recall lookup reflection failed", failure);
            return false;
        }
    }

    public static boolean hasRecallLabel(Object row) {
        try {
            return row != null && isIncomingRecall(row.getClass().getMethod("getMessage").invoke(row));
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "recall label check failed", failure);
            return false;
        }
    }

    public static String formatRecallTime(View row, String original) {
        if (!hasRecallLabel(row)) {
            if (row != null) {
                synchronized (RECALL_LOCK) {
                    LABELED_ROWS.remove(row);
                }
            }
            ZaxorLog.d(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "footer miss");
            return original;
        }
        ZaxorLog.i(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "footer hit");
        String label = recalledLabel(row.getContext());
        String formatted = formatFooterString(original, label);
        synchronized (RECALL_LOCK) {
            LABELED_ROWS.put(row, formatted);
        }
        return formatted;
    }

    /** Formats the measured footer text so Zalo allocates exact horizontal space for the recalled badge. */
    static String formatFooterString(String original, String label) {
        if (original == null || original.isEmpty()) return " " + label + " ";
        return original + BADGE_SEPARATOR + label + " ";
    }

    /**
     * Splits a formatted footer string into {@code [timePrefix, badgeLabel]}, or {@code null} when
     * the string is not a recalled footer.
     */
    static String[] splitFooter(String text, String label) {
        if (text == null || label == null || label.isEmpty()) return null;
        String trimmed = text.trim();
        if (trimmed.equals(label)) return new String[] { "", label };
        String marker = BADGE_SEPARATOR + label;
        int idx = text.lastIndexOf(marker);
        if (idx >= 0) {
            return new String[] { text.substring(0, idx), label };
        }
        String legacyMarker = " - " + label;
        int legacyIdx = text.lastIndexOf(legacyMarker);
        if (legacyIdx >= 0) {
            return new String[] { text.substring(0, legacyIdx), label };
        }
        return null;
    }

    /** Records the active {@code ChatRow} and footer mode right before {@link #drawFooterText}. */
    public static void prepareFooterDraw(View row, boolean onPill) {
        pendingDrawRow = row;
        pendingDrawOnPill = onPill;
    }

    /**
     * Replaces Zalo's {@code Canvas.drawText} for the ChatRow timestamp footer. Non-recalled rows
     * delegate straight to {@code canvas.drawText}; recalled rows render the timestamp normally and
     * highlight {@code Đã thu hồi} / {@code Recalled} in a vivid bold capsule badge.
     */
    public static void drawFooterText(Canvas canvas, String text, float x, float y, Paint paint) {
        View row = pendingDrawRow;
        boolean onPill = pendingDrawOnPill;
        pendingDrawRow = null;
        if (canvas == null || paint == null || text == null || text.isEmpty()) return;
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
            float baseSize = paint.getTextSize();
            BADGE_TEXT_PAINT.setTextSize(baseSize * 0.96f);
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
                // Media footer dark translucent pill (photo/sticker/video): solid vivid crimson capsule + white bold text.
                BADGE_FILL_PAINT.setColor(0xF2D92638);
                canvas.drawRoundRect(BADGE_RECT, radius, radius, BADGE_FILL_PAINT);
                BADGE_TEXT_PAINT.setColor(Color.WHITE);
            } else {
                boolean dark = ZaloUi.isDarkMode(context, row);
                if (dark) {
                    // Dark / AMOLED bubble: glowing ruby pill + coral-red border + bright luminous rose bold text.
                    BADGE_FILL_PAINT.setColor(0x4DFF3355);
                    BADGE_STROKE_PAINT.setColor(0xD9FF4D6A);
                    BADGE_TEXT_PAINT.setColor(0xFFFF6B81);
                } else {
                    // Light bubble: crisp soft rose pill + vivid crimson border + deep crimson bold text.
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
            ZaxorLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "badge draw failed", failure);
            canvas.drawText(text, x, y, paint);
        }
    }

    public static void trackRecallRow(View row) {
        if (row == null) return;
        synchronized (RECALL_LOCK) {
            RECALL_ROWS.put(row, Boolean.TRUE);
        }
        ZaxorLog.d(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "row tracked");
    }

    private static void refreshRecallRow(View row) {
        if (!row.isAttachedToWindow() || !hasRecallLabel(row)) return;
        ZaxorLog.i(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "row refresh");
        try {
            Class<?> base = Class.forName("com.zing.zalo.ui.chat.chatrow.ChatRow");
            Object message = base.getMethod("getMessage").invoke(row);
            Object binding = base.getField("j").get(row);
            if (message == null || binding == null) return;
            java.lang.reflect.Method bind = null;
            for (java.lang.reflect.Method candidate : base.getMethods()) {
                Class<?>[] types = candidate.getParameterTypes();
                if (candidate.getName().equals("p2") && types.length == 2
                    && types[0].isInstance(message) && types[1].isInstance(binding)) {
                    bind = candidate;
                    break;
                }
            }
            if (bind == null) throw new NoSuchMethodException("p2");
            bind.invoke(row, message, binding);
            // p2 rebinds and requests layout on its own.
            row.requestLayout();
            row.invalidate();
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZaxorLog.w(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "row refresh unavailable", failure);
        }
    }

    private static final String LABEL_SEPARATOR = " - ";
    private static Context labelContext;

    public static String recalledLabel(Context context) {
        return ZaloEnv.isVietnamese(Patch.KEEP_RECALLED_MESSAGES, context) ? "Đã thu hồi" : "Recalled";
    }

    /** Footer time for non-ChatRow views (ChatLeftRichMessageMC). Appends a highlighted recall label. */
    public static CharSequence labelRecallTime(Object message, CharSequence original) {
        return isIncomingRecall(message) ? recallTimeText(original) : original;
    }

    /** Footer time for non-ChatRow views exposing getMessage() (ChatRowWebContentPlus). */
    public static CharSequence labelRecallRowTime(Object row, CharSequence original) {
        return hasRecallLabel(row) ? recallTimeText(original) : original;
    }

    /** Sets footer time on TextView directly without clobbering caller bytecode registers. */
    public static void setLabeledRecallTime(Object message, android.widget.TextView view, CharSequence original) {
        if (view != null) {
            view.setText(labelRecallTime(message, original));
        }
    }

    /** Sets row footer time on TextView directly without clobbering caller bytecode registers. */
    public static void setLabeledRecallRowTime(Object row, android.widget.TextView view, CharSequence original) {
        if (view != null) {
            view.setText(labelRecallRowTime(row, original));
        }
    }

    private static CharSequence recallTimeText(CharSequence original) {
        try {
            Context context = labelContext;
            if (context == null) context = labelContext = ZaloEnv.appContext(Patch.KEEP_RECALLED_MESSAGES);
            if (context == null) return original;
            String label = recalledLabel(context);
            String prefix = original == null || original.length() == 0 ? "" : original + LABEL_SEPARATOR;
            SpannableString text = new SpannableString(prefix + label);
            boolean dark = ZaloUi.isDarkMode(context);
            text.setSpan(new ForegroundColorSpan(dark ? 0xFFFF6B81 : 0xFFC8102E),
                prefix.length(), text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            ZaxorLog.i(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "text footer hit");
            return text;
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "text footer label failed", failure);
            return original;
        }
    }

    public static boolean isRecalledMessagesKept(Context context) {
        return ZaxorPrefs.bool(context, ZaxorPrefs.KEEP_RECALLED_MESSAGES, true);
    }
}

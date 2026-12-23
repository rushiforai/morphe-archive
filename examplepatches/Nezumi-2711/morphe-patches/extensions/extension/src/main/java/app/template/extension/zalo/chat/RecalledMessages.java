package app.template.extension.zalo.chat;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.ForegroundColorSpan;
import android.util.Base64;
import android.view.View;
import android.view.ViewGroup;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.WeakHashMap;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.settings.NezumiPrefs;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/** Keeps incoming recalled messages visible, labels them in the chat footer and fades their content. */
public final class RecalledMessages {
    private RecalledMessages() { }

    private static final Object RECALL_LOCK = new Object();

    /** Bound {@code ChatRow}s, with whether their content is drawn faded. */
    private static final WeakHashMap<View, Boolean> RECALL_ROWS = new WeakHashMap<>();

    /** Bound rows built from child views (rich message, web content), with their message. */
    private static final WeakHashMap<View, WeakReference<Object>> CONTENT_ROWS = new WeakHashMap<>();

    private static final float FADED_ALPHA = 0.5f;

    /** Canvas with an open fade layer and the save count below it. Drawing runs on the main thread only. */
    private static Canvas fadeCanvas;

    private static int fadeSaveCount;

    private static boolean fadePaused;

    private static String recallAccount;

    private static Set<String> recalledMessages = new HashSet<>();

    private static final String LABEL_VI = "Đã thu hồi";

    private static final String LABEL_EN = "Recalled";

    private static final String LABEL_SEPARATOR = " - ";

    /** Reusable copy of the footer paint for the label; footer drawing runs on the main thread only. */
    private static TextPaint labelPaint;

    private static Context labelContext;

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
        NezumiLog.i(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "event=" + eventName(eventType) + " enabled=" + enabled
            + " incoming=" + incoming + " kept=" + keep + " reason=" + reason);
        return keep;
    }

    private static String eventName(int eventType) {
        return eventType == 0 ? "undo" : eventType == 1 ? "delete-control" : String.valueOf(eventType);
    }

    /**
     * Hooked at the start of the delete-control batch handler ({@code SpecialMessageProcessor.b}).
     * With {@code deferred=true} (socket packets of some batch commands), the app queues the deletes
     * in its pending map instead of calling the per-target handler the keep patch hooks, so those
     * deletes are NOT kept. Log only; behaviour is unchanged.
     */
    public static void traceDeleteBatch(Object message, boolean deferred) {
        try {
            if (message == null) return;
            String sender = null;
            int targets = -1;
            try {
                sender = (String) message.getClass().getField("c").get(message);
                Object payload = message.getClass().getField("I1").get(message);
                if (payload != null) {
                    Object list = payload.getClass().getField("e").get(payload);
                    if (list instanceof java.util.Collection) targets = ((java.util.Collection<?>) list).size();
                }
            } catch (ReflectiveOperationException | RuntimeException failure) {
                NezumiLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "delete batch fields unavailable", failure);
            }
            String account = ZaloEnv.currentAccount(Patch.KEEP_RECALLED_MESSAGES);
            boolean incoming = account != null && !account.isEmpty()
                && sender != null && !sender.isEmpty() && !account.equals(sender);
            String line = "delete-control batch deferred=" + deferred + " incoming=" + incoming + " targets=" + targets;
            if (deferred && incoming && isRecalledMessagesKept(ZaloEnv.appContext(Patch.KEEP_RECALLED_MESSAGES))) {
                NezumiLog.w(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", line + " -> queued by app, bypasses keep");
            } else {
                NezumiLog.i(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", line);
            }
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "delete batch trace failed", failure);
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
            NezumiLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "recall keys unavailable", failure);
            return keys;
        }
    }

    private static String loadRecallAccount(Context context) {
        String account = ZaloEnv.currentAccount(Patch.KEEP_RECALLED_MESSAGES);
        if (account == null || account.isEmpty()) return null;
        String key = "recalled_ids_" + recallDigest(account);
        if (!key.equals(recallAccount)) {
            recalledMessages = new HashSet<>(NezumiPrefs.of(context)
                .getStringSet(key, java.util.Collections.emptySet()));
            recallAccount = key;
        }
        return key;
    }

    public static void markIncomingRecall(Object messageId) {
        Context context = ZaloEnv.appContext(Patch.KEEP_RECALLED_MESSAGES);
        if (messageId == null) {
            NezumiLog.w(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "mark skipped: no target id");
            return;
        }
        Set<String> keys = recallKeys(messageId);
        if (context == null || keys.isEmpty()) {
            NezumiLog.w(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "mark skipped: " + (context == null ? "no app context" : "no usable target keys"));
            return;
        }
        ArrayList<View> rows;
        ArrayList<View> contentRows;
        int stored;
        synchronized (RECALL_LOCK) {
            String accountKey = loadRecallAccount(context);
            if (accountKey == null) {
                NezumiLog.w(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "mark skipped: no current account");
                return;
            }
            if (!recalledMessages.addAll(keys)) {
                NezumiLog.i(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "target already marked");
                return;
            }
            NezumiPrefs.of(context).edit()
                .putStringSet(accountKey, new HashSet<>(recalledMessages)).apply();
            rows = new ArrayList<>(RECALL_ROWS.keySet());
            contentRows = new ArrayList<>(CONTENT_ROWS.keySet());
            stored = recalledMessages.size();
        }
        for (View row : rows) {
            row.post(() -> refreshRecallRow(row));
        }
        for (View row : contentRows) {
            row.post(() -> applyContentFade(row));
        }
        NezumiLog.i(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "target marked keys=" + keys.size() + " stored=" + stored
            + " visibleRows=" + rows.size());
    }

    /** Like {@link #isIncomingRecall} without the per-call log line, for bulk readers such as the chat export. */
    public static boolean isMarkedRecall(Object message) {
        Context context = ZaloEnv.appContext(Patch.KEEP_RECALLED_MESSAGES);
        if (context == null || message == null) return false;
        try {
            Set<String> keys = recallKeys(message.getClass().getField("b").get(message));
            if (keys.isEmpty()) return false;
            synchronized (RECALL_LOCK) {
                return loadRecallAccount(context) != null && keys.stream().anyMatch(recalledMessages::contains);
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "recall lookup reflection failed", failure);
            return false;
        }
    }

    public static boolean isIncomingRecall(Object message) {
        Context context = ZaloEnv.appContext(Patch.KEEP_RECALLED_MESSAGES);
        if (context == null || message == null) {
            NezumiLog.d(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "lookup miss no-context-or-message");
            return false;
        }
        try {
            Set<String> keys = recallKeys(message.getClass().getField("b").get(message));
            synchronized (RECALL_LOCK) {
                boolean hit = !keys.isEmpty() && loadRecallAccount(context) != null
                    && keys.stream().anyMatch(recalledMessages::contains);
                NezumiLog.d(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "lookup " + (hit ? "hit" : "miss"));
                return hit;
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "recall lookup reflection failed", failure);
            return false;
        }
    }

    public static boolean hasRecallLabel(Object row) {
        try {
            return row != null && isIncomingRecall(row.getClass().getMethod("getMessage").invoke(row));
        } catch (ReflectiveOperationException | RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "recall label check failed", failure);
            return false;
        }
    }

    public static String formatRecallTime(View row, String original) {
        if (!hasRecallLabel(row)) {
            NezumiLog.d(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "footer miss");
            return original;
        }
        NezumiLog.i(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "footer hit");
        String label = recalledLabel(row.getContext());
        return original == null || original.isEmpty() ? label : original + " - " + label;
    }

    /**
     * Footer time for rows that set their own time TextView instead of drawing {@code ChatRow}'s
     * footer ({@code ChatLeftRichMessageMC}). Appends the recall label in the accent color.
     */
    public static CharSequence labelRecallTime(Object message, CharSequence original) {
        return isIncomingRecall(message) ? recallTimeText(original) : original;
    }

    /** Same as {@link #labelRecallTime} for rows that expose {@code getMessage()} ({@code ChatRowWebContentPlus}). */
    public static CharSequence labelRecallRowTime(Object row, CharSequence original) {
        return hasRecallLabel(row) ? recallTimeText(original) : original;
    }

    private static CharSequence recallTimeText(CharSequence original) {
        try {
            Context context = labelContext;
            if (context == null) context = labelContext = ZaloEnv.appContext(Patch.KEEP_RECALLED_MESSAGES);
            if (context == null) return original;
            String label = recalledLabel(context);
            String prefix = original == null || original.length() == 0 ? "" : original + LABEL_SEPARATOR;
            SpannableString text = new SpannableString(prefix + label);
            text.setSpan(new ForegroundColorSpan(ZaloUi.accentColor(ZaloUi.isDarkMode(context))),
                prefix.length(), text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            NezumiLog.i(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "text footer hit");
            return text;
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "text footer label failed", failure);
            return original;
        }
    }

    private static boolean isFaded(Object message) {
        return isRecalledMessagesKept(ZaloEnv.appContext(Patch.KEEP_RECALLED_MESSAGES)) && isMarkedRecall(message);
    }

    public static void trackRecallRow(View row, Object message) {
        if (row == null) return;
        boolean faded = isFaded(message);
        synchronized (RECALL_LOCK) {
            RECALL_ROWS.put(row, faded);
        }
        NezumiLog.d(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "row tracked");
    }

    /**
     * Opens a half-transparent layer around the content of a recalled {@code ChatRow}; {@link #endFade}
     * closes it. Avatar, bubble background and reactions are drawn outside these calls.
     */
    public static void beginFade(View row, Canvas canvas) {
        fadeCanvas = null;
        boolean faded;
        synchronized (RECALL_LOCK) {
            faded = Boolean.TRUE.equals(RECALL_ROWS.get(row));
        }
        if (faded) openFadeLayer(canvas);
    }

    public static void endFade(Canvas canvas) {
        if (fadeCanvas == null || fadeCanvas != canvas) return;
        fadeCanvas = null;
        canvas.restoreToCount(fadeSaveCount);
    }

    static void openFadeLayer(Canvas canvas) {
        fadeSaveCount = canvas.saveLayerAlpha(null, Math.round(255 * FADED_ALPHA));
        fadeCanvas = canvas;
        fadePaused = false;
    }

    /** Closes the layer so the sender name or the recall label, drawn between content, stays opaque. */
    public static void pauseFade(Canvas canvas) {
        // Inside a nested save the layer cannot be closed without dropping that state: stay faded.
        if (fadeCanvas == null || fadeCanvas != canvas || canvas.getSaveCount() != fadeSaveCount + 1) return;
        canvas.restoreToCount(fadeSaveCount);
        fadePaused = true;
    }

    public static void resumeFade(Canvas canvas) {
        if (fadePaused && fadeCanvas == canvas) openFadeLayer(canvas);
    }

    /** Bind hook of the rows built from child views ({@code ChatLeftRichMessageMC}, {@code ChatRowWebContent}). */
    public static void fadeContentRow(View row, Object message) {
        if (row == null) return;
        synchronized (RECALL_LOCK) {
            CONTENT_ROWS.put(row, new WeakReference<>(message));
        }
        applyContentFade(row);
        // The rich row inflates its footers later in the same bind.
        if (isFaded(message)) row.post(() -> applyContentFade(row));
    }

    private static void applyContentFade(View row) {
        try {
            WeakReference<Object> message;
            synchronized (RECALL_LOCK) {
                message = CONTENT_ROWS.get(row);
            }
            float alpha = message != null && isFaded(message.get()) ? FADED_ALPHA : 1f;
            View web = row.findViewById(viewId(row, "zinstant_layout"));
            if (web != null) {
                web.setAlpha(alpha);
                return;
            }
            int bubble = viewId(row, "layout_parent_message");
            int time = viewId(row, "chat_left_rich_msg_time");
            ViewGroup parent = (ViewGroup) row;
            for (int i = 0; i < parent.getChildCount(); i++) {
                View child = parent.getChildAt(i);
                if (child.getId() == time) continue;
                if (child.getId() != bubble) {
                    child.setAlpha(alpha);
                    continue;
                }
                // The bubble's own background stays opaque, like in ChatRow.
                ViewGroup content = (ViewGroup) child;
                for (int j = 0; j < content.getChildCount(); j++) content.getChildAt(j).setAlpha(alpha);
            }
        } catch (RuntimeException failure) {
            NezumiLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "content fade failed", failure);
        }
    }

    private static int viewId(View row, String name) {
        return row.getResources().getIdentifier(name, "id", row.getContext().getPackageName());
    }

    private static void refreshRecallRow(View row) {
        if (!row.isAttachedToWindow() || !hasRecallLabel(row)) return;
        NezumiLog.i(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "row refresh");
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
            NezumiLog.w(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "row refresh unavailable", failure);
        }
    }

    /**
     * Replaces the footer time {@code drawText} calls of {@code ChatRow.c0}. Draws the time with the
     * original paint and, when the text carries the recall label, only the label word in the accent
     * color (read on every draw, so accent/theme changes apply without a restart).
     */
    public static void drawFooterTime(Canvas canvas, String text, float x, float y, Paint paint) {
        if (canvas == null || text == null || paint == null) return;
        try {
            if (paint.getTextAlign() != Paint.Align.LEFT
                    || !(text.endsWith(LABEL_EN) || text.endsWith(LABEL_VI))) {
                canvas.drawText(text, x, y, paint);
                return;
            }
            Context context = labelContext;
            if (context == null) context = labelContext = ZaloEnv.appContext(Patch.KEEP_RECALLED_MESSAGES);
            String label = context == null ? null : recalledLabel(context);
            int split = label == null || !text.endsWith(label) ? -1 : text.length() - label.length();
            if (split < 0 || split > 0 && !text.startsWith(LABEL_SEPARATOR, split - LABEL_SEPARATOR.length())) {
                canvas.drawText(text, x, y, paint);
                return;
            }
            TextPaint accent = labelPaint;
            if (accent == null) accent = labelPaint = new TextPaint();
            accent.set(paint);
            accent.setColor(ZaloUi.accentColor(ZaloUi.isDarkMode(context)));
            float offset = paint.measureText(text, 0, split);
            canvas.drawText(text, 0, split, x, y, paint);
            pauseFade(canvas);
            canvas.drawText(text, split, text.length(), x + offset, y, accent);
            resumeFade(canvas);
        } catch (Throwable failure) {
            NezumiLog.swallowedOnce(Patch.KEEP_RECALLED_MESSAGES, "RecalledMessages", "footer label color failed", failure);
            canvas.drawText(text, x, y, paint);
        }
    }

    public static String recalledLabel(Context context) {
        return ZaloEnv.isVietnamese(Patch.KEEP_RECALLED_MESSAGES, context) ? LABEL_VI : LABEL_EN;
    }

    public static boolean isRecalledMessagesKept(Context context) {
        return NezumiPrefs.bool(context, NezumiPrefs.KEEP_RECALLED_MESSAGES, false);
    }
}

package app.template.extension.zalo.translate;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.ForegroundColorSpan;
import android.view.View;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.shared.ZaloEnv;
import app.template.extension.zalo.ui.ZaloUi;

/**
 * "Translate with Google": answers Zalo's Translate button and, in chats where the user turned it on, translates
 * new messages and the latest ones when the chat opens. Results are stored where Zalo keeps a manual translation,
 * so it draws, hides and saves them itself. Never falls back to Zalo's server, and never logs message text.
 * Main thread, except the requests.
 */
@SuppressWarnings("unused")
public final class MessageTranslator {
    private MessageTranslator() { }

    private static final Patch PATCH = TranslateSettings.PATCH;
    private static final String TAG = "MessageTranslator";
    /** Marks a stored translation as Google's. Zalo reads this field as a list of mentions and skips other types. */
    private static final String GOOGLE = "[{\"type\":9,\"by\":\"google\"}]";
    private static final int MAX_ON_OPEN = 20;
    /** New messages arriving within this time share a request. */
    private static final long GATHER_MS = 500;
    private static final long BLOCKED_PAUSE_MS = 15 * 60_000L;
    private static final long FAILED_PAUSE_MS = 60_000L;
    private static final float SURE = 0.7f;

    private static final String NAME = "Google";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService AUTO = Executors.newSingleThreadExecutor();
    private static final ExecutorService MANUAL = Executors.newSingleThreadExecutor();

    static final class Item {
        final Object message;
        final String key;
        final String chatId;
        final String text;
        final String target;

        Item(Object message, String key, String chatId, String text, String target) {
            this.message = message;
            this.key = key;
            this.chatId = chatId;
            this.text = text;
            this.target = target;
        }
    }

    private static final List<Item> waiting = new ArrayList<>();
    /** Messages waiting, being translated, or already in the target language, as {@link #settledKey}. */
    private static final Set<String> settled = new HashSet<>();
    /** The open chat whose latest messages were already queued. */
    private static WeakReference<Object> opened = new WeakReference<>(null);
    private static String openedChat;
    private static long pausedUntil;

    private static Context context() {
        return ZaloEnv.appContext(PATCH);
    }

    private static String key(Object message) {
        return TranslateBridge.threadId(message) + "/" + TranslateBridge.clientId(message);
    }

    // ==================== hooks ====================

    /** Zalo's "translation available" flag, also true while the switch is on. */
    public static boolean isAvailable(boolean zalo) {
        return zalo || TranslateSettings.isOn(context());
    }

    /** The chat drew its messages. True when this chat is translated here, so Zalo's own auto-translation must not run. */
    public static boolean onMessagesShown(Object presenter) {
        try {
            Context context = context();
            String chatId = TranslateBridge.chatId(presenter);
            if (!TranslateSettings.isOn(context) || !TranslateSettings.isChatOn(context, chatId)) return false;
            if (opened.get() == presenter && chatId.equals(openedChat) || SystemClock.elapsedRealtime() < pausedUntil) return true;
            List<?> groups = TranslateBridge.groups(presenter);
            if (groups == null || groups.isEmpty()) return true;
            opened = new WeakReference<>(presenter);
            openedChat = chatId;
            queueLatest(context, chatId, groups);
            return true;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "opening a chat failed", failure);
            return false;
        }
    }

    /** A message arrived in the open chat. Returns as {@link #onMessagesShown}. */
    public static boolean onNewMessage(Object presenter, Object message) {
        try {
            Context context = context();
            String chatId = TranslateBridge.chatId(presenter);
            if (!TranslateSettings.isOn(context) || !TranslateSettings.isChatOn(context, chatId)) return false;
            if (SystemClock.elapsedRealtime() >= pausedUntil) {
                queue(message, chatId, TranslateSettings.target(context, chatId), TranslateSettings.hidden(context));
            }
            return true;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "new message failed", failure);
            return false;
        }
    }

    /** The user asked for a translation. {@code language} is null for the usual one. False leaves it to Zalo. */
    public static boolean onTranslate(Object translator, Object message, String language) {
        Context context = context();
        if (!TranslateSettings.isOn(context)) return false;
        try {
            String text = TranslateBridge.text(message);
            if (text == null) return true;
            String key = key(message);
            TranslateSettings.setHidden(context, key, false);
            // A message's thread id is its chat's uid, also in groups.
            String chatId = TranslateBridge.threadId(message);
            String target = language != null ? language : TranslateSettings.target(context, chatId);
            Item item = new Item(message, key, chatId, text, target);
            TranslateBridge.setPending(translator, message, true);
            TranslateBridge.refresh(message);
            MANUAL.execute(() -> {
                GoogleTranslate.Result result = null;
                Exception failure = null;
                try {
                    result = GoogleTranslate.translate(Collections.singletonList(text), target).get(0);
                } catch (Exception failed) {
                    failure = failed;
                }
                GoogleTranslate.Result translated = result;
                Exception cause = failure;
                MAIN.post(() -> finishManual(translator, item, translated, cause));
            });
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.w(PATCH, TAG, "manual translation failed to start", failure);
        }
        return true;
    }

    /** The user hid a translation. */
    public static void onHide(Object message) {
        try {
            Context context = context();
            if (TranslateSettings.isOn(context)) TranslateSettings.setHidden(context, key(message), true);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "hidden translation not remembered", failure);
        }
    }

    /** Whether the chat row's message has a translation made by Google showing. */
    public static boolean isGoogle(Object row) {
        try {
            return isGoogleMessage(TranslateBridge.rowMessage(row));
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "translated row unknown", failure);
            return false;
        }
    }

    public static boolean isGoogleMessage(Object message) {
        try {
            return message != null && GOOGLE.equals(TranslateBridge.shownExtra(message));
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "translation source unknown", failure);
            return false;
        }
    }

    /** Whether the user switched a message translated by Google back to its original text. */
    private static boolean showsOriginal(Object message) {
        return isGoogleMessage(message) && TranslateBridge.showsOriginal(message);
    }

    /** The bubble's text for a translated message. */
    public static String bubbleText(Object message, String original, String translated) {
        return original != null && !original.isEmpty() && showsOriginal(message) ? original : translated;
    }

    /** Whether the bubble's text is laid out as a translation; {@code translated} is Zalo's answer. */
    public static boolean laysOutTranslation(Object message, boolean translated) {
        return translated && !showsOriginal(message);
    }

    /** The space between the toggle's two icons; for Google's translations its name takes the second one's place. */
    public static int toggleGap(Object row, int gap, int icon) {
        if (!isGoogle(row)) return gap;
        TextPaint paint = TranslateBridge.footerPaint();
        return paint == null ? -icon : gap + (int) Math.ceil(paint.measureText(NAME)) - icon;
    }

    /** Draws Google's name after the toggle's icon, whose bounds are set; false leaves Zalo's arrow there. */
    public static boolean drawName(Object row, Canvas canvas, Drawable icon) {
        if (!isGoogle(row)) return false;
        TextPaint paint = TranslateBridge.footerPaint();
        if (paint != null && icon != null) {
            Rect bounds = icon.getBounds();
            // The gap is 4dp, the icon 16dp.
            canvas.drawText(NAME, bounds.right + bounds.width() / 4f,
                bounds.exactCenterY() - (paint.ascent() + paint.descent()) / 2, paint);
        }
        return true;
    }

    /** The line under a translation, tapped to switch the bubble's text: {@code zalo} unless Google made it. */
    public static CharSequence footer(Object row, String zalo) {
        if (!isGoogle(row)) return zalo;
        try {
            Context context = ((View) row).getContext();
            boolean vietnamese = ZaloEnv.isVietnamese(PATCH, context);
            String action = showsOriginal(TranslateBridge.rowMessage(row))
                ? vietnamese ? "Xem bản dịch" : "Show translation"
                : vietnamese ? "Xem bản gốc" : "Show original";
            SpannableString line = new SpannableString(action);
            // As Zalo's "Change language".
            line.setSpan(new ForegroundColorSpan(ZaloUi.attrColor(context, "brand_text", 0xFF0068FF)), 0, line.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            return line;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "translation footer not styled", failure);
            return NAME;
        }
    }

    // ==================== automatic ====================

    /** Lets the latest messages of the chat be queued again, after its switch was turned on. */
    static void forgetOpenedChat() {
        opened = new WeakReference<>(null);
    }

    /** The user chose another language for this chat: translates its latest untranslated messages now if it is on. */
    static void onLanguageChanged(String chatId) {
        try {
            Object presenter = opened.get();
            Context context = context();
            if (presenter == null || !chatId.equals(openedChat) || !chatId.equals(TranslateBridge.chatId(presenter))
                || !TranslateSettings.isOn(context) || !TranslateSettings.isChatOn(context, chatId)
                || SystemClock.elapsedRealtime() < pausedUntil) return;
            List<?> groups = TranslateBridge.groups(presenter);
            if (groups != null) queueLatest(context, chatId, groups);
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.w(PATCH, TAG, "messages not queued for the new language", failure);
        }
    }

    private static void queueLatest(Context context, String chatId, List<?> groups) {
        String target = TranslateSettings.target(context, chatId);
        Set<String> hidden = TranslateSettings.hidden(context);
        int left = MAX_ON_OPEN;
        for (int group = groups.size() - 1; group >= 0; group--) {
            List<?> messages = TranslateBridge.messages(groups.get(group));
            for (int index = messages == null ? -1 : messages.size() - 1; index >= 0; index--) {
                if (queue(messages.get(index), chatId, target, hidden) && --left == 0) return;
            }
        }
    }

    private static boolean queue(Object message, String chatId, String target, Set<String> hidden) {
        if (message == null || TranslateBridge.isOwn(message) || !TranslateBridge.isTranslatable(message)
            || TranslateBridge.hasTranslation(message)) return false;
        String key = key(message);
        if (hidden.contains(key) || settled.contains(settledKey(target, key))) return false;
        String text = TranslateBridge.text(message);
        if (!GoogleTranslate.worthTranslating(text)) return false;
        settled.add(settledKey(target, key));
        if (waiting.isEmpty()) MAIN.postDelayed(MessageTranslator::flush, GATHER_MS);
        waiting.add(new Item(message, key, chatId, text, target));
        return true;
    }

    private static void flush() {
        List<Item> items = new ArrayList<>(waiting);
        waiting.clear();
        for (List<Item> group : byChatAndTarget(items)) AUTO.execute(() -> translateAll(group));
    }

    /** Splits {@code items}, in order: a request has one target language, and one chat to check the switch of. */
    static List<List<Item>> byChatAndTarget(List<Item> items) {
        Map<String, List<Item>> groups = new LinkedHashMap<>();
        for (Item item : items) groups.computeIfAbsent(item.target + "/" + item.chatId, unused -> new ArrayList<>()).add(item);
        return new ArrayList<>(groups.values());
    }

    private static String settledKey(String target, String key) {
        return target + "/" + key;
    }

    /** Worker thread. {@code items} share a chat and a target language. */
    private static void translateAll(List<Item> items) {
        String target = items.get(0).target;
        List<Item> foreign = new ArrayList<>();
        List<String> texts = new ArrayList<>();
        for (Item item : items) {
            if (target.equals(detect(item.text))) continue;
            foreign.add(item);
            texts.add(item.text);
        }
        for (int[] range : GoogleTranslate.batches(texts)) {
            List<Item> batch = foreign.subList(range[0], range[1]);
            try {
                Context context = context();
                // Turned off since these were queued.
                if (!TranslateSettings.isOn(context) || !TranslateSettings.isChatOn(context, batch.get(0).chatId)) {
                    MAIN.post(() -> release(batch));
                    continue;
                }
                List<GoogleTranslate.Result> results = GoogleTranslate.translate(texts.subList(range[0], range[1]), target);
                MAIN.post(() -> {
                    // Another language was chosen meanwhile, whose own request must win.
                    if (!target.equals(TranslateSettings.target(context, batch.get(0).chatId))) {
                        release(batch);
                        return;
                    }
                    for (int index = 0; index < batch.size(); index++) {
                        Item item = batch.get(index);
                        try {
                            if (TranslateBridge.hasTranslation(item.message)) continue;
                            store(item, results.get(index));
                        } catch (RuntimeException | LinkageError failure) {
                            NezumiLog.swallowedOnce(PATCH, TAG, "translation not stored", failure);
                        }
                    }
                });
            } catch (Exception failure) {
                List<Item> rest = foreign.subList(range[0], foreign.size());
                MAIN.post(() -> pause(rest, failure));
                return;
            }
        }
    }

    private static void release(List<Item> items) {
        for (Item item : items) settled.remove(settledKey(item.target, item.key));
    }

    /** Stops automatic requests for a while; the chat's latest messages are queued again after that. */
    private static void pause(List<Item> items, Exception failure) {
        boolean blocked = failure instanceof GoogleTranslate.BlockedException;
        boolean first = SystemClock.elapsedRealtime() >= pausedUntil;
        pausedUntil = Math.max(pausedUntil, SystemClock.elapsedRealtime() + (blocked ? BLOCKED_PAUSE_MS : FAILED_PAUSE_MS));
        release(items);
        forgetOpenedChat();
        NezumiLog.w(PATCH, TAG, "automatic translation paused", failure);
        if (blocked && first) {
            toast("Google đang tạm chặn dịch. Tự động dịch sẽ nghỉ 15 phút",
                "Google is blocking translation for now. Automatic translation pauses for 15 minutes");
        }
    }

    /** The language the phone is sure {@code text} is in, or null. */
    private static String detect(String text) {
        try {
            List<?> guesses = TranslateBridge.detect(text);
            if (guesses == null || guesses.isEmpty()) return null;
            Object best = guesses.get(0);
            return TranslateBridge.detectedConfidence(best) >= SURE ? TranslateBridge.detectedLanguage(best) : null;
        } catch (RuntimeException | LinkageError failure) {
            NezumiLog.swallowedOnce(PATCH, TAG, "language detection failed", failure);
            return null;
        }
    }

    // ==================== results ====================

    /** False when there is nothing to show: same language, or the message was edited or recalled meanwhile. */
    private static boolean store(Item item, GoogleTranslate.Result result) {
        if (result.source.equals(item.target) || result.text.trim().equals(item.text.trim())
            || !item.text.equals(TranslateBridge.text(item.message))) return false;
        TranslateBridge.store(item.message, result.source, item.target, result.text, GOOGLE);
        TranslateBridge.refresh(item.message);
        return true;
    }

    private static void finishManual(Object translator, Item item, GoogleTranslate.Result result, Exception failure) {
        try {
            TranslateBridge.setPending(translator, item.message, false);
            if (result != null && store(item, result)) return;
            TranslateBridge.refresh(item.message);
            if (result != null) {
                toast("Tin nhắn này không cần dịch", "This message needs no translation");
                return;
            }
            NezumiLog.w(PATCH, TAG, "manual translation failed", failure);
            if (failure instanceof GoogleTranslate.BlockedException) {
                toast("Google đang tạm chặn dịch. Hãy thử lại sau", "Google is blocking translation for now. Try again later");
            } else {
                toast("Không dịch được. Kiểm tra mạng rồi thử lại", "Could not translate. Check your connection and try again");
            }
        } catch (RuntimeException | LinkageError broken) {
            NezumiLog.w(PATCH, TAG, "manual translation not shown", broken);
        }
    }

    private static void toast(String vietnamese, String english) {
        Context context = context();
        if (context == null) return;
        Toast.makeText(context, ZaloEnv.isVietnamese(PATCH, context) ? vietnamese : english, Toast.LENGTH_LONG).show();
    }
}

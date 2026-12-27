package app.hushmessenger.extension;

import android.content.Context;
import android.icu.util.ULocale;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.textclassifier.TextClassificationManager;
import android.view.textclassifier.TextLanguage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Translate messages (#390, #391). A message in another language than the phone's shows in the phone's language, with
 * the words it came with under it. The phone does all of it itself: its text classifier tells the language, and the
 * system translator Live captions on calls already uses (CallCaptions.Parts) translates. Nothing leaves the phone and
 * there's no key or service to set up. Android 13 and up, like captions.
 *
 * It rides the hooks Hide messages with your words has: the chat row's text getter, and the new-message notification,
 * which starts a message's translation as it arrives so the chat has it ready the first time the row draws. A row that
 * draws before its translation is done shows the words as they came, and the translation the next time it draws.
 */
final class ChatTranslate {
    static final String KEY = "translate_messages";
    /** Longer messages stay as they are. */
    static final int MAX_LENGTH = 2000;
    /** A language guess less sure than this leaves the message as it is. */
    static final float SURE = 0.5f;
    private static final int KEPT = 300;
    /** Translators kept open, one per pair of languages, the least used closed first. */
    private static final int TRANSLATORS = 2;
    private static final String UNSENT = "[unsent] ";

    /** Tells a message's language as a tag, or null. Called off the main thread. Tests swap it. */
    interface Detector {
        String language(Context context, String text);
    }

    private static final Detector PHONE = ChatTranslate::detect;
    private static final Executor WORK = Executors.newSingleThreadExecutor(job -> {
        Thread thread = new Thread(job, "HushTranslate");
        thread.setDaemon(true);
        return thread;
    });
    static volatile Detector detector = PHONE;
    /** Where the language is told, away from the screen. Tests run it in place. */
    static volatile Executor work = WORK;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** What each message's row shows, by its words: the translation, or the words themselves when there's none. */
    private static final Map<String, String> SHOWN = Collections.synchronizedMap(new LinkedHashMap<String, String>(64, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > KEPT;
        }
    });
    /** Messages on their way through, so a row that draws again doesn't ask twice. */
    private static final Set<String> ASKED = Collections.synchronizedSet(new HashSet<>());
    // Main thread only from here on.
    private static final LinkedHashMap<String, CallCaptions.Translating> translators = new LinkedHashMap<>(4, 0.75f, true);
    /** Messages waiting on a translator the phone is still making, by pair. */
    private static final Map<String, List<String>> waiting = new HashMap<>();
    /** Pairs the phone has no translator for. */
    private static final Set<String> missing = new HashSet<>();

    private ChatTranslate() {}

    /** On, not paused, and on an Android that has the translator. */
    static boolean wanted() {
        return Build.VERSION.SDK_INT >= 33 && Settings.wouldUse(KEY);
    }

    /** The words a chat's row is about to show, translated once the translation is ready. Never throws. */
    static String show(String text) {
        try {
            if (!worth(text) || !wanted()) return text;
            String shown = SHOWN.get(text);
            if (shown == null) {
                ask(text);
                return text;
            }
            if (!shown.equals(text)) Settings.enabled(KEY);
            return shown;
        } catch (Throwable failure) {
            Settings.hookFailedPrivately(KEY, "Can't translate a message", failure);
            return text;
        }
    }

    /** An incoming message, from the notification hook: its translation starts now. Never throws. */
    static void received(String text) {
        try {
            if (worth(text) && wanted() && !SHOWN.containsKey(text)) ask(text);
        } catch (Throwable failure) {
            Settings.hookFailedPrivately(KEY, "Can't translate an incoming message", failure);
        }
    }

    /** Words worth asking about: not empty, not too long, and not a hidden or unsent row's own marking. */
    private static boolean worth(String text) {
        return text != null && text.length() <= MAX_LENGTH && !text.trim().isEmpty() && !HiddenWords.MASK.equals(text)
            && !text.startsWith(UNSENT);
    }

    private static void ask(String text) {
        Context context = Settings.appContext;
        if (context == null || !ASKED.add(text)) return;
        work.execute(() -> {
            String from;
            try {
                from = detector.language(context, text);
            } catch (Throwable failure) {
                Settings.hookFailedPrivately(KEY, "Can't tell a message's language", failure);
                from = null;
            }
            String to = Locale.getDefault().toLanguageTag();
            if (from == null || CallCaptions.sameLanguage(from, to)) {
                done(text, text);
                return;
            }
            String source = from;
            MAIN.post(() -> translate(context, source, to, text));
        });
    }

    private static void translate(Context context, String from, String to, String text) {
        String pair = Locale.forLanguageTag(from).getLanguage() + ">" + Locale.forLanguageTag(to).getLanguage();
        if (missing.contains(pair)) {
            done(text, text);
            return;
        }
        CallCaptions.Translating made = translators.get(pair);
        if (made != null) {
            run(made, text);
            return;
        }
        List<String> queued = waiting.get(pair);
        if (queued != null) {
            queued.add(text);
            return;
        }
        queued = new ArrayList<>();
        queued.add(text);
        waiting.put(pair, queued);
        CallCaptions.parts().translator(context, from, to, translator -> {
            List<String> texts = waiting.remove(pair);
            if (texts == null) texts = Collections.emptyList();
            if (translator == null) {
                missing.add(pair);
                // Language tags only, never the message.
                android.util.Log.i("HushMessenger", "translate_messages: the phone has no translator from " + from + " to " + to);
                for (String each : texts) done(each, each);
                return;
            }
            translators.put(pair, translator);
            for (Iterator<Map.Entry<String, CallCaptions.Translating>> oldest = translators.entrySet().iterator();
                    translators.size() > TRANSLATORS && oldest.hasNext(); ) {
                Map.Entry<String, CallCaptions.Translating> entry = oldest.next();
                if (entry.getKey().equals(pair)) continue;
                entry.getValue().close();
                oldest.remove();
            }
            for (String each : texts) run(translator, each);
        });
    }

    private static void run(CallCaptions.Translating translator, String text) {
        translator.translate(text, translated -> done(text, shown(text, translated)));
    }

    /** The translation with the words it came from under it, or the words alone when the translator had nothing new. */
    static String shown(String text, String translated) {
        if (translated == null || translated.trim().isEmpty() || translated.trim().equals(text.trim())) return text;
        return translated + "\n(" + text + ")";
    }

    private static void done(String text, String shown) {
        SHOWN.put(text, shown);
        ASKED.remove(text);
    }

    /** The phone's guess at the language, when it's sure enough of it. */
    private static String detect(Context context, String text) {
        if (Build.VERSION.SDK_INT < 29) return null;
        TextClassificationManager manager = context.getSystemService(TextClassificationManager.class);
        if (manager == null) return null;
        TextLanguage found = manager.getTextClassifier().detectLanguage(new TextLanguage.Request.Builder(text).build());
        if (found.getLocaleHypothesisCount() == 0) return null;
        ULocale best = found.getLocale(0);
        return found.getConfidenceScore(best) >= SURE ? best.toLanguageTag() : null;
    }

    static void resetForTests() {
        detector = PHONE;
        work = WORK;
        SHOWN.clear();
        ASKED.clear();
        for (CallCaptions.Translating translator : translators.values()) translator.close();
        translators.clear();
        waiting.clear();
        missing.clear();
    }
}

package io.github.sabopura.violatv.danmaku;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;

import io.github.sabopura.violatv.chat.Translators;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Retry;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature danmaku.translate. Auto-translates foreign-language danmaku messages off the caller thread before
 * handing them to [Layer], preserving custom emote segments (modeled on PR #6129) and reusing ViolaTV's
 * [Translators] backends. Stale work is dropped when the layer clears or leaves, requests are paced with
 * monotonic backoff on failure or rate limit, and any failure falls back to flying the original line.
 */
public final class DanmakuTranslate {
    private static final int FEATURE = Features.DANMAKU_TRANSLATE;
    public static final String REPLACE = "replace";
    public static final String ORIGINAL_FIRST = "original_first";
    public static final String TRANSLATED_FIRST = "translated_first";
    static final String GOOGLE = "google", DEVICE = "device", DEEPL = "deepl", MYMEMORY = "mymemory";
    static final int MAX_SKIP = 256;
    static final int MAX_DETECT_QUEUE = 64;
    static final int MAX_QUEUE = 16;
    /** Single worker per stage keeps messages ordered: fast local detection never blocks behind 700ms HTTP pacing. */
    static final int WORKERS = 1;
    static final long MIN_BACKOFF_MS = 5_000L;
    static final long MAX_BACKOFF_MS = 120_000L;
    static final long MIN_INTERVAL_MS = 700L;

    interface Backend {
        Translators.Answer translate(Context context, String text, String from, String target, String service, String key) throws IOException;
    }

    /** Lightweight O(1) UI-thread skip set for messages already detected as target or excluded language; cleared on reset. */
    static final Set<String> SKIP = Collections.synchronizedSet(Collections.newSetFromMap(
            new LinkedHashMap<String, Boolean>(64, 0.75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                    return size() > MAX_SKIP;
                }
            }));

    static final AtomicInteger generation = new AtomicInteger();
    static final Object PACE_LOCK = new Object();
    static long nextRequestAt;
    static volatile long retryAfter;
    static volatile long backoffMs = MIN_BACKOFF_MS;

    static final Executor OWN_DETECT = pool(MAX_DETECT_QUEUE, "ViolaTV danmaku-detect");
    static final Executor OWN_TRANSLATE = pool(MAX_QUEUE, "ViolaTV danmaku-translate");
    static Executor detectWorker = OWN_DETECT;
    static Executor translateWorker = OWN_TRANSLATE;
    static Consumer<Runnable> main = work -> new Handler(Looper.getMainLooper()).post(work);
    static LongSupplier clock = SystemClock::elapsedRealtime;
    static Backend backend = DanmakuTranslate::callProvider;
    static Predicate<Context> online = ctx -> ctx == null || Retry.online(ctx);
    static BiFunction<Context, String, String[]> detector = Translators::detect;
    static Supplier<String> phoneLang = Translators::phoneLanguage;

    private DanmakuTranslate() {
    }

    private static Executor pool(int queueCapacity, String threadName) {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(WORKERS, WORKERS, 30L, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(queueCapacity), work -> {
                    Thread thread = new Thread(work, threadName);
                    thread.setDaemon(true);
                    return thread;
                });
        pool.allowCoreThreadTimeOut(true);
        return pool;
    }

    /** Whether danmaku auto-translation is enabled and healthy. */
    public static boolean enabled() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** Bumps generation so in-flight translations from a previous stream or cleared layer are dropped. */
    static void reset() {
        generation.incrementAndGet();
        SKIP.clear();
    }

    /** Formats a preview sample according to the current display style (for DanmakuPreview). */
    public static String preview(String original, String translated, boolean japanese) {
        String picked = style();
        if (ORIGINAL_FIRST.equals(picked)) return original + (japanese ? " （" + translated + "）" : " (" + translated + ")");
        if (TRANSLATED_FIRST.equals(picked)) return (japanese ? "（" + translated + "）" : "(" + translated + ") ") + original;
        return translated;
    }

    /**
     * Prepares [line] for translation without Binder IPC on the UI thread: returns the line to fly immediately on
     * non-translatable/same-skip/shared-cache hit or full detect queue, or null once handed to [detectWorker].
     * Any failure here stops danmaku.translate alone and returns [line] so danmaku.chat keeps running.
     */
    static Line submit(Layer layer, Line line, boolean highlight) {
        try {
            String source = extractText(line);
            if (source == null) return line;
            Context app = layer.appContext();
            String target = targetLanguage();
            String pickedStyle = style();
            String pickedService = service();
            List<String> excluded = excludedLanguages();
            String skipKey = skipKey(target, excluded, source);
            if (SKIP.contains(skipKey)) return line;
            Translators.Answer cached = Translators.cached(pickedService, target, source);
            if (cached != null) return choose(line, source, cached, pickedStyle, target, excluded);
            String apiKey = deepLKey();
            int gen = generation.get();
            try {
                detectWorker.execute(() -> runDetect(
                        layer, line, highlight, app, source, target, pickedStyle, pickedService, apiKey, excluded, skipKey, gen));
                return null;
            } catch (RejectedExecutionException full) {
                return line;
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return line;
        }
    }

    private static void runDetect(Layer layer, Line line, boolean highlight, Context app, String source,
                                  String target, String pickedStyle, String pickedService, String apiKey,
                                  List<String> excluded, String skipKey, int gen) {
        try {
            if (generation.get() != gen) return;
            if (!enabled() || SKIP.contains(skipKey)) {
                deliver(layer, line, line, highlight, gen);
                return;
            }
            String[] detected = detector.apply(app, source);
            String from = detected == null ? null : detected[0];
            if (from != null && (languagesMatch(from, target) || isExcluded(from, excluded))) {
                SKIP.add(skipKey);
                deliver(layer, line, line, highlight, gen);
                return;
            }
            String lookupFrom = explicitSource(pickedService) ? from : null;
            Translators.Answer cached = Translators.cached(pickedService, lookupFrom, target, source);
            if (cached != null) {
                deliver(layer, line, choose(line, source, cached, pickedStyle, target, excluded), highlight, gen);
                return;
            }
            if (clock.getAsLong() < retryAfter || (!DEVICE.equals(pickedService) && !online.test(app))) {
                deliver(layer, line, line, highlight, gen);
                return;
            }
            try {
                translateWorker.execute(() -> runTranslate(
                        layer, line, highlight, app, source, from, lookupFrom, target, pickedStyle, pickedService, apiKey, excluded, skipKey, gen));
            } catch (RejectedExecutionException full) {
                deliver(layer, line, line, highlight, gen);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            deliver(layer, line, line, highlight, gen);
        }
    }

    private static void runTranslate(Layer layer, Line line, boolean highlight, Context app, String source,
                                     String from, String lookupFrom, String target, String pickedStyle,
                                     String pickedService, String apiKey, List<String> excluded,
                                     String skipKey, int gen) {
        try {
            if (generation.get() != gen) return;
            if (!enabled()) {
                deliver(layer, line, line, highlight, gen);
                return;
            }
            Translators.Answer answer = Translators.cached(pickedService, lookupFrom, target, source);
            if (answer == null) {
                answer = fetch(app, source, from, target, pickedService, apiKey);
                if (answer != null && (answer.state == Translators.DONE || answer.state == Translators.SAME)) {
                    Translators.remember(pickedService, lookupFrom, target, source, answer);
                }
            }
            if (answer != null && answer.state == Translators.SAME) SKIP.add(skipKey);
            Line ready = choose(line, source, answer, pickedStyle, target, excluded);
            deliver(layer, line, ready, highlight, gen);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            deliver(layer, line, line, highlight, gen);
        }
    }

    private static boolean explicitSource(String service) {
        return DEVICE.equals(service) || MYMEMORY.equals(service);
    }

    private static void deliver(Layer layer, Line original, Line ready, boolean highlight, int gen) {
        main.accept(() -> {
            if (generation.get() == gen && Danmaku.isCurrent(layer) && Danmaku.on() && layer.shown()) {
                layer.add(enabled() ? ready : original, highlight);
            }
        });
    }

    /** Calls the chosen backend with pacing and monotonic backoff, falling back to on-device when online fails. */
    static Translators.Answer fetch(Context app, String source, String from, String target, String service, String apiKey) {
        Translators.Answer answer = null;
        if (!DEVICE.equals(service)) {
            if (!waitSlot()) return null;
            try {
                answer = backend.translate(app, source, from, target, service, apiKey);
            } catch (IOException failed) {
                answer = new Translators.Answer(Translators.FAILED, null, from);
            }
            if (answer != null && (answer.state == Translators.DONE || answer.state == Translators.SAME)) {
                resetOnSuccess();
                return answer;
            }
            recordFailure(answer != null && (answer.state == Translators.OUT || answer.state == Translators.BAD_KEY));
        }
        String known = answer != null && answer.from != null ? answer.from : from;
        try {
            return backend.translate(app, source, known, target, DEVICE, null);
        } catch (IOException failed) {
            return answer;
        }
    }

    static Translators.Answer callProvider(Context app, String text, String from, String target, String service, String key) throws IOException {
        if (GOOGLE.equals(service)) return Translators.google(text, target);
        if (MYMEMORY.equals(service)) return Translators.myMemory(text, from, target);
        if (DEEPL.equals(service)) return Translators.deepL(text, target, key);
        return Translators.onPhone(app, text, from, target);
    }

    private static boolean waitSlot() {
        long delay;
        synchronized (PACE_LOCK) {
            long now = clock.getAsLong();
            if (now < retryAfter) return false;
            long slot = Math.max(now, nextRequestAt);
            nextRequestAt = slot + MIN_INTERVAL_MS;
            delay = slot - now;
        }
        if (delay > 0) {
            try {
                Thread.sleep(delay);
            } catch (InterruptedException stopped) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
        return true;
    }

    private static void resetOnSuccess() {
        synchronized (PACE_LOCK) {
            backoffMs = MIN_BACKOFF_MS;
        }
    }

    private static void recordFailure(boolean rateLimited) {
        synchronized (PACE_LOCK) {
            long now = clock.getAsLong();
            if (now >= retryAfter) {
                backoffMs = Math.min(rateLimited ? backoffMs * 2 : backoffMs, MAX_BACKOFF_MS);
                retryAfter = now + backoffMs;
            }
        }
    }

    static Line choose(Line original, String source, Translators.Answer answer, String style, String target, List<String> excluded) {
        if (!isTranslated(source, answer, target, excluded)) return original;
        return apply(original, answer.text.trim(), style, target);
    }

    /** Extracts translatable text from [line] (excluding custom emotes); null if URL-only or no letters. */
    static String extractText(Line line) {
        String text = CommentFilter.textOf(line);
        if (text.isEmpty() || (text.startsWith("http") && text.indexOf(' ') < 0)) return null;
        String withoutEmojis = CommentFilter.stripUnicodeEmojis(text);
        return hasLetter(withoutEmojis) ? text : null;
    }

    private static boolean hasLetter(String text) {
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            if (Character.isLetter(cp)) return true;
            i += Character.charCount(cp);
        }
        return false;
    }

    /** Whether [answer] produced a distinct translation of a foreign, non-excluded message. */
    static boolean isTranslated(String source, Translators.Answer answer, String target, List<String> excluded) {
        if (answer == null || answer.state != Translators.DONE || answer.text == null) return false;
        String translated = answer.text.trim();
        if (translated.isEmpty() || translated.equalsIgnoreCase(source)) return false;
        String detected = answer.from;
        return detected == null || detected.isEmpty()
                || !(languagesMatch(detected, target) || isExcluded(detected, excluded));
    }

    /** Whether [language] matches any entry in [excluded]. */
    static boolean isExcluded(String language, List<String> excluded) {
        for (String code : excluded) {
            if (languagesMatch(language, code)) return true;
        }
        return false;
    }

    /**
     * Whether [first] and [second] are the same language or regional variants of one another (e.g. pt and pt-BR).
     * Distinct script/region variants such as zh-CN and zh-TW do not match.
     */
    static boolean languagesMatch(String first, String second) {
        String a = normalize(first);
        String b = normalize(second);
        if (a.isEmpty() || b.isEmpty()) return false;
        return a.equals(b) || b.startsWith(a + '-') || a.startsWith(b + '-');
    }

    private static String normalize(String tag) {
        if (tag == null) return "";
        String norm = tag.trim().toLowerCase(Locale.ROOT).replace('_', '-');
        if ("zh-hans".equals(norm)) return "zh-cn";
        if ("zh-hant".equals(norm)) return "zh-tw";
        return norm;
    }

    /** Builds a translated [Line] preserving custom emote segments in [original]. */
    static Line apply(Line original, String translated, String style, String target) {
        Line out = new Line(false);
        boolean jp = languagesMatch(target, "ja");
        if (ORIGINAL_FIRST.equals(style)) {
            copyAll(original, out);
            out.piece(jp ? " （" + translated + "）" : " (" + translated + ")", null);
            return out;
        }
        if (TRANSLATED_FIRST.equals(style)) {
            out.piece(jp ? "（" + translated + "）" : "(" + translated + ") ", null);
            copyAll(original, out);
            return out;
        }
        List<Integer> leading = new ArrayList<>();
        List<Integer> trailing = new ArrayList<>();
        boolean seenText = false;
        for (int i = 0; i < original.texts.size(); i++) {
            if (original.urls.get(i) != null) {
                (seenText ? trailing : leading).add(i);
            } else if (!original.texts.get(i).trim().isEmpty()) {
                seenText = true;
            }
        }
        for (int i : leading) out.piece(original.texts.get(i), original.urls.get(i));
        out.piece(leading.isEmpty() ? translated : " " + translated, null);
        if (!trailing.isEmpty()) {
            out.piece(" ", null);
            for (int i : trailing) out.piece(original.texts.get(i), original.urls.get(i));
        }
        return out;
    }

    private static void copyAll(Line from, Line to) {
        for (int i = 0; i < from.texts.size(); i++) {
            to.piece(from.texts.get(i), from.urls.get(i));
        }
    }

    private static String skipKey(String target, List<String> excluded, String text) {
        return normalize(target) + '\0' + String.join(",", excluded) + '\0' + text;
    }

    static String targetLanguage() {
        String picked = Settings.choice(Features.CHOICE_DANMAKU_TRANSLATE_LANGUAGE);
        return picked == null || "device".equals(picked) ? phoneLang.get() : picked;
    }

    static String style() {
        String picked = Settings.choice(Features.CHOICE_DANMAKU_TRANSLATE_STYLE);
        return picked == null ? REPLACE : picked;
    }

    static String service() {
        String picked = Settings.choice(Features.CHOICE_DANMAKU_TRANSLATE_SERVICE);
        return picked == null ? GOOGLE : picked;
    }

    static List<String> excludedLanguages() {
        List<String> codes = new ArrayList<>();
        for (String line : Settings.words(Features.LIST_DANMAKU_TRANSLATE_EXCLUDE)) {
            for (String part : line.split(",")) {
                String trimmed = part.trim();
                if (!trimmed.isEmpty()) codes.add(trimmed);
            }
        }
        return codes;
    }

    static String deepLKey() {
        return Translators.sharedDeepLKey(Features.LIST_DANMAKU_TRANSLATE_DEEPL_KEY);
    }
}

package io.github.sabopura.violatv.chat;

import android.annotation.TargetApi;
import android.content.Context;
import android.icu.util.ULocale;
import android.os.Build;
import android.os.CancellationSignal;
import android.util.Log;
import android.util.SparseArray;
import android.view.textclassifier.TextClassificationManager;
import android.view.textclassifier.TextClassifier;
import android.view.textclassifier.TextLanguage;
import android.view.translation.TranslationCapability;
import android.view.translation.TranslationContext;
import android.view.translation.TranslationManager;
import android.view.translation.TranslationRequest;
import android.view.translation.TranslationRequestValue;
import android.view.translation.TranslationResponse;
import android.view.translation.TranslationResponseValue;
import android.view.translation.TranslationSpec;
import android.view.translation.Translator;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import io.github.sabopura.violatv.core.Guard;

/**
 * The ways feature chat.translate tells a message's language and translates it, all run on its worker thread. The
 * language is told on the phone (Android's TextClassifier, API 29; the script of the letters when it can't tell). The
 * phone translates with Android's own on-device translation (TranslationManager, API 31), which only a phone whose
 * maker put a translation service in has. The online services are MyMemory (no key; its terms allow automated use of
 * its API one paragraph at a time, and a chat message is less) and DeepL (the viewer's own key). Each is sent the
 * message's words alone, at most [SENT_BYTES] of them, and each answer is read for [WAIT_MS] at most and [MOST]
 * bytes at most.
 */
public final class Translators {
    /** What one attempt came to. */
    public static final int DONE = 0, SAME = 1, FAILED = 2, OUT = 3, BAD_KEY = 4, UNAVAILABLE = 5;
    static final int WAIT_MS = 8000;
    /** How long an answer is waited for (tests shorten it), and the Android version (tests set it). */
    static int waitMs = WAIT_MS;
    static int sdk = Build.VERSION.SDK_INT;
    static final int MOST = 64 * 1024;
    /** MyMemory takes at most 500 bytes; DeepL is sent the same. */
    static final int SENT_BYTES = 500;
    /** The longest translation shown. */
    static final int LONGEST = 1000;
    static final String GOOGLE = "https://translate.googleapis.com/translate_a/single";
    static final String MYMEMORY = "https://api.mymemory.translated.net/get";
    static final String DEEPL_FREE = "https://api-free.deepl.com/v2/translate";
    static final String DEEPL_PRO = "https://api.deepl.com/v2/translate";
    /** How sure the phone must be of a language to act on it. */
    static final float SURE = 0.5f;

    /** One attempt's answer: what it came to, the translation, and the language the message was in (null unknown). */
    public static final class Answer {
        public final int state;
        public final String text;
        public final String from;

        public Answer(int state, String text, String from) {
            this.state = state;
            this.text = text;
            this.from = from;
        }
    }

    /** What a phone offers: whether it tells languages, and whether it translates, with the reason when not. */
    static final int READY = 0, NO_SERVICE = 1, OLD_ANDROID = 2;

    private Translators() {
    }

    /** The main language of the phone (not of the app), as a BCP 47 tag such as "ja" or "zh-Hant". */
    public static String phoneLanguage() {
        Locale locale = android.content.res.Resources.getSystem().getConfiguration().getLocales().get(0);
        return tagOf(locale);
    }

    static String tagOf(Locale locale) {
        if (locale == null || locale.getLanguage().isEmpty()) return "en";
        String language = locale.getLanguage();
        if (!"zh".equals(language)) return language;
        String script = locale.getScript();
        String region = locale.getCountry();
        boolean traditional = "Hant".equals(script) || (script.isEmpty() && ("TW".equals(region) || "HK".equals(region) || "MO".equals(region)));
        return traditional ? "zh-Hant" : "zh-Hans";
    }

    /** Whether [a] and [b] (tags) are one language for a reader: the same main subtag. */
    static boolean sameLanguage(String a, String b) {
        if (a == null || b == null) return false;
        return main(a).equals(main(b));
    }

    static String main(String tag) {
        int dash = tag.indexOf('-');
        return (dash < 0 ? tag : tag.substring(0, dash)).toLowerCase(Locale.ROOT);
    }

    // ---- telling the language ----

    /** The language of [text] and how sure of it: the phone's classifier first, then the letters' script. Null when unknown. */
    public static String[] detect(Context context, String text) {
        String[] told = classify(context, text);
        return told != null ? told : script(text);
    }

    /** Android's TextClassifier's best guess, if sure enough, as {tag, "classifier"}; null when it tells nothing. */
    @TargetApi(29)
    static String[] classify(Context context, String text) {
        if (sdk < 29 || context == null) return null;
        TextClassificationManager manager = context.getSystemService(TextClassificationManager.class);
        if (manager == null) return null;
        TextClassifier classifier = manager.getTextClassifier();
        if (classifier == null || classifier == TextClassifier.NO_OP) return null;
        TextLanguage.Request request = new TextLanguage.Request.Builder(text).build();
        TextLanguage language = classifier.detectLanguage(request);
        if (language == null || language.getLocaleHypothesisCount() == 0) return null;
        ULocale best = language.getLocale(0);
        if (best == null || language.getConfidenceScore(best) < SURE) return null;
        return new String[] {tagOf(best.toLocale()), "classifier"};
    }

    /**
     * The language the letters of [text] are written in, where a script belongs to one language (kana to Japanese,
     * Hangul to Korean, Thai, Greek, Hebrew…) or Han alone to Chinese; null for Latin and Cyrillic, which many share.
     */
    static String[] script(String text) {
        int han = 0, kana = 0, hangul = 0, letters = 0;
        String other = null;
        for (int i = 0; i < text.length(); i = text.offsetByCodePoints(i, 1)) {
            int c = text.codePointAt(i);
            if (!Character.isLetter(c)) continue;
            letters++;
            Character.UnicodeScript script = Character.UnicodeScript.of(c);
            if (script == Character.UnicodeScript.HAN) han++;
            else if (script == Character.UnicodeScript.HIRAGANA || script == Character.UnicodeScript.KATAKANA) kana++;
            else if (script == Character.UnicodeScript.HANGUL) hangul++;
            else if (script == Character.UnicodeScript.THAI) other = "th";
            else if (script == Character.UnicodeScript.GREEK) other = "el";
            else if (script == Character.UnicodeScript.HEBREW) other = "he";
            else if (script == Character.UnicodeScript.ARABIC) other = "ar";
            else if (script == Character.UnicodeScript.DEVANAGARI) other = "hi";
        }
        if (letters == 0) return null;
        String tag = kana > 0 ? "ja" : hangul > 0 ? "ko" : han * 2 > letters ? "zh" : other;
        return tag == null ? null : new String[] {tag, "script"};
    }

    // ---- the phone's own translation ----

    /** Whether this phone can translate by itself, and if not why: [READY], [OLD_ANDROID] or [NO_SERVICE]. */
    static int phone(Context context) {
        if (sdk < 31) return OLD_ANDROID;
        return Device.capabilities(context).isEmpty() ? NO_SERVICE : READY;
    }

    /**
     * How many languages the phone translates into [to] by itself, for the settings: {on the phone now, offered in
     * all (the others are downloaded first)}; {0, 0} when it can't.
     */
    @TargetApi(31)
    static int[] phoneLanguages(Context context, String to) {
        if (sdk < 31) return new int[] {0, 0};
        java.util.HashSet<String> ready = new java.util.HashSet<>(), offered = new java.util.HashSet<>();
        for (TranslationCapability capability : Device.capabilities(context)) {
            int state = capability.getState();
            if (state == TranslationCapability.STATE_NOT_AVAILABLE || !sameLanguage(capability.getTargetSpec().getLocale().toLanguageTag(), to)) continue;
            String from = main(capability.getSourceSpec().getLocale().toLanguageTag());
            offered.add(from);
            if (state == TranslationCapability.STATE_ON_DEVICE) ready.add(from);
        }
        return new int[] {ready.size(), offered.size()};
    }

    /** Android's settings of the phone's translation (where its languages are downloaded), or null without them. */
    @TargetApi(31)
    static android.app.PendingIntent phoneSettings(Context context) {
        if (sdk < 31) return null;
        TranslationManager manager = context.getSystemService(TranslationManager.class);
        return manager == null ? null : manager.getOnDeviceTranslationSettingsActivityIntent();
    }

    /** [text] in [from] translated into [to] by the phone, or why not. */
    public static Answer onPhone(Context context, String text, String from, String to) {
        if (sdk < 31) return new Answer(UNAVAILABLE, null, from);
        return Device.translate(context, text, from, to);
    }

    /** The phone's translation (API 31 and later): its language pairs, and one translator kept per pair. */
    @TargetApi(31)
    static final class Device {
        /** The pairs the phone offers, read again after [FRESH_MS]. */
        static final long FRESH_MS = 10 * 60 * 1000L;
        static final int KEPT = 4;
        static Set<TranslationCapability> known;
        static long knownAt;
        static final Map<String, Translator> TRANSLATORS = new LinkedHashMap<String, Translator>(8, 0.75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<String, Translator> eldest) {
                if (size() <= KEPT) return false;
                eldest.getValue().destroy();
                return true;
            }
        };

        private Device() {
        }

        static synchronized Set<TranslationCapability> capabilities(Context context) {
            long now = System.currentTimeMillis();
            if (known != null && now - knownAt < FRESH_MS) return known;
            TranslationManager manager = context == null ? null : context.getSystemService(TranslationManager.class);
            Set<TranslationCapability> found = manager == null ? null
                    : manager.getOnDeviceTranslationCapabilities(TranslationSpec.DATA_FORMAT_TEXT, TranslationSpec.DATA_FORMAT_TEXT);
            known = found == null ? Collections.emptySet() : found;
            knownAt = now;
            int[] states = new int[5];
            for (TranslationCapability capability : known) states[Math.max(0, Math.min(4, capability.getState()))]++;
            Log.i(Guard.TAG, "the phone offers " + known.size() + " language pairs: " + states[TranslationCapability.STATE_ON_DEVICE]
                    + " on it, " + states[TranslationCapability.STATE_AVAILABLE_TO_DOWNLOAD] + " to download, "
                    + states[TranslationCapability.STATE_DOWNLOADING] + " downloading");
            return known;
        }

        /** Whether the phone translates [from] into [to] now or once it has the language: on it, or to download. */
        static boolean offers(Context context, String from, String to) {
            for (TranslationCapability capability : capabilities(context)) {
                int state = capability.getState();
                if (state == TranslationCapability.STATE_NOT_AVAILABLE) continue;
                if (sameLanguage(capability.getSourceSpec().getLocale().toLanguageTag(), from)
                        && sameLanguage(capability.getTargetSpec().getLocale().toLanguageTag(), to)) return true;
            }
            return false;
        }

        static Answer translate(Context context, String text, String from, String to) {
            if (from == null || !offers(context, from, to)) return new Answer(UNAVAILABLE, null, from);
            Translator translator = translator(context, from, to);
            if (translator == null) {
                Log.i(Guard.TAG, "the phone made no translator from " + from + " to " + to);
                return new Answer(UNAVAILABLE, null, from);
            }
            TranslationRequest.Builder builder = new TranslationRequest.Builder();
            builder.setTranslationRequestValues(Collections.singletonList(TranslationRequestValue.forText(text)));
            TranslationRequest request = builder.build();
            CancellationSignal cancel = new CancellationSignal();
            AtomicReference<TranslationResponse> answer = new AtomicReference<>();
            CountDownLatch done = new CountDownLatch(1);
            translator.translate(request, cancel, Runnable::run, response -> {
                answer.set(response);
                done.countDown();
            });
            if (!await(done)) {
                cancel.cancel();
                return new Answer(FAILED, null, from);
            }
            return read(answer.get(), from);
        }

        static Answer read(TranslationResponse response, String from) {
            if (response == null || response.getTranslationStatus() != TranslationResponse.TRANSLATION_STATUS_SUCCESS) {
                return new Answer(FAILED, null, from);
            }
            SparseArray<TranslationResponseValue> values = response.getTranslationResponseValues();
            TranslationResponseValue value = values == null || values.size() == 0 ? null : values.valueAt(0);
            CharSequence translated = value == null ? null : value.getText();
            return translated == null || translated.toString().trim().isEmpty() ? new Answer(FAILED, null, from)
                    : new Answer(DONE, cut(translated.toString().trim()), from);
        }

        static synchronized Translator translator(Context context, String from, String to) {
            String pair = from + ">" + to;
            Translator kept = TRANSLATORS.get(pair);
            if (kept != null && !kept.isDestroyed()) return kept;
            TranslationManager manager = context.getSystemService(TranslationManager.class);
            if (manager == null) return null;
            TranslationContext wanted = new TranslationContext.Builder(
                    new TranslationSpec(ULocale.forLanguageTag(from), TranslationSpec.DATA_FORMAT_TEXT),
                    new TranslationSpec(ULocale.forLanguageTag(to), TranslationSpec.DATA_FORMAT_TEXT)).build();
            AtomicReference<Translator> made = new AtomicReference<>();
            CountDownLatch done = new CountDownLatch(1);
            manager.createOnDeviceTranslator(wanted, Runnable::run, translator -> {
                made.set(translator);
                done.countDown();
            });
            if (!await(done) || made.get() == null) return null;
            TRANSLATORS.put(pair, made.get());
            return made.get();
        }

        /** Lets the translators go (the feature was switched off). */
        static synchronized void forget() {
            for (Translator translator : TRANSLATORS.values()) translator.destroy();
            TRANSLATORS.clear();
            known = null;
        }
    }

    static boolean await(CountDownLatch done) {
        try {
            return done.await(waitMs, TimeUnit.MILLISECONDS);
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    // ---- Google Translate ----

    /** [text] translated into [to] by Google Translate (no account or key; Google detects the language). */
    public static Answer google(String text, String to) throws IOException {
        String url = GOOGLE + "?client=gtx&sl=auto&tl=" + URLEncoder.encode(googleTarget(to), "UTF-8")
                + "&dt=t&q=" + URLEncoder.encode(bytes(text, SENT_BYTES), "UTF-8");
        HttpURLConnection connection = open(url);
        try {
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");
            int status = connection.getResponseCode();
            if (status == 429) return new Answer(OUT, null, null);
            if (status != 200) return new Answer(FAILED, null, null);
            return readGoogle(read(connection), to);
        } finally {
            connection.disconnect();
        }
    }

    /** Google's answer: [[[translated, original, ...], ...], null, detectedLanguage, ...]. */
    static Answer readGoogle(String body, String to) {
        try {
            JSONArray root = new JSONArray(body);
            String from = root.length() > 2 && !root.isNull(2) ? root.optString(2, null) : null;
            String told = from == null || from.isEmpty() ? null : from.toLowerCase(Locale.ROOT);
            if (told != null && sameLanguage(told, to)) return new Answer(SAME, null, told);
            JSONArray parts = root.optJSONArray(0);
            if (parts == null) return new Answer(FAILED, null, told);
            StringBuilder joined = new StringBuilder();
            for (int i = 0; i < parts.length(); i++) {
                JSONArray part = parts.optJSONArray(i);
                String piece = part == null || part.isNull(0) ? null : part.optString(0, null);
                if (piece != null) joined.append(piece);
            }
            String text = joined.toString().trim();
            if (text.isEmpty()) return new Answer(FAILED, null, told);
            return new Answer(DONE, cut(text), told);
        } catch (JSONException unreadable) {
            return new Answer(FAILED, null, null);
        }
    }

    /** The target language as Google Translate names it: zh-TW or zh-CN for Chinese, else the language. */
    static String googleTarget(String to) {
        if (!"zh".equals(main(to))) return main(to);
        return to.endsWith("Hant") ? "zh-TW" : "zh-CN";
    }

    // ---- MyMemory ----

    /** [text] in [from] translated into [to] by MyMemory, which must be told the message's language. */
    public static Answer myMemory(String text, String from, String to) throws IOException {
        if (from == null) return new Answer(UNAVAILABLE, null, null);
        String url = MYMEMORY + "?q=" + URLEncoder.encode(bytes(text, SENT_BYTES), "UTF-8")
                + "&langpair=" + URLEncoder.encode(main(from) + "|" + to, "UTF-8");
        HttpURLConnection connection = open(url);
        try {
            int status = connection.getResponseCode();
            if (status == 429) return new Answer(OUT, null, from);
            if (status != 200) return new Answer(FAILED, null, from);
            return readMyMemory(read(connection), from);
        } finally {
            connection.disconnect();
        }
    }

    /** MyMemory's answer: {"responseData":{"translatedText":…},"responseStatus":200,"quotaFinished":false}. */
    static Answer readMyMemory(String body, String from) {
        try {
            JSONObject answer = new JSONObject(body);
            int status = answer.optInt("responseStatus", 200);
            JSONObject data = answer.optJSONObject("responseData");
            String text = data == null ? null : data.optString("translatedText", null);
            if (answer.optBoolean("quotaFinished", false) || status == 429
                    || (text != null && text.toUpperCase(Locale.ROOT).startsWith("MYMEMORY WARNING"))) return new Answer(OUT, null, from);
            if (status == 403) return new Answer(FAILED, null, from);
            if (status != 200 || text == null || text.trim().isEmpty()) return new Answer(FAILED, null, from);
            return new Answer(DONE, cut(unescape(text.trim())), from);
        } catch (JSONException unreadable) {
            return new Answer(FAILED, null, from);
        }
    }

    // ---- DeepL ----

    /** [text] translated into [to] by DeepL with the viewer's [key]; DeepL tells the message's language itself. */
    public static Answer deepL(String text, String to, String key) throws IOException {
        if (key == null || key.trim().isEmpty()) return new Answer(BAD_KEY, null, null);
        String trimmed = key.trim();
        HttpURLConnection connection = open(trimmed.endsWith(":fx") ? DEEPL_FREE : DEEPL_PRO);
        try {
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Authorization", "DeepL-Auth-Key " + trimmed);
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            byte[] form = ("text=" + URLEncoder.encode(bytes(text, SENT_BYTES), "UTF-8") + "&target_lang=" + deepLTarget(to))
                    .getBytes(StandardCharsets.UTF_8);
            try (OutputStream out = connection.getOutputStream()) {
                out.write(form);
            }
            int status = connection.getResponseCode();
            if (status == 456) return new Answer(OUT, null, null);
            if (status == 403 || status == 401) return new Answer(BAD_KEY, null, null);
            if (status != 200) return new Answer(FAILED, null, null);
            return readDeepL(read(connection), to);
        } finally {
            connection.disconnect();
        }
    }

    /** DeepL's answer: {"translations":[{"detected_source_language":"EN","text":…}]}. */
    static Answer readDeepL(String body, String to) {
        try {
            JSONArray translations = new JSONObject(body).optJSONArray("translations");
            JSONObject first = translations == null ? null : translations.optJSONObject(0);
            String text = first == null ? null : first.optString("text", null);
            String from = first == null ? null : first.optString("detected_source_language", null);
            String told = from == null || from.isEmpty() ? null : from.toLowerCase(Locale.ROOT);
            if (told != null && sameLanguage(told, to)) return new Answer(SAME, null, told);
            if (text == null || text.trim().isEmpty()) return new Answer(FAILED, null, told);
            return new Answer(DONE, cut(text.trim()), told);
        } catch (JSONException unreadable) {
            return new Answer(FAILED, null, null);
        }
    }

    /** The target language as DeepL names it: EN-US or EN-GB, PT-BR or PT-PT, ZH-HANS or ZH-HANT, else the language. */
    static String deepLTarget(String to) {
        Locale phone = android.content.res.Resources.getSystem().getConfiguration().getLocales().get(0);
        String region = phone == null ? "" : phone.getCountry();
        switch (main(to)) {
            case "en":
                return "GB".equals(region) ? "EN-GB" : "EN-US";
            case "pt":
                return "PT".equals(region) ? "PT-PT" : "PT-BR";
            case "zh":
                return to.endsWith("Hant") ? "ZH-HANT" : "ZH-HANS";
            default:
                return main(to).toUpperCase(Locale.ROOT);
        }
    }

    // ---- reading ----

    static HttpURLConnection open(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(waitMs);
        connection.setReadTimeout(waitMs);
        connection.setUseCaches(false);
        return connection;
    }

    /** The answer's text, of [MOST] bytes at most, read before [WAIT_MS] is up. */
    static String read(HttpURLConnection connection) throws IOException {
        long until = System.currentTimeMillis() + waitMs;
        try (InputStream in = connection.getInputStream(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            for (int read; (read = in.read(buffer)) > 0; ) {
                out.write(buffer, 0, read);
                if (out.size() > MOST) throw new IOException("the answer is larger than " + MOST + " bytes");
                if (System.currentTimeMillis() > until) throw new IOException("the answer came too slowly");
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    /** [text] cut to at most [most] bytes of UTF-8, at a whole character. */
    static String bytes(String text, int most) {
        int used = 0;
        for (int i = 0; i < text.length(); i = text.offsetByCodePoints(i, 1)) {
            int c = text.codePointAt(i);
            used += c < 0x80 ? 1 : c < 0x800 ? 2 : c < 0x10000 ? 3 : 4;
            if (used > most) return text.substring(0, i);
        }
        return text;
    }

    static String cut(String text) {
        return ChatText.cut(text, LONGEST);
    }

    /** MyMemory's HTML entities (&amp;, &quot;, &#39;, &#x27;…) as their characters. */
    static String unescape(String text) {
        if (text.indexOf('&') < 0) return text;
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int end = c == '&' ? text.indexOf(';', i) : -1;
            String entity = end > i && end - i <= 10 ? text.substring(i + 1, end) : null;
            String plain = entity == null ? null : entity(entity);
            if (plain == null) {
                out.append(c);
            } else {
                out.append(plain);
                i = end;
            }
        }
        return out.toString();
    }

    private static String entity(String name) {
        switch (name) {
            case "amp": return "&";
            case "quot": return "\"";
            case "apos": return "'";
            case "lt": return "<";
            case "gt": return ">";
            default:
                try {
                    if (name.startsWith("#x") || name.startsWith("#X")) return new String(Character.toChars(Integer.parseInt(name.substring(2), 16)));
                    if (name.startsWith("#")) return new String(Character.toChars(Integer.parseInt(name.substring(1))));
                } catch (IllegalArgumentException notANumber) {
                    return null;
                }
                return null;
        }
    }
}

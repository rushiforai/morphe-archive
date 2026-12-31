package io.github.sabopura.violatv.chat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.icu.util.ULocale;
import android.os.LocaleList;
import android.util.SparseArray;
import android.view.textclassifier.TextClassificationManager;
import android.view.textclassifier.TextClassifier;
import android.view.textclassifier.TextLanguage;
import android.view.translation.TranslationCapability;
import android.view.translation.TranslationManager;
import android.view.translation.TranslationResponse;
import android.view.translation.TranslationResponseValue;
import android.view.translation.TranslationSpec;
import android.view.translation.Translator;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.function.Consumer;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Switches;

/** chat.translate's ways: telling a language, the phone's translation, MyMemory and DeepL, and reading their answers. */
public class TranslatorsTest {
    private final Context context = mock(Context.class);

    @Before
    public void fresh() {
        Translators.sdk = 37;
        Translators.waitMs = 200;
        Translators.Device.known = null;
        Translators.Device.TRANSLATORS.clear();
        Translators.clearSharedCache();
        Translators.IN_FLIGHT.clear();
    }

    @After
    public void back() {
        Translators.sdk = 0;
        Translators.waitMs = Translators.WAIT_MS;
        Translators.Device.known = null;
        Translators.Device.TRANSLATORS.clear();
        Translators.clearSharedCache();
        Translators.IN_FLIGHT.clear();
    }

    /** Runs [action] with the phone's main language [locale]. */
    private static void phoneIn(Locale locale, Runnable action) {
        Resources system = mock(Resources.class);
        Configuration configuration = mock(Configuration.class);
        LocaleList locales = mock(LocaleList.class);
        when(system.getConfiguration()).thenReturn(configuration);
        when(configuration.getLocales()).thenReturn(locales);
        when(locales.get(0)).thenReturn(locale);
        try (MockedStatic<Resources> resources = mockStatic(Resources.class)) {
            resources.when(Resources::getSystem).thenReturn(system);
            action.run();
        }
    }

    @Test
    public void thePhonesLanguageIsItsMainOneAndChineseKeepsItsScript() {
        phoneIn(Locale.JAPAN, () -> assertEquals("ja", Translators.phoneLanguage()));
        assertEquals("en", Translators.tagOf(null));
        assertEquals("en", Translators.tagOf(new Locale("")));
        assertEquals("zh-Hant", Translators.tagOf(Locale.TRADITIONAL_CHINESE));
        assertEquals("zh-Hans", Translators.tagOf(Locale.SIMPLIFIED_CHINESE));
        assertEquals("zh-Hant", Translators.tagOf(new Locale.Builder().setLanguage("zh").setScript("Hant").build()));
        assertEquals("zh-Hant", Translators.tagOf(new Locale("zh", "HK")));
        assertEquals("zh-Hant", Translators.tagOf(new Locale("zh", "MO")));
        assertTrue(Translators.sameLanguage("zh-Hans", "zh"));
        assertTrue(Translators.sameLanguage("EN", "en-US"));
        assertFalse(Translators.sameLanguage("ja", "ko"));
        assertFalse(Translators.sameLanguage(null, "ja"));
        assertFalse(Translators.sameLanguage("ja", null));
    }

    @Test
    public void theLettersTellALanguageWhereAScriptBelongsToOne() {
        assertEquals("ja", Translators.script("今日はいい天気")[0]);
        assertEquals("ko", Translators.script("안녕하세요")[0]);
        assertEquals("zh", Translators.script("你好世界")[0]);
        assertEquals("th", Translators.script("สวัสดี")[0]);
        assertEquals("el", Translators.script("γεια")[0]);
        assertEquals("he", Translators.script("שלום")[0]);
        assertEquals("ar", Translators.script("مرحبا")[0]);
        assertEquals("hi", Translators.script("नमस्ते")[0]);
        assertNull(Translators.script("hola amigos"));
        assertNull(Translators.script("привет"));
        assertNull(Translators.script("123 !!"));
        assertNull(Translators.script("abc 你"));
    }

    private TextClassifier classifier() {
        TextClassificationManager manager = mock(TextClassificationManager.class);
        TextClassifier classifier = mock(TextClassifier.class);
        when(context.getSystemService(TextClassificationManager.class)).thenReturn(manager);
        when(manager.getTextClassifier()).thenReturn(classifier);
        return classifier;
    }

    @Test
    public void thePhonesClassifierTellsTheLanguageWhenItIsSure() {
        TextClassifier classifier = classifier();
        TextLanguage spanish = mock(TextLanguage.class);
        ULocale es = mock(ULocale.class);
        when(es.toLocale()).thenReturn(new Locale("es"));
        when(spanish.getLocaleHypothesisCount()).thenReturn(1);
        when(spanish.getLocale(0)).thenReturn(es);
        when(spanish.getConfidenceScore(es)).thenReturn(0.9f);
        when(classifier.detectLanguage(any())).thenReturn(spanish);
        assertEquals("es", Translators.detect(context, "hola amigos")[0]);
        when(spanish.getConfidenceScore(es)).thenReturn(0.2f);
        assertNull(Translators.detect(context, "hola amigos"));
        assertEquals("ja", Translators.detect(context, "こんにちは")[0]);
        when(spanish.getLocale(0)).thenReturn(null);
        assertNull(Translators.classify(context, "hola"));
        when(spanish.getLocaleHypothesisCount()).thenReturn(0);
        assertNull(Translators.classify(context, "hola"));
        when(classifier.detectLanguage(any())).thenReturn(null);
        assertNull(Translators.classify(context, "hola"));
    }

    @Test
    public void withoutAClassifierOnlyTheLettersTell() {
        assertNull(Translators.classify(null, "hola"));
        when(context.getSystemService(TextClassificationManager.class)).thenReturn(null);
        assertNull(Translators.classify(context, "hola"));
        TextClassificationManager manager = mock(TextClassificationManager.class);
        when(context.getSystemService(TextClassificationManager.class)).thenReturn(manager);
        assertNull(Translators.classify(context, "hola"));
        when(manager.getTextClassifier()).thenReturn(TextClassifier.NO_OP);
        Translators.classify(context, "hola");
        Translators.sdk = 28;
        assertNull(Translators.classify(context, "hola"));
    }

    private static TranslationCapability capability(String from, String to, int state) {
        TranslationCapability capability = mock(TranslationCapability.class);
        TranslationSpec source = mock(TranslationSpec.class), target = mock(TranslationSpec.class);
        ULocale sourceLocale = mock(ULocale.class), targetLocale = mock(ULocale.class);
        when(sourceLocale.toLanguageTag()).thenReturn(from);
        when(targetLocale.toLanguageTag()).thenReturn(to);
        when(source.getLocale()).thenReturn(sourceLocale);
        when(target.getLocale()).thenReturn(targetLocale);
        when(capability.getSourceSpec()).thenReturn(source);
        when(capability.getTargetSpec()).thenReturn(target);
        when(capability.getState()).thenReturn(state);
        return capability;
    }

    private TranslationManager manager(TranslationCapability... capabilities) {
        TranslationManager manager = mock(TranslationManager.class);
        when(context.getSystemService(TranslationManager.class)).thenReturn(manager);
        when(manager.getOnDeviceTranslationCapabilities(anyInt(), anyInt())).thenReturn(new HashSet<>(Arrays.asList(capabilities)));
        return manager;
    }

    @Test
    public void thePhoneTellsWhetherItTranslatesAndHowManyLanguages() {
        assertEquals(Translators.NO_SERVICE, Translators.phone(context));
        Translators.Device.known = null;
        manager(capability("es", "ja", TranslationCapability.STATE_ON_DEVICE), capability("en", "ja", TranslationCapability.STATE_AVAILABLE_TO_DOWNLOAD),
                capability("es", "en", TranslationCapability.STATE_ON_DEVICE), capability("ko", "ja", TranslationCapability.STATE_NOT_AVAILABLE));
        assertEquals(Translators.READY, Translators.phone(context));
        assertTrue(Arrays.equals(new int[] {1, 2}, Translators.phoneLanguages(context, "ja")));
        assertTrue(Arrays.equals(new int[] {1, 1}, Translators.phoneLanguages(context, "en")));
        android.app.PendingIntent page = mock(android.app.PendingIntent.class);
        when(context.getSystemService(TranslationManager.class).getOnDeviceTranslationSettingsActivityIntent()).thenReturn(page);
        assertEquals(page, Translators.phoneSettings(context));
        Translators.Device.known = null;
        when(context.getSystemService(TranslationManager.class).getOnDeviceTranslationCapabilities(anyInt(), anyInt())).thenReturn(null);
        assertEquals(Translators.NO_SERVICE, Translators.phone(context));
        Translators.sdk = 30;
        assertEquals(Translators.OLD_ANDROID, Translators.phone(context));
        assertTrue(Arrays.equals(new int[] {0, 0}, Translators.phoneLanguages(context, "ja")));
        assertNull(Translators.phoneSettings(context));
        Translators.sdk = 37;
        when(context.getSystemService(TranslationManager.class)).thenReturn(null);
        assertNull(Translators.phoneSettings(context));
        Translators.sdk = 30;
        assertEquals(Translators.UNAVAILABLE, Translators.onPhone(context, "hola", "es", "ja").state);
    }

    /** A translator that answers [response] (null: never). */
    private Translator translator(TranslationManager manager, TranslationResponse response) {
        Translator translator = mock(Translator.class);
        doAnswer(call -> {
            Consumer<Translator> made = call.getArgument(2);
            made.accept(translator);
            return null;
        }).when(manager).createOnDeviceTranslator(any(), any(), any());
        doAnswer(call -> {
            if (response != null) ((Consumer<TranslationResponse>) call.getArgument(3)).accept(response);
            return null;
        }).when(translator).translate(any(), any(), any(), any());
        return translator;
    }

    private static TranslationResponse response(int status, CharSequence text) {
        TranslationResponse response = mock(TranslationResponse.class);
        when(response.getTranslationStatus()).thenReturn(status);
        SparseArray<TranslationResponseValue> values = mock(SparseArray.class);
        TranslationResponseValue value = mock(TranslationResponseValue.class);
        when(value.getText()).thenReturn(text);
        when(values.size()).thenReturn(text == null ? 0 : 1);
        when(values.valueAt(0)).thenReturn(value);
        when(response.getTranslationResponseValues()).thenReturn(values);
        return response;
    }

    @Test
    public void thePhoneTranslatesAPairItOffersWithOneTranslatorKept() {
        TranslationManager manager = manager(capability("es", "ja", TranslationCapability.STATE_ON_DEVICE));
        Translator translator = translator(manager, response(TranslationResponse.TRANSLATION_STATUS_SUCCESS, " いいプレイ "));
        Translators.Answer answer = Translators.onPhone(context, "buena jugada", "es", "ja");
        assertEquals(Translators.DONE, answer.state);
        assertEquals("いいプレイ", answer.text);
        assertEquals("es", answer.from);
        Translators.onPhone(context, "otra", "es", "ja");
        verify(manager, times(1)).createOnDeviceTranslator(any(), any(), any());
        // Repeat identical call hits shared cache without invoking native translator again.
        assertEquals("いいプレイ", Translators.onPhone(context, "buena jugada", "es", "ja").text);
        verify(translator, times(2)).translate(any(), any(), any(), any());
        when(translator.isDestroyed()).thenReturn(true);
        Translators.onPhone(context, "otra vez", "es", "ja");
        verify(manager, times(2)).createOnDeviceTranslator(any(), any(), any());
        assertEquals(Translators.UNAVAILABLE, Translators.onPhone(context, "hello", "en", "ja").state);
        assertEquals(Translators.UNAVAILABLE, Translators.onPhone(context, "hello", null, "ja").state);
        Translators.Device.forget();
        verify(translator).destroy();
        assertTrue(Translators.Device.TRANSLATORS.isEmpty());
    }

    @Test
    public void theOldestTranslatorGoesWhenMorePairsAreKept() {
        TranslationManager manager = manager(capability("es", "ja", 3), capability("fr", "ja", 3), capability("de", "ja", 3),
                capability("it", "ja", 3), capability("pt", "ja", 3));
        Translator translator = translator(manager, response(TranslationResponse.TRANSLATION_STATUS_SUCCESS, "訳"));
        for (String from : new String[] {"es", "fr", "de", "it", "pt"}) Translators.onPhone(context, "x", from, "ja");
        assertEquals(Translators.Device.KEPT, Translators.Device.TRANSLATORS.size());
        verify(translator).destroy();
    }

    @Test
    public void aTranslationThatFailsOrNeverComesIsAFailure() {
        TranslationManager manager = manager(capability("es", "ja", TranslationCapability.STATE_ON_DEVICE));
        translator(manager, response(TranslationResponse.TRANSLATION_STATUS_UNKNOWN_ERROR, "x"));
        assertEquals(Translators.FAILED, Translators.onPhone(context, "hola", "es", "ja").state);
        Translators.Device.TRANSLATORS.clear();
        translator(manager, response(TranslationResponse.TRANSLATION_STATUS_SUCCESS, null));
        assertEquals(Translators.FAILED, Translators.onPhone(context, "hola", "es", "ja").state);
        Translators.Device.TRANSLATORS.clear();
        translator(manager, response(TranslationResponse.TRANSLATION_STATUS_SUCCESS, "  "));
        assertEquals(Translators.FAILED, Translators.onPhone(context, "hola", "es", "ja").state);
        assertEquals(Translators.FAILED, Translators.Device.read(null, "es").state);
        TranslationResponse empty = response(TranslationResponse.TRANSLATION_STATUS_SUCCESS, "x");
        when(empty.getTranslationResponseValues()).thenReturn(null);
        assertEquals(Translators.FAILED, Translators.Device.read(empty, "es").state);
        Translators.Device.TRANSLATORS.clear();
        translator(manager, null);
        Translators.waitMs = 10;
        assertEquals(Translators.FAILED, Translators.onPhone(context, "hola", "es", "ja").state);
    }

    @Test
    public void aPhoneThatMakesNoTranslatorTranslatesNothing() {
        TranslationManager manager = manager(capability("es", "ja", TranslationCapability.STATE_ON_DEVICE));
        doAnswer(call -> {
            ((Consumer<Translator>) call.getArgument(2)).accept(null);
            return null;
        }).when(manager).createOnDeviceTranslator(any(), any(), any());
        assertEquals(Translators.UNAVAILABLE, Translators.onPhone(context, "hola", "es", "ja").state);
        Translators.Device.known = Collections.singleton(capability("es", "ja", TranslationCapability.STATE_ON_DEVICE));
        Translators.Device.knownAt = System.currentTimeMillis();
        when(context.getSystemService(TranslationManager.class)).thenReturn(null);
        assertEquals(Translators.UNAVAILABLE, Translators.onPhone(context, "hola", "es", "ja").state);
        Translators.Device.known = null;
        assertTrue(Translators.Device.capabilities(null).isEmpty());
    }

    @Test
    public void anInterruptedWaitEnds() {
        Thread.currentThread().interrupt();
        assertFalse(Translators.await(new java.util.concurrent.CountDownLatch(1)));
        assertTrue(Thread.interrupted());
    }

    /** A connection that answers [status] with [body]. */
    private static HttpURLConnection answering(int status, String body) throws IOException {
        HttpURLConnection connection = mock(HttpURLConnection.class);
        when(connection.getResponseCode()).thenReturn(status);
        when(connection.getInputStream()).thenReturn(new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8)));
        when(connection.getOutputStream()).thenReturn(new ByteArrayOutputStream());
        return connection;
    }

    private interface Body {
        void run() throws IOException;
    }

    /** Runs [body] with every connection [connection]; the URLs opened go to [opened]. */
    private static void connecting(HttpURLConnection connection, java.util.List<String> opened, Body body) throws IOException {
        try (MockedStatic<Translators> translators = mockStatic(Translators.class, CALLS_REAL_METHODS)) {
            translators.when(() -> Translators.open(anyString())).thenAnswer(call -> {
                opened.add(call.getArgument(0));
                return connection;
            });
            body.run();
        }
    }

    @Test
    public void speechTranslationsDoNotLeakIntoTheSharedChatCache() throws Exception {
        java.util.List<String> opened = new java.util.ArrayList<>();
        Translators.remember("google", null, "ja", "chat", new Translators.Answer(Translators.DONE, "会話", "en"));
        connecting(answering(200, "[[[\"字幕\",\"speech\"]],null,\"en\"]"), opened, () ->
                assertEquals("字幕", Translators.caption(context, "speech", "en", "ja", "google", "").text));
        connecting(answering(200, "{\"responseData\":{\"translatedText\":\"発話\"},\"responseStatus\":200}"), opened, () ->
                assertEquals("発話", Translators.caption(context, "spoken", "en", "ja", "mymemory", "").text));
        HttpURLConnection deepl = answering(200, "{\"translations\":[{\"detected_source_language\":\"EN\",\"text\":\"声\"}]}");
        phoneIn(Locale.JAPAN, () -> {
            try {
                connecting(deepl, opened, () ->
                        assertEquals("声", Translators.caption(context, "voice", "en", "ja", "deepl", " k:fx ").text));
            } catch (IOException unexpected) {
                throw new AssertionError(unexpected);
            }
        });
        verify(deepl).setRequestProperty("Authorization", "DeepL-Auth-Key k:fx");
        assertEquals(Translators.BAD_KEY, Translators.caption(context, "x", "en", "ja", "deepl", "").state);
        assertEquals(Translators.UNAVAILABLE, Translators.caption(context, "x", null, "ja", "mymemory", "").state);
        assertEquals(Translators.UNAVAILABLE, Translators.caption(context, "x", null, "ja", "device", "").state);
        try (MockedStatic<Translators.Device> phone = mockStatic(Translators.Device.class)) {
            phone.when(() -> Translators.Device.translate(context, "local", "en", "ja"))
                    .thenReturn(new Translators.Answer(Translators.DONE, "端末", "en"));
            Translators.sdk = 30;
            assertEquals(Translators.UNAVAILABLE, Translators.caption(context, "local", "en", "ja", "device", "").state);
            Translators.sdk = 31;
            assertEquals("端末", Translators.caption(context, "local", "en", "ja", "device", "").text);
        }
        assertNull(Translators.cached("google", "ja", "speech"));
        assertNull(Translators.cached("mymemory", "en", "ja", "spoken"));
        assertNull(Translators.cached("deepl", "ja", "voice"));
        assertNull(Translators.cached("device", "en", "ja", "local"));
        assertEquals("会話", Translators.cached("google", "ja", "chat").text);
    }

    @Test
    public void googleTranslateIsSentTheWordsAndReadsMultiSentenceAnswers() throws IOException {
        java.util.List<String> opened = new java.util.ArrayList<>();
        HttpURLConnection ok = answering(200, "[[[\"最初の文。\",\"First.\",null,null,10],[\"二文目！\",\"Second!\",null,null,10]],null,\"en\"]");
        connecting(ok, opened, () -> {
            Translators.Answer answer = Translators.google("First. Second!", "ja");
            assertEquals(Translators.DONE, answer.state);
            assertEquals("最初の文。二文目！", answer.text);
            assertEquals("en", answer.from);
        });
        assertEquals(Translators.GOOGLE + "?client=gtx&sl=auto&tl=ja&dt=t&q=First.+Second%21", opened.get(0));
        verify(ok).setRequestProperty("User-Agent", "Mozilla/5.0");
        connecting(answering(429, ""), opened, () -> assertEquals(Translators.OUT, Translators.google("hola", "ja").state));
        connecting(answering(500, ""), opened, () -> assertEquals(Translators.FAILED, Translators.google("hola", "ja").state));
        assertEquals(Translators.SAME, Translators.readGoogle("[[[\"おはよう\",\"おはよう\"]],null,\"ja\"]", "ja").state);
        assertEquals(Translators.DONE, Translators.readGoogle("[[[\"いいプレイ\",\"nice play\"],[null,\"\"],\"skip\"],null,null]", "ja").text.equals("いいプレイ") ? Translators.DONE : Translators.FAILED);
        assertEquals(Translators.FAILED, Translators.readGoogle("[[[\"  \",\"x\"]],null,\"en\"]", "ja").state);
        assertEquals(Translators.FAILED, Translators.readGoogle("[null,null,\"\"]", "ja").state);
        assertEquals(Translators.FAILED, Translators.readGoogle("not json", "ja").state);
        assertEquals("zh-TW", Translators.googleTarget("zh-Hant"));
        assertEquals("zh-CN", Translators.googleTarget("zh-Hans"));
        assertEquals("ja", Translators.googleTarget("ja"));
    }

    @Test
    public void myMemoryIsSentTheWordsAndTheirLanguage() throws IOException {
        java.util.List<String> opened = new java.util.ArrayList<>();
        connecting(answering(200, "{\"responseData\":{\"translatedText\":\"いいプレイ\"},\"responseStatus\":200}"), opened, () -> {
            Translators.Answer answer = Translators.myMemory("buena jugada", "es-ES", "ja");
            assertEquals(Translators.DONE, answer.state);
            assertEquals("いいプレイ", answer.text);
        });
        assertEquals(Translators.MYMEMORY + "?q=buena+jugada&langpair=es%7Cja", opened.get(0));
        connecting(answering(429, ""), opened, () -> assertEquals(Translators.OUT, Translators.myMemory("hola", "es", "ja").state));
        connecting(answering(500, ""), opened, () -> assertEquals(Translators.FAILED, Translators.myMemory("hola", "es", "ja").state));
        assertEquals(Translators.UNAVAILABLE, Translators.myMemory("hola", null, "ja").state);
    }

    @Test
    public void myMemorysAnswersAreReadWithTheirLimitAndEntities() {
        assertEquals(Translators.OUT, Translators.readMyMemory("{\"quotaFinished\":true}", "es").state);
        assertEquals(Translators.OUT, Translators.readMyMemory("{\"responseStatus\":429}", "es").state);
        assertEquals(Translators.OUT, Translators.readMyMemory("{\"responseData\":{\"translatedText\":\"MYMEMORY WARNING: YOU USED ALL\"}}", "es").state);
        assertEquals(Translators.FAILED, Translators.readMyMemory("{\"responseStatus\":403,\"responseData\":{\"translatedText\":\"x\"}}", "es").state);
        assertEquals(Translators.FAILED, Translators.readMyMemory("{\"responseStatus\":500}", "es").state);
        assertEquals(Translators.FAILED, Translators.readMyMemory("{\"responseData\":{\"translatedText\":\" \"}}", "es").state);
        assertEquals(Translators.FAILED, Translators.readMyMemory("{\"responseData\":{}}", "es").state);
        assertEquals(Translators.FAILED, Translators.readMyMemory("not json", "es").state);
        assertEquals("It's \"good\" & <fine> é ' ' &bogus; &#zz; &", Translators.readMyMemory(
                "{\"responseData\":{\"translatedText\":\"It&#39;s &quot;good&quot; &amp; &lt;fine&gt; &#xE9; &apos; &#X27; &bogus; &#zz; &\"}}", "es").text);
    }

    @Test
    public void deepLIsSentTheWordsWithTheKeyToItsHost() throws IOException {
        java.util.List<String> opened = new java.util.ArrayList<>();
        HttpURLConnection free = answering(200, "{\"translations\":[{\"detected_source_language\":\"ES\",\"text\":\"いいプレイ\"}]}");
        phoneIn(Locale.JAPAN, () -> {
            try {
                connecting(free, opened, () -> {
                    Translators.Answer answer = Translators.deepL("buena jugada", "ja", " abc:fx ");
                    assertEquals(Translators.DONE, answer.state);
                    assertEquals("いいプレイ", answer.text);
                    assertEquals("es", answer.from);
                });
                connecting(answering(456, ""), opened, () -> assertEquals(Translators.OUT, Translators.deepL("hola", "ja", "pro-key").state));
                connecting(answering(403, ""), opened, () -> assertEquals(Translators.BAD_KEY, Translators.deepL("hola", "ja", "pro-key").state));
                connecting(answering(401, ""), opened, () -> assertEquals(Translators.BAD_KEY, Translators.deepL("hola", "ja", "pro-key").state));
                connecting(answering(500, ""), opened, () -> assertEquals(Translators.FAILED, Translators.deepL("hola", "ja", "pro-key").state));
            } catch (IOException unexpected) {
                throw new AssertionError(unexpected);
            }
        });
        assertEquals(Translators.DEEPL_FREE, opened.get(0));
        assertEquals(Translators.DEEPL_PRO, opened.get(1));
        verify(free).setRequestProperty("Authorization", "DeepL-Auth-Key abc:fx");
        assertEquals(Translators.BAD_KEY, Translators.deepL("hola", "ja", null).state);
        assertEquals(Translators.BAD_KEY, Translators.deepL("hola", "ja", "  ").state);
    }

    @Test
    public void deepLsAnswersAreReadAndItsTargetsNamed() {
        assertEquals(Translators.SAME, Translators.readDeepL("{\"translations\":[{\"detected_source_language\":\"JA\",\"text\":\"x\"}]}", "ja").state);
        assertEquals(Translators.FAILED, Translators.readDeepL("{\"translations\":[{\"detected_source_language\":\"\",\"text\":\"\"}]}", "ja").state);
        assertEquals(Translators.FAILED, Translators.readDeepL("{\"translations\":[]}", "ja").state);
        assertEquals(Translators.FAILED, Translators.readDeepL("{}", "ja").state);
        assertEquals(Translators.FAILED, Translators.readDeepL("[", "ja").state);
        phoneIn(Locale.UK, () -> assertEquals("EN-GB", Translators.deepLTarget("en")));
        phoneIn(Locale.US, () -> assertEquals("EN-US", Translators.deepLTarget("en")));
        phoneIn(new Locale("pt", "PT"), () -> assertEquals("PT-PT", Translators.deepLTarget("pt")));
        phoneIn(new Locale("pt", "BR"), () -> assertEquals("PT-BR", Translators.deepLTarget("pt")));
        phoneIn(Locale.TAIWAN, () -> assertEquals("ZH-HANT", Translators.deepLTarget("zh-Hant")));
        phoneIn(Locale.CHINA, () -> assertEquals("ZH-HANS", Translators.deepLTarget("zh-Hans")));
        phoneIn(null, () -> assertEquals("JA", Translators.deepLTarget("ja")));
    }

    @Test
    public void answersAreReadWithinTheirSizeAndTime() throws IOException {
        HttpURLConnection connection = mock(HttpURLConnection.class);
        when(connection.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[Translators.MOST + 10]));
        try {
            Translators.read(connection);
            fail("an answer too large was read");
        } catch (IOException tooLarge) {
            assertTrue(tooLarge.getMessage().contains("larger"));
        }
        Translators.waitMs = -1;
        when(connection.getInputStream()).thenReturn(new ByteArrayInputStream("ok".getBytes(StandardCharsets.UTF_8)));
        try {
            Translators.read(connection);
            fail("a slow answer was read");
        } catch (IOException slow) {
            assertTrue(slow.getMessage().contains("slowly"));
        }
        Translators.waitMs = 200;
        HttpURLConnection opened = Translators.open("https://api.mymemory.translated.net/get");
        assertEquals(200, opened.getConnectTimeout());
        assertEquals(200, opened.getReadTimeout());
        assertFalse(opened.getUseCaches());
    }

    @Test
    public void aTextIsCutAtWholeCharactersAndTranslationsAtTheirLongest() {
        assertEquals("ab", Translators.bytes("ab", 500));
        assertEquals("aé", Translators.bytes("aéb", 3));
        assertEquals("あ", Translators.bytes("あい", 5));
        assertEquals("", Translators.bytes("😀", 3));
        assertEquals("aй", Translators.bytes("aйb", 3));
        StringBuilder longText = new StringBuilder();
        for (int i = 0; i < Translators.LONGEST + 5; i++) longText.append('x');
        assertEquals(Translators.LONGEST, Translators.cut(longText.toString()).length());
        // Never between the halves of an emoji at the cut (QA 1.1.0, R2-20; Q6-V10: a plain substring here passed every test).
        StringBuilder emoji = new StringBuilder();
        for (int i = 0; i < Translators.LONGEST - 1; i++) emoji.append('x');
        String cutEmoji = Translators.cut(emoji.append("😀😀").toString());
        assertEquals(Translators.LONGEST - 1, cutEmoji.length());
        assertSame("plain", Translators.unescape("plain"));
    }

    @Test
    public void activeTranslatorsCloseOnlyAfterInFlightCallsComplete() throws Exception {
        TranslationManager manager = manager(
                capability("es", "ja", TranslationCapability.STATE_ON_DEVICE),
                capability("fr", "ja", TranslationCapability.STATE_ON_DEVICE),
                capability("de", "ja", TranslationCapability.STATE_ON_DEVICE),
                capability("it", "ja", TranslationCapability.STATE_ON_DEVICE),
                capability("pt", "ja", TranslationCapability.STATE_ON_DEVICE));
        Translator esTranslator = mock(Translator.class);
        Translator otherTranslator = mock(Translator.class);
        java.util.concurrent.atomic.AtomicInteger created = new java.util.concurrent.atomic.AtomicInteger();
        doAnswer(call -> {
            Consumer<Translator> made = call.getArgument(2);
            made.accept(created.getAndIncrement() == 0 ? esTranslator : otherTranslator);
            return null;
        }).when(manager).createOnDeviceTranslator(any(), any(), any());

        java.util.concurrent.CountDownLatch esStarted = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch allowEsFinish = new java.util.concurrent.CountDownLatch(1);
        TranslationResponse okResp = response(TranslationResponse.TRANSLATION_STATUS_SUCCESS, "訳文");
        doAnswer(call -> {
            esStarted.countDown();
            allowEsFinish.await(2, java.util.concurrent.TimeUnit.SECONDS);
            ((Consumer<TranslationResponse>) call.getArgument(3)).accept(okResp);
            return null;
        }).when(esTranslator).translate(any(), any(), any(), any());
        doAnswer(call -> {
            ((Consumer<TranslationResponse>) call.getArgument(3)).accept(okResp);
            return null;
        }).when(otherTranslator).translate(any(), any(), any(), any());

        Translators.waitMs = 2000;
        java.util.concurrent.atomic.AtomicReference<Translators.Answer> esResult = new java.util.concurrent.atomic.AtomicReference<>();
        Thread worker = new Thread(() -> esResult.set(Translators.onPhone(context, "slow text", "es", "ja")));
        worker.start();
        assertTrue(esStarted.await(2, java.util.concurrent.TimeUnit.SECONDS));

        // Evict "es>ja" by inserting 4 other pairs while esTranslator is actively translating!
        for (String from : new String[] {"fr", "de", "it", "pt"}) {
            assertEquals(Translators.DONE, Translators.onPhone(context, "fast " + from, from, "ja").state);
        }
        verify(esTranslator, org.mockito.Mockito.never()).destroy();

        // Once the in-flight translate completes, release() closes the evicted translator immediately.
        allowEsFinish.countDown();
        worker.join(2000);
        assertEquals(Translators.DONE, esResult.get().state);
        verify(esTranslator, times(1)).destroy();

        // Also test forget() while a translator is actively in-flight, and DeadObjectException from destroy() outside lock.
        Translators.clearSharedCache();
        Translators.Device.TRANSLATORS.clear();
        created.set(0);
        Translator activeForget = mock(Translator.class);
        org.mockito.Mockito.doThrow(new RuntimeException("DeadObjectException")).when(activeForget).destroy();
        doAnswer(call -> {
            ((Consumer<Translator>) call.getArgument(2)).accept(activeForget);
            return null;
        }).when(manager).createOnDeviceTranslator(any(), any(), any());
        java.util.concurrent.CountDownLatch fStarted = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch fFinish = new java.util.concurrent.CountDownLatch(1);
        doAnswer(call -> {
            fStarted.countDown();
            fFinish.await(2, java.util.concurrent.TimeUnit.SECONDS);
            ((Consumer<TranslationResponse>) call.getArgument(3)).accept(okResp);
            return null;
        }).when(activeForget).translate(any(), any(), any(), any());

        Thread worker2 = new Thread(() -> Translators.onPhone(context, "forget mid flight", "es", "ja"));
        worker2.start();
        assertTrue(fStarted.await(2, java.util.concurrent.TimeUnit.SECONDS));
        Translators.Device.forget();
        verify(activeForget, org.mockito.Mockito.never()).destroy();
        fFinish.countDown();
        worker2.join(2000);
        verify(activeForget, times(1)).destroy();

        // createOnDeviceTranslator runs outside Device.class lock (so forget()/capabilities() never block on 8s Binder stall),
        // late callback after timeout destroys the late Translator immediately, and concurrent pair creation deduplicates!
        Translators.clearSharedCache();
        Translators.Device.TRANSLATORS.clear();
        java.util.concurrent.atomic.AtomicReference<Consumer<Translator>> pendingCreate = new java.util.concurrent.atomic.AtomicReference<>();
        java.util.concurrent.CountDownLatch inCreate = new java.util.concurrent.CountDownLatch(1);
        doAnswer(call -> {
            pendingCreate.set(call.getArgument(2));
            inCreate.countDown();
            return null;
        }).when(manager).createOnDeviceTranslator(any(), any(), any());
        Translators.waitMs = 30;
        Thread slowCreate = new Thread(() -> Translators.onPhone(context, "stall", "es", "ja"));
        slowCreate.start();
        assertTrue(inCreate.await(2, java.util.concurrent.TimeUnit.SECONDS));
        // While slowCreate is waiting in await(done), Device.forget() runs immediately without blocking on Device.class!
        Translators.Device.forget();
        slowCreate.join(2000);
        Translator lateDelivered = mock(Translator.class);
        pendingCreate.get().accept(lateDelivered);
        verify(lateDelivered, times(1)).destroy();

        // Interrupted thread after callback synchronously delivered a Translator destroys it immediately and returns UNAVAILABLE.
        Translators.waitMs = 200;
        Translator syncOnInterrupt = mock(Translator.class);
        doAnswer(call -> {
            ((Consumer<Translator>) call.getArgument(2)).accept(syncOnInterrupt);
            Thread.currentThread().interrupt();
            return null;
        }).when(manager).createOnDeviceTranslator(any(), any(), any());
        assertEquals(Translators.UNAVAILABLE, Translators.onPhone(context, "interrupted create", "es", "ja").state);
        assertTrue("await(done) restores thread interrupt flag", Thread.interrupted());
        verify(syncOnInterrupt, times(1)).destroy();

        // Concurrent acquire() of the same pair for two different texts reuses the winning Holder and destroys the losing duplicate.
        Translators.clearSharedCache();
        Translators.Device.TRANSLATORS.clear();
        java.util.concurrent.CountDownLatch bothCreating = new java.util.concurrent.CountDownLatch(2);
        java.util.concurrent.CountDownLatch releaseCreate = new java.util.concurrent.CountDownLatch(1);
        Translator dup1 = mock(Translator.class);
        Translator dup2 = mock(Translator.class);
        java.util.concurrent.atomic.AtomicInteger dupIdx = new java.util.concurrent.atomic.AtomicInteger();
        doAnswer(call -> {
            Translator t = dupIdx.getAndIncrement() == 0 ? dup1 : dup2;
            bothCreating.countDown();
            releaseCreate.await(2, java.util.concurrent.TimeUnit.SECONDS);
            ((Consumer<Translator>) call.getArgument(2)).accept(t);
            return null;
        }).when(manager).createOnDeviceTranslator(any(), any(), any());
        doAnswer(call -> {
            ((Consumer<TranslationResponse>) call.getArgument(3)).accept(okResp);
            return null;
        }).when(dup1).translate(any(), any(), any(), any());
        doAnswer(call -> {
            ((Consumer<TranslationResponse>) call.getArgument(3)).accept(okResp);
            return null;
        }).when(dup2).translate(any(), any(), any(), any());
        Thread c1 = new Thread(() -> Translators.onPhone(context, "msg one", "es", "ja"));
        Thread c2 = new Thread(() -> Translators.onPhone(context, "msg two", "es", "ja"));
        c1.start();
        c2.start();
        assertTrue(bothCreating.await(2, java.util.concurrent.TimeUnit.SECONDS));
        releaseCreate.countDown();
        c1.join(2000);
        c2.join(2000);
        assertEquals(1, Translators.Device.TRANSLATORS.size());
    }

    @Test
    public void sharedCacheAndSingleflightDeduplicateConcurrentAndCrossCallerRequests() throws Exception {
        assertNull(Translators.cached(null, "ja", "hi"));
        assertNull(Translators.cached("google", null, "hi"));
        assertNull(Translators.cached("google", "ja", null));
        assertEquals("auto", Translators.canonicalSource(null));
        assertEquals("auto", Translators.canonicalSource("  "));
        assertEquals("es", Translators.canonicalSource("ES-MX"));
        assertEquals("zh-hant", Translators.canonicalTarget("zh_TW"));
        assertEquals("zh-hant", Translators.canonicalTarget("zh-Hant"));
        assertEquals("zh-hans", Translators.canonicalTarget("zh-CN"));
        assertEquals("zh-hans", Translators.canonicalTarget("zh-Hans"));

        // Explicit source languages ("en" vs "fr") never collide with each other or with "auto" in SHARED_CACHE.
        Translators.remember("mymemory", "en", "ja", "Pain", new Translators.Answer(Translators.DONE, "痛み", "en"));
        Translators.remember("mymemory", "fr", "ja", "Pain", new Translators.Answer(Translators.DONE, "パン", "fr"));
        assertNull(Translators.cached("mymemory", "ja", "Pain"));
        assertEquals("痛み", Translators.cached("mymemory", "en-US", "ja", "Pain").text);
        assertEquals("パン", Translators.cached("mymemory", "fr-FR", "ja", "Pain").text);

        // Concurrent DeepL flights with different API keys do not poison each other when one key is invalid (403 BAD_KEY).
        Translators.waitMs = 2000;
        java.util.concurrent.CountDownLatch badKeyStarted = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch finishBadKey = new java.util.concurrent.CountDownLatch(1);
        HttpURLConnection goodConn = answering(200, "{\"translations\":[{\"detected_source_language\":\"EN\",\"text\":\"成功\"}]}");
        java.util.concurrent.atomic.AtomicReference<Translators.Answer> badAns = new java.util.concurrent.atomic.AtomicReference<>();
        Thread badThread = new Thread(() -> {
            String badTag = Integer.toHexString("bad-key:fx".hashCode());
            Translators.Flight f = Translators.runShared("deepl", "ja", "hello key", null, badTag, () -> {
                badKeyStarted.countDown();
                try {
                    finishBadKey.await(2, java.util.concurrent.TimeUnit.SECONDS);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
                return new Translators.Answer(Translators.BAD_KEY, null, null);
            });
            badAns.set(f.answer);
        });
        badThread.start();
        assertTrue(badKeyStarted.await(2, java.util.concurrent.TimeUnit.SECONDS));
        try {
            phoneIn(Locale.JAPAN, () -> {
                try (MockedStatic<Translators> tr = mockStatic(Translators.class, CALLS_REAL_METHODS)) {
                    tr.when(() -> Translators.open(Translators.DEEPL_PRO)).thenReturn(goodConn);
                    Translators.Answer goodAns = Translators.deepL("hello key", "ja", "good-pro-key");
                    assertEquals(Translators.DONE, goodAns.state);
                    assertEquals("成功", goodAns.text);
                } catch (IOException unexpected) {
                    throw new AssertionError(unexpected);
                }
            });
        } finally {
            finishBadKey.countDown();
            badThread.join(2000);
        }
        assertEquals(Translators.BAD_KEY, badAns.get().state);

        // 8 concurrent callers for the exact same (service, target, text) issue only 1 underlying call.
        Translators.waitMs = 2000;
        java.util.concurrent.CountDownLatch entered = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch gate = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.atomic.AtomicInteger backendHits = new java.util.concurrent.atomic.AtomicInteger();
        int callers = 8;
        java.util.List<Thread> threads = new java.util.ArrayList<>();
        java.util.List<Translators.Answer> results = java.util.Collections.synchronizedList(new java.util.ArrayList<>());
        for (int i = 0; i < callers; i++) {
            final String target = (i % 2 == 0) ? "ja" : "JA-JP";
            Thread t = new Thread(() -> {
                Translators.Flight f = Translators.runShared("google", target, "LETS GO", null, () -> {
                    backendHits.incrementAndGet();
                    entered.countDown();
                    try {
                        gate.await(2, java.util.concurrent.TimeUnit.SECONDS);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    return new Translators.Answer(Translators.DONE, "行こう", "en");
                });
                results.add(f.answer);
            });
            threads.add(t);
            t.start();
        }
        assertTrue(entered.await(2, java.util.concurrent.TimeUnit.SECONDS));
        Thread.sleep(30);
        gate.countDown();
        for (Thread t : threads) t.join(2000);

        assertEquals(1, backendHits.get());
        assertEquals(callers, results.size());
        for (Translators.Answer ans : results) {
            assertEquals("行こう", ans.text);
        }
        assertEquals("行こう", Translators.cached("google", "ja", "LETS GO").text);

        // Follower timeout returns FAILED without hanging.
        Translators.waitMs = 15;
        java.util.concurrent.CountDownLatch leaderIn = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch leaderOut = new java.util.concurrent.CountDownLatch(1);
        Thread slowLeader = new Thread(() -> Translators.runShared("google", "ja", "slow_key", null, () -> {
            leaderIn.countDown();
            try {
                leaderOut.await(2, java.util.concurrent.TimeUnit.SECONDS);
            } catch (InterruptedException ignored) {
            }
            return null;
        }));
        slowLeader.start();
        assertTrue(leaderIn.await(2, java.util.concurrent.TimeUnit.SECONDS));
        Translators.Flight followerTimedOut = Translators.runShared("google", "ja", "slow_key", null, () -> null);
        assertEquals(Translators.FAILED, followerTimedOut.answer.state);
        leaderOut.countDown();
        slowLeader.join(2000);

        // Null answer fallback on onPhone / sharedIo and IOException propagation.
        Translators.waitMs = 200;
        try (MockedStatic<Translators.Device> dev = mockStatic(Translators.Device.class)) {
            dev.when(() -> Translators.Device.translate(any(), anyString(), anyString(), anyString())).thenReturn(null);
            assertEquals(Translators.FAILED, Translators.onPhone(context, "null_ans", "en", "ja").state);
        }
        try (MockedStatic<Translators> tr = mockStatic(Translators.class, CALLS_REAL_METHODS)) {
            tr.when(() -> Translators.open(anyString())).thenThrow(new IOException("boom io"));
            try {
                Translators.google("io_err", "ja");
                fail("expected IOException");
            } catch (IOException expected) {
                assertEquals("boom io", expected.getMessage());
            }
            tr.when(() -> Translators.readGoogle(anyString(), anyString())).thenReturn(null);
            HttpURLConnection okNull = answering(200, "[]");
            tr.when(() -> Translators.open(anyString())).thenReturn(okNull);
            assertEquals(Translators.FAILED, Translators.google("null_google", "ja").state);
        }

        // Bounded LRU eviction at SHARED_KEPT (512).
        Translators.clearSharedCache();
        for (int i = 0; i <= Translators.SHARED_KEPT; i++) {
            final int idx = i;
            Translators.runShared("google", "ja", "msg-" + idx, null,
                    () -> new Translators.Answer(Translators.SAME, null, "ja"));
        }
        assertEquals(Translators.SHARED_KEPT, Translators.SHARED_CACHE.size());
        assertNull(Translators.cached("google", "ja", "msg-0"));
        assertEquals(Translators.SAME, Translators.cached("google", "ja", "msg-" + Translators.SHARED_KEPT).state);
    }

    @Test
    public void sharedDeepLKeyResolvesOwnKeyFirstThenDeterministicFallback() {
        Switches.reset();
        try {
            assertNull(Translators.sharedDeepLKey(Features.LIST_CHAT_TRANSLATE_DEEPL_KEY));
            assertNull(Translators.sharedDeepLKey(Features.LIST_DANMAKU_TRANSLATE_DEEPL_KEY));
            assertNull(Translators.sharedDeepLKey(Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPL_KEY));

            // Blank or null entries are ignored
            Switches.list(Features.LIST_CHAT_TRANSLATE_DEEPL_KEY, (String) null, "   ");
            assertNull(Translators.sharedDeepLKey(Features.LIST_CHAT_TRANSLATE_DEEPL_KEY));

            // Key entered only in Live Captions works everywhere
            Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPL_KEY, "  cap-key:fx  ");
            assertEquals("cap-key:fx", Translators.sharedDeepLKey(Features.LIST_CHAT_TRANSLATE_DEEPL_KEY));
            assertEquals("cap-key:fx", Translators.sharedDeepLKey(Features.LIST_DANMAKU_TRANSLATE_DEEPL_KEY));
            assertEquals("cap-key:fx", Translators.sharedDeepLKey(Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPL_KEY));

            // Danmaku key precedes Live Captions when Chat looks for a fallback (CHAT -> DANMAKU -> LIVE_CAPTIONS)
            Switches.list(Features.LIST_DANMAKU_TRANSLATE_DEEPL_KEY, "dm-key:fx");
            assertEquals("dm-key:fx", Translators.sharedDeepLKey(Features.LIST_CHAT_TRANSLATE_DEEPL_KEY));
            assertEquals("dm-key:fx", Translators.sharedDeepLKey(Features.LIST_DANMAKU_TRANSLATE_DEEPL_KEY));
            assertEquals("cap-key:fx", Translators.sharedDeepLKey(Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPL_KEY));

            // Chat key precedes Danmaku when Live Captions looks for a fallback, while each feature's own key wins
            Switches.list(Features.LIST_CHAT_TRANSLATE_DEEPL_KEY, "chat-key:fx");
            assertEquals("chat-key:fx", Translators.sharedDeepLKey(Features.LIST_CHAT_TRANSLATE_DEEPL_KEY));
            assertEquals("dm-key:fx", Translators.sharedDeepLKey(Features.LIST_DANMAKU_TRANSLATE_DEEPL_KEY));
            assertEquals("cap-key:fx", Translators.sharedDeepLKey(Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPL_KEY));

            Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPL_KEY);
            assertEquals("chat-key:fx", Translators.sharedDeepLKey(Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPL_KEY));
        } finally {
            Switches.reset();
        }
    }
}

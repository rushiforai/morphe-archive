package io.github.sabopura.violatv.danmaku;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import io.github.sabopura.violatv.chat.Translators;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** Unit tests for DanmakuTranslate (language matching, emote preservation, caching, backoff, fallback, cancellation). */
public class DanmakuTranslateTest {
    private long now;

    @Before
    public void setUp() {
        Switches.reset();
        Switches.set(Features.DANMAKU_CHAT, true);
        Switches.set(Features.DANMAKU_TRANSLATE, true);
        DanmakuTranslate.SKIP.clear();
        Translators.clearSharedCache();
        DanmakuTranslate.generation.set(0);
        synchronized (DanmakuTranslate.PACE_LOCK) {
            DanmakuTranslate.nextRequestAt = 0;
            DanmakuTranslate.retryAfter = 0;
            DanmakuTranslate.backoffMs = DanmakuTranslate.MIN_BACKOFF_MS;
        }
        now = 10_000L;
        DanmakuTranslate.clock = () -> now;
        DanmakuTranslate.detectWorker = Runnable::run;
        DanmakuTranslate.translateWorker = Runnable::run;
        DanmakuTranslate.main = Runnable::run;
        DanmakuTranslate.online = ctx -> true;
        DanmakuTranslate.detector = (ctx, text) -> null;
        DanmakuTranslate.phoneLang = () -> "ja";
        DanmakuTranslate.backend = (ctx, text, from, target, service, key) ->
                new Translators.Answer(Translators.DONE, "translated:" + text, "en");
    }

    @After
    public void tearDown() {
        Switches.reset();
        DanmakuTranslate.SKIP.clear();
        Translators.clearSharedCache();
        DanmakuTranslate.detectWorker = DanmakuTranslate.OWN_DETECT;
        DanmakuTranslate.translateWorker = DanmakuTranslate.OWN_TRANSLATE;
        DanmakuTranslate.clock = android.os.SystemClock::elapsedRealtime;
        DanmakuTranslate.online = ctx -> ctx == null || io.github.sabopura.violatv.core.Retry.online(ctx);
        DanmakuTranslate.detector = Translators::detect;
        DanmakuTranslate.phoneLang = Translators::phoneLanguage;
        DanmakuTranslate.backend = DanmakuTranslate::callProvider;
        DanmakuTranslate.main = work -> new android.os.Handler(android.os.Looper.getMainLooper()).post(work);
    }

    private static Line textLine(String text) {
        Line line = new Line(false);
        line.piece(text, null);
        return line;
    }

    private static Line emoteWrappedLine() {
        Line line = new Line(true);
        line.piece("Wave", "https://cdn.7tv.app/emote/1/2x");
        line.piece(" hello world ", null);
        line.piece("Heart", "https://cdn.7tv.app/emote/2/2x");
        return line;
    }

    private static Layer activeLayer() throws Exception {
        Layer layer = mock(Layer.class);
        when(layer.shown()).thenReturn(true);
        when(layer.appContext()).thenReturn(null);
        java.lang.reflect.Field current = Danmaku.class.getDeclaredField("current");
        current.setAccessible(true);
        current.set(null, layer);
        return layer;
    }

    @Test
    public void skipsNonTranslatableMessages() {
        assertNull(DanmakuTranslate.extractText(textLine("😂😂")));
        assertNull(DanmakuTranslate.extractText(textLine("88888")));
        assertNull(DanmakuTranslate.extractText(textLine("https://example.com")));
        Line emoteOnly = new Line(true);
        emoteOnly.piece("Pog", "https://cdn.7tv.app/emote/1/2x");
        assertNull(DanmakuTranslate.extractText(emoteOnly));
        assertEquals("hello world", DanmakuTranslate.extractText(emoteWrappedLine()));
    }

    @Test
    public void matchesLanguagesAndSkipsExcludedOrSameLanguage() {
        assertTrue(DanmakuTranslate.languagesMatch("en", "EN-US"));
        assertTrue(DanmakuTranslate.languagesMatch("pt-BR", "pt"));
        assertTrue(DanmakuTranslate.languagesMatch("zh_TW", "zh-Hant"));
        assertTrue(DanmakuTranslate.languagesMatch("zh-CN", "zh-Hans"));
        assertFalse(DanmakuTranslate.languagesMatch("zh-TW", "zh-CN"));
        assertFalse(DanmakuTranslate.languagesMatch("en", "ja"));
        assertFalse(DanmakuTranslate.languagesMatch(null, "ja"));
        assertFalse(DanmakuTranslate.languagesMatch("", "ja"));

        assertTrue(DanmakuTranslate.isExcluded("ja", Arrays.asList("en", "ja")));
        assertTrue(DanmakuTranslate.isExcluded("zh-CN", Collections.singletonList("zh")));
        assertFalse(DanmakuTranslate.isExcluded("ko", Arrays.asList("en", "ja")));

        assertTrue(DanmakuTranslate.isTranslated("hello", new Translators.Answer(Translators.DONE, "こんにちは", "en"), "ja", Collections.emptyList()));
        assertTrue(DanmakuTranslate.isTranslated("hello", new Translators.Answer(Translators.DONE, "こんにちは", null), "ja", Collections.emptyList()));
        assertFalse(DanmakuTranslate.isTranslated("hello", null, "ja", Collections.emptyList()));
        assertFalse(DanmakuTranslate.isTranslated("hello", new Translators.Answer(Translators.FAILED, "x", "en"), "ja", Collections.emptyList()));
        assertFalse(DanmakuTranslate.isTranslated("hello", new Translators.Answer(Translators.DONE, null, "en"), "ja", Collections.emptyList()));
        assertFalse(DanmakuTranslate.isTranslated("hello", new Translators.Answer(Translators.DONE, "  ", "en"), "ja", Collections.emptyList()));
        assertFalse(DanmakuTranslate.isTranslated("hello", new Translators.Answer(Translators.DONE, "Hello", "en"), "ja", Collections.emptyList()));
        assertFalse(DanmakuTranslate.isTranslated("hello", new Translators.Answer(Translators.DONE, "Hi", "ja"), "ja", Collections.emptyList()));
        assertFalse(DanmakuTranslate.isTranslated("hello", new Translators.Answer(Translators.DONE, "こんにちは", "en"), "ja", Collections.singletonList("en")));
    }

    @Test
    public void formatsAllThreeStylesAndPreservesCustomEmotes() {
        Line orig = emoteWrappedLine();

        Line replaced = DanmakuTranslate.apply(orig, "こんにちは", DanmakuTranslate.REPLACE, "ja");
        assertEquals(4, replaced.texts.size());
        assertEquals("https://cdn.7tv.app/emote/1/2x", replaced.urls.get(0));
        assertEquals(" こんにちは", replaced.texts.get(1));
        assertEquals(" ", replaced.texts.get(2));
        assertEquals("https://cdn.7tv.app/emote/2/2x", replaced.urls.get(3));

        Line noLead = DanmakuTranslate.apply(textLine("hello"), "こんにちは", DanmakuTranslate.REPLACE, "ja");
        assertEquals(1, noLead.texts.size());
        assertEquals("こんにちは", noLead.texts.get(0));

        Line origFirstJa = DanmakuTranslate.apply(orig, "こんにちは", DanmakuTranslate.ORIGINAL_FIRST, "ja");
        assertEquals(" （こんにちは）", origFirstJa.texts.get(origFirstJa.texts.size() - 1));
        Line origFirstEn = DanmakuTranslate.apply(orig, "Hello", DanmakuTranslate.ORIGINAL_FIRST, "en");
        assertEquals(" (Hello)", origFirstEn.texts.get(origFirstEn.texts.size() - 1));

        Line transFirstJa = DanmakuTranslate.apply(orig, "こんにちは", DanmakuTranslate.TRANSLATED_FIRST, "ja");
        assertEquals("（こんにちは）", transFirstJa.texts.get(0));
        Line transFirstEn = DanmakuTranslate.apply(orig, "Hello", DanmakuTranslate.TRANSLATED_FIRST, "en");
        assertEquals("(Hello) ", transFirstEn.texts.get(0));

        Switches.choose(Features.CHOICE_DANMAKU_TRANSLATE_STYLE, DanmakuTranslate.REPLACE);
        assertEquals("ナイス", DanmakuTranslate.preview("nice", "ナイス", true));
        Switches.choose(Features.CHOICE_DANMAKU_TRANSLATE_STYLE, DanmakuTranslate.ORIGINAL_FIRST);
        assertEquals("nice （ナイス）", DanmakuTranslate.preview("nice", "ナイス", true));
        assertEquals("神回 (epic)", DanmakuTranslate.preview("神回", "epic", false));
        Switches.choose(Features.CHOICE_DANMAKU_TRANSLATE_STYLE, DanmakuTranslate.TRANSLATED_FIRST);
        assertEquals("（ナイス）nice", DanmakuTranslate.preview("nice", "ナイス", true));
        assertEquals("(epic) 神回", DanmakuTranslate.preview("神回", "epic", false));
    }

    @Test
    public void submitsTranslatesCachesAndSkipsLocalSameOrExcluded() throws Exception {
        Layer layer = activeLayer();
        AtomicInteger calls = new AtomicInteger();
        DanmakuTranslate.backend = (ctx, text, from, target, service, key) -> {
            calls.incrementAndGet();
            return new Translators.Answer(Translators.DONE, "こんにちは", "en");
        };

        // Non-translatable returns original immediately without backend call.
        Line emoji = textLine("🔥");
        assertSame(emoji, DanmakuTranslate.submit(layer, emoji, false));
        assertEquals(0, calls.get());

        // Neither TextClassifier detector NOR ConnectivityManager online IPC runs on the UI thread in submit()!
        // Same-language messages run on fast detectWorker and bypass a blocked/full HTTP translateWorker completely.
        AtomicInteger detectCalls = new AtomicInteger();
        AtomicInteger onlineCalls = new AtomicInteger();
        java.util.List<Runnable> pendingDetect = new java.util.ArrayList<>();
        DanmakuTranslate.detectWorker = pendingDetect::add;
        DanmakuTranslate.translateWorker = r -> {
            throw new AssertionError("same-language line must never wait behind 700ms HTTP translateWorker");
        };
        DanmakuTranslate.online = ctx -> {
            onlineCalls.incrementAndGet();
            return true;
        };
        DanmakuTranslate.detector = (ctx, text) -> {
            detectCalls.incrementAndGet();
            return new String[] {"ja", "script"};
        };
        Line jp = textLine("こんにちは");
        assertNull("queued without running TextClassifier or ConnectivityManager IPC on UI thread",
                DanmakuTranslate.submit(layer, jp, false));
        assertEquals("0 detector IPC calls on UI thread", 0, detectCalls.get());
        assertEquals("0 online IPC calls on UI thread", 0, onlineCalls.get());
        assertEquals(1, pendingDetect.size());
        pendingDetect.remove(0).run();
        assertEquals(1, detectCalls.get());
        assertEquals(0, onlineCalls.get());
        assertEquals(0, calls.get());
        verify(layer).add(jp, false);
        // Second submit of same target-language message hits O(1) SKIP set on UI thread!
        assertSame(jp, DanmakuTranslate.submit(layer, jp, false));
        assertEquals(1, detectCalls.get());

        // Locally detected as excluded language on detectWorker delivers original without touching translateWorker, and caches SKIP.
        DanmakuTranslate.detectWorker = Runnable::run;
        Switches.list(Features.LIST_DANMAKU_TRANSLATE_EXCLUDE, "ko, fr");
        DanmakuTranslate.detector = (ctx, text) -> new String[] {"ko", "script"};
        Line ko = textLine("안녕");
        assertNull(DanmakuTranslate.submit(layer, ko, false));
        assertEquals(0, calls.get());
        verify(layer).add(ko, false);
        assertSame(ko, DanmakuTranslate.submit(layer, ko, false));

        // Foreign message translates asynchronously via translateWorker, caches in shared Translators cache, and second call hits on UI thread.
        DanmakuTranslate.translateWorker = Runnable::run;
        DanmakuTranslate.detector = (ctx, text) -> new String[] {"en", "classifier"};
        Line en = textLine("hello");
        assertNull(DanmakuTranslate.submit(layer, en, true));
        assertEquals(1, calls.get());
        assertEquals(1, onlineCalls.get());
        ArgumentCaptor<Line> cap = ArgumentCaptor.forClass(Line.class);
        verify(layer).add(cap.capture(), org.mockito.ArgumentMatchers.eq(true));
        assertEquals("こんにちは", cap.getValue().plain());

        Switches.choose(Features.CHOICE_DANMAKU_TRANSLATE_STYLE, DanmakuTranslate.ORIGINAL_FIRST);
        Line cached = DanmakuTranslate.submit(layer, en, false);
        assertEquals(1, calls.get());
        assertNotNull(cached);
        assertEquals("hello （こんにちは）", cached.plain());

        // Shared Translators cache hit on UI thread (e.g. already translated by chat.translate) skips detectWorker & IPC!
        Translators.clearSharedCache();
        Translators.remember("google", null, "ja", "good game", new Translators.Answer(Translators.DONE, "いい試合", "en"));
        Line fromShared = DanmakuTranslate.submit(layer, textLine("good game"), false);
        assertNotNull(fromShared);
        assertEquals("good game （いい試合）", fromShared.plain());
        assertEquals(1, calls.get());

        // Explicit-source services (device / mymemory) hit Translators.cached(service, from, target, text) in detectWorker without entering translateWorker!
        Switches.choose(Features.CHOICE_DANMAKU_TRANSLATE_SERVICE, DanmakuTranslate.MYMEMORY);
        Translators.remember("mymemory", "en", "ja", "explicit hit", new Translators.Answer(Translators.DONE, "明示ヒット", "en"));
        DanmakuTranslate.translateWorker = r -> {
            throw new AssertionError("cached explicit-source answer in detectWorker must skip translateWorker");
        };
        Line expLine = textLine("explicit hit");
        assertNull(DanmakuTranslate.submit(layer, expLine, false));
        Switches.choose(Features.CHOICE_DANMAKU_TRANSLATE_SERVICE, DanmakuTranslate.GOOGLE);
        DanmakuTranslate.translateWorker = Runnable::run;

        // Shared Translators cache hit inside translateWorker (populated while job waited in HTTP queue) also skips backend!
        java.util.List<Runnable> queuedTranslate = new java.util.ArrayList<>();
        DanmakuTranslate.translateWorker = queuedTranslate::add;
        assertNull(DanmakuTranslate.submit(layer, textLine("nice shot"), false));
        assertEquals(1, queuedTranslate.size());
        Translators.remember("google", null, "ja", "nice shot", new Translators.Answer(Translators.DONE, "ナイスショット", "en"));
        queuedTranslate.remove(0).run();
        assertEquals(1, calls.get());

        // Backend returning SAME records in SKIP so repeats hit O(1) on UI thread.
        DanmakuTranslate.translateWorker = Runnable::run;
        DanmakuTranslate.detector = (ctx, text) -> null;
        DanmakuTranslate.backend = (ctx, text, from, target, service, key) ->
                new Translators.Answer(Translators.SAME, null, "ja");
        Line sameAns = textLine("romaji nihongo");
        assertNull(DanmakuTranslate.submit(layer, sameAns, false));
        assertSame(sameAns, DanmakuTranslate.submit(layer, sameAns, false));
    }

    @Test
    public void fallsBackOnOfflineBackoffRejectionErrorAndDropsStaleGeneration() throws Exception {
        Layer layer = activeLayer();

        // Offline check runs off UI thread inside detectWorker and delivers original without touching translateWorker.
        DanmakuTranslate.online = ctx -> false;
        Line off = textLine("offline msg");
        assertNull(DanmakuTranslate.submit(layer, off, false));
        verify(layer).add(off, false);
        DanmakuTranslate.online = ctx -> true;

        // Rejected detectWorker returns original synchronously; rejected translateWorker delivers original via main.
        DanmakuTranslate.detectWorker = r -> {
            throw new RejectedExecutionException("detect full");
        };
        Line rej = textLine("queued full");
        assertSame(rej, DanmakuTranslate.submit(layer, rej, false));
        DanmakuTranslate.detectWorker = Runnable::run;
        DanmakuTranslate.translateWorker = r -> {
            throw new RejectedExecutionException("translate full");
        };
        Line rejTr = textLine("translate queue full");
        assertNull(DanmakuTranslate.submit(layer, rejTr, false));
        verify(layer).add(rejTr, false);
        DanmakuTranslate.translateWorker = Runnable::run;

        // Stale generation drops delivery in both detectWorker and translateWorker.
        DanmakuTranslate.detectWorker = r -> {
            DanmakuTranslate.reset();
            r.run();
        };
        Line stale = textLine("stale msg");
        assertNull(DanmakuTranslate.submit(layer, stale, false));
        verify(layer, never()).add(stale, false);
        DanmakuTranslate.detectWorker = Runnable::run;
        DanmakuTranslate.translateWorker = r -> {
            DanmakuTranslate.reset();
            r.run();
        };
        Line staleTr = textLine("stale translate msg");
        assertNull(DanmakuTranslate.submit(layer, staleTr, false));
        verify(layer, never()).add(staleTr, false);

        // Failure triggers backoff and falls back to device, then original.
        DanmakuTranslate.translateWorker = Runnable::run;
        DanmakuTranslate.backend = (ctx, text, from, target, service, key) -> {
            if (!DanmakuTranslate.DEVICE.equals(service)) {
                return new Translators.Answer(Translators.OUT, null, null);
            }
            return new Translators.Answer(Translators.UNAVAILABLE, null, from);
        };
        Line limited = textLine("rate limited");
        assertNull(DanmakuTranslate.submit(layer, limited, false));
        verify(layer).add(limited, false);
        assertTrue(DanmakuTranslate.retryAfter > now);

        // During backoff, detectWorker delivers original immediately without hitting backend.
        Line duringBackoff = textLine("during backoff");
        assertNull(DanmakuTranslate.submit(layer, duringBackoff, false));
        verify(layer).add(duringBackoff, false);

        // Unexpected throwable in translateWorker stops feature via Guard and still delivers original.
        now = DanmakuTranslate.retryAfter + 1000;
        DanmakuTranslate.backend = (ctx, text, from, target, service, key) -> {
            throw new RuntimeException("boom");
        };
        Line crashed = textLine("boom msg");
        assertNull(DanmakuTranslate.submit(layer, crashed, false));
        assertTrue(Guard.failed(Features.DANMAKU_TRANSLATE));
        assertFalse(Guard.failed(Features.DANMAKU_CHAT));
        verify(layer).add(crashed, false);

        // Pre-queue exception in submit stops danmaku.translate alone and returns original immediately.
        Switches.unfail(Features.DANMAKU_TRANSLATE);
        DanmakuTranslate.phoneLang = () -> {
            throw new RuntimeException("lang boom");
        };
        Line preErr = textLine("pre queue fail");
        assertSame(preErr, DanmakuTranslate.submit(layer, preErr, false));
        assertTrue(Guard.failed(Features.DANMAKU_TRANSLATE));
        assertFalse(Guard.failed(Features.DANMAKU_CHAT));
        DanmakuTranslate.phoneLang = () -> "ja";

        // Worker-thread exception in detector stops danmaku.translate alone and delivers original.
        Switches.unfail(Features.DANMAKU_TRANSLATE);
        DanmakuTranslate.detector = (ctx, text) -> {
            throw new RuntimeException("detector boom");
        };
        Line detErr = textLine("detector fail");
        assertNull(DanmakuTranslate.submit(layer, detErr, false));
        assertTrue(Guard.failed(Features.DANMAKU_TRANSLATE));
        assertFalse(Guard.failed(Features.DANMAKU_CHAT));
        verify(layer).add(detErr, false);

        // Turning danmaku.translate off before detectWorker, before translateWorker, or before main delivery flies the original line.
        Switches.unfail(Features.DANMAKU_TRANSLATE);
        DanmakuTranslate.detector = (ctx, text) -> null;
        DanmakuTranslate.backend = (ctx, text, from, target, service, key) ->
                new Translators.Answer(Translators.DONE, "訳文", "en");
        DanmakuTranslate.detectWorker = r -> {
            Switches.set(Features.DANMAKU_TRANSLATE, false);
            r.run();
        };
        Line offBeforeDetect = textLine("turned off early");
        assertNull(DanmakuTranslate.submit(layer, offBeforeDetect, false));
        verify(layer).add(offBeforeDetect, false);

        Switches.set(Features.DANMAKU_TRANSLATE, true);
        DanmakuTranslate.detectWorker = Runnable::run;
        DanmakuTranslate.translateWorker = r -> {
            Switches.set(Features.DANMAKU_TRANSLATE, false);
            r.run();
        };
        Line offBeforeTranslate = textLine("turned off mid");
        assertNull(DanmakuTranslate.submit(layer, offBeforeTranslate, false));
        verify(layer).add(offBeforeTranslate, false);

        Switches.set(Features.DANMAKU_TRANSLATE, true);
        DanmakuTranslate.translateWorker = Runnable::run;
        DanmakuTranslate.main = r -> {
            Switches.set(Features.DANMAKU_TRANSLATE, false);
            r.run();
        };
        Line offBeforeDeliver = textLine("turned off late");
        assertNull(DanmakuTranslate.submit(layer, offBeforeDeliver, false));
        verify(layer).add(offBeforeDeliver, false);
    }

    @Test
    public void handlesIoExceptionsDeepLKeyFallbackPacingCacheEvictionAndWorkerPool() throws Exception {
        // DeepL key falls back to chat.translate's key when danmaku's is empty.
        assertNull(DanmakuTranslate.deepLKey());
        Switches.list(Features.LIST_CHAT_TRANSLATE_DEEPL_KEY, "chat-key:fx");
        assertEquals("chat-key:fx", DanmakuTranslate.deepLKey());
        Switches.list(Features.LIST_DANMAKU_TRANSLATE_DEEPL_KEY, "danmaku-key:fx");
        assertEquals("danmaku-key:fx", DanmakuTranslate.deepLKey());

        // Language choice override.
        Switches.choose(Features.CHOICE_DANMAKU_TRANSLATE_LANGUAGE, "en");
        assertEquals("en", DanmakuTranslate.targetLanguage());
        Switches.choose(Features.CHOICE_DANMAKU_TRANSLATE_SERVICE, DanmakuTranslate.DEEPL);
        assertEquals(DanmakuTranslate.DEEPL, DanmakuTranslate.service());

        // IOException on online + IOException on device fallback returns FAILED cleanly.
        DanmakuTranslate.backend = (ctx, text, from, target, service, key) -> {
            throw new IOException("net down");
        };
        Translators.Answer err = DanmakuTranslate.fetch(null, "hi", "en", "ja", DanmakuTranslate.GOOGLE, null);
        assertNotNull(err);
        assertEquals(Translators.FAILED, err.state);

        // Wait slot returns false while in backoff.
        assertNull(DanmakuTranslate.fetch(null, "hi", "en", "ja", DanmakuTranslate.GOOGLE, null));

        // Real pacing sleep + InterruptedException branch.
        synchronized (DanmakuTranslate.PACE_LOCK) {
            DanmakuTranslate.retryAfter = 0;
            DanmakuTranslate.nextRequestAt = now + 5;
        }
        DanmakuTranslate.backend = (ctx, text, from, target, service, key) ->
                new Translators.Answer(Translators.DONE, "ok", "en");
        assertEquals(Translators.DONE, DanmakuTranslate.fetch(null, "hi", "en", "ja", DanmakuTranslate.GOOGLE, null).state);

        synchronized (DanmakuTranslate.PACE_LOCK) {
            DanmakuTranslate.nextRequestAt = now + 500;
        }
        Thread.currentThread().interrupt();
        assertNull(DanmakuTranslate.fetch(null, "hi", "en", "ja", DanmakuTranslate.GOOGLE, null));
        assertTrue(Thread.interrupted());

        // Device-only service skips pacing.
        assertEquals(Translators.DONE, DanmakuTranslate.fetch(null, "hi", "en", "ja", DanmakuTranslate.DEVICE, null).state);

        // SKIP set evicts eldest entry past MAX_SKIP and clears on reset().
        DanmakuTranslate.SKIP.clear();
        for (int i = 0; i <= DanmakuTranslate.MAX_SKIP; i++) {
            DanmakuTranslate.SKIP.add("k" + i);
        }
        assertEquals(DanmakuTranslate.MAX_SKIP, DanmakuTranslate.SKIP.size());
        DanmakuTranslate.reset();
        assertTrue(DanmakuTranslate.SKIP.isEmpty());

        // Real detect & translate worker pool thread factories execute.
        CountDownLatch ran = new CountDownLatch(2);
        DanmakuTranslate.OWN_DETECT.execute(ran::countDown);
        DanmakuTranslate.OWN_TRANSLATE.execute(ran::countDown);
        assertTrue(ran.await(5, TimeUnit.SECONDS));

        // Default callProvider routes to Google, MyMemory, DeepL, and on-device, and default online predicate checks Retry.online.
        DanmakuTranslate.backend = DanmakuTranslate::callProvider;
        DanmakuTranslate.online = ctx -> ctx == null || io.github.sabopura.violatv.core.Retry.online(ctx);
        assertTrue(DanmakuTranslate.online.test(null));
        try (org.mockito.MockedStatic<Translators> tr = org.mockito.Mockito.mockStatic(Translators.class);
             org.mockito.MockedStatic<io.github.sabopura.violatv.core.Retry> rt = org.mockito.Mockito.mockStatic(io.github.sabopura.violatv.core.Retry.class)) {
            Context ctx = mock(Context.class);
            rt.when(() -> io.github.sabopura.violatv.core.Retry.online(ctx)).thenReturn(true);
            assertTrue(DanmakuTranslate.online.test(ctx));
            tr.when(() -> Translators.google("hi", "ja")).thenReturn(new Translators.Answer(Translators.DONE, "やあ", "en"));
            tr.when(() -> Translators.myMemory("hi", "en", "ja")).thenReturn(new Translators.Answer(Translators.DONE, "やあ", "en"));
            tr.when(() -> Translators.deepL("hi", "ja", "k")).thenReturn(new Translators.Answer(Translators.DONE, "やあ", "en"));
            tr.when(() -> Translators.onPhone(ctx, "hi", "en", "ja")).thenReturn(new Translators.Answer(Translators.DONE, "やあ", "en"));
            synchronized (DanmakuTranslate.PACE_LOCK) { DanmakuTranslate.nextRequestAt = 0; DanmakuTranslate.retryAfter = 0; }
            assertEquals("やあ", DanmakuTranslate.fetch(ctx, "hi", "en", "ja", DanmakuTranslate.GOOGLE, null).text);
            synchronized (DanmakuTranslate.PACE_LOCK) { DanmakuTranslate.nextRequestAt = 0; }
            assertEquals("やあ", DanmakuTranslate.fetch(ctx, "hi", "en", "ja", DanmakuTranslate.MYMEMORY, null).text);
            synchronized (DanmakuTranslate.PACE_LOCK) { DanmakuTranslate.nextRequestAt = 0; }
            assertEquals("やあ", DanmakuTranslate.fetch(ctx, "hi", "en", "ja", DanmakuTranslate.DEEPL, "k").text);
            assertEquals("やあ", DanmakuTranslate.fetch(ctx, "hi", "en", "ja", DanmakuTranslate.DEVICE, null).text);
        }
    }
}

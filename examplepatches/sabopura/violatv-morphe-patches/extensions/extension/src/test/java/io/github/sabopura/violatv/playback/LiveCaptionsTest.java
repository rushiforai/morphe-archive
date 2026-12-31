package io.github.sabopura.violatv.playback;

import android.app.Activity;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.media.AudioTrack;
import android.os.Build;
import android.os.PowerManager;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

import io.github.sabopura.violatv.ads.StreamAds;
import io.github.sabopura.violatv.chat.Translators;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class LiveCaptionsTest {
    private static final java.util.function.Consumer<Runnable> DEFAULT_MAIN = LiveCaptions.main;
    private static final Predicate<Context> DEFAULT_ONLINE = LiveCaptions.online;

    @Rule
    public TemporaryFolder temp = new TemporaryFolder();
    private Locale savedLocale;
    private int savedSdk;
    private Predicate<Context> savedInteractive;
    private ToIntFunction<Context> savedThermal;

    @Before
    public void setUp() {
        savedLocale = Locale.getDefault();
        savedSdk = LiveCaptions.sdk;
        savedInteractive = LiveCaptions.screenInteractive;
        savedThermal = LiveCaptions.thermalStatus;
        Locale.setDefault(Locale.ENGLISH);
        Switches.reset();
        LiveCaptions.left();
        LiveCaptions.CACHE.clear();
        LiveCaptions.retryAfter = 0L;
        LiveCaptions.backoffMs = LiveCaptions.MIN_BACKOFF_MS;
        LiveCaptions.menuOff = false;
        LiveCaptions.menuOffLoaded = false;
        LiveCaptions.thermalPaused = false;
        LiveCaptions.thermalThrottled = false;

        LiveCaptions.main = Runnable::run;
        LiveCaptions.worker = Runnable::run;
        LiveCaptions.clock = () -> 10_000L;
        LiveCaptions.online = ctx -> true;
        LiveCaptions.detector = (ctx, text) -> new String[]{"en", "English"};
        LiveCaptions.phoneLang = () -> "ja";
        LiveCaptions.backend = Translators::caption;
        LiveCaptions.screenInteractive = LiveCaptions::isScreenInteractive;
        LiveCaptions.thermalStatus = ctx -> 0;
    }

    @After
    public void tearDown() {
        LiveCaptions.left();
        LiveCaptions.menuOff = false;
        LiveCaptions.menuOffLoaded = false;
        LiveCaptions.sdk = savedSdk;
        LiveCaptions.screenInteractive = savedInteractive;
        LiveCaptions.thermalStatus = savedThermal;
        LiveCaptions.main = work -> {};
        LiveCaptions.worker = LiveCaptions.OWN;
        LiveCaptions.backend = Translators::caption;
        LiveCaptions.detector = Translators::detect;
        LiveCaptions.phoneLang = Translators::phoneLanguage;
        Switches.reset();
        Locale.setDefault(savedLocale);
    }

    private static View visibleView(Context ctx) {
        View v = mock(View.class);
        when(v.getContext()).thenReturn(ctx);
        when(v.isAttachedToWindow()).thenReturn(true);
        when(v.getWindowVisibility()).thenReturn(View.VISIBLE);
        when(v.isShown()).thenReturn(true);
        return v;
    }

    private static View cloudPlayer() {
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "openai");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "original");
        Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_OPENAI_KEY, "first");
        Context ctx = mock(Context.class);
        when(ctx.getApplicationContext()).thenReturn(ctx);
        LiveCaptions.layer = mock(CaptionLayer.class);
        when(LiveCaptions.layer.appContext()).thenReturn(ctx);
        return visibleView(ctx);
    }

    @Test
    public void alreadySentCaptionsAndStatesCannotArriveBetweenHistoryClearAndBinderRotation() {
        View player = cloudPlayer();
        java.util.List<CloudAsr.Callback> sinks = new java.util.ArrayList<>();
        try (org.mockito.MockedConstruction<CloudAsr> clouds = org.mockito.Mockito.mockConstruction(
                CloudAsr.class, (cloud, context) -> sinks.add((CloudAsr.Callback) context.arguments().get(3)))) {
            LiveCaptions.tick(new Object(), player);
            CloudAsr.Callback old = sinks.get(0);
            AsrClient c = LiveCaptions.client = org.mockito.Mockito.spy(LiveCaptions.client);
            org.mockito.Mockito.doAnswer(call -> {
                old.onCaption("before clear", true, 37);
                old.onState(LocalAsrService.STATE_NO_MODEL, "old");
                return true;
            }).when(c).isSessionOpen();
            LiveCaptions.clearCaptionBuffers();
            assertTrue(CaptionHistorySheet.snapshot().isEmpty());
            assertTrue(LiveCaptions.active);
            ArgumentCaptor<CloudAsr.Callback> next = ArgumentCaptor.forClass(CloudAsr.Callback.class);
            verify(clouds.constructed().get(0)).resetStream(next.capture(), eq(null));
            next.getValue().onCaption("after clear", true, 1);
            verify(LiveCaptions.layer).pushFinal("after clear", "");
            verify(LiveCaptions.layer, never()).pushFinal("before clear", "");
        }
    }

    @Test
    public void aRetiredRecapCannotDisplayOrFinishTheNewRequest() {
        View player = cloudPlayer();
        AsrClient client = LiveCaptions.client = mock(AsrClient.class);
        when(client.isSessionOpen()).thenReturn(true);
        when(client.requestRecap30s()).thenReturn(true);
        LiveCaptions.active = true;
        try (MockedStatic<OnScreen> os = mockStatic(OnScreen.class);
             MockedStatic<Notice> notices = mockStatic(Notice.class);
             MockedStatic<LiveCaptions> live = mockStatic(LiveCaptions.class, CALLS_REAL_METHODS)) {
            os.when(OnScreen::view).thenReturn(player);
            int old = LiveCaptions.generation.get();
            LiveCaptions.requestRecapFromMenu();
            LiveCaptions.clearCaptionBuffers();
            LiveCaptions.requestRecapFromMenu();
            LiveCaptions.LISTENER.onRecapResult(old, "stale", 15_000L, "");
            LiveCaptions.LISTENER.onRecapResult(old, "", 0L, "NETWORK");
            LiveCaptions.LISTENER.onStateChanged(old, LocalAsrService.STATE_NO_MODEL, "old");
            LiveCaptions.requestRecapFromMenu();
            verify(client, times(2)).requestRecap30s();
            live.verify(() -> LiveCaptions.showRecapDialog("stale", null, 15_000L), never());
            LiveCaptions.LISTENER.onRecapResult(LiveCaptions.generation.get(), "current", 10_000L, "");
            live.verify(() -> LiveCaptions.showRecapDialog("current", null, 10_000L));
            LiveCaptions.requestRecapFromMenu();
            verify(client, times(3)).requestRecap30s();
        }
    }

    @Test
    public void aBrokenTranslatorFallsBackToSpeechAndAllowsAnotherRecap() {
        View player = cloudPlayer();
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "both");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_TRANSLATE_LANGUAGE, "ja");
        AsrClient client = LiveCaptions.client = mock(AsrClient.class);
        when(client.isSessionOpen()).thenReturn(true);
        when(client.requestRecap30s()).thenReturn(true);
        LiveCaptions.backend = (ctx, text, from, target, service, key) -> {
            throw new IllegalStateException("phone translation disconnected");
        };
        try (MockedStatic<OnScreen> os = mockStatic(OnScreen.class);
             MockedStatic<Notice> notices = mockStatic(Notice.class);
             MockedStatic<LiveCaptions> live = mockStatic(LiveCaptions.class, CALLS_REAL_METHODS)) {
            os.when(OnScreen::view).thenReturn(player);
            LiveCaptions.requestRecapFromMenu();
            LiveCaptions.handleRecap(LiveCaptions.generation.get(), "spoken", 12_000, "");
            live.verify(() -> LiveCaptions.showRecapDialog("spoken", null, 12_000));
            LiveCaptions.requestRecapFromMenu();
            verify(client, times(2)).requestRecap30s();
            LiveCaptions.retryAfter = 0;
            LiveCaptions.handleCaption(LiveCaptions.generation.get(), "next speech", true, 1);
            verify(LiveCaptions.layer).pushFinal("next speech", "");
        }
    }

    @Test
    public void firstCaptionAfterResumeOrProviderChangeStartsAtOne() {
        View player = cloudPlayer();
        Object presenter = new Object();
        LiveCaptions.tick(presenter, player);
        LiveCaptions.LISTENER.onCaption(LiveCaptions.generation.get(), "before", true, 30);
        when(player.isShown()).thenReturn(false);
        LiveCaptions.tick(presenter, player);
        when(player.isShown()).thenReturn(true);
        LiveCaptions.tick(presenter, player);
        LiveCaptions.LISTENER.onCaption(LiveCaptions.generation.get(), "after", true, 1);
        verify(LiveCaptions.layer).pushFinal("after", "");
        LiveCaptions.LISTENER.onCaption(LiveCaptions.generation.get(), "before key", true, 7);
        Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_OPENAI_KEY, "next");
        LiveCaptions.tick(presenter, player);
        LiveCaptions.LISTENER.onCaption(LiveCaptions.generation.get(), "after key", true, 1);
        verify(LiveCaptions.layer).pushFinal("after key", "");
        LiveCaptions.LISTENER.onCaption(LiveCaptions.generation.get(), "before language", true, 8);
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_LANGUAGE, "ja");
        LiveCaptions.tick(presenter, player);
        LiveCaptions.LISTENER.onCaption(LiveCaptions.generation.get(), "after language", true, 1);
        verify(LiveCaptions.layer).pushFinal("after language", "");
    }

    @Test
    public void missingKeyOrModelClosesPaidSessionAndDropsQueuedUi() {
        View player = cloudPlayer();
        Object presenter = new Object();
        LiveCaptions.tick(presenter, player);
        AsrClient client = LiveCaptions.client;
        assertTrue(client.isSessionOpen());
        ArrayDeque<Runnable> ui = new ArrayDeque<>();
        LiveCaptions.main = ui::add;
        LiveCaptions.LISTENER.onCaption(LiveCaptions.generation.get(), "pending", true, 13);
        Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_OPENAI_KEY);
        LiveCaptions.tick(presenter, player);
        assertFalse(client.isSessionOpen());
        while (!ui.isEmpty()) ui.remove().run();
        verify(LiveCaptions.layer, never()).pushFinal(anyString(), anyString());
        Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_OPENAI_KEY, "new");
        LiveCaptions.tick(presenter, player);
        assertTrue(LiveCaptions.client.isSessionOpen());
        try (MockedStatic<AsrModels> models = mockStatic(AsrModels.class)) {
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "local");
            LiveCaptions.tick(presenter, player);
            assertFalse(LiveCaptions.client.isSessionOpen());
        }
    }

    @Test
    public void translatedSpeechIsScopedToTheStreamAndItsSourceLanguage() {
        View player = cloudPlayer();
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "both");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_TRANSLATE_LANGUAGE, "ja");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_SERVICE, "mymemory");
        LiveCaptions.tick(new Object(), player);
        LiveCaptions.backend = (ctx, text, from, target, service, key) ->
                new Translators.Answer(Translators.DONE, "en".equals(from) ? "痛み" : "パン", from);
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "Pain", true, 1);
        verify(LiveCaptions.layer).pushFinal("痛み", "Pain");
        LiveCaptions.detector = (ctx, text) -> new String[]{"fr"};
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "Pain", true, 2);
        verify(LiveCaptions.layer).pushFinal("パン", "Pain");
        LiveCaptions.tick(new Object(), player);
        assertTrue(LiveCaptions.CACHE.isEmpty());
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "Pain", true, 1);
        assertFalse(LiveCaptions.CACHE.isEmpty());
        LiveCaptions.left();
        assertTrue(LiveCaptions.CACHE.isEmpty());
    }

    @Test
    public void repeatedSpeechStillFinishesTheProvisionalLineAndRefreshesAnIdleCaption() {
        View player = cloudPlayer();
        LiveCaptions.tick(player, player);
        int gen = LiveCaptions.generation.get();
        LiveCaptions.LISTENER.onCaption(gen, "Okay", true, 1);
        LiveCaptions.LISTENER.onCaption(gen, "Oka", false, 2);
        LiveCaptions.LISTENER.onCaption(gen, "Okay", true, 3);
        LiveCaptions.clock = () -> 20_000L;
        LiveCaptions.LISTENER.onCaption(gen, "Okay", true, 4);
        verify(LiveCaptions.layer).showProvisional("Oka");
        verify(LiveCaptions.layer, times(3)).pushFinal("Okay", "");
        assertEquals(1, CaptionHistorySheet.snapshot().size());
    }

    @Test
    public void aPendingTranslationSeparatesMatchingLinesAndCannotReplaceTheNewestOne() {
        View player = cloudPlayer();
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "both");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_TRANSLATE_LANGUAGE, "ja");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_SERVICE, "google");
        LiveCaptions.tick(player, player);
        ArrayDeque<Runnable> jobs = new ArrayDeque<>();
        LiveCaptions.worker = jobs::add;
        LiveCaptions.backend = (ctx, text, from, target, service, key) ->
                new Translators.Answer(Translators.DONE, "ようこそ", "en");
        LiveCaptions.CACHE.put("google:en:ja:Thanks", new Translators.Answer(Translators.DONE, "ありがとう", "en"));
        int gen = LiveCaptions.generation.get();
        LiveCaptions.LISTENER.onCaption(gen, "Thanks", true, 1);
        LiveCaptions.LISTENER.onCaption(gen, "Welcome", true, 2);
        LiveCaptions.LISTENER.onCaption(gen, "Thanks", true, 3);
        jobs.remove().run();
        verify(LiveCaptions.layer, never()).pushFinal("ようこそ", "Welcome");
        verify(LiveCaptions.layer, times(2)).pushFinal("ありがとう", "Thanks");
        List<CaptionHistorySheet.Entry> lines = CaptionHistorySheet.snapshot();
        assertEquals(3, lines.size());
        assertEquals("Thanks", lines.get(0).secondary);
        assertEquals("Welcome", lines.get(1).secondary);
        assertEquals("Thanks", lines.get(2).secondary);
    }

    @Test
    public void anEarlierAnswerCannotMergeAcrossAnUnresolvedGapInEitherDirection() {
        CaptionHistorySheet.onStreamAttached("first", 100);
        CaptionHistorySheet.Entry first = CaptionHistorySheet.reserve(200);
        CaptionHistorySheet.Entry middle = CaptionHistorySheet.reserve(300);
        CaptionHistorySheet.Entry last = CaptionHistorySheet.reserve(400);
        CaptionHistorySheet.record(last, "Okay", "");
        CaptionHistorySheet.record(first, "Okay", "");
        CaptionHistorySheet.record(middle, "No", "");
        assertEquals(3, CaptionHistorySheet.snapshot().size());
        CaptionHistorySheet.onStreamAttached("second", 100);
        first = CaptionHistorySheet.reserve(200);
        middle = CaptionHistorySheet.reserve(300);
        last = CaptionHistorySheet.reserve(400);
        CaptionHistorySheet.record(last, "Okay", "");
        CaptionHistorySheet.record(first, "Okay", "");
        CaptionHistorySheet.record(middle, "Okay", "");
        CaptionHistorySheet.record(CaptionHistorySheet.reserve(500), "Okay", "");
        assertEquals(1, CaptionHistorySheet.snapshot().size());
        assertEquals(100L, CaptionHistorySheet.snapshot().get(0).elapsedMs);
    }

    @Test
    public void aBrokenModelStaysStoppedUntilReplacedOrExplicitlyRetried() throws IOException {
        View player = cloudPlayer();
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "local");
        File model = temp.newFile();
        AsrClient client = LiveCaptions.client = mock(AsrClient.class);
        when(client.isConnected()).thenReturn(true);
        when(client.startLocalSession(any(), anyInt(), anyString(), anyBoolean(), anyBoolean())).thenReturn(true);
        try (MockedStatic<AsrModels> models = mockStatic(AsrModels.class)) {
            models.when(() -> AsrModels.resolveActive(any(), anyString())).thenReturn(model);
            LiveCaptions.tick(player, player);
            assertTrue(LiveCaptions.active);
            int first = LiveCaptions.generation.get();
            when(client.isSessionOpen()).thenReturn(true);
            LiveCaptions.LISTENER.onStateChanged(first, LocalAsrService.STATE_ERROR, "Failed to open model");
            assertFalse(LiveCaptions.active);
            verify(client).stopSession();
            when(client.isSessionOpen()).thenReturn(false);
            for (int i = 0; i < 5; i++) LiveCaptions.tick(player, player);
            verify(client).startLocalSession(any(), anyInt(), anyString(), anyBoolean(), anyBoolean());
            assertTrue(model.setLastModified(model.lastModified() + 10000));
            LiveCaptions.tick(player, player);
            assertTrue(LiveCaptions.active);
            LiveCaptions.LISTENER.onStateChanged(first, LocalAsrService.STATE_ERROR, "old error");
            assertTrue(LiveCaptions.active);
            LiveCaptions.LISTENER.onStateChanged(LiveCaptions.generation.get(), LocalAsrService.STATE_ERROR, "open");
            LiveCaptions.resumeFromSettings(player.getContext());
            LiveCaptions.tick(player, player);
            verify(client, times(3)).startLocalSession(any(), anyInt(), anyString(), anyBoolean(), anyBoolean());
        }
    }

    @Test
    public void failureAfterThePipeClosedRetiresTranslationsStillInFlight() {
        View player = cloudPlayer();
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "translated");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_TRANSLATE_LANGUAGE, "ja");
        AsrClient client = LiveCaptions.client = mock(AsrClient.class);
        when(client.startCloud(anyString(), anyString(), anyString())).thenReturn(true);
        LiveCaptions.tick(player, player);
        ArrayDeque<Runnable> jobs = new ArrayDeque<>();
        LiveCaptions.worker = jobs::add;
        LiveCaptions.backend = (ctx, text, from, target, service, key) ->
                new Translators.Answer(Translators.DONE, "失効", "en");
        int gen = LiveCaptions.generation.get();
        LiveCaptions.LISTENER.onCaption(gen, "late", true, 1);
        assertFalse(client.isSessionOpen());
        LiveCaptions.LISTENER.onStateChanged(gen, LocalAsrService.STATE_ERROR, "closed");
        jobs.remove().run();
        assertTrue(CaptionHistorySheet.snapshot().isEmpty());
        verify(LiveCaptions.layer, never()).pushFinal(anyString(), anyString());
    }

    @Test
    public void clearingHistoryBeforeAnAuthenticationNoticeCannotKeepADeadCloudSessionAlive() {
        View player = cloudPlayer();
        List<CloudAsr.Callback> sinks = new java.util.ArrayList<>();
        try (org.mockito.MockedConstruction<CloudAsr> clouds = org.mockito.Mockito.mockConstruction(
                CloudAsr.class, (cloud, context) -> sinks.add((CloudAsr.Callback) context.arguments().get(3)))) {
            LiveCaptions.tick(player, player);
            ArrayDeque<Runnable> messages = new ArrayDeque<>();
            LiveCaptions.main = messages::add;
            sinks.get(0).onState(LocalAsrService.STATE_ERROR, "AUTH_ERROR");
            LiveCaptions.clearCaptionBuffers();
            while (!messages.isEmpty()) messages.remove().run();
            LiveCaptions.tick(player, player);
            assertFalse(LiveCaptions.active);
            assertFalse(LiveCaptions.client.isSessionOpen());
            assertEquals(1, sinks.size());
            verify(clouds.constructed().get(0)).stop();
        }
    }

    @Test
    public void authenticationFailureStopsAudioAndDoesNotRetryTheSameKeyOnEveryTick() {
        View player = cloudPlayer();
        java.util.List<CloudAsr.Callback> sinks = new java.util.ArrayList<>();
        try (org.mockito.MockedConstruction<CloudAsr> clouds = org.mockito.Mockito.mockConstruction(
                CloudAsr.class, (cloud, context) -> sinks.add((CloudAsr.Callback) context.arguments().get(3)));
             MockedStatic<OnScreen> os = mockStatic(OnScreen.class);
             MockedStatic<PlayerMenu> menu = mockStatic(PlayerMenu.class)) {
            os.when(OnScreen::view).thenReturn(player);
            LiveCaptions.tick(player, player);
            sinks.get(0).onState(LocalAsrService.STATE_ERROR, "AUTH_ERROR");
            assertFalse(LiveCaptions.active);
            assertFalse(LiveCaptions.client.isSessionOpen());
            verify(clouds.constructed().get(0)).stop();
            for (int i = 0; i < 5; i++) LiveCaptions.tick(player, player);
            assertEquals(1, sinks.size());
            Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_OPENAI_KEY, "replaced");
            LiveCaptions.tick(player, player);
            assertTrue(LiveCaptions.active);
            assertEquals(2, sinks.size());
            sinks.get(1).onState(LocalAsrService.STATE_ERROR, "AUTH_ERROR");
            LiveCaptions.toggleFromMenu();
            LiveCaptions.toggleFromMenu();
            assertEquals(3, sinks.size());
            assertTrue(LiveCaptions.active);
            sinks.get(2).onState(LocalAsrService.STATE_ERROR, "AUTH_ERROR");
            LiveCaptions.left();
            LiveCaptions.layer = mock(CaptionLayer.class);
            LiveCaptions.tick(player, player);
            assertEquals(4, sinks.size());
        }
    }

    @Test
    public void lateTranslationsKeepSpeechOrderAndNeverReplaceNewerCaptionsOrClearedHistory() {
        View player = cloudPlayer();
        Object presenter = new Object();
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "both");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_TRANSLATE_LANGUAGE, "ja");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_SERVICE, "google");
        LiveCaptions.tick(presenter, player);
        ArrayDeque<Runnable> jobs = new ArrayDeque<>();
        LiveCaptions.worker = jobs::add;
        LiveCaptions.backend = (ctx, text, from, target, service, key) ->
                new Translators.Answer(Translators.DONE, "先の字幕", "en");
        LiveCaptions.detector = (ctx, text) -> new String[]{text.startsWith("日") ? "ja" : "en"};
        LiveCaptions.CACHE.put("google:en:ja:cached", new Translators.Answer(Translators.DONE, "既訳", "en"));
        LiveCaptions.clock = () -> 12_000L;
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "slow", true, 1);
        LiveCaptions.clock = () -> 13_000L;
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "日本語", true, 2);
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "cached", true, 3);
        verify(LiveCaptions.layer).pushFinal("日本語", "");
        verify(LiveCaptions.layer).pushFinal("既訳", "cached");
        LiveCaptions.clock = () -> 24_000L;
        jobs.remove().run();
        List<CaptionHistorySheet.Entry> lines = CaptionHistorySheet.snapshot();
        assertEquals(3, lines.size());
        assertEquals("[00:00:02] 先の字幕\n    slow", lines.get(0).exportLine());
        assertEquals("[00:00:03] 日本語", lines.get(1).exportLine());
        assertEquals("[00:00:03] 既訳\n    cached", lines.get(2).exportLine());
        verify(LiveCaptions.layer, never()).pushFinal("先の字幕", "slow");
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "deleted", true, 4);
        CaptionHistorySheet.clear();
        jobs.remove().run();
        assertTrue(CaptionHistorySheet.snapshot().isEmpty());
        verify(LiveCaptions.layer, never()).pushFinal("先の字幕", "deleted");
    }

    @Test
    public void cancelledTranslationErrorsCannotDelayTheNextStream() {
        View player = cloudPlayer();
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "translated");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_TRANSLATE_LANGUAGE, "ja");
        LiveCaptions.tick(player, player);
        LiveCaptions.backend = (ctx, text, from, target, service, key) -> {
            if (text.startsWith("old")) {
                LiveCaptions.tick(new Object(), player);
                if (text.endsWith("network")) throw new IOException("offline");
                return new Translators.Answer(Translators.OUT, null, "en");
            }
            return new Translators.Answer(Translators.DONE, "新しい配信", "en");
        };
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "old network", true, 1);
        assertEquals(0L, LiveCaptions.retryAfter);
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "old quota", true, 1);
        assertEquals(0L, LiveCaptions.retryAfter);
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "new", true, 1);
        verify(LiveCaptions.layer).pushFinal("新しい配信", "");
    }

    @Test
    public void queuedTranslationsAreDisplayedInOrderEvenWhenSpeechIsFaster() {
        View player = cloudPlayer();
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "translated");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_TRANSLATE_LANGUAGE, "ja");
        LiveCaptions.tick(player, player);
        ArrayDeque<Runnable> jobs = new ArrayDeque<>();
        LiveCaptions.worker = jobs::add;
        LiveCaptions.backend = (ctx, text, from, target, service, key) ->
                new Translators.Answer(Translators.DONE, "訳 " + text, "en");
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "first", true, 1);
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "second", true, 2);
        assertTrue(CaptionHistorySheet.snapshot().isEmpty());
        jobs.remove().run();
        verify(LiveCaptions.layer).pushFinal("訳 first", "");
        jobs.remove().run();
        verify(LiveCaptions.layer).pushFinal("訳 second", "");
        assertEquals(2, CaptionHistorySheet.snapshot().size());
    }

    @Test
    public void providerProcessRestartAndMenuRestartRejectOldWorkAndAcceptNewSequence() throws IOException {
        View player = cloudPlayer();
        Object presenter = new Object();
        AsrClient client = LiveCaptions.client = mock(AsrClient.class);
        when(client.startCloud(anyString(), anyString(), anyString())).thenReturn(true);
        when(client.startLocalSession(any(), anyInt(), anyString(), anyBoolean(), anyBoolean())).thenReturn(true);
        when(client.isConnected()).thenReturn(true);
        when(client.isSessionOpen()).thenReturn(false);
        File model = temp.newFile();
        try (MockedStatic<OnScreen> os = mockStatic(OnScreen.class);
             MockedStatic<AsrModels> models = mockStatic(AsrModels.class);
             MockedStatic<PlayerMenu> menu = mockStatic(PlayerMenu.class)) {
            models.when(() -> AsrModels.resolveActive(any(), anyString())).thenReturn(model);
            os.when(OnScreen::view).thenReturn(player);
            LiveCaptions.tick(presenter, player);
            LiveCaptions.LISTENER.onCaption(LiveCaptions.generation.get(), "old cloud", true, 42);
            LiveCaptions.toggleFromMenu();
            LiveCaptions.toggleFromMenu();
            LiveCaptions.LISTENER.onCaption(LiveCaptions.generation.get(), "resumed", true, 1);
            verify(LiveCaptions.layer).pushFinal("resumed", "");
            LiveCaptions.LISTENER.onCaption(LiveCaptions.generation.get(), "last OpenAI", true, 29);
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "deepgram");
            Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPGRAM_KEY, "dummy");
            LiveCaptions.tick(presenter, player);
            LiveCaptions.LISTENER.onCaption(LiveCaptions.generation.get(), "Deepgram", true, 1);
            verify(LiveCaptions.layer).pushFinal("Deepgram", "");
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "local");
            LiveCaptions.tick(presenter, player);
            LiveCaptions.LISTENER.onCaption(LiveCaptions.generation.get(), "before restart", true, 30);
            LiveCaptions.LISTENER.onDisconnected();
            LiveCaptions.LISTENER.onCaption(LiveCaptions.generation.get(), "disconnected", true, 31);
            verify(LiveCaptions.layer, never()).pushFinal("disconnected", "");
            LiveCaptions.LISTENER.onConnected();
            LiveCaptions.LISTENER.onCaption(LiveCaptions.generation.get(), "after restart", true, 1);
            verify(LiveCaptions.layer).pushFinal("after restart", "");
        }
    }

    @Test
    public void twoVideosFromSameChannelDoNotShareHistoryOrTranslatedRecaps() {
        View player = cloudPlayer();
        Object presenter = new Object();
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "both");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_TRANSLATE_LANGUAGE, "ja");
        ArrayDeque<Runnable> jobs = new ArrayDeque<>();
        LiveCaptions.worker = jobs::add;
        AtomicInteger translations = new AtomicInteger();
        LiveCaptions.backend = (ctx, text, from, target, service, key) -> {
            translations.incrementAndGet();
            return new Translators.Answer(Translators.DONE, "前の動画", "en");
        };
        try (MockedStatic<ChannelMemory> memory = mockStatic(ChannelMemory.class);
             MockedStatic<PlayerEvents> events = mockStatic(PlayerEvents.class)) {
            events.when(() -> PlayerEvents.applied(Features.PLAYBACK_CHANNEL_MEMORY)).thenReturn(true);
            memory.when(() -> ChannelMemory.channelOf(presenter)).thenReturn("same-channel");
            memory.when(() -> ChannelMemory.videoId(presenter)).thenReturn("123", "456");
            LiveCaptions.tick(presenter, player);
            CaptionHistorySheet.record(CaptionHistorySheet.reserve(11_000), "old", "");
            LiveCaptions.handleRecap(LiveCaptions.generation.get(), "previous video", 30_000, "");
            LiveCaptions.tick(presenter, player);
            jobs.remove().run();
            assertEquals(0, translations.get());
            assertTrue(CaptionHistorySheet.snapshot().isEmpty());
        }
    }

    @Test
    public void captionsAndRecapPostedToTheUiCannotCrossStreamOrExit() {
        View player = cloudPlayer();
        LiveCaptions.tick(new Object(), player);
        ArrayDeque<Runnable> ui = new ArrayDeque<>();
        LiveCaptions.main = ui::add;
        try (MockedStatic<LiveCaptions> live = mockStatic(LiveCaptions.class, CALLS_REAL_METHODS)) {
            LiveCaptions.handleCaption(LiveCaptions.generation.get(), "old", true, 9);
            LiveCaptions.handleCaption(LiveCaptions.generation.get(), "part", false, 10);
            LiveCaptions.handleRecap(LiveCaptions.generation.get(), "old transcript", 4000, "");
            LiveCaptions.tick(new Object(), player);
            while (!ui.isEmpty()) ui.remove().run();
            verify(LiveCaptions.layer, never()).showProvisional(anyString());
            verify(LiveCaptions.layer, never()).pushFinal(anyString(), anyString());
            live.verify(() -> LiveCaptions.showRecapDialog("old transcript", null, 4000), never());
            assertTrue(CaptionHistorySheet.snapshot().isEmpty());
            LiveCaptions.handleCaption(LiveCaptions.generation.get(), "about to exit", true, 11);
            LiveCaptions.left();
            while (!ui.isEmpty()) ui.remove().run();
            assertTrue(CaptionHistorySheet.snapshot().isEmpty());
        }
    }

    @Test
    public void recentlyUsedCaptionWinsOverAnOlderCacheEntryAtCapacity() {
        Translators.Answer translation = new Translators.Answer(Translators.DONE, "訳", "en");
        LiveCaptions.CACHE.clear();
        for (int i = 0; i < LiveCaptions.MAX_CACHE; i++) LiveCaptions.CACHE.put("k" + i, translation);
        assertSame(translation, LiveCaptions.CACHE.get("k0"));
        LiveCaptions.CACHE.put("latest", translation);
        assertEquals(LiveCaptions.MAX_CACHE, LiveCaptions.CACHE.size());
        assertTrue(LiveCaptions.CACHE.containsKey("k0"));
        assertFalse(LiveCaptions.CACHE.containsKey("k1"));
    }

    @Test
    public void audioFailureRetiresOnlyTheOldLayerOnTheMainThread() throws Exception {
        cloudPlayer();
        CaptionLayer old = LiveCaptions.layer;
        ArrayDeque<Runnable> ui = new ArrayDeque<>();
        LiveCaptions.main = ui::add;
        doThrow(new IllegalStateException("detached window")).when(old).leave();
        AudioTrack broken = mock(AudioTrack.class);
        when(broken.getAudioSessionId()).thenReturn(99);
        when(broken.getSampleRate()).thenThrow(new IllegalStateException("format"));
        java.util.concurrent.FutureTask<Integer> hook = new java.util.concurrent.FutureTask<>(
                () -> LiveCaptions.onTrackSession(new Object(), broken));
        new Thread(hook, "MediaSink.audio").start();
        assertEquals(99, (int) hook.get(3, java.util.concurrent.TimeUnit.SECONDS));
        verify(old, never()).leave();
        CaptionLayer next = LiveCaptions.layer = mock(CaptionLayer.class);
        while (!ui.isEmpty()) ui.remove().run();
        verify(old).leave();
        verify(next, never()).leave();
        LiveCaptions.main = work -> { throw new IllegalStateException("retired UI"); };
        LiveCaptions.left();
        assertNull(LiveCaptions.layer);
    }

    @Test
    public void cancelledTranslationCannotEvictHistoryOrSplitIdenticalLines() {
        CaptionHistorySheet.onStreamAttached("one", 400);
        for (int i = 0; i < CaptionHistorySheet.MAX_ENTRIES; i++) {
            CaptionHistorySheet.record(CaptionHistorySheet.reserve(500 + i), "spoken " + i, "");
        }
        CaptionHistorySheet.Entry pending = CaptionHistorySheet.reserve(600);
        assertEquals(CaptionHistorySheet.MAX_ENTRIES, CaptionHistorySheet.snapshot().size());
        LiveCaptions.LISTENER.onDisconnected();
        assertFalse(CaptionHistorySheet.record(pending, "cancelled", ""));
        assertTrue(CaptionHistorySheet.record(CaptionHistorySheet.reserve(700), "spoken 49", ""));
        assertEquals(CaptionHistorySheet.MAX_ENTRIES, CaptionHistorySheet.snapshot().size());
        assertEquals("spoken 0", CaptionHistorySheet.snapshot().get(0).primary);
    }

    @Test
    public void hiddenTranslatedRecapAndWorkerFailureBothAllowANewRequest() {
        View player = cloudPlayer();
        AsrClient client = LiveCaptions.client = mock(AsrClient.class);
        when(client.isSessionOpen()).thenReturn(true);
        when(client.requestRecap30s()).thenReturn(true);
        ArrayDeque<Runnable> ui = new ArrayDeque<>();
        LiveCaptions.main = ui::add;
        try (MockedStatic<OnScreen> os = mockStatic(OnScreen.class);
             MockedStatic<Notice> notices = mockStatic(Notice.class)) {
            os.when(OnScreen::view).thenReturn(player);
            LiveCaptions.requestRecapFromMenu();
            LiveCaptions.handleRecap(LiveCaptions.generation.get(), "first", 12_000, "");
            Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, false);
            while (!ui.isEmpty()) ui.remove().run();
            Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
            LiveCaptions.requestRecapFromMenu();
            verify(client, times(2)).requestRecap30s();
            LiveCaptions.handleStateChanged(LocalAsrService.STATE_ERROR, "engine");
            LiveCaptions.requestRecapFromMenu();
            verify(client, times(3)).requestRecap30s();
            LiveCaptions.handleStateChanged(LocalAsrService.STATE_NO_MODEL, "");
            LiveCaptions.requestRecapFromMenu();
            verify(client, times(4)).requestRecap30s();
        }
    }

    @Test
    public void recapTapWhileBusyIssuesOneRequestAndErrorsNeverClaimSilence() {
        View player = cloudPlayer();
        AsrClient client = LiveCaptions.client = mock(AsrClient.class);
        when(client.isSessionOpen()).thenReturn(true);
        when(client.requestRecap30s()).thenReturn(true);
        try (MockedStatic<OnScreen> os = mockStatic(OnScreen.class);
             MockedStatic<Notice> notices = mockStatic(Notice.class)) {
            os.when(OnScreen::view).thenReturn(player);
            LiveCaptions.requestRecapFromMenu();
            LiveCaptions.requestRecapFromMenu();
            verify(client).requestRecap30s();
            for (String error : new String[]{"HTTP_401", "HTTP_403", "HTTP_429", "HTTP_500", "NETWORK", "ENGINE_ERROR", "NO_AUDIO", ""}) {
                LiveCaptions.handleRecap(LiveCaptions.generation.get(), "", 5000, error);
                LiveCaptions.requestRecapFromMenu();
            }
            verify(client, times(9)).requestRecap30s();
            notices.verify(() -> Notice.show(any(), eq("No speech detected in the last 30s"), anyString()));
            notices.verify(() -> Notice.show(any(), eq("Check your speech API key in Settings"), anyString()), times(2));
            notices.verify(() -> Notice.show(any(), eq("Speech API limit reached. Try again later."), anyString()));
            notices.verify(() -> Notice.show(any(), eq("Could not connect to the speech service"), anyString()));
        }
    }

    @Test
    public void rendererRegisteredBeforeEnablingIsStillFilteredAndReleasedWhilePaused() {
        Object owner = new Object();
        Object other = new Object();
        AudioTrack track = mock(AudioTrack.class);
        when(track.getSampleRate()).thenReturn(16000);
        when(track.getChannelCount()).thenReturn(1);
        when(track.getAudioSessionId()).thenReturn(7, 8);
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, false);
        LiveCaptions.onTrackSession(owner, track);
        LiveCaptions.onTrackSession(other, track);
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        AsrClient client = LiveCaptions.client = mock(AsrClient.class);
        when(client.isSessionOpen()).thenReturn(true);
        LiveCaptions.active = true;
        LiveCaptions.activeSessionId = 7;
        try (MockedStatic<OnScreen> visible = mockStatic(OnScreen.class)) {
            visible.when(OnScreen::presenter).thenReturn(new Object());
            LiveCaptions.onRender(owner, ByteBuffer.allocate(640), 640, 1);
            LiveCaptions.onRender(other, ByteBuffer.allocate(640), 640, 1);
            LiveCaptions.onRender(new Object(), ByteBuffer.allocate(640), 640, 1);
            ArgumentCaptor<byte[]> audio = ArgumentCaptor.forClass(byte[].class);
            verify(client).offerPcm(audio.capture());
            assertEquals(640, audio.getValue().length);
            LiveCaptions.onFlush(other);
            verify(client, never()).resetStream(anyInt());
            LiveCaptions.onFlush(owner);
            verify(client).resetStream(anyInt());
            LiveCaptions.active = false;
            LiveCaptions.onRelease(owner);
            LiveCaptions.active = true;
            LiveCaptions.onRender(owner, ByteBuffer.allocate(640), 640, 1);
            verify(client).offerPcm(any());
        }
    }

    @Test
    public void noPlayerBetweenViewsCannotClaimBackgroundAudioOrResetCaptions() {
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        AsrClient client = LiveCaptions.client = mock(AsrClient.class);
        when(client.isSessionOpen()).thenReturn(true);
        LiveCaptions.active = true;
        LiveCaptions.activeSessionId = 0;
        Object renderer = new Object();
        AudioTrack track = mock(AudioTrack.class);
        when(track.getSampleRate()).thenReturn(16000);
        when(track.getChannelCount()).thenReturn(1);
        when(track.getAudioSessionId()).thenReturn(24);
        LiveCaptions.onTrackSession(renderer, track);
        try (MockedStatic<OnScreen> os = mockStatic(OnScreen.class)) {
            LiveCaptions.onRender(renderer, ByteBuffer.allocate(640), 640, 1);
            LiveCaptions.onFlush(renderer);
            verify(client, never()).offerPcm(any());
            verify(client, never()).resetStream(anyInt());
            LiveCaptions.activeSessionId = 24;
            os.when(OnScreen::presenter).thenReturn(new Object());
            LiveCaptions.onRender(renderer, ByteBuffer.allocate(640), 640, 2);
            verify(client).offerPcm(any());
            // Window detaches before the next player tick. The previously valid id is still cached.
            os.when(OnScreen::presenter).thenReturn(null);
            LiveCaptions.onRender(renderer, ByteBuffer.allocate(640), 640, 3);
            LiveCaptions.onFlush(renderer);
            verify(client).offerPcm(any());
            verify(client, never()).resetStream(anyInt());
        }
    }

    @Test
    public void backgroundAdLeavesCurrentAudioAloneAndCoveredPlayerDoesNotSendAudio() {
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        AsrClient client = LiveCaptions.client = mock(AsrClient.class);
        when(client.isSessionOpen()).thenReturn(true);
        LiveCaptions.active = true;
        LiveCaptions.activeSessionId = 12;
        Object renderer = new Object();
        AudioTrack track = mock(AudioTrack.class);
        when(track.getSampleRate()).thenReturn(48000);
        when(track.getChannelCount()).thenReturn(2);
        when(track.getAudioSessionId()).thenReturn(12);
        LiveCaptions.onTrackSession(renderer, track);
        Object presenter = new Object();
        Object visible = new Object();
        try (MockedStatic<OnScreen> os = mockStatic(OnScreen.class);
             MockedStatic<StreamAds> ads = mockStatic(StreamAds.class)) {
            os.when(OnScreen::presenter).thenReturn(presenter);
            os.when(() -> OnScreen.media(presenter)).thenReturn(visible);
            ads.when(StreamAds::covering).thenReturn(true);
            ads.when(() -> StreamAds.covering(visible)).thenReturn(false, true);
            LiveCaptions.onRender(renderer, ByteBuffer.allocate(1920), 1920, 0);
            verify(client).offerPcm(any());
            LiveCaptions.onRender(renderer, ByteBuffer.allocate(1920), 1920, 0);
            verify(client).offerPcm(any());
        }
    }

    @Test
    public void whenOffHooksReturnImmediately() {
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, false);
        AudioTrack track = mock(AudioTrack.class);
        when(track.getAudioSessionId()).thenReturn(42);
        assertEquals(42, LiveCaptions.onTrackSession(new Object(), track));
        assertFalse(LiveCaptions.onRender(new Object(), ByteBuffer.allocate(32), 32, 0L));
        assertFalse(LiveCaptions.onFlush(new Object()));
        assertFalse(LiveCaptions.onRelease(new Object()));
        assertEquals(0, LiveCaptions.sessionOfPlayer(new Object()));
    }

    @Test
    public void audioHooksTrackSessionResampleFlushAndRelease() {
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        Object renderer = new Object();
        AudioTrack track = mock(AudioTrack.class);
        when(track.getAudioSessionId()).thenReturn(77);
        when(track.getSampleRate()).thenReturn(48_000);
        when(track.getChannelCount()).thenReturn(2);
        assertEquals(77, LiveCaptions.onTrackSession(renderer, track));
        assertEquals(77, LiveCaptions.onTrackSession(null, track));

        AsrClient mockClient = mock(AsrClient.class);
        when(mockClient.isSessionOpen()).thenReturn(true);
        LiveCaptions.client = mockClient;
        LiveCaptions.active = true;
        LiveCaptions.activeSessionId = 77;

        // Guard checks on null/0/StreamAds.covering()
        assertFalse(LiveCaptions.onRender(null, ByteBuffer.allocate(32), 32, 0L));
        assertFalse(LiveCaptions.onRender(renderer, null, 32, 0L));
        assertFalse(LiveCaptions.onRender(renderer, ByteBuffer.allocate(32), 0, 0L));
        try (MockedStatic<StreamAds> ads = mockStatic(StreamAds.class)) {
            ads.when(StreamAds::covering).thenReturn(true);
            ads.when(() -> StreamAds.covering(null)).thenReturn(true);
            assertFalse(LiveCaptions.onRender(renderer, ByteBuffer.allocate(1920), 1920, 0L));
        }

        try (MockedStatic<OnScreen> visible = mockStatic(OnScreen.class)) {
            visible.when(OnScreen::presenter).thenReturn(new Object());
            ByteBuffer pcm = ByteBuffer.allocate(1920); // 10 ms stereo at 48 kHz.
            assertFalse(LiveCaptions.onRender(renderer, pcm, 1920, 0L));
            verify(mockClient).offerPcm(any(byte[].class));

            // No audio is accepted without a matching registered track.
            assertFalse(LiveCaptions.onRender(new Object(), ByteBuffer.allocate(1920), 1920, 0L));
            verify(mockClient).offerPcm(any(byte[].class));

            // Mismatched session is filtered out
            LiveCaptions.activeSessionId = 88;
            assertFalse(LiveCaptions.onRender(renderer, ByteBuffer.allocate(1920), 1920, 0L));

        }
        // When an on-screen presenter exists without an audio session yet (e.g. frozen player shell), foreign background
        // AudioTrackRenderers are rejected (targetSession == -1), and once the on-screen player's session becomes > 0,
        // onRender lazily binds activeSessionId on the very first frame without waiting for tick().
        LiveCaptions.activeSessionId = 0;
        Object onScreenPresenter = new Object();
        Object onScreenMedia = new Object();
        try (MockedStatic<OnScreen> os = mockStatic(OnScreen.class);
             MockedStatic<LiveCaptions> lc = mockStatic(LiveCaptions.class, CALLS_REAL_METHODS)) {
            os.when(OnScreen::presenter).thenReturn(onScreenPresenter);
            os.when(() -> OnScreen.media(onScreenPresenter)).thenReturn(null);
            assertEquals(-1, LiveCaptions.resolveTargetSessionId());
            assertFalse(LiveCaptions.onRender(renderer, ByteBuffer.allocate(1920), 1920, 0L));
            verify(mockClient).offerPcm(any(byte[].class));

            os.when(() -> OnScreen.media(onScreenPresenter)).thenReturn(onScreenMedia);
            lc.when(() -> LiveCaptions.sessionOfPlayer(onScreenMedia)).thenReturn(0);
            assertEquals(-1, LiveCaptions.resolveTargetSessionId());
            lc.when(() -> LiveCaptions.sessionOfPlayer(onScreenMedia)).thenReturn(77);
            assertFalse(LiveCaptions.onRender(renderer, ByteBuffer.allocate(1920), 1920, 0L));
            assertEquals(77, LiveCaptions.activeSessionId);
            verify(mockClient, times(2)).offerPcm(any(byte[].class));
        }

        // Without a visible owner, a registered renderer must not receive a fallback grant.
        LiveCaptions.activeSessionId = 0;
        assertEquals(-1, LiveCaptions.resolveTargetSessionId());
        assertFalse(LiveCaptions.onRender(renderer, ByteBuffer.allocate(1920), 1920, 0L));
        verify(mockClient, times(2)).offerPcm(any(byte[].class));

        try (MockedStatic<OnScreen> visible = mockStatic(OnScreen.class)) {
            visible.when(OnScreen::presenter).thenReturn(new Object());
            LiveCaptions.activeSessionId = 77;
            assertFalse(LiveCaptions.onFlush(renderer));
            verify(mockClient).resetStream(anyInt());
            assertFalse(LiveCaptions.onRelease(null));
            assertFalse(LiveCaptions.onRelease(renderer));

            // Failure inside onRender, onFlush, onRelease, onTrackSession, attached, tick, and left trip Guard cleanly
            doThrow(new RuntimeException("bad")).when(mockClient).offerPcm(any());
            LiveCaptions.activeSessionId = 77;
            LiveCaptions.onTrackSession(renderer, track);
            LiveCaptions.onRender(renderer, ByteBuffer.allocate(1920), 1920, 0L);
            assertTrue(Guard.failed(Features.PLAYBACK_LIVE_CAPTIONS));

        }
        // attached returns early when Guard.failed is true, and catches errors when not failed
        LiveCaptions.attached(mock(View.class), mock(ViewGroup.class));
        Switches.reset();
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        View badAttached = visibleView(null);
        when(badAttached.getContext()).thenThrow(new RuntimeException("attach err"));
        LiveCaptions.attached(badAttached, mock(ViewGroup.class));
        assertTrue(Guard.failed(Features.PLAYBACK_LIVE_CAPTIONS));

        Switches.reset();
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        AudioTrack badTrack = mock(AudioTrack.class);
        when(badTrack.getAudioSessionId()).thenThrow(new IllegalStateException("twitch fail"));
        try {
            LiveCaptions.onTrackSession(renderer, badTrack);
            fail("must rethrow Twitch exception");
        } catch (IllegalStateException expected) {
        }
        AudioTrack badRateTrack = mock(AudioTrack.class);
        when(badRateTrack.getAudioSessionId()).thenReturn(9);
        when(badRateTrack.getSampleRate()).thenThrow(new RuntimeException("rate fail"));
        LiveCaptions.onTrackSession(renderer, badRateTrack);
        assertTrue(Guard.failed(Features.PLAYBACK_LIVE_CAPTIONS));

        Switches.reset();
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        LiveCaptions.active = true;
        AsrClient throwClient = mock(AsrClient.class);
        when(throwClient.isSessionOpen()).thenReturn(true);
        doThrow(new RuntimeException("flush fail")).when(throwClient).resetStream(anyInt());
        LiveCaptions.client = throwClient;
        LiveCaptions.activeSessionId = 77;
        try (MockedStatic<OnScreen> visible = mockStatic(OnScreen.class)) {
            visible.when(OnScreen::presenter).thenReturn(new Object());
            LiveCaptions.onFlush(renderer);
        }
        assertTrue(Guard.failed(Features.PLAYBACK_LIVE_CAPTIONS));

        // Trigger onRelease catch block cleanly via Settings mock
        Switches.reset();
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        LiveCaptions.active = true;
        try (MockedStatic<io.github.sabopura.violatv.core.Settings> st =
                     mockStatic(io.github.sabopura.violatv.core.Settings.class, CALLS_REAL_METHODS)) {
            st.when(() -> io.github.sabopura.violatv.core.Settings.enabled(Features.PLAYBACK_LIVE_CAPTIONS))
                    .thenThrow(new RuntimeException("release err"));
            LiveCaptions.onRelease(renderer);
        }
        assertTrue(Guard.failed(Features.PLAYBACK_LIVE_CAPTIONS));

        Switches.reset();
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        LiveCaptions.active = true;
        View badShown = visibleView(null);
        when(badShown.getContext()).thenThrow(new RuntimeException("ctx fail"));
        LiveCaptions.tick(new Object(), badShown);
        assertTrue(Guard.failed(Features.PLAYBACK_LIVE_CAPTIONS));

        Switches.reset();
        LiveCaptions.client = throwClient;
        doThrow(new RuntimeException("rel fail")).when(throwClient).release();
        LiveCaptions.left();
        assertTrue(Guard.failed(Features.PLAYBACK_LIVE_CAPTIONS));
        LiveCaptions.client = null;
    }

    @Test
    public void lifecycleAttachedTickLeftEnsureStartedLocalAndCloud() throws Exception {
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "local");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_THREADS, "2");
        assertEquals(2, LiveCaptions.threadCount());
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_THREADS, "6");
        assertEquals(6, LiveCaptions.threadCount());
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_THREADS, "4");
        assertEquals(4, LiveCaptions.threadCount());
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_CLEAN, "verbatim");
        assertFalse(LiveCaptions.cleanStyle());
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_CLEAN, "clean");
        assertTrue(LiveCaptions.cleanStyle());

        Context ctx = mock(Context.class);
        android.content.res.Resources res = mock(android.content.res.Resources.class);
        android.util.DisplayMetrics dm = new android.util.DisplayMetrics();
        dm.density = 2f;
        when(res.getDisplayMetrics()).thenReturn(dm);
        when(res.getIdentifier(anyString(), anyString(), any())).thenReturn(7);
        when(ctx.getResources()).thenReturn(res);
        when(ctx.getPackageName()).thenReturn("tv.twitch.android.app");
        when(ctx.getApplicationContext()).thenReturn(ctx);
        View player = visibleView(ctx);
        when(player.getResources()).thenReturn(res);
        View videoHost = mock(View.class);
        when(videoHost.getWidth()).thenReturn(1080);
        when(videoHost.getHeight()).thenReturn(608);
        when(videoHost.getOverlay()).thenReturn(mock(android.view.ViewOverlay.class));
        ViewGroup theatre = mock(ViewGroup.class);
        when(theatre.findViewById(7)).thenReturn(videoHost);

        File model = temp.newFile("q4.gguf");
        try (MockedStatic<AsrModels> models = mockStatic(AsrModels.class);
             MockedStatic<OnScreen> os = mockStatic(OnScreen.class, CALLS_REAL_METHODS)) {
            os.when(() -> OnScreen.media(any())).thenReturn(new Object());
            models.when(() -> AsrModels.resolveActive(any(), anyString())).thenReturn(null);
            LiveCaptions.attached(player, theatre);
            // Re-attach replaces old layer cleanly
            LiveCaptions.attached(player, theatre);
            assertFalse(LiveCaptions.active);

            // With model installed and mocked client connected
            AsrClient mockClient = mock(AsrClient.class);
            when(mockClient.isConnected()).thenReturn(true);
            when(mockClient.isSessionOpen()).thenReturn(false, true, true, true, true);
            when(mockClient.startLocalSession(any(), anyInt(), anyString(), anyBoolean(), anyBoolean())).thenReturn(true);
            LiveCaptions.client = mockClient;
            models.when(() -> AsrModels.resolveActive(any(), anyString())).thenReturn(model);

            LiveCaptions.tick(player, player);
            assertTrue(LiveCaptions.active);
            models.verify(() -> AsrModels.ensureVadAsync(ctx));

            // Second tick with isSessionOpen()==false exercises restart-session branch
            LiveCaptions.tick(player, player);

            // Third tick changing language calls updateConfig
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_LANGUAGE, "ja");
            LiveCaptions.tick(player, player);
            verify(mockClient).updateConfig(anyString(), anyBoolean(), anyBoolean());

            // Exercise LISTENER callbacks directly (with visible view and hidden view)
            os.when(OnScreen::view).thenReturn(player);
            LiveCaptions.LISTENER.onConnected();
            when(player.isShown()).thenReturn(false);
            LiveCaptions.LISTENER.onConnected();
            when(player.isShown()).thenReturn(true);
            os.when(OnScreen::view).thenReturn(null);
            LiveCaptions.LISTENER.onStateChanged(LiveCaptions.generation.get(), LocalAsrService.STATE_LOADING, "q4");
            LiveCaptions.LISTENER.onCaption(LiveCaptions.generation.get(), "Listener text", false, 99L);
            LiveCaptions.LISTENER.onRecapResult(LiveCaptions.generation.get(), "", 0L, "NO_AUDIO");
            LiveCaptions.LISTENER.onDisconnected();
            assertFalse(LiveCaptions.active);

            // Switching to cloud without key -> hint, with key -> startCloud, then change lang -> updateConfig
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "deepgram");
            LiveCaptions.tick(player, player);
            assertFalse(LiveCaptions.active);

            Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPGRAM_KEY, "dg-secret");
            when(mockClient.startCloud("deepgram", "dg-secret", "ja")).thenReturn(true);
            LiveCaptions.tick(player, player);
            assertTrue(LiveCaptions.active);
            when(mockClient.isSessionOpen()).thenReturn(true);
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_LANGUAGE, "en");
            LiveCaptions.tick(player, player);

            // OpenAI service branch in ensureStarted
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "openai");
            Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_OPENAI_KEY, "oa-secret");
            when(mockClient.startCloud("openai", "oa-secret", "en")).thenReturn(true);
            LiveCaptions.tick(player, player);

            // Null shown view or turning feature off stops session cleanly
            LiveCaptions.tick(new Object(), null);
            assertFalse(LiveCaptions.active);
            Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, false);
            LiveCaptions.tick(player, player);
            assertFalse(LiveCaptions.active);
            LiveCaptions.left();
        }

        // Exercise default main/online lambdas and OWN thread factory
        DEFAULT_MAIN.accept(() -> {});
        assertTrue(DEFAULT_ONLINE.test(null));
        assertTrue(DEFAULT_ONLINE.test(mock(Context.class)));
        android.net.ConnectivityManager offlineCm = mock(android.net.ConnectivityManager.class);
        Context offlineCtx = mock(Context.class);
        when(offlineCtx.getSystemService(Context.CONNECTIVITY_SERVICE)).thenReturn(offlineCm);
        assertFalse(DEFAULT_ONLINE.test(offlineCtx));
        CaptionLayer nullCtxLayer = mock(CaptionLayer.class);
        when(nullCtxLayer.appContext()).thenReturn(null);
        LiveCaptions.layer = nullCtxLayer;
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        LiveCaptions.LISTENER.onConnected();
        LiveCaptions.layer = null;
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "dropped without layer", true, 500L);
        try (MockedStatic<LiveCaptions> lcSpy = mockStatic(LiveCaptions.class, CALLS_REAL_METHODS);
             MockedStatic<OnScreen> os2 = mockStatic(OnScreen.class)) {
            os2.when(() -> OnScreen.media(any())).thenReturn(new Object());
            lcSpy.when(() -> LiveCaptions.sessionOfPlayer(any())).thenReturn(123);
            View pv = visibleView(ctx);
            LiveCaptions.tick(new Object(), pv);
            assertEquals(123, LiveCaptions.activeSessionId);
        }
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, false);
        java.util.concurrent.CountDownLatch ownLatch = new java.util.concurrent.CountDownLatch(1);
        LiveCaptions.OWN.execute(ownLatch::countDown);
        assertTrue(ownLatch.await(3, java.util.concurrent.TimeUnit.SECONDS));
    }

    @Test
    public void pausesOnScreenOffOrHiddenWindowForBothLocalAndCloudAndAutoResumes() throws Exception {
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "local");

        PowerManager pm = mock(PowerManager.class);
        boolean[] interactive = {true};
        when(pm.isInteractive()).thenAnswer(i -> interactive[0]);

        Context ctx = mock(Context.class);
        when(ctx.getApplicationContext()).thenReturn(ctx);
        when(ctx.getSystemService(Context.POWER_SERVICE)).thenReturn(pm);

        // Verify all branches of isScreenInteractive & isViewerWatching
        assertFalse(LiveCaptions.isScreenInteractive(null));
        Context noPmCtx = mock(Context.class);
        assertTrue(LiveCaptions.isScreenInteractive(noPmCtx));
        assertTrue(LiveCaptions.isScreenInteractive(ctx));
        interactive[0] = false;
        assertFalse(LiveCaptions.isScreenInteractive(ctx));
        interactive[0] = true;

        assertFalse(LiveCaptions.isViewerWatching(null));
        View v = visibleView(ctx);
        assertTrue(LiveCaptions.isViewerWatching(v));
        when(v.isAttachedToWindow()).thenReturn(false);
        assertFalse(LiveCaptions.isViewerWatching(v));
        when(v.isAttachedToWindow()).thenReturn(true);
        when(v.getWindowVisibility()).thenReturn(View.GONE);
        assertFalse(LiveCaptions.isViewerWatching(v));
        when(v.getWindowVisibility()).thenReturn(View.VISIBLE);
        when(v.isShown()).thenReturn(false);
        assertFalse(LiveCaptions.isViewerWatching(v));
        when(v.isShown()).thenReturn(true);

        File model = temp.newFile("cohere.gguf");
        boolean[] sessionOpen = {false};
        AsrClient client = mock(AsrClient.class);
        when(client.isConnected()).thenReturn(true);
        when(client.isSessionOpen()).thenAnswer(i -> sessionOpen[0]);
        when(client.startLocalSession(any(), anyInt(), anyString(), anyBoolean(), anyBoolean())).thenAnswer(i -> {
            sessionOpen[0] = true;
            return true;
        });
        when(client.startCloud(anyString(), anyString(), anyString())).thenAnswer(i -> {
            sessionOpen[0] = true;
            return true;
        });
        org.mockito.Mockito.doAnswer(i -> {
            sessionOpen[0] = false;
            return null;
        }).when(client).stopSession();
        LiveCaptions.client = client;

        try (MockedStatic<AsrModels> models = mockStatic(AsrModels.class)) {
            models.when(() -> AsrModels.resolveActive(any(), anyString())).thenReturn(model);

            // 1. Local ASR starts active while watching
            LiveCaptions.tick(v, v);
            assertTrue(LiveCaptions.active);
            assertTrue(sessionOpen[0]);

            // 2. Screen turns off in pocket -> pauses local :asr session immediately!
            interactive[0] = false;
            LiveCaptions.tick(v, v);
            assertFalse(LiveCaptions.active);
            assertFalse(sessionOpen[0]);

            // 3. Screen unlocks -> resumes local :asr automatically!
            interactive[0] = true;
            LiveCaptions.tick(v, v);
            assertTrue(LiveCaptions.active);
            assertTrue(sessionOpen[0]);

            // 4. Switch to paid Deepgram cloud ASR -> backgrounding app pauses paid session immediately, returning resumes!
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "deepgram");
            Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPGRAM_KEY, "dg-paid-key");
            LiveCaptions.tick(v, v);
            assertTrue(LiveCaptions.active);
            assertTrue(sessionOpen[0]);

            when(v.getWindowVisibility()).thenReturn(View.INVISIBLE);
            LiveCaptions.tick(v, v);
            assertFalse("Paid CloudAsr must stop when user backgrounds Twitch", LiveCaptions.active);
            assertFalse(sessionOpen[0]);

            when(v.getWindowVisibility()).thenReturn(View.VISIBLE);
            LiveCaptions.tick(v, v);
            assertTrue("Paid CloudAsr must resume when user returns to Twitch", LiveCaptions.active);
            assertTrue(sessionOpen[0]);
        }
    }

    @Test
    public void thermalGuardStepsDownPartialsThreadsPausesWithHintAndAutoResumes() throws Exception {
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "local");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "original");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_THREADS, "4");

        PowerManager pm = mock(PowerManager.class);
        when(pm.isInteractive()).thenReturn(true);
        int[] thermal = {0};
        when(pm.getCurrentThermalStatus()).thenAnswer(i -> thermal[0]);

        Context ctx = mock(Context.class);
        when(ctx.getApplicationContext()).thenReturn(ctx);
        when(ctx.getSystemService(Context.POWER_SERVICE)).thenReturn(pm);

        // Verify readThermalStatus directly across API < 29, null context, null PowerManager, and API >= 29
        LiveCaptions.thermalStatus = LiveCaptions::readThermalStatus;
        assertEquals(0, LiveCaptions.readThermalStatus(null));
        LiveCaptions.sdk = Build.VERSION_CODES.P;
        assertEquals(0, LiveCaptions.readThermalStatus(ctx));
        LiveCaptions.sdk = Build.VERSION_CODES.Q;
        assertEquals(0, LiveCaptions.readThermalStatus(mock(Context.class)));
        thermal[0] = 3;
        assertEquals(3, LiveCaptions.readThermalStatus(ctx));
        thermal[0] = 1; // LIGHT

        View v = visibleView(ctx);
        CaptionLayer mockLayer = mock(CaptionLayer.class);
        when(mockLayer.appContext()).thenReturn(ctx);
        LiveCaptions.layer = mockLayer;

        File model = temp.newFile("cohere-q4.gguf");
        boolean[] sessionOpen = {false};
        AsrClient client = mock(AsrClient.class);
        when(client.isConnected()).thenReturn(true);
        when(client.isSessionOpen()).thenAnswer(i -> sessionOpen[0]);
        when(client.startLocalSession(any(), anyInt(), anyString(), anyBoolean(), anyBoolean())).thenAnswer(i -> {
            sessionOpen[0] = true;
            return true;
        });
        org.mockito.Mockito.doAnswer(i -> {
            sessionOpen[0] = false;
            return null;
        }).when(client).stopSession();
        LiveCaptions.client = client;

        try (MockedStatic<AsrModels> models = mockStatic(AsrModels.class)) {
            models.when(() -> AsrModels.resolveActive(any(), anyString())).thenReturn(model);

            // 1. Status <= 1 (LIGHT): 4 threads, emitPartials = true
            LiveCaptions.tick(v, v);
            assertTrue(LiveCaptions.active);
            verify(client).startLocalSession(eq(model), eq(4), anyString(), eq(true), eq(true));

            // 2. Status == 2 (MODERATE): suppresses emitPartials -> false on 4 threads
            thermal[0] = LiveCaptions.THERMAL_MODERATE;
            LiveCaptions.tick(v, v);
            verify(client).updateConfig(anyString(), eq(true), eq(false));
            assertTrue(LiveCaptions.active);

            // 3. Status == 3 (SEVERE): suppresses emitPartials AND steps threads down from 4 -> 2 (latches thermalThrottled)
            thermal[0] = LiveCaptions.THERMAL_SEVERE;
            LiveCaptions.tick(v, v);
            verify(client).startLocalSession(eq(model), eq(2), anyString(), eq(true), eq(false));
            assertTrue(LiveCaptions.thermalThrottled);
            assertTrue(LiveCaptions.active);

            // 3b. Oscillating 3 (SEVERE) <-> 2 (MODERATE) keeps thermalThrottled latched so Cohere model is NOT reloaded!
            org.mockito.Mockito.clearInvocations(client);
            thermal[0] = LiveCaptions.THERMAL_MODERATE;
            LiveCaptions.tick(v, v);
            assertTrue(LiveCaptions.thermalThrottled);
            verify(client, never()).startLocalSession(any(), anyInt(), anyString(), anyBoolean(), anyBoolean());
            thermal[0] = LiveCaptions.THERMAL_SEVERE;
            LiveCaptions.tick(v, v);
            assertTrue(LiveCaptions.thermalThrottled);
            verify(client, never()).startLocalSession(any(), anyInt(), anyString(), anyBoolean(), anyBoolean());

            // Cooling below THERMAL_MODERATE (status == 1 LIGHT) clears thermalThrottled and restores 4 threads + partials
            thermal[0] = 1;
            LiveCaptions.tick(v, v);
            assertFalse(LiveCaptions.thermalThrottled);
            verify(client).startLocalSession(eq(model), eq(4), anyString(), eq(true), eq(true));
            org.mockito.Mockito.clearInvocations(client);

            // 4. Status >= 4 (CRITICAL): pauses local ASR session and shows cooldown hint (EN & JA)
            thermal[0] = LiveCaptions.THERMAL_CRITICAL;
            LiveCaptions.tick(v, v);
            assertFalse(LiveCaptions.active);
            assertTrue(LiveCaptions.thermalPaused);
            verify(mockLayer).showHint("Paused captions to let phone cool down");

            // Repeat tick at CRITICAL does not spam showHint; dropping to SEVERE (3 > 2) stays paused (hysteresis)
            LiveCaptions.tick(v, v);
            thermal[0] = LiveCaptions.THERMAL_SEVERE;
            LiveCaptions.tick(v, v);
            assertFalse(LiveCaptions.active);
            assertTrue(LiveCaptions.thermalPaused);
            verify(mockLayer, org.mockito.Mockito.times(1)).showHint(anyString());

            // 5. Dropping back to <= 2 (MODERATE) clears thermalPaused and automatically resumes on 4 threads (partials false)
            thermal[0] = LiveCaptions.THERMAL_MODERATE;
            LiveCaptions.tick(v, v);
            assertFalse(LiveCaptions.thermalPaused);
            assertTrue(LiveCaptions.active);
            verify(client).startLocalSession(eq(model), eq(4), anyString(), eq(true), eq(false));

            // Also verify Japanese cooldown hint text
            Locale.setDefault(Locale.JAPANESE);
            thermal[0] = LiveCaptions.THERMAL_CRITICAL + 1;
            LiveCaptions.tick(v, v);
            verify(mockLayer).showHint("本体の発熱を抑えるため自動字幕を一時停止しました");
            Locale.setDefault(Locale.ENGLISH);

            // Switching to cloud service clears thermalPaused immediately
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "deepgram");
            Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPGRAM_KEY, "dg-k");
            when(client.startCloud(anyString(), anyString(), anyString())).thenReturn(true);
            LiveCaptions.tick(v, v);
            assertFalse(LiveCaptions.thermalPaused);
            assertTrue(LiveCaptions.active);
        }
    }

    @Test
    public void stateChangesTranslationsCacheBackoffAndProviders() throws IOException {
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "both");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_TRANSLATE_LANGUAGE, "device");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_SERVICE, "google");

        // Cover CACHE removeEldestEntry (> MAX_CACHE)
        for (int i = 0; i <= LiveCaptions.MAX_CACHE + 2; i++) {
            LiveCaptions.CACHE.put("k" + i, new Translators.Answer(Translators.DONE, "v" + i, "en"));
        }
        assertEquals(LiveCaptions.MAX_CACHE, LiveCaptions.CACHE.size());
        LiveCaptions.CACHE.clear();

        CaptionLayer layer = mock(CaptionLayer.class);
        when(layer.appContext()).thenReturn(mock(Context.class));
        LiveCaptions.layer = layer;

        // handleStateChanged branches
        LiveCaptions.handleStateChanged(LocalAsrService.STATE_NO_MODEL, "");
        LiveCaptions.handleStateChanged(LocalAsrService.STATE_LOADING, "q4");
        LiveCaptions.handleStateChanged(LocalAsrService.STATE_ERROR, "AUTH_ERROR");
        LiveCaptions.handleStateChanged(LocalAsrService.STATE_ERROR, "API_KEY_MISSING");
        LiveCaptions.handleStateChanged(LocalAsrService.STATE_ERROR, "OTHER");
        LiveCaptions.handleStateChanged(LocalAsrService.STATE_RUNNING, "ok");
        verify(layer, org.mockito.Mockito.times(5)).showHint(anyString());

        AtomicInteger calls = new AtomicInteger();
        LiveCaptions.backend = (ctx, text, from, target, service, key) -> {
            calls.incrementAndGet();
            return new Translators.Answer(Translators.DONE, "こんにちは", "en");
        };

        // Null/blank caption ignored, partial ignored in translation mode
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), null, true, 1L);
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "   ", true, 1L);
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "Hel", false, 1L);
        assertEquals(0, calls.get());
        verify(layer, never()).pushFinal(anyString(), anyString());

        // Final translates and caches
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "Hello", true, 2L);
        assertEquals(1, calls.get());
        verify(layer).pushFinal("こんにちは", "Hello");

        // Stale seq ignored
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "Old", true, 1L);
        assertEquals(1, calls.get());

        // Cache hit in translated-only style
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "translated");
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "Hello", true, 3L);
        assertEquals(1, calls.get());
        verify(layer).pushFinal("こんにちは", "");

        // Same language skips translation
        LiveCaptions.detector = (ctx, text) -> new String[]{"ja", "Japanese"};
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "すでに日本語", true, 4L);
        verify(layer).pushFinal("すでに日本語", "");

        // Offline skips translation
        LiveCaptions.detector = (ctx, text) -> new String[]{"en", "English"};
        LiveCaptions.online = ctx -> false;
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "Offline line", true, 5L);
        verify(layer).pushFinal("Offline line", "");

        // RejectedExecutionException falls back cleanly
        LiveCaptions.online = ctx -> true;
        LiveCaptions.worker = r -> { throw new RejectedExecutionException("full"); };
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "Queue full", true, 6L);
        verify(layer).pushFinal("Queue full", "");

        // Network error & quota OUT / BAD_KEY trip backoff
        LiveCaptions.worker = Runnable::run;
        LiveCaptions.backend = (ctx, text, from, target, service, key) -> new Translators.Answer(Translators.OUT, null, "en");
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "Quota hit", true, 7L);
        assertTrue(LiveCaptions.retryAfter > 10_000L);

        LiveCaptions.retryAfter = 0L;
        LiveCaptions.backend = (ctx, text, from, target, service, key) -> new Translators.Answer(Translators.BAD_KEY, null, "en");
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "Bad key", true, 8L);
        assertTrue(LiveCaptions.retryAfter > 10_000L);

        LiveCaptions.retryAfter = 0L;
        LiveCaptions.backend = (ctx, text, from, target, service, key) -> { throw new IOException("offline"); };
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "Net fail", true, 9L);
        assertTrue(LiveCaptions.retryAfter > 10_000L);

        // Explicit non-device targetLanguage + null detector result + generation cancellation branches
        LiveCaptions.retryAfter = 0L;
        LiveCaptions.online = ctx -> true;
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_TRANSLATE_LANGUAGE, "ja");
        LiveCaptions.detector = (ctx, text) -> null;
        LiveCaptions.backend = (ctx, text, from, target, service, key) ->
                new Translators.Answer(Translators.DONE, "検出なし翻訳", "en");
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "Unknown source", true, 10L);
        verify(layer).pushFinal("検出なし翻訳", "");

        java.util.List<Runnable> queued = new java.util.ArrayList<>();
        LiveCaptions.worker = queued::add;
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "Stale gen 1", true, 11L);
        LiveCaptions.generation.incrementAndGet();
        queued.remove(0).run();

        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "Turned off before worker", true, 12L);
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, false);
        queued.remove(0).run();
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);

        LiveCaptions.worker = Runnable::run;
        LiveCaptions.backend = (ctx, text, from, target, service, key) -> {
            LiveCaptions.generation.incrementAndGet();
            return new Translators.Answer(Translators.DONE, "dropped", "en");
        };
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "Gen bumped mid-call", true, 13L);
        assertFalse(LiveCaptions.CACHE.keySet().stream().anyMatch(key -> key.endsWith("Gen bumped mid-call")));
    }

    @Test
    public void originalOnlyModeAndGearMenuAndRecapWork() {
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "original");
        CaptionLayer layer = mock(CaptionLayer.class);
        LiveCaptions.layer = layer;

        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "testing", false, 1L);
        verify(layer).showProvisional("testing");
        LiveCaptions.handleCaption(LiveCaptions.generation.get(), "testing done", true, 2L);
        verify(layer).pushFinal("testing done", "");

        assertTrue(LiveCaptions.captionsActive());
        assertNotNull(LiveCaptions.menuToggleLabel());
        assertNotNull(LiveCaptions.menuRecapLabel());

        Activity act = mock(Activity.class);
        when(act.getApplicationContext()).thenReturn(act);
        when(act.getSystemService(Context.CLIPBOARD_SERVICE)).thenReturn(mock(ClipboardManager.class));
        View shown = visibleView(act);

        AsrClient mockClient = mock(AsrClient.class);
        when(mockClient.isSessionOpen()).thenReturn(false, true, true);
        when(mockClient.requestRecap30s()).thenReturn(true, false);
        LiveCaptions.client = mockClient;

        try (MockedStatic<OnScreen> os = mockStatic(OnScreen.class);
             MockedStatic<Notice> notice = mockStatic(Notice.class, CALLS_REAL_METHODS);
             MockedStatic<Landscape> land = mockStatic(Landscape.class);
             org.mockito.MockedConstruction<android.app.AlertDialog.Builder> dlgBuilder =
                     org.mockito.Mockito.mockConstruction(android.app.AlertDialog.Builder.class, (mb, c) -> {
                         when(mb.setTitle(any(CharSequence.class))).thenReturn(mb);
                         when(mb.setMessage(any(CharSequence.class))).thenReturn(mb);
                         when(mb.setPositiveButton(any(CharSequence.class), any())).thenAnswer(inv -> {
                             DialogInterface.OnClickListener l = inv.getArgument(1);
                             if (l != null) l.onClick(mock(DialogInterface.class), DialogInterface.BUTTON_POSITIVE);
                             return mb;
                         });
                         when(mb.setNegativeButton(any(CharSequence.class), any())).thenReturn(mb);
                         when(mb.create()).thenReturn(mock(android.app.AlertDialog.class));
                     })) {
            // Null view branches
            os.when(OnScreen::view).thenReturn(null);
            LiveCaptions.toggleFromMenu();
            LiveCaptions.requestRecapFromMenu();
            LiveCaptions.showRecapDialog("txt", null, 5000L);
            LiveCaptions.handleRecap(LiveCaptions.generation.get(), "", 0L, "NO_AUDIO");

            os.when(OnScreen::view).thenReturn(shown);
            notice.when(() -> Notice.show(any(), anyString(), anyString())).thenAnswer(i -> null);
            land.when(() -> Landscape.activityOf(act)).thenReturn(act);

            LiveCaptions.requestRecapFromMenu(); // not open
            LiveCaptions.requestRecapFromMenu(); // started
            LiveCaptions.handleRecap(LiveCaptions.generation.get(), "", 0L, "NO_AUDIO");
            LiveCaptions.requestRecapFromMenu(); // failed to start
            notice.verify(() -> Notice.show(eq(act), eq("Could not start 30s recap"), anyString()));

            LiveCaptions.toggleFromMenu();
            assertTrue(LiveCaptions.menuOff);
            assertFalse(LiveCaptions.captionsActive());
            assertEquals("Live captions: Off", LiveCaptions.menuToggleLabel());
            LiveCaptions.toggleFromMenu();
            assertFalse(LiveCaptions.menuOff);
            assertEquals("Live captions: On", LiveCaptions.menuToggleLabel());

            // Empty recap branches
            LiveCaptions.handleRecap(LiveCaptions.generation.get(), "", 0L, "NO_AUDIO");
            LiveCaptions.handleRecap(LiveCaptions.generation.get(), null, 0L, "EMPTY");

            // Original recap & translated recap (with dialog, cache hit on repeat, null detector, failed translation, null view)
            LiveCaptions.handleRecap(LiveCaptions.generation.get(), "Original recap text", 15_000L, "");
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "both");
            LiveCaptions.backend = (ctx, text, from, target, service, key) ->
                    new Translators.Answer(Translators.DONE, "翻訳済み", "en");
            LiveCaptions.handleRecap(LiveCaptions.generation.get(), "English recap", 20_000L, "");
            // Repeat hits cached != null inside translateOnce
            LiveCaptions.handleRecap(LiveCaptions.generation.get(), "English recap", 20_000L, "");

            LiveCaptions.detector = (ctx, text) -> null;
            LiveCaptions.backend = (ctx, text, from, target, service, key) ->
                    new Translators.Answer(Translators.OUT, null, "en");
            LiveCaptions.handleRecap(LiveCaptions.generation.get(), "Quota recap", 10_000L, "");

            LiveCaptions.backend = (ctx, text, from, target, service, key) -> { throw new IOException("net"); };
            os.when(OnScreen::view).thenReturn(null);
            LiveCaptions.handleRecap(LiveCaptions.generation.get(), "Null view recap", 10_000L, "");
            os.when(OnScreen::view).thenReturn(shown);

            // Same language recap
            LiveCaptions.detector = (ctx, text) -> new String[]{"ja", "Japanese"};
            LiveCaptions.handleRecap(LiveCaptions.generation.get(), "日本語リキャップ", 10_000L, "");

            // Finishing activity skipped cleanly in showRecapDialog
            when(act.isFinishing()).thenReturn(true);
            LiveCaptions.showRecapDialog("skip", null, 5000L);
            when(act.isFinishing()).thenReturn(false);

            // RejectedExecutionException during recap translation falls back to original dialog
            LiveCaptions.detector = (ctx, text) -> new String[]{"en", "English"};
            LiveCaptions.worker = r -> { throw new RejectedExecutionException("full"); };
            LiveCaptions.handleRecap(LiveCaptions.generation.get(), "Fallback recap", 10_000L, "");
            LiveCaptions.worker = Runnable::run;
        }
    }

    @Test
    public void modelStatusShowsTheUsableFallbackAndVadWhileDownloadTargetsTheSelection() throws IOException {
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "local");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_MODEL, "q8");
        Context context = mock(Context.class);
        when(context.getNoBackupFilesDir()).thenReturn(temp.newFolder());
        TextView out = mock(TextView.class);
        TextView action = mock(TextView.class);
        try (MockedStatic<AsrModels> models = mockStatic(AsrModels.class, CALLS_REAL_METHODS)) {
            models.when(() -> AsrModels.isInstalled(context, AsrModels.Q4)).thenReturn(true);
            models.when(() -> AsrModels.startDownload(any(), any())).thenAnswer(i -> null);
            LiveCaptions.status(context, false, out, action);
            ArgumentCaptor<CharSequence> label = ArgumentCaptor.forClass(CharSequence.class);
            verify(out).setText(label.capture());
            String text = label.getValue().toString();
            assertTrue(text, text.contains(AsrModels.Q4.displayName));
            assertTrue(text, text.contains(AsrModels.Q8.displayName));
            assertFalse(text, text.contains("required"));
            assertTrue(text, text.contains("VAD") && text.contains("not downloaded"));
            ArgumentCaptor<View.OnClickListener> click = ArgumentCaptor.forClass(View.OnClickListener.class);
            verify(action).setOnClickListener(click.capture());
            click.getValue().onClick(action);
            models.verify(() -> AsrModels.startDownload(context, AsrModels.Q8));
            models.when(() -> AsrModels.isInstalled(context, AsrModels.VAD)).thenReturn(true);
            LiveCaptions.status(context, true, out, action);
            verify(out, times(2)).setText(label.capture());
            String ja = label.getValue().toString();
            assertTrue(ja, ja.contains(AsrModels.Q4.displayName) && ja.contains(AsrModels.Q8.displayName));
            assertTrue(ja, ja.contains("VAD") && ja.contains("保存済み"));
            models.when(() -> AsrModels.isInstalled(context, AsrModels.Q8)).thenReturn(true);
            LiveCaptions.status(context, false, out, action);
            verify(out, times(3)).setText(label.capture());
            assertFalse(label.getValue().toString().contains(AsrModels.Q4.displayName));
            models.when(() -> AsrModels.isInstalled(context, AsrModels.VAD)).thenReturn(false);
            models.when(AsrModels::downloadingVad).thenReturn(true);
            LiveCaptions.status(context, false, out, action);
            verify(out, times(4)).setText(label.capture());
            assertTrue(label.getValue().toString().contains("Downloading voice activity detection (VAD)"));
            models.when(AsrModels::isDownloading).thenReturn(true);
            models.when(AsrModels::isVerifying).thenReturn(true);
            LiveCaptions.status(context, true, out, action);
            verify(out, times(5)).setText(label.capture());
            String companion = label.getValue().toString();
            assertTrue(companion, companion.contains("VAD") && companion.contains("ダウンロード中"));
            assertFalse(companion.contains("SHA-256"));
            models.when(AsrModels::cancelling).thenReturn(true);
            LiveCaptions.status(context, true, out, action);
            verify(out, times(6)).setText(label.capture());
            assertTrue(label.getValue().toString().contains("中止しています"));
            verify(action, org.mockito.Mockito.atLeastOnce()).setVisibility(View.GONE);
        }
    }

    @Test
    public void statusCoversCloudAndLocalStatesAndKeys() {
        TextView out = mock(TextView.class);
        TextView btn = mock(TextView.class);
        Context ctx = mock(Context.class);

        // Deepgram missing & present key
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "deepgram");
        LiveCaptions.status(ctx, true, out, btn);
        LiveCaptions.status(ctx, false, out, btn);
        Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPGRAM_KEY, "dg-k");
        LiveCaptions.status(ctx, true, out, btn);
        LiveCaptions.status(ctx, false, out, btn);

        // OpenAI missing & present key
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "openai");
        LiveCaptions.status(ctx, true, out, btn);
        LiveCaptions.status(ctx, false, out, btn);
        Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_OPENAI_KEY, "oa-k");
        LiveCaptions.status(ctx, true, out, btn);
        LiveCaptions.status(ctx, false, out, btn);

        // DeepL key fallback to chat translate key
        assertEquals("", LiveCaptions.deepLKey());
        Switches.list(Features.LIST_CHAT_TRANSLATE_DEEPL_KEY, "chat-dl");
        assertEquals("chat-dl", LiveCaptions.deepLKey());
        Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPL_KEY, "cap-dl");
        assertEquals("cap-dl", LiveCaptions.deepLKey());

        // Local states: downloading (+ cancel click), verifying, installed (+ delete click), not installed (+ download click)
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "local");
        try (MockedStatic<AsrModels> models = mockStatic(AsrModels.class, CALLS_REAL_METHODS)) {
            models.when(AsrModels::isDownloading).thenReturn(true);
            models.when(AsrModels::isVerifying).thenReturn(false);
            models.when(AsrModels::progressPercent).thenReturn(42);
            LiveCaptions.status(ctx, true, out, btn);
            ArgumentCaptor<View.OnClickListener> cancelCap = ArgumentCaptor.forClass(View.OnClickListener.class);
            verify(btn).setOnClickListener(cancelCap.capture());
            cancelCap.getValue().onClick(btn);
            models.verify(AsrModels::cancelDownload);
            LiveCaptions.status(ctx, false, out, btn);

            models.when(AsrModels::isVerifying).thenReturn(true);
            LiveCaptions.status(ctx, true, out, btn);
            LiveCaptions.status(ctx, false, out, btn);

            models.when(AsrModels::isDownloading).thenReturn(false);
            models.when(() -> AsrModels.isInstalled(any(), any())).thenReturn(true);
            models.when(() -> AsrModels.deleteModel(any(), any())).thenReturn(true);
            LiveCaptions.status(ctx, true, out, btn);
            ArgumentCaptor<View.OnClickListener> clickCap = ArgumentCaptor.forClass(View.OnClickListener.class);
            verify(btn, org.mockito.Mockito.atLeastOnce()).setOnClickListener(clickCap.capture());
            clickCap.getValue().onClick(btn);
            LiveCaptions.status(ctx, false, out, btn);

            models.when(() -> AsrModels.isInstalled(any(), any())).thenReturn(false);
            models.when(AsrModels::lastError).thenReturn("HTTP 503");
            models.when(() -> AsrModels.startDownload(any(), any())).thenAnswer(i -> null);
            LiveCaptions.status(ctx, true, out, btn);
            ArgumentCaptor<View.OnClickListener> dlCap = ArgumentCaptor.forClass(View.OnClickListener.class);
            verify(btn, org.mockito.Mockito.atLeastOnce()).setOnClickListener(dlCap.capture());
            dlCap.getValue().onClick(btn);
            LiveCaptions.status(ctx, false, out, btn);
        }

        assertTrue(LiveCaptions.languagesMatch("en-US", "en"));
        assertTrue(LiveCaptions.languagesMatch("ja", "ja-JP"));
        assertFalse(LiveCaptions.languagesMatch("en", "ja"));
        assertFalse(LiveCaptions.languagesMatch(null, "ja"));
        assertFalse(LiveCaptions.languagesMatch("en", null));
    }

    private static Context contextWithCaptionsPrefs(boolean[] storedOff) {
        SharedPreferences prefs = mock(SharedPreferences.class);
        SharedPreferences.Editor editor = mock(SharedPreferences.Editor.class);
        when(prefs.getBoolean(LiveCaptions.KEY_MENU_OFF, false)).thenAnswer(i -> storedOff[0]);
        when(prefs.edit()).thenReturn(editor);
        when(editor.putBoolean(org.mockito.ArgumentMatchers.eq(LiveCaptions.KEY_MENU_OFF), anyBoolean())).thenAnswer(inv -> {
            storedOff[0] = inv.getArgument(1);
            return editor;
        });
        Context ctx = mock(Context.class);
        when(ctx.getApplicationContext()).thenReturn(ctx);
        when(ctx.getSharedPreferences(LiveCaptions.PREFS, Context.MODE_PRIVATE)).thenReturn(prefs);
        return ctx;
    }

    @Test
    public void turningOffInPlayerMenuStaysOffAcrossStreamsAndRefreshesMenu() throws Exception {
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "local");

        boolean[] storedOff = {false};
        Context ctx = contextWithCaptionsPrefs(storedOff);
        View streamA = visibleView(ctx);
        View streamB = visibleView(ctx);
        ViewGroup theatre = mock(ViewGroup.class);

        File model = temp.newFile("cohere-q4.gguf");
        AsrClient localClient = mock(AsrClient.class);
        when(localClient.isConnected()).thenReturn(true);
        when(localClient.isSessionOpen()).thenReturn(false, false);
        when(localClient.startLocalSession(any(), anyInt(), anyString(), anyBoolean(), anyBoolean())).thenReturn(true);
        LiveCaptions.client = localClient;

        try (MockedStatic<AsrModels> models = mockStatic(AsrModels.class);
             MockedStatic<OnScreen> os = mockStatic(OnScreen.class);
             MockedStatic<PlayerMenu> menu = mockStatic(PlayerMenu.class)) {
            models.when(() -> AsrModels.resolveActive(any(), anyString())).thenReturn(model);
            os.when(OnScreen::view).thenReturn(streamA);

            // 1. Stream A starts active on local ASR.
            LiveCaptions.attached(streamA, theatre);
            assertTrue(LiveCaptions.active);
            assertTrue(LiveCaptions.captionsActive());
            assertEquals("Live captions: On", LiveCaptions.menuToggleLabel());

            // 2. User turns Live captions OFF in player menu: stops session, updates labels, hides recap via refresh.
            LiveCaptions.toggleFromMenu();
            assertTrue(LiveCaptions.menuOff);
            assertTrue(storedOff[0]);
            assertFalse(LiveCaptions.active);
            assertFalse(LiveCaptions.captionsActive());
            assertEquals("Live captions: Off", LiveCaptions.menuToggleLabel());
            Locale.setDefault(Locale.JAPANESE);
            assertEquals("自動字幕：オフ", LiveCaptions.menuToggleLabel());
            Locale.setDefault(Locale.ENGLISH);
            verify(localClient).stopSession();
            menu.verify(PlayerMenu::refresh);

            // 3. Switching to Stream B keeps Live captions OFF on both attached() and tick(), and ignores late callbacks.
            os.when(OnScreen::view).thenReturn(streamB);
            LiveCaptions.attached(streamB, theatre);
            assertTrue(LiveCaptions.menuOff);
            assertFalse(LiveCaptions.active);
            LiveCaptions.tick(new Object(), streamB);
            assertFalse(LiveCaptions.active);
            assertFalse(LiveCaptions.captionsActive());
            assertEquals("Live captions: Off", LiveCaptions.menuToggleLabel());
            CaptionLayer offLayer = mock(CaptionLayer.class);
            when(offLayer.appContext()).thenReturn(ctx);
            LiveCaptions.layer = offLayer;
            LiveCaptions.LISTENER.onConnected();
            LiveCaptions.handleStateChanged(LocalAsrService.STATE_LOADING, "q4");
            LiveCaptions.handleCaption(LiveCaptions.generation.get(), "late caption", true, 100L);
            verify(offLayer, never()).showHint(anyString());
            verify(offLayer, never()).appContext();
            verify(offLayer, never()).pushFinal(anyString(), anyString());
            verify(localClient, org.mockito.Mockito.times(1))
                    .startLocalSession(any(), anyInt(), anyString(), anyBoolean(), anyBoolean());

            // 4. Explicitly turning Live captions back ON on Stream B restarts local session immediately.
            LiveCaptions.toggleFromMenu();
            assertFalse(LiveCaptions.menuOff);
            assertFalse(storedOff[0]);
            assertTrue(LiveCaptions.active);
            assertTrue(LiveCaptions.captionsActive());
            assertEquals("Live captions: On", LiveCaptions.menuToggleLabel());
            verify(localClient, org.mockito.Mockito.times(2))
                    .startLocalSession(any(), anyInt(), anyString(), anyBoolean(), anyBoolean());
            menu.verify(PlayerMenu::refresh, org.mockito.Mockito.times(2));

            // 5. When the master switch is OFF (G6), attached/tick never touch SharedPreferences and callbacks are ignored.
            Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, false);
            LiveCaptions.menuOffLoaded = false;
            Context untouched = mock(Context.class);
            View offStream = visibleView(untouched);
            LiveCaptions.attached(offStream, theatre);
            LiveCaptions.tick(new Object(), offStream);
            CaptionLayer disabledLayer = mock(CaptionLayer.class);
            when(disabledLayer.appContext()).thenReturn(untouched);
            LiveCaptions.layer = disabledLayer;
            LiveCaptions.LISTENER.onConnected();
            LiveCaptions.handleStateChanged(LocalAsrService.STATE_LOADING, "q4");
            LiveCaptions.handleCaption(LiveCaptions.generation.get(), "while disabled", true, 101L);
            verify(disabledLayer, never()).showHint(anyString());
            verify(disabledLayer, never()).pushFinal(anyString(), anyString());
            verify(untouched, never()).getSharedPreferences(anyString(), anyInt());

            // 6. An error inside toggleFromMenu trips Guard cleanly without crashing Twitch.
            Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
            Context brokenCtx = mock(Context.class);
            when(brokenCtx.getSharedPreferences(LiveCaptions.PREFS, Context.MODE_PRIVATE))
                    .thenThrow(new IllegalStateException("prefs locked"));
            View brokenView = visibleView(brokenCtx);
            os.when(OnScreen::view).thenReturn(brokenView);
            LiveCaptions.toggleFromMenu();
            assertTrue(Guard.failed(Features.PLAYBACK_LIVE_CAPTIONS));
        }
    }

    @Test
    public void turningOffInPlayerMenuPersistsAcrossAppRestart() {
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "deepgram");
        Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPGRAM_KEY, "dg-key");

        boolean[] storedOff = {false};
        Context ctx = contextWithCaptionsPrefs(storedOff);
        View stream = visibleView(ctx);
        ViewGroup theatre = mock(ViewGroup.class);

        AsrClient cloudClient = mock(AsrClient.class);
        when(cloudClient.startCloud("deepgram", "dg-key", "auto")).thenReturn(true);
        LiveCaptions.client = cloudClient;

        try (MockedStatic<OnScreen> os = mockStatic(OnScreen.class);
             MockedStatic<PlayerMenu> menu = mockStatic(PlayerMenu.class)) {
            os.when(OnScreen::view).thenReturn(stream);
            LiveCaptions.toggleFromMenu();
            assertTrue(storedOff[0]);

            // Simulate cold app restart: clear in-memory flags while SharedPreferences keeps menu_off=true (loaded once).
            LiveCaptions.menuOff = false;
            LiveCaptions.menuOffLoaded = false;
            assertEquals("Live captions: Off", LiveCaptions.menuToggleLabel());
            assertFalse(LiveCaptions.captionsActive());
            verify(ctx, org.mockito.Mockito.times(3)).getSharedPreferences(LiveCaptions.PREFS, Context.MODE_PRIVATE);

            LiveCaptions.menuOff = false;
            LiveCaptions.menuOffLoaded = false;
            LiveCaptions.attached(stream, theatre);
            assertTrue(LiveCaptions.menuOff);
            assertFalse(LiveCaptions.active);
            verify(cloudClient, never()).startCloud(anyString(), anyString(), anyString());
        }
    }

    @Test
    public void turningLiveCaptionsOnInSettingsClearsMenuOff() {
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        boolean[] storedOff = {false};
        Context ctx = contextWithCaptionsPrefs(storedOff);
        LiveCaptions.setMenuOff(ctx, true);
        assertTrue(LiveCaptions.menuOff);
        assertTrue(storedOff[0]);

        LiveCaptions.resumeFromSettings(ctx);
        assertFalse(LiveCaptions.menuOff);
        assertFalse(storedOff[0]);

        LiveCaptions.setMenuOff(null, false);
        assertFalse(LiveCaptions.menuOff);
    }

    @Test
    public void modeSummaryTranslationTogglePerChannelMemoryAndDeepLFallbackWork() throws Exception {
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, true);

        // Shared DeepL key fallback also picks up Danmaku's DeepL key when LiveCaptions & Chat have none
        Switches.list(Features.LIST_DANMAKU_TRANSLATE_DEEPL_KEY, "dm-dl-key");
        assertEquals("dm-dl-key", LiveCaptions.deepLKey());
        Switches.list(Features.LIST_DANMAKU_TRANSLATE_DEEPL_KEY);

        assertEquals("Caption history", LiveCaptions.menuHistoryLabel());
        Locale.setDefault(Locale.JAPANESE);
        assertEquals("字幕の履歴", LiveCaptions.menuHistoryLabel());
        Locale.setDefault(Locale.ENGLISH);

        ChannelMemoryTest.Store chStore = new ChannelMemoryTest.Store();
        Context ctx = mock(Context.class);
        when(ctx.getApplicationContext()).thenReturn(ctx);
        when(ctx.getSharedPreferences(ChannelMemory.FILE, Context.MODE_PRIVATE)).thenReturn(chStore);
        SharedPreferences capPrefs = mock(SharedPreferences.class);
        SharedPreferences.Editor capEd = mock(SharedPreferences.Editor.class);
        when(capPrefs.edit()).thenReturn(capEd);
        when(capEd.putBoolean(anyString(), anyBoolean())).thenReturn(capEd);
        when(ctx.getSharedPreferences(LiveCaptions.PREFS, Context.MODE_PRIVATE)).thenReturn(capPrefs);

        View shown = visibleView(ctx);
        ViewGroup theatre = mock(ViewGroup.class);
        Object presenter = new Object();
        Object stream = new Object();
        String[] activeChannel = {"alpha"};

        File model = temp.newFile("cohere-q4.gguf");
        AsrClient localClient = mock(AsrClient.class);
        when(localClient.isConnected()).thenReturn(true);
        when(localClient.isSessionOpen()).thenReturn(false);
        when(localClient.startLocalSession(any(), anyInt(), anyString(), anyBoolean(), anyBoolean())).thenReturn(true);
        LiveCaptions.client = localClient;

        try (MockedStatic<AsrModels> models = mockStatic(AsrModels.class);
             MockedStatic<OnScreen> os = mockStatic(OnScreen.class);
             MockedStatic<PlayerEvents> pe = mockStatic(PlayerEvents.class);
             MockedStatic<ChannelMemory> cm = mockStatic(ChannelMemory.class, CALLS_REAL_METHODS);
             MockedStatic<PlayerMenu> menu = mockStatic(PlayerMenu.class)) {
            models.when(() -> AsrModels.resolveActive(any(), anyString())).thenReturn(model);
            os.when(OnScreen::view).thenReturn(shown);
            os.when(OnScreen::presenter).thenReturn(presenter);
            pe.when(() -> PlayerEvents.applied(Features.PLAYBACK_CHANNEL_MEMORY)).thenReturn(true);
            cm.when(() -> ChannelMemory.streamOf(presenter)).thenReturn(stream);
            cm.when(() -> ChannelMemory.streamChannel(stream)).thenAnswer(i -> activeChannel[0]);

            // Mode summaries across engines, languages, translating on/off, EN & JA
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "local");
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_LANGUAGE, "auto");
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "both");
            assertEquals("On-device · Auto → JA", LiveCaptions.modeSummary(ctx));
            Locale.setDefault(Locale.JAPANESE);
            assertEquals("端末内 · 自動 → JA", LiveCaptions.modeSummary(ctx));
            Locale.setDefault(Locale.ENGLISH);

            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "deepgram");
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_LANGUAGE, "en");
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "translated");
            assertEquals("Deepgram · EN → JA", LiveCaptions.modeSummary(ctx));
            assertEquals("translated", LiveCaptions.displayStyle());

            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "openai");
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "original");
            assertEquals("OpenAI · EN", LiveCaptions.modeSummary(ctx));
            assertEquals("original", LiveCaptions.displayStyle());

            // 1. Per-channel toggle of translation & captions on channel "alpha" does NOT mutate "beta"
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "local");
            LiveCaptions.attached(shown, theatre);
            assertTrue(LiveCaptions.captionsActive());
            assertFalse(LiveCaptions.isTranslating(ctx));

            LiveCaptions.toggleTranslationFromMenu(); // turns translation ON for "alpha"
            assertTrue(LiveCaptions.isTranslating(ctx));
            assertEquals("both", LiveCaptions.displayStyle());

            LiveCaptions.toggleFromMenu(); // turns captions OFF for "alpha"
            assertFalse(LiveCaptions.captionsActive());

            // Switch to channel "beta" (no overrides): falls back to global captions ON & translation OFF!
            activeChannel[0] = "beta";
            assertTrue(LiveCaptions.captionsActive());
            assertFalse(LiveCaptions.isTranslating(ctx));

            // Back to "alpha" while ASR is active on "beta": attached() onto captions-OFF "alpha" pauses immediately!
            when(localClient.startLocalSession(any(), anyInt(), anyString(), anyBoolean(), anyBoolean())).thenReturn(true);
            activeChannel[0] = "beta";
            LiveCaptions.attached(shown, theatre);
            assertTrue(LiveCaptions.active);
            activeChannel[0] = "alpha";
            LiveCaptions.attached(shown, theatre);
            assertFalse("attached() onto captions-OFF channel pauses ASR immediately", LiveCaptions.active);
            assertFalse(LiveCaptions.captionsActive());
            assertTrue(LiveCaptions.isTranslating(ctx));
            LiveCaptions.toggleFromMenu(); // turn captions back ON on "alpha"
            assertTrue(LiveCaptions.captionsActive());

            // Screen rotation on "alpha" EVEN WITH ChannelMemory OFF preserves "ch:alpha" caption history & session override!
            Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, false);
            LiveCaptions.sessionTranslationOverride = ChannelMemory.ON;
            CaptionHistorySheet.record(CaptionHistorySheet.reserve(3_000L), "Kept across rotation", "");
            assertEquals(1, CaptionHistorySheet.snapshot().size());
            Object rotatedPresenter = new Object();
            cm.when(() -> ChannelMemory.streamOf(rotatedPresenter)).thenReturn(stream);
            os.when(OnScreen::presenter).thenReturn(rotatedPresenter);
            LiveCaptions.attached(visibleView(ctx), theatre);
            assertEquals("same channel login keeps history across rotation", 1, CaptionHistorySheet.snapshot().size());
            assertEquals(ChannelMemory.ON, LiveCaptions.sessionTranslationOverride);

            // Raid / delayed channel change in tick() clears old channel history and resets sessionTranslationOverride!
            activeChannel[0] = "beta";
            LiveCaptions.tick(rotatedPresenter, shown);
            assertTrue("raid channel change in tick() clears previous channel history", CaptionHistorySheet.snapshot().isEmpty());
            assertEquals(ChannelMemory.UNSET, LiveCaptions.sessionTranslationOverride);
            os.when(OnScreen::presenter).thenReturn(presenter);
            Switches.set(Features.PLAYBACK_CHANNEL_MEMORY, true);

            // 2. When no channel is on screen (e.g. clip -> channel == null), streamHistoryKey uses presenter identity
            // and switching to a second clip resets sessionTranslationOverride!
            activeChannel[0] = "";
            LiveCaptions.attached(shown, theatre);
            assertFalse(LiveCaptions.isTranslating(ctx));
            LiveCaptions.toggleTranslationFromMenu();
            assertTrue(LiveCaptions.isTranslating(ctx));
            Object clip2Presenter = new Object();
            os.when(OnScreen::presenter).thenReturn(clip2Presenter);
            LiveCaptions.attached(shown, theatre);
            assertFalse("new clip presenter resets sessionTranslationOverride", LiveCaptions.isTranslating(ctx));
            LiveCaptions.toggleTranslationFromMenu();
            LiveCaptions.toggleTranslationFromMenu();
            assertFalse(LiveCaptions.isTranslating(ctx));

            // Unpatched PLAYBACK_CHANNEL_MEMORY and null presenter streamHistoryKey fallbacks
            pe.when(() -> PlayerEvents.applied(Features.PLAYBACK_CHANNEL_MEMORY)).thenReturn(false);
            LiveCaptions.attached(shown, theatre);
            os.when(OnScreen::presenter).thenReturn(null);
            LiveCaptions.attached(shown, theatre);
            os.when(OnScreen::presenter).thenReturn(presenter);

            // Null view branch on toggleTranslationFromMenu
            os.when(OnScreen::view).thenReturn(null);
            LiveCaptions.toggleTranslationFromMenu();

            // Exception inside requestRecapFromMenu trips Guard and shuts down cleanly (G4)
            os.when(OnScreen::view).thenReturn(shown);
            LiveCaptions.client = localClient;
            when(localClient.isSessionOpen()).thenReturn(true);
            when(localClient.requestRecap30s()).thenThrow(new IllegalStateException("ipc dead"));
            LiveCaptions.requestRecapFromMenu();
            assertTrue(Guard.failed(Features.PLAYBACK_LIVE_CAPTIONS));
            java.util.Arrays.fill((boolean[]) PlayerFixture.read(Guard.class, "FAILED"), false);

            // Exception inside toggleTranslationFromMenu trips Guard cleanly
            View broken = visibleView(ctx);
            when(broken.getContext()).thenThrow(new IllegalStateException("broken ctx"));
            os.when(OnScreen::view).thenReturn(broken);
            LiveCaptions.toggleTranslationFromMenu();
            assertTrue(Guard.failed(Features.PLAYBACK_LIVE_CAPTIONS));
            assertFalse(LiveCaptions.captionsActive());
        }
    }
}

package io.github.sabopura.violatv.playback;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.media.AudioTrack;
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
import java.util.Locale;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicInteger;

import io.github.sabopura.violatv.chat.Translators;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class LiveCaptionsTest {
    @Rule
    public TemporaryFolder temp = new TemporaryFolder();
    private Locale savedLocale;

    @Before
    public void setUp() {
        savedLocale = Locale.getDefault();
        Locale.setDefault(Locale.ENGLISH);
        Switches.reset();
        LiveCaptions.shutdown();
        LiveCaptions.CACHE.clear();
        LiveCaptions.retryAfter = 0L;
        LiveCaptions.backoffMs = LiveCaptions.MIN_BACKOFF_MS;
        LiveCaptions.menuOff = false;
        LiveCaptions.menuOffLoaded = false;

        LiveCaptions.main = Runnable::run;
        LiveCaptions.worker = Runnable::run;
        LiveCaptions.clock = () -> 10_000L;
        LiveCaptions.online = ctx -> true;
        LiveCaptions.detector = (ctx, text) -> new String[]{"en", "English"};
        LiveCaptions.phoneLang = () -> "ja";
        LiveCaptions.backend = LiveCaptions::callProvider;
    }

    @After
    public void tearDown() {
        LiveCaptions.shutdown();
        LiveCaptions.main = work -> {};
        LiveCaptions.worker = LiveCaptions.OWN;
        LiveCaptions.backend = LiveCaptions::callProvider;
        LiveCaptions.detector = Translators::detect;
        LiveCaptions.phoneLang = Translators::phoneLanguage;
        Switches.reset();
        Locale.setDefault(savedLocale);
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

        AsrClient mockClient = mock(AsrClient.class);
        when(mockClient.isSessionOpen()).thenReturn(true);
        LiveCaptions.client = mockClient;
        LiveCaptions.active = true;
        LiveCaptions.activeSessionId = 77;

        ByteBuffer pcm = ByteBuffer.allocate(1920); // 10ms stereo 48kHz
        assertFalse(LiveCaptions.onRender(renderer, pcm, 1920, 0L));
        verify(mockClient).offerPcm(any(byte[].class));

        // Mismatched session is filtered out
        LiveCaptions.activeSessionId = 88;
        assertFalse(LiveCaptions.onRender(renderer, ByteBuffer.allocate(1920), 1920, 0L));

        assertFalse(LiveCaptions.onFlush(renderer));
        verify(mockClient).resetStream();
        assertFalse(LiveCaptions.onRelease(renderer));

        // Failure inside onRender, onFlush, onRelease, onTrackSession, tick, and left trip Guard cleanly
        doThrow(new RuntimeException("bad")).when(mockClient).offerPcm(any());
        LiveCaptions.activeSessionId = 77;
        LiveCaptions.onTrackSession(renderer, track);
        LiveCaptions.onRender(renderer, ByteBuffer.allocate(1920), 1920, 0L);
        assertTrue(Guard.failed(Features.PLAYBACK_LIVE_CAPTIONS));

        // Reset guard and cover catch blocks in onTrackSession (called=false rethrow & called=true Guard), onFlush, onRelease, tick, left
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
        doThrow(new RuntimeException("flush fail")).when(throwClient).resetStream();
        LiveCaptions.client = throwClient;
        LiveCaptions.onFlush(renderer);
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
        View badShown = mock(View.class);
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

        Context ctx = mock(Context.class);
        android.content.res.Resources res = mock(android.content.res.Resources.class);
        android.util.DisplayMetrics dm = new android.util.DisplayMetrics();
        dm.density = 2f;
        when(res.getDisplayMetrics()).thenReturn(dm);
        when(res.getIdentifier(anyString(), anyString(), any())).thenReturn(7);
        when(ctx.getResources()).thenReturn(res);
        when(ctx.getPackageName()).thenReturn("tv.twitch.android.app");
        when(ctx.getApplicationContext()).thenReturn(ctx);
        View player = mock(View.class);
        when(player.getContext()).thenReturn(ctx);
        when(player.getResources()).thenReturn(res);
        View videoHost = mock(View.class);
        when(videoHost.getWidth()).thenReturn(1080);
        when(videoHost.getHeight()).thenReturn(608);
        when(videoHost.getOverlay()).thenReturn(mock(android.view.ViewOverlay.class));
        ViewGroup theatre = mock(ViewGroup.class);
        when(theatre.findViewById(7)).thenReturn(videoHost);

        // Missing model shows hint
        File model = temp.newFile("q4.gguf");
        try (MockedStatic<AsrModels> models = mockStatic(AsrModels.class)) {
            models.when(() -> AsrModels.resolveActive(any(), anyString())).thenReturn(null);
            LiveCaptions.attached(player, theatre);
            assertFalse(LiveCaptions.active);

            // With model installed and mocked client connected
            AsrClient mockClient = mock(AsrClient.class);
            when(mockClient.isConnected()).thenReturn(true);
            when(mockClient.isSessionOpen()).thenReturn(false, true, true, true, true);
            when(mockClient.startLocalSession(any(), anyInt(), anyString(), anyBoolean(), anyBoolean())).thenReturn(true);
            LiveCaptions.client = mockClient;
            models.when(() -> AsrModels.resolveActive(any(), anyString())).thenReturn(model);

            LiveCaptions.tick(new Object(), player);
            assertTrue(LiveCaptions.active);

            // Second tick with isSessionOpen()==false exercises restart-session branch (line 323)
            LiveCaptions.tick(new Object(), player);

            // Third tick changing language calls updateConfig
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_LANGUAGE, "ja");
            LiveCaptions.tick(new Object(), player);
            verify(mockClient).updateConfig(anyString(), anyBoolean(), anyBoolean());

            // Exercise LISTENER callbacks directly
            LiveCaptions.LISTENER.onConnected();
            LiveCaptions.LISTENER.onStateChanged(LocalAsrService.STATE_LOADING, "q4");
            LiveCaptions.LISTENER.onCaption("Listener text", false, 99L);
            LiveCaptions.LISTENER.onRecapResult("", 0L, "NO_AUDIO");
            LiveCaptions.LISTENER.onDisconnected();
            assertFalse(LiveCaptions.active);

            // Switching to cloud without key -> hint, with key -> startCloud, then change lang -> updateConfig
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "deepgram");
            LiveCaptions.tick(new Object(), player);
            assertFalse(LiveCaptions.active);

            Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPGRAM_KEY, "dg-secret");
            when(mockClient.startCloud("deepgram", "dg-secret", "ja")).thenReturn(true);
            LiveCaptions.tick(new Object(), player);
            assertTrue(LiveCaptions.active);
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_LANGUAGE, "en");
            LiveCaptions.tick(new Object(), player);

            // Turning feature off stops session cleanly
            Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, false);
            LiveCaptions.tick(new Object(), player);
            assertFalse(LiveCaptions.active);
            LiveCaptions.left();
        }

        // Exercise OWN thread factory
        java.util.concurrent.CountDownLatch ownLatch = new java.util.concurrent.CountDownLatch(1);
        LiveCaptions.OWN.execute(ownLatch::countDown);
        assertTrue(ownLatch.await(3, java.util.concurrent.TimeUnit.SECONDS));
    }

    @Test
    public void stateChangesTranslationsCacheBackoffAndProviders() throws IOException {
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "both");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_TRANSLATE_LANGUAGE, "device");
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_SERVICE, "google");

        CaptionLayer layer = mock(CaptionLayer.class);
        when(layer.appContext()).thenReturn(mock(Context.class));
        LiveCaptions.layer = layer;

        // handleStateChanged branches
        LiveCaptions.handleStateChanged(LocalAsrService.STATE_NO_MODEL, "");
        LiveCaptions.handleStateChanged(LocalAsrService.STATE_LOADING, "q4");
        LiveCaptions.handleStateChanged(LocalAsrService.STATE_ERROR, "AUTH_ERROR");
        LiveCaptions.handleStateChanged(LocalAsrService.STATE_ERROR, "OTHER");
        verify(layer, org.mockito.Mockito.times(4)).showHint(anyString());

        AtomicInteger calls = new AtomicInteger();
        LiveCaptions.backend = (ctx, text, from, target, service, key) -> {
            calls.incrementAndGet();
            return new Translators.Answer(Translators.DONE, "こんにちは", "en");
        };

        // Partial ignored in translation mode
        LiveCaptions.handleCaption("Hel", false, 1L);
        assertEquals(0, calls.get());
        verify(layer, never()).pushFinal(anyString(), anyString());

        // Final translates and caches
        LiveCaptions.handleCaption("Hello", true, 2L);
        assertEquals(1, calls.get());
        verify(layer).pushFinal("こんにちは", "Hello");

        // Stale seq ignored
        LiveCaptions.handleCaption("Old", true, 1L);
        assertEquals(1, calls.get());

        // Cache hit in translated-only style
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "translated");
        LiveCaptions.handleCaption("Hello", true, 3L);
        assertEquals(1, calls.get());
        verify(layer).pushFinal("こんにちは", "");

        // Same language skips translation
        LiveCaptions.detector = (ctx, text) -> new String[]{"ja", "Japanese"};
        LiveCaptions.handleCaption("すでに日本語", true, 4L);
        verify(layer).pushFinal("すでに日本語", "");

        // Offline skips translation
        LiveCaptions.detector = (ctx, text) -> new String[]{"en", "English"};
        LiveCaptions.online = ctx -> false;
        LiveCaptions.handleCaption("Offline line", true, 5L);
        verify(layer).pushFinal("Offline line", "");

        // RejectedExecutionException falls back cleanly
        LiveCaptions.online = ctx -> true;
        LiveCaptions.worker = r -> { throw new RejectedExecutionException("full"); };
        LiveCaptions.handleCaption("Queue full", true, 6L);
        verify(layer).pushFinal("Queue full", "");

        // Network error & quota OUT trip backoff
        LiveCaptions.worker = Runnable::run;
        LiveCaptions.backend = (ctx, text, from, target, service, key) -> new Translators.Answer(Translators.OUT, null, "en");
        LiveCaptions.handleCaption("Quota hit", true, 7L);
        assertTrue(LiveCaptions.retryAfter > 10_000L);

        LiveCaptions.retryAfter = 0L;
        LiveCaptions.backend = (ctx, text, from, target, service, key) -> { throw new IOException("offline"); };
        LiveCaptions.handleCaption("Net fail", true, 8L);
        assertTrue(LiveCaptions.retryAfter > 10_000L);

        // callProvider dispatch to all 4 translators
        try (MockedStatic<Translators> tr = mockStatic(Translators.class)) {
            tr.when(() -> Translators.onPhone(any(), anyString(), anyString(), anyString()))
                    .thenReturn(new Translators.Answer(Translators.DONE, "dev", "en"));
            tr.when(() -> Translators.deepL(anyString(), anyString(), anyString()))
                    .thenReturn(new Translators.Answer(Translators.DONE, "dl", "en"));
            tr.when(() -> Translators.myMemory(anyString(), anyString(), anyString()))
                    .thenReturn(new Translators.Answer(Translators.DONE, "mm", "en"));
            tr.when(() -> Translators.google(anyString(), anyString()))
                    .thenReturn(new Translators.Answer(Translators.DONE, "gg", "en"));

            assertEquals(Translators.UNAVAILABLE, LiveCaptions.callProvider(null, "hi", null, "ja", "device", "").state);
            assertEquals("dev", LiveCaptions.callProvider(null, "hi", "en", "ja", "device", "").text);
            assertEquals("dl", LiveCaptions.callProvider(null, "hi", "en", "ja", "deepl", "k").text);
            assertEquals("mm", LiveCaptions.callProvider(null, "hi", "en", "ja", "mymemory", "").text);
            assertEquals("gg", LiveCaptions.callProvider(null, "hi", "en", "ja", "google", "").text);
        }
    }

    @Test
    public void originalOnlyModeAndGearMenuAndRecapWork() {
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "original");
        CaptionLayer layer = mock(CaptionLayer.class);
        LiveCaptions.layer = layer;

        LiveCaptions.handleCaption("testing", false, 1L);
        verify(layer).showProvisional("testing");
        LiveCaptions.handleCaption("testing done", true, 2L);
        verify(layer).pushFinal("testing done", "");

        assertTrue(LiveCaptions.recapShown());
        assertNotNull(LiveCaptions.menuToggleLabel());
        assertNotNull(LiveCaptions.menuRecapLabel());

        Activity act = mock(Activity.class);
        when(act.getApplicationContext()).thenReturn(act);
        when(act.getSystemService(Context.CLIPBOARD_SERVICE)).thenReturn(mock(ClipboardManager.class));
        View shown = mock(View.class);
        when(shown.getContext()).thenReturn(act);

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
            os.when(OnScreen::view).thenReturn(shown);
            notice.when(() -> Notice.show(any(), anyString(), anyString())).thenAnswer(i -> null);
            land.when(() -> Landscape.activityOf(act)).thenReturn(act);

            LiveCaptions.requestRecapFromMenu(); // not open
            LiveCaptions.requestRecapFromMenu(); // started
            LiveCaptions.requestRecapFromMenu(); // failed to start

            LiveCaptions.toggleFromMenu();
            assertTrue(LiveCaptions.menuOff);
            assertFalse(LiveCaptions.recapShown());
            assertEquals("Live captions: Off", LiveCaptions.menuToggleLabel());
            LiveCaptions.toggleFromMenu();
            assertFalse(LiveCaptions.menuOff);
            assertEquals("Live captions: On", LiveCaptions.menuToggleLabel());

            // Empty recap branches
            LiveCaptions.handleRecap("", 0L, "NO_AUDIO");
            LiveCaptions.handleRecap(null, 0L, "EMPTY");

            // Original recap & translated recap (with dialog)
            LiveCaptions.handleRecap("Original recap text", 15_000L, "");
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "both");
            LiveCaptions.backend = (ctx, text, from, target, service, key) ->
                    new Translators.Answer(Translators.DONE, "翻訳済み", "en");
            LiveCaptions.handleRecap("English recap", 20_000L, "");

            // Same language recap
            LiveCaptions.detector = (ctx, text) -> new String[]{"ja", "Japanese"};
            LiveCaptions.handleRecap("日本語リキャップ", 10_000L, "");

            // RejectedExecutionException during recap translation falls back to original dialog
            LiveCaptions.detector = (ctx, text) -> new String[]{"en", "English"};
            LiveCaptions.worker = r -> { throw new RejectedExecutionException("full"); };
            LiveCaptions.handleRecap("Fallback recap", 10_000L, "");
            LiveCaptions.worker = Runnable::run;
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
        Switches.list(Features.LIST_CHAT_TRANSLATE_DEEPL_KEY, "chat-dl");
        assertEquals("chat-dl", LiveCaptions.deepLKey());
        Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPL_KEY, "cap-dl");
        assertEquals("cap-dl", LiveCaptions.deepLKey());

        // Local states: downloading, verifying, installed, not installed with error
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "local");
        try (MockedStatic<AsrModels> models = mockStatic(AsrModels.class, CALLS_REAL_METHODS)) {
            models.when(AsrModels::isDownloading).thenReturn(true);
            models.when(AsrModels::isVerifying).thenReturn(false);
            models.when(AsrModels::progressPercent).thenReturn(42);
            LiveCaptions.status(ctx, true, out, btn);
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
            LiveCaptions.status(ctx, true, out, btn);
            LiveCaptions.status(ctx, false, out, btn);
        }

        assertTrue(LiveCaptions.languagesMatch("en-US", "en"));
        assertTrue(LiveCaptions.languagesMatch("ja", "ja-JP"));
        assertFalse(LiveCaptions.languagesMatch("en", "ja"));
        assertFalse(LiveCaptions.languagesMatch(null, "ja"));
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
        View streamA = mock(View.class);
        when(streamA.getContext()).thenReturn(ctx);
        View streamB = mock(View.class);
        when(streamB.getContext()).thenReturn(ctx);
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
            assertTrue(LiveCaptions.recapShown());
            assertEquals("Live captions: On", LiveCaptions.menuToggleLabel());

            // 2. User turns Live captions OFF in player menu: stops session, updates labels, hides recap via refresh.
            LiveCaptions.toggleFromMenu();
            assertTrue(LiveCaptions.menuOff);
            assertTrue(storedOff[0]);
            assertFalse(LiveCaptions.active);
            assertFalse(LiveCaptions.recapShown());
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
            assertFalse(LiveCaptions.recapShown());
            assertEquals("Live captions: Off", LiveCaptions.menuToggleLabel());
            CaptionLayer offLayer = mock(CaptionLayer.class);
            when(offLayer.appContext()).thenReturn(ctx);
            LiveCaptions.layer = offLayer;
            LiveCaptions.LISTENER.onConnected();
            LiveCaptions.handleStateChanged(LocalAsrService.STATE_LOADING, "q4");
            LiveCaptions.handleCaption("late caption", true, 100L);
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
            assertTrue(LiveCaptions.recapShown());
            assertEquals("Live captions: On", LiveCaptions.menuToggleLabel());
            verify(localClient, org.mockito.Mockito.times(2))
                    .startLocalSession(any(), anyInt(), anyString(), anyBoolean(), anyBoolean());
            menu.verify(PlayerMenu::refresh, org.mockito.Mockito.times(2));

            // 5. When the master switch is OFF (G6), attached/tick never touch SharedPreferences and callbacks are ignored.
            Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, false);
            LiveCaptions.menuOffLoaded = false;
            Context untouched = mock(Context.class);
            View offStream = mock(View.class);
            when(offStream.getContext()).thenReturn(untouched);
            LiveCaptions.attached(offStream, theatre);
            LiveCaptions.tick(new Object(), offStream);
            CaptionLayer disabledLayer = mock(CaptionLayer.class);
            when(disabledLayer.appContext()).thenReturn(untouched);
            LiveCaptions.layer = disabledLayer;
            LiveCaptions.LISTENER.onConnected();
            LiveCaptions.handleStateChanged(LocalAsrService.STATE_LOADING, "q4");
            LiveCaptions.handleCaption("while disabled", true, 101L);
            verify(disabledLayer, never()).showHint(anyString());
            verify(disabledLayer, never()).pushFinal(anyString(), anyString());
            verify(untouched, never()).getSharedPreferences(anyString(), anyInt());

            // 6. An error inside toggleFromMenu trips Guard cleanly without crashing Twitch.
            Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);
            Context brokenCtx = mock(Context.class);
            when(brokenCtx.getSharedPreferences(LiveCaptions.PREFS, Context.MODE_PRIVATE))
                    .thenThrow(new IllegalStateException("prefs locked"));
            View brokenView = mock(View.class);
            when(brokenView.getContext()).thenReturn(brokenCtx);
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
        View stream = mock(View.class);
        when(stream.getContext()).thenReturn(ctx);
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
            assertFalse(LiveCaptions.recapShown());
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
}

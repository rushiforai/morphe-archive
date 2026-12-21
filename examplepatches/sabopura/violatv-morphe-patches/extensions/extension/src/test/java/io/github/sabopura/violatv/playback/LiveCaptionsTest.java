package io.github.sabopura.violatv.playback;

import android.app.Activity;
import android.content.ClipData;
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
        LiveCaptions.shutdown();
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
        LiveCaptions.backend = LiveCaptions::callProvider;
        LiveCaptions.screenInteractive = LiveCaptions::isScreenInteractive;
        LiveCaptions.thermalStatus = ctx -> 0;
    }

    @After
    public void tearDown() {
        LiveCaptions.shutdown();
        LiveCaptions.sdk = savedSdk;
        LiveCaptions.screenInteractive = savedInteractive;
        LiveCaptions.thermalStatus = savedThermal;
        LiveCaptions.main = work -> {};
        LiveCaptions.worker = LiveCaptions.OWN;
        LiveCaptions.backend = LiveCaptions::callProvider;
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
            assertFalse(LiveCaptions.onRender(renderer, ByteBuffer.allocate(1920), 1920, 0L));
        }

        ByteBuffer pcm = ByteBuffer.allocate(1920); // 10ms stereo 48kHz
        assertFalse(LiveCaptions.onRender(renderer, pcm, 1920, 0L));
        verify(mockClient).offerPcm(any(byte[].class));

        // Unregistered renderer falls back to 48 kHz stereo default
        assertFalse(LiveCaptions.onRender(new Object(), ByteBuffer.allocate(1920), 1920, 0L));

        // Mismatched session is filtered out
        LiveCaptions.activeSessionId = 88;
        assertFalse(LiveCaptions.onRender(renderer, ByteBuffer.allocate(1920), 1920, 0L));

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
            verify(mockClient, org.mockito.Mockito.times(2)).offerPcm(any(byte[].class));

            os.when(() -> OnScreen.media(onScreenPresenter)).thenReturn(onScreenMedia);
            lc.when(() -> LiveCaptions.sessionOfPlayer(onScreenMedia)).thenReturn(0);
            assertEquals(-1, LiveCaptions.resolveTargetSessionId());
            lc.when(() -> LiveCaptions.sessionOfPlayer(onScreenMedia)).thenReturn(77);
            assertFalse(LiveCaptions.onRender(renderer, ByteBuffer.allocate(1920), 1920, 0L));
            assertEquals(77, LiveCaptions.activeSessionId);
            verify(mockClient, org.mockito.Mockito.times(3)).offerPcm(any(byte[].class));
        }

        // When no Native Theatre presenter is on screen (OnScreen.presenter() == null, e.g. React Native player),
        // targetSession == 0 allows transcription rather than dropping frames.
        LiveCaptions.activeSessionId = 0;
        assertEquals(0, LiveCaptions.resolveTargetSessionId());
        assertFalse(LiveCaptions.onRender(renderer, ByteBuffer.allocate(1920), 1920, 0L));
        verify(mockClient, org.mockito.Mockito.times(4)).offerPcm(any(byte[].class));

        assertFalse(LiveCaptions.onFlush(renderer));
        verify(mockClient).resetStream();
        assertFalse(LiveCaptions.onRelease(null));
        assertFalse(LiveCaptions.onRelease(renderer));

        // Failure inside onRender, onFlush, onRelease, onTrackSession, attached, tick, and left trip Guard cleanly
        doThrow(new RuntimeException("bad")).when(mockClient).offerPcm(any());
        LiveCaptions.activeSessionId = 77;
        LiveCaptions.onTrackSession(renderer, track);
        LiveCaptions.onRender(renderer, ByteBuffer.allocate(1920), 1920, 0L);
        assertTrue(Guard.failed(Features.PLAYBACK_LIVE_CAPTIONS));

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

            LiveCaptions.tick(new Object(), player);
            assertTrue(LiveCaptions.active);
            models.verify(() -> AsrModels.ensureVadAsync(ctx));

            // Second tick with isSessionOpen()==false exercises restart-session branch
            LiveCaptions.tick(new Object(), player);

            // Third tick changing language calls updateConfig
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_LANGUAGE, "ja");
            LiveCaptions.tick(new Object(), player);
            verify(mockClient).updateConfig(anyString(), anyBoolean(), anyBoolean());

            // Exercise LISTENER callbacks directly (with visible view and hidden view)
            os.when(OnScreen::view).thenReturn(player);
            LiveCaptions.LISTENER.onConnected();
            when(player.isShown()).thenReturn(false);
            LiveCaptions.LISTENER.onConnected();
            when(player.isShown()).thenReturn(true);
            os.when(OnScreen::view).thenReturn(null);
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
            when(mockClient.isSessionOpen()).thenReturn(true);
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_LANGUAGE, "en");
            LiveCaptions.tick(new Object(), player);

            // OpenAI service branch in ensureStarted
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "openai");
            Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_OPENAI_KEY, "oa-secret");
            when(mockClient.startCloud("openai", "oa-secret", "en")).thenReturn(true);
            LiveCaptions.tick(new Object(), player);

            // Null shown view or turning feature off stops session cleanly
            LiveCaptions.tick(new Object(), null);
            assertFalse(LiveCaptions.active);
            Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, false);
            LiveCaptions.tick(new Object(), player);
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
        LiveCaptions.handleCaption("dropped without layer", true, 500L);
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
            LiveCaptions.tick(new Object(), v);
            assertTrue(LiveCaptions.active);
            assertTrue(sessionOpen[0]);

            // 2. Screen turns off in pocket -> pauses local :asr session immediately!
            interactive[0] = false;
            LiveCaptions.tick(new Object(), v);
            assertFalse(LiveCaptions.active);
            assertFalse(sessionOpen[0]);

            // 3. Screen unlocks -> resumes local :asr automatically!
            interactive[0] = true;
            LiveCaptions.tick(new Object(), v);
            assertTrue(LiveCaptions.active);
            assertTrue(sessionOpen[0]);

            // 4. Switch to paid Deepgram cloud ASR -> backgrounding app pauses paid session immediately, returning resumes!
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "deepgram");
            Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPGRAM_KEY, "dg-paid-key");
            LiveCaptions.tick(new Object(), v);
            assertTrue(LiveCaptions.active);
            assertTrue(sessionOpen[0]);

            when(v.getWindowVisibility()).thenReturn(View.INVISIBLE);
            LiveCaptions.tick(new Object(), v);
            assertFalse("Paid CloudAsr must stop when user backgrounds Twitch", LiveCaptions.active);
            assertFalse(sessionOpen[0]);

            when(v.getWindowVisibility()).thenReturn(View.VISIBLE);
            LiveCaptions.tick(new Object(), v);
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
            LiveCaptions.tick(new Object(), v);
            assertTrue(LiveCaptions.active);
            verify(client).startLocalSession(eq(model), eq(4), anyString(), eq(true), eq(true));

            // 2. Status == 2 (MODERATE): suppresses emitPartials -> false on 4 threads
            thermal[0] = LiveCaptions.THERMAL_MODERATE;
            LiveCaptions.tick(new Object(), v);
            verify(client).updateConfig(anyString(), eq(true), eq(false));
            assertTrue(LiveCaptions.active);

            // 3. Status == 3 (SEVERE): suppresses emitPartials AND steps threads down from 4 -> 2 (latches thermalThrottled)
            thermal[0] = LiveCaptions.THERMAL_SEVERE;
            LiveCaptions.tick(new Object(), v);
            verify(client).startLocalSession(eq(model), eq(2), anyString(), eq(true), eq(false));
            assertTrue(LiveCaptions.thermalThrottled);
            assertTrue(LiveCaptions.active);

            // 3b. Oscillating 3 (SEVERE) <-> 2 (MODERATE) keeps thermalThrottled latched so Cohere model is NOT reloaded!
            org.mockito.Mockito.clearInvocations(client);
            thermal[0] = LiveCaptions.THERMAL_MODERATE;
            LiveCaptions.tick(new Object(), v);
            assertTrue(LiveCaptions.thermalThrottled);
            verify(client, never()).startLocalSession(any(), anyInt(), anyString(), anyBoolean(), anyBoolean());
            thermal[0] = LiveCaptions.THERMAL_SEVERE;
            LiveCaptions.tick(new Object(), v);
            assertTrue(LiveCaptions.thermalThrottled);
            verify(client, never()).startLocalSession(any(), anyInt(), anyString(), anyBoolean(), anyBoolean());

            // Cooling below THERMAL_MODERATE (status == 1 LIGHT) clears thermalThrottled and restores 4 threads + partials
            thermal[0] = 1;
            LiveCaptions.tick(new Object(), v);
            assertFalse(LiveCaptions.thermalThrottled);
            verify(client).startLocalSession(eq(model), eq(4), anyString(), eq(true), eq(true));
            org.mockito.Mockito.clearInvocations(client);

            // 4. Status >= 4 (CRITICAL): pauses local ASR session and shows cooldown hint (EN & JA)
            thermal[0] = LiveCaptions.THERMAL_CRITICAL;
            LiveCaptions.tick(new Object(), v);
            assertFalse(LiveCaptions.active);
            assertTrue(LiveCaptions.thermalPaused);
            verify(mockLayer).showHint("Paused captions to let phone cool down");

            // Repeat tick at CRITICAL does not spam showHint; dropping to SEVERE (3 > 2) stays paused (hysteresis)
            LiveCaptions.tick(new Object(), v);
            thermal[0] = LiveCaptions.THERMAL_SEVERE;
            LiveCaptions.tick(new Object(), v);
            assertFalse(LiveCaptions.active);
            assertTrue(LiveCaptions.thermalPaused);
            verify(mockLayer, org.mockito.Mockito.times(1)).showHint(anyString());

            // 5. Dropping back to <= 2 (MODERATE) clears thermalPaused and automatically resumes on 4 threads (partials false)
            thermal[0] = LiveCaptions.THERMAL_MODERATE;
            LiveCaptions.tick(new Object(), v);
            assertFalse(LiveCaptions.thermalPaused);
            assertTrue(LiveCaptions.active);
            verify(client).startLocalSession(eq(model), eq(4), anyString(), eq(true), eq(false));

            // Also verify Japanese cooldown hint text
            Locale.setDefault(Locale.JAPANESE);
            thermal[0] = LiveCaptions.THERMAL_CRITICAL + 1;
            LiveCaptions.tick(new Object(), v);
            verify(mockLayer).showHint("本体の発熱を抑えるため自動字幕を一時停止しました");
            Locale.setDefault(Locale.ENGLISH);

            // Switching to cloud service clears thermalPaused immediately
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE, "deepgram");
            Switches.list(Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPGRAM_KEY, "dg-k");
            when(client.startCloud(anyString(), anyString(), anyString())).thenReturn(true);
            LiveCaptions.tick(new Object(), v);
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
        LiveCaptions.handleCaption(null, true, 1L);
        LiveCaptions.handleCaption("   ", true, 1L);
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

        // Network error & quota OUT / BAD_KEY trip backoff
        LiveCaptions.worker = Runnable::run;
        LiveCaptions.backend = (ctx, text, from, target, service, key) -> new Translators.Answer(Translators.OUT, null, "en");
        LiveCaptions.handleCaption("Quota hit", true, 7L);
        assertTrue(LiveCaptions.retryAfter > 10_000L);

        LiveCaptions.retryAfter = 0L;
        LiveCaptions.backend = (ctx, text, from, target, service, key) -> new Translators.Answer(Translators.BAD_KEY, null, "en");
        LiveCaptions.handleCaption("Bad key", true, 8L);
        assertTrue(LiveCaptions.retryAfter > 10_000L);

        LiveCaptions.retryAfter = 0L;
        LiveCaptions.backend = (ctx, text, from, target, service, key) -> { throw new IOException("offline"); };
        LiveCaptions.handleCaption("Net fail", true, 9L);
        assertTrue(LiveCaptions.retryAfter > 10_000L);

        // Explicit non-device targetLanguage + null detector result + generation cancellation branches
        LiveCaptions.retryAfter = 0L;
        LiveCaptions.online = ctx -> true;
        Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_TRANSLATE_LANGUAGE, "ja");
        LiveCaptions.detector = (ctx, text) -> null;
        LiveCaptions.backend = (ctx, text, from, target, service, key) ->
                new Translators.Answer(Translators.DONE, "検出なし翻訳", "en");
        LiveCaptions.handleCaption("Unknown source", true, 10L);
        verify(layer).pushFinal("検出なし翻訳", "");

        java.util.List<Runnable> queued = new java.util.ArrayList<>();
        LiveCaptions.worker = queued::add;
        LiveCaptions.handleCaption("Stale gen 1", true, 11L);
        LiveCaptions.generation.incrementAndGet();
        queued.remove(0).run();

        LiveCaptions.handleCaption("Turned off before worker", true, 12L);
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, false);
        queued.remove(0).run();
        Switches.set(Features.PLAYBACK_LIVE_CAPTIONS, true);

        LiveCaptions.worker = Runnable::run;
        LiveCaptions.backend = (ctx, text, from, target, service, key) -> {
            LiveCaptions.generation.incrementAndGet();
            return new Translators.Answer(Translators.DONE, "dropped", "en");
        };
        LiveCaptions.handleCaption("Gen bumped mid-call", true, 13L);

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
            LiveCaptions.handleRecap("", 0L, "NO_AUDIO");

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

            // Original recap & translated recap (with dialog, cache hit on repeat, null detector, failed translation, null view)
            LiveCaptions.handleRecap("Original recap text", 15_000L, "");
            Switches.choose(Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_STYLE, "both");
            LiveCaptions.backend = (ctx, text, from, target, service, key) ->
                    new Translators.Answer(Translators.DONE, "翻訳済み", "en");
            LiveCaptions.handleRecap("English recap", 20_000L, "");
            // Repeat hits cached != null inside translateOnce
            LiveCaptions.handleRecap("English recap", 20_000L, "");

            LiveCaptions.detector = (ctx, text) -> null;
            LiveCaptions.backend = (ctx, text, from, target, service, key) ->
                    new Translators.Answer(Translators.OUT, null, "en");
            LiveCaptions.handleRecap("Quota recap", 10_000L, "");

            LiveCaptions.backend = (ctx, text, from, target, service, key) -> { throw new IOException("net"); };
            os.when(OnScreen::view).thenReturn(null);
            LiveCaptions.handleRecap("Null view recap", 10_000L, "");
            os.when(OnScreen::view).thenReturn(shown);

            // Same language recap
            LiveCaptions.detector = (ctx, text) -> new String[]{"ja", "Japanese"};
            LiveCaptions.handleRecap("日本語リキャップ", 10_000L, "");

            // Finishing activity skipped cleanly in showRecapDialog
            when(act.isFinishing()).thenReturn(true);
            LiveCaptions.showRecapDialog("skip", null, 5000L);
            when(act.isFinishing()).thenReturn(false);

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
            View offStream = visibleView(untouched);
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
            CaptionHistorySheet.record("Kept across rotation", "", 3_000L);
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

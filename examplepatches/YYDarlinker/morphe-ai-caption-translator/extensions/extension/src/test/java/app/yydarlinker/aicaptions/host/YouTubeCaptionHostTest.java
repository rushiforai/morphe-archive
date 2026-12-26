package app.yydarlinker.aicaptions.host;

import app.yydarlinker.aicaptions.diagnostics.CaptionDiagnostics;
import app.yydarlinker.aicaptions.overlay.CaptionOverlay;
import app.yydarlinker.aicaptions.appearance.MorpheCaptionStyleMirror;
import app.yydarlinker.aicaptions.overlay.CaptionUiGeometryFixture;
import app.yydarlinker.aicaptions.settings.AiCaptionConfig;
import app.yydarlinker.aicaptions.settings.CaptionQuickToggle;

import static app.morphe.extension.youtube.shared.PlayerType.*;
import static org.junit.Assert.*;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.media.session.PlaybackState;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;

import app.morphe.extension.youtube.patches.MiniplayerPatch;
import app.morphe.extension.youtube.patches.captions.CaptionOriginalLanguage;
import app.morphe.extension.youtube.patches.VideoInformation;
import app.morphe.extension.youtube.shared.VideoState;
import app.yydarlinker.aicaptions.TranslationRuntime;
import app.yydarlinker.aicaptions.RebuildController;

import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.Test;
import org.junit.After;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.annotation.LooperMode;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowPhoneWindow;
import org.robolectric.util.ReflectionHelpers;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, shadows = {CaptionUiGeometryFixture.Geometry.class, YouTubeHostFixture.Flags.class,
        YouTubeHostFixture.Model.class, YouTubeHostFixture.Credentials.class, YouTubeHostFixture.Menus.class})
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
public class YouTubeCaptionHostTest extends YouTubeHostFixture {
    private void dismissWatch() {
        for (int i = 0; i < 3; i++) {
            type(WATCH_WHILE_SLIDING_MINIMIZED_DISMISSED);
            type(WATCH_WHILE_MINIMIZED);
        }
        type(NONE);
        assertEquals("", CaptionSession.video());
        assertFalse(CaptionActions.isVisibleActive());
    }

    private long events(String stage) {
        return CaptionDiagnostics.history(activity).lines().filter(line -> line.contains(" " + stage + " ")).count();
    }

    @Test public void w01DismissBounceReopensWithoutId() {
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        Track track = source(FIRST, "en");
        captionButton("Turn off captions");
        commit(manager, track, Origin.PREFERRED_TRACK, 1);
        awaitCaption(ORIGINAL);
        long visit = ownerEpoch(), generation = CaptionRuntimePorts.liveGeneration();
        dismissWatch();
        assertFalse(shows(ORIGINAL));
        type(WATCH_WHILE_MAXIMIZED);
        commit(manager, track, Origin.DEFAULT, 2);
        awaitCaption(ORIGINAL);
        assertTrue(ownerEpoch() > visit);
        assertTrue(CaptionRuntimePorts.liveGeneration() > generation);
        assertEquals(2, events("SESSION_ACTIVATE"));
        assertEquals(1, events("VISIT_RETIRE"));
    }

    @Test public void w01DismissAllowsReconciliationAndShortsOnSameActivity() {
        install(true);
        regular(FIRST);
        commit(new Manager(FIRST), source(FIRST, "en"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(ORIGINAL);
        dismissWatch();
        assertEquals(CaptionPlayer.COMPACT, CaptionPlayer.state());
        long epoch = ownerEpoch();
        CaptionPlayer.setOwner(activity);
        assertEquals(epoch, ownerEpoch());
        current = WATCH_WHILE_MAXIMIZED;
        CaptionPlayer.reconcileCurrentPlayerTypeIfUnsettled();
        assertEquals(CaptionPlayer.REGULAR, CaptionPlayer.state());

        dismissWatch();
        shorts(true, true);
        video(SECOND);
        frames();
        commit(new Manager(SECOND), source(SECOND, "en"), Origin.DEFAULT, 2);
        awaitCaption(ORIGINAL);
    }

    @Test public void w01SlideBackKeepsVisit() {
        install(true);
        regular(FIRST);
        commit(new Manager(FIRST), source(FIRST, "en"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(ORIGINAL);
        long visit = ownerEpoch();
        type(WATCH_WHILE_SLIDING_MINIMIZED_DISMISSED);
        type(WATCH_WHILE_MINIMIZED);
        type(WATCH_WHILE_MAXIMIZED);
        awaitCaption(ORIGINAL);
        assertEquals(visit, ownerEpoch());
        assertEquals(1, events("SESSION_ACTIVATE"));
    }

    @Test public void w02ThreeVisitsReuseManagerAndTrack() {
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        Track track = source(FIRST, "en");
        for (int i = 0; i < 3; i++) {
            if (i > 0) dismissWatch();
            commit(manager, track, Origin.PREFERRED_TRACK, 1);
            type(WATCH_WHILE_MAXIMIZED);
            awaitCaption(ORIGINAL);
            time(0);
        }
        assertEquals(3, events("VISIT_OPEN"));
        assertEquals(3, events("SESSION_ACTIVATE"));
    }

    private Manager startShort() {
        install(true);
        shorts(true, true);
        video(FIRST);
        type(NONE);
        Manager manager = new Manager(FIRST);
        commit(manager, source(FIRST, "en"), Origin.DEFAULT, 2);
        awaitCaption(ORIGINAL);
        return manager;
    }

    @Test public void s01SurfaceBeforeTrackWithoutId() {
        Manager manager = startShort();
        shorts(false, false);
        shorts(true, true);
        frames();
        commit(manager, source(FIRST, "en"), Origin.DEFAULT, 2);
        awaitCaption(ORIGINAL);
        assertEquals(2, events("SESSION_ACTIVATE"));
    }

    @Test public void s01PendingUserOffSurvivesDefaultReplay() {
        Manager manager = startShort();
        shorts(false, false);
        commit(manager, null, Origin.PREFERRED_TRACK, 1);
        commit(manager, source(FIRST, "en"), Origin.DEFAULT, 2);
        shorts(true, true);
        frames();
        time(0);
        assertEquals(NativeCaptionBridge.USER_OFF, NativeCaptionBridge.ccState());
        assertFalse(CaptionActions.isVisibleActive());
        assertEquals(1, events("SESSION_ACTIVATE"));
    }

    @Test public void s02EarlyTrackAndLateWorkAcrossAba() throws Exception {
        install(true);
        shorts(true, true);
        video(FIRST);
        type(NONE);
        Manager manager = new Manager(FIRST);
        holdFirstModel = true;
        commit(manager, translated(FIRST, "fr"), Origin.DEFAULT, 2);
        frames();
        await(() -> modelStarted.getCount() == 0, "modelStarted");
        worker(() -> AiCaptionHook.onVideoTime(8000));
        manager.video = SECOND;
        commit(manager, source(SECOND, "en"), Origin.DEFAULT, 2);
        video(SECOND);
        awaitCaption(ORIGINAL);
        manager.video = FIRST;
        commit(manager, translated(FIRST, "de"), Origin.DEFAULT, 2);
        video(FIRST);
        releaseModel.countDown();
        awaitCaption(GERMAN);
        assertFalse(shows(FRENCH));
        assertEquals(3, events("SESSION_ACTIVATE"));
    }

    @Test public void s03NativeResetStopsOnceAndWaitsForFreshTrack() {
        Manager manager = startShort();
        idle(714);
        commit(manager, null, Origin.DEFAULT, 2);
        time(0);
        assertEquals(NativeCaptionBridge.NATIVE_RESET, NativeCaptionBridge.ccState());
        assertFalse(CaptionActions.isVisibleActive());
        assertEquals(1, events("SESSION_STOP"));
        assertTrue(CaptionDiagnostics.history(activity).contains("reason=NATIVE_TRACK_RESET"));
        assertTrue(AiCaptionConfig.enabled(activity));
        video(SECOND);
        commit(new Manager(SECOND), source(SECOND, "en"), Origin.DEFAULT, 2);
        awaitCaption(ORIGINAL);
    }

    @Test public void s03UnattributedSuppressionPreservesIntent() {
        Manager manager = startShort();
        idle(258);
        Track off = new Track("DISABLE_CAPTIONS_OPTION", "", "");
        commit(manager, off, Origin.DEFAULT, 2);
        commit(manager, off, Origin.DEFAULT, 2);
        commit(manager, source(FIRST, "en"), Origin.DEFAULT, 2);
        time(0);
        assertFalse(CaptionActions.isVisibleActive());
        assertEquals(1, events("SESSION_STOP"));
        assertTrue(CaptionDiagnostics.history(activity).contains("reason=NATIVE_SUPPRESSION_UNATTRIBUTED"));
        assertTrue(AiCaptionConfig.enabled(activity));
        video(SECOND);
        commit(new Manager(SECOND), source(SECOND, "en"), Origin.DEFAULT, 2);
        awaitCaption(ORIGINAL);
    }

    @Test public void c08FailedActivationRetriesAndDirectStopRevokesKey() {
        install(true);
        regular(FIRST);
        RebuildController.video(SECOND);
        commit(new Manager(FIRST), source(FIRST, "en"), Origin.PREFERRED_TRACK, 1);
        assertFalse(CaptionActions.isVisibleActive());
        await(() -> CaptionDiagnostics.history(activity).contains("reason=ACTIVATION_FAILED"),
                "failed activation");
        RebuildController.video(FIRST);
        time(0);
        awaitCaption(ORIGINAL);
        RebuildController.stop();
        time(0);
        awaitCaption(ORIGINAL);
    }

    @Test public void c02PausedCacheReentryWithoutPlaybackHook() {
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        Track track = translated(FIRST, "fr");
        commit(manager, track, Origin.PREFERRED_TRACK, 1);
        awaitCaption(FRENCH);
        VideoState.current = VideoState.PAUSED;
        dismissWatch();
        type(WATCH_WHILE_MAXIMIZED);
        commit(manager, track, Origin.PREFERRED_TRACK, 1);
        awaitCaption(FRENCH);
        assertTrue(CaptionDiagnostics.history(activity).contains("cache_hits=1"));
        assertEquals(1, modelRequests.size());
    }

    @Test public void c02BootstrapHitSubmitsRenderBeforeAnyTick() throws Exception {
        install(true);
        regular(FIRST);
        VideoState.current = VideoState.PAUSED;
        commit(new Manager(FIRST), translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(FRENCH);

        // Re-reserve the real cached block as a bootstrap lookup. Keep the main looper
        // frozen until the worker returns, so neither a timer nor a layout can render it.
        Object session = ReflectionHelpers.getStaticField(RebuildController.class, "active");
        List<?> blocks = ReflectionHelpers.getField(session, "blocks");
        Object work = ReflectionHelpers.getField(session, "work");
        Object[] slots = ReflectionHelpers.getField(work, "slots");
        Class<?> lookup = Class.forName(RebuildController.class.getName() + "$CacheLookup");
        var constructor = lookup.getDeclaredConstructor(session.getClass(), blocks.get(0).getClass(), boolean.class);
        constructor.setAccessible(true);
        var restore = RebuildController.class.getDeclaredMethod("restoreCandidate", session.getClass(), lookup);
        restore.setAccessible(true);
        Object reservation;
        long before;
        synchronized (session) {
            ReflectionHelpers.setField(slots[0], "accepted", null);
            ReflectionHelpers.setField(slots[0], "cacheReading", true);
            ReflectionHelpers.setField(session, "lastShown", "");
            reservation = constructor.newInstance(session, blocks.get(0), true);
            before = ReflectionHelpers.getField(session, "renderSubmission");
        }
        worker(() -> {
            try {
                restore.invoke(null, session, reservation);
            } catch (ReflectiveOperationException failure) {
                throw new AssertionError(failure);
            }
        });
        assertNotNull(ReflectionHelpers.getField(slots[0], "accepted"));
        assertTrue((long) ReflectionHelpers.getField(session, "renderSubmission") > before);
    }

    @Test public void c03SameVideoRejectsQueuedClockAndResetsMovement() throws Exception {
        install(true);
        regular(FIRST);
        VideoState.current = VideoState.PAUSED;
        VideoInformation.position = 1000;
        clock();
        idle(300);
        VideoInformation.position = 1300;
        assertEquals(PlaybackState.STATE_PLAYING, clock().state);
        worker(() -> AiCaptionHook.onVideoTime(8000));
        dismissWatch();
        type(WATCH_WHILE_MAXIMIZED);
        assertEquals(PlaybackState.STATE_PAUSED, clock().state);
        commit(new Manager(FIRST), source(FIRST, "en"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(ORIGINAL);
    }

    @Test public void lifecycleSurvivesDisplayBurstAndRedactsSecrets() {
        install(true);
        regular(FIRST);
        commit(new Manager(FIRST), source(FIRST, "en"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(ORIGINAL);
        dismissWatch();
        for (int i = 0; i < 200; i++)
            CaptionDiagnostics.mark(activity, "REBUILD_DISPLAY_RESULT",
                    "https://example.invalid/?sig=privateSig&pot=privatePot api_key=privateKey");
        String log = CaptionDiagnostics.history(activity);
        assertTrue(log.contains("VISIT_OPEN"));
        assertTrue(log.contains("SESSION_STOP"));
        assertTrue(log.contains("reason=VISIT_EXIT"));
        assertTrue(log.contains("VISIT_RETIRE"));
        for (String secret : List.of("privateSig", "privatePot", "privateKey", ORIGINAL, "https://"))
            assertFalse(log.contains(secret));
    }

    @org.junit.Before
    public void offlineSecondary() {
        ReflectionHelpers.setStaticField(AuxOnlineWindow.class, "client",
                new AuxOnlineClient(() -> 0, (url, body, timeout, call) ->
                        new AuxOnlineClient.Response(503, "", 0)));
    }

    @After
    public void resetOfficialMirror() {
        MiniplayerPatch.Probe.activeType = null;
        ReflectionHelpers.callStaticMethod(MorpheCaptionStyleMirror.class, "overrideCapabilityForTests",
                ReflectionHelpers.ClassParameter.from(Boolean.class, null));
    }
    @Test
    public void viewportMeasurementConsumesItsViewExactlyOnce() {
        install(true);
        regular(FIRST);
        var parent = new android.view.View(activity);
        NativeCaptionBridge.onViewportFont(24f);
        NativeCaptionBridge.onViewportMeasure(parent);
        NativeCaptionBridge.onViewportFont(31f);
        NativeCaptionBridge.onViewportFont(99f);
        var viewport = org.robolectric.util.ReflectionHelpers.<java.lang.ref.WeakReference<android.view.View>>
                getStaticField(NativeCaptionBridge.class, "viewport");
        assertSame(parent, viewport.get());
        assertEquals(31f, org.robolectric.util.ReflectionHelpers.<Float>
                getStaticField(NativeCaptionBridge.class, "viewportSp"), 0f);
    }

    @Test
    public void bilingualToggleBindsTheLiveSourceAcrossAReusedPrimaryRevision() {
        enableOfficialMirror();
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        Track original = asr(FIRST, "en");
        Track primary = new Track("fr", "tfr.a.en", original.url + "&tlang=fr");
        // The known ASR can identify the original even before the catalogue is complete.
        var track = new app.yydarlinker.aicaptions.SourceSelection(FIRST, "a.en", "en", original.url,
                app.yydarlinker.aicaptions.SourceSelection.Kind.ASR, true, 0, "");
        CaptionTracks.register(FIRST, List.of(track), false);
        commit(manager, primary, Origin.PREFERRED_TRACK, 2);
        awaitCaption(FRENCH);
        int requests = sourceRequests.size();
        var previous = NativeCaptionBridge.selection();
        var revised = new NativeCaptionBridge.Selection(manager, previous.url,
                app.yydarlinker.aicaptions.TargetLanguage.fromCode(previous.target), previous.trackId,
                previous.request, true, false, previous.explicit, previous.revision + 1);
        ReflectionHelpers.setStaticField(NativeCaptionBridge.class, "current", revised);
        CaptionSession.observe();
        setDual(true);
        await(() -> auxiliaryReady() && anchor().getHeight() > caption().getHeight(), "live bilingual stack");
        assertEquals(requests, sourceRequests.size());
        assertTrue(shows(FRENCH));
        setDual(false);
        await(() -> !auxiliaryReady() && anchor().getHeight() == caption().getHeight(), "single row after toggle");
    }

    @Test
    public void lateOriginalLanguageTriggersOneColdLoadThenTheExactDiskCacheIsReusable() {
        enableOfficialMirror();
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        commit(manager, translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(FRENCH);
        setDual(true);
        assertFalse(auxiliaryReady());

        Track original = asr(FIRST, "ja");
        manager.tracks = List.of(original);
        NativeCaptionBridge.refreshCatalog();
        CaptionSession.onTick();
        await(YouTubeCaptionHostTest::auxiliaryReady, "cold original track");
        assertEquals(1, sourceRequests.stream().filter(url -> url.contains("lang=ja")).count());
        CaptionSession.onTick();
        CaptionSession.onTick();
        assertEquals(1, sourceRequests.stream().filter(url -> url.contains("lang=ja")).count());

        setDual(false);
        setDual(true);
        await(YouTubeCaptionHostTest::auxiliaryReady, "disk original track");
        assertEquals(1, sourceRequests.stream().filter(url -> url.contains("lang=ja")).count());
        assertTrue(app.yydarlinker.aicaptions.diagnostics.CaptionDiagnostics.history(activity)
                .contains("layer=disk"));
    }

    @Test
    public void sourceOnlyUsesActualAuthoredLanguageAndLoadsOriginalOrThirdTrack() {
        enableOfficialMirror();
        install(true);
        regular(FIRST);
        var online = new java.util.concurrent.atomic.AtomicInteger();
        ReflectionHelpers.setStaticField(AuxOnlineWindow.class, "client",
                new AuxOnlineClient(() -> 0, (url, body, timeout, call) -> {
                    online.incrementAndGet();
                    return new AuxOnlineClient.Response(503, "", 0);
                }));
        setDual(true);
        Manager manager = new Manager(FIRST);
        Track primary = source(FIRST, "fr");
        manager.tracks = List.of(primary, asr(FIRST, "es"), source(FIRST, "de"));
        commitAuthoredTarget(manager, primary, Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        await(() -> ORIGINAL.equals(auxiliaryText()), "Spanish original despite Spanish carrier");
        setSecondary("de", true);
        await(() -> sourceRequests.stream().anyMatch(url -> url.contains("lang=de"))
                && ORIGINAL.equals(auxiliaryText()), "authored secondary");
        setSecondary("fr", true);
        await(() -> !auxiliaryReady(), "same language retracted");
        assertEquals(0, online.get());
        assertEquals(0, provider.getRequestCount());
    }

    @Test
    public void directTrackPublishesWhilePausedForOnlineSecondary() {
        enableOfficialMirror();
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        Track primary = source(FIRST, "en");
        manager.tracks = List.of(primary);
        commit(manager, primary, Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        VideoState.current = VideoState.PAUSED;
        var requests = new java.util.concurrent.CopyOnWriteArrayList<String>();
        ReflectionHelpers.setStaticField(AuxOnlineWindow.class, "client",
                new AuxOnlineClient(() -> 0, (url, body, timeout, call) -> {
                    requests.add(url);
                    return new AuxOnlineClient.Response(200, "[[[\"Hallo!\"]]]", 0);
                }));
        setSecondary("de", true);
        await(() -> "Hallo!".equals(auxiliaryText()), "online direct secondary");
        assertTrue(requests.get(0).endsWith("&sl=en&tl=de&q=Hello+world."));
        setSecondary("off", true);
        await(() -> !auxiliaryReady(), "off");
        assertTrue(shows(ORIGINAL));
        assertEquals(0, provider.getRequestCount());
    }

    @Test
    public void directAsrUsesEdgeAfterThrottleAndCanSwitchToModel() {
        shortAsr = true;
        enableOfficialMirror();
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        Track primary = asr(FIRST, "en");
        manager.tracks = List.of(primary);
        var requests = new java.util.concurrent.CopyOnWriteArrayList<String>();
        ReflectionHelpers.setStaticField(AuxOnlineWindow.class, "client",
                new AuxOnlineClient(() -> 0, (url, body, timeout, call) -> {
                    requests.add(url);
                    if (url.contains("googleapis")) return new AuxOnlineClient.Response(429, "", 0);
                    return new AuxOnlineClient.Response(200,
                            "[{\"translations\":[{\"to\":\"de\",\"text\":\"Hallo!\"}]}]", 0);
                }));
        setSecondary("de", false);
        commit(manager, primary, Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        assertTrue(requests.isEmpty());
        assertEquals("", ReflectionHelpers.getStaticField(CaptionOverlay.class, "auxiliaryLanguage"));
        setSecondary("de", true);
        await(() -> "Hallo!".equals(auxiliaryText()), "ASR reading page through Edge");
        assertEquals(2, requests.size());
        assertTrue(requests.get(0).contains("sl=en&tl=de&q=Hello+world."));
        assertTrue(requests.get(1).contains("edge.microsoft.com"));
        assertEquals(0, provider.getRequestCount());
        setSecondary("off", true);
        commit(manager, translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(FRENCH);
        assertNull(auxiliaryText());
        commit(manager, primary, Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        assertNull(auxiliaryText());
        assertEquals(2, requests.size());
    }

    @Test
    public void contiguousDirectEventsNeverSubmitAnIntermediateBlank() {
        contiguous = true;
        install(true);
        regular(FIRST);
        VideoInformation.speed = 2;
        commit(new Manager(FIRST), source(FIRST, "en"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        time(5920);
        var writes = new java.util.ArrayList<String>();
        caption().addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                writes.add(s.toString());
            }
            public void afterTextChanged(android.text.Editable s) {}
        });
        VideoInformation.position = 6080;
        // Force a periodic surface scan to coincide with this boundary.
        ReflectionHelpers.setStaticField(CaptionOverlay.class, "lastScan", -3000L);
        awaitCaption(NEXT_CUE);
        assertFalse(writes.toString(), writes.contains(""));
    }

    @Test
    @Config(qualifiers = "w1264dp-h2736dp-port-mdpi")
    public void cancelAndEngineOffReleaseTouchBeforeTheNextSiblingDown() {
        install(true);
        regular(FIRST);
        NativeWindow nativeWindow = new NativeWindow();
        commit(new Manager(FIRST), source(FIRST, "fr"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        nativeWindow.assertMasked();
        var touchHost = new FrameLayout(activity);
        ((ViewGroup) activity.findViewById(android.R.id.content)).addView(touchHost,
                new FrameLayout.LayoutParams(-1, -1));
        var sibling = new View(activity);
        var nativeEvents = new java.util.ArrayList<Integer>();
        sibling.setOnTouchListener((view, event) -> {
            nativeEvents.add(event.getActionMasked());
            return true;
        });
        touchHost.addView(sibling, new FrameLayout.LayoutParams(-1, -1));
        frames();
        ReflectionHelpers.setStaticField(CaptionSurface.class, "touchHostCache",
                new java.lang.ref.WeakReference<>(touchHost));
        ReflectionHelpers.callStaticMethod(CaptionOverlay.class, "ensureTouchProxy",
                ReflectionHelpers.ClassParameter.from(Activity.class, activity));
        frames();
        View proxy = touchHost.findViewWithTag("yydarlinker.ai.caption.touch");
        assertNotNull(proxy);
        touchHost.measure(View.MeasureSpec.makeMeasureSpec(1264, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(2736, View.MeasureSpec.EXACTLY));
        touchHost.layout(0, 0, 1264, 2736);
        int nativeTop = nativeWindow.getTop();
        float nativeTranslation = nativeWindow.getTranslationY();
        int[] screen = new int[2];
        caption().getLocationOnScreen(screen);
        float x = screen[0] + caption().getWidth() * caption().getScaleX() / 2f;
        float y = screen[1] + caption().getHeight() * caption().getScaleY() / 2f;
        float saved = AiCaptionConfig.captionPositionY(activity, false);

        assertTrue("touch at " + x + "," + y + "; proxy " + proxy.getWidth() + "x" + proxy.getHeight(),
                touch(touchHost, android.view.MotionEvent.ACTION_DOWN, x, y));
        idle(700);
        assertTrue(touch(touchHost, android.view.MotionEvent.ACTION_MOVE, x, y - 40));
        assertTrue(touch(touchHost, android.view.MotionEvent.ACTION_CANCEL, x, y - 40));
        assertEquals(saved, AiCaptionConfig.captionPositionY(activity, false), 0f);
        assertTrue(nativeEvents.isEmpty());
        frames();

        assertTrue(touch(touchHost, android.view.MotionEvent.ACTION_DOWN, x, y));
        idle(700);
        CaptionSession.onUserSwitched(activity, false);
        assertNull(proxy.getParent());
        assertEquals(View.GONE, anchor().getVisibility());
        nativeWindow.assertRestored(Color.BLUE);
        assertTrue(touch(touchHost, android.view.MotionEvent.ACTION_DOWN, x, y));
        assertEquals(List.of(android.view.MotionEvent.ACTION_DOWN), nativeEvents);
        assertEquals(nativeTop, nativeWindow.getTop());
        assertEquals(nativeTranslation, nativeWindow.getTranslationY(), 0f);
        assertEquals(saved, AiCaptionConfig.captionPositionY(activity, false), 0f);
    }

    @Test
    @Config(qualifiers = "w1264dp-h2736dp-port-mdpi")
    public void shortsDragNeverReachesNativeWindowAndRestoresItsOriginalLayout() {
        var nativeDispatch = new java.util.ArrayList<Integer>();
        var window = activity.getWindow();
        var previous = window.getCallback();
        var nativeCallback = (android.view.Window.Callback) java.lang.reflect.Proxy.newProxyInstance(
                android.view.Window.Callback.class.getClassLoader(),
                new Class<?>[] {android.view.Window.Callback.class}, (proxy, method, args) -> {
                    if (method.getName().equals("dispatchTouchEvent")) {
                        nativeDispatch.add(((android.view.MotionEvent) args[0]).getActionMasked());
                        return true;
                    }
                    return method.invoke(previous, args);
                });
        window.setCallback(nativeCallback);
        install(true);
        shorts(true, true);
        video(FIRST);
        type(NONE);
        NativeWindow nativeWindow = new NativeWindow();
        nativeWindow.setTranslationY(19);
        nativeWindow.dual.setTranslationY(7);
        commit(new Manager(FIRST), source(FIRST, "fr"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        nativeWindow.assertMasked();
        var callback = activity.getWindow().getCallback();
        assertNotSame(nativeCallback, callback);
        var events = new java.util.ArrayList<Integer>();
        nativeWindow.setOnTouchListener((view, motion) -> {
            events.add(motion.getActionMasked());
            return true;
        });
        int[] screen = new int[2], original = new int[2];
        nativeWindow.getLocationOnScreen(original);
        var params = nativeWindow.getLayoutParams();
        caption().getLocationOnScreen(screen);
        var nativeBounds = new Rect(nativeWindow.getLeft(), nativeWindow.getTop(),
                nativeWindow.getRight(), nativeWindow.getBottom());
        var dualBounds = new Rect(nativeWindow.dual.getLeft(), nativeWindow.dual.getTop(),
                nativeWindow.dual.getRight(), nativeWindow.dual.getBottom());
        Runnable assertOriginalGeometry = () -> {
            int[] current = new int[2];
            nativeWindow.getLocationOnScreen(current);
            assertArrayEquals(original, current);
            assertSame(params, nativeWindow.getLayoutParams());
            assertEquals(nativeBounds, new Rect(nativeWindow.getLeft(), nativeWindow.getTop(),
                    nativeWindow.getRight(), nativeWindow.getBottom()));
            assertEquals(dualBounds, new Rect(nativeWindow.dual.getLeft(), nativeWindow.dual.getTop(),
                    nativeWindow.dual.getRight(), nativeWindow.dual.getBottom()));
            assertEquals(19, nativeWindow.getTranslationY(), 0);
            assertEquals(7, nativeWindow.dual.getTranslationY(), 0);
        };
        float x = screen[0] + caption().getWidth() / 2f;
        float y = screen[1] + caption().getHeight() / 2f;
        float initial = anchor().getY();
        long down = android.os.SystemClock.uptimeMillis();
        assertTrue(windowTouch(down, android.view.MotionEvent.ACTION_DOWN, x, y));
        idle(700);
        assertOriginalGeometry.run();
        assertTrue(windowTouch(down, android.view.MotionEvent.ACTION_MOVE, x, y - 120));
        assertTrue(anchor().getY() < initial);
        assertOriginalGeometry.run();
        assertTrue(windowTouch(down, android.view.MotionEvent.ACTION_UP, x, y - 120));
        assertOriginalGeometry.run();
        assertTrue(Float.isFinite(AiCaptionConfig.savedCaptionPosition(activity, true)));
        assertTrue(Float.isNaN(AiCaptionConfig.savedCaptionPosition(activity, false)));
        assertTrue(events.isEmpty());
        float saved = AiCaptionConfig.savedCaptionPosition(activity, true);
        frames();
        caption().getLocationOnScreen(screen);
        float movedX = screen[0] + caption().getWidth() * caption().getScaleX() / 2f;
        float movedY = screen[1] + caption().getHeight() * caption().getScaleY() / 2f;
        long nextDown = android.os.SystemClock.uptimeMillis();
        assertTrue(windowTouch(nextDown, android.view.MotionEvent.ACTION_DOWN, movedX, movedY));
        assertTrue("caption should claim the second DOWN", nativeDispatch.isEmpty());
        CaptionSession.onUserSwitched(activity, false);
        assertTrue(windowTouch(nextDown, android.view.MotionEvent.ACTION_UP, movedX, movedY));
        assertFalse(NativeCaptionBridge.suppressNativeDraw());
        assertEquals(.75f, nativeWindow.getTransitionAlpha(), 0f);
        assertEquals(View.GONE, anchor().getVisibility());
        assertTrue(nativeDispatch.isEmpty());
        assertTrue(windowTouch(down, android.view.MotionEvent.ACTION_DOWN, x, y));
        assertEquals(List.of(android.view.MotionEvent.ACTION_DOWN), nativeDispatch);
        assertOriginalGeometry.run();
        video(SECOND);
        assertEquals(saved, AiCaptionConfig.savedCaptionPosition(activity, true), 0);
    }

    private boolean windowTouch(long down, int action, float x, float y) {
        var event = android.view.MotionEvent.obtain(down, android.os.SystemClock.uptimeMillis(),
                action, x, y, 0);
        try {
            return activity.getWindow().getCallback().dispatchTouchEvent(event);
        } finally {
            event.recycle();
        }
    }

    private static boolean touch(View view, int action, float x, float y) {
        long now = android.os.SystemClock.uptimeMillis();
        var event = android.view.MotionEvent.obtain(now, now, action, x, y, 0);
        try {
            int[] location = new int[2];
            view.getLocationOnScreen(location);
            event.offsetLocation(-location[0], -location[1]);
            return view.dispatchTouchEvent(event);
        } finally {
            event.recycle();
        }
    }

    private void setDual(boolean enabled) {
        activity.getSharedPreferences("morphe_prefs", 0).edit()
                .putBoolean("morphe_dual_captions_enabled", enabled)
                .putString("morphe_secondary_caption_language", "video").apply();
        MorpheCaptionStyleMirror.get(activity).refresh();
    }

    private static boolean auxiliaryReady() {
        return !((List<?>) ReflectionHelpers.getStaticField(CaptionOverlay.class, "auxiliaryCues")).isEmpty();
    }

    @Test
    public void automaticBottomAnchorIgnoresNativeMotionAcrossVisits() {
        enableOfficialMirror();
        install(true);
        regular(FIRST);
        NativeWindow window = new NativeWindow();
        window.setTranslationY(140f);
        commit(new Manager(FIRST), source(FIRST, "fr"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        frames();
        Rect viewport = CaptionUiGeometryFixture.bounds;
        int height = viewport.height();
        int expected = viewport.top + height * 15 / 200 + (height * 85 / 100) * 95 / 100;
        assertEquals(expected, anchor().getY() + anchor().getHeight(), 1f);
        window.setTranslationY(20f);
        frames();
        assertEquals(expected, anchor().getY() + anchor().getHeight(), 1f);
        regular(SECOND);
        commit(new Manager(SECOND), source(SECOND, "fr"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        assertEquals(expected, anchor().getY() + anchor().getHeight(), 1f);
    }

    @Test
    public void workerVideoAndCommittedTrackReachTheMainThreadInOrder() throws Exception {
        install(true);
        Manager next = new Manager(SECOND);
        long before = ownerEpoch();
        worker(() -> {
            AiCaptionHook.onVideoId(SECOND);
            AiCaptionHook.onPlayerType(WATCH_WHILE_MAXIMIZED);
            commitAuthoredTarget(next, source(SECOND, "en"), Origin.PREFERRED_TRACK, 2);
            AiCaptionHook.onVideoTime(0);
        });
        assertEquals("", CaptionActions.currentVideoIdSnapshot());
        assertEquals(before, ownerEpoch());
        assertTrue(sourceRequests.isEmpty());
        awaitCaption(ORIGINAL);
        assertEquals(SECOND, CaptionActions.currentVideoIdSnapshot());
        assertTrue(ownerEpoch() > before);
        wasRequested("v", SECOND);
    }

    @Test
    public void queuedOldSelectionCannotTakeOverAfterASynchronousVideoChange() throws Exception {
        install(true);
        regular(FIRST);
        Manager old = new Manager(FIRST);
        long firstEpoch = ownerEpoch();
        worker(() -> commit(old, translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 2));
        regular(SECOND);
        commitAuthoredTarget(new Manager(SECOND), source(SECOND, "en"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        assertTrue(ownerEpoch() > firstEpoch);
        assertEquals(1, sourceRequests.size());
        wasRequested("v", SECOND);
        assertTrue(modelRequests.isEmpty());
    }

    @Test
    public void queuedOldPlayerTypeAndTickCannotHideOrSeekTheNewCaption() throws Exception {
        install(true);
        regular(FIRST);
        worker(() -> {
            AiCaptionHook.onPlayerType(WATCH_WHILE_MINIMIZED);
            AiCaptionHook.onVideoTime(8000);
        });
        regular(SECOND);
        commitAuthoredTarget(new Manager(SECOND), source(SECOND, "en"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        assertFalse(shows(NEXT_CUE));
        assertEquals(SECOND, CaptionActions.currentVideoIdSnapshot());
    }

    @Test
    public void duplicateVideoIdKeepsItsEpochButReplacementActivityStartsANewOwner() {
        install(true);
        regular(FIRST);
        commitAuthoredTarget(new Manager(FIRST), source(FIRST, "en"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        long firstEpoch = ownerEpoch();
        video(FIRST);
        frames();
        assertEquals(firstEpoch, ownerEpoch());
        assertTrue(shows(ORIGINAL));
        Activity previous = activity;
        activity = newActivity();
        CaptionAddonSupport.initialize(activity);
        previous.finish();
        assertTrue(ownerEpoch() > firstEpoch);
        assertFalse(CaptionActions.isVisibleActive());
        assertFalse(shows(ORIGINAL));
    }

    @Test
    public void aHeldSourceReplyCannotPublishIntoTheNextVideo() throws Exception {
        install(true);
        regular(FIRST);
        holdFirstSource = true;
        commitAuthoredTarget(new Manager(FIRST), source(FIRST, "en"), Origin.PREFERRED_TRACK, 2);
        await(() -> sourceStarted.getCount() == 0, "sourceStarted");
        regular(SECOND);
        releaseSource.countDown();
        assertFalse(CaptionActions.isVisibleActive());
        assertFalse(shows(ORIGINAL));
        commitAuthoredTarget(new Manager(SECOND), source(SECOND, "en"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        assertEquals(2, sourceRequests.size());
        assertTrue(modelRequests.isEmpty());
    }

    @Test
    public void aHeldModelReplyCannotPaintAfterTheNativeTargetChanges() throws Exception {
        install(true);
        regular(FIRST);
        holdFirstModel = true;
        Manager manager = new Manager(FIRST);
        commit(manager, translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 2);
        await(() -> modelStarted.getCount() == 0, "modelStarted");
        commit(manager, translated(FIRST, "de"), Origin.DEFAULT, 2);
        releaseModel.countDown();
        awaitCaption(GERMAN);
        idle(300);
        assertTrue(shows(GERMAN));
        assertFalse(shows(FRENCH));
        assertEquals(Arrays.asList("fr", "de"), modelRequests);
    }

    @Test
    public void anAutomaticRegularTrackWaitsForSettledCcPermission() {
        install(true);
        regular(FIRST);
        ImageView cc = captionButton("Turn on captions");
        commit(new Manager(FIRST), translated(FIRST, "fr"), Origin.DEFAULT, 2);
        time(0);
        assertFalse(CaptionActions.isVisibleActive());
        assertTrue(sourceRequests.isEmpty());
        assertTrue(modelRequests.isEmpty());
        buttonState(cc, "Turn off captions");
        awaitCaption(FRENCH);
        assertEquals(Collections.singletonList("fr"), modelRequests);
    }

    @Test
    public void buttonCallbackReadsTheFinalControllerStateAndCanTurnCcOff() {
        install(true);
        regular(FIRST);
        ImageView cc = captionButton("Turn off captions");
        Manager manager = new Manager(FIRST);
        commitAuthoredTarget(manager, source(FIRST, "en"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        buttonState(cc, "Turn on captions");
        assertFalse(shows(ORIGINAL));
        assertTrue(AiCaptionConfig.enabled(activity));
        assertFalse(NativeCaptionBridge.suppressNativeDraw());
        buttonState(cc, "Turn off captions");
        awaitCaption(ORIGINAL);
        assertTrue(modelRequests.isEmpty());
    }

    @Test
    public void settledButtonOnRestoresUserOffAfterDefaultSelection() {
        install(true);
        regular(FIRST);
        ImageView cc = captionButton("Turn off captions");
        Manager manager = new Manager(FIRST);
        Track track = source(FIRST, "en");
        commit(manager, track, Origin.PREFERRED_TRACK, 1);
        awaitCaption(ORIGINAL);
        commit(manager, null, Origin.PREFERRED_TRACK, 1);
        assertEquals(NativeCaptionBridge.USER_OFF, NativeCaptionBridge.ccState());
        buttonState(cc, "Turn on captions");
        assertEquals(NativeCaptionBridge.USER_OFF, NativeCaptionBridge.ccState());
        commit(manager, track, Origin.DEFAULT, 2);
        assertEquals(NativeCaptionBridge.USER_OFF, NativeCaptionBridge.ccState());
        assertFalse(shows(ORIGINAL));
        buttonState(cc, "Turn off captions");
        awaitCaption(ORIGINAL);
        assertEquals(NativeCaptionBridge.ON, NativeCaptionBridge.ccState());
    }

    @Test
    public void aForcedTrackCannotOverrideTheUsersRequestedOff() {
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        Track forced = source(FIRST, "en");
        commitAuthoredTarget(manager, forced, Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        Track off = new Track("DISABLE_CAPTIONS_OPTION", "", "");
        NativeCaptionBridge.onNativeAppliedEvent(manager, forced, off, Origin.PREFERRED_TRACK, 2, FIRST);
        commit(manager, translated(FIRST, "de"), Origin.DEFAULT, 2);
        time(0);
        assertFalse(CaptionActions.isVisibleActive());
        assertFalse(shows(ORIGINAL));
        assertTrue(AiCaptionConfig.enabled(activity));
        assertTrue(modelRequests.isEmpty());
    }

    @Test
    public void automaticResetObservesNoTrackAndCanRecoverWithoutAToggle() {
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        commitAuthoredTarget(manager, source(FIRST, "en"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        commit(manager, null, Origin.DEFAULT, 2);
        assertFalse(CaptionActions.isVisibleActive());
        commit(manager, translated(FIRST, "fr"), Origin.DEFAULT, 2);
        awaitCaption(FRENCH);
        assertEquals(Collections.singletonList("fr"), modelRequests);
    }

    @Test
    public void aForeignUrlAndAnUnknownModelCannotGrantCc() {
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        NativeCaptionBridge.onNativeAppliedEvent(manager, translated(SECOND, "fr"),
                translated(SECOND, "fr"), Origin.PREFERRED_TRACK, 2, FIRST);
        Track unrelated = new Track("en", ".en", "https://example.invalid/api/timedtext?v=" + FIRST);
        commit(manager, unrelated, Origin.PREFERRED_TRACK, 2);
        NativeCaptionBridge.onNativeAppliedEvent(manager, null, null, Origin.PREFERRED_TRACK, 2, "");
        time(0);
        assertFalse(CaptionActions.isVisibleActive());
        assertTrue(sourceRequests.isEmpty());
        assertTrue(modelRequests.isEmpty());
    }

    @Test
    public void prefetchAndTimedTextRequestsCannotInventOrReplaceTheNativeLanguage() {
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        AiCaptionHook.onTimedTextRequest(null, translated(FIRST, "de").url);
        AiCaptionHook.onTimedTextRequest(null, translated(SECOND, "es").url);
        assertFalse(CaptionActions.isVisibleActive());
        commit(manager, translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(FRENCH);
        AiCaptionHook.onTimedTextRequest(null, translated(SECOND, "es").url);
        AiCaptionHook.onTimedTextRequest(null, url(FIRST, "en"));
        AiCaptionHook.onTimedTextRequest(null, translated(FIRST, "de").url);
        time(0);
        assertEquals(Collections.singletonList("fr"), modelRequests);
        assertTrue(shows(FRENCH));
    }

    @Test
    public void enablingAfterANativeSelectionWhileDisabledFollowsTheLatestLanguage() {
        install(false);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        CaptionSession.onShortsClosed();
        commit(manager, translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 2);
        commit(manager, translated(FIRST, "de"), Origin.PREFERRED_TRACK, 2);
        assertNull(NativeCaptionBridge.selection());
        AiCaptionHook.onVideoId(FIRST);
        assertEquals("de", NativeCaptionBridge.selection().target);
        assertFalse(AiCaptionConfig.enabled(activity));
        assertFalse(NativeCaptionBridge.suppressNativeDraw());
        assertTrue(sourceRequests.isEmpty());
        assertTrue(CaptionQuickToggle.setEngine(activity, true));
        awaitCaption(GERMAN);
        assertEquals(Collections.singletonList("de"), modelRequests);
    }

    private boolean registered(MorpheCaptionStyleMirror styles) {
        var prefs = activity.getSharedPreferences("morphe_prefs", 0);
        java.util.Map<?, ?> listeners = ReflectionHelpers.getField(prefs, "mListeners");
        return listeners.containsKey(ReflectionHelpers.getField(styles, "listener"));
    }

    @Test
    public void disabledStartupLeavesMirrorAndPlayerIdle() {
        enableOfficialMirror();
        install(false);
        assertNull(ReflectionHelpers.getStaticField(MorpheCaptionStyleMirror.class, "instance"));
        var styles = MorpheCaptionStyleMirror.get(activity);
        assertFalse(registered(styles));
        assertNull(ReflectionHelpers.getField(styles, "languageObserver"));
        setSecondary("de", true);
        for (int i = 0; i < 100; i++) {
            AiCaptionHook.onVideoTime(i);
            AiCaptionHook.onPlayerControlsVisibility(WATCH_WHILE_MAXIMIZED);
            AiCaptionHook.onPlayerType(WATCH_WHILE_MAXIMIZED);
            AiCaptionHook.onTimedTextRequest(null, source(FIRST, "en").url);
            NativeCaptionBridge.onOriginalTrackList(List.of(source(FIRST, "en")));
        }
        idle(500);
        assertNull(ReflectionHelpers.getField(styles, "snapshot"));
        assertNull(ReflectionHelpers.getStaticField(CaptionPlayer.class, "playerLayouts"));
        assertNull(ReflectionHelpers.getStaticField(RebuildController.class, "active"));
        assertFalse(ReflectionHelpers.getStaticField(RebuildController.class, "tickPosted"));
        assertTrue(sourceRequests.isEmpty() && modelRequests.isEmpty());
        assertFalse(CaptionDiagnostics.history(activity).contains("REBUILD_DISPLAY_RESULT"));
    }

    @Test
    public void reenableRefreshesSuspendedMirrorAndRestoresSameVisit() {
        enableOfficialMirror();
        install(true);
        regular(FIRST);
        NativeWindow window = new NativeWindow();
        Manager manager = new Manager(FIRST);
        commit(manager, translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(FRENCH);
        window.assertMasked();
        var styles = MorpheCaptionStyleMirror.get(activity);
        assertTrue(registered(styles));
        var before = styles.snapshot();
        long visit = ownerEpoch();
        var prefs = activity.getSharedPreferences("morphe_prefs", 0);
        prefs.edit().putString("morphe_caption_scale", "110").apply();
        assertTrue(CaptionQuickToggle.setEngine(activity, false));
        window.assertRestored(Color.BLUE);
        prefs.edit().putString("morphe_caption_scale", "135").apply();
        setSecondary("video", true);
        assertFalse(registered(styles));
        assertNull(ReflectionHelpers.getField(styles, "languageObserver"));
        assertSame(before, ReflectionHelpers.getField(styles, "snapshot"));
        assertNull(ReflectionHelpers.getStaticField(CaptionPlayer.class, "playerLayouts"));
        assertNull(ReflectionHelpers.getStaticField(CaptionPlayer.class, "shortsLayouts"));
        assertFalse(ReflectionHelpers.getStaticField(RebuildController.class, "tickPosted"));
        assertTrue(CaptionQuickToggle.setEngine(activity, true));
        assertEquals(visit, ownerEpoch());
        assertTrue(registered(styles));
        assertEquals(135, styles.snapshot().single().scale());
        assertEquals("video", styles.secondaryLanguage().language());
        assertNotNull(ReflectionHelpers.getStaticField(CaptionPlayer.class, "playerLayouts"));
        await(NativeCaptionBridge::suppressNativeDraw, "mask after asynchronous activation");
        window.assertMasked();
        awaitCaption(FRENCH);
        prefs.edit().putString("morphe_caption_scale", "120").apply();
        frames();
        assertEquals(120, styles.snapshot().single().scale());
    }

    @Test
    public void clockReadsOutsideClassMonitorAndRejectsOwnerChangesDuringReflection() {
        VideoInformation.videoId = FIRST;
        try {
            VideoInformation.onReadTime = () -> assertFalse(Thread.holdsLock(CaptionPlayer.class));
            assertTrue(CaptionPlayer.clock(FIRST).available);
            VideoInformation.onReadTime = () -> { throw new IllegalStateException(); };
            assertSame(TranslationRuntime.ClockSample.UNAVAILABLE, CaptionPlayer.clock(FIRST));
            VideoInformation.onReadTime = null;
            assertTrue(CaptionPlayer.clock(FIRST).available);
            VideoInformation.onReadTime = CaptionPlayer::resetClock;
            assertSame(TranslationRuntime.ClockSample.UNAVAILABLE, CaptionPlayer.clock(FIRST));
            VideoInformation.onReadTime = () -> VideoInformation.videoId = "";
            assertSame(TranslationRuntime.ClockSample.UNAVAILABLE, CaptionPlayer.clock(FIRST));
        } finally {
            VideoInformation.onReadTime = null;
            CaptionPlayer.resetClock();
        }
    }

    @Test
    public void hostFailuresAreContainedRedactedAndReportedOncePerStage() {
        install(true);
        String secret = "https://example.invalid/?sig=privateSig&pot=privatePot " + ORIGINAL;
        Manager manager = new Manager(FIRST);
        VideoInformation.failure = new NoSuchMethodError(secret);
        CaptionOriginalLanguage.failure = new IllegalStateException(secret);
        try {
            for (int i = 0; i < 10; i++) {
                NativeCaptionBridge.onNativeAppliedEvent(manager, new IllegalStateException(secret),
                        null, null, 1, FIRST);
                NativeCaptionBridge.onOfficialOutputRequested(manager, new NoSuchMethodError(secret), "fr");
                NativeCaptionBridge.onOfficialOutputCleared(new Object());
                assertEquals("", CaptionPlayer.officialVideo());
                assertSame(TranslationRuntime.ClockSample.UNAVAILABLE, CaptionPlayer.clock(FIRST));
                ReflectionHelpers.callStaticMethod(CaptionSecondLine.class, "originalLanguage",
                        ReflectionHelpers.ClassParameter.from(String.class, FIRST),
                        ReflectionHelpers.ClassParameter.from(List.class, List.of()));
            }
        } finally {
            VideoInformation.failure = null;
            CaptionOriginalLanguage.failure = null;
        }
        String history = CaptionDiagnostics.history(activity);
        for (String stage : List.of("onNativeAppliedEvent", "onOfficialOutputRequested",
                "onOfficialOutputCleared", "official_video", "clock", "original_language")) {
            String marker = "HOOK_FAILURE stage=" + stage + ";exception=java.lang.";
            assertEquals(history, 1, history.lines().filter(line -> line.contains(marker)).count());
        }
        assertTrue(history.contains("NoSuchMethodError"));
        assertTrue(history.contains("IllegalStateException"));
        for (String value : List.of("https://", "privateSig", "privatePot", ORIGINAL))
            assertFalse(history.contains(value));
    }

    @Test
    public void highFrequencyHooksReturnWithoutPostingOrReadingTracksWhileOff() throws Exception {
        install(false);
        regular(FIRST);
        ImageView cc = captionButton("Turn off captions");
        int reads = Credentials.reads;
        int trackReads = Model.trackReads;
        long epoch = ownerEpoch();
        worker(() -> {
            for (int i = 0; i < 100; i++) {
                AiCaptionHook.onVideoTime(i * 1000L);
                AiCaptionHook.onPlayerType(WATCH_WHILE_MINIMIZED);
                AiCaptionHook.onNativeCaptionButtonController(cc);
                AiCaptionHook.onTimedTextRequest(new Object(), translated(FIRST, "fr").url);
                NativeCaptionBridge.onOriginalTrackList(Collections.singletonList(source(FIRST, "en")));
                assertFalse(NativeCaptionBridge.suppressNativeDraw());
            }
        });
        for (int i = 0; i < 100; i++) AiCaptionHook.onVideoId(FIRST);
        idle(5000);
        assertEquals(reads, Credentials.reads);
        assertEquals(trackReads, Model.trackReads);
        assertEquals(epoch, ownerEpoch());
        assertFalse(cc.hasOnClickListeners());
        assertFalse(CaptionActions.isVisibleActive());
        assertTrue(sourceRequests.isEmpty());
        assertTrue(modelRequests.isEmpty());
    }

    @Test
    public void missingCredentialLeavesTheMenuAndNativeDrawingInOffMode() {
        install(false);
        regular(FIRST);
        Credentials.available = false;
        commit(new Manager(FIRST), translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 2);
        assertFalse(CaptionQuickToggle.setEngine(activity, true));
        assertFalse(AiCaptionConfig.enabled(activity));
        assertFalse(NativeCaptionBridge.suppressNativeDraw());
        assertTrue(sourceRequests.isEmpty());
        assertTrue(modelRequests.isEmpty());
    }

    @Test
    public void directlySelectingTraditionalChineseStartsTheSourceOverlayWithoutTheModel() {
        install(true);
        regular(FIRST);
        NativeWindow window = new NativeWindow();
        Manager manager = new Manager(FIRST);
        Track primary = source(FIRST, "zh-Hant");
        commit(manager, primary, Origin.PREFERRED_TRACK, 1);
        await(NativeCaptionBridge::suppressNativeDraw, "mask after asynchronous activation");
        window.assertMasked();
        awaitCaption(ORIGINAL);
        window.assertMasked();
        assertEquals(List.of(primary.url), sourceRequests);
        assertEquals(0, provider.getRequestCount());
    }

    @Test
    public void switchingFromChineseTranslationToTheNativeTargetRevokesTheHeldModelReply() throws Exception {
        holdFirstModel = true;
        install(true);
        regular(FIRST);
        NativeWindow window = new NativeWindow();
        Manager manager = new Manager(FIRST);
        Track simplified = source(FIRST, "zh-Hans");
        Track traditional = source(FIRST, "zh-Hant");
        Track autoTranslated = new Track("zh-Hant", "t.zh-Hant", simplified.url + "&tlang=zh-Hant");
        commit(manager, autoTranslated, Origin.PREFERRED_TRACK, 1);
        await(() -> modelStarted.getCount() == 0, "modelStarted");
        wasRequested("lang", "zh-Hans");
        window.assertRestored(Color.BLUE);

        holdFirstSource = true;
        commit(manager, traditional, Origin.PREFERRED_TRACK, 1);
        await(() -> sourceStarted.getCount() == 0, "traditional source pending");
        window.assertRestored(Color.BLUE);
        releaseModel.countDown();
        releaseSource.countDown();
        awaitCaption(ORIGINAL);
        window.assertMasked();
        idle(300);
        assertTrue(shows(ORIGINAL));
        assertFalse(shows(TRADITIONAL_CHINESE));
        wasRequested("lang", "zh-Hant");
        assertEquals(List.of("zh-Hant"), modelRequests);
        assertEquals(1, provider.getRequestCount());

        commit(manager, translated(FIRST, "de"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(GERMAN);
        window.assertMasked();
    }

    @Test
    public void communityCaptionsOwnTheDisplayUntilTheirSessionEnds() {
        install(true);
        regular(FIRST);
        commitAuthoredTarget(new Manager(FIRST), source(FIRST, "en"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        assertTrue(NativeCaptionBridge.suppressNativeDraw());
        NativeCaptionBridge.onCommunityCaptionOwnership(true);
        try {
            time(0);
            assertFalse(shows(ORIGINAL));
            assertFalse(NativeCaptionBridge.suppressNativeDraw());
        } finally {
            NativeCaptionBridge.onCommunityCaptionOwnership(false);
        }
        awaitCaption(ORIGINAL);
        assertTrue(NativeCaptionBridge.suppressNativeDraw());
        assertTrue(modelRequests.isEmpty());
    }

    @Test
    public void aSignedAuthoredTrackInTheTargetLanguageBypassesTheModel() {
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        manager.tracks = Arrays.asList(asr(FIRST, "fr"), source(FIRST, "fr"), source(FIRST, "en"));
        commit(manager, translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        wasRequested("lang", "fr");
        assertEquals(1, sourceRequests.size());
        assertFalse(sourceRequests.get(0).contains("kind=asr"));
        assertEquals(0, provider.getRequestCount());
    }

    @Test
    public void selectsAuthoredSpeechLanguageAheadOfEnglishPivot() {
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        manager.tracks = Arrays.asList(source(FIRST, "en"), asr(FIRST, "de"), source(FIRST, "de"));
        commit(manager, translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(FRENCH);
        wasRequested("lang", "de");
        assertFalse(sourceRequests.get(0).contains("kind=asr"));
        assertEquals(Collections.singletonList("fr"), modelRequests);
    }

    @Test
    public void selectsEnglishPivotWhenThereIsNoAuthoredSpeechTrack() {
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        manager.tracks = Arrays.asList(asr(FIRST, "de"), source(FIRST, "en"), source(FIRST, "es"));
        Track selection = new Track("fr", "tfr.es", url(FIRST, "es") + "&tlang=fr");
        commit(manager, selection, Origin.PREFERRED_TRACK, 2);
        awaitCaption(FRENCH);
        wasRequested("lang", "en");
        assertEquals(Collections.singletonList("fr"), modelRequests);
    }

    @Test
    public void fallsBackToTheSignedSameLanguageAsrTrackWhenTheSourceTimesOut() {
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        Track manual = new Track("en", ".en", url(FIRST, "en") + "&name=unavailable");
        manager.tracks = Arrays.asList(manual, asr(FIRST, "en"), asr(FIRST, "de"));
        unavailableSource = "name=unavailable";
        commit(manager, manual, Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        assertTrue(sourceRequests.get(0).contains("name=unavailable"));
        assertTrue(sourceRequests.get(1).contains("lang=en&kind=asr&sig=fixture"));
        assertEquals(0, provider.getRequestCount());
    }

    @Test
    public void slowCredentialCannotBlockMainOrActivateAfterCcOff() throws Exception {
        install(true);
        regular(FIRST);
        var manager = new Manager(FIRST);
        var started = new java.util.concurrent.CountDownLatch(1);
        var release = new java.util.concurrent.CountDownLatch(1);
        var done = new java.util.concurrent.CountDownLatch(1);
        Credentials.onRead = () -> {
            assertNotSame(android.os.Looper.getMainLooper(), android.os.Looper.myLooper());
            started.countDown();
            try {
                assertTrue(release.await(5, TimeUnit.SECONDS));
            } catch (InterruptedException e) {
                throw new AssertionError(e);
            } finally {
                done.countDown();
            }
        };
        try {
            commit(manager, translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 1);
            assertTrue(started.await(3, TimeUnit.SECONDS));
            for (int i = 0; i < 100; i++) CaptionSession.onTick();
            CaptionSession.onCcState(NativeCaptionBridge.OFF);
            assertFalse(CaptionActions.isVisibleActive());
        } finally {
            release.countDown();
            Credentials.onRead = null;
        }
        assertTrue(done.await(3, TimeUnit.SECONDS));
        frames();
        assertFalse(CaptionActions.isVisibleActive());
        assertTrue(sourceRequests.isEmpty());
        assertEquals(1, Credentials.reads);
    }

    @Test
    public void trackListIsParsedButCannotChooseTheForegroundTarget() {
        install(true);
        regular(FIRST);
        NativeCaptionBridge.onOriginalTrackList(List.of(source(FIRST, "de"), translated(FIRST, "fr"),
                source(SECOND, "fr"), new Track("en", ".en", "invalid")));
        time(0);
        assertFalse(CaptionActions.isVisibleActive());
        assertTrue(sourceRequests.isEmpty());
        commit(new Manager(FIRST), translated(FIRST, "de"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        wasRequested("v", FIRST);
        wasRequested("lang", "de");
        assertEquals(0, provider.getRequestCount());
    }

    @Test
    public void regularToShortsAndBackKeepsEachPlayersOwnCaption() {
        install(true);
        regular(FIRST);
        commitAuthoredTarget(new Manager(FIRST), source(FIRST, "en"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        long firstEpoch = ownerEpoch();
        shorts(true, true);
        video(SECOND);
        type(NONE);
        commit(new Manager(SECOND), translated(SECOND, "fr"), Origin.DEFAULT, 2);
        awaitCaption(FRENCH);
        assertTrue(ownerEpoch() > firstEpoch);
        assertFalse(shows(ORIGINAL));
        shorts(false, false);
        assertFalse(shows(FRENCH));
        regular(THIRD);
        commitAuthoredTarget(new Manager(THIRD), source(THIRD, "en"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        wasRequested("v", THIRD);
    }

    @Test
    public void anEarlyShortsSelectionStartsWhenTheSurfaceAppearsWithoutATick() {
        install(true);
        shorts(true, false);
        Manager manager = new Manager(FIRST);
        commit(manager, translated(FIRST, "fr"), Origin.DEFAULT, 2);
        video(FIRST);
        type(NONE);
        idle(200);
        assertTrue(modelRequests.isEmpty());
        CaptionUiGeometryFixture.shorts = true;
        AiCaptionHook.onPlayerType(NONE);
        awaitCaption(FRENCH);
        assertEquals(Collections.singletonList("fr"), modelRequests);
    }

    @Test
    @Config(qualifiers = "w1264dp-h2736dp-mdpi")
    public void sameShortReentryAfterCloseUsesFreshSelectionWhenLayoutReturns() {
        install(true);
        shorts(true, true);
        video(FIRST);
        type(NONE);
        Manager manager = new Manager(FIRST);
        commit(manager, translated(FIRST, "fr"), Origin.DEFAULT, 2);
        awaitCaption(FRENCH);
        long firstVisit = ownerEpoch();
        shorts(false, false);
        assertFalse(shows(FRENCH));
        commit(manager, translated(FIRST, "de"), Origin.DEFAULT, 2);
        shorts(true, false);
        frames();
        assertEquals(Collections.singletonList("fr"), modelRequests);
        CaptionUiGeometryFixture.shorts = true;
        activity.getWindow().getDecorView().getViewTreeObserver().dispatchOnGlobalLayout();
        awaitCaption(GERMAN);
        assertTrue(ownerEpoch() > firstVisit);
        assertEquals(Arrays.asList("fr", "de"), modelRequests);
    }

    @Test
    public void aLoopingShortRecoversAfterItsSurfaceTemporarilyDisappears() {
        twoCues = true;
        install(true);
        shorts(true, true);
        video(FIRST);
        type(NONE);
        NativeWindow window = new NativeWindow();
        commit(new Manager(FIRST), source(FIRST, "en"), Origin.DEFAULT, 2);
        awaitCaption(ORIGINAL);
        window.assertMasked();
        int writes = window.alphaWrites;
        long started = ownerEpoch();
        CaptionUiGeometryFixture.shorts = false;
        AiCaptionHook.onPlayerType(NONE);
        frames();
        assertFalse(shows(ORIGINAL));
        window.assertMasked();
        CaptionUiGeometryFixture.shorts = true;
        time(6500);
        awaitCaption(NEXT_CUE);
        window.assertMasked();
        assertEquals(writes, window.alphaWrites);
        assertEquals(started, ownerEpoch());
        assertEquals(1, sourceRequests.size());
    }

    @Test
    public void aLateShortsCloseCannotRetractTheCurrentRegularVideo() {
        install(true);
        shorts(true, true);
        video(FIRST);
        type(NONE);
        commit(new Manager(FIRST), translated(FIRST, "fr"), Origin.DEFAULT, 2);
        awaitCaption(FRENCH);
        CaptionUiGeometryFixture.shorts = false;
        regular(SECOND);
        commitAuthoredTarget(new Manager(SECOND), source(SECOND, "en"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        long regular = ownerEpoch();
        shorts(false, false);
        frames();
        assertTrue(shows(ORIGINAL));
        assertEquals(regular, ownerEpoch());
    }

    @Test
    public void shortsOffStaysOffAcrossDefaultSelectionAndAiSwitching() {
        install(true);
        shorts(true, true);
        video(FIRST);
        type(NONE);
        Manager manager = new Manager(FIRST);
        commitAuthoredTarget(manager, source(FIRST, "en"), Origin.DEFAULT, 2);
        awaitCaption(ORIGINAL);
        commit(manager, null, Origin.PREFERRED_TRACK, 1);
        commit(manager, translated(FIRST, "fr"), Origin.DEFAULT, 2);
        assertTrue(CaptionQuickToggle.setEngine(activity, false));
        assertTrue(CaptionQuickToggle.setEngine(activity, true));
        time(0);
        assertFalse(shows(ORIGINAL));
        assertTrue(modelRequests.isEmpty());
        commit(manager, translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(FRENCH);
    }

    @Test
    public void advancingShortsClockOverridesTheRegularPlayersPausedState() {
        install(true);
        shorts(true, true);
        video(FIRST);
        type(NONE);
        VideoState.current = VideoState.PAUSED;
        VideoInformation.position = 1000;
        assertEquals(PlaybackState.STATE_PAUSED, clock().state);
        idle(300);
        VideoInformation.position = 1300;
        assertEquals(PlaybackState.STATE_PLAYING, clock().state);
        idle(520);
        assertEquals(PlaybackState.STATE_PAUSED, clock().state);
    }

    @Test
    public void aPausedSeekAndAnOldVideosClockDoNotLookLikePlayback() {
        install(true);
        regular(FIRST);
        VideoState.current = VideoState.PAUSED;
        VideoInformation.position = 1000;
        assertTrue(clock().available);
        idle(200);
        VideoInformation.position = 6000;
        assertEquals(PlaybackState.STATE_PAUSED, clock().state);
        AiCaptionHook.onVideoId(SECOND);
        assertFalse(clock().available);
        VideoInformation.videoId = SECOND;
        VideoInformation.position = 0;
        assertEquals(PlaybackState.STATE_PAUSED, clock().state);
    }

    @Test
    public void commentsViewportAllowsTheCaptionAcrossTheSideBarsWithoutReplanning() {
        longShortsCue = true;
        install(true);
        shorts(true, true);
        video(FIRST);
        type(NONE);
        commit(new Manager(FIRST), source(FIRST, "zh-Hans"), Origin.DEFAULT, 2);
        awaitCaption(SHORTS_LINE);
        int width = CaptionOverlay.budget().width;
        float initialSize = caption().getTextSize();
        CaptionUiGeometryFixture.bounds = new Rect(400, 40, 864, 860);
        for (int i = 0; i < 5; i++) frames();
        assertTrue(shows(SHORTS_LINE));
        assertEquals(width, CaptionOverlay.budget().width);
        assertEquals(initialSize, caption().getTextSize(), .01f);
        assertTrue("anchor width " + anchor().getWidth(),
                anchor().getWidth() > CaptionUiGeometryFixture.bounds.width());
        assertTrue(anchor().getTranslationX() >= 0);
        assertTrue(anchor().getTranslationX() + anchor().getWidth() <= 1265);
    }

    @Test
    public void reenableMasksNativeSourceThroughRepeatedPagesAndGaps() {
        assertReenableMasksThroughPagesAndGaps(false, false);
    }

    @Test
    public void reenableMasksAuthoredTargetThroughRepeatedPagesAndGaps() {
        assertReenableMasksThroughPagesAndGaps(true, false);
    }

    @Test
    public void reenableMasksModelTranslationThroughRepeatedPagesAndGaps() {
        assertReenableMasksThroughPagesAndGaps(false, true);
    }

    private void assertReenableMasksThroughPagesAndGaps(boolean authoredTarget, boolean model) {
        twoCues = true;
        install(true);
        regular(FIRST);
        NativeWindow window = new NativeWindow();
        Manager manager = new Manager(FIRST);
        if (authoredTarget) commitAuthoredTarget(manager, source(FIRST, "en"), Origin.PREFERRED_TRACK, 2);
        else commit(manager, model ? translated(FIRST, "fr") : source(FIRST, "en"), Origin.PREFERRED_TRACK, 1);
        String caption = model ? FRENCH : ORIGINAL;
        awaitCaption(caption);
        window.assertMasked();

        assertTrue(CaptionQuickToggle.setEngine(activity, false));
        window.assertRestored(Color.BLUE);
        window.dual.setBackgroundColor(Color.GREEN);
        assertTrue(CaptionQuickToggle.setEngine(activity, true));
        await(NativeCaptionBridge::suppressNativeDraw, "mask after asynchronous activation");
        window.assertMasked();
        awaitCaption(caption);
        int writes = window.alphaWrites;
        for (int i = 0; i < 3; i++) {
            time(5100);
            assertFalse(shows(caption));
            window.assertMasked();
            time(6500);
            awaitCaption(model ? NEXT_FRENCH : NEXT_CUE);
            window.assertMasked();
            time(0);
            awaitCaption(caption);
            window.assertMasked();
        }
        assertEquals(writes, window.alphaWrites);
        window.dual.setBackgroundColor(Color.YELLOW);

        NativeCaptionBridge.onCommunityCaptionOwnership(true);
        try {
            window.assertRestored(Color.YELLOW);
            assertFalse(shows(caption));
            time(0);
            window.assertRestored(Color.YELLOW);
        } finally {
            NativeCaptionBridge.onCommunityCaptionOwnership(false);
        }
        awaitCaption(caption);
        window.assertMasked();
        if (!model) assertTrue(modelRequests.isEmpty());
        assertTrue(CaptionQuickToggle.setEngine(activity, false));
        window.assertRestored(Color.YELLOW);
    }

    @Test
    public void replayedPrimaryRejectsSecondaryRequests() {
        install(true);
        regular(FIRST);
        NativeWindow window = new NativeWindow();
        Manager manager = new Manager(FIRST);
        Track carrier = source(FIRST, "en");
        Track primary = new Track("fr", "t.en.fr", carrier.url + "&tlang=fr");
        commit(manager, primary, Origin.PREFERRED_TRACK, 1);
        awaitCaption(FRENCH);
        window.assertMasked();
        long revision = NativeCaptionBridge.selection().revision;
        int writes = window.alphaWrites;
        int sourceCount = sourceRequests.size();

        NativeCaptionBridge.onOfficialOutputRequested(manager, carrier, "fr");
        for (int i = 0; i < 3; i++) {
            commit(manager, carrier, Origin.DEFAULT, 2);
            assertFalse(CaptionSession.matchesRequest(url(FIRST, "es")));
            assertFalse(CaptionSession.matchesRequest(url(FIRST, "es") + "&tlang=fr"));
            assertFalse(CaptionSession.matchesRequest(primary.url + "&tlang=fr"));
            assertTrue(CaptionSession.matchesRequest(primary.url + "&sig=other&fmt=json3"));
            AiCaptionHook.onTimedTextRequest(null, url(FIRST, "es"));
            AiCaptionHook.onTimedTextRequest(null, primary.url);
            window.assertMasked();
        }
        assertTrue(NativeCaptionBridge.selection().revision > revision);
        revision = NativeCaptionBridge.selection().revision;
        assertEquals(writes, window.alphaWrites);
        assertEquals(sourceCount, sourceRequests.size());
        assertEquals(List.of("fr"), modelRequests);
        assertTrue(shows(FRENCH));

        commit(manager, translated(FIRST, "de"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(GERMAN);
        assertTrue(NativeCaptionBridge.selection().revision > revision);
        assertEquals(List.of("fr", "de"), modelRequests);
        window.assertMasked();
        assertEquals(writes + 2, window.alphaWrites);
    }

    @Test
    public void officialCachedOutputSwitchesPrimaryWithoutAnotherNativeSelection() {
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        Track carrier = source(FIRST, "en");
        Track auto = new Track("AUTO_TRANSLATE_CAPTIONS_OPTION", "", "");
        NativeCaptionBridge.onNativeAppliedEvent(manager, carrier, auto, Origin.PREFERRED_TRACK, 1, FIRST);
        assertNull(NativeCaptionBridge.selection());
        assertTrue(sourceRequests.isEmpty());
        NativeCaptionBridge.onOfficialOutputRequested(manager, carrier, "fr");
        awaitCaption(FRENCH);
        long revision = NativeCaptionBridge.selection().revision;
        NativeCaptionBridge.onOfficialOutputRequested(manager, carrier, "fr");
        assertEquals(revision, NativeCaptionBridge.selection().revision);
        NativeCaptionBridge.onOfficialOutputRequested(manager, carrier, "de");
        awaitCaption(GERMAN);
        assertTrue(NativeCaptionBridge.selection().revision > revision);
        assertEquals(List.of("fr", "de"), modelRequests);
        commit(manager, null, Origin.PREFERRED_TRACK, 1);
        NativeCaptionBridge.onOfficialOutputRequested(manager, carrier, "es");
        time(2000);
        assertNull(NativeCaptionBridge.selection());
        assertFalse(CaptionActions.isVisibleActive());
        assertEquals(List.of("fr", "de"), modelRequests);
    }

    @Test
    public void verifiedRequestedTranslationWinsOverTheStableNativeCarrier() {
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        Track carrier = source(FIRST, "en");
        NativeCaptionBridge.onNativeAppliedEvent(
                manager, carrier, translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 1, FIRST);
        awaitCaption(FRENCH);
        assertEquals(List.of("fr"), modelRequests);
        regular(SECOND);
        NativeCaptionBridge.onOfficialOutputRequested(manager, carrier, "de");
        commit(new Manager(SECOND), translated(SECOND, "es"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(SPANISH);
        assertEquals(List.of("fr", "es"), modelRequests);
    }

    @Test
    public void onlineReplyQueuedBeforeCcOffCannotRestoreTheRow() throws Exception {
        enableOfficialMirror();
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        manager.tracks = List.of(source(FIRST, "en"), asr(FIRST, "en"));
        commit(manager, translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(FRENCH);
        var started = new java.util.concurrent.CountDownLatch(1);
        var release = new java.util.concurrent.CountDownLatch(1);
        ReflectionHelpers.setStaticField(AuxOnlineWindow.class, "client",
                new AuxOnlineClient(() -> 0, (url, body, timeout, call) -> {
                    started.countDown();
                    release.await(5, TimeUnit.SECONDS);
                    return new AuxOnlineClient.Response(200, "[[[\"Hallo\"]]]", 0);
                }));
        try {
            setSecondary("de", true);
            await(() -> started.getCount() == 0, "online translation started");
            release.countDown();
            java.util.concurrent.ExecutorService io = ReflectionHelpers.getStaticField(AuxOnlineWindow.class, "IO");
            io.submit(() -> {}).get(3, TimeUnit.SECONDS); // reply posted, main looper still paused
            CaptionSession.onCcState(NativeCaptionBridge.USER_OFF);
            frames();
            assertNull(auxiliaryText());
            assertNull(ReflectionHelpers.getStaticField(CaptionSecondLine.class, "load"));
            assertFalse(NativeCaptionBridge.suppressNativeDraw());
        } finally {
            release.countDown();
        }
    }

    @Test
    public void firstLayoutWaitsForCommitAndAnEmptyPlanReturnsNativeDrawing() throws Exception {
        install(true);
        regular(FIRST);
        NativeWindow window = new NativeWindow();
        Object layouts = ReflectionHelpers.getStaticField(CaptionOverlay.class, "LAYOUTS");
        Object pending = ReflectionHelpers.getStaticField(CaptionOverlay.class, "pending");
        var release = new java.util.concurrent.CountDownLatch(1);
        var started = new java.util.concurrent.CountDownLatch(2);
        for (String lane : List.of("worker", "prefetcher")) {
            java.util.concurrent.ExecutorService io = ReflectionHelpers.getField(layouts, lane);
            io.submit(() -> {
                started.countDown();
                return release.await(10, TimeUnit.SECONDS);
            });
        }
        try {
            assertTrue(started.await(3, TimeUnit.SECONDS));
            commit(new Manager(FIRST), translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 1);
            await(() -> RebuildController.ownsCaptionDisplay()
                    && !((String) ReflectionHelpers.getField(pending, "layout")).isEmpty(), "pending first layout");
            NativeCaptionBridge.syncDrawOwnership();
            window.assertRestored(Color.BLUE);
        } finally {
            release.countDown();
        }
        awaitCaption(FRENCH);
        window.assertMasked();
        String key = ReflectionHelpers.getField(pending, "layout");
        java.util.Map<String, List<?>> cache = ReflectionHelpers.getField(layouts, "cache");
        List<?> pages;
        synchronized (layouts) { pages = cache.put(key, List.of()); }
        try {
            ReflectionHelpers.callInstanceMethod(pending, "invalidateContent");
            ReflectionHelpers.callStaticMethod(CaptionOverlay.class, "render");
            assertTrue((boolean) ReflectionHelpers.getField(pending, "layoutFailed"));
            NativeCaptionBridge.syncDrawOwnership();
            window.assertRestored(Color.BLUE);
            assertFalse(shows(FRENCH));
        } finally {
            synchronized (layouts) { cache.put(key, pages); }
        }
        ReflectionHelpers.callInstanceMethod(pending, "invalidateContent");
        ReflectionHelpers.callStaticMethod(CaptionOverlay.class, "render");
        awaitCaption(FRENCH);
        window.assertMasked();
    }

    @Test
    public void aFailedAuthoredTargetProbeFallsBackToTranslation() {
        unavailableSource = "name=unavailable";
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        manager.tracks = List.of(source(FIRST, "en"),
                new Track("fr", ".fr", url(FIRST, "fr") + "&name=unavailable"));
        commit(manager, translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(FRENCH);
        assertEquals(List.of("fr"), modelRequests);
        assertEquals(1, provider.getRequestCount());
        assertEquals(List.of(manager.tracks.get(1).url, url(FIRST, "en") + "&fmt=json3"),
                sourceRequests);
    }

    @Test
    public void secondaryPreferenceChangesReuseRawAndAuthoredTracksWithoutModelRequests() {
        enableOfficialMirror();
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        manager.tracks = List.of(source(FIRST, "en"), asr(FIRST, "en"), source(FIRST, "de"),
                source(FIRST, "es-MX"));
        setSecondary("video", true);
        commit(manager, translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(FRENCH);
        await(() -> ORIGINAL.equals(auxiliaryText()), "active raw original cue");
        int primarySources = sourceRequests.size(), models = provider.getRequestCount();
        int page = ReflectionHelpers.getStaticField(CaptionOverlay.class, "shownPage");
        setSecondary("fr", true);
        assertNull(auxiliaryText());
        // es-ES already matches the authored es-MX track. Control completion
        // explicitly so a fast worker cannot publish before the pending check.
        holdFirstSource = true;
        setSecondary("es-ES", true);
        await(() -> sourceStarted.getCount() == 0, "regional track requested");
        assertNull(auxiliaryText());
        releaseSource.countDown();
        await(() -> ORIGINAL.equals(auxiliaryText()), "regional authored fallback");
        setSecondary("es-MX", true);
        await(() -> ORIGINAL.equals(auxiliaryText()), "uploaded cue");
        assertEquals(primarySources + 1, sourceRequests.size());
        assertEquals(url(FIRST, "es-MX"), sourceRequests.get(primarySources));
        setSecondary("default", false);
        assertNull(auxiliaryText());
        setSecondary("video", true);
        await(() -> ORIGINAL.equals(auxiliaryText()), "re-enabled original cue");
        setSecondary("off", true);
        assertNull(auxiliaryText());
        assertEquals(page, (int) ReflectionHelpers.getStaticField(CaptionOverlay.class, "shownPage"));
        assertEquals(models, provider.getRequestCount());
    }

    @Test
    public void onlineSecondarySurvivesCarrierReplayAndGoogleThrottle() {
        enableOfficialMirror();
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        Track carrier = asr(FIRST, "en");
        Track primary = new Track("zh-Hans", "ta.en.zh-Hans", carrier.url + "&tlang=zh-Hans");
        manager.tracks = List.of(carrier);
        commit(manager, primary, Origin.PREFERRED_TRACK, 1);
        awaitCaption(SIMPLIFIED_CHINESE);
        var started = new java.util.concurrent.CountDownLatch(1);
        var release = new java.util.concurrent.CountDownLatch(1);
        var requests = new java.util.concurrent.atomic.AtomicInteger();
        ReflectionHelpers.setStaticField(AuxOnlineWindow.class, "client",
                new AuxOnlineClient(() -> 0, (url, body, timeout, call) -> {
                    requests.incrementAndGet();
                    if (url.contains("googleapis")) return new AuxOnlineClient.Response(429, "", 0);
                    started.countDown();
                    release.await(5, java.util.concurrent.TimeUnit.SECONDS);
                    return new AuxOnlineClient.Response(200, "[{\"translations\":[{\"to\":\"zh-Hant\","
                            + "\"text\":\"" + TRADITIONAL_CHINESE + "\"}]}]", 0);
                }));
        try {
            setSecondary("zh-Hant", true);
            await(() -> started.getCount() == 0, "Edge dispatched");
            NativeCaptionBridge.onOfficialOutputRequested(manager, carrier, "zh-Hans");
            commit(manager, carrier, Origin.DEFAULT, 2);
            release.countDown();
            await(() -> TRADITIONAL_CHINESE.equals(auxiliaryText()), "Edge result after replay");
            assertEquals(2, requests.get());
            var log = CaptionDiagnostics.history(activity);
            assertTrue(log.contains("stage=google;reason=http;status=429"));
            assertTrue(log.contains("stage=edge;reason=ok;status=200"));
            assertTrue(log.contains("stage=window;reason=ready"));
            assertFalse(log.contains("Hello+world"));
            assertFalse(log.contains(TRADITIONAL_CHINESE));
        } finally {
            release.countDown();
        }
    }

    @Test
    public void missingThirdLanguageUsesIndependentClientWhilePaused() {
        enableOfficialMirror();
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        manager.tracks = List.of(source(FIRST, "en"), asr(FIRST, "en"));
        commit(manager, translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(FRENCH);
        VideoState.current = VideoState.PAUSED;
        int models = provider.getRequestCount();
        var requests = new java.util.concurrent.CopyOnWriteArrayList<String>();
        ReflectionHelpers.setStaticField(AuxOnlineWindow.class, "client",
                new AuxOnlineClient(() -> 0, (url, body, timeout, call) -> {
                    requests.add(url);
                    return new AuxOnlineClient.Response(200, "[[[\"<b>Hallo!</b>\"]]]", 0);
                }));
        setSecondary("de", true);
        await(() -> "Hallo!".equals(auxiliaryText()), "online third language");
        assertTrue(requests.get(0).endsWith("&sl=en&tl=de&q=Hello+world."));
        assertEquals(1, requests.size());
        holdFirstSource = true;
        NativeCaptionBridge.onOriginalTrackList(List.of(source(FIRST, "en"), asr(FIRST, "en"), source(FIRST, "de")));
        await(() -> sourceStarted.getCount() == 0, "same-language upload supersedes online");
        await(() -> auxiliaryText() == null, "retire online cues during upload");
        releaseSource.countDown();
        await(() -> ORIGINAL.equals(auxiliaryText()), "uploaded replacement");
        setSecondary("off", false);
        await(() -> auxiliaryText() == null, "disable secondary");
        assertEquals(models, provider.getRequestCount());
        awaitCaption(FRENCH);
    }

    @Test
    public void pausedEnableRendersOnlyOriginalAndUploadedTrack() {
        enableOfficialMirror();
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        manager.tracks = List.of(source(FIRST, "en"), asr(FIRST, "en"), source(FIRST, "es"));
        commit(manager, translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(FRENCH);

        // The player stays paused at the initial position throughout the preference changes.
        VideoState.current = VideoState.PAUSED;
        setSecondary("video", true);
        await(() -> ORIGINAL.equals(auxiliaryText()), "paused original");
        setSecondary("off", false);
        await(() -> auxiliaryText() == null, "pause in monolingual mode before translation");
        setSecondary("de", true);
        setSecondary("off", false);
        await(() -> auxiliaryText() == null, "pause in monolingual mode before upload");
        setSecondary("es", true);
        await(() -> ORIGINAL.equals(auxiliaryText()), "paused uploaded track");
        var committed = caption().getLayout();
        int width = anchor().getWidth();
        float top = anchor().getY();
        assertSame(committed, ReflectionHelpers.getField(caption(), "primary"));
        setSecondary("de", true);
        await(() -> auxiliaryText() == null, "missing track clears secondary");
        assertSame(committed, caption().getLayout());
        assertSame(committed, ReflectionHelpers.getField(caption(), "primary"));
        CaptionOverlay.setAuxiliaryCues("de", List.of(), null);
        await(() -> auxiliaryText() == null, "secondary page gap");
        assertSame(committed, ReflectionHelpers.getField(caption(), "primary"));
        assertEquals(width, anchor().getWidth());
        assertEquals(top, anchor().getY(), .01f);
    }

    @Test
    public void dualFastPageCommitKeepsTheMeasuredSpecAndReusesThePrimaryLayout() {
        enableOfficialMirror();
        install(true);
        regular(FIRST);
        commit(new Manager(FIRST), translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(FRENCH);
        VideoState.current = VideoState.PAUSED;
        activity.getSharedPreferences("morphe_prefs", 0).edit()
                .putBoolean("morphe_bilingual_caption_independent", true)
                .putInt("morphe_bilingual_caption_scale", 130)
                .putInt("morphe_bilingual_caption_width_mode", 0)
                .putInt("morphe_bilingual_caption_width", 45).commit();
        long[] at = {0};
        var guard = new CaptionOverlay.RenderGuard() {
            @Override public boolean isValid() { return true; }
            @Override public long displayPosition(long supplied) { return at[0]; }
        };
        var spec = new app.yydarlinker.aicaptions.CaptionRenderSpec("fr",
                app.yydarlinker.aicaptions.CaptionLanguageProfile.fromCode("fr"), false);
        var first = new app.yydarlinker.aicaptions.CaptionAuxiliaryCue("a", 0, 250, "First", false, null);
        var second = new app.yydarlinker.aicaptions.CaptionAuxiliaryCue("b", 250, 600, "Second", false, null);
        CaptionOverlay.setAuxiliaryCues("en", List.of(first, second), null);
        CaptionOverlay.showEvent(("Le train traverse la vallée, puis il passe dans le village. "
                + "Tout le monde descend avant de continuer le voyage. ").repeat(3).strip(),
                guard, "dual-fast-test", 0, 12000, 0, spec, null);
        await(() -> "First".equals(auxiliaryText()), "first prepared dual page");
        assertTrue(CaptionDiagnostics.history(activity).contains("AUX_PAGE lines=1;reason=READY;unitId=a;primaryPage="));
        var primary = caption().getLayout();
        assertSame(primary, ReflectionHelpers.getField(caption(), "primary"));
        var budget = (app.yydarlinker.aicaptions.CaptionPresentationBudget)
                ReflectionHelpers.getStaticField(CaptionOverlay.class, "layoutBudget");
        assertEquals(budget.width, primary.getWidth());
        assertEquals(budget.preferredPx, caption().getTextSize(), .01f);
        assertTrue(budget.preferredPx > CaptionOverlay.budget().preferredPx);
        at[0] = 250;
        CaptionOverlay.position(at[0], guard);
        await(() -> "Second".equals(auxiliaryText()), "independent second page");
        assertSame(primary, ReflectionHelpers.getField(caption(), "primary"));

        Object pending = ReflectionHelpers.getStaticField(CaptionOverlay.class, "pending");
        List<app.yydarlinker.aicaptions.CaptionDisplayPage> pages = ReflectionHelpers.getField(pending, "pages");
        assertTrue(pages.size() > 1);
        at[0] = pages.get(1).start;
        ReflectionHelpers.callStaticMethod(CaptionOverlay.class, "advancePreparedPage");
        assertEquals(pages.get(1).text, caption().getText().toString());
        assertSame(budget, ReflectionHelpers.getStaticField(CaptionOverlay.class, "layoutBudget"));
        assertSame(caption().getLayout(), ReflectionHelpers.getField(caption(), "primary"));
        assertEquals(budget.width, caption().getLayout().getWidth());
    }

    @Test
    public void translatedCarrierRevisionKeepsTheSourceWindowAndAuxiliaryCache() {
        enableOfficialMirror();
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        Track carrier = asr(FIRST, "en");
        Track primary = new Track("fr", "ta.en.fr", carrier.url + "&tlang=fr");
        manager.tracks = List.of(carrier);
        commit(manager, primary, Origin.PREFERRED_TRACK, 1);
        awaitCaption(FRENCH);
        setSecondary("en", true);
        await(() -> ORIGINAL.equals(auxiliaryText()), "source secondary");
        Object units = ReflectionHelpers.getStaticField(CaptionSecondLine.class, "sourceUnits");
        long revision = NativeCaptionBridge.selection().revision;
        int sources = sourceRequests.size();
        NativeCaptionBridge.onOfficialOutputRequested(manager, carrier, "fr");
        commit(manager, carrier, Origin.DEFAULT, 2);
        assertTrue(NativeCaptionBridge.selection().revision > revision);
        assertSame(units, ReflectionHelpers.getStaticField(CaptionSecondLine.class, "sourceUnits"));
        assertEquals(ORIGINAL, auxiliaryText());
        assertEquals(sources, sourceRequests.size());
    }

    @Test public void diagnosticRingsKeepSurfaceEvidenceAcrossStreamingBursts() {
        var context = org.robolectric.RuntimeEnvironment.getApplication();
        CaptionDiagnostics.clear(context);
        CaptionDiagnostics.mark(context, "VISIT_OPEN", "visit=42");
        CaptionDiagnostics.display(1, "state=MINIPLAYER;mask=false");
        for (int i = 0; i < 1000; i++) {
            CaptionDiagnostics.layout(i, 42, "SHOWN", "BOTTOM", 700, 680, i, 80, 700 - i, 40);
            CaptionDiagnostics.mark(context, "REBUILD_UNIT_MODE", "count=" + i);
        }
        String history = CaptionDiagnostics.history(context);
        assertTrue(history.contains("VISIT_OPEN visit=42"));
        assertTrue(history.contains("DISPLAY\n"));
        assertTrue(history.contains("state=MINIPLAYER;mask=false"));
        assertTrue(history.contains("LAYOUT\ndropped=616"));
        assertTrue(history.contains("frame=999;visit=42"));
        CaptionDiagnostics.clear(context);
        assertFalse(CaptionDiagnostics.history(context).contains("frame=999"));
    }

    @Test
    public void diagnosticSummarySurvivesTheRingBuffer() {
        var context = org.robolectric.RuntimeEnvironment.getApplication();
        CaptionDiagnostics.clear(context);
        CaptionDiagnostics.activeCaption("AUX_ROUTE", "path=C;secondary=de");
        CaptionDiagnostics.activeCaption("CAPTION_SWITCH", "session=reused;firstAuxMs=20");
        for (int i = 0; i < 140; i++) CaptionDiagnostics.mark(context, "AUX_WORK", "batch=" + i);
        String history = CaptionDiagnostics.history(context);
        assertTrue(history.startsWith("ACTIVE_CAPTION"));
        assertTrue(history.contains("AUX_ROUTE path=C;secondary=de"));
        assertTrue(history.contains("CAPTION_SWITCH session=reused;firstAuxMs=20"));
        assertEquals(128, history.lines().filter(line -> line.contains(" AUX_WORK ")).count());
        CaptionDiagnostics.clearActiveCaption();
    }

    @Test
    public void failedUploadDoesNotFetchAnAsrFallbackAndWaitingHasOnlyOneRow() throws Exception {
        enableOfficialMirror();
        holdFirstModel = true;
        unavailableSource = "name=missing";
        install(true);
        regular(FIRST);
        Manager manager = new Manager(FIRST);
        manager.tracks = List.of(source(FIRST, "en"), asr(FIRST, "en"));
        setSecondary("video", true);
        commit(manager, translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 1);
        await(() -> modelStarted.getCount() == 0, "modelStarted");
        frames();
        assertNull(auxiliaryText());
        releaseModel.countDown();
        awaitCaption(FRENCH);
        await(() -> ORIGINAL.equals(auxiliaryText()), "raw original after model delivery");
        Track missing = new Track("de", ".de", url(FIRST, "de") + "&name=missing");
        NativeCaptionBridge.onOriginalTrackList(List.of(source(FIRST, "en"), asr(FIRST, "en"),
                asr(FIRST, "de"), missing));
        setSecondary("de", true);
        await(() -> sourceRequests.contains(missing.url), "strict upload attempt");
        await(() -> {
            idle(1000);
            return CaptionDiagnostics.history(activity).contains("path=UNAVAILABLE");
        }, "bounded uploaded track retries");
        String log = CaptionDiagnostics.history(activity);
        assertTrue(log.contains("status=failed;reason=track_load_failed"));
        assertEquals(1, log.lines().filter(line -> line.contains("HOOK_FAILURE stage=aux_track_fetch;")).count());
        assertFalse(log.lines().anyMatch(line -> line.contains("AUX_WORK")
                && line.contains("status=complete") && line.contains("cues=0")));
        assertEquals(3, sourceRequests.stream().filter(missing.url::equals).count());
        time(2000);
        assertNull(auxiliaryText());
        assertFalse(sourceRequests.stream().anyMatch(u -> u.contains("lang=de&kind=asr")));
        assertEquals(List.of("fr"), modelRequests);
    }

    @Test
    public void pausedMirrorPlacementAndResetMoveTheExistingCaption() {
        enableOfficialMirror();
        install(true);
        regular(FIRST);
        VideoState.current = VideoState.PAUSED;
        Manager manager = new Manager(FIRST);
        commit(manager, source(FIRST, "en"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(ORIGINAL);
        float bottom = anchor().getY();
        activity.getSharedPreferences("morphe_prefs", 0).edit()
                .putInt("morphe_caption_position", 75).apply();
        await(() -> anchor().getY() < bottom, "paused placement");
        float baseline = anchor().getY();
        AiCaptionConfig.saveDragPosition(activity, false, .6f);
        AiCaptionConfig.saveDragPosition(activity, true, .5f);
        CaptionOverlay.refreshStyle(activity);
        await(() -> anchor().getY() > baseline, "saved position");
        activity.getSharedPreferences("morphe_prefs", 0).edit()
                .putBoolean("morphe_bilingual_caption_independent", true).apply();
        frames();
        assertEquals(.6f, AiCaptionConfig.savedCaptionPosition(activity, false), 0);
        activity.getSharedPreferences("morphe_prefs", 0).edit()
                .putInt("morphe_bilingual_caption_position", 25).apply();
        await(() -> Float.isNaN(AiCaptionConfig.savedCaptionPosition(activity, false)),
                "official position change");
        assertTrue(Float.isNaN(AiCaptionConfig.savedCaptionPosition(activity, true)));
        await(() -> anchor().getY() == baseline, "paused position reset");
    }

    private static void enableOfficialMirror() {
        ReflectionHelpers.callStaticMethod(MorpheCaptionStyleMirror.class, "overrideCapabilityForTests",
                ReflectionHelpers.ClassParameter.from(Boolean.class, Boolean.TRUE));
    }

    private void setSecondary(String language, boolean enabled) {
        activity.getSharedPreferences("morphe_prefs", 0).edit()
                .putBoolean("morphe_dual_captions_enabled", enabled)
                .putString("morphe_secondary_caption_language", language).apply();
        frames();
    }

    public static class EarlyOnCreateActivity extends Activity {
        int prematurePipCalls;

        @Override protected void onCreate(Bundle state) {
            StartupWindow.blocked = getWindow();
            try {
                CaptionAddonSupport.initialize(this);
            } finally {
                StartupWindow.blocked = null;
            }
            super.onCreate(state);
        }

        @Override public boolean isInPictureInPictureMode() {
            if (getWindow() == null || getWindow().peekDecorView() == null) {
                prematurePipCalls++;
                throw new NullPointerException("Host has yet to create the decor");
            }
            return super.isInPictureInPictureMode();
        }
    }

    @Implements(className = "com.android.internal.policy.PhoneWindow", isInAndroidSdk = false)
    public static class StartupWindow extends ShadowPhoneWindow {
        static Window blocked;
        static int prematureDecorCalls;

        @Implementation protected View peekDecorView() {
            return realWindow == blocked ? null
                    : Shadow.directlyOn(realWindow, "com.android.internal.policy.PhoneWindow", "peekDecorView");
        }

        @Implementation protected View getDecorView() {
            if (realWindow == blocked) {
                prematureDecorCalls++;
                throw new NullPointerException("Host has yet to create the decor");
            }
            return Shadow.directlyOn(realWindow, "com.android.internal.policy.PhoneWindow", "getDecorView");
        }
    }

    @Test
    @Config(shadows = StartupWindow.class)
    public void onCreateHookBindsBeforeDecorAndRecoversWindowObserversWhenReady() {
        boolean patchWasInitialized = MiniplayerPatch.Probe.initialized;
        int readsBeforeStartup = MiniplayerPatch.Probe.reads;
        enableOfficialMirror();
        activity.finish();
        var lifecycle = Robolectric.buildActivity(EarlyOnCreateActivity.class);
        activity = lifecycle.get();
        AiCaptionConfig.saveEnabled(activity, true);
        var prefs = activity.getSharedPreferences("morphe_prefs", 0);
        prefs.edit().putString("morphe_miniplayer_type", "MINIMAL").commit();
        long epochBeforeStartup = CaptionPlayer.ownerEpoch();
        lifecycle.create();

        assertEquals(epochBeforeStartup + 1, CaptionPlayer.ownerEpoch());
        assertEquals(0, StartupWindow.prematureDecorCalls);
        assertEquals(0, lifecycle.get().prematurePipCalls);
        assertFalse(CaptionDiagnostics.history(activity).contains("HOOK_FAILURE"));
        WeakReference<Activity> overlayOwner = ReflectionHelpers.getStaticField(CaptionOverlay.class, "activityRef");
        WeakReference<Activity> surfaceOwner = ReflectionHelpers.getStaticField(CaptionSurface.class, "activity");
        assertSame(activity, overlayOwner.get());
        assertSame(activity, surfaceOwner.get());
        assertEquals(patchWasInitialized, MiniplayerPatch.Probe.initialized);
        assertEquals(readsBeforeStartup, MiniplayerPatch.Probe.reads);
        assertSame(activity, CaptionPlayer.activity());
        assertTrue(TranslationRuntime.host() instanceof CaptionRuntimePorts);
        var mirror = MorpheCaptionStyleMirror.get(activity);
        assertSame(mirror, ReflectionHelpers.getStaticField(CaptionSecondLine.class, "preferences"));
        assertNull(ReflectionHelpers.getStaticField(CaptionPlayer.class, "playerLayouts"));

        StartupWindow.blocked = activity.getWindow();
        try {
            CaptionPlayer.onShortsStateChanged(true);
            CaptionPlayer.waitForShortsLayout();
            idle(200);
            assertEquals(0, StartupWindow.prematureDecorCalls);
            assertEquals(0, lifecycle.get().prematurePipCalls);
            assertNull(ReflectionHelpers.getStaticField(CaptionPlayer.class, "shortsLayouts"));
        } finally {
            StartupWindow.blocked = null;
        }
        activity.setContentView(new FrameLayout(activity));
        lifecycle.start().resume().visible();
        CaptionPlayer.reconcileCurrentPlayerType();
        var layouts = activity.getWindow().peekDecorView().getViewTreeObserver();
        assertSame(layouts, ReflectionHelpers.getStaticField(CaptionPlayer.class, "playerLayouts"));
        assertSame(layouts, ReflectionHelpers.getStaticField(CaptionPlayer.class, "shortsLayouts"));
        CaptionPlayer.onShortsStateChanged(false);

        regular(FIRST);
        CaptionDiagnostics.clear(activity);
        commit(new Manager(FIRST), translated(FIRST, "fr"), Origin.DEFAULT, 0);
        CaptionSession.onCcState(NativeCaptionBridge.ON);
        await(() -> ReflectionHelpers.getStaticField(CaptionSecondLine.class, "visit") != null,
                "secondary owner after activation");
        ReflectionHelpers.setStaticField(CaptionSecondLine.class, "preferences", null);
        CaptionSession.onCcState(NativeCaptionBridge.ON);
        assertSame(mirror, ReflectionHelpers.getStaticField(CaptionSecondLine.class, "preferences"));
        awaitCaption(FRENCH);
        assertTrue(CaptionDiagnostics.history(activity).contains(" REBUILD_DISPLAY_RESULT "));
        assertEquals(readsBeforeStartup, MiniplayerPatch.Probe.reads);

        CaptionUiGeometryFixture.miniplayer = true;
        MiniplayerPatch.Probe.activeType = "MODERN_1";
        type(WATCH_WHILE_MINIMIZED);
        assertTrue(MiniplayerPatch.Probe.initialized);
        assertTrue(MiniplayerPatch.Probe.reads > readsBeforeStartup);
        assertEquals(CaptionPlayer.MINIPLAYER, CaptionPlayer.state());
        prefs.edit().putBoolean("morphe_captions_in_miniplayer", false).commit();
        assertEquals(CaptionPlayer.COMPACT, CaptionPlayer.state());
        prefs.edit().putBoolean("morphe_captions_in_miniplayer", true).commit();
        assertEquals(CaptionPlayer.MINIPLAYER, CaptionPlayer.state());

        var shadow = org.robolectric.Shadows.shadowOf(activity);
        ReflectionHelpers.setField(shadow, "isInPictureInPictureMode", true);
        layouts.dispatchOnPreDraw();
        assertEquals(CaptionPlayer.COMPACT, CaptionPlayer.state());
        ReflectionHelpers.setField(shadow, "isInPictureInPictureMode", false);
        layouts.dispatchOnPreDraw();
        assertEquals(CaptionPlayer.MINIPLAYER, CaptionPlayer.state());
    }

    @Test
    public void hookFailureDiagnosticsRecordOnlyCallbackExceptionAndFirstMethod() {
        install(true);
        CaptionDiagnostics.clear(activity);
        AiCaptionHook.dispatch("fixtureCallback", () -> {
            IllegalStateException failure = new IllegalStateException("fixture failure detail");
            failure.setStackTrace(new StackTraceElement[] {
                    new StackTraceElement("FixtureClass", "firstMethod", "FixtureFile.java", 42)
            });
            throw failure;
        });
        var failures = CaptionDiagnostics.history(activity).lines()
                .filter(line -> line.contains(" HOOK_FAILURE "))
                .map(line -> line.substring(line.indexOf(" HOOK_FAILURE ") + " HOOK_FAILURE ".length()))
                .toList();
        assertEquals(List.of("callback=fixtureCallback;exception=java.lang.IllegalStateException;method=firstMethod"),
                failures);
    }

    @Test public void sourceMiniCommit() { checkMiniCommit(false, false); }
    @Test public void uploadedMiniCommit() { checkMiniCommit(true, false); }
    @Test public void modelMiniCommit() { checkMiniCommit(false, true); }

    private void checkMiniCommit(boolean uploaded, boolean model) {
        enableOfficialMirror();
        twoCues = true;
        install(true);
        regular(FIRST);
        VideoState.current = VideoState.PAUSED;
        NativeWindow window = new NativeWindow();
        Manager manager = new Manager(FIRST);
        if (uploaded) commitAuthoredTarget(manager, source(FIRST, "en"), Origin.PREFERRED_TRACK, 1);
        else commit(manager, model ? translated(FIRST, "fr") : source(FIRST, "en"), Origin.PREFERRED_TRACK, 1);
        String first = model ? FRENCH : ORIGINAL;
        awaitCaption(first);
        window.assertMasked();
        CaptionUiGeometryFixture.bounds = new Rect(520, 600, 900, 830);
        CaptionUiGeometryFixture.miniplayer = true;
        type(WATCH_WHILE_MINIMIZED);
        assertFalse(shows(first));
        window.assertRestored(Color.BLUE);
        awaitCaption(first);
        window.assertMasked();
        time(5100);
        assertFalse(shows(first));
        window.assertMasked();
        time(6500);
        awaitCaption(model ? NEXT_FRENCH : NEXT_CUE);
        window.assertMasked();
        type(WATCH_WHILE_MAXIMIZED);
        window.assertRestored(Color.BLUE);
        if (!model) assertTrue(modelRequests.isEmpty());
    }

    @Test public void previousShortsExitDoesNotBlockMiniCommit() {
        enableOfficialMirror();
        install(true);
        regular(FIRST);
        shorts(true, true);
        shorts(false, false);
        regular(SECOND);
        NativeWindow window = new NativeWindow();
        commit(new Manager(SECOND), source(SECOND, "fr"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        CaptionUiGeometryFixture.miniplayer = true;
        type(WATCH_WHILE_MINIMIZED);
        assertEquals(CaptionPlayer.MINIPLAYER, CaptionPlayer.state());
        assertFalse(CaptionPlayer.shortsExitBlocked());
        awaitCaption(ORIGINAL);
        window.assertMasked();
    }

    @Test public void missingPlayerTypeCannotExposeAnUnmaskedCaption() {
        enableOfficialMirror();
        install(true);
        current = null;
        video(FIRST);
        NativeWindow window = new NativeWindow();
        commit(new Manager(FIRST), source(FIRST, "fr"), Origin.PREFERRED_TRACK, 1);
        await(CaptionRuntimePorts::sessionOwnsDisplay, "source available");
        frames();
        assertEquals(CaptionPlayer.UNKNOWN, CaptionPlayer.state());
        assertFalse(shows(ORIGINAL));
        window.assertRestored(Color.BLUE);
        type(WATCH_WHILE_MAXIMIZED);
        awaitCaption(ORIGINAL);
        window.assertMasked();
    }

    @Test public void automaticBaselineSurvivesRepeatedRelayout() {
        enableOfficialMirror();
        install(true);
        regular(FIRST);
        NativeWindow window = new NativeWindow();
        window.setTranslationY(140f);
        commit(new Manager(FIRST), source(FIRST, "fr"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        frames();
        float top = anchor().getY();
        window.requestLayout();
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(top, anchor().getY(), 1f);
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(top, anchor().getY(), 1f);
        window.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(top, anchor().getY(), 1f);
        frames();
        assertEquals(top, anchor().getY(), 1f);
    }

    @Test
    public void pausedMiniplayerObeysTheLiveSwitchAndRetainsTheCachedTranslation() {
        enableOfficialMirror();
        var preferences = activity.getSharedPreferences("morphe_prefs", 0);
        preferences.edit().putInt("morphe_caption_width_native_percent", 50)
                .putInt("morphe_caption_position", 100).commit();
        install(true);
        regular(FIRST);
        VideoState.current = VideoState.PAUSED;
        NativeWindow window = new NativeWindow();
        Manager manager = new Manager(FIRST);
        Track track = translated(FIRST, "fr");
        commit(manager, track, Origin.PREFERRED_TRACK, 1);
        awaitCaption(FRENCH);
        float regularSize = caption().getTextSize();
        AiCaptionConfig.saveDragPosition(activity, false, .2f);
        AiCaptionConfig.saveDragPosition(activity, true, .4f);
        CaptionUiGeometryFixture.bounds = new Rect(520, 600, 900, 830);
        CaptionUiGeometryFixture.miniplayer = true;
        type(WATCH_WHILE_MINIMIZED);
        assertEquals(CaptionPlayer.MINIPLAYER, CaptionPlayer.state());
        awaitCaption(FRENCH);
        assertTrue(caption().getTextSize() < regularSize);
        assertEquals(Math.round(380 * .92f), CaptionOverlay.budget().width
                + caption().getPaddingLeft() + caption().getPaddingRight());
        assertTrue(anchor().getY() > 715);
        assertTrue(anchor().getY() + anchor().getHeight() <= 830);
        assertNull(activity.getWindow().getDecorView().findViewWithTag("yydarlinker.ai.caption.touch"));
        var event = android.view.MotionEvent.obtain(0, 0, android.view.MotionEvent.ACTION_DOWN, 1, 1, 0);
        try {
            assertFalse(anchor().dispatchTouchEvent(event));
        } finally {
            event.recycle();
        }
        window.assertMasked();
        AiCaptionHook.onTimedTextRequest(null, track.url + "&fmt=json3");

        preferences.edit().putBoolean("morphe_captions_in_miniplayer", false).commit();
        assertEquals(View.GONE, anchor().getVisibility());
        assertEquals("", caption().getText().toString());
        window.assertRestored(Color.BLUE);
        preferences.edit().putBoolean("morphe_captions_in_miniplayer", true).commit();
        awaitCaption(FRENCH);
        window.assertMasked();
        assertEquals(.2f, AiCaptionConfig.savedCaptionPosition(activity, false), 0f);
        assertEquals(.4f, AiCaptionConfig.savedCaptionPosition(activity, true), 0f);
        assertEquals(1, sourceRequests.size());
        assertEquals(List.of("fr"), modelRequests);
    }

    @Test
    public void minimizedExitPathsClearTheAnchorAndReleaseTheNativeWindowImmediately() {
        enableOfficialMirror();
        install(true);
        regular(FIRST);
        NativeWindow window = new NativeWindow();
        commit(new Manager(FIRST), source(FIRST, "en"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(ORIGINAL);
        CaptionUiGeometryFixture.miniplayer = true;
        for (var exit : List.of(WATCH_WHILE_SLIDING_MINIMIZED_MAXIMIZED,
                WATCH_WHILE_SLIDING_MAXIMIZED_FULLSCREEN, WATCH_WHILE_SLIDING_MINIMIZED_DISMISSED,
                INLINE_MINIMAL, NONE, HIDDEN)) {
            type(WATCH_WHILE_MINIMIZED);
            awaitCaption(ORIGINAL);
            type(exit);
            assertFalse(shows(ORIGINAL));
            assertEquals("", caption().getText().toString());
            window.assertRestored(Color.BLUE);
            frames();
            assertFalse(shows(ORIGINAL));
        }
        type(WATCH_WHILE_MINIMIZED);
        awaitCaption(ORIGINAL);
        CaptionUiGeometryFixture.miniplayer = false;
        frames();
        assertFalse(shows(ORIGINAL));
        window.assertRestored(Color.BLUE);
    }

    @Test
    public void pausedMiniplayerAndRegularPipRestoreNativeWithoutReplay() {
        enableOfficialMirror();
        install(true);
        regular(FIRST);
        VideoState.current = VideoState.PAUSED;
        var nativeWindow = new NativeWindow();
        var track = translated(FIRST, "fr");
        var manager = new Manager(FIRST);
        commit(manager, track, Origin.PREFERRED_TRACK, 1);
        awaitCaption(FRENCH);
        CaptionUiGeometryFixture.miniplayer = true;
        String requested = track.url + "&fmt=json3";
        var shadow = org.robolectric.Shadows.shadowOf(activity);
        try {
            for (var from : List.of(WATCH_WHILE_MAXIMIZED, WATCH_WHILE_MINIMIZED)) {
                type(from);
                awaitCaption(FRENCH);
                AiCaptionHook.onTimedTextRequest(null, requested);
                ReflectionHelpers.setField(shadow, "isInPictureInPictureMode", true);
                frames();
                assertEquals("", caption().getText().toString());
                nativeWindow.assertRestored(Color.BLUE);
                ReflectionHelpers.setField(shadow, "isInPictureInPictureMode", false);
                awaitCaption(FRENCH);
                nativeWindow.assertMasked();
            }
            assertEquals(List.of("fr"), modelRequests);
        } finally {
            ReflectionHelpers.setField(shadow, "isInPictureInPictureMode", false);
        }
    }

    @Test
    public void miniplayerBilingualStackDropsOneLineAtATimeAndRestoresInWatch() {
        enableOfficialMirror();
        activity.getSharedPreferences("morphe_prefs", 0).edit()
                .putBoolean("morphe_bilingual_caption_independent", true)
                .putInt("morphe_bilingual_secondary_caption_scale", 150)
                .putInt("morphe_bilingual_caption_gap", 16).commit();
        install(true);
        regular(FIRST);
        VideoState.current = VideoState.PAUSED;
        var manager = new Manager(FIRST);
        longTrackLanguage = "es-MX";
        manager.tracks = List.of(source(FIRST, "en"), asr(FIRST, "en"), source(FIRST, longTrackLanguage));
        setSecondary(longTrackLanguage, true);
        commit(manager, translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(FRENCH);
        await(() -> auxiliaryText() != null, "authored track ready");
        int requests = sourceRequests.size();
        CaptionUiGeometryFixture.miniplayer = true;
        CaptionUiGeometryFixture.bounds = new Rect(0, 0, 240, 176);
        type(WATCH_WHILE_MINIMIZED);
        awaitCaption(FRENCH);
        await(() -> visibleSecondaryLines() == 2, "two secondary lines");
        float density = activity.getResources().getDisplayMetrics().density;
        int inset = 2 * Math.round(4 * density);
        int gap = ReflectionHelpers.getField(caption(), "gap");
        android.text.Layout primary = ReflectionHelpers.getField(caption(), "primary");
        android.text.Layout oneLine = ReflectionHelpers.getField(caption(), "secondaryOne");
        int primaryHeight = primary.getHeight() + caption().getPaddingTop() + caption().getPaddingBottom();
        CaptionUiGeometryFixture.bounds.bottom = inset + primaryHeight + gap + oneLine.getHeight();
        await(() -> visibleSecondaryLines() == 1, "one secondary line");
        CaptionUiGeometryFixture.bounds.bottom--;
        await(() -> visibleSecondaryLines() == 0, "primary line only");
        assertTrue(shows(FRENCH));
        assertTrue(CaptionDiagnostics.history(activity).contains("reason=SPACE_INSUFFICIENT"));
        assertTrue((boolean) ReflectionHelpers.getField(caption(), "bilingualPrimaryFits"));

        CaptionUiGeometryFixture.bounds = new Rect(0, 0, 1264, 750);
        type(WATCH_WHILE_MAXIMIZED);
        await(() -> shows(FRENCH) && visibleSecondaryLines() > 0, "Watch bilingual stack restored");
        assertEquals(requests, sourceRequests.size());
        assertEquals(List.of("fr"), modelRequests);
        var view = caption();
        commit(manager, null, Origin.PREFERRED_TRACK, 1);
        assertEquals(NativeCaptionBridge.USER_OFF, NativeCaptionBridge.ccState());
        assertNull(ReflectionHelpers.getField(view, "plannedPage"));
        assertNull(auxiliaryText());
    }

    private int visibleSecondaryLines() {
        android.text.Layout row = ReflectionHelpers.getField(caption(), "secondary");
        return row == null ? 0 : row.getLineCount();
    }

    @Test
    public void pausedBilingualEditorUpdatesGeometryAndUsesTheAppLocale() {
        enableOfficialMirror();
        install(true);
        regular(FIRST);
        VideoState.current = VideoState.PAUSED;
        var locale = java.util.Locale.ENGLISH;
        app.morphe.extension.shared.requests.Requester.appLocale = locale;
        try {
            var configuration = new android.content.res.Configuration(activity.getResources().getConfiguration());
            configuration.setLocale(java.util.Locale.FRANCE);
            var frenchConfiguration = activity.createConfigurationContext(configuration);
            assertSame(locale, CaptionSecondLine.appLocale(frenchConfiguration));
            setSecondary("default", true);
            Track asr = asr(FIRST, "en");
            CaptionTracks.register(FIRST, List.of(new app.yydarlinker.aicaptions.SourceSelection(
                    FIRST, "a.en", "en", asr.url,
                    app.yydarlinker.aicaptions.SourceSelection.Kind.ASR, true, 0, "")), false);
            commit(new Manager(FIRST), new Track("fr", "tfr.a.en", asr.url + "&tlang=fr"),
                    Origin.PREFERRED_TRACK, 2);
            awaitCaption(FRENCH);
            await(() -> auxiliaryText() != null, "app-language bilingual row");
            float priorY = anchor().getY();
            int priorWidth = anchor().getWidth();
            var preferences = activity.getSharedPreferences("morphe_prefs", 0);
            preferences.edit().putInt("morphe_bilingual_caption_scale", 130)
                    .putInt("morphe_bilingual_caption_width", 62)
                    .putInt("morphe_bilingual_caption_width_mode", 0)
                    .putInt("morphe_bilingual_caption_position", 100)
                    .putString("morphe_bilingual_caption_style_profile", "1,2,2,8,-1,-1,-1,-1,2,0")
                    .commit();
            await(() -> anchor().getY() < priorY && anchor().getWidth() < priorWidth,
                    "paused bilingual geometry");
            android.text.Layout shaped = ReflectionHelpers.getField(caption(), "primary");
            assertSame(caption().getLayout(), shaped);
            assertEquals(CaptionOverlay.budget().preferredPx * 1.3f,
                    shaped.getPaint().getTextSize(), .01f);
            assertTrue(shows(FRENCH));
            assertEquals(List.of("fr"), modelRequests);
        } finally {
            app.morphe.extension.shared.requests.Requester.appLocale = null;
        }
    }

    private String auxiliaryText() {
        if (caption() == null || !(boolean) ReflectionHelpers.getField(caption(), "bilingualVisible")) return null;
        return ReflectionHelpers.getField(caption(), "shapedText");
    }

    @Test
    public void authoredReplayAcceptsOnlyTheCommittedPrimaryCredentials() throws Exception {
        holdFirstSource = rejectUnsignedSource = true;
        install(true);
        regular(FIRST);
        NativeWindow window = new NativeWindow();
        Manager manager = new Manager(FIRST);
        String url = url(FIRST, "zh-Hant") + "&id=primary&name=authored";
        Track primary = new Track("zh-Hant", ".zh-Hant", url);
        Track carrier = source(FIRST, "en");
        commit(manager, primary, Origin.PREFERRED_TRACK, 1);
        await(() -> sourceStarted.getCount() == 0, "sourceStarted");
        long revision = NativeCaptionBridge.selection().revision;
        window.assertRestored(Color.BLUE);
        int writes = window.alphaWrites;

        commit(manager, new Track(primary.language, primary.id, url + "&sig=replay&fmt=srv3"), Origin.DEFAULT, 2);
        assertEquals(revision, NativeCaptionBridge.selection().revision);
        for (String secondary : List.of(carrier.url, url(FIRST, "zh-Hant") + "&id=secondary&name=authored",
                url + "&tlang=en", url + "&kind=asr", url + "&name=duplicate", url.replace(FIRST, SECOND))) {
            assertFalse(CaptionSession.matchesRequest(secondary));
            AiCaptionHook.onTimedTextRequest(null, secondary + "&pot=secondary");
        }
        AiCaptionHook.onTimedTextRequest(null, url + "&sig=replay&fmt=json3");
        String signed = url + "&sig=native&pot=primary&fmt=json3";
        AiCaptionHook.onTimedTextRequest(null, signed);
        releaseSource.countDown();
        awaitCaption(ORIGINAL);
        assertEquals(List.of(url, signed), sourceRequests);
        AiCaptionHook.onTimedTextRequest(null, signed + "&lsig=duplicate");
        window.assertMasked();
        assertEquals(writes + 1, window.alphaWrites);
        assertTrue(modelRequests.isEmpty());
    }

    @Test
    public void communityReleaseAfterAVideoChangeCannotReviveTheOldNativeSource() {
        install(true);
        regular(FIRST);
        NativeWindow window = new NativeWindow();
        Track primary = source(FIRST, "zh-Hant");
        commit(new Manager(FIRST), primary, Origin.PREFERRED_TRACK, 1);
        awaitCaption(ORIGINAL);
        NativeCaptionBridge.onCommunityCaptionOwnership(true);
        try {
            window.assertRestored(Color.BLUE);
            regular(SECOND);
            AiCaptionHook.onTimedTextRequest(null, primary.url + "&pot=old");
            assertFalse(shows(ORIGINAL));
        } finally {
            NativeCaptionBridge.onCommunityCaptionOwnership(false);
        }
        frames();
        assertFalse(shows(ORIGINAL));
        window.assertRestored(Color.BLUE);
        assertEquals(List.of(primary.url), sourceRequests);
        commit(new Manager(SECOND), source(SECOND, "en"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(ORIGINAL);
        window.assertMasked();
        assertTrue(modelRequests.isEmpty());
    }

    @Test
    public void retryableSourceFailureLeavesNativeVisibleUntilCuesArrive() {
        holdFirstSource = retryFirstSource = true;
        install(true);
        regular(FIRST);
        NativeWindow window = new NativeWindow();
        commit(new Manager(FIRST), source(FIRST, "zh-Hant"), Origin.PREFERRED_TRACK, 1);
        await(() -> sourceStarted.getCount() == 0, "source pending");
        window.assertRestored(Color.BLUE);
        releaseSource.countDown();
        awaitCaption(ORIGINAL);
        window.assertMasked();
        assertEquals(2, sourceRequests.size());
        assertTrue(modelRequests.isEmpty());
    }

    @Test
    public void zeroAlphaAndExternalTransitionsSurviveRepeatedMaskRelease() {
        install(true);
        regular(FIRST);
        NativeWindow window = new NativeWindow();
        window.setTransitionAlpha(0f);
        int writes = window.alphaWrites;
        NativeCaptionBridge.setOverlayOwnsDraw(true);
        NativeCaptionBridge.setOverlayOwnsDraw(false);
        NativeCaptionBridge.setOverlayOwnsDraw(false);
        assertEquals(writes, window.alphaWrites);
        assertEquals(0f, window.getTransitionAlpha(), 0f);

        window.setTransitionAlpha(.4f);
        NativeCaptionBridge.setOverlayOwnsDraw(true);
        assertEquals(0f, window.getTransitionAlpha(), 0f);
        window.setTransitionAlpha(.25f);
        NativeCaptionBridge.setOverlayOwnsDraw(false);
        NativeCaptionBridge.setOverlayOwnsDraw(false);
        assertEquals(.25f, window.getTransitionAlpha(), 0f);
    }

    @Test
    public void terminalSourceFailureAndOffRestoreTheLatestNativeAndDualFrame() {
        rejectSource = true;
        install(true);
        regular(FIRST);
        NativeWindow window = new NativeWindow();
        Manager manager = new Manager(FIRST);
        Track primary = source(FIRST, "zh-Hant");
        commit(manager, primary, Origin.PREFERRED_TRACK, 1);
        window.dual.setBackgroundColor(Color.GREEN);
        await(() -> terminalSession(), "terminal source fallback");
        window.assertRestored(Color.GREEN);
        assertFalse(shows(ORIGINAL));

        rejectSource = false;
        AiCaptionHook.onTimedTextRequest(null, primary.url + "&pot=refreshed");
        awaitCaption(ORIGINAL);
        window.assertMasked();
        Track off = new Track("DISABLE_CAPTIONS_OPTION", "", "");
        commit(manager, off, Origin.PREFERRED_TRACK, 1);
        window.assertRestored(Color.GREEN);
        assertFalse(shows(ORIGINAL));
        commit(manager, primary, Origin.PREFERRED_TRACK, 1);
        awaitCaption(ORIGINAL);
        commit(manager, null, Origin.DEFAULT, 2);
        window.assertRestored(Color.GREEN);
        assertFalse(shows(ORIGINAL));
        assertTrue(modelRequests.isEmpty());
    }

    @Test
    public void oneSourceDrawFaultRetriesWithoutUnmaskingAndRepeatedFaultsRestoreNativeDraw() {
        twoCues = true;
        install(true);
        regular(FIRST);
        NativeWindow window = new NativeWindow();
        commit(new Manager(FIRST), source(FIRST, "zh-Hant"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(ORIGINAL);
        int writes = window.alphaWrites;
        try {
            CaptionUiGeometryFixture.renderFaults = 1;
            time(6500);
            awaitCaption(NEXT_CUE);
            window.assertMasked();
            assertEquals(writes, window.alphaWrites);

            CaptionUiGeometryFixture.renderFaults = 10;
            time(0);
            await(() -> !NativeCaptionBridge.suppressNativeDraw(), "terminal draw fallback");
            window.assertRestored(Color.BLUE);
            assertFalse(shows(ORIGINAL));
            assertTrue(CaptionUiGeometryFixture.renderFaults <= 8);
        } finally {
            CaptionUiGeometryFixture.renderFaults = 0;
        }
        assertTrue(modelRequests.isEmpty());
    }

    @Test
    public void aFatalModelFailureRestoresTheCurrentNativeAndDualFrame() throws Exception {
        holdFirstModel = rejectModel = true;
        install(true);
        regular(FIRST);
        NativeWindow window = new NativeWindow();
        commit(new Manager(FIRST), translated(FIRST, "fr"), Origin.PREFERRED_TRACK, 1);
        await(() -> modelStarted.getCount() == 0, "modelStarted");
        window.assertRestored(Color.BLUE);
        window.dual.setBackgroundColor(Color.GREEN);
        releaseModel.countDown();
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(4);
        while (!terminalSession() && System.nanoTime() < deadline) {
            idle(30);
            Thread.sleep(10);
        }
        assertTrue(terminalSession());
        window.assertRestored(Color.GREEN);
        assertFalse(CaptionActions.isVisibleActive());
    }

    private static boolean terminalSession() {
        Object session = ReflectionHelpers.getStaticField(RebuildController.class, "active");
        return session != null && ReflectionHelpers.<Boolean>getField(session, "terminal");
    }

    private final class NativeWindow extends FrameLayout {
        private static final int SIZE = 64;
        final View dual = new View(activity);
        private final FrameLayout parent = new FrameLayout(activity);
        int alphaWrites;

        NativeWindow() {
            super(activity);
            setWillNotDraw(true);
            // A bitmap-backed layer records the fast-path children and overlay together,
            // just as the window's hardware display list does on the device.
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            setTransitionAlpha(.75f);
            View primary = new View(activity);
            primary.setBackgroundColor(Color.RED);
            addView(primary, new FrameLayout.LayoutParams(SIZE, SIZE / 2));
            ((ViewGroup) activity.findViewById(android.R.id.content)).addView(
                    parent, new FrameLayout.LayoutParams(SIZE, SIZE));
            parent.addView(this, new FrameLayout.LayoutParams(SIZE, SIZE));
            frames();
            dual.setBackgroundColor(Color.BLUE);
            dual.layout(0, SIZE / 2, SIZE, SIZE);
            getOverlay().add(dual);
            NativeCaptionBridge.onNativeRendererAttached(this);
        }

        @Override public void setTransitionAlpha(float value) {
            super.setTransitionAlpha(value);
            alphaWrites++;
        }

        @Override public void draw(Canvas canvas) {
            if (!NativeCaptionBridge.suppressNativeDraw()) super.draw(canvas);
        }

        void assertMasked() { assertFrame(true, Color.TRANSPARENT); }

        void assertRestored(int dualColor) { assertFrame(false, dualColor); }

        private void assertFrame(boolean masked, int dualColor) {
            assertEquals(masked, NativeCaptionBridge.suppressNativeDraw());
            assertEquals(masked ? 0f : .75f, getTransitionAlpha(), 0f);
            assertEquals(1f, getAlpha(), 0f);
            assertEquals(View.VISIBLE, getVisibility());
            assertEquals(SIZE, getMeasuredHeight());
            Bitmap bitmap = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888);
            try {
                // Paint through the parent so WILL_NOT_DRAW can bypass the draw override.
                parent.draw(new Canvas(bitmap));
                int top = bitmap.getPixel(10, 10), bottom = bitmap.getPixel(10, 48);
                assertEquals(masked ? 0 : Color.RED & 0xffffff, top & 0xffffff);
                assertEquals(dualColor & 0xffffff, bottom & 0xffffff);
                assertEquals(masked ? 0 : 191, Color.alpha(top), 1);
                assertEquals(masked ? 0 : 191, Color.alpha(bottom), 1);
            } finally {
                bitmap.recycle();
            }
        }
    }

    @Test
    public void flyoutSwitchUpdatesTheNativeMenuAndReusesCcPermission() {
        install(true);
        regular(FIRST);
        commitAuthoredTarget(new Manager(FIRST), source(FIRST, "en"), Origin.PREFERRED_TRACK, 2);
        awaitCaption(ORIGINAL);
        Menus.top = true;
        Object panel = new Object();
        assertEquals(4, CaptionQuickToggle.onMenu(panel, 3));
        String on = Menus.label;
        Menus.click.onClick(new View(activity));
        assertEquals(1, Menus.closed);
        assertFalse(AiCaptionConfig.enabled(activity));
        assertEquals(4, CaptionQuickToggle.onMenu(panel, 3));
        assertNotEquals(on, Menus.label);
        Menus.click.onClick(new View(activity));
        awaitCaption(ORIGINAL);
        assertEquals(2, Menus.closed);
        assertTrue(NativeCaptionBridge.suppressNativeDraw());
        assertTrue(modelRequests.isEmpty());
    }

    @Test
    public void shortsMenuIgnoresCaptionSubmenusAndConsumesItsTopLevelSignalOnce() {
        install(false);
        shorts(true, true);
        video(FIRST);
        Object panel = new Object();
        byte[] icon = "yt_outline_closed_caption".getBytes(StandardCharsets.US_ASCII);
        CaptionQuickToggle.observeMenuPath("overflow_menu_item.e/captions_sheet", icon);
        assertEquals(3, CaptionQuickToggle.onMenu(panel, 3));
        CaptionQuickToggle.observeMenuPath("overflow_menu_item.e", icon);
        assertEquals(4, CaptionQuickToggle.onMenu(panel, 3));
        assertEquals(3, CaptionQuickToggle.onMenu(panel, 3));
        AiCaptionConfig.saveShortsFlyoutMenuEnabled(activity, false);
        CaptionQuickToggle.observeMenuPath("overflow_menu_item.e", icon);
        assertEquals(3, CaptionQuickToggle.onMenu(panel, 3));
    }

    @Test
    public void savedModeIsReadButOldLanguagePreferencesNeverSelectATrack() {
        activity.getSharedPreferences("deepseek_caption_session", 0).edit()
                .putBoolean("ai_enabled", true).putLong("revision", 42)
                .putString("target_language", "es").putBoolean("translate_target", true).apply();
        install(true);
        regular(FIRST);
        buttonState(captionButton("Turn off captions"), "Turn off captions");
        time(0);
        assertTrue(modelRequests.isEmpty());
        assertFalse(CaptionActions.isVisibleActive());
        commit(new Manager(FIRST), translated(FIRST, "fr"), Origin.DEFAULT, 2);
        awaitCaption(FRENCH);
        assertEquals(Collections.singletonList("fr"), modelRequests);
        assertEquals(42L, activity.getSharedPreferences("ai_caption_session", 0)
                .getLong("revision", 0L));
        assertEquals("es", activity.getSharedPreferences("deepseek_caption_session", 0)
                .getString("target_language", ""));
    }

    @Test
    public void theNativePlayerCanExitAndReenterPipWithoutDroppingItsTrack() {
        install(true);
        regular(FIRST);
        NativeWindow window = new NativeWindow();
        commit(new Manager(FIRST), source(FIRST, "en"), Origin.PREFERRED_TRACK, 1);
        awaitCaption(ORIGINAL);
        long epoch = ownerEpoch();
        int writes = window.alphaWrites;
        for (var surface : List.of(WATCH_WHILE_FULLSCREEN, WATCH_WHILE_MAXIMIZED)) {
            type(HIDDEN);
            frames();
            assertFalse(shows(ORIGINAL));
            window.assertMasked();
            type(WATCH_WHILE_SLIDING_MAXIMIZED_FULLSCREEN);
            frames();
            window.assertMasked();
            type(surface);
            awaitCaption(ORIGINAL);
            window.assertMasked();
        }
        assertEquals(writes, window.alphaWrites);

        type(WATCH_WHILE_PICTURE_IN_PICTURE);
        frames();
        assertFalse(shows(ORIGINAL));
        window.assertRestored(Color.BLUE);
        type(WATCH_WHILE_FULLSCREEN);
        window.assertMasked();
        awaitCaption(ORIGINAL);
        assertEquals(epoch, ownerEpoch());
        assertEquals(1, sourceRequests.size());
        assertTrue(modelRequests.isEmpty());
    }
}

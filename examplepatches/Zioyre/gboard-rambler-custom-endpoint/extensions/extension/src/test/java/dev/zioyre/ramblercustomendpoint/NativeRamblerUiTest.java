package dev.zioyre.ramblercustomendpoint;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.Context;
import android.os.Looper;
import android.view.inputmethod.EditorInfo;

import dev.zioyre.ramblercustomendpoint.audio.PcmSource;
import dev.zioyre.ramblercustomendpoint.bridge.RamblerEnhancementsBridge;
import dev.zioyre.ramblercustomendpoint.session.DictationSession;
import dev.zioyre.ramblercustomendpoint.session.SessionController;
import dev.zioyre.ramblercustomendpoint.testing.FakeGboard;
import dev.zioyre.ramblercustomendpoint.testing.FakeGboard.RamblerState;
import dev.zioyre.ramblercustomendpoint.testing.FakePcmSource;
import dev.zioyre.ramblercustomendpoint.testing.MockGateway;
import dev.zioyre.ramblercustomendpoint.ui.NativeFeedback;
import dev.zioyre.ramblercustomendpoint.ui.NativeRamblerUi;
import dev.zioyre.ramblercustomendpoint.ws.WebSocketClient;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;

/**
 * Custom-endpoint dictations drive Gboard's native Rambler UI ({@code fkj.x(fkw)} /
 * {@code fkj.w(I)}) with the real 18.5.4 member names, the native header's Stop / Close buttons
 * reach our session (never Google's), and the status pill is used only as a fallback.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, manifest = Config.NONE)
public class NativeRamblerUiTest {
    private Application app;
    private final AtomicInteger micsOpened = new AtomicInteger();
    private final List<String> toasts = new CopyOnWriteArrayList<>();

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        CustomEndpointRuntime.resetForTesting();
        RamblerEnhancementsBridge.setClassLoaderForTesting(null);
        CustomEndpointRuntime.setEnvironmentForTesting(new CustomEndpointRuntime.Environment() {
            @Override
            public PcmSource newPcmSource() {
                micsOpened.incrementAndGet();
                return new FakePcmSource(40, 0, true, 10);
            }

            @Override
            public Executor callbackExecutor() {
                return Runnable::run;
            }

            @Override
            public boolean hasRecordAudioPermission(Context context) {
                return true;
            }
        });
        CustomEndpointRuntime.setToasterForTesting(toasts::add);
        CustomEndpointRuntime.setRetryDelaysForTesting(new long[] {50, 50, 50});
    }

    @After
    public void tearDown() {
        WebSocketClient.setIoObserverForTesting(null);
        CustomEndpointRuntime.resetForTesting();
        CustomEndpointRuntime.setEnvironmentForTesting(null);
        CustomEndpointSettings.prefs(app).edit().clear().commit();
    }

    private void enable(String url) {
        enable(url, false);
    }

    private void enable(String url, boolean fallbackToGoogle) {
        CustomEndpointSettings.Snapshot d = CustomEndpointSettings.Snapshot.defaults();
        CustomEndpointSettings.write(app, new CustomEndpointSettings.Snapshot(true, url, "", d.mode,
                d.language, true, true, 0, "", true, false, true, false, true, true, fallbackToGoogle));
    }

    private static void await(String what, BooleanSupplier cond) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 8000;
        while (!cond.getAsBoolean() && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
        assertTrue("timed out waiting for " + what, cond.getAsBoolean());
    }

    private static List<RamblerState> collapsed(List<RamblerState> history) {
        List<RamblerState> out = new ArrayList<>();
        for (RamblerState s : history) {
            if (out.isEmpty() || out.get(out.size() - 1) != s) {
                out.add(s);
            }
        }
        return out;
    }

    private static EditorInfo field() {
        EditorInfo info = new EditorInfo();
        info.packageName = "com.example.chat";
        info.fieldId = 3;
        info.inputType = android.text.InputType.TYPE_CLASS_TEXT;
        return info;
    }

    @Test
    public void bindUsesTheReal18_5_4NamesThroughTheFljSubclass() {
        FakeGboard.NativeAgentic ext = new FakeGboard.NativeAgentic(app, null);
        NativeRamblerUi ui = NativeRamblerUi.bind(ext);
        assertNotNull(ui);
        assertSame(ext.c, ui.manager());
        assertEquals("IDLING", ui.state());
        assertTrue(ui.setState(NativeRamblerUi.LISTENING));
        assertEquals(RamblerState.LISTENING, ext.c.state);
        assertTrue(ui.setLevel(250));
        assertEquals("level clamped to 0..100", Arrays.asList(100), ext.c.levels);
    }

    @Test
    public void bindFailsSoftWhenBindingsAreMissing() {
        // 1) A UI manager without the setter (unrecognized build) → no native UI.
        assertNull(NativeRamblerUi.bind(new FakeGboard.Agentic(app, null)));
        assertNull(NativeRamblerUi.bind(null));
        assertNull(NativeRamblerUi.bind(new Object()));
        // 2) The patch could not resolve the setter → empty binding → no native UI.
        String saved = CustomEndpointConfig.UI_MANAGER_SET_STATE_METHOD;
        try {
            CustomEndpointConfig.UI_MANAGER_SET_STATE_METHOD = "";
            assertNull(NativeRamblerUi.bind(new FakeGboard.NativeAgentic(app, null)));
        } finally {
            CustomEndpointConfig.UI_MANAGER_SET_STATE_METHOD = saved;
        }
    }

    @Test
    public void fullSessionDrivesNativeHeaderStopButtonStopsAndTextIsCommittedOnce() throws Exception {
        try (MockGateway gw = new MockGateway(new MockGateway.Behavior())) {
            enable(gw.wsUrl());
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("Hello", "");
            FakeGboard.NativeAgentic ext = new FakeGboard.NativeAgentic(app, pcn);
            CustomEndpointRuntime.onActivate(ext, field());

            assertTrue(ext.C()); // Rambler mic key
            // The header is up synchronously (before the trigger returns).
            assertEquals(RamblerState.WAITING, ext.c.history.get(0));
            assertTrue(ext.c.state == RamblerState.WAITING || ext.c.state == RamblerState.LISTENING);
            DictationSession session = CustomEndpointRuntime.activeSessionForTesting();
            SessionController controller = CustomEndpointRuntime.activeControllerForTesting();
            assertNotNull(session);
            assertTrue(controller.feedback().isNative());

            await("LISTENING", () -> ext.c.history.contains(RamblerState.LISTENING));
            await("speech levels", () -> !ext.c.levels.isEmpty());
            for (int level : ext.c.levels) {
                assertTrue(level >= 0 && level <= 100);
            }
            await("a streaming partial", () -> !controller.lastPreview().isEmpty());

            assertTrue(ext.C()); // native header Stop (push_to_ramble → fhr(…,0) → C())
            await("session end", () -> CustomEndpointRuntime.activeSessionForTesting() == null);

            assertEquals(DictationSession.State.FINISHED, session.state());
            assertEquals(Arrays.asList(RamblerState.WAITING, RamblerState.LISTENING,
                    RamblerState.PROCESSING, RamblerState.IDLING), collapsed(ext.c.history));
            assertEquals(RamblerState.IDLING, ext.c.state);
            assertEquals("Google's Rambler trigger never ran", 0, ext.stockTriggers.get());
            assertEquals(0, ext.stockAborts.get());
            assertNull("pill fallback never created",
                    ((NativeFeedback) controller.feedback()).fallbackForTesting());
            // v1.0.2 single atomic commit: no composing text, one final commit.
            assertTrue(pcn.composingHistory.isEmpty());
            assertEquals("Hello I was thinking we should ship it tomorrow", pcn.fullText());
            assertTrue(toasts.isEmpty());
        }
    }

    @Test
    public void spacebarHoldReleaseReadsNativeStateAndStopsTheCustomSession() throws Exception {
        try (MockGateway gw = new MockGateway(new MockGateway.Behavior())) {
            enable(gw.wsUrl());
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("", "");
            FakeGboard.NativeAgentic ext = new FakeGboard.NativeAgentic(app, pcn);
            // RamblerSpacebarTrigger: stateBefore = fkj.h(), then fhv.C().
            assertEquals("IDLING", ext.c.h().name());
            assertTrue(ext.C());
            DictationSession session = CustomEndpointRuntime.activeSessionForTesting();
            // On thumb release RE stops only if fkj.h() is LISTENING or WAITING.
            String afterPress = ext.c.h().name();
            assertTrue(afterPress, "LISTENING".equals(afterPress) || "WAITING".equals(afterPress));
            await("LISTENING", () -> ext.c.h() == RamblerState.LISTENING);
            assertTrue(ext.C()); // release-to-stop
            await("session end", () -> CustomEndpointRuntime.activeSessionForTesting() == null);
            assertEquals(DictationSession.State.FINISHED, session.state());
            assertEquals("RE test pipeline strips the period, single commit",
                    "I was thinking we should ship it tomorrow", pcn.fullText());
            assertEquals(0, ext.stockTriggers.get());
        }
    }

    @Test
    public void headerCloseCancelsTheCustomSessionAndSkipsGooglesAbortPath() throws Exception {
        try (MockGateway gw = new MockGateway(new MockGateway.Behavior())) {
            enable(gw.wsUrl());
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("", "");
            FakeGboard.NativeAgentic ext = new FakeGboard.NativeAgentic(app, pcn);
            assertTrue(ext.C());
            DictationSession session = CustomEndpointRuntime.activeSessionForTesting();
            await("LISTENING", () -> ext.c.state == RamblerState.LISTENING);

            ext.x(); // native header Close (ramble_close → fhr(…,2) → abortVoiceSession)
            assertEquals(DictationSession.State.CANCELLED, session.state());
            assertEquals(0, ext.stockAborts.get());
            assertEquals(RamblerState.IDLING, ext.c.state);
            assertEquals("", pcn.fullText());
            await("cancel frame", () -> gw.events.contains("cancel"));
            assertNull(CustomEndpointRuntime.activeSessionForTesting());
            assertEquals(0, ext.stockTriggers.get());

            // With no custom session the Close button is stock Rambler's.
            ext.x();
            assertEquals(1, ext.stockAborts.get());
        }
    }

    @Test
    public void stopAndCloseNeverWriteToTheSocketOnTheMainThread() throws Exception {
        assertTrue("Robolectric runs tests on the main looper thread",
                Looper.getMainLooper().isCurrentThread());
        List<Boolean> writesOnMain = new CopyOnWriteArrayList<>();
        WebSocketClient.setIoObserverForTesting(
                op -> writesOnMain.add(Looper.getMainLooper().isCurrentThread()));
        try (MockGateway gw = new MockGateway(new MockGateway.Behavior())) {
            enable(gw.wsUrl());
            FakeGboard.NativeAgentic ext = new FakeGboard.NativeAgentic(app, new FakeGboard.Pcn("", ""));
            // Stop from the main thread.
            assertTrue(ext.C());
            await("LISTENING", () -> ext.c.state == RamblerState.LISTENING);
            assertTrue(ext.C());
            await("session end", () -> CustomEndpointRuntime.activeSessionForTesting() == null);
            // Close from the main thread.
            assertTrue(ext.C());
            await("LISTENING", () -> CustomEndpointRuntime.activeSessionForTesting() != null
                    && CustomEndpointRuntime.activeSessionForTesting().state()
                    == DictationSession.State.LISTENING);
            ext.x();
            await("cancel frame", () -> gw.events.contains("cancel"));
            Thread.sleep(100);
        }
        assertFalse("socket writes happened", writesOnMain.isEmpty());
        assertFalse("no socket write may run on the main thread", writesOnMain.contains(Boolean.TRUE));
    }

    @Test
    public void nativeFailureFromTheStartUsesOnlyThePill() throws Exception {
        try (MockGateway gw = new MockGateway(new MockGateway.Behavior())) {
            enable(gw.wsUrl());
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("", "");
            FakeGboard.NativeAgentic ext = new FakeGboard.NativeAgentic(app, pcn);
            ext.c.failOnSet = new IllegalStateException("fkj changed");
            assertTrue(ext.C());
            SessionController controller = CustomEndpointRuntime.activeControllerForTesting();
            assertFalse(controller.feedback().isNative());
            assertNotNull(((NativeFeedback) controller.feedback()).fallbackForTesting());
            await("listening", () -> CustomEndpointRuntime.activeSessionForTesting().state()
                    == DictationSession.State.LISTENING);
            assertTrue(ext.C());
            await("session end", () -> CustomEndpointRuntime.activeSessionForTesting() == null);
            assertTrue("native UI never shown", ext.c.history.isEmpty());
            assertTrue("no native levels", ext.c.levels.isEmpty());
            assertEquals("RE test pipeline strips the period, single commit",
                    "I was thinking we should ship it tomorrow", pcn.fullText());
            assertEquals(0, ext.stockTriggers.get());
        }
    }

    @Test
    public void nativeFailureMidSessionHidesTheHeaderBeforeSwitchingToThePill() throws Exception {
        try (MockGateway gw = new MockGateway(new MockGateway.Behavior())) {
            enable(gw.wsUrl());
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("", "");
            FakeGboard.NativeAgentic ext = new FakeGboard.NativeAgentic(app, pcn);
            ext.c.failOnState = RamblerState.PROCESSING;
            ext.c.failOnSet = new IllegalStateException("PROCESSING broke");
            assertTrue(ext.C());
            SessionController controller = CustomEndpointRuntime.activeControllerForTesting();
            await("LISTENING", () -> ext.c.state == RamblerState.LISTENING);
            assertTrue(controller.feedback().isNative());
            assertTrue(ext.C());
            await("session end", () -> CustomEndpointRuntime.activeSessionForTesting() == null);
            assertFalse(controller.feedback().isNative());
            // Header went back to IDLING before the pill took over; never both at once.
            assertEquals(Arrays.asList(RamblerState.WAITING, RamblerState.LISTENING, RamblerState.IDLING),
                    collapsed(ext.c.history));
            assertEquals("RE test pipeline strips the period, single commit",
                    "I was thinking we should ship it tomorrow", pcn.fullText());
        }
    }

    @Test
    public void serverErrorReturnsHeaderToIdleAndShowsAToastInsteadOfGooglesRetry() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.errorAfterFrames = 2;
        b.errorRetryable = false;
        try (MockGateway gw = new MockGateway(b)) {
            enable(gw.wsUrl());
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("", "");
            FakeGboard.NativeAgentic ext = new FakeGboard.NativeAgentic(app, pcn);
            assertTrue(ext.C());
            await("session end", () -> CustomEndpointRuntime.activeSessionForTesting() == null);
            assertEquals(RamblerState.IDLING, ext.c.state);
            assertFalse("native ERROR state (Google Retry button) is never used",
                    ext.c.history.contains(RamblerState.ERROR));
            assertEquals(1, toasts.size());
            assertTrue(toasts.get(0), toasts.get(0).contains("STT backend crashed"));
            assertTrue("last error recorded in settings",
                    CustomEndpointSettings.readLastError(app).contains("STT backend crashed"));
            assertEquals("", pcn.fullText());
        }
    }

    @Test
    public void inKeyboardErrorBannerShowsOnFailureHidesOnRetryAndClearsLastErrorOnSuccess()
            throws Exception {
        List<String> bannerErrors = new CopyOnWriteArrayList<>();
        AtomicInteger hides = new AtomicInteger();
        CustomEndpointRuntime.setBannerForTesting(new NativeFeedback.ErrorBanner() {
            @Override
            public boolean showError(String text) {
                bannerErrors.add(text);
                return true;
            }

            @Override
            public boolean showNotice(String text) {
                return true;
            }

            @Override
            public void hide() {
                hides.incrementAndGet();
            }
        });
        // 1) Server error -> native header returns to IDLING, red banner shows, no duplicate toast.
        MockGateway.Behavior failBehavior = new MockGateway.Behavior();
        failBehavior.errorAfterFrames = 2;
        failBehavior.errorRetryable = false;
        try (MockGateway gw = new MockGateway(failBehavior)) {
            enable(gw.wsUrl());
            FakeGboard.NativeAgentic ext = new FakeGboard.NativeAgentic(app, new FakeGboard.Pcn("", ""));
            assertTrue(ext.C());
            await("failed session end", () -> CustomEndpointRuntime.activeSessionForTesting() == null);
            assertEquals(RamblerState.IDLING, ext.c.state);
            assertEquals(1, bannerErrors.size());
            assertTrue(bannerErrors.get(0).contains("STT backend crashed"));
            assertTrue("no duplicate toast when in-keyboard banner succeeded", toasts.isEmpty());
            assertTrue(CustomEndpointSettings.readLastError(app).contains("STT backend crashed"));
        }

        // 2) Next tap hides the old banner immediately, and a successful commit clears lastError.
        int hidesBefore = hides.get();
        try (MockGateway gw = new MockGateway(new MockGateway.Behavior())) {
            enable(gw.wsUrl());
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("", "");
            FakeGboard.NativeAgentic ext = new FakeGboard.NativeAgentic(app, pcn);
            assertTrue(ext.C());
            assertTrue("new session hides any lingering error banner", hides.get() > hidesBefore);
            await("LISTENING", () -> ext.c.state == RamblerState.LISTENING);
            assertTrue(ext.C());
            await("success session end", () -> CustomEndpointRuntime.activeSessionForTesting() == null);
            assertEquals("", CustomEndpointSettings.readLastError(app));
        }
    }

    @Test
    public void connectionErrorDescriptionsAreHumanReadable() {
        EndpointUrl ep = EndpointUrl.parse("ws://100.72.218.40:8765/v1/rambler/stream");
        String refused = DictationSession.describeConnectionError(ep,
                new java.net.ConnectException("failed to connect to /100.72.218.40 (port 8765): ECONNREFUSED"));
        assertTrue(refused, refused.contains("Gateway offline") && refused.contains("100.72.218.40:8765"));

        String timeout = DictationSession.describeConnectionError(ep,
                new java.net.SocketTimeoutException("connect timed out"));
        assertTrue(timeout, timeout.contains("timed out") && timeout.contains("Tailscale"));

        String dns = DictationSession.describeConnectionError(ep,
                new java.net.UnknownHostException("gw.local"));
        assertTrue(dns, dns.contains("Cannot resolve host"));

        String route = DictationSession.describeConnectionError(ep,
                new java.net.NoRouteToHostException("ENETUNREACH"));
        assertTrue(route, route.contains("Network unreachable"));
    }

    @Test
    public void optInGoogleFallbackHandsOffCleanlyWhenGatewayFailsAndLetsGoogleOwnStop()
            throws Exception {
        List<String> bannerErrors = new CopyOnWriteArrayList<>();
        CustomEndpointRuntime.setBannerForTesting(new NativeFeedback.ErrorBanner() {
            @Override
            public boolean showError(String text) {
                bannerErrors.add(text);
                return true;
            }

            @Override
            public boolean showNotice(String text) {
                return true;
            }

            @Override
            public void hide() {
            }
        });
        // Bind a closed local port so TCP connect immediately gets ECONNREFUSED.
        int closedPort;
        try (java.net.ServerSocket ss = new java.net.ServerSocket(0)) {
            closedPort = ss.getLocalPort();
        }
        enable("ws://127.0.0.1:" + closedPort + "/v1/rambler/stream", true);
        FakeGboard.NativeAgentic ext = new FakeGboard.NativeAgentic(app, new FakeGboard.Pcn("", ""));

        assertTrue(ext.C());
        await("fallback triggered stock Google Rambler", () -> ext.stockTriggers.get() == 1);
        await("custom session cleared", () -> CustomEndpointRuntime.activeSessionForTesting() == null);

        // Header returned to IDLING before stock trigger ran, and no red error banner covered it.
        assertEquals(RamblerState.IDLING, ext.c.state);
        assertFalse("our leftover flag cleared before Google starts",
                NativeRamblerUi.isOurLeftover(ext));
        assertTrue("red error banner must not cover Google Rambler header", bannerErrors.isEmpty());
        assertTrue("fallback reason logged in Settings",
                CustomEndpointSettings.readLastError(app).contains("Fell back to Google Rambler"));

        // While Google Rambler runs (LISTENING), tapping Stop goes straight to Google.
        ext.c.state = RamblerState.LISTENING;
        assertTrue(ext.C());
        assertEquals(2, ext.stockTriggers.get());
        assertNull(CustomEndpointRuntime.activeSessionForTesting());
    }

    @Test
    public void optInGoogleFallbackDoesNotRunOnMicErrorAndOffByDefaultNeverFallsBack()
            throws Exception {
        // 1) Opt-in OFF (default) + gateway offline -> NEVER invokes Google Rambler.
        int closedPort;
        try (java.net.ServerSocket ss = new java.net.ServerSocket(0)) {
            closedPort = ss.getLocalPort();
        }
        enable("ws://127.0.0.1:" + closedPort + "/v1/rambler/stream", false);
        FakeGboard.NativeAgentic extOff = new FakeGboard.NativeAgentic(app, new FakeGboard.Pcn("", ""));
        assertTrue(extOff.C());
        await("failed session end", () -> CustomEndpointRuntime.activeSessionForTesting() == null);
        assertEquals("default privacy: never fall back to Google", 0, extOff.stockTriggers.get());

        // 2) Opt-in ON + invalid URL -> falls through directly to stock Google Rambler.
        enable("not-a-url", true);
        FakeGboard.NativeAgentic extInvalid = new FakeGboard.NativeAgentic(app, new FakeGboard.Pcn("", ""));
        assertTrue(extInvalid.C());
        assertEquals(1, extInvalid.stockTriggers.get());

        // 3) Opt-in ON + broken mic -> does NOT fall back to Google (mic error isn't a gateway issue).
        CustomEndpointRuntime.setEnvironmentForTesting(new CustomEndpointRuntime.Environment() {
            @Override
            public PcmSource newPcmSource() {
                return new PcmSource() {
                    @Override
                    public void start() throws java.io.IOException {
                        throw new java.io.IOException("mic busy");
                    }

                    @Override
                    public int read(byte[] buffer) {
                        return -1;
                    }

                    @Override
                    public void stop() {
                    }
                };
            }

            @Override
            public Executor callbackExecutor() {
                return Runnable::run;
            }

            @Override
            public boolean hasRecordAudioPermission(Context context) {
                return true;
            }
        });
        enable("ws://127.0.0.1:" + closedPort + "/v1/rambler/stream", true);
        FakeGboard.NativeAgentic extMic = new FakeGboard.NativeAgentic(app, new FakeGboard.Pcn("", ""));
        assertTrue(extMic.C());
        await("mic failure session end", () -> CustomEndpointRuntime.activeSessionForTesting() == null);
        assertEquals("mic failure must not trigger Google fallback", 0, extMic.stockTriggers.get());
    }

    @Test
    public void invalidUrlToastsWithoutTouchingTheHeaderOrGoogle() {
        enable("http//nope");
        FakeGboard.NativeAgentic ext = new FakeGboard.NativeAgentic(app, null);
        assertTrue(ext.C());
        assertTrue(ext.c.history.isEmpty());
        assertEquals(1, toasts.size());
        assertEquals(0, ext.stockTriggers.get());
        assertEquals(0, micsOpened.get());
    }

    @Test
    public void ourOwnStaleHeaderIsResetButAGoogleSessionIsLeftToGoogle() throws Exception {
        try (MockGateway gw = new MockGateway(new MockGateway.Behavior())) {
            enable(gw.wsUrl());
            // Google's own session is running (state set by Gboard, not by us) → stock handles it.
            FakeGboard.NativeAgentic google = new FakeGboard.NativeAgentic(app, new FakeGboard.Pcn("", ""));
            google.c.state = RamblerState.LISTENING;
            assertTrue(google.C());
            assertEquals(1, google.stockTriggers.get());
            assertEquals(0, micsOpened.get());

            // We left the header LISTENING (e.g. a crash) with no session → reset + custom session.
            FakeGboard.NativeAgentic ext = new FakeGboard.NativeAgentic(app, new FakeGboard.Pcn("", ""));
            assertTrue(NativeRamblerUi.bind(ext).setState(NativeRamblerUi.LISTENING));
            assertTrue(ext.C());
            assertEquals(0, ext.stockTriggers.get());
            assertEquals(1, micsOpened.get());
            assertNotNull(CustomEndpointRuntime.activeSessionForTesting());
            assertEquals(Arrays.asList(RamblerState.LISTENING, RamblerState.IDLING, RamblerState.WAITING),
                    ext.c.history.subList(0, 3));
            ext.x();
            assertEquals(RamblerState.IDLING, ext.c.state);
        }
    }

    @Test
    public void unrecognizedBuildFallsBackToThePillAndStillCommits() throws Exception {
        CustomEndpointRuntime.setNativeUiDisabledForTesting(true);
        try (MockGateway gw = new MockGateway(new MockGateway.Behavior())) {
            enable(gw.wsUrl());
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("", "");
            FakeGboard.NativeAgentic ext = new FakeGboard.NativeAgentic(app, pcn);
            assertTrue(ext.C());
            SessionController controller = CustomEndpointRuntime.activeControllerForTesting();
            assertFalse(controller.feedback().isNative());
            await("listening", () -> CustomEndpointRuntime.activeSessionForTesting().state()
                    == DictationSession.State.LISTENING);
            assertTrue(ext.C());
            await("session end", () -> CustomEndpointRuntime.activeSessionForTesting() == null);
            assertTrue(ext.c.history.isEmpty());
            assertEquals("RE test pipeline strips the period, single commit",
                    "I was thinking we should ship it tomorrow", pcn.fullText());
        }
    }

    @Test
    public void googleFallbackNeverRunsAfterTheUserDictatedRetriesRecoverInstead() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.dropAfterFrames = 3; // the gateway was ready and audio flowed, then the link dropped
        b.dropOnConnections = 1;
        try (MockGateway gw = new MockGateway(b)) {
            enable(gw.wsUrl(), true);
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("", "");
            FakeGboard.NativeAgentic ext = new FakeGboard.NativeAgentic(app, pcn);
            assertTrue(ext.C());
            DictationSession session = CustomEndpointRuntime.activeSessionForTesting();
            await("reconnected", () -> gw.connections.get() == 2);
            await("LISTENING", () -> ext.c.state == RamblerState.LISTENING);
            assertTrue(ext.C()); // Stop
            await("session end", () -> CustomEndpointRuntime.activeSessionForTesting() == null);
            assertEquals(DictationSession.State.FINISHED, session.state());
            assertEquals("Google Rambler must not start listening to the room", 0,
                    ext.stockTriggers.get());
            assertEquals(1, session.retriesUsed());
            assertEquals("I was thinking we should ship it tomorrow", pcn.fullText());
            assertFalse("header never showed Google's error/retry state",
                    ext.c.history.contains(RamblerState.ERROR));
        }
    }

    @Test
    public void headerStaysProcessingDuringRetriesAndExhaustedRetriesCopyTheBestPartial()
            throws Exception {
        List<String> bannerErrors = new CopyOnWriteArrayList<>();
        List<String> clipboard = new CopyOnWriteArrayList<>();
        CustomEndpointRuntime.setClipboardForTesting(clipboard::add);
        CustomEndpointRuntime.setBannerForTesting(new NativeFeedback.ErrorBanner() {
            @Override
            public boolean showError(String text) {
                bannerErrors.add(text);
                return true;
            }

            @Override
            public boolean showNotice(String text) {
                return true;
            }

            @Override
            public void hide() {
            }
        });
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.partialEveryFrames = 1;
        b.dropOnStopConnections = Integer.MAX_VALUE; // every attempt dies after `stop`
        try (MockGateway gw = new MockGateway(b)) {
            enable(gw.wsUrl());
            CustomEndpointRuntime.setRetryDelaysForTesting(new long[] {30, 30, 30});
            FakeGboard.NativeAgentic ext = new FakeGboard.NativeAgentic(app, new FakeGboard.Pcn("", ""));
            assertTrue(ext.C());
            DictationSession session = CustomEndpointRuntime.activeSessionForTesting();
            await("LISTENING", () -> ext.c.state == RamblerState.LISTENING);
            await("a partial", () -> !session.bestPartialText().isEmpty());
            assertTrue(ext.C()); // Stop
            await("session end", () -> CustomEndpointRuntime.activeSessionForTesting() == null);
            assertEquals(DictationSession.State.FAILED, session.state());
            assertEquals(3, session.retriesUsed());
            List<RamblerState> c = collapsed(ext.c.history);
            assertEquals("PROCESSING throughout the retries, then IDLING",
                    Arrays.asList(RamblerState.WAITING, RamblerState.LISTENING,
                            RamblerState.PROCESSING, RamblerState.IDLING), c);
            assertEquals(1, clipboard.size());
            assertTrue(clipboard.get(0), clipboard.get(0).startsWith("I was"));
            assertEquals(1, bannerErrors.size());
            assertTrue(bannerErrors.get(0), bannerErrors.get(0).contains("copied to clipboard"));
        }
    }
}

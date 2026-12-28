package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class RamblerLivePreviewRuntimeTest {
    private Context context;
    private FakeOverlay overlay;
    private FakeS3Host s3Host;

    private static final class FakeOverlay implements RamblerLivePreviewRuntime.OverlaySink {
        int listeningCalls = 0;
        final List<String> updates = new ArrayList<String>();
        int processingCalls = 0;
        int hideCalls = 0;
        int pausedCalls = 0;

        @Override
        public void markPaused() {
            pausedCalls++;
        }

        @Override
        public void showListening() {
            listeningCalls++;
        }

        @Override
        public void update(String committed, String partial) {
            updates.add(committed + "|" + partial);
        }

        @Override
        public void markProcessing() {
            processingCalls++;
        }

        @Override
        public void hide() {
            hideCalls++;
        }
    }

    private static final class FakeS3Host implements RamblerLivePreviewRuntime.S3Host {
        final Context ctx;
        boolean jetson = true;
        int openCalls = 0;
        final List<Object> sentPackets = new ArrayList<Object>();
        int finishCalls = 0;
        boolean throwOnSend = false;
        RamblerLivePreviewRuntime.StreamCallback capturedCallback;
        final Object streamToken = new Object();

        FakeS3Host(Context ctx) {
            this.ctx = ctx;
        }

        @Override
        public Context ramblerLivePreviewS3Context() {
            return ctx;
        }

        @Override
        public boolean ramblerLivePreviewIsJetson() {
            return jetson;
        }

        @Override
        public Object ramblerLivePreviewOpenStream(
                int channelCount,
                Object kpp,
                RamblerLivePreviewRuntime.StreamCallback callback) {
            openCalls++;
            capturedCallback = callback;
            return streamToken;
        }

        @Override
        public void ramblerLivePreviewSendAudio(Object stream, Object packet) {
            if (throwOnSend) {
                throw new RuntimeException("simulated preview stream failure");
            }
            sentPackets.add(packet);
        }

        @Override
        public void ramblerLivePreviewFinishStream(Object stream) {
            finishCalls++;
        }

        @Override
        public void ramblerLivePreviewMutateHeader(Object originalMutator, Object builder) {
        }

        @Override
        public String ramblerLivePreviewExtractText(Object spanList) {
            return spanList == null ? null : spanList.toString();
        }
    }

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        RamblerLivePreviewRuntime.resetForTesting();
        RamblerPauseResumeRuntime.resetForTesting();
        overlay = new FakeOverlay();
        RamblerLivePreviewRuntime.setOverlaySinkForTesting(overlay);
        RamblerLivePreviewRuntime.setMainThreadRunnerForTesting(
                new RamblerLivePreviewRuntime.MainThreadRunner() {
                    @Override
                    public boolean isMainThread() {
                        return true;
                    }

                    @Override
                    public void post(Runnable runnable) {
                        runnable.run();
                    }
                });
        s3Host = new FakeS3Host(context);
    }

    @After
    public void tearDown() {
        RamblerPauseResumeRuntime.resetForTesting();
        RamblerLivePreviewRuntime.resetForTesting();
    }

    @Test
    public void disabledByDefaultAndDoesNotOpenParallelStream() {
        assertFalse(RamblerEnhancementsSettings.readLivePreviewEnabled(context));
        RamblerLivePreviewRuntime.onExtensionSessionStart();
        RamblerLivePreviewRuntime.onS3RememberKpp(s3Host, new Object());
        RamblerLivePreviewRuntime.onS3AudioStreamStart(s3Host, 1);
        RamblerLivePreviewRuntime.onS3AudioPacket(s3Host, new Object());
        assertEquals(0, s3Host.openCalls);
        assertEquals(0, s3Host.sentPackets.size());
        assertEquals(0, overlay.updates.size());
    }

    @Test
    public void settingsPersistRoundTrip() {
        assertFalse(RamblerEnhancementsSettings.readLivePreviewEnabled(context));
        assertTrue(RamblerEnhancementsSettings.writeLivePreviewEnabled(context, true));
        assertTrue(RamblerEnhancementsSettings.readLivePreviewEnabled(context));
        assertTrue(RamblerEnhancementsSettings.writeLivePreviewEnabled(context, false));
        assertFalse(RamblerEnhancementsSettings.readLivePreviewEnabled(context));

        assertEquals(
                RamblerEnhancementsSettings.LIVE_PREVIEW_STYLE_PILL,
                RamblerEnhancementsSettings.readLivePreviewStyle(context));
        assertTrue(RamblerEnhancementsSettings.writeLivePreviewStyle(
                context, RamblerEnhancementsSettings.LIVE_PREVIEW_STYLE_DOCKED));
        assertEquals(
                RamblerEnhancementsSettings.LIVE_PREVIEW_STYLE_DOCKED,
                RamblerEnhancementsSettings.readLivePreviewStyle(context));

        assertEquals(
                RamblerEnhancementsSettings.LIVE_PREVIEW_LANG_FAST,
                RamblerEnhancementsSettings.readLivePreviewLanguageMode(context));
        assertFalse(RamblerLivePreviewRuntime.shouldUseMultilingualPreview(s3Host));
        assertTrue(RamblerEnhancementsSettings.writeLivePreviewLanguageMode(
                context, RamblerEnhancementsSettings.LIVE_PREVIEW_LANG_AUTO));
        assertEquals(
                RamblerEnhancementsSettings.LIVE_PREVIEW_LANG_AUTO,
                RamblerEnhancementsSettings.readLivePreviewLanguageMode(context));
        assertTrue(RamblerLivePreviewRuntime.shouldUseMultilingualPreview(s3Host));

        assertFalse(RamblerEnhancementsSettings.readLivePreviewCompact(context));
        assertEquals(2, RamblerLivePreviewOverlay.resolveEffectiveMaxLines(context));
        assertTrue(RamblerEnhancementsSettings.writeLivePreviewCompact(context, true));
        assertTrue(RamblerEnhancementsSettings.readLivePreviewCompact(context));
        assertEquals(1, RamblerLivePreviewOverlay.resolveEffectiveMaxLines(context));

        assertTrue(RamblerEnhancementsSettings.readLivePreviewShowWhileWaiting(context));
        assertTrue(RamblerEnhancementsSettings.writeLivePreviewShowWhileWaiting(context, false));
        assertFalse(RamblerEnhancementsSettings.readLivePreviewShowWhileWaiting(context));

        // Backup & restore preserves all live preview sub-settings.
        RamblerEnhancementsSettings.writeLivePreviewEnabled(context, true);
        String exported = RamblerBackupManager.exportJson(context);
        RamblerEnhancementsSettings.writeLivePreviewEnabled(context, false);
        RamblerEnhancementsSettings.writeLivePreviewStyle(
                context, RamblerEnhancementsSettings.LIVE_PREVIEW_STYLE_PILL);
        RamblerEnhancementsSettings.writeLivePreviewLanguageMode(
                context, RamblerEnhancementsSettings.LIVE_PREVIEW_LANG_FAST);
        RamblerEnhancementsSettings.writeLivePreviewCompact(context, false);
        RamblerEnhancementsSettings.writeLivePreviewShowWhileWaiting(context, true);

        RamblerBackupManager.ImportResult imported =
                RamblerBackupManager.importJson(context, exported);
        assertTrue(imported.success);
        assertTrue(RamblerEnhancementsSettings.readLivePreviewEnabled(context));
        assertEquals(
                RamblerEnhancementsSettings.LIVE_PREVIEW_STYLE_DOCKED,
                RamblerEnhancementsSettings.readLivePreviewStyle(context));
        assertEquals(
                RamblerEnhancementsSettings.LIVE_PREVIEW_LANG_AUTO,
                RamblerEnhancementsSettings.readLivePreviewLanguageMode(context));
        assertTrue(RamblerEnhancementsSettings.readLivePreviewCompact(context));
        assertFalse(RamblerEnhancementsSettings.readLivePreviewShowWhileWaiting(context));
    }

    @Test
    public void respectsShowWhileWaitingPreferenceAndAutoHidesOnStreamError() {
        RamblerLivePreviewRuntime.setEnabledOverrideForTesting(Boolean.TRUE);
        RamblerLivePreviewRuntime.setShowWhileWaitingOverrideForTesting(Boolean.FALSE);

        RamblerLivePreviewRuntime.onS3RememberKpp(s3Host, new Object());
        RamblerLivePreviewRuntime.onS3AudioStreamStart(s3Host, 1);
        assertEquals(0, overlay.listeningCalls);

        s3Host.capturedCallback.onPartial("first word");
        assertEquals(1, overlay.updates.size());

        // Stream error silently hides the overlay instead of leaving it stuck.
        s3Host.capturedCallback.onError(new RuntimeException("offline"));
        assertEquals(1, overlay.hideCalls);
    }

    @Test
    public void nonJetsonSessionNeverOpensParallelStream() {
        RamblerLivePreviewRuntime.setEnabledOverrideForTesting(Boolean.TRUE);
        s3Host.jetson = false;
        RamblerLivePreviewRuntime.onExtensionSessionStart();
        RamblerLivePreviewRuntime.onS3RememberKpp(s3Host, new Object());
        RamblerLivePreviewRuntime.onS3AudioStreamStart(s3Host, 1);
        assertEquals(0, s3Host.openCalls);
    }

    @Test
    public void s3StartBeforeOnVoiceStartKeepsSessionAlive() {
        RamblerLivePreviewRuntime.setEnabledOverrideForTesting(Boolean.TRUE);
        RamblerLivePreviewRuntime.onS3RememberKpp(s3Host, new Object());
        RamblerLivePreviewRuntime.onS3AudioStreamStart(s3Host, 1);
        assertEquals(1, s3Host.openCalls);
        assertEquals(1, overlay.listeningCalls);
        RamblerLivePreviewRuntime.onExtensionSessionStart();

        s3Host.capturedCallback.onPartial("hello live");
        assertEquals(1, overlay.updates.size());
        assertEquals("|hello live", overlay.updates.get(0));

        RamblerLivePreviewRuntime.onListeningStopped();
        assertEquals(1, overlay.processingCalls);
        assertEquals(0, overlay.hideCalls);

        RamblerLivePreviewRuntime.onFinalResultDelivered();
        assertEquals(1, overlay.hideCalls);
    }

    @Test
    public void immediateListeningPillHidesCleanlyEvenIfCancelledBeforeFirstPartial() {
        RamblerLivePreviewRuntime.setEnabledOverrideForTesting(Boolean.TRUE);
        RamblerLivePreviewRuntime.onS3RememberKpp(s3Host, new Object());
        RamblerLivePreviewRuntime.onS3AudioStreamStart(s3Host, 1);
        assertEquals(1, overlay.listeningCalls);

        RamblerLivePreviewRuntime.onListeningStopped();
        assertEquals(1, overlay.processingCalls);

        RamblerLivePreviewRuntime.onExtensionSessionEnd();
        assertEquals(1, overlay.hideCalls);
    }

    @Test
    public void cancellingClosesTheConnectionOnce() {
        RamblerLivePreviewRuntime.setEnabledOverrideForTesting(Boolean.TRUE);
        RamblerLivePreviewRuntime.onS3RememberKpp(s3Host, new Object());
        RamblerLivePreviewRuntime.onS3AudioStreamStart(s3Host, 1);

        RamblerLivePreviewRuntime.onExtensionSessionEnd();
        assertEquals(1, s3Host.finishCalls);
        RamblerLivePreviewRuntime.onS3SessionClose(s3Host);
        RamblerLivePreviewRuntime.onS3AudioStreamEnd(s3Host);
        RamblerLivePreviewRuntime.onExtensionSessionEnd();
        assertEquals(1, s3Host.finishCalls);
    }

    private void startRecording() {
        RamblerLivePreviewRuntime.onS3RememberKpp(s3Host, new Object());
        RamblerLivePreviewRuntime.onS3AudioStreamStart(s3Host, 1);
        RamblerPauseResumeRuntime.onListeningStarted();
        RamblerLivePreviewRuntime.onExtensionSessionStart();
    }

    private void pause(final RamblerRotationRuntime.Host host, String capturedText) {
        assertTrue(RamblerPauseResumeRuntime.pauseFromHost(context, host));
        assertTrue(RamblerPauseResumeRuntime.onVoiceText(host, capturedText, null, null));
        RamblerLivePreviewRuntime.onFinalResultDelivered();
        RamblerLivePreviewRuntime.onExtensionSessionEnd();
    }

    private static RamblerRotationRuntime.Host pausableHost() {
        return (RamblerRotationRuntime.Host) java.lang.reflect.Proxy.newProxyInstance(
                RamblerRotationRuntime.Host.class.getClassLoader(),
                new Class<?>[]{RamblerRotationRuntime.Host.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "ramblerRotationStop":
                            RamblerLivePreviewRuntime.onListeningStopped();
                            return Boolean.TRUE;
                        case "ramblerRotationText":
                            return args[0].toString();
                        default:
                            Class<?> type = method.getReturnType();
                            return type == boolean.class ? Boolean.FALSE
                                    : type == int.class ? Integer.valueOf(0) : null;
                    }
                });
    }

    @Test
    public void wordsStayWhilePausedAndNewOnesAreAddedAfterResuming() {
        RamblerLivePreviewRuntime.setEnabledOverrideForTesting(Boolean.TRUE);
        startRecording();
        s3Host.capturedCallback.onPartial("move the call");
        int listeningCalls = overlay.listeningCalls;
        RamblerRotationRuntime.Host host = pausableHost();

        assertTrue(RamblerPauseResumeRuntime.pauseFromHost(context, host));
        // The last word is still on its way.
        s3Host.capturedCallback.onFinalSegment("move the call to");
        assertEquals("move the call to|", overlay.updates.get(overlay.updates.size() - 1));
        assertTrue(RamblerPauseResumeRuntime.onVoiceText(host, "Move the call to.", null, null));
        RamblerLivePreviewRuntime.onFinalResultDelivered();
        RamblerLivePreviewRuntime.onExtensionSessionEnd();
        assertEquals("stays up", 0, overlay.hideCalls);
        assertEquals(0, overlay.processingCalls);
        assertTrue(overlay.pausedCalls > 0);

        assertTrue(RamblerPauseResumeRuntime.prepareResumeForExternalTrigger());
        // The first recording can report its end after you carry on.
        RamblerLivePreviewRuntime.onExtensionSessionEnd();
        assertEquals(0, overlay.hideCalls);
        startRecording();
        assertEquals("move the call to|", overlay.updates.get(overlay.updates.size() - 1));
        assertEquals("no empty indicator", listeningCalls, overlay.listeningCalls);
        s3Host.capturedCallback.onPartial("Thursday");
        assertEquals("move the call to|Thursday", overlay.updates.get(overlay.updates.size() - 1));

        pause(host, "Thursday.");
        RamblerPauseResumeRuntime.prepareResumeForExternalTrigger();
        startRecording();
        s3Host.capturedCallback.onPartial("at 3");
        assertEquals("move the call to Thursday|at 3",
                overlay.updates.get(overlay.updates.size() - 1));
        assertEquals(0, overlay.hideCalls);

        RamblerLivePreviewRuntime.onListeningStopped();
        assertEquals(1, overlay.processingCalls);
        RamblerPauseResumeRuntime.consumeAndJoinWithFinal("At 3.", null);
        RamblerLivePreviewRuntime.onFinalResultDelivered();
        assertEquals(1, overlay.hideCalls);

        startRecording();
        s3Host.capturedCallback.onPartial("hello");
        assertEquals("next one starts empty", "|hello",
                overlay.updates.get(overlay.updates.size() - 1));
    }

    @Test
    public void cancellingAPausedDictationClearsTheWords() {
        RamblerLivePreviewRuntime.setEnabledOverrideForTesting(Boolean.TRUE);
        startRecording();
        s3Host.capturedCallback.onPartial("never mind");
        pause(pausableHost(), "Never mind.");
        assertEquals(0, overlay.hideCalls);

        RamblerPauseResumeRuntime.cancelAndDiscard();
        assertEquals(1, overlay.hideCalls);
        startRecording();
        s3Host.capturedCallback.onPartial("hello");
        assertEquals("|hello", overlay.updates.get(overlay.updates.size() - 1));
    }

    @Test
    public void streamsPartialsDimsOnProcessingAndHidesOnFinalDelivery() {
        RamblerLivePreviewRuntime.setEnabledOverrideForTesting(Boolean.TRUE);

        RamblerLivePreviewRuntime.onS3RememberKpp(s3Host, new Object());
        RamblerLivePreviewRuntime.onS3AudioStreamStart(s3Host, 1);
        RamblerLivePreviewRuntime.onExtensionSessionStart();
        assertEquals(1, s3Host.openCalls);
        assertNotNull(s3Host.capturedCallback);

        Object pkt = new Object();
        RamblerLivePreviewRuntime.onS3AudioPacket(s3Host, pkt);
        assertEquals(1, s3Host.sentPackets.size());

        s3Host.capturedCallback.onPartial("testing");
        s3Host.capturedCallback.onPartial("testing one two");
        s3Host.capturedCallback.onFinalSegment("testing one two.");
        s3Host.capturedCallback.onPartial("three");

        assertEquals(4, overlay.updates.size());
        assertEquals("testing one two.|three", overlay.updates.get(3));

        // On stop listening: dims while Rambler processes, ignores late partials.
        RamblerLivePreviewRuntime.onListeningStopped();
        assertEquals(1, overlay.processingCalls);
        assertEquals(0, overlay.hideCalls);
        s3Host.capturedCallback.onPartial("late words");
        assertEquals(4, overlay.updates.size());

        // On final result: hides overlay once (idempotent with session end).
        RamblerLivePreviewRuntime.onFinalResultDelivered();
        RamblerLivePreviewRuntime.onExtensionSessionEnd();
        assertEquals(1, overlay.hideCalls);

        RamblerLivePreviewRuntime.onS3AudioStreamEnd(s3Host);
        assertEquals(1, s3Host.finishCalls); // the session end already closed it
    }

    @Test
    public void overlayFormatsTwoToneSpansAndTrimsLongTailAtWordBoundary() {
        CharSequence shortStyled = RamblerLivePreviewOverlay.formatStyledTail(
                "Hey buddy", "how are you", true);
        assertEquals("Hey buddy how are you", shortStyled.toString());
        assertTrue(shortStyled instanceof Spanned);
        ForegroundColorSpan[] spans = ((Spanned) shortStyled)
                .getSpans(0, shortStyled.length(), ForegroundColorSpan.class);
        assertEquals(2, spans.length);

        StringBuilder longCommitted = new StringBuilder();
        for (int i = 0; i < 30; i++) {
            longCommitted.append("word").append(i).append(' ');
        }
        CharSequence trimmed = RamblerLivePreviewOverlay.formatStyledTail(
                longCommitted.toString(), "latest words", false);
        String str = trimmed.toString();
        assertTrue(str.startsWith("\u2026 "));
        assertTrue(str.endsWith("latest words"));
        assertTrue(str.length() <= 130);
    }

    @Test
    public void isolatesParallelStreamSendErrorsWithoutCrashing() {
        RamblerLivePreviewRuntime.setEnabledOverrideForTesting(Boolean.TRUE);
        s3Host.throwOnSend = true;

        RamblerLivePreviewRuntime.onS3RememberKpp(s3Host, new Object());
        RamblerLivePreviewRuntime.onS3AudioStreamStart(s3Host, 1);
        RamblerLivePreviewRuntime.onS3AudioPacket(s3Host, new Object());
        RamblerLivePreviewRuntime.onS3AudioPacket(s3Host, new Object());
        assertEquals(0, s3Host.sentPackets.size());
        RamblerLivePreviewRuntime.onS3AudioStreamEnd(s3Host);
        assertEquals(0, s3Host.finishCalls);
    }

    @Test
    public void createInoProxyDispatchesPartialFinalCompleteError() {
        final List<String> events = new ArrayList<String>();
        RamblerLivePreviewRuntime.StreamCallback cb = new RamblerLivePreviewRuntime.StreamCallback() {
            @Override
            public void onPartial(String text) {
                events.add("P:" + text);
            }

            @Override
            public void onFinalSegment(String text) {
                events.add("F:" + text);
            }

            @Override
            public void onComplete() {
                events.add("C");
            }

            @Override
            public void onError(Throwable error) {
                events.add("E:" + (error != null ? error.getMessage() : "null"));
            }
        };

        Object proxyObj = RamblerLivePreviewRuntime.createInoProxy(
                FakeIno.class, "onP", "onF", "onC", "onE", s3Host, cb);
        assertNotNull(proxyObj);
        FakeIno proxy = (FakeIno) proxyObj;
        proxy.onP("hello");
        proxy.onF("hello world");
        proxy.onC();
        proxy.onE(new RuntimeException("boom"));
        assertFalse(proxy.isSomething());
        assertNull(proxy.other());

        assertEquals(4, events.size());
        assertEquals("P:hello", events.get(0));
        assertEquals("F:hello world", events.get(1));
        assertEquals("C", events.get(2));
        assertEquals("E:boom", events.get(3));
    }

    interface FakeIno {
        void onP(Object spans);

        void onF(Object spans);

        void onC();

        void onE(Throwable t);

        boolean isSomething();

        Object other();
    }
}

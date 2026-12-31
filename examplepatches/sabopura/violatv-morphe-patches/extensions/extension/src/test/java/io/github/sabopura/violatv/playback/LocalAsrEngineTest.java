package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.util.function.Consumer;

public class LocalAsrEngineTest {
    @Rule
    public TemporaryFolder temp = new TemporaryFolder();

    private Consumer<String> savedLoader;
    private LocalAsrEngine.OpenFn savedOpen;
    private LocalAsrEngine.AbortFn savedAbort;
    private LocalAsrEngine.TranscribeFn savedTranscribe;
    private LocalAsrEngine.CloseFn savedClose;
    private LocalAsrEngine.VersionFn savedVersion;
    private LocalAsrEngine.VadOpenFn savedVadOpen;
    private LocalAsrEngine.VadFeedFn savedVadFeed;
    private LocalAsrEngine.VadResetFn savedVadReset;
    private LocalAsrEngine.VadCloseFn savedVadClose;

    @Before
    public void setUp() {
        savedLoader = LocalAsrEngine.libLoader;
        savedOpen = LocalAsrEngine.openFn;
        savedAbort = LocalAsrEngine.abortFn;
        savedTranscribe = LocalAsrEngine.transcribeFn;
        savedClose = LocalAsrEngine.closeFn;
        savedVersion = LocalAsrEngine.versionFn;
        savedVadOpen = LocalAsrEngine.vadOpenFn;
        savedVadFeed = LocalAsrEngine.vadFeedFn;
        savedVadReset = LocalAsrEngine.vadResetFn;
        savedVadClose = LocalAsrEngine.vadCloseFn;
        LocalAsrEngine.libLoaded = false;
        LocalAsrEngine.closeFn = ptr -> {};
        LocalAsrEngine.vadCloseFn = ptr -> {};
        LocalAsrEngine.closeIfIdle(() -> true);
    }

    @After
    public void tearDown() {
        LocalAsrEngine.closeIfIdle(() -> true);
        LocalAsrEngine.libLoaded = false;
        LocalAsrEngine.libLoader = savedLoader;
        LocalAsrEngine.openFn = savedOpen;
        LocalAsrEngine.abortFn = savedAbort;
        LocalAsrEngine.transcribeFn = savedTranscribe;
        LocalAsrEngine.closeFn = savedClose;
        LocalAsrEngine.versionFn = savedVersion;
        LocalAsrEngine.vadOpenFn = savedVadOpen;
        LocalAsrEngine.vadFeedFn = savedVadFeed;
        LocalAsrEngine.vadResetFn = savedVadReset;
        LocalAsrEngine.vadCloseFn = savedVadClose;
    }

    @Test
    public void handlesNullMissingLibraryFailureAndFullLifecycle() throws IOException {
        assertFalse(LocalAsrEngine.isLoaded());
        assertFalse(LocalAsrEngine.isVadLoaded());
        assertFalse(LocalAsrEngine.ensureOpen(null, 4));
        assertFalse(LocalAsrEngine.ensureOpen(new File(temp.getRoot(), "missing.gguf"), 4));
        assertNull(LocalAsrEngine.transcribe(new float[]{0.1f}, "en", true));
        LocalAsrEngine.requestAbort();

        File model = temp.newFile("q4.gguf");
        LocalAsrEngine.libLoader = name -> {
            throw new UnsatisfiedLinkError("no native lib on JVM");
        };
        assertFalse(LocalAsrEngine.ensureOpen(model, 4));
        assertFalse(LocalAsrEngine.libLoaded);

        LocalAsrEngine.OpenFn openMock = mock(LocalAsrEngine.OpenFn.class);
        LocalAsrEngine.AbortFn abortMock = mock(LocalAsrEngine.AbortFn.class);
        LocalAsrEngine.TranscribeFn trMock = mock(LocalAsrEngine.TranscribeFn.class);
        LocalAsrEngine.CloseFn closeMock = mock(LocalAsrEngine.CloseFn.class);
        LocalAsrEngine.libLoader = name -> {};
        LocalAsrEngine.versionFn = () -> "0.6.0-test";
        LocalAsrEngine.openFn = openMock;
        LocalAsrEngine.abortFn = abortMock;
        LocalAsrEngine.transcribeFn = trMock;
        LocalAsrEngine.closeFn = closeMock;

        when(openMock.open(model.getAbsolutePath(), 4)).thenReturn(0L, 42L);
        when(openMock.open(model.getAbsolutePath(), 6)).thenReturn(99L);

        assertFalse(LocalAsrEngine.ensureOpen(model, 4));
        assertTrue(LocalAsrEngine.libLoaded);

        assertTrue(LocalAsrEngine.ensureOpen(model, 4));
        assertTrue(LocalAsrEngine.isLoaded());
        assertTrue(LocalAsrEngine.ensureOpen(model, 4));

        when(trMock.transcribe(anyLong(), any(float[].class), isNull(), anyBoolean())).thenReturn("auto text");
        when(trMock.transcribe(anyLong(), any(float[].class), anyString(), anyBoolean())).thenReturn("en text");
        assertEquals("auto text", LocalAsrEngine.transcribe(new float[]{0.1f}, "auto", true));
        assertEquals("auto text", LocalAsrEngine.transcribe(new float[]{0.1f}, "", false));
        assertEquals("auto text", LocalAsrEngine.transcribe(new float[]{0.1f}, null, true));
        assertEquals("en text", LocalAsrEngine.transcribe(new float[]{0.1f}, "en", true));

        LocalAsrEngine.requestAbort();
        verify(abortMock).abort(42L);

        assertTrue(LocalAsrEngine.ensureOpen(model, 6));
        verify(closeMock).close(42L);

        LocalAsrEngine.closeIfIdle(() -> true);
        assertFalse(LocalAsrEngine.isLoaded());
        verify(closeMock).close(99L);
    }

    @Test
    public void handlesSileroVadLifecycleAndBoundsValidation() throws Exception {
        assertFalse(LocalAsrEngine.openVad(null));
        assertFalse(LocalAsrEngine.openVad(new File(temp.getRoot(), "missing-vad.gguf")));
        LocalAsrEngine.resetVad();
        assertEquals(-2.0f, LocalAsrEngine.feedVad(null, 0, 10), 0.001f);
        assertEquals(-2.0f, LocalAsrEngine.feedVad(new float[16], -1, 4), 0.001f);
        assertEquals(-2.0f, LocalAsrEngine.feedVad(new float[16], 0, 0), 0.001f);
        assertEquals(-2.0f, LocalAsrEngine.feedVad(new float[16], 12, 8), 0.001f);
        assertEquals(-2.0f, LocalAsrEngine.feedVad(new float[16], 0, 16), 0.001f);

        File vadA = temp.newFile("vad-a.gguf");
        File vadB = temp.newFile("vad-b.gguf");

        LocalAsrEngine.libLoaded = false;
        LocalAsrEngine.libLoader = name -> {
            throw new UnsatisfiedLinkError("missing lib");
        };
        assertFalse(LocalAsrEngine.openVad(vadA));

        LocalAsrEngine.VadOpenFn vadOpenMock = mock(LocalAsrEngine.VadOpenFn.class);
        LocalAsrEngine.VadFeedFn vadFeedMock = mock(LocalAsrEngine.VadFeedFn.class);
        LocalAsrEngine.VadResetFn vadResetMock = mock(LocalAsrEngine.VadResetFn.class);
        LocalAsrEngine.VadCloseFn vadCloseMock = mock(LocalAsrEngine.VadCloseFn.class);
        LocalAsrEngine.libLoader = name -> {};
        LocalAsrEngine.versionFn = () -> "0.6.0-test";
        LocalAsrEngine.vadOpenFn = vadOpenMock;
        LocalAsrEngine.vadFeedFn = vadFeedMock;
        LocalAsrEngine.vadResetFn = vadResetMock;
        LocalAsrEngine.vadCloseFn = vadCloseMock;

        when(vadOpenMock.open(vadA.getAbsolutePath())).thenReturn(0L, 501L);
        when(vadOpenMock.open(vadB.getAbsolutePath())).thenReturn(502L);
        when(vadFeedMock.feed(501L, new float[]{0.2f, 0.3f}, 0, 2)).thenReturn(0.84f);

        assertFalse(LocalAsrEngine.openVad(vadA));
        assertFalse(LocalAsrEngine.isVadLoaded(vadA));
        assertTrue(LocalAsrEngine.openVad(vadA));
        assertTrue(LocalAsrEngine.isVadLoaded());
        assertFalse(LocalAsrEngine.isVadLoaded(null));
        assertFalse(LocalAsrEngine.isVadLoaded(vadB));
        assertTrue(LocalAsrEngine.isVadLoaded(vadA));

        // Re-opening same VAD path resets stream state without reloading model
        assertTrue(LocalAsrEngine.openVad(vadA));
        verify(vadResetMock).reset(501L);

        float[] sample = new float[]{0.2f, 0.3f};
        when(vadFeedMock.feed(501L, sample, 0, 2)).thenReturn(0.84f);
        assertEquals(0.84f, LocalAsrEngine.feedVad(sample, 0, 2), 0.001f);

        LocalAsrEngine.resetVad();
        verify(vadResetMock, org.mockito.Mockito.times(2)).reset(501L);

        // Switching VAD path closes previous handle
        assertTrue(LocalAsrEngine.openVad(vadB));
        verify(vadCloseMock).close(501L);

        // Multi-second ASR model load under ASR_LOCK must NOT block VAD operations under VAD_LOCK
        File asrModel = temp.newFile("cohere-slow.gguf");
        java.util.concurrent.CountDownLatch inAsrOpen = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch releaseAsrOpen = new java.util.concurrent.CountDownLatch(1);
        LocalAsrEngine.openFn = (path, nThreads) -> {
            inAsrOpen.countDown();
            try {
                releaseAsrOpen.await(5, java.util.concurrent.TimeUnit.SECONDS);
            } catch (InterruptedException ignored) {
            }
            return 777L;
        };
        Thread asrLoader = new Thread(() -> LocalAsrEngine.ensureOpen(asrModel, 4));
        asrLoader.start();
        try {
            assertTrue(inAsrOpen.await(3, java.util.concurrent.TimeUnit.SECONDS));
            when(vadFeedMock.feed(502L, sample, 0, 2)).thenReturn(0.91f);
            float[] vadOut = {-9f};
            Thread vadCaller = new Thread(() -> {
                vadOut[0] = LocalAsrEngine.feedVad(sample, 0, 2);
                LocalAsrEngine.resetVad();
                LocalAsrEngine.closeVadIfIdle(() -> true);
            });
            vadCaller.start();
            vadCaller.join(500L);
            assertFalse("VAD operations must not block on ASR_LOCK", vadCaller.isAlive());
            assertEquals(0.91f, vadOut[0], 0.001f);
            assertFalse(LocalAsrEngine.isVadLoaded());
            verify(vadCloseMock).close(502L);
        } finally {
            releaseAsrOpen.countDown();
            asrLoader.join(3_000L);
        }
        assertTrue(LocalAsrEngine.isLoaded());

        LocalAsrEngine.closeIfIdle(() -> true);
        assertFalse(LocalAsrEngine.isLoaded());
    }
}

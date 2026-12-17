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

    @Before
    public void setUp() {
        savedLoader = LocalAsrEngine.libLoader;
        savedOpen = LocalAsrEngine.openFn;
        savedAbort = LocalAsrEngine.abortFn;
        savedTranscribe = LocalAsrEngine.transcribeFn;
        savedClose = LocalAsrEngine.closeFn;
        savedVersion = LocalAsrEngine.versionFn;
        LocalAsrEngine.libLoaded = false;
        LocalAsrEngine.closeFn = ptr -> {};
        LocalAsrEngine.close();
    }

    @After
    public void tearDown() {
        LocalAsrEngine.close();
        LocalAsrEngine.libLoaded = false;
        LocalAsrEngine.libLoader = savedLoader;
        LocalAsrEngine.openFn = savedOpen;
        LocalAsrEngine.abortFn = savedAbort;
        LocalAsrEngine.transcribeFn = savedTranscribe;
        LocalAsrEngine.closeFn = savedClose;
        LocalAsrEngine.versionFn = savedVersion;
    }

    @Test
    public void handlesNullMissingLibraryFailureAndFullLifecycle() throws IOException {
        assertFalse(LocalAsrEngine.isLoaded());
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

        LocalAsrEngine.close();
        assertFalse(LocalAsrEngine.isLoaded());
        verify(closeMock).close(99L);
    }
}

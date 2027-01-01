package app.voidhack.extension.applemusic.diagnostics;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.file.Files;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class DiagnosticsStoreTest {
    @Rule public TemporaryFolder root = new TemporaryFolder();

    private DiagnosticsStore open() {
        return new DiagnosticsStore(root.getRoot());
    }

    @Test public void debugOffKeepsOnlyRecentWarningsAndErrorsInMemory() throws Exception {
        DiagnosticsStore store = open();
        for (int i = 0; i <= 200; i++) store.log('W', "Test", "warning #" + i, false);
        store.log('E', "Test", "error token=PRIVATEVALUE", false);
        store.log('D', "Test", "debug message", false);
        String text = store.debugLogs();
        assertEquals(200, text.split("\n").length);
        assertFalse(text.contains("#0\n"));
        assertTrue(text.contains("#200\n"));
        assertTrue(text.contains("error "));
        assertFalse(text.contains("PRIVATEVALUE"));
        assertFalse(text.contains("debug message"));
        assertTrue(open().debugLogs().isEmpty());
        store.clearDebugLogs();
        assertTrue(store.debugLogs().isEmpty());
    }

    @Test public void persistsAndRotatesDebugWithoutReplayingClearedQueue() throws Exception {
        DiagnosticsStore store = open();
        for (int i = 0; i < 75; i++) store.log('D', "Test", "x".repeat(8000), true);
        for (char level : "VDIWE".toCharArray()) store.log(level, "Test", "hello password=PRIVATEVALUE", true);
        long end = System.nanoTime() + 5_000_000_000L;
        while (!store.debugLogs().contains("E/Test: hello") && System.nanoTime() < end) Thread.sleep(10);
        String persisted = open().debugLogs();
        for (char level : "VDIWE".toCharArray()) assertTrue(persisted.contains(level + "/Test: hello"));
        assertFalse(persisted.contains("PRIVATEVALUE"));
        assertTrue(new File(root.getRoot(), "debug.prev.log").exists());
        assertTrue(persisted.length() <= 512 * 1024);
        for (int i = 0; i < 128; i++) store.log('W', "Test", "queued", true);
        store.clearDebugLogs();
        assertTrue(open().debugLogs().isEmpty());
    }

    @Test public void synchronousCrashRotationAndReport() throws Exception {
        DiagnosticsStore store = open();
        for (int i = 0; i < 5; i++) store.recordCrash(i, "x".repeat(115000));
        store.emergencyWrite(Thread.currentThread(), new Exception("password=PRIVATEVALUE"));
        assertEquals(3, open().crashCount());
        assertTrue(open().crashes().contains("java.lang.Exception"));
        assertTrue(open().crashes().length() <= 256 * 1024);
        assertTrue(new File(root.getRoot(), "crashes.prev.log").exists());
        assertFalse(new String(Files.readAllBytes(new File(root.getRoot(), "crashes.log").toPath()), "UTF-8").contains("PRIVATEVALUE"));
        assertFalse(store.report("token=PRIVATEVALUE").contains("PRIVATEVALUE"));
    }

    @Test public void exitHistoryDeduplicatesByTimestampPidAndReasonAcrossRestarts() throws Exception {
        DiagnosticsStore store = open();
        store.recordExit(5, 12, 1, "system");
        assertFalse(open().needsExit(5, 12, 1));
        open().recordExit(5, 12, 1, "duplicate");
        store.recordExit(5, 13, 1, "pid");
        store.recordExit(5, 12, 2, "reason");
        store.recordExit(6, 12, 1, "time");
        assertEquals(4, store.crashCount());
        assertFalse(store.crashes().contains("duplicate"));
        store.clearCrashes(9);
        assertFalse(open().needsExit(9, 20, 2));
        open().recordExit(8, 20, 2, "stale");
        assertEquals(0, store.crashCount());
        assertTrue(open().needsExit(10, 20, 2));
        store.recordExit(10, 20, 2, "new");
        store.log('E', "Test", "warning", false);
        store.clearAll(13);
        assertEquals(0, open().crashCount());
        assertTrue(store.debugLogs().isEmpty());
        assertFalse(open().needsExit(10, 20, 2));
    }

    @Test public void throwingPreviousHandlerDoesNotMaskCrashOrBlockNextDelegation() throws Exception {
        DiagnosticsStore previous = PatchDiagnostics.store;
        PatchDiagnostics.store = open();
        try {
            AtomicInteger calls = new AtomicInteger();
            Thread thread = Thread.currentThread();
            Throwable original = new Exception("original failure");
            PatchDiagnostics.CrashHandler handler = new PatchDiagnostics.CrashHandler((t, e) -> {
                if (t == thread && e == original) calls.incrementAndGet();
                throw new AssertionError("handler failure");
            });
            handler.uncaughtException(thread, original);
            assertEquals(1, calls.get());
            assertEquals(1, open().crashCount());
            assertTrue(open().crashes().contains("original failure"));
            assertFalse(open().crashes().contains("handler failure"));
            handler.uncaughtException(thread, original);
            assertEquals(2, calls.get());
            assertEquals(2, open().crashCount());
        } finally {
            PatchDiagnostics.store = previous;
        }
    }

    @Test public void wrappedHandlersWriteOnceAndDelegateOnce() throws Exception {
        DiagnosticsStore previous = PatchDiagnostics.store;
        PatchDiagnostics.store = open();
        try {
            AtomicInteger calls = new AtomicInteger();
            PatchDiagnostics.CrashHandler first = new PatchDiagnostics.CrashHandler((t, e) -> calls.incrementAndGet());
            PatchDiagnostics.CrashHandler second = new PatchDiagnostics.CrashHandler(first::uncaughtException);
            second.uncaughtException(Thread.currentThread(), new Exception("test"));
            assertEquals(1, calls.get());
            assertEquals(1, open().crashCount());
        } finally {
            PatchDiagnostics.store = previous;
        }
    }
}

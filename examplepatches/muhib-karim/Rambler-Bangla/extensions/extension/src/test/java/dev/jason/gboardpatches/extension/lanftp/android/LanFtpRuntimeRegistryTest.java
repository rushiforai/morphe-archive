package dev.jason.gboardpatches.extension.lanftp.android;
import org.junit.*;
import java.util.List;
import dev.jason.gboardpatches.extension.lanftp.runtime.LanFtpSessionInfo;
import static org.junit.Assert.*;
public final class LanFtpRuntimeRegistryTest {
    @Test public void publishReportsOnlyMeaningfulRuntimeChanges() {
        LanFtpRuntimeRegistry.reset(); assertFalse(LanFtpRuntimeRegistry.publish(LanFtpRuntimeStatus.stopped()));
        assertTrue(LanFtpRuntimeRegistry.publish(LanFtpRuntimeStatus.starting()));
        assertFalse(LanFtpRuntimeRegistry.publish(LanFtpRuntimeStatus.starting()));
        assertTrue(LanFtpRuntimeRegistry.publish(LanFtpRuntimeStatus.stopping())); assertTrue(LanFtpRuntimeRegistry.reset());
    }
    @Test public void registryPublishesAnImmutableSanitizedSnapshot() {
        LanFtpRuntimeRegistry.reset();
        LanFtpRuntimeRegistry.publish(LanFtpRuntimeStatus.running("ftp://192.168.1.20:2121", List.of(new LanFtpSessionInfo("1", "192.168.1.2"), new LanFtpSessionInfo("2", "192.168.1.3"), new LanFtpSessionInfo("3", "192.168.1.4")), 1));
        LanFtpRuntimeStatus snapshot = LanFtpRuntimeRegistry.snapshot(); assertTrue(snapshot.active); assertEquals("Running", snapshot.status);
        assertEquals("ftp://192.168.1.20:2121", snapshot.endpoint);
        assertEquals(3, snapshot.clientCount()); assertEquals(1, snapshot.transferCount);
    }
    @Test public void invalidPublishedDataFailsClosed() {
        LanFtpRuntimeRegistry.publish(new LanFtpRuntimeStatus(true, "", "http://wrong-scheme", null, -5));
        LanFtpRuntimeStatus snapshot = LanFtpRuntimeRegistry.snapshot(); assertFalse(snapshot.active); assertEquals("Unavailable", snapshot.status);
        assertEquals("", snapshot.endpoint); assertEquals(0, snapshot.clientCount());
    }
    @Test public void resetReturnsStoppedSnapshot() {
        LanFtpRuntimeRegistry.publish(LanFtpRuntimeStatus.running("ftp://192.168.1.20:2121", List.of(), 0));
        LanFtpRuntimeRegistry.reset(); assertFalse(LanFtpRuntimeRegistry.snapshot().active);
        assertEquals("Stopped", LanFtpRuntimeRegistry.snapshot().status);
    }
    @Test public void providerClearsTransientRuntimeWhenServiceNoLongerExists() {
        LanFtpRuntimeStatus starting = LanFtpStatusProvider.runtimeForServiceState(LanFtpRuntimeStatus.starting(), false);
        LanFtpRuntimeStatus stopping = LanFtpStatusProvider.runtimeForServiceState(LanFtpRuntimeStatus.stopping(), false);
        LanFtpRuntimeStatus running = LanFtpStatusProvider.runtimeForServiceState(LanFtpRuntimeStatus.running("ftp://192.168.1.20:2121", List.of(), 0), false);
        LanFtpRuntimeStatus failed = LanFtpStatusProvider.runtimeForServiceState(LanFtpRuntimeStatus.failed("Android foreground-service time limit reached"), false);
        assertEquals("Stopped", starting.status); assertEquals("Stopped", stopping.status); assertFalse(running.active);
        assertEquals("Stopped", running.status); assertTrue(failed.startupFailed);
        assertEquals("Android foreground-service time limit reached", failed.status);
    }
}

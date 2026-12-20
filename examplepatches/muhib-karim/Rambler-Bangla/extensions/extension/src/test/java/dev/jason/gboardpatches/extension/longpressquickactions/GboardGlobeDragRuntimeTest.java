package dev.jason.gboardpatches.extension.longpressquickactions;
import android.view.inputmethod.InputConnection;
import org.junit.*;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;
public final class GboardGlobeDragRuntimeTest {
    @Test public void exactMarkerDownWithPatchedMetadataArmsSession() {
        assertSame(GboardGlobeDragRuntime.MarkerDownDisposition.ARM_SESSION, GboardGlobeDragRuntime.markerDownDisposition(true, true));
    }
    @Test public void exactMarkerDownWithUnknownMetadataIsConsumedWithoutArmingSession() {
        assertSame(GboardGlobeDragRuntime.MarkerDownDisposition.CONSUME_ONLY, GboardGlobeDragRuntime.markerDownDisposition(true, false));
    }
    @Test public void nonMarkerEventPassesThroughRegardlessOfMetadataIdentity() {
        assertSame(GboardGlobeDragRuntime.MarkerDownDisposition.PASS_THROUGH, GboardGlobeDragRuntime.markerDownDisposition(false, false));
        assertSame(GboardGlobeDragRuntime.MarkerDownDisposition.PASS_THROUGH, GboardGlobeDragRuntime.markerDownDisposition(false, true));
    }
    @Test public void controlChordRetriesKeyUpAndReleasesControlAfterEditorThrows() {
        AtomicInteger events = new AtomicInteger();
        InputConnection connection = (InputConnection) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {
            InputConnection.class
        }, (proxy, method, args) -> {
            if ("sendKeyEvent".equals(method.getName())) {
                int call = events.incrementAndGet(); if (call == 3) { throw new RuntimeException("key-up failed"); }
                return Boolean.TRUE;
            }
            return method.getReturnType() == boolean.class ? Boolean.FALSE : null;
        });
        try {
            GboardGlobeDragRuntime.sendControlChord(connection, 54, 1_000L); fail("expected editor failure");
        } catch (RuntimeException expected) { assertEquals("key-up failed", expected.getMessage()); }
        assertEquals(5, events.get());
    }
}

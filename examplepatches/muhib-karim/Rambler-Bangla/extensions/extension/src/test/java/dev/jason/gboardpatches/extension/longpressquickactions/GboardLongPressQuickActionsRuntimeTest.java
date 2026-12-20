package dev.jason.gboardpatches.extension.longpressquickactions;
import android.view.inputmethod.InputConnection;
import org.junit.*;
import java.lang.reflect.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;
public final class GboardLongPressQuickActionsRuntimeTest {
    private static final String RUNTIME_CLASS = "dev.jason.gboardpatches.extension.longpressquickactions." + "GboardLongPressQuickActionsRuntime";
    @Test public void returnsExactMenuDeliveryResultWithoutRetry() throws Exception {
        AtomicInteger calls = new AtomicInteger(0); AtomicInteger receivedAction = new AtomicInteger(0);
        InputConnection connection = proxyConnection((proxy, method, args) -> {
            if ("getSelectedText".equals(method.getName())) { return "selected"; }
            if ("performContextMenuAction".equals(method.getName())) {
                calls.incrementAndGet(); receivedAction.set(((Integer) args[0]).intValue()); return Boolean.FALSE;
            }
            return defaultValue(method.getReturnType());
        });
        assertFalse(attemptContextMenuAction(connection, 0x1020021)); assertEquals(1, calls.get()); assertEquals(0x1020021, receivedAction.get());
    }
    @Test public void refusesMissingConnectionAndInvalidActionId() throws Exception {
        AtomicInteger calls = new AtomicInteger(0);
        InputConnection connection = proxyConnection((proxy, method, args) -> {
            if ("performContextMenuAction".equals(method.getName())) { calls.incrementAndGet(); return Boolean.TRUE; }
            return defaultValue(method.getReturnType());
        });
        assertFalse(attemptContextMenuAction(null, 0x102001f)); assertFalse(attemptContextMenuAction(connection, 0)); assertEquals(0, calls.get());
    }
    @Test public void copyAndCutRejectEmptySelectionBeforeDispatch() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        InputConnection connection = proxyConnection((proxy, method, args) -> {
            if ("getSelectedText".equals(method.getName())) { return ""; }
            if ("performContextMenuAction".equals(method.getName())) { calls.incrementAndGet(); return Boolean.TRUE; }
            return defaultValue(method.getReturnType());
        });
        assertFalse(attemptContextMenuAction(connection, android.R.id.copy)); assertFalse(attemptContextMenuAction(connection, android.R.id.cut));
        assertEquals(0, calls.get());
    }
    @Test public void recognizedActionConsumesEditorFailure() {
        InputConnection connection = proxyConnection((proxy, method, args) -> {
            if ("performContextMenuAction".equals(method.getName())) { throw new IllegalStateException("editor failed"); }
            return defaultValue(method.getReturnType());
        });
        assertTrue(GboardLongPressQuickActionsRuntime.consumeRecognizedContextMenuAction(connection, android.R.id.paste));
    }
    @Test public void recognizedActionConsumesConnectionLookupFailure() {
        assertTrue(GboardLongPressQuickActionsRuntime.consumeRecognizedContextMenuAction(() -> {
            throw new IllegalStateException("connection lookup failed");
        }, android.R.id.paste));
    }
    @Test public void disabledBindRestoresOnlyKnownPatchedMetadata() {
        Object original = new Object(); Object patched = new Object(); Object unrelated = new Object();
        GboardLongPressQuickActionsRuntime.rememberPatchedMetadata(original, patched, true);
        assertSame(original, GboardLongPressQuickActionsRuntime.metadataForBind(false, true, patched));
        assertSame(original, GboardLongPressQuickActionsRuntime.metadataForBind(false, true, original));
        assertSame(unrelated, GboardLongPressQuickActionsRuntime.metadataForBind(false, true, unrelated));
        assertSame(patched, GboardLongPressQuickActionsRuntime.metadataForBind(true, true, patched));
        assertSame(original, GboardLongPressQuickActionsRuntime.metadataForBind(true, false, patched));
    }
    @Test public void disabledModeConsumesOnlyMatchingEventsFromInjectedMetadata() {
        Object original = new Object(); Object patched = new Object();
        GboardLongPressQuickActionsRuntime.rememberPatchedMetadata(original, patched, false);
        assertTrue(GboardLongPressQuickActionsRuntime.shouldConsumeDisabledInjectedEvent(false, patched, true));
        assertFalse(GboardLongPressQuickActionsRuntime.shouldConsumeDisabledInjectedEvent(false, patched, false));
        assertFalse(GboardLongPressQuickActionsRuntime.shouldConsumeDisabledInjectedEvent(false, original, true));
        assertFalse(GboardLongPressQuickActionsRuntime.shouldConsumeDisabledInjectedEvent(true, patched, true));
    }
    @Test public void metadataCacheFailureReturnsIncomingMetadata() {
        Object metadata = new Object() {
            @Override public int hashCode() { throw new IllegalStateException("metadata hash failed"); }
        };
        GboardLongPressQuickActionsRuntimeSettings.clearEnabledOverrideForTest();
        try {
            GboardLongPressQuickActionsRuntimeSettings.setEnabledOverrideForTest(true);
            assertSame(metadata, GboardLongPressQuickActionsRuntime.maybePatchMetadata(metadata, null));
        } finally { GboardLongPressQuickActionsRuntimeSettings.clearEnabledOverrideForTest(); }
    }
    private static boolean attemptContextMenuAction(InputConnection connection, int actionId) throws Exception {
        try {
            Class<?> runtime = Class.forName(RUNTIME_CLASS);
            Method method = runtime.getDeclaredMethod("attemptContextMenuAction", InputConnection.class, int.class); method.setAccessible(true);
            return ((Boolean) method.invoke(null, connection, Integer.valueOf(actionId))).booleanValue();
        } catch (ClassNotFoundException missing) { fail("missing GboardLongPressQuickActionsRuntime"); throw missing; }
    }
    private static InputConnection proxyConnection(InvocationHandler handler) {
        return (InputConnection) Proxy.newProxyInstance(GboardLongPressQuickActionsRuntimeTest.class.getClassLoader(), new Class<?>[] {
            InputConnection.class
        }, handler);
    }
    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) { return Boolean.FALSE; }
        if (type == int.class) { return Integer.valueOf(0); }
        if (type == long.class) { return Long.valueOf(0L); }
        return null;
    }
}

package dev.jason.gboardpatches.extension.webclipboard;
import org.junit.*;
import static org.junit.Assert.*;
public final class WebClipboardEchoSuppressorTest {
    @Test public void suppressesImmediateClipboardEchoFromWebApply() {
        WebClipboardEchoSuppressor suppressor = new WebClipboardEchoSuppressor(2_000L); suppressor.markWebApplied("web sent text", 1_000L);
        assertTrue(suppressor.shouldSuppressClipboardEvent("web sent text", 1_250L));
        assertFalse(suppressor.shouldSuppressClipboardEvent("web sent text", 1_300L));
    }
    @Test public void allowsDifferentOrExpiredClipboardText() {
        WebClipboardEchoSuppressor suppressor = new WebClipboardEchoSuppressor(2_000L); suppressor.markWebApplied("web sent text", 1_000L);
        assertFalse(suppressor.shouldSuppressClipboardEvent("phone copied text", 1_250L));
        assertFalse(suppressor.shouldSuppressClipboardEvent("web sent text", 3_100L));
    }
    @Test public void canDiscardPendingWebApplyWhenPhoneClipboardWriteFails() {
        WebClipboardEchoSuppressor suppressor = new WebClipboardEchoSuppressor(2_000L); suppressor.markWebApplied("web sent text", 1_000L);
        suppressor.clearWebApplied(); assertFalse(suppressor.shouldSuppressClipboardEvent("web sent text", 1_250L));
    }
    @Test public void tracksMultiplePendingWebApplies() {
        WebClipboardEchoSuppressor suppressor = new WebClipboardEchoSuppressor(2_000L); suppressor.markWebApplied("first web text", 1_000L);
        suppressor.markWebApplied("second web text", 1_050L); assertTrue(suppressor.shouldSuppressClipboardEvent("first web text", 1_250L));
        assertTrue(suppressor.shouldSuppressClipboardEvent("second web text", 1_300L));
        assertFalse(suppressor.shouldSuppressClipboardEvent("first web text", 1_350L));
    }
}

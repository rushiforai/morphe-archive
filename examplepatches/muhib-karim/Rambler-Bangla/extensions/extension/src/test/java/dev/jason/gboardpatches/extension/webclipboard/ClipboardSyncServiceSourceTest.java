package dev.jason.gboardpatches.extension.webclipboard;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import org.junit.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import static org.junit.Assert.*;
public final class ClipboardSyncServiceSourceTest {
    @Test public void bindFailureToastUsesShortPortErrorAndMainThreadPost() throws Exception {
        String source = new String(Files.readAllBytes(Path.of("src/main/java/dev/jason/gboardpatches/extension/webclipboard/" + "ClipboardSyncService.java")), StandardCharsets.UTF_8);
        assertContainsAll(source, "Web Clipboard could not start on this port.", "new android.os.Handler(android.os.Looper.getMainLooper())");
        assertContainsAll(source, "Toast.makeText(");
    }
    @Test public void monotonicClipTimestampPreventsSameMillisecondHistoryIdCollision() {
        long base = 1_700_000_000_000L; long first = ClipboardSyncService.nextMonotonicClipTimestampMs(base);
        long second = ClipboardSyncService.nextMonotonicClipTimestampMs(base); long third = ClipboardSyncService.nextMonotonicClipTimestampMs(base);
        assertTrue(second > first); assertTrue(third > second);
    }
}

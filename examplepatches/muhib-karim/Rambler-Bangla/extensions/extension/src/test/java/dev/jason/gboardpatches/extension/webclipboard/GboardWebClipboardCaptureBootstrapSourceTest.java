package dev.jason.gboardpatches.extension.webclipboard;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import org.junit.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import static org.junit.Assert.*;
public final class GboardWebClipboardCaptureBootstrapSourceTest {
    @Test public void missingLoopbackTokenFailsClosedBeforeClipboardRead() throws Exception {
        String source = new String(Files.readAllBytes(Path.of("src/main/java/dev/jason/gboardpatches/extension/webclipboard/" + "GboardWebClipboardCaptureBootstrap.java")), StandardCharsets.UTF_8);
        String runtimeConfigBody = source.substring(source.indexOf("private static RuntimeLookup webClipboardRuntimeConfig"), source.indexOf("private static ClipData currentClipboardData"));
        assertContainsAll(runtimeConfigBody, "ClipboardSyncLoopbackAuth.isUsableToken(loopbackIngressToken)", "return RuntimeLookup.unavailable();");
        assertContainsNone(source, "fallbackLoopbackIngressToken()", "gboardpatches-web-clipboard-loopback-fallback-v1");
    }
}

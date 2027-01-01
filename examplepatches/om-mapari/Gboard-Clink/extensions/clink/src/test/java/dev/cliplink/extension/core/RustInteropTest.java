package dev.cliplink.extension.core;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

import dev.cliplink.extension.core.FlowSupport.Harness;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.rules.Timeout;

/**
 * Runs the Rust desktop library (example "interop_client") against {@link ClinkServer}.
 * The test is skipped when the example is not built. Build it with:
 * {@code cargo build --release --example interop_client} in the clink-desktop folder.
 */
public class RustInteropTest {
    @Rule
    public TemporaryFolder temp = new TemporaryFolder();

    @Rule
    public Timeout timeout = Timeout.seconds(120);

    private static File findExample() {
        String[] roots = {"../../clink-desktop", "clink-desktop"};
        String[] names = {"interop_client.exe", "interop_client"};
        for (String root : roots) {
            for (String name : names) {
                File f = new File(root + "/target/release/examples/" + name);
                if (f.isFile()) {
                    return f.getAbsoluteFile();
                }
            }
        }
        return null;
    }

    /** Runs the example and returns its output lines. The exit code is the first element. */
    private List<String> run(File exe, File dataDir, String... args) throws Exception {
        List<String> command = new ArrayList<String>();
        command.add(exe.getPath());
        Collections.addAll(command, args);
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.environment().put("CLINK_DATA_DIR", dataDir.getAbsolutePath());
        builder.redirectErrorStream(true);
        Process process = builder.start();
        List<String> lines = new ArrayList<String>();
        BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(),
                StandardCharsets.UTF_8));
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
            if (!process.waitFor(60, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                lines.add(0, "exit=timeout");
                return lines;
            }
        } finally {
            reader.close();
        }
        lines.add(0, "exit=" + process.exitValue());
        return lines;
    }

    private static String find(List<String> lines, String prefix) {
        for (String line : lines) {
            if (line.startsWith(prefix)) {
                return line;
            }
        }
        return null;
    }

    @Test
    public void rustDesktopPairsAndExchangesClipsWithTheJavaPhone() throws Exception {
        assumeTrue("TLS 1.3 is not available", TlsSupport.isAvailable());
        File exe = findExample();
        assumeTrue("the Rust example is not built", exe != null);
        File dataDir = temp.newFolder("rust-data");

        List<String> idOutput = run(exe, dataDir, "id");
        assertEquals(idOutput.toString(), "exit=0", idOutput.get(0));
        String idLine = find(idOutput, "DESKTOP_ID ");
        String desktopId = idLine.substring("DESKTOP_ID ".length()).trim();
        assertTrue(DeviceIds.isValid(desktopId));

        Harness h = new Harness(temp.newFolder("phone"));
        try {
            h.clock.now.set(System.currentTimeMillis()); // the Rust side uses the real time
            byte[] secret = FlowSupport.randomBytes(16);
            String link = QrLink.build(secret, desktopId, "Interop PC", h.clock.nowSeconds() + 120);
            QrLink parsed = QrLink.parse(link, h.clock.nowSeconds());
            h.server.openPairingWindow(parsed.secret(), parsed.expiresAtSeconds());

            final List<String> output = Collections.synchronizedList(new ArrayList<String>());
            final File exeFile = exe;
            final String address = "127.0.0.1:" + h.port();
            final String linkText = link;
            final File dir = dataDir;
            final Throwable[] failure = new Throwable[1];
            Thread runner = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        output.addAll(RustInteropTest.this.run(exeFile, dir, "run", "--addr", address, "--link",
                                linkText));
                    } catch (Throwable t) {
                        failure[0] = t;
                    }
                }
            });
            runner.start();

            // Java side: when the paired session opens, send a text and an image to the desktop.
            h.events.require("paired:" + desktopId);
            h.events.require("opened:" + desktopId);
            String textId = UUID.randomUUID().toString();
            String text = "hello from java \u00fc \uD83D\uDE42\nline two";
            h.server.sendClipText(textId, Hex.sha256HexOfText(text), System.currentTimeMillis(), text);
            byte[] image = FlowSupport.randomBytes(250_000);
            String imageId = UUID.randomUUID().toString();
            h.server.sendClipImage(imageId, Hex.sha256Hex(image), System.currentTimeMillis(), "image/jpeg", 500,
                    400, image);

            runner.join(70_000);
            if (failure[0] != null) {
                throw new AssertionError(failure[0]);
            }
            String all = output.toString();
            assertEquals(all, "exit=0", output.get(0));

            // What the Rust side saw.
            assertTrue(all, find(output, "LINK_PARSED Interop PC") != null);
            assertTrue(all, find(output, "PAIRED " + h.identity.deviceId()) != null);
            assertTrue(all, find(output, "HELLO_OK " + h.identity.deviceId()) != null);
            assertTrue(all, find(output, "PONG 7") != null);
            assertTrue(all, find(output, "ACK_TEXT") != null);
            assertTrue(all, find(output, "ACK_IMAGE") != null);
            assertEquals("GOT_TEXT hello from java \u00fc \uD83D\uDE42\\nline two",
                    find(output, "GOT_TEXT "));
            assertEquals("GOT_IMAGE 250000 " + Hex.sha256Hex(image).substring(0, 8), find(output, "GOT_IMAGE "));
            assertTrue(all, find(output, "REVOKE_SENT") != null);
            assertTrue(all, find(output, "DONE") != null);

            // What the Java side saw.
            h.events.require("text:" + find2(h, "text:"));
            assertEquals("hello from rust \u00e9 \uD83D\uDE42\nsecond line", h.events.texts.get(0));
            byte[] expected = new byte[300_000];
            for (int i = 0; i < expected.length; i++) {
                expected[i] = (byte) ((i * 31 + 7) % 251);
            }
            assertArrayEquals(expected, h.events.images.get(0));
            assertEquals("image/png 300x200", h.events.imageMimes.get(0));
            h.events.require("ack:" + textId);
            h.events.require("ack:" + imageId);
            h.events.require("revoked:" + desktopId);
            h.events.require("window:success");
            assertTrue(h.store.list().isEmpty());
        } finally {
            h.close();
        }
    }

    /** Finds the id of the first "text:" event. */
    private static String find2(Harness h, String prefix) {
        for (String event : h.events.snapshot()) {
            if (event.startsWith(prefix)) {
                return event.substring(prefix.length());
            }
        }
        return "?";
    }
}

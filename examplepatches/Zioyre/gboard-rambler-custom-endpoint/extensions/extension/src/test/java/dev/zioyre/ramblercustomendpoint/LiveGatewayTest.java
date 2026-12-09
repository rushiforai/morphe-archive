package dev.zioyre.ramblercustomendpoint;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

import dev.zioyre.ramblercustomendpoint.audio.PcmSource;
import dev.zioyre.ramblercustomendpoint.protocol.DictationContext;
import dev.zioyre.ramblercustomendpoint.protocol.StartMessageBuilder;
import dev.zioyre.ramblercustomendpoint.session.DictationSession;
import dev.zioyre.ramblercustomendpoint.testing.RecordingCallbacks;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

/**
 * Opt-in end-to-end check against a real gateway with recorded speech, paced in real time, with
 * silence auto-stop on (no manual stop). Skipped unless {@code RCE_LIVE_URL} and
 * {@code RCE_LIVE_PCM} (16 kHz mono pcm_s16le) are set; {@code RCE_LIVE_TOKEN} is optional and
 * {@code RCE_LIVE_EXPECT} is a phrase the final text must contain.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, manifest = Config.NONE)
public class LiveGatewayTest {
    @Test
    public void realSpeechIsTranscribedInFullWithSilenceAutoStop() throws Exception {
        String url = System.getenv("RCE_LIVE_URL");
        String pcm = System.getenv("RCE_LIVE_PCM");
        assumeTrue(url != null && pcm != null);
        CustomEndpointSettings.Snapshot settings = CustomEndpointSettings.Snapshot.defaults();
        DictationSession.Config c = new DictationSession.Config();
        c.endpoint = EndpointUrl.parse(url);
        c.token = System.getenv("RCE_LIVE_TOKEN");
        c.sessionId = UUID.randomUUID().toString();
        c.silenceTimeoutMs = 3000;
        c.startMessage = id -> StartMessageBuilder.buildStart(id, settings, DictationContext.empty());
        RecordingCallbacks cb = new RecordingCallbacks();
        DictationSession s = new DictationSession(c, new FilePcm(pcm), cb, Runnable::run);
        long t0 = System.currentTimeMillis();
        s.start();
        assertTrue("session should finish", cb.await(90_000));
        System.out.println("LIVE after " + (System.currentTimeMillis() - t0) + " ms: states="
                + cb.states + "\nLIVE raw=" + cb.rawTranscript + "\nLIVE final=" + cb.finalText);
        assertNull(cb.errorMessage, cb.errorCode);
        assertEquals(DictationSession.State.FINISHED, s.state());
        String expect = System.getenv("RCE_LIVE_EXPECT");
        if (expect != null) {
            assertTrue(cb.finalText, cb.finalText.toLowerCase().contains(expect.toLowerCase()));
        }
    }

    /** Real-time paced file source; after EOF it keeps returning silence like an open mic. */
    private static final class FilePcm implements PcmSource {
        private final String path;
        private InputStream in;
        private long next;

        FilePcm(String path) {
            this.path = path;
        }

        @Override
        public void start() throws IOException {
            in = new FileInputStream(path);
            next = System.currentTimeMillis();
        }

        @Override
        public int read(byte[] buffer) throws IOException {
            next += buffer.length / 32; // 16 kHz * 2 bytes = 32 bytes per ms
            long wait = next - System.currentTimeMillis();
            if (wait > 0) {
                try {
                    Thread.sleep(wait);
                } catch (InterruptedException e) {
                    return -1;
                }
            }
            int n = 0;
            while (in != null && n < buffer.length) {
                int r = in.read(buffer, n, buffer.length - n);
                if (r < 0) {
                    in.close();
                    in = null;
                    break;
                }
                n += r;
            }
            for (int i = n; i < buffer.length; i++) {
                buffer[i] = 0;
            }
            return buffer.length;
        }

        @Override
        public void stop() {
            try {
                if (in != null) {
                    in.close();
                }
            } catch (IOException ignored) {
                // test fixture
            }
        }
    }
}

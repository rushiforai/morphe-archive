package app.ayham.extension.music.addons;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import org.junit.Test;

/** Regression tests for the 2026-12-16 audit's fixes in addons/ (B4-03, B4-04, B4-08). */
public class AuditFixes1216Test {
    /** B4-03: Authorization goes along only to the same origin (scheme, host and port). */
    @Test
    public void sameOriginIsSchemeHostAndPort() {
        assertTrue(HttpTransport.sameOrigin("https://a.example/x", "https://A.example:443/y"));
        assertFalse(HttpTransport.sameOrigin("https://a.example/x", "https://cdn.example/x"));
        assertFalse(HttpTransport.sameOrigin("https://a.example/x", "https://a.example:8443/x"));
        assertFalse(HttpTransport.sameOrigin("https://a.example/x", "not a link"));
    }

    /** B4-04: an answer read past more than the download's cap to reach its range is refused at once. */
    @Test
    public void aWholeAnswerFarBeforeItsRangeIsRefused() throws Exception {
        try {
            StreamManifest.slice(new ByteArrayInputStream(new byte[0]), StreamManifest.SLICE_MAX_SKIP + 1, 10);
            fail("read past");
        } catch (StreamManifest.Refused expected) {
        }
        try (InputStream in = StreamManifest.slice(new ByteArrayInputStream(new byte[]{1, 2, 3, 4}), 2, 2)) {
            assertEquals(3, in.read());
            assertEquals(4, in.read());
            assertEquals(-1, in.read());
        }
    }

    /** B4-08: a link to this device is refused when it is added, not only when it is asked. */
    @Test
    public void aLinkToThisDeviceIsRefusedInSettings() {
        assertNotNull(AddonSettings.problem("https://127.0.0.1/manifest.json"));
        assertNotNull(AddonSettings.problem("https://localhost/manifest.json"));
        assertNotNull(AddonSettings.problem("http://addon.example/manifest.json"));
        assertNull(AddonSettings.problem("https://addon.example/manifest.json"));
    }

    /** PC audit 2026-12-16: a redirect refused during the probe refuses the row (it passed as ok). */
    @Test
    public void aRefusedRedirectFailsTheProbe() {
        AddonClient c = new AddonClient(req -> {
            throw new StreamManifest.Refused("redirected off https or to this device");
        }, () -> 0L, ms -> { }, null);
        assertFalse(c.probe("https://cdn.example/a.flac", "lossless", null, 200.0, 3, new java.util.HashMap<>()).ok);
        AddonClient d = new AddonClient(req -> {
            throw new java.io.IOException("timeout");
        }, () -> 0L, ms -> { }, null);
        assertTrue(d.probe("https://cdn.example/a.flac", "lossless", null, 200.0, 3, new java.util.HashMap<>()).ok);
    }
}

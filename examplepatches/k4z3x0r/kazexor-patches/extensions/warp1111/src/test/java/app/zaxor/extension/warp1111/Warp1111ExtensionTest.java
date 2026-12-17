/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/warp1111/src/test/java/app/zaxor/extension/warp1111/Warp1111ExtensionTest.java

package app.zaxor.extension.warp1111;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Warp1111ExtensionTest {

    @Before
    public void setUp() {
        Warp1111Settings.clearTestState();
    }

    @Test
    public void floatingPillDefaultsOffAndSection22CleanFeaturesGateStrictly() {
        assertFalse(Warp1111Settings.isFloatingPillEnabled());
        assertFalse(Warp1111Settings.isApplied(Warp1111PatchFeature.TELEMETRY_SHIELD));
        assertFalse(Warp1111Settings.isActive(Warp1111PatchFeature.TELEMETRY_SHIELD));
        Warp1111Settings.markApplied(Warp1111PatchFeature.TELEMETRY_SHIELD.id);
        assertTrue(Warp1111Settings.isApplied(Warp1111PatchFeature.TELEMETRY_SHIELD));
        assertTrue(Warp1111Settings.isActive(Warp1111PatchFeature.TELEMETRY_SHIELD));

        assertFalse(Warp1111Hooks.shouldInterceptBackPress());
        Warp1111Settings.markApplied(Warp1111PatchFeature.DOUBLE_BACK_EXIT.id);
        assertFalse("DOUBLE_BACK_EXIT in-app switch must default OFF", Warp1111Hooks.shouldInterceptBackPress());
        assertFalse("DISCONNECT_CONFIRM_GUARD in-app switch must default OFF",
                Warp1111PatchFeature.DISCONNECT_CONFIRM_GUARD.defaultEnabled);
        assertEquals(19, Warp1111PatchFeature.values().length);

        for (Warp1111PatchFeature f : Warp1111PatchFeature.values()) {
            assertFalse("Section 22: UNLIMITED_UI_PREVIEW must remain removed",
                    f.name().contains("UNLIMITED") || f.id.contains("unlimited"));
            assertFalse("Section 22: SSL_PINNING_BYPASS must remain removed",
                    f.name().contains("SSL_PINNING") || f.id.contains("ssl_pinning"));
        }
    }

    @Test
    public void traceStudioParsesCloudflareEdgePayloadAndRedactsIps() {
        String sample = "fl=712f44\nh=1.1.1.1\nip=203.0.113.42\nts=1734291100.12\nvisit_scheme=https\n"
                + "colo=SGN\nsliver=none\nhttp=http/2\nloc=VN\ntls=TLSv1.3\nsni=encrypted\nwarp=on\ngateway=off\n";
        Warp1111TraceStudio.TraceSnapshot snap =
                Warp1111TraceStudio.parseTracePayload(sample, 18L, "TLS_AES_128_GCM_SHA256");
        assertTrue(snap.ok);
        assertEquals(18L, snap.rttMs);
        assertEquals("SGN", snap.colo);
        assertEquals("SGN · Ho Chi Minh City, VN", snap.coloCity);
        assertEquals("on", snap.warpMode);
        assertEquals("TLSv1.3", snap.tlsVersion);
        assertEquals("encrypted", snap.sniState);
        assertEquals("http/2", snap.httpProtocol);
        assertEquals("IPv4", snap.ipFamily);
        assertEquals("203.0.113.xxx", Warp1111TraceStudio.redactIp(snap.ipAddress));
        assertEquals("2606:4700:****", Warp1111TraceStudio.redactIp("2606:4700:4700::1111"));

        String report = Warp1111TraceStudio.formatSnapshotReport(snap, false, true);
        assertTrue(report.contains("WARP TUNNEL ON"));
        assertTrue(report.contains("18 ms"));
        assertTrue(report.contains("Ho Chi Minh City, VN"));
        assertTrue(report.contains("203.0.113.xxx"));
        assertFalse(report.contains("203.0.113.42"));
    }

    @Test
    public void linkSanitizerStripsTrackersAndDetectsPunycode() {
        String clean = Warp1111LinkSanitizer.sanitizeUrl("https://example.com/post?id=42&utm_source=app&fbclid=xyz");
        assertEquals("https://example.com/post?id=42", clean);
        assertTrue(Warp1111LinkSanitizer.isSuspiciousPhishingUrl("https://xn--pypal-4ve.com/login"));
        assertFalse(Warp1111LinkSanitizer.isSuspiciousPhishingUrl("https://example.com/safe"));
    }
}

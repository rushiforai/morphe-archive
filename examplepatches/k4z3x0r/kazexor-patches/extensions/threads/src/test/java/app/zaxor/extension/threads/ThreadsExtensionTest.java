/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/threads/src/test/java/app/zaxor/extension/threads/ThreadsExtensionTest.java

package app.zaxor.extension.threads;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ThreadsExtensionTest {

    @Before
    public void setUp() {
        ThreadsSettings.clearTestState();
    }

    @Test
    public void floatingPillDefaultsOffAndUnappliedFeaturesStayInactive() {
        assertFalse(ThreadsSettings.isFloatingPillEnabled());
        assertFalse(ThreadsSettings.isApplied(ThreadsPatchFeature.TELEMETRY_SHIELD));
        assertFalse(ThreadsSettings.isActive(ThreadsPatchFeature.TELEMETRY_SHIELD));
        ThreadsSettings.markApplied(ThreadsPatchFeature.TELEMETRY_SHIELD.id);
        assertTrue(ThreadsSettings.isApplied(ThreadsPatchFeature.TELEMETRY_SHIELD));
        assertTrue(ThreadsSettings.isActive(ThreadsPatchFeature.TELEMETRY_SHIELD));
    }

    @Test
    public void linkSanitizerStripsTrackersAndDetectsPunycode() {
        String clean = ThreadsLinkSanitizer.sanitizeUrl("https://example.com/post?id=42&utm_source=app&fbclid=xyz");
        assertEquals("https://example.com/post?id=42", clean);
        assertTrue(ThreadsLinkSanitizer.isSuspiciousPhishingUrl("https://xn--pypal-4ve.com/login"));
        assertFalse(ThreadsLinkSanitizer.isSuspiciousPhishingUrl("https://example.com/safe"));
    }
}

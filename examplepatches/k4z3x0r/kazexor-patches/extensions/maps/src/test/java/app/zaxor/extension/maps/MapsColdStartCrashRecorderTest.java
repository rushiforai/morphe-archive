/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/maps/src/test/java/app/zaxor/extension/maps/MapsColdStartCrashRecorderTest.java
// Java / JUnit 4 / Unit tests for MapsX0RRuntime cold-start AuroraCrashFlightRecorder (Refs #118)

package app.zaxor.extension.maps;

import app.zaxor.aurora.AuroraCrashFlightRecorder;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MapsColdStartCrashRecorderTest {

    @Before
    public void setUp() {
        AuroraCrashFlightRecorder.resetForTests();
    }

    @After
    public void tearDown() {
        AuroraCrashFlightRecorder.resetForTests();
    }

    @Test
    public void formatRedactedCrashTrace_preservesExceptionAndRedactsPii() {
        RuntimeException err = new IllegalStateException(
                "Startup crash for user alice@example.com with token=ya29.secretToken12345");
        String trace = MapsX0RRuntime.formatRedactedCrashTrace("main", err);

        assertTrue(trace.contains("Maps Aurora Cold-Start Crash Trace"));
        assertTrue(trace.contains("Thread: main"));
        assertTrue(trace.contains("IllegalStateException"));
        assertFalse("Email PII must be redacted", trace.contains("alice@example.com"));
        assertFalse("OAuth token must be redacted", trace.contains("ya29.secretToken12345"));
    }

    @Test
    public void recordUncaughtCrash_populatesFlightRecorderSummary() {
        RuntimeException err = new IllegalStateException("Android 11 early startup fault");
        MapsX0RRuntime.recordUncaughtCrash(null, "main", err);

        String appendix = AuroraCrashFlightRecorder.buildFlightRecorderAppendix(false);
        assertTrue(appendix.contains("main"));
        assertTrue(appendix.contains("IllegalStateException"));
        assertTrue(appendix.contains("Android 11 early startup fault"));
    }

    @Test
    public void shouldContainGmsBackgroundSecurityException_matchesDroidGuardAndNeverMain() {
        SecurityException dgErr = new SecurityException(
                "PackageVerificationRslt: not allowed: pkg=com.google.android.apps.maps, sha256=[72a1...]");
        assertTrue(MapsX0RRuntime.shouldContainGmsBackgroundSecurityException("DG", false, dgErr));
        assertFalse("Must never swallow main-thread SecurityExceptions",
                MapsX0RRuntime.shouldContainGmsBackgroundSecurityException("main", true, dgErr));
        assertFalse("Must not swallow unrelated background exceptions",
                MapsX0RRuntime.shouldContainGmsBackgroundSecurityException(
                        "DG", false, new IllegalStateException("other fault")));
    }
}

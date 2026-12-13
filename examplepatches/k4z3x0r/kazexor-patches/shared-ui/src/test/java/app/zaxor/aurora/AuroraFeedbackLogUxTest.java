/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Unit tests for Aurora Feedback & Diagnostic Log UX readiness classification and export guides. */
public class AuroraFeedbackLogUxTest {

    private static AuroraDiagnosticReport.SupportContext makeCtx(String flags, String excerpt) {
        return new AuroraDiagnosticReport.SupportContext(
            "Locket Aurora",
            "com.locket.Locket",
            "2.2.3 (671)",
            "1.135.0",
            101,
            126,
            flags,
            "Android 17",
            37,
            "samsung SM-A556E",
            "arm64-v8a",
            "vi",
            excerpt,
            "2026-12-13T03:00:00Z"
        );
    }

    @Test
    public void assessLogReadinessClassifiesReadyDisabledAndEmptyStates() {
        AuroraDiagnosticReport.LogReadiness ready = AuroraDiagnosticReport.assessLogReadiness(
            null,
            makeCtx("logMode=standard", "line1\nline2\njava.lang.ClassCastException"),
            false
        );
        assertEquals(AuroraDiagnosticReport.LogReadinessState.LOG_READY, ready.state);
        assertEquals(3, ready.lineCount);

        AuroraDiagnosticReport.LogReadiness offByProvider = AuroraDiagnosticReport.assessLogReadiness(
            null,
            makeCtx("active=10/20", ""),
            true
        );
        assertEquals(AuroraDiagnosticReport.LogReadinessState.LOGGING_DISABLED, offByProvider.state);

        AuroraDiagnosticReport.LogReadiness offByFlags = AuroraDiagnosticReport.assessLogReadiness(
            null,
            makeCtx("paused=false, bugLog=off", ""),
            false
        );
        assertEquals(AuroraDiagnosticReport.LogReadinessState.LOGGING_DISABLED, offByFlags.state);

        AuroraDiagnosticReport.LogReadiness noErr = AuroraDiagnosticReport.assessLogReadiness(
            null,
            makeCtx("paused=false, logMode=standard", ""),
            false
        );
        assertEquals(AuroraDiagnosticReport.LogReadinessState.NO_ERROR_YET, noErr.state);
    }

    @Test
    public void feedbackGuideMentionsPublicDownloadsFolderInViEnTr() {
        String vi = AuroraDiagnosticReport.buildFeedbackGuideText(AuroraI18n.LANG_VI, "com.zing.zalo");
        assertTrue(vi.contains("Downloads/KazeXorLogs/"));
        assertTrue(vi.contains("GitHub Issues"));

        String en = AuroraDiagnosticReport.buildFeedbackGuideText(AuroraI18n.LANG_EN, "com.locket.Locket");
        assertTrue(en.contains("Downloads/KazeXorLogs/"));
        assertTrue(en.contains("Why Attach a Clean Log?"));

        String tr = AuroraDiagnosticReport.buildFeedbackGuideText(AuroraI18n.LANG_TR, "com.locket.Locket");
        assertTrue(tr.contains("Downloads/KazeXorLogs/"));
    }

    @Test
    public void supportDiagnosticsProviderDefaultsStayBackwardCompatible() {
        AuroraSupportCenterDialog.SupportDiagnosticsProvider legacy =
            new AuroraSupportCenterDialog.SupportDiagnosticsProvider() {
                @Override public String getNonSensitiveFlagsSummary() { return "active=1/1"; }
                @Override public String getLastErrorExcerpt() { return ""; }
            };
        assertFalse(legacy.isLoggingDisabled());
        assertFalse(legacy.enableLoggingNow(null));
    }
}

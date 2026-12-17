#!/usr/bin/env python3
"""Unit tests for scripts/diagnostic_processor.py (Section 41 crash normalization & grouping)."""
from __future__ import annotations

import json
import pathlib
import sys
import tempfile
import unittest
import zipfile

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))

from diagnostic_processor import (
    aggregate_events,
    extract_exception_records,
    normalize_message,
    parse_aurora_export,
    parse_zaxor_bug_log,
    redact_text,
)


class DiagnosticProcessorTest(unittest.TestCase):
    def test_duplicate_grouping_across_randomized_dex_paths_and_hashes(self) -> None:
        trace_a = (
            "app.morphe.patcher.patch.PatchException: Failed to match the fingerprint: "
            "app.zaxor.patches.zalo.MiniChatLayoutParamsBuilderFingerprint@7d3bcd3\n"
            "\tat app.morphe.patcher.Fingerprint.patchException(Fingerprint.kt:2340)\n"
            "\tat app.zaxor.patches.zalo.ChatHeadsPatchKt.chatHeadsPatch(ChatHeadsPatch.kt:294)\n"
        )
        trace_b = (
            "app.morphe.patcher.patch.PatchException: Failed to match the fingerprint: "
            "app.zaxor.patches.zalo.MiniChatLayoutParamsBuilderFingerprint@4a7db5a\n"
            "\tat app.morphe.patcher.Fingerprint.patchException(Fingerprint.kt:2340)\n"
            "\tat app.zaxor.patches.zalo.ChatHeadsPatchKt.chatHeadsPatch(ChatHeadsPatch.kt:294)\n"
        )
        ra = extract_exception_records(trace_a)
        rb = extract_exception_records(trace_b)
        self.assertEqual(len(ra), 1)
        self.assertEqual(len(rb), 1)
        self.assertEqual(ra[0]["fingerprint"], rb[0]["fingerprint"])

    def test_verify_error_classified_p0_and_normalized(self) -> None:
        log = (
            "process: com.zing.zalo\n"
            "device: HONOR BVL-AN16\n"
            "android: 17 (API 37)\n"
            "app: com.zing.zalo 26.12.01 (261201901)\n"
            "bundle: KazeXor Patches 1.67.0\n"
            "java.lang.VerifyError: Verifier rejected class com.zing.zalo.QuickCommentView: "
            "[0x45B] register v15 has type Reference: wfw (declaration appears in "
            "/data/app/~~abc==/com.zing.zalo-xyz==/base.apk!classes7.dex)\n"
            "\tat com.zing.zalo.ui.zviews.FrameLayoutKeepBtmSheetZaloView.f5(SourceFile:248)\n"
        )
        events = parse_zaxor_bug_log(log, "issue22_log.txt")
        self.assertEqual(len(events), 1)
        self.assertEqual(events[0]["severity"], "P0")
        self.assertEqual(events[0]["app_package"], "com.zing.zalo")
        self.assertEqual(events[0]["bundle_version"], "KazeXor Patches 1.67.0")
        self.assertIn("/data/app/<pkg>/base.apk", events[0]["message"])

    def test_redaction_strips_tokens_and_jwts(self) -> None:
        raw = "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjM0NSJ9.abcdefghij12345 token=ghp_1234567890abcdefghij123456"
        clean = redact_text(raw)
        self.assertNotIn("eyJhbGci", clean)
        self.assertNotIn("ghp_1234567890", clean)
        self.assertIn("[REDACTED]", clean)

    def test_plain_headers_json_and_email_do_not_reach_report(self):
        raw = ('Authorization: Bearer opaque-value\nCookie: sid=first; other=second\n'
               '{"access_token": "sensitive", "email": "alice@example.org"}')
        for secret in ("opaque-value", "first", "second", "sensitive", "alice@"):
            self.assertNotIn(secret, redact_text(raw))
        trace = "bundle: alice@example.org\njava.lang.VerifyError: token=opaque-value\n"
        report = aggregate_events(parse_zaxor_bug_log(trace, "alice@example.org.txt"))
        self.assertNotIn("alice@", json.dumps(report))
        self.assertNotIn("opaque-value", json.dumps(report))

    def test_aurora_zip_export_parsing(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            zp = pathlib.Path(td) / "diag.zip"
            payload = {
                "packageName": "com.chess",
                "bundleVersion": "1.67.0",
                "androidSdk": 36,
                "excerpt": (
                    "java.lang.NoSuchMethodError: No static method readState()Ljava/lang/Object;\n"
                    "\tat com.chess.gamereview.ui.reviewing.c.b(SourceFile:0)\n"
                ),
            }
            with zipfile.ZipFile(zp, "w") as zf:
                zf.writestr("report.json", json.dumps(payload))
            events = parse_aurora_export(zp)
            self.assertEqual(len(events), 1)
            report = aggregate_events(events + events)
            self.assertEqual(report["unique_crash_fingerprints"], 1)
            self.assertEqual(report["recurring_clusters"], 1)
            self.assertEqual(report["clusters"][0]["severity"], "P0")


if __name__ == "__main__":
    unittest.main()

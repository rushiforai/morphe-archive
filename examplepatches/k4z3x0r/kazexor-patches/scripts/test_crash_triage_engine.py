#!/usr/bin/env python3
"""Unit tests for scripts/crash_triage_engine.py and scripts/verify_return_hooks_audit.py."""

from __future__ import annotations

import json
import sys
import tempfile
import time
import unittest
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import crash_triage_engine as cte  # noqa: E402
import verify_return_hooks_audit as vrha  # noqa: E402


class CrashTriageEngineTest(unittest.TestCase):
    def test_verify_error_fingerprint_deduplicates_across_clone_and_stock(self) -> None:
        log_a = (
            "Package: com.zing.zalo\n"
            "java.lang.VerifyError: Verifier rejected class com.zing.zalo.social.controls.QuickCommentView: "
            "void com.zing.zalo.social.controls.QuickCommentView.R6(android.widget.LinearLayout) failed to verify: "
            "void com.zing.zalo.social.controls.QuickCommentView.R6(android.widget.LinearLayout): [0x45B] "
            "register v15 has type Reference: wfw but expected Reference: android.widget.LinearLayout\n"
            "\tat com.zing.zalo.social.controls.QuickCommentView.init(QuickCommentView.java:120)\n"
        )
        log_b = (
            "Package: com.zing.zalo.x0r\n"
            "java.lang.VerifyError: Verifier rejected class com.zing.zalo.social.controls.QuickCommentView: "
            "void com.zing.zalo.social.controls.QuickCommentView.R6(android.widget.LinearLayout) failed to verify: "
            "void com.zing.zalo.social.controls.QuickCommentView.R6(android.widget.LinearLayout): [0x45B] "
            "register v15 has type Reference: wfw but expected Reference: android.widget.LinearLayout\n"
            "\tat com.zing.zalo.social.controls.QuickCommentView.init(QuickCommentView.java:120)\n"
        )
        ev_a = cte.extract_crashes_from_text(log_a, "stock.txt")
        ev_b = cte.extract_crashes_from_text(log_b, "clone.txt")
        self.assertEqual(len(ev_a), 1)
        self.assertEqual(ev_a[0]["severity"], "P0")
        self.assertEqual(ev_a[0]["category"], "verify_error")
        self.assertEqual(ev_a[0]["app"], "Zalo")
        self.assertEqual(ev_a[0]["fingerprint"], ev_b[0]["fingerprint"])
        clusters = cte.cluster_events(ev_a + ev_b)
        self.assertEqual(len(clusters), 1)
        self.assertEqual(clusters[0]["count"], 2)

    def test_redacts_tokens_and_emails_in_normalized_messages(self) -> None:
        raw = (
            "java.lang.IllegalStateException: Auth failed for user@example.com with "
            "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9_secret_token PID=4812\n"
            "\tat app.zaxor.extension.tinder.TinderHooks.check(TinderHooks.java:42)\n"
        )
        ev = cte.extract_crashes_from_text(raw, "auth.txt")[0]
        self.assertNotIn("user@example.com", ev["message"])
        self.assertNotIn("secret_token", ev["message"])
        self.assertIn("<REDACTED_EMAIL>", ev["message"])
        self.assertIn("<REDACTED_TOKEN>", ev["message"])

    def test_loads_zip_and_json_issue_bundles(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            td = Path(tmp)
            zpath = td / "diag_bundle.zip"
            with zipfile.ZipFile(zpath, "w") as zf:
                zf.writestr(
                    "crash.txt",
                    "Package: com.facebook.orca\njava.lang.NullPointerException: boom\n\tat com.facebook.orca.Main.run(Main.java:12)\n",
                )
            zip_events = cte.load_diagnostic_bundle(zpath)
            self.assertEqual(len(zip_events), 1)
            self.assertEqual(zip_events[0]["app"], "Messenger")

            jpath = td / "issues.json"
            jpath.write_text(
                json.dumps(
                    [
                        {
                            "number": 23,
                            "title": "Bug capcut",
                            "body": "Phiên bản ứng dụng này không an toàn. Hãy tải phiên bản mới nhất.",
                            "comments": [],
                        }
                    ]
                ),
                encoding="utf-8",
            )
            issue_events = cte.load_diagnostic_bundle(jpath)
            self.assertEqual(len(issue_events), 1)
            self.assertEqual(issue_events[0]["category"], "security_anti_tamper")
            self.assertEqual(issue_events[0]["app"], "CapCut")

    def test_return_hook_auditor_flags_unguarded_p1_and_allows_guarded(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            td = Path(tmp)
            bad = td / "patches" / "src" / "main" / "kotlin" / "app" / "zaxor" / "patches" / "zalo" / "BadPatch.kt"
            bad.parent.mkdir(parents=True, exist_ok=True)
            bad.write_text(
                """
                val rets = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }
                for (r in rets) {
                    method.addInstructions(r, "invoke-static {p0, p1}, Lfoo/Bar;->baz(Ljava/lang/Object;Ljava/lang/Object;)V")
                }
                """,
                encoding="utf-8",
            )
            rep = vrha.run_audit(td)
            self.assertEqual(rep["unguarded_high_risk"], 1)

            good = td / "patches" / "src" / "main" / "kotlin" / "app" / "zaxor" / "patches" / "zalo" / "BadPatch.kt"
            good.write_text(
                """
                val lpClobbered = insns.any { it.opcode.setsRegister() }
                if (!lpClobbered) {
                    val rets = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }
                    for (r in rets) {
                        method.replaceInstruction(r, "invoke-static/range {p1 .. p1}, Lfoo/Bar;->baz(Ljava/lang/Object;)V")
                    }
                }
                """,
                encoding="utf-8",
            )
            rep2 = vrha.run_audit(td)
            self.assertEqual(rep2["unguarded_high_risk"], 0)
            self.assertEqual(rep2["guarded_safe"], 1)

    def test_crash_triage_resists_redos_zip_bomb_and_corrupt_zip(self) -> None:
        # 1. Linear-time resistance against VERIFY_DETAIL_RE quadratic backtracking attack
        evil = "java.lang.VerifyError: Verifier rejected class Foo: " + ("a" * 12000) + "!\n"
        t0 = time.monotonic()
        evs = cte.extract_crashes_from_text(evil, "redos.txt")
        elapsed_ms = (time.monotonic() - t0) * 1000.0
        self.assertEqual(len(evs), 1)
        self.assertLess(elapsed_ms, 250.0, f"VERIFY_DETAIL_RE took {elapsed_ms:.1f}ms (possible ReDoS)")

        # 2. Corrupt ZIP and oversized ZIP entry must not crash or OOM
        with tempfile.TemporaryDirectory() as tmp:
            td = Path(tmp)
            corrupt = td / "corrupt.zip"
            corrupt.write_bytes(b"not a real zip")
            self.assertEqual(cte.load_diagnostic_bundle(corrupt), [])

            bomb = td / "oversized.zip"
            with zipfile.ZipFile(bomb, "w", compression=zipfile.ZIP_DEFLATED) as zf:
                zf.writestr("huge.txt", "A" * (cte.MAX_ENTRY_BYTES + 1024))
                zf.writestr("small.txt", "java.lang.RuntimeException: ok\n")
            res = cte.load_diagnostic_bundle(bomb)
            self.assertEqual(len(res), 1)
            self.assertEqual(res[0]["exception"], "java.lang.RuntimeException")

    def test_return_hook_auditor_ignores_inline_comment_and_cross_method_bleed(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            td = Path(tmp)
            f = td / "patches" / "src" / "main" / "kotlin" / "app" / "zaxor" / "patches" / "zalo" / "CommentTestPatch.kt"
            f.parent.mkdir(parents=True, exist_ok=True)
            # Inline comment mentioning "clobber" must NOT mark an unguarded hook SAFE
            f.write_text(
                """
                fun hookA() {
                    val rets = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }
                    for (r in rets) {
                        // note: might clobber later
                        method.addInstructions(r, "invoke-static {p0, p1}, Lfoo/Bar;->baz(Ljava/lang/Object;Ljava/lang/Object;)V")
                    }
                }
                """,
                encoding="utf-8",
            )
            rep = vrha.run_audit(td)
            self.assertEqual(rep["unguarded_high_risk"], 1)
            self.assertEqual(rep["findings"][0]["param_regs"], ["p0", "p1"])

            # Cross-method RETURN_VOID must NOT bleed into a separate function's index-0 hook
            f.write_text(
                """
                fun helperReturn() {
                    val rets = insns.indices.filter { insns[it].opcode == Opcode.RETURN_VOID }
                }
                fun hookEntry() {
                    method.addInstructions(
                        0,
                        "invoke-static/range {p0 .. p1}, Lfoo/Bar;->entry(Ljava/lang/Object;Ljava/lang/Object;)V"
                    )
                }
                """,
                encoding="utf-8",
            )
            rep2 = vrha.run_audit(td)
            self.assertEqual(rep2["unguarded_high_risk"], 0)


if __name__ == "__main__":
    unittest.main()

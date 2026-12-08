import json
import sys
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SCRIPTS_DIR = ROOT / "scripts"
if str(SCRIPTS_DIR) not in sys.path:
    sys.path.insert(0, str(SCRIPTS_DIR))

import score_production_benchmark_v40 as scorer  # noqa: E402


def _make_passing_report():
    return {
        "curated": {
            "total": 3000,
            "passed": 2945,
            "failed": 55,
            "categories": {
                "V40_long_spoken_bd": {"total": 1000, "passed": 998},
                "V40_noisy_asr_repairs": {"total": 700, "passed": 685},
                "V40_real_codemix_bd": {"total": 600, "passed": 592},
                "V40_unpunctuated_bd": {"total": 400, "passed": 370},
                "V40_pure_english_guard": {"total": 300, "passed": 300},
            },
        },
        "invariants": {
            "total_checked": 3000,
            "nfc_passed": 3000,
            "nfc_violations": 0,
            "well_formed_passed": 3000,
            "well_formed_violations": 0,
            "idempotent_passed": 3000,
            "idempotent_violations": 0,
        },
        "latency_ms": {"samples": 3000, "mean": 0.42, "p95": 1.15, "max": 8.4},
        "failures": [],
    }


class TestScoreProductionBenchmarkV40(unittest.TestCase):
    def test_real_dataset_validates_zero_errors(self):
        cases = [obj for _, obj in scorer.load_jsonl(scorer.DEFAULT_BENCHMARK)]
        eval_items = [obj for _, obj in scorer.load_jsonl(scorer.DEFAULT_EVAL)]
        errors = scorer.validate_benchmark(cases, eval_items)
        self.assertEqual(errors, [])
        self.assertEqual(len(cases), 3000)

    def test_all_10_gates_pass_on_clean_report(self):
        gates = scorer.evaluate_gates(_make_passing_report())
        self.assertEqual(len(gates), 10)
        self.assertTrue(all(g.passed for g in gates), [(g.gate_id, g.detail) for g in gates if not g.passed])

    def test_single_pure_english_fp_fails_gate(self):
        rep = _make_passing_report()
        rep["curated"]["categories"]["V40_pure_english_guard"]["passed"] = 299
        gates = {g.gate_id: g for g in scorer.evaluate_gates(rep)}
        self.assertFalse(gates["G02_pure_english_zero_fp"].passed)

    def test_idempotency_violation_fails_gate(self):
        rep = _make_passing_report()
        rep["invariants"]["idempotent_passed"] = 2999
        rep["invariants"]["idempotent_violations"] = 1
        gates = {g.gate_id: g for g in scorer.evaluate_gates(rep)}
        self.assertFalse(gates["G09_pipeline_idempotency_100pct"].passed)

    def test_latency_regression_fails_gate(self):
        rep = _make_passing_report()
        rep["latency_ms"]["p95"] = 9.5
        gates = {g.gate_id: g for g in scorer.evaluate_gates(rep)}
        self.assertFalse(gates["G10_latency_sla"].passed)

    def test_cli_report_mode_end_to_end(self):
        with tempfile.TemporaryDirectory() as tmp:
            rp = Path(tmp) / "v40.json"
            rp.write_text(json.dumps(_make_passing_report()), encoding="utf-8")
            rc = scorer.main(["--report", str(rp), "--json"])
            self.assertEqual(rc, 0)


if __name__ == "__main__":
    unittest.main()

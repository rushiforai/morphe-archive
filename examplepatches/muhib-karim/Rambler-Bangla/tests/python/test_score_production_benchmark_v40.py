import contextlib
import copy
import io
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
        "error_metrics": {
            "scored_cases": 300,
            "raw_word_errors": 0,
            "raw_ref_words": 2400,
            "raw_wer": 0.0,
            "raw_char_errors": 0,
            "raw_ref_chars": 14000,
            "raw_cer": 0.0,
            "norm_word_errors": 0,
            "norm_ref_words": 2400,
            "norm_wer": 0.0,
            "norm_char_errors": 0,
            "norm_ref_chars": 13900,
            "norm_cer": 0.0,
        },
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

    def test_incomplete_evaluation_count_fails_g01(self):
        rep = _make_passing_report()
        rep["curated"]["total"] = 2999
        gates = {g.gate_id: g for g in scorer.evaluate_gates(rep)}
        self.assertFalse(gates["G01_v40_3000_evaluated"].passed)

    def test_single_pure_english_fp_fails_gate(self):
        rep = _make_passing_report()
        rep["curated"]["categories"]["V40_pure_english_guard"]["passed"] = 299
        gates = {g.gate_id: g for g in scorer.evaluate_gates(rep)}
        self.assertFalse(gates["G02_pure_english_zero_fp"].passed)

    def test_long_spoken_bd_threshold_boundary_g03(self):
        rep_ok = _make_passing_report()
        rep_ok["curated"]["categories"]["V40_long_spoken_bd"]["passed"] = 990
        self.assertTrue({g.gate_id: g.passed for g in scorer.evaluate_gates(rep_ok)}["G03_long_spoken_bd_preservation"])

        rep_fail = _make_passing_report()
        rep_fail["curated"]["categories"]["V40_long_spoken_bd"]["passed"] = 989
        self.assertFalse({g.gate_id: g.passed for g in scorer.evaluate_gates(rep_fail)}["G03_long_spoken_bd_preservation"])

    def test_noisy_asr_repair_threshold_boundary_g04(self):
        rep_ok = _make_passing_report()
        rep_ok["curated"]["categories"]["V40_noisy_asr_repairs"]["passed"] = 630
        self.assertTrue({g.gate_id: g.passed for g in scorer.evaluate_gates(rep_ok)}["G04_noisy_asr_repair_rate"])

        rep_fail = _make_passing_report()
        rep_fail["curated"]["categories"]["V40_noisy_asr_repairs"]["passed"] = 629
        self.assertFalse({g.gate_id: g.passed for g in scorer.evaluate_gates(rep_fail)}["G04_noisy_asr_repair_rate"])

    def test_real_codemix_threshold_boundary_g05(self):
        rep_ok = _make_passing_report()
        rep_ok["curated"]["categories"]["V40_real_codemix_bd"]["passed"] = 570
        self.assertTrue({g.gate_id: g.passed for g in scorer.evaluate_gates(rep_ok)}["G05_real_codemix_preservation"])

        rep_fail = _make_passing_report()
        rep_fail["curated"]["categories"]["V40_real_codemix_bd"]["passed"] = 569
        self.assertFalse({g.gate_id: g.passed for g in scorer.evaluate_gates(rep_fail)}["G05_real_codemix_preservation"])

    def test_unpunctuated_bd_threshold_boundary_g06(self):
        rep_ok = _make_passing_report()
        rep_ok["curated"]["categories"]["V40_unpunctuated_bd"]["passed"] = 320
        self.assertTrue({g.gate_id: g.passed for g in scorer.evaluate_gates(rep_ok)}["G06_unpunctuated_bd_accuracy"])

        rep_fail = _make_passing_report()
        rep_fail["curated"]["categories"]["V40_unpunctuated_bd"]["passed"] = 319
        self.assertFalse({g.gate_id: g.passed for g in scorer.evaluate_gates(rep_fail)}["G06_unpunctuated_bd_accuracy"])

    def test_nfc_violation_fails_g07(self):
        rep = _make_passing_report()
        rep["invariants"]["nfc_passed"] = 2999
        rep["invariants"]["nfc_violations"] = 1
        gates = {g.gate_id: g for g in scorer.evaluate_gates(rep)}
        self.assertFalse(gates["G07_unicode_nfc_100pct"].passed)
        self.assertTrue(gates["G08_grapheme_well_formed_100pct"].passed)
        self.assertTrue(gates["G09_pipeline_idempotency_100pct"].passed)

    def test_well_formed_violation_fails_g08(self):
        rep = _make_passing_report()
        rep["invariants"]["well_formed_passed"] = 2999
        rep["invariants"]["well_formed_violations"] = 1
        gates = {g.gate_id: g for g in scorer.evaluate_gates(rep)}
        self.assertFalse(gates["G08_grapheme_well_formed_100pct"].passed)
        self.assertTrue(gates["G07_unicode_nfc_100pct"].passed)
        self.assertTrue(gates["G09_pipeline_idempotency_100pct"].passed)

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

    def test_latency_sla_exact_boundaries_g10(self):
        rep = _make_passing_report()
        rep["latency_ms"]["mean"] = scorer.MAX_MEAN_LATENCY_MS
        rep["latency_ms"]["p95"] = scorer.MAX_P95_LATENCY_MS
        rep["latency_ms"]["max"] = scorer.MAX_SINGLE_LATENCY_MS
        self.assertTrue({g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}["G10_latency_sla"])

        for field, bad_val in (
            ("mean", scorer.MAX_MEAN_LATENCY_MS + 0.001),
            ("p95", scorer.MAX_P95_LATENCY_MS + 0.001),
            ("max", scorer.MAX_SINGLE_LATENCY_MS + 0.001),
            ("samples", scorer.EXPECTED_TOTAL - 1),
        ):
            bad_rep = _make_passing_report()
            bad_rep["latency_ms"][field] = bad_val
            self.assertFalse(
                {g.gate_id: g.passed for g in scorer.evaluate_gates(bad_rep)}["G10_latency_sla"],
                f"expected G10 failure for {field}={bad_val}",
            )

    def test_cli_report_mode_end_to_end(self):
        with tempfile.TemporaryDirectory() as tmp:
            rp = Path(tmp) / "v40.json"
            rp.write_text(json.dumps(_make_passing_report()), encoding="utf-8")
            buf = io.StringIO()
            with contextlib.redirect_stdout(buf):
                rc = scorer.main(["--report", str(rp), "--json"])
            self.assertEqual(rc, 0)
            payload = json.loads(buf.getvalue())
            self.assertEqual(payload["status"], "PASS")
            self.assertEqual(payload["schema_errors"], [])
            self.assertEqual(len(payload["gates"]), 10)
            self.assertTrue(all(g["passed"] for g in payload["gates"]))
            self.assertIn("error_metrics", payload)
            self.assertEqual(payload["error_metrics"]["scored_cases"], 300)

            text_buf = io.StringIO()
            with contextlib.redirect_stdout(text_buf):
                rc_text = scorer.main(["--report", str(rp)])
            self.assertEqual(rc_text, 0)
            self.assertIn("ERROR METRICS (300 exact-reference cases):", text_buf.getvalue())

    def test_cli_failing_report_exits_nonzero(self):
        with tempfile.TemporaryDirectory() as tmp:
            rep = _make_passing_report()
            rep["curated"]["categories"]["V40_pure_english_guard"]["passed"] = 299
            rep["failures"] = [{
                "id": "v40-en-0001",
                "category": "V40_pure_english_guard",
                "mode": "mixed",
                "reason": "exact mismatch",
                "input": "Please schedule the meeting tomorrow",
                "actual": "প্লিজ schedule the meeting tomorrow",
            }]
            rp = Path(tmp) / "v40_fail.json"
            rp.write_text(json.dumps(rep), encoding="utf-8")

            json_buf = io.StringIO()
            with contextlib.redirect_stdout(json_buf):
                rc_json = scorer.main(["--report", str(rp), "--json"])
            self.assertEqual(rc_json, 1)
            payload = json.loads(json_buf.getvalue())
            self.assertEqual(payload["status"], "FAIL")
            by_id = {g["id"]: g["passed"] for g in payload["gates"]}
            self.assertFalse(by_id["G02_pure_english_zero_fp"])

            text_buf = io.StringIO()
            with contextlib.redirect_stdout(text_buf):
                rc_text = scorer.main(["--report", str(rp)])
            self.assertEqual(rc_text, 1)
            text_out = text_buf.getvalue()
            self.assertIn("PRODUCTION_BENCHMARK_V40 status=FAIL", text_out)
            self.assertIn("SAMPLE FAILING CASES (1 total", text_out)


class SchemaValidationRejectionV40Tests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.base_cases = [obj for _, obj in scorer.load_jsonl(scorer.DEFAULT_BENCHMARK)]

    def _clone_cases(self, *indices):
        cases = list(self.base_cases)
        for idx in indices:
            cases[idx] = copy.deepcopy(cases[idx])
        return cases

    def test_duplicate_id_and_mode_input_rejected(self):
        cases = self._clone_cases(1)
        cases[1]["id"] = cases[0]["id"]
        errors = scorer.validate_benchmark(cases)
        self.assertTrue(any("duplicate id" in e for e in errors), errors)

        cases_dup_inp = self._clone_cases(1)
        cases_dup_inp[1]["mode"] = cases_dup_inp[0]["mode"]
        cases_dup_inp[1]["input"] = cases_dup_inp[0]["input"]
        errors_dup = scorer.validate_benchmark(cases_dup_inp)
        self.assertTrue(any("duplicate (mode, input)" in e for e in errors_dup), errors_dup)

    def test_non_nfc_text_rejected(self):
        cases_inp = self._clone_cases(0)
        cases_inp[0]["input"] = "বা\u09dcি"
        errors_inp = scorer.validate_benchmark(cases_inp)
        self.assertTrue(any("input is not Unicode NFC" in e for e in errors_inp), errors_inp)

        cases_exp = self._clone_cases(0)
        cases_exp[0]["expected_exact"] = "বা\u09dcি"
        errors_exp = scorer.validate_benchmark(cases_exp)
        self.assertTrue(any("expected_exact is not Unicode NFC" in e for e in errors_exp), errors_exp)

    def test_malformed_bengali_rejected(self):
        self.assertTrue(scorer.is_well_formed_bengali("বাংলা ভাষায় কথা বলছি।"))
        self.assertFalse(scorer.is_well_formed_bengali("\u09beবাংলা"))
        self.assertFalse(scorer.is_well_formed_bengali("বা\u09dc\u09bcি"))
        self.assertFalse(scorer.is_well_formed_bengali("ব\u09cd\u09dfাপার"))
        self.assertFalse(scorer.is_well_formed_bengali("ব\u09cd\u09af\u09bcাপার"))
        self.assertFalse(scorer.is_well_formed_bengali("বাংলা\u09cd "))

        cases = self._clone_cases(0)
        cases[0]["input"] = "\u09beবাংলা"
        errors = scorer.validate_benchmark(cases)
        self.assertTrue(any("well-formedness" in e for e in errors), errors)

    def test_bangla_eval_leakage_overlap_rejected(self):
        cases = self._clone_cases(0)
        eval_items = [{"id": "bn-leak-01", "lang": "bn", "say": cases[0]["input"]}]
        errors = scorer.validate_benchmark(cases, eval_items)
        self.assertTrue(any("bangla_eval.jsonl" in e for e in errors), errors)

    def test_boolean_and_out_of_range_min_word_ratio_rejected(self):
        for bad_ratio in (True, False, 0.49, 1.01):
            cases = self._clone_cases(0)
            cases[0]["min_word_ratio"] = bad_ratio
            errors = scorer.validate_benchmark(cases)
            self.assertTrue(
                any("min_word_ratio" in e for e in errors),
                f"expected min_word_ratio error for {bad_ratio!r}, got {errors}",
            )

    def test_missing_extra_fields_and_invalid_category_or_mode_rejected(self):
        cases = self._clone_cases(0, 1, 2, 3)
        del cases[0]["must_contain"]
        cases[1]["extra_field"] = "unexpected"
        cases[2]["category"] = "V40_nonexistent_category"
        cases[3]["mode"] = "invalid_mode"
        errors = scorer.validate_benchmark(cases)
        self.assertTrue(any("missing fields" in e for e in errors), errors)
        self.assertTrue(any("unexpected fields" in e for e in errors), errors)
        self.assertTrue(any("unknown category" in e for e in errors), errors)
        self.assertTrue(any("invalid mode" in e for e in errors), errors)


if __name__ == "__main__":
    unittest.main()

"""Unit tests for scripts/score_production_benchmark_v40.py."""
import json, tempfile, unittest
from pathlib import Path
from unittest import mock
import _test_support as ts

scorer = ts.load_module("score_production_benchmark_v40", "scripts/score_production_benchmark_v40.py")


def _make_passing_report():
    return {
        "curated": {"total": 3000, "passed": 2945, "failed": 55, "categories": {
            "V40_long_spoken_bd": {"total": 1000, "passed": 998}, "V40_noisy_asr_repairs": {"total": 700, "passed": 685},
            "V40_real_codemix_bd": {"total": 600, "passed": 592}, "V40_unpunctuated_bd": {"total": 400, "passed": 370}, "V40_pure_english_guard": {"total": 300, "passed": 300}}},
        "invariants": {"total_checked": 3000, "nfc_passed": 3000, "nfc_violations": 0, "well_formed_passed": 3000, "well_formed_violations": 0, "idempotent_passed": 3000, "idempotent_violations": 0},
        "latency_ms": {"samples": 3000, "mean": 0.42, "p95": 1.15, "max": 8.4},
        "error_metrics": {"scored_cases": 300, "raw_word_errors": 0, "raw_ref_words": 2400, "raw_wer": 0.0, "raw_char_errors": 0, "raw_ref_chars": 14000, "raw_cer": 0.0,
                          "norm_word_errors": 0, "norm_ref_words": 2400, "norm_wer": 0.0, "norm_char_errors": 0, "norm_ref_chars": 13900, "norm_cer": 0.0},
        "failures": [],
    }


_gmap = lambda rep: {g.gate_id: g for g in scorer.evaluate_gates(rep)}


class TestScoreProductionBenchmarkV40(unittest.TestCase):
    def test_real_dataset_validates_zero_errors(self):
        cases = ts.load_jsonl_dicts("tests/dictation/production_benchmark_v40_real_asr.jsonl")
        self.assertEqual(scorer.validate_benchmark(cases, ts.load_jsonl_dicts("tests/dictation/bangla_eval.jsonl")), [])
        self.assertEqual(len(cases), 3000)

    def test_all_10_gates_pass_on_clean_report(self):
        gates = scorer.evaluate_gates(_make_passing_report())
        self.assertEqual(len(gates), 10)
        self.assertTrue(all(g.passed for g in gates), [(g.gate_id, g.detail) for g in gates if not g.passed])

    def test_incomplete_evaluation_count_fails_g01(self):
        rep = _make_passing_report(); rep["curated"]["total"] = 2999
        self.assertFalse(_gmap(rep)["G01_v40_3000_evaluated"].passed)

    def test_single_pure_english_fp_fails_gate(self):
        rep = _make_passing_report(); rep["curated"]["categories"]["V40_pure_english_guard"]["passed"] = 299
        self.assertFalse(_gmap(rep)["G02_pure_english_zero_fp"].passed)

    def _bound(self, cat, gid, ok_v):
        for v, exp in ((ok_v, True), (ok_v - 1, False)):
            rep = _make_passing_report(); rep["curated"]["categories"][cat]["passed"] = v
            self.assertEqual(_gmap(rep)[gid].passed, exp)

    def test_long_spoken_bd_threshold_boundary_g03(self): self._bound("V40_long_spoken_bd", "G03_long_spoken_bd_preservation", 990)
    def test_noisy_asr_repair_threshold_boundary_g04(self): self._bound("V40_noisy_asr_repairs", "G04_noisy_asr_repair_rate", 630)
    def test_real_codemix_threshold_boundary_g05(self): self._bound("V40_real_codemix_bd", "G05_real_codemix_preservation", 570)
    def test_unpunctuated_bd_threshold_boundary_g06(self): self._bound("V40_unpunctuated_bd", "G06_unpunctuated_bd_accuracy", 320)

    def test_nfc_violation_fails_g07(self):
        rep = _make_passing_report(); rep["invariants"].update(nfc_passed=2999, nfc_violations=1); g = _gmap(rep)
        self.assertFalse(g["G07_unicode_nfc_100pct"].passed); self.assertTrue(g["G08_grapheme_well_formed_100pct"].passed and g["G09_pipeline_idempotency_100pct"].passed)

    def test_well_formed_violation_fails_g08(self):
        rep = _make_passing_report(); rep["invariants"].update(well_formed_passed=2999, well_formed_violations=1); g = _gmap(rep)
        self.assertFalse(g["G08_grapheme_well_formed_100pct"].passed); self.assertTrue(g["G07_unicode_nfc_100pct"].passed and g["G09_pipeline_idempotency_100pct"].passed)

    def test_idempotency_violation_fails_gate(self):
        rep = _make_passing_report(); rep["invariants"].update(idempotent_passed=2999, idempotent_violations=1)
        self.assertFalse(_gmap(rep)["G09_pipeline_idempotency_100pct"].passed)

    def test_latency_regression_fails_gate(self):
        rep = _make_passing_report(); rep["latency_ms"]["p95"] = 9.5
        self.assertFalse(_gmap(rep)["G10_latency_sla"].passed)

    def test_latency_sla_exact_boundaries_g10(self):
        rep = _make_passing_report(); rep["latency_ms"].update(mean=scorer.MAX_MEAN_LATENCY_MS, p95=scorer.MAX_P95_LATENCY_MS, max=scorer.MAX_SINGLE_LATENCY_MS)
        self.assertTrue(_gmap(rep)["G10_latency_sla"].passed)
        for field, val in (("mean", scorer.MAX_MEAN_LATENCY_MS + 0.001), ("p95", scorer.MAX_P95_LATENCY_MS + 0.001), ("max", scorer.MAX_SINGLE_LATENCY_MS + 0.001), ("samples", scorer.EXPECTED_TOTAL - 1)):
            bad = _make_passing_report(); bad["latency_ms"][field] = val
            self.assertFalse(_gmap(bad)["G10_latency_sla"].passed, f"expected G10 failure for {field}={val}")

    def test_cli_report_mode_end_to_end(self):
        with tempfile.TemporaryDirectory() as tmp:
            rp = Path(tmp) / "v40.json"; rp.write_text(json.dumps(_make_passing_report()), encoding="utf-8")
            with mock.patch.multiple(scorer, load_jsonl=lambda *a: [], validate_benchmark=lambda *a: []):
                rc, out, _ = ts.run_inproc(scorer.main, ["--report", str(rp), "--json"])
                rc_t, txt, _ = ts.run_inproc(scorer.main, ["--report", str(rp)])
            p = json.loads(out)
            self.assertEqual((rc, p["status"], p["schema_errors"], len(p["gates"]), p["error_metrics"]["scored_cases"]), (0, "PASS", [], 10, 300))
            self.assertTrue(all(g["passed"] for g in p["gates"]))
            self.assertEqual(rc_t, 0); self.assertIn("ERROR METRICS (300 exact-reference cases):", txt)

    def test_cli_failing_report_exits_nonzero(self):
        with tempfile.TemporaryDirectory() as tmp:
            rep = _make_passing_report(); rep["curated"]["categories"]["V40_pure_english_guard"]["passed"] = 299
            rep["failures"] = [{"id": "v40-en-0001", "category": "V40_pure_english_guard", "mode": "mixed", "reason": "exact mismatch", "input": "Please schedule the meeting tomorrow", "actual": "প্লিজ schedule the meeting tomorrow"}]
            rp = Path(tmp) / "v40_fail.json"; rp.write_text(json.dumps(rep), encoding="utf-8")
            with mock.patch.multiple(scorer, load_jsonl=lambda *a: [], validate_benchmark=lambda *a: []):
                rc_j, out_j, _ = ts.run_inproc(scorer.main, ["--report", str(rp), "--json"])
                rc_t, out_t, _ = ts.run_inproc(scorer.main, ["--report", str(rp)])
            p = json.loads(out_j)
            self.assertEqual((rc_j, p["status"]), (1, "FAIL"))
            self.assertFalse({g["id"]: g["passed"] for g in p["gates"]}["G02_pure_english_zero_fp"])
            self.assertEqual(rc_t, 1); self.assertIn("PRODUCTION_BENCHMARK_V40 status=FAIL", out_t); self.assertIn("SAMPLE FAILING CASES (1 total", out_t)


class SchemaValidationRejectionV40Tests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.base_cases = ts.load_jsonl_dicts("tests/dictation/production_benchmark_v40_real_asr.jsonl")

    def test_duplicate_id_and_mode_input_rejected(self):
        ts.check_dup_id(self, scorer, self.base_cases); ts.check_dup_mode_input(self, scorer, self.base_cases)

    def test_non_nfc_text_rejected(self):
        for k, msg in (("input", "input is not Unicode NFC"), ("expected_exact", "expected_exact is not Unicode NFC")):
            c = ts.clone_slice(self.base_cases, 4); c[0][k] = "বা\u09dcি"
            self.assertTrue(any(msg in e for e in scorer.validate_benchmark(c)))

    def test_malformed_bengali_rejected(self):
        self.assertTrue(scorer.is_well_formed_bengali("বাংলা ভাষায় কথা বলছি।"))
        for bad in ("\u09beবাংলা", "বা\u09dc\u09bcি", "ব\u09cd\u09dfাপার", "ব\u09cd\u09af\u09bcাপার", "বাংলা\u09cd "):
            self.assertFalse(scorer.is_well_formed_bengali(bad))
        c = ts.clone_slice(self.base_cases, 4); c[0]["input"] = "\u09beবাংলা"
        self.assertTrue(any("well-formedness" in e for e in scorer.validate_benchmark(c)))

    def test_bangla_eval_leakage_overlap_rejected(self):
        ts.check_eval_overlap(self, scorer, self.base_cases, "input", "bangla_eval.jsonl")

    def test_boolean_and_out_of_range_min_word_ratio_rejected(self):
        for bad_ratio in (True, False, 0.49, 1.01):
            c = ts.clone_slice(self.base_cases, 4); c[0]["min_word_ratio"] = bad_ratio
            self.assertTrue(any("min_word_ratio" in e for e in scorer.validate_benchmark(c)))

    def test_missing_extra_fields_and_invalid_category_or_mode_rejected(self):
        c = ts.clone_slice(self.base_cases, 4)
        del c[0]["must_contain"]; c[1]["extra_field"] = "unexpected"; c[2]["category"] = "V40_nonexistent_category"; c[3]["mode"] = "invalid_mode"
        errors = scorer.validate_benchmark(c)
        for msg in ("missing fields", "unexpected fields", "unknown category", "invalid mode"):
            self.assertTrue(any(msg in e for e in errors), errors)


if __name__ == "__main__":
    unittest.main()

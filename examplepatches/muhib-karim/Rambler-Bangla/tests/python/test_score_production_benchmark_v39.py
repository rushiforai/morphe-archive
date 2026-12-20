"""Unit tests for scripts/score_production_benchmark_v39.py and tests/dictation/production_benchmark_v39_spoken_bd.jsonl."""
import json, tempfile, unittest
from pathlib import Path
import _test_support as ts

SCRIPT = ts.ROOT / "scripts/score_production_benchmark_v39.py"
scorer = ts.load_module("score_production_benchmark_v39", "scripts/score_production_benchmark_v39.py")


def make_passing_report():
    return {
        "schema_version": 1, "benchmark_version": "39.0.0",
        "curated": {"total": 120, "passed": 120, "failed": 0, "categories": {c: {"total": n, "passed": n, "failed": 0} for c, n in scorer.EXPECTED_CATEGORY_COUNTS.items()}},
        "invariants": {"total_checked": 120, "nfc_passed": 120, "nfc_violations": 0, "well_formed_passed": 120, "well_formed_violations": 0, "idempotent_passed": 120, "idempotent_violations": 0},
        "latency_ms": {"samples": 120, "mean": 0.35, "p50": 0.25, "p95": 1.10, "p99": 2.40, "max": 6.50},
        "error_metrics": {"scored_cases": 120, "raw_word_errors": 0, "raw_ref_words": 720, "raw_wer": 0.0, "raw_char_errors": 0, "raw_ref_chars": 4100, "raw_cer": 0.0,
                          "norm_word_errors": 0, "norm_ref_words": 710, "norm_wer": 0.0, "norm_char_errors": 0, "norm_ref_chars": 4050, "norm_cer": 0.0},
        "failures": [],
    }


class ShippedV39BenchmarkDatasetTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.cases = ts.load_jsonl_dicts("tests/dictation/production_benchmark_v39_spoken_bd.jsonl")
        cls.eval_items = ts.load_jsonl_dicts("tests/dictation/bangla_eval.jsonl")

    def test_shipped_benchmark_passes_full_schema_and_leakage_validation(self):
        errors = scorer.validate_benchmark(self.cases, self.eval_items)
        self.assertEqual(errors, [], "\n".join(errors[:20]))

    def test_shipped_benchmark_has_exact_120_cases_and_5_category_counts(self):
        self.assertEqual(len(self.cases), 120)
        counts = {}
        for case in self.cases: counts[case["category"]] = counts.get(case["category"], 0) + 1
        self.assertEqual(counts, scorer.EXPECTED_CATEGORY_COUNTS)

    def test_shipped_benchmark_hyphen_and_zero_fp_splits(self):
        hy = [c for c in self.cases if c["category"] == "bangla_only_hyphen_join"]
        self.assertGreaterEqual(sum(1 for c in hy if c["mode"] == "pure_bn" and c["input"] != c["expected"]), 4)
        self.assertGreaterEqual(sum(1 for c in hy if c["mode"] == "pure_bn" and c["input"] == c["expected"]), 1)
        self.assertGreaterEqual(sum(1 for c in hy if c["mode"] == "mixed" and c["input"] == c["expected"]), 2)
        zfp = [c for c in self.cases if c["category"] == "zero_fp_negative_guards"]
        self.assertEqual(len(zfp), 20)
        for c in zfp: self.assertTrue(c["exact"]); self.assertEqual(c["input"], c["expected"])

    def test_shipped_benchmark_includes_key_v39_spoken_bd_markers(self):
        all_inputs = "\n".join(c["input"] for c in self.cases)
        for marker in ("pretty accurate", "YouTube-এর", "autonomously", "অ্যাকুরাতে", "কনভেরসেতিওন", "পদকুস্ত",
                       "আউতনমৌসল্য", "এটারে", "খাইতে পায় না", "বুঝতেসে", "বাংলা-ইংলিশ", "project-টা", "এখান থেকে", "প্রীতি ম্যাচ"):
            self.assertIn(marker, all_inputs, f"missing required v39 marker: {marker}")


class SchemaValidationRejectionV39Tests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.base_cases = ts.load_jsonl_dicts("tests/dictation/production_benchmark_v39_spoken_bd.jsonl")

    def test_duplicate_id_is_rejected(self): ts.check_dup_id(self, scorer, self.base_cases)
    def test_duplicate_mode_input_is_rejected(self): ts.check_dup_mode_input(self, scorer, self.base_cases)

    def test_overlap_with_bangla_eval_input_and_expected_rejected(self):
        ts.check_eval_overlap(self, scorer, self.base_cases, "input", "input leaks/overlaps")
        ts.check_eval_overlap(self, scorer, self.base_cases, "expected", "expected leaks/overlaps")

    def test_missing_or_extra_fields_and_invalid_category_or_mode_rejected(self):
        c = ts.clone_slice(self.base_cases, 4)
        del c[0]["must_contain"]; c[1]["extra_field"] = "nope"; c[2]["category"] = "nonexistent_cat"; c[3]["mode"] = "invalid_mode"
        errors = scorer.validate_benchmark(c)
        for msg in ("missing fields", "unexpected fields", "unknown category", "invalid mode"): self.assertTrue(any(msg in e for e in errors), errors)

    def test_vacuous_non_exact_case_is_rejected(self): ts.check_vacuous_non_exact(self, scorer, self.base_cases)
    def test_non_nfc_and_malformed_bengali_are_rejected(self): ts.check_malformed_bengali(self, scorer, self.base_cases)

    def test_category_invariants_are_enforced(self):
        en_c = dict(next(c for c in self.base_cases if c["category"] == "en_loan_bangla_kbd")); en_c.update(expected=en_c["input"], must_contain=[], must_not_contain=[], mode="mixed")
        rb_c = dict(next(c for c in self.base_cases if c["category"] == "rblr_llm_garbled_repair")); rb_c.update(expected=rb_c["input"], must_contain=[], must_not_contain=[])
        hy_c = dict(next(c for c in self.base_cases if c["category"] == "bangla_only_hyphen_join" and c["mode"] == "mixed")); hy_c.update(expected="পরিবর্তিত বাক্য।", must_contain=[])
        zfp_c = dict(next(c for c in self.base_cases if c["category"] == "zero_fp_negative_guards")); zfp_c["exact"] = False
        errors = scorer.validate_benchmark([en_c, rb_c, hy_c, zfp_c])
        for msg in ("en_loan_bangla_kbd must use mode 'pure_bn'", "en_loan_bangla_kbd must transliterate input",
                    "rblr_llm_garbled_repair must repair garbled input", "mixed-mode hyphen case must preserve", "zero_fp_negative_guards must preserve input"):
            self.assertTrue(any(msg in e for e in errors), errors)


class ProductionGatesV39Tests(unittest.TestCase):
    _by_id = staticmethod(lambda rep: {g.gate_id: g.passed for g in scorer.evaluate_gates(rep)})

    def test_all_10_gates_pass_on_green_report(self):
        gates = scorer.evaluate_gates(make_passing_report())
        self.assertEqual(len(gates), 10); self.assertTrue(all(g.passed for g in gates))

    def test_each_accuracy_and_invariant_gate_trips_on_regression(self):
        for cat, gid in (("en_loan_bangla_kbd", "G03_en_loan_bangla_kbd_100pct"), ("rblr_llm_garbled_repair", "G04_rblr_llm_garbled_repair_100pct"),
                         ("spoken_bd_colloquial", "G05_spoken_bd_colloquial_100pct"), ("bangla_only_hyphen_join", "G06_bangla_only_hyphen_join_100pct"),
                         ("zero_fp_negative_guards", "G07_zero_fp_negative_guards")):
            rep = make_passing_report()
            rep["curated"]["passed"] -= 1; rep["curated"]["failed"] += 1
            rep["curated"]["categories"][cat]["passed"] -= 1; rep["curated"]["categories"][cat]["failed"] += 1
            b = self._by_id(rep)
            self.assertFalse(b["G01_v39_overall_120_pass"] or b["G02_all_5_categories_100pct"] or b[gid], cat)
        for key, fail_g, ok_g in (("nfc", "G08_unicode_nfc_and_well_formed", "G09_pipeline_idempotency"),
                                  ("well_formed", "G08_unicode_nfc_and_well_formed", "G09_pipeline_idempotency"),
                                  ("idempotent", "G09_pipeline_idempotency", "G08_unicode_nfc_and_well_formed")):
            rep = make_passing_report(); rep["invariants"][key + "_passed"] = 119; rep["invariants"][key + "_violations"] = 1
            b = self._by_id(rep); self.assertFalse(b[fail_g]); self.assertTrue(b[ok_g])

    def test_latency_sla_gate_exact_boundaries(self):
        rep = make_passing_report(); rep["latency_ms"].update(mean=2.0, p95=5.0, max=50.0)
        self.assertTrue(self._by_id(rep)["G10_latency_sla"])
        for field, val in (("mean", 2.001), ("p95", 5.001), ("max", 50.001), ("samples", 119)):
            bad = make_passing_report(); bad["latency_ms"][field] = val
            self.assertFalse(self._by_id(bad)["G10_latency_sla"])

    def test_cli_validate_only_report_modes_and_error_exits(self):
        proc = ts.run_subproc(SCRIPT, "--validate-only")
        self.assertEqual(proc.returncode, 0, proc.stdout + proc.stderr)
        self.assertIn("PRODUCTION_BENCHMARK_V39 status=PASS schema_errors=0", proc.stdout)
        with tempfile.TemporaryDirectory() as tmp:
            td = Path(tmp); pass_p = td / "pass.json"; pass_p.write_text(json.dumps(make_passing_report()), encoding="utf-8")
            rc_j, out_j, _ = ts.run_inproc(scorer.main, ["--report", str(pass_p), "--json"])
            p = json.loads(out_j)
            self.assertEqual((rc_j, p["status"], p["schema_errors"], len(p["gates"]), p["error_metrics"]["scored_cases"]), (0, "PASS", [], 10, 120))
            self.assertTrue(all(g["passed"] for g in p["gates"]))
            rc_t, out_t, _ = ts.run_inproc(scorer.main, ["--report", str(pass_p)])
            self.assertEqual(rc_t, 0); self.assertIn("ERROR METRICS (120 exact-reference cases):", out_t); self.assertIn("PRODUCTION_BENCHMARK_V39 status=PASS schema_errors=0 gates=10/10", out_t)
            failing = make_passing_report(); failing["curated"].update(passed=119, failed=1)
            failing["curated"]["categories"]["zero_fp_negative_guards"].update(passed=19, failed=1)
            failing["failures"] = [{"id": "v39-zfp-01", "category": "zero_fp_negative_guards", "mode": "pure_bn", "reason": "exact mismatch", "input": "বার্থডে", "expected": "বার্থডে", "actual": "বার্থডেই"}]
            fail_p = td / "fail.json"; fail_p.write_text(json.dumps(failing), encoding="utf-8")
            rc_f, out_f, _ = ts.run_inproc(scorer.main, ["--report", str(fail_p)])
            self.assertEqual(rc_f, 1); self.assertIn("FAILING CASES (1 total", out_f); self.assertIn("PRODUCTION_BENCHMARK_V39 status=FAIL", out_f)
            self.assertEqual(ts.run_inproc(scorer.main, ["--report", str(td / "missing.json")])[0], 2)
            corrupt_p = td / "corrupt.json"; corrupt_p.write_text("{not valid json", encoding="utf-8")
            self.assertEqual(ts.run_inproc(scorer.main, ["--report", str(corrupt_p)])[0], 2)


if __name__ == "__main__":
    unittest.main()

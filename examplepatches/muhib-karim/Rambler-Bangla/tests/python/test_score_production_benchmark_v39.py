"""Unit tests for scripts/score_production_benchmark_v39.py and tests/dictation/production_benchmark_v39_spoken_bd.jsonl."""
import copy
import importlib.util
import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SCRIPT = ROOT / "scripts/score_production_benchmark_v39.py"
BENCHMARK = ROOT / "tests/dictation/production_benchmark_v39_spoken_bd.jsonl"
EVAL_CORPUS = ROOT / "tests/dictation/bangla_eval.jsonl"

SPEC = importlib.util.spec_from_file_location("score_production_benchmark_v39", SCRIPT)
scorer = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(scorer)


def make_passing_report():
    return {
        "schema_version": 1,
        "benchmark_version": "39.0.0",
        "curated": {
            "total": 120,
            "passed": 120,
            "failed": 0,
            "categories": {
                cat: {"total": count, "passed": count, "failed": 0}
                for cat, count in scorer.EXPECTED_CATEGORY_COUNTS.items()
            },
        },
        "invariants": {
            "total_checked": 120,
            "nfc_passed": 120,
            "nfc_violations": 0,
            "well_formed_passed": 120,
            "well_formed_violations": 0,
            "idempotent_passed": 120,
            "idempotent_violations": 0,
        },
        "latency_ms": {
            "samples": 120,
            "mean": 0.35,
            "p50": 0.25,
            "p95": 1.10,
            "p99": 2.40,
            "max": 6.50,
        },
        "error_metrics": {
            "scored_cases": 120,
            "raw_word_errors": 0,
            "raw_ref_words": 720,
            "raw_wer": 0.0,
            "raw_char_errors": 0,
            "raw_ref_chars": 4100,
            "raw_cer": 0.0,
            "norm_word_errors": 0,
            "norm_ref_words": 710,
            "norm_wer": 0.0,
            "norm_char_errors": 0,
            "norm_ref_chars": 4050,
            "norm_cer": 0.0,
        },
        "failures": [],
    }


class ShippedV39BenchmarkDatasetTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.cases = [obj for _, obj in scorer.load_jsonl(BENCHMARK)]
        cls.eval_items = [obj for _, obj in scorer.load_jsonl(EVAL_CORPUS)]

    def test_shipped_benchmark_passes_full_schema_and_leakage_validation(self):
        errors = scorer.validate_benchmark(self.cases, self.eval_items)
        self.assertEqual(errors, [], "\n".join(errors[:20]))

    def test_shipped_benchmark_has_exact_120_cases_and_5_category_counts(self):
        self.assertEqual(len(self.cases), 120)
        counts = {}
        for case in self.cases:
            counts[case["category"]] = counts.get(case["category"], 0) + 1
        self.assertEqual(counts, scorer.EXPECTED_CATEGORY_COUNTS)

    def test_shipped_benchmark_hyphen_and_zero_fp_splits(self):
        hy_cases = [c for c in self.cases if c["category"] == "bangla_only_hyphen_join"]
        pure_join = [c for c in hy_cases if c["mode"] == "pure_bn" and c["input"] != c["expected"]]
        pure_keep = [c for c in hy_cases if c["mode"] == "pure_bn" and c["input"] == c["expected"]]
        mixed_keep = [c for c in hy_cases if c["mode"] == "mixed" and c["input"] == c["expected"]]
        self.assertGreaterEqual(len(pure_join), 4)
        self.assertGreaterEqual(len(pure_keep), 1)
        self.assertGreaterEqual(len(mixed_keep), 2)

        zfp_cases = [c for c in self.cases if c["category"] == "zero_fp_negative_guards"]
        self.assertEqual(len(zfp_cases), 20)
        for c in zfp_cases:
            self.assertTrue(c["exact"])
            self.assertEqual(c["input"], c["expected"])

    def test_shipped_benchmark_includes_key_v39_spoken_bd_markers(self):
        all_inputs = "\n".join(c["input"] for c in self.cases)
        for marker in (
            "pretty accurate",
            "YouTube-এর",
            "autonomously",
            "অ্যাকুরাতে",
            "কনভেরসেতিওন",
            "পদকুস্ত",
            "আউতনমৌসল্য",
            "এটারে",
            "খাইতে পায় না",
            "বুঝতেসে",
            "বাংলা-ইংলিশ",
            "project-টা",
            "এখান থেকে",
            "প্রীতি ম্যাচ",
        ):
            self.assertIn(marker, all_inputs, "missing required v39 marker: %s" % marker)


class SchemaValidationRejectionV39Tests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.base_cases = [obj for _, obj in scorer.load_jsonl(BENCHMARK)]

    def test_duplicate_id_is_rejected(self):
        cases = copy.deepcopy(self.base_cases)
        cases[1]["id"] = cases[0]["id"]
        errors = scorer.validate_benchmark(cases)
        self.assertTrue(any("duplicate id" in e for e in errors), errors)

    def test_duplicate_mode_input_is_rejected(self):
        cases = copy.deepcopy(self.base_cases)
        cases[1]["mode"] = cases[0]["mode"]
        cases[1]["input"] = cases[0]["input"]
        errors = scorer.validate_benchmark(cases)
        self.assertTrue(any("duplicate (mode, input)" in e for e in errors), errors)

    def test_overlap_with_bangla_eval_input_and_expected_rejected(self):
        cases = copy.deepcopy(self.base_cases)
        eval_items = [{"id": "bn-01", "lang": "bn", "say": cases[0]["input"]}]
        errors = scorer.validate_benchmark(cases, eval_items)
        self.assertTrue(any("input leaks/overlaps" in e for e in errors), errors)

        eval_items_exp = [{"id": "bn-02", "lang": "bn", "say": cases[0]["expected"]}]
        errors_exp = scorer.validate_benchmark(cases, eval_items_exp)
        self.assertTrue(any("expected leaks/overlaps" in e for e in errors_exp), errors_exp)

    def test_missing_or_extra_fields_and_invalid_category_or_mode_rejected(self):
        cases = copy.deepcopy(self.base_cases)
        del cases[0]["must_contain"]
        cases[1]["extra_field"] = "nope"
        cases[2]["category"] = "nonexistent_cat"
        cases[3]["mode"] = "invalid_mode"
        errors = scorer.validate_benchmark(cases)
        self.assertTrue(any("missing fields" in e for e in errors), errors)
        self.assertTrue(any("unexpected fields" in e for e in errors), errors)
        self.assertTrue(any("unknown category" in e for e in errors), errors)
        self.assertTrue(any("invalid mode" in e for e in errors), errors)

    def test_vacuous_non_exact_case_is_rejected(self):
        cases = copy.deepcopy(self.base_cases)
        cases[0]["exact"] = False
        cases[0]["must_contain"] = []
        cases[0]["must_not_contain"] = []
        errors = scorer.validate_benchmark(cases)
        self.assertTrue(any("exact=false requires" in e for e in errors), errors)

    def test_non_nfc_and_malformed_bengali_are_rejected(self):
        self.assertTrue(scorer.is_well_formed_bengali("বাংলা ভাষায় কথা বলছি।"))
        self.assertFalse(scorer.is_well_formed_bengali("\u09beবাংলা"))
        self.assertFalse(scorer.is_well_formed_bengali("বা\u09dc\u09bcি"))
        self.assertFalse(scorer.is_well_formed_bengali("ব\u09cd\u09dfাপার"))
        self.assertFalse(scorer.is_well_formed_bengali("ব\u09cd\u09af\u09bcাপার"))
        self.assertFalse(scorer.is_well_formed_bengali("বাংলা\u09cd "))

        cases = copy.deepcopy(self.base_cases)
        cases[0]["expected"] = "বা\u09dcি"
        cases[0]["must_contain"] = []
        errors = scorer.validate_benchmark(cases)
        self.assertTrue(any("not Unicode NFC" in e for e in errors), errors)

    def test_category_invariants_are_enforced(self):
        cases = copy.deepcopy(self.base_cases)
        # en_loan_bangla_kbd must transliterate and use pure_bn
        en_idx = next(i for i, c in enumerate(cases) if c["category"] == "en_loan_bangla_kbd")
        cases[en_idx]["expected"] = cases[en_idx]["input"]
        cases[en_idx]["must_contain"] = []
        cases[en_idx]["must_not_contain"] = []
        cases[en_idx]["mode"] = "mixed"

        # rblr_llm_garbled_repair must mutate input
        rblr_idx = next(i for i, c in enumerate(cases) if c["category"] == "rblr_llm_garbled_repair")
        cases[rblr_idx]["expected"] = cases[rblr_idx]["input"]
        cases[rblr_idx]["must_contain"] = []
        cases[rblr_idx]["must_not_contain"] = []

        # bangla_only_hyphen_join mixed case must preserve Latin-Bangla hyphen
        hy_mix_idx = next(
            i for i, c in enumerate(cases)
            if c["category"] == "bangla_only_hyphen_join" and c["mode"] == "mixed"
        )
        cases[hy_mix_idx]["expected"] = "পরিবর্তিত বাক্য।"
        cases[hy_mix_idx]["must_contain"] = []

        # zero_fp_negative_guards must preserve input byte-for-byte with exact=True
        zfp_idx = next(i for i, c in enumerate(cases) if c["category"] == "zero_fp_negative_guards")
        cases[zfp_idx]["exact"] = False

        errors = scorer.validate_benchmark(cases)
        self.assertTrue(any("en_loan_bangla_kbd must use mode 'pure_bn'" in e for e in errors), errors)
        self.assertTrue(any("en_loan_bangla_kbd must transliterate input" in e for e in errors), errors)
        self.assertTrue(any("rblr_llm_garbled_repair must repair garbled input" in e for e in errors), errors)
        self.assertTrue(any("mixed-mode hyphen case must preserve" in e for e in errors), errors)
        self.assertTrue(any("zero_fp_negative_guards must preserve input" in e for e in errors), errors)


class ProductionGatesV39Tests(unittest.TestCase):
    def test_all_10_gates_pass_on_green_report(self):
        gates = scorer.evaluate_gates(make_passing_report())
        self.assertEqual(len(gates), 10)
        self.assertTrue(all(g.passed for g in gates), [g for g in gates if not g.passed])

    def test_each_accuracy_and_invariant_gate_trips_on_regression(self):
        category_gate_pairs = [
            ("en_loan_bangla_kbd", "G03_en_loan_bangla_kbd_100pct"),
            ("rblr_llm_garbled_repair", "G04_rblr_llm_garbled_repair_100pct"),
            ("spoken_bd_colloquial", "G05_spoken_bd_colloquial_100pct"),
            ("bangla_only_hyphen_join", "G06_bangla_only_hyphen_join_100pct"),
            ("zero_fp_negative_guards", "G07_zero_fp_negative_guards"),
        ]
        for cat, gate_id in category_gate_pairs:
            rep = make_passing_report()
            rep["curated"]["passed"] -= 1
            rep["curated"]["failed"] += 1
            rep["curated"]["categories"][cat]["passed"] -= 1
            rep["curated"]["categories"][cat]["failed"] += 1
            by_id = {g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}
            self.assertFalse(by_id["G01_v39_overall_120_pass"], cat)
            self.assertFalse(by_id["G02_all_5_categories_100pct"], cat)
            self.assertFalse(by_id[gate_id], cat)

        # G08: NFC violation trips gate
        rep = make_passing_report()
        rep["invariants"]["nfc_passed"] = 119
        rep["invariants"]["nfc_violations"] = 1
        by_id = {g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}
        self.assertFalse(by_id["G08_unicode_nfc_and_well_formed"])
        self.assertTrue(by_id["G09_pipeline_idempotency"])

        # G08: well-formedness violation trips gate
        rep = make_passing_report()
        rep["invariants"]["well_formed_passed"] = 119
        rep["invariants"]["well_formed_violations"] = 1
        by_id = {g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}
        self.assertFalse(by_id["G08_unicode_nfc_and_well_formed"])

        # G09: idempotency violation trips gate
        rep = make_passing_report()
        rep["invariants"]["idempotent_passed"] = 119
        rep["invariants"]["idempotent_violations"] = 1
        by_id = {g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}
        self.assertFalse(by_id["G09_pipeline_idempotency"])
        self.assertTrue(by_id["G08_unicode_nfc_and_well_formed"])

    def test_latency_sla_gate_exact_boundaries(self):
        # Exact upper boundary passes
        rep = make_passing_report()
        rep["latency_ms"]["mean"] = 2.0
        rep["latency_ms"]["p95"] = 5.0
        rep["latency_ms"]["max"] = 50.0
        by_id = {g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}
        self.assertTrue(by_id["G10_latency_sla"])

        # Breach mean > 2.0ms
        rep = make_passing_report()
        rep["latency_ms"]["mean"] = 2.001
        self.assertFalse({g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}["G10_latency_sla"])

        # Breach p95 > 5.0ms
        rep = make_passing_report()
        rep["latency_ms"]["p95"] = 5.001
        self.assertFalse({g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}["G10_latency_sla"])

        # Breach max > 50.0ms
        rep = make_passing_report()
        rep["latency_ms"]["max"] = 50.001
        self.assertFalse({g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}["G10_latency_sla"])

        # Missing sample count
        rep = make_passing_report()
        rep["latency_ms"]["samples"] = 119
        self.assertFalse({g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}["G10_latency_sla"])

    def test_cli_validate_only_report_modes_and_error_exits(self):
        proc = subprocess.run(
            [sys.executable, str(SCRIPT), "--validate-only"],
            capture_output=True,
            text=True,
            check=False,
        )
        self.assertEqual(proc.returncode, 0, proc.stdout + proc.stderr)
        self.assertIn("PRODUCTION_BENCHMARK_V39 status=PASS schema_errors=0", proc.stdout)

        with tempfile.TemporaryDirectory() as tmp:
            tmp_dir = Path(tmp)
            pass_path = tmp_dir / "pass_report.json"
            pass_path.write_text(json.dumps(make_passing_report()), encoding="utf-8")

            # JSON report mode (PASS)
            proc_json = subprocess.run(
                [sys.executable, str(SCRIPT), "--report", str(pass_path), "--json"],
                capture_output=True,
                text=True,
                check=False,
            )
            self.assertEqual(proc_json.returncode, 0, proc_json.stdout + proc_json.stderr)
            parsed = json.loads(proc_json.stdout)
            self.assertEqual(parsed["status"], "PASS")
            self.assertEqual(parsed["schema_errors"], [])
            self.assertEqual(len(parsed["gates"]), 10)
            self.assertTrue(all(g["passed"] for g in parsed["gates"]))
            self.assertIn("error_metrics", parsed)
            self.assertEqual(parsed["error_metrics"]["scored_cases"], 120)

            # Text report mode (PASS)
            proc_text = subprocess.run(
                [sys.executable, str(SCRIPT), "--report", str(pass_path)],
                capture_output=True,
                text=True,
                check=False,
            )
            self.assertEqual(proc_text.returncode, 0, proc_text.stdout + proc_text.stderr)
            self.assertIn("ERROR METRICS (120 exact-reference cases):", proc_text.stdout)
            self.assertIn("PRODUCTION_BENCHMARK_V39 status=PASS schema_errors=0 gates=10/10", proc_text.stdout)

            # Failing report exits 1 and surfaces failing cases
            failing = make_passing_report()
            failing["curated"]["passed"] = 119
            failing["curated"]["failed"] = 1
            failing["curated"]["categories"]["zero_fp_negative_guards"]["passed"] = 19
            failing["curated"]["categories"]["zero_fp_negative_guards"]["failed"] = 1
            failing["failures"] = [{
                "id": "v39-zfp-01",
                "category": "zero_fp_negative_guards",
                "mode": "pure_bn",
                "reason": "exact mismatch",
                "input": "বার্থডে",
                "expected": "বার্থডে",
                "actual": "বার্থডেই",
            }]
            fail_path = tmp_dir / "fail_report.json"
            fail_path.write_text(json.dumps(failing), encoding="utf-8")
            proc_fail = subprocess.run(
                [sys.executable, str(SCRIPT), "--report", str(fail_path)],
                capture_output=True,
                text=True,
                check=False,
            )
            self.assertEqual(proc_fail.returncode, 1, proc_fail.stdout + proc_fail.stderr)
            self.assertIn("FAILING CASES (1 total", proc_fail.stdout)
            self.assertIn("PRODUCTION_BENCHMARK_V39 status=FAIL", proc_fail.stdout)

            # Missing report exits 2
            proc_missing = subprocess.run(
                [sys.executable, str(SCRIPT), "--report", str(tmp_dir / "does_not_exist.json")],
                capture_output=True,
                text=True,
                check=False,
            )
            self.assertEqual(proc_missing.returncode, 2)

            # Corrupt JSON report exits 2
            corrupt_path = tmp_dir / "corrupt.json"
            corrupt_path.write_text("{not valid json", encoding="utf-8")
            proc_corrupt = subprocess.run(
                [sys.executable, str(SCRIPT), "--report", str(corrupt_path)],
                capture_output=True,
                text=True,
                check=False,
            )
            self.assertEqual(proc_corrupt.returncode, 2)


if __name__ == "__main__":
    unittest.main()

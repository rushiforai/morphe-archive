"""Unit tests for scripts/score_production_benchmark_v38.py and tests/dictation/production_benchmark_v38.jsonl."""
import copy
import importlib.util
import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SCRIPT = ROOT / "scripts/score_production_benchmark_v38.py"
BENCHMARK = ROOT / "tests/dictation/production_benchmark_v38.jsonl"
EVAL_CORPUS = ROOT / "tests/dictation/bangla_eval.jsonl"

SPEC = importlib.util.spec_from_file_location("score_production_benchmark_v38", SCRIPT)
scorer = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(scorer)


def make_passing_report():
    return {
        "schema_version": 2,
        "benchmark_version": "37.2.0",
        "resources": {
            "lexicon_words": 150230,
            "lm_vocab": 32768,
            "loan_table_entries": 20619,
            "english_words": 30000,
            "cs_crf_loaded": True,
            "autopunct_loaded": True,
        },
        "curated": {
            "total": 2300,
            "passed": 2300,
            "failed": 0,
            "categories": {
                cat: {"total": count, "passed": count, "failed": 0}
                for cat, count in scorer.EXPECTED_CATEGORY_COUNTS.items()
            },
            "c7_breakdown": {
                "positive_total": 100,
                "positive_passed": 100,
                "negative_total": 100,
                "negative_passed": 100,
                "negative_fp": 0,
            },
            "c13_breakdown": {
                "itn_total": 90,
                "itn_passed": 90,
                "spoken_cmd_total": 60,
                "spoken_cmd_passed": 60,
            },
            "c14_breakdown": {
                "smart_total": 90,
                "smart_passed": 90,
                "dari_total": 25,
                "dari_passed": 25,
                "rblm_total": 35,
                "rblm_passed": 35,
            },
        },
        "bangla_eval": {
            "total": 353,
            "bn_total": 275,
            "bn_passed": 275,
            "bn_fp": 0,
            "mixed_total": 78,
            "mixed_passed": 78,
            "mixed_failed": 0,
        },
        "invariants": {
            "total_checked": 2653,
            "nfc_passed": 2653,
            "nfc_violations": 0,
            "well_formed_passed": 2653,
            "well_formed_violations": 0,
            "idempotent_passed": 2653,
            "idempotent_violations": 0,
        },
        "latency_ms": {
            "samples": 2653,
            "mean": 0.28,
            "p50": 0.20,
            "p95": 1.05,
            "p99": 2.40,
            "max": 8.20,
        },
        "error_metrics": {
            "scored_cases": 1712,
            "raw_word_errors": 0,
            "raw_ref_words": 8500,
            "raw_wer": 0.0,
            "raw_char_errors": 0,
            "raw_ref_chars": 45000,
            "raw_cer": 0.0,
            "norm_word_errors": 0,
            "norm_ref_words": 8400,
            "norm_wer": 0.0,
            "norm_char_errors": 0,
            "norm_ref_chars": 44000,
            "norm_cer": 0.0,
        },
        "failures": [],
    }


class ShippedV38BenchmarkDatasetTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.cases = [obj for _, obj in scorer.load_jsonl(BENCHMARK)]
        cls.eval_items = [obj for _, obj in scorer.load_jsonl(EVAL_CORPUS)]

    def test_shipped_benchmark_passes_full_schema_and_leakage_validation(self):
        errors = scorer.validate_benchmark(self.cases, self.eval_items)
        self.assertEqual(errors, [], "\n".join(errors[:20]))

    def test_shipped_benchmark_has_exact_2300_cases_and_14_category_counts(self):
        self.assertEqual(len(self.cases), 2300)
        counts = {}
        for c in self.cases:
            counts[c["category"]] = counts.get(c["category"], 0) + 1
        self.assertEqual(counts, scorer.EXPECTED_CATEGORY_COUNTS)

    def test_shipped_benchmark_covers_all_8_modes_and_sub_category_splits(self):
        modes = {c["mode"] for c in self.cases}
        self.assertEqual(modes, set(scorer.ALLOWED_MODES))
        c7_pos = [c for c in self.cases if c["id"].startswith("c7-pos-")]
        c7_neg = [c for c in self.cases if c["id"].startswith("c7-neg-")]
        self.assertEqual(len(c7_pos), 100)
        self.assertEqual(len(c7_neg), 100)
        c13_itn = [c for c in self.cases if c["mode"] == "pure_bn_itn"]
        c13_cmd = [c for c in self.cases if c["mode"] == "pure_bn_spoken_cmd"]
        self.assertEqual(len(c13_itn), 90)
        self.assertEqual(len(c13_cmd), 60)

    def test_shipped_benchmark_includes_key_v372_and_v371_markers(self):
        all_inputs = "\n".join(c["input"] for c in self.cases)
        for marker in (
            "Ami new dark mode update test korbo",
            "37.2.0",
            "192.168.1.1",
            "5jon",
            "500tk",
            "bkash",
            "nagad",
            "foodpanda",
            "chatgpt",
            "সাড়ে পাঁচটায়",
            "দুই হাজার পাঁচশো টাকা",
            "জিরো ওয়ান সেভেন ওয়ান টু",
            "নতুন লাইন",
            "নতুন প্যারাগ্রাফ",
            "শেষ শব্দ মুছো",
            "বিশ্ব বিদ্যালয়",
            "অর্থ নীতি",
            "রাম বলার",
            "black hat",
            "flash sale",
        ):
            self.assertIn(marker, all_inputs, "missing required marker: %s" % marker)


class SchemaValidationRejectionTests(unittest.TestCase):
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

    def test_overlap_with_bangla_eval_is_rejected(self):
        cases = copy.deepcopy(self.base_cases)
        eval_items = [{"id": "bn-01", "lang": "bn", "say": cases[0]["expected"]}]
        errors = scorer.validate_benchmark(cases, eval_items)
        self.assertTrue(any("leaks/overlaps" in e for e in errors), errors)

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
        errors = scorer.validate_benchmark(cases)
        self.assertTrue(any("not Unicode NFC" in e for e in errors), errors)


class ProductionGatesV38Tests(unittest.TestCase):
    def test_all_14_gates_pass_on_green_report(self):
        gates = scorer.evaluate_gates(make_passing_report())
        self.assertEqual(len(gates), 14)
        self.assertTrue(all(g.passed for g in gates), [g for g in gates if not g.passed])

    def test_each_hard_gate_trips_on_regression(self):
        # G01 + G02 + G03: single English passthrough failure
        rep = make_passing_report()
        rep["curated"]["passed"] = 2299
        rep["curated"]["failed"] = 1
        rep["curated"]["categories"]["C3_english_passthrough"]["passed"] = 199
        rep["curated"]["categories"]["C3_english_passthrough"]["failed"] = 1
        by_id = {g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}
        self.assertFalse(by_id["G01_curated_overall_pass"])
        self.assertFalse(by_id["G02_all_14_categories_100pct"])
        self.assertFalse(by_id["G03_english_passthrough_purity"])
        self.assertTrue(by_id["G04_protected_span_integrity"])

        # G06: C7 negative false positive
        rep = make_passing_report()
        rep["curated"]["c7_breakdown"]["negative_passed"] = 99
        rep["curated"]["c7_breakdown"]["negative_fp"] = 1
        by_id = {g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}
        self.assertFalse(by_id["G06_context_lm_accuracy_zero_fp"])

        # G07: Gold bangla_eval bn false positive
        rep = make_passing_report()
        rep["bangla_eval"]["bn_passed"] = 274
        rep["bangla_eval"]["bn_fp"] = 1
        by_id = {g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}
        self.assertFalse(by_id["G07_gold_eval_bn_zero_fp"])

        # G09 / G10 / G11: invariant violations
        rep = make_passing_report()
        rep["invariants"]["nfc_violations"] = 1
        rep["invariants"]["well_formed_violations"] = 1
        rep["invariants"]["idempotent_violations"] = 1
        by_id = {g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}
        self.assertFalse(by_id["G09_unicode_nfc_all_2653"])
        self.assertFalse(by_id["G10_bengali_well_formed_all_2653"])
        self.assertFalse(by_id["G11_idempotency_all_2653"])

        # G12: missing ML model or p95 latency SLA breach
        rep = make_passing_report()
        rep["resources"]["autopunct_loaded"] = False
        by_id = {g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}
        self.assertFalse(by_id["G12_latency_sla_and_resources"])

        rep = make_passing_report()
        rep["latency_ms"]["p95"] = 6.2
        by_id = {g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}
        self.assertFalse(by_id["G12_latency_sla_and_resources"])

        # G13: C13 ITN / Spoken command failure
        rep = make_passing_report()
        rep["curated"]["c13_breakdown"]["itn_passed"] = 89
        by_id = {g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}
        self.assertFalse(by_id["G13_itn_and_spoken_commands_accuracy"])

        # G14: C14 Auto-Punctuation / RBLM v3 failure
        rep = make_passing_report()
        rep["curated"]["c14_breakdown"]["smart_passed"] = 89
        by_id = {g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}
        self.assertFalse(by_id["G14_autopunct_and_rblm_v3_accuracy"])

    def test_cli_validate_only_and_report_scoring(self):
        proc = subprocess.run(
            [sys.executable, str(SCRIPT), "--validate-only"],
            capture_output=True,
            text=True,
            check=False,
        )
        self.assertEqual(proc.returncode, 0, proc.stdout + proc.stderr)
        self.assertIn("PRODUCTION_BENCHMARK_V38 status=PASS schema_errors=0", proc.stdout)

        with tempfile.TemporaryDirectory() as tmp:
            rep_path = Path(tmp) / "report.json"
            rep_path.write_text(json.dumps(make_passing_report()), encoding="utf-8")
            proc2 = subprocess.run(
                [sys.executable, str(SCRIPT), "--report", str(rep_path), "--json"],
                capture_output=True,
                text=True,
                check=False,
            )
            self.assertEqual(proc2.returncode, 0, proc2.stdout + proc2.stderr)
            parsed = json.loads(proc2.stdout)
            self.assertEqual(parsed["status"], "PASS")
            self.assertEqual(len(parsed["gates"]), 14)
            self.assertIn("error_metrics", parsed)
            self.assertEqual(parsed["error_metrics"]["scored_cases"], 1712)

            proc_text = subprocess.run(
                [sys.executable, str(SCRIPT), "--report", str(rep_path)],
                capture_output=True,
                text=True,
                check=False,
            )
            self.assertEqual(proc_text.returncode, 0, proc_text.stdout + proc_text.stderr)
            self.assertIn("ERROR METRICS (1712 exact-reference cases):", proc_text.stdout)
            self.assertIn("raw_wer=0.0000 raw_cer=0.0000 | norm_wer=0.0000 norm_cer=0.0000", proc_text.stdout)

    def test_dual_wer_cer_is_falsifiable_on_unnormalized_predictions(self):
        import bangla_text_contract as btc
        metrics = btc.compute_dual_wer_cer([
            ("বা\u09a1\u09bcি যাব।", "বা\u09dcি যাব"),
            ("কালকে অফিস", "কাল-কে অফিস"),
        ])
        self.assertEqual(metrics["norm_wer"], 0.0)
        self.assertEqual(metrics["norm_cer"], 0.0)
        self.assertGreater(metrics["raw_wer"], 0.0)
        self.assertGreater(metrics["raw_cer"], 0.0)


if __name__ == "__main__":
    unittest.main()

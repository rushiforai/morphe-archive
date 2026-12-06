"""Unit tests for scripts/score_production_benchmark.py and tests/dictation/production_benchmark_v37.jsonl."""
import copy
import importlib.util
import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SCRIPT = ROOT / "scripts/score_production_benchmark.py"
BENCHMARK = ROOT / "tests/dictation/production_benchmark_v37.jsonl"
EVAL_CORPUS = ROOT / "tests/dictation/bangla_eval.jsonl"

SPEC = importlib.util.spec_from_file_location("score_production_benchmark", SCRIPT)
scorer = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(scorer)


def make_passing_report():
    return {
        "schema_version": 1,
        "benchmark_version": "37.1.0",
        "resources": {
            "lexicon_words": 150230,
            "lm_vocab": 32768,
            "loan_table_entries": 20619,
            "english_words": 30000,
        },
        "curated": {
            "total": 600,
            "passed": 600,
            "failed": 0,
            "categories": {
                cat: {"total": count, "passed": count, "failed": 0}
                for cat, count in scorer.EXPECTED_CATEGORY_COUNTS.items()
            },
            "c7_breakdown": {
                "positive_total": 35,
                "positive_passed": 35,
                "negative_total": 40,
                "negative_passed": 40,
                "negative_fp": 0,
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
            "total_checked": 953,
            "nfc_passed": 953,
            "nfc_violations": 0,
            "well_formed_passed": 953,
            "well_formed_violations": 0,
            "idempotent_passed": 953,
            "idempotent_violations": 0,
        },
        "latency_ms": {
            "samples": 953,
            "mean": 0.25,
            "p50": 0.18,
            "p95": 0.95,
            "p99": 2.10,
            "max": 6.40,
        },
        "failures": [],
    }


class ShippedBenchmarkDatasetTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.cases = [obj for _, obj in scorer.load_jsonl(BENCHMARK)]
        cls.eval_items = [obj for _, obj in scorer.load_jsonl(EVAL_CORPUS)]

    def test_shipped_benchmark_passes_full_schema_and_leakage_validation(self):
        errors = scorer.validate_benchmark(self.cases, self.eval_items)
        self.assertEqual(errors, [], "\n".join(errors[:20]))

    def test_shipped_benchmark_has_exact_600_cases_and_12_category_counts(self):
        self.assertEqual(len(self.cases), 600)
        counts = {}
        for c in self.cases:
            counts[c["category"]] = counts.get(c["category"], 0) + 1
        self.assertEqual(counts, scorer.EXPECTED_CATEGORY_COUNTS)

    def test_shipped_benchmark_covers_all_required_modes_and_c7_balance(self):
        modes = {c["mode"] for c in self.cases}
        self.assertEqual(modes, {"pure_bn", "mixed", "en", "pure_bn_ascii_digits"})
        c7_pos = [c for c in self.cases if c["id"].startswith("c7-pos-")]
        c7_neg = [c for c in self.cases if c["id"].startswith("c7-neg-")]
        self.assertEqual(len(c7_pos), 35)
        self.assertEqual(len(c7_neg), 40)

    def test_shipped_benchmark_includes_key_v371_regression_markers(self):
        all_inputs = "\n".join(c["input"] for c in self.cases)
        for marker in (
            "Ami new dark mode update test korbo",
            "Amar phone er battery low",
            "New dark mode feature ta test korte hobe",
            "Meeting er pore ami jabo",
            "Or nam ki?",
            "OTA",
            "DAO",
            "AMI",
            "JAR",
            "TAR",
            "ami jabo.Tumi asho",
            "V37.0.1",
            "500mg",
            "mp3",
            "1st",
            "১. প্রথম",
            "ঘুমাইতে",
            "খাইতেছে",
            "পারতেছে",
            "নিতেছি",
            "হইতেছি",
            "খাইলাম",
            "I don\u2019t know his name",
            "I am going to take a break",
            "What do you want?",
            "pagination",
            "face-to-face",
            "end-to-end",
            "up-to-date",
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
        self.assertFalse(scorer.is_well_formed_bengali("\u09beবাংলা"))  # orphan leading matra
        self.assertFalse(scorer.is_well_formed_bengali("বা\u09dc\u09bcি"))  # double nukta
        self.assertFalse(scorer.is_well_formed_bengali("ব\u09cd\u09dfাপার"))  # illegal jofola (precomposed)
        self.assertFalse(scorer.is_well_formed_bengali("ব\u09cd\u09af\u09bcাপার"))  # illegal jofola (NFC)
        self.assertFalse(scorer.is_well_formed_bengali("বাংলা\u09cd "))  # dangling hasanta

        cases = copy.deepcopy(self.base_cases)
        cases[0]["expected"] = "বা\u09dcি"  # Non-NFC precomposed RRA (NFC is \u09a1\u09bc)
        errors = scorer.validate_benchmark(cases)
        self.assertTrue(any("not Unicode NFC" in e for e in errors), errors)


class ProductionGatesTests(unittest.TestCase):
    def test_all_12_gates_pass_on_green_report(self):
        gates = scorer.evaluate_gates(make_passing_report())
        self.assertEqual(len(gates), 12)
        self.assertTrue(all(g.passed for g in gates), [g for g in gates if not g.passed])

    def test_each_hard_gate_trips_on_regression(self):
        # G01 + G02 + G03: single English passthrough failure
        rep = make_passing_report()
        rep["curated"]["passed"] = 599
        rep["curated"]["failed"] = 1
        rep["curated"]["categories"]["C3_english_passthrough"]["passed"] = 79
        rep["curated"]["categories"]["C3_english_passthrough"]["failed"] = 1
        by_id = {g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}
        self.assertFalse(by_id["G01_curated_overall_pass"])
        self.assertFalse(by_id["G02_all_12_categories_100pct"])
        self.assertFalse(by_id["G03_english_passthrough_purity"])
        self.assertTrue(by_id["G04_protected_span_integrity"])

        # G06: single C7 negative false positive
        rep = make_passing_report()
        rep["curated"]["c7_breakdown"]["negative_passed"] = 39
        rep["curated"]["c7_breakdown"]["negative_fp"] = 1
        by_id = {g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}
        self.assertFalse(by_id["G06_context_lm_accuracy_zero_fp"])

        # G07: single gold bangla_eval bn false positive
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
        self.assertFalse(by_id["G09_unicode_nfc_all_953"])
        self.assertFalse(by_id["G10_bengali_well_formed_all_953"])
        self.assertFalse(by_id["G11_idempotency_all_953"])

        # G12: p95 latency SLA breach
        rep = make_passing_report()
        rep["latency_ms"]["p95"] = 6.2
        by_id = {g.gate_id: g.passed for g in scorer.evaluate_gates(rep)}
        self.assertFalse(by_id["G12_latency_sla_and_resources"])

    def test_cli_validate_only_and_report_scoring(self):
        proc = subprocess.run(
            [sys.executable, str(SCRIPT), "--validate-only"],
            capture_output=True,
            text=True,
            check=False,
        )
        self.assertEqual(proc.returncode, 0, proc.stdout + proc.stderr)
        self.assertIn("PRODUCTION_BENCHMARK status=PASS schema_errors=0", proc.stdout)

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
            self.assertEqual(len(parsed["gates"]), 12)


if __name__ == "__main__":
    unittest.main()

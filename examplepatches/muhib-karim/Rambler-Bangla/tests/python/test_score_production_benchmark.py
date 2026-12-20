"""Unit tests for scripts/score_production_benchmark.py and tests/dictation/production_benchmark_v37.jsonl."""
import json, tempfile, unittest
from pathlib import Path
import _test_support as ts

SCRIPT = ts.ROOT / "scripts/score_production_benchmark.py"
scorer = ts.load_module("score_production_benchmark", "scripts/score_production_benchmark.py")


def make_passing_report():
    return {
        "schema_version": 1, "benchmark_version": "37.1.0",
        "resources": {"lexicon_words": 150230, "lm_vocab": 32768, "loan_table_entries": 20619, "english_words": 30000},
        "curated": {"total": 600, "passed": 600, "failed": 0, "categories": {c: {"total": n, "passed": n, "failed": 0} for c, n in scorer.EXPECTED_CATEGORY_COUNTS.items()},
                    "c7_breakdown": {"positive_total": 35, "positive_passed": 35, "negative_total": 40, "negative_passed": 40, "negative_fp": 0}},
        "bangla_eval": {"total": 353, "bn_total": 275, "bn_passed": 275, "bn_fp": 0, "mixed_total": 78, "mixed_passed": 78, "mixed_failed": 0},
        "invariants": {"total_checked": 953, "nfc_passed": 953, "nfc_violations": 0, "well_formed_passed": 953, "well_formed_violations": 0, "idempotent_passed": 953, "idempotent_violations": 0},
        "latency_ms": {"samples": 953, "mean": 0.25, "p50": 0.18, "p95": 0.95, "p99": 2.10, "max": 6.40},
        "failures": [],
    }


class ShippedBenchmarkDatasetTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.cases = ts.load_jsonl_dicts("tests/dictation/production_benchmark_v37.jsonl")
        cls.eval_items = ts.load_jsonl_dicts("tests/dictation/bangla_eval.jsonl")

    def test_shipped_benchmark_passes_full_schema_and_leakage_validation(self):
        self.assertEqual(scorer.validate_benchmark(self.cases, self.eval_items), [])

    def test_shipped_benchmark_has_exact_600_cases_and_12_category_counts(self):
        self.assertEqual(len(self.cases), 600)
        counts = {}
        for c in self.cases: counts[c["category"]] = counts.get(c["category"], 0) + 1
        self.assertEqual(counts, scorer.EXPECTED_CATEGORY_COUNTS)

    def test_shipped_benchmark_covers_all_required_modes_and_c7_balance(self):
        self.assertEqual({c["mode"] for c in self.cases}, {"pure_bn", "mixed", "en", "pure_bn_ascii_digits"})
        self.assertEqual(sum(1 for c in self.cases if c["id"].startswith("c7-pos-")), 35)
        self.assertEqual(sum(1 for c in self.cases if c["id"].startswith("c7-neg-")), 40)

    def test_shipped_benchmark_includes_key_v371_regression_markers(self):
        all_inputs = "\n".join(c["input"] for c in self.cases)
        for marker in ("Ami new dark mode update test korbo", "Amar phone er battery low", "New dark mode feature ta test korte hobe",
                       "Meeting er pore ami jabo", "Or nam ki?", "OTA", "DAO", "AMI", "JAR", "TAR", "ami jabo.Tumi asho", "V37.0.1",
                       "500mg", "mp3", "1st", "১. প্রথম", "ঘুমাইতে", "খাইতেছে", "পারতেছে", "নিতেছি", "হইতেছি", "খাইলাম",
                       "I don\u2019t know his name", "I am going to take a break", "What do you want?", "pagination", "face-to-face", "end-to-end", "up-to-date"):
            self.assertIn(marker, all_inputs, f"missing required marker: {marker}")


class SchemaValidationRejectionTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.base_cases = ts.load_jsonl_dicts("tests/dictation/production_benchmark_v37.jsonl")

    def test_duplicate_id_is_rejected(self): ts.check_dup_id(self, scorer, self.base_cases)
    def test_duplicate_mode_input_is_rejected(self): ts.check_dup_mode_input(self, scorer, self.base_cases)
    def test_overlap_with_bangla_eval_is_rejected(self): ts.check_eval_overlap(self, scorer, self.base_cases)
    def test_vacuous_non_exact_case_is_rejected(self): ts.check_vacuous_non_exact(self, scorer, self.base_cases)
    def test_non_nfc_and_malformed_bengali_are_rejected(self): ts.check_malformed_bengali(self, scorer, self.base_cases)


class ProductionGatesTests(unittest.TestCase):
    def test_all_12_gates_pass_on_green_report(self):
        gates = scorer.evaluate_gates(make_passing_report())
        self.assertEqual(len(gates), 12); self.assertTrue(all(g.passed for g in gates))

    def test_each_hard_gate_trips_on_regression(self):
        by_id = lambda r: {g.gate_id: g.passed for g in scorer.evaluate_gates(r)}
        rep = make_passing_report(); rep["curated"].update(passed=599, failed=1)
        rep["curated"]["categories"]["C3_english_passthrough"].update(passed=79, failed=1)
        g = by_id(rep)
        self.assertFalse(g["G01_curated_overall_pass"] or g["G02_all_12_categories_100pct"] or g["G03_english_passthrough_purity"])
        self.assertTrue(g["G04_protected_span_integrity"])
        for patch, gid in (
            (lambda r: r["curated"]["c7_breakdown"].update(negative_passed=39, negative_fp=1), "G06_context_lm_accuracy_zero_fp"),
            (lambda r: r["bangla_eval"].update(bn_passed=274, bn_fp=1), "G07_gold_eval_bn_zero_fp"),
            (lambda r: r["invariants"].update(nfc_violations=1, well_formed_violations=1, idempotent_violations=1), "G09_unicode_nfc_all_953"),
            (lambda r: r["latency_ms"].update(p95=6.2), "G12_latency_sla_and_resources"),
        ):
            r = make_passing_report(); patch(r); b = by_id(r)
            self.assertFalse(b[gid], gid)
            if gid == "G09_unicode_nfc_all_953": self.assertFalse(b["G10_bengali_well_formed_all_953"] or b["G11_idempotency_all_953"])

    def test_cli_validate_only_and_report_scoring(self):
        rc_v, out_v, err_v = ts.run_inproc(scorer.main, ["--validate-only"])
        self.assertEqual(rc_v, 0, out_v + err_v); self.assertIn("PRODUCTION_BENCHMARK status=PASS schema_errors=0", out_v)
        with tempfile.TemporaryDirectory() as tmp:
            rp = Path(tmp) / "report.json"; rp.write_text(json.dumps(make_passing_report()), encoding="utf-8")
            from unittest import mock
            with mock.patch.multiple(scorer, load_jsonl=lambda *a: [], validate_benchmark=lambda *a: []):
                rc_j, out_j, _ = ts.run_inproc(scorer.main, ["--report", str(rp), "--json"])
            p = json.loads(out_j)
            self.assertEqual((rc_j, p["status"], len(p["gates"])), (0, "PASS", 12))


if __name__ == "__main__":
    unittest.main()

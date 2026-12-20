"""Unit tests for scripts/score_production_benchmark_v38.py and tests/dictation/production_benchmark_v38.jsonl."""
import json, tempfile, unittest
from pathlib import Path
import _test_support as ts

SCRIPT = ts.ROOT / "scripts/score_production_benchmark_v38.py"
scorer = ts.load_module("score_production_benchmark_v38", "scripts/score_production_benchmark_v38.py")


def make_passing_report():
    return {
        "schema_version": 2, "benchmark_version": "37.2.0",
        "resources": {"lexicon_words": 150230, "lm_vocab": 32768, "loan_table_entries": 20619, "english_words": 30000, "cs_crf_loaded": True, "autopunct_loaded": True},
        "curated": {"total": 2300, "passed": 2300, "failed": 0, "categories": {c: {"total": n, "passed": n, "failed": 0} for c, n in scorer.EXPECTED_CATEGORY_COUNTS.items()},
                    "c7_breakdown": {"positive_total": 100, "positive_passed": 100, "negative_total": 100, "negative_passed": 100, "negative_fp": 0},
                    "c13_breakdown": {"itn_total": 90, "itn_passed": 90, "spoken_cmd_total": 60, "spoken_cmd_passed": 60},
                    "c14_breakdown": {"smart_total": 90, "smart_passed": 90, "dari_total": 25, "dari_passed": 25, "rblm_total": 35, "rblm_passed": 35}},
        "bangla_eval": {"total": 353, "bn_total": 275, "bn_passed": 275, "bn_fp": 0, "mixed_total": 78, "mixed_passed": 78, "mixed_failed": 0},
        "invariants": {"total_checked": 2653, "nfc_passed": 2653, "nfc_violations": 0, "well_formed_passed": 2653, "well_formed_violations": 0, "idempotent_passed": 2653, "idempotent_violations": 0},
        "latency_ms": {"samples": 2653, "mean": 0.28, "p50": 0.20, "p95": 1.05, "p99": 2.40, "max": 8.20},
        "error_metrics": {"scored_cases": 1712, "raw_word_errors": 0, "raw_ref_words": 8500, "raw_wer": 0.0, "raw_char_errors": 0, "raw_ref_chars": 45000, "raw_cer": 0.0,
                          "norm_word_errors": 0, "norm_ref_words": 8400, "norm_wer": 0.0, "norm_char_errors": 0, "norm_ref_chars": 44000, "norm_cer": 0.0},
        "failures": [],
    }


class ShippedV38BenchmarkDatasetTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.cases = ts.load_jsonl_dicts("tests/dictation/production_benchmark_v38.jsonl")
        cls.eval_items = ts.load_jsonl_dicts("tests/dictation/bangla_eval.jsonl")

    def test_shipped_benchmark_passes_full_schema_and_leakage_validation(self):
        self.assertEqual(scorer.validate_benchmark(self.cases, self.eval_items), [])

    def test_shipped_benchmark_has_exact_2300_cases_and_14_category_counts(self):
        self.assertEqual(len(self.cases), 2300)
        counts = {}
        for c in self.cases: counts[c["category"]] = counts.get(c["category"], 0) + 1
        self.assertEqual(counts, scorer.EXPECTED_CATEGORY_COUNTS)

    def test_shipped_benchmark_covers_all_8_modes_and_sub_category_splits(self):
        self.assertEqual({c["mode"] for c in self.cases}, set(scorer.ALLOWED_MODES))
        self.assertEqual(sum(1 for c in self.cases if c["id"].startswith("c7-pos-")), 100)
        self.assertEqual(sum(1 for c in self.cases if c["id"].startswith("c7-neg-")), 100)
        self.assertEqual(sum(1 for c in self.cases if c["mode"] == "pure_bn_itn"), 90)
        self.assertEqual(sum(1 for c in self.cases if c["mode"] == "pure_bn_spoken_cmd"), 60)

    def test_shipped_benchmark_includes_key_v372_and_v371_markers(self):
        all_inputs = "\n".join(c["input"] for c in self.cases)
        for marker in ("Ami new dark mode update test korbo", "37.2.0", "192.168.1.1", "5jon", "500tk", "bkash", "nagad",
                       "foodpanda", "chatgpt", "সাড়ে পাঁচটায়", "দুই হাজার পাঁচশো টাকা", "জিরো ওয়ান সেভেন ওয়ান টু",
                       "নতুন লাইন", "নতুন প্যারাগ্রাফ", "শেষ শব্দ মুছো", "বিশ্ব বিদ্যালয়", "অর্থ নীতি", "রাম বলার", "black hat", "flash sale"):
            self.assertIn(marker, all_inputs, f"missing required marker: {marker}")


class SchemaValidationRejectionTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.base_cases = ts.load_jsonl_dicts("tests/dictation/production_benchmark_v38.jsonl")

    def test_duplicate_id_is_rejected(self): ts.check_dup_id(self, scorer, self.base_cases)
    def test_duplicate_mode_input_is_rejected(self): ts.check_dup_mode_input(self, scorer, self.base_cases)
    def test_overlap_with_bangla_eval_is_rejected(self): ts.check_eval_overlap(self, scorer, self.base_cases)
    def test_vacuous_non_exact_case_is_rejected(self): ts.check_vacuous_non_exact(self, scorer, self.base_cases)
    def test_non_nfc_and_malformed_bengali_are_rejected(self): ts.check_malformed_bengali(self, scorer, self.base_cases)


class ProductionGatesV38Tests(unittest.TestCase):
    def test_all_14_gates_pass_on_green_report(self):
        gates = scorer.evaluate_gates(make_passing_report())
        self.assertEqual(len(gates), 14); self.assertTrue(all(g.passed for g in gates))

    def test_each_hard_gate_trips_on_regression(self):
        by_id = lambda r: {g.gate_id: g.passed for g in scorer.evaluate_gates(r)}
        rep = make_passing_report(); rep["curated"].update(passed=2299, failed=1)
        rep["curated"]["categories"]["C3_english_passthrough"].update(passed=199, failed=1)
        g = by_id(rep)
        self.assertFalse(g["G01_curated_overall_pass"] or g["G02_all_14_categories_100pct"] or g["G03_english_passthrough_purity"])
        self.assertTrue(g["G04_protected_span_integrity"])
        for patch, gid in (
            (lambda r: r["curated"]["c7_breakdown"].update(negative_passed=99, negative_fp=1), "G06_context_lm_accuracy_zero_fp"),
            (lambda r: r["bangla_eval"].update(bn_passed=274, bn_fp=1), "G07_gold_eval_bn_zero_fp"),
            (lambda r: r["invariants"].update(nfc_violations=1, well_formed_violations=1, idempotent_violations=1), "G09_unicode_nfc_all_2653"),
            (lambda r: r["resources"].update(autopunct_loaded=False), "G12_latency_sla_and_resources"),
            (lambda r: r["latency_ms"].update(p95=6.2), "G12_latency_sla_and_resources"),
            (lambda r: r["curated"]["c13_breakdown"].update(itn_passed=89), "G13_itn_and_spoken_commands_accuracy"),
            (lambda r: r["curated"]["c14_breakdown"].update(smart_passed=89), "G14_autopunct_and_rblm_v3_accuracy"),
        ):
            r = make_passing_report(); patch(r); b = by_id(r)
            self.assertFalse(b[gid], gid)
            if gid == "G09_unicode_nfc_all_2653": self.assertFalse(b["G10_bengali_well_formed_all_2653"] or b["G11_idempotency_all_2653"])

    def test_cli_validate_only_and_report_scoring(self):
        rc_v, out_v, err_v = ts.run_inproc(scorer.main, ["--validate-only"])
        self.assertEqual(rc_v, 0, out_v + err_v); self.assertIn("PRODUCTION_BENCHMARK_V38 status=PASS schema_errors=0", out_v)
        with tempfile.TemporaryDirectory() as tmp:
            rp = Path(tmp) / "report.json"; rp.write_text(json.dumps(make_passing_report()), encoding="utf-8")
            from unittest import mock
            with mock.patch.multiple(scorer, load_jsonl=lambda *a: [], validate_benchmark=lambda *a: []):
                rc_j, out_j, _ = ts.run_inproc(scorer.main, ["--report", str(rp), "--json"])
                rc_t, out_t, _ = ts.run_inproc(scorer.main, ["--report", str(rp)])
            p = json.loads(out_j)
            self.assertEqual((rc_j, p["status"], len(p["gates"]), p["error_metrics"]["scored_cases"]), (0, "PASS", 14, 1712))
            self.assertEqual(rc_t, 0); self.assertIn("ERROR METRICS (1712 exact-reference cases):", out_t)
            self.assertIn("raw_wer=0.0000 raw_cer=0.0000 | norm_wer=0.0000 norm_cer=0.0000", out_t)

    def test_dual_wer_cer_is_falsifiable_on_unnormalized_predictions(self):
        import bangla_text_contract as btc
        m = btc.compute_dual_wer_cer([("বা\u09a1\u09bcি যাব।", "বা\u09dcি যাব"), ("কালকে অফিস", "কাল-কে অফিস")])
        self.assertEqual((m["norm_wer"], m["norm_cer"]), (0.0, 0.0))
        self.assertGreater(m["raw_wer"], 0.0); self.assertGreater(m["raw_cer"], 0.0)


if __name__ == "__main__":
    unittest.main()

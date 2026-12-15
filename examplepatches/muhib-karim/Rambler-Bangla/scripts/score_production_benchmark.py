#!/usr/bin/env python3
"""Validate and score the Rambler Bangla v37.1.0 production benchmark suite."""
from pathlib import Path
import sys

_HERE = str(Path(__file__).resolve().parent)
if _HERE not in sys.path:
    sys.path.insert(0, _HERE)

from benchmark_scorer_core import (  # noqa: E402
    DEFAULT_EVAL, GateResult, ROOT, STANDARD_REQUIRED_FIELDS as REQUIRED_FIELDS,
    evaluate_curated_suite_gates, is_well_formed_bengali, load_jsonl,
    render_summary as _render_summary, run_cli, validate_c3_c6_c7_case, validate_cases,
)

DEFAULT_BENCHMARK = ROOT / "tests/dictation/production_benchmark_v37.jsonl"
DEFAULT_REPORT = ROOT / "extensions/rambler-enhancements/build/reports/production_benchmark_v37.json"
EXPECTED_CATEGORY_COUNTS = {
    "C1_pure_bangla_asr": 70, "C2_mixed_code_switch": 80, "C3_english_passthrough": 80,
    "C4_protected_spans": 50, "C5_punctuation_numerals": 40, "C6_bd_colloquial_verbs": 50,
    "C7_context_lm_homophones": 75, "C8_contractions_apostrophes": 40, "C9_loanwords_g2p": 50,
    "C10_morphophonemics_enclitics": 30, "C11_unicode_edge_cases": 20, "C12_real_device_regressions": 15,
}
EXPECTED_CURATED_TOTAL = sum(EXPECTED_CATEGORY_COUNTS.values())
EXPECTED_C7_POSITIVE, EXPECTED_C7_NEGATIVE, EXPECTED_C3_EN, EXPECTED_C3_MIXED = 35, 40, 40, 40
EXPECTED_EVAL_TOTAL, EXPECTED_EVAL_BN, EXPECTED_EVAL_MIXED = 353, 275, 78
EXPECTED_COMBINED_TOTAL = EXPECTED_CURATED_TOTAL + EXPECTED_EVAL_TOTAL
ALLOWED_MODES = frozenset({"pure_bn", "mixed", "en", "pure_bn_ascii_digits"})
MIN_LEXICON_WORDS, MIN_LM_VOCAB, MIN_LOAN_TABLE_ENTRIES = 150000, 30000, 20000
MAX_MEAN_LATENCY_MS, MAX_P95_LATENCY_MS, MAX_SINGLE_LATENCY_MS = 2.0, 5.0, 50.0


def validate_benchmark(cases, eval_items=None):
    counts = {"c3_en": 0, "c3_mixed": 0, "c7_pos": 0, "c7_neg": 0}

    def _on_finish(errors):
        if counts["c7_pos"] != EXPECTED_C7_POSITIVE:
            errors.append("C7 positive count %d != expected %d" % (counts["c7_pos"], EXPECTED_C7_POSITIVE))
        if counts["c7_neg"] != EXPECTED_C7_NEGATIVE:
            errors.append("C7 negative count %d != expected %d" % (counts["c7_neg"], EXPECTED_C7_NEGATIVE))
        if counts["c3_en"] != EXPECTED_C3_EN or counts["c3_mixed"] != EXPECTED_C3_MIXED:
            errors.append("C3 mode split en=%d mixed=%d != expected en=%d mixed=%d" % (counts["c3_en"], counts["c3_mixed"], EXPECTED_C3_EN, EXPECTED_C3_MIXED))

    return validate_cases(
        cases, required_fields=REQUIRED_FIELDS, expected_category_counts=EXPECTED_CATEGORY_COUNTS,
        allowed_modes=ALLOWED_MODES, eval_items=eval_items,
        on_case=lambda item, err: validate_c3_c6_c7_case(item, counts, err), on_finish=_on_finish,
    )


def evaluate_gates(report):
    return evaluate_curated_suite_gates(
        report, expected_category_counts=EXPECTED_CATEGORY_COUNTS,
        expected_c7_pos=EXPECTED_C7_POSITIVE, expected_c7_neg=EXPECTED_C7_NEGATIVE,
        expected_eval_total=EXPECTED_EVAL_TOTAL, expected_eval_bn=EXPECTED_EVAL_BN, expected_eval_mixed=EXPECTED_EVAL_MIXED,
        min_lex=MIN_LEXICON_WORDS, min_lm=MIN_LM_VOCAB, min_loan=MIN_LOAN_TABLE_ENTRIES,
        max_mean=MAX_MEAN_LATENCY_MS, max_p95=MAX_P95_LATENCY_MS, max_single=MAX_SINGLE_LATENCY_MS,
        c4_desc="C4 Protected spans (URL/email/handle/hashtag/time/alphanum) 100.0%",
    )


def render_summary(validation_errors, gate_results=None, report=None):
    return _render_summary(
        validation_errors, gate_results, report, title="Rambler Bangla v37.1.0 Production Benchmark Scorer",
        banner="PRODUCTION_BENCHMARK", expected_total=EXPECTED_CURATED_TOTAL,
        n_categories=len(EXPECTED_CATEGORY_COUNTS), gate_id_width=32,
    )


def main(argv=None):
    return run_cli(
        argv, description="Validate the v37.1.0 production benchmark JSONL and score JVM benchmark JSON reports.",
        default_benchmark=DEFAULT_BENCHMARK, default_eval=DEFAULT_EVAL, default_report=DEFAULT_REPORT,
        validate_fn=validate_benchmark, evaluate_fn=evaluate_gates, render_fn=render_summary,
    )


if __name__ == "__main__":
    sys.exit(main())

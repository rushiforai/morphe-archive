#!/usr/bin/env python3
"""Validate and score the Rambler Bangla v40 3,000-case Real-World Noisy BD ASR Benchmark."""
from collections import Counter
from pathlib import Path
import sys

_HERE = str(Path(__file__).resolve().parent)
if _HERE not in sys.path:
    sys.path.insert(0, _HERE)

from benchmark_scorer_core import (  # noqa: E402
    DEFAULT_EVAL,
    GateResult,
    ROOT,
    cat_stats,
    invariant_gate,
    is_well_formed_bengali,
    latency_gate,
    load_jsonl,
    render_summary as _render_summary,
    run_cli,
    validate_cases,
)

DEFAULT_BENCHMARK = ROOT / "tests/dictation/production_benchmark_v40_real_asr.jsonl"
DEFAULT_REPORT = ROOT / "extensions/rambler-enhancements/build/reports/production_benchmark_v40_real_asr.json"

EXPECTED_CATEGORY_COUNTS = {
    "V40_long_spoken_bd": 1000,
    "V40_noisy_asr_repairs": 700,
    "V40_real_codemix_bd": 600,
    "V40_unpunctuated_bd": 400,
    "V40_pure_english_guard": 300,
}
EXPECTED_TOTAL = sum(EXPECTED_CATEGORY_COUNTS.values())  # 3000
ALLOWED_MODES = frozenset({"pure_bn", "mixed", "pure_bn_autopunct_smart"})
REQUIRED_FIELDS = frozenset({
    "id", "category", "mode", "input", "expected_exact",
    "expected_end", "must_contain", "must_not_contain", "min_word_ratio",
})

MIN_LONG_SPOKEN_RATE, MIN_NOISY_REPAIR_RATE = 0.990, 0.900
MIN_CODEMIX_RATE, MIN_PUNCT_RATE = 0.950, 0.800
MAX_MEAN_LATENCY_MS, MAX_P95_LATENCY_MS, MAX_SINGLE_LATENCY_MS = 2.5, 8.0, 150.0


def validate_benchmark(cases, eval_items=None):
    """Validate v40 3,000-case real-world BD ASR benchmark cases; returns list of error strings."""
    punct_end_counts = Counter()

    def _on_case(item, errors):
        cid, cat, mode, inp = item["id"], item["category"], item["mode"], item["input"]
        exp_exact, exp_end, mc = item["expected_exact"], item["expected_end"], item["must_contain"]
        if cat == "V40_pure_english_guard":
            if mode != "mixed" or exp_exact != inp:
                errors.append("%s: pure_english_guard must use mode='mixed' and expected_exact == input" % cid)
        elif cat == "V40_unpunctuated_bd":
            if mode != "pure_bn_autopunct_smart" or exp_end not in ("?", "।"):
                errors.append("%s: unpunctuated_bd must use mode='pure_bn_autopunct_smart' and expected_end in ('?', '।')" % cid)
            else:
                punct_end_counts[exp_end] += 1
        elif cat == "V40_noisy_asr_repairs":
            if mode != "pure_bn" or not mc:
                errors.append("%s: noisy_asr_repairs requires mode='pure_bn' and non-empty must_contain" % cid)
        elif cat == "V40_real_codemix_bd":
            if mode != "mixed" or not mc:
                errors.append("%s: real_codemix_bd requires mode='mixed' and non-empty must_contain" % cid)
        elif cat == "V40_long_spoken_bd" and mode != "pure_bn":
            errors.append("%s: long_spoken_bd requires mode='pure_bn'" % cid)

    def _on_finish(errors):
        if punct_end_counts.get("?", 0) < 150 or punct_end_counts.get("।", 0) < 150:
            errors.append(
                "V40_unpunctuated_bd requires balanced '?' (>=150) and '।' (>=150); got %s"
                % dict(punct_end_counts)
            )

    return validate_cases(
        cases, required_fields=REQUIRED_FIELDS, expected_category_counts=EXPECTED_CATEGORY_COUNTS,
        allowed_modes=ALLOWED_MODES, eval_items=eval_items, v40_schema=True,
        on_case=_on_case, on_finish=_on_finish,
    )


def evaluate_gates(report):
    """Evaluate all 10 hard production gates against a v40 JVM benchmark JSON report."""
    curated = report.get("curated") or report
    cats = curated.get("categories") or {}
    inv, lat = report.get("invariants") or {}, report.get("latency_ms") or {}
    total, passed = int(curated.get("total", 0)), int(curated.get("passed", 0))
    en_t, en_p, en_r = cat_stats(cats, "V40_pure_english_guard")

    gates = [
        GateResult("G01_v40_3000_evaluated", "All 3,000 real-world BD ASR cases evaluated without crash",
                   total == EXPECTED_TOTAL, "%d/%d evaluated (passed=%d)" % (total, EXPECTED_TOTAL, passed)),
        GateResult("G02_pure_english_zero_fp", "Pure-English negative guard 300/300 (0.00% FP)",
                   en_t == EXPECTED_CATEGORY_COUNTS["V40_pure_english_guard"] and en_p == en_t,
                   "%d/%d (%.2f%%, fp=%d)" % (en_p, en_t, en_r * 100.0, max(0, en_t - en_p))),
    ]
    for gid, cat, desc, min_rate in (
        ("G03_long_spoken_bd_preservation", "V40_long_spoken_bd", "Long spoken BD zero-word-drop >= 99.0%", MIN_LONG_SPOKEN_RATE),
        ("G04_noisy_asr_repair_rate", "V40_noisy_asr_repairs", "Noisy ASR repair recall >= 90.0%", MIN_NOISY_REPAIR_RATE),
        ("G05_real_codemix_preservation", "V40_real_codemix_bd", "Real BD code-mix preservation >= 95.0%", MIN_CODEMIX_RATE),
        ("G06_unpunctuated_bd_accuracy", "V40_unpunctuated_bd", "Unpunctuated BD terminal punctuation >= 80.0%", MIN_PUNCT_RATE),
    ):
        t, p, r = cat_stats(cats, cat)
        gates.append(GateResult(gid, desc, t == EXPECTED_CATEGORY_COUNTS[cat] and r >= min_rate, "%d/%d (%.2f%%)" % (p, t, r * 100.0)))

    gates.extend([
        invariant_gate("G07_unicode_nfc_100pct", "Unicode NFC invariant across all 3,000 outputs", inv, EXPECTED_TOTAL, "nfc", ""),
        invariant_gate("G08_grapheme_well_formed_100pct", "Bengali grapheme well-formedness across all 3,000 outputs", inv, EXPECTED_TOTAL, "well_formed", ""),
        invariant_gate("G09_pipeline_idempotency_100pct", "Strict pipeline idempotency f(f(x)) == f(x) across all 3,000 cases", inv, EXPECTED_TOTAL, "idempotent", ""),
        latency_gate("G10_latency_sla", "Latency SLA (mean<=2.5ms, p95<=8.0ms, max<=150.0ms)", lat, EXPECTED_TOTAL, MAX_MEAN_LATENCY_MS, MAX_P95_LATENCY_MS, MAX_SINGLE_LATENCY_MS),
    ])
    return gates


def render_summary(validation_errors, gate_results=None, report=None):
    return _render_summary(
        validation_errors, gate_results, report,
        title="Rambler Bangla v40 3,000-Case Real-World BD ASR Benchmark Scorer",
        banner="PRODUCTION_BENCHMARK_V40",
        expected_total=EXPECTED_TOTAL, n_categories=len(EXPECTED_CATEGORY_COUNTS),
        cases_label="cases", fail_heading="SAMPLE FAILING CASES", max_failures=15, include_expected=False,
    )


def main(argv=None):
    return run_cli(
        argv,
        description="Validate the v40 3,000-case real-world BD ASR JSONL and score JVM benchmark JSON reports.",
        default_benchmark=DEFAULT_BENCHMARK, default_eval=DEFAULT_EVAL, default_report=DEFAULT_REPORT,
        validate_fn=validate_benchmark, evaluate_fn=evaluate_gates, render_fn=render_summary,
    )


if __name__ == "__main__":
    sys.exit(main())

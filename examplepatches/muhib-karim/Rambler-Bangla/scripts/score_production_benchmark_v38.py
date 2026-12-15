#!/usr/bin/env python3
"""Validate and score the Rambler Bangla v37.2.0 (v38) 2,653-case production benchmark suite."""
from pathlib import Path
import sys

_HERE = str(Path(__file__).resolve().parent)
if _HERE not in sys.path:
    sys.path.insert(0, _HERE)

from benchmark_scorer_core import (  # noqa: E402
    DEFAULT_EVAL, FULL_ALLOWED_MODES as ALLOWED_MODES, GateResult, ROOT,
    STANDARD_REQUIRED_FIELDS as REQUIRED_FIELDS, cat_stats, evaluate_curated_suite_gates,
    is_well_formed_bengali, load_jsonl, render_summary as _render_summary, run_cli,
    validate_c3_c6_c7_case, validate_cases,
)

DEFAULT_BENCHMARK = ROOT / "tests/dictation/production_benchmark_v38.jsonl"
DEFAULT_REPORT = ROOT / "extensions/rambler-enhancements/build/reports/production_benchmark_v38.json"
EXPECTED_CATEGORY_COUNTS = {
    "C1_pure_bangla_asr": 250, "C2_mixed_code_switch": 250, "C3_english_passthrough": 200,
    "C4_protected_spans": 150, "C5_punctuation_numerals": 150, "C6_bd_colloquial_verbs": 200,
    "C7_context_lm_homophones": 200, "C8_contractions_apostrophes": 100, "C9_loanwords_g2p": 200,
    "C10_morphophonemics_enclitics": 100, "C11_unicode_edge_cases": 100, "C12_real_device_regressions": 100,
    "C13_bangla_itn_and_spoken_commands": 150, "C14_auto_punctuation_and_rblm_v3": 150,
}
EXPECTED_CURATED_TOTAL = sum(EXPECTED_CATEGORY_COUNTS.values())
EXPECTED_C3_EN, EXPECTED_C3_MIXED, EXPECTED_C7_POSITIVE, EXPECTED_C7_NEGATIVE = 100, 100, 100, 100
EXPECTED_C13_ITN, EXPECTED_C13_SPOKEN_CMD = 90, 60
EXPECTED_C14_SMART, EXPECTED_C14_DARI, EXPECTED_C14_RBLM = 90, 25, 35
EXPECTED_EVAL_TOTAL, EXPECTED_EVAL_BN, EXPECTED_EVAL_MIXED = 353, 275, 78
EXPECTED_COMBINED_TOTAL = EXPECTED_CURATED_TOTAL + EXPECTED_EVAL_TOTAL
MIN_LEXICON_WORDS, MIN_LM_VOCAB, MIN_LOAN_TABLE_ENTRIES = 150000, 30000, 20000
MAX_MEAN_LATENCY_MS, MAX_P95_LATENCY_MS, MAX_SINGLE_LATENCY_MS = 2.0, 5.0, 50.0


def validate_benchmark(cases, eval_items=None):
    counts = {k: 0 for k in ("c3_en", "c3_mixed", "c7_pos", "c7_neg", "c13_itn", "c13_cmd", "c14_smart", "c14_dari", "c14_rblm")}
    c13_map = {"pure_bn_itn": "c13_itn", "pure_bn_spoken_cmd": "c13_cmd"}
    c14_map = {"pure_bn_autopunct_smart": "c14_smart", "pure_bn_autopunct_dari": "c14_dari", "pure_bn": "c14_rblm"}

    def _on_case(item, errors):
        validate_c3_c6_c7_case(item, counts, errors)
        cid, cat, mode = item["id"], item["category"], item["mode"]
        if cat == "C13_bangla_itn_and_spoken_commands":
            if mode in c13_map:
                counts[c13_map[mode]] += 1
            else:
                errors.append("%s: C13 case must use mode 'pure_bn_itn' or 'pure_bn_spoken_cmd', got %r" % (cid, mode))
        elif cat == "C14_auto_punctuation_and_rblm_v3":
            if mode in c14_map:
                counts[c14_map[mode]] += 1
            else:
                errors.append("%s: C14 case must use mode 'pure_bn_autopunct_smart', 'pure_bn_autopunct_dari', or 'pure_bn', got %r" % (cid, mode))

    def _on_finish(errors):
        if counts["c3_en"] != EXPECTED_C3_EN or counts["c3_mixed"] != EXPECTED_C3_MIXED:
            errors.append("C3 mode split en=%d mixed=%d != expected en=%d mixed=%d" % (counts["c3_en"], counts["c3_mixed"], EXPECTED_C3_EN, EXPECTED_C3_MIXED))
        if counts["c7_pos"] != EXPECTED_C7_POSITIVE:
            errors.append("C7 positive count %d != expected %d" % (counts["c7_pos"], EXPECTED_C7_POSITIVE))
        if counts["c7_neg"] != EXPECTED_C7_NEGATIVE:
            errors.append("C7 negative count %d != expected %d" % (counts["c7_neg"], EXPECTED_C7_NEGATIVE))
        if counts["c13_itn"] != EXPECTED_C13_ITN or counts["c13_cmd"] != EXPECTED_C13_SPOKEN_CMD:
            errors.append("C13 mode split itn=%d spoken_cmd=%d != expected itn=%d spoken_cmd=%d" % (counts["c13_itn"], counts["c13_cmd"], EXPECTED_C13_ITN, EXPECTED_C13_SPOKEN_CMD))
        if (counts["c14_smart"], counts["c14_dari"], counts["c14_rblm"]) != (EXPECTED_C14_SMART, EXPECTED_C14_DARI, EXPECTED_C14_RBLM):
            errors.append("C14 mode split smart=%d dari=%d rblm=%d != expected smart=%d dari=%d rblm=%d" % (
                counts["c14_smart"], counts["c14_dari"], counts["c14_rblm"], EXPECTED_C14_SMART, EXPECTED_C14_DARI, EXPECTED_C14_RBLM,
            ))

    return validate_cases(
        cases, required_fields=REQUIRED_FIELDS, expected_category_counts=EXPECTED_CATEGORY_COUNTS,
        allowed_modes=ALLOWED_MODES, eval_items=eval_items, on_case=_on_case, on_finish=_on_finish,
    )


def evaluate_gates(report):
    gates = evaluate_curated_suite_gates(
        report, expected_category_counts=EXPECTED_CATEGORY_COUNTS,
        expected_c7_pos=EXPECTED_C7_POSITIVE, expected_c7_neg=EXPECTED_C7_NEGATIVE,
        expected_eval_total=EXPECTED_EVAL_TOTAL, expected_eval_bn=EXPECTED_EVAL_BN, expected_eval_mixed=EXPECTED_EVAL_MIXED,
        min_lex=MIN_LEXICON_WORDS, min_lm=MIN_LM_VOCAB, min_loan=MIN_LOAN_TABLE_ENTRIES,
        max_mean=MAX_MEAN_LATENCY_MS, max_p95=MAX_P95_LATENCY_MS, max_single=MAX_SINGLE_LATENCY_MS,
        require_ml_models=True, c3_desc="C3 English passthrough 200/200 byte-identical",
        c4_desc="C4 Protected spans (URL/email/handle/hashtag/semver/IPv4/time/alphanum) 150/150",
        c6_desc="C6 BD colloquial verbs 200/200 (0.00% FP)",
    )
    curated = report.get("curated") or {}
    cats, c13, c14 = curated.get("categories") or {}, curated.get("c13_breakdown") or {}, curated.get("c14_breakdown") or {}
    c13_t, c13_p, _ = cat_stats(cats, "C13_bangla_itn_and_spoken_commands")
    itn_t, itn_p, cmd_t, cmd_p = (int(c13.get(k, 0)) for k in ("itn_total", "itn_passed", "spoken_cmd_total", "spoken_cmd_passed"))
    c14_t, c14_p, _ = cat_stats(cats, "C14_auto_punctuation_and_rblm_v3")
    sm_t, sm_p, dr_t, dr_p, rb_t, rb_p = (int(c14.get(k, 0)) for k in ("smart_total", "smart_passed", "dari_total", "dari_passed", "rblm_total", "rblm_passed"))
    gates.extend([
        GateResult(
            "G13_itn_and_spoken_commands_accuracy", "C13 Bangla ITN (90/90) & Spoken Edit Commands (60/60) 150/150",
            c13_t == EXPECTED_CATEGORY_COUNTS["C13_bangla_itn_and_spoken_commands"] and c13_p == c13_t
            and (itn_t, itn_p, cmd_t, cmd_p) == (EXPECTED_C13_ITN, EXPECTED_C13_ITN, EXPECTED_C13_SPOKEN_CMD, EXPECTED_C13_SPOKEN_CMD),
            "total=%d/%d itn=%d/%d spoken_cmd=%d/%d" % (c13_p, c13_t, itn_p, itn_t, cmd_p, cmd_t),
        ),
        GateResult(
            "G14_autopunct_and_rblm_v3_accuracy", "C14 Auto-Punctuation (smart 90, dari 25) & RBLM v3 merges (35) 150/150",
            c14_t == EXPECTED_CATEGORY_COUNTS["C14_auto_punctuation_and_rblm_v3"] and c14_p == c14_t
            and (sm_t, sm_p, dr_t, dr_p, rb_t, rb_p) == (EXPECTED_C14_SMART, EXPECTED_C14_SMART, EXPECTED_C14_DARI, EXPECTED_C14_DARI, EXPECTED_C14_RBLM, EXPECTED_C14_RBLM),
            "total=%d/%d smart=%d/%d dari=%d/%d rblm=%d/%d" % (c14_p, c14_t, sm_p, sm_t, dr_p, dr_t, rb_p, rb_t),
        ),
    ])
    return gates


def render_summary(validation_errors, gate_results=None, report=None):
    return _render_summary(
        validation_errors, gate_results, report, title="Rambler Bangla v37.2.0 (v38) Production Benchmark Scorer",
        banner="PRODUCTION_BENCHMARK_V38", expected_total=EXPECTED_CURATED_TOTAL, n_categories=len(EXPECTED_CATEGORY_COUNTS),
    )


def main(argv=None):
    return run_cli(
        argv, description="Validate the v37.2.0 (v38) 2,300-case production benchmark JSONL and score JVM benchmark JSON reports.",
        default_benchmark=DEFAULT_BENCHMARK, default_eval=DEFAULT_EVAL, default_report=DEFAULT_REPORT,
        validate_fn=validate_benchmark, evaluate_fn=evaluate_gates, render_fn=render_summary,
    )


if __name__ == "__main__":
    sys.exit(main())

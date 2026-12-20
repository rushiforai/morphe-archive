#!/usr/bin/env python3
"""Validate and score the Rambler Bangla v39 Spoken Bangladeshi 120-case benchmark suite."""
from pathlib import Path
import sys

_HERE = str(Path(__file__).resolve().parent)
if _HERE not in sys.path: sys.path.insert(0, _HERE)

from benchmark_scorer_core import (  # noqa: E402
    DEFAULT_EVAL, FULL_ALLOWED_MODES as ALLOWED_MODES, GateResult, ROOT, STANDARD_REQUIRED_FIELDS as REQUIRED_FIELDS,
    all_categories_gate, cat_stats, invariant_gate, is_well_formed_bengali, latency_gate, load_jsonl,
    render_summary as _render_summary, run_cli, validate_cases,
)

DEFAULT_BENCHMARK, DEFAULT_REPORT = ROOT / "tests/dictation/production_benchmark_v39_spoken_bd.jsonl", ROOT / "extensions/rambler-enhancements/build/reports/production_benchmark_v39_spoken_bd.json"
EXPECTED_CATEGORY_COUNTS = {"en_loan_bangla_kbd": 30, "rblr_llm_garbled_repair": 30, "spoken_bd_colloquial": 25, "bangla_only_hyphen_join": 15, "zero_fp_negative_guards": 20}
EXPECTED_TOTAL, MAX_MEAN_LATENCY_MS, MAX_P95_LATENCY_MS, MAX_SINGLE_LATENCY_MS = sum(EXPECTED_CATEGORY_COUNTS.values()), 2.0, 5.0, 50.0

def validate_benchmark(cases, eval_items=None):
    hy = {"join": 0, "keep": 0, "mixed": 0}
    def _on_case(item, errors):
        cid, cat, mode, inp, exp, exact = item["id"], item["category"], item["mode"], item["input"], item["expected"], item["exact"]
        if cat == "en_loan_bangla_kbd":
            if mode != "pure_bn": errors.append(f"{cid}: en_loan_bangla_kbd must use mode 'pure_bn', got {mode!r}")
            if inp == exp: errors.append(f"{cid}: en_loan_bangla_kbd must transliterate input (input != expected)")
        elif cat == "rblr_llm_garbled_repair":
            if mode != "pure_bn": errors.append(f"{cid}: rblr_llm_garbled_repair must use mode 'pure_bn', got {mode!r}")
            if inp == exp: errors.append(f"{cid}: rblr_llm_garbled_repair must repair garbled input (input != expected)")
        elif cat == "spoken_bd_colloquial" and mode != "pure_bn": errors.append(f"{cid}: spoken_bd_colloquial must use mode 'pure_bn', got {mode!r}")
        elif cat == "bangla_only_hyphen_join":
            if mode == "pure_bn": hy["join" if inp != exp else "keep"] += 1
            elif mode == "mixed":
                if inp != exp: errors.append(f"{cid}: mixed-mode hyphen case must preserve Latin-Bangla hyphen intact")
                else: hy["mixed"] += 1
            else: errors.append(f"{cid}: bangla_only_hyphen_join must use 'pure_bn' or 'mixed', got {mode!r}")
        elif cat == "zero_fp_negative_guards" and (inp != exp or not exact): errors.append(f"{cid}: zero_fp_negative_guards must preserve input byte-for-byte (exact=true)")
    def _on_finish(errors):
        if hy["join"] < 4 or hy["keep"] < 1 or hy["mixed"] < 2:
            errors.append(f"bangla_only_hyphen_join requires pure_bn joins (>=4), pure_bn keeps (>=1), and mixed keeps (>=2); got join={hy['join']} keep={hy['keep']} mixed={hy['mixed']}")
    return validate_cases(cases, required_fields=REQUIRED_FIELDS, expected_category_counts=EXPECTED_CATEGORY_COUNTS, allowed_modes=ALLOWED_MODES, eval_items=eval_items, require_non_empty_text=True, on_case=_on_case, on_finish=_on_finish)

def evaluate_gates(report):
    curated = report.get("curated") or report; cats, inv, lat = curated.get("categories") or {}, report.get("invariants") or {}, report.get("latency_ms") or {}
    c_t, c_p = int(curated.get("total", 0)), int(curated.get("passed", 0)); c_f = int(curated.get("failed", c_t - c_p))
    inv_t, nfc_p, wf_p = int(inv.get("total_checked", 0)), int(inv.get("nfc_passed", 0)), int(inv.get("well_formed_passed", 0))
    nfc_v, wf_v = int(inv.get("nfc_violations", inv_t - nfc_p)), int(inv.get("well_formed_violations", inv_t - wf_p))
    return [
        GateResult("G01_v39_overall_120_pass", "V39 spoken BD benchmark 120/120 pass", c_t == EXPECTED_TOTAL and c_p == EXPECTED_TOTAL and c_f == 0, f"{c_p}/{c_t} passed (failed={c_f})"),
        all_categories_gate("G02_all_5_categories_100pct", "All 5 spoken BD categories at 100.0%", cats, EXPECTED_CATEGORY_COUNTS),
        *[GateResult(gid, desc, t == EXPECTED_CATEGORY_COUNTS[cat] and p == EXPECTED_CATEGORY_COUNTS[cat], f"{p}/{t} passed (fp/fail={max(0, t - p)})")
          for gid, cat, desc in (("G03_en_loan_bangla_kbd_100pct", "en_loan_bangla_kbd", "Live Bangla-kbd English loanwords 30/30"), ("G04_rblr_llm_garbled_repair_100pct", "rblr_llm_garbled_repair", "Garbled LLM Bengali repair 30/30"),
                                 ("G05_spoken_bd_colloquial_100pct", "spoken_bd_colloquial", "Dhaka/BD spoken colloquialisms 25/25"), ("G06_bangla_only_hyphen_join_100pct", "bangla_only_hyphen_join", "Bangla-only hyphen join & mixed guard 15/15"),
                                 ("G07_zero_fp_negative_guards", "zero_fp_negative_guards", "Valid Bengali negative guards 20/20 (0.00% FP)"))
          for t, p, _ in (cat_stats(cats, cat),)],
        GateResult("G08_unicode_nfc_and_well_formed", "Unicode NFC & Bengali grapheme well-formedness across all 120 cases",
                   inv_t == EXPECTED_TOTAL and nfc_p == EXPECTED_TOTAL and nfc_v == 0 and wf_p == EXPECTED_TOTAL and wf_v == 0, f"nfc={nfc_p}/{inv_t} wf={wf_p}/{inv_t}"),
        invariant_gate("G09_pipeline_idempotency", "Pipeline idempotency f(f(x)) == f(x) across all 120 cases", inv, EXPECTED_TOTAL, "idempotent", "idempotent"),
        latency_gate("G10_latency_sla", "Latency SLA (mean<=2ms, p95<=5ms, max<=50ms)", lat, EXPECTED_TOTAL, MAX_MEAN_LATENCY_MS, MAX_P95_LATENCY_MS, MAX_SINGLE_LATENCY_MS),
    ]

def render_summary(validation_errors, gate_results=None, report=None):
    return _render_summary(validation_errors, gate_results, report, title="Rambler Bangla v39 Spoken Bangladeshi Production Benchmark Scorer",
                           banner="PRODUCTION_BENCHMARK_V39", expected_total=EXPECTED_TOTAL, n_categories=len(EXPECTED_CATEGORY_COUNTS))

def main(argv=None):
    return run_cli(argv, description="Validate the v39 120-case Spoken Bangladeshi benchmark JSONL and score JVM benchmark JSON reports.",
                   default_benchmark=DEFAULT_BENCHMARK, default_eval=DEFAULT_EVAL, default_report=DEFAULT_REPORT,
                   validate_fn=validate_benchmark, evaluate_fn=evaluate_gates, render_fn=render_summary)

if __name__ == "__main__":
    sys.exit(main())

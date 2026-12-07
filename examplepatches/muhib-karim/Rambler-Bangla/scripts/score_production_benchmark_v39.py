#!/usr/bin/env python3
"""Validate and score the Rambler Bangla v39 Spoken Bangladeshi 120-case benchmark suite.

Validates:
  1. `tests/dictation/production_benchmark_v39_spoken_bd.jsonl` schema, uniqueness,
     exact category counts (120 curated cases across 5 spoken BD categories),
     Unicode NFC normalization, Bengali grapheme well-formedness, non-vacuous
     assertions, category invariants, and zero overlap/leakage against
     `tests/dictation/bangla_eval.jsonl`.
  2. JVM benchmark JSON report emitted by a v39 benchmark runner against 10 hard
     production gates covering accuracy, 0.00% FP negative guards, NFC/grapheme
     well-formedness, idempotency, and latency SLAs.

Standard library only, Python 3.8+.

Usage:
    python3 scripts/score_production_benchmark_v39.py --validate-only
    python3 scripts/score_production_benchmark_v39.py --report build/reports/production_benchmark_v39_spoken_bd.json
"""
import argparse
import json
import sys
import unicodedata
from collections import Counter
from dataclasses import dataclass
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_BENCHMARK = ROOT / "tests/dictation/production_benchmark_v39_spoken_bd.jsonl"
DEFAULT_EVAL = ROOT / "tests/dictation/bangla_eval.jsonl"
DEFAULT_REPORT = (
    ROOT / "extensions/rambler-enhancements/build/reports/production_benchmark_v39_spoken_bd.json"
)

EXPECTED_CATEGORY_COUNTS = {
    "en_loan_bangla_kbd": 30,
    "rblr_llm_garbled_repair": 30,
    "spoken_bd_colloquial": 25,
    "bangla_only_hyphen_join": 15,
    "zero_fp_negative_guards": 20,
}
EXPECTED_TOTAL = sum(EXPECTED_CATEGORY_COUNTS.values())  # 120

ALLOWED_MODES = frozenset({
    "pure_bn",
    "mixed",
    "en",
    "pure_bn_ascii_digits",
    "pure_bn_autopunct_smart",
    "pure_bn_autopunct_dari",
    "pure_bn_itn",
    "pure_bn_spoken_cmd",
})
REQUIRED_FIELDS = frozenset({
    "id",
    "category",
    "mode",
    "input",
    "expected",
    "must_contain",
    "must_not_contain",
    "exact",
})

# Latency SLAs for Gate 10
MAX_MEAN_LATENCY_MS = 2.0
MAX_P95_LATENCY_MS = 5.0
MAX_SINGLE_LATENCY_MS = 50.0


def _is_bn_sign(ch):
    code = ord(ch)
    return (0x09BE <= code <= 0x09CC) or code == 0x09D7


def _is_bn_base(ch):
    code = ord(ch)
    return (0x0995 <= code <= 0x09B9) or (0x09DC <= code <= 0x09DF) or code == 0x09BC


def _is_bn_word_char(ch):
    code = ord(ch)
    if 0x0980 <= code <= 0x09FF:
        if 0x09E6 <= code <= 0x09EF:
            return False
        return code not in (0x0964, 0x0965, 0x09F7)
    return code in (0x200C, 0x200D)


def is_well_formed_bengali(text):
    """Return True if text has no orphan matras, double nuktas, illegal jofola, or trailing hasanta."""
    if not text:
        return True
    n = len(text)
    for i, ch in enumerate(text):
        if _is_bn_sign(ch):
            if i == 0 or not _is_bn_base(text[i - 1]):
                return False
        if ch == "\u09bc" and i > 0 and text[i - 1] in ("\u09bc", "\u09dc", "\u09dd", "\u09df"):
            return False
        if ch == "\u09df" and i > 0 and text[i - 1] == "\u09cd":
            return False
        if ch == "\u09bc" and i >= 2 and text[i - 1] == "\u09af" and text[i - 2] == "\u09cd":
            return False
        if ch == "\u09cd":
            if i + 1 == n or not _is_bn_word_char(text[i + 1]):
                return False
    return True


def load_jsonl(path):
    """Load non-empty JSONL records with 1-based line numbers."""
    items = []
    for lineno, raw in enumerate(Path(path).read_text(encoding="utf-8").splitlines(), 1):
        line = raw.strip()
        if not line:
            continue
        try:
            obj = json.loads(line)
        except ValueError as exc:
            raise ValueError("%s:%d: invalid JSON (%s)" % (path, lineno, exc))
        if not isinstance(obj, dict):
            raise ValueError("%s:%d: expected JSON object" % (path, lineno))
        items.append((lineno, obj))
    return items


def validate_benchmark(cases, eval_items=None):
    """Validate v39 spoken BD benchmark cases and return a list of error strings (empty = valid)."""
    errors = []
    seen_ids = set()
    seen_mode_inputs = set()
    cat_counts = Counter()
    hy_pure_join = 0
    hy_pure_keep = 0
    hy_mixed_keep = 0

    eval_says = set()
    if eval_items is not None:
        for item in eval_items:
            say = item.get("say", "")
            if isinstance(say, str) and say.strip():
                eval_says.add(unicodedata.normalize("NFC", say).strip())

    for idx, item in enumerate(cases, 1):
        if not isinstance(item, dict):
            errors.append("case #%d: record must be a JSON object" % idx)
            continue

        keys = set(item.keys())
        missing = REQUIRED_FIELDS - keys
        extra = keys - REQUIRED_FIELDS
        if missing:
            errors.append("case #%d: missing fields %s" % (idx, sorted(missing)))
            continue
        if extra:
            errors.append("case #%d (%s): unexpected fields %s" % (idx, item.get("id"), sorted(extra)))

        cid = item["id"]
        cat = item["category"]
        mode = item["mode"]
        inp = item["input"]
        exp = item["expected"]
        mc = item["must_contain"]
        mnc = item["must_not_contain"]
        exact = item["exact"]

        if not isinstance(cid, str) or not cid.strip():
            errors.append("case #%d: id must be a non-empty string" % idx)
        elif cid in seen_ids:
            errors.append("duplicate id: %s" % cid)
        else:
            seen_ids.add(cid)

        if cat not in EXPECTED_CATEGORY_COUNTS:
            errors.append("%s: unknown category %r" % (cid, cat))
        else:
            cat_counts[cat] += 1

        if mode not in ALLOWED_MODES:
            errors.append("%s: invalid mode %r" % (cid, mode))

        if not isinstance(inp, str) or not inp.strip():
            errors.append("%s: input must be non-empty str" % cid)
            continue
        if not isinstance(exp, str) or not exp.strip():
            errors.append("%s: expected must be non-empty str" % cid)
            continue
        if not isinstance(exact, bool):
            errors.append("%s: exact must be bool" % cid)
        if not isinstance(mc, list) or not all(isinstance(x, str) and x for x in mc):
            errors.append("%s: must_contain must be list of non-empty strings" % cid)
            mc = []
        if not isinstance(mnc, list) or not all(isinstance(x, str) and x for x in mnc):
            errors.append("%s: must_not_contain must be list of non-empty strings" % cid)
            mnc = []

        key = (mode, inp)
        if key in seen_mode_inputs:
            errors.append("%s: duplicate (mode, input) = (%s, %r)" % (cid, mode, inp))
        else:
            seen_mode_inputs.add(key)

        if not exact and not mc and not mnc:
            errors.append("%s: exact=false requires non-empty must_contain or must_not_contain" % cid)

        if exact:
            for needle in mc:
                if needle not in exp:
                    errors.append("%s: must_contain %r absent from exact expected" % (cid, needle))
        for forbidden in mnc:
            if forbidden in exp:
                errors.append("%s: must_not_contain %r present in expected" % (cid, forbidden))

        if not unicodedata.is_normalized("NFC", exp):
            errors.append("%s: expected is not Unicode NFC" % cid)
        if not is_well_formed_bengali(exp):
            errors.append("%s: expected fails Bengali well-formedness check" % cid)

        if eval_says:
            norm_in = unicodedata.normalize("NFC", inp).strip()
            norm_exp = unicodedata.normalize("NFC", exp).strip()
            if norm_in in eval_says:
                errors.append("%s: input leaks/overlaps bangla_eval.jsonl" % cid)
            if norm_exp in eval_says:
                errors.append("%s: expected leaks/overlaps bangla_eval.jsonl" % cid)

        if cat == "en_loan_bangla_kbd":
            if mode != "pure_bn":
                errors.append("%s: en_loan_bangla_kbd must use mode 'pure_bn', got %r" % (cid, mode))
            if inp == exp:
                errors.append("%s: en_loan_bangla_kbd must transliterate input (input != expected)" % cid)

        elif cat == "rblr_llm_garbled_repair":
            if mode != "pure_bn":
                errors.append("%s: rblr_llm_garbled_repair must use mode 'pure_bn', got %r" % (cid, mode))
            if inp == exp:
                errors.append("%s: rblr_llm_garbled_repair must repair garbled input (input != expected)" % cid)

        elif cat == "spoken_bd_colloquial":
            if mode != "pure_bn":
                errors.append("%s: spoken_bd_colloquial must use mode 'pure_bn', got %r" % (cid, mode))

        elif cat == "bangla_only_hyphen_join":
            if mode == "pure_bn":
                if inp != exp:
                    hy_pure_join += 1
                else:
                    hy_pure_keep += 1
            elif mode == "mixed":
                if inp != exp:
                    errors.append("%s: mixed-mode hyphen case must preserve Latin-Bangla hyphen intact" % cid)
                else:
                    hy_mixed_keep += 1
            else:
                errors.append("%s: bangla_only_hyphen_join must use 'pure_bn' or 'mixed', got %r" % (cid, mode))

        elif cat == "zero_fp_negative_guards":
            if inp != exp or not exact:
                errors.append("%s: zero_fp_negative_guards must preserve input byte-for-byte (exact=true)" % cid)

    if len(cases) != EXPECTED_TOTAL:
        errors.append("total curated cases %d != expected %d" % (len(cases), EXPECTED_TOTAL))

    for cat, expected_n in EXPECTED_CATEGORY_COUNTS.items():
        actual_n = cat_counts.get(cat, 0)
        if actual_n != expected_n:
            errors.append("category %s count %d != expected %d" % (cat, actual_n, expected_n))

    if hy_pure_join < 4 or hy_pure_keep < 1 or hy_mixed_keep < 2:
        errors.append(
            "bangla_only_hyphen_join requires pure_bn joins (>=4), pure_bn keeps (>=1), and mixed keeps (>=2); "
            "got join=%d keep=%d mixed=%d" % (hy_pure_join, hy_pure_keep, hy_mixed_keep)
        )

    return errors


@dataclass
class GateResult:
    gate_id: str
    description: str
    passed: bool
    detail: str


def evaluate_gates(report):
    """Evaluate all 10 hard production gates against a v39 spoken BD JVM benchmark JSON report."""
    curated = report.get("curated") or report
    categories = curated.get("categories") or {}
    inv = report.get("invariants") or {}
    lat = report.get("latency_ms") or {}

    gates = []

    c_total = int(curated.get("total", 0))
    c_pass = int(curated.get("passed", 0))
    c_fail = int(curated.get("failed", c_total - c_pass))
    gates.append(GateResult(
        "G01_v39_overall_120_pass",
        "V39 spoken BD benchmark 120/120 pass",
        c_total == EXPECTED_TOTAL and c_pass == EXPECTED_TOTAL and c_fail == 0,
        "%d/%d passed (failed=%d)" % (c_pass, c_total, c_fail),
    ))

    bad_cats = []
    for cat, exp_n in EXPECTED_CATEGORY_COUNTS.items():
        st = categories.get(cat)
        if not isinstance(st, dict):
            bad_cats.append("%s=missing" % cat)
            continue
        t = int(st.get("total", 0))
        p = int(st.get("passed", 0))
        if t != exp_n or p != exp_n:
            bad_cats.append("%s=%d/%d(exp %d)" % (cat, p, t, exp_n))
    gates.append(GateResult(
        "G02_all_5_categories_100pct",
        "All 5 spoken BD categories at 100.0%",
        len(bad_cats) == 0,
        "5/5 categories 100%" if not bad_cats else "; ".join(bad_cats),
    ))

    cat_gate_specs = (
        ("G03_en_loan_bangla_kbd_100pct", "en_loan_bangla_kbd", "Live Bangla-kbd English loanwords 30/30"),
        ("G04_rblr_llm_garbled_repair_100pct", "rblr_llm_garbled_repair", "Garbled LLM Bengali repair 30/30"),
        ("G05_spoken_bd_colloquial_100pct", "spoken_bd_colloquial", "Dhaka/BD spoken colloquialisms 25/25"),
        ("G06_bangla_only_hyphen_join_100pct", "bangla_only_hyphen_join", "Bangla-only hyphen join & mixed guard 15/15"),
        ("G07_zero_fp_negative_guards", "zero_fp_negative_guards", "Valid Bengali negative guards 20/20 (0.00% FP)"),
    )
    for gid, cat, desc in cat_gate_specs:
        st = categories.get(cat) or {}
        t = int(st.get("total", 0))
        p = int(st.get("passed", 0))
        exp_n = EXPECTED_CATEGORY_COUNTS[cat]
        gates.append(GateResult(
            gid,
            desc,
            t == exp_n and p == exp_n,
            "%d/%d passed (fp/fail=%d)" % (p, t, max(0, t - p)),
        ))

    inv_t = int(inv.get("total_checked", 0))
    nfc_p = int(inv.get("nfc_passed", 0))
    nfc_v = int(inv.get("nfc_violations", inv_t - nfc_p))
    wf_p = int(inv.get("well_formed_passed", 0))
    wf_v = int(inv.get("well_formed_violations", inv_t - wf_p))
    gates.append(GateResult(
        "G08_unicode_nfc_and_well_formed",
        "Unicode NFC & Bengali grapheme well-formedness across all 120 cases",
        inv_t == EXPECTED_TOTAL and nfc_p == EXPECTED_TOTAL and nfc_v == 0 and wf_p == EXPECTED_TOTAL and wf_v == 0,
        "nfc=%d/%d wf=%d/%d" % (nfc_p, inv_t, wf_p, inv_t),
    ))

    id_p = int(inv.get("idempotent_passed", 0))
    id_v = int(inv.get("idempotent_violations", inv_t - id_p))
    gates.append(GateResult(
        "G09_pipeline_idempotency",
        "Pipeline idempotency f(f(x)) == f(x) across all 120 cases",
        inv_t == EXPECTED_TOTAL and id_p == EXPECTED_TOTAL and id_v == 0,
        "%d/%d idempotent (violations=%d)" % (id_p, inv_t, id_v),
    ))

    samples = int(lat.get("samples", 0))
    mean_ms = float(lat.get("mean", 999.0))
    p95_ms = float(lat.get("p95", 999.0))
    max_ms = float(lat.get("max", 999.0))
    gates.append(GateResult(
        "G10_latency_sla",
        "Latency SLA (mean<=2ms, p95<=5ms, max<=50ms)",
        (
            samples == EXPECTED_TOTAL
            and mean_ms <= MAX_MEAN_LATENCY_MS
            and p95_ms <= MAX_P95_LATENCY_MS
            and max_ms <= MAX_SINGLE_LATENCY_MS
        ),
        "samples=%d mean=%.3fms p95=%.3fms max=%.3fms" % (samples, mean_ms, p95_ms, max_ms),
    ))

    return gates


def render_summary(validation_errors, gate_results=None, report=None):
    lines = ["Rambler Bangla v39 Spoken Bangladeshi Production Benchmark Scorer"]
    if validation_errors:
        lines.append("SCHEMA VALIDATION: FAILED (%d errors)" % len(validation_errors))
        for err in validation_errors[:25]:
            lines.append("  - %s" % err)
        if len(validation_errors) > 25:
            lines.append("  ... and %d more" % (len(validation_errors) - 25))
    else:
        lines.append(
            "SCHEMA VALIDATION: PASS (%d curated cases, %d categories, 0 overlaps)"
            % (EXPECTED_TOTAL, len(EXPECTED_CATEGORY_COUNTS))
        )

    if gate_results is not None:
        lines.append("")
        passed_gates = sum(1 for g in gate_results if g.passed)
        lines.append("PRODUCTION GATES (%d/%d):" % (passed_gates, len(gate_results)))
        for g in gate_results:
            tag = "PASS" if g.passed else "FAIL"
            lines.append("  [%s] %-36s %s (%s)" % (tag, g.gate_id, g.description, g.detail))
        failures = (report or {}).get("failures") or []
        if failures:
            lines.append("")
            lines.append("FAILING CASES (%d total, showing up to 20):" % len(failures))
            for f in failures[:20]:
                lines.append(
                    "  - %s [%s/%s] %s | in=%r | exp=%r | got=%r"
                    % (
                        f.get("id"),
                        f.get("category"),
                        f.get("mode"),
                        f.get("reason"),
                        f.get("input"),
                        f.get("expected"),
                        f.get("actual"),
                    )
                )
        status = "PASS" if (not validation_errors and passed_gates == len(gate_results)) else "FAIL"
        lines.append("")
        lines.append(
            "PRODUCTION_BENCHMARK_V39 status=%s schema_errors=%d gates=%d/%d"
            % (status, len(validation_errors), passed_gates, len(gate_results))
        )
    else:
        status = "PASS" if not validation_errors else "FAIL"
        lines.append("")
        lines.append(
            "PRODUCTION_BENCHMARK_V39 status=%s schema_errors=%d"
            % (status, len(validation_errors))
        )
    return "\n".join(lines)


def main(argv=None):
    parser = argparse.ArgumentParser(
        description="Validate the v39 120-case Spoken Bangladeshi benchmark JSONL and score JVM benchmark JSON reports."
    )
    parser.add_argument("--benchmark", default=str(DEFAULT_BENCHMARK), help="v39 benchmark JSONL path")
    parser.add_argument("--eval", default=str(DEFAULT_EVAL), help="gold bangla_eval.jsonl path for overlap check")
    parser.add_argument("--report", default=None, help="JVM benchmark output JSON report path")
    parser.add_argument("--validate-only", action="store_true", help="only validate JSONL schema and exit")
    parser.add_argument("--json", dest="as_json", action="store_true", help="emit machine-readable JSON summary")
    args = parser.parse_args(argv)

    try:
        bench_rows = load_jsonl(args.benchmark)
        bench_cases = [obj for _, obj in bench_rows]
    except (OSError, ValueError) as exc:
        print("error: %s" % exc, file=sys.stderr)
        return 2

    eval_items = None
    eval_path = Path(args.eval)
    if eval_path.is_file():
        try:
            eval_items = [obj for _, obj in load_jsonl(eval_path)]
        except (OSError, ValueError) as exc:
            print("error: %s" % exc, file=sys.stderr)
            return 2

    validation_errors = validate_benchmark(bench_cases, eval_items)
    gate_results = None
    report = None

    if not args.validate_only:
        report_path = Path(args.report) if args.report else DEFAULT_REPORT
        if not report_path.is_file():
            print(
                "error: report not found: %s (pass --validate-only to check JSONL only)" % report_path,
                file=sys.stderr,
            )
            return 2
        try:
            report = json.loads(report_path.read_text(encoding="utf-8"))
        except (OSError, ValueError) as exc:
            print("error: invalid report JSON (%s)" % exc, file=sys.stderr)
            return 2
        gate_results = evaluate_gates(report)

    ok = not validation_errors and (gate_results is None or all(g.passed for g in gate_results))
    if args.as_json:
        payload = {
            "status": "PASS" if ok else "FAIL",
            "schema_errors": validation_errors,
            "gates": [
                {"id": g.gate_id, "description": g.description, "passed": g.passed, "detail": g.detail}
                for g in (gate_results or [])
            ],
        }
        print(json.dumps(payload, ensure_ascii=False, indent=2))
    else:
        print(render_summary(validation_errors, gate_results, report))
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())

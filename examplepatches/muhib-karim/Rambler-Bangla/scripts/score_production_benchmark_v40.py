#!/usr/bin/env python3
"""Validate and score the Rambler Bangla v40 3,000-case Real-World Noisy BD ASR Benchmark.

Validates:
  1. `tests/dictation/production_benchmark_v40_real_asr.jsonl` schema, uniqueness,
     exact 3,000-case distribution across 5 real-world categories, Unicode NFC,
     Bengali grapheme well-formedness, and zero overlap against `bangla_eval.jsonl`.
  2. JVM benchmark JSON report emitted by `RamblerProductionBenchmarkV40Test` against
     10 hard production gates covering 0.00% pure-EN FP, long-utterance zero-word-drop,
     noisy ASR repair recall, real code-mix preservation, auto-punctuation accuracy,
     100% NFC/well-formedness/idempotency, and latency SLAs.

Standard library only, Python 3.8+.
"""
import argparse
import json
import sys
import unicodedata
from collections import Counter
from dataclasses import dataclass
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_BENCHMARK = ROOT / "tests/dictation/production_benchmark_v40_real_asr.jsonl"
DEFAULT_EVAL = ROOT / "tests/dictation/bangla_eval.jsonl"
DEFAULT_REPORT = (
    ROOT / "extensions/rambler-enhancements/build/reports/production_benchmark_v40_real_asr.json"
)

EXPECTED_CATEGORY_COUNTS = {
    "V40_long_spoken_bd": 1000,
    "V40_noisy_asr_repairs": 700,
    "V40_real_codemix_bd": 600,
    "V40_unpunctuated_bd": 400,
    "V40_pure_english_guard": 300,
}
EXPECTED_TOTAL = sum(EXPECTED_CATEGORY_COUNTS.values())  # 3000

ALLOWED_MODES = frozenset({
    "pure_bn",
    "mixed",
    "pure_bn_autopunct_smart",
})
REQUIRED_FIELDS = frozenset({
    "id",
    "category",
    "mode",
    "input",
    "expected_exact",
    "expected_end",
    "must_contain",
    "must_not_contain",
    "min_word_ratio",
})

# Production Gate SLAs
MIN_LONG_SPOKEN_RATE = 0.990
MIN_NOISY_REPAIR_RATE = 0.900
MIN_CODEMIX_RATE = 0.950
MIN_PUNCT_RATE = 0.800
MAX_MEAN_LATENCY_MS = 2.5
MAX_P95_LATENCY_MS = 8.0
MAX_SINGLE_LATENCY_MS = 150.0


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
    """Validate v40 3,000-case real-world BD ASR benchmark cases; returns list of error strings."""
    errors = []
    seen_ids = set()
    seen_mode_inputs = set()
    cat_counts = Counter()
    punct_end_counts = Counter()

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
        exp_exact = item["expected_exact"]
        exp_end = item["expected_end"]
        mc = item["must_contain"]
        mnc = item["must_not_contain"]
        min_ratio = item["min_word_ratio"]

        if not isinstance(cid, str) or not cid.strip():
            errors.append("case #%d: id must be non-empty str" % idx)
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
        if not isinstance(exp_exact, str):
            errors.append("%s: expected_exact must be str" % cid)
        if not isinstance(exp_end, str):
            errors.append("%s: expected_end must be str" % cid)
        if not isinstance(mc, list) or not all(isinstance(x, str) and x for x in mc):
            errors.append("%s: must_contain must be list of non-empty strings" % cid)
        if not isinstance(mnc, list) or not all(isinstance(x, str) and x for x in mnc):
            errors.append("%s: must_not_contain must be list of non-empty strings" % cid)
        if not isinstance(min_ratio, (int, float)) or not (0.5 <= float(min_ratio) <= 1.0):
            errors.append("%s: min_word_ratio out of [0.5, 1.0]: %r" % (cid, min_ratio))

        key = (mode, inp)
        if key in seen_mode_inputs:
            errors.append("%s: duplicate (mode, input)" % cid)
        else:
            seen_mode_inputs.add(key)

        if not unicodedata.is_normalized("NFC", inp):
            errors.append("%s: input is not Unicode NFC" % cid)
        if not is_well_formed_bengali(inp):
            errors.append("%s: input fails Bengali grapheme well-formedness" % cid)
        if exp_exact and not unicodedata.is_normalized("NFC", exp_exact):
            errors.append("%s: expected_exact is not Unicode NFC" % cid)

        if eval_says and unicodedata.normalize("NFC", inp).strip() in eval_says:
            errors.append("%s: input overlaps locked bangla_eval.jsonl" % cid)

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
        elif cat == "V40_long_spoken_bd":
            if mode != "pure_bn":
                errors.append("%s: long_spoken_bd requires mode='pure_bn'" % cid)

    if len(cases) != EXPECTED_TOTAL:
        errors.append("total cases %d != expected %d" % (len(cases), EXPECTED_TOTAL))
    for cat, exp_n in EXPECTED_CATEGORY_COUNTS.items():
        actual_n = cat_counts.get(cat, 0)
        if actual_n != exp_n:
            errors.append("category %s count %d != expected %d" % (cat, actual_n, exp_n))
    if punct_end_counts.get("?", 0) < 150 or punct_end_counts.get("।", 0) < 150:
        errors.append(
            "V40_unpunctuated_bd requires balanced '?' (>=150) and '।' (>=150); got %s"
            % dict(punct_end_counts)
        )
    return errors


@dataclass
class GateResult:
    gate_id: str
    description: str
    passed: bool
    detail: str


def evaluate_gates(report):
    """Evaluate all 10 hard production gates against a v40 JVM benchmark JSON report."""
    curated = report.get("curated") or report
    categories = curated.get("categories") or {}
    inv = report.get("invariants") or {}
    lat = report.get("latency_ms") or {}

    def _cat_stats(cat):
        st = categories.get(cat) or {}
        t = int(st.get("total", 0))
        p = int(st.get("passed", 0))
        rate = (p / float(t)) if t > 0 else 0.0
        return t, p, rate

    gates = []
    total = int(curated.get("total", 0))
    passed = int(curated.get("passed", 0))
    gates.append(GateResult(
        "G01_v40_3000_evaluated",
        "All 3,000 real-world BD ASR cases evaluated without crash",
        total == EXPECTED_TOTAL,
        "%d/%d evaluated (passed=%d)" % (total, EXPECTED_TOTAL, passed),
    ))

    en_t, en_p, en_r = _cat_stats("V40_pure_english_guard")
    gates.append(GateResult(
        "G02_pure_english_zero_fp",
        "Pure-English negative guard 300/300 (0.00% FP)",
        en_t == EXPECTED_CATEGORY_COUNTS["V40_pure_english_guard"] and en_p == en_t,
        "%d/%d (%.2f%%, fp=%d)" % (en_p, en_t, en_r * 100.0, max(0, en_t - en_p)),
    ))

    lg_t, lg_p, lg_r = _cat_stats("V40_long_spoken_bd")
    gates.append(GateResult(
        "G03_long_spoken_bd_preservation",
        "Long spoken BD zero-word-drop >= 99.0%",
        lg_t == EXPECTED_CATEGORY_COUNTS["V40_long_spoken_bd"] and lg_r >= MIN_LONG_SPOKEN_RATE,
        "%d/%d (%.2f%%)" % (lg_p, lg_t, lg_r * 100.0),
    ))

    rp_t, rp_p, rp_r = _cat_stats("V40_noisy_asr_repairs")
    gates.append(GateResult(
        "G04_noisy_asr_repair_rate",
        "Noisy ASR repair recall >= 90.0%",
        rp_t == EXPECTED_CATEGORY_COUNTS["V40_noisy_asr_repairs"] and rp_r >= MIN_NOISY_REPAIR_RATE,
        "%d/%d (%.2f%%)" % (rp_p, rp_t, rp_r * 100.0),
    ))

    cm_t, cm_p, cm_r = _cat_stats("V40_real_codemix_bd")
    gates.append(GateResult(
        "G05_real_codemix_preservation",
        "Real BD code-mix preservation >= 95.0%",
        cm_t == EXPECTED_CATEGORY_COUNTS["V40_real_codemix_bd"] and cm_r >= MIN_CODEMIX_RATE,
        "%d/%d (%.2f%%)" % (cm_p, cm_t, cm_r * 100.0),
    ))

    pt_t, pt_p, pt_r = _cat_stats("V40_unpunctuated_bd")
    gates.append(GateResult(
        "G06_unpunctuated_bd_accuracy",
        "Unpunctuated BD terminal punctuation >= 80.0%",
        pt_t == EXPECTED_CATEGORY_COUNTS["V40_unpunctuated_bd"] and pt_r >= MIN_PUNCT_RATE,
        "%d/%d (%.2f%%)" % (pt_p, pt_t, pt_r * 100.0),
    ))

    inv_t = int(inv.get("total_checked", 0))
    nfc_p = int(inv.get("nfc_passed", 0))
    nfc_v = int(inv.get("nfc_violations", inv_t - nfc_p))
    gates.append(GateResult(
        "G07_unicode_nfc_100pct",
        "Unicode NFC invariant across all 3,000 outputs",
        inv_t == EXPECTED_TOTAL and nfc_p == EXPECTED_TOTAL and nfc_v == 0,
        "%d/%d (violations=%d)" % (nfc_p, inv_t, nfc_v),
    ))

    wf_p = int(inv.get("well_formed_passed", 0))
    wf_v = int(inv.get("well_formed_violations", inv_t - wf_p))
    gates.append(GateResult(
        "G08_grapheme_well_formed_100pct",
        "Bengali grapheme well-formedness across all 3,000 outputs",
        inv_t == EXPECTED_TOTAL and wf_p == EXPECTED_TOTAL and wf_v == 0,
        "%d/%d (violations=%d)" % (wf_p, inv_t, wf_v),
    ))

    id_p = int(inv.get("idempotent_passed", 0))
    id_v = int(inv.get("idempotent_violations", inv_t - id_p))
    gates.append(GateResult(
        "G09_pipeline_idempotency_100pct",
        "Strict pipeline idempotency f(f(x)) == f(x) across all 3,000 cases",
        inv_t == EXPECTED_TOTAL and id_p == EXPECTED_TOTAL and id_v == 0,
        "%d/%d (violations=%d)" % (id_p, inv_t, id_v),
    ))

    samples = int(lat.get("samples", 0))
    mean_ms = float(lat.get("mean", 999.0))
    p95_ms = float(lat.get("p95", 999.0))
    max_ms = float(lat.get("max", 999.0))
    gates.append(GateResult(
        "G10_latency_sla",
        "Latency SLA (mean<=2.5ms, p95<=8.0ms, max<=150.0ms)",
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
    lines = ["Rambler Bangla v40 3,000-Case Real-World BD ASR Benchmark Scorer"]
    if validation_errors:
        lines.append("SCHEMA VALIDATION: FAILED (%d errors)" % len(validation_errors))
        for err in validation_errors[:25]:
            lines.append("  - %s" % err)
        if len(validation_errors) > 25:
            lines.append("  ... and %d more" % (len(validation_errors) - 25))
    else:
        lines.append(
            "SCHEMA VALIDATION: PASS (%d cases, %d categories, 0 overlaps)"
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
            lines.append("SAMPLE FAILING CASES (%d total, showing up to 15):" % len(failures))
            for f in failures[:15]:
                lines.append(
                    "  - %s [%s/%s] %s | in=%r | got=%r"
                    % (f.get("id"), f.get("category"), f.get("mode"), f.get("reason"), f.get("input"), f.get("actual"))
                )
        status = "PASS" if (not validation_errors and passed_gates == len(gate_results)) else "FAIL"
        lines.append("")
        lines.append(
            "PRODUCTION_BENCHMARK_V40 status=%s schema_errors=%d gates=%d/%d"
            % (status, len(validation_errors), passed_gates, len(gate_results))
        )
    else:
        status = "PASS" if not validation_errors else "FAIL"
        lines.append("")
        lines.append("PRODUCTION_BENCHMARK_V40 status=%s schema_errors=%d" % (status, len(validation_errors)))
    return "\n".join(lines)


def main(argv=None):
    parser = argparse.ArgumentParser(
        description="Validate the v40 3,000-case real-world BD ASR JSONL and score JVM benchmark JSON reports."
    )
    parser.add_argument("--benchmark", default=str(DEFAULT_BENCHMARK))
    parser.add_argument("--eval", default=str(DEFAULT_EVAL))
    parser.add_argument("--report", default=None)
    parser.add_argument("--validate-only", action="store_true")
    parser.add_argument("--json", dest="as_json", action="store_true")
    args = parser.parse_args(argv)

    try:
        bench_cases = [obj for _, obj in load_jsonl(args.benchmark)]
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
            print("error: report not found: %s" % report_path, file=sys.stderr)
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

"""Shared validation, gate-evaluation, rendering, and CLI core for production benchmark scorers.

Standard library only, Python 3.11+ compatible.
"""
import argparse
from collections import Counter
from dataclasses import dataclass
import json
from pathlib import Path
import sys
import unicodedata

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_EVAL = ROOT / "tests/dictation/bangla_eval.jsonl"
STANDARD_REQUIRED_FIELDS = frozenset({
    "id", "category", "mode", "input", "expected", "must_contain", "must_not_contain", "exact",
})
FULL_ALLOWED_MODES = frozenset({
    "pure_bn", "mixed", "en", "pure_bn_ascii_digits",
    "pure_bn_autopunct_smart", "pure_bn_autopunct_dari", "pure_bn_itn", "pure_bn_spoken_cmd",
})


@dataclass
class GateResult:
    gate_id: str
    description: str
    passed: bool
    detail: str


def is_well_formed_bengali(text):
    """Return True if text has no orphan matras, double nuktas, illegal jofola, or trailing hasanta."""
    n = len(text) if text else 0
    for i, ch in enumerate(text or ""):
        code = ord(ch)
        if (0x09BE <= code <= 0x09CC) or code == 0x09D7:
            if i == 0:
                return False
            pc = ord(text[i - 1])
            if not ((0x0995 <= pc <= 0x09B9) or (0x09DC <= pc <= 0x09DF) or pc == 0x09BC):
                return False
        if ch == "\u09bc" and i > 0 and text[i - 1] in ("\u09bc", "\u09dc", "\u09dd", "\u09df"):
            return False
        if ch == "\u09df" and i > 0 and text[i - 1] == "\u09cd":
            return False
        if ch == "\u09bc" and i >= 2 and text[i - 1] == "\u09af" and text[i - 2] == "\u09cd":
            return False
        if ch == "\u09cd":
            if i + 1 == n:
                return False
            nc = ord(text[i + 1])
            is_bn_wc = (0x0980 <= nc <= 0x09FF and not (0x09E6 <= nc <= 0x09EF) and nc not in (0x0964, 0x0965, 0x09F7)) or nc in (0x200C, 0x200D)
            if not is_bn_wc:
                return False
    return True


def load_jsonl(path):
    """Load non-empty JSONL records with 1-based line numbers."""
    items = []
    for lineno, raw in enumerate(Path(path).read_text(encoding="utf-8").splitlines(), 1):
        if not (line := raw.strip()):
            continue
        try:
            obj = json.loads(line)
        except ValueError as exc:
            raise ValueError("%s:%d: invalid JSON (%s)" % (path, lineno, exc))
        if not isinstance(obj, dict):
            raise ValueError("%s:%d: expected JSON object" % (path, lineno))
        items.append((lineno, obj))
    return items


def validate_c3_c6_c7_case(item, counts, errors):
    """Shared C3/C6/C7 per-case invariants for the v37 and v38 curated benchmark suites."""
    cid, cat, mode, inp, exp, exact = item["id"], item["category"], item["mode"], item["input"], item["expected"], item["exact"]
    if cat == "C3_english_passthrough":
        if mode in ("en", "mixed"):
            counts["c3_" + mode] += 1
        else:
            errors.append("%s: C3 case must use mode 'en' or 'mixed', got %r" % (cid, mode))
        if inp != exp or not exact:
            errors.append("%s: C3 passthrough case must have exact=true and input==expected" % cid)
    elif cat == "C6_bd_colloquial_verbs":
        if inp != exp or not exact:
            errors.append("%s: C6 colloquial verb case must preserve input byte-for-byte" % cid)
    elif cat == "C7_context_lm_homophones":
        if isinstance(cid, str) and cid.startswith("c7-pos-"):
            counts["c7_pos"] += 1
            if inp == exp:
                errors.append("%s: C7 positive case must repair input (input != expected)" % cid)
        elif isinstance(cid, str) and cid.startswith("c7-neg-"):
            counts["c7_neg"] += 1
            if inp != exp or not exact:
                errors.append("%s: C7 negative trap must preserve input (input == expected, exact=true)" % cid)
        else:
            errors.append("%s: C7 case id must start with 'c7-pos-' or 'c7-neg-'" % cid)


def validate_cases(
    cases, *, required_fields, expected_category_counts, allowed_modes,
    eval_items=None, require_non_empty_text=False, v40_schema=False, on_case=None, on_finish=None,
):
    """Validate benchmark JSONL records and return a list of error strings (empty = valid)."""
    errors, seen_ids, seen_mode_inputs, cat_counts = [], set(), set(), Counter()
    eval_says = {
        unicodedata.normalize("NFC", say).strip()
        for item in (eval_items or ())
        if isinstance((say := item.get("say", "")), str) and say.strip()
    }
    expected_total = sum(expected_category_counts.values())

    for idx, item in enumerate(cases, 1):
        if not isinstance(item, dict):
            errors.append("case #%d: record must be a JSON object" % idx)
            continue
        keys = set(item)
        if (missing := required_fields - keys):
            errors.append("case #%d: missing fields %s" % (idx, sorted(missing)))
            continue
        if (extra := keys - required_fields):
            errors.append("case #%d (%s): unexpected fields %s" % (idx, item.get("id"), sorted(extra)))

        cid, cat, mode, inp = item["id"], item["category"], item["mode"], item["input"]
        if not isinstance(cid, str) or not cid.strip():
            errors.append("case #%d: id must be a non-empty string" % idx)
        elif cid in seen_ids:
            errors.append("duplicate id: %s" % cid)
        else:
            seen_ids.add(cid)

        if cat not in expected_category_counts:
            errors.append("%s: unknown category %r" % (cid, cat))
        else:
            cat_counts[cat] += 1
        if mode not in allowed_modes:
            errors.append("%s: invalid mode %r" % (cid, mode))
        if not isinstance(inp, str) or ((require_non_empty_text or v40_schema) and not inp.strip()):
            errors.append("%s: input must be non-empty str" % cid)
            continue

        mc, mnc = [], []
        for field, target in (("must_contain", mc), ("must_not_contain", mnc)):
            val = item[field]
            if isinstance(val, list) and all(isinstance(x, str) and x for x in val):
                target.extend(val)
            else:
                errors.append("%s: %s must be list of non-empty strings" % (cid, field))

        if v40_schema:
            exp_exact, exp_end, min_ratio = item["expected_exact"], item["expected_end"], item["min_word_ratio"]
            if not isinstance(exp_exact, str):
                errors.append("%s: expected_exact must be str" % cid)
            if not isinstance(exp_end, str):
                errors.append("%s: expected_end must be str" % cid)
            if not (isinstance(min_ratio, (int, float)) and not isinstance(min_ratio, bool) and 0.5 <= float(min_ratio) <= 1.0):
                errors.append("%s: min_word_ratio out of [0.5, 1.0]: %r" % (cid, min_ratio))
            if not unicodedata.is_normalized("NFC", inp):
                errors.append("%s: input is not Unicode NFC" % cid)
            if not is_well_formed_bengali(inp):
                errors.append("%s: input fails Bengali grapheme well-formedness" % cid)
            if isinstance(exp_exact, str) and exp_exact and not unicodedata.is_normalized("NFC", exp_exact):
                errors.append("%s: expected_exact is not Unicode NFC" % cid)
            if eval_says and unicodedata.normalize("NFC", inp).strip() in eval_says:
                errors.append("%s: input overlaps locked bangla_eval.jsonl" % cid)
        else:
            exp, exact = item["expected"], item["exact"]
            if not isinstance(exp, str) or (require_non_empty_text and not exp.strip()):
                errors.append("%s: expected must be non-empty str" % cid)
                continue
            if not isinstance(exact, bool):
                errors.append("%s: exact must be bool" % cid)
            if not exact and not mc and not mnc:
                errors.append("%s: exact=false requires non-empty must_contain or must_not_contain" % cid)
            if exact:
                errors.extend("%s: must_contain %r absent from exact expected" % (cid, x) for x in mc if x not in exp)
            errors.extend("%s: must_not_contain %r present in expected" % (cid, x) for x in mnc if x in exp)
            if not unicodedata.is_normalized("NFC", exp):
                errors.append("%s: expected is not Unicode NFC" % cid)
            if not is_well_formed_bengali(exp):
                errors.append("%s: expected fails Bengali well-formedness check" % cid)
            if eval_says:
                if unicodedata.normalize("NFC", inp).strip() in eval_says:
                    errors.append("%s: input leaks/overlaps bangla_eval.jsonl" % cid)
                if unicodedata.normalize("NFC", exp).strip() in eval_says:
                    errors.append("%s: expected leaks/overlaps bangla_eval.jsonl" % cid)

        if (key := (mode, inp)) in seen_mode_inputs:
            errors.append("%s: duplicate (mode, input) = (%s, %r)" % (cid, mode, inp))
        else:
            seen_mode_inputs.add(key)
        if on_case is not None:
            on_case(item, errors)

    if len(cases) != expected_total:
        errors.append("total cases %d != expected %d" % (len(cases), expected_total))
    for cat, exp_n in expected_category_counts.items():
        if cat_counts.get(cat, 0) != exp_n:
            errors.append("category %s count %d != expected %d" % (cat, cat_counts.get(cat, 0), exp_n))
    if on_finish is not None:
        on_finish(errors)
    return errors


def cat_stats(categories, cat):
    st = categories.get(cat) or {}
    t, p = int(st.get("total", 0)), int(st.get("passed", 0))
    return t, p, (p / float(t)) if t > 0 else 0.0


def all_categories_gate(gate_id, desc, categories, expected_counts):
    bad = []
    for cat, exp_n in expected_counts.items():
        st = categories.get(cat)
        if not isinstance(st, dict):
            bad.append("%s=missing" % cat)
        elif (t := int(st.get("total", 0))) != exp_n or (p := int(st.get("passed", 0))) != exp_n:
            bad.append("%s=%d/%d(exp %d)" % (cat, p, t, exp_n))
    n = len(expected_counts)
    return GateResult(gate_id, desc, not bad, "%d/%d categories 100%%" % (n, n) if not bad else "; ".join(bad))


def invariant_gate(gate_id, desc, inv, expected_total, prefix, label):
    t, p = int(inv.get("total_checked", 0)), int(inv.get(prefix + "_passed", 0))
    v = int(inv.get(prefix + "_violations", t - p))
    detail = "%d/%d %s (violations=%d)" % (p, t, label, v) if label else "%d/%d (violations=%d)" % (p, t, v)
    return GateResult(gate_id, desc, t == expected_total and p == expected_total and v == 0, detail)


def latency_gate(gate_id, desc, lat, expected_samples, max_mean, max_p95, max_single, extra_ok=True, extra_detail=""):
    samples, mean_ms, p95_ms, max_ms = (
        int(lat.get("samples", 0)), float(lat.get("mean", 999.0)), float(lat.get("p95", 999.0)), float(lat.get("max", 999.0))
    )
    ok = extra_ok and samples == expected_samples and mean_ms <= max_mean and p95_ms <= max_p95 and max_ms <= max_single
    return GateResult(gate_id, desc, ok, (extra_detail + " samples=%d mean=%.3fms p95=%.3fms max=%.3fms" % (samples, mean_ms, p95_ms, max_ms)).strip())


def evaluate_curated_suite_gates(
    report, *, expected_category_counts, expected_c7_pos, expected_c7_neg,
    expected_eval_total, expected_eval_bn, expected_eval_mixed,
    min_lex, min_lm, min_loan, max_mean, max_p95, max_single,
    require_ml_models=False, c3_desc=None, c4_desc=None, c6_desc=None,
):
    """Shared G01-G12 evaluator for the curated + bangla_eval benchmark suites (v37 & v38)."""
    curated = report.get("curated") or {}
    cats, c7, ev = curated.get("categories") or {}, curated.get("c7_breakdown") or {}, report.get("bangla_eval") or {}
    inv, lat, res = report.get("invariants") or {}, report.get("latency_ms") or {}, report.get("resources") or {}
    exp_cur, n_cats = sum(expected_category_counts.values()), len(expected_category_counts)
    exp_all = exp_cur + expected_eval_total
    all_lbl = f"{exp_all:,}" if exp_all >= 1000 else str(exp_all)

    c_t, c_p = int(curated.get("total", 0)), int(curated.get("passed", 0))
    c_f = int(curated.get("failed", c_t - c_p))
    c3_t, c3_p, _ = cat_stats(cats, "C3_english_passthrough")
    c4_t, c4_p, _ = cat_stats(cats, "C4_protected_spans")
    c6_t, c6_p, _ = cat_stats(cats, "C6_bd_colloquial_verbs")
    c7_pt, c7_pp, c7_nt, c7_np = (int(c7.get(k, 0)) for k in ("positive_total", "positive_passed", "negative_total", "negative_passed"))
    c7_fp = int(c7.get("negative_fp", c7_nt - c7_np))
    bn_t, bn_p = int(ev.get("bn_total", 0)), int(ev.get("bn_passed", 0))
    bn_fp = int(ev.get("bn_fp", bn_t - bn_p))
    ev_t, mx_t, mx_p = int(ev.get("total", 0)), int(ev.get("mixed_total", 0)), int(ev.get("mixed_passed", 0))
    mx_f = int(ev.get("mixed_failed", mx_t - mx_p))

    lex_n, lm_n, loan_n = int(res.get("lexicon_words", 0)), int(res.get("lm_vocab", 0)), int(res.get("loan_table_entries", 0))
    res_ok, res_detail = (lex_n >= min_lex and lm_n >= min_lm and loan_n >= min_loan), "lex=%d lm=%d loan=%d" % (lex_n, lm_n, loan_n)
    g12_desc = "Resources loaded & on-device latency SLA (mean<=2ms, p95<=5ms, max<=50ms)"
    if require_ml_models:
        cs_ok, ap_ok = bool(res.get("cs_crf_loaded", False)), bool(res.get("autopunct_loaded", False))
        res_ok, res_detail = res_ok and cs_ok and ap_ok, res_detail + " cs_crf=%s autopunct=%s" % (cs_ok, ap_ok)
        g12_desc = "Resources & ML models loaded + latency SLA (mean<=2ms, p95<=5ms, max<=50ms)"

    return [
        GateResult("G01_curated_overall_pass", f"Curated {exp_cur:,} cases 100.0% pass", c_t == exp_cur and c_p == exp_cur and c_f == 0, "%d/%d passed (failed=%d)" % (c_p, c_t, c_f)),
        all_categories_gate(f"G02_all_{n_cats}_categories_100pct", f"Every category C1-C{n_cats} at 100.0%", cats, expected_category_counts),
        GateResult("G03_english_passthrough_purity", c3_desc or "C3 English passthrough 100.0% byte-identical", c3_t == expected_category_counts["C3_english_passthrough"] and c3_p == c3_t, "%d/%d byte-identical" % (c3_p, c3_t)),
        GateResult("G04_protected_span_integrity", c4_desc or "C4 Protected spans 100.0%", c4_t == expected_category_counts["C4_protected_spans"] and c4_p == c4_t, "%d/%d intact" % (c4_p, c4_t)),
        GateResult("G05_bd_colloquial_verb_zero_fp", c6_desc or "C6 BD colloquial verbs 0.00% FP", c6_t == expected_category_counts["C6_bd_colloquial_verbs"] and c6_p == c6_t, "%d/%d preserved (fp=%d)" % (c6_p, c6_t, c6_t - c6_p)),
        GateResult("G06_context_lm_accuracy_zero_fp", f"C7 Context LM {expected_c7_pos}/{expected_c7_pos} positive & {expected_c7_neg}/{expected_c7_neg} negative (0.00% FP)",
                   c7_pt == expected_c7_pos and c7_pp == expected_c7_pos and c7_nt == expected_c7_neg and c7_np == expected_c7_neg and c7_fp == 0,
                   "pos=%d/%d, neg=%d/%d (fp=%d)" % (c7_pp, c7_pt, c7_np, c7_nt, c7_fp)),
        GateResult("G07_gold_eval_bn_zero_fp", f"Gold bangla_eval.jsonl bn {expected_eval_bn}/{expected_eval_bn} (0.00% FP)", bn_t == expected_eval_bn and bn_p == expected_eval_bn and bn_fp == 0, "%d/%d untouched (fp=%d)" % (bn_p, bn_t, bn_fp)),
        GateResult("G08_gold_eval_mixed_stability", f"Gold bangla_eval.jsonl mixed {expected_eval_mixed}/{expected_eval_mixed} (total {expected_eval_total}/{expected_eval_total})",
                   ev_t == expected_eval_total and mx_t == expected_eval_mixed and mx_p == expected_eval_mixed and mx_f == 0, "mixed=%d/%d (eval_total=%d)" % (mx_p, mx_t, ev_t)),
        invariant_gate(f"G09_unicode_nfc_all_{exp_all}", f"Unicode NFC normalization across all {all_lbl} cases", inv, exp_all, "nfc", "NFC"),
        invariant_gate(f"G10_bengali_well_formed_all_{exp_all}", f"Bengali grapheme well-formedness across all {all_lbl} cases", inv, exp_all, "well_formed", "well-formed"),
        invariant_gate(f"G11_idempotency_all_{exp_all}", f"Pipeline idempotency f(f(x)) == f(x) across all {all_lbl} cases", inv, exp_all, "idempotent", "idempotent"),
        latency_gate("G12_latency_sla_and_resources", g12_desc, lat, exp_all, max_mean, max_p95, max_single, res_ok, res_detail),
    ]


def render_summary(
    validation_errors, gate_results=None, report=None, *,
    title, banner, expected_total, n_categories, cases_label="curated cases",
    gate_id_width=36, fail_heading="FAILING CASES", max_failures=20, include_expected=True,
):
    lines = [title]
    if validation_errors:
        lines.append("SCHEMA VALIDATION: FAILED (%d errors)" % len(validation_errors))
        lines.extend("  - %s" % err for err in validation_errors[:25])
        if len(validation_errors) > 25:
            lines.append("  ... and %d more" % (len(validation_errors) - 25))
    else:
        lines.append("SCHEMA VALIDATION: PASS (%d %s, %d categories, 0 overlaps)" % (expected_total, cases_label, n_categories))

    if gate_results is not None:
        passed_gates = sum(1 for g in gate_results if g.passed)
        lines += ["", "PRODUCTION GATES (%d/%d):" % (passed_gates, len(gate_results))]
        fmt = "  [%%s] %%-%ds %%s (%%s)" % gate_id_width
        lines.extend(fmt % ("PASS" if g.passed else "FAIL", g.gate_id, g.description, g.detail) for g in gate_results)
        if (failures := (report or {}).get("failures") or []):
            lines += ["", "%s (%d total, showing up to %d):" % (fail_heading, len(failures), max_failures)]
            for f in failures[:max_failures]:
                extra = " | exp=%r" % (f.get("expected"),) if include_expected else ""
                lines.append("  - %s [%s/%s] %s | in=%r%s | got=%r" % (f.get("id"), f.get("category"), f.get("mode"), f.get("reason"), f.get("input"), extra, f.get("actual")))
        status = "PASS" if (not validation_errors and passed_gates == len(gate_results)) else "FAIL"
        lines += ["", "%s status=%s schema_errors=%d gates=%d/%d" % (banner, status, len(validation_errors), passed_gates, len(gate_results))]
    else:
        lines += ["", "%s status=%s schema_errors=%d" % (banner, "PASS" if not validation_errors else "FAIL", len(validation_errors))]
    return "\n".join(lines)


def run_cli(argv, *, description, default_benchmark, default_eval, default_report, validate_fn, evaluate_fn, render_fn):
    parser = argparse.ArgumentParser(description=description)
    parser.add_argument("--benchmark", default=str(default_benchmark), help="curated benchmark JSONL path")
    parser.add_argument("--eval", default=str(default_eval), help="gold bangla_eval.jsonl path for overlap check")
    parser.add_argument("--report", default=None, help="JVM benchmark output JSON report path")
    parser.add_argument("--validate-only", action="store_true", help="only validate JSONL schema and exit")
    parser.add_argument("--json", dest="as_json", action="store_true", help="emit machine-readable JSON summary")
    args = parser.parse_args(argv)

    try:
        bench_cases = [obj for _, obj in load_jsonl(args.benchmark)]
        eval_path = Path(args.eval)
        eval_items = [obj for _, obj in load_jsonl(eval_path)] if eval_path.is_file() else None
    except (OSError, ValueError) as exc:
        print("error: %s" % exc, file=sys.stderr)
        return 2

    validation_errors, gate_results, report = validate_fn(bench_cases, eval_items), None, None
    if not args.validate_only:
        report_path = Path(args.report) if args.report else default_report
        if not report_path.is_file():
            print("error: report not found: %s (pass --validate-only to check JSONL only)" % report_path, file=sys.stderr)
            return 2
        try:
            report = json.loads(report_path.read_text(encoding="utf-8"))
        except (OSError, ValueError) as exc:
            print("error: invalid report JSON (%s)" % exc, file=sys.stderr)
            return 2
        gate_results = evaluate_fn(report)

    ok = not validation_errors and (gate_results is None or all(g.passed for g in gate_results))
    if args.as_json:
        print(json.dumps({
            "status": "PASS" if ok else "FAIL", "schema_errors": validation_errors,
            "gates": [{"id": g.gate_id, "description": g.description, "passed": g.passed, "detail": g.detail} for g in (gate_results or [])],
        }, ensure_ascii=False, indent=2))
    else:
        print(render_fn(validation_errors, gate_results, report))
    return 0 if ok else 1

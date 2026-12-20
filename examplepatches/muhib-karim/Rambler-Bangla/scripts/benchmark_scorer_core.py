"""Shared validation, gate-evaluation, rendering, and CLI core for production benchmark scorers."""
import argparse, json, sys, unicodedata
from collections import Counter
from dataclasses import dataclass
from pathlib import Path

_HERE = str(Path(__file__).resolve().parent)
if _HERE not in sys.path: sys.path.insert(0, _HERE)

from bangla_text_contract import is_well_formed_bengali  # noqa: E402

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_EVAL = ROOT / "tests/dictation/bangla_eval.jsonl"
STANDARD_REQUIRED_FIELDS = frozenset({"id", "category", "mode", "input", "expected", "must_contain", "must_not_contain", "exact"})
FULL_ALLOWED_MODES = frozenset({"pure_bn", "mixed", "en", "pure_bn_ascii_digits", "pure_bn_autopunct_smart", "pure_bn_autopunct_dari", "pure_bn_itn", "pure_bn_spoken_cmd"})

@dataclass
class GateResult:
    gate_id: str; description: str; passed: bool; detail: str

def load_jsonl(path):
    items = []
    for lineno, raw in enumerate(Path(path).read_text(encoding="utf-8").splitlines(), 1):
        if not (line := raw.strip()): continue
        try: obj = json.loads(line)
        except ValueError as exc: raise ValueError(f"{path}:{lineno}: invalid JSON ({exc})")
        if not isinstance(obj, dict): raise ValueError(f"{path}:{lineno}: expected JSON object")
        items.append((lineno, obj))
    return items

def validate_c3_c6_c7_case(item, counts, errors):
    cid, cat, mode, inp, exp, exact = item["id"], item["category"], item["mode"], item["input"], item["expected"], item["exact"]
    if cat == "C3_english_passthrough":
        if mode in ("en", "mixed"): counts["c3_" + mode] += 1
        else: errors.append(f"{cid}: C3 case must use mode 'en' or 'mixed', got {mode!r}")
        if inp != exp or not exact: errors.append(f"{cid}: C3 passthrough case must have exact=true and input==expected")
    elif cat == "C6_bd_colloquial_verbs" and (inp != exp or not exact):
        errors.append(f"{cid}: C6 colloquial verb case must preserve input byte-for-byte")
    elif cat == "C7_context_lm_homophones":
        if isinstance(cid, str) and cid.startswith("c7-pos-"):
            counts["c7_pos"] += 1
            if inp == exp: errors.append(f"{cid}: C7 positive case must repair input (input != expected)")
        elif isinstance(cid, str) and cid.startswith("c7-neg-"):
            counts["c7_neg"] += 1
            if inp != exp or not exact: errors.append(f"{cid}: C7 negative trap must preserve input (input == expected, exact=true)")
        else: errors.append(f"{cid}: C7 case id must start with 'c7-pos-' or 'c7-neg-'")

def check_c3_c7_counts(counts, exp_c3_en, exp_c3_mixed, exp_c7_pos, exp_c7_neg, errors):
    if counts["c7_pos"] != exp_c7_pos: errors.append(f"C7 positive count {counts['c7_pos']} != expected {exp_c7_pos}")
    if counts["c7_neg"] != exp_c7_neg: errors.append(f"C7 negative count {counts['c7_neg']} != expected {exp_c7_neg}")
    if counts["c3_en"] != exp_c3_en or counts["c3_mixed"] != exp_c3_mixed:
        errors.append(f"C3 mode split en={counts['c3_en']} mixed={counts['c3_mixed']} != expected en={exp_c3_en} mixed={exp_c3_mixed}")

def validate_cases(cases, *, required_fields, expected_category_counts, allowed_modes, eval_items=None, require_non_empty_text=False, v40_schema=False, on_case=None, on_finish=None):
    errors, seen_ids, seen_mode_inputs, cat_counts = [], set(), set(), Counter()
    eval_says = {unicodedata.normalize("NFC", say).strip() for item in (eval_items or ()) if isinstance((say := item.get("say", "")), str) and say.strip()}
    expected_total = sum(expected_category_counts.values())
    for idx, item in enumerate(cases, 1):
        if not isinstance(item, dict): errors.append(f"case #{idx}: record must be a JSON object"); continue
        keys = set(item)
        if (missing := required_fields - keys): errors.append(f"case #{idx}: missing fields {sorted(missing)}"); continue
        if (extra := keys - required_fields): errors.append(f"case #{idx} ({item.get('id')}): unexpected fields {sorted(extra)}")
        cid, cat, mode, inp = item["id"], item["category"], item["mode"], item["input"]
        if not isinstance(cid, str) or not cid.strip(): errors.append(f"case #{idx}: id must be a non-empty string")
        elif cid in seen_ids: errors.append(f"duplicate id: {cid}")
        else: seen_ids.add(cid)
        if cat not in expected_category_counts: errors.append(f"{cid}: unknown category {cat!r}")
        else: cat_counts[cat] += 1
        if mode not in allowed_modes: errors.append(f"{cid}: invalid mode {mode!r}")
        if not isinstance(inp, str) or ((require_non_empty_text or v40_schema) and not inp.strip()): errors.append(f"{cid}: input must be non-empty str"); continue
        mc, mnc = [], []
        for field, target in (("must_contain", mc), ("must_not_contain", mnc)):
            if isinstance(val := item[field], list) and all(isinstance(x, str) and x for x in val): target.extend(val)
            else: errors.append(f"{cid}: {field} must be list of non-empty strings")
        if v40_schema:
            exp_exact, exp_end, min_ratio = item["expected_exact"], item["expected_end"], item["min_word_ratio"]
            if not isinstance(exp_exact, str): errors.append(f"{cid}: expected_exact must be str")
            if not isinstance(exp_end, str): errors.append(f"{cid}: expected_end must be str")
            if not (isinstance(min_ratio, (int, float)) and not isinstance(min_ratio, bool) and 0.5 <= float(min_ratio) <= 1.0): errors.append(f"{cid}: min_word_ratio out of [0.5, 1.0]: {min_ratio!r}")
            if not unicodedata.is_normalized("NFC", inp): errors.append(f"{cid}: input is not Unicode NFC")
            if not is_well_formed_bengali(inp): errors.append(f"{cid}: input fails Bengali grapheme well-formedness")
            if isinstance(exp_exact, str) and exp_exact and not unicodedata.is_normalized("NFC", exp_exact): errors.append(f"{cid}: expected_exact is not Unicode NFC")
            if eval_says and unicodedata.normalize("NFC", inp).strip() in eval_says: errors.append(f"{cid}: input overlaps locked bangla_eval.jsonl")
        else:
            exp, exact = item["expected"], item["exact"]
            if not isinstance(exp, str) or (require_non_empty_text and not exp.strip()): errors.append(f"{cid}: expected must be non-empty str"); continue
            if not isinstance(exact, bool): errors.append(f"{cid}: exact must be bool")
            if not exact and not mc and not mnc: errors.append(f"{cid}: exact=false requires non-empty must_contain or must_not_contain")
            if exact: errors.extend(f"{cid}: must_contain {x!r} absent from exact expected" for x in mc if x not in exp)
            errors.extend(f"{cid}: must_not_contain {x!r} present in expected" for x in mnc if x in exp)
            if not unicodedata.is_normalized("NFC", exp): errors.append(f"{cid}: expected is not Unicode NFC")
            if not is_well_formed_bengali(exp): errors.append(f"{cid}: expected fails Bengali well-formedness check")
            if eval_says:
                if unicodedata.normalize("NFC", inp).strip() in eval_says: errors.append(f"{cid}: input leaks/overlaps bangla_eval.jsonl")
                if unicodedata.normalize("NFC", exp).strip() in eval_says: errors.append(f"{cid}: expected leaks/overlaps bangla_eval.jsonl")
        if (key := (mode, inp)) in seen_mode_inputs: errors.append(f"{cid}: duplicate (mode, input) = ({mode}, {inp!r})")
        else: seen_mode_inputs.add(key)
        if on_case is not None: on_case(item, errors)
    if len(cases) != expected_total: errors.append(f"total cases {len(cases)} != expected {expected_total}")
    for cat, exp_n in expected_category_counts.items():
        if cat_counts.get(cat, 0) != exp_n: errors.append(f"category {cat} count {cat_counts.get(cat, 0)} != expected {exp_n}")
    if on_finish is not None: on_finish(errors)
    return errors

def cat_stats(categories, cat):
    st = categories.get(cat) or {}; t, p = int(st.get("total", 0)), int(st.get("passed", 0))
    return t, p, (p / float(t)) if t > 0 else 0.0

def all_categories_gate(gate_id, desc, categories, expected_counts):
    bad = [f"{cat}=missing" if not isinstance(st := categories.get(cat), dict) else f"{cat}={int(st.get('passed', 0))}/{int(st.get('total', 0))}(exp {exp_n})"
           for cat, exp_n in expected_counts.items() if not isinstance(st := categories.get(cat), dict) or int(st.get("total", 0)) != exp_n or int(st.get("passed", 0)) != exp_n]
    return GateResult(gate_id, desc, not bad, f"{len(expected_counts)}/{len(expected_counts)} categories 100%" if not bad else "; ".join(bad))

def invariant_gate(gate_id, desc, inv, expected_total, prefix, label):
    t, p = int(inv.get("total_checked", 0)), int(inv.get(prefix + "_passed", 0)); v = int(inv.get(prefix + "_violations", t - p))
    return GateResult(gate_id, desc, t == expected_total and p == expected_total and v == 0, f"{p}/{t} {label} (violations={v})" if label else f"{p}/{t} (violations={v})")

def latency_gate(gate_id, desc, lat, expected_samples, max_mean, max_p95, max_single, extra_ok=True, extra_detail=""):
    samples, mean_ms, p95_ms, max_ms = int(lat.get("samples", 0)), float(lat.get("mean", 999.0)), float(lat.get("p95", 999.0)), float(lat.get("max", 999.0))
    return GateResult(gate_id, desc, extra_ok and samples == expected_samples and mean_ms <= max_mean and p95_ms <= max_p95 and max_ms <= max_single,
                      f"{extra_detail} samples={samples} mean={mean_ms:.3f}ms p95={p95_ms:.3f}ms max={max_ms:.3f}ms".strip())

def evaluate_curated_suite_gates(report, *, expected_category_counts, expected_c7_pos, expected_c7_neg, expected_eval_total, expected_eval_bn, expected_eval_mixed, min_lex, min_lm, min_loan, max_mean, max_p95, max_single, require_ml_models=False, c3_desc=None, c4_desc=None, c6_desc=None):
    curated = report.get("curated") or {}; cats, c7, ev = curated.get("categories") or {}, curated.get("c7_breakdown") or {}, report.get("bangla_eval") or {}
    inv, lat, res = report.get("invariants") or {}, report.get("latency_ms") or {}, report.get("resources") or {}
    exp_cur, n_cats = sum(expected_category_counts.values()), len(expected_category_counts); exp_all = exp_cur + expected_eval_total
    all_lbl = f"{exp_all:,}" if exp_all >= 1000 else str(exp_all)
    c_t, c_p = int(curated.get("total", 0)), int(curated.get("passed", 0)); c_f = int(curated.get("failed", c_t - c_p))
    (c3_t, c3_p, _), (c4_t, c4_p, _), (c6_t, c6_p, _) = cat_stats(cats, "C3_english_passthrough"), cat_stats(cats, "C4_protected_spans"), cat_stats(cats, "C6_bd_colloquial_verbs")
    c7_pt, c7_pp, c7_nt, c7_np = (int(c7.get(k, 0)) for k in ("positive_total", "positive_passed", "negative_total", "negative_passed")); c7_fp = int(c7.get("negative_fp", c7_nt - c7_np))
    bn_t, bn_p = int(ev.get("bn_total", 0)), int(ev.get("bn_passed", 0)); bn_fp = int(ev.get("bn_fp", bn_t - bn_p))
    ev_t, mx_t, mx_p = int(ev.get("total", 0)), int(ev.get("mixed_total", 0)), int(ev.get("mixed_passed", 0)); mx_f = int(ev.get("mixed_failed", mx_t - mx_p))
    lex_n, lm_n, loan_n = int(res.get("lexicon_words", 0)), int(res.get("lm_vocab", 0)), int(res.get("loan_table_entries", 0))
    res_ok, res_detail = (lex_n >= min_lex and lm_n >= min_lm and loan_n >= min_loan), f"lex={lex_n} lm={lm_n} loan={loan_n}"
    g12_desc = "Resources loaded & on-device latency SLA (mean<=2ms, p95<=5ms, max<=50ms)"
    if require_ml_models:
        cs_ok, ap_ok = bool(res.get("cs_crf_loaded", False)), bool(res.get("autopunct_loaded", False))
        res_ok, res_detail = res_ok and cs_ok and ap_ok, f"{res_detail} cs_crf={cs_ok} autopunct={ap_ok}"
        g12_desc = "Resources & ML models loaded + latency SLA (mean<=2ms, p95<=5ms, max<=50ms)"
    return [
        GateResult("G01_curated_overall_pass", f"Curated {exp_cur:,} cases 100.0% pass", c_t == exp_cur and c_p == exp_cur and c_f == 0, f"{c_p}/{c_t} passed (failed={c_f})"),
        all_categories_gate(f"G02_all_{n_cats}_categories_100pct", f"Every category C1-C{n_cats} at 100.0%", cats, expected_category_counts),
        GateResult("G03_english_passthrough_purity", c3_desc or "C3 English passthrough 100.0% byte-identical", c3_t == expected_category_counts["C3_english_passthrough"] and c3_p == c3_t, f"{c3_p}/{c3_t} byte-identical"),
        GateResult("G04_protected_span_integrity", c4_desc or "C4 Protected spans 100.0%", c4_t == expected_category_counts["C4_protected_spans"] and c4_p == c4_t, f"{c4_p}/{c4_t} intact"),
        GateResult("G05_bd_colloquial_verb_zero_fp", c6_desc or "C6 BD colloquial verbs 0.00% FP", c6_t == expected_category_counts["C6_bd_colloquial_verbs"] and c6_p == c6_t, f"{c6_p}/{c6_t} preserved (fp={c6_t - c6_p})"),
        GateResult("G06_context_lm_accuracy_zero_fp", f"C7 Context LM {expected_c7_pos}/{expected_c7_pos} positive & {expected_c7_neg}/{expected_c7_neg} negative (0.00% FP)",
                   c7_pt == expected_c7_pos and c7_pp == expected_c7_pos and c7_nt == expected_c7_neg and c7_np == expected_c7_neg and c7_fp == 0, f"pos={c7_pp}/{c7_pt}, neg={c7_np}/{c7_nt} (fp={c7_fp})"),
        GateResult("G07_gold_eval_bn_zero_fp", f"Gold bangla_eval.jsonl bn {expected_eval_bn}/{expected_eval_bn} (0.00% FP)", bn_t == expected_eval_bn and bn_p == expected_eval_bn and bn_fp == 0, f"{bn_p}/{bn_t} untouched (fp={bn_fp})"),
        GateResult("G08_gold_eval_mixed_stability", f"Gold bangla_eval.jsonl mixed {expected_eval_mixed}/{expected_eval_mixed} (total {expected_eval_total}/{expected_eval_total})",
                   ev_t == expected_eval_total and mx_t == expected_eval_mixed and mx_p == expected_eval_mixed and mx_f == 0, f"mixed={mx_p}/{mx_t} (eval_total={ev_t})"),
        invariant_gate(f"G09_unicode_nfc_all_{exp_all}", f"Unicode NFC normalization across all {all_lbl} cases", inv, exp_all, "nfc", "NFC"),
        invariant_gate(f"G10_bengali_well_formed_all_{exp_all}", f"Bengali grapheme well-formedness across all {all_lbl} cases", inv, exp_all, "well_formed", "well-formed"),
        invariant_gate(f"G11_idempotency_all_{exp_all}", f"Pipeline idempotency f(f(x)) == f(x) across all {all_lbl} cases", inv, exp_all, "idempotent", "idempotent"),
        latency_gate("G12_latency_sla_and_resources", g12_desc, lat, exp_all, max_mean, max_p95, max_single, res_ok, res_detail),
    ]

def render_summary(validation_errors, gate_results=None, report=None, *, title, banner, expected_total, n_categories, cases_label="curated cases", gate_id_width=36, fail_heading="FAILING CASES", max_failures=20, include_expected=True):
    lines = [title]
    if validation_errors:
        lines += [f"SCHEMA VALIDATION: FAILED ({len(validation_errors)} errors)"] + [f"  - {e}" for e in validation_errors[:25]]
        if len(validation_errors) > 25: lines.append(f"  ... and {len(validation_errors) - 25} more")
    else: lines.append(f"SCHEMA VALIDATION: PASS ({expected_total} {cases_label}, {n_categories} categories, 0 overlaps)")
    if gate_results is not None:
        pg = sum(g.passed for g in gate_results); lines += ["", f"PRODUCTION GATES ({pg}/{len(gate_results)}):"]
        lines.extend((f"  [%s] %-{gate_id_width}s %s (%s)") % ("PASS" if g.passed else "FAIL", g.gate_id, g.description, g.detail) for g in gate_results)
        if isinstance(em := (report or {}).get("error_metrics"), dict) and int(em.get("scored_cases", 0)) > 0:
            lines += ["", "ERROR METRICS (%d exact-reference cases): raw_wer=%.4f raw_cer=%.4f | norm_wer=%.4f norm_cer=%.4f" % (int(em.get("scored_cases", 0)), float(em.get("raw_wer", 0.0)), float(em.get("raw_cer", 0.0)), float(em.get("norm_wer", 0.0)), float(em.get("norm_cer", 0.0)))]
        if (failures := (report or {}).get("failures") or []):
            lines += ["", f"{fail_heading} ({len(failures)} total, showing up to {max_failures}):"]
            for f in failures[:max_failures]:
                extra = f" | exp={f.get('expected')!r}" if include_expected else ""
                lines.append(f"  - {f.get('id')} [{f.get('category')}/{f.get('mode')}] {f.get('reason')} | in={f.get('input')!r}{extra} | got={f.get('actual')!r}")
        lines += ["", f"{banner} status={'PASS' if (not validation_errors and pg == len(gate_results)) else 'FAIL'} schema_errors={len(validation_errors)} gates={pg}/{len(gate_results)}"]
    else: lines += ["", f"{banner} status={'PASS' if not validation_errors else 'FAIL'} schema_errors={len(validation_errors)}"]
    return "\n".join(lines)

def run_cli(argv, *, description, default_benchmark, default_eval, default_report, validate_fn, evaluate_fn, render_fn):
    ap = argparse.ArgumentParser(description=description)
    for f, k in (("--benchmark", {"default": str(default_benchmark)}), ("--eval", {"default": str(default_eval)}), ("--report", {"default": None}),
                 ("--validate-only", {"action": "store_true"}), ("--json", {"dest": "as_json", "action": "store_true"})):
        ap.add_argument(f, **k)
    args = ap.parse_args(argv)
    try:
        bench_cases = [obj for _, obj in load_jsonl(args.benchmark)]
        eval_items = [obj for _, obj in load_jsonl(Path(args.eval))] if Path(args.eval).is_file() else None
    except (OSError, ValueError) as exc: print(f"error: {exc}", file=sys.stderr); return 2
    validation_errors, gate_results, report = validate_fn(bench_cases, eval_items), None, None
    if not args.validate_only:
        rp = Path(args.report) if args.report else default_report
        if not rp.is_file(): print(f"error: report not found: {rp} (pass --validate-only to check JSONL only)", file=sys.stderr); return 2
        try: report = json.loads(rp.read_text(encoding="utf-8"))
        except (OSError, ValueError) as exc: print(f"error: invalid report JSON ({exc})", file=sys.stderr); return 2
        gate_results = evaluate_fn(report)
    ok = not validation_errors and (gate_results is None or all(g.passed for g in gate_results))
    if args.as_json:
        payload = {"status": "PASS" if ok else "FAIL", "schema_errors": validation_errors, "gates": [{"id": g.gate_id, "description": g.description, "passed": g.passed, "detail": g.detail} for g in (gate_results or [])]}
        if isinstance(report, dict) and isinstance(report.get("error_metrics"), dict): payload["error_metrics"] = report["error_metrics"]
        print(json.dumps(payload, ensure_ascii=False, indent=2))
    else: print(render_fn(validation_errors, gate_results, report))
    return 0 if ok else 1

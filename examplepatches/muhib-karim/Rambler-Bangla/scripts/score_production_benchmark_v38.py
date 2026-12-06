#!/usr/bin/env python3
"""Validate and score the Rambler Bangla v37.2.0 (v38) 2,653-case production benchmark suite.

Validates:
  1. `tests/dictation/production_benchmark_v38.jsonl` schema, uniqueness, exact
     category counts (2,300 curated cases across C1-C14), NFC/well-formedness of
     expected outputs, non-vacuous assertions, and zero overlap/leakage against
     `tests/dictation/bangla_eval.jsonl`.
  2. JVM benchmark report JSON emitted by `RamblerProductionBenchmarkV38Test`
     (`build/reports/production_benchmark_v38.json`) against 14 hard production
     gates covering all 2,653 cases (2,300 curated + 353 gold eval).

Standard library only, Python 3.8+.

Usage:
    python3 scripts/score_production_benchmark_v38.py --validate-only
    python3 scripts/score_production_benchmark_v38.py --report build/reports/production_benchmark_v38.json
"""
import argparse
import json
import sys
import unicodedata
from collections import Counter
from dataclasses import dataclass
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_BENCHMARK = ROOT / "tests/dictation/production_benchmark_v38.jsonl"
DEFAULT_EVAL = ROOT / "tests/dictation/bangla_eval.jsonl"
DEFAULT_REPORT = ROOT / "extensions/rambler-enhancements/build/reports/production_benchmark_v38.json"

EXPECTED_CATEGORY_COUNTS = {
    "C1_pure_bangla_asr": 250,
    "C2_mixed_code_switch": 250,
    "C3_english_passthrough": 200,
    "C4_protected_spans": 150,
    "C5_punctuation_numerals": 150,
    "C6_bd_colloquial_verbs": 200,
    "C7_context_lm_homophones": 200,
    "C8_contractions_apostrophes": 100,
    "C9_loanwords_g2p": 200,
    "C10_morphophonemics_enclitics": 100,
    "C11_unicode_edge_cases": 100,
    "C12_real_device_regressions": 100,
    "C13_bangla_itn_and_spoken_commands": 150,
    "C14_auto_punctuation_and_rblm_v3": 150,
}
EXPECTED_CURATED_TOTAL = sum(EXPECTED_CATEGORY_COUNTS.values())  # 2300
EXPECTED_C3_EN = 100
EXPECTED_C3_MIXED = 100
EXPECTED_C7_POSITIVE = 100
EXPECTED_C7_NEGATIVE = 100
EXPECTED_C13_ITN = 90
EXPECTED_C13_SPOKEN_CMD = 60
EXPECTED_C14_SMART = 90
EXPECTED_C14_DARI = 25
EXPECTED_C14_RBLM = 35
EXPECTED_EVAL_TOTAL = 353
EXPECTED_EVAL_BN = 275
EXPECTED_EVAL_MIXED = 78
EXPECTED_COMBINED_TOTAL = EXPECTED_CURATED_TOTAL + EXPECTED_EVAL_TOTAL  # 2653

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

# Latency & resource SLAs for Gate 12
MIN_LEXICON_WORDS = 150000
MIN_LM_VOCAB = 30000
MIN_LOAN_TABLE_ENTRIES = 20000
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
    """Validate curated benchmark cases and return a list of error strings (empty = valid)."""
    errors = []
    seen_ids = set()
    seen_mode_inputs = set()
    cat_counts = Counter()
    c3_en = 0
    c3_mixed = 0
    c7_pos = 0
    c7_neg = 0
    c13_itn = 0
    c13_spoken = 0
    c14_smart = 0
    c14_dari = 0
    c14_rblm = 0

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

        if not isinstance(inp, str):
            errors.append("%s: input must be str" % cid)
            continue
        if not isinstance(exp, str):
            errors.append("%s: expected must be str" % cid)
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

        if cat == "C3_english_passthrough":
            if mode == "en":
                c3_en += 1
            elif mode == "mixed":
                c3_mixed += 1
            else:
                errors.append("%s: C3 case must use mode 'en' or 'mixed', got %r" % (cid, mode))
            if inp != exp or not exact:
                errors.append("%s: C3 passthrough case must have exact=true and input==expected" % cid)

        if cat == "C6_bd_colloquial_verbs":
            if inp != exp or not exact:
                errors.append("%s: C6 colloquial verb case must preserve input byte-for-byte" % cid)

        if cat == "C7_context_lm_homophones":
            if isinstance(cid, str) and cid.startswith("c7-pos-"):
                c7_pos += 1
                if inp == exp:
                    errors.append("%s: C7 positive case must repair input (input != expected)" % cid)
            elif isinstance(cid, str) and cid.startswith("c7-neg-"):
                c7_neg += 1
                if inp != exp or not exact:
                    errors.append("%s: C7 negative trap must preserve input (input == expected, exact=true)" % cid)
            else:
                errors.append("%s: C7 case id must start with 'c7-pos-' or 'c7-neg-'" % cid)

        if cat == "C13_bangla_itn_and_spoken_commands":
            if mode == "pure_bn_itn":
                c13_itn += 1
            elif mode == "pure_bn_spoken_cmd":
                c13_spoken += 1
            else:
                errors.append("%s: C13 case must use mode 'pure_bn_itn' or 'pure_bn_spoken_cmd', got %r" % (cid, mode))

        if cat == "C14_auto_punctuation_and_rblm_v3":
            if mode == "pure_bn_autopunct_smart":
                c14_smart += 1
            elif mode == "pure_bn_autopunct_dari":
                c14_dari += 1
            elif mode == "pure_bn":
                c14_rblm += 1
            else:
                errors.append(
                    "%s: C14 case must use mode 'pure_bn_autopunct_smart', 'pure_bn_autopunct_dari', or 'pure_bn', got %r"
                    % (cid, mode)
                )

    if len(cases) != EXPECTED_CURATED_TOTAL:
        errors.append("total curated cases %d != expected %d" % (len(cases), EXPECTED_CURATED_TOTAL))

    for cat, expected_n in EXPECTED_CATEGORY_COUNTS.items():
        actual_n = cat_counts.get(cat, 0)
        if actual_n != expected_n:
            errors.append("category %s count %d != expected %d" % (cat, actual_n, expected_n))

    if c3_en != EXPECTED_C3_EN or c3_mixed != EXPECTED_C3_MIXED:
        errors.append(
            "C3 mode split en=%d mixed=%d != expected en=%d mixed=%d"
            % (c3_en, c3_mixed, EXPECTED_C3_EN, EXPECTED_C3_MIXED)
        )
    if c7_pos != EXPECTED_C7_POSITIVE:
        errors.append("C7 positive count %d != expected %d" % (c7_pos, EXPECTED_C7_POSITIVE))
    if c7_neg != EXPECTED_C7_NEGATIVE:
        errors.append("C7 negative count %d != expected %d" % (c7_neg, EXPECTED_C7_NEGATIVE))
    if c13_itn != EXPECTED_C13_ITN or c13_spoken != EXPECTED_C13_SPOKEN_CMD:
        errors.append(
            "C13 mode split itn=%d spoken_cmd=%d != expected itn=%d spoken_cmd=%d"
            % (c13_itn, c13_spoken, EXPECTED_C13_ITN, EXPECTED_C13_SPOKEN_CMD)
        )
    if c14_smart != EXPECTED_C14_SMART or c14_dari != EXPECTED_C14_DARI or c14_rblm != EXPECTED_C14_RBLM:
        errors.append(
            "C14 mode split smart=%d dari=%d rblm=%d != expected smart=%d dari=%d rblm=%d"
            % (c14_smart, c14_dari, c14_rblm, EXPECTED_C14_SMART, EXPECTED_C14_DARI, EXPECTED_C14_RBLM)
        )

    return errors


@dataclass
class GateResult:
    gate_id: str
    description: str
    passed: bool
    detail: str


def evaluate_gates(report):
    """Evaluate all 14 hard production gates against a JVM benchmark JSON report."""
    curated = report.get("curated") or {}
    categories = curated.get("categories") or {}
    c7 = curated.get("c7_breakdown") or {}
    c13 = curated.get("c13_breakdown") or {}
    c14 = curated.get("c14_breakdown") or {}
    eval_sec = report.get("bangla_eval") or {}
    inv = report.get("invariants") or {}
    lat = report.get("latency_ms") or {}
    res = report.get("resources") or {}

    gates = []

    # Gate 1: Curated 2,300 overall 100%
    c_total = int(curated.get("total", 0))
    c_pass = int(curated.get("passed", 0))
    c_fail = int(curated.get("failed", c_total - c_pass))
    gates.append(GateResult(
        "G01_curated_overall_pass",
        "Curated 2,300 cases 100.0% pass",
        c_total == EXPECTED_CURATED_TOTAL and c_pass == EXPECTED_CURATED_TOTAL and c_fail == 0,
        "%d/%d passed (failed=%d)" % (c_pass, c_total, c_fail),
    ))

    # Gate 2: All 14 categories 100%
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
        "G02_all_14_categories_100pct",
        "Every category C1-C14 at 100.0%",
        len(bad_cats) == 0,
        "14/14 categories 100%%" if not bad_cats else "; ".join(bad_cats),
    ))

    # Gate 3: Pure English passthrough purity (C3)
    c3 = categories.get("C3_english_passthrough") or {}
    c3_t, c3_p = int(c3.get("total", 0)), int(c3.get("passed", 0))
    gates.append(GateResult(
        "G03_english_passthrough_purity",
        "C3 English passthrough 200/200 byte-identical",
        c3_t == EXPECTED_CATEGORY_COUNTS["C3_english_passthrough"] and c3_p == c3_t,
        "%d/%d byte-identical" % (c3_p, c3_t),
    ))

    # Gate 4: Protected span integrity (C4)
    c4 = categories.get("C4_protected_spans") or {}
    c4_t, c4_p = int(c4.get("total", 0)), int(c4.get("passed", 0))
    gates.append(GateResult(
        "G04_protected_span_integrity",
        "C4 Protected spans (URL/email/handle/hashtag/semver/IPv4/time/alphanum) 150/150",
        c4_t == EXPECTED_CATEGORY_COUNTS["C4_protected_spans"] and c4_p == c4_t,
        "%d/%d intact" % (c4_p, c4_t),
    ))

    # Gate 5: BD colloquial verbal paradigm zero FP (C6)
    c6 = categories.get("C6_bd_colloquial_verbs") or {}
    c6_t, c6_p = int(c6.get("total", 0)), int(c6.get("passed", 0))
    gates.append(GateResult(
        "G05_bd_colloquial_verb_zero_fp",
        "C6 BD colloquial verbs 200/200 (0.00% FP)",
        c6_t == EXPECTED_CATEGORY_COUNTS["C6_bd_colloquial_verbs"] and c6_p == c6_t,
        "%d/%d preserved (fp=%d)" % (c6_p, c6_t, c6_t - c6_p),
    ))

    # Gate 6: Context LM homophone accuracy + 0.00% FP (C7)
    c7_pt = int(c7.get("positive_total", 0))
    c7_pp = int(c7.get("positive_passed", 0))
    c7_nt = int(c7.get("negative_total", 0))
    c7_np = int(c7.get("negative_passed", 0))
    c7_fp = int(c7.get("negative_fp", c7_nt - c7_np))
    gates.append(GateResult(
        "G06_context_lm_accuracy_zero_fp",
        "C7 Context LM 100/100 positive & 100/100 negative (0.00% FP)",
        (
            c7_pt == EXPECTED_C7_POSITIVE
            and c7_pp == EXPECTED_C7_POSITIVE
            and c7_nt == EXPECTED_C7_NEGATIVE
            and c7_np == EXPECTED_C7_NEGATIVE
            and c7_fp == 0
        ),
        "pos=%d/%d, neg=%d/%d (fp=%d)" % (c7_pp, c7_pt, c7_np, c7_nt, c7_fp),
    ))

    # Gate 7: Gold bangla_eval.jsonl bn 0.00% FP
    bn_t = int(eval_sec.get("bn_total", 0))
    bn_p = int(eval_sec.get("bn_passed", 0))
    bn_fp = int(eval_sec.get("bn_fp", bn_t - bn_p))
    gates.append(GateResult(
        "G07_gold_eval_bn_zero_fp",
        "Gold bangla_eval.jsonl bn 275/275 (0.00% FP)",
        bn_t == EXPECTED_EVAL_BN and bn_p == EXPECTED_EVAL_BN and bn_fp == 0,
        "%d/%d untouched (fp=%d)" % (bn_p, bn_t, bn_fp),
    ))

    # Gate 8: Gold bangla_eval.jsonl mixed stability (78/78, total 353/353)
    ev_t = int(eval_sec.get("total", 0))
    mx_t = int(eval_sec.get("mixed_total", 0))
    mx_p = int(eval_sec.get("mixed_passed", 0))
    mx_f = int(eval_sec.get("mixed_failed", mx_t - mx_p))
    gates.append(GateResult(
        "G08_gold_eval_mixed_stability",
        "Gold bangla_eval.jsonl mixed 78/78 (total 353/353)",
        ev_t == EXPECTED_EVAL_TOTAL and mx_t == EXPECTED_EVAL_MIXED and mx_p == EXPECTED_EVAL_MIXED and mx_f == 0,
        "mixed=%d/%d (eval_total=%d)" % (mx_p, mx_t, ev_t),
    ))

    # Gate 9: Unicode NFC across all 2,653 cases
    inv_t = int(inv.get("total_checked", 0))
    nfc_p = int(inv.get("nfc_passed", 0))
    nfc_v = int(inv.get("nfc_violations", inv_t - nfc_p))
    gates.append(GateResult(
        "G09_unicode_nfc_all_2653",
        "Unicode NFC normalization across all 2,653 cases",
        inv_t == EXPECTED_COMBINED_TOTAL and nfc_p == EXPECTED_COMBINED_TOTAL and nfc_v == 0,
        "%d/%d NFC (violations=%d)" % (nfc_p, inv_t, nfc_v),
    ))

    # Gate 10: Bengali grapheme well-formedness across all 2,653 cases
    wf_p = int(inv.get("well_formed_passed", 0))
    wf_v = int(inv.get("well_formed_violations", inv_t - wf_p))
    gates.append(GateResult(
        "G10_bengali_well_formed_all_2653",
        "Bengali grapheme well-formedness across all 2,653 cases",
        inv_t == EXPECTED_COMBINED_TOTAL and wf_p == EXPECTED_COMBINED_TOTAL and wf_v == 0,
        "%d/%d well-formed (violations=%d)" % (wf_p, inv_t, wf_v),
    ))

    # Gate 11: Pipeline idempotency f(f(x)) == f(x) across all 2,653 cases
    id_p = int(inv.get("idempotent_passed", 0))
    id_v = int(inv.get("idempotent_violations", inv_t - id_p))
    gates.append(GateResult(
        "G11_idempotency_all_2653",
        "Pipeline idempotency f(f(x)) == f(x) across all 2,653 cases",
        inv_t == EXPECTED_COMBINED_TOTAL and id_p == EXPECTED_COMBINED_TOTAL and id_v == 0,
        "%d/%d idempotent (violations=%d)" % (id_p, inv_t, id_v),
    ))

    # Gate 12: Latency SLA & resource readiness (including CS-CRF & Auto-Punct ML models)
    lex_n = int(res.get("lexicon_words", 0))
    lm_n = int(res.get("lm_vocab", 0))
    loan_n = int(res.get("loan_table_entries", 0))
    cs_ok = bool(res.get("cs_crf_loaded", False))
    ap_ok = bool(res.get("autopunct_loaded", False))
    samples = int(lat.get("samples", 0))
    mean_ms = float(lat.get("mean", 999.0))
    p95_ms = float(lat.get("p95", 999.0))
    max_ms = float(lat.get("max", 999.0))
    g12_ok = (
        lex_n >= MIN_LEXICON_WORDS
        and lm_n >= MIN_LM_VOCAB
        and loan_n >= MIN_LOAN_TABLE_ENTRIES
        and cs_ok
        and ap_ok
        and samples == EXPECTED_COMBINED_TOTAL
        and mean_ms <= MAX_MEAN_LATENCY_MS
        and p95_ms <= MAX_P95_LATENCY_MS
        and max_ms <= MAX_SINGLE_LATENCY_MS
    )
    gates.append(GateResult(
        "G12_latency_sla_and_resources",
        "Resources & ML models loaded + latency SLA (mean<=2ms, p95<=5ms, max<=50ms)",
        g12_ok,
        "lex=%d lm=%d loan=%d cs_crf=%s autopunct=%s samples=%d mean=%.3fms p95=%.3fms max=%.3fms"
        % (lex_n, lm_n, loan_n, cs_ok, ap_ok, samples, mean_ms, p95_ms, max_ms),
    ))

    # Gate 13: C13 Bangla ITN (90/90) & Spoken Edit Commands (60/60) accuracy & zero prose FP
    c13_cat = categories.get("C13_bangla_itn_and_spoken_commands") or {}
    c13_t, c13_p = int(c13_cat.get("total", 0)), int(c13_cat.get("passed", 0))
    itn_t = int(c13.get("itn_total", 0))
    itn_p = int(c13.get("itn_passed", 0))
    cmd_t = int(c13.get("spoken_cmd_total", 0))
    cmd_p = int(c13.get("spoken_cmd_passed", 0))
    g13_ok = (
        c13_t == EXPECTED_CATEGORY_COUNTS["C13_bangla_itn_and_spoken_commands"]
        and c13_p == c13_t
        and itn_t == EXPECTED_C13_ITN
        and itn_p == EXPECTED_C13_ITN
        and cmd_t == EXPECTED_C13_SPOKEN_CMD
        and cmd_p == EXPECTED_C13_SPOKEN_CMD
    )
    gates.append(GateResult(
        "G13_itn_and_spoken_commands_accuracy",
        "C13 Bangla ITN (90/90) & Spoken Edit Commands (60/60) 150/150",
        g13_ok,
        "total=%d/%d itn=%d/%d spoken_cmd=%d/%d" % (c13_p, c13_t, itn_p, itn_t, cmd_p, cmd_t),
    ))

    # Gate 14: C14 Auto-Punctuation (smart/dari_only) & RBLM v3 merges accuracy
    c14_cat = categories.get("C14_auto_punctuation_and_rblm_v3") or {}
    c14_t, c14_p = int(c14_cat.get("total", 0)), int(c14_cat.get("passed", 0))
    sm_t = int(c14.get("smart_total", 0))
    sm_p = int(c14.get("smart_passed", 0))
    dr_t = int(c14.get("dari_total", 0))
    dr_p = int(c14.get("dari_passed", 0))
    rb_t = int(c14.get("rblm_total", 0))
    rb_p = int(c14.get("rblm_passed", 0))
    g14_ok = (
        c14_t == EXPECTED_CATEGORY_COUNTS["C14_auto_punctuation_and_rblm_v3"]
        and c14_p == c14_t
        and sm_t == EXPECTED_C14_SMART
        and sm_p == EXPECTED_C14_SMART
        and dr_t == EXPECTED_C14_DARI
        and dr_p == EXPECTED_C14_DARI
        and rb_t == EXPECTED_C14_RBLM
        and rb_p == EXPECTED_C14_RBLM
    )
    gates.append(GateResult(
        "G14_autopunct_and_rblm_v3_accuracy",
        "C14 Auto-Punctuation (smart 90, dari 25) & RBLM v3 merges (35) 150/150",
        g14_ok,
        "total=%d/%d smart=%d/%d dari=%d/%d rblm=%d/%d"
        % (c14_p, c14_t, sm_p, sm_t, dr_p, dr_t, rb_p, rb_t),
    ))

    return gates


def render_summary(validation_errors, gate_results=None, report=None):
    lines = ["Rambler Bangla v37.2.0 (v38) Production Benchmark Scorer"]
    if validation_errors:
        lines.append("SCHEMA VALIDATION: FAILED (%d errors)" % len(validation_errors))
        for err in validation_errors[:25]:
            lines.append("  - %s" % err)
        if len(validation_errors) > 25:
            lines.append("  ... and %d more" % (len(validation_errors) - 25))
    else:
        lines.append(
            "SCHEMA VALIDATION: PASS (%d curated cases, 14 categories, 0 overlaps)"
            % EXPECTED_CURATED_TOTAL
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
            "PRODUCTION_BENCHMARK_V38 status=%s schema_errors=%d gates=%d/%d"
            % (status, len(validation_errors), passed_gates, len(gate_results))
        )
    else:
        status = "PASS" if not validation_errors else "FAIL"
        lines.append("")
        lines.append("PRODUCTION_BENCHMARK_V38 status=%s schema_errors=%d" % (status, len(validation_errors)))
    return "\n".join(lines)


def main(argv=None):
    parser = argparse.ArgumentParser(
        description="Validate the v37.2.0 (v38) 2,300-case production benchmark JSONL and score JVM benchmark JSON reports."
    )
    parser.add_argument("--benchmark", default=str(DEFAULT_BENCHMARK), help="curated benchmark JSONL path")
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

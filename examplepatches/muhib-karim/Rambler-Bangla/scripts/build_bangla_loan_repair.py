#!/usr/bin/env python3
"""Builds Rambler Bangla's Tier 3A RBLR v1 Bengali-script Loanword Repair table into GboardRamblerLoanRepairData.java."""
from __future__ import annotations

import argparse, json, pathlib, re, struct, sys
from collections import defaultdict

_HERE = str(pathlib.Path(__file__).resolve().parent)
if _HERE not in sys.path: sys.path.insert(0, _HERE)

from ml_java_emit import (  # noqa: E402
    BN_TOKEN_RE, BN_WORD_RE as CLEAN_BN_WORD_RE, CHUNK_SIZE, JAVA_DIR, LEXICON_JAVA, REPO, b64_chunks,
    decode_java_gzip_chunks as _decode_java_chunks, emit_java_data_class, gzip_bytes, is_clean_bn_word,
    load_spoken_lexicon, load_tsv_java_chunks, load_valid_lexicon, nfc, skeleton1, skeleton2,
)

LOAN_SPELL_JAVA, LOAN_TABLE_JAVA = JAVA_DIR / "GboardRamblerLoanSpell.java", JAVA_DIR / "GboardRamblerLoanTableData.java"
OUT_JAVA, DICTATION_DIR = JAVA_DIR / "GboardRamblerLoanRepairData.java", REPO / "tests/dictation"
MAGIC, VERSION, FLAGS, HEADER_FMT = b"RBLR", 1, 0, ">4sHHII"
HEADER_SIZE = struct.calcsize(HEADER_FMT)
JAVA_STR_RE, UNICODE_ESC_RE = re.compile(r'"((?:[^"\\]|\\.)*)"'), re.compile(r"\\u([0-9a-fA-F]{4})")
ENCLITIC_SUFFIXES = tuple("গুলোতে গুলোকে গুলোর গুলো গুলা টাকে টা\u09a4\u09c7 টার টির টায় টাও টাই টা টি ের কে তে র ও ই".split())
PROTECTED_INFLECT_SUFFIXES = tuple("গুলোতে গুলোকে গুলোর গুলো গুলা টাকে টা\u09a4\u09c7 টার টির টায় টাই টাও টা টি দের য়ের য়ে তে কে ের ে র য় ও ই".split())
EXCLUDED_NATIVE_TARGETS = frozenset({"বাংলা", "বাংলাদেশ", "আল্লাহ"})

_pair_tuple = lambda s: tuple(tuple(p.split(":")) for p in s.split())
VERIFIED_SEEDS = _pair_tuple(
    "অ্যাকুরাতে:অ্যাকিউরেট আকুরাতে:অ্যাকিউরেট অ্যাকুরেট:অ্যাকিউরেট কনভেরসেতিওন:কনভারসেশন কনভারসেতিওন:কনভারসেশন ইম্প্রুভে:ইমপ্রুভ ইমপ্রুভে:ইমপ্রুভ ভিদেওশ:ভিডিওস ভিদেওস:ভিডিওস পদকুস্ত:পডকাস্ট পডকুস্ত:পডকাস্ট পদকস্ত:পডকাস্ট "
    "আউতনমৌসল্য:অটোনোমাসলি আউতনমাসলি:অটোনোমাসলি আটনমস:অটোনোমাস মাল্টপল:মাল্টিপল পাউআরফাল:পাওয়ারফুল অ্যামবিশিস:অ্যাম্বিশাস ডিকটাতে:ডিক্টেট ডিকতাতে:ডিক্টেট পেরালেল:প্যারালেল আগ্রেসিভ:অ্যাগ্রেসিভ "
    "আডভ্যানসড:অ্যাডভান্সড মেথোডস:মেথডস রিসর্সিজ:রিসোর্সেস রিসর্সেজ:রিসোর্সেস ফ্যাক্টারি:ফ্যাক্টরি ইষু:ইস্যু ইম্পলিমেন্টেড:ইমপ্লিমেন্টেড ইম্পলিমেন্ট:ইমপ্লিমেন্ট উঠবের:ইউটিউবের"
)
COMPANION_SEEDS = _pair_tuple(
    "একুরেত:অ্যাকিউরেট অ্যাকুরেত:অ্যাকিউরেট আকিউরেট:অ্যাকিউরেট অ্যাকিয়ারাট:অ্যাকিউরেট অ্যাকিয়ারটলি:অ্যাকিউরেটলি অ্যাকুরেটলি:অ্যাকিউরেটলি কলিএনত:ক্লায়েন্ট এভেরয়থিং:এভরিথিং ইশু:ইস্যু ইশুজ:ইস্যুজ ইসু:ইস্যু ইসসু:ইস্যু ইস্সু:ইস্যু "
    "ইষুটা:ইস্যুটা ইষুটার:ইস্যুটার ইষুটাকে:ইস্যুটাকে ইষুটাতে:ইস্যুটাতে ইষুর:ইস্যুর ইষুগুলো:ইস্যুগুলো ইষুগুলোর:ইস্যুগুলোর পডকাষ্ট:পডকাস্ট পদকাস্ট:পডকাস্ট পডকাস্ত:পডকাস্ট পদকাস্ত:পডকাস্ট অটোনোমস:অটোনোমাস অটোনমাস:অটোনোমাস "
    "অটোনমাসলি:অটোনোমাসলি অটোনোমসলি:অটোনোমাসলি মাল্টিপাল:মাল্টিপল মালটিপল:মাল্টিপল মাল্টিপোল:মাল্টিপল পাউয়ারফুল:পাওয়ারফুল পাওয়ারফাল:পাওয়ারফুল অ্যাম্বিসাস:অ্যাম্বিশাস অ্যাম্বিশিস:অ্যাম্বিশাস এম্বিশাস:অ্যাম্বিশাস "
    "ডিক্টাটে:ডিক্টেট ডিকটেট:ডিক্টেট ডিকতেট:ডিক্টেট পারালেল:প্যারালেল এগ্রেসিভ:অ্যাগ্রেসিভ আডভান্সড:অ্যাডভান্সড আডভ্যানস্ট:অ্যাডভান্সড অ্যাডভ্যান্সড:অ্যাডভান্সড রিসোর্সিস:রিসোর্সেস রিসোর্সেজ:রিসোর্সেস ফ্যাক্টোরি:ফ্যাক্টরি ফেক্টরি:ফ্যাক্টরি "
    "ইম্প্রুভড:ইমপ্রুভড ইম্প্রুভিং:ইমপ্রুভিং ইম্প্রুভমেন্ট:ইমপ্রুভমেন্ট ইমপ্রুভমেন্ত:ইমপ্রুভমেন্ট কন্টিনিউঅসলি:কন্টিনিউয়াসলি কন্টিনিউয়সলি:কন্টিনিউয়াসলি কনটিনিউয়াসলি:কন্টিনিউয়াসলি কাস্টোমাইজ:কাস্টমাইজ কাস্টোমাইজড:কাস্টমাইজড কাস্টমাইজে:কাস্টমাইজ "
    "ইউটিলাইজে:ইউটিলাইজ ইউতিলাইজ:ইউটিলাইজ প্রাইঅরটি:প্রায়োরিটি প্রাইওরিটি:প্রায়োরিটি প্রাইয়োরিটি:প্রায়োরিটি প্রায়রিটি:প্রায়োরিটি পার্মিশন:পারমিশন পারমিসন:পারমিশন ক্রিতিক:ক্রিটিক স্বার্ম:সোয়ার্ম রেজুম:রিজিউম রিসুম:রিজিউম রেসুমে:রিজিউম রিভু:রিভিউ রিভেউ:রিভিউ জেমিনাই:জেমিনি বান্চ:বাঞ্চ"
)
_AVRO_CONSONANTS = dict(zip("bcdfghjklmnpqrstvwxyz", "ব ক দ ফ গ হ জ ক ল ম ন প ক র স ত ভ ও ক্স য় জ".split()))
_AVRO_DIGRAPHS = {"sh": "শ", "ch": "চ", "th": "থ", "ph": "ফ", "gh": "ঘ", "kh": "খ", "ck": "ক"}
_AVRO_INDEP_VOWELS = {"a": "আ", "e": "এ", "i": "ই", "o": "ও", "u": "উ", "ee": "ঈ", "oo": "উ", "ou": "ঔ", "au": "আউ", "ai": "আই", "oi": "ঐ", "ei": "এই"}
_AVRO_KAR_VOWELS = {"a": "া", "e": "ে", "i": "ি", "o": "ো", "u": "ু", "ee": "ী", "oo": "ু", "ou": "ৌ", "au": "ৌ", "ai": "াই", "oi": "ৈ", "ei": "েই"}
_AVRO_CONJUNCT_PAIRS = frozenset("pr tr dr kr cr gr fr br pl cl kl fl bl gl sl st sp sk sc sm sn sw nt nd ns nc nk ng nf nj nv mp mb mf ct kt pt ft lt ld lp lk lm ls rt rd rk rc rg rm rn rp rs rv rl".split())
_CONJUNCT_VARIANTS = (("মপ্লি", "ম্পলি"), ("ম্প", "মপ"), ("মপ", "ম্প"), ("ম্ব", "মব"), ("ন্ট", "নট"), ("ন্ড", "নড"), ("ন্স", "নস"), ("ঞ্চ", "ন্চ"), ("ঞ্জ", "ন্জ"), ("স্ট", "সট"), ("স্ট", "ষ্ট"), ("ক্ট", "কট"))

def _decode_java_string(raw: str) -> str:
    return nfc(UNICODE_ESC_RE.sub(lambda m: chr(int(m.group(1), 16)), raw).replace("\\'", "'").replace('\\"', '"').replace("\\\\", "\\"))

def is_suffix_compatible(stem: str, suf: str) -> bool:
    if not stem or stem[-1] in ("\u09cd", "\u0981"): return False
    last = stem[-1]; v_end, iv_end = ("\u09be" <= last <= "\u09cc") or last == "\u09d7", "\u0985" <= last <= "\u0994"
    if suf in ("\u09c7\u09b0", "\u09c7"): return not v_end and not iv_end and last not in ("\u09ce", "\u0982", "\u0983")
    if suf in ("\u09af\u09bc\u09c7\u09b0", "\u09af\u09bc\u09c7"): return last == "\u0982" or v_end or iv_end
    return (v_end or iv_end) if suf in ("\u09af\u09bc", "\u09b0") else True

def _extract_java_strings(src: str, anchor: str) -> list[str]:
    m = re.match(r'(?:"(?:\\.|[^"\\])*"|[^;"])*', src[src.index("(", src.index(anchor)):])
    return [_decode_java_string(s.group(1)) for s in JAVA_STR_RE.finditer(m.group(0))] if m else []

def parse_loan_spell_java(loan_spell_java: pathlib.Path = LOAN_SPELL_JAVA):
    src = loan_spell_java.read_text(encoding="utf-8")
    _map = lambda anchor: {strs[i].lower(): strs[i + 1] for strs in (_extract_java_strings(src, anchor),) for i in range(0, len(strs) - 1, 2)}
    return _map("OVERRIDE ="), _map("CURATED_BANGLA_LOANS ="), _map("CONTRACTIONS ="), set(_extract_java_strings(src, "NATIVE_BN_HOMOGRAPHS ="))

def load_benchmark_expected_tokens(dictation_dir: pathlib.Path = DICTATION_DIR) -> set[str]:
    tokens: set[str] = set()
    if dictation_dir.is_dir():
        for path in sorted(dictation_dir.glob("*.jsonl")):
            for line in path.read_text(encoding="utf-8").splitlines():
                if (s := line.strip()):
                    row = json.loads(s)
                    for v in [row.get("expected"), row.get("say")] + (row.get("must_contain") if isinstance(row.get("must_contain"), list) else []):
                        if isinstance(v, str): tokens.update(BN_TOKEN_RE.findall(nfc(v)))
    return tokens

def avro_literal(en: str, *, use_conjuncts: bool = True, retroflex: bool = False, initial_ae: bool = False) -> str:
    s, out, i, last_cons, n = en.lower(), [], 0, False, len(en)
    def emit_cons(bn: str, joins: bool = False):
        nonlocal last_cons
        if use_conjuncts and last_cons and joins and out: out.append("\u09cd")
        out.append(bn); last_cons = True
    def emit_vowel(key: str):
        nonlocal last_cons; out.append("অ্যা" if (initial_ae and i == 0 and key == "a") else (_AVRO_KAR_VOWELS if last_cons else _AVRO_INDEP_VOWELS)[key]); last_cons = False
    while i < n:
        rem, dg = s[i:], s[i : i + 2]
        if rem.startswith(("tion", "sion")):
            emit_cons(("ট" if retroflex else "ত") if rem[0] == "t" else "স", i > 0 and s[i - 1 : i + 1] in _AVRO_CONJUNCT_PAIRS); out.append("িওন"); last_cons, i = True, i + 4
        elif dg in _AVRO_DIGRAPHS: emit_cons(_AVRO_DIGRAPHS[dg]); i += 2
        elif dg == "ng": is_end = i + 2 == n or s[i + 2] not in "aeiouy"; out.append("ং" if is_end else "ঙ্গ"); last_cons, i = not is_end, i + 2
        elif dg == "qu": emit_cons("ক"); out.append("ু"); last_cons, i = False, i + 2
        elif dg in _AVRO_INDEP_VOWELS: emit_vowel(dg); i += 2
        else:
            ch = s[i]
            if i + 1 < n and s[i + 1] == ch and ch in _AVRO_CONSONANTS and ch not in "wy": i += 1
            if ch in "aeiou": emit_vowel(ch)
            elif ch == "y": out.append("ি" if (i == n - 1 and last_cons) else ("য়" if last_cons else "ইয়")); last_cons = False
            elif ch == "w": out.append("ও" if i == 0 else ("উ" if last_cons else "ও")); last_cons = False
            elif ch in _AVRO_CONSONANTS:
                bn = "স" if (ch == "c" and i + 1 < n and s[i + 1] in "eiy") else ("ট" if (retroflex and ch == "t") else ("ড" if (retroflex and ch == "d") else _AVRO_CONSONANTS[ch]))
                emit_cons(bn, i > 0 and (s[i - 1] + ch) in _AVRO_CONJUNCT_PAIRS)
            i += 1
    return nfc("".join(out))

def generate_avro_literal_variants(en: str) -> set[str]:
    return {v for uc in ((True, False) if len(en) >= 7 else (True,)) for rt in (False, True) for ae in ((False, True) if en.startswith("a") else (False,))
            if (v := avro_literal(en, use_conjuncts=uc, retroflex=rt, initial_ae=ae))}

def generate_silent_e_and_tion_variants(en: str, canonical_bn: str) -> set[str]:
    out = {canonical_bn[:-trim] + r for en_s, bn_s, trim, repls in (
        ("ate", "েট", 2, ("াতে", "াটে", "েত")), ("ble", "বল", 2, ("ব্লে",)), ("gle", "গল", 2, ("গ্লে",)), ("ple", "পল", 2, ("প্লে",)),
        ("tion", "শন", 2, ("তিওন", "টিওন", "শান")), ("tions", "শনস", 3, ("তিওনস", "টিওনস", "শানস")),
        ("sion", "শন", 2, ("সিওন", "শান")), ("sions", "শনস", 3, ("সিওনস",)), ("ine", "াইন", 3, ("িনে",)), ("ile", "াইল", 3, ("িলে",)),
    ) if en.endswith(en_s) and canonical_bn.endswith(bn_s) for r in repls}
    if en.endswith("ite") and canonical_bn.endswith("াইট"): out.update((canonical_bn[:-3] + "িতে", canonical_bn[:-1] + "তে"))
    return {nfc(v) for v in out}

def generate_dentalized_variants(canonical_bn: str) -> set[str]:
    out = set()
    if "ট" in canonical_bn: out.add(canonical_bn.replace("ট", "ত"))
    if "ড" in canonical_bn: out.add(canonical_bn.replace("ড", "দ"))
    if "ট" in canonical_bn and "ড" in canonical_bn: out.add(canonical_bn.replace("ট", "ত").replace("ড", "দ"))
    return {nfc(v) for v in out}

def generate_loan_orthography_variants(en: str, canonical_bn: str) -> set[str]:
    if len(canonical_bn) < 6: return set()
    out = {canonical_bn.replace(src, dst) for src, dst in _CONJUNCT_VARIANTS if src in canonical_bn}
    if canonical_bn.startswith("অ্যা"): out.add("আ" + canonical_bn[3:])
    if en.endswith("s") and not en.endswith(("ss", "us", "is", "ous", "as")) and canonical_bn.endswith("স"): out.add(canonical_bn[:-1] + "জ")
    return {nfc(v) for v in out}

def load_external_tsv(tsv_path: pathlib.Path) -> list[tuple[str, str]]:
    pairs = []
    for raw in tsv_path.read_text(encoding="utf-8").splitlines():
        if not (line := raw.strip()) or line.startswith("#") or "\t" not in line: continue
        bad, canon = nfc(line.split("\t")[0].strip()), nfc(line.split("\t")[1].strip())
        if not (bad.lower() in ("bad_bn", "bad", "src", "source") and canon.lower() in ("canonical_bn", "canonical", "dst", "target")): pairs.append((bad, canon))
    return pairs

def simulate_repair_word(word: str, repair_map: dict[str, str], canonical_targets: set[str], valid_bn: set[str], curated_outputs: set[str]) -> str | None:
    if not word or len(word) < 3 or (w := nfc(word)) in valid_bn or w in canonical_targets or w in curated_outputs: return None
    if (direct := repair_map.get(w)) is not None: return direct
    for suf in ENCLITIC_SUFFIXES:
        if len(w) >= len(suf) + 3 and w.endswith(suf) and (stem := w[:-len(suf)]) not in valid_bn and stem not in canonical_targets and stem not in curated_outputs:
            if (fixed := repair_map.get(stem)) is not None and is_suffix_compatible(fixed, suf): return fixed + suf
    return None

def load_loan_table_entries(java_path: pathlib.Path = LOAN_TABLE_JAVA, max_entries: int = 3500) -> dict[str, str]:
    out: dict[str, str] = {}
    for en_raw, bn_raw in load_tsv_java_chunks(java_path, "gzipBase64Chunks"):
        en, bn = en_raw.strip().lower(), nfc(bn_raw.strip())
        if en.isascii() and en.isalpha() and 5 <= len(en) <= 18 and is_clean_bn_word(bn, min_len=5) and en not in out:
            out[en] = bn
            if len(out) >= max_entries: break
    return out

def build_repair_pairs(*, valid_bn, spoken_bn, override_map, curated_map, contractions_map, native_homographs, benchmark_expected, external_pairs=None, extra_loan_lexicon=None):
    stats: dict[str, int] = defaultdict(int)
    curated_outputs = (set(override_map.values()) | set(curated_map.values()) | set(contractions_map.values())) - native_homographs
    loan_lexicon = {k: nfc(v) for src_map in (extra_loan_lexicon or {}, override_map, curated_map) for k, v in src_map.items()}
    blocked_targets = set(native_homographs) | set(EXCLUDED_NATIVE_TARGETS); loan_values = {v for v in loan_lexicon.values() if v not in blocked_targets}
    native_spoken = [w for w in spoken_bn[:5000] if w not in loan_values and w not in curated_outputs]
    native_skel1, native_skel2 = {skeleton1(w) for w in native_spoken}, {skeleton2(w) for w in native_spoken}; result: dict[str, str] = {}; seed_keys: set[str] = set()
    for src_pairs, is_seed, tag in ((VERIFIED_SEEDS, True, "verified_seed"), (COMPANION_SEEDS, True, "companion_seed"), (external_pairs or (), False, "external_tsv")):
        for bad, canon in src_pairs:
            b, c = nfc(bad), nfc(canon)
            reason = next((r for cond, r in ((not is_clean_bn_word(b, 3) or not is_clean_bn_word(c, 3), "unclean"), (b == c, "self"), (c in blocked_targets, "native_target"),
                                             (b in valid_bn, "valid_bn"), (b in benchmark_expected, "bench"), (b in curated_outputs, "curated_out"), (b in result, "dup")) if cond), None)
            if reason: stats[f"skip_{reason}_{tag}"] += 1
            else:
                result[b] = c; stats[f"added_{tag}"] += 1
                if is_seed: seed_keys.add(b)
    protected_stems = curated_outputs | set(result.values())
    _is_infl_prot = lambda w: any(len(w) > len(s) + 2 and w.endswith(s) and w[:-len(s)] in protected_stems and is_suffix_compatible(w[:-len(s)], s) for s in PROTECTED_INFLECT_SUFFIXES) or any(len(w) >= len(s) + 3 and w.endswith(s) and w[:-len(s)] in valid_bn and is_suffix_compatible(w[:-len(s)], s) for s in ENCLITIC_SUFFIXES)
    auto_cands: dict[str, set[str]] = defaultdict(set)
    for en, canon in sorted(loan_lexicon.items()):
        if en.isascii() and en.isalpha() and len(en) >= 5 and is_clean_bn_word(canon, 5) and canon not in blocked_targets:
            for v in (generate_avro_literal_variants(en) | generate_silent_e_and_tion_variants(en, canon) | generate_dentalized_variants(canon) | generate_loan_orthography_variants(en, canon)):
                if v != canon and is_clean_bn_word(v, 5): auto_cands[v].add(canon)
    for bad, targets in sorted(auto_cands.items()):
        if len(targets) != 1: stats["skip_ambiguous_auto"] += 1
        elif bad in result: continue
        elif bad in valid_bn or bad in benchmark_expected or bad in curated_outputs: stats["skip_protected_auto"] += 1
        elif _is_infl_prot(bad): stats["skip_inflected_auto"] += 1
        elif skeleton1(bad) in native_skel1 or skeleton2(bad) in native_skel2: stats["skip_spoken_collision_auto"] += 1
        else: result[bad] = next(iter(targets)); stats["added_auto"] += 1
    values = set(result.values())
    for k in list(result):
        if k in values: del result[k]; stats["pruned_key_value_overlap"] += 1
        elif k not in seed_keys and any(len(k) >= len(s) + 3 and k.endswith(s) and k[:-len(s)] in values for s in ENCLITIC_SUFFIXES):
            del result[k]; stats["pruned_suffixed_target_key"] += 1
    values = set(result.values())
    for tok in sorted(benchmark_expected):
        if simulate_repair_word(tok, result, values, valid_bn, curated_outputs) is not None:
            for suf in ENCLITIC_SUFFIXES:
                if len(tok) >= len(suf) + 3 and tok.endswith(suf) and (stem := tok[:-len(suf)]) in result: del result[stem]; stats["pruned_bench_suffix_fp"] += 1
            if tok in result: del result[tok]; stats["pruned_bench_direct_fp"] += 1
    final_values = set(result.values())
    for name, forbidden in (("bad_bn in valid_bn", valid_bn), ("bad_bn in benchmark", benchmark_expected), ("keys & values overlap", final_values), ("bad_bn in curated_outputs", curated_outputs)):
        if set(result) & forbidden: raise RuntimeError(f"Invariant violation: {name}!")
    for bad in list(result):
        if (r1 := simulate_repair_word(bad, result, final_values, valid_bn, curated_outputs)) != result[bad]: raise RuntimeError(f"Direct lookup mismatch for {bad}: {r1} != {result[bad]}")
        if (r2 := simulate_repair_word(r1, result, final_values, valid_bn, curated_outputs)) is not None: raise RuntimeError(f"Idempotency violation: {bad} -> {r1} -> {r2}")
        for suf in ENCLITIC_SUFFIXES:
            if (r1s := simulate_repair_word(bad + suf, result, final_values, valid_bn, curated_outputs)) is not None and simulate_repair_word(r1s, result, final_values, valid_bn, curated_outputs) is not None:
                del result[bad]; stats["pruned_suffix_chain"] += 1; break
    final_values = set(result.values())
    for tok in benchmark_expected:
        if (r := simulate_repair_word(tok, result, final_values, valid_bn, curated_outputs)) is not None: raise RuntimeError(f"Benchmark expected token altered: {tok} -> {r}")
    return dict(sorted(result.items())), dict(stats)

def encode_rblr_v1(pairs: dict[str, str]) -> bytes:
    items = sorted((nfc(k), nfc(v)) for k, v in pairs.items()); payload = "\n".join(f"{k}\t{v}" for k, v in items).encode("utf-8")
    return struct.pack(HEADER_FMT, MAGIC, VERSION, FLAGS, len(items), len(payload)) + payload

def decode_rblr_v1(raw: bytes) -> dict[str, str]:
    if len(raw) < HEADER_SIZE: raise ValueError(f"RBLR payload too short: {len(raw)} bytes")
    magic, version, flags, entry_count, payload_len = struct.unpack_from(HEADER_FMT, raw, 0)
    if magic != MAGIC or version != VERSION or flags != FLAGS: raise ValueError(f"Invalid RBLR header: magic={magic!r} version={version} flags={flags}")
    if len(raw) != HEADER_SIZE + payload_len: raise ValueError(f"RBLR payload length mismatch: expected {HEADER_SIZE + payload_len}, got {len(raw)}")
    if entry_count == 0:
        if payload_len != 0: raise ValueError("Non-empty payload for 0 entries")
        return {}
    lines = raw[HEADER_SIZE : HEADER_SIZE + payload_len].decode("utf-8").split("\n")
    if len(lines) != entry_count: raise ValueError(f"Entry count mismatch: header={entry_count}, lines={len(lines)}")
    out, prev_key = {}, ""
    for i, line in enumerate(lines):
        if "\t" not in line: raise ValueError(f"Missing tab on line {i}: {line!r}")
        bad, canon = line.split("\t", 1)
        if not bad or not canon or "\t" in canon: raise ValueError(f"Malformed pair on line {i}: {line!r}")
        if i > 0 and bad <= prev_key: raise ValueError(f"Payload keys not strictly sorted at line {i}: {bad!r} <= {prev_key!r}")
        out[bad], prev_key = canon, bad
    return out

def decode_java_rblr(java_path: pathlib.Path = OUT_JAVA) -> tuple[bytes, dict[str, str]]:
    raw = _decode_java_chunks(java_path, "DATA_GZIP_BASE64_CHUNKS"); return raw, decode_rblr_v1(raw)

def emit_java(out_path: pathlib.Path, raw_bytes: bytes, entry_count: int) -> tuple[int, int]:
    gz = gzip_bytes(raw_bytes); chunks = b64_chunks(gz)
    emit_java_data_class(
        out_path, class_name="GboardRamblerLoanRepairData",
        doc_lines=["Generated Tier 3A Bengali-script English loanword repair table (RBLR v1).", "",
                   f"<p>Entries: {entry_count}; Raw: {len(raw_bytes)} B; Payload: {len(gz)} B gzip ({len(chunks)} chunk{'s' if len(chunks) != 1 else ''}).</p>",
                   "<p>Generated by {@code scripts/build_bangla_loan_repair.py}.</p>"],
        constants=[f"static final int ENTRY_COUNT = {entry_count};"], chunk_blocks=[("static final String[] DATA_GZIP_BASE64_CHUNKS = new String[] {", chunks, True)],
    )
    return len(gz), len(chunks)

def main(argv: list[str] | None = None) -> int:
    ap = argparse.ArgumentParser(description="Build GboardRamblerLoanRepairData.java (RBLR v1).")
    for f, k in (("--input", {"type": pathlib.Path, "default": None}), ("--output", {"type": pathlib.Path, "default": OUT_JAVA}), ("--dump-tsv", {"type": pathlib.Path, "default": None}),
                 ("--expand-loan-table", {"type": int, "default": 0}), ("--dry-run", {"action": "store_true"})):
        ap.add_argument(f, **k)
    args = ap.parse_args(argv); ov, cu, co, nh = parse_loan_spell_java(LOAN_SPELL_JAVA)
    pairs, stats = build_repair_pairs(
        valid_bn=load_valid_lexicon(LEXICON_JAVA), spoken_bn=load_spoken_lexicon(LEXICON_JAVA), override_map=ov, curated_map=cu, contractions_map=co, native_homographs=nh,
        benchmark_expected=load_benchmark_expected_tokens(DICTATION_DIR), external_pairs=load_external_tsv(args.input) if args.input is not None else None,
        extra_loan_lexicon=load_loan_table_entries(LOAN_TABLE_JAVA, args.expand_loan_table) if args.expand_loan_table > 0 else None,
    )
    raw_bytes = encode_rblr_v1(pairs)
    if decode_rblr_v1(raw_bytes) != pairs: raise RuntimeError("Round-trip RBLR v1 decode mismatch!")
    if args.dump_tsv is not None: args.dump_tsv.write_text("\n".join(f"{k}\t{v}" for k, v in pairs.items()) + "\n", encoding="utf-8")
    gz_n, chunks = (len(gz := gzip_bytes(raw_bytes)), len(b64_chunks(gz))) if args.dry_run else emit_java(args.output, raw_bytes, len(pairs))
    print(f"RBLR v1 built: entries={len(pairs)}, unique_targets={len(set(pairs.values()))}, raw={len(raw_bytes)}B, gzip={gz_n}B, chunks={chunks}")
    print(f"Stats: {json.dumps(stats, sort_keys=True)}"); return 0

if __name__ == "__main__":
    raise SystemExit(main())

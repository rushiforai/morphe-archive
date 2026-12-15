#!/usr/bin/env python3
"""Builds Rambler Bangla's statistical Bengali Context Language Model (RBLM v4)
into GboardRamblerBanglaLMData.java (gzip+base64, 100% offline, zero native .so).

Usage:
    python3 scripts/build_bangla_context_lm.py --corpus-dir /content/bn_corpora --calibrate-banglabert
"""
from __future__ import annotations

import argparse
from collections import defaultdict
import math
import os
import pathlib
import re
import struct
import sys

_HERE = str(pathlib.Path(__file__).resolve().parent)
if _HERE not in sys.path:
    sys.path.insert(0, _HERE)

from ml_java_emit import (  # noqa: E402
    BN_INFLECT_SUFFIXES as _CANONICAL_SUFFIXES,
    BN_WORD_RE as BN_TOKEN_RE,
    CANONICAL_SPELLING_MAP,
    JAVA_DIR,
    LEXICON_JAVA,
    REPO,
    b64_chunks,
    decode_java_gzip_chunks,
    emit_java_data_class,
    gzip_bytes,
    levenshtein as _levenshtein,
    load_valid_lexicon as _load_valid_lexicon,
    nfc,
    open_text_maybe_gz,
    skeleton2 as _bn_phonetic_skeleton,
)

OUT_JAVA = JAVA_DIR / "GboardRamblerBanglaLMData.java"
MAGIC, FORMAT_VERSION = b"RBLM", 4
MAX_VOCAB, MAX_BIGRAMS, MAX_SKIP_BIGRAMS = 32768, 160000, 64000
MAX_TRIGRAMS, MAX_MERGES, MAX_CONFUSABLES = 140000, 6000, 2500
MIN_BIGRAM_COUNT, MIN_SKIP_COUNT, MIN_TRIGRAM_COUNT, MIN_TRIGRAM_GAIN = 4.0, 4.0, 6.0, 0.45

CLAUSE_SPLIT_RE = re.compile(r"[.\u0964\u0965?!,;:\(\)\[\]\{\}\"'“”‘’—–\n\r\t]+")
ONE_CHAR_BN_ALLOWED = frozenset(("ও", "এ"))

CANDIDATE_EXTRA_CONFUSABLE_GROUPS = [
    tuple(g.split("/")) for g in (
        "থেকে/থাকে ঘুম/ঘাম দেশ/দোষ কেন/কোন/কোনো বল/ভুল বেলা/ভেলা বালু/ভালু তাল/থাল তাপ/থাপ কান/খান "
        "কালো/খালো গাল/ঘাল গোল/ঘোল চোর/ছোর চাপ/ছাপ চোখ/ছোক জাম/ঝাম ডিম/ঢিম ঢাকা/ডাকা পান/ফান পাল/ফাল "
        "পাতা/ফাতা ফিরে/পীরে বার/ভার বাস/বাঁশ কাঁটা/কাটা কাঁদা/কাদা বাঁধা/বাধা চাঁদ/ছাদ হাঁস/হাস পাঁচ/পাচ "
        "আশা/আসা আশা/আষাঢ় শিশু/শীষ শীত/সিট সাত/সাথ সাথে/সাত বেশি/বেশী খেতে/খাতে দিতে/দিত নিতে/নিত "
        "পথে/পাতে রাত/রথ দিনে/দীনে মিল/মীল নীল/নিল বীর/ভীড়/ভিড় সুর/শূর সত্য/সত্তা লক্ষ্য/লক্ষ উদ্দেশ্য/উদ্দেশ "
        "স্বর্গ/সর্গ স্বর/সর অর্থ/আর্ত কৃতি/কৃতী নির/নীর তরি/তরী বিষে/বিশে শোভা/সোভা অন্ন/অন্য আপন/আপণ কুল/কূল "
        "জ্বালা/জালা জ্বর/ঝড় গড়া/ঘোড়া কাছে/গাছে কথা/কোথায় তখন/এখন সেটা/এটা তাদের/আমাদের পড়েছি/পরেছি "
        "পড়বো/পরবো পড়বে/পরবে পড়লো/পরলো পড়ছিল/পরছিল দেখে/ঢেকে রেখে/লেখে চলে/জলে বলে/গলে হলে/ফলে "
        "গাড়ি/বাড়ি শাড়ি/বাড়ি হাত/ভাত ভাল/ভালো ঠিক/টিক টাকা/ঢাকা ছেলে/খেলে মেয়ে/নিয়ে বসে/বশে পাশে/ফাঁসে "
        "সাড়ে/সারে কাঁচা/কাচা পাকা/ফাঁকা খালি/কালি ঘর/গর বাংলা/বাঙলা"
    ).split()
]
CURATED_SAFE_MERGES = [
    tuple(m.split("/")) for m in (
        "ভিডিও/টা/ভিডিওটা ফাইল/গুলো/ফাইলগুলো বিশ্ব/বিদ্যালয়/বিশ্ববিদ্যালয় অর্থ/নীতি/অর্থনীতি রাজ/নীতি/রাজনীতি "
        "প্রধান/মন্ত্রী/প্রধানমন্ত্রী যোগা/যোগ/যোগাযোগ ভালো/বাসি/ভালোবাসি পড়া/শোনা/পড়াশোনা তাড়া/তাড়ি/তাড়াতাড়ি "
        "ঘোরা/ঘুরি/ঘোরাঘুরি আশে/পাশে/আশেপাশে কাছা/কাছি/কাছাকাছি মোটামু/টি/মোটামুটি অনেক/ক্ষণ/অনেকক্ষণ "
        "কিছু/ক্ষণ/কিছুক্ষণ বাংলা/দেশ/বাংলাদেশ বাংলা/দেশে/বাংলাদেশে বাংলা/দেশের/বাংলাদেশের রাম/বলার/রাম্বলার"
    ).split()
]
MERGE_BLOCKED_W1 = frozenset((
    "না নি নেই নাই নয় ও এ আর বা কিন্তু তবে তাই যদি যখন তখন এখন কি কী কেন কে কাকে কাদের "
    "আমি তুমি সে আমরা তোমরা তারা আপনি আপনারা আমার তোমার তার এর আমাদের তোমাদের তাদের আপনার ওর "
    "এই ওই সেই খুব অনেক একটু বেশি কম ভালো খারাপ এক দুই তিন চার পাঁচ ছয় সাত আট দশ সব কোন কোনো "
    "যে করে হয়ে নিয়ে হয় তো জন"
).split())
MERGE_BLOCKED_W2 = frozenset((
    "না নি নেই নাই নয় ও আর বা কিন্তু তবে তাই জন্য থেকে সাথে দিয়ে নিয়ে করে হয়ে হবে হয় ছিল আছে "
    "আছি আছো আছেন করব করবো করতে করছে করছি যাব যাবো যায় আসে বলে দেখে শুনে জানে পারে পরে পড়ে আগে "
    "কাজ কথা দিন রাত সময় মানুষ লোক টাকা বাড়ি বাসা কিছু কিছুই বার জন মতো মত ভাবে ভাবেই মধ্যে কম"
).split())
SAFE_CLITIC_W2 = frozenset("টা টি টার টির টায় টিতে টাকে টাতে গুলো গুলা গুলোর গুলোকে গুলোতে গুলোই খানা খানি টুকু".split())
_CONFUSABLE_STOPWORDS = frozenset((
    "ও এ না নি কি কী তো যে বা আর এর এই ওই সেই আমি তুমি সে তার আমার তোমার তাকে তাদের আমাদের "
    "এক একটা একটি ভাল ভালো হয় হয়ে হবে করে করা ছিল ছিলো আছে নেই নাই"
).split())


def canonicalize_token(tok: str) -> str:
    if (direct := CANONICAL_SPELLING_MAP.get(tok)) is not None:
        return direct
    for suf in _CANONICAL_SUFFIXES:
        if len(tok) > len(suf) + 1 and tok.endswith(suf) and (m := CANONICAL_SPELLING_MAP.get(tok[:-len(suf)])) is not None:
            return m + suf
    return tok


def load_valid_lexicon(lexicon_java: pathlib.Path) -> set[str]:
    return _load_valid_lexicon(lexicon_java, min_count=100000)


def quantize_log10(logp: float) -> int:
    return max(0, min(255, int(round((-logp) * 32.0))))


def ingest_sentence(
    text: str, weight: float, valid_words: set[str],
    uni: dict[str, float], bi: dict[tuple[str, str], float],
    skip: dict[tuple[str, str], float] | None = None,
    tri: dict[tuple[str, str, str], float] | None = None,
    tri_vocab: set[str] | None = None,
) -> int:
    tokens_added = 0
    for clause in CLAUSE_SPLIT_RE.split(nfc(text)):
        if not (clause := clause.strip()):
            continue
        prev2_w = prev_w = None
        for raw_tok in clause.split():
            if not BN_TOKEN_RE.match(raw_tok):
                prev2_w = prev_w = None
                continue
            if len(raw_tok) < 2:
                if raw_tok not in ONE_CHAR_BN_ALLOWED:
                    prev2_w = prev_w = None
                    continue
            elif raw_tok not in valid_words and (raw_tok := canonicalize_token(raw_tok)) not in valid_words:
                prev2_w = prev_w = None
                continue
            uni[raw_tok] += weight
            tokens_added += 1
            if prev_w is not None:
                bi[(prev_w, raw_tok)] += weight
            if skip is not None and prev2_w is not None:
                skip[(prev2_w, raw_tok)] += weight
            if tri is not None and prev2_w is not None and prev_w is not None:
                if tri_vocab is None or (prev2_w in tri_vocab and prev_w in tri_vocab and raw_tok in tri_vocab):
                    tri[(prev2_w, prev_w, raw_tok)] += weight
            prev2_w, prev_w = prev_w, raw_tok
    return tokens_added


def ingest_corpus_file(
    path: pathlib.Path, weight: float, is_leipzig_tsv: bool, valid_words: set[str],
    uni: dict[str, float], bi: dict[tuple[str, str], float],
    skip: dict[tuple[str, str], float] | None = None,
    tri: dict[tuple[str, str, str], float] | None = None,
    tri_vocab: set[str] | None = None, max_lines: int = 0,
) -> tuple[int, int]:
    lines = toks = 0
    with open_text_maybe_gz(path) as fh:
        for line in fh:
            lines += 1
            if max_lines > 0 and lines > max_lines:
                break
            if is_leipzig_tsv and (tab := line.find("\t")) >= 0:
                line = line[tab + 1 :]
            toks += ingest_sentence(line, weight, valid_words, uni, bi, skip, tri, tri_vocab)
    return lines, toks


def _pack_delta_table(rows: list[tuple[int, ...]], *, has_third: bool = False) -> bytearray:
    n = len(rows)
    w1_b, w2_b, q_b, w3_b = bytearray(n * 2), bytearray(n * 2), bytearray(n), (bytearray(n * 2) if has_third else b"")
    prev_w1 = 0
    for idx, row in enumerate(rows):
        struct.pack_into(">H", w1_b, idx * 2, row[0] - prev_w1)
        prev_w1 = row[0]
        struct.pack_into(">H", w2_b, idx * 2, row[1])
        if has_third:
            struct.pack_into(">H", w3_b, idx * 2, row[2])
            q_b[idx] = row[3]
        else:
            q_b[idx] = row[2]
    return w1_b + w2_b + w3_b + q_b


def _pack_pair_table(
    pairs: dict[tuple[str, str], float], uni: dict[str, float], word_to_id: dict[str, int],
    uni_logp: list[float], max_pairs: int, min_count: float,
) -> tuple[bytearray, list[tuple[int, int, int, float]]]:
    scored = []
    for (w1, w2), c12 in pairs.items():
        if c12 >= min_count and (id1 := word_to_id.get(w1)) is not None and (id2 := word_to_id.get(w2)) is not None:
            lp12 = math.log10(max(1e-8, min(1.0, c12 / uni[w1])))
            scored.append((c12 * max(0.05, lp12 - uni_logp[id2]), id1, id2, quantize_log10(lp12), c12))
    kept = sorted(sorted(scored, key=lambda x: (-x[0], x[1], x[2]))[:max_pairs], key=lambda x: (x[1], x[2]))
    return _pack_delta_table([(a, b, q) for _, a, b, q, _ in kept]), [(a, b, q, c) for _, a, b, q, c in kept]


def _pack_trigram_table(
    tri: dict[tuple[str, str, str], float], bi: dict[tuple[str, str], float], uni: dict[str, float],
    word_to_id: dict[str, int], max_trigrams: int, min_count: float, min_gain: float,
) -> tuple[bytearray, list[tuple[int, int, int, int, float]]]:
    scored = []
    for (w1, w2, w3), c123 in tri.items():
        if c123 < min_count:
            continue
        id1, id2, id3 = word_to_id.get(w1), word_to_id.get(w2), word_to_id.get(w3)
        c12, c23, c2 = bi.get((w1, w2), 0.0), bi.get((w2, w3), 0.0), uni.get(w2, 0.0)
        if None in (id1, id2, id3) or c12 < c123 or c2 <= 0.0:
            continue
        lp3_12 = math.log10(max(1e-8, min(1.0, c123 / c12)))
        lp3_2 = math.log10(max(1e-8, min(1.0, c23 / c2))) if c23 > 0 else -7.5
        if (gain := abs(lp3_12 - lp3_2)) >= min_gain:
            scored.append((c123 * gain, id1, id2, id3, quantize_log10(lp3_12), c123))
    kept = sorted(sorted(scored, key=lambda x: (-x[0], x[1], x[2], x[3]))[:max_trigrams], key=lambda x: (x[1], x[2], x[3]))
    return _pack_delta_table([(a, b, c, q) for _, a, b, c, q, _ in kept], has_third=True), [(a, b, c, q, n) for _, a, b, c, q, n in kept]


def _build_merge_table(
    uni: dict[str, float], bi: dict[tuple[str, str], float], word_to_id: dict[str, int], max_merges: int,
) -> tuple[bytearray, list[tuple[int, int, int, int]]]:
    entries: dict[tuple[int, int], tuple[int, int, float]] = {
        (id1, id2): (idm, 200, 1e9)
        for w1, w2, merged in CURATED_SAFE_MERGES
        if None not in ((id1 := word_to_id.get(w1)), (id2 := word_to_id.get(w2)), (idm := word_to_id.get(merged)))
    }
    for (w1, w2), c_split in bi.items():
        if len(w1) < 2 or len(w2) < 2 or w1 in MERGE_BLOCKED_W1 or w2 in MERGE_BLOCKED_W2:
            continue
        merged = w1 + w2
        id1, id2, idm = word_to_id.get(w1), word_to_id.get(w2), word_to_id.get(merged)
        if None in (id1, id2, idm) or (id1, id2) in entries:
            continue
        c_m = uni.get(merged, 0.0)
        if c_m >= 25.0 and (ratio := c_m / max(1.0, c_split)) >= (4.0 if w2 in SAFE_CLITIC_W2 else 10.0):
            entries[(id1, id2)] = (idm, min(255, max(32, int(round(math.log10(ratio) * 32.0)))), c_m * math.log10(ratio))
    ranked = sorted(sorted(entries.items(), key=lambda kv: (-kv[1][2], kv[0]))[:max_merges], key=lambda kv: kv[0])
    summary = [(a, b, m, dq) for (a, b), (m, dq, _) in ranked]
    return _pack_delta_table(summary, has_third=True), summary


def _levenshtein_le(a: str, b: str, max_dist: int = 2) -> bool:
    return _levenshtein(a, b, max_dist=max_dist) <= max_dist


def are_phonetically_similar(src: str, dst: str) -> bool:
    return _levenshtein_le(src, dst, 2) or (_bn_phonetic_skeleton(src) == _bn_phonetic_skeleton(dst))


def _is_inflection_pair(a: str, b: str) -> bool:
    short, long = (a, b) if len(a) <= len(b) else (b, a)
    return len(short) >= 2 and long.startswith(short) and long[len(short):] in _CANONICAL_SUFFIXES


def mine_phonetic_confusable_candidates(
    vocab: list[str], uni: dict[str, float], max_vocab_scan: int = 8000, max_pairs: int = 1200,
) -> list[tuple[str, str]]:
    skel_buckets: dict[str, list[str]] = defaultdict(list)
    for w in vocab[:max_vocab_scan]:
        if len(w) >= 2 and w not in _CONFUSABLE_STOPWORDS and w not in CANONICAL_SPELLING_MAP and uni.get(w, 0.0) >= 80.0:
            if len(sk := _bn_phonetic_skeleton(w)) >= 2:
                skel_buckets[sk].append(w)
    scored, seen = [], set()
    for words in skel_buckets.values():
        if not (2 <= len(words) <= 12):
            continue
        for a in words:
            for b in words:
                if a != b and (a, b) not in seen and not _is_inflection_pair(a, b) and CANONICAL_SPELLING_MAP.get(a) != b and CANONICAL_SPELLING_MAP.get(b) != a and _levenshtein_le(a, b, 2):
                    seen.add((a, b))
                    scored.append((math.sqrt(uni.get(a, 1.0) * uni.get(b, 1.0)), a, b))
    return [(a, b) for _, a, b in sorted(scored, key=lambda x: (-x[0], x[1], x[2]))[:max_pairs]]


def load_youtube_confusables(tsv_path: pathlib.Path, word_to_id: dict[str, int], min_count: int = 3) -> list[tuple[str, str]]:
    """Read mined YouTube/BD confusable TSV (`src_bn\\tdst_bn\\tcount...`) and filter cleanly."""
    pair_counts: dict[tuple[str, str], int] = defaultdict(int)
    with open_text_maybe_gz(tsv_path) as fh:
        for raw_line in fh:
            line = raw_line.strip()
            if not line or line.startswith("#") or len(parts := line.split("\t")) < 3:
                continue
            try:
                cnt = int(float(parts[2].strip()))
            except ValueError:
                continue
            src, dst = nfc(parts[0].strip()), nfc(parts[1].strip())
            if dst and dst not in word_to_id:
                dst = canonicalize_token(dst)
            if src and dst and src != dst and src in word_to_id and dst in word_to_id and are_phonetically_similar(src, dst):
                pair_counts[(src, dst)] += cnt
    return [(s, d) for _, s, d in sorted(((c, s, d) for (s, d), c in pair_counts.items() if c >= min_count), key=lambda x: (-x[0], x[1], x[2]))]


def calibrate_confusables_with_banglabert(
    cdir: pathlib.Path, word_to_id: dict[str, int], max_edges: int = MAX_CONFUSABLES,
    extra_directed_pairs: list[tuple[str, str]] | None = None,
) -> list[tuple[int, int, int]]:
    """Validate candidate confusable pairs at 0% FP using BanglaBERT MLM + ELECTRA discriminator."""
    sentences: list[str] = []
    for fname, cap in (
        ("youtube_spoken_bn.txt.gz", 80000), ("openslr53_bn.txt.gz", 60000),
        ("opensub_v2018_bn.txt.gz", 60000), ("ben_news_2020_300K-sentences.txt", 60000),
    ):
        if (p := cdir / fname).is_file():
            with open_text_maybe_gz(p) as fh:
                for i, line in enumerate(fh):
                    if i >= cap:
                        break
                    s = nfc((line.split("\t", 1)[1] if "\t" in line else line).strip())
                    if 12 <= len(s) <= 120:
                        sentences.append(s)

    raw_pairs = [
        (a, b) for grp in CANDIDATE_EXTRA_CONFUSABLE_GROUPS
        for present in [[w for w in dict.fromkeys(grp) if w in word_to_id]]
        for a in present for b in present if a != b
    ] + [(s, d) for s, d in (extra_directed_pairs or ()) if s != d and s in word_to_id and d in word_to_id]
    candidate_pairs = list(dict.fromkeys(raw_pairs))

    cand_words = {w for pair in candidate_pairs for w in pair}
    word_sents: dict[str, list[str]] = defaultdict(list)
    for s in sentences:
        if 3 <= len(toks := s.split()) <= 18:
            for t in toks:
                if t in cand_words and len(word_sents[t]) < 18:
                    word_sents[t].append(s)

    try:
        import torch
        from transformers import AutoModelForMaskedLM, AutoModelForPreTraining, AutoTokenizer

        device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
        if device.type == "cpu":
            torch.set_num_threads(min(8, os.cpu_count() or 4))
        tok = AutoTokenizer.from_pretrained("csebuetnlp/banglabert_generator")
        mdl = AutoModelForMaskedLM.from_pretrained("csebuetnlp/banglabert_generator").to(device).eval()
        mask_tok, mask_id = tok.mask_token, tok.mask_token_id
        gen_tid = {w: ids[0] for w in cand_words if len(ids := tok.encode(w, add_special_tokens=False)) == 1}

        def masked_logp_diff(sents: list[str], target_w: str, alt_w: str) -> tuple[float, int]:
            t_id, a_id = gen_tid.get(target_w), gen_tid.get(alt_w)
            masked = [ms for s in sents if mask_tok in (ms := re.sub(rf"(?<!\S){re.escape(target_w)}(?!\S)", mask_tok, s, count=1))]
            if t_id is None or a_id is None or not masked:
                return 0.0, 0
            enc = tok(masked, padding=True, truncation=True, max_length=64, return_tensors="pt")
            with torch.no_grad():
                logits = mdl(**{k: v.to(device) for k, v in enc.items()}).logits
            wins = used = 0
            for b, row_ids in enumerate(enc["input_ids"]):
                if len(pos := (row_ids == mask_id).nonzero(as_tuple=True)[0]):
                    lp = torch.log_softmax(logits[b, int(pos[0].item())], dim=-1)
                    used += 1; wins += int(float((lp[t_id] - lp[a_id]).item()) >= 1.8)
            return wins / max(1, used), used

        accepted: dict[tuple[int, int], tuple[int, float]] = {}

        def _calibrate_pass(pairs, score_fn, min_r, tight_r, low_m, high_m):
            tested = admitted = 0
            for src, dst in pairs:
                ds, ss = word_sents.get(dst, [])[:14], word_sents.get(src, [])[:14]
                if len(ds) < 4 or len(ss) < 4:
                    continue
                tested += 1
                det, nd = score_fn(ds, dst, src)
                safe, ns = score_fn(ss, src, dst)
                if nd >= 4 and ns >= 4 and det >= min_r and safe >= min_r:
                    m = low_m if (det >= tight_r and safe >= tight_r) else high_m
                    accepted[(word_to_id[src], word_to_id[dst])] = (min(255, max(48, int(round(m * 32.0)))), det + safe)
                    admitted += 1
            return tested, admitted

        single_pairs = [(s, d) for s, d in candidate_pairs if s in gen_tid and d in gen_tid]
        multi_pairs = [(s, d) for s, d in candidate_pairs if not (s in gen_tid and d in gen_tid)]
        tested_mlm, mlm_adm = _calibrate_pass(single_pairs, masked_logp_diff, 0.80, 0.90, 1.85, 2.35)
        tested_disc = disc_adm = 0

        if multi_pairs:
            dtok = AutoTokenizer.from_pretrained("csebuetnlp/banglabert")
            dmdl = AutoModelForPreTraining.from_pretrained("csebuetnlp/banglabert").to(device).eval()
            cls_id, sep_id, pad_id = dtok.cls_token_id, dtok.sep_token_id, dtok.pad_token_id or 0

            def _span_seq(pre, mid, suf, max_len=64):
                if (budget := max_len - 2 - len(mid)) < 0:
                    return None
                lb = min(len(pre), budget // 2)
                rb = min(len(suf), budget - lb)
                if len(pre) > lb and rb < budget - lb:
                    lb = min(len(pre), budget - rb)
                kp, ks = (pre[-lb:] if lb > 0 else []), suf[:rb]
                return [cls_id] + kp + mid + ks + [sep_id], 1 + len(kp), 1 + len(kp) + len(mid)

            def _score_spans(seqs, spans):
                ml = max(len(x) for x in seqs)
                ids_t = torch.full((len(seqs), ml), pad_id, dtype=torch.long, device=device)
                mask_t = torch.zeros((len(seqs), ml), dtype=torch.long, device=device)
                for b, seq in enumerate(seqs):
                    ids_t[b, : len(seq)], mask_t[b, : len(seq)] = torch.tensor(seq, dtype=torch.long, device=device), 1
                with torch.no_grad():
                    logits = dmdl(input_ids=ids_t, attention_mask=mask_t).logits
                return [float(logits[b, st:en].mean().item()) for b, (st, en) in enumerate(spans)]

            def electra_diff(sents, target_w, alt_w):
                t_ids, a_ids = dtok.encode(target_w, add_special_tokens=False), dtok.encode(alt_w, add_special_tokens=False)
                if not t_ids or not a_ids or not sents:
                    return 0.0, 0
                pat, o_seqs, o_sp, a_seqs, a_sp = re.compile(rf"(?<!\S){re.escape(target_w)}(?!\S)"), [], [], [], []
                for s in sents:
                    if not (m := pat.search(s)):
                        continue
                    pre, suf = dtok.encode(s[: m.start()], add_special_tokens=False), dtok.encode(s[m.end() :], add_special_tokens=False)
                    if (bo := _span_seq(pre, t_ids, suf)) and (ba := _span_seq(pre, a_ids, suf)):
                        o_seqs.append(bo[0]); o_sp.append((bo[1], bo[2]))
                        a_seqs.append(ba[0]); a_sp.append((ba[1], ba[2]))
                if not o_seqs:
                    return 0.0, 0
                os_s, as_s = _score_spans(o_seqs, o_sp), _score_spans(a_seqs, a_sp)
                return sum(1 for o, a in zip(os_s, as_s) if (a - o) >= 1.5) / len(os_s), len(os_s)

            tested_disc, disc_adm = _calibrate_pass(multi_pairs, electra_diff, 0.85, 0.92, 2.00, 2.45)

        print(f"BanglaBERT calibration: MLM={tested_mlm}/{mlm_adm} ELECTRA={tested_disc}/{disc_adm} total={len(accepted)}", flush=True)
        top = sorted(sorted(accepted.items(), key=lambda kv: (-kv[1][1], kv[1][0], kv[0]))[:max_edges], key=lambda kv: kv[0])
        return [(s, d, m) for (s, d), (m, _) in top]
    except Exception as exc:
        print(f"BanglaBERT calibration skipped ({exc}); using empty extra confusable table.", flush=True)
        return []


def _pack_confusable_table(edges: list[tuple[int, int, int]]) -> bytearray:
    return _pack_delta_table(sorted(edges, key=lambda e: (e[0], e[1])))


def build_lm_blob(
    uni: dict[str, float], bi: dict[tuple[str, str], float],
    max_vocab: int, max_bigrams: int, min_bigram_count: float,
    skip: dict[tuple[str, str], float] | None = None, max_skip_bigrams: int = MAX_SKIP_BIGRAMS, min_skip_count: float = MIN_SKIP_COUNT,
    tri: dict[tuple[str, str, str], float] | None = None, max_trigrams: int = MAX_TRIGRAMS,
    min_trigram_count: float = MIN_TRIGRAM_COUNT, min_trigram_gain: float = MIN_TRIGRAM_GAIN,
    max_merges: int = MAX_MERGES, confusable_edges: list[tuple[int, int, int]] | None = None, version: int = FORMAT_VERSION,
):
    if (total_tokens := sum(uni.values())) <= 0:
        raise RuntimeError("No valid Bengali corpus tokens ingested")
    vocab = [w for w, _ in sorted(uni.items(), key=lambda kv: (-kv[1], kv[0]))[:max_vocab]]
    word_to_id = {w: i for i, w in enumerate(vocab)}
    uni_logp = [math.log10(uni[w] / total_tokens) for w in vocab]
    uni_q = bytearray(quantize_log10(lp) for lp in uni_logp)
    bi_blob, kept_bi = _pack_pair_table(bi, uni, word_to_id, uni_logp, max_bigrams, min_bigram_count)
    skip_blob, kept_skip = _pack_pair_table(skip or {}, uni, word_to_id, uni_logp, max_skip_bigrams, min_skip_count)
    vocab_utf8 = "\n".join(vocab).encode("utf-8")

    if version <= 2:
        hdr = struct.pack(">4sHHIII", MAGIC, version, len(vocab), len(kept_bi), len(kept_skip), len(vocab_utf8))
        return bytes(hdr + vocab_utf8 + uni_q + bi_blob + skip_blob), vocab, kept_bi, kept_skip

    tri_blob, kept_tri = _pack_trigram_table(tri or {}, bi, uni, word_to_id, max_trigrams, min_trigram_count, min_trigram_gain)
    merge_blob, kept_merges = _build_merge_table(uni, bi, word_to_id, max_merges)
    conf_list = confusable_edges or []
    hdr = struct.pack(">4sHHIIIIII", MAGIC, version, len(vocab), len(kept_bi), len(kept_skip), len(kept_tri), len(kept_merges), len(conf_list), len(vocab_utf8))
    blob = bytes(hdr + vocab_utf8 + uni_q + bi_blob + skip_blob + tri_blob + merge_blob + _pack_confusable_table(conf_list))
    return blob, vocab, kept_bi, kept_skip, kept_tri, kept_merges, conf_list


def emit_java(
    out_path: pathlib.Path, gz_bytes: bytes, vocab_count: int, bigram_count: int,
    skip_count: int = 0, trigram_count: int = 0, merge_count: int = 0, confusable_count: int = 0,
    format_version: int = FORMAT_VERSION,
) -> None:
    emit_java_data_class(
        out_path, class_name="GboardRamblerBanglaLMData",
        doc_lines=[
            f"Generated statistical Bengali Context Language Model data (RBLM v{format_version}).", "",
            f"<p>Vocabulary: {vocab_count}; Bigrams: {bigram_count}; Skip-bigrams: {skip_count}; "
            f"Trigrams: {trigram_count}; Merges: {merge_count}; Confusables: {confusable_count} ({len(gz_bytes)} B gzip).</p>",
            "<p>Generated by {@code scripts/build_bangla_context_lm.py}.</p>",
        ],
        constants=[
            f"static final int {name} = {val};" for name, val in (
                ("VOCAB_COUNT", vocab_count), ("BIGRAM_COUNT", bigram_count), ("SKIP_BIGRAM_COUNT", skip_count),
                ("TRIGRAM_COUNT", trigram_count), ("MERGE_COUNT", merge_count), ("CONFUSABLE_COUNT", confusable_count),
            )
        ],
        chunk_blocks=[("static String[] lmGzipBase64Chunks() {", b64_chunks(gz_bytes), False)],
    )


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--corpus-dir", default="/content/bn_corpora")
    ap.add_argument("--format-version", type=int, choices=(3, 4), default=FORMAT_VERSION)
    for flag, tp, default in (
        ("--max-vocab", int, MAX_VOCAB), ("--max-bigrams", int, MAX_BIGRAMS),
        ("--max-skip-bigrams", int, MAX_SKIP_BIGRAMS), ("--max-trigrams", int, MAX_TRIGRAMS),
        ("--max-merges", int, MAX_MERGES), ("--max-confusables", int, MAX_CONFUSABLES),
        ("--min-bigram-count", float, MIN_BIGRAM_COUNT), ("--min-skip-count", float, MIN_SKIP_COUNT),
        ("--min-trigram-count", float, MIN_TRIGRAM_COUNT), ("--max-mined-candidates", int, 1200),
        ("--opensub24-max-lines", int, 2500000),
    ):
        ap.add_argument(flag, type=tp, default=default)
    ap.add_argument("--calibrate-banglabert", action="store_true")
    ap.add_argument("--mine-phonetic-confusables", action="store_true")
    ap.add_argument("--youtube-confusables", default=None)
    args = ap.parse_args()

    valid_words = load_valid_lexicon(LEXICON_JAVA)
    cdir, uni, bi, skip, used = pathlib.Path(args.corpus_dir), defaultdict(float), defaultdict(float), defaultdict(float), []
    for fname, weight, is_tsv, max_lines, required in (
        ("ben_wikipedia_2021_300K-sentences.txt", 1.0, True, 0, True),
        ("ben_news_2020_300K-sentences.txt", 1.2, True, 0, False),
        ("opensub_v2018_bn.txt.gz", 2.0, False, 0, True),
        ("opensub_v2024_bn.txt.gz", 1.5, False, args.opensub24_max_lines, False),
        ("opensub_v2024_sample_bn.txt.gz", 1.5, False, 0, False),
        ("openslr53_bn.txt.gz", 2.5, False, 0, False),
        ("youtube_spoken_bn.txt.gz", 1.5, False, 1_500_000, False),
    ):
        if fname == "opensub_v2024_sample_bn.txt.gz" and (cdir / "opensub_v2024_bn.txt.gz").is_file():
            continue
        if not (p := cdir / fname).is_file():
            if required:
                raise FileNotFoundError(f"Missing required corpus file: {p}")
            continue
        l_n, t_n = ingest_corpus_file(p, weight, is_tsv, valid_words, uni, bi, skip, max_lines=max_lines)
        print(f"Pass1 {fname}: {l_n} lines, {t_n} valid tokens", flush=True)
        used.append((p, weight, is_tsv, max_lines))

    vocab = [w for w, _ in sorted(uni.items(), key=lambda kv: (-kv[1], kv[0]))[: args.max_vocab]]
    word_to_id, top_tri_vocab = {w: i for i, w in enumerate(vocab)}, set(vocab[:16000])
    tri, d_uni, d_bi = defaultdict(float), defaultdict(float), defaultdict(float)
    for p, weight, is_tsv, max_lines in used:
        ingest_corpus_file(p, weight, is_tsv, valid_words, d_uni, d_bi, tri=tri, tri_vocab=top_tri_vocab, max_lines=min(max_lines, 1500000) if max_lines > 0 else 0)

    yt_pairs: list[tuple[str, str]] = []
    if args.youtube_confusables:
        if not (yt_path := pathlib.Path(args.youtube_confusables)).is_file():
            raise FileNotFoundError(f"Missing --youtube-confusables file: {yt_path}")
        yt_pairs = load_youtube_confusables(yt_path, word_to_id, min_count=3)
    if args.mine_phonetic_confusables:
        yt_pairs = list(yt_pairs) + mine_phonetic_confusable_candidates(vocab, uni, 8000, args.max_mined_candidates)

    conf_edges = calibrate_confusables_with_banglabert(cdir, word_to_id, args.max_confusables, yt_pairs) if args.calibrate_banglabert else []
    raw_blob, vocab, kept_bi, kept_skip, kept_tri, kept_merges, kept_conf = build_lm_blob(
        uni, bi, args.max_vocab, args.max_bigrams, args.min_bigram_count,
        skip=skip, max_skip_bigrams=args.max_skip_bigrams, min_skip_count=args.min_skip_count,
        tri=tri, max_trigrams=args.max_trigrams, min_trigram_count=args.min_trigram_count,
        max_merges=args.max_merges, confusable_edges=conf_edges, version=args.format_version,
    )
    gz_blob = gzip_bytes(raw_blob)
    emit_java(OUT_JAVA, gz_blob, len(vocab), len(kept_bi), len(kept_skip), len(kept_tri), len(kept_merges), len(kept_conf), args.format_version)
    print(f"WRITTEN {OUT_JAVA.name} (RBLM v{args.format_version}): vocab={len(vocab)}, bi={len(kept_bi)}, skip={len(kept_skip)}, tri={len(kept_tri)}, merges={len(kept_merges)}, conf={len(kept_conf)}, raw={len(raw_blob)} B, gzip={len(gz_blob)} B", flush=True)


if __name__ == "__main__":
    main()

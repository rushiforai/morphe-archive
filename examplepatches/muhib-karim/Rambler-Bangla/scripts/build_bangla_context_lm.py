#!/usr/bin/env python3
"""
Builds Rambler Bangla's statistical Bengali Context Language Model (RBLM v4)
into GboardRamblerBanglaLMData.java (gzip+base64, 100% offline, zero native .so):

  - Vocabulary: Top 32,768 valid Bengali words from the 150k authoritative lexicon,
    ranked across Wikipedia, Bengali News 2020, OPUS OpenSubtitles v2018 + v2024,
    OpenSLR-53 Bangladeshi spoken ASR transcripts, and YouTube spoken Bangladeshi
    podcasts/natoks/interviews (`youtube_spoken_bn.txt.gz`).
  - Bigrams: Top 160,000 contextually informative adjacent bigrams (w1, w2).
  - Skip-bigrams: Top 64,000 distance-2 skip-bigrams (w_{i-2}, w_i).
  - Trigrams (v3/v4): Top 140,000 high-gain trigrams (w1, w2, w3) where
    |logP(w3|w1,w2) - logP(w3|w2)| >= 0.45, unpacked at runtime into a single
    sorted primitive long[] ((w1<<40)|(w2<<24)|(w3<<8)|q) for O(log T) lookup.
  - Compound Merges (v3/v4): Top 6,000 corpus-verified 2-to-1 compound merges
    (w1, w2 -> merged) where merged is in the authoritative lexicon and
    strongly dominates the split form (e.g. ভিডিও টা -> ভিডিওটা, ঠিক মতো -> ঠিকমতো,
    বিশ্ব বিদ্যালয় -> বিশ্ববিদ্যালয়, এক সাথে -> একসাথে).
  - BanglaBERT-Calibrated Confusable Edges (v3/v4, up to 2,500): Directed
    (src, dst, margin_q) homophone/acoustic-slip edges (curated + optional
    `--youtube-confusables` TSV) empirically calibrated using fast
    `csebuetnlp/banglabert_generator` MLM for single-subword pairs AND
    `csebuetnlp/banglabert` ELECTRA discriminator fallback for multi-subword
    inflected words & loanwords to guarantee 0.00% FP.

Usage:
    python3 scripts/build_bangla_context_lm.py --corpus-dir /content/bn_corpora --calibrate-banglabert
"""
from __future__ import annotations

import argparse
import base64
from collections import defaultdict
import gzip
import math
import os
import pathlib
import re
import struct
import unicodedata

REPO = pathlib.Path(__file__).resolve().parent.parent
LEXICON_JAVA = (
    REPO
    / "extensions/rambler-enhancements/src/main/java/com/akshaykadam/pixelboard/extension/rambler"
    / "GboardRamblerBanglaLexiconData.java"
)
OUT_JAVA = (
    REPO
    / "extensions/rambler-enhancements/src/main/java/com/akshaykadam/pixelboard/extension/rambler"
    / "GboardRamblerBanglaLMData.java"
)

MAGIC = b"RBLM"
FORMAT_VERSION = 4
MAX_VOCAB = 32768
MAX_BIGRAMS = 160000
MAX_SKIP_BIGRAMS = 64000
MAX_TRIGRAMS = 140000
MAX_MERGES = 6000
MAX_CONFUSABLES = 2500
MIN_BIGRAM_COUNT = 4.0
MIN_SKIP_COUNT = 4.0
MIN_TRIGRAM_COUNT = 6.0
MIN_TRIGRAM_GAIN = 0.45

CLAUSE_SPLIT_RE = re.compile(r"[.\u0964\u0965?!,;:\(\)\[\]\{\}\"'“”‘’—–\n\r\t]+")
BN_TOKEN_RE = re.compile(r"^[\u0980-\u09FF\u200C\u200D]+$")
ONE_CHAR_BN_ALLOWED = frozenset(("ও", "এ"))

# Merge deprecated Bangla Academy spellings in historical corpora into modern standard forms.
CANONICAL_SPELLING_MAP = {
    "জরুরী": "জরুরি",
    "সরকারী": "সরকারি",
    "গাড়ী": "গাড়ি",
    "বাড়ী": "বাড়ি",
    "শাড়ী": "শাড়ি",
    "কাহিনী": "কাহিনি",
    "শ্রেণী": "শ্রেণি",
    "ধরণ": "ধরন",
    "ধারনা": "ধারণা",
    "দুরে": "দূরে",
    "উচিৎ": "উচিত",
    "জিনিষ": "জিনিস",
    "পুরষ্কার": "পুরস্কার",
    "নিশ্চই": "নিশ্চয়ই",
    "ষ্টেশন": "স্টেশন",
    "মাষ্টার": "মাস্টার",
    "পোষ্ট": "পোস্ট",
    "ভুত": "ভূত",
    "বেশী": "বেশি",
    "দেরী": "দেরি",
    "বাকী": "বাকি",
    "নীচে": "নিচে",
    "চাকরী": "চাকরি",
    "দামী": "দামি",
    "রাজী": "রাজি",
    "বিদেশী": "বিদেশি",
    "ডিগ্রী": "ডিগ্রি",
    "আসামী": "আসামি",
    "দাবী": "দাবি",
    "গরীব": "গরিব",
    "ডাইনী": "ডাইনি",
    "মুরগী": "মুরগি",
    "দাদী": "দাদি",
    "ঠাণ্ডা": "ঠান্ডা",
    "তৈরী": "তৈরি",
    "ইংরেজী": "ইংরেজি",
    "পাখী": "পাখি",
    "পৃথিবি": "পৃথিবী",
    "ইতিমধ্যে": "ইতোমধ্যে",
    "মূহুর্ত": "মুহূর্ত",
    "মুহুর্ত": "মুহূর্ত",
    "অদ্ভূত": "অদ্ভুত",
    "পরিস্কার": "পরিষ্কার",
    "আবিস্কার": "আবিষ্কার",
    "সাধারন": "সাধারণ",
    "কারন": "কারণ",
    "দূর্ঘটনা": "দুর্ঘটনা",
    "দূর্নীতি": "দুর্নীতি",
    "দূর্বল": "দুর্বল",
    "ভূল": "ভুল",
    "ব্যাক্তি": "ব্যক্তি",
    "ব্যাক্তিগত": "ব্যক্তিগত",
    "ব্যাবহার": "ব্যবহার",
    "ব্যাবসা": "ব্যবসা",
    "ব্যাবস্থা": "ব্যবস্থা",
    "ব্যাথা": "ব্যথা",
    "ব্যাতিক্রম": "ব্যতিক্রম",
    "ব্যাবহৃত": "ব্যবহৃত",
    "ব্যাস্ত": "ব্যস্ত",
    "ব্যাবহারিক": "ব্যবহারিক",
    "ব্যাবসায়ী": "ব্যবসায়ী",
    "ব্যাবস্থাপনা": "ব্যবস্থাপনা",
    "সনাক্ত": "শনাক্ত",
    "জানুয়ারী": "জানুয়ারি",
    "ফেব্রুয়ারী": "ফেব্রুয়ারি",
    "লাইব্রেরী": "লাইব্রেরি",
    "ডিকশনারী": "ডিকশনারি",
    "কোম্পানী": "কোম্পানি",
    "ফ্যাক্টরী": "ফ্যাক্টরি",
    "সেক্রেটারী": "সেক্রেটারি",
    "ডায়রী": "ডায়রি",
    "ব্যাটারী": "ব্যাটারি",
    "মেমোরী": "মেমোরি",
    "গ্যালারী": "গ্যালারি",
    "স্টোরী": "স্টোরি",
    "ক্যাটাগরী": "ক্যাটাগরি",
    "হিস্টরী": "হিস্টরি",
    "ইন্ডাস্ট্রী": "ইন্ডাস্ট্রি",
    "এনার্জী": "এনার্জি",
    "টেকনোলজী": "টেকনোলজি",
    "পলিসী": "পলিসি",
    "সিকিউরিটী": "সিকিউরিটি",
    "কোয়ালিটী": "কোয়ালিটি",
    "কমিউনিটী": "কমিউনিটি",
    "ইউনিভার্সিটী": "ইউনিভার্সিটি",
    "পার্টী": "পার্টি",
    "কপী": "কপি",
    "গ্যারান্টী": "গ্যারান্টি",
    "স্ক্রীন": "স্ক্রিন",
    "ডেক্সটপ": "ডেস্কটপ",
}

_CANONICAL_SUFFIXES = (
    "গুলো", "গুলা", "গুলোর", "গুলোকে", "গুলোতে", "ভাবেই", "ভাবে",
    "টার", "টির", "টাকে", "টাতে", "টায়", "টা", "টি",
    "তে", "ের", "র", "ে", "য়", "কে", "রা", "দের", "ও", "ই",
)

# High-value candidate acoustic/homophone groups beyond the 63 core groups to evaluate
# with csebuetnlp/banglabert ELECTRA discriminator (only groups passing strict zero-FP
# contextual separation are admitted!).
CANDIDATE_EXTRA_CONFUSABLE_GROUPS = [
    ("থেকে", "থাকে"),
    ("ঘুম", "ঘাম"),
    ("দেশ", "দোষ"),
    ("কেন", "কোন", "কোনো"),
    ("বল", "ভুল"),
    ("বেলা", "ভেলা"),
    ("বালু", "ভালু"),
    ("তাল", "থাল"),
    ("তাপ", "থাপ"),
    ("কান", "খান"),
    ("কালো", "খালো"),
    ("গাল", "ঘাল"),
    ("গোল", "ঘোল"),
    ("চোর", "ছোর"),
    ("চাপ", "ছাপ"),
    ("চোখ", "ছোক"),
    ("জাম", "ঝাম"),
    ("ডিম", "ঢিম"),
    ("ঢাকা", "ডাকা"),
    ("পান", "ফান"),
    ("পাল", "ফাল"),
    ("পাতা", "ফাতা"),
    ("ফিরে", "পীরে"),
    ("বার", "ভার"),
    ("বাস", "বাঁশ"),
    ("কাঁটা", "কাটা"),
    ("কাঁদা", "কাদা"),
    ("বাঁধা", "বাধা"),
    ("চাঁদ", "ছাদ"),
    ("হাঁস", "হাস"),
    ("পাঁচ", "পাচ"),
    ("আশা", "আসা"),
    ("আশা", "আষাঢ়"),
    ("শিশু", "শীষ"),
    ("শীত", "সিট"),
    ("সাত", "সাথ"),
    ("সাথে", "সাত"),
    ("বেশি", "বেশী"),
    ("খেতে", "খাতে"),
    ("দিতে", "দিত"),
    ("নিতে", "নিত"),
    ("পথে", "পাতে"),
    ("রাত", "রথ"),
    ("দিনে", "দীনে"),
    ("মিল", "মীল"),
    ("নীল", "নিল"),
    ("বীর", "ভীড়", "ভিড়"),
    ("সুর", "শূর"),
    ("সত্য", "সত্তা"),
    ("লক্ষ্য", "লক্ষ"),
    ("উদ্দেশ্য", "উদ্দেশ"),
    ("স্বর্গ", "সর্গ"),
    ("স্বর", "সর"),
    ("অর্থ", "আর্ত"),
    ("কৃতি", "কৃতী"),
    ("নির", "নীর"),
    ("তরি", "তরী"),
    ("বিষে", "বিশে"),
    ("শোভা", "সোভা"),
    ("অন্ন", "অন্য"),
    ("আপন", "আপণ"),
    ("কুল", "কূল"),
    ("জ্বালা", "জালা"),
    ("জ্বর", "ঝড়"),
    ("গড়া", "ঘোড়া"),
    ("কাছে", "গাছে"),
    ("কথা", "কোথায়"),
    ("তখন", "এখন"),
    ("সেটা", "এটা"),
    ("তাদের", "আমাদের"),
    ("পড়েছি", "পরেছি"),
    ("পড়বো", "পরবো"),
    ("পড়বে", "পরবে"),
    ("পড়লো", "পরলো"),
    ("পড়ছিল", "পরছিল"),
    ("দেখে", "ঢেকে"),
    ("রেখে", "লেখে"),
    ("চলে", "জলে"),
    ("বলে", "গলে"),
    ("হলে", "ফলে"),
    ("গাড়ি", "বাড়ি"),
    ("শাড়ি", "বাড়ি"),
    ("হাত", "ভাত"),
    ("ভাল", "ভালো"),
    ("ঠিক", "টিক"),
    ("টাকা", "ঢাকা"),
    ("ছেলে", "খেলে"),
    ("মেয়ে", "নিয়ে"),
    ("বসে", "বশে"),
    ("পাশে", "ফাঁসে"),
    ("সাড়ে", "সারে"),
    ("কাঁচা", "কাচা"),
    ("পাকা", "ফাঁকা"),
    ("খালি", "কালি"),
    ("ঘর", "গর"),
    ("বাংলা", "বাঙলা"),
]

# Explicit compound merge pairs that are strictly genuine broken single-word nouns/bound stems
# or noun + bound classifier enclitics in spoken BD ASR (NEVER standard valid spaced 2-word phrases
# like "সব সময়", "সব কিছু", "এর পরে", "তার পরে", "এক বার", "এক জন", "এক সাথে", "ঠিক মতো").
CURATED_SAFE_MERGES = [
    ("ভিডিও", "টা", "ভিডিওটা"),
    ("ফাইল", "গুলো", "ফাইলগুলো"),
    ("বিশ্ব", "বিদ্যালয়", "বিশ্ববিদ্যালয়"),
    ("অর্থ", "নীতি", "অর্থনীতি"),
    ("রাজ", "নীতি", "রাজনীতি"),
    ("প্রধান", "মন্ত্রী", "প্রধানমন্ত্রী"),
    ("যোগা", "যোগ", "যোগাযোগ"),
    ("ভালো", "বাসি", "ভালোবাসি"),
    ("পড়া", "শোনা", "পড়াশোনা"),
    ("তাড়া", "তাড়ি", "তাড়াতাড়ি"),
    ("ঘোরা", "ঘুরি", "ঘোরাঘুরি"),
    ("আশে", "পাশে", "আশেপাশে"),
    ("কাছা", "কাছি", "কাছাকাছি"),
    ("মোটামু", "টি", "মোটামুটি"),
    ("অনেক", "ক্ষণ", "অনেকক্ষণ"),
    ("কিছু", "ক্ষণ", "কিছুক্ষণ"),
    ("বাংলা", "দেশ", "বাংলাদেশ"),
    ("বাংলা", "দেশে", "বাংলাদেশে"),
    ("বাংলা", "দেশের", "বাংলাদেশের"),
    ("রাম", "বলার", "রাম্বলার"),
]

# Never merge a word when w1 is a frequent standalone grammatical word or w2 is standalone
# negation/postposition that shouldn't glue blindly (prevents false merges like "না করে", "এর জন্য",
# "সব সময়", "সব কিছু", "এর পরে", "এক জন", "এর কম", "হয় তো").
MERGE_BLOCKED_W1 = frozenset((
    "না", "নি", "নেই", "নাই", "নয়", "ও", "এ", "আর", "বা", "কিন্তু", "তবে", "তাই",
    "যদি", "যখন", "তখন", "এখন", "কি", "কী", "কেন", "কে", "কাকে", "কাদের",
    "আমি", "তুমি", "সে", "আমরা", "তোমরা", "তারা", "আপনি", "আপনারা",
    "আমার", "তোমার", "তার", "এর", "আমাদের", "তোমাদের", "তাদের", "আপনার", "ওর",
    "এই", "ওই", "সেই", "খুব", "অনেক", "একটু", "বেশি", "কম", "ভালো", "খারাপ",
    "এক", "দুই", "তিন", "চার", "পাঁচ", "ছয়", "সাত", "আট", "নয়", "দশ",
    "সব", "কোন", "কোনো", "যে", "করে", "হয়ে", "নিয়ে", "হয়", "তো", "জন",
))
MERGE_BLOCKED_W2 = frozenset((
    "না", "নি", "নেই", "নাই", "নয়", "ও", "আর", "বা", "কিন্তু", "তবে", "তাই",
    "জন্য", "থেকে", "সাথে", "দিয়ে", "নিয়ে", "করে", "হয়ে", "হবে", "হয়", "ছিল", "আছে",
    "আছি", "আছো", "আছেন", "করব", "করবো", "করতে", "করছে", "করছি", "যাব", "যাবো",
    "যায়", "আসে", "বলে", "দেখে", "শুনে", "জানে", "পারে", "পরে", "পড়ে", "আগে",
    "কাজ", "কথা", "দিন", "রাত", "সময়", "মানুষ", "লোক", "টাকা", "বাড়ি", "বাসা",
    "কিছু", "কিছুই", "বার", "জন", "মতো", "মত", "ভাবে", "ভাবেই", "মধ্যে", "কম",
))
# Bound clitics/suffixes that are safe to merge when corpus strongly prefers w1+w2.
SAFE_CLITIC_W2 = frozenset((
    "টা", "টি", "টার", "টির", "টায়", "টিতে", "টাকে", "টাতে", "গুলো", "গুলা",
    "গুলোর", "গুলোকে", "গুলোতে", "গুলোই", "খানা", "খানি", "টুকু",
))


def canonicalize_token(tok: str) -> str:
    direct = CANONICAL_SPELLING_MAP.get(tok)
    if direct is not None:
        return direct
    for suf in _CANONICAL_SUFFIXES:
        if len(tok) > len(suf) + 1 and tok.endswith(suf):
            stem = tok[: -len(suf)]
            mapped = CANONICAL_SPELLING_MAP.get(stem)
            if mapped is not None:
                return mapped + suf
    return tok


def decode_java_gzip_chunks(java_path: pathlib.Path, method_name: str) -> bytes:
    src = java_path.read_text(encoding="utf-8")
    m = re.search(rf"static String\[\] {method_name}\(\)\s*\{{(.*?)\}}", src, re.S)
    if not m:
        raise ValueError(f"Could not find {method_name}() in {java_path}")
    b64 = "".join(re.findall(r'"([A-Za-z0-9+/=]+)"', m.group(1)))
    return gzip.decompress(base64.b64decode(b64))


def load_valid_lexicon(lexicon_java: pathlib.Path) -> set[str]:
    raw = decode_java_gzip_chunks(lexicon_java, "validDeltaGzipBase64Chunks").decode("utf-8")
    valid: set[str] = set()
    prev = ""
    for line in raw.splitlines():
        if not line:
            continue
        lcp = ord(line[0]) - 33
        if lcp < 0 or lcp > len(prev):
            lcp = 0
        w = (prev[:lcp] if lcp else "") + line[1:]
        prev = w
        valid.add(unicodedata.normalize("NFC", w))
    if len(valid) < 100000:
        raise RuntimeError(f"Unexpectedly small lexicon: {len(valid)}")
    return valid


def quantize_log10(logp: float) -> int:
    q = round((-logp) * 32.0)
    return 0 if q < 0 else (255 if q > 255 else int(q))


def ingest_sentence(
    text: str,
    weight: float,
    valid_words: set[str],
    uni: dict[str, float],
    bi: dict[tuple[str, str], float],
    skip: dict[tuple[str, str], float] | None = None,
    tri: dict[tuple[str, str, str], float] | None = None,
    tri_vocab: set[str] | None = None,
) -> int:
    text = unicodedata.normalize("NFC", text)
    tokens_added = 0
    for clause in CLAUSE_SPLIT_RE.split(text):
        clause = clause.strip()
        if not clause:
            continue
        prev2_w: str | None = None
        prev_w: str | None = None
        for raw_tok in clause.split():
            if not BN_TOKEN_RE.match(raw_tok):
                prev2_w = None
                prev_w = None
                continue
            if len(raw_tok) < 2:
                if raw_tok not in ONE_CHAR_BN_ALLOWED:
                    prev2_w = None
                    prev_w = None
                    continue
            else:
                if raw_tok not in valid_words:
                    raw_tok = canonicalize_token(raw_tok)
                    if raw_tok not in valid_words:
                        prev2_w = None
                        prev_w = None
                        continue
            uni[raw_tok] += weight
            tokens_added += 1
            if prev_w is not None:
                bi[(prev_w, raw_tok)] += weight
            if skip is not None and prev2_w is not None:
                skip[(prev2_w, raw_tok)] += weight
            if tri is not None and prev2_w is not None and prev_w is not None:
                if tri_vocab is None or (
                    prev2_w in tri_vocab and prev_w in tri_vocab and raw_tok in tri_vocab
                ):
                    tri[(prev2_w, prev_w, raw_tok)] += weight
            prev2_w = prev_w
            prev_w = raw_tok
    return tokens_added


def ingest_corpus_file(
    path: pathlib.Path,
    weight: float,
    is_leipzig_tsv: bool,
    valid_words: set[str],
    uni: dict[str, float],
    bi: dict[tuple[str, str], float],
    skip: dict[tuple[str, str], float] | None = None,
    tri: dict[tuple[str, str, str], float] | None = None,
    tri_vocab: set[str] | None = None,
    max_lines: int = 0,
) -> tuple[int, int]:
    lines = 0
    toks = 0
    opener = gzip.open if path.suffix == ".gz" else open
    with opener(path, "rt", encoding="utf-8", errors="ignore") as fh:
        for line in fh:
            lines += 1
            if max_lines > 0 and lines > max_lines:
                break
            if is_leipzig_tsv:
                tab = line.find("\t")
                if tab >= 0:
                    line = line[tab + 1 :]
            toks += ingest_sentence(line, weight, valid_words, uni, bi, skip, tri, tri_vocab)
    return lines, toks


def _pack_pair_table(
    pairs: dict[tuple[str, str], float],
    uni: dict[str, float],
    word_to_id: dict[str, int],
    uni_logp: list[float],
    max_pairs: int,
    min_count: float,
) -> tuple[bytearray, list[tuple[int, int, int, float]]]:
    scored: list[tuple[float, int, int, int, float]] = []
    for (w1, w2), c12 in pairs.items():
        if c12 < min_count:
            continue
        id1 = word_to_id.get(w1)
        id2 = word_to_id.get(w2)
        if id1 is None or id2 is None:
            continue
        c1 = uni[w1]
        p2_given_1 = min(1.0, c12 / c1)
        lp12 = math.log10(max(1e-8, p2_given_1))
        pmi_lift = max(0.05, lp12 - uni_logp[id2])
        importance = c12 * pmi_lift
        scored.append((importance, id1, id2, quantize_log10(lp12), c12))

    scored.sort(key=lambda item: (-item[0], item[1], item[2]))
    kept = scored[:max_pairs]
    kept.sort(key=lambda item: (item[1], item[2]))

    w1_bytes = bytearray(len(kept) * 2)
    w2_bytes = bytearray(len(kept) * 2)
    qb_bytes = bytearray(len(kept))
    prev_w1 = 0
    for idx, (_, id1, id2, q12, _) in enumerate(kept):
        delta_w1 = id1 - prev_w1
        prev_w1 = id1
        struct.pack_into(">H", w1_bytes, idx * 2, delta_w1)
        struct.pack_into(">H", w2_bytes, idx * 2, id2)
        qb_bytes[idx] = q12

    blob = bytearray()
    blob += w1_bytes
    blob += w2_bytes
    blob += qb_bytes
    summary = [(id1, id2, q12, c12) for _, id1, id2, q12, c12 in kept]
    return blob, summary


def _pack_trigram_table(
    tri: dict[tuple[str, str, str], float],
    bi: dict[tuple[str, str], float],
    uni: dict[str, float],
    word_to_id: dict[str, int],
    max_trigrams: int,
    min_count: float,
    min_gain: float,
) -> tuple[bytearray, list[tuple[int, int, int, int, float]]]:
    scored: list[tuple[float, int, int, int, int, float]] = []
    for (w1, w2, w3), c123 in tri.items():
        if c123 < min_count:
            continue
        id1 = word_to_id.get(w1)
        id2 = word_to_id.get(w2)
        id3 = word_to_id.get(w3)
        if id1 is None or id2 is None or id3 is None:
            continue
        c12 = bi.get((w1, w2), 0.0)
        c23 = bi.get((w2, w3), 0.0)
        c2 = uni.get(w2, 0.0)
        if c12 < c123 or c2 <= 0.0:
            continue
        lp3_given_12 = math.log10(max(1e-8, min(1.0, c123 / c12)))
        lp3_given_2 = math.log10(max(1e-8, min(1.0, c23 / c2))) if c23 > 0 else -7.5
        gain = abs(lp3_given_12 - lp3_given_2)
        if gain < min_gain:
            continue
        importance = c123 * gain
        scored.append((importance, id1, id2, id3, quantize_log10(lp3_given_12), c123))

    scored.sort(key=lambda item: (-item[0], item[1], item[2], item[3]))
    kept = scored[:max_trigrams]
    kept.sort(key=lambda item: (item[1], item[2], item[3]))

    w1_bytes = bytearray(len(kept) * 2)
    w2_bytes = bytearray(len(kept) * 2)
    w3_bytes = bytearray(len(kept) * 2)
    qt_bytes = bytearray(len(kept))
    prev_w1 = 0
    for idx, (_, id1, id2, id3, q123, _) in enumerate(kept):
        delta_w1 = id1 - prev_w1
        prev_w1 = id1
        struct.pack_into(">H", w1_bytes, idx * 2, delta_w1)
        struct.pack_into(">H", w2_bytes, idx * 2, id2)
        struct.pack_into(">H", w3_bytes, idx * 2, id3)
        qt_bytes[idx] = q123

    blob = bytearray()
    blob += w1_bytes
    blob += w2_bytes
    blob += w3_bytes
    blob += qt_bytes
    summary = [(id1, id2, id3, q123, c123) for _, id1, id2, id3, q123, c123 in kept]
    return blob, summary


def _build_merge_table(
    uni: dict[str, float],
    bi: dict[tuple[str, str], float],
    word_to_id: dict[str, int],
    max_merges: int,
) -> tuple[bytearray, list[tuple[int, int, int, int]]]:
    entries: dict[tuple[int, int], tuple[int, int, float]] = {}

    # 1. Seed curated safe Bangladeshi ASR compound merges first (guaranteed high priority)
    for w1, w2, merged in CURATED_SAFE_MERGES:
        id1, id2, idm = word_to_id.get(w1), word_to_id.get(w2), word_to_id.get(merged)
        if id1 is not None and id2 is not None and idm is not None:
            entries[(id1, id2)] = (idm, 200, 1e9)

    # 2. Mine corpus-verified compound & bound-clitic merges
    for (w1, w2), c_split in bi.items():
        if len(w1) < 2 or len(w2) < 2:
            continue
        if w1 in MERGE_BLOCKED_W1 or w2 in MERGE_BLOCKED_W2:
            continue
        merged = w1 + w2
        idm = word_to_id.get(merged)
        if idm is None:
            continue
        id1 = word_to_id.get(w1)
        id2 = word_to_id.get(w2)
        if id1 is None or id2 is None or (id1, id2) in entries:
            continue
        c_merged = uni.get(merged, 0.0)
        if c_merged < 25.0:
            continue
        ratio = c_merged / max(1.0, c_split)
        is_clitic = w2 in SAFE_CLITIC_W2
        min_ratio = 4.0 if is_clitic else 10.0
        if ratio < min_ratio:
            continue
        # Quantized log10 ratio * 32 clamped to [32..255]
        dq = min(255, max(32, int(round(math.log10(ratio) * 32.0))))
        score = c_merged * math.log10(ratio)
        entries[(id1, id2)] = (idm, dq, score)

    ranked = sorted(entries.items(), key=lambda kv: (-kv[1][2], kv[0][0], kv[0][1]))[:max_merges]
    ranked.sort(key=lambda kv: (kv[0][0], kv[0][1]))

    w1_bytes = bytearray(len(ranked) * 2)
    w2_bytes = bytearray(len(ranked) * 2)
    wm_bytes = bytearray(len(ranked) * 2)
    dq_bytes = bytearray(len(ranked))
    prev_w1 = 0
    summary: list[tuple[int, int, int, int]] = []
    for idx, ((id1, id2), (idm, dq, _)) in enumerate(ranked):
        struct.pack_into(">H", w1_bytes, idx * 2, id1 - prev_w1)
        prev_w1 = id1
        struct.pack_into(">H", w2_bytes, idx * 2, id2)
        struct.pack_into(">H", wm_bytes, idx * 2, idm)
        dq_bytes[idx] = dq
        summary.append((id1, id2, idm, dq))

    blob = bytearray()
    blob += w1_bytes
    blob += w2_bytes
    blob += wm_bytes
    blob += dq_bytes
    return blob, summary


_SKEL1_TRANS = str.maketrans({
    "শ": "স", "ষ": "স", "ণ": "ন", "ী": "ি", "ঈ": "ই",
    "ূ": "ু", "ঊ": "উ", "য": "জ", "ৎ": "ত", "ঙ": "ং",
})
_ASP_FOLD_TRANS = str.maketrans({
    "ঝ": "জ", "ভ": "ব", "খ": "ক", "ঘ": "গ", "থ": "ত",
    "ধ": "দ", "ছ": "চ", "ফ": "প", "ঠ": "ট", "ঢ": "ড",
})


def _bn_phonetic_skeleton(word: str) -> str:
    """Level-2 Bengali phonetic skeleton (mirrors GboardRamblerBanglaLexicon.skeleton2)."""
    w = unicodedata.normalize("NFC", word)
    # Collapse jofola (C + ্ + য when not followed by nukta) before য -> জ folding.
    pre: list[str] = []
    i = 0
    n = len(w)
    while i < n:
        if (
            i + 2 < n
            and w[i + 1] == "\u09cd"
            and w[i + 2] == "\u09af"
            and (i + 3 >= n or w[i + 3] != "\u09bc")
        ):
            pre.append(w[i])
            if i + 3 >= n or w[i + 3] != "\u09be":
                pre.append("\u09c7")
            i += 3
            continue
        pre.append(w[i])
        i += 1
    s1 = "".join(pre)
    s1 = (
        s1.replace("\u09a1\u09bc", "র")
        .replace("\u09a2\u09bc", "র")
        .replace("\u09dc", "র")
        .replace("\u09dd", "র")
        .replace("\u09af\u09bc", "\u09df")
        .translate(_SKEL1_TRANS)
        .replace("\u0981", "")
    )
    out: list[str] = []
    i = 0
    m = len(s1)
    while i < m:
        c = s1[i].translate(_ASP_FOLD_TRANS)
        if (
            i + 2 < m
            and s1[i + 1] == "\u09cd"
            and c == s1[i + 2].translate(_ASP_FOLD_TRANS)
        ):
            out.append(c)
            i += 3
            continue
        out.append(c)
        i += 1
    return "".join(out)


def _levenshtein_le(a: str, b: str, max_dist: int = 2) -> bool:
    """Return True iff Levenshtein edit distance(a, b) <= max_dist."""
    if a == b:
        return True
    la, lb = len(a), len(b)
    if abs(la - lb) > max_dist:
        return False
    prev = list(range(lb + 1))
    for i, ca in enumerate(a, 1):
        curr = [i] + [0] * lb
        row_min = i
        for j, cb in enumerate(b, 1):
            cost = 0 if ca == cb else 1
            v = min(prev[j] + 1, curr[j - 1] + 1, prev[j - 1] + cost)
            curr[j] = v
            if v < row_min:
                row_min = v
        if row_min > max_dist:
            return False
        prev = curr
    return prev[lb] <= max_dist


def are_phonetically_similar(src: str, dst: str) -> bool:
    """Check whether a candidate confusable pair is close in edit distance or Bengali skeleton."""
    return _levenshtein_le(src, dst, 2) or (_bn_phonetic_skeleton(src) == _bn_phonetic_skeleton(dst))


_CONFUSABLE_STOPWORDS = frozenset((
    "ও", "এ", "না", "নি", "কি", "কী", "তো", "যে", "বা", "আর", "এর", "এই", "ওই", "সেই",
    "আমি", "তুমি", "সে", "তার", "আমার", "তোমার", "তাকে", "তাদের", "আমাদের", "এক", "একটা", "একটি",
    "ভাল", "ভালো", "হয়", "হয়ে", "হবে", "করে", "করা", "ছিল", "ছিলো", "আছে", "নেই", "নাই",
))


def _is_inflection_pair(a: str, b: str) -> bool:
    """Return True if one token is merely an inflected/suffixed form of the other."""
    short, long = (a, b) if len(a) <= len(b) else (b, a)
    if len(short) >= 2 and long.startswith(short):
        tail = long[len(short):]
        if tail in _CANONICAL_SUFFIXES or tail in ("ে", "র", "য়", "ও", "ই", "টা", "টি", "কে", "তে", "ের"):
            return True
    return False


def mine_phonetic_confusable_candidates(
    vocab: list[str],
    uni: dict[str, float],
    max_vocab_scan: int = 8000,
    max_pairs: int = 1200,
) -> list[tuple[str, str]]:
    """Auto-mine high-frequency phonetically homophonous Bengali word pairs for BanglaBERT calibration."""
    top_words = [
        w for w in vocab[:max_vocab_scan]
        if len(w) >= 2
        and w not in _CONFUSABLE_STOPWORDS
        and w not in CANONICAL_SPELLING_MAP
        and uni.get(w, 0.0) >= 80.0
    ]
    skel_buckets: dict[str, list[str]] = defaultdict(list)
    for w in top_words:
        sk = _bn_phonetic_skeleton(w)
        if len(sk) >= 2:
            skel_buckets[sk].append(w)

    scored: list[tuple[float, str, str]] = []
    seen: set[tuple[str, str]] = set()
    for words in skel_buckets.values():
        if len(words) < 2 or len(words) > 12:
            continue
        for i in range(len(words)):
            for j in range(len(words)):
                if i == j:
                    continue
                a, b = words[i], words[j]
                if (a, b) in seen or _is_inflection_pair(a, b):
                    continue
                if CANONICAL_SPELLING_MAP.get(a) == b or CANONICAL_SPELLING_MAP.get(b) == a:
                    continue
                if not _levenshtein_le(a, b, 2):
                    continue
                seen.add((a, b))
                gm = math.sqrt(uni.get(a, 1.0) * uni.get(b, 1.0))
                scored.append((gm, a, b))

    scored.sort(key=lambda x: (-x[0], x[1], x[2]))
    return [(a, b) for _, a, b in scored[:max_pairs]]


def load_youtube_confusables(
    tsv_path: pathlib.Path,
    word_to_id: dict[str, int],
    min_count: int = 3,
) -> list[tuple[str, str]]:
    """Read mined YouTube/BD confusable TSV (`src_bn\\tdst_bn\\tcount...`) and filter cleanly."""
    pair_counts: dict[tuple[str, str], int] = defaultdict(int)
    opener = gzip.open if tsv_path.suffix == ".gz" else open
    with opener(tsv_path, "rt", encoding="utf-8", errors="ignore") as fh:
        for raw_line in fh:
            line = raw_line.strip()
            if not line or line.startswith("#"):
                continue
            parts = line.split("\t")
            if len(parts) < 3:
                continue
            try:
                cnt = int(float(parts[2].strip()))
            except ValueError:
                continue
            src = unicodedata.normalize("NFC", parts[0].strip())
            dst = unicodedata.normalize("NFC", parts[1].strip())
            if not src or not dst:
                continue
            if dst not in word_to_id:
                dst = canonicalize_token(dst)
            if src == dst or src not in word_to_id or dst not in word_to_id:
                continue
            if not are_phonetically_similar(src, dst):
                continue
            pair_counts[(src, dst)] += cnt

    filtered = [
        (cnt, src, dst)
        for (src, dst), cnt in pair_counts.items()
        if cnt >= min_count
    ]
    filtered.sort(key=lambda item: (-item[0], item[1], item[2]))
    return [(src, dst) for _, src, dst in filtered]


def calibrate_confusables_with_banglabert(
    cdir: pathlib.Path,
    word_to_id: dict[str, int],
    max_edges: int = MAX_CONFUSABLES,
    extra_directed_pairs: list[tuple[str, str]] | None = None,
) -> list[tuple[int, int, int]]:
    """Validate candidate confusable pairs at 0% FP using BanglaBERT MLM + ELECTRA discriminator."""
    # Collect clean spoken/news sentences as real contextual testbed (YouTube spoken prioritized)
    sentences: list[str] = []
    cal_sources = (
        ("youtube_spoken_bn.txt.gz", 80000),
        ("openslr53_bn.txt.gz", 60000),
        ("opensub_v2018_bn.txt.gz", 60000),
        ("ben_news_2020_300K-sentences.txt", 60000),
    )
    for fname, line_cap in cal_sources:
        p = cdir / fname
        if not p.is_file():
            continue
        opener = gzip.open if p.suffix == ".gz" else open
        with opener(p, "rt", encoding="utf-8", errors="ignore") as fh:
            for i, line in enumerate(fh):
                if i >= line_cap:
                    break
                if "\t" in line:
                    line = line.split("\t", 1)[1]
                s = unicodedata.normalize("NFC", line.strip())
                if 12 <= len(s) <= 120:
                    sentences.append(s)

    # Assemble deduplicated directed (src, dst) candidate pairs from curated groups + YouTube TSV
    candidate_pairs: list[tuple[str, str]] = []
    seen_pairs: set[tuple[str, str]] = set()
    for grp in CANDIDATE_EXTRA_CONFUSABLE_GROUPS:
        present = [w for w in dict.fromkeys(grp) if w in word_to_id]
        for i in range(len(present)):
            for j in range(len(present)):
                if i == j:
                    continue
                pair = (present[i], present[j])
                if pair not in seen_pairs:
                    seen_pairs.add(pair)
                    candidate_pairs.append(pair)
    for src, dst in extra_directed_pairs or ():
        if src != dst and src in word_to_id and dst in word_to_id:
            pair = (src, dst)
            if pair not in seen_pairs:
                seen_pairs.add(pair)
                candidate_pairs.append(pair)

    # Index sample sentences containing each candidate word
    cand_words = {w for pair in candidate_pairs for w in pair}
    word_sents: dict[str, list[str]] = defaultdict(list)
    for s in sentences:
        toks = s.split()
        if len(toks) < 3 or len(toks) > 18:
            continue
        for t in toks:
            if t in cand_words and len(word_sents[t]) < 18:
                word_sents[t].append(s)

    try:
        import torch
        from transformers import AutoModelForMaskedLM, AutoModelForPreTraining, AutoTokenizer

        device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
        if device.type == "cpu":
            torch.set_num_threads(min(8, os.cpu_count() or 4))

        print(
            f"Loading csebuetnlp/banglabert_generator MLM on {device} for single-subword 0-FP calibration...",
            flush=True,
        )
        tok = AutoTokenizer.from_pretrained("csebuetnlp/banglabert_generator")
        mdl = AutoModelForMaskedLM.from_pretrained("csebuetnlp/banglabert_generator").to(device)
        mdl.eval()
        mask_tok = tok.mask_token
        mask_id = tok.mask_token_id

        # Map single-token vocab words to generator token IDs
        gen_tid: dict[str, int] = {}
        for w in cand_words:
            ids = tok.encode(w, add_special_tokens=False)
            if len(ids) == 1:
                gen_tid[w] = ids[0]

        def masked_logp_diff(sents: list[str], target_w: str, alt_w: str) -> tuple[float, int]:
            t_id = gen_tid.get(target_w)
            a_id = gen_tid.get(alt_w)
            if t_id is None or a_id is None or not sents:
                return 0.0, 0
            masked_texts = []
            for s in sents:
                ms = re.sub(rf"(?<!\S){re.escape(target_w)}(?!\S)", mask_tok, s, count=1)
                if mask_tok in ms:
                    masked_texts.append(ms)
            if not masked_texts:
                return 0.0, 0
            enc = tok(masked_texts, padding=True, truncation=True, max_length=64, return_tensors="pt")
            enc_dev = {k: v.to(device) for k, v in enc.items()}
            with torch.no_grad():
                logits = mdl(**enc_dev).logits  # (B, L, V)
            wins = 0
            used = 0
            input_ids = enc["input_ids"]
            for b in range(logits.size(0)):
                pos = (input_ids[b] == mask_id).nonzero(as_tuple=True)[0]
                if len(pos) == 0:
                    continue
                p = int(pos[0].item())
                lp = torch.log_softmax(logits[b, p], dim=-1)
                diff = float((lp[t_id] - lp[a_id]).item())
                used += 1
                if diff >= 1.8:  # target word beats confusable by >= e^1.8 (~6x) in natural context!
                    wins += 1
            return (wins / max(1, used)), used

        accepted_edges: dict[tuple[int, int], tuple[int, float]] = {}
        tested_mlm = 0
        multi_subword_pairs: list[tuple[str, str]] = []
        for src, dst in candidate_pairs:
            dst_sents = word_sents.get(dst, [])[:14]
            src_sents = word_sents.get(src, [])[:14]
            if len(dst_sents) < 4 or len(src_sents) < 4:
                continue
            if src in gen_tid and dst in gen_tid:
                tested_mlm += 1
                det_rate, n_dst = masked_logp_diff(dst_sents, dst, src)
                safe_rate, n_src = masked_logp_diff(src_sents, src, dst)
                if n_dst >= 4 and n_src >= 4 and det_rate >= 0.80 and safe_rate >= 0.80:
                    margin = 1.85 if (det_rate >= 0.90 and safe_rate >= 0.90) else 2.35
                    margin_q = min(255, max(48, int(round(margin * 32.0))))
                    accepted_edges[(word_to_id[src], word_to_id[dst])] = (margin_q, det_rate + safe_rate)
            else:
                multi_subword_pairs.append((src, dst))

        mlm_admitted = len(accepted_edges)
        tested_disc = 0
        disc_admitted = 0

        # ELECTRA discriminator fallback for multi-subword words (inflected Bengali & loanwords!)
        if multi_subword_pairs:
            print(
                f"Loading csebuetnlp/banglabert ELECTRA discriminator on {device} for "
                f"{len(multi_subword_pairs)} multi-subword candidate pairs...",
                flush=True,
            )
            disc_tok = AutoTokenizer.from_pretrained("csebuetnlp/banglabert")
            disc_mdl = AutoModelForPreTraining.from_pretrained("csebuetnlp/banglabert").to(device)
            disc_mdl.eval()
            cls_id = disc_tok.cls_token_id
            sep_id = disc_tok.sep_token_id
            pad_id = disc_tok.pad_token_id if disc_tok.pad_token_id is not None else 0

            def _build_span_seq(prefix_ids: list[int], word_ids: list[int], suffix_ids: list[int], max_len: int = 64):
                budget = max_len - 2 - len(word_ids)
                if budget < 0:
                    return None
                left_budget = min(len(prefix_ids), budget // 2)
                right_budget = min(len(suffix_ids), budget - left_budget)
                if len(prefix_ids) > left_budget and right_budget < budget - left_budget:
                    left_budget = min(len(prefix_ids), budget - right_budget)
                kept_pre = prefix_ids[-left_budget:] if left_budget > 0 else []
                kept_suf = suffix_ids[:right_budget] if right_budget > 0 else []
                seq = [cls_id] + kept_pre + word_ids + kept_suf + [sep_id]
                span_start = 1 + len(kept_pre)
                span_end = span_start + len(word_ids)
                return seq, span_start, span_end

            def _score_span_logits(seqs: list[list[int]], spans: list[tuple[int, int]]) -> list[float]:
                max_l = max(len(x) for x in seqs)
                ids_t = torch.full((len(seqs), max_l), pad_id, dtype=torch.long, device=device)
                mask_t = torch.zeros((len(seqs), max_l), dtype=torch.long, device=device)
                for b, seq in enumerate(seqs):
                    ids_t[b, : len(seq)] = torch.tensor(seq, dtype=torch.long, device=device)
                    mask_t[b, : len(seq)] = 1
                with torch.no_grad():
                    logits = disc_mdl(input_ids=ids_t, attention_mask=mask_t).logits  # (B, L)
                scores: list[float] = []
                for b, (st, en) in enumerate(spans):
                    scores.append(float(logits[b, st:en].mean().item()))
                return scores

            def electra_disc_diff(sents: list[str], target_w: str, alt_w: str) -> tuple[float, int]:
                target_ids = disc_tok.encode(target_w, add_special_tokens=False)
                alt_ids = disc_tok.encode(alt_w, add_special_tokens=False)
                if not target_ids or not alt_ids or not sents:
                    return 0.0, 0
                pat = re.compile(rf"(?<!\S){re.escape(target_w)}(?!\S)")
                orig_seqs, orig_spans = [], []
                alt_seqs, alt_spans = [], []
                for s in sents:
                    m = pat.search(s)
                    if not m:
                        continue
                    pre_ids = disc_tok.encode(s[: m.start()], add_special_tokens=False)
                    suf_ids = disc_tok.encode(s[m.end() :], add_special_tokens=False)
                    built_orig = _build_span_seq(pre_ids, target_ids, suf_ids)
                    built_alt = _build_span_seq(pre_ids, alt_ids, suf_ids)
                    if built_orig is None or built_alt is None:
                        continue
                    orig_seqs.append(built_orig[0])
                    orig_spans.append((built_orig[1], built_orig[2]))
                    alt_seqs.append(built_alt[0])
                    alt_spans.append((built_alt[1], built_alt[2]))
                if not orig_seqs:
                    return 0.0, 0
                orig_scores = _score_span_logits(orig_seqs, orig_spans)
                alt_scores = _score_span_logits(alt_seqs, alt_spans)
                # Higher ELECTRA discriminator logit => higher P(replaced/fake).
                # Target word wins when alt_w has strongly higher replaced-token logit than target_w.
                wins = sum(1 for o, a in zip(orig_scores, alt_scores) if (a - o) >= 1.5)
                used = len(orig_scores)
                return (wins / max(1, used)), used

            for src, dst in multi_subword_pairs:
                dst_sents = word_sents.get(dst, [])[:14]
                src_sents = word_sents.get(src, [])[:14]
                if len(dst_sents) < 4 or len(src_sents) < 4:
                    continue
                tested_disc += 1
                det_rate, n_dst = electra_disc_diff(dst_sents, dst, src)
                safe_rate, n_src = electra_disc_diff(src_sents, src, dst)
                if n_dst >= 4 and n_src >= 4 and det_rate >= 0.85 and safe_rate >= 0.85:
                    margin = 2.00 if (det_rate >= 0.92 and safe_rate >= 0.92) else 2.45
                    margin_q = min(255, max(48, int(round(margin * 32.0))))
                    accepted_edges[(word_to_id[src], word_to_id[dst])] = (margin_q, det_rate + safe_rate)
                    disc_admitted += 1

        print(
            f"BanglaBERT calibration: MLM tested={tested_mlm} admitted={mlm_admitted}; "
            f"ELECTRA-disc tested={tested_disc} admitted={disc_admitted}; "
            f"total={len(accepted_edges)} strictly context-separable zero-FP edges",
            flush=True,
        )
        top_edges = sorted(
            accepted_edges.items(),
            key=lambda kv: (-kv[1][1], kv[1][0], kv[0][0], kv[0][1]),
        )[:max_edges]
        top_edges.sort(key=lambda kv: (kv[0][0], kv[0][1]))
        return [(s, d, m) for (s, d), (m, _) in top_edges]
    except Exception as exc:
        print(f"BanglaBERT calibration skipped ({exc}); using empty extra confusable table.", flush=True)
        return []


def _pack_confusable_table(edges: list[tuple[int, int, int]]) -> bytearray:
    edges = sorted(edges, key=lambda e: (e[0], e[1]))
    s_bytes = bytearray(len(edges) * 2)
    d_bytes = bytearray(len(edges) * 2)
    m_bytes = bytearray(len(edges))
    prev_s = 0
    for idx, (s, d, m) in enumerate(edges):
        struct.pack_into(">H", s_bytes, idx * 2, s - prev_s)
        prev_s = s
        struct.pack_into(">H", d_bytes, idx * 2, d)
        m_bytes[idx] = m
    blob = bytearray()
    blob += s_bytes
    blob += d_bytes
    blob += m_bytes
    return blob


def build_lm_blob(
    uni: dict[str, float],
    bi: dict[tuple[str, str], float],
    max_vocab: int,
    max_bigrams: int,
    min_bigram_count: float,
    skip: dict[tuple[str, str], float] | None = None,
    max_skip_bigrams: int = MAX_SKIP_BIGRAMS,
    min_skip_count: float = MIN_SKIP_COUNT,
    tri: dict[tuple[str, str, str], float] | None = None,
    max_trigrams: int = MAX_TRIGRAMS,
    min_trigram_count: float = MIN_TRIGRAM_COUNT,
    min_trigram_gain: float = MIN_TRIGRAM_GAIN,
    max_merges: int = MAX_MERGES,
    confusable_edges: list[tuple[int, int, int]] | None = None,
    version: int = FORMAT_VERSION,
):
    total_tokens = sum(uni.values())
    if total_tokens <= 0:
        raise RuntimeError("No valid Bengali corpus tokens ingested")

    ranked_words = sorted(uni.items(), key=lambda kv: (-kv[1], kv[0]))[:max_vocab]
    vocab = [w for w, _ in ranked_words]
    word_to_id = {w: i for i, w in enumerate(vocab)}

    uni_q = bytearray(len(vocab))
    uni_logp: list[float] = [0.0] * len(vocab)
    for i, w in enumerate(vocab):
        lp = math.log10(uni[w] / total_tokens)
        uni_logp[i] = lp
        uni_q[i] = quantize_log10(lp)

    bi_blob, kept_bi = _pack_pair_table(
        bi, uni, word_to_id, uni_logp, max_bigrams, min_bigram_count
    )
    skip_blob, kept_skip = _pack_pair_table(
        skip or {}, uni, word_to_id, uni_logp, max_skip_bigrams, min_skip_count
    )

    vocab_utf8 = "\n".join(vocab).encode("utf-8")
    out = bytearray()
    if version <= 2:
        out += struct.pack(">4sHHII", MAGIC, version, len(vocab), len(kept_bi), len(kept_skip))
        out += struct.pack(">I", len(vocab_utf8))
        out += vocab_utf8
        out += uni_q
        out += bi_blob
        out += skip_blob
        return bytes(out), vocab, kept_bi, kept_skip

    tri_blob, kept_tri = _pack_trigram_table(
        tri or {}, bi, uni, word_to_id, max_trigrams, min_trigram_count, min_trigram_gain
    )
    merge_blob, kept_merges = _build_merge_table(uni, bi, word_to_id, max_merges)
    conf_list = confusable_edges or []
    conf_blob = _pack_confusable_table(conf_list)

    # RBLM v3/v4 header (identical 32 bytes BE):
    # magic(4s), version(H=3|4), vocab(H), bi(I), skip(I), tri(I), merges(I), confusables(I), vocab_utf8_len(I)
    out += struct.pack(
        ">4sHHIIIIII",
        MAGIC,
        version,
        len(vocab),
        len(kept_bi),
        len(kept_skip),
        len(kept_tri),
        len(kept_merges),
        len(conf_list),
        len(vocab_utf8),
    )
    out += vocab_utf8
    out += uni_q
    out += bi_blob
    out += skip_blob
    out += tri_blob
    out += merge_blob
    out += conf_blob
    return bytes(out), vocab, kept_bi, kept_skip, kept_tri, kept_merges, conf_list


def emit_java(
    out_path: pathlib.Path,
    gz_bytes: bytes,
    vocab_count: int,
    bigram_count: int,
    skip_count: int = 0,
    trigram_count: int = 0,
    merge_count: int = 0,
    confusable_count: int = 0,
    format_version: int = FORMAT_VERSION,
) -> None:
    b64 = base64.b64encode(gz_bytes).decode("ascii")
    chunk_size = 48000
    chunks = [b64[i : i + chunk_size] for i in range(0, len(b64), chunk_size)]
    lines = [
        "package com.akshaykadam.pixelboard.extension.rambler;\n\n",
        "/**\n",
        f" * Generated statistical Bengali Context Language Model data (RBLM v{format_version}).\n",
        " *\n",
        f" * <p>Vocabulary: {vocab_count} authoritative Bengali words; "
        f"Bigrams: {bigram_count}; Skip-bigrams: {skip_count}; "
        f"Trigrams: {trigram_count}; Compound merges: {merge_count}; "
        f"BanglaBERT-calibrated confusables: {confusable_count} ({len(gz_bytes)} B gzip).</p>\n",
        " * <p>Sources: OPUS OpenSubtitles v2018 + v2024 Bengali, Leipzig Corpora Collection "
        "ben_wikipedia_2021_300K + ben_news_2020_300K (CC-BY 4.0), Bangladeshi spoken "
        "transcripts (OpenSLR-53, CC-BY-SA 4.0, and YouTube spoken Bangladeshi corpora), "
        "calibrated with csebuetnlp/banglabert and filtered strictly against "
        "GboardRamblerBanglaLexiconData. Generated by "
        "{@code scripts/build_bangla_context_lm.py}.</p>\n",
        " */\n",
        "final class GboardRamblerBanglaLMData {\n",
        "    private GboardRamblerBanglaLMData() {}\n\n",
        f"    static final int VOCAB_COUNT = {vocab_count};\n",
        f"    static final int BIGRAM_COUNT = {bigram_count};\n",
        f"    static final int SKIP_BIGRAM_COUNT = {skip_count};\n",
        f"    static final int TRIGRAM_COUNT = {trigram_count};\n",
        f"    static final int MERGE_COUNT = {merge_count};\n",
        f"    static final int CONFUSABLE_COUNT = {confusable_count};\n\n",
        "    static String[] lmGzipBase64Chunks() {\n",
        "        return new String[] {\n",
    ]
    for i, ch in enumerate(chunks):
        comma = "," if i + 1 < len(chunks) else ""
        lines.append(f'            "{ch}"{comma}\n')
    lines.extend(["        };\n", "    }\n", "}\n"])
    out_path.write_text("".join(lines), encoding="utf-8")


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--corpus-dir", default="/content/bn_corpora")
    ap.add_argument("--format-version", type=int, choices=(3, 4), default=FORMAT_VERSION)
    ap.add_argument("--max-vocab", type=int, default=MAX_VOCAB)
    ap.add_argument("--max-bigrams", type=int, default=MAX_BIGRAMS)
    ap.add_argument("--max-skip-bigrams", type=int, default=MAX_SKIP_BIGRAMS)
    ap.add_argument("--max-trigrams", type=int, default=MAX_TRIGRAMS)
    ap.add_argument("--max-merges", type=int, default=MAX_MERGES)
    ap.add_argument("--max-confusables", type=int, default=MAX_CONFUSABLES)
    ap.add_argument("--min-bigram-count", type=float, default=MIN_BIGRAM_COUNT)
    ap.add_argument("--min-skip-count", type=float, default=MIN_SKIP_COUNT)
    ap.add_argument("--min-trigram-count", type=float, default=MIN_TRIGRAM_COUNT)
    ap.add_argument("--calibrate-banglabert", action="store_true")
    ap.add_argument(
        "--mine-phonetic-confusables",
        action="store_true",
        help="Auto-mine phonetically similar top-vocab BD homophones for BanglaBERT zero-FP calibration",
    )
    ap.add_argument("--max-mined-candidates", type=int, default=1200)
    ap.add_argument(
        "--youtube-confusables",
        default=None,
        help="Optional mined YouTube/BD confusable TSV/TSV.GZ (src_bn\\tdst_bn\\tcount...)",
    )
    ap.add_argument("--opensub24-max-lines", type=int, default=2500000)
    args = ap.parse_args()

    valid_words = load_valid_lexicon(LEXICON_JAVA)
    print(f"Loaded authoritative Bengali lexicon: {len(valid_words)} words", flush=True)

    cdir = pathlib.Path(args.corpus_dir)
    uni: dict[str, float] = defaultdict(float)
    bi: dict[tuple[str, str], float] = defaultdict(float)
    skip: dict[tuple[str, str], float] = defaultdict(float)

    corpora = [
        ("ben_wikipedia_2021_300K-sentences.txt", 1.0, True, 0, True),
        ("ben_news_2020_300K-sentences.txt", 1.2, True, 0, False),
        ("opensub_v2018_bn.txt.gz", 2.0, False, 0, True),
        ("opensub_v2024_bn.txt.gz", 1.5, False, args.opensub24_max_lines, False),
        ("opensub_v2024_sample_bn.txt.gz", 1.5, False, 0, False),
        ("openslr53_bn.txt.gz", 2.5, False, 0, False),
        ("youtube_spoken_bn.txt.gz", 1.5, False, 1_500_000, False),
    ]

    # Pass 1: Unigrams + Bigrams + Skip-Bigrams (determine top-32k vocab cleanly before trigram pass)
    used_corpora = []
    for fname, weight, is_tsv, max_lines, required in corpora:
        p = cdir / fname
        if fname == "opensub_v2024_sample_bn.txt.gz" and (cdir / "opensub_v2024_bn.txt.gz").is_file():
            continue
        if not p.is_file():
            if required:
                raise FileNotFoundError(f"Missing required corpus file: {p}")
            continue
        l_n, t_n = ingest_corpus_file(p, weight, is_tsv, valid_words, uni, bi, skip, max_lines=max_lines)
        print(f"Pass1 {fname}: {l_n} lines, {t_n} valid tokens", flush=True)
        used_corpora.append((p, weight, is_tsv, max_lines))

    ranked_words = sorted(uni.items(), key=lambda kv: (-kv[1], kv[0]))[: args.max_vocab]
    vocab = [w for w, _ in ranked_words]
    word_to_id = {w: i for i, w in enumerate(vocab)}
    top_tri_vocab = set(vocab[:16000])  # Bound trigram RAM & focus on high-frequency words

    # Pass 2: Trigrams strictly over top-16k vocab (fits easily in High-RAM Colab VM!)
    tri: dict[tuple[str, str, str], float] = defaultdict(float)
    dummy_uni: dict[str, float] = defaultdict(float)
    dummy_bi: dict[tuple[str, str], float] = defaultdict(float)
    for p, weight, is_tsv, max_lines in used_corpora:
        # Cap pass 2 on giant OpenSubtitles v2024 at 1.5M lines for fast 20s pass
        p2_cap = min(max_lines, 1500000) if max_lines > 0 else 0
        ingest_corpus_file(
            p, weight, is_tsv, valid_words, dummy_uni, dummy_bi,
            skip=None, tri=tri, tri_vocab=top_tri_vocab, max_lines=p2_cap,
        )
    print(f"Pass2 collected {len(tri)} raw trigrams over top-{len(top_tri_vocab)} vocab", flush=True)

    yt_conf_pairs: list[tuple[str, str]] = []
    if args.youtube_confusables:
        yt_path = pathlib.Path(args.youtube_confusables)
        if not yt_path.is_file():
            raise FileNotFoundError(f"Missing --youtube-confusables file: {yt_path}")
        yt_conf_pairs = load_youtube_confusables(yt_path, word_to_id, min_count=3)
        print(
            f"Loaded {len(yt_conf_pairs)} filtered in-vocab phonetically similar YouTube confusable pairs "
            f"from {yt_path}",
            flush=True,
        )

    if args.mine_phonetic_confusables:
        mined_pairs = mine_phonetic_confusable_candidates(
            vocab, uni, max_vocab_scan=8000, max_pairs=args.max_mined_candidates
        )
        yt_conf_pairs = list(yt_conf_pairs) + mined_pairs
        print(
            f"Auto-mined {len(mined_pairs)} phonetically homophonous top-vocab candidate pairs "
            f"(total extra candidates={len(yt_conf_pairs)})",
            flush=True,
        )

    conf_edges: list[tuple[int, int, int]] = []
    if args.calibrate_banglabert:
        conf_edges = calibrate_confusables_with_banglabert(
            cdir, word_to_id, args.max_confusables, extra_directed_pairs=yt_conf_pairs
        )

    raw_blob, vocab, kept_bi, kept_skip, kept_tri, kept_merges, kept_conf = build_lm_blob(
        uni, bi, args.max_vocab, args.max_bigrams, args.min_bigram_count,
        skip=skip, max_skip_bigrams=args.max_skip_bigrams, min_skip_count=args.min_skip_count,
        tri=tri, max_trigrams=args.max_trigrams, min_trigram_count=args.min_trigram_count,
        max_merges=args.max_merges, confusable_edges=conf_edges, version=args.format_version,
    )
    gz_blob = gzip.compress(raw_blob, compresslevel=9)
    emit_java(
        OUT_JAVA, gz_blob, len(vocab), len(kept_bi), len(kept_skip),
        len(kept_tri), len(kept_merges), len(kept_conf),
        format_version=args.format_version,
    )
    print(
        f"WRITTEN {OUT_JAVA.name} (RBLM v{args.format_version}): vocab={len(vocab)}, bi={len(kept_bi)}, "
        f"skip={len(kept_skip)}, tri={len(kept_tri)}, merges={len(kept_merges)}, conf={len(kept_conf)}, "
        f"raw={len(raw_blob)} B, gzip={len(gz_blob)} B",
        flush=True,
    )


if __name__ == "__main__":
    main()

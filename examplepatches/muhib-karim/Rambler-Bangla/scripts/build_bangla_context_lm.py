#!/usr/bin/env python3
"""
Builds Rambler Bangla's statistical Bengali Context Language Model
(GboardRamblerBanglaLMData.java, gzip+base64, offline, zero native .so):

  - Vocabulary: Top 32,768 valid Bengali words from the 144,558-word authoritative
    lexicon, ranked by blended conversational (OPUS OpenSubtitles) and standard prose
    (Leipzig Corpora Collection ben_wikipedia_2021_300K, CC-BY 4.0) frequencies.
  - Bigrams: Top 160,000 contextually informative adjacent word bigrams (w1, w2)
    with quantized Stupid-Backoff log10 probabilities.

All tokens and bigrams are strictly filtered through GboardRamblerBanglaLexiconData's
144,558 valid words so out-of-vocabulary noise or typos never enter the LM.

Usage:
    python3 scripts/build_bangla_context_lm.py --corpus-dir /tmp/bn_lm_build
"""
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
FORMAT_VERSION = 1
MAX_VOCAB = 32768
MAX_BIGRAMS = 160000
MIN_BIGRAM_COUNT = 4.0

CLAUSE_SPLIT_RE = re.compile(r"[.\u0964\u0965?!,;:\(\)\[\]\{\}\"'“”‘’—–\n\r\t]+")
BN_TOKEN_RE = re.compile(r"^[\u0980-\u09FF\u200C\u200D]+$")
ONE_CHAR_BN_ALLOWED = frozenset(("ও", "এ"))

# Merge deprecated Bangla Academy spellings in historical corpora into modern standard forms
# so context bigrams accumulate cleanly under modern spellings (e.g. জরুরি কথা, দাদির কাছে).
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
}

_CANONICAL_SUFFIXES = (
    "গুলো", "গুলা", "গুলোর", "গুলোকে", "গুলোতে", "ভাবেই", "ভাবে",
    "টার", "টির", "টাকে", "টাতে", "টায়", "টা", "টি",
    "তে", "ের", "র", "ে", "য়", "কে", "রা", "দের", "ও", "ই",
)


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
    # Store -log10(P) * 32 in [0..255] -> covers [0.00, -7.96875] with 0.03125 precision
    q = round((-logp) * 32.0)
    return 0 if q < 0 else (255 if q > 255 else int(q))


def ingest_sentence(
    text: str,
    weight: float,
    valid_words: set[str],
    uni: dict[str, float],
    bi: dict[tuple[str, str], float],
) -> int:
    text = unicodedata.normalize("NFC", text)
    tokens_added = 0
    for clause in CLAUSE_SPLIT_RE.split(text):
        clause = clause.strip()
        if not clause:
            continue
        prev_w: str | None = None
        for raw_tok in clause.split():
            if not BN_TOKEN_RE.match(raw_tok):
                prev_w = None
                continue
            if len(raw_tok) < 2:
                if raw_tok not in ONE_CHAR_BN_ALLOWED:
                    prev_w = None
                    continue
            else:
                if raw_tok not in valid_words:
                    raw_tok = canonicalize_token(raw_tok)
                    if raw_tok not in valid_words:
                        prev_w = None
                        continue
            uni[raw_tok] += weight
            tokens_added += 1
            if prev_w is not None:
                bi[(prev_w, raw_tok)] += weight
            prev_w = raw_tok
    return tokens_added


def ingest_corpus_file(
    path: pathlib.Path,
    weight: float,
    is_leipzig_tsv: bool,
    valid_words: set[str],
    uni: dict[str, float],
    bi: dict[tuple[str, str], float],
) -> tuple[int, int]:
    lines = 0
    toks = 0
    opener = gzip.open if path.suffix == ".gz" else open
    with opener(path, "rt", encoding="utf-8", errors="ignore") as fh:
        for line in fh:
            lines += 1
            if is_leipzig_tsv:
                tab = line.find("\t")
                if tab >= 0:
                    line = line[tab + 1 :]
            toks += ingest_sentence(line, weight, valid_words, uni, bi)
    return lines, toks


def build_lm_blob(
    uni: dict[str, float],
    bi: dict[tuple[str, str], float],
    max_vocab: int,
    max_bigrams: int,
    min_bigram_count: float,
) -> tuple[bytes, list[str], list[tuple[int, int, int, float]]]:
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

    scored_bigrams: list[tuple[float, int, int, int, float]] = []
    for (w1, w2), c12 in bi.items():
        if c12 < min_bigram_count:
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
        scored_bigrams.append((importance, id1, id2, quantize_log10(lp12), c12))

    scored_bigrams.sort(key=lambda item: (-item[0], item[1], item[2]))
    kept = scored_bigrams[:max_bigrams]
    kept.sort(key=lambda item: (item[1], item[2]))

    vocab_utf8 = "\n".join(vocab).encode("utf-8")
    out = bytearray()
    out += struct.pack(">4sHHI", MAGIC, FORMAT_VERSION, len(vocab), len(kept))
    out += struct.pack(">I", len(vocab_utf8))
    out += vocab_utf8
    out += uni_q

    w1_bytes = bytearray(len(kept) * 2)
    w2_bytes = bytearray(len(kept) * 2)
    qb_bytes = bytearray(len(kept))
    prev_w1 = 0
    for idx, (_, id1, id2, q12, _) in enumerate(kept):
        # Delta-encode non-decreasing w1 (0..N), store w2 as uint16
        delta_w1 = id1 - prev_w1
        prev_w1 = id1
        struct.pack_into(">H", w1_bytes, idx * 2, delta_w1)
        struct.pack_into(">H", w2_bytes, idx * 2, id2)
        qb_bytes[idx] = q12

    out += w1_bytes
    out += w2_bytes
    out += qb_bytes
    kept_summary = [(id1, id2, q12, c12) for _, id1, id2, q12, c12 in kept]
    return bytes(out), vocab, kept_summary


def emit_java(out_path: pathlib.Path, gz_bytes: bytes, vocab_count: int, bigram_count: int) -> None:
    b64 = base64.b64encode(gz_bytes).decode("ascii")
    chunk_size = 48000
    chunks = [b64[i : i + chunk_size] for i in range(0, len(b64), chunk_size)]
    lines = [
        "package com.akshaykadam.pixelboard.extension.rambler;\n\n",
        "/**\n",
        " * Generated statistical Bengali Context Language Model data.\n",
        " *\n",
        f" * <p>Vocabulary: {vocab_count} authoritative Bengali words; "
        f"Context bigrams: {bigram_count} ({len(gz_bytes)} B gzip).</p>\n",
        " * <p>Sources: OPUS OpenSubtitles v2018 + v2024 Bengali (conversational dialogue) and "
        "Leipzig Corpora Collection ben_wikipedia_2021_300K (CC-BY 4.0), filtered strictly "
        "against GboardRamblerBanglaLexiconData. Generated by "
        "{@code scripts/build_bangla_context_lm.py}.</p>\n",
        " */\n",
        "final class GboardRamblerBanglaLMData {\n",
        "    private GboardRamblerBanglaLMData() {}\n\n",
        f"    static final int VOCAB_COUNT = {vocab_count};\n",
        f"    static final int BIGRAM_COUNT = {bigram_count};\n\n",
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
    ap.add_argument("--corpus-dir", default="/tmp/bn_lm_build")
    ap.add_argument("--max-vocab", type=int, default=MAX_VOCAB)
    ap.add_argument("--max-bigrams", type=int, default=MAX_BIGRAMS)
    ap.add_argument("--min-bigram-count", type=float, default=MIN_BIGRAM_COUNT)
    args = ap.parse_args()

    valid_words = load_valid_lexicon(LEXICON_JAVA)
    print(f"Loaded authoritative Bengali lexicon: {len(valid_words)} words", flush=True)

    cdir = pathlib.Path(args.corpus_dir)
    uni: dict[str, float] = defaultdict(float)
    bi: dict[tuple[str, str], float] = defaultdict(float)

    wiki = cdir / "ben_wikipedia_2021_300K-sentences.txt"
    if not wiki.is_file():
        raise FileNotFoundError(f"Missing Leipzig Wikipedia file: {wiki}")
    l_w, t_w = ingest_corpus_file(wiki, 1.0, True, valid_words, uni, bi)
    print(f"Wikipedia corpus: {l_w} lines, {t_w} valid tokens", flush=True)

    os18 = cdir / "opensub_v2018_bn.txt.gz"
    if not os18.is_file():
        raise FileNotFoundError(f"Missing OpenSubtitles v2018 file: {os18}")
    l_18, t_18 = ingest_corpus_file(os18, 2.0, False, valid_words, uni, bi)
    print(f"OpenSubtitles v2018: {l_18} lines, {t_18} valid tokens", flush=True)

    os24 = cdir / "opensub_v2024_sample_bn.txt.gz"
    if os24.is_file():
        l_24, t_24 = ingest_corpus_file(os24, 1.5, False, valid_words, uni, bi)
        print(f"OpenSubtitles v2024 sample: {l_24} lines, {t_24} valid tokens", flush=True)

    raw_blob, vocab, kept = build_lm_blob(
        uni, bi, args.max_vocab, args.max_bigrams, args.min_bigram_count
    )
    gz_blob = gzip.compress(raw_blob, compresslevel=9)
    emit_java(OUT_JAVA, gz_blob, len(vocab), len(kept))
    print(
        f"WRITTEN {OUT_JAVA.name}: vocab={len(vocab)}, bigrams={len(kept)}, "
        f"raw={len(raw_blob)} B, gzip={len(gz_blob)} B",
        flush=True,
    )

    word_to_id = {w: i for i, w in enumerate(vocab)}
    bi_lookup = {(w1, w2): (q12, c12) for w1, w2, q12, c12 in kept}
    print("\n=== SAMPLE BIGRAM SANITY PROBES ===")
    probes = [
        ("করতে", "পারে"),
        ("করতে", "পাড়ে"),
        ("বুঝতে", "পারে"),
        ("বুঝতে", "পাড়ে"),
        ("নদীর", "পাড়ে"),
        ("নদীর", "পারে"),
        ("বাড়ি", "যাব"),
        ("বারি", "যাব"),
        ("বাংলা", "লেখা"),
        ("বাংলা", "লেখ"),
        ("সব", "কিছু"),
        ("সাব", "কিছু"),
        ("আমার", "জন্য"),
        ("আল্লাহর", "নামে"),
        ("ভালো", "কথা"),
    ]
    for a, b in probes:
        ia, ib = word_to_id.get(a), word_to_id.get(b)
        entry = bi_lookup.get((ia, ib)) if (ia is not None and ib is not None) else None
        if entry is not None:
            q12, c12 = entry
            print(f"  ({a}, {b}): logP={-q12/32.0:.2f} (w={c12:.1f})")
        else:
            u2 = math.log10(uni.get(b, 0.5) / sum(uni.values())) if b in uni else -8.0
            print(f"  ({a}, {b}): backoff~={u2 - 0.4:.2f}")


if __name__ == "__main__":
    main()

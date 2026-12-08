#!/usr/bin/env python3
"""
Trains Rambler Bangla's Pure-Java 4-State Bangla Auto-Punctuation Linear-Chain Viterbi CRF
(RBPN v2: {0=NONE, 1=COMMA, 2=DARI, 3=QMARK}) on Google Colab GPU and exports compact int8
weights to GboardRamblerPunctuationData.java.

RBPN v2 binary format (1:1 exact match with GboardRamblerPunctuation.java):
  - Header (168 bytes BE):
      >4sHHHHIffffff : magic="RBPN", ver=2, V, S, D=32, vLen, scCurr, scPrev, scNext, scPrev2, scNext2, scSuf
      4f             : bias[4]
      4f             : thresholds[4]
      4f             : startTrans[4]
      4f             : endTrans[4]
      16f            : trans[16] (row-major prev*4 + curr)
  - Dense weights    : (4*D)f row-major denseW[c * D + featIdx]
  - Vocab            : vLen bytes UTF-8 '\n'-joined sorted in UTF-8 unsigned byte order
  - int8 tables      : currQ[4*V], prevQ[4*V], nextQ[4*V], prev2Q[4*V], next2Q[4*V], sufQ[4*S]
"""
from __future__ import annotations

import argparse
import base64
from collections import Counter
import gzip
import pathlib
import random
import re
import struct
import unicodedata
import numpy as np
from scipy.sparse import csr_matrix
from sklearn.linear_model import LogisticRegression

REPO = pathlib.Path(__file__).resolve().parent.parent
JAVA_DIR = (
    REPO
    / "extensions/rambler-enhancements/src/main/java/com/akshaykadam/pixelboard/extension/rambler"
)
OUT_JAVA = JAVA_DIR / "GboardRamblerPunctuationData.java"
LOAN_TABLE_JAVA = JAVA_DIR / "GboardRamblerLoanTableData.java"

MAGIC = b"RBPN"
VERSION = 2
NUM_CLASSES = 4  # 0=NONE, 1=COMMA, 2=DARI, 3=QMARK
NUM_SUFFIX_BUCKETS = 1024
MAX_VOCAB = 3584
NUM_DENSE = 32
DEFAULT_YOUTUBE_SPOKEN_CAP = 90000

BN_WORD_RE = re.compile(r"^[\u0980-\u09FF\u200C\u200D]+$")
LATIN_ALNUM_RE = re.compile(r"^[A-Za-z][A-Za-z0-9'.-]*$")
NUM_CLOCK_RE = re.compile(r"^[0-9\u09E6-\u09EF]+([.:][0-9\u09E6-\u09EF]+)*%?$")
TOKEN_SPLIT_RE = re.compile(
    r"([\u0980-\u09FF\u200C\u200D]+|[A-Za-z][A-Za-z0-9'.-]*|[0-9\u09E6-\u09EF]+(?:[.:][0-9\u09E6-\u09EF]+)*%?|[,\u0964?!])"
)

INTERROGATIVES = frozenset((
    "কি", "কী", "কেন", "কোথায়", "কোথা", "কবে", "কখন", "কেমন", "কত", "কতগুলো", "কতটা",
    "কোন", "কোনটা", "কোনটি", "কোনগুলো", "কে", "কারা", "কাকে", "কার", "কাদের", "কিসে",
    "কিভাবে", "কীভাবে", "কিরকম", "কীরকম", "নাকি", "কিনা",
))
CLAUSE_STARTERS = frozenset((
    "কিন্তু", "তবে", "তাহলে", "তাই", "কারণ", "যদি", "অথবা", "যাইহোক", "আসলে", "তারপর",
    "তারপরে", "এরপর", "অবশ্য", "নতুবা", "নাহলে", "এছাড়া", "তাছাড়া", "যেহেতু", "যদিও",
    "বরং", "সুতরাং",
))
END_COPULAS = frozenset((
    "না", "নি", "নেই", "নাই", "নয়", "আছে", "আছি", "আছো", "আছেন", "হয়", "হবে", "ছিল", "ছিলো",
))
NEXT_CLAUSE_PRONOUNS = frozenset((
    "আমি", "তুমি", "আপনি", "সে", "আমরা", "তোমরা", "তারা", "এটা", "ওটা", "আমার", "তোমার",
))
END_QUESTION_WORDS = frozenset((
    "না", "নাকি", "কেন", "কোথায়", "কবে", "কখন", "কেমন", "কত", "কি", "কী",
))
FINITE_VERB_SUFFIXES = (
    "লাম", "লেন", "লো", "লি", "ছি", "ছো", "ছে", "ছেন", "ছিলাম", "ছিল", "ছিলো", "ছিলেন",
    "বো", "বে", "বেন", "বা", "বি", "তাম", "তো", "তেন", "তেছি", "তেছে", "তেছো", "তেছেন",
    "েছি", "েছে", "েছো", "েছেন", "েছিলাম", "েছিল", "েছিলো", "েছিলেন",
)


def fnv1a_32_utf8(s: str) -> int:
    h = 0x811C9DC5
    for b in s.encode("utf-8"):
        h ^= b
        h = (h * 0x01000193) & 0xFFFFFFFF
    return h


def suffix_buckets(word: str) -> list[int]:
    out = []
    L = len(word)
    for n in (2, 3, 4):
        if L >= n:
            out.append(fnv1a_32_utf8(word[L - n :]) % NUM_SUFFIX_BUCKETS)
    return out


def load_known_loan_outputs() -> set[str]:
    if not LOAN_TABLE_JAVA.is_file():
        return set()
    try:
        src = LOAN_TABLE_JAVA.read_text(encoding="utf-8")
        m = re.search(r"static String\[\] gzipBase64Chunks\(\)\s*\{(.*?)\}", src, re.S)
        if not m:
            return set()
        b64 = "".join(re.findall(r'"([A-Za-z0-9+/=]+)"', m.group(1)))
        raw = gzip.decompress(base64.b64decode(b64)).decode("utf-8")
        out = set()
        for line in raw.splitlines():
            if "\t" in line:
                bn = unicodedata.normalize("NFC", line.split("\t", 1)[1].strip())
                if bn:
                    out.add(bn)
        return out
    except Exception:
        return set()


def parse_punctuated_line(line: str) -> tuple[list[str], list[int]] | None:
    line = unicodedata.normalize("NFC", line.strip())
    if len(line) < 10 or len(line) > 240:
        return None
    parts = TOKEN_SPLIT_RE.findall(line)
    words: list[str] = []
    labels: list[int] = []
    bn_count = 0
    for p in parts:
        if p in (",", "।", "?", "!"):
            if words:
                if p == ",":
                    labels[-1] = 1
                elif p == "?":
                    labels[-1] = 3
                else:
                    labels[-1] = 2
        else:
            words.append(p)
            labels.append(0)
            if BN_WORD_RE.match(p):
                bn_count += 1
    if len(words) < 3 or len(words) > 30 or bn_count < 3:
        return None
    if labels[-1] not in (2, 3):
        return None
    return words, labels


def extract_features(
    words: list[str],
    idx: int,
    word_to_id: dict[str, int],
    V: int,
    loan_outputs: set[str],
) -> dict[int, float]:
    """
    Feature index layout (1:1 exact match with GboardRamblerPunctuation.scorePosition() v2!):
      [0 .. V-1]             : curr word id  (w[t])
      [V .. 2V-1]            : prev word id  (w[t-1])
      [2V .. 3V-1]           : next word id  (w[t+1])
      [3V .. 4V-1]           : prev2 word id (w[t-2])
      [4V .. 5V-1]           : next2 word id (w[t+2])
      [5V .. 5V+S-1]         : curr suffix buckets (2,3,4-char UTF-8 FNV-1a)
      [5V+S .. 5V+S+32-1]    : 32 dense structural features
    """
    feats: dict[int, float] = {}
    n = len(words)
    w = words[idx]
    wid = word_to_id.get(w)
    if wid is not None:
        feats[wid] = 1.0
    if idx > 0:
        pid = word_to_id.get(words[idx - 1])
        if pid is not None:
            feats[V + pid] = 1.0
    nxt = words[idx + 1] if idx + 1 < n else None
    if nxt is not None:
        nid = word_to_id.get(nxt)
        if nid is not None:
            feats[2 * V + nid] = 1.0
    if idx >= 2:
        p2id = word_to_id.get(words[idx - 2])
        if p2id is not None:
            feats[3 * V + p2id] = 1.0
    if idx + 2 < n:
        n2id = word_to_id.get(words[idx + 2])
        if n2id is not None:
            feats[4 * V + n2id] = 1.0

    sb_base = 5 * V
    for b in suffix_buckets(w):
        feats[sb_base + b] = feats.get(sb_base + b, 0.0) + 1.0

    d = sb_base + NUM_SUFFIX_BUCKETS
    is_end = idx == n - 1
    win_start = max(0, idx - 7)
    has_wh_in_win = any(words[k] in INTERROGATIVES for k in range(win_start, idx + 1))
    finite_verb = any(w.endswith(s) for s in FINITE_VERB_SUFFIXES)
    end_copula = w in END_COPULAS

    if is_end:
        feats[d + 0] = 1.0
    if idx == 0:
        feats[d + 1] = 1.0
    if idx >= 3:
        feats[d + 2] = 1.0
    if idx >= 6:
        feats[d + 3] = 1.0
    if n - 1 - idx >= 2:
        feats[d + 4] = 1.0
    if n - 1 - idx >= 4:
        feats[d + 5] = 1.0
    if w in INTERROGATIVES:
        feats[d + 6] = 1.0
    if nxt in INTERROGATIVES:
        feats[d + 7] = 1.0
    if nxt in CLAUSE_STARTERS:
        feats[d + 8] = 1.5
    if w in CLAUSE_STARTERS:
        feats[d + 9] = 1.0
    if has_wh_in_win:
        feats[d + 10] = 1.0
    if has_wh_in_win and is_end:
        feats[d + 11] = 2.0
    if not has_wh_in_win and is_end:
        feats[d + 12] = 2.0
    if end_copula:
        feats[d + 13] = 1.2
    if finite_verb:
        feats[d + 14] = 1.2
    if (end_copula or finite_verb) and nxt in NEXT_CLAUSE_PRONOUNS:
        feats[d + 15] = 1.5
    if w in ("নাকি", "কিনা", "কি", "কী"):
        feats[d + 16] = 1.5
    if w.endswith("লে") or w.endswith("য়ে") or w.endswith("তে"):
        feats[d + 17] = 1.0
    if nxt in ("তাহলে", "তবে", "কিন্তু", "তাই", "কারণ"):
        feats[d + 18] = 1.5
    if is_end and n <= 4:
        feats[d + 19] = 1.0
    if idx > 0 and words[idx - 1] in INTERROGATIVES:
        feats[d + 20] = 1.0
    if idx >= 2 and words[idx - 2] in INTERROGATIVES:
        feats[d + 21] = 1.0
    if w.endswith("ে") and not finite_verb:
        feats[d + 22] = 0.8
    if is_end and w in END_QUESTION_WORDS:
        feats[d + 23] = 1.5

    # v2 extended features 24..31
    is_latin = bool(LATIN_ALNUM_RE.match(w))
    is_numeric = bool(NUM_CLOCK_RE.match(w))
    is_loan = (not is_latin) and (not is_numeric) and bool(BN_WORD_RE.match(w)) and (w in loan_outputs)
    if is_latin:
        feats[d + 24] = 1.0
    if is_numeric:
        feats[d + 25] = 1.0
    if is_loan:
        feats[d + 26] = 1.0
    if nxt is not None and bool(LATIN_ALNUM_RE.match(nxt)):
        feats[d + 27] = 1.0
    if idx > 0 and words[idx - 1] in CLAUSE_STARTERS:
        feats[d + 28] = 1.0
    if is_end and idx > 0 and words[idx - 1] in INTERROGATIVES:
        feats[d + 29] = 1.5
    if is_end and (is_latin or is_numeric or is_loan):
        feats[d + 30] = 1.5
    if idx >= 10:
        feats[d + 31] = 1.0
    return feats


def viterbi_decode(
    emit: np.ndarray,
    trans: np.ndarray,
    start_trans: np.ndarray,
    end_trans: np.ndarray,
    thresholds: list[float] | None = None,
) -> list[int]:
    """Exact 1:1 mirror of GboardRamblerPunctuation.decodeViterbi()."""
    T = emit.shape[0]
    em = emit.copy()
    em[T - 1, 1] = -1e9  # comma forbidden at utterance end
    dp = np.full((T, NUM_CLASSES), -1e9, dtype=np.float32)
    bp = np.zeros((T, NUM_CLASSES), dtype=np.int32)
    dp[0] = start_trans + em[0]
    dp[0, em[0] <= -1e8] = -1e9
    for t in range(1, T):
        for curr in range(NUM_CLASSES):
            if em[t, curr] <= -1e8:
                continue
            cand = dp[t - 1] + trans[:, curr] + em[t, curr]
            best_prev = int(np.argmax(cand))
            dp[t, curr] = cand[best_prev]
            bp[t, curr] = best_prev
    final_scores = dp[T - 1] + end_trans
    states = [0] * T
    states[T - 1] = int(np.argmax(final_scores))
    for t in range(T - 2, -1, -1):
        states[t] = int(bp[t + 1, states[t + 1]])

    # Apply min-spacing (<2) and optional post-Viterbi probability floor matching Java 1:1
    out = [0] * T
    last_p = -1
    for t in range(T):
        st = states[t]
        if st == 0:
            continue
        is_end = t == T - 1
        if not is_end and last_p >= 0 and (t - last_p) < 2:
            continue
        if thresholds and thresholds[st] > 0.0:
            ex = np.exp(emit[t] - np.max(emit[t]))
            pr = ex / ex.sum()
            if pr[st] < thresholds[st]:
                continue
        out[t] = st
        last_p = t
    return out


def pack_blob_v2(
    vocab: list[str],
    curr_w: np.ndarray,   # (4, V)
    prev_w: np.ndarray,   # (4, V)
    next_w: np.ndarray,   # (4, V)
    prev2_w: np.ndarray,  # (4, V)
    next2_w: np.ndarray,  # (4, V)
    suf_w: np.ndarray,    # (4, S)
    dense_w: np.ndarray,  # (4, 32)
    bias: np.ndarray,     # (4,)
    thresholds: list[float],
    start_trans: np.ndarray,  # (4,)
    end_trans: np.ndarray,    # (4,)
    trans: np.ndarray,        # (4, 4)
) -> bytes:
    def q8(arr: np.ndarray) -> tuple[float, bytes]:
        sc = float(max(1e-6, np.max(np.abs(arr)) / 127.0))
        q = np.clip(np.round(arr / sc), -127, 127).astype(np.int8)
        return sc, q.tobytes()

    sc_c, qb_c = q8(curr_w)
    sc_p, qb_p = q8(prev_w)
    sc_n, qb_n = q8(next_w)
    sc_p2, qb_p2 = q8(prev2_w)
    sc_n2, qb_n2 = q8(next2_w)
    sc_s, qb_s = q8(suf_w)

    vocab_utf8 = "\n".join(vocab).encode("utf-8")
    out = bytearray()
    # 40-byte prefix
    out += struct.pack(
        ">4sHHHHIffffff",
        MAGIC,
        VERSION,
        len(vocab),
        NUM_SUFFIX_BUCKETS,
        NUM_DENSE,
        len(vocab_utf8),
        sc_c,
        sc_p,
        sc_n,
        sc_p2,
        sc_n2,
        sc_s,
    )
    # 16 + 16 + 16 + 16 + 64 = 128 bytes -> total header 168 bytes
    for b in bias:
        out += struct.pack(">f", float(b))
    for th in thresholds:
        out += struct.pack(">f", float(th))
    for st in start_trans:
        out += struct.pack(">f", float(st))
    for en in end_trans:
        out += struct.pack(">f", float(en))
    for r in range(NUM_CLASSES):
        for c in range(NUM_CLASSES):
            out += struct.pack(">f", float(trans[r, c]))
    # 4 * 32 * 4 = 512 bytes denseW
    for c in range(NUM_CLASSES):
        for j in range(NUM_DENSE):
            out += struct.pack(">f", float(dense_w[c, j]))
    out += vocab_utf8
    out += qb_c
    out += qb_p
    out += qb_n
    out += qb_p2
    out += qb_n2
    out += qb_s
    return bytes(out)


def emit_java(out_path: pathlib.Path, gz_bytes: bytes, vocab_count: int, metrics: str) -> None:
    b64 = base64.b64encode(gz_bytes).decode("ascii")
    chunk_size = 48000
    chunks = [b64[i : i + chunk_size] for i in range(0, len(b64), chunk_size)]
    lines = [
        "package com.akshaykadam.pixelboard.extension.rambler;\n\n",
        "/**\n",
        " * Generated Colab GPU-trained 4-State Linear-Chain Viterbi CRF Bangla Auto-Punctuation weights (RBPN v2).\n",
        " *\n",
        f" * <p>Vocab: {vocab_count} (5-word window); Suffix buckets: {NUM_SUFFIX_BUCKETS}; "
        f"Dense features: {NUM_DENSE}; Payload: {len(gz_bytes)} B gzip; {metrics}</p>\n",
        " * <p>Generated by {@code scripts/train_bangla_punctuation.py}.</p>\n",
        " */\n",
        "final class GboardRamblerPunctuationData {\n",
        "    private GboardRamblerPunctuationData() {}\n\n",
        f"    static final int VOCAB_COUNT = {vocab_count};\n",
        f"    static final int SUFFIX_BUCKETS = {NUM_SUFFIX_BUCKETS};\n\n",
        "    static String[] modelGzipBase64Chunks() {\n",
        "        return new String[] {\n",
    ]
    for i, ch in enumerate(chunks):
        comma = "," if i + 1 < len(chunks) else ""
        lines.append(f'            "{ch}"{comma}\n')
    lines.extend(["        };\n", "    }\n", "}\n"])
    out_path.write_text("".join(lines), encoding="utf-8")


def load_punctuated_file(
    path: pathlib.Path,
    is_tsv: bool = False,
    cap: int = 70000,
) -> list[tuple[list[str], list[int]]]:
    loaded: list[tuple[list[str], list[int]]] = []
    opener = gzip.open if path.suffix == ".gz" else open
    with opener(path, "rt", encoding="utf-8", errors="ignore") as fh:
        for line in fh:
            if is_tsv and "\t" in line:
                line = line.split("\t", 1)[1]
            parsed = parse_punctuated_line(line)
            if parsed is not None:
                loaded.append(parsed)
                if cap > 0 and len(loaded) >= cap:
                    break
    return loaded


def evaluate_viterbi_split(
    dev_s: list[tuple[list[str], list[int]]],
    W: np.ndarray,
    B: np.ndarray,
    trans: np.ndarray,
    start_trans: np.ndarray,
    end_trans: np.ndarray,
    word_to_id: dict[str, int],
    V: int,
    loan_outputs: set[str],
    thresholds: list[float],
) -> tuple[dict[int, tuple[float, float, float]], str]:
    tp = [0] * NUM_CLASSES
    fp = [0] * NUM_CLASSES
    fn = [0] * NUM_CLASSES
    for words, labels in dev_s:
        T = len(words)
        emit = np.zeros((T, NUM_CLASSES), dtype=np.float32)
        for i in range(T):
            f = extract_features(words, i, word_to_id, V, loan_outputs)
            sc = B.copy()
            for c_idx, val in f.items():
                sc += W[:, c_idx] * val
            emit[i] = sc
        pred = viterbi_decode(emit, trans, start_trans, end_trans, thresholds)
        for p, y in zip(pred, labels):
            for cls_id in (1, 2, 3):
                if p == cls_id and y == cls_id:
                    tp[cls_id] += 1
                elif p == cls_id and y != cls_id:
                    fp[cls_id] += 1
                elif p != cls_id and y == cls_id:
                    fn[cls_id] += 1
    names = ["NONE", "COMMA", "DARI", "QMARK"]
    res = {}
    parts = []
    for cls_id in (1, 2, 3):
        prec = tp[cls_id] / max(1, tp[cls_id] + fp[cls_id])
        rec = tp[cls_id] / max(1, tp[cls_id] + fn[cls_id])
        f1 = 2 * prec * rec / max(1e-9, prec + rec)
        res[cls_id] = (prec, rec, f1)
        parts.append(f"{names[cls_id]}(th={thresholds[cls_id]:.2f} P={prec:.1%} R={rec:.1%} F1={f1:.1%})")
    return res, "; ".join(parts)


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--corpus-dir", default="/content/bn_corpora")
    ap.add_argument("--youtube-spoken", default=None)
    ap.add_argument("--youtube-spoken-cap", type=int, default=DEFAULT_YOUTUBE_SPOKEN_CAP)
    ap.add_argument("--max-samples", type=int, default=160000)
    ap.add_argument("--crf-epochs", type=int, default=8)
    ap.add_argument("--seed", type=int, default=42)
    args = ap.parse_args()

    rng = random.Random(args.seed)
    cdir = pathlib.Path(args.corpus_dir)
    loan_outputs = load_known_loan_outputs()
    print(f"Loaded {len(loan_outputs)} known Bangla loanword outputs for v2 dense features", flush=True)

    base_samples: list[tuple[list[str], list[int]]] = []
    sources = [
        ("ben_news_2020_300K-sentences.txt", True, 55000),
        ("ben_wikipedia_2021_300K-sentences.txt", True, 40000),
        ("opensub_v2018_bn.txt.gz", False, 65000),
        ("opensub_v2024_bn.txt.gz", False, 65000),
    ]
    for fname, is_tsv, cap in sources:
        p = cdir / fname
        if not p.is_file():
            continue
        loaded = load_punctuated_file(p, is_tsv=is_tsv, cap=cap)
        base_samples.extend(loaded)
        print(f"Loaded {len(loaded)} punctuated sentences from {fname}", flush=True)

    yt_samples: list[tuple[list[str], list[int]]] = []
    if args.youtube_spoken:
        yt_path = pathlib.Path(args.youtube_spoken)
        if not yt_path.is_file():
            raise FileNotFoundError(f"Missing --youtube-spoken file: {yt_path}")
        yt_samples = load_punctuated_file(yt_path, is_tsv=False, cap=args.youtube_spoken_cap)
        print(f"Loaded {len(yt_samples)} punctuated spoken BD sentences from {yt_path}", flush=True)

    rng.shuffle(base_samples)
    selected = base_samples[: args.max_samples] + yt_samples
    rng.shuffle(selected)

    # Split BEFORE synthesizing run-ons so train & dev are 100% disjoint!
    split = int(len(selected) * 0.92)
    train_base, dev_base = selected[:split], selected[split:]

    def make_runons(seq_list, max_pairs):
        out = []
        for i in range(0, min(len(seq_list) - 1, max_pairs * 2), 2):
            w1, l1 = seq_list[i]
            w2, l2 = seq_list[i + 1]
            if len(w1) + len(w2) <= 26:
                out.append((w1 + w2, l1 + l2))
        return out

    train_s = train_base + make_runons(train_base, 35000)
    dev_s = dev_base + make_runons(dev_base, 3000)
    rng.shuffle(train_s)
    print(f"Disjoint RBPN v2 split: train={len(train_s)}, dev={len(dev_s)}", flush=True)

    # Select top-MAX_VOCAB words from train_s ONLY, sorted strictly in UTF-8 unsigned byte order!
    wfreq: Counter[str] = Counter()
    for words, labels in train_s:
        for i, w in enumerate(words):
            wfreq[w] += 3 if labels[i] > 0 else 1
            if i + 1 < len(words) and labels[i] > 0:
                wfreq[words[i + 1]] += 2
            if i > 0 and labels[i] > 0:
                wfreq[words[i - 1]] += 2
    vocab = sorted([w for w, _ in wfreq.most_common(MAX_VOCAB)], key=lambda s: s.encode("utf-8"))
    word_to_id = {w: i for i, w in enumerate(vocab)}
    V = len(vocab)
    n_feats = 5 * V + NUM_SUFFIX_BUCKETS + NUM_DENSE

    rows, cols, vals, y_list = [], [], [], []
    seq_meta: list[tuple[int, int]] = []
    row_id = 0
    trans_counts = np.ones((NUM_CLASSES, NUM_CLASSES), dtype=np.float64)
    start_counts = np.ones(NUM_CLASSES, dtype=np.float64)
    end_counts = np.ones(NUM_CLASSES, dtype=np.float64)
    for words, labels in train_s:
        T = len(words)
        seq_meta.append((row_id, T))
        start_counts[labels[0]] += 1.0
        end_counts[labels[-1]] += 1.0
        for i in range(T):
            f = extract_features(words, i, word_to_id, V, loan_outputs)
            for c, v in f.items():
                rows.append(row_id)
                cols.append(c)
                vals.append(v)
            y_list.append(labels[i])
            if i > 0:
                trans_counts[labels[i - 1], labels[i]] += 1.0
            row_id += 1

    X_train = csr_matrix((vals, (rows, cols)), shape=(row_id, n_feats), dtype=np.float32)
    y_train = np.array(y_list, dtype=np.int32)
    print(f"Warm-starting RBPN v2 emissions on {row_id} tokens x {n_feats} features...", flush=True)
    clf = LogisticRegression(C=0.5, max_iter=350, solver="lbfgs")
    clf.fit(X_train, y_train)
    W = clf.coef_.astype(np.float32)       # (4, n_feats)
    B = clf.intercept_.astype(np.float32)  # (4,)

    trans = np.log(trans_counts / trans_counts.sum(axis=1, keepdims=True)).astype(np.float32)
    start_trans = np.log(start_counts / start_counts.sum()).astype(np.float32)
    end_trans = np.log(end_counts / end_counts.sum()).astype(np.float32)
    end_trans[1] = -8.0  # Comma never ends an utterance

    # True 4-State Linear-Chain CRF optimization on T4 GPU via PyTorch!
    import torch
    import torch.nn as nn

    device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
    print(f"Training true 4-State Linear-Chain Viterbi CRF on {device} ({args.crf_epochs} epochs)...", flush=True)

    w_param = nn.Parameter(torch.tensor(W.T, dtype=torch.float32, device=device))  # (n_feats, 4)
    b_param = nn.Parameter(torch.tensor(B, dtype=torch.float32, device=device))
    t_param = nn.Parameter(torch.tensor(trans, dtype=torch.float32, device=device))
    st_param = nn.Parameter(torch.tensor(start_trans, dtype=torch.float32, device=device))
    en_param = nn.Parameter(torch.tensor(end_trans, dtype=torch.float32, device=device))

    opt = torch.optim.AdamW([
        {"params": [w_param, b_param], "lr": 1.2e-2, "weight_decay": 2e-4},
        {"params": [t_param, st_param, en_param], "lr": 2.5e-2, "weight_decay": 1e-3},
    ])
    sched = torch.optim.lr_scheduler.CosineAnnealingLR(opt, T_max=max(1, args.crf_epochs))

    by_len: dict[int, list[int]] = {}
    for off, T in seq_meta:
        by_len.setdefault(T, []).append(off)

    for ep in range(args.crf_epochs):
        tot_loss = 0.0
        tot_seqs = 0
        lkeys = list(by_len.keys())
        rng.shuffle(lkeys)
        for T in lkeys:
            offs = by_len[T]
            rng.shuffle(offs)
            for b0 in range(0, len(offs), 384):
                chunk = offs[b0 : b0 + 384]
                Bsz = len(chunk)
                row_ids = np.empty(Bsz * T, dtype=np.int64)
                y_batch = np.empty((Bsz, T), dtype=np.int64)
                for bi_idx, off in enumerate(chunk):
                    row_ids[bi_idx * T : (bi_idx + 1) * T] = np.arange(off, off + T)
                    y_batch[bi_idx] = y_train[off : off + T]

                sub_X = X_train[row_ids].tocoo()
                sp_idx = torch.tensor(np.vstack((sub_X.row, sub_X.col)), dtype=torch.long, device=device)
                sp_val = torch.tensor(sub_X.data, dtype=torch.float32, device=device)
                sp_mat = torch.sparse_coo_tensor(sp_idx, sp_val, size=(Bsz * T, n_feats), device=device)
                y_t = torch.tensor(y_batch, dtype=torch.long, device=device)

                opt.zero_grad(set_to_none=True)
                emit = (torch.sparse.mm(sp_mat, w_param) + b_param).view(Bsz, T, NUM_CLASSES)
                # Mask comma at utterance end cleanly
                end_mask = torch.zeros((1, 1, NUM_CLASSES), dtype=torch.float32, device=device)
                end_mask[0, 0, 1] = -20.0
                emit = emit.clone()
                emit[:, -1:, :] = emit[:, -1:, :] + end_mask

                gold_emit = emit.gather(2, y_t.unsqueeze(2)).squeeze(2).sum(dim=1)
                gold_trans = (
                    st_param[y_t[:, 0]]
                    + t_param[y_t[:, :-1], y_t[:, 1:]].sum(dim=1)
                    + en_param[y_t[:, -1]]
                )
                gold_score = gold_emit + gold_trans

                alpha = emit[:, 0, :] + st_param.unsqueeze(0)
                for step in range(1, T):
                    scores = alpha.unsqueeze(2) + t_param.unsqueeze(0) + emit[:, step, :].unsqueeze(1)
                    alpha = torch.logsumexp(scores, dim=1)
                log_z = torch.logsumexp(alpha + en_param.unsqueeze(0), dim=1)
                loss = (log_z - gold_score).mean()
                loss.backward()
                torch.nn.utils.clip_grad_norm_([w_param, b_param, t_param, st_param, en_param], 5.0)
                opt.step()
                tot_loss += float(loss.item()) * Bsz
                tot_seqs += Bsz
        sched.step()
        print(f"  RBPN v2 CRF epoch {ep + 1}/{args.crf_epochs}: avg_nll={tot_loss / max(1, tot_seqs):.4f}", flush=True)

    W = w_param.detach().cpu().numpy().T.astype(np.float32)  # (4, n_feats)
    B = b_param.detach().cpu().numpy().astype(np.float32)
    trans = t_param.detach().cpu().numpy().astype(np.float32)
    start_trans = st_param.detach().cpu().numpy().astype(np.float32)
    end_trans = en_param.detach().cpu().numpy().astype(np.float32)

    # Calibrate precision-safe post-Viterbi floors on dev subset (6,000 seqs for fast exact tuning)
    tune_dev = dev_s[:6000]
    res0, msg0 = evaluate_viterbi_split(
        tune_dev, W, B, trans, start_trans, end_trans, word_to_id, V, loan_outputs, [0.0, 0.0, 0.0, 0.0]
    )
    print(f"Pure Viterbi MAP (th=0): {msg0}", flush=True)

    # Gently raise per-class floor ONLY if precision is below target (0.86 COMMA, 0.88 DARI, 0.86 QMARK)
    thresholds = [0.0, 0.0, 0.0, 0.0]
    for cls_id, target_p in [(1, 0.86), (2, 0.88), (3, 0.86)]:
        if res0[cls_id][0] >= target_p:
            continue
        for th in (0.40, 0.48, 0.54, 0.60, 0.65, 0.70):
            cand = list(thresholds)
            cand[cls_id] = th
            r_c, _ = evaluate_viterbi_split(
                tune_dev[:2500], W, B, trans, start_trans, end_trans, word_to_id, V, loan_outputs, cand
            )
            thresholds[cls_id] = th
            if r_c[cls_id][0] >= target_p:
                break

    final_res, final_metrics = evaluate_viterbi_split(
        tune_dev, W, B, trans, start_trans, end_trans, word_to_id, V, loan_outputs, thresholds
    )
    print(f"FINAL RBPN v2 Viterbi CRF DEV: {final_metrics}", flush=True)

    # Sanity probes on natural unpunctuated Bangla utterances!
    print("=== RBPN v2 AUTO-PUNCTUATION PROBES ===")
    probes = [
        "তুমি কখন আসবে আমি অপেক্ষা করছি",
        "আমি কালকে অফিসে যাবো কিন্তু বৃষ্টি হলে যাবো না",
        "তোমার নাম কি",
        "আজকে অনেক গরম পড়েছে তাই বাইরে যাবো না",
        "এটা কি ঠিকভাবে কাজ করছে",
        "আমি এখন ঢাকা থেকে কথা বলছি",
    ]
    pchar = ["", ",", "।", "?"]
    for s in probes:
        ws = s.split()
        em = np.zeros((len(ws), NUM_CLASSES), dtype=np.float32)
        for i in range(len(ws)):
            sc = B.copy()
            for c_idx, val in extract_features(ws, i, word_to_id, V, loan_outputs).items():
                sc += W[:, c_idx] * val
            em[i] = sc
        st = viterbi_decode(em, trans, start_trans, end_trans, thresholds)
        out = " ".join(w + pchar[p] for w, p in zip(ws, st))
        print(f"  {s}  ->  {out}")

    curr_w = W[:, :V]
    prev_w = W[:, V : 2 * V]
    next_w = W[:, 2 * V : 3 * V]
    prev2_w = W[:, 3 * V : 4 * V]
    next2_w = W[:, 4 * V : 5 * V]
    suf_w = W[:, 5 * V : 5 * V + NUM_SUFFIX_BUCKETS]
    dense_w = W[:, 5 * V + NUM_SUFFIX_BUCKETS :]

    raw_blob = pack_blob_v2(
        vocab, curr_w, prev_w, next_w, prev2_w, next2_w, suf_w, dense_w,
        B, thresholds, start_trans, end_trans, trans,
    )
    gz_blob = gzip.compress(raw_blob, compresslevel=9)
    emit_java(OUT_JAVA, gz_blob, V, final_metrics)
    print(f"WRITTEN {OUT_JAVA.name} (RBPN v2): raw={len(raw_blob)} B, gzip={len(gz_blob)} B", flush=True)


if __name__ == "__main__":
    main()

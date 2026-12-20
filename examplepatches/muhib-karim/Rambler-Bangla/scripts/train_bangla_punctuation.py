#!/usr/bin/env python3
"""Trains Rambler Bangla's Pure-Java 4-State Bangla Auto-Punctuation Linear-Chain Viterbi CRF (RBPN v2)."""
from __future__ import annotations

import argparse, pathlib, random, re, struct, sys
from collections import Counter
from typing import TYPE_CHECKING
if TYPE_CHECKING:
    import numpy as np

_HERE = str(pathlib.Path(__file__).resolve().parent)
if _HERE not in sys.path: sys.path.insert(0, _HERE)

from ml_java_emit import (  # noqa: E402
    BN_WORD_RE, JAVA_DIR, b64_chunks, build_crf_dataset, emit_java_data_class, fnv1a_32_bytes,
    gzip_bytes, load_tsv_java_chunks, nfc, open_text_maybe_gz, q8_quantize, train_linear_crf_torch,
)

OUT_JAVA, LOAN_TABLE_JAVA = JAVA_DIR / "GboardRamblerPunctuationData.java", JAVA_DIR / "GboardRamblerLoanTableData.java"
MAGIC, VERSION, NUM_CLASSES, NUM_SUFFIX_BUCKETS, MAX_VOCAB, NUM_DENSE, DEFAULT_YOUTUBE_SPOKEN_CAP = b"RBPN", 2, 4, 1024, 3584, 32, 90000
LATIN_ALNUM_RE, NUM_CLOCK_RE = re.compile(r"^[A-Za-z][A-Za-z0-9'.-]*$"), re.compile(r"^[0-9\u09E6-\u09EF]+([.:][0-9\u09E6-\u09EF]+)*%?$")
TOKEN_SPLIT_RE = re.compile(r"([\u0980-\u09FF\u200C\u200D]+|[A-Za-z][A-Za-z0-9'.-]*|[0-9\u09E6-\u09EF]+(?:[.:][0-9\u09E6-\u09EF]+)*%?|[,\u0964?!])")
INTERROGATIVES = frozenset("কি কী কেন কোথায় কোথা কবে কখন কেমন কত কতগুলো কতটা কোন কোনটা কোনটি কোনগুলো কে কারা কাকে কার কাদের কিসে কিভাবে কীভাবে কিরকম কীরকম নাকি কিনা".split())
CLAUSE_STARTERS = frozenset("কিন্তু তবে তাহলে তাই কারণ যদি অথবা যাইহোক আসলে তারপর তারপরে এরপর অবশ্য নতুবা নাহলে এছাড়া তাছাড়া যেহেতু যদিও বরং সুতরাং".split())
END_COPULAS = frozenset("না নি নেই নাই নয় আছে আছি আছো আছেন হয় হবে ছিল ছিলো".split())
NEXT_CLAUSE_PRONOUNS = frozenset("আমি তুমি আপনি সে আমরা তোমরা তারা এটা ওটা আমার তোমার".split())
END_QUESTION_WORDS = frozenset("না নাকি কেন কোথায় কবে কখন কেমন কত কি কী".split())
FINITE_VERB_SUFFIXES = tuple("লাম লেন লো লি ছি ছো ছে ছেন ছিলাম ছিল ছিলো ছিলেন বো বে বেন বা বি তাম তো তেন তেছি তেছে তেছো তেছেন েছি েছে েছো েছেন েছিলাম েছিল েছিলো েছিলেন".split())

def fnv1a_32_utf8(s: str) -> int: return fnv1a_32_bytes(s.encode("utf-8"))
def suffix_buckets(word: str) -> list[int]: return [fnv1a_32_utf8(word[-n:]) % NUM_SUFFIX_BUCKETS for n in (2, 3, 4) if len(word) >= n]
def load_known_loan_outputs() -> set[str]:
    try: return {bn for _, v in load_tsv_java_chunks(LOAN_TABLE_JAVA) if (bn := nfc(v.strip()))}
    except Exception: return set()

def parse_punctuated_line(line: str) -> tuple[list[str], list[int]] | None:
    if not (10 <= len(line := nfc(line.strip())) <= 240): return None
    words, labels, bn_count = [], [], 0
    for p in TOKEN_SPLIT_RE.findall(line):
        if p in (",", "।", "?", "!"):
            if words: labels[-1] = 1 if p == "," else (3 if p == "?" else 2)
        else: words.append(p); labels.append(0); bn_count += bool(BN_WORD_RE.match(p))
    return (words, labels) if (3 <= len(words) <= 30 and bn_count >= 3 and labels[-1] in (2, 3)) else None

def extract_features(words: list[str], idx: int, word_to_id: dict[str, int], V: int, loan_outputs: set[str]) -> dict[int, float]:
    feats, n, w = {}, len(words), words[idx]
    for slot, offset in ((0, 0), (1, -1), (2, 1), (3, -2), (4, 2)):
        if 0 <= (j := idx + offset) < n and (wid := word_to_id.get(words[j])) is not None: feats[slot * V + wid] = 1.0
    sb_base = 5 * V
    for b in suffix_buckets(w): feats[sb_base + b] = feats.get(sb_base + b, 0.0) + 1.0
    d, is_end, nxt = sb_base + NUM_SUFFIX_BUCKETS, idx == n - 1, (words[idx + 1] if idx + 1 < n else None)
    has_wh = any(words[k] in INTERROGATIVES for k in range(max(0, idx - 7), idx + 1))
    finite_v, end_cop = any(w.endswith(s) for s in FINITE_VERB_SUFFIXES), w in END_COPULAS
    is_latin, is_num = bool(LATIN_ALNUM_RE.match(w)), bool(NUM_CLOCK_RE.match(w))
    is_loan = not is_latin and not is_num and bool(BN_WORD_RE.match(w)) and w in loan_outputs
    for off, cond, val in (
        (0, is_end, 1.0), (1, idx == 0, 1.0), (2, idx >= 3, 1.0), (3, idx >= 6, 1.0), (4, n - 1 - idx >= 2, 1.0), (5, n - 1 - idx >= 4, 1.0),
        (6, w in INTERROGATIVES, 1.0), (7, nxt in INTERROGATIVES, 1.0), (8, nxt in CLAUSE_STARTERS, 1.5), (9, w in CLAUSE_STARTERS, 1.0),
        (10, has_wh, 1.0), (11, has_wh and is_end, 2.0), (12, not has_wh and is_end, 2.0), (13, end_cop, 1.2), (14, finite_v, 1.2),
        (15, (end_cop or finite_v) and nxt in NEXT_CLAUSE_PRONOUNS, 1.5), (16, w in ("নাকি", "কিনা", "কি", "কী"), 1.5), (17, w.endswith(("লে", "য়ে", "তে")), 1.0),
        (18, nxt in ("তাহলে", "তবে", "কিন্তু", "তাই", "কারণ"), 1.5), (19, is_end and n <= 4, 1.0), (20, idx > 0 and words[idx - 1] in INTERROGATIVES, 1.0),
        (21, idx >= 2 and words[idx - 2] in INTERROGATIVES, 1.0), (22, w.endswith("ে") and not finite_v, 0.8), (23, is_end and w in END_QUESTION_WORDS, 1.5),
        (24, is_latin, 1.0), (25, is_num, 1.0), (26, is_loan, 1.0), (27, nxt is not None and bool(LATIN_ALNUM_RE.match(nxt)), 1.0),
        (28, idx > 0 and words[idx - 1] in CLAUSE_STARTERS, 1.0), (29, is_end and idx > 0 and words[idx - 1] in INTERROGATIVES, 1.5),
        (30, is_end and (is_latin or is_num or is_loan), 1.5), (31, idx >= 10, 1.0),
    ):
        if cond: feats[d + off] = val
    return feats

def viterbi_decode(emit: np.ndarray, trans: np.ndarray, start_trans: np.ndarray, end_trans: np.ndarray, thresholds: list[float] | None = None) -> list[int]:
    import numpy as np
    T, em = emit.shape[0], emit.copy(); em[T - 1, 1] = -1e9
    dp, bp = np.full((T, NUM_CLASSES), -1e9, dtype=np.float32), np.zeros((T, NUM_CLASSES), dtype=np.int32)
    dp[0] = np.where(em[0] <= -1e8, -1e9, start_trans + em[0])
    for t in range(1, T):
        for curr in range(NUM_CLASSES):
            if em[t, curr] > -1e8:
                cand = dp[t - 1] + trans[:, curr] + em[t, curr]; dp[t, curr], bp[t, curr] = cand[b := int(np.argmax(cand))], b
    states = [0] * T; states[T - 1] = int(np.argmax(dp[T - 1] + end_trans))
    for t in range(T - 2, -1, -1): states[t] = int(bp[t + 1, states[t + 1]])
    out, last_p = [0] * T, -1
    for t, st in enumerate(states):
        if st == 0 or (t != T - 1 and last_p >= 0 and t - last_p < 2): continue
        if thresholds and thresholds[st] > 0.0:
            ex = np.exp(emit[t] - np.max(emit[t]))
            if ex[st] / ex.sum() < thresholds[st]: continue
        out[t], last_p = st, t
    return out

def pack_blob_v2(vocab, curr_w, prev_w, next_w, prev2_w, next2_w, suf_w, dense_w, bias, thresholds, start_trans, end_trans, trans) -> bytes:
    import numpy as np
    scales, qblobs = zip(*(q8_quantize(a) for a in (curr_w, prev_w, next_w, prev2_w, next2_w, suf_w)))
    vocab_utf8 = "\n".join(vocab).encode("utf-8")
    out = bytearray(struct.pack(">4sHHHHIffffff", MAGIC, VERSION, len(vocab), NUM_SUFFIX_BUCKETS, NUM_DENSE, len(vocab_utf8), *scales))
    for vec in (bias, thresholds, start_trans, end_trans, trans.ravel(), dense_w.ravel()): out += np.asarray(vec, dtype=">f4").tobytes()
    return bytes(out + vocab_utf8 + b"".join(qblobs))

def emit_java(out_path: pathlib.Path, gz_bytes: bytes, vocab_count: int, metrics: str) -> None:
    emit_java_data_class(
        out_path, class_name="GboardRamblerPunctuationData",
        doc_lines=["Generated Colab GPU-trained 4-State Linear-Chain Viterbi CRF Bangla Auto-Punctuation weights (RBPN v2).", "",
                   f"<p>Vocab: {vocab_count} (5-word window); Suffix buckets: {NUM_SUFFIX_BUCKETS}; Dense: {NUM_DENSE}; Payload: {len(gz_bytes)} B gzip; {metrics}</p>",
                   "<p>Generated by {@code scripts/train_bangla_punctuation.py}.</p>"],
        constants=[f"static final int VOCAB_COUNT = {vocab_count};", f"static final int SUFFIX_BUCKETS = {NUM_SUFFIX_BUCKETS};"],
        chunk_blocks=[("static String[] modelGzipBase64Chunks() {", b64_chunks(gz_bytes), False)],
    )

def load_punctuated_file(path: pathlib.Path, is_tsv: bool = False, cap: int = 70000):
    loaded = []
    with open_text_maybe_gz(path) as fh:
        for line in fh:
            if (parsed := parse_punctuated_line(line.split("\t", 1)[1] if (is_tsv and "\t" in line) else line)) is not None:
                loaded.append(parsed)
                if cap > 0 and len(loaded) >= cap: break
    return loaded

def evaluate_viterbi_split(dev_s, W, B, trans, start_trans, end_trans, word_to_id, V, loan_outputs, thresholds):
    import numpy as np
    tp, fp, fn = [0] * NUM_CLASSES, [0] * NUM_CLASSES, [0] * NUM_CLASSES
    for words, labels in dev_s:
        emit = np.repeat(B[None, :], len(words), axis=0)
        for i in range(len(words)):
            for c_idx, val in extract_features(words, i, word_to_id, V, loan_outputs).items(): emit[i] += W[:, c_idx] * val
        for p, y in zip(viterbi_decode(emit, trans, start_trans, end_trans, thresholds), labels):
            for c in (1, 2, 3): tp[c] += p == c and y == c; fp[c] += p == c and y != c; fn[c] += p != c and y == c
    res, parts = {}, []
    for c, nm in ((1, "COMMA"), (2, "DARI"), (3, "QMARK")):
        prec, rec = tp[c] / max(1, tp[c] + fp[c]), tp[c] / max(1, tp[c] + fn[c])
        f1 = 2 * prec * rec / max(1e-9, prec + rec); res[c] = (prec, rec, f1); parts.append(f"{nm}(th={thresholds[c]:.2f} P={prec:.1%} R={rec:.1%} F1={f1:.1%})")
    return res, "; ".join(parts)

def main() -> None:
    ap = argparse.ArgumentParser()
    for flag, kw in (("--corpus-dir", {"default": "/content/bn_corpora"}), ("--youtube-spoken", {"default": None}), ("--youtube-spoken-cap", {"type": int, "default": DEFAULT_YOUTUBE_SPOKEN_CAP}),
                     ("--max-samples", {"type": int, "default": 160000}), ("--crf-epochs", {"type": int, "default": 8}), ("--seed", {"type": int, "default": 42})):
        ap.add_argument(flag, **kw)
    args = ap.parse_args()
    import numpy as np
    from sklearn.linear_model import LogisticRegression
    rng, cdir, loan_outputs, base_samples = random.Random(args.seed), pathlib.Path(args.corpus_dir), load_known_loan_outputs(), []
    for fname, is_tsv, cap in (("ben_news_2020_300K-sentences.txt", True, 55000), ("ben_wikipedia_2021_300K-sentences.txt", True, 40000), ("opensub_v2018_bn.txt.gz", False, 65000), ("opensub_v2024_bn.txt.gz", False, 65000)):
        if (p := cdir / fname).is_file(): base_samples.extend(load_punctuated_file(p, is_tsv=is_tsv, cap=cap))
    yt_samples = []
    if args.youtube_spoken:
        if not (yp := pathlib.Path(args.youtube_spoken)).is_file(): raise FileNotFoundError(f"Missing --youtube-spoken file: {yp}")
        yt_samples = load_punctuated_file(yp, is_tsv=False, cap=args.youtube_spoken_cap)
    rng.shuffle(base_samples); selected = base_samples[: args.max_samples] + yt_samples; rng.shuffle(selected); split = int(len(selected) * 0.92); train_base, dev_base = selected[:split], selected[split:]
    make_runons = lambda sl, mp: [(sl[i][0] + sl[i + 1][0], sl[i][1] + sl[i + 1][1]) for i in range(0, min(len(sl) - 1, mp * 2), 2) if len(sl[i][0]) + len(sl[i + 1][0]) <= 26]
    train_s, dev_s = train_base + make_runons(train_base, 35000), dev_base + make_runons(dev_base, 3000); rng.shuffle(train_s)
    wfreq: Counter[str] = Counter()
    for words, labels in train_s:
        for i, w in enumerate(words):
            wfreq[w] += 3 if labels[i] > 0 else 1
            if labels[i] > 0:
                if i + 1 < len(words): wfreq[words[i + 1]] += 2
                if i > 0: wfreq[words[i - 1]] += 2
    vocab = sorted([w for w, _ in wfreq.most_common(MAX_VOCAB)], key=lambda s: s.encode("utf-8")); word_to_id, V = {w: i for i, w in enumerate(vocab)}, len(vocab)
    X_train, y_train, _, by_len, trans_c, start_c, end_c = build_crf_dataset(train_s, lambda w, i: extract_features(w, i, word_to_id, V, loan_outputs), NUM_CLASSES, 5 * V + NUM_SUFFIX_BUCKETS + NUM_DENSE)
    clf = LogisticRegression(C=0.5, max_iter=350, solver="lbfgs").fit(X_train, y_train)
    trans, start_trans, end_trans = np.log(trans_c / trans_c.sum(axis=1, keepdims=True)).astype(np.float32), np.log(start_c / start_c.sum()).astype(np.float32), np.log(end_c / end_c.sum()).astype(np.float32)
    end_trans[1] = -8.0
    W, B, trans, start_trans, end_trans = train_linear_crf_torch(X_train, y_train, by_len, clf.coef_.astype(np.float32), clf.intercept_.astype(np.float32), trans, start_trans, end_trans,
                                                                 epochs=args.crf_epochs, batch_size=384, weighted=False, end_mask_class=1, rng=rng, log_prefix="RBPN v2 CRF")
    tune_dev = dev_s[:6000]; res0, _ = evaluate_viterbi_split(tune_dev, W, B, trans, start_trans, end_trans, word_to_id, V, loan_outputs, [0.0] * 4); thresholds = [0.0] * 4
    for cls_id, target_p in ((1, 0.86), (2, 0.88), (3, 0.86)):
        if res0[cls_id][0] < target_p:
            for th in (0.40, 0.48, 0.54, 0.60, 0.65, 0.70):
                thresholds[cls_id] = th
                if evaluate_viterbi_split(tune_dev[:2500], W, B, trans, start_trans, end_trans, word_to_id, V, loan_outputs, thresholds)[0][cls_id][0] >= target_p: break
    _, final_metrics = evaluate_viterbi_split(tune_dev, W, B, trans, start_trans, end_trans, word_to_id, V, loan_outputs, thresholds)
    print(f"FINAL RBPN v2 Viterbi CRF DEV: {final_metrics}", flush=True)
    raw_blob = pack_blob_v2(vocab, W[:, :V], W[:, V : 2 * V], W[:, 2 * V : 3 * V], W[:, 3 * V : 4 * V], W[:, 4 * V : 5 * V],
                            W[:, 5 * V : 5 * V + NUM_SUFFIX_BUCKETS], W[:, 5 * V + NUM_SUFFIX_BUCKETS :], B, thresholds, start_trans, end_trans, trans)
    emit_java(OUT_JAVA, gz := gzip_bytes(raw_blob), V, final_metrics); print(f"WRITTEN {OUT_JAVA.name} (RBPN v2): raw={len(raw_blob)} B, gzip={len(gz)} B", flush=True)

if __name__ == "__main__":
    main()

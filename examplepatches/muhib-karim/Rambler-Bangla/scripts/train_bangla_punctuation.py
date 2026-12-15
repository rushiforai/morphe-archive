#!/usr/bin/env python3
"""Trains Rambler Bangla's Pure-Java 4-State Bangla Auto-Punctuation Linear-Chain Viterbi CRF
(RBPN v2: {0=NONE, 1=COMMA, 2=DARI, 3=QMARK}) and exports int8 weights to GboardRamblerPunctuationData.java.
"""
from __future__ import annotations

import argparse
from collections import Counter
import pathlib
import random
import re
import struct
import sys

import numpy as np
from scipy.sparse import csr_matrix
from sklearn.linear_model import LogisticRegression

_HERE = str(pathlib.Path(__file__).resolve().parent)
if _HERE not in sys.path:
    sys.path.insert(0, _HERE)

from ml_java_emit import (  # noqa: E402
    BN_WORD_RE, JAVA_DIR, REPO, b64_chunks, emit_java_data_class,
    fnv1a_32_bytes, gzip_bytes, load_tsv_java_chunks, nfc, open_text_maybe_gz,
)

OUT_JAVA, LOAN_TABLE_JAVA = JAVA_DIR / "GboardRamblerPunctuationData.java", JAVA_DIR / "GboardRamblerLoanTableData.java"
MAGIC, VERSION, NUM_CLASSES = b"RBPN", 2, 4
NUM_SUFFIX_BUCKETS, MAX_VOCAB, NUM_DENSE, DEFAULT_YOUTUBE_SPOKEN_CAP = 1024, 3584, 32, 90000

LATIN_ALNUM_RE = re.compile(r"^[A-Za-z][A-Za-z0-9'.-]*$")
NUM_CLOCK_RE = re.compile(r"^[0-9\u09E6-\u09EF]+([.:][0-9\u09E6-\u09EF]+)*%?$")
TOKEN_SPLIT_RE = re.compile(r"([\u0980-\u09FF\u200C\u200D]+|[A-Za-z][A-Za-z0-9'.-]*|[0-9\u09E6-\u09EF]+(?:[.:][0-9\u09E6-\u09EF]+)*%?|[,\u0964?!])")

INTERROGATIVES = frozenset("কি কী কেন কোথায় কোথা কবে কখন কেমন কত কতগুলো কতটা কোন কোনটা কোনটি কোনগুলো কে কারা কাকে কার কাদের কিসে কিভাবে কীভাবে কিরকম কীরকম নাকি কিনা".split())
CLAUSE_STARTERS = frozenset("কিন্তু তবে তাহলে তাই কারণ যদি অথবা যাইহোক আসলে তারপর তারপরে এরপর অবশ্য নতুবা নাহলে এছাড়া তাছাড়া যেহেতু যদিও বরং সুতরাং".split())
END_COPULAS = frozenset("না নি নেই নাই নয় আছে আছি আছো আছেন হয় হবে ছিল ছিলো".split())
NEXT_CLAUSE_PRONOUNS = frozenset("আমি তুমি আপনি সে আমরা তোমরা তারা এটা ওটা আমার তোমার".split())
END_QUESTION_WORDS = frozenset("না নাকি কেন কোথায় কবে কখন কেমন কত কি কী".split())
FINITE_VERB_SUFFIXES = tuple("লাম লেন লো লি ছি ছো ছে ছেন ছিলাম ছিল ছিলো ছিলেন বো বে বেন বা বি তাম তো তেন তেছি তেছে তেছো তেছেন েছি েছে েছো েছেন েছিলাম েছিল েছিলো েছিলেন".split())


def fnv1a_32_utf8(s: str) -> int:
    return fnv1a_32_bytes(s.encode("utf-8"))


def suffix_buckets(word: str) -> list[int]:
    return [fnv1a_32_utf8(word[-n:]) % NUM_SUFFIX_BUCKETS for n in (2, 3, 4) if len(word) >= n]


def load_known_loan_outputs() -> set[str]:
    try:
        return {bn for _, v in load_tsv_java_chunks(LOAN_TABLE_JAVA) if (bn := nfc(v.strip()))}
    except Exception:
        return set()


def parse_punctuated_line(line: str) -> tuple[list[str], list[int]] | None:
    if not (10 <= len(line := nfc(line.strip())) <= 240):
        return None
    words, labels, bn_count = [], [], 0
    for p in TOKEN_SPLIT_RE.findall(line):
        if p in (",", "।", "?", "!"):
            if words:
                labels[-1] = 1 if p == "," else (3 if p == "?" else 2)
        else:
            words.append(p); labels.append(0); bn_count += bool(BN_WORD_RE.match(p))
    return (words, labels) if (3 <= len(words) <= 30 and bn_count >= 3 and labels[-1] in (2, 3)) else None


def extract_features(words: list[str], idx: int, word_to_id: dict[str, int], V: int, loan_outputs: set[str]) -> dict[int, float]:
    """Feature index layout (1:1 exact match with GboardRamblerPunctuation.scorePosition() v2)."""
    feats, n, w = {}, len(words), words[idx]
    for slot, offset in ((0, 0), (1, -1), (2, 1), (3, -2), (4, 2)):
        if 0 <= (j := idx + offset) < n and (wid := word_to_id.get(words[j])) is not None:
            feats[slot * V + wid] = 1.0
    sb_base = 5 * V
    for b in suffix_buckets(w):
        feats[sb_base + b] = feats.get(sb_base + b, 0.0) + 1.0

    d, is_end = sb_base + NUM_SUFFIX_BUCKETS, idx == n - 1
    nxt = words[idx + 1] if idx + 1 < n else None
    has_wh = any(words[k] in INTERROGATIVES for k in range(max(0, idx - 7), idx + 1))
    finite_v, end_cop = any(w.endswith(s) for s in FINITE_VERB_SUFFIXES), w in END_COPULAS
    is_latin, is_num = bool(LATIN_ALNUM_RE.match(w)), bool(NUM_CLOCK_RE.match(w))
    is_loan = not is_latin and not is_num and bool(BN_WORD_RE.match(w)) and w in loan_outputs
    for off, cond, val in (
        (0, is_end, 1.0), (1, idx == 0, 1.0), (2, idx >= 3, 1.0), (3, idx >= 6, 1.0),
        (4, n - 1 - idx >= 2, 1.0), (5, n - 1 - idx >= 4, 1.0), (6, w in INTERROGATIVES, 1.0),
        (7, nxt in INTERROGATIVES, 1.0), (8, nxt in CLAUSE_STARTERS, 1.5), (9, w in CLAUSE_STARTERS, 1.0),
        (10, has_wh, 1.0), (11, has_wh and is_end, 2.0), (12, not has_wh and is_end, 2.0),
        (13, end_cop, 1.2), (14, finite_v, 1.2), (15, (end_cop or finite_v) and nxt in NEXT_CLAUSE_PRONOUNS, 1.5),
        (16, w in ("নাকি", "কিনা", "কি", "কী"), 1.5), (17, w.endswith(("লে", "য়ে", "তে")), 1.0),
        (18, nxt in ("তাহলে", "তবে", "কিন্তু", "তাই", "কারণ"), 1.5), (19, is_end and n <= 4, 1.0),
        (20, idx > 0 and words[idx - 1] in INTERROGATIVES, 1.0), (21, idx >= 2 and words[idx - 2] in INTERROGATIVES, 1.0),
        (22, w.endswith("ে") and not finite_v, 0.8), (23, is_end and w in END_QUESTION_WORDS, 1.5),
        (24, is_latin, 1.0), (25, is_num, 1.0), (26, is_loan, 1.0),
        (27, nxt is not None and bool(LATIN_ALNUM_RE.match(nxt)), 1.0),
        (28, idx > 0 and words[idx - 1] in CLAUSE_STARTERS, 1.0),
        (29, is_end and idx > 0 and words[idx - 1] in INTERROGATIVES, 1.5),
        (30, is_end and (is_latin or is_num or is_loan), 1.5), (31, idx >= 10, 1.0),
    ):
        if cond:
            feats[d + off] = val
    return feats


def viterbi_decode(emit: np.ndarray, trans: np.ndarray, start_trans: np.ndarray, end_trans: np.ndarray, thresholds: list[float] | None = None) -> list[int]:
    """Exact 1:1 mirror of GboardRamblerPunctuation.decodeViterbi()."""
    T, em = emit.shape[0], emit.copy()
    em[T - 1, 1] = -1e9
    dp, bp = np.full((T, NUM_CLASSES), -1e9, dtype=np.float32), np.zeros((T, NUM_CLASSES), dtype=np.int32)
    dp[0] = np.where(em[0] <= -1e8, -1e9, start_trans + em[0])
    for t in range(1, T):
        for curr in range(NUM_CLASSES):
            if em[t, curr] > -1e8:
                cand = dp[t - 1] + trans[:, curr] + em[t, curr]
                dp[t, curr], bp[t, curr] = cand[b := int(np.argmax(cand))], b
    states = [0] * T
    states[T - 1] = int(np.argmax(dp[T - 1] + end_trans))
    for t in range(T - 2, -1, -1):
        states[t] = int(bp[t + 1, states[t + 1]])
    out, last_p = [0] * T, -1
    for t, st in enumerate(states):
        if st == 0 or (t != T - 1 and last_p >= 0 and t - last_p < 2):
            continue
        if thresholds and thresholds[st] > 0.0:
            ex = np.exp(emit[t] - np.max(emit[t]))
            if ex[st] / ex.sum() < thresholds[st]:
                continue
        out[t], last_p = st, t
    return out


def pack_blob_v2(
    vocab: list[str], curr_w: np.ndarray, prev_w: np.ndarray, next_w: np.ndarray,
    prev2_w: np.ndarray, next2_w: np.ndarray, suf_w: np.ndarray, dense_w: np.ndarray,
    bias: np.ndarray, thresholds: list[float], start_trans: np.ndarray, end_trans: np.ndarray, trans: np.ndarray,
) -> bytes:
    def q8(arr: np.ndarray) -> tuple[float, bytes]:
        sc = float(max(1e-6, np.max(np.abs(arr)) / 127.0))
        return sc, np.clip(np.round(arr / sc), -127, 127).astype(np.int8).tobytes()

    scales, qblobs = zip(*(q8(a) for a in (curr_w, prev_w, next_w, prev2_w, next2_w, suf_w)))
    vocab_utf8 = "\n".join(vocab).encode("utf-8")
    out = bytearray(struct.pack(">4sHHHHIffffff", MAGIC, VERSION, len(vocab), NUM_SUFFIX_BUCKETS, NUM_DENSE, len(vocab_utf8), *scales))
    for vec in (bias, thresholds, start_trans, end_trans, trans.ravel(), dense_w.ravel()):
        out += np.asarray(vec, dtype=">f4").tobytes()
    return bytes(out + vocab_utf8 + b"".join(qblobs))


def emit_java(out_path: pathlib.Path, gz_bytes: bytes, vocab_count: int, metrics: str) -> None:
    emit_java_data_class(
        out_path, class_name="GboardRamblerPunctuationData",
        doc_lines=[
            "Generated Colab GPU-trained 4-State Linear-Chain Viterbi CRF Bangla Auto-Punctuation weights (RBPN v2).", "",
            f"<p>Vocab: {vocab_count} (5-word window); Suffix buckets: {NUM_SUFFIX_BUCKETS}; Dense: {NUM_DENSE}; Payload: {len(gz_bytes)} B gzip; {metrics}</p>",
            "<p>Generated by {@code scripts/train_bangla_punctuation.py}.</p>",
        ],
        constants=[f"static final int VOCAB_COUNT = {vocab_count};", f"static final int SUFFIX_BUCKETS = {NUM_SUFFIX_BUCKETS};"],
        chunk_blocks=[("static String[] modelGzipBase64Chunks() {", b64_chunks(gz_bytes), False)],
    )


def load_punctuated_file(path: pathlib.Path, is_tsv: bool = False, cap: int = 70000) -> list[tuple[list[str], list[int]]]:
    loaded: list[tuple[list[str], list[int]]] = []
    with open_text_maybe_gz(path) as fh:
        for line in fh:
            if (parsed := parse_punctuated_line(line.split("\t", 1)[1] if (is_tsv and "\t" in line) else line)) is not None:
                loaded.append(parsed)
                if cap > 0 and len(loaded) >= cap:
                    break
    return loaded


def _score_words(words, W, B, word_to_id, V, loan_outputs) -> np.ndarray:
    emit = np.repeat(B[None, :], len(words), axis=0)
    for i in range(len(words)):
        for c_idx, val in extract_features(words, i, word_to_id, V, loan_outputs).items():
            emit[i] += W[:, c_idx] * val
    return emit


def evaluate_viterbi_split(dev_s, W, B, trans, start_trans, end_trans, word_to_id, V, loan_outputs, thresholds):
    tp, fp, fn = [0] * NUM_CLASSES, [0] * NUM_CLASSES, [0] * NUM_CLASSES
    for words, labels in dev_s:
        for p, y in zip(viterbi_decode(_score_words(words, W, B, word_to_id, V, loan_outputs), trans, start_trans, end_trans, thresholds), labels):
            for c in (1, 2, 3):
                tp[c] += p == c and y == c; fp[c] += p == c and y != c; fn[c] += p != c and y == c
    names, res, parts = ("NONE", "COMMA", "DARI", "QMARK"), {}, []
    for c in (1, 2, 3):
        prec, rec = tp[c] / max(1, tp[c] + fp[c]), tp[c] / max(1, tp[c] + fn[c])
        f1 = 2 * prec * rec / max(1e-9, prec + rec)
        res[c] = (prec, rec, f1)
        parts.append(f"{names[c]}(th={thresholds[c]:.2f} P={prec:.1%} R={rec:.1%} F1={f1:.1%})")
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

    rng, cdir, loan_outputs = random.Random(args.seed), pathlib.Path(args.corpus_dir), load_known_loan_outputs()
    base_samples = []
    for fname, is_tsv, cap in (
        ("ben_news_2020_300K-sentences.txt", True, 55000), ("ben_wikipedia_2021_300K-sentences.txt", True, 40000),
        ("opensub_v2018_bn.txt.gz", False, 65000), ("opensub_v2024_bn.txt.gz", False, 65000),
    ):
        if (p := cdir / fname).is_file():
            base_samples.extend(load_punctuated_file(p, is_tsv=is_tsv, cap=cap))

    yt_samples = []
    if args.youtube_spoken:
        if not (yt_path := pathlib.Path(args.youtube_spoken)).is_file():
            raise FileNotFoundError(f"Missing --youtube-spoken file: {yt_path}")
        yt_samples = load_punctuated_file(yt_path, is_tsv=False, cap=args.youtube_spoken_cap)

    rng.shuffle(base_samples)
    selected = base_samples[: args.max_samples] + yt_samples
    rng.shuffle(selected)
    split = int(len(selected) * 0.92)
    train_base, dev_base = selected[:split], selected[split:]
    make_runons = lambda sl, mp: [(sl[i][0] + sl[i + 1][0], sl[i][1] + sl[i + 1][1]) for i in range(0, min(len(sl) - 1, mp * 2), 2) if len(sl[i][0]) + len(sl[i + 1][0]) <= 26]
    train_s, dev_s = train_base + make_runons(train_base, 35000), dev_base + make_runons(dev_base, 3000)
    rng.shuffle(train_s)

    wfreq: Counter[str] = Counter()
    for words, labels in train_s:
        for i, w in enumerate(words):
            wfreq[w] += 3 if labels[i] > 0 else 1
            if labels[i] > 0:
                if i + 1 < len(words): wfreq[words[i + 1]] += 2
                if i > 0: wfreq[words[i - 1]] += 2
    vocab = sorted([w for w, _ in wfreq.most_common(MAX_VOCAB)], key=lambda s: s.encode("utf-8"))
    word_to_id, V = {w: i for i, w in enumerate(vocab)}, len(vocab)
    n_feats = 5 * V + NUM_SUFFIX_BUCKETS + NUM_DENSE

    rows, cols, vals, y_list, by_len = [], [], [], [], {}
    row_id = 0
    trans_c, start_c, end_c = np.ones((NUM_CLASSES, NUM_CLASSES)), np.ones(NUM_CLASSES), np.ones(NUM_CLASSES)
    for words, labels in train_s:
        by_len.setdefault(len(words), []).append(row_id)
        start_c[labels[0]] += 1.0; end_c[labels[-1]] += 1.0
        for i in range(len(words)):
            for c, v in extract_features(words, i, word_to_id, V, loan_outputs).items():
                rows.append(row_id); cols.append(c); vals.append(v)
            y_list.append(labels[i])
            if i > 0: trans_c[labels[i - 1], labels[i]] += 1.0
            row_id += 1

    X_train, y_train = csr_matrix((vals, (rows, cols)), shape=(row_id, n_feats), dtype=np.float32), np.array(y_list, dtype=np.int32)
    clf = LogisticRegression(C=0.5, max_iter=350, solver="lbfgs").fit(X_train, y_train)
    W, B = clf.coef_.astype(np.float32), clf.intercept_.astype(np.float32)
    trans = np.log(trans_c / trans_c.sum(axis=1, keepdims=True)).astype(np.float32)
    start_trans, end_trans = np.log(start_c / start_c.sum()).astype(np.float32), np.log(end_c / end_c.sum()).astype(np.float32)
    end_trans[1] = -8.0

    import torch
    import torch.nn as nn

    device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
    w_p, b_p, t_p, st_p, en_p = (nn.Parameter(torch.tensor(a, dtype=torch.float32, device=device)) for a in (W.T, B, trans, start_trans, end_trans))
    opt = torch.optim.AdamW([{"params": [w_p, b_p], "lr": 1.2e-2, "weight_decay": 2e-4}, {"params": [t_p, st_p, en_p], "lr": 2.5e-2, "weight_decay": 1e-3}])
    sched = torch.optim.lr_scheduler.CosineAnnealingLR(opt, T_max=max(1, args.crf_epochs))
    end_mask = torch.zeros((1, 1, NUM_CLASSES), dtype=torch.float32, device=device); end_mask[0, 0, 1] = -20.0

    for ep in range(args.crf_epochs):
        tot_loss, tot_seqs, lkeys = 0.0, 0, list(by_len)
        rng.shuffle(lkeys)
        for T in lkeys:
            offs = by_len[T]; rng.shuffle(offs)
            for b0 in range(0, len(offs), 384):
                chunk = offs[b0 : b0 + 384]; Bsz = len(chunk)
                sub_X = X_train[np.concatenate([np.arange(o, o + T, dtype=np.int64) for o in chunk])].tocoo()
                sp_mat = torch.sparse_coo_tensor(torch.tensor(np.vstack((sub_X.row, sub_X.col)), dtype=torch.long, device=device), torch.tensor(sub_X.data, dtype=torch.float32, device=device), size=(Bsz * T, n_feats), device=device)
                y_t = torch.tensor(np.stack([y_train[o : o + T] for o in chunk]).astype(np.int64), dtype=torch.long, device=device)
                opt.zero_grad(set_to_none=True)
                emit = (torch.sparse.mm(sp_mat, w_p) + b_p).view(Bsz, T, NUM_CLASSES).clone()
                emit[:, -1:, :] = emit[:, -1:, :] + end_mask
                gold = emit.gather(2, y_t.unsqueeze(2)).squeeze(2).sum(dim=1) + st_p[y_t[:, 0]] + t_p[y_t[:, :-1], y_t[:, 1:]].sum(dim=1) + en_p[y_t[:, -1]]
                alpha = emit[:, 0, :] + st_p.unsqueeze(0)
                for step in range(1, T):
                    alpha = torch.logsumexp(alpha.unsqueeze(2) + t_p.unsqueeze(0) + emit[:, step, :].unsqueeze(1), dim=1)
                loss = (torch.logsumexp(alpha + en_p.unsqueeze(0), dim=1) - gold).mean()
                loss.backward()
                torch.nn.utils.clip_grad_norm_([w_p, b_p, t_p, st_p, en_p], 5.0)
                opt.step()
                tot_loss += float(loss.item()) * Bsz; tot_seqs += Bsz
        sched.step()
        print(f"  RBPN v2 CRF epoch {ep + 1}/{args.crf_epochs}: avg_nll={tot_loss / max(1, tot_seqs):.4f}", flush=True)

    W, B = w_p.detach().cpu().numpy().T.astype(np.float32), b_p.detach().cpu().numpy().astype(np.float32)
    trans, start_trans, end_trans = (p.detach().cpu().numpy().astype(np.float32) for p in (t_p, st_p, en_p))
    tune_dev = dev_s[:6000]
    res0, _ = evaluate_viterbi_split(tune_dev, W, B, trans, start_trans, end_trans, word_to_id, V, loan_outputs, [0.0] * 4)
    thresholds = [0.0] * 4
    for cls_id, target_p in ((1, 0.86), (2, 0.88), (3, 0.86)):
        if res0[cls_id][0] >= target_p:
            continue
        for th in (0.40, 0.48, 0.54, 0.60, 0.65, 0.70):
            thresholds[cls_id] = th
            if evaluate_viterbi_split(tune_dev[:2500], W, B, trans, start_trans, end_trans, word_to_id, V, loan_outputs, thresholds)[0][cls_id][0] >= target_p:
                break
    _, final_metrics = evaluate_viterbi_split(tune_dev, W, B, trans, start_trans, end_trans, word_to_id, V, loan_outputs, thresholds)
    print(f"FINAL RBPN v2 Viterbi CRF DEV: {final_metrics}", flush=True)

    raw_blob = pack_blob_v2(
        vocab, W[:, :V], W[:, V : 2 * V], W[:, 2 * V : 3 * V], W[:, 3 * V : 4 * V],
        W[:, 4 * V : 5 * V], W[:, 5 * V : 5 * V + NUM_SUFFIX_BUCKETS], W[:, 5 * V + NUM_SUFFIX_BUCKETS :],
        B, thresholds, start_trans, end_trans, trans,
    )
    emit_java(OUT_JAVA, gz := gzip_bytes(raw_blob), V, final_metrics)
    print(f"WRITTEN {OUT_JAVA.name} (RBPN v2): raw={len(raw_blob)} B, gzip={len(gz)} B", flush=True)


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Trains Rambler Bangla's Pure-Java Linear-Chain Viterbi Code-Switch Tagger (BN vs EN, RBCS v2)
and exports compact int8 weights to GboardRamblerCodeSwitchData.java.
"""
from __future__ import annotations

import argparse
from collections import Counter
import gzip
import json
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
    BN_WORD_RE as BN_SCRIPT_RE, JAVA_DIR, REPO, b64_chunks,
    emit_java_data_class, fnv1a_32_bytes, gzip_bytes, load_english_words_java,
    load_tier1_banglish_java, load_tsv_java_chunks, nfc, open_text_maybe_gz,
)

OUT_JAVA, BANGLISH_JAVA = JAVA_DIR / "GboardRamblerCodeSwitchData.java", JAVA_DIR / "GboardRamblerBanglishData.java"
TIER1_JAVA, ENG_JAVA = JAVA_DIR / "GboardRamblerTier1.java", JAVA_DIR / "GboardRamblerEnglishWords.java"
MAGIC, VERSION, NUM_CHAR_BUCKETS, MAX_LEX_ENTRIES, YOUTUBE_CODEMIX_WEIGHT = b"RBCS", 2, 8192, 1500, 3.5
WORD_RE, MIXED_TOK_RE = re.compile(r"[A-Za-z][A-Za-z']*"), re.compile(r"[\u0980-\u09FF\u200C\u200D]+|[A-Za-z][A-Za-z']*")

COLLISION_WORDS = (
    "hat hole sale hate to or are age pore more bar tar jar car man din por mon nam goto mas dal dan gan kan pan "
    "ram jam dam kam rate jane bose dine sore bare name nite mane bole fire take mile bon mama tin char ek ba niche "
    "jay pa rod at sob dom jan jon mal nie ore sal sar tal kor mor dor jor bor kom jom kobe tor ora era rag ken asi "
    "ber dar dei doi hai hay kara mana mere pete sara ses soho uni val se re ra moto er ta ki na ar ante"
).split()

CURATED_MIXED_EXAMPLES = [
    [(t, int(y)) for item in spec.split() for t, y in (item.rsplit("/", 1),)]
    for spec in (
        "ami/1 ekta/1 black/0 hat/0 dekhi/1", "ami/1 ekta/1 red/0 hat/0 kinbo/1",
        "amar/1 black/0 hole/0 video/0 bhalo/1 lage/1", "ami/1 black/0 hole/0 niye/1 porchi/1",
        "ami/1 sale/0 korbo/1", "ajke/1 big/0 sale/0 cholche/1", "flash/0 sale/0 shuru/1 hoyeche/1",
        "status/0 bar/0 hide/0 koro/1", "search/0 bar/0 kaj/1 korche/1 na/1", "nav/0 bar/0 fix/0 korte/1 hobe/1",
        "tar/0 file/0 extract/0 koro/1", "jar/0 file/0 build/0 hoyeche/1", "heart/0 rate/0 check/0 koro/1",
        "frame/0 rate/0 onek/1 kom/1", "exchange/0 rate/0 koto/1", "file/0 name/0 change/0 koro/1",
        "user/0 name/0 vule/1 gechi/1", "domain/0 name/0 register/0 korbo/1", "on/0 fire/0 lagche/1",
        "fire/0 alarm/0 bajche/1", "take/0 care/0 koro/1", "take/0 a/0 break/0", "my/0 age/0 is/0 twenty/0",
        "skin/0 pore/0 clean/0 koro/1", "no/0 more/0 bugs/0", "read/0 more/0 click/0 koro/1", "one/0 mile/0 dure/1",
        "bare/0 metal/0 server/0 chalabo/1", "sore/0 throat/0 hoyeche/1", "fine/0 dine/0 restaurant/0 jabo/1",
        "i/0 hate/0 waiting/0", "i/0 want/0 to/0 go/0", "yes/0 or/0 no/0", "how/0 are/0 you/0",
        "new/0 dark/0 mode/0 update/0 test/0 korbo/1", "ami/1 new/0 dark/0 mode/0 update/0 test/0 korbo/1",
        "amar/1 phone/0 er/1 battery/0 low/0", "tiktok/0 ar/1 discord/0 check/0 korbo/1",
        "amar/1 hate/1 time/0 nai/1", "tomar/1 hat/1 dhao/1", "amar/1 hat/1 byatha/1 korche/1",
        "ami/1 goto/1 week/0 new/0 feature/0 deploy/0 korbo/1", "goto/1 kal/1 meeting/0 chilo/1",
        "ami/1 to/1 jabo/1", "tumi/1 to/1 janona/1", "or/1 nam/1 ki/1", "or/1 basha/1 kothay/1",
        "are/1 bhai/1 ki/1 obostha/1", "ekta/1 bar/1 dekho/1", "age/1 bolo/1 ki/1 hoyeche/1",
        "pore/1 kotha/1 bolbo/1", "tar/1 nam/1 rahim/1", "jar/1 kache/1 taka/1 ache/1",
        "rate/1 ghum/1 asche/1 na/1", "ami/1 bose/1 achi/1", "dine/1 onek/1 kaj/1 thake/1",
        "sore/1 jao/1 ekhan/1 theke/1", "er/1 mane/1 ki/1", "se/1 bole/1 gelo/1", "amra/1 fire/1 asbo/1",
        "cholo/1 mile/1 kaj/1 kori/1", "tumi/1 ashle/1 bhalo/1 hole/1", "bhalo/1 hole/1 janio/1",
        "ek/1 din/1 por/1 dekha/1 hobe/1", "ei/1 mas/1 er/1 sheshe/1", "bhat/1 dal/1 khabo/1",
        "ekta/1 gan/1 shuno/1", "taka/1 dam/1 beshi/1", "amar/1 mon/1 bhalo/1 nei/1",
        "tomar/1 bon/1 kemon/1 ache/1", "ami/1 take/1 chinte/1 parini/1", "take/1 bolo/1 ashte/1",
        "ami/1 nite/1 parbo/1 na/1",
    )
]
_CORE_BANGLISH_MARKERS = frozenset(
    "ami amar tumi tomar amra amader tara tader apni apnar bhai apu ekta ekhon ajke kalke kintu tahole karon jonno "
    "theke sathe moddhe bhalo valo korbo korchi korche koro bolo dekhi dekho jabo ashbo parbo hoyeche chilo ache nai nei shobai kichu onek beshi ektu".split()
)
_EN_BRAND_OOV = frozenset("youtube colab gemini chatgpt github whatsapp facebook instagram tiktok discord linkedin android gboard podcast podcasts bkash nagad foodpanda".split())
_BN_ROMAN_FALLBACK = dict(p.split(":") for p in (
    "অ:o আ:a ই:i ঈ:i উ:u ঊ:u ঋ:ri এ:e ঐ:oi ও:o ঔ:ou ক:k খ:kh গ:g ঘ:gh ঙ:ng চ:ch ছ:chh জ:j ঝ:jh ঞ:n ট:t ঠ:th "
    "ড:d ঢ:dh ণ:n ত:t থ:th দ:d ধ:dh ন:n প:p ফ:ph ব:b ভ:bh ম:m য:j র:r ল:l শ:sh ষ:sh স:s হ:h ড়:r ঢ়:r য়:y ৎ:t "
    "ং:ng ঃ:h া:a ি:i ী:i ু:u ূ:u ৃ:ri ে:e ৈ:oi ো:o ৌ:ou"
).split())
_BN_NUKTA_PAIRS = {"\u09a1\u09bc": "r", "\u09a2\u09bc": "r", "\u09af\u09bc": "y"}
_EN_LEFT_MODIFIERS = frozenset(
    "the a an my your his her our their this that no any some more big small new old black white red blue green dark "
    "light status search nav tool file user domain heart frame exchange flash skin bare sore fine one two very so on "
    "in at of want need have going trying used how what why".split()
)
_EN_RIGHT_HEADS = frozenset(
    "file files bar mode rate name care alarm metal throat restaurant video videos app update test bugs options you "
    "we they is are was were go be do have get make work no yes not".split()
)


def fnv1a_32(s: str) -> int:
    return fnv1a_32_bytes(bytes(ord(ch) & 0xFF for ch in s))


def load_banglish_words() -> set[str]:
    return {w for k, _ in load_tsv_java_chunks(BANGLISH_JAVA) if (w := k.strip().lower()).isalpha() and 2 <= len(w) <= 20}


def load_tier1_banglish() -> dict[str, str]:
    return load_tier1_banglish_java(TIER1_JAVA, min_len=2, max_len=20)


def load_bn_to_roman_map(en_set: set[str]) -> dict[str, str]:
    bn_to_rom: dict[str, str] = {}
    for rom, bn in list(load_tier1_banglish().items()) + [(k.strip().lower(), nfc(v.strip())) for k, v in load_tsv_java_chunks(BANGLISH_JAVA)]:
        if rom.isalpha() and 2 <= len(rom) <= 20 and bn:
            if (prev := bn_to_rom.get(bn)) is None or (prev in en_set and rom not in en_set):
                bn_to_rom[bn] = rom
    return bn_to_rom


def _romanize_bn_fallback(word: str) -> str:
    norm, parts, i = nfc(word), [], 0
    while i < len(norm):
        if (pair := norm[i : i + 2]) in _BN_NUKTA_PAIRS:
            parts.append(_BN_NUKTA_PAIRS[pair]); i += 2
        else:
            parts.append(_BN_ROMAN_FALLBACK.get(norm[i], "")); i += 1
    return "".join(parts)[:20] or "bn"


def _parse_cm_label(val) -> int | None:
    if isinstance(val, bool) or (isinstance(val, int) and val in (0, 1)):
        return int(val)
    if isinstance(val, str):
        lo = val.strip().lower()
        return 0 if lo in ("0", "en", "eng", "english") else (1 if lo in ("1", "bn", "ben", "bangla", "bengali", "banglish") else None)
    return None


def load_youtube_codemix(path: pathlib.Path, en_set: set[str], bn_set: set[str], coll_set: set[str], bn_to_roman: dict[str, str], max_lines: int = 50000) -> list[tuple[list[str], list[int]]]:
    sequences: list[tuple[list[str], list[int]]] = []
    bn_all = bn_set | _CORE_BANGLISH_MARKERS | set(bn_to_roman.values())

    def _add_labeled(raw_pairs):
        toks, labs = [], []
        for rt, rl in raw_pairs:
            if (y := _parse_cm_label(rl)) is None or not isinstance(rt, str):
                continue
            rt_nfc = nfc(rt.strip())
            if BN_SCRIPT_RE.match(rt_nfc):
                toks.append(bn_to_roman.get(rt_nfc) or _romanize_bn_fallback(rt_nfc)); labs.append(1)
            elif (m := WORD_RE.search(rt_nfc.lower())):
                toks.append(m.group(0)); labs.append(y)
        if 2 <= len(toks) <= 24:
            sequences.append((toks, labs))

    with open_text_maybe_gz(path) as fh:
        for raw_line in fh:
            if len(sequences) >= max_lines:
                break
            if not (line := raw_line.strip()):
                continue
            if line.startswith("{"):
                try:
                    obj = json.loads(line)
                except ValueError:
                    continue
                if not isinstance(obj, dict):
                    continue
            else:
                obj = {"text": line}

            if isinstance(obj.get("tokens"), list) and isinstance(obj.get("labels"), list) and len(obj["tokens"]) == len(obj["labels"]):
                _add_labeled(zip(obj["tokens"], obj["labels"])); continue
            if isinstance(obj.get("pairs"), list):
                _add_labeled(it for it in obj["pairs"] if isinstance(it, (list, tuple)) and len(it) == 2); continue
            text = next((nfc(v.strip()) for k in ("text", "sentence", "transcript", "utterance", "romanized", "banglish") if isinstance(v := obj.get(k), str) and v.strip()), None)
            if not text or not (2 <= len(raw_items := MIXED_TOK_RE.findall(text)) <= 24):
                continue

            toks, labs = [], []
            if any(BN_SCRIPT_RE.match(it) for it in raw_items):
                for it in raw_items:
                    if BN_SCRIPT_RE.match(it):
                        toks.append(bn_to_roman.get(it) or _romanize_bn_fallback(it)); labs.append(1)
                    else:
                        w = it.lower(); toks.append(w); labs.append(int(w in bn_set and w not in en_set and w not in coll_set))
            else:
                low = [it.lower() for it in raw_items]
                pure_bn = [((w in bn_all and w not in en_set and w not in coll_set) or w in _CORE_BANGLISH_MARKERS) for w in low]
                pure_en = [((w in en_set and w not in bn_all and w not in coll_set) or w in _EN_BRAND_OOV) for w in low]
                if not any(pure_bn):
                    continue
                for i, w in enumerate(low):
                    l_en, r_en = i > 0 and pure_en[i - 1], i + 1 < len(low) and pure_en[i + 1]
                    toks.append(w)
                    labs.append(int(pure_bn[i] or (not pure_en[i] and (w not in en_set or (w in bn_all and not l_en and not r_en)))))
            if 2 <= len(toks) <= 24 and any(labs):
                sequences.append((toks, labs))
    return sequences


def load_english_words() -> set[str]:
    return load_english_words_java(ENG_JAVA)


def char_ngram_buckets(word: str) -> list[int]:
    w = "^" + word.lower() + "$"
    return [fnv1a_32(w[i : i + n]) % NUM_CHAR_BUCKETS for n in (2, 3, 4) for i in range(len(w) - n + 1)]


def extract_token_features(tokens: list[str], idx: int, en_set: set[str], bn_set: set[str], coll_set: set[str], lex_to_idx: dict[str, int]) -> dict[int, float]:
    """Extract compact feature indices matching the pure-Java runtime exactly."""
    w, feats, base = tokens[idx].lower(), {}, NUM_CHAR_BUCKETS
    for b in char_ngram_buckets(w):
        feats[b] = feats.get(b, 0.0) + 1.0
    in_en, in_bn, in_coll = w in en_set, w in bn_set, w in coll_set

    def tok_flags(j: int):
        if not (0 <= j < len(tokens)):
            return False, False, False
        tw = tokens[j].lower()
        return (tw in en_set and tw not in bn_set and tw not in coll_set), (tw in bn_set and tw not in en_set), (tw in coll_set)

    p_en, p_bn, p_coll = tok_flags(idx - 1)
    n_en, n_bn, n_coll = tok_flags(idx + 1)
    p2_en, p2_bn, _ = tok_flags(idx - 2)
    n2_en, n2_bn, _ = tok_flags(idx + 2)
    pure_en_cnt = sum(1 for k in range(len(tokens)) if k != idx and tok_flags(k)[0])
    pure_bn_cnt = sum(1 for k in range(len(tokens)) if k != idx and tok_flags(k)[1])
    for off, cond, val in (
        (0, in_en and not in_bn, 1.0), (1, in_bn and not in_en, 1.0), (2, in_en and in_bn, 1.0), (3, in_coll, 1.0),
        (4, "'" in w, 1.0), (5, len(w) <= 2, 1.0), (6, len(w) >= 7, 1.0),
        (7, p_en, 1.0), (8, p_bn, 1.0), (9, n_en, 1.0), (10, n_bn, 1.0),
        (11, p_en and in_coll, 1.5), (12, n_en and in_coll, 1.5), (13, p_bn and in_coll, 1.5), (14, n_bn and in_coll, 1.5),
        (15, p_en and n_en, 1.5), (16, p_bn and n_bn, 1.5), (17, p2_en, 0.7), (18, p2_bn, 0.7), (19, n2_en, 0.7), (20, n2_bn, 0.7),
        (21, idx == 0, 1.0), (22, idx == len(tokens) - 1, 1.0),
        (23, pure_en_cnt >= 2 and pure_bn_cnt == 0, 2.0), (24, pure_bn_cnt >= 2 and pure_en_cnt == 0, 2.0),
        (25, pure_bn_cnt >= 1 and pure_en_cnt >= 1, 1.0), (26, p_coll and n_bn, 1.0), (27, p_coll and n_en, 1.0),
        (28, n_coll and p_bn, 1.0), (29, n_coll and p_en, 1.0),
        (30, idx > 0 and tokens[idx - 1].lower() in _EN_LEFT_MODIFIERS, 1.8),
        (31, idx + 1 < len(tokens) and tokens[idx + 1].lower() in _EN_RIGHT_HEADS, 1.8),
    ):
        if cond:
            feats[base + off] = val
    if (lid := lex_to_idx.get(w)) is not None:
        feats[base + 32 + lid] = 1.0
    return feats


def _viterbi_decode_binary(em, trans, start_trans, end_trans) -> list[int]:
    T, dp, bp = len(em), np.zeros((len(em), 2), dtype=np.float32), np.zeros((len(em), 2), dtype=np.int32)
    dp[0, 0], dp[0, 1] = -0.5 * em[0] + start_trans[0], 0.5 * em[0] + start_trans[1]
    for i in range(1, T):
        for st in (0, 1):
            e = (0.5 if st else -0.5) * em[i]
            s0, s1 = dp[i - 1, 0] + trans[0, st] + e, dp[i - 1, 1] + trans[1, st] + e
            dp[i, st], bp[i, st] = (s1, 1) if s1 > s0 else (s0, 0)
    pred = [0] * T
    pred[T - 1] = int((dp[T - 1, 1] + end_trans[1]) > (dp[T - 1, 0] + end_trans[0]))
    for i in range(T - 2, -1, -1):
        pred[i] = int(bp[i + 1, pred[i + 1]])
    return pred


def pack_model_blob(char_w, ctx_w, lex_words, lex_w, trans, bias, start_trans=None, end_trans=None) -> bytes:
    char_sc = float(max(1e-6, np.max(np.abs(char_w)) / 127.0))
    char_q = np.clip(np.round(char_w / char_sc), -127, 127).astype(np.int8)
    lex_sc = float(max(1e-6, np.max(np.abs(lex_w)) / 127.0)) if len(lex_w) else 1.0
    lex_q = np.clip(np.round(lex_w / lex_sc), -127, 127).astype(np.int8) if len(lex_w) else np.zeros(0, dtype=np.int8)
    pairs = sorted(zip(lex_words, lex_q.tolist()), key=lambda kv: kv[0])
    lex_utf8 = "\n".join(p[0] for p in pairs).encode("utf-8")
    out = bytearray(struct.pack(
        ">4sHHHIfffffff", MAGIC, VERSION, NUM_CHAR_BUCKETS, len(pairs), len(lex_utf8),
        char_sc, lex_sc, bias, float(trans[0, 0]), float(trans[0, 1]), float(trans[1, 0]), float(trans[1, 1]),
    ))
    out += np.asarray(ctx_w, dtype=">f4").tobytes() + char_q.tobytes() + lex_utf8 + bytes(q & 0xFF for _, q in pairs)
    if VERSION >= 2:
        st, en = (start_trans if start_trans is not None else np.zeros(2)), (end_trans if end_trans is not None else np.zeros(2))
        out += struct.pack(">ffff", float(st[0]), float(st[1]), float(en[0]), float(en[1]))
    return bytes(out)


def emit_java(out_path: pathlib.Path, gz_bytes: bytes, lex_count: int, dev_acc: float, en_fp: float) -> None:
    emit_java_data_class(
        out_path, class_name="GboardRamblerCodeSwitchData",
        doc_lines=[
            "Generated Colab-trained Linear-Chain Viterbi Code-Switch Tagger weights (RBCS v2).", "",
            f"<p>Char buckets: {NUM_CHAR_BUCKETS}; Lexical priors: {lex_count}; Payload: {len(gz_bytes)} B gzip; Dev acc: {dev_acc:.2%}, Pure-EN FP: {en_fp:.3%}.</p>",
            "<p>Generated by {@code scripts/train_codeswitch_tagger.py}.</p>",
        ],
        constants=[f"static final int CHAR_BUCKETS = {NUM_CHAR_BUCKETS};", f"static final int LEX_COUNT = {lex_count};"],
        chunk_blocks=[("static String[] modelGzipBase64Chunks() {", b64_chunks(gz_bytes), False)],
    )


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--corpus-dir", default="/content/bn_corpora")
    ap.add_argument("--youtube-codemix", default=None)
    ap.add_argument("--youtube-codemix-max", type=int, default=50000)
    ap.add_argument("--en-lines", type=int, default=80000)
    ap.add_argument("--seed", type=int, default=42)
    ap.add_argument("--no-crf", action="store_true")
    ap.add_argument("--crf-epochs", type=int, default=6)
    args = ap.parse_args()

    rng, en_set, bn_set = random.Random(args.seed), load_english_words(), load_banglish_words()
    coll_set = set(COLLISION_WORDS) | (en_set & bn_set)
    cdir, en_sents = pathlib.Path(args.corpus_dir), []
    if (en_path := cdir / "opensub_v2018_en_sample.txt.gz").is_file():
        with gzip.open(en_path, "rt", encoding="utf-8", errors="ignore") as fh:
            for i, line in enumerate(fh):
                if i >= args.en_lines:
                    break
                if 2 <= len(toks := WORD_RE.findall(line.lower())) <= 18:
                    en_sents.append(toks)

    bn_core = sorted(w for w in bn_set if w not in en_set and 2 <= len(w) <= 12)
    en_tech = (
        "phone battery update dark mode feature deploy server build release commit branch merge test bug fix code app "
        "screen keyboard voice file folder video audio meeting office project deadline email link message call black "
        "white red blue big small new old status search nav heart frame exchange flash skin bare sore fine wifi "
        "internet network laptop charging notification settings backup restore clipboard screenshot discord tiktok "
        "github colab model benchmark latency memory crash error warning"
    ).split()
    bn_frames = [s.split() for s in (
        "ami ajke {EN} korbo", "amar {EN} onek bhalo lage", "tumi ki {EN} dekhcho", "ekhon {EN} fix korte hobe",
        "kalke {EN} test korbo", "ei {EN} kaj korche na", "amar phone er {EN} problem hocche", "bhai ektu {EN} check koro",
    )]
    bn_pron = "ami tumi amra amar tomar tara apni bhai apu".split()
    bn_verbs = "korbo jabo ashbo bolbo dekhbo khabo korchi jacchi parbo lagbe hoyeche chilo ache nai nei koro bolo dekho".split()
    bn_mid = "ajke kalke ekhon onek beshi ektu bhalo shundor basha bari khabar taka shomoy kotha kaj rasta bondhu taratari ekdom kintu tahole karon jonno theke sathe moddhe ekta shobai kichu".split()

    dataset = [(t, [0] * len(t), 5.0) for t in en_sents[:45000]]
    for _ in range(30000):
        toks = [rng.choice(bn_pron)] + [rng.choice(bn_mid if rng.random() < 0.7 else bn_core) for _ in range(rng.randint(1, 8))] + [rng.choice(bn_verbs)]
        dataset.append((toks, [1] * len(toks), 1.5))
    for _ in range(35000):
        en_p, toks, labs = [rng.choice(en_tech) for _ in range(rng.randint(1, 3))], [], []
        for slot in rng.choice(bn_frames):
            if slot == "{EN}": toks.extend(en_p); labs.extend([0] * len(en_p))
            else: toks.append(slot); labs.append(0 if slot in {"fix", "test", "phone", "problem", "check"} else 1)
        dataset.append((toks, labs, 2.0))
    if args.youtube_codemix:
        if not (yt_path := pathlib.Path(args.youtube_codemix)).is_file():
            raise FileNotFoundError(f"Missing --youtube-codemix file: {yt_path}")
        dataset.extend((t, y, YOUTUBE_CODEMIX_WEIGHT) for t, y in load_youtube_codemix(yt_path, en_set, bn_set, coll_set, load_bn_to_roman_map(en_set), args.youtube_codemix_max))

    rng.shuffle(dataset)
    split = int(len(dataset) * 0.90)
    train_data, dev_data = list(dataset[:split]), list(dataset[split:])
    for seq in CURATED_MIXED_EXAMPLES:
        train_data.extend(([t for t, _ in seq], [y for _, y in seq], 6.0) for _ in range(12))
    rng.shuffle(train_data)

    wf = Counter(t.lower() for toks, _, _ in train_data for t in toks)
    lex_list = list(dict.fromkeys(COLLISION_WORDS + [w for w, _ in wf.most_common(MAX_LEX_ENTRIES * 2)]))[:MAX_LEX_ENTRIES]
    lex_to_idx, n_feats = {w: i for i, w in enumerate(lex_list)}, NUM_CHAR_BUCKETS + 32 + len(lex_list)

    rows, cols, vals, y_list, sw_list, by_len = [], [], [], [], [], {}
    row_id, trans_c = 0, np.ones((2, 2))
    for toks, labs, wgt in train_data:
        if len(toks) >= 2: by_len.setdefault(len(toks), []).append((row_id, float(wgt)))
        for i in range(len(toks)):
            for c, v in extract_token_features(toks, i, en_set, bn_set, coll_set, lex_to_idx).items():
                rows.append(row_id); cols.append(c); vals.append(v)
            y_list.append(labs[i]); sw_list.append(wgt)
            if i > 0: trans_c[labs[i - 1], labs[i]] += 1.0
            row_id += 1

    X_train = csr_matrix((vals, (rows, cols)), shape=(row_id, n_feats), dtype=np.float32)
    y_train, sw_train = np.array(y_list, dtype=np.int32), np.array(sw_list, dtype=np.float32)
    clf = LogisticRegression(C=0.5, max_iter=300, solver="lbfgs").fit(X_train, y_train, sample_weight=sw_train)
    weights, bias = clf.coef_[0].astype(np.float32), float(clf.intercept_[0])
    trans = (0.35 * np.log(trans_c / trans_c.sum(axis=1, keepdims=True))).astype(np.float32)
    start_trans, end_trans = np.zeros(2, dtype=np.float32), np.zeros(2, dtype=np.float32)

    if not args.no_crf:
        try:
            import torch
            import torch.nn as nn

            device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
            w_p, b_p, t_p, st_p, en_p = (nn.Parameter(torch.tensor(a, dtype=torch.float32, device=device)) for a in (weights, bias, trans, start_trans, end_trans))
            opt = torch.optim.AdamW([{"params": [w_p, b_p], "lr": 1.2e-2, "weight_decay": 2e-4}, {"params": [t_p, st_p, en_p], "lr": 2.5e-2, "weight_decay": 1e-3}])
            sched = torch.optim.lr_scheduler.CosineAnnealingLR(opt, T_max=max(1, args.crf_epochs))
            for ep in range(args.crf_epochs):
                tot_loss, tot_w, lkeys = 0.0, 0.0, list(by_len); rng.shuffle(lkeys)
                for T in lkeys:
                    items = by_len[T]; rng.shuffle(items)
                    for b0 in range(0, len(items), 512):
                        chunk = items[b0 : b0 + 512]; B = len(chunk)
                        sub_X = X_train[np.concatenate([np.arange(o, o + T, dtype=np.int64) for o, _ in chunk])].tocoo()
                        sp_mat = torch.sparse_coo_tensor(torch.tensor(np.vstack((sub_X.row, sub_X.col)), dtype=torch.long, device=device), torch.tensor(sub_X.data, dtype=torch.float32, device=device), size=(B * T, n_feats), device=device)
                        y_t = torch.tensor(np.stack([y_train[o : o + T] for o, _ in chunk]).astype(np.int64), dtype=torch.long, device=device)
                        sw_t = torch.tensor([w for _, w in chunk], dtype=torch.float32, device=device)
                        opt.zero_grad(set_to_none=True)
                        em = (torch.sparse.mm(sp_mat, w_p.unsqueeze(1)).squeeze(1) + b_p).view(B, T)
                        emit = torch.stack((-0.5 * em, 0.5 * em), dim=-1)
                        gold = emit.gather(2, y_t.unsqueeze(2)).squeeze(2).sum(dim=1) + st_p[y_t[:, 0]] + t_p[y_t[:, :-1], y_t[:, 1:]].sum(dim=1) + en_p[y_t[:, -1]]
                        alpha = emit[:, 0, :] + st_p.unsqueeze(0)
                        for step in range(1, T):
                            alpha = torch.logsumexp(alpha.unsqueeze(2) + t_p.unsqueeze(0) + emit[:, step, :].unsqueeze(1), dim=1)
                        nll = (torch.logsumexp(alpha + en_p.unsqueeze(0), dim=1) - gold) * sw_t
                        (nll.sum() / sw_t.sum().clamp_min(1.0)).backward()
                        torch.nn.utils.clip_grad_norm_([w_p, b_p, t_p, st_p, en_p], 5.0)
                        opt.step()
                        tot_loss += float(nll.sum().item()); tot_w += float(sw_t.sum().item())
                sched.step()
                print(f"  CRF epoch {ep + 1}/{args.crf_epochs}: avg_nll={tot_loss / max(1.0, tot_w):.4f}", flush=True)
            weights, bias = w_p.detach().cpu().numpy().astype(np.float32), float(b_p.detach().cpu().item())
            trans, start_trans, end_trans = (p.detach().cpu().numpy().astype(np.float32) for p in (t_p, st_p, en_p))
        except Exception as crf_exc:
            print(f"CRF fine-tuning skipped ({crf_exc}); keeping L2 LogReg + transition weights.", flush=True)

    def _predict(toks):
        em = np.array([bias + sum(weights[c] * v for c, v in extract_token_features(toks, i, en_set, bn_set, coll_set, lex_to_idx).items()) for i in range(len(toks))], dtype=np.float32)
        return _viterbi_decode_binary(em, trans, start_trans, end_trans)

    dev_total = dev_ok = en_total = en_fp = 0
    for toks, labs, _ in dev_data:
        is_en = all(y == 0 for y in labs)
        for p, y in zip(_predict(toks), labs):
            dev_total += 1; dev_ok += p == y
            if is_en: en_total += 1; en_fp += p == 1
    dev_acc, en_fp_rate = dev_ok / max(1, dev_total), en_fp / max(1, en_total)
    print(f"DEV token acc: {dev_acc:.4%} ({dev_ok}/{dev_total}), Pure-EN FP: {en_fp_rate:.4%} ({en_fp}/{en_total})", flush=True)

    raw_blob = pack_model_blob(weights[:NUM_CHAR_BUCKETS], weights[NUM_CHAR_BUCKETS : NUM_CHAR_BUCKETS + 32], lex_list, weights[NUM_CHAR_BUCKETS + 32 :], trans, bias, start_trans, end_trans)
    emit_java(OUT_JAVA, gz := gzip_bytes(raw_blob), len(lex_list), dev_acc, en_fp_rate)
    print(f"WRITTEN {OUT_JAVA.name}: raw={len(raw_blob)} B, gzip={len(gz)} B", flush=True)


if __name__ == "__main__":
    main()

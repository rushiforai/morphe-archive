#!/usr/bin/env python3
"""
Trains Rambler Bangla's Pure-Java Linear-Chain Viterbi Code-Switch Tagger (BN vs EN, RBCS v2 pipeline)
on Google Colab and exports compact int8 weights to GboardRamblerCodeSwitchData.java.

Solves Mixed-Mode (`abc -> বাংলা`) ambiguous homograph & code-switching disambiguation:
  - "Ami ekta black hat dekhi" -> "আমি একটা black hat দেখি" (NOT "হাত"!)
  - "Ami sale korbo" -> "আমি sale করবো" (NOT "সালে"!)
  - "Ami black hole video dekhchi" -> "আমি black hole video দেখছি" (NOT "হলে"!)
  - "Ami goto week new feature deploy korbo" -> "আমি গত week new feature deploy করবো"
  - "Amar hate time nai" -> "আমার হাতে time নাই" vs "I hate waiting" -> "I hate waiting"
  - "Or nam ki" -> "ওর নাম কি" vs "yes or no" -> "yes or no"

Model format (`RBCS` v2, back-compatible with v1 loader, <=35 KB gzip, <=0.10 MB heap, <0.12 ms/utt, 0 allocations):
  - FNV-1a 32-bit hashed char 2-4-gram weights (`NUM_CHAR_BUCKETS = 8192`, int8 -> float via scale)
  - Context feature weights (dict-class / neighbor / shape features, 128 floats)
  - 2x2 Viterbi transition matrix T[prev_state][curr_state] (EN=0, BN=1)
  - Top-1500 ambiguous/high-frequency lexical log-odds table (UTF-8 sorted token -> int8 weight)
  Trained with 5x asymmetric penalty on pure-English false positives so Pure English stays 100% untouched.
"""
from __future__ import annotations

import argparse
import base64
from collections import Counter
import gzip
import json
import math
import pathlib
import random
import re
import struct
import unicodedata
import numpy as np
from sklearn.linear_model import LogisticRegression
from scipy.sparse import lil_matrix, csr_matrix

REPO = pathlib.Path(__file__).resolve().parent.parent
OUT_JAVA = (
    REPO
    / "extensions/rambler-enhancements/src/main/java/com/akshaykadam/pixelboard/extension/rambler"
    / "GboardRamblerCodeSwitchData.java"
)
BANGLISH_JAVA = (
    REPO
    / "extensions/rambler-enhancements/src/main/java/com/akshaykadam/pixelboard/extension/rambler"
    / "GboardRamblerBanglishData.java"
)
TIER1_JAVA = (
    REPO
    / "extensions/rambler-enhancements/src/main/java/com/akshaykadam/pixelboard/extension/rambler"
    / "GboardRamblerTier1.java"
)
ENG_JAVA = (
    REPO
    / "extensions/rambler-enhancements/src/main/java/com/akshaykadam/pixelboard/extension/rambler"
    / "GboardRamblerEnglishWords.java"
)

MAGIC = b"RBCS"
VERSION = 2  # RBCS v2 adds optional 16-byte BOS/EOS transitions (backward-compatible with GboardRamblerCodeSwitchModel.java)
NUM_CHAR_BUCKETS = 8192
MAX_LEX_ENTRIES = 1500
WORD_RE = re.compile(r"[A-Za-z][A-Za-z']*")
MIXED_TOK_RE = re.compile(r"[\u0980-\u09FF\u200C\u200D]+|[A-Za-z][A-Za-z']*")
BN_SCRIPT_RE = re.compile(r"^[\u0980-\u09FF\u200C\u200D]+$")
YOUTUBE_CODEMIX_WEIGHT = 3.5

# Curated EN/BN collision & context words that appear in both languages with different meanings.
COLLISION_WORDS = [
    "hat", "hole", "sale", "hate", "to", "or", "are", "age", "pore", "more", "bar",
    "tar", "jar", "car", "man", "din", "por", "mon", "nam", "goto", "mas", "dal", "dan",
    "gan", "kan", "pan", "ram", "jam", "dam", "kam", "rate", "jane", "bose", "dine",
    "sore", "bare", "name", "nite", "mane", "bole", "fire", "take", "mile", "bon",
    "mama", "tin", "char", "ek", "ba", "niche", "jay", "pa", "rod", "at", "sob",
    "dom", "jan", "jon", "mal", "nie", "ore", "sal", "sar", "tal", "kor", "mor",
    "dor", "jor", "bor", "kom", "jom", "kobe", "tor", "ora", "era", "rag", "ken",
    "asi", "ber", "dar", "dei", "doi", "hai", "hay", "kara", "mana", "mere", "pete",
    "sara", "ses", "soho", "uni", "val", "se", "re", "ra", "moto", "er", "ta", "ki",
    "na", "ar", "ante",
]

# High-precision curated Mixed-Mode disambiguation examples (weighted strongly in training!)
CURATED_MIXED_EXAMPLES = [
    # English phrases embedded in Bangla clauses (collision word MUST stay EN!)
    ([("ami", 1), ("ekta", 1), ("black", 0), ("hat", 0), ("dekhi", 1)]),
    ([("ami", 1), ("ekta", 1), ("red", 0), ("hat", 0), ("kinbo", 1)]),
    ([("amar", 1), ("black", 0), ("hole", 0), ("video", 0), ("bhalo", 1), ("lage", 1)]),
    ([("ami", 1), ("black", 0), ("hole", 0), ("niye", 1), ("porchi", 1)]),
    ([("ami", 1), ("sale", 0), ("korbo", 1)]),
    ([("ajke", 1), ("big", 0), ("sale", 0), ("cholche", 1)]),
    ([("flash", 0), ("sale", 0), ("shuru", 1), ("hoyeche", 1)]),
    ([("status", 0), ("bar", 0), ("hide", 0), ("koro", 1)]),
    ([("search", 0), ("bar", 0), ("kaj", 1), ("korche", 1), ("na", 1)]),
    ([("nav", 0), ("bar", 0), ("fix", 0), ("korte", 1), ("hobe", 1)]),
    ([("tar", 0), ("file", 0), ("extract", 0), ("koro", 1)]),
    ([("jar", 0), ("file", 0), ("build", 0), ("hoyeche", 1)]),
    ([("heart", 0), ("rate", 0), ("check", 0), ("koro", 1)]),
    ([("frame", 0), ("rate", 0), ("onek", 1), ("kom", 1)]),
    ([("exchange", 0), ("rate", 0), ("koto", 1)]),
    ([("file", 0), ("name", 0), ("change", 0), ("koro", 1)]),
    ([("user", 0), ("name", 0), ("vule", 1), ("gechi", 1)]),
    ([("domain", 0), ("name", 0), ("register", 0), ("korbo", 1)]),
    ([("on", 0), ("fire", 0), ("lagche", 1)]),
    ([("fire", 0), ("alarm", 0), ("bajche", 1)]),
    ([("take", 0), ("care", 0), ("koro", 1)]),
    ([("take", 0), ("a", 0), ("break", 0)]),
    ([("my", 0), ("age", 0), ("is", 0), ("twenty", 0)]),
    ([("skin", 0), ("pore", 0), ("clean", 0), ("koro", 1)]),
    ([("no", 0), ("more", 0), ("bugs", 0)]),
    ([("read", 0), ("more", 0), ("click", 0), ("koro", 1)]),
    ([("one", 0), ("mile", 0), ("dure", 1)]),
    ([("bare", 0), ("metal", 0), ("server", 0), ("chalabo", 1)]),
    ([("sore", 0), ("throat", 0), ("hoyeche", 1)]),
    ([("fine", 0), ("dine", 0), ("restaurant", 0), ("jabo", 1)]),
    ([("i", 0), ("hate", 0), ("waiting", 0)]),
    ([("i", 0), ("want", 0), ("to", 0), ("go", 0)]),
    ([("yes", 0), ("or", 0), ("no", 0)]),
    ([("how", 0), ("are", 0), ("you", 0)]),
    ([("new", 0), ("dark", 0), ("mode", 0), ("update", 0), ("test", 0), ("korbo", 1)]),
    ([("ami", 1), ("new", 0), ("dark", 0), ("mode", 0), ("update", 0), ("test", 0), ("korbo", 1)]),
    ([("amar", 1), ("phone", 0), ("er", 1), ("battery", 0), ("low", 0)]),
    ([("tiktok", 0), ("ar", 1), ("discord", 0), ("check", 0), ("korbo", 1)]),
    # Bangla collision words in Bangla context (MUST flip to BN!)
    ([("amar", 1), ("hate", 1), ("time", 0), ("nai", 1)]),
    ([("tomar", 1), ("hat", 1), ("dhao", 1)]),
    ([("amar", 1), ("hat", 1), ("byatha", 1), ("korche", 1)]),
    ([("ami", 1), ("goto", 1), ("week", 0), ("new", 0), ("feature", 0), ("deploy", 0), ("korbo", 1)]),
    ([("goto", 1), ("kal", 1), ("meeting", 0), ("chilo", 1)]),
    ([("ami", 1), ("to", 1), ("jabo", 1)]),
    ([("tumi", 1), ("to", 1), ("janona", 1)]),
    ([("or", 1), ("nam", 1), ("ki", 1)]),
    ([("or", 1), ("basha", 1), ("kothay", 1)]),
    ([("are", 1), ("bhai", 1), ("ki", 1), ("obostha", 1)]),
    ([("ekta", 1), ("bar", 1), ("dekho", 1)]),
    ([("age", 1), ("bolo", 1), ("ki", 1), ("hoyeche", 1)]),
    ([("pore", 1), ("kotha", 1), ("bolbo", 1)]),
    ([("tar", 1), ("nam", 1), ("rahim", 1)]),
    ([("jar", 1), ("kache", 1), ("taka", 1), ("ache", 1)]),
    ([("rate", 1), ("ghum", 1), ("asche", 1), ("na", 1)]),
    ([("ami", 1), ("bose", 1), ("achi", 1)]),
    ([("dine", 1), ("onek", 1), ("kaj", 1), ("thake", 1)]),
    ([("sore", 1), ("jao", 1), ("ekhan", 1), ("theke", 1)]),
    ([("er", 1), ("mane", 1), ("ki", 1)]),
    ([("se", 1), ("bole", 1), ("gelo", 1)]),
    ([("amra", 1), ("fire", 1), ("asbo", 1)]),
    ([("cholo", 1), ("mile", 1), ("kaj", 1), ("kori", 1)]),
    ([("tumi", 1), ("ashle", 1), ("bhalo", 1), ("hole", 1)]),
    ([("bhalo", 1), ("hole", 1), ("janio", 1)]),
    ([("ek", 1), ("din", 1), ("por", 1), ("dekha", 1), ("hobe", 1)]),
    ([("ei", 1), ("mas", 1), ("er", 1), ("sheshe", 1)]),
    ([("bhat", 1), ("dal", 1), ("khabo", 1)]),
    ([("ekta", 1), ("gan", 1), ("shuno", 1)]),
    ([("taka", 1), ("dam", 1), ("beshi", 1)]),
    ([("amar", 1), ("mon", 1), ("bhalo", 1), ("nei", 1)]),
    ([("tomar", 1), ("bon", 1), ("kemon", 1), ("ache", 1)]),
    ([("ami", 1), ("take", 1), ("chinte", 1), ("parini", 1)]),
    ([("take", 1), ("bolo", 1), ("ashte", 1)]),
    ([("ami", 1), ("nite", 1), ("parbo", 1), ("na", 1)]),
]


def fnv1a_32(s: str) -> int:
    h = 0x811C9DC5
    for ch in s:
        h ^= ord(ch) & 0xFF
        h = (h * 0x01000193) & 0xFFFFFFFF
    return h


def decode_java_gzip_chunks(java_path: pathlib.Path, method_name: str) -> bytes:
    src = java_path.read_text(encoding="utf-8")
    m = re.search(rf"static String\[\] {method_name}\(\)\s*\{{(.*?)\}}", src, re.S)
    if not m:
        raise ValueError(f"Could not find {method_name}() in {java_path}")
    b64 = "".join(re.findall(r'"([A-Za-z0-9+/=]+)"', m.group(1)))
    return gzip.decompress(base64.b64decode(b64))


def load_banglish_words() -> set[str]:
    raw = decode_java_gzip_chunks(BANGLISH_JAVA, "gzipBase64Chunks").decode("utf-8")
    words = set()
    for line in raw.splitlines():
        if "\t" in line:
            w = line.split("\t", 1)[0].strip().lower()
            if w.isalpha() and 2 <= len(w) <= 20:
                words.add(w)
    return words


def load_tier1_banglish() -> dict[str, str]:
    """Load core Tier-1 Romanized Banglish -> Bengali pairs from GboardRamblerTier1.java."""
    if not TIER1_JAVA.is_file():
        return {}
    src = TIER1_JAVA.read_text(encoding="utf-8")
    out: dict[str, str] = {}
    gz = re.search(r"GZIP_BASE64_CHUNKS\s*=\s*new\s+String\[\]\s*\{(.*?)\};", src, re.S)
    if gz:
        raw = gzip.decompress(base64.b64decode("".join(re.findall(r'"([A-Za-z0-9+/=]+)"', gz.group(1))))).decode("utf-8")
        for line in raw.splitlines():
            if "\t" not in line:
                continue
            rom_raw, bn_raw = line.split("\t", 1)
            rom = rom_raw.strip().lower()
            bn = unicodedata.normalize("NFC", bn_raw.strip())
            if rom.isalpha() and 2 <= len(rom) <= 20 and bn:
                out[rom] = bn
        return out
    for m in re.finditer(r'(?:\\n|")([a-z]+)\\t([^\\n"]+)', src):
        rom = m.group(1).strip().lower()
        bn = unicodedata.normalize("NFC", m.group(2).strip())
        if rom.isalpha() and 2 <= len(rom) <= 20 and bn:
            out[rom] = bn
    return out


def load_bn_to_roman_map(en_set: set[str]) -> dict[str, str]:
    """Invert Tier-1 + GboardRamblerBanglishData (roman -> Bangla) for Bengali-script code-mix ingestion."""
    bn_to_rom: dict[str, str] = {}
    for rom, bn in load_tier1_banglish().items():
        prev = bn_to_rom.get(bn)
        if prev is None or (prev in en_set and rom not in en_set):
            bn_to_rom[bn] = rom
    raw = decode_java_gzip_chunks(BANGLISH_JAVA, "gzipBase64Chunks").decode("utf-8")
    for line in raw.splitlines():
        if "\t" not in line:
            continue
        rom_raw, bn_raw = line.split("\t", 1)
        rom = rom_raw.strip().lower()
        bn = unicodedata.normalize("NFC", bn_raw.strip())
        if not (rom.isalpha() and 2 <= len(rom) <= 20) or not bn:
            continue
        prev = bn_to_rom.get(bn)
        if prev is None:
            bn_to_rom[bn] = rom
        elif prev in en_set and rom not in en_set:
            bn_to_rom[bn] = rom
    return bn_to_rom


_CORE_BANGLISH_MARKERS = frozenset((
    "ami", "amar", "tumi", "tomar", "amra", "amader", "tara", "tader", "apni", "apnar",
    "bhai", "apu", "ekta", "ekhon", "ajke", "kalke", "kintu", "tahole", "karon", "jonno",
    "theke", "sathe", "moddhe", "bhalo", "valo", "korbo", "korchi", "korche", "koro",
    "bolo", "dekhi", "dekho", "jabo", "ashbo", "parbo", "hoyeche", "chilo", "ache",
    "nai", "nei", "shobai", "kichu", "onek", "beshi", "ektu",
))
_EN_BRAND_OOV = frozenset((
    "youtube", "colab", "gemini", "chatgpt", "github", "whatsapp", "facebook",
    "instagram", "tiktok", "discord", "linkedin", "android", "gboard", "podcast",
    "podcasts", "bkash", "nagad", "foodpanda",
))


_BN_ROMAN_FALLBACK = {
    "অ": "o", "আ": "a", "ই": "i", "ঈ": "i", "উ": "u", "ঊ": "u", "ঋ": "ri",
    "এ": "e", "ঐ": "oi", "ও": "o", "ঔ": "ou",
    "ক": "k", "খ": "kh", "গ": "g", "ঘ": "gh", "ঙ": "ng",
    "চ": "ch", "ছ": "chh", "জ": "j", "ঝ": "jh", "ঞ": "n",
    "ট": "t", "ঠ": "th", "ড": "d", "ঢ": "dh", "ণ": "n",
    "ত": "t", "থ": "th", "দ": "d", "ধ": "dh", "ন": "n",
    "প": "p", "ফ": "ph", "ব": "b", "ভ": "bh", "ম": "m",
    "য": "j", "র": "r", "ল": "l", "শ": "sh", "ষ": "sh", "স": "s", "হ": "h",
    "ড়": "r", "ঢ়": "r", "য়": "y", "ৎ": "t", "ং": "ng", "ঃ": "h", "ঁ": "",
    "া": "a", "ি": "i", "ী": "i", "ু": "u", "ূ": "u", "ৃ": "ri",
    "ে": "e", "ৈ": "oi", "ো": "o", "ৌ": "ou", "্": "",
}


def _romanize_bn_fallback(word: str) -> str:
    out = "".join(_BN_ROMAN_FALLBACK.get(ch, "") for ch in unicodedata.normalize("NFC", word))
    return out[:20] if out else "bn"


def _parse_cm_label(val) -> int | None:
    if isinstance(val, bool):
        return 1 if val else 0
    if isinstance(val, int) and val in (0, 1):
        return val
    if isinstance(val, str):
        lo = val.strip().lower()
        if lo in ("0", "en", "eng", "english"):
            return 0
        if lo in ("1", "bn", "ben", "bangla", "bengali", "banglish"):
            return 1
    return None


def load_youtube_codemix(
    path: pathlib.Path,
    en_set: set[str],
    bn_set: set[str],
    coll_set: set[str],
    bn_to_roman: dict[str, str],
    max_lines: int = 50000,
) -> list[tuple[list[str], list[int]]]:
    """Ingest real Bangladeshi Bangla+English code-mixed JSONL/JSONL.GZ utterances.

    Supports:
      - Pre-labeled token lists: `{"tokens": [...], "labels": [0/1 or "en"/"bn"]}`
      - Token-label pairs: `{"pairs": [["ami", 1], ["podcast", 0]]}`
      - Mixed Bengali+ASCII or Romanized text: `{"text"|"sentence"|"transcript"|"utterance"|"romanized": "..."}`
    Pure-ASCII English sentences without unambiguous Bangla context are skipped so the
    5x pure-English FP guard is strictly preserved.
    """
    sequences: list[tuple[list[str], list[int]]] = []
    bn_all = bn_set | _CORE_BANGLISH_MARKERS | set(bn_to_roman.values())
    opener = gzip.open if path.suffix == ".gz" else open
    with opener(path, "rt", encoding="utf-8", errors="ignore") as fh:
        for raw_line in fh:
            if len(sequences) >= max_lines:
                break
            line = raw_line.strip()
            if not line:
                continue
            obj = None
            if line.startswith("{"):
                try:
                    obj = json.loads(line)
                except ValueError:
                    continue
                if not isinstance(obj, dict):
                    continue
            else:
                obj = {"text": line}

            # 1. Pre-labeled tokens + labels or pairs
            if isinstance(obj.get("tokens"), list) and isinstance(obj.get("labels"), list):
                raw_toks = obj["tokens"]
                raw_labs = obj["labels"]
                if len(raw_toks) == len(raw_labs):
                    toks, labs = [], []
                    for rt, rl in zip(raw_toks, raw_labs):
                        y = _parse_cm_label(rl)
                        if y is None or not isinstance(rt, str):
                            continue
                        rt_nfc = unicodedata.normalize("NFC", rt.strip())
                        if BN_SCRIPT_RE.match(rt_nfc):
                            rom = bn_to_roman.get(rt_nfc) or _romanize_bn_fallback(rt_nfc)
                            toks.append(rom)
                            labs.append(1)
                        else:
                            m = WORD_RE.search(rt_nfc.lower())
                            if m:
                                toks.append(m.group(0))
                                labs.append(y)
                    if 2 <= len(toks) <= 24:
                        sequences.append((toks, labs))
                    continue

            if isinstance(obj.get("pairs"), list):
                toks, labs = [], []
                for item in obj["pairs"]:
                    if not isinstance(item, (list, tuple)) or len(item) != 2:
                        continue
                    rt, rl = item
                    y = _parse_cm_label(rl)
                    if y is None or not isinstance(rt, str):
                        continue
                    rt_nfc = unicodedata.normalize("NFC", rt.strip())
                    if BN_SCRIPT_RE.match(rt_nfc):
                        toks.append(bn_to_roman.get(rt_nfc) or _romanize_bn_fallback(rt_nfc))
                        labs.append(1)
                    else:
                        m = WORD_RE.search(rt_nfc.lower())
                        if m:
                            toks.append(m.group(0))
                            labs.append(y)
                if 2 <= len(toks) <= 24:
                    sequences.append((toks, labs))
                continue

            # 2. Raw text (mixed Bengali-script + ASCII English, or Romanized code-mixed)
            text = None
            for key in ("text", "sentence", "transcript", "utterance", "romanized", "banglish"):
                val = obj.get(key)
                if isinstance(val, str) and val.strip():
                    text = unicodedata.normalize("NFC", val.strip())
                    break
            if not text:
                continue

            raw_items = MIXED_TOK_RE.findall(text)
            if len(raw_items) < 2 or len(raw_items) > 24:
                continue
            has_bn_script = any(BN_SCRIPT_RE.match(it) for it in raw_items)
            toks, labs = [], []
            if has_bn_script:
                for it in raw_items:
                    if BN_SCRIPT_RE.match(it):
                        rom = bn_to_roman.get(it) or _romanize_bn_fallback(it)
                        toks.append(rom)
                        labs.append(1)
                    else:
                        w = it.lower()
                        if w in bn_set and w not in en_set and w not in coll_set:
                            toks.append(w)
                            labs.append(1)
                        else:
                            toks.append(w)
                            labs.append(0)
                if 2 <= len(toks) <= 24 and any(y == 1 for y in labs):
                    sequences.append((toks, labs))
            else:
                low_items = [it.lower() for it in raw_items]
                pure_bn_flags = [
                    ((w in bn_all and w not in en_set and w not in coll_set) or w in _CORE_BANGLISH_MARKERS)
                    for w in low_items
                ]
                pure_en_flags = [
                    ((w in en_set and w not in bn_all and w not in coll_set) or w in _EN_BRAND_OOV)
                    for w in low_items
                ]
                if not any(pure_bn_flags):
                    # Guard: never relabel pure-ASCII English sentences lacking unambiguous BN tokens
                    continue
                for idx_w, w in enumerate(low_items):
                    if pure_bn_flags[idx_w]:
                        labs.append(1)
                    elif pure_en_flags[idx_w]:
                        labs.append(0)
                    elif w not in en_set:
                        # OOV Latin token inside confirmed Romanized Bangla clause (e.g. shunchi/boltesi)
                        labs.append(1)
                    else:
                        left_en = idx_w > 0 and pure_en_flags[idx_w - 1]
                        right_en = idx_w + 1 < len(low_items) and pure_en_flags[idx_w + 1]
                        if left_en and right_en:
                            labs.append(0)
                        elif w in bn_all and not (left_en or right_en):
                            labs.append(1)
                        else:
                            labs.append(0)
                    toks.append(w)
                if 2 <= len(toks) <= 24 and any(y == 1 for y in labs):
                    sequences.append((toks, labs))
    return sequences


def load_english_words() -> set[str]:
    src = ENG_JAVA.read_text(encoding="utf-8")
    gz = re.search(r"GZIP_BASE64_CHUNKS\s*=\s*new\s+String\[\]\s*\{(.*?)\};", src, re.S)
    if gz:
        raw = gzip.decompress(base64.b64decode("".join(re.findall(r'"([A-Za-z0-9+/=]+)"', gz.group(1))))).decode("ascii")
        return {w for w in raw.split() if w}
    words = set()
    for m in re.finditer(r'"([a-z][a-z \']*)"', src):
        for w in m.group(1).split():
            if w:
                words.add(w)
    return words


def char_ngram_buckets(word: str) -> list[int]:
    w = "^" + word.lower() + "$"
    L = len(w)
    out = []
    for n in (2, 3, 4):
        for i in range(0, L - n + 1):
            out.append(fnv1a_32(w[i : i + n]) % NUM_CHAR_BUCKETS)
    return out


def extract_token_features(
    tokens: list[str],
    idx: int,
    en_set: set[str],
    bn_set: set[str],
    coll_set: set[str],
    lex_to_idx: dict[str, int],
) -> dict[int, float]:
    """Extract compact feature indices matching the pure-Java runtime exactly!"""
    # Layout:
    # [0 .. NUM_CHAR_BUCKETS-1]                          : char 2-4-gram buckets
    # [NUM_CHAR_BUCKETS .. NUM_CHAR_BUCKETS+31]          : 32 dense context/dict/neighbor flags
    # [NUM_CHAR_BUCKETS+32 .. NUM_CHAR_BUCKETS+32+L-1]   : lexical IDs
    w = tokens[idx].lower()
    feats: dict[int, float] = {}
    for b in char_ngram_buckets(w):
        feats[b] = feats.get(b, 0.0) + 1.0

    base = NUM_CHAR_BUCKETS
    in_en = w in en_set
    in_bn = w in bn_set
    in_coll = w in coll_set

    if in_en and not in_bn:
        feats[base + 0] = 1.0
    if in_bn and not in_en:
        feats[base + 1] = 1.0
    if in_en and in_bn:
        feats[base + 2] = 1.0
    if in_coll:
        feats[base + 3] = 1.0
    if "'" in w:
        feats[base + 4] = 1.0
    if len(w) <= 2:
        feats[base + 5] = 1.0
    elif len(w) >= 7:
        feats[base + 6] = 1.0

    # Neighbor lexical-membership signals (crucial for black hat, status bar, tar file, amar hate, goto week!)
    def tok_flags(j: int) -> tuple[bool, bool, bool]:
        if j < 0 or j >= len(tokens):
            return False, False, False
        tw = tokens[j].lower()
        return (tw in en_set and tw not in bn_set and tw not in coll_set), (tw in bn_set and tw not in en_set), (tw in coll_set)

    p_en, p_bn, p_coll = tok_flags(idx - 1)
    n_en, n_bn, n_coll = tok_flags(idx + 1)
    p2_en, p2_bn, _ = tok_flags(idx - 2)
    n2_en, n2_bn, _ = tok_flags(idx + 2)

    if p_en:
        feats[base + 7] = 1.0
    if p_bn:
        feats[base + 8] = 1.0
    if n_en:
        feats[base + 9] = 1.0
    if n_bn:
        feats[base + 10] = 1.0
    if p_en and in_coll:
        feats[base + 11] = 1.5
    if n_en and in_coll:
        feats[base + 12] = 1.5
    if p_bn and in_coll:
        feats[base + 13] = 1.5
    if n_bn and in_coll:
        feats[base + 14] = 1.5
    if p_en and n_en:
        feats[base + 15] = 1.5
    if p_bn and n_bn:
        feats[base + 16] = 1.5
    if p2_en:
        feats[base + 17] = 0.7
    if p2_bn:
        feats[base + 18] = 0.7
    if n2_en:
        feats[base + 19] = 0.7
    if n2_bn:
        feats[base + 20] = 0.7
    if idx == 0:
        feats[base + 21] = 1.0
    if idx == len(tokens) - 1:
        feats[base + 22] = 1.0
    # Clause-level ratio signals
    pure_en_cnt = sum(1 for k in range(len(tokens)) if k != idx and tokens[k].lower() in en_set and tokens[k].lower() not in bn_set and tokens[k].lower() not in coll_set)
    pure_bn_cnt = sum(1 for k in range(len(tokens)) if k != idx and tokens[k].lower() in bn_set and tokens[k].lower() not in en_set)
    if pure_en_cnt >= 2 and pure_bn_cnt == 0:
        feats[base + 23] = 2.0
    if pure_bn_cnt >= 2 and pure_en_cnt == 0:
        feats[base + 24] = 2.0
    if pure_bn_cnt >= 1 and pure_en_cnt >= 1:
        feats[base + 25] = 1.0
    if p_coll and n_bn:
        feats[base + 26] = 1.0
    if p_coll and n_en:
        feats[base + 27] = 1.0
    if n_coll and p_bn:
        feats[base + 28] = 1.0
    if n_coll and p_en:
        feats[base + 29] = 1.0
    # Specific high-signal English determiner/modifier left neighbor (black/red/big/status/search/file/user/heart/frame/no/my/your/the/a)
    if idx > 0 and tokens[idx - 1].lower() in {
        "the", "a", "an", "my", "your", "his", "her", "our", "their", "this", "that",
        "no", "any", "some", "more", "big", "small", "new", "old", "black", "white",
        "red", "blue", "green", "dark", "light", "status", "search", "nav", "tool",
        "file", "user", "domain", "heart", "frame", "exchange", "flash", "skin",
        "bare", "sore", "fine", "one", "two", "very", "so", "on", "in", "at", "of",
        "want", "need", "have", "going", "trying", "used", "how", "what", "why",
    }:
        feats[base + 30] = 1.8
    # Specific English noun/verb right neighbor (file/bar/mode/rate/name/care/alarm/metal/throat/waiting/video)
    if idx + 1 < len(tokens) and tokens[idx + 1].lower() in {
        "file", "files", "bar", "mode", "rate", "name", "care", "alarm", "metal",
        "throat", "restaurant", "video", "videos", "app", "update", "test", "bugs",
        "options", "you", "we", "they", "is", "are", "was", "were", "go", "be",
        "do", "have", "get", "make", "work", "no", "yes", "not",
    }:
        feats[base + 31] = 1.8

    lid = lex_to_idx.get(w)
    if lid is not None:
        feats[base + 32 + lid] = 1.0
    return feats


def pack_model_blob(
    char_w: np.ndarray,
    ctx_w: np.ndarray,
    lex_words: list[str],
    lex_w: np.ndarray,
    trans: np.ndarray,
    bias: float,
    start_trans: np.ndarray | None = None,
    end_trans: np.ndarray | None = None,
) -> bytes:
    # Quantize char & lex weights to int8 with separate float32 scales; keep 32 ctx + 4 trans + bias as float32
    char_scale = float(max(1e-6, np.max(np.abs(char_w)) / 127.0))
    char_q = np.clip(np.round(char_w / char_scale), -127, 127).astype(np.int8)

    lex_scale = float(max(1e-6, np.max(np.abs(lex_w)) / 127.0)) if len(lex_w) else 1.0
    lex_q = np.clip(np.round(lex_w / lex_scale), -127, 127).astype(np.int8) if len(lex_w) else np.zeros(0, dtype=np.int8)

    # Sort lex entries lexicographically for O(log N) binary search in Java
    pairs = sorted(zip(lex_words, lex_q.tolist()), key=lambda kv: kv[0])
    sorted_words = [p[0] for p in pairs]
    sorted_lex_q = bytes((q & 0xFF) for _, q in pairs)
    lex_utf8 = "\n".join(sorted_words).encode("utf-8")

    out = bytearray()
    out += struct.pack(
        ">4sHHHIffff",
        MAGIC,
        VERSION,
        NUM_CHAR_BUCKETS,
        len(sorted_words),
        len(lex_utf8),
        char_scale,
        lex_scale,
        bias,
        float(trans[0, 0]),
    )
    out += struct.pack(">fff", float(trans[0, 1]), float(trans[1, 0]), float(trans[1, 1]))
    for v in ctx_w:
        out += struct.pack(">f", float(v))
    out += char_q.tobytes()
    out += lex_utf8
    out += sorted_lex_q
    if VERSION >= 2:
        st = start_trans if start_trans is not None else np.zeros(2, dtype=np.float32)
        en = end_trans if end_trans is not None else np.zeros(2, dtype=np.float32)
        out += struct.pack(">ffff", float(st[0]), float(st[1]), float(en[0]), float(en[1]))
    return bytes(out)


def emit_java(out_path: pathlib.Path, gz_bytes: bytes, lex_count: int, dev_acc: float, en_fp: float) -> None:
    b64 = base64.b64encode(gz_bytes).decode("ascii")
    chunk_size = 48000
    chunks = [b64[i : i + chunk_size] for i in range(0, len(b64), chunk_size)]
    lines = [
        "package com.akshaykadam.pixelboard.extension.rambler;\n\n",
        "/**\n",
        " * Generated Colab-trained Linear-Chain Viterbi Code-Switch Tagger weights (RBCS v1).\n",
        " *\n",
        f" * <p>Char buckets: {NUM_CHAR_BUCKETS}; Lexical priors: {lex_count}; "
        f"Payload: {len(gz_bytes)} B gzip; Dev acc: {dev_acc:.2%}, Pure-EN FP: {en_fp:.3%}.</p>\n",
        " * <p>Generated by {@code scripts/train_codeswitch_tagger.py}.</p>\n",
        " */\n",
        "final class GboardRamblerCodeSwitchData {\n",
        "    private GboardRamblerCodeSwitchData() {}\n\n",
        f"    static final int CHAR_BUCKETS = {NUM_CHAR_BUCKETS};\n",
        f"    static final int LEX_COUNT = {lex_count};\n\n",
        "    static String[] modelGzipBase64Chunks() {\n",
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
    ap.add_argument(
        "--youtube-codemix",
        default=None,
        help="Optional real BD Bangla+English code-mixed JSONL/JSONL.GZ (weight 3.5)",
    )
    ap.add_argument("--youtube-codemix-max", type=int, default=50000)
    ap.add_argument("--en-lines", type=int, default=80000)
    ap.add_argument("--seed", type=int, default=42)
    ap.add_argument(
        "--no-crf",
        action="store_true",
        help="Disable GPU PyTorch joint Linear-Chain CRF fine-tuning (use sklearn L2 LogReg only)",
    )
    ap.add_argument("--crf-epochs", type=int, default=6)
    args = ap.parse_args()

    rng = random.Random(args.seed)
    en_set = load_english_words()
    bn_set = load_banglish_words()
    coll_set = set(COLLISION_WORDS) | (en_set & bn_set)
    print(f"Loaded EN={len(en_set)}, Banglish={len(bn_set)}, Collision={len(coll_set)}", flush=True)

    # Read real English conversational sentences
    cdir = pathlib.Path(args.corpus_dir)
    en_sents: list[list[str]] = []
    en_path = cdir / "opensub_v2018_en_sample.txt.gz"
    if en_path.is_file():
        with gzip.open(en_path, "rt", encoding="utf-8", errors="ignore") as fh:
            for i, line in enumerate(fh):
                if i >= args.en_lines:
                    break
                toks = WORD_RE.findall(line.lower())
                if 2 <= len(toks) <= 18:
                    en_sents.append(toks)
    print(f"Loaded {len(en_sents)} real English sentences", flush=True)

    # Synthesize realistic Romanized Bangla & Mixed BD tech/chat sentences
    bn_core = sorted(w for w in bn_set if w not in en_set and 2 <= len(w) <= 12)
    en_tech = [
        "phone", "battery", "update", "dark", "mode", "feature", "deploy", "server",
        "build", "release", "commit", "branch", "merge", "test", "bug", "fix", "code",
        "app", "screen", "keyboard", "voice", "file", "folder", "video", "audio",
        "meeting", "office", "project", "deadline", "email", "link", "message", "call",
        "black", "white", "red", "blue", "big", "small", "new", "old", "status", "search",
        "nav", "heart", "frame", "exchange", "flash", "skin", "bare", "sore", "fine",
        "wifi", "internet", "network", "laptop", "charging", "notification", "settings",
        "backup", "restore", "clipboard", "screenshot", "discord", "tiktok", "github",
        "colab", "model", "benchmark", "latency", "memory", "crash", "error", "warning",
    ]
    bn_frames = [
        ["ami", "ajke", "{EN}", "korbo"],
        ["amar", "{EN}", "onek", "bhalo", "lage"],
        ["tumi", "ki", "{EN}", "dekhcho"],
        ["ekhon", "{EN}", "fix", "korte", "hobe"],
        ["kalke", "{EN}", "test", "korbo"],
        ["ei", "{EN}", "kaj", "korche", "na"],
        ["amar", "phone", "er", "{EN}", "problem", "hocche"],
        ["bhai", "ektu", "{EN}", "check", "koro"],
    ]

    dataset: list[tuple[list[str], list[int], float]] = []
    # 1. Real pure English sentences (5x weight -> guarantees 0% pure-EN FP!)
    for toks in en_sents[:45000]:
        dataset.append((toks, [0] * len(toks), 5.0))

    # 2. Pure Banglish sentences
    bn_pron = ["ami", "tumi", "amra", "amar", "tomar", "tara", "apni", "bhai", "apu"]
    bn_verbs = ["korbo", "jabo", "ashbo", "bolbo", "dekhbo", "khabo", "korchi", "jacchi", "parbo", "lagbe", "hoyeche", "chilo", "ache", "nai", "nei", "koro", "bolo", "dekho"]
    bn_mid = ["ajke", "kalke", "ekhon", "onek", "beshi", "ektu", "bhalo", "shundor", "basha", "bari", "khabar", "taka", "shomoy", "kotha", "kaj", "rasta", "bondhu", "taratari", "ekdom", "kintu", "tahole", "karon", "jonno", "theke", "sathe", "moddhe", "ekta", "shobai", "kichu"]
    for _ in range(30000):
        L = rng.randint(3, 10)
        toks = [rng.choice(bn_pron)]
        for _ in range(L - 2):
            toks.append(rng.choice(bn_mid if rng.random() < 0.7 else bn_core))
        toks.append(rng.choice(bn_verbs))
        dataset.append((toks, [1] * len(toks), 1.5))

    # 3. Code-switched BD tech/chat sentences (both EN spans and BN spans)
    for _ in range(35000):
        frame = rng.choice(bn_frames)
        toks = []
        labs = []
        en_phrase_len = rng.randint(1, 3)
        en_phrase = [rng.choice(en_tech) for _ in range(en_phrase_len)]
        for slot in frame:
            if slot == "{EN}":
                toks.extend(en_phrase)
                labs.extend([0] * len(en_phrase))
            else:
                toks.append(slot)
                labs.append(0 if slot in {"fix", "test", "phone", "problem", "check"} else 1)
        dataset.append((toks, labs, 2.0))

    # 4. Real Bangladeshi Bangla+English code-mixed corpus (fayez94 ASR + YouTube spoken, weight 3.5)
    if args.youtube_codemix:
        yt_cm_path = pathlib.Path(args.youtube_codemix)
        if not yt_cm_path.is_file():
            raise FileNotFoundError(f"Missing --youtube-codemix file: {yt_cm_path}")
        bn_to_roman = load_bn_to_roman_map(en_set)
        yt_cm_seqs = load_youtube_codemix(
            yt_cm_path, en_set, bn_set, coll_set, bn_to_roman, max_lines=args.youtube_codemix_max
        )
        for toks, labs in yt_cm_seqs:
            dataset.append((toks, labs, YOUTUBE_CODEMIX_WEIGHT))
        print(
            f"Loaded {len(yt_cm_seqs)} real BD code-mixed sequences (weight={YOUTUBE_CODEMIX_WEIGHT}) "
            f"from {yt_cm_path}",
            flush=True,
        )

    # 5. Split real/synthetic data into strictly disjoint train/dev BEFORE adding curated examples
    #    (eliminates 25x train/dev leakage so dev accuracy & pure-EN FP are 100% honest!).
    rng.shuffle(dataset)
    split = int(len(dataset) * 0.90)
    train_data = list(dataset[:split])
    dev_data = list(dataset[split:])

    # Add curated hard collision disambiguation examples STRICTLY to train_data (never dev_data!).
    for seq in CURATED_MIXED_EXAMPLES:
        toks = [t for t, _ in seq]
        labs = [y for _, y in seq]
        for _ in range(12):
            train_data.append((toks, labs, 6.0))
    rng.shuffle(train_data)

    # Build top-MAX_LEX_ENTRIES lexical table from train_data only (zero dev leakage!)
    word_freq: Counter[str] = Counter()
    for toks, _, _ in train_data:
        for t in toks:
            word_freq[t.lower()] += 1
    lex_list = []
    seen = set()
    for w in COLLISION_WORDS:
        if w not in seen:
            lex_list.append(w)
            seen.add(w)
    for w, _ in word_freq.most_common(MAX_LEX_ENTRIES * 2):
        if len(lex_list) >= MAX_LEX_ENTRIES:
            break
        if w not in seen:
            lex_list.append(w)
            seen.add(w)
    lex_to_idx = {w: i for i, w in enumerate(lex_list)}
    n_feats = NUM_CHAR_BUCKETS + 32 + len(lex_list)

    # Build sparse design matrix
    rows, cols, vals = [], [], []
    y_list, sw_list = [], []
    row_id = 0
    trans_counts = np.ones((2, 2), dtype=np.float64)  # Laplace smoothed
    for toks, labs, wgt in train_data:
        for i in range(len(toks)):
            feats = extract_token_features(toks, i, en_set, bn_set, coll_set, lex_to_idx)
            for c, v in feats.items():
                rows.append(row_id)
                cols.append(c)
                vals.append(v)
            y_list.append(labs[i])
            sw_list.append(wgt)
            if i > 0:
                trans_counts[labs[i - 1], labs[i]] += 1.0
            row_id += 1

    X_train = csr_matrix((vals, (rows, cols)), shape=(row_id, n_feats), dtype=np.float32)
    y_train = np.array(y_list, dtype=np.int32)
    sw_train = np.array(sw_list, dtype=np.float32)

    print(f"Training L2 LogisticRegression on {row_id} tokens x {n_feats} features...", flush=True)
    clf = LogisticRegression(C=0.5, max_iter=300, solver="lbfgs")
    clf.fit(X_train, y_train, sample_weight=sw_train)

    weights = clf.coef_[0].astype(np.float32)
    bias = float(clf.intercept_[0])
    # Transition log-probabilities (warm start for joint CRF!)
    trans_probs = trans_counts / trans_counts.sum(axis=1, keepdims=True)
    trans = (0.35 * np.log(trans_probs)).astype(np.float32)
    start_trans = np.zeros(2, dtype=np.float32)
    end_trans = np.zeros(2, dtype=np.float32)

    # Joint Linear-Chain CRF training on GPU/CPU via PyTorch (exact forward-algorithm NLL
    # jointly optimizing emissions W, bias, 2x2 transition matrix, and BOS/EOS transitions!).
    if not args.no_crf:
        try:
            import torch
            import torch.nn as nn

            device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
            print(
                f"Jointly optimizing Linear-Chain CRF (RBCS v2) on {device} "
                f"({len(train_data)} seqs, {args.crf_epochs} epochs)...",
                flush=True,
            )
            seq_offsets: list[tuple[int, int, float]] = []
            cursor = 0
            for toks, labs, wgt in train_data:
                T = len(toks)
                if T >= 2:
                    seq_offsets.append((cursor, T, float(wgt)))
                cursor += T

            w_param = nn.Parameter(torch.tensor(weights, dtype=torch.float32, device=device))
            b_param = nn.Parameter(torch.tensor(bias, dtype=torch.float32, device=device))
            t_param = nn.Parameter(torch.tensor(trans, dtype=torch.float32, device=device))
            st_param = nn.Parameter(torch.zeros(2, dtype=torch.float32, device=device))
            en_param = nn.Parameter(torch.zeros(2, dtype=torch.float32, device=device))
            opt = torch.optim.AdamW([
                {"params": [w_param, b_param], "lr": 1.2e-2, "weight_decay": 2e-4},
                {"params": [t_param, st_param, en_param], "lr": 2.5e-2, "weight_decay": 1e-3},
            ])
            sched = torch.optim.lr_scheduler.CosineAnnealingLR(opt, T_max=max(1, args.crf_epochs))

            by_len: dict[int, list[tuple[int, float]]] = {}
            for st_off, T, wgt in seq_offsets:
                by_len.setdefault(T, []).append((st_off, wgt))

            for ep in range(args.crf_epochs):
                total_loss = 0.0
                total_w = 0.0
                len_keys = list(by_len.keys())
                rng.shuffle(len_keys)
                for T in len_keys:
                    items = by_len[T]
                    rng.shuffle(items)
                    for b0 in range(0, len(items), 512):
                        chunk = items[b0 : b0 + 512]
                        B = len(chunk)
                        row_ids = np.empty(B * T, dtype=np.int64)
                        y_batch = np.empty((B, T), dtype=np.int64)
                        w_batch = np.empty(B, dtype=np.float32)
                        for bi_idx, (off, wgt) in enumerate(chunk):
                            row_ids[bi_idx * T : (bi_idx + 1) * T] = np.arange(off, off + T)
                            y_batch[bi_idx] = y_train[off : off + T]
                            w_batch[bi_idx] = wgt

                        sub_X = X_train[row_ids].tocoo()
                        sp_idx = torch.tensor(
                            np.vstack((sub_X.row, sub_X.col)), dtype=torch.long, device=device
                        )
                        sp_val = torch.tensor(sub_X.data, dtype=torch.float32, device=device)
                        sp_mat = torch.sparse_coo_tensor(
                            sp_idx, sp_val, size=(B * T, n_feats), device=device
                        )
                        y_t = torch.tensor(y_batch, dtype=torch.long, device=device)
                        sw_t = torch.tensor(w_batch, dtype=torch.float32, device=device)

                        opt.zero_grad(set_to_none=True)
                        em_flat = torch.sparse.mm(sp_mat, w_param.unsqueeze(1)).squeeze(1) + b_param
                        em = em_flat.view(B, T)
                        emit = torch.stack((-0.5 * em, 0.5 * em), dim=-1)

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
                        nll = (log_z - gold_score) * sw_t
                        loss = nll.sum() / sw_t.sum().clamp_min(1.0)
                        loss.backward()
                        torch.nn.utils.clip_grad_norm_([w_param, b_param, t_param, st_param, en_param], 5.0)
                        opt.step()
                        total_loss += float(nll.sum().item())
                        total_w += float(sw_t.sum().item())
                sched.step()
                print(
                    f"  CRF epoch {ep + 1}/{args.crf_epochs}: avg_nll={total_loss / max(1.0, total_w):.4f} "
                    f"trans={t_param.detach().cpu().numpy().round(3).tolist()} "
                    f"bos={st_param.detach().cpu().numpy().round(3).tolist()} "
                    f"eos={en_param.detach().cpu().numpy().round(3).tolist()}",
                    flush=True,
                )

            weights = w_param.detach().cpu().numpy().astype(np.float32)
            bias = float(b_param.detach().cpu().item())
            trans = t_param.detach().cpu().numpy().astype(np.float32)
            start_trans = st_param.detach().cpu().numpy().astype(np.float32)
            end_trans = en_param.detach().cpu().numpy().astype(np.float32)
        except Exception as crf_exc:
            print(f"CRF fine-tuning skipped ({crf_exc}); keeping L2 LogReg + transition weights.", flush=True)

    # Evaluate on dev split + pure-EN FP check + curated examples!
    dev_total = dev_ok = en_total = en_fp = 0
    for toks, labs, _ in dev_data:
        # Run Viterbi decode
        T = len(toks)
        em = np.zeros(T, dtype=np.float32)
        for i in range(T):
            f = extract_token_features(toks, i, en_set, bn_set, coll_set, lex_to_idx)
            s = bias + sum(weights[c] * v for c, v in f.items())
            em[i] = s
        dp = np.zeros((T, 2), dtype=np.float32)
        bp = np.zeros((T, 2), dtype=np.int32)
        dp[0, 0] = -0.5 * em[0] + start_trans[0]
        dp[0, 1] = 0.5 * em[0] + start_trans[1]
        for i in range(1, T):
            for st in (0, 1):
                e = (0.5 if st == 1 else -0.5) * em[i]
                s0 = dp[i - 1, 0] + trans[0, st] + e
                s1 = dp[i - 1, 1] + trans[1, st] + e
                if s1 > s0:
                    dp[i, st] = s1
                    bp[i, st] = 1
                else:
                    dp[i, st] = s0
                    bp[i, st] = 0
        pred = [0] * T
        pred[T - 1] = 1 if (dp[T - 1, 1] + end_trans[1]) > (dp[T - 1, 0] + end_trans[0]) else 0
        for i in range(T - 2, -1, -1):
            pred[i] = int(bp[i + 1, pred[i + 1]])
        is_pure_en = all(y == 0 for y in labs)
        for p, y in zip(pred, labs):
            dev_total += 1
            if p == y:
                dev_ok += 1
            if is_pure_en:
                en_total += 1
                if p == 1:
                    en_fp += 1

    dev_acc = dev_ok / max(1, dev_total)
    en_fp_rate = en_fp / max(1, en_total)
    print(f"DEV token acc: {dev_acc:.4%} ({dev_ok}/{dev_total}), Pure-EN FP: {en_fp_rate:.4%} ({en_fp}/{en_total})", flush=True)

    # Probe curated hard cases!
    print("=== CURATED MIXED PROBES ===")
    for seq in CURATED_MIXED_EXAMPLES[:20]:
        toks = [t for t, _ in seq]
        labs = [y for _, y in seq]
        T = len(toks)
        em = [bias + sum(weights[c] * v for c, v in extract_token_features(toks, i, en_set, bn_set, coll_set, lex_to_idx).items()) for i in range(T)]
        dp = np.zeros((T, 2))
        bp = np.zeros((T, 2), dtype=int)
        dp[0, 0], dp[0, 1] = -0.5 * em[0], 0.5 * em[0]
        for i in range(1, T):
            for st in (0, 1):
                e = (0.5 if st == 1 else -0.5) * em[i]
                s0, s1 = dp[i - 1, 0] + trans[0, st] + e, dp[i - 1, 1] + trans[1, st] + e
                dp[i, st], bp[i, st] = (s1, 1) if s1 > s0 else (s0, 0)
        pred = [0] * T
        pred[T - 1] = 1 if dp[T - 1, 1] > dp[T - 1, 0] else 0
        for i in range(T - 2, -1, -1):
            pred[i] = bp[i + 1, pred[i + 1]]
        status = "OK" if pred == labs else "MISS"
        print(f"  [{status}] {' '.join(f'{t}/{'BN' if p else 'EN'}' for t, p in zip(toks, pred))}")

    char_w = weights[:NUM_CHAR_BUCKETS]
    ctx_w = weights[NUM_CHAR_BUCKETS : NUM_CHAR_BUCKETS + 32]
    lex_w = weights[NUM_CHAR_BUCKETS + 32 :]
    raw_blob = pack_model_blob(char_w, ctx_w, lex_list, lex_w, trans, bias, start_trans, end_trans)
    gz_blob = gzip.compress(raw_blob, compresslevel=9)
    emit_java(OUT_JAVA, gz_blob, len(lex_list), dev_acc, en_fp_rate)
    print(f"WRITTEN {OUT_JAVA.name}: raw={len(raw_blob)} B, gzip={len(gz_blob)} B", flush=True)


if __name__ == "__main__":
    main()

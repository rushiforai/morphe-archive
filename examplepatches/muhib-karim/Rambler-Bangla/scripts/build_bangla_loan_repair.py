#!/usr/bin/env python3
"""Builds Rambler Bangla's Tier 3A RBLR v1 Bengali-script Loanword Repair table.

Produces GboardRamblerLoanRepairData.java (RBLR v1 binary + gzip level 9 + Base64
chunked at 48,000 chars, 100% offline, zero native dependencies):

  Header (>4sHHII, 16 bytes):
    - magic            : b"RBLR" (4 bytes)
    - version          : uint16 = 1
    - flags            : uint16 = 0
    - entry_count      : uint32 = number of bad_bn -> canonical_bn pairs
    - payload_utf8_len : uint32 = byte length of UTF-8 payload
  Payload (payload_utf8_len bytes):
    - Sorted '\\n'-delimited "bad_bn\\tcanonical_bn" UTF-8 pairs.

Safety invariants enforced at build time:
  - ZERO bad_bn inside the 150k valid Bengali lexicon (GboardRamblerBanglaLexiconData)
  - ZERO bad_bn inside locked benchmark expected outputs (tests/dictation/*.jsonl)
  - ZERO overlap set(keys) & set(values) == empty (strict idempotency f(f(x)) == f(x))
  - ZERO corruption of Bengali-inflected curated loanwords or valid stem+enclitic forms

Usage:
    python3 scripts/build_bangla_loan_repair.py
    python3 scripts/build_bangla_loan_repair.py --input path/to/rblr_v1_pairs.tsv
"""
from __future__ import annotations

import argparse
import base64
from collections import defaultdict
import gzip
import json
import pathlib
import re
import struct
import sys
import unicodedata

REPO = pathlib.Path(__file__).resolve().parent.parent
JAVA_DIR = (
    REPO
    / "extensions/rambler-enhancements/src/main/java/com/akshaykadam/pixelboard/extension/rambler"
)
LEXICON_JAVA = JAVA_DIR / "GboardRamblerBanglaLexiconData.java"
LOAN_SPELL_JAVA = JAVA_DIR / "GboardRamblerLoanSpell.java"
LOAN_TABLE_JAVA = JAVA_DIR / "GboardRamblerLoanTableData.java"
OUT_JAVA = JAVA_DIR / "GboardRamblerLoanRepairData.java"
DICTATION_DIR = REPO / "tests/dictation"

MAGIC = b"RBLR"
VERSION = 1
FLAGS = 0
HEADER_FMT = ">4sHHII"
HEADER_SIZE = struct.calcsize(HEADER_FMT)
CHUNK_SIZE = 48000

BN_TOKEN_RE = re.compile(r"[\u0980-\u09ff\u200c\u200d]+")
CLEAN_BN_WORD_RE = re.compile(r"^[\u0980-\u09ff\u200c\u200d]+$")
JAVA_STR_RE = re.compile(r'"((?:[^"\\]|\\.)*)"')
UNICODE_ESC_RE = re.compile(r"\\u([0-9a-fA-F]{4})")

# Exact 20 Bengali enclitics/case suffixes supported by GboardRamblerLoanRepair.repairWord(),
# ordered longest-first.
ENCLITIC_SUFFIXES: tuple[str, ...] = (
    "গুলোতে", "গুলোকে", "গুলোর", "গুলো", "গুলা",
    "টাকে", "টাতে", "টার", "টির", "টায়", "টাও", "টাই",
    "টা", "টি", "ের", "কে", "তে", "র", "ও", "ই",
)

# Broader Bengali inflection suffixes (matching GboardRamblerLoanSpell.LOAN_BN_INFLECT_SUFFIXES)
# so auto-generated variants never overwrite valid inflected loanwords (e.g. আপডেটে, মেসেজে, ফোনে).
PROTECTED_INFLECT_SUFFIXES: tuple[str, ...] = (
    "গুলোতে", "গুলোকে", "গুলোর", "গুলো", "গুলা",
    "টাকে", "টাতে", "টার", "টির", "টায়", "টাই", "টাও", "টা", "টি",
    "দের", "য়ের", "য়ে", "তে", "কে", "ের", "ে", "র", "য়", "ও", "ই",
)

# Native Bengali words that appear in OVERRIDE/CURATED_BANGLA_LOANS (in addition to
# NATIVE_BN_HOMOGRAPHS parsed from GboardRamblerLoanSpell.java) and must never be
# emitted as canonical loanword targets.
EXCLUDED_NATIVE_TARGETS: frozenset[str] = frozenset({
    "বাংলা",
    "বাংলাদেশ",
    "আল্লাহ",
})

# Core verified LLM/ASR Bengali-script loanword transliteration repairs.
VERIFIED_SEEDS: tuple[tuple[str, str], ...] = (
    ("অ্যাকুরাতে", "অ্যাকিউরেট"),
    ("আকুরাতে", "অ্যাকিউরেট"),
    ("অ্যাকুরেট", "অ্যাকিউরেট"),
    ("কনভেরসেতিওন", "কনভারসেশন"),
    ("কনভারসেতিওন", "কনভারসেশন"),
    ("ইম্প্রুভে", "ইমপ্রুভ"),
    ("ইমপ্রুভে", "ইমপ্রুভ"),
    ("ভিদেওশ", "ভিডিওস"),
    ("ভিদেওস", "ভিডিওস"),
    ("পদকুস্ত", "পডকাস্ট"),
    ("পডকুস্ত", "পডকাস্ট"),
    ("পদকস্ত", "পডকাস্ট"),
    ("আউতনমৌসল্য", "অটোনোমাসলি"),
    ("আউতনমাসলি", "অটোনোমাসলি"),
    ("আটনমস", "অটোনোমাস"),
    ("মাল্টপল", "মাল্টিপল"),
    ("পাউআরফাল", "পাওয়ারফুল"),
    ("অ্যামবিশিস", "অ্যাম্বিশাস"),
    ("ডিকটাতে", "ডিক্টেট"),
    ("ডিকতাতে", "ডিক্টেট"),
    ("পেরালেল", "প্যারালেল"),
    ("আগ্রেসিভ", "অ্যাগ্রেসিভ"),
    ("আডভ্যানসড", "অ্যাডভান্সড"),
    ("মেথোডস", "মেথডস"),
    ("রিসর্সিজ", "রিসোর্সেস"),
    ("রিসর্সেজ", "রিসোর্সেস"),
    ("ফ্যাক্টারি", "ফ্যাক্টরি"),
    ("ইষু", "ইস্যু"),
    ("ইম্পলিমেন্টেড", "ইমপ্লিমেন্টেড"),
    ("ইম্পলিমেন্ট", "ইমপ্লিমেন্ট"),
    ("উঠবের", "ইউটিউবের"),
)

# High-precision companion repairs for verified seeds (e.g. inflected forms of ইষু when
# bare ইষু is present in the 150k root lexicon, plus closely related real-device variants).
COMPANION_SEEDS: tuple[tuple[str, str], ...] = (
    ("একুরেত", "অ্যাকিউরেট"),
    ("অ্যাকুরেত", "অ্যাকিউরেট"),
    ("আকিউরেট", "অ্যাকিউরেট"),
    ("অ্যাকিয়ারাট", "অ্যাকিউরেট"),
    ("অ্যাকিয়ারটলি", "অ্যাকিউরেটলি"),
    ("অ্যাকুরেটলি", "অ্যাকিউরেটলি"),
    ("কলিএনত", "ক্লায়েন্ট"),
    ("এভেরয়থিং", "এভরিথিং"),
    ("ইশু", "ইস্যু"),
    ("ইশুজ", "ইস্যুজ"),
    ("ইসু", "ইস্যু"),
    ("ইসসু", "ইস্যু"),
    ("ইস্সু", "ইস্যু"),
    ("ইষুটা", "ইস্যুটা"),
    ("ইষুটার", "ইস্যুটার"),
    ("ইষুটাকে", "ইস্যুটাকে"),
    ("ইষুটাতে", "ইস্যুটাতে"),
    ("ইষুর", "ইস্যুর"),
    ("ইষুগুলো", "ইস্যুগুলো"),
    ("ইষুগুলোর", "ইস্যুগুলোর"),
    ("পডকাষ্ট", "পডকাস্ট"),
    ("পদকাস্ট", "পডকাস্ট"),
    ("পডকাস্ত", "পডকাস্ট"),
    ("পদকাস্ত", "পডকাস্ট"),
    ("অটোনোমস", "অটোনোমাস"),
    ("অটোনমাস", "অটোনোমাস"),
    ("অটোনমাসলি", "অটোনোমাসলি"),
    ("অটোনোমসলি", "অটোনোমাসলি"),
    ("মাল্টিপাল", "মাল্টিপল"),
    ("মালটিপল", "মাল্টিপল"),
    ("মাল্টিপোল", "মাল্টিপল"),
    ("পাউয়ারফুল", "পাওয়ারফুল"),
    ("পাওয়ারফাল", "পাওয়ারফুল"),
    ("অ্যাম্বিসাস", "অ্যাম্বিশাস"),
    ("অ্যাম্বিশিস", "অ্যাম্বিশাস"),
    ("এম্বিশাস", "অ্যাম্বিশাস"),
    ("ডিক্টাটে", "ডিক্টেট"),
    ("ডিকটেট", "ডিক্টেট"),
    ("ডিকতেট", "ডিক্টেট"),
    ("পারালেল", "প্যারালেল"),
    ("এগ্রেসিভ", "অ্যাগ্রেসিভ"),
    ("আডভান্সড", "অ্যাডভান্সড"),
    ("আডভ্যানস্ট", "অ্যাডভান্সড"),
    ("অ্যাডভ্যান্সড", "অ্যাডভান্সড"),
    ("রিসোর্সিস", "রিসোর্সেস"),
    ("রিসোর্সেজ", "রিসোর্সেস"),
    ("ফ্যাক্টোরি", "ফ্যাক্টরি"),
    ("ফেক্টরি", "ফ্যাক্টরি"),
    ("ইম্প্রুভড", "ইমপ্রুভড"),
    ("ইম্প্রুভিং", "ইমপ্রুভিং"),
    ("ইম্প্রুভমেন্ট", "ইমপ্রুভমেন্ট"),
    ("ইমপ্রুভমেন্ত", "ইমপ্রুভমেন্ট"),
    ("কন্টিনিউঅসলি", "কন্টিনিউয়াসলি"),
    ("কন্টিনিউয়সলি", "কন্টিনিউয়াসলি"),
    ("কনটিনিউয়াসলি", "কন্টিনিউয়াসলি"),
    ("কাস্টোমাইজ", "কাস্টমাইজ"),
    ("কাস্টোমাইজড", "কাস্টমাইজড"),
    ("কাস্টমাইজে", "কাস্টমাইজ"),
    ("ইউটিলাইজে", "ইউটিলাইজ"),
    ("ইউতিলাইজ", "ইউটিলাইজ"),
    ("প্রাইঅরটি", "প্রায়োরিটি"),
    ("প্রাইওরিটি", "প্রায়োরিটি"),
    ("প্রাইয়োরিটি", "প্রায়োরিটি"),
    ("প্রায়রিটি", "প্রায়োরিটি"),
    ("পার্মিশন", "পারমিশন"),
    ("পারমিসন", "পারমিশন"),
    ("ক্রিতিক", "ক্রিটিক"),
    ("স্বার্ম", "সোয়ার্ম"),
    ("রেজুম", "রিজিউম"),
    ("রিসুম", "রিজিউম"),
    ("রেসুমে", "রিজিউম"),
    ("রিভু", "রিভিউ"),
    ("রিভেউ", "রিভিউ"),
    ("জেমিনাই", "জেমিনি"),
    ("বান্চ", "বাঞ্চ"),
)


def nfc(text: str) -> str:
    return unicodedata.normalize("NFC", text)


def _decode_java_string(raw: str) -> str:
    s = UNICODE_ESC_RE.sub(lambda m: chr(int(m.group(1), 16)), raw)
    s = s.replace("\\'", "'").replace('\\"', '"').replace("\\\\", "\\")
    return nfc(s)


def is_clean_bn_word(word: str, min_len: int = 3) -> bool:
    if not word or len(word) < min_len or len(word) > 48:
        return False
    if not CLEAN_BN_WORD_RE.match(word):
        return False
    # Reject illegal jofola (\u09cd\u09df), hasanta before independent vowel, trailing hasanta, double nukta.
    if word.endswith("\u09cd") or "\u09bc\u09bc" in word:
        return False
    for bad in (
        "\u09cd\u09df",
        "\u09cd\u0985",
        "\u09cd\u0986",
        "\u09cd\u0987",
        "\u09cd\u0988",
        "\u09cd\u0989",
        "\u09cd\u098a",
        "\u09cd\u098f",
        "\u09cd\u0990",
        "\u09cd\u0993",
        "\u09cd\u0994",
    ):
        if bad in word:
            return False
    for i, ch in enumerate(word):
        if ch == "\u09cd":
            if i == 0 or i + 1 >= len(word):
                return False
            prev = word[i - 1]
            nxt = word[i + 1]
            prev_cons = ("\u0995" <= prev <= "\u09b9") or ("\u09dc" <= prev <= "\u09df")
            nxt_cons = ("\u0995" <= nxt <= "\u09b9") or ("\u09dc" <= nxt <= "\u09de")
            # Allow standard Bengali অ্যা/এ্যা (\u0985/\u098f + \u09cd + \u09af + \u09be)
            is_ae_jofola = (
                prev in ("\u0985", "\u098f")
                and nxt == "\u09af"
                and i + 2 < len(word)
                and word[i + 2] == "\u09be"
            )
            if not is_ae_jofola and not (prev_cons and nxt_cons):
                return False
            if nxt == "\u09af" and i + 2 < len(word) and word[i + 2] == "\u09bc":
                return False
        if ("\u09be" <= ch <= "\u09cc") or ch == "\u09d7":
            if i == 0:
                return False
            prev = word[i - 1]
            is_base = (
                ("\u0995" <= prev <= "\u09b9")
                or ("\u09dc" <= prev <= "\u09df")
                or prev == "\u09bc"
            )
            if not is_base:
                return False
    return True


def is_suffix_compatible(stem: str, suf: str) -> bool:
    """Exact mirror of GboardRamblerBanglaLexicon.isSuffixCompatible(stem, suf)."""
    if not stem:
        return False
    last = stem[-1]
    if last in ("\u09cd", "\u0981"):
        return False
    vowel_sign_end = ("\u09be" <= last <= "\u09cc") or last == "\u09d7"
    indep_vowel_end = "\u0985" <= last <= "\u0994"
    if suf in ("\u09c7\u09b0", "\u09c7"):
        return (
            not vowel_sign_end
            and not indep_vowel_end
            and last not in ("\u09ce", "\u0982", "\u0983")
        )
    if suf in ("\u09af\u09bc\u09c7\u09b0", "\u09af\u09bc\u09c7"):
        return last == "\u0982" or vowel_sign_end or indep_vowel_end
    if suf in ("\u09af\u09bc", "\u09b0"):
        return vowel_sign_end or indep_vowel_end
    return True


def skeleton1(word: str) -> str:
    """Mirror of GboardRamblerBanglaLexicon.skeleton1()."""
    w = nfc(word)
    out: list[str] = []
    i = 0
    n = len(w)
    while i < n:
        c = w[i]
        if i + 1 < n and w[i + 1] == "\u09bc":
            if c in ("\u09a1", "\u09a2"):
                out.append("\u09b0")
                i += 2
                continue
            if c == "\u09af":
                out.append("\u09df")
                i += 2
                continue
        if c in ("\u09b6", "\u09b7"):
            out.append("\u09b8")
        elif c == "\u09a3":
            out.append("\u09a8")
        elif c == "\u09c0":
            out.append("\u09bf")
        elif c == "\u0988":
            out.append("\u0987")
        elif c == "\u09c2":
            out.append("\u09c1")
        elif c == "\u098a":
            out.append("\u0989")
        elif c == "\u09af":
            out.append("\u099c")
        elif c in ("\u09dc", "\u09dd"):
            out.append("\u09b0")
        elif c == "\u09ce":
            out.append("\u09a4")
        elif c == "\u0999":
            out.append("\u0982")
        elif c == "\u0981":
            pass
        else:
            out.append(c)
        i += 1
    return "".join(out)


_ASP_FOLD = str.maketrans({
    "\u099d": "\u099c",
    "\u09ad": "\u09ac",
    "\u0996": "\u0995",
    "\u0998": "\u0997",
    "\u09a5": "\u09a4",
    "\u09a7": "\u09a6",
    "\u099b": "\u099a",
    "\u09ab": "\u09aa",
    "\u09a0": "\u099f",
    "\u09a2": "\u09a1",
})


def skeleton2(word: str) -> str:
    """Mirror of GboardRamblerBanglaLexicon.skeleton2()."""
    w = nfc(word)
    pre: list[str] = []
    i = 0
    n = len(w)
    while i < n:
        c = w[i]
        if (
            i + 2 < n
            and w[i + 1] == "\u09cd"
            and w[i + 2] == "\u09af"
            and (i + 3 >= n or w[i + 3] != "\u09bc")
        ):
            pre.append(c)
            if i + 3 >= n or w[i + 3] != "\u09be":
                pre.append("\u09c7")
            i += 3
            continue
        pre.append(c)
        i += 1
    s1 = skeleton1("".join(pre))
    out: list[str] = []
    i = 0
    m = len(s1)
    while i < m:
        c = s1[i].translate(_ASP_FOLD)
        if i + 2 < m and s1[i + 1] == "\u09cd" and c == s1[i + 2].translate(_ASP_FOLD):
            out.append(c)
            i += 3
            continue
        out.append(c)
        i += 1
    return "".join(out)


def _decode_java_chunks(java_path: pathlib.Path, anchor: str) -> bytes:
    src = java_path.read_text(encoding="utf-8")
    idx = src.index(anchor)
    end = src.index("};", idx)
    b64 = "".join(re.findall(r'"([^"]+)"', src[idx:end]))
    return gzip.decompress(base64.b64decode(b64))


def load_valid_lexicon(lexicon_java: pathlib.Path = LEXICON_JAVA) -> set[str]:
    raw = _decode_java_chunks(lexicon_java, "validDeltaGzipBase64Chunks()").decode("utf-8")
    valid: set[str] = set()
    prev = ""
    for line in raw.splitlines():
        if not line:
            continue
        prefix_len = ord(line[0]) - 33
        w = nfc(prev[:prefix_len] + line[1:])
        valid.add(w)
        prev = w
    return valid


def load_spoken_lexicon(lexicon_java: pathlib.Path = LEXICON_JAVA) -> list[str]:
    raw = _decode_java_chunks(lexicon_java, "spokenGzipBase64Chunks()").decode("utf-8")
    return [nfc(line) for line in raw.splitlines() if line]


def _parse_java_map_block(src: str, anchor: str) -> dict[str, str]:
    idx = src.index(anchor)
    open_paren = src.index("map(", idx)
    end_stmt = src.index(");", open_paren)
    block = src[open_paren:end_stmt]
    strings = [_decode_java_string(m.group(1)) for m in JAVA_STR_RE.finditer(block)]
    out: dict[str, str] = {}
    for i in range(0, len(strings) - 1, 2):
        out[strings[i].lower()] = strings[i + 1]
    return out


def _parse_java_set_block(src: str, anchor: str) -> set[str]:
    idx = src.index(anchor)
    open_paren = src.index("asList(", idx)
    end_stmt = src.index("));", open_paren)
    block = src[open_paren:end_stmt]
    return {_decode_java_string(m.group(1)) for m in JAVA_STR_RE.finditer(block)}


def parse_loan_spell_java(
    loan_spell_java: pathlib.Path = LOAN_SPELL_JAVA,
) -> tuple[dict[str, str], dict[str, str], dict[str, str], set[str]]:
    src = loan_spell_java.read_text(encoding="utf-8")
    override_map = _parse_java_map_block(src, "OVERRIDE = map(")
    curated_map = _parse_java_map_block(src, "CURATED_BANGLA_LOANS = map(")
    contractions_map = _parse_java_map_block(src, "CONTRACTIONS = map(")
    native_homographs = _parse_java_set_block(src, "NATIVE_BN_HOMOGRAPHS =")
    return override_map, curated_map, contractions_map, native_homographs


def load_benchmark_expected_tokens(dictation_dir: pathlib.Path = DICTATION_DIR) -> set[str]:
    tokens: set[str] = set()
    if not dictation_dir.is_dir():
        return tokens
    for path in sorted(dictation_dir.glob("*.jsonl")):
        for line in path.read_text(encoding="utf-8").splitlines():
            line = line.strip()
            if not line:
                continue
            row = json.loads(line)
            for key in ("expected", "say"):
                val = row.get(key)
                if isinstance(val, str):
                    for tok in BN_TOKEN_RE.findall(nfc(val)):
                        tokens.add(tok)
            must_contain = row.get("must_contain")
            if isinstance(must_contain, list):
                for item in must_contain:
                    if isinstance(item, str):
                        for tok in BN_TOKEN_RE.findall(nfc(item)):
                            tokens.add(tok)
    return tokens


# --- Systematic Avro-literal, silent-e, dentalized & loan-orthography generators ---

_AVRO_CONSONANTS: dict[str, str] = {
    "b": "ব",
    "c": "ক",
    "d": "দ",
    "f": "ফ",
    "g": "গ",
    "h": "হ",
    "j": "জ",
    "k": "ক",
    "l": "ল",
    "m": "ম",
    "n": "ন",
    "p": "প",
    "q": "ক",
    "r": "র",
    "s": "স",
    "t": "ত",
    "v": "ভ",
    "w": "ও",
    "x": "ক্স",
    "y": "য়",
    "z": "জ",
}

_AVRO_INDEP_VOWELS: dict[str, str] = {
    "a": "আ",
    "e": "এ",
    "i": "ই",
    "o": "ও",
    "u": "উ",
    "ee": "ঈ",
    "oo": "উ",
    "ou": "ঔ",
    "au": "আউ",
    "ai": "আই",
    "oi": "ঐ",
    "ei": "এই",
}

_AVRO_KAR_VOWELS: dict[str, str] = {
    "a": "া",
    "e": "ে",
    "i": "ি",
    "o": "ো",
    "u": "ু",
    "ee": "ী",
    "oo": "ু",
    "ou": "ৌ",
    "au": "ৌ",
    "ai": "াই",
    "oi": "ৈ",
    "ei": "েই",
}

_AVRO_CONJUNCT_PAIRS: frozenset[str] = frozenset({
    "pr", "tr", "dr", "kr", "cr", "gr", "fr", "br",
    "pl", "cl", "kl", "fl", "bl", "gl", "sl",
    "st", "sp", "sk", "sc", "sm", "sn", "sw",
    "nt", "nd", "ns", "nc", "nk", "ng", "nf", "nj", "nv",
    "mp", "mb", "mf",
    "ct", "kt", "pt", "ft", "lt", "ld", "lp", "lk", "lm", "ls",
    "rt", "rd", "rk", "rc", "rg", "rm", "rn", "rp", "rs", "rv", "rl",
})


def avro_literal(en: str, *, use_conjuncts: bool = True, retroflex: bool = False, initial_ae: bool = False) -> str:
    """Letter-by-letter Avro phonetic transliteration matching naive LLM/Avro errors."""
    s = en.lower()
    out: list[str] = []
    i = 0
    n = len(s)
    last_is_cons = False

    def emit_cons(bn: str, next_joins: bool = False) -> None:
        nonlocal last_is_cons
        if use_conjuncts and last_is_cons and next_joins and out:
            out.append("\u09cd")
        out.append(bn)
        last_is_cons = True

    def emit_vowel(key: str) -> None:
        nonlocal last_is_cons
        if initial_ae and i == 0 and key == "a":
            out.append("অ্যা")
            last_is_cons = False
            return
        if last_is_cons:
            out.append(_AVRO_KAR_VOWELS[key])
        else:
            out.append(_AVRO_INDEP_VOWELS[key])
        last_is_cons = False

    while i < n:
        rem = s[i:]
        if rem.startswith("tion"):
            emit_cons("ট" if retroflex else "ত", next_joins=(i > 0 and s[i - 1 : i + 1] in _AVRO_CONJUNCT_PAIRS))
            out.append("িওন")
            last_is_cons = True
            i += 4
            continue
        if rem.startswith("sion"):
            emit_cons("স", next_joins=(i > 0 and s[i - 1 : i + 1] in _AVRO_CONJUNCT_PAIRS))
            out.append("িওন")
            last_is_cons = True
            i += 4
            continue
        if rem.startswith("sh"):
            emit_cons("শ")
            i += 2
            continue
        if rem.startswith("ch"):
            emit_cons("চ")
            i += 2
            continue
        if rem.startswith("th"):
            emit_cons("থ")
            i += 2
            continue
        if rem.startswith("ph"):
            emit_cons("ফ")
            i += 2
            continue
        if rem.startswith("gh"):
            emit_cons("ঘ")
            i += 2
            continue
        if rem.startswith("kh"):
            emit_cons("খ")
            i += 2
            continue
        if rem.startswith("ng"):
            if i + 2 == n or s[i + 2] not in "aeiouy":
                out.append("ং")
                last_is_cons = False
            else:
                out.append("ঙ্গ")
                last_is_cons = True
            i += 2
            continue
        if rem.startswith("ck"):
            emit_cons("ক")
            i += 2
            continue
        if rem.startswith("qu"):
            emit_cons("ক")
            out.append("ু")
            last_is_cons = False
            i += 2
            continue
        if rem[:2] in ("ee", "oo", "ou", "au", "ai", "oi", "ei"):
            emit_vowel(rem[:2])
            i += 2
            continue
        ch = s[i]
        # Collapse doubled English consonants (e.g. cc, tt, ll, pp, ss, mm, nn)
        if i + 1 < n and s[i + 1] == ch and ch in _AVRO_CONSONANTS and ch not in "wy":
            i += 1
        if ch in "aeiou":
            emit_vowel(ch)
            i += 1
            continue
        if ch == "y":
            if i == n - 1 and last_is_cons:
                out.append("ি")
                last_is_cons = False
            elif last_is_cons:
                out.append("য়")
                last_is_cons = False
            else:
                out.append("ইয়")
                last_is_cons = False
            i += 1
            continue
        if ch == "w":
            if i == 0:
                out.append("ও")
            else:
                out.append("উ" if last_is_cons else "ও")
            last_is_cons = False
            i += 1
            continue
        if ch in _AVRO_CONSONANTS:
            if ch == "c" and i + 1 < n and s[i + 1] in "eiy":
                bn = "স"
            else:
                bn = _AVRO_CONSONANTS[ch]
            if retroflex:
                if ch == "t":
                    bn = "ট"
                elif ch == "d":
                    bn = "ড"
            joins = i > 0 and (s[i - 1] + ch) in _AVRO_CONJUNCT_PAIRS
            emit_cons(bn, next_joins=joins)
            i += 1
            continue
        i += 1

    return nfc("".join(out))


def generate_avro_literal_variants(en: str) -> set[str]:
    out: set[str] = set()
    conj_modes = (True, False) if len(en) >= 7 else (True,)
    for use_conj in conj_modes:
        for retro in (False, True):
            v = avro_literal(en, use_conjuncts=use_conj, retroflex=retro, initial_ae=False)
            if v:
                out.add(v)
            if en.startswith("a"):
                v_ae = avro_literal(en, use_conjuncts=use_conj, retroflex=retro, initial_ae=True)
                if v_ae:
                    out.add(v_ae)
    return out


def generate_silent_e_and_tion_variants(en: str, canonical_bn: str) -> set[str]:
    out: set[str] = set()
    if en.endswith("ate") and canonical_bn.endswith("েট"):
        stem = canonical_bn[:-2]
        out.add(stem + "াতে")
        out.add(stem + "াটে")
        out.add(stem + "েত")
    if en.endswith("ble") and canonical_bn.endswith("বল"):
        out.add(canonical_bn[:-2] + "ব্লে")
    if en.endswith("gle") and canonical_bn.endswith("গল"):
        out.add(canonical_bn[:-2] + "গ্লে")
    if en.endswith("ple") and canonical_bn.endswith("পল"):
        out.add(canonical_bn[:-2] + "প্লে")
    if en.endswith("tion") and canonical_bn.endswith("শন"):
        stem = canonical_bn[:-2]
        out.add(stem + "তিওন")
        out.add(stem + "টিওন")
        out.add(stem + "শান")
    elif en.endswith("tions") and canonical_bn.endswith("শনস"):
        stem = canonical_bn[:-3]
        out.add(stem + "তিওনস")
        out.add(stem + "টিওনস")
        out.add(stem + "শানস")
    elif en.endswith("sion") and canonical_bn.endswith("শন"):
        stem = canonical_bn[:-2]
        out.add(stem + "সিওন")
        out.add(stem + "শান")
    elif en.endswith("sions") and canonical_bn.endswith("শনস"):
        stem = canonical_bn[:-3]
        out.add(stem + "সিওনস")
    if en.endswith("ite") and canonical_bn.endswith("াইট"):
        out.add(canonical_bn[:-3] + "িতে")
        out.add(canonical_bn[:-1] + "তে")
    elif en.endswith("ine") and canonical_bn.endswith("াইন"):
        out.add(canonical_bn[:-3] + "িনে")
    elif en.endswith("ile") and canonical_bn.endswith("াইল"):
        out.add(canonical_bn[:-3] + "িলে")
    return {nfc(v) for v in out}


def generate_dentalized_variants(canonical_bn: str) -> set[str]:
    out: set[str] = set()
    has_tt = "ট" in canonical_bn
    has_dd = "ড" in canonical_bn
    if has_tt and has_dd:
        out.add(canonical_bn.replace("ট", "ত").replace("ড", "দ"))
        out.add(canonical_bn.replace("ট", "ত"))
        out.add(canonical_bn.replace("ড", "দ"))
    elif has_tt:
        out.add(canonical_bn.replace("ট", "ত"))
    elif has_dd:
        out.add(canonical_bn.replace("ড", "দ"))
    return {nfc(v) for v in out}


_CONJUNCT_VARIANTS: tuple[tuple[str, str], ...] = (
    ("মপ্লি", "ম্পলি"),
    ("ম্প", "মপ"),
    ("মপ", "ম্প"),
    ("ম্ব", "মব"),
    ("ন্ট", "নট"),
    ("ন্ড", "নড"),
    ("ন্স", "নস"),
    ("ঞ্চ", "ন্চ"),
    ("ঞ্জ", "ন্জ"),
    ("স্ট", "সট"),
    ("স্ট", "ষ্ট"),
    ("ক্ট", "কট"),
)


def generate_loan_orthography_variants(en: str, canonical_bn: str) -> set[str]:
    out: set[str] = set()
    if len(canonical_bn) >= 6:
        if canonical_bn.startswith("অ্যা"):
            out.add("আ" + canonical_bn[3:])
        for src, dst in _CONJUNCT_VARIANTS:
            if src in canonical_bn:
                out.add(canonical_bn.replace(src, dst))
        if (
            en.endswith("s")
            and not en.endswith(("ss", "us", "is", "ous", "as"))
            and canonical_bn.endswith("স")
        ):
            out.add(canonical_bn[:-1] + "জ")
    return {nfc(v) for v in out}


def load_external_tsv(tsv_path: pathlib.Path) -> list[tuple[str, str]]:
    pairs: list[tuple[str, str]] = []
    for raw_line in tsv_path.read_text(encoding="utf-8").splitlines():
        line = raw_line.strip()
        if not line or line.startswith("#"):
            continue
        parts = line.split("\t")
        if len(parts) < 2:
            continue
        bad = nfc(parts[0].strip())
        canon = nfc(parts[1].strip())
        if bad.lower() in ("bad_bn", "bad", "src", "source") and canon.lower() in (
            "canonical_bn",
            "canonical",
            "dst",
            "target",
        ):
            continue
        pairs.append((bad, canon))
    return pairs


def simulate_repair_word(
    word: str,
    repair_map: dict[str, str],
    canonical_targets: set[str],
    valid_bn: set[str],
    curated_outputs: set[str],
) -> str | None:
    """Exact Python mirror of GboardRamblerLoanRepair.repairWord(word)."""
    if not word or len(word) < 3:
        return None
    w = nfc(word)
    if w in valid_bn or w in canonical_targets or w in curated_outputs:
        return None
    direct = repair_map.get(w)
    if direct is not None:
        return direct
    for suf in ENCLITIC_SUFFIXES:
        if len(w) >= len(suf) + 3 and w.endswith(suf):
            stem = w[: -len(suf)]
            if stem in valid_bn or stem in canonical_targets or stem in curated_outputs:
                continue
            fixed_stem = repair_map.get(stem)
            if fixed_stem is not None and is_suffix_compatible(fixed_stem, suf):
                return fixed_stem + suf
    return None


def load_loan_table_entries(
    java_path: pathlib.Path = LOAN_TABLE_JAVA,
    max_entries: int = 3500,
) -> dict[str, str]:
    """Load clean English -> canonical Bengali loanword pairs from GboardRamblerLoanTableData.java."""
    if not java_path.is_file():
        return {}
    raw = _decode_java_chunks(java_path, "gzipBase64Chunks").decode("utf-8")
    out: dict[str, str] = {}
    for line in raw.splitlines():
        if "\t" not in line:
            continue
        en_raw, bn_raw = line.split("\t", 1)
        en = en_raw.strip().lower()
        bn = nfc(bn_raw.strip())
        if not en.isascii() or not en.isalpha() or len(en) < 5 or len(en) > 18:
            continue
        if len(bn) < 5 or not is_clean_bn_word(bn, min_len=5):
            continue
        if en not in out:
            out[en] = bn
            if len(out) >= max_entries:
                break
    return out


def build_repair_pairs(
    *,
    valid_bn: set[str],
    spoken_bn: list[str],
    override_map: dict[str, str],
    curated_map: dict[str, str],
    contractions_map: dict[str, str],
    native_homographs: set[str],
    benchmark_expected: set[str],
    external_pairs: list[tuple[str, str]] | None = None,
    extra_loan_lexicon: dict[str, str] | None = None,
) -> tuple[dict[str, str], dict[str, int]]:
    stats: dict[str, int] = defaultdict(int)

    # All curated loan outputs protected by GboardRamblerLoanSpell.isCuratedLoanOutput()
    curated_outputs = (
        set(override_map.values())
        | set(curated_map.values())
        | set(contractions_map.values())
    ) - native_homographs

    # Combined English -> canonical Bengali map (CURATED_BANGLA_LOANS overrides OVERRIDE, matching LoanSpell)
    loan_lexicon: dict[str, str] = {}
    if extra_loan_lexicon:
        for k, v in extra_loan_lexicon.items():
            loan_lexicon[k] = nfc(v)
    for k, v in override_map.items():
        loan_lexicon[k] = nfc(v)
    for k, v in curated_map.items():
        loan_lexicon[k] = nfc(v)

    blocked_targets = set(native_homographs) | set(EXCLUDED_NATIVE_TARGETS)
    loan_values = {v for v in loan_lexicon.values() if v not in blocked_targets}

    # Spoken native Bengali skeletons (top 5000 excluding known loanwords) to block risky auto-variants.
    native_spoken_skel1: set[str] = set()
    native_spoken_skel2: set[str] = set()
    for w in spoken_bn[:5000]:
        if w in loan_values or w in curated_outputs:
            continue
        native_spoken_skel1.add(skeleton1(w))
        native_spoken_skel2.add(skeleton2(w))

    # Build candidate buckets with strict precedence:
    #   1) VERIFIED_SEEDS
    #   2) COMPANION_SEEDS
    #   3) external_pairs (--input TSV)
    #   4) systematic generated variants (ambiguous keys dropped)
    result: dict[str, str] = {}
    seed_keys: set[str] = set()

    def _try_add_direct(bad: str, canon: str, *, is_seed: bool, source_tag: str) -> None:
        b = nfc(bad)
        c = nfc(canon)
        if not is_clean_bn_word(b, min_len=3) or not is_clean_bn_word(c, min_len=3):
            stats[f"skip_unclean_{source_tag}"] += 1
            return
        if b == c:
            stats[f"skip_self_{source_tag}"] += 1
            return
        if c in blocked_targets:
            stats[f"skip_native_target_{source_tag}"] += 1
            return
        if b in valid_bn:
            stats[f"skip_valid_bn_{source_tag}"] += 1
            return
        if b in benchmark_expected:
            stats[f"skip_bench_{source_tag}"] += 1
            return
        if b in curated_outputs:
            stats[f"skip_curated_out_{source_tag}"] += 1
            return
        if b in result:
            stats[f"skip_dup_{source_tag}"] += 1
            return
        result[b] = c
        if is_seed:
            seed_keys.add(b)
        stats[f"added_{source_tag}"] += 1

    for bad, canon in VERIFIED_SEEDS:
        _try_add_direct(bad, canon, is_seed=True, source_tag="verified_seed")
    for bad, canon in COMPANION_SEEDS:
        _try_add_direct(bad, canon, is_seed=True, source_tag="companion_seed")

    if external_pairs:
        for bad, canon in external_pairs:
            _try_add_direct(bad, canon, is_seed=False, source_tag="external_tsv")

    # Collect all protected stems for inflection-collision checking
    protected_inflect_stems = curated_outputs | set(result.values())

    def _is_inflected_valid_or_loan(w: str) -> bool:
        for suf in PROTECTED_INFLECT_SUFFIXES:
            if len(w) > len(suf) + 2 and w.endswith(suf):
                stem = w[: -len(suf)]
                if stem in protected_inflect_stems and is_suffix_compatible(stem, suf):
                    return True
        for suf in ENCLITIC_SUFFIXES:
            if len(w) >= len(suf) + 3 and w.endswith(suf):
                stem = w[: -len(suf)]
                if stem in valid_bn and is_suffix_compatible(stem, suf):
                    return True
        return False

    # Generate systematic variants from CURATED_BANGLA_LOANS + OVERRIDE
    auto_candidates: dict[str, set[str]] = defaultdict(set)
    for en, canon in sorted(loan_lexicon.items()):
        if not en.isascii() or not en.isalpha() or len(en) < 5:
            continue
        if len(canon) < 5 or not is_clean_bn_word(canon, min_len=5):
            continue
        if canon in blocked_targets:
            continue

        variants: set[str] = set()
        variants |= generate_avro_literal_variants(en)
        variants |= generate_silent_e_and_tion_variants(en, canon)
        variants |= generate_dentalized_variants(canon)
        variants |= generate_loan_orthography_variants(en, canon)

        for v in variants:
            if len(v) < 5 or not is_clean_bn_word(v, min_len=5):
                continue
            if v == canon:
                continue
            auto_candidates[v].add(canon)

    for bad, targets in sorted(auto_candidates.items()):
        if len(targets) != 1:
            stats["skip_ambiguous_auto"] += 1
            continue
        canon = next(iter(targets))
        if bad in result:
            continue
        if bad in valid_bn or bad in benchmark_expected or bad in curated_outputs:
            stats["skip_protected_auto"] += 1
            continue
        if _is_inflected_valid_or_loan(bad):
            stats["skip_inflected_auto"] += 1
            continue
        if skeleton1(bad) in native_spoken_skel1 or skeleton2(bad) in native_spoken_skel2:
            stats["skip_spoken_collision_auto"] += 1
            continue
        result[bad] = canon
        stats["added_auto"] += 1

    # Enforce strict idempotency: set(keys) & set(values) == empty, and no non-seed key is target + suf.
    values = set(result.values())
    for k in list(result.keys()):
        if k in values:
            del result[k]
            stats["pruned_key_value_overlap"] += 1
            continue
        if k not in seed_keys:
            for suf in ENCLITIC_SUFFIXES:
                if len(k) >= len(suf) + 3 and k.endswith(suf) and k[: -len(suf)] in values:
                    del result[k]
                    stats["pruned_suffixed_target_key"] += 1
                    break

    # Final benchmark suffix-fallback zero-FP sweep: ensure simulate_repair_word(tok) is None for every
    # token in locked benchmark expected outputs.
    values = set(result.values())
    for tok in sorted(benchmark_expected):
        repaired = simulate_repair_word(tok, result, values, valid_bn, curated_outputs)
        if repaired is not None:
            # Find offending stem key and prune it
            for suf in ENCLITIC_SUFFIXES:
                if len(tok) >= len(suf) + 3 and tok.endswith(suf):
                    stem = tok[: -len(suf)]
                    if stem in result:
                        del result[stem]
                        stats["pruned_bench_suffix_fp"] += 1
            if tok in result:
                del result[tok]
                stats["pruned_bench_direct_fp"] += 1

    # Recompute final target set and verify every single invariant strictly!
    final_values = set(result.values())
    assert not (set(result.keys()) & valid_bn), "Invariant violation: bad_bn in valid_bn!"
    assert not (set(result.keys()) & benchmark_expected), "Invariant violation: bad_bn in benchmark!"
    assert not (set(result.keys()) & final_values), "Invariant violation: keys & values overlap!"
    assert not (set(result.keys()) & curated_outputs), "Invariant violation: bad_bn in curated_outputs!"

    # Verify strict idempotency f(f(x)) == f(x) across ALL entries & ALL suffixed forms
    for bad in list(result.keys()):
        r1 = simulate_repair_word(bad, result, final_values, valid_bn, curated_outputs)
        assert r1 == result[bad], f"Direct lookup mismatch for {bad}: {r1} != {result[bad]}"
        r2 = simulate_repair_word(r1, result, final_values, valid_bn, curated_outputs)
        assert r2 is None, f"Idempotency violation: {bad} -> {r1} -> {r2}"

    for bad in list(result.keys()):
        for suf in ENCLITIC_SUFFIXES:
            w = bad + suf
            r1 = simulate_repair_word(w, result, final_values, valid_bn, curated_outputs)
            if r1 is not None:
                r2 = simulate_repair_word(r1, result, final_values, valid_bn, curated_outputs)
                if r2 is not None:
                    # Prune offending secondary key if a suffix chain existed
                    del result[bad]
                    stats["pruned_suffix_chain"] += 1
                    break

    final_values = set(result.values())
    for tok in benchmark_expected:
        r = simulate_repair_word(tok, result, final_values, valid_bn, curated_outputs)
        assert r is None, f"Benchmark expected token altered: {tok} -> {r}"

    return dict(sorted(result.items())), dict(stats)


def encode_rblr_v1(pairs: dict[str, str]) -> bytes:
    """Encodes bad_bn -> canonical_bn pairs into RBLR v1 binary format (>4sHHII + UTF-8 payload)."""
    items = sorted((nfc(k), nfc(v)) for k, v in pairs.items())
    payload_text = "\n".join(f"{k}\t{v}" for k, v in items)
    payload_utf8 = payload_text.encode("utf-8")
    header = struct.pack(HEADER_FMT, MAGIC, VERSION, FLAGS, len(items), len(payload_utf8))
    return header + payload_utf8


def decode_rblr_v1(raw: bytes) -> dict[str, str]:
    """Decodes and validates an RBLR v1 binary buffer."""
    if len(raw) < HEADER_SIZE:
        raise ValueError(f"RBLR payload too short: {len(raw)} bytes")
    magic, version, flags, entry_count, payload_len = struct.unpack_from(HEADER_FMT, raw, 0)
    if magic != MAGIC:
        raise ValueError(f"Invalid RBLR magic: {magic!r}")
    if version != VERSION:
        raise ValueError(f"Unsupported RBLR version: {version}")
    if flags != FLAGS:
        raise ValueError(f"Unsupported RBLR flags: {flags}")
    if len(raw) != HEADER_SIZE + payload_len:
        raise ValueError(
            f"RBLR payload length mismatch: expected {HEADER_SIZE + payload_len}, got {len(raw)}"
        )
    if entry_count == 0:
        if payload_len != 0:
            raise ValueError("Non-empty payload for 0 entries")
        return {}
    text = raw[HEADER_SIZE : HEADER_SIZE + payload_len].decode("utf-8")
    lines = text.split("\n")
    if len(lines) != entry_count:
        raise ValueError(f"Entry count mismatch: header={entry_count}, lines={len(lines)}")
    out: dict[str, str] = {}
    prev_key = ""
    for i, line in enumerate(lines):
        if "\t" not in line:
            raise ValueError(f"Missing tab on line {i}: {line!r}")
        bad, canon = line.split("\t", 1)
        if not bad or not canon or "\t" in canon:
            raise ValueError(f"Malformed pair on line {i}: {line!r}")
        if i > 0 and bad <= prev_key:
            raise ValueError(f"Payload keys not strictly sorted at line {i}: {bad!r} <= {prev_key!r}")
        out[bad] = canon
        prev_key = bad
    return out


def decode_java_rblr(java_path: pathlib.Path = OUT_JAVA) -> tuple[bytes, dict[str, str]]:
    """Decodes GboardRamblerLoanRepairData.java back to raw RBLR v1 bytes and pair dict."""
    raw = _decode_java_chunks(java_path, "DATA_GZIP_BASE64_CHUNKS")
    return raw, decode_rblr_v1(raw)


def emit_java(out_path: pathlib.Path, raw_bytes: bytes, entry_count: int) -> tuple[int, int]:
    gz = gzip.compress(raw_bytes, compresslevel=9, mtime=0)
    b64 = base64.b64encode(gz).decode("ascii")
    chunks = [b64[i : i + CHUNK_SIZE] for i in range(0, len(b64), CHUNK_SIZE)]
    lines = [
        "package com.akshaykadam.pixelboard.extension.rambler;",
        "",
        "/**",
        " * Generated Tier 3A Bengali-script English loanword repair table (RBLR v1).",
        " *",
        f" * <p>Entries: {entry_count}; Raw: {len(raw_bytes)} B; Payload: {len(gz)} B gzip "
        f"({len(chunks)} chunk{'s' if len(chunks) != 1 else ''}).</p>",
        " * <p>Generated by {@code scripts/build_bangla_loan_repair.py}.</p>",
        " */",
        "final class GboardRamblerLoanRepairData {",
        "    private GboardRamblerLoanRepairData() {}",
        "",
        f"    static final int ENTRY_COUNT = {entry_count};",
        "",
        "    static final String[] DATA_GZIP_BASE64_CHUNKS = new String[] {",
    ]
    for i, chunk in enumerate(chunks):
        comma = "," if i + 1 < len(chunks) else ""
        lines.append(f'        "{chunk}"{comma}')
    lines.extend([
        "    };",
        "}",
        "",
    ])
    out_path.write_text("\n".join(lines), encoding="utf-8")
    return len(gz), len(chunks)


def main(argv: list[str] | None = None) -> int:
    ap = argparse.ArgumentParser(
        description="Build GboardRamblerLoanRepairData.java (RBLR v1)."
    )
    ap.add_argument(
        "--input",
        type=pathlib.Path,
        default=None,
        help="Optional external TSV (e.g. GPU-generated rblr_v1_pairs.tsv) of bad_bn\\tcanonical_bn pairs.",
    )
    ap.add_argument(
        "--output",
        type=pathlib.Path,
        default=OUT_JAVA,
        help="Output Java file path (default: GboardRamblerLoanRepairData.java).",
    )
    ap.add_argument(
        "--dump-tsv",
        type=pathlib.Path,
        default=None,
        help="Optional path to dump final sorted pairs as TSV for inspection.",
    )
    ap.add_argument(
        "--expand-loan-table",
        type=int,
        default=0,
        help="Optionally include up to N clean English->Bengali pairs from GboardRamblerLoanTableData.java",
    )
    ap.add_argument(
        "--dry-run",
        action="store_true",
        help="Build and validate without writing the Java file.",
    )
    args = ap.parse_args(argv)

    valid_bn = load_valid_lexicon(LEXICON_JAVA)
    spoken_bn = load_spoken_lexicon(LEXICON_JAVA)
    override_map, curated_map, contractions_map, native_homographs = parse_loan_spell_java(
        LOAN_SPELL_JAVA
    )
    benchmark_expected = load_benchmark_expected_tokens(DICTATION_DIR)
    external_pairs = load_external_tsv(args.input) if args.input is not None else None
    extra_loan_lexicon = (
        load_loan_table_entries(LOAN_TABLE_JAVA, max_entries=args.expand_loan_table)
        if args.expand_loan_table > 0
        else None
    )

    pairs, stats = build_repair_pairs(
        valid_bn=valid_bn,
        spoken_bn=spoken_bn,
        override_map=override_map,
        curated_map=curated_map,
        contractions_map=contractions_map,
        native_homographs=native_homographs,
        benchmark_expected=benchmark_expected,
        external_pairs=external_pairs,
        extra_loan_lexicon=extra_loan_lexicon,
    )

    raw_bytes = encode_rblr_v1(pairs)
    decoded = decode_rblr_v1(raw_bytes)
    assert decoded == pairs, "Round-trip RBLR v1 decode mismatch!"

    if args.dump_tsv is not None:
        args.dump_tsv.write_text(
            "\n".join(f"{k}\t{v}" for k, v in pairs.items()) + "\n",
            encoding="utf-8",
        )

    if args.dry_run:
        gz = gzip.compress(raw_bytes, compresslevel=9, mtime=0)
        gz_bytes = len(gz)
        chunks = (len(base64.b64encode(gz)) + CHUNK_SIZE - 1) // CHUNK_SIZE
    else:
        gz_bytes, chunks = emit_java(args.output, raw_bytes, len(pairs))

    print(
        f"RBLR v1 built: entries={len(pairs)}, unique_targets={len(set(pairs.values()))}, "
        f"raw={len(raw_bytes)}B, gzip={gz_bytes}B, chunks={chunks}"
    )
    print(f"Stats: {json.dumps(stats, sort_keys=True)}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

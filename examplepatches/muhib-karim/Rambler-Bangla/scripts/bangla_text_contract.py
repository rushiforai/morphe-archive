"""Canonical Python authority for Bangla character predicates, grapheme validation,
normalization, tokenization, and dual raw/normalized WER & CER metrics.

Mirrors GboardRamblerPayloadCodec + GboardRamblerBanglaNormalizer and is verified
against tests/fixtures/bangla_text_contract.json in both Java and Python suites.
Standard library only, Python 3.11+ compatible.
"""
from __future__ import annotations

import re
import unicodedata
from typing import Iterable

HYPHENS = "\u002d\u2010\u2011\u2012\u2013\u2014\u2212"
JOINABLE_CASE_SUFFIXES = (
    "\u0997\u09c1\u09b2\u09cb",  # গুলো
    "\u0997\u09c1\u09b2\u09be",  # গুলা
    "\u09b0\u09be",              # রা
    "\u0995\u09c7",              # কে
    "\u099f\u09be",              # টা
    "\u099f\u09bf",              # টি
    "\u09a4\u09c7",              # তে
    "\u098f\u09b0",              # এর
    "\u0987",                    # ই
    "\u0993",                    # ও
)

BENGALI_RE = re.compile(r"[\u0980-\u09ff]")
# Exact 1:1 character class with GboardRamblerPayloadCodec.isBengaliWordChar:
# U+0980..U+09FF excluding digits (U+09E6..U+09EF), danda/double-danda (U+0964..U+0965, outside range),
# and rupee mark (U+09F7), plus ZWNJ/ZWJ (U+200C..U+200D).
BENGALI_WORD_CHAR_CLASS = r"[\u0980-\u09e5\u09f0-\u09f6\u09f8-\u09ff\u200c\u200d]"
BENGALI_DIGIT_CLASS = r"[\u09e6-\u09ef]"

HYPHEN_SUFFIX_JOIN = re.compile(
    "(?<=%s)[%s](?=(?:%s)(?!%s))"
    % (
        BENGALI_WORD_CHAR_CLASS,
        re.escape(HYPHENS),
        "|".join(JOINABLE_CASE_SUFFIXES),
        BENGALI_WORD_CHAR_CLASS,
    )
)

WORD_RUN = re.compile(
    r"[\u0980-\u09e5\u09f0-\u09f6\u09f8-\u09ff\u200c\u200d]+"
    r"|[\u09e6-\u09ef]+"
    r"|[^\W_]+(?:['\u2019][^\W_]+)*",
    re.UNICODE,
)


def is_bengali(ch: str) -> bool:
    if not ch:
        return False
    code = ord(ch[0])
    return 0x0980 <= code <= 0x09FF


def is_bengali_digit(ch: str) -> bool:
    if not ch:
        return False
    code = ord(ch[0])
    return 0x09E6 <= code <= 0x09EF


def is_bengali_word_char(ch: str) -> bool:
    if not ch:
        return False
    code = ord(ch[0])
    return (
        0x0980 <= code <= 0x09FF
        and not (0x09E6 <= code <= 0x09EF)
        and code not in (0x0964, 0x0965, 0x09F7)
    ) or code in (0x200C, 0x200D)


def is_hyphen(ch: str) -> bool:
    return bool(ch) and ch[0] in HYPHENS


def contains_bengali(text: str | None) -> bool:
    return bool(text) and any(is_bengali(ch) for ch in text)


def is_well_formed_bengali(text: str | None) -> bool:
    """Return True if text has no orphan matras, double nuktas, illegal jofola, or trailing hasanta."""
    if not text:
        return True
    n = len(text)
    for i, ch in enumerate(text):
        code = ord(ch)
        if (0x09BE <= code <= 0x09CC) or code == 0x09D7:
            if i == 0:
                return False
            pc = ord(text[i - 1])
            if not ((0x0995 <= pc <= 0x09B9) or (0x09DC <= pc <= 0x09DF) or pc == 0x09BC):
                return False
        if ch == "\u09bc" and i > 0 and text[i - 1] in ("\u09bc", "\u09dc", "\u09dd", "\u09df"):
            return False
        if ch == "\u09df" and i > 0 and text[i - 1] == "\u09cd":
            return False
        if ch == "\u09bc" and i >= 2 and text[i - 1] == "\u09af" and text[i - 2] == "\u09cd":
            return False
        if ch == "\u09cd":
            if i + 1 == n or not is_bengali_word_char(text[i + 1]):
                return False
    return True


def normalize_contract_text(text: str | None) -> str:
    """NFC, then the runtime's hyphenated-case-suffix join (``কাল-কে`` -> ``কালকে``)."""
    return HYPHEN_SUFFIX_JOIN.sub("", unicodedata.normalize("NFC", text or ""))


def token_key(token: str) -> str:
    """Comparison form of a token: ASCII words are case-insensitive, Bengali is exact."""
    token = unicodedata.normalize("NFC", token)
    return token.casefold() if token.isascii() else token


def tokenize_normalized(text: str | None) -> list[str]:
    """Tokenize after canonical NFC + hyphen-case-suffix normalization and ASCII casefolding."""
    return [token_key(t) for t in WORD_RUN.findall(normalize_contract_text(text))]


def tokenize_raw(text: str | None) -> list[str]:
    """Raw whitespace tokens preserving exact Unicode form, punctuation, hyphens, joiners, and case."""
    return (text or "").split()


def edit_distance(ref_seq, hyp_seq) -> int:
    """Generic Levenshtein edit distance over sequences (tokens or characters)."""
    n, m = len(ref_seq), len(hyp_seq)
    if n == 0:
        return m
    if m == 0:
        return n
    prev = list(range(m + 1))
    for i in range(1, n + 1):
        rc = ref_seq[i - 1]
        curr = [i] + [0] * m
        for j in range(1, m + 1):
            cost = 0 if rc == hyp_seq[j - 1] else 1
            curr[j] = min(prev[j] + 1, curr[j - 1] + 1, prev[j - 1] + cost)
        prev = curr
    return prev[m]


def compute_dual_wer_cer(pairs: Iterable[tuple[str, str]]) -> dict[str, int | float]:
    """Compute both un-normalized raw WER/CER and normalized WER/CER across (ref, hyp) pairs.

    Raw metrics compare the un-normalized prediction directly against the canonical reference
    so normalizer defects (NFD drift, punctuation loss, case changes, unjoined suffixes)
    cannot be masked by double-normalizing both sides.
    """
    scored_cases = 0
    raw_word_errors = 0
    raw_ref_words = 0
    raw_char_errors = 0
    raw_ref_chars = 0
    norm_word_errors = 0
    norm_ref_words = 0
    norm_char_errors = 0
    norm_ref_chars = 0

    for ref, hyp in pairs:
        scored_cases += 1
        ref_s = "" if ref is None else ref
        hyp_s = "" if hyp is None else hyp

        raw_ref_tok = tokenize_raw(ref_s)
        raw_hyp_tok = tokenize_raw(hyp_s)
        raw_word_errors += edit_distance(raw_ref_tok, raw_hyp_tok)
        raw_ref_words += len(raw_ref_tok)
        raw_char_errors += edit_distance(ref_s, hyp_s)
        raw_ref_chars += len(ref_s)

        norm_ref_tok = tokenize_normalized(ref_s)
        norm_hyp_tok = tokenize_normalized(hyp_s)
        norm_word_errors += edit_distance(norm_ref_tok, norm_hyp_tok)
        norm_ref_words += len(norm_ref_tok)
        norm_ref_str = " ".join(norm_ref_tok)
        norm_hyp_str = " ".join(norm_hyp_tok)
        norm_char_errors += edit_distance(norm_ref_str, norm_hyp_str)
        norm_ref_chars += len(norm_ref_str)

    return {
        "scored_cases": scored_cases,
        "raw_word_errors": raw_word_errors,
        "raw_ref_words": raw_ref_words,
        "raw_wer": (raw_word_errors / raw_ref_words) if raw_ref_words else (0.0 if raw_word_errors == 0 else 1.0),
        "raw_char_errors": raw_char_errors,
        "raw_ref_chars": raw_ref_chars,
        "raw_cer": (raw_char_errors / raw_ref_chars) if raw_ref_chars else (0.0 if raw_char_errors == 0 else 1.0),
        "norm_word_errors": norm_word_errors,
        "norm_ref_words": norm_ref_words,
        "norm_wer": (norm_word_errors / norm_ref_words) if norm_ref_words else (0.0 if norm_word_errors == 0 else 1.0),
        "norm_char_errors": norm_char_errors,
        "norm_ref_chars": norm_ref_chars,
        "norm_cer": (norm_char_errors / norm_ref_chars) if norm_ref_chars else (0.0 if norm_char_errors == 0 else 1.0),
    }

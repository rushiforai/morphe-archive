"""Canonical Python authority for Bangla character predicates, grapheme validation, normalization, tokenization, and dual WER/CER."""
from __future__ import annotations

import re, unicodedata
from typing import Iterable

HYPHENS = "\u002d\u2010\u2011\u2012\u2013\u2014\u2212"
JOINABLE_CASE_SUFFIXES = ("\u0997\u09c1\u09b2\u09cb", "\u0997\u09c1\u09b2\u09be", "\u09b0\u09be", "\u0995\u09c7", "\u099f\u09be", "\u099f\u09bf", "\u09a4\u09c7", "\u098f\u09b0", "\u0987", "\u0993")
BENGALI_RE, BENGALI_WORD_CHAR_CLASS, BENGALI_DIGIT_CLASS = re.compile(r"[\u0980-\u09ff]"), r"[\u0980-\u09e5\u09f0-\u09f6\u09f8-\u09ff\u200c\u200d]", r"[\u09e6-\u09ef]"
HYPHEN_SUFFIX_JOIN = re.compile("(?<=%s)[%s](?=(?:%s)(?!%s))" % (BENGALI_WORD_CHAR_CLASS, re.escape(HYPHENS), "|".join(JOINABLE_CASE_SUFFIXES), BENGALI_WORD_CHAR_CLASS))
WORD_RUN = re.compile(r"[\u0980-\u09e5\u09f0-\u09f6\u09f8-\u09ff\u200c\u200d]+|[\u09e6-\u09ef]+|[^\W_]+(?:['\u2019][^\W_]+)*", re.UNICODE)

def is_bengali(ch: str) -> bool: return bool(ch) and 0x0980 <= ord(ch[0]) <= 0x09FF
def is_bengali_digit(ch: str) -> bool: return bool(ch) and 0x09E6 <= ord(ch[0]) <= 0x09EF
def is_hyphen(ch: str) -> bool: return bool(ch) and ch[0] in HYPHENS
def contains_bengali(text: str | None) -> bool: return bool(text) and any(is_bengali(ch) for ch in text)

def is_bengali_word_char(ch: str) -> bool:
    if not ch: return False
    c = ord(ch[0])
    return (0x0980 <= c <= 0x09FF and not (0x09E6 <= c <= 0x09EF) and c not in (0x0964, 0x0965, 0x09F7)) or c in (0x200C, 0x200D)

def is_well_formed_bengali(text: str | None) -> bool:
    if not text: return True
    n = len(text)
    for i, ch in enumerate(text):
        code = ord(ch)
        if ((0x09BE <= code <= 0x09CC) or code == 0x09D7) and (i == 0 or not ((0x0995 <= (pc := ord(text[i - 1])) <= 0x09B9) or (0x09DC <= pc <= 0x09DF) or pc == 0x09BC)): return False
        if ch == "\u09bc" and i > 0 and text[i - 1] in ("\u09bc", "\u09dc", "\u09dd", "\u09df"): return False
        if ch == "\u09df" and i > 0 and text[i - 1] == "\u09cd": return False
        if ch == "\u09bc" and i >= 2 and text[i - 1] == "\u09af" and text[i - 2] == "\u09cd": return False
        if ch == "\u09cd" and (i + 1 == n or not is_bengali_word_char(text[i + 1])): return False
    return True

def normalize_contract_text(text: str | None) -> str: return HYPHEN_SUFFIX_JOIN.sub("", unicodedata.normalize("NFC", text or ""))
def token_key(token: str) -> str: t = unicodedata.normalize("NFC", token); return t.casefold() if t.isascii() else t
def tokenize_normalized(text: str | None) -> list[str]: return [token_key(t) for t in WORD_RUN.findall(normalize_contract_text(text))]
def tokenize_raw(text: str | None) -> list[str]: return (text or "").split()

def edit_distance(ref_seq, hyp_seq) -> int:
    n, m = len(ref_seq), len(hyp_seq)
    if not n or not m: return n or m
    prev = list(range(m + 1))
    for i in range(1, n + 1):
        rc, curr = ref_seq[i - 1], [i] + [0] * m
        for j in range(1, m + 1): curr[j] = min(prev[j] + 1, curr[j - 1] + 1, prev[j - 1] + (rc != hyp_seq[j - 1]))
        prev = curr
    return prev[m]

def pair_error_counts(ref: str | None, hyp: str | None) -> tuple[list[str], list[str], int, int, int, int, int, int]:
    rs, hs = "" if ref is None else ref, "" if hyp is None else hyp
    rt, ht, nt, nh = tokenize_raw(rs), tokenize_raw(hs), tokenize_normalized(rs), tokenize_normalized(hs)
    nrs, nhs = " ".join(nt), " ".join(nh)
    return nt, nh, edit_distance(rt, ht), len(rt), edit_distance(rs, hs), len(rs), edit_distance(nrs, nhs), len(nrs)

def safe_rate(err: int, ref: int) -> float: return (err / ref) if ref else (0.0 if err == 0 else 1.0)

def compute_dual_wer_cer(pairs: Iterable[tuple[str, str]]) -> dict[str, int | float]:
    n = rwe = rrw = rce = rrc = nwe = nrw = nce = nrc = 0
    for ref, hyp in pairs:
        n += 1; nt, nh, a, b, c, d, e, f = pair_error_counts(ref, hyp)
        rwe += a; rrw += b; rce += c; rrc += d; nwe += edit_distance(nt, nh); nrw += len(nt); nce += e; nrc += f
    return {"scored_cases": n, "raw_word_errors": rwe, "raw_ref_words": rrw, "raw_wer": safe_rate(rwe, rrw),
            "raw_char_errors": rce, "raw_ref_chars": rrc, "raw_cer": safe_rate(rce, rrc),
            "norm_word_errors": nwe, "norm_ref_words": nrw, "norm_wer": safe_rate(nwe, nrw),
            "norm_char_errors": nce, "norm_ref_chars": nrc, "norm_cer": safe_rate(nce, nrc)}

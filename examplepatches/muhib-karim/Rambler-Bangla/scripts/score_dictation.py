#!/usr/bin/env python3
"""Score a Bangla dictation transcript against tests/dictation/bangla_eval.jsonl.

Usage:
    python3 scripts/score_dictation.py transcript.txt
    python3 scripts/score_dictation.py < transcript.txt
    python3 scripts/score_dictation.py --all transcript.txt
"""
import argparse
from dataclasses import dataclass, field
import functools
import json
from pathlib import Path
import re
import sys
import unicodedata

_HERE = str(Path(__file__).resolve().parent)
if _HERE not in sys.path:
    sys.path.insert(0, _HERE)

from bangla_text_contract import (  # noqa: E402
    HYPHENS,
    HYPHEN_SUFFIX_JOIN,
    JOINABLE_CASE_SUFFIXES,
    WORD_RUN,
    edit_distance,
    normalize_contract_text as normalize,
    token_key,
    tokenize_normalized as tokenize,
    tokenize_raw,
)
from ml_java_emit import (  # noqa: E402
    JAVA_DIR as _RAMBLER,
    LEXICON_JAVA as BANGLA_LEXICON_JAVA,
    REPO as ROOT,
    load_english_words_java,
    load_valid_lexicon as _load_valid_lexicon,
)

DEFAULT_CORPUS = ROOT / "tests/dictation/bangla_eval.jsonl"
ENGLISH_WORDS_JAVA = _RAMBLER / "GboardRamblerEnglishWords.java"
LOAN_TABLE = ROOT / "data/loanspell/loan-table.tsv"

BENGALI = re.compile(r"[\u0980-\u09ff]")
HEADER = "%-7s %-6s %6s %5s %5s %7s %6s %9s" % ("id", "lang", "wer", "subs", "ins", "missing", "validW", "malformed")
GROUP_HEADER = HEADER.replace("id  ", "group", 1)


def align(expected, actual):
    """Levenshtein alignment; returns ops as (kind, expected_token, actual_token)."""
    n, m = len(expected), len(actual)
    d = [[j if i == 0 else (i if j == 0 else 0) for j in range(m + 1)] for i in range(n + 1)]
    for i in range(1, n + 1):
        for j in range(1, m + 1):
            d[i][j] = min(d[i - 1][j - 1] + (expected[i - 1] != actual[j - 1]), d[i - 1][j] + 1, d[i][j - 1] + 1)

    ops, i, j = [], n, m
    while i > 0 or j > 0:
        if i > 0 and j > 0 and d[i][j] == d[i - 1][j - 1] + (cost := int(expected[i - 1] != actual[j - 1])):
            ops.append(("match" if cost == 0 else "sub", expected[i - 1], actual[j - 1]))
            i -= 1; j -= 1
        elif i > 0 and d[i][j] == d[i - 1][j] + 1:
            ops.append(("del", expected[i - 1], None))
            i -= 1
        else:
            ops.append(("ins", None, actual[j - 1]))
            j -= 1
    ops.reverse()
    return ops


def classify(token, bangla, english):
    """'known', 'malformed' or 'unverified' for one produced token."""
    key = token_key(token)
    vocab = bangla if BENGALI.search(key) else (english if key.isascii() and key.isalpha() else None)
    if vocab is None:
        return "unverified"
    return "known" if key in vocab else "malformed"


@dataclass
class UtteranceScore:
    id: str
    lang: str
    expected: list
    actual: list
    subs: int = 0
    deletions: int = 0
    insertions: int = 0
    valid_wrong: int = 0
    malformed: int = 0
    unverified: int = 0
    raw_word_errors: int = 0
    raw_n_expected: int = 0
    raw_char_errors: int = 0
    raw_n_expected_chars: int = 0
    norm_char_errors: int = 0
    norm_n_expected_chars: int = 0
    examples: list = field(default_factory=list)

    @property
    def errors(self):
        return self.subs + self.deletions + self.insertions

    @property
    def n_expected(self):
        return len(self.expected)

    @property
    def wer(self):
        return (0.0 if not self.actual else 1.0) if self.n_expected == 0 else self.errors / self.n_expected

    @property
    def norm_wer(self):
        return self.wer

    @property
    def raw_wer(self):
        if self.raw_n_expected == 0:
            return 0.0 if self.raw_word_errors == 0 else 1.0
        return self.raw_word_errors / self.raw_n_expected

    @property
    def raw_cer(self):
        if self.raw_n_expected_chars == 0:
            return 0.0 if self.raw_char_errors == 0 else 1.0
        return self.raw_char_errors / self.raw_n_expected_chars

    @property
    def norm_cer(self):
        if self.norm_n_expected_chars == 0:
            return 0.0 if self.norm_char_errors == 0 else 1.0
        return self.norm_char_errors / self.norm_n_expected_chars


def score_utterance(item, actual_text, bangla=None, english=None):
    raw_ref = item.get("say", "") or ""
    raw_hyp = "" if actual_text is None else actual_text
    expected, actual = tokenize(raw_ref), tokenize(raw_hyp)
    raw_ref_tok, raw_hyp_tok = tokenize_raw(raw_ref), tokenize_raw(raw_hyp)
    norm_ref_str, norm_hyp_str = " ".join(expected), " ".join(actual)
    scored = UtteranceScore(
        item.get("id", "?"),
        item.get("lang", "bn"),
        expected,
        actual,
        raw_word_errors=edit_distance(raw_ref_tok, raw_hyp_tok),
        raw_n_expected=len(raw_ref_tok),
        raw_char_errors=edit_distance(raw_ref, raw_hyp),
        raw_n_expected_chars=len(raw_ref),
        norm_char_errors=edit_distance(norm_ref_str, norm_hyp_str),
        norm_n_expected_chars=len(norm_ref_str),
    )
    for kind, exp, got in align(expected, actual):
        if kind == "match":
            continue
        if kind == "del":
            scored.deletions += 1
            if len(scored.examples) < 5:
                scored.examples.append("missing " + exp)
            continue
        if kind == "sub":
            scored.subs += 1
        else:
            scored.insertions += 1
        verdict = classify(got, bangla, english)
        if verdict == "known":
            scored.valid_wrong += 1
        elif verdict == "malformed":
            scored.malformed += 1
        else:
            scored.unverified += 1
        if len(scored.examples) < 5:
            scored.examples.append("%s -> %s" % (exp, got))
    return scored


def load_corpus(path):
    items = []
    for num, raw in enumerate(Path(path).read_text(encoding="utf-8").splitlines(), 1):
        line = raw.strip()
        if not line or line.startswith("#"):
            continue
        try:
            item = json.loads(line)
        except ValueError as exc:
            raise SystemExit("%s:%d: invalid JSON line (%s)" % (path, num, exc))
        if not item.get("id") or "say" not in item:
            raise SystemExit("%s:%d: every line needs 'id' and 'say'" % (path, num))
        items.append(item)
    return items


@functools.lru_cache(maxsize=1)
def load_bangla_lexicon(path=BANGLA_LEXICON_JAVA):
    """Valid Bangla words decoded from the generated lexicon data; None if unavailable."""
    try:
        return frozenset(token_key(w) for w in _load_valid_lexicon(Path(path)))
    except (OSError, ValueError, EOFError):
        return None


@functools.lru_cache(maxsize=1)
def load_english_lexicon():
    """English words for mixed-script utterances; None if unavailable."""
    words = set()
    try:
        words.update(load_english_words_java(ENGLISH_WORDS_JAVA))
    except (OSError, ValueError, EOFError):
        pass
    try:
        for line in Path(LOAN_TABLE).read_text(encoding="utf-8").splitlines():
            latin = line.split("\t", 1)[0].strip()
            if latin.isascii() and latin.isalpha():
                words.add(latin)
    except OSError:
        pass
    return frozenset(w.casefold() for w in words if w.isascii() and w.isalpha()) or None


def _summarize(scores):
    subs, dels, ins = sum(s.subs for s in scores), sum(s.deletions for s in scores), sum(s.insertions for s in scores)
    exp = sum(s.n_expected for s in scores)
    raw_we = sum(s.raw_word_errors for s in scores)
    raw_rw = sum(s.raw_n_expected for s in scores)
    raw_ce = sum(s.raw_char_errors for s in scores)
    raw_rc = sum(s.raw_n_expected_chars for s in scores)
    norm_ce = sum(s.norm_char_errors for s in scores)
    norm_rc = sum(s.norm_n_expected_chars for s in scores)
    norm_wer = (subs + dels + ins) / exp if exp else 0.0
    return {
        "utterances": len(scores), "expected": exp, "subs": subs, "deletions": dels, "insertions": ins,
        "valid_wrong": sum(s.valid_wrong for s in scores), "malformed": sum(s.malformed for s in scores),
        "unverified": sum(s.unverified for s in scores), "wer": norm_wer, "norm_wer": norm_wer,
        "norm_cer": norm_ce / norm_rc if norm_rc else 0.0,
        "raw_wer": raw_we / raw_rw if raw_rw else 0.0,
        "raw_cer": raw_ce / raw_rc if raw_rc else 0.0,
    }


def _row(label, lang, wer, subs, ins, missing, valid_w, malformed):
    return "%-7s %-6s %6.3f %5d %5d %7d %6d %9d" % (label, lang, wer, subs, ins, missing, valid_w, malformed)


def render(corpus_path, transcript_label, items, scores, bangla, english, show_all=False):
    bn_note = "%d words" % len(bangla) if bangla else "unavailable (malformed skipped)"
    en_note = "%d words" % len(english) if english else "unavailable (unverified)"
    lines = [
        "Bangla dictation evaluation",
        "corpus:     %s (%d utterances)" % (corpus_path, len(items)),
        "transcript: %s" % transcript_label,
        "vocabulary: bn=%s, en=%s" % (bn_note, en_note),
        "", HEADER,
    ]
    for s in scores:
        if show_all or s.errors:
            lines.append(_row(s.id, s.lang, s.wer, s.subs, s.insertions, s.deletions, s.valid_wrong, s.malformed))
    if not show_all and all(s.errors == 0 for s in scores):
        lines.append("(all utterances exact)")

    lines += ["", "missing = expected word absent; validW = real word, wrong choice; malformed = not in vocabulary", GROUP_HEADER]
    for lang in ("bn", "mixed"):
        if (grp := [s for s in scores if s.lang == lang]):
            sm = _summarize(grp)
            lines.append(_row("total", lang, sm["wer"], sm["subs"], sm["insertions"], sm["deletions"], sm["valid_wrong"], sm["malformed"]))
    ov = _summarize(scores)
    lines.append(_row("overall", "-", ov["wer"], ov["subs"], ov["insertions"], ov["deletions"], ov["valid_wrong"], ov["malformed"]))
    if ov["unverified"]:
        lines.append("unverified errors (no vocabulary for script): %d" % ov["unverified"])
    lines += [
        "",
        "METRICS raw_wer=%.4f raw_cer=%.4f norm_wer=%.4f norm_cer=%.4f" % (
            ov["raw_wer"], ov["raw_cer"], ov["norm_wer"], ov["norm_cer"],
        ),
        "SCORE overall_wer=%.4f valid_wrong=%d malformed=%d missing=%d" % (
            ov["wer"], ov["valid_wrong"], ov["malformed"], ov["deletions"],
        ),
    ]
    return "\n".join(lines)


def read_transcript(path):
    if path in (None, "-"):
        return sys.stdin.read().splitlines(), "<stdin>"
    return Path(path).read_text(encoding="utf-8").splitlines(), path


def main(argv=None):
    parser = argparse.ArgumentParser(
        description="Score a Bangla dictation transcript against the evaluation corpus.",
        epilog="The transcript has one output line per corpus utterance, in corpus order.",
    )
    parser.add_argument("transcript", nargs="?", help="transcript file, or stdin when omitted")
    parser.add_argument("--corpus", default=str(DEFAULT_CORPUS), help="evaluation corpus (jsonl)")
    parser.add_argument("--all", action="store_true", help="list exact utterances too")
    parser.add_argument("--no-lexicon", action="store_true", help="do not load any vocabulary")
    args = parser.parse_args(argv)

    items = load_corpus(args.corpus)
    transcripts, label = read_transcript(args.transcript)
    while transcripts and not transcripts[-1].strip() and len(transcripts) > len(items):
        transcripts.pop()
    if len(transcripts) != len(items):
        print("error: corpus has %d utterances but the transcript has %d lines" % (len(items), len(transcripts)), file=sys.stderr)
        return 2

    bangla, english = (None, None) if args.no_lexicon else (load_bangla_lexicon(), load_english_lexicon())
    scores = [score_utterance(item, line, bangla, english) for item, line in zip(items, transcripts)]
    print(render(args.corpus, label, items, scores, bangla, english, show_all=args.all))
    return 0


if __name__ == "__main__":
    sys.exit(main())

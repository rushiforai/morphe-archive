#!/usr/bin/env python3
"""Score a Bangla dictation transcript against the evaluation corpus in tests/dictation/.

Tokens are split exactly the way the on-device runtime normalizer splits them (see the
tokenisation block below): zero-width joiners stay inside a Bengali word and hyphenated
Bengali case suffixes are joined, so the score is computed on the same words the keyboard
commits.

Word error rate is Levenshtein distance on those tokens (substitutions +
deletions + insertions over the expected token count). Every error is then put in one
of the classes the plan names:

* valid_wrong -- the recogniser produced a real word, just not the intended one
                 (``বারি যাব`` for ``বাড়ি যাব``); a context-model job.
* malformed   -- the produced token is not in the vocabulary for its script
                 (``মিশাইতে`` for ``মিশাতে``); an edit-distance/rules job.
* missing     -- an expected token is absent (dropped audio); a recogniser job.

Vocabulary comes from files already in this repo, read-only: the generated Bangla
lexicon (89k words) and an English list for mixed-script utterances. If a file is
missing the affected script's errors are reported as ``unverified`` instead of being
silently called malformed.

Standard library only, Python 3.8+.

Usage:
    python3 scripts/score_dictation.py transcript.txt
    python3 scripts/score_dictation.py < transcript.txt
    python3 scripts/score_dictation.py --all transcript.txt

The last line of output is machine-readable:
    SCORE overall_wer=0.0830 valid_wrong=9 malformed=3 missing=2
"""

import argparse
import base64
import functools
import gzip
import json
import re
import sys
import unicodedata
from dataclasses import dataclass, field
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_CORPUS = ROOT / "tests/dictation/bangla_eval.jsonl"

_RAMBLER = (
    ROOT
    / "extensions/rambler-enhancements/src/main/java/com/akshaykadam/pixelboard/extension/rambler"
)
BANGLA_LEXICON_JAVA = _RAMBLER / "GboardRamblerBanglaLexiconData.java"
ENGLISH_WORDS_JAVA = _RAMBLER / "GboardRamblerEnglishWords.java"
LOAN_TABLE = ROOT / "data/loanspell/loan-table.tsv"

BENGALI = re.compile(r"[\u0980-\u09ff]")

# Tokenisation must match the on-device runtime normalizer
# (GboardRamblerBanglaNormalizer.isBengaliWordChar / isJoinableCaseSuffix), otherwise the
# score measures a different string than the one the keyboard actually commits:
#
# * A Bengali word is a maximal run of U+0980-U+09FF plus ZWNJ (U+200C) and ZWJ (U+200D).
#   The zero-width joiners are word-internal in the runtime, so they are kept inside the
#   token: stripping them would silently turn a joiner the recogniser dropped into an
#   exact match, and would merge two words whose joiner the reference depends on.
# * A hyphen (or Unicode dash) directly between two Bengali runs is a case-suffix join:
#   the runtime appends suffixes such as -কে, -টা, -টি, -তে, -এর, -রা, -গুলো, -গুলা, -ই, -ও
#   to the word instead of leaving the hyphen (``কাল-কে`` -> ``কালকে``), so the scorer joins
#   them too. The runtime additionally requires the joined form to be a valid lexicon word
#   or a guaranteed join (কাল/আজ+কে, ...+টা); that gate is deliberately NOT replicated --
#   tokenisation must not depend on the lexicon, or regenerating the lexicon would move
#   the WER without a single transcript changing. Any other hyphen is a separator.
# * All other punctuation (danda, comma, period, ...) separates words; it never joins
#   neighbours. The apostrophe is kept inside English contractions.
#
# Tokens are compared case-insensitively for ASCII and exactly for Bengali, where the
# zero-width joiners above are significant.
WORD_RUN = re.compile(r"[\u0980-\u09ff\u200c\u200d]+|[^\W_]+(?:['\u2019][^\W_]+)*", re.UNICODE)
BENGALI_RUN = r"[\u0980-\u09ff\u200c\u200d]"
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
HYPHEN_SUFFIX_JOIN = re.compile(
    "(?<=%s)[%s](?=(?:%s)(?!%s))" % (
        BENGALI_RUN,
        re.escape(HYPHENS),
        "|".join(JOINABLE_CASE_SUFFIXES),
        BENGALI_RUN,
    )
)


def normalize(text):
    """NFC, then the runtime's hyphenated-case-suffix join (``কাল-কে`` -> ``কালকে``)."""
    text = unicodedata.normalize("NFC", text or "")
    return HYPHEN_SUFFIX_JOIN.sub("", text)


def token_key(token):
    """Comparison form of a token: ASCII words are case-insensitive, Bengali is exact."""
    token = unicodedata.normalize("NFC", token)
    return token.casefold() if token.isascii() else token


def tokenize(text):
    return [token_key(t) for t in WORD_RUN.findall(normalize(text))]


def align(expected, actual):
    """Levenshtein alignment; returns ops as (kind, expected_token, actual_token)."""
    n, m = len(expected), len(actual)
    distance = [[0] * (m + 1) for _ in range(n + 1)]
    for i in range(1, n + 1):
        distance[i][0] = i
    for j in range(1, m + 1):
        distance[0][j] = j
    for i in range(1, n + 1):
        for j in range(1, m + 1):
            substitution = distance[i - 1][j - 1] + (expected[i - 1] != actual[j - 1])
            distance[i][j] = min(substitution, distance[i - 1][j] + 1, distance[i][j - 1] + 1)

    ops = []
    i, j = n, m
    while i > 0 or j > 0:
        if i > 0 and j > 0:
            cost = 0 if expected[i - 1] == actual[j - 1] else 1
            if distance[i][j] == distance[i - 1][j - 1] + cost:
                kind = "match" if cost == 0 else "sub"
                ops.append((kind, expected[i - 1], actual[j - 1]))
                i -= 1
                j -= 1
                continue
        if i > 0 and distance[i][j] == distance[i - 1][j] + 1:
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
    if BENGALI.search(key):
        vocabulary = bangla
    elif key.isascii() and key.isalpha():
        vocabulary = english
    else:
        return "unverified"
    if vocabulary is None:
        return "unverified"
    return "known" if key in vocabulary else "malformed"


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
    examples: list = field(default_factory=list)

    @property
    def errors(self):
        return self.subs + self.deletions + self.insertions

    @property
    def n_expected(self):
        return len(self.expected)

    @property
    def wer(self):
        if self.n_expected == 0:
            return 0.0 if not self.actual else 1.0
        return self.errors / self.n_expected


def score_utterance(item, actual_text, bangla=None, english=None):
    expected = tokenize(item.get("say", ""))
    actual = tokenize(actual_text)
    scored = UtteranceScore(item.get("id", "?"), item.get("lang", "bn"), expected, actual)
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
    for number, line in enumerate(Path(path).read_text(encoding="utf-8").splitlines(), 1):
        line = line.strip()
        if not line or line.startswith("#"):
            continue
        try:
            item = json.loads(line)
        except ValueError as exc:
            raise SystemExit("%s:%d: invalid JSON line (%s)" % (path, number, exc))
        if not item.get("id") or "say" not in item:
            raise SystemExit("%s:%d: every line needs 'id' and 'say'" % (path, number))
        items.append(item)
    return items


def _java_string_chunks(text, method):
    match = re.search(
        r"static\s+String\[\]\s+" + re.escape(method) + r"\(\)\s*\{\s*return new String\[\] \{(.*?)\};",
        text,
        re.S,
    )
    if not match:
        raise ValueError("method %s not found" % method)
    return re.findall(r'"([A-Za-z0-9+/=]+)"', match.group(1))


@functools.lru_cache(maxsize=1)
def load_bangla_lexicon(path=BANGLA_LEXICON_JAVA):
    """Valid Bangla words decoded from the generated lexicon data; None if unavailable."""
    try:
        text = Path(path).read_text(encoding="utf-8")
        chunks = _java_string_chunks(text, "validDeltaGzipBase64Chunks")
        raw = gzip.decompress(base64.b64decode("".join(chunks))).decode("utf-8")
    except (OSError, ValueError, EOFError):
        return None

    words = set()
    previous = ""
    for line in raw.split("\n"):
        if not line:
            continue
        prefix = ord(line[0]) - 33
        word = previous[:prefix] + line[1:]
        previous = word
        words.add(token_key(word))
    return frozenset(words)


@functools.lru_cache(maxsize=1)
def load_english_lexicon():
    """English words for mixed-script utterances; None if unavailable."""
    words = set()
    try:
        text = Path(ENGLISH_WORDS_JAVA).read_text(encoding="utf-8")
        # Support v40+ GZIP_BASE64_CHUNKS, v39 CHUNKS array, and legacy W0..W17 constants.
        gz_match = re.search(
            r"static\s+final\s+String\[\]\s+GZIP_BASE64_CHUNKS\s*=\s*new\s+String\[\]\s*\{(.*?)\};",
            text,
            re.S,
        )
        if gz_match:
            b64 = "".join(re.findall(r'"([A-Za-z0-9+/=]+)"', gz_match.group(1)))
            if b64:
                words.update(gzip.decompress(base64.b64decode(b64)).decode("ascii").split())
        chunks_match = re.search(r"static\s+final\s+String\[\]\s+CHUNKS\s*=\s*new\s+String\[\]\s*\{(.*?)\};", text, re.S)
        if chunks_match:
            for literal in re.findall(r'"([^"]*)"', chunks_match.group(1)):
                words.update(literal.split())
        for literal in re.findall(r'final java\.lang\.String W\d+ = "([^"]*)"', text):
            words.update(literal.split())
    except OSError:
        pass
    try:
        with open(LOAN_TABLE, encoding="utf-8") as handle:
            for line in handle:
                latin = line.split("\t", 1)[0].strip()
                if latin.isascii() and latin.isalpha():
                    words.add(latin)
    except OSError:
        pass
    cleaned = frozenset(w.casefold() for w in words if w.isascii() and w.isalpha())
    return cleaned or None


def _summarize(scores):
    subs = sum(s.subs for s in scores)
    deletions = sum(s.deletions for s in scores)
    insertions = sum(s.insertions for s in scores)
    expected = sum(s.n_expected for s in scores)
    errors = subs + deletions + insertions
    wer = errors / expected if expected else 0.0
    return {
        "utterances": len(scores),
        "expected": expected,
        "subs": subs,
        "deletions": deletions,
        "insertions": insertions,
        "valid_wrong": sum(s.valid_wrong for s in scores),
        "malformed": sum(s.malformed for s in scores),
        "unverified": sum(s.unverified for s in scores),
        "wer": wer,
    }


def _vocabulary_note(bangla, english):
    bangla_note = "%d words" % len(bangla) if bangla else "unavailable (malformed skipped)"
    english_note = "%d words" % len(english) if english else "unavailable (unverified)"
    return "bn=%s, en=%s" % (bangla_note, english_note)


HEADER = "%-7s %-6s %6s %5s %5s %7s %6s %9s" % (
    "id", "lang", "wer", "subs", "ins", "missing", "validW", "malformed")
GROUP_HEADER = HEADER.replace("id  ", "group", 1)


def _row(label, lang, wer, subs, insertions, missing, valid_wrong, malformed):
    return "%-7s %-6s %6.3f %5d %5d %7d %6d %9d" % (
        label, lang, wer, subs, insertions, missing, valid_wrong, malformed)


def render(corpus_path, transcript_label, items, scores, bangla, english, show_all=False):
    lines = [
        "Bangla dictation evaluation",
        "corpus:     %s (%d utterances)" % (corpus_path, len(items)),
        "transcript: %s" % transcript_label,
        "vocabulary: %s" % _vocabulary_note(bangla, english),
        "",
        HEADER,
    ]
    for score in scores:
        if not show_all and score.errors == 0:
            continue
        lines.append(_row(score.id, score.lang, score.wer, score.subs, score.insertions,
                          score.deletions, score.valid_wrong, score.malformed))
    if not show_all and all(s.errors == 0 for s in scores):
        lines.append("(all utterances exact)")

    lines.append("")
    lines.append("missing = expected word absent; validW = real word, wrong choice;"
                 " malformed = not in vocabulary")
    lines.append(GROUP_HEADER)
    for lang in ("bn", "mixed"):
        group = [s for s in scores if s.lang == lang]
        if group:
            summary = _summarize(group)
            lines.append(_row("total", lang, summary["wer"], summary["subs"],
                              summary["insertions"], summary["deletions"],
                              summary["valid_wrong"], summary["malformed"]))
    overall = _summarize(scores)
    lines.append(_row("overall", "-", overall["wer"], overall["subs"],
                      overall["insertions"], overall["deletions"],
                      overall["valid_wrong"], overall["malformed"]))
    if overall["unverified"]:
        lines.append("unverified errors (no vocabulary for script): %d" % overall["unverified"])
    lines.append("")
    lines.append("SCORE overall_wer=%.4f valid_wrong=%d malformed=%d missing=%d" % (
        overall["wer"], overall["valid_wrong"], overall["malformed"], overall["deletions"]))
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
        print(
            "error: corpus has %d utterances but the transcript has %d lines"
            % (len(items), len(transcripts)),
            file=sys.stderr,
        )
        return 2

    if args.no_lexicon:
        bangla = english = None
    else:
        bangla = load_bangla_lexicon()
        english = load_english_lexicon()

    scores = [
        score_utterance(item, line, bangla, english)
        for item, line in zip(items, transcripts)
    ]
    print(render(args.corpus, label, items, scores, bangla, english, show_all=args.all))
    return 0


if __name__ == "__main__":
    sys.exit(main())

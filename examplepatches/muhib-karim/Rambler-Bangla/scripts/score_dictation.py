#!/usr/bin/env python3
"""Score a Bangla dictation transcript against tests/dictation/bangla_eval.jsonl."""
import argparse, functools, json, re, sys
from dataclasses import dataclass, field
from pathlib import Path

_HERE = str(Path(__file__).resolve().parent)
if _HERE not in sys.path: sys.path.insert(0, _HERE)

from bangla_text_contract import HYPHENS, HYPHEN_SUFFIX_JOIN, JOINABLE_CASE_SUFFIXES, WORD_RUN, normalize_contract_text as normalize, pair_error_counts, safe_rate, token_key, tokenize_normalized as tokenize  # noqa: E402
from ml_java_emit import JAVA_DIR as _RAMBLER, LEXICON_JAVA as BANGLA_LEXICON_JAVA, REPO as ROOT, load_english_words_java, load_valid_lexicon as _load_valid_lexicon  # noqa: E402

DEFAULT_CORPUS, ENGLISH_WORDS_JAVA, LOAN_TABLE = ROOT / "tests/dictation/bangla_eval.jsonl", _RAMBLER / "GboardRamblerEnglishWords.java", ROOT / "data/loanspell/loan-table.tsv"
BENGALI = re.compile(r"[\u0980-\u09ff]")
HEADER = "%-7s %-6s %6s %5s %5s %7s %6s %9s" % ("id", "lang", "wer", "subs", "ins", "missing", "validW", "malformed")
GROUP_HEADER = HEADER.replace("id  ", "group", 1)

def align(expected, actual):
    n, m = len(expected), len(actual)
    d = [[j if i == 0 else (i if j == 0 else 0) for j in range(m + 1)] for i in range(n + 1)]
    for i in range(1, n + 1):
        for j in range(1, m + 1): d[i][j] = min(d[i - 1][j - 1] + (expected[i - 1] != actual[j - 1]), d[i - 1][j] + 1, d[i][j - 1] + 1)
    ops, i, j = [], n, m
    while i > 0 or j > 0:
        if i > 0 and j > 0 and d[i][j] == d[i - 1][j - 1] + (cost := int(expected[i - 1] != actual[j - 1])): ops.append(("match" if cost == 0 else "sub", expected[i - 1], actual[j - 1])); i -= 1; j -= 1
        elif i > 0 and d[i][j] == d[i - 1][j] + 1: ops.append(("del", expected[i - 1], None)); i -= 1
        else: ops.append(("ins", None, actual[j - 1])); j -= 1
    ops.reverse(); return ops

def classify(token, bangla, english):
    key = token_key(token)
    vocab = bangla if BENGALI.search(key) else (english if key.isascii() and key.isalpha() else None)
    return "unverified" if vocab is None else ("known" if key in vocab else "malformed")

@dataclass
class UtteranceScore:
    id: str; lang: str; expected: list; actual: list
    subs: int = 0; deletions: int = 0; insertions: int = 0; valid_wrong: int = 0; malformed: int = 0; unverified: int = 0
    raw_word_errors: int = 0; raw_n_expected: int = 0; raw_char_errors: int = 0; raw_n_expected_chars: int = 0; norm_char_errors: int = 0; norm_n_expected_chars: int = 0
    examples: list = field(default_factory=list)
    @property
    def errors(self): return self.subs + self.deletions + self.insertions
    @property
    def n_expected(self): return len(self.expected)
    @property
    def wer(self): return safe_rate(self.errors, self.n_expected) if self.n_expected else (0.0 if not self.actual else 1.0)
    @property
    def norm_wer(self): return self.wer
    @property
    def raw_wer(self): return safe_rate(self.raw_word_errors, self.raw_n_expected)
    @property
    def raw_cer(self): return safe_rate(self.raw_char_errors, self.raw_n_expected_chars)
    @property
    def norm_cer(self): return safe_rate(self.norm_char_errors, self.norm_n_expected_chars)

def score_utterance(item, actual_text, bangla=None, english=None):
    expected, actual, rwe, rrw, rce, rrc, nce, nrc = pair_error_counts(item.get("say", "") or "", actual_text)
    scored = UtteranceScore(item.get("id", "?"), item.get("lang", "bn"), expected, actual, raw_word_errors=rwe, raw_n_expected=rrw, raw_char_errors=rce, raw_n_expected_chars=rrc, norm_char_errors=nce, norm_n_expected_chars=nrc)
    for kind, exp, got in align(expected, actual):
        if kind == "match": continue
        if kind == "del":
            scored.deletions += 1
            if len(scored.examples) < 5: scored.examples.append("missing " + exp)
            continue
        if kind == "sub": scored.subs += 1
        else: scored.insertions += 1
        v = classify(got, bangla, english)
        if v == "known": scored.valid_wrong += 1
        elif v == "malformed": scored.malformed += 1
        else: scored.unverified += 1
        if len(scored.examples) < 5: scored.examples.append(f"{exp} -> {got}")
    return scored

def load_corpus(path):
    items = []
    for num, raw in enumerate(Path(path).read_text(encoding="utf-8").splitlines(), 1):
        if not (line := raw.strip()) or line.startswith("#"): continue
        try: item = json.loads(line)
        except ValueError as exc: raise SystemExit(f"{path}:{num}: invalid JSON line ({exc})")
        if not item.get("id") or "say" not in item: raise SystemExit(f"{path}:{num}: every line needs 'id' and 'say'")
        items.append(item)
    return items

@functools.lru_cache(maxsize=1)
def load_bangla_lexicon(path=BANGLA_LEXICON_JAVA):
    try: return frozenset(token_key(w) for w in _load_valid_lexicon(Path(path)))
    except (OSError, ValueError, EOFError): return None

@functools.lru_cache(maxsize=1)
def load_english_lexicon():
    words = set()
    try: words.update(load_english_words_java(ENGLISH_WORDS_JAVA))
    except (OSError, ValueError, EOFError): pass
    try: words.update(latin for line in Path(LOAN_TABLE).read_text(encoding="utf-8").splitlines() if (latin := line.split("\t", 1)[0].strip()).isascii() and latin.isalpha())
    except OSError: pass
    return frozenset(w.casefold() for w in words if w.isascii() and w.isalpha()) or None

def _summarize(scores):
    sums = {k: sum(getattr(s, k) for s in scores) for k in ("subs", "deletions", "insertions", "n_expected", "valid_wrong", "malformed", "unverified", "raw_word_errors", "raw_n_expected", "raw_char_errors", "raw_n_expected_chars", "norm_char_errors", "norm_n_expected_chars")}
    exp = sums["n_expected"]; nw = (sums["subs"] + sums["deletions"] + sums["insertions"]) / exp if exp else 0.0
    return {**sums, "utterances": len(scores), "expected": exp, "wer": nw, "norm_wer": nw,
            "norm_cer": sums["norm_char_errors"] / sums["norm_n_expected_chars"] if sums["norm_n_expected_chars"] else 0.0,
            "raw_wer": sums["raw_word_errors"] / sums["raw_n_expected"] if sums["raw_n_expected"] else 0.0,
            "raw_cer": sums["raw_char_errors"] / sums["raw_n_expected_chars"] if sums["raw_n_expected_chars"] else 0.0}

def _row(label, lang, wer, subs, ins, missing, valid_w, malformed): return "%-7s %-6s %6.3f %5d %5d %7d %6d %9d" % (label, lang, wer, subs, ins, missing, valid_w, malformed)

def render(corpus_path, transcript_label, items, scores, bangla, english, show_all=False):
    bn_note, en_note = (f"{len(bangla)} words" if bangla else "unavailable (malformed skipped)"), (f"{len(english)} words" if english else "unavailable (unverified)")
    lines = ["Bangla dictation evaluation", f"corpus:     {corpus_path} ({len(items)} utterances)", f"transcript: {transcript_label}", f"vocabulary: bn={bn_note}, en={en_note}", "", HEADER]
    lines += [_row(s.id, s.lang, s.wer, s.subs, s.insertions, s.deletions, s.valid_wrong, s.malformed) for s in scores if show_all or s.errors]
    if not show_all and all(s.errors == 0 for s in scores): lines.append("(all utterances exact)")
    lines += ["", "missing = expected word absent; validW = real word, wrong choice; malformed = not in vocabulary", GROUP_HEADER]
    for lang in ("bn", "mixed"):
        if (grp := [s for s in scores if s.lang == lang]):
            sm = _summarize(grp); lines.append(_row("total", lang, sm["wer"], sm["subs"], sm["insertions"], sm["deletions"], sm["valid_wrong"], sm["malformed"]))
    ov = _summarize(scores); lines.append(_row("overall", "-", ov["wer"], ov["subs"], ov["insertions"], ov["deletions"], ov["valid_wrong"], ov["malformed"]))
    if ov["unverified"]: lines.append(f"unverified errors (no vocabulary for script): {ov['unverified']}")
    lines += ["", "METRICS raw_wer=%.4f raw_cer=%.4f norm_wer=%.4f norm_cer=%.4f" % (ov["raw_wer"], ov["raw_cer"], ov["norm_wer"], ov["norm_cer"]),
              "SCORE overall_wer=%.4f valid_wrong=%d malformed=%d missing=%d" % (ov["wer"], ov["valid_wrong"], ov["malformed"], ov["deletions"])]
    return "\n".join(lines)

def main(argv=None):
    ap = argparse.ArgumentParser(description="Score a Bangla dictation transcript against the evaluation corpus.", epilog="The transcript has one output line per corpus utterance, in corpus order.")
    ap.add_argument("transcript", nargs="?"); ap.add_argument("--corpus", default=str(DEFAULT_CORPUS)); ap.add_argument("--all", action="store_true"); ap.add_argument("--no-lexicon", action="store_true")
    args = ap.parse_args(argv); items = load_corpus(args.corpus)
    transcripts, label = (sys.stdin.read().splitlines(), "<stdin>") if args.transcript in (None, "-") else (Path(args.transcript).read_text(encoding="utf-8").splitlines(), args.transcript)
    while transcripts and not transcripts[-1].strip() and len(transcripts) > len(items): transcripts.pop()
    if len(transcripts) != len(items): print(f"error: corpus has {len(items)} utterances but the transcript has {len(transcripts)} lines", file=sys.stderr); return 2
    bangla, english = (None, None) if args.no_lexicon else (load_bangla_lexicon(), load_english_lexicon())
    print(render(args.corpus, label, items, [score_utterance(it, ln, bangla, english) for it, ln in zip(items, transcripts)], bangla, english, show_all=args.all)); return 0

if __name__ == "__main__":
    sys.exit(main())

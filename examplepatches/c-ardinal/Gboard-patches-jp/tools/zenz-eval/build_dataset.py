#!/usr/bin/env python3
"""Builds the zenz reranking evaluation set (tools/zenz-eval/cases.tsv) from Aozora Bunko.

Source: globis-university/aozorabunko-clean (CC BY 4.0; the texts are public domain), works in
modern orthography (新字新仮名) only. Sudachi (SudachiDict core) segments sentences and gives readings.

Each case approximates one Mozc conversion step:
  - unit: a content word written with kanji plus the particles/auxiliaries after it (a bunsetsu);
  - reading: the unit's reading in katakana, as ZenzPrompt sends it;
  - context: the sentence before the unit, last 40 characters (ZenzPrompt.MAX_CONTEXT);
  - candidates: the unit with its head word replaced by every homophone (same reading, same part
    of speech) seen at least MIN_COUNT times in the corpus, most frequent first. This frequency
    order stands in for Mozc's order; it is not Mozc's actual ranking;
  - variant groups: candidates whose head words share Sudachi's normalized form are spelling
    variants of one word, and any of them counts as correct.
Only cases with two or more distinct words among the candidates are kept.

Usage: build_dataset.py AOZORA_JSONL_GZ OUTPUT_TSV
Requires: sudachipy, sudachidict_core (pip).
"""
import collections
import gzip
import hashlib
import json
import re
import sys

from sudachipy import dictionary, tokenizer

INDEX_WORKS = 3000        # works scanned for the homophone index
CASE_COUNT = 3000         # cases written
MAX_CASES_PER_WORK = 3
MIN_COUNT = 3             # a homophone must appear this often to become a candidate
MAX_CANDIDATES = 8        # GboardZenzReranker.MAX_CANDIDATES
MAX_CONTEXT = 40          # ZenzPrompt.MAX_CONTEXT
CONTENT_POS = {"名詞", "動詞", "形容詞", "形状詞", "副詞"}
TRAILING_POS = {"助詞", "助動詞", "接尾辞"}
KANJI = re.compile(r"[一-鿿々]")
KATAKANA = re.compile(r"^[ァ-ヶー]+$")
SENTENCE = re.compile(r"[^。！？!?\n]+[。！？!?]?")


def works(path):
    with gzip.open(path, "rt", encoding="utf-8") as source:
        for line in source:
            row = json.loads(line)
            if row["meta"].get("文字遣い種別") == "新字新仮名":
                yield row["meta"]["作品ID"], row["text"]


def sentences(text):
    for paragraph in text.split("\n"):
        for match in SENTENCE.finditer(paragraph):
            sentence = match.group(0).strip("　 ")
            if 8 <= len(sentence) <= 80 and KANJI.search(sentence):
                yield sentence


def pos_key(morpheme):
    pos = morpheme.part_of_speech()
    return pos[0] if pos[0] != "動詞" else pos[0] + "/" + pos[4] + "/" + pos[5]


def usable(morpheme):
    reading = morpheme.reading_form()
    return (morpheme.part_of_speech()[0] in CONTENT_POS and KANJI.search(morpheme.surface())
            and KATAKANA.match(reading) is not None and not re.search(r"[0-9０-９]", morpheme.surface()))


def main(source, output):
    tok = dictionary.Dictionary(dict="core").create()
    mode = tokenizer.Tokenizer.SplitMode.A

    homophones = collections.defaultdict(collections.Counter)
    normalized = collections.defaultdict(collections.Counter)
    selected = []
    for index, (work_id, text) in enumerate(works(source)):
        if index >= INDEX_WORKS:
            break
        for sentence in sentences(text):
            for morpheme in tok.tokenize(sentence, mode):
                if usable(morpheme):
                    homophones[(morpheme.reading_form(), pos_key(morpheme))][morpheme.surface()] += 1
                    normalized[morpheme.surface()][morpheme.normalized_form()] += 1
        selected.append((work_id, text))

    # Deterministic, spread across works: rank sentences by a hash and take a few per work.
    pool = []
    for work_id, text in selected:
        ranked = sorted(sentences(text), key=lambda s: hashlib.sha1((work_id + s).encode()).hexdigest())
        pool.extend((work_id, s) for s in ranked[:20])
    pool.sort(key=lambda item: hashlib.sha1((item[0] + item[1]).encode()).hexdigest())

    cases = []
    per_work = collections.Counter()
    for work_id, sentence in pool:
        if len(cases) >= CASE_COUNT:
            break
        if per_work[work_id] >= MAX_CASES_PER_WORK:
            continue
        case = make_case(list(tok.tokenize(sentence, mode)), homophones, normalized, sentence)
        if case is not None:
            cases.append(case)
            per_work[work_id] += 1

    with open(output, "w", encoding="utf-8") as out:
        out.write("# context\treading\tcorrect\tcandidates (| separated, frequency order)"
                  "\tvariant group of each candidate (, separated)\n")
        for context, reading, correct, candidates, variant in cases:
            out.write(f"{context}\t{reading}\t{correct}\t{'|'.join(candidates)}"
                      f"\t{','.join(map(str, variant))}\n")
    print(f"wrote {len(cases)} cases to {output}", file=sys.stderr)


def make_case(morphemes, homophones, normalized, sentence):
    # Pick the hashed-first head word that has homophones, deterministically.
    heads = [i for i, m in enumerate(morphemes) if usable(m)]
    heads.sort(key=lambda i: hashlib.sha1((sentence + str(i)).encode()).hexdigest())
    for i in heads:
        head = morphemes[i]
        counter = homophones.get((head.reading_form(), pos_key(head)))
        if not counter:
            continue
        surfaces = [s for s, c in counter.most_common() if c >= MIN_COUNT]
        if head.surface() not in surfaces or len(surfaces) < 2:
            continue
        end = i + 1
        while end < len(morphemes) and morphemes[end].part_of_speech()[0] in TRAILING_POS:
            end += 1
        tail = morphemes[i + 1:end]
        tail_reading = "".join(m.reading_form() for m in tail)
        if tail and not KATAKANA.match(tail_reading):
            continue
        tail_surface = "".join(m.surface() for m in tail)
        surfaces = surfaces[:MAX_CANDIDATES]
        if head.surface() not in surfaces:
            surfaces[-1] = head.surface()
        candidates = [s + tail_surface for s in surfaces]
        context = "".join(m.surface() for m in morphemes[:i])[-MAX_CONTEXT:]
        reading = head.reading_form() + tail_reading
        if any("\t" in c or "|" in c for c in candidates):
            continue
        # Spelling variants of one word (終った/終わった, 洩れて/漏れて) share Sudachi's normalized
        # form; choosing any of them counts as correct.
        groups = {}
        variant = [groups.setdefault(normalized[s].most_common(1)[0][0], len(groups)) for s in surfaces]
        if len(groups) < 2:
            continue  # only spelling variants: any choice is right, nothing to evaluate
        return context, reading, candidates.index(head.surface() + tail_surface), candidates, variant
    return None


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])

# Context repair (bigram) — design

Phase 2 of [`SPELLING-PLAN.md`](SPELLING-PLAN.md). Fixes error **class 1**: dictation emits
*valid* Bengali words that are not the words the speaker said.

| Observable | Intended | Why a spell checker cannot help |
|---|---|---|
| `বারি যাব` | `বাড়ি যাব` | `বারি` is a real word (`বাড়ি`/`বাড়ী`/`বারি`/`বারী` all sit in one skeleton class) |
| `জর্জ জর্জ` | `জোরে জোরে` | `জর্জ` is a real word (George) |

Status: **design only**. No production code. Every number below is either measured on this
machine (marked *(measured)*) or explicitly flagged as an estimate with the way to measure it.

Measurements in this document were produced with throwaway scripts under `/tmp`, from
`ben_news_2020_300K` + `ben_wikipedia_2021_300K` (**7,456,617 Bengali tokens**, *(measured)*) and
the repo's own generated lexicon (`GboardRamblerBanglaLexiconData`: 89,556 valid words, 29,423
spoken-frequency-ranked words).

## 0. The one thing this design must not do

Replace a word because a *better* word is statistically likely. That is a corruption engine.
Bengali has free-ish word order and very flat successor distributions, so "most likely next word"
is usually wrong:

- *(measured)* On 7.5M tokens / 59,242-word vocabulary, the single highest-probability successor of
  a word matches the word actually written only **13.8 %** of the time (measured on the 98.5 % of
token positions that have a successor row at all). A naive "rewrite to argmax" policy would
therefore be wrong at ~86 % of the positions it touched.
- *(measured)* Successors of `বাড়ি`: `থেকে` 426, `ফিরেছেন` 175, `ফিরে` 99, `বাড়ি` 96, `গিয়ে` 84.
  None of them is the word a speaker saying `বাড়ি যাব` wants next.

So the layer is a **veto, not a generator**: it may only substitute a word from a *closed,
sound-alike candidate set* and only when the bigram table holds **positive evidence for the
candidate and materially less for the original**. Everything else passes through untouched.

## 1. Corpus

### 1.1 What is available, verified

All URLs below were fetched from this machine on 2026-11-30. `HTTP 200` + `Content-Length` are
real probe results, not copied from documentation.

| Source | URL | Licence | Size (verified) | Verdict |
|---|---|---|---|---|
| Leipzig `ben_news_2020_100K` | <https://downloads.wortschatz-leipzig.de/corpora/ben_news_2020_100K.tar.gz> | CC BY (see 1.2) | 18,077,883 B, `Last-Modified` 2021-03-31, 100,000 sentences | **use** |
| Leipzig `ben_news_2020_300K` | <https://downloads.wortschatz-leipzig.de/corpora/ben_news_2020_300K.tar.gz> | CC BY | 54,196,306 B, 300,000 sentences | **use (primary)** |
| Leipzig `ben_wikipedia_2021_100K` | <https://downloads.wortschatz-leipzig.de/corpora/ben_wikipedia_2021_100K.tar.gz> | CC BY | 17,869,523 B, 100,000 sentences | use |
| Leipzig `ben_wikipedia_2021_300K` | <https://downloads.wortschatz-leipzig.de/corpora/ben_wikipedia_2021_300K.tar.gz> | CC BY | 53,241,533 B, 300,000 sentences | **use (primary)** |
| Leipzig `ben_wikipedia_2021_1M` | <https://downloads.wortschatz-leipzig.de/corpora/ben_wikipedia_2021_1M.tar.gz> | CC BY | 176,314,457 B, 1,000,000 sentences | optional |
| Bengali Wikipedia XML dump | <https://dumps.wikimedia.org/bnwiki/latest/bnwiki-latest-pages-articles.xml.bz2> | CC BY-SA 4.0 / GFDL | 550,211,600 B, `Last-Modified` 2026-11-01 | fallback (needs wikitext stripping) |
| `wikimedia/wikipedia` `20231101.bn` | <https://huggingface.co/datasets/wikimedia/wikipedia> | CC BY-SA 3.0 + GFDL | 143,069 rows, 343,885,999 B parquet | fallback (clean text already) |
| `HuggingFaceFW/fineweb-2` `ben_Beng` | <https://huggingface.co/datasets/HuggingFaceFW/fineweb-2> | ODC-BY 1.0 | 15,244,820 docs, 23.89 GB parquet (5 shards × 4.8 GB) | **use if more data is needed** |
| `ai4bharat/IndicCorpV2` `data/bn.txt` | <https://huggingface.co/datasets/ai4bharat/IndicCorpV2> | CC-0 *(declared in card prose only)* | 15,992.9 MB single file | optional, see caveat |
| `oscar-corpus/OSCAR-2301` | <https://huggingface.co/datasets/oscar-corpus/OSCAR-2301> | CC0-1.0 | — | **blocked**: `gated: manual` |
| `csebuetnlp/xlsum` | <https://huggingface.co/datasets/csebuetnlp/xlsum> | CC BY-NC-SA 4.0 | — | **excluded**: NC |
| `ai4bharat/samanantar` | <https://huggingface.co/datasets/ai4bharat/samanantar> | CC BY-NC 4.0 | — | **excluded**: NC |

Friction notes, honestly:

- **The Leipzig portal HTML is behind an Anubis proof-of-work wall.** `https://wortschatz.uni-leipzig.de/en/download/Bengali`
  and `/en/usage` both return HTTP 200 with a JavaScript challenge, not content, for non-browser
  clients. **The `downloads.wortschatz-leipzig.de/corpora/*.tar.gz` files themselves are not
  gated** — `curl` gets them directly. So: browsing the catalogue is awkward, downloading is not.
- **Dataset names must be discovered, not listed.** `https://downloads.wortschatz-leipzig.de/corpora/`
  returns 403 (no directory listing), and `https://api.wortschatz-leipzig.de/ws/corpora/` returned
  only 3 Bengali entries (`ben_community_2017`, `ben_newscrawl_2014_300K`, `ben_wikipedia_2018_300K`)
  while the actual live files are `ben_news_2020_*` and `ben_wikipedia_2021_*`. The dated filenames
  in the table above were found by probing; `ben_news_2018_*`, `ben_web_2019_*`, `ben-bd_*` all 404.
  **Re-probe before every corpus rebuild** — this is a moving target.
- `ben_wikipedia_2018_300K` appears in the API listing but the file 404s; do not script against
  the API's corpus list.
- `IndicCorpV2` has **no structured licence field** (`cardData.license` is `null`); CC-0 appears only
  in card prose. If it is ever needed, record the exact card revision in `THIRD-PARTY-NOTICES.md`.
- Both NC corpora are excluded. The app is distributed as source and APK, and "non-commercial" is
  not a position we can defend per-derivative. Do not reintroduce them later for "just a count".

### 1.2 Leipzig licence, as actually read

The live terms page is Anubis-blocked, so this is from the Internet Archive capture of
<https://www.wortschatz.uni-leipzig.de/en/usage> (2023-06-02):

> Any data and applications provided by Projekt Deutscher Wortschatz are subject to copyright.
> Permission for use is granted free of charge solely for non-commercial personal and scientific
> purposes licensed under the Creative Commons License **CC BY-NC**. […] **All corpora provided for
> download are licensed under CC BY.**

Read it precisely, because the two halves differ:

- The **query interface / web API** data is **CC BY-NC** — so we must not scrape results out of the
  Wortschatz web interface. (Listing the corpus catalogue through the documented REST service to
  pick file names is fine; deriving the model from API query results is not.)
- The **downloaded corpora** are **CC BY** — commercial use allowed, attribution required.

Attribution we must ship (add to `THIRD-PARTY-NOTICES.md` in the implementation PR, before any model
file lands in the tree): *"Bengali bigram statistics derived from the Leipzig Corpora Collection
(ben_news_2020, ben_wikipedia_2021), © Universität Leipzig / Sächsische Akademie der Wissenschaften /
InfAI, licensed CC BY."*

The news subcorpus is assembled from third-party publishers; Leipzig asserts CC BY over the
compilation. **We never redistribute the sentence text** — only pruned integer counts, which is both
safer and all the runtime needs. If legal review objects to CC BY over news-derived counts, the
Wikipedia-only variant (`ben_wikipedia_2021_1M`, CC BY-SA 3.0/GFDL ⟶ counts of facts, still
attributed) is the fallback, at the cost of a more encyclopaedic register (see 1.3).

### 1.3 How much text — measured, plus the register problem

Measured on the two 300K slices (600,000 sentences):

| Metric | Value |
|---|---|
| Bengali tokens | 7,456,617 |
| Distinct types | 316,758 |
| Types seen once | 185,208 (58.5 %) |
| Types with count ≥ 5 | 60,968 |
| Distinct bigrams over a 59,242-word vocab | 2,233,193 |
| Tokens per sentence | 12.4 |

Corpus size needed is set by **bigram coverage**, not by type count. Rule: after building the model
on the training split, count on a held-out split how often the *true* pair `(prev, word)` survives
pruning. That number is the ceiling on everything downstream. *(measured: 98.5 % of in-vocab token
positions have a non-empty successor list for their predecessor, but only 13.8 % of them find the
true word at rank 1.)*

Recommendation: **≥ 20M Bengali tokens** for a 25k-word vocabulary, **50M+** for a 60k–90k
vocabulary. That is roughly 1.6M–4M sentences at the measured 12.4 tokens/sentence. Justification is
empirical, not theoretical: from 2.5M tokens to 7.5M tokens the distinct-bigram count grew
480k → 2.23M (4.6×) with no sign of saturation, and singleton types are still 58.5 %.

**The real problem is register, and it is worse than the volume problem.** The flagship example is
not in any news/wiki model:

| Probe pair | count in 7.5M news+wiki tokens |
|---|---|
| `বারি → যাব` | 0 |
| `বাড়ি → যাব` | **1** |
| `জোরে → জোরে` | 7 |
| `বাড়ি → থেকে` | 426 |

`বাড়ি যাব` ("will go home") is conversational. News and encyclopaedia text say `বাড়ি ফিরেছেন`
(returned home). So a Leipzig-trained table **has almost no evidence for the very error the plan
opens with**, and the confidence gate will correctly refuse to act — i.e. *shipping 2 MB of news
bigrams may leave the motivating bug unfixed.*

There is no openly licensed Bengali **spoken-sentence** corpus at usable scale. What exists is
either formal (Leipzig, Wikipedia, IndicCorp, fineweb-2) or non-commercial (`xlsum`, `samanantar`)
or of unclear provenance (movie subtitles — the origin of the `bn_full` word list already in
`GboardRamblerBanglaLexiconData`, but subtitle *text* is not ours to redistribute). Consequences,
all of which this design adopts:

1. **Build the shipped table from formal corpora, and know it is a formal-register model.**
2. **Add a small spoken-register table from the project's own dictation corpus** — the Phase 0 eval
   set plus the maintainer's own dictation transcripts (already recorded for release gating). This
   is *our* text, it is conversational, and it is exactly the register that fails. Even 5,000
   sentences of it will out-rank 50M tokens of news on the phrases that actually break. It shipping
   inside the APK is fine (we own it); signing-off that it contains no third-party personal data is
   part of the task.
3. **Never train on user dictation.** No device data leaves the phone in Phase 2. Per-user adaptation
   is Phase 4, on-device only, in the personal store.
4. Mix weights, per 1M tokens, when merging counts:
   `×1.0` formal corpora, `×20` project spoken corpus (small, high-precision), `×5` Phase 0 eval
   transcripts. The weight is a knob; tune it on the Phase 0 set, not by taste.

### 1.4 Tokenisation (must match at train and run time)

- Split on Unicode whitespace (both the runtime and `score_dictation.py` do).
- Strip the edge punctuation set `।॥?!.,;:"'()[]{}—–…«»/\\|*_·-`.
- ZWJ/ZWNJ: the runtime's `BN_RE` *accepts* them inside a word, while `score_dictation.py` deletes
  them outright. Pick one before building — mismatch here means ids that never match at run time.
  Recommendation: keep inside, strip at edges, and make the scorer agree.
- One known trap: `score_dictation.py` translates `-` to a separator, which splits hyphenated case
  suffixes (`কাল-কে`), while `GboardRamblerBanglaNormalizer.isJoinableCaseSuffix` deliberately joins
  them (`কাল-কে → কালকে`, keeping `বাংলা-ইংলিশ` apart). The two tokenisers therefore disagree on
  exactly the words the orthography engine cares about — reconcile before the numbers mean anything.
- NFC-normalise (the runtime already does; the trainer must too, or ids will never match).
- Keep only `^[\u0980-\u09FF\u200C\u200D]+$` tokens for counting. A token containing Latin script,
  digits, or any other script **breaks the chain**: it is neither a predecessor nor a successor.
  This mirrors the runtime, where numbers/URLs/mixed words are fail-closed anyway.
- Drop sentences shorter than 3 Bengali tokens (no usable context).

## 2. Model format

### 2.1 Vocabulary

Two options; the sizes in 2.3 are for (A).

- **(A) Bigram vocabulary = spoken-25k ∪ corpus-top-50k = 59,242 words** *(measured)*. Every word
  the model can *predict* is in this set. Words outside it are never repaired and break the chain.
- **(B) Bigram vocabulary = the full 89,556-word valid lexicon.** Bigger table, but 30k of those
  words are rare enough that their successor lists will be pure singletons — noise. Only worth it
  after the corpus is ≥50M tokens.

Pick (A) for the first release. The runtime still uses the full 89,556-word lexicon for
"is this a valid word" and for candidate generation.

### 2.2 Byte layout

Little-endian throughout. Word ids are 0..V-1 in **sorted UTF-8 byte order of the word**, which
makes the layout deterministic across rebuilds and lets the id field be narrowed later without
changing the ranking semantics.

```
offset  bytes  field
0       4      magic            'G','B','N','1'
4       2      version          = 1
6       4      V                vocabulary size, u32
10      1      K                max successors per head word
11      1      flags            bit0: id width (0 = u32, 1 = u24); bit1: reserved
12      4      crc32            over bytes [16, EOF)
16      4      vocab_len        u32
20      vocab_len   vocabulary block, front-coded, V records, records in id order:
                        u8  lcp        chars shared with previous word (0..255)
                        u8  suf_len    UTF-8 bytes that follow
                        ... suf_len bytes
       4      off_len          = 4 * (V + 1)
       off_len     offsets        u32 per slot: byte offset into the successor block
                                   offsets[V] is the total successor-block length
       4      succ_len
       succ_len    successors     per head word, sorted by ascending word id:
                        u32 word_id    (V <= 16,777,215)
                        u8  count      min(bigram_count, 255)
```

Notes that matter for correctness:

- **The stored value is a truncated count, not a probability.** Because the verdict always compares
  two successors of the *same* predecessor, the normaliser `C(prev)` cancels and the comparison
  `count(cand) vs count(orig)` is exactly the probability ratio. Nothing needs normalising, and
  quantisation error cannot flip a decision. Counts above 255 clip, which is harmless: a clipped
  255-vs-255 tie fails closed.
- Rows are sorted by word id (not by count) so the reader can binary-search a row and so the
  successor block compresses. Rank order is recoverable by scanning ≤ K ≤ 16 entries.
- `lcp` is capped at 255 and `suf_len` at 255; Bengali words are far shorter, and the trainer must
  assert both.

### 2.3 Pruning and size — measured

Pruning rule: keep a bigram when `count >= 2`, then keep at most the `K` highest-count successors of
each head word (ties broken by ascending word id, for determinism).

Built from 7.5M tokens, V = 59,242 *(measured — these are real serialized files, not estimates)*:

| Variant | Head words | Entries | Raw bytes | gzip −9 | base64(gzip) in dex | 48 KB chunks |
|---|---|---|---|---|---|---|
| **K=8, count≥2** | 40,401 | 156,282 | **1,531,409 (1.53 MB)** | 664,285 (649 KB) | **885,716 (865 KB)** | 19 |
| K=16, count≥2 | 40,401 | 215,372 | 1,826,859 (1.83 MB) | 834,983 (815 KB) | 1,113,312 (1.06 MB) | 24 |
| K=8, count≥3 (serialised by the same builder, not gzipped) | 28,524 | 100,497 | 1,252,484 (1.25 MB) | — | — | — |

Breakdown for K=8: vocabulary block 512,999 B, offsets 236,972 B, successors 781,410 B (5 B/entry).

**Ship K=8, count≥2: ≈0.87 MB added to the APK.** That is the number to put in the release notes.

How to make it smaller if needed (arithmetic, not measured): V = 59,242 fits in u16, so a 3-byte
record (`u16 id + u8 count`) cuts the successor block from 781,410 B to 468,846 B — about 300 KB raw,
perhaps 100 KB in the dex once gzipped, to be measured. u24 ids give a 4-byte record as a middle
option. Only worth doing if the dex gets tight.

How it gets *bigger*, and the bound: the table is structurally capped at `V × K` entries. At
V=59,242, K=8 that is 473,936 entries = 2.37 MB raw / ~1.35 MB in dex — that is the worst case, and
a 50M-token corpus will approach it. At V=89,556 with K=16 the cap is 1.43M entries ≈ 7.2 MB raw,
which is where "2–4 MB" from `SPELLING-PLAN.md` becomes right. **Decide the vocabulary before the
corpus, because the vocabulary sets the size ceiling.**

### 2.4 How it is shipped and loaded

The patch injects classes into Gboard's own dex, and the project ships no data file today — every
table lives in generated Java. So the established mechanism stays: **gzip → base64 → `String[]` chunks ≤ 48,000 chars** in a
generated `GboardRamblerBigramData.java`, exactly as `GboardRamblerBanglaLexiconData` does today
(48,000 is the repo's chosen value, safely under the 65,535-byte constant-pool UTF-8 limit).

Load path, measured on this machine (OpenJDK 21, x86; a mid-range phone is ~3–5× slower):

| Step | Measured |
|---|---|
| base64 decode + gunzip + parse to `String[]` + two `int[]` | 42–48 ms warm, 82–158 ms cold |
| heap after load | ~6.9 MB |
| `decide()` with int ids | 0.084 µs/word |
| `decide()` including two `String → id` binary searches | 0.66 µs/word |

**Loading must never happen on the commit path.** Reuse the pattern already in production for the
loanword table: kick off `GboardRamblerBigram.loadAsync()` next to the existing
`GboardRamblerBanglaLexicon.preload()` / `GboardRamblerLoanSpell.preload()` calls in
`RamblerTextPipeline.syncActiveGboardKeyboard`, and let the consumer `await` the model's own
`CountDownLatch` with the same 150 ms budget those two already use
(`GboardRamblerLoanSpell.READY.await(150L, MILLISECONDS)`). Until loaded, `repair()` returns its input unchanged (fail-closed, no stutter).
Cold path must be measured on SM-S918B and SM-G975F before shipping; if 150 ms is not enough, load
off-thread with no await and let the first dictation of a session go unrepaired.

Memory: ~6.9 MB of `String[]` + int arrays is real pressure on a keyboard process. If measured heap
on device is a problem, the cheaper representation is (a) keep the vocab block as `byte[]` and
binary-search it byte-wise (saves ~5 MB, costs ~1 µs/word), or (b) drop the `String[]` entirely and
look up by hashing the UTF-8 bytes. Try (a) first; it is a contained change to two methods.

## 3. Runtime algorithm

### 3.1 Where it hooks

`RamblerTextPipeline.processCommitText` already has everything needed:

```
processCommitText(pcn, rawText)
  ├─ resolveContext() / resolveEditorInfo(pcn)
  ├─ isSensitiveOrIncognitoField(editorInfo)        ← reuse verbatim as the master gate
  ├─ GboardRamblerScriptFix.processVoice(text)      ← script/orthography normalisation
  ├─ >>> NEW: GboardRamblerContextRepair.repair(text, state, editorInfo)   <<<
  ├─ transformText(...)                             ← snippets, find & replace, IME action
  └─ stats / @-mention learning / history
```

Placement is deliberate: **after** script normalization (so the tokens are already NFC Bengali and
the orthography engine has had its say) and **before** history/stats (so statistics describe what
the user actually got).

**The previous word comes from the editor, not from our own bookkeeping.** `pcn` is the
`InputConnection`, so the authoritative context is a read-back:

```java
CharSequence before = pcn.getTextBeforeCursor(48, 0);   // may return null on some fields
```

Take the last Bengali token of that string as `p`. This is better than a state machine in every
respect: it survives the user moving the cursor, switching fields mid-sentence, undo, and any commit
we did not see. Fallback order:

1. `getTextBeforeCursor(48, 0)` yields a trailing Bengali token → that is `p` (authoritative).
2. Otherwise use the internal `State.lastWord`, maintained only for contiguous commits.
3. Otherwise **do not repair.**

```java
static final class State {      // fallback only; guarded by the caller's lock
    String lastWord;            // last Bengali word we committed, null when the chain broke
    int    lastWordId;          // -1 when not in the bigram vocabulary
}
```

The fallback chain breaks (sets `lastWord = null`) on `onStartInput`, `onFinishInput`, field or
`inputType`/`imeOptions` change, any commit not starting with a Bengali word character at a word
boundary, any commit containing a newline, and any commit whose predecessor did not end in
whitespace. **If neither path yields a trustworthy `p`, do not repair** — a wrong `prev` is worse
than no repair at all.

### 3.2 Candidate generation

Reuse the *same* sound-alike folding functions the orthography engine already defines in
`GboardRamblerBanglaLexicon` — but run them in reverse: today they map an out-of-vocabulary word to
the best valid word with the same skeleton; here we enumerate the *valid words that share a skeleton
with a valid word*.

| Level | Folding (from `GboardRamblerBanglaLexicon`) | Use at commit |
|---|---|---|
| L1 strict homophone | শ/ষ→স, ণ→ন, ী→ি, ঈ→ই, ূ→ু, ঊ→উ, য→জ, ড়/ঢ়→র, ৎ→ত, ঙ→ং, drop ঁ | **primary** |
| L2 aspiration + jofola | ঝ→জ, ভ→ব, খ→ক, ঘ→গ, থ→ত, ধ→দ, ছ→চ, ফ→প, ঠ→ট, ঢ→ড, ব্য↔বে, geminate collapse, য়→জ | secondary pass |
| L3 dental↔retroflex | ট/ঠ/থ→ত, ড/ঢ/ধ→দ, initial আ↔অ, ৈ→ই, ৌ→উ, strip hasanta | **not at commit** |
| L4 vowel-tolerant | additionally strips া, ো, ু | **never at commit** |

L3/L4 are too aggressive for a *silent* rewrite of valid text: `বল` / `বলো` / `বাল` collapse
together. They stay in the OOV path where they are safe.

Candidate set for a word `w` (in order):

1. All words in the bigram vocabulary that have `skeleton1(x) == skeleton1(w)` and `x != w`.
2. *(measured)* over the 59,242-word vocabulary: 56,374 L1 classes, of which **2,671 are ambiguous**,
   covering **5,539 words (9.3 %)**, and those words account for **21.5 % of running tokens**. Class
   sizes: 2,507 classes of two; 133 of three; 29 of four; 2 of five. So the candidate set is almost
   always tiny — cap it at 8 and sort by unigram count.
3. Drop candidates that fail: not in the 89,556-word valid lexicon; in the user's personal dictionary;
   `|len(x) − len(w)| > 1`; equal after removing the differing fold (i.e. no actual character
   difference); contains Latin/digits.
4. If `w` is in the user's personal dictionary → no candidates at all (hard block).

Build-time artifact: a **secondary ambiguity index** `skeleton1 → member word ids`, so candidate
generation is one hash lookup instead of a 59k-word fold per commit (folding at load time would cost
tens of ms — the same trap as §2.4). *(measured)* it holds 2,671 classes / 5,539 members, i.e.
**≈33 KB as u32 ids, ≈17 KB as u16** — round it to 24 KB and treat it as free.

Example, *(measured)* real ambiguous class: `বাড়ি, বাড়ী, বারি, বারী`. This is exactly the class the
flagship bug lives in — and note that `বাড়ী → বাড়ি` is a *desirable* normalisation the layer gets
for free, which is why the "false positive" measurement in §4 must be adjudicated, not assumed.

**Corpus gap found while writing this:** `জোরে` is **not** in the 89,556-word valid lexicon
(`জর্জ` is, and so is `বাড়ি`, `বারি`). Until `জোরে` and the `-ে` adverbial forms are added to the
lexicon, the second flagship example cannot be repaired by anything in Phase 2 or 3. Small, separate
fix; worth doing first because it is a one-line-ish lexicon change with a test.

### 3.3 Scoring

For a commit whose current word is `w` with predecessor `p`:

```
C(x)   = stored count of bigram (p, x), 0 when x is not in p's successor row
cand   = candidate x maximising C(x)     (ties ⇒ no action)
orig   = w

ACT iff
  C(cand) >= MIN_COUNT                       // positive evidence, not a prior
  AND C(cand) >= RATIO * C(orig)              // materially better than what ASR produced
  AND C(cand) >= RATIO * C(second_candidate)  // candidate is unambiguous among its class
```

The `second_candidate` test subsumes any "is it the top successor" check: if a different successor
of `p` has comparable mass, the candidate is not distinguishable and nothing happens.

There is deliberately **no unigram back-off in the decision.** Measured reason: when
`C(cand) = C(orig) = 0`, backing off to unigram frequency always prefers the more *frequent*
skeleton-mate, which is the wrong answer in exactly the cases we care about (`বারি` rank 13,221 vs
`বাড়ি` rank 2,463 in the spoken list — the frequent one is the error). A first version of this
design did back off, and the simulation in §4 returned **precision 0 %**. Removing the back-off is
what makes the layer safe.

Defaults to start with, then tune on the Phase 0 set: `MIN_COUNT = 5`, `RATIO = 8`.

Safety valves:

- Act at most once per committed fragment; if a fragment would need ≥ 2 rewrites, rewrite none
  (a fragment that needs two is more likely to be a domain/register mismatch than two genuine ASR
  slips).
- Never act within the first 2 words of a fragment (no reliable `p`).
- Never act on a single-token commit, or when `p` is itself in an ambiguous class and was repaired
  earlier in the same fragment.

### 3.4 Fail-closed rules (each one is a hard return of the input string)

| # | Rule | Where it lives |
|---|---|---|
| 1 | Password / VISIBLE_PASSWORD / WEB_PASSWORD / number-password / `IME_FLAG_NO_PERSONALIZED_LEARNING` field | `RamblerTextPipeline.isSensitiveOrIncognitoField(editorInfo)` — reuse, do not re-implement |
| 2 | Incognito / private browsing package (existing package list) | existing gate |
| 3 | Token contains any non-Bengali character: digits, Latin, emoji, other scripts | `^[\u0980-\u09FF\u200C\u200D]+$` on the token |
| 4 | URLs, emails, `#hashtags`, `@handles` | existing `GboardRamblerScriptFix.URL_SPAN`, plus `#`/`@` prefix check; the repair never sees them because `processVoice` already protects spans — assert this with a test |
| 5 | Word the user explicitly added to their personal dictionary (either side of the pair) | personal store |
| 6 | Word inside a "learned exclusion" list (user dismissed this repair once; store the pair) | new, small, on-device only |
| 7 | Bangla↔Latin mixed clause (Mixed mode `abc → বাংলা`) | clause classifier already in `GboardRamblerSentenceLang` |
| 8 | Model not loaded / CRC mismatch / any exception | `try { } catch (Throwable) { return input; }` |
| 9 | Provenance of `p` not proven (§3.1) | state machine |
| 10 | Fragment already repaired once, or ≥2 candidates tie | §3.3 valves |

Rule 8 is not decoration: this layer runs inside Gboard's process, on the commit path, on a device
we do not control. It must be impossible for it to lose text.

### 3.5 Latency budget

Target: **< 5 ms per committed word**, of which this layer gets ≤ 1 ms.

*(measured)* `decide()` cost is 0.66 µs including both `String → id` binary searches, and candidate
generation is one skeleton fold plus ≤ 8 hash lookups (well under 5 µs). So the budget is met with
roughly three orders of magnitude of headroom, and the only real latency risks are the *load*
(§2.4) and pathological inputs (a 500-word fragment) — cap the fragment scan at 64 words and bail.

No allocation in the hot path: reuse a pre-sized `int[8]` scratch for candidates and compare counts,
never build a list.

### 3.6 Pseudocode

```java
static String repair(String text, InputConnection ic, State st, EditorInfo ei) {
    if (text == null || !isLoaded()) return text;
    if (RamblerTextPipeline.isSensitiveOrIncognitoField(ei)) return text;

    int p = previousWordId(ic, st);        // read-back first, state fallback, -1 otherwise
    if (p < 0) return text;                // no trustworthy predecessor => no repair

    // single Bengali token (plus at most a trailing space)
    String tok = text.trim();
    if (tok.isEmpty() || tok.length() > 64) return text;
    for (int i = 0; i < tok.length(); i++) if (!isBengaliWordChar(tok.charAt(i))) return text;

    int w = bigram.id(tok);
    if (w < 0) return text;                                  // not predictable
    if (personalDictionary.contains(tok)) return text;        // user owns this spelling

    int[] cands = new int[8];
    int n = bigram.ambiguousMates(w, cands);                  // <= 8, unigram-ranked, valid-lexicon
    if (n == 0) return text;

    int cOrig = bigram.count(p, w);
    int bestC = 0, bestId = -1, secondC = 0;
    for (int k = 0; k < n; k++) {
        int c = bigram.count(p, cands[k]);
        if (c > bestC) { secondC = bestC; bestC = c; bestId = cands[k]; }
        else if (c > secondC) { secondC = c; }
    }
    if (bestId < 0 || bestId == w) return text;
    if (bestC < MIN_COUNT) return text;
    if (bestC < RATIO * cOrig) return text;
    if (bestC < RATIO * secondC) return text;

    String out = bigram.word(bestId);
    st.lastWord = out; st.lastWordId = bestId;               // keep the fallback chain coherent
    return text.replaceFirst(Pattern.quote(tok), out);       // preserves trailing whitespace
```

## 4. Evaluation

### 4.1 The harness (Phase 0 — built, and small)

Phase 0 landed alongside this design, so this section describes what exists rather than proposing
it:

- [`tests/dictation/bangla_eval.jsonl`](../tests/dictation/bangla_eval.jsonl) — **65 utterances
  (50 `lang: "bn"`, 15 `lang: "mixed"`), 276 expected words**, schema `{"id","lang","say","notes"}`.
- [`scripts/score_dictation.py`](../scripts/score_dictation.py) — stdlib-only scorer: NFC +
  punctuation-as-separator tokenisation, Levenshtein alignment, and per-substitution classification
  against the 89,556-word lexicon and the English list. Last output line is machine-readable:
  `SCORE overall_wer=0.0830 valid_wrong=9 malformed=3 missing=2`.

Its three classes map exactly onto the plan's: `valid_wrong` **is** class 1 (what this layer
targets), `malformed` is class 2, `missing` + insertions are class 3. The split is the point — it is
the only way to learn the class-1 error rate, which is the input to every benefit estimate here.

Two additions are required before this layer can be gated on it:

1. A `register` field (`"conversational"` | `"formal"`) on each line. §1.3 predicts the layer
   behaves very differently across the two, and the current 65 lines are mostly conversational —
   which is good, but it means they cannot measure the formal-register damage case at all.
2. **Shadow-mode scoring**: a second run where repairs are only *logged*, not applied, so precision
   (`fixed / acted`) can be counted without the user seeing the wrong answers. Add
   `--shadow repairs.jsonl` to the scorer rather than bolting on a separate tool.

**276 words is too few for the gates in §4.2.** At a 10 % error rate the standard error of WER on
276 words is `sqrt(0.1·0.9/276) = 1.8` points — the set cannot resolve a 2-point improvement, let
alone the 0.8-point floor from §4.2.1. Either grow it to ≥ 3,000 words (≈ 250 utterances) or accept
that the eval set only detects gross regressions and use the held-out corpus for everything numeric.
Do not report a precise WER delta from 276 words.

### 4.2 What "it works" means, numerically

| Metric | Definition | First-release gate |
|---|---|---|
| Class-1 repair rate | repaired-and-correct / class-1 errors present | ≥ 30 % |
| Repair precision | repaired-and-correct / all repairs | ≥ 95 % |
| Clean-text false-repair rate | repairs on text the user did *not* intend to change, per 1,000 words | ≤ 2 |
| WER | corpus-level over the eval set | **must not increase** |
| Zero-regression | no eval utterance gets worse | hard requirement, 0 tolerance |

Note on "zero regressions on the valid-word corpus" from the plan: what it must mean is *no
utterance's score gets worse*. A literal "no valid word is ever changed" requirement is impossible —
the layer's whole job is changing valid words. The measurable proxy, over a frozen clean corpus
sample, is the false-repair rate, and every false repair has to be adjudicated by a human because
some of them are legitimate variant normalisations (`বাড়ী → বাড়ি`).

### 4.2.1 Expected benefit, with the assumptions visible

The layer's ceiling is `(class-1 share of errors) × recall`, minus the false-repair penalty.
`SPELLING-PLAN.md` puts dictation at roughly nine words in ten, so 10 % of words are wrong. The
class-1 share of that 10 % is **unknown** — this is the single most important number Phase 0 must
produce.

| Class-1 share of the 10 % | Words wrong today | Net wrong after, recall 25 % (register-limited) | recall 55 % (corpus-simulated, optimistic) |
|---|---|---|---|
| 30 % (3.0 points) | 10.0 / 100 | 9.25 | 8.35 |
| 40 % (4.0 points) | 10.0 / 100 | 9.00 | 7.80 |
| 50 % (5.0 points) | 10.0 / 100 | 8.75 | 7.25 |

So the honest headline is **0.8–2.8 WER points, i.e. an 8–28 % reduction in wrong words** — not a
transformation, and only if precision stays high enough that the false repairs do not eat the gain.
At the §4.2 precision gate (≥ 95 %), a false-repair rate of 2 per 1,000 words costs 0.2 points, so
the net stays positive but the margin is not large.

Two consequences for planning:

- Because the benefit is small in absolute terms, **this layer is only worth shipping if it is
  invisible**. Any stutter, any wrong rewrite the user notices, costs more trust than 2 WER points
  buys. That argues for the off-by-default + shadow-mode rollout in §4.4.
- If Phase 0 finds the class-1 share is under ~20 %, the implementation effort is better spent on
  Phase 1 (personalisation) and Phase 4 (learning from corrections), and Phase 2 should be dropped
  rather than shipped as a token gesture.

### 4.3 Simulation already run (and its limits)

Because no captured ASR transcript set exists yet, the gating rule was tested by
simulating class-1 errors on held-out corpus text: take a sentence, replace a word `w` with the
most frequent *other* member of its L1 skeleton class (i.e. emit the plausible wrong word), then ask
the layer to recover `w`. Ground truth is the untouched corpus sentence. Last 10 % of the corpus is
held out (96,638 sentences, 182,663 in-class positions, 107,179 simulated errors).

*(measured)*

| MIN_COUNT | RATIO | Clean-text changes | Simulated errors fixed | Recall | Precision |
|---|---|---|---|---|---|
| 2 | 2 | 1,767 (0.97 %) | 78,570 | 73.3 % | 100.0 % |
| 3 | 2 | 1,568 (0.86 %) | 70,824 | 66.1 % | 100.0 % |
| 3 | 4 | 1,085 (0.59 %) | 69,571 | 64.9 % | 100.0 % |
| 5 | 4 | 1,028 (0.56 %) | 62,024 | 57.9 % | 100.0 % |
| **5** | **8** | **504 (0.28 %)** | **58,963** | **55.0 %** | **100.0 %** |
| 10 | 4 | 833 (0.46 %) | 52,811 | 49.3 % | 100.0 % |

Read this carefully; it is the strongest evidence in the document and it is not enough on its own:

- The precision column is `fixed / (fixed + newerr)`, i.e. 58,963 / (58,963 + 1) = **99.998 %** at
  MIN_COUNT=5/RATIO=8 (100.0 % is rounding) and 78,570/78,588 = 99.98 % at the loosest setting.
  Precision above 99.9 % on the simulated distribution is a consequence of the positive-evidence
  gate, and it is why the unigram back-off had to go.
- **The 0.28 % "clean-text changes" is an upper bound, not a false-positive rate.** Some are the
  correct normalisation `বাড়ী → বাড়ি`. The 504 flagged items are small enough to adjudicate by hand
  — that adjudication is a required task, not an optional one.
- The simulation's ground truth comes from the same corpora the table was built from, only split by
  sentence. Real dictation is a different distribution (that is §1.3's register problem). Expect
  real-world recall to be **much lower than 55 %** and precision to be the thing that holds.
- 21.5 % of running tokens sit in an ambiguous class, so exposure is high; the gate, not the
  coverage, is what keeps this safe.

Statistical power, so nobody over-reads a small eval set: the current set is 276 words, so one WER
point is 2.8 words and the standard error is ~1.8 points — below the resolution needed to see the
0.8–2.8 point effect from §4.2.1 at all. Use a paired bootstrap over utterances rather than a raw
mean, grow the set to ≥ 3,000 words before claiming any improvement, and measure the false-repair
rate on the 100k-sentence held-out corpus (where sample size is not a problem) rather than on the
eval set.

### 4.4 Evaluation order

1. Record baseline WER with the existing harness against the current release. No context layer yet.
2. Train the table, ship behind its own patch toggle **off by default** in a test build.
3. Score *with* the layer on the same transcripts, twice: repairs applied, and repairs only
   *logged* (shadow mode). Shadow mode is where precision gets measured honestly, because nobody
   sees the wrong answers until they are counted.
4. Only promote to on-by-default when §4.2 gates pass on ≥ 3,000 words and zero utterances regress.

## 5. Risks

**R1 (biggest) — register mismatch: the shipped table is news/encyclopaedia, the failing text is
conversation.** *(measured)* `বাড়ি → যাব` occurs once in 7.5M news/wiki tokens; `বারি → যাব` never.
So the motivating bug will most likely stay unfixed, while the (real, non-zero) false-repair rate is
paid for text nobody complained about. Bounding it: build the spoken slice from our own dictation
transcripts (§1.3), keep the layer off by default until shadow-mode precision is measured on
conversational transcripts, and treat "did `বারি যাব` get fixed" as the *first* acceptance test rather
than an afterthought. If that test fails after the full formal-corpus build, the honest conclusion is
that bigrams over formal corpora cannot fix class 1 and Phase 2 should be re-scoped (small on-device
learning from corrections, i.e. Phase 4, as the primary mechanism).

**R2 — silent corruption of correct text.** A wrong rewrite is worse than a leftover error: the user
does not notice it until a reader does. Bounded by the ratio gate (no unigram back-off), the
positive-count requirement, one-repair-per-fragment, and shadow-mode measurement before enabling.
Residual risk is concentrated in ambiguous classes where both words are genuinely common in the same
context — those should mostly fail the `RATIO * second_candidate` test, but this is the number to
watch in §4.2.

**R3 — flat conditional distributions / free word order.** *(measured)* argmax agreement with the
word actually written is only 13.8 %. Any future "improvement" that promotes the top successor, or adds a
trigram, must re-measure this; it is the reason the layer is a veto.

**R4 — the "both unseen" case is the majority.** With 2.23M distinct bigrams over 7.5M tokens, most
pairs are unseen, and the model can only fire where it happens to have evidence. This caps recall
(it is why the simulation's 55 % is an *upper* bound, not a target) and means more corpus is the
main lever — at the cost of size (§2.3).

**R5 — proper nouns, place names, brand spellings.** `জর্জ`, `ফ্লয়েড`, `ওয়াশিংটন` all live in skeleton
classes. Person names are frequent but not in our lexicon and not in the table's vocabulary; the
valid-lexicon + vocabulary membership filters drop them, and the personal dictionary blocks the rest.
Residual: a name that is *also* a common word (`রবি`, `সোম`) can be rewritten. Bounded by the
`RATIO` gate; worth an explicit test list.

**R6 — dex size and cold load.** ≈0.87 MB in the dex and 42–158 ms of parse work (VM measurement;
expect 3–5× on the phone). If preload cannot finish inside the existing 150 ms budget, the first
dictation of every session goes unrepaired — acceptable, and preferred to a stutter on commit.

**R7 — memory.** ~6.9 MB of `String[]`+`int[]` measured; Gboard's process is already heavy. Mitigation
in §2.4 (byte[] vocabulary). Measure with the on-device heap profiler, not by estimate.

**R8 — licence/attribution drift.** CC BY requires the attribution line in §1.2 to ship with the
model, and the corpora are a moving target (dated filenames, some 404 today). Bounding: pin the exact
URLs and `Content-Length`s in `THIRD-PARTY-NOTICES.md` and in the build script's expectations; a
rebuild against a different file must fail loudly, not silently change the model.

**R9 — privacy.** Phase 2 must not read or transmit user text. The table is static; the personal
dictionary is only *read* to block repairs. Any temptation to "improve the model from real dictations"
belongs to Phase 4 and stays on-device.

## 6. Implementation plan

1. Lexicon fix: add `জোরে` and the missing `-ে` adverbials (§3.2). Separate PR, with a test.
2. `scripts/build_bangla_bigram.py` — corpora → pruned model → generated
   `GboardRamblerBigramData.java` (gzip+base64 chunks). Stdlib only. Fails loudly if a corpus
   `Content-Length` changes (§R8).
3. `GboardRamblerBigram.java` — parse, `id()`, `count()`, `sameSkeleton1()`, `word()`; async preload
   wired into `syncActiveGboardKeyboard`.
4. `GboardRamblerContextRepair.java` — state machine, gates, `repair()`.
5. `RamblerTextPipeline` hook + a `Context repair` setting, default **off**, with shadow mode.
6. Python unit tests for the builder (deterministic bytes, CRC, pruning) and Java tests for the ten
   fail-closed rules in §3.4.

## 7. Open questions (must be answered before code, not after)

1. What share of today's dictation errors is `valid_wrong` (class 1)? The harness in §4.1 already
   reports it, but 276 words cannot pin it down. **Everything about expected benefit depends on it**
   — the layer's ceiling is `class-1 error rate × ~55 % recall`.
2. On-device cold load: does preload fit in 150 ms on SM-G975F? Measure before promising.
3. Does the maintainer's own dictation corpus exist in usable volume (> 5,000 sentences) and may it
   ship? It is the only plausible conversational slice in §1.3.
4. Is the personal dictionary readable from the patch at commit time without a permission round-trip?
   If not, rules 5/6 in §3.4 degrade to "cannot guarantee" and the layer should stay off by default.

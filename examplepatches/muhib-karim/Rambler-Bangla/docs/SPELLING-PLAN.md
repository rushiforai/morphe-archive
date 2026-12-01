# Bangla dictation accuracy — plan

Goal: make Rambler Bangla's dictation promise real — *speak Bangla, get correct Bangla*, and mix
English without the English being transliterated. Accuracy today is roughly nine in ten words, with
the misses being **valid Bengali words that aren't the intended ones** plus occasional malformed
spellings. This plan attacks that as a system, not word by word.

## What is actually going wrong

Three distinct error classes, each needing a different fix. Conflating them is why earlier attempts
felt like whack-a-mole.

| # | Class | Example seen | Fixable by |
|---|---|---|---|
| 1 | Valid word, wrong word | `বারি যাব` for `বাড়ি যাব`; `জর্জ জর্জ` for `জোরে জোরে` | **context model** (only) |
| 2 | Malformed spelling | `মিশাইতে` for `মিশাতে`, missing hasanta/`ো` | **edit distance + rules** (partly done) |
| 3 | Misheard / dropped audio | quiet speech truncated, words swapped | **recogniser + personalization** (partly) |

A spell checker fixes class 2 only. Class 1 needs context. Class 3 needs the recogniser itself.

## The big lever: Rambler personalization is real and is currently off

Gboard ships an on-device **personalized neural rescoring model for ASR**, found in the 18.5.4
binary:

```
enable_personalized_neural_rescoring_model
enable_personalized_neural_rescoring_model_loader
PERSONALIZED_NEURAL_RESCORING_MODEL
TRAINING_JOB_IGNORE_LEGACY_PERSONALIZATION_JOB
getAsrPersonalizationMetricsFile / printAsrPersonalizationMetrics
DELIGHT_FLUSH_PERSONALIZED_DATA
```

This is precisely "it gets better the more you use it": a model that rescores recognition output
against *your* usage. It is gated by experiment flags, and our patch family already force-enables
flags (`Advanced Voice Typing`, `S3 airplane` etc.). Forcing these on is cheap, reversible and the
highest-leverage item in this plan.

Related, already partly shipped:
- `Rambler Personal Dictionary` (MUSE_STATS / UserFeatureCache) — our bridge to Gboard's personal
  word store, which the recogniser consults.
- Gboard's own "learn from corrections" typing personalization.
- Voice donation is **opt-in and server-side** — it improves Google's shared model, not your device.
  Must not be presented as personalization.

## Phases

### Phase 0 — Measure before changing anything
No more judging by feel. Build a fixed evaluation set:
- 40–60 Bengali sentences, and 15 mixed Bangla-English, recorded as *text intent*.
- Dictate each on the device, capture output, score word error rate + spelling-correct rate.
- Store as `tests/dictation/bangla_eval.jsonl` with expected text.
- A script scores a pasted transcript batch and prints per-class error counts.

Exit: a number for today's accuracy, reproducible release to release.

### Phase 1 — Turn on personalization (cheapest, biggest)
- Force `enable_personalized_neural_rescoring_model_loader` (and the sibling flag) via the existing
  flag-family patch mechanism; expose it as its own patch so it can be turned off.
- Verify on device that the personalized model file is created/loaded (`printAsrPersonalizationMetrics`
  log) and that correction history accumulates.
- Ship behind a setting: `Use my corrections to improve Bangla dictation` (on by default).

Exit: personalization demonstrably active; Phase 0 score re-measured.

### Phase 2 — Context repair layer (fixes class 1)
- Corpus: Leipzig Bengali (`bn_news`, `bn_wikipedia`) intersected with our existing 25k frequency
  list.
- Build pruned bigram counts; ship as a compact binary (~2–4 MB).
- At commit: for a word that is valid but has a higher-probability neighbour given the previous
  word, offer/replace. Ambiguity threshold tuned on the Phase 0 set.
- Must be silent and offline; fail closed to the original text.

Exit: `বারি যাব → বাড়ি যাব` class repaired generally, not by listing phrases.

### Phase 3 — Edit-distance layer (fixes class 2 remainder)
- SymSpell-style lookup (MIT) over the 89k lexicon with frequency ranking, edit distance ≤ 1 for
  words ≥ 5 chars, ≤ 2 for longer.
- Runs only on words failing the lexicon, so it can never damage valid text.

Exit: malformed-word rate down; no false positives on the eval set.

### Phase 4 — Learn from corrections locally
- When the user fixes a word, add the pair to the on-device personal store (MUSE_STATS bridge
  already exists), so the same correction recurs less.
- Strictly on-device, viewable and clearable in Settings, excluded for password/incognito fields.

Exit: second-dictation-of-the-same-correction rate drops.

### Phase 5 — Instruction tuning for spelling standard
- Strengthen the injected Rambler instruction: Bangla Academy orthography, Bangladesh usage,
  informal spoken register, and "prefer the common spelling in context".
- A/B against Phase 0 set; keep only if it measurably helps.

### Phase 6 — Release discipline
- Per-release gate: Phase 0 score must not regress; new rules need tests; JADX clean; signed APK +
  `.mpp` both published; in-app updater digest verified.
- Device matrix: SM-S918B (Android 15) and SM-G975F (Android 12).

## Non-goals / honest limits
- Rewriting how Gboard produces candidate lists is out of scope (proven unreachable in 18.5.4).
- Cloud recognition accuracy on quiet or fast speech cannot be fixed by patches; only rescoring,
  personalization and post-repair help.
- Neural on-device correctors (BanglaT5-class) are 50–150 MB quantised; deferred unless Phase 2
  proves insufficient.

## Immediate next actions
1. Merge the two interim pattern repairs (`বারি`+movement verb, repeated `জর্জ`) as a stopgap.
2. Build the Phase 0 harness and get a baseline number.
3. Attempt Phase 1 flag enablement — smallest change, largest expected gain.

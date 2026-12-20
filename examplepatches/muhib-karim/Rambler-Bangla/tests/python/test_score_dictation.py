"""Unit tests for the Phase 0 dictation scorer (scripts/score_dictation.py)."""
import hashlib, json, re, tempfile, unittest
from pathlib import Path
from unittest import mock
import _test_support as ts

SCRIPT, CORPUS, ALLOWLIST = ts.ROOT / "scripts/score_dictation.py", ts.ROOT / "tests/dictation/bangla_eval.jsonl", ts.ROOT / "tests/dictation/lexicon_allowlist.tsv"
ZWJ, ZWNJ = "\u200d", "\u200c"
HYPHEN_CHARS = ("\u002d", "\u2010", "\u2011", "\u2012", "\u2013", "\u2014", "\u2212")
ORIGINAL_IDS = tuple([f"bn-{n:02d}" for n in range(1, 51)] + [f"mx-{n:02d}" for n in range(1, 16)])
ORIGINAL_SHA256 = "eb5f1a9c727a07f93bb85c379219706e0f58b2c854f6c2123e5ea367d19f7515"
scorer = ts.load_module("score_dictation", "scripts/score_dictation.py")
BN = {"আজ", "কাজ", "অনেক", "বাড়ি", "বারি", "যাব", "ভালো", "অফিস", "কাল", "আমার", "এ", "আছে", "এক", "দুই", "তিন", "খেয়েছ"}
EN = {"office", "meeting", "coffee"}


def score(say, heard, bangla=BN, english=EN, lang="bn"):
    return scorer.score_utterance({"id": "t", "lang": lang, "say": say}, heard, bangla, english)


class ScorerTests(unittest.TestCase):
    def test_exact_match_is_zero_error(self):
        r = score("আজ অনেক গরম লাগছে।", "আজ অনেক গরম লাগছে।")
        self.assertEqual((r.subs, r.deletions, r.insertions, r.valid_wrong + r.malformed + r.unverified, r.wer), (0, 0, 0, 0, 0.0))
    def test_one_substitution_of_a_real_word(self):
        r = score("বাড়ি যাব", "বারি যাব"); self.assertEqual((r.subs, r.valid_wrong, r.malformed, r.wer, r.examples), (1, 1, 0, 0.5, ["বাড়ি -> বারি"]))
    def test_one_deletion_is_a_missing_word(self):
        r = score("আজ কাজ অনেক", "আজ কাজ"); self.assertEqual((r.deletions, r.subs + r.insertions, r.wer, r.examples), (1, 0, 1 / 3, ["missing অনেক"]))
    def test_insertion_is_counted_and_classified(self):
        r = score("আজ কাজ", "আজ কাজ অনেক"); self.assertEqual((r.insertions, r.valid_wrong, r.wer), (1, 1, 0.5))
    def test_out_of_vocabulary_word_is_malformed(self):
        r = score("ভালো", "ভ্যালক"); self.assertEqual((r.subs, r.malformed, r.valid_wrong, r.unverified), (1, 1, 0, 0))
    def test_unknown_token_is_unverified_when_no_vocabulary(self):
        r = score("আমার office", "আমার offic", english=None); self.assertEqual((r.subs, r.malformed, r.unverified), (1, 0, 1))
    def test_mixed_script_utterance_is_tolerated(self):
        say = "কাল আমার office এ meeting আছে।"; r = score(say, say, lang="mixed"); self.assertEqual((r.wer, r.errors), (0.0, 0))
        tr = score(say, "কাল আমার অফিস এ meeting আছে।", lang="mixed"); self.assertEqual((tr.subs, tr.valid_wrong, tr.malformed), (1, 1, 0))
    def test_normalization_ignores_punctuation_spacing_and_latin_case(self):
        self.assertEqual((score("আজ কাজ।", "  আজ   কাজ  ").wer, score("আমার office", "আমার Office", lang="mixed").wer, score("আজ কাজ?", "আজ কাজ!").wer), (0.0, 0.0, 0.0))
    def test_alignment_prefers_one_deletion_over_two_substitutions(self):
        r = score("এক দুই তিন", "এক তিন"); self.assertEqual((r.subs, r.deletions, r.errors), (0, 1, 1))
    def test_word_error_rate_uses_expected_token_count(self):
        r = score("আজ কাজ অনেক", "আজ কাজ কত"); self.assertEqual((r.n_expected, r.errors), (3, 1)); self.assertAlmostEqual(r.wer, 1 / 3)
    def test_raw_exact_metrics_expose_normalizer_defects_when_norm_wer_is_zero(self):
        exact = score("আজ কাজ অনেক।", "আজ কাজ অনেক।")
        self.assertEqual((exact.raw_wer, exact.raw_cer, exact.norm_wer, exact.norm_cer), (0.0, 0.0, 0.0, 0.0))
        for ref, pred in (("বা\u09a1\u09bcি যাব", "বা\u09dcি যাব"), ("কালকে দেখা হবে", "কাল-কে দেখা হবে"), ("আজ কাজ।", "আজ কাজ"), ("আমার office", "আমার Office")):
            r = score(ref, pred, lang="mixed"); self.assertEqual((r.norm_wer, r.norm_cer), (0.0, 0.0), (ref, pred))
            self.assertGreater(r.raw_cer, 0.0); self.assertGreater(r.raw_wer, 0.0)


class TokenizationTests(unittest.TestCase):
    def test_zero_width_joiners_stay_inside_a_bengali_word(self):
        for ch in (ZWJ, ZWNJ): self.assertEqual(scorer.tokenize(w := f"আমি{ch}এসেছি"), [w])
    def test_joiner_inside_a_word_is_significant_but_not_a_separator(self):
        say = f"আমি{ZWJ}এসেছি"; self.assertEqual(score(say, say).errors, 0)
        d = score(say, "আমিএসেছি"); self.assertEqual((d.subs, d.deletions, d.insertions), (1, 0, 0))
        sp = score(say, "আমি এসেছি"); self.assertEqual((sp.subs, sp.insertions), (1, 1))
    def test_hyphenated_bengali_case_suffix_is_joined(self):
        self.assertEqual(scorer.tokenize("কাল-কে"), scorer.tokenize("কালকে"))
        self.assertEqual(scorer.tokenize("কাল-কে দেখা"), ["কালকে", "দেখা"])
        self.assertEqual(score("কাল-কে দেখা করতে হবে", "কালকে দেখা করতে হবে").errors, 0)
    def test_unicode_dash_forms_join_like_a_hyphen(self):
        for dash in HYPHEN_CHARS: self.assertEqual(scorer.tokenize(f"কাল{dash}কে"), ["কালকে"], dash)
    def test_non_suffix_hyphen_still_separates_words(self):
        self.assertEqual((scorer.tokenize("একটা-দুইটা"), scorer.tokenize("ক-abc")), (["একটা", "দুইটা"], ["ক", "abc"]))
    def test_punctuation_separates_and_never_merges_words(self):
        self.assertEqual((scorer.tokenize("কাজ।খানেক"), scorer.tokenize("আজ, কাজ;")), (["কাজ", "খানেক"], ["আজ", "কাজ"]))
    def test_ascii_casefolds_and_bengali_stays_exact(self):
        self.assertEqual((scorer.tokenize("Office OFFICE"), scorer.tokenize("বাড়ি")), (["office", "office"], ["বাড়ি"]))
        self.assertNotEqual(scorer.tokenize("বাড়ি"), scorer.tokenize("বারি"))


class CorpusTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.lines = [l for l in CORPUS.read_text(encoding="utf-8").splitlines() if l.strip()]
        cls.items = [json.loads(l) for l in cls.lines]

    def test_original_sixty_five_utterances_are_untouched(self):
        orig = self.lines[:65]
        self.assertEqual(tuple(json.loads(l)["id"] for l in orig), ORIGINAL_IDS)
        self.assertEqual(hashlib.sha256(("\n".join(orig) + "\n").encode("utf-8")).hexdigest(), ORIGINAL_SHA256)

    def test_corpus_reaches_the_measurement_word_budget(self):
        self.assertGreaterEqual(sum(len(i["say"].split()) for i in self.items), 3000)
        self.assertGreaterEqual(len(self.items), 200)
        self.assertGreaterEqual(sum(i["lang"] == "mixed" for i in self.items), 60)
        self.assertGreaterEqual(sum(i["lang"] == "bn" for i in self.items), 140)

    def test_everyday_topics_and_the_jore_adverb_are_covered(self):
        notes = {i["notes"].split(";")[0].strip() for i in self.items}
        for topic in ("household", "family", "travel", "market", "work", "phone"): self.assertIn(topic, notes)
        self.assertGreaterEqual(sum(i["say"].count("জোরে") for i in self.items), 2)

    def test_corpus_vocabulary_is_real_bengali(self):
        lexicon = ts.load_bangla_lexicon()
        if lexicon is None: self.skipTest("generated Bangla lexicon missing")
        allow = {p[0]: (p[1], p[2].split(",")) for line in ALLOWLIST.read_text(encoding="utf-8").splitlines()
                 if line.strip() and not line.startswith("#") for p in (line.split("\t"),)}
        counts = {}
        for item in self.items:
            for token in scorer.tokenize(item["say"]):
                if scorer.BENGALI.search(token): counts[token] = counts.get(token, 0) + 1
        self.assertTrue(counts)
        self.assertEqual(sorted(t for t in counts if t not in lexicon and t not in allow), [])
        ids = {i["id"] for i in self.items}
        self.assertEqual((sorted(set(allow) - set(counts)), sorted(set(allow) & lexicon)), ([], []))
        for token, (stem, tids) in allow.items():
            self.assertTrue(set(tids) <= ids, token); self.assertTrue(stem == "-" or stem in lexicon, (token, stem))
        self.assertLess(sum(n for t, n in counts.items() if t not in lexicon) / sum(counts.values()), 0.07)

    def test_every_line_is_complete_and_unique(self):
        ids = [i["id"] for i in self.items]
        self.assertEqual(len(ids), len(set(ids)))
        for i in self.items:
            self.assertEqual(set(i) - {"id", "lang", "say", "notes"}, set())
            self.assertIn(i["lang"], ("bn", "mixed")); self.assertTrue(i["say"].strip(), i["id"]); self.assertEqual(i["say"], i["say"].strip(), i["id"])

    def test_bengali_lines_stay_bengali_and_mixed_lines_mix(self):
        latin = re.compile(r"[A-Za-z]")
        for i in self.items: self.assertEqual(bool(latin.search(i["say"])), i["lang"] != "bn", i["id"])


class CliTests(unittest.TestCase):
    def _write_corpus(self, tmp, says):
        p = Path(tmp) / "corpus.jsonl"
        p.write_text("\n".join(json.dumps({"id": f"c{i}", "lang": "bn", "say": s}, ensure_ascii=False) for i, s in enumerate(says)) + "\n", encoding="utf-8")
        return p

    def _run_inproc_cli(self, *args, stdin=None):
        bn, en = ts.load_bangla_lexicon(), ts.load_english_lexicon()
        with mock.patch.multiple(scorer, load_bangla_lexicon=lambda: bn, load_english_lexicon=lambda: en):
            return ts.run_inproc(scorer.main, list(args), stdin=stdin)

    def test_exact_transcript_scores_zero_and_prints_score_line(self):
        with tempfile.TemporaryDirectory() as tmp:
            corpus, heard = self._write_corpus(tmp, ["আজ কাজ অনেক", "বাড়ি যাব"]), Path(tmp) / "heard.txt"
            heard.write_text("আজ কাজ অনেক\nবাড়ি যাব\n", encoding="utf-8")
            rc, out, err = self._run_inproc_cli("--corpus", str(corpus), str(heard))
        self.assertEqual(rc, 0, err)
        lines = out.strip().splitlines()
        self.assertRegex(lines[-2], r"^METRICS raw_wer=\d\.\d{4} raw_cer=\d\.\d{4} norm_wer=\d\.\d{4} norm_cer=\d\.\d{4}$")
        self.assertEqual(lines[-1], "SCORE overall_wer=0.0000 valid_wrong=0 malformed=0 missing=0")

    def test_piped_transcript_is_scored_and_errors_classified(self):
        with tempfile.TemporaryDirectory() as tmp:
            rc, out, err = self._run_inproc_cli("--corpus", str(self._write_corpus(tmp, ["বাড়ি যাব", "আজ কাজ"])), stdin="বারি যাব\nআজ\n")
        self.assertEqual(rc, 0, err)
        sl = out.strip().splitlines()[-1]
        self.assertRegex(sl, r"^SCORE overall_wer=\d\.\d{4} valid_wrong=\d+ malformed=\d+ missing=\d+$")
        for needle in ("overall_wer=0.5000", "valid_wrong=1", "missing=1"): self.assertIn(needle, sl)

    def test_line_count_mismatch_fails_closed(self):
        with tempfile.TemporaryDirectory() as tmp:
            rc, _, err = self._run_inproc_cli("--corpus", str(self._write_corpus(tmp, ["আজ কাজ", "বাড়ি যাব"])), stdin="আজ কাজ\n")
        self.assertEqual(rc, 2); self.assertIn("corpus has 2 utterances", err)

    def test_no_lexicon_still_reports_wer(self):
        with tempfile.TemporaryDirectory() as tmp:
            done = ts.run_subproc(SCRIPT, "--no-lexicon", "--corpus", str(self._write_corpus(tmp, ["বাড়ি যাব"])), stdin="বারি যাব\n")
        self.assertEqual(done.returncode, 0, done.stderr); self.assertIn("overall_wer=0.5000", done.stdout); self.assertIn("valid_wrong=0", done.stdout)


class ShippedLexiconTests(unittest.TestCase):
    @unittest.skipUnless(scorer.BANGLA_LEXICON_JAVA.exists(), "generated Bangla lexicon missing")
    def test_bangla_lexicon_decodes(self):
        lex = ts.load_bangla_lexicon(); self.assertGreater(len(lex), 50000)
        for word in ("বাড়ি", "অফিস", "খেয়েছ"): self.assertIn(word, lex)

    @unittest.skipUnless(scorer.BANGLA_LEXICON_JAVA.exists(), "generated Bangla lexicon missing")
    def test_decoded_word_count_matches_the_generated_header(self):
        declared = int(re.search(r"VALID_COUNT = (\d+);", scorer.BANGLA_LEXICON_JAVA.read_text(encoding="utf-8")).group(1))
        self.assertEqual(len(ts.load_bangla_lexicon()), declared)

    @unittest.skipUnless(scorer.BANGLA_LEXICON_JAVA.exists(), "generated Bangla lexicon missing")
    def test_jore_adverb_is_valid_while_the_name_is_too(self):
        lex = ts.load_bangla_lexicon()
        for word in ("জোরে", "জোর", "জর্জ"): self.assertIn(word, lex)

    @unittest.skipUnless(scorer.ENGLISH_WORDS_JAVA.exists(), "English word list missing")
    def test_english_lexicon_supports_code_mixing(self):
        en = ts.load_english_lexicon(); self.assertIsNotNone(en); self.assertGreaterEqual(len(en), 20000)
        self.assertIn("office", en); self.assertIn("meeting", en)


if __name__ == "__main__":
    unittest.main()

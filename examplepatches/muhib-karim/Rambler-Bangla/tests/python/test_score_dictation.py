"""Unit tests for the Phase 0 dictation scorer (scripts/score_dictation.py)."""
import hashlib
import importlib.util
import json
import re
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SCRIPT = ROOT / 'scripts/score_dictation.py'
CORPUS = ROOT / 'tests/dictation/bangla_eval.jsonl'
ALLOWLIST = ROOT / 'tests/dictation/lexicon_allowlist.tsv'

ZWJ = '\u200d'
ZWNJ = '\u200c'
# Every dash the runtime normalizer treats as a hyphen (GboardRamblerBanglaNormalizer.
# isHyphenOrDash): ASCII hyphen, U+2010..U+2014 and the minus sign.
HYPHEN_CHARS = ('\u002d', '\u2010', '\u2011', '\u2012', '\u2013', '\u2014', '\u2212')

# The 65 utterances the corpus shipped with, byte for byte. They are the anchor of the
# historical Phase 0 numbers, so they may never be edited, only appended to.
ORIGINAL_IDS = tuple(['bn-%02d' % n for n in range(1, 51)] +
                     ['mx-%02d' % n for n in range(1, 16)])
ORIGINAL_SHA256 = 'eb5f1a9c727a07f93bb85c379219706e0f58b2c854f6c2123e5ea367d19f7515'

SPEC = importlib.util.spec_from_file_location('score_dictation', SCRIPT)
scorer = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(scorer)

# Small deliberate vocabularies: a lexical decision must never depend on the shipped
# lexicon, otherwise a lexicon regeneration would silently change classification tests.
BN = {'আজ', 'কাজ', 'অনেক', 'বাড়ি', 'বারি', 'যাব', 'ভালো', 'অফিস', 'কাল', 'আমার',
      'এ', 'আছে', 'এক', 'দুই', 'তিন', 'খেয়েছ'}
EN = {'office', 'meeting', 'coffee'}


def score(say, heard, bangla=BN, english=EN, lang='bn'):
    return scorer.score_utterance({'id': 't', 'lang': lang, 'say': say}, heard, bangla, english)


class ScorerTests(unittest.TestCase):
    def test_exact_match_is_zero_error(self):
        result = score('আজ অনেক গরম লাগছে।', 'আজ অনেক গরম লাগছে।')
        self.assertEqual((result.subs, result.deletions, result.insertions), (0, 0, 0))
        self.assertEqual(result.valid_wrong + result.malformed + result.unverified, 0)
        self.assertEqual(result.wer, 0.0)

    def test_one_substitution_of_a_real_word(self):
        result = score('বাড়ি যাব', 'বারি যাব')
        self.assertEqual(result.subs, 1)
        self.assertEqual(result.valid_wrong, 1)
        self.assertEqual(result.malformed, 0)
        self.assertEqual(result.wer, 0.5)
        self.assertEqual(result.examples, ['বাড়ি -> বারি'])

    def test_one_deletion_is_a_missing_word(self):
        result = score('আজ কাজ অনেক', 'আজ কাজ')
        self.assertEqual(result.deletions, 1)
        self.assertEqual(result.subs + result.insertions, 0)
        self.assertEqual(result.wer, 1 / 3)
        self.assertEqual(result.examples, ['missing অনেক'])

    def test_insertion_is_counted_and_classified(self):
        result = score('আজ কাজ', 'আজ কাজ অনেক')
        self.assertEqual(result.insertions, 1)
        self.assertEqual(result.valid_wrong, 1)
        self.assertEqual(result.wer, 0.5)

    def test_out_of_vocabulary_word_is_malformed(self):
        result = score('ভালো', 'ভ্যালক')
        self.assertEqual(result.subs, 1)
        self.assertEqual(result.malformed, 1)
        self.assertEqual(result.valid_wrong, 0)
        self.assertEqual(result.unverified, 0)

    def test_unknown_token_is_unverified_when_no_vocabulary(self):
        result = score('আমার office', 'আমার offic', english=None)
        self.assertEqual(result.subs, 1)
        self.assertEqual(result.malformed, 0)
        self.assertEqual(result.unverified, 1)

    def test_mixed_script_utterance_is_tolerated(self):
        say = 'কাল আমার office এ meeting আছে।'
        result = score(say, say, lang='mixed')
        self.assertEqual(result.wer, 0.0)
        self.assertEqual(result.errors, 0)
        # English kept in Latin script is exact; Bengali transliteration of it is a real
        # error, and it is a substitution, not a malformed word.
        transliterated = score(say, 'কাল আমার অফিস এ meeting আছে।', lang='mixed')
        self.assertEqual(transliterated.subs, 1)
        self.assertEqual(transliterated.valid_wrong, 1)
        self.assertEqual(transliterated.malformed, 0)

    def test_normalization_ignores_punctuation_spacing_and_latin_case(self):
        self.assertEqual(score('আজ কাজ।', '  আজ   কাজ  ').wer, 0.0)
        self.assertEqual(score('আমার office', 'আমার Office', lang='mixed').wer, 0.0)
        self.assertEqual(score('আজ কাজ?', 'আজ কাজ!').wer, 0.0)

    def test_alignment_prefers_one_deletion_over_two_substitutions(self):
        result = score('এক দুই তিন', 'এক তিন')
        self.assertEqual(result.subs, 0)
        self.assertEqual(result.deletions, 1)
        self.assertEqual(result.errors, 1)

    def test_word_error_rate_uses_expected_token_count(self):
        result = score('আজ কাজ অনেক', 'আজ কাজ কত')
        self.assertEqual(result.n_expected, 3)
        self.assertEqual(result.errors, 1)
        self.assertAlmostEqual(result.wer, 1 / 3)

    def test_raw_exact_metrics_expose_normalizer_defects_when_norm_wer_is_zero(self):
        # Exact match gives 0.0 for all four metrics
        exact = score('আজ কাজ অনেক।', 'আজ কাজ অনেক।')
        self.assertEqual(exact.raw_wer, 0.0)
        self.assertEqual(exact.raw_cer, 0.0)
        self.assertEqual(exact.norm_wer, 0.0)
        self.assertEqual(exact.norm_cer, 0.0)

        # NFD drift, dropped danda, unjoined suffix, or English case mismatch:
        # normalized WER/CER are 0.0, but raw exact WER/CER are strictly > 0.0!
        for canonical_ref, unnormalized_pred in (
            ('বা\u09a1\u09bcি যাব', 'বা\u09dcি যাব'),
            ('কালকে দেখা হবে', 'কাল-কে দেখা হবে'),
            ('আজ কাজ।', 'আজ কাজ'),
            ('আমার office', 'আমার Office'),
        ):
            r = score(canonical_ref, unnormalized_pred, lang='mixed')
            self.assertEqual(r.norm_wer, 0.0, (canonical_ref, unnormalized_pred))
            self.assertEqual(r.norm_cer, 0.0, (canonical_ref, unnormalized_pred))
            self.assertGreater(r.raw_cer, 0.0, (canonical_ref, unnormalized_pred))
            self.assertGreater(r.raw_wer, 0.0, (canonical_ref, unnormalized_pred))


class TokenizationTests(unittest.TestCase):
    """The scorer must split text the way the on-device normalizer does.

    Runtime reference: GboardRamblerBanglaNormalizer.isBengaliWordChar() keeps ZWNJ/ZWJ
    inside a Bengali word, and its token loop joins a hyphenated case suffix
    (``কাল-কে`` -> ``কালকে``). Any mismatch silently moves the WER.
    """

    def test_zero_width_joiners_stay_inside_a_bengali_word(self):
        # U+200D (ZWJ) and U+200C (ZWNJ) are word-internal for the runtime, so they are
        # part of the token and never bridge two tokens together.
        word = 'আমি' + ZWJ + 'এসেছি'
        self.assertEqual(scorer.tokenize(word), [word])
        other = 'সে' + ZWNJ + 'টা'
        self.assertEqual(scorer.tokenize(other), [other])

    def test_joiner_inside_a_word_is_significant_but_not_a_separator(self):
        say = 'আমি' + ZWJ + 'এসেছি'
        self.assertEqual(score(say, say).errors, 0)
        # Dropping the joiner is an error, never a silent match.
        dropped = score(say, 'আমিএসেছি')
        self.assertEqual((dropped.subs, dropped.deletions, dropped.insertions), (1, 0, 0))
        # A joiner replaced by a space splits the word into two tokens.
        split = score(say, 'আমি এসেছি')
        self.assertEqual((split.subs, split.insertions), (1, 1))

    def test_hyphenated_bengali_case_suffix_is_joined(self):
        self.assertEqual(scorer.tokenize('কাল-কে'), scorer.tokenize('কালকে'))
        self.assertEqual(scorer.tokenize('কাল-কে দেখা'), ['কালকে', 'দেখা'])
        self.assertEqual(score('কাল-কে দেখা করতে হবে', 'কালকে দেখা করতে হবে').errors, 0)

    def test_unicode_dash_forms_join_like_a_hyphen(self):
        for dash in HYPHEN_CHARS:
            self.assertEqual(scorer.tokenize('কাল%sকে' % dash), ['কালকে'], dash)

    def test_non_suffix_hyphen_still_separates_words(self):
        self.assertEqual(scorer.tokenize('একটা-দুইটা'), ['একটা', 'দুইটা'])
        self.assertEqual(scorer.tokenize('ক-abc'), ['ক', 'abc'])

    def test_punctuation_separates_and_never_merges_words(self):
        self.assertEqual(scorer.tokenize('কাজ।খানেক'), ['কাজ', 'খানেক'])
        self.assertEqual(scorer.tokenize('আজ, কাজ;'), ['আজ', 'কাজ'])

    def test_ascii_casefolds_and_bengali_stays_exact(self):
        self.assertEqual(scorer.tokenize('Office OFFICE'), ['office', 'office'])
        self.assertEqual(scorer.tokenize('বাড়ি'), ['বাড়ি'])
        self.assertNotEqual(scorer.tokenize('বাড়ি'), scorer.tokenize('বারি'))


class CorpusTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.lines = [line for line in CORPUS.read_text(encoding='utf-8').splitlines()
                     if line.strip()]
        cls.items = [json.loads(line) for line in cls.lines]

    def test_original_sixty_five_utterances_are_untouched(self):
        original = self.lines[:65]
        self.assertEqual(tuple(json.loads(line)['id'] for line in original), ORIGINAL_IDS)
        digest = hashlib.sha256(('\n'.join(original) + '\n').encode('utf-8')).hexdigest()
        self.assertEqual(digest, ORIGINAL_SHA256)

    def test_corpus_reaches_the_measurement_word_budget(self):
        # 276 words put the WER standard error at ~1.8 points, larger than the effect
        # being measured; 3,000 words brings it to ~0.5 points.
        words = sum(len(item['say'].split()) for item in self.items)
        self.assertGreaterEqual(words, 3000)
        self.assertGreaterEqual(len(self.items), 200)
        self.assertGreaterEqual(sum(item['lang'] == 'mixed' for item in self.items), 60)
        self.assertGreaterEqual(sum(item['lang'] == 'bn' for item in self.items), 140)

    def test_everyday_topics_and_the_jore_adverb_are_covered(self):
        notes = {item['notes'].split(';')[0].strip() for item in self.items}
        for topic in ('household', 'family', 'travel', 'market', 'work', 'phone'):
            self.assertIn(topic, notes)
        self.assertGreaterEqual(sum(item['say'].count('জোরে') for item in self.items), 2)

    def test_corpus_vocabulary_is_real_bengali(self):
        lexicon = scorer.load_bangla_lexicon()
        if lexicon is None:
            self.skipTest('generated Bangla lexicon missing')
        allow = {}
        for line in ALLOWLIST.read_text(encoding='utf-8').splitlines():
            if not line.strip() or line.startswith('#'):
                continue
            token, stem, ids = line.split('\t')
            allow[token] = (stem, ids.split(','))
        counts = {}
        for item in self.items:
            for token in scorer.tokenize(item['say']):
                if scorer.BENGALI.search(token):
                    counts[token] = counts.get(token, 0) + 1
        self.assertTrue(counts)
        # Every Bengali token is either a lexically valid word or an attested word whose
        # absence from the shipped lexicon is recorded in the allowlist file.
        self.assertEqual(sorted(t for t in counts if t not in lexicon and t not in allow), [])
        # The allowlist may only describe this corpus, and may not shadow a valid word:
        # adding a word through scripts/build_bangla_lexicon.py must shrink the file.
        ids = {item['id'] for item in self.items}
        self.assertEqual(sorted(set(allow) - set(counts)), [])
        self.assertEqual(sorted(set(allow) & lexicon), [])
        for token, (stem, token_ids) in allow.items():
            self.assertTrue(set(token_ids) <= ids, token)
            self.assertTrue(stem == '-' or stem in lexicon, (token, stem))
        # Budget: the corpus is ~94% lexically valid today because the shipped lexicon
        # carries roots, not everyday inflections. It must not silently get worse.
        out_of_vocabulary = sum(n for t, n in counts.items() if t not in lexicon)
        self.assertLess(out_of_vocabulary / sum(counts.values()), 0.07)

    def test_every_line_is_complete_and_unique(self):
        ids = [item['id'] for item in self.items]
        self.assertEqual(len(ids), len(set(ids)))
        for item in self.items:
            self.assertEqual(set(item) - {'id', 'lang', 'say', 'notes'}, set())
            self.assertIn(item['lang'], ('bn', 'mixed'))
            self.assertTrue(item['say'].strip(), item['id'])
            self.assertEqual(item['say'], item['say'].strip(), item['id'])

    def test_bengali_lines_stay_bengali_and_mixed_lines_mix(self):
        latin = re.compile(r'[A-Za-z]')
        for item in self.items:
            has_latin = bool(latin.search(item['say']))
            if item['lang'] == 'bn':
                self.assertFalse(has_latin, item['id'])
            else:
                self.assertTrue(has_latin, item['id'])


class CliTests(unittest.TestCase):
    def run_cli(self, *args, stdin=None):
        return subprocess.run([sys.executable, str(SCRIPT), *args], cwd=str(ROOT),
                              capture_output=True, text=True, input=stdin)

    def write_corpus(self, tmp, says):
        corpus = Path(tmp) / 'corpus.jsonl'
        corpus.write_text('\n'.join(
            json.dumps({'id': 'c%d' % i, 'lang': 'bn', 'say': say}, ensure_ascii=False)
            for i, say in enumerate(says)) + '\n', encoding='utf-8')
        return corpus

    def test_exact_transcript_scores_zero_and_prints_score_line(self):
        with tempfile.TemporaryDirectory() as tmp:
            corpus = self.write_corpus(tmp, ['আজ কাজ অনেক', 'বাড়ি যাব'])
            transcript = Path(tmp) / 'heard.txt'
            transcript.write_text('আজ কাজ অনেক\nবাড়ি যাব\n', encoding='utf-8')
            done = self.run_cli('--corpus', str(corpus), str(transcript))
        self.assertEqual(done.returncode, 0, done.stderr)
        lines = done.stdout.strip().splitlines()
        self.assertRegex(
            lines[-2],
            r'^METRICS raw_wer=\d\.\d{4} raw_cer=\d\.\d{4} norm_wer=\d\.\d{4} norm_cer=\d\.\d{4}$',
        )
        self.assertEqual(lines[-1],
                         'SCORE overall_wer=0.0000 valid_wrong=0 malformed=0 missing=0')

    def test_piped_transcript_is_scored_and_errors_classified(self):
        with tempfile.TemporaryDirectory() as tmp:
            corpus = self.write_corpus(tmp, ['বাড়ি যাব', 'আজ কাজ'])
            done = self.run_cli('--corpus', str(corpus), stdin='বারি যাব\nআজ\n')
        self.assertEqual(done.returncode, 0, done.stderr)
        score_line = done.stdout.strip().splitlines()[-1]
        self.assertRegex(score_line,
                         r'^SCORE overall_wer=\d\.\d{4} valid_wrong=\d+ malformed=\d+ missing=\d+$')
        # 2 errors (1 substitution + 1 deletion) out of 4 expected tokens
        self.assertIn('overall_wer=0.5000', score_line)
        self.assertIn('valid_wrong=1', score_line)
        self.assertIn('missing=1', score_line)

    def test_line_count_mismatch_fails_closed(self):
        with tempfile.TemporaryDirectory() as tmp:
            corpus = self.write_corpus(tmp, ['আজ কাজ', 'বাড়ি যাব'])
            done = self.run_cli('--corpus', str(corpus), stdin='আজ কাজ\n')
        self.assertEqual(done.returncode, 2)
        self.assertIn('corpus has 2 utterances', done.stderr)

    def test_no_lexicon_still_reports_wer(self):
        with tempfile.TemporaryDirectory() as tmp:
            corpus = self.write_corpus(tmp, ['বাড়ি যাব'])
            done = self.run_cli('--no-lexicon', '--corpus', str(corpus), stdin='বারি যাব\n')
        self.assertEqual(done.returncode, 0, done.stderr)
        self.assertIn('overall_wer=0.5000', done.stdout)
        self.assertIn('valid_wrong=0', done.stdout)


class ShippedLexiconTests(unittest.TestCase):
    @unittest.skipUnless(scorer.BANGLA_LEXICON_JAVA.exists(), 'generated Bangla lexicon missing')
    def test_bangla_lexicon_decodes(self):
        lexicon = scorer.load_bangla_lexicon()
        self.assertGreater(len(lexicon), 50000)
        for word in ('বাড়ি', 'অফিস', 'খেয়েছ'):
            self.assertIn(word, lexicon)

    @unittest.skipUnless(scorer.BANGLA_LEXICON_JAVA.exists(), 'generated Bangla lexicon missing')
    def test_decoded_word_count_matches_the_generated_header(self):
        # A hand-patched base64 blob desynchronises these; only
        # scripts/build_bangla_lexicon.py may change them together.
        text = scorer.BANGLA_LEXICON_JAVA.read_text(encoding='utf-8')
        declared = int(re.search(r'VALID_COUNT = (\d+);', text).group(1))
        self.assertEqual(len(scorer.load_bangla_lexicon()), declared)

    @unittest.skipUnless(scorer.BANGLA_LEXICON_JAVA.exists(), 'generated Bangla lexicon missing')
    def test_jore_adverb_is_valid_while_the_name_is_too(self):
        # জোরে (loudly) used to be missing while জর্জ (George) was present, so the
        # recogniser preferred the name. Both must be valid now.
        lexicon = scorer.load_bangla_lexicon()
        for word in ('জোরে', 'জোর', 'জর্জ'):
            self.assertIn(word, lexicon)

    @unittest.skipUnless(scorer.ENGLISH_WORDS_JAVA.exists(), 'English word list missing')
    def test_english_lexicon_supports_code_mixing(self):
        english = scorer.load_english_lexicon()
        self.assertIsNotNone(english)
        self.assertGreaterEqual(len(english), 20000)
        self.assertIn('office', english)
        self.assertIn('meeting', english)


if __name__ == '__main__':
    unittest.main()

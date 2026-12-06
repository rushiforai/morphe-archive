"""Unit tests for the productive-inflection stage of scripts/build_bangla_lexicon.py.

The lexicon must carry everyday INFLECTED forms (ঘরের, রাস্তায়, ফোনটা, দামও), not
only roots: the repair engine's first question is "is this a valid word?". Those
forms are generated, so the morphophonemics and the safety rules are pinned here.
"""
import importlib.util
import re
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SCRIPT = ROOT / 'scripts' / 'build_bangla_lexicon.py'
JAVA = (ROOT / 'extensions/rambler-enhancements/src/main/java/com/akshaykadam/'
        'pixelboard/extension/rambler/GboardRamblerBanglaLexiconData.java')

SPEC = importlib.util.spec_from_file_location('build_bangla_lexicon', SCRIPT)
generator = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(generator)

VOWEL_SIGNS = set('\u09be\u09bf\u09c0\u09c1\u09c2\u09c3\u09c4\u09c7\u09c8\u09cb\u09cc')
BN_WORD = re.compile(r'^[\u0980-\u09ff\u200c\u200d]+$')


def attested_freq(stem):
    """A spoken-corpus map that proves ``stem`` is nominal (its genitive is attested)."""
    genitive = stem + ('ের' if generator.stem_final_class(stem) == 'cons' else 'র')
    return {genitive: 10}


def inflect(stem):
    return generator.expand_inflections({stem}, attested_freq(stem))


class StemSelectionTests(unittest.TestCase):
    """Only nominally-attested valid stems may be expanded."""

    def test_a_stem_without_nominal_evidence_is_left_alone(self):
        # A verb-final corpus word never matches a nominal-only evidence suffix, so
        # খেয়েছে proves nothing about খেয়েছ and no verb paradigm is invented.
        self.assertEqual(
            generator.expand_inflections({'খেয়েছ'}, {'খেয়েছে': 50}), set())

    def test_a_stem_that_is_not_valid_is_never_expanded(self):
        self.assertEqual(generator.expand_inflections(set(), {'ঘরের': 99}), set())

    def test_only_valid_stems_become_evidence_stems(self):
        stems = generator.inflectable_stems({'ঘর'}, {'ঘরের': 5, 'রাস্তার': 5})
        self.assertEqual(stems, {'ঘর'})

    def test_evidence_stems_are_found_through_every_nominal_suffix(self):
        valid = {'ঘর'}
        for suffix in ('ের', 'টা', 'টি', 'টার', 'টায়', 'কে', 'গুলো', 'রা', 'দের', 'েরও'):
            self.assertEqual(generator.inflectable_stems(valid, {'ঘর' + suffix: 1}),
                             {'ঘর'}, suffix)


class MorphophonemicsTests(unittest.TestCase):
    def test_consonant_final_stem_takes_er_and_plain_cases(self):
        forms = inflect('ঘর')
        for expected in ('ঘরের', 'ঘরে', 'ঘরটা', 'ঘরও', 'ঘরকে', 'ঘরগুলো'):
            self.assertIn(expected, forms)

    def test_aa_final_stem_takes_r_and_locative_y(self):
        forms = inflect('রাস্তা')
        for expected in ('রাস্তার', 'রাস্তায়', 'রাস্তাটা', 'রাস্তাও', 'রাস্তাগুলো'):
            self.assertIn(expected, forms)
        # না vowel-initial genitive on a vowel-final stem, and no stacked vowel signs.
        self.assertNotIn('রাস্তাের', forms)
        self.assertNotIn('রাস্তাে', forms)

    def test_i_final_stem_takes_r_and_locative_te(self):
        forms = inflect('বাড়ি')
        for expected in ('বাড়ির', 'বাড়িতে', 'বাড়িটা', 'বাড়িও', 'বাড়িগুলো'):
            self.assertIn(expected, forms)
        self.assertNotIn('বাড়িএ', forms)

    def test_never_stacks_vowel_signs_or_strands_a_hasanta(self):
        stems = ('ঘর', 'রাস্তা', 'বাড়ি', 'নদী', 'মেয়ে', 'বেরোনো', 'গরু', 'ভাই')
        for stem in stems:
            for form in inflect(stem):
                self.assertTrue(BN_WORD.match(form), form)
                self.assertFalse(form.endswith('\u09cd'), form)
                for i in range(len(form) - 1):
                    stacked = form[i] in VOWEL_SIGNS and form[i + 1] in VOWEL_SIGNS
                    self.assertFalse(stacked, form)

    def test_forms_respect_the_length_cap(self):
        for stem in ('দীর্ঘতমশব্দগুলো', 'রাস্তা'):
            for form in generator.expand_inflections({stem}, {stem + 'টা': 1}):
                self.assertLessEqual(len(form), generator._MAX_INFLECTED_LEN, form)


class AdditivityTests(unittest.TestCase):
    def test_expansion_only_adds_and_never_returns_existing_words(self):
        valid = {'ঘর', 'ঘরের', 'ঘরে', 'রাস্তা'}
        freq = {'ঘরের': 9, 'রাস্তার': 9}
        added = generator.expand_inflections(valid, freq)
        self.assertEqual(added & valid, set())
        self.assertTrue(added)

    def test_expansion_is_deterministic(self):
        valid = {'ঘর', 'রাস্তা', 'বাড়ি', 'নদী'}
        freq = {'ঘরের': 4, 'রাস্তার': 4, 'বাড়ির': 4, 'নদীর': 4}
        self.assertEqual(generator.expand_inflections(valid, freq),
                         generator.expand_inflections(valid, freq))


@unittest.skipUnless(JAVA.exists(), 'generated Bangla lexicon missing')
class ShippedLexiconTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        spec = importlib.util.spec_from_file_location(
            'score_dictation', ROOT / 'scripts/score_dictation.py')
        scorer = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(scorer)
        cls.lexicon = scorer.load_bangla_lexicon()

    def test_everyday_inflections_are_valid_words(self):
        for word in ('সন্ধ্যায়', 'রাস্তায়', 'ফোনটা', 'দামও', 'ঘরটা', 'শেষে',
                     'বাড়িটা', 'মেসেজে', 'রান্নার', 'কলের',
                     'বলো', 'বসো', 'এগুলো', 'করছো', 'পরতে', 'মেঝে',
                     'জরুরি', 'গাড়ি', 'কাহিনি', 'বসি'):
            self.assertIn(word, self.lexicon, word)

    def test_deprecated_bangla_academy_spellings_purged(self):
        for bad in ('জরুরী', 'সরকারী', 'গাড়ী', 'গাড়ীটা', 'কাহিনী', 'কাহিনীটা',
                    'ষ্টেশন', 'ষ্টেশনে', 'জিনিষ', 'জিনিষটা', 'পুরষ্কার', 'দাদী',
                    'দাদীর', 'উচিৎ', 'নিশ্চই', 'ব্যাক্তি', 'ব্যাবহার', 'ব্যাবসা',
                    'ব্যাবস্থা', 'ব্যাথা'):
            self.assertNotIn(bad, self.lexicon, bad)

    def test_bangladeshi_colloquial_verbal_paradigms_are_valid_words(self):
        for verb in ('ঘুমাইতে', 'খাইতেছে', 'পারতেছে', 'নিতেছি', 'হইতেছি', 'খাইলাম',
                     'পাঠাইছি', 'বানাইতেছি', 'যাইতেছি', 'করতেছি', 'বলতেছি', 'আসতেছে'):
            self.assertIn(verb, self.lexicon, verb)

    def test_expansion_stayed_well_under_the_doubling_guardrail(self):
        # The proven-safe root lexicon is 89,557 words. Productive nominal inflection
        # plus Bangladeshi colloquial verbal paradigms are deliberately capped well
        # below doubling (89,557 -> <= 155,000; currently 150,230).
        self.assertGreater(len(self.lexicon), 100000)
        self.assertLessEqual(len(self.lexicon), 155000)


if __name__ == '__main__':
    unittest.main()

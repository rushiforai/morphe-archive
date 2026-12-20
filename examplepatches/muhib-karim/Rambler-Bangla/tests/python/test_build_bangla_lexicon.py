"""Unit tests for the productive-inflection stage of scripts/build_bangla_lexicon.py."""
import re, unittest
import _test_support as ts

JAVA = ts.ROOT / "extensions/rambler-enhancements/src/main/java/com/akshaykadam/pixelboard/extension/rambler/GboardRamblerBanglaLexiconData.java"
generator = ts.load_module("build_bangla_lexicon", "scripts/build_bangla_lexicon.py")
VOWEL_SIGNS = set("\u09be\u09bf\u09c0\u09c1\u09c2\u09c3\u09c4\u09c7\u09c8\u09cb\u09cc")
BN_WORD = re.compile(r"^[\u0980-\u09ff\u200c\u200d]+$")
inflect = lambda stem: generator.expand_inflections({stem}, {stem + ("ের" if generator.stem_final_class(stem) == "cons" else "র"): 10})


class StemSelectionTests(unittest.TestCase):
    def test_a_stem_without_nominal_evidence_is_left_alone(self): self.assertEqual(generator.expand_inflections({"খেয়েছ"}, {"খেয়েছে": 50}), set())
    def test_a_stem_that_is_not_valid_is_never_expanded(self): self.assertEqual(generator.expand_inflections(set(), {"ঘরের": 99}), set())
    def test_only_valid_stems_become_evidence_stems(self): self.assertEqual(generator.inflectable_stems({"ঘর"}, {"ঘরের": 5, "রাস্তার": 5}), {"ঘর"})

    def test_evidence_stems_are_found_through_every_nominal_suffix(self):
        for suffix in ("ের", "টা", "টি", "টার", "টায়", "কে", "গুলো", "রা", "দের", "েরও"):
            self.assertEqual(generator.inflectable_stems({"ঘর"}, {"ঘর" + suffix: 1}), {"ঘর"}, suffix)


class MorphophonemicsTests(unittest.TestCase):
    def test_consonant_final_stem_takes_er_and_plain_cases(self):
        forms = inflect("ঘর")
        for w in ("ঘরের", "ঘরে", "ঘরটা", "ঘরও", "ঘরকে", "ঘরগুলো"): self.assertIn(w, forms)

    def test_aa_final_stem_takes_r_and_locative_y(self):
        forms = inflect("রাস্তা")
        for w in ("রাস্তার", "রাস্তায়", "রাস্তাটা", "রাস্তাও", "রাস্তাগুলো"): self.assertIn(w, forms)
        self.assertNotIn("রাস্তাের", forms); self.assertNotIn("রাস্তাে", forms)

    def test_i_final_stem_takes_r_and_locative_te(self):
        forms = inflect("বাড়ি")
        for w in ("বাড়ির", "বাড়িতে", "বাড়িটা", "বাড়িও", "বাড়িগুলো"): self.assertIn(w, forms)
        self.assertNotIn("বাড়িএ", forms)

    def test_never_stacks_vowel_signs_or_strands_a_hasanta(self):
        for stem in ("ঘর", "রাস্তা", "বাড়ি", "নদী", "মেয়ে", "বেরোনো", "গরু", "ভাই"):
            for form in inflect(stem):
                self.assertTrue(BN_WORD.match(form), form); self.assertFalse(form.endswith("\u09cd"), form)
                for i in range(len(form) - 1): self.assertFalse(form[i] in VOWEL_SIGNS and form[i + 1] in VOWEL_SIGNS, form)

    def test_forms_respect_the_length_cap(self):
        for stem in ("দীর্ঘতমশব্দগুলো", "রাস্তা"):
            for form in generator.expand_inflections({stem}, {stem + "টা": 1}): self.assertLessEqual(len(form), generator._MAX_INFLECTED_LEN, form)


class AdditivityTests(unittest.TestCase):
    def test_expansion_only_adds_and_never_returns_existing_words(self):
        valid = {"ঘর", "ঘরের", "ঘরে", "রাস্তা"}; added = generator.expand_inflections(valid, {"ঘরের": 9, "রাস্তার": 9})
        self.assertEqual(added & valid, set()); self.assertTrue(added)

    def test_expansion_is_deterministic(self):
        valid, freq = {"ঘর", "রাস্তা", "বাড়ি", "নদী"}, {"ঘরের": 4, "রাস্তার": 4, "বাড়ির": 4, "নদীর": 4}
        self.assertEqual(generator.expand_inflections(valid, freq), generator.expand_inflections(valid, freq))


@unittest.skipUnless(JAVA.exists(), "generated Bangla lexicon missing")
class ShippedLexiconTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls): cls.lexicon = ts.load_bangla_lexicon()

    def test_everyday_inflections_are_valid_words(self):
        for w in ("সন্ধ্যায়", "রাস্তায়", "ফোনটা", "দামও", "ঘরটা", "শেষে", "বাড়িটা", "মেসেজে", "রান্নার", "কলের",
                  "বলো", "বসো", "এগুলো", "করছো", "পরতে", "মেঝে", "জরুরি", "গাড়ি", "কাহিনি", "বসি"): self.assertIn(w, self.lexicon, w)

    def test_deprecated_bangla_academy_spellings_purged(self):
        for b in ("জরুরী", "সরকারী", "গাড়ী", "গাড়ীটা", "কাহিনী", "কাহিনীটা", "ষ্টেশন", "ষ্টেশনে", "জিনিষ", "জিনিষটা",
                  "পুরষ্কার", "দাদী", "দাদীর", "উচিৎ", "নিশ্চই", "ব্যাক্তি", "ব্যাবহার", "ব্যাবসা", "ব্যাবস্থা", "ব্যাথা"): self.assertNotIn(b, self.lexicon, b)

    def test_bangladeshi_colloquial_verbal_paradigms_are_valid_words(self):
        for v in ("ঘুমাইতে", "খাইতেছে", "পারতেছে", "নিতেছি", "হইতেছি", "খাইলাম", "পাঠাইছি", "বানাইতেছি", "যাইতেছি", "করতেছি", "বলতেছি", "আসতেছে"): self.assertIn(v, self.lexicon, v)

    def test_expansion_stayed_well_under_the_doubling_guardrail(self):
        self.assertGreater(len(self.lexicon), 100000); self.assertLessEqual(len(self.lexicon), 155000)


if __name__ == "__main__":
    unittest.main()

"""Cross-language single-authority tests against tests/fixtures/bangla_text_contract.json."""
import unittest

import _test_support as ts

btc = ts.load_module("bangla_text_contract", "scripts/bangla_text_contract.py")
bsc = ts.load_module("benchmark_scorer_core", "scripts/benchmark_scorer_core.py")
sd = ts.load_module("score_dictation", "scripts/score_dictation.py")


class BanglaTextContractTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.contract = ts.load_json("tests/fixtures/bangla_text_contract.json")

    def test_spec_hyphens_and_joinable_suffixes_match_authorities(self):
        spec = self.contract["spec"]
        self.assertEqual((list(btc.HYPHENS), sd.HYPHENS), (spec["hyphens"], btc.HYPHENS))
        self.assertEqual((list(btc.JOINABLE_CASE_SUFFIXES), sd.JOINABLE_CASE_SUFFIXES), (spec["joinable_case_suffixes"], btc.JOINABLE_CASE_SUFFIXES))

    def test_char_predicate_matrix_matches_java_contract(self):
        rows = self.contract["char_predicates"]
        self.assertGreaterEqual(len(rows), 30)
        for row in rows:
            cp, ch = row["codepoint"], row["char"]
            self.assertEqual(len(ch), 1, cp)
            self.assertEqual((btc.is_bengali(ch), btc.is_bengali_digit(ch), btc.is_bengali_word_char(ch), btc.is_hyphen(ch)),
                             (row["is_bengali"], row["is_bengali_digit"], row["is_bengali_word_char"], row["is_hyphen"]), cp)

    def test_well_formed_cases_match_both_contract_and_benchmark_core(self):
        rows = self.contract["well_formed_cases"]
        self.assertGreaterEqual(len(rows), 15)
        for row in rows:
            cid, text, exp = row["id"], row["text"], row["well_formed"]
            self.assertEqual((btc.is_well_formed_bengali(text), bsc.is_well_formed_bengali(text)), (exp, exp), cid)

    def test_contract_normalization_and_tokenization_cases(self):
        rows = self.contract["contract_normalization_cases"]
        self.assertGreaterEqual(len(rows), 10)
        for row in rows:
            cid, inp = row["id"], row["input"]
            self.assertEqual((btc.normalize_contract_text(inp), sd.normalize(inp)), (row["normalized"], row["normalized"]), cid)
            self.assertEqual((btc.tokenize_normalized(inp), sd.tokenize(inp)), (row["tokens"], row["tokens"]), cid)


if __name__ == "__main__":
    unittest.main()

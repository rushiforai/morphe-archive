"""Cross-language single-authority tests against tests/fixtures/bangla_text_contract.json."""
import json
from pathlib import Path
import sys
import unittest

ROOT = Path(__file__).resolve().parents[2]
SCRIPTS_DIR = ROOT / "scripts"
if str(SCRIPTS_DIR) not in sys.path:
    sys.path.insert(0, str(SCRIPTS_DIR))

import bangla_text_contract as btc  # noqa: E402
import benchmark_scorer_core as bsc  # noqa: E402
import score_dictation as sd  # noqa: E402

FIXTURE = ROOT / "tests/fixtures/bangla_text_contract.json"


class BanglaTextContractTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.contract = json.loads(FIXTURE.read_text(encoding="utf-8"))

    def test_spec_hyphens_and_joinable_suffixes_match_authorities(self):
        spec = self.contract["spec"]
        self.assertEqual(list(btc.HYPHENS), spec["hyphens"])
        self.assertEqual(sd.HYPHENS, btc.HYPHENS)
        self.assertEqual(list(btc.JOINABLE_CASE_SUFFIXES), spec["joinable_case_suffixes"])
        self.assertEqual(sd.JOINABLE_CASE_SUFFIXES, btc.JOINABLE_CASE_SUFFIXES)

    def test_char_predicate_matrix_matches_java_contract(self):
        rows = self.contract["char_predicates"]
        self.assertGreaterEqual(len(rows), 30)
        for row in rows:
            cp = row["codepoint"]
            ch = row["char"]
            self.assertEqual(len(ch), 1, cp)
            self.assertEqual(btc.is_bengali(ch), row["is_bengali"], cp)
            self.assertEqual(btc.is_bengali_digit(ch), row["is_bengali_digit"], cp)
            self.assertEqual(btc.is_bengali_word_char(ch), row["is_bengali_word_char"], cp)
            self.assertEqual(btc.is_hyphen(ch), row["is_hyphen"], cp)

    def test_well_formed_cases_match_both_contract_and_benchmark_core(self):
        rows = self.contract["well_formed_cases"]
        self.assertGreaterEqual(len(rows), 15)
        for row in rows:
            cid, text, expected = row["id"], row["text"], row["well_formed"]
            self.assertEqual(btc.is_well_formed_bengali(text), expected, cid)
            self.assertEqual(bsc.is_well_formed_bengali(text), expected, cid)

    def test_contract_normalization_and_tokenization_cases(self):
        rows = self.contract["contract_normalization_cases"]
        self.assertGreaterEqual(len(rows), 10)
        for row in rows:
            cid = row["id"]
            inp = row["input"]
            self.assertEqual(btc.normalize_contract_text(inp), row["normalized"], cid)
            self.assertEqual(sd.normalize(inp), row["normalized"], cid)
            self.assertEqual(btc.tokenize_normalized(inp), row["tokens"], cid)
            self.assertEqual(sd.tokenize(inp), row["tokens"], cid)


if __name__ == "__main__":
    unittest.main()

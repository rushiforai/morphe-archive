#!/usr/bin/env python3
"""Integrity, safety-invariant, and CLI tests for scripts/build_bangla_loan_repair.py (RBLR v1)."""
from __future__ import annotations

import contextlib
import gzip
import io
import os
import pathlib
import re
import struct
import sys
import tempfile
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
SCRIPTS = ROOT / "scripts"
if str(SCRIPTS) not in sys.path:
    sys.path.insert(0, str(SCRIPTS))

import build_bangla_loan_repair as builder

DATA_JAVA = (
    ROOT
    / "extensions/rambler-enhancements/src/main/java/com/akshaykadam/pixelboard/extension/rambler"
    / "GboardRamblerLoanRepairData.java"
)


class RblrBinaryCodecTests(unittest.TestCase):
    def test_encode_decode_round_trip(self):
        sample = {
            "পডকুস্ত": "পডকাস্ট",
            "অ্যাকুরাতে": "অ্যাকিউরেট",
            "ইমপ্রুভে": "ইমপ্রুভ",
        }
        raw = builder.encode_rblr_v1(sample)
        magic, version, flags, entry_count, payload_len = struct.unpack_from(
            builder.HEADER_FMT, raw, 0
        )
        self.assertEqual(magic, b"RBLR")
        self.assertEqual(version, 1)
        self.assertEqual(flags, 0)
        self.assertEqual(entry_count, 3)
        self.assertEqual(payload_len, len(raw) - 16)
        self.assertEqual(builder.decode_rblr_v1(raw), sample)

    def test_encode_decode_empty(self):
        raw = builder.encode_rblr_v1({})
        self.assertEqual(len(raw), 16)
        self.assertEqual(builder.decode_rblr_v1(raw), {})

    def test_decode_rejects_corrupt_buffers(self):
        valid_raw = builder.encode_rblr_v1({"অ্যাকুরাতে": "অ্যাকিউরেট"})
        with self.assertRaises(ValueError):
            builder.decode_rblr_v1(b"short")
        with self.assertRaises(ValueError):
            builder.decode_rblr_v1(b"RBLM" + valid_raw[4:])
        with self.assertRaises(ValueError):
            builder.decode_rblr_v1(struct.pack(builder.HEADER_FMT, b"RBLR", 2, 0, 0, 0))
        with self.assertRaises(ValueError):
            builder.decode_rblr_v1(struct.pack(builder.HEADER_FMT, b"RBLR", 1, 1, 0, 0))
        with self.assertRaises(ValueError):
            builder.decode_rblr_v1(valid_raw[:-1])
        # Unsorted keys
        bad_payload = "পডকুস্ত\tপডকাস্ট\nঅ্যাকুরাতে\tঅ্যাকিউরেট".encode("utf-8")
        unsorted_raw = struct.pack(builder.HEADER_FMT, b"RBLR", 1, 0, 2, len(bad_payload)) + bad_payload
        with self.assertRaises(ValueError):
            builder.decode_rblr_v1(unsorted_raw)
        # Missing tab
        no_tab = "অ্যাকুরাতে".encode("utf-8")
        with self.assertRaises(ValueError):
            builder.decode_rblr_v1(
                struct.pack(builder.HEADER_FMT, b"RBLR", 1, 0, 1, len(no_tab)) + no_tab
            )

    def test_is_clean_bn_word_validation(self):
        self.assertTrue(builder.is_clean_bn_word("অ্যাকিউরেট"))
        self.assertTrue(builder.is_clean_bn_word("পডকাস্ট"))
        self.assertTrue(builder.is_clean_bn_word("ইস্যু"))
        self.assertFalse(builder.is_clean_bn_word("কখ"))  # len < 3
        self.assertFalse(builder.is_clean_bn_word("ব\u09cd\u09dfাপার"))  # illegal jofola
        self.assertFalse(builder.is_clean_bn_word("আং\u09cdরি"))  # hasanta after anusvara
        self.assertFalse(builder.is_clean_bn_word("পডকাস্ট\u09cd"))  # trailing hasanta
        self.assertFalse(builder.is_clean_bn_word("podcast"))  # Latin


@unittest.skipUnless(DATA_JAVA.exists(), "generated GboardRamblerLoanRepairData.java missing")
class ShippedRblrDataTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.raw, cls.pairs = builder.decode_java_rblr(DATA_JAVA)
        cls.valid_bn = builder.load_valid_lexicon()
        cls.spoken_bn = builder.load_spoken_lexicon()
        (
            cls.override_map,
            cls.curated_map,
            cls.contractions_map,
            cls.native_homographs,
        ) = builder.parse_loan_spell_java()
        cls.benchmark_expected = builder.load_benchmark_expected_tokens()
        cls.curated_outputs = (
            set(cls.override_map.values())
            | set(cls.curated_map.values())
            | set(cls.contractions_map.values())
        ) - cls.native_homographs

    def test_java_schema_constants_and_chunk_size(self):
        src = DATA_JAVA.read_text(encoding="utf-8")
        m_cnt = re.search(r"static final int ENTRY_COUNT = (\d+);", src)
        self.assertIsNotNone(m_cnt)
        self.assertEqual(int(m_cnt.group(1)), len(self.pairs))
        self.assertGreaterEqual(len(self.pairs), 500)

        m_asset = re.search(r'static final String ASSET_NAME = "([^"]+)";', src)
        self.assertIsNotNone(m_asset)
        asset_path = (
            pathlib.Path(ROOT)
            / "extensions/rambler-enhancements/src/main/resources/rambler_ml"
            / m_asset.group(1)
        )
        self.assertTrue(asset_path.is_file(), f"Missing asset: {asset_path}")
        gz = asset_path.read_bytes()
        self.assertEqual(gzip.decompress(gz), self.raw)

        magic, version, flags, entry_count, payload_len = struct.unpack_from(
            builder.HEADER_FMT, self.raw, 0
        )
        self.assertEqual(magic, b"RBLR")
        self.assertEqual(version, 1)
        self.assertEqual(flags, 0)
        self.assertEqual(entry_count, len(self.pairs))
        self.assertEqual(payload_len, len(self.raw) - 16)

    def test_zero_overlap_with_valid_lexicon_and_benchmarks(self):
        keys = set(self.pairs.keys())
        values = set(self.pairs.values())

        self.assertEqual(keys & self.valid_bn, set(), "bad_bn must never overlap valid_bn")
        self.assertEqual(
            keys & self.benchmark_expected,
            set(),
            "bad_bn must never overlap locked benchmark expected outputs",
        )
        self.assertEqual(
            keys & values,
            set(),
            "set(keys) & set(values) must be empty for strict idempotency",
        )
        self.assertEqual(
            keys & self.curated_outputs,
            set(),
            "bad_bn must never overlap curated loan outputs",
        )
        self.assertEqual(
            values & self.native_homographs,
            set(),
            "canonical targets must never include native Bengali homographs",
        )

        # Also verify zero false positives on benchmark expected tokens via suffix stripping
        for tok in self.benchmark_expected:
            repaired = builder.simulate_repair_word(
                tok, self.pairs, values, self.valid_bn, self.curated_outputs
            )
            self.assertIsNone(repaired, f"Benchmark expected token altered: {tok} -> {repaired}")

    def test_strict_idempotency_across_all_entries_and_enclitics(self):
        values = set(self.pairs.values())
        for bad, canon in self.pairs.items():
            self.assertTrue(builder.is_clean_bn_word(bad), bad)
            self.assertTrue(builder.is_clean_bn_word(canon), canon)
            self.assertNotEqual(bad, canon)
            r1 = builder.simulate_repair_word(
                bad, self.pairs, values, self.valid_bn, self.curated_outputs
            )
            self.assertEqual(r1, canon, bad)
            r2 = builder.simulate_repair_word(
                r1, self.pairs, values, self.valid_bn, self.curated_outputs
            )
            self.assertIsNone(r2, f"Not idempotent: {bad} -> {r1} -> {r2}")

        # Verify suffix-fallback idempotency on representative sample of entries
        for bad in list(self.pairs.keys())[::5]:
            for suf in builder.ENCLITIC_SUFFIXES:
                w = bad + suf
                r1 = builder.simulate_repair_word(
                    w, self.pairs, values, self.valid_bn, self.curated_outputs
                )
                if r1 is not None:
                    r2 = builder.simulate_repair_word(
                        r1, self.pairs, values, self.valid_bn, self.curated_outputs
                    )
                    self.assertIsNone(r2, f"Suffixed output not idempotent: {w} -> {r1} -> {r2}")

    def test_verified_seeds_and_systematic_variants_present(self):
        expected_pairs = [
            ("অ্যাকুরাতে", "অ্যাকিউরেট"),
            ("আকুরাতে", "অ্যাকিউরেট"),
            ("অ্যাকুরেট", "অ্যাকিউরেট"),
            ("কনভেরসেতিওন", "কনভারসেশন"),
            ("কনভারসেতিওন", "কনভারসেশন"),
            ("ইম্প্রুভে", "ইমপ্রুভ"),
            ("ইমপ্রুভে", "ইমপ্রুভ"),
            ("ভিদেওশ", "ভিডিওস"),
            ("ভিদেওস", "ভিডিওস"),
            ("পদকুস্ত", "পডকাস্ট"),
            ("পডকুস্ত", "পডকাস্ট"),
            ("পদকস্ত", "পডকাস্ট"),
            ("আউতনমৌসল্য", "অটোনোমাসলি"),
            ("আউতনমাসলি", "অটোনোমাসলি"),
            ("আটনমস", "অটোনোমাস"),
            ("মাল্টপল", "মাল্টিপল"),
            ("পাউআরফাল", "পাওয়ারফুল"),
            ("অ্যামবিশিস", "অ্যাম্বিশাস"),
            ("ডিকটাতে", "ডিক্টেট"),
            ("ডিকতাতে", "ডিক্টেট"),
            ("পেরালেল", "প্যারালেল"),
            ("আগ্রেসিভ", "অ্যাগ্রেসিভ"),
            ("আডভ্যানসড", "অ্যাডভান্সড"),
            ("মেথোডস", "মেথডস"),
            ("রিসর্সিজ", "রিসোর্সেস"),
            ("রিসর্সেজ", "রিসোর্সেস"),
            ("ফ্যাক্টারি", "ফ্যাক্টরি"),
            ("ইম্পলিমেন্টেড", "ইমপ্লিমেন্টেড"),
            ("ইম্পলিমেন্ট", "ইমপ্লিমেন্ট"),
            ("উঠবের", "ইউটিউবের"),
            ("ইশু", "ইস্যু"),
            ("ইশুজ", "ইস্যুজ"),
            ("ইষুটা", "ইস্যুটা"),
            ("অ্যাকিয়ারাট", "অ্যাকিউরেট"),
            ("অ্যাকিয়ারটলি", "অ্যাকিউরেটলি"),
            ("ইম্প্লেমেন্ট", "ইমপ্লিমেন্ট"),
            ("কন্টিনিউঅসলি", "কন্টিনিউয়াসলি"),
            ("প্রাইঅরটি", "প্রায়োরিটি"),
            ("রেজুম", "রিজিউম"),
            ("আডভ্যানস্ট", "অ্যাডভান্সড"),
            ("জেমিনাই", "জেমিনি"),
            ("বান্চ", "বাঞ্চ"),
            # Systematic dentalized, Avro-literal, -tion, and silent-e variants
            ("অ্যাকাউন্ত", "অ্যাকাউন্ট"),
            ("ইন্তারনেত", "ইন্টারনেট"),
            ("আপদেত", "আপডেট"),
            ("দিলিত", "ডিলিট"),
            ("কিবোর্দ", "কিবোর্ড"),
            ("নোটিফিকেতিওন", "নোটিফিকেশন"),
            ("ট্রান্সলাতে", "ট্রান্সলেট"),
        ]
        for bad, canon in expected_pairs:
            self.assertEqual(self.pairs.get(bad), canon, f"Missing or wrong pair for {bad}")

    def test_suffix_fallback_and_valid_inflected_loanword_protection(self):
        values = set(self.pairs.values())
        self.assertEqual(
            builder.simulate_repair_word(
                "পডকুস্তটা", self.pairs, values, self.valid_bn, self.curated_outputs
            ),
            "পডকাস্টটা",
        )
        self.assertEqual(
            builder.simulate_repair_word(
                "অ্যাকুরাতেটা", self.pairs, values, self.valid_bn, self.curated_outputs
            ),
            "অ্যাকিউরেটটা",
        )
        self.assertEqual(
            builder.simulate_repair_word(
                "ইশুটা", self.pairs, values, self.valid_bn, self.curated_outputs
            ),
            "ইস্যুটা",
        )
        self.assertEqual(
            builder.simulate_repair_word(
                "ইষুটা", self.pairs, values, self.valid_bn, self.curated_outputs
            ),
            "ইস্যুটা",
        )
        # Valid Bengali-inflected loanwords stay untouched
        for inflected in ("আপডেটে", "মেসেজে", "ফোনে", "কিবোর্ডে", "পডকাস্টে", "পডকাস্টটা"):
            self.assertIsNone(
                builder.simulate_repair_word(
                    inflected, self.pairs, values, self.valid_bn, self.curated_outputs
                ),
                inflected,
            )

    def test_external_tsv_input_filters_unsafe_and_keeps_safe_pairs(self):
        with tempfile.TemporaryDirectory() as tmp:
            tsv_path = pathlib.Path(tmp) / "rblr_v1_pairs.tsv"
            out_java = pathlib.Path(tmp) / "OutData.java"
            tsv_path.write_text(
                "\n".join([
                    "# comment line",
                    "bad_bn\tcanonical_bn",
                    "কুবার্নেতিস\tকুবারনেটিস",         # valid new external pair -> accepted
                    "বাংলাদেশ\tবাঙ্গালদেশ",          # in valid_bn -> MUST reject
                    "অ্যাকুরাতে\tভুললক্ষ্য",           # verified seed precedence -> seed wins
                    "অ্যাকিউরেট\tঅ্যাকিউরেটলি",        # key is existing canonical target -> MUST reject
                ]) + "\n",
                encoding="utf-8",
            )
            buf = io.StringIO()
            with contextlib.redirect_stdout(buf):
                rc = builder.main(["--input", str(tsv_path), "--output", str(out_java)])
            self.assertEqual(rc, 0)
            out = buf.getvalue()
            self.assertTrue(out.strip(), "expected non-empty summary output")
            self.assertIn("RBLR v1 built:", out)
            self.assertIn("Stats:", out)
            _, decoded = builder.decode_java_rblr(out_java)
            self.assertEqual(decoded.get("কুবার্নেতিস"), "কুবারনেটিস")
            self.assertNotIn("বাংলাদেশ", decoded)
            self.assertEqual(decoded.get("অ্যাকুরাতে"), "অ্যাকিউরেট")
            self.assertNotIn("অ্যাকিউরেট", decoded)
            self.assertEqual(set(decoded.keys()) & set(decoded.values()), set())


if __name__ == "__main__":
    unittest.main()

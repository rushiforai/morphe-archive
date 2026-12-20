#!/usr/bin/env python3
"""Integrity, safety-invariant, and CLI tests for scripts/build_bangla_loan_repair.py (RBLR v1)."""
from __future__ import annotations

import gzip, pathlib, re, struct, tempfile, unittest
from unittest import mock
import _test_support as ts

builder = ts.load_module("build_bangla_loan_repair", "scripts/build_bangla_loan_repair.py")
DATA_JAVA = ts.ROOT / "extensions/rambler-enhancements/src/main/java/com/akshaykadam/pixelboard/extension/rambler/GboardRamblerLoanRepairData.java"


class RblrBinaryCodecTests(unittest.TestCase):
    def test_encode_decode_round_trip(self):
        sample = {"পডকুস্ত": "পডকাস্ট", "অ্যাকুরাতে": "অ্যাকিউরেট", "ইমপ্রুভে": "ইমপ্রুভ"}
        raw = builder.encode_rblr_v1(sample)
        self.assertEqual(struct.unpack_from(builder.HEADER_FMT, raw, 0), (b"RBLR", 1, 0, 3, len(raw) - 16))
        self.assertEqual(builder.decode_rblr_v1(raw), sample)

    def test_encode_decode_empty(self):
        raw = builder.encode_rblr_v1({})
        self.assertEqual((len(raw), builder.decode_rblr_v1(raw)), (16, {}))

    def test_decode_rejects_corrupt_buffers(self):
        valid_raw = builder.encode_rblr_v1({"অ্যাকুরাতে": "অ্যাকিউরেট"})
        bad_payload, no_tab = "পডকুস্ত\tপডকাস্ট\nঅ্যাকুরাতে\tঅ্যাকিউরেট".encode("utf-8"), "অ্যাকুরাতে".encode("utf-8")
        for buf in (b"short", b"RBLM" + valid_raw[4:], struct.pack(builder.HEADER_FMT, b"RBLR", 2, 0, 0, 0),
                    struct.pack(builder.HEADER_FMT, b"RBLR", 1, 1, 0, 0), valid_raw[:-1],
                    struct.pack(builder.HEADER_FMT, b"RBLR", 1, 0, 2, len(bad_payload)) + bad_payload,
                    struct.pack(builder.HEADER_FMT, b"RBLR", 1, 0, 1, len(no_tab)) + no_tab):
            self.assertRaises(ValueError, builder.decode_rblr_v1, buf)

    def test_is_clean_bn_word_validation(self):
        for ok in ("অ্যাকিউরেট", "পডকাস্ট", "ইস্যু"): self.assertTrue(builder.is_clean_bn_word(ok))
        for bad in ("কখ", "ব\u09cd\u09dfাপার", "আং\u09cdরি", "পডকাস্ট\u09cd", "podcast"): self.assertFalse(builder.is_clean_bn_word(bad))


@unittest.skipUnless(DATA_JAVA.exists(), "generated GboardRamblerLoanRepairData.java missing")
class ShippedRblrDataTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.raw, cls.pairs = builder.decode_java_rblr(DATA_JAVA)
        refs = ts.load_loan_repair_refs()
        cls.valid_bn, cls.spoken_bn, cls.benchmark_expected = refs["valid_bn"], refs["spoken_bn"], refs["bench_tokens"]
        cls.override_map, cls.curated_map, cls.contractions_map, cls.native_homographs = refs["ov"], refs["cu"], refs["co"], refs["nh"]
        cls.curated_outputs = (set(cls.override_map.values()) | set(cls.curated_map.values()) | set(cls.contractions_map.values())) - cls.native_homographs

    def test_java_schema_constants_and_chunk_size(self):
        src = DATA_JAVA.read_text(encoding="utf-8")
        m_cnt, m_asset = re.search(r"static final int ENTRY_COUNT = (\d+);", src), re.search(r'static final String ASSET_NAME = "([^"]+)";', src)
        self.assertIsNotNone(m_cnt); self.assertIsNotNone(m_asset)
        self.assertEqual(int(m_cnt.group(1)), len(self.pairs)); self.assertGreaterEqual(len(self.pairs), 500)
        ap = ts.ROOT / "extensions/rambler-enhancements/src/main/resources/rambler_ml" / m_asset.group(1)
        self.assertTrue(ap.is_file()); self.assertEqual(gzip.decompress(ap.read_bytes()), self.raw)
        self.assertEqual(struct.unpack_from(builder.HEADER_FMT, self.raw, 0), (b"RBLR", 1, 0, len(self.pairs), len(self.raw) - 16))

    def test_zero_overlap_with_valid_lexicon_and_benchmarks(self):
        keys, values = set(self.pairs.keys()), set(self.pairs.values())
        self.assertEqual(keys & self.valid_bn, set()); self.assertEqual(keys & self.benchmark_expected, set())
        self.assertEqual(keys & values, set()); self.assertEqual(keys & self.curated_outputs, set())
        self.assertEqual(values & self.native_homographs, set())
        for tok in self.benchmark_expected:
            if (r := builder.simulate_repair_word(tok, self.pairs, values, self.valid_bn, self.curated_outputs)) is not None:
                self.fail(f"Benchmark expected token altered: {tok} -> {r}")

    def test_strict_idempotency_across_all_entries_and_enclitics(self):
        values, clean, sim, checked_canon = set(self.pairs.values()), builder.is_clean_bn_word, builder.simulate_repair_word, set()
        for bad, canon in self.pairs.items():
            if not clean(bad) or bad == canon: self.fail(f"invalid entry {bad} -> {canon}")
            if canon not in checked_canon:
                if not clean(canon): self.fail(f"invalid canon {canon}")
                if sim(canon, self.pairs, values, self.valid_bn, self.curated_outputs) is not None: self.fail(f"Not idempotent: {canon}")
                checked_canon.add(canon)
            if sim(bad, self.pairs, values, self.valid_bn, self.curated_outputs) != canon: self.fail(f"repair mismatch: {bad}")
        for bad in list(self.pairs.keys())[::25]:
            for suf in builder.ENCLITIC_SUFFIXES:
                r1 = sim(bad + suf, self.pairs, values, self.valid_bn, self.curated_outputs)
                if r1 is not None and sim(r1, self.pairs, values, self.valid_bn, self.curated_outputs) is not None:
                    self.fail(f"Suffixed output not idempotent: {bad + suf} -> {r1}")

    def test_verified_seeds_and_systematic_variants_present(self):
        expected = [
            ("অ্যাকুরাতে", "অ্যাকিউরেট"), ("আকুরাতে", "অ্যাকিউরেট"), ("অ্যাকুরেট", "অ্যাকিউরেট"), ("কনভেরসেতিওন", "কনভারসেশন"),
            ("কনভারসেতিওন", "কনভারসেশন"), ("ইম্প্রুভে", "ইমপ্রুভ"), ("ইমপ্রুভে", "ইমপ্রুভ"), ("ভিদেওশ", "ভিডিওস"), ("ভিদেওস", "ভিডিওস"),
            ("পদকুস্ত", "পডকাস্ট"), ("পডকুস্ত", "পডকাস্ট"), ("পদকস্ত", "পডকাস্ট"), ("আউতনমৌসল্য", "অটোনোমাসলি"), ("আউতনমাসলি", "অটোনোমাসলি"),
            ("আটনমস", "অটোনোমাস"), ("মাল্টপল", "মাল্টিপল"), ("পাউআরফাল", "পাওয়ারফুল"), ("অ্যামবিশিস", "অ্যাম্বিশাস"), ("ডিকটাতে", "ডিক্টেট"),
            ("ডিকতাতে", "ডিক্টেট"), ("পেরালেল", "প্যারালেল"), ("আগ্রেসিভ", "অ্যাগ্রেসিভ"), ("আডভ্যানসড", "অ্যাডভান্সড"), ("মেথোডস", "মেথডস"),
            ("রিসর্সিজ", "রিসোর্সেস"), ("রিসর্সেজ", "রিসোর্সেস"), ("ফ্যাক্টারি", "ফ্যাক্টরি"), ("ইম্পলিমেন্টেড", "ইমপ্লিমেন্টেড"), ("ইম্পলিমেন্ট", "ইমপ্লিমেন্ট"),
            ("উঠবের", "ইউটিউবের"), ("ইশু", "ইস্যু"), ("ইশুজ", "ইস্যুজ"), ("ইষুটা", "ইস্যুটা"), ("অ্যাকিয়ারাট", "অ্যাকিউরেট"), ("অ্যাকিয়ারটলি", "অ্যাকিউরেটলি"),
            ("ইম্প্লেমেন্ট", "ইমপ্লিমেন্ট"), ("কন্টিনিউঅসলি", "কন্টিনিউয়াসলি"), ("প্রাইঅরটি", "প্রায়োরিটি"), ("রেজুম", "রিজিউম"), ("আডভ্যানস্ট", "অ্যাডভান্সড"),
            ("জেমিনাই", "জেমিনি"), ("বান্চ", "বাঞ্চ"), ("অ্যাকাউন্ত", "অ্যাকাউন্ট"), ("ইন্তারনেত", "ইন্টারনেট"), ("আপদেত", "আপডেট"),
            ("দিলিত", "ডিলিট"), ("কিবোর্দ", "কিবোর্ড"), ("নোটিফিকেতিওন", "নোটিফিকেশন"), ("ট্রান্সলাতে", "ট্রান্সলেট"),
        ]
        for bad, canon in expected: self.assertEqual(self.pairs.get(bad), canon, f"Missing or wrong pair for {bad}")

    def test_suffix_fallback_and_valid_inflected_loanword_protection(self):
        values = set(self.pairs.values())
        for src, dst in (("পডকুস্তটা", "পডকাস্টটা"), ("অ্যাকুরাতেটা", "অ্যাকিউরেটটা"), ("ইশুটা", "ইস্যুটা"), ("ইষুটা", "ইস্যুটা")):
            self.assertEqual(builder.simulate_repair_word(src, self.pairs, values, self.valid_bn, self.curated_outputs), dst)
        for inf in ("আপডেটে", "মেসেজে", "ফোনে", "কিবোর্ডে", "পডকাস্টে", "পডকাস্টটা"):
            self.assertIsNone(builder.simulate_repair_word(inf, self.pairs, values, self.valid_bn, self.curated_outputs), inf)

    def test_external_tsv_input_filters_unsafe_and_keeps_safe_pairs(self):
        with tempfile.TemporaryDirectory() as tmp:
            tsv_path, out_java = pathlib.Path(tmp) / "rblr_v1_pairs.tsv", pathlib.Path(tmp) / "OutData.java"
            tsv_path.write_text("# comment line\nbad_bn\tcanonical_bn\nকুবার্নেতিস\tকুবারনেটিস\nবাংলাদেশ\tবাঙ্গালদেশ\nঅ্যাকুরাতে\tভুললক্ষ্য\nঅ্যাকিউরেট\tঅ্যাকিউরেটলি\n", encoding="utf-8")
            with mock.patch.multiple(builder, load_valid_lexicon=lambda *a: self.valid_bn, load_spoken_lexicon=lambda *a: self.spoken_bn,
                                     load_benchmark_expected_tokens=lambda *a: self.benchmark_expected,
                                     parse_loan_spell_java=lambda *a: (self.override_map, self.curated_map, self.contractions_map, self.native_homographs)):
                rc, out, _ = ts.run_inproc(builder.main, ["--input", str(tsv_path), "--output", str(out_java)])
            self.assertEqual(rc, 0); self.assertIn("RBLR v1 built:", out); self.assertIn("Stats:", out)
            _, dec = builder.decode_java_rblr(out_java)
            self.assertEqual(dec.get("কুবার্নেতিস"), "কুবারনেটিস"); self.assertNotIn("বাংলাদেশ", dec)
            self.assertEqual(dec.get("অ্যাকুরাতে"), "অ্যাকিউরেট"); self.assertNotIn("অ্যাকিউরেট", dec)
            self.assertEqual(set(dec.keys()) & set(dec.values()), set())


if __name__ == "__main__":
    unittest.main()

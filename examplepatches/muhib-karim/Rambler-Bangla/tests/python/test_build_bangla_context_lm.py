#!/usr/bin/env python3
"""Integrity & schema checks for the statistical Bengali Context LM binary table (RBLM v1/v2/v3/v4)."""
import array, gzip, pathlib, struct, sys, tempfile, unittest
import _test_support as ts

builder = ts.load_module("build_bangla_context_lm", "scripts/build_bangla_context_lm.py")
LM_JAVA = ts.ROOT / "extensions/rambler-enhancements/src/main/java/com/akshaykadam/pixelboard/extension/rambler/GboardRamblerBanglaLMData.java"


class BanglaContextLmDataTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.raw = builder.decode_java_gzip_chunks(LM_JAVA, "lmGzipBase64Chunks")
        cls.valid = ts.load_loan_repair_refs()["valid_bn"]

    def test_header_vocab_bigrams_trigrams_merges_and_confusables_decode_cleanly(self):
        magic, version, vocab_cnt, bi_cnt = struct.unpack_from(">4sHHI", self.raw, 0)
        self.assertEqual(magic, b"RBLM"); self.assertIn(version, (1, 2, 3, 4))
        self.assertTrue(10000 <= vocab_cnt <= 32768); self.assertGreaterEqual(bi_cnt, 50000)
        tri_cnt = merge_cnt = conf_cnt = 0
        if version == 1:
            skip_cnt, vocab_len, off = 0, struct.unpack_from(">I", self.raw, 12)[0], 16
        elif version == 2:
            skip_cnt, vocab_len = struct.unpack_from(">II", self.raw, 12); off = 20; self.assertGreaterEqual(skip_cnt, 10000)
        else:
            skip_cnt, tri_cnt, merge_cnt, conf_cnt, vocab_len = struct.unpack_from(">IIIII", self.raw, 12); off = 32
            self.assertGreaterEqual(skip_cnt, 10000); self.assertTrue(20000 <= tri_cnt <= 140000); self.assertGreaterEqual(merge_cnt, 50)
        vocab = self.raw[off : off + vocab_len].decode("utf-8").split("\n"); off += vocab_len
        self.assertEqual(len(vocab), vocab_cnt)
        allowed = self.valid | builder.ONE_CHAR_BN_ALLOWED
        if not set(vocab).issubset(allowed):
            self.fail(f"LM vocab word missing from lexicon: {next(w for w in vocab if w not in allowed)}")
        off += vocab_cnt
        for cnt, width, trigram_mode in ((bi_cnt, 5, False), (skip_cnt, 5, False), (tri_cnt, 7, True), (merge_cnt, 7, False), (conf_cnt, 5, False)):
            if cnt > 0:
                self._verify_table(off, cnt, vocab_cnt, width, trigram_mode); off += cnt * width
        self.assertEqual(len(self.raw), off)
        self._verify_v4_builder_and_youtube_confusables()

    def _verify_table(self, off: int, count: int, vocab_cnt: int, width: int, trigram_mode: bool):
        def u16(start):
            arr = array.array("H")
            arr.frombytes(self.raw[start : start + count * 2])
            if sys.byteorder == "little":
                arr.byteswap()
            return arr
        dw1s, w2s = u16(off), u16(off + count * 2)
        w3s = u16(off + count * 4) if width == 7 else None
        if max(w2s) >= vocab_cnt or (w3s is not None and max(w3s) >= vocab_cnt):
            self.fail("table index >= vocab_cnt")
        w1 = 0
        if trigram_mode:
            prev = (-1, -1, -1)
            for dw1, w2, w3 in zip(dw1s, w2s, w3s):
                w1 += dw1; key = (w1, w2, w3)
                if w1 >= vocab_cnt or key <= prev:
                    self.fail(f"invalid trigram order/range: {key}")
                prev = key
        else:
            prev = (-1, -1)
            for dw1, w2 in zip(dw1s, w2s):
                w1 += dw1; key = (w1, w2)
                if w1 >= vocab_cnt or key <= prev:
                    self.fail(f"invalid pair order/range: {key}")
                prev = key

    def _verify_v4_builder_and_youtube_confusables(self):
        self.assertEqual((builder.FORMAT_VERSION, builder.MAX_TRIGRAMS, builder.MAX_CONFUSABLES), (4, 140000, 2500))
        uni, bi = {"আমি": 100.0, "বাড়ি": 80.0, "যাবো": 70.0, "বারি": 20.0}, {("আমি", "বাড়ি"): 40.0, ("বাড়ি", "যাবো"): 35.0}
        skip, tri = {("আমি", "যাবো"): 30.0}, {("আমি", "বাড়ি", "যাবো"): 25.0}
        for ver in (3, 4):
            blob, vocab, kept_bi, kept_skip, kept_tri, kept_merges, _ = builder.build_lm_blob(
                uni, bi, max_vocab=16, max_bigrams=16, min_bigram_count=1.0, skip=skip, max_skip_bigrams=16, min_skip_count=1.0,
                tri=tri, max_trigrams=16, min_trigram_count=1.0, min_trigram_gain=0.0, max_merges=16, confusable_edges=[(3, 1, 64)], version=ver,
            )
            magic, hdr_ver, vc, bc, sc, tc, mc, cc, vlen = struct.unpack_from(">4sHHIIIIII", blob, 0)
            self.assertEqual((magic, hdr_ver, vc, bc, sc, tc, mc, cc), (b"RBLM", ver, len(vocab), len(kept_bi), len(kept_skip), len(kept_tri), len(kept_merges), 1))
            self.assertEqual(len(blob), 32 + vlen + vc + bc * 5 + sc * 5 + tc * 7 + mc * 7 + cc * 5)
        w2id = {"পরে": 0, "পড়ে": 1, "বাড়ি": 2, "বারি": 3, "পড়েছি": 4, "পরেছি": 5, "বিশ্ববিদ্যালয়": 6, "আকাশ": 7}
        tsv = "src_bn\tdst_bn\tcount\tnote\n# comment\nপরে\tপড়ে\t12\tok\nপড়েছি\tপরেছি\t5\tok\nবাড়ি\tবারি\t2\tlow\nবিশ্ববিদ্যালয়\tআকাশ\t50\tbad\nঅজানা\tপড়ে\t99\toov\nপরে\tপরে\t20\tid\n"
        with tempfile.TemporaryDirectory() as tmp:
            gz = pathlib.Path(tmp) / "yt_conf.tsv.gz"
            with gzip.open(gz, "wt", encoding="utf-8") as fh:
                fh.write(tsv)
            self.assertEqual(builder.load_youtube_confusables(gz, w2id, min_count=3), [("পরে", "পড়ে"), ("পড়েছি", "পরেছি")])


if __name__ == "__main__":
    unittest.main()

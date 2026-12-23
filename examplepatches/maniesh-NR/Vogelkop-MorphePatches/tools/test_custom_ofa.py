"""Synthetic format tests. Android filter-engine behavior requires a device."""
import gzip
import hashlib
import unittest
import tempfile
from pathlib import Path

from custom_ofa import encode, overlay, overlay_many, prepare, parse, string


class CatalogTest(unittest.TestCase):
    def setUp(self):
        self.groups = [[(str(i).encode(), hashlib.sha256(str(i).encode()).hexdigest().encode())
                        for i in range(n)] for n in (43, 1, 1, 41)]
        self.meta = [string(key) + bytes(10) for key, _ in self.groups[0]]
        self.raw = encode(self.groups, self.meta)
        self.data = gzip.compress(b"[default]\nBLACK.PLAIN = ([example.invalid])\nOFA.VERSION = 2\n", mtime=0)

    def test_only_new_records_added(self):
        raw, digest = overlay(self.raw, self.data)
        groups, meta = parse(raw)
        self.assertEqual(groups[0][-1], groups[3][-1])
        self.assertEqual(groups[0][-1][1], hashlib.sha256(self.data).hexdigest().encode())
        self.assertEqual(digest, hashlib.sha256(self.data).hexdigest())
        groups[0].pop()
        groups[3].pop()
        self.assertEqual(encode(groups, meta[:-1]), self.raw)

    def test_malformed_inputs(self):
        for catalog, blob in [(self.raw[:-1], self.data), (self.raw+b"x", self.data),
                              (self.raw, gzip.compress(b"||example.org^")), (self.raw, b"")]:
            with self.subTest(size=len(catalog)), self.assertRaises(ValueError):
                overlay(catalog, blob)

    def test_empty_or_excess_lists(self):
        for lists in ([], [self.data]*9, [gzip.compress(
                b"[default]\nBLACK.PLAIN = ([])\nOFA.VERSION = 2\n")]):
            with self.assertRaises(ValueError):
                overlay_many(self.raw, lists)

    def test_multiple_files(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            manifest, a, b, out = [root / name for name in ("manifest", "a", "b", "out")]
            manifest.write_bytes(self.raw)
            a.write_bytes(self.data)
            with self.assertRaises(ValueError):
                prepare(manifest, [a, a], out)
            self.assertFalse(out.exists())
            b.write_bytes(gzip.compress(gzip.decompress(self.data).replace(b"example", b"second")))
            names = prepare(manifest, [a, b], out)
            groups, rows = parse((out / "assets/op/abp.manifest").read_bytes())
            self.assertEqual([len(t) for t in groups], [45, 1, 1, 43])
            self.assertIn(b"Local block list 2", rows[-1])
            self.assertEqual(groups[0][-2:], groups[3][-2:])
            for name, path in zip(names, (a, b)):
                self.assertEqual((out / "assets/abp_files/op" / name).read_bytes(), path.read_bytes())

    def test_duplicate(self):
        self.groups[0][0] = (b"0", hashlib.sha256(self.data).hexdigest().encode())
        with self.assertRaises(ValueError):
            overlay(encode(self.groups, self.meta), self.data)


if __name__ == "__main__":
    unittest.main()

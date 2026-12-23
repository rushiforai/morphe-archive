"""Mutation tests for the snapshot readback checks. No Opera data required."""
import gzip
import json
from pathlib import Path
import tempfile
import unittest
import zipfile

from verify_variant_assets import compare


class AssetChecks(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.root = Path(tmp.name)

    def archive(self, name, entries):
        path = self.root / name
        with zipfile.ZipFile(path, "w") as out:
            for key, data in entries.items():
                out.writestr(key, data)
        return path

    def test_lists(self):
        prefix = "assets/abp_files/op/"
        empty = prefix + "e87a67d80d78d6ad9992c9c4ea0b6aba4e3b66f4c8d3268efa2bc01be7997d65"
        stock = {prefix + str(i): b"DOCUMENT = BLACK" for i in range(9)}
        stock[empty] = b"empty"
        stock[prefix + "a"] = gzip.compress(b"DOCUMENT = A")
        stock[prefix + "b"] = b"DOCUMENT = B"
        original = self.archive("stock", stock)
        output = dict(stock)
        for key in ("a", "b"):
            output[prefix + key] = gzip.compress(stock[empty])
        for variant in ("stable", "beta"):
            compare(original, self.archive("output", output), variant)
            for key, bad in (("a", stock[prefix + "a"]), ("4", b"changed")):
                with self.assertRaisesRegex(ValueError, "Unexpected filter"):
                    compare(original, self.archive("bad", {**output, prefix + key: bad}), variant)

    def test_gx_order_and_contents(self):
        tiles = [{"url": f"https://example.org/{i}"} for i in range(38)]
        ads = [{"url": "https://operagx.gg/x"}] * 75 + [
            {"url": "https://example.org/?tag=operagx"}, {"realUrl": "example.org"}]
        lists = {f"assets/preloadedTopSites/{i}.json": "[]" for i in range(24)}
        first = next(iter(lists))

        def write(name, items):
            return self.archive(name, {**lists, first: json.dumps(items)})

        original = write("stock", ads + tiles)
        compare(original, write("output", tiles), "gx")
        for bad in (tiles[::-1], tiles[:-1], tiles + ads[:1]):
            with self.assertRaisesRegex(ValueError, "Incorrect tiles"):
                compare(original, write("bad", bad), "gx")


if __name__ == "__main__":
    unittest.main()

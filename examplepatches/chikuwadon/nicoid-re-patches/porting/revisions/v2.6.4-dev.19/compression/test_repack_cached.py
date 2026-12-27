"""Small synthetic positive and negative replay checks (no production MPP)."""
import importlib.util
import io
from pathlib import Path
import unittest
import zipfile

spec = importlib.util.spec_from_file_location("fast_repack", Path(__file__).with_name("repack_cached.py"))
fast = importlib.util.module_from_spec(spec)
spec.loader.exec_module(fast)


def archive(level):
    output = io.BytesIO()
    with zipfile.ZipFile(output, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=level) as z:
        info = zipfile.ZipInfo("example.bin")
        info.compress_type = zipfile.ZIP_DEFLATED
        z.writestr(info, b"0123456789abcdef" * 400, compresslevel=level)
    return output.getvalue()


class CacheTest(unittest.TestCase):
    def test_exact_reuse_and_fallback(self):
        source = archive(0)
        expected, _ = fast.reference.repackage(source)
        data, _, hits = fast.repack(source, expected, fast.digest(expected))
        self.assertEqual(expected, data)
        self.assertGreater(hits, 0)
        data, _, hits = fast.repack(source, source, fast.digest(expected))
        self.assertEqual(expected, data)
        self.assertEqual(hits, 0)
        with self.assertRaises(ValueError):
            fast.repack(source, expected, "0" * 64)

    def test_corrupt_parent(self):
        with self.assertRaises((ValueError, zipfile.BadZipFile)):
            fast.verified_streams(b"not a ZIP")


if __name__ == "__main__":
    unittest.main()

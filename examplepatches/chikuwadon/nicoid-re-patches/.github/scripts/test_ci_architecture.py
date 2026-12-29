import importlib.util
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
import hashlib


SPEC = importlib.util.spec_from_file_location("finalizer", Path(__file__).with_name("finalize-private-mpp.py"))
finalizer = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(finalizer)

class HistoryTest(unittest.TestCase):
    def test_parallel_handoff(self):
        with tempfile.TemporaryDirectory() as work:
            root = Path(work)
            data = b"candidate"
            pin = hashlib.sha256(data).hexdigest()
            with self.assertRaises(TimeoutError):
                finalizer.wait_prepared(root, pin, timeout=0)
            candidate = root / "candidate.mpp"
            candidate.write_bytes(data)
            self.assertEqual(finalizer.wait_prepared(root, pin), candidate)
            with self.assertRaises(ValueError):
                finalizer.wait_prepared(root, "0"*64)

    def test_private_parent(self):
        self.assertEqual(finalizer.parent_file("2.6.4-dev.21"), "verified-2.6.4-dev.20.mpp")
        self.assertEqual(finalizer.parent_file("2.6.4-dev.3"), "official-v263.mpp")
        with self.assertRaises(ValueError):
            finalizer.parent_file("2.6.4-dev.2")
        with tempfile.TemporaryDirectory() as work:
            root = Path(work)
            source, cache = root / "source", root / "cache"
            source.mkdir()
            filename = finalizer.parent_file("2.6.4-dev.21")
            revision = root / "porting/revisions/v2.6.4-dev.20"
            revision.mkdir(parents=True)
            data = b"test-only candidate"
            (revision / "candidate.sha256").write_text(hashlib.sha256(data).hexdigest())
            with patch.object(finalizer, "ROOT", root):
                self.assertFalse(finalizer.import_verified_parent(cache, "2.6.4-dev.21", source))
                (source / filename).write_bytes(data)
                self.assertTrue(finalizer.import_verified_parent(cache, "2.6.4-dev.21", source))
                self.assertEqual((cache / filename).read_bytes(), data)
                (source / filename).write_bytes(b"tampered")
                with self.assertRaises(ValueError):
                    finalizer.import_verified_parent(cache, "2.6.4-dev.21", source)
                self.assertEqual((cache / filename).read_bytes(), data)


if __name__ == "__main__":
    unittest.main()

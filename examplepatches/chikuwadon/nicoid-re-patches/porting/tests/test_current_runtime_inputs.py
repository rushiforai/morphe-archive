"""Cold/warm and corruption controls; no network or Android build required."""
from pathlib import Path
import hashlib
import tempfile
import types
import unittest
from unittest.mock import patch

import current_runtime_regression as target


class CacheTest(unittest.TestCase):
    def setUp(self):
        tmp=tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.root=Path(tmp.name)
        self.key='deps/android.jar'
        self.args=(self.root,self.key,'https://example.invalid/tool',hashlib.sha256(b'test').hexdigest(),4)

    @staticmethod
    def download(arguments):
        Path(arguments[-1]).write_bytes(b'test')
        return types.SimpleNamespace(returncode=0)

    def test_cold_then_warm(self):
        with patch.object(target.subprocess,'run',side_effect=self.download) as curl:
            target.ensure(*self.args)
            target.ensure(*self.args)
            self.assertEqual(curl.call_count,1)

    def test_bad_download_not_installed(self):
        bad=list(self.args)
        bad[-2]='0'*64
        with patch.object(target.subprocess,'run',side_effect=self.download), self.assertRaises(ValueError):
            target.ensure(*bad)
        self.assertFalse((self.root/self.key).exists())

    def test_corrupt_cache_fails_closed(self):
        (self.root/'deps').mkdir()
        (self.root/self.key).write_bytes(b'nope')
        with patch.object(target.subprocess,'run',side_effect=AssertionError),self.assertRaises(ValueError):
            target.ensure(*self.args)

    def test_symlinked_directory_rejected(self):
        real=self.root/'other'; real.mkdir()
        (self.root/'deps').symlink_to(real,target_is_directory=True)
        with patch.object(target.subprocess,'run',side_effect=AssertionError),self.assertRaises(ValueError):
            target.ensure(*self.args)
        self.assertEqual(list(real.iterdir()),[])


if __name__=='__main__':
    unittest.main()

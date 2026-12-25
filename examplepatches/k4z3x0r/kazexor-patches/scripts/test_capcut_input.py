# SPDX-License-Identifier: GPL-3.0-or-later
import hashlib
import tempfile
import unittest
import zipfile
from pathlib import Path
from unittest.mock import patch

import omega_patch_pipeline as pipeline


class CapCutInputTest(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        root = Path(temp.name)
        self.directory = root / 'apks' / 'capcut'
        self.directory.mkdir(parents=True)
        self.split = self.directory / 'split_config.vi.apk'
        self.split.write_bytes(b'vi')
        (self.directory / 'base.apk').write_bytes(b'base')
        self.entry = dict(slug='capcut', activeBaseline=dict(
            versionCode=1, splitCount=1, baseApkSha256=hashlib.sha256(b'base').hexdigest(),
            splitSha256={self.split.name: hashlib.sha256(b'vi').hexdigest()}))
        paths = patch.multiple(pipeline, ROOT=root, INPUTS_DIR=root / 'inputs')
        paths.start()
        self.addCleanup(paths.stop)

    def test_missing_split_cannot_fall_back_to_base(self):
        self.split.unlink()
        with self.assertRaisesRegex(RuntimeError, 'inventory'):
            pipeline.prepare_stock_input(self.entry)

    def test_wrong_split_bytes(self):
        self.split.write_bytes(b'wrong')
        with self.assertRaisesRegex(RuntimeError, 'SHA-256'):
            pipeline.prepare_stock_input(self.entry)

    def test_same_names_stale_content_rebuilt(self):
        for stale in ['base.apk', self.split.name]:
            bundle = pipeline.prepare_stock_input(self.entry)['inputPath']
            with zipfile.ZipFile(bundle, 'w') as archive:
                for name in ['base.apk', self.split.name]:
                    archive.writestr(name, b'old' if name == stale else (self.directory / name).read_bytes())
            with zipfile.ZipFile(pipeline.prepare_stock_input(self.entry)['inputPath']) as archive:
                self.assertEqual(archive.read('base.apk'), b'base')
                self.assertEqual(archive.read(self.split.name), b'vi')


if __name__ == '__main__':
    unittest.main()

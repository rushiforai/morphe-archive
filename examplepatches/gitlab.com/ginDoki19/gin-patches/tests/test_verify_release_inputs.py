import importlib.util
import json
from pathlib import Path
import sys
import tempfile
import unittest
from zipfile import BadZipFile, ZipFile

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / 'tools'))
spec = importlib.util.spec_from_file_location('verify_release_inputs', ROOT / 'tools' / 'verify_release_inputs.py')
m = importlib.util.module_from_spec(spec)
spec.loader.exec_module(m)


class VerifyReleaseInputsTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.root = Path(self.tmp.name)
        self.bp = self.root / 'baseline.properties'
        self.rp = self.root / 'release.properties'
        self.bl = self.root / 'baseline.json'
        self.rl = self.root / 'release.json'
        self.bundle = self.root / 'patches-0.1.2.mpp'
        self.bp.write_text('version = 0.1.1\n', encoding='utf-8')
        self.rp.write_text('version = 0.1.2\n', encoding='utf-8')
        self.base = {'NOTE': 'generated', 'version': '0.1.1', 'patches': [{'name': 'Example', 'default': True}]}
        self.new = dict(self.base, version='0.1.2')
        self.write_lists()
        self.write_bundle('0.1.2')

    def tearDown(self): self.tmp.cleanup()
    def write_lists(self):
        self.bl.write_text(json.dumps(self.base), encoding='utf-8')
        self.rl.write_text(json.dumps(self.new), encoding='utf-8')
    def write_bundle(self, version):
        with ZipFile(self.bundle, 'w') as z:
            z.writestr('META-INF/MANIFEST.MF', f'Manifest-Version: 1.0\nVersion: {version}\n\n')
    def run_verify(self):
        return m.verify('0.1.2', self.bp, self.bl, self.rp, self.rl, self.bundle)

    def test_success(self):
        out = self.run_verify()
        self.assertEqual((out['release_version'], out['patch_count']), ('0.1.2', 1))
        self.assertEqual(len(out['bundle_sha256']), 64)

    def test_baseline_mismatch(self):
        self.base['version'] = '0.1.0'
        self.write_lists()
        with self.assertRaisesRegex(ValueError, 'Baseline version'): self.run_verify()

    def test_release_properties_mismatch(self):
        self.rp.write_text('version = 0.1.3\n', encoding='utf-8')
        with self.assertRaisesRegex(ValueError, 'Prepared source'): self.run_verify()

    def test_release_list_mismatch(self):
        self.new['version'] = '0.1.3'
        self.write_lists()
        with self.assertRaisesRegex(ValueError, 'patch-list version'): self.run_verify()

    def test_nonversion_metadata_difference(self):
        self.new['patches'] = [{'name': 'Example', 'default': False}]
        self.write_lists()
        with self.assertRaisesRegex(ValueError, 'content changed'): self.run_verify()

    def test_missing_or_duplicate_version(self):
        for value in ('', 'version=0.1.2\nversion=0.1.2\n'):
            self.rp.write_text(value, encoding='utf-8')
            with self.assertRaisesRegex(ValueError, 'exactly one'): self.run_verify()

    def test_bad_manifest(self):
        self.write_bundle('0.1.0')
        with self.assertRaisesRegex(ValueError, 'manifest'): self.run_verify()

    def test_wrong_name(self):
        with self.assertRaisesRegex(ValueError, 'filename'):
            m.verify('0.1.2', self.bp, self.bl, self.rp, self.rl, self.root / 'other.mpp')

    def test_not_newer(self):
        self.bp.write_text('version=0.1.2\n', encoding='utf-8')
        self.base['version'] = '0.1.2'
        self.write_lists()
        with self.assertRaisesRegex(ValueError, 'newer'): self.run_verify()

    def test_duplicate_json_key(self):
        self.rl.write_text('{"version":"0.1.2","version":"0.1.2","patches":[{}]}', encoding='utf-8')
        with self.assertRaisesRegex(ValueError, 'duplicate key'): self.run_verify()

    def test_empty_list_rejected(self):
        self.new['patches'] = []
        self.write_lists()
        with self.assertRaisesRegex(ValueError, 'must not be empty'): self.run_verify()

    def test_invalid_zip_rejected(self):
        self.bundle.write_bytes(b'not a bundle')
        with self.assertRaises(BadZipFile): self.run_verify()


if __name__ == '__main__': unittest.main()

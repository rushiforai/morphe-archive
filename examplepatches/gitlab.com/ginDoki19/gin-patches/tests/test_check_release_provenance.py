import importlib.util
import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / 'tools'))
spec = importlib.util.spec_from_file_location('check_release_provenance', ROOT / 'tools' / 'check_release_provenance.py')
m = importlib.util.module_from_spec(spec)
spec.loader.exec_module(m)


class ProvenanceTests(unittest.TestCase):
    def git(self, *args):
        return subprocess.check_output(['git', '-C', str(self.repo), *args], stderr=subprocess.PIPE).decode().strip()
    def write(self, filename, content):
        (self.repo / filename).write_text(content, encoding='utf-8')
    def commit(self, msg):
        self.git('add', '-A'); self.git('commit', '-qm', msg)
        return self.git('rev-parse', 'HEAD')
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.repo = Path(self.tmp.name) / 'repo'; self.repo.mkdir()
        self.git('init', '-q'); self.git('config', 'user.name', 'Test'); self.git('config', 'user.email', 'test@example.invalid')
        self.write('gradle.properties', 'version = 0.1.1\nother = true\n')
        self.base_list = {'version': '0.1.1', 'patches': [{'name': 'Example'}]}
        self.write('patches-list.json', json.dumps(self.base_list))
        self.base = self.commit('baseline')
        self.write('gradle.properties', 'version = 0.1.2\nother = true\n')
        self.write('patches-list.json', json.dumps(dict(self.base_list, version='0.1.2')))
        self.prepared = self.commit('prepare')
        self.bundle = Path(self.tmp.name) / 'patches-0.1.2.mpp'
        with ZipFile(self.bundle, 'w') as z:
            z.writestr('META-INF/MANIFEST.MF', 'Manifest-Version: 1.0\nVersion: 0.1.2\n\n')
    def tearDown(self): self.tmp.cleanup()
    def run_check(self): return m.check(self.repo, self.base, self.prepared, '0.1.2', self.bundle)
    def test_valid_proposal(self):
        result = self.run_check()
        self.assertEqual(result['prepared_commit'], self.prepared)
        self.assertEqual(len(result['bundle_sha256']), 64)
        self.assertIn('not that this bundle was built', result['limitation'])
    def test_wrong_parent(self):
        with self.assertRaisesRegex(ValueError, 'sole parent'):
            m.check(self.repo, self.prepared, self.base, '0.1.2', self.bundle)
    def test_additional_file_rejected(self):
        self.git('reset', '--soft', self.base)
        self.write('extra.txt', 'unexpected')
        self.prepared = self.commit('bad')
        with self.assertRaisesRegex(ValueError, 'exactly the two'): self.run_check()
    def test_other_property_change_rejected(self):
        self.git('reset', '--soft', self.base)
        self.write('gradle.properties', 'version = 0.1.2\nother = false\n')
        self.prepared = self.commit('bad')
        with self.assertRaisesRegex(ValueError, 'beyond the version'): self.run_check()
    def test_changed_patch_rejected(self):
        self.git('reset', '--soft', self.base)
        self.write('patches-list.json', json.dumps({'version': '0.1.2', 'patches': [{'name': 'Changed'}]}))
        self.prepared = self.commit('bad')
        with self.assertRaisesRegex(ValueError, 'content changed'): self.run_check()
    def test_wrong_bundle_rejected(self):
        with ZipFile(self.bundle, 'w') as z:
            z.writestr('META-INF/MANIFEST.MF', 'Manifest-Version: 1.0\nVersion: 0.1.1\n\n')
        with self.assertRaisesRegex(ValueError, 'manifest'): self.run_check()
    def test_missing_commit_rejected(self):
        with self.assertRaisesRegex(ValueError, 'Git command failed'):
            m.check(self.repo, self.base, 'missing-branch', '0.1.2', self.bundle)


if __name__ == '__main__': unittest.main()

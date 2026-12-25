import copy
import importlib.util
import json
from pathlib import Path
import sys
import tempfile
import unittest
from unittest.mock import patch
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / 'tools'))
spec = importlib.util.spec_from_file_location('rehearse_release', ROOT / 'tools' / 'rehearse_release.py')
m = importlib.util.module_from_spec(spec)
spec.loader.exec_module(m)
SHA = 'a' * 40
MAIN = 'b' * 40
PLAN = {'next_version': '0.1.2', 'tag_already_exists': False, 'head': SHA, 'base_tag': 'v0.1.1'}
LIVE = {'main_head': MAIN, 'metadata': {'version': '0.1.1', 'download_url': 'https://example.invalid/old'},
        'tag': {'status': 'absent'}, 'release': {'status': 'absent'}, 'package': {'status': 'absent'}}


class Result:
    returncode = 0


class RehearsalTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.path = Path(self.tmp.name) / 'patches-0.1.2.mpp'
        with ZipFile(self.path, 'w') as z:
            z.writestr('META-INF/MANIFEST.MF', 'Manifest-Version: 1.0\nVersion: 0.1.2\n\n')
        self.plan = copy.deepcopy(PLAN)
        self.live = copy.deepcopy(LIVE)
        self.a = patch.object(m.plan_release, 'make_plan', side_effect=lambda ref: self.plan)
        self.b = patch.object(m.inspect_gitlab_release, 'inspect', side_effect=lambda version: self.live)
        self.c = patch.object(m.plan_release, 'git', return_value=Result())
        for p in (self.a, self.b, self.c): p.start()

    def tearDown(self):
        for p in (self.a, self.b, self.c): p.stop()
        self.tmp.cleanup()

    def test_rehearsal_labels_hypothesis_and_actual_main(self):
        x = m.rehearse(self.path)
        self.assertEqual(x['mode'], 'rehearsal-only')
        self.assertEqual(x['actual_main_head_observed'], MAIN)
        self.assertEqual(x['preview_commit'], SHA)
        self.assertIn('hypothesis', x)
        self.assertTrue(x['hypothetical_actions'][-1].startswith('update metadata last'))

    def test_baseline_mismatch_stops(self):
        self.live['metadata']['version'] = '0.1.0'
        with self.assertRaisesRegex(ValueError, 'base tag'):
            m.rehearse(self.path)

    def test_main_not_ancestor_stops(self):
        self.c.stop()
        with patch.object(m.plan_release, 'git', return_value=type('R', (), {'returncode': 1})()):
            with self.assertRaisesRegex(ValueError, 'ancestor'):
                m.rehearse(self.path)
        self.c.start()

    def test_wrong_bundle_filename_stops(self):
        with self.assertRaisesRegex(ValueError, 'filename'):
            m.rehearse(self.path.with_name('patches-0.1.3.mpp'))

    def test_wrong_manifest_stops(self):
        with ZipFile(self.path, 'w') as z:
            z.writestr('META-INF/MANIFEST.MF', 'Manifest-Version: 1.0\nVersion: 0.1.1\n\n')
        with self.assertRaisesRegex(ValueError, 'manifest'):
            m.rehearse(self.path)

    def test_no_version_and_conflict_stop(self):
        self.plan['next_version'] = None
        with self.assertRaisesRegex(ValueError, 'No version'):
            m.rehearse(self.path)
        self.plan['next_version'] = '0.1.2'
        self.plan['tag_already_exists'] = True
        with self.assertRaisesRegex(ValueError, 'already exists'):
            m.rehearse(self.path)

    def test_existing_different_package_stops(self):
        self.live['package'] = {'status': 'present', 'sha256': 'f' * 64}
        with self.assertRaisesRegex(ValueError, 'package differs'):
            m.rehearse(self.path)

    def test_existing_release_missing_named_asset_stops(self):
        self.live['release'] = {'status': 'present', 'commit': SHA, 'asset_links': []}
        with self.assertRaisesRegex(ValueError, 'matching asset'):
            m.rehearse(self.path)


if __name__ == '__main__':
    unittest.main()

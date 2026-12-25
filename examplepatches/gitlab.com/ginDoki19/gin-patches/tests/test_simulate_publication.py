import copy
import importlib.util
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location('simulate_publication', ROOT / 'tools' / 'simulate_publication.py')
mod = importlib.util.module_from_spec(spec)
spec.loader.exec_module(mod)

SHA = 'a' * 40
DIGEST = 'b' * 64
URL = 'https://gitlab.com/api/v4/projects/1/packages/generic/gin-patches/0.1.2/patches-0.1.2.mpp'
BASE = {'version': '0.1.2', 'commit': SHA, 'main_head': SHA,
        'bundle_sha256': DIGEST, 'package_url': URL,
        'pipeline_succeeded': True, 'release_trigger_approved': True,
        'package': {'status': 'absent'}, 'tag': {'status': 'absent'},
        'release': {'status': 'absent'}, 'metadata': {'status': 'present', 'version': '0.1.1'}}


class PublishSimulationTests(unittest.TestCase):
    def setUp(self):
        self.s = copy.deepcopy(BASE)

    def matching_resources(self):
        self.s['package'] = {'status': 'present', 'sha256': DIGEST}
        self.s['tag'] = {'status': 'present', 'commit': SHA}
        self.s['release'] = {'status': 'present', 'commit': SHA, 'package_url': URL}

    def test_new_release_metadata_last(self):
        a = mod.simulate(self.s)['actions']
        self.assertEqual(len(a), 4)
        self.assertTrue(a[0].startswith('upload'))
        self.assertTrue(a[-1].startswith('update metadata last'))

    def test_safe_retry_matching_package_and_tag(self):
        self.s['package'] = {'status': 'present', 'sha256': DIGEST}
        self.s['tag'] = {'status': 'present', 'commit': SHA}
        a = mod.simulate(self.s)['actions']
        self.assertEqual(a[:2], ['reuse matching package', 'reuse matching tag'])
        self.assertTrue(a[2].startswith('create release'))

    def test_complete_retry_is_noop(self):
        self.matching_resources()
        self.s['metadata'] = {'status': 'present', 'version': '0.1.2', 'package_url': URL}
        self.assertTrue(all('reuse' in a or 'already' in a for a in mod.simulate(self.s)['actions']))

    def test_different_package_rejected(self):
        self.s['package'] = {'status': 'present', 'sha256': 'c' * 64}
        with self.assertRaisesRegex(ValueError, 'package differs'):
            mod.simulate(self.s)

    def test_unknown_package_hash_rejected(self):
        self.s['package'] = {'status': 'present'}
        with self.assertRaisesRegex(ValueError, 'hash is unknown'):
            mod.simulate(self.s)

    def test_different_tag_rejected(self):
        self.s['tag'] = {'status': 'present', 'commit': 'c' * 40}
        with self.assertRaisesRegex(ValueError, 'tag points'):
            mod.simulate(self.s)

    def test_existing_release_requires_tag(self):
        self.s['release'] = {'status': 'present', 'commit': SHA, 'package_url': URL}
        with self.assertRaisesRegex(ValueError, 'matching tag'):
            mod.simulate(self.s)

    def test_conflicting_release_rejected(self):
        self.matching_resources()
        self.s['release']['package_url'] = URL + '-wrong'
        with self.assertRaisesRegex(ValueError, 'release differs'):
            mod.simulate(self.s)

    def test_metadata_never_rolls_back(self):
        self.s['metadata']['version'] = '0.2.0'
        with self.assertRaisesRegex(ValueError, 'newer'):
            mod.simulate(self.s)

    def test_metadata_cannot_point_at_incomplete_release(self):
        self.s['metadata'] = {'status': 'present', 'version': '0.1.2', 'package_url': URL}
        with self.assertRaisesRegex(ValueError, 'incomplete'):
            mod.simulate(self.s)

    def test_metadata_url_conflict_rejected(self):
        self.matching_resources()
        self.s['metadata'] = {'status': 'present', 'version': '0.1.2', 'package_url': URL + '-wrong'}
        with self.assertRaisesRegex(ValueError, 'metadata URL'):
            mod.simulate(self.s)

    def test_main_moved_rejected(self):
        self.s['main_head'] = 'c' * 40
        with self.assertRaisesRegex(ValueError, 'main has moved'):
            mod.simulate(self.s)

    def test_build_and_trigger_required(self):
        for key in ('pipeline_succeeded', 'release_trigger_approved'):
            scenario = copy.deepcopy(self.s)
            scenario[key] = False
            with self.assertRaises(ValueError):
                mod.simulate(scenario)

    def test_unverified_or_missing_observation_fails(self):
        for value in ({'status': 'unknown'}, {}, None):
            self.s['package'] = value
            with self.assertRaises(ValueError):
                mod.simulate(self.s)

    def test_url_and_version_validation(self):
        self.s['package_url'] = URL + '?token=secret'
        with self.assertRaisesRegex(ValueError, 'package URL'):
            mod.simulate(self.s)
        self.s['package_url'] = URL
        self.s['version'] = '0.1.2-dev.1'
        with self.assertRaisesRegex(ValueError, 'stable'):
            mod.simulate(self.s)


if __name__ == '__main__':
    unittest.main()

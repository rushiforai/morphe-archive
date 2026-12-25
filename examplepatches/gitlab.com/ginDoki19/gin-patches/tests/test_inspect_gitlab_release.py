import hashlib
import importlib.util
import json
from pathlib import Path
import unittest
from unittest.mock import patch

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location('inspect_gitlab_release', ROOT / 'tools' / 'inspect_gitlab_release.py')
m = importlib.util.module_from_spec(spec)
spec.loader.exec_module(m)
SHA = 'a' * 40
PROJECT = {'id': 89958166, 'path_with_namespace': 'ginDoki19/gin-patches', 'visibility': 'public'}


class InspectorTests(unittest.TestCase):
    def setUp(self):
        self.observations = {
            m.API: PROJECT,
            m.API + '/repository/branches/main': {'commit': {'id': SHA}},
            m.METADATA: {'version': '0.1.1', 'download_url': 'https://example.invalid/bundle'},
            m.API + '/repository/tags/v0.1.1': {'name': 'v0.1.1', 'commit': {'id': SHA}},
            m.API + '/releases/v0.1.1': {'tag_name': 'v0.1.1', 'commit': {'id': SHA},
                                      'assets': {'links': [{'name': 'bundle', 'url': 'https://example.invalid/bundle'}]}},
        }
        self.package = m.API + '/packages/generic/gin-patches/0.1.1/patches-0.1.1.mpp'

    def fake_json(self, url, absent_ok=False):
        value = self.observations.get(url)
        if value is None and not absent_ok:
            raise ValueError('missing mandatory response')
        return value

    def fake_fetch(self, url, absent_ok=False):
        self.assertEqual(url, self.package)
        return b'example bundle'

    def run_inspect(self, version='0.1.1'):
        with patch.object(m, 'read_json', side_effect=self.fake_json), patch.object(m, 'fetch', side_effect=self.fake_fetch):
            return m.inspect(version)

    def test_known_release(self):
        x = self.run_inspect()
        self.assertEqual(x['main_head'], SHA)
        self.assertEqual(x['tag']['status'], 'present')
        self.assertEqual(x['release']['status'], 'present')
        self.assertEqual(x['package']['sha256'], hashlib.sha256(b'example bundle').hexdigest())
        self.assertEqual(x['metadata']['version'], '0.1.1')

    def test_missing_optional_resources(self):
        self.observations.pop(m.API + '/repository/tags/v0.1.1')
        self.observations.pop(m.API + '/releases/v0.1.1')
        with patch.object(m, 'read_json', side_effect=self.fake_json), patch.object(m, 'fetch', return_value=None):
            x = m.inspect('0.1.1')
        self.assertEqual(x['tag']['status'], 'absent')
        self.assertEqual(x['release']['status'], 'absent')
        self.assertEqual(x['package']['status'], 'absent')

    def test_project_identity_must_match(self):
        self.observations[m.API] = dict(PROJECT, visibility='private')
        with self.assertRaisesRegex(ValueError, 'identity'):
            self.run_inspect()

    def test_wrong_or_missing_main_hash(self):
        self.observations[m.API + '/repository/branches/main'] = {'commit': {'id': 'bad'}}
        with self.assertRaisesRegex(ValueError, 'main commit'):
            self.run_inspect()

    def test_bad_tag_fails_closed(self):
        self.observations[m.API + '/repository/tags/v0.1.1'] = {'name': 'v0.1.1', 'commit': {}}
        with self.assertRaisesRegex(ValueError, 'Tag response'):
            self.run_inspect()

    def test_bad_release_fails_closed(self):
        self.observations[m.API + '/releases/v0.1.1']['assets'] = {}
        with self.assertRaisesRegex(ValueError, 'Release response'):
            self.run_inspect()

    def test_missing_metadata_fails_closed(self):
        self.observations[m.METADATA] = {'version': '0.1.1'}
        with self.assertRaisesRegex(ValueError, 'metadata'):
            self.run_inspect()

    def test_bad_version_rejected(self):
        for version in ('0.1.1-dev.1', '../main', 'v0.1.1', '01.1.1'):
            with self.assertRaises(ValueError):
                m.inspect(version)

    def test_fetch_only_404_can_mean_absent(self):
        from urllib.error import HTTPError
        with patch.object(m, 'urlopen', side_effect=HTTPError('https://example.invalid', 404, 'not found', {}, None)):
            self.assertIsNone(m.fetch('https://example.invalid', absent_ok=True))
            with self.assertRaises(ValueError):
                m.fetch('https://example.invalid')
        with patch.object(m, 'urlopen', side_effect=HTTPError('https://example.invalid', 403, 'forbidden', {}, None)):
            with self.assertRaises(ValueError):
                m.fetch('https://example.invalid', absent_ok=True)


if __name__ == '__main__':
    unittest.main()

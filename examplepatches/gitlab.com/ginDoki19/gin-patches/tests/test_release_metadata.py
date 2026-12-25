import importlib.util
import tempfile
import unittest
from pathlib import Path
from zipfile import ZipFile

spec = importlib.util.spec_from_file_location('metadata', Path(__file__).resolve().parents[1] / 'tools/prepare_release_metadata.py')
metadata = importlib.util.module_from_spec(spec)
spec.loader.exec_module(metadata)


class ReleaseMetadataTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.bundle = Path(self.temp.name) / 'patches-1.2.3-dev.1.mpp'
        self.make_manifest('Manifest-Version: 1.0\r\nVersion: 1.2.3-dev.1\r\n\r\n')
        self.url = 'https://gitlab.com/example/project/-/releases/v1.2.3-dev.1/downloads/patches-1.2.3-dev.1.mpp'

    def make_manifest(self, value):
        with ZipFile(self.bundle, 'w') as z:
            z.writestr('META-INF/MANIFEST.MF', value)

    def run_prepare(self, url=None, notes='Test release', time='2026-01-01T12:00:00+06:00'):
        return metadata.prepare(self.bundle, url or self.url, notes, time)

    def test_valid(self):
        j = self.run_prepare()
        self.assertEqual(j['version'], '1.2.3-dev.1')
        self.assertEqual(j['created_at'], '2026-01-01T06:00:00')
        self.assertEqual(j['signature_download_url'], '')

    def test_generic_package_url(self):
        url = 'https://gitlab.com/api/v4/projects/example%2Fproject/packages/generic/gin-patches/1.2.3-dev.1/patches-1.2.3-dev.1.mpp'
        self.assertEqual(self.run_prepare(url=url)['download_url'], url)
        for bad in (url.replace('/1.2.3-dev.1/', '/1.2.2/'), url + '?private_token=secret'):
            with self.assertRaises(ValueError): self.run_prepare(url=bad)

    def test_utc_timestamp_has_no_suffix(self):
        self.assertEqual(self.run_prepare(time='2026-01-01T00:00:00Z')['created_at'], '2026-01-01T00:00:00')

    def test_wrapped_manifest(self):
        self.make_manifest('Manifest-Version: 1.0\r\nVersion: 1.2.3-\r\n dev.1\r\n\r\n')
        self.assertEqual(self.run_prepare()['version'], '1.2.3-dev.1')

    def test_duplicate_version(self):
        self.make_manifest('Version: 1.2.3\r\nVersion: 1.2.3-dev.1\r\n\r\n')
        with self.assertRaises(ValueError): self.run_prepare()

    def test_bad_filename(self):
        self.make_manifest('Version: 1.2.4\r\n\r\n')
        with self.assertRaises(ValueError): self.run_prepare()

    def test_url_rejected(self):
        for url in ('http://gitlab.com/a/b', self.url + '?token=secret',
                    self.url.replace('gitlab.com', 'gitlab.com.evil.test'),
                    self.url.replace('patches-1.2.3-dev.1.mpp', 'other.mpp'),
                    self.url.replace('/v1.2.3-dev.1/', '/v1.2.2/')):
            with self.subTest(url=url), self.assertRaises(ValueError): self.run_prepare(url=url)

    def test_bad_date_and_empty_notes(self):
        for time, notes in [('2026-01-01', 'notes'), ('nope', 'notes'), ('2026-01-01T00:00:00Z', ' ')]:
            with self.subTest(time=time, notes=notes), self.assertRaises(ValueError): self.run_prepare(time=time, notes=notes)


if __name__ == '__main__':
    unittest.main()

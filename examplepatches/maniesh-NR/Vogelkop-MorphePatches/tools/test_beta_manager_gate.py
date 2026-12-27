import hashlib
import pathlib
import tempfile
import unittest
import zipfile
from test_beta_manager import ENGINE, check_host


class BetaManagerGateTest(unittest.TestCase):
    def test_beta_105_keeps_startup_warnings(self):
        import json
        catalog = pathlib.Path(__file__).resolve().parents[1] / 'patches-list.json'
        patches = json.loads(catalog.read_text())['patches']
        for name in ('Hide broken installation dialog', 'Ignore browser boot failures'):
            patch = next(p for p in patches if p['name'] == name)
            beta = [t['version'] for p in patch['compatiblePackages']
                    if p['packageName'] == 'com.opera.browser.beta'
                    for t in p['targets']]
            self.assertEqual(beta, ['104.0.5262.91143'])

    def test_success_and_negative_controls(self):
        good = [{'type': 'finished', 'failure': None}]
        digest = hashlib.sha256(b'engine').hexdigest()
        with tempfile.TemporaryDirectory() as temp:
            apk = pathlib.Path(temp) / 'test.apk'
            with zipfile.ZipFile(apk, 'w') as z:
                z.writestr(ENGINE, b'engine')
            check_host(good, apk, digest)
            for events in ([], good * 2, [{'type': 'finished', 'failure': 'error'}]):
                with self.assertRaisesRegex(RuntimeError, 'did not finish'):
                    check_host(events, apk, digest)
            with self.assertRaisesRegex(RuntimeError, 'changed'):
                check_host(good, apk, 'wrong')
            with zipfile.ZipFile(apk, 'w') as z:
                z.writestr('lib/arm64-v8a/libdummy.so', b'placeholder')
            with self.assertRaisesRegex(RuntimeError, 'lost the required'):
                check_host(good, apk, digest)


if __name__ == '__main__':
    unittest.main()

import json
from pathlib import Path
import subprocess
import tempfile
import unittest
from unittest.mock import patch
import zipfile

import anchor_coverage as ac
from repo_paths import ROOT, filtered, inventory_path
from sync_ssot import check_ssot
from rea_verify_apks import verify_coverage


class AuditTests(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        self.app = {'slug': 'demo', 'packageName': 'a.b', 'activeBaseline': {
            'versionName': '1', 'versionCode': 1, 'baseApkSha256': 'abc'},
            'patchRegistry': {'declaredStableVersions': ['1'], 'patchCount': 1}}
        self.catalog = {'patches': [{'name': 'A', 'default': True, 'compatiblePackages': [
            {'packageName': 'a.b', 'targets': [{'version': '1'}]}]}]}

    def test_inventory_order_and_no_override_fallback(self):
        for folder in ['engineering/omega', 'research/reports', 'rea']:
            path = self.root / folder / 'APK_INVENTORY.json'
            path.parent.mkdir(parents=True)
            path.touch()
            self.assertEqual(inventory_path(root=self.root), path)
        self.assertEqual(inventory_path('missing.json', self.root), self.root / 'missing.json')

    def test_real_dexdump_lines_ignore_strings_and_extension_calls(self):
        call = b'04b1f8: 7701 bd01 2700 |0000: invoke-static/range {v39}, Lapp/zaxor/extension/X;.install:(I)V // method@01bd'
        lines = [b'00: |[0123] com.example.Host.open:()V', call, call,
                 b'01: |0001: const-string v1, "Lapp/zaxor/extension/X;.install:(I)V"',
                 b'02: |[0200] app.zaxor.extension.X.run:()V', call]
        key = 'com.example.Host.open:()V -> Lapp/zaxor/extension/X;.install:(I)V'
        self.assertEqual(list(ac.sites(lines)), [key, key])
        self.assertTrue(ac.compare({key: 2}, {key: 1, 'wrong caller': 2}))
        with self.assertRaises(ValueError):
            ac.compare({}, {})

    def test_successful_cli_can_still_fail(self):
        apk = self.root / 'out.apk'
        apk.write_bytes(b'fixture')
        contract = self.root / 'contract.json'
        contract.write_text(json.dumps({'a.b': {'referenceVersion': '1', 'requiredPatches': ['A'], 'sites': {'hook': 1}}}))
        report = dict(success=True, packageName='a.b', packageVersion='1', appliedPatches=['A'])
        with patch.object(ac, 'scan', return_value={'hook': 1}) as scan:
            def check(**kwargs):
                return ac.check(self.app, apk, report, 'dexdump', contract, **kwargs)['status']
            self.assertEqual(check(), 'PASS')
            self.assertEqual(check(required=['B']), 'FAIL')
            self.assertEqual(check(log='PROBE if ChatHeadsPatch:765 visToggle present=false'), 'FAIL')
            scan.return_value = {}
            self.assertEqual(check(), 'FAIL')
            report['packageVersion'] = '2'
            with self.assertRaisesRegex(ValueError, 'mismatch'):
                check()

    def test_probe_formats(self):
        log = 'MISS CallMuteBinding:81\nPROBE matchAll A:1 n=0\nPROBE methodOrNull B:1 x found=false\nPROBE returnVoid a/b n=0\nPROBE returnVoid c n=10'
        self.assertEqual(len(ac.probe_errors(log)), 4)

    def test_stale_pipeline_cannot_pass(self):
        folder = self.root / 'reports'
        folder.mkdir()
        for suffix in ['-summary.json', '-morphe.json', '.log']:
            (folder / ('demo-standard' + suffix)).write_text('{}')
        with self.assertRaisesRegex(ValueError, 'Stale'):
            verify_coverage(self.app, self.root, 'standard', 'wrong', None, None)

    def test_ssot_drift_and_pin(self):
        ssot = {'apps': [self.app], 'summary': {'totalApps': 1, 'totalPatches': 1}}
        self.assertFalse(check_ssot(ssot, self.catalog))
        before = ac.target_digest(self.app, self.catalog['patches'])
        self.app['activeBaseline']['versionCode'] += 1
        self.assertNotEqual(before, ac.target_digest(self.app, self.catalog['patches']))
        self.app['patchRegistry']['patchCount'] += 1
        self.assertTrue(check_ssot(ssot, self.catalog))
        self.assertTrue(check_ssot(ssot, self.catalog, {'a.b'}))

    def test_shared_patch_keeps_non_excluded_package(self):
        patches = self.catalog['patches']
        patches[0]['compatiblePackages'].append({'packageName': 'com.booking'})
        result = filtered(patches, {'com.booking'})
        self.assertEqual(len(result[0]['compatiblePackages']), 1)
        self.assertEqual(len(patches[0]['compatiblePackages']), 2)

    def test_node_offline_filter_and_no_side_effects(self):
        folder = self.root / 'docs/compatibility'
        folder.mkdir(parents=True)
        (self.root / 'patches-list.json').write_text(json.dumps(self.catalog))
        (folder / 'version-sources.json').write_text('{"packageChannels":[{"packageName":"a.b","sourceType":"google-play"}]}')
        snap = folder / 'upstream-version-snapshot.json'
        snap.write_text('{"entries":[{"packageName":"a.b","version":"2"}]}')
        cmd = ['node', str(ROOT / 'scripts/upstream_version_watch.mjs'), '--root', str(self.root), '--offline', '--strict']
        for extra in [[], ['--exclude-packages', 'a.b'], ['--update-snapshot']]:
            self.assertNotEqual(subprocess.run(cmd + extra, cwd=self.root, capture_output=True).returncode, 0)
        self.assertEqual(json.loads(snap.read_bytes())['entries'][0]['version'], '2')
        snap.write_text('{"entries":[{"packageName":"a.b","version":"1"}]}')
        self.assertEqual(subprocess.run(cmd, cwd=self.root, capture_output=True).returncode, 0)

    def test_missing_upstream_source_fails_even_with_another_success(self):
        folder = self.root / 'docs/compatibility'
        folder.mkdir(parents=True)
        self.catalog['patches'][0]['compatiblePackages'].append({'packageName': 'x.y'})
        (self.root / 'patches-list.json').write_text(json.dumps(self.catalog))
        (folder / 'version-sources.json').write_text('{"packageChannels":[{"packageName":"a.b","sourceType":"google-play"}]}')
        (folder / 'upstream-version-snapshot.json').write_text('{"entries":[{"packageName":"a.b","version":"1"}]}')
        cmd = ['node', str(ROOT / 'scripts/upstream_version_watch.mjs'), '--root', str(self.root), '--offline']
        self.assertEqual(subprocess.run(cmd, capture_output=True).returncode, 1)
        self.assertEqual(subprocess.run(cmd + ['--exclude-packages', 'x.y'], capture_output=True).returncode, 0)

    def test_no_dex(self):
        apk = self.root / 'no-dex.apk'
        with zipfile.ZipFile(apk, 'w') as z:
            z.writestr('assets/classes.dex', 'fake')
        with self.assertRaisesRegex(ValueError, 'DEX'):
            ac.scan(apk, 'unused')


if __name__ == '__main__':
    unittest.main()

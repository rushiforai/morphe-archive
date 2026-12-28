"""Offline regression fixtures. No vendor APKs, credentials or network required."""
import contextlib
import hashlib
import io
import json
from pathlib import Path
import struct
import tempfile
import unittest
from unittest.mock import patch
import warnings
import xml.etree.ElementTree as ET
import zipfile

from check_beta_startup import BETA, ENGINE, REPATCH, VERSION
from check_opera import ROOT, check, main, selection
from check_snapshot_catalog import index


class PreflightTest(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.apk = Path(tmp.name) / 'private-name.apk'
        self.catalog = json.loads((ROOT / 'patches-list.json').read_bytes())
        self.root = ET.Element('manifest', package=BETA, versionName=VERSION, versionCode='1910506306')
        self.app = ET.SubElement(self.root, 'application', multiArch='true', use32bitAbi='true',
                                 extractNativeLibs='false')

    def fixture(self, engine=b'engine', compression=zipfile.ZIP_STORED, offset=0):
        with zipfile.ZipFile(self.apk, 'w') as z:
            z.writestr('AndroidManifest.xml', b'mocked')
            z.writestr('classes.dex', b'dex')
            z.writestr('resources.arsc', b'arsc')
            if engine is not None:
                entry = zipfile.ZipInfo(ENGINE)
                size = 16384 - z.fp.tell() - 30 - len(ENGINE) - 4 + offset
                entry.extra = struct.pack('<HH', 0xffff, size) + bytes(size)
                z.writestr(entry, engine, compression)

    def report(self, **kwargs):
        with patch('check_manager_apk.decode', return_value=self.root), \
                patch('check_beta_startup.ENGINE_SHA', hashlib.sha256(b'engine').hexdigest()):
            return check(self.apk, self.catalog, **kwargs)

    def test_static_only(self):
        self.fixture()
        r = self.report()
        self.assertEqual((r['status'], r['device'], r['launch'], r['signature']),
                         ('static_checks_passed', 'untested', 'untested', 'unchecked'))
        self.assertEqual((r['artifact'], r['catalog_input']), ('APK', 'APKM'))
        self.assertIsNone(r['requested'])
        r = self.report(defaults=True, patches=['Hide VPN Pro banners'],
                        device=('arm64-v8a', 'armeabi-v7a', '36'))
        self.assertEqual((len(r['defaults']), len(r['optional']), len(r['requested'])), (7, 10, 8))
        self.assertEqual(r['status'], 'static_checks_passed')
        self.assertEqual(r['launch'], 'untested')

    def test_stripped_altered_compressed_and_misaligned(self):
        for args, issue in [((None,), 'Missing ARMv7'), ((b'other',), 'differs'),
                            ((b'engine', zipfile.ZIP_DEFLATED), 'uncompressed'),
                            ((b'engine', zipfile.ZIP_STORED, -1), 'alignment')]:
            with self.subTest(args=args):
                self.fixture(*args)
                r = self.report()
                self.assertEqual(r['status'], 'blocked')
                self.assertIn(issue, r['issues'][0])
                self.assertIn(REPATCH, r['actions'])

    def test_device_block_does_not_blame_stripping(self):
        self.fixture()
        r = self.report(device=('arm64-v8a', '', '36'))
        self.assertEqual(r['status'], 'blocked')
        self.assertIn('Changing the stripping setting cannot add it.', r['issues'][0])
        self.assertNotIn(REPATCH, r['actions'])
        for row in [('', '', ''), ('arm64-v8a', 'armeabi-v7a', '28'), ('x86_64', 'armeabi-v7a', '36')]:
            self.assertEqual(self.report(device=row)['status'], 'blocked')

    def test_wrong_flags_version_or_split(self):
        self.fixture()
        for element, key, value in [(self.app, 'multiArch', 'false'), (self.root, 'versionCode', '1'),
                                    (self.root, 'requiredSplitTypes', 'base__density'),
                                    (self.root, 'split', 'config.en'), (self.root, 'versionName', '999.0')]:
            with patch.dict(element.attrib, {key: value}):
                self.assertEqual(self.report()['status'], 'blocked')

    def test_duplicate_entries(self):
        self.fixture()
        with warnings.catch_warnings(), zipfile.ZipFile(self.apk, 'a') as z:
            warnings.simplefilter('ignore', UserWarning)
            z.writestr('classes.dex', b'two')
        self.assertEqual(self.report()['status'], 'blocked')

    def test_unsupported_patch_and_opt_in_only(self):
        self.fixture()
        r = self.report(patches=['External download manager'])
        self.assertEqual(r['status'], 'blocked')
        self.assertEqual(r['unavailable'], ['External download manager'])
        r = self.report(patches=['Hide VPN Pro banners'])
        self.assertEqual(r['requested'], ['Hide VPN Pro banners'])
        self.assertEqual(r['status'], 'static_checks_passed')

    def test_same_name_separate_inputs_and_mini_limit(self):
        for pkg, v in [('com.opera.gx', '3.3.19'), ('com.opera.browser', '105.1.5290.92006')]:
            r = selection(self.catalog, pkg, v, True, [])
            self.assertEqual(r['defaults'].count('Remove sponsored Speed Dial'), 1)
        r = selection(self.catalog, 'com.opera.mini.native', '99.9.2254.3456', True, [])
        self.assertEqual(r['defaults'] + r['optional'],
                         ['Remove ad & tracking permissions', 'Limit Mini measurement endpoints'])

    def test_duplicate_selection(self):
        self.fixture()
        r = self.report(defaults=True, patches=['Startup diagnostics'])
        self.assertEqual(r['status'], 'blocked')
        self.assertIn('Duplicate patch selection.', r['issues'])

    def test_missing_catalog(self):
        with patch('check_opera.ROOT', self.apk.parent), contextlib.redirect_stdout(io.StringIO()) as out:
            self.assertEqual(main([str(self.apk), '--json']), 1)
        self.assertEqual(json.loads(out.getvalue())['status'], 'blocked')

    def test_stock_review(self):
        self.fixture()
        self.root.attrib.update(package='com.opera.gx', versionName='3.3.19')
        snapshot = json.loads((ROOT / 'evidence/stock-1.5/gx.json').read_bytes())[0]
        with patch('check_opera.inspect', return_value=snapshot):
            self.assertEqual(self.report()['status'], 'static_checks_passed')
            snapshot['sha256'] = '0' * 64
            self.assertEqual(self.report()['status'], 'review')

    def test_bad_input_json_and_text(self):
        for member in ['AndroidManifest.xml', 'base.apk']:
            with zipfile.ZipFile(self.apk, 'w') as z:
                z.writestr(member, b'bad')
            stream = io.StringIO()
            with contextlib.redirect_stdout(stream):
                self.assertEqual(main([str(self.apk), '--json']), 1)
            self.assertEqual(json.loads(stream.getvalue())['status'], 'blocked')
            self.assertNotIn(self.apk.name, stream.getvalue())
        self.apk.write_bytes(b'broken')
        with contextlib.redirect_stdout(io.StringIO()) as stream:
            self.assertEqual(main([str(self.apk)]), 1)
        self.assertIn('Unreadable APK', stream.getvalue())

    def test_v161_catalog_parity(self):
        # Canonical patches array at f3f175d57fe9d44e84dfcb90f4e3951274bbab23.
        self.assertEqual(len(index(self.catalog)), 28)
        data = json.dumps(self.catalog['patches'], sort_keys=True, separators=(',', ':')).encode()
        self.assertEqual(hashlib.sha256(data).hexdigest(),
                         '01813a5cd89944dfa6a3673595e0936a5b8c8770a17f53ae91b0710f20532f6f')

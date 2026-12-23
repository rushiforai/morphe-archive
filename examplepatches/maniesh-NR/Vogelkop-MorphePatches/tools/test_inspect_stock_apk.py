#!/usr/bin/env python3
"""Exercise the actual read-only APK scanner against synthetic ZIP/DEX inputs."""
import gzip
import json
import struct
import tempfile
import unittest
import zipfile
from pathlib import Path
from inspect_stock_apk import EXACT, dex_strings, inspect


def dex_fixture(strings):
    start = 112 + 4 * len(strings)
    buf = bytearray(start)
    buf[:8] = b'dex\n035\0'
    struct.pack_into('<II', buf, 36, 112, 0x12345678)
    struct.pack_into('<II', buf, 56, len(strings), 112)
    for index, string in enumerate(strings):
        raw = string.encode('ascii')
        assert len(raw) < 128
        struct.pack_into('<I', buf, 112 + 4 * index, len(buf))
        buf.extend(bytes([len(raw)]) + raw + b'\0')
    struct.pack_into('<I', buf, 32, len(buf))
    return bytes(buf)


class ScannerTests(unittest.TestCase):
    def test_exact_strings(self):
        self.assertEqual(list(dex_strings(dex_fixture([EXACT[0], 'unrelated']))), [EXACT[0].encode(), b'unrelated'])

    def test_truncated_dex_rejected(self):
        with self.assertRaises(ValueError):
            list(dex_strings(dex_fixture(['abc'])[:-1]))

    def test_invalid_offset_rejected(self):
        dex = bytearray(dex_fixture(['abc']))
        struct.pack_into('<I', dex, 112, len(dex))
        with self.assertRaises(ValueError):
            list(dex_strings(dex))

    def test_asset_and_multidex_counts(self):
        with tempfile.TemporaryDirectory() as td:
            path = Path(td) / 'synthetic.apk'
            with zipfile.ZipFile(path, 'w') as z:
                z.writestr('AndroidManifest.xml', b'fixture')
                z.writestr('classes.dex', dex_fixture([EXACT[0], 'https://app-measurement.com/a']))
                z.writestr('classes2.dex', dex_fixture([EXACT[0] + ' WHERE 0', EXACT[1]]))
                z.writestr('assets/abp_files/op/a', gzip.compress(b'WHITE.PLAIN'))
                z.writestr('assets/abp_files/op/b', gzip.compress(b'WHITE.PLAIN BLACK'))
                z.writestr('assets/preloadedTopSites/topSites.json', json.dumps([{'url': 'https://example.com'}, {'url': 'https://operagx.gg/sponsor'}, {'url': 'https://example.com', 'realUrl': 'https://sponsor.example'}]))
                z.writestr('lib/arm64-v8a/libtest.so', b'fixture')
            result = inspect(path)
            self.assertEqual(result['dex_count'], 2)
            self.assertEqual(result['exact_string_pool_hits'][EXACT[0]], 1)
            self.assertEqual(result['exact_string_pool_hits'][EXACT[1]], 1)
            self.assertEqual(result['tracker_string_pool_hits']['app-measurement.com'], 1)
            self.assertEqual(result['pure_allow_candidates'], 1)
            self.assertEqual(result['gx_sponsored_candidates'], 2)
            self.assertEqual(result['native_abis'], ['arm64-v8a'])
            self.assertFalse(result['resource_errors'])

    def test_no_dex_rejected(self):
        with tempfile.TemporaryDirectory() as td:
            path = Path(td) / 'synthetic.apk'
            with zipfile.ZipFile(path, 'w') as z:
                z.writestr('AndroidManifest.xml', b'fixture')
            with self.assertRaises(ValueError):
                inspect(path)


if __name__ == '__main__':
    unittest.main()

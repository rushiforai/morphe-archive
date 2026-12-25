"""Offline Games profile/packed-relocation regressions (stdlib unittest).
Run: python -m unittest discover -s scripts -p 'test_offlinegames_profiles.py'
"""
import importlib.util
import pathlib
import re
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]


def sleb(value):
    out = bytearray()
    while True:
        byte = value & 127
        value >>= 7
        done = (value == 0 and not byte & 64) or (value == -1 and byte & 64)
        out.append(byte if done else byte | 128)
        if done:
            return bytes(out)


class Profiles(unittest.TestCase):
    def test_3171_exact_native_table_and_compatibility(self):
        source = (ROOT / 'patches/src/main/kotlin/app/template/patches/offlinegames/Fingerprints.kt').read_text()
        self.assertIn('AppTarget(version = "3.17.1", versionCodes = mapOf(SupportedAbi.ARM64_V8A to 3483))', source)
        table = re.search(r'"3\.17\.1", "arm64-v8a",(.*?)\n    \),', source, re.S)
        self.assertIsNotNone(table)
        assert table is not None
        actual = re.findall(r'NativeEdit\((\w+)\.name, (0x[0-9A-Fa-f]+), "([0-9a-f ]+)", "([0-9a-f ]+)"(?:, previous = "[0-9a-f ]+")?\)', table[1])
        expected = [
            ('rewardedAdFallback', 0x1B353A8, '00010036', '40000014'),
            ('rewardedAdDownload', 0x1622610, 'fe57bea9', 'c0035fd6'),
            ('houseAdHideCounter', 0x192A90C, 'e1d79f1a', 'e1031f2a'),
            ('houseAdShowClose', 0x192A928, 'e1179f1a', '21008052'),
            ('houseAdCounter', 0x192B128, '081040b9', 'e8031f2a'),
            ('houseAdStoreRedirect', 0x192B03C, 'fe0f1ef8', 'eeffff17'),
            ('startupFirebaseWait', 0x1608C9C, '0a010054', '08000014'),
            ('startupCountryWait', 0x16095D8, '60260036', '33010014'),
            ('startupParallelAds', 0x1609DB8, '75090036', '1f2003d5'),
        ]
        self.assertEqual([(n, int(o, 16), a.replace(' ', ''), b.replace(' ', '')) for n, o, a, b in actual], expected)
        self.assertIn('67_416_280', table[1])
        self.assertIn('73e7217167fc1c192d47c8d358f25bc673dedfc2b8295fa7f1af8c7b17dfe836', table[1])
        self.assertIn('"3.15.3", "arm64-v8a", 90_250_192', source)
        self.assertIn('"3.14.1", "armeabi-v7a", 73_310_748', source)

    def test_3171_native_verifier_rejects_stock(self):
        path = ROOT / 'scripts/verify_offlinegames_3171.py'
        self.assertTrue(path.is_file(), '3.17.1 verifier is missing')
        import os
        fixture = os.environ.get('OFFLINEGAMES_3171_LIBRARY')
        if fixture is None:
            self.skipTest('Set OFFLINEGAMES_3171_LIBRARY to exercise the real native image')
        import sys
        sys.path.insert(0, str(ROOT / 'scripts'))
        from verify_offlinegames_3171 import validate_native
        stock = pathlib.Path(fixture).read_bytes()
        with self.assertRaises(AssertionError):
            validate_native(stock, stock, True)

    def test_3171_verifier_rejects_missing_edit_and_unrelated_mutation(self):
        import os
        fixture = os.environ.get('OFFLINEGAMES_3171_LIBRARY')
        if fixture is None:
            self.skipTest('Set OFFLINEGAMES_3171_LIBRARY for real-image negative tests')
        import sys
        sys.path.insert(0, str(ROOT / 'scripts'))
        from verify_offlinegames_3171 import EDITS, STARTUP, validate_native
        stock = pathlib.Path(fixture).read_bytes()
        patched = bytearray(stock)
        for offset, (_, replacement) in (EDITS | STARTUP).items():
            patched[offset:offset + len(replacement) // 2] = bytes.fromhex(replacement)
        validate_native(stock, bytes(patched), True)
        for label, offset in [('unrelated mutation', 0x100), ('missing selected edit', 0x192A90C)]:
            with self.subTest(label=label):
                broken = patched.copy()
                if offset == 0x100:
                    broken[offset] ^= 1
                else:
                    broken[offset:offset + 4] = stock[offset:offset + 4]
                with self.assertRaises(AssertionError):
                    validate_native(stock, bytes(broken), True)
        with self.assertRaises(AssertionError):
            validate_native(stock, bytes(patched), False)
        with self.assertRaises(AssertionError):
            validate_native(stock[:-1], bytes(patched), True)

    def test_aps2_grouped_addend_is_applied_once_per_group(self):
        path = ROOT / 'scripts/offlinegames_il2cpp.py'
        self.assertTrue(path.is_file(), 'APS2-aware ELF mapper is missing')
        spec = importlib.util.spec_from_file_location('offlinegames_il2cpp', path)
        assert spec is not None and spec.loader is not None
        module = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(module)
        # Group 1: shared offset delta/info/addend; group 2: individual deltas,
        # info, addends (including a negative delta). Group 3 resets addend.
        values = [5, 0x1000, 2, 15, 8, 1027, 0x4000,
                  2, 8, 8, 1027, 4, 16, 1027, -8,
                  1, 3, 8, 1027]
        blob = b'APS2' + b''.join(map(sleb, values))
        self.assertEqual(list(module.decode_aps2(blob)), [
            (0x1008, 1027, 0x4000), (0x1010, 1027, 0x4000),
            (0x1018, 1027, 0x4004), (0x1028, 1027, 0x3ffc), (0x1030, 1027, 0)])
        for bad in (b'', blob[:-1], blob + b'\0', b'APS2' + sleb(1) + sleb(0) + sleb(0) + sleb(0)):
            with self.assertRaises(ValueError):
                list(module.decode_aps2(bad))


if __name__ == '__main__':
    unittest.main()

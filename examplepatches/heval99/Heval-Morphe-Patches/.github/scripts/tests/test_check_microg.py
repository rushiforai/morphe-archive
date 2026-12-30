"""Offline tests for check_microg.py. Run: python -m unittest discover -s .github/scripts/tests -v"""

import io
import struct
import sys
import unittest
import zipfile
from contextlib import redirect_stdout
from pathlib import Path
from unittest import mock

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import check_microg  # noqa: E402

RECORD = {
    "version": "8.0.0-dev.1",
    "vendor": "app.morphe",
    "actions": ["com.google.android.gms.auth.START"],
    "permissions": ["com.google.android.c2dm.permission.RECEIVE"],
    "authorities": [],
}
NEW = ["app.morphe.android.gms", "app.morphe.android.gms.auth.START", "app.morphe.android.c2dm.permission.RECEIVE"]
OLD = [s.replace("app.morphe", "app.revanced") for s in NEW]


def manifest(strings, utf8):
    """The start of a binary AndroidManifest.xml: file header and string pool."""
    offsets, data = [], b""
    for text in strings:
        offsets.append(len(data))
        raw = text.encode("utf-8" if utf8 else "utf-16-le")
        if utf8:
            size = lambda n: bytes([n]) if n < 128 else bytes([0x80 | n >> 8, n & 0xFF])  # noqa: E731
            data += size(len(text)) + size(len(raw)) + raw + b"\0"
        else:
            data += struct.pack("<H", len(text)) + raw + b"\0\0"
    start = 28 + 4 * len(strings)
    pool = struct.pack("<HHI5I", 1, 28, start + len(data), len(strings), 0, 0x100 if utf8 else 0, start, 0)
    pool += struct.pack(f"<{len(strings)}I", *offsets) + data
    return struct.pack("<HHI", 3, 8, 8 + len(pool)) + pool


class ManifestStringsTest(unittest.TestCase):
    def test_reads_both_encodings_and_long_strings(self):
        strings = ["app.morphe.android.gms", "x" * 300, "é"]
        for utf8 in (True, False):
            self.assertEqual(set(strings), check_microg.manifest_strings(manifest(strings, utf8)))

    def test_rejects_a_text_manifest(self):
        with self.assertRaises(ValueError):
            check_microg.manifest_strings(b"<?xml version='1.0'?><manifest package='a.b'/>")


class DifferencesTest(unittest.TestCase):
    def test_same_interface(self):
        self.assertEqual([], check_microg.differences(set(NEW), RECORD))

    def test_renamed_package_is_named(self):
        (problem,) = check_microg.differences(set(OLD), RECORD)
        self.assertIn("app.revanced.android.gms", problem)

    def test_removed_action(self):
        self.assertEqual(
            ["actions: app.morphe.android.gms.auth.START is gone"], check_microg.differences({NEW[0], NEW[2]}, RECORD)
        )


class MainTest(unittest.TestCase):
    def run_main(self, *releases):
        """releases: (channel, version, strings)"""
        apks = {}
        for _, version, strings in releases:
            apks[version] = io.BytesIO()
            with zipfile.ZipFile(apks[version], "w") as apk:
                apk.writestr("AndroidManifest.xml", manifest(strings, True))
        found = [(c, v, {"browser_download_url": v, "size": len(apks[v].getvalue())}) for c, v, _ in releases]
        out = io.StringIO()
        with (
            mock.patch.object(sys, "argv", ["check_microg.py"]),
            mock.patch.object(check_microg, "newest_releases", return_value=found),
            mock.patch.object(check_microg, "RemoteFile", side_effect=lambda url, size: apks[url]),
            mock.patch.object(check_microg.json, "loads", return_value=RECORD),
            redirect_stdout(out),
        ):
            return check_microg.main(), out.getvalue()

    def test_old_stable_release_is_only_reported(self):
        code, out = self.run_main(("prerelease", "8.0.0-dev.2", NEW), ("stable", "7.6.2", OLD))
        self.assertEqual(0, code)
        self.assertIn("older than 8.0.0-dev.1", out)

    def test_a_newer_release_with_another_package_fails(self):
        for channel, version in (("stable", "8.0.0"), ("prerelease", "9.0.0-dev.1")):
            code, out = self.run_main((channel, version, OLD))
            self.assertEqual(1, code)
            self.assertIn("DIFFERENT", out)

    def test_version_order(self):
        order = ["7.6.2", "8.0.0-dev.1", "8.0.0-dev.10", "8.0.0", "10.0.0"]
        self.assertEqual(order, sorted(reversed(order), key=check_microg.version_key))


class RecordTest(unittest.TestCase):
    def test_record_only_holds_names_the_patch_rewrites(self):
        names = check_microg.patch_names(check_microg.PATCH.read_text(encoding="utf-8"))
        record = check_microg.json.loads(check_microg.INTERFACE.read_text(encoding="utf-8"))
        for kind in check_microg.KINDS:
            self.assertTrue(record[kind], kind)
            self.assertLessEqual(set(record[kind]), names[kind], kind)


if __name__ == "__main__":
    unittest.main()

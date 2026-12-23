import gzip
import hashlib
import json
from pathlib import Path
import tempfile
import unittest

from custom_ofa import encode, parse, string
from filter_profile import build


class ProfileTest(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.root = Path(tmp.name)
        self.manifest = self.root / "abp.manifest"
        self.profile = self.root / "profile.json"
        self.out = self.root / "overlay"
        tables = [[(str(i).encode(), b"a"*64) for i in range(n)] for n in (43, 1, 1, 41)]
        self.manifest.write_bytes(encode(tables, [string(k) for k, _ in tables[0]]))
        payload = gzip.compress(b"[default]\nBLACK.PLAIN = ([example.invalid])\nOFA.VERSION = 2\n")
        (self.root / "one.gz").write_bytes(payload)
        self.row = dict(name="Ads", file="one.gz", enabled=True,
                        sha256=hashlib.sha256(payload).hexdigest())

    def test_preview_and_build(self):
        self.profile.write_text(json.dumps([self.row, dict(self.row, name="News", enabled=False, file="missing")]))
        preview = build(self.manifest, self.profile)
        self.assertEqual(preview, {"Ads": self.row["sha256"]})
        self.assertFalse(self.out.exists())
        self.assertEqual(build(self.manifest, self.profile, self.out), preview)
        _, meta = parse((self.out / "assets/op/abp.manifest").read_bytes())
        self.assertIn(string(b"Ads"), meta[-1])
        with self.assertRaises(FileExistsError):
            build(self.manifest, self.profile, self.out)

    def test_invalid_profiles_write_nothing(self):
        for rows in ([dict(self.row, **change)] for change in (
                dict(sha256="0"*64), dict(enabled="false"), dict(enabled=False),
                dict(file="../other"), dict(file="/dev/null"), dict(name="\n"), dict(extra=True))):
            self.profile.write_text(json.dumps(rows))
            with self.assertRaises(ValueError):
                build(self.manifest, self.profile, self.out)
            self.assertFalse(self.out.exists())

    def test_duplicate_names_and_bytes(self):
        for name in (" ads ", "Other"):
            self.profile.write_text(json.dumps([self.row, dict(self.row, name=name)]))
            with self.assertRaises(ValueError):
                build(self.manifest, self.profile, self.out)
            self.assertFalse(self.out.exists())

    def test_duplicate_json_field(self):
        ambiguous = json.dumps([self.row]).replace('{"name"', '{"enabled": false, "name"')
        self.profile.write_text(ambiguous)
        with self.assertRaisesRegex(ValueError, "Duplicate profile field"):
            build(self.manifest, self.profile, self.out)
        self.assertFalse(self.out.exists())

    def test_symlink_outside_profile(self):
        nested = self.root / "nested"
        nested.mkdir()
        (nested / "one.gz").symlink_to(self.root / "one.gz")
        profile = nested / "profile.json"
        profile.write_text(json.dumps([self.row]))
        with self.assertRaisesRegex(ValueError, "inside"):
            build(self.manifest, profile, self.out)
        self.assertFalse(self.out.exists())

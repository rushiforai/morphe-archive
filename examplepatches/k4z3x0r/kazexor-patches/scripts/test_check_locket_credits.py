"""Kiểm thử gói thiếu ghi công và kiểm thử phủ định tên nguồn."""
import json
from pathlib import Path
from tempfile import TemporaryDirectory
import unittest
import warnings
from zipfile import ZipFile

from check_locket_credits import BUNDLE_NOTICES, check, DOCUMENT_CREDITS, LOOKUP_NOTICE, MORPHE_FILES, UPSTREAM_FILES, ROOT


class LocketCreditsTest(unittest.TestCase):
    def setUp(self):
        temp = TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        (self.root / "docs").mkdir()
        for name in ("NOTICE", "README.md", "THIRD_PARTY_NOTICES.md", "docs/UPSTREAM.md",
                     "docs/PROVENANCE.md", "docs/PROVENANCE_AUDIT.md"):
            (self.root / name).write_text("\n".join((*DOCUMENT_CREDITS, LOOKUP_NOTICE)), encoding="utf8")
        app = {"slug": "locket", "historicalAttribution": {"repository": DOCUMENT_CREDITS[0]}}
        (self.root / "docs/provenance-registry.json").write_text(json.dumps({"applications": [app]}))
        self.bundle = self.root / "sample.mpp"
        for name in BUNDLE_NOTICES:
            path = self.root / name
            path.parent.mkdir(parents=True, exist_ok=True)
            if name in MORPHE_FILES or name in UPSTREAM_FILES:
                path.write_bytes((ROOT / name).read_bytes())
            elif not path.exists():
                path.write_text(name, encoding="utf8")
        self.texts = [(self.root / name).read_bytes() for name in MORPHE_FILES]
        with (self.root / "NOTICE").open("ab") as notice:
            notice.write(b"\n".join(self.texts))
        self.pack()

    def pack(self, omit=None, omit_runtime=None):
        with ZipFile(self.bundle, "w") as archive:
            for name in BUNDLE_NOTICES:
                if name != omit:
                    archive.write(self.root / name, "META-INF/" + name)
            for app in ("locket", "zalo", "photos", "netflix"):
                text = b"".join(raw for raw in self.texts if (app, raw) != omit_runtime)
                if app == "photos" and omit_runtime != ("photos", b"Loki Patches by Lokesh Sparrow"):
                    text += b"Loki Patches by Lokesh Sparrow"
                archive.writestr(f"extensions/{app}.mpe", b"dex\n" + text)

    def test_photos_requires_loki_credit(self):
        self.pack(omit_runtime=("photos", b"Loki Patches by Lokesh Sparrow"))
        with self.assertRaisesRegex(ValueError, "Loki Patches"):
            check(self.root, self.bundle)

    def test_upstream_text_required_in_all_four_apps(self):
        for app in ("locket", "zalo", "photos", "netflix"):
            for raw in self.texts:
                self.pack(omit_runtime=(app, raw))
                with self.assertRaisesRegex(ValueError, app + r"\.mpe"):
                    check(self.root, self.bundle)

    def test_reject_changed_upstream_text_even_if_packaged(self):
        (self.root / next(iter(MORPHE_FILES))).write_bytes(b"replaced")
        self.pack()
        with self.assertRaisesRegex(ValueError, "mã băm"):
            check(self.root, self.bundle)

    def test_notice_must_include_upstream_text(self):
        (self.root / "NOTICE").write_bytes("\n".join((*DOCUMENT_CREDITS, LOOKUP_NOTICE)).encode())
        self.pack()
        with self.assertRaisesRegex(ValueError, "NOTICE thiếu"):
            check(self.root, self.bundle)

    def test_bundle_notices(self):
        for name in BUNDLE_NOTICES:
            with self.subTest(name=name):
                self.pack(omit=name)
                with self.assertRaisesRegex(ValueError, "Thiếu hoặc trùng"):
                    check(self.root, self.bundle)
                with ZipFile(self.bundle, "a") as archive:
                    archive.writestr("META-INF/" + name, b"truncated")
                with self.assertRaisesRegex(ValueError, "không khớp"):
                    check(self.root, self.bundle)
                with warnings.catch_warnings(), ZipFile(self.bundle, "a") as archive:
                    warnings.simplefilter("ignore", UserWarning)
                    archive.write(self.root / name, "META-INF/" + name)
                with self.assertRaisesRegex(ValueError, "Thiếu hoặc trùng"):
                    check(self.root, self.bundle)

    def test_both_copyright_notices_required_in_docs(self):
        path = self.root / "docs/UPSTREAM.md"
        original = path.read_text("utf8")
        for line in DOCUMENT_CREDITS:
            if line.startswith("Copyright"):
                path.write_text(original.replace(line, ""), encoding="utf8")
                with self.assertRaisesRegex(ValueError, "UPSTREAM"):
                    check(self.root, self.bundle)

    def test_credits_are_distributed_without_settings_text(self):
        check(self.root, self.bundle)

    def test_historical_credits_alone_are_insufficient(self):
        for name in ("NOTICE", "THIRD_PARTY_NOTICES.md"):
            path = self.root / name
            original = path.read_bytes()
            path.write_bytes(original.replace(LOOKUP_NOTICE.encode(), b""))
            self.pack()
            with self.assertRaisesRegex(ValueError, "feature lookup"):
                check(self.root, self.bundle)
            path.write_bytes(original)

    def test_reject_name_bans(self):
        test = self.root / "extensions/locket/src/test/Example.java"
        test.parent.mkdir(parents=True)
        for text in ('assertFalse(src.toLowerCase().contains("toidicakhia"));',
                     'val forbidden = listOf(\n"RyuuseiAkira", "abc")'):
            test.write_text(text)
            with self.assertRaises(ValueError):
                check(self.root, self.bundle)

    def test_missing_notice(self):
        (self.root / "NOTICE").write_text("")
        with self.assertRaises(ValueError):
            check(self.root, self.bundle)


if __name__ == "__main__":
    unittest.main()

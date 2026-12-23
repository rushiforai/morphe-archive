import shutil
from pathlib import Path
from tempfile import TemporaryDirectory
from unittest import TestCase
from zipfile import ZipFile

from build import STRINGS, check_bundle, check_input, check_strings, verify_ids


class InputTests(TestCase):
    def test_missing_malformed_and_repacked_input(self):
        with TemporaryDirectory() as work:
            path = Path(work) / "stock.apk"
            with self.assertRaises(ValueError):
                check_input(path)
            path.write_bytes(b"not an APK")
            with self.assertRaises(ValueError):
                check_input(path)
            with ZipFile(path, "w") as apk:
                apk.writestr("AndroidManifest.xml", b"wrong build")
            with self.assertRaises(ValueError):
                check_input(path)

    def test_missing_dex_or_extension(self):
        with TemporaryDirectory() as work:
            path = Path(work) / "test.mpp"
            with ZipFile(path, "w") as z:
                z.writestr("classes.dex", b"")
            with self.assertRaises(ValueError):
                check_bundle(path)
            with ZipFile(path, "w") as z:
                z.writestr("classes.dex", b"dex\n")
                for group in ("sofabaton", "catalogues", "backup"):
                    z.writestr(f"extensions/{group}.mpe", b"dex\n")
            with self.assertRaisesRegex(ValueError, "Invalid DEX"):
                check_bundle(path)
            with ZipFile(path, "a") as z:
                z.writestr("signing.key", b"fixture")
            with self.assertRaisesRegex(ValueError, "Unexpected artifact"):
                check_bundle(path)

    def test_detect_resource_id_regression(self):
        key = "string/" + "a" * 101
        original = {key: "0x1234", "string/normal": "0x1235"}
        alias = {"string/string_0x1234": "0x1234", "string/normal": "0x1235"}
        verify_ids(original, alias)
        for bad in ("string/string_0x1234", "string/normal"):
            with self.assertRaises(ValueError):
                verify_ids(original, {**alias, bad: "0x1236"})

    def test_incomplete_locale(self):
        with TemporaryDirectory() as temp:
            root = Path(temp) / "translations"
            shutil.copytree(STRINGS, root)
            (root / "values-fr/lighting/strings.xml").write_text("<resources/>")
            with self.assertRaisesRegex(ValueError, "values-fr"):
                check_strings(root)

    def test_duplicate_and_invalid_placeholder(self):
        with TemporaryDirectory() as temp:
            root = Path(temp) / "translations"
            shutil.copytree(STRINGS, root)
            path = root / "values-de/lighting/strings.xml"
            xml = path.read_text()
            path.write_text(xml.replace("</resources>", '<string name="x2_hue">Hue</string></resources>'))
            with self.assertRaisesRegex(ValueError, "duplicate"):
                check_strings(root)
            path.write_text(xml.replace("</string>", "%1$s</string>", 1))
            with self.assertRaisesRegex(ValueError, "format mismatch"):
                check_strings(root)

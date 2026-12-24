import tempfile
import unittest
import zipfile
from pathlib import Path

from standin import add_code, extensions

# The extension files of Morphe v2.7.0.
V2_7 = [
    "classes.dex",
    "extensions/all/versioncode/change-version-code.mpe",
    "extensions/assistant.mpe",
    "extensions/music.mpe",
    "extensions/reddit.mpe",
    "extensions/shared-youtube.mpe",
    "extensions/shared.mpe",
    "extensions/youtube.mpe",
]


class StandInTest(unittest.TestCase):
    def test_youtubes_and_the_shared_extensions_are_taken(self):
        self.assertEqual(
            extensions(V2_7),
            ["extensions/shared-youtube.mpe", "extensions/shared.mpe", "extensions/youtube.mpe"],
        )

    def test_a_bundle_without_them_is_refused(self):
        with self.assertRaises(ValueError):
            extensions(["classes.dex", "extensions/music.mpe"])

    def test_each_extension_becomes_a_dex_file(self):
        with tempfile.TemporaryDirectory() as work:
            morphe, apk = Path(work) / "morphe.mpp", Path(work) / "out.apk"
            with zipfile.ZipFile(morphe, "w") as bundle:
                for name in V2_7:
                    bundle.writestr(name, name)
            with zipfile.ZipFile(apk, "w") as out:
                out.writestr("AndroidManifest.xml", "")
            add_code(morphe, apk)
            with zipfile.ZipFile(apk) as out:
                self.assertEqual(out.namelist(), ["AndroidManifest.xml", "classes.dex", "classes2.dex", "classes3.dex"])
                self.assertEqual(out.read("classes3.dex"), b"extensions/youtube.mpe")

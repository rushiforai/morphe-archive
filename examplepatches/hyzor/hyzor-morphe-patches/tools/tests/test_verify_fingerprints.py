import io
import sys
import unittest
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools"))
import verify_fingerprints as vf  # noqa: E402


class SignatureMatchingTest(unittest.TestCase):
    def test_exact_parameter_types_match(self):
        signature = ("classes.dex", "V", ["Landroid/content/Context;", "Z"])
        self.assertTrue(vf.signature_matches(signature, ["Landroid/content/Context;", "Z"]))

    def test_prefix_matching_accepts_reference_types(self):
        signature = ("classes.dex", "V", ["Lcom/obfuscated/A;", "I"])
        self.assertTrue(vf.signature_matches(signature, ["L", "I"]))

    def test_wrong_arity_or_return_does_not_match(self):
        signature = ("classes.dex", "V", ["I"])
        self.assertFalse(vf.signature_matches(signature, ["I", "I"]))

    def test_required_signatures_need_every_shape(self):
        signatures = [
            ("classes.dex", "V", ["L", "I"]),
            ("classes.dex", "V", ["Z"]),
        ]
        self.assertTrue(vf.required_signatures_present(signatures, [["L", "I"], ["Z"]]))
        self.assertFalse(vf.required_signatures_present(signatures, [["L", "I"], ["J"]]))


class DexBlobsTest(unittest.TestCase):
    def test_plain_apk_yields_top_level_dex(self):
        buffer = io.BytesIO()
        with zipfile.ZipFile(buffer, "w") as archive:
            archive.writestr("classes.dex", b"one")
            archive.writestr("classes2.dex", b"two")
            archive.writestr("AndroidManifest.xml", b"manifest")
        with zipfile.ZipFile(buffer) as archive:
            self.assertEqual(
                list(vf._dex_blobs(archive)),
                [("classes.dex", b"one"), ("classes2.dex", b"two")],
            )

    def test_bundle_yields_nested_base_apk_dex(self):
        inner = io.BytesIO()
        with zipfile.ZipFile(inner, "w") as apk:
            apk.writestr("classes.dex", b"inner")
        buffer = io.BytesIO()
        with zipfile.ZipFile(buffer, "w") as bundle:
            bundle.writestr("base.apk", inner.getvalue())
        with zipfile.ZipFile(buffer) as archive:
            self.assertEqual(
                list(vf._dex_blobs(archive)),
                [("base.apk!classes.dex", b"inner")],
            )


if __name__ == "__main__":
    unittest.main()

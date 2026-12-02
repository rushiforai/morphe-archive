import hashlib
import json
import tempfile
import unittest
from unittest import mock
import zipfile
from pathlib import Path

from verify_rustore_downloads import MatrixError, load_matrix, verify_download


class VerifyRustoreDownloadsTests(unittest.TestCase):
    def write_matrix(self, directory: Path, content: str) -> Path:
        path = directory / "matrix.tsv"
        path.write_text(content, encoding="utf-8")
        return path

    def write_apk_fixture(self, path: Path, payload: bytes) -> None:
        with zipfile.ZipFile(path, "w") as archive:
            archive.writestr("AndroidManifest.xml", payload)

    def test_rejects_missing_required_column(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = self.write_matrix(
                Path(tmp),
                "package\tapp_name\tsource_version\tsplit_set\tsha256\tacquisition_status\n"
                "com.example\tExample\t1\tbase\t" + "0" * 64 + "\tverified\n",
            )

            with self.assertRaisesRegex(MatrixError, "version_code"):
                load_matrix(path)

    def test_rejects_duplicate_packages(self):
        row = "com.example\tExample\t1\t123\tbase\t" + "0" * 64 + "\tverified\n"
        with tempfile.TemporaryDirectory() as tmp:
            path = self.write_matrix(
                Path(tmp),
                "package\tapp_name\tsource_version\tversion_code\tsplit_set\tsha256\tacquisition_status\n"
                + row
                + row,
            )

            with self.assertRaisesRegex(MatrixError, "duplicate package"):
                load_matrix(path)

    def test_verifies_sha256_for_downloader_output(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            apk = root / "com.example" / "example.apk"
            apk.parent.mkdir()
            self.write_apk_fixture(apk, b"not-an-executable-apk-fixture")
            digest = hashlib.sha256(apk.read_bytes()).hexdigest()
            (apk.parent / "info.json").write_text(
                json.dumps({"packageName": "com.example", "versionName": "1.2.3", "versionCode": 123}),
                encoding="utf-8",
            )
            row = {
                "package": "com.example",
                "app_name": "Example",
                "source_version": "1.2.3",
                "version_code": "123",
                "split_set": "example",
                "sha256": digest,
                "acquisition_status": "verified",
            }

            with mock.patch("verify_rustore_downloads.read_apk_manifest", return_value={
                "package": "com.example", "version_name": "1.2.3", "version_code": "123",
                "split": "", "abis": [], "requires_splits": [],
            }):
                evidence = verify_download(row, root)

            self.assertEqual(evidence["package"], "com.example")
            self.assertEqual(evidence["sha256"], digest)
            self.assertEqual(evidence["apk_files"], ["example.apk"])

    def test_rejects_sha256_mismatch(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            apk = root / "com.example" / "example.apk"
            apk.parent.mkdir()
            self.write_apk_fixture(apk, b"changed")
            (apk.parent / "info.json").write_text(
                json.dumps({"packageName": "com.example", "versionName": "1.2.3", "versionCode": 123}), encoding="utf-8"
            )
            row = {
                "package": "com.example",
                "app_name": "Example",
                "source_version": "1.2.3",
                "version_code": "123",
                "split_set": "base",
                "sha256": "0" * 64,
                "acquisition_status": "verified",
            }

            with self.assertRaisesRegex(MatrixError, "sha256 mismatch"):
                verify_download(row, root)

    def test_rejects_truncated_apk(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            apk = root / "com.example" / "example.apk"
            apk.parent.mkdir()
            apk.write_bytes(b"PK\x03\x04truncated")
            (apk.parent / "info.json").write_text(
                json.dumps({"packageName": "com.example", "versionName": "1.2.3", "versionCode": 123}), encoding="utf-8"
            )
            row = {
                "package": "com.example",
                "app_name": "Example",
                "source_version": "1.2.3",
                "version_code": "123",
                "split_set": "example",
                "sha256": hashlib.sha256(apk.read_bytes()).hexdigest(),
                "acquisition_status": "verified",
            }

            with self.assertRaisesRegex(MatrixError, "not a valid ZIP/APK"):
                verify_download(row, root)

    def test_rejects_version_name_mismatch(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            apk = root / "com.example" / "example.apk"
            apk.parent.mkdir()
            self.write_apk_fixture(apk, b"fixture")
            (apk.parent / "info.json").write_text(
                json.dumps({"packageName": "com.example", "versionName": "1.2.4", "versionCode": 123}),
                encoding="utf-8",
            )
            row = {
                "package": "com.example",
                "source_version": "1.2.3",
                "version_code": "123",
                "split_set": "example",
                "sha256": hashlib.sha256(apk.read_bytes()).hexdigest(),
            }

            with self.assertRaisesRegex(MatrixError, "version mismatch"):
                verify_download(row, root)

    def test_rejects_version_code_mismatch(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            apk = root / "com.example" / "example.apk"
            apk.parent.mkdir()
            self.write_apk_fixture(apk, b"fixture")
            (apk.parent / "info.json").write_text(
                json.dumps({"packageName": "com.example", "versionName": "1.2.3", "versionCode": 124}),
                encoding="utf-8",
            )
            row = {
                "package": "com.example",
                "source_version": "1.2.3",
                "version_code": "123",
                "split_set": "example",
                "sha256": hashlib.sha256(apk.read_bytes()).hexdigest(),
            }

            with self.assertRaisesRegex(MatrixError, "versionCode mismatch"):
                verify_download(row, root)

    def test_rejects_non_numeric_verified_version_code(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = self.write_matrix(
                Path(tmp),
                "package\tapp_name\tsource_version\tversion_code\tsplit_set\tsha256\tacquisition_status\n"
                "com.example\tExample\t1\tlatest\tbase\t" + "0" * 64 + "\tverified\n",
            )

            with self.assertRaisesRegex(MatrixError, "invalid version_code"):
                load_matrix(path)

class ManifestVerificationTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.directory = self.root / "com.example"
        self.directory.mkdir()
        self.apk = self.directory / "base.apk"
        with zipfile.ZipFile(self.apk, "w") as archive:
            archive.writestr("AndroidManifest.xml", b"fixture parsed by a mocked external aapt2")
        (self.directory / "info.json").write_text(json.dumps({
            "packageName": "com.example", "versionName": "1", "versionCode": 123,
        }))
        self.row = {"package": "com.example", "source_version": "1", "version_code": "123",
                    "split_set": "base", "sha256": hashlib.sha256(self.apk.read_bytes()).hexdigest()}
        self.manifest = {"package": "com.example", "version_name": "1", "version_code": "123",
                         "split": "", "abis": ["arm64-v8a"], "requires_splits": []}

    def test_arbitrary_zip_without_android_manifest_is_rejected(self):
        with zipfile.ZipFile(self.apk, "w") as archive:
            archive.writestr("not-an-apk.txt", "not an APK")
        self.row["sha256"] = hashlib.sha256(self.apk.read_bytes()).hexdigest()
        with self.assertRaisesRegex(MatrixError, "no AndroidManifest"):
            verify_download(self.row, self.root)

    def test_sidecar_cannot_override_real_manifest_identity(self):
        for field, value, error in (("package", "com.other", "manifest package"),
                                    ("version_code", "999", "manifest versionCode"),
                                    ("version_name", "2", "manifest version mismatch")):
            with self.subTest(field=field), mock.patch(
                "verify_rustore_downloads.read_apk_manifest", return_value={**self.manifest, field: value}
            ), self.assertRaisesRegex(MatrixError, error):
                verify_download(self.row, self.root)

    def test_required_split_cannot_be_ignored(self):
        with mock.patch("verify_rustore_downloads.read_apk_manifest", return_value={
            **self.manifest, "requires_splits": ["config.arm64_v8a"]
        }), self.assertRaisesRegex(MatrixError, "required manifest split"):
            verify_download(self.row, self.root)

    def test_config_split_alone_is_not_a_complete_app(self):
        with mock.patch("verify_rustore_downloads.read_apk_manifest", return_value={
            **self.manifest, "split": "config.arm64_v8a"
        }), self.assertRaisesRegex(MatrixError, "base APK"):
            verify_download(self.row, self.root)

    def test_wrong_abi_is_rejected(self):
        self.row["abis"] = "armeabi-v7a"
        with mock.patch("verify_rustore_downloads.read_apk_manifest", return_value=self.manifest), \
             self.assertRaisesRegex(MatrixError, "ABI mismatch"):
            verify_download(self.row, self.root)

    def test_pinned_signer_is_not_silently_skipped(self):
        self.row["signer_sha256"] = "a" * 64
        with mock.patch("verify_rustore_downloads.read_apk_manifest", return_value=self.manifest), \
             self.assertRaisesRegex(MatrixError, "signing certificate"):
            verify_download(self.row, self.root)

    def test_static_verification_does_not_claim_runtime_success(self):
        with mock.patch("verify_rustore_downloads.read_apk_manifest", return_value=self.manifest), \
             mock.patch("verify_rustore_downloads.read_apk_signers", return_value=["a" * 64]):
            result = verify_download(self.row, self.root, apksigner="apksigner")
        self.assertTrue(result["manifest_verified"])
        self.assertTrue(result["signatures_verified"])
        self.assertFalse(result["runtime_install_verified"])
        self.assertFalse(result["runtime_launch_verified"])


if __name__ == "__main__":
    unittest.main()

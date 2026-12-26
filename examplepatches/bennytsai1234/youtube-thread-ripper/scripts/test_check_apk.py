"""Synthetic metadata and an empty APK. No app, device or credentials needed."""
from pathlib import Path
import subprocess
from tempfile import TemporaryDirectory
import unittest

from check_apk import build_tools, check, inspect, metadata, sdk_home

PACKAGE = "package: name='app.morphe.android.youtube' versionCode='123' versionName='21.35.448'"
SIGNER = "Signer #1 certificate SHA-256 digest: " + "a" * 64
BADGING = PACKAGE + "\nminSdkVersion:'29'\nmaxSdkVersion:'36'\n"


class ApkTest(unittest.TestCase):
    def test_build_tools_37_recognizes_signers_and_ignores_source_stamps(self):
        cert = " certificate SHA-256 digest: "
        stamp = "Source Stamp Signer:" + cert + "b" * 64
        for signer in ("V2 Signer:", "V3.0 Signer:",
                       "V3.1 Signer: (minSdkVersion=33, maxSdkVersion=2147483647)"):
            line = signer + cert + "a" * 64 + "\n" + stamp
            self.assertEqual(metadata(BADGING, line).signers, {"a" * 64})
        with self.assertRaises(ValueError):
            metadata(BADGING, stamp)

    def test_supported_version_and_same_signer_update_at_api_boundaries(self):
        candidate = metadata(BADGING, SIGNER)
        old = metadata(BADGING.replace("minSdkVersion", "sdkVersion")
                       .replace("21.35.448", "21.16.256").replace("123", "122"), SIGNER)
        check(candidate, 29, old)
        check(candidate, 36, old)
        for api in (28, 37):
            with self.assertRaisesRegex(ValueError, "API"):
                check(candidate, api)

    def test_wrong_package_version_split_and_missing_metadata(self):
        for data, reason in [(BADGING.replace("youtube", "another"), "package"),
                             (BADGING.replace("21.35.448", "21.46.0"), "version"),
                             (BADGING.replace("123'", "123' split='feature'"), "split"),
                             (PACKAGE, "SDK")]:
            with self.subTest(reason=reason), self.assertRaisesRegex(ValueError, reason):
                check(metadata(data, SIGNER), 36)
        with self.assertRaisesRegex(ValueError, "signer"):
            metadata(BADGING, "")

    def test_valid_manifest_alone_does_not_pass_signature_verification(self):
        aapt = build_tools() / "aapt2"
        platform = next(sdk_home().glob("platforms/android-*/android.jar"))
        with TemporaryDirectory() as temp:
            manifest = Path(temp) / "AndroidManifest.xml"
            manifest.write_text('<manifest package="app.morphe.android.youtube"><application/></manifest>')
            apk = Path(temp) / "unsigned.apk"
            subprocess.run([aapt, "link", "-I", platform, "--manifest", manifest, "--version-name",
                            "21.35.448", "--version-code", "123", "--min-sdk-version", "29",
                            "--target-sdk-version", "36", "-o", apk], check=True, timeout=10)
            badging = subprocess.check_output([aapt, "dump", "badging", apk], text=True, timeout=5)
            check(metadata(badging, SIGNER), 36)
            with self.assertRaisesRegex(ValueError, "apksigner"):
                inspect(apk)

    def test_wrong_update_target_downgrade_or_signer(self):
        candidate = metadata(BADGING, SIGNER)
        for old, reason in [(metadata(BADGING.replace("app.morphe", "com.google"), SIGNER), "package"),
                            (metadata(BADGING.replace("123", "124"), SIGNER), "downgrade"),
                            (metadata(BADGING, SIGNER[:-1] + "b"), "signer")]:
            with self.subTest(reason=reason), self.assertRaisesRegex(ValueError, reason):
                check(candidate, 36, old)


if __name__ == "__main__":
    unittest.main()

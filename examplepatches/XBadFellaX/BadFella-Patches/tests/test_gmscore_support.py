"""Regression checks for Morphe MicroG 8.0+ and legacy GmsCore support."""
import json
from pathlib import Path
import unittest


ROOT = Path(__file__).resolve().parents[1]


class GmsCoreSupportTests(unittest.TestCase):
    def test_shared_helper_defaults_to_morphe_and_validates_vendor(self):
        src = (ROOT / "patches/src/main/kotlin/app/badfella/patches/util/GmsCoreSupport.kt").read_text(
            encoding="utf-8"
        )
        credential_src = (ROOT / "patches/src/main/kotlin/app/badfella/patches/util/GmsCoreCredentialManager.kt").read_text(
            encoding="utf-8"
        )
        self.assertIn("applyGmsCoreCredentialManagerRouting", credential_src)
        self.assertIn('DEFAULT_GMS_CORE_VENDOR = "app.morphe"', src)
        self.assertIn('LEGACY_GMS_CORE_VENDOR = "app.revanced"', src)
        self.assertIn("validateGmsCoreVendor", src)
        self.assertIn('"$vendor.MICROG_PACKAGE_NAME"', src)

    def test_all_gmscore_patches_expose_vendor_option(self):
        for rel in (
            "patches/src/main/kotlin/app/badfella/patches/brams/GmsCoreSupportPatch.kt",
            "patches/src/main/kotlin/app/badfella/patches/linkedin/misc/GmsCoreSupportPatch.kt",
            "patches/src/main/kotlin/app/badfella/patches/tickbase/GmsCoreSupportPatch.kt",
            "patches/src/main/kotlin/app/badfella/patches/ticktick/misc/GmsCoreSupportPatch.kt",
        ):
            src = (ROOT / rel).read_text(encoding="utf-8")
            self.assertIn('key = "gmsCoreVendor"', src, f"Missing gmsCoreVendor option in {rel}")
            self.assertIn("default = DEFAULT_GMS_CORE_VENDOR", src, f"Missing Morphe default in {rel}")
            self.assertIn("LEGACY_GMS_CORE_VENDOR", src, f"Missing legacy option in {rel}")

    def test_linkedin_gmscore_check_reads_configured_package_and_detects_legacy(self):
        src = (ROOT / "extensions/extension/src/main/java/app/badfella/extension/linkedin/GmsCoreCheck.java").read_text(
            encoding="utf-8"
        )
        self.assertIn('"app.morphe.android.gms"', src)
        self.assertIn('"app.revanced.android.gms"', src)
        self.assertIn('"app.morphe.MICROG_PACKAGE_NAME"', src)
        self.assertIn('"app.revanced.MICROG_PACKAGE_NAME"', src)

    def test_catalog_gmscore_options_advertise_morphe_default(self):
        catalog = json.loads((ROOT / "patches-list.json").read_text(encoding="utf-8"))
        gmscore_patches = [p for p in catalog["patches"] if "GmsCore support" in p["name"]]
        self.assertEqual(len(gmscore_patches), 4)
        for patch in gmscore_patches:
            opts = {o["key"]: o for o in patch.get("options", [])}
            self.assertIn("gmsCoreVendor", opts, f"Missing gmsCoreVendor in catalog for {patch['name']}")
            self.assertEqual(opts["gmsCoreVendor"]["default"], "app.morphe")
            self.assertEqual(set(opts["gmsCoreVendor"]["values"].values()), {"app.morphe", "app.revanced"})


if __name__ == "__main__":
    unittest.main()

"""Regression checks for TickTick GmsCore support patch metadata and source contract."""
import json
from pathlib import Path
import unittest


ROOT = Path(__file__).resolve().parents[1]


class TickTickGmsCoreTests(unittest.TestCase):
    def test_ticktick_gmscore_patch_is_opt_in_in_catalog(self):
        catalog = json.loads((ROOT / "patches-list.json").read_text(encoding="utf-8"))
        ticktick_gmscore = [
            patch
            for patch in catalog["patches"]
            if patch["name"] == "GmsCore support"
            and any(pkg["packageName"] == "com.ticktick.task" for pkg in patch["compatiblePackages"])
        ]
        self.assertEqual(len(ticktick_gmscore), 1)
        self.assertIs(ticktick_gmscore[0]["default"], False, "TickTick GmsCore support must stay opt-in (default = false)")

    def test_ticktick_gmscore_resolves_obfuscated_light_helper(self):
        src = (ROOT / "patches/src/main/kotlin/app/badfella/patches/ticktick/misc/GmsCoreSupportPatch.kt").read_text(
            encoding="utf-8"
        )
        self.assertIn("Lcom/google/android/gms/common/GooglePlayServicesUtil;", src)
        self.assertIn("parameterTypes.indexOf(\"I\")", src)
        self.assertIn("TICKTICK_SIGNATURE", src)
        self.assertIn("SPOOFED_PACKAGE_SIGNATURE", src)
        self.assertNotIn('put("com.google", GMS_CORE_VENDOR)', src)
        self.assertIn("applyGmsCoreCredentialManagerRouting", src)
        self.assertIn("GOOGLE_ID_TOKEN_CREDENTIAL_TYPE", src)

    def test_shared_gmscore_credential_manager_helpers_exist(self):
        src = (ROOT / "patches/src/main/kotlin/app/badfella/patches/util/GmsCoreCredentialManager.kt").read_text(
            encoding="utf-8"
        )
        self.assertIn("CredentialProviderFactory", src)
        self.assertIn("Landroid/credentials/CredentialManager;", src)
        self.assertIn("isAvailableOnDevice", src)
        self.assertIn("compatPlayServicesCredentialResponses", src)

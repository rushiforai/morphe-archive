import json
import re
import xml.etree.ElementTree as ET
from pathlib import Path
import stat
import tempfile
import zipfile
import unittest
from unittest.mock import patch
import health
import report


def asset(version, **kwargs):
    return {"name": f"vsco-{version}.apk", "state": "uploaded", **kwargs}


class HealthTests(unittest.TestCase):
    def test_numeric_order_and_supported_baseline(self):
        result = health.select_assets([asset("508"), asset("509"), asset("1000"),
                                       asset("1001", invalid=True),
                                       {"name": "../../vsco-9999.apk", "state": "uploaded"}],
                                      {"508"})
        self.assertEqual([v for v, _ in result], ["508", "1001"])

    def test_dotted_versions(self):
        result = health.select_assets([asset("508.2"), asset("508.10")], {"508.2"})
        self.assertEqual([v for v, _ in result], ["508.2", "508.10"])

    def test_duplicate_blocked(self):
        with self.assertRaises(health.Blocked):
            health.select_assets([asset("508"), asset("508")], {"508"})

    def test_invalid_names_and_states(self):
        with self.assertRaises(health.Blocked):
            health.select_assets([{"name": "vsco-508.apk", "state": "new"},
                                  {"name": "vsco-abc.apk", "state": "uploaded"}], {"508"})

    def test_split_preferred_over_merged_apk(self):
        original = {"name": "vsco-508.apks", "state": "uploaded"}
        for assets in ([asset("508"), original], [original, asset("508")]):
            self.assertEqual(health.select_assets(assets, {"508"}), [("508", original)])

    def test_split_archive_new_candidate(self):
        original = {"name": "vsco-509.apks", "state": "uploaded"}
        self.assertEqual([v for v, _ in health.select_assets([asset("508"), original], {"508"})],
                         ["508", "509"])

    def test_fixture_path_validation(self):
        self.assertEqual(health.fixture_path(Path("/tmp"), {"filename": "vsco-508.apks", "version": "508"}),
                         Path("/tmp/vsco-508.apks"))
        with self.assertRaises(health.Blocked):
            health.fixture_path(Path("/tmp"), {"filename": "../vsco-508.apks", "version": "508"})

    def make_archive(self, directory, names):
        path = Path(directory) / "vsco-508.apks"
        with zipfile.ZipFile(path, "w") as archive:
            for name in names:
                archive.writestr(name, b"synthetic test")
        return path

    def test_valid_splits_base_first(self):
        with tempfile.TemporaryDirectory(dir=".") as directory:
            source = self.make_archive(directory, ["split_config.en.apk", "base.apk", "meta.json"])
            output = Path(directory) / "splits"
            with patch.object(health, "split_identity",
                              side_effect=[("config.en", (0, 508), "", set()),
                                           ("", (0, 508), "508", set())]) as identity:
                paths = health.extract_splits(source, output, "508", "a" * 64)
            self.assertEqual([p.name for p in paths], ["part-1.apk", "part-0.apk"])
            self.assertEqual(identity.call_count, 2)
            self.assertTrue(all(p.read_bytes() == b"synthetic test" for p in paths))

    def test_bad_split_version_or_duplicate_or_missing_dependency(self):
        for invalid in (("config.en", (0, 509), "", set()),
                        ("", (0, 508), "508", set()),
                        ("config.en", (0, 508), "", {"required_feature"}),
                        ("config.en", (0, 508), "509", set())):
            with self.subTest(invalid=invalid), tempfile.TemporaryDirectory(dir=".") as directory:
                source = self.make_archive(directory, ["base.apk", "config.apk"])
                with patch.object(health, "split_identity",
                                  side_effect=[("", (0, 508), "508", set()), invalid]):
                    with self.assertRaises(health.Blocked):
                        health.extract_splits(source, Path(directory) / "splits", "508", "a" * 64)

    def test_no_base(self):
        with tempfile.TemporaryDirectory(dir=".") as directory:
            source = self.make_archive(directory, ["config.apk"])
            with patch.object(health, "split_identity", return_value=("config", (0, 508), "", set())):
                with self.assertRaises(health.Blocked):
                    health.extract_splits(source, Path(directory) / "splits", "508", "a" * 64)

    def test_reject_unsafe_archive_entries(self):
        for unsafe in ("../base.apk", "/base.apk", "dir/../base.apk", "dir\\base.apk",
                       "C:/base.apk", "dir//base.apk"):
            with self.subTest(name=unsafe), tempfile.TemporaryDirectory(dir=".") as directory:
                source = self.make_archive(directory, [unsafe])
                with patch.object(health, "split_identity") as identity:
                    with self.assertRaises(health.Blocked):
                        health.extract_splits(source, Path(directory) / "splits", "508", "a" * 64)
                    identity.assert_not_called()

    def test_reject_link_entry(self):
        with tempfile.TemporaryDirectory(dir=".") as directory:
            source = Path(directory) / "vsco-508.apks"
            with zipfile.ZipFile(source, "w") as archive:
                info = zipfile.ZipInfo("base.apk")
                info.create_system = 3
                info.external_attr = (stat.S_IFLNK | 0o777) << 16
                archive.writestr(info, "../secret")
            with patch.object(health, "split_identity") as identity:
                with self.assertRaises(health.Blocked):
                    health.extract_splits(source, Path(directory) / "splits", "508", "a" * 64)
                identity.assert_not_called()

    def test_split_identity_enforces_package_and_signer(self):
        manifest = ('<manifest xmlns:android="http://schemas.android.com/apk/res/android" '
                    'package="com.vsco.cam" split="config.en" android:versionCode="508"/>')
        with patch.object(health, "require", return_value=manifest), patch.object(health, "verify_signer") as verify:
            self.assertEqual(health.split_identity(Path("config.apk"), "a" * 64),
                             ("config.en", (0, 508), "", set()))
            verify.assert_called_once_with(Path("config.apk"), "a" * 64, split=True)
        with patch.object(health, "require", return_value=manifest.replace("com.vsco.cam", "com.other.app")), patch.object(health, "verify_signer") as verify:
            with self.assertRaises(health.Blocked):
                health.split_identity(Path("config.apk"), "a" * 64)
            verify.assert_not_called()

    def test_split_signer_mismatch_blocked(self):
        with patch.object(health, "require", return_value="Signer #1 certificate SHA-256 digest: " + "b" * 64):
            with self.assertRaises(health.Blocked):
                health.verify_signer(Path("config.apk"), "a" * 64, split=True)

    def test_install_multiple_and_cleanup_on_failure(self):
        with patch.object(health, "run", side_effect=[(0, ""), (1, "failed"), (0, "")]) as run:
            self.assertEqual(health.launch([Path("base.apk"), Path("config.apk")]), "install")
            self.assertEqual(run.call_args_list[1].args[0],
                             ["adb", "install-multiple", "base.apk", "config.apk"])
            self.assertEqual(run.call_args_list[-1].args[0], ["adb", "uninstall", health.PACKAGE])

    def test_all_selectable_patches_and_probe_markers_are_covered(self):
        definitions = (health.ROOT / "patches/src/main/kotlin/com/rov3r/patches/vsco/"
                       "DownloadPostsPatch.kt").read_text()
        direct_names = re.findall(r'^    name = "([^"]+)"', definitions, re.M)
        optional = re.findall(
            r'val \w+Patch = preferencePatch\(\n    "([^"]+)",\n    "[^"]+",\n    "([^"]+)"',
            definitions)
        names = direct_names + [name for name, _ in optional]
        keys = re.findall(r'featureMarker\("([^"]+)"\)', definitions)
        keys += [key for _, key in optional]
        self.assertEqual(len(names), len(set(names)))
        self.assertEqual(len(keys), len(set(keys)))
        self.assertEqual(set(names), set(health.PATCHES))
        self.assertEqual(set(keys), health.FEATURE_KEYS)
        markers = ET.parse(health.ROOT / ".github/patch-health/probe/res/values/features.xml")
        self.assertEqual({node.get("name") for node in markers.getroot()},
                         {"rov3r_vsco_feature_" + key for key in keys})

    def test_installed_feature_markers_only_reads_owned_bools(self):
        sample = ("spec resource 0x7f010001 com.vsco.cam:bool/rov3r_vsco_feature_download_tools: flags=0x0\n"
                  "resource 0x7f010001 com.vsco.cam:bool/rov3r_vsco_feature_download_tools: t=0x12\n"
                  "resource 0x7f010002 com.vsco.cam:bool/rov3r_vsco_feature_hide_action_favorite: t=0x12\n"
                  "resource 0x7f010003 com.vsco.cam:string/rov3r_vsco_feature_share_link_button: t=0x03\n")
        with patch.object(health, "require", return_value=sample):
            self.assertEqual(health.installed_feature_keys(Path("patched.apk")),
                             {"download_tools", "hide_action_favorite"})

    def test_morphe_receives_archive_not_extracted_apk(self):
        with tempfile.TemporaryDirectory(dir=".") as directory:
            work = Path(directory)
            record = {"filename": "vsco-508.apks", "version": "508", "supported": True}
            with patch.object(health, "run", return_value=(1, "CLI setup failed")) as run:
                self.assertEqual(health.patch_once(work, record, Path("bundle.mpp"), 1),
                                 ("blocked", None))
                args = run.call_args.args[0]
                self.assertEqual(args[-1], str(work / "vsco-508.apks"))
                self.assertEqual([args[i + 1] for i, arg in enumerate(args) if arg == "-e"],
                                 list(health.PATCHES))
                self.assertEqual(len(health.PATCHES), 18)

    def test_pin_validation(self):
        self.assertEqual(health.pin("AA:" * 31 + "AA", "test"), "aa" * 32)
        with self.assertRaises(health.Blocked):
            health.pin("missing", "test")

    def test_unknown_status_not_published(self):
        with self.assertRaises(ValueError):
            report.validate(json.dumps([{"version": "508", "supported": True, "status": "arbitrary"}]))

    def test_safe_report(self):
        record = {"version": "508", "supported": True, "status": "patch-failed"}
        self.assertEqual(report.validate(json.dumps([record])), [record])
        with patch.dict("os.environ", {"HEALTH_RESULTS": json.dumps([record]),
                                       "GITHUB_SHA": "a" * 40, "GITHUB_RUN_ID": "123"}):
            with patch.object(report, "gh", side_effect=["[[]]", ""]) as gh:
                report.report()
                payload = json.loads(gh.call_args.kwargs["input_text"])
                self.assertIn("patch-health:vsco:508:patch-failed", payload["body"])

    def test_duplicate_issue_skipped(self):
        record = {"version": "508", "supported": True, "status": "patch-failed"}
        existing = [[{"body": "<!-- patch-health:vsco:508:patch-failed -->"}]]
        with patch.dict("os.environ", {"HEALTH_RESULTS": json.dumps([record]),
                                       "GITHUB_SHA": "a" * 40, "GITHUB_RUN_ID": "123"}):
            with patch.object(report, "gh", return_value=json.dumps(existing)) as gh:
                report.report()
                self.assertEqual(gh.call_count, 1)

    def test_no_issue_for_blocked_or_partial(self):
        records = [{"version": "508", "supported": True, "status": "blocked"},
                   {"version": "509", "supported": False, "status": "patch-only"}]
        with patch.dict("os.environ", {"HEALTH_RESULTS": json.dumps(records),
                                       "GITHUB_SHA": "a" * 40, "GITHUB_RUN_ID": "123"}):
            with patch.object(report, "gh", return_value="[[]]") as gh:
                report.report()
                self.assertEqual(gh.call_count, 1)


if __name__ == "__main__":
    unittest.main()

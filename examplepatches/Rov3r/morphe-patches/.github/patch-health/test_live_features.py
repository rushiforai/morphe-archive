import unittest
from unittest.mock import Mock, patch
import xml.etree.ElementTree as ET

import live_features as f
import live_analytics as a


def seed():
    return {"version": "508", "username": "test-account", "profile": {
        "url": "https://vsco.co/test-account/gallery", "owner_only": {"attribute": "text", "value": "Edit profile"}},
        "image": {"url": "https://vsco.co/test-account/media/image-id", "evidence": {"attribute": "text", "value": "test image"}, "sha256": "a" * 64},
        "video": {"url": "https://vsco.co/test-account/media/video-id", "evidence": {"attribute": "text", "value": "test video"}, "sha256": "b" * 64}}


class LiveTests(unittest.TestCase):
    def test_owned_links_and_pinned_files_only(self):
        result = f.config(seed())
        self.assertEqual(result["version"], "508")
        for url in ("http://vsco.co/test-account/media/a", "https://vsco.co/other/media/a", "https://vsco.co/test-account/media/a?x=1", "https://vsco.co.evil.example/test-account/media/a"):
            bad = seed()
            bad["image"]["url"] = url
            with self.assertRaises(ValueError):
                f.config(bad)
        bad = seed()
        bad["video"]["sha256"] = "unknown"
        with self.assertRaises(ValueError):
            f.config(bad)

    def test_only_exact_package_and_unique_action(self):
        xml = ET.fromstring('<hierarchy><node package="evil" text="Allow" clickable="true" enabled="true"/><node package="com.android.documentsui" clickable="true" enabled="true"><node package="com.android.documentsui" text="Allow"/></node></hierarchy>')
        self.assertEqual(len(f.matching(xml, f.Selector("text", "Allow"), f.PICKERS)), 1)
        self.assertEqual(f.actionable(xml, f.Selector("text", "Allow"), f.PICKERS).get("clickable"), "true")
        self.assertIsNone(f.actionable(xml, f.Selector("text", "Allow"), (f.PACKAGE,)))

    def test_requires_authenticated_evidence_before_download(self):
        device = Mock()
        device.wait_for.side_effect = f.Blocked("Expected screen")
        out = f.run(device, f.config(seed()))
        self.assertEqual(out, dict.fromkeys(f.CHECKS, "blocked"))
        device.tap.assert_not_called()

    def test_stop_after_failed_download(self):
        device = Mock()
        device.wait_for.side_effect = [[Mock(), Mock()], [Mock(), Mock()]]
        device.await_download.return_value = "blocked"
        out = f.run(device, f.config(seed()))
        self.assertEqual(out, {"authenticated_profile": "passed", "image_download": "blocked", "video_download": "blocked"})
        self.assertEqual(device.tap.call_count, 1)

    def test_hosted_grants_only_once(self):
        device = Mock()
        device.wait_for.side_effect = [[Mock(), Mock()]] * 4
        device.await_download.return_value = "passed"
        out = f.run(device, f.config(seed()), hosted=True)
        self.assertEqual(out, dict.fromkeys(f.CHECKS, "passed"))
        device.choose_folder.assert_called_once()
        self.assertEqual(device.tap.call_count, 2)

    def test_password_sent_via_stdin_not_host_argv(self):
        device = f.Device("emulator-5554")
        with patch.object(f.subprocess, "run") as proc:
            device.input_secret("TestPassword123456789")
            self.assertNotIn("TestPassword123456789", str(proc.call_args.args))
            self.assertIn(b"TestPassword123456789", proc.call_args.kwargs["input"])
            self.assertTrue(proc.call_args.kwargs["capture_output"])

    def test_hosted_guard_blocks_unreviewed_branch(self):
        with patch.dict("os.environ", {"GITHUB_REPOSITORY": "Rov3r/morphe-patches", "GITHUB_REF": "refs/heads/unreviewed", "GITHUB_EVENT_NAME": "workflow_dispatch", "EMULATOR_READY": "true"}, clear=True):
            with patch("sys.argv", ["live_features.py", "--hosted"]), patch.object(f, "Device") as device:
                self.assertEqual(f.main(), 1)
                device.assert_not_called()

    def test_device_rejects_real_phone(self):
        with self.assertRaises(f.Blocked):
            f.Device("actual-phone")

    def test_two_round_analytics_positive_control(self):
        records = [{"version": "508", "mode": mode, "round": n, "endpoint_set": "a" * 64, "seconds": 90,
                    "counts": {"usage_analytics": 2 if mode == "stock" else 0,
                               "marketing_attribution": 1, "control": 1}}
                   for mode in ("stock", "patched") for n in (1, 2)]
        self.assertEqual(a.compare(records), ("508", {"usage_analytics": "contacts-not-observed", "marketing_attribution": "contacts-observed"}))
        records[0]["counts"]["control"] = 0
        self.assertEqual(a.compare(records)[1], dict.fromkeys(a.GROUPS[:-1], "blocked"))
        with self.assertRaises(ValueError):
            a.compare(records[:-1] + [records[0]])

    def test_observer_rejects_overlapping_untrusted_domains(self):
        groups = {"usage_analytics": ["a.example"], "marketing_attribution": ["b.example"], "control": ["c.example"]}
        self.assertEqual(a.counts("a.example\nc.example\n", a.endpoint_groups(groups)), {"usage_analytics": 1, "marketing_attribution": 0, "control": 1})
        with self.assertRaises(f.Blocked):
            a.counts("unlisted.example", a.endpoint_groups(groups))
        groups["control"] = ["a.example"]
        with self.assertRaises(ValueError):
            a.endpoint_groups(groups)


if __name__ == "__main__":
    unittest.main()

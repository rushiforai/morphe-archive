#!/usr/bin/env python3
"""Unit tests for scripts/orb_e2e.py helpers and emulator workflow contracts."""
import importlib.util
import os
import re
import unittest

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
SCRIPT_PATH = os.path.join(ROOT, "scripts", "orb_e2e.py")

_SPEC = importlib.util.spec_from_file_location("orb_e2e", SCRIPT_PATH)
orb_e2e = importlib.util.module_from_spec(_SPEC)
_SPEC.loader.exec_module(orb_e2e)


class OrbE2eHelperTests(unittest.TestCase):
    def test_vertical_and_horizontal_slot_geometry_monotonic_and_bounded(self):
        vb = (100, 200, 287, 1064)  # 314dp vertical pill @ ~2.75 density
        prev_y = vb[1]
        for slot in ("drag", "mic", "backspace", "enter", "language", "settings", "flip", "shrink", "keyboard"):
            x, y = orb_e2e.toolbar_button_center(vb, True, slot)
            self.assertEqual(x, (vb[0] + vb[2]) // 2)
            self.assertGreater(y, prev_y)
            self.assertLess(y, vb[3])
            prev_y = y

        hb = (80, 900, 960, 1087)  # 320dp horizontal pill @ ~2.75 density
        prev_x = hb[0]
        for slot in ("drag", "mic", "backspace", "enter", "language", "settings", "flip", "shrink", "keyboard"):
            x, y = orb_e2e.toolbar_button_center(hb, False, slot)
            self.assertEqual(y, (hb[1] + hb[3]) // 2)
            self.assertGreater(x, prev_x)
            self.assertLess(x, hb[2])
            prev_x = x

    def test_qwerty_key_and_mode_pill_detection_from_uiautomator_xml(self):
        xml = """<?xml version="1.0" encoding="UTF-8"?>
        <hierarchy rotation="0">
          <node package="com.aidev2024.ramblerbangla" text="" content-desc="q" class="android.view.View" bounds="[0,1500][100,1620]" />
          <node package="com.aidev2024.ramblerbangla" text="" content-desc="w" class="android.view.View" bounds="[100,1500][200,1620]" />
          <node package="com.aidev2024.ramblerbangla" text="e" content-desc="" class="android.view.View" bounds="[200,1500][300,1620]" />
          <node package="com.aidev2024.ramblerbangla" text="ক" content-desc="" class="android.view.View" bounds="[300,1500][400,1620]" />
          <node package="com.aidev2024.ramblerbangla" text="MIX · Bangla + English" content-desc="" class="android.widget.TextView" bounds="[300,800][700,880]" />
          <node package="com.android.contacts" text="a" content-desc="" class="android.widget.TextView" bounds="[0,100][100,200]" />
        </hierarchy>"""
        ns = orb_e2e.parse_nodes(xml)
        self.assertEqual(orb_e2e.count_qwerty_keys(ns), 4)
        self.assertEqual(orb_e2e.extract_mode_pills(ns), ["MIX · Bangla + English"])
        self.assertIsNone(orb_e2e.find_system_anr_action(ns))

        anr_xml = """<hierarchy rotation="0">
          <node package="android" text="Pixel Launcher isn't responding" content-desc="" class="android.widget.TextView" bounds="[137,1033][943,1100]" />
          <node package="android" text="Close app" content-desc="" class="android.widget.Button" bounds="[71,1141][1009,1273]" />
          <node package="android" text="Wait" content-desc="" class="android.widget.Button" bounds="[71,1273][1009,1405]" />
        </hierarchy>"""
        anr_btn = orb_e2e.find_system_anr_action(orb_e2e.parse_nodes(anr_xml))
        self.assertIsNotNone(anr_btn)
        self.assertEqual(anr_btn["text"], "Close app")

    def test_toolbar_strip_and_menu_panel_icon_detection(self):
        xml = """<?xml version="1.0" encoding="UTF-8"?>
        <hierarchy rotation="0">
          <node package="com.aidev2024.ramblerbangla" text="" content-desc="open features menu" clickable="true" class="android.view.View" bounds="[20,1450][140,1570]" />
          <node package="com.aidev2024.ramblerbangla" text="" content-desc="Clipboard" clickable="false" class="android.view.View" bounds="[180,1450][510,1570]" />
          <node package="com.aidev2024.ramblerbangla" text="" content-desc="Theme" clickable="true" class="android.view.View" bounds="[520,1450][660,1570]" />
          <node package="com.aidev2024.ramblerbangla" text="" content-desc="Settings" clickable="true" class="android.view.View" bounds="[680,1450][820,1570]" />
          <node package="com.aidev2024.ramblerbangla" text="" content-desc="Use voice typing" clickable="true" class="android.view.View" bounds="[950,1450][1060,1570]" />
          <node package="com.aidev2024.ramblerbangla" text="Translate" content-desc="" clickable="false" class="android.widget.TextView" bounds="[80,1750][260,1810]" />
          <node package="com.aidev2024.ramblerbangla" text="" content-desc="Translate" clickable="false" class="android.view.View" bounds="[60,1640][280,1820]" />
          <node package="com.aidev2024.ramblerbangla" text="" content-desc="Voice Toolbar" clickable="true" class="android.view.View" bounds="[320,1640][540,1820]" />
        </hierarchy>"""
        ns = orb_e2e.parse_nodes(xml)
        more = orb_e2e.find_node(ns, r"open features menu")
        strip = orb_e2e.find_toolbar_strip_icons(ns, more, screen_w=1080)
        panel = orb_e2e.find_menu_panel_icons(ns, more, screen_w=1080)
        self.assertEqual([i["label"] for i in strip], ["Clipboard", "Theme", "Settings"])
        self.assertEqual([i["label"] for i in panel], ["Translate", "Voice Toolbar"])
        self.assertEqual(panel[0]["b"], (60, 1640, 280, 1820))

    def test_logcat_error_scanner_detects_fatal_anr_and_art_errors(self):
        clean = "12-09 01:00:00.000  1000  1000 I RamblerVoiceOrb: entered floating mode\n"
        res = orb_e2e.scan_logcat_errors(clean)
        self.assertFalse(res["fatal"])
        self.assertFalse(res["anr"])
        self.assertEqual(res["art_errors"], [])

        bad = (
            "12-09 01:00:01.000  1000  1000 E AndroidRuntime: FATAL EXCEPTION: main\n"
            "12-09 01:00:01.001  1000  1000 E AndroidRuntime: Process: com.aidev2024.ramblerbangla, PID: 1234\n"
            "12-09 01:00:02.000  1000  1000 E art: VerifyError: dev.abotmaker.ramblerenhancements.RamblerVoiceOrbRuntime\n"
        )
        res_bad = orb_e2e.scan_logcat_errors(bad)
        self.assertTrue(res_bad["fatal"])
        self.assertFalse(res_bad["anr"])
        self.assertEqual(len(res_bad["art_errors"]), 1)

        unrelated_fatal = (
            "12-09 01:00:01.000  1000  1000 E AndroidRuntime: FATAL EXCEPTION: main\n"
            "12-09 01:00:01.001  1000  1000 E AndroidRuntime: Process: com.example.otherapp, PID: 9999\n"
        )
        res_other = orb_e2e.scan_logcat_errors(unrelated_fatal)
        self.assertFalse(res_other["fatal"])
        self.assertEqual(res_other["art_errors"], [])

        cross_pid_noise = (
            "12-16 18:04:40.000   562   592 I ActivityManager: Start proc 2461:com.aidev2024.ramblerbangla/u0a200\n"
            "12-16 18:04:42.589  4652  4652 W Binder  : Caused by: java.lang.ClassNotFoundException: gen_binder.root.RootFragmentModule$Generated$Factory\n"
            "12-16 18:04:42.600   562   592 W system_server: InputMethodManagerService$MyPackageMonitor.onFinishPackageChangesInternal\n"
            "12-16 18:04:52.596  1081  1141 D PrefCtrlListHelper: com.android.settings.inputmethod.TouchGesturesButtonPreferenceController\n"
            "12-16 18:04:52.596  1081  1141 W SliceDataConverter: Caused by: java.lang.ClassNotFoundException: com.android.settings.development.DevelopmentMemtagFooterPreferenceController\n"
            "12-16 18:04:52.597  3771  3771 I AccessibilityNodeInfoDumper: packageName: com.aidev2024.ramblerbangla\n"
        )
        res_noise = orb_e2e.scan_logcat_errors(cross_pid_noise)
        self.assertFalse(res_noise["fatal"])
        self.assertEqual(res_noise["art_errors"], [])

        own_pid_obfuscated = (
            "12-16 18:04:40.000   562   592 I ActivityManager: Start proc 2461:com.aidev2024.ramblerbangla/u0a200\n"
            "12-16 18:04:45.100  2461  2461 E AndroidRuntime: Caused by: java.lang.ClassNotFoundException: xyz.ObfuscatedHelper\n"
        )
        res_own = orb_e2e.scan_logcat_errors(own_pid_obfuscated)
        self.assertEqual(len(res_own["art_errors"]), 1)

    def test_emulator_workflows_support_release_tag_and_fail_closed_sha256(self):
        for wf_name in ("android-smoke.yml", "orb-e2e.yml"):
            with open(os.path.join(ROOT, ".github", "workflows", wf_name), encoding="utf-8") as fh:
                text = fh.read()
            self.assertIn("release_tag:", text, f"{wf_name} missing release_tag input")
            self.assertIn("SHA256SUMS.txt", text, f"{wf_name} missing SHA256SUMS.txt verification")
            self.assertIn("sha256sum --check --strict", text, f"{wf_name} missing strict sha256 check")
            self.assertRegex(text, r"(?m)^permissions:\s*\n\s+contents:\s+write", f"{wf_name} missing draft-capable permissions")


if __name__ == "__main__":
    unittest.main()

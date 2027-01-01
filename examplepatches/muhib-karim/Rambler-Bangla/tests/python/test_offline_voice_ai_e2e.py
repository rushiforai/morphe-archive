#!/usr/bin/env python3
"""Unit tests for scripts/offline_voice_ai_e2e.py, android_ux_personas, and offline-voice-ai-e2e.yml."""
import os
import re
import struct
import tempfile
import unittest
import zlib
from unittest.mock import Mock, patch
from xml.sax.saxutils import quoteattr

import _test_support as ts


def _write_solid_rgb_png(path: str, width: int, height: int, rgb: tuple[int, int, int]) -> None:
    raw = (b"\x00" + bytes(rgb) * width) * height
    chunk = lambda tag, data: struct.pack(">I", len(data)) + tag + data + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)
    ihdr = struct.pack(">IIBBBBB", width, height, 8, 2, 0, 0, 0)
    with open(path, "wb") as fh:
        fh.write(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr) + chunk(b"IDAT", zlib.compress(raw)) + chunk(b"IEND", b""))


class OfflineVoiceAiE2eTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.e2e = ts.load_module("offline_voice_ai_e2e", "scripts/offline_voice_ai_e2e.py")
        cls.ux = ts.load_module("android_ux_personas", "scripts/android_ux_personas.py")
        cls.orb = ts.load_module("orb_e2e", "scripts/orb_e2e.py")

    def test_release_tag_version_gating_for_ux_matrix(self):
        for tag, exp in (("v41.1.1", False), ("v41.0.0", False), ("v42.0.0", True), ("v42.1.0", True), ("latest", True), ("", True)):
            self.assertEqual(self.ux.is_offline_unlocked_release(tag), exp)

    def test_meminfo_total_pss_parser(self):
        self.assertEqual(self.e2e.parse_meminfo_total_pss_kb("        TOTAL   184520    142000   12000  ...\n"), 184520)
        self.assertEqual(self.e2e.parse_meminfo_total_pss_kb("        TOTAL PSS:   245100            TOTAL RSS:   310000\n"), 245100)
        self.assertIsNone(self.e2e.parse_meminfo_total_pss_kb("No totals here"))

    def test_keypad_must_switch_from_bengali_to_latin_and_type_both_currencies(self):
        driver = self.e2e.OfflineVoiceAiDriver.__new__(self.e2e.OfflineVoiceAiDriver)
        driver.pkg = "keyboard"
        driver.screen_w, driver.screen_h = 1080, 2400
        driver.results = {"checks": {}, "errors": []}
        driver._xml_cache_guard_log = "RamblerXmlCacheGuard Purged stale Gboard XML caches for keyboard"
        driver.log = Mock()
        artifact_dir = tempfile.TemporaryDirectory()
        self.addCleanup(artifact_dir.cleanup)
        driver.capture_screencap_only = Mock(return_value=os.path.join(artifact_dir.name, "screenshot.png"))
        driver.tap_node = Mock()

        def screen(keys, text=""):
            editor = f'<node package="contacts" class="android.widget.EditText" focused="true" text={quoteattr(text)} bounds="[0,0][100,50]"/>'
            # Real Gboard key labels arrive through content-desc; text is empty.
            buttons = ''.join(f'<node package="keyboard" text="" content-desc={quoteattr(k)} bounds="[0,60][70,120]"/>' for k in keys)
            return f'<hierarchy>{editor}{buttons}</hierarchy>'

        pure = [*"কখগঘঙচছজঝঞটঠডঢণতথদধন", "?১২৩", "next language"]
        latin = list("qwertyuiopasdfghjklzxcvbnm")
        first = [*"০১২৩৪৫৬৭৮৯৳", "আরও প্রতীক", "1234"]
        second = ["৳", "$", "?১২৩", "ABC"]
        pad = [*"০১২৩৪৫৬৭৮৯", "কখগ"]
        typed = "৳৳$১২৩০"
        screens = [
            '<hierarchy><node text="abc → বাংলা" selected="true" bounds="[0,0][40,80]"/></hierarchy>',
            screen(pure), screen(pure), screen(first, "First name"), screen(first, "৳"),
            screen(second, "৳"), screen(second, "৳৳"), screen(second, "৳৳$"), screen(first, "৳৳$"),
            screen(pad, "৳৳$"), screen(pad, typed), screen(pure, typed), screen(latin + ["?১২৩"], typed),
            screen(first, typed), screen(first, typed + "৳"), screen(second, typed + "৳"),
            screen(second, typed + "৳৳"), screen(second, typed + "৳৳$"), screen(latin),
        ]
        common = self.e2e.common
        with patch.object(common, 'open_gboard_bangla_layouts', return_value=(None, [], None)), \
             patch.object(common, 'open_text_field', return_value=True), \
             patch.object(common, 'dump_uiautomator_xml', side_effect=screens), \
             patch.object(common, 'fast_drag', side_effect=AssertionError('layout XML was not read')), \
             patch.object(self.e2e.time, 'sleep'):
            driver.verify_bangla_localized_keypad()
        self.assertTrue(driver.results['checks']['bn_xu_currency_verified'])
        self.assertTrue(driver.results['checks']['bangla_localized_keypad_verified'])
        taps = [call.args[0]['desc'] for call in driver.tap_node.call_args_list]
        self.assertIn('next language', taps)
        self.assertEqual([t for t in taps if t in ('৳', '$')], list('৳৳$৳৳$'))

        for keys, output in [(['৳', '₹'], 'x৳'), (['৳'], 'x₹'), (['৳'], 'x'), (['৳'], '৳')]:
            with self.subTest(keys=keys, output=output), self.assertRaises(RuntimeError):
                driver.snap = Mock(return_value=('ignored.png', common.parse_nodes(screen(keys, output))))
                driver.check_currency_keys(common.parse_nodes(screen(keys, 'x')), 'bn-XU-primary', '৳')

    def test_navbar_overlap_detector(self):
        good_xml = """<hierarchy rotation="0"><node package="com.aidev2024.ramblerbangla" text="Listening offline..." content-desc="Open Hex voice menu" class="android.widget.TextView" bounds="[120,1450][780,1540]" />
          <node package="com.android.systemui" text="" content-desc="Home" resource-id="com.android.systemui:id/home" class="android.view.View" bounds="[480,2260][600,2380]" /></hierarchy>"""
        self.assertEqual(self.e2e.assert_no_navbar_overlap(self.orb.parse_nodes(good_xml), screen_h=2400), (2260, []))
        bad_xml = """<hierarchy rotation="0"><node package="com.aidev2024.ramblerbangla" text="Listening offline..." content-desc="" class="android.widget.TextView" bounds="[40,2240][400,2370]" />
          <node package="com.android.systemui" text="" content-desc="Home" resource-id="com.android.systemui:id/home" class="android.view.View" bounds="[480,2260][600,2380]" /></hierarchy>"""
        self.assertEqual(len(self.e2e.assert_no_navbar_overlap(self.orb.parse_nodes(bad_xml), screen_h=2400)[1]), 1)

    def test_crop_pixel_diff_detects_icon_change(self):
        with tempfile.TemporaryDirectory() as td:
            p1, p2 = os.path.join(td, "a.png"), os.path.join(td, "b.png")
            _write_solid_rgb_png(p1, 20, 20, (255, 255, 255)); _write_solid_rgb_png(p2, 20, 20, (40, 120, 220))
            same = self.e2e.compute_crop_diff(p1, p1, (2, 2, 18, 18))
            self.assertEqual((same["changed_pixels"], same["mean_abs_delta"]), (0, 0.0))
            diff = self.e2e.compute_crop_diff(p1, p2, (2, 2, 18, 18))
            self.assertEqual((diff["pixels"], diff["changed_pixels"]), (256, 256))
            self.assertGreater(diff["mean_abs_delta"], 100.0)

    def test_find_selector_radio_matches_sibling_radiobutton(self):
        xml = """<hierarchy rotation="0">
          <node package="com.aidev2024.ramblerbangla.dev" text="Rambler" content-desc="" class="android.widget.TextView" bounds="[180,990][420,1060]" />
          <node package="com.aidev2024.ramblerbangla.dev" text="" content-desc="" class="android.widget.RadioButton" checked="false" bounds="[880,1060][980,1160]" />
          <node package="com.aidev2024.ramblerbangla.dev" text="Offline" content-desc="" class="android.widget.TextView" bounds="[180,1620][420,1690]" />
          <node package="com.aidev2024.ramblerbangla.dev" text="" content-desc="" class="android.widget.RadioButton" checked="true" bounds="[880,1690][980,1790]" />
        </hierarchy>"""
        nodes = self.orb.parse_nodes(xml)
        off_r = self.e2e.find_selector_radio(nodes, r"^Offline(?:\s*\(Beta\))?$", "com.aidev2024.ramblerbangla.dev")
        ram_r = self.e2e.find_selector_radio(nodes, r"^Rambler(?:\+)?$", "com.aidev2024.ramblerbangla.dev")
        self.assertIsNotNone(off_r); self.assertTrue(off_r["checked"])
        self.assertIsNotNone(ram_r); self.assertFalse(ram_r["checked"])
        beta_xml = xml.replace('text="Offline"', 'text="Offline (Beta)"')
        beta_off_r = self.e2e.find_selector_radio(self.orb.parse_nodes(beta_xml), r"^Offline(?:\s*\(Beta\))?$", "com.aidev2024.ramblerbangla.dev")
        self.assertIsNotNone(beta_off_r); self.assertTrue(beta_off_r["checked"])
        base = {"ok": True, "error": "", "ping": {"ok": True, "nativeLoaded": True, "hexSpeechLoaded": True, "process": ":offline_voice", "ortVersion": "1.28.2"}}
        self.e2e.validate_selftest_result("en", {**base, "formattedTranscript": "Hello, this is a test of offline voice typing."}, "en")
        self.e2e.validate_selftest_result("es", {**base, "formattedTranscript": "Hola, esta es una prueba de dictado sin conexión."}, "es")
        with self.assertRaises(AssertionError):
            self.e2e.validate_selftest_result("es_bad", {**base, "formattedTranscript": "xyz random noise 123"}, "es")
        self.e2e.validate_selftest_result("bn", {**base, "formattedTranscript": "আমি বাংলায় কথা বলছি আমার সোনার বাংলা।"}, "bn")
        self.e2e.validate_selftest_result("tiny_bn_uni", {**base, "formattedTranscript": "আমি বাংলায় কথা বলছি আমার সোনার বাংলা।"}, "bn_or_romanized")
        self.e2e.validate_selftest_result("tiny_bn_rom", {**base, "formattedTranscript": "Ami banglaik atabolchi Amar shonar bangla Ami tomai balubashi."}, "bn_or_romanized")
        with self.assertRaises(AssertionError):
            self.e2e.validate_selftest_result("tiny_bn_bad", {**base, "formattedTranscript": "xyz random noise 123"}, "bn_or_romanized")
        self.e2e.validate_selftest_result("nmt", {**base, "formattedTranscript": "আমি বাংলায় কথা বলছি।", "translatedText": "I am speaking Bengali."}, "nmt")
        base = {**base, "engine": "auto", "packId": "zipformer-bn-v2-int8"}
        mixed = "আজকে office এ নতুন project নিয়ে meeting আছে Final file টা email করে দিও।"
        self.e2e.validate_selftest_result("dual_mix_bn_en", {**base, "formattedTranscript": mixed}, "bn_mix")
        self.e2e.validate_selftest_result("dual_mix_bn_en", {**base, "packId": "tinyasr-bn-int4", "formattedTranscript": mixed}, "bn_mix")
        with self.assertRaises(AssertionError):
            self.e2e.validate_selftest_result("dual_mix_bn_en", {**base, "formattedTranscript": mixed.replace("file টা ", "")}, "bn_mix")
        with self.assertRaises(AssertionError):
            self.e2e.validate_selftest_result("dual_mix_bn_en", {**base, "engine": "zipformer_bn", "formattedTranscript": mixed}, "bn_mix")
        with self.assertRaises(AssertionError):
            self.e2e.validate_selftest_result("dual_mix_bad_bn_only", {**base, "formattedTranscript": "আজকে অফিসে মিটিং আছে"}, "bn_mix")
        with self.assertRaises(AssertionError):
            self.e2e.validate_selftest_result("dual_mix_bad_en_only", {**base, "formattedTranscript": "today office meeting"}, "bn_mix")
        self.e2e.validate_selftest_result("dual_en_on_bangla", {**base, "formattedTranscript": "হ্যালো দিস ইজ এ টেস্ট"}, "bn_phonetic")
        with self.assertRaises(AssertionError):
            self.e2e.validate_selftest_result("dual_en_on_bangla_bad", {**base, "formattedTranscript": "Hello this is a test"}, "bn_phonetic")
        self.assertEqual(self.e2e.VISIBLE_ASR_PACKS, ("TinyASR Bangla", "Parakeet English", "Whisper Small (99 Languages)"))
        self.assertEqual(len(self.e2e.ENGINE_SPECS), 5)
        self.assertEqual(self.e2e.NMT_SECTION_TITLE, "On-Device NMT packs (optional)")
        self.assertTrue(self.e2e.CLUTTER_PILL_RE.search("Listening offline..."))
        self.assertTrue(self.e2e.CLUTTER_PILL_RE.search("Translate"))
        self.assertFalse(self.e2e.CLUTTER_PILL_RE.search("Mic is muted or in use by another app"))
        t_pat = self.e2e.pack_row_pattern("TinyASR Bangla")
        self.assertRegex("TinyASR Bangla, tap to download", t_pat)
        self.assertRegex("TinyASR Bangla, installed, tap to manage", t_pat)
        self.assertIsNone(re.search(t_pat, "Download TinyASR Bangla, Parakeet English, or Whisper Small below."))
        nmt_pat = self.e2e.pack_row_pattern("Offline NMT: Bangla -> English")
        self.assertRegex("Offline NMT: Bangla -> English (INT8), tap to download", nmt_pat)

    def test_scan_offline_logcat_ignores_stock_dictation_jni_only(self):
        pkg = "com.aidev2024.ramblerbangla.dev"
        lc = (
            f"12-19 05:45:51.000   552   593 I ActivityManager: Start proc 3050:{pkg}/u0a209\n"
            f"12-19 05:45:54.713  3050  3178 I NativeLibHelper: Failed to load /data/user/0/{pkg}/files/temp/libdictation_jni.so due to java.lang.UnsatisfiedLinkError: not found\n"
            f"12-19 05:45:54.844  3050  3178 I NativeLibHelper: java.lang.UnsatisfiedLinkError: dlopen failed: library \"libdictation_jni.so\" not found\n"
        )
        scan = self.e2e.scan_offline_logcat_errors(lc, pkg)
        self.assertEqual(scan["art_errors"], [])
        self.assertEqual(scan["native_crashes"], [])
        lc_bad = lc + "12-19 05:46:00.000  3050  3178 W RamblerOfflineNative: java.lang.UnsatisfiedLinkError: dlopen failed: library \"libhexspeech.so\" not found\n"
        scan_bad = self.e2e.scan_offline_logcat_errors(lc_bad, pkg)
        self.assertEqual(len(scan_bad["art_errors"]), 1)
        self.assertIsNotNone(self.e2e.OFFLINE_NATIVE_LIB_RE.search("libtinyasr_jni.so"))

    def test_verify_bangla_llm_args_and_helpers(self):
        defaults = self.e2e.parse_args([])
        self.assertFalse(defaults.verify_bangla_llm)
        self.assertEqual(defaults.apk_path, "")
        parsed = self.e2e.parse_args(["--verify-bangla-llm", "--apk-path", "/tmp/test.apk"])
        self.assertTrue(parsed.verify_bangla_llm)
        self.assertEqual(parsed.apk_path, "/tmp/test.apk")

        self.assertEqual(self.e2e.LLM_PACK_QWEN3_06B_ID, "bangla-llm-qwen3-0.6b-q4km")
        self.assertEqual(self.e2e.LLM_PACK_QWEN3_17B_ID, "bangla-llm-qwen3-1.7b-q4km")
        self.assertEqual(self.e2e.LLM_PACK_06B_LABEL, "Qwen3 0.6B")
        self.assertEqual(self.e2e.LLM_PACK_17B_LABEL, "Qwen3 1.7B")
        self.assertTrue(callable(getattr(self.e2e.OfflineVoiceAiDriver, "_download_llm_pack_06b", None)))

        self.assertTrue(self.e2e.has_bangla_unicode("আজকে কেমন আছেন?"))
        self.assertFalse(self.e2e.has_bangla_unicode("Hello world 123"))
        self.assertTrue(self.e2e.is_otp_or_sensitive_text("Your OTP is 482910"))
        self.assertTrue(self.e2e.is_otp_or_sensitive_text("আপনার ওটিপি কোড ১২৩৪৫৬"))
        self.assertTrue(self.e2e.is_otp_or_sensitive_text("482910"))
        self.assertFalse(self.e2e.is_otp_or_sensitive_text("আজকে কখন মিটিং হবে?"))

        ok_llm = {
            "ok": True,
            "usedLlm": True,
            "output": "আপনি কেমন আছেন? আগামীকাল অনুগ্রহ করে আসবেন।",
            "ping": {"hexLlmAvailable": True, "process": ":offline_voice"},
        }
        self.assertIn("আপনি", self.e2e.validate_llm_selftest_result("formal", ok_llm))
        top_level_llm = {
            "ok": True,
            "usedLlm": True,
            "hexLlmAvailable": True,
            "output": "আপনি কেমন আছেন? আগামীকাল অনুগ্রহ করে আসবেন।",
        }
        self.assertIn("আপনি", self.e2e.validate_llm_selftest_result("formal_top", top_level_llm))
        with self.assertRaises(AssertionError):
            self.e2e.validate_llm_selftest_result("no_llm", {**ok_llm, "usedLlm": False})
        with self.assertRaises(AssertionError):
            self.e2e.validate_llm_selftest_result("no_bn", {**ok_llm, "output": "How are you?"})
        with self.assertRaises(AssertionError):
            self.e2e.validate_llm_selftest_result("no_hex", {**ok_llm, "ping": {"hexLlmAvailable": False}})

        self.e2e.validate_context_services_result(
            {"ok": True, "notifContext": "আজকে কখন মিটিং হবে?", "notifGranted": True, "a11yGranted": True},
            expect_a11y_granted=True,
            expect_bn_snippet="আজকে কখন মিটিং হবে?",
            reject_otp_token="482910",
        )
        with self.assertRaises(AssertionError):
            self.e2e.validate_context_services_result(
                {"ok": True, "notifContext": "আজকে কখন মিটিং হবে?", "notifGranted": False},
                expect_bn_snippet="আজকে কখন মিটিং হবে?",
            )
        self.e2e.validate_context_services_result(
            {"ok": True, "recentNotification": "আজকে কখন মিটিং হবে?", "a11yGranted": True},
            expect_a11y_granted=True,
            expect_bn_snippet="আজকে কখন মিটিং হবে?",
            reject_otp_token="482910",
        )
        with self.assertRaises(AssertionError):
            self.e2e.validate_context_services_result(
                {"ok": True, "recentNotification": "Your OTP is 482910"},
                reject_otp_token="482910",
            )
        with self.assertRaises(AssertionError):
            self.e2e.validate_context_services_result({"ok": True, "a11yGranted": False}, expect_a11y_granted=True)

        quoted = self.e2e.format_remote_shell_cmd(["am", "start", "--es", "k", "তুমি কেমন আছো? কালকে একটু আসো।"])
        self.assertEqual(quoted, "am start --es k 'তুমি কেমন আছো? কালকে একটু আসো।'")
        self.assertEqual(self.e2e.BN_DIGITS, ("১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯", "০"))
        notif_cmd = self.e2e.format_remote_shell_cmd(["su", "2000", "cmd", "notification", "post", "-t", "Bangla Chat", "rambler_e2e_bn", "আজকে কখন মিটিং হবে?"])
        self.assertEqual(notif_cmd, "su 2000 cmd notification post -t 'Bangla Chat' rambler_e2e_bn 'আজকে কখন মিটিং হবে?'")
        self.assertTrue(callable(getattr(self.e2e.OfflineVoiceAiDriver, "_post_test_notification", None)))
        e2e_src = ts.read_text("scripts/offline_voice_ai_e2e.py")
        self.e2e.validate_selftest_result(
            "tinyasr_bn",
            {
                "ok": True, "packId": "tinyasr-bn-int4",
                "formattedTranscript": "আমি বাংলায় কথা বলছি আমার সোনার বাংলা",
                "ping": {"ok": True, "nativeLoaded": True, "hexSpeechLoaded": True, "ortVersion": "1.28.2", "process": ":offline_voice"},
            },
            "bn",
        )
        with self.assertRaises(AssertionError):
            self.e2e.validate_selftest_result(
                "tinyasr_bn",
                {
                    "ok": True, "packId": "zipformer-bn-vosk-int8",
                    "formattedTranscript": "আমি বাংলায় কথা বলছি আমার সোনার বাংলা",
                    "ping": {"ok": True, "nativeLoaded": True, "hexSpeechLoaded": True, "ortVersion": "1.28.2", "process": ":offline_voice"},
                },
                "bn",
            )
        self.e2e.validate_selftest_result(
            "zipformer_bn",
            {
                "ok": True, "packId": "zipformer-bn-v2-int8",
                "formattedTranscript": "আমি বাংলায় কথা বলছি আমার সোনার বাংলা",
                "ping": {"ok": True, "nativeLoaded": True, "hexSpeechLoaded": True, "ortVersion": "1.28.2", "process": ":offline_voice"},
            },
            "bn",
        )
        with self.assertRaises(AssertionError):
            self.e2e.validate_selftest_result(
                "zipformer_bn",
                {
                    "ok": True, "packId": "zipformer-bn-vosk-int8",
                    "formattedTranscript": "আমি বাংলায় কথা বলছি আমার সোনার বাংলা",
                    "ping": {"ok": True, "nativeLoaded": True, "hexSpeechLoaded": True, "ortVersion": "1.28.2", "process": ":offline_voice"},
                },
                "bn",
            )
        self.assertIn("open_gboard_bangla_layouts(self.pkg, lambda name, _anr=None: self.snap(name)[1]", e2e_src)

        for tag, path, exp in (
            ("v41.1.1", "", False),
            ("v42.0.0", "", True),
            ("latest", "", True),
            ("", "/tmp/RamblerBangla-v41.1.1-gboard-18.5.4-arm64-v8a.apk", False),
            ("", "/tmp/RamblerBangla-v42.0.0-gboard-18.5.4-arm64-v8a.apk", True),
            ("", "", True),
        ):
            self.assertEqual(self.e2e.is_main_offline_unlocked(tag, path), exp)
        self.assertEqual(self.e2e.parse_args(["--coexist-main-tag", "v42.0.0"]).coexist_main_tag, "v42.0.0")

        lc_llm = "12-19 05:46:00.000  3050  3178 W RamblerOfflineNative: java.lang.UnsatisfiedLinkError: dlopen failed: library \"libhexllm.so\" not found\n"
        self.assertEqual(len(self.e2e.scan_offline_logcat_errors(lc_llm, "com.aidev2024.ramblerbangla.dev")["art_errors"]), 1)

    def test_await_waveform_header_diff_retries_past_swapbuffers_davey(self):
        pkg = "com.aidev2024.ramblerbangla"
        hdr = (119, 1517, 961, 1633)
        zero = {"crop_bounds": list(hdr), "pixels": 100, "changed_pixels": 0, "changed_fraction": 0.0, "mean_abs_delta": 0.0}
        live = {"crop_bounds": list(hdr), "pixels": 100, "changed_pixels": 4200, "changed_fraction": 0.42, "mean_abs_delta": 10.2}

        # 1. Immediate changed_pixels > 0 returns without retrying.
        calls, sleeps = [], []
        png, nodes, muted, diff = self.e2e.await_waveform_header_diff(
            "idle.png", "listen0.png", [], hdr, pkg,
            lambda lbl: calls.append(lbl) or (f"{lbl}.png", []),
            diff_fn=lambda _a, _b, _box: live, sleep_fn=sleeps.append,
        )
        self.assertEqual((png, nodes, muted, diff, calls, sleeps), ("listen0.png", [], None, live, [], []))

        # 2. Initial 0-pixel frame retries until SwapBuffers finishes on attempt 2.
        calls, sleeps = [], []
        diffs = {"listen0.png": zero, "offline-normal-listening-retry-1.png": zero, "offline-normal-listening-retry-2.png": live}
        png, nodes, muted, diff = self.e2e.await_waveform_header_diff(
            "idle.png", "listen0.png", [], hdr, pkg,
            lambda lbl: calls.append(lbl) or (f"{lbl}.png", []),
            diff_fn=lambda _a, b, _box: diffs[b], sleep_fn=sleeps.append,
        )
        self.assertEqual(calls, ["offline-normal-listening-retry-1", "offline-normal-listening-retry-2"])
        self.assertEqual(sleeps, [0.7, 0.7])
        self.assertEqual((png, muted, diff), ("offline-normal-listening-retry-2.png", None, live))

        # 3. Stops early and returns muted_banner when it appears on retry 1.
        calls, sleeps = [], []
        muted_node = {"pkg": pkg, "text": "Mic is muted or in use by another app", "desc": ""}
        png, nodes, muted, diff = self.e2e.await_waveform_header_diff(
            "idle.png", "listen0.png", [], hdr, pkg,
            lambda lbl: calls.append(lbl) or (f"{lbl}.png", [muted_node]),
            diff_fn=lambda _a, _b, _box: zero, sleep_fn=sleeps.append,
        )
        self.assertEqual(calls, ["offline-normal-listening-retry-1"])
        self.assertEqual(sleeps, [0.7])
        self.assertEqual((png, muted, diff), ("offline-normal-listening-retry-1.png", muted_node, zero))

        # 4. Exhausts max_retries and returns 0-pixel diff when waveform never renders.
        calls, sleeps = [], []
        png, nodes, muted, diff = self.e2e.await_waveform_header_diff(
            "idle.png", "listen0.png", [], hdr, pkg,
            lambda lbl: calls.append(lbl) or (f"{lbl}.png", []),
            diff_fn=lambda _a, _b, _box: zero, sleep_fn=sleeps.append, max_retries=3, retry_wait_s=0.5,
        )
        self.assertEqual(calls, [f"offline-normal-listening-retry-{i}" for i in (1, 2, 3)])
        self.assertEqual(sleeps, [0.5, 0.5, 0.5])
        self.assertEqual((png, muted, diff["changed_pixels"]), ("offline-normal-listening-retry-3.png", None, 0))

    def test_mic_wheel_sector_target_geometry(self):
        # At 420 dpi (2.625x) on 1080px screen, pad=330.75 -> wheelCenterX=749.25.
        rx, ry = self.e2e.mic_wheel_sector_target(1080, 1020, 1575, 2.625, "rambler_plus")
        sx, sy = self.e2e.mic_wheel_sector_target(1080, 1020, 1575, 2.625, "standard")
        ox, oy = self.e2e.mic_wheel_sector_target(1080, 1020, 1575, 2.625, "offline")
        self.assertLess(rx, sx)
        self.assertLess(sx, ox)
        self.assertLess(sy, ry)
        self.assertLess(sy, 1575)
        self.assertLess(ry, 1575)
        self.assertLess(oy, 1575)

    def test_offline_voice_ai_workflow_contract(self):
        wf = ts.read_text(".github/workflows/offline-voice-ai-e2e.yml")
        self.assertRegex(wf, r"(?m)^permissions:\s*\n\s+contents:\s+write")
        for tok in ("release_tag:", "verify_bangla_llm:", "--verify-bangla-llm", "--coexist-main-tag", "libhexllm.so.gz", "SHA256SUMS.txt", "sha256sum --check --strict", "cmd package compile -m verify -f", "scripts/offline_voice_ai_e2e.py"):
            self.assertIn(tok, wf)
        for target in re.findall(r"uses:\s*([^\s#]+)", wf):
            self.assertRegex(target, r"@[0-9a-f]{40}$")


if __name__ == "__main__":
    unittest.main()

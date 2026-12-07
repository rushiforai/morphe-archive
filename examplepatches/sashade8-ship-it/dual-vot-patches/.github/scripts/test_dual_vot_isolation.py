import json
import re
import unittest
import xml.etree.ElementTree as ET
from pathlib import Path


ROOT = Path(__file__).resolve().parents[2]
JAVA = ROOT / "extensions/youtube/src/main/java/app/morphe/extension/youtube"
PATCHES = ROOT / "patches/src/main/kotlin/app/morphe/patches/youtube/video/voiceovertranslation"
SETTINGS_PATCH = PATCHES.parents[1] / "misc/settings/SettingsPatch.kt"
RESOURCES = ROOT / "patches/src/main/resources/addresources"
YANDEX_PREFIX = "dualvot_yandex_"
OFFICIAL_LABELS = {
    "morphe_vot_screen_title",
    "morphe_vot_screen_summary",
    "morphe_vot_enabled_title",
}


class DualVoTIsolationTests(unittest.TestCase):
    def read_resources(self, path, tag):
        root = ET.parse(path).getroot()
        self.assertEqual(root.tag, "resources", path)
        entries = {}
        for element in root.findall(tag):
            name = element.attrib["name"]
            self.assertNotIn(name, entries, path)
            entries[name] = element
        return entries

    def test_settings_keep_published_keys_types_defaults_and_export_flags(self):
        contract = json.loads(
            (Path(__file__).parent / "fixtures/dual-vot-settings-2.5.0.json").read_text(encoding="utf-8")
        )
        source = (JAVA / "settings/YandexVoTSettings.java").read_text(encoding="utf-8")
        settings = re.findall(r"(?m)^\s*(public static final [^;\n]+;)", source)
        self.assertEqual(settings, contract["settings"])
        sliders = {
            name: [int(minimum), int(maximum), int(step), unit]
            for name, minimum, maximum, step, unit in re.findall(
                r'SeekBarPreference\.register\(new SeekBarConfig\(([\w.]+),\s*(\d+), (\d+), (\d+), "([^"]+)"\)\)',
                source,
            )
        }
        self.assertEqual(sliders, contract["sliders"])
        shared = (JAVA / "settings/Settings.java").read_text(encoding="utf-8")
        self.assertNotIn(YANDEX_PREFIX, shared)
        self.assertNotIn("YandexVoTSettings", shared)

    def test_host_settings_patch_registers_both_engines_before_registry_access(self):
        initializer = (PATCHES / "DualVoTSettingsPatch.kt").read_text(encoding="utf-8")
        self.assertIn('it.name == "<clinit>"', initializer)
        self.assertIn("it.value.opcode == Opcode.RETURN_VOID", initializer)
        self.assertIn("->initialize()V", initializer)
        self.assertIn("addInstructionsAtControlFlowLabel", initializer)
        host = SETTINGS_PATCH.read_text(encoding="utf-8")
        yandex = (PATCHES / "YandexVoiceOverTranslationPatch.kt").read_text(encoding="utf-8")
        self.assertIn("dualVoTSettingsPatch,", host)
        self.assertIn("voiceOverTranslationPatch,", yandex)

    def test_yandex_strings_stay_in_own_group_and_keep_both_locales(self):
        baseline_keys = None
        for locale in ("values", "values-ru-rRU"):
            with self.subTest(locale=locale):
                own = self.read_resources(RESOURCES / locale / "dualvot-youtube/strings.xml", "string")
                host = self.read_resources(RESOURCES / locale / "youtube/strings.xml", "string")
                self.assertEqual(set(own) - {key for key in own if key.startswith(YANDEX_PREFIX)}, OFFICIAL_LABELS)
                self.assertLessEqual(set(own) & set(host), OFFICIAL_LABELS)
                self.assertFalse(any(key.startswith(YANDEX_PREFIX) for key in host))
                if baseline_keys is None:
                    baseline_keys = set(own)
                else:
                    self.assertEqual(set(own), baseline_keys)
        loader = SETTINGS_PATCH.read_text(encoding="utf-8")
        self.assertLess(loader.index('addAppResources("youtube")'),
                        loader.index('addAppResources("dualvot-youtube")'))

    def test_arrays_reference_owned_strings_and_keep_configured_defaults(self):
        folder = RESOURCES / "values"
        arrays = self.read_resources(folder / "dualvot-youtube/arrays.xml", "string-array")
        strings = self.read_resources(folder / "dualvot-youtube/strings.xml", "string")
        host = self.read_resources(folder / "youtube/arrays.xml", "string-array")
        self.assertFalse(set(arrays) & set(host))
        expected_values = {
            "source_language": ["auto", "en", "fr", "de", "es", "it", "zh", "ja", "ko"],
            "target_language": ["ru", "en", "kk"],
            "timer_position": ["inside", "below", "hidden"],
        }
        self.assertEqual(
            set(arrays), {f"{YANDEX_PREFIX}{name}_{suffix}" for name in expected_values
                          for suffix in ("entries", "entry_values")}
        )
        for field, expected in expected_values.items():
            with self.subTest(field=field):
                values = arrays[f"{YANDEX_PREFIX}{field}_entry_values"].findall("item")
                labels = arrays[f"{YANDEX_PREFIX}{field}_entries"].findall("item")
                self.assertEqual([item.text for item in values], expected)
                self.assertEqual(len(labels), len(values))
                for label in labels:
                    self.assertTrue(label.text)
                    if label.text.startswith("@string/"):
                        self.assertIn(label.text.removeprefix("@string/"), strings)

    def test_direct_stream_policy_remains_independent_of_playback(self):
        requests = ROOT / (
            "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/spoof/requests"
        )
        order = (requests / "DirectStreamClients.java").read_text(encoding="utf-8")
        self.assertEqual(re.findall(r"ClientType\.([A-Z0-9_]+)", order),
                         ["TV_SIMPLY", "TV_DASH", "VISIONOS_1_03"])
        streaming = (requests / "StreamingDataRequest.java").read_text(encoding="utf-8")
        request = streaming.split("public static StreamingDataRequest fetchDirectStreamRequest(", 1)[1]
        request = request.split("\n    }", 1)[0]
        self.assertIn("DirectStreamClients.ORDER, false, true", request)
        self.assertNotIn("cache.", request)
        constructor = streaming.split("private StreamingDataRequest(", 1)[1].split("\n    }", 1)[0]
        if "playbackFetchesInProgress" in streaming:
            self.assertIn("final boolean isPlaybackFetch = !isDownload && !directStreamsOnly;", constructor)
            self.assertIn("if (isPlaybackFetch) passFetchGate(videoId);", constructor)
            self.assertIn("if (isPlaybackFetch) playbackFetchesInProgress.incrementAndGet();", constructor)
            self.assertRegex(
                constructor,
                r"} finally \{\s+if \(isPlaybackFetch\) playbackFetchesInProgress\.decrementAndGet\(\);",
            )
        else:
            self.assertIn("if (!isDownload && !directStreamsOnly) passFetchGate(videoId);", constructor)
        self.assertIn("if (!isDownload && !directStreamsOnly)", streaming)


if __name__ == "__main__":
    unittest.main()

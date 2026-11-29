import pathlib
import sys
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import manifest  # noqa: E402

ORIGINAL = """\
N: android=http://schemas.android.com/apk/res/android (line=2)
  E: manifest (line=2)
    A: package="tv.twitch.android.app" (Raw: "tv.twitch.android.app")
      E: application (line=10)
        E: provider (line=20)
          A: http://schemas.android.com/apk/res/android:authorities(0x01010018)="tv.twitch.android.app.provider" (Raw: "tv.twitch.android.app.provider")
          A: http://schemas.android.com/apk/res/android:exported(0x01010010)=false
"""

ADDED = """\
        E: activity (line=30)
          A: http://schemas.android.com/apk/res/android:name(0x01010003)="io.github.x.Settings" (Raw: "io.github.x.Settings")
            E: intent-filter (line=31)
"""


class Manifest(unittest.TestCase):
    def test_a_renamed_value_is_a_changed_attribute(self):
        patched = ORIGINAL.replace('"tv.twitch.android.app.provider"', '"x.y.provider"')
        changed, added, removed = manifest.changes(manifest.elements(ORIGINAL), manifest.elements(patched))
        self.assertEqual(changed, [("provider", "android:authorities", "tv.twitch.android.app.provider", "x.y.provider")])
        self.assertEqual((added, removed), ([], []))

    def test_an_added_element_counts_once_with_its_children(self):
        changed, added, removed = manifest.changes(manifest.elements(ORIGINAL), manifest.elements(ORIGINAL + ADDED))
        self.assertEqual(added, [("activity", "io.github.x.Settings")])
        self.assertEqual((changed, removed), ([], []))

    def test_a_removed_element_is_reported(self):
        without = "\n".join(ORIGINAL.splitlines()[:4]) + "\n"
        _, _, removed = manifest.changes(manifest.elements(ORIGINAL), manifest.elements(without))
        self.assertEqual(removed, ["removed provider "])

    def test_ledger_entries_become_changes_and_additions(self):
        ledger = {"applied": {"install.separate_app": ["Manifest manifest@package: a.b -> a.b.c"],
                              "core.settings": ["Manifest +activity: io.github.x.Settings"],
                              "core.self_repair": ["SkipIf LApp;->onCreate()V"]}}
        self.assertEqual(manifest.recorded(ledger),
                         ([("manifest", "package", "a.b", "a.b.c")], [("activity", "io.github.x.Settings")]))

    def test_unrecorded_and_missing_are_told_apart(self):
        unrecorded, missing = manifest.mismatch([("activity", "a"), ("activity", "b")], [("activity", "b"), ("activity", "c")])
        self.assertEqual((unrecorded, missing), ([("activity", "a")], [("activity", "c")]))

    def test_a_resource_reference_is_compared_by_name(self):
        names = {"0x7f110000": "mipmap/ic_launcher"}
        self.assertEqual(manifest.named("@0x7f110000", names), "@mipmap/ic_launcher")
        self.assertEqual(manifest.named("@0x7f110001", names), "@0x7f110001")
        self.assertEqual(manifest.named("ViolaTV", names), "ViolaTV")
        self.assertIsNone(manifest.named(None, names))


if __name__ == "__main__":
    unittest.main()

import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import check_upstream_japanese as check


class CheckUpstreamJapaneseTests(unittest.TestCase):
    def test_english_patch_list_does_not_stop(self):
        source = '''{"patches":[
            {"name":"NewX: One","description":"Hides promoted posts","options":[{"title":"Enable","description":"Turns it on"}]}
        ]}'''
        self.assertEqual(check.find_japanese_entries(source), [])

    def test_japanese_patch_name_stops(self):
        source = '''{"patches":[
            {"name":"NewX: 広告を非表示","description":null}
        ]}'''
        hits = check.find_japanese_entries(source)
        self.assertEqual(len(hits), 1)
        self.assertEqual(hits[0]["name"], "NewX: 広告を非表示")

    def test_japanese_option_description_stops(self):
        source = '''{"patches":[
            {"name":"NewX: One","description":"English","options":[{"title":"Enable","description":"オンにします"}]}
        ]}'''
        self.assertEqual(len(check.find_japanese_entries(source)), 1)

    def test_rejects_missing_patches_array(self):
        with self.assertRaisesRegex(ValueError, "no patches array"):
            check.find_japanese_entries('{"items":[]}')


if __name__ == "__main__":
    unittest.main()

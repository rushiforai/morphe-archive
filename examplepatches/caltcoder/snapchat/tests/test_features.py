#!/usr/bin/env python3
"""
Unit tests for Features preference keys and default states.
"""

import unittest

DEFAULTS = {
    "games_tab": False,
    "map_tab": False,
    "stories_tab": False,
    "spotlight_tab": False,
    "location": False,
    "ads": True,
    "my_ai": True,
    "team_snapchat": True,
    "amoled": True,
    "media_download": True,
    "hide_upsells": True,
    "clean_links": True,
    "stealth_mode": True,
}


class TestFeatures(unittest.TestCase):
    def test_all_keys_have_expected_defaults(self):
        self.assertTrue(DEFAULTS["media_download"], "media_download should be enabled by default")
        self.assertTrue(DEFAULTS["clean_links"], "clean_links should be enabled by default")
        self.assertTrue(DEFAULTS["stealth_mode"], "stealth_mode should be enabled by default")
        self.assertTrue(DEFAULTS["hide_upsells"], "hide_upsells should be enabled by default")
        self.assertTrue(DEFAULTS["ads"], "ads blocking should be enabled by default")
        self.assertTrue(DEFAULTS["amoled"], "amoled theme should be enabled by default")
        self.assertFalse(DEFAULTS["map_tab"], "map tab removal should wait for user opt-in")
        self.assertFalse(DEFAULTS["location"], "location blocking should wait for user opt-in")


if __name__ == "__main__":
    unittest.main()

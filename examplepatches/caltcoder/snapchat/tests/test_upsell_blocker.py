#!/usr/bin/env python3
"""
Unit tests for UpsellBlocker filter logic.
Validates Morphe Request ID 1197 (hide-upsells).
"""

import unittest


def should_hide_upsell_item(tag: str) -> bool:
    if not tag:
        return False
    lower = tag.lower()
    return any(k in lower for k in [
        "snapchat_plus",
        "snapchatplus",
        "plus_upsell",
        "plus_banner",
        "subscription_banner",
        "try_plus",
        "subscribe_plus",
    ])


class TestUpsellBlocker(unittest.TestCase):
    def test_blocks_snapchat_plus_banner(self):
        self.assertTrue(should_hide_upsell_item("snapchat_plus_header_banner"))
        self.assertTrue(should_hide_upsell_item("feed_subscription_banner"))
        self.assertTrue(should_hide_upsell_item("try_plus_cta"))

    def test_allows_normal_feed_items(self):
        self.assertFalse(should_hide_upsell_item("chat_friend_row"))
        self.assertFalse(should_hide_upsell_item("camera_shutter"))
        self.assertFalse(should_hide_upsell_item("story_snap_item"))


if __name__ == "__main__":
    unittest.main()

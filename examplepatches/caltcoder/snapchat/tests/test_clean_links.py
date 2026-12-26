#!/usr/bin/env python3
"""
Unit tests for Clean Links tracking parameter sanitizer.
Validates Morphe Request ID 1565 (clean-links).
"""

import urllib.parse
import unittest

TRACKING_PARAMS = {
    "share_id",
    "locale",
    "sid",
    "invite_id",
    "sub_id",
    "sc_channel",
    "sc_referrer",
    "timestamp",
    "session_id",
    "utm_source",
    "utm_medium",
    "utm_campaign",
    "utm_term",
    "utm_content",
}


def sanitize_url(url: str) -> str:
    parsed = urllib.parse.urlparse(url)
    if "snapchat.com" not in (parsed.netloc or ""):
        return url
    query = urllib.parse.parse_qsl(parsed.query, keep_blank_values=True)
    clean_query = [(k, v) for k, v in query if k.lower() not in TRACKING_PARAMS]
    new_query = urllib.parse.urlencode(clean_query)
    return urllib.parse.urlunparse(parsed._replace(query=new_query))


class TestCleanLinks(unittest.TestCase):
    def test_strip_share_id_and_locale(self):
        url = "https://www.snapchat.com/add/testuser?share_id=ABC123XYZ&locale=en_US"
        clean = sanitize_url(url)
        self.assertEqual(clean, "https://www.snapchat.com/add/testuser")

    def test_strip_utm_and_channel(self):
        url = "https://t.snapchat.com/mO4P3x?sc_channel=android&utm_source=share&utm_medium=copy"
        clean = sanitize_url(url)
        self.assertEqual(clean, "https://t.snapchat.com/mO4P3x")

    def test_keep_legitimate_params(self):
        url = "https://www.snapchat.com/p/12345?content_id=999&share_id=DROPME"
        clean = sanitize_url(url)
        self.assertEqual(clean, "https://www.snapchat.com/p/12345?content_id=999")

    def test_non_snapchat_url_untouched(self):
        url = "https://example.com/page?share_id=123"
        clean = sanitize_url(url)
        self.assertEqual(clean, url)

    def test_url_without_query_untouched(self):
        url = "https://www.snapchat.com/add/pasha"
        clean = sanitize_url(url)
        self.assertEqual(clean, url)


if __name__ == "__main__":
    unittest.main()

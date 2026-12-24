"""Tests for request_check.py: feed parsing, matching, and issue state.

Run from the repository root: python3 -m unittest discover -s .github/scripts -p 'test_*.py'
"""

import unittest
from xml.etree import ElementTree

import request_check

FEED = b"""<?xml version="1.0" encoding="UTF-8" ?>
<rss version="2.0"><channel>
  <title>Morphe Community Patches - Requests</title>
  <item>
    <title>Patch request: Hide premium upsells for DramaWave</title>
    <link>https://morphe-patches.software/requests?app=com.dramawave.app</link>
    <guid isPermaLink="false">request-2740</guid>
    <description>com.dramawave.app &#183; 3 votes</description>
  </item>
  <item>
    <title>App request: lares 4.0</title>
    <link>https://morphe-patches.software/requests?app=it.kseniasecurity.lares4</link>
    <guid isPermaLink="false">request-3674</guid>
    <description>it.kseniasecurity.lares4 &#183; 6 votes</description>
  </item>
  <item>
    <title>Has patches now: Bend</title>
    <link>https://morphe-patches.software/?app=com.bowerydigital.bend</link>
    <guid isPermaLink="false">request-923-done</guid>
    <description>com.bowerydigital.bend &#183; requested with 1 vote &#183; patched by Hoodles</description>
  </item>
  <item>
    <title>Updated: Lightroom supports a recent version</title>
    <link>https://morphe-patches.software/?app=com.adobe.lrmobile</link>
    <guid isPermaLink="false">request-640-done</guid>
    <description>com.adobe.lrmobile &#183; requested with 32 votes &#183; updated by Hoodles</description>
  </item>
</channel></rss>"""


class ParseTest(unittest.TestCase):
    def test_open_and_done_split(self):
        open_matchable, done_guids, total = request_check.parse_feed(FEED)
        self.assertEqual(total, 4)
        self.assertEqual({m["guid"] for m in open_matchable}, {"request-2740", "request-3674"})
        self.assertEqual(done_guids, {"request-923-done", "request-640-done"})

    def test_kind_classified(self):
        open_matchable, _, _ = request_check.parse_feed(FEED)
        kinds = {m["guid"]: m["kind"] for m in open_matchable}
        self.assertEqual(kinds, {"request-2740": "patch", "request-3674": "app"})

    def test_package_from_link(self):
        open_matchable, _, _ = request_check.parse_feed(FEED)
        packages = {m["package"] for m in open_matchable}
        self.assertEqual(packages, {"com.dramawave.app", "it.kseniasecurity.lares4"})

    def test_votes_parsed(self):
        open_matchable, _, _ = request_check.parse_feed(FEED)
        votes = {m["guid"]: m["votes"] for m in open_matchable}
        self.assertEqual(votes, {"request-2740": 3, "request-3674": 6})

    def test_doctype_rejected(self):
        hostile = b'<?xml version="1.0"?><!DOCTYPE rss [<!ENTITY x "y">]><rss><channel></channel></rss>'
        with self.assertRaises(ElementTree.ParseError):
            request_check.parse_feed(hostile)


class PackageOfTest(unittest.TestCase):
    def _item(self, xml):
        return ElementTree.fromstring(xml)

    def test_falls_back_to_description(self):
        item = self._item("<item><link>https://morphe-patches.software/requests</link>"
                          "<description>com.example.app &#183; 2 votes</description></item>")
        self.assertEqual(request_check.package_of(item), "com.example.app")


class MergeTest(unittest.TestCase):
    def match(self, guid, votes=1, kind="patch"):
        return {"guid": guid, "kind": kind, "title": f"Patch request: thing for X",
                "package": "com.x", "votes": votes, "link": "http://x", "name": "X"}

    def test_new_match_added_once(self):
        records, new = request_check.merge([], [self.match("request-1")], set(), "now")
        self.assertEqual(len(records), 1)
        self.assertEqual(len(new), 1)
        self.assertEqual(records[0]["first_seen"], "now")
        self.assertFalse(records[0]["notified"], "a new row is not yet announced")

    def test_notified_flag_persists(self):
        state, _ = request_check.merge([], [self.match("request-1")], set(), "t1")
        state[0]["notified"] = True  # a successful comment would set this
        records, new = request_check.merge(state, [self.match("request-1")], set(), "t2")
        self.assertTrue(records[0]["notified"], "notified survives a later run")
        self.assertEqual(new, [])

    def test_persistent_match_not_readded(self):
        state, _ = request_check.merge([], [self.match("request-1")], set(), "t1")
        records, new = request_check.merge(state, [self.match("request-1", votes=9)], set(), "t2")
        self.assertEqual(len(records), 1, "guid must not duplicate across runs")
        self.assertEqual(new, [], "a persistent request is not reported as new")
        self.assertEqual(records[0]["votes"], 9, "votes stay current")
        self.assertEqual(records[0]["first_seen"], "t1", "first_seen is preserved")

    def test_resolved_when_done_twin_appears(self):
        state, _ = request_check.merge([], [self.match("request-1")], set(), "t1")
        # The open request is gone from the feed; its "-done" twin is present.
        records, new = request_check.merge(state, [], {"request-1-done"}, "t2")
        self.assertTrue(records[0]["resolved"])
        self.assertEqual(records[0]["resolved_at"], "t2")
        self.assertEqual(new, [])

    def test_sorted_open_first_then_votes(self):
        state = []
        state, _ = request_check.merge(state, [self.match("request-1", votes=2),
                                               self.match("request-2", votes=5)], set(), "t1")
        self.assertEqual([r["guid"] for r in state], ["request-2", "request-1"])

    def test_not_doable_kept_after_open_rows(self):
        state, _ = request_check.merge([], [self.match("request-1", votes=9),
                                            self.match("request-2", votes=1)], set(), "t1")
        state[0]["not_doable"] = "The server decides it."
        records, new = request_check.merge(state, [self.match("request-1", votes=9),
                                                   self.match("request-2", votes=1)], set(), "t2")
        self.assertEqual(new, [], "a not doable row is never re-added")
        self.assertEqual([r["guid"] for r in records], ["request-2", "request-1"])
        self.assertEqual(records[1]["not_doable"], "The server decides it.")


class StateRoundTripTest(unittest.TestCase):
    def test_not_doable_section_rendered(self):
        records, _ = request_check.merge(
            [], [{"guid": "request-1", "kind": "patch", "title": "Patch request: Unlock X",
                  "package": "com.x", "votes": 3, "link": "http://x", "name": "X"}], set(), "now")
        records[0]["not_doable"] = "The server decides it."
        body = request_check.render_body(records, "now")
        self.assertIn("## Not doable", body)
        self.assertIn("| Unlock X | 3 | The server decides it. | <!-- request-1 -->", body)
        self.assertIn("## Open requests\n\nNone right now.", body)
        self.assertEqual(request_check.read_state(body), records)

    def test_body_state_round_trips(self):
        records, _ = request_check.merge(
            [], [{"guid": "request-1", "kind": "patch", "title": "Patch request: Hide ads for X",
                  "package": "com.x", "votes": 4, "link": "http://x", "name": "X"}], set(), "now")
        body = request_check.render_body(records, "now")
        self.assertIn("Hide ads for X", body)
        self.assertIn("<!-- request-1 -->", body)
        self.assertEqual(request_check.read_state(body), records)

    def test_read_state_empty_body(self):
        self.assertEqual(request_check.read_state(""), [])
        self.assertEqual(request_check.read_state("no state here"), [])


if __name__ == "__main__":
    unittest.main()

import unittest

from check_app_updates import is_newer, issue_text, parse_store_version, plan_issues, supported_apps

APPS = {"com.example.app": ("Example", "1.2.9")}


def issue(version, state="OPEN", number=1):
    body = issue_text("com.example.app", "Example", "1.2.9", version)[-1]
    return {"number": number, "state": state, "body": body}


def plan(store, *issues, apps=APPS):
    return plan_issues(apps, {"com.example.app": store} if store else {}, issues)


class CheckAppUpdatesTest(unittest.TestCase):
    def test_reads_only_the_version_next_to_the_sdk_levels(self):
        page = '"1.2.8",null,[[["vaf_battery"]]],null,[[["1.2.9 (G)"]],[[[36]],[[[26,"8.0"]]]]],null'
        self.assertEqual("1.2.9 (G)", parse_store_version(page))

    def test_rejects_a_page_without_one_clear_version(self):
        entry = '[[["{}"]],[[[36]],[[[26,"8.0"]]]]]'
        for page in ("", entry.format("Varies with device"), entry.format("1.0") + entry.format("2.0")):
            with self.assertRaises(ValueError):
                parse_store_version(page)

    def test_compares_versions_by_number(self):
        self.assertTrue(is_newer("1.2.10", "1.2.9"))
        self.assertTrue(is_newer("1.3", "1.2.9"))
        self.assertTrue(is_newer("26.09.02 (H)", "26.09.02 (G)"))
        self.assertFalse(is_newer("1.2.9", "1.2.9"))
        self.assertFalse(is_newer("1.2.8", "1.2.9"))

    def test_takes_the_newest_supported_version_of_each_app(self):
        targets = [{"version": "1.2.9"}, {"version": "1.2.10"}]
        app = {"packageName": "com.example.app", "name": "Example", "targets": targets}
        patches = [{"compatiblePackages": [app]}, {"compatiblePackages": None}]
        self.assertEqual({"com.example.app": ("Example", "1.2.10")}, supported_apps(patches))

    def test_opens_an_issue_only_for_a_newer_version(self):
        self.assertEqual(({"com.example.app": "1.2.10"}, {}, []), plan("1.2.10"))
        for store in ("1.2.9", "1.2.8", None):
            self.assertEqual(({}, {}, []), plan(store))

    def test_keeps_one_issue_per_app(self):
        self.assertEqual(({}, {}, []), plan("1.2.10", issue("1.2.10")))
        self.assertEqual(({}, {1: ("com.example.app", "1.2.11")}, []), plan("1.2.11", issue("1.2.10")))

    def test_keeps_the_issue_when_the_store_goes_back_or_fails(self):
        for store in ("1.2.10", "1.2.9", None):
            self.assertEqual(({}, {}, []), plan(store, issue("1.2.11")))

    def test_skips_a_version_closed_by_hand_until_the_next_one(self):
        self.assertEqual(({}, {}, []), plan("1.2.10", issue("1.2.10", "CLOSED")))
        self.assertEqual(({"com.example.app": "1.2.11"}, {}, []), plan("1.2.11", issue("1.2.10", "CLOSED")))

    def test_closes_the_issue_once_the_version_is_supported(self):
        apps = {"com.example.app": ("Example", "1.2.10")}
        self.assertEqual(({}, {}, [1]), plan("1.2.10", issue("1.2.10"), apps=apps))


if __name__ == "__main__":
    unittest.main()

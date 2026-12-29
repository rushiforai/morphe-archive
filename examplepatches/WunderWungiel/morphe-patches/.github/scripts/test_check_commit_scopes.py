import unittest

from check_commit_scopes import check, names_app

APPS = ["Habit Tracker - Flame", "Niagara Launcher", "StepsApp"]


class CheckCommitScopesTest(unittest.TestCase):
    def test_accepts_the_app_name_with_or_without_a_patch(self):
        for scope in ("Niagara Launcher", "niagara-launcher", "Niagara Launcher - Unlock premium"):
            self.assertTrue(names_app(scope, APPS), scope)

    def test_rejects_a_name_that_manager_does_not_know(self):
        for scope in ("niagara", "flame", "Niagara Luncher - Unlock premium", "-"):
            self.assertFalse(names_app(scope, APPS), scope)

    def test_accepts_an_app_with_a_dash_only_without_a_patch(self):
        self.assertTrue(names_app("Habit Tracker - Flame", APPS))
        self.assertFalse(names_app("Habit Tracker - Flame - Unlock premium", APPS))

    def test_requires_every_app_in_a_list_to_be_known(self):
        self.assertTrue(names_app("StepsApp, Niagara Launcher", APPS))
        self.assertFalse(names_app("StepsApp, niagara", APPS))

    def test_separates_unknown_apps_from_commits_without_an_app(self):
        subjects = [
            "feat(StepsApp): a",
            "fix(niagara): b",
            "feat(flame)!: c",
            "fix: d",
            "docs(niagara): e",
            "chore: Release v1.0.0 [skip ci]",
        ]
        self.assertEqual((["fix(niagara): b", "feat(flame)!: c"], ["fix: d"]), check(subjects, APPS))


if __name__ == "__main__":
    unittest.main()

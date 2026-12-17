import importlib.util
import os
import unittest

os.environ.setdefault("GITHUB_REPOSITORY", "owner/repo")
os.environ.setdefault("GITHUB_TOKEN", "test")
os.environ.setdefault("GITHUB_EVENT_PATH", "/dev/null")
spec = importlib.util.spec_from_file_location("issue_bot", ".github/scripts/issue_bot.py")
bot = importlib.util.module_from_spec(spec)
spec.loader.exec_module(bot)


def form_body(**fields):
    return "\n".join("### " + key + "\n\n" + value for key, value in fields.items())


class IssueBotTests(unittest.TestCase):
    def test_bug_requires_only_core_reproduction_fields(self):
        absent = bot.missing("")
        self.assertEqual(absent, bot.BUG_FIELDS)
        body = form_body(**{
            "App name": "Google Maps",
            "Android package name": "com.google.android.apps.maps",
            "Morphe patch name": "Hide bottom navigation",
            "App version installed": "26.48",
            "What happened?": "The bottom bar remains visible",
            "Steps to reproduce": "Enable the patch and launch the app",
        })
        self.assertEqual(bot.missing(body), [])

    def test_logs_and_environment_details_are_optional(self):
        self.assertNotIn("Error logs", bot.missing(""))
        self.assertNotIn("Android version", bot.missing(""))
        self.assertNotIn("Device make and model", bot.missing(""))

    def test_optional_source_must_be_a_url_when_provided(self):
        absent = bot.missing(form_body(**{"APK download source and direct link": "APKMirror"}))
        self.assertIn("A direct URL to the APK source", absent)

    def test_new_app_requires_name_url_and_patch_ideas(self):
        body = form_body(**{
            "App name": "Example App",
            "App URL": "https://play.google.com/store/apps/details?id=example.app",
            "Patches wanted": "Remove ads; add theme options",
        })
        self.assertEqual(bot.missing(body, bot.NEW_APP_FIELDS), [])
        self.assertEqual(bot.missing("", bot.NEW_APP_FIELDS), bot.NEW_APP_FIELDS)

    def test_new_app_rejects_invalid_url(self):
        body = form_body(**{"App name": "Example", "App URL": "not a link", "Patches wanted": "Remove ads"})
        self.assertTrue(any("valid HTTPS URL" in item for item in bot.missing(body, bot.NEW_APP_FIELDS)))

    def test_missing_patch_requires_name_url_and_requested_patch(self):
        body = form_body(**{
            "App name": "Google Maps",
            "App URL": "https://play.google.com/store/apps/details?id=com.google.android.apps.maps",
            "Patch wanted": "Hide the bottom navigation bar",
        })
        self.assertEqual(bot.missing(body, bot.NEW_PATCH_FIELDS), [])

    def test_feature_request_has_two_required_fields(self):
        body = form_body(**{"App name": "YouTube Music", "Feature requested": "Add playback speed control"})
        self.assertEqual(bot.missing(body, bot.FEATURE_FIELDS), [])
        self.assertEqual(bot.missing("", bot.FEATURE_FIELDS), bot.FEATURE_FIELDS)

    def test_question_requires_question_text_only(self):
        self.assertEqual(bot.missing("", bot.QUESTION_FIELDS), ["Question"])
        self.assertEqual(bot.missing(form_body(**{"Question": "How do I install patches?"}), bot.QUESTION_FIELDS), [])

    def test_bug_title_format(self):
        issue = {"title": "Bug: wrong format", "body": form_body(**{
            "App name": "Google Maps",
            "What happened?": "Compass button disappears after patch",
        })}
        self.assertEqual(bot.format_title(issue, "bug"), "bug: Google Maps - Compass button disappears after patch")

    def test_bug_title_falls_back_to_patch_name(self):
        issue = {"title": "wrong", "body": form_body(**{
            "App name": "Maps",
            "Morphe patch name": "Hide bottom navigation",
        })}
        self.assertEqual(bot.format_title(issue, "bug"), "bug: Maps - Hide bottom navigation")

    def test_feature_title_format(self):
        issue = {"title": "Feature: wrong", "body": form_body(**{
            "App name": "YouTube Music",
            "Feature requested": "Add remote playback controls",
        })}
        self.assertEqual(bot.format_title(issue, "feature"), "feat: YouTube Music - Add remote playback controls")

    def test_new_app_title_format(self):
        issue = {"title": "wrong", "body": form_body(**{
            "App name": "Example App",
            "Patches wanted": "Remove ads",
        })}
        self.assertEqual(bot.format_title(issue, "new-app"), "new-app: Example App - Remove ads")

    def test_new_patch_title_format(self):
        issue = {"title": "wrong", "body": form_body(**{
            "App name": "Google Maps",
            "Patch wanted": "Hide bottom navigation",
        })}
        self.assertEqual(bot.format_title(issue, "new-patch"), "new-patch: Google Maps - Hide bottom navigation")

    def test_question_title_format(self):
        issue = {"title": "wrong", "body": form_body(**{"Question": "How do I install a patch?"})}
        self.assertEqual(bot.format_title(issue, "question"), "question: How do I install a patch?")

    def test_summary_skips_app_url_and_uses_the_request(self):
        issue = {"title": "feat: Idle Ball Escape: Smash Rings - old", "body": form_body(**{
            "App name": "Idle Ball Escape: Smash Rings",
            "Feature requested": "https://play.google.com/store/apps/details?id=example.app\n\n(free purchases and no ads please, thank you)",
        })}
        self.assertEqual(
            bot.format_title(issue, "feature"),
            "feat: Idle Ball Escape: Smash Rings - free purchases and no ads please, thank you",
        )

    def test_legacy_bug_form_is_not_reclassified(self):
        issue = {"title": "bug: Timemark - photo code missing", "body": form_body(**{
            "Bug description": "Photos do not include the code.",
            "Error logs": "_No response_",
        })}
        self.assertTrue(bot.legacy_form(issue, "bug"))

    def test_legacy_feature_form_is_not_reclassified(self):
        issue = {"title": "feat: aodNotify - support alternate app variant", "body": form_body(**{
            "Feature description": "Please support this alternate version.",
            "Motivation": "The apps are very similar.",
        })}
        self.assertTrue(bot.legacy_form(issue, "feature"))

    def test_app_update_is_not_reformatted(self):
        issue = {"title": "Update Example App to v2", "labels": [{"name": "app-update"}]}
        self.assertEqual(bot.issue_kind(issue), "app-update")


if __name__ == "__main__":
    unittest.main()

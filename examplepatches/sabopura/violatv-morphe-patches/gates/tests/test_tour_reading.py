"""How the tour reads screens (gates/tour.py, tour_check.py), without the registry: the regression map's copies of gates/
run these (gates/regressions/tooling.json)."""
import pathlib
import sys
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import tour_check as check  # noqa: E402


class CommaTitles(unittest.TestCase):
    def test_a_title_with_a_comma_of_its_own_is_read(self):
        # "Emote, badge and GIF size" was read as "Emote" and never found (2026-12-01).
        nodes = [{"text": "", "desc": "", "id": "", "class": "View", "bounds": (0, 1694, 1080, 2028), "checkable": True, "checked": True},
                 {"text": "Emote, badge and GIF size", "desc": "", "id": "", "class": "TextView", "bounds": (47, 1726, 904, 1787),
                  "checkable": False, "checked": False}]
        self.assertEqual({"chat.image_size": True}, check.features_on(nodes, {"Emote, badge and GIF size": "chat.image_size"}))

    def test_a_description_that_says_the_state_after_a_comma_is_read(self):
        nodes = [{"text": "", "desc": "Chat text and rows, on", "id": "", "class": "View", "bounds": (0, 0, 10, 10),
                  "checkable": True, "checked": True}]
        self.assertEqual({"chat.look": True}, check.features_on(nodes, {"Chat text and rows": "chat.look"}))


class WelcomeSheet(unittest.TestCase):
    @staticmethod
    def node(id_="", text="", bounds=(0, 0, 10, 10)):
        return {"id": id_, "text": text, "desc": "", "class": "android.widget.TextView", "bounds": bounds}

    def test_the_signed_out_welcome_sheet_is_found(self):
        import tour
        nodes = [self.node("design_bottom_sheet", bounds=(0, 1092, 1080, 2400)), self.node(text="Welcome to Twitch", bounds=(42, 1759, 1038, 1834)),
                 self.node(text="Sign Up", bounds=(466, 2101, 615, 2152)), self.node(text="Log In", bounds=(480, 2238, 600, 2289))]
        self.assertTrue(tour.welcome_sheet(nodes))

    def test_the_start_screens_buttons_are_not_a_sheet(self):
        import tour
        nodes = [self.node("login_button", "Log In", (42, 2232, 519, 2358)), self.node("sign_up_button", "Sign Up", (561, 2232, 1038, 2358))]
        self.assertFalse(tour.welcome_sheet(nodes))

    def test_another_sheet_is_left_open(self):
        import tour
        nodes = [self.node("design_bottom_sheet", bounds=(0, 1092, 1080, 2400)), self.node(text="Quality", bounds=(42, 1200, 600, 1300))]
        self.assertFalse(tour.welcome_sheet(nodes))


if __name__ == "__main__":
    unittest.main()

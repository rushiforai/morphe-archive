import pathlib
import sys
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import upgrade  # noqa: E402

FEATURES = """
    public static final String[] KEYS = {
        "a.one",
        "a.two",
        "a.three",
    };
    public static final int[] GROUP = {
        1,
        1,
        2,
    };
    public static final boolean[] SWITCH = {
        true,
        true,
        true,
    };
    public static final boolean[] DEFAULT_ON = {
        true,
        false,
        false,
    };
    public static final String[] TITLE_EN = {
        "One",
        "Two",
        "Three",
    };
    public static final String[] CHOICE_KEYS = {
        "a.size",
        "a.mode",
        "a.strength",
    };
    public static final int[] CHOICE_FEATURE = {
        0,
        1,
        1,
    };
    public static final String[] CHOICE_TITLE_EN = {
        "Size",
        "Mode",
        "Strength",
    };
    public static final String[] CHOICE_DEFAULT = {
        "small",
        "all",
        "10",
    };
    public static final boolean[] CHOICE_SLIDER = {
        false,
        false,
        true,
    };
    public static final String[][] CHOICE_VALUES = {
        {"small", "large"},
        {"all", "some", "none"},
        {"10", "20"},
    };
    public static final String[][] CHOICE_LABELS_EN = {
        {"Small", "Large"},
        {"All", "Some", "None"},
        {"10%", "20%"},
    };
    public static final String[] LIST_KEYS = {
        "a.words",
        "a.names",
    };
    public static final int[] LIST_FEATURE = {
        1,
        1,
    };
    public static final String[] LIST_TITLE_EN = {
        "Words",
        "Names",
    };
    public static final String[] LIST_HINT_EN = {
        "A word per line",
        "A name per line",
    };
    public static final int[] LIST_SHOWN_BY = {
        -1,
        1,
    };
    public static final String[] LIST_SHOWN_WHEN = {
        null,
        "some",
    };
    public static final String[] CHECK_KEYS = {
        "a.check",
        "a.again",
    };
    public static final int[] CHECK_FEATURE = {
        0,
        1,
    };
    public static final String[] CHECK_TITLE_EN = {
        "Hide",
        "Hide",
    };
    public static final boolean[] CHECK_DEFAULT = {
        true,
        false,
    };
"""


def node(text="", desc="", cls="android.widget.TextView", bounds=(0, 0, 100, 10), checkable=False, checked=False):
    return {"text": text, "desc": desc, "class": cls, "bounds": bounds, "checkable": checkable, "checked": checked, "id": "",
            "package": "", "clickable": False}


def switch_row(title, checked, top):
    """A switch row as ViolaTV's settings draw one: the checkable row, its title inside it."""
    return [node(cls="android.widget.Switch", bounds=(0, top, 1000, top + 100), checkable=True, checked=checked),
            node(title, bounds=(10, top + 10, 500, top + 40)), node("What it does", bounds=(10, top + 50, 500, top + 90))]


def check_row(title, checked, top):
    return [node(cls="android.widget.CheckBox", bounds=(0, top, 1000, top + 60), checkable=True, checked=checked),
            node(title, bounds=(10, top + 10, 500, top + 50))]


class Schema(unittest.TestCase):
    def test_reads_every_kind_of_setting_from_the_generated_features(self):
        keys = upgrade.schema(FEATURES)
        self.assertEqual(("bool", True, None), keys["a.one"])
        self.assertEqual(("choice", "small", ["small", "large"]), keys["a.size"])
        self.assertEqual("list", keys["a.words"][0])
        self.assertEqual(("bool", True, None), keys["a.check"])
        self.assertIn(upgrade.PAUSED, keys)
        self.assertEqual([1, 1, 2], upgrade.arrays(FEATURES)["GROUP"])
        self.assertEqual([-1, 1], upgrade.arrays(FEATURES)["LIST_SHOWN_BY"])
        # A null item keeps its place: the lists' arrays line up by index (the first S4 run fell over without it).
        self.assertEqual([None, "some"], upgrade.arrays(FEATURES)["LIST_SHOWN_WHEN"])

    def test_a_key_that_changed_type_is_found(self):
        old = upgrade.schema(FEATURES)
        new = dict(old, **{"a.size": ("bool", False, None)})
        self.assertEqual(["a.size"], upgrade.retyped(old, new))
        self.assertEqual([], upgrade.retyped(old, old))


class Values(unittest.TestCase):
    def test_every_setting_gets_a_value_other_than_its_default(self):
        old = upgrade.schema(FEATURES)
        values = upgrade.other_values(old)
        self.assertEqual(False, values["a.one"])
        self.assertEqual("large", values["a.size"])
        self.assertTrue(values["a.words"])
        self.assertTrue(values[upgrade.PAUSED])

    def test_every_switch_on_keeps_the_rest_and_shows_a_list_its_choice_hides(self):
        a = upgrade.arrays(FEATURES)
        new = upgrade.schema(FEATURES)
        # The old file has no a.three and no a.again: new in this version, they are written too.
        values = {k: v for k, v in upgrade.other_values(new).items() if k not in ("a.three", "a.again")}
        on = upgrade.every_switch_on(values, a, new)
        self.assertTrue(on["a.one"] and on["a.two"] and on["a.three"])
        self.assertTrue(on["a.again"], "a key new in this version at a value other than its default")
        self.assertFalse(on[upgrade.PAUSED])
        self.assertEqual("some", on["a.mode"], "the value that shows the list of names, other than the default")
        self.assertEqual(values["a.check"], on["a.check"])
        self.assertEqual(values["a.words"], on["a.words"])

    def test_the_written_file_holds_each_value_by_its_type(self):
        text = upgrade.preferences_xml({"a.one": False, "a.size": "large"})
        self.assertIn('<boolean name="a.one" value="false" />', text)
        self.assertIn('<string name="a.size">large</string>', text)

    def test_a_choice_no_longer_offered_reads_its_default_and_a_new_key_its_default(self):
        old = {"a.size": "medium"}
        new = {"a.size": ("choice", "small", ["small", "large"]), "b.new": ("bool", True, None)}
        self.assertEqual({"a.size": "small", "b.new": True}, upgrade.expected(old, new))


class Screen(unittest.TestCase):
    def test_update_reads_each_section_before_the_next_one_closes_it(self):
        import tempfile
        from unittest import mock

        a = upgrade.arrays(FEATURES)
        a["SWITCH"][2] = False
        clipped = node(desc="Partial, 1 item, expand", bounds=(20, 100, 980, 147))
        first = node(desc="Playback, 1 item, expand", bounds=(20, 150, 980, 198))
        second = node(desc="Controls, 2 items, expand", bounds=(20, 210, 980, 310))
        moved = dict(second, bounds=(20, 510, 980, 610))
        help_button = node(desc="Help, expand", bounds=(20, 0, 980, 100))
        last = [first] + switch_row("Two", False, 400)
        screens = [[], [help_button, clipped, first, second], switch_row("Short", True, 200) + [moved], last, last]
        with tempfile.TemporaryDirectory() as folder, mock.patch.object(upgrade.time, "sleep"), \
                mock.patch.object(upgrade.tour, "titles", return_value=({"Short": "a.one"}, set())), \
                mock.patch.object(upgrade.smoke, "adb", return_value="1080x2400") as adb, \
                mock.patch.object(upgrade, "nodes_now", side_effect=[("xml", nodes) for nodes in screens]):
            shown = upgrade.read_screen("serial", "pkg", a, pathlib.Path(folder))
        self.assertEqual({"a.one": True, "a.two": False}, shown["values"])
        self.assertEqual([(500, 174), (500, 560)], [c.args[-2:] for c in adb.call_args_list if "tap" in c.args])

    def test_upgrade_reads_order_and_visibility_from_complete_consistent_switches(self):
        a = upgrade.arrays(FEATURES)
        a["LIST_KEYS"][0] = upgrade.HOLD
        values = upgrade.other_values({upgrade.HOLD: ("list", "", None), upgrade.HIDDEN: ("list", "", None)})
        self.assertEqual("audio_only\nsleep_timer\nchapters", values[upgrade.HIDDEN])
        labels = ["Chapters", "Speed", "Mute", "Reload", "Quality", "Sleep", "Lock", "Danmaku", "Captions", "Audio", "Catch up"]
        rows = [node(label, cls="android.widget.Switch", checkable=True, checked=i in (0, 2, 4, 7))
                for i, label in enumerate(labels)]
        parts = [switch_row("Two", True, 10) + rows[:6], rows[4:]]
        self.assertEqual(values[upgrade.HOLD], upgrade.page_values(parts, a, 1)[upgrade.HOLD])
        self.assertNotIn(upgrade.HOLD, upgrade.page_values(parts[:1], a, 1))
        self.assertNotIn(upgrade.HOLD, upgrade.page_values([switch_row("Two", False, 10) + rows], a, 1))
        self.assertNotIn(upgrade.HOLD, upgrade.tool_values([rows[:-1] + [dict(rows[-1], checkable=False)]], upgrade.HOLD))
        self.assertEqual({}, upgrade.tool_values(parts + [[dict(rows[0], checked=False)]], upgrade.HOLD))
        visible = [dict(row, checked=row["text"] != "Reload") for row in rows]
        self.assertEqual({upgrade.HIDDEN: "reload"}, upgrade.tool_values([visible], upgrade.HIDDEN))
        self.assertEqual(((200, 50), True),
                         upgrade.reveal_target([node("Edit hold menu  ⌄", bounds=(0, 0, 400, 100))]))

    def test_upgrade_expects_the_factory_launcher_only_for_empty_storage(self):
        a = upgrade.arrays(FEATURES)
        a["LIST_KEYS"][0] = upgrade.HOLD
        reads = upgrade.other_values(upgrade.schema(FEATURES))
        reads.update({"a.two": True, "playback.speed": True, "playback.mute_lock": True, upgrade.HOLD: ""})
        expected = upgrade.must_show(reads, a, {"a.two"})
        self.assertEqual(["mute", "danmaku", "speed", "quality", "sleep_timer"],
                         [v for v in expected[upgrade.HOLD].splitlines() if not v.startswith("-")])
        reads[upgrade.HOLD] = "reload\n-mute"
        self.assertEqual("reload\n-mute", upgrade.must_show(reads, a, {"a.two"})[upgrade.HOLD])

    a = upgrade.arrays(FEATURES)

    def page(self):
        """Group 1's page scrolled in two parts under a title bar that stays put: One (on) with its choice and check, Two
        (on) with its own check of the same title, its choice, slider and lists. The second part is the page 500 lower:
        it starts at Two's check, Two's switch row scrolled away above."""
        bar = [node("Interface", bounds=(0, 0, 1000, 90))]
        first = (bar + switch_row("One", True, 100) + [node(cls="android.widget.Spinner", desc="Size, Large", bounds=(0, 210, 1000, 260))]
                 + check_row("Hide", False, 270) + switch_row("Two", True, 340)
                 + [node(cls="android.widget.Spinner", desc="Mode, Some", bounds=(0, 450, 1000, 500))]
                 + check_row("Hide", True, 510) + [node("Strength", bounds=(0, 580, 300, 600)), node("20%", bounds=(400, 580, 500, 600))])
        second = (bar + check_row("Hide", True, 10)
                  + [node("Strength", bounds=(0, 80, 300, 100)), node("20%", bounds=(400, 80, 500, 100)),
                     node(cls="android.widget.SeekBar", desc="Strength", bounds=(0, 105, 1000, 130)),
                     node("Words", bounds=(0, 140, 300, 160)), node("w1\nw2", cls="android.widget.EditText", bounds=(0, 165, 1000, 210)),
                     node("Names", bounds=(0, 220, 300, 240)), node("n1", cls="android.widget.EditText", bounds=(0, 245, 1000, 290))])
        return [first, second]

    def test_a_page_reads_its_switches_choices_checks_sliders_and_lists(self):
        found = upgrade.page_values(self.page(), self.a, 1)
        self.assertEqual({"a.one": True, "a.size": "large", "a.check": False, "a.two": True, "a.mode": "some", "a.again": True,
                          "a.strength": "20", "a.words": "w1\nw2", "a.names": "n1"}, found)

    def test_a_slider_whose_title_scrolled_off_keeps_the_value_read_with_it(self):
        # Read whole in the first part, the slider stays at the top of the next with its title gone above: the title bar
        # was taken for its value there (Q6-W6).
        first = self.page()[0] + [node(cls="android.widget.SeekBar", desc="Strength", bounds=(0, 605, 1000, 630))]
        second = [node("Interface", bounds=(0, 0, 1000, 90)), node(cls="android.widget.SeekBar", desc="Strength", bounds=(0, 95, 1000, 120))]
        self.assertEqual("20", upgrade.page_values([first, second], self.a, 1)["a.strength"])
        self.assertNotIn("a.strength", upgrade.page_values([second], self.a, 1), "never read whole")

    def test_the_parts_are_placed_on_the_page_by_what_moved_not_by_the_title_bar(self):
        self.assertEqual([0, 500], upgrade.offsets(self.page()))
        self.assertEqual([0, None, None], upgrade.offsets([self.page()[0], [node("other")], self.page()[1]]))

    def test_a_title_two_rows_share_is_left_out_where_its_switch_cannot_be_told(self):
        # The second part shares no text with the first: its "Hide" check could be One's or Two's.
        second = [n for n in self.page()[1] if n["text"] not in ("Interface", "Strength", "20%")]
        found = upgrade.page_values([self.page()[0][:-2], second], self.a, 1)
        self.assertEqual(True, found["a.again"], "read in the first part, under Two's switch row")
        found = upgrade.page_values([self.page()[0][:9], second], self.a, 1)
        self.assertNotIn("a.again", found)
        self.assertEqual(False, found["a.check"])

    def test_a_list_is_told_by_its_hint_and_an_empty_one_reads_empty(self):
        # The field's title is cut off above the part, and uiautomator gives an empty field its hint as its text.
        part = switch_row("Two", True, 0) + [dict(node("A name per line", cls="android.widget.EditText", bounds=(0, 300, 1000, 350)),
                                                   hint="A name per line")]
        self.assertEqual({"a.two": True, "a.names": ""}, upgrade.page_values([part], self.a, 1))
        cut = [dict(node("x\ny", cls="android.widget.EditText", bounds=(0, 0, 1000, 50)), hint="A word per line")]
        self.assertEqual({"a.words": "x\ny", "a.two": True}, upgrade.page_values([cut, switch_row("Two", True, 100)], self.a, 1))
        self.assertEqual({"a.two": False}, upgrade.page_values([cut, switch_row("Two", False, 100)], self.a, 1),
                         "nothing shows under a switch that is off")

    def test_another_groups_rows_are_not_read(self):
        self.assertEqual({}, upgrade.page_values([switch_row("Three", True, 0)], self.a, 1))
        self.assertEqual({"a.three": True}, upgrade.page_values([switch_row("Three", True, 0)], self.a, 2))

    def test_the_screen_must_show_each_patched_switch_and_what_is_under_those_on(self):
        reads = upgrade.expected(upgrade.other_values(upgrade.schema(FEATURES)), upgrade.schema(FEATURES))
        show = upgrade.must_show(reads, self.a, {"a.one", "a.two"})
        self.assertEqual({"a.one": False, "a.two": True, "a.mode": "some", "a.strength": "20", "a.again": True,
                          "a.words": reads["a.words"], "a.names": reads["a.names"]}, show)
        reads["a.mode"] = "none"
        self.assertNotIn("a.names", upgrade.must_show(reads, self.a, {"a.two"}), "hidden by its choice")
        # A choice hidden by another choice (Choice.onlyWhen, e.g. clear_stage.pin1 when place != bar).
        gated = dict(self.a, CHOICE_SHOWN_BY=[-1, -1, 1], CHOICE_SHOWN_WHEN=[None, None, "all"])
        self.assertNotIn("a.strength", upgrade.must_show(reads, gated, {"a.two"}), "choice hidden by its choice")
        reads["a.mode"] = "all"
        self.assertIn("a.strength", upgrade.must_show(reads, gated, {"a.two"}))

    def test_a_ledger_without_a_switched_feature_or_naming_too_few_fails(self):
        # Nothing applied with a switch: the screen check passed on the pause alone (Q6-W6).
        every = {key: [] for f, key in enumerate(self.a["KEYS"]) if self.a["SWITCH"][f]}
        self.assertEqual(["the new app applies no feature with a switch: its settings screen would check nothing"],
                         upgrade.ledger_problems({"applied": {}, "skipped": every}, self.a))
        self.assertEqual(2, len(upgrade.ledger_problems({"applied": {}, "skipped": {}}, self.a)))
        self.assertEqual([], upgrade.ledger_problems({"applied": every, "skipped": {}}, self.a))
        some = dict(list(every.items())[:1])
        self.assertEqual(1, len(upgrade.ledger_problems({"applied": some, "skipped": {}}, self.a)))
        rest = {key: "no target" for key in every if key not in some}
        self.assertEqual([], upgrade.ledger_problems({"applied": some, "skipped": rest}, self.a))

    def test_a_value_missing_or_other_than_the_file_and_a_wrong_pause_fail(self):
        show = {"a.one": False, "a.size": "large"}
        self.assertEqual([], upgrade.screen_problems("x", {"paused": True, "values": dict(show)}, show, True))
        problems = upgrade.screen_problems("x", {"paused": False, "values": {"a.one": True}}, show, True)
        self.assertEqual(["x: the settings screen does not say ViolaTV is paused", "x: a.one shows True, the file holds False",
                          "x: a.size is not on its settings page"], problems)

    def test_a_version_that_reads_no_setting_shows_the_defaults_and_fails(self):
        schema = upgrade.schema(FEATURES)
        values = upgrade.other_values(schema)
        defaults = upgrade.expected({}, schema)
        show = upgrade.must_show(upgrade.expected(values, schema), self.a, {"a.one", "a.two", "a.three"})
        shown = {"paused": False, "values": upgrade.must_show(defaults, self.a, {"a.one", "a.two", "a.three"})}
        self.assertTrue(upgrade.screen_problems("x", shown, show, True))

    def test_reveal_target_taps_preview_collapse_folded_controls_and_secret_show_only_when_unclipped(self):
        # Clipped buttons (<48px tall) and ⓘ details buttons ("Show details for ...") are ignored.
        clipped = node(upgrade.ADVANCED_CLOSED, bounds=(40, 2310, 600, 2337))
        details = node("\u24d8", desc="Show details for Live captions", bounds=(800, 500, 926, 626))
        self.assertIsNone(upgrade.reveal_target([clipped, details]))
        # Preview collapse does not mark mid-scroll layout shift.
        preview = node(upgrade.HIDE_PREVIEW, desc=upgrade.HIDE_PREVIEW, bounds=(723, 294, 1033, 420))
        self.assertEqual(((878, 357), False), upgrade.reveal_target([details, preview]))
        # Folded sub-controls toggle marks a layout shift so mid-page expansion triggers a clean top-to-bottom pass.
        advanced = node(upgrade.ADVANCED_CLOSED, desc=upgrade.ADVANCED_CLOSED, bounds=(40, 900, 700, 1026))
        self.assertEqual(((370, 963), True), upgrade.reveal_target([advanced]))
        # Secret list Show toggle reveals raw stored value without shifting layout; once toggled to Hide, it stops.
        secret_show = node("Show", desc="Show DeepL API key", bounds=(900, 1200, 1030, 1326))
        secret_hide = node("Hide", desc="Hide DeepL API key", bounds=(900, 1200, 1030, 1326))
        self.assertEqual(((965, 1263), False), upgrade.reveal_target([secret_show]))
        self.assertIsNone(upgrade.reveal_target([secret_hide]))


class Log(unittest.TestCase):
    package = "tv.twitch.android.app.violatv"
    started = f"I ViolaTV : started in {package}; patches: {{}}"

    def test_a_clean_start_passes(self):
        self.assertEqual([], upgrade.log_problems(self.started, self.package, "new"))

    def test_a_crash_and_a_start_again_an_anr_or_an_app_not_running_fail(self):
        self.assertEqual(["new: ViolaTV's start hook ran 2 times"],
                         upgrade.log_problems(self.started + "\n" + self.started, self.package, "new"))
        self.assertTrue(upgrade.log_problems(self.started + f"\nE ActivityManager: ANR in {self.package}", self.package, "new"))
        self.assertEqual(["new: the app is not running after its start"],
                         upgrade.log_problems(self.started, self.package, "new", running=False))
        self.assertTrue(upgrade.log_problems("", self.package, "new"))


if __name__ == "__main__":
    unittest.main()

import io
import json
import os
import pathlib
import sys
import tempfile
import unittest
import zipfile
from unittest import mock

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import inter_fit  # noqa: E402


class FakeFont:
    """Letters of 600 units in 1000, digits by their value (9 the widest), a colon of 300; kerns "To" by -100."""
    upem = 1000
    ascent, descent, weight = 900, 250, 400

    def glyph(self, char):
        return None if char == "あ" else char

    @property
    def advance(self):
        return {c: (500 + 10 * int(c) if c.isdigit() else 300 if c == ":" else 600) for c in "0123456789:ToFlwJa"}

    def kern(self, first, second):
        return -100 if (first, second) == ("T", "o") else 0


class FakeFontLine(inter_fit.Font):
    def __init__(self):
        self.upem, self.ascent, self.descent = 1000, 905, 240


class Measure(unittest.TestCase):
    def setUp(self):
        self.type = inter_fit.Type(FakeFont(), [])

    def test_a_line_is_its_whole_pixel_advances_kerned_with_spacing_between_its_clusters(self):
        # "To": 6 + 6 whole pixels, kerned by -1 (not rounded); "Fl" at 10.5 px: 6.3 rounds to 6 each.
        self.assertAlmostEqual(11.0, self.type.width("To", 10))
        self.assertAlmostEqual(12.0, self.type.width("Fl", 10.5))
        # The spacing goes between letters, not at a line's ends: once for two letters.
        self.assertAlmostEqual(13.0, self.type.width("Fl", 10, spacing=0.1))
        self.assertAlmostEqual(6.0, self.type.width("F", 10, spacing=0.1))
        # A letter no font has: CJK a full em, the same on both sides.
        self.assertAlmostEqual(10.0, self.type.width("あ", 10))

    def test_android_spaces_clusters_and_leaves_joining_and_unspaced_scripts_alone(self):
        # Measured on the emulator (Android 17): spacings taken by each line, as Layout.getDesiredWidth gives them.
        self.assertEqual(6, inter_fit.units("3:35:55"))
        self.assertEqual(2, inter_fit.units("Jaa"))
        self.assertEqual(0, inter_fit.units("A"))
        self.assertEqual(1, inter_fit.units("éé"))
        self.assertEqual(3, inter_fit.units("สวัสดี"))
        self.assertEqual(10, inter_fit.units("કાસ્ટ કરવાનું રોકો"))
        self.assertEqual(0, inter_fit.units("متابعة"))
        self.assertEqual(0, inter_fit.units("नमस्ते"))
        self.assertFalse(inter_fit.spaceable("עקוב"))
        self.assertTrue(inter_fit.spaceable("Follow 3:35"))

    def test_a_number_comes_with_each_of_its_forms_for_nocturnefit_to_pick_the_widest(self):
        self.assertEqual(["0:00", "1:11", "2:22", "3:33", "4:44", "5:55", "6:66", "7:77", "8:88", "9:99"], inter_fit.forms("1:05"))
        # Another script's digits stay in their script.
        self.assertEqual("٣:٣٣", inter_fit.forms("١:٠٥")[3])
        self.assertEqual([], inter_fit.forms("Follow"))

    def test_the_fonts_and_the_kinds_of_width_are_read_from_nocturnes_own_code(self):
        self.assertEqual("inter_semibold", inter_fit.INTER_FOR["roobert_bold"])
        self.assertEqual(9, len(inter_fit.INTER_FOR))
        self.assertEqual({"ems", "maxWidth", "width"}, inter_fit.kinds_read())

    def test_a_line_height_is_the_ascent_and_descent_each_rounded(self):
        # At 34 px: 30.77 and 8.16 round to 31 and 8 (the ceilings, 31 and 9, gave Inter 3 dp of room it hasn't).
        self.assertEqual(39, FakeFontLine().line_height(34))


class APK(unittest.TestCase):
    """Twitch's own fonts, where this computer has the APKM: as the emulator measured them (2026-12-01)."""

    @classmethod
    def setUpClass(cls):
        apkm = os.environ.get("VIOLATV_TWITCH_APKM")
        if not apkm or not pathlib.Path(apkm).exists():
            raise unittest.SkipTest("needs Twitch's APKM (VIOLATV_TWITCH_APKM)")
        with zipfile.ZipFile(apkm) as bundle, zipfile.ZipFile(io.BytesIO(bundle.read("base.apk"))) as apk:
            cls.inter = inter_fit.Font(apk.read("res/font/inter_semibold.otf"), "inter_semibold")
            cls.roobert = inter_fit.Font(apk.read("res/font/roobert_semibold.otf"), "roobert_semibold")

    def test_widths_and_line_heights_are_androids(self):
        inter = inter_fit.Type(self.inter, [])
        for text, measured in (("3:35:55", 129.0), ("8:88:88", 132.0), ("Jaa", 60.0), ("Follow", 107.390625)):
            # Skia keeps kerning in 64ths of a pixel: within one of those.
            self.assertAlmostEqual(measured, inter.width(text, 34), delta=1 / 64, msg=text)
        self.assertEqual([41, 54, 82], [self.inter.line_height(px) for px in (34, 44, 68)])
        self.assertEqual([41, 53, 81], [self.roobert.line_height(px) for px in (34, 44, 68)])

    def test_the_time_a_fold7_showed_cut_fits_roobert_and_not_inter(self):
        # 13 sp at 420 dpi and font size 1.0: 34 px, 4 lines of 41 px less the dot and its gap (37 px) leave 127.
        room = 4 * 41 - 37
        self.assertTrue(inter_fit.fits(inter_fit.Type(self.roobert, []).width("3:35:55", 34), room))
        self.assertFalse(inter_fit.fits(inter_fit.Type(self.inter, []).width("3:35:55", 34), room))


class Resources(unittest.TestCase):
    DUMP = """Package name=tv.twitch.android.app id=7f
    resource 0x7f070001 dimen/font_small
      () 13.000000sp
    resource 0x7f070002 dimen/button_padding
      () 12.000000dp
    resource 0x7f090001 font/roobert_semibold
      () (file) res/font/roobert_semibold.otf
    resource 0x7f150001 string/follow
      () "Follow"
      (fr) "Suivre"
      (pt-rBR) "Seguir"
      (sw600dp) "Not a language"
    resource 0x7f160001 style/LiveIndicatorText
      () (style) size=2 parent=style/SemiboldFont (0x7f160002)
        0x01010095=@dimen/font_small
        0x01010153=1
    resource 0x7f160002 style/SemiboldFont
      () (style) size=1
        fontFamily(0x7f040324)=@font/roobert_semibold
    resource 0x7f160003 style/ButtonStyle
      () (style) size=2
        0x010100d6=@dimen/button_padding
        0x010100d8=@dimen/button_padding
"""
    FRAMEWORK = """    resource 0x01010095 attr/textSize PUBLIC
    resource 0x01010153 attr/maxLines PUBLIC
    resource 0x010100d6 attr/paddingLeft PUBLIC
    resource 0x010100d8 attr/paddingRight PUBLIC
"""

    def setUp(self):
        self.r = inter_fit.Resources(self.DUMP, self.FRAMEWORK)

    def test_names_values_strings_and_styles_are_read(self):
        r = self.r
        self.assertEqual("res/font/roobert_semibold.otf", r.default("font/roobert_semibold"))
        self.assertEqual({"": "Follow", "fr": "Suivre", "pt-rBR": "Seguir"}, r.strings("follow"))
        self.assertEqual("1", r.style_value("style/LiveIndicatorText", "maxLines"))
        self.assertEqual("@font/roobert_semibold", r.style_value("style/LiveIndicatorText", "fontFamily"))
        self.assertAlmostEqual(13 * 1.3 * inter_fit.DENSITY, r.dimension("@dimen/font_small", 1.3))
        self.assertIsNone(r.dimension("@dimen/missing", 1.0))

    def test_dimensions_are_whole_pixels_as_android_rounds_them(self):
        # 13 sp at 420 dpi is 34.125 px: a layout's text size is 34; a size that isn't 0 is at least a pixel.
        self.assertEqual(34, self.r.pixels("@dimen/font_small", 1.0))
        self.assertEqual(44, self.r.pixels("@dimen/font_small", 1.3))
        self.assertEqual(1, self.r.pixels("0.100000dp", 1.0))
        self.assertEqual(0, self.r.pixels("0.000000dp", 1.0))
        self.assertIsNone(self.r.pixels("", 1.0))

    def view(self, attrs, parent=None, tag="TextView", dex=None):
        element = inter_fit.Element(tag, attrs, parent)
        if parent is not None:
            parent.children.append(element)
        return inter_fit.View("layout/x", element, self.r, "style/Theme", dex or NoDex())

    def test_padding_takes_androids_order(self):
        # android:padding over the style's paddingLeft and paddingRight: the follow button's 100 dp are all its own.
        self.assertEqual((0, 0), self.view({"style": "@style/ButtonStyle", "padding": "0.000000dp"}).paddings())
        self.assertEqual((32, 32), self.view({"style": "@style/ButtonStyle"}).paddings())
        self.assertEqual((5, 5), self.view({"style": "@style/ButtonStyle", "paddingHorizontal": "2.000000dp"}).paddings())
        self.assertEqual((8, 32), self.view({"style": "@style/ButtonStyle", "paddingStart": "3.000000dp"}).paddings())

    def test_a_width_is_read_the_way_textview_and_its_parent_fix_it(self):
        line = 41
        self.assertEqual(("ems", 4 * line, {"padding": [0, 0], "ems": 4, "line": line}), self.view({"ems": "4", "layout_width": "-2"}).width(1.0, line, lambda d: 0))
        kind, room, made = self.view({"layout_width": "64.000000dp", "padding": "12.000000dp"}).width(1.0, line, lambda d: 0)
        self.assertEqual(("width", 168 - 64), (kind, room))
        self.assertEqual("maxWidth", self.view({"maxWidth": "100.000000dp", "layout_width": "-2"}).width(1.0, line, lambda d: 0)[0])
        # Wrapping its text inside a parent of a fixed width, alone in it: the parent's width less its padding and the margins.
        parent = inter_fit.Element("FrameLayout", {"layout_width": "110.000000dp", "paddingHorizontal": "4.000000dp"}, None)
        kind, room, made = self.view({"layout_width": "-2", "layout_marginStart": "2.000000dp"}, parent).width(1.0, line, lambda d: 0)
        self.assertEqual(("parent", 289 - 11 - 11 - 5), (kind, room))
        # Beside others in a row, the parent's width is not its own.
        row = inter_fit.Element("LinearLayout", {"layout_width": "110.000000dp"}, None)
        row.children.append(inter_fit.Element("ImageView", {}, row))
        self.assertIsNone(self.view({"layout_width": "-2"}, row).width(1.0, line, lambda d: 0)[0])

    def test_one_line_is_at_most_one_line_or_a_height_short_of_two(self):
        # The cast dialog's stop button: 36 sp high, two lines of 45 px fit in its 95 px, so a long text wraps.
        button = self.view({"layout_height": "36.000000sp"})
        self.assertEqual(95, button.height(1.0))
        self.assertEqual(189, button.height(2.0))
        self.assertFalse(button.one_line(1.0, 45))
        # The filter's badge: 16 dp high, short of two lines at any size.
        badge = self.view({"layout_height": "16.000000dp"})
        self.assertTrue(badge.one_line(1.0, 30))
        self.assertTrue(badge.one_line(2.0, 22))
        self.assertTrue(self.view({"maxLines": "1"}).one_line(1.0, 45))
        self.assertFalse(self.view({}).one_line(1.0, 45))

    def test_twitchs_own_text_views_take_the_font_and_size_their_constructor_sets(self):
        dex = NoDex()
        dex.supers = {"Lapp/TitleDefault;": "Landroidx/appcompat/widget/AppCompatTextView;", "Lapp/Field;": "Landroid/widget/EditText;"}
        dex.made = {"Lapp/TitleDefault;": {"font": "roobert_bold", "size": "dimen/font_small"}}
        self.assertTrue(dex.text_class("app.TitleDefault"))
        self.assertFalse(dex.text_class("app.Field"))
        self.assertFalse(dex.text_class("app.Unknown"))
        title = self.view({"fontFamily": "@font/inter_regular"}, tag="app.TitleDefault", dex=dex)
        self.assertEqual("roobert_bold", title.font())
        # Its constructor's size is getDimension's, not rounded.
        self.assertAlmostEqual(13 * inter_fit.DENSITY, title.text_size(1.0))
        self.assertEqual(34.0, self.view({"style": "@style/LiveIndicatorText"}).text_size(1.0))

    def test_quoted_and_styled_strings_are_unquoted(self):
        self.assertEqual('Say "hi"', inter_fit.unquote('"Say \\"hi\\""'))
        self.assertEqual("Claim %1$s", inter_fit.unquote('(styled string) "Claim %1$s" annotation;bold=a:1,2'))


class NoDex(inter_fit.Dex):
    def __init__(self):
        self.supers = {}
        self.made = {}


class Table(unittest.TestCase):
    ROW = {"layout": "layout/x", "id": "follow_text", "kind": "maxWidth", "label": "@follow", "config": "fr", "text": "Suivre",
           "scale": 1.0, "size": 34.0, "spacing": 0.0, "room": 263, "padding": [0, 0], "maxWidth": 263, "maxLines": 1,
           "height": 0, "widths": {"Suivre": [270.0, 5]}, "digits": {}, "spaceable": True, "user": False,
           "fits_roobert": True, "fits_inter": False}

    def test_a_cut_of_twitchs_own_text_puts_its_view_in_the_table_and_a_name_doesnt(self):
        name = dict(self.ROW, id="contributor_name", kind="constraintMax", label="!name", user=True)
        fits = dict(self.ROW, id="subscribe_text", fits_inter=True)
        self.assertEqual([("follow_text", "maxWidth")], inter_fit.table_of([self.ROW, name, fits]))
        source = inter_fit.table_source([("follow_text", "maxWidth")], ["32.2.0", "32.1.0"])
        self.assertIn('"follow_text", "maxWidth",', source)
        self.assertIn("Twitch 32.2.0, 32.1.0", source)
        # The scripts NocturneFit must not space come from here, every range of them.
        self.assertIn("0x0600, 0x06FF,", source)
        self.assertIn("0x11B00, 0x11B5F,", source)
        self.assertEqual(2 * len(inter_fit.UNSPACED), source.count("0x"))

    def test_the_cuts_are_each_once_with_what_nocturnefit_needs_in_one_order(self):
        again = dict(self.ROW, config="fr-rCA", layout="layout/y")
        cuts = json.loads(inter_fit.cuts_source([self.ROW, again], ["32.2.0"]))
        self.assertEqual(1, len(cuts["cuts"]))
        self.assertEqual({"Suivre": [270.0, 5]}, cuts["cuts"][0]["widths"])
        self.assertEqual(inter_fit.cuts_source([again, self.ROW], ["32.2.0"]), inter_fit.cuts_source([self.ROW, again], ["32.2.0"]))
        # The same text in two languages of one layout: whichever order aapt2 prints them in, the same file.
        other = dict(self.ROW, config="ca", label="@follow")
        first = dict(self.ROW, label="@aaa")
        self.assertEqual(inter_fit.cuts_source([other, first], ["32.2.0"]), inter_fit.cuts_source([first, other], ["32.2.0"]))

    def test_a_view_nocturnefit_cant_find_or_read_fails_and_a_name_doesnt(self):
        no_id = dict(self.ROW, id="(no id)")
        constraint = dict(self.ROW, id="education_cta", kind="constraintMax")
        parent = dict(self.ROW, id="submit_email", kind="parent")
        name = dict(self.ROW, kind="constraintMax", user=True)
        found = inter_fit.problems_of([no_id, constraint, parent, name, self.ROW], [{"layout": "layout/z", "id": "t"}])
        self.assertEqual(4, len(found), found)
        self.assertEqual([], inter_fit.problems_of([self.ROW, name], []))

    def test_an_id_whose_width_is_fixed_two_ways_fails(self):
        # One version (or layout) fixes follow_text by a most, another by a width: NocturneFit keeps one kind per id.
        width = dict(self.ROW, kind="width", width=300, layout="layout/y")
        found = inter_fit.problems_of([self.ROW, width], [])
        self.assertEqual(1, len(found), found)
        self.assertIn("follow_text", found[0])

    def test_no_declared_version_measures_nothing(self):
        import tempfile
        with tempfile.TemporaryDirectory() as folder:
            empty = pathlib.Path(folder) / "twitch-versions.json"
            empty.write_text("[]", encoding="utf-8")
            self.assertEqual(2, inter_fit.declared(empty, folder, pathlib.Path(folder) / "out", None, True))

    def test_a_string_no_version_has_fails_and_one_only_some_lack_doesnt(self):
        one = {("layout/x", "pc", "@new_cta"), ("layout/x", "pc", "@renamed")}
        other = {("layout/x", "pc", "@renamed")}
        found = inter_fit.missing_everywhere([one, other], ["32.2.0", "32.1.0"])
        self.assertEqual(1, len(found))
        self.assertIn("@renamed", found[0])


class Dump(unittest.TestCase):
    def test_two_runs_at_once_read_their_own_copy_of_the_app(self):
        read = []

        def ran(command, **kwargs):
            read.append(command[-1])
            self.assertTrue(pathlib.Path(command[-1]).is_file())
            return mock.Mock(stdout="dumped")

        with tempfile.TemporaryDirectory() as temp, mock.patch.object(inter_fit.subprocess, "run", side_effect=ran):
            self.assertEqual("dumped", inter_fit.dump_of(b"one", "aapt2", temp))
            inter_fit.dump_of(b"other", "aapt2", temp)
            self.assertEqual([], os.listdir(temp))
        self.assertNotEqual(read[0], read[1])

    def test_system_fallback_cache_reuses_instantiated_bytes_by_hash_and_weight(self):
        from fontTools.varLib import instancer
        folder = inter_fit.system_folder(None)
        if folder is None or not (folder / "NotoSansDevanagari-VF.ttf").exists():
            raise unittest.SkipTest("needs Android fallback fonts")
        raw = (folder / "NotoSansDevanagari-VF.ttf").read_bytes()
        with tempfile.TemporaryDirectory() as cache:
            system = inter_fit.System(folder, cache_dir=cache)
            with mock.patch.object(instancer, "instantiateVariableFont", wraps=instancer.instantiateVariableFont) as inst:
                first = system._instantiated_bytes(raw, 600)
                second = system._instantiated_bytes(raw, 600)
                other = system._instantiated_bytes(raw, 400)
            self.assertEqual(first, second)
            self.assertNotEqual(first, other)
            self.assertEqual(2, inst.call_count)


if __name__ == "__main__":
    unittest.main()

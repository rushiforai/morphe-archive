import ast
import pathlib
import sys
import tempfile
import unittest

GATES = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(GATES))
import tour_check as check  # noqa: E402

REGISTRY = GATES.parent / "registry" / "src" / "main" / "kotlin" / "io" / "github" / "sabopura" / "violatv" / "registry" / "Registry.kt"


def node(text="", desc="", rid="", bounds=(0, 0, 100, 50), checkable=False, checked=False):
    return {"text": text, "desc": desc, "id": rid, "class": "android.widget.TextView", "package": "tv.twitch.android.app",
            "bounds": bounds, "clickable": False, "checkable": checkable, "checked": checked}


def prop(name, value):
    value = str(value)
    return f"{name}={len(value.encode('utf-16-le')) // 2},{value}"


def view(depth, cls, x=0, y=0, w=100, h=50, **extra):
    props = {"layout:getLocationOnScreen_x()": x, "layout:getLocationOnScreen_y()": y, "layout:getWidth()": w,
             "layout:getHeight()": h, "getVisibility()": extra.pop("visibility", "VISIBLE"), "mID": extra.pop("mid", "NO_ID")}
    props.update(extra)
    return " " * depth + f"{cls}@1a2b " + " ".join(prop(k, v) for k, v in props.items())


def tree(*lines):
    return check.parse_views("\n".join(lines) + "\nDONE.\n")


def width(text, size):
    """Every character half the text size wide."""
    return len(text) * size * 0.5


ROOT = view(0, "com.android.internal.policy.DecorView", w=1080, h=2400)


class Views(unittest.TestCase):
    def test_values_are_read_by_their_length_even_with_spaces_and_emoji(self):
        views = tree(ROOT, view(1, "android.widget.TextView", **{"text:mText": "Gift a Sub 🎁 now", "text:getTextSize()": 32.0}))
        self.assertEqual("Gift a Sub 🎁 now", views[1]["text"])
        self.assertEqual(32.0, views[1]["textSize"])
        self.assertEqual(0, views[1]["parent"])

    def test_a_view_under_violatv_s_class_or_id_is_violatv_s(self):
        views = tree(ROOT, view(1, "io.github.sabopura.violatv.playback.CollabStrip$Layer"), view(2, "android.widget.TextView"),
                     view(1, "android.widget.ImageView", mid="id/violatv_danmaku_button"), view(1, "android.widget.TextView"))
        self.assertEqual([False, True, True, True, False], [v["violatv"] for v in views])
        self.assertEqual("CollabStrip$Layer/TextView", check.ident(views, views[2]))
        self.assertEqual("violatv_danmaku_button", check.ident(views, views[3]))

    def test_the_views_read_as_nodes_when_uiautomator_cannot(self):
        # A stream with its chat flowing never goes still, and uiautomator waits for that (2026-12-01).
        views = tree(ROOT, view(1, "androidx.appcompat.widget.AppCompatTextView", x=425, y=836, w=359, h=47,
                                mid="id/contribution_suggestion", **{"text:mText": "Gift a Sub now to be #1!"}),
                     view(1, "android.widget.ImageView", mid="id/bit_picker", visibility="GONE",
                          **{"accessibility:getContentDescription()": "Bits"}))
        nodes = check.view_nodes(views)
        self.assertEqual([("", ""), ("contribution_suggestion", "Gift a Sub now to be #1!")], [(n["id"], n["text"]) for n in nodes])
        self.assertEqual((425, 836, 784, 883), nodes[1]["bounds"])

    def test_a_view_under_a_gone_parent_is_not_shown(self):
        views = tree(ROOT, view(1, "android.widget.FrameLayout", visibility="GONE"), view(2, "android.widget.TextView"))
        self.assertFalse(views[2]["visible"])


class Layout(unittest.TestCase):
    def test_a_cut_uptime_is_a_problem_wherever_it_is(self):
        # 2026-11-30: Twitch's uptime read "2:52:…" next to the viewer count.
        views = tree(ROOT, view(1, "androidx.appcompat.widget.AppCompatTextView", x=40, y=600, w=100, h=50, mid="id/live_time",
                                **{"text:mText": "2:52:03", "text:getTextSize()": 40.0, "getEllipsize()": "END"}))
        problems = check.layout_problems(views, "stream.controls", 420, width)
        self.assertEqual(["cut stream.controls live_time"], [check.signature(p) for p in problems])

    def test_twitch_s_own_ellipsized_title_is_its_design(self):
        views = tree(ROOT, view(1, "androidx.appcompat.widget.AppCompatTextView", w=300, h=50,
                                **{"text:mText": "A very long stream title that Twitch ends with dots", "text:getTextSize()": 40.0,
                                   "getEllipsize()": "END"}))
        self.assertEqual([], check.layout_problems(views, "browse.live", 420, width))

    def test_violatv_s_text_clipped_without_an_ellipsis_is_a_problem(self):
        # An empty box shows its hint, which only uiautomator reads: a squeezed one-line box clips it.
        views = tree(ROOT, view(1, "android.widget.EditText", x=64, y=2263, w=200, h=60, mid="id/violatv_search",
                                **{"text:mText": "", "text:getTextSize()": 34.0, "getEllipsize()": "null"}))
        hint = [node(text="Search the chat", bounds=(64, 2263, 264, 2323))]
        problems = check.layout_problems(views, "stream.portrait", 420, width, hint)
        self.assertEqual(["cut stream.portrait violatv_search"], [check.signature(p) for p in problems])

    def test_a_chat_line_with_emotes_is_not_measured(self):
        # Its text names the emotes drawn as pictures: "DinoDance DinoDance …" is far wider as text (2026-12-01).
        views = tree(ROOT, view(1, "androidx.appcompat.widget.AppCompatTextView", w=1038, h=63, mid="id/chat_message_item",
                                **{"text:mText": "viewer: DinoDance DinoDance DinoDance DinoDance DinoDance DinoDance",
                                   "text:getTextSize()": 40.0, "getEllipsize()": "null"}))
        self.assertEqual([], check.layout_problems(views, "stream.portrait", 420, width))

    def test_wrapped_text_is_not_cut(self):
        views = tree(ROOT, view(1, "io.github.sabopura.violatv.ui.Row", w=200, h=200,
                                **{"text:mText": "A long line that wraps", "text:getTextSize()": 40.0}))
        self.assertEqual([], check.layout_problems(views, "violatv.top", 420, width))

    def test_violatv_s_view_off_the_screen_zero_sized_or_too_small(self):
        views = tree(ROOT,
                     view(1, "io.github.sabopura.violatv.appearance.StageButton", x=1000, y=100, w=126, h=126, **{"isClickable()": "true"}),
                     view(1, "io.github.sabopura.violatv.danmaku.DanmakuButton", x=10, y=10, w=0, h=0),
                     view(1, "io.github.sabopura.violatv.ui.Tick", x=10, y=300, w=60, h=60, **{"isClickable()": "true"}))
        kinds = sorted(p["kind"] for p in check.layout_problems(views, "stream.portrait", 420, width))
        self.assertEqual(["offscreen", "small", "zero"], kinds)

    def test_on_violatv_s_own_screens_what_is_tapped_is_48_dp_each_way(self):
        # QA 1.1.0, DESIGN-3: the checks under a switch were 43 dp high, full width, so the 40 dp area let them pass.
        dp = 420 / 160
        def row(h):
            return check.owned_window(tree(ROOT, view(1, "android.widget.LinearLayout", y=600, w=1080, h=round(h * dp), **{"isClickable()": "true"})), True)
        self.assertEqual(["small violatv.chat LinearLayout"], [check.signature(p) for p in check.layout_problems(row(43), "violatv.chat", 420, width)])
        self.assertEqual([], check.layout_problems(row(48), "violatv.chat", 420, width))
        # Twitch's own screens keep the looser rule: a full-width strip 39 dp high is easy to hit there.
        twitch = tree(ROOT, view(1, "io.github.sabopura.violatv.ui.Row", y=600, w=1080, h=round(43 * dp), **{"isClickable()": "true"}))
        self.assertEqual([], check.layout_problems(twitch, "stream.portrait", 420, width))

    def test_a_list_s_row_past_the_screen_is_how_lists_work(self):
        views = tree(ROOT, view(1, "androidx.recyclerview.widget.RecyclerView", w=1080, h=2400),
                     view(2, "io.github.sabopura.violatv.ui.Row", y=2300, w=1080, h=200))
        self.assertEqual([], check.layout_problems(views, "violatv.top", 420, width))

    def test_a_row_scrolling_under_a_bar_that_stays_is_not_on_top_of_it(self):
        # ViolaTV's settings: rows pass under the page's title bar as the page scrolls.
        views = tree(ROOT, view(1, "android.widget.TextView", y=100, w=1080, h=70, **{"text:mText": "Player", "text:getTextSize()": 40.0}),
                     view(1, "android.widget.ScrollView", y=170, w=1080, h=2230),
                     view(2, "android.widget.TextView", y=80, w=1080, h=70, **{"text:mText": "Speed", "text:getTextSize()": 40.0}))
        views = check.owned_window(views, True)
        self.assertEqual([], check.layout_problems(views, "violatv.player", 420, width))

    def test_two_of_violatv_s_views_on_top_of_each_other(self):
        views = tree(ROOT, view(1, "io.github.sabopura.violatv.appearance.StageButton", x=500, y=2258, w=126, h=126),
                     view(1, "io.github.sabopura.violatv.danmaku.DanmakuButton", x=560, y=2258, w=126, h=126))
        problems = check.layout_problems(views, "stream.portrait", 420, width)
        self.assertEqual(["overlap stream.portrait DanmakuButton+StageButton"], [check.signature(p) for p in problems])


class Ellipsis(unittest.TestCase):
    """The uptime "4:08:…" (2026-12-01): Twitch's red dot beside it takes room the view server doesn't tell, so the
    ellipsis is looked for in the screenshot."""

    def picture(self, dots):
        import numpy
        image = numpy.zeros((60, 200, 3), numpy.uint8)
        for x in (10, 40, 70):  # three tall glyphs standing on the baseline at y 50
            image[20:50, x:x + 18] = 239
        for x in dots:
            image[44:50, x:x + 6] = 239
        return image

    def label(self):
        return tree(ROOT, view(1, "android.widget.Chronometer", x=0, y=0, w=200, h=60, mid="id/stream_uptime_label",
                               **{"text:mText": "4:08:10", "text:getTextSize()": 34.0, "getEllipsize()": "END",
                                  "text:mCurTextColor": -1052687}))

    def test_three_dots_on_the_baseline_at_the_end(self):
        views = self.label()
        self.assertTrue(check.ellipsis_drawn(self.picture([100, 112, 124]), views[1]))
        problems = check.layout_problems(views, "stream.controls", 420, width, (), self.picture([100, 112, 124]))
        self.assertEqual(["cut stream.controls stream_uptime_label"], [check.signature(p) for p in problems])

    def test_the_whole_text_is_not(self):
        self.assertFalse(check.ellipsis_drawn(self.picture([]), self.label()[1]))
        self.assertEqual([], check.layout_problems(self.label(), "stream.controls", 420, width, (), self.picture([])))

    def test_twitch_s_text_cut_down_to_its_ellipsis(self):
        # 2026-12-01: after a change of the screen's size, the content classification tag read "⚠ …".
        import numpy
        image = numpy.zeros((60, 200, 3), numpy.uint8)
        for x in (10, 22, 34):
            image[44:50, x:x + 6] = 239
        views = tree(ROOT, view(1, "tv.twitch.BodySmall", x=0, y=0, w=60, h=60, mid="id/label_text",
                                **{"text:mText": "Failed to determine content classification", "text:getTextSize()": 34.0,
                                   "getEllipsize()": "END", "text:mCurTextColor": -1052687}))
        self.assertEqual(0, check.ellipsis_drawn(image, views[1]))
        problems = check.layout_problems(views, "stream.phone", 420, width, (), image)
        self.assertEqual(["cut stream.phone label_text"], [check.signature(p) for p in problems])

    def test_twitch_s_title_shortened_but_readable_is_its_design(self):
        views = tree(ROOT, view(1, "tv.twitch.Title", x=0, y=0, w=200, h=60, mid="id/title_text",
                                **{"text:mText": "A long stream title", "text:getTextSize()": 34.0, "getEllipsize()": "END",
                                   "text:mCurTextColor": -1052687}))
        self.assertEqual([], check.layout_problems(views, "stream.portrait", 420, width, (), self.picture([100, 112, 124])))

    def bar(self, text):
        card = "io.github.sabopura.violatv.chat.StreamerNotes$Bar$Card"
        return tree(ROOT, view(1, card, x=0, y=0, w=200, h=60),
                    view(2, "android.widget.TextView", x=0, y=0, w=200, h=60,
                         **{"text:mText": text, "text:getTextSize()": 34.0, "getEllipsize()": "END", "text:mCurTextColor": -1052687}))

    def test_a_long_message_in_violatv_s_one_line_of_it_is_its_design(self):
        # 2026-12-02: the notes' bar shows the streamer's newest message on one line; a tap opens all of it.
        views = self.bar("streamer: thank you all for the kind words tonight")
        self.assertEqual([], check.layout_problems(views, "stream.after_pip", 420, width, (), self.picture([100, 112, 124])))

    def test_that_line_cut_down_to_its_ellipsis_is_not(self):
        import numpy
        image = numpy.zeros((60, 200, 3), numpy.uint8)
        for x in (10, 22, 34):
            image[44:50, x:x + 6] = 239
        problems = check.layout_problems(self.bar("streamer: thank you all"), "stream.after_pip", 420, width, (), image)
        self.assertEqual(["cut stream.after_pip StreamerNotes$Bar$Card/TextView"], [check.signature(p) for p in problems])

    def test_dots_in_full_screen_video_are_not_the_landing_page_s_ellipsis(self):
        import numpy
        image = numpy.zeros((60, 200, 3), numpy.uint8)
        for x in (12, 19, 26, 33):
            image[24:32, x:x + 5] = 220
        page = view(1, "android.widget.FrameLayout", w=200, h=60, mid="id/viewer_landing_layout")
        label = view(2, "android.widget.TextView", w=119, h=39, mid="id/navigation_bar_item_small_label_view",
                     **{"text:mText": "Activity", "getEllipsize()": "END", "text:getTextSize()": 32, "text:mCurTextColor": -1184527})
        overlay = view(1, "android.widget.FrameLayout", w=200, h=60, mid="id/fullscreen_layout")

        def player(w=200, opaque="true", mid="id/theatre_root_container"):
            return view(2, "android.widget.FrameLayout", w=w, h=60, mid=mid,
                        **{"drawing:isOpaque()": opaque})

        def cuts(*lines):
            problems = check.layout_problems(tree(ROOT, *lines), "stream.landscape", 420, width, (), image)
            return [check.signature(p) for p in problems]

        reported = ["cut stream.landscape navigation_bar_item_small_label_view"]
        self.assertEqual([], cuts(page, label, overlay, player()))
        self.assertEqual([], cuts(page, label, overlay, player(mid="id/player_wrapper")))
        self.assertEqual(reported, cuts(page, label, overlay, player(mid="id/player_wrapper", opaque="false")))
        self.assertEqual(reported, cuts(page, label, overlay, player(mid="id/player_wrapper", w=100)))
        self.assertEqual(reported, cuts(page, label, overlay, player(mid="id/other")))
        self.assertEqual(reported, cuts(page, label, overlay, player(w=100)))
        self.assertEqual(reported, cuts(page, label, overlay, player(opaque="false")))
        self.assertEqual(reported, cuts(overlay, player(), page, label))
        for prop, value in (("getAlpha()", 0.5), ("getTransitionAlpha()", 0.5), ("getScaleX()", 0.5),
                            ("getScaleY()", 0.5), ("getZ()", -1)):
            with self.subTest(prop=prop):
                moving = view(1, "android.widget.FrameLayout", w=200, h=60, mid="id/fullscreen_layout",
                              **{"drawing:" + prop: value})
                self.assertEqual(reported, cuts(page, label, moving, player()))
        # A label in front of the player is still checked.
        self.assertEqual(reported, cuts(page, overlay, player(), label))

    def test_an_opaque_fullscreen_host_covers_only_the_landing_labels_behind_it(self):
        page = view(1, "android.widget.FrameLayout", w=200, h=60, mid="id/viewer_landing_layout")
        label = view(2, "android.widget.TextView", w=119, h=39, mid="id/0x42", **{"text:mText": "Log in"})

        def hidden(w=200, **props):
            frame = view(1, "androidx.fragment.app.FragmentContainerView", w=w, h=60, mid="id/fullscreen_layout",
                         **{"drawing:isOpaque()": "true", **props})
            surface = view(2, "com.facebook.react.runtime.ReactSurfaceView", w=200, h=60)
            views = tree(ROOT, page, label, frame, surface)
            return check._behind_player(views, views[2])

        self.assertTrue(hidden())
        self.assertFalse(hidden(w=118))
        self.assertFalse(hidden(**{"drawing:isOpaque()": "false"}))
        self.assertFalse(hidden(**{"drawing:getScaleX()": 0.8}))
        self.assertFalse(hidden(**{"drawing:getAlpha()": 0.5}))
        self.assertFalse(hidden(**{"drawing:getZ()": -1}))

    def test_dots_that_are_not_evenly_spaced_are_not(self):
        self.assertFalse(check.ellipsis_drawn(self.picture([100, 108, 150]), self.label()[1]))


class Labels(unittest.TestCase):
    """QA 1.1.0, R1b: a screen reader says what each of ViolaTV's buttons is from its text or description, or from the
    text of what it holds; a button with neither is read as just "button"."""
    DESC = "accessibility:getContentDescription()"

    def test_violatv_s_button_with_no_text_or_description_is_a_problem(self):
        views = tree(ROOT, view(1, "io.github.sabopura.violatv.appearance.StageButton", **{"isClickable()": "true"}))
        self.assertEqual(["unlabeled stream.portrait StageButton"],
                         [check.signature(p) for p in check.unlabeled_problems(views, "stream.portrait")])

    def test_a_description_or_a_text_inside_names_the_button(self):
        views = tree(ROOT, view(1, "io.github.sabopura.violatv.appearance.StageButton", **{"isClickable()": "true", self.DESC: "Reload"}),
                     view(1, "io.github.sabopura.violatv.ui.Row", **{"isClickable()": "true"}),
                     view(2, "android.widget.LinearLayout"), view(3, "android.widget.TextView", **{"text:mText": "Sleep timer: off"}))
        self.assertEqual([], check.unlabeled_problems(views, "stream.portrait"))

    def test_twitch_s_buttons_hidden_ones_and_boxes_to_type_in_are_not_looked_at(self):
        # A box to type in is named by its hint, which the view server doesn't give (the settings' lists, 2026-12-02).
        views = tree(ROOT, view(1, "android.widget.ImageView", mid="id/share_button", **{"isClickable()": "true"}),
                     view(1, "io.github.sabopura.violatv.danmaku.DanmakuButton", visibility="GONE", **{"isClickable()": "true"}),
                     view(1, "io.github.sabopura.violatv.ui.Row", w=0, **{"isClickable()": "true"}),
                     view(1, "android.widget.EditText", mid="id/violatv_list", **{"isClickable()": "true"}))
        self.assertEqual([], check.unlabeled_problems(views, "stream.portrait"))

    def test_a_description_that_says_null_is_none(self):
        views = tree(ROOT, view(1, "io.github.sabopura.violatv.appearance.StageButton", **{"isClickable()": "true", self.DESC: "null"}))
        self.assertEqual(1, len(check.unlabeled_problems(views, "stream.portrait")))


class Video(unittest.TestCase):
    """2026-12-01: turned to landscape, the stream's picture sat in the top-left of its view, the rest black."""

    def views(self):
        return tree(ROOT, view(1, "android.view.TextureView", x=0, y=0, w=400, h=225))

    def picture(self, fill):
        import numpy
        image = numpy.zeros((225, 400, 3), numpy.uint8)
        image[:int(225 * fill), :int(400 * fill)] = 90
        return image

    def test_a_picture_in_the_corner_of_its_view(self):
        found = check.video_problems(self.views(), "stream.landscape", self.picture(0.55))
        self.assertEqual(["video stream.landscape TextureView"], [check.signature(p) for p in found])

    def test_a_dark_scene_with_something_bright_at_its_right_is_what_the_stream_shows(self):
        # 2026-12-03: space, black in the bottom-right corner, with the streamer's camera at the right edge.
        image = self.picture(0.55)
        image[60:140, 330:400] = 120
        self.assertEqual([], check.video_problems(self.views(), "stream.portrait", image))

    def test_a_picture_that_fills_its_view(self):
        self.assertEqual([], check.video_problems(self.views(), "stream.landscape", self.picture(1.0)))


class Purple(unittest.TestCase):
    """With Nocturne on, a part of Twitch's screen painted in Twitch's purple is a colour Nocturne left out."""
    SCREEN = (2400, 1080)

    def views(self):
        return tree(ROOT,
                    view(1, "android.widget.LinearLayout", 42, 880, 985, 97, mid="id/follow_button"),
                    view(1, "android.widget.ImageView", 0, 1200, 400, 225, mid="id/thumbnail"),
                    view(1, "android.view.TextureView", 0, 1500, 1080, 600))

    def image(self):
        import numpy
        return numpy.full(self.SCREEN + (3,), 12, numpy.uint8)

    def find(self, image):
        return [check.signature(p) for p in check.purple_problems(self.views(), "channel.home", image, 420)]

    def test_a_button_in_twitch_s_purple(self):
        image = self.image()
        image[880:977, 42:1027] = (0x91, 0x47, 0xFF)
        self.assertEqual(["purple channel.home follow_button"], self.find(image))

    def test_a_tab_s_underline_in_a_darker_shade(self):
        image = self.image()
        image[446:451, 42:303] = (0x5C, 0x16, 0xC5)
        self.assertEqual(["purple channel.home DecorView"], self.find(image))

    def test_nocturne_s_accents_are_not(self):
        image = self.image()
        image[880:977, 42:1027] = (0x7D, 0x68, 0xC5)
        image[446:451, 42:303] = (0xB3, 0xA3, 0xF7)
        self.assertEqual([], self.find(image))

    def test_a_picture_s_gradient_passing_near_it_is_not(self):
        # Twitch's logo on the signed-out sheet: shades near its purple, none of them the purple itself.
        image = self.image()
        for x in range(200):
            image[600:800, 400 + x] = (0x91 - 6 + x % 4, 0x47 + 5, 0xFF - 3 - x % 3)
        self.assertEqual([], self.find(image))

    def test_the_purple_in_a_thumbnail_or_the_video_is_what_they_show(self):
        image = self.image()
        image[1210:1400, 10:390] = (0x91, 0x47, 0xFF)
        image[1600:2000, 100:900] = (0xBF, 0x94, 0xFF)
        self.assertEqual([], self.find(image))

    def test_a_small_avatar_photo_is_content_but_a_matching_control_is_not(self):
        # 40 dp at 420 dpi. Only the photo inside Twitch's Avatar contains channel artwork.
        views = tree(ROOT,
                     view(1, "tv.twitch.android.core.ui.kit.primitives.avatar.Avatar", 21, 1370, 105, 105, mid="id/streamer_avatar"),
                     view(2, "androidx.appcompat.widget.AppCompatImageView", 21, 1370, 105, 105),
                     view(1, "androidx.appcompat.widget.AppCompatImageView", 160, 1370, 105, 105, mid="id/follow_button"))
        image = self.image()
        image[1370:1475, 21:126] = (0x91, 0x47, 0xFF)
        image[1370:1475, 160:265] = (0x91, 0x47, 0xFF)
        issues = check.purple_problems(views, "category", image, 420)
        self.assertEqual(["purple category follow_button"], [check.signature(p) for p in issues])

    def test_a_few_stray_pixels_are_not_a_part(self):
        image = self.image()
        image[700:710, 700:710] = (0x91, 0x47, 0xFF)
        self.assertEqual([], self.find(image))


class Hidden(unittest.TestCase):
    TABLE = {"interface.hide_bits": {"rules": [{"name": "bits", "screens": ["stream.*"], "ids": ["bit_picker"],
                                                "strings": ["get_bits_title"]}]},
             "playback.hide_buttons": {"rules": [{"name": "share", "when": "playback.hide_buttons.share", "ids": ["share_button"]}]}}
    STRINGS = {"get_bits_title": ["Get Bits", "ビッツの購入"]}

    def find(self, nodes, screen="stream.portrait", on=("interface.hide_bits", "playback.hide_buttons"), checked=()):
        return [check.signature(p) for p in check.hidden_problems(nodes, screen, set(on), set(checked), self.TABLE, self.STRINGS)]

    def test_twitch_s_button_to_buy_bits_in_japanese(self):
        # 2026-11-30: "ビッツの購入" above the chat with Hide Bits on.
        self.assertEqual(["hidden stream.portrait interface.hide_bits/bits"], self.find([node(text="ビッツの購入")]))

    def test_by_resource_id(self):
        self.assertEqual(["hidden stream.portrait interface.hide_bits/bits"], self.find([node(rid="bit_picker")]))

    def test_nothing_when_the_feature_is_off_or_on_another_screen_or_the_check_is_off(self):
        self.assertEqual([], self.find([node(text="Get Bits")], on=()))
        self.assertEqual([], self.find([node(text="Get Bits")], screen="violatv.home"))
        self.assertEqual([], self.find([node(rid="share_button")]))
        self.assertEqual(["hidden stream.portrait playback.hide_buttons/share"],
                         self.find([node(rid="share_button")], checked=("playback.hide_buttons.share",)))

    def test_a_longer_text_that_only_mentions_it_is_not_the_button(self):
        self.assertEqual([], self.find([node(text="Hides Get Bits and the Bits picker")]))

    def test_a_ranked_react_leaderboard_has_no_offer_text_or_resource_name(self):
        table = check.load_table(GATES / "tour_hidden.json")
        tag = "channel-leaderboard-strip-pressable"

        def found(nodes, enabled=True):
            on = {"chat.hide_highlights"} if enabled else set()
            problems = check.hidden_problems(nodes, "stream.portrait", on, set(), table, {})
            return [check.signature(p) for p in problems]

        button = view(1, "jwv", mid="id/0x22E", **{"getTag()": tag})
        nodes = check.view_nodes(tree(ROOT, button))
        expected = ["hidden stream.portrait chat.hide_highlights/leaderboard"]
        self.assertEqual(expected, found(nodes))
        self.assertEqual(expected, found(check.ui_nodes(
            f'<hierarchy><node resource-id="{tag}" bounds="[0,120][1080,267]"/></hierarchy>')))
        self.assertEqual([], found(nodes, enabled=False))
        hidden = view(1, "jwv", visibility="GONE", **{"getTag()": tag})
        pinned = view(1, "jwv", **{"getTag()": "highlight-pinned-chat"})
        self.assertEqual([], found(check.view_nodes(tree(ROOT, hidden, pinned))))
        self.assertEqual([], found([node(text=tag)]))

    def test_a_placeholder_matches_any_number(self):
        table = {"chat.hide_highlights": {"rules": [{"name": "leaderboard", "strings": ["gift"]}]}}
        found = check.hidden_problems([node(text="Gift a Sub now to be #1!")], "stream.portrait", {"chat.hide_highlights"}, set(),
                                      table, {"gift": ["Gift a Sub now to be #%d!"]})
        self.assertEqual(1, len(found))


class Table(unittest.TestCase):
    def test_every_hiding_feature_of_the_registry_is_in_the_table_or_says_why_not(self):
        titles = check.registry_titles(REGISTRY.read_text(encoding="utf-8"))
        table = check.load_table(GATES / "tour_hidden.json")
        hiding = check.hide_kind(titles)
        self.assertIn("interface.upsells", hiding)
        self.assertIn("interface.hide_bits", hiding)
        for feature in hiding:
            with self.subTest(feature=feature):
                entry = table.get(feature)
                self.assertIsNotNone(entry, f"{feature} hides something: add it to gates/tour_hidden.json")
                self.assertTrue(entry.get("rules") or entry.get("skip", "").strip(), f"{feature}: give rules or a reason to skip")
        self.assertEqual([], sorted(set(table) - set(titles)), "the table names features the registry doesn't have")

    def test_every_rule_names_something_to_look_for_and_its_check_exists(self):
        text = REGISTRY.read_text(encoding="utf-8")
        for feature, entry in check.load_table(GATES / "tour_hidden.json").items():
            for rule in entry.get("rules", []):
                with self.subTest(feature=feature, rule=rule["name"]):
                    self.assertTrue(any(rule.get(k) for k in ("ids", "testIds", "strings", "texts")))
                    if rule.get("when"):
                        self.assertIn(f'Check("{rule["when"]}"', text)


class Logs(unittest.TestCase):
    def test_a_crash_an_anr_and_a_feature_self_repair_stopped(self):
        log = "\n".join([
            "11-30 10:00:00.000  1234  1234 E AndroidRuntime: FATAL EXCEPTION: main",
            "11-30 10:00:01.000   500   600 E ActivityManager: ANR in tv.twitch.android.app (tv.twitch.android.app/.Main)",
            "11-30 10:00:02.000  1234  1234 E ViolaTV : playback.collab failed and is off until the app restarts",
            "11-30 10:00:03.000  1234  1234 I ViolaTV : started in tv.twitch.android.app; 1.1.0",
        ])
        found = [check.signature(p) for p in check.log_problems(log, "stream.portrait", "tv.twitch.android.app")]
        self.assertEqual(["log stream.portrait crash", "log stream.portrait anr", "log stream.portrait failed:playback.collab"], found)


class Settings(unittest.TestCase):
    def test_switch_rows_read_by_their_title(self):
        nodes = [node(text="Hide Bits", checkable=True, checked=True), node(desc="Bits を隠す, Hides it", checkable=True, checked=False),
                 node(text="Hide Bits")]
        found = check.features_on(nodes, {"Hide Bits": "interface.hide_bits", "Bits を隠す": "interface.hide_bits"})
        self.assertEqual({"interface.hide_bits": False}, found)

    def test_a_switch_row_with_its_title_drawn_inside(self):
        # ViolaTV's rows: the checkable row has no text of its own; its title is a text inside it.
        nodes = [node(bounds=(0, 1306, 1080, 1797), checkable=True, checked=True),
                 node(text="Show exact numbers", bounds=(47, 1338, 904, 1399)),
                 node(text="Shows viewers and other counts in full", bounds=(47, 1399, 904, 1712))]
        self.assertEqual({"interface.exact_counts": True}, check.features_on(nodes, {"Show exact numbers": "interface.exact_counts"}))


class Frames(unittest.TestCase):
    def frame(self, band=None):
        import numpy
        frame = numpy.full((400, 300, 3), 120, numpy.uint8)
        if band:
            left, top, right, bottom = band
            frame[top:bottom, left:right] = 0
        return frame

    def test_a_dark_bar_that_comes_and_goes_after_a_tap(self):
        # 2026-11-30: a black bar ran across the player for a few frames after a tap.
        frames = [self.frame(), self.frame((150, 300, 280, 310)), self.frame((20, 300, 150, 310)), self.frame()]
        found = check.transient_bands(frames)
        self.assertEqual([1, 2], [index for index, _ in found])

    def test_a_bar_the_stream_shows_all_along_is_not(self):
        frames = [self.frame((20, 300, 150, 310))] * 4
        self.assertEqual([], check.transient_bands(frames))

    def screen(self, ground=30):
        # A stream of a screen: rows of light icons apart on a ground, with a dark strip near the edge
        # (2026-12-01: a video player's bar, 30 to 42 bright before the controls came).
        import numpy
        frame = numpy.full((400, 300, 3), ground, numpy.uint8)
        for top in range(0, 400, 12):
            for left in range(0, 300, 20):
                frame[top:top + 8, left:left + 10] = 200
        frame[300:310, 20:280] = 40
        return frame

    def dim(self, frame, keep=0.57):
        # The controls' dim over the picture (2026-12-01: 216 came to 122).
        return (frame * keep).astype(frame.dtype)

    def test_the_controls_dim_over_a_dark_part_of_the_stream_is_not_a_bar(self):
        # 2026-12-01: the dark strip fell under 24 with the dim, and the old count saw a bar come and go there.
        picture = self.screen(ground=90)
        frames = [picture] * 5 + [self.dim(picture, keep) for keep in (0.9, 0.75, 0.6)] + [self.dim(picture)] * 12
        self.assertEqual([], check.transient_bands(frames, fps=20))

    def test_text_that_scrolls_in_the_stream_is_not_a_bar(self):
        import numpy
        frames = []
        for step in range(20):
            frame = numpy.full((400, 300, 3), 30, numpy.uint8)
            frame[(120 - 3 * step):(132 - 3 * step), 40:260] = 220  # a line of light text, moving up
            frames.append(frame)
        self.assertEqual([], check.transient_bands(frames, fps=20))

    @staticmethod
    def scrolling():
        # The streamer scrolls their chat past a highlighted row. A gap between lines can be
        # much darker than the pixels at the same screen coordinates a moment either side.
        import numpy
        picture = numpy.random.default_rng(12).integers(80, 190, (300, 320, 3), dtype=numpy.uint8)
        picture[140:150, :216] = 18
        return [numpy.roll(picture, dy, axis=0) for dy in (21, 0, -16)]

    def test_a_gap_scrolling_past_a_highlight_in_the_video_is_not_a_tap_flash(self):
        import numpy
        frames = self.scrolling()
        self.assertEqual([], check.transient_bands(frames))
        self.assertEqual([], check.transient_bands(frames[::-1]))
        # A new line replaces the content after the scroll. The frame before it still shows the gap.
        frames[2] = numpy.full_like(frames[2], 110)
        self.assertEqual([], check.transient_bands(frames))
        self.assertEqual([], check.transient_bands(frames[::-1]))

    def test_a_new_dark_strip_over_scrolling_content_is_still_a_tap_flash(self):
        frames = self.scrolling()
        frames[1][193:205, 0:224] = 18
        self.assertEqual([(1, (0, 193, 224, 205))], check.transient_bands(frames))

    def test_reencoding_noise_at_the_scroll_limit_and_a_real_darker_gap(self):
        for loss in (5, 6):
            with self.subTest(loss=loss):
                frames = self.scrolling()
                frames[1][140:150, :216] -= loss
                expected = [] if loss == 5 else [(1, (0, 140, 216, 150))]
                self.assertEqual(expected, check.transient_bands(frames))

    def test_a_single_scroll_match_may_span_adjacent_pixel_rows(self):
        import numpy
        # The same details occupy several adjacent rows in a scaled video.
        picture = self.scrolling()[1].astype("float32")
        picture = sum(numpy.roll(picture, dy, axis=0) for dy in range(4)) / 4
        picture[140:150, :216] = 18
        frames = [numpy.roll(picture, dy, axis=0) for dy in (21, 0, -16)]
        self.assertEqual([], check.transient_bands(frames))

    def test_motion_alone_cannot_clear_a_dark_strip_over_the_moving_gap(self):
        frames = self.scrolling()
        frames[1][140:150, :216] = 0
        self.assertEqual([(1, (0, 140, 216, 150))], check.transient_bands(frames))

    def test_both_sides_must_scroll_by_the_same_distance(self):
        import numpy
        frames = self.scrolling()
        # Different motion above and below the suspect row. Neither reference reconstructs it.
        for j in (0, 2):
            frames[j][150:] = numpy.roll(frames[1], -3, axis=0)[150:]
            frames[j][140:150] = 120
        self.assertTrue(check.transient_bands(frames))

    def test_a_tap_flash_does_not_follow_just_one_neighbour_or_ambiguous_repeats(self):
        import numpy
        frames = self.scrolling()
        # Only the rows above the candidate still scroll.
        frames[0][171:] = frames[2][134:] = 120
        self.assertTrue(check.transient_bands(frames))
        # Several offsets explain the same pattern, including another dark gap. Keep the finding.
        repeated = numpy.tile(self.scrolling()[1][130:160], (10, 1, 1))
        matches = check.transient_bands([numpy.roll(repeated, dy, axis=0) for dy in (15, 0, -15)])
        self.assertIn((1, (0, 130, 216, 140)), matches)

    def test_scroll_needs_a_full_row_sample_on_both_sides_even_at_the_player_edge(self):
        import numpy
        for top in (29, 30, 260, 261):
            with self.subTest(top=top):
                frames = [numpy.roll(f, top - 140, axis=0) for f in self.scrolling()]
                expected = [] if top in (30, 260) else [(1, (0, top, 216, top + 10))]
                self.assertEqual(expected, check.transient_bands(frames))

    def test_a_see_through_bar_running_up_over_a_screen_as_the_controls_come(self):
        # 2026-11-30, the user's recording at 120 fps: a near-black bar at about 80% rose up the player and shrank
        # from the right over five drawn frames, then the controls dimmed the picture. Over a dark stream.
        import numpy
        picture = self.screen().astype(numpy.float32)
        frames = [picture] * 30
        for step in range(5):
            top, right = 250 - 30 * step, 280 - 30 * step
            frame = picture.copy()
            frame[top:top + 12, 0:right] = frame[top:top + 12, 0:right] * 0.2 + 18 * 0.8
            frames += [frame, frame]
        frames += [picture * keep for keep in (0.9, 0.75, 0.6)] + [picture * 0.57] * 40
        found = check.transient_bands([f.astype(numpy.uint8) for f in frames], fps=120)
        self.assertEqual(list(range(30, 40)), sorted({index for index, _ in found}))
        left, top, right, bottom = found[0][1]
        self.assertTrue(left == 0 and right >= 260 and 250 <= top < bottom <= 262, found[0][1])


class Known(unittest.TestCase):
    PROBLEMS = [check.problem("hidden", "stream.portrait", "interface.hide_bits/bits"),
                check.problem("cut", "stream.controls", "live_time")]

    def test_a_listed_problem_passes_an_unlisted_one_fails(self):
        known = check.read_known("Q3-1 hidden stream.* interface.hide_bits/bits  # Get Bits above the chat\n")
        new, stale = check.judge(self.PROBLEMS, known, ["stream.portrait", "stream.controls"])
        self.assertEqual(["cut stream.controls live_time"], [check.signature(p) for p in new])
        self.assertEqual([], stale)

    def test_a_listed_problem_that_no_longer_shows_on_a_visited_screen_fails(self):
        known = check.read_known("Q3-2 cut stream.controls live_time\nQ3-3 band stream.tap player\nQ3-4 cut vod x (sometimes)\n")
        new, stale = check.judge([], known, ["stream.controls", "vod"])
        self.assertEqual(["Q3-2"], [k["finding"] for k in stale])


class Steps(unittest.TestCase):
    def test_every_step_of_the_tour_is_marked_safe(self):
        # The tour runs no step that is not marked safe (tour.Tour.run); this keeps the table honest too.
        source = (GATES / "tour.py").read_text(encoding="utf-8")
        calls = [n for n in ast.walk(ast.parse(source)) if isinstance(n, ast.Call) and getattr(n.func, "id", "") == "Step"]
        self.assertGreater(len(calls), 10)
        for call in calls:
            safe = [k for k in call.keywords if k.arg == "safe"]
            self.assertTrue(safe and getattr(safe[0].value, "value", None) is True, ast.unparse(call))


class Still(unittest.TestCase):
    """The short tour's check that the stream's picture moves (tour.still)."""

    def test_the_same_picture_twice_is_frozen(self):
        import numpy
        import tour
        frame = numpy.random.default_rng(1).integers(0, 255, (400, 300, 3), dtype=numpy.uint8)
        self.assertLess(tour.moved(frame, frame.copy(), (0, 100, 300, 300)), tour.STILL)

    def test_a_moving_picture_is_not(self):
        import numpy
        import tour
        rng = numpy.random.default_rng(2)
        first = rng.integers(0, 255, (400, 300, 3), dtype=numpy.uint8)
        second = first.copy()
        second[150:200, 50:250] = 255 - second[150:200, 50:250]
        self.assertGreater(tour.moved(first, second, (0, 100, 300, 300)), tour.STILL)

    def test_only_the_player_counts(self):
        import numpy
        import tour
        first = numpy.zeros((400, 300, 3), dtype=numpy.uint8)
        second = first.copy()
        second[0:100] = 255  # the chat above the player changed; the player did not
        self.assertEqual(0.0, tour.moved(first, second, (0, 100, 300, 300)))


class Printing(unittest.TestCase):
    def test_a_tour_another_gate_starts_prints_any_language_to_a_log_in_the_computers_code_page(self):
        import io
        from unittest import mock

        import tour

        class Device:
            def view_server(self):
                return False

        with tempfile.TemporaryDirectory() as folder, mock.patch.object(tour.sys, "stdout", io.TextIOWrapper(io.BytesIO(), encoding="cp932")):
            tour.Tour(Device(), pathlib.Path(folder), None)
            print("  skipped: no row \u25be to tap", file=tour.sys.stdout, flush=True)


class SheetSeamAndClearStageReturn(unittest.TestCase):
    def test_a_sharp_horizontal_colour_jump_across_a_sheet_is_flagged(self):
        import numpy
        flat = numpy.full((1000, 400, 3), (29, 3, 2), dtype=numpy.uint8)
        self.assertEqual([], check.sheet_seam_problems("stream.player_options", flat))
        # Q19-2: Stream Tint's under-video glow started abruptly at videoBottom across both margins.
        seamed = flat.copy()
        seamed[300:600, :] = (62, 23, 17)
        problems = check.sheet_seam_problems("stream.player_options", seamed)
        self.assertEqual(["seam stream.player_options sheet"], [check.signature(p) for p in problems])
        # A thin 2 px horizontal section divider across the sheet is NOT a background seam.
        divider = flat.copy()
        divider[300:302, :] = (62, 23, 17)
        self.assertEqual([], check.sheet_seam_problems("stream.player_options", divider))
        # A divider in the bottom footer (past 85%) is ignored.
        footer = flat.copy()
        footer[900:, :] = (62, 23, 17)
        self.assertEqual([], check.sheet_seam_problems("stream.player_options", footer))

    def test_clear_stage_buttons_must_return_after_closing_the_keyboard(self):
        on = {"interface.clear_stage"}
        # Missing: both views and nodes lack Clear Stage.
        problems = check.clear_stage_missing_problem([node(rid="message_input")], [], "stream.after_chat_input", on)
        self.assertEqual(["missing stream.after_chat_input ClearStage"], [check.signature(p) for p in problems])
        # Present by accessibility description (phone, no view server): passes.
        present = [node(desc="ほかのプレイヤーの操作", bounds=(800, 2100, 920, 2220))]
        self.assertEqual([], check.clear_stage_missing_problem(present, [], "stream.after_chat_input", on))
        # Present by view class (emulator view server): passes.
        views = tree(ROOT, view(1, "io.github.sabopura.violatv.appearance.ClearStage$Stage", x=600, y=2100, w=360, h=120))
        self.assertEqual([], check.clear_stage_missing_problem([], views, "stream.after_chat_input", on))
        # Feature off: passes even when absent.
        self.assertEqual([], check.clear_stage_missing_problem([], [], "stream.after_chat_input", set()))


if __name__ == "__main__":
    unittest.main()

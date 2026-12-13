"""The tour's reading of the views (gates/tour_check.py, gates/tour.py), apart from test_tour, whose table tests read the
registry: these run where only gates/ is copied (gates/regressions.py)."""
import pathlib
import sys
import types
import unittest

GATES = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(GATES))
sys.path.insert(0, str(GATES / "tests"))
import tour  # noqa: E402
import tour_check as check  # noqa: E402
from test_tour import ROOT, tree, view, width  # noqa: E402


class Views(unittest.TestCase):
    def test_a_view_scaled_to_nothing_is_not_shown(self):
        # Q8-3: Hide player buttons scales Clip and Cast to 0.001; read from the views they were taken as shown.
        views = tree(ROOT, view(1, "android.widget.TextView", mid="id/create_clip_text_button",
                                **{"text:mText": "Clip", "drawing:getScaleX()": 0.001, "drawing:getScaleY()": 0.001}),
                     view(2, "android.widget.ImageView"),
                     view(1, "android.widget.TextView", **{"text:mText": "Share", "drawing:getScaleX()": 0.4}))
        self.assertEqual([True, False, False, True], [v["visible"] for v in views])
        self.assertEqual(["", "Share"], [n["text"] for n in check.view_nodes(views)])


class Settling(unittest.TestCase):
    def test_a_view_read_off_the_screen_is_read_again_and_only_one_that_stays_out_counts(self):
        # Q8-3: after the screen's size changed, the message bar's buttons read below the screen for some seconds while
        # they were drawn in place.
        out = tree(ROOT, view(1, "io.github.sabopura.violatv.appearance.ClearStage$Stage", x=550, y=2495, w=388, h=126))
        back = tree(ROOT, view(1, "io.github.sabopura.violatv.appearance.ClearStage$Stage", x=550, y=2198, w=388, h=126))
        first = check.layout_problems(out, "stream.phone", 420, width)
        self.assertEqual(["offscreen"], [p["kind"] for p in first])
        reads = []

        def fake(reading):
            def views(shot):
                reads.append(shot.name)
                return reading.pop(0)
            return types.SimpleNamespace(views=views, d=types.SimpleNamespace(density=420), measure=width)

        wait = tour.OFFSCREEN_WAIT
        tour.OFFSCREEN_WAIT = 0
        try:
            shot = pathlib.Path("097-stream.phone.png")
            self.assertEqual([], tour.Tour.settled(fake([out, back]), first, "stream.phone", shot, []))
            self.assertEqual(["097-stream.phone-again1.png", "097-stream.phone-again2.png"], reads)
            stays = tour.Tour.settled(fake([out, out, out]), first, "stream.phone", shot, [])
            self.assertEqual(["offscreen"], [p["kind"] for p in stays])
            # Nothing off the screen: nothing is read again.
            reads.clear()
            self.assertEqual([], tour.Tour.settled(fake([]), [], "stream.phone", shot, []))
            self.assertEqual([], reads)
        finally:
            tour.OFFSCREEN_WAIT = wait

    def test_a_transient_zero_sized_violatv_view_is_read_again_and_a_stuck_one_still_fails(self):
        # Loading-state DanmakuButton can report 0x0 on one frame before layout settles; a truly stuck 0x0 still fails.
        zero = tree(ROOT, view(1, "io.github.sabopura.violatv.danmaku.DanmakuButton", x=10, y=10, w=0, h=0))
        sized = tree(ROOT, view(1, "io.github.sabopura.violatv.danmaku.DanmakuButton", x=10, y=10, w=126, h=126))
        first = check.layout_problems(zero, "stream.portrait", 420, width)
        self.assertEqual(["zero"], [p["kind"] for p in first])

        def fake(reading):
            return types.SimpleNamespace(views=lambda shot: reading.pop(0), d=types.SimpleNamespace(density=420), measure=width)

        wait = tour.OFFSCREEN_WAIT
        tour.OFFSCREEN_WAIT = 0
        try:
            shot = pathlib.Path("010-stream.portrait.png")
            self.assertEqual([], tour.Tour.settled(fake([sized]), first, "stream.portrait", shot, []))
            stays = tour.Tour.settled(fake([zero, zero, zero]), first, "stream.portrait", shot, [])
            self.assertEqual(["zero"], [p["kind"] for p in stays])
        finally:
            tour.OFFSCREEN_WAIT = wait


class FindPlayer(unittest.TestCase):
    @staticmethod
    def node(rid="", cls="android.view.View", desc="", bounds=(0, 0, 1080, 608)):
        return {"id": rid, "class": cls, "text": "", "desc": desc, "bounds": bounds}

    def test_native_player_is_found_first(self):
        nodes = [self.node(rid="player_background", bounds=(0, 63, 1080, 670)),
                 self.node(rid="rn_theatre_container", bounds=(0, 0, 1080, 2400))]
        self.assertEqual("player_background", tour.find_player(nodes)["id"])

    def test_rn_theatre_player_finds_controls_texture_or_fallback(self):
        rn = self.node(rid="rn_theatre_container", bounds=(0, 63, 1080, 2400))
        controls = self.node(desc="Show player controls", bounds=(0, 63, 1080, 670))
        self.assertEqual((0, 63, 1080, 670), tour.find_player([rn, controls])["bounds"])
        tex = self.node(cls="android.view.TextureView", bounds=(0, 63, 1080, 670))
        self.assertEqual((0, 63, 1080, 670), tour.find_player([rn, tex])["bounds"])
        # Fallback to 16:9 top band when neither controls nor TextureView is exposed.
        fb = tour.find_player([rn])
        self.assertEqual((0, 63, 1080, 63 + round(1080 * 9 / 16)), fb["bounds"])

    def test_stream_chat_scroll_ignores_offscreen_chat_items_above_player(self):
        from unittest import mock
        swipes = []

        class FakeDevice:
            def height(self):
                return 2400

            def shell(self, *args):
                if args[:2] == ("input", "swipe"):
                    swipes.append(args)
                return ""

        t = mock.Mock()
        t.d = FakeDevice()
        t.player = (0, 140, 1080, 740)
        t.args = mock.Mock(long=False)
        t.language = "en"
        t.open_stream.return_value = True
        t.show_controls.return_value = False
        t.ui.return_value = [
            {"id": "chat_message_item", "bounds": (0, 200, 1080, 260)},
            {"id": "chat_message_item", "bounds": (0, 1150, 1080, 1210)},
        ]
        tour.stream(t)
        self.assertEqual(1, len(swipes))
        self.assertGreater(swipes[0][3], t.player[3] + 100)


if __name__ == "__main__":
    unittest.main()

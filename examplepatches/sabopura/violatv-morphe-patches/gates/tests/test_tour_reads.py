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


if __name__ == "__main__":
    unittest.main()

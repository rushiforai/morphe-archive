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


class PublicTarget(unittest.TestCase):
    def test_comparisons_use_a_finished_recording_even_when_the_newest_is_live(self):
        from io import BytesIO
        import json
        from unittest import mock

        def video(key, time, length):
            return {"node": {"id": key, "createdAt": time, "lengthSeconds": length}}

        videos = [video("10", "2026-12-21T20:53:50Z", 49914), video("9", None, 4000),
                  video("8", "2026-12-21T19:00:00Z", 5000)]
        live = {"createdAt": "2026-12-21T20:53:45Z", "broadcaster": {"login": "live", "videos": {"edges": videos}}}

        def target(finished, restricted=False):
            calls = []

            def reply(req, timeout):
                calls.append(json.loads(req.data)["query"])
                rights = {"chansub": {"restricted_bitrates": ["chunked"] if restricted else []}}
                data = ({"streams": {"edges": [{"node": live}]}} if len(calls) == 1 else
                        {"videoPlaybackAccessToken": {"value": json.dumps(rights)}})
                return BytesIO(json.dumps({"data": data}).encode())

            with mock.patch.object(tour.urllib.request, "urlopen", side_effect=reply):
                result = tour.public_live_target(finished=finished)
            return result, calls

        self.assertEqual(("live", "10"), target(False)[0])
        result, queries = target(True)
        self.assertEqual(("live", "8"), result)
        self.assertIn('id: "8"', queries[1])
        self.assertEqual(("live", None), target(True, restricted=True)[0])
        videos[-1] = video("8", "2026-12-21T20:53:44Z", 3600)
        result, queries = target(True)
        self.assertEqual(("live", None), result)
        self.assertEqual(1, len(queries))


class Views(unittest.TestCase):
    def test_view_dump_ends_without_waiting_for_the_gear_to_fade(self):
        from unittest import mock

        device = tour.Device("emulator-5578", "example")
        for tail in (b"DONE.\n", b"DONE.\nDONE\n", b"DONE.\r\nDONE\r\n"):
            with self.subTest(tail=tail), mock.patch.object(tour.socket, "create_connection") as connect:
                sock = connect.return_value.__enter__.return_value
                sock.recv.side_effect = [b"first row\n", b"last row\n" + tail, AssertionError("extra read")]
                self.assertEqual("first row\nlast row\n" + tail.decode(), device.view_command("DUMP abc"))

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
        self.assertIs(controls, tour.find_player([rn, controls]))
        tex = self.node(cls="android.view.TextureView", bounds=(0, 63, 1080, 670))
        self.assertIs(tex, tour.find_player([rn, tex]))
        # Fallback to 16:9 top band when neither controls nor TextureView is exposed.
        fb = tour.find_player([rn])
        self.assertEqual((0, 63, 1080, 63 + round(1080 * 9 / 16)), fb["bounds"])

    def test_rn_surface_is_the_page_not_the_video(self):
        rn = self.node(rid="rn_theatre_container", bounds=(0, 63, 1080, 2400))
        page = self.node(cls="com.facebook.react.runtime.ReactSurfaceView", bounds=(0, 63, 1080, 2253))
        for cls in ("android.view.TextureView", "android.view.SurfaceView"):
            video = self.node(cls=cls, bounds=(0, 64, 1080, 671))
            self.assertIs(video, tour.find_player([page, rn, video]))
        self.assertEqual((0, 63, 1080, 671), tour.find_player([page, rn])["bounds"])

    def test_player_options_uses_the_gear_not_quick_quality(self):
        from unittest import mock

        gear = self.node("settings_button")
        quality = self.node(desc="Quality")
        settings = self.node("stream_settings_container")
        for views in (True, False):
            with self.subTest(views=views), mock.patch.object(tour.time, "sleep"):
                t = mock.Mock(views_available=views)
                t.view_nodes.return_value = [gear]
                t.d.snapshot.return_value = ("", [gear])
                t.ui.return_value = [quality, settings]
                self.assertIsNone(tour.player_options(t))
                t.show_controls.assert_called_once_with()
                t.d.tap.assert_called_once_with(gear, "player settings gear")
                t.look.assert_called_once_with("stream.player_options", settle=2)
                t.d.key.assert_called_once_with("KEYCODE_BACK")
                t.resume.assert_called_once_with()

                t.reset_mock()
                t.ui.side_effect = [[self.node("player_background")], [settings]]
                self.assertIsNone(tour.player_options(t))
                self.assertEqual(2, t.show_controls.call_count)
                self.assertEqual(2, t.resume.call_count)
                t.look.assert_called_once_with("stream.player_options", settle=2)

                t.reset_mock()
                t.ui.side_effect = None
                t.ui.return_value = [quality]
                self.assertEqual("could not open player options", tour.player_options(t))
                t.look.assert_not_called()
                t.resume.assert_called_once_with()

                t.reset_mock()
                t.view_nodes.return_value = [quality]
                t.d.snapshot.return_value = ("", [quality])
                self.assertEqual("could not find the player settings gear", tour.player_options(t))
                t.d.tap.assert_not_called()
                t.resume.assert_called_once_with()

                t.reset_mock()
                t.show_controls.return_value = False
                self.assertEqual("could not open player options", tour.player_options(t))
                t.d.tap.assert_not_called()
                t.resume.assert_not_called()

    def test_a_covered_player_waits_for_the_stream_before_tapping(self):
        from unittest import mock
        import tempfile

        with tempfile.TemporaryDirectory() as folder, mock.patch.object(tour.time, "sleep"):
            d = mock.Mock()
            t = tour.Tour(d, pathlib.Path(folder), None)
            wide = self.node("player_background", bounds=(0, 0, 2400, 1080))
            small = self.node("player_background", bounds=(0, 63, 1080, 671))
            ad = self.node(bounds=(980, 325, 1420, 373))
            ad["text"] = "Ad muted and hidden • 0:26"
            action = self.node(bounds=(984, 501, 1415, 617))
            action["text"] = "Open proxy settings"
            chat = dict(ad, bounds=(0, 1100, 1080, 1220))
            t.view_nodes = mock.Mock(side_effect=[[wide, ad, action], [], [small, chat]])
            self.assertTrue(t.show_controls())
            d.shell.assert_called_once_with("input tap 540 367; sleep 0.7; input tap 540 367")

            d.reset_mock()
            t.view_nodes = mock.Mock(return_value=[wide, dict(ad, text="広告を消音・非表示中")])
            with mock.patch.object(tour.time, "monotonic", side_effect=[0, 301]):
                with self.assertRaises(tour.Refused):
                    t.show_controls()
            d.shell.assert_not_called()

            t.views_available = False
            t.player = wide["bounds"]
            t.ui = mock.Mock(return_value=[])
            self.assertFalse(t.show_controls())
            d.shell.assert_not_called()

    def test_the_tour_never_taps_an_ad_pause_button(self):
        from unittest import mock
        import tempfile

        with tempfile.TemporaryDirectory() as folder, mock.patch.object(tour.time, "sleep"):
            d = mock.Mock()
            t = tour.Tour(d, pathlib.Path(folder), None)
            theatre = self.node("rn_theatre_container", bounds=(0, 136, 1080, 2400))
            overlay = dict(self.node("0x23", bounds=(0, 136, 1080, 744)), testId="theatre-ad-overlay")
            pause = dict(self.node(bounds=(488, 387, 593, 492)), testId="theatre-ad-play-pause")
            native = self.node("player_background", bounds=(0, 63, 1080, 671))
            outside = dict(overlay, bounds=(0, 671, 1080, 730))
            # The compact shield is a Drawable. No TextView says "Ad muted".
            t.view_nodes = mock.Mock(side_effect=[[theatre, overlay, pause], [], [native, outside]])
            self.assertTrue(t.show_controls())
            d.shell.assert_called_once_with("input tap 540 367; sleep 0.7; input tap 540 367")
            for ad in (overlay, self.node("ad_countdown_text"), self.node("ad_progress_bar"),
                       self.node("ad_overlay_root"), self.node("video_ad_mute_button")):
                d.reset_mock()
                t.view_nodes = mock.Mock(return_value=[native, ad])
                with mock.patch.object(tour.time, "monotonic", side_effect=[0, 181]):
                    with self.assertRaises(tour.Refused):
                        t.show_controls()
                d.shell.assert_not_called()

    def test_motion_requires_an_uncovered_player_at_both_ends(self):
        from unittest import mock
        import tempfile
        import numpy

        with tempfile.TemporaryDirectory() as folder, mock.patch.object(tour.time, "sleep"):
            d = mock.Mock()
            t = tour.Tour(d, pathlib.Path(folder), None)
            t.player = (0, 0, 20, 20)
            player = self.node("player_background", bounds=(0, 40, 100, 100))
            overlay = dict(player, id="0x20", testId="theatre-ad-overlay")
            clear = [player]
            ad = [player, overlay]
            frame = numpy.zeros((130, 100, 3), dtype=numpy.uint8)
            moved = frame.copy()
            moved[40:100] = 255
            t.view_nodes = mock.Mock(side_effect=[ad, clear, clear])
            with mock.patch("cv2.imread", side_effect=[frame, moved, moved]):
                self.assertIsNone(tour.still(t))
            self.assertEqual([], t.problems)
            self.assertEqual(3, t.view_nodes.call_count)
            self.assertEqual(2, d.screenshot.call_count)

            # A changing ad, a missing window and a frozen live picture must not qualify as live motion.
            for readings in ([clear, ad], [clear, []], [[]]):
                t.view_nodes = mock.Mock(side_effect=readings)
                with mock.patch("cv2.imread", side_effect=[frame, moved, moved]):
                    self.assertTrue(tour.still(t))
            t.view_nodes = mock.Mock(return_value=clear)
            with mock.patch("cv2.imread", return_value=frame):
                self.assertIsNone(tour.still(t))
            self.assertEqual(["frozen"], [p["kind"] for p in t.problems])
            self.assertIn("10 s", t.problems[0]["detail"])

    def test_motion_skipped_beside_a_frozen_stream_is_still_unverified(self):
        from unittest import mock

        frozen = {"frozen stream.still player": "0% changed"}
        missing = {"skipped the picture moves": "the player was covered"}
        for first, second in ((missing, frozen), (frozen, missing), (missing, missing), (frozen, frozen)):
            checker = mock.Mock()
            checker.tour.side_effect = [first, second]
            self.assertTrue(tour.Short.check(checker, "setting-015", []))
            self.assertEqual(2, checker.tour.call_count)
        for first, second in ((missing, {}), (frozen, {"skipped home": "a tip"}), ({"skipped home": "a tip"}, frozen)):
            checker = mock.Mock()
            checker.tour.side_effect = [first, second]
            self.assertEqual([], tour.Short.check(checker, "setting-015", []))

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


class PhoneScreens(unittest.TestCase):
    def test_density_changes_use_the_wide_screen_and_restore_the_device(self):
        from unittest import mock
        for fail in (None, "stream.phone"):
            d = mock.Mock(base_density=450)
            sizes = []
            active = {"size": "reset", "density": "reset"}

            def shell(command, key, value):
                self.assertEqual("wm", command)
                if key == "density":
                    self.assertEqual(tour.FOLD[0], active["size"])
                active[key] = value

            def look(screen, settle):
                sizes.append((screen, active["size"], active["density"], d.density))
                if screen == fail:
                    raise RuntimeError("interrupted read")

            d.shell.side_effect = shell
            t = types.SimpleNamespace(d=d, look=look, player=(0, 94, 1080, 702))
            with mock.patch.object(tour.time, "sleep"):
                if fail:
                    with self.assertRaisesRegex(RuntimeError, "interrupted read"):
                        tour.sizes(t)
                else:
                    tour.sizes(t)
            self.assertEqual({"size": "reset", "density": "reset"}, active)
            self.assertEqual(450, d.density)
            expected = [("stream.fold", *tour.FOLD, int(tour.FOLD[1])),
                        ("stream.phone", *tour.PHONE, int(tour.PHONE[1])),
                        ("stream.size_reset", "reset", "reset", 450)]
            self.assertEqual(expected[:2] if fail else expected, sizes)

    def test_browse_cannot_stand_in_for_a_stream_after_resizing(self):
        import tempfile
        from unittest import mock
        for screen in ("stream.fold", "stream.phone", "stream.size_reset"):
            with tempfile.TemporaryDirectory() as folder:
                device = mock.Mock(package="tv.twitch.android.app.sabopura")
                device.adb.return_value = ""
                device.view_server.return_value = False
                t = tour.Tour(device, pathlib.Path(folder), None)
                t.language = "ja"
                t.player = (0, 0, 1080, 608)
                for rid in ("player_background", "rn_theatre_container", "viewer_bottom_nav_explore"):
                    nodes = [FindPlayer.node(rid)]
                    device.nodes.return_value = ("", nodes)
                    t.look(screen, settle=0)
                    if rid == "viewer_bottom_nav_explore":
                        self.assertEqual(["missing"], [p["kind"] for p in t.problems])
                        self.assertIsNone(t.player)
                    else:
                        self.assertFalse(t.problems)
                        self.assertEqual(nodes[0]["bounds"], t.player)

    def test_a_clip_close_icon_is_not_a_tip(self):
        from unittest import mock

        for label in ("閉じる", "Dismiss"):
            close = FindPlayer.node("", desc=label)
            skip = FindPlayer.node("tooltip_close_button", desc=label)
            for nodes, expected in (([close], None), ([close, skip], skip)):
                t = mock.Mock()
                t.ui.side_effect = [nodes, []]
                with mock.patch.object(tour.time, "sleep"):
                    tour.Tour.dismiss_prompts(t)
                taps = [] if expected is None else [mock.call(expected, "a one-time tip")]
                self.assertEqual(taps, t.d.tap.call_args_list)
        for label in ("Not Now", "今はしない"):
            t = mock.Mock()
            tip = FindPlayer.node("", desc=label)
            t.ui.side_effect = [[tip], []]
            with mock.patch.object(tour.time, "sleep"):
                tour.Tour.dismiss_prompts(t)
            t.d.tap.assert_called_once_with(tip, "a one-time tip")

    def test_a_clip_grid_or_mini_player_cannot_pass_as_the_open_clip(self):
        import tempfile
        from unittest import mock

        for width in (0, 350, 1080):
            with tempfile.TemporaryDirectory() as folder:
                device = mock.Mock(package="tv.twitch.android.app.sabopura")
                device.adb.return_value = ""
                device.view_server.return_value = False
                device.width.return_value = 1080
                t = tour.Tour(device, pathlib.Path(folder), None)
                nodes = [FindPlayer.node("clip_thumbnail")]
                if width:
                    nodes.append(FindPlayer.node("player_view_delegate", bounds=(0, 94, width, 1729)))
                device.nodes.return_value = ("", nodes)
                t.look("clip", settle=0)
                self.assertEqual([] if width == 1080 else ["missing"], [p["kind"] for p in t.problems])

    def test_a_live_card_can_push_the_recordings_below_the_phone_screen(self):
        from unittest import mock

        def visit(route, *, selected=True, focused=True, below=True, already=False):
            t = mock.Mock()
            t.direct_vod = None
            t.args.long = False
            t.d.package = "test.twitch"
            t.d.width.return_value, t.d.height.return_value = 1080, 2316
            t.d.focus.return_value = ("window", "test.twitch/Browse" if focused else "other/Screen")
            tab = {"selected": selected, "text": "Videos", "desc": "", "package": t.d.package}
            t.ui.return_value = [tab]
            t.d.snapshot.return_value = ("", [tab])
            clicked = []

            def tap(ids=(), **kwargs):
                if "vod_thumbnail" not in ids:
                    return True
                clicked.append((ids, t.d.shell.call_count))
                return already or (below and t.d.shell.called)

            t.tap.side_effect = tap
            with mock.patch.object(tour.time, "sleep"):
                result = route(t)
            return result, clicked, t.d.shell.call_args_list

        for route in (tour.channel, tour.one_video):
            self.assertIsNone(visit(route, already=True)[0])
            self.assertEqual([], visit(route, already=True)[2])
            for condition in ({"selected": False}, {"focused": False}):
                result, taps, commands = visit(route, **condition)
                self.assertEqual("no video", result)
                self.assertEqual([], commands)
            result, taps, commands = visit(route)
            self.assertIsNone(result)
            self.assertEqual([(("vod_thumbnail", "duration_text"), i) for i in (0, 1)], taps)
            self.assertEqual(1, len(commands))
            cmd, gesture, x, start, end_x, end, duration = commands[0].args
            self.assertEqual(("input", "swipe", 540, 540), (cmd, gesture, x, end_x))
            self.assertLess(0, end)
            self.assertLess(end, start)
            self.assertLess(start, 2116)
            result, taps, commands = visit(route, below=False)
            self.assertEqual("no video", result)
            self.assertEqual(1, len(commands))

    def test_channel_cards_with_an_id_in_the_thumbnail_name(self):
        def element(name, cls="ImageView"):
            return f'<node class="android.widget.{cls}" resource-id="{name}" bounds="[45,2038][776,2116]" />'

        xml = ("<hierarchy>" + element("channel-profile-live-preview") + element("channel-profile-follow-button")
               + element("category-video-card-112233-body") + element("category-video-card-x-thumbnail")
               + element("category-clip-thumbnail-Clip_example-2", "Button") + element("category-clip-thumbnail-Clip_example-2")
               + element("category-video-card-112233-thumbnail") + element("tv.twitch.android.app:id/vod_thumbnail")
               + "</hierarchy>")
        nodes = check.ui_nodes(xml)
        self.assertEqual([""] * 5 + ["clip_thumbnail", "vod_thumbnail", "vod_thumbnail"], [n["id"] for n in nodes])
        self.assertIs(nodes[6], tour.find(nodes, ids=("vod_thumbnail", "duration_text")))
        self.assertIs(nodes[5], tour.find(nodes, ids=("clip_thumbnail", "thumbnail", "duration_text", "aspect_ratio_image")))
        self.assertIsNone(tour.find(nodes, ids=("thumbnail",)))

    def test_an_empty_phone_read_is_retried_once_and_still_fails_if_unreadable(self):
        import tempfile
        from unittest import mock
        page = ("<hierarchy/>", [{"text": "", "desc": "", "id": "activity", "bounds": (0, 0, 10, 10)}])
        for replies, problems in (([page], []), ([("", []), page], []), ([("", []), ("", [])], ["unread"])):
            with tempfile.TemporaryDirectory() as folder:
                device = mock.Mock(package="tv.twitch.android.app.sabopura")
                device.adb.return_value = ""
                device.view_server.return_value = False
                device.nodes.return_value = replies[0]
                device.snapshot.return_value = replies[-1]
                t = tour.Tour(device, pathlib.Path(folder), None)
                t.look("activity", settle=0)
                self.assertEqual(problems, [p["kind"] for p in t.problems])
                device.nodes.assert_called_once()
                self.assertEqual(len(replies) - 1, device.snapshot.call_count)
                self.assertEqual("snapshot" if len(replies) == 2 else "uiautomator", t.results[-1]["read"])
                self.assertEqual(replies[-1][1], t.ui())

    def test_a_clip_over_the_nav_bar_cannot_count_as_activity_or_profile(self):
        import tempfile
        from unittest import mock
        args = types.SimpleNamespace(signed_in=True, long=False, package="tv.twitch.android.app.sabopura")
        for active in ("activity", "profile", ""):
            with tempfile.TemporaryDirectory() as folder:
                xml = "<hierarchy>" + "".join(
                    f'<node resource-id="app:id/viewer_bottom_nav_{tab}" selected="{str(active == tab).lower()}" '
                    'bounds="[648,2116][864,2274]" />' for tab in ("activity", "profile")) + "</hierarchy>"
                device = mock.Mock(package=args.package)
                device.adb.return_value = ""
                device.view_server.return_value = False
                device.nodes.return_value = xml, check.ui_nodes(xml)
                t = tour.Tour(device, pathlib.Path(folder), args)
                t.fresh = mock.Mock()
                t.tap = mock.Mock(return_value=True)
                with mock.patch.object(tour.time, "sleep"):
                    tour.tabs(t)
                self.assertEqual([tab for tab in ("activity", "profile") if tab != active],
                                 [p["screen"] for p in t.problems])
                t.fresh.assert_called_once()

    def test_a_host_timeout_reading_the_phone_reaches_the_window_snapshot(self):
        import subprocess
        import tempfile
        from unittest import mock
        with tempfile.TemporaryDirectory() as folder:
            device = tour.Device("phone", "tv.twitch.android.app.sabopura")
            device.view_server = mock.Mock(return_value=False)
            device.shell = mock.Mock(side_effect=["", subprocess.TimeoutExpired(["uiautomator", "dump"], 42)])
            device.snapshot = mock.Mock(return_value=("", [{"text": "Activity"}]))
            t = tour.Tour(device, pathlib.Path(folder), None)
            try:
                self.assertEqual([{"text": "Activity"}], t.ui())
            except subprocess.TimeoutExpired:
                self.fail("a failed dump skipped the snapshot")
            device.snapshot.assert_called_once()

    def test_window_snapshot_requires_the_same_focused_app_and_cleans_up(self):
        from unittest import mock
        package = "tv.twitch.android.app.sabopura"
        focus = ("abc", package + "/.Landing")
        other = ("abc", "other.app/.Landing")

        def snapshot(first, last, source, success=True):
            d = tour.Device("phone", package)
            d.focus = mock.Mock(side_effect=[first, last])
            d.shell = mock.Mock(return_value="OK (1 test)" if success else "FAIL")
            xml = f'<hierarchy><node package="{source}" text="Clip" bounds="[0,0][10,10]" /></hierarchy>'
            d.adb = mock.Mock(return_value=xml.encode())
            with mock.patch.object(tour, "window_reader", return_value="reader.jar"):
                raw, nodes = d.snapshot()
            if first != focus:
                d.adb.assert_not_called()
            else:
                read, = [call for call in d.shell.call_args_list if "ReadWindow" in call.args]
                seconds = int(read.args[1])
                self.assertGreater(seconds, 24)  # The S23 needs over 23 s for a clip above the grid.
                self.assertLessEqual(seconds, 60)
                self.assertGreater(read.kwargs["timeout"], seconds)
                remove = d.shell.call_args.args
                self.assertEqual(("rm", "-f"), remove[:2])
                self.assertTrue(remove[2].startswith("/data/local/tmp/violatv-"))
                self.assertEqual(remove[2][:-4] + ".xml", remove[3])
            return nodes

        self.assertEqual("Clip", snapshot(focus, focus, package)[0]["text"])
        self.assertEqual([], snapshot(other, other, package))
        self.assertEqual([], snapshot(focus, other, package))
        self.assertEqual([], snapshot(focus, focus, "other.app"))
        self.assertEqual([], snapshot(focus, focus, package, success=False))


if __name__ == "__main__":
    unittest.main()

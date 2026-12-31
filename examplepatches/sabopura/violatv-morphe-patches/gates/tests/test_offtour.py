"""G6 past the start screen (gates/offtour.py): what counts as a difference, screen by screen."""
import pathlib
import sys
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import offtour  # noqa: E402


def screen(views=(), tls=(), dns=(), exceptions=(), captured=True):
    tls, dns = set(tls), set(dns)
    return {"screen": set(views), "tls": tls, "dns": dns, "hosts": tls | dns, "exceptions": set(exceptions),
            "captured": captured, "alive": True, "read": True}


class Compare(unittest.TestCase):
    def test_the_same_screens_have_no_difference(self):
        run = {"start": screen({"A#b"}, {"gql.twitch.tv"})}
        self.assertEqual({}, offtour.compare([run] * 3, [run] * 3))

    def test_a_view_in_every_run_of_one_side_only_is_a_difference(self):
        a = {"start": screen({"A#b", "Banner#ad"})}
        b = {"start": screen({"A#b"})}
        self.assertEqual({"start": {"screen": {"onlyA": ["Banner#ad"]}}}, offtour.compare([a] * 3, [b] * 3))

    def test_what_changes_from_run_to_run_is_not(self):
        with_card = {"start": screen({"A#b", "Card#x"})}
        without = {"start": screen({"A#b"})}
        self.assertEqual({}, offtour.compare([with_card, without, with_card], [without] * 3))

    def test_a_host_the_other_side_looked_up_is_not(self):
        a = {"start": screen(tls={"gql.twitch.tv", "x.example"})}
        b = {"start": screen(tls={"gql.twitch.tv"}, dns={"x.example"})}
        self.assertEqual({}, offtour.compare([a] * 3, [b] * 3))

    def test_a_screen_only_one_side_reaches_is_a_difference(self):
        a = {"start": screen(), "clip": screen()}
        b = {"start": screen()}
        self.assertEqual({"clip": {"reached": {"onlyA": True, "onlyB": False}}}, offtour.compare([a] * 3, [b] * 3))

    def test_a_screen_with_the_switches_on_is_not_compared(self):
        a = {"stream": screen({"Player#p"})}
        b = {"stream.on": screen({"Player#p", "Danmaku#d"}), "stream": screen({"Player#p"})}
        self.assertEqual({}, offtour.compare([a] * 3, [b] * 3))

    def test_an_unread_screen_is_left_out_of_the_views(self):
        read = {"stream": screen({"Player#p", "Chat#c"})}
        unread = {"stream": dict(screen(), read=False)}
        self.assertEqual({}, offtour.compare([read] * 3, [unread, read, read]))

    def test_only_what_every_round_shows_counts(self):
        first = {"start": {"tls": {"onlyA": ["x.example", "y.example"]}}}
        second = {"start": {"tls": {"onlyA": ["y.example"]}}}
        self.assertEqual({"start": {"tls": {"onlyA": ["y.example"]}}}, offtour.agreed(first, second))


class Beside(unittest.TestCase):
    """The watch part's variants against the baseline run taken beside them (the same streams): what differs only from
    the earlier baselines is no difference, and what could not be compared is blind, not a pass."""
    BASE = {"stream": screen({"Player#p"})}
    BOARD = {"stream": screen({"Player#p", "Leaderboard#l"})}

    def test_views_that_differ_only_from_earlier_baselines_are_blind_not_a_difference(self):
        beside = {"stream": dict(screen(), read=False)}
        variant = [self.BOARD] * 3
        self.assertEqual({}, offtour.compare([self.BASE] * 3 + [beside], variant, current=[beside]))
        unseen = offtour.unseen([self.BASE] * 3 + [beside], variant, current=[beside])
        self.assertEqual(1, len(unseen))
        self.assertIn("stream", unseen[0])

    def test_views_the_baseline_beside_shows_too_are_no_difference(self):
        variant = [self.BOARD] * 3
        self.assertEqual({}, offtour.compare([self.BASE] * 3 + [self.BOARD], variant, current=[self.BOARD]))
        self.assertEqual([], offtour.unseen([self.BASE] * 3 + [self.BOARD], variant, current=[self.BOARD]))

    def test_views_that_differ_from_the_baseline_beside_are_a_difference(self):
        variant = [self.BOARD] * 3
        self.assertEqual({"stream": {"screen": {"onlyB": ["Leaderboard#l"]}}},
                         offtour.compare([self.BASE] * 4, variant, current=[self.BASE]))

    def test_current_is_not_mixed_with_earlier_baselines_for_onlyA_or_onlyB(self):
        # review-Q16 #2: earlier baselines watched different streams; mixing them into current hides real onlyA/onlyB.
        # onlyA: earlier baselines lacked Leaderboard, current (same stream) has it, variant hid it -> must be onlyA!
        self.assertEqual({"stream": {"screen": {"onlyA": ["Leaderboard#l"]}}},
                         offtour.compare([self.BASE] * 3 + [self.BOARD], [self.BASE] * 3, current=[self.BOARD]))
        # onlyB: earlier baselines had Leaderboard, current (same stream) lacks it, variant left it -> must be onlyB!
        self.assertEqual({"stream": {"screen": {"onlyB": ["Leaderboard#l"]}}},
                         offtour.compare([self.BOARD] * 3 + [self.BASE], [self.BOARD] * 3, current=[self.BASE]))

    def test_unread_current_is_blind_even_when_variant_matches_earlier_baselines(self):
        # review-Q16 #2: if current could not be read, matching an old baseline must still be flagged as unread_beside.
        beside = {"stream": dict(screen(), read=False)}
        self.assertIn("stream", offtour.unread_beside([self.BASE] * 3 + [beside], [self.BASE] * 3, current=[beside]))

    def test_both_sides_unread_is_blind(self):
        # review-Q16 #3: if neither side could read the screen, views were never compared -> must be blind.
        unread = {"vod": dict(screen({"Player#p"}, {"gql.twitch.tv"}), read=False)}
        self.assertEqual({"vod": "both"}, offtour.unread_side([unread] * 3, [unread] * 3))
        unseen = offtour.unseen([unread] * 3, [unread] * 3)
        self.assertEqual(1, len(unseen))
        self.assertIn("vod", unseen[0])

    def test_a_screen_some_runs_did_not_reach_is_blind(self):
        home = {"home": screen()}
        both = dict(home, stream=screen({"Player#p"}))
        self.assertEqual({}, offtour.compare([both] * 3, [both, home, both]))
        unseen = offtour.unseen([both] * 3, [both, home, both])
        self.assertEqual(1, len(unseen))
        self.assertIn("stream", unseen[0])

    def test_a_screen_reached_only_with_the_switches_on_is_neither_compared_nor_blind(self):
        base = {"home": screen(tls={"gql.twitch.tv", "trowel.twitch.tv"})}
        variant = {"home.on": screen(tls={"gql.twitch.tv"})}
        self.assertEqual({}, offtour.compare([base] * 3, [variant] * 3))
        self.assertEqual([], offtour.unseen([base] * 3, [variant] * 3))


class Replay(unittest.TestCase):
    """A video's chat replay comes from Twitch's servers: in the watch part of 2026-12-03, from 02:37 on, it stayed
    empty in about half the runs, the baseline's too (no switch touched), and the danmaku page's three runs happened to
    be all empty while the baseline beside showed it. A screen whose replay did not come is not read; when no run of one
    side could be read, the views were not compared, which is blind."""
    VIDEO = {"vod": screen({"Player#p", "Row#chomment_root_view"}, {"gql.twitch.tv"})}
    EMPTY = {"vod": dict(screen({"Player#p"}, {"gql.twitch.tv"}), read=False)}

    def test_a_screen_waits_for_what_it_needs_and_is_unread_without_it(self):
        class Device:
            def __init__(self, answers):
                self.answers = answers

            def nodes(self, tries=1):
                return None, [{"class": "Row", "id": i} for i in self.answers.pop(0)]
        slept = []
        nodes, read = offtour.read_screen(Device([["player"], ["player", "chomment_root_view"]]), ("chomment_root_view",),
                                          wait=20, sleep=slept.append)
        self.assertTrue(read)
        self.assertEqual(2, len(nodes))
        nodes, read = offtour.read_screen(Device([["player"]] * 10), ("chomment_root_view",), wait=9, sleep=slept.append)
        self.assertFalse(read)
        self.assertEqual(1, len(nodes))
        nodes, read = offtour.read_screen(Device([[]]), (), wait=20, sleep=slept.append)
        self.assertFalse(read)

    def test_a_screen_no_run_of_one_side_could_read_is_blind(self):
        self.assertEqual({}, offtour.compare([self.VIDEO] * 3, [self.EMPTY] * 3))
        unseen = offtour.unseen([self.VIDEO] * 3, [self.EMPTY] * 3)
        self.assertEqual(1, len(unseen))
        self.assertIn("vod", unseen[0])

    def test_a_variant_run_that_could_not_be_read_is_measured_beside_the_baseline(self):
        taken = []

        def base_again(label):
            taken.append(label)
            return self.VIDEO
        result = offtour.measure_variant(lambda label, *a: self.EMPTY, "page-danmaku", None, {}, None, [self.VIDEO] * 3,
                                         [], base_again, {"vod"})
        self.assertEqual(4, result["runs"] + len(taken))
        self.assertEqual({}, result["differences"])
        self.assertEqual(1, len(result["blind"]))
        self.assertIn("vod", result["blind"][0])

    def test_vod_preroll_leaves_the_chat_wait_available(self):
        from unittest import mock
        # 32.5.0: 13 reads during the ad, then 9 more without the archive's first chat line.
        ad = [{"id": "ad_countdown_text"}, {"id": "ad_overlay_root"}]
        waiting = [{"id": "chomments_header_title"}]
        replay = [{"id": "chomment_root_view"}]
        sleeps = []
        with mock.patch.object(offtour, "_view_server_nodes", side_effect=[ad] * 13 + [waiting] * 9 + [replay]):
            self.assertEqual((replay, True), offtour.read_screen(
                None, offtour.NEEDS["vod"], use_views=True, sleep=sleeps.append))
        self.assertEqual([1.5] * 22, sleeps)

    def test_vod_ad_never_confirms_a_replay_or_renews_either_wait(self):
        from unittest import mock
        ad = [{"id": "", "testId": "theatre-ad-overlay"}, {"id": "chomment_root_view"}]
        waiting = [{"id": "ad_container"}]  # The container alone remains after the break.
        for frames, expected, last in [
            ([waiting, ad, waiting], 2, waiting),
            ([ad, waiting] + [ad] * 40, 41, ad),
        ]:
            sleeps = []
            with mock.patch.object(offtour, "_view_server_nodes", side_effect=frames):
                self.assertEqual((last, False), offtour.read_screen(
                    None, offtour.NEEDS["vod"], wait=1.5, use_views=True, sleep=sleeps.append))
            self.assertEqual([1.5] * expected, sleeps)
        with mock.patch.object(offtour, "_view_server_nodes", return_value=ad):
            self.assertEqual((ad, True), offtour.read_screen(None, (), use_views=True, sleep=self.fail))

    def test_the_video_is_recorded_once_its_replay_came(self):
        self.assertEqual(("chomment_root_view",), offtour.NEEDS["vod"])


class MeasureVariant(unittest.TestCase):
    """The privacy page of 2026-12-02: the baseline beside the variant could not be read on the stream, whose
    leaderboard the earlier baselines (other streams) did not show."""
    OLD = {"home": screen(tls={"gql.twitch.tv"}), "stream": screen({"Player#p"}, {"gql.twitch.tv"})}
    BOARD = {"home.on": screen(tls={"gql.twitch.tv"}), "stream": screen({"Player#p", "Board#b"}, {"gql.twitch.tv"})}

    def measure(self, beside):
        taken = []

        def base_again(label):
            taken.append(label)
            return beside.pop(0)
        result = offtour.measure_variant(lambda label, *a: self.BOARD, "page-privacy", None, {}, None, [self.OLD] * 3,
                                         [], base_again, {"home", "stream"})
        return result, taken

    def test_an_unread_baseline_beside_is_taken_again_and_then_compared(self):
        unread = {"home": screen(tls={"gql.twitch.tv"}), "stream": dict(screen({"Player#p"}), read=False)}
        read = {"home": screen(tls={"gql.twitch.tv"}), "stream": screen({"Player#p", "Board#b"}, {"gql.twitch.tv"})}
        result, taken = self.measure([unread, read])
        self.assertEqual(2, len(taken))
        self.assertEqual({}, result["differences"])
        self.assertEqual([], result["blind"])

    def test_a_transient_banner_in_the_fresh_baseline_is_not_a_lost_control(self):
        banner = "com.airbnb.lottie.LottieAnimationView#"
        same = dict(self.OLD, stream=self.BOARD["stream"])
        offer = dict(same, stream=screen({"Player#p", "Board#b", banner}, {"gql.twitch.tv"}))
        unread = dict(same, stream=dict(same["stream"], read=False))

        result, taken = self.measure([offer, same])
        self.assertEqual({}, result["differences"])
        self.assertEqual([], result["blind"])
        self.assertEqual(["page-privacy", "page-privacy-2"], taken)
        result, taken = self.measure([unread, offer, same])
        self.assertEqual({}, result["differences"])
        self.assertEqual(3, len(taken))
        # Differences that persist in either direction must still fail. An unread screen cannot clear one.
        for samples, side, item in (([offer, offer], "onlyA", banner), ([self.OLD, self.OLD], "onlyB", "Board#b"),
                                    ([offer, unread, unread], "onlyA", banner)):
            result, _ = self.measure(samples)
            self.assertEqual({"stream": {"screen": {side: [item]}}}, result["differences"])
        result, _ = self.measure([offer, dict(same, stream=dict(same["stream"], captured=False))])
        self.assertTrue(any("beside" in line for line in result["blind"]))
        result, taken = self.measure([same])
        self.assertEqual(1, len(taken))
        self.assertEqual({}, result["differences"])

    def test_a_switch_the_page_did_not_show_is_blind(self):
        on = {"home.on": screen(tls={"gql.twitch.tv"}), "stream.on": dict(screen(), **{"left on": ["playback.vod_chapters"]}),
              "stream": screen({"Player#p"}, {"gql.twitch.tv"})}
        result = offtour.measure_variant(lambda label, *a: on, "page-player", None, {}, None, [self.OLD] * 3, [],
                                         None, {"home", "stream"})
        self.assertEqual({}, result["differences"])
        self.assertEqual(1, len(result["blind"]))
        self.assertIn("playback.vod_chapters", result["blind"][0])

    def test_a_baseline_beside_never_read_is_blind(self):
        unread = {"home": screen(tls={"gql.twitch.tv"}), "stream": dict(screen({"Player#p"}), read=False)}
        result, taken = self.measure([unread, unread, unread])
        self.assertEqual(1 + offtour.BESIDE_RETAKES, len(taken))
        self.assertEqual({}, result["differences"])
        self.assertEqual(1, len(result["blind"]))

    def test_a_blind_capture_in_beside_baseline_is_reported(self):
        # review-Q16 #3: now (base_again) must also be checked by blind(), else a broken capture wipes out onlyA TLS diffs.
        broken = {"home": screen(tls=set(), captured=False), "stream": screen({"Player#p", "Board#b"}, tls=set(), captured=False)}
        result, _ = self.measure([broken])
        self.assertTrue(any("beside" in line for line in result["blind"]), result["blind"])


class FirstStart(unittest.TestCase):
    def setUp(self):
        self.saved, offtour.FIRST_START = offtour.FIRST_START, 0

    def tearDown(self):
        offtour.FIRST_START = self.saved

    def test_the_settings_are_written_before_the_first_start(self):
        # Q5-4: with the defaults at the first start (crash reports stopped), the patched app's Crashlytics fetched its
        # settings at the measured start, which the original had done at its first.
        calls = []

        class Device:
            def shell(self, *args):
                calls.append(args[:2])

        class T:
            d = Device()
        self.assertTrue(offtour.first_start(T(), lambda: calls.append("settings") or True))
        self.assertEqual("settings", calls[0])
        self.assertEqual(("am", "start"), calls[1])

    def test_a_side_without_settings_starts_as_installed(self):
        calls = []

        class Device:
            def shell(self, *args):
                calls.append(args[:2])

        class T:
            d = Device()
        self.assertTrue(offtour.first_start(T(), None))
        self.assertEqual(("am", "start"), calls[0])

    def test_the_restarted_app_starts_once_on_wi_fi_before_its_journey(self):
        calls = []

        class Device:
            def shell(self, *args):
                calls.append(" ".join(map(str, args[:3])))

        class T:
            d = Device()
        self.assertTrue(offtour.start_again(T(), lambda: calls.append("settings") or True))
        self.assertEqual(["am force-stop tv.twitch.android.app", "svc wifi enable", "settings",
                          "am force-stop tv.twitch.android.app", "am start -W",
                          "am force-stop tv.twitch.android.app", "svc wifi disable"], calls)

    def test_a_service_relaunched_before_the_write_cannot_keep_the_previous_settings(self):
        class Device:
            def __init__(self):
                self.current = "enabled"
                self.process = self.current
                self.launches = []
                self.wifi = False

            def shell(self, *args):
                if args[:2] == ("am", "force-stop"):
                    self.process = None
                elif args[:2] == ("svc", "wifi"):
                    self.wifi = args[2] == "enable"
                    if self.wifi:
                        self.process = self.current  # service binds again before settings are written
                elif args[:2] == ("am", "start"):
                    self.launches.append(self.process or self.current)

        class T:
            d = Device()

        def switch_back():
            T.d.current = "disabled"
            return True

        self.assertTrue(offtour.start_again(T(), switch_back))
        self.assertEqual(["disabled"], T.d.launches)
        self.assertFalse(T.d.wifi)
        self.assertFalse(offtour.start_again(T(), lambda: False))
        self.assertEqual(["disabled"], T.d.launches)
        self.assertFalse(T.d.wifi)

    def test_settings_that_could_not_be_written_stop_the_run(self):
        class T:
            class d:  # noqa: N801
                @staticmethod
                def shell(*args):
                    raise AssertionError("started without its settings")
        self.assertFalse(offtour.first_start(T(), lambda: False))


class Anywhere(unittest.TestCase):
    """DEV-12: Google's batched log uploads (firebaselogging) leave when their batch is due, on whichever screen; in
    the watch part a host counts only when the other side's run never reached it on any screen."""
    BASE = {"home": screen(tls={"gql.twitch.tv"}), "vod": screen(tls={"gql.twitch.tv", "firebaselogging.googleapis.com"})}

    def test_only_real_batched_connections_survive_the_switching_interval(self):
        import tempfile
        from unittest import mock
        batch = {"firebaselogging.googleapis.com", "firebaselogging-pa.googleapis.com"}
        for sent in (batch, set()):
            with tempfile.TemporaryDirectory() as folder, mock.patch.object(
                    offtour.offdiff, "capture_folder", return_value=pathlib.Path(folder)):
                t = mock.Mock(player=None)
                t.d.serial = "lab"
                t.view_nodes.return_value = []
                t.show_controls.return_value = False
                t.to_live_channels.return_value = False
                rec = offtour.Recorder(t, pathlib.Path(folder), "chat")
                window = rec.folder / rec.capture
                window.write_bytes(b"x" * 24)

                def record(name, settle):
                    rec.screens[name] = screen()

                rec.record = record
                hosts = {"tls": sent | {"while-on.example"}, "dns": batch}
                with mock.patch.object(offtour.netlog, "hosts", return_value=hosts):
                    offtour.journey_watch(t, rec, lambda _: [], on=True)
                self.assertFalse(window.exists())
                self.assertEqual(sent, rec.screens["stream.on"]["tls"])
                self.assertFalse(rec.screens["stream"]["hosts"])
                base = {"stream": screen(tls=batch | {"while-on.example"})}
                expected = sorted(base["stream"]["tls"] - sent)
                self.assertEqual({"stream": {"tls": {"onlyA": expected}}},
                                 offtour.compare([base], [rec.screens], anywhere=True))
                # An extra connection after disabling the switches still fails.
                rec.screens["stream"] = screen(tls={"new.example"})
                found = offtour.compare([base], [rec.screens], anywhere=True)
                self.assertEqual(["new.example"], found["stream"]["tls"]["onlyB"])

    def test_a_batch_that_left_on_another_screen_is_no_difference(self):
        variant = {"home.on": screen(tls={"firebaselogging.googleapis.com"}), "vod": screen(tls={"gql.twitch.tv"})}
        self.assertEqual({}, offtour.compare([self.BASE] * 3, [variant] * 3, anywhere=True))
        base_integrity = {"home": screen(tls={"gql.twitch.tv"}), "channel": screen(tls={"gql.twitch.tv", "passport.twitch.tv"})}
        var_integrity = {"home.on": screen(tls={"gql.twitch.tv"}), "stream.on": screen(tls={"passport.twitch.tv"}),
                         "channel": screen(tls={"gql.twitch.tv"})}
        self.assertEqual({}, offtour.compare([base_integrity] * 3, [var_integrity] * 3, anywhere=True))

    def test_a_host_the_variant_never_reached_is_a_difference(self):
        variant = {"home.on": screen(), "vod": screen(tls={"gql.twitch.tv"})}
        self.assertEqual({"vod": {"tls": {"onlyA": ["firebaselogging.googleapis.com"]}}},
                         offtour.compare([self.BASE] * 3, [variant] * 3, anywhere=True))

    def test_the_open_part_still_compares_screen_by_screen(self):
        variant = {"home": screen(tls={"gql.twitch.tv", "firebaselogging.googleapis.com"}), "vod": screen(tls={"gql.twitch.tv"})}
        found = offtour.compare([self.BASE] * 3, [variant] * 3)
        self.assertEqual({"onlyA": ["firebaselogging.googleapis.com"]}, found["vod"]["tls"])

    def test_anywhere_excludes_uncompared_screens_for_non_batched_hosts(self):
        # review-Q16 #4: .on screens must not mask a non-batched host missing after turning switches off (onlyA),
        # and baseline's uncompared home must not mask a host the variant wrongly hits on vod (onlyB).
        base = {"home": screen(tls={"gql.twitch.tv", "home-only.twitch.tv"}),
                "vod": screen(tls={"gql.twitch.tv", "video-metric.twitch.tv"})}
        variant = {"home.on": screen(tls={"gql.twitch.tv", "video-metric.twitch.tv"}),
                   "vod": screen(tls={"gql.twitch.tv", "home-only.twitch.tv"})}
        found = offtour.compare([base] * 3, [variant] * 3, anywhere=True)
        self.assertEqual({"vod": {"tls": {"onlyA": ["video-metric.twitch.tv"], "onlyB": ["home-only.twitch.tv"]}}},
                         found)


class Journey(unittest.TestCase):
    class Rec:
        def __init__(self):
            self.names = []

        def record(self, name, settle=4):
            self.names.append(name)

        def restart(self):
            pass

    class Tour:
        def fresh(self):
            pass

        def open_stream(self):
            return False

    def test_home_with_the_switches_on_is_recorded_as_on(self):
        rec = self.Rec()
        offtour.journey_watch(self.Tour(), rec, lambda t: None, on=True)
        self.assertEqual(["home.on"], rec.names)

    def test_home_of_the_baseline_is_compared(self):
        rec = self.Rec()
        offtour.journey_watch(self.Tour(), rec, lambda t: None)
        self.assertEqual(["home"], rec.names)


class TourFor(unittest.TestCase):
    """2026-12-03 06:40: Browse's live channels played previews that never stop moving, uiautomator read nothing there,
    and every run ended at Home (no stream). Moving around reads the views when uiautomator can't, as the tour does;
    what is recorded is still read by uiautomator alone (Recorder)."""

    def test_moving_around_falls_back_to_the_views(self):
        class Device:
            def __init__(self, serial, package):
                pass

            def shell(self, *args):
                return "Physical density: 420"

        class Tour:
            def __init__(self, d, out, args):
                self.d = d
                self.views_available = True
        original = offtour.tour.Device, offtour.tour.Tour
        offtour.tour.Device, offtour.tour.Tour = Device, Tour
        try:
            self.assertTrue(offtour.tour_for("emulator-5580", None).views_available)
        finally:
            offtour.tour.Device, offtour.tour.Tour = original


class FirstClip(unittest.TestCase):
    """Q16-5: no run reached a clip. 32.2.0's clips tab is drawn by Compose: its cards have no ids, only the clip's
    title and views under the thumbnail (2026-12-03, a channel's clips tab read by the view server)."""
    NODES = [{"id": "", "text": "ALL TIME", "desc": "", "bounds": (42, 1166, 819, 1210)},
             {"id": "", "text": "FILTER BY", "desc": "", "bounds": (819, 1145, 959, 1231)},
             {"id": "", "text": "A clip's title", "desc": "", "bounds": (21, 1748, 337, 1792)},
             {"id": "", "text": "733K", "desc": "", "bounds": (70, 1803, 146, 1841)}]

    class Device:
        def __init__(self):
            self.taps = []

        def tap(self, node, why=""):
            self.taps.append(node["bounds"])

    class Tour:
        def __init__(self, nodes, device):
            self.nodes, self.d = nodes, device

        def ui(self):
            return self.nodes

        def tap(self, ids=(), texts=(), why="", below=0, wait=2.5):
            return None

    def test_the_first_cards_thumbnail_is_tapped_where_cards_have_no_ids(self):
        d = self.Device()
        self.assertTrue(offtour.open_first_clip(self.Tour(self.NODES, d), sleep=lambda s: None))
        left, top, right, bottom = d.taps[0]
        self.assertTrue(21 <= (left + right) // 2 <= 337)
        self.assertTrue(1231 < (top + bottom) // 2 < 1748)

    def test_no_clips_tab_no_tap(self):
        d = self.Device()
        self.assertFalse(offtour.open_first_clip(self.Tour(self.NODES[2:], d), sleep=lambda s: None))
        self.assertEqual([], d.taps)


class Complete(unittest.TestCase):
    def test_a_run_that_stopped_short_is_taken_again_up_to_the_limit(self):
        taken = []

        def take(attempt):
            taken.append(attempt)
            return {"home": {}} if attempt < 1 else {"home": {}, "stream": {}}
        self.assertEqual({"home": {}, "stream": {}}, offtour.complete(take, {"home", "stream"}))
        self.assertEqual([0, 1], taken)

    def test_the_most_complete_run_is_kept_when_none_reaches_everything(self):
        runs = [{"home": {}, "stream": {}}, {"home": {}}, {"home": {}}]
        self.assertEqual(runs[0], offtour.complete(lambda attempt: runs[attempt], {"home", "stream", "vod"}))

    def test_a_screen_reached_with_the_switches_on_counts_as_reached(self):
        self.assertEqual(set(), offtour.missing({"home.on": {}, "stream": {}}, {"home", "stream"}))


class Blind(unittest.TestCase):
    def test_the_landing_screen_is_not_the_signed_out_start_screen(self):
        from unittest.mock import Mock

        def opening(*frames):
            d = Mock()
            d.nodes.side_effect = [("", [{"id": name} for name in ids]) for ids in frames]
            slept = []
            nodes, read = offtour.read_screen(d, offtour.NEEDS.get("start", ()), wait=6, sleep=slept.append)
            return read, nodes, slept

        landing = ("content", "root")
        ready = ("login_button", "sign_up_button")
        self.assertEqual([], opening(ready)[2])
        for button in ready:
            read, nodes, slept = opening(landing, landing, (button,))
            self.assertTrue(read)
            self.assertEqual([{"id": button}], nodes)
            self.assertEqual([3, 3], slept)
        read, _, slept = opening(landing, landing, landing)
        self.assertFalse(read)
        self.assertEqual([3, 3], slept)
        loaded = {"start": screen(tls={"gql.twitch.tv"})}
        stalled = {"start": dict(loaded["start"], read=False)}
        self.assertEqual([], offtour.blind({"original": [loaded]}))
        for side in ("original", "patched"):
            issues = offtour.blind({side: [loaded, stalled, loaded]})
            self.assertEqual(1, len(issues))
            self.assertIn(side + " run 1", issues[0])
            self.assertIn("start", issues[0])

    def test_a_run_without_a_capture_or_twitchs_traffic_is_blind(self):
        good = {"start": screen(tls={"gql.twitch.tv"})}
        none = {"start": screen(captured=False)}
        empty = {"start": screen(tls=set())}
        self.assertEqual([], offtour.blind({"original": [good], "patched": [good]}))
        self.assertEqual(2, len(offtour.blind({"original": [none], "patched": [empty]})))

    def test_an_empty_run_or_uncaptured_later_screen_is_blind(self):
        no_later = {"start": screen(tls={"gql.twitch.tv"}), "stream": screen(captured=False)}
        self.assertEqual(1, len(offtour.blind({"variant": [{}]})))
        self.assertEqual(1, len(offtour.blind({"variant": [no_later]})))


class SwitchRows(unittest.TestCase):
    @staticmethod
    def node(text="", bounds=(0, 0, 10, 10), checkable=False, checked=False):
        return {"text": text, "desc": "", "id": "", "class": "android.view.View", "bounds": bounds,
                "checkable": checkable, "checked": checked}

    def test_a_row_is_known_by_the_title_drawn_inside_it(self):
        nodes = [self.node(bounds=(0, 1359, 1080, 1694), checkable=True, checked=True),
                 self.node("Chat text and rows", (47, 1391, 904, 1452)),
                 self.node(bounds=(0, 1694, 1080, 2028), checkable=True),
                 self.node("Emote, badge and GIF size", (47, 1726, 904, 1787))]
        titles = {"Chat text and rows": "chat.look", "Emote, badge and GIF size": "chat.image_size"}
        found = offtour.switch_rows(nodes, titles)
        self.assertEqual([("chat.look", True), ("chat.image_size", False)], [(k, n["checked"]) for k, n in found])


class PageSwitcher(unittest.TestCase):
    """A page with more switches than the old 40 readings held: the player page turned 25 of its 30 off and left the
    last five on (2026-12-03), so the variant was compared with them still on."""
    def test_open_sections_in_order_and_toggle_compact_titles(self):
        from unittest import mock
        titles, _ = offtour.tour.titles()
        self.assertEqual("interface.custom_fonts", titles["Fonts and emoji"])
        self.assertEqual("chat.look", titles["チャットの文字と間隔"])
        keys = ["playback.default_quality", "playback.background_audio"]
        headings = ["Quality and delay, 1 item, expand", "再生, 2項目、開く"]
        rows = ["Starting quality", "バックグラウンド再生"]
        visited = []

        class Device:
            package = "tv.twitch.android.app"
            active = None

            def nodes(self, tries=1):
                nodes = [SwitchRows.node(bounds=(0, 0, 1080, 2400))]
                for i, label in enumerate(headings):
                    if self.active == i:
                        nodes.append(SwitchRows.node(rows[i], checkable=True, checked=True))
                    else:
                        nodes.append(dict(SwitchRows.node(), desc=label))
                return None, nodes

            def tap(self, node, why):
                if node["desc"]:
                    self.active = headings.index(node["desc"])
                visited.append(node["desc"] or node["text"])

        t = mock.Mock()
        t.d = Device()
        t.d.start = t.d.key = mock.Mock()
        with mock.patch.object(offtour.time, "sleep"):
            self.assertEqual([], offtour.page_switcher(3, keys, titles)(t))
        self.assertEqual([headings[0], rows[0], headings[1], rows[1]], visited)
        top = dict(SwitchRows.node(), desc="All settings, expand")
        self.assertIsNone(offtour.tour.next_panel([top], set()))
        self.assertIs(top, offtour.tour.next_panel([top], set(), directory=True))

    def test_every_switch_on_a_long_page_is_turned_off(self):
        from unittest import mock
        keys = [f"page.switch_{i}" for i in range(36)]
        titles = {f"Switch {i}": key for i, key in enumerate(keys)}
        checked = dict.fromkeys(keys, True)
        state = {"page": 0}

        def page():
            nodes = [SwitchRows.node(bounds=(0, 0, 1080, 2400))]  # the screen's root, as uiautomator reads it
            for row, i in enumerate(range(state["page"] * 3, min(state["page"] * 3 + 3, len(keys)))):
                top = 400 + row * 500
                nodes.append(SwitchRows.node(bounds=(0, top, 1080, top + 300), checkable=True, checked=checked[keys[i]]))
                nodes.append(SwitchRows.node(f"Switch {i}", (47, top + 30, 904, top + 90)))
            return nodes

        class Device:
            package = "tv.twitch.android.app"

            def start(self, *args):
                pass

            def shell(self, *args):
                y = PageSwitcherLandscape.drag(args)
                if y and y[1] < y[0]:
                    state["page"] = min(state["page"] + 1, 11)

            def tap(self, node, why=""):
                key = why.split(" ")[1]
                checked[key] = False

            def key(self, name):
                pass

            def nodes(self, tries=1):
                return None, page()

        class T:
            d = Device()

            @staticmethod
            def ui():
                # The view server's reading, where uiautomator can't: no row is checkable there (Q16-10, 2026-12-03:
                # the player page turned 2 of its 30 off, read that way while a tap redrew the page).
                return [dict(n, checkable=False, checked=False) for n in page()]
        with mock.patch.object(offtour.time, "sleep"):
            left = offtour.page_switcher(3, keys, titles)(T())
        self.assertEqual([], [k for k, on in checked.items() if on])
        self.assertEqual([], left)


class PageSwitcherLandscape(unittest.TestCase):
    """2026-12-03 08:40: the player page's variant turns "landscape" on, the stream turns to landscape, and its
    settings page opened over it too (2400 wide, 1080 high). A swipe from y 1700 is off that screen: no row came
    after the first two, and 28 of its 30 switches stayed on."""

    @staticmethod
    def drag(args):
        """(first y, last y) of a drag sent as motion events in one shell command, or None."""
        command = " ".join(map(str, args))
        ys = [int(part.split()[-1]) for part in command.split(";") if "motionevent" in part]
        return (ys[0], ys[-1]) if ys else None

    def test_a_drag_stops_before_it_lets_go(self):
        """2026-12-03 09:50: on a busy emulator, input swipe's last moves came at once and flung the chat page past
        a row (Show the time of every message): a drag in small moves that rests before it lets go does not fling."""
        sent = []

        class Device:
            def shell(self, *args):
                sent.append(" ".join(map(str, args)))

        class T:
            d = Device()
        offtour.drag(T(), 540, 1680, 1080)
        parts = [p.strip() for p in sent[0].split(";")]
        self.assertTrue(parts[0].startswith("input motionevent DOWN 540 1680"))
        self.assertTrue(parts[-1].startswith("input motionevent UP 540 1080"))
        self.assertTrue(parts[-2].startswith("sleep"))
        self.assertEqual("input motionevent MOVE 540 1080", parts[-3])
        # Moves of 40 at most: two moves of 300 flung the page 1400 or more (build/q16/drag_probe.py).
        ys = [int(p.split()[-1]) for p in parts if "motionevent" in p and "sleep" not in p]
        self.assertTrue(all(0 <= a - b <= 40 for a, b in zip(ys, ys[1:])))

    def test_a_landscape_page_is_scrolled_within_the_screen(self):
        from unittest import mock
        keys = [f"page.switch_{i}" for i in range(12)]
        titles = {f"Switch {i}": key for i, key in enumerate(keys)}
        checked = dict.fromkeys(keys, True)
        state = {"page": 0}

        def page():
            nodes = [SwitchRows.node(bounds=(0, 0, 2400, 1080))]
            for row, i in enumerate(range(state["page"] * 2, min(state["page"] * 2 + 2, len(keys)))):
                top = 300 + row * 300
                nodes.append(SwitchRows.node(bounds=(0, top, 2400, top + 250), checkable=True, checked=checked[keys[i]]))
                nodes.append(SwitchRows.node(f"Switch {i}", (47, top + 30, 1900, top + 90)))
            return nodes

        class Device:
            package = "tv.twitch.android.app"

            def start(self, *args):
                pass

            def shell(self, *args):
                y = PageSwitcherLandscape.drag(args)
                if y and 0 < y[0] < 1080 and y[1] < y[0]:
                    state["page"] = min(state["page"] + 1, 5)

            def tap(self, node, why=""):
                checked[why.split(" ")[1]] = False

            def key(self, name):
                pass

            def nodes(self, tries=1):
                return None, page()

        class T:
            d = Device()
        with mock.patch.object(offtour.time, "sleep"):
            left = offtour.page_switcher(3, keys, titles)(T())
        self.assertEqual([], [k for k, on in checked.items() if on])
        self.assertEqual([], left)


class Known(unittest.TestCase):
    KNOWN = [{"finding": "Q5-4", "pattern": "open start tls onlyB firebase-settings.crashlytics.com", "sometimes": False}]

    def test_a_known_difference_passes_an_unknown_one_fails(self):
        found = ["open start tls onlyB firebase-settings.crashlytics.com", "open start tls onlyB raw.githubusercontent.com"]
        new, stale = offtour.judge(found, self.KNOWN, ["open"])
        self.assertEqual(["open start tls onlyB raw.githubusercontent.com"], new)
        self.assertEqual([], stale)

    def test_a_known_difference_no_longer_seen_fails_only_where_its_part_ran(self):
        self.assertEqual(1, len(offtour.judge([], self.KNOWN, ["open"])[1]))
        self.assertEqual([], offtour.judge([], self.KNOWN, ["watch"])[1])

    def test_the_known_file_reads(self):
        lines = offtour.tour.check.read_known(offtour.KNOWN.read_text(encoding="utf-8"))
        self.assertTrue(all(line["pattern"].split(" ")[0] in ("open", "watch") for line in lines))


class Walk(unittest.TestCase):
    def test_every_item_is_counted_once(self):
        differences = {"start": {"tls": {"onlyA": ["a", "b"], "onlyB": ["c"]}}, "clip": {"reached": {"onlyA": True}}}
        self.assertEqual(4, len(list(offtour.walk(differences))))


class ViewServerNodes(unittest.TestCase):
    def test_view_server_nodes_strips_dynamic_react_native_hex_ids_only(self):
        from unittest import mock
        dump = (
            "com.twitchrn.player.TwitchIVSPlayerView@1 mID=5,0x11A getVisibility()=7,VISIBLE layout:getWidth()=3,100 layout:getHeight()=3,100\n"
            " android.widget.FrameLayout@2 mID=18,id/violatv_danmaku getVisibility()=7,VISIBLE layout:getWidth()=2,50 layout:getHeight()=2,50\n"
            "DONE.\n"
        )
        d = mock.Mock(package="tv.twitch.android.app")
        d.view_server.return_value = True
        d.focus.return_value = ("h1", "tv.twitch.android.app/Main")
        d.view_command.return_value = dump
        nodes = offtour._view_server_nodes(d)
        ids = {n["class"]: n["id"] for n in nodes}
        self.assertEqual("", ids["com.twitchrn.player.TwitchIVSPlayerView"])
        self.assertEqual("violatv_danmaku", ids["android.widget.FrameLayout"])

    def test_normalize_host_normalizes_twitch_cdn_shards_only(self):
        self.assertEqual("*.playlist.ttvnw.net", offtour.normalize_host("apn11.playlist.ttvnw.net"))
        self.assertEqual("*.playlist.ttvnw.net", offtour.normalize_host("euc11.playlist.ttvnw.net"))
        self.assertEqual("*.cloudfront.net", offtour.normalize_host("ddacn6pr5v0tl.cloudfront.net"))
        self.assertEqual("raw.githubusercontent.com", offtour.normalize_host("raw.githubusercontent.com"))
        self.assertEqual("api.betterttv.net", offtour.normalize_host("api.betterttv.net"))
        self.assertEqual("trowel.twitch.tv", offtour.normalize_host("trowel.twitch.tv"))

    def test_netlog_ignores_truncated_tls_sni_instead_of_returning_fragment(self):
        import struct
        import netlog
        # Build a minimal TLS ClientHello whose SNI says length=18 ("passport.twitch.tv") but packet cuts off after "pa".
        sni_body = b"\x00\x15\x00" + struct.pack(">H", 18) + b"pa"
        ext = struct.pack(">HH", 0, len(sni_body)) + sni_body
        body = (b"\x03\x03" + b"\x00" * 32  # version + random
                + b"\x00"  # session_id len
                + b"\x00\x02\x13\x01"  # cipher suites
                + b"\x01\x00"  # compression
                + struct.pack(">H", len(ext)) + ext)
        rec = b"\x16\x03\x01" + struct.pack(">H", len(body) + 4) + b"\x01" + len(body).to_bytes(3, "big") + body
        self.assertIsNone(netlog.tls_server_name(rec))


class RestartHistories(unittest.TestCase):
    """A first visit can reach hosts that reopening the same recording does not."""
    def run_watch(self, only_a=(), only_b=(), missed=None, workers=1, both=False, short=False):
        import argparse
        import threading
        from unittest import mock

        keys = [offtour.SIGNED_OUT, "playback.speed", "privacy.reports"]
        traces = []
        current_trial = threading.local()
        check_read = self.assertTrue

        class Worker:
            def __init__(self, number):
                self.serial = f"emulator-{5578 + 2 * number}"
                self.out = pathlib.Path(self.serial)
                self.clear_or_install_patched = lambda: True

            def run(self, label, install, settings, journey, use_views=False):
                check_read(use_views, label)
                t = argparse.Namespace(d=self, out=self.out, variant=settings.get("privacy.reports", False),
                                       replay=False, label=label, seen=False)
                current = argparse.Namespace(screens={}, restart=lambda: None)
                journey(t, current)
                if short and label == "base-restart-0":
                    del current.screens["vod"]
                traces.append((label, t.replay, t.seen, settings, set(current.screens)))
                return current.screens

        def watch(t, rec, switch_off=None, on=False):
            if isinstance(rec, offtour.FirstVisit):
                if missed is not None and t.variant == missed:
                    return
                rec.video = t.seen = True
                return
            # Even a page that has not changed is still checked as a first visit.
            hosts = set(only_b if t.variant else only_a) if t.replay else {"first.example"}
            rec.screens["home.on" if on else "home"] = screen(tls={"gql.twitch.tv"})
            rec.screens["vod"] = screen({"Video#v"}, hosts)

        def write_settings(serial, names, values, out):
            t = current_trial.t
            self.assertEqual((t.d.serial, keys, [True, False, t.variant], t.out), (serial, names, values, out))
            t.replay = True
            return True

        def restart(t, write):
            self.assertTrue(t.seen)
            current_trial.t = t
            return write()

        inputs = argparse.Namespace(runs=3, pages="player,restart" if both else "restart",
                                    watch_keep_on="privacy.reports")
        with mock.patch.object(offtour.tour, "titles", return_value=({}, set())), \
                mock.patch.object(offtour, "group_of", return_value="player"), \
                mock.patch.object(offtour, "needs_restart", return_value={"privacy.reports"}), \
                mock.patch.object(offtour, "journey_watch", side_effect=watch), \
                mock.patch.object(offtour.pairwise, "write_settings", side_effect=write_settings), \
                mock.patch.object(offtour, "start_again", side_effect=restart):
            results = offtour._run_watch(inputs, [Worker(i) for i in range(workers)], keys)
        return results, traces

    def test_reopening_is_compared_to_reopening_even_with_page_checks(self):
        for combined in (False, True):
            report, seen = self.run_watch(both=combined)
            restart = report["variants"]["restart"]
            self.assertEqual([], report["blind"] + restart["blind"])
            self.assertEqual({}, restart["differences"])
            controls = [e for e in seen if e[3] == {offtour.SIGNED_OUT: True}]
            self.assertEqual(3, sum(e[1] and e[2] for e in controls))
            self.assertEqual(3 if combined else 0, sum(not e[1] for e in controls))
            self.assertEqual(len(seen), len({e[0] for e in seen}))
            if combined:
                self.assertEqual({}, report["variants"]["player"]["differences"])

    def test_a_deep_link_alone_does_not_confirm_a_prior_video(self):
        from unittest import mock
        before = offtour.FirstVisit("phone")
        with mock.patch.object(offtour, "read_screen", side_effect=[([], False), ([{"id": "chomment_root_view"}], True)]) as read:
            before.record("home", 0)
            before.restart()
            read.assert_not_called()
            before.record("vod", 0)
            self.assertFalse(before.video)
            read.assert_called_once_with("phone", offtour.NEEDS["vod"], use_views=True)
            before.record("vod", 0)
            self.assertTrue(before.video)

    def test_missing_prior_visit_cannot_clear_a_restart(self):
        for variant in (False, True):
            report, _ = self.run_watch(missed=variant)
            self.assertTrue(report["blind"] or report["variants"]["restart"]["blind"])

    def test_retake_keeps_the_same_history_and_reader(self):
        report, seen = self.run_watch(short=True)
        self.assertEqual([], report["blind"] + report["variants"]["restart"]["blind"])
        self.assertEqual({}, report["variants"]["restart"]["differences"])
        retry, = (row for row in seen if row[0] == "base-restart-0-again-1")
        self.assertTrue(retry[1] and retry[2])
        self.assertIn("vod", retry[4])

    def test_replay_still_catches_host_changes_both_ways(self):
        for workers in (1, 2):
            report, seen = self.run_watch(["lost.example"], ["extra.example"], workers=workers)
            result = report["variants"]["restart"]
            self.assertEqual([], report["blind"] + result["blind"])
            self.assertEqual({"vod": {"tls": {"onlyA": ["lost.example"], "onlyB": ["extra.example"]}}},
                             result["differences"])
            self.assertEqual(3, result["runs"])
            self.assertTrue(all(e[1] and e[2] for e in seen))
            self.assertEqual(4, sum(e[3] == {offtour.SIGNED_OUT: True} for e in seen))


class ParallelWatchAndPageAliases(unittest.TestCase):
    def test_resolve_pages_maps_registry_group_aliases_and_flags_unknown_names(self):
        self.assertEqual((["player"], False, []), offtour.resolve_pages("playback"))
        self.assertEqual((["home"], True, []), offtour.resolve_pages("interface,restart"))
        self.assertEqual((list(offtour.tour.GROUPS), True, []), offtour.resolve_pages(None))
        self.assertEqual(([], False, ["not_a_page"]), offtour.resolve_pages("not_a_page"))

    def test_unknown_pages_exits_2_instead_of_running_zero_variants(self):
        import tempfile
        with tempfile.TemporaryDirectory() as out:
            code = offtour.main(["offtour.py", "emulator-5578", "t.apkm", "p.apk", out, "--part", "watch", "--pages", "bogus"])
        self.assertEqual(2, code)

    def test_run_watch_overlaps_baseline_and_first_variant_runs_across_workers(self):
        import argparse
        from unittest import mock
        good = {"home": screen(tls={"gql.twitch.tv"}), "stream": screen({"Player#p"}, {"gql.twitch.tv"})}
        good_var = {"home.on": screen(tls={"gql.twitch.tv"}), "stream": screen({"Player#p"}, {"gql.twitch.tv"})}
        ran_by_worker = {0: [], 1: []}

        class FakeWorker:
            def __init__(self, idx):
                self.idx = idx
                self.serial = f"emulator-{5578 + 2 * idx}"
                self.out = pathlib.Path(".")
                self.clear_or_install_patched = lambda: True

            def run(self, label, install, settings, journey, use_views=False):
                ran_by_worker[self.idx].append(label)
                return good if label.startswith("base-") else good_var

        a = argparse.Namespace(runs=3, pages="playback", watch_keep_on="")
        with mock.patch.object(offtour.tour, "titles", return_value=({"Sw": "playback.speed"}, set())), \
                mock.patch.object(offtour, "needs_restart", return_value=set()), \
                mock.patch.object(offtour, "group_of", side_effect=lambda k: "player" if k.startswith("playback.") else "other"):
            rep = offtour._run_watch(a, [FakeWorker(0), FakeWorker(1)], ["playback.speed", offtour.SIGNED_OUT])
        self.assertEqual(["player"], list(rep["variants"]))
        self.assertEqual({}, rep["variants"]["player"]["differences"])
        self.assertEqual([], rep["blind"])
        self.assertEqual([], rep["variants"]["player"]["blind"])
        # Exactly 3 baselines + 1 initial variant run = 4 total journeys across the two workers, no duplicate take(0).
        all_labels = sorted(ran_by_worker[0] + ran_by_worker[1])
        self.assertEqual(["base-0", "base-1", "base-2", "page-player-0"], all_labels)

    def test_wait_out_stream_ad_waits_for_preroll_to_end_and_restarts_capture_only_when_ad_seen(self):
        restarts, sleeps = [], []

        class FakeRec:
            def restart(self):
                restarts.append(1)

        class FakeTour:
            views_available = True

            def __init__(self, frames):
                self.frames = list(frames)

            def view_nodes(self):
                return self.frames.pop(0) if self.frames else []

        no_ad = FakeTour([[{"id": "player_wrapper"}, {"testId": "theatre-video-zoom"}]])
        self.assertFalse(offtour._wait_out_stream_ad(no_ad, FakeRec(), sleep=sleeps.append))
        self.assertEqual([], restarts)
        self.assertEqual([], sleeps)

        with_ad = FakeTour([
            [{"id": "ad_countdown_text"}],
            [{"id": "ad_progress_bar"}],
            [{"id": "player_wrapper"}],
        ])
        self.assertTrue(offtour._wait_out_stream_ad(with_ad, FakeRec(), sleep=sleeps.append))
        self.assertEqual([1], restarts)
        self.assertEqual([2, 2], sleeps)

        react = FakeTour([[{"id": "0x1FE", "testId": "theatre-ad-overlay"}], [{"testId": "theatre-video-zoom"}]])
        self.assertTrue(offtour._wait_out_stream_ad(react, FakeRec(), sleep=sleeps.append))
        self.assertEqual([1, 1], restarts)
        self.assertEqual([2, 2, 2], sleeps)

    def test_switches_that_redraw_includes_features_with_subcontrols_and_presets(self):
        redraw = offtour.switches_that_redraw()
        self.assertIn("playback.live_captions", redraw)
        self.assertIn("playback.hide_buttons", redraw)
        self.assertIn("playback.default_quality", redraw)
        self.assertNotIn("playback.clip_download", redraw)


class AdConditionAndCooldown(unittest.TestCase):
    def test_read_ad_completion_ms_reads_twitch_app_prefs_xml(self):
        from unittest import mock
        d = mock.Mock(package="tv.twitch.android.app")
        d.shell.return_value = '<map><long name="lastAdCompletionTime" value="1700000250000" /></map>'
        self.assertEqual(1700000250000, offtour._read_ad_completion_ms(d))
        d.shell.assert_called_once_with("cat", "/data/data/tv.twitch.android.app/shared_prefs/twitch_app_prefs.xml")
        d.shell.side_effect = RuntimeError("adb down")
        self.assertEqual(0, offtour._read_ad_completion_ms(d))
        no_pkg = mock.Mock(package="")
        no_pkg.shell.return_value = '<long name="lastAdCompletionTime" value="999" />'
        self.assertEqual(0, offtour._read_ad_completion_ms(no_pkg))
        self.assertEqual(0, offtour._read_ad_completion_ms("plain-string"))

    def test_wait_out_preroll_cooldown_waits_for_pref_or_monotonic_and_restarts_capture(self):
        from unittest import mock
        d = mock.Mock(package="tv.twitch.android.app")
        d.shell.return_value = '<map><long name="lastAdCompletionTime" value="1000000" /></map>'
        sleeps, restarts = [], []
        rec = mock.Mock(last_ad_pref_ms=0, last_ad_monotonic=None)
        rec.restart.side_effect = lambda: restarts.append(1)
        # wall=1100.0 -> 100 s elapsed since 1000.0 -> 200 s left + 5 s pad.
        waited = offtour._wait_out_preroll_cooldown(d, rec, sleep=sleeps.append, now=lambda: 500.0, wall=lambda: 1100.0)
        self.assertTrue(waited)
        self.assertEqual([205.0], sleeps)
        self.assertEqual([1], restarts)
        self.assertEqual(1000000, rec.last_ad_pref_ms)

        # Past 300 s on pref, but live ad seen 60 s ago via monotonic -> 240 s + 5 s pad.
        sleeps.clear()
        restarts.clear()
        rec.last_ad_monotonic = 440.0
        waited = offtour._wait_out_preroll_cooldown(d, rec, sleep=sleeps.append, now=lambda: 500.0, wall=lambda: 1500.0)
        self.assertTrue(waited)
        self.assertEqual([245.0], sleeps)
        self.assertEqual([1], restarts)

        # Past 300 s on both -> no sleep, still restarts capture so waited and non-waited VOD windows match.
        sleeps.clear()
        restarts.clear()
        waited = offtour._wait_out_preroll_cooldown(d, rec, sleep=sleeps.append, now=lambda: 800.0, wall=lambda: 1500.0)
        self.assertFalse(waited)
        self.assertEqual([], sleeps)
        self.assertEqual([1], restarts)

        # Device clock slightly ahead of host wall clock (pref_ms > wall) still waits the full 300 s + 5 s pad.
        sleeps.clear()
        restarts.clear()
        rec.last_ad_monotonic = None
        d.shell.return_value = '<map><long name="lastAdCompletionTime" value="1000500" /></map>'
        self.assertTrue(offtour._wait_out_preroll_cooldown(d, rec, sleep=sleeps.append, now=lambda: 800.0, wall=lambda: 1000.0))
        self.assertEqual([305.0], sleeps)
        self.assertEqual([1], restarts)

        # Zero elapsed monotonic still waits full cooldown; zero pref_ms with small wall clock does not wait.
        sleeps.clear()
        restarts.clear()
        d.shell.return_value = "<map />"
        rec.last_ad_monotonic = 500.0
        self.assertTrue(offtour._wait_out_preroll_cooldown(d, rec, sleep=sleeps.append, now=lambda: 500.0, wall=lambda: 100.0))
        self.assertEqual([305.0], sleeps)
        sleeps.clear()
        restarts.clear()
        rec.last_ad_monotonic = None
        self.assertFalse(offtour._wait_out_preroll_cooldown(d, rec, sleep=sleeps.append, now=lambda: 500.0, wall=lambda: 100.0))
        self.assertEqual([], sleeps)
        self.assertEqual([1], restarts)

    def test_wait_out_stream_ad_notes_live_ad_on_recorder(self):
        noted, restarts, sleeps = [], [], []

        class FakeRec:
            def note_live_ad(self):
                noted.append(1)

            def restart(self):
                restarts.append(1)

        class FakeTour:
            views_available = True

            def __init__(self, frames):
                self.frames = list(frames)

            def view_nodes(self):
                return self.frames.pop(0) if self.frames else []

        t = FakeTour([[{"id": "ad_countdown_text"}], [{"id": "player_wrapper"}]])
        self.assertTrue(offtour._wait_out_stream_ad(t, FakeRec(), sleep=sleeps.append))
        self.assertEqual([1], noted)
        self.assertEqual([1], restarts)

    def test_blocked_ad_request_hosts_are_still_caught_on_matching_real_shape_runs(self):
        ad_hosts = {"gql.twitch.tv", "edge.ads.twitch.tv", "s.amazon-adsystem.com", "usher.ttvnw.net"}
        base = [{"home": screen(tls={"gql.twitch.tv"}), "vod": screen({"Video#v"}, ad_hosts)}]
        clean = [{"home": screen(tls={"gql.twitch.tv"}), "vod": screen({"Video#v"}, ad_hosts)}]
        blocked = [{"home": screen(tls={"gql.twitch.tv"}), "vod": screen({"Video#v"}, ad_hosts - {"edge.ads.twitch.tv", "s.amazon-adsystem.com"})}]
        self.assertEqual({}, offtour.compare(base, clean, anywhere=True))
        self.assertEqual(
            {"vod": {"tls": {"onlyA": ["edge.ads.twitch.tv", "s.amazon-adsystem.com"]}}},
            offtour.compare(base, blocked, anywhere=True),
        )

    def test_restart_variant_runs_unblocked_after_restart_prior_visit_and_records_ads(self):
        import argparse
        from unittest import mock

        keys = [offtour.SIGNED_OUT, "ads.ad_server"]
        phases = []

        class FakeWorker:
            serial = "emulator-5578"
            out = pathlib.Path("emulator-5578")
            clear_or_install_patched = lambda self: True

            def run(self, label, install, settings, journey, use_views=False):
                t = argparse.Namespace(d=self, out=self.out, variant=settings.get("ads.ad_server", False))
                rec = argparse.Namespace(label=label, screens=offtour.RunResult(), restart=lambda: None,
                                         close=lambda: None, inherit_ad_state=lambda other: None)
                journey(t, rec)
                return rec.screens

        def fake_watch(t, rec, switch_off=None, on=False):
            if isinstance(rec, offtour.FirstVisit):
                rec.video = True
                rec.captured = True
                rec.vod_ad = not t.variant or len(phases) > 0
                rec.tls = {"gql.twitch.tv", "edge.ads.twitch.tv"}
                phases.append((rec.label, t.variant))
                return
            rec.screens["home"] = dict(screen(tls={"gql.twitch.tv"}), ad=False)
            rec.screens["vod"] = dict(screen({"Video#v"}, {"gql.twitch.tv", "edge.ads.twitch.tv"}), ad=True)

        a = argparse.Namespace(runs=1, pages="restart", watch_keep_on="")
        with mock.patch.object(offtour.tour, "titles", return_value=({}, set())), \
                mock.patch.object(offtour.pairwise, "write_settings", return_value=True), \
                mock.patch.object(offtour, "start_again", side_effect=lambda t, w: w()), \
                mock.patch.object(offtour, "journey_watch", side_effect=fake_watch):
            rep = offtour._run_watch(a, [FakeWorker()], keys)

        self.assertEqual([], rep["blind"] + rep["variants"]["restart"]["blind"])
        self.assertEqual({}, rep["variants"]["restart"]["differences"])
        base_ads = rep["baselines"]["restart"]["ads"][0]
        var_ads = rep["variants"]["restart"]["ads"][0]
        self.assertTrue(base_ads["vod"])
        self.assertEqual(["guest"], [p["phase"] for p in base_ads["prior"]])
        self.assertEqual(["on", "after_restart"], [p["phase"] for p in var_ads["prior"]])
        self.assertEqual(["edge.ads.twitch.tv", "gql.twitch.tv"], var_ads["prior"][1]["tls"])

    def test_restart_canary_catches_blocked_ad_traffic_after_warming(self):
        import argparse
        from unittest import mock

        keys = [offtour.SIGNED_OUT, "ads.ad_server"]
        kept_state = {}

        class FakeWorker:
            serial = "emulator-5578"
            out = pathlib.Path("emulator-5578")
            clear_or_install_patched = lambda self: True

            def run(self, label, install, settings, journey, use_views=False):
                t = argparse.Namespace(d=self, out=self.out, label=label, ad_blocked=settings.get("ads.ad_server", False))
                rec = argparse.Namespace(label=label, screens=offtour.RunResult(), restart=lambda: None,
                                         close=lambda: None, inherit_ad_state=lambda other: None)
                journey(t, rec)
                return rec.screens

        def fake_write(serial, names, values, out):
            kept_state["ad_blocked"] = values[names.index("ads.ad_server")]
            return True

        def fake_start_again(t, write):
            ok = write()
            t.ad_blocked = kept_state["ad_blocked"]
            return ok

        def fake_watch(t, rec, switch_off=None, on=False):
            if isinstance(rec, offtour.FirstVisit):
                rec.video = True
                return
            hosts = {"gql.twitch.tv"} if t.ad_blocked else {"gql.twitch.tv", "edge.ads.twitch.tv"}
            rec.screens["home"] = dict(screen(tls={"gql.twitch.tv"}), ad=False)
            rec.screens["vod"] = dict(screen({"Video#v"}, hosts), ad=not t.ad_blocked)

        a = argparse.Namespace(runs=1, pages="restart", watch_keep_on="ads.ad_server")
        with mock.patch.object(offtour.tour, "titles", return_value=({}, set())), \
                mock.patch.object(offtour.pairwise, "write_settings", side_effect=fake_write), \
                mock.patch.object(offtour, "start_again", side_effect=fake_start_again), \
                mock.patch.object(offtour, "journey_watch", side_effect=fake_watch):
            rep = offtour._run_watch(a, [FakeWorker()], keys)

        self.assertEqual([], rep["blind"] + rep["variants"]["restart"]["blind"])
        self.assertEqual(
            {"vod": {"tls": {"onlyA": ["edge.ads.twitch.tv"]}}},
            rep["variants"]["restart"]["differences"],
        )

    def test_first_visit_records_prior_hosts_and_ad_state_without_leaking_capture(self):
        import tempfile
        from unittest import mock

        with tempfile.TemporaryDirectory() as folder:
            d = mock.Mock(serial="emulator-5578", package="tv.twitch.android.app")
            d.shell.side_effect = [
                '<map><long name="lastAdCompletionTime" value="1000" /></map>',
                '<map><long name="lastAdCompletionTime" value="1500" /></map>',
                '<map><long name="lastAdCompletionTime" value="1800" /></map>',
                '<map><long name="lastAdCompletionTime" value="2000" /></map>',
            ]

            def fake_adb(*args):
                if args[:4] == ("emu", "network", "capture", "start"):
                    (pathlib.Path(folder) / args[4]).write_bytes(b"\x00" * 32)
                return ""

            d.adb.side_effect = fake_adb
            with mock.patch.object(offtour.offdiff, "capture_folder", return_value=pathlib.Path(folder)), \
                    mock.patch.object(offtour.netlog, "hosts", return_value={"tls": {"edge.ads.twitch.tv"}, "dns": set()}), \
                    mock.patch.object(offtour, "read_screen", return_value=([{"id": "chomment_root_view"}], True)):
                fv = offtour.FirstVisit(d, label="base-prior")
                self.assertFalse(fv.vod_ad)
                fv.record("home", 0)
                self.assertFalse(fv.live_ad)
                fv.record("stream", 0)
                self.assertTrue(fv.live_ad)
                fv.record("vod", 0)
                fv.close()
                adb_calls = d.adb.call_count
                fv.close()
                self.assertEqual(adb_calls, d.adb.call_count)
            summary = fv.summary("guest")
            self.assertTrue(summary["video"])
            self.assertTrue(summary["captured"])
            self.assertTrue(summary["ads"]["live"])
            self.assertTrue(summary["ads"]["vod"])
            self.assertEqual(["edge.ads.twitch.tv"], summary["tls"])

            # Overlay-only VOD ad (without pref advance) still sets vod_ad and run_ads reports live from either stream screen.
            d2 = mock.Mock(serial="emulator-5578", package="tv.twitch.android.app")
            d2.shell.return_value = '<map><long name="lastAdCompletionTime" value="1000" /></map>'
            d2.adb.side_effect = fake_adb
            def read_with_overlay(dev, needs, use_views=False, ad_seen=None):
                if ad_seen is not None:
                    ad_seen.append(True)
                return ([{"id": "chomment_root_view"}], True)
            with mock.patch.object(offtour.offdiff, "capture_folder", return_value=pathlib.Path(folder)), \
                    mock.patch.object(offtour.netlog, "hosts", return_value={"tls": set(), "dns": set()}), \
                    mock.patch.object(offtour, "read_screen", side_effect=read_with_overlay):
                fv2 = offtour.FirstVisit(d2, label="overlay-prior")
                fv2.record("vod", 0)
                fv2.close()
            self.assertTrue(fv2.vod_ad)
            self.assertTrue(offtour.run_ads({"stream": {"ad": True}})["live"])
            self.assertTrue(offtour.run_ads({"stream.on": {"ad": True}})["live"])

    def test_recorder_record_marks_ad_from_overlay_or_pref_advance(self):
        import tempfile
        from unittest import mock

        with tempfile.TemporaryDirectory() as folder:
            d = mock.Mock(serial="emulator-5578", package="tv.twitch.android.app")
            d.shell.side_effect = [
                '<map><long name="lastAdCompletionTime" value="1000" /></map>',  # __init__
                "1234",  # home pidof
                '<map><long name="lastAdCompletionTime" value="1000" /></map>',  # home pref
                "1234",  # stream pidof
                '<map><long name="lastAdCompletionTime" value="1000" /></map>',  # stream pref (ad via note_live_ad)
                "1234",  # channel pidof
                '<map><long name="lastAdCompletionTime" value="1000" /></map>',  # channel pref (must stay ad=False)
                "1234",  # vod pidof
                '<map><long name="lastAdCompletionTime" value="5000" /></map>',  # vod pref advanced
            ]

            def fake_adb(*args):
                if args[:4] == ("emu", "network", "capture", "start"):
                    (pathlib.Path(folder) / args[4]).write_bytes(b"\x00" * 32)
                return ""

            d.adb.side_effect = fake_adb
            t = mock.Mock(d=d)
            with mock.patch.object(offtour.offdiff, "capture_folder", return_value=pathlib.Path(folder)), \
                    mock.patch.object(offtour.netlog, "hosts", return_value={"tls": {"gql.twitch.tv"}, "dns": set()}), \
                    mock.patch.object(offtour, "read_screen", return_value=([{"class": "V", "id": "chomment_root_view"}], True)):
                rec = offtour.Recorder(t, pathlib.Path(folder), "run0")
                rec.record("home", 0)
                self.assertIsNone(rec.last_ad_monotonic)
                rec.note_live_ad()
                rec.record("stream", 0)
                rec.record("channel", 0)
                rec.record("vod", 0)
                rec.close()
            self.assertTrue(rec.screens["home"]["captured"])
            self.assertFalse(rec.screens["home"]["ad"])
            self.assertTrue(rec.screens["stream"]["ad"])
            self.assertFalse(rec.screens["channel"]["ad"])
            self.assertTrue(rec.screens["vod"]["captured"])
            self.assertTrue(rec.screens["vod"]["ad"])


if __name__ == "__main__":
    unittest.main()

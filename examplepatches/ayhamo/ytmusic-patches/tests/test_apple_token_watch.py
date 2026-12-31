"""Tests for watcher/apple_token_watch.py, with every network call mocked."""
import base64
import importlib.util
import io
import json
import os
import sys
import tempfile
import time
import unittest
import urllib.error
from contextlib import redirect_stdout
from pathlib import Path
from unittest import mock

ROOT = Path(__file__).resolve().parent.parent
_spec = importlib.util.spec_from_file_location("apple_token_watch", ROOT / "watcher" / "apple_token_watch.py")
w = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(w)


def b64url(obj):
    return base64.urlsafe_b64encode(json.dumps(obj).encode()).decode().rstrip("=")


def jwt(header, payload):
    return f"{b64url(header)}.{b64url(payload)}.c2lnbmF0dXJl"


FUTURE = int(time.time()) + 86400 * 30
PAST = int(time.time()) - 3600
WEB = jwt({"alg": "ES256", "kid": "WebPlayKid"}, {"iss": "AMPWebPlay", "exp": FUTURE})
OTHER = jwt({"alg": "ES256", "kid": "Other"}, {"iss": "x", "exp": FUTURE + 5})
EXPIRED = jwt({"alg": "ES256", "kid": "WebPlayKid"}, {"iss": "AMPWebPlay", "exp": PAST})
BROWSE = '<script src="/assets/index-legacy~AbC_1.js"></script><script src="/assets/index-Xy9.js"></script>'
HLS = "https://mvod.itunes.apple.com/clip/P.m3u8"


def fake_get(pages):
    """A get() answering from {url-substring: body}; anything else fails like a 404."""
    calls = []

    def get(url, bearer=None):
        calls.append((url, bearer))
        for part, body in pages.items():
            if part in url:
                return body if isinstance(body, str) else json.dumps(body)
        raise RuntimeError("HTTP Error 404 for " + url)

    get.calls = calls
    return get


def song(album_name="Midnights", ev=None, rel=True, url="https://music.apple.com/us/album/anti-hero/1649434004?i=1"):
    s = {"attributes": {"name": "Anti-Hero", "albumName": album_name, "url": url}}
    if ev is not None:
        s["attributes"]["editorialVideo"] = ev
    if rel:
        s["relationships"] = {"albums": {"data": [{"id": "1649434004"}]}}
    return s


def search(*songs):
    return {"results": {"songs": {"data": list(songs)}}}


class TokenTest(unittest.TestCase):
    def test_b64_pads(self):
        self.assertEqual(w.b64(b64url({"a": 1})), '{"a": 1}')

    def test_prefers_web_player_token(self):
        get = fake_get({"/us/browse": BROWSE, "index-legacy": f"x='{OTHER}';y='{WEB}'"})
        with mock.patch.object(w, "get", get):
            token, exp, kind = w.scrape_token()
        self.assertEqual(token, WEB)
        self.assertEqual(exp, FUTURE)
        self.assertEqual(kind, "web player token")

    def test_fallback_is_first_unexpired(self):
        # every script is read before an unlabelled token is used, so the second one answers too
        get = fake_get({"/us/browse": BROWSE, "index-legacy": f"'{EXPIRED}' 'eyJub3Rqc29u.eyJub3Q.x' '{OTHER}'", "index-Xy9": "nothing here"})
        with mock.patch.object(w, "get", get):
            token, exp, kind = w.scrape_token()
        self.assertEqual(token, OTHER)
        self.assertIn("fallback", kind)

    def test_second_script_searched(self):
        get = fake_get({"/us/browse": BROWSE, "index-legacy": "nothing here", "index-Xy9": WEB})
        with mock.patch.object(w, "get", get):
            self.assertEqual(w.scrape_token()[0], WEB)

    def test_no_scripts(self):
        with mock.patch.object(w, "get", fake_get({"/us/browse": "<html></html>"})):
            with self.assertRaisesRegex(RuntimeError, "no /assets/index"):
                w.scrape_token()

    def test_only_expired_tokens(self):
        get = fake_get({"/us/browse": BROWSE, "index-": EXPIRED})
        with mock.patch.object(w, "get", get):
            with self.assertRaisesRegex(RuntimeError, "no unexpired token in 2"):
                w.scrape_token()


class MotionTest(unittest.TestCase):
    def test_key_order_and_fields(self):
        ev = {"motionDetailTall": {"video": "tall"}, "motionSquareVideo1x1": {"hlsUrl": "square"}}
        self.assertEqual(w.motion(ev), ("motionSquareVideo1x1", "square"))

    def test_empty_values_skipped(self):
        self.assertEqual(w.motion({"motionDetailSquare": {"video": "", "url": "u"}}), ("motionDetailSquare", "u"))

    def test_nothing(self):
        self.assertIsNone(w.motion(None))
        self.assertIsNone(w.motion({}))
        self.assertIsNone(w.motion({"motionDetailSquare": None}))


class ScrapeTest(unittest.TestCase):
    def run_scrape(self, pages):
        pages = {"/us/browse": BROWSE, "index-": WEB, ".m3u8": "#EXTM3U\n", **pages}
        get = fake_get(pages)
        report = []
        with mock.patch.object(w, "get", get):
            w.check_scrape(report)
        return report, get.calls

    def test_song_motion_art(self):
        report, calls = self.run_scrape({"search?": search(song(ev={"motionDetailSquare": {"video": HLS}}))})
        self.assertIn("motion art: motionDetailSquare, HLS playlist ok", report)
        self.assertFalse(any("/albums/" in u for u, _ in calls))
        self.assertTrue(all(b == WEB for u, b in calls if "amp-api" in u))

    def test_probe_album_preferred(self):
        other = song(album_name="Some Live Set", ev={"motionDetailSquare": {"video": "https://x/not-hls.mp4"}})
        report, _ = self.run_scrape({"search?": search(other, song(ev={"motionDetailSquare": {"video": HLS}}))})
        self.assertIn("on 'Midnights'", report[1])

    def test_album_from_relationship(self):
        report, calls = self.run_scrape({
            "search?": search(song()),
            "/albums/1649434004": {"data": [{"attributes": {"name": "Midnights", "editorialVideo": {"motionDetailSquare": {"video": HLS}}}}]},
        })
        self.assertIn("motion art: motionDetailSquare, HLS playlist ok", report)

    def test_album_id_from_url(self):
        report, calls = self.run_scrape({
            "search?": search(song(rel=False, url="https://music.apple.com/us/album/midnights/777?i=1")),
            "/albums/777": {"data": [{"attributes": {"name": "Midnights", "editorialVideo": {"motionDetailTall": {"video": HLS}}}}]},
        })
        self.assertTrue(any("/albums/777" in u for u, _ in calls))
        self.assertIn("motion art: motionDetailTall, HLS playlist ok", report)

    def test_no_album_at_all(self):
        with self.assertRaisesRegex(RuntimeError, "no album relationship"):
            self.run_scrape({"search?": search(song(rel=False, url=""))})

    def test_album_without_motion_art(self):
        with self.assertRaisesRegex(RuntimeError, r"no motion art .*editorialVideo keys: \['motionX'\]"):
            self.run_scrape({"search?": search(song()),
                             "/albums/": {"data": [{"attributes": {"name": "M", "editorialVideo": {"motionX": {}}}}]}})

    def test_no_songs(self):
        with self.assertRaisesRegex(RuntimeError, "returned no songs"):
            self.run_scrape({"search?": {"results": {}}})

    def test_not_hls(self):
        with self.assertRaisesRegex(RuntimeError, "not an HLS playlist"):
            self.run_scrape({"search?": search(song(ev={"motionDetailSquare": {"video": "https://x/a.mp4"}}))})

    def test_playlist_not_hls(self):
        with self.assertRaisesRegex(RuntimeError, "did not load as HLS"):
            self.run_scrape({".m3u8": "<html>", "search?": search(song(ev={"motionDetailSquare": {"video": HLS}}))})


class GetTest(unittest.TestCase):
    def headers_for(self, url, bearer=None, env=None):
        seen = {}

        class Resp(io.BytesIO):
            def __enter__(self):
                return self

            def __exit__(self, *a):
                return False

        def urlopen(req, timeout):
            seen.update({k.lower(): v for k, v in req.header_items()})
            return Resp(b"ok")

        with mock.patch.dict(os.environ, env or {}, clear=True), mock.patch.object(w.urllib.request, "urlopen", urlopen):
            self.assertEqual(w.get(url, bearer), "ok")
        return seen

    def test_github_token_only_for_the_api(self):
        self.assertEqual(self.headers_for("https://api.github.com/repos/a/b/commits", env={"GITHUB_TOKEN": "t"})["authorization"], "Bearer t")
        self.assertNotIn("authorization", self.headers_for("https://music.apple.com/us/browse", env={"GITHUB_TOKEN": "t"}))
        self.assertNotIn("authorization", self.headers_for("https://api.github.com/repos/a/b/commits"))

    def test_apple_bearer(self):
        h = self.headers_for("https://amp-api.music.apple.com/v1/x", bearer="jwt", env={"GITHUB_TOKEN": "t"})
        self.assertEqual(h["authorization"], "Bearer jwt")
        self.assertEqual(h["origin"], "https://music.apple.com")

    def get_after(self, *answers):
        """get() against these answers in turn: (its text or the error raised, the pauses slept)."""
        left, slept = list(answers), []

        def urlopen(req, timeout):
            a = left.pop(0)
            if isinstance(a, Exception):
                raise a
            return io.BytesIO(a)

        with mock.patch.object(w.urllib.request, "urlopen", urlopen), mock.patch.object(w.time, "sleep", slept.append):
            try:
                got = w.get("https://music.apple.com/us/browse")
            except Exception as e:
                got = e
        self.assertEqual(left, [])  # every answer was asked for
        return got, slept

    @staticmethod
    def http(code):
        return urllib.error.HTTPError("https://music.apple.com/x", code, "x", None, None)

    def test_a_lost_request_is_tried_again(self):
        for lost in (urllib.error.URLError("timed out"), TimeoutError(), ConnectionResetError()):
            self.assertEqual(self.get_after(lost, b"ok"), ("ok", [5]))
        self.assertEqual(self.get_after(self.http(503), self.http(503), b"ok"), ("ok", [5, 15]))

    def test_three_failures_raise(self):
        last = urllib.error.URLError("third")
        self.assertEqual(self.get_after(urllib.error.URLError("a"), urllib.error.URLError("b"), last), (last, [5, 15]))
        got, slept = self.get_after(self.http(500), self.http(502), self.http(503))
        self.assertEqual((got.code, slept), (503, [5, 15]))

    def test_a_4xx_raises_at_once(self):
        for code in (404, 401):
            got, slept = self.get_after(self.http(code))
            self.assertEqual((got.code, slept), (code, []))

    def test_asks_as_the_app_does(self):
        java = (ROOT / "bundle/extensions/extension/src/main/java/app/ayham/extension/music/features/AppleCanvas.java").read_text(encoding="utf-8")
        self.assertIn(f'String UA = "{w.UA}";', java)


CATALOG_SRC = """
public final class AppleMusicCatalog {
    private static synchronized String getToken() throws IOException {
        return token;
    }

    private static synchronized void clearToken(String expiredToken) {
        if (expiredToken.equals(token)) token = null;
    }
}
"""


def contents(source):
    return {"content": base64.b64encode(source.encode()).decode()}


class CatalogTest(unittest.TestCase):
    def setUp(self):
        self.dir = tempfile.TemporaryDirectory()
        ps1 = Path(self.dir.name) / "patch.ps1"
        ps1.write_text('[string]$MorpheBundle = "patches-2.5.0.mpp",\n', encoding="utf-8")
        patches = [mock.patch.object(w, "PATCH_PS1", ps1),
                   mock.patch.object(w, "check_scrape", lambda report: report.append("scrape ok"))]
        for p in patches:
            p.start()
            self.addCleanup(p.stop)

    def tearDown(self):
        self.dir.cleanup()

    def run_main(self, answer):
        urls = []

        def get(url, bearer=None):
            urls.append(url)
            if isinstance(answer, Exception):
                raise answer
            return json.dumps(answer)

        out = io.StringIO()
        code = 0
        with mock.patch.object(w, "get", get), mock.patch.object(sys, "argv", ["x"]), redirect_stdout(out):
            try:
                w.main()
            except SystemExit as e:
                code = e.code
        return code, out.getvalue(), urls

    def test_version_from_patch_ps1(self):
        self.assertEqual(w.morphe_version(), "2.5.0")

    def test_real_patch_ps1_names_a_version(self):
        with mock.patch.object(w, "PATCH_PS1", ROOT / "scripts" / "patch.ps1"):
            self.assertRegex(w.morphe_version(), r"^\d+\.\d+\.\d+$")

    def test_both_methods_there(self):
        code, out, urls = self.run_main(contents(CATALOG_SRC))
        self.assertEqual(code, 0)
        self.assertIn("Morphe v2.5.0: AppleMusicCatalog has getToken(), clearToken(String)", out)
        self.assertIn("/repos/MorpheApp/morphe-patches/contents/", urls[0])
        self.assertTrue(urls[0].endswith("AppleMusicCatalog.java?ref=v2.5.0"))
        self.assertIn("all good", out)

    def test_other_forms_still_match(self):
        src = "static String getToken() {}\nprivate static void clearToken(final String t) {}"
        code, out, _ = self.run_main(contents(src))
        self.assertEqual(code, 0)

    def test_signature_changed_fails(self):
        src = CATALOG_SRC.replace("String getToken()", "String getToken(boolean force)")
        code, out, _ = self.run_main(contents(src))
        self.assertEqual(code, 1)
        self.assertIn("has no getToken() any more", out)
        self.assertNotIn("clearToken(String) any more", out)

    def test_method_gone_fails(self):
        src = CATALOG_SRC.replace("clearToken(String expiredToken)", "dropToken()")
        code, out, _ = self.run_main(contents(src))
        self.assertEqual(code, 1)
        self.assertIn("has no clearToken(String) any more", out)

    def test_not_static_fails(self):
        src = CATALOG_SRC.replace("private static synchronized String getToken", "private String getToken")
        code, out, _ = self.run_main(contents(src))
        self.assertEqual(code, 1)

    def test_github_error_is_not_a_failure(self):
        code, out, _ = self.run_main(RuntimeError("HTTP Error 403: rate limit exceeded"))
        self.assertEqual(code, 0)
        self.assertIn("Morphe catalog: could not check (HTTP Error 403", out)

    def test_file_or_tag_gone_fails(self):
        gone = urllib.error.HTTPError("https://api.github.com/x", 404, "Not Found", None, None)
        code, out, _ = self.run_main(gone)
        self.assertEqual(code, 1)
        self.assertIn("AppleMusicCatalog unreadable", out)

    def test_scrape_failure_fails(self):
        def broken(report):
            raise RuntimeError("no token")

        with mock.patch.object(w, "check_scrape", broken):
            code, out, _ = self.run_main(contents(CATALOG_SRC))
        self.assertEqual(code, 1)
        self.assertIn("Apple scrape broken: no token", out)


if __name__ == "__main__":
    unittest.main()

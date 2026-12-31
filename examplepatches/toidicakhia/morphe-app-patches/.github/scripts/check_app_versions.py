#!/usr/bin/env python3
"""Report upstream app versions that the patch bundle cannot patch yet.

`patches-list.json` is the source of truth for what this bundle supports: every
patch declares the packages it targets and the exact versions it was written
against. This script turns that into a per-app table, asks the upstream stores
what the latest published version is, and reports the apps whose upstream
version moved past the newest supported one.

Version sources, all queried per package and aggregated to the newest version
each store reports:

1. Play Store listing page (the `[[["<version>"]]]` data block). Covers most
   apps and needs no credentials.
2. APKCube (`apkcube.com`), scraping `softwareVersion` from the app page.
3. APKMirror: known apps are read from their RSS release feed
   (`/apk/<org>/<slug>/feed/`) over plain HTTP, which bypasses the Cloudflare
   challenge on the HTML pages and search endpoint. Search is a direct,
   fail-fast fallback. FlareSolverr (`FLARESOLVERR_URL`, default
   `http://localhost:8192/v1`) is only used when a feed is challenged; one
   browser session keeps the Cloudflare cookies across lookups, and a host
   that fails a solve goes into a job-local cooldown so later lookups do not
   each pay the solve timeout. `APKMIRROR_COOKIE_CACHE` seeds a later run from
   a saved jar.
4. APKPure's app API (`tapi.pureapk.com`), which is not behind Cloudflare and
   still knows about apps whose Play listing hides the version block.

Each store is best-effort: a failed source is recorded for the app and does
not stop the other sources.

Outputs:

* a Markdown table on stdout and in `$GITHUB_STEP_SUMMARY`;
* a JSON report (`--json-out`), uploaded as a workflow artifact;
* one issue per app with a newer upstream version (label `app-version-report`),
  created or updated through the `gh` CLI, plus a comment when an app's latest
  reported version increases. When an app is up to date again, its issue is closed;
* an optional Discord webhook post (`DISCORD_WEBHOOK_URL`), only for versions
  that were not in the previous report.

Usage:

    python3 .github/scripts/check_app_versions.py [--dry-run] [--json-out PATH]
        [--patches-list PATH] [--packages PKG,PKG] [--no-issue] [--no-discord]
        [--timeout SECONDS] [--jobs N]
"""

from __future__ import annotations

import argparse
import functools
import html as html_lib
import json
import os
import re
import subprocess
import sys
import tempfile
import threading
import time
import urllib.error
import urllib.parse
import urllib.request
from concurrent.futures import ThreadPoolExecutor, as_completed
from dataclasses import dataclass, field
from datetime import datetime, timezone
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[2]
DEFAULT_PATCHES_LIST = REPO_ROOT / "patches-list.json"
DEFAULT_JSON_OUT = Path("app-version-report.json")

# Hidden markers so an app's issue can be found again after its title or
# labels change. REPORT_MARKER is the old single tracking issue marker, kept
# only to close that issue after the switch to per-app issues.
REPORT_MARKER = "<!-- app-version-report -->"
APP_MARKER_PREFIX = "<!-- app-version-report:"
APP_MARKER_RE = re.compile(r"<!-- app-version-report:([^\s>]+) -->")
REPORT_LABEL = "app-version-report"
REPORT_TITLE = "New app versions available"
WORKFLOW_FILE = "app-version-check.yml"

STATUS_UPDATE = "update-available"
STATUS_CURRENT = "up-to-date"
STATUS_ANY = "any-version"
STATUS_UNKNOWN = "unknown"

BROWSER_HEADERS = {
    "User-Agent": (
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
        "(KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
    ),
    "Accept-Language": "en-US,en;q=0.9",
}

PLAY_URL = "https://play.google.com/store/apps/details?id={package}&hl=en&gl=US"
# The version sits in an AF_initDataCallback blob shaped like
# [[["2.6.0"]],[[[36]],[[[27,"8.1"]]]]]. Requiring a dotted numeric run keeps
# unrelated ids from the same blob (uuids, build hashes) out.
PLAY_VERSION_RE = re.compile(r'\[\[\["(\d+(?:\.\d+)+(?:[-+_][0-9A-Za-z._+-]+)?)"\]\]')

# APKPure serves this endpoint to its Android client; the project headers are
# the client's anonymous identity and are required (the API answers 400
# without them).
APKPURE_URL = "https://tapi.pureapk.com/v3/get_app_his_version"
APKPURE_HEADERS = {
    "User-Agent": "APKPure/3.20.34 (Aegon)",
    "Ual-Access-Businessid": "projecta",
    "Ual-Access-ProjectA": json.dumps(
        {
            "device_info": {
                "abis": ["arm64-v8a"],
                "android_id": "50f838123d9a9c94",
                "brand": "google",
                "country": "United States",
                "country_code": "US",
                "imei": "",
                "language": "en-US",
                "manufacturer": "Google",
                "mode": "Pixel 5",
                "os_ver": "33",
                "os_ver_name": "13",
                "platform": 1,
                "product": "redfin",
                "screen_height": 1080,
                "screen_width": 1920,
            },
            "host_app_info": {
                "build_no": "468",
                "channel": "",
                "md5": "6756e53158d6f6c013650a40d8f1147b",
                "pkg_name": "com.apkpure.aegon",
                "sdk_ver": "3.20.34",
                "version_code": 3203427,
                "version_name": "3.20.34",
            },
        },
        separators=(",", ":"),
    ),
}

APKCUBE_URL = "https://apkcube.com/{slug}/{package}"
APKCUBE_VERSION_RE = re.compile(r'"softwareVersion"\s*:\s*"([^"]+)"')

APKMIRROR_BASE = "https://www.apkmirror.com"
APKMIRROR_SEARCH_URL = (
    APKMIRROR_BASE + "/?post_type=app_release&searchtype=app&s={query}"
)
# Package -> APKMirror "org/slug" path. APKMirror's release feeds answer plain
# HTTP even when its HTML pages and search endpoint are Cloudflare-challenged,
# so a configured path lets the lookup skip browser automation entirely. Only
# paths whose feed actually returns releases belong here; the search fallback
# handles everything else. Shopee's paths are challenged even for feeds on CI
# runners, so they are intentionally absent and fail fast instead of costing a
# FlareSolverr timeout on every run.
APKMIRROR_APP_PATHS: dict[str, tuple[str, ...]] = {
    "com.cloudflare.onedotonedotonedotone": (
        "cloudflare/1-1-1-1-faster-safer-internet",
    ),
    "com.ezviz": ("ezviz-inc/ezviz",),
    "com.locket.Locket": ("locket-labs-inc/locket-widget",),
    "cz.mroczis.netmonster": ("michal-mrocek/netmonster",),
    "com.rhmsoft.edit": ("rhythm-software/quickedit-text-editor",),
    "com.dubox.drive": (
        "flextech-inc/terabox-cloud-storage-cloud-backup-data-backup",
    ),
    "com.viettel.tv360": ("viettel-telecom/tv360-phien-ban-mobile",),
    "com.camel.corp.universalcopy": ("camel-corporation/universal-copy",),
    "vn.vtv.vtvgotv": ("vtv-digital-center/vtv-go-for-smart-tv",),
    "vn.vtv.vtvgo": ("vtv-digital-center/vtv-go-tv-moi-noi-moi-luc",),
    "com.pioneerdj.WeDJ": ("alphatheta-corporation/wedj",),
    "com.halo.wifikey.wifilocating": (
        "linksure-network-holding-pte-limited/wifi-master-key-by-wifi-com",
    ),
    "hesoft.T2S": ("he-soft/t2s-text-to-voice-read-aloud",),
}
DEFAULT_FLARESOLVERR_URL = "http://localhost:8192/v1"
_APKMIRROR_ROW_SPLIT_RE = re.compile(r'<div class="appRow\b')
_APKMIRROR_TITLE_RE = re.compile(
    r'<h5[^>]*class="[^"]*appRowTitle[^"]*"[^>]*>(.*?)</h5>', re.S
)
_APKMIRROR_LINK_RE = re.compile(r'href="(/apk/[A-Za-z0-9._-]+/[A-Za-z0-9._-]+/)"')
_APKMIRROR_ICON_RE = re.compile(r"_([A-Za-z0-9_]+(?:\.[A-Za-z0-9_]+)+)\.png")
_APKMIRROR_DEVELOPER_RE = re.compile(
    r'<a[^>]*class="[^"]*byDeveloper[^"]*"[^>]*>(.*?)</a>', re.S
)
_APKMIRROR_FEED_ITEM_RE = re.compile(r"<item>(.*?)</item>", re.S)
_APKMIRROR_FEED_TITLE_RE = re.compile(
    r"<title>(?:<!\[CDATA\[)?(.*?)(?:\]\]>)?</title>", re.S
)
_APKMIRROR_SKIP_RE = re.compile(r"\b(beta|alpha|wear os|watch face|android tv)\b", re.I)
_TAG_RE = re.compile(r"<[^>]+>")
_TRAILING_VERSION_RE = re.compile(r"(\d+(?:\.\d+)+(?:[-+_][0-9A-Za-z._-]+)?)\s*$")
_CF_CHALLENGE_RE = re.compile(
    r"<title>\s*Just a moment|cf-challenge|Attention Required! \| Cloudflare", re.I
)

APKMIRROR_COOKIE_CACHE_ENV = "APKMIRROR_COOKIE_CACHE"
FLARESOLVERR_STATE_ENV = "FLARESOLVERR_STATE_FILE"
FLARESOLVERR_COOLDOWN_ENV = "FLARESOLVERR_HOST_COOLDOWN_SECONDS"
DEFAULT_FLARESOLVERR_STATE_FILE = ".cache/flaresolverr_hosts.json"
DEFAULT_FLARESOLVERR_COOLDOWN_SECONDS = 60 * 60
FLARESOLVERR_SESSION = "app-version-check"
# Solving a Cloudflare challenge is not a plain HTTP request: it routinely
# takes far longer than the 30s --timeout default (from GitHub-hosted runner
# IPs every solve blew the cap and FlareSolverr answered HTTP 500), so
# FlareSolverr requests get their own floor. A failed solve is retried once;
# see solve_with_flaresolverr.
_FLARESOLVERR_MIN_TIMEOUT = 120.0
_FLARESOLVERR_ATTEMPTS = 2
_FLARESOLVERR_RETRY_DELAY = 2.0
_COOKIE_CACHE_TTL = 24 * 60 * 60

_VERSION_TOKEN_RE = re.compile(r"\d+|[A-Za-z]+")


# ---------------------------------------------------------------------------
# Versions
# ---------------------------------------------------------------------------
def version_key(value: str) -> tuple[tuple[int, int, str], ...]:
    """Token key for the version strings stores publish.

    Numeric runs compare numerically ("1.261216.19" > "1.261216.2") and letters
    alphabetically; numeric tokens sort above letter tokens. Trailing zero
    segments are dropped so that "2.8" and "2.8.0" produce the same key.
    compare_versions() is the only place that decides the suffix rules.
    """
    key: list[tuple[int, int, str]] = []
    for token in _VERSION_TOKEN_RE.findall(value or ""):
        if token.isdigit():
            key.append((1, int(token), ""))
        else:
            key.append((0, 0, token.lower()))
    while key and key[-1] == (1, 0, ""):
        key.pop()
    return tuple(key)


def compare_versions(left: str, right: str) -> int:
    """Return -1, 0 or 1 for left < right, left == right, left > right."""
    a, b = version_key(left), version_key(right)
    for token_a, token_b in zip(a, b):
        if token_a != token_b:
            return -1 if token_a < token_b else 1
    if len(a) == len(b):
        return 0
    shorter_is_left = len(a) < len(b)
    rest = (b if shorter_is_left else a)[min(len(a), len(b)):]
    # Skip trailing-zero numeric segments that version_key() dropped from the
    # shorter side (so "1.0" vs "1.0-alpha1" inspects "alpha", not ".0").
    # A suffix starting with letters ranks below the plain release
    # ("3.1.1" > "3.1.1-ad_mob", "1.0" > "1.0-alpha1"), while any extra
    # non-zero numeric segment is a real increment ("2.8.1" > "2.8",
    # "1.0.1-alpha1" > "1.0").
    first = next((token for token in rest if token != (1, 0, "")), None)
    if first is not None and first[0] == 0:
        return 1 if shorter_is_left else -1
    return -1 if shorter_is_left else 1


def newest(versions: list[str]) -> str:
    best = ""
    for version in versions:
        if not best or compare_versions(version, best) > 0:
            best = version
    return best


def sorted_versions(versions: list[str]) -> list[str]:
    return sorted(versions, key=functools.cmp_to_key(compare_versions))


# ---------------------------------------------------------------------------
# Bundle metadata
# ---------------------------------------------------------------------------
@dataclass(frozen=True)
class App:
    package: str
    name: str
    supported: tuple[str, ...]

    @property
    def latest_supported(self) -> str:
        return newest(list(self.supported))


def load_apps(path: Path) -> tuple[list[App], str]:
    """Return the apps declared by patches-list.json plus the bundle version."""
    data = json.loads(path.read_text(encoding="utf-8"))
    bundle_version = str(data.get("version") or "")

    names: dict[str, str] = {}
    supported: dict[str, set[str]] = {}
    for patch in data.get("patches") or []:
        for entry in patch.get("compatiblePackages") or []:
            package = str(entry.get("packageName") or "").strip()
            if not package:
                continue
            names.setdefault(package, str(entry.get("name") or package).strip())
            bucket = supported.setdefault(package, set())
            for target in entry.get("targets") or []:
                version = str(target.get("version") or "").strip()
                if version:
                    bucket.add(version)

    apps = [
        App(
            package=package,
            name=names[package],
            supported=tuple(sorted_versions(list(supported.get(package, ())))),
        )
        for package in sorted(names, key=lambda pkg: names[pkg].lower())
    ]
    return apps, bundle_version


# ---------------------------------------------------------------------------
# Upstream lookups
# ---------------------------------------------------------------------------
def fetch(url: str, headers: dict[str, str], timeout: float, attempts: int = 2) -> str:
    last_error: Exception | None = None
    for attempt in range(1, attempts + 1):
        try:
            request = urllib.request.Request(url, headers=headers)
            with urllib.request.urlopen(request, timeout=timeout) as response:
                return response.read().decode("utf-8", "replace")
        except (urllib.error.URLError, TimeoutError, OSError) as error:
            last_error = error
            if attempt < attempts:
                time.sleep(1.5 * attempt)
    raise RuntimeError(f"request failed: {last_error}")


def app_slug(name: str) -> str:
    """APKCube URL slug derived from the app name ("991+" -> "991-plus")."""
    slug = name.lower().replace("+", " plus ")
    return re.sub(r"[^a-z0-9]+", "-", slug).strip("-")


def latest_on_play(app: App, timeout: float) -> str:
    html = fetch(
        PLAY_URL.format(package=urllib.parse.quote(app.package)), BROWSER_HEADERS, timeout
    )
    match = PLAY_VERSION_RE.search(html)
    if match is None:
        raise RuntimeError("Play listing has no version block")
    return match.group(1)


def latest_on_apkcube(app: App, timeout: float) -> str:
    url = APKCUBE_URL.format(
        slug=app_slug(app.name), package=urllib.parse.quote(app.package)
    )
    html = fetch(url, BROWSER_HEADERS, timeout)
    match = APKCUBE_VERSION_RE.search(html)
    if match is None:
        raise RuntimeError("APKCube page has no version")
    return match.group(1).strip()


def flaresolverr_url() -> str:
    return os.environ.get("FLARESOLVERR_URL", DEFAULT_FLARESOLVERR_URL).rstrip("/")


def flaresolverr_ready(base_url: str, timeout: float = 5.0) -> bool:
    root = base_url[:-3] if base_url.endswith("/v1") else base_url
    try:
        with urllib.request.urlopen(root + "/", timeout=timeout) as response:
            return response.status == 200
    except Exception:
        return False


def _normalize_cookie(cookie: object) -> dict | None:
    """Keep only the cookie fields Selenium accepts when replaying a jar."""
    if not isinstance(cookie, dict):
        return None
    name = str(cookie.get("name") or "").strip()
    if not name or cookie.get("value") is None:
        return None
    normalized: dict = {"name": name, "value": str(cookie["value"])}
    for key in ("domain", "path", "sameSite"):
        value = cookie.get(key)
        if isinstance(value, str) and value:
            normalized[key] = value
    for key in ("httpOnly", "secure"):
        value = cookie.get(key)
        if isinstance(value, bool):
            normalized[key] = value
    expiry = cookie.get("expiry", cookie.get("expires"))
    if expiry not in (None, "", -1, 0, -1.0):
        try:
            normalized["expiry"] = int(float(expiry))
        except (TypeError, ValueError):
            pass
    return normalized


def _cookie_key(cookie: dict) -> tuple[str, str]:
    return (cookie["name"], str(cookie.get("domain") or "").lower())


def _cookie_expired(cookie: dict, now: float) -> bool:
    expiry = cookie.get("expiry")
    return isinstance(expiry, (int, float)) and expiry > 0 and expiry <= now


def _host_matches_domain(host: str, domain: str) -> bool:
    return host == domain or host.endswith("." + domain)


class ApkmirrorSession:
    """Cookie and User-Agent cache shared by every APKMirror lookup.

    A single FlareSolverr browser session keeps the Cloudflare clearance cookie
    between requests, so the challenge is solved once per run instead of per
    app and page. Cookies and User-Agent from `solution` are mirrored for
    direct HTTP fetches, and the jar can be saved to a file to seed the first
    request of a later run (the clearance cookie is tied to the runner IP, so a
    new IP still solves a fresh challenge).
    """

    def __init__(self, cache_path: str | Path | None = None) -> None:
        self.cache_path = Path(cache_path) if cache_path else None
        self._lock = threading.Lock()
        self._cookies: dict[tuple[str, str], dict] = {}
        self.user_agent = ""
        self._used = False
        self._seeded = False
        self._load_cache()

    @property
    def used(self) -> bool:
        return self._used

    def mark_used(self) -> None:
        self._used = True

    def mark_closed(self) -> None:
        self._used = False

    def _load_cache(self) -> None:
        if self.cache_path is None or not self.cache_path.exists():
            return
        try:
            payload = json.loads(self.cache_path.read_text(encoding="utf-8"))
        except (OSError, ValueError):
            return
        if not isinstance(payload, dict):
            return
        self.user_agent = str(payload.get("user_agent") or "")
        try:
            saved_at = float(payload.get("saved_at") or 0)
        except (TypeError, ValueError):
            saved_at = 0.0
        stale = saved_at > 0 and time.time() - saved_at > _COOKIE_CACHE_TTL
        cookies = payload.get("cookies")
        if not isinstance(cookies, list):
            return
        now = time.time()
        for raw in cookies:
            cookie = _normalize_cookie(raw)
            if cookie is None or _cookie_expired(cookie, now):
                continue
            if stale and "expiry" not in cookie:
                continue
            self._cookies[_cookie_key(cookie)] = cookie

    def _save_cache(self) -> None:
        if self.cache_path is None:
            return
        payload = {
            "saved_at": int(time.time()),
            "user_agent": self.user_agent,
            "cookies": list(self._cookies.values()),
        }
        try:
            self.cache_path.parent.mkdir(parents=True, exist_ok=True)
            temp = self.cache_path.with_name(self.cache_path.name + ".tmp")
            temp.write_text(json.dumps(payload, indent=2), encoding="utf-8")
            os.chmod(temp, 0o600)
            os.replace(temp, self.cache_path)
        except OSError:
            pass

    def update(self, solution: dict) -> None:
        user_agent = str(solution.get("userAgent") or "").strip()
        cookies = solution.get("cookies")
        changed = False
        with self._lock:
            if user_agent and user_agent != self.user_agent:
                self.user_agent = user_agent
                changed = True
            for raw in cookies if isinstance(cookies, list) else []:
                cookie = _normalize_cookie(raw)
                if cookie is None:
                    continue
                key = _cookie_key(cookie)
                if self._cookies.get(key) != cookie:
                    self._cookies[key] = cookie
                    changed = True
            if changed:
                self._save_cache()

    def seed_cookies(self) -> list[dict]:
        """Cookies handed to FlareSolverr on the first request of the run."""
        if self._seeded:
            return []
        now = time.time()
        with self._lock:
            return [
                dict(cookie)
                for cookie in self._cookies.values()
                if not _cookie_expired(cookie, now)
            ]

    def mark_seeded(self) -> None:
        self._seeded = True

    def cookie_header(self, url: str) -> str:
        host = (urllib.parse.urlsplit(url).hostname or "").lower()
        if not _host_matches_domain(host, "apkmirror.com"):
            return ""
        now = time.time()
        pairs: list[str] = []
        with self._lock:
            for cookie in self._cookies.values():
                domain = str(cookie.get("domain") or "").lstrip(".").lower()
                if domain and not _host_matches_domain(host, domain):
                    continue
                if _cookie_expired(cookie, now):
                    continue
                pairs.append(f"{cookie['name']}={cookie['value']}")
        return "; ".join(pairs)

    def request_headers(self) -> dict[str, str]:
        headers = dict(BROWSER_HEADERS)
        user_agent = self.user_agent
        if user_agent:
            headers["User-Agent"] = user_agent
        return headers


_APKMIRROR_SESSION: ApkmirrorSession | None = None
_APKMIRROR_SESSION_LOCK = threading.Lock()
_FLARESOLVERR_LOCK = threading.Lock()


def apkmirror_session() -> ApkmirrorSession:
    global _APKMIRROR_SESSION
    if _APKMIRROR_SESSION is None:
        with _APKMIRROR_SESSION_LOCK:
            if _APKMIRROR_SESSION is None:
                _APKMIRROR_SESSION = ApkmirrorSession(
                    cache_path=os.environ.get(APKMIRROR_COOKIE_CACHE_ENV) or None
                )
    return _APKMIRROR_SESSION


def reset_apkmirror_session() -> None:
    """Drop the per-process cookie cache (used by tests)."""
    global _APKMIRROR_SESSION
    with _APKMIRROR_SESSION_LOCK:
        _APKMIRROR_SESSION = None


def _flaresolverr_state_path() -> Path:
    override = os.environ.get(FLARESOLVERR_STATE_ENV, "").strip()
    return Path(override or DEFAULT_FLARESOLVERR_STATE_FILE)


def _flaresolverr_cooldown_seconds() -> float:
    raw = os.environ.get(FLARESOLVERR_COOLDOWN_ENV)
    if raw is None or not raw.strip():
        return float(DEFAULT_FLARESOLVERR_COOLDOWN_SECONDS)
    try:
        return max(0.0, float(raw))
    except (TypeError, ValueError):
        return float(DEFAULT_FLARESOLVERR_COOLDOWN_SECONDS)


def _flaresolverr_host_key(url: str) -> str:
    """Group provider subdomains (reddit.en.aptoide.com -> aptoide.com)."""
    host = (urllib.parse.urlsplit(url).hostname or "").lower().strip(".")
    if not host:
        return ""
    if host.startswith("www."):
        host = host[4:]
    labels = host.split(".")
    if len(labels) >= 2 and all(labels):
        return ".".join(labels[-2:])
    return host


def _read_flaresolverr_host_state() -> dict:
    try:
        data = json.loads(_flaresolverr_state_path().read_text(encoding="utf-8"))
    except (OSError, ValueError):
        return {}
    return data if isinstance(data, dict) else {}


def _write_flaresolverr_host_state(data: dict) -> None:
    path = _flaresolverr_state_path()
    try:
        path.parent.mkdir(parents=True, exist_ok=True)
        temp = path.with_name(f"{path.name}.{os.getpid()}.tmp")
        temp.write_text(json.dumps(data, sort_keys=True), encoding="utf-8")
        os.replace(temp, path)
    except OSError:
        pass


def flaresolverr_host_in_cooldown(url: str) -> bool:
    """True when FlareSolverr recently failed to solve this host."""
    key = _flaresolverr_host_key(url)
    if not key:
        return False
    until = _read_flaresolverr_host_state().get(key)
    try:
        return float(until) > time.time()
    except (TypeError, ValueError):
        return False


def _record_flaresolverr_host_failure(url: str) -> None:
    key = _flaresolverr_host_key(url)
    cooldown = _flaresolverr_cooldown_seconds()
    if not key or cooldown <= 0:
        return
    now = time.time()
    state = {
        host: float(until)
        for host, until in _read_flaresolverr_host_state().items()
        if isinstance(until, (int, float)) and float(until) > now
    }
    state[key] = now + cooldown
    _write_flaresolverr_host_state(state)


def _clear_flaresolverr_host_failure(url: str) -> None:
    key = _flaresolverr_host_key(url)
    if not key:
        return
    state = _read_flaresolverr_host_state()
    if key in state:
        state.pop(key, None)
        _write_flaresolverr_host_state(state)


def flaresolverr_post(payload: dict, timeout: float) -> dict:
    request = urllib.request.Request(
        flaresolverr_url(),
        data=json.dumps(payload).encode("utf-8"),
        headers={"Content-Type": "application/json"},
        method="POST",
    )
    try:
        with urllib.request.urlopen(request, timeout=timeout + 20) as response:
            return json.loads(response.read().decode("utf-8", "replace"))
    except urllib.error.HTTPError as error:
        # FlareSolverr answers failures with HTTP 500 and a JSON body naming
        # the cause ("Error solving the challenge...", "The session doesn't
        # exist."); surface that instead of the opaque status line.
        detail = ""
        try:
            body = error.read().decode("utf-8", "replace")
            detail = str(json.loads(body).get("message") or "").strip()
        except (AttributeError, OSError, ValueError):
            detail = ""
        raise RuntimeError(
            f"FlareSolverr request failed: {(detail or str(error))[:300]}"
        ) from error
    except Exception as error:
        raise RuntimeError(f"FlareSolverr request failed: {error}") from error


def _destroy_flaresolverr_session() -> None:
    try:
        flaresolverr_post(
            {"cmd": "sessions.destroy", "session": FLARESOLVERR_SESSION}, 5.0
        )
    except RuntimeError:
        pass


def _session_dead(message: str) -> bool:
    """True when a FlareSolverr error says the session's browser is gone."""
    lowered = message.lower()
    return any(
        hint in lowered
        for hint in ("session", "connection refused", "browser has closed")
    )


def _flaresolverr_cooldown_error(host: str) -> RuntimeError:
    return RuntimeError(
        f"FlareSolverr skipped for {host}: recent failures left the host in cooldown"
    )


def solve_with_flaresolverr(url: str, timeout: float) -> str:
    host = _flaresolverr_host_key(url)
    if flaresolverr_host_in_cooldown(url):
        raise _flaresolverr_cooldown_error(host)
    base_url = flaresolverr_url()
    if not flaresolverr_ready(base_url):
        raise RuntimeError(f"FlareSolverr unavailable at {base_url}")
    session = apkmirror_session()
    solver_timeout = max(timeout, _FLARESOLVERR_MIN_TIMEOUT)
    last_error: RuntimeError | None = None
    # One FlareSolverr browser session cannot serve two requests at once, and
    # serializing the whole solve stops other workers from each paying the
    # timeout after a host starts failing. The cooldown recorded below is then
    # visible to the next worker before it sends a request.
    with _FLARESOLVERR_LOCK:
        if flaresolverr_host_in_cooldown(url):
            raise _flaresolverr_cooldown_error(host)
        for attempt in range(_FLARESOLVERR_ATTEMPTS):
            payload = {
                "cmd": "request.get",
                "url": url,
                "maxTimeout": int(solver_timeout * 1000),
                "session": FLARESOLVERR_SESSION,
            }
            # Seed at most once per run, whatever the outcome: replaying the
            # cached jar after a failed solve would poison every later
            # attempt and every remaining app.
            seed = session.seed_cookies() if attempt == 0 else []
            if seed:
                payload["cookies"] = seed
            session.mark_seeded()
            session.mark_used()
            try:
                data = flaresolverr_post(payload, solver_timeout)
            except RuntimeError as error:
                data = None
                last_error = error
                if attempt + 1 < _FLARESOLVERR_ATTEMPTS and _session_dead(str(error)):
                    # The browser behind the session died; recreate the
                    # session so the retry does not reuse the corpse (older
                    # FlareSolverr versions do not auto-create named ones).
                    _destroy_flaresolverr_session()
                    try:
                        flaresolverr_post(
                            {
                                "cmd": "sessions.create",
                                "session": FLARESOLVERR_SESSION,
                            },
                            30.0,
                        )
                    except RuntimeError:
                        pass
            if data is None:
                if attempt + 1 < _FLARESOLVERR_ATTEMPTS:
                    time.sleep(_FLARESOLVERR_RETRY_DELAY * (attempt + 1))
                    continue
                break
            if data.get("status") != "ok":
                message = str(data.get("message") or "FlareSolverr returned an error")
                last_error = RuntimeError(message[:300])
                if attempt + 1 < _FLARESOLVERR_ATTEMPTS:
                    time.sleep(_FLARESOLVERR_RETRY_DELAY * (attempt + 1))
                    continue
                break
            solution = data.get("solution") or {}
            session.update(solution)
            html = str(solution.get("response") or "")
            if not html:
                _record_flaresolverr_host_failure(url)
                raise RuntimeError("FlareSolverr returned an empty page")
            if _CF_CHALLENGE_RE.search(html):
                _record_flaresolverr_host_failure(url)
                raise RuntimeError("Cloudflare challenge was not solved")
            _clear_flaresolverr_host_failure(url)
            return html
        _record_flaresolverr_host_failure(url)
    raise last_error or RuntimeError("FlareSolverr returned an error")


def close_flaresolverr_session() -> None:
    session = _APKMIRROR_SESSION
    if session is None or not session.used:
        return
    # Take the same lock as solve_with_flaresolverr so destroying the
    # session can never race a request still using its browser.
    with _FLARESOLVERR_LOCK:
        if not session.used:
            return
        session.mark_closed()
        _destroy_flaresolverr_session()


def apkmirror_fetch(url: str, timeout: float) -> str:
    """Direct request using the cookies and User-Agent FlareSolverr solved with."""
    session = apkmirror_session()
    headers = session.request_headers()
    cookie = session.cookie_header(url)
    if cookie:
        headers["Cookie"] = cookie
    html = fetch(url, headers, timeout, attempts=1)
    if _CF_CHALLENGE_RE.search(html):
        raise RuntimeError("Cloudflare challenge")
    return html


def apkmirror_get(url: str, timeout: float) -> str:
    """Read an APKMirror page directly when cached cookies cover it, else solve."""
    if apkmirror_session().cookie_header(url):
        try:
            return apkmirror_fetch(url, timeout)
        except RuntimeError:
            pass
    return solve_with_flaresolverr(url, timeout)


def parse_apkmirror_search(html: str) -> list[dict[str, str]]:
    rows: list[dict[str, str]] = []
    for block in _APKMIRROR_ROW_SPLIT_RE.split(html)[1:]:
        title_match = _APKMIRROR_TITLE_RE.search(block)
        link_match = _APKMIRROR_LINK_RE.search(block)
        if not title_match or not link_match:
            continue
        title = html_lib.unescape(_TAG_RE.sub("", title_match.group(1))).strip()
        # The icon goes through ap_resize.php?src=<percent-encoded URL> on newer
        # rows, so decode first to recover the "<hash>_<package>.png" filename.
        icon_block = urllib.parse.unquote(block[:3000])
        icon_match = _APKMIRROR_ICON_RE.search(icon_block)
        developer_match = _APKMIRROR_DEVELOPER_RE.search(block)
        developer = ""
        if developer_match:
            developer = html_lib.unescape(
                _TAG_RE.sub("", developer_match.group(1))
            ).strip()
            if developer.lower().startswith("by "):
                developer = developer[3:].strip()
        rows.append(
            {
                "title": title,
                "link": link_match.group(1),
                "package": icon_match.group(1) if icon_match else "",
                "developer": developer,
            }
        )
    return rows


def _normalized_name(value: str) -> str:
    return re.sub(r"[^a-z0-9]+", "", value.lower())


def select_apkmirror_app(rows: list[dict[str, str]], app: App) -> str:
    """Pick the listing row that belongs to app, preferring package identity."""
    target_package = app.package.lower()
    target_name = _normalized_name(app.name)
    best: tuple[int, int, str] | None = None
    for row in rows:
        title = row["title"]
        if _APKMIRROR_SKIP_RE.search(title):
            continue
        icon_package = row.get("package", "").lower()
        if icon_package:
            if icon_package != target_package:
                continue
            rank = 0
        elif target_name and _normalized_name(title).startswith(target_name):
            rank = 1
        elif target_name and _normalized_name(row.get("developer", "")) == target_name:
            # Some older uploads have a hashed icon URL with no package in the
            # filename, and the listing title differs from the bundle name
            # (e.g. "Shopee: Mua Sắm Online" by "Shopee VN"). The developer link
            # still carries the bundle's display name.
            rank = 2
        else:
            continue
        candidate = (rank, len(row["link"]), row["link"])
        if best is None or candidate < best:
            best = candidate
    return best[2] if best else ""


def parse_apkmirror_feed(html: str) -> str:
    for item in _APKMIRROR_FEED_ITEM_RE.findall(html):
        title_match = _APKMIRROR_FEED_TITLE_RE.search(item)
        if not title_match:
            continue
        title = html_lib.unescape(title_match.group(1)).strip()
        if _APKMIRROR_SKIP_RE.search(title):
            continue
        title = title.split(" by ", 1)[0].strip()
        version_match = _TRAILING_VERSION_RE.search(title)
        if version_match:
            return version_match.group(1)
    return ""


def parse_apkmirror_page(html: str) -> str:
    for match in _APKMIRROR_TITLE_RE.finditer(html):
        title = html_lib.unescape(_TAG_RE.sub("", match.group(1))).strip()
        if _APKMIRROR_SKIP_RE.search(title):
            continue
        version_match = _TRAILING_VERSION_RE.search(title)
        if version_match:
            return version_match.group(1)
    return ""


def _apkmirror_feed_version(path: str, timeout: float) -> str:
    """Read an app's latest release version from its RSS feed.

    The feed answers plain HTTP even when the app page and search endpoint are
    Cloudflare-challenged. If the feed itself is challenged, try the shared
    FlareSolverr session, which is skipped while apkmirror.com is cooling down
    after a failed solve.
    """
    url = f"{APKMIRROR_BASE}/apk/{path.strip('/')}/feed/"
    try:
        html = apkmirror_fetch(url, timeout)
    except RuntimeError as error:
        # A missing listing will not become available through a browser solve.
        if "404" in str(error) or "410" in str(error):
            return ""
        html = apkmirror_get(url, timeout)
    return parse_apkmirror_feed(html)


def latest_on_apkmirror(app: App, timeout: float) -> str:
    errors: list[str] = []
    for path in APKMIRROR_APP_PATHS.get(app.package, ()):
        try:
            version = _apkmirror_feed_version(path, timeout)
        except RuntimeError as error:
            errors.append(str(error))
            continue
        if version:
            return version
    link = ""
    queries = [app.package]
    if app.name and app.name != app.package:
        queries.append(app.name)
    for query in queries:
        url = APKMIRROR_SEARCH_URL.format(query=urllib.parse.quote(query))
        try:
            # Search URLs are challenged for direct requests. Skip the browser
            # solver here so an unknown slug fails fast instead of paying a
            # solve timeout for every query.
            rows = parse_apkmirror_search(apkmirror_fetch(url, timeout))
        except RuntimeError as error:
            errors.append(str(error))
            continue
        link = select_apkmirror_app(rows, app)
        if link:
            break
    if not link:
        detail = ""
        if errors:
            detail = ": " + "; ".join(dict.fromkeys(errors))
            detail = detail[:300]
        raise RuntimeError(f"no matching app listing{detail}")
    path = link.strip("/")
    if path.startswith("apk/"):
        path = path[4:]
    version = ""
    try:
        version = _apkmirror_feed_version(path, timeout)
    except RuntimeError as error:
        errors.append(str(error))
        version = ""
    if version:
        return version
    page = apkmirror_get(APKMIRROR_BASE + link, timeout)
    version = parse_apkmirror_page(page)
    if not version:
        raise RuntimeError("listing has no release version")
    return version


def latest_on_apkpure(app: App, timeout: float) -> str:
    query = urllib.parse.urlencode({"package_name": app.package, "hl": "en"})
    payload = json.loads(fetch(f"{APKPURE_URL}?{query}", APKPURE_HEADERS, timeout))
    if str(payload.get("retcode")) not in ("0", "None"):
        raise RuntimeError(str(payload.get("errmsg") or "APKPure returned an error"))
    versions = [
        str(entry.get("version_name") or "").strip()
        for entry in payload.get("version_list") or []
    ]
    versions = [version for version in versions if version]
    if not versions:
        raise RuntimeError("APKPure returned no versions")
    return newest(versions)


SOURCES = (
    ("play", latest_on_play),
    ("apkcube", latest_on_apkcube),
    ("apkmirror", latest_on_apkmirror),
    ("apkpure", latest_on_apkpure),
)


@dataclass
class AppResult:
    app: App
    versions: dict[str, str] = field(default_factory=dict)
    errors: dict[str, str] = field(default_factory=dict)

    @property
    def latest(self) -> str | None:
        if not self.versions:
            return None
        return newest(list(self.versions.values()))

    @property
    def source(self) -> str:
        latest = self.latest
        if not latest:
            return ""
        return ", ".join(
            name for name, version in self.versions.items() if compare_versions(version, latest) == 0
        )

    @property
    def error(self) -> str:
        return "; ".join(f"{name}: {message}" for name, message in self.errors.items())

    @property
    def status(self) -> str:
        if not self.latest:
            return STATUS_UNKNOWN
        if not self.app.supported:
            return STATUS_ANY
        return (
            STATUS_UPDATE
            if compare_versions(self.latest, self.app.latest_supported) > 0
            else STATUS_CURRENT
        )


def check_app(app: App, timeout: float) -> AppResult:
    versions: dict[str, str] = {}
    errors: dict[str, str] = {}
    for source, lookup in SOURCES:
        try:
            versions[source] = lookup(app, timeout)
        except Exception as error:  # one dead source must not stop the run
            errors[source] = str(error) or type(error).__name__
    return AppResult(app=app, versions=versions, errors=errors)


def check_all(apps: list[App], timeout: float, jobs: int) -> list[AppResult]:
    total = len(apps)
    workers = max(1, min(jobs, total)) if total else 1
    results: dict[str, AppResult] = {}
    with ThreadPoolExecutor(max_workers=workers) as executor:
        futures = {executor.submit(check_app, app, timeout): app for app in apps}
        for future in as_completed(futures):
            app = futures[future]
            result = future.result()
            results[app.package] = result
            print(
                f"[{len(results)}/{total}] {app.name} ({app.package}): {result.status}",
                flush=True,
            )
            if result.versions:
                sources = ", ".join(
                    f"{name} {version}" for name, version in result.versions.items()
                )
                print(f"    {sources}", flush=True)
            if result.errors:
                print(f"    errors: {result.error}", flush=True)
    return [results[app.package] for app in apps]


# ---------------------------------------------------------------------------
# Rendering
# ---------------------------------------------------------------------------
def supported_label(app: App) -> str:
    return ", ".join(app.supported) if app.supported else "any"


def sources_label(result: AppResult) -> str:
    if not result.versions:
        return "unavailable"
    return ", ".join(
        f"{name} {version}" for name, version in result.versions.items()
    )


def results_table(results: list[AppResult]) -> str:
    rows = [
        "| App | Package | Supported | Latest | Sources |",
        "| --- | --- | --- | --- | --- |",
    ]
    for result in results:
        rows.append(
            f"| {result.app.name} | `{result.app.package}` | {supported_label(result.app)} "
            f"| {result.latest or '—'} | {sources_label(result)} |"
        )
    return "\n".join(rows)


def render_summary(results: list[AppResult], bundle_version: str, generated: str) -> str:
    updates = [r for r in results if r.status == STATUS_UPDATE]
    unknown = [r for r in results if r.status == STATUS_UNKNOWN]
    lines = [
        f"## App version check — bundle {bundle_version or 'unknown'}",
        "",
        f"{len(updates)} of {len(results)} supported apps have a newer upstream version.",
        "",
    ]
    if updates:
        lines += [results_table(updates), ""]
    else:
        lines += ["Every supported app is at its newest published version.", ""]
    if unknown:
        lines += [
            "### Could not be checked",
            "",
            *[f"- {r.app.name} (`{r.app.package}`) — {r.error}" for r in unknown],
            "",
        ]
    lines.append(f"<sub>Checked {generated}.</sub>")
    return "\n".join(lines)


def app_marker(package: str) -> str:
    return f"{APP_MARKER_PREFIX}{package} -->"


def issue_title(result: AppResult) -> str:
    supported = result.app.latest_supported or "any"
    return f"App update available: {result.app.name} {supported} → {result.latest}"


def render_app_issue_body(
    result: AppResult,
    bundle_version: str,
    generated: str,
    run_url: str,
) -> str:
    lines = [
        app_marker(result.app.package),
        f"## {result.app.name} — new upstream version",
        "",
        f"Patch bundle **{bundle_version or 'unknown'}** supports "
        f"**{supported_label(result.app)}** for `{result.app.package}`. The stores "
        "report a newer version, so the patches have not been checked against it yet.",
        "",
        results_table([result]),
        "",
        "Supporting a newer version means re-checking every patch against the new APK; "
        "it is not guaranteed and has no timeline.",
    ]
    if result.errors:
        lines += [
            "",
            "<details><summary>Some sources could not be read</summary>",
            "",
            *[f"- {name}: {message}" for name, message in result.errors.items()],
            "",
            "</details>",
        ]
    footer = f"Updated {generated}"
    if run_url:
        footer += f" · [workflow run]({run_url})"
    footer += f" · refreshed every 6 hours by `.github/workflows/{WORKFLOW_FILE}`"
    lines += ["", f"<sub>{footer}</sub>"]
    return "\n".join(lines)


_TABLE_ROW_RE = re.compile(
    r"^\|\s*[^|]+\s*\|\s*`([^`]+)`\s*\|([^|]*)\|([^|]*)\|([^|]*)\|",
    re.MULTILINE,
)


def parse_previous_latest(body: str) -> dict[str, str]:
    """Map package -> latest version from an earlier report body."""
    previous: dict[str, str] = {}
    for match in _TABLE_ROW_RE.finditer(body or ""):
        package = match.group(1).strip()
        latest = match.group(3).strip()
        if latest and latest != "—":
            previous[package] = latest
    return previous


# ---------------------------------------------------------------------------
# Reporting side effects
# ---------------------------------------------------------------------------
def gh_env() -> dict[str, str]:
    env = os.environ.copy()
    if not env.get("GH_TOKEN") and env.get("GITHUB_TOKEN"):
        env["GH_TOKEN"] = env["GITHUB_TOKEN"]
    return env


def gh(*args: str) -> subprocess.CompletedProcess[str]:
    return subprocess.run(
        ["gh", *args],
        capture_output=True,
        text=True,
        env=gh_env(),
        check=False,
    )


def find_report_issues() -> tuple[dict[str, dict], list[dict]] | None:
    """Return open per-app issues by package and legacy tracking issues, or None on failure."""
    listed = gh(
        "issue", "list",
        "--state", "open",
        "--limit", "500",
        "--json", "number,body,title,url",
    )
    if listed.returncode != 0:
        print(f"gh issue list failed: {listed.stderr.strip()}", file=sys.stderr)
        return None
    issues: dict[str, dict] = {}
    legacy: list[dict] = []
    for issue in json.loads(listed.stdout or "[]"):
        body = issue.get("body") or ""
        match = APP_MARKER_RE.search(body)
        if match:
            issues.setdefault(match.group(1), issue)
        elif REPORT_MARKER in body:
            legacy.append(issue)
    return issues, legacy


def ensure_label() -> None:
    created = gh(
        "label", "create", REPORT_LABEL,
        "--force",
        "--color", "0e8a16",
        "--description", "Automated upstream app version report",
    )
    if created.returncode != 0:
        print(f"Could not ensure label {REPORT_LABEL}: {created.stderr.strip()}", file=sys.stderr)


def write_temp(text: str) -> str:
    handle = tempfile.NamedTemporaryFile("w", suffix=".md", delete=False, encoding="utf-8")
    with handle:
        handle.write(text)
    return handle.name


def publish_issues(
    results: list[AppResult],
    bundle_version: str,
    generated: str,
    run_url: str,
    issues: dict[str, dict],
    legacy: list[dict],
) -> None:
    updates = [r for r in results if r.status == STATUS_UPDATE]
    checked = {result.app.package: result for result in results}
    previous = {
        package: parse_previous_latest(issue.get("body") or "").get(package, "")
        for package, issue in issues.items()
    }
    label_ready = False

    for result in updates:
        package = result.app.package
        # A lagging mirror may be the only store responding today. Keep the
        # highest reported version until the bundle catches up.
        old = previous.get(package)
        if old and compare_versions(result.latest, old) < 0:
            continue
        body_file = write_temp(
            render_app_issue_body(result, bundle_version, generated, run_url)
        )
        title = issue_title(result)
        issue = issues.get(package)
        if issue is None:
            if not label_ready:
                ensure_label()
                label_ready = True
            created = gh(
                "issue", "create",
                "--title", title,
                "--body-file", body_file,
                "--label", REPORT_LABEL,
            )
            if created.returncode != 0:
                print(
                    f"gh issue create failed for {package}: {created.stderr.strip()}",
                    file=sys.stderr,
                )
            else:
                print(f"Opened issue for {result.app.name}: {created.stdout.strip()}")
            continue

        edited = gh(
            "issue", "edit", str(issue["number"]),
            "--title", title,
            "--body-file", body_file,
        )
        if edited.returncode != 0:
            print(
                f"gh issue edit failed for {package}: {edited.stderr.strip()}",
                file=sys.stderr,
            )
            continue
        print(f"Updated issue #{issue['number']} for {result.app.name}.")
        if not old or compare_versions(result.latest, old) > 0:
            comment_file = write_temp(
                f"Newer upstream version reported: "
                f"{old or 'unknown'} → **{result.latest}** ({generated})."
            )
            gh(
                "issue", "comment", str(issue["number"]),
                "--body-file", comment_file,
            )

    for package, issue in issues.items():
        result = checked.get(package)
        if result is None or result.status in (STATUS_UPDATE, STATUS_UNKNOWN):
            continue
        if result.app.supported and previous[package] and compare_versions(
            result.app.latest_supported, previous[package]
        ) < 0:
            continue
        closed = gh(
            "issue", "close", str(issue["number"]),
            "--comment",
            f"{result.app.name} no longer reports a newer upstream version ({generated}).",
        )
        if closed.returncode == 0:
            print(f"Closed issue #{issue['number']} for {result.app.name}.")
        else:
            print(
                f"gh issue close failed for {package}: {closed.stderr.strip()}",
                file=sys.stderr,
            )

    for issue in legacy:
        closed = gh(
            "issue", "close", str(issue["number"]),
            "--comment",
            f"Version reports now use one issue per app; see issues labelled "
            f"`{REPORT_LABEL}` ({generated}).",
        )
        if closed.returncode == 0:
            print(f"Closed legacy tracking issue #{issue['number']}.")
        else:
            print(
                f"gh issue close failed for legacy issue: {closed.stderr.strip()}",
                file=sys.stderr,
            )


def notify_discord(
    webhook: str,
    results: list[AppResult],
    bundle_version: str,
    previous: dict[str, str],
) -> None:
    appeared = [
        result
        for result in results
        if result.status == STATUS_UPDATE and (
            not previous.get(result.app.package)
            or compare_versions(result.latest, previous[result.app.package]) > 0
        )
    ]
    if not appeared:
        return
    description = "\n".join(
        f"**{r.app.name}** — `{r.app.latest_supported or 'any'}` → **{r.latest}**"
        for r in appeared[:20]
    )[:3900]
    payload = {
        "embeds": [
            {
                "title": f"{REPORT_TITLE} ({len(appeared)})",
                "description": description,
                "color": 0x2EA44F,
                "footer": {"text": f"morphe-app-patches {bundle_version or 'unknown'}"},
            }
        ]
    }
    request = urllib.request.Request(
        webhook,
        data=json.dumps(payload).encode("utf-8"),
        headers={
            "Content-Type": "application/json",
            "User-Agent": BROWSER_HEADERS["User-Agent"],
        },
        method="POST",
    )
    try:
        with urllib.request.urlopen(request, timeout=20) as response:
            response.read()
        print("Posted to Discord.")
    except Exception as error:
        print(f"Discord webhook failed: {error}", file=sys.stderr)


# ---------------------------------------------------------------------------
# Entry point
# ---------------------------------------------------------------------------
def parse_args(argv: list[str]) -> argparse.Namespace:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--patches-list", type=Path, default=DEFAULT_PATCHES_LIST)
    parser.add_argument("--json-out", type=Path, default=DEFAULT_JSON_OUT)
    parser.add_argument(
        "--packages",
        default="",
        help="Comma separated package names to check (default: every supported app)",
    )
    parser.add_argument("--timeout", type=float, default=30.0, help="Per-request timeout in seconds")
    parser.add_argument("--jobs", type=int, default=4, help="Apps checked concurrently (default: 4)")
    parser.add_argument("--dry-run", action="store_true", help="Do not touch issues or webhooks")
    parser.add_argument("--no-issue", action="store_true", help="Skip creating or updating issues")
    parser.add_argument("--no-discord", action="store_true", help="Skip the Discord webhook")
    return parser.parse_args(argv)


def main(argv: list[str]) -> int:
    args = parse_args(argv)
    if not args.patches_list.exists():
        print(
            f"Missing {args.patches_list}; run ./gradlew :patches:generatePatchesList first.",
            file=sys.stderr,
        )
        return 1

    apps, bundle_version = load_apps(args.patches_list)
    wanted = {name.strip() for name in args.packages.split(",") if name.strip()}
    if wanted:
        apps = [app for app in apps if app.package in wanted]
        for package in sorted(wanted - {app.package for app in apps}):
            print(f"Not a supported package: {package}", file=sys.stderr)
    if not apps:
        print("No apps to check.", file=sys.stderr)
        return 1

    generated = datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M UTC")
    results = check_all(apps, args.timeout, args.jobs)

    report = {
        "generated_at": datetime.now(timezone.utc).isoformat(timespec="seconds"),
        "bundle_version": bundle_version,
        "counts": {
            status: sum(1 for result in results if result.status == status)
            for status in (STATUS_UPDATE, STATUS_CURRENT, STATUS_ANY, STATUS_UNKNOWN)
        },
        "apps": [
            {
                "name": result.app.name,
                "package": result.app.package,
                "supported": list(result.app.supported),
                "latest": result.latest,
                "source": result.source,
                "status": result.status,
                "versions": result.versions,
                "errors": result.errors,
            }
            for result in results
        ],
    }
    args.json_out.parent.mkdir(parents=True, exist_ok=True)
    args.json_out.write_text(
        json.dumps(report, indent=2, ensure_ascii=False) + "\n", encoding="utf-8"
    )

    summary = render_summary(results, bundle_version, generated)
    print()
    print(summary)
    summary_path = os.environ.get("GITHUB_STEP_SUMMARY")
    if summary_path:
        with open(summary_path, "a", encoding="utf-8") as handle:
            handle.write(summary + "\n")

    run_url = ""
    server = os.environ.get("GITHUB_SERVER_URL")
    repository = os.environ.get("GITHUB_REPOSITORY")
    run_id = os.environ.get("GITHUB_RUN_ID")
    if server and repository and run_id:
        run_url = f"{server}/{repository}/actions/runs/{run_id}"

    if args.dry_run:
        updates = [result for result in results if result.status == STATUS_UPDATE]
        print()
        if not updates:
            print("No app has a newer upstream version.")
        for result in updates:
            print(render_app_issue_body(result, bundle_version, generated, run_url))
            print()
        close_flaresolverr_session()
        return 0

    lookup = find_report_issues()
    if lookup is None:
        print(
            "Skipping issue updates and Discord notification because existing issues could not be listed.",
            file=sys.stderr,
        )
        close_flaresolverr_session()
        return 0

    issues, legacy = lookup
    previous = {
        package: parse_previous_latest(issue.get("body") or "").get(package, "")
        for package, issue in issues.items()
    }

    if not args.no_issue:
        publish_issues(results, bundle_version, generated, run_url, issues, legacy)

    webhook = os.environ.get("DISCORD_WEBHOOK_URL", "").strip()
    if webhook and not args.no_discord:
        notify_discord(webhook, results, bundle_version, previous)

    close_flaresolverr_session()
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
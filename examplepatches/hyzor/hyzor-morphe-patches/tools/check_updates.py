#!/usr/bin/env python3
"""Check the supported apps for newer versions than the ones pinned in Constants.kt.

The supported version, package name and display name are read from each app's
`patches/.../<app>/shared/Constants.kt`, so there is no second version list to keep
in sync. Release listings are then queried on:

  APKMirror   RSS feed: beta tags, release dates and release links
  APKPure     app page: latest published version and date
  Uptodown    app page: latest published version and date

APKMirror and Uptodown need a per-app slug (see LISTINGS below). APKPure resolves
the page from the package name alone. Every source is optional: a blocked or
missing listing is reported and the other sources still answer for that app.

Source results are cached in `.tmp/_shared/check_updates-cache.json` for a short time
(default 120 minutes) because the mirrors rate-limit. The table itself is recomputed
from the current `Constants.kt` on every run, so an entry disappears as soon as its
target version is bumped. Use `--refresh` (or `--max-age 0`) to force a live check.

Usage:
    python3 tools/check_updates.py [--updates-only] [--verbose]
                                   [--refresh] [--max-age MINUTES]

Exit codes:
    0  every app was checked on at least one source
    1  at least one app could not be checked on any source
    2  usage error
"""

import argparse
import concurrent.futures
import email.utils
import html
import json
import re
import sys
import threading
import time
import urllib.error
import urllib.parse
import urllib.request
from dataclasses import dataclass, field
from datetime import datetime, timezone
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PATCHES_ROOT = ROOT / "patches" / "src" / "main" / "kotlin" / "dev" / "hyzor" / "patches"
USER_AGENT = (
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 "
    "(KHTML, like Gecko) Chrome/126.0 Safari/537.36"
)
REQUEST_TIMEOUT = 20

# Minimum gap between requests to the same host, in seconds. The mirrors rate-limit,
# so requests are paced per host even when the app-level work runs concurrently.
HOST_DELAYS = (
    ("apkmirror.com", 1.5),
    ("apkpure.com", 0.5),
    ("uptodown.com", 0.5),
    ("uptodown.app", 0.5),
)
DEFAULT_HOST_DELAY = 0.4
CACHE_PATH = ROOT / ".tmp" / "_shared" / "check_updates-cache.json"
CACHE_SCHEMA = 2
DEFAULT_MAX_AGE_MINUTES = 120
GITHUB_REPOS = {"projectivy": "spocky/miproja1"}


@dataclass(frozen=True)
class Listing:
    apkmirror: str | None = None
    uptodown: str | None = None


# Slugs for the two sources that need them, keyed by the Kotlin package folder name.
# APKPure is resolved from the package name (https://apkpure.com/x/<package> redirects
# to the canonical app page). Add the new app's slugs here when an app is added; leave
# a field unset when that source has no usable listing for it.
LISTINGS = {
    # atvTools: APKPure only; it resolves from the package name.
    "atvtools": Listing(),
    # calm: APKPure only. APKMirror's Calm developer pages sit behind a Cloudflare
    # challenge (HTTP 403 for every path under calm-com/ and calm-com-inc/), and
    # Uptodown does not list com.calm.android.
    "calm": Listing(),
    "chesscom": Listing(
        apkmirror="chess-com/chess-play-learn",
        uptodown="chess-play-and-learn",
    ),
    "duolingo": Listing(
        apkmirror="duolingo/duolingo-duolingo",
        uptodown="duolingo",
    ),
    "foldersync": Listing(
        apkmirror="tacit-dynamics/foldersync",
        uptodown="foldersync-lite",
    ),
    "imdb": Listing(
        apkmirror="imdb/imdb-imdb",
    ),
    "notesnook": Listing(
        apkmirror="streetwriters-private-limited/notesnook-private-notes-app",
        uptodown="notesnook-secure-private-notes",
    ),
    "nova": Listing(
        apkmirror="instabridge-sweden-ab/nova-launcher",
        uptodown="nova-launcher",
    ),
    "nytgames": Listing(
        apkmirror="the-new-york-times-company/nytimes-crossword",
        uptodown="nytimes-crossword",
    ),
    "nzb360": Listing(
        apkmirror="kevin-foreman/nzb360",
        uptodown="nzb360",
    ),
    "oneweather": Listing(
        apkmirror="onelouder-apps/1weatherwidget-forecast-radar",
        uptodown="1weather",
    ),
    "projectivy": Listing(
        apkmirror="spocky/projectivy-launcher-android-tv",
        uptodown="projectivy-launcher",
    ),
    "sleep": Listing(
        apkmirror="urbandroid-team/sleep-as-android-sleep-cycle-tracker-smart-alarm",
        uptodown="sleep-as-android",
    ),
    "snorelab": Listing(
        apkmirror="reviva-softworks-ltd/snorelab-record-your-snoring",
        uptodown="snorelab-record-your-snoring",
    ),
    "solidexplorer": Listing(
        apkmirror="neatbytes/solid-explorer-file-manager",
        uptodown="solid-explorer-file-manager",
    ),
    "sparkle": Listing(
        apkmirror="hede-konsulttjanst-ab/sparkle-tv-iptv-player",
    ),
    "symfonium": Listing(
        apkmirror="tolriq/symfonium-music-player-cast-android-tv",
    ),
    "trakt": Listing(
        apkmirror="trakt/trakt",
        uptodown="trakt",
    ),
    "yahoofinance": Listing(
        apkmirror="yahoo/finance",
    ),
}


@dataclass(frozen=True)
class App:
    folder: str
    name: str
    package: str
    targets: tuple[str, ...]
    min_sdk: int | None = None

    @property
    def version(self) -> str:
        newest = self.targets[0]
        for target in self.targets[1:]:
            if compare_versions(target, newest) > 0:
                newest = target
        return newest

    @property
    def supported_label(self) -> str:
        return " / ".join(self.targets) if len(self.targets) > 1 else self.targets[0]


@dataclass(frozen=True)
class Release:
    source: str
    version: str
    beta: bool
    date: str | None
    url: str


@dataclass
class AppCheck:
    app: App
    releases: list[Release] = field(default_factory=list)
    errors: list[tuple[str, str]] = field(default_factory=list)


# ---------------------------------------------------------------------------
# Constants.kt parsing


def strip_comments(text: str) -> str:
    text = re.sub(r"/\*.*?\*/", "", text, flags=re.S)
    return re.sub(r"(?m)//.*$", "", text)


def parse_constants(path: Path) -> App:
    code = strip_comments(path.read_text(encoding="utf-8"))
    folder = path.parent.parent.name

    consts = dict(
        re.findall(r'\b(?:const\s+)?val\s+(\w+)\s*=\s*"((?:[^"\\]|\\.)*)"', code)
    )

    name_match = re.search(r'\bname\s*=\s*"([^"]+)"', code)
    name = name_match.group(1) if name_match else folder

    package_match = re.search(r'\bpackageName\s*=\s*(?:"([^"]+)"|(\w+))', code)
    if not package_match:
        raise ValueError(f"{path}: packageName not found")
    package = package_match.group(1) or consts.get(package_match.group(2), "")
    if not package:
        raise ValueError(f"{path}: cannot resolve packageName {package_match.group(2)}")

    versions: list[str] = []
    min_sdks: set[int] = set()
    target_re = re.compile(
        r'\bAppTarget\(((?:[^()"\']|"(?:[^"\\]|\\.)*"|\'(?:[^\'\\]|\\.)*\')*)\)',
        flags=re.S,
    )
    for target in target_re.finditer(code):
        body = target.group(1)
        version_match = re.search(r'\bversion\s*=\s*(?:"([^"]+)"|(\w+))', body)
        if not version_match:
            continue
        version = version_match.group(1) or consts.get(version_match.group(2), "")
        if not version:
            raise ValueError(
                f"{path}: cannot resolve AppTarget version {version_match.group(2)}"
            )
        if version not in versions:
            versions.append(version)
        min_sdk_match = re.search(r"\bminSdk\s*=\s*(\d+)", body)
        if min_sdk_match:
            min_sdks.add(int(min_sdk_match.group(1)))

    if not versions:
        raise ValueError(f"{path}: no AppTarget(version = ...) found")

    min_sdk = next(iter(min_sdks)) if len(min_sdks) == 1 else None
    return App(
        folder=folder,
        name=name,
        package=package,
        targets=tuple(versions),
        min_sdk=min_sdk,
    )


def discover_apps() -> list[App]:
    paths = sorted(PATCHES_ROOT.glob("*/shared/Constants.kt"))
    if not paths:
        raise ValueError(f"no Constants.kt files under {PATCHES_ROOT}")
    apps = [parse_constants(path) for path in paths]
    return sorted(apps, key=lambda app: app.name.casefold())


# ---------------------------------------------------------------------------
# Version comparison


PRERELEASE_RANK = {
    "dev": 0,
    "alpha": 1,
    "a": 1,
    "beta": 2,
    "b": 2,
    "pre": 3,
    "preview": 3,
    "rc": 4,
}


def split_version(version: str) -> tuple[tuple[int, ...], tuple[int, str, int]]:
    """Return a comparable, grouping key for a version string.

    Trailing zero components are dropped so `1.0` and `1.0.0` share a group. A
    parenthesised Nova marketing version (`90700 (9.0.7)`) compares by `9.0.7`.
    Recognised prerelease suffixes sort before the corresponding final release, and
    their numeric qualifier stays out of the core version tuple.
    """
    text = version.strip().casefold()
    nova = re.fullmatch(r"\d+\s*\((\d+(?:\.\d+)+)\)", text)
    if nova:
        text = nova.group(1)
    core_match = re.match(r"^([0-9]+(?:\.[0-9]+)*)", text)
    if not core_match:
        return (), (2, text, 0)
    numbers = tuple(int(part) for part in core_match.group(1).split("."))
    while len(numbers) > 1 and numbers[-1] == 0:
        numbers = numbers[:-1]
    rest = text[core_match.end() :].strip(" ._-")
    if not rest:
        return numbers, (1, "", 0)
    pre_match = re.fullmatch(r"(dev|alpha|a|beta|b|preview|pre|rc)(\d*)", rest)
    if pre_match:
        rank = PRERELEASE_RANK[pre_match.group(1)]
        number = int(pre_match.group(2) or 0)
        return numbers, (0, rank, number)
    return numbers, (2, rest, 0)


def compare_versions(left: str, right: str) -> int:
    left_key = split_version(left)
    right_key = split_version(right)
    if left_key == right_key:
        return 0
    return -1 if left_key < right_key else 1


# ---------------------------------------------------------------------------
# Network


class SourceError(Exception):
    pass


class _HostPacer:
    def __init__(self) -> None:
        self._lock = threading.Lock()
        self._next: dict[str, float] = {}

    @staticmethod
    def _delay(host: str) -> float:
        for suffix, delay in HOST_DELAYS:
            if host == suffix or host.endswith("." + suffix):
                return delay
        return DEFAULT_HOST_DELAY

    def wait(self, url: str) -> None:
        host = urllib.parse.urlsplit(url).hostname or ""
        delay = self._delay(host)
        with self._lock:
            now = time.monotonic()
            slot = self._next.get(host, 0.0)
            wait = max(0.0, slot - now)
            self._next[host] = max(now, slot) + delay
        if wait:
            time.sleep(wait)


_PACER = _HostPacer()


def fetch(url: str) -> tuple[str, str]:
    """Return (body, final_url). Paces requests per host and retries transient failures."""
    last_error: Exception | None = None
    for attempt in range(3):
        _PACER.wait(url)
        request = urllib.request.Request(
            url,
            headers={
                "User-Agent": USER_AGENT,
                "Accept-Language": "en-US,en;q=0.9",
            },
        )
        try:
            with urllib.request.urlopen(request, timeout=REQUEST_TIMEOUT) as response:
                body = response.read()
                charset = response.headers.get_content_charset() or "utf-8"
                try:
                    return body.decode(charset, errors="replace"), response.geturl()
                except LookupError as error:
                    raise SourceError(f"unknown response charset {charset!r}") from error
        except urllib.error.HTTPError as error:
            if error.code in (429, 500, 502, 503, 504) and attempt < 2:
                last_error = error
                retry_after = error.headers.get("Retry-After")
                delay = 3.0 * (attempt + 1)
                if retry_after and retry_after.isdigit():
                    delay = max(delay, min(float(retry_after), 15.0))
                time.sleep(delay)
                continue
            raise SourceError(f"HTTP {error.code}") from error
        except (urllib.error.URLError, TimeoutError, OSError) as error:
            last_error = error
            if attempt < 2:
                time.sleep(3.0 * (attempt + 1))
                continue
            raise SourceError(str(error)) from error
    raise SourceError(str(last_error))


# ---------------------------------------------------------------------------
# Source parsers


def parse_apkmirror_feed(body: str) -> list[Release]:
    import xml.etree.ElementTree as ET

    try:
        root = ET.fromstring(body)
    except ET.ParseError as error:
        raise SourceError(f"invalid RSS: {error}") from error
    channel = root.find("channel")
    if channel is None:
        raise SourceError("RSS has no channel")

    channel_title = channel.findtext("title") or ""
    app_title_match = re.match(
        r"^Download (.+) APKs? for Android - APKMirror$", html.unescape(channel_title)
    )
    app_title = app_title_match.group(1) if app_title_match else ""

    releases: list[Release] = []
    byline = re.compile(r"\s+by\s+.*$")
    tail_version = re.compile(r"^(.*?)\s+(\d[\w.\-]*(?:\s*\([^)]*\))?(?:\s+TV)?)$")

    for item in channel.findall("item"):
        title = html.unescape((item.findtext("title") or "").strip())
        link = (item.findtext("link") or "").strip()
        if not title or not link:
            continue
        title = byline.sub("", title).strip()
        beta = False
        if title.endswith(" beta"):
            title = title[: -len(" beta")].rstrip()
            beta = True

        version = ""
        if app_title and title.startswith(app_title + " "):
            candidate = title[len(app_title) + 1 :]
            if candidate and candidate[0].isdigit():
                version = candidate
        if not version:
            match = tail_version.match(title)
            if not match:
                continue
            version = match.group(2)
        if not version:
            continue

        date = None
        pub_date = (item.findtext("pubDate") or "").strip()
        if pub_date:
            try:
                date = (
                    email.utils.parsedate_to_datetime(pub_date)
                    .astimezone(timezone.utc)
                    .date()
                    .isoformat()
                )
            except (TypeError, ValueError):
                date = None

        releases.append(
            Release(
                source="APKMirror",
                version=version.strip(),
                beta=beta,
                date=date,
                url=link,
            )
        )

    if not releases:
        raise SourceError("feed contained no parseable releases")
    return releases


def fetch_apkmirror(slug: str) -> list[Release]:
    url = f"https://www.apkmirror.com/apk/{slug}/feed/"
    body, _final = fetch(url)
    return parse_apkmirror_feed(body)


def apkpure_version_from_page(body: str) -> str | None:
    version_match = re.search(r'"versionName"\s*:\s*"([^"]+)"', body)
    if not version_match:
        return None
    return html.unescape(version_match.group(1).strip())


def fetch_apkpure(package: str) -> list[Release]:
    url = f"https://apkpure.com/x/{package}"
    body, final = fetch(url)
    if package not in body:
        raise SourceError("page does not mention the package name")
    version = apkpure_version_from_page(body)
    if not version:
        raise SourceError("versionName not found")
    date_match = re.search(r'"datePublished"\s*:\s*"(\d{4}-\d{2}-\d{2})"', body)
    return [
        Release(
            source="APKPure",
            version=version,
            beta=False,
            date=date_match.group(1) if date_match else None,
            url=final,
        )
    ]


def uptodown_page_url(slug: str) -> str:
    """The page for the latest build. An app's main page can be missing while this one still works."""
    return f"https://{slug}.en.uptodown.com/android/download"


def uptodown_version_from_page(body: str) -> str | None:
    version_match = re.search(r'"softwareVersion"\s*:\s*"([^"]+)"', body)
    if not version_match:
        version_match = re.search(r'<div class="version">\s*([^<]+?)\s*</div>', body)
    if not version_match:
        return None
    return html.unescape(version_match.group(1).strip())


def fetch_uptodown(slug: str, package: str) -> list[Release]:
    body, final = fetch(uptodown_page_url(slug))
    if package not in body:
        raise SourceError("page does not mention the package name")
    version = uptodown_version_from_page(body)
    if not version:
        raise SourceError("version not found")
    date_match = re.search(r'"datePublished"\s*:\s*"(\d+)"', body)
    date = None
    if date_match:
        try:
            date = (
                datetime.fromtimestamp(int(date_match.group(1)), timezone.utc)
                .date()
                .isoformat()
            )
        except (OverflowError, OSError, ValueError):
            date = None
    return [
        Release(
            source="Uptodown",
            version=version,
            beta=False,
            date=date,
            url=final,
        )
    ]


def fetch_github(repo: str) -> list[Release]:
    url = f"https://api.github.com/repos/{repo}/releases/latest"
    body, _final = fetch(url)
    try:
        payload = json.loads(body)
    except ValueError as error:
        raise SourceError(f"invalid GitHub release JSON: {error}") from error
    if not isinstance(payload, dict):
        raise SourceError("GitHub release response is not an object")
    tag = str(payload.get("tag_name") or "").lstrip("v")
    if not tag:
        raise SourceError("GitHub release has no tag_name")
    published = str(payload.get("published_at") or "")
    date = published[:10] if len(published) >= 10 else None
    page = str(payload.get("html_url") or f"https://github.com/{repo}/releases")
    return [Release(source="GitHub", version=tag, beta=False, date=date, url=page)]


# ---------------------------------------------------------------------------
# Cache
#
# Only raw source results are cached. The outdated table is still derived from the
# current Constants.kt on every run, so bumping a target removes that app from the
# table immediately even while the source snapshot is still within its TTL.


def format_age(seconds: float) -> str:
    seconds = max(0, int(seconds))
    if seconds < 60:
        return f"{seconds}s"
    minutes = seconds // 60
    if minutes < 60:
        return f"{minutes}m"
    hours, minutes = divmod(minutes, 60)
    return f"{hours}h {minutes}m" if minutes else f"{hours}h"


def load_cache(path: Path = CACHE_PATH) -> dict | None:
    try:
        raw = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, ValueError):
        return None
    if not isinstance(raw, dict) or raw.get("schema") != CACHE_SCHEMA:
        return None
    if not isinstance(raw.get("fetched_at"), (int, float)):
        return None
    if not isinstance(raw.get("apps"), dict):
        return None
    return raw


def checks_from_cache(apps: list[App], cache: dict) -> list[AppCheck] | None:
    apps_data = cache.get("apps", {})
    checks: list[AppCheck] = []
    for app in apps:
        entry = apps_data.get(app.folder)
        if not isinstance(entry, dict):
            return None
        releases: list[Release] = []
        for raw in entry.get("releases", []):
            if not isinstance(raw, dict):
                return None
            try:
                releases.append(
                    Release(
                        source=str(raw["source"]),
                        version=str(raw["version"]),
                        beta=bool(raw.get("beta", False)),
                        date=raw.get("date"),
                        url=str(raw.get("url", "")),
                    )
                )
            except (KeyError, TypeError):
                return None
        errors: list[tuple[str, str]] = []
        for raw in entry.get("errors", []):
            if isinstance(raw, (list, tuple)) and len(raw) >= 2:
                errors.append((str(raw[0]), str(raw[1])))
        checks.append(AppCheck(app=app, releases=releases, errors=errors))
    return checks


def save_cache(checks: list[AppCheck], path: Path = CACHE_PATH) -> None:
    payload = {
        "schema": CACHE_SCHEMA,
        "fetched_at": int(time.time()),
        "apps": {
            check.app.folder: {
                "releases": [
                    {
                        "source": release.source,
                        "version": release.version,
                        "beta": release.beta,
                        "date": release.date,
                        "url": release.url,
                    }
                    for release in check.releases
                ],
                "errors": [list(error) for error in check.errors],
            }
            for check in checks
        },
    }
    path.parent.mkdir(parents=True, exist_ok=True)
    temp = path.with_name(path.name + ".tmp")
    temp.write_text(json.dumps(payload, indent=2) + "\n", encoding="utf-8")
    temp.replace(path)


def cached_versions(
    app: App, max_age_minutes: int = DEFAULT_MAX_AGE_MINUTES
) -> tuple[list[Release], int | None]:
    """Return (cached_releases, age_seconds) from a fresh cache, if available."""
    cache = load_cache()
    if cache is None:
        return [], None
    age = int(time.time() - float(cache["fetched_at"]))
    if age < 0 or age > max_age_minutes * 60:
        return [], age
    entry = cache.get("apps", {}).get(app.folder)
    if not isinstance(entry, dict):
        return [], age
    releases: list[Release] = []
    for raw in entry.get("releases", []):
        if not isinstance(raw, dict):
            continue
        try:
            releases.append(
                Release(
                    source=str(raw["source"]),
                    version=str(raw["version"]),
                    beta=bool(raw.get("beta", False)),
                    date=raw.get("date"),
                    url=str(raw.get("url", "")),
                )
            )
        except (KeyError, TypeError):
            continue
    return releases, age


def cached_latest_version(
    app: App, max_age_minutes: int = DEFAULT_MAX_AGE_MINUTES
) -> tuple[str | None, int | None]:
    """Return (latest_version, age_seconds) from a fresh cache, if available."""
    releases, age = cached_versions(app, max_age_minutes)
    newest = newest_group(group_releases(releases)) if releases else None
    return (newest[0] if newest else None), age


# ---------------------------------------------------------------------------
# Combining sources


def run_checks(apps: list[App]) -> list[AppCheck]:
    checks = {app.folder: AppCheck(app) for app in apps}
    tasks: list[tuple[str, str, str, object]] = []

    for app in apps:
        listing = LISTINGS.get(app.folder, Listing())
        if listing.apkmirror:
            tasks.append(
                (
                    app.folder,
                    "APKMirror",
                    f"https://www.apkmirror.com/apk/{listing.apkmirror}/",
                    lambda slug=listing.apkmirror: fetch_apkmirror(slug),
                )
            )
        tasks.append(
            (
                app.folder,
                "APKPure",
                f"https://apkpure.com/x/{app.package}",
                lambda package=app.package: fetch_apkpure(package),
            )
        )
        if listing.uptodown:
            tasks.append(
                (
                    app.folder,
                    "Uptodown",
                    uptodown_page_url(listing.uptodown),
                    lambda slug=listing.uptodown, package=app.package: fetch_uptodown(
                        slug, package
                    ),
                )
            )
        if app.folder in GITHUB_REPOS:
            repo = GITHUB_REPOS[app.folder]
            tasks.append(
                (
                    app.folder,
                    "GitHub",
                    f"https://github.com/{repo}/releases",
                    lambda repo=repo: fetch_github(repo),
                )
            )

    def run_one(task):
        folder, source, _url, func = task
        try:
            return folder, source, func(), None
        except Exception as error:  # one broken source must not take down the run
            return folder, source, None, error

    with concurrent.futures.ThreadPoolExecutor(max_workers=3) as pool:
        for folder, source, releases, error in pool.map(run_one, tasks):
            check = checks[folder]
            if error is not None:
                message = str(error) or error.__class__.__name__
                check.errors.append((source, message))
            else:
                check.releases.extend(releases or [])

    return [checks[app.folder] for app in apps]


def group_releases(releases: list[Release]) -> dict[tuple[tuple[int, ...], str], list[Release]]:
    groups: dict[tuple[tuple[int, ...], str], list[Release]] = {}
    for release in releases:
        groups.setdefault(split_version(release.version), []).append(release)
    return groups


SOURCE_ORDER = {"APKMirror": 0, "Uptodown": 1, "APKPure": 2, "GitHub": 3}


def newest_group(
    groups: dict[tuple[tuple[int, ...], str], list[Release]],
) -> tuple[str, list[Release]] | None:
    best_key = None
    best_release: Release | None = None
    for key, group in groups.items():
        candidate = group[0]
        if best_release is None or compare_versions(candidate.version, best_release.version) > 0:
            best_key = key
            best_release = candidate
    if best_key is None:
        return None
    group = groups[best_key]
    version = sorted(
        group, key=lambda release: SOURCE_ORDER.get(release.source, 9)
    )[0].version
    return version, group


def group_is_beta(group: list[Release]) -> bool:
    return any(release.beta for release in group)


def group_preferred_date(group: list[Release]) -> str | None:
    dated = [release for release in group if release.date]
    if not dated:
        return None
    return sorted(
        dated,
        key=lambda release: (SOURCE_ORDER.get(release.source, 9), release.date),
    )[0].date


def group_sources(group: list[Release]) -> list[str]:
    names: list[str] = []
    for release in sorted(group, key=lambda release: SOURCE_ORDER.get(release.source, 9)):
        if release.source not in names:
            names.append(release.source)
    return names


def group_primary_link(group: list[Release]) -> str:
    # Prefer the source the downloader would try first for a manual hand-off.
    return sorted(
        group, key=lambda release: SOURCE_ORDER.get(release.source, 9)
    )[0].url


# ---------------------------------------------------------------------------
# Output


def print_update_rows(updates: list[tuple[AppCheck, str, list[Release]]], verbose: bool) -> None:
    rows = []
    for check, version, group in updates:
        beta = " (beta)" if group_is_beta(group) else ""
        latest = f"{version}{beta}"
        sources = ", ".join(group_sources(group))
        date = group_preferred_date(group)
        detail = sources + (f" · {date}" if date else "")
        link = group_primary_link(group)
        rows.append((check, latest, detail, link))

    name_width = max(len(check.app.name) for check, _, _, _ in rows)
    supported_width = max(len(check.app.supported_label) for check, _, _, _ in rows)
    latest_width = max(len(latest) for _, latest, _, _ in rows)

    if verbose:
        print(
            f"  {'App':<{name_width}}  {'Supported':<{supported_width}}  "
            f"{'Latest':<{latest_width}}  Link"
        )
        for check, latest, _detail, link in rows:
            print(
                f"  {check.app.name:<{name_width}}  "
                f"{check.app.supported_label:<{supported_width}}  "
                f"{latest:<{latest_width}}  {link}"
            )
            print_sources(check)
        return

    detail_width = max(len(detail) for _, _, detail, _ in rows)
    print(
        f"  {'App':<{name_width}}  {'Supported':<{supported_width}}  "
        f"{'Latest':<{latest_width}}  {'Source':<{detail_width}}  Link"
    )
    for check, latest, detail, link in rows:
        print(
            f"  {check.app.name:<{name_width}}  "
            f"{check.app.supported_label:<{supported_width}}  "
            f"{latest:<{latest_width}}  "
            f"{detail:<{detail_width}}  {link}"
        )


def print_report(checks: list[AppCheck], updates_only: bool, verbose: bool) -> int:
    updates: list[tuple[AppCheck, str, list[Release]]] = []
    current: list[AppCheck] = []
    ahead: list[tuple[AppCheck, str]] = []
    failed: list[AppCheck] = []

    for check in checks:
        groups = group_releases(check.releases)
        newest = newest_group(groups)
        if newest is None:
            failed.append(check)
            continue
        version, group = newest
        comparison = compare_versions(version, check.app.version)
        if comparison > 0:
            updates.append((check, version, group))
        elif comparison == 0:
            current.append(check)
        else:
            ahead.append((check, version))

    total = len(checks)
    if not updates_only:
        if updates:
            print(f"Newer versions available ({len(updates)} of {total}):")
            print()
            print_update_rows(updates, verbose)
            print()

        if current:
            print(f"Up to date ({len(current)} of {total}):")
            print()
            name_width = max(len(check.app.name) for check in current)
            if verbose:
                for check in current:
                    print(
                        f"  {check.app.name:<{name_width}}  {check.app.supported_label}"
                    )
                    print_sources(check)
            else:
                for check in current:
                    print(
                        f"  {check.app.name:<{name_width}}  {check.app.supported_label}"
                    )
            print()

        if ahead:
            print(f"Supported version ahead of the listings ({len(ahead)} of {total}):")
            print()
            name_width = max(len(check.app.name) for check, _ in ahead)
            for check, version in ahead:
                print(
                    f"  {check.app.name:<{name_width}}  {check.app.supported_label}  "
                    f"(listings: {version})"
                )
                if verbose:
                    print_sources(check)
            print()
    else:
        if not updates:
            print("No newer versions were found.")
        else:
            print_update_rows(updates, verbose)
            print()

    if failed:
        print(f"Could not check ({len(failed)} of {total}):")
        print()
        for check in failed:
            details = "; ".join(f"{source}: {message}" for source, message in check.errors)
            print(f"  {check.app.name}: {details or 'no response'}")
        print()

    warnings = [
        (check.app.name, source, message)
        for check in checks
        for source, message in check.errors
        if check.releases
    ]
    if warnings and (not verbose or updates_only):
        print("Source warnings:")
        for name, source, message in warnings:
            print(f"  {name}: {source}: {message}")
        print()

    if not updates_only:
        summary = f"{len(updates)} of {total} apps have a newer version."
        if failed:
            summary += f" {len(failed)} could not be checked."
        print(summary)

    return 1 if failed else 0


def print_sources(check: AppCheck) -> None:
    by_source: dict[str, list[Release]] = {}
    for release in check.releases:
        by_source.setdefault(release.source, []).append(release)
    for source, releases in by_source.items():
        parts = []
        for release in releases:
            beta = " beta" if release.beta else ""
            date = f" {release.date}" if release.date else ""
            parts.append(f"{release.version}{beta}{date}")
        # APKMirror's feed has many releases; the newest per channel is enough.
        if source == "APKMirror" and len(parts) > 2:
            stable = next(
                (r for r in releases if not r.beta),
                releases[0],
            )
            beta = next((r for r in releases if r.beta), None)
            parts = [
                f"{stable.version}{' beta' if stable.beta else ''}"
                f"{' ' + stable.date if stable.date else ''}"
            ]
            if beta:
                parts.append(
                    f"{beta.version} beta{' ' + beta.date if beta.date else ''}"
                )
        print(f"      {source:<9} {', '.join(parts)}")
    for source, message in check.errors:
        print(f"      {source:<9} error: {message}")


def main(argv: list[str]) -> int:
    parser = argparse.ArgumentParser(
        description="Check supported apps for newer versions on APKMirror, APKPure and Uptodown."
    )
    parser.add_argument(
        "-u",
        "--updates-only",
        action="store_true",
        help="only show apps with a newer version available",
    )
    parser.add_argument(
        "-v",
        "--verbose",
        action="store_true",
        help="show every source's version and date, including failures",
    )
    parser.add_argument(
        "--refresh",
        action="store_true",
        help="ignore the cached source results and query every source again",
    )
    parser.add_argument(
        "--max-age",
        type=int,
        default=DEFAULT_MAX_AGE_MINUTES,
        metavar="MINUTES",
        help=(
            "maximum cache age in minutes before a live check is forced "
            f"(default {DEFAULT_MAX_AGE_MINUTES}; 0 forces a refresh)"
        ),
    )
    args = parser.parse_args(argv)
    if args.max_age < 0:
        print("error: --max-age must be a non-negative number of minutes", file=sys.stderr)
        return 2

    try:
        apps = discover_apps()
    except ValueError as error:
        print(f"error: {error}", file=sys.stderr)
        return 1

    checks: list[AppCheck] | None = None
    if not args.refresh and args.max_age > 0:
        cache = load_cache()
        if cache is not None:
            age = time.time() - float(cache["fetched_at"])
            if 0 <= age <= args.max_age * 60:
                cached_checks = checks_from_cache(apps, cache)
                if cached_checks is not None:
                    stamp = datetime.fromtimestamp(
                        float(cache["fetched_at"]), timezone.utc
                    ).strftime("%Y-%m-%d %H:%M UTC")
                    print(
                        f"Using cached source results from {stamp} "
                        f"(age {format_age(age)}; --refresh to re-check)."
                    )
                    print()
                    checks = cached_checks

    if checks is None:
        checks = run_checks(apps)
        try:
            save_cache(checks)
        except OSError as error:
            print(f"warning: could not write cache: {error}", file=sys.stderr)

    return print_report(checks, args.updates_only, args.verbose)


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))

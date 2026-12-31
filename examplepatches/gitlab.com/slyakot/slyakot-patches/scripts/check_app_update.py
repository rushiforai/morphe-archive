#!/usr/bin/env python3
"""Check whether supported apps have newer versions than the last supported ones.

For every app in `APPS`, checks Google Play (primary), RuStore (where listed) and
APKPure, and compares the result with that app's `latest-<app>-version.txt` in this
directory (`latest-app-version.txt` for Child Growth Tracker). For a version that has
not been reported yet, opens a GitLab issue and exits with status 1.

The failure is on purpose. The issue is opened with the repository owner's own token,
and GitLab does not email people about what they did themselves, but it does email them
when their pipeline fails. The next run finds the issue and passes again.

Run with `--dry-run` locally to only print the results.

Environment variables used when not in dry-run mode:
  GITLAB_TOKEN   project/personal access token with the `api` scope (CI/CD variable)
  CI_PROJECT_ID  numeric project ID (provided automatically in GitLab CI)
  CI_API_V4_URL  GitLab API base URL (provided automatically in GitLab CI)
"""

from __future__ import annotations

import json
import os
import re
import sys
import urllib.error
import urllib.parse
import urllib.request
from dataclasses import dataclass
from pathlib import Path

SCRIPTS_DIR = Path(__file__).resolve().parent


@dataclass(frozen=True)
class App:
    name: str
    package: str
    version_file: Path
    apkpure_slug: str
    # Store checkers to run for this app, in priority order. The first source
    # that reports a version is the primary one.
    sources: tuple[str, ...] = ("play", "rustore", "apkpure")

    @property
    def play_url(self) -> str:
        return f"https://play.google.com/store/apps/details?id={self.package}&hl=en&gl=CA"

    @property
    def rustore_info_url(self) -> str:
        return f"https://backapi.rustore.ru/applicationData/overallInfo/{self.package}"

    @property
    def apkpure_url(self) -> str:
        return f"https://apkpure.net/{self.apkpure_slug}/{self.package}"

    @property
    def apkpure_versions_url(self) -> str:
        return f"{self.apkpure_url}/versions"

    @property
    def apkmirror_uploads_url(self) -> str:
        return f"https://www.apkmirror.com/uploads/?appcategory={self.package}"


APPS = (
    App(
        name="CBC Gem",
        package="ca.cbc.android.cbctv",
        version_file=SCRIPTS_DIR / "latest-cbcgem-version.txt",
        apkpure_slug="cbc-gem-shows-live-tv",
        # Not listed on RuStore.
        sources=("play", "apkpure"),
    ),
    App(
        name="Child Growth Tracker",
        package="com.abqappsource.childgrowthtracker",
        version_file=SCRIPTS_DIR / "latest-app-version.txt",
        apkpure_slug="child-growth-tracker",
    ),
    App(
        name="Codewords",
        package="net.lrstudios.codewords",
        version_file=SCRIPTS_DIR / "latest-codewords-version.txt",
        apkpure_slug="codeword-puzzles-crosswords",
        # Not listed on RuStore.
        sources=("play", "apkpure"),
    ),
    App(
        name="LogicGames",
        package="com.andreasabbatini.logicgamestk",
        version_file=SCRIPTS_DIR / "latest-logicgames-version.txt",
        apkpure_slug="100-logic-games-time-killers",
        # Not listed on RuStore (its API returns 404 for this package).
        sources=("play", "apkpure"),
    ),
    App(
        name="LogicGames2",
        package="com.andreasabbatini.logicgames2tk",
        version_file=SCRIPTS_DIR / "latest-logicgames2-version.txt",
        apkpure_slug="100-logic-games-2-time-killers",
        sources=("play",),
    ),
    App(
        name="LogicGames3",
        package="com.andreasabbatini.logicgames3tk",
        version_file=SCRIPTS_DIR / "latest-logicgames3-version.txt",
        apkpure_slug="100-logic-games-3-time-killers",
        sources=("play",),
    ),
    App(
        name="LogicGames4",
        package="com.andreasabbatini.logicgames4tk",
        version_file=SCRIPTS_DIR / "latest-logicgames4-version.txt",
        apkpure_slug="100-logic-games-4-time-killers",
        sources=("play",),
    ),
    App(
        name="LogicGames5",
        package="com.andreasabbatini.logicgames5tk",
        version_file=SCRIPTS_DIR / "latest-logicgames5-version.txt",
        apkpure_slug="100-logic-games-5-time-killers",
        sources=("play",),
    ),
    App(
        name="Parks: Seasons",
        package="com.andreasabbatini.parksseasons",
        version_file=SCRIPTS_DIR / "latest-parksseasons-version.txt",
        apkpure_slug="parks-seasons",
        sources=("play",),
    ),
    App(
        name="Town and Country",
        package="com.andreasabbatini.townandcountry",
        version_file=SCRIPTS_DIR / "latest-townandcountry-version.txt",
        apkpure_slug="town-and-country",
        sources=("play",),
    ),
    App(
        name="The Weather Network",
        package="com.pelmorex.WeatherEyeAndroid",
        version_file=SCRIPTS_DIR / "latest-weathernetwork-version.txt",
        apkpure_slug="the-weather-network",
        # Not listed on RuStore.
        sources=("play", "apkpure"),
    ),
    App(
        name="Unolingo",
        package="com.equazi.unolingo",
        version_file=SCRIPTS_DIR / "latest-unolingo-version.txt",
        apkpure_slug="unolingo-no-clue-crosswords",
        # Not listed on RuStore (its API returns 404 for this package).
        sources=("play", "apkpure"),
    ),
)

SOURCE_LABELS = {
    "play": "Google Play",
    "rustore": "RuStore",
    "apkpure": "APKPure",
}

DESKTOP_UA = (
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 "
    "(KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
)
ANDROID_UA = (
    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 "
    "(KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
)


def fetch(url: str, *, user_agent: str = DESKTOP_UA, headers: dict[str, str] | None = None,
          timeout: int = 30) -> str:
    request_headers = {"User-Agent": user_agent, "Accept-Language": "en-US,en;q=0.9"}
    if headers:
        request_headers.update(headers)
    request = urllib.request.Request(url, headers=request_headers)
    with urllib.request.urlopen(request, timeout=timeout) as response:
        return response.read().decode("utf-8", errors="ignore")


def check_play(app: App) -> dict[str, str]:
    html = fetch(app.play_url)
    result: dict[str, str] = {}

    # Play embeds the version as [[["1.9.8"]],[[[85]],...]] in the app data blob.
    match = re.search(r'\[\[\["([A-Za-z0-9][A-Za-z0-9._-]{2,39})"\]\],\[\[\[\d+\]\]', html)
    if match:
        result["version"] = match.group(1)

    updated = re.search(r"Updated on</div><div[^>]*>([^<]+)</div>", html)
    if updated:
        result["updated"] = updated.group(1).strip()

    return result


def check_rustore(app: App) -> dict[str, str]:
    raw = fetch(
        app.rustore_info_url,
        headers={"ruStoreVerCode": "110802"},
        user_agent="RuStore/1.108.0.2 (Android 14)",
    )
    body = json.loads(raw).get("body") or {}
    result: dict[str, str] = {}
    if body.get("versionName"):
        result["version"] = str(body["versionName"])
    if body.get("versionCode"):
        result["versionCode"] = str(body["versionCode"])
    return result


def check_apkpure(app: App) -> dict[str, str]:
    html = fetch(app.apkpure_url, user_agent=ANDROID_UA)
    result: dict[str, str] = {}
    # Prefer the version entry paired with a version code: recommended-app
    # entries further down the page carry a bare data-dt-version (with an
    # underscore-suffixed code attribute) that is not this app's version.
    match = re.search(r'data-dt-version="([^"]+)" data-dt-version-code="(\d+)"', html)
    if match:
        result["version"] = match.group(1)
        result["versionCode"] = match.group(2)
        return result
    match = re.search(r'data-dt-version="([^"]+)"', html)
    if match:
        result["version"] = match.group(1)
    code = re.search(r'data-dt-version-code="(\d+)"', html)
    if code:
        result["versionCode"] = code.group(1)
    return result


CHECKERS = {
    "play": check_play,
    "rustore": check_rustore,
    "apkpure": check_apkpure,
}


def gitlab_request(method: str, path: str, token: str, payload: dict | None = None) -> object:
    base_url = os.environ.get("CI_API_V4_URL", "https://gitlab.com/api/v4").rstrip("/")
    url = f"{base_url}{path}"
    data = json.dumps(payload).encode() if payload is not None else None
    request = urllib.request.Request(
        url,
        data=data,
        method=method,
        headers={
            "Authorization": f"Bearer {token}",
            "Accept": "application/json",
            "User-Agent": "slyakot-patches-update-check",
            "Content-Type": "application/json",
        },
    )
    with urllib.request.urlopen(request, timeout=30) as response:
        body = response.read().decode()
        return json.loads(body) if body.strip() else None


def notify_gitlab(app: App, new_version: str, current_version: str,
                  sources: dict[str, dict[str, str]]) -> bool:
    """Open an issue. Returns True only when this version had not been reported before."""
    token = os.environ.get("GITLAB_TOKEN")
    project = os.environ.get("CI_PROJECT_ID")
    if not token or not project:
        print("GITLAB_TOKEN/CI_PROJECT_ID not set; skipping GitLab issue creation.")
        return False

    title = f"App update available: {app.name} {new_version}"
    query = urllib.parse.urlencode({"state": "all", "per_page": 100, "search": title, "in": "title"})
    issues = gitlab_request("GET", f"/projects/{project}/issues?{query}", token) or []
    for issue in issues if isinstance(issues, list) else []:
        if issue.get("title") == title:
            print(f"Issue already exists: {issue.get('web_url')}")
            return False

    def fmt(source: str, key: str) -> str:
        return sources.get(source, {}).get(key, "n/a")

    source_rows = "\n".join(
        f"| {SOURCE_LABELS[source]} | `{fmt(source, 'version')}` | `{fmt(source, 'versionCode')}` |"
        for source in app.sources
    )
    body = "\n".join(
        [
            f"**{app.name}** (`{app.package}`) has a new version available.",
            "",
            "| Source | Version | Version code |",
            "| --- | --- | --- |",
            source_rows,
            "",
            f"Last supported version in this repository: `{current_version}`",
            f"Google Play listing updated on: {fmt('play', 'updated')}",
            "",
            "### Getting the APK",
            f"- APKPure: {app.apkpure_versions_url}",
            f"- APKMirror: {app.apkmirror_uploads_url}",
            f"- Google Play: {app.play_url}",
            "",
            "### Next steps",
            "- [ ] Download the new original APK/XAPK/APKM from a trusted mirror and verify its package, version code and signing certificate.",
            "- [ ] Run `scripts/try-new-version.sh <new-apk>` to see which patches still apply; fix the others (see `UPDATE.md`).",
            "- [ ] Test as a clone first, update compatibility/version files and release a new bundle.",
            f"- [ ] Update `scripts/{app.version_file.name}` to the new supported version.",
        ]
    )
    issue = gitlab_request(
        "POST",
        f"/projects/{project}/issues",
        token,
        {"title": title, "description": body},
    )
    if isinstance(issue, dict):
        print(f"Created issue: {issue.get('web_url')}")
    return True


def check_app(app: App, dry_run: bool) -> bool:
    """Check one app. Returns False when no source reports a version, or a new version was just reported."""
    current_version = app.version_file.read_text(encoding="utf-8").strip()

    sources: dict[str, dict[str, str]] = {}
    errors: dict[str, str] = {}
    for name in app.sources:
        try:
            sources[name] = CHECKERS[name](app)
        except Exception as exc:  # noqa: BLE001 - report and continue with the other sources
            errors[name] = f"{type(exc).__name__}: {exc}"
            sources[name] = {}

    print(f"[{app.name}] Last supported version: {current_version}")
    for name in app.sources:
        info = sources[name]
        if name in errors:
            print(f"  {name}: ERROR {errors[name]}")
        else:
            print(f"  {name}: {info}")

    primary = next(
        (sources[name].get("version") for name in app.sources if sources[name].get("version")),
        None,
    )
    if not primary:
        print(f"[{app.name}] Could not determine the current app version from any source.")
        return False

    if primary == current_version:
        print(f"[{app.name}] Up to date: {primary}")
        return True

    print(f"[{app.name}] New version detected: {primary} (last supported: {current_version})")
    if dry_run:
        print(f"[{app.name}] Dry run: not creating a GitLab issue.")
        return True

    if notify_gitlab(app, primary, current_version, sources):
        print(f"[{app.name}] Failing this job so that GitLab emails the owner about the new version.")
        return False
    return True


def main() -> int:
    dry_run = "--dry-run" in sys.argv
    all_ok = True
    for app in APPS:
        if not check_app(app, dry_run):
            all_ok = False
    return 0 if all_ok else 1


if __name__ == "__main__":
    raise SystemExit(main())

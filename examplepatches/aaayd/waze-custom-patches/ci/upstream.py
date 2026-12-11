"""Discover the newest uploaded Waze release and its ARM64 original package."""
import argparse
import json
import os
import re
import shutil
import time
from pathlib import Path
from urllib.parse import urljoin, urlparse
from urllib.request import Request, urlopen

from bs4 import BeautifulSoup
from curl_cffi import requests
from release_config import BUNDLE_SERIES

BASE = "https://www.apkmirror.com"
LISTING = BASE + "/apk/waze/waze-gps-maps-traffic-alerts-live-navigation/"
# APKMirror rate-limits CI runners; back off and retry these responses.
TRANSIENT_STATUSES = {403, 429, 500, 502, 503, 504}
RETRY_DELAYS = (30, 90, 240, 480)
MAX_RETRY_AFTER = 600


def fixture_plan(version, force=False):
    """Explicit, non-publishing test input; never a fallback for live discovery."""
    if not force:
        raise ValueError("A pinned fixture requires --force; fixture builds never publish")
    fixtures = json.loads(Path(__file__).with_name("compatibility_fixtures.json").read_text())
    fixture = next((item for item in fixtures if item["version"] == version), None)
    if fixture is None:
        raise ValueError("Unknown pinned fixture version")
    if fixture.get("unsupported_patches"):
        raise ValueError("The primary test fixture must support all eight patches; older versions remain in the compatibility matrix")
    return {"version": version, "version_code": fixture["version_code"],
            "extension": fixture.get("extension", ".apkm"),
            "tag": f"waze-{version}-{fixture['version_code']}-patches-{BUNDLE_SERIES}",
            "fixture_version": version, "fixture_url": fixture["url"], "fixture_sha256": fixture["sha256"],
            "skip": False, "publish": False, "source_tag": "",
            "reason": f"Pinned Waze {version} compatibility test; artifacts only, no release or source update."}


def github_json(url):
    request = Request(url, headers={"Authorization": "Bearer " + os.environ["GH_TOKEN"],
                                    "Accept": "application/vnd.github+json"})
    with urlopen(request, timeout=30) as response:
        return json.load(response)


def quick_plan(repository, releases):
    """Rebuild the newest published Waze from its stored original; artifacts only, no APKMirror."""
    if not releases:
        raise ValueError("Quick builds need a published Waze release")
    latest = max(releases, key=lambda release: release["version_code"])
    release = github_json(f"https://api.github.com/repos/{repository}/releases/tags/{latest['tag']}")
    originals = [asset for asset in release["assets"]
                 if re.fullmatch(rf"waze-{re.escape(latest['version'])}-original-arm64\.(apkm|apk)", asset["name"])]
    if len(originals) != 1:
        raise ValueError(f"Release {latest['tag']} has no single original package")
    asset = originals[0]
    return {"version": latest["version"], "version_code": latest["version_code"],
            "extension": Path(asset["name"]).suffix,
            "tag": f"waze-{latest['version']}-{latest['version_code']}-patches-{BUNDLE_SERIES}",
            "original_url": asset["browser_download_url"], "original_size": asset["size"],
            "skip": False, "publish": False, "source_tag": "", "quick": True,
            "reason": f"Quick test build of published Waze {latest['version']} ({latest['version_code']}); "
                      "artifacts only, no release or source update."}


def series(tag):
    match = re.search(r"-patches-(\d+)\.(\d+)$", tag)
    return tuple(map(int, match.groups())) if match else (0, 0)


def bundle_update_plan(metadata, releases):
    """Publish a newer patch bundle for the newest published Waze without a new Waze build."""
    newest = max((release["version_code"] for release in releases), default=None)
    if newest != metadata["version_code"]:
        raise ValueError("Bundle updates only republish the newest published Waze")
    existing = [release for release in releases if release["version_code"] == newest]
    if any(release["tag"] == metadata["tag"] for release in existing):
        raise ValueError(f"{metadata['tag']} is already published")
    if not all(series(metadata["tag"]) > series(release["tag"]) for release in existing):
        raise ValueError("Bundle series must be newer than every published bundle for this Waze build")
    return {"publish": True, "bundle_update": True, "source_tag": metadata["tag"],
            "reason": f"Publishing patch bundle {BUNDLE_SERIES} for published Waze {metadata['version']} ({newest})."}


def download_original(metadata, destination):
    url = metadata["original_url"]
    if urlparse(url).hostname != "github.com" or not metadata.get("quick") or (
            metadata.get("publish") is not False and not metadata.get("bundle_update")):
        raise ValueError("Stored originals are only used for quick builds")
    destination.parent.mkdir(parents=True, exist_ok=True)
    temporary = destination.with_suffix(".partial")
    with urlopen(url, timeout=300) as response, temporary.open("wb") as output:
        shutil.copyfileobj(response, output)
    with temporary.open("rb") as source:
        magic = source.read(4)
    if temporary.stat().st_size != metadata["original_size"] or magic != b"PK\x03\x04":
        temporary.unlink()
        raise ValueError("Stored original download is incomplete")
    temporary.replace(destination)


def download_fixture(metadata, destination):
    from build import fetch_fixture
    expected = fixture_plan(metadata["fixture_version"], force=True)
    if any(metadata.get(key) != value for key, value in expected.items()):
        raise ValueError("Pinned fixture metadata changed; refusing download")
    fetch_fixture({"version": expected["version"], "url": expected["fixture_url"],
                   "sha256": expected["fixture_sha256"]}, destination)


def page(session, url):
    if urlparse(url).hostname != "www.apkmirror.com":
        raise ValueError("Unexpected metadata host")
    for delay in (*RETRY_DELAYS, None):
        response = session.get(url, timeout=60)
        if response.status_code not in TRANSIENT_STATUSES or delay is None:
            break
        retry_after = response.headers.get("Retry-After", "")
        if retry_after.isdigit():
            delay = min(max(delay, int(retry_after)), MAX_RETRY_AFTER)
        print(f"APKMirror returned HTTP {response.status_code}; retrying in {delay}s", flush=True)
        time.sleep(delay)
    response.raise_for_status()
    return BeautifulSoup(response.text, "html.parser")


def discover(session):
    # APKMirror orders uploads newest first. Do not silently fall back to an older version.
    listing = page(session, LISTING)
    link = listing.select_one("h5.appRowTitle a[href*='-release/']")
    if link is None:
        raise ValueError("Waze release listing format changed")
    match = re.search(r"\b(\d+\.\d+\.\d+\.\d+)\b", link.get_text())
    if not match or not link["href"].startswith("/apk/waze/"):
        raise ValueError("Unrecognised Waze release")
    version = match[1]
    release_url = urljoin(BASE, link["href"])
    candidates = []
    for row in page(session, release_url).select(".table-row"):
        text = row.get_text(" ", strip=True)
        variant = row.select_one("a[href$='-android-apk-download/']")
        if variant and "arm64-v8a" in text:
            # Prefer the dedicated ARM64 variant over a universal bundle.
            candidates.append(("armeabi-v7a" in text, variant, text))
    if not candidates:
        raise ValueError(f"Latest Waze {version} has no ARM64 package yet")
    _, variant, text = sorted(candidates, key=lambda x: x[0])[0]
    code = re.search(r"\b(\d{6,10})\b", text)
    if not code:
        raise ValueError("Could not determine upstream versionCode")
    return {"version": version, "version_code": int(code[1]),
            "tag": f"waze-{version}-{code[1]}-patches-{BUNDLE_SERIES}", "release_url": release_url,
            "variant_url": urljoin(BASE, variant["href"]),
            "extension": ".apkm" if "BUNDLE" in text else ".apk"}


def published_waze_releases(repository):
    """Read every page: publication order is not Waze version order."""
    releases = []
    page_number = 1
    while True:
        request = Request(
            f"https://api.github.com/repos/{repository}/releases?per_page=100&page={page_number}",
            headers={"Authorization": "Bearer " + os.environ["GH_TOKEN"],
                     "Accept": "application/vnd.github+json"})
        with urlopen(request, timeout=30) as response:
            batch = json.load(response)
        for release in batch:
            tag = release["tag_name"]
            if release.get("draft", False) or not tag.startswith("waze-"):
                continue
            match = re.fullmatch(r"waze-(\d+(?:\.\d+){3})-(\d+)(?:-patches-\d+\.\d+)?", tag)
            if not match:
                raise ValueError(f"Cannot determine published Waze version from tag: {tag}")
            releases.append({"version": match[1], "version_code": int(match[2]), "tag": tag,
                             "prerelease": release.get("prerelease", False)})
        if len(batch) < 100:
            return releases
        page_number += 1


def release_plan(metadata, releases, force=False):
    version = tuple(map(int, metadata["version"].split(".")))
    newer = all(metadata["version_code"] > release["version_code"]
                and version >= tuple(map(int, release["version"].split(".")))
                for release in releases)
    # Keep the first (most recently published) bundle when Waze builds tie.
    latest = max(releases, key=lambda release: release["version_code"], default=None)
    source = max((release for release in releases if not release.get("prerelease", False)),
                 key=lambda release: release["version_code"], default=None)
    publish = newer and not force
    if force:
        reason = "Manual test build requested; artifacts only, no release will be published."
    elif newer:
        reason = f"Waze {metadata['version']} ({metadata['version_code']}) is a new upstream build."
    else:
        reason = (f"Waze {metadata['version']} ({metadata['version_code']}) has not increased beyond "
                  f"published {latest['version']} ({latest['version_code']}); download, build and publishing skipped.")
    return {"skip": not (newer or force), "publish": publish, "reason": reason,
            "source_tag": metadata["tag"] if publish else source["tag"] if source else ""}


def download(session, metadata, destination):
    button = page(session, metadata["variant_url"]).select_one("a.downloadButton")
    if not button:
        raise ValueError("Missing variant download button")
    intermediate = urljoin(BASE, button["href"])
    link = page(session, intermediate).select_one("a#download-link")
    if not link:
        raise ValueError("Missing original package link")
    url = urljoin(BASE, link["href"])
    if urlparse(url).hostname != "www.apkmirror.com":
        raise ValueError("Unexpected download entry point")
    destination.parent.mkdir(parents=True, exist_ok=True)
    temporary = destination.with_suffix(".partial")
    response = session.get(url, headers={"Referer": intermediate}, stream=True, timeout=300)
    try:
        response.raise_for_status()
        with temporary.open("wb") as output:
            for block in response.iter_content(1024 * 1024):
                output.write(block)
    finally:
        response.close()
    with temporary.open("rb") as source:
        magic = source.read(4)
    if temporary.stat().st_size < 1_000_000 or magic != b"PK\x03\x04":
        raise ValueError("Download is not an APK/APKM archive")
    temporary.replace(destination)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("command", choices=["check", "download"])
    parser.add_argument("--metadata", default="build/upstream.json")
    parser.add_argument("--force", action="store_true")
    parser.add_argument("--fixture-version", help="Pinned version for forced tests without live upstream discovery")
    parser.add_argument("--quick", action="store_true", help="Rebuild the newest published Waze from its stored original")
    parser.add_argument("--publish-bundle", action="store_true", help="With --quick: publish a newer patch bundle for that Waze")
    args = parser.parse_args()
    if args.publish_bundle and not args.quick:
        parser.error("--publish-bundle requires --quick")
    if args.quick and args.fixture_version:
        parser.error("--quick and --fixture-version are separate test modes")
    session = requests.Session(impersonate="chrome")
    metadata_path = Path(args.metadata)
    if args.command == "check":
        if args.fixture_version:
            metadata = fixture_plan(args.fixture_version, args.force)
        elif args.quick:
            repository = os.environ["GITHUB_REPOSITORY"]
            releases = published_waze_releases(repository)
            metadata = quick_plan(repository, releases)
            if args.publish_bundle:
                metadata.update(bundle_update_plan(metadata, releases))
        else:
            metadata = discover(session)
            repository = os.environ["GITHUB_REPOSITORY"]
            metadata.update(release_plan(metadata, published_waze_releases(repository), args.force))
        metadata_path.parent.mkdir(parents=True, exist_ok=True)
        metadata_path.write_text(json.dumps(metadata, indent=2) + "\n")
        print(json.dumps(metadata, indent=2))
        if os.environ.get("GITHUB_OUTPUT"):
            with open(os.environ["GITHUB_OUTPUT"], "a") as output:
                output.write(f"build={'false' if metadata['skip'] else 'true'}\ntag={metadata['tag']}\n"
                             f"publish={str(metadata['publish']).lower()}\nsource_tag={metadata['source_tag']}\n"
                             f"quick={str(metadata.get('quick', False)).lower()}\nreason={metadata['reason']}\n")
    else:
        metadata = json.loads(metadata_path.read_text())
        path = Path("downloads") / f"waze-{metadata['version']}-original-arm64{metadata['extension']}"
        if metadata.get("fixture_version"):
            download_fixture(metadata, path)
        elif metadata.get("quick"):
            download_original(metadata, path)
        else:
            download(session, metadata, path)
        metadata["input"] = str(path)
        metadata_path.write_text(json.dumps(metadata, indent=2) + "\n")
        print(f"Downloaded {path} ({path.stat().st_size:,} bytes)")


if __name__ == "__main__":
    main()

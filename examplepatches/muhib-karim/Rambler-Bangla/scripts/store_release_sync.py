#!/usr/bin/env python3
"""Verify a published release and sync its store distribution metadata.

The GitHub Release is the source of truth. Obtainium, Komi Store, and the
in-app updater read its assets directly; Morphe reads patches-bundle.json;
Orion Store reads the GitHub repo through apps.json after the one-time
catalog listing is approved.
"""
from __future__ import annotations

import argparse
import datetime as dt
import hashlib
import json
import os
import re
import sys
import urllib.parse
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
API_ROOT = "https://api.github.com"
ORION_REPO = "RookieEnough/Orion-Data"
RELEASE_KEYWORD = "RamblerBangla-"
OBTAINIUM_URL = (
    "https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/"
    "%7B%22id%22%3A%22com.aidev2024.ramblerbangla%22%2C%22url%22%3A"
    "%22https%3A%2F%2Fgithub.com%2Fmuhib-karim%2FRambler-Bangla%22%2C"
    "%22author%22%3A%22muhib-karim%22%2C%22name%22%3A%22Rambler%20Bangla%22%7D"
)
SHA256_RE = re.compile(r"^[0-9a-f]{64}$")


def _request(
    url: str,
    *,
    token: str | None = None,
    method: str = "GET",
    payload: dict | None = None,
    accept: str = "application/vnd.github+json",
    timeout: int = 120,
):
    headers = {
        "Accept": accept,
        "User-Agent": "rambler-bangla-store-release-sync",
    }
    if token:
        headers["Authorization"] = f"Bearer {token}"
    data = None
    if payload is not None:
        data = json.dumps(payload).encode("utf-8")
        headers["Content-Type"] = "application/json"
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    return urllib.request.urlopen(req, timeout=timeout)


def _get_json(url: str, token: str | None = None):
    with _request(url, token=token) as resp:
        return json.loads(resp.read().decode("utf-8"))


def _get_text(url: str, token: str | None = None) -> str:
    with _request(url, token=token, accept="application/octet-stream") as resp:
        return resp.read().decode("utf-8")


def _sha256_url(url: str, token: str | None = None) -> str:
    digest = hashlib.sha256()
    with _request(url, token=token, accept="application/octet-stream", timeout=300) as resp:
        while chunk := resp.read(1024 * 1024):
            digest.update(chunk)
    return digest.hexdigest()


def fetch_release(repo: str, tag: str, token: str | None = None) -> dict:
    url = f"{API_ROOT}/repos/{repo}/releases/tags/{urllib.parse.quote(tag, safe='.')}"
    return _get_json(url, token)


def select_release_assets(release: dict) -> tuple[str, dict[str, dict]]:
    """Return (version, {apk, mpp, sums}) or fail on an incomplete release."""
    if release.get("draft") or release.get("prerelease"):
        raise ValueError("store sync only accepts published, non-prerelease releases")
    tag = str(release.get("tag_name") or "")
    if not tag.startswith("v") or not re.fullmatch(r"\d+(?:\.\d+)+", tag[1:]):
        raise ValueError(f"unexpected release tag: {tag!r}")
    version = tag[1:]
    assets = release.get("assets") or []
    by_name = {str(a.get("name")): a for a in assets}
    apks = [
        a for a in assets
        if str(a.get("name", "")).startswith(RELEASE_KEYWORD)
        and str(a.get("name", "")).endswith(".apk")
    ]
    if len(apks) != 1:
        raise ValueError(f"expected exactly one {RELEASE_KEYWORD}*.apk asset, found {len(apks)}")
    expected_apk = f"RamblerBangla-v{version}-gboard-18.5.4-arm64-v8a.apk"
    if apks[0].get("name") != expected_apk:
        raise ValueError(f"expected APK {expected_apk!r}, found {apks[0].get('name')!r}")
    mpp = by_name.get(f"patches-{version}.mpp")
    sums = by_name.get("SHA256SUMS.txt")
    if not mpp:
        raise ValueError(f"missing patches-{version}.mpp asset")
    if not sums:
        raise ValueError("missing SHA256SUMS.txt asset")
    return version, {"apk": apks[0], "mpp": mpp, "sums": sums}


def parse_sha256sums(text: str) -> dict[str, str]:
    sums: dict[str, str] = {}
    for raw in text.splitlines():
        line = raw.strip()
        if not line:
            continue
        match = re.match(r"^([0-9a-fA-F]{64})\s+\*?(.+)$", line)
        if not match:
            raise ValueError(f"invalid SHA256SUMS line: {raw!r}")
        digest, name = match.group(1).lower(), match.group(2).strip()
        if not SHA256_RE.fullmatch(digest) or not name:
            raise ValueError(f"invalid SHA256SUMS line: {raw!r}")
        sums[name] = digest
    return sums


def verify_release_digests(
    assets: dict[str, dict],
    token: str | None = None,
    sha256_fn=_sha256_url,
) -> dict[str, str]:
    sums = parse_sha256sums(_get_text(assets["sums"]["browser_download_url"], token))
    for role in ("apk", "mpp"):
        name = str(assets[role]["name"])
        expected = sums.get(name)
        if not expected:
            raise ValueError(f"SHA256SUMS.txt has no entry for {name}")
        actual = sha256_fn(str(assets[role]["browser_download_url"]), token)
        if actual != expected:
            raise ValueError(f"SHA-256 mismatch for {name}: {actual} != {expected}")
    return sums


def _published_at_utc(value: str) -> str:
    stamp = dt.datetime.fromisoformat(value.replace("Z", "+00:00"))
    return stamp.astimezone(dt.timezone.utc).strftime("%Y-%m-%dT%H:%M:%S")


def sync_manifest(
    manifest_path: Path,
    version: str,
    published_at: str,
    mpp_download_url: str,
) -> bool:
    """Update Morphe's manifest; return True when the file changed."""
    before = manifest_path.read_text(encoding="utf-8")
    data = json.loads(before)
    old_version = str(data.get("version") or "")
    data["version"] = version
    data["download_url"] = mpp_download_url
    data["created_at"] = _published_at_utc(published_at)
    description = str(data.get("description") or "")
    if old_version and old_version != version and f"v{old_version}" in description:
        data["description"] = description.replace(f"v{old_version}", f"v{version}")
    after = json.dumps(data, indent=2, ensure_ascii=True) + "\n"
    if after == before:
        return False
    manifest_path.write_text(after, encoding="utf-8")
    return True


def ensure_install_block(body: str, repo: str, assets: dict[str, dict]) -> str:
    """Make release notes carry the same install banner and store links."""
    original = body or ""
    updated = original
    banner_url = f"https://raw.githubusercontent.com/{repo}/main/docs/assets/install-banner.png"
    if banner_url not in updated:
        banner = (
            '<p align="center"><img src="' + banner_url +
            '" alt="Install Rambler Bangla — signed APK, Morphe patch, '
            'Obtainium auto-updates, and Orion Store" width="100%"></p>'
        )
        updated = banner + ("\n\n" + updated if updated.strip() else "\n")
    if "### Install options" not in updated:
        apk_name = assets["apk"]["name"]
        mpp_name = assets["mpp"]["name"]
        bundle_url = f"https://raw.githubusercontent.com/{repo}/main/patches-bundle.json"
        block = (
            "\n\n### Install options\n"
            f"- **Direct APK:** `{apk_name}` (above), with `SHA256SUMS.txt`\n"
            f"- **Morphe patch:** `{mpp_name}` (above) or add `{bundle_url}` in Morphe Manager\n"
            f"- **Obtainium (auto-updates):** {OBTAINIUM_URL}\n"
            "- **Orion Store:** [catalog](https://orionstore.net/) — automatic updates from GitHub Releases\n"
            f"- **Homepage:** https://muhib-karim.github.io/Rambler-Bangla/\n"
        )
        updated = updated.rstrip() + block
    return updated


def update_release_body(repo: str, release: dict, body: str, token: str) -> bool:
    if body == (release.get("body") or ""):
        return False
    url = f"{API_ROOT}/repos/{repo}/releases/{release['id']}"
    with _request(url, token=token, method="PATCH", payload={"body": body}):
        pass
    return True


def find_orion_entry(apps: list[dict], repo: str) -> dict | None:
    repo_lower = repo.strip().lower()
    repo_url = f"https://github.com/{repo_lower}"
    for app in apps:
        if not isinstance(app, dict):
            continue
        if str(app.get("platform") or "Android").strip().lower() != "android":
            continue
        github_repo = str(app.get("githubRepo") or "").strip().lower()
        app_url = str(app.get("repoUrl") or "").strip().lower().rstrip("/")
        if github_repo == repo_lower or app_url == repo_url:
            return app
    return None


def check_orion(repo: str, require_listed: bool = False) -> None:
    url = f"https://raw.githubusercontent.com/{ORION_REPO}/main/apps.json"
    try:
        apps = _get_json(url)
    except Exception as exc:  # network outage should not fail the release pipeline
        print(f"::warning title=Orion Store check skipped::could not read {url}: {exc}")
        return
    entry = find_orion_entry(apps, repo)
    if not entry:
        message = (
            "Orion Store listing not found in apps.json; resubmit the app submission issue. "
            "All other channels are automatic from this GitHub Release."
        )
        if require_listed:
            raise ValueError(message)
        print(f"::warning title=Orion Store listing pending::{message}")
        return
    if str(entry.get("releaseKeyword") or "") != RELEASE_KEYWORD:
        message = (
            f"Orion Store entry {entry.get('id')!r} has releaseKeyword "
            f"{entry.get('releaseKeyword')!r}, expected {RELEASE_KEYWORD!r}"
        )
        if require_listed:
            raise ValueError(message)
        print(f"::warning title=Orion Store keyword mismatch::{message}")
        return
    print(f"orion: listed as {entry.get('id')!r}; future releases update automatically")


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", default=os.environ.get("GITHUB_REPOSITORY", "muhib-karim/Rambler-Bangla"))
    parser.add_argument("--tag", default=os.environ.get("RELEASE_TAG", ""))
    parser.add_argument("--manifest", default=str(ROOT / "patches-bundle.json"))
    parser.add_argument("--sync", action="store_true", help="update patches-bundle.json and release notes")
    parser.add_argument("--check-orion", action="store_true")
    parser.add_argument("--require-orion", action="store_true")
    args = parser.parse_args(argv)
    if not args.tag:
        parser.error("--tag or RELEASE_TAG is required")
    token = os.environ.get("GITHUB_TOKEN") or os.environ.get("GH_TOKEN")
    release = fetch_release(args.repo, args.tag, token)
    version, assets = select_release_assets(release)
    verify_release_digests(assets, token)
    print(f"release: v{version} assets verified ({assets['apk']['name']}, {assets['mpp']['name']})")
    if args.sync:
        changed = sync_manifest(
            Path(args.manifest),
            version,
            str(release["published_at"]),
            str(assets["mpp"]["browser_download_url"]),
        )
        print(f"morphe: patches-bundle.json {'updated' if changed else 'already current'}")
        body = ensure_install_block(str(release.get("body") or ""), args.repo, assets)
        if update_release_body(args.repo, release, body, token):
            print("release-notes: install banner/options added")
        else:
            print("release-notes: install banner/options already present")
    print("obtainium: automatic from GitHub Releases")
    print("komi: automatic GitHub Release discovery")
    if args.check_orion or args.require_orion:
        check_orion(args.repo, require_listed=args.require_orion)
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except Exception as exc:
        print(f"::error::{exc}", file=sys.stderr)
        raise SystemExit(1)

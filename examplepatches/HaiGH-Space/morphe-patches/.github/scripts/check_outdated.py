#!/usr/bin/env python3
"""Check how many versions outdated the patched apps in patches-list.json are."""

from __future__ import annotations

import argparse
from dataclasses import dataclass
from datetime import datetime
import html
import json
from pathlib import Path
import re
import sys
import time
import urllib.error
import urllib.request

PATCHES_LIST_JSON = Path(__file__).resolve().parent.parent.parent / "patches-list.json"

USER_AGENT = (
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) "
    "AppleWebKit/537.36 (KHTML, like Gecko) "
    "Chrome/131.0.0.0 Safari/537.36"
)


@dataclass
class AppInfo:
    name: str
    package_name: str
    version: str
    version_code: int | None
    source_file: Path


@dataclass
class CheckResult:
    app: AppInfo
    latest_version: str | None
    latest_version_code: int | None
    outdated_count: int | None  # None = unknown (e.g. Play Store fallback or error)
    source: str
    error: str | None = None


def parse_patches_list(json_path: Path) -> list[AppInfo]:
    """Extract unique apps and their latest AppTarget from patches-list.json."""
    data = json.loads(json_path.read_text(encoding="utf-8"))
    by_pkg: dict[str, AppInfo] = {}

    for patch in data.get("patches", []):
        for pkg in patch.get("compatiblePackages") or []:
            pkg_name = pkg.get("packageName")
            name = pkg.get("name") or pkg_name
            targets = pkg.get("targets") or []
            if not pkg_name or not targets:
                continue

            for t in targets:
                ver = t.get("version")
                if not ver:
                    continue
                vc_map = t.get("versionCodes") or {}
                vc = max(vc_map.values()) if vc_map else None

                existing = by_pkg.get(pkg_name)
                if existing is None or (vc or 0) > (existing.version_code or 0):
                    by_pkg[pkg_name] = AppInfo(
                        name=name,
                        package_name=pkg_name,
                        version=ver,
                        version_code=vc,
                        source_file=json_path,
                    )

    return sorted(by_pkg.values(), key=lambda a: a.name.lower())


def fetch_url(url: str, timeout: int = 15) -> str:
    req = urllib.request.Request(
        url,
        headers={
            "User-Agent": USER_AGENT,
            "Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8",
            "Accept-Language": "en-US,en;q=0.9",
        },
    )
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        return resp.read().decode("utf-8", errors="replace")


def parse_version_tuple(ver: str) -> tuple[int, ...]:
    nums = re.findall(r"\d+", ver)
    return tuple(int(n) for n in nums) if nums else (0,)


def count_outdated(
    app: AppInfo, entries: list[tuple[str, int | None]], source_name: str
) -> CheckResult:
    """Count how many versions in `entries` (newest-first) are newer than `app`."""
    seen: set[str] = set()
    unique_entries: list[tuple[str, int | None]] = []
    for ver, vc in entries:
        if ver not in seen:
            seen.add(ver)
            unique_entries.append((ver, vc))

    latest_ver, latest_vc = unique_entries[0]
    outdated_count = 0
    matched = False

    for ver, vc in unique_entries:
        if app.version_code and vc and vc == app.version_code:
            matched = True
            break
        if ver == app.version:
            matched = True
            break
        if app.version_code and vc and vc < app.version_code:
            matched = True
            break
        if parse_version_tuple(ver) <= parse_version_tuple(app.version):
            matched = True
            break
        outdated_count += 1

    if not matched and outdated_count == len(unique_entries):
        return CheckResult(
            app=app,
            latest_version=latest_ver,
            latest_version_code=latest_vc,
            outdated_count=outdated_count,
            source=f"{source_name}+",
        )

    return CheckResult(
        app=app,
        latest_version=latest_ver,
        latest_version_code=latest_vc,
        outdated_count=outdated_count,
        source=source_name,
    )


def check_apkmirror(app: AppInfo) -> CheckResult | None:
    """Query APKMirror search for the package and extract recent versions."""
    url = f"https://www.apkmirror.com/?post_type=app_release&searchtype=apk&s={app.package_name}"
    try:
        body = fetch_url(url)
    except Exception:
        return None

    entries: list[tuple[str, int | None]] = []
    for m in re.finditer(
        r'class="fontBlack"[^>]*>([^<]*?\b(\d+\.\d+(?:\.\d+)*(?:-[^<\s]+)?)\b[^<]*)</a>',
        body,
    ):
        ver = html.unescape(m.group(2)).strip()
        if ver:
            entries.append((ver, None))

    if not entries:
        return None
    return count_outdated(app, entries, "APKMirror")


def check_apkpure(app: AppInfo) -> CheckResult | None:
    """Query APKPure /versions page and count how many newer versions exist."""
    url = f"https://apkpure.com/app/{app.package_name}/versions"
    try:
        body = fetch_url(url)
    except Exception:
        return None

    entries: list[tuple[str, int | None]] = []
    for m in re.finditer(
        r'data-dt-version="([^"]+)"[^>]*data-dt-versioncode="(\d+)"', body
    ):
        entries.append((html.unescape(m.group(1)).strip(), int(m.group(2))))

    if not entries:
        for m in re.finditer(r'class="ver-item-n"[^>]*>([^<]+)<', body):
            ver = html.unescape(m.group(1)).strip()
            if ver:
                entries.append((ver, None))

    if not entries:
        return None
    return count_outdated(app, entries, "APKPure")


def check_play_store(app: AppInfo) -> CheckResult:
    """Fallback: query Google Play Store for the latest version."""
    url = f"https://play.google.com/store/apps/details?id={app.package_name}&hl=en"
    try:
        body = fetch_url(url)
    except urllib.error.HTTPError as e:
        return CheckResult(app, None, None, None, "Play Store", error=f"HTTP {e.code}")
    except Exception as e:
        return CheckResult(app, None, None, None, "Play Store", error=str(e))

    m = re.search(r'\[\[\["(\d+\.\d+(?:\.\d+)*(?:-[^"]+)?)"\]\]', body)
    if not m:
        return CheckResult(app, None, None, None, "Play Store", error="Version not found")

    latest_ver = m.group(1)
    is_same = latest_ver == app.version or parse_version_tuple(latest_ver) <= parse_version_tuple(app.version)
    return CheckResult(
        app=app,
        latest_version=latest_ver,
        latest_version_code=None,
        outdated_count=0 if is_same else None,
        source="Play Store",
    )


def check_app(app: AppInfo) -> CheckResult:
    for checker in (check_apkmirror, check_apkpure):
        res = checker(app)
        if res is not None:
            return res
    return check_play_store(app)


def format_markdown(results: list[CheckResult]) -> str:
    now = datetime.now().strftime("%Y-%m-%d %H:%M")
    up_to_date = sum(1 for r in results if r.outdated_count == 0)
    outdated = sum(
        1
        for r in results
        if (r.outdated_count is not None and r.outdated_count > 0)
        or (r.outdated_count is None and r.latest_version and r.latest_version != r.app.version)
    )
    errors = sum(1 for r in results if r.error is not None)

    lines = [
        "# Patched Apps Version Report",
        "",
        f"- **Generated:** {now}",
        f"- **Total apps:** {len(results)} | **Up-to-date:** {up_to_date} | **Outdated:** {outdated} | **Errors:** {errors}",
        "",
        "| App | Package | Patched | Latest | Outdated | Source |",
        "| --- | --- | --- | --- | --- | --- |",
    ]

    def sort_key(r: CheckResult) -> tuple[int, int, str]:
        if r.error:
            return (3, 0, r.app.name.lower())
        if r.outdated_count is None:
            return (1, 0, r.app.name.lower())
        if r.outdated_count > 0:
            return (0, -r.outdated_count, r.app.name.lower())
        return (2, 0, r.app.name.lower())

    for r in sorted(results, key=sort_key):
        patched_str = f"`{r.app.version}`"
        if r.error:
            latest_str = "-"
            outdated_str = f"⚠️ {r.error}"
        else:
            latest_str = f"`{r.latest_version}`" if r.latest_version else "-"
            if r.outdated_count == 0:
                outdated_str = "✅ Up-to-date"
            elif r.outdated_count is not None:
                suffix = "+" if r.source.endswith("+") else ""
                outdated_str = f"🔴 {r.outdated_count}{suffix} versions"
            else:
                outdated_str = "🟡 Outdated (? versions)"

        lines.append(
            f"| {r.app.name} | `{r.app.package_name}` | {patched_str} | {latest_str} | {outdated_str} | {r.source} |"
        )

    lines.append("")
    return "\n".join(lines)


def main() -> int:
    parser = argparse.ArgumentParser(description="Check outdated versions for patched apps.")
    parser.add_argument("-o", "--output", type=Path, default=None, help="Optional output Markdown file path")
    parser.add_argument("--delay", type=float, default=0.5, help="Delay in seconds between requests")
    parser.add_argument("--limit", type=int, default=0, help="Limit number of apps to check (0 = all)")
    args = parser.parse_args()

    apps = parse_patches_list(PATCHES_LIST_JSON)
    if args.limit > 0:
        apps = apps[: args.limit]

    results: list[CheckResult] = []
    for i, app in enumerate(apps, 1):
        print(f"[{i}/{len(apps)}] Checking {app.name} ({app.package_name})...", file=sys.stderr)
        results.append(check_app(app))
        if i < len(apps) and args.delay > 0:
            time.sleep(args.delay)

    md = format_markdown(results)
    print(md)
    if args.output is not None:
        args.output.parent.mkdir(parents=True, exist_ok=True)
        args.output.write_text(md, encoding="utf-8")
        print(f"\nSaved report to {args.output}", file=sys.stderr)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

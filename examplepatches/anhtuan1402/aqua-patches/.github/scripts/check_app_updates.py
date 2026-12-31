#!/usr/bin/env python3
"""Check latest versions of all apps in Aqua Patches, optionally dry-run patch them with
Morphe Desktop CLI, update a single rolling GitHub Issue, and open/update a single rolling PR
with passing compatibility bumps.

Zero external pip dependencies (stdlib only).
Modes:
  --dry-run                Fetch versions & print tracker table without touching GitHub.
  --check-only             Detect updates and write the pending test count to GitHub Actions.
  --test-updates           Download new APKs with `apkeep`, run `morphe-desktop`, and
                           prepare Constants.kt updates for apps where the selected patches pass.
"""

from __future__ import annotations

import argparse
import base64
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
import urllib.error
import urllib.parse
import urllib.request
import xml.etree.ElementTree as ET
import zipfile
from datetime import datetime, timezone
from pathlib import Path

ISSUE_TITLE = "📌 App Updates Tracker"
ISSUE_LABEL = "app-update"
ISSUE_LABEL_COLOR = "4DA9A9"
ISSUE_LABEL_DESC = "Automated tracker for new versions of supported apps"
RETRYABLE_RESULTS = {
    "source_mismatch": "⏳ APK mismatch",
    "outdated_source": "⏳ Older on APKPure",
    "download_failed": "⏳ DL failed",
}
PR_BRANCH = "chore/auto-app-updates"
PR_TITLE = "chore: add compatible support for new app version(s)"
STATE_MARKER_RE = re.compile(r"<!--\s*aqua-tracker-state:\s*(\{.*?\})\s*-->", re.DOTALL)

CONSTANTS_FILES = [
    Path("patches/src/main/kotlin/app/aqua/patches/shared/Constants.kt"),
    Path("patches/src/main/kotlin/app/aqua/patches/gboard/Constants.kt"),
]

# Templates used when inserting a newly verified AppTarget at the top of `targets = listOf(...)`.
NEW_TARGET_TEMPLATES = {
    "com.zing.zalo": '            AppTarget(version = "{version}"),\n',
    "com.facebook.orca": '            AppTarget(version = "{version}", minSdk = 28),\n',
    "com.facebook.katana": (
        "            AppTarget(\n"
        '                version = "{version}",\n'
        "                minSdk = 30,\n"
        '                description = "Android 11+",\n'
        "            ),\n"
    ),
    "com.locket.Locket": (
        "            AppTarget(\n"
        '                version = "{version}",\n'
        "                minSdk = 27,\n"
        '                description = "Android 8.1+ (universal)",\n'
        "            ),\n"
    ),
    "com.block.juggle": (
        "            AppTarget(\n"
        '                version = "{version}",\n'
        "                minSdk = 25,\n"
        '                description = "Android 7.1+ (XAPK)",\n'
        "            ),\n"
    ),
    "com.google.android.inputmethod.latin": (
        "            AppTarget(\n"
        '                version = "{version}",\n'
        "                isExperimental = false,\n"
        "            ),\n"
    ),
}

# Known APKMirror RSS feeds for more accurate non-beta release detection.
APKMIRROR_FEEDS = {
    "com.zing.zalo": "https://www.apkmirror.com/apk/zalo-group/zalo/feed/",
    "com.facebook.orca": "https://www.apkmirror.com/apk/facebook-2/messenger/feed/",
    "com.facebook.katana": "https://www.apkmirror.com/apk/facebook-2/facebook/feed/",
    "com.locket.Locket": "https://www.apkmirror.com/apk/locket-labs-inc/locket-widget/feed/",
    "com.google.android.inputmethod.latin": "https://www.apkmirror.com/apk/google-inc/gboard/feed/",
    "com.block.juggle": "https://www.apkmirror.com/apk/hungry-studio/block-blast/feed/",
}

APKMIRROR_PAGES = {pkg: url.removesuffix("feed/") for pkg, url in APKMIRROR_FEEDS.items()}

APKPURE_PAGES = {
    "com.zing.zalo": "https://apkpure.com/zalo/com.zing.zalo",
    "com.facebook.orca": "https://apkpure.com/messenger/com.facebook.orca",
    "com.facebook.katana": "https://apkpure.com/facebook/com.facebook.katana",
    "com.locket.Locket": "https://apkpure.com/locket-widget/com.locket.Locket",
    "com.google.android.inputmethod.latin": "https://apkpure.com/gboard-the-google-keyboard/com.google.android.inputmethod.latin",
    "com.block.juggle": "https://apkpure.com/block-blast/com.block.juggle",
}

APKCUBE_PAGES = {
    "com.zing.zalo": "https://apkcube.com/zalo/com.zing.zalo",
    "com.facebook.orca": "https://apkcube.com/messenger/com.facebook.orca",
    "com.facebook.katana": "https://apkcube.com/facebook/com.facebook.katana",
    "com.locket.Locket": "https://apkcube.com/locket-widget/com.locket.Locket",
    "com.google.android.inputmethod.latin": "https://apkcube.com/gboard-the-google-keyboard/com.google.android.inputmethod.latin",
    "com.block.juggle": "https://apkcube.com/block-blast/com.block.juggle",
}

HTTP_HEADERS = {
    "User-Agent": (
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 "
        "(KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"
    ),
    "Accept-Language": "en-US,en;q=0.9",
}

PRE_RELEASE_RE = re.compile(r"\b(beta|alpha|rc|canary|preview|dev)\b", re.IGNORECASE)
REVISION_SUFFIX_RE = re.compile(r"\.r(\d+)(?=[-_\s]|$)", re.IGNORECASE)
VERSION_TOKEN_RE = re.compile(
    r"\b(\d+(?:\.\d+)+(?:\.r\d+)?(?:-[0-9A-Za-z._-]+)?)\b",
    re.IGNORECASE,
)


PATCHES_DIR = Path("patches/src/main/kotlin/app/aqua/patches")


def discover_constants_files(repo_root: Path) -> list[Path]:
    """Discover all Constants.kt files under patches/, keeping shared/Constants.kt first."""
    base = repo_root / PATCHES_DIR
    if not base.is_dir():
        return list(CONSTANTS_FILES)
    found = sorted(p.relative_to(repo_root) for p in base.rglob("Constants.kt") if p.is_file())
    shared = Path("patches/src/main/kotlin/app/aqua/patches/shared/Constants.kt")
    if shared in found:
        found.remove(shared)
        found.insert(0, shared)
    return found


def parse_supported_apps(repo_root: Path) -> list[dict]:
    apps: list[dict] = []
    seen: set[str] = set()

    for rel_path in discover_constants_files(repo_root):
        path = repo_root / rel_path
        if not path.is_file():
            continue
        text = path.read_text(encoding="utf-8")
        const_map = dict(re.findall(r'const\s+val\s+(\w+)\s*=\s*"([^"]+)"', text))

        for block in text.split("Compatibility(")[1:]:
            name_m = re.search(r'name\s*=\s*"([^"]+)"', block)
            pkg_m = re.search(r'packageName\s*=\s*(?:"([^"]+)"|(\w+))', block)
            if not name_m or not pkg_m:
                continue

            name = name_m.group(1)
            pkg = pkg_m.group(1) or const_map.get(pkg_m.group(2), "")
            if not pkg or pkg in seen:
                continue

            end_idx = block.find("val COMPATIBILITY_")
            section = block[:end_idx] if end_idx != -1 else block

            versions = re.findall(r'AppTarget\([^)]*version\s*=\s*"([^"]+)"', section)
            seen.add(pkg)
            apps.append(
                {
                    "name": name,
                    "package": pkg,
                    "constants_file": str(rel_path),
                    "supported_versions": versions,
                    "latest_supported": max(versions, key=version_sort_key) if versions else "",
                }
            )

    return apps


def normalize_version(version: str) -> str:
    v = version.strip()
    return re.sub(r"-(?:arm64-v8a|armeabi-v7a|x86_64|x86|universal)$", "", v, flags=re.IGNORECASE)


def same_version(actual: str, target: str) -> bool:
    """Allow one missing ABI suffix. Two explicit ABIs must agree."""
    return bool(actual and target) and (
        actual == target or normalize_version(actual) == target or actual == normalize_version(target)
    )


def version_tuple(version: str) -> tuple[int, ...]:
    m = re.match(r"^(\d+(?:\.\d+)*)", version.strip())
    if not m:
        return (0,)
    return tuple(int(part) for part in m.group(1).split("."))


def revision_number(version: str) -> int:
    m = REVISION_SUFFIX_RE.search(version.strip())
    return int(m.group(1)) if m else 0


def version_sort_key(version: str) -> tuple[tuple[int, ...], int]:
    return (version_tuple(version), revision_number(version))


def is_newer(candidate: str, current: str) -> bool:
    if not candidate:
        return False
    if not current:
        return True
    cand_t = version_tuple(candidate)
    curr_t = version_tuple(current)
    max_len = max(len(cand_t), len(curr_t))
    cand_pad = cand_t + (0,) * (max_len - len(cand_t))
    curr_pad = curr_t + (0,) * (max_len - len(curr_t))
    if cand_pad != curr_pad:
        return cand_pad > curr_pad
    return revision_number(candidate) > revision_number(current)


def http_get(url: str, timeout: int = 15, extra_headers: dict | None = None) -> bytes:
    headers = dict(HTTP_HEADERS)
    if extra_headers:
        headers.update(extra_headers)
    req = urllib.request.Request(url, headers=headers)
    with urllib.request.urlopen(req, timeout=timeout) as resp:
        return resp.read()


def fetch_from_apkmirror_rss(pkg: str) -> tuple[str | None, str | None]:
    feed_url = APKMIRROR_FEEDS.get(pkg)
    if not feed_url:
        return None, None
    data = http_get(feed_url, timeout=15)
    root = ET.fromstring(data)
    candidates: list[tuple[tuple[tuple[int, ...], int], str, str]] = []
    for item in root.findall(".//item"):
        title = (item.findtext("title") or "").strip()
        link = (item.findtext("link") or "").strip()
        if not title or PRE_RELEASE_RE.search(title):
            continue
        m = VERSION_TOKEN_RE.search(title)
        if not m:
            continue
        ver = m.group(1)
        candidates.append((version_sort_key(ver), ver, link))
    if not candidates:
        return None, None
    candidates.sort(key=lambda x: x[0], reverse=True)
    _, best_ver, best_link = candidates[0]
    return best_ver, best_link


def fetch_from_google_play(pkg: str) -> tuple[str | None, str | None]:
    url = f"https://play.google.com/store/apps/details?id={urllib.parse.quote(pkg)}&hl=en&gl=US"
    html = http_get(url, timeout=15).decode("utf-8", "ignore")
    matches = re.findall(r'\[\[\["(\d+\.\d+(?:\.\d+)*(?:\.r\d+)?(?:-[0-9A-Za-z._-]+)?)"\]\]', html, re.IGNORECASE)
    filtered = [m for m in matches if not PRE_RELEASE_RE.search(m)]
    if filtered:
        return max(filtered, key=version_sort_key), url
    return None, None


def fetch_from_apkpure_api(pkg: str, supported: str = "") -> tuple[str | None, str | None]:
    url = f"https://api.pureapk.com/m/v3/cms/app_version?hl=en-US&package_name={urllib.parse.quote(pkg)}"
    headers = {
        "x-cv": "3204127",
        "x-sv": "34",
        "x-abis": "arm64-v8a,armeabi-v7a",
        "User-Agent": "Dalvik/2.1.0 (Linux; U; Android 14; Pixel 8)",
    }
    raw = http_get(url, timeout=15, extra_headers=headers).decode("latin1")
    matches: list[str] = []
    sup_t = version_tuple(supported) if supported else ()
    for m in re.finditer(r"(\d+(?:\.\d+)+(?:\.r\d+)?(?:-[0-9A-Za-z._-]+)?)", raw, re.IGNORECASE):
        ver = m.group(1)
        if PRE_RELEASE_RE.search(ver):
            continue
        ver_t = version_tuple(ver)
        if len(sup_t) >= 2:
            if len(ver_t) != len(sup_t):
                continue
            if ver_t[0] < sup_t[0] - 5 or ver_t[0] > sup_t[0] + 20:
                continue
        matches.append(ver)
    if not matches:
        return None, None
    matches.sort(
        key=lambda v: (version_sort_key(v), 1 if "arm64-v8a" in v else 0, len(v)),
        reverse=True,
    )
    return matches[0], APKPURE_PAGES.get(pkg, f"https://apkpure.com/{pkg}")


def fetch_from_apkcube(pkg: str) -> tuple[str | None, str | None]:
    url = APKCUBE_PAGES.get(pkg)
    if not url:
        return None, None
    html = http_get(
        url,
        timeout=15,
        extra_headers={"Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8"},
    ).decode("utf-8", "ignore")
    # Prefer structured JSON-LD softwareVersion field
    sv_m = re.search(r'"softwareVersion"\s*:\s*"([^"]+)"', html)
    if sv_m:
        ver = sv_m.group(1).strip()
        if ver and not PRE_RELEASE_RE.search(ver):
            return ver, url
        return None, None
    title_m = re.search(r"<title>([^<]+)</title>", html, re.IGNORECASE)
    if title_m:
        title = title_m.group(1)
        if not PRE_RELEASE_RE.search(title):
            ver_m = VERSION_TOKEN_RE.search(title)
            if ver_m:
                return ver_m.group(1), url
    ver_m = re.search(r"\b(\d+\.\d+(?:\.\d+)+(?:\.r\d+)?)\s+APK\s+Download\b", html, re.IGNORECASE)
    if ver_m:
        return ver_m.group(1), url
    return None, None


def fetch_best_version(pkg: str, supported: str, debug: bool = False) -> tuple[str | None, str, str | None]:
    results: list[tuple[str, str, str | None]] = []
    for label, fn in (
        ("APKMirror", lambda p: fetch_from_apkmirror_rss(p)),
        ("Google Play", lambda p: fetch_from_google_play(p)),
        ("APKPure", lambda p: fetch_from_apkpure_api(p, supported)),
        ("APKCube", lambda p: fetch_from_apkcube(p)),
    ):
        try:
            ver, link = fn(pkg)
            if ver:
                results.append((ver, label, link))
        except Exception as exc:
            if debug:
                print(f"  [warn] {pkg} ({label}): {exc}", file=sys.stderr)

    if not results:
        return None, "unknown", None

    results.sort(
        key=lambda r: (
            version_sort_key(r[0]),
            1 if r[1] == "APKMirror" else 0,
            1 if "arm64-v8a" in r[0] else 0,
            len(r[0]),
        ),
        reverse=True,
    )
    return results[0]


def gh_api(repo: str, path: str, token: str, method: str = "GET", payload: dict | None = None):
    url = f"https://api.github.com/repos/{repo}{path}"
    data = json.dumps(payload).encode("utf-8") if payload is not None else None
    headers = {
        "Authorization": f"Bearer {token}",
        "Accept": "application/vnd.github+json",
        "X-GitHub-Api-Version": "2022-11-28",
        "User-Agent": "aqua-patches-update-tracker",
    }
    if data is not None:
        headers["Content-Type"] = "application/json"
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    with urllib.request.urlopen(req, timeout=20) as resp:
        raw = resp.read()
        return json.loads(raw.decode("utf-8")) if raw else None


def ensure_label(repo: str, token: str) -> None:
    try:
        gh_api(
            repo,
            "/labels",
            token,
            method="POST",
            payload={
                "name": ISSUE_LABEL,
                "color": ISSUE_LABEL_COLOR,
                "description": ISSUE_LABEL_DESC,
            },
        )
    except urllib.error.HTTPError as exc:
        if exc.code != 422:
            raise


def find_tracker_issue(repo: str, token: str) -> dict | None:
    issues = gh_api(
        repo,
        f"/issues?state=open&labels={urllib.parse.quote(ISSUE_LABEL)}&per_page=20",
        token,
    )
    for issue in issues or []:
        if "pull_request" not in issue and issue.get("title") == ISSUE_TITLE:
            return issue
    for issue in issues or []:
        if "pull_request" not in issue:
            return issue
    return None


def parse_state(body: str) -> dict[str, dict]:
    """Parse state JSON; transparently upgrades legacy `{pkg: "ver"}` entries."""
    if not body:
        return {}
    m = STATE_MARKER_RE.search(body)
    if not m:
        return {}
    try:
        parsed = json.loads(m.group(1))
        if not isinstance(parsed, dict):
            return {}
        out: dict[str, dict] = {}
        for k, v in parsed.items():
            if isinstance(v, dict):
                out[str(k)] = v
            elif isinstance(v, str):
                out[str(k)] = {"reported": v}
        return out
    except json.JSONDecodeError:
        return {}


def short_error(text: str, limit: int = 180) -> str:
    line = " ".join((text or "").strip().splitlines())
    return line[: limit - 1] + "…" if len(line) > limit else line


def download_from_apkpure_direct(pkg: str, dl_dir: Path) -> tuple[Path | None, str]:
    """Download the latest APK/XAPK directly from d.apkpure.com without old SDK filtering."""
    url = f"https://d.apkpure.com/b/XAPK/{urllib.parse.quote(pkg)}?version=latest"
    headers = {
        "User-Agent": (
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
            "(KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"
        ),
        "Accept": "*/*",
    }
    try:
        req = urllib.request.Request(url, headers=headers)
        with urllib.request.urlopen(req, timeout=300) as resp:
            cd = resp.headers.get("Content-Disposition") or ""
            fname_m = re.search(r'filename="?([^";]+)"?', cd)
            raw_name = urllib.parse.unquote_plus(fname_m.group(1)) if fname_m else f"{pkg}.xapk"
            ext = Path(raw_name).suffix.lower()
            if ext not in {".apk", ".xapk", ".apkm", ".apks"}:
                ext = ".xapk"
            dest = dl_dir / f"{pkg}{ext}"
            with open(dest, "wb") as out:
                shutil.copyfileobj(resp, out, length=1024 * 1024)
            if dest.stat().st_size < 100_000:
                dest.unlink(missing_ok=True)
                return None, "Downloaded file was too small."
            with open(dest, "rb") as f:
                magic = f.read(2)
            if magic != b"PK":
                dest.unlink(missing_ok=True)
                return None, "Downloaded response was not a valid APK/XAPK archive."
            return dest, ""
    except Exception as exc:
        return None, short_error(str(exc))


def _decode_pureapk_fn(url_str: str) -> str:
    qs = urllib.parse.parse_qs(urllib.parse.urlparse(url_str).query)
    fn = qs.get("_fn", [""])[0]
    if not fn:
        return ""
    try:
        return base64.urlsafe_b64decode(fn + "=" * (-len(fn) % 4)).decode("utf-8", "ignore")
    except Exception:
        return ""


def _archive_supports_arm64(archive_path: Path) -> bool:
    """Return False only when the archive explicitly ships armeabi-v7a without arm64-v8a."""
    try:
        with zipfile.ZipFile(archive_path) as zf:
            names = [n.lower() for n in zf.namelist()]
    except Exception:
        return False
    has_arm64 = any("arm64" in n for n in names)
    if has_arm64:
        return True
    has_armv7 = any("armeabi" in n for n in names)
    return not has_armv7


def download_from_apkpure_v3(
    pkg: str,
    target_ver: str,
    supported: str,
    dl_dir: Path,
) -> tuple[Path | None, str]:
    """Fetch signed download.pureapk.com URLs directly from APKPure's mobile v3 API
    (Android 14 headers, avoids Cloudflare web challenge on d.apkpure.com and old x-sv filters)."""
    api_url = f"https://api.pureapk.com/m/v3/cms/app_version?hl=en-US&package_name={urllib.parse.quote(pkg)}"
    headers = {
        "x-cv": "3204127",
        "x-sv": "34",
        "x-abis": "arm64-v8a,armeabi-v7a",
        "User-Agent": "Dalvik/2.1.0 (Linux; U; Android 14; Pixel 8)",
    }
    try:
        raw = http_get(api_url, timeout=20, extra_headers=headers)
    except Exception as exc:
        return None, f"api.pureapk.com failed: {short_error(str(exc))}"

    candidates: list[tuple[tuple, str, str]] = []
    seen_urls: set[str] = set()
    target_norm = normalize_version(target_ver) if target_ver else ""
    for m in re.finditer(rb"https://download\.pureapk\.com/b/(?:XAPK|APK)/[A-Za-z0-9._:/?=&%-]+", raw):
        us = m.group(0).decode("ascii", "ignore")
        if us in seen_urls:
            continue
        seen_urls.add(us)
        fn = _decode_pureapk_fn(us)
        if not fn or PRE_RELEASE_RE.search(fn):
            continue
        ver_m = re.search(r"_v(\d+(?:\.\d+)+(?:\.r\d+)?(?:-[0-9A-Za-z._-]+)?)", fn, re.IGNORECASE)
        ver = ver_m.group(1) if ver_m else ""
        if not ver or not is_newer(ver, supported):
            continue
        is_exact = 1 if (target_norm and normalize_version(ver) == target_norm) else 0
        is_arm64 = 1 if ("arm64-v8a" in fn or "armeabi-v7a" not in fn) else 0
        is_xapk = 1 if fn.lower().endswith(".xapk") else 0
        score = (is_exact, version_sort_key(ver), is_arm64, is_xapk)
        candidates.append((score, fn, us))

    if not candidates:
        return None, f"No signed URL newer than {supported} found in APKPure v3 API."

    candidates.sort(key=lambda c: c[0], reverse=True)
    last_err = ""
    fallback: tuple[Path, str] | None = None
    # Try up to top 6 matching signed URLs so an armeabi-v7a split listed first does not hide arm64-v8a.
    for idx, (_, fn, dl_url) in enumerate(candidates[:6]):
        ext = Path(fn).suffix.lower()
        if ext not in {".apk", ".xapk", ".apkm", ".apks"}:
            ext = ".xapk"
        dest = dl_dir / f"{pkg}_cand{idx}{ext}"
        try:
            req = urllib.request.Request(dl_url, headers={"User-Agent": headers["User-Agent"]})
            with urllib.request.urlopen(req, timeout=300) as resp:
                with open(dest, "wb") as out:
                    shutil.copyfileobj(resp, out, length=1024 * 1024)
            if dest.stat().st_size < 100_000:
                dest.unlink(missing_ok=True)
                last_err = f"{fn}: file too small"
                continue
            with open(dest, "rb") as f:
                if f.read(2) != b"PK":
                    dest.unlink(missing_ok=True)
                    last_err = f"{fn}: not a valid APK/XAPK archive"
                    continue
            if _archive_supports_arm64(dest):
                final_dest = dl_dir / f"{pkg}{ext}"
                if fallback is not None:
                    fallback[0].unlink(missing_ok=True)
                dest.replace(final_dest)
                return final_dest, fn
            if fallback is None:
                fallback = (dest, fn)
            else:
                dest.unlink(missing_ok=True)
            last_err = f"{fn}: armeabi-v7a only"
        except Exception as exc:
            dest.unlink(missing_ok=True)
            last_err = f"{fn}: {short_error(str(exc))}"
    if fallback is not None:
        final_dest = dl_dir / f"{pkg}{fallback[0].suffix}"
        fallback[0].replace(final_dest)
        return final_dest, fallback[1]
    return None, last_err or "APKPure v3 download failed."


def run_compatibility_test(
    row: dict,
    apkeep_bin: str,
    morphe_jar: str,
    mpp_path: str,
) -> dict:
    """Download latest APK/XAPK from APKPure (mobile v3 signed URL -> direct d.apkpure.com -> apkeep)
    and run Morphe Desktop CLI dry-run patch test."""
    pkg = row["package"]
    supported = row["supported"]
    target_ver = row["latest"]

    tmp_dir = Path(tempfile.mkdtemp(prefix=f"aqua-test-{pkg}-"))
    dl_dir = tmp_dir / "dl"
    dl_dir.mkdir(parents=True, exist_ok=True)
    result_file = tmp_dir / "result.json"
    out_apk = tmp_dir / "patched.apk"

    try:
        # 1) Primary: APKPure mobile v3 API (x-sv: 34) -> signed download.pureapk.com URL (no Cloudflare)
        downloaded, info = download_from_apkpure_v3(pkg, target_ver, supported, dl_dir)
        last_dl_err = ""
        if downloaded:
            print(f"  Downloaded via APKPure v3 API: {info} ({downloaded.stat().st_size // 1024} KB)")
        else:
            print(f"  [warn] APKPure v3 API failed: {info}")
            last_dl_err = info

        # 2) Fallback: direct d.apkpure.com latest endpoint
        if not downloaded:
            downloaded, err2 = download_from_apkpure_direct(pkg, dl_dir)
            if downloaded:
                print(f"  Downloaded via d.apkpure.com: {downloaded.name} ({downloaded.stat().st_size // 1024} KB)")
            else:
                print(f"  [warn] d.apkpure.com failed: {err2}")
                last_dl_err = err2

        # 3) Final fallback: apkeep
        if not downloaded:
            dl_specs = [f"{pkg}@{target_ver}", pkg] if target_ver else [pkg]
            for spec in dl_specs:
                for existing in dl_dir.iterdir():
                    if existing.is_file():
                        existing.unlink()
                cmd = [
                    apkeep_bin,
                    "-a",
                    spec,
                    "-d",
                    "apk-pure",
                    "-o",
                    "acknowledge_dangers=true,arch=arm64-v8a",
                    str(dl_dir),
                ]
                proc = subprocess.run(cmd, capture_output=True, text=True, timeout=300)
                candidates = [
                    p for p in dl_dir.iterdir()
                    if p.is_file() and p.suffix.lower() in {".apk", ".xapk", ".apkm", ".apks"}
                ]
                if candidates:
                    downloaded = candidates[0]
                    print(f"  Downloaded via apkeep: {downloaded.name} ({downloaded.stat().st_size // 1024} KB)")
                    break
                last_dl_err = short_error(proc.stderr or proc.stdout or f"exit {proc.returncode}")
                print(f"  [warn] apkeep ({spec}) failed: {last_dl_err}")

        if not downloaded:
            return {
                "status": "download_failed",
                "version": target_ver,
                "error": last_dl_err or "APKPure did not provide a downloadable bundle.",
            }

        patch_cmd = [
            "java",
            "-Xmx6g",
            "-jar",
            morphe_jar,
            "patch",
            "-p",
            mpp_path,
            "-f",
            "--continue-on-error",
            "--unsigned",
            "-r",
            str(result_file),
            "-o",
            str(out_apk),
            str(downloaded),
        ]
        patch_proc = subprocess.run(patch_cmd, capture_output=True, text=True, timeout=600)

        if not result_file.is_file():
            return {
                "status": "failed",
                "version": target_ver,
                "applied": 0,
                "failed_patches": [
                    {
                        "name": "CLI execution",
                        "error": short_error(patch_proc.stderr or patch_proc.stdout or f"exit {patch_proc.returncode}"),
                    }
                ],
            }

        report = json.loads(result_file.read_text(encoding="utf-8"))
        actual_version = (report.get("packageVersion") or "").strip()
        actual_package = (report.get("packageName") or "").strip()
        applied = report.get("appliedPatches") or []
        failed = report.get("failedPatches") or []
        success = report.get("success") is True

        # A mirror may serve a different build, even one newer than our supported version.
        if (
            actual_package != pkg
            or not VERSION_TOKEN_RE.fullmatch(actual_version)
            or (is_newer(actual_version, supported) and not same_version(actual_version, target_ver))
        ):
            return {
                "status": "source_mismatch",
                "version": actual_version,
                "error": (
                    f"Expected `{pkg}` `{target_ver}`, got `{actual_package or 'unknown'}` "
                    f"`{actual_version or 'unknown'}`. Will retry."
                ),
            }

        if not is_newer(actual_version, supported):
            return {
                "status": "outdated_source",
                "version": actual_version,
                "error": f"APKPure currently provides `{actual_version}` (not newer than `{supported}`).",
            }

        if patch_proc.returncode == 0 and success and not failed and applied:
            return {
                "status": "passed",
                "version": actual_version,
                "applied": len(applied),
                "failed_patches": [],
            }

        failed_summary = [
            {"name": str(fp.get("name", "unknown")), "error": short_error(str(fp.get("error", "")))}
            for fp in failed
        ]
        if not failed_summary:
            fallback = f"CLI exit {patch_proc.returncode}" if patch_proc.returncode else (
                "No patches applied" if not applied else "Patching failed"
            )
            reason = report.get("failureReason") or report.get("failureDetail") or fallback
            failed_summary = [{"name": "Patch engine", "error": short_error(str(reason))}]

        return {
            "status": "failed",
            "version": actual_version,
            "applied": len(applied),
            "failed_patches": failed_summary,
        }
    except subprocess.TimeoutExpired:
        return {
            "status": "failed",
            "version": target_ver,
            "applied": 0,
            "failed_patches": [{"name": "Timeout", "error": "Download or patch test timed out."}],
        }
    except Exception as exc:
        return {
            "status": "failed",
            "version": target_ver,
            "applied": 0,
            "failed_patches": [{"name": "Runner error", "error": short_error(str(exc))}],
        }
    finally:
        shutil.rmtree(tmp_dir, ignore_errors=True)


def insert_version_in_constants(repo_root: Path, app_row: dict, new_version: str) -> bool:
    """Insert new AppTarget at the top of the app's `targets = listOf(...)` block."""
    rel_file = app_row["constants_file"]
    pkg = app_row["package"]
    path = repo_root / rel_file
    text = path.read_text(encoding="utf-8")

    # Locate the Compatibility block matching this app's name
    name_pat = re.escape(app_row["name"])
    marker_re = re.compile(
        rf'Compatibility\(\s*name\s*=\s*"{name_pat}".*?targets\s*=\s*listOf\(\r?\n',
        re.DOTALL,
    )
    m = marker_re.search(text)
    if not m:
        return False

    # Only check for duplicate version inside THIS app's Compatibility block
    next_block_idx = text.find("val COMPATIBILITY_", m.end())
    block_slice = text[m.end() : next_block_idx] if next_block_idx != -1 else text[m.end() :]
    if f'version = "{new_version}"' in block_slice:
        return False

    template = NEW_TARGET_TEMPLATES.get(pkg, '            AppTarget(version = "{version}"),\n')
    snippet = template.format(version=new_version)
    updated = text[: m.end()] + snippet + text[m.end() :]
    path.write_text(updated, encoding="utf-8")
    return True


def run_cmd(cmd: list[str], cwd: Path | None = None, check: bool = True) -> subprocess.CompletedProcess:
    return subprocess.run(cmd, cwd=str(cwd) if cwd else None, capture_output=True, text=True, check=check)


def create_or_update_pr(
    repo: str,
    token: str,
    repo_root: Path,
    base_branch: str,
    passed_items: list[dict],
) -> tuple[int | None, str | None]:
    """Commit passing Constants.kt bumps to a single rolling PR branch and open/update PR."""
    if not passed_items:
        return None, None

    owner = repo.split("/", 1)[0]
    existing = gh_api(
        repo,
        f"/pulls?state=open&head={urllib.parse.quote(owner + ':' + PR_BRANCH)}&base={urllib.parse.quote(base_branch)}",
        token,
    )

    run_cmd(["git", "config", "user.name", "github-actions[bot]"], cwd=repo_root)
    run_cmd(["git", "config", "user.email", "41898282+github-actions[bot]@users.noreply.github.com"], cwd=repo_root)
    run_cmd(["git", "checkout", "-B", PR_BRANCH], cwd=repo_root)
    if existing:
        # This run only contains new test results. Keep changes already in the open PR.
        try:
            run_cmd(["git", "fetch", "origin", PR_BRANCH], cwd=repo_root)
            run_cmd(["git", "merge", "--no-edit", "FETCH_HEAD"], cwd=repo_root)
        except subprocess.CalledProcessError:
            run_cmd(["git", "merge", "--abort"], cwd=repo_root, check=False)
            run_cmd(["git", "checkout", base_branch], cwd=repo_root, check=False)
            raise

    changed_apps: list[dict] = []
    for item in passed_items:
        if insert_version_in_constants(repo_root, item, item["test_version"]):
            changed_apps.append(item)

    if not changed_apps:
        run_cmd(["git", "checkout", base_branch], cwd=repo_root, check=False)
        if existing:
            return existing[0]["number"], existing[0]["html_url"]
        return None, None

    staged_files: set[str] = set()
    for c in changed_apps:
        rel = c.get("constants_file")
        if rel:
            staged_files.add(str(rel))
    if not staged_files:
        staged_files.update(str(rel) for rel in discover_constants_files(repo_root))

    for rel in sorted(staged_files):
        if (repo_root / rel).is_file():
            run_cmd(["git", "add", rel], cwd=repo_root)

    diff_check = run_cmd(["git", "diff", "--cached", "--quiet"], cwd=repo_root, check=False)
    if diff_check.returncode == 0:
        run_cmd(["git", "checkout", base_branch], cwd=repo_root, check=False)
        return None, None

    summary_names = ", ".join(f"{c['name']} {c['test_version']}" for c in changed_apps)
    commit_msg = f"chore: add compatible support for {summary_names}"
    run_cmd(["git", "commit", "-m", commit_msg], cwd=repo_root)
    # An open PR must fast-forward. Only reuse a closed PR branch if its tip has not changed.
    push_flags = [] if existing else ["--force-with-lease"]
    try:
        run_cmd(["git", "push", *push_flags, "origin", PR_BRANCH], cwd=repo_root)
    finally:
        run_cmd(["git", "checkout", base_branch], cwd=repo_root, check=False)

    body_lines = [
        "All patches applied in this compatibility run passed via **Morphe Desktop CLI** (`--continue-on-error --unsigned`).",
        "",
        "| App | Package | Previous | Verified New | Applied Patches |",
        "| :--- | :--- | :--- | :--- | :--- |",
    ]
    if existing:
        previous_body = existing[0].get("body") or ""
        body_lines.extend(line for line in previous_body.splitlines() if line.startswith("| **"))
    for c in changed_apps:
        body_lines.append(
            f"| **{c['name']}** | `{c['package']}` | `{c['supported']}` | **`{c['test_version']}`** | {c['applied']} passed / 0 failed |"
        )
    body_lines.extend(
        [
            "",
            "> **Note:** `gradle.properties` version is intentionally NOT bumped here so merging this PR will only run a test build. Bump `version` when ready to publish a release.",
            "> Please smoke-test runtime UI features (e.g. Liquid Glass / Camera HUD / Facebook `versionCodes`) on a device before releasing.",
        ]
    )
    pr_body = "\n".join(body_lines)

    if existing:
        pr = existing[0]
        gh_api(
            repo,
            f"/pulls/{pr['number']}",
            token,
            method="PATCH",
            payload={"title": PR_TITLE, "body": pr_body},
        )
        return pr["number"], pr["html_url"]

    pr = gh_api(
        repo,
        "/pulls",
        token,
        method="POST",
        payload={
            "title": PR_TITLE,
            "head": PR_BRANCH,
            "base": base_branch,
            "body": pr_body,
        },
    )
    return pr["number"], pr["html_url"]


def build_issue_body(rows: list[dict], state: dict[str, dict], updated_at: str) -> str:
    lines = [
        "This single rolling issue tracks new versions of all apps supported by **Aqua Patches**.",
        "When a new version is found, the workflow downloads it, runs a **Morphe Desktop CLI** patch test, opens/updates a PR if the selected patches pass, or reports failed patches right here.",
        "",
        "| App | Supported | Latest | Auto-test | Status | Links |",
        "| :--- | :--- | :--- | :--- | :--- | :--- |",
    ]
    outdated_count = 0
    for r in rows:
        pkg = r["package"]
        play_url = f"https://play.google.com/store/apps/details?id={pkg}"
        links = [f"[Play]({play_url})"]
        if pkg in APKMIRROR_PAGES:
            links.append(f"[APKMirror]({APKMIRROR_PAGES[pkg]})")
        if pkg in APKPURE_PAGES:
            links.append(f"[APKPure]({APKPURE_PAGES[pkg]})")
        if pkg in APKCUBE_PAGES:
            links.append(f"[APKCube]({APKCUBE_PAGES[pkg]})")

        entry = state.get(pkg, {})
        test_res = entry.get("result", "")
        test_ver = entry.get("tested", "")
        pr_num = entry.get("pr")

        if r["latest"] is None:
            latest_col = "_check failed_"
            test_col = "—"
            status_col = "⚠️ Fetch error"
        elif r["has_update"]:
            outdated_count += 1
            latest_col = f"**`{r['latest']}`** <sub>({r['source']})</sub>"
            status_col = "🆕 Update available"
            if test_res in RETRYABLE_RESULTS and entry.get("reported") == r["latest"]:
                test_col = RETRYABLE_RESULTS[test_res]
            elif same_version(test_ver, r["latest"]):
                if test_res == "passed":
                    test_col = f"✅ PR #{pr_num}" if pr_num else "✅ Pass"
                elif test_res == "failed":
                    test_col = "❌ Patch failed"
                else:
                    test_col = "—"
            else:
                test_col = "⏳ Pending"
        else:
            latest_col = f"`{r['latest']}` <sub>({r['source']})</sub>"
            test_col = "—"
            status_col = "✅ Up to date"

        lines.append(
            f"| **{r['name']}** (`{pkg}`) | `{r['supported']}` | {latest_col} | {test_col} | {status_col} | {' · '.join(links)} |"
        )

    missing_count = sum(r["latest"] is None for r in rows)
    if outdated_count or missing_count:
        summary = f"**Updates available: {outdated_count}. Version checks unavailable: {missing_count}.**"
    else:
        summary = "**All tracked apps are up to date.**"
    lines.extend(["", summary])

    state_json = json.dumps(state, sort_keys=True)
    return (
        "\n".join(lines)
        + f"\n\n<sub>Last status change: {updated_at} · Workflow: `check-app-updates.yml`</sub>\n"
        + f"<!-- aqua-tracker-state: {state_json} -->\n"
    )


def strip_timestamp(body: str) -> str:
    return re.sub(r"\n<sub>Last status change:.*?</sub>\n", "\n", body or "").strip()


def write_gh_output(key: str, value: str) -> None:
    out_path = os.environ.get("GITHUB_OUTPUT")
    if out_path:
        with open(out_path, "a", encoding="utf-8") as f:
            f.write(f"{key}={value}\n")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--dry-run", action="store_true", help="Print tracker output without calling GitHub API")
    parser.add_argument("--check-only", action="store_true", help="Only check versions & set needs_test output")
    parser.add_argument(
        "--scan-file", type=Path,
        help="Write version lookups with --check-only, or reuse them later in the same job",
    )
    parser.add_argument("--test-updates", action="store_true", help="Download APKs, test patches & open/update PR")
    parser.add_argument("--force-retest", action="store_true", help="Re-test even if version was already tested")
    parser.add_argument("--apkeep", default="apkeep", help="Path to apkeep binary")
    parser.add_argument("--morphe-jar", default="", help="Path to morphe-desktop-*-all.jar")
    parser.add_argument("--mpp", default="", help="Path to built patches-*.mpp bundle")
    args = parser.parse_args()

    repo_root = Path.cwd()
    apps = parse_supported_apps(repo_root)
    if not apps:
        print("Error: no apps parsed from Constants.kt", file=sys.stderr)
        return 1

    if args.scan_file and not args.check_only:
        scan = json.loads(args.scan_file.read_text(encoding="utf-8"))
        if set(scan) != {app["package"] for app in apps}:
            parser.error("The scan does not match the current app list")
    else:
        scan = {
            app["package"]: fetch_best_version(app["package"], app["latest_supported"], debug=True)
            for app in apps
        }
        if args.scan_file:
            args.scan_file.write_text(json.dumps(scan), encoding="utf-8")

    rows: list[dict] = []
    for app in apps:
        latest, source, link = scan[app["package"]]
        has_update = bool(latest and is_newer(latest, app["latest_supported"]))
        rows.append(
            {
                **app,
                "supported": app["latest_supported"],
                "latest": latest,
                "source": source,
                "link": link,
                "has_update": has_update,
            }
        )

    now_str = datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M UTC")

    if args.dry_run:
        state = {r["package"]: {"reported": r["latest"] or r["supported"]} for r in rows}
        print(build_issue_body(rows, state, now_str))
        return 0

    repo = os.environ.get("GITHUB_REPOSITORY", "").strip()
    token = os.environ.get("GITHUB_TOKEN", "").strip()
    base_branch = os.environ.get("GITHUB_REF_NAME", "main").strip() or "main"
    if not repo or not token:
        print("Error: GITHUB_REPOSITORY and GITHUB_TOKEN are required.", file=sys.stderr)
        return 1

    ensure_label(repo, token)
    issue = find_tracker_issue(repo, token)
    prev_state = parse_state(issue.get("body", "")) if issue else {}

    pending_tests: list[dict] = []
    for r in rows:
        if not r["has_update"] or not r["latest"]:
            continue
        prev_entry = prev_state.get(r["package"], {})
        prev_tested = prev_entry.get("tested", "")
        prev_result = prev_entry.get("result", "")
        retry_needed = prev_result in RETRYABLE_RESULTS or (
            prev_result == "passed" and not prev_entry.get("pr")
        )
        if args.force_retest or not same_version(prev_tested, r["latest"]) or retry_needed:
            pending_tests.append(r)

    if args.check_only:
        write_gh_output("needs_test", "true" if pending_tests else "false")
        write_gh_output("pending_count", str(len(pending_tests)))
        print(f"Pending app updates needing patch test: {len(pending_tests)}")
        for r in pending_tests:
            print(f"  - {r['name']} ({r['package']}): {r['supported']} -> {r['latest']}")
        return 0

    next_state = {k: dict(v) for k, v in prev_state.items()}
    new_alerts: list[dict] = []
    test_reports: list[dict] = []
    passed_items: list[dict] = []

    for r in rows:
        pkg = r["package"]
        latest = r["latest"]
        supported = r["supported"]
        if not latest:
            continue
        if not r["has_update"]:
            next_state[pkg] = {"reported": supported}
            continue
        prev_entry = prev_state.get(pkg, {})
        if is_newer(latest, prev_entry.get("reported", "")):
            new_alerts.append(r)
        entry = dict(next_state.get(pkg, {}))
        entry["reported"] = latest
        next_state[pkg] = entry

    if args.test_updates and pending_tests:
        if not args.morphe_jar or not args.mpp:
            print("Error: --morphe-jar and --mpp are required with --test-updates.", file=sys.stderr)
            return 1

        for r in pending_tests:
            prev_entry = prev_state.get(r["package"], {})
            prev_result = prev_entry.get("result", "")

            print(f"Testing {r['name']} ({r['package']}) -> {r['latest']}...")
            res = run_compatibility_test(r, args.apkeep, args.morphe_jar, args.mpp)
            print(f"  Result: {res['status']} ({res.get('version')})")

            entry = dict(next_state.get(r["package"], {}))
            entry["reported"] = r["latest"]
            entry.pop("pr", None)
            if res["status"] in RETRYABLE_RESULTS:
                entry.pop("tested", None)
            else:
                entry["tested"] = res["version"]
            entry["result"] = res["status"]
            next_state[r["package"]] = entry

            # Avoid spamming identical retry notices for the same version when a mirror still lags
            is_duplicate_retry = (
                not args.force_retest
                and prev_entry.get("reported") == r["latest"]
                and prev_result == res["status"]
                and res["status"] in RETRYABLE_RESULTS
            )
            item = {**r, **res, "test_version": res.get("version", r["latest"])}
            if not is_duplicate_retry:
                test_reports.append(item)
            if res["status"] == "passed":
                passed_items.append(item)

        if passed_items:
            try:
                pr_num, pr_url = create_or_update_pr(repo, token, repo_root, base_branch, passed_items)
                if pr_num:
                    print(f"Opened/updated PR #{pr_num}: {pr_url}")
                    for item in passed_items:
                        next_state[item["package"]]["pr"] = pr_num
                        item["pr_num"] = pr_num
                        item["pr_url"] = pr_url
            except Exception as exc:
                print(f"[warn] Failed to create/update PR: {exc}", file=sys.stderr)
                for item in passed_items:
                    item["pr_error"] = short_error(str(exc))

    body = build_issue_body(rows, next_state, now_str)

    if issue is None:
        created = gh_api(
            repo,
            "/issues",
            token,
            method="POST",
            payload={"title": ISSUE_TITLE, "body": body, "labels": [ISSUE_LABEL]},
        )
        issue_number = created["number"]
        print(f"Created tracker issue #{issue_number}: {ISSUE_TITLE}")
    else:
        issue_number = issue["number"]
        if strip_timestamp(issue.get("body", "")) != strip_timestamp(body):
            gh_api(repo, f"/issues/{issue_number}", token, method="PATCH", payload={"body": body})
            print(f"Updated tracker issue #{issue_number}.")
        else:
            print(f"No changes for tracker issue #{issue_number}; skipped edit.")

    # Post at most 1 concise comment only when there are new test results or brand-new alerts
    comment_lines: list[str] = []
    if test_reports:
        comment_lines.append("🤖 **Automated compatibility test report:**")
        comment_lines.append("")
        pr_urls_shown: set[str] = set()
        for item in test_reports:
            status = item["status"]
            if status == "passed":
                pr_note = f" → PR #{item['pr_num']}" if item.get("pr_num") else ""
                comment_lines.append(
                    f"- ✅ **{item['name']}** `{item['supported']}` → **`{item['test_version']}`**: "
                    f"**{item['applied']}** applied patches passed{pr_note}."
                )
                if item.get("pr_url"):
                    pr_urls_shown.add(item["pr_url"])
                if item.get("pr_error"):
                    comment_lines.append(f"  - ⚠️ Could not open PR: `{item['pr_error']}`")
            elif status == "failed":
                comment_lines.append(
                    f"- ❌ **{item['name']}** `{item['supported']}` → **`{item['test_version']}`**: "
                    f"{len(item['failed_patches'])} patch(es) failed ({item.get('applied', 0)} passed):"
                )
                for fp in item["failed_patches"][:10]:
                    comment_lines.append(f"  - `{fp['name']}`: {fp['error']}")
            else:
                comment_lines.append(
                    f"- ⏳ **{item['name']}** `{item['supported']}` → **`{item['latest']}`**: "
                    f"{item.get('error', 'Download unavailable on APKPure.')}"
                )
        if pr_urls_shown:
            comment_lines.append("")
            for u in sorted(pr_urls_shown):
                comment_lines.append(f"🔗 Review & merge PR: {u}")
    elif new_alerts:
        comment_lines.append("🆕 **New app version(s) detected:**")
        comment_lines.append("")
        for r in new_alerts:
            dl = f" — [Download]({r['link']})" if r.get("link") else ""
            comment_lines.append(
                f"- **{r['name']}** (`{r['package']}`): `{r['supported']}` → **`{r['latest']}`** ({r['source']}){dl}"
            )

    try:
        pruned = prune_resolved_issue_comments(repo, token, issue_number, rows)
        if pruned:
            print(f"Deleted {pruned} resolved bot comment(s) on issue #{issue_number}.")
    except Exception as exc:
        print(f"[warn] Failed to prune resolved issue comments: {exc}", file=sys.stderr)

    if comment_lines:
        gh_api(
            repo,
            f"/issues/{issue_number}/comments",
            token,
            method="POST",
            payload={"body": "\n".join(comment_lines)},
        )
        print(f"Posted 1 notification comment on issue #{issue_number}.")
    else:
        print("No new alerts or test results to comment.")

    return 0


BOT_COMMENT_PREFIXES = (
    "🤖 **Automated compatibility test report:**",
    "🆕 **New app version(s) detected:**",
)
COMMENT_BULLET_RE = re.compile(r"^- .*?\*\*([^*]+)\*\*.*?→\s*\*\*`([^`]+)`\*\*", re.MULTILINE)


def _is_tracker_bot_comment(comment: dict) -> bool:
    body = (comment.get("body") or "").lstrip()
    if not any(body.startswith(prefix) for prefix in BOT_COMMENT_PREFIXES):
        return False
    user = comment.get("user") or {}
    login = user.get("login")
    if login and login != "github-actions[bot]":
        return False
    return True


def prune_resolved_issue_comments(
    repo: str,
    token: str,
    issue_number: int,
    rows: list[dict],
) -> int:
    """Delete old bot notification comments on the tracker issue whose entries are all resolved."""
    comments = gh_api(repo, f"/issues/{issue_number}/comments?per_page=100", token)
    if not isinstance(comments, list) or not comments:
        return 0

    by_name = {r["name"]: r for r in rows}
    by_pkg = {r["package"]: r for r in rows}

    # Track the latest comment index per app name/package so superseded alerts/failures get cleaned up.
    latest_idx_for_app: dict[str, int] = {}
    parsed: list[tuple[dict, list[tuple[str, str]]]] = []
    for idx, c in enumerate(comments):
        if not _is_tracker_bot_comment(c):
            continue
        body = c.get("body") or ""
        bullets = COMMENT_BULLET_RE.findall(body)
        if not bullets:
            continue
        parsed.append((c, bullets))
        for app_name, _ in bullets:
            latest_idx_for_app[app_name] = len(parsed) - 1

    deleted = 0
    for p_idx, (comment, bullets) in enumerate(parsed):
        all_resolved = True
        for app_name, target_ver in bullets:
            row = by_name.get(app_name)
            if row is None:
                # Fallback: match by package inside the bullet line if renamed.
                body = comment.get("body") or ""
                row = next((r for pkg, r in by_pkg.items() if pkg in body), None)
            if row is None:
                # App was removed from repo -> resolved.
                continue
            supported = row.get("supported") or ""
            is_fixed = bool(supported) and not is_newer(target_ver, supported)
            is_superseded = latest_idx_for_app.get(app_name, p_idx) > p_idx
            if not (is_fixed or is_superseded):
                all_resolved = False
                break

        if all_resolved:
            cid = comment.get("id")
            if cid is not None:
                gh_api(repo, f"/issues/comments/{cid}", token, method="DELETE")
                deleted += 1

    return deleted


if __name__ == "__main__":
    raise SystemExit(main())

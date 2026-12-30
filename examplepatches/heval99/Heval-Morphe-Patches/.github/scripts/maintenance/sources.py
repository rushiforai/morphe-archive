"""Public version sources. Read-only metadata; nothing here downloads an APK.

Every lookup returns {"kind": ok|no-data|error|rate-limited|unavailable, "source", "version", "versionCode",
"developer": bool, "confidence", ...}. `developer` is True only for the developer's own channel (their GitHub
releases, Google Play's public listing). Mirrors (APKPure, F-Droid builds) never confirm an update on their own.
Aptoide is never used.
"""
import os
import re
import shutil
import subprocess
from datetime import datetime, timezone

from .net import HttpError
from .versions import is_prerelease, names_prerelease, newest_version, sort_key, version_key

BREAKER_LIMIT = 3  # consecutive failures that open a provider's circuit for the rest of the run


class Breaker:
    """Per-provider circuit breaker for one run. Rate limits open it at once."""

    def __init__(self, limit=BREAKER_LIMIT):
        self.limit = limit
        self.failures = {}
        self.open = {}

    def allowed(self, source):
        return source not in self.open

    def record(self, source, rec):
        kind = rec.get("kind")
        if kind == "rate-limited":
            self.open[source] = "rate-limited"
        elif kind == "error":
            self.failures[source] = self.failures.get(source, 0) + 1
            if self.failures[source] >= self.limit:
                self.open[source] = f"{self.failures[source]} consecutive errors"
        elif kind in ("ok", "no-data"):
            self.failures[source] = 0


def _failure(source, err):
    if isinstance(err, HttpError) and err.status in (403, 429):
        return {"kind": "rate-limited", "source": source, "error": str(err)[:200]}
    return {"kind": "error", "source": source, "error": str(err)[:200]}


# ---------------------------------------------------------------- GitHub releases (developer channel)

def github_pick(releases, cfg):
    """Latest stable release (not draft, not prerelease, passing the asset/name filters) and, separately, the
    newest prerelease (Brave tags every release as a prerelease first). `version_only` in cfg: the releases tell the
    version, the APK comes from elsewhere (a release without a file still counts, and never offers one)."""
    asset_rx = cfg.get("asset_regex")
    excl = cfg.get("exclude_name_regex")
    stable = pre = None
    stable_rel = None
    for rel in releases:
        if rel.get("draft"):
            continue
        label = f"{rel.get('name') or ''} {rel.get('tag_name') or ''}"
        if excl and re.search(excl, label):
            continue
        if asset_rx and not any(re.search(asset_rx, a.get("name", "")) for a in rel.get("assets", [])):
            continue
        if rel.get("prerelease") or is_prerelease(rel.get("tag_name")) or names_prerelease(rel.get("name")):
            if pre is None or sort_key(rel["tag_name"]) > sort_key(pre):
                pre = rel["tag_name"]
        elif stable is None or sort_key(rel["tag_name"]) > sort_key(stable):
            stable, stable_rel = rel["tag_name"], rel
    if stable is None:
        return {"kind": "no-data", "source": "github", "error": "no stable release matched",
                "prerelease": pre, "developer": True}
    asset = None
    if asset_rx and cfg.get("version_only") is not True:
        asset = next((a for a in stable_rel.get("assets", []) if re.search(asset_rx, a.get("name", ""))), None)
    return {"kind": "ok", "source": "github", "version": stable.lstrip("vV"), "versionCode": None,
            "developer": True, "confidence": "high", "prerelease": pre.lstrip("vV") if pre else None,
            "published": stable_rel.get("published_at"), "version_only": cfg.get("version_only") is True,
            "asset": {"name": asset["name"], "url": asset.get("browser_download_url"), "size": asset.get("size"),
                      "digest": asset.get("digest")} if asset else None}


PAGE = 40


def github_lookup(client, package, cfg):
    try:
        releases = client.json(f"https://api.github.com/repos/{cfg['github']}/releases?per_page={PAGE}", cache=True)
    except HttpError as e:
        return _failure("github", e)
    if not isinstance(releases, list):
        return {"kind": "error", "source": "github", "error": "unexpected releases payload"}
    # "whole": the channel has no stable release left. A full page of nightlies does not tell that (older ones were not
    # read), and neither does a release whose file only has another name than asset_regex expects.
    return dict(github_pick(releases, cfg), whole=len(releases) < PAGE and github_pick(releases, {})["kind"] == "no-data")


# ---------------------------------------------------------------- F-Droid (mirror: F-Droid signs its own builds)

def fdroid_lookup(client, package, _cfg=None):
    try:
        data = client.json(f"https://f-droid.org/api/v1/packages/{package}", cache=True)
    except HttpError as e:
        if e.status == 404:
            return {"kind": "no-data", "source": "fdroid", "error": "not on F-Droid"}
        return _failure("fdroid", e)
    pkgs = (data or {}).get("packages") or []
    if not pkgs:
        return {"kind": "no-data", "source": "fdroid", "error": "no packages"}
    best = max(pkgs, key=lambda p: p.get("versionCode") or 0)
    return {"kind": "ok", "source": "fdroid", "version": best.get("versionName"),
            "versionCode": best.get("versionCode"), "developer": False, "confidence": "medium"}


# ---------------------------------------------------------------- APKPure list via apkeep (mirror)

def parse_apkeep_list(text):
    """Every version apkeep lists. apkeep 1.x prints them on one line ("| 24.06.19, 25.10.23, ..."), older builds
    one per line; the header line carries the package name only."""
    versions = []
    for line in text.splitlines():
        if line.startswith("Versions available"):
            continue
        for v in re.findall(r"(?:^|[\s:,|\[(])v?(\d+(?:\.\d+)+[\w.+\-]*)", line.strip()):
            if v not in versions:
                versions.append(v)
    return versions


def apkpure_lookup(package, apkeep=None, run=subprocess.run, timeout=90):
    exe = apkeep if apkeep is not None else (os.environ.get("APKEEP") or shutil.which("apkeep"))
    if not exe:
        return {"kind": "unavailable", "source": "apkpure", "error": "apkeep not installed"}
    try:
        proc = run([exe, "-l", "-a", package, "-d", "apk-pure"], capture_output=True, timeout=timeout)
    except (OSError, subprocess.TimeoutExpired) as e:
        return {"kind": "error", "source": "apkpure", "error": str(e)[:200]}
    out = (proc.stdout or b"").decode("utf-8", "replace") + "\n" + (proc.stderr or b"").decode("utf-8", "replace")
    if re.search(r"\b429\b|too many requests|rate.?limit", out, re.I):
        return {"kind": "rate-limited", "source": "apkpure", "error": "rate limited"}
    versions = parse_apkeep_list(out)
    if not versions:
        lines = [l for l in out.strip().splitlines() if l.strip() and not l.startswith("Versions available")]
        return {"kind": "error" if proc.returncode else "no-data", "source": "apkpure",
                "error": (lines[0][:200] if proc.returncode and lines else "no versions listed")}
    info = newest_version(versions)
    return {"kind": "ok", "source": "apkpure", "version": info["latest"], "versionCode": None, "developer": False,
            "ordering_confident": info["ordering_confident"], "ordering_notes": info["ordering_notes"],
            "versions_seen": info["versions"][:12], "confidence": "low"}


# ---------------------------------------------------------------- Google Play public listing (developer channel)

def play_lookup(package, scraper=None, country="us"):
    """Public store listing through google-play-scraper when installed. Many apps show "Varies with device";
    that is no-data, not an error. Google also serves a second page format that the library cannot read: then the
    version AND the date, which every listing has, are missing, and `miss` says that the page was not read. The same
    comes back in a country where the app is not offered, hence `country` (config.json, play_country)."""
    if scraper is None:
        try:
            from google_play_scraper import app as scraper  # type: ignore
        except ImportError:
            return {"kind": "unavailable", "source": "play", "error": "google-play-scraper not installed"}
    try:
        info = scraper(package, lang="en", country=country)
    except Exception as e:  # noqa: BLE001 - the library raises many types
        name = type(e).__name__
        if name == "NotFoundError":
            return {"kind": "no-data", "source": "play", "error": "not found on the public listing"}
        if "429" in str(e) or "Too Many" in str(e):
            return {"kind": "rate-limited", "source": "play", "error": str(e)[:200]}
        return {"kind": "error", "source": "play", "error": f"{name}: {str(e)[:160]}"}
    version = (info or {}).get("version")
    listed = _listed((info or {}).get("updated"))
    if not version or version_key(version) is None:
        if listed is None:
            return {"kind": "no-data", "source": "play", "miss": True, "error": "the listing page could not be read"}
        return {"kind": "no-data", "source": "play", "listed": listed, "error": f"listing shows {version!r}"}
    return {"kind": "ok", "source": "play", "version": version, "versionCode": None, "developer": True,
            "confidence": "high", "listed": listed}


def _listed(stamp):
    """The listing's "updated on" as a UTC time, or None."""
    if isinstance(stamp, bool) or not isinstance(stamp, (int, float)) or not 0 < stamp < 10**11:
        return None
    return datetime.fromtimestamp(stamp, timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")

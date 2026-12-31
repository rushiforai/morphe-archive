"""Daily check that the animated art's Apple scrape still works, the same way the app does it
(features/AppleCanvas.java), and that Morphe's AppleMusicCatalog, whose token AppleCanvas asks for
first (features/UpstreamAppleToken.java), still has getToken() and clearToken(String) in the Morphe
version we build against (scripts/patch.ps1's MorpheBundle).
Exits 1 with a report when something is wrong; the GitHub Action then opens an
issue. Standard library only.

    python watcher/apple_token_watch.py
"""
import base64
import json
import os
import re
import socket
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path

# AppleCanvas.UA, so Apple answers with the page the app gets
UA = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0 Mobile Safari/537.36"
# seconds before the second and third try of a request
RETRY_PAUSES = (5, 15)
AMP = "https://amp-api.music.apple.com/v1/catalog/us/"
# A song whose album has had motion art for years; if Apple ever drops it, pick another.
PROBE_TERM = "Taylor Swift Anti-Hero"
PROBE_ALBUM = "Midnights"
MOTION_KEYS = ["motionDetailSquare", "motionSquareVideo1x1", "motionDetailRaw", "motionDetailTall", "motionTallVideo3x4"]
PATCH_PS1 = Path(__file__).resolve().parent.parent / "scripts" / "patch.ps1"
MORPHE_REPO = "MorpheApp/morphe-patches"
CATALOG_PATH = "extensions/music/src/main/java/app/morphe/extension/music/patches/animatedartwork/AppleMusicCatalog.java"
# what UpstreamAppleToken reflects on: name, static, return and parameter types
SIGNATURES = {
    "getToken()": r"\bstatic\s+(?:synchronized\s+)?String\s+getToken\s*\(\s*\)",
    "clearToken(String)": r"\bstatic\s+(?:synchronized\s+)?void\s+clearToken\s*\(\s*(?:final\s+)?String\s+\w+\s*\)",
}

_getaddrinfo = socket.getaddrinfo


def _ipv4_first(host, port, family=0, *args, **kwargs):
    """IPv4 addresses first. In local Docker (Alpine/musl, no IPv6 route) the plain lookup of
    music.apple.com returns only AAAA records, so every connect fails with "Network unreachable"."""
    if family == socket.AF_UNSPEC:
        try:
            return _getaddrinfo(host, port, socket.AF_INET, *args, **kwargs)
        except socket.gaierror:
            pass
    return _getaddrinfo(host, port, family, *args, **kwargs)


socket.getaddrinfo = _ipv4_first


def get(url, bearer=None):
    """The answer's text. A time-out, a lost connection or a 5xx is tried again; a 4xx is an answer."""
    h = {"User-Agent": UA}
    if bearer:
        h.update({"Authorization": "Bearer " + bearer, "Origin": "https://music.apple.com", "Referer": "https://music.apple.com/"})
    elif url.startswith("https://api.github.com/") and os.environ.get("GITHUB_TOKEN"):
        # Unauthenticated, the API allows 60 calls an hour per IP, shared by all of GitHub's runners.
        h["Authorization"] = "Bearer " + os.environ["GITHUB_TOKEN"]
    for pause in (*RETRY_PAUSES, None):
        try:
            with urllib.request.urlopen(urllib.request.Request(url, headers=h), timeout=20) as r:
                return r.read().decode("utf-8")
        except urllib.error.HTTPError as e:  # a URLError too, so it comes first
            if e.code < 500 or pause is None:
                raise
        except (urllib.error.URLError, TimeoutError, ConnectionError):
            if pause is None:
                raise
        time.sleep(pause)


def b64(s):
    return base64.urlsafe_b64decode(s + "=" * (-len(s) % 4)).decode("utf-8")


def scrape_token():
    """AppleCanvas.token(): the web player's JWT from its index script."""
    html = get("https://music.apple.com/us/browse")
    scripts = re.findall(r"/assets/index(?:-legacy)?[~-][A-Za-z0-9_-]+\.js", html)
    if not scripts:
        raise RuntimeError("no /assets/index-*.js script on music.apple.com/us/browse (page layout changed)")
    now = time.time()
    # the labelled token from any script wins: an unlabelled one is only used once all are read
    fallback = None
    for path in scripts:
        js = get("https://music.apple.com" + path)
        for jwt in re.findall(r"ey[A-Za-z0-9_-]+\.ey[A-Za-z0-9_-]+\.[A-Za-z0-9_-]+", js):
            try:
                head, payload = b64(jwt.split(".")[0]), b64(jwt.split(".")[1])
            except Exception:
                continue
            m = re.search(r'"exp"\s*:\s*(\d+)', payload)
            if not m or int(m.group(1)) <= now:
                continue
            if "WebPlayKid" in head or "AMPWebPlay" in payload:
                return jwt, int(m.group(1)), "web player token"
            fallback = fallback or (jwt, int(m.group(1)), "fallback token (not labelled WebPlayKid/AMPWebPlay)")
    if fallback:
        return fallback
    raise RuntimeError(f"no unexpired token in {len(scripts)} index script(s)")


def motion(ev):
    for k in MOTION_KEYS:
        a = (ev or {}).get(k) or {}
        for f in ("video", "videoUrl", "hlsUrl", "url"):
            if a.get(f):
                return k, a[f]
    return None


def check_scrape(report):
    token, exp, kind = scrape_token()
    report.append(f"token: {kind}, expires {time.strftime('%Y-%m-%d', time.gmtime(exp))}")
    root = json.loads(get(AMP + "search?types=songs&limit=10&extend=editorialVideo&include=albums&term="
                          + urllib.parse.quote(PROBE_TERM), token))
    hits = (((root.get("results") or {}).get("songs") or {}).get("data")) or []
    if not hits:
        raise RuntimeError(f"search for '{PROBE_TERM}' returned no songs")
    song = next((h for h in hits if PROBE_ALBUM.lower() in h["attributes"].get("albumName", "").lower()), hits[0])
    report.append(f"search: {len(hits)} songs, using '{song['attributes']['name']}' on '{song['attributes'].get('albumName')}'")
    found = motion(song["attributes"].get("editorialVideo"))
    if not found:
        album_id = ((((song.get("relationships") or {}).get("albums") or {}).get("data")) or [{}])[0].get("id")
        if not album_id:  # as the app does: the album id from the song's url
            m = re.search(r"/album/[^?]*/(\d+)", song["attributes"].get("url", ""))
            album_id = m and m.group(1)
        if not album_id:
            raise RuntimeError("song has no album relationship (response shape changed)")
        album = json.loads(get(AMP + f"albums/{album_id}?extend=editorialVideo", token))["data"][0]["attributes"]
        found = motion(album.get("editorialVideo"))
        if not found:
            raise RuntimeError(f"album '{album.get('name')}' has no motion art in any of {MOTION_KEYS} "
                               f"(editorialVideo keys: {sorted((album.get('editorialVideo') or {}).keys())})")
    key, url = found
    if ".m3u8" not in url:
        raise RuntimeError(f"motion art {key} is not an HLS playlist any more: {url[:120]}")
    playlist = get(url)
    if "#EXTM3U" not in playlist:
        raise RuntimeError(f"motion art playlist did not load as HLS: {url[:120]}")
    report.append(f"motion art: {key}, HLS playlist ok")


def morphe_version():
    """The Morphe patches version we build against: patch.ps1's default MorpheBundle (patches-X.Y.Z.mpp)."""
    m = re.search(r"patches-(\d+\.\d+\.\d+)\.mpp", PATCH_PS1.read_text(encoding="utf-8"))
    if not m:
        raise RuntimeError(f"no patches-X.Y.Z.mpp in {PATCH_PS1.name}")
    return m.group(1)


def check_catalog(report, problems):
    """Morphe's AppleMusicCatalog.java at our version still has the token methods UpstreamAppleToken calls."""
    version = morphe_version()
    url = (f"https://api.github.com/repos/{MORPHE_REPO}/contents/" + urllib.parse.quote(CATALOG_PATH)
           + "?ref=v" + version)
    source = base64.b64decode(json.loads(get(url))["content"]).decode("utf-8")
    missing = [name for name, pattern in SIGNATURES.items() if not re.search(pattern, source)]
    if missing:
        problems.append(f"Morphe v{version}'s AppleMusicCatalog has no {', '.join(missing)} any more: "
                        "UpstreamAppleToken falls back to our own scrape. Follow the new shape in "
                        "features/UpstreamAppleToken.java.")
    else:
        report.append(f"Morphe v{version}: AppleMusicCatalog has {', '.join(SIGNATURES)}")


def main():
    report, problems = [], []
    try:
        check_scrape(report)
    except Exception as e:
        problems.append(f"Apple scrape broken: {e}")

    try:
        check_catalog(report, problems)
    except Exception as e:
        if getattr(e, "code", None) == 404:
            # the version's tag or the file is gone (moved, renamed, made private): the check would be blind
            problems.append(f"Morphe's AppleMusicCatalog unreadable ({e}): check CATALOG_PATH and the tag.")
        else:
            report.append(f"Morphe catalog: could not check ({e})")  # GitHub hiccup (rate limit)

    print("\n".join(report))
    if problems:
        print("\nPROBLEMS:\n- " + "\n- ".join(problems))
        sys.exit(1)
    print("\nall good")


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Download a stock APK/APKM/XAPK into `.tmp/<app>/<version>/in/`.

The target version defaults to the newest one reported by the same sources as
`tools/check_updates.py`. The downloader reads the last accepted stock artifact for
the app from `.tmp/<app>/<old-version>/in/` and picks the APKMirror variant with the
same container, ABI, DPI and language-split layout. Uptodown and APKPure have one
package per version, so they are used as fallbacks when the same arm64/universal
shape is available.

Sources, in order:
    1. APKMirror (variant-matched APK/APKM)
    2. Uptodown (APK/XAPK via the public app API)
    3. APKPure (APK/XAPK direct export)
    4. GitHub releases, for apps published there (Projectivy Launcher)

Requests are paced per host and transient failures are retried with backoff. If a
source fails or is rate-limited, the request falls back to the next source; if every
source fails, the script prints the listing links, the previous variant description,
and the folder to drop a manual download into.

Usage:
    python3 tools/download_app.py <app> [version]
    python3 tools/download_app.py <app> [version] --source apkmirror
    python3 tools/download_app.py <app> [version] --links
    python3 tools/download_app.py <app> [version] --dry-run

`<app>` accepts the Kotlin folder (`chesscom`), the `.tmp` folder (`chess_com`), the
display name (`Chess.com`) or the package name (`com.chess`). `--links` skips the
download and prints the manual links; `--dry-run` resolves the source and variant
without downloading the file.

Before downloading, the requested version is compared with the latest version known
from the cached `check_updates.py` snapshot (or a live check if the cache is old/absent).
If a newer version exists, the download is refused unless `--allow-older` is passed, so
patch work does not accidentally target an already-superseded build.

Exit codes:
    0  downloaded (or already present), or --links/--dry-run completed
    1  automatic download failed (manual links printed) or the requested version is older
    2  usage / app lookup error
"""

import argparse
import functools
import hashlib
import hmac
import html
import http.client
import io
import json
import re
import secrets
import shlex
import struct
import sys
import threading
import time
import urllib.error
import urllib.parse
import urllib.request
import zipfile
from dataclasses import dataclass, field, replace
from pathlib import Path

from check_updates import (
    GITHUB_REPOS,
    LISTINGS,
    App,
    Listing,
    SourceError,
    apkpure_version_from_page,
    cached_latest_version,
    cached_versions,
    compare_versions,
    discover_apps,
    format_age,
    parse_apkmirror_feed,
    split_version,
    uptodown_page_url,
    uptodown_version_from_page,
)

ROOT = Path(__file__).resolve().parent.parent
TMP_ROOT = ROOT / ".tmp"

DESKTOP_UA = (
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 "
    "(KHTML, like Gecko) Chrome/126.0 Safari/537.36"
)
MOBILE_UA = (
    "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 "
    "(KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36"
)
UPTODOWN_API_UA = "Dalvik/2.1.0 (Linux; U; Android 16; Pixel 8 Pro Build/BP4A.260205.001)"
UPTODOWN_API = "https://www.uptodown.app"
UPTODOWN_HMAC_KEY = b"MDGMXUMdvHJBG/vjdFgmqX6LUdy7ecfwvYNd0gyfOCs="
REQUEST_TIMEOUT = 30

APKMIRROR_HEADERS = {
    "User-Agent": MOBILE_UA,
    "Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8",
    "Accept-Language": "en-US,en;q=0.9",
}
DEFAULT_HEADERS = {
    "User-Agent": DESKTOP_UA,
    "Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8",
    "Accept-Language": "en-US,en;q=0.9",
}

# Per-host minimum gap between requests, in seconds. APKMirror rate-limits, and the
# other mirrors can as well, so even a single run stays deliberately slow.
HOST_DELAYS = (
    ("apkmirror.com", 1.5),
    ("apkpure.com", 1.0),
    ("uptodown.com", 0.8),
    ("uptodown.app", 0.8),
    ("api.github.com", 0.5),
)
DEFAULT_HOST_DELAY = 0.5

TMP_DIRS = {
    "atvtools": "atvTools",
    "calm": "calm",
    "chesscom": "chess_com",
    "duolingo": "duolingo",
    "foldersync": "foldersync",
    "imdb": "imdb",
    "notesnook": "notesnook",
    "nova": "nova_launcher",
    "nytgames": "nyt_games",
    "nzb360": "nzb360",
    "oneweather": "1weather",
    "projectivy": "projectivy_launcher",
    "sleep": "sleep_as_android",
    "snorelab": "snorelab",
    "solidexplorer": "solid_explorer",
    "sparkle": "sparkle_tv",
    "symfonium": "symfonium",
    "trakt": "trakt",
    "yahoofinance": "yahoofinance",
}

# Uptodown's Solid Explorer bundles include the on-demand modules (FTP, pCloud, S3, WebFS).
PREFERRED_SOURCES = {"solidexplorer": "uptodown"}

ALLOWED_HOSTS = {
    "apkmirror": ("apkmirror.com",),
    # APKMirror's download.php redirects the final file download to a presigned URL in
    # APKMirror's Cloudflare R2 account; metadata requests stay on apkmirror.com. Pin the
    # account host (the R2 subdomain) rather than all of r2.cloudflarestorage.com.
    "apkmirror_download": (
        "apkmirror.com",
        "eb5e7388c3df147b74dd2379b7cf8323.r2.cloudflarestorage.com",
    ),
    "apkpure": ("apkpure.com",),
    "apkpure_download": ("apkpure.com", "winudf.com"),
    "uptodown": ("uptodown.com", "uptodown.net"),
    "uptodown_api": ("uptodown.app",),
    "github_api": ("api.github.com",),
    "github": ("github.com", "githubusercontent.com"),
}
ALL_KNOWN_HOSTS = tuple(
    dict.fromkeys(host for hosts in ALLOWED_HOSTS.values() for host in hosts)
)

ALL_ARCHES = {"arm64-v8a", "armeabi-v7a", "x86", "x86_64"}
ARCH_ORDER = ["arm64-v8a", "armeabi-v7a", "x86", "x86_64"]
DPI_NAMES = {
    "ldpi": 120,
    "mdpi": 160,
    "tvdpi": 213,
    "hdpi": 240,
    "xhdpi": 320,
    "xxhdpi": 480,
    "xxxhdpi": 640,
}
DPI_SPLITS = set(DPI_NAMES)
LANG_RE = re.compile(r"^[a-z]{2,3}(?:_[A-Z]{2})?$")
ANDROID_API = {
    "2.1": 7,
    "2.2": 8,
    "2.3": 9,
    "3.0": 11,
    "4.0": 14,
    "4.1": 16,
    "4.2": 17,
    "4.3": 18,
    "4.4": 19,
    "5.0": 21,
    "5.1": 22,
    "6.0": 23,
    "7.0": 24,
    "7.1": 25,
    "8.0": 26,
    "8.1": 27,
    "9.0": 28,
    "10": 29,
    "11": 30,
    "12": 31,
    "12L": 32,
    "13": 33,
    "14": 34,
    "15": 35,
    "16": 36,
    "17": 37,
}


class FetchError(Exception):
    def __init__(self, message: str, status: int | None = None) -> None:
        super().__init__(message)
        self.status = status


class SourceUnavailable(Exception):
    """This source cannot supply the requested version/variant; try the next one."""


def _host_delay(host: str) -> float:
    for suffix, delay in HOST_DELAYS:
        if host == suffix or host.endswith("." + suffix):
            return delay
    return DEFAULT_HOST_DELAY


def validate_url(url: str, allowed_hosts: tuple[str, ...]) -> str:
    parts = urllib.parse.urlsplit(url)
    if parts.scheme != "https":
        raise FetchError(f"refusing non-HTTPS URL: {url}")
    host = (parts.hostname or "").casefold()
    if not host:
        raise FetchError(f"URL has no host: {url}")
    if parts.port not in (None, 443):
        raise FetchError(f"refusing non-standard port: {url}")
    if not any(host == suffix or host.endswith("." + suffix) for suffix in allowed_hosts):
        raise FetchError(f"refusing URL for unapproved host {host}")
    return url


class _NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        return None


_NO_REDIRECT_OPENER = urllib.request.build_opener(_NoRedirect())


class Fetcher:
    """Small paced HTTP client with allowlisted hosts, bounded retries and downloads."""

    def __init__(self) -> None:
        self._lock = threading.Lock()
        self._next: dict[str, float] = {}

    def _wait(self, url: str) -> None:
        host = urllib.parse.urlsplit(url).hostname or ""
        delay = _host_delay(host)
        with self._lock:
            now = time.monotonic()
            slot = self._next.get(host, 0.0)
            wait = max(0.0, slot - now)
            self._next[host] = max(now, slot) + delay
        if wait:
            time.sleep(wait)

    def _open(
        self,
        url: str,
        headers: dict[str, str],
        data: bytes | None,
        method: str | None,
        timeout: float,
        allowed_hosts: tuple[str, ...],
        allow_redirects: bool,
    ):
        current = validate_url(url, allowed_hosts)
        current_headers = dict(headers)
        original_host = urllib.parse.urlsplit(current).hostname or ""
        for _hop in range(6):
            self._wait(current)
            request = urllib.request.Request(
                current,
                data=data if _hop == 0 else None,
                headers=current_headers,
                method=method if _hop == 0 else "GET",
            )
            try:
                return _NO_REDIRECT_OPENER.open(request, timeout=timeout)
            except urllib.error.HTTPError as error:
                if error.code not in (301, 302, 303, 307, 308):
                    raise
                location = error.headers.get("Location")
                error.close()
                if not allow_redirects:
                    raise FetchError(
                        f"unexpected redirect (HTTP {error.code})", status=error.code
                    ) from error
                if data is not None:
                    raise FetchError("refusing redirect for a request with a body") from error
                if not location:
                    raise FetchError(f"HTTP {error.code} without Location") from error
                next_url = urllib.parse.urljoin(current, location)
                validate_url(next_url, allowed_hosts)
                next_host = urllib.parse.urlsplit(next_url).hostname or ""
                if next_host != original_host:
                    current_headers.pop("Authorization", None)
                    current_headers.pop("authorization", None)
                current = next_url
        raise FetchError("too many redirects")

    @staticmethod
    def _retry_delay(error: urllib.error.HTTPError, attempt: int) -> float:
        delay = 5.0 * (attempt + 1)
        retry_after = error.headers.get("Retry-After")
        if retry_after and retry_after.isdigit():
            delay = max(delay, min(float(retry_after), 30.0))
        return delay

    def request(
        self,
        url: str,
        headers: dict[str, str] | None = None,
        data: bytes | None = None,
        method: str | None = None,
        timeout: float = REQUEST_TIMEOUT,
        allowed_hosts: tuple[str, ...] = ALL_KNOWN_HOSTS,
        allow_redirects: bool = True,
    ) -> tuple[bytes, dict[str, str], str]:
        merged = dict(DEFAULT_HEADERS)
        if headers:
            merged.update(headers)
        last_error: Exception | None = None
        for attempt in range(3):
            try:
                with self._open(
                    url,
                    merged,
                    data,
                    method,
                    timeout,
                    allowed_hosts,
                    allow_redirects,
                ) as response:
                    body = response.read()
                    response_headers = {k.lower(): v for k, v in response.headers.items()}
                    return body, response_headers, response.geturl()
            except urllib.error.HTTPError as error:
                if error.code in (429, 500, 502, 503, 504) and attempt < 2:
                    last_error = error
                    time.sleep(self._retry_delay(error, attempt))
                    continue
                if error.code == 403:
                    raise FetchError(
                        "HTTP 403 (blocked or rate-limited)", status=403
                    ) from error
                raise FetchError(f"HTTP {error.code}", status=error.code) from error
            except (urllib.error.URLError, TimeoutError, OSError, http.client.HTTPException) as error:
                last_error = error
                if attempt < 2:
                    time.sleep(5.0 * (attempt + 1))
                    continue
                raise FetchError(str(error)) from error
        raise FetchError(str(last_error))

    def text(
        self,
        url: str,
        headers: dict[str, str] | None = None,
        allowed_hosts: tuple[str, ...] = ALL_KNOWN_HOSTS,
        allow_redirects: bool = True,
    ) -> tuple[str, str]:
        body, response_headers, final = self.request(
            url,
            headers=headers,
            allowed_hosts=allowed_hosts,
            allow_redirects=allow_redirects,
        )
        charset = "utf-8"
        content_type = response_headers.get("content-type", "")
        match = re.search(r"charset=([^\s;]+)", content_type)
        if match:
            charset = match.group(1).strip('"')
        try:
            return body.decode(charset, errors="replace"), final
        except LookupError as error:
            raise FetchError(f"unknown response charset {charset!r}") from error

    def download(
        self,
        url: str,
        staging: Path,
        headers: dict[str, str] | None = None,
        expected_sha256: str | None = None,
        allowed_hosts: tuple[str, ...] = ALL_KNOWN_HOSTS,
        allow_redirects: bool = True,
    ) -> tuple[int, str, dict[str, str]]:
        merged = dict(DEFAULT_HEADERS)
        if headers:
            merged.update(headers)
        merged.setdefault("Accept", "*/*")
        last_error: Exception | None = None
        for attempt in range(3):
            try:
                digest = hashlib.sha256()
                size = 0
                response_headers: dict[str, str] = {}
                with self._open(
                    url,
                    merged,
                    None,
                    None,
                    120,
                    allowed_hosts,
                    allow_redirects,
                ) as response:
                    response_headers = {
                        k.lower(): v for k, v in response.headers.items()
                    }
                    with open(staging, "wb") as output:
                        while True:
                            chunk = response.read(1024 * 1024)
                            if not chunk:
                                break
                            output.write(chunk)
                            digest.update(chunk)
                            size += len(chunk)
                actual = digest.hexdigest()
                if expected_sha256 and actual.casefold() != expected_sha256.casefold():
                    raise FetchError(
                        f"sha256 mismatch (expected {expected_sha256}, got {actual})"
                    )
                return size, actual, response_headers
            except FetchError:
                staging.unlink(missing_ok=True)
                raise
            except urllib.error.HTTPError as error:
                staging.unlink(missing_ok=True)
                if error.code in (429, 500, 502, 503, 504) and attempt < 2:
                    last_error = error
                    time.sleep(self._retry_delay(error, attempt))
                    continue
                if error.code == 403:
                    raise FetchError(
                        "HTTP 403 (blocked or rate-limited)", status=403
                    ) from error
                raise FetchError(f"HTTP {error.code}", status=error.code) from error
            except (urllib.error.URLError, TimeoutError, OSError, http.client.HTTPException) as error:
                staging.unlink(missing_ok=True)
                last_error = error
                if attempt < 2:
                    time.sleep(5.0 * (attempt + 1))
                    continue
                raise FetchError(str(error)) from error
            except BaseException:
                staging.unlink(missing_ok=True)
                raise
        staging.unlink(missing_ok=True)
        raise FetchError(str(last_error))


# ---------------------------------------------------------------------------
# Artifact classification / previous variant


@dataclass(frozen=True)
class VariantProfile:
    path: Path
    kind: str  # "bundle" or "apk"
    arch: tuple[str, ...]
    dpis: tuple[int, ...]
    langs: tuple[str, ...]
    split_count: int
    name: str

    def describe(self) -> str:
        if self.kind == "apk":
            arch = ", ".join(self.arch) if self.arch else "no native libs"
            return f"APK, {arch}, nodpi ({self.name})"
        arches = "universal" if set(self.arch) == ALL_ARCHES else ", ".join(self.arch)
        dpi = "nodpi" if not self.dpis else "+".join(str(d) for d in self.dpis) + "dpi"
        langs = f"{len(self.langs)} language splits" if self.langs else "no language splits"
        return (
            f"bundle, {arches}, {dpi}, {langs}, "
            f"{self.split_count} splits ({self.name})"
        )


def _read_len8(data: bytes, pos: int) -> tuple[int, int]:
    if pos >= len(data):
        raise ValueError("truncated string length")
    value = data[pos]
    pos += 1
    if value & 0x80:
        if pos >= len(data):
            raise ValueError("truncated string length")
        value = ((value & 0x7F) << 8) | data[pos]
        pos += 1
    return value, pos


def _read_len16(data: bytes, pos: int) -> tuple[int, int]:
    if pos + 2 > len(data):
        raise ValueError("truncated string length")
    value = struct.unpack_from("<H", data, pos)[0]
    pos += 2
    if value & 0x8000:
        if pos + 2 > len(data):
            raise ValueError("truncated string length")
        value = ((value & 0x7FFF) << 16) | struct.unpack_from("<H", data, pos)[0]
        pos += 2
    return value, pos


def _parse_string_pool(data: bytes, chunk_pos: int, header_size: int, chunk_size: int) -> list[str]:
    base = chunk_pos
    if header_size < 28 or base + header_size > len(data) or base + chunk_size > len(data):
        raise ValueError("invalid Android string pool header")
    string_count, _style_count, flags, strings_start, _styles_start = struct.unpack_from(
        "<IIIII", data, base + 8
    )
    offsets_end = base + header_size + 4 * string_count
    if offsets_end > base + chunk_size or offsets_end > len(data):
        raise ValueError("Android string pool offset table is truncated")
    offsets = [
        struct.unpack_from("<I", data, base + header_size + 4 * index)[0]
        for index in range(string_count)
    ]
    utf8 = bool(flags & 0x100)
    data_base = base + strings_start
    strings: list[str] = []
    for offset in offsets:
        pos = data_base + offset
        if pos >= len(data):
            raise ValueError("string pool offset out of range")
        if utf8:
            _utf16_len, pos = _read_len8(data, pos)
            byte_len, pos = _read_len8(data, pos)
            if pos + byte_len > len(data):
                raise ValueError("string pool entry out of range")
            raw = data[pos : pos + byte_len]
            strings.append(raw.decode("utf-8", errors="replace"))
        else:
            char_len, pos = _read_len16(data, pos)
            end = pos + char_len * 2
            if end > len(data):
                raise ValueError("string pool entry out of range")
            strings.append(data[pos:end].decode("utf-16le", errors="replace"))
    return strings


def parse_android_manifest(data: bytes) -> dict[str, str]:
    if len(data) < 8:
        raise ValueError("AndroidManifest.xml is empty")
    strings: list[str] = []
    pos = 0
    while pos + 8 <= len(data):
        chunk_type, header_size, chunk_size = struct.unpack_from("<HHI", data, pos)
        if chunk_size < 8 or pos + chunk_size > len(data):
            raise ValueError("invalid Android binary XML chunk")
        if chunk_type == 0x0003:
            if header_size < 8:
                raise ValueError("invalid Android XML header")
            pos += header_size
            continue
        if chunk_type == 0x0001:
            strings = _parse_string_pool(data, pos, header_size, chunk_size)
        elif chunk_type == 0x0102:
            ext = pos + header_size
            if ext + 20 > len(data):
                raise ValueError("truncated AndroidManifest start element")
            (
                _ns_index,
                name_index,
                attribute_start,
                attribute_size,
                attribute_count,
                _id_index,
                _class_index,
                _style_index,
            ) = struct.unpack_from("<IIHHHHHH", data, ext)
            element_name = strings[name_index] if name_index < len(strings) else ""
            if element_name == "manifest":
                if attribute_size < 20:
                    raise ValueError("invalid AndroidManifest attribute size")
                attrs: dict[str, str] = {}
                attr_base = ext + attribute_start
                for index in range(attribute_count):
                    offset = attr_base + index * attribute_size
                    if offset + 20 > len(data):
                        raise ValueError("truncated AndroidManifest attribute")
                    _attr_ns, attr_name, raw_value = struct.unpack_from(
                        "<III", data, offset
                    )
                    _size, _res0, data_type, typed_data = struct.unpack_from(
                        "<HBBI", data, offset + 12
                    )
                    key = strings[attr_name] if attr_name < len(strings) else ""
                    if raw_value != 0xFFFFFFFF and raw_value < len(strings):
                        value = strings[raw_value]
                    elif data_type == 0x03 and typed_data < len(strings):
                        value = strings[typed_data]
                    elif data_type == 0x12:
                        value = "true" if typed_data else "false"
                    elif data_type == 0x10:
                        value = str(struct.unpack("<i", struct.pack("<I", typed_data))[0])
                    else:
                        value = str(typed_data)
                    if key:
                        attrs[key] = value
                return attrs
        pos += chunk_size
    raise ValueError("manifest element not found in AndroidManifest.xml")


def read_manifest_attrs(path: Path, kind: str) -> dict[str, str]:
    with zipfile.ZipFile(path) as archive:
        names = archive.namelist()
        if kind == "bundle":
            inner_apks = [name for name in names if name.lower().endswith(".apk")]
            base_apks = [
                name
                for name in inner_apks
                if not re.match(r"^(?:split_)?config[._]", Path(name).name)
            ]
            if not base_apks:
                raise ValueError("bundle has no base APK")
            base_apks.sort(
                key=lambda name: (Path(name).name.casefold() != "base.apk", len(name), name)
            )
            base_name = base_apks[0]
            manifest = None
            for name in inner_apks:
                raw = archive.read(name)
                try:
                    with zipfile.ZipFile(io.BytesIO(raw)) as member:
                        if not member.namelist():
                            raise ValueError(f"split APK {name} is empty")
                        if name == base_name and "AndroidManifest.xml" in member.namelist():
                            manifest = member.read("AndroidManifest.xml")
                except zipfile.BadZipFile as error:
                    raise ValueError(f"unreadable split APK {name}: {error}") from error
            if manifest is None:
                raise ValueError("bundle base APK has no AndroidManifest.xml")
        else:
            if "AndroidManifest.xml" not in names:
                raise ValueError("APK has no AndroidManifest.xml")
            manifest = archive.read("AndroidManifest.xml")
    return parse_android_manifest(manifest)


def _apk_signer_sha256_from_bytes(data: bytes) -> str | None:
    """Return the SHA-256 of the first APK v2/v3 signing certificate, if present."""
    try:
        eocd = data.rfind(b"PK\x05\x06")
        if eocd < 0 or eocd + 22 > len(data):
            return None
        central_offset = struct.unpack_from("<I", data, eocd + 16)[0]
        if central_offset < 24 or central_offset > len(data):
            return None
        if data[central_offset - 16 : central_offset] != b"APK Sig Block 42":
            return None
        footer_size = struct.unpack_from("<Q", data, central_offset - 24)[0]
        block_start = central_offset - footer_size - 8
        if block_start < 0 or block_start + 8 > len(data):
            return None
        if struct.unpack_from("<Q", data, block_start)[0] != footer_size:
            return None
        pos = block_start + 8
        end = central_offset - 24
        while pos + 12 <= end:
            pair_length = struct.unpack_from("<Q", data, pos)[0]
            if pair_length < 4 or pos + 8 + pair_length > end:
                break
            block_id = struct.unpack_from("<I", data, pos + 8)[0]
            value = data[pos + 12 : pos + 8 + pair_length]
            if block_id in (0x7109871A, 0xF05368C0):
                cert = _first_signer_certificate(value)
                if cert:
                    return hashlib.sha256(cert).hexdigest()
            pos += 8 + pair_length
    except (IndexError, struct.error):
        return None
    return None


def _first_signer_certificate(value: bytes) -> bytes | None:
    try:
        offset = 0
        signers_length = struct.unpack_from("<I", value, offset)[0]
        offset += 4
        if signers_length == 0 or offset + 4 > len(value):
            return None
        signer_length = struct.unpack_from("<I", value, offset)[0]
        offset += 4
        signer_end = min(len(value), offset + signer_length)
        if offset + 4 > signer_end:
            return None
        signed_data_length = struct.unpack_from("<I", value, offset)[0]
        offset += 4
        signed_end = min(signer_end, offset + signed_data_length)
        if offset + 4 > signed_end:
            return None
        digests_length = struct.unpack_from("<I", value, offset)[0]
        offset += 4 + digests_length
        if offset + 4 > signed_end:
            return None
        certs_length = struct.unpack_from("<I", value, offset)[0]
        offset += 4
        certs_end = min(signed_end, offset + certs_length)
        if offset + 4 > certs_end:
            return None
        cert_length = struct.unpack_from("<I", value, offset)[0]
        offset += 4
        if cert_length == 0 or offset + cert_length > certs_end:
            return None
        return value[offset : offset + cert_length]
    except (IndexError, struct.error):
        return None


def signer_sha256(path: Path, kind: str) -> str | None:
    with zipfile.ZipFile(path) as archive:
        if kind == "bundle":
            names = archive.namelist()
            base_apks = [
                name
                for name in names
                if name.lower().endswith(".apk")
                and not re.match(r"^(?:split_)?config[._]", Path(name).name)
            ]
            if not base_apks:
                return None
            base_apks.sort(
                key=lambda name: (Path(name).name.casefold() != "base.apk", len(name), name)
            )
            data = archive.read(base_apks[0])
        else:
            data = path.read_bytes()
    return _apk_signer_sha256_from_bytes(data)


def classify_artifact(
    path: Path, expected_kind: str | None = None
) -> VariantProfile:
    with zipfile.ZipFile(path) as archive:
        names = archive.namelist()
    if not names:
        raise ValueError("archive is empty")
    ext = path.suffix.lower()
    inner_apks = [Path(name).name for name in names if name.lower().endswith(".apk")]
    if expected_kind is not None:
        is_bundle = expected_kind == "bundle"
    else:
        is_bundle = ext in (".apkm", ".xapk", ".apks") or (
            inner_apks and "AndroidManifest.xml" not in names
        )
    if is_bundle:
        arch: set[str] = set()
        dpis: set[int] = set()
        langs: set[str] = set()
        split_count = 0
        for name in inner_apks:
            stem = re.sub(r"^(?:split_)?config[._]", "", name)
            stem = re.sub(r"\.apk$", "", stem, flags=re.I)
            if not re.match(r"^(?:split_)?config[._]", name):
                continue
            split_count += 1
            if stem in ("arm64_v8a", "arm64-v8a"):
                arch.add("arm64-v8a")
            elif stem in ("armeabi_v7a", "armeabi-v7a"):
                arch.add("armeabi-v7a")
            elif stem == "x86_64":
                arch.add("x86_64")
            elif stem == "x86":
                arch.add("x86")
            elif stem in DPI_SPLITS:
                dpis.add(DPI_NAMES[stem])
            elif stem != "nodpi" and LANG_RE.match(stem):
                langs.add(stem)
        return VariantProfile(
            path=path,
            kind="bundle",
            arch=tuple(sorted(arch)),
            dpis=tuple(sorted(dpis)),
            langs=tuple(sorted(langs)),
            split_count=split_count,
            name=path.name,
        )

    libs = sorted(
        {
            name.split("/")[1]
            for name in names
            if name.startswith("lib/") and len(name.split("/")) > 2
        }
    )
    return VariantProfile(
        path=path,
        kind="apk",
        arch=tuple(libs),
        dpis=(),
        langs=(),
        split_count=0,
        name=path.name,
    )


def stock_files(in_dir: Path) -> list[Path]:
    if not in_dir.is_dir():
        return []
    return sorted(
        path
        for path in in_dir.iterdir()
        if path.is_file() and path.suffix.lower() in (".apk", ".apkm", ".xapk", ".apks")
    )


def previous_profiles(
    tmp_dir: str, target_version: str, app_package: str
) -> tuple[str | None, list[VariantProfile], list[str]]:
    app_root = TMP_ROOT / tmp_dir
    if not app_root.is_dir():
        return None, [], []
    candidates: list[tuple[str, float, list[Path]]] = []
    for version_dir in app_root.iterdir():
        if not version_dir.is_dir():
            continue
        if compare_versions(version_dir.name, target_version) >= 0:
            continue
        files = stock_files(version_dir / "in")
        if not files:
            continue
        newest = max(path.stat().st_mtime for path in files)
        candidates.append((version_dir.name, newest, files))
    if not candidates:
        return None, [], []

    def compare_dirs(left, right) -> int:
        result = compare_versions(left[0], right[0])
        if result:
            return result
        if left[1] == right[1]:
            return 0
        return -1 if left[1] < right[1] else 1

    candidates.sort(key=functools.cmp_to_key(compare_dirs), reverse=True)
    notes: list[str] = []
    for version, _mtime, files in candidates:
        profiles: list[VariantProfile] = []
        for path in files:
            try:
                profile = classify_artifact(path)
                manifest = read_manifest_attrs(path, profile.kind)
            except (zipfile.BadZipFile, OSError, ValueError, struct.error) as error:
                notes.append(f"skipping unreadable previous artifact {path}: {error}")
                continue
            if manifest.get("package", "").strip() != app_package:
                notes.append(
                    f"skipping previous artifact {path}: package "
                    f"{manifest.get('package', '<missing>')} != {app_package}"
                )
                continue
            manifest_version = manifest.get("versionName", "").strip()
            if not manifest_version or split_version(manifest_version)[0] != split_version(version)[0]:
                notes.append(
                    f"skipping previous artifact {path}: version "
                    f"{manifest_version or '<missing>'} does not match folder {version}"
                )
                continue
            profiles.append(profile)
        if not profiles:
            continue
        profiles.sort(
            key=lambda profile: (
                0 if "_apkmirror.com." in profile.name else 1,
                profile.name,
            )
        )
        return version, profiles, notes
    return None, [], notes


NOVA_MARKETING_VERSION = re.compile(r"\d+\s*\((\d+(?:\.\d+)+)\)")


def version_identities_match(
    manifest_version: str, requested: str, package_name: str
) -> bool:
    """Compare a manifest versionName with the version the CLI targets.

    Usually both are the same string. Nova Launcher's versionName is
    `90800 (9.0.8)` while its target and `.tmp` folder use the marketing version
    `9.0.8`; only for Nova's package does that parenthesised form match its
    marketing version exactly. Otherwise only an exact trimmed match counts
    (rank-based equality would treat `3.7.0b` and `3.7.0beta` as the same build).
    """
    manifest_version = manifest_version.strip()
    requested = requested.strip()
    if manifest_version == requested:
        return True
    if package_name != "com.teslacoilsw.launcher":
        return False
    match = NOVA_MARKETING_VERSION.fullmatch(manifest_version)
    return bool(match and match.group(1) == requested)


def _existing_artifacts_valid(
    files: list[Path], app: App, version: str
) -> tuple[list[Path], list[str]]:
    valid: list[Path] = []
    bad: list[str] = []
    for path in files:
        try:
            profile = classify_artifact(path)
            manifest = read_manifest_attrs(path, profile.kind)
        except (zipfile.BadZipFile, OSError, ValueError, struct.error) as error:
            bad.append(f"{path}: {error}")
            continue
        package = manifest.get("package", "").strip()
        manifest_version = manifest.get("versionName", "").strip()
        if package != app.package:
            bad.append(f"{path}: package {package or '<missing>'} != {app.package}")
        elif not version_identities_match(manifest_version, version, app.package):
            bad.append(f"{path}: version {manifest_version or '<missing>'} != {version}")
        else:
            valid.append(path)
    return valid, bad


def default_profile_text() -> str:
    return (
        "no previous stock artifact; default preference: arm64-v8a + 480-640dpi "
        "bundle, or arm64-v8a/armeabi-v7a nodpi APK; universal bundle as fallback"
    )


def safe_filename(name: str) -> str:
    if (
        not name
        or name in (".", "..")
        or "/" in name
        or "\\" in name
        or "\x00" in name
    ):
        raise SourceUnavailable(f"unsafe filename from source: {name!r}")
    return name


def validate_tmp_dir(tmp_dir: str) -> str:
    if (
        not tmp_dir
        or tmp_dir in (".", "..")
        or not re.fullmatch(r"[A-Za-z0-9._-]+", tmp_dir)
    ):
        raise ValueError(f"invalid app folder: {tmp_dir}")
    return tmp_dir


def version_dir_name(version: str) -> str:
    if (
        not version
        or version in (".", "..")
        or "/" in version
        or "\\" in version
        or "\x00" in version
    ):
        raise ValueError(f"invalid version: {version}")
    # Spaces become underscores so "16.0.0 TV" maps to the existing
    # `.tmp/<app>/16.0.0_TV/` convention; other separators become hyphens.
    normalized = re.sub(r"\s+", "_", version.strip())
    normalized = re.sub(r"[^A-Za-z0-9._+-]+", "-", normalized).strip("-.")
    if not normalized or normalized in (".", ".."):
        raise ValueError(f"invalid version: {version}")
    return normalized


# ---------------------------------------------------------------------------
# APKMirror


def parse_arch_text(text: str) -> set[str]:
    cleaned = html.unescape(text).strip().casefold()
    if cleaned == "universal":
        return set(ALL_ARCHES)
    aliases = {
        "arm64-v8a": "arm64-v8a",
        "arm64_v8a": "arm64-v8a",
        "arm-v8a": "arm64-v8a",
        "armeabi-v7a": "armeabi-v7a",
        "armeabi_v7a": "armeabi-v7a",
        "arm-v7a": "armeabi-v7a",
        "x86_64": "x86_64",
        "x86": "x86",
    }
    result = set()
    for part in re.split(r"\s*(?:,|\+|/)\s*", cleaned):
        part = part.strip()
        if part:
            result.add(aliases.get(part, part))
    return result


def parse_dpi_text(text: str) -> tuple[int | None, int | None]:
    """Return (low, high) for an APKMirror DPI cell; (None, None) for nodpi."""
    cleaned = html.unescape(text).strip().casefold().replace(" ", "")
    if cleaned == "nodpi":
        return None, None
    range_match = re.fullmatch(r"(\d+)-(\d+)dpi", cleaned)
    if range_match:
        return int(range_match.group(1)), int(range_match.group(2))
    single_match = re.fullmatch(r"(\d+)dpi", cleaned)
    if single_match:
        value = int(single_match.group(1))
        return value, value
    return None, None


def dpi_text_matches(text: str, desired: tuple[int, ...]) -> bool:
    low, high = parse_dpi_text(text)
    if not desired:
        return low is None and high is None and html.unescape(text).strip().casefold() == "nodpi"
    if low is None:
        return False
    return min(desired) == low and max(desired) == high


def parse_android_api(text: str) -> int | None:
    match = re.search(r"Android\s+([0-9]+(?:\.[0-9]+)?L?)\+?", html.unescape(text))
    if not match:
        return None
    return ANDROID_API.get(match.group(1))


def strip_tags(fragment: str) -> str:
    return " ".join(html.unescape(re.sub(r"<[^>]+>", " ", fragment)).split())


@dataclass(frozen=True)
class ApkmVariant:
    url: str
    arch_text: str
    android_text: str
    dpi_text: str
    splits_count: int | None
    version_code: str | None


def _table_cell_text(fragment: str) -> str:
    content = fragment.split(">", 1)[1] if ">" in fragment else ""
    content = content.split("</div>", 1)[0]
    return strip_tags(content)


def parse_apkmirror_variants(page: str) -> list[ApkmVariant]:
    variants: list[ApkmVariant] = []
    for chunk in page.split('<div class="table-row'):
        href_match = re.search(r'href="([^"]*android-apk-download/)"', chunk)
        if not href_match:
            continue
        cells = chunk.split('<div class="table-cell')
        if len(cells) < 5:
            continue
        href = html.unescape(href_match.group(1))
        url = urllib.parse.urljoin("https://www.apkmirror.com", href)
        arch_text = _table_cell_text(cells[2])
        android_text = _table_cell_text(cells[3])
        dpi_text = _table_cell_text(cells[4])
        splits_match = re.search(
            r"APK bundle with base APK and (\d+) splits?", chunk
        )
        if not splits_match:
            splits_match = re.search(r'data-apkm-tooltip="(\d+) splits?"', chunk)
        splits_count = int(splits_match.group(1)) if splits_match else None
        code_match = re.search(r'class="colorLightBlack">(\d+)<', chunk)
        variants.append(
            ApkmVariant(
                url=url,
                arch_text=arch_text,
                android_text=android_text,
                dpi_text=dpi_text,
                splits_count=splits_count,
                version_code=code_match.group(1) if code_match else None,
            )
        )
    return variants


def score_variant(
    variant: ApkmVariant,
    profile: VariantProfile | None,
    app: App,
) -> int:
    arch = parse_arch_text(variant.arch_text)
    api = parse_android_api(variant.android_text)
    low, high = parse_dpi_text(variant.dpi_text)
    score = 0
    if profile is None:
        if arch == {"arm64-v8a"}:
            score += 40
        elif "arm64-v8a" in arch and len(arch) <= 2:
            score += 30
        elif arch == ALL_ARCHES:
            score += 20
        if low == 480 and high == 640:
            score += 25
        elif html.unescape(variant.dpi_text).strip().casefold() == "nodpi":
            score += 15
        elif ((low or 0) <= 480 <= (high or 0)) or low == high == 640:
            score += 10
        if variant.splits_count is None and arch:
            score += 5
    else:
        desired_arch = set(profile.arch)
        if arch == desired_arch:
            score += 100
        elif desired_arch and desired_arch <= arch:
            score += 30
        if profile.dpis:
            if low is not None and min(profile.dpis) == low and max(profile.dpis) == high:
                score += 60
        elif html.unescape(variant.dpi_text).strip().casefold() == "nodpi":
            score += 60
        if profile.kind == "bundle":
            if variant.splits_count is not None:
                score += 20
                if variant.splits_count == profile.split_count:
                    score += 20
                else:
                    score -= min(15, abs(variant.splits_count - profile.split_count))
            else:
                score -= 20
        else:
            if variant.splits_count is None:
                score += 20
            else:
                score -= 20
        if app.min_sdk is not None and api == app.min_sdk:
            score += 10
    return score


def select_apkmirror_variant(
    variants: list[ApkmVariant],
    profile: VariantProfile | None,
    app: App,
) -> tuple[ApkmVariant, list[str]]:
    if not variants:
        raise SourceUnavailable("APKMirror release has no downloadable variants")
    warnings: list[str] = []
    if profile is not None:
        arch_matches = [
            v for v in variants if parse_arch_text(v.arch_text) == set(profile.arch)
        ]
        if not arch_matches and set(profile.arch) == ALL_ARCHES:
            arch_matches = [
                v for v in variants if parse_arch_text(v.arch_text) == ALL_ARCHES
            ]
        if not arch_matches:
            available = "; ".join(
                f"{v.arch_text}, {v.dpi_text}, "
                f"{v.splits_count if v.splits_count is not None else 'APK'}"
                for v in variants
            )
            raise SourceUnavailable(
                f"APKMirror has no variant matching {profile.describe()}; "
                f"available: {available}"
            )
        same_container = [
            v
            for v in arch_matches
            if (v.splits_count is not None) == (profile.kind == "bundle")
        ]
        pool = same_container or arch_matches
        dpi_candidates = [
            v for v in pool if dpi_text_matches(v.dpi_text, profile.dpis)
        ]
        candidates = dpi_candidates or pool
        if not same_container:
            warnings.append(
                f"no {profile.kind} variant with the previous ABI; using a different container"
            )
        if not dpi_candidates:
            warnings.append(
                f"no variant matched the previous DPI set {list(profile.dpis)}; "
                "using the closest ABI match"
            )
        chosen = max(candidates, key=lambda v: score_variant(v, profile, app))
        if profile.kind == "bundle":
            if chosen.splits_count is None or chosen.splits_count != profile.split_count:
                warnings.append(
                    "split count changed: previous "
                    f"{profile.split_count}, now {chosen.splits_count}"
                )
        elif chosen.splits_count is not None:
            warnings.append(
                f"previous artifact was a single APK, selected bundle ({chosen.splits_count} splits)"
            )
        return chosen, warnings

    chosen = max(variants, key=lambda v: score_variant(v, None, app))
    return chosen, warnings


def parse_bundle_counts(page: str) -> tuple[int | None, int | None, int | None]:
    start = page.find("APK bundle contents")
    if start < 0:
        return None, None, None
    segment = page[start : start + 30000]

    def count(label: str) -> int | None:
        match = re.search(rf"{label}\s*\((\d+)\)", segment)
        return int(match.group(1)) if match else None

    return count("Architecture"), count("DPI"), count("Language")


def variant_filename(
    app: App,
    target_version: str,
    variant: ApkmVariant,
    counts: tuple[int | None, int | None, int | None],
    is_bundle: bool,
) -> str:
    version_code = variant.version_code or ""
    version_tag = (
        f"{target_version}-{version_code}" if version_code else target_version
    )
    if is_bundle:
        arch_count, dpi_count, lang_count = counts
        if arch_count is None:
            arch_count = len(parse_arch_text(variant.arch_text)) or 1
        if dpi_count is None:
            low, high = parse_dpi_text(variant.dpi_text)
            if low is None and high is None:
                dpi_count = 0
            else:
                dpi_count = 1 if low == high else 2
        parts = [app.package, version_tag, f"{arch_count}arch"]
        if dpi_count:
            parts.append(f"{dpi_count}dpi")
        if lang_count:
            parts.append(f"{lang_count}lang")
        parts.append("apkmirror.com")
        return "_".join(parts) + ".apkm"

    arches = parse_arch_text(variant.arch_text)
    arch_names = [name for name in ARCH_ORDER if name in arches]
    arch_csv = ",".join(arch_names) if arch_names else variant.arch_text
    api = parse_android_api(variant.android_text)
    api_tag = f"minAPI{api}" if api else re.sub(r"[^A-Za-z0-9]+", "", variant.android_text)
    dpi_tag = html.unescape(variant.dpi_text).strip().casefold()
    return (
        f"{app.package}_{version_tag}_{api_tag}"
        f"({arch_csv})({dpi_tag})_apkmirror.com.apk"
    )


def fetch_apkmirror_stock(
    ctx: "DownloadContext",
) -> tuple[Path, str]:
    allowed = ALLOWED_HOSTS["apkmirror"]
    download_allowed = ALLOWED_HOSTS["apkmirror_download"]
    listing = LISTINGS.get(ctx.app.folder, Listing())
    if not listing.apkmirror:
        raise SourceUnavailable("no APKMirror listing configured")
    app_page = f"https://www.apkmirror.com/apk/{listing.apkmirror}/"
    ctx.links.append(app_page)
    try:
        feed_body, _final = ctx.fetcher.text(
            app_page + "feed/",
            headers=APKMIRROR_HEADERS,
            allowed_hosts=allowed,
        )
        releases = parse_apkmirror_feed(feed_body)
    except (FetchError, SourceError, ValueError) as error:
        raise SourceUnavailable(f"APKMirror feed: {error}") from error

    matches = [
        release
        for release in releases
        if compare_versions(release.version, ctx.version) == 0
    ]
    if not matches:
        newest = releases[0].version if releases else "none"
        raise SourceUnavailable(
            f"APKMirror feed does not list {ctx.version} (newest feed entry: {newest})"
        )
    matches.sort(key=lambda release: release.beta)
    release = matches[0]
    ctx.links.append(release.url)

    page = ctx.fetcher.text(
        release.url, headers=APKMIRROR_HEADERS, allowed_hosts=allowed
    )[0]
    variants = parse_apkmirror_variants(page)
    selected, warnings = select_apkmirror_variant(variants, ctx.profile, ctx.app)
    ctx.links.append(selected.url)
    for warning in warnings:
        ctx.messages.append(f"APKMirror: {warning}")

    variant_page, _final = ctx.fetcher.text(
        selected.url, headers=APKMIRROR_HEADERS, allowed_hosts=allowed
    )
    download_match = re.search(
        r'class="[^"]*downloadButton[^"]*"[^>]*href="([^"]+)"', variant_page
    )
    if not download_match:
        raise SourceUnavailable(
            "APKMirror variant page has no download button (listing may be restricted)"
        )
    download_page_url = urllib.parse.urljoin(
        "https://www.apkmirror.com", html.unescape(download_match.group(1))
    )
    download_page, _final = ctx.fetcher.text(
        download_page_url,
        headers={**APKMIRROR_HEADERS, "Referer": selected.url},
        allowed_hosts=allowed,
    )
    file_match = re.search(
        r'id="download-link"[^>]*href="([^"]+)"', download_page
    )
    if not file_match:
        raise SourceUnavailable("APKMirror download page has no download link")
    file_url = validate_url(
        urllib.parse.urljoin(
            "https://www.apkmirror.com", html.unescape(file_match.group(1))
        ),
        allowed,
    )
    counts = parse_bundle_counts(variant_page)
    is_bundle = selected.splits_count is not None or (
        counts[0] is not None and "Download APK Bundle" in variant_page
    )
    filename = safe_filename(
        variant_filename(ctx.app, ctx.version, selected, counts, is_bundle)
    )
    destination = ctx.in_dir / filename

    title_match = re.search(r"<title[^>]*>(.*?)</title>", variant_page, re.S)
    label = (
        " ".join(html.unescape(title_match.group(1)).split())
        if title_match
        else "variant"
    )
    if ctx.dry_run:
        ctx.dry_run_result = ("APKMirror", label, file_url, destination)
        return destination, "APKMirror"

    print(f"  Source: APKMirror — {label}")
    download_and_publish(
        ctx,
        file_url,
        destination,
        "bundle" if is_bundle else "apk",
        "APKMirror",
        headers={**APKMIRROR_HEADERS, "Referer": download_page_url},
        allowed_hosts=download_allowed,
    )
    return destination, "APKMirror"


# ---------------------------------------------------------------------------
# Uptodown


def _detail_app_name_ids(page: str) -> tuple[str | None, str | None]:
    tag_match = re.search(r'<h1[^>]*id="detail-app-name"[^>]*>', page)
    if not tag_match:
        return None, None
    tag = tag_match.group(0)
    app_match = re.search(r'data-code="(\d+)"', tag)
    file_match = re.search(r'data-file-id="(\d+)"', tag)
    return (
        app_match.group(1) if app_match else None,
        file_match.group(1) if file_match else None,
    )


class UptodownClient:
    def __init__(self, fetcher: Fetcher) -> None:
        self.fetcher = fetcher
        self.token: str | None = None

    def _auth(self) -> str:
        identifier = secrets.token_hex(8)
        timestamp = str(int(time.time()))
        signature = hmac.new(
            UPTODOWN_HMAC_KEY, timestamp.encode(), hashlib.sha256
        ).hexdigest()
        body = urllib.parse.urlencode(
            {
                "identifier": identifier,
                "id_plataforma": "13",
                "lang": "en",
                "unixtime": timestamp,
                "hmac": signature,
            }
        ).encode()
        raw, _headers, _final = self.fetcher.request(
            f"{UPTODOWN_API}/eapi/auth/token?identifier={identifier}",
            data=body,
            headers={
                "User-Agent": UPTODOWN_API_UA,
                "Identificador": "Uptodown_Android",
                "Identificador-Version": "739",
                "Content-Type": "application/x-www-form-urlencoded",
            },
            allowed_hosts=ALLOWED_HOSTS["uptodown_api"],
            allow_redirects=False,
        )
        try:
            decoded = json.loads(raw.decode())
        except (ValueError, UnicodeDecodeError) as error:
            raise FetchError(f"Uptodown auth response invalid: {error}") from error
        if not isinstance(decoded, dict):
            raise FetchError("Uptodown auth response is not an object")
        token = decoded.get("token")
        if not isinstance(token, str) or token.count(".") != 2:
            raise FetchError("Uptodown auth did not return a token")
        self.token = token
        return token

    def resolve_download(self, app_id: str, file_id: str) -> tuple[str, str | None]:
        for attempt in range(2):
            token = self._auth() if attempt or not self.token else self.token
            try:
                raw, _headers, _final = self.fetcher.request(
                    f"{UPTODOWN_API}/eapi/apps/{app_id}/file/{file_id}/downloadUrl",
                    headers={
                        "User-Agent": UPTODOWN_API_UA,
                        "Identificador": "Uptodown_Android",
                        "Identificador-Version": "739",
                        "Authorization": f"Bearer {token}",
                    },
                    allowed_hosts=ALLOWED_HOSTS["uptodown_api"],
                    allow_redirects=False,
                )
            except FetchError as error:
                if error.status == 401 and attempt == 0:
                    self.token = None
                    continue
                raise
            try:
                payload = json.loads(raw.decode())
            except (ValueError, UnicodeDecodeError) as error:
                raise FetchError(f"Uptodown download response invalid: {error}") from error
            if not isinstance(payload, dict):
                raise FetchError("Uptodown download response is not an object")
            if payload.get("success") != 1:
                raise SourceUnavailable(
                    f"Uptodown downloadUrl failed: {payload.get('errorMsg', payload)}"
                )
            data = payload.get("data")
            if not isinstance(data, dict):
                data = {}
            url = data.get("downloadURL")
            if not isinstance(url, str) or not url:
                raise SourceUnavailable("Uptodown returned no downloadURL")
            validate_url(url, ALLOWED_HOSTS["uptodown"])
            sha256 = data.get("sha256")
            return url, sha256 if isinstance(sha256, str) else None
        raise FetchError("Uptodown auth failed")


def fetch_uptodown_stock(ctx: "DownloadContext") -> tuple[Path, str]:
    allowed = ALLOWED_HOSTS["uptodown"]
    listing = LISTINGS.get(ctx.app.folder, Listing())
    if not listing.uptodown:
        raise SourceUnavailable("no Uptodown listing configured")
    page_url = uptodown_page_url(listing.uptodown)
    ctx.links.append(page_url)
    page, _final = ctx.fetcher.text(page_url, headers=DEFAULT_HEADERS, allowed_hosts=allowed)
    if ctx.app.package not in page:
        raise SourceUnavailable("Uptodown page does not mention the package")
    page_version = uptodown_version_from_page(page)
    if not page_version:
        raise SourceUnavailable("Uptodown page has no version")
    if compare_versions(page_version, ctx.version) != 0:
        raise SourceUnavailable(
            f"Uptodown has {page_version}, not {ctx.version}"
        )
    app_id, file_id = _detail_app_name_ids(page)
    if not app_id or not file_id:
        raise SourceUnavailable("Uptodown page has no app/file id on detail-app-name")
    file_type_match = re.search(r"File type\s*</t[hd]>\s*<td>\s*([^<]+)", page)
    ext = ""
    if file_type_match:
        file_type = file_type_match.group(1).strip().casefold()
        ext = "xapk" if "xapk" in file_type else "apk"
    if not ext:
        button_match = re.search(
            r'<button[^>]*id="detail-download-button"[^>]*class="([^"]*)"',
            page,
        )
        button_class = button_match.group(1).casefold() if button_match else ""
        ext = "xapk" if "xapk" in button_class else "apk"

    if ctx.ud_client is None:
        ctx.ud_client = UptodownClient(ctx.fetcher)
    download_url, expected_sha = ctx.ud_client.resolve_download(app_id, file_id)
    filename = safe_filename(f"{listing.uptodown}-{ctx.version.replace('.', '-')}.{ext}")
    destination = ctx.in_dir / filename
    if ctx.dry_run:
        ctx.dry_run_result = (
            "Uptodown",
            f"{page_version} ({ext.upper()})",
            download_url,
            destination,
        )
        return destination, "Uptodown"

    print(f"  Source: Uptodown — {page_version} ({ext.upper()})")
    download_and_publish(
        ctx,
        download_url,
        destination,
        "bundle" if ext == "xapk" else "apk",
        "Uptodown",
        headers={"User-Agent": UPTODOWN_API_UA},
        allowed_hosts=allowed,
        expected_sha256=expected_sha,
    )
    return destination, "Uptodown"


# ---------------------------------------------------------------------------
# APKPure


def fetch_apkpure_stock(ctx: "DownloadContext") -> tuple[Path, str]:
    allowed_pages = ALLOWED_HOSTS["apkpure"]
    app_url = f"https://apkpure.com/x/{ctx.app.package}"
    ctx.links.append(app_url)
    page, final = ctx.fetcher.text(
        app_url, headers=DEFAULT_HEADERS, allowed_hosts=allowed_pages
    )
    if ctx.app.package not in page:
        raise SourceUnavailable("APKPure page does not mention the package")
    page_version = apkpure_version_from_page(page)
    code_match = re.search(r'"versionCode"\s*:\s*(\d+)', page)
    if not page_version:
        raise SourceUnavailable("APKPure page has no version")
    version_code = code_match.group(1) if code_match else None
    if compare_versions(page_version, ctx.version) != 0:
        raise SourceUnavailable(f"APKPure has {page_version}, not {ctx.version}")
    download_page_url = final.rstrip("/") + "/download"
    ctx.links.append(download_page_url)
    download_page, _final = ctx.fetcher.text(
        download_page_url, headers=DEFAULT_HEADERS, allowed_hosts=allowed_pages
    )

    architecture_match = re.search(
        r'class="label[^"]*">Architecture</(?:span|div)>\s*'
        r'<(?:span|div) class="value[^"]*">([^<]+)<',
        download_page,
    )
    architecture_text = (
        html.unescape(architecture_match.group(1)).strip()
        if architecture_match
        else ""
    )
    available_arch = parse_arch_text(architecture_text) if architecture_text else set()
    if ctx.profile is not None and "arm64-v8a" in ctx.profile.arch:
        if available_arch and "arm64-v8a" not in available_arch:
            raise SourceUnavailable(
                f"APKPure only offers {architecture_text}, not arm64-v8a"
            )
        if (
            set(ctx.profile.arch) == ALL_ARCHES
            and available_arch
            and available_arch != ALL_ARCHES
        ):
            ctx.messages.append(
                f"APKPure variant is {architecture_text}, not universal"
            )

    link_match = re.search(
        r'id="download_link"[^>]*href="([^"]+)"', download_page
    ) or re.search(
        r'class="btn download-start-btn"[^>]*href="([^"]+)"', download_page
    )
    if not link_match:
        raise SourceUnavailable("APKPure download page has no download link")
    export_url = html.unescape(link_match.group(1))
    type_match = re.search(r"/b/(XAPK|APK)/", export_url)
    export_type = type_match.group(1) if type_match else "APK"
    if version_code:
        export_url = (
            f"https://d.apkpure.com/b/{export_type}/{ctx.app.package}"
            f"?versionCode={version_code}"
        )
    export_url = validate_url(export_url, ALLOWED_HOSTS["apkpure_download"])
    slug = safe_filename(
        urllib.parse.urlsplit(final).path.strip("/").split("/")[0] or ctx.app.package
    )
    version_dashed = ctx.version.replace(".", "-")
    filename = safe_filename(f"{slug}-{version_dashed}.{export_type.lower()}")
    destination = ctx.in_dir / filename
    if ctx.dry_run:
        ctx.dry_run_result = (
            "APKPure",
            f"{page_version} ({export_type})",
            export_url,
            destination,
        )
        return destination, "APKPure"

    print(f"  Source: APKPure — {page_version} ({export_type})")
    download_and_publish(
        ctx,
        export_url,
        destination,
        "bundle" if export_type == "XAPK" else "apk",
        "APKPure",
        headers={"User-Agent": DESKTOP_UA},
        allowed_hosts=ALLOWED_HOSTS["apkpure_download"],
    )
    return destination, "APKPure"


# ---------------------------------------------------------------------------
# GitHub releases (Projectivy)


def fetch_github_stock(ctx: "DownloadContext") -> tuple[Path, str]:
    repo = GITHUB_REPOS.get(ctx.app.folder)
    if not repo:
        raise SourceUnavailable("no GitHub repository configured")
    releases_url = f"https://github.com/{repo}/releases"
    ctx.links.append(releases_url)
    api_url = f"https://api.github.com/repos/{repo}/releases/latest"
    raw, _headers, _final = ctx.fetcher.request(
        api_url,
        headers={
            "User-Agent": DESKTOP_UA,
            "Accept": "application/vnd.github+json",
        },
        allowed_hosts=ALLOWED_HOSTS["github_api"],
    )
    try:
        release = json.loads(raw.decode())
    except (ValueError, UnicodeDecodeError) as error:
        raise SourceUnavailable(f"GitHub release JSON invalid: {error}") from error
    if not isinstance(release, dict):
        raise SourceUnavailable("GitHub release response is not an object")
    tag = str(release.get("tag_name") or "").lstrip("v")
    if compare_versions(tag, ctx.version) != 0:
        raise SourceUnavailable(f"GitHub latest release is {tag}, not {ctx.version}")
    raw_assets = release.get("assets")
    if not isinstance(raw_assets, list):
        raise SourceUnavailable("GitHub release has no assets list")
    assets = [
        asset
        for asset in raw_assets
        if isinstance(asset, dict)
        and isinstance(asset.get("name"), str)
        and asset["name"].lower().endswith(".apk")
        and isinstance(asset.get("browser_download_url"), str)
    ]
    if not assets:
        raise SourceUnavailable("GitHub release has no APK asset")
    assets.sort(
        key=lambda asset: (
            0 if "xda-release" in asset["name"].lower() else 1,
            asset["name"],
        )
    )
    asset = assets[0]
    asset_url = validate_url(asset["browser_download_url"], ALLOWED_HOSTS["github"])
    ctx.links.append(str(release.get("html_url") or releases_url))
    ctx.links.append(asset_url)
    filename = safe_filename(Path(asset["name"]).name)
    destination = ctx.in_dir / filename
    if ctx.dry_run:
        ctx.dry_run_result = (
            "GitHub",
            f"{tag} ({filename})",
            asset_url,
            destination,
        )
        return destination, "GitHub"

    print(f"  Source: GitHub — {tag} ({filename})")
    download_and_publish(
        ctx,
        asset_url,
        destination,
        "apk",
        "GitHub",
        headers={"User-Agent": DESKTOP_UA},
        allowed_hosts=ALLOWED_HOSTS["github"],
    )
    return destination, "GitHub"


# ---------------------------------------------------------------------------
# Orchestration / output


@dataclass
class DownloadContext:
    app: App
    tmp_dir: str
    version: str
    in_dir: Path
    profile: VariantProfile | None
    previous_version: str | None
    fetcher: Fetcher = field(default_factory=Fetcher)
    ud_client: UptodownClient | None = None
    links: list[str] = field(default_factory=list)
    messages: list[str] = field(default_factory=list)
    downloaded: list[tuple[Path, int, str, str]] = field(default_factory=list)
    dry_run: bool = False
    dry_run_result: tuple[str, str, str, Path] | None = None


def normalise_name(value: str) -> str:
    return re.sub(r"[^a-z0-9]+", "", value.casefold())


def resolve_app(query: str, apps: list[App]) -> tuple[App, str]:
    query_norm = normalise_name(query)
    exact: list[tuple[App, str]] = []
    for app in apps:
        tmp_dir = TMP_DIRS.get(app.folder, app.folder)
        names = [app.folder, app.name, app.package, tmp_dir]
        if any(normalise_name(name) == query_norm for name in names):
            exact.append((app, tmp_dir))
    if len(exact) == 1:
        return exact[0]
    if len(exact) > 1:
        names = ", ".join(sorted(app.name for app, _ in exact))
        raise ValueError(f"ambiguous app {query!r}: matches {names}")
    fuzzy = [
        (app, TMP_DIRS.get(app.folder, app.folder))
        for app in apps
        if query_norm in normalise_name(app.folder)
        or query_norm in normalise_name(app.name)
        or query_norm in normalise_name(app.package)
        or query_norm in normalise_name(TMP_DIRS.get(app.folder, app.folder))
    ]
    if len(fuzzy) == 1:
        return fuzzy[0]
    known = ", ".join(f"{app.name} ({TMP_DIRS.get(app.folder, app.folder)})" for app in apps)
    if fuzzy:
        names = ", ".join(sorted(app.name for app, _ in fuzzy))
        raise ValueError(f"ambiguous app {query!r}: matches {names}")
    raise ValueError(f"unknown app {query!r}; known apps: {known}")


def fetch_latest_version(app: App, fetcher: Fetcher) -> str:
    listing = LISTINGS.get(app.folder, Listing())
    cached, _age = cached_versions(app)
    versions: list[str] = [release.version for release in cached]
    errors: list[str] = []
    source_errors = (FetchError, SourceError, OSError, ValueError)
    if listing.apkmirror:
        try:
            feed, _final = fetcher.text(
                f"https://www.apkmirror.com/apk/{listing.apkmirror}/feed/",
                headers=APKMIRROR_HEADERS,
                allowed_hosts=ALLOWED_HOSTS["apkmirror"],
            )
            versions.extend(release.version for release in parse_apkmirror_feed(feed))
        except source_errors as error:
            errors.append(f"APKMirror: {error}")
    try:
        page, _final = fetcher.text(
            f"https://apkpure.com/x/{app.package}",
            headers=DEFAULT_HEADERS,
            allowed_hosts=ALLOWED_HOSTS["apkpure"],
        )
        if app.package not in page:
            raise SourceError("APKPure page does not mention the package")
        version = apkpure_version_from_page(page)
        if version:
            versions.append(version)
    except source_errors as error:
        errors.append(f"APKPure: {error}")
    if listing.uptodown:
        try:
            page, _final = fetcher.text(
                uptodown_page_url(listing.uptodown),
                headers=DEFAULT_HEADERS,
                allowed_hosts=ALLOWED_HOSTS["uptodown"],
            )
            if app.package not in page:
                raise SourceError("Uptodown page does not mention the package")
            version = uptodown_version_from_page(page)
            if version:
                versions.append(version)
        except source_errors as error:
            errors.append(f"Uptodown: {error}")
    if app.folder in GITHUB_REPOS:
        try:
            raw, _headers, _final = fetcher.request(
                f"https://api.github.com/repos/{GITHUB_REPOS[app.folder]}/releases/latest",
                headers={
                    "User-Agent": DESKTOP_UA,
                    "Accept": "application/vnd.github+json",
                },
                allowed_hosts=ALLOWED_HOSTS["github_api"],
            )
            payload = json.loads(raw.decode())
            if not isinstance(payload, dict):
                raise SourceError("GitHub release response is not an object")
            tag = str(payload.get("tag_name") or "").lstrip("v")
            if tag:
                versions.append(tag)
        except source_errors as error:
            errors.append(f"GitHub: {error}")
    if not versions:
        raise FetchError("could not determine latest version: " + "; ".join(errors))
    newest = versions[0]
    for version in versions[1:]:
        if compare_versions(version, newest) > 0:
            newest = version
    return newest


def make_workdir(tmp_dir: str, version: str) -> Path:
    validate_tmp_dir(tmp_dir)
    version_component = version_dir_name(version)
    base = TMP_ROOT / tmp_dir / version_component
    for name in ("in", "out", "decompiled", "harness", "screenshots"):
        (base / name).mkdir(parents=True, exist_ok=True)
    return base / "in"


def manual_links_for(app: App, ctx_links: list[str]) -> list[str]:
    listing = LISTINGS.get(app.folder, Listing())
    links: list[str] = []
    for link in ctx_links:
        if link not in links:
            links.append(link)
    if listing.apkmirror:
        links.append(f"https://www.apkmirror.com/apk/{listing.apkmirror}/")
    links.append(f"https://apkpure.com/x/{app.package}")
    if listing.uptodown:
        links.append(uptodown_page_url(listing.uptodown))
    if app.folder in GITHUB_REPOS:
        links.append(f"https://github.com/{GITHUB_REPOS[app.folder]}/releases")
    deduped: list[str] = []
    for link in links:
        if link not in deduped:
            deduped.append(link)
    return deduped


def print_manual_help(
    app: App,
    version: str,
    in_dir: Path,
    profile: VariantProfile | None,
    previous_version: str | None,
    links: list[str],
    errors: list[str] | None = None,
) -> None:
    if errors:
        print("Automatic download failed:")
        for error in errors:
            print(f"  {error}")
        print()
    print(f"Manual download needed for {app.name} {version}.")
    print(f"Target folder: {in_dir}")
    if profile is not None:
        print(
            f"Expected variant (from {previous_version}/in/{profile.name}): "
            f"{profile.describe()}"
        )
    else:
        print(f"Expected variant: {default_profile_text()}")
    print("Download links:")
    for link in links:
        print(f"  {link}")
    print()
    print("Open a link, choose the matching variant, and save the file into the target folder.")
    print("Then run:")
    placeholder = shlex.quote(str(in_dir / "<downloaded-file>"))
    print(f"  python3 tools/verify_fingerprints.py {placeholder}")


def feature_modules(path: Path, package: str) -> set[str]:
    """Names of the on-demand feature modules in a bundle, such as `ftpserver`."""
    try:
        with zipfile.ZipFile(path) as bundle:
            names = {Path(name).stem.removeprefix("split_") for name in bundle.namelist() if name.endswith(".apk")}
    except (zipfile.BadZipFile, OSError, ValueError):
        return set()  # A damaged older file must not stop a good download.
    # The rest are the base APK, named `base` or after the package, and ABI, density and language splits.
    return {name for name in names - {"base", package} if not re.search(r"(^|\.)config[._]", name)}


def missing_modules(path: Path, package: str, app_dir: Path) -> set[str]:
    """Feature modules that an earlier file of the app had and this one lacks."""
    earlier = [file for in_dir in app_dir.glob("*/in") for file in stock_files(in_dir) if file != path]
    known = set().union(*(feature_modules(file, package) for file in earlier))
    return known - feature_modules(path, package)


def _reject_artifact(path: Path, message: str) -> None:
    path.unlink(missing_ok=True)
    raise FetchError(message)


def verify_downloaded(
    ctx: DownloadContext,
    path: Path,
    expected_kind: str | None = None,
    display_name: str | None = None,
) -> tuple[VariantProfile, list[str]]:
    if not path.is_file() or path.stat().st_size == 0:
        _reject_artifact(path, f"downloaded file is missing or empty: {path}")
    try:
        profile = classify_artifact(path, expected_kind)
        manifest = read_manifest_attrs(path, profile.kind)
    except (zipfile.BadZipFile, OSError, ValueError, struct.error) as error:
        _reject_artifact(path, f"downloaded file is not a valid Android archive: {error}")
    package = manifest.get("package", "").strip()
    version_name = manifest.get("versionName", "").strip()
    if package != ctx.app.package:
        _reject_artifact(
            path,
            f"package mismatch: expected {ctx.app.package}, got {package or '<missing>'}",
        )
    if not version_name:
        _reject_artifact(path, "AndroidManifest.xml has no versionName")
    if not version_identities_match(version_name, ctx.version, ctx.app.package):
        _reject_artifact(
            path,
            f"version mismatch: expected {ctx.version}, got {version_name}",
        )
    if display_name:
        profile = replace(profile, name=display_name)
    if ctx.profile is not None and "arm64-v8a" in ctx.profile.arch:
        if "arm64-v8a" not in profile.arch and set(profile.arch) != ALL_ARCHES:
            _reject_artifact(
                path,
                f"variant mismatch: previous needs arm64-v8a, got {profile.describe()}",
            )
    notes: list[str] = []
    try:
        previous_signer = (
            signer_sha256(ctx.profile.path, ctx.profile.kind)
            if ctx.profile is not None
            else None
        )
        new_signer = signer_sha256(path, profile.kind)
    except (zipfile.BadZipFile, OSError, ValueError) as error:
        _reject_artifact(path, f"could not read signing certificate: {error}")
    if previous_signer:
        if not new_signer:
            _reject_artifact(
                path,
                "downloaded APK has no readable v2/v3 signing certificate to compare with previous artifact",
            )
        if new_signer != previous_signer:
            _reject_artifact(
                path,
                "signer certificate mismatch: expected "
                f"{previous_signer[:16]}…, got {new_signer[:16]}…",
            )
        notes.append(f"Signer certificate matches previous artifact ({new_signer[:16]}…)")
    elif new_signer:
        notes.append(
            "No previous signer certificate available to compare "
            f"(downloaded signer {new_signer[:16]}…)"
        )
    else:
        notes.append("No APK signing certificate found; publisher identity not verified")
    if ctx.profile is not None and ctx.profile.arch and profile.arch:
        if profile.arch != ctx.profile.arch and not (
            "arm64-v8a" in profile.arch and "arm64-v8a" in ctx.profile.arch
        ):
            notes.append(
                f"ABI differs from previous: wanted {list(ctx.profile.arch)}, got {list(profile.arch)}"
            )
    if (
        ctx.profile is not None
        and ctx.profile.kind == "bundle"
        and profile.kind == "bundle"
        and set(ctx.profile.langs) != set(profile.langs)
    ):
        notes.append(
            f"language splits differ from previous: wanted {sorted(ctx.profile.langs)}, "
            f"got {sorted(profile.langs)}"
        )
    if ctx.profile is not None:
        missing = missing_modules(path, ctx.app.package, ctx.profile.path.parents[2])
        if missing:
            notes.append(
                f"Feature modules missing that an earlier file had: {', '.join(sorted(missing))}. "
                "A patched app may not be able to install them from Play; try another source"
            )
    notes.append(
        f"Downloaded artifact: {profile.describe()} "
        f"(package {package}, version {version_name})"
    )
    return profile, notes


def publish_verified(
    ctx: DownloadContext,
    staging: Path,
    destination: Path,
    expected_kind: str,
    source: str,
    size: int,
    digest: str,
) -> VariantProfile:
    try:
        profile, notes = verify_downloaded(
            ctx, staging, expected_kind, destination.name
        )
        staging.replace(destination)
    except BaseException:
        staging.unlink(missing_ok=True)
        raise
    ctx.messages.extend(notes)
    ctx.downloaded.append((destination, size, digest, source))
    return profile


def download_and_publish(
    ctx: DownloadContext,
    url: str,
    destination: Path,
    expected_kind: str,
    source: str,
    *,
    headers: dict[str, str],
    allowed_hosts: tuple[str, ...],
    expected_sha256: str | None = None,
) -> VariantProfile:
    staging = destination.with_name(
        f".{destination.name}.{secrets.token_hex(4)}.part"
    )
    try:
        size, digest, _headers = ctx.fetcher.download(
            url,
            staging,
            headers=headers,
            expected_sha256=expected_sha256,
            allowed_hosts=allowed_hosts,
        )
        return publish_verified(
            ctx, staging, destination, expected_kind, source, size, digest
        )
    except BaseException:
        staging.unlink(missing_ok=True)
        raise


def source_order(app: App) -> list[str]:
    order = ["apkmirror", "uptodown", "apkpure"]
    if app.folder in GITHUB_REPOS:
        order.insert(1, "github")
    preferred = PREFERRED_SOURCES.get(app.folder)
    # The sort is stable, so the other sources keep their order as fallbacks.
    return sorted(order, key=lambda source: source != preferred)


def guard_requested_version(
    app: App,
    version: str,
    allow_older: bool,
    fetcher: Fetcher,
    latest_hint: str | None,
) -> tuple[bool, list[str]]:
    notes: list[str] = []
    latest = latest_hint
    origin = "resolved from sources" if latest_hint else None
    if latest is None:
        cached_latest, age = cached_latest_version(app)
        if cached_latest is not None:
            latest = cached_latest
            origin = f"cached check, {format_age(age or 0)} old"
        else:
            try:
                latest = fetch_latest_version(app, fetcher)
                origin = "live check"
            except (FetchError, SourceError, OSError, ValueError) as error:
                notes.append(f"could not verify the latest version: {error}")
                return True, notes
    comparison = compare_versions(version, latest)
    if comparison < 0:
        message = (
            f"requested {version} is older than the latest version {latest} ({origin})"
        )
        if not allow_older:
            print(f"error: {message}", file=sys.stderr)
            print(
                "No download was attempted. Pick the latest version, or pass "
                "--allow-older to override.",
                file=sys.stderr,
            )
            return False, notes
        notes.append(message + " (proceeding because --allow-older was passed)")
    elif comparison > 0:
        notes.append(
            f"requested {version} is newer than the latest version reported by the "
            f"sources ({latest}, {origin})"
        )
    return True, notes


def run_download(
    app: App,
    tmp_dir: str,
    version: str,
    source_override: str | None,
    links_only: bool,
    dry_run: bool,
    allow_older: bool,
    latest_hint: str | None,
) -> int:
    fetcher = Fetcher()
    fresh, fresh_notes = guard_requested_version(
        app, version, allow_older, fetcher, latest_hint
    )
    if not fresh:
        return 1
    validate_tmp_dir(tmp_dir)
    version_component = version_dir_name(version)
    if dry_run:
        in_dir = TMP_ROOT / tmp_dir / version_component / "in"
    else:
        in_dir = make_workdir(tmp_dir, version)
    print(f"{app.name} {version}")
    print(f"Workdir: {in_dir.parent}")

    existing = stock_files(in_dir)
    if existing and not links_only and not dry_run:
        valid, bad = _existing_artifacts_valid(existing, app, version)
        if bad:
            print("Existing file(s) failed validation:")
            for message in bad:
                print(f"  {message}")
            print("Remove or replace them before downloading again.")
            return 1
        print("Already present:")
        for path in valid:
            print(f"  {path}")
        print("Remove the existing file first if you want to download it again.")
        return 0

    previous_version, profiles, previous_notes = previous_profiles(
        tmp_dir, version, app.package
    )
    profile = profiles[0] if profiles else None
    for note in previous_notes:
        print(f"  Note: {note}")
    if profile is not None:
        print(f"Previous artifact: {previous_version}/in/{profile.name}")
        print(f"Variant to match: {profile.describe()}")
    else:
        print(f"Variant to match: {default_profile_text()}")

    ctx = DownloadContext(
        app=app,
        tmp_dir=tmp_dir,
        version=version,
        in_dir=in_dir,
        profile=profile,
        previous_version=previous_version,
        fetcher=fetcher,
        messages=list(fresh_notes),
        dry_run=dry_run,
    )

    if links_only:
        print()
        print_manual_help(
            app,
            version,
            in_dir,
            profile,
            previous_version,
            manual_links_for(app, []),
        )
        return 0

    if source_override:
        order = [source_override.casefold()]
    else:
        order = source_order(app)

    errors: list[str] = []
    primary_ok = False
    primary_source = None
    for source in order:
        try:
            if source == "apkmirror":
                path, label = fetch_apkmirror_stock(ctx)
            elif source == "uptodown":
                path, label = fetch_uptodown_stock(ctx)
            elif source == "apkpure":
                path, label = fetch_apkpure_stock(ctx)
            elif source == "github":
                path, label = fetch_github_stock(ctx)
            else:
                raise SourceUnavailable(f"unknown source {source!r}")
            if dry_run:
                primary_ok = True
                primary_source = source
                break
            primary_ok = True
            primary_source = source
            break
        except (SourceUnavailable, FetchError, SourceError, OSError, ValueError) as error:
            errors.append(f"{source}: {error}")
            continue

    if not primary_ok:
        print()
        print_manual_help(
            app,
            version,
            in_dir,
            profile,
            previous_version,
            manual_links_for(app, ctx.links),
            errors,
        )
        return 1

    if dry_run and ctx.dry_run_result:
        source, label, url, destination = ctx.dry_run_result
        print(f"  Source: {source} — {label}")
        print(f"  Dry run: would save to {destination}")
        print(f"  URL: {url}")
        for message in ctx.messages:
            print(f"  Note: {message}")
        return 0

    # Projectivy ships both an APKMirror APKM and a GitHub universal APK; fetch the
    # other container as a best-effort extra when the primary source succeeded.
    if (
        app.folder == "projectivy"
        and source_override is None
        and primary_source != "github"
    ):
        try:
            fetch_github_stock(ctx)
        except (SourceUnavailable, FetchError, SourceError, OSError, ValueError) as error:
            print(f"  GitHub universal APK not downloaded: {error}")
            print(
                "  Manual GitHub link: "
                f"https://github.com/{GITHUB_REPOS['projectivy']}/releases"
            )

    for destination, size, digest, _source in ctx.downloaded:
        print(f"  Saved: {destination} ({size:,} bytes, sha256 {digest})")
    for message in ctx.messages:
        print(f"  Note: {message}")
    print()
    if ctx.downloaded:
        first = ctx.downloaded[0][0]
        print("Next:")
        print(f"  python3 tools/verify_fingerprints.py {shlex.quote(str(first))}")
    return 0


def main(argv: list[str]) -> int:
    parser = argparse.ArgumentParser(
        description="Download the stock APK/APKM/XAPK for an app into .tmp/<app>/<version>/in/."
    )
    parser.add_argument(
        "app",
        help="app folder, .tmp folder, display name or package (e.g. trakt, chess_com, com.chess)",
    )
    parser.add_argument(
        "version",
        nargs="?",
        help="target version (default: newest version reported by the listing sources)",
    )
    parser.add_argument(
        "--source",
        choices=["apkmirror", "uptodown", "apkpure", "github"],
        help="force one source instead of trying the normal order",
    )
    parser.add_argument(
        "--links",
        action="store_true",
        help="skip downloading and print the manual download links and target folder",
    )
    parser.add_argument(
        "--dry-run",
        action="store_true",
        help="resolve the source and variant but do not download the file",
    )
    parser.add_argument(
        "--allow-older",
        action="store_true",
        help="download even when the requested version is older than the latest known one",
    )
    args = parser.parse_args(argv)

    try:
        apps = discover_apps()
        app, tmp_dir = resolve_app(args.app, apps)
    except ValueError as error:
        print(f"error: {error}", file=sys.stderr)
        return 2

    fetcher = Fetcher()
    version = args.version
    latest_hint = None
    if not version:
        try:
            version = fetch_latest_version(app, fetcher)
        except (FetchError, SourceError, OSError, ValueError) as error:
            print(
                f"error: could not resolve latest version for {app.name}: {error}",
                file=sys.stderr,
            )
            print("Manual download links:")
            for link in manual_links_for(app, []):
                print(f"  {link}")
            print(
                "Pick a version from one of those pages, then re-run with: "
                f"python3 tools/download_app.py {shlex.quote(args.app)} <version>"
            )
            return 1
        latest_hint = version
        print(f"Latest version: {version}")

    try:
        return run_download(
            app,
            tmp_dir,
            version,
            args.source,
            args.links,
            args.dry_run,
            args.allow_older,
            latest_hint,
        )
    except ValueError as error:
        print(f"error: {error}", file=sys.stderr)
        return 2
    except KeyboardInterrupt:
        print("interrupted", file=sys.stderr)
        return 130


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))

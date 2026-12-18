# -*- coding: utf-8 -*-
"""Shared helpers for the stdlib-only analysis CLIs in scripts/analysis/.

Not a CLI. Each tool does::

    sys.dont_write_bytecode = True
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))  # needed with python -I
    import _apk

Contents
  * I/O:      run() wrapper (UTF-8 stdout/stderr, BrokenPipe-safe), redact()
  * Inputs:   ApkSet = .apks/.apkm/.xapk/.zip bundle | single .apk | raw file,
              nested APKs are read into memory (no temp files)
  * ZIP:      local-header data offsets, compression names
  * Signing:  APK Signing Block parser (v2 0x7109871a / v3 0xf05368c0 / v3.1)
  * AXML:     binary AndroidManifest.xml decoder + resources.arsc name resolver
  * DEX:      header / string / type / proto / method / field / class_data parser,
              code_item walker for const-string(/jumbo) and invoke-* references
  * Hermes:   HBC magic / version sniffing (full parser lives in hermes.py)
"""
from __future__ import annotations

import array
import base64
import hashlib
import io
import os
import posixpath
import re
import struct
import sys
import zipfile

# --------------------------------------------------------------------------------------
# constants
# --------------------------------------------------------------------------------------

BUNDLE_PATH = "assets/index.android.bundle"
HBC_MAGIC = 0x1F1903C103BC1FC6
HBC_MAGIC_BYTES = struct.pack("<Q", HBC_MAGIC)  # c6 1f bc 03 c1 03 19 1f

# Kept (non-obfuscated) first-party descriptor prefixes of Laftel.
FIRST_PARTY_PREFIXES = ("Llaftel/net/", "Lnet/laftel/", "Lcom/laftelteam/")

# Original Laftel signing certificate (public value, same as Compatibility.signatures).
LAFTEL_CERT_SHA256 = "8cdf46afefacca09429e6700538fdec1268bd717b4a3fdf37b7b3046eac08990"

COMPRESSION = {0: "STORED", 8: "DEFLATED", 9: "DEFLATE64", 12: "BZIP2", 14: "LZMA", 93: "ZSTD"}


class InputError(Exception):
    """User-facing error (bad path, unsupported input). Printed without traceback."""


# --------------------------------------------------------------------------------------
# I/O helpers
# --------------------------------------------------------------------------------------

def setup_io() -> None:
    for stream in (sys.stdout, sys.stderr):
        try:
            stream.reconfigure(encoding="utf-8", errors="backslashreplace")
        except (AttributeError, ValueError):
            pass


def run(main) -> None:
    """Run main(argv) -> int with UTF-8 output, clean errors and BrokenPipe handling."""
    setup_io()
    try:
        rc = main(sys.argv[1:])
    except InputError as e:
        print("error: %s" % e, file=sys.stderr)
        rc = 2
    except BrokenPipeError:
        try:
            sys.stdout = open(os.devnull, "w")
        except OSError:
            pass
        rc = 0
    except KeyboardInterrupt:
        rc = 130
    sys.exit(rc or 0)


def eprint(*a) -> None:
    print(*a, file=sys.stderr)


# Heuristic masking of key/token/blob-looking text (not exhaustive). A candidate is a whole
# string without whitespace, or a run of base64/url-safe characters, of >= 32 chars whose
# character mix looks random: base64-like (digits >= 8 %, upper >= 12 %, lower >= 12 %) or
# hex/key-like (digits >= 25 %, letters >= 15 %). Class names, paths and identifiers have
# almost no digits and are left alone.
_B64RUN = re.compile(r"[A-Za-z0-9+/=_\-]{32,}")
_BLOB = re.compile(r"[A-Za-z0-9+/=_\-.:]{32,}")


def _looks_random(t: str) -> bool:
    n = sum(1 for c in t if c.isalnum() and c.isascii())
    if n < 32:
        return False
    d = sum(1 for c in t if c.isdigit()) / n
    u = sum(1 for c in t if "A" <= c <= "Z") / n
    lo = sum(1 for c in t if "a" <= c <= "z") / n
    return (d >= 0.08 and u >= 0.12 and lo >= 0.12) or (d >= 0.25 and u + lo >= 0.15)


def redact(s: str) -> str:
    """Mask key/token/blob-looking text as [redacted:N] (heuristic, see comments above)."""
    if not s or len(s) < 32:
        return s
    if _BLOB.fullmatch(s) and _looks_random(s):
        return "[redacted:%d]" % len(s)
    return _B64RUN.sub(lambda m: "[redacted:%d]" % len(m.group(0)) if _looks_random(m.group(0)) else m.group(0), s)


def quote(s: str, limit: int = 0) -> str:
    """Python-style escaped string without the surrounding quotes, optionally truncated."""
    r = repr(s)[1:-1]
    if limit and len(r) > limit:
        r = r[:limit] + "...(+%d chars)" % (len(r) - limit)
    return r


def human(n: int) -> str:
    return "{:,}".format(n)


# --------------------------------------------------------------------------------------
# inputs: bundle / apk / raw
# --------------------------------------------------------------------------------------

_SPLIT_RE = re.compile(r"^(split_|config\.)", re.I)


class ApkSet:
    """An input file: split bundle (.apks/.apkm/.xapk/.zip with *.apk entries),
    a single APK, or a raw (non-zip) file such as a .dex or a Hermes bundle.

    Nested APKs are read fully into memory on first use and cached.
    """

    def __init__(self, path: str):
        if not os.path.isfile(path):
            raise InputError("file not found: %s" % path)
        self.path = path
        self.size = os.path.getsize(path)
        self.outer = None
        self.kind = "raw"
        self.apk_names = []
        self._bytes = {}
        self._zips = {}
        if zipfile.is_zipfile(path):
            try:
                z = zipfile.ZipFile(path)
            except zipfile.BadZipFile as e:
                raise InputError("bad zip %s: %s" % (path, e))
            names = z.namelist()
            if "AndroidManifest.xml" in names or any(re.fullmatch(r"classes\d*\.dex", n) for n in names):
                self.kind = "apk"
                self.apk_names = [os.path.basename(path)]
                z.close()
            else:
                apks = [n for n in names if n.lower().endswith(".apk") and not n.endswith("/")]
                if not apks:
                    z.close()
                    raise InputError("%s: zip has neither AndroidManifest.xml nor *.apk entries" % path)
                self.kind = "bundle"
                self.outer = z
                base = self._pick_base(apks)
                self.apk_names = [base] + sorted(n for n in apks if n != base)

    def _pick_base(self, apks):
        for n in apks:
            if posixpath.basename(n).lower() == "base.apk":
                return n
        nonsplit = [n for n in apks if not _SPLIT_RE.match(posixpath.basename(n))]
        pool = nonsplit or apks
        return max(pool, key=lambda n: self.outer.getinfo(n).file_size)

    # -- accessors ---------------------------------------------------------------------
    @property
    def is_zip(self) -> bool:
        return self.kind in ("apk", "bundle")

    @property
    def base_name(self) -> str:
        if not self.apk_names:
            raise InputError("%s is not an APK or APK bundle" % self.path)
        return self.apk_names[0]

    def raw_bytes(self) -> bytes:
        """Whole input file (for raw inputs, or a single APK)."""
        if "__file__" not in self._bytes:
            with open(self.path, "rb") as f:
                self._bytes["__file__"] = f.read()
        return self._bytes["__file__"]

    def apk_bytes(self, name: str | None = None) -> bytes:
        name = name or self.base_name
        if self.kind == "apk":
            return self.raw_bytes()
        if self.kind != "bundle":
            raise InputError("%s is not an APK or APK bundle" % self.path)
        if name not in self._bytes:
            self._bytes[name] = self.outer.read(name)
        return self._bytes[name]

    def apk_zip(self, name: str | None = None) -> zipfile.ZipFile:
        name = name or self.base_name
        if name not in self._zips:
            if self.kind == "apk":
                self._zips[name] = zipfile.ZipFile(self.path)
            else:
                self._zips[name] = zipfile.ZipFile(io.BytesIO(self.apk_bytes(name)))
        return self._zips[name]

    def outer_infos(self):
        return self.outer.infolist() if self.outer else []

    def split_short(self, name: str) -> str:
        return posixpath.basename(name)


def open_input(path: str) -> ApkSet:
    return ApkSet(path)


def require_apk(src: ApkSet) -> None:
    if not src.is_zip:
        raise InputError("%s: expected .apks/.apkm/.xapk/.zip bundle or .apk" % src.path)


# --------------------------------------------------------------------------------------
# ZIP helpers
# --------------------------------------------------------------------------------------

def compression_name(info: zipfile.ZipInfo) -> str:
    return COMPRESSION.get(info.compress_type, "method%d" % info.compress_type)


def entry_data_offset(buf, info: zipfile.ZipInfo) -> int:
    """Absolute offset of an entry's data, computed from its *local* file header
    (name/extra lengths there may differ from the central directory)."""
    lh = info.header_offset
    sig, = struct.unpack_from("<I", buf, lh)
    if sig != 0x04034B50:
        raise ValueError("bad local header signature for %s at %d" % (info.filename, lh))
    n, m = struct.unpack_from("<HH", buf, lh + 26)
    return lh + 30 + n + m


def list_entries(buf, zf: zipfile.ZipFile):
    """[(ZipInfo, data_offset)] for all non-directory entries."""
    out = []
    for i in zf.infolist():
        if i.is_dir():
            continue
        out.append((i, entry_data_offset(buf, i)))
    return out


# --------------------------------------------------------------------------------------
# APK Signing Block
# --------------------------------------------------------------------------------------

SIG_BLOCK_IDS = {
    0x7109871A: "v2",
    0xF05368C0: "v3",
    0x1B93AD61: "v3.1",
    0x42726577: "verity-padding",
    0x2B09189E: "source-stamp-v1",
    0x6DFF800D: "source-stamp-v2",
    0x504B4453: "dependency-info",
    0x2146444E: "play-metadata",
}


def find_eocd(data) -> int:
    start = max(0, len(data) - (0xFFFF + 22))
    pos = bytes(data[start:]).rfind(b"PK\x05\x06")
    if pos < 0:
        raise ValueError("EOCD not found")
    return start + pos


def signing_block(data):
    """Return {id: value_bytes} (ordered) or None when there is no APK Signing Block."""
    eocd = find_eocd(data)
    cd_off, = struct.unpack_from("<I", data, eocd + 16)
    if cd_off < 32 or bytes(data[cd_off - 16:cd_off]) != b"APK Sig Block 42":
        return None
    size_footer, = struct.unpack_from("<Q", data, cd_off - 24)
    start = cd_off - size_footer - 8
    if start < 0:
        return None
    size_header, = struct.unpack_from("<Q", data, start)
    if size_header != size_footer:
        return None
    pairs = {}
    o = start + 8
    end = cd_off - 24
    while o + 12 <= end:
        plen, = struct.unpack_from("<Q", data, o)
        pid, = struct.unpack_from("<I", data, o + 8)
        pairs[pid] = bytes(data[o + 12:o + 8 + plen])
        o += 8 + plen
    return pairs


def _lp(buf, off):
    n, = struct.unpack_from("<I", buf, off)
    return buf[off + 4:off + 4 + n], off + 4 + n


def _lp_seq(buf):
    out, off = [], 0
    while off + 4 <= len(buf):
        item, off = _lp(buf, off)
        out.append(item)
    return out


def scheme_signer_certs(value: bytes):
    """First (signer) certificate DER of each signer in a v2/v3/v3.1 block value."""
    certs = []
    signers, _ = _lp(value, 0)
    for signer in _lp_seq(signers):
        signed_data, _ = _lp(signer, 0)
        _digests, o = _lp(signed_data, 0)
        cert_seq, o = _lp(signed_data, o)
        chain = _lp_seq(cert_seq)
        if chain:
            certs.append(chain[0])
    return certs


def cert_fingerprints(der: bytes) -> dict:
    sha1 = hashlib.sha1(der).digest()
    return {
        "sha256": hashlib.sha256(der).hexdigest(),
        "sha1": sha1.hex(),
        "keyhash": base64.b64encode(sha1).decode("ascii"),  # Facebook/Kakao style key hash
    }


def signing_info(data, zf: zipfile.ZipFile | None = None) -> dict:
    """{'block': bool, 'ids': [(id, label)], 'certs': [(scheme, fingerprints)], 'v1': bool}"""
    res = {"block": False, "ids": [], "certs": [], "v1": False}
    if zf is not None:
        res["v1"] = any(re.fullmatch(r"META-INF/[^/]+\.(RSA|DSA|EC)", n, re.I) for n in zf.namelist())
    try:
        pairs = signing_block(data)
    except (ValueError, struct.error):
        pairs = None
    if pairs is None:
        return res
    res["block"] = True
    for pid, val in pairs.items():
        label = SIG_BLOCK_IDS.get(pid, "unknown")
        res["ids"].append((pid, label))
        if label in ("v2", "v3", "v3.1"):
            try:
                for der in scheme_signer_certs(val):
                    res["certs"].append((label, cert_fingerprints(der)))
            except struct.error:
                pass
    return res


# --------------------------------------------------------------------------------------
# AXML (binary XML) + resources.arsc
# --------------------------------------------------------------------------------------

RES_STRING_POOL_TYPE = 0x0001
RES_TABLE_TYPE = 0x0002
RES_XML_TYPE = 0x0003
RES_XML_START_NAMESPACE_TYPE = 0x0100
RES_XML_END_NAMESPACE_TYPE = 0x0101
RES_XML_START_ELEMENT_TYPE = 0x0102
RES_XML_END_ELEMENT_TYPE = 0x0103
RES_XML_CDATA_TYPE = 0x0104
RES_XML_RESOURCE_MAP_TYPE = 0x0180
RES_TABLE_PACKAGE_TYPE = 0x0200
RES_TABLE_TYPE_TYPE = 0x0201

ANDROID_NS = "http://schemas.android.com/apk/res/android"

# Fallback names for framework attributes when the string pool name is empty (obfuscated AXML).
ATTR_IDS = {
    0x01010000: "theme", 0x01010001: "label", 0x01010002: "icon", 0x01010003: "name",
    0x01010006: "permission", 0x0101000c: "priority", 0x0101000e: "enabled", 0x0101000f: "debuggable",
    0x01010010: "exported", 0x01010011: "process", 0x01010018: "authorities", 0x01010019: "initOrder",
    0x0101001d: "launchMode", 0x0101001e: "screenOrientation", 0x0101001f: "configChanges",
    0x01010020: "scheme", 0x01010024: "value", 0x01010025: "resource", 0x01010026: "mimeType",
    0x01010028: "host", 0x0101002a: "path", 0x0101002b: "pathPrefix", 0x0101002c: "pathPattern",
    0x01010202: "protectionLevel", 0x01010207: "glEsVersion", 0x0101020c: "minSdkVersion",
    0x0101020d: "excludeFromRecents", 0x01010215: "targetActivity", 0x0101021b: "versionCode",
    0x0101021c: "versionName", 0x01010220: "noHistory", 0x0101022b: "windowSoftInputMode",
    0x0101026c: "largeHeap", 0x01010270: "targetSdkVersion", 0x01010271: "maxSdkVersion",
    0x01010272: "grantUriPermissions", 0x01010280: "allowBackup", 0x010102b7: "taskAffinity",
    0x01010364: "required", 0x010103af: "hardwareAccelerated", 0x010103c8: "testOnly",
    0x01010455: "supportsRtl", 0x01010471: "resizeableActivity", 0x01010475: "autoVerify",
    0x010104d4: "usesPermissionFlags", 0x010104ea: "extractNativeLibs", 0x010104ec: "fullBackupContent",
    0x01010509: "foregroundServiceType", 0x0101051d: "directBootAware", 0x01010527: "usesCleartextTraffic",
    0x0101052b: "networkSecurityConfig", 0x0101052c: "isolatedProcess", 0x0101055d: "roundIcon",
    0x01010573: "requestLegacyExternalStorage", 0x0101057a: "appComponentFactory",
    0x01010593: "compileSdkVersion", 0x01010594: "compileSdkVersionCodename", 0x0101061b: "dataExtractionRules",
}

_DIM_UNITS = ["px", "dp", "sp", "pt", "in", "mm"]
_FRAC_UNITS = ["%", "%p"]
_RADIX_MULTS = [1.0 / (1 << 8), 1.0 / (1 << 15), 1.0 / (1 << 23), 1.0 / (1 << 31)]


def _complex_to_float(data: int) -> float:
    signed = struct.unpack("<i", struct.pack("<I", data))[0]
    return (signed & ~0xFF) * _RADIX_MULTS[(data >> 4) & 3]


def _len8(buf, off):
    v = buf[off]
    if v & 0x80:
        return ((v & 0x7F) << 8) | buf[off + 1], off + 2
    return v, off + 1


class StringPool:
    def __init__(self, buf, off):
        typ, hsz, size, count, _scount, flags, sstart, _stylestart = struct.unpack_from("<HHIIIIII", buf, off)
        if typ != RES_STRING_POOL_TYPE:
            raise ValueError("not a string pool: 0x%x" % typ)
        self.utf8 = bool(flags & 0x100)
        self.count = count
        self.buf = buf
        self.base = off + sstart
        self.offsets = struct.unpack_from("<%dI" % count, buf, off + hsz)
        self._cache = {}

    def get(self, idx):
        if idx is None or idx < 0 or idx >= self.count:
            return None
        s = self._cache.get(idx)
        if s is not None:
            return s
        buf = self.buf
        p = self.base + self.offsets[idx]
        if self.utf8:
            _, p = _len8(buf, p)
            n, p = _len8(buf, p)
            s = bytes(buf[p:p + n]).decode("utf-8", "replace")
        else:
            n, = struct.unpack_from("<H", buf, p)
            p += 2
            if n & 0x8000:
                n = ((n & 0x7FFF) << 16) | struct.unpack_from("<H", buf, p)[0]
                p += 2
            s = bytes(buf[p:p + 2 * n]).decode("utf-16-le", "replace")
        self._cache[idx] = s
        return s


class ResTable:
    """Minimal resources.arsc reader: resource id -> 'type/name' and default-config simple values."""

    def __init__(self, buf):
        buf = memoryview(buf)
        self.buf = buf
        self.names = {}
        self.values = {}
        self.gstrings = None
        typ, hsz, size, _pkgcount = struct.unpack_from("<HHII", buf, 0)
        if typ != RES_TABLE_TYPE:
            raise ValueError("not a resource table")
        off = hsz
        while off + 8 <= min(size, len(buf)):
            ctyp, chsz, csz = struct.unpack_from("<HHI", buf, off)
            if ctyp == RES_STRING_POOL_TYPE and self.gstrings is None:
                self.gstrings = StringPool(buf, off)
            elif ctyp == RES_TABLE_PACKAGE_TYPE:
                self._parse_pkg(off, chsz, csz)
            if csz == 0:
                break
            off += csz

    def _parse_pkg(self, off, hsz, size):
        buf = self.buf
        pid, = struct.unpack_from("<I", buf, off + 8)
        type_str_off, _last_pub, key_str_off = struct.unpack_from("<III", buf, off + 8 + 4 + 256)
        tstr = StringPool(buf, off + type_str_off)
        kstr = StringPool(buf, off + key_str_off)
        p = off + hsz
        end = off + size
        while p + 8 <= end:
            ctyp, chsz, csz = struct.unpack_from("<HHI", buf, p)
            if csz == 0:
                break
            if ctyp == RES_TABLE_TYPE_TYPE:
                tid, flags, _res, ecount, estart = struct.unpack_from("<BBHII", buf, p + 8)
                cfgsize, = struct.unpack_from("<I", buf, p + 20)
                is_default = not any(bytes(buf[p + 24:p + 20 + cfgsize]))
                tname = tstr.get(tid - 1)
                idx_base = p + chsz
                entries = []
                if flags & 0x01:  # FLAG_SPARSE
                    for i in range(ecount):
                        idx, o = struct.unpack_from("<HH", buf, idx_base + i * 4)
                        entries.append((idx, o * 4))
                elif flags & 0x02:  # FLAG_OFFSET16
                    for i in range(ecount):
                        o, = struct.unpack_from("<H", buf, idx_base + i * 2)
                        if o != 0xFFFF:
                            entries.append((i, o * 4))
                else:
                    offs = struct.unpack_from("<%dI" % ecount, buf, idx_base)
                    entries = [(i, o) for i, o in enumerate(offs) if o != 0xFFFFFFFF]
                for i, o in entries:
                    e = p + estart + o
                    esz, eflags = struct.unpack_from("<HH", buf, e)
                    resid = (pid << 24) | (tid << 16) | i
                    if eflags & 0x08:  # FLAG_COMPACT
                        key, dtype = esz, eflags >> 8
                        data, = struct.unpack_from("<I", buf, e + 4)
                        self.names.setdefault(resid, "%s/%s" % (tname, kstr.get(key)))
                        self.values.setdefault(resid, []).append((is_default, dtype, data))
                        continue
                    key, = struct.unpack_from("<I", buf, e + 4)
                    self.names.setdefault(resid, "%s/%s" % (tname, kstr.get(key)))
                    if not (eflags & 0x01):  # not FLAG_COMPLEX
                        _vsz, _r0, dtype, data = struct.unpack_from("<HBBI", buf, e + esz)
                        self.values.setdefault(resid, []).append((is_default, dtype, data))
            p += csz

    def name(self, resid):
        return self.names.get(resid)

    def value(self, resid):
        """Default-config (or first) simple value of a resource, formatted as text."""
        vals = self.values.get(resid)
        if not vals:
            return None
        is_default, dtype, data = sorted(vals, key=lambda x: not x[0])[0]
        return format_typed(dtype, data, self.gstrings, None, self.name)


def format_ref(resid: int, resolver=None, prefix="@") -> str:
    if resid == 0:
        return prefix + "null"
    if (resid >> 24) == 0x01:
        return "%sandroid:0x%08x" % (prefix, resid)
    name = resolver(resid) if resolver else None
    return prefix + (name if name else "0x%08x" % resid)


def format_typed(dtype, data, strings, raw, resolver=None):
    if dtype == 0x03:  # TYPE_STRING
        return strings.get(data) if strings else None
    if raw is not None and raw != 0xFFFFFFFF and strings is not None:
        return strings.get(raw)
    if dtype == 0x01:  # TYPE_REFERENCE
        return format_ref(data, resolver, "@")
    if dtype == 0x02:  # TYPE_ATTRIBUTE
        return format_ref(data, resolver, "?")
    if dtype == 0x10:
        return str(struct.unpack("<i", struct.pack("<I", data))[0])
    if dtype == 0x11:
        return "0x%x" % data
    if dtype == 0x12:
        return "true" if data else "false"
    if 0x1C <= dtype <= 0x1F:
        return "#%08x" % data
    if dtype == 0x04:
        return repr(struct.unpack("<f", struct.pack("<I", data))[0])
    if dtype == 0x05:
        unit = data & 0xF
        return "%g%s" % (_complex_to_float(data), _DIM_UNITS[unit] if unit < len(_DIM_UNITS) else "?")
    if dtype == 0x06:
        unit = data & 0xF
        return "%g%s" % (_complex_to_float(data) * 100, _FRAC_UNITS[unit] if unit < len(_FRAC_UNITS) else "?")
    if dtype == 0x00:
        return "" if data == 0 else "@empty"
    return "type0x%02x(0x%x)" % (dtype, data)


def parse_axml(buf, resolver=None):
    """Decode binary XML. Returns (root, ns_map). root = {'tag','attrs','children'};
    attrs = [(qualified_name, text_value, dtype, data)]."""
    buf = memoryview(buf)
    typ, hsz, size = struct.unpack_from("<HHI", buf, 0)
    if typ != RES_XML_TYPE:
        raise ValueError("not binary XML (type 0x%x)" % typ)
    off = hsz
    strings = None
    resmap = []
    ns_map = {}
    root = {"tag": "#root", "attrs": [], "children": []}
    stack = [root]
    end = min(size, len(buf))
    while off + 8 <= end:
        ctyp, chsz, csz = struct.unpack_from("<HHI", buf, off)
        if csz == 0:
            break
        if ctyp == RES_STRING_POOL_TYPE:
            strings = StringPool(buf, off)
        elif ctyp == RES_XML_RESOURCE_MAP_TYPE:
            n = (csz - chsz) // 4
            resmap = list(struct.unpack_from("<%dI" % n, buf, off + chsz))
        elif ctyp == RES_XML_START_NAMESPACE_TYPE:
            prefix, uri = struct.unpack_from("<II", buf, off + chsz)
            ns_map[strings.get(uri)] = strings.get(prefix)
        elif ctyp == RES_XML_START_ELEMENT_TYPE:
            e = off + chsz
            _ns, name, astart, asize, acount, _idi, _cli, _sti = struct.unpack_from("<IIHHHHHH", buf, e)
            attrs = []
            for i in range(acount):
                a = e + astart + i * asize
                ans, aname, araw, _vsz, _r0, vtype, vdata = struct.unpack_from("<IIIHBBI", buf, a)
                an = strings.get(aname) or ""
                if not an and aname < len(resmap):
                    an = ATTR_IDS.get(resmap[aname], "attr_0x%08x" % resmap[aname])
                nsuri = strings.get(ans) if ans != 0xFFFFFFFF else None
                pref = "android" if nsuri == ANDROID_NS else (ns_map.get(nsuri) if nsuri else None)
                val = format_typed(vtype, vdata, strings, araw, resolver)
                attrs.append(((pref + ":" if pref else "") + an, val, vtype, vdata))
            node = {"tag": strings.get(name), "attrs": attrs, "children": []}
            stack[-1]["children"].append(node)
            stack.append(node)
        elif ctyp == RES_XML_END_ELEMENT_TYPE:
            if len(stack) > 1:
                stack.pop()
        elif ctyp == RES_XML_CDATA_TYPE:
            d, = struct.unpack_from("<I", buf, off + chsz)
            stack[-1]["children"].append({"text": strings.get(d)})
        off += csz
    return root, ns_map


def _xml_esc(s):
    return (s or "").replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace('"', "&quot;")


def to_xml(root, ns_map, value_filter=None) -> str:
    out = ['<?xml version="1.0" encoding="utf-8"?>']

    def rec(node, depth, first):
        ind = "    " * depth
        if "text" in node:
            out.append(ind + _xml_esc(node["text"]))
            return
        parts = [node["tag"]]
        if first:
            for uri, pref in ns_map.items():
                if pref:
                    parts.append('xmlns:%s="%s"' % (pref, uri))
        for (n, v, _t, _d) in node["attrs"]:
            v = "" if v is None else v
            if value_filter:
                v = value_filter(n, v)
            parts.append('%s="%s"' % (n, _xml_esc(v)))
        if node["children"]:
            out.append(ind + "<" + " ".join(parts) + ">")
            for c in node["children"]:
                rec(c, depth + 1, False)
            out.append(ind + "</%s>" % node["tag"])
        else:
            out.append(ind + "<" + " ".join(parts) + " />")

    for c in root["children"]:
        rec(c, 0, True)
    return "\n".join(out) + "\n"


def attr(node, key, default=None):
    """Attribute value by qualified ('android:name') or local ('name') name."""
    for (n, v, _t, _d) in node.get("attrs", []):
        if n == key or (":" not in key and n.split(":")[-1] == key):
            return v
    return default


def attr_raw(node, key):
    for a in node.get("attrs", []):
        if a[0] == key:
            return a
    return None


def walk(node):
    yield node
    for c in node.get("children", []):
        if "tag" in c:
            yield from walk(c)


def children(node, tag):
    return [c for c in node.get("children", []) if c.get("tag") == tag]


def load_restable(zf: zipfile.ZipFile):
    try:
        return ResTable(zf.read("resources.arsc"))
    except (KeyError, ValueError, struct.error):
        return None


def decode_manifest(zf: zipfile.ZipFile, restable=None):
    """(root, ns_map, restable) for the APK's AndroidManifest.xml."""
    if restable is None:
        restable = load_restable(zf)
    try:
        raw = zf.read("AndroidManifest.xml")
    except KeyError:
        raise InputError("AndroidManifest.xml not found")
    root, ns = parse_axml(raw, restable.name if restable else None)
    return root, ns, restable


def manifest_facts(root) -> dict:
    """Key facts from a decoded manifest tree."""
    m = next((c for c in root["children"] if c.get("tag") == "manifest"), None)
    if m is None:
        return {}
    facts = {
        "package": attr(m, "package"),
        "versionCode": attr(m, "android:versionCode"),
        "versionName": attr(m, "android:versionName"),
        "split": attr(m, "split"),
        "compileSdk": attr(m, "android:compileSdkVersion") or attr(m, "platformBuildVersionCode"),
        "isSplitRequired": attr(m, "android:isSplitRequired"),
        "requiredSplitTypes": attr(m, "android:requiredSplitTypes") or attr(m, "requiredSplitTypes"),
    }
    sdk = children(m, "uses-sdk")
    if sdk:
        facts["minSdk"] = attr(sdk[0], "android:minSdkVersion")
        facts["targetSdk"] = attr(sdk[0], "android:targetSdkVersion")
    app = children(m, "application")
    if app:
        a = app[0]
        facts["application"] = attr(a, "android:name")
        facts["label"] = attr(a, "android:label")
        facts["extractNativeLibs"] = attr(a, "android:extractNativeLibs")
        facts["debuggable"] = attr(a, "android:debuggable")
        facts["networkSecurityConfig"] = attr(a, "android:networkSecurityConfig")
        facts["usesCleartextTraffic"] = attr(a, "android:usesCleartextTraffic")
        launcher = []
        for c in a["children"]:
            if c.get("tag") not in ("activity", "activity-alias"):
                continue
            for f in children(c, "intent-filter"):
                acts = [attr(x, "android:name") for x in children(f, "action")]
                cats = [attr(x, "android:name") for x in children(f, "category")]
                if "android.intent.action.MAIN" in acts and "android.intent.category.LAUNCHER" in cats:
                    launcher.append(attr(c, "android:name"))
        facts["launcher"] = launcher
        for meta in children(a, "meta-data"):
            if attr(meta, "android:name") == "com.android.vending.splits.required":
                facts["splitsRequiredMeta"] = attr(meta, "android:value")
    return facts


# --------------------------------------------------------------------------------------
# DEX
# --------------------------------------------------------------------------------------

def _uleb(buf, off):
    result = shift = 0
    while True:
        b = buf[off]
        off += 1
        result |= (b & 0x7F) << shift
        if b < 0x80:
            return result, off
        shift += 7


def _mutf8(raw: bytes) -> str:
    try:
        return raw.decode("utf-8")
    except UnicodeDecodeError:
        pass
    raw = raw.replace(b"\xc0\x80", b"\x00")
    try:
        s = raw.decode("utf-8", "surrogatepass")
        return s.encode("utf-16-le", "surrogatepass").decode("utf-16-le", "replace")
    except UnicodeDecodeError:
        return raw.decode("utf-8", "backslashreplace")


# Instruction widths in 16-bit code units, indexed by opcode (Dalvik bytecode formats).
_W = [1] * 256
for _lo, _hi, _w in ((0x02, 0x02, 2), (0x03, 0x03, 3), (0x05, 0x05, 2), (0x06, 0x06, 3), (0x08, 0x08, 2),
                     (0x09, 0x09, 3), (0x13, 0x13, 2), (0x14, 0x14, 3), (0x15, 0x16, 2), (0x17, 0x17, 3),
                     (0x18, 0x18, 5), (0x19, 0x1A, 2), (0x1B, 0x1B, 3), (0x1C, 0x1C, 2), (0x1F, 0x20, 2),
                     (0x22, 0x23, 2), (0x24, 0x26, 3), (0x29, 0x29, 2), (0x2A, 0x2C, 3), (0x2D, 0x3D, 2),
                     (0x44, 0x6D, 2), (0x6E, 0x72, 3), (0x74, 0x78, 3), (0x90, 0xAF, 2), (0xD0, 0xE2, 2),
                     (0xFA, 0xFB, 4), (0xFC, 0xFD, 3), (0xFE, 0xFF, 2)):
    for _i in range(_lo, _hi + 1):
        _W[_i] = _w
WIDTHS = tuple(_W)

# Opcode kinds for the reference scanner: 1 const-string, 2 const-string/jumbo, 3 invoke (method ref
# in unit 1: invoke-kind 35c / range 3rc / polymorphic 45cc/4rcc), 4 nop (may start a payload).
_K = bytearray(256)
_K[0x00] = 4
_K[0x1A] = 1
_K[0x1B] = 2
for _i in list(range(0x6E, 0x73)) + list(range(0x74, 0x79)) + [0xFA, 0xFB]:
    _K[_i] = 3
OPKIND = bytes(_K)

ACC_FLAGS = [
    (0x1, "public"), (0x2, "private"), (0x4, "protected"), (0x8, "static"), (0x10, "final"),
    (0x20, "synchronized"), (0x40, "bridge"), (0x80, "varargs"), (0x100, "native"), (0x200, "interface"),
    (0x400, "abstract"), (0x800, "strictfp"), (0x1000, "synthetic"), (0x2000, "annotation"),
    (0x4000, "enum"), (0x10000, "constructor"), (0x20000, "declared-synchronized"),
]


def access_str(flags: int, kind: str = "method") -> str:
    out = []
    for bit, name in ACC_FLAGS:
        if not flags & bit:
            continue
        if kind == "field" and bit == 0x40:
            name = "volatile"
        elif kind == "field" and bit == 0x80:
            name = "transient"
        elif kind == "class" and bit == 0x20:
            continue
        out.append(name)
    return " ".join(out)


class ClassDef:
    __slots__ = ("type", "access", "super", "interfaces", "source", "class_data_off")

    def __init__(self, type_, access, super_, interfaces, source, class_data_off):
        self.type = type_
        self.access = access
        self.super = super_
        self.interfaces = interfaces
        self.source = source
        self.class_data_off = class_data_off


class Dex:
    """Lazy DEX reader. Strings are decoded on demand and cached."""

    def __init__(self, data: bytes, name: str = ""):
        if bytes(data[0:4]) != b"dex\n":
            raise ValueError("%s: not a dex file" % name)
        self.name = name
        self.buf = data
        self.version = bytes(data[4:7]).decode("ascii", "replace")
        (self.string_ids_size, self.string_ids_off, self.type_ids_size, self.type_ids_off,
         self.proto_ids_size, self.proto_ids_off, self.field_ids_size, self.field_ids_off,
         self.method_ids_size, self.method_ids_off, self.class_defs_size,
         self.class_defs_off) = struct.unpack_from("<12I", data, 0x38)
        self._sid = struct.unpack_from("<%dI" % self.string_ids_size, data, self.string_ids_off)
        self._tid = struct.unpack_from("<%dI" % self.type_ids_size, data, self.type_ids_off)
        self._scache = {}
        self._all_strings = None
        self._protos = {}
        self._class_defs = None
        self._units = None

    # -- tables ------------------------------------------------------------------------
    def string(self, i: int) -> str:
        s = self._scache.get(i)
        if s is None:
            b = self.buf
            _, off = _uleb(b, self._sid[i])
            end = b.index(b"\x00", off)
            s = _mutf8(bytes(b[off:end]))
            self._scache[i] = s
        return s

    def strings(self):
        if self._all_strings is None:
            self._all_strings = [self.string(i) for i in range(self.string_ids_size)]
        return self._all_strings

    def type(self, i: int) -> str:
        return self.string(self._tid[i])

    def proto(self, i: int):
        p = self._protos.get(i)
        if p is None:
            _shorty, ret, poff = struct.unpack_from("<III", self.buf, self.proto_ids_off + i * 12)
            params = ()
            if poff:
                n, = struct.unpack_from("<I", self.buf, poff)
                params = tuple(self.type(t) for t in struct.unpack_from("<%dH" % n, self.buf, poff + 4))
            p = (self.type(ret), params)
            self._protos[i] = p
        return p

    def method_parts(self, i: int):
        c, p, n = struct.unpack_from("<HHI", self.buf, self.method_ids_off + i * 8)
        ret, params = self.proto(p)
        return self.type(c), self.string(n), params, ret

    def method_ref(self, i: int) -> str:
        c, n, params, ret = self.method_parts(i)
        return "%s->%s(%s)%s" % (c, n, "".join(params), ret)

    def method_class(self, i: int) -> str:
        c, = struct.unpack_from("<H", self.buf, self.method_ids_off + i * 8)
        return self.type(c)

    def field_ref(self, i: int) -> str:
        c, t, n = struct.unpack_from("<HHI", self.buf, self.field_ids_off + i * 8)
        return "%s->%s:%s" % (self.type(c), self.string(n), self.type(t))

    @property
    def class_defs(self):
        if self._class_defs is None:
            out = []
            b = self.buf
            for i in range(self.class_defs_size):
                ci, af, sup, ioff, src, _aoff, cdoff, _svoff = struct.unpack_from("<8I", b, self.class_defs_off + i * 32)
                interfaces = ()
                if ioff:
                    n, = struct.unpack_from("<I", b, ioff)
                    interfaces = tuple(self.type(t) for t in struct.unpack_from("<%dH" % n, b, ioff + 4))
                out.append(ClassDef(
                    self.type(ci), af,
                    self.type(sup) if sup != 0xFFFFFFFF else None,
                    interfaces,
                    self.string(src) if src != 0xFFFFFFFF else None,
                    cdoff))
            self._class_defs = out
        return self._class_defs

    def class_types(self):
        """Fast path: defined class descriptors only."""
        b = self.buf
        return [self.type(struct.unpack_from("<I", b, self.class_defs_off + i * 32)[0])
                for i in range(self.class_defs_size)]

    def class_members(self, cd: ClassDef):
        """(fields, methods): fields = [(field_idx, access, is_static)],
        methods = [(method_idx, access, code_off, is_direct)]"""
        fields, methods = [], []
        off = cd.class_data_off
        if not off:
            return fields, methods
        b = self.buf
        sf, off = _uleb(b, off)
        inf, off = _uleb(b, off)
        dm, off = _uleb(b, off)
        vm, off = _uleb(b, off)
        for count, static in ((sf, True), (inf, False)):
            idx = 0
            for _ in range(count):
                d, off = _uleb(b, off)
                idx += d
                acc, off = _uleb(b, off)
                fields.append((idx, acc, static))
        for count, direct in ((dm, True), (vm, False)):
            idx = 0
            for _ in range(count):
                d, off = _uleb(b, off)
                idx += d
                acc, off = _uleb(b, off)
                code, off = _uleb(b, off)
                methods.append((idx, acc, code, direct))
        return fields, methods

    # -- code --------------------------------------------------------------------------
    @property
    def units(self):
        if self._units is None:
            a = array.array("H")
            n = len(self.buf) & ~1
            a.frombytes(bytes(self.buf[:n]))
            if sys.byteorder != "little":
                a.byteswap()
            self._units = a
        return self._units

    def scan_refs(self, want_strings=None, want_methods=None, class_filter=None):
        """Walk every code_item and yield (caller_method_idx, kind, target_idx) where kind is
        's' (const-string / const-string/jumbo with string idx in want_strings) or
        'm' (invoke-* whose method idx is in want_methods). Switch/array payloads are skipped."""
        want_s = want_strings or set()
        want_m = want_methods or set()
        if not want_s and not want_m:
            return
        u = self.units
        W = WIDTHS
        K = OPKIND
        b = self.buf
        for cd in self.class_defs:
            if class_filter is not None and not class_filter(cd.type):
                continue
            _f, methods = self.class_members(cd)
            for midx, _acc, code_off, _d in methods:
                if not code_off:
                    continue
                insns_size, = struct.unpack_from("<I", b, code_off + 12)
                pc = (code_off + 16) >> 1
                end = pc + insns_size
                while pc < end:
                    x = u[pc]
                    op = x & 0xFF
                    k = K[op]
                    if k:
                        if k == 3:
                            if u[pc + 1] in want_m:
                                yield midx, "m", u[pc + 1]
                        elif k == 1:
                            if u[pc + 1] in want_s:
                                yield midx, "s", u[pc + 1]
                        elif k == 2:
                            si = u[pc + 1] | (u[pc + 2] << 16)
                            if si in want_s:
                                yield midx, "s", si
                        elif x:  # nop with high byte set = payload pseudo-instruction
                            if x == 0x0100:    # packed-switch-payload
                                pc += 4 + u[pc + 1] * 2
                                continue
                            if x == 0x0200:    # sparse-switch-payload
                                pc += 2 + u[pc + 1] * 4
                                continue
                            if x == 0x0300:    # fill-array-data-payload
                                width = u[pc + 1]
                                size = u[pc + 2] | (u[pc + 3] << 16)
                                pc += 4 + (size * width + 1) // 2
                                continue
                    pc += W[op]


def dex_names(zf: zipfile.ZipFile):
    names = [n for n in zf.namelist() if re.fullmatch(r"classes\d*\.dex", n)]
    return sorted(names, key=lambda s: (len(s), s))


def load_dexes(src: ApkSet):
    """[Dex] from the base APK of a bundle/apk, or a raw .dex file (cached per ApkSet)."""
    cached = getattr(src, "_dexes", None)
    if cached is not None:
        return cached
    if src.kind == "raw":
        data = src.raw_bytes()
        if data[:4] != b"dex\n":
            raise InputError("%s: not a zip/apk and not a dex file" % src.path)
        dexes = [Dex(data, os.path.basename(src.path))]
    else:
        zf = src.apk_zip(src.base_name)
        names = dex_names(zf)
        if not names:
            raise InputError("%s: no classes*.dex in %s" % (src.path, src.base_name))
        dexes = [Dex(zf.read(n), n) for n in names]
    src._dexes = dexes
    return dexes


def dex_header_summary(data: bytes) -> dict:
    """Cheap header-only summary (version, counts) without parsing tables."""
    if data[:4] != b"dex\n":
        return {}
    vals = struct.unpack_from("<12I", data, 0x38)
    return {"version": data[4:7].decode("ascii", "replace"), "strings": vals[0], "types": vals[2],
            "methods": vals[8], "classes": vals[10], "size": len(data)}


def smali_to_java(desc: str) -> str:
    if desc.startswith("L") and desc.endswith(";"):
        return desc[1:-1].replace("/", ".")
    return desc


def is_first_party(desc: str, prefixes=FIRST_PARTY_PREFIXES) -> bool:
    return desc.startswith(tuple(prefixes))


# --------------------------------------------------------------------------------------
# Hermes
# --------------------------------------------------------------------------------------

def hbc_sniff(head: bytes):
    """(is_hbc, version) from the first 12 bytes of a bundle."""
    if len(head) >= 12 and head[:8] == HBC_MAGIC_BYTES:
        return True, struct.unpack_from("<I", head, 8)[0]
    return False, None


def read_bundle(src: ApkSet, entry: str = BUNDLE_PATH):
    """(bundle_bytes, where) from a raw bundle file, an APK, or a bundle's APKs."""
    if src.kind == "raw":
        return src.raw_bytes(), src.path
    for name in src.apk_names:
        zf = src.apk_zip(name)
        try:
            return zf.read(entry), "%s!%s" % (src.split_short(name), entry)
        except KeyError:
            continue
    raise InputError("%s: %s not found in %s" % (src.path, entry, ", ".join(src.apk_names)))

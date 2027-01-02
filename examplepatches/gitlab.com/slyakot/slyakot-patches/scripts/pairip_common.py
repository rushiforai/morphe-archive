#!/usr/bin/env python3
"""Shared helpers for PairIP triage and hidden-string capture.

The "strict holder" heuristic below is the one that matched the recovered
Weather Network and TuneIn maps: PairIP holder classes declare many static
String fields, have no methods, and never assign those fields themselves
(PairIP's native VM fills them at startup).  Dumping extra app classes is
harmless, but missing a holder loses strings, so keep the heuristic explicit.
"""

from __future__ import annotations

import os
import re
import shutil
import struct
import subprocess
import zipfile
from pathlib import Path

_FIELD_RE = re.compile(
    r"^\.field\s+(?:(?:public|private|protected|final|synthetic|volatile)\s+)*static\s+"
    r"(?:(?:public|private|protected|final|synthetic|volatile)\s+)*"
    r"([A-Za-z0-9_$]+):Ljava/lang/String;(.*)$"
)
_CLASS_RE = re.compile(r"^\.class\s+.*?(L[^;\s]+;)", re.MULTILINE)
_METHOD_RE = re.compile(r"^\.method\b", re.MULTILINE)
_MORPHE_CN_RE = re.compile(rb"\x06\x03\x55\x04\x03[\x0c\x13]\x06Morphe")


def find_smali_dirs(apktool_dir: str | os.PathLike[str]) -> list[Path]:
    """Return the smali* directories of an apktool output tree."""
    root = Path(apktool_dir)
    if (root / "apktool").is_dir():
        root = root / "apktool"
    if not root.is_dir():
        return []
    return sorted(
        p
        for p in root.iterdir()
        if p.is_dir() and (p.name == "smali" or p.name.startswith("smali_classes"))
    )


def find_holder_classes(
    apktool_dir: str | os.PathLike[str], min_fields: int = 5
) -> dict[str, list[str]]:
    """Find PairIP hidden-string holder classes in a decompiled apktool tree.

    Returns a dict of ``L...;`` descriptors -> static String field names, sorted
    by descriptor.  Only classes with no methods (and therefore no bytecode
    initializers / ``sput`` assignments) are returned; compile-time constant
    interfaces/classes are excluded by requiring that the String fields have no
    inline initializer.
    """
    holders: dict[str, list[str]] = {}
    rg = shutil.which("rg")
    for smali_dir in find_smali_dirs(apktool_dir):
        candidates: list[str] = []
        used_rg = False
        if rg:
            try:
                proc = subprocess.run(
                    [
                        rg,
                        "-l",
                        "--glob",
                        "*.smali",
                        r"^\.field\s+(?:[a-z]+\s+)*static\s+(?:[a-z]+\s+)*[A-Za-z0-9_$]+:Ljava/lang/String;",
                        str(smali_dir),
                    ],
                    capture_output=True,
                    text=True,
                    timeout=60,
                    check=False,
                )
                if proc.returncode in (0, 1):
                    used_rg = True
                    candidates = [line for line in proc.stdout.splitlines() if line]
            except (OSError, subprocess.TimeoutExpired):
                pass
        if not used_rg:
            for dirpath, _dirnames, filenames in os.walk(smali_dir):
                for filename in filenames:
                    if filename.endswith(".smali"):
                        candidates.append(os.path.join(dirpath, filename))
        for path in candidates:
            try:
                with open(path, encoding="utf-8", errors="ignore") as fh:
                    text = fh.read()
            except OSError:
                continue
            if _METHOD_RE.search(text):
                continue
            fields: list[str] = []
            for line in text.splitlines():
                if not line.startswith(".field "):
                    continue
                match = _FIELD_RE.match(line)
                if match and " = " not in line:
                    fields.append(match.group(1))
            if len(fields) < min_fields:
                continue
            class_match = _CLASS_RE.search(text)
            if class_match:
                descriptor = class_match.group(1)
            else:
                rel = os.path.relpath(path, smali_dir)
                descriptor = "L" + rel[: -len(".smali")].replace(os.sep, "/") + ";"
            holders[descriptor] = fields
    return dict(sorted(holders.items()))


def descriptor_to_name(descriptor: str) -> str:
    """``Lcom/example/Foo;`` -> ``com.example.Foo``."""
    value = descriptor.strip()
    if value.startswith("L") and value.endswith(";"):
        return value[1:-1].replace("/", ".")
    return value


def dotted_to_descriptor(name: str) -> str:
    """``com.example.Foo`` -> ``Lcom/example/Foo;`` (leaves descriptors alone)."""
    value = name.strip()
    if value.startswith("L") and value.endswith(";"):
        return value
    return "L" + value.replace(".", "/") + ";"


def read_class_spec(path: str | os.PathLike[str]) -> list[str]:
    """Read holder class descriptors from a JSON file (dict or list)."""
    import json

    data = json.loads(Path(path).read_text(encoding="utf-8"))
    if isinstance(data, dict):
        # holders_candidates.json style: {descriptor: [field names]}
        keys = list(data.keys())
    elif isinstance(data, list):
        keys = [str(item) for item in data]
    else:
        raise ValueError(f"{path}: expected a JSON object or array")
    result = []
    for key in keys:
        key = key.strip()
        if not key:
            continue
        result.append(
            key if key.startswith("L") and key.endswith(";") else dotted_to_descriptor(key)
        )
    return sorted(set(result))


def version_in_name(version: str, name: str) -> bool:
    """True if ``name`` contains exactly ``version`` (``8.0`` does not match ``18.0`` or ``8.0.1``)."""
    return bool(
        version and re.search(rf"(?<![\d.]){re.escape(version)}(?!\d|\.\d)", name)
    )


def apktool_version(apktool_dir: str | os.PathLike[str]) -> tuple[str, str] | None:
    """Return (versionName, versionCode) from an apktool tree, or None if unknown."""
    root = Path(apktool_dir)
    for path in (root / "apktool.yml", root / "apktool" / "apktool.yml"):
        if path.is_file():
            text = path.read_text(encoding="utf-8", errors="ignore")
            name = re.search(r"^\s+versionName:\s*(.+?)\s*$", text, re.M)
            code = re.search(r"^\s+versionCode:\s*(.+?)\s*$", text, re.M)
            if name and code:
                return name.group(1).strip("'\""), code.group(1).strip("'\"")
    return None


def _normalize_slug(name: str) -> str:
    slug = re.sub(r"[^a-z0-9]", "", name.lower())
    if slug.startswith("the") and len(slug) > 3:
        slug = slug[3:]
    return slug


def find_dist_dir(repo: Path, app_slug: str | None) -> tuple[str | None, Path | None]:
    """Resolve the persistent ``dist/<dir>`` folder for an app slug.

    Handles naming differences between ``patches/.../<slug>/`` and
    ``dist/<folder>/`` (for example ``weathernetwork`` vs ``theweathernetwork``).
    """
    if not app_slug:
        return None, None
    dist_root = repo / "dist"
    direct = dist_root / app_slug
    if direct.is_dir():
        return app_slug, direct
    if not dist_root.is_dir():
        return app_slug, None
    want = _normalize_slug(app_slug)
    for child in sorted(dist_root.iterdir()):
        if not child.is_dir():
            continue
        if _normalize_slug(child.name) == want:
            return child.name, child
    return app_slug, None


def find_eocd_cd_offset(tail_bytes: bytes) -> int | None:
    """Return the ZIP Central Directory offset from an APK's trailing bytes."""
    eocd = tail_bytes.rfind(b"PK\x05\x06")
    if eocd < 0 or eocd + 22 > len(tail_bytes):
        return None
    return struct.unpack("<I", tail_bytes[eocd + 16 : eocd + 20])[0]


def has_morphe_signer_block(sig_block: bytes) -> bool:
    """Return True if an APK Signing Block contains a ``CN=Morphe`` certificate."""
    return b"APK Sig Block 42" in sig_block and bool(_MORPHE_CN_RE.search(sig_block))


def is_morphe_signed_apk(apk_path: str | os.PathLike[str]) -> bool:
    """Return True if the local APK file appears to be signed by Morphe."""
    path = Path(apk_path)
    try:
        size = path.stat().st_size
        with path.open("rb") as fh:
            fh.seek(max(0, size - 65557))
            tail = fh.read()
            cd_off = find_eocd_cd_offset(tail)
            if cd_off is not None and 0 < cd_off <= size:
                start = max(0, cd_off - 16384)
                fh.seek(start)
                if has_morphe_signer_block(fh.read(cd_off - start)):
                    return True
    except OSError:
        return False
    try:
        with zipfile.ZipFile(path) as zf:
            for name in zf.namelist():
                if name.startswith("META-INF/") and name.upper().endswith((".RSA", ".DSA", ".EC")):
                    if _MORPHE_CN_RE.search(zf.read(name)):
                        return True
    except (OSError, zipfile.BadZipFile):
        pass
    return False

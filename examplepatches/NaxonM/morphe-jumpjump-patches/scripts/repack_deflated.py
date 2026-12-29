#!/usr/bin/env python3
# Language: Python 3 | File: scripts/repack_deflated.py | Runtime: stdlib + Android build-tools (zipalign, apksigner)
"""Repack a patched Morphe APK with deflated native libraries (extractNativeLibs=true) for smaller downloads.

Note: reduces APK download size by ~50-57% (ideal for Telegram/mobile-data distribution).
Installed disk usage increases (~40 MiB higher) because Android extracts uncompressed .so files
to /data/app/.../lib/ at install time.

Signing safety:
- Never auto-generates a keystore.
- Requires an explicit existing keystore and expected certificate SHA-256 fingerprint.
- Passes keystore/key passwords via environment variables (env:), never CLI pass: arguments.
"""

from __future__ import annotations

import argparse
import os
import re
import shutil
import struct
import subprocess
import zipfile
from pathlib import Path

ATTR_EXTRACT_NATIVE_LIBS = 0x010104EA
RES_STRING_POOL_TYPE = 0x0001
RES_XML_RESOURCE_MAP_TYPE = 0x0180
RES_XML_START_ELEMENT_TYPE = 0x0102
TYPE_INT_BOOLEAN = 0x12
UTF8_FLAG = 1 << 8


def find_build_tool(name: str) -> str:
    found = shutil.which(name)
    if found:
        return found
    for env_key in ("ANDROID_HOME", "ANDROID_SDK_ROOT"):
        root = os.environ.get(env_key)
        if not root:
            continue
        bt_dir = Path(root) / "build-tools"
        if not bt_dir.is_dir():
            continue
        for ver_dir in sorted(bt_dir.iterdir(), reverse=True):
            for candidate in (ver_dir / name, ver_dir / f"{name}.exe", ver_dir / f"{name}.bat"):
                if candidate.is_file():
                    return str(candidate)
    local_app = os.environ.get("LOCALAPPDATA")
    if local_app:
        bt_dir = Path(local_app) / "Android" / "Sdk" / "build-tools"
        if bt_dir.is_dir():
            for ver_dir in sorted(bt_dir.iterdir(), reverse=True):
                for candidate in (ver_dir / name, ver_dir / f"{name}.exe", ver_dir / f"{name}.bat"):
                    if candidate.is_file():
                        return str(candidate)
    raise FileNotFoundError(f"Android build-tool '{name}' not found in PATH or ANDROID_HOME/build-tools")


def _decode_len_utf8(buf: bytes, pos: int, end: int) -> tuple[int, int]:
    if pos >= end:
        raise ValueError("Truncated UTF-8 length in AXML string pool")
    b = buf[pos]
    pos += 1
    if b & 0x80:
        if pos >= end:
            raise ValueError("Truncated 2-byte UTF-8 length in AXML string pool")
        return ((b & 0x7F) << 8) | buf[pos], pos + 1
    return b, pos


def _decode_len_utf16(buf: bytes, pos: int, end: int) -> tuple[int, int]:
    if pos + 2 > end:
        raise ValueError("Truncated UTF-16 length in AXML string pool")
    v = struct.unpack_from("<H", buf, pos)[0]
    pos += 2
    if v & 0x8000:
        if pos + 2 > end:
            raise ValueError("Truncated 2-unit UTF-16 length in AXML string pool")
        v2 = struct.unpack_from("<H", buf, pos)[0]
        return ((v & 0x7FFF) << 16) | v2, pos + 2
    return v, pos


def _parse_string_pool(axml: bytes, pos: int, hdr_sz: int, csz: int) -> list[str]:
    chunk_end = pos + csz
    if hdr_sz < 28 or chunk_end > len(axml):
        raise ValueError("Invalid AXML string pool chunk bounds")
    string_count, _style_count, flags, strings_start, _styles_start = struct.unpack_from("<IIIII", axml, pos + 8)
    offsets_pos = pos + hdr_sz
    offsets_end = offsets_pos + string_count * 4
    strings_base = pos + strings_start
    if offsets_end > chunk_end or strings_base > chunk_end:
        raise ValueError("AXML string pool table out of bounds")

    is_utf8 = (flags & UTF8_FLAG) != 0
    out: list[str] = []
    for i in range(string_count):
        rel = struct.unpack_from("<I", axml, offsets_pos + i * 4)[0]
        sp = strings_base + rel
        if sp >= chunk_end:
            raise ValueError(f"AXML string index {i} out of bounds")
        if is_utf8:
            _u16len, sp = _decode_len_utf8(axml, sp, chunk_end)
            byte_len, sp = _decode_len_utf8(axml, sp, chunk_end)
            if sp + byte_len > chunk_end:
                raise ValueError(f"AXML UTF-8 string {i} truncated")
            out.append(axml[sp : sp + byte_len].decode("utf-8", errors="replace"))
        else:
            u16len, sp = _decode_len_utf16(axml, sp, chunk_end)
            byte_len = u16len * 2
            if sp + byte_len > chunk_end:
                raise ValueError(f"AXML UTF-16 string {i} truncated")
            out.append(axml[sp : sp + byte_len].decode("utf-16le", errors="replace"))
    return out


def set_extract_native_libs_true(axml: bytes) -> bytes:
    """Flip android:extractNativeLibs on <application> to true in compiled binary AXML."""
    if len(axml) < 8:
        raise ValueError("Invalid binary AndroidManifest.xml (too short)")
    root_type, root_hdr, total_size = struct.unpack_from("<HHI", axml, 0)
    if root_type != 0x0003 or root_hdr < 8 or total_size > len(axml):
        raise ValueError("Invalid binary AndroidManifest.xml root header")

    strings: list[str] | None = None
    attr_name_idx: int | None = None
    pos = root_hdr
    while pos + 8 <= total_size:
        ctype, hdr_sz, csz = struct.unpack_from("<HHI", axml, pos)
        if hdr_sz < 8 or csz < hdr_sz or pos + csz > total_size:
            raise ValueError(f"Corrupt AXML chunk at offset {pos}")
        if ctype == RES_STRING_POOL_TYPE and strings is None:
            strings = _parse_string_pool(axml, pos, hdr_sz, csz)
        elif ctype == RES_XML_RESOURCE_MAP_TYPE:
            payload = csz - hdr_sz
            if payload % 4 != 0:
                raise ValueError("Corrupt AXML resource map length")
            count = payload // 4
            ids = struct.unpack_from(f"<{count}I", axml, pos + hdr_sz)
            if ATTR_EXTRACT_NATIVE_LIBS in ids:
                attr_name_idx = ids.index(ATTR_EXTRACT_NATIVE_LIBS)
        pos += csz

    if strings is None:
        raise ValueError("Missing AXML string pool")
    if attr_name_idx is None:
        raise ValueError("android:extractNativeLibs (0x010104ea) not found in manifest resource map")

    buf = bytearray(axml)
    pos = root_hdr
    updated = 0
    found_app = False
    while pos + 8 <= total_size:
        ctype, hdr_sz, csz = struct.unpack_from("<HHI", buf, pos)
        chunk_end = pos + csz
        if ctype == RES_XML_START_ELEMENT_TYPE:
            if csz < 36 or hdr_sz < 16:
                raise ValueError(f"Corrupt START_ELEMENT chunk at offset {pos}")
            elem_name_idx = struct.unpack_from("<I", buf, pos + 20)[0]
            if elem_name_idx >= len(strings):
                raise ValueError(f"START_ELEMENT name index {elem_name_idx} out of bounds")
            elem_name = strings[elem_name_idx]
            attr_start = struct.unpack_from("<H", buf, pos + 24)[0]
            attr_size = struct.unpack_from("<H", buf, pos + 26)[0]
            attr_count = struct.unpack_from("<H", buf, pos + 28)[0]
            if elem_name == "application":
                found_app = True
                if attr_count > 0 and attr_size < 20:
                    raise ValueError(f"Unexpected AXML attribute size {attr_size}")
                base = pos + 16 + attr_start
                for i in range(attr_count):
                    ao = base + i * attr_size
                    if ao + 20 > chunk_end:
                        raise ValueError("AXML attribute entry out of bounds")
                    name_idx = struct.unpack_from("<I", buf, ao + 4)[0]
                    dtype = buf[ao + 15]
                    if name_idx == attr_name_idx:
                        if dtype != TYPE_INT_BOOLEAN:
                            raise ValueError(f"extractNativeLibs has unexpected type 0x{dtype:02x}")
                        struct.pack_into("<I", buf, ao + 16, 0xFFFFFFFF)
                        updated += 1
        pos = chunk_end

    if not found_app:
        raise ValueError("Missing <application> element in AndroidManifest.xml")
    if updated != 1:
        raise ValueError(f"Expected exactly 1 extractNativeLibs attribute on <application>, found {updated}")
    return bytes(buf)


def normalize_sha256(raw: str) -> str:
    cleaned = raw.replace(":", "").strip().lower()
    if not re.fullmatch(r"[0-9a-f]{64}", cleaned):
        raise ValueError(f"Expected 64-hex-char SHA-256 certificate digest, got: {raw!r}")
    return cleaned


def verify_cert_sha256(apksigner: str, apk_path: Path, expected_sha256: str) -> str:
    res = subprocess.run(
        [apksigner, "verify", "--print-certs", str(apk_path)],
        check=True,
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
    )
    digests = re.findall(r"SHA-256 digest:\s*([0-9a-fA-F:]+)", res.stdout)
    if not digests:
        raise RuntimeError(f"apksigner did not report a SHA-256 digest for {apk_path}")
    actual = normalize_sha256(digests[0])
    if actual != expected_sha256:
        raise RuntimeError(
            f"Certificate SHA-256 mismatch!\n"
            f"  expected: {expected_sha256}\n"
            f"  actual:   {actual}"
        )
    return actual


def repack_apk(
    src: Path,
    dst: Path,
    level: int,
    ks_path: Path,
    alias: str,
    expected_sha256: str,
    ks_pass_env: str,
    key_pass_env: str,
) -> None:
    if not src.is_file():
        raise FileNotFoundError(f"Input APK not found: {src}")
    if not ks_path.is_file():
        raise FileNotFoundError(
            f"Keystore not found: {ks_path}. Refusing to auto-generate a debug keystore."
        )
    if not os.environ.get(ks_pass_env):
        raise ValueError(f"Environment variable '{ks_pass_env}' must be set with the keystore password.")
    if not os.environ.get(key_pass_env):
        raise ValueError(f"Environment variable '{key_pass_env}' must be set with the key password.")
    expected = normalize_sha256(expected_sha256)

    zipalign = find_build_tool("zipalign")
    apksigner = find_build_tool("apksigner")

    dst.parent.mkdir(parents=True, exist_ok=True)
    tmp_raw = dst.with_suffix(".raw.tmp.apk")
    tmp_aligned = dst.with_suffix(".aligned.tmp.apk")

    try:
        deflated_libs = 0
        with zipfile.ZipFile(src, "r") as zin, zipfile.ZipFile(tmp_raw, "w", allowZip64=False) as zout:
            for info in zin.infolist():
                fn = info.filename
                if fn.startswith("META-INF/") and fn.upper().endswith((".SF", ".RSA", ".DSA", ".EC", ".MF")):
                    continue
                data = zin.read(fn)
                if fn == "AndroidManifest.xml":
                    data = set_extract_native_libs_true(data)
                zi = zipfile.ZipInfo(fn, date_time=info.date_time)
                zi.external_attr = info.external_attr
                if fn.startswith("lib/") and fn.endswith(".so"):
                    zi.compress_type = zipfile.ZIP_DEFLATED
                    zout.writestr(zi, data, compresslevel=level)
                    deflated_libs += 1
                elif info.compress_type == zipfile.ZIP_DEFLATED:
                    zi.compress_type = zipfile.ZIP_DEFLATED
                    zout.writestr(zi, data, compresslevel=level)
                else:
                    zi.compress_type = zipfile.ZIP_STORED
                    zout.writestr(zi, data)

        subprocess.run([zipalign, "-f", "-P", "16", "4", str(tmp_raw), str(tmp_aligned)], check=True)
        subprocess.run(
            [
                apksigner, "sign",
                "--ks", str(ks_path),
                "--ks-pass", f"env:{ks_pass_env}",
                "--ks-key-alias", alias,
                "--key-pass", f"env:{key_pass_env}",
                "--out", str(dst),
                str(tmp_aligned),
            ],
            check=True,
        )
        try:
            verified_sha = verify_cert_sha256(apksigner, dst, expected)
        except Exception:
            if dst.exists():
                dst.unlink()
            raise
    finally:
        for p in (tmp_raw, tmp_aligned, Path(f"{dst}.idsig")):
            if p.exists():
                p.unlink()

    before = src.stat().st_size
    after = dst.stat().st_size
    delta_pct = ((after - before) / before) * 100.0 if before else 0.0
    print(
        f"Repacked {deflated_libs} native libs (deflate-{level}): "
        f"{before / 1048576:.2f} MiB -> {after / 1048576:.2f} MiB ({delta_pct:+.1f}%) | "
        f"cert={verified_sha[:12]}... | {dst}"
    )


def main() -> int:
    parser = argparse.ArgumentParser(
        description="Repack APK with deflated .so libs (extractNativeLibs=true) and verified release signing."
    )
    parser.add_argument("input_apk", type=Path, help="Source patched APK")
    parser.add_argument("output_apk", type=Path, help="Destination deflated & signed APK")
    parser.add_argument("--level", type=int, default=6, choices=range(1, 10), help="Deflate level (1-9, default 6)")
    parser.add_argument(
        "--keystore",
        type=Path,
        default=Path(os.environ["JJ_KS_PATH"]) if os.environ.get("JJ_KS_PATH") else None,
        required=not bool(os.environ.get("JJ_KS_PATH")),
        help="Existing signing keystore path (env: JJ_KS_PATH)",
    )
    parser.add_argument(
        "--ks-alias",
        default=os.environ.get("JJ_KEY_ALIAS"),
        required=not bool(os.environ.get("JJ_KEY_ALIAS")),
        help="Signing key alias (env: JJ_KEY_ALIAS)",
    )
    parser.add_argument(
        "--expected-sha256",
        default=os.environ.get("JJ_EXPECTED_CERT_SHA256"),
        required=not bool(os.environ.get("JJ_EXPECTED_CERT_SHA256")),
        help="Expected signer certificate SHA-256 hex digest (env: JJ_EXPECTED_CERT_SHA256)",
    )
    parser.add_argument(
        "--ks-pass-env",
        default="JJ_KS_PASS",
        help="Name of env var holding keystore password (default: JJ_KS_PASS)",
    )
    parser.add_argument(
        "--key-pass-env",
        default="JJ_KEY_PASS",
        help="Name of env var holding key password (default: JJ_KEY_PASS)",
    )
    args = parser.parse_args()

    repack_apk(
        args.input_apk,
        args.output_apk,
        args.level,
        args.keystore,
        args.ks_alias,
        args.expected_sha256,
        args.ks_pass_env,
        args.key_pass_env,
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

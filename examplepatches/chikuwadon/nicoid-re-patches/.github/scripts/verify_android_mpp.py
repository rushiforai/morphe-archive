#!/usr/bin/env python3
"""Fail closed if a Morphe .mpp cannot be loaded by Morphe Manager as Android DEX."""
from __future__ import annotations
import sys
import re
import hashlib
import zlib
from pathlib import Path
from zipfile import BadZipFile, ZipFile
from verify_runtime_inventory import requires_profile, verify_bundle, dex_inventory
from io import BytesIO

def require(ok: bool, message: str) -> None:
    if not ok:
        raise ValueError(message)

def validate_manager_dex(dex: bytes) -> dict:
    require(len(dex) >= 112, "Morphe Manager patch DEX is truncated")
    require(dex[:4] == b"dex\n" and dex[7] == 0 and dex[4:7].isdigit(),
            "Missing or invalid root classes.dex header")
    require(int.from_bytes(dex[32:36], "little") == len(dex),
            "Root classes.dex size does not match its header")
    count = int.from_bytes(dex[96:100], "little")
    require(count > 0, "Root classes.dex contains no patch classes")
    require(b"NicoidModPatchKt" in dex and b"app/nicoid/patches" in dex,
            "Root classes.dex does not contain nicoid Re patch entry point")
    return {"bytes": len(dex), "class_defs": count}

def validate_manifest_version(manifest: bytes, version: str) -> None:
    # Manifest sections may define unrelated attributes. Only the unfolded main
    # section's exact Version field identifies the candidate, never Patcher-Version.
    main = manifest.replace(b"\r\n", b"\n").replace(b"\r", b"\n").split(b"\n\n", 1)[0]
    lines = main.replace(b"\n ", b"").split(b"\n")
    versions = [line.partition(b": ")[2] for line in lines
                if line.partition(b":")[0].lower() == b"version"]
    require(versions == [version.encode("ascii")], "Incorrect MPP manifest version")


def dex_integrity(data: bytes) -> None:
    view = memoryview(data)
    require(hashlib.sha1(view[32:]).digest() == data[12:32], "Invalid DEX signature")
    require(zlib.adler32(view[12:]) == int.from_bytes(data[8:12], "little"), "Invalid DEX checksum")


def verify_no_test_classes(bundle: ZipFile, depth: int = 0, *, preloaded=None, checksums=False) -> int:
    require(depth <= 4, "Unexpected nested archive depth")
    names = bundle.namelist()
    require(len(names) == len(set(names)), "Duplicate archive members")
    count = 0
    prefixes = ("junit/", "org/junit/", "org/opentest4j/", "org/apiguardian/")
    preloaded = preloaded or {}
    for entry in bundle.infolist():
        name = entry.filename
        if name.endswith(".class"):
            normalized = name.split("/", 3)[-1] if name.startswith("META-INF/versions/") else name
            require(not normalized.startswith(prefixes), "Test library class in delivery: " + name)
        if name.endswith((".dex", ".mpe", ".zip", ".jar", ".apk")):
            data = preloaded[name] if name in preloaded else bundle.read(entry)
            if data.startswith(b"dex\n"):
                if checksums:
                    dex_integrity(data)
                dex_inventory(data, forbid_test_classes=True)
                count += 1
            elif data.startswith(b"PK"):
                with ZipFile(BytesIO(data)) as nested:
                    count += verify_no_test_classes(nested, depth + 1, checksums=checksums)
            else:
                raise ValueError("Invalid executable/archive payload: " + name)
        elif depth == 0 and name not in preloaded:
            # Preserve whole-MPP CRC checks without inflating executable entries twice.
            with bundle.open(entry) as stream:
                while stream.read(1 << 16):
                    pass
    return count

def validate_mpp(path: Path, version: str) -> dict:
    require(path.is_file(), f"Missing MPP: {path}")
    try:
        with ZipFile(path) as bundle:
            names = bundle.namelist()
            require(names.count("classes.dex") == 1,
                    "Morphe Manager requires exactly one root classes.dex; do not publish a JVM-only MPP")
            dex = bundle.read("classes.dex")
            info = validate_manager_dex(dex)
            match = re.match(r"(\d+)\.(\d+)\.(\d+)", version)
            modern = bool(match and tuple(map(int, match.groups())) >= (2, 6, 2))
            if modern:
                require(dex[:8] == b"dex\n038\0", "Android 8 requires root DEX 038")
            require("nicoid/helpers.mpe" in names, "Missing nicoid runtime helper DEX")
            require("nicoid/method-delta.dex" in names, "Missing native method DEX")
            require("META-INF/MANIFEST.MF" in names, "Missing MPP manifest")
            manifest = bundle.read("META-INF/MANIFEST.MF")
            validate_manifest_version(manifest, version)
            info["test_class_audit_dex_count"] = verify_no_test_classes(
                bundle, preloaded={"classes.dex": dex, "META-INF/MANIFEST.MF": manifest}, checksums=modern)
            if requires_profile(version):
                info["runtime_inventory"] = verify_bundle(bundle, version)
            return info
    except BadZipFile as e:
        raise ValueError("Invalid MPP ZIP") from e

if __name__ == "__main__":
    try:
        if len(sys.argv) != 3:
            raise ValueError("Usage: verify_android_mpp.py <mpp> <expected-version>")
        data = validate_mpp(Path(sys.argv[1]),sys.argv[2])
        print(f"PASS: Morphe Manager loadable root classes.dex ({data['bytes']} bytes, {data['class_defs']} classes)")
        print("PASS: no JUnit-related class definitions in audited delivery DEX/ZIP entries", data["test_class_audit_dex_count"])
        if "runtime_inventory" in data:
            print("PASS: independent dual-runtime inventory", data["runtime_inventory"])
    except (ValueError,OSError,KeyError) as e:
        print("::error::"+str(e),file=sys.stderr)
        raise SystemExit(1)

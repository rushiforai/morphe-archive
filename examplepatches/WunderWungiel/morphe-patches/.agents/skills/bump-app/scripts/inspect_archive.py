#!/usr/bin/env python3
"""Describes an APK, XAPK, APKM or APKS without the Android SDK, to compare it with the supported build.

Usage: inspect_archive.py <archive> [--entry <path in the APK>]... [--out <folder>]

Prints the package, version, SDK levels, ABIs, signing certificate and SHA-256 hashes of the DEX files and Hermes
bundles. --entry hashes more entries, such as lib/arm64-v8a/libapp.so. --out saves the --entry files to a folder.
The certificate is only read, not verified: a match does not prove that the archive is unmodified.
"""
import argparse
import hashlib
import io
import struct
import zipfile
from pathlib import Path

ATTRIBUTES = {0x0101021B: "versionCode", 0x0101021C: "versionName", 0x0101020C: "minSdk", 0x01010270: "targetSdk"}
HERMES_MAGIC = bytes.fromhex("c61fbc03c103191f")
SIGNATURE_SCHEMES = {0x7109871A: "v2", 0xF05368C0: "v3", 0x1B93AD61: "v3.1"}


def sha256(data):
    return hashlib.sha256(data).hexdigest()


def u32(data, offset):
    return struct.unpack_from("<I", data, offset)[0]


def string_pool(data, start):
    count, _, flags, strings = struct.unpack_from("<4I", data, start + 8)
    result = []
    for index in range(count):
        at = start + strings + u32(data, start + 28 + 4 * index)
        if flags & 0x100:  # UTF-8, with the length in characters and then in bytes
            at += 2 if data[at] & 0x80 else 1
            size = data[at]
            at += 1
            if size & 0x80:
                size = (size & 0x7F) << 8 | data[at]
                at += 1
            result.append(data[at:at + size].decode("utf-8", "replace"))
        else:
            size = struct.unpack_from("<H", data, at)[0]
            at += 2
            if size & 0x8000:
                size = (size & 0x7FFF) << 16 | struct.unpack_from("<H", data, at)[0]
                at += 2
            result.append(data[at:at + 2 * size].decode("utf-16-le", "replace"))
    return result


def manifest(data):
    """Reads the attributes of <manifest> and <uses-sdk> from a binary AndroidManifest.xml."""
    found, strings, resources = {}, [], []
    at = 8
    while at < len(data):
        kind, header, size = struct.unpack_from("<HHI", data, at)
        if kind == 0x0001:
            strings = string_pool(data, at)
        elif kind == 0x0180:
            resources = struct.unpack_from(f"<{(size - header) // 4}I", data, at + header)
        elif kind == 0x0102:
            body = at + header
            tag = strings[u32(data, body + 4)]
            first, step, count = struct.unpack_from("<3H", data, body + 8)
            if tag in ("manifest", "uses-sdk"):
                for index in range(count):
                    _, name, raw, _, _, kind_of_value, value = struct.unpack_from("<IIIHBBI", data, body + first + index * step)
                    key = ATTRIBUTES.get(resources[name] if name < len(resources) else 0) or strings[name]
                    found[key] = strings[value] if kind_of_value == 3 else strings[raw] if raw != 0xFFFFFFFF else value
        at += size
    return found


def chunk(data, at=0):
    size = u32(data, at)
    return data[at + 4:at + 4 + size], at + 4 + size


def certificates(apk):
    """Returns the SHA-256 of the first certificate of each signature scheme."""
    end = apk.rfind(b"PK\x05\x06")
    directory = u32(apk, end + 16)
    if apk[directory - 16:directory] != b"APK Sig Block 42":
        return {}
    size = struct.unpack_from("<Q", apk, directory - 24)[0]
    at, found = directory - size, {}
    while at < directory - 24:
        length, scheme = struct.unpack_from("<QI", apk, at)
        if scheme in SIGNATURE_SCHEMES:
            signers, _ = chunk(apk, at + 12)
            signed, _ = chunk(chunk(signers)[0])
            _, after_digests = chunk(signed)
            found[SIGNATURE_SCHEMES[scheme]] = sha256(chunk(chunk(signed, after_digests)[0])[0])
        at += 8 + length
    return found


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("archive", type=Path)
    parser.add_argument("--entry", action="append", default=[])
    parser.add_argument("--out", type=Path)
    options = parser.parse_args()

    print(f"{options.archive.name}\n  sha256 {sha256(options.archive.read_bytes())}")
    with zipfile.ZipFile(options.archive) as outer:
        names = outer.namelist()
        if "AndroidManifest.xml" in names:
            apks = {options.archive.name: options.archive.read_bytes()}
        else:
            apks = {name: outer.read(name) for name in names if name.endswith(".apk")}
    if not apks:
        raise SystemExit("No APK found in the archive.")

    abis, missing = {}, set(options.entry)
    for name, data in apks.items():
        with zipfile.ZipFile(io.BytesIO(data)) as apk:
            entries = apk.namelist()
            for entry in entries:
                if entry.startswith("lib/") and entry.endswith(".so"):
                    abis.setdefault(entry.split("/")[1], set()).add(name)
            info = manifest(apk.read("AndroidManifest.xml"))
            is_base = "split" not in info
            if is_base:
                print(f"\n{name}\n  sha256 {sha256(data)}")
                for key in ("package", "versionName", "versionCode", "minSdk", "targetSdk"):
                    print(f"  {key} {info.get(key)}")
                for scheme, digest in certificates(data).items():
                    print(f"  certificate {scheme} {digest}")
            for entry in entries:
                wanted = entry in options.entry
                bundle = is_base and entry.startswith("assets/") and entry.endswith(".bundle")
                if not (wanted or bundle or is_base and "/" not in entry and entry.endswith(".dex")):
                    continue
                content = apk.read(entry)
                hermes = f" Hermes v{u32(content, 8)}" if content.startswith(HERMES_MAGIC) else ""
                print(f"  {entry} {len(content)} bytes{hermes} {sha256(content)}" + ("" if is_base else f" ({name})"))
                if wanted:
                    missing.discard(entry)
                    if options.out:
                        options.out.mkdir(parents=True, exist_ok=True)
                        (options.out / entry.replace("/", "_")).write_bytes(content)
    print("\nABIs")
    for abi, sources in sorted(abis.items()):
        print(f"  {abi} ({', '.join(sorted(sources))})")
    if not abis:
        print("  none")
    if missing:
        raise SystemExit("Missing entries: " + ", ".join(sorted(missing)))


if __name__ == "__main__":
    main()

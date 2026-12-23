#!/usr/bin/env python3
"""Offline catalog experiment for a trusted, precompiled Opera OFA v2 list.

Input is a directory of extracted APK assets after removing bundled Site Fixes.
Output is a new overlay directory to merge before rebuilding and signing.
No raw EasyList text, subscriptions, remote fetching or in-app UI injection.
"""
import argparse
import gzip
import hashlib
import io
from pathlib import Path
import re
import struct


def string(data):
    return struct.pack(">H", len(data)) + data


def record(data):
    return struct.pack(">I", len(data)) + data


def parse(raw):
    f = io.BytesIO(raw)

    def take(n):
        b = f.read(n)
        if len(b) != n:
            raise ValueError("Truncated catalog")
        return b

    def number(size=2):
        return int.from_bytes(take(size), "big")

    def field():
        return take(number())

    if number(4) != 0 or field() != b"https://blocklists.operacdn.com/":
        raise ValueError("Unsupported header")
    tables = []
    for _ in range(4):
        entries = [(field(), field()) for _ in range(number())]
        if len(dict(entries)) != len(entries) or not all(re.fullmatch(b"[a-f0-9]{64}", v) for _, v in entries):
            raise ValueError("Invalid or duplicate entries")
        tables.append(entries)
    if number() != 1:
        raise ValueError("Unrecognized metadata")
    metadata = [take(number(4)) for _ in range(number(4))]
    if f.read(1):
        raise ValueError("Unexpected trailer")
    return tables, metadata


def encode(tables, metadata):
    b = bytearray(bytes(4) + string(b"https://blocklists.operacdn.com/"))
    for group in tables:
        b.extend(struct.pack(">H", len(group)))
        for key, digest in group:
            b.extend(string(key) + string(digest))
    b.extend(struct.pack(">HI", 1, len(metadata)))
    for row in metadata:
        b.extend(record(row))
    return bytes(b)


def add_list(tables, meta, payload, index, title=None):
    if not 0 < len(payload) <= 4_000_000:
        raise ValueError("Unexpected compressed size")
    with gzip.GzipFile(fileobj=io.BytesIO(payload)) as src:
        plain = src.read(16_000_001)
    if len(plain) > 16_000_000 or not plain.startswith(b"[default]\n") or b"OFA.VERSION = 2" not in plain.splitlines():
        raise ValueError("Expected a gzip-compressed Opera OFA v2 payload")
    sections = re.findall(rb"^BLACK[.](?:PLAIN|GLOB) = (.*)$", plain, re.M)
    if not any(section.strip(b" [](){}\t\r,") for section in sections):
        raise ValueError("No compiled network filter section")
    digest = hashlib.sha256(payload).hexdigest().encode("ascii")
    key = b"local_" + digest[:16]
    if any(key in dict(t) or digest in dict(t).values() for t in tables):
        raise ValueError("List already in catalog")
    for group in (tables[0], tables[3]):
        group.append((key, digest))
    meta.append(string(key) + struct.pack(">IIB", 38, 7, 0) + string(title.encode("ascii") if title else b"Local block list" if index == 1 else f"Local block list {index}".encode()) + bytes(10))
    return digest.decode()


def overlay_many(raw, payloads, titles=None):
    if titles is not None and len(titles) != len(payloads):
        raise ValueError("Title count mismatch")
    if not 1 <= len(payloads) <= 8:
        raise ValueError("Supply one to eight lists")
    tables, meta = parse(raw)
    if [len(t) for t in tables] != [43, 1, 1, 41] or len(meta) != 43 or b"opera_fixes" in raw:
        raise ValueError("Use the 105.1 catalog with Site Fixes removed")
    if encode(tables, meta) != raw:
        raise ValueError("Catalog round-trip failed")
    names = [add_list(tables, meta, payload, i, titles[i-1] if titles else None) for i, payload in enumerate(payloads, 1)]
    result = encode(tables, meta)
    if parse(result) != (tables, meta):
        raise ValueError("Updated catalog failed verification")
    return result, names


def overlay(raw, payload):
    result, names = overlay_many(raw, [payload])
    return result, names[0]


def prepare(manifest, paths, output):
    if not 1 <= len(paths) <= 8:
        raise ValueError("Supply one to eight lists")
    payloads = []
    for path in paths:
        with path.open("rb") as stream:
            payloads.append(stream.read(4_000_001))
    data, names = overlay_many(manifest.read_bytes(), payloads)
    write_overlay(output, data, names, payloads)
    return names


def write_overlay(output, data, names, payloads):
    output.mkdir()
    folder = output / "assets"
    (folder / "op").mkdir(parents=True)
    (folder / "abp_files/op").mkdir(parents=True)
    (folder / "op/abp.manifest").write_bytes(data)
    for name, payload in zip(names, payloads):
        (folder / "abp_files/op" / name).write_bytes(payload)


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("manifest", type=Path)
    p.add_argument("trusted_ofa_gz", type=Path)
    p.add_argument("new_directory", type=Path)
    p.add_argument("--extra-list", action="append", type=Path, default=[])
    args = p.parse_args()
    names = prepare(args.manifest, [args.trusted_ofa_gz, *args.extra_list], args.new_directory)
    for name in names:
        print("Prepared local list", name, "for on-device validation")


if __name__ == "__main__":
    main()

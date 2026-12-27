"""Reuse exact DEFLATE streams from a SHA-pinned private parent.

The original compressor remains the reference and is used on a cache miss,
ambiguity or output mismatch. All ZIP, payload, source and output gates remain.
"""
import argparse
import hashlib
import importlib.metadata
import importlib.util
from pathlib import Path
import time
import zipfile
import zlib
import io

spec = importlib.util.spec_from_file_location("reference_repack", Path(__file__).with_name("repack_zopfli.py"))
reference = importlib.util.module_from_spec(spec)
spec.loader.exec_module(reference)


def digest(data):
    return hashlib.sha256(data).hexdigest()


def verified_streams(parent):
    streams = {}

    def collect(source, nested=False):
        with zipfile.ZipFile(io.BytesIO(source)) as archive:
            reference.need(archive.testzip() is None, "parent ZIP CRC")
            for info in archive.infolist():
                plain = archive.read(info)
                if info.compress_type != zipfile.ZIP_DEFLATED or info.flag_bits != 0:
                    continue
                header = reference.LOCAL.unpack_from(source, info.header_offset)
                start = info.header_offset + reference.LOCAL.size + header[9] + header[10]
                raw = source[start:start + info.compress_size]
                check = zlib.decompressobj(-15)
                decoded = check.decompress(raw) + check.flush()
                reference.need(check.eof and not check.unused_data and not check.unconsumed_tail
                               and decoded == plain, "parent DEFLATE stream")
                key = digest(plain)
                if key not in streams:
                    streams[key] = raw
                elif streams[key] != raw:
                    streams[key] = None  # ambiguous encodings must be recomputed
                if not nested and info.filename == reference.CAST:
                    collect(plain, True)
    collect(parent)
    return streams


def repack(source, parent, expected):
    streams = verified_streams(parent)
    original = reference.deflate
    hits = 0

    def reuse(data):
        nonlocal hits
        cached = streams.get(digest(data))
        if cached is not None:
            hits += 1
            return cached
        return original(data)
    reference.deflate = reuse
    try:
        result, rows = reference.repackage(source)
    finally:
        reference.deflate = original
    if digest(result) != expected:
        print("Cached encodings did not reproduce the locked output; replaying reference compressor", flush=True)
        result, rows = reference.repackage(source)
        hits = 0
    reference.need(digest(result) == expected, "non-reproducible repack")
    return result, rows, hits


def main():
    p = argparse.ArgumentParser(description=__doc__)
    for name in ("source", "output", "parent"):
        p.add_argument(name, type=Path)
    for name in ("source", "output", "parent"):
        p.add_argument("--expected-" + name + "-sha", required=True)
    a = p.parse_args()
    reference.need(importlib.metadata.version("zopfli") == reference.VERSION, "unreviewed compressor version")
    reference.need(a.output.resolve() not in (a.source.resolve(), a.parent.resolve()), "would overwrite input")
    source, parent = a.source.read_bytes(), a.parent.read_bytes()
    reference.need(digest(source) == a.expected_source_sha and digest(parent) == a.expected_parent_sha,
                   "unreviewed compression inputs")
    started = time.monotonic()
    result, rows, hits = repack(source, parent, a.expected_output_sha)
    a.output.write_bytes(result)
    print(f"REPACK {len(source)} -> {len(result)} bytes {digest(result)} seconds "
          f"{time.monotonic() - started:.3f} changed encodings {len(rows)} verified reuse {hits}")


if __name__ == "__main__":
    main()

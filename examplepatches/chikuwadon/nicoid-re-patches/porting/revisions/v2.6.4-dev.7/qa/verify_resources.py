#!/usr/bin/env python3
"""Verify dev.7's format-only nicoid/resources.zip change from two real MPPs."""
import argparse
from hashlib import sha256
from io import BytesIO
from pathlib import Path
import sys
from zipfile import ZIP_DEFLATED, ZIP_STORED, ZipFile

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from package_resources import RESULT_SHA256, ROOT_DEFLATED, SOURCE_SHA256, repack

MEMBER = "nicoid/resources.zip"
IDENTITY = ("filename", "orig_filename", "file_size", "CRC", "date_time", "comment",
            "extra", "flag_bits", "volume", "create_system", "create_version",
            "extract_version", "internal_attr", "external_attr")


def require(ok, message):
    if not ok:
        raise ValueError(message)


def verify(base, candidate):
    with ZipFile(base) as a, ZipFile(candidate) as b:
        for archive in (a, b):
            require(archive.namelist().count(MEMBER) == 1, "missing/duplicate resources container")
            require(archive.getinfo(MEMBER).compress_type == ZIP_DEFLATED, "outer compression")
        before, after = a.read(MEMBER), b.read(MEMBER)
        change = b.getinfo(MEMBER).compress_size - a.getinfo(MEMBER).compress_size
    require(sha256(before).hexdigest() == SOURCE_SHA256 and sha256(after).hexdigest() == RESULT_SHA256,
            "unexpected resource container")
    require(repack(before) == after, "non-reproducible resource container")
    require(change < 0, "compressed resource member did not shrink")
    with ZipFile(BytesIO(before)) as a, ZipFile(BytesIO(after)) as b:
        names = a.namelist()
        require(b.namelist() == names and len(names) == len(set(names)) == 1773, "paths/order/count")
        require(a.comment == b.comment and ROOT_DEFLATED.issubset(names), "ZIP metadata")
        for old, new in zip(a.infolist(), b.infolist()):
            require(all(getattr(old, k) == getattr(new, k) for k in IDENTITY), f"metadata: {old.filename}")
            require(new.compress_type == (ZIP_DEFLATED if old.filename in ROOT_DEFLATED else ZIP_STORED),
                    f"method: {old.filename}")
            require(a.read(old) == b.read(new), f"resource content: {old.filename}")
    for bad in (b"", before[:-1], before + b"x", after):
        try:
            repack(bad)
        except ValueError:
            continue
        raise ValueError("accepted unreviewed source")
    print(f"Compiled resources: {len(names)} unchanged, 4 invalid parents rejected, "
          f"outer compressed size {change:+d} bytes")


if __name__ == "__main__":
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("base", type=Path)
    p.add_argument("candidate", type=Path)
    args = p.parse_args()
    verify(args.base, args.candidate)

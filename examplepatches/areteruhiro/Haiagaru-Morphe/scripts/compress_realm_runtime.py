#!/usr/bin/env python3
"""Compress Realm's stripped per-ABI libraries for the downloadable MPP bundle."""

from __future__ import annotations

import argparse
import lzma
from pathlib import Path
from zipfile import ZipFile


ABIS = {
    "arm64-v8a": None,
    "armeabi-v7a": lzma.FILTER_ARM,
    "x86": lzma.FILTER_X86,
    "x86_64": lzma.FILTER_X86,
}
LIBRARY = "librealm-jni.so"


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("archive", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()

    args.output.mkdir(parents=True, exist_ok=True)
    with ZipFile(args.archive) as archive:
        for abi, branch_filter in ABIS.items():
            entry = f"jni/{abi}/{LIBRARY}"
            try:
                library = archive.read(entry)
            except KeyError as error:
                raise SystemExit(f"Realm runtime is missing {entry}") from error
            filters = [] if branch_filter is None else [{"id": branch_filter}]
            filters.append({
                "id": lzma.FILTER_LZMA2,
                "dict_size": 8 << 20,
                "mode": lzma.MODE_NORMAL,
                "nice_len": 273,
                "mf": lzma.MF_BT4,
            })
            target = args.output / "jni" / abi / f"{LIBRARY}.xz"
            target.parent.mkdir(parents=True, exist_ok=True)
            target.write_bytes(lzma.compress(library, format=lzma.FORMAT_XZ, filters=filters))


if __name__ == "__main__":
    main()

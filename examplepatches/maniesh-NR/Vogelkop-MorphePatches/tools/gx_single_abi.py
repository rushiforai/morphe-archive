#!/usr/bin/env python3
"""Produce an unsigned, single-ABI GX APK before zipalign and signing."""
import argparse
import copy
import os
from pathlib import Path
import re
import zipfile

ABIS = ("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
LIBS = ("libandroidx.graphics.path.so", "libbarhopper_v3.so", "libdatastore_shared_counter.so")


def slim(source, dest, abi):
    if abi not in ABIS:
        raise ValueError("Unknown ABI")
    expected = {f"lib/{a}/{lib}" for a in ABIS for lib in LIBS}
    remove = {p for p in expected if not p.startswith(f"lib/{abi}/")}
    with zipfile.ZipFile(source) as src:
        names = src.namelist()
        if len(set(names)) != len(names) or {p for p in names if p.startswith("lib/") and not p.endswith("/")} != expected:
            raise ValueError("Expected the complete GX 3.3.19 native library layout")
        if "assets/preloadedTopSites/topSites.json" not in names:
            raise ValueError("GX start page missing")
        keep = [p for p in names if p != 'META-INF/MANIFEST.MF' and p not in remove and
                not re.fullmatch(r"META-INF/[^/]+\.(?:SF|RSA|DSA|EC)", p, re.I)]
        with open(dest, "xb") as output:
            try:
                with zipfile.ZipFile(output, "w") as dst:
                    for name in keep:
                        dst.writestr(copy.copy(src.getinfo(name)), src.read(name))
                output.flush()
                with zipfile.ZipFile(dest) as check:
                    if check.namelist() != keep or any(check.read(p) != src.read(p) for p in keep):
                        raise ValueError("Retained entry mismatch")
            except BaseException:
                Path(dest).unlink(missing_ok=True)
                raise
        print("Verified", len(keep), "retained entries,", len(remove), "libraries omitted,",
              os.path.getsize(source) - os.path.getsize(dest), "bytes saved before alignment")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("source")
    parser.add_argument("dest")
    parser.add_argument("--abi", choices=ABIS, required=True)
    slim(**vars(parser.parse_args()))

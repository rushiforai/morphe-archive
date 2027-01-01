#!/usr/bin/env python3
"""Verify that other-ABI native files in original split APKs are unchanged."""
import argparse
import zipfile

parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("patched_apk")
parser.add_argument("other_abi_splits", nargs="+")
args = parser.parse_args()
with zipfile.ZipFile(args.patched_apk) as patched:
    for original_path in args.other_abi_splits:
        with zipfile.ZipFile(original_path) as original:
            libraries = [n for n in original.namelist()
                         if n.startswith("lib/") and not n.startswith("lib/arm64-v8a/") and not n.endswith("/")]
            assert libraries, f"No other-ABI libraries in {original_path}"
            for name in libraries:
                assert original.read(name) == patched.read(name), f"Changed: {name}"
                print(f"Unchanged: {name}")
            print(f"Verified {len(libraries)} other-ABI library files.")

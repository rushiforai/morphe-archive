"""Identify a Threads download by the stock APKM checksums in this checkout."""

import argparse
import hashlib
from pathlib import Path
import re
import sys


README = Path(__file__).resolve().parents[1] / "README.md"
CHECKSUM = re.compile(r"^([a-f0-9]{64})[ \t]+(threads-[\d.-]+\.apkm)$", re.MULTILINE)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apkm", type=Path, help="path to the downloaded file (any filename)")
    args = parser.parse_args()

    try:
        variants = dict(CHECKSUM.findall(README.read_text(encoding="utf-8")))
        if not variants:
            parser.exit(2, f"No stock APKM checksums found in {README}.\n")
        digest = hashlib.sha256()
        with args.apkm.open("rb") as bundle:
            for chunk in iter(lambda: bundle.read(1024 * 1024), b""):
                digest.update(chunk)
    except OSError as error:
        parser.exit(2, f"{error}\n")

    checksum = digest.hexdigest()
    if checksum not in variants:
        print(f"No stock APKM listed in this checkout matches SHA-256 {checksum}.", file=sys.stderr)
        return 1
    print(variants[checksum])
    return 0


if __name__ == "__main__":
    sys.exit(main())

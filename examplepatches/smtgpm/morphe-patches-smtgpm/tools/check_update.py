#!/usr/bin/env python3
"""Check whether the Belote.com patches still find everything in a new game version.

Usage:
  python3 tools/check_update.py belote-NEW.apkm
  python3 tools/check_update.py base.apk split_config.arm64_v8a.apk

Prints one line per target that is not found, with hints (closest names, the float values a
method loads, ...), then "ALL OK" or the number of failures. Paste the output, docs/UPDATING.md
and patches/src/main/resources/belote/targets.txt to an assistant to get the fix.

Copyright 2026 smtgpm. https://github.com/smtgpm/morphe-patches-smtgpm
"""
import pathlib
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
from belote_targets import main  # noqa: E402

if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))

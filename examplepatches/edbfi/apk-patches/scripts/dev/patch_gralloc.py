# SPDX-License-Identifier: AGPL-3.0-or-later
"""Fix video in Redroid's x86-64 gralloc.gbm.so, so that AMD GPUs can import YV12 frames.

Unfixed, SurfaceFlinger aborts when a video plays with redroid_gpu_mode=host. These are the three edits from
https://github.com/remote-android/redroid-doc/issues/942, whose source is
https://github.com/remote-android/gbm_gralloc/pull/2. Drop this once the pinned image includes that change.
"""

import hashlib
import sys
from pathlib import Path

ORIGINAL = "f06f7b2e6d84d3a8f81a91b32d1227c0f3cf6d2cd997ddfbdf399e796b731621"
FIXED = "10015fc8d45b21d1eb3942f7f6ac79391c5f9e80180dd38c2e6cb5c6ca6699ea"

# Offset, original bytes, new bytes.
EDITS = (
    # Allocate a luma pitch that is a multiple of 512, so each chroma pitch is a multiple of the 256 AMD needs.
    (
        0x5673,
        "4989f64489e0c1e81f4401e0d1f84489ead1ea4101d54189c4eb03",
        "4989f64181c4ff01000041c1ec0941c1e4084489ead1ea4101d590",
    ),
    # Import a buffer with its real stride, not the image's width.
    (0x54F0, "d1e9894c241089f9d1e901f9894c2414", "8b4828d1e9894c2410d1ef017c241490"),
    # Report the real stride as the luma pitch.
    (0x5B33, "18", "28"),
)


def check(data: bytes, expected: str, what: str) -> None:
    found = hashlib.sha256(data).hexdigest()
    if found != expected:
        sys.exit(
            f"Unexpected {what} gralloc.gbm.so: {found}. Did the pinned Redroid image change?"
        )


def main() -> None:
    source, target = map(Path, sys.argv[1:3])
    data = bytearray(source.read_bytes())
    check(data, ORIGINAL, "original")
    for offset, before, after in EDITS:
        old, new = bytes.fromhex(before), bytes.fromhex(after)
        if len(old) != len(new) or data[offset : offset + len(old)] != old:
            sys.exit(f"Unexpected bytes at {offset:#x}")
        data[offset : offset + len(old)] = new
    check(data, FIXED, "fixed")
    target.write_bytes(data)


if __name__ == "__main__":
    main()

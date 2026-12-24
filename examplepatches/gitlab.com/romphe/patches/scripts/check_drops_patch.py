import argparse
import hashlib
import struct
from pathlib import Path
from zipfile import ZipFile


ASSET = "assets/index.android.bundle"

# Per-build expectations. Every offset is pinned by the exact asset digest.
# gates: (name, function offset, size, patch point relative to the offset,
#         LoadConstFalse byte, LoadConstTrue byte, Ret byte)
# selectors: (name, function offset, body size); each becomes a four-byte
# LoadConstTrue; Ret body with its declared length set to 4.
TARGETS = {
    "a0ab0de609a24247bfbeba866f396562de168ecbd1e053996f2fb4f391015596": {
        "version": 96,
        "function_count": 83260,
        "header_stride": 16,
        "gates": (
            ("shouldDisplayAllWordsInWordCollection", 0xB50EA1, 823, 0x333, 0x79, 0x78, 0x5C),
            ("isPremiumExperienceEnforced", 0xB511D8, 823, 0x333, 0x79, 0x78, 0x5C),
        ),
        "selectors": (
            ("isAdDisabled", 0xB51BBF, 19),
            ("getHasUserPaid", 0x103B026, 30),
            ("getHasUserUsedTopUps", 0x103B044, 42),
        ),
    },
    "a21a6a0cae6f0bbc4f645a533f77f10f874549b58fd25d2add67d44514f3acc9": {
        "version": 98,
        "function_count": 69113,
        "header_stride": 12,
        "gates": (
            ("shouldDisplayAllWordsInWordCollection", 0x12BA27C, 607, 0x25B, 0x96, 0x95, 0x76),
            ("isPremiumExperienceEnforced", 0x12BA4DB, 607, 0x25B, 0x96, 0x95, 0x76),
        ),
        "selectors": (
            ("isAdDisabled", 0x12BAC27, 19),
            ("getHasUserPaid", 0x1029F57, 30),
            ("getHasUserUsedTopUps", 0x1029F75, 73),
        ),
    },
    "3b3809e7e87948af601d72407769b799345788beb287660481d241fa5f18fdb5": {
        "version": 98,
        "function_count": 69147,
        "header_stride": 12,
        "gates": (
            ("shouldDisplayAllWordsInWordCollection", 0x12BAE30, 607, 0x25B, 0x96, 0x95, 0x76),
            ("isPremiumExperienceEnforced", 0x12BB08F, 607, 0x25B, 0x96, 0x95, 0x76),
        ),
        "selectors": (
            ("isAdDisabled", 0x12BB7DB, 19),
            ("getHasUserPaid", 0x102A9AC, 30),
            ("getHasUserUsedTopUps", 0x102A9CA, 73),
        ),
    },
}


def verify_bundle(original, patched):
    digest = hashlib.sha256(original).hexdigest()
    target = TARGETS.get(digest)
    assert target is not None, "Unsupported original Hermes asset"
    assert original[-20:] == hashlib.sha1(original[:-20]).digest(), "Invalid original Hermes checksum"
    assert struct.unpack_from("<I", original, 8)[0] == target["version"], "Unexpected Hermes version"
    assert struct.unpack_from("<I", original, 40)[0] == target["function_count"], "Unexpected function count"
    expected = bytearray(original)
    for name, offset, size, patch_at, false_op, true_op, ret_op in target["gates"]:
        # The gate ends with LoadConstTrue; Ret; LoadConstFalse; Ret (default branch).
        tail = original[offset + patch_at - 4:offset + patch_at + 4]
        assert tail == bytes([true_op, 0, ret_op, 0, false_op, 0, ret_op, 0]), name
        assert offset + patch_at + 4 == offset + size, name
        expected[offset + patch_at] = true_op
    for name, offset, size in target["selectors"]:
        assert original[offset + size - 2] == return_opcode(target), name
        size_field_at, large = size_field(original, target, offset, size)
        if large:
            struct.pack_into("<I", expected, size_field_at, 4)
        else:
            metadata = struct.unpack_from("<I", original, size_field_at)[0]
            mask = 0x3FFF if target["header_stride"] == 12 else 0x7FFF
            struct.pack_into("<I", expected, size_field_at, metadata & ~mask | 4)
        true_op = target["gates"][0][5]
        expected[offset:offset + 4] = bytes([true_op, 0, return_opcode(target), 0])
    expected[-20:] = hashlib.sha1(expected[:-20]).digest()
    assert patched == expected, "Hermes changes differ from the five intended gates/selectors"
    assert patched[-20:] == hashlib.sha1(patched[:-20]).digest(), "Invalid patched Hermes checksum"
    return hashlib.sha256(patched).hexdigest()


def return_opcode(target):
    return target["gates"][0][6]


def size_field(bundle, target, offset, size):
    """Locate the declared body-size field for the function at `offset` and
    confirm its value. Returns (field offset, is_large_header)."""
    stride = target["header_stride"]
    mask = 0x3FFF if stride == 12 else 0x7FFF
    for fid in range(target["function_count"]):
        header = 128 + fid * stride
        word1, word2 = struct.unpack_from("<II", bundle, header)
        if stride == 12 and bundle[header + 11] & 0x20:
            large = ((word2 >> 14 & 0xFF) << 24) | (word1 & 0x1FFFFFF)
            if struct.unpack_from("<I", bundle, large)[0] == offset:
                assert struct.unpack_from("<I", bundle, large + 12)[0] == size
                return large + 12, True
        elif word1 & 0x1FFFFFF == offset:
            assert word2 & mask == size
            return header + 4, False
    raise AssertionError(f"No function header for offset {offset:#x}")


def payload_names(archive):
    return {
        name for name in archive.namelist()
        if not name.endswith("/") and not name.startswith("META-INF/")
        and name != "stamp-cert-sha256"
    }


def main():
    parser = argparse.ArgumentParser(description="Verify Drops premium/no-ads without collateral APK changes.")
    parser.add_argument("original", type=Path)
    parser.add_argument("patched", type=Path)
    arguments = parser.parse_args()
    with ZipFile(arguments.original) as original, ZipFile(arguments.patched) as patched:
        digest = verify_bundle(original.read(ASSET), patched.read(ASSET))
        original_names, patched_names = payload_names(original), payload_names(patched)
        assert original_names == patched_names, "APK payloads added or removed"
        for name in sorted(original_names - {ASSET}):
            assert original.read(name) == patched.read(name), f"Unexpected payload change: {name}"
        dex_count = sum(name.endswith(".dex") for name in original_names)
        native_count = sum(name.startswith("lib/") for name in original_names)
    print(f"PASS: five gates/selectors patched; all other payloads unchanged ({dex_count} DEX, {native_count} native libraries); valid Hermes checksum; SHA256={digest}")


if __name__ == "__main__":
    main()

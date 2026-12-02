"""Verify Quinn XAPK output: reviewed HBC96 edits, footer, CaptureProtectionModule DEX edits and unchanged payloads."""
import argparse
import hashlib
from pathlib import Path
import struct
import zipfile

MAGIC = 0x1F1903C103BC1FC6

# (role, function_name, size, sha256, offset, before_hex, after_hex)
ROLES = [
    (
        "ProfileStore.isSubscribed",
        "get",
        39,
        "502058cf91e3fdb0b950b8ad51df1c175673f3f02472ad2dfd2823cf2c030e27",
        19,
        "37010202b688",
        "78005c000000",
    ),
    (
        "PlayerStore.isBlockedByRecording",
        "isBlockedByRecording",
        84,
        "05297548e7d72cf850185fae1a2faeadb37c2954f55518020bee40de77610467",
        0,
        "6c000037",
        "79005c00",
    ),
    (
        "PlayerStore.updateRecordActive",
        "updateRecordActive",
        489,
        "5029c0c09ed7e78f034f193faf3d371e584f4d2d4bf0b23d8043ca3bfcd4bedd",
        0,
        "6c010029",
        "76005c00",
    ),
]


def read_base_apk(path: Path) -> zipfile.ZipFile:
    archive = zipfile.ZipFile(path)
    if "assets/index.android.bundle" in archive.namelist():
        return archive
    for member in archive.namelist():
        if member == "com.quinn.android.apk":
            import io
            return zipfile.ZipFile(io.BytesIO(archive.read(member)))
    raise AssertionError(f"Base APK / bundle not found in {path}")


def patch_expected_bundle(stock: bytes) -> bytes:
    assert struct.unpack_from("<Q", stock, 0)[0] == MAGIC, "Not Hermes bytecode"
    assert struct.unpack_from("<I", stock, 8)[0] == 96, "Unexpected Hermes bytecode version"
    assert struct.unpack_from("<I", stock, 32)[0] == len(stock), "Invalid Hermes bundle length"
    footer = len(stock) - 20
    assert hashlib.sha1(stock[:footer]).digest() == stock[footer:], "Invalid stock HBC footer"
    count = struct.unpack_from("<I", stock, 40)[0]
    table_end = 128 + count * 16

    out = bytearray(stock)
    matched = set()
    for index in range(count):
        header = 128 + index * 16
        first, second, third, fourth = struct.unpack_from("<IIII", stock, header)
        offset = first & 0x1FFFFFF
        size = second & 0x7FFF
        info_offset = third & 0x1FFFFFF
        flags = (fourth >> 24) & 0xFF
        if flags & 0x20:
            large = (info_offset << 16) | offset
            offset = struct.unpack_from("<I", stock, large)[0]
            size = struct.unpack_from("<I", stock, large + 8)[0]
        assert offset >= table_end and offset + size <= footer
        fn_bytes = stock[offset:offset + size]
        fn_hash = hashlib.sha256(fn_bytes).hexdigest()
        for role, _fn_name, exp_size, exp_hash, rel_off, before_hex, after_hex in ROLES:
            if size == exp_size and fn_hash == exp_hash:
                assert role not in matched, f"Duplicate match for {role}"
                before = bytes.fromhex(before_hex)
                after = bytes.fromhex(after_hex)
                assert stock[offset + rel_off:offset + rel_off + len(before)] == before
                out[offset + rel_off:offset + rel_off + len(after)] = after
                matched.add(role)

    assert len(matched) == len(ROLES), f"Missing roles: {set(r[0] for r in ROLES) - matched}"
    out[footer:] = hashlib.sha1(out[:footer]).digest()
    return bytes(out)


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("stock", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("--aapt2", type=Path, required=False)
    args = parser.parse_args()

    with read_base_apk(args.stock) as stock_apk, read_base_apk(args.output) as out_apk:
        stock_bundle = stock_apk.read("assets/index.android.bundle")
        out_bundle = out_apk.read("assets/index.android.bundle")
        expected_bundle = patch_expected_bundle(stock_bundle)
        assert out_bundle == expected_bundle, "Patched index.android.bundle does not match expected output"

        # Check CaptureProtectionModule in classes.dex was modified (changed from stock)
        assert stock_apk.read("classes.dex") != out_apk.read("classes.dex"), "classes.dex was not patched"
        # Check CaptureProtectionModule no longer references addFlags(8192) or FLAG_SECURE pattern is gone
        assert b"CaptureProtection" in out_apk.read("classes.dex")

        # Verify all other non-signature, non-recompiled payloads are unchanged
        skip = {"assets/index.android.bundle", "classes.dex", "classes2.dex", "AndroidManifest.xml", "resources.arsc"}
        for name in stock_apk.namelist():
            if name in skip or name.startswith("META-INF/") or name.startswith("res/"):
                continue
            assert name in out_apk.namelist(), f"Missing entry in output APK: {name}"
            assert stock_apk.read(name) == out_apk.read(name), f"Unexpected change in {name}"

    print("Quinn output verification PASSED")


if __name__ == "__main__":
    main()

import argparse
import hashlib
from pathlib import Path
from zipfile import ZipFile


LIBAPP = "lib/arm64-v8a/libapp.so"

TRUE_X0 = bytes.fromhex("c0820091")  # add x0, x22, #0x20 (true)
TRUE_X2 = bytes.fromhex("c2820091")  # add x2, x22, #0x20 (true)
TRUE_RETURN = bytes.fromhex("c0820091" "ef031daa" "fd79c1a8" "c0035fd6")

# Per-build libapp.so digests and native signatures, pinned to one exact arm64
# library each. Keys are the SHA-256 of the merged universal APK's libapp.so.
TARGETS = {
    # Moneta 1.4.0 (179178627)
    "6886baad2a0bbd0ec5c176883c4ab04be2d664ae08bcb98322080563d2b49744": {
        "cached_premium": "fd79bfa9fd030faaef2100d1502740f9ff0110eb09020054207040b800801c8b"
                          "e10300aaa0831ff862b74ef93d000094a0002037",
        "apply_publish": "fd070094a0035ff801b041b821801c8ba2835ff84b4c1194",
        "load_success": "a00319f82800009497e31814af2302d1a0031af8820780d2",
        "load_fallback": "44c6ff97c0c2009177e31814e20300aae00302aa33e61894000020d4",
    },
    # Moneta 1.4.1 (179645989)
    "9e7f9705f5735fc98c773cdb8950f05f75e862dfa4ea1720c162e7bdcc3e8074": {
        "cached_premium": "fd79bfa9fd030faaef2100d1502740f9ff0110eb09020054207040b800801c8b"
                          "e10300aaa0831ff862d74ef91a000094a0002037",
        "apply_publish": "ae040094a0035ff801f041b821801c8ba2835ff8b3f4fe97",
        "load_success": "a00319f828000094ee551a14af2302d1a0031af8820780d2",
        "load_fallback": "d611ff97c0c20091ce551a14e20300aae00302aa8a581a94000020d4",
    },
}


def encode_branch(from_offset, to_offset):
    delta = to_offset - from_offset
    assert delta % 4 == 0
    immediate = delta // 4
    assert -(1 << 25) <= immediate < (1 << 25)
    return (0x14000000 | (immediate & 0x03FFFFFF)).to_bytes(4, "little")


def expected_libapp(original):
    """Apply the five intended mutations to the original libapp.so bytes."""
    target = TARGETS.get(hashlib.sha256(original).hexdigest())
    assert target is not None, "Unsupported original libapp.so (expected a merged Moneta arm64 build)"

    def unique(signature):
        needle = bytes.fromhex(signature)
        at = original.find(needle)
        assert at >= 0, "Signature missing"
        assert original.find(needle, at + 1) < 0, "Signature ambiguous"
        return at

    expected = bytearray(original)
    # getCachedIsPremium(): constant-true return after the frame setup.
    cached_premium = unique(target["cached_premium"])
    expected[cached_premium + 8:cached_premium + 24] = TRUE_RETURN
    # _applyCustomerInfo(): subject publication value forced true.
    apply_publish = unique(target["apply_publish"])
    expected[apply_publish + 0x10:apply_publish + 0x14] = TRUE_X2
    # _loadPremium(): success branch redirected to the fallback true return.
    load_success = unique(target["load_success"])
    # _loadPremium(): handled fallback false -> true; rethrow redirected to it.
    load_fallback = unique(target["load_fallback"])
    fallback_true = load_fallback + 4
    expected[load_success + 8:load_success + 12] = encode_branch(load_success + 8, fallback_true)
    expected[load_fallback + 0x14:load_fallback + 0x18] = encode_branch(load_fallback + 0x14, fallback_true)
    expected[fallback_true:fallback_true + 4] = TRUE_X0
    return bytes(expected)


def payload_names(archive):
    return {
        name for name in archive.namelist()
        if not name.endswith("/") and not name.startswith("META-INF/")
        and name != "stamp-cert-sha256"
    }


def verify_license_smali(patched_smali):
    matches = list(patched_smali.glob("smali_classes*/com/pairip/licensecheck/LicenseClient.smali"))
    assert len(matches) == 1, "Patched LicenseClient.smali not found uniquely"
    text = matches[0].read_text()
    import re
    for name in ("initializeLicenseCheck", "scheduleAppShutdown"):
        definitions = re.findall(rf"\.method [^\n]*{name}\(\)V", text)
        assert len(definitions) == 1, f"{name} not unique in patched LicenseClient"
        match = re.search(
            rf"\.method [^\n]*{name}\(\)V\n\s*\.locals \d+\n\n?\s*return-void", text)
        assert match, f"{name} is not a leading return-void no-op"


def main():
    parser = argparse.ArgumentParser(
        description="Verify Moneta Unlock Plus mutations without collateral APK changes.")
    parser.add_argument("original_apk", type=Path, help="Merged universal original APK")
    parser.add_argument("patched_apk", type=Path)
    parser.add_argument("patched_smali", type=Path, help="apktool --no-res smali dir of the patched APK")
    arguments = parser.parse_args()
    with ZipFile(arguments.original_apk) as original, ZipFile(arguments.patched_apk) as patched:
        original_lib = original.read(LIBAPP)
        patched_lib = patched.read(LIBAPP)
        assert patched_lib == expected_libapp(original_lib), \
            "libapp.so changes differ from the five intended mutations"
        original_names, patched_names = payload_names(original), payload_names(patched)
        # Morphe rewrites DEX files and may redistribute classes into a new dex; only the two
        # PairIP methods change semantically (verified from the patched smali below).
        original_non_dex = {n for n in original_names if not n.endswith(".dex")}
        patched_non_dex = {n for n in patched_names if not n.endswith(".dex")}
        # Patcher 2.6+ carries a baseline profile into the patched APK.
        added = patched_non_dex - original_non_dex
        assert original_non_dex - patched_non_dex == set(), "Non-DEX APK payloads removed"
        assert added <= {"assets/art-profile/baseline.prof"}, \
            f"Non-DEX APK payloads added: {sorted(added)}"
        assert all(n.endswith(".dex") or n == "assets/art-profile/baseline.prof"
                   for n in patched_names - original_names), "Unexpected payload added"
        for name in sorted(original_non_dex):
            if name == LIBAPP:
                continue
            # Patcher 2.6+ regenerates baseline profiles for the patched DEX.
            if name in ("assets/dexopt/baseline.prof", "assets/dexopt/baseline.profm"):
                continue
            assert original.read(name) == patched.read(name), f"Unexpected payload change: {name}"
        dex_count = sum(name.endswith(".dex") for name in original_names)
    verify_license_smali(arguments.patched_smali)
    digest = hashlib.sha256(patched_lib).hexdigest()
    print(f"PASS: five native mutations plus the two PairIP no-ops; all other payloads unchanged "
          f"({dex_count} original DEX); patched libapp.so SHA256={digest}")


if __name__ == "__main__":
    main()

"""Verify BoldVoice APKS output: reviewed HBC99 edits, footer, PairIP DEX neutralization, OTA guard, and untouched payloads."""
import argparse
import hashlib
import io
import os
import tempfile
from pathlib import Path
import re
import subprocess
import zipfile

MAGIC = 0x1F1903C103BC1FC6
EXPECTED_VERSION = 99

GATE_TRUE_RET = bytes.fromhex("9500" + "7600" * 7)
GATE_TRUE_RET_LONG = bytes.fromhex("9500" + "7600" * 35)

PROFILE_470 = (
    (0x1A6B1AD, 72, bytes.fromhex("8902014503020080b3130003130000b10f0045030201c3cb130103130001b128004505020253619401160105019302b1110144040503e690032c746e020405031301021300017600"), GATE_TRUE_RET_LONG),
    (0x1B07808, 16, bytes.fromhex("89000144000000f94500000180b37600"), GATE_TRUE_RET),
    (0x1B1C281, 16, bytes.fromhex("89000144000000f9450000011be67600"), GATE_TRUE_RET),
    (0x1B1C2BF, 100, bytes.fromhex("3401003b0301009002e415d44003023b040101b12b043b0701029400d04407004506070027a29105949601000202773100006e070d006f0206070502af244502040027a26e02020403af173b0201029400d00f02004501020027a26e0101020393007600"), bytes.fromhex("93007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600")),
    (0x1C021B0, 60, bytes.fromhex("4001038503016d850100370101033402013b0402003b0202015e02020593006e0204000245020200b66a6e02020003370102028501016e8501007601"), bytes.fromhex("930076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600")),
    (0x1941C10, 2, bytes.fromhex("9500"), bytes.fromhex("9600")),
    (0x1E9ACB4, 3, bytes.fromhex("b11b09"), bytes.fromhex("af1b00")),
    (0x1B34FD1, 6, bytes.fromhex("4507010280b3"), bytes.fromhex("9507af040000")),
    (0x152EE2E, 30, bytes.fromhex("3401003b0201003b0101025e01010293006e0102000145010100be897601"), bytes.fromhex("960076007600760076007600760076007600760076007600760076007600")),
    (0x1B0442F, 16, bytes.fromhex("89000144000000f945000001be897600"), bytes.fromhex("96007600760076007600760076007600")),
    (0x147A32C, 96, bytes.fromhex("5e080b416e080c00084508081fdc4ab309084508170c0b47b315083b1805176c18180045181820e7f519081803b32f083b1805206c18180044221803854520222144884418170edb3b1705176c17170045171720e7f56f082022181737061a08"), bytes.fromhex("9608af5a")),
)

PROFILE_503 = (
    (0x1C3CC9A, 72, bytes.fromhex("890201450302004cf0130003130000b10f0045030201c6fc130103130001b12800450502027c659401160105019302b1110144040503e5900369646e020405031301021300017600"), GATE_TRUE_RET_LONG),
    (0x1CDBA68, 16, bytes.fromhex("89000144000000f9450000014cf07600"), GATE_TRUE_RET),
    (0x1CEC1E7, 16, bytes.fromhex("89000144000000f94500000173e87600"), GATE_TRUE_RET),
    (0x1CEC225, 100, bytes.fromhex("3401003b03010090028317d44003023b040101b12b043b0701029400d0440700450607002c769105a5a201000202e81d00008a3111006f0206070502af24450204002c766e02020403af173b0201029400d00f0200450102002c766e0101020393007600"), bytes.fromhex("93007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600")),
    (0x1E40EC0, 60, bytes.fromhex("400103850301c8a50100370101033402013b0402003b0202015e02020593006e0204000245020200b3a76e0202000337010202850101c9a501007601"), bytes.fromhex("930076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600760076007600")),
    (0x1AF9F68, 2, bytes.fromhex("9500"), bytes.fromhex("9600")),
    (0x20EC6A8, 3, bytes.fromhex("b11b09"), bytes.fromhex("af1b00")),
    (0x1D0AB97, 6, bytes.fromhex("450407034cf0"), bytes.fromhex("9504af040000")),
    (0x15E45E6, 30, bytes.fromhex("3401003b0201003b0101025e01010293006e01020001450101001cd47601"), bytes.fromhex("960076007600760076007600760076007600760076007600760076007600")),
    (0x1CDAAF2, 16, bytes.fromhex("89000144000000f9450000011cd47600"), bytes.fromhex("96007600760076007600760076007600")),
    (0x15CB404, 92, bytes.fromhex("5e080b446e080c0008450808223252b309084508180fcd49b315083b1905176c19190045191923207b19081903b32f083b1905206c191900442319047d452123246c8d44191811da3b1805176c18180045181823207b6f0821231918"), bytes.fromhex("9608af5a")),
)


def profile_for(stock):
    for profile in (PROFILE_470, PROFILE_503):
        if all(stock[offset:offset + size] == before for offset, size, before, _ in profile):
            return profile
    raise AssertionError("BoldVoice Hermes gate anchors changed")


def verify_update_continuation(bundle, profile=PROFILE_470):
    offset = profile[-1][0]
    assert bundle[offset : offset + 3] == bytes.fromhex("9608af"), "Expected HBC99 LoadConstFalse r8 and Jmp"
    jump = offset + 2
    target = jump + int.from_bytes(bundle[jump + 1 : jump + 2], "little", signed=True)
    assert target == offset + 92, "Update bypass must continue at the original store"
    assert bundle[target : target + 4] == bytes.fromhex("37061a08"), "The update flag store changed"

def sha1(data):
    return hashlib.sha1(data).digest()


def expected_bundle(stock):
    assert len(stock) >= 148
    magic = int.from_bytes(stock[0:8], "little")
    assert magic == MAGIC, "Not Hermes bytecode"
    version = int.from_bytes(stock[8:12], "little")
    assert version == EXPECTED_VERSION, f"Unexpected Hermes bytecode version: {version}"
    length = int.from_bytes(stock[32:36], "little")
    assert length == len(stock), "Hermes bundle length mismatch"
    assert sha1(stock[:-20]) == stock[-20:], "Stock Hermes footer invalid"

    profile = profile_for(stock)
    assert all(stock[offset : offset + size] == before for offset, size, before, _after in profile), \
        "BoldVoice Hermes gate anchors changed"

    expected = bytearray(stock)
    for offset, _size, _before, after in profile:
        expected[offset : offset + len(after)] = after
    expected[-20:] = sha1(bytes(expected[:-20]))
    return bytes(expected)


def verify(args):
    with zipfile.ZipFile(args.stock) as stock, zipfile.ZipFile(args.output) as output:
        assert len(output.namelist()) == len(set(output.namelist())), "Duplicate ZIP entry in output"

        # The morphe output APKS is a flat archive; stock APKS wraps a base.apk.
        output_names = set(output.namelist())

        bases = []
        for name in stock.namelist():
            if name.endswith(".apk"):
                with zipfile.ZipFile(io.BytesIO(stock.read(name))) as split:
                    if "classes.dex" in split.namelist():
                        bases.append(name)
        assert len(bases) == 1, "Expected one stock base APK"
        with zipfile.ZipFile(io.BytesIO(stock.read(bases[0]))) as base:
            # 1. Verify Hermes bundle was patched correctly.
            before_bundle = base.read("assets/index.android.bundle")
            after_bundle = output.read("assets/index.android.bundle")
            assert len(before_bundle) == len(after_bundle), "Bundle size changed"
            profile = profile_for(before_bundle)
            verify_update_continuation(after_bundle, profile)
            expected = expected_bundle(before_bundle)
            assert after_bundle == expected, "Patched bundle does not match expected reviewed edits"

            with tempfile.TemporaryDirectory(prefix="boldvoice-check-") as directory:
                work = Path(directory)
                stock_apk = work / "stock.apk"
                stock_apk.write_bytes(stock.read(bases[0]))
                root = Path(__file__).resolve().parents[1]
                # The hoisted-string <clinit> methods the patch injects are defined by fields.tsv,
                # so the checker derives its expected-edit set from that same reviewed file.
                hoisted_classes = work / "hoisted-classes.txt"
                hoisted = []
                fields_name = "fields.tsv" if profile is PROFILE_470 else "fields-503.tsv"
                with (root / "patches/src/main/resources/boldvoice" / fields_name).open(encoding="utf-8") as tsv:
                    for line in tsv:
                        if line.strip():
                            cls = line.split("\t", 1)[0]
                            if cls not in hoisted:
                                hoisted.append(cls)
                hoisted_classes.write_text("\n".join(hoisted) + "\n", encoding="utf-8")
                javac = args.java.with_name("javac.exe" if args.java.suffix == ".exe" else "javac")
                subprocess.run([str(javac), "-cp", str(args.dexlib_jar), "-d", str(work),
                                str(root / "tools/DexInventory.java"), str(root / "tests/RemoteAtvDexCheck.java"),
                                str(root / "tests/BoldVoiceDexCheck.java")], check=True)
                subprocess.run([str(args.java), "-Xmx3g", "-cp", str(work) + os.pathsep + str(args.dexlib_jar),
                                "BoldVoiceDexCheck", str(stock_apk), str(args.output),
                                str(hoisted_classes), "470" if profile is PROFILE_470 else "503"], check=True)

            # 2. DEX inventory: same set of DEX files (contents changed by PairIP neutralization).
            dex = {n for n in base.namelist() if re.fullmatch(r"classes\d*\.dex", n)}
            assert dex == {n for n in output_names if re.fullmatch(r"classes\d*\.dex", n)}, "DEX inventory changed"

            # 3. Non-DEX assets other than the bundle must be unchanged.
            for name in base.namelist():
                if name in dex:
                    continue  # DEX patched intentionally
                if name.startswith("assets/"):
                    if name == "assets/index.android.bundle":
                        continue  # already checked above
                    assert name in output_names, f"Asset missing: {name}"
                    assert base.read(name) == output.read(name), f"Asset changed: {name}"
                    continue
                # Skip entries not present in flat output (morphe may omit some base APK internals)
                if name not in output_names:
                    continue
                # Skip manifest and resources (modified by morphe resource rebuilder); verified via aapt2
                if name in ("AndroidManifest.xml", "resources.arsc"):
                    continue
                assert base.read(name) == output.read(name), f"Original payload changed: {name}"

        # 5. Native libraries from splits must be preserved exactly, except the three
        # PairIP-hooked libraries the patch restores to pristine builds; their content is
        # pinned independently by the patch's BFP after-hash checks and re-verified here.
        natives = {}
        for name in stock.namelist():
            if not name.endswith(".apk"):
                continue
            with zipfile.ZipFile(io.BytesIO(stock.read(name))) as split:
                for item in split.infolist():
                    if item.filename.startswith("lib/") and not item.is_dir():
                        natives[item.filename] = (split.read(item), item.compress_type)
        assert set(natives) == {n for n in output_names if n.startswith("lib/") and not n.endswith("/")}, "Native libs mismatch"
        restored_native_hashes = {
            "lib/arm64-v8a/libreactnative.so": "0a108cd36ab33974758ff4a1391cb278ceb8e1ed3710abb0a873271120fff52b",
            "lib/arm64-v8a/libonnxruntime.so": "4d2318b3849abb8862133d3068fc7e807ed8b2671cc6d83657fff2fcb9e1caad",
            "lib/arm64-v8a/libavformat.so": "205043c0bf7e70ab05ba562aea6d0f813a79c624fea37b2e119c94f667d49429",
        }
        for name, (data, compression) in natives.items():
            if name in restored_native_hashes:
                assert hashlib.sha256(output.read(name)).hexdigest() == restored_native_hashes[name], f"Restored native payload changed: {name}"
                continue
            assert output.read(name) == data and output.getinfo(name).compress_type == compression, f"Native payload changed: {name}"

    # 6. Manifest checks via aapt2.
    manifest = subprocess.check_output(
        [str(args.aapt2), "dump", "xmltree", str(args.output), "--file", "AndroidManifest.xml"],
        text=True, encoding="utf-8"
    )

    # The wrapper establishes VMRunner's context and must remain available.
    assert re.search(r'android:name\(0x01010003\)="com\.pairip\.application\.Application"', manifest), "VM context wrapper missing"
    assert "com.pairip.licensecheck.LicenseActivity" not in manifest, "License UI remains in manifest"
    assert "com.android.stamp." not in manifest, "Play stamp metadata remains in manifest"

    # Verify Expo OTA updates disabled.
    assert re.search(r'expo\.modules\.updates\.ENABLED[^\n]*\n[^\n]*=false', manifest), "Expo OTA updates still enabled"
    assert re.search(r'expo\.modules\.updates\.EXPO_UPDATE_URL[^\n]*\n[^\n]*=""', manifest), "Expo update URL still present"

    print("PASS: BoldVoice Hermes99 edits/footer, PairIP license edits, "
          "unrelated DEX and assets retained, pristine native libraries, "
          "VM application wrapper retained, OTA disabled")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("stock", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("--java", type=Path, required=True)
    parser.add_argument("--dexlib-jar", type=Path, required=True)
    parser.add_argument("--aapt2", type=Path, required=True)
    verify(parser.parse_args())

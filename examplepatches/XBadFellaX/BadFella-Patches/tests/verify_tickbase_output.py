"""Verify Tickbase APKS output: Hermes99 edits, Expo OTA guard, PairIP bypass, and notification cert spoof."""
import argparse
import hashlib
from pathlib import Path
import re
import struct
import subprocess
import tempfile
import zipfile

MAGIC = 0x1F1903C103BC1FC6
CERT_SHA1 = "5D0A5D59EEDE9C40AB2C36037A3FFEEDCCC55321"
RETURN_PREMIUM_TIER = bytes.fromhex("9000d4b87600")
RETURN_FOUNDER_MARK = bytes.fromhex("900093b87600")
RETURN_TRUE = bytes.fromhex("95007600")
RETURN_PE_PREMIUM = bytes.fromhex("3403003b0303049004d4b85d0203047602")

EXPECTED_ROLES = [
    ("planTier", 75, "c3ede04c19f55c5112801ca9b1bb7b951076bd407fd2cf46a1c81cc29a57dc3f", RETURN_PREMIUM_TIER),
    ("entitledTier", 162, "a50b95900afb41eced848385545a4f2295f63173eafe87c39063974e9d141bdb", RETURN_PREMIUM_TIER),
    ("limitsFor", 281, "336c2af71490fab658aaf2a7da3b8867f24dc07f9fb88e6584114beb752f938a", RETURN_PE_PREMIUM),
    ("entitledLimits", 382, "50bb98e7c46abe543118dd97dd46919a5dbb95935a7dac6abe77bab3d7d548dc", RETURN_PE_PREMIUM),
    ("tierLimits", 193, "0266f214a051eaf6e797c0197d3f416e72e6e7d45cbeb6c479d86d02405b6e8a", RETURN_PE_PREMIUM),
    ("hasStorePremium", 88, "6e7a6e2f527370df08c696c6bc5e52f42613de8250d2cf51aa6da5f9367a0db2", RETURN_TRUE),
    ("storePremium", 97, "6414ecd6cdfce83413eb945904161cec607587168d656b9241b1e7ba752db0c0", RETURN_TRUE),
    ("accountMark", 104, "ad52291ccbb761f0ffb077902f89727b89b794e72c871d058dbd9f9b06e80d38", RETURN_FOUNDER_MARK),
    ("canUseAppIcon", 239, "eb0231acd54d8acacb4418ae8df2fb312b55dad46063b3041243294ae50db037", RETURN_TRUE),
    ("iconAllowed", 178, "f55574e4eaef1ff6cf276159efc6b9e1dfc97f0ff960a876b5cfcf3b8e13783d", RETURN_TRUE),
    ("computeAchievements", 3572, "62d547078f9c7f1e8343c9104d8a3fa745eeb4315442a3d0dca40b4a7fd7e6e8", None),
    ("computeXp", 1171, "fadfbd38691eb6b8be024c493b188fd00128005f398a87e3298c0a3e77f9aef8", None),
    ("planLine", 410, "51afdff4680a58ea15e3fab3d410e8e40ca191d25f7ebe1372e23b012a680bd2", None),
    ("AccountSection", 5332, "47969939622507fb273836f54ea706aadccbc65ad99f79e9fe76da1b0eed747f", None),
    ("PremiumRow", 552, "117750491620fd525e876488754acff37f71ce78cd2842fda362039334adcfe7", None),
    ("PremiumSection", 5055, "a60c655a60bf425d90e74a5e41ec2417357588a12346b28b3d0a4dfdfe1ce6e9", None),
]


GMS_STRINGS = (
    "com.google.android.gms",
    "com.google.android.c2dm.intent.RECEIVE",
    "com.google.android.c2dm.intent.REGISTER",
    "com.google.android.c2dm.intent.REGISTRATION",
    "com.google.android.c2dm.permission.SEND",
    "com.google.android.gms.ads.identifier.service.START",
    "com.google.android.gms.auth.blockstore.service.START",
    "com.google.android.gms.chimera",
    "com.google.android.gms.common.telemetry.service.START",
    "com.google.android.gms.signin.service.START",
    "com.google.iid.TOKEN_REQUEST",
)


def parse_hermes_functions(data: bytes):
    assert struct.unpack_from("<Q", data, 0)[0] == MAGIC, "Not Hermes bytecode"
    assert struct.unpack_from("<I", data, 8)[0] == 99, "Expected Hermes v99"
    assert struct.unpack_from("<I", data, 32)[0] == len(data), "Invalid Hermes length"
    footer = len(data) - 20
    assert hashlib.sha1(data[:footer]).digest() == data[footer:], "Invalid Hermes SHA-1 footer"
    count = struct.unpack_from("<I", data, 40)[0]
    table_end = 128 + count * 12
    funcs = []
    for i in range(count):
        h = 128 + i * 12
        first, second, _ = struct.unpack_from("<III", data, h)
        off = first & 0x1FFFFFF
        size = second & 0x3FFF
        name_id = (second >> 14) & 0xFF
        if data[h + 11] & 0x20:
            large = (name_id << 24) | off
            off = struct.unpack_from("<I", data, large)[0]
            size = struct.unpack_from("<I", data, large + 12)[0]
        funcs.append((off, size))
    return funcs


def read_stock_bundle(stock: Path) -> bytes:
    with zipfile.ZipFile(stock) as z:
        if "assets/index.android.bundle" in z.namelist():
            return z.read("assets/index.android.bundle")
        with z.open("base.apk") as base_stream, zipfile.ZipFile(base_stream) as zb:
            return zb.read("assets/index.android.bundle")


def verify(stock: Path, patched: Path, aapt2: Path, dexdump: Path, achievements: bool = False,
           microg: str | None = None):
    stock_bundle = read_stock_bundle(stock)
    stock_funcs = parse_hermes_functions(stock_bundle)

    with zipfile.ZipFile(patched) as zp:
        patched_bundle = zp.read("assets/index.android.bundle")
        patched_funcs = parse_hermes_functions(patched_bundle)
        assert len(stock_funcs) == len(patched_funcs), "Hermes function count changed"

        stock_by_hash = {
            (size, hashlib.sha256(stock_bundle[off:off + size]).hexdigest()): (off, size)
            for off, size in stock_funcs
        }
        for name, size, sha, expected_prefix in EXPECTED_ROLES:
            assert (size, sha) in stock_by_hash, f"Stock function missing: {name}"
            off, _ = stock_by_hash[(size, sha)]
            if expected_prefix is not None:
                actual = patched_bundle[off:off + len(expected_prefix)]
                assert actual == expected_prefix, f"Patched bytes mismatch for {name}: {actual.hex()}"
            elif name == "computeAchievements":
                assert patched_bundle[off + 0x2b7:off + 0x2bc] == bytes.fromhex("9318b10905"), "Null-user guard lost"
                assert patched_bundle[off + 0x2bc:off + 0x2c2] == bytes.fromhex("9518af040000"), "computeAchievements 0x2bc mismatch"
                stock_off = off
                for at in (0x363, 0xa66, 0xaba):
                    expected = bytes.fromhex("13050a") if achievements else stock_bundle[stock_off + at:stock_off + at + 3]
                    assert patched_bundle[off + at:off + at + 3] == expected, f"badge {at:#x} mismatch"
                for at in (0x3e4, 0x45c, 0x4db, 0x55e, 0x5d2, 0x65e, 0x6ea, 0x77a, 0x812, 0x88a, 0x8e8,
                           0x958, 0x9b1, 0xa0a, 0xb08, 0xb60, 0xbd4, 0xc4b, 0xcc3, 0xd37, 0xdac):
                    reg = stock_bundle[stock_off + at + 1]
                    expected = bytes((0x95, reg)) * 2 if achievements else stock_bundle[stock_off + at:stock_off + at + 4]
                    assert patched_bundle[off + at:off + at + 4] == expected, f"badge {at:#x} mismatch"
            elif name == "computeXp":
                expected = bytearray(stock_bundle[off:off + size])
                if achievements:
                    expected[0x3e7:0x406] = bytes.fromhex("8c0000ca9a3b1e0000061e0000051e0000041e0000031e0900021007029507")
                assert patched_bundle[off:off + size] == expected, "computeXp mismatch"
            elif name == "planLine":
                assert patched_bundle[off + 0x8c:off + 0x8e] == bytes.fromhex("af1e")
                assert patched_bundle[off + 0xaf:off + 0xb2] == bytes.fromhex("af0300")
            elif name == "AccountSection":
                assert patched_bundle[off + 0xe6c:off + 0xe70] == bytes.fromhex("af3f0000")
            elif name == "PremiumRow":
                assert patched_bundle[off + 0xc0:off + 0xc6] == bytes.fromhex("b0ad00000000")
            elif name == "PremiumSection":
                assert patched_bundle[off + 0x962:off + 0x966] == bytes.fromhex("af2e0000")
                assert patched_bundle[off + 0xab2:off + 0xabb] == bytes.fromhex("9418b0b00400000000")

        dex_entries = [n for n in zp.namelist() if re.fullmatch(r"classes\d*\.dex", n)]
        assert dex_entries, "No DEX files in patched APK"
        with tempfile.TemporaryDirectory() as tmp:
            tmp_dir = Path(tmp)
            dex_dumps = []
            for d in dex_entries:
                out_dex = tmp_dir / d
                out_dex.write_bytes(zp.read(d))
                dex_dumps.append(subprocess.check_output([str(dexdump), "-d", str(out_dex)], text=True, errors="replace"))
            combined_dex = "\n".join(dex_dumps)
            assert "Lapp/badfella/extension/tickbase/PushSignatureSpoof;.spoof:()V" in combined_dex
            assert CERT_SHA1 in combined_dex
            for method in ("initializeLicenseCheck", "checkLicense", "startErrorDialogActivity", "scheduleAppShutdown"):
                m = re.search(rf"com\.pairip\.licensecheck\.LicenseClient\.{method}:.*?\n(.*?)\n", combined_dex, re.S)
                assert m and "return-void" in m.group(0), f"LicenseClient.{method} not neutralized"
            # The shared extension names MicroG packages for other apps, so look only at strings Tickbase's own code loads.
            app_dex = "".join(line for c in re.split(r"(?m)^(?=Class #)", combined_dex)
                              if "'Lapp/badfella/extension/" not in c.split("Access flags", 1)[0]
                              for line in c.splitlines() if "const-string" in line)
            for string in GMS_STRINGS:
                routed = string.replace("com.google", microg or "app.morphe", 1)
                found = (f'"{string}"' in app_dex, f'"{routed}"' in app_dex)
                assert found == ((False, True) if microg else (True, False)), f"MicroG routing mismatch: {string} {found}"
            if microg:
                # The check must read the int parameter, which is the last register. Any other one fails verification at launch.
                check = re.search(r"// #0f0b5180\n.*?: if-ge v(\d+), v0,", combined_dex)
                assert check, "Play services availability check not replaced"
                registers = re.findall(r"registers +: (\d+)", combined_dex[:check.start()])[-1]
                assert int(check[1]) == int(registers) - 1, "Play services availability check reads the wrong register"

    man = subprocess.check_output([str(aapt2), "dump", "xmltree", str(patched), "--file", "AndroidManifest.xml"],
                                  text=True, errors="replace")
    assert re.search(r'expo\.modules\.updates\.ENABLED.*?\n.*?=false', man), "Expo OTA still enabled"
    assert re.search(r'expo\.modules\.updates\.EXPO_UPDATE_URL.*?\n.*?=""', man), "Expo OTA URL not cleared"
    assert ("com.google.android.c2dm" in man) == (microg is None), "Push permissions and receiver mismatch"
    if microg:
        for name, value in ((f"{microg}.android.gms.SPOOFED_PACKAGE_NAME", "app.tickbase.mobile"),
                            (f"{microg}.android.gms.SPOOFED_PACKAGE_SIGNATURE", CERT_SHA1.lower()),
                            (f"{microg}.MICROG_PACKAGE_NAME", f"{microg}.android.gms")):
            assert re.search(rf'="{re.escape(name)}".*?\n.*?="{re.escape(value)}"', man), f"Missing {name}"
        assert re.search(rf'E: package.*\n\s*A: [^=]+="{re.escape(microg)}\.android\.gms"', man), "MicroG not in queries"
    print("OK: Tickbase 1.6.3 patched APK verified (Hermes99, Expo OTA guard, PairIP bypass, Notifications).")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("stock", type=Path)
    parser.add_argument("patched", type=Path)
    parser.add_argument("--aapt2", type=Path, required=True)
    parser.add_argument("--dexdump", type=Path, required=True)
    parser.add_argument("--achievements", action="store_true", help="expect the opt-in achievements patch")
    parser.add_argument("--microg", metavar="VENDOR", help="expect the opt-in GmsCore patch for this vendor")
    args = parser.parse_args()
    verify(args.stock, args.patched, args.aapt2, args.dexdump, args.achievements, args.microg)


if __name__ == "__main__":
    main()

#!/usr/bin/env python3
"""Static-verify SamsungSecureDnsPatch against stock 31.0.2.63 libterrace.so.

All guard and replacement byte arrays are PARSED DIRECTLY FROM THE KOTLIN SOURCE
(SamsungSecureDnsPatch.kt), never retyped, so this verifier cannot drift from the patch.

Usage:
  python3 tools/verify_secure_dns_patch.py <stock-31.0.2.63-libterrace.so> <wrong-build-libterrace.so>

Read-only: never modifies input files.
"""
import re
import sys


def parse_const(src: str, name: str) -> bytes:
    m = re.search(r"private val " + re.escape(name) + r" = intArrayOf\((.*?)\)", src, re.S)
    if not m:
        raise SystemExit("const not found in Kotlin source: " + name)
    vals = []
    for line in m.group(1).splitlines():
        code = line.split("//")[0]
        vals.extend(int(h, 16) for h in re.findall(r"0x[0-9a-fA-F]{2}\b", code))
    return bytes(vals)


def main():
    if len(sys.argv) != 3:
        raise SystemExit("usage: verify_secure_dns_patch.py <stock-31.0.2.63-lib.so> <wrong-build-lib.so>")
    kt = open(
        "patches/src/main/kotlin/app/mcpengu/patches/sbrowser/SamsungSecureDnsPatch.kt",
        encoding="utf-8",
    ).read()
    nop = parse_const(kt, "ARM64_NOP")
    feat_g = parse_const(kt, "FEAT_GUARD")
    clr_g = parse_const(kt, "CLEAR_PREF_GUARD")
    set_g = parse_const(kt, "SET_STRING_GUARD")
    moi_g = parse_const(kt, "MOI_GUARD")
    moi_p = parse_const(kt, "MOI_PATCHED")

    stock = open(sys.argv[1], "rb").read()
    other = open(sys.argv[2], "rb").read()

    ok = True

    def check(cond, msg):
        nonlocal ok
        print(("PASS  " if cond else "FAIL  ") + msg)
        ok = ok and cond

    check(len(moi_g) == len(moi_p) == 196, f"MOI guard/patched size == 196 ({len(moi_g)}/{len(moi_p)})")

    fi = stock.find(feat_g)
    ci = stock.find(clr_g)
    si = stock.find(set_g)
    mi = stock.find(moi_g)

    check(fi >= 0 and stock.find(feat_g, fi + 1) < 0, f"FEAT_GUARD unique at {hex(fi)}")
    check(ci >= 0 and stock.find(clr_g, ci + 1) < 0, f"CLEAR_PREF_GUARD unique at {hex(ci)}")
    check(si >= 0 and stock.find(set_g, si + 1) < 0, f"SET_STRING_GUARD unique at {hex(si)}")
    check(mi >= 0 and stock.find(moi_g, mi + 1) < 0, f"MOI_GUARD unique at {hex(mi)}")
    check(stock.find(moi_p) < 0, "MOI_PATCHED absent before patch")

    check(other.find(feat_g) < 0, "FEAT_GUARD absent on wrong build")
    check(other.find(clr_g) < 0, "CLEAR_PREF_GUARD absent on wrong build")
    check(other.find(set_g) < 0, "SET_STRING_GUARD absent on wrong build")
    check(other.find(moi_g) < 0, "MOI_GUARD absent on wrong build")

    if min(fi, ci, si, mi) >= 0:
        # A matching guard alone cannot catch a bridge copied from a different build.
        feature = int.from_bytes(stock[fi + 16:fi + 24], "little")
        check(stock.startswith(b"DnsOverHttps\0", feature), "feature points to DnsOverHttps")
        check(moi_p[:20] == moi_g[:20], "bridge starts with the stock g_browser_process load")

        def bl_target(data, at):
            word = int.from_bytes(data[at:at + 4], "little")
            if word >> 26 != 0b100101:
                return None
            # ARM64 BL encodes a signed 26-bit displacement in words.
            delta = (word & 0x1ffffff) - (word & 0x2000000)
            return at + delta * 4

        def bl_target_at(data, insn_addr, off):
            word = int.from_bytes(data[off:off + 4], "little")
            if word >> 26 != 0b100101:
                return None
            delta = (word & 0x1ffffff) - (word & 0x2000000)
            return insn_addr + delta * 4

        # The patched stub at mi starts where MOI_GUARD matched. In the stub,
        # instruction 18 (offset 72) converts the jstring and instruction 34
        # (offset 136) calls PrefService::SetString.
        stock_converter = bl_target_at(stock, mi + 124, mi + 124)
        check(stock_converter is not None and bl_target_at(moi_p, mi + 72, 72) == stock_converter,
              "bridge converts the jstring with the stock ConvertJavaStringToUTF8")

        check(stock[fi + 24] == 0, "features::kDnsOverHttps default_state == 0 before patch")
        patched = bytearray(stock)
        patched[fi + 24] = 1
        patched[ci + 16 : ci + 20] = nop
        patched[si + 16 : si + 20] = nop
        patched[mi : mi + len(moi_p)] = moi_p
        setter = bl_target(stock, si + 16)
        check(setter is not None and bl_target_at(moi_p, mi + 136, 136) == setter,
              "live bridge calls the same SetString as the stock resolver")

        def adrp_page(data, off, insn_addr):
            w = int.from_bytes(data[off:off + 4], "little")
            if (w & 0x9F000000) != 0x90000000:
                return None
            imm = (((w >> 5) & 0x7FFFF) << 2) | ((w >> 29) & 3)
            if imm & 0x100000:
                imm -= 0x200000
            return (insn_addr & ~0xFFF) + (imm << 12)

        def add_imm(data, off):
            w = int.from_bytes(data[off:off + 4], "little")
            if (w & 0xFF800000) != 0x91000000:
                return None
            return (w >> 10) & 0xFFF

        # Instructions 26-28 of the stub (offsets 104/108/112) materialize the two pref
        # path pointers: adrp x1, page; add x8, x1, #mode; add x9, x1, #templates.
        stub_page = adrp_page(moi_p, 104, mi + 104)
        mode_imm = add_imm(moi_p, 108)
        tpl_imm = add_imm(moi_p, 112)
        check(
            stub_page is not None
            and mode_imm is not None
            and tpl_imm is not None
            and stub_page + mode_imm == stock.find(b"dns_over_https.mode\x00")
            and stub_page + tpl_imm == stock.find(b"dns_over_https.templates\x00"),
            "bridge pref path pointers match dns_over_https.mode / dns_over_https.templates",
        )

        check(len(patched) == len(stock), "size unchanged after patch")
        check(patched.find(moi_p) == mi and patched.find(moi_p, mi + 1) < 0,
              "idempotency marker MOI_PATCHED unique after patch")
        check(patched[fi + 24] == 1, "features::kDnsOverHttps default_state == 1 after patch")
        check(bytes(patched[ci + 16 : ci + 20]) == nop, "ClearPref BL replaced with NOP")
        check(bytes(patched[si + 16 : si + 20]) == nop, "SetString BL replaced with NOP")

        spans = sorted([
            (fi + 24, fi + 25),
            (ci + 16, ci + 20),
            (si + 16, si + 20),
            (mi, mi + len(moi_p)),
        ])
        prev = 0
        outside_ok = True
        for s, e in spans:
            if stock[prev:s] != patched[prev:s]:
                outside_ok = False
                break
            prev = e
        if stock[prev:] != patched[prev:]:
            outside_ok = False
        diff_count = sum(1 for s, e in spans for k in range(s, e) if stock[k] != patched[k])
        check(outside_ok, f"all {diff_count} modified bytes confined to the 4 patch sites")

    print("RESULT: " + ("PASS" if ok else "FAIL"))
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())

# -*- coding: utf-8 -*-
"""Post-patch sanity checks for an output APK (stdlib only).

Data offsets are computed from each entry's local file header (not the central directory).

  [FAIL] -> exit code 1, [WARN]/[INFO]/[OK] -> exit code 0
  * classes*.dex present and valid magic
  * resources.arsc STORED + 4-byte aligned (required when targetSdk >= 30)
  * assets/index.android.bundle STORED + 4-byte aligned (Hermes rejects a misaligned buffer),
    HBC magic, header fileLength == entry size, footer SHA-1 (informational)
  * lib/**/*.so STORED + page aligned (4K required when extractNativeLibs=false; 16K reported),
    ELF PT_LOAD alignment reported
  * every other STORED entry 4-byte aligned (what `zipalign -c 4` checks)
  * APK Signing Block with v2/v3 (required when targetSdk >= 30), signer cert SHA-256
  * leftover split requirements in the manifest of a standalone APK

  python -I scripts/analysis/check_apk.py work/out/laftel-3.124.0-patched.apk
  python -I scripts/analysis/check_apk.py work/out/laftel-3.124.0-patched.apk --json
"""
import argparse
import hashlib
import json
import os
import posixpath
import re
import struct
import sys

sys.dont_write_bytecode = True
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import _apk  # noqa: E402


class Report:
    def __init__(self):
        self.items = []

    def add(self, level, scope, msg):
        self.items.append({"level": level, "scope": scope, "message": msg})

    def count(self, level):
        return sum(1 for i in self.items if i["level"] == level)


def elf_min_load_align(head: bytes):
    """Smallest p_align of PT_LOAD segments, or None if not ELF / headers not in `head`."""
    if len(head) < 0x40 or head[:4] != b"\x7fELF":
        return None
    is64 = head[4] == 2
    end = "<" if head[5] == 1 else ">"
    if is64:
        phoff, = struct.unpack_from(end + "Q", head, 0x20)
        phentsize, phnum = struct.unpack_from(end + "HH", head, 0x36)
    else:
        phoff, = struct.unpack_from(end + "I", head, 0x1C)
        phentsize, phnum = struct.unpack_from(end + "HH", head, 0x2A)
    aligns = []
    for k in range(phnum):
        o = phoff + k * phentsize
        if o + phentsize > len(head):
            return None
        p_type, = struct.unpack_from(end + "I", head, o)
        if p_type != 1:
            continue
        if is64:
            p_align, = struct.unpack_from(end + "Q", head, o + 0x30)
        else:
            p_align, = struct.unpack_from(end + "I", head, o + 0x1C)
        aligns.append(p_align)
    return min(aligns) if aligns else None


def check_one(rep, buf, zf, scope, role, expect_cert):
    """role: 'standalone' | 'base' | 'split'"""
    entries = _apk.list_entries(buf, zf)
    by_name = {i.filename: (i, off) for i, off in entries}
    names = [i.filename for i, _ in entries]
    dups = sorted({n for n in names if names.count(n) > 1}) if len(set(names)) != len(names) else []
    if dups:
        rep.add("WARN", scope, "duplicate zip entries: %s" % ", ".join(dups[:5]))

    # --- manifest ----------------------------------------------------------------------
    facts = {}
    try:
        root, _ns, _rt = _apk.decode_manifest(zf, False)
        facts = _apk.manifest_facts(root)
        shown = [("package", facts.get("package")), ("versionName", facts.get("versionName")),
                 ("versionCode", facts.get("versionCode")), ("split", facts.get("split")),
                 ("minSdk", facts.get("minSdk")), ("targetSdk", facts.get("targetSdk")),
                 ("extractNativeLibs", facts.get("extractNativeLibs"))]
        rep.add("INFO", scope, "manifest: " + " ".join("%s=%s" % (k, v) for k, v in shown if v is not None))
    except (_apk.InputError, ValueError, struct.error) as e:
        rep.add("FAIL", scope, "AndroidManifest.xml not decodable: %s" % e)
    if role == "standalone" and facts.get("split"):
        role = "split"
        rep.add("INFO", scope, "this is a split APK (split=%s): base-only checks skipped" % facts["split"])
    try:
        target = int(facts.get("targetSdk") or 0)
    except ValueError:
        target = 0

    if role == "standalone":
        leftovers = []
        if (facts.get("isSplitRequired") or "").lower() == "true":
            leftovers.append("android:isSplitRequired=true")
        if facts.get("requiredSplitTypes"):
            leftovers.append("requiredSplitTypes=%s" % facts["requiredSplitTypes"])
        if (facts.get("splitsRequiredMeta") or "").lower() == "true":
            leftovers.append("meta-data com.android.vending.splits.required=true")
        if leftovers:
            rep.add("WARN", scope, "standalone APK still declares split requirements (%s): install may fail "
                                   "with INSTALL_FAILED_MISSING_SPLIT or the app may report missing splits"
                    % "; ".join(leftovers))
    elif role == "base" and (facts.get("requiredSplitTypes") or facts.get("isSplitRequired")):
        rep.add("INFO", scope, "base of a split set declares requiredSplitTypes=%s (expected before merge)"
                % facts.get("requiredSplitTypes"))

    # --- dex ---------------------------------------------------------------------------
    dex = _apk.dex_names(zf)
    if role != "split":
        if not dex:
            rep.add("FAIL", scope, "no classes*.dex")
        else:
            bad = []
            for n in dex:
                i, off = by_name[n]
                with zf.open(n) as f:
                    head = f.read(8)
                if not re.fullmatch(rb"dex\n0[0-9]{2}\x00", head):
                    bad.append(n)
            if bad:
                rep.add("FAIL", scope, "bad dex magic: %s" % ", ".join(bad))
            else:
                rep.add("OK", scope, "dex: %s" % ", ".join(dex))

    # --- resources.arsc ----------------------------------------------------------------
    if "resources.arsc" in by_name:
        i, off = by_name["resources.arsc"]
        ok = i.compress_type == 0 and off % 4 == 0
        if ok:
            rep.add("OK", scope, "resources.arsc STORED, 4-byte aligned (offset %d)" % off)
        else:
            lvl = "FAIL" if target >= 30 or role == "split" else "WARN"
            rep.add(lvl, scope, "resources.arsc %s, offset %d (%s): targetSdk>=30 requires STORED + 4-byte aligned"
                    % (_apk.compression_name(i), off, "aligned" if off % 4 == 0 else "misaligned"))
    elif role != "split":
        rep.add("FAIL", scope, "resources.arsc missing")

    # --- Hermes bundle -----------------------------------------------------------------
    if _apk.BUNDLE_PATH in by_name:
        i, off = by_name[_apk.BUNDLE_PATH]
        if i.compress_type != 0:
            rep.add("WARN", scope, "%s is %s (expected STORED; RN must inflate it into memory)"
                    % (_apk.BUNDLE_PATH, _apk.compression_name(i)))
            data = zf.read(_apk.BUNDLE_PATH)
        else:
            data = bytes(buf[off:off + i.file_size])
            if off % 4:
                rep.add("FAIL", scope, "%s STORED but misaligned (offset %d %% 4 = %d): Hermes rejects a "
                                       "misaligned buffer ('Buffer misaligned.')" % (_apk.BUNDLE_PATH, off, off % 4))
            else:
                rep.add("OK", scope, "%s STORED, 4-byte aligned (offset %d, %s bytes)"
                        % (_apk.BUNDLE_PATH, off, _apk.human(i.file_size)))
        ok, ver = _apk.hbc_sniff(data[:12])
        if not ok:
            rep.add("WARN", scope, "%s is not Hermes bytecode (magic %s)" % (_apk.BUNDLE_PATH, data[:8].hex()))
        else:
            flen, = struct.unpack_from("<I", data, 32)
            if flen != len(data):
                rep.add("FAIL", scope, "HBC v%d header fileLength %d != entry size %d (bundle edits must keep the length)"
                        % (ver, flen, len(data)))
            else:
                rep.add("OK", scope, "HBC v%d, header fileLength == entry size" % ver)
            if hashlib.sha1(data[:-20]).digest() == data[-20:]:
                rep.add("INFO", scope, "HBC footer SHA-1 valid")
            else:
                rep.add("WARN", scope, "HBC footer SHA-1 stale (release Hermes does not verify it; hermesPatch recomputes it)")
    elif role != "split":
        rep.add("INFO", scope, "%s not present" % _apk.BUNDLE_PATH)

    # --- native libs -------------------------------------------------------------------
    libs = [(i, off) for i, off in entries if i.filename.startswith("lib/") and i.filename.endswith(".so")]
    extract = (facts.get("extractNativeLibs") or "").lower()
    if libs:
        abis = sorted({i.filename.split("/")[1] for i, _ in libs if i.filename.count("/") >= 2})
        stored = [(i, off) for i, off in libs if i.compress_type == 0]
        a4k = [i.filename for i, off in stored if off % 4096 == 0]
        a16k = [i.filename for i, off in stored if off % 16384 == 0]
        msg = "native libs: %d .so (%s) STORED %d/%d, 4K-aligned %d/%d, 16K-aligned %d/%d" % (
            len(libs), ",".join(abis), len(stored), len(libs), len(a4k), len(libs), len(a16k), len(libs))
        if extract == "false" or role == "split":
            # role split: extractNativeLibs lives in the base manifest; Laftel has false.
            if len(stored) != len(libs) or len(a4k) != len(libs):
                bad = [i.filename for i, off in libs if i.compress_type != 0 or off % 4096]
                rep.add("FAIL", scope, msg + "; extractNativeLibs=false needs STORED + page-aligned .so (bad: %s)"
                        % ", ".join(posixpath.basename(b) for b in bad[:5]))
            else:
                rep.add("OK", scope, msg)
            if len(a16k) != len(libs):
                rep.add("WARN", scope, "%d .so not 16K-aligned in the zip (16 KB page-size devices)" % (len(libs) - len(a16k)))
        else:
            rep.add("INFO", scope, msg + " (extractNativeLibs=%s: libs are extracted at install)" % (extract or "unset"))
        elf16 = elf_total = 0
        for i, off in libs:
            if i.compress_type == 0:
                head = bytes(buf[off:off + min(i.file_size, 65536)])
            else:
                with zf.open(i) as f:
                    head = f.read(65536)
            al = elf_min_load_align(head)
            if al is not None:
                elf_total += 1
                elf16 += 1 if al >= 16384 else 0
        rep.add("INFO", scope, "ELF PT_LOAD p_align >= 16K: %d/%d" % (elf16, elf_total))
    elif role != "split":
        rep.add("INFO", scope, "no lib/**/*.so in this APK")

    # --- generic alignment -------------------------------------------------------------
    others = [(i, off) for i, off in entries if i.compress_type == 0
              and i.filename not in (_apk.BUNDLE_PATH, "resources.arsc")
              and not (i.filename.startswith("lib/") and i.filename.endswith(".so"))]
    mis = [i.filename for i, off in others if off % 4]
    if mis:
        rep.add("WARN", scope, "%d/%d other STORED entries not 4-byte aligned (zipalign -c 4 would fail): %s" % (
            len(mis), len(others), ", ".join(mis[:5])))
    else:
        rep.add("OK", scope, "all %d other STORED entries 4-byte aligned" % len(others))

    # --- signature ---------------------------------------------------------------------
    sig = _apk.signing_info(buf, zf)
    schemes = sorted({lbl for _pid, lbl in sig["ids"] if lbl in ("v2", "v3", "v3.1")})
    if schemes:
        rep.add("OK", scope, "APK Signing Block: %s%s" % (", ".join(schemes), " + v1" if sig["v1"] else ""))
    elif sig["v1"]:
        rep.add("FAIL" if target >= 30 else "WARN", scope,
                "only v1 (JAR) signature: targetSdk>=30 requires APK Signature Scheme v2+")
    else:
        rep.add("FAIL", scope, "not signed (no APK Signing Block, no v1)")
    certs = sorted({fp["sha256"] for _s, fp in sig["certs"]})
    for c in certs:
        note = ("original Laftel certificate" if c == _apk.LAFTEL_CERT_SHA256
                else "not the original Laftel certificate (expected after re-signing)")
        rep.add("INFO", scope, "signer cert SHA-256 %s (%s)" % (c, note))
    if expect_cert and certs and expect_cert.lower() not in certs:
        rep.add("FAIL", scope, "signer cert does not match --expect-cert %s" % expect_cert)


def main(argv):
    ap = argparse.ArgumentParser(description="Post-patch APK checks (stdlib only).")
    ap.add_argument("apk", help="patched .apk (a bundle is checked per inner APK)")
    ap.add_argument("--expect-cert", metavar="SHA256", help="fail unless the signer cert SHA-256 matches")
    ap.add_argument("--json", action="store_true", help="JSON output")
    a = ap.parse_args(argv)

    src = _apk.open_input(a.apk)
    _apk.require_apk(src)
    rep = Report()
    if src.kind == "apk":
        check_one(rep, src.raw_bytes(), src.apk_zip(), os.path.basename(a.apk), "standalone", a.expect_cert)
    else:
        for name in src.apk_names:
            role = "base" if name == src.base_name else "split"
            check_one(rep, src.apk_bytes(name), src.apk_zip(name), posixpath.basename(name), role, a.expect_cert)

    fails, warns = rep.count("FAIL"), rep.count("WARN")
    if a.json:
        print(json.dumps({"file": os.path.abspath(a.apk), "fail": fails, "warn": warns, "items": rep.items},
                         ensure_ascii=False, indent=2))
    else:
        print("check_apk: %s (%s bytes)" % (a.apk, _apk.human(src.size)))
        scope = None
        for it in rep.items:
            if src.kind == "bundle" and it["scope"] != scope:
                scope = it["scope"]
                print("-- %s" % scope)
            print("  %-6s %s" % ("[%s]" % it["level"], it["message"]))
        print("result: %d FAIL, %d WARN -> %s" % (fails, warns, "FAILED" if fails else "OK"))
    return 1 if fails else 0


if __name__ == "__main__":
    _apk.run(main)

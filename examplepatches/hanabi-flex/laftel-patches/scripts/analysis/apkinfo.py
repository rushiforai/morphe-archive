# -*- coding: utf-8 -*-
"""Summarise an APK or split bundle (.apks/.apkm/.xapk/.zip).

Prints package / versionName / versionCode / SDKs, the split list, compression and
alignment of key entries, native library storage, the signing certificate SHA-256
from the APK Signing Block (v2 0x7109871a / v3 0xf05368c0) of the base APK, and the
Hermes bytecode version of assets/index.android.bundle.

  python -I scripts/analysis/apkinfo.py apks/laftel.net.laftel-3.124.0.apks
  python -I scripts/analysis/apkinfo.py apks/laftel.net.laftel-3.124.0.apks --json
"""
import argparse
import json
import os
import re
import sys

sys.dont_write_bytecode = True
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import _apk  # noqa: E402

KEY_ENTRY_RE = re.compile(r"^(AndroidManifest\.xml|classes\d*\.dex|resources\.arsc|assets/index\.android\.bundle)$")


def native_summary(buf, entries):
    libs = [(i, off) for i, off in entries if i.filename.startswith("lib/") and i.filename.endswith(".so")]
    abis = sorted({i.filename.split("/")[1] for i, _ in libs if i.filename.count("/") >= 2})
    return {
        "count": len(libs),
        "abis": abis,
        "stored": sum(1 for i, _ in libs if i.compress_type == 0),
        "aligned4k": sum(1 for i, off in libs if i.compress_type == 0 and off % 4096 == 0),
        "aligned16k": sum(1 for i, off in libs if i.compress_type == 0 and off % 16384 == 0),
    }


def collect(src: _apk.ApkSet) -> dict:
    info = {"file": os.path.abspath(src.path), "size": src.size, "container": src.kind, "apks": []}
    if src.kind == "bundle":
        info["outer_entries"] = [
            {"name": i.filename, "size": i.file_size, "compress": _apk.compression_name(i)}
            for i in src.outer_infos() if not i.is_dir()]

    base_restable = None
    for name in src.apk_names:
        buf = src.apk_bytes(name)
        zf = src.apk_zip(name)
        entries = _apk.list_entries(buf, zf)
        is_base = name == src.base_name
        restable = _apk.load_restable(zf) if is_base else None
        if is_base:
            base_restable = restable
        try:
            root, _ns, _rt = _apk.decode_manifest(zf, restable if is_base else False)
            facts = _apk.manifest_facts(root)
        except (_apk.InputError, ValueError) as e:
            facts = {"error": str(e)}
        apk = {
            "name": src.split_short(name),
            "size": len(buf),
            "entries": len(entries),
            "split": facts.get("split"),
            "key_entries": [
                {"name": i.filename, "compress": _apk.compression_name(i), "size": i.file_size,
                 "csize": i.compress_size, "offset": off, "align4": off % 4 == 0}
                for i, off in entries if KEY_ENTRY_RE.match(i.filename)],
            "native": native_summary(buf, entries),
        }
        if is_base:
            info["manifest"] = facts
            label = facts.get("label")
            if label and label.startswith("@") and base_restable is not None:
                m = re.match(r"@0x([0-9a-f]{8})$", label)
                resid = int(m.group(1), 16) if m else next(
                    (rid for rid, nm in base_restable.names.items() if "@" + nm == label), None)
                if resid is not None:
                    info["label_value"] = base_restable.value(resid)
            sig = _apk.signing_info(buf, zf)
            info["signing"] = {
                "v1_jar": sig["v1"],
                "signing_block": sig["block"],
                "block_ids": ["0x%08x (%s)" % (pid, lbl) for pid, lbl in sig["ids"]],
                "certs": [dict(scheme=sch, **fp) for sch, fp in sig["certs"]],
            }
            info["dex"] = []
            for dn in _apk.dex_names(zf):
                with zf.open(dn) as f:
                    head = f.read(0x70)
                s = _apk.dex_header_summary(head)
                s["size"] = zf.getinfo(dn).file_size
                info["dex"].append(dict(name=dn, **s))
        if "hermes" not in info and _apk.BUNDLE_PATH in zf.namelist():
            with zf.open(_apk.BUNDLE_PATH) as f:
                head = f.read(64)
            ok, ver = _apk.hbc_sniff(head)
            h = {"apk": src.split_short(name), "size": zf.getinfo(_apk.BUNDLE_PATH).file_size, "hbc": ok, "version": ver}
            if ok:
                h["sourceHash"] = head[12:32].hex()
            info["hermes"] = h
        info["apks"].append(apk)
    return info


def print_text(info: dict) -> None:
    m = info.get("manifest", {})
    p = print
    p("file        %s (%s bytes, %s)" % (info["file"], _apk.human(info["size"]), info["container"]))
    p("package     %s" % m.get("package"))
    p("versionName %s" % m.get("versionName"))
    p("versionCode %s" % m.get("versionCode"))
    p("sdk         min %s / target %s / compile %s" % (m.get("minSdk"), m.get("targetSdk"), m.get("compileSdk")))
    lbl = m.get("label")
    if info.get("label_value"):
        lbl = "%s (%s)" % (info["label_value"], lbl)
    p("label       %s" % lbl)
    p("application %s" % m.get("application"))
    p("launcher    %s" % (", ".join(m.get("launcher") or []) or "-"))
    p("extractNativeLibs=%s  debuggable=%s  usesCleartextTraffic=%s  networkSecurityConfig=%s" % (
        m.get("extractNativeLibs"), m.get("debuggable"), m.get("usesCleartextTraffic"), m.get("networkSecurityConfig")))
    if m.get("isSplitRequired") or m.get("requiredSplitTypes") or m.get("splitsRequiredMeta"):
        p("splits req  isSplitRequired=%s requiredSplitTypes=%s vending.splits.required=%s" % (
            m.get("isSplitRequired"), m.get("requiredSplitTypes"), m.get("splitsRequiredMeta")))

    if info.get("outer_entries"):
        p("\n[bundle entries]")
        for e in info["outer_entries"]:
            p("  %-34s %12s  %s" % (e["name"], _apk.human(e["size"]), e["compress"]))

    p("\n[apks]")
    p("  %-30s %12s %8s  %-22s %s" % ("name", "bytes", "entries", "split", "native libs"))
    for a in info["apks"]:
        n = a["native"]
        nat = "-"
        if n["count"]:
            nat = "%d .so %s: STORED %d/%d, 4K-aligned %d, 16K-aligned %d" % (
                n["count"], ",".join(n["abis"]), n["stored"], n["count"], n["aligned4k"], n["aligned16k"])
        p("  %-30s %12s %8d  %-22s %s" % (a["name"], _apk.human(a["size"]), a["entries"], a["split"] or "-", nat))

    p("\n[key entries]")
    p("  %-30s %-32s %-9s %12s %12s %10s %s" % ("apk", "entry", "method", "size", "csize", "offset", "align4"))
    for a in info["apks"]:
        for e in a["key_entries"]:
            if a["name"] != info["apks"][0]["name"] and e["name"] == "AndroidManifest.xml":
                continue
            al = ("yes" if e["align4"] else "NO") if e["compress"] == "STORED" else "-"
            p("  %-30s %-32s %-9s %12s %12s %10d %s" % (
                a["name"], e["name"], e["compress"], _apk.human(e["size"]), _apk.human(e["csize"]),
                e["offset"], al))

    p("\n[dex] (%s)" % info["apks"][0]["name"])
    for d in info.get("dex", []):
        p("  %-14s dex %s  %12s bytes  classes %6s  methods %6s  strings %6s" % (
            d["name"], d.get("version"), _apk.human(d["size"]), _apk.human(d.get("classes", 0)),
            _apk.human(d.get("methods", 0)), _apk.human(d.get("strings", 0))))

    h = info.get("hermes")
    p("\n[hermes]")
    if not h:
        p("  %s not found" % _apk.BUNDLE_PATH)
    elif h["hbc"]:
        p("  %s!%s  %s bytes  HBC bytecode version %s  sourceHash %s" % (
            h["apk"], _apk.BUNDLE_PATH, _apk.human(h["size"]), h["version"], h["sourceHash"]))
    else:
        p("  %s!%s  %s bytes  not Hermes bytecode (plain JS?)" % (h["apk"], _apk.BUNDLE_PATH, _apk.human(h["size"])))

    s = info.get("signing", {})
    p("\n[signing] (%s)" % info["apks"][0]["name"])
    p("  v1 (JAR) signature : %s" % ("yes" if s.get("v1_jar") else "no"))
    p("  APK Signing Block  : %s" % ("present" if s.get("signing_block") else "ABSENT"))
    for b in s.get("block_ids", []):
        p("    id %s" % b)
    seen = set()
    for c in s.get("certs", []):
        p("  %-4s cert SHA-256  : %s" % (c["scheme"], c["sha256"]))
        seen.add(c["sha256"])
    for c in s.get("certs", [])[:1]:
        p("       cert SHA-1    : %s  (keyhash %s)" % (c["sha1"], c["keyhash"]))
    if seen:
        if seen == {_apk.LAFTEL_CERT_SHA256}:
            p("  -> matches the original Laftel certificate (Constants.kt signatures)")
        elif _apk.LAFTEL_CERT_SHA256 not in seen:
            p("  -> differs from the original Laftel certificate (re-signed or different app)")


def main(argv):
    ap = argparse.ArgumentParser(description="APK / split bundle summary (stdlib only).")
    ap.add_argument("input", help=".apks/.apkm/.xapk/.zip bundle or .apk")
    ap.add_argument("--json", action="store_true", help="print machine-readable JSON instead of text")
    a = ap.parse_args(argv)
    src = _apk.open_input(a.input)
    _apk.require_apk(src)
    info = collect(src)
    if a.json:
        print(json.dumps(info, ensure_ascii=False, indent=2))
    else:
        print_text(info)
    return 0


if __name__ == "__main__":
    _apk.run(main)

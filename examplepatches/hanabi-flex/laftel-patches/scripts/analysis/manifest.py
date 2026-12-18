# -*- coding: utf-8 -*-
"""Decode the binary AndroidManifest.xml of the base APK (or of a single APK).

Resource references are printed as names (@string/app_name) resolved through the
base resources.arsc; values are NOT inlined, so string resources (tokens etc.) are
not expanded. Key/token-looking literal values are masked unless --no-redact.

  python -I scripts/analysis/manifest.py apks/laftel.net.laftel-3.124.0.apks
  python -I scripts/analysis/manifest.py apks/laftel.net.laftel-3.124.0.apks -o work/3.124.0/AndroidManifest.xml
  python -I scripts/analysis/manifest.py apks/laftel.net.laftel-3.124.0.apks --summary
  python -I scripts/analysis/manifest.py apks/laftel.net.laftel-3.124.0.apks --apk split_config.arm64_v8a.apk
"""
import argparse
import collections
import os
import posixpath
import sys

sys.dont_write_bytecode = True
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import _apk  # noqa: E402


def pick_apk(src: _apk.ApkSet, want: str | None) -> str:
    if not want:
        return src.base_name
    for n in src.apk_names:
        if n == want or posixpath.basename(n) == want or posixpath.basename(n) == want + ".apk":
            return n
    raise _apk.InputError("apk '%s' not in %s (have: %s)" % (want, src.path, ", ".join(src.apk_names)))


def summary(root, restable, redact) -> str:
    out = []
    p = out.append
    f = _apk.manifest_facts(root)
    m = next(c for c in root["children"] if c.get("tag") == "manifest")
    p("package      %s" % f.get("package"))
    p("versionName  %s   versionCode %s" % (f.get("versionName"), f.get("versionCode")))
    p("sdk          min %s  target %s  compile %s" % (f.get("minSdk"), f.get("targetSdk"), f.get("compileSdk")))
    if f.get("split"):
        p("split        %s" % f.get("split"))
    p("splits       isSplitRequired=%s requiredSplitTypes=%s vending.splits.required=%s" % (
        f.get("isSplitRequired"), f.get("requiredSplitTypes"), f.get("splitsRequiredMeta")))
    apps = _apk.children(m, "application")
    if apps:
        app = apps[0]
        p("\n[application]")
        for (n, v, t, d) in app["attrs"]:
            extra = ""
            if t == 0x01 and n.endswith(":label") and restable is not None:
                rv = restable.value(d)
                if rv is not None:
                    extra = "  (= %s)" % redact(rv)
            p("  %s = %s%s" % (n, redact(v or ""), extra))
        p("\n[launcher] %s" % ", ".join(f.get("launcher") or []))

    p("\n[permissions]")
    for c in m["children"]:
        if c.get("tag") in ("uses-permission", "uses-permission-sdk-23", "permission"):
            rest = " ".join("%s=%s" % (a[0].split(":")[-1], a[1]) for a in c["attrs"] if a[0] != "android:name")
            p("  %-24s %s %s" % (c["tag"], _apk.attr(c, "android:name"), rest))

    if apps:
        comps = collections.OrderedDict()
        for c in apps[0]["children"]:
            if c.get("tag") in ("activity", "activity-alias", "service", "receiver", "provider"):
                comps.setdefault(c["tag"], []).append(c)
        p("\n[components] " + ", ".join("%s=%d" % (k, len(v)) for k, v in comps.items()))
        for tag, lst in comps.items():
            p("  # %s" % tag)
            for c in lst:
                flags = []
                for key in ("exported", "process", "foregroundServiceType", "authorities", "permission", "enabled"):
                    v = _apk.attr(c, "android:" + key)
                    if v is not None:
                        flags.append("%s=%s" % (key, redact(v)))
                p("    %s  %s" % (_apk.attr(c, "android:name"), " ".join(flags)))
        p("\n[meta-data]")
        for n in _apk.walk(apps[0]):
            if n["tag"] != "meta-data":
                continue
            name = _apk.attr(n, "android:name")
            val = _apk.attr(n, "android:value")
            if val is None:
                val = _apk.attr(n, "android:resource")
            p("  %s = %s" % (name, redact(val or "")))
    return "\n".join(out) + "\n"


def main(argv):
    ap = argparse.ArgumentParser(description="Decode binary AndroidManifest.xml (stdlib only).")
    ap.add_argument("input", help=".apks/.apkm/.xapk/.zip bundle or .apk")
    ap.add_argument("-o", "--output", help="write the decoded XML to this file (UTF-8) instead of stdout")
    ap.add_argument("--apk", help="inner APK to decode instead of the base (e.g. split_config.arm64_v8a.apk)")
    ap.add_argument("--summary", action="store_true",
                    help="print a structured summary (package, sdk, application attrs, permissions, components, meta-data)")
    ap.add_argument("--no-redact", action="store_true", help="do not mask key/token-looking values")
    a = ap.parse_args(argv)

    src = _apk.open_input(a.input)
    _apk.require_apk(src)
    name = pick_apk(src, a.apk)
    zf = src.apk_zip(name)
    # Resource names come from the base resources.arsc (splits reference base ids).
    restable = _apk.load_restable(src.apk_zip(src.base_name))
    root, ns, _ = _apk.decode_manifest(zf, restable)
    redact = (lambda s: s) if a.no_redact else _apk.redact

    xml = _apk.to_xml(root, ns, value_filter=None if a.no_redact else (lambda n, v: _apk.redact(v)))
    if a.output:
        d = os.path.dirname(os.path.abspath(a.output))
        os.makedirs(d, exist_ok=True)
        with open(a.output, "w", encoding="utf-8", newline="\n") as f:
            f.write(xml)
        _apk.eprint("wrote %s (%s, %d lines)" % (a.output, posixpath.basename(name), xml.count("\n")))
    if a.summary:
        sys.stdout.write(summary(root, restable, redact))
    elif not a.output:
        sys.stdout.write(xml)
    return 0


if __name__ == "__main__":
    _apk.run(main)

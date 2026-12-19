#!/usr/bin/env python3
"""Survey an APK for trackers: which signatures have code in the DEX files and which
manifest components (activity, service, receiver, provider) belong to them.

Uses patches/src/main/resources/trackers/signatures.tsv (same list as the patch).

Usage: tracker_survey.py <base.apk> [signatures.tsv]
"""
import sys
import time
import zipfile
from collections import defaultdict
from pathlib import Path

from loguru import logger

logger.remove()  # androguard logs every parsed attribute at DEBUG level

from androguard.core.apk import APK  # noqa: E402
from androguard.core.dex import DEX  # noqa: E402

DEFAULT_SIGS = Path(__file__).resolve().parent.parent / "patches/src/main/resources/trackers/signatures.tsv"


def load_signatures(path):
    sigs = []
    for line in Path(path).read_text().splitlines():
        if line and not line.startswith("#"):
            name, sig, remove = line.split("\t")
            sigs.append((name, sig, remove == "yes"))
    return sigs


def sig_matches(sig, class_name):
    """Same rule as Signature.matches in the patch: prefix (or, for ".x", anywhere) and
    stopping at a name boundary, so "com.inmobi" does not match com.inmobile.X."""
    anywhere = sig.startswith(".")
    name = "." + class_name if anywhere else class_name
    start = 0
    while True:
        at = name.find(sig, start)
        if at < 0 or (not anywhere and at > 0):
            return False
        end = at + len(sig)
        if sig.endswith(".") or end == len(name) or name[end] in ".$":
            return True
        start = at + 1


def match(sigs, class_name):
    """Return the first signature matching a dotted class name."""
    for name, sig, remove in sigs:
        if sig_matches(sig, class_name):
            return name, sig, remove
    return None


def main():
    if len(sys.argv) < 2:
        sys.exit(__doc__)
    apk_path = sys.argv[1]
    sigs = load_signatures(sys.argv[2] if len(sys.argv) > 2 else DEFAULT_SIGS)
    print(f"[survey] {len(sigs)} signatures, {sum(s[2] for s in sigs)} marked remove", flush=True)

    t = time.time()
    apk = APK(apk_path)
    pkg = apk.get_package()
    print(f"[survey] {pkg} {apk.get_androidversion_name()} manifest parsed in {time.time() - t:.1f}s", flush=True)

    code = defaultdict(int)
    with zipfile.ZipFile(apk_path) as z:
        dexes = sorted(n for n in z.namelist() if n.startswith("classes") and n.endswith(".dex"))
        for i, n in enumerate(dexes, 1):
            t = time.time()
            d = DEX(z.read(n))
            names = [c.get_name()[1:-1].replace("/", ".") for c in d.get_classes()]
            hits = 0
            for cn in names:
                m = match(sigs, cn)
                if m:
                    code[m[0]] += 1
                    hits += 1
            print(f"[survey] {n} ({i}/{len(dexes)}): {len(names)} classes, {hits} tracker classes, {time.time() - t:.1f}s", flush=True)

    print("\n== Trackers with code in the APK (classes) ==")
    for name, count in sorted(code.items(), key=lambda kv: -kv[1]):
        print(f"  {count:6d}  {name}")

    print("\n== Manifest components matching a signature ==")
    xml = apk.get_android_manifest_xml()
    ns = "{http://schemas.android.com/apk/res/android}"
    app = xml.find("application")
    for el in app:
        if el.tag not in ("activity", "activity-alias", "service", "receiver", "provider"):
            continue
        cn = el.get(ns + "name") or ""
        if cn.startswith("."):
            cn = pkg + cn
        m = match(sigs, cn)
        if m:
            flags = []
            if el.get(ns + "exported") == "true":
                flags.append("exported")
            if el.find("intent-filter") is not None:
                flags.append("intent-filter")
            if el.get(ns + "permission"):
                flags.append("perm=" + el.get(ns + "permission"))
            print(f"  [{'REMOVE' if m[2] else 'keep  '}] {el.tag:9s} {cn}  ({m[0]}) {' '.join(flags)}")


if __name__ == "__main__":
    main()

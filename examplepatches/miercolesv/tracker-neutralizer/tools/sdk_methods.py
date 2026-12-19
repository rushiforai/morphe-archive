#!/usr/bin/env python3
"""List the classes of an APK whose names match a regex, with their methods.

Used to check which SDK classes and methods an app's build kept (R8 renames internals),
before adding them to the stub list.

Usage: sdk_methods.py <apk> <class-regex> [--methods <method-regex>] [--max N]
  e.g. sdk_methods.py base.apk '^com\\.adobe\\.marketing\\.mobile\\.(MobileCore|services\\.Network)'
"""
import argparse
import re
import time
import zipfile

from loguru import logger

logger.remove()  # androguard logs every parsed item at DEBUG level

from androguard.core.dex import DEX  # noqa: E402


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("apk")
    ap.add_argument("classes", help="regex on the dotted class name")
    ap.add_argument("--methods", default=None, help="regex on the method name")
    ap.add_argument("--max", type=int, default=200, help="most classes to print")
    a = ap.parse_args()
    cre = re.compile(a.classes)
    mre = re.compile(a.methods) if a.methods else None

    shown = 0
    with zipfile.ZipFile(a.apk) as z:
        dexes = sorted(n for n in z.namelist() if n.startswith("classes") and n.endswith(".dex"))
        for i, n in enumerate(dexes, 1):
            t = time.time()
            d = DEX(z.read(n))
            hits = 0
            for c in d.get_classes():
                name = c.get_name()[1:-1].replace("/", ".")
                if not cre.search(name):
                    continue
                hits += 1
                if shown >= a.max:
                    continue
                shown += 1
                print(f"{name}  extends {c.get_superclassname()}  implements {c.get_interfaces()}  [{n}]")
                for m in c.get_methods():
                    if mre and not mre.search(m.get_name()):
                        continue
                    print(f"    {m.get_access_flags_string():24s} {m.get_name()}{m.get_descriptor()}")
            print(f"[sdk_methods] {n} ({i}/{len(dexes)}): {hits} matching classes, {time.time() - t:.1f}s", flush=True)


if __name__ == "__main__":
    main()

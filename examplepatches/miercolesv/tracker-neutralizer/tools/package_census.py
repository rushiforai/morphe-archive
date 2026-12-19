#!/usr/bin/env python3
"""Count the classes of an APK per package (first N name parts), to spot SDKs the Exodus
signature list does not know (newer analytics, session replay, first-party telemetry).

Also lists strings that look like analytics or telemetry endpoints.

Usage: package_census.py <apk> [depth=3] [top=80]
"""
import re
import sys
import zipfile
from collections import Counter

from loguru import logger

logger.remove()  # androguard logs every parsed item at DEBUG level

from androguard.core.dex import DEX  # noqa: E402

ENDPOINT = re.compile(
    r"https?://[^\s\"']*(analytic|telemetry|track|metric|event|collect|log|stats|insight|beacon|crash|sentry|"
    r"segment|amplitude|mixpanel|posthog|datadog|bugsnag|appsflyer|adjust|branch|braze|scorecardresearch)[^\s\"']*",
    re.I,
)


def main():
    if len(sys.argv) < 2:
        sys.exit(__doc__)
    apk = sys.argv[1]
    depth = int(sys.argv[2]) if len(sys.argv) > 2 else 3
    top = int(sys.argv[3]) if len(sys.argv) > 3 else 80

    packages = Counter()
    endpoints = set()
    with zipfile.ZipFile(apk) as z:
        for n in sorted(x for x in z.namelist() if x.startswith("classes") and x.endswith(".dex")):
            d = DEX(z.read(n))
            for c in d.get_classes():
                parts = c.get_name()[1:-1].split("/")
                packages[".".join(parts[: min(depth, len(parts) - 1)]) or "(default)"] += 1
            for s in d.get_strings():
                for m in ENDPOINT.finditer(str(s)):
                    endpoints.add(m.group(0))

    print("== Classes per package ==")
    for p, c in packages.most_common(top):
        print(f"{c:7d}  {p}")
    print("\n== Strings that look like analytics or telemetry endpoints ==")
    for e in sorted(endpoints)[:200]:
        print("  " + e)


if __name__ == "__main__":
    main()

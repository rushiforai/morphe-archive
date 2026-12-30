# /// script
# requires-python = ">=3.10"
# ///
"""Fills in an options file made by `morphe-desktop options-create` with both bundles loaded,
for the documentation's copy of Sync.

    uv run docs/sample-data/make_options.py <options.json> <mitmproxy certificate>

Every patch is left as the bundle has it, so the copy is what a reader gets by default, and
these are changed: the copy is a clone named Sync Docs, so it installs beside any other; it can
be debugged, so the capture can write its settings; *Spoof client* gets a placeholder client
id, since the proxy never checks it and a real one must never be written into a file; and the
proxy's certificate is put inside it.
"""

import json
import sys

WANTED = {
    "Clone Sync app": {"packageName": "com.laurencedawson.reddit_sync.docs",
                       "appName": "Sync Docs", "updatePermissions": True,
                       "updateProviders": True},
    "Enable Android debugging": {},
    "Spoof client": {"client-id": "SampleDocsClientId0000"},
    "Trust the sample data proxy": {},
}


def main() -> int:
    path, certificate = sys.argv[1], sys.argv[2]
    bundles = json.loads(open(path, encoding="utf-8").read())
    found = set()
    for bundle in bundles:
        for name, patch in bundle.get("patches", {}).items():
            if name not in WANTED:
                continue
            found.add(name)
            patch["enabled"] = True
            options = patch.setdefault("options", {})
            options.update(WANTED[name])
            if name == "Trust the sample data proxy":
                options["certificate"] = certificate
    missing = set(WANTED) - found
    if missing:
        print(f"not in the options file: {', '.join(sorted(missing))}", file=sys.stderr)
        return 1
    open(path, "w", encoding="utf-8").write(json.dumps(bundles, indent=2))
    return 0


if __name__ == "__main__":
    sys.exit(main())

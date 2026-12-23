#!/usr/bin/env python3
"""Check that the app code of a patched APK calls each named extension method.

Morphe drops an injected non-range invoke whose registers are above v15 without an error, so a patch
can apply cleanly and still never call its extension. This reads the APK's dex files with dexdump and
counts, for each method, the calls from classes outside the extension package.

Usage: python3 -I tests/verify_extension_calls.py <patched.apk> Class.method [Class.method ...]
       python3 -I tests/verify_extension_calls.py <patched.apk> --list <ClassName> [...]
       python3 -I tests/verify_extension_calls.py <patched.apk> --expected tests/<app>/expected-hooks.txt
       python3 -I tests/verify_extension_calls.py <patched.apk> --has-extension   (exit 1 when it has none of Lurk's code)
Class is the simple name of a class under io.github.jordanwoodson.extension (RumbleChat, Settings, ...).

--expected reads an app's list and checks it both ways:
  - every hook whose condition the APK meets is called from app code, and
  - every extension method app code calls is somewhere in the list, so a new hook can't be left out of it
    (a hook that isn't listed is one nobody would miss when Morphe drops it).
The list has one hook per line and "#" comments, in either of two layouts:
  - groups: "# always" or "# if <condition> ..." starts a group of "Class.method" lines. A condition is a
    Lurk setting key (met when the APK's settings registry has it, so the patch was included),
    "asset:<path>" (met when the APK has that file) or "optional:<why>" (never required: for helper calls
    many patches emit, such as Settings.isEnabled, which are known but not expected of any one build).
    Lines before the first group are always expected.
  - keyed lines: "<key>|<key> Class.method", with "*" for always.
bin/verify-hooks <app> <patched.apk> runs this with the app's list.
Needs dexdump from the Android build-tools: set ANDROID_HOME.
"""
import json
import os
import re
import subprocess
import sys
import tempfile
import zipfile
from collections import Counter
from pathlib import Path

EXTENSION = "Lio/github/jordanwoodson/extension/"
REGISTRY = b'{"name":"Lurk"'


def dexdump():
    if not os.environ.get("ANDROID_HOME"):
        sys.exit("Set ANDROID_HOME to the Android SDK (dexdump comes from its build-tools)")
    home = Path(os.environ["ANDROID_HOME"])
    tools = sorted((home / "build-tools").glob("*/dexdump"), key=lambda p: [int(x) for x in re.findall(r"\d+", p.parent.name)])
    if not tools:
        sys.exit(f"dexdump not found under {home}/build-tools")
    return str(tools[-1])


def extension_classes(apk):
    """dexdump's disassembly of each class of the APK that mentions the extension: the extension's own
    classes and the app classes that call it. A big app's whole dump is tens of millions of lines, and
    nothing here looks at a class without that mention, so the others are dropped before any parsing."""
    tool = dexdump()
    with tempfile.TemporaryDirectory() as tmp, zipfile.ZipFile(apk) as z:
        for name in z.namelist():
            if not re.fullmatch(r"classes\d*\.dex", name):
                continue
            path = Path(tmp) / name
            path.write_bytes(z.read(name))
            out = subprocess.run([tool, "-d", str(path)], capture_output=True, text=True, errors="replace").stdout
            # Each class starts with a "Class #<n>" line; what precedes the first one is the file header.
            for dump in re.split(r"^Class #\d+", out, flags=re.M)[1:]:
                if EXTENSION in dump:
                    yield dump


def calls(apk):
    """Counter of (class simple name, method) for invokes of extension methods from non-extension code."""
    counted = Counter()
    declared = {}
    for dump in extension_classes(apk):
        current = None
        for line in dump.splitlines():
            m = re.match(r"\s+Class descriptor\s+:\s+'(L[^']+;)'", line)
            if m:
                current = m.group(1)
                continue
            m = re.match(r"\s+name\s+:\s+'([^']+)'", line)
            if m and current and current.startswith(EXTENSION):
                declared.setdefault(current.rsplit("/", 1)[1][:-1], set()).add(m.group(1))
                continue
            m = re.search(r"invoke-\w+(?:/range)? \{[^}]*\}, (L[^;]+;)\.([^:]+):", line)
            if m and current and not current.startswith(EXTENSION) and m.group(1).startswith(EXTENSION):
                counted[(m.group(1).rsplit("/", 1)[1][:-1], m.group(2))] += 1
    return counted, declared


def listed_hooks(path):
    """(conditions, "Class.method") for each hook of an expected-hooks.txt; conditions None means always."""
    hooks, group = [], None
    for number, raw in enumerate(Path(path).read_text(encoding="utf-8").splitlines(), 1):
        line = raw.strip()
        if line == "# always":
            group = None
        elif line.startswith("# if "):
            group = line[len("# if "):].split()
        words = line.split("#", 1)[0].split()
        if not words:
            continue
        if len(words) > 2 or "." not in words[-1]:
            sys.exit(f"{path}:{number}: expected 'Class.method' or '<keys> Class.method', got {line!r}")
        keyed = None if words[0] == "*" else words[0].split("|")
        hooks.append((keyed if len(words) == 2 else group, words[-1]))
    return hooks


def registry_keys(apk):
    """The setting keys of the Lurk registry the settings patch wrote into the extension's dex, as a
    string constant; empty for an APK without one (the stock app)."""
    with zipfile.ZipFile(apk) as z:
        for name in z.namelist():
            if not re.fullmatch(r"classes\d*\.dex", name):
                continue
            data = z.read(name)
            start = data.find(REGISTRY)
            while start >= 0:
                end = data.index(b"\0", start)
                try:
                    # Dex strings are MUTF-8; the keys are ASCII, so a lossy decode is enough.
                    return {entry["key"] for entry in json.loads(data[start:end].decode("utf-8", "replace"))["settings"]}
                except (ValueError, KeyError, TypeError):
                    start = data.find(REGISTRY, end)
    return set()


def has_extension(apk):
    """Whether any dex file of the APK names a class of Lurk's extension. A few patches (Rename app, Clone app)
    only change the manifest and resources and bring neither the extension nor the settings."""
    with zipfile.ZipFile(apk) as z:
        return any(EXTENSION.encode() in z.read(name) for name in z.namelist() if re.fullmatch(r"classes\d*\.dex", name))


def check_expected(apk, path):
    hooks = listed_hooks(path)
    if not hooks:
        sys.exit(f"{path} lists no Class.method lines")
    keys = registry_keys(apk)
    if not keys:
        sys.exit(f"FAIL: no Lurk settings registry in {apk}: not an APK patched with Lurk's settings patch")
    with zipfile.ZipFile(apk) as z:
        files = set(z.namelist())

    def met(conditions):
        return conditions is None or any(
            c[len("asset:"):] in files if c.startswith("asset:") else c in keys
            for c in conditions if not c.startswith("optional:"))

    expected = list(dict.fromkeys(hook for conditions, hook in hooks if met(conditions)))
    counted, _ = calls(apk)
    print(f"{len(expected)} of the {len({hook for _, hook in hooks})} hooks in {Path(path).name} are expected "
          f"for the patches in {Path(apk).name}")
    missing = []
    for name in expected:
        cls, method = name.rsplit(".", 1)
        n = counted[(cls, method)]
        print(f"{n:4d}  {name}")
        if n == 0:
            missing.append(name)
    known = {hook for _, hook in hooks}
    unlisted = sorted(f"{cls}.{method}" for cls, method in counted if f"{cls}.{method}" not in known)
    for name in unlisted:
        cls, method = name.rsplit(".", 1)
        print(f"{counted[(cls, method)]:4d}  {name}  (not listed)")
    failures = []
    if missing:
        failures.append("never called from app code: " + ", ".join(missing))
    if unlisted:
        failures.append(f"called from app code but not in {Path(path).name} (add each under the setting "
                        "key of the patch that injects it): " + ", ".join(unlisted))
    if failures:
        sys.exit("FAIL: " + "\nFAIL: ".join(failures))
    print(f"PASS {len(expected)} extension methods are called from app code, and app code calls no extension "
          "method the list doesn't have")


def main():
    if len(sys.argv) < 3:
        sys.exit(__doc__)
    apk, names = sys.argv[1], sys.argv[2:]
    if names[0] == "--has-extension":
        sys.exit(0 if has_extension(apk) else 1)
    if names[0] == "--expected":
        if len(names) != 2:
            sys.exit(__doc__)
        check_expected(apk, names[1])
        return
    counted, declared = calls(apk)
    if names[0] == "--list":
        for cls in names[1:]:
            for method in sorted(declared.get(cls, ())):
                print(f"{counted[(cls, method)]:4d}  {cls}.{method}")
        return
    missing = []
    for name in names:
        cls, method = name.rsplit(".", 1)
        n = counted[(cls, method)]
        print(f"{n:4d}  {name}")
        if n == 0:
            missing.append(name)
    if missing:
        sys.exit("FAIL: never called from app code: " + ", ".join(missing))
    print(f"PASS {len(names)} extension methods are called from app code")


if __name__ == "__main__":
    main()

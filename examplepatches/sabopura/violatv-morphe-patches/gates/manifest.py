"""Gate G9 (R7): every change to the manifest is one the patches recorded, and nothing else changed.

The manifest of the original and the patched app are read with `aapt2 dump xmltree` and compared
element by element in document order. Each changed attribute must match an entry
"Manifest <tag>@<attribute>: <old> -> <new>" in the ledger the patches wrote into the app
(the string returned by Applied.json(), found in the patched dex), as many times as it occurs.
Each element a patch adds must be recorded as "Manifest +<tag>: <android:name>"; removed elements always fail.
A reference to a resource is compared by the resource's name (@mipmap/ic_launcher), which a patch knows.

Compare with the original passed through Morphe with no patch (patch.py --exclusive): merging the
splits drops the split markers from the manifest, which is Morphe's change, not a patch's.

usage: python -I gates/manifest.py <original.apk|.apkm> <patched.apk> <out-dir>
"""
import collections
import json
import os
import pathlib
import re
import struct
import subprocess
import sys
import zipfile

SDK = pathlib.Path(os.environ.get("ANDROID_HOME", pathlib.Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk"))
AAPT2 = SDK / "build-tools" / "37.0.0" / ("aapt2.exe" if os.name == "nt" else "aapt2")
ELEMENT = re.compile(r"^(\s*)E: (\S+)")
ATTRIBUTE = re.compile(r'^\s*A: (?:http://schemas\.android\.com/apk/res/android:)?([\w:]+)(?:\(0x[0-9a-f]+\))?=(.*)$')
RAW = re.compile(r'^"(.*)" \(Raw: ".*"\)$')
LEDGER_ENTRY = re.compile(r"^Manifest (\S+)@(\S+): (.*) -> (.*)$")
LEDGER_ADDITION = re.compile(r"^Manifest \+(\S+): (.*)$")


def elements(xmltree):
    """[(tag, depth, {attribute: value})] in document order."""
    found = []
    for line in xmltree.splitlines():
        element = ELEMENT.match(line)
        if element:
            found.append((element.group(2), len(element.group(1)), {}))
            continue
        attribute = ATTRIBUTE.match(line)
        if attribute and found:
            name = attribute.group(1)
            name = name if ":" in name or name == "package" else f"android:{name}"
            raw = RAW.match(attribute.group(2))
            found[-1][2][name] = raw.group(1) if raw else attribute.group(2)
    return found


def by_path(elements_in_order):
    """{path: (tag, attributes)}, a path naming each element by its tag and its place among same-tag siblings.
    Patches add elements at the end of their parent, so every original element keeps its path."""
    paths, stack, seen = {}, [], {}
    for tag, depth, attributes in elements_in_order:
        while stack and stack[-1][1] >= depth:
            stack.pop()
        parent = stack[-1][0] if stack else ()
        index = seen.get((parent, tag), 0)
        seen[(parent, tag)] = index + 1
        path = parent + ((tag, index),)
        paths[path] = (tag, attributes)
        stack.append((path, depth))
    return paths


def changes(original, patched):
    """(changed attributes as (tag, attribute, old, new), added elements as (tag, android:name),
    removed elements as text). An added element's own children are part of it, not separate additions."""
    before, after = by_path(original), by_path(patched)
    changed = []
    for path in before.keys() & after.keys():
        tag, old = before[path]
        _, new = after[path]
        for name in sorted(set(old) | set(new)):
            if old.get(name) != new.get(name):
                changed.append((tag, name, old.get(name), new.get(name)))
    added = [(after[p][0], after[p][1].get("android:name", "")) for p in sorted(after.keys() - before.keys())
             if p[:-1] in before or not p[:-1]]
    removed = [f"removed {before[p][0]} {before[p][1].get('android:name', '')}" for p in sorted(before.keys() - after.keys())
               if p[:-1] in after or not p[:-1]]
    return sorted(changed, key=str), added, removed


def manifest_tree(apk, out, label):
    path = pathlib.Path(apk)
    if path.suffix == ".apkm":
        base = out / f"{label}-base.apk"
        with zipfile.ZipFile(path) as z:
            base.write_bytes(z.read("base.apk"))
        path = base
    return subprocess.run([str(AAPT2), "dump", "xmltree", str(path), "--file", "AndroidManifest.xml"],
                          capture_output=True, text=True, check=True).stdout


def resource_names(apk, out, label):
    """Resource ids by name (0x7f110000 -> mipmap/ic_launcher) in [apk], so a patch can record a reference by name:
    its id is given only when the app is built."""
    path = pathlib.Path(apk)
    if path.suffix == ".apkm":
        path = out / f"{label}-base.apk"
    dump = subprocess.run([str(AAPT2), "dump", "resources", str(path)], capture_output=True, text=True, encoding="utf-8",
                          errors="replace", check=True).stdout
    return dict(re.findall(r"^\s*resource (0x[0-9a-f]{8}) (\S+)", dump, re.MULTILINE))


def named(value, names):
    """[value] with a reference to a resource id written as the resource's name ("@0x7f110000" -> "@mipmap/ic_launcher")."""
    match = re.fullmatch(r"@(0x[0-9a-f]{8})", value or "")
    return f"@{names[match.group(1)]}" if match and match.group(1) in names else value


def ledger(apk):
    """The ledger JSON the patches wrote into the app."""
    with zipfile.ZipFile(apk) as z:
        for name in z.namelist():
            if re.fullmatch(r"classes\d*\.dex", name):
                dex = z.read(name)
                start = dex.find(b'{"twitch":')
                if start >= 0:
                    return json.loads(dex[start:dex.index(b"\0", start)].decode("utf-8"))
    sys.exit("the patched app holds no ledger (Applied.json)")


def recorded(ledger_json):
    """(attribute changes as (tag, attribute, old, new), added elements as (tag, android:name)) the patches recorded."""
    changes, additions = [], []
    for items in ledger_json["applied"].values():
        for item in items:
            match = LEDGER_ENTRY.match(item)
            if match:
                changes.append(match.groups())
            added = LEDGER_ADDITION.match(item)
            if added:
                additions.append(added.groups())
    return changes, additions


def mismatch(actual, expected):
    """(in the manifest but not recorded, recorded but not in the manifest), counting repeats."""
    a, e = collections.Counter(actual), collections.Counter(expected)
    return sorted((a - e).elements()), sorted((e - a).elements())


def main(argv):
    if len(argv) != 4:
        sys.exit(__doc__)
    original, patched, out = argv[1], argv[2], pathlib.Path(argv[3])
    out.mkdir(parents=True, exist_ok=True)
    orig_els = elements(manifest_tree(original, out, "original"))
    patch_els = elements(manifest_tree(patched, out, "patched"))
    if not orig_els or not patch_els:
        print(f"G9: empty manifest ({len(orig_els)} original, {len(patch_els)} patched elements), so nothing was checked")
        return 2
    changed, added, removed = changes(orig_els, patch_els)
    before, after = resource_names(original, out, "original"), resource_names(patched, out, "patched")
    # A ledger entry is text: an attribute that wasn't there reads "None" in it, as it prints here.
    changed = [(tag, name, str(named(old, before)), str(named(new, after))) for tag, name, old, new in changed]
    recorded_changes, recorded_additions = recorded(ledger(patched))
    unrecorded, missing = mismatch(changed, recorded_changes)
    unrecorded_added, missing_added = mismatch(added, recorded_additions)
    print(f"changed attributes: {len(changed)}, added elements: {len(added)}, "
          f"recorded: {len(recorded_changes)} changes and {len(recorded_additions)} additions")
    for c in unrecorded:
        print(f"  NOT RECORDED {c[0]}@{c[1]}: {c[2]} -> {c[3]}")
    for c in missing:
        print(f"  RECORDED BUT NOT IN THE MANIFEST {c[0]}@{c[1]}: {c[2]} -> {c[3]}")
    for tag, name in unrecorded_added:
        print(f"  NOT RECORDED +{tag}: {name}")
    for tag, name in missing_added:
        print(f"  RECORDED BUT NOT IN THE MANIFEST +{tag}: {name}")
    for r in removed:
        print(f"  {r}")
    problems = len(unrecorded) + len(missing) + len(unrecorded_added) + len(missing_added) + len(removed)
    print("G9", "FAIL" if problems else "PASS", problems)
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))

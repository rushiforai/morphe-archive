"""Twitch's shapes that ViolaTV names in its code, checked on every Twitch version on this computer.

The extension reaches Twitch's screens and answers by name: resource names it looks up (getIdentifier), class names it
compares, GQL operation and type names, JSON keys, keys of Twitch's own settings, strings of the React Native bundle.
The targets (fpscan) check where the patches hook; nothing checked these names. This lists every string literal in the
extension and the patches, keeps those the newest Twitch has (as a resource name, a class, a dex string or a token
of the React Native bundle: the names ViolaTV takes from Twitch), and says on which versions each is missing.

A plain English word counts only as a resource name: in the dex or the bundle it is mostly text.
A name missing on a version is not a bug by itself: there the feature using it must do nothing (a lookup that
finds nothing), not do the wrong thing. assumptions.md judges each one; this tool gives the facts.

usage: python -I gates/shapes.py <apks-dir> <out-dir> [--newest <version>]
Writes <out-dir>/shapes.json and shapes.md. Each version's names are cached in <out-dir>/names/<version>.json.
"""
import argparse
import json
import os
import pathlib
import re
import struct
import subprocess
import sys
import zipfile

GATES = pathlib.Path(__file__).resolve().parent
ROOT = GATES.parent
sys.path.insert(0, str(GATES))
import localenv  # noqa: E402,F401  (this computer's folders, from gates/local.env)
import versions  # noqa: E402

SDK = pathlib.Path(os.environ.get("ANDROID_HOME", pathlib.Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk"))
AAPT2 = SDK / "build-tools" / "37.0.0" / ("aapt2.exe" if os.name == "nt" else "aapt2")
# The extension's names. The patches' own (fingerprints, method names) are checked where they are used: a target that
# misses leaves its feature out at patch time (fpscan, gate S3).
SOURCES = [ROOT / "extensions" / "extension" / "src" / "main" / "java"]
LITERAL = re.compile(r'"((?:[^"\\\n]|\\.)*)"')
# A name: letters, digits and the punctuation of resource, class, key and GQL names; at least 4 long.
NAME = re.compile(r"[A-Za-z_][\w.$/-]{3,}")
TOKEN = re.compile(rb"[A-Za-z_][\w.$-]{3,}")
RESOURCE = re.compile(r"^\s+resource 0x[0-9a-f]+ ([\w.-]+)/([\w.-]+)", re.M)
# Words every app has: matching them says nothing about Twitch.
COMMON = {"true", "false", "null", "auto", "name", "data", "text", "type", "value", "title", "error", "none", "default",
          "http", "https", "android", "string", "color", "drawable", "layout", "dimen", "style", "attr", "integer",
          "bool", "anim", "menu", "font", "raw", "xml", "mipmap", "plurals", "array", "interpolator", "animator", "transition"}


def literals(sources=SOURCES):
    """{literal: ["path:line", ...]} of every name-like string literal in [sources]' .java and .kt files."""
    found = {}
    for source in sources:
        for path in sorted(source.rglob("*")):
            if path.suffix not in (".java", ".kt"):
                continue
            for number, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
                stripped = line.lstrip()
                if stripped.startswith(("//", "*", "/*", "import ", "package ")):
                    continue
                for match in LITERAL.finditer(line):
                    value = match.group(1)
                    if NAME.fullmatch(value) and value.lower() not in COMMON and not value.startswith("io.github.sabopura"):
                        found.setdefault(value, []).append(f"{path.relative_to(ROOT).as_posix()}:{number}")
    return found


def dex_strings(dex):
    count, offset = struct.unpack_from("<II", dex, 0x38)
    for i in range(count):
        data = struct.unpack_from("<I", dex, offset + 4 * i)[0]
        while dex[data] & 0x80:  # the ULEB128 length
            data += 1
        data += 1
        yield dex[data:dex.index(b"\0", data)].decode("utf-8", "replace")


def names_of(apkm, cache):
    """The names one Twitch version has: {"resources": [...], "dex": [...], "bundle": [...]}, cached in [cache]."""
    if cache.exists():
        return {kind: set(values) for kind, values in json.loads(cache.read_text(encoding="utf-8")).items()}
    cache.parent.mkdir(parents=True, exist_ok=True)
    base = cache.with_suffix(".apk")
    with zipfile.ZipFile(apkm) as z:
        base.write_bytes(z.read("base.apk"))
    try:
        dump = subprocess.run([str(AAPT2), "dump", "resources", str(base)], capture_output=True, text=True,
                              encoding="utf-8", errors="replace").stdout
        resources = {f"{kind}/{name}" for kind, name in RESOURCE.findall(dump)}
        dex, bundle = set(), set()
        with zipfile.ZipFile(base) as z:
            for entry in z.namelist():
                if re.fullmatch(r"classes\d*\.dex", entry):
                    dex.update(dex_strings(z.read(entry)))
                elif entry == "assets/index.android.bundle":
                    bundle.update(t.decode("ascii", "replace") for t in TOKEN.findall(z.read(entry)))
    finally:
        base.unlink(missing_ok=True)
    names = {"resources": resources, "dex": dex, "bundle": bundle}
    cache.write_text(json.dumps({kind: sorted(values) for kind, values in names.items()}), encoding="utf-8")
    return names


def resource_index(names):
    """{name: types} of one version's resources, so a lookup by name is not a scan of 50 000 entries."""
    index = {}
    for entry in names["resources"]:
        kind, _, name = entry.partition("/")
        index.setdefault(name, set()).add(kind)
    return index


def check(found, apkms, out, newest):
    """{literal: {"kinds": [...], "at": [...], "missing": [versions]}} for each literal the newest Twitch has."""
    every = {versions.text(v): names_of(p, out / "names" / f"{versions.text(v)}.json") for v, p in sorted(apkms.items())}
    for names in every.values():
        names["index"] = resource_index(names)
    shapes = {}
    for literal, places in sorted(found.items()):
        where = present(literal, every[newest])
        if not where:
            continue
        missing = [v for v, names in every.items() if not present(literal, names)]
        shapes[literal] = {"kinds": where, "at": places, "missing": missing}
    return shapes, list(every)


def word(literal):
    """A plain English word ("pinned", "Save"): in Twitch's dex or bundle it is text, not a name ViolaTV relies on."""
    return re.fullmatch(r"[A-Z]?[a-z]+", literal) is not None


def present(literal, names):
    """Where [literal] is in one version's [names]: a resource name (any type), a class (dotted), a dex string, a bundle token."""
    found = []
    if literal in names["index"] or literal in names["resources"]:
        found.append("resource")
    if "." in literal and "L" + literal.replace(".", "/") + ";" in names["dex"]:
        found.append("class")
    if not word(literal) and literal in names["dex"]:
        found.append("dex")
    if not word(literal) and literal in names["bundle"]:
        found.append("bundle")
    return found


def table(shapes, every):
    rows = [f"Names ViolaTV takes from Twitch: {len(shapes)}; on every one of the {len(every)} versions: "
            f"{sum(1 for s in shapes.values() if not s['missing'])}.", "",
            "| name | in Twitch as | missing on | used at |", "|---|---|---|---|"]
    for literal, shape in sorted(shapes.items(), key=lambda kv: (-len(kv[1]["missing"]), kv[0])):
        if not shape["missing"]:
            continue
        missing = shape["missing"]
        said = ", ".join(missing) if len(missing) <= 6 else f"{len(missing)} versions, the newest {missing[-1]}"
        rows.append(f"| `{literal}` | {', '.join(shape['kinds'])} | {said} | {', '.join(shape['at'][:3])} |")
    return "\n".join(rows) + "\n"


# Validated version-specific cases across declared Twitch versions:
# - "lastUpdate" (Startup.java): ViolaTV's own violatv_startup preference key (32.5.0 added an unrelated dex string).
# - "subscribe_cta_text_color" (Nocturne.java): dropped by Twitch in 32.5.0; Nocturne.table skips absent colors while tinting 32.4.0.
KNOWN_DECLARED_MISSING = {
    "lastUpdate": frozenset({"32.4.0"}),
    "subscribe_cta_text_color": frozenset({"32.5.0"}),
}


def declared_missing(found, every, declared_versions):
    """Literals present in at least one declared Twitch version (the names ViolaTV takes from Twitch) that are missing
    in another declared version — catches silent breakages on Twitch updates beyond NamedViews."""
    missing_list = []
    declared_set = [v for v in declared_versions if v in every]
    for literal, places in sorted(found.items()):
        present_in = [v for v in declared_set if present(literal, every[v])]
        if not present_in:
            continue
        allowed = KNOWN_DECLARED_MISSING.get(literal, frozenset())
        absent_in = [v for v in declared_set if v not in present_in and v not in allowed]
        if absent_in:
            missing_list.append(f"{literal} (in {', '.join(present_in)}, missing on {', '.join(absent_in)}) at {', '.join(places[:3])}")
    return missing_list


def main(argv):
    parser = argparse.ArgumentParser()
    parser.add_argument("apks")
    parser.add_argument("out")
    parser.add_argument("--newest")
    parser.add_argument("--check", metavar="CORE_KT", help="fail if a Twitch shape present in one declared version is missing in another")
    a = parser.parse_args(argv[1:])
    apkms = versions.apkms(a.apks)
    if not apkms:
        print(f"shapes: no Twitch APKM in {a.apks}")
        return 2
    out = pathlib.Path(a.out)
    out.mkdir(parents=True, exist_ok=True)
    cache_root = pathlib.Path(os.environ.get("BUILD_TEMP", str(out))) / "violatv-shapes-cache"
    if a.check:
        import view_names
        declared = [versions.text(v) for v in view_names.supported(a.check)]
        if not declared:
            print(f"shapes: no supportedTwitch declared in {a.check}")
            return 2
        selected = {v: p for v, p in apkms.items() if versions.text(v) in declared}
        if len(selected) < len(declared):
            missing_v = sorted(set(declared) - {versions.text(v) for v in selected})
            print(f"shapes: missing APKM for declared version(s): {', '.join(missing_v)}")
            return 2
        every = {versions.text(v): names_of(p, cache_root / f"{versions.text(v)}.json") for v, p in sorted(selected.items())}
        for names in every.values():
            names["index"] = resource_index(names)
        found = literals()
        if not found:
            print("shapes: no extension string literals found")
            return 2
        problems = declared_missing(found, every, declared)
        for p in problems:
            print(f"  MISSING SHAPE {p}")
        print(f"SHAPES ({', '.join(declared)}): {'FAIL' if problems else 'PASS'} {len(problems)}")
        return 1 if problems else 0
    newest = a.newest or versions.text(max(apkms))
    shapes, every = check(literals(), apkms, out, newest)
    (out / "shapes.json").write_text(json.dumps(shapes, indent=1) + "\n", encoding="utf-8")
    (out / "shapes.md").write_text(table(shapes, every), encoding="utf-8")
    print(table(shapes, every).splitlines()[0])
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))

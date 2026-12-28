"""Hold every compatibility target to its three newest supported versions.

Usage: prune_versions.py [--check] [target ...]
       (default: every target in targets.json, plus every versions file marked keep-versions)

A target's supported versions are those in its `*_VERSIONS` block plus those with a
registered adapter (joplin-features has adapters only). Everything outside the
three highest is removed: from the block, and with its adapter `.bundle`/`.bdelta`, `.assets.zip`, `.properties`
and index entry. Prints `removed <target> <version>` for each version it drops.

A versions file that says `keep-versions: <n>` keeps <n> instead of three. Apps without a
compatibility target have no bump to trim them, so a run without targets also trims every
marked file under patches/ and private/. With `--check` nothing is written: it lists what
would be removed and exits 1, which the build uses to reject a list that holds too many.
"""
import json
import pathlib
import re
import sys

sys.dont_write_bytecode = True
sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
from add_version import KEEP_MARKER, keep  # noqa: E402

ROOT = pathlib.Path(__file__).resolve().parents[2]
BLOCK = re.compile(r"(_VERSIONS = listOf\(\n)(.*?)(\n\))", re.S)
VERSION = re.compile(r"[0-9]+(?:\.[0-9]+)*")


def sort_key(version):
    return tuple(int(part) for part in version.split("."))


def prune(name, target, check=False):
    versions_file = ROOT / target["versionsFile"] if target.get("versionsFile") else None
    adapters = ROOT / pathlib.Path(target["adapterPath"]).parent if target.get("adapterPath") else None
    if not versions_file and not adapters:
        return False
    supported = set()
    if versions_file:
        source = versions_file.read_text()
        block = BLOCK.search(source)
        supported |= set(re.findall(r'"([^"]+)"', block.group(2)))
    if adapters:
        # A registered adapter is a supported version too: it is built before the bump
        # that lists it, and joplin-features has no block at all.
        supported |= {p.stem for p in adapters.glob("*.properties") if VERSION.fullmatch(p.stem)}
    kept = sorted(supported, key=sort_key)[-keep(source if versions_file else ""):]
    removed = supported - set(kept)
    if check:
        for version in sorted(removed, key=sort_key):
            print(f"too many versions: {name} {version}")
        return bool(removed)

    if versions_file:
        body = "\n".join(f'    "{v}",' for v in kept)
        if body != block.group(2):
            versions_file.write_text(source[:block.start(2)] + body + source[block.end(2):])
    if adapters:
        for properties in adapters.glob("*.properties"):
            version = properties.stem
            if VERSION.fullmatch(version) and version not in kept:
                properties.unlink()
                (adapters / f"{version}.bundle").unlink(missing_ok=True)
                (adapters / f"{version}.bdelta").unlink(missing_ok=True)
                # Orca adapters carry an Expo asset overlay next to the bundle.
                (adapters / f"{version}.assets.zip").unlink(missing_ok=True)
        present = sorted((p.stem for p in adapters.glob("*.properties") if VERSION.fullmatch(p.stem)), key=sort_key)
        (adapters / "index.properties").write_text("versions=" + ",".join(present) + "\n")
    for version in sorted(removed, key=sort_key):
        print(f"removed {name} {version}")
    return bool(removed)


def marked_files():
    for folder in ("patches", "private"):
        for path in sorted((ROOT / folder).rglob("*.kt")):
            if "build" in path.relative_to(ROOT).parts:
                continue
            source = path.read_text()
            if KEEP_MARKER.search(source) and BLOCK.search(source):
                yield path


def main():
    args = sys.argv[1:]
    check = "--check" in args
    names = [arg for arg in args if arg != "--check"]
    targets = json.loads((ROOT / "scripts/compat/targets.json").read_text())
    found = False
    for name in names or targets:
        found |= prune(name, targets[name], check)
    if not names:
        covered = {(ROOT / t["versionsFile"]).resolve() for t in targets.values() if t.get("versionsFile")}
        for path in marked_files():
            if path.resolve() not in covered:
                name = re.search(r"(\w+)_VERSIONS = listOf", path.read_text()).group(1).lower()
                found |= prune(name, {"versionsFile": str(path.relative_to(ROOT))}, check)
    if check and found:
        raise SystemExit("Run scripts/compat/prune_versions.py to drop the older versions.")


if __name__ == "__main__":
    main()

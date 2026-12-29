"""Build the per-version adapter of a target that sets "adapterBuild" in targets.json.

Usage: adapter.py fetch <target> <tag> <source-dir>
           clone the app's release tag and install its dependencies
       adapter.py build <target> <version> <source-dir> <apk> <out-dir>
           run the target's build script and copy the version's adapter files to <out-dir>
       adapter.py place <target> <version> <dir>
           check the files a build left in <dir> and install them in the repository

`fetch` and `build` run the app's own install scripts and tooling, so the workflow gives that
job no token and only the files it needs. `place` runs in a job that can write to the
repository and therefore treats the files as data: fixed names, plain `key=value` metadata and
matching checksums. Whether the adapter fits the APK is decided by the compatibility smoke.
"""
import hashlib
import json
import pathlib
import re
import shutil
import subprocess
import sys

ROOT = pathlib.Path(__file__).resolve().parents[2]
SUFFIXES = (".properties", ".bdelta", ".assets.zip")
CHECKSUMS = {".bdelta": "deltaSha256", ".assets.zip": "assetsSha256"}
MAX_BYTES = 32 * 1024 * 1024
VERSION = re.compile(r"[0-9]+(?:\.[0-9]+)*")
PROPERTY = re.compile(r"[A-Za-z0-9]+=[A-Za-z0-9._:/+-]*")


def target(name):
    entry = json.loads((ROOT / "scripts/compat/targets.json").read_text())[name]
    if not entry.get("adapterBuild"):
        raise SystemExit(f"{name} has no adapterBuild entry in targets.json")
    return entry


def adapter_dir(entry):
    return (ROOT / entry["adapterPath"]).parent


def run(*args, cwd=ROOT):
    print("$", " ".join(map(str, args)), flush=True)
    subprocess.run([str(arg) for arg in args], cwd=cwd, check=True)


def package_manager(folder):
    """The command of the exact package manager version the app pins in package.json."""
    pinned = json.loads((folder / "package.json").read_text()).get("packageManager", "")
    match = re.fullmatch(r"(pnpm|bun)@([0-9][0-9A-Za-z.-]*)(\+.*)?", pinned)
    if match is None:
        raise SystemExit(f"Unsupported packageManager in {folder / 'package.json'}: {pinned!r}")
    return match.group(1), ["npx", "--yes", f"{match.group(1)}@{match.group(2)}"]


def fetch(name, tag, source):
    entry = target(name)
    source = pathlib.Path(source).resolve()
    run("git", "clone", "--quiet", "--depth", "1", "--branch", tag, f"https://github.com/{entry['repo']}.git", source)
    folder = source / entry["adapterBuild"]["installDir"]
    manager, command = package_manager(folder)
    # OpenBot's root install scripts only fetch Electron and git hooks for the desktop app.
    # Orca's generate the terminal sources the mobile bundle imports.
    run(*command, "install", "--frozen-lockfile", *(["--ignore-scripts"] if manager == "bun" else []), cwd=folder)


def build(name, version, source, apk, out):
    entry = target(name)
    run("node", entry["adapterBuild"]["script"], pathlib.Path(source).resolve(), pathlib.Path(apk).resolve())
    out = pathlib.Path(out)
    out.mkdir(parents=True, exist_ok=True)
    for suffix in SUFFIXES:
        shutil.copyfile(adapter_dir(entry) / f"{version}{suffix}", out / f"{version}{suffix}")


def place(name, version, folder):
    """Copies a checked adapter into the repository; returns the written paths."""
    entry = target(name)
    if VERSION.fullmatch(version) is None:
        raise SystemExit(f"Unexpected version: {version}")
    contents = {}
    for suffix in SUFFIXES:
        path = pathlib.Path(folder) / f"{version}{suffix}"
        if path.is_symlink() or not path.is_file():
            raise SystemExit(f"Adapter file is missing: {path.name}")
        if path.stat().st_size > MAX_BYTES:
            raise SystemExit(f"Adapter file is too large: {path.name}")
        contents[suffix] = path.read_bytes()
    lines = contents[".properties"].decode("ascii").splitlines()
    for line in lines:
        if PROPERTY.fullmatch(line) is None:
            raise SystemExit(f"Unexpected line in {version}.properties: {line[:80]!r}")
    properties = dict(line.split("=", 1) for line in lines)
    if properties.get("version") != version:
        raise SystemExit(f"{version}.properties belongs to version {properties.get('version')}")
    for suffix, key in CHECKSUMS.items():
        if hashlib.sha256(contents[suffix]).hexdigest() != properties.get(key):
            raise SystemExit(f"{version}{suffix} does not match {key}")
    destination = adapter_dir(entry)
    written = []
    for suffix, data in contents.items():
        path = destination / f"{version}{suffix}"
        path.write_bytes(data)
        written.append(str(path.relative_to(ROOT)))
    print(f"Placed {name} {version} adapter")
    return written


def main():
    commands = {"fetch": (fetch, 3), "build": (build, 5), "place": (place, 3)}
    if len(sys.argv) < 2 or sys.argv[1] not in commands:
        raise SystemExit(__doc__)
    command, count = commands[sys.argv[1]]
    args = sys.argv[2:]
    if len(args) != count:
        raise SystemExit(__doc__)
    try:
        command(*args)
    except subprocess.CalledProcessError as error:
        raise SystemExit(f"{sys.argv[1]} failed with exit code {error.returncode}")


if __name__ == "__main__":
    main()

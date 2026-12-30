#!/usr/bin/env python3
"""Checks that MicroG still answers under the names "GmsCore support" writes into patched apps.

MicroG 8.0 changed its package from app.revanced.android.gms to app.morphe.android.gms, and apps
patched for the old name could not find it. This reads the manifest of MicroG's newest release and
newest prerelease (only that file, not the whole APK) and compares it with microg-interface.json:
the package, and every action, permission and provider the patch rewrites and MicroG declares.
MicroGInterfaceTest checks the patch against the same file.

  check_microg.py                       newest stable release and prerelease; exit 1 on a difference
  check_microg.py --apk FILE            a local MicroG APK
  check_microg.py --apk FILE --write 8.0.0-dev.1    record its interface (see docs/microg.md)

A stable release older than the recorded version is reported, not failed: MicroG 8.0 came out as a
prerelease first. Exit 2: the check could not run.
"""
import argparse
import io
import json
import os
import re
import struct
import sys
import urllib.request
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
INTERFACE = Path(__file__).with_name("microg-interface.json")
PATCH = ROOT / "patches/src/main/kotlin/app/template/patches/shared/misc/gms/GmsCoreSupportPatch.kt"
RELEASES = "https://api.github.com/repos/MorpheApp/MicroG-RE/releases?per_page=30"
KINDS = ("actions", "permissions", "authorities")


class RemoteFile(io.RawIOBase):
    """A file on a server that answers range requests, so zipfile reads only what it needs."""

    def __init__(self, url, size):
        self.url, self.size, self.at = url, size, 0

    def seekable(self):
        return True

    def readable(self):
        return True

    def tell(self):
        return self.at

    def seek(self, offset, whence=io.SEEK_SET):
        self.at = offset + {io.SEEK_SET: 0, io.SEEK_CUR: self.at, io.SEEK_END: self.size}[whence]
        return self.at

    def readinto(self, buffer):
        end = min(self.at + len(buffer), self.size)
        if end <= self.at:
            return 0
        request = urllib.request.Request(self.url, headers={"Range": f"bytes={self.at}-{end - 1}"})
        with urllib.request.urlopen(request, timeout=60) as response:
            if response.status != 206:
                raise OSError(f"no range support (HTTP {response.status})")
            data = response.read()
        buffer[: len(data)] = data
        self.at += len(data)
        return len(data)


def manifest_strings(data):
    """Every string of a binary AndroidManifest.xml (the string pool that follows its header)."""
    kind, header, _ = struct.unpack_from("<HHI", data, 8)
    if kind != 0x0001:
        raise ValueError("not a binary manifest")
    count, _, flags, start, _ = struct.unpack_from("<5I", data, 16)
    strings = set()
    for offset in struct.unpack_from(f"<{count}I", data, 8 + header):
        at = 8 + start + offset
        if flags & 0x100:  # UTF-8: the length in characters, then in bytes
            at += 2 if data[at] & 0x80 else 1
            length = data[at]
            at += 1
            if length & 0x80:
                length = (length & 0x7F) << 8 | data[at]
                at += 1
            strings.add(data[at : at + length].decode("utf-8", "replace"))
        else:
            length = struct.unpack_from("<H", data, at)[0]
            at += 2
            if length & 0x8000:
                length = (length & 0x7FFF) << 16 | struct.unpack_from("<H", data, at)[0]
                at += 2
            strings.add(data[at : at + 2 * length].decode("utf-16-le", "replace"))
    return strings


def read_manifest(file):
    with zipfile.ZipFile(file) as apk:
        return manifest_strings(apk.read("AndroidManifest.xml"))


def patch_names(source):
    """The Google names the patch rewrites, from the tables in GmsCoreConstants."""
    tables = source[source.index("object GmsCoreConstants") :]
    names = {}
    for kind, table in zip(KINDS, ("ACTIONS", "PERMISSIONS", "AUTHORITIES")):
        block = re.search(rf"val {table} = setOf\((.*?)\n    \)", tables, re.S).group(1)
        names[kind] = set(re.findall(r'^\s*"([^"]+)"', block, re.M))
    return names


def interface_of(strings, version, vendor, names):
    """What MicroG declares of the names the patch rewrites, under Google's names."""
    return {
        "version": version,
        "vendor": vendor,
        **{kind: sorted(n for n in names[kind] if n.replace("com.google", vendor) in strings) for kind in KINDS},
    }


def differences(strings, interface):
    vendor = interface["vendor"]
    package = f"{vendor}.android.gms"
    if package not in strings:
        others = sorted(s for s in strings if re.fullmatch(r"[a-z]+(\.[a-z]+)*\.android\.gms", s) and s != "com.google.android.gms")
        return [f"MicroG is no longer {package}; its manifest names {', '.join(others) or 'no other MicroG package'}"]
    return [
        f"{kind}: {name.replace('com.google', vendor)} is gone"
        for kind in KINDS
        for name in interface[kind]
        if name.replace("com.google", vendor) not in strings
    ]


def version_key(version):
    """8.0.0-dev.1 < 8.0.0-dev.2 < 8.0.0"""
    main, _, dev = version.removeprefix("v").partition("-dev.")
    return tuple(int(x) for x in main.split(".")), int(dev) if dev else sys.maxsize


def newest_releases():
    request = urllib.request.Request(RELEASES, headers={"Accept": "application/vnd.github+json"})
    if token := os.environ.get("GH_TOKEN"):
        request.add_header("Authorization", f"Bearer {token}")
    with urllib.request.urlopen(request, timeout=60) as response:
        releases = [r for r in json.load(response) if not r["draft"]]
    chosen = {}
    for release in releases:
        chosen.setdefault("prerelease" if release["prerelease"] else "stable", release)
    if not chosen:
        raise ValueError("no MicroG release found")
    for channel, release in chosen.items():
        assets = [a for a in release["assets"] if a["name"].endswith(".apk")]
        if not assets:
            raise ValueError(f"{release['tag_name']} has no APK")
        yield channel, release["tag_name"], min(assets, key=lambda a: a["size"])


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--apk", type=Path)
    parser.add_argument("--write", metavar="VERSION", help="record the interface of --apk as this MicroG version")
    args = parser.parse_args()

    if args.write:
        source = PATCH.read_text(encoding="utf-8")
        vendor = re.search(r'GMS_CORE_VENDOR_GROUP_ID = "([^"]+)"', source).group(1)
        strings = read_manifest(args.apk)
        if f"{vendor}.android.gms" not in strings:
            parser.error(f"{args.apk} is not {vendor}.android.gms")
        interface = interface_of(strings, args.write, vendor, patch_names(source))
        INTERFACE.write_text(json.dumps(interface, indent=2) + "\n", encoding="utf-8", newline="\n")
        print(f"recorded MicroG {args.write}: " + ", ".join(f"{len(interface[k])} {k}" for k in KINDS))
        return 0

    interface = json.loads(INTERFACE.read_text(encoding="utf-8"))
    if args.apk:
        found = [("local", str(args.apk), read_manifest(args.apk))]
    else:
        found = [
            (channel, tag, read_manifest(io.BufferedReader(RemoteFile(asset["browser_download_url"], asset["size"]), 1 << 18)))
            for channel, tag, asset in newest_releases()
        ]
    failed = False
    for channel, version, strings in found:
        problems = differences(strings, interface)
        old = channel != "local" and version_key(version) < version_key(interface["version"])
        failed |= bool(problems) and not old
        print(f"{channel} {version}: " + ("OK" if not problems else "older than " + interface["version"] if old else "DIFFERENT"))
        for problem in problems[:20]:
            print(f"  {problem}")
    return 1 if failed else 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except (OSError, ValueError, KeyError, AttributeError, zipfile.BadZipFile, struct.error) as error:
        print(f"check could not run: {error}", file=sys.stderr)
        sys.exit(2)

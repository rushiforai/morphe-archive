#!/usr/bin/env python3

import os
import re
import sys
import urllib.request
from pathlib import Path

SOURCES = Path("patches/src/main/kotlin")
USER_AGENT = "Mozilla/5.0 (X11; Linux x86_64; rv:140.0) Gecko/20100101 Firefox/140.0"

# Headers and protobuf field path as used by EFF's apkeep (apk-pure source).
APKPURE_URL = "https://api.pureapk.com/m/v3/cms/app_version?hl=en-US&package_name={}"
APKPURE_HEADERS = {
    "x-cv": "3172501",
    "x-sv": "29",
    "x-gp": "1",
    "x-abis": "arm64-v8a,armeabi-v7a,armeabi,x86,x86_64",
}
APKPURE_VERSION_PATH = (1, 7, 2, 3, 2, 6)

COMPATIBILITY = re.compile(
    r'Compatibility\(\s*name = "(?P<name>[^"]+)",\s*packageName = "(?P<package>[^"]+)",(?P<body>.*?)\n\)',
    re.DOTALL,
)
PINNED_TARGET = re.compile(r'AppTarget\(version = "(?P<version>[^"]+)"')
VERSION = re.compile(r"\d+(\.\d+)+\S*")


def fetch(url, headers=None):
    request = urllib.request.Request(url, headers={"User-Agent": USER_AGENT, **(headers or {})})
    with urllib.request.urlopen(request, timeout=30) as response:
        return response.read()


def play_version(package):
    html = fetch(f"https://play.google.com/store/apps/details?id={package}&hl=en&gl=DE").decode()
    # Missing when Play shows "Varies with device".
    match = re.search(r'\[\[\["(?P<version>[^"]+)"\]\],\[\[\[\d+', html)
    return match["version"] if match else None


def varint(data, index):
    result = shift = 0
    while True:
        byte = data[index]
        index += 1
        result |= (byte & 0x7F) << shift
        shift += 7
        if byte < 0x80:
            return result, index


def protobuf_strings(data, path):
    if not path:
        yield data
        return
    index = 0
    while index < len(data):
        key, index = varint(data, index)
        field, wire_type = key >> 3, key & 7
        if wire_type == 0:
            _, index = varint(data, index)
        elif wire_type == 1:
            index += 8
        elif wire_type == 5:
            index += 4
        elif wire_type == 2:
            length, index = varint(data, index)
            value = data[index:index + length]
            index += length
            if field == path[0]:
                yield from protobuf_strings(value, path[1:])
        else:
            raise ValueError(f"Unsupported wire type {wire_type}")


def apkpure_version(package):
    data = fetch(APKPURE_URL.format(package), APKPURE_HEADERS)
    versions = [value.decode() for value in protobuf_strings(data, APKPURE_VERSION_PATH)]
    versions = [version for version in versions if VERSION.fullmatch(version)]
    return max(versions, key=version_key) if versions else None


def version_key(version):
    return tuple(int(part) for part in re.findall(r"\d+", version))


def latest_version(package):
    for source in (play_version, apkpure_version):
        try:
            version = source(package)
        except Exception as error:
            print(f"::warning::{source.__name__} failed for {package}: {error}")
            continue
        if version and VERSION.fullmatch(version):
            return version
    return None


def main():
    bumped = []
    for path in sorted(SOURCES.rglob("*.kt")):
        text = path.read_bytes().decode("utf-8")
        updated = text
        for compatibility in COMPATIBILITY.finditer(text):
            name, package = compatibility["name"], compatibility["package"]
            if package.startswith("com.example."):
                continue
            pinned = PINNED_TARGET.search(compatibility["body"])
            if not pinned:
                continue
            current = pinned["version"]
            latest = latest_version(package)
            if not latest:
                print(f"::warning::No version found for {name} ({package})")
                continue
            print(f"{name}: {current} -> {latest}")
            if version_key(latest) <= version_key(current):
                continue
            block = compatibility.group(0)
            updated = updated.replace(block, block.replace(pinned.group(0), f'AppTarget(version = "{latest}"', 1), 1)
            bumped.append(f"{name} {latest}")
        if updated != text:
            path.write_bytes(updated.encode("utf-8"))

    if not bumped:
        print("All apps are up to date.")
        return

    names = bumped[0] if len(bumped) == 1 else ", ".join(bumped[:-1]) + " and " + bumped[-1]
    message = f"bump: {names}"
    print(message)
    if "GITHUB_OUTPUT" in os.environ:
        with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as output:
            output.write(f"message={message}\n")


if __name__ == "__main__":
    sys.exit(main())

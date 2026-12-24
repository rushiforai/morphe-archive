"""Compare the original and patched APKs with Android SDK aapt2 on PATH."""

import argparse
import hashlib
import re
import subprocess
import zipfile
from pathlib import Path

ORIGINAL = "com.mt.mtxx.mtxx"
CLONE = ORIGINAL + ".clone"


def xml_elements(apk, path="AndroidManifest.xml"):
    dump = subprocess.run(
        ["aapt2", "dump", "xmltree", "--file", path, str(apk)],
        check=True, capture_output=True, encoding="utf-8", errors="replace"
    )
    elements = []
    for line in dump.stdout.splitlines():
        node = re.match(r"\s*E: ([\w-]+)", line)
        if node:
            elements.append((node[1], {}))
        attr = re.match(r'\s*A: (?:http://schemas.android.com/apk/res/)?([\w:]+)(?:\(0x\w+\))?=(.*)', line)
        if attr:
            elements[-1][1][attr[1]] = attr[2].split(" (Raw:")[0].strip('"')
    return elements


def require(condition, message):
    if not condition:
        raise ValueError(message)


def inspect_manifest(stock, patched):
    require(stock[0][1]["package"] == ORIGINAL, "Wrong input package")
    require(patched[0][1]["package"] == CLONE, "Wrong output package")
    require(stock[0][1]["android:versionName"] == "12.5.0", "Wrong input version")
    require(len(stock) == len(patched), "Manifest element count changed")
    permissions = {a["android:name"] for tag, a in stock if tag == "permission"}
    authorities = {
        name for tag, attrs in stock if tag == "provider" and "android:name" in attrs
        for name in attrs["android:authorities"].split(";")
    }
    require(len(permissions) == 9 and len(authorities) == 34, "Unexpected input manifest")
    for (tag, before), (new_tag, after) in zip(stock, patched):
        require(tag == new_tag, "Manifest element changed")
        expected = before.copy()
        if tag == "manifest":
            expected["package"] = CLONE
        if tag == "application" or (
            tag == "activity-alias" and before.get("android:targetActivity") == ORIGINAL + ".MainActivity"
        ):
            expected["android:label"] = "Meitu Clone"
        if tag == "provider" and "android:name" in before:
            expected["android:authorities"] = ";".join(
                name.replace(ORIGINAL + ".", CLONE + ".", 1)
                if name.startswith(ORIGINAL + ".") else name + ".clone"
                for name in before["android:authorities"].split(";")
            )
        for key, value in before.items():
            if value in permissions or (tag == "meta-data" and value in authorities):
                expected[key] = value.replace(ORIGINAL + ".", CLONE + ".", 1)
        require(after == expected, f"Unexpected change in {tag} {before.get('android:name', '')}")
    print("Verified 34 authorities, 9 custom permissions, launcher labels and all other manifest attributes")


def inspect_authenticator(original, clone):
    path = "r/D5r.xml"
    stock = xml_elements(original, path)
    require(len(stock) == 1 and stock[0][0] == "account-authenticator", "Unexpected authenticator XML")
    attrs = stock[0][1]
    require(attrs.get("android:accountType") == ORIGINAL, "Unexpected original account type")
    expected = {**attrs, "android:accountType": CLONE}
    require(xml_elements(clone, path) == [("account-authenticator", expected)],
            "The clone must have a separate Android account type")
    print("Verified independent Android account type")


def payload(apk):
    with zipfile.ZipFile(apk) as archive:
        return {
            name: hashlib.sha256(archive.read(name)).digest()
            for name in archive.namelist()
            if re.fullmatch(r"classes\d*\.dex", name) or name.startswith("lib/")
        }


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("original", type=Path)
    parser.add_argument("clone", type=Path)
    args = parser.parse_args()
    inspect_manifest(xml_elements(args.original), xml_elements(args.clone))
    inspect_authenticator(args.original, args.clone)
    original = payload(args.original)
    require(sum(name.endswith(".dex") for name in original) == 15, "Unexpected DEX count")
    require(original == payload(args.clone), "DEX or native library changed")
    print(f"Verified {len(original)} unchanged DEX and native library files")

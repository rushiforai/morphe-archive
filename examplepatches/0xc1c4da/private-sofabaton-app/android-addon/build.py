"""Compile the add-on in isolation; never dex the framework or any app stubs."""
import os
from pathlib import Path
import re
import struct
import subprocess
import sys
import tempfile
from xml.etree import ElementTree
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED, ZIP_STORED

ROOT = Path("android-addon")
OUT = Path("out/addon")
ANDROID = os.environ["X2_ANDROID_JAR"]
NS = "Lorg/local/x2/"


def run(*args):
    subprocess.run(args, check=True)


def compile_module(test):
    OUT.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(dir=OUT) as tmp:
        classes = Path(tmp) / "classes"
        classes.mkdir()
        sources = sorted((ROOT / "src").rglob("*.java"))
        tests = sorted((ROOT / "test").rglob("*.java")) if test else []
        run("javac", "--release", "8", "-Xlint:-options", "-encoding", "UTF-8", "-cp", ANDROID,
            "-d", classes, *sources, *tests)
        if test:
            for path in tests:
                if path.name.endswith("Test.java"):
                    name = ".".join(path.relative_to(ROOT / "test").with_suffix("").parts)
                    print(name, flush=True)
                    run("java", "-ea", "-cp", str(classes) + os.pathsep + ANDROID, name)
            return
        run("java", "-cp", os.environ["X2_D8_JAR"], "com.android.tools.r8.D8",
            "--release", "--min-api", "26", "--lib", ANDROID, "--output", tmp,
            *sorted(classes.rglob("*.class")))
        if len(list(Path(tmp).glob("*.dex"))) != 1:
            raise SystemExit("Expected exactly one add-on DEX")
        (Path(tmp) / "classes.dex").replace(OUT / "classes5.dex")


def descriptors(dex):
    # DEX header: string_ids, type_ids, then class_defs. Only decode descriptors.
    def u32(offset):
        return struct.unpack_from("<I", dex, offset)[0]
    for i in range(u32(96)):
        type_id = u32(u32(100) + i * 32)
        string_id = u32(u32(68) + type_id * 4)
        pos = u32(u32(60) + string_id * 4)
        while dex[pos] & 128:
            pos += 1
        yield dex[pos + 1:dex.index(b"\0", pos + 1)].decode("utf-8", errors="surrogatepass")


def package(apk, path):
    # apktool emits unaligned local entries. Rebuild both ZIP directories together
    # so their flags agree; D935 carries the Android alignment and zero padding.
    with tempfile.TemporaryDirectory(dir=OUT) as tmp:
        rebuilt = Path(tmp) / "aligned.apk"
        with ZipFile(rebuilt, "w") as out:
            # ZipInfo defaults to a fixed 1980 timestamp. Do not inherit apktool
            # timestamps, file modes, traversal order or the D8 output mtime.
            for original in sorted(apk.infolist(), key=lambda item: item.filename):
                entry = ZipInfo(original.filename)
                entry.compress_type = original.compress_type
                if entry.filename.startswith("lib/") and entry.filename.endswith(".so"):
                    align = 16384
                elif entry.filename == "resources.arsc" or entry.compress_type == ZIP_STORED:
                    align = 4
                else:
                    align = 1
                if align > 1:
                    entry.compress_type = ZIP_STORED
                    offset = out.fp.tell() + 30 + len(entry.filename.encode("utf-8"))
                    pad = -(offset+6) % align
                    if pad < 2:  # Info-ZIP rejects D935 fields shorter than four bytes.
                        pad += align
                    entry.extra = struct.pack("<HHH", 0xd935, pad+2, align) + bytes(pad)
                out.writestr(entry, apk.read(original))
            out.writestr(ZipInfo("classes5.dex"), (OUT / "classes5.dex").read_bytes(), ZIP_DEFLATED)
        rebuilt.replace(path)


def apk_check(path, inject):
    with ZipFile(path) as apk:
        names = apk.namelist()
        expected = ["classes.dex"] + [f"classes{i}.dex" for i in range(2, 5 if inject else 6)]
        if sorted(n for n in names if re.fullmatch(r"classes\d*\.dex", n)) != expected:
            raise SystemExit("Unexpected APK DEX layout")
        if len(names) != len(set(names)) or apk.testzip():
            raise SystemExit("Duplicate or corrupt APK entries")
        if inject:
            package(apk, path)
            return
        for entry in apk.infolist():
            native = entry.filename.startswith("lib/") and entry.filename.endswith(".so")
            if native or entry.filename == "resources.arsc":
                apk.fp.seek(entry.header_offset + 26)
                size = sum(struct.unpack("<HH", apk.fp.read(4)))
                if entry.compress_type != ZIP_STORED or (entry.header_offset + 30 + size) % (16384 if native else 4):
                    raise SystemExit(f"Bad storage or alignment: {entry.filename}")
        seen = set()
        for name in expected:
            data = apk.read(name)
            for cls in descriptors(data):
                if cls in seen or (name == "classes5.dex" and not cls.startswith(NS)):
                    raise SystemExit(f"Duplicate or unexpected class: {cls}")
                seen.add(cls)
        for cls in ["FeaturePolicy", "PreferencesActivity", "BackupActivity", "StockHub", "HubPort",
                    "StockHub$Sets", "StockHub$Call", "StockHub$Pages", "Catalogue", "X2Frames"]:
            if NS + cls + ";" not in seen:
                raise SystemExit(f"Missing {cls}")
    if subprocess.check_output(["aapt2", "dump", "packagename", path], text=True).strip() != "www.romateck.com.u1":
        raise SystemExit("Wrong APK package")
    resources = subprocess.check_output(["aapt2", "dump", "resources", path], text=True)
    ids = {key: value for value, key in re.findall(r"resource (0x[0-9a-f]+) (\S+)", resources)}
    values = Path(os.environ.get("X2_STAGE", ".")) / "decoded/res/values"
    for xml in values.glob("x2_*.xml"):
        for node in ElementTree.parse(xml).findall("string"):
            key = "string/" + node.attrib["name"]
            if key not in ids:
                raise SystemExit("Missing packaged resource: " + key)
    for node in ElementTree.parse(values / "public.xml").findall("public"):
        key = node.attrib["type"] + "/" + node.attrib["name"]
        if ids.get(key) != node.attrib["id"]:
            raise SystemExit("Changed stock resource ID: " + key)
    manifest = subprocess.check_output(["aapt2", "dump", "xmltree", path, "--file", "AndroidManifest.xml"], text=True)
    for cls in ["PreferencesActivity", "BackupActivity"]:
        if not re.search(r'="org\.local\.x2\.' + cls + r'"[^\n]*\n\s+A: [^\n]*:exported\(\w+\)=false', manifest):
            raise SystemExit("Missing or exported activity: " + cls)
    print(f"Verified five DEX files, {len(seen)} unique classes, native alignment and resources")


if __name__ == "__main__":
    cmd = sys.argv[1]
    if cmd in ("compile", "test"):
        compile_module(cmd == "test")
    elif cmd in ("verify", "inject"):
        apk_check(sys.argv[2], cmd == "inject")
    else:
        raise SystemExit("Expected compile, test, verify or inject")

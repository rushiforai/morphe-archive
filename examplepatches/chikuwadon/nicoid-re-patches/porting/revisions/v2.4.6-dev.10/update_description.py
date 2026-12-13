"""Refresh the patch card in an audited v2.4.7 bundle."""
import json
import re
import sys
from pathlib import Path
from runpy import run_path
from subprocess import run
from tempfile import TemporaryDirectory
from zipfile import ZipFile

HERE = Path(__file__).resolve().parent
HOST_CLASS = "app/nicoid/patches/NicoidModPatchKt.class"
OLD = ("Morphe patch for nicoid. Supports the current NicoNico video service, "
       "dark mode, and Android 16, with additional feature improvements.")


def main(bundle, tools):
    repository = HERE.parents[2]
    metadata = json.loads((repository / "patches-list.json").read_text())
    description, = [patch["description"] for patch in metadata["patches"]
                    if patch["name"] == "nicoid Re"]
    source = repository / "patches/src/main/kotlin/app/nicoid/patches/NicoidModPatch.kt"
    if f'description = "{description}"' not in source.read_text():
        raise ValueError("Patch descriptions differ")
    if not re.fullmatch(r"[A-Za-z0-9 .,]+", description) or description == OLD:
        raise ValueError("Unexpected description")

    builder = run_path(str(HERE / "build.py"))
    classpath = builder["prior"]["build"].__globals__["classpath"](tools)

    with TemporaryDirectory(dir=bundle.parent) as directory:
        work = Path(directory)
        smali = work / "smali"
        dex = work / "classes.dex"
        output = work / bundle.name
        with ZipFile(bundle) as original:
            if b"Version: 2.4.7\r\n" not in original.read("META-INF/MANIFEST.MF"):
                raise ValueError("Unexpected MPP version")
            dex.write_bytes(original.read("classes.dex"))
            run(["java", "-cp", classpath, "org.jf.baksmali.Main",
                 "d", "-a", "28", "-o", str(smali), str(dex)], check=True)
            patch = smali / HOST_CLASS.replace(".class", ".smali")
            body = patch.read_text()
            if body.count(f'"{OLD}"') != 1:
                raise ValueError("Unexpected Android patch description")
            patch.write_text(body.replace(f'"{OLD}"', f'"{description}"'))
            run(["java", "-cp", classpath, "org.jf.smali.Main",
                 "a", "-a", "28", "-o", str(dex), str(smali)], check=True)
            # Ensure reassembly preserved the complete disassembled instruction set.
            verified = work / "verified"
            run(["java", "-cp", classpath, "org.jf.baksmali.Main",
                 "d", "-a", "28", "-o", str(verified), str(dex)], check=True)
            def inventory(root):
                return {p.relative_to(root): p.read_bytes() for p in root.rglob("*.smali")}
            if inventory(smali) != inventory(verified):
                raise ValueError("Android patch instructions changed during reassembly")

            old = OLD.encode("ascii")
            new = description.encode("ascii")
            old_constant = b"\x01" + len(old).to_bytes(2, "big") + old
            new_constant = b"\x01" + len(new).to_bytes(2, "big") + new
            host = original.read(HOST_CLASS)
            if host.count(old_constant) != 1:
                raise ValueError("Unexpected JVM patch description")
            replacements = {"classes.dex": dex.read_bytes(),
                            HOST_CLASS: host.replace(old_constant, new_constant)}
            with ZipFile(output, "w") as updated:
                for entry in original.infolist():
                    data = replacements.get(entry.filename)
                    updated.writestr(entry, original.read(entry) if data is None else data)
        output.replace(bundle)


if __name__ == "__main__":
    main(*(Path(arg).resolve() for arg in sys.argv[1:]))

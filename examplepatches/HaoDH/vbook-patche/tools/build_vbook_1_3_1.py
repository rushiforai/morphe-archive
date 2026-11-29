"""Reproduce/verify the inspected ARM64 vBook 1.3.1 local build; no signing keys."""
from pathlib import Path
import base64
import hashlib
import json
import re
import sys
import zipfile

VERSION = "1.3.1"
SOURCE_SHA512 = "nDgQjgPG+L1N1u4cacAAzFm0+j8Q6IKSqdCCx3eI9h+f1dAJE/uktvvnJszieAZqM0XE84pof52Um7AH7Aw+Lw=="
TYPES = ("y2k", "b1k", "c0e")


def check_source(apk):
    assert base64.b64encode(hashlib.sha512(apk.read_bytes()).digest()).decode() == SOURCE_SHA512, "Unexpected original APK"


def patch(decoded):
    replacements = []
    for name in TYPES[:2]:
        path = decoded / "smali" / (name + ".smali")
        before = path.read_text(encoding="utf-8")
        ctor = re.search(r"\.method public constructor <init>\((.*?)\)V.*?\.end method", before, re.S)
        assert ctor and ctor[1].startswith("Z" if name == "y2k" else "Ljava/lang/String;"), name
        old = f"    iput-boolean p6, p0, L{name};->f:Z"
        assert ctor[0].count(old) == 1 and before.count(old) == 1, name
        assert "    const/4 p6, 0x1\n\n" + old not in before, "Already patched"
        replacements.append((path, before.replace(old, "    const/4 p6, 0x1\n\n" + old)))
    path = decoded / "smali" / "c0e.smali"
    before = path.read_text(encoding="utf-8")
    method = re.search(r"\.method public final invokeSuspend\(Ljava/lang/Object;\)Ljava/lang/Object;.*?\.end method", before, re.S)
    assert method and "iget-boolean v0, v0, Lb1k;->f:Z" in method[0]
    assert method[0].count("    const/4 p1, 0x0") == 1 and before.count("    const/4 p1, 0x0") == 1
    replacements.append((path, before.replace("    const/4 p1, 0x0", "    const/4 p1, 0x1")))
    for path, after in replacements:
        path.write_text(after, encoding="utf-8")
    print("Patched 3 structurally checked classes: UserState, account model, combined local fallback")


def signing_entry(name):
    return name == "stamp-cert-sha256" or name.startswith("META-INF/") and (
        name.endswith((".RSA", ".DSA", ".EC", ".SF")) or name == "META-INF/MANIFEST.MF"
    )


def repack(original, rebuilt, output):
    assert output.resolve() not in {original.resolve(), rebuilt.resolve()}, "Output must not overwrite either input"
    check_source(original)
    output.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(original) as source, zipfile.ZipFile(rebuilt) as build, zipfile.ZipFile(output, "w") as result:
        assert build.testzip() is None
        for info in source.infolist():
            if not signing_entry(info.filename):
                result.writestr(info, build.read("classes.dex") if info.filename == "classes.dex" else source.read(info.filename))
    print("Repacked only classes.dex; sign and align the output with the existing local key")


def verify(original, signed, decoded, report, expected=None):
    assert report.resolve() not in {original.resolve(), signed.resolve()}, "Report must not overwrite an APK"
    check_source(original)
    with zipfile.ZipFile(original) as source, zipfile.ZipFile(signed) as output:
        assert output.testzip() is None
        original_names = {n for n in source.namelist() if not n.endswith("/") and not signing_entry(n)}
        output_names = {n for n in output.namelist() if not n.endswith("/") and not signing_entry(n)}
        assert original_names == output_names, "Unexpected added/removed entries"
        changed = sorted(n for n in original_names if source.read(n) != output.read(n))
        assert changed == ["classes.dex"], changed
        abis = sorted({n.split("/")[1] for n in original_names if n.startswith("lib/")})
        assert abis == ["arm64-v8a"], abis
    for name in TYPES[:2]:
        text = (decoded / "smali" / (name + ".smali")).read_text(encoding="utf-8")
        assert re.search(r"const/4 p6, 0x1\s+iput-boolean p6, p0, L" + name + r";->f:Z", text), name
    text = (decoded / "smali" / "c0e.smali").read_text(encoding="utf-8")
    method = re.search(r"\.method public final invokeSuspend.*?\.end method", text, re.S)[0]
    assert method.count("const/4 p1, 0x1") == 2 and "const/4 p1, 0x0" not in method
    verified_classes = None
    if expected is not None:
        def normalized(path):
            # DEX assembly may omit explicit static zero/null initializers; both forms have identical VM defaults.
            return re.sub(r"(?m)^(\.field [^\n]*\bstatic\b[^\n]*?) = (?:false|null|0x0t)$", r"\1", path.read_text(encoding="utf-8"))
        intended = {p.relative_to(expected / "smali"): p for p in (expected / "smali").rglob("*.smali")}
        compiled = {p.relative_to(decoded / "smali"): p for p in (decoded / "smali").rglob("*.smali")}
        assert intended.keys() == compiled.keys(), "Main DEX class inventory changed"
        changed_classes = [str(k) for k in intended if normalized(intended[k]) != normalized(compiled[k])]
        assert not changed_classes, changed_classes
        verified_classes = len(intended)
    data = {"version": VERSION, "versionCode": 33, "abi": abis[0], "changedEntries": changed,
            "originalSha512": SOURCE_SHA512, "apkSha256": hashlib.sha256(signed.read_bytes()).hexdigest(),
            "apkBytes": signed.stat().st_size, "compiledPremiumClasses": list(TYPES),
            "verifiedMainDexClasses": verified_classes,
            "signatureAndAlignment": "Verify separately with apksigner/uber-apk-signer", "deviceTested": False}
    report.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(data, indent=2))


if __name__ == "__main__":
    command, *args = sys.argv[1:]
    paths = list(map(Path, args))
    if command == "patch" and len(paths) == 1:
        patch(*paths)
    elif command == "repack" and len(paths) == 3:
        repack(*paths)
    elif command == "verify" and len(paths) in (4, 5):
        verify(*paths)
    else:
        raise SystemExit("Usage: patch DECODED | repack ORIGINAL REBUILT OUTPUT | verify ORIGINAL SIGNED COMPILED REPORT [PATCHED_SOURCE]")

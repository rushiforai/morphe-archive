from pathlib import Path
import subprocess
import sys
from zipfile import ZipFile

stock, bundle, out = map(Path, sys.argv[1:4])
classpath = sys.argv[4]
out.mkdir()
cases = (
    ("manifest", "AndroidManifest.xml", "AndroidManifest.xml differs"),
    ("untracked-resource", None, "archive differs"),
)
for label, modified_entry, diagnostic in cases:
    work = out / label
    work.mkdir()
    fixture = work / "fixture.apk"
    with ZipFile(stock) as source, ZipFile(fixture, "x") as target:
        if modified_entry is None:
            modified_entry = next(name for name in source.namelist()
                                  if name.startswith("res/") and name.endswith(".png"))
        assert modified_entry in source.namelist()
        for entry in source.infolist():
            data = source.read(entry)
            if entry.filename == modified_entry:
                # Append bytes after the resource payload without modifying DEX or the table.
                data += b"\x00" * 4
            target.writestr(entry, data)
    apk = work / "output.apk"
    result = subprocess.run(
        ["java", "-XX:ActiveProcessorCount=4", "-Daudit.version=2.3.0", "-cp",
         classpath, "AuditBundle27", str(bundle), str(fixture), str(work / "patcher"),
         str(apk), "verify"], text=True, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
        timeout=60,
    )
    (work / "patcher.log").write_text(result.stdout)
    assert result.returncode != 0, label
    assert f"Unsupported input APK: {diagnostic}" in result.stdout, label
    assert not apk.exists(), label
    print(f"PASS {label}: Patcher 2.7.0 RAW path rejects before APK write")

"""Insert the validated resource table and file additions into the RAW patch input."""
from io import BytesIO
from pathlib import Path
import sys
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

baseline, verified, files_path, output = map(Path, sys.argv[1:])
files = files_path.read_text().splitlines()
assert len(set(files)) == len(files)
assert files and all(name.startswith("res/") and ".." not in Path(name).parts for name in files)

overlay = BytesIO()
with ZipFile(baseline) as modules, ZipFile(verified) as validated:
    with ZipFile(BytesIO(modules.read("nicoid/resources.zip"))) as raw, ZipFile(overlay, "w") as target:
        names = set(raw.namelist())
        assert not (names & set(files))
        for info in raw.infolist():
            data = validated.read("resources.arsc") if info.filename == "resources.arsc" else raw.read(info)
            target.writestr(info, data)
        for name in sorted(files):
            info = ZipInfo(name)
            info.compress_type = ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            target.writestr(info, validated.read(name))
    with ZipFile(output, "x") as updated:
        for info in modules.infolist():
            data = overlay.getvalue() if info.filename == "nicoid/resources.zip" else modules.read(info)
            updated.writestr(info, data)

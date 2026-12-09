"""Check preference, playback and local history storage wiring in the patched APK."""
from pathlib import Path
import re
import runpy
import subprocess
import sys
from tempfile import TemporaryDirectory
from zipfile import ZipFile

apk, tools = map(Path, sys.argv[1:])
method = runpy.run_path(str(Path(__file__).with_name("build_candidate.py")))["method"]
cp = ":".join(str(path.resolve()) for path in sorted(tools.rglob("*.jar")))
owners = ("d0", "v0", "HistoryLimit120", "ContentFilter", "y1")

with TemporaryDirectory() as tmp, ZipFile(apk) as archive:
    work = Path(tmp)
    for name in archive.namelist():
        if not re.fullmatch(r"classes\d*\.dex", name):
            continue
        data = archive.read(name)
        types = [f"Le/e/a/{owner};" for owner in owners if f"Le/e/a/{owner};".encode() in data]
        if not types:
            continue
        dex = work / name
        dex.write_bytes(data)
        subprocess.run(
            ["java", "-cp", cp, "org.jf.baksmali.Main", "disassemble", "-j", "1",
             "-a", "28", "--classes", ",".join(types), "-o", str(work), str(dex)],
            check=True, timeout=60,
        )
    playback, storage, settings, filter_code, loader = [
        (work / "e/e/a" / (owner + ".smali")).read_text() for owner in owners
    ]
    record_signature = "a(Lorg/json/JSONObject;Landroid/content/Context;)I"
    read_signature = "a(ILandroid/content/Context;)Lorg/json/JSONArray;"
    write_signature = "a(ILorg/json/JSONArray;Landroid/content/Context;)I"
    record = method(storage, record_signature)
    assert playback.count("Le/e/a/v0;->" + record_signature) == 1
    steps = ["ContentFilter;->rememberHistory(", "Le/e/a/v0;->" + read_signature,
             "HistoryLimit120;->configuredLimit(", "HistoryLimit120;->merge(",
             "Le/e/a/v0;->" + write_signature]
    offsets = [record.index(step) for step in steps]
    assert offsets == sorted(offsets)
    assert "->enrichCached(" in filter_code and "HistoryLimit120;->remember(" not in filter_code
    assert "Le/e/a/v0;->" + read_signature in loader
    read = method(storage, read_signature)
    write = method(storage, write_signature)
    for access in (read, write):
        assert '"history.json"' in access and '"bookmark.json"' in access and "->privateRoot(" in access
    assert "HistoryLimit120;" not in write
    preference = method(settings, "configuredLimit(Landroid/content/Context;)I")
    dialog_save = method(
        settings, "lambda$1(Landroid/widget/SeekBar;Landroid/app/Activity;"
        "Landroid/preference/Preference;Landroid/content/DialogInterface;I)V",
    )
    assert '"local_watch_history_limit"' in preference and "->getInt(" in preference
    assert '"local_watch_history_limit"' in dialog_save and "->putInt(" in dialog_save
    assert "HistoryLimit120$Pending" not in record
print("PASS: local history preference, playback, file read/write and list wiring")

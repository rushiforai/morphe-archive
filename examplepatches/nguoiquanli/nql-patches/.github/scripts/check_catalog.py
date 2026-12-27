"""Validate the generated Morphe catalog and packaged translations before publishing."""
import json
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path
from zipfile import ZipFile

catalog = json.loads(Path("patches-list.json").read_text())
version = catalog["version"]
if not re.fullmatch(r"\d+\.\d+\.\d+", version):
    sys.exit("Expected a stable semantic version")
names = set()
universal = set()
for patch in catalog["patches"]:
    name = patch["name"]
    if not name or name in names or not patch["description"] or not patch["category"]:
        sys.exit(f"Invalid or duplicate patch: {name}")
    names.add(name)
    if not isinstance(patch["default"], bool) or not isinstance(patch["options"], list):
        sys.exit(f"Invalid patch options: {name}")
    apps = patch["compatiblePackages"] or []
    if not apps:
        universal.add(name)
        if patch["default"]:
            sys.exit(f"Universal patch must be opt-in: {name}")
    if name in {"Add Extra languages", "Download tracks from anywhere"} and not apps:
        sys.exit(f"Missing app metadata: {name}")
    for app in apps:
        optional = app["packageName"] == "com.tuya.smart" and name == "GmsCore support"
        if patch["default"] != (not optional):
            sys.exit(f"Unexpected patch default for {app['packageName']}: {name}")
        if app["packageName"] != "com.soundcloud.android":
            continue
        if not app["targets"] or any(t["version"] is not None or t["versionCodes"] is not None for t in app["targets"]):
            sys.exit(f"Version-pinned SoundCloud patch: {name}")
        if (app["apkFileType"] != "APKM" or not app["signatures"] or
                not all(re.fullmatch("[a-fA-F0-9]{64}", sig) for sig in app["signatures"]) or
                not re.fullmatch("#[a-fA-F0-9]{6}", app["appIconColor"] or "") or
                not Path(".github/assets/apps/com.soundcloud.android.png").is_file()):
            sys.exit(f"Incomplete metadata: {name}")
expected = {"Png Optimizer", "Remove Ads", "Remove Analytics", "Remove Duplicate Graphics",
            "Remove Debug Info", "Remove Languages", "Skip Splash Screen", "Change installer source",
            "Clone app", "Disable Play Store updates"}
if not expected <= universal:
    sys.exit(f"Missing universal patches: {sorted(expected - universal)}")
required = {"Download tracks from anywhere", "Hide Cast icon", "Hide Inbox icon",
            "Hide Notifications icon", "Add Extra languages"}
obsolete = {"Russian language", "Vietnamese language", "Vietnamese server labels",
            "Hook Download button", "Hide profile Message icon"}
if not required <= names or obsolete & names:
    sys.exit(f"Missing {sorted(required - names)}, obsolete {sorted(obsolete & names)}")
languages = next(p for p in catalog["patches"] if p["name"] == "Add Extra languages")
options = {opt["key"]: opt["default"] for opt in languages["options"]}
if options.get("vi") is not True or options.get("ru") is not False or options.get("ja") is not False:
    sys.exit("Unexpected language defaults")
resources = Path("patches/src/main/resources/soundcloud")
translations = [resources / f"{kind}-{lang}.xml" for lang in ("vi", "ru", "ja")
                for kind in ("strings", "plurals")] + [resources / "arrays-vi.xml"]
if "--source" not in sys.argv:
    bundle = Path(f"patches/build/libs/patches-{version}.mpp")
    with ZipFile(bundle) as archive:
        if archive.testzip() or "classes.dex" not in archive.namelist():
            sys.exit("Missing DEX or corrupted MPP")
        for module in ("extension", "versioncode"):
            if f"extensions/{module}.mpe" not in archive.namelist():
                sys.exit(f"Missing Android extension: {module}")
        tuya = Path("patches/src/main/resources/tuya/strings-vi.xml")
        if archive.read("tuya/strings-vi.xml") != tuya.read_bytes():
            sys.exit("Tuya translation mismatch")
        panel = Path("patches/src/main/resources/tuya/nql-tuya-panel.js")
        if archive.read("tuya/nql-tuya-panel.js") != panel.read_bytes():
            sys.exit("Tuya device panel script mismatch")
        for path in translations:
            if archive.read(f"soundcloud/{path.name}") != path.read_bytes():
                sys.exit(f"Translation mismatch: {path}")
for path in translations:
    entries = [e.attrib["name"] for e in ET.parse(path).getroot()]
    if not entries or len(set(entries)) != len(entries):
        sys.exit(f"Invalid resource names in {path}")
    print(f"{path.name}: {len(entries)}")
print(f"{len(names)} patches, v{version}")

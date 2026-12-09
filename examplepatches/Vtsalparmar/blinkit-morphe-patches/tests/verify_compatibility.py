import json
from pathlib import Path

metadata = json.loads(Path("patches-list.json").read_text())
assert metadata["version"] == "0.0.3", metadata["version"]
patches = metadata["patches"]
assert len(patches) == 11, len(patches)
for patch in patches:
    assert patch["default"] is False, patch["name"]
    packages = patch["compatiblePackages"]
    assert len(packages) == 1, patch["name"]
    package = packages[0]
    assert package["packageName"] == "com.grofers.customerapp", patch["name"]
    assert package["apkFileType"] == "APKM", patch["name"]
    targets = package["targets"]
    assert len(targets) == 1, patch["name"]
    target = targets[0]
    assert target["version"] == "18.44.0", patch["name"]
    assert target["versionCodes"] == {"ARM64_V8A": 280180440}, patch["name"]
    assert target["isExperimental"] is False, patch["name"]
    print("Supported exact target:", patch["name"])
print("All eleven patches validated against generated metadata.")

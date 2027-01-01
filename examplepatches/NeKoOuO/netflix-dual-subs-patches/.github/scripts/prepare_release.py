#!/usr/bin/env python3
# [INPUT]: semantic-release 版本、儲存庫、分支與 Morphe 發版資訊
# [OUTPUT]: 已驗證的 Android MPP、訂閱檔與補丁清單文件
# [POS]: 串接 Gradle、Morphe changelog 與 README 產生器
# [PROTOCOL]: 变更时更新此头部，然后检查 CLAUDE.md
import json
import os
import re
import subprocess
import sys
from datetime import datetime
from pathlib import Path

version, repository, branch = sys.argv[1:]
properties = Path("gradle.properties")
updated, count = re.subn(
    r"(?m)^version\s*=.*$", f"version = {version}", properties.read_text(encoding="utf-8")
)
if count != 1:
    raise ValueError("Expected one Gradle version property")
properties.write_text(updated, encoding="utf-8")

wrapper = "gradlew.bat" if os.name == "nt" else "./gradlew"
subprocess.run([
    wrapper, ":patches:clean", ":patches:buildAndroid", ":patches:generatePatchesList",
    ":patches:stageAndroidBundle", "--no-daemon",
], check=True)

asset = f"patches-{version}.mpp"
if not (Path("patches/build/release") / asset).is_file():
    raise FileNotFoundError(f"Missing verified Android bundle {asset}")
patch_list = json.loads(Path("patches-list.json").read_text(encoding="utf-8"))
if patch_list["version"] != version or not patch_list["patches"]:
    raise ValueError("Patch index does not match the release")

manifest = Path("patches-bundle.json")
data = json.loads(manifest.read_text(encoding="utf-8"))
expected_url = f"https://github.com/{repository}/releases/download/v{version}/{asset}"
if data["version"] != version or data["download_url"] != expected_url:
    raise ValueError("Subscription does not point to the staged release")
datetime.fromisoformat(data["created_at"])
if not data["description"].strip():
    raise ValueError("Empty release notes")
data.pop("signature_download_url", None)
manifest.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")

subprocess.run([
    sys.executable, ".github/scripts/generate_patches_readme.py", repository, branch,
    "patches-list.json", "README.md", "PATCHES.md",
], check=True)

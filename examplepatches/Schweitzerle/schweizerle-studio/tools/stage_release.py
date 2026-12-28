"""Stage a signed Morphe release locally, without copying the working tree."""
from datetime import datetime, timezone
from hashlib import sha256
import json
from pathlib import Path
import re
import shutil
import subprocess
import sys
from zipfile import ZipFile, ZIP_DEFLATED

root = Path(__file__).resolve().parents[1]
catalog = root / "patches-list.json"
version = json.loads(catalog.read_text())["version"]
if not re.fullmatch(r"\d+\.\d+\.\d+(?:-[\w.-]+)?", version):
    raise ValueError("Invalid version")
# Morphe Manager only reads dated headings, and for a source with several apps it offers an update only for a change that names the app.
notes = re.search(rf"^## {re.escape(version)} \(\d{{4}}-\d{{2}}-\d{{2}}\)\n(.*?)(?=^## |\Z)",
                  (root / "CHANGELOG.md").read_text(), re.MULTILINE | re.DOTALL)
if not notes or not re.search(r"^- \*\*Beeper(?: - [^*:]+)?:\*\* ", notes[1], re.MULTILINE):
    raise ValueError(f"CHANGELOG.md needs '## {version} (YYYY-MM-DD)' with '- **Beeper - Area:** change' lines")
bundle = root / "patches/build/libs" / f"patches-{version}.mpp"
subprocess.run([sys.executable, root / "tools/verify_bundle.py", bundle], check=True)
with ZipFile(bundle) as archive:
    manifest = archive.read("META-INF/MANIFEST.MF").replace(b"\r\n ", b"").decode()
    fields = dict(line.split(": ", 1) for line in manifest.splitlines() if ": " in line)
repo = fields["Source"]
if not re.fullmatch(r"https://github.com/[\w.-]+/[\w.-]+", repo):
    raise ValueError("Invalid repository")
created = datetime.fromtimestamp(int(fields["Timestamp"]) / 1000, timezone.utc)
public_key = root / "morphe-signing.pub"
metadata = {
    "created_at": created.strftime("%Y-%m-%dT%H:%M:%S"),
    "description": fields["Description"],
    "download_url": f"{repo}/releases/download/v{version}/{bundle.name}",
    "signature_download_url": "",
    "version": version,
    "public_key": public_key.read_text().strip(),
}

# Releases are signed and published from this computer, so the workflows stay private.
# Only source files, public metadata, the wrapper, documentation and synthetic previews.
files = set("""
.editorconfig .gitattributes .gitignore .releaserc CHANGELOG.md LICENSE NOTICE README.md
gradlew gradlew.bat gradle/wrapper/gradle-wrapper.jar gradle/wrapper/gradle-wrapper.properties
gradle/libs.versions.toml gradle.properties build.gradle.kts settings.gradle.kts
patches/build.gradle.kts extensions/extension/build.gradle.kts extensions/extension/src/main/AndroidManifest.xml
morphe-signing.pub patches-list.json package.json package-lock.json docs/RELEASE.md docs/design/README.md
tools/shade.py tools/preview.sh tools/verify_bundle.py tools/stage_release.py tools/publish_release.py
""".split())
for pattern in ("patches/src/**/*.kt", "extensions/extension/src/**/*.java", "tools/*.java",
                "tools/fakes/*.java", ".github/scripts/generate_patches_readme.py"):
    files.update(p.relative_to(root).as_posix() for p in root.glob(pattern))
files.update(re.findall(r"docs/design/studio/[\w-]+\.webp", (root / "README.md").read_text()))
for name in files:
    path = root / name
    if path.resolve() != path or not path.is_file():
        raise ValueError(f"Invalid source path {name}")
for target in re.findall(r"\]\((?!https?:|#)([^)#]+)", (root / "README.md").read_text()):
    if target not in files:
        raise ValueError(f"README.md links to {target}, which is not published")
for line in (root / "gradle.properties").read_text().splitlines():
    if line.strip() and line.partition("=")[0].strip() not in {
            "org.gradle.parallel", "org.gradle.caching", "kotlin.code.style", "version"}:
        raise ValueError("Unexpected Gradle property. Check for local credentials.")
out = root / "build/release" / version
out.mkdir(parents=True, exist_ok=True)
for path in (bundle, catalog, public_key):
    target = out / path.name
    if target.exists() and target.read_bytes() != path.read_bytes():
        raise ValueError(f"Different {path.name} already staged. Check the version.")
    shutil.copyfile(path, target)
index = out / "patches-bundle.json"
index.write_text(json.dumps(metadata, ensure_ascii=False, indent=2) + "\n")
source = out / f"Schweizerle-Patches-{version}-source.zip"
with ZipFile(source, "w", ZIP_DEFLATED) as archive:
    for name in sorted(files):
        archive.write(root / name, name)
    archive.write(index, index.name)
with ZipFile(source) as archive:
    if archive.testzip() or set(archive.namelist()) != files | {index.name}:
        raise ValueError("Source archive verification failed")
assets = [out / path.name for path in (bundle, catalog, public_key, index, source)]
(out / "SHA256SUMS").write_text("".join(
    f"{sha256(path.read_bytes()).hexdigest()}  {path.name}\n" for path in assets))
print(f"Staged {len(files) + 1} source files in {out.relative_to(root)}")

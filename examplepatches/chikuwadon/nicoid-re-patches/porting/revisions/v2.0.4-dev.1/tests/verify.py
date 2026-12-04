"""Guard against Morphe 2.3 RAW_ONLY on-demand extraction regressions."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[4]
SOURCE = (ROOT / "patches/src/main/kotlin/app/nicoid/patches/NicoidModPatch.kt").read_text()
GRADLE = (ROOT / "gradle.properties").read_text()
BUILDER = (ROOT / "porting/revisions/v2.0.4-dev.1/build_mpp.py").read_text()
VERIFY = (ROOT / "porting/revisions/v2.0.4-dev.1/verify_ci_candidate.py").read_text()
WORKFLOW = (ROOT / ".github/workflows/private-build.yml").read_text()
BUILD = (ROOT / "patches/build.gradle.kts").read_text()

# The historical lazy extraction workaround has been superseded by direct
# verification of the original ZIP before RAW resource writes. Do not require
# the obsolete behavior that omitted an unstaged binary manifest.
verify = SOURCE.split("internal fun verifyOriginalApk(", 1)[1].split("private val castRootEntries", 1)[0]
raw = SOURCE.split("private val nicoidResources = rawResourcePatch {", 1)[1].split('@Suppress("unused")', 1)[0]
assert 'setOf("classes.dex", "resources.arsc", "AndroidManifest.xml")' in verify
assert 'check(result.keys == required)' in verify
assert 'ZipFile(file).use' in verify
assert 'contents.size == required.size' in verify and 'contents.none { it.isDirectory }' in verify
assert 'MessageDigest.getInstance("SHA-256")' in verify
assert 'check(actual == entries.getValue(entry.name))' in verify
assert 'check(LegacyOkHttpPrune262.isSupportedOriginalApk(file))' in verify
assert 'readField(PatcherConfig::class.java, config, "apkFile") as File' in SOURCE
assert 'get("AndroidManifest.xml")' not in raw
assert raw.index("verifyOriginalApk(originalApk(), hashes)") < raw.index('get("classes.dex")') < raw.index("output.outputStream()")
assert 'root.resolve(path).canonicalFile' in raw
assert 'output.toPath().startsWith(root.toPath())' in raw
assert 'path == "AndroidManifest.xml" || path == "resources.arsc" || path.startsWith("res/")' in raw
# Ensure the container fallback still requires the complete payload identity
# and cannot accept an alternative archive based solely on the three core files.
prune = (ROOT / "patches/src/main/java/app/nicoid/patches/LegacyOkHttpPrune262.java").read_text()
assert "APK.equals(fileHash(file)) || matchesStockContent231(file)" in prune
assert "if(!central.equals(local))return false;" in prune
assert "count==1510&&STOCK_CONTENT231.equals(hex(digest.digest()))" in prune
assert "entryRecord231(e,in,total)" in prune and "entryRecord231(e,z,total)" in prune
# Retain historical RAW_ONLY checks after the development version becomes stable.
active_version = re.search(r'^version\s*=\s*(\d+\.\d+\.\d+(?:-(?:dev|rc)\.[1-9]\d*)?)\s*$', GRADLE, flags=re.MULTILINE)
assert active_version, "Missing or malformed Gradle version"
version = active_version.group(1)
release_tuple = tuple(int(part) for part in version.split("-", 1)[0].split("."))
assert version == "2.0.4-dev.1" or release_tuple >= (2, 0, 5), version
assert '"2.0.4-dev.1"' in BUILD and '"2.0.5-dev.1"' in BUILD and '"2.0.5-dev.2"' in BUILD and '"2.0.5-dev.3"' in BUILD and '"2.0.5-dev.4"' in BUILD and '"2.0.5-dev.5"' in BUILD and '"2.0.5-dev.6"' in BUILD and '"2.0.5-dev.7"' in BUILD and '"2.0.5-dev.8"' in BUILD and '"2.0.5-dev.9"' in BUILD and '"2.0.5-dev.10"' in BUILD and '"2.0.5-dev.11"' in BUILD
assert 'DEVELOPMENT = ROOT.parent / "v2.0.3-dev.18"' in BUILDER
assert 'builder.VERSION = VERSION' in BUILDER
assert "2.0.4-dev.1" in VERIFY and "2.0.4-dev.1" in WORKFLOW
assert "v2.0.3-dev.18/tests/verify.py" in WORKFLOW
COMBINE = (ROOT / "porting/revisions/v2.0.4-dev.1/combine_mpp.py").read_text()
assert 'FIX_MARKER = b"Missing original nicoid 6.49 APK entry"' in COMBINE
assert "compiled.read(entry.filename)" in COMBINE
assert 'python3 "$builder/combine_mpp.py"' in WORKFLOW
hashes = (ROOT / "patches/src/main/resources/nicoid/input-hashes.txt").read_text().splitlines()
assert {line.split(maxsplit=1)[1] for line in hashes} == {"classes.dex", "resources.arsc", "AndroidManifest.xml"}
print("PASS: RAW_ONLY verifies original ZIP DEX/ARSC/manifest and complete payload before resource writes")
print("PASS: archived v2.0.4-dev.1 wrapper and release-aware version guard")
print("Static source contracts only; actual Patcher and ART tests are separate")

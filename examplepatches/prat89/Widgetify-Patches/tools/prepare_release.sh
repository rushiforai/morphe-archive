#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
version="${1:?Expected semantic-release version}"
test -n "${MORPHE_SIGNING_KEY:-}" || { echo "Missing Morphe signing secret" >&2; exit 1; }
python3 - "$version" <<'PY'
import pathlib, re, sys
version = sys.argv[1]
assert re.fullmatch(r'\d+\.\d+\.\d+(?:-[0-9A-Za-z.-]+)?', version), version
p = pathlib.Path('gradle.properties')
data, count = re.subn(r'^version\s*=.*$', 'version=' + version, p.read_text(), flags=re.M)
assert count == 1, 'Expected exactly one Gradle version'
p.write_text(data)
PY
./gradlew :patches:generatePatchesList --no-daemon --stacktrace
mpp="patches/build/libs/Widgetify-Patches-$version.mpp"
python3 - "$version" "$mpp" <<'PY'
import base64, json, pathlib, sys, zipfile
version, filename = sys.argv[1:]
expected = {
    '01 General': {'Android 16+ compatibility', 'Clone package', 'Modern Android compatibility', 'Remove ads', 'Secure WebView'},
    '02 Appearance': {'Enhanced widget appearance', 'Modern UI', 'Start screen cleanup'}
}
data = json.loads(pathlib.Path('patches-list.json').read_text())
assert data['version'] == version, 'Patch list version mismatch'
assert len(data['patches']) == 8, 'Unexpected patch count'
actual = {}
for patch in data['patches']:
    actual.setdefault(patch['category'], set()).add(patch['name'])
assert actual == expected, 'Unexpected patch inventory'
with zipfile.ZipFile(filename) as z:
    assert z.testzip() is None, 'Damaged bundle'
    assert 'classes.dex' in z.namelist(), 'Missing Android dex'
    assert not any(n.startswith(('util/PatchListGenerator', 'util/JsonPatch', 'util/JsonCompatibility', 'com/google/gson/')) for n in z.namelist()), 'Build-only generator leaked into MPP'
    parts = z.comment.decode('ascii').split()
key = pathlib.Path('morphe-signing.pub').read_text().strip()
assert len(parts) == 3 and parts[0] == 'MorpheSig1' and parts[1] == key, 'Missing or incorrect signature metadata'
assert len(base64.b64decode(parts[2], validate=True)) == 64, 'Malformed signature'
print('PASS: generated eight-patch metadata, version, ZIP integrity, and signature structure')
PY
(cd patches/build/libs && sha256sum "Widgetify-Patches-$version.mpp" > SHA256SUMS)

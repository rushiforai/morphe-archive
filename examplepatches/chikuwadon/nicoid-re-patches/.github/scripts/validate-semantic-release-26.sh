#!/usr/bin/env bash
# Isolated migration: never change the production lockfile or publish anything.
set -euo pipefail
root=$(git rev-parse --show-toplevel)
out=$(realpath -m "${1:?output directory required}")
test ! -e "$out"
mkdir -p "$out"
tmp=$(mktemp -d)
trap 'rm -rf -- "$tmp"' EXIT
git -C "$root" archive HEAD package.json package-lock.json .releaserc .github/scripts .github/stubs .github/release-notes | tar -x -C "$tmp"
cd "$tmp"
node <<'NODE'
const fs = require('node:fs');
const assert = require('node:assert/strict');
const pkg = JSON.parse(fs.readFileSync('package.json','utf8'));
const config = JSON.parse(fs.readFileSync('.releaserc','utf8'));
assert.ok(!config.plugins.some(p => (Array.isArray(p) ? p[0] : p) === 'gradle-semantic-release-plugin'));
assert.ok(!config.plugins.some(p => (Array.isArray(p) ? p[0] : p) === '@semantic-release/npm'));
delete pkg.devDependencies['gradle-semantic-release-plugin'];
pkg.devDependencies['semantic-release'] = '26.0.2';
fs.writeFileSync('package.json', JSON.stringify(pkg,null,2)+'\n');
const path = '.github/stubs/semantic-release-npm-disabled/package.json';
const stub = JSON.parse(fs.readFileSync(path,'utf8'));
// Satisfy the stable semantic-release package's own declared beta-plugin range
// with the existing fail-closed local implementation, never the npm CLI.
stub.version = '14.0.0-beta.2';
fs.writeFileSync(path, JSON.stringify(stub,null,2)+'\n');
NODE
# Remove the stale lock only inside the temporary migration workspace.
rm package-lock.json
npm install --package-lock-only --ignore-scripts --strict-peer-deps --no-audit --no-fund
node .github/scripts/verify-release-npm.cjs
npm ci --ignore-scripts --strict-peer-deps --no-audit --no-fund
node .github/scripts/verify-release-npm.cjs
node .github/scripts/test-release-toolchain.cjs
node --input-type=module <<'NODE'
import assert from 'node:assert/strict';
import fs from 'node:fs';
import semanticRelease from 'semantic-release';
assert.equal(typeof semanticRelease,'function');
assert.equal(JSON.parse(fs.readFileSync('node_modules/semantic-release/package.json','utf8')).version,'26.0.2');
NODE
cp package.json package-lock.json "$out/"
mkdir -p "$out/.github/stubs/semantic-release-npm-disabled"
cp .github/stubs/semantic-release-npm-disabled/package.json "$out/.github/stubs/semantic-release-npm-disabled/"
printf '%s\n' 'PASS: isolated semantic-release 26.0.2 candidate; no publishing invoked' > "$out/verification.txt"

# Public repository manifests only; emit a compressed candidate for verified retrieval.
python3 - "$out" <<'PY'
import base64, gzip, hashlib, json, sys
from pathlib import Path
root = Path(sys.argv[1])
paths = ["package.json", "package-lock.json", ".github/stubs/semantic-release-npm-disabled/package.json"]
raw = json.dumps({p: (root / p).read_text() for p in paths}, separators=(",", ":")).encode()
print("CANDIDATE_SHA256=" + hashlib.sha256(raw).hexdigest())
encoded = base64.b64encode(gzip.compress(raw, mtime=0)).decode()
for i in range(0, len(encoded), 3000):
    print("CANDIDATE_CHUNK=" + encoded[i:i+3000])
PY

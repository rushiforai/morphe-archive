import assert from 'node:assert/strict';
import { spawnSync } from 'node:child_process';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import test from 'node:test';
import { planRuns, problemOf } from '../../scripts/check-sources.mjs';

const SCRIPT = path.resolve(import.meta.dirname, '../../scripts/check-sources.mjs');

/** Runs the script with stand-ins for gh and java. `failing` is a shell test on $* that makes a patch run fail. */
function run(t, failing) {
  const root = fs.mkdtempSync(path.join(os.tmpdir(), 'tweakbox-check-'));
  t.after(() => fs.rmSync(root, { recursive: true, force: true }));
  const tmp = path.join(root, 'tmp');
  const bin = path.join(root, 'bin');
  for (const dir of [tmp, bin]) fs.mkdirSync(dir);
  for (const file of ['app.apkm', 'desktop.jar', 'patches-ours.mpp']) fs.writeFileSync(path.join(root, file), '');
  const script = (name, body) => fs.writeFileSync(path.join(bin, name), `#!/bin/sh\n${body}\n`, { mode: 0o755 });
  script('gh', 'while [ "$1" != -D ]; do [ "$1" = -R ] && repo=$2; shift; done; mkdir -p "$2"; echo x > "$2/patches-${repo%%/*}.mpp"');
  script('java', `all="$*"; while [ "$1" != --result-file ]; do shift; done
if ${failing}; then echo '{"success":false,"appliedPatches":[],"failedPatches":[{"name":"Broken"}]}' > "$2"; exit 1; fi
echo '{"success":true,"appliedPatches":["Ours"],"failedPatches":[]}' > "$2"`);
  const result = spawnSync(process.execPath, [SCRIPT, '--mpp', path.join(root, 'patches-ours.mpp'), '--source', 'a/one', '--source', 'b/two', path.join(root, 'app.apkm')], {
    encoding: 'utf8',
    env: { ...process.env, PATH: `${bin}:${process.env.PATH}`, TMPDIR: tmp, MORPHE_DESKTOP_JAR: path.join(root, 'desktop.jar') },
  });
  return { ...result, leftovers: fs.readdirSync(tmp) };
}

test('tests every source alone, in both orders and all together', () => {
  const names = planRuns(['one', 'two']).map((entry) => entry.name);
  assert.deepEqual(names, [
    'tweakbox alone', 'one alone', 'two alone',
    'tweakbox + one', 'one + tweakbox', 'tweakbox + two', 'two + tweakbox',
    'one + two (without tweakbox)', 'tweakbox + one + two', 'one + two + tweakbox',
  ]);
  const parts = [{ applied: ['Ours'], failed: [] }, { applied: ['Theirs'], failed: ['Old'] }];
  const outcome = (applied, failed) => problemOf({ appliedPatches: applied, failedPatches: failed.map((name) => ({ name })) }, parts);
  assert.equal(outcome(['Ours', 'Theirs'], ['Old']), '');
  assert.match(outcome(['Ours'], ['Old']), /not applied: Theirs/);
  assert.match(outcome(['Ours'], ['Old', 'Theirs']), /^failed: Theirs$/);
});

test('passes and leaves nothing behind when nothing conflicts', (t) => {
  const result = run(t, 'false');
  assert.equal(result.status, 0, result.stdout + result.stderr);
  assert.match(result.stdout, /no conflicts/);
  assert.deepEqual(result.leftovers, []);
});

test('reports a conflict only when both sides work alone', (t) => {
  const conflict = run(t, 'case "$all" in *ours*one*) true;; *) false;; esac');
  assert.equal(conflict.status, 1);
  assert.match(conflict.stdout, /CONFLICT {4}tweakbox \+ a\/one: failed: Broken/);
  assert.deepEqual(conflict.leftovers, []);

  const theirs = run(t, 'case "$all" in *one*) true;; *) false;; esac');
  assert.equal(theirs.status, 0);
  assert.match(theirs.stdout, /SKIPPED {5}a\/one: 1 of its 1 patches fail alone/);
  assert.match(theirs.stdout, /ok {10}tweakbox \+ b\/two/);
  assert.match(theirs.stdout, /no conflicts; not compared: a\/one/);
  assert.doesNotMatch(theirs.stdout, /CONFLICT/);

  const ours = run(t, 'case "$all" in *ours*) true;; *) false;; esac');
  assert.equal(ours.status, 2);
  assert.match(ours.stdout, /FAILS ALONE tweakbox alone/);
});

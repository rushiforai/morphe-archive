// @ts-check
import assert from 'node:assert/strict';
import { spawnSync } from 'node:child_process';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { test } from 'node:test';

// Same fields as Morphe Desktop 2.6.3. The default control applies zero patches.
const control = {
  success: true,
  appliedPatches: [],
  failedPatches: [],
  stepResults: ['PATCHING', 'REBUILDING', 'SIGNING'].map(step => ({ step, success: true })),
};

/** @param {import('node:test').TestContext} t */
function fixture(t) {
  const root = fs.mkdtempSync(path.join(os.tmpdir(), 'tweakbox patch-'));
  t.after(() => fs.rmSync(root, { recursive: true, force: true }));
  for (const dir of ['scripts', 'bin', 'patches/build/libs']) {
    fs.mkdirSync(path.join(root, dir), { recursive: true });
  }
  fs.copyFileSync(new URL('../../scripts/patch-apk.sh', import.meta.url), path.join(root, 'scripts/patch-apk.sh'));
  for (const file of ['desktop.jar', 'original.apkm', 'patches/build/libs/patches-test.mpp']) {
    fs.writeFileSync(path.join(root, file), '');
  }
  fs.writeFileSync(path.join(root, 'bin/date'), '#!/bin/sh\necho 20261209-120000\n', { mode: 0o755 });
  fs.writeFileSync(path.join(root, 'gradlew'), `#!/bin/sh
echo 'full build details'
if [ "$BUILD_FAILURE" = yes ]; then
  echo 'e: compile error' >&2
  exit 8
fi
`, { mode: 0o755 });
  fs.writeFileSync(path.join(root, 'bin/java'), `#!/bin/bash
while (($#)); do
  if [[ "$1" == --validate ]]; then
    echo 'validation flag received'
  fi
  if [[ "$1" == --result-file && -n "$RESULT" ]]; then
    echo "$RESULT" >"$2"
  fi
  shift
done
echo 'full patch details'
echo "$PATCH_LOG" >&2
exit "$PATCH_EXIT"
`, { mode: 0o755 });

  /** @param {Record<string, string>} overrides @param {string[]} args */
  return (overrides = {}, args = ['--quiet', 'original.apkm']) => {
    const run = spawnSync('bash', ['scripts/patch-apk.sh', ...args], {
      cwd: root,
      encoding: 'utf8',
      env: {
        PATH: path.join(root, 'bin') + path.delimiter + process.env.PATH,
        MORPHE_DESKTOP_JAR: path.join(root, 'desktop.jar'),
        PATCH_EXIT: '0',
        RESULT: JSON.stringify(control),
        ...overrides,
      },
    });
    const output = run.stdout + run.stderr;
    const directory = output.match(/^output:\s+(.+)$/m)?.[1];
    assert.ok(directory, output);
    return { output, status: run.status, dir: path.join(root, directory) };
  };
}

test('same-second control and enabled runs keep separate evidence and ignore update failures', t => {
  const run = fixture(t);
  const first = run({}, ['--no-validate', '-q', 'original.apkm']);
  assert.equal(first.status, 0, first.output);
  assert.match(first.output, /No patches applied/);
  assert.match(first.output, /Fingerprint validation: skipped/);
  assert.doesNotMatch(fs.readFileSync(path.join(first.dir, 'patch.log'), 'utf8'), /validation flag received/);
  const second = run({
    RESULT: JSON.stringify({ ...control, appliedPatches: ['Search chat messages'] }),
    PATCH_LOG: 'DEBUG: Could not check for CLI update: HttpConnectTimeoutException\nINFO: Fingerprint took 20ms to resolve',
  }, ['--no-build', '-q', 'original.apkm', '--', '-e', 'Search chat messages']);
  assert.equal(second.status, 0, second.output);
  assert.match(second.output, /Applied: Search chat messages/);
  assert.match(second.output, /Fingerprint validation: requested/);
  assert.match(second.output, /Fingerprint took/);
  assert.doesNotMatch(second.output, /full patch details|TimeoutException/);
  assert.notEqual(first.dir, second.dir);
  assert.deepEqual(JSON.parse(fs.readFileSync(path.join(first.dir, 'result.json'), 'utf8')), control);
  const log = fs.readFileSync(path.join(second.dir, 'patch.log'), 'utf8');
  assert.match(log, /validation flag received/);
  assert.match(log, /TimeoutException/);
});

test('quiet failures preserve full diagnostics, report the cause and retain exit codes', t => {
  const run = fixture(t);
  const build = run({ BUILD_FAILURE: 'yes' });
  assert.equal(build.status, 8);
  assert.match(build.output, /e: compile error/);
  assert.doesNotMatch(build.output, /full build details/);
  assert.match(fs.readFileSync(path.join(build.dir, 'build.log'), 'utf8'), /full build details/);
  assert.ok(!fs.existsSync(path.join(build.dir, 'patch.log')));

  const patch = run({ PATCH_LOG: 'ERROR: Patching aborted: Rebuilding APK failed', PATCH_EXIT: '3' });
  assert.equal(patch.status, 3);
  assert.match(patch.output, /Patching aborted/);
  assert.match(fs.readFileSync(path.join(patch.dir, 'patch.log'), 'utf8'), /full patch details/);
});

test('a zero CLI exit requires consistent validation, results and requested patch selection', t => {
  const run = fixture(t);
  for (const data of [
    { RESULT: '' },
    { RESULT: '{' },
    { RESULT: JSON.stringify({ ...control, success: false }) },
    { RESULT: JSON.stringify({ ...control, failedPatches: ['Demo'] }) },
    { RESULT: JSON.stringify({ ...control, stepResults: [] }) },
    { RESULT: JSON.stringify({ ...control, stepResults: [{ step: 'SIGNING', success: false }] }) },
    { PATCH_LOG: 'Fingerprint validation failed. Expected a single match but found 2' },
    { PATCH_LOG: 'ERROR: Failed to match the fingerprint: Demo' },
  ]) {
    const failed = run(data);
    assert.equal(failed.status, 1, failed.output);
    assert.match(failed.output, /patch failed/);
  }
  const skipped = run({}, ['original.apkm', '--', '--enable=Demo']);
  assert.equal(skipped.status, 1, skipped.output);
  assert.match(skipped.output, /requested patch is missing/);
});

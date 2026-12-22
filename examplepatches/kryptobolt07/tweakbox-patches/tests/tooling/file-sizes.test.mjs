// @ts-check
import assert from 'node:assert/strict';
import { execFileSync } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';
import { test } from 'node:test';
import { audit, growthReviews } from '../../scripts/file-sizes.mjs';
import { fixture } from './health-fixture.mjs';

test('growth prompts cover staged, unstaged and new work without failing strict checks', t => {
  const root = fixture(t, {
    'app.kt': '//\n'.repeat(499),
    'large.js': 'a'.repeat(32767),
    'stable.py': '#\n'.repeat(501),
    'smaller.sh': '#\n'.repeat(520),
  });
  // A linked worktree's pre-push hook exports absolute repository paths. Isolate
  // the fixture and its nested audit commands before even running git init.
  const inherited = Object.entries(process.env).filter(([key]) => key.startsWith('GIT_'));
  t.after(() => Object.assign(process.env, Object.fromEntries(inherited)));
  for (const [key] of inherited) delete process.env[key];
  const git = (...args) => execFileSync('git', ['-c', 'core.hooksPath=' + path.join(root, '.git', 'no-hooks'),
    ...args], { cwd: root, encoding: 'utf8' });
  git('init', '-q');
  assert.equal(fs.realpathSync(git('rev-parse', '--absolute-git-dir').trim()), fs.realpathSync(path.join(root, '.git')));
  git('add', '.');
  git('-c', 'user.name=Test', '-c', 'user.email=test@example.org', '-c', 'commit.gpgSign=false', 'commit', '-qm', 'initial');
  assert.deepEqual(growthReviews(root), []);
  fs.appendFileSync(path.join(root, 'app.kt'), '//');
  git('add', 'app.kt');
  fs.appendFileSync(path.join(root, 'large.js'), 'é');
  fs.writeFileSync(path.join(root, 'smaller.sh'), '#\n'.repeat(510));
  fs.writeFileSync(path.join(root, 'new test.mjs'), '//\n'.repeat(500));
  fs.writeFileSync(path.join(root, 'skip.min.js'), 'a'.repeat(33000));
  const hints = growthReviews(root);
  assert.equal(hints.length, 3);
  assert.match(hints.join('\n'), /app.kt \(500 lines/);
  assert.match(hints.join('\n'), /large.js \(1 line, 32769 bytes, \+2 bytes/);
  assert.match(hints.join('\n'), /new test.mjs .*new\)/);
  const output = execFileSync(process.execPath, ['scripts/check-repo-health.mjs', '--root', root, '--strict'], { encoding: 'utf8' });
  assert.match(output, /review  file-growth:/);
  assert.deepEqual(audit(root).find(row => row.file === 'large.js'), { file: 'large.js', lines: 1, bytes: 32769 });
  assert.deepEqual(growthReviews(path.join(root, 'does-not-exist')), []);
});

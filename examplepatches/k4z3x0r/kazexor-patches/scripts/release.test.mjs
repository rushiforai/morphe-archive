import assert from 'node:assert/strict';
import { execFileSync } from 'node:child_process';
import { mkdtempSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { test } from 'node:test';
import { pathToFileURL } from 'node:url';
import release from '@semantic-release/core';
import { loadRelease, requireReleaseJob } from './release.mjs';
import { appVersions, recordRelease, success, SupersededRelease, verifyReleaseHead, vietnameseNotes } from './release-bundle.mjs';

test('reject PR, tag and local publishing attempts', () => {
  const env = {
    GITHUB_ACTIONS: 'true', GITHUB_EVENT_NAME: 'push', GITHUB_REF: 'refs/heads/dev',
    GITHUB_REPOSITORY: 'example/patches', GITHUB_OUTPUT: 'output', GITHUB_TOKEN: 'fixture',
  };
  requireReleaseJob(env);
  assert.throws(() => requireReleaseJob({ ...env, GITHUB_EVENT_NAME: 'pull_request' }));
  assert.throws(() => requireReleaseJob({ ...env, GITHUB_REF: 'refs/tags/main' }));
  assert.throws(() => requireReleaseJob({}));
});

test('load the real release plugins, apply bump rules and render release notes offline', async () => {
  const { context, plugins } = await loadRelease({
    cwd: process.cwd(), env: {}, envCi: { branch: 'dev' },
    stdout: process.stdout, stderr: process.stderr,
  }, { repositoryUrl: 'https://github.com/example/patches.git', dryRun: true });
  assert.deepEqual(context.options.branches, ['main', { name: 'dev', prerelease: true }]);
  const input = {
    ...context, branch: { name: 'dev' },
    lastRelease: { version: '1.0.0', gitTag: 'v1.0.0' },
    nextRelease: { version: '1.0.1-dev.1', gitTag: 'v1.0.1-dev.1' },
    commits: [{ hash: 'a'.repeat(40), message: 'bump(app): update supported version' }],
  };
  assert.equal(await plugins.analyzeCommits(input), 'patch');
  const notes = await plugins.generateNotes(input);
  assert.match(notes, /Updated App Support/);
  assert.match(notes, /update supported version/);
  for (const path of ['docs/PATCH_CREDITS.md', 'docs/PATCH_CREDITS.en.md', 'NOTICE']) {
    assert.ok(notes.includes(`https://github.com/example/patches/blob/v1.0.1-dev.1/${path})`), path);
  }
  const analyze = (messages, name = 'dev') => plugins.analyzeCommits({
    ...input, branch: { name },
    commits: messages.map((message, i) => ({ message, hash: String(i + 1).repeat(40) })),
  });
  const manifest = 'chore: Publish v1.159.1-dev.4 in patches-bundle.json [skip ci]';
  for (const message of ['chore: maintain release tooling', 'docs: update guide',
    'style(locket): tidy controls', 'refactor: simplify hooks', 'Update settings layout']) {
    assert.equal(await analyze([message, manifest]), 'patch', message);
  }
  assert.equal(await analyze(['feat: add controls', manifest]), 'minor');
  assert.equal(await analyze(['fix: new API\n\nBREAKING CHANGE: new API']), 'major');
  assert.ok(!await analyze(['chore: maintain release tooling'], 'main'));
  assert.ok(!await analyze([]));
  assert.ok(!await analyze([manifest]));
  assert.ok(!await analyze(['chore: Release v1.159.1-dev.4 [skip ci]\n\nRelease notes', manifest]));
  assert.ok(!await analyze(['chore: sync v1.159.0 to dev [skip ci]']));
  assert.ok(!await analyze(['docs: internal [skip release]', manifest]));
});

function fixture(t) {
  const root = mkdtempSync(join(tmpdir(), 'bundle-test-'));
  t.after(() => rmSync(root, { recursive: true, force: true }));
  const cwd = join(root, 'work');
  const remote = join(root, 'remote.git');
  const env = {
    ...process.env, GITHUB_REPOSITORY: 'example/patches', GIT_ALLOW_PROTOCOL: 'file',
    GITHUB_OUTPUT: join(root, 'output'),
    GIT_CONFIG_GLOBAL: join(root, 'gitconfig'), GIT_CONFIG_NOSYSTEM: '1',
    GIT_AUTHOR_NAME: 'Test', GIT_AUTHOR_EMAIL: 'test@example.invalid',
    GIT_COMMITTER_NAME: 'Test', GIT_COMMITTER_EMAIL: 'test@example.invalid',
  };
  execFileSync('git', ['init', '-q', '-b', 'main', '--bare', remote], { env });
  execFileSync('git', ['init', '-q', '-b', 'main', cwd], { env });
  const git = (...args) => execFileSync('git', args, { cwd, env, encoding: 'utf8' }).trim();
  git('remote', 'add', 'origin', remote);
  git('commit', '--allow-empty', '-m', 'baseline');
  git('push', '-q', 'origin', 'main');
  git('switch', '-q', '-c', 'dev');
  git('commit', '--allow-empty', '-m', 'new dev work');
  const dev = git('rev-parse', 'HEAD');
  git('push', '-q', 'origin', 'dev');
  git('switch', '-q', 'main');
  return { cwd, remote, env, git, dev };
}

test('stop before publication if dev moves during preparation, but fail on invalid inputs', t => {
  const { cwd, env, git, dev } = fixture(t);
  git('switch', '-q', 'dev');
  const ctx = { cwd, branch: { name: 'dev' }, env: { ...env, GITHUB_REF: 'refs/heads/dev', GITHUB_SHA: dev } };
  verifyReleaseHead(ctx);
  assert.throws(() => verifyReleaseHead({ ...ctx, env: {} }), /mismatched/);
  assert.throws(() => verifyReleaseHead({ ...ctx, branch: { name: 'main' } }), /mismatched/);
  git('commit', '--allow-empty', '-m', 'concurrent dev change');
  assert.throws(() => verifyReleaseHead(ctx), /checkout differs/);
  git('push', '-q', 'origin', 'dev');
  git('switch', '-q', '--detach', dev);
  assert.throws(() => verifyReleaseHead(ctx), SupersededRelease);
  git('push', '-q', 'origin', '--delete', 'dev');
  assert.throws(() => verifyReleaseHead(ctx), error => !(error instanceof SupersededRelease));
  assert.equal(git('tag', '--list'), '');
});

test('track the last version per app and collect Vietnamese notes', () => {
  const previous = appVersions(null, [], '1.0.0');
  const next = appVersions(previous, ['extensions/locket/src/main/java/A.java',
    'patches/src/main/kotlin/app/zaxor/patches/photos/B.kt', 'extensions/zalo/src/test/java/C.java',
    'docs/x.md'], '1.1.0');
  assert.deepEqual(next, { zalo: '1.0.0', locket: '1.1.0', photos: '1.1.0', netflix: '1.0.0', capcut: '1.0.0', core: '1.0.0' });
  assert.equal(appVersions(next, ['patches/src/main/kotlin/app/zaxor/patches/shared/D.kt'], '1.2.0').core, '1.2.0');
  assert.deepEqual(vietnameseNotes([{ message: 'fix(zalo): a\n\nChangelog-vi: Sửa lỗi A' }, { message: 'fix: b' }]),
    ['### Tiếng Việt', '', '* **zalo:** Sửa lỗi A', '']);
});

test('publish the manifest after success and backmerge without losing dev work', t => {
  const { cwd, env, git, dev } = fixture(t);
  writeFileSync(join(cwd, 'morphe-signing.pub'), 'public-key\n');
  const nextRelease = { version: '1.0.1', gitTag: 'v1.0.1', notes: '  changes  ' };
  success({}, { cwd, env, nextRelease, branch: { name: 'main' } });
  const manifest = JSON.parse(readFileSync(join(cwd, 'patches-bundle.json'), 'utf8'));
  assert.equal(manifest.version, '1.0.1');
  assert.equal(manifest.public_key, 'public-key');
  assert.equal(manifest.description, 'changes');
  assert.equal(manifest.download_url, 'https://github.com/example/patches/releases/download/v1.0.1/patches-1.0.1.mpp');
  git('merge-base', '--is-ancestor', dev, 'origin/dev');
  git('merge-base', '--is-ancestor', 'origin/main', 'origin/dev');
  assert.equal(git('show', 'origin/main:patches-bundle.json'), git('show', 'origin/dev:patches-bundle.json'));
});

test('dirty Gradle outputs stay local even if dev changed the same tracked file', t => {
  const { cwd, env, git } = fixture(t);
  const file = join(cwd, 'generated.txt');
  writeFileSync(file, 'stable\n');
  git('add', 'generated.txt');
  git('commit', '-m', 'stable build');
  git('push', '-q', 'origin', 'main');
  git('switch', '-q', 'dev');
  git('merge', '--no-edit', 'main');
  writeFileSync(file, 'dev\n');
  git('commit', '-am', 'dev build');
  git('push', '-q', 'origin', 'dev');
  git('switch', '-q', 'main');
  writeFileSync(file, 'local build output\n');
  const nextRelease = { version: '1.2.0', gitTag: 'v1.2.0', notes: 'changes' };
  success({}, { cwd, env, nextRelease, branch: { name: 'main' } });
  assert.equal(readFileSync(file, 'utf8'), 'local build output\n');
  assert.equal(git('show', 'origin/main:generated.txt'), 'stable');
  assert.equal(git('show', 'origin/dev:generated.txt'), 'dev');
  assert.equal(git('show', 'origin/main:patches-bundle.json'), git('show', 'origin/dev:patches-bundle.json'));
  assert.match(readFileSync(env.GITHUB_OUTPUT, 'utf8'), /new_release_published=true\nnew_release_git_tag=v1.2.0\nversion=1.2.0/);
});

test('a metadata push failure still leaves the published artifact available for attestation', t => {
  const { cwd, env, git } = fixture(t);
  git('switch', '-q', 'dev');
  git('remote', 'remove', 'origin');
  const nextRelease = { version: '1.2.1-dev.1', gitTag: 'v1.2.1-dev.1', notes: 'changes' };
  assert.throws(() => success({}, { cwd, env, nextRelease, branch: { name: 'dev' } }), /git pull/);
  assert.match(readFileSync(env.GITHUB_OUTPUT, 'utf8'), /new_release_published=true\nnew_release_git_tag=v1.2.1-dev.1\nversion=1.2.1-dev.1/);
});

test('the core engine calculates a dev prerelease against a local Git remote', async t => {
  const { cwd, env, git, remote } = fixture(t);
  git('tag', 'v1.0.0');
  git('push', '-q', 'origin', 'v1.0.0');
  git('switch', '-q', 'dev');
  git('commit', '--allow-empty', '-m', 'fix: release regression');
  git('push', '-q', 'origin', 'dev');
  const { context, plugins } = await loadRelease({
    cwd: process.cwd(), env, stdout: process.stdout, stderr: process.stderr,
    envCi: { branch: 'dev', isPr: false },
  }, { repositoryUrl: pathToFileURL(remote).href, dryRun: true });
  // Exercise Git history and release rules without remote service calls.
  const result = await release({
    context: { ...context, cwd },
    plugins: { ...plugins, verifyConditions: async () => {}, fail: async () => {} },
  });
  assert.equal(result.nextRelease.gitTag, 'v1.0.1-dev.1');
  assert.match(result.nextRelease.notes, /release regression/);
  assert.equal(git('tag', '--list'), 'v1.0.0');
});

test('track both release channels without confusing a prerelease with stable', () => {
  const state = { active_dev_cycle: { promotion_policy: 'observe' } };
  const item = (version, dev) => ({
    tag_name: 'v' + version, published_at: '2026-12-15T00:00:00Z', prerelease: dev,
    assets: [{ name: 'patches-' + version + '.mpp', size: 3,
      digest: 'sha256:ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad' }],
  });
  const main = item('1.0.0', false);
  const dev = item('1.1.0-dev.1', true);
  recordRelease(state, main, 'a'.repeat(40), Buffer.from('abc'), 'main');
  recordRelease(state, dev, 'b'.repeat(40), Buffer.from('abc'), 'dev', 'pr-url');
  assert.equal(state.latest_stable_release.tag, 'v1.0.0');
  assert.equal(state.latest_dev_release.tag, 'v1.1.0-dev.1');
  assert.equal(state.active_dev_cycle.pull_request, 'pr-url');
  assert.throws(() => recordRelease(state, dev, 'a'.repeat(40), Buffer.from('abc'), 'main'));
  assert.throws(() => recordRelease(state, main, 'a'.repeat(40), Buffer.from('abd'), 'main'));
  recordRelease(state, item('1.1.0', false), 'c'.repeat(40), Buffer.from('abc'), 'main');
  assert.equal(state.active_dev_cycle.pull_request, null);
  assert.equal(state.latest_stable_release.tag, 'v1.1.0');
});

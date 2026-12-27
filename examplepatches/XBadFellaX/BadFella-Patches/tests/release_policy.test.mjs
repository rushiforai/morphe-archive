import assert from 'node:assert/strict';
import { readdirSync, readFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import { test } from 'node:test';
import { cosmiconfig } from 'cosmiconfig';
import { analyzeCommits } from '@semantic-release/commit-analyzer';
import { generateNotes } from '../tools/public-release-notes.mjs';

const cwd = fileURLToPath(new URL('..', import.meta.url));
const { config } = await cosmiconfig('release').load(fileURLToPath(new URL('../.releaserc', import.meta.url)));
const options = config.plugins.find(plugin => Array.isArray(plugin) && plugin[0] === '@semantic-release/commit-analyzer')[1];

async function releaseType(messages) {
  return analyzeCommits(options, {
    cwd,
    commits: messages.map((message, index) => ({ hash: String(index), message })),
    logger: { log() {} },
  });
}

for (const [message, expected] of [
  ['fix(peptalk): correct anchor validation', 'patch'],
  ['feat(peptalk): add a genuinely new capability', 'minor'],
  ['feat: add support for a new app', 'minor'],
  ['bump(peptalk): support a compatible app update', 'patch'],
  ['perf(peptalk): reduce patching work', 'patch'],
  ['fix(peptalk): migrate configuration\n\nBREAKING CHANGE: old configuration is no longer accepted', 'major'],
  ['feat(peptalk)!: remove legacy support', 'major'],
  ['fix!: require the new source format', 'major'],
  ['build(Needs bump): update the bundled runtime', 'patch'],
  ['docs: explain the release process', null],
  ['test: cover release classification', null],
  ['chore(release): update release tooling', null],
]) {
  test(`${message.split('\n')[0]} -> ${expected ?? 'no release'}`, async () => {
    assert.equal(await releaseType([message]), expected);
  });
}

test('one bundle release uses the highest required bump across apps and commits', async () => {
  assert.equal(await releaseType(['fix(peptalk): correct validation', 'feat(emby): add a new option']), 'minor');
  assert.equal(await releaseType(['feat(peptalk): add an option', 'fix(emby)!: remove an incompatible setting']), 'major');
});

test('public release notes keep only the public part of pending updates', async () => {
  const notesConfig = config.plugins.find(plugin => Array.isArray(plugin) && plugin[0] === './tools/public-release-notes.mjs')[1];
  const mixed = { hash: 'a2e7d279e173b779706e52009b6442a62a62e6a4', message: 'fix(ticktick): support 8.3.2.0 and verify another app' };
  const excluded = { hash: '6482a20989bcd2636af9b7a3b221820f350bb78e', message: 'fix(example): support another app' };
  const unrelated = { hash: '0000000000000000000000000000000000000001', message: 'fix(emby): improve playback' };
  const notes = await generateNotes(notesConfig, {
    cwd,
    commits: [mixed, excluded, unrelated],
    lastRelease: { gitTag: 'v1.7.1' },
    nextRelease: { gitTag: 'v1.7.2', version: '1.7.2' },
    options: { repositoryUrl: 'https://github.com/XBadFellaX/BadFella-Patches.git' },
  });
  assert.match(notes, /support 8\.3\.2\.0/);
  assert.match(notes, /improve playback/);
  assert.doesNotMatch(notes, /another app/);
});

test('release notes name every app the way Morphe Manager matches it', async () => {
  const notesConfig = config.plugins.find(plugin => Array.isArray(plugin) && plugin[0] === './tools/public-release-notes.mjs')[1];
  const modules = readdirSync(new URL('../patches/src/main/kotlin/app/badfella/patches', import.meta.url))
    .filter(name => name !== 'util');
  const catalog = JSON.parse(readFileSync(new URL('../patches-list.json', import.meta.url)));
  const apps = new Map(catalog.patches.flatMap(patch => patch.compatiblePackages ?? [])
    .map(app => [app.packageName, app.name]));
  const notes = await generateNotes(notesConfig, {
    cwd,
    commits: modules.map((module, index) => ({ hash: String(index).padStart(40, '0'), message: `fix(${module}): change ${module}` })),
    lastRelease: { gitTag: 'v1.0.0' },
    nextRelease: { gitTag: 'v1.0.1', version: '1.0.1' },
    options: { repositoryUrl: 'https://github.com/XBadFellaX/BadFella-Patches.git' },
  });
  // Manager compares letters and digits only, against the app name or a segment of its package.
  const key = text => text.toLowerCase().replace(/[^a-z0-9]/g, '');
  const known = new Set([...apps].flatMap(([pkg, name]) => [key(name), ...pkg.split('.').map(key)]));
  const scopes = [...notes.matchAll(/^\* \*\*(.+?):\*\*/gm)].map(match => match[1]);
  assert.equal(scopes.length, modules.length);
  assert.deepEqual(scopes.filter(scope => !known.has(key(scope))), []);
});

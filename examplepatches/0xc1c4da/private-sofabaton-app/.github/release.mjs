import assert from 'node:assert/strict';
import { execFileSync } from 'node:child_process';
import { createHash } from 'node:crypto';
import { copyFileSync, existsSync, mkdirSync, readFileSync, writeFileSync } from 'node:fs';
import { CommitParser } from 'conventional-commits-parser';
import semver from 'semver';

export const repo = '0xc1c4da/private-sofabaton-app';
export const read = file => readFileSync(file, 'utf8');
export const json = file => JSON.parse(read(file));
export const sha256 = file => createHash('sha256').update(readFileSync(file)).digest('hex');
const config = json('.releaserc');
export const [stable, preview] = config.branches;
export const titles = [
  'Privacy baseline',
  'Manual updates',
  'IR & Bluetooth catalogues',
  'Lighting integrations',
  'Encrypted local backup & restore',
  'Account-free setup',
];
export const optIn = 'Account-free setup';
const certificate = '9982b022ea70284211a7a53a0e7fba95ed3351d2f124a1542a834ae2450d3a3f';

export function catalogMarkdown({ version, patches }, expected) {
  assert.equal(version, expected, 'stale catalog version');
  assert.deepEqual(patches.map(p => p.name).sort(), [...titles].sort(), 'unexpected picker entries');
  const lines = titles.map(name => {
    const patch = patches.find(p => p.name === name);
    assert.equal(patch.default, name !== optIn, name);
    for (const field of ['category', 'description']) {
      assert.equal(typeof patch[field], 'string', `${name}: ${field}`);
      assert(patch[field].trim() && !/[\r\n<>]/.test(patch[field]), `${name}: invalid ${field}`);
    }
    assert.equal(patch.compatiblePackages.length, 1);
    const [app] = patch.compatiblePackages;
    assert.equal(app.packageName, 'www.romateck.com.u1');
    assert.equal(app.apkFileType, 'APK_REQUIRED');
    assert.deepEqual(app.signatures, [certificate]);
    assert.equal(app.targets.length, 1);
    const [target] = app.targets;
    assert.equal(target.version, '4.1.6');
    assert.equal(target.minSdk, 26);
    assert.deepEqual(target.versionCodes, { ARM64_V8A: 167, ARMEABI_V7A: 167 });
    return `- **${name}** (${patch.category}) — ${patch.description}`;
  });
  return `SofaBaton 4.1.6 (167) · Bundle ${version} · Five selected by default · ${optIn} is opt-in\n\n${lines.join('\n')}`;
}

export function replaceCatalog(readme, markdown) {
  const start = '<!-- BEGIN MORPHE PATCHES -->';
  const end = '<!-- END MORPHE PATCHES -->';
  for (const marker of [start, end]) assert.equal(readme.split(marker).length, 2, marker);
  const left = readme.indexOf(start) + start.length;
  const right = readme.indexOf(end);
  assert(left < right, 'reversed README markers');
  return `${readme.slice(0, left)}\n\n${markdown}\n\n${readme.slice(right)}`;
}

export function generateCatalog(file, version) {
  const markdown = catalogMarkdown(json(file), version);
  writeFileSync('README.md', replaceCatalog(read('README.md'), markdown));
}

const tagOf = version => config.tagFormat.replace('${version}', version);
const git = (...args) => execFileSync('git', args, { encoding: 'utf8' }).trim();
const tags = (...options) => git('tag', '--list', ...options).split('\n')
  .filter(tag => /^v\d+\.\d+\.\d+(-dev\.[1-9]\d*)?$/.test(tag) && semver.valid(tag))
  .map(tag => semver.valid(tag)).sort(semver.rcompare);

export function nextRelease(branch, base, previous, messages) {
  assert([stable, preview.name].includes(branch), 'invalid channel');
  const parser = new CommitParser({
    headerPattern: /^(\w+)(?:\(([^)]+)\))?!?: (.+)$/,
    breakingHeaderPattern: /^(\w+)(?:\(([^)]+)\))?!: (.+)$/,
    noteKeywords: ['BREAKING CHANGE', 'BREAKING-CHANGE'],
  });
  const levels = ['patch', 'minor', 'major'];
  let bump = -1;
  const notes = [];
  for (const message of messages) {
    const commit = parser.parse(message);
    const buildBump = commit.type === 'build' && commit.scope === 'Needs bump';
    const level = commit.notes.length ? 'major' : buildBump ? 'patch' : config.releaseRules[commit.type];
    if (!levels.includes(level)) continue;
    bump = Math.max(bump, levels.indexOf(level));
    notes.push(`- ${commit.header}`);
    for (const note of commit.notes) notes.push(`  - Breaking: ${note.text.replace(/\s+/g, ' ')}`);
  }
  assert(bump >= 0, 'no releasable Conventional Commits');
  let version = base ? semver.inc(base, levels[bump]) : config.initialVersion;
  if (branch === preview.name) {
    const prefix = `${version}-${preview.prerelease}.`;
    version = previous?.startsWith(prefix) ? semver.inc(previous, 'prerelease') : `${prefix}1`;
  }
  return { version, tag: tagOf(version), description: notes.join('\n') };
}

export function plan() {
  const { GITHUB_REF_NAME: branch, GITHUB_SHA: sha } = process.env;
  assert.equal(git('rev-parse', 'HEAD'), sha);
  const known = tags();
  const merged = tags('--merged', 'HEAD');
  const base = known.find(v => !semver.prerelease(v));
  assert(!base || merged.includes(base), 'sync the latest stable tag before releasing');
  const previewTag = known.find(v => semver.prerelease(v) && (!base || semver.gt(v, base)));
  const previous = branch === stable ? undefined : previewTag;
  assert(!previous || merged.includes(previous), 'dev history is stale');
  const messages = after => git('log', '--format=%B%x00', '--no-merges',
    after ? `${tagOf(after)}..HEAD` : 'HEAD').split('\0').map(s => s.trim()).filter(Boolean);
  // Accumulate the bump since stable, but don't release a dev build for docs-only changes.
  const release = nextRelease(branch, base, previous, messages(base));
  if (previous) {
    release.description = nextRelease(branch, base, previous, messages(previous)).description;
    assert(semver.gt(release.version, previous), 'dev version did not advance');
  }
  assert(!known.includes(release.version), 'release tag already exists');
  return { ...release, branch, sha, asset: `patches-${release.version}.mpp` };
}

export function setVersion(version) {
  const properties = read('gradle.properties');
  assert.equal(properties.match(/^version=.+$/gm)?.length, 1);
  writeFileSync('gradle.properties', properties.replace(/^version=.+$/m, `version=${version}`));
}

export function verify(file, signed = true) {
  execFileSync('java', ['-cp', process.env.MORPHE_CLI, '.github/VerifyBundle.java', file,
    ...(signed ? ['morphe-signing.pub'] : [])], { stdio: 'inherit' });
}

export function releaseNotes({ tag, description }) {
  const library = read('gradle/libs.versions.toml').match(/^morphe-patches-library = "([^"]+)"$/m)[1];
  return `${description}\n\n[Patch source and build scripts](https://github.com/${repo}/tree/${tag}) · ` +
    `[Morphe Patches Library source](https://github.com/MorpheApp/morphe-patches-library/tree/v${library}) · ` +
    `[GPLv3 or later](https://github.com/${repo}/blob/${tag}/LICENSE) · ` +
    `[Notices](https://github.com/${repo}/blob/${tag}/NOTICE)`;
}

if (import.meta.main) {
  const mode = process.argv[2];
  if (mode === 'prepare') {
    assert(existsSync('morphe-signing.pub'), 'missing project public key');
    assert(existsSync('release-signing.asc'), 'missing public OpenPGP certificate');
    assert.match(read('LICENSE'), /GNU GENERAL PUBLIC LICENSE\s+Version 3, 29 June 2007/);
    assert.match(read('NOTICE'), /SPDX-License-Identifier: GPL-3.0-or-later/);
    setVersion(plan().version);
  } else {
    const version = read('gradle.properties').match(/^version=(.+)$/m)[1];
    assert.equal(semver.valid(version), version);
    generateCatalog('patches-list.json', version);
    if (mode !== 'catalog') {
      assert(['stage', 'pr'].includes(mode));
      const asset = `patches-${version}.mpp`;
      const file = `patches/build/libs/${asset}`;
      verify(file, mode === 'stage');
      mkdirSync('out/candidate', { recursive: true });
      copyFileSync(file, `out/candidate/${asset}`);
      if (mode === 'stage') {
        const release = plan();
        assert.equal(version, release.version);
        copyFileSync('patches-list.json', 'out/candidate/patches-list.json');
        const digest = sha256(file);
        writeFileSync(`out/candidate/${asset}.sha256`, `${digest}  ${asset}\n`);
        writeFileSync(process.env.GITHUB_STEP_SUMMARY,
          `Signed ${release.tag} from ${release.sha} on ${release.branch}\n\nSHA-256: \`${digest}\`\n`);
      }
    }
  }
}

#!/usr/bin/env node
'use strict';

const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');

async function main() {
  const root = path.resolve(__dirname, '../..');
  const config = JSON.parse(fs.readFileSync(path.join(root, '.releaserc'), 'utf8'));
  const noteConfig = config.plugins.find((plugin) =>
    Array.isArray(plugin) && plugin[0] === './.github/scripts/release-notes.cjs')[1];
  const { generateNotes } = require('./release-notes.cjs');
  // Historical signed-off note files are immutable. New approvals and the
  // published changelog must already be Manager-readable, even in adapters
  // that intentionally bypass semantic-release.
  const headings = /^## v2\.5\.2 /m;
  const changelog = fs.readFileSync(path.join(root, 'CHANGELOG.md'), 'utf8');
  const boundary = changelog.search(headings);
  assert.ok(boundary > 0, 'Missing changelog repair boundary');
  const checkScopes = (text, label) => {
    const bullets = text.split('\n').filter(line => /^[-*+] /.test(line));
    assert.ok(bullets.length && bullets.every(line => /^[-*+] \*\*nicoid:\*\* \S/.test(line)),
      'Unscoped Morphe note: ' + label);
  };
  checkScopes(changelog.slice(0, boundary), 'CHANGELOG');
  checkScopes(JSON.parse(fs.readFileSync(path.join(root, 'patches-bundle.json'), 'utf8')).description, 'bundle');
  const noteDir = path.join(root, '.github/release-notes');
  for (const name of fs.readdirSync(noteDir)) {
    const m = /^v(\d+)\.(\d+)\.(\d+)\.md$/.exec(name);
    if (!m) continue;
    const [major, minor, patch] = m.slice(1).map(Number);
    if (major > 2 || (major === 2 && (minor > 7 || (minor === 7 && patch > 0)))) {
      checkScopes(fs.readFileSync(path.join(noteDir, name), 'utf8'), name);
    }
  }
  const messages = [
    'feat: add regression test for streaming comments',
    'fix: preserve playback controls',
    'perf: reduce redundant calls',
    'build: refresh release tooling',
  ];
  const commits = messages.map((message, index) => ({
    message, hash: String(index + 1).repeat(40),
  }));
  const notes = await generateNotes(noteConfig, {
    cwd: root,
    options: { repositoryUrl: 'https://github.com/chikuwadon/nicoid-re-patches.git' },
    lastRelease: { gitTag: 'v2.0.5', version: '2.0.5' },
    nextRelease: { gitTag: 'v99.0.0', version: '99.0.0' },
    commits,
  });
  for (const expected of [
    '✨ New Features', '🐛 Bug Fixes', '🔧 Improvements',
    'add regression test for streaming comments', 'preserve playback controls',
    'reduce redundant calls',
  ]) {
    assert.ok(notes.includes(expected), 'Missing release-note content: ' + expected);
  }
  assert.ok(!notes.includes('refresh release tooling'), 'Hidden build change must not be displayed');
  assert.ok(notes.startsWith('## 99.0.0 ('), 'Morphe release note heading changed');

  const semanticRelease = await import('semantic-release');
  assert.equal(typeof semanticRelease.default, 'function');

  const mod = await import('@MorpheApp/changelog');
  assert.equal(typeof mod.prepare, 'function');
  assert.equal(typeof mod.verifyConditions, 'function');
  const temp = fs.mkdtempSync(path.join(os.tmpdir(), 'nicoid-release-tools-'));
  try {
    // Prepared notes may already be scoped or may use the former plain prefix.
    const noteDir = path.join(temp, '.github/release-notes');
    fs.mkdirSync(noteDir, { recursive: true });
    fs.writeFileSync(path.join(noteDir, 'v99.0.1.md'), '## v99.0.1\n\n- nicoid: One\n* **nicoid:** Two\n- Three\n');
    const scoped = await generateNotes(noteConfig, { cwd: temp, nextRelease: { version: '99.0.1' } });
    assert.deepEqual(scoped.split('\n').filter(s => s.startsWith('* ')),
      ['* **nicoid:** One', '* **nicoid:** Two', '* **nicoid:** Three']);
    const pluginOptions = config.plugins.find((plugin) =>
      Array.isArray(plugin) && plugin[0] === '@MorpheApp/changelog')[1];
    const context = {
      cwd: temp,
      options: { repositoryUrl: 'https://github.com/chikuwadon/nicoid-re-patches.git' },
      nextRelease: { version: '2.0.6', notes: '## 2.0.6 (2026-11-16)\n\n* **nicoid:** test changelog' },
      logger: { log() {} },
    };
    await mod.verifyConditions(pluginOptions, context);
    await mod.prepare(pluginOptions, context);
    const bundlePath = path.join(temp, 'patches-bundle.json');
    const release = JSON.parse(fs.readFileSync(bundlePath, 'utf8'));
    assert.equal(release.version, '2.0.6');
    assert.equal(release.download_url,
      'https://github.com/chikuwadon/nicoid-re-patches/releases/download/v2.0.6/patches-2.0.6.mpp');
    assert.equal(release.signature_download_url, '');
    assert.ok(release.description.includes('test changelog'));
    assert.ok(fs.readFileSync(path.join(temp, 'CHANGELOG.md'), 'utf8').includes('test changelog'));
  } finally {
    fs.rmSync(temp, { recursive: true, force: true });
  }
  console.log('PASS: peer-compatible release plugins, fallback notes and Morphe bundle metadata');
}

main().catch((error) => {
  console.error(error);
  process.exitCode = 1;
});

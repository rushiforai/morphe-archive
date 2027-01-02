#!/usr/bin/env node
'use strict';

// Verify the release tooling's unused npm publication plugin stays disabled.
// The upstream semantic-release dependency otherwise bundles an entire npm CLI,
// including minimatch <11.0.1 (GHSA-g3hv-75wg-m249).
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');

const root = path.resolve(__dirname, '../..');
const json = relative => JSON.parse(fs.readFileSync(path.join(root, relative), 'utf8'));
const pkg = json('package.json');
const lock = json('package-lock.json');
const config = json('.releaserc');
const stubPath = '.github/stubs/semantic-release-npm-disabled';
const stub = json(stubPath + '/package.json');
const plugins = config.plugins.map(plugin => Array.isArray(plugin) ? plugin[0] : plugin);

assert.ok(!plugins.includes('@semantic-release/npm'),
  'The project must not enable npm registry publishing without a separate review');
assert.equal(pkg.devDependencies['@semantic-release/npm'], 'file:./' + stubPath,
  'Unused npm publication plugin must be replaced by a local stub');
assert.equal(pkg.overrides['@semantic-release/npm'], undefined,
  'Do not use an npm override to substitute the unused plugin');
assert.equal(pkg.overrides.npm, undefined,
  'Do not force an unused, bundled npm CLI into the dependency tree');
assert.equal(stub.name, '@semantic-release/npm');
assert.equal(stub.private, true);
assert.equal(lock.packages[''].overrides, undefined);
assert.equal(lock.packages['node_modules/npm'], undefined,
  'Unused npm CLI still installed: regenerate the lockfile and investigate');
assert.equal(lock.packages['node_modules/@semantic-release/npm']?.link, true,
  'The unused npm plugin must resolve to the reviewed local stub');

// npm may resolve incompatible plugin versions in nested node_modules while
// keeping the root stub intact. Check all lockfile locations, not just the root.
const npmCliPaths = Object.keys(lock.packages).filter(p =>
  /(^|\/)node_modules\/npm$/.test(p));
assert.deepEqual(npmCliPaths, [],
  'Unused npm CLI installed in the dependency tree');
const npmPluginPaths = Object.keys(lock.packages).filter(p =>
  /(^|\/)node_modules\/@semantic-release\/npm$/.test(p));
assert.deepEqual(npmPluginPaths, ['node_modules/@semantic-release/npm'],
  'A second npm publishing plugin bypasses the reviewed stub');
assert.equal(lock.packages['node_modules/@semantic-release/npm'].resolved, stubPath,
  'The npm publishing plugin must link to the reviewed stub path');
assert.equal(lock.packages[stubPath]?.version, stub.version,
  'The disabled plugin version must match its locked local metadata');

// GHSA-g3hv-75wg-m249: all versions >=7.0.0 and <11.0.1 are affected.
const isAffectedMinimatch = version => {
  const numbers = (version || '').split('.').map(Number);
  if (numbers.length < 3 || numbers.slice(0, 3).some(n => !Number.isInteger(n))) return true;
  const [major, minor, patch] = numbers;
  return major >= 7 && (major < 11 || (major === 11 && minor === 0 && patch < 1));
};
const affected = Object.entries(lock.packages)
  .filter(([name, entry]) => name.endsWith('/minimatch') && isAffectedMinimatch(entry.version))
  .map(([name]) => name);
assert.deepEqual(affected, [],
  'Unpatched minimatch detected in the dependency lockfile');

// GHSA-2xrw-5p2q-h55j: reject every affected js-yaml copy, including
// nested packages. Let the owning plugin resolve its compatible major.
assert.equal(pkg.overrides['js-yaml'], undefined,
  'Do not replace the owning plugin\'s js-yaml dependency with a root override');
const isAffectedJsYaml = version => {
  const match = /^(\d+)\.(\d+)\.(\d+)$/.exec(version || '');
  if (!match) return true;
  const [, major, minor, patch] = match.map(Number);
  return (major === 3 && (minor < 15 || (minor === 15 && patch < 3))) ||
         (major === 4 && (minor < 3 || (minor === 3 && patch < 3)));
};
const affectedJsYaml = Object.entries(lock.packages)
  .filter(([name, entry]) => /(^|\/)node_modules\/js-yaml$/.test(name) &&
    isAffectedJsYaml(entry.version))
  .map(([name]) => name);
assert.deepEqual(affectedJsYaml, [],
  'Unpatched js-yaml detected in the dependency lockfile');

const installedPlugin = path.join(root, 'node_modules/@semantic-release/npm/package.json');
if (fs.existsSync(installedPlugin)) {
  assert.equal(JSON.parse(fs.readFileSync(installedPlugin, 'utf8')).private, true,
    'The installed npm plugin must match the local disabled stub');
}

console.log('PASS: unused npm publication plugin disabled, no bundled npm CLI or vulnerable minimatch/js-yaml');

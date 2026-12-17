// scripts/tests/ReleaseToolingTest.mjs
// Guards the release toolchain contract that cannot be exercised by the bundle build: no
// semantic-release plugin may re-introduce a peer-range pin that blocks the release tree.
// The Gradle version stamp lives in @semantic-release/exec now, so its prepare/publish hooks
// are asserted here as well.
//
// Run: node scripts/tests/ReleaseToolingTest.mjs

import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const REPO_ROOT = path.resolve(__dirname, '..', '..');

let failures = 0;

function check(what, ok) {
  if (!ok) failures++;
  console.log((ok ? '  ok   ' : '  FAIL ') + what);
}

function contains(what, haystack, needle) {
  check(`${what}: contains ${JSON.stringify(needle)}`, haystack.includes(needle));
}

const packageJson = JSON.parse(fs.readFileSync(path.join(REPO_ROOT, 'package.json'), 'utf8'));
const devDependencies = packageJson.devDependencies || {};

check(
  'semantic-release resolves the 26 line',
  /^\^26\./.test(devDependencies['semantic-release'] || '')
);
check(
  'semantic-release/exec resolves the 26-compatible line',
  /^\^8\./.test(devDependencies['@semantic-release/exec'] || '')
);
check(
  'semantic-release/git resolves the 26-compatible line',
  /^\^12\./.test(devDependencies['@semantic-release/git'] || '')
);
check(
  'the old gradle-semantic-release-plugin is not a dependency',
  !Object.hasOwn(devDependencies, 'gradle-semantic-release-plugin')
);
check(
  'backmerge uses the semantic-release 26-compatible plugin',
  /^\^1\./.test(devDependencies['@kilianpaquier/semantic-release-backmerge'] || '') &&
    !Object.hasOwn(devDependencies, '@cleyrop-org/semantic-release-backmerge')
);

const config = (await import(pathToFileURL(path.join(REPO_ROOT, '.releaserc.js')).href)).default;
const pluginNames = config.plugins.map((plugin) => (Array.isArray(plugin) ? plugin[0] : plugin));
check(
  'the old gradle-semantic-release-plugin is not in .releaserc.js',
  !pluginNames.includes('gradle-semantic-release-plugin')
);
check(
  'the incompatible Cleyrop backmerge plugin is not in .releaserc.js',
  !pluginNames.includes('@cleyrop-org/semantic-release-backmerge')
);

const execEntry = config.plugins.find(
  (plugin) => Array.isArray(plugin) && plugin[0] === '@semantic-release/exec'
);
check('@semantic-release/exec is configured', Boolean(execEntry));
if (execEntry) {
  const exec = execEntry[1] || {};
  check(
    'exec verification script exists',
    fs.existsSync(path.join(REPO_ROOT, '.github', 'scripts', 'verify-release-gradle.mjs'))
  );
  check(
    'exec verifies the Gradle wrapper and gradle.properties',
    exec.verifyConditionsCmd === 'node .github/scripts/verify-release-gradle.mjs'
  );
  check('exec prepares the release', typeof exec.prepareCmd === 'string');
  if (typeof exec.prepareCmd === 'string') {
    contains('prepare stamps gradle.properties', exec.prepareCmd, 'gradle.properties');
    contains('prepare substitutes the next version', exec.prepareCmd, '${nextRelease.version}');
    contains('prepare verifies the stamped version', exec.prepareCmd, 'grep -q');
    contains('prepare regenerates the patch list', exec.prepareCmd, './gradlew generatePatchesList');
  }
  check(
    'exec publishes through Gradle and restores post-publish tracked files',
    exec.publishCmd === './gradlew publish -q && git checkout -- .'
  );
}

const backmergeEntry = config.plugins.find(
  (plugin) => Array.isArray(plugin) && plugin[0] === '@kilianpaquier/semantic-release-backmerge'
);
check('the 26-compatible backmerge plugin is configured', Boolean(backmergeEntry));
if (backmergeEntry) {
  const backmerge = backmergeEntry[1] || {};
  check(
    'backmerge targets main -> develop with anchored patterns',
    Array.isArray(backmerge.targets) &&
      backmerge.targets.some(
        (target) => target.from === '^main$' && target.to === '^develop$'
      )
  );
  check('backmerge uses the GitHub platform', backmerge.platform === 'github');
}

console.log(
  failures === 0
    ? 'ReleaseToolingTest: OK (every expectation held)'
    : `ReleaseToolingTest: ${failures} FAILURE(S)`
);
if (failures > 0) process.exitCode = 1;

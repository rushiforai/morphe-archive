// scripts/tests/ReleaseNotesTest.mjs
// Headless check of the release-notes preset on synthetic commits. The real release-notes-
// generator and the real preset are exercised together, so a change to the preset's scope
// filtering, app labels, body summaries or section order fails here instead of in the next
// release body.
//
// Run: node scripts/tests/ReleaseNotesTest.mjs

import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const REPO_ROOT = path.resolve(__dirname, '..', '..');

const generatorEntry = [
  'node_modules/@semantic-release/release-notes-generator/index.js',
  'node_modules/semantic-release/node_modules/@semantic-release/release-notes-generator/index.js',
]
  .map((entry) => path.join(REPO_ROOT, entry))
  .find((entry) => fs.existsSync(entry));
if (!generatorEntry) throw new Error('release-notes-generator is not installed');

const { generateNotes } = await import(pathToFileURL(generatorEntry).href);

let failures = 0;

function check(what, ok) {
  if (!ok) failures++;
  console.log((ok ? '  ok   ' : '  FAIL ') + what);
}

function contains(what, haystack, needle) {
  const ok = haystack.includes(needle);
  check(ok ? what : `${what}: ${JSON.stringify(needle)} not found in:\n${haystack}`, ok);
}

const commits = [
  {
    hash: 'a'.repeat(40),
    message:
      'feat: Support YouTube VR 1.93.10\n\n' +
      'Re-anchor every fingerprint against the new build.\n\n' +
      '- The first detail is user facing.\n' +
      '- This second detail is not shown.',
  },
  {
    hash: 'b'.repeat(40),
    message:
      'fix(sponsorblock): Keep the skip button in sync\n\n' +
      'Review round on the seek fix:\n\n' +
      '- **HIGH:** Skip steps bypassed the wrapper hook. The cache is now cleared.\n',
  },
  {
    hash: 'c'.repeat(40),
    message: 'fix(ci): Internal pipeline work',
  },
  {
    hash: 'd'.repeat(40),
    message: 'build(deps): bump a package',
  },
];

const notes = await generateNotes(
  { config: path.join(REPO_ROOT, '.github', 'scripts', 'changelog-preset.mjs') },
  {
    options: { repositoryUrl: 'https://github.com/commit-regrets/morphe-youtube-vr-patches.git' },
    branch: { type: 'release' },
    commits,
    releases: [],
    cwd: REPO_ROOT,
    lastRelease: { version: '1.32.0', gitTag: 'v1.32.0', gitHead: 'a' },
    nextRelease: { type: 'minor', version: '1.33.0', gitTag: 'v1.33.0', gitHead: 'd' },
  }
);

check(
  'sections put New Features before Bug Fixes',
  notes.indexOf('### ✨ New Features') >= 0 &&
    notes.indexOf('### ✨ New Features') < notes.indexOf('### 🐛 Bug Fixes')
);
contains(
  'unscoped commits get the app label',
  notes,
  '* **YouTube VR:** Support YouTube VR 1.93.10'
);
contains('a patch scope becomes its friendly label', notes, '* **SponsorBlock:** Keep the skip button in sync');
check('an internal scope is hidden even on a fix', !notes.includes('Internal pipeline work'));
check('a hidden type stays hidden', !notes.includes('bump a package'));
contains('a lead-in paragraph is skipped for its first detail', notes, 'Skip steps bypassed the wrapper hook.');
contains('the severity marker is stripped from the detail', notes, 'Skip steps bypassed the wrapper hook.');
check('the detail is not the lead-in', !notes.includes('Review round on the seek fix'));
check(
  'the body detail is a nested bullet',
  notes.includes('\n  - Skip steps bypassed the wrapper hook. The cache is now cleared.')
);
check(
  'the commit link stays on one line',
  notes.includes(
    `([bbbbbbb](https://github.com/commit-regrets/morphe-youtube-vr-patches/commit/${'b'.repeat(40)}))`
  )
);

console.log(
  failures === 0 ? 'ReleaseNotesTest: OK (every expectation held)' : `ReleaseNotesTest: ${failures} FAILURE(S)`
);
if (failures > 0) process.exitCode = 1;

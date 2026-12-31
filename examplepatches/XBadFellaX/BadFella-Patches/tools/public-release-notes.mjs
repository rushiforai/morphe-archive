import { generateNotes as generate } from '@semantic-release/release-notes-generator';

// Project pending public notes without changing the commits used for version calculation.
const noteMessages = new Map([
  ['6482a20989bcd2636af9b7a3b221820f350bb78e', null],
  ['a2e7d279e173b779706e52009b6442a62a62e6a4', 'fix(ticktick): support 8.3.2.0'],
  // These two subjects start with a byte-order mark, which the parser skips.
  ['75347bc1a55a5e0bd50ecfb1f21200a090e19b15', 'fix(ticktick): route Sign in with Google through MicroG on Android 14 and newer'],
  ['674af356d2d8efb7948d6ae918de282d15c052a4', null],
]);

// Morphe Manager badges an app only when a note's scope names it. These commit scopes do not match
// the app's name or package, so they are spelled out. tests/release_policy.test.mjs checks every module.
const appNames = new Map([
  ['brams', 'Brams Keyboard'],
  ['remoteatv', 'Remote for Android TV'],
  ['revolution', 'Torrent Search Revolution V2'],
]);

const nameApps = message => message.replace(/^(\w+)\(([^)]*)\)/, (_, type, scope) =>
  `${type}(${scope.split(',').map(part => appNames.get(part) ?? part).join(',')})`);

export async function generateNotes(options, context) {
  const commits = context.commits.flatMap(commit => {
    const message = noteMessages.has(commit.hash) ? noteMessages.get(commit.hash) : commit.message;
    return message ? [{ ...commit, message: nameApps(message) }] : [];
  });
  return generate(options, { ...context, commits });
}

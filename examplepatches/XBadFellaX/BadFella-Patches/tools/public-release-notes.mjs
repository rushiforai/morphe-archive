import { generateNotes as generate } from '@semantic-release/release-notes-generator';

// Project pending public notes without changing the commits used for version calculation.
const noteMessages = new Map([
  ['6482a20989bcd2636af9b7a3b221820f350bb78e', null],
  ['a2e7d279e173b779706e52009b6442a62a62e6a4', 'fix(ticktick): support 8.3.2.0'],
]);

export async function generateNotes(options, context) {
  const commits = context.commits.flatMap(commit => {
    if (!noteMessages.has(commit.hash)) return [commit];
    const message = noteMessages.get(commit.hash);
    return message ? [{ ...commit, message }] : [];
  });
  return generate(options, { ...context, commits });
}

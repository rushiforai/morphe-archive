const assert = require('node:assert/strict');
const { analyzeCommits } = require('../tools/semantic-analyzer.cjs');
(async () => {
  const check = async (messages, expected) => assert.equal(await analyzeCommits({}, {commits: messages.map(message => ({message}))}), expected);
  await check([], null); await check(['chore: update'], 'patch'); await check(['Merge branch dev'], 'patch');
  await check(['fix: bug'], 'patch'); await check(['feat: add'], 'minor');
  await check(['feat(scope)!: changes'], 'major'); await check(['refactor: change\n\nBREAKING CHANGE: changed'], 'major');
  await check(['feature: not a feat'], 'patch');
  console.log('Semantic analyzer tests passed.');
})().catch(e => { console.error(e); process.exitCode = 1; });

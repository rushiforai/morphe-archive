import assert from 'node:assert/strict'
import { analyzeCommits } from '@semantic-release/commit-analyzer'
import { generateNotes } from '@semantic-release/release-notes-generator'
import config from '../.releaserc.json' with { type: 'json' }

const plugins = Object.fromEntries(config.plugins)
const context = {
  cwd: process.cwd(),
  logger: { log() {} },
  options: { repositoryUrl: 'https://github.com/3kh0/slick-morphe' },
  lastRelease: { gitTag: 'v1.2.0', version: '1.2.0' },
  nextRelease: { gitTag: 'v1.3.0', version: '1.3.0' },
  commits: [],
}

for (const [message, expected] of [
  ['chore: release v1.2.0 [skip ci]', null],
  ['fix: Restore reaction avatars', 'patch'],
  ['perf: Load history faster', 'patch'],
  ['bump: Support Slack 26.12.20.0', 'patch'],
  ['feat: Add Voice Focus', 'minor'],
  ['feat!: Drop old preferences', 'major'],
]) {
  const commit = { message, hash: 'a'.repeat(40) }
  const result = await analyzeCommits(plugins['@semantic-release/commit-analyzer'], {
    ...context, commits: [commit],
  })
  assert.equal(result, expected, message)
  if (expected !== 'major') context.commits.push(commit)
}

const notes = await generateNotes(plugins['@semantic-release/release-notes-generator'], context)
assert.match(notes, /Slack support[\s\S]*Support Slack 26\.12\.20\.0/)
assert.match(notes, /Restore reaction avatars/)
assert.match(notes, /Add Voice Focus/)
assert.doesNotMatch(notes, /skip ci/)

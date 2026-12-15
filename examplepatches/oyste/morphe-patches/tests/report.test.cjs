const assert = require('node:assert/strict')
const test = require('node:test')
const report = require('../.github/scripts/report.cjs')

test('deduplicate failures, distinguish blocked downloads and close only monitor issues', async () => {
  const bot = { login: 'github-actions[bot]' }
  const records = [
    { number: 1, user: bot, body: 'Another workflow' },
    { number: 2, user: { login: 'someone' }, body: '<!-- slack-android-monitor -->' }
  ]
  const writes = []
  const github = {
    paginate: async () => records.filter(i => i.state !== 'closed'),
    rest: { issues: {
      create(data) {
        writes.push('create')
        records.push({ ...data, number: records.length + 1, user: bot })
      },
      update(data) {
        writes.push('update')
        Object.assign(records[data.issue_number - 1], data)
      }
    } }
  }
  const context = { repo: { owner: 'test', repo: 'test' }, runId: 1 }
  const failure = { RESULT: 'failure', TARGET: '26.12.20', REAL: 'failure' }
  await report(github, context, failure)
  assert.match(records[2].title, /blocked/)
  context.runId++
  await report(github, context, failure)
  assert.deepEqual(writes, ['create'])
  await report(github, context, { ...failure, VERIFIED: '26.12.20.0' })
  assert.match(records[3].title, /compatibility check failed/)
  await report(github, context, { ...failure, VERIFIED: '26.12.30.0' })
  assert.match(records[3].body, /26\.12\.30\.0/)
  assert.deepEqual(writes, ['create', 'create', 'update'])
  await report(github, context, { RESULT: 'success' })
  assert.deepEqual(records.map(i => i.state), [undefined, undefined, 'closed', 'closed'])
})

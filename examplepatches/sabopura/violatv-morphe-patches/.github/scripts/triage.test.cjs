const test = require('node:test');
const assert = require('node:assert/strict');
const { readFileSync } = require('node:fs');
const { resolve } = require('node:path');
const triage = require('./triage.cjs');

function issue(number, body, options = {}) {
  return { number, body, title: '[Feature]', user: { login: 'alice' }, state: 'open',
    labels: [{ name: 'enhancement' }], ...options };
}

const report = 'ViolaTV report\nApp: example, Twitch 32, ViolaTV 1.7\nDevice: example\nLog:\n';
function bug(number, what, feature = 'Not sure', log = report) {
  return issue(number, '### What happened\n\n' + what + '\n\n### ViolaTV report\n\n```text\n' +
    log + '\n```\n\n### Feature\n\n' + feature, { title: '[Bug]', labels: [{ name: 'bug' }] });
}

// Only record writes. Examples cannot send data to GitHub.
async function run(current, history = [], comments = [], commenter = null) {
  const writes = [];
  const issues = { get: async ref => {
    assert.equal(ref.issue_number, current.number);
    return { data: current };
  }, listComments: 'comments', listForRepo: 'issues' };
  for (const method of ['createComment', 'deleteComment', 'updateComment', 'addLabels', 'removeLabel', 'update']) {
    issues[method] = async args => writes.push({ method, ...args });
  }
  const github = { rest: { issues }, paginate: async (target, args) => {
    if (target === 'comments') return comments;
    assert.equal(target, 'issues');
    assert.equal(args.state, 'all');
    return history.filter(i => i.labels.some(l => l.name === args.labels));
  }};
  // An edit may reach the queue before the previous run has applied its labels.
  const context = { eventName: commenter ? 'issue_comment' : 'issues', repo: { owner: 'a', repo: 'r' },
    payload: { issue: { number: current.number, labels: [] }, comment: { user: { login: commenter } } } };
  await triage({ github, context });
  return writes;
}

test('form field names agree with the app and the headings used in triage', () => {
  const source = readFileSync(resolve(__dirname,
    '../../extensions/extension/src/main/java/io/github/sabopura/violatv/core/Report.java'), 'utf8');
  assert.match(source, /template=bug_report\.yml/);
  assert.match(source, /"&feature=" \+ encode\(feature\).*"&report=" \+ encode\(report\)/);
  for (const [form, expected] of [
    ['bug_report', { what: 'What happened', report: 'ViolaTV report', feature: 'Feature', details: 'Extra details' }],
    ['feature_request', { idea: 'What would you like to add or change?', why: 'Why would this be useful?', examples: 'Screenshots or examples' }]
  ]) {
    const yaml = readFileSync(resolve(__dirname, '../ISSUE_TEMPLATE', form + '.yml'), 'utf8');
    const fields = new Map([...yaml.matchAll(/id: (\w+)\s+attributes:\s+label: (.+)/g)].map(([, id, label]) => [id, label]));
    for (const [id, name] of Object.entries(expected)) assert.equal(fields.get(id), name);
  }
});

test('matches the body of a closed request with a generic title, ranks the same author first and flags copied answers', async () => {
  const old = issue(5, "### What gets in your way\n\nUpload TTF fonts and emojies\n\n### What you'd like\n\nPlease", { state: 'closed' });
  const current = issue(7, '### What would you like to add or change?\r\n\r\nTTF font and emoji support\r\n\r\n### Why would this be useful?\r\n\r\n TTF font AND EMOJI support!');
  const another = issue(4, current.body, { user: { login: 'bob' }, title: '@all untrusted title' });
  const [label, comment, ...rest] = await run(current, [another, current, old, issue(8, current.body), issue(1, current.body, { pull_request: {} })]);
  assert.deepEqual(label.labels, ['possible-duplicate']);
  assert.equal(comment.method, 'createComment');
  assert.match(comment.body, /identical/);
  assert.match(comment.body, /- #5 \(closed\)\n- #4$/);
  assert.doesNotMatch(comment.body, /@all|#1|#7|#8/);
  assert.deepEqual(rest, []);
});

test('ignores unanswered fields, boilerplate, absent features and shared diagnostic data', async () => {
  const form = '### Why would this be useful?\n\n_No response_\n\n### Screenshots or examples\n\n_No response_\n\n### Checklist\n\n- [x] I searched existing requests.';
  assert.deepEqual(await run(issue(3, form), [issue(1, form), issue(2, null)]), []);
  const manual = issue(3, 'Please add an option for sleep timers');
  manual.labels.push({ name: 'possible-duplicate' });
  assert.deepEqual(await run(manual, [issue(2, 'Please add an option for custom emotes')]), []);
  assert.deepEqual(await run(bug(3, 'Muted audio'), [bug(2, 'Stuck in portrait')]), []);
  assert.deepEqual(await run(bug(3, 'Muted audio', 'Chat'), [bug(2, 'Video freezes', 'Skip ads')]), []);
});

test('recognizes the same request in Japanese even with different titles', async () => {
  const older = issue(4, '### What gets in your way\n\n字幕を大きく。', { title: '表示' });
  const newer = issue(5, '### What would you like to add or change?\n\n字幕を大きく', { title: '字幕' });
  assert.match((await run(newer, [older]))[1].body, /#4/);
});

test('identical Japanese symptoms match without a feature or a shared title', async () => {
  const first = bug(1, '横画面にするとチャットが止まります。', '');
  const second = bug(2, '横画面にするとチャットが止まります', '');
  first.title = '画面回転';
  second.title = 'ライブ配信の不具合';
  const [label, note] = await run(second, [first]);
  assert.deepEqual(label?.labels, ['possible-duplicate']);
  assert.match(note.body, /#1/);
});

test('plural forms of generic terms do not link different topics', async () => {
  const badge = issue(1, 'More options for badges', { title: 'Badge options' });
  const player = issue(2, 'More options for player', { title: 'Player options' });
  assert.deepEqual(await run(player, [badge]), []);
  assert.deepEqual(await run(issue(2, 'Apps errors and bugs in player'), [issue(1, 'Apps errors and bugs in chat')]), []);
});

test('different screenshots and log uploads do not make unrelated descriptions match', async () => {
  for (const attachment of ['![Image](URL)', '<img width="300" height="160" alt="Image" src="URL" />', '[log](URL)']) {
    const body = (idea, name) => '### What would you like to add or change?\n\n' + idea +
      '\n\n### Screenshots or examples\n\n' + attachment.replace('URL', 'https://github.com/user-attachments/assets/' + name);
    assert.deepEqual(await run(issue(2, body('More themes', 'abc')), [issue(1, body('Mute sound', 'def'))]), []);
  }
  const old = bug(1, 'Lost sound\nhttps://github.com/example/project/issues/1');
  const current = bug(2, 'Wrong layout\nhttps://github.com/example/project/issues/2');
  assert.deepEqual(await run(current, [old]), []);
});

test('orders previous requests by word overlap within the same author', async () => {
  const history = [issue(1, 'custom fonts'), issue(2, 'custom fonts and emoji')];
  const [, note] = await run(issue(3, 'custom TTF fonts and emoji'), history);
  assert.match(note.body, /- #2\n- #1$/);
});

test('a matching feature or a specific title can still match different descriptions', async () => {
  const current = bug(3, 'Muted audio', 'Hide ads');
  const past = bug(2, 'Video freezes', 'Hide ads');
  assert.match((await run(current, [past]))[1].body, /#2/);
  past.body = '';
  current.title = past.title = '[Bug] チャットが表示されない';
  assert.match((await run(current, [past]))[1].body, /#2/);
});

test('pasting the report twice prompts only for a description', async () => {
  const [note, ...rest] = await run(bug(6, report));
  assert.match(note.body, /one sentence/);
  assert.doesNotMatch(note.body, /App:|Copy/);
  assert.deepEqual(rest, []);
  assert.match((await run(bug(6, '```text\n' + report + '```')))[0].body, /one sentence/);
});

test('the heading and clipboard placeholder alone are not a report', async () => {
  for (const value of ['', 'The report is too long for this form: it was copied as the form opened, paste it here.']) {
    const [label, note] = await run(bug(6, 'Broken', 'Example', value));
    assert.deepEqual(label.labels, ['needs-info']);
    assert.match(note.body, /Copy/);
  }
});

function waiting() {
  const current = bug(6, 'Badges missing');
  current.labels.push({ name: 'needs-info' });
  current.state = 'closed';
  current.state_reason = 'not_planned';
  return current;
}

test('a report added on edit clears needs-info and reopens a waiting issue', async () => {
  const [remove, open] = await run(waiting());
  assert.equal(remove.name, 'needs-info');
  assert.equal(open.state, 'open');
  const completed = waiting();
  completed.state_reason = 'completed';
  assert.deepEqual((await run(completed)).map(op => op.method), ['removeLabel']);
});

test('only the author can reopen a waiting report by replying', async () => {
  const current = waiting();
  assert.deepEqual(await run(current, [], [], 'bob'), []);
  assert.equal((await run(current, [], [], 'alice'))[0].state, 'open');
  current.labels.pop();
  assert.deepEqual(await run(current, [], [], 'alice'), []);
});

test('edits keep one bot comment, drop stale matches and leave user comments alone', async () => {
  const past = issue(1, 'Custom TTF fonts');
  const current = issue(2, 'Custom TTF fonts');
  const forged = { id: 3, user: { login: 'alice' }, body: '<!-- violatv-triage -->' };
  const [, comment] = await run(current, [past], [forged]);
  assert.equal(comment.method, 'createComment');
  current.labels.push({ name: 'possible-duplicate' });
  const ours = { id: 4, user: { login: 'github-actions[bot]' }, body: comment.body };
  assert.deepEqual(await run(current, [past], [forged, ours]), []);
  past.state = 'closed';
  const [update] = await run(current, [past], [forged, ours]);
  assert.equal(update.method, 'updateComment');
  assert.equal(update.comment_id, 4);
  assert.match(update.body, /#1 \(closed\)/);
  current.body = 'Improve the playback speed slider';
  const [remove, deleted] = await run(current, [past], [forged, ours]);
  assert.equal(remove.name, 'possible-duplicate');
  assert.equal(deleted.method, 'deleteComment');
  assert.equal(deleted.comment_id, 4);
});

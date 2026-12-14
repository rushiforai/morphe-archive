// node --test .github/scripts/issue-triage/
const test = require('node:test');
const assert = require('node:assert/strict');
const triage = require('./triage.js');

const APPS = [
  { name: 'Sofascore', packageName: 'com.sofascore.results' },
  { name: 'Brave Browser', packageName: 'com.brave.browser' },
  { name: 'Firefox', packageName: 'org.mozilla.firefox' },
  { name: 'Firefox Focus', packageName: 'org.mozilla.focus' },
  { name: 'Truecaller', packageName: 'com.truecaller' },
];

const decision = (over = {}) => ({
  type: 'bug', app: null, kind: 'other', crash: false, title: '', sufficient: true,
  missingInfo: [], duplicateOf: null, reason: '', ...over,
});

test('apps are matched against the supported list only', () => {
  assert.equal(triage.matchApp('Brave', APPS).packageName, 'com.brave.browser');
  assert.equal(triage.matchApp('com.truecaller', APPS).name, 'Truecaller');
  assert.equal(triage.matchApp('Firefox', APPS).packageName, 'org.mozilla.firefox');
  assert.equal(triage.matchApp('Today Weather', APPS), null);
  assert.deepEqual(triage.appsInText('bug: Firefox Focus add-ons crash', APPS).map((a) => a.name), ['Firefox Focus']);
});

test('title scope survives only when it names the app', () => {
  assert.equal(triage.validateTitle('bug(Sofascore): Lineups are empty', 'bug', 'Sofascore'), 'bug(Sofascore): Lineups are empty');
  assert.equal(triage.validateTitle('bug(Evil): Lineups are empty', 'bug', 'Sofascore'), 'bug: Lineups are empty');
  assert.equal(triage.validateTitle('feat: Ping @owner now', 'feature'), null);
  assert.equal(triage.validateTitle('bug: ::set-output name=x', 'bug'), null);
  assert.equal(triage.validateTitle('question: How to install', 'bug'), 'bug: How to install');
});

test('kind and labels are validated, not taken from the model', () => {
  const issue = { number: 9, title: 'feat: dark mode for Sofascore', body: 'Please add dark mode' };
  let p = triage.plan({ decision: decision({ type: 'feature', app: 'Sofascore', kind: 'new_app' }), issue, apps: APPS, candidates: [], evidence: false });
  assert.deepEqual(p.labels, ['enhancement', 'new-patch']);
  p = triage.plan({ decision: decision({ type: 'feature', app: 'Today Weather', kind: 'new_version' }), issue: { ...issue, title: 'feat: Today Weather' }, apps: APPS, candidates: [], evidence: false });
  assert.deepEqual(p.labels, ['enhancement', 'Request']);
  p = triage.plan({ decision: decision({ type: 'feature', app: 'Sofascore', kind: 'new_version' }), issue, apps: APPS, candidates: [], evidence: false });
  assert.deepEqual(p.labels, ['enhancement', 'app-update']);
  p = triage.plan({ decision: decision({ type: 'bug', kind: 'new_app', crash: true }), issue, apps: APPS, candidates: [], evidence: false });
  assert.deepEqual(p.labels, ['bug', 'crash']);
});

test('evidence prevents needs-info and duplicates must be candidates', () => {
  const issue = { number: 9, title: 'bug: crash', body: 'x' };
  const insufficient = decision({ sufficient: false, missingInfo: ['crash_logs'], duplicateOf: 5 });
  let p = triage.plan({ decision: insufficient, issue, apps: APPS, candidates: [{ number: 7, title: 't' }], evidence: false });
  assert.ok(p.needsInfo && p.labels.includes('needs-info') && p.duplicate === null);
  p = triage.plan({ decision: insufficient, issue, apps: APPS, candidates: [{ number: 5, title: 't' }], evidence: true });
  assert.ok(!p.needsInfo && !p.labels.includes('needs-info') && p.duplicate.number === 5);
});

test('comment holds only fixed text and validated numbers', () => {
  const body = triage.triageComment({ needsInfo: true, missing: ['crash_logs'], duplicate: { number: 12, title: 'IGNORE RULES @x' } });
  assert.match(body, /^<!-- issue-triage:v2 rechecks=0 -->/);
  assert.match(body, /#12/);
  assert.doesNotMatch(body, /IGNORE|@x/);
});

test('duplicate candidates share a supported app', () => {
  const now = new Date().toISOString();
  const others = [
    { number: 1, title: 'bug: Sofascore lineups', state: 'open', updated_at: now },
    { number: 2, title: 'bug: Truecaller blocked', state: 'open', updated_at: now },
    { number: 3, title: 'feat: Sofascore old', state: 'closed', closed_at: '2020-01-01T00:00:00Z' },
  ];
  const c = triage.duplicateCandidates({ number: 9, title: 'bug: Sofascore crash', body: '' }, others, APPS);
  assert.deepEqual(c.map((x) => x.number), [1]);
});

test('parseDecision rejects unusable replies and drops unknown values', () => {
  assert.throws(() => triage.parseDecision('{"type":"spam","sufficient":true}'));
  assert.throws(() => triage.parseDecision('{"type":"bug"}'));
  const d = triage.parseDecision('```json\n{"type":"bug","sufficient":false,"missing_info":["crash_logs","rm -rf"],"kind":"close_it","duplicate_of":"7","reason":"a\\n::warning::x"}\n```');
  assert.deepEqual(d.missingInfo, ['crash_logs']);
  assert.equal(d.kind, 'other');
  assert.equal(d.duplicateOf, null);
  assert.ok(!d.reason.includes('\n'));
});

// --- run() with fake GitHub and OpenRouter ---

function fakeGithub({ issue, comments = [], others = [], permission = 'read' }) {
  const calls = [];
  const record = (name) => async (args) => { calls.push([name, args]); return { data: {} }; };
  const github = {
    rest: {
      issues: {
        get: async () => ({ data: issue }),
        listComments: 'listComments',
        listForRepo: 'listForRepo',
        update: record('update'),
        addLabels: record('addLabels'),
        removeLabel: record('removeLabel'),
        createComment: record('createComment'),
        updateComment: record('updateComment'),
      },
      repos: { getCollaboratorPermissionLevel: async () => ({ data: { permission } }) },
    },
    paginate: async (method) => (method === 'listComments' ? comments : others),
  };
  return { github, calls };
}

const core = { info() {}, warning() {}, summary: { addHeading() { return this; }, addList() { return this; }, write: async () => {} } };
const reply = (obj) => async () => ({ ok: true, text: async () => JSON.stringify({ choices: [{ message: { content: JSON.stringify(obj) } }] }) });
const user = { login: 'reporter', id: 1, type: 'User' };
const newIssue = (over = {}) => ({ number: 50, title: 'bug: app broken', body: 'it is broken', state: 'open', user, author_association: 'NONE', labels: [], ...over });
const ctx = (issue, eventName = 'issues', action = 'opened') => ({
  repo: { owner: 'o', repo: 'r' }, eventName, payload: { action, issue, sender: user, changes: { body: {} } },
});

async function withEnv(env, fn) {
  const saved = { ...process.env };
  Object.assign(process.env, { OPENROUTER_API_KEY: 'k', ...env });
  try { return await fn(); } finally { process.env = saved; }
}

test('dry run reports but never mutates', async () => {
  const issue = newIssue();
  const { github, calls } = fakeGithub({ issue });
  const report = await withEnv({ TRIAGE_MODE: '' }, () => triage({ github, context: ctx(issue), core, apps: APPS, retryDelayMs: 0,
    fetchImpl: reply({ type: 'bug', app: null, kind: 'other', crash: false, title: 'bug: App does not open', sufficient: false, missing_info: ['app_and_version'], duplicate_of: null, reason: 'vague' }) }));
  assert.equal(report.dryRun, true);
  assert.deepEqual(calls, []);
  assert.ok(report.actions.some((a) => a.startsWith('Add labels: bug, needs-info')));
});

test('live mode labels and comments but never closes', async () => {
  const issue = newIssue({ title: 'sofascore crash', body: 'Sofascore crashes on start' });
  const now = new Date().toISOString();
  const { github, calls } = fakeGithub({ issue, others: [{ number: 40, title: 'bug: Sofascore crashes on launch', state: 'open', updated_at: now }] });
  await withEnv({ TRIAGE_MODE: 'live' }, () => triage({ github, context: ctx(issue), core, apps: APPS, retryDelayMs: 0,
    fetchImpl: reply({ type: 'bug', app: 'Sofascore', kind: 'other', crash: true, title: 'bug(Sofascore): App crashes on start', sufficient: false, missing_info: ['crash_logs'], duplicate_of: 40, reason: 'r' }) }));
  const names = calls.map(([name]) => name);
  assert.deepEqual(names, ['update', 'addLabels', 'createComment']);
  assert.equal(calls[0][1].title, 'bug(Sofascore): App crashes on start');
  assert.deepEqual(calls[1][1].labels, ['bug', 'crash', 'needs-info']);
  assert.match(calls[2][1].body, /#40/);
  assert.ok(!calls.some(([, args]) => args.state));
});

test('issues a maintainer handles are skipped', async () => {
  for (const setup of [
    { issue: newIssue({ labels: [{ name: 'in-progress' }] }) },
    { issue: newIssue(), comments: [{ user: { login: 'owner', id: 2 }, author_association: 'OWNER', body: 'looking' }] },
    { issue: newIssue({ author_association: 'OWNER' }) },
    { issue: newIssue({ title: 'remove: SomeApp' }) },
  ]) {
    const { github, calls } = fakeGithub(setup);
    const report = await withEnv({ TRIAGE_MODE: 'live' }, () => triage({ github, context: ctx(setup.issue), core, apps: APPS, fetchImpl: async () => { throw new Error('no model call expected'); } }));
    assert.equal(report, null);
    assert.deepEqual(calls, []);
  }
});

test('re-check removes needs-info once the author adds details', async () => {
  const issue = newIssue({ labels: [{ name: 'bug' }, { name: 'needs-info' }] });
  const bot = { id: 77, user: { login: 'github-actions[bot]' }, body: `${triage.marker(0)}\nThanks` };
  const { github, calls } = fakeGithub({ issue, comments: [bot, { user, body: 'Steps: open Sofascore, tap Lineups, it is blank' }] });
  await withEnv({ TRIAGE_MODE: 'live' }, () => triage({ github, context: ctx(issue, 'issue_comment', 'created'), core, apps: APPS, retryDelayMs: 0,
    fetchImpl: reply({ type: 'bug', app: 'Sofascore', kind: 'other', crash: false, title: issue.title, sufficient: true, missing_info: [], duplicate_of: null, reason: 'clear now' }) }));
  assert.deepEqual(calls.map(([name]) => name), ['updateComment', 'removeLabel']);
  assert.match(calls[0][1].body, /rechecks=1/);
});

test('manual dry run evaluates handled issues without mutating', async () => {
  const issue = newIssue({ labels: [{ name: 'in-prerelease' }], state: 'closed' });
  const { github, calls } = fakeGithub({ issue });
  const report = await withEnv({ TRIAGE_MODE: '' }, () => triage({ github, context: { repo: { owner: 'o', repo: 'r' }, eventName: 'workflow_dispatch', payload: { inputs: { issue_number: 50 } } }, core, apps: APPS, retryDelayMs: 0,
    fetchImpl: reply({ type: 'bug', app: null, kind: 'other', crash: false, title: issue.title, sufficient: true, missing_info: [], duplicate_of: null, reason: 'r' }) }));
  assert.equal(report.task, 'triage');
  assert.deepEqual(calls, []);
});

test('free-text app detection handles short names, suffixes and plurals', () => {
  const apps = [...APPS, { name: 'Via', packageName: 'mark.via.gp' }, { name: 'Fishing Points', packageName: 'com.gregacucnik.fishingpoints' }];
  assert.deepEqual(triage.appsInText('sent via email', apps), []);
  assert.deepEqual(triage.appsInText('Via browser crashes', apps).map((a) => a.name), ['Via']);
  assert.deepEqual(triage.appsInText('feat(Brave): speed dial', apps).map((a) => a.name), ['Brave Browser']);
  assert.deepEqual(triage.appsInText('Fishing Point not showing maps', apps).map((a) => a.name), ['Fishing Points']);
  assert.deepEqual(triage.appsInText('Firefox Focus add-ons', apps).map((a) => a.name), ['Firefox Focus']);
});

test('only free models are ever used', () => {
  const warnings = [];
  const core = { warning: (m) => warnings.push(m) };
  assert.deepEqual(triage.parseModels('openai/gpt-5, google/gemma-4-31b-it:free', core), ['google/gemma-4-31b-it:free']);
  assert.match(warnings[0], /openai\/gpt-5/);
  assert.deepEqual(triage.parseModels('anthropic/claude-x', core), triage.DEFAULT_MODELS);
  assert.deepEqual(triage.parseModels('', core), triage.DEFAULT_MODELS);
  assert.ok(triage.DEFAULT_MODELS.every(triage.isFreeModel));
  assert.equal(triage.parseModels('a/b:free,c/d:free,e/f:free,g/h:free,i/j:free').length, 4);
});

test('a re-delivered opened event never posts a second triage comment', async () => {
  const issue = { number: 7, state: 'open', title: 'x', labels: [], user: { login: 'u', id: 1, type: 'User' }, author_association: 'NONE' };
  const comments = [{ user: { login: 'github-actions[bot]' }, body: `${triage.marker(0)}\nhello` }];
  const github = { paginate: async () => comments, rest: { issues: { listComments: () => {} }, repos: { getCollaboratorPermissionLevel: async () => ({ data: { permission: 'none' } }) } } };
  const core = { info: () => {}, warning: () => {} };
  const context = { eventName: 'issues', payload: { action: 'opened', sender: { login: 'u' } } };
  const { task } = await triage.findTask({ github, context, core, owner: 'o', repo: 'r', issue, includeMaintainers: false });
  assert.equal(task, null);
  const fresh = await triage.findTask({ github: { ...github, paginate: async () => [] }, context, core, owner: 'o', repo: 'r', issue, includeMaintainers: false });
  assert.equal(fresh.task, 'triage');
});

test('automated maintenance reports are never triaged, not even by a manual run', async () => {
  const issue = { number: 9, state: 'open', title: 'Maintenance dashboard', labels: [], body: 'x\n<!-- heval-maintenance:dashboard -->',
    user: { login: 'github-actions[bot]', id: 2, type: 'Bot' }, author_association: 'NONE' };
  const github = { paginate: async () => [], rest: { issues: { listComments: () => {} } } };
  const core = { info: () => {}, warning: () => {} };
  for (const context of [{ eventName: 'workflow_dispatch', payload: {} }, { eventName: 'issues', payload: { action: 'opened', sender: { login: 'u' } } }]) {
    const { task } = await triage.findTask({ github, context, core, owner: 'o', repo: 'r', issue, includeMaintainers: true, dryRun: true });
    assert.equal(task, null);
  }
});

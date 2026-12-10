import test from 'node:test';
import assert from 'node:assert/strict';
import triage from './triage.js';

const {
  DEFAULT_MODELS,
  MAX_RECHECKS,
  closedMarker,
  askModels,
  buildMessages,
  hasEvidence,
  parseDecision,
  parseModels,
  validateTitle,
} = triage;

test('closedMarker formats deterministic hidden HTML comment', () => {
  assert.equal(closedMarker(0), '<!-- issue-triage:closed rechecks=0 -->');
  assert.equal(closedMarker(MAX_RECHECKS), `<!-- issue-triage:closed rechecks=${MAX_RECHECKS} -->`);
});

test('parseModels trims custom models and falls back to defaults on empty input', () => {
  assert.deepEqual(parseModels(''), DEFAULT_MODELS);
  assert.deepEqual(parseModels(' ,  , '), DEFAULT_MODELS);
  assert.deepEqual(parseModels('model/a, model/b '), ['model/a', 'model/b']);
});

test('hasEvidence detects code blocks, logs, stack traces, and attachments', () => {
  assert.equal(hasEvidence(''), false);
  assert.equal(hasEvidence('it crashed pls fix'), false);
  assert.equal(hasEvidence('![crash screenshot](https://example.com/shot.png)'), true);
  assert.equal(hasEvidence('java.lang.IllegalStateException: boom'), true);
  assert.equal(hasEvidence('See ![img](https://github.com/user-attachments/assets/abc)'), true);
});

test('validateTitle accepts valid conventional titles and rejects unsafe or malformed ones', () => {
  assert.equal(validateTitle('feat(Locket): Fix viewfinder pill', 'bug'), 'bug(Locket): Fix viewfinder pill');
  assert.equal(validateTitle('question: How does bookmarking work?', 'question'), 'question: How does bookmarking work?');
  assert.equal(validateTitle('bad title without prefix', 'bug'), null);
  assert.equal(validateTitle('bug: ping @someone #12', 'bug'), null);
  assert.equal(validateTitle('bug: check https://evil.example', 'bug'), null);
});

test('parseDecision extracts JSON wrapped in fences and filters unknown fields', () => {
  const decision = parseDecision(
    'Here is my triage:\n```json\n' +
      JSON.stringify({
        type: 'bug',
        title: 'bug(Locket): Crash on swipe down',
        close: true,
        missing_info: ['crash_logs', 'unknown_key', 'crash_logs'],
        reason: 'Missing logcat',
      }) +
      '\n```'
  );
  assert.equal(decision.type, 'bug');
  assert.equal(decision.title, 'bug(Locket): Crash on swipe down');
  assert.equal(decision.close, true);
  assert.deepEqual(decision.missingInfo, ['crash_logs']);
  assert.equal(decision.reason, 'Missing logcat');

  assert.throws(() => parseDecision('no json here'), /no JSON object/);
  assert.throws(() => parseDecision(JSON.stringify({ type: 'invalid', close: false })), /invalid type/);
});

test('buildMessages truncates oversized bodies and includes follow-up comments when provided', () => {
  const msgs = buildMessages({
    title: 'bug: crash',
    body: 'x'.repeat(20),
    authorComments: ['added logs'],
  });
  assert.equal(msgs.length, 2);
  assert.equal(msgs[0].role, 'system');
  const payload = JSON.parse(msgs[1].content);
  assert.equal(payload.title, 'bug: crash');
  assert.deepEqual(payload.comments_by_author, ['added logs']);
});

test('askModels retries first model and succeeds on fallback model', async () => {
  const calls = [];
  const logs = [];
  const fakeCore = { info: (msg) => logs.push(msg), warning: (msg) => logs.push(msg) };
  const fakeFetch = async (_url, opts) => {
    const body = JSON.parse(opts.body);
    calls.push(body.model);
    if (calls.length < 3) {
      return { ok: false, status: 503, text: async () => 'busy' };
    }
    return {
      ok: true,
      status: 200,
      text: async () =>
        JSON.stringify({
          choices: [
            {
              message: {
                content: JSON.stringify({
                  type: 'bug',
                  title: 'bug(Locket): Crashes on swipe',
                  close: false,
                  missing_info: [],
                  reason: 'Looks actionable',
                }),
              },
            },
          ],
        }),
    };
  };

  const result = await askModels({
    models: ['primary/model', 'fallback/model'],
    messages: buildMessages({ title: 'bug: test', body: 'details' }),
    apiKey: 'test-key',
    core: fakeCore,
    fetchImpl: fakeFetch,
    retryDelayMs: 0,
  });
  assert.deepEqual(calls, ['primary/model', 'primary/model', 'fallback/model']);
  assert.equal(result.model, 'fallback/model');
  assert.equal(result.decision.type, 'bug');
  assert.equal(result.decision.close, false);
  assert.ok(logs.length >= 2);
});

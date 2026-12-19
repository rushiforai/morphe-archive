// Tests for scripts/brief.mjs (M6 dead ends, M7 execution plan, split specParts, --json shape, <=30 lines).
import assert from 'node:assert/strict';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { test } from 'node:test';
import { buildBrief, formatBrief } from '../../scripts/brief.mjs';

function makeRepo(t, files) {
  const root = fs.mkdtempSync(path.join(os.tmpdir(), 'tweakbox-brief-m14-'));
  t.after(() => fs.rmSync(root, { recursive: true, force: true }));
  for (const [rel, body] of Object.entries(files)) {
    fs.mkdirSync(path.dirname(path.join(root, rel)), { recursive: true });
    fs.writeFileSync(path.join(root, rel), body);
  }
  return root;
}

const BASE_FILES = {
  'patches/src/main/kotlin/app/demo/patches/shared/Constants.kt':
    'val COMPATIBILITY_DEMO = Compatibility(name = "Demo", packageName = "com.demo", targets = listOf(AppTarget(version = "2.5.0")))\n',
  'docs/apps/demo/README.md':
    '# Demo\n\n- **App:** `com.demo`\n- **Updated:** `2026-01-01`\n- **Verified:** `2.5.0`\n- **Summary:** Demo app.\n',
  'docs/TODO.md': '- [ ] **T-007** Implement chat search\n',
};

test('M14: dead ends pull from spec first then local notes, capped at 2 total', (t) => {
  const root = makeRepo(t, {
    ...BASE_FILES,
    'docs/specs/demo-chat-search.md': [
      '# Demo — Chat Search',
      '',
      '- **Status:** `in-progress`',
      '- **Updated:** `2026-01-01`',
      '- **App:** `com.demo`',
      '- **Summary:** Search chat messages.',
      '',
      '## Dead ends',
      '',
      '- Do not use server /search endpoint: returns 404 @v2.5.0',
      '',
    ].join('\n'),
    'analysis/com.demo/2.5.0/notes/chat-search.md': [
      '# chat-search',
      '',
      '## Dead ends',
      '',
      'Prefix confirmed dead ends with `DEAD_END:` so they are visible.',
      '- DEAD_END: ...',
      '<!--',
      '- DEAD_END: example',
      '-->',
      '- DEAD_END: LegacySearchTask — uncalled stub',
      '- DEAD_END: Third dead end that must be capped out',
      '',
    ].join('\n'),
  });

  const brief = buildBrief(root, 'chat-search');
  assert.equal(brief.mode, 'feature');
  assert.deepEqual(brief.deadEnds, [
    { source: 'spec', text: 'Do not use server /search endpoint: returns 404 @v2.5.0' },
    { source: 'note', text: 'LegacySearchTask — uncalled stub' },
  ]);

  const text = formatBrief(brief);
  assert.ok(text.split('\n').length <= 30);
  assert.match(text, /^Dead ends: \(spec\) Do not use server \/search.*; \(note\) LegacySearchTask/m);
  assert.doesNotMatch(text, /Third dead end/);

  // When spec itself has 2+ dead ends, spec entries fill both slots and notes do not displace them
  const twoSpec = makeRepo(t, {
    ...BASE_FILES,
    'docs/specs/demo-chat-search.md': [
      '# Demo — Chat Search',
      '',
      '- **Status:** `in-progress`',
      '- **Updated:** `2026-01-01`',
      '- **App:** `com.demo`',
      '- **Summary:** Search chat messages.',
      '',
      '## Dead ends',
      '',
      '- Spec dead end one @v2.5.0',
      '- Spec dead end two @v2.5.0',
      '- Spec dead end three @v2.5.0',
    ].join('\n'),
    'analysis/com.demo/2.5.0/notes/chat-search.md': '- DEAD_END: Note dead end\n',
  });
  const b2 = buildBrief(twoSpec, 'chat-search');
  assert.equal(b2.deadEnds.length, 2);
  assert.equal(b2.deadEnds[0].source, 'spec');
  assert.equal(b2.deadEnds[1].source, 'spec');
});

test('feature briefs prefer a split spec link to unrelated README and partial keyword matches', (t) => {
  const root = makeRepo(t, {
    ...BASE_FILES,
    'docs/specs/demo-chat-details.md': '# Demo — Chat Details\n\n- **Summary:** Open chat search from details.\n',
    'docs/specs/demo-chat-search/README.md': '# Demo — Chat Search\n\n- **App:** `com.demo`\n',
    'docs/TODO.md': [
      '- [ ] **T-001** Update [the dossier](apps/demo/README.md)',
      '- [ ] **T-002** Search saved posts',
      '- [ ] **T-003** Add a member search in chat details',
      '- [ ] **T-007** Ship [the patch](specs/demo-chat-search/README.md)',
    ].join('\n'),
  });
  const brief = buildBrief(root, 'chat search');
  assert.equal(brief.spec.rel, 'docs/specs/demo-chat-search/README.md');
  assert.deepEqual(brief.todos.map((todo) => todo.id), ['T-007']);
  assert.deepEqual(buildBrief(root, 'unknown-search').todos, []);
});

test('brief scopes hooks and local evidence to the feature and pinned build', (t) => {
  const root = makeRepo(t, {
    ...BASE_FILES,
    'docs/specs/demo-muting-rules.md': '# Demo — Muting rules\n\n- **App:** `com.demo`\n',
    'patches/src/main/kotlin/app/demo/patches/demo/chat/Fingerprints.kt':
      'object ChatSearchFingerprint : Fingerprint(filters = listOf(string("chat_search_hint")))',
    'analysis/com.demo/2.5.0/notes/chat-search.md': '- DEAD_END: Chat-specific approach',
    'analysis/com.demo/1.0.0/notes/muting.md': '- DEAD_END: Old build only',
  });
  const brief = buildBrief(root, 'demo-muting-rules');
  assert.deepEqual(brief.fingerprints, []);
  assert.deepEqual(brief.notes, []);
  assert.deepEqual(brief.deadEnds, []);
  fs.renameSync(path.join(root, 'analysis/com.demo/2.5.0'), path.join(root, 'analysis/com.demo/2.4.0'));
  const missing = buildBrief(root, 'demo-muting-rules');
  assert.equal(missing.decompile.exists, false);
  assert.equal(missing.decompile.dir, 'analysis/com.demo/2.5.0');
});

test('M14: Plan picks doing before todo, excludes dropped from total, and caps task length', (t) => {
  const longTask = 'Wire conversation header search button and preserve scroll state across configuration changes';
  const root = makeRepo(t, {
    ...BASE_FILES,
    'docs/specs/demo-chat-search.md': [
      '# Demo — Chat Search',
      '',
      '- **Status:** `in-progress`',
      '- **Updated:** `2026-01-01`',
      '- **App:** `com.demo`',
      '- **Summary:** Search chat messages.',
      '',
      '## Execution plan',
      '',
      '| ID | Task | Files | Depends on | Verify | Status |',
      '|---|---|---|---|---|---|',
      '| A01 | Add fingerprint | `Fingerprints.kt` | — | `npm run anchors` | done |',
      '| A02 | Add Room query | `Store.java` | A01 | `./gradlew check` | todo |',
      `| A03 | ${longTask} | \`Hook.kt\` | A01 | \`scripts/patch-apk.sh --quiet demo.apk\` | doing |`,
      '| A04 | Old prototype | `Old.kt` | — | `true` | dropped |',
    ].join('\n'),
  });

  const brief = buildBrief(root, 'chat-search');
  assert.deepEqual(brief.plan, {
    done: 1,
    total: 3, // 4 rows minus 1 dropped
    dropped: 1,
    next: {
      id: 'A03',
      task: longTask,
      verify: 'scripts/patch-apk.sh --quiet demo.apk',
      status: 'doing',
    },
  });

  const text = formatBrief(brief);
  assert.ok(text.split('\n').length <= 30);
  const planLine = text.split('\n').find((l) => l.startsWith('Plan:'));
  assert.ok(planLine);
  assert.match(planLine, /1 \/ 3 done — next A03 .*\.\.\. \(verify: scripts\/patch-apk\.sh --quiet demo\.apk\)/);
});

test('M14: resolves dead ends and execution plan from split specPart files', (t) => {
  const root = makeRepo(t, {
    ...BASE_FILES,
    'docs/specs/demo-chat-search/README.md': [
      '# Demo — Chat Search',
      '',
      '- **Status:** `in-progress`',
      '- **Updated:** `2026-01-01`',
      '- **App:** `com.demo`',
      '- **Summary:** Split spec hub.',
    ].join('\n'),
    'docs/specs/demo-chat-search/implementation.md': [
      '# Demo — Chat Search Implementation',
      '',
      '- **Parent:** [README](README.md)',
      '- **Updated:** `2026-01-01`',
      '- **Summary:** Part B.',
      '',
      '## Dead ends',
      '',
      '- Split dead end: do not patch ViewModel init @v2.5.0',
      '',
      '## Execution plan',
      '',
      '| ID | Task | Files | Depends on | Verify | Status |',
      '|---|---|---|---|---|---|',
      '| B01 | Ship step one | `A.kt` | — | `npm run check` | done |',
      '| B02 | Ship step two | `B.kt` | B01 | `npm run anchors | grep Foo` | todo |',
    ].join('\n'),
  });

  const brief = buildBrief(root, 'chat-search');
  assert.equal(brief.deadEnds.length, 1);
  assert.equal(brief.deadEnds[0].source, 'spec');
  assert.match(brief.deadEnds[0].text, /Split dead end/);
  assert.deepEqual(brief.plan, {
    done: 1,
    total: 2,
    dropped: 0,
    next: {
      id: 'B02',
      task: 'Ship step two',
      verify: 'npm run anchors | grep Foo',
      status: 'todo',
    },
  });
  const text = formatBrief(brief);
  assert.match(text, /^Dead ends: \(spec\) Split dead end/m);
  assert.match(text, /^Plan:\s+1 \/ 2 done — next B02 Ship step two \(verify: npm run anchors \| grep Foo\)/m);
});

test('M14: omits Dead ends and Plan lines cleanly when absent and keeps <= 30 lines', (t) => {
  const root = makeRepo(t, {
    ...BASE_FILES,
    'docs/specs/demo-chat-search.md': [
      '# Demo — Chat Search',
      '',
      '- **Status:** `brief`',
      '- **Updated:** `2026-01-01`',
      '- **App:** `com.demo`',
      '- **Summary:** Short brief without dead ends or plan.',
    ].join('\n'),
  });

  const brief = buildBrief(root, 'chat-search');
  assert.deepEqual(brief.deadEnds, []);
  assert.equal(brief.plan, null);

  const text = formatBrief(brief);
  assert.ok(text.split('\n').length <= 30);
  assert.doesNotMatch(text, /^Dead ends:/m);
  assert.doesNotMatch(text, /^Plan:/m);
});

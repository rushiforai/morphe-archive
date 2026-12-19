// Tests for Kotlin anchor extraction, decompile anchor checking, docs:find, local notes, brief, and apk:slice.
import assert from 'node:assert/strict';
import { execFileSync } from 'node:child_process';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { test } from 'node:test';
import { extractFingerprintsFromKotlin, extractHooksFromKotlin, renderCodeRefMarkdown } from '../../scripts/anchors-lib.mjs';
import { checkAnchorsInVersion, collectRepoAnchors, extractLocalNoteAnchors } from '../../scripts/anchors.mjs';
import { formatSlice, sliceApkMethod } from '../../scripts/apk-slice.mjs';
import { buildBrief, formatBrief } from '../../scripts/brief.mjs';
import { DEFAULT_ROOT } from '../../scripts/check-repo-health.mjs';
import { searchKnowledgeBase } from '../../scripts/docs-find.mjs';
import { parseTable, sectionBody, stripHtmlComments } from '../../scripts/docs-lib.mjs';
import { createLocalNote } from '../../scripts/local-note.mjs';

test('extracts fingerprints, KDoc role, anchors, and extension hooks from Kotlin', () => {
  const fpSrc = `
/** Matches the timeline listener update callback. */
object TimelineListenerFingerprint : Fingerprint(
    definingClass = "Lcom/example/Timeline;",
    returnType = "V",
    filters = listOf(
        string("onTimelineUpdated: size : "),
        literal(0x1234),
        resourceLiteral("string", "search_hint"),
        methodCall(definingClass = "Ljava/util/List;", name = "size"),
    )
)
`;
  const patchSrc = `
private const val EXTENSION_CLASS = "Lapp/tweakbox/extension/demo/ChatSearchPatch;"
val searchPatch = patch(name = "Search chat", description = "Searches chat.") {
    execute {
        TimelineListenerFingerprint.method.addInstructions(0, """
            invoke-static {p1}, \$EXTENSION_CLASS->onTimeline(Ljava/util/List;)V
        """)
    }
}
`;
  const fps = extractFingerprintsFromKotlin('patches/demo/Fingerprints.kt', fpSrc);
  assert.equal(fps.length, 1);
  assert.equal(fps[0].name, 'TimelineListenerFingerprint');
  assert.equal(fps[0].role, 'Matches the timeline listener update callback.');
  assert.ok(fps[0].anchors.some((a) => a.kind === 'string' && a.value === 'onTimelineUpdated: size : '));
  assert.ok(fps[0].anchors.some((a) => a.kind === 'literal' && a.value === '0x1234'));
  assert.ok(fps[0].anchors.some((a) => a.kind === 'resource' && a.value === 'string/search_hint'));
  assert.ok(fps[0].anchors.some((a) => a.kind === 'methodCall' && a.value === 'Ljava/util/List;->size'));

  const hooks = extractHooksFromKotlin('patches/demo/SearchPatch.kt', patchSrc);
  assert.equal(hooks.length, 1);
  assert.equal(hooks[0].fingerprint, 'TimelineListenerFingerprint');
  assert.deepEqual(hooks[0].extensionCalls, ['ChatSearchPatch.onTimeline(Ljava/util/List;)V']);

  const md = renderCodeRefMarkdown({ fingerprints: fps, hooks });
  assert.match(md, /TimelineListenerFingerprint/);
  assert.match(md, /string\("onTimelineUpdated: size : "\)/);
  assert.ok(md.includes('call(java.util.List.size)'));
  assert.match(md, /ChatSearchPatch\.onTimeline/);
});

test('extracts string lists and signed group keys without mixing method filters into the fingerprint signature', () => {
  const [fp] = extractFingerprintsFromKotlin('Fingerprints.kt', `
    const val ACTION = "Ldemo/Action;"
    object ActionFingerprint : Fingerprint(
      strings = listOf("Action(name=", ", title="),
      filters = listOf(
        literal(-0x1234_abcdL),
        methodCall(definingClass = ACTION, name = "getBody", returnType = "V", parameters = listOf("I")),
      ),
    )
  `);
  assert.equal(fp.definingClass, null);
  assert.equal(fp.methodName, null);
  assert.equal(fp.returnType, null);
  assert.equal(fp.parameters, null);
  assert.deepEqual(fp.anchors, [
    { kind: 'string', value: 'Action(name=' },
    { kind: 'string', value: ', title=' },
    { kind: 'literal', value: '-0x1234_abcdL' },
    { kind: 'methodCall', value: 'Ldemo/Action;->getBody' },
  ]);
});

test('resolves instructions injected via local aliases of named and inline matches', () => {
  const hooks = extractHooksFromKotlin('SearchPatch.kt', `
    private const val SEARCH = "Lapp/tweakbox/extension/demo/Search;"
    private const val SEARCH_INDEX = "Lapp/tweakbox/extension/demo/Index;"
    val header = HeaderFingerprint.match()
    val builder = Fingerprint(definingClass = "Ldemo/Builder;").match()
    builder.method.addInstructions(0, "invoke-static {v0}, $SEARCH_INDEX->bind(Ljava/lang/Object;)V")
    header.method.addInstruction(0, "invoke-static {}, $SEARCH->render()V")
  `);
  assert.deepEqual(hooks.map((h) => [h.fingerprint, h.extensionCalls]), [
    ['builder', ['Index.bind(Ljava/lang/Object;)V']],
    ['HeaderFingerprint', ['Search.render()V']],
  ]);
});

test('extracts real example patch fingerprints and hooks from this repository', () => {
  const { fingerprints, hooks } = collectRepoAnchors(DEFAULT_ROOT);
  assert.ok(fingerprints.some((f) => f.name === 'AdLoaderFingerprint'));
  assert.ok(hooks.some((h) => h.fingerprint === 'AdLoaderFingerprint' && h.extensionCalls.includes('ExamplePatch.showAds()Z')));
});

test('anchors check counts unique, multiple, and missing anchors across apktool smali, public.xml, and local notes', (t) => {
  const root = fs.mkdtempSync(path.join(os.tmpdir(), 'tweakbox-anchors-'));
  t.after(() => fs.rmSync(root, { recursive: true, force: true }));

  const v1 = path.join(root, 'analysis/com.demo/1.0.0');
  fs.mkdirSync(path.join(v1, 'apktool/smali/a'), { recursive: true });
  fs.mkdirSync(path.join(v1, 'apktool/res/values'), { recursive: true });
  fs.mkdirSync(path.join(v1, 'notes'), { recursive: true });

  fs.writeFileSync(
    path.join(v1, 'apktool/smali/a/B.smali'),
    'const-string v0, "unique_anchor"\nconst-string v1, "dup_anchor"\nconst-string v2, "dup_anchor"\nconst/16 v3, 0x539\n',
  );
  fs.writeFileSync(
    path.join(v1, 'apktool/res/values/public.xml'),
    '<resources><public type="string" name="chat_search_hint" id="0x7f130001" /></resources>\n',
  );
  fs.writeFileSync(
    path.join(v1, 'notes/chat.md'),
    '# Chat\n\n## Anchors\n\n| Role | Anchor | Kind | Count | Notes |\n|---|---|---|---|---|\n| Search hint | `string/chat_search_hint` | `resource` | — | |\n| Gone string | `missing_anchor` | `string` | — | |\n',
  );

  const noteAnchors = extractLocalNoteAnchors(v1);
  assert.equal(noteAnchors.length, 2);

  const res = checkAnchorsInVersion(v1, [
    { source: 'Fingerprints.kt:1', name: 'UniqueFp', kind: 'string', value: 'unique_anchor' },
    { source: 'Fingerprints.kt:2', name: 'DupFp', kind: 'string', value: 'dup_anchor' },
    { source: 'Fingerprints.kt:3', name: 'LitFp', kind: 'literal', value: '1337' },
    ...noteAnchors,
  ]);
  assert.equal(res.corpusKind, 'apktool-smali');
  const byName = new Map(res.results.map((r) => [r.name, r]));
  assert.equal(byName.get('UniqueFp')?.status, 'unique');
  assert.equal(byName.get('DupFp')?.status, 'multiple');
  assert.equal(byName.get('DupFp')?.count, 2);
  assert.equal(byName.get('LitFp')?.status, 'unique');
  assert.equal(byName.get('Search hint')?.status, 'unique');
  assert.equal(byName.get('Gone string')?.status, 'missing');
});

test('anchors check derives the app from the dossier and distinguishes positive and negative literals', (t) => {
  const root = fs.mkdtempSync(path.join(os.tmpdir(), 'tweakbox-signed-anchors-'));
  t.after(() => fs.rmSync(root, { recursive: true, force: true }));
  const write = (rel, body) => {
    fs.mkdirSync(path.dirname(path.join(root, rel)), { recursive: true });
    fs.writeFileSync(path.join(root, rel), body);
  };
  write('docs/apps/demo/README.md', '# Demo\n\n- **App:** `com.demo`\n');
  const src = 'patches/src/main/kotlin/app/demo/patches';
  write(`${src}/other/Fingerprints.kt`, 'object OtherFingerprint : Fingerprint(strings = listOf("other app"))');
  write(`${src}/demo/Fingerprints.kt`, 'object DemoFingerprint : Fingerprint(filters = listOf(literal(-0x5_39L), literal(1337)))');
  write('analysis/com.demo/1.0/apktool/smali/Example.smali', 'const v0, -0x539\nconst v1, -1337\nconst v2, 0x539\n');
  const output = execFileSync(process.execPath, [
    path.join(DEFAULT_ROOT, 'scripts/anchors.mjs'), 'check', 'com.demo', '1.0', '--root', root, '--json',
  ], { encoding: 'utf8' });
  assert.deepEqual(JSON.parse(output).results.map((r) => [r.value, r.count]), [['-0x5_39L', 2], ['1337', 1]]);
});

test('local-note scaffolding creates structured notes with Dead ends and refuses accidental overwrite', (t) => {
  const root = fs.mkdtempSync(path.join(os.tmpdir(), 'tweakbox-note-'));
  t.after(() => fs.rmSync(root, { recursive: true, force: true }));

  const rel = createLocalNote(root, 'com.demo', '2026.49.0', 'chat-stack');
  assert.equal(rel, 'analysis/com.demo/2026.49.0/notes/chat-stack.md');
  const text = fs.readFileSync(path.join(root, rel), 'utf8');
  assert.match(text, /\[note:chat-stack\]/);
  assert.match(text, /## Anchors/);
  assert.deepEqual(extractLocalNoteAnchors(path.join(root, 'analysis/com.demo/2026.49.0')), []);
  assert.match(text, /DEAD_END:/);

  assert.throws(() => createLocalNote(root, 'com.demo', '2026.49.0', 'chat-stack'), /already exists/);
  assert.doesNotThrow(() => createLocalNote(root, 'com.demo', '2026.49.0', 'chat-stack', { force: true }));
});

test('docs:find searches committed docs, Kotlin anchors, stale @v tags, [note:] pointers, and --local notes', (t) => {
  const root = fs.mkdtempSync(path.join(os.tmpdir(), 'tweakbox-find-'));
  t.after(() => fs.rmSync(root, { recursive: true, force: true }));

  const write = (rel, body) => {
    fs.mkdirSync(path.dirname(path.join(root, rel)), { recursive: true });
    fs.writeFileSync(path.join(root, rel), body);
  };
  write(
    'patches/src/main/kotlin/app/demo/patches/shared/Constants.kt',
    'val COMPATIBILITY_DEMO = Compatibility(name = "Demo", packageName = "com.demo", targets = listOf(AppTarget(version = "2.0.0")))\n',
  );
  write(
    'docs/apps/demo/README.md',
    '# Demo\n\n- **App:** `com.demo`\n- **Updated:** `2026-01-01`\n- **Verified:** `1.0.0`\n- **Summary:** Demo.\n\n## Chat\n\nTimeline listener uses Room DB @v1.0.0 [note:chat-stack].\n',
  );
  createLocalNote(root, 'com.demo', '2.0.0', 'chat-stack');
  fs.appendFileSync(path.join(root, 'analysis/com.demo/2.0.0/notes/chat-stack.md'), '\n- Secret local clue: room_cursor_v3\n');

  const q = searchKnowledgeBase(root, { query: 'timeline listener' });
  assert.equal(q.hits.length, 1);
  assert.equal(q.hits[0].heading, 'Chat');

  const stale = searchKnowledgeBase(root, { stale: true });
  assert.equal(stale.hits.length, 2); // Verified 1.0.0 + @v1.0.0

  const notes = searchKnowledgeBase(root, { notes: true });
  assert.equal(notes.hits.length, 1);
  assert.deepEqual(notes.hits[0].localFiles, ['analysis/com.demo/2.0.0/notes/chat-stack.md']);

  const localHits = searchKnowledgeBase(root, { query: 'room_cursor_v3', local: true });
  assert.equal(localHits.hits.length, 1);
  assert.equal(localHits.hits[0].source, 'local-note');
});

test('brief produces a <30-line startup brief in repo mode and feature mode with DEAD_END warnings', (t) => {
  const root = fs.mkdtempSync(path.join(os.tmpdir(), 'tweakbox-brief-'));
  t.after(() => fs.rmSync(root, { recursive: true, force: true }));

  const write = (rel, body) => {
    fs.mkdirSync(path.dirname(path.join(root, rel)), { recursive: true });
    fs.writeFileSync(path.join(root, rel), body);
  };
  write(
    'patches/src/main/kotlin/app/demo/patches/shared/Constants.kt',
    'val COMPATIBILITY_DEMO = Compatibility(name = "Demo", packageName = "com.demo", targets = listOf(AppTarget(version = "2.5.0")))\n',
  );
  write(
    'patches/src/main/kotlin/app/demo/patches/demo/Fingerprints.kt',
    '/** Chat search bar hook. */\nobject ChatSearchFingerprint : Fingerprint(filters = listOf(string("chat_search_hint")))\n',
  );
  write(
    'docs/apps/demo/README.md',
    '# Demo\n\n- **App:** `com.demo`\n- **Updated:** `2026-01-01`\n- **Verified:** `2.5.0`\n- **Summary:** Demo app.\n',
  );
  write(
    'docs/specs/demo-chat-search.md',
    '# Demo — Chat Search\n\n- **Status:** `brief`\n- **Updated:** `2026-01-01`\n- **App:** `com.demo`\n- **Summary:** Search chat rooms.\n',
  );
  write('docs/TODO.md', '- [ ] **T-007** Implement chat search header button\n');
  fs.mkdirSync(path.join(root, 'analysis/com.demo/2.5.0/jadx'), { recursive: true });
  write(
    'analysis/com.demo/2.5.0/notes/chat-search.md',
    '# chat-search\n\n## Dead ends\n\n- DEAD_END: LegacySearchTask — uncalled stub on server\n',
  );

  const repoBrief = buildBrief(root, null);
  assert.equal(repoBrief.mode, 'repo');
  const repoText = formatBrief(repoBrief);
  assert.ok(repoText.split('\n').length < 30);
  assert.match(repoText, /com\.demo.*pin 2\.5\.0.*decompiled/);

  const featBrief = buildBrief(root, 'chat-search');
  assert.equal(featBrief.mode, 'feature');
  assert.equal(featBrief.spec?.rel, 'docs/specs/demo-chat-search.md');
  assert.equal(featBrief.decompile.exists, true);
  assert.equal(featBrief.todos[0]?.id, 'T-007');
  assert.equal(featBrief.fingerprints[0]?.name, 'ChatSearchFingerprint');
  assert.equal(featBrief.deadEnds.length, 1);

  const featText = formatBrief(featBrief);
  assert.ok(featText.split('\n').length <= 30);
  assert.match(featText, /Dead ends:.*\(note\) LegacySearchTask/);
  assert.match(featText, /ChatSearchFingerprint/);
});

test('apk:slice extracts a single method + callers/callees and prepends inline ANCHOR, NOTE, and DEAD_END annotations', (t) => {
  const root = fs.mkdtempSync(path.join(os.tmpdir(), 'tweakbox-slice-'));
  t.after(() => fs.rmSync(root, { recursive: true, force: true }));

  const write = (rel, body) => {
    fs.mkdirSync(path.dirname(path.join(root, rel)), { recursive: true });
    fs.writeFileSync(path.join(root, rel), body);
  };
  write(
    'patches/src/main/kotlin/app/demo/patches/chat/Fingerprints.kt',
    '/** Listens to timeline updates. */\nobject TimelineFingerprint : Fingerprint(filters = listOf(string("onTimelineUpdated: size : ")))\n',
  );
  write(
    'analysis/com.demo/2.5.0/notes/chat.md',
    '# chat\n\n## Anchors\n\n| Role | Anchor | Kind | Count | Notes |\n|---|---|---|---|---|\n| Timeline callback | `onTimelineUpdated: size : ` | `string` | 1 | `TimelineRepo#onUpdate` |\n\n## Dead ends\n\n- DEAD_END: TimelineRepo#onUpdate — do not mutate list in place\n',
  );
  write(
    'analysis/com.demo/2.5.0/jadx/sources/com/demo/TimelineRepo.java',
    `package com.demo;
public class TimelineRepo {
    public void onUpdate(java.util.List items) {
        log("onTimelineUpdated: size : " + items.size());
        renderList(items);
    }
    private void renderList(java.util.List items) {
    }
}
`,
  );
  write(
    'analysis/com.demo/2.5.0/jadx/sources/com/demo/ChatScreen.java',
    `package com.demo;
public class ChatScreen {
    public void bind(TimelineRepo repo, java.util.List items) {
        repo.onUpdate(items);
    }
}
`,
  );
  write(
    'analysis/com.demo/2.5.0/apktool/smali/com/demo/TimelineRepo.smali',
    `.class public Lcom/demo/TimelineRepo;
.method public onUpdate(Ljava/util/List;)V
    const-string v0, "onTimelineUpdated: size : "
    invoke-direct {p0, p1}, Lcom/demo/TimelineRepo;->renderList(Ljava/util/List;)V
    return-void
.end method
`,
  );

  // Java slice by anchor string
  const javaRes = sliceApkMethod(root, 'com.demo', '2.5.0', 'onTimelineUpdated: size : ');
  assert.equal(javaRes.found, true);
  assert.equal(javaRes.mode, 'java');
  assert.equal(javaRes.method, 'onUpdate');
  assert.ok(javaRes.callees.includes('renderList()'));
  assert.equal(javaRes.callers.length, 1);
  assert.equal(javaRes.callers[0].caller, 'bind');
  assert.ok(javaRes.annotations.some((a) => a.kind === 'ANCHOR' && a.text.includes('TimelineFingerprint')));
  assert.ok(javaRes.annotations.some((a) => a.kind === 'DEAD_END' && a.text.includes('do not mutate list')));
  assert.ok(javaRes.annotations.some((a) => a.kind === 'NOTE' && a.text.includes('Timeline callback')));
  const formatted = formatSlice(javaRes);
  assert.match(formatted, /--- ANNOTATIONS ---/);
  assert.match(formatted, /\[DEAD_END\]/);
  assert.match(formatted, /--- CALLERS \(1\) ---/);

  // Smali slice by Class#method
  const smaliRes = sliceApkMethod(root, 'com.demo', '2.5.0', 'TimelineRepo#onUpdate', { smali: true });
  assert.equal(smaliRes.found, true);
  assert.equal(smaliRes.mode, 'smali');
  assert.equal(smaliRes.method, 'onUpdate');
  assert.ok(smaliRes.callees.some((c) => c.includes('renderList')));
  assert.ok(smaliRes.annotations.some((a) => a.kind === 'ANCHOR' && a.text.includes('TimelineFingerprint')));
});

test('M15: sectionBody handles heading levels, fenced blocks, and comment-only sections', () => {
  const md = [
    '# Doc',
    '',
    '```markdown',
    '## Dead ends',
    '- inside fence, must be ignored',
    '```',
    '',
    '## Overview',
    '',
    'Intro.',
    '',
    '### Dead ends',
    '',
    'Nested subheading content.',
    '',
    '### Next sub',
    '',
    'Sub two.',
    '',
    '## Empty section',
    '',
    '<!-- just a template comment',
    'spanning two lines -->',
    '',
    '## Tail',
    '',
    'Done.',
  ].join('\n');

  // Fenced ## Dead ends is ignored; matches ### Dead ends and stops at ### Next sub
  const sub = sectionBody(md, 'Dead ends');
  assert.ok(sub !== null);
  assert.match(sub, /Nested subheading content\./);
  assert.doesNotMatch(sub, /inside fence/);
  assert.doesNotMatch(sub, /Sub two/);

  // ## Overview includes its ### children and stops at ## Empty section
  const overview = sectionBody(md, 'Overview');
  assert.ok(overview !== null);
  assert.match(overview, /### Dead ends/);
  assert.match(overview, /Sub two\./);
  assert.doesNotMatch(overview, /template comment/);

  // Comment-only section collapses to empty after stripHtmlComments
  const empty = sectionBody(md, 'Empty section');
  assert.ok(empty !== null);
  assert.equal(stripHtmlComments(empty).trim(), '');

  // Missing heading returns null
  assert.equal(sectionBody(md, 'Nonexistent'), null);
});

test('M15: parseTable handles short rows, empty cells, escaped pipes, and pipes inside backticks', () => {
  const body = [
    'Intro text.',
    '',
    '| ID | Task | Depends on | Verify | Status |',
    '|---|---|---|---|---|',
    '| A01 | Search \\| filter | — | `npm run anchors | grep Foo` | done |',
    '| A02 | Short row |',
    '| A03 | Empty cells |  | `cmd \\| ok` | todo |',
    '',
    'Trailing prose.',
  ].join('\n');

  const rows = parseTable(body);
  assert.equal(rows.length, 3);
  assert.deepEqual(rows[0], {
    ID: 'A01',
    Task: 'Search | filter',
    'Depends on': '—',
    Verify: '`npm run anchors | grep Foo`',
    Status: 'done',
  });
  assert.deepEqual(rows[1], {
    ID: 'A02',
    Task: 'Short row',
    'Depends on': '',
    Verify: '',
    Status: '',
  });
  assert.equal(rows[2]['Depends on'], '');
  assert.equal(rows[2].Verify, '`cmd \\| ok`');
  assert.equal(rows[2].Status, 'todo');
});

test('version-specific hooks keep the shared fingerprint name and both match paths', () => {
  const source = `
internal open class RowFingerprint(flags: List<String>) : Fingerprint(
    strings = listOf("Row"),
)
val row = if (legacy) FirstLegacyFingerprint.match() else FirstFingerprint.match()
row.method.addInstruction(0, "nop")
`;
  const [fp] = extractFingerprintsFromKotlin('Rows.kt', source);
  assert.equal(fp.name, 'RowFingerprint');
  assert.equal(fp.anchors[0].value, 'Row');
  const [hook] = extractHooksFromKotlin('Rows.kt', source);
  assert.equal(hook.fingerprint, 'FirstLegacyFingerprint / FirstFingerprint');
  assert.deepEqual(extractHooksFromKotlin('Rows.kt', source.replace('else FirstFingerprint.match()', 'else null')), []);
});

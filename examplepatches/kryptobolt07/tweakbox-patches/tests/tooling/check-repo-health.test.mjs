// @ts-check
import assert from 'node:assert/strict';
import { spawnSync } from 'node:child_process';
import { authoredBytes } from '../../scripts/review-boundaries.mjs';
import fs from 'node:fs';
import path from 'node:path';
import { test } from 'node:test';
import { DEFAULT_ROOT, globToRegExp, runChecks } from '../../scripts/check-repo-health.mjs';
import { applyCodeRef, CODE_REF_END, CODE_REF_START, PARTS_END, PARTS_START } from '../../scripts/docs-lib.mjs';
import { PATCH_DIR, GOOD_PATCH, INDEX, ADR, DOSSIER, fixture, check, has } from './health-fixture.mjs';

test('a clean fixture passes with no errors or warnings', (t) => {
  assert.deepEqual(check(fixture(t)), { errors: [], warnings: [], reviews: [] });
});

test('this repository passes its own checks', () => {
  const { errors, warnings, reviews } = runChecks(DEFAULT_ROOT);
  for (const hint of reviews) if (hint.startsWith('file-growth:')) console.log('review  ' + hint);
  assert.deepEqual(errors, []);
  assert.deepEqual(warnings, []);
});

test('globToRegExp handles * within a segment and ** across segments', () => {
  assert.ok(globToRegExp('a/**/*.kt').test('a/b/c/D.kt'));
  assert.ok(globToRegExp('a/**/*.kt').test('a/D.kt'));
  assert.ok(!globToRegExp('a/*.kt').test('a/b/D.kt'));
});

test('dossier map: missing paths and unlisted app sources fail', (t) => {
  const root = fixture(t, {
    'docs/apps/demo/README.md': DOSSIER(
      '| Hide thing | shipped | [demo-thing](../../specs/demo-thing.md) | `patches/src/main/kotlin/app/demo/patches/gone/Gone.kt` |\n',
    ),
  });
  const { errors } = check(root);
  assert.ok(has(errors, 'dossier-map: docs/apps/demo/README.md lists `patches/src/main/kotlin/app/demo/patches/gone/Gone.kt`'));
  assert.equal(errors.filter((e) => e.startsWith('dossier-map-coverage:')).length, 3);
});

test('duplicate TODO ids fail', (t) => {
  const { errors } = check(fixture(t, { 'docs/TODO.md': '**T-001** a\n**T-001** b\n' }));
  assert.ok(has(errors, 'todo-ids: T-001'));
});

test('APKs, bundles, signing keys and analysis files must not be tracked', (t) => {
  const tracked = ['app.apk', 'x/y.apkm', 'patches.mpp', 'morphe-signing.key', 'analysis/app/jadx/A.java', 'analysis/README.md'];
  const { errors } = check(fixture(t), tracked);
  assert.equal(errors.filter((e) => e.startsWith('forbidden-files:')).length, 5);
  assert.ok(!errors.some((e) => e.includes('analysis/README.md')));
});

test('ignore files must stay identical', (t) => {
  const { errors } = check(fixture(t, { '.claudeignore': 'other\n' }));
  assert.ok(has(errors, 'ignore-sync:'));
});

test('Compatibility needs a pinned AppTarget version', (t) => {
  const constants = 'val C = Compatibility(\n  packageName = "com.demo",\n  targets = listOf(AppTarget(version = null, isExperimental = true))\n)\n';
  const { errors } = check(fixture(t, { [`${PATCH_DIR}/shared/Constants.kt`]: constants }));
  assert.ok(has(errors, 'compat-pins:'));
});

test('fail-silent lookups fail unless opted out with a reason', (t) => {
  const bad = `${GOOD_PATCH}\nval a = ThingFingerprint.matchOrNull()\nval b = ThingFingerprint.methodOrNull\n// fail-silent: removed in 2.0, gated by versionCheck\nval c = OtherFingerprint.matchOrNull()\n`;
  const { errors } = check(fixture(t, { [`${PATCH_DIR}/demo/DemoPatch.kt`]: bad }));
  assert.equal(errors.filter((e) => e.startsWith('fail-silent:')).length, 2);
});

test('patch descriptions must end with a period', (t) => {
  const bad = GOOD_PATCH.replace('Hides the thing.', 'Hides the thing');
  const { errors } = check(fixture(t, { [`${PATCH_DIR}/demo/DemoPatch.kt`]: bad }));
  assert.ok(has(errors, 'patch-description:'));
});

test('custom blocks and obfuscated-looking descriptors are warnings, not errors', (t) => {
  const src = `${GOOD_PATCH}\nobject F : Fingerprint(custom = { m, c -> true })\nval bad = "Lb3/k;"\n// not-obfuscated: real package\nval ok = "Lio/ab;"\nval fine = "Lcom/demo/Thing;"\n`;
  const { errors, warnings } = check(fixture(t, { [`${PATCH_DIR}/demo/DemoPatch.kt`]: src }));
  assert.deepEqual(errors, []);
  assert.equal(warnings.filter((w) => w.startsWith('custom-block:')).length, 1);
  assert.equal(warnings.filter((w) => w.startsWith('obfuscated-name:')).length, 1);
});

test('doc metadata: required bullets, enums (including brief spec), dates and summaries', (t) => {
  const root = fixture(t, {
    'docs/decisions/README.md': INDEX,
    'docs/decisions/0001-a.md': ADR('0001', 'maybe'),
    'docs/decisions/0002-b.md': ADR('0002', 'superseded'),
    'docs/decisions/0003-c.md': ADR('0003').replace('- **Summary:** We use a thing.\n', ''),
    'docs/journal/README.md': INDEX,
    'docs/journal/2026-01-02-x.md': '# X\n\n- **Date:** `2026-01-03`\n- **Scope:** `repo`\n- **Summary:** s\n',
    'docs/journal/2026-01-04-y.md': '# Y\n\n- **Date:** `2999-01-01`\n- **Scope:** `repo`\n- **Summary:** s\n',
    'docs/specs/demo-idea.md': '# Demo — Idea\n\n- **Status:** `brief`\n- **Updated:** `2026-01-01`\n- **App:** `com.demo`\n- **Summary:** Starter brief.\n\n## Brief\n\nIdea.\n',
  });
  const { errors } = check(root);
  assert.ok(has(errors, 'doc-meta: docs/decisions/0001-a.md Status "maybe"'));
  assert.ok(has(errors, 'doc-meta: docs/decisions/0002-b.md is superseded'));
  assert.ok(has(errors, 'doc-meta: docs/decisions/0003-c.md is missing "- **Summary:**"'));
  assert.ok(has(errors, 'doc-meta: docs/journal/2026-01-02-x.md Date does not match'));
  assert.ok(has(errors, 'doc-meta: docs/journal/2026-01-04-y.md Date 2999-01-01 is in the future'));
  assert.ok(!errors.some((e) => e.includes('demo-idea.md')));
});

test('doc-budget gives non-blocking guidance even in strict mode', (t) => {
  const bigDossier = DOSSIER(
    `| Hide thing | shipped | [demo-thing](../../specs/demo-thing.md) | \`${PATCH_DIR}/**/*.kt\` |\n\n## Notes\n\n${'é'.repeat(6000)}\n`,
  );
  const bigTodo = Array.from({ length: 125 }, (_, i) => `- [ ] **T-${String(i + 1).padStart(3, '0')}** item`).join('\n');
  const root = fixture(t, {
    'docs/apps/demo/README.md': bigDossier,
    'docs/TODO.md': bigTodo,
  });
  const { errors, warnings, reviews } = check(root);
  assert.deepEqual([...errors, ...warnings], []);
  assert.ok(reviews.some(r => r.includes(Buffer.byteLength(bigDossier) + ' authored bytes') && r.includes('Parent:')));
  assert.ok(has(reviews, 'doc-budget: docs/TODO.md'));
  const cli = path.join(DEFAULT_ROOT, 'scripts/check-repo-health.mjs');
  const result = spawnSync(process.execPath, [cli, '--root', root, '--strict'], { encoding: 'utf8' });
  assert.equal(result.status, 0, result.stderr);
  assert.match(result.stdout, /review  doc-budget:/);

  // A normal warning in the same fixture must still block strict verification.
  fs.appendFileSync(path.join(root, PATCH_DIR, 'demo/Fingerprints.kt'), '\nval example = custom = { true }\n');
  const strict = spawnSync(process.execPath, [cli, '--root', root, '--strict'], { encoding: 'utf8' });
  assert.equal(strict.status, 1);
  assert.match(strict.stderr, /warn  custom-block:/);
});

test('measure authored UTF-8 text only, without hiding stale generated blocks', t => {
  const padding = 'x'.repeat(15000);
  assert.equal(authoredBytes('é' + PARTS_START + padding + PARTS_END + CODE_REF_START + padding + CODE_REF_END + '!'), 3);
  assert.ok(authoredBytes(PARTS_START + padding) > 12000);
  const root = fixture(t);
  const spec = path.join(root, 'docs/specs/demo-thing.md');
  fs.writeFileSync(spec, applyCodeRef(fs.readFileSync(spec, 'utf8'), padding));
  const { errors, reviews } = check(root);
  assert.ok(has(errors, 'spec-code-sync:'));
  assert.deepEqual(reviews, []);
});

test('source review covers production and test code independently of dossier mapping', t => {
  const file = 'extensions/demo/src/main/java/Demo.java';
  const src = 'class Demo extends View {\n  void load() { db.rawQuery("x", null); }\n}';
  const { errors, reviews, warnings } = check(fixture(t, {
    [file]: src,
    'extensions/demo/src/test/java/Fake.java': src,
    'other/Feature.kt': 'fun work() { db.rawQuery(); api.newCall() }',
    'scripts/example.mjs': 'fetch(url); fs.writeFileSync(file, body);',
    'build.gradle.kts': 'tasks.register("a") { client.newCall() }',
    'scripts/install.sh': 'curl -f "$url"\nadb install app.apk',
    'analysis/app/Example.java': src,
    'artifacts/example.java': src,
    'node_modules/example/index.js': 'fetch(url); fs.writeFileSync(file, body);',
    'other/build/Example.java': src,
    'vendor/example.java': src,
    'other/fixtures/example.java': src,
  }));
  assert.ok(has(errors, 'dossier-map-coverage:'));
  assert.deepEqual(warnings, []);
  assert.equal(reviews.length, 6);
  for (const rel of [file, 'src/test/java/Fake.java', 'other/Feature.kt', 'scripts/example.mjs', 'build.gradle.kts', 'scripts/install.sh']) {
    assert.ok(reviews.some(line => line.startsWith('code-focus: ') && line.includes(rel + ':')), rel);
  }
});

test('one shared skills directory, validated links and a Claude redirect', t => {
  const files = {
    '.agents/skills/sample/SKILL.md': '# Sample\n',
    'CLAUDE.md': '[Sample](.agents/skills/sample/SKILL.md)',
  };
  const root = fixture(t, files);
  assert.ok(has(check(root).errors, 'skill-source:'));
  fs.mkdirSync(path.join(root, '.claude'));
  fs.symlinkSync('../.agents/skills', path.join(root, '.claude/skills'), 'dir');
  assert.deepEqual(check(root).errors, []);
  fs.appendFileSync(path.join(root, '.agents/skills/sample/SKILL.md'), '[Guide](missing.md)');
  assert.ok(has(check(root).errors, 'doc-links: .agents/skills/sample/SKILL.md'));
  assert.ok(has(check(fixture(t, { ...files, '.claude/skills/sample/SKILL.md': '# Fork' })).errors, 'skill-source:'));
  assert.deepEqual(check(fixture(t, { ...files, '.claude/skills': '../.agents/skills' })).errors, []);
  assert.ok(has(check(fixture(t, { ...files, '.claude/skills': '../elsewhere' })).errors, 'skill-source:'));
});

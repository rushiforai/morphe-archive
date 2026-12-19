// Tests for scripts/check-repo-health.mjs against synthetic fixture repos.
import assert from 'node:assert/strict';
import { spawnSync } from 'node:child_process';
import { authoredBytes } from '../../scripts/review-boundaries.mjs';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { test } from 'node:test';
import { DEFAULT_ROOT, globToRegExp, runChecks } from '../../scripts/check-repo-health.mjs';
import {
  applyCodeRef,
  applyIndex,
  applyParts,
  CODE_REF_END,
  CODE_REF_START,
  collectDocs,
  INDEX_END,
  INDEX_START,
  PARTS_END,
  PARTS_START,
  renderIndexes,
  renderPartIndexes,
  renderSpecCodeRefs,
} from '../../scripts/docs-lib.mjs';

const PATCH_DIR = 'patches/src/main/kotlin/app/demo/patches';

const GOOD_CONSTANTS = `
val COMPATIBILITY_DEMO = Compatibility(
    name = "Demo",
    packageName = "com.demo",
    targets = listOf(AppTarget(version = "1.2.3"), AppTarget(version = null, isExperimental = true))
)
`;

const GOOD_FINGERPRINTS = `
/** Decides whether the thing is shown. */
object ThingFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(
        string("show_thing_flag"),
        literal(42)
    )
)
`;

const GOOD_PATCH = `
private const val EXTENSION_CLASS = "Lapp/tweakbox/extension/demo/ThingPatch;"

val demoPatch = patch(
    name = "Hide thing",
    description = "Hides the thing.",
) {
    execute {
        ThingFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, \$EXTENSION_CLASS->shouldHide()Z
                move-result v0
                return v0
            """
        )
    }
}
`;

const INDEX = `${INDEX_START}\n${INDEX_END}\n`;
const PARTS = `${PARTS_START}\n${PARTS_END}\n`;
const CODE_REF = `${CODE_REF_START}\n${CODE_REF_END}\n`;

const ADR = (n, status = 'accepted', extra = '') =>
  `# ${n}. Use a thing\n\n- **Status:** \`${status}\`\n- **Date:** \`2026-01-01\`\n- **Scope:** \`repo\`\n- **Summary:** We use a thing.\n${extra}\n## Context\n\nBecause.\n`;

const DOSSIER = (body = '', extra = '', title = '# Demo') =>
  `${title}\n\n- **App:** \`com.demo\`\n- **Updated:** \`2026-01-01\`\n- **Summary:** Demo app.\n${extra}\n## Feature & patch status\n\n${body}`;

const SPEC = (status, extra = '', body = '') =>
  `# Demo — Thing\n\n- **Status:** \`${status}\`\n- **Updated:** \`2026-01-01\`\n- **App:** \`com.demo\`\n- **Summary:** Hides the thing.\n- **Patch(es):** Hide thing (\`${PATCH_DIR}/demo/DemoPatch.kt\`)\n- **Compatibility:** \`COMPATIBILITY_DEMO\`\n${extra}\n## Summary\n\nIt hides the thing.\n\n## Fingerprints & hooks\n\n${CODE_REF}${body}`;

/** Regenerate every index, parts table, and spec code-ref block, as `npm run docs:index` does. */
function reindex(root) {
  const docs = collectDocs(root);
  for (const [rel, body] of Object.entries(renderIndexes(docs))) {
    const abs = path.join(root, rel);
    if (!fs.existsSync(abs)) continue;
    const next = applyIndex(fs.readFileSync(abs, 'utf8'), body);
    if (next !== null) fs.writeFileSync(abs, next);
  }
  for (const [rel, body] of Object.entries(renderPartIndexes(docs))) {
    const abs = path.join(root, rel);
    if (!fs.existsSync(abs)) continue;
    const current = fs.readFileSync(abs, 'utf8');
    if (!current.includes(PARTS_START)) continue;
    const next = applyParts(current, body);
    if (next !== null) fs.writeFileSync(abs, next);
  }
  for (const [rel, body] of Object.entries(renderSpecCodeRefs(root, docs))) {
    const abs = path.join(root, rel);
    if (!fs.existsSync(abs)) continue;
    const next = applyCodeRef(fs.readFileSync(abs, 'utf8'), body);
    if (next !== null) fs.writeFileSync(abs, next);
  }
}

/** Build a minimal repo that passes every check, then apply `files` overrides (null deletes). */
function fixture(t, files = {}, { index = true } = {}) {
  const root = fs.mkdtempSync(path.join(os.tmpdir(), 'tweakbox-health-'));
  t.after(() => fs.rmSync(root, { recursive: true, force: true }));
  const base = {
    'docs/apps/README.md': `# Apps\n\n${INDEX}`,
    'docs/apps/demo/README.md': DOSSIER(
      `| Hide thing | shipped | [demo-thing](../../specs/demo-thing.md) | \`${PATCH_DIR}/**/*.kt\` |\n`,
    ),
    'docs/specs/README.md': `# Specs\n\n${INDEX}`,
    'docs/specs/demo-thing.md': SPEC('shipped', '', '\nValidated on 1.2.3.\n'),
    'docs/TODO.md': '- [ ] **T-001** one\n- [ ] **T-002** two\n',
    '.aiignore': 'analysis/\n',
    '.claudeignore': 'analysis/\n',
    [`${PATCH_DIR}/shared/Constants.kt`]: GOOD_CONSTANTS,
    [`${PATCH_DIR}/demo/Fingerprints.kt`]: GOOD_FINGERPRINTS,
    [`${PATCH_DIR}/demo/DemoPatch.kt`]: GOOD_PATCH,
  };
  for (const [rel, content] of Object.entries({ ...base, ...files })) {
    if (content === null) continue;
    fs.mkdirSync(path.dirname(path.join(root, rel)), { recursive: true });
    fs.writeFileSync(path.join(root, rel), content);
  }
  if (index) reindex(root);
  return root;
}

const check = (root, trackedFiles = []) => runChecks(root, { trackedFiles });
const has = (list, prefix) => list.some((m) => m.startsWith(prefix));

test('a clean fixture passes with no errors or warnings', (t) => {
  assert.deepEqual(check(fixture(t)), { errors: [], warnings: [], reviews: [] });
});

test('this repository passes its own checks', () => {
  const { errors, warnings } = runChecks(DEFAULT_ROOT);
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

test('superseded ADRs must pair Supersedes <-> Superseded by bidirectionally', (t) => {
  const paired = fixture(t, {
    'docs/decisions/README.md': INDEX,
    'docs/decisions/0001-a.md': ADR('0001', 'superseded', '- **Superseded by:** [0002](0002-b.md)\n'),
    'docs/decisions/0002-b.md': ADR('0002', 'accepted', '- **Supersedes:** [0001](0001-a.md)\n'),
  });
  assert.deepEqual(check(paired).errors, []);

  const oneSided = fixture(t, {
    'docs/decisions/README.md': INDEX,
    'docs/decisions/0001-a.md': ADR('0001', 'superseded', '- **Superseded by:** [0002](0002-b.md)\n'),
    'docs/decisions/0002-b.md': ADR('0002'),
  });
  assert.ok(has(check(oneSided).errors, 'doc-meta: docs/decisions/0001-a.md is Superseded by'));

  const reverseOneSided = fixture(t, {
    'docs/decisions/README.md': INDEX,
    'docs/decisions/0001-a.md': ADR('0001'),
    'docs/decisions/0002-b.md': ADR('0002', 'accepted', '- **Supersedes:** [0001](0001-a.md)\n'),
  });
  assert.ok(has(check(reverseOneSided).errors, 'doc-meta: docs/decisions/0002-b.md Supersedes'));
});

test('doc indexes must be regenerated after a change', (t) => {
  const root = fixture(t, { 'docs/decisions/README.md': INDEX, 'docs/decisions/0001-a.md': ADR('0001') }, { index: false });
  assert.ok(has(check(root).errors, 'doc-index: docs/decisions/README.md is out of date'));
  reindex(root);
  assert.deepEqual(check(root).errors, []);
  assert.match(fs.readFileSync(path.join(root, 'docs/decisions/README.md'), 'utf8'), /\[0001\. Use a thing\]\(0001-a\.md\)/);
});

test('relative links and #heading-slug anchors in docs and nested AGENTS.md must resolve', (t) => {
  const root = fixture(t, {
    'docs/guides/target.md': '# Target\n\n## Real Section\n\nBody.\n',
    'docs/guides/g.md':
      '[ok](../TODO.md) [ok-hash](target.md#real-section) [bad](missing.md) [bad-hash](target.md#ghost) [web](https://x.y) `[code](nope.md#x)`\n',
    'patches/AGENTS.md': '# Patches\n\nSee [broken](../docs/nope.md).\n',
  });
  const { errors } = check(root);
  const linkErrs = errors.filter((e) => e.startsWith('doc-links:'));
  assert.equal(linkErrs.length, 3);
  assert.ok(linkErrs.some((e) => e.includes('links to missing.md')));
  assert.ok(linkErrs.some((e) => e.includes('heading #ghost does not exist')));
  assert.ok(linkErrs.some((e) => e.includes('patches/AGENTS.md')));
});

test('knowledge docs must not contain vendor code (including smali refs and Java class decls); guides may show smali', (t) => {
  const root = fixture(t, {
    'docs/journal/README.md': INDEX,
    'docs/journal/2026-01-01-x.md': '# X\n\n- **Date:** `2026-01-01`\n- **Scope:** `repo`\n- **Summary:** s\n\n## Findings\n\n```smali\ninvoke-virtual {p0}, La/b;->c()V\n```\n',
    'docs/apps/demo/README.md': DOSSIER(
      `| Hide thing | shipped | [demo-thing](../../specs/demo-thing.md) | \`${PATCH_DIR}/**/*.kt\` |\n\n## Architecture\n\nSee \`Lab/cd;\` under defpackage and \`Lcom/demo/X;->y()V\` in apktool/smali_classes2/a.smali.\n\npublic final class Leaked {}\n`,
    ),
    'docs/guides/hooks.md': '```smali\ninvoke-static {}, Lapp/X;->y()V\n```\n',
  });
  const vendor = check(root).errors.filter((e) => e.startsWith('vendor-code:'));
  assert.ok(vendor.some((e) => e.includes('docs/journal/2026-01-01-x.md') && e.includes('code block')));
  assert.ok(vendor.some((e) => e.includes('docs/apps/demo/README.md') && e.includes('descriptor')));
  assert.ok(vendor.some((e) => e.includes('docs/apps/demo/README.md') && e.includes('smali member reference')));
  assert.ok(vendor.some((e) => e.includes('docs/apps/demo/README.md') && e.includes('apktool smali')));
  assert.ok(vendor.some((e) => e.includes('docs/apps/demo/README.md') && e.includes('Java class declaration')));
  assert.ok(!vendor.some((e) => e.includes('docs/guides/')));
});

test('bidirectional journal corrections are enforced and badged in index', (t) => {
  const oneSided = fixture(t, {
    'docs/journal/README.md': INDEX,
    'docs/journal/2026-01-01-old.md': '# Old\n\n- **Date:** `2026-01-01`\n- **Scope:** `demo`\n- **Summary:** old\n',
    'docs/journal/2026-01-02-new.md':
      '# New\n\n- **Date:** `2026-01-02`\n- **Scope:** `demo`\n- **Summary:** new\n- **Corrects:** [old](2026-01-01-old.md)\n',
  });
  assert.ok(has(check(oneSided).errors, 'journal-corrections: docs/journal/2026-01-02-new.md Corrects'));

  const paired = fixture(t, {
    'docs/journal/README.md': INDEX,
    'docs/journal/2026-01-01-old.md':
      '# Old\n\n- **Date:** `2026-01-01`\n- **Scope:** `demo`\n- **Summary:** old\n- **Corrected by:** [new](2026-01-02-new.md)\n',
    'docs/journal/2026-01-02-new.md':
      '# New\n\n- **Date:** `2026-01-02`\n- **Scope:** `demo`\n- **Summary:** new\n- **Corrects:** [old](2026-01-01-old.md)\n',
  });
  assert.deepEqual(check(paired).errors, []);
  assert.match(fs.readFileSync(path.join(paired, 'docs/journal/README.md'), 'utf8'), /\*\(corrected\)\*/);
});

test('parent-child splits work for dossiers and specs, and orphan parts fail', (t) => {
  const splitRepo = fixture(t, {
    'docs/specs/demo-thing.md': null,
    'docs/apps/demo/README.md': DOSSIER(
      `| Hide thing | shipped | [demo-thing](../../specs/demo-thing/README.md) | \`${PATCH_DIR}/**/*.kt\` |\n\n## Parts\n\n${PARTS}`,
    ),
    'docs/apps/demo/chat.md': '# Demo — Chat\n\n- **Parent:** [README](README.md)\n- **Updated:** `2026-01-01`\n- **Summary:** Chat stack details.\n\n## Stack\n\nRoom DB @v1.2.3.\n',
    'docs/specs/demo-thing/README.md':
      `# Demo — Thing Spec\n\n- **Status:** \`shipped\`\n- **Updated:** \`2026-01-01\`\n- **App:** \`com.demo\`\n- **Summary:** Hides the thing.\n- **Patch(es):** Hide thing (\`${PATCH_DIR}/demo/DemoPatch.kt\`)\n- **Compatibility:** \`COMPATIBILITY_DEMO\`\n\n## Parts\n\n${PARTS}`,
    'docs/specs/demo-thing/implementation.md':
      `# Demo — Thing Implementation\n\n- **Parent:** [README](README.md)\n- **Updated:** \`2026-01-01\`\n- **Summary:** Code sync and verification.\n\n## Fingerprints & hooks\n\n${CODE_REF}\nValidated on 1.2.3.\n`,
  });
  assert.deepEqual(check(splitRepo), { errors: [], warnings: [], reviews: [] });
  assert.match(fs.readFileSync(path.join(splitRepo, 'docs/apps/README.md'), 'utf8'), /\*\(1 part\)\*/);
  assert.match(fs.readFileSync(path.join(splitRepo, 'docs/specs/demo-thing/implementation.md'), 'utf8'), /ThingFingerprint/);
  assert.match(fs.readFileSync(path.join(splitRepo, 'docs/specs/demo-thing/implementation.md'), 'utf8'), /ThingPatch\.shouldHide\(\)Z/);

  const orphan = fixture(t, {
    'docs/specs/demo-orphan/part.md': '# Orphan\n\n- **Parent:** [README](README.md)\n- **Updated:** `2026-01-01`\n- **Summary:** s\n',
  });
  assert.ok(has(check(orphan).errors, 'doc-hierarchy: docs/specs/demo-orphan/part.md'));
});

test('spec-code-sync fails when Kotlin fingerprints drift from or are missing from spec code-ref', (t) => {
  const root = fixture(t);
  assert.deepEqual(check(root), { errors: [], warnings: [], reviews: [] });

  fs.writeFileSync(
    path.join(root, `${PATCH_DIR}/demo/Fingerprints.kt`),
    GOOD_FINGERPRINTS.replace('show_thing_flag', 'renamed_flag'),
  );
  assert.ok(has(check(root).errors, 'spec-code-sync: docs/specs/demo-thing.md code-ref block is out of date'));

  const noMarkers = fixture(t, {
    'docs/specs/demo-thing.md': SPEC('in-progress').replace(CODE_REF, 'Manual text only.\n'),
  });
  assert.ok(has(check(noMarkers).errors, 'spec-code-sync: docs/specs/demo-thing.md links Kotlin fingerprints'));
});

test('fact-freshness warns when @v tags or Verified headers lag behind Compatibility pins', (t) => {
  const root = fixture(t, {
    'docs/apps/demo/README.md': DOSSIER(
      `| Hide thing | shipped | [demo-thing](../../specs/demo-thing.md) | \`${PATCH_DIR}/**/*.kt\` |\n\n## Architecture\n\nUses room DB @v1.1.0 and current @v1.2.3.\n`,
      '- **Verified:** `1.0.0`\n',
    ),
  });
  const { errors, warnings } = check(root);
  assert.deepEqual(errors, []);
  const fresh = warnings.filter((w) => w.startsWith('fact-freshness:'));
  assert.equal(fresh.length, 2);
  assert.ok(fresh.some((w) => w.includes('Verified 1.0.0')));
  assert.ok(fresh.some((w) => w.includes('@v1.1.0')));
});

test('spec coverage: patched apps need a spec, active specs need dossier links and real paths', (t) => {
  const noSpec = fixture(t, {
    'docs/specs/demo-thing.md': null,
    'docs/apps/demo/README.md': DOSSIER(`| Hide thing | shipped | — | \`${PATCH_DIR}/**/*.kt\` |\n`),
  });
  assert.ok(has(check(noSpec).errors, 'spec-coverage: docs/apps/demo/README.md maps patch sources'));

  const unmapped = fixture(t, {
    'docs/apps/demo/README.md': DOSSIER(`| Hide thing | template | — | \`${PATCH_DIR}/**/*.kt\` |\n`, '', '# Demo (template)'),
    'docs/specs/demo-thing.md': SPEC('in-progress').replace('demo/DemoPatch.kt', 'demo/Gone.kt'),
  });
  const { errors } = check(unmapped);
  assert.ok(has(errors, 'spec-coverage: docs/specs/demo-thing.md is in-progress but not linked in an app dossier'));
  assert.ok(has(errors, 'spec-coverage: docs/specs/demo-thing.md names'));

  const extensionOnly = fixture(t, {
    'extensions/demo/build.gradle.kts': '',
    'docs/specs/demo-thing.md': SPEC('in-progress', '- **Extension:** `extensions/demo/`\n')
      .replace(`${PATCH_DIR}/demo/DemoPatch.kt`, 'none'),
  });
  assert.ok(has(check(extensionOnly).errors, 'spec-coverage: docs/specs/demo-thing.md is in-progress but its Patch(es)'));

  const brief = fixture(t, {
    'docs/apps/demo/README.md': DOSSIER(`| Hide thing | template | — | \`${PATCH_DIR}/**/*.kt\` |\n`, '', '# Demo (template)'),
    'docs/specs/demo-thing.md': SPEC('brief'),
  });
  assert.deepEqual(check(brief).errors, []);
});

test('spec targets: shipped specs must name every pinned version', (t) => {
  const files = (status, body = '') => ({
    'docs/specs/demo-thing.md': SPEC(status, '', body),
  });
  assert.ok(has(check(fixture(t, files('shipped'))).errors, 'spec-targets: docs/specs/demo-thing.md does not mention 1.2.3'));
  const inProgress = check(fixture(t, files('in-progress')));
  assert.deepEqual(inProgress.errors, []);
  assert.ok(has(inProgress.warnings, 'spec-targets:'));
  assert.deepEqual(check(fixture(t, files('shipped', '\nValidated on 1.2.3.\n'))).errors, []);
});

test('M2: duplicate ADR numbers (filename & title) fail and adr-ref checks only scoped refs, not years', (t) => {
  const dupFile = fixture(t, {
    'docs/decisions/README.md': INDEX,
    'docs/decisions/0001-a.md': ADR('0001'),
    'docs/decisions/0001-b.md': ADR('0001'),
  });
  assert.ok(has(check(dupFile).errors, 'adr-number: duplicate ADR number 0001'));

  const dupTitle = fixture(t, {
    'docs/decisions/README.md': INDEX,
    'docs/decisions/0001-a.md': ADR('0001'),
    'docs/decisions/0002-b.md': ADR('0001'),
  });
  assert.ok(has(check(dupTitle).errors, 'adr-number: duplicate ADR title number 0001'));

  const dangling = fixture(t, {
    'docs/decisions/README.md': INDEX,
    'docs/decisions/0001-a.md': ADR('0001', 'accepted', '- **Related:** `0099`\n') + '\nSee ADR 0088 and [0077](0001-a.md).\n',
  });
  const refErrs = check(dangling).errors.filter((e) => e.startsWith('adr-ref:'));
  assert.ok(refErrs.some((e) => e.includes('ADR 0099')));
  assert.ok(refErrs.some((e) => e.includes('ADR 0088')));
  assert.ok(refErrs.some((e) => e.includes('ADR 0077')));

  // Year 2026 in Related/body, @v2026.49.0, external [2026](https://...), and ISO dates must NOT trip adr-ref
  const safeYears = fixture(t, {
    'docs/decisions/README.md': INDEX,
    'docs/journal/README.md': INDEX,
    'docs/journal/2026-01-01-log.md': '# Log\n\n- **Date:** `2026-01-01`\n- **Scope:** `demo`\n- **Summary:** Log.\n\n## Notes\n\nChecked in 2026 on 1.2.3.\n',
    'docs/decisions/0001-a.md':
      ADR('0001', 'accepted', '- **Related:** 2026 roadmap, [journal](../journal/2026-01-01-log.md), [2026](https://example.com)\n') +
      '\nReviewed in 2026 for @v2026.49.0 ([2026](https://example.com), port 3000, build 1337).\n',
  });
  assert.deepEqual(check(safeYears).errors, []);
});

test('M3: ## Dead ends passes when absent or @v-tagged, errors when comment-only, warns when untagged', (t) => {
  const commentOnly = fixture(t, {
    'docs/specs/demo-thing.md':
      SPEC('shipped', '', '\nValidated on 1.2.3.\n\n## Dead ends\n\n<!-- omit if empty -->\n'),
  });
  assert.ok(has(check(commentOnly).errors, 'dead-ends-empty: docs/specs/demo-thing.md'));

  const untagged = fixture(t, {
    'docs/specs/demo-thing.md':
      SPEC('shipped', '', '\nValidated on 1.2.3.\n\n## Dead ends\n\n- Do not hook View.onDraw: triggers every frame.\n'),
  });
  const untaggedRes = check(untagged);
  assert.deepEqual(untaggedRes.errors, []);
  assert.ok(has(untaggedRes.warnings, 'dead-ends-untagged: docs/specs/demo-thing.md'));

  const populated = fixture(t, {
    'docs/specs/demo-thing.md':
      SPEC('shipped', '', '\nValidated on 1.2.3.\n\n## Dead ends\n\n- Do not hook View.onDraw: triggers every frame @v1.2.3.\n'),
  });
  assert.deepEqual(check(populated), { errors: [], warnings: [], reviews: [] });

  // Copying docs/templates/spec.md verbatim (with valid metadata dates/links) must not trigger dead-ends-empty
  const tpl = fs
    .readFileSync(path.join(DEFAULT_ROOT, 'docs/templates/spec.md'), 'utf8')
    .replace('`brief` | `proposed` | `in-progress` | `shipped` | `retired`', '`brief`')
    .replace('`YYYY-MM-DD`', '`2026-01-01`')
    .replace('[ADR NNNN](../decisions/NNNN-slug.md) | none', 'none');
  const fromTemplate = fixture(t, { 'docs/specs/demo-from-template.md': tpl });
  assert.deepEqual(check(fromTemplate).errors, []);
});

test('execution plans need a populated step table and the documented columns', (t) => {
  const plan = (table) => fixture(t, {
    'docs/specs/demo-thing.md': SPEC('in-progress', '', `\n## Execution plan\n\n${table}\n`),
  });
  assert.ok(has(check(plan('<!-- pending -->')).errors, 'exec-plan-empty:'));
  const incomplete = plan('| ID | Task | Verify | Status |\n|---|---|---|---|\n| A01 | | check | done |');
  const { errors } = check(incomplete);
  assert.ok(has(errors, 'exec-plan-columns:'));
  assert.ok(has(errors, 'exec-plan-task:'));
});

test('execution plan IDs and dependencies are scoped to a whole split spec', (t) => {
  const header = '\n## Execution plan\n\n| ID | Task | Files | Depends on | Verify | Status |\n|---|---|---|---|---|---|\n';
  const split = (stepId, dependsOn) => fixture(t, {
    'docs/specs/demo-thing.md': null,
    'docs/apps/demo/README.md': DOSSIER(
      `| Hide thing | in-progress | [demo-thing](../../specs/demo-thing/README.md) | \`${PATCH_DIR}/**/*.kt\` |\n`,
    ),
    'docs/specs/demo-thing/README.md': SPEC('in-progress', '', `\nValidated on 1.2.3.\n\n## Parts\n\n${PARTS}${header}| A01 | Build | Patch.kt | — | build | done |\n`),
    'docs/specs/demo-thing/impl.md':
      `# Demo implementation\n\n- **Parent:** [README](README.md)\n- **Updated:** \`2026-01-01\`\n- **Summary:** Implementation.\n${header}| ${stepId} | Test | Test.kt | ${dependsOn} | run tests | todo |\n`,
  });
  assert.deepEqual(check(split('A02', 'A01')), { errors: [], warnings: [], reviews: [] });
  assert.ok(has(check(split('A01', '—')).errors, 'exec-plan-ids: docs/specs/demo-thing/impl.md has duplicate'));
  assert.ok(has(check(split('A02', 'A02')).errors, 'exec-plan-deps: docs/specs/demo-thing/impl.md row A02 depends on itself'));
});

test('M4-M5: execution plan validates IDs, deps, verify, status, pipe-in-backticks, split shipped-open, and scope guard', (t) => {
  const badPlan = `
## Execution plan

| ID | Task | Files | Depends on | Verify | Status |
|---|---|---|---|---|---|
| A01 | First step | \`DemoPatch.kt\` | — | \`npm run check | grep ok\` | done |
| A01 | Dup ID | \`DemoPatch.kt\` | A99 |  | paused |
| bad | Malformed ID | \`DemoPatch.kt\` | — | \`./gradlew check\` | todo |
`;
  const bad = fixture(t, {
    'docs/specs/demo-thing.md': SPEC('in-progress', '', `\nValidated on 1.2.3.\n${badPlan}`),
  });
  const errs = check(bad).errors;
  assert.ok(errs.some((e) => e.startsWith('exec-plan-ids:') && e.includes('duplicate')));
  assert.ok(errs.some((e) => e.startsWith('exec-plan-ids:') && e.includes('malformed')));
  assert.ok(errs.some((e) => e.startsWith('exec-plan-deps:') && e.includes('A99')));
  assert.ok(errs.some((e) => e.startsWith('exec-plan-verify:')));
  assert.ok(errs.some((e) => e.startsWith('exec-plan-status:') && e.includes('paused')));

  // Shipped parent + open row in split specPart fails with exec-plan-shipped-open
  const splitOpen = fixture(t, {
    'docs/specs/demo-thing.md': null,
    'docs/apps/demo/README.md': DOSSIER(
      `| Hide thing | shipped | [demo-thing](../../specs/demo-thing/README.md) | \`${PATCH_DIR}/**/*.kt\` |\n`,
    ),
    'docs/specs/demo-thing/README.md':
      `# Demo — Thing\n\n- **Status:** \`shipped\`\n- **Updated:** \`2026-01-01\`\n- **App:** \`com.demo\`\n- **Summary:** Hides the thing.\n- **Patch(es):** Hide thing (\`${PATCH_DIR}/demo/DemoPatch.kt\`)\n- **Compatibility:** \`COMPATIBILITY_DEMO\`\n\n## Parts\n\n${PARTS}`,
    'docs/specs/demo-thing/impl.md':
      `# Demo — Thing Impl\n\n- **Parent:** [README](README.md)\n- **Updated:** \`2026-01-01\`\n- **Summary:** Implementation.\n\n## Fingerprints & hooks\n\n${CODE_REF}\nValidated on 1.2.3.\n\n## Execution plan\n\n| ID | Task | Files | Depends on | Verify | Status |\n|---|---|---|---|---|---|\n| A01 | Land hook | \`DemoPatch.kt\` | — | \`npm run check | grep ok\` | doing |\n`,
  });
  assert.ok(has(check(splitOpen).errors, 'exec-plan-shipped-open: docs/specs/demo-thing/impl.md'));

  // Execution plan in journal fails with exec-plan-place
  const badPlace = fixture(t, {
    'docs/journal/README.md': INDEX,
    'docs/journal/2026-01-01-x.md':
      '# X\n\n- **Date:** `2026-01-01`\n- **Scope:** `demo`\n- **Summary:** s\n\n## Execution plan\n\n| ID | Task | Files | Depends on | Verify | Status |\n|---|---|---|---|---|---|\n| A01 | x | x | — | `true` | done |\n',
  });
  assert.ok(has(check(badPlace).errors, 'exec-plan-place: docs/journal/2026-01-01-x.md'));

  // Full positive fixture with dead ends, execution plan (with pipe inside backticks), and @v tags
  const goodFull = fixture(t, {
    'docs/specs/demo-thing.md': SPEC(
      'shipped',
      '',
      '\nValidated on 1.2.3.\n\n## Dead ends\n\n- Do not hook constructor: runs before DI initializes @v1.2.3.\n\n## Execution plan\n\n| ID | Task | Files | Depends on | Verify | Status |\n|---|---|---|---|---|---|\n| A01 | Add fingerprint | `Fingerprints.kt` | — | `npm run anchors | grep Thing` | done |\n| A02 | Wire extension hook | `DemoPatch.kt` | A01 | `scripts/patch-apk.sh --quiet demo.apk` | done |\n| A03 | Optional toggle | `DemoPatch.kt` | A02 | `adb logcat | grep Demo` | dropped |\n',
    ),
  });
  assert.deepEqual(check(goodFull), { errors: [], warnings: [], reviews: [] });
});

test('interaction contracts: required for active specs with extension code, validated when present', (t) => {
  const extension = '- **Extension:** `extensions/demo/src/main/java/app/demo/Thing.java`\n';
  const header = '\n## Interaction contract\n\n| ID | Action | Expected result | Resets | Keeps | Budget | Check |\n|---|---|---|---|---|---|---|\n';
  const spec = (status, extra, body) => fixture(t, { 'docs/specs/demo-thing.md': SPEC(status, extra, `\nValidated on 1.2.3.\n${body}`) });
  const errs = (root) => check(root).errors;

  assert.ok(has(errs(spec('shipped', extension, '')), 'contract-missing:'));
  assert.ok(!has(errs(spec('brief', extension, '')), 'contract-missing:'));
  assert.ok(!has(errs(spec('shipped', '- **Extension:** none\n', '')), 'contract-missing:'));
  assert.ok(has(errs(spec('shipped', extension, '\n## Interaction contract\n\n<!-- later -->\n')), 'contract-empty:'));
  assert.ok(has(errs(spec('shipped', extension, '\n## Interaction contract\n\n| ID | Action |\n|---|---|\n| I01 | Tap |\n')), 'contract-columns:'));

  const bad = errs(spec('shipped', extension, `${header}| I01 | Tap filter | Results reset | scroll | query | 150 ms | test |\n| I01 | | | — | — | — | — |\n| X9 | Back | Previous state | — | all | — | device |\n`));
  assert.ok(bad.some((e) => e.startsWith('contract-ids:') && e.includes('duplicate')));
  assert.ok(bad.some((e) => e.startsWith('contract-ids:') && e.includes('malformed')));
  assert.ok(bad.some((e) => e.startsWith('contract-cell:') && e.includes('Action')));

  const good = spec('shipped', extension, `${header}| I01 | Tap filter | Results reset | scroll | query | 150 ms | test |\n`);
  assert.deepEqual(errs(good).filter((e) => e.startsWith('contract-')), []);
});

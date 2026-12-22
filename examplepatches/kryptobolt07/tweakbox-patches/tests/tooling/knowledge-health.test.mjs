// @ts-check
import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import { test } from 'node:test';
import { DEFAULT_ROOT } from '../../scripts/check-repo-health.mjs';
import { PATCH_DIR, GOOD_FINGERPRINTS, INDEX, PARTS, CODE_REF, ADR, DOSSIER, SPEC, reindex, fixture, check, has } from './health-fixture.mjs';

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

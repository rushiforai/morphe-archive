// @ts-check
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import { runChecks } from '../../scripts/check-repo-health.mjs';
import { applyCodeRef, applyIndex, applyParts, CODE_REF_END, CODE_REF_START, collectDocs, INDEX_END, INDEX_START, PARTS_END, PARTS_START, renderIndexes, renderPartIndexes, renderSpecCodeRefs } from '../../scripts/docs-lib.mjs';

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

export { PATCH_DIR, GOOD_FINGERPRINTS, GOOD_PATCH, INDEX, PARTS, CODE_REF, ADR, DOSSIER, SPEC, reindex, fixture, check, has };

#!/usr/bin/env node
// @ts-check
/**
 * Fast, zero-dependency repository health checks for Tweakbox Patches (`npm run check`).
 *
 * Errors (exit 1):
 *  1. dossier-map          every backticked patch/extension path or glob in docs/apps/<app>/ exists
 *  2. dossier-map-coverage every app patch .kt and extension source is listed in an app dossier
 *  3. todo-ids             T-NNN ids in docs/TODO.md are unique
 *  4. forbidden-files      no APKs, bundles, .mpp files, signing keys or decompiled analysis/ files are tracked
 *  5. ignore-sync          .aiignore and .claudeignore are identical
 *  6. compat-pins          every Compatibility(...) pins at least one exact AppTarget version
 *  7. fail-silent          no matchOrNull()/methodOrNull-style lookups in patches (opt out: `// fail-silent: <reason>`)
 *  8. patch-description    patch descriptions end with a period
 *  9. doc-meta             ADRs, journal entries, specs, dossiers and child parts carry valid header bullets
 * 10. skill-source         Claude points to the canonical skills directory
 * 11. doc-index            generated README index tables and hub `parts` tables are current (`npm run docs:index`)
 * 12. doc-hierarchy        child parts point to valid hubs, hubs list their children, no orphan split folders
 * 13. doc-links            relative markdown links AND `#heading-slug` anchors in docs/ and AGENTS.md files resolve
 * 14. vendor-code          no decompiled code, smali or obfuscated descriptors in committed knowledge docs
 * 15. journal-corrections  `Corrects:` and `Corrected by:` journal headers are valid and bidirectional
 * 16. spec-coverage        every non-template app dossier with patches links a spec; active specs are listed in a dossier
 * 17. spec-targets         a shipped spec (hub + parts) names every version its Compatibility pins
 * 18. spec-code-sync       active specs with Kotlin fingerprints carry up-to-date `<!-- code-ref:start -->` blocks
 * 19. adr-number/adr-ref   unique 4-digit ADR prefixes (file & title), valid ADR refs, bidirectional Supersedes
 * 20. dead-ends-empty      `## Dead ends` in specs/specParts must be non-empty when present
 * 21. exec-plan-*          `## Execution plan` integrity (IDs, deps, verify, status, shipped-open, spec-only scope)
 * 22. contract-*           active specs with extension code keep an `## Interaction contract` table (ADR 0017)
 *
 * Review prompts (always non-blocking): doc-budget, code-focus.
 *
 * Warnings (exit 0 unless --strict):
 *  - custom-block          `custom = {` fingerprint blocks (allowed only when unavoidable)
 *  - obfuscated-name       type descriptors that look obfuscated, e.g. "Lb3/k;" (opt out: `// not-obfuscated: <reason>`)
 *  - spec-freshness        a spec's patch or extension sources were committed after its `Updated` date
 *  - fact-freshness        `@v<ver>` tags or `Verified:` headers lag behind the app's pinned Compatibility targets
 *  - dead-ends-untagged    `## Dead ends` entry lacks an `@v<version>` tag so `fact-freshness` can flag it on pin bumps
 *
 * CLI: node scripts/check-repo-health.mjs [--strict] [--root <dir>]
 */

import { execFileSync } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { authoredBytes, reviewSources } from './review-boundaries.mjs';
import { extractCodeRef, renderCodeRefMarkdown, resolveKotlinSources } from './anchors-lib.mjs';
import {
  applyCodeRef,
  applyIndex,
  applyParts,
  childrenOf,
  CODE_REF_START,
  collectDocs,
  firstWord,
  headingSlugs,
  KINDS,
  KNOWLEDGE_DIRS,
  parseTable,
  PARTS_START,
  plain,
  renderIndexes,
  renderPartIndexes,
  resolveHeaderLinks,
  resolveParentPath,
  sectionBody,
  specSourcePaths,
  stripHtmlComments,
  versionTags,
  walk,
} from './docs-lib.mjs';

export { walk };

export const DEFAULT_ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');

const PATCH_SRC = 'patches/src/main/kotlin';
const EXTENSIONS = 'extensions';
const SHARED_PATCH_PATHS = [/^patches\/src\/main\/kotlin\/app\/tweakbox\/patches\/shared\//, /^patches\/src\/main\/kotlin\/util\//];
const FORBIDDEN_TRACKED = [
  /\.(apk|apkm|xapk|apks|mpp)$/i,
  /(^|\/)morphe-signing\.key$/,
  /^analysis\/(?!README\.md$)/,
  /^artifacts\//,
];

/** @param {string} root @param {string} rel */
const read = (root, rel) => fs.readFileSync(path.join(root, rel), 'utf8');
/** @param {string} root @param {string} rel */
const exists = (root, rel) => fs.existsSync(path.join(root, rel));

/** Convert a dossier path glob (`*` within a segment, `**` across segments) to a RegExp. */
export function globToRegExp(glob) {
  let re = '';
  for (let i = 0; i < glob.length; i++) {
    const c = glob[i];
    if (c === '*' && glob[i + 1] === '*') {
      re += glob[i + 2] === '/' ? '(?:.*/)?' : '.*';
      i += glob[i + 2] === '/' ? 2 : 1;
    } else if (c === '*') re += '[^/]*';
    else re += c.replace(/[.+?^${}()|[\]\\]/g, '\\$&');
  }
  return new RegExp(`^${re}$`);
}

/** Repo paths quoted in backticks in a markdown file (anything that looks like a path to a file or dir). */
export function backtickedPaths(markdown) {
  const paths = new Set();
  for (const [, p] of markdown.matchAll(/`([^`\s]+)`/g)) {
    if (/^(patches|extensions|docs|scripts|tests|\.github|\.agents|\.claude|gradle)\//.test(p) || /^[\w.-]+\.(md|kts|json|toml|mjs)$/.test(p)) {
      if (!p.includes('<')) paths.add(p.replace(/\/$/, ''));
    }
  }
  return [...paths];
}

/** App-specific patch and extension source files that must be listed in an app dossier. @param {string} root @returns {string[]} */
function appSourceFiles(root) {
  const patches = walk(root, PATCH_SRC).filter(
    (f) => f.endsWith('.kt') && !SHARED_PATCH_PATHS.some((re) => re.test(f)),
  );
  const ext = walk(root, EXTENSIONS).filter((f) => /\/src\/main\/java\/.*\.(java|kt)$/.test(f));
  return [...patches, ...ext];
}

/** Find the balanced-paren argument text after each `name(` occurrence. */
export function callBlocks(text, name) {
  const blocks = [];
  const re = new RegExp(`\\b${name}\\s*\\(`, 'g');
  for (let m = re.exec(text); m; m = re.exec(text)) {
    let depth = 1;
    let i = m.index + m[0].length;
    let inStr = false;
    for (; i < text.length && depth > 0; i++) {
      const c = text[i];
      if (c === '"' && text[i - 1] !== '\\') inStr = !inStr;
      else if (!inStr && c === '(') depth++;
      else if (!inStr && c === ')') depth--;
    }
    blocks.push({ index: m.index, body: text.slice(m.index + m[0].length, i - 1) });
  }
  return blocks;
}

const lineOf = (text, index) => text.slice(0, index).split('\n').length;

/** True when `line` (1-based) or the line before carries `// <tag>: <reason>`. */
function optedOut(lines, line, tag) {
  const re = new RegExp(`//\\s*${tag}:\\s*\\S`);
  return re.test(lines[line - 1] ?? '') || re.test(lines[line - 2] ?? '');
}

/**
 * Run every check.
 * @param {string} root
 * @param {{ trackedFiles?: string[] }} [opts]
 * @returns {{ errors: string[], warnings: string[], reviews: string[] }}
 */
export function runChecks(root = DEFAULT_ROOT, opts = {}) {
  /** @type {string[]} */ const errors = [];
  /** @type {string[]} */ const warnings = [];
  const reviews = reviewSources(root);

  // 1-2. App dossier source mapping (replaces docs/FEATURE-MAP.md)
  const dossierFiles = walk(root, 'docs/apps').filter((f) => /^docs\/apps\/[a-z0-9-]+\/[a-z0-9-]+\.md$/i.test(f));
  const allCodeFiles = [...walk(root, PATCH_SRC), ...walk(root, EXTENSIONS)];
  /** @type {string[]} */
  const mappedPaths = [];
  /** @type {RegExp[]} */
  const mappedGlobs = [];

  for (const df of dossierFiles) {
    const listed = backtickedPaths(read(root, df)).filter((p) => /^(patches|extensions)\//.test(p));
    for (const p of listed) {
      mappedPaths.push(p);
      if (p.includes('*')) {
        const re = globToRegExp(p);
        mappedGlobs.push(re);
        if (!allCodeFiles.some((f) => re.test(f))) errors.push(`dossier-map: ${df} glob \`${p}\` matches no file`);
      } else if (!exists(root, p)) {
        errors.push(`dossier-map: ${df} lists \`${p}\`, which does not exist`);
      }
    }
  }
  for (const f of appSourceFiles(root)) {
    if (!mappedPaths.includes(f) && !mappedGlobs.some((g) => g.test(f))) {
      errors.push(`dossier-map-coverage: ${f} is not listed in any app dossier under docs/apps/<app>/`);
    }
  }

  // 4. TODO ids
  if (exists(root, 'docs/TODO.md')) {
    const seen = new Set();
    for (const [, id] of read(root, 'docs/TODO.md').matchAll(/\*\*(T-\d{3,})\*\*/g)) {
      if (seen.has(id)) errors.push(`todo-ids: ${id} is used more than once in docs/TODO.md`);
      seen.add(id);
    }
  }

  // 5. Forbidden tracked files
  let tracked = opts.trackedFiles;
  if (!tracked) {
    try {
      tracked = execFileSync('git', ['ls-files'], { cwd: root, encoding: 'utf8', stdio: ['ignore', 'pipe', 'ignore'] })
        .split('\n')
        .filter(Boolean);
    } catch {
      tracked = [];
    }
  }
  for (const f of tracked) {
    if (FORBIDDEN_TRACKED.some((re) => re.test(f))) errors.push(`forbidden-files: ${f} must not be committed`);
  }

  // 6. Ignore files in sync
  if (exists(root, '.aiignore') || exists(root, '.claudeignore')) {
    const a = exists(root, '.aiignore') ? read(root, '.aiignore') : null;
    const c = exists(root, '.claudeignore') ? read(root, '.claudeignore') : null;
    if (a !== c) errors.push('ignore-sync: .aiignore and .claudeignore differ (keep them identical)');
  }

  // A single shared skills tree. A real directory here could quietly fork the workflows.
  const alias = path.join(root, '.claude/skills');
  const stat = fs.lstatSync(alias, { throwIfNoEntry: false });
  if (stat || exists(root, 'CLAUDE.md')) {
    const target = '../.agents/skills';
    // Git may check out a symlink as a text file when core.symlinks is disabled.
    const pointsToSkills = stat?.isSymbolicLink() ? fs.readlinkSync(alias) === target
      : stat?.isFile() && read(root, '.claude/skills') === target;
    if (!pointsToSkills || !fs.lstatSync(path.join(root, '.agents/skills'), { throwIfNoEntry: false })?.isDirectory()) {
      errors.push('skill-source: .claude/skills must point to ../.agents/skills with one shared definitions directory');
    }
  }

  // 7-9 and warnings: patch sources
  for (const f of walk(root, PATCH_SRC).filter((p) => p.endsWith('.kt'))) {
    const text = read(root, f);
    const lines = text.split('\n');

    for (const { index, body } of callBlocks(text, 'Compatibility')) {
      if (!/\bpackageName\s*=/.test(body)) continue;
      const pinned = callBlocks(body, 'AppTarget').some((t) => /\bversion\s*=\s*"[^"]+"/.test(t.body));
      if (!pinned) errors.push(`compat-pins: ${f}:${lineOf(text, index)} has no AppTarget with an exact tested version`);
    }

    const failSilent = /\b(?:match|matchAll|singleMatch|matchMethod|matchAllInClass)OrNull\s*\(|\.(?:method|classDef|originalMethod|originalClassDef|instructionMatches|stringMatches)OrNull\b/g;
    for (const m of text.matchAll(failSilent)) {
      const line = lineOf(text, m.index ?? 0);
      if (!optedOut(lines, line, 'fail-silent')) {
        errors.push(`fail-silent: ${f}:${line} uses ${m[0].trim()} (assume fingerprints match; gate by version instead)`);
      }
    }

    for (const { index, body } of callBlocks(text, 'patch')) {
      const d = body.match(/\bdescription\s*=\s*"((?:[^"\\]|\\.)*)"/);
      if (d && !/[.!?]$/.test(d[1].trim())) {
        errors.push(`patch-description: ${f}:${lineOf(text, index)} description should end with a period: "${d[1]}"`);
      }
    }

    for (const m of text.matchAll(/\bcustom\s*=\s*\{/g)) {
      warnings.push(`custom-block: ${f}:${lineOf(text, m.index ?? 0)} uses a custom = { } block; prefer instruction filters`);
    }

    for (const m of text.matchAll(/"(L(?:[A-Za-z0-9$_]+\/)*[A-Za-z0-9$_]+;)"/g)) {
      const segments = m[1].slice(1, -1).split('/');
      const looksObfuscated = segments.length > 1 && segments.every((s) => s.length <= 2);
      const line = lineOf(text, m.index ?? 0);
      if (looksObfuscated && !optedOut(lines, line, 'not-obfuscated')) {
        warnings.push(`obfuscated-name: ${f}:${line} "${m[1]}" looks obfuscated; match it as "L" and anchor on strings or literals`);
      }
    }
  }

  checkKnowledgeBase(root, errors, warnings, reviews);
  return { errors, warnings, reviews };
}

const DATE = /^\d{4}-\d{2}-\d{2}$/;
const today = () => new Date().toISOString().slice(0, 10);

/** Vendor material that must never reach committed knowledge docs (docs/guides may show patch smali). */
const VENDOR_CODE = [
  { re: /^\s*```\s*(smali|java)\b/im, what: 'a smali or Java code block (record the role and anchors in prose)' },
  { re: /^\s*(invoke-(virtual|static|direct|interface|super)|iget-object|iput-object|move-result|\.method\s)/m, what: 'smali instructions' },
  { re: /\bL[A-Za-z0-9_$/]+;->[A-Za-z0-9_$<>]+/, what: 'a smali member reference' },
  { re: /\bdefpackage\b/, what: "jadx's default package (an obfuscated location)" },
  { re: /jadx\/sources\//, what: 'a path into decompiled sources' },
  { re: /apktool\/smali(?:_classes\d+)?\//, what: 'a path into apktool smali output' },
  { re: /\bL(?:[a-z0-9]{1,3}\/)+[A-Za-z0-9$]{1,3};/, what: 'an obfuscated type descriptor' },
  { re: /^\s*(?:public|private|protected)\s+(?:static\s+)?(?:final\s+)?(?:class|interface|enum)\s+[A-Z]/m, what: 'a Java class declaration' },
];

/**
 * Pinned AppTarget versions indexed both by Compatibility constant name and by packageName.
 * @param {string} root
 */
export function compatibilityPins(root) {
  /** @type {Map<string, string[]>} */
  const byConstant = new Map();
  /** @type {Map<string, Set<string>>} */
  const byPackageSet = new Map();
  for (const f of walk(root, PATCH_SRC).filter((p) => p.endsWith('.kt'))) {
    const text = read(root, f);
    for (const { index, body } of callBlocks(text, 'Compatibility')) {
      const name = text.slice(0, index).match(/val\s+(\w+)\s*=\s*$/)?.[1];
      const pkg = body.match(/\bpackageName\s*=\s*"([^"]+)"/)?.[1];
      if (!name || !pkg) continue;
      const versions = /** @type {string[]} */ (
        callBlocks(body, 'AppTarget')
          .map((t) => t.body.match(/\bversion\s*=\s*"([^"]+)"/)?.[1])
          .filter((v) => typeof v === 'string')
      );
      byConstant.set(name, versions);
      if (!byPackageSet.has(pkg)) byPackageSet.set(pkg, new Set());
      for (const v of versions) byPackageSet.get(pkg)?.add(v);
    }
  }
  /** @type {Map<string, string[]>} */
  const byPackage = new Map([...byPackageSet.entries()].map(([k, s]) => [k, [...s]]));
  return { byConstant, byPackage };
}

/** Latest commit (epoch milliseconds and UTC day) touching `paths`, or null outside git or for uncommitted paths. */
function lastCommit(root, paths) {
  try {
    const out = execFileSync('git', ['log', '-1', '--format=%cI', '--', ...paths], {
      cwd: root,
      encoding: 'utf8',
      stdio: ['ignore', 'pipe', 'ignore'],
    }).trim();
    if (!out) return null;
    // Use the same UTC day boundary as today(), including commits made after local midnight.
    const time = Date.parse(out);
    return { time, day: new Date(time).toISOString().slice(0, 10) };
  } catch {
    return null;
  }
}

/**
 * Checks 10-20: the docs knowledge base (docs/README.md).
 * @param {string} root @param {string[]} errors @param {string[]} warnings @param {string[]} reviews
 */
function checkKnowledgeBase(root, errors, warnings, reviews) {
  const docs = collectDocs(root);
  const byRel = new Map(docs.map((d) => [d.rel, d]));

  // 10-11. Header metadata, ADR uniqueness/refs, and advisory size targets
  const decisions = docs.filter((d) => d.kind === 'decision');
  const adrNumbers = new Set(decisions.map((d) => d.name.slice(0, 4)));
  /** @type {Map<string, typeof decisions[number]>} */
  const adrByNumber = new Map();
  /** @type {Map<string, string>} */
  const seenAdrFileNum = new Map();
  /** @type {Map<string, string>} */
  const seenAdrTitleNum = new Map();
  for (const d of decisions) {
    const fileNum = d.name.slice(0, 4);
    if (seenAdrFileNum.has(fileNum)) {
      errors.push(`adr-number: duplicate ADR number ${fileNum} (${seenAdrFileNum.get(fileNum)} and ${d.rel})`);
    } else {
      seenAdrFileNum.set(fileNum, d.rel);
      adrByNumber.set(fileNum, d);
    }
    const titleNum = d.title.match(/^(\d{4})\.\s/)?.[1];
    if (titleNum) {
      if (seenAdrTitleNum.has(titleNum) && seenAdrTitleNum.get(titleNum) !== seenAdrFileNum.get(fileNum)) {
        errors.push(`adr-number: duplicate ADR title number ${titleNum} (${seenAdrTitleNum.get(titleNum)} and ${d.rel})`);
      } else if (!seenAdrTitleNum.has(titleNum)) {
        seenAdrTitleNum.set(titleNum, d.rel);
      }
    }
  }

  /**
   * Extract 4-digit ADR numbers from an ADR-bearing metadata field (ignoring dates, versions, and years).
   * In `Related` (`adrOnly = false`), only explicit ADR citations (`[NNNN](relative)`, `ADR NNNN`,
   * `decisions/NNNN-...`, or 0-padded `0NNN`) match so years like `2026` never false-positive.
   */
  const adrRefsInMetaField = (/** @type {string | undefined} */ value, adrOnly = true) => {
    if (!value) return [];
    const scrubbed = value
      .replace(/\b\d{4}-\d{2}-\d{2}\b/g, ' ')
      .replace(/@?v?\d+\.\d+(?:\.\d+)*/g, ' ');
    /** @type {Set<string>} */
    const out = new Set();
    for (const m of scrubbed.matchAll(/\[(\d{4})\]\((?!https?:|mailto:)[^)]*\)/g)) out.add(m[1]);
    for (const m of scrubbed.matchAll(/\bADR\s+(\d{4})\b/gi)) out.add(m[1]);
    for (const m of scrubbed.matchAll(/decisions\/(\d{4})-[a-z0-9-]+\.md/g)) out.add(m[1]);
    const bareRe = adrOnly
      ? /(?<![A-Za-z0-9_./-])(\d{4})(?![A-Za-z0-9_.-])/g
      : /(?<![A-Za-z0-9_./-])(0\d{3})(?![A-Za-z0-9_.-])/g;
    for (const m of scrubbed.matchAll(bareRe)) out.add(m[1]);
    return [...out];
  };

  for (const d of docs) {
    const def = KINDS[d.kind];
    if (!d.title) errors.push(`doc-meta: ${d.rel} has no "# Title" line`);
    for (const key of def.required) {
      if (!plain(d.meta[key])) errors.push(`doc-meta: ${d.rel} is missing "- **${key}:**"`);
    }
    for (const [key, allowed] of Object.entries(/** @type {Record<string, string[]>} */ (def.enums))) {
      const v = firstWord(d.meta[key]);
      if (v && !allowed.includes(v)) errors.push(`doc-meta: ${d.rel} ${key} "${v}" is not one of ${allowed.join(', ')}`);
    }
    for (const key of ['Date', 'Updated']) {
      const v = plain(d.meta[key]);
      if (!v) continue;
      if (!DATE.test(v)) errors.push(`doc-meta: ${d.rel} ${key} "${v}" is not YYYY-MM-DD`);
      else if (v > today()) errors.push(`doc-meta: ${d.rel} ${key} ${v} is in the future`);
    }
    if ((d.meta.Summary ?? '').length > 220) errors.push(`doc-meta: ${d.rel} Summary is over 220 characters (it is copied into the index)`);
    if (d.kind === 'journal' && plain(d.meta.Date) !== d.name.slice(0, 10)) {
      errors.push(`doc-meta: ${d.rel} Date does not match its file name`);
    }
    if (d.kind === 'decision') {
      const selfNum = d.name.slice(0, 4);
      if (!d.title.startsWith(`${selfNum}. `)) errors.push(`doc-meta: ${d.rel} title must start with "${selfNum}. "`);
      const supersededByNums = adrRefsInMetaField(d.meta['Superseded by'], true);
      const supersedesNums = adrRefsInMetaField(d.meta.Supersedes, true);
      if (firstWord(d.meta.Status) === 'superseded') {
        const valid = supersededByNums.some((n) => adrNumbers.has(n));
        if (!valid) errors.push(`doc-meta: ${d.rel} is superseded but "Superseded by" names no existing ADR`);
      }
      for (const n of supersededByNums) {
        const target = adrByNumber.get(n);
        if (target && !adrRefsInMetaField(target.meta.Supersedes, true).includes(selfNum)) {
          errors.push(`doc-meta: ${d.rel} is Superseded by ${target.rel}, but ${target.rel} lacks "- **Supersedes:**" pointing back to ${selfNum}`);
        }
      }
      for (const n of supersedesNums) {
        const target = adrByNumber.get(n);
        if (target && !adrRefsInMetaField(target.meta['Superseded by'], true).includes(selfNum)) {
          errors.push(`doc-meta: ${d.rel} Supersedes ${target.rel}, but ${target.rel} lacks "- **Superseded by:**" pointing back to ${selfNum}`);
        }
      }
    }
    const bytes = authoredBytes(d.text);
    if (bytes > def.budget) {
      const guidance = d.kind === 'decision' || d.kind === 'journal'
        ? 'Keep one decision or investigation together. Link distinct follow-ups.'
        : 'Split independently useful topics via Parent: where helpful. Keep related evidence together.';
      reviews.push(`doc-budget: ${d.rel} has ${bytes} authored bytes (target ${def.budget}). ${guidance}`);
    }
  }

  // M2: adr-ref across committed docs (metadata fields Related/Supersedes/Superseded by, [NNNN](...) links, ADR NNNN)
  const adrCheckedFiles = walk(root, 'docs').filter((f) => f.endsWith('.md') && !f.startsWith('docs/templates/'));
  for (const rel of adrCheckedFiles) {
    /** @type {Set<string>} */
    const cited = new Set();
    const doc = byRel.get(rel);
    if (doc) {
      for (const n of adrRefsInMetaField(doc.meta.Related, false)) cited.add(n);
      for (const n of adrRefsInMetaField(doc.meta.Supersedes, true)) cited.add(n);
      for (const n of adrRefsInMetaField(doc.meta['Superseded by'], true)) cited.add(n);
    }
    const stripped = read(root, rel).replace(/```[\s\S]*?```/g, '').replace(/`[^`\n]*`/g, '');
    for (const m of stripped.matchAll(/\[(\d{4})\]\((?!https?:|mailto:)[^)]+\)/g)) cited.add(m[1]);
    for (const m of stripped.matchAll(/\bADR\s+(\d{4})\b/g)) cited.add(m[1]);
    for (const n of cited) {
      if (!adrNumbers.has(n)) {
        errors.push(`adr-ref: ${rel} cites ADR ${n}, which does not exist in docs/decisions/`);
      }
    }
  }
  if (exists(root, 'docs/TODO.md') && read(root, 'docs/TODO.md').trimEnd().split('\n').length > 120) {
    reviews.push('doc-budget: docs/TODO.md exceeds 120 lines. Review completed items and move feature details to specs.');
  }

  // 12. Generated top-level README indexes and hub parts tables
  for (const [rel, body] of Object.entries(renderIndexes(docs))) {
    if (!exists(root, rel)) {
      if (exists(root, path.dirname(rel))) errors.push(`doc-index: ${rel} is missing`);
      continue;
    }
    const current = read(root, rel);
    const next = applyIndex(current, body);
    if (next === null) errors.push(`doc-index: ${rel} has no index markers`);
    else if (next !== current) errors.push(`doc-index: ${rel} is out of date (run npm run docs:index)`);
  }

  for (const [rel, body] of Object.entries(renderPartIndexes(docs))) {
    const current = read(root, rel);
    if (!current.includes(PARTS_START)) continue;
    const next = applyParts(current, body);
    if (next === null) errors.push(`doc-index: ${rel} has malformed parts markers`);
    else if (next !== current) errors.push(`doc-index: ${rel} parts table is out of date (run npm run docs:index)`);
  }

  // 13. Parent-child document hierarchy (split dossiers & split specs)
  for (const d of docs.filter((x) => x.kind === 'specPart' || x.kind === 'dossierPart')) {
    const parentRel = resolveParentPath(d);
    const expectedKind = d.kind === 'specPart' ? 'spec' : 'dossier';
    const expectedParent = `${path.posix.dirname(d.rel)}/README.md`;
    if (!parentRel) {
      errors.push(`doc-hierarchy: ${d.rel} must link its hub in "- **Parent:**" (expected ${expectedParent})`);
      continue;
    }
    const parentDoc = byRel.get(parentRel);
    if (!parentDoc || parentDoc.kind !== expectedKind) {
      errors.push(`doc-hierarchy: ${d.rel} Parent ${parentRel} is not an existing ${expectedKind} hub`);
      continue;
    }
    if (parentRel !== expectedParent) {
      errors.push(`doc-hierarchy: ${d.rel} Parent ${parentRel} should point to ${expectedParent}`);
    }
    if (!parentDoc.text.includes(PARTS_START) && !parentDoc.text.includes(d.name)) {
      errors.push(`doc-hierarchy: hub ${parentDoc.rel} does not list child part ${d.name} (link it or add <!-- parts:start --> markers)`);
    }
  }
  // Reject orphaned spec subfolders missing a README.md hub
  for (const f of walk(root, 'docs/specs').filter((p) => /^docs\/specs\/[a-z0-9-]+\/[^/]+\.md$/.test(p))) {
    const hub = `${path.posix.dirname(f)}/README.md`;
    if (!exists(root, hub)) errors.push(`doc-hierarchy: ${f} has no split-spec hub at ${hub}`);
  }

  // 14. Relative links AND #heading-slug anchors
  /** @type {Map<string, Set<string>>} */
  const slugCache = new Map();
  /** @param {string} rel */
  const slugsFor = (rel) => {
    let s = slugCache.get(rel);
    if (!s) {
      s = headingSlugs(read(root, rel));
      slugCache.set(rel, s);
    }
    return s;
  };
  const linked = [
    ...walk(root, 'docs').filter((f) => f.endsWith('.md') && !f.startsWith('docs/templates/')),
    ...walk(root, '.agents/skills').filter(f => f.endsWith('.md')),
    'AGENTS.md',
    'CLAUDE.md',
    'patches/AGENTS.md',
    'extensions/AGENTS.md',
    'scripts/AGENTS.md',
  ];
  for (const f of linked.filter((p) => exists(root, p))) {
    const text = read(root, f).replace(/```[\s\S]*?```/g, '').replace(/`[^`\n]*`/g, '');
    for (const [, target] of text.matchAll(/\]\(([^)\s]+)\)/g)) {
      if (/^(https?:|mailto:)/.test(target)) continue;
      const [filePart, hashPart] = target.split('#');
      const rel = filePart ? path.posix.normalize(path.posix.join(path.posix.dirname(f), filePart)) : f;
      if (!exists(root, rel)) {
        errors.push(`doc-links: ${f} links to ${target}, which does not exist`);
        continue;
      }
      if (hashPart && rel.endsWith('.md')) {
        const slugs = slugsFor(rel);
        if (!slugs.has(decodeURIComponent(hashPart).toLowerCase())) {
          errors.push(`doc-links: ${f} links to ${target}, whose heading #${hashPart} does not exist`);
        }
      }
    }
  }

  // 15. Vendor code in knowledge docs
  for (const f of KNOWLEDGE_DIRS.flatMap((dir) => walk(root, dir)).filter((p) => p.endsWith('.md'))) {
    const text = read(root, f);
    for (const { re, what } of VENDOR_CODE) {
      const m = text.match(re);
      if (m) errors.push(`vendor-code: ${f}:${lineOf(text, m.index ?? 0)} contains ${what}; keep it in analysis/`);
    }
  }

  // 16. Bidirectional journal corrections (`Corrects:` <-> `Corrected by:`)
  for (const j of docs.filter((x) => x.kind === 'journal')) {
    for (const targetRel of resolveHeaderLinks(j.rel, j.meta.Corrects)) {
      const target = byRel.get(targetRel);
      if (!target || target.kind !== 'journal') {
        errors.push(`journal-corrections: ${j.rel} Corrects ${targetRel}, which is not an existing journal entry`);
      } else if (!resolveHeaderLinks(target.rel, target.meta['Corrected by']).includes(j.rel)) {
        errors.push(`journal-corrections: ${j.rel} Corrects ${target.rel}, but ${target.rel} lacks "- **Corrected by:**" pointing back`);
      }
    }
    for (const targetRel of resolveHeaderLinks(j.rel, j.meta['Corrected by'])) {
      const target = byRel.get(targetRel);
      if (!target || target.kind !== 'journal') {
        errors.push(`journal-corrections: ${j.rel} Corrected by ${targetRel}, which is not an existing journal entry`);
      } else if (!resolveHeaderLinks(target.rel, target.meta.Corrects).includes(j.rel)) {
        errors.push(`journal-corrections: ${j.rel} is Corrected by ${target.rel}, but ${target.rel} lacks "- **Corrects:**" pointing back`);
      }
    }
  }

  // 16-18. Spec coverage (via app dossiers), targets, code-ref sync, and freshness
  const dossiers = docs.filter((x) => x.kind === 'dossier');
  const dossierBundles = dossiers.map((hub) => {
    const members = [hub, ...childrenOf(docs, hub.rel)];
    const combined = members.map((m) => m.text).join('\n');
    const paths = backtickedPaths(combined);
    const linkedSpecs = new Set([
      ...members.flatMap((m) =>
        [...m.text.matchAll(/\]\(([^)#\s]+)(?:#[^)\s]*)?\)/g)]
          .map((x) => path.posix.normalize(path.posix.join(path.posix.dirname(m.rel), x[1])))
          .filter((p) => p.startsWith('docs/specs/')),
      ),
      ...paths.filter((p) => p.startsWith('docs/specs/')),
    ]);
    return { hub, combined, paths, linkedSpecs };
  });

  for (const { hub, paths, linkedSpecs } of dossierBundles) {
    const hasPatches = paths.some((p) => p.startsWith('patches/'));
    if (hasPatches && linkedSpecs.size === 0 && !/template/i.test(hub.title)) {
      errors.push(`spec-coverage: ${hub.rel} maps patch sources but links no spec in docs/specs/`);
    }
  }

  const allMappedSpecs = new Set(dossierBundles.flatMap((b) => [...b.linkedSpecs]));
  const { byConstant: pins, byPackage: pinsByPackage } = compatibilityPins(root);
  for (const d of docs.filter((x) => x.kind === 'spec')) {
    const status = firstWord(d.meta.Status);
    const members = [d, ...childrenOf(docs, d.rel)];
    const sourcePaths = specSourcePaths(d);

    // Check any code-ref blocks present on specs of any status
    const ktFiles = resolveKotlinSources(root, sourcePaths);
    const codeRefData = ktFiles.length ? extractCodeRef(root, ktFiles) : { fingerprints: [], hooks: [] };
    const expectedCodeRef = ktFiles.length ? renderCodeRefMarkdown(codeRefData) : '_No Kotlin patch sources linked yet._';
    const membersWithCodeRef = members.filter((m) => m.text.includes(CODE_REF_START));
    for (const m of membersWithCodeRef) {
      const next = applyCodeRef(m.text, expectedCodeRef);
      if (next === null) errors.push(`spec-code-sync: ${m.rel} has malformed code-ref markers`);
      else if (next !== m.text) errors.push(`spec-code-sync: ${m.rel} code-ref block is out of date with Kotlin sources (run npm run docs:index)`);
    }

    if (status !== 'in-progress' && status !== 'shipped') continue;

    const specFolder = d.rel.endsWith('/README.md') ? path.posix.dirname(d.rel) : null;
    const isMappedInDossier =
      allMappedSpecs.has(d.rel) ||
      (specFolder !== null && (allMappedSpecs.has(specFolder) || allMappedSpecs.has(`${specFolder}/`)));
    if (!isMappedInDossier) {
      errors.push(`spec-coverage: ${d.rel} is ${status} but not linked in an app dossier under docs/apps/<app>/`);
    }
    if (!ktFiles.some((p) => p.startsWith(`${PATCH_SRC}/`))) {
      errors.push(`spec-coverage: ${d.rel} is ${status} but its Patch(es) field names no Kotlin patch source path`);
    }
    for (const p of sourcePaths) if (!exists(root, p)) errors.push(`spec-coverage: ${d.rel} names \`${p}\`, which does not exist`);

    if (codeRefData.fingerprints.length > 0 && membersWithCodeRef.length === 0) {
      errors.push(
        `spec-code-sync: ${d.rel} links Kotlin fingerprints (${codeRefData.fingerprints.map((f) => f.name).join(', ')}) but has no <!-- code-ref:start --> block (add markers and run npm run docs:index)`,
      );
    }

    // 17. Pinned versions named in the spec (hub or any child part)
    const combinedText = members.map((m) => m.text).join('\n');
    const constant = plain(d.meta.Compatibility).match(/\b[A-Z][A-Z0-9_]+\b/)?.[0];
    if (!constant) errors.push(`spec-targets: ${d.rel} is ${status} but has no "- **Compatibility:**" constant`);
    else if (!pins.has(constant)) errors.push(`spec-targets: ${d.rel} names ${constant}, which is not a Compatibility constant`);
    else {
      for (const v of pins.get(constant) ?? []) {
        if (combinedText.includes(v)) continue;
        const msg = `spec-targets: ${d.rel} does not mention ${v}, pinned in ${constant} (record its verification)`;
        (status === 'shipped' ? errors : warnings).push(msg);
      }
    }

    // Spec freshness against source commits (considering hub + child parts)
    const src = sourcePaths.filter((p) => exists(root, p));
    const srcCommit = src.length ? lastCommit(root, src) : null;
    const specCommit = lastCommit(root, members.map((m) => m.rel));
    const latestUpdated = members
      .map((m) => plain(m.meta.Updated))
      .filter(Boolean)
      .sort()
      .at(-1) ?? '';
    if (srcCommit && specCommit && srcCommit.time > specCommit.time && srcCommit.day > latestUpdated) {
      warnings.push(`spec-freshness: ${d.rel} (Updated ${latestUpdated}) is older than its sources (committed ${srcCommit.day}); review and bump Updated`);
    }
  }

  // Fact freshness: warn when @v<ver> tags or Verified: headers lag behind pinned Compatibility targets
  for (const d of docs.filter((x) => ['dossier', 'dossierPart', 'spec', 'specPart'].includes(x.kind))) {
    const parent = d.kind === 'dossierPart' || d.kind === 'specPart' ? byRel.get(resolveParentPath(d) ?? '') : null;
    const constant = plain(d.meta.Compatibility || parent?.meta.Compatibility).match(/\b[A-Z][A-Z0-9_]+\b/)?.[0];
    const pkg = plain(d.meta.App || parent?.meta.App);
    const pinned = (constant && pins.get(constant)) || (pkg && pinsByPackage.get(pkg)) || null;
    if (!pinned || !pinned.length) continue;

    const verified = plain(d.meta.Verified);
    if (verified && !pinned.includes(verified)) {
      warnings.push(`fact-freshness: ${d.rel} Verified ${verified} is not in current pinned targets (${pinned.join(', ')})`);
    }
    const seenStale = new Set();
    for (const tag of versionTags(d.text)) {
      if (pinned.includes(tag.version) || seenStale.has(tag.version)) continue;
      seenStale.add(tag.version);
      warnings.push(`fact-freshness: ${d.rel}:${tag.line} @v${tag.version} is not in current pinned targets (${pinned.join(', ')})`);
    }
  }

  // M3: Dead ends non-empty when present on spec / specPart, and warn when entries lack @v<version> tags
  for (const d of docs.filter((x) => x.kind === 'spec' || x.kind === 'specPart')) {
    const raw = sectionBody(d.text, 'Dead ends');
    if (raw === null) continue;
    const cleaned = stripHtmlComments(raw);
    if (!cleaned.trim()) {
      errors.push(`dead-ends-empty: ${d.rel} has an empty "## Dead ends" section (add entries or omit the heading)`);
      continue;
    }
    for (const line of cleaned.split('\n')) {
      const trimmed = line.trim();
      if (!trimmed || trimmed.startsWith('#')) continue;
      if (versionTags(trimmed).length === 0) {
        const preview = trimmed.length > 70 ? `${trimmed.slice(0, 67)}...` : trimmed;
        warnings.push(`dead-ends-untagged: ${d.rel} "## Dead ends" entry has no @v<version> tag: "${preview}"`);
      }
    }
  }

  // The brief combines the hub and child rows into a single plan with shared step IDs.
  const EXEC_STATUSES = new Set(['todo', 'doing', 'done', 'dropped']);
  const planColumns = ['ID', 'Task', 'Files', 'Depends on', 'Verify', 'Status'];
  for (const spec of docs.filter((x) => x.kind === 'spec')) {
    const specStatus = firstWord(spec.meta.Status);
    const rows = [spec, ...childrenOf(docs, spec.rel)].flatMap(({ rel, text }) => {
      const raw = sectionBody(text, 'Execution plan');
      if (raw === null) return [];
      const steps = parseTable(stripHtmlComments(raw));
      if (!steps.length) {
        errors.push(`exec-plan-empty: ${rel} needs a step table or the "## Execution plan" heading removed`);
        return [];
      }
      const missing = planColumns.filter((column) => !Object.hasOwn(steps[0], column));
      if (missing.length) errors.push(`exec-plan-columns: ${rel} missing columns: ${missing.join(', ')}`);
      return steps.map((row) => ({ rel, row }));
    });

    /** @type {Set<string>} */
    const seenIds = new Set();
    for (const { rel, row } of rows) {
      const id = plain(row.ID);
      if (!/^[A-Z]\d{2}$/.test(id)) {
        errors.push(`exec-plan-ids: ${rel} has malformed execution plan ID "${id || '(empty)'}" (expected e.g. A01)`);
      } else if (seenIds.has(id)) {
        errors.push(`exec-plan-ids: ${rel} has duplicate execution plan ID "${id}"`);
      } else {
        seenIds.add(id);
      }
    }
    for (const { rel, row } of rows) {
      const rowId = plain(row.ID) || '(row)';
      if (!plain(row.Task)) errors.push(`exec-plan-task: ${rel} row ${rowId} has an empty Task cell`);
      const rawDeps = plain(row['Depends on']);
      if (rawDeps && rawDeps !== '—' && rawDeps !== '-') {
        for (const dep of rawDeps.split(',').map((s) => plain(s)).filter(Boolean)) {
          if (!seenIds.has(dep)) {
            errors.push(`exec-plan-deps: ${rel} row ${rowId} depends on unknown ID "${dep}"`);
          } else if (dep === rowId) {
            errors.push(`exec-plan-deps: ${rel} row ${rowId} depends on itself`);
          }
        }
      }
      const verify = plain(row.Verify);
      if (!verify || verify === '—' || verify === '-') {
        errors.push(`exec-plan-verify: ${rel} row ${rowId} has an empty Verify cell`);
      }
      const st = firstWord(row.Status).toLowerCase();
      if (!EXEC_STATUSES.has(st)) {
        errors.push(`exec-plan-status: ${rel} row ${rowId} has invalid Status "${st || '(empty)'}" (expected todo, doing, done, or dropped)`);
      } else if (specStatus === 'shipped' && st !== 'done' && st !== 'dropped') {
        errors.push(`exec-plan-shipped-open: ${rel} row ${rowId} is "${st}" while spec status is shipped`);
      }
    }
  }

  // M6: Interaction contract (ADR 0017). User-facing extension code needs planned behaviour, written before the code.
  const contractColumns = ['ID', 'Action', 'Expected result', 'Resets', 'Keeps', 'Budget', 'Check'];
  for (const spec of docs.filter((x) => x.kind === 'spec')) {
    const members = [spec, ...childrenOf(docs, spec.rel)];
    const sections = members
      .map(({ rel, text }) => ({ rel, raw: sectionBody(text, 'Interaction contract') }))
      .filter((m) => m.raw !== null);
    const status = firstWord(spec.meta.Status);
    const extension = plain(spec.meta.Extension ?? '');
    const userFacing = extension !== '' && !/^none\b/i.test(extension);
    if (!sections.length) {
      if (userFacing && (status === 'in-progress' || status === 'shipped')) {
        errors.push(`contract-missing: ${spec.rel} is ${status} with extension code but has no "## Interaction contract" (see ADR 0017)`);
      }
      continue;
    }
    /** @type {Set<string>} */
    const seen = new Set();
    for (const { rel, raw } of sections) {
      const rows = parseTable(stripHtmlComments(raw));
      if (!rows.length) {
        errors.push(`contract-empty: ${rel} needs a contract table or the "## Interaction contract" heading removed`);
        continue;
      }
      const missing = contractColumns.filter((column) => !Object.hasOwn(rows[0], column));
      if (missing.length) {
        errors.push(`contract-columns: ${rel} missing columns: ${missing.join(', ')}`);
        continue;
      }
      for (const row of rows) {
        const id = plain(row.ID);
        if (!/^I\d{2}$/.test(id)) errors.push(`contract-ids: ${rel} has malformed contract ID "${id || '(empty)'}" (expected e.g. I01)`);
        else if (seen.has(id)) errors.push(`contract-ids: ${rel} has duplicate contract ID "${id}"`);
        else seen.add(id);
        for (const column of ['Action', 'Expected result', 'Check']) {
          const value = plain(row[column]);
          if (!value || value === '—' || value === '-') errors.push(`contract-cell: ${rel} row ${id || '(row)'} has an empty ${column} cell`);
        }
      }
    }
  }

  // M5: Execution plan scope guard (disallowed in journal, decision, dossier, dossierPart)
  for (const d of docs.filter((x) => ['journal', 'decision', 'dossier', 'dossierPart'].includes(x.kind))) {
    if (sectionBody(d.text, 'Execution plan') !== null) {
      errors.push(`exec-plan-place: ${d.rel} must not contain "## Execution plan" (execution plans belong only in specs)`);
    }
  }
}

function main() {
  const args = process.argv.slice(2);
  const strict = args.includes('--strict');
  const rootIdx = args.indexOf('--root');
  const root = rootIdx >= 0 ? path.resolve(args[rootIdx + 1]) : DEFAULT_ROOT;
  const { errors, warnings, reviews } = runChecks(root);
  for (const review of reviews) console.log(`review  ${review}`);
  for (const w of warnings) console.warn(`warn  ${w}`);
  for (const e of errors) console.error(`error ${e}`);
  const failed = errors.length > 0 || (strict && warnings.length > 0);
  console.log(
    failed
      ? `repo health: ${errors.length} error(s), ${warnings.length} warning(s)`
      : `repo health: ok${warnings.length ? ` (${warnings.length} warning(s))` : ''}`,
  );
  process.exit(failed ? 1 : 0);
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) main();

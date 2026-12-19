// @ts-check
/**
 * Shared model of the docs knowledge base (docs/README.md): document kinds, parent-child splits,
 * header metadata, heading anchors, freshness/evidence tokens, and generated index/parts/code-ref
 * blocks that `npm run docs:index` writes and `npm run check` verifies.
 *
 * Every indexed document starts with `# Title` followed by `- **Key:** value` header bullets.
 * The bullets end at the first `## ` heading.
 */

import fs from 'node:fs';
import path from 'node:path';
import { extractCodeRef, renderCodeRefMarkdown, resolveKotlinSources } from './anchors-lib.mjs';

/** Recursively list files under `rel` (repo-relative, forward slashes), skipping build and dot dirs. */
export function walk(root, rel) {
  const abs = path.join(root, rel);
  if (!fs.existsSync(abs)) return [];
  /** @type {string[]} */
  const out = [];
  for (const entry of fs.readdirSync(abs, { withFileTypes: true })) {
    const child = `${rel}/${entry.name}`;
    if (entry.isDirectory()) {
      if (entry.name === 'build' || entry.name.startsWith('.')) continue;
      out.push(...walk(root, child));
    } else out.push(child);
  }
  return out;
}

/**
 * Document kinds. `files` picks a kind's documents from a list of repo paths.
 * `budget` is an advisory target for authored UTF-8 bytes.
 */
export const KINDS = {
  decision: {
    files: (/** @type {string[]} */ all) => all.filter((f) => /^docs\/decisions\/\d{4}-[a-z0-9-]+\.md$/.test(f)),
    required: ['Status', 'Date', 'Scope', 'Summary'],
    enums: { Status: ['proposed', 'accepted', 'superseded', 'deprecated', 'rejected'] },
    budget: 6000,
    isChild: false,
  },
  journal: {
    files: (/** @type {string[]} */ all) => all.filter((f) => /^docs\/journal\/\d{4}-\d{2}-\d{2}-[a-z0-9-]+\.md$/.test(f)),
    required: ['Date', 'Scope', 'Summary'],
    enums: {},
    budget: 8000,
    isChild: false,
  },
  spec: {
    files: (/** @type {string[]} */ all) =>
      all.filter(
        (f) =>
          (/^docs\/specs\/[a-z0-9-]+\.md$/.test(f) && f !== 'docs/specs/README.md') ||
          /^docs\/specs\/[a-z0-9-]+\/README\.md$/.test(f),
      ),
    required: ['Status', 'Updated', 'App', 'Summary'],
    enums: { Status: ['brief', 'proposed', 'in-progress', 'shipped', 'retired'] },
    budget: 12000,
    isChild: false,
  },
  specPart: {
    files: (/** @type {string[]} */ all) =>
      all.filter((f) => /^docs\/specs\/[a-z0-9-]+\/[a-z0-9-]+\.md$/.test(f) && !f.endsWith('/README.md')),
    required: ['Parent', 'Updated', 'Summary'],
    enums: {},
    budget: 12000,
    isChild: true,
  },
  dossier: {
    files: (/** @type {string[]} */ all) => all.filter((f) => /^docs\/apps\/[a-z0-9-]+\/README\.md$/.test(f)),
    required: ['App', 'Updated', 'Summary'],
    enums: {},
    budget: 12000,
    isChild: false,
  },
  dossierPart: {
    files: (/** @type {string[]} */ all) =>
      all.filter((f) => /^docs\/apps\/[a-z0-9-]+\/[a-z0-9-]+\.md$/.test(f) && !f.endsWith('/README.md')),
    required: ['Parent', 'Updated', 'Summary'],
    enums: {},
    budget: 12000,
    isChild: true,
  },
};

/** Directories whose committed text must stay free of vendor code (journal, dossiers, ADRs, specs). */
export const KNOWLEDGE_DIRS = ['docs/journal', 'docs/apps', 'docs/decisions', 'docs/specs'];

/** Strip backticks and surrounding space from a header value. */
export const plain = (/** @type {string | undefined} */ v) => (v ?? '').replace(/`/g, '').trim();

/** First word of a header value, e.g. "`in-progress` (since …)" → "in-progress". */
export const firstWord = (/** @type {string | undefined} */ v) => plain(v).split(/[\s,;|(]/)[0] ?? '';

/** Strip HTML comments (`<!-- ... -->`) so template comments never count as content. @param {string} text */
export function stripHtmlComments(text) {
  return text.replace(/<!--[\s\S]*?-->/g, '');
}

/**
 * Return the body of the first Markdown heading (`##` or deeper) whose text matches `heading`
 * exactly, or `null`. Ignores headings inside fenced code blocks (``` or ~~~).
 * @param {string} markdown
 * @param {string} heading
 * @returns {string | null}
 */
export function sectionBody(markdown, heading) {
  const target = heading.trim();
  const lines = markdown.split('\n');
  /** @type {string | null} */
  let fenceChar = null;
  let foundLevel = 0;
  /** @type {string[]} */
  const body = [];

  for (const line of lines) {
    const fence = line.match(/^\s*(```+|~~~+)/);
    if (fence) {
      const ch = fence[1][0];
      if (!fenceChar) fenceChar = ch;
      else if (fenceChar === ch) fenceChar = null;
      if (foundLevel) body.push(line);
      continue;
    }
    if (!fenceChar) {
      const m = line.match(/^(#{1,6})\s+(.+?)\s*#*$/);
      if (m) {
        const level = m[1].length;
        if (foundLevel) {
          if (level <= foundLevel) break;
        } else if (level >= 2 && m[2].trim() === target) {
          foundLevel = level;
          continue;
        }
      }
    }
    if (foundLevel) body.push(line);
  }
  return foundLevel ? body.join('\n') : null;
}

/**
 * Split a Markdown pipe-table row on unescaped `|` characters outside backticks.
 * @param {string} line
 * @returns {string[]}
 */
function splitTableRow(line) {
  let s = line.trim();
  if (s.startsWith('|')) s = s.slice(1);
  /** @type {string[]} */
  const cells = [];
  let cur = '';
  let inCode = false;
  let codeTicks = 0;
  let lastWasDelimiter = false;

  for (let i = 0; i < s.length; i++) {
    const ch = s[i];
    if (ch === '`') {
      let run = 1;
      while (s[i + run] === '`') run++;
      cur += '`'.repeat(run);
      if (!inCode) {
        inCode = true;
        codeTicks = run;
      } else if (run === codeTicks) {
        inCode = false;
        codeTicks = 0;
      }
      lastWasDelimiter = false;
      i += run - 1;
      continue;
    }
    if (!inCode && ch === '\\' && s[i + 1] === '|') {
      cur += '|';
      lastWasDelimiter = false;
      i++;
      continue;
    }
    if (!inCode && ch === '|') {
      cells.push(cur.trim());
      cur = '';
      lastWasDelimiter = true;
      continue;
    }
    cur += ch;
    if (!/\s/.test(ch)) lastWasDelimiter = false;
  }
  if (!lastWasDelimiter) cells.push(cur.trim());
  return cells;
}

/** True when a line has at least one unescaped `|` outside backticks. @param {string} line */
function hasUnescapedPipe(line) {
  let inCode = false;
  let codeTicks = 0;
  for (let i = 0; i < line.length; i++) {
    const ch = line[i];
    if (ch === '`') {
      let run = 1;
      while (line[i + run] === '`') run++;
      if (!inCode) {
        inCode = true;
        codeTicks = run;
      } else if (run === codeTicks) {
        inCode = false;
        codeTicks = 0;
      }
      i += run - 1;
      continue;
    }
    if (!inCode && ch === '\\' && line[i + 1] === '|') {
      i++;
      continue;
    }
    if (!inCode && ch === '|') return true;
  }
  return false;
}

/**
 * Parse the first Markdown pipe-table in `body` into `[{ col: value }]`.
 * Tolerates `—`, empty cells, and missing trailing cells, and never splits on `|` inside backticks.
 * @param {string} body
 * @returns {Array<Record<string, string>>}
 */
export function parseTable(body) {
  const lines = body.split('\n');
  /** @type {string | null} */
  let fenceChar = null;
  let headerIdx = -1;
  /** @type {string[]} */
  let headers = [];

  for (let i = 0; i < lines.length - 1; i++) {
    const fence = lines[i].match(/^\s*(```+|~~~+)/);
    if (fence) {
      const ch = fence[1][0];
      if (!fenceChar) fenceChar = ch;
      else if (fenceChar === ch) fenceChar = null;
      continue;
    }
    if (fenceChar) continue;
    if (!hasUnescapedPipe(lines[i]) || !hasUnescapedPipe(lines[i + 1])) continue;
    const sepCells = splitTableRow(lines[i + 1]);
    if (sepCells.length > 0 && sepCells.every((c) => /^:?-{2,}:?$/.test(c))) {
      headers = splitTableRow(lines[i]);
      headerIdx = i;
      break;
    }
  }
  if (headerIdx < 0 || !headers.length) return [];

  /** @type {Array<Record<string, string>>} */
  const rows = [];
  for (let i = headerIdx + 2; i < lines.length; i++) {
    const line = lines[i];
    if (!line.trim() || !hasUnescapedPipe(line)) break;
    const cells = splitTableRow(line);
    /** @type {Record<string, string>} */
    const row = {};
    for (let j = 0; j < headers.length; j++) {
      row[headers[j]] = cells[j] ?? '';
    }
    rows.push(row);
  }
  return rows;
}

/** Parse `# Title` and the `- **Key:** value` header bullets before the first `## ` heading. */
export function parseMeta(text) {
  let title = '';
  /** @type {Record<string, string>} */
  const meta = {};
  for (const line of text.split('\n')) {
    if (line.startsWith('## ')) break;
    if (!title && line.startsWith('# ')) {
      title = line.slice(2).trim();
      continue;
    }
    const m = line.match(/^- \*\*([A-Za-z][A-Za-z ()]*?):\*\*\s*(.*)$/);
    if (m && !(m[1] in meta)) meta[m[1]] = m[2].trim();
  }
  return { title, meta };
}

/**
 * Resolve a markdown link or backticked path in a header field (e.g. `Parent`, `Corrects`, `Corrected by`)
 * relative to `fromRel`. Returns normalized repo-relative paths.
 * @param {string} fromRel
 * @param {string | undefined} value
 * @returns {string[]}
 */
export function resolveHeaderLinks(fromRel, value) {
  if (!value) return [];
  /** @type {Set<string>} */
  const out = new Set();
  for (const m of value.matchAll(/\]\(([^)#\s]+)(?:#[^)\s]*)?\)/g)) {
    if (/^(https?:|mailto:)/.test(m[1])) continue;
    out.add(path.posix.normalize(path.posix.join(path.posix.dirname(fromRel), m[1])));
  }
  for (const m of value.matchAll(/`([^`\s#]+\.md)`/g)) {
    const raw = m[1];
    const resolved = raw.startsWith('docs/') ? raw : path.posix.join(path.posix.dirname(fromRel), raw);
    out.add(path.posix.normalize(resolved));
  }
  return [...out];
}

/** Resolve a document's `Parent` header into a repo-relative path, or null. @param {Doc} doc */
export function resolveParentPath(doc) {
  return resolveHeaderLinks(doc.rel, doc.meta.Parent)[0] ?? null;
}

/** Return direct child docs pointing to `parentRel` via `- **Parent:**`. @param {Doc[]} docs @param {string} parentRel */
export function childrenOf(docs, parentRel) {
  return docs.filter((d) => resolveParentPath(d) === parentRel);
}

/** Extract patch & extension source paths declared in a spec's header bullets. @param {Doc} specDoc */
export function specSourcePaths(specDoc) {
  return [specDoc.meta['Patch(es)'], specDoc.meta.Patch, specDoc.meta.Extension].flatMap((v) =>
    [...(v ?? '').matchAll(/`((?:patches|extensions)\/[^`]+)`/g)].map((m) => m[1].replace(/\/$/, '')),
  );
}

/**
 * GitHub-flavored Markdown heading slugger.
 * Strips inline formatting (`code`, `[text](url)`, emphasis) and punctuation, keeping unicode letters/digits,
 * spaces (turned into `-`), hyphens, and underscores.
 * @param {string} headingText
 */
export function slugifyHeading(headingText) {
  return headingText
    .replace(/\[([^\]]+)\]\([^)]*\)/g, '$1')
    .replace(/`([^`]*)`/g, '$1')
    .replace(/[*_~]+/g, '')
    .trim()
    .toLowerCase()
    .replace(/[^\p{L}\p{N}\s_-]/gu, '')
    .replace(/\s+/g, '-');
}

/**
 * Collect every valid `#heading-slug` in a Markdown document (skipping fenced code blocks).
 * Duplicate headings receive `-1`, `-2`, ... suffixes matching GitHub rendering.
 * @param {string} markdown
 * @returns {Set<string>}
 */
export function headingSlugs(markdown) {
  /** @type {Set<string>} */
  const slugs = new Set();
  /** @type {Map<string, number>} */
  const counts = new Map();
  let inFence = false;
  for (const line of markdown.split('\n')) {
    if (/^\s*```/.test(line)) {
      inFence = !inFence;
      continue;
    }
    if (inFence) continue;
    const m = line.match(/^#{1,6}\s+(.+?)\s*#*$/);
    if (!m) continue;
    const base = slugifyHeading(m[1]);
    if (!base) continue;
    const n = counts.get(base) ?? 0;
    counts.set(base, n + 1);
    slugs.add(n === 0 ? base : `${base}-${n}`);
  }
  return slugs;
}

/**
 * Extract inline `@v<version>` freshness markers (e.g. `@v2026.49.0`) outside fenced code blocks.
 * @param {string} markdown
 * @returns {Array<{ version: string, line: number, text: string }>}
 */
export function versionTags(markdown) {
  /** @type {Array<{ version: string, line: number, text: string }>} */
  const out = [];
  let inFence = false;
  const lines = markdown.split('\n');
  for (let i = 0; i < lines.length; i++) {
    const line = lines[i];
    if (/^\s*```/.test(line)) {
      inFence = !inFence;
      continue;
    }
    if (inFence) continue;
    for (const m of line.matchAll(/(?:^|[\s([`])@v([0-9]+(?:\.[0-9]+)+(?:-[A-Za-z0-9.]+)?)\b/g)) {
      out.push({ version: m[1], line: i + 1, text: line.trim() });
    }
  }
  return out;
}

/**
 * Extract sanitized local-note evidence pointers (`[note:<topic>]` or `[note:<topic>#<anchor>]`) outside code fences.
 * @param {string} markdown
 * @returns {Array<{ topic: string, anchor: string | null, raw: string, line: number, text: string }>}
 */
export function notePointers(markdown) {
  /** @type {Array<{ topic: string, anchor: string | null, raw: string, line: number, text: string }>} */
  const out = [];
  let inFence = false;
  const lines = markdown.split('\n');
  for (let i = 0; i < lines.length; i++) {
    const line = lines[i];
    if (/^\s*```/.test(line)) {
      inFence = !inFence;
      continue;
    }
    if (inFence) continue;
    for (const m of line.matchAll(/\[note:([a-z0-9._/-]+)(?:#([a-z0-9._-]+))?\]/gi)) {
      out.push({
        topic: m[1],
        anchor: m[2] ?? null,
        raw: m[0],
        line: i + 1,
        text: line.trim(),
      });
    }
  }
  return out;
}

/**
 * @typedef {{ kind: keyof typeof KINDS, rel: string, name: string, title: string,
 *   meta: Record<string, string>, text: string }} Doc
 */

/** Collect every indexed document under docs/. @returns {Doc[]} */
export function collectDocs(root) {
  const all = walk(root, 'docs');
  /** @type {Doc[]} */
  const docs = [];
  for (const [kind, def] of Object.entries(KINDS)) {
    for (const rel of def.files(all).sort()) {
      const text = fs.readFileSync(path.join(root, rel), 'utf8');
      const { title, meta } = parseMeta(text);
      docs.push({ kind: /** @type {keyof typeof KINDS} */ (kind), rel, name: path.basename(rel), title, meta, text });
    }
  }
  return docs;
}

const cell = (/** @type {string | undefined} */ s = '') => s.replace(/\|/g, '\\|').replace(/\n/g, ' ').trim() || '—';
const link = (/** @type {string} */ label, /** @type {string} */ from, /** @type {string} */ to) =>
  `[${cell(label)}](${path.posix.relative(path.posix.dirname(from), to)})`;
const table = (/** @type {string[]} */ head, /** @type {string[][]} */ rows) =>
  [`| ${head.join(' | ')} |`, `|${head.map(() => '---').join('|')}|`, ...rows.map((r) => `| ${r.join(' | ')} |`)].join('\n');
const none = (/** @type {string} */ what) => `_No ${what} yet._`;

/**
 * Generated index sections: README path → markdown that goes between the index markers.
 * Top-level indexes stay lean (hubs only), showing compact part counts and `(corrected)` badges.
 * @param {Doc[]} docs
 * @returns {Record<string, string>}
 */
export function renderIndexes(docs) {
  const of = (/** @type {string} */ kind) => docs.filter((d) => d.kind === kind);
  /** @type {Record<string, string>} */
  const out = {};

  const adrFile = 'docs/decisions/README.md';
  const adrs = of('decision');
  out[adrFile] = adrs.length
    ? table(
        ['ADR', 'Status', 'Scope', 'Summary'],
        adrs.map((d) => [link(d.title, adrFile, d.rel), cell(firstWord(d.meta.Status)), cell(plain(d.meta.Scope)), cell(d.meta.Summary)]),
      )
    : none('decisions');

  const journalFile = 'docs/journal/README.md';
  const entries = of('journal').sort((a, b) => b.name.localeCompare(a.name));
  out[journalFile] = entries.length
    ? table(
        ['Date', 'Entry', 'Scope', 'Summary'],
        entries.map((d) => {
          const corrected = plain(d.meta['Corrected by']) ? ' *(corrected)*' : '';
          return [
            cell(plain(d.meta.Date)),
            `${link(d.title, journalFile, d.rel)}${corrected}`,
            cell(plain(d.meta.Scope)),
            cell(d.meta.Summary),
          ];
        }),
      )
    : none('journal entries');

  const specFile = 'docs/specs/README.md';
  const specs = of('spec');
  out[specFile] = specs.length
    ? table(
        ['Spec', 'App', 'Status', 'Summary'],
        specs.map((d) => {
          const parts = childrenOf(docs, d.rel);
          const suffix = parts.length ? ` *(${parts.length} part${parts.length === 1 ? '' : 's'})*` : '';
          return [
            `${link(d.title, specFile, d.rel)}${suffix}`,
            cell(plain(d.meta.App)),
            cell(firstWord(d.meta.Status)),
            cell(d.meta.Summary),
          ];
        }),
      )
    : none('specs');

  const appsFile = 'docs/apps/README.md';
  const dossiers = of('dossier');
  out[appsFile] = dossiers.length
    ? table(
        ['App', 'Package', 'Summary'],
        dossiers.map((d) => {
          const parts = childrenOf(docs, d.rel);
          const suffix = parts.length ? ` *(${parts.length} part${parts.length === 1 ? '' : 's'})*` : '';
          return [`${link(d.title, appsFile, d.rel)}${suffix}`, cell(plain(d.meta.App)), cell(d.meta.Summary)];
        }),
      )
    : none('app dossiers');

  return out;
}

/**
 * Generated child-parts tables for hub documents (dossiers and split specs) that carry
 * `<!-- parts:start ... -->` markers.
 * @param {Doc[]} docs
 * @returns {Record<string, string>}
 */
export function renderPartIndexes(docs) {
  /** @type {Record<string, string>} */
  const out = {};
  for (const hub of docs.filter((d) => d.kind === 'dossier' || d.kind === 'spec')) {
    const parts = childrenOf(docs, hub.rel).sort((a, b) => a.rel.localeCompare(b.rel));
    if (!parts.length && !hub.text.includes(PARTS_START)) continue;
    out[hub.rel] = parts.length
      ? table(
          ['Part', 'Updated', 'Summary'],
          parts.map((p) => [link(p.title || p.name, hub.rel, p.rel), cell(plain(p.meta.Updated)), cell(p.meta.Summary)]),
        )
      : none('parts');
  }
  return out;
}

/**
 * Generated Kotlin code-reference blocks (`<!-- code-ref:start ... -->`) for specs (or a split
 * spec's child part carrying the markers).
 * @param {string} root
 * @param {Doc[]} docs
 * @returns {Record<string, string>}
 */
export function renderSpecCodeRefs(root, docs) {
  /** @type {Record<string, string>} */
  const out = {};
  for (const spec of docs.filter((d) => d.kind === 'spec')) {
    const members = [spec, ...childrenOf(docs, spec.rel)];
    const targets = members.filter((m) => m.text.includes(CODE_REF_START));
    if (!targets.length) continue;
    const sources = specSourcePaths(spec);
    const ktFiles = resolveKotlinSources(root, sources);
    const body = ktFiles.length
      ? renderCodeRefMarkdown(extractCodeRef(root, ktFiles))
      : '_No Kotlin patch sources linked yet._';
    for (const target of targets) {
      out[target.rel] = body;
    }
  }
  return out;
}

export const INDEX_START = '<!-- index:start (generated by `npm run docs:index`; do not edit) -->';
export const INDEX_END = '<!-- index:end -->';

export const PARTS_START = '<!-- parts:start (generated by `npm run docs:index`; do not edit) -->';
export const PARTS_END = '<!-- parts:end -->';

export const CODE_REF_START = '<!-- code-ref:start (generated by `npm run docs:index`; do not edit) -->';
export const CODE_REF_END = '<!-- code-ref:end -->';

/** Replace the generated block between `startMarker` and `endMarker`, or return null if missing. */
export function applyBlock(text, startMarker, endMarker, body) {
  const start = text.indexOf(startMarker);
  const end = text.indexOf(endMarker);
  if (start < 0 || end < start) return null;
  return `${text.slice(0, start + startMarker.length)}\n${body}\n${text.slice(end)}`;
}

/** Replace the generated index section of `text`, or return null when the markers are missing. */
export const applyIndex = (/** @type {string} */ text, /** @type {string} */ body) =>
  applyBlock(text, INDEX_START, INDEX_END, body);

export const applyParts = (/** @type {string} */ text, /** @type {string} */ body) =>
  applyBlock(text, PARTS_START, PARTS_END, body);

export const applyCodeRef = (/** @type {string} */ text, /** @type {string} */ body) =>
  applyBlock(text, CODE_REF_START, CODE_REF_END, body);

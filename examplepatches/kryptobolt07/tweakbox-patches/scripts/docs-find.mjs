#!/usr/bin/env node
// @ts-check
/**
 * Fast, token-efficient search & discovery CLI across committed docs, Kotlin fingerprints/anchors,
 * freshness markers (`--stale`), local-note pointers (`--notes`), and optional local notes (`--local`).
 *
 * Usage:
 *   node scripts/docs-find.mjs <query> [--app <app>] [--kind <kind>] [--local] [--limit <n>] [--json] [--root <dir>]
 *   node scripts/docs-find.mjs --stale [--pin <version>] [--app <app>] [--json] [--root <dir>]
 *   node scripts/docs-find.mjs --notes [--app <app>] [--json] [--root <dir>]
 */

import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { collectRepoAnchors } from './anchors.mjs';
import { compatibilityPins } from './check-repo-health.mjs';
import { collectDocs, notePointers, plain, resolveParentPath, versionTags, walk } from './docs-lib.mjs';

const DEFAULT_ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');

/** Return the nearest heading above `lineNum` (1-based) in `lines`. @param {string[]} lines @param {number} lineNum */
function nearestHeading(lines, lineNum) {
  let heading = '';
  for (let i = Math.min(lineNum - 1, lines.length - 1); i >= 0; i--) {
    const m = lines[i].match(/^#{1,4}\s+(.+)/);
    if (m) {
      heading = m[1].trim();
      break;
    }
  }
  return heading;
}

/** @param {string} s @param {number} [max] */
const clip = (s, max = 140) => {
  const clean = s.replace(/\s+/g, ' ').trim();
  return clean.length > max ? `${clean.slice(0, max - 3)}...` : clean;
};

/**
 * Resolve `[note:<topic>]` against local `analysis/<pkg>/<ver>/notes/<topic>.md` files when present.
 * @param {string} root
 * @param {string | null} pkg
 * @param {string} topic
 */
function findLocalNoteFiles(root, pkg, topic) {
  const analysisDir = path.join(root, 'analysis');
  if (!fs.existsSync(analysisDir)) return [];
  const pkgs = pkg ? [pkg] : fs.readdirSync(analysisDir).filter((d) => fs.statSync(path.join(analysisDir, d)).isDirectory());
  /** @type {string[]} */
  const found = [];
  for (const p of pkgs) {
    const pkgDir = path.join(analysisDir, p);
    if (!fs.existsSync(pkgDir)) continue;
    for (const ver of fs.readdirSync(pkgDir)) {
      const candidate = path.join(pkgDir, ver, 'notes', `${topic}.md`);
      if (fs.existsSync(candidate)) found.push(`analysis/${p}/${ver}/notes/${topic}.md`);
    }
  }
  return found.sort();
}

/**
 * Search committed docs, Kotlin anchors, and optionally local `analysis/` notes.
 * @param {string} root
 * @param {{ query?: string, app?: string | null, kind?: string | null, local?: boolean, stale?: boolean, pin?: string | null, notes?: boolean, limit?: number }} opts
 */
export function searchKnowledgeBase(root, opts = {}) {
  const docs = collectDocs(root);
  const byRel = new Map(docs.map((d) => [d.rel, d]));
  const appFilter = opts.app?.toLowerCase() ?? null;
  const kindFilter = opts.kind?.toLowerCase() ?? null;

  /** Determine effective app slug/package for a doc (inheriting parent for child parts). @param {import('./docs-lib.mjs').Doc} d */
  const docApp = (d) => {
    const parent = d.kind === 'dossierPart' || d.kind === 'specPart' ? byRel.get(resolveParentPath(d) ?? '') : null;
    const raw = [plain(d.meta.App), plain(d.meta.Scope), plain(parent?.meta.App), d.rel].join(' ').toLowerCase();
    return raw;
  };

  /** @param {import('./docs-lib.mjs').Doc} d */
  const matchesFilters = (d) => {
    if (kindFilter && d.kind.toLowerCase() !== kindFilter) return false;
    if (appFilter && !docApp(d).includes(appFilter)) return false;
    return true;
  };

  if (opts.stale) {
    const { byConstant, byPackage } = compatibilityPins(root);
    /** @type {Array<{ file: string, line: number, heading: string, version: string, expected: string[], snippet: string }>} */
    const hits = [];
    for (const d of docs.filter((x) => ['dossier', 'dossierPart', 'spec', 'specPart'].includes(x.kind) && matchesFilters(x))) {
      const parent = d.kind === 'dossierPart' || d.kind === 'specPart' ? byRel.get(resolveParentPath(d) ?? '') : null;
      const constant = plain(d.meta.Compatibility || parent?.meta.Compatibility).match(/\b[A-Z][A-Z0-9_]+\b/)?.[0];
      const pkg = plain(d.meta.App || parent?.meta.App);
      const expected = opts.pin
        ? [opts.pin]
        : (constant && byConstant.get(constant)) || (pkg && byPackage.get(pkg)) || [];
      if (!expected.length) continue;

      const lines = d.text.split('\n');
      const verified = plain(d.meta.Verified);
      if (verified && !expected.includes(verified)) {
        const lineIdx = lines.findIndex((l) => /^- \*\*Verified:\*\*/.test(l));
        hits.push({
          file: d.rel,
          line: lineIdx >= 0 ? lineIdx + 1 : 1,
          heading: d.title,
          version: verified,
          expected,
          snippet: `Verified: ${verified} (pinned: ${expected.join(', ')})`,
        });
      }
      for (const tag of versionTags(d.text)) {
        if (!expected.includes(tag.version)) {
          hits.push({
            file: d.rel,
            line: tag.line,
            heading: nearestHeading(lines, tag.line),
            version: tag.version,
            expected,
            snippet: clip(tag.text),
          });
        }
      }
    }
    return { mode: 'stale', hits };
  }

  if (opts.notes) {
    /** @type {Array<{ file: string, line: number, heading: string, pointer: string, topic: string, anchor: string | null, localFiles: string[], snippet: string }>} */
    const hits = [];
    for (const d of docs.filter(matchesFilters)) {
      const parent = d.kind === 'dossierPart' || d.kind === 'specPart' ? byRel.get(resolveParentPath(d) ?? '') : null;
      const pkg = plain(d.meta.App || parent?.meta.App) || null;
      const lines = d.text.split('\n');
      for (const ptr of notePointers(d.text)) {
        hits.push({
          file: d.rel,
          line: ptr.line,
          heading: nearestHeading(lines, ptr.line),
          pointer: ptr.raw,
          topic: ptr.topic,
          anchor: ptr.anchor,
          localFiles: findLocalNoteFiles(root, pkg, ptr.topic),
          snippet: clip(ptr.text),
        });
      }
    }
    return { mode: 'notes', hits };
  }

  const query = (opts.query ?? '').trim();
  const terms = query.toLowerCase().split(/\s+/).filter(Boolean);
  const limit = opts.limit ?? 40;
  /** @type {Array<{ source: 'doc' | 'anchor' | 'local-note', file: string, line: number, heading: string, snippet: string }>} */
  const hits = [];

  // 1. Committed docs (indexed docs + guides + reference catalogs + TODO)
  const docFiles = walk(root, 'docs')
    .filter((f) => f.endsWith('.md') && !f.startsWith('docs/templates/'))
    .sort();
  for (const rel of docFiles) {
    const doc = byRel.get(rel);
    if (doc && !matchesFilters(doc)) continue;
    if (!doc) {
      if (kindFilter && kindFilter !== 'guide' && kindFilter !== 'reference') continue;
      if (appFilter && !rel.toLowerCase().includes(appFilter)) continue;
    }
    const text = doc ? doc.text : fs.readFileSync(path.join(root, rel), 'utf8');
    const lines = text.split('\n');
    for (let i = 0; i < lines.length; i++) {
      const lower = lines[i].toLowerCase();
      if (terms.length && !terms.every((t) => lower.includes(t))) continue;
      hits.push({
        source: 'doc',
        file: rel,
        line: i + 1,
        heading: nearestHeading(lines, i + 1),
        snippet: clip(lines[i]),
      });
      if (hits.length >= limit) break;
    }
    if (hits.length >= limit) break;
  }

  // 2. Kotlin fingerprints & hooks
  if (hits.length < limit && (!kindFilter || kindFilter === 'anchor' || kindFilter === 'fingerprint')) {
    const { fingerprints, hooks } = collectRepoAnchors(root, appFilter);
    for (const fp of fingerprints) {
      const blob = `${fp.name} ${fp.role} ${fp.anchors.map((a) => `${a.kind} ${a.value}`).join(' ')}`.toLowerCase();
      if (terms.length && !terms.every((t) => blob.includes(t))) continue;
      hits.push({
        source: 'anchor',
        file: fp.file,
        line: fp.line,
        heading: fp.name,
        snippet: clip(`${fp.role ? `${fp.role} — ` : ''}${fp.anchors.map((a) => `${a.kind}(${a.value})`).join(', ')}`),
      });
      if (hits.length >= limit) break;
    }
    for (const h of hooks) {
      if (hits.length >= limit) break;
      const blob = `${h.fingerprint} ${h.patchName ?? ''} ${h.extensionCalls.join(' ')}`.toLowerCase();
      if (terms.length && !terms.every((t) => blob.includes(t))) continue;
      hits.push({
        source: 'anchor',
        file: h.file,
        line: h.line,
        heading: h.fingerprint,
        snippet: clip(`hook -> ${h.extensionCalls.join(', ') || '(inline)'}`),
      });
    }
  }

  // 3. Optional local analysis notes (`--local`)
  if (opts.local && hits.length < limit) {
    const analysisDir = path.join(root, 'analysis');
    if (fs.existsSync(analysisDir)) {
      for (const pkg of fs.readdirSync(analysisDir)) {
        const pkgDir = path.join(analysisDir, pkg);
        if (!fs.statSync(pkgDir).isDirectory()) continue;
        if (appFilter && !pkg.toLowerCase().includes(appFilter)) continue;
        for (const ver of fs.readdirSync(pkgDir)) {
          const notesDir = path.join(pkgDir, ver, 'notes');
          if (!fs.existsSync(notesDir) || !fs.statSync(notesDir).isDirectory()) continue;
          for (const file of fs.readdirSync(notesDir).filter((f) => f.endsWith('.md')).sort()) {
            const rel = `analysis/${pkg}/${ver}/notes/${file}`;
            const lines = fs.readFileSync(path.join(notesDir, file), 'utf8').split('\n');
            for (let i = 0; i < lines.length; i++) {
              const lower = lines[i].toLowerCase();
              if (terms.length && !terms.every((t) => lower.includes(t))) continue;
              hits.push({
                source: 'local-note',
                file: rel,
                line: i + 1,
                heading: nearestHeading(lines, i + 1),
                snippet: clip(lines[i]),
              });
              if (hits.length >= limit) break;
            }
            if (hits.length >= limit) break;
          }
        }
      }
    }
  }

  return { mode: 'search', query, hits };
}

function main() {
  const args = process.argv.slice(2);
  const asJson = args.includes('--json');
  const stale = args.includes('--stale');
  const notes = args.includes('--notes');
  const local = args.includes('--local');

  const flagVal = (/** @type {string} */ name) => {
    const idx = args.indexOf(name);
    return idx >= 0 ? args[idx + 1] : null;
  };
  const root = flagVal('--root') ? path.resolve(/** @type {string} */ (flagVal('--root'))) : DEFAULT_ROOT;
  const app = flagVal('--app');
  const kind = flagVal('--kind');
  const pin = flagVal('--pin');
  const limitRaw = flagVal('--limit');
  const limit = limitRaw ? Number(limitRaw) : 40;

  const queryParts = [];
  for (let i = 0; i < args.length; i++) {
    if (['--json', '--stale', '--notes', '--local'].includes(args[i])) continue;
    if (['--root', '--app', '--kind', '--pin', '--limit'].includes(args[i])) {
      i++;
      continue;
    }
    queryParts.push(args[i]);
  }
  const query = queryParts.join(' ');

  if (!stale && !notes && !query) {
    console.error('usage: node scripts/docs-find.mjs <query> [--app <app>] [--kind <kind>] [--local] [--json]');
    console.error('       node scripts/docs-find.mjs --stale [--pin <ver>] [--app <app>] [--json]');
    console.error('       node scripts/docs-find.mjs --notes [--app <app>] [--json]');
    process.exit(2);
  }

  const res = searchKnowledgeBase(root, { query, app, kind, local, stale, pin, notes, limit });
  if (asJson) {
    console.log(JSON.stringify(res, null, 2));
    return;
  }
  if (!res.hits.length) {
    console.log(stale ? 'No stale @v or Verified markers found.' : notes ? 'No [note:...] pointers found.' : `No matches for "${query}".`);
    return;
  }
  for (const h of res.hits) {
    const loc = `${h.file}:${h.line}`;
    const hd = h.heading ? ` [${h.heading}]` : '';
    if ('localFiles' in h) {
      const status = h.localFiles.length ? `-> ${h.localFiles.join(', ')}` : '(no local note on this machine)';
      console.log(`${loc}${hd} ${h.pointer} ${status}`);
    } else if ('expected' in h) {
      console.log(`${loc}${hd} @v${h.version} (pinned: ${h.expected.join(', ')}) — ${h.snippet}`);
    } else {
      console.log(`${loc}${hd} ${h.snippet}`);
    }
  }
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) main();

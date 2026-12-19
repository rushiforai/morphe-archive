#!/usr/bin/env node
// @ts-check
/**
 * Machine-readable Kotlin fingerprint/hook exporter and cross-version decompile anchor verifier.
 *
 * Usage:
 *   node scripts/anchors.mjs [--json] [--app <app>] [--root <dir>]
 *   node scripts/anchors.mjs check <package> <version> [--compare <old-ver>] [--app <app>] [--json] [--root <dir>]
 *
 * `check` scans `analysis/<package>/<version>/apktool/` (smali + res/values/public.xml) and
 * optionally `jadx/` plus local topic notes (`analysis/<package>/<version>/notes/*.md`) to count
 * anchor occurrences (0 = broken, 1 = unique candidate, >1 = ambiguous) without modifying git.
 */

import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { extractCodeRef } from './anchors-lib.mjs';
import { collectDocs, plain, walk } from './docs-lib.mjs';

const DEFAULT_ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const PATCH_SRC = 'patches/src/main/kotlin';

/** Escape a literal string for RegExp matching. @param {string} s */
const escRe = (s) => s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');

/**
 * Parse optional local note anchor tables under `analysis/<pkg>/<ver>/notes/*.md`.
 * Expected table format: `| Role | Anchor | Kind | ... |` where Kind is `string`, `resource`, or `literal`.
 * @param {string} verDir
 * @returns {Array<{ source: string, name: string, kind: 'string' | 'resource' | 'literal', value: string }>}
 */
export function extractLocalNoteAnchors(verDir) {
  const notesDir = path.join(verDir, 'notes');
  if (!fs.existsSync(notesDir)) return [];
  /** @type {Array<{ source: string, name: string, kind: 'string' | 'resource' | 'literal', value: string }>} */
  const out = [];
  for (const name of fs.readdirSync(notesDir).sort()) {
    if (!name.endsWith('.md')) continue;
    const text = fs.readFileSync(path.join(notesDir, name), 'utf8');
    for (const line of text.split('\n')) {
      if (!line.startsWith('|') || /^\|\s*-/.test(line)) continue;
      const cells = line.split('|').slice(1, -1).map((c) => c.trim());
      if (cells.length < 3) continue;
      const [role, rawAnchor, rawKind] = cells;
      const kind = rawKind.replace(/`/g, '').trim().toLowerCase();
      if (kind !== 'string' && kind !== 'resource' && kind !== 'literal') continue;
      const value = rawAnchor.replace(/^`|`$/g, '').replace(/^"|"$/g, '').trim();
      if (!value) continue;
      out.push({ source: `notes/${name}`, name: role.replace(/`/g, '').trim() || name, kind, value });
    }
  }
  return out;
}

/** Recursively list files matching predicate under an absolute directory. */
function walkAbs(dir, pred, out = []) {
  if (!fs.existsSync(dir)) return out;
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) walkAbs(full, pred, out);
    else if (pred(entry.name)) out.push(full);
  }
  return out;
}

/**
 * Count occurrences of each checkable anchor inside an unpacked `analysis/<package>/<version>/` directory.
 * Scans `apktool/smali*` (and `apktool/res/values/public.xml` for resources), falling back to `jadx/sources`.
 * @param {string} verDir
 * @param {Array<{ source: string, name: string, kind: string, value: string }>} anchors
 */
export function checkAnchorsInVersion(verDir, anchors) {
  const apktoolDir = path.join(verDir, 'apktool');
  const jadxDir = path.join(verDir, 'jadx', 'sources');
  const publicXml = path.join(apktoolDir, 'res', 'values', 'public.xml');
  const publicText = fs.existsSync(publicXml) ? fs.readFileSync(publicXml, 'utf8') : '';

  const smaliFiles = [];
  if (fs.existsSync(apktoolDir)) {
    for (const entry of fs.readdirSync(apktoolDir, { withFileTypes: true })) {
      if (entry.isDirectory() && entry.name.startsWith('smali')) {
        walkAbs(path.join(apktoolDir, entry.name), (n) => n.endsWith('.smali'), smaliFiles);
      }
    }
  }
  const codeFiles = smaliFiles.length ? smaliFiles : walkAbs(jadxDir, (n) => n.endsWith('.java'));
  const corpusKind = smaliFiles.length ? 'apktool-smali' : codeFiles.length ? 'jadx-java' : 'none';

  /** @type {Array<{ source: string, name: string, kind: string, value: string, count: number, status: 'missing' | 'unique' | 'multiple', files: string[] }>} */
  const results = anchors.map((a) => ({ ...a, count: 0, status: 'missing', files: [] }));

  // Check resources in public.xml first
  for (const r of results) {
    if (r.kind !== 'resource') continue;
    const [type, resName] = r.value.includes('/') ? r.value.split('/', 2) : ['', r.value];
    const re = type
      ? new RegExp(`<public\\s+[^>]*type="${escRe(type)}"[^>]*name="${escRe(resName)}"`, 'g')
      : new RegExp(`<public\\s+[^>]*name="${escRe(resName)}"`, 'g');
    const matches = publicText.match(re) ?? [];
    r.count = matches.length;
    if (r.count > 0) r.files.push('apktool/res/values/public.xml');
  }

  // Scan code files once across all string/literal/class anchors
  const codeChecks = results.filter((r) => r.kind === 'string' || r.kind === 'literal' || r.kind === 'definingClass');
  const compiled = codeChecks.map((r) => {
    if (r.kind === 'string') return { r, needle: `"${r.value}"`, isRe: false };
    if (r.kind === 'definingClass') return { r, needle: r.value, isRe: false };
    // Kotlin, smali and jadx may print the same signed integer with different bases or suffixes.
    const literal = r.value.replaceAll('_', '').replace(/[Ll]$/, '');
    if (!/^-?(?:0x[\da-f]+|\d+)$/i.test(literal)) return { r, needle: r.value, isRe: false };
    const magnitude = BigInt(literal.replace(/^-/, ''));
    const sign = literal.startsWith('-') ? '-' : '';
    const token = `${sign}(?:0x0*${magnitude.toString(16)}|${magnitude})[lst]?`;
    return { r, re: new RegExp(`(?<![\\w-])${token}\\b`, 'gi'), isRe: true };
  });

  for (const file of codeFiles) {
    const content = fs.readFileSync(file, 'utf8');
    const rel = path.relative(verDir, file).split(path.sep).join('/');
    for (const item of compiled) {
      let hits = 0;
      if (item.isRe && item.re) {
        hits = (content.match(item.re) ?? []).length;
      } else if (item.needle && content.includes(item.needle)) {
        let pos = 0;
        while ((pos = content.indexOf(item.needle, pos)) !== -1) {
          hits++;
          pos += item.needle.length;
        }
      }
      if (hits > 0) {
        item.r.count += hits;
        if (item.r.files.length < 3) item.r.files.push(rel);
      }
    }
  }

  for (const r of results) {
    r.status = r.count === 0 ? 'missing' : r.count === 1 ? 'unique' : 'multiple';
  }
  return { corpusKind, fileCount: codeFiles.length, results };
}

/**
 * Collect checkable Kotlin anchors for the repo (optionally filtered to a single app folder).
 * @param {string} root
 * @param {string | null} appFilter
 */
export function collectRepoAnchors(root, appFilter = null) {
  let ktFiles = walk(root, PATCH_SRC).filter((f) => f.endsWith('.kt'));
  if (appFilter) {
    ktFiles = ktFiles.filter((f) => f.includes(`/patches/${appFilter}/`));
  }
  return extractCodeRef(root, ktFiles);
}

function main() {
  const args = process.argv.slice(2);
  const asJson = args.includes('--json');
  const rootIdx = args.indexOf('--root');
  const root = rootIdx >= 0 ? path.resolve(args[rootIdx + 1]) : DEFAULT_ROOT;
  const appIdx = args.indexOf('--app');
  const appFilter = appIdx >= 0 ? args[appIdx + 1] : null;
  const cmpIdx = args.indexOf('--compare');
  const compareVer = cmpIdx >= 0 ? args[cmpIdx + 1] : null;

  const positional = [];
  for (let i = 0; i < args.length; i++) {
    if (args[i] === '--json') continue;
    if (args[i] === '--root' || args[i] === '--app' || args[i] === '--compare') {
      i++;
      continue;
    }
    positional.push(args[i]);
  }

  if (positional[0] === 'check') {
    const pkg = positional[1];
    const ver = positional[2];
    if (!pkg || !ver) {
      console.error('usage: node scripts/anchors.mjs check <package> <version> [--compare <old-ver>] [--app <app>] [--json]');
      process.exit(2);
    }
    const verDir = path.join(root, 'analysis', pkg, ver);
    if (!fs.existsSync(verDir)) {
      console.error(`decompile directory not found: analysis/${pkg}/${ver}`);
      process.exit(1);
    }

    const dossier = collectDocs(root).find((doc) => doc.kind === 'dossier' && plain(doc.meta.App) === pkg);
    const app = appFilter ?? (dossier ? path.posix.basename(path.posix.dirname(dossier.rel)) : null);
    const { fingerprints } = collectRepoAnchors(root, app);
    const checkable = [
      ...fingerprints.flatMap((fp) =>
        fp.anchors
          .filter((a) => a.kind === 'string' || a.kind === 'literal' || a.kind === 'resource' || a.kind === 'definingClass')
          .map((a) => ({ source: `${fp.file}:${fp.line}`, name: fp.name, kind: a.kind, value: a.value })),
      ),
      ...extractLocalNoteAnchors(verDir),
    ];

    const current = checkAnchorsInVersion(verDir, checkable);
    let previous = null;
    if (compareVer) {
      const prevDir = path.join(root, 'analysis', pkg, compareVer);
      if (!fs.existsSync(prevDir)) {
        console.error(`compare directory not found: analysis/${pkg}/${compareVer}`);
        process.exit(1);
      }
      previous = checkAnchorsInVersion(prevDir, checkable);
    }

    const combined = current.results.map((r, i) => {
      const prev = previous?.results[i];
      return {
        ...r,
        ...(prev ? { prevCount: prev.count, delta: r.count - prev.count } : {}),
      };
    });

    if (asJson) {
      console.log(JSON.stringify({ package: pkg, version: ver, compare: compareVer, corpus: current.corpusKind, results: combined }, null, 2));
    } else {
      console.log(`Anchors check: ${pkg} @ ${ver} (${current.corpusKind}, ${current.fileCount} files)`);
      if (!combined.length) {
        console.log('No checkable anchors found in Kotlin sources or local notes.');
      }
      for (const r of combined) {
        const icon = r.status === 'unique' ? 'OK  ' : r.status === 'missing' ? 'MISS' : 'MULT';
        const cmp = 'prevCount' in r ? ` (was ${r.prevCount})` : '';
        console.log(`${icon} [${r.count}]${cmp} ${r.name} :: ${r.kind}(${r.value})  [${r.source}]`);
      }
    }
    const missing = combined.filter((r) => r.status === 'missing').length;
    process.exit(missing > 0 ? 1 : 0);
  }

  // Default: export all fingerprints & hooks from Kotlin
  const data = collectRepoAnchors(root, appFilter);
  if (asJson) {
    console.log(JSON.stringify(data, null, 2));
    return;
  }
  console.log(`Fingerprints (${data.fingerprints.length}):`);
  for (const fp of data.fingerprints) {
    const anchors = fp.anchors.map((a) => `${a.kind}(${a.value})`).join(', ') || 'none';
    console.log(`  ${fp.name}  [${fp.file}:${fp.line}]  ${anchors}`);
  }
  console.log(`\nHooks (${data.hooks.length}):`);
  for (const h of data.hooks) {
    const ext = h.extensionCalls.join(', ') || 'none';
    console.log(`  ${h.fingerprint}  [${h.file}:${h.line}]  ext: ${ext}`);
  }
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) main();

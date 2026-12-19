#!/usr/bin/env node
// @ts-check
/**
 * Single-call startup brief (<30 lines) replacing 5+ startup reads.
 *
 * Usage:
 *   node scripts/brief.mjs [feature] [--json] [--root <dir>]
 *
 * Prints: pinned APK version, local decompile status, active TODO item(s), spec path/status,
 * matching Kotlin anchors/hooks, and matching local research notes (including DEAD_END warnings).
 */

import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { collectRepoAnchors } from './anchors.mjs';
import { extractCodeRef, resolveKotlinSources } from './anchors-lib.mjs';
import { compatibilityPins } from './check-repo-health.mjs';
import {
  childrenOf,
  collectDocs,
  firstWord,
  notePointers,
  parseTable,
  plain,
  sectionBody,
  specSourcePaths,
  stripHtmlComments,
} from './docs-lib.mjs';

const DEFAULT_ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');

/** Check what local decompile folders exist under `analysis/<pkg>/<ver>/`. */
function decompileStatus(root, pkg, version) {
  if (!pkg) return { exists: false, dir: null, jadx: false, apktool: false, notes: [] };
  const baseDir = version ? path.join(root, 'analysis', pkg, version) : null;
  let chosenVer = version;
  let verDir = baseDir && fs.existsSync(baseDir) ? baseDir : null;
  if (!version) {
    const pkgDir = path.join(root, 'analysis', pkg);
    if (fs.existsSync(pkgDir) && fs.statSync(pkgDir).isDirectory()) {
      const vers = fs.readdirSync(pkgDir).filter((v) => fs.statSync(path.join(pkgDir, v)).isDirectory()).sort();
      if (vers.length) {
        chosenVer = vers.at(-1) ?? null;
        verDir = chosenVer ? path.join(pkgDir, chosenVer) : null;
      }
    }
  }
  if (!verDir || !chosenVer) return { exists: false, dir: `analysis/${pkg}/${version ?? '<version>'}`, jadx: false, apktool: false, notes: [] };
  const notesDir = path.join(verDir, 'notes');
  const notes = fs.existsSync(notesDir)
    ? fs
        .readdirSync(notesDir)
        .filter((f) => f.endsWith('.md'))
        .sort()
        .map((f) => `analysis/${pkg}/${chosenVer}/notes/${f}`)
    : [];
  return {
    exists: true,
    dir: `analysis/${pkg}/${chosenVer}`,
    version: chosenVer,
    jadx: fs.existsSync(path.join(verDir, 'jadx')),
    apktool: fs.existsSync(path.join(verDir, 'apktool')),
    notes,
  };
}

/** Truncate `s` cleanly to `max` characters. @param {string} s @param {number} max */
function clip(s, max) {
  const clean = s.replace(/\s+/g, ' ').trim();
  return clean.length > max ? `${clean.slice(0, max - 3)}...` : clean;
}

/** Extract `DEAD_END:` warnings from local note files. */
function collectNoteDeadEnds(root, noteRels) {
  /** @type {Array<{ source: 'note', text: string }>} */
  const out = [];
  for (const rel of noteRels) {
    const abs = path.join(root, rel);
    if (!fs.existsSync(abs)) continue;
    for (const line of stripHtmlComments(fs.readFileSync(abs, 'utf8')).split('\n')) {
      const text = line.match(/^\s*(?:(?:[-*+]|\d+\.)\s+)?DEAD_END:\s*(.+)/)?.[1].trim();
      if (text && text !== '...' && text !== '…') out.push({ source: 'note', text });
    }
  }
  return out;
}

/** Extract dead-end items from `## Dead ends` across a spec and its `Parent:` child parts. */
function collectSpecDeadEnds(specMembers) {
  /** @type {Array<{ source: 'spec', text: string }>} */
  const out = [];
  for (const m of specMembers) {
    const raw = sectionBody(m.text, 'Dead ends');
    if (raw === null) continue;
    const cleaned = stripHtmlComments(raw);
    for (const line of cleaned.split('\n')) {
      const trimmed = line.trim();
      if (!trimmed) continue;
      const text = trimmed.replace(/^(?:[-*+]|\d+\.)\s+/, '').trim();
      if (text) out.push({ source: 'spec', text });
    }
  }
  return out;
}

/** Extract execution plan progress and next step (`doing` before `todo`, excluding `dropped` from `total`). */
function collectExecutionPlan(specMembers) {
  /** @type {Array<Record<string, string>>} */
  const rows = [];
  let hasSection = false;
  for (const m of specMembers) {
    const raw = sectionBody(m.text, 'Execution plan');
    if (raw === null) continue;
    hasSection = true;
    rows.push(...parseTable(stripHtmlComments(raw)));
  }
  if (!hasSection || !rows.length) return null;

  let done = 0;
  let dropped = 0;
  /** @type {{ id: string, task: string, verify: string, status: string } | null} */
  let firstDoing = null;
  /** @type {{ id: string, task: string, verify: string, status: string } | null} */
  let firstTodo = null;

  for (const r of rows) {
    const status = firstWord(r.Status).toLowerCase();
    if (status === 'done') done++;
    else if (status === 'dropped') dropped++;
    else if (status === 'doing' && !firstDoing) {
      firstDoing = { id: plain(r.ID), task: (r.Task ?? '').trim(), verify: plain(r.Verify), status };
    } else if (status === 'todo' && !firstTodo) {
      firstTodo = { id: plain(r.ID), task: (r.Task ?? '').trim(), verify: plain(r.Verify), status };
    }
  }

  return {
    done,
    total: rows.length - dropped,
    dropped,
    next: firstDoing ?? firstTodo ?? null,
  };
}

/** Parse open TODO items from docs/TODO.md. */
function openTodos(root) {
  const todoPath = path.join(root, 'docs/TODO.md');
  if (!fs.existsSync(todoPath)) return [];
  const items = [];
  for (const line of fs.readFileSync(todoPath, 'utf8').split('\n')) {
    const m = line.match(/^\s*- \[ \]\s+\*\*(T-\d{3,})\*\*\s+(.*)$/);
    if (m) items.push({ id: m[1], text: m[2].trim() });
  }
  return items;
}

/**
 * Build a structured startup brief for a feature query (or the whole repo when query is empty).
 * @param {string} root
 * @param {string | null} query
 */
export function buildBrief(root, query = null) {
  const docs = collectDocs(root);
  const dossiers = docs.filter((d) => d.kind === 'dossier');
  const specs = docs.filter((d) => d.kind === 'spec');
  const { byConstant, byPackage } = compatibilityPins(root);
  const todos = openTodos(root);
  const q = (query ?? '').trim().toLowerCase();

  if (!q) {
    const apps = dossiers.map((d) => {
      const pkg = plain(d.meta.App);
      const constant = plain(d.meta.Compatibility).match(/\b[A-Z][A-Z0-9_]+\b/)?.[0];
      const pins = (constant && byConstant.get(constant)) || (pkg && byPackage.get(pkg)) || [];
      const ver = pins[0] ?? plain(d.meta.Verified) ?? null;
      return {
        name: d.title,
        dossier: d.rel,
        pkg,
        pins,
        verified: plain(d.meta.Verified) || null,
        decompile: decompileStatus(root, pkg, ver),
      };
    });
    return {
      mode: 'repo',
      apps,
      specs: specs.map((s) => ({ rel: s.rel, status: firstWord(s.meta.Status), title: s.title })),
      todos: todos.slice(0, 6),
    };
  }

  // Prefer a matching slug to a mention in another feature's summary.
  const slugQuery = q.replace(/[\s_]+/g, '-');
  const spec =
    specs.find((s) => s.rel.toLowerCase().includes(slugQuery)) ||
    specs.find((s) => `${s.title} ${s.meta.Summary ?? ''}`.toLowerCase().includes(q)) ||
    null;

  // Match dossier by spec's App, or by query directly
  const dossier =
    (spec && dossiers.find((d) => plain(d.meta.App) === plain(spec.meta.App))) ||
    dossiers.find((d) => `${d.rel} ${d.title} ${d.meta.App ?? ''}`.toLowerCase().includes(q)) ||
    dossiers.find((d) => !/template/i.test(d.title)) ||
    dossiers[0] ||
    null;

  const pkg = plain(spec?.meta.App || dossier?.meta.App) || null;
  const constant = plain(spec?.meta.Compatibility || dossier?.meta.Compatibility).match(/\b[A-Z][A-Z0-9_]+\b/)?.[0] ?? null;
  const pins = (constant && byConstant.get(constant)) || (pkg && byPackage.get(pkg)) || [];
  const verified = plain(spec?.meta.Verified || dossier?.meta.Verified) || null;
  const targetVer = pins[0] ?? verified;
  const decompile = decompileStatus(root, pkg, targetVer);

  const tokens = q.split(/[\s_-]+/).filter((t) => t.length >= 2);
  // A split spec is named by its folder. Prefer explicit feature links over keyword hits.
  const specSlug = spec ? path.posix.basename(spec.rel.replace(/\/README\.md$/, ''), '.md') : null;
  const linkedTodos = todos.filter((t) => specSlug && t.text.toLowerCase().includes(specSlug));
  const matchingTodos = linkedTodos.length
    ? linkedTodos
    : todos.filter((t) => {
        const hay = `${t.id} ${t.text}`.toLowerCase();
        return tokens.length > 0 && tokens.every((tok) => hay.includes(tok));
      });

  const appSlug = dossier ? path.posix.basename(path.posix.dirname(dossier.rel)) : null;
  const specSources = spec ? specSourcePaths(spec) : [];
  // Use the same source set as docs:index. Briefs without code can still find a
  // related fingerprint by feature name, but the app name alone matches every file.
  const featureTokens = tokens.filter((token) => token !== appSlug);
  const anchors = specSources.length
    ? extractCodeRef(root, resolveKotlinSources(root, specSources))
    : collectRepoAnchors(root, appSlug);
  const matchingFingerprints = anchors.fingerprints.filter((fp) =>
    specSources.length || featureTokens.every((token) => `${fp.file} ${fp.name} ${fp.role}`.toLowerCase().includes(token)),
  );
  const matchingHooks = anchors.hooks.filter((hook) =>
    specSources.length || matchingFingerprints.some((fp) => fp.name === hook.fingerprint),
  );

  const specParts = spec ? childrenOf(docs, spec.rel) : [];
  const specMembers = spec ? [spec, ...specParts] : [];
  const topics = new Set(specMembers.flatMap((doc) => notePointers(doc.text).map((ptr) => ptr.topic)));
  const notesToShow = decompile.notes.filter((note) => {
    const topic = path.posix.basename(note, '.md');
    return !featureTokens.length || topics.has(topic) || featureTokens.some((token) => topic.includes(token));
  });
  const deadEnds = [...collectSpecDeadEnds(specMembers), ...collectNoteDeadEnds(root, notesToShow)].slice(0, 2);
  const plan = collectExecutionPlan(specMembers);

  return {
    mode: 'feature',
    query,
    app: dossier?.title ?? null,
    package: pkg,
    dossier: dossier?.rel ?? null,
    pins,
    verified,
    decompile,
    spec: spec
      ? {
          rel: spec.rel,
          status: firstWord(spec.meta.Status),
          parts: specParts.map((p) => p.rel),
          summary: spec.meta.Summary ?? '',
        }
      : null,
    todos: matchingTodos.slice(0, 3),
    fingerprints: matchingFingerprints.slice(0, 6),
    hooks: matchingHooks.slice(0, 6),
    notes: notesToShow.slice(0, 5),
    deadEnds,
    plan,
  };
}

/** Render a compact <30-line plain-text brief. @param {ReturnType<typeof buildBrief>} b */
export function formatBrief(b) {
  const lines = [];
  if (b.mode === 'repo') {
    lines.push('TWEAKBOX BRIEF (repo)');
    for (const a of b.apps) {
      const pinStr = a.pins.length ? `pin ${a.pins.join(',')}` : a.verified ? `verified ${a.verified}` : 'unpinned';
      const dec = a.decompile.exists
        ? `decompiled (${a.decompile.dir}: ${[a.decompile.jadx && 'jadx', a.decompile.apktool && 'apktool'].filter(Boolean).join('+') || 'empty'}, ${a.decompile.notes.length} note(s))`
        : 'not decompiled';
      lines.push(`  app: ${a.name} (${a.pkg}) · ${pinStr} · ${dec} · ${a.dossier}`);
    }
    lines.push(`Specs (${b.specs.length}):`);
    for (const s of b.specs.slice(0, 8)) {
      lines.push(`  [${s.status}] ${s.rel}`);
    }
    lines.push(`Top TODOs (${b.todos.length}):`);
    for (const t of b.todos.slice(0, 5)) {
      const short = t.text.length > 100 ? `${t.text.slice(0, 97)}...` : t.text;
      lines.push(`  ${t.id} ${short}`);
    }
    lines.push('Next: npm run brief -- <feature> | scripts/patch-apk.sh <apk>');
    return lines.join('\n');
  }

  lines.push(`BRIEF: ${b.query}`);
  const verStr = b.pins.length ? `pinned ${b.pins.join(', ')}` : b.verified ? `verified ${b.verified} (not pinned on main)` : 'unpinned';
  lines.push(`App:       ${b.app ?? 'unknown'} (${b.package ?? '—'}) · ${verStr} · ${b.dossier ?? '—'}`);
  const dec = b.decompile.exists
    ? `YES (${b.decompile.dir}: ${[b.decompile.jadx && 'jadx', b.decompile.apktool && 'apktool'].filter(Boolean).join('+') || 'dir only'})`
    : `NO (run scripts/decompile.sh <apk> -> ${b.decompile.dir ?? 'analysis/<pkg>/<ver>'})`;
  lines.push(`Decompile: ${dec}`);
  if (b.spec) {
    const count = b.spec.parts.length;
    const suffix = count ? ` (+${count} part${count === 1 ? '' : 's'})` : '';
    lines.push(`Spec:      ${b.spec.rel} [${b.spec.status}]${suffix}`);
  } else {
    lines.push('Spec:      none (create docs/specs/<app>-<feature>.md)');
  }
  if (b.todos.length) {
    for (const t of b.todos) {
      const short = t.text.length > 110 ? `${t.text.slice(0, 107)}...` : t.text;
      lines.push(`TODO:      ${t.id} ${short}`);
    }
  } else {
    lines.push('TODO:      none matched in docs/TODO.md');
  }
  if (b.fingerprints.length) {
    lines.push(`Anchors:   ${b.fingerprints.map((f) => `${f.name} (${f.file}:${f.line})`).join(', ')}`);
  } else {
    lines.push('Anchors:   none in Kotlin yet');
  }
  if (b.hooks.length) {
    lines.push(`Hooks:     ${b.hooks.map((h) => `${h.fingerprint} -> ${h.extensionCalls.join('|') || 'inline'}`).join(', ')}`);
  }
  lines.push(`Notes:     ${b.notes.length ? b.notes.join(', ') : `none (scaffold: npm run analysis:note -- ${b.package ?? '<pkg>'} ${b.pins[0] ?? b.verified ?? '<ver>'} <topic>)`}`);
  if (b.deadEnds.length) {
    const formatted = b.deadEnds.map((d) => `(${d.source}) ${clip(d.text, 80)}`).join('; ');
    lines.push(`Dead ends: ${formatted}`);
  }
  if (b.plan) {
    if (b.plan.next) {
      const task = clip(b.plan.next.task, 60);
      lines.push(`Plan:      ${b.plan.done} / ${b.plan.total} done — next ${b.plan.next.id} ${task} (verify: ${b.plan.next.verify})`);
    } else {
      lines.push(`Plan:      ${b.plan.done} / ${b.plan.total} done — all steps complete`);
    }
  }
  lines.push(
    `Loop:      npm run apk:slice -- ${b.package ?? '<pkg>'} ${b.pins[0] ?? b.verified ?? '<ver>'} <target> | scripts/patch-apk.sh <apk>`,
  );
  return lines.join('\n');
}

function main() {
  const args = process.argv.slice(2);
  const asJson = args.includes('--json');
  const rootIdx = args.indexOf('--root');
  const root = rootIdx >= 0 ? path.resolve(args[rootIdx + 1]) : DEFAULT_ROOT;
  const pos = [];
  for (let i = 0; i < args.length; i++) {
    if (args[i] === '--json') continue;
    if (args[i] === '--root') {
      i++;
      continue;
    }
    pos.push(args[i]);
  }
  const res = buildBrief(root, pos.join(' ') || null);
  console.log(asJson ? JSON.stringify(res, null, 2) : formatBrief(res));
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) main();

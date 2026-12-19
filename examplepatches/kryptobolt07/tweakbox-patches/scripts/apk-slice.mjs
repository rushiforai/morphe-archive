#!/usr/bin/env node
// @ts-check
/**
 * Surgical APK method slicer with inline anchor & local-note (`DEAD_END`) annotations.
 *
 * Slices a single method + its callers/callees from `analysis/<package>/<version>/` (jadx Java
 * or apktool Smali) and prepends matching Kotlin `anchors.mjs` definitions and `local-note.mjs`
 * deobfuscation notes & `DEAD_END:` warnings so agents never dump whole decompiled files.
 *
 * Usage:
 *   node scripts/apk-slice.mjs <package> <version> <Class#method | anchor | method> [--smali] [--max-callers 5] [--max-lines 120] [--json] [--root <dir>]
 */

import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { collectRepoAnchors } from './anchors.mjs';

const DEFAULT_ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');

const escRe = (/** @type {string} */ s) => s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');

/** Recursively list files matching `ext` under `dir`. */
function walkExt(dir, ext, out = []) {
  if (!fs.existsSync(dir)) return out;
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) walkExt(full, ext, out);
    else if (entry.name.endsWith(ext)) out.push(full);
  }
  return out;
}

/** Collect all smali files across `apktool/smali*`. */
function listSmaliFiles(verDir) {
  const apktoolDir = path.join(verDir, 'apktool');
  if (!fs.existsSync(apktoolDir)) return [];
  /** @type {string[]} */
  const files = [];
  for (const entry of fs.readdirSync(apktoolDir, { withFileTypes: true })) {
    if (entry.isDirectory() && entry.name.startsWith('smali')) {
      walkExt(path.join(apktoolDir, entry.name), '.smali', files);
    }
  }
  return files.sort();
}

/**
 * Slice a single Smali `.method ... .end method` block covering `targetLine` (0-based) or matching `methodName`.
 * @param {string[]} lines
 * @param {number} hitLine
 */
function sliceSmaliBlock(lines, hitLine) {
  let start = hitLine;
  while (start > 0 && !lines[start].startsWith('.method ')) start--;
  if (!lines[start].startsWith('.method ')) return null;
  let end = start;
  while (end < lines.length - 1 && !lines[end].startsWith('.end method')) end++;
  const header = lines[start].trim();
  const methodName = header.match(/\s([A-Za-z0-9_$<>]+)\(/)?.[1] ?? header;
  return { startLine: start + 1, endLine: end + 1, methodName, bodyLines: lines.slice(start, end + 1) };
}

/**
 * Slice a single Java method enclosing `hitLine` (0-based) using balanced `{ ... }` tracking.
 * @param {string[]} lines
 * @param {number} hitLine
 */
function sliceJavaBlock(lines, hitLine) {
  // Walk upward to find the nearest method header whose opening `{` encloses `hitLine`
  const methodHeaderRe = /^\s*(?:(?:public|private|protected|static|final|synchronized|abstract|native|default|override)\s+)*(?:<[^>]+>\s+)?[\w.$<>[\], ?]+\s+([A-Za-z0-9_$]+)\s*\([^;]*\)\s*(?:throws\s+[\w.,\s]+)?\{/;
  let start = -1;
  for (let i = hitLine; i >= 0; i--) {
    if (/^\s*(?:public|private|protected)?\s*(?:static\s+)?(?:final\s+)?(?:class|interface|enum)\s+/.test(lines[i])) {
      break;
    }
    if (methodHeaderRe.test(lines[i])) {
      start = i;
      break;
    }
  }
  if (start < 0) return null;

  let depth = 0;
  let seenOpen = false;
  let end = start;
  for (let i = start; i < lines.length; i++) {
    const clean = lines[i].replace(/"(?:\\.|[^"\\])*"/g, '""').replace(/\/\/.*$/, '');
    for (const ch of clean) {
      if (ch === '{') {
        depth++;
        seenOpen = true;
      } else if (ch === '}') {
        depth--;
      }
    }
    end = i;
    if (seenOpen && depth <= 0) break;
  }
  if (hitLine > end) return null;
  const methodName = lines[start].match(methodHeaderRe)?.[1] ?? 'unknown';
  return { startLine: start + 1, endLine: end + 1, methodName, bodyLines: lines.slice(start, end + 1) };
}

/** Extract callees from a sliced method body (Java or Smali). */
function extractCallees(bodyLines, mode) {
  /** @type {Set<string>} */
  const callees = new Set();
  const text = bodyLines.join('\n');
  if (mode === 'smali') {
    for (const m of text.matchAll(/invoke-\w+(?:\/range)?\s+\{[^}]*\},\s*(L[^;]+;->[A-Za-z0-9_$<>]+\([^)]*\)[^\s]*)/g)) {
      callees.add(m[1]);
    }
  } else {
    const skip = new Set(['if', 'for', 'while', 'switch', 'catch', 'return', 'new', 'super', 'this', 'synchronized']);
    for (const m of text.matchAll(/(?:([A-Za-z0-9_$]+)\.)?([A-Za-z0-9_$]+)\s*\(/g)) {
      const recv = m[1];
      const fn = m[2];
      if (!recv && skip.has(fn)) continue;
      callees.add(recv ? `${recv}.${fn}()` : `${fn}()`);
    }
  }
  return [...callees].slice(0, 20);
}

/** Find up to `maxCallers` call sites referencing `methodName` across the decompile corpus. */
function findCallers(files, verDir, excludeAbs, methodName, mode, maxCallers) {
  if (!methodName || methodName === '<init>' || methodName === '<clinit>' || methodName.length < 2) return [];
  /** @type {Array<{ file: string, line: number, caller: string, snippet: string }>} */
  const callers = [];
  const callRe =
    mode === 'smali'
      ? new RegExp(`->${escRe(methodName)}\\(`)
      : new RegExp(`(?:\\.|\\b)${escRe(methodName)}\\s*\\(`);

  for (const file of files) {
    if (file === excludeAbs) continue;
    const content = fs.readFileSync(file, 'utf8');
    if (!content.includes(methodName)) continue;
    const lines = content.split('\n');
    for (let i = 0; i < lines.length; i++) {
      if (!callRe.test(lines[i])) continue;
      const enclosing = mode === 'smali' ? sliceSmaliBlock(lines, i) : sliceJavaBlock(lines, i);
      callers.push({
        file: path.relative(verDir, file).split(path.sep).join('/'),
        line: i + 1,
        caller: enclosing?.methodName ?? path.basename(file),
        snippet: lines[i].trim().slice(0, 120),
      });
      if (callers.length >= maxCallers) return callers;
    }
  }
  return callers;
}

/** Gather matching annotations from Kotlin `anchors.mjs` and local `analysis/<pkg>/<ver>/notes/*.md`. */
function gatherAnnotations(root, verDir, relFile, methodName, bodyText) {
  /** @type {Array<{ kind: 'ANCHOR' | 'NOTE' | 'DEAD_END', source: string, text: string }>} */
  const annotations = [];
  const classBase = path.basename(relFile, path.extname(relFile));
  const needles = [classBase, methodName].filter((s) => s && s.length >= 2).map((s) => s.toLowerCase());

  // 1. Kotlin anchors matching this class, method, or a string literal inside the method body
  const { fingerprints } = collectRepoAnchors(root);
  for (const fp of fingerprints) {
    const matched =
      (fp.methodName && fp.methodName === methodName) ||
      (fp.definingClass && fp.definingClass.toLowerCase().includes(classBase.toLowerCase())) ||
      fp.anchors.some((a) => a.kind === 'string' && a.value.length >= 3 && bodyText.includes(a.value));
    if (matched) {
      const anchors = fp.anchors.map((a) => `${a.kind}(${a.value})`).join(', ');
      annotations.push({
        kind: 'ANCHOR',
        source: `${fp.file}:${fp.line}`,
        text: `${fp.name}${fp.role ? ` — ${fp.role}` : ''} [${anchors}]`,
      });
    }
  }

  // 2. Local research notes: matching roles/anchors AND DEAD_END warnings
  const notesDir = path.join(verDir, 'notes');
  if (fs.existsSync(notesDir)) {
    for (const file of fs.readdirSync(notesDir).filter((f) => f.endsWith('.md')).sort()) {
      const noteText = fs.readFileSync(path.join(notesDir, file), 'utf8');
      const lines = noteText.split('\n');
      let inDeadEnds = false;
      for (const line of lines) {
        if (/^##\s+Dead ends/i.test(line)) {
          inDeadEnds = true;
          continue;
        }
        if (/^##\s+/.test(line)) inDeadEnds = false;
        const lower = line.toLowerCase();
        const mentionsTarget =
          needles.some((n) => lower.includes(n)) ||
          [...line.matchAll(/`([^`]{4,})`/g)].some((m) => bodyText.includes(m[1]));
        if (!mentionsTarget) continue;

        if (/DEAD_END:/i.test(line) || (inDeadEnds && /^\s*-\s+/.test(line))) {
          annotations.push({
            kind: 'DEAD_END',
            source: `notes/${file}`,
            text: line.replace(/^\s*-\s+/, '').replace(/^DEAD_END:\s*/i, '').trim(),
          });
        } else if (line.startsWith('|') && !/^\|\s*-/.test(line) && !/^\|\s*Role\s*\|/i.test(line)) {
          annotations.push({
            kind: 'NOTE',
            source: `notes/${file}`,
            text: line.replace(/^\|\s*|\s*\|$/g, '').trim(),
          });
        } else if (/^\s*-\s+/.test(line)) {
          annotations.push({
            kind: 'NOTE',
            source: `notes/${file}`,
            text: line.replace(/^\s*-\s+/, '').trim(),
          });
        }
      }
    }
  }

  return annotations;
}

/**
 * Slice a single method + callers/callees + inline annotations from `analysis/<pkg>/<ver>/`.
 * @param {string} root
 * @param {string} pkg
 * @param {string} version
 * @param {string} target `Class#method`, method name, or anchor string
 * @param {{ smali?: boolean, maxCallers?: number, maxLines?: number }} [opts]
 */
export function sliceApkMethod(root, pkg, version, target, opts = {}) {
  const verDir = path.join(root, 'analysis', pkg, version);
  if (!fs.existsSync(verDir)) {
    throw new Error(`decompile directory not found: analysis/${pkg}/${version}`);
  }
  const jadxFiles = walkExt(path.join(verDir, 'jadx', 'sources'), '.java').sort();
  const smaliFiles = listSmaliFiles(verDir);
  const useSmali = Boolean(opts.smali || (!jadxFiles.length && smaliFiles.length));
  const files = useSmali ? smaliFiles : jadxFiles;
  const mode = useSmali ? 'smali' : 'java';
  if (!files.length) {
    throw new Error(`no ${mode} sources found under analysis/${pkg}/${version}`);
  }

  const maxCallers = opts.maxCallers ?? 5;
  const maxLines = opts.maxLines ?? 120;
  const [rawClass, rawMethod] = target.includes('#') ? target.split('#', 2) : [null, null];

  /** @type {Array<{ abs: string, rel: string, block: { startLine: number, endLine: number, methodName: string, bodyLines: string[] } }>} */
  const matches = [];

  for (const abs of files) {
    const rel = path.relative(verDir, abs).split(path.sep).join('/');
    if (rawClass && !rel.toLowerCase().includes(rawClass.toLowerCase())) continue;
    const content = fs.readFileSync(abs, 'utf8');
    const needle = rawMethod ?? target;
    if (!content.includes(needle)) continue;

    const lines = content.split('\n');
    for (let i = 0; i < lines.length; i++) {
      if (!lines[i].includes(needle)) continue;
      if (rawMethod) {
        const isDecl = useSmali
          ? lines[i].startsWith('.method ') && lines[i].includes(` ${rawMethod}(`)
          : new RegExp(`\\b${escRe(rawMethod)}\\s*\\(`).test(lines[i]) && lines[i].includes('{');
        if (!isDecl) continue;
      }
      const block = useSmali ? sliceSmaliBlock(lines, i) : sliceJavaBlock(lines, i);
      if (block) {
        if (!matches.some((m) => m.abs === abs && m.block.startLine === block.startLine)) {
          matches.push({ abs, rel, block });
        }
        break;
      }
    }
    if (matches.length >= 5) break;
  }

  if (!matches.length) {
    return { found: false, mode, target, matches: [] };
  }

  const chosen = matches[0];
  const truncated = chosen.block.bodyLines.length > maxLines;
  const bodyLines = truncated ? chosen.block.bodyLines.slice(0, maxLines) : chosen.block.bodyLines;
  const bodyText = chosen.block.bodyLines.join('\n');
  const annotations = gatherAnnotations(root, verDir, chosen.rel, chosen.block.methodName, bodyText);
  const callees = extractCallees(chosen.block.bodyLines, mode);
  const callers = findCallers(files, verDir, chosen.abs, chosen.block.methodName, mode, maxCallers);

  return {
    found: true,
    mode,
    target,
    file: chosen.rel,
    method: chosen.block.methodName,
    startLine: chosen.block.startLine,
    endLine: chosen.block.endLine,
    truncated,
    totalMatches: matches.length,
    otherMatches: matches.slice(1).map((m) => `${m.rel}:${m.block.startLine} (${m.block.methodName})`),
    annotations,
    callees,
    callers,
    code: bodyLines.join('\n'),
  };
}

/** Render plain-text surgical slice with inline annotations at the top. */
export function formatSlice(res) {
  if (!res.found) return `No ${res.mode} method found for "${res.target}".`;
  const lines = [];
  lines.push(`SLICE: ${res.file}:${res.startLine}-${res.endLine} (${res.method}) [${res.mode}]`);
  if (res.annotations.length) {
    lines.push('--- ANNOTATIONS ---');
    for (const a of res.annotations) {
      lines.push(`[${a.kind}] (${a.source}) ${a.text}`);
    }
  }
  if (res.callers.length) {
    lines.push(`--- CALLERS (${res.callers.length}) ---`);
    for (const c of res.callers) {
      lines.push(`  ${c.file}:${c.line} [${c.caller}] ${c.snippet}`);
    }
  }
  if (res.callees.length) {
    lines.push(`--- CALLEES (${res.callees.length}) ---`);
    lines.push(`  ${res.callees.join(', ')}`);
  }
  lines.push('--- METHOD ---');
  lines.push(res.code);
  if (res.truncated) lines.push('... (truncated; pass --max-lines N for more)');
  if (res.otherMatches.length) {
    lines.push(`--- OTHER MATCHES (${res.otherMatches.length}) ---`);
    for (const m of res.otherMatches) lines.push(`  ${m}`);
  }
  return lines.join('\n');
}

function main() {
  const args = process.argv.slice(2);
  const asJson = args.includes('--json');
  const smali = args.includes('--smali');
  const flag = (/** @type {string} */ k) => {
    const i = args.indexOf(k);
    return i >= 0 ? args[i + 1] : null;
  };
  const root = flag('--root') ? path.resolve(/** @type {string} */ (flag('--root'))) : DEFAULT_ROOT;
  const maxCallers = flag('--max-callers') ? Number(flag('--max-callers')) : 5;
  const maxLines = flag('--max-lines') ? Number(flag('--max-lines')) : 120;

  const pos = [];
  for (let i = 0; i < args.length; i++) {
    if (['--json', '--smali'].includes(args[i])) continue;
    if (['--root', '--max-callers', '--max-lines'].includes(args[i])) {
      i++;
      continue;
    }
    pos.push(args[i]);
  }
  const [pkg, version, ...targetParts] = pos;
  const target = targetParts.join(' ');
  if (!pkg || !version || !target) {
    console.error('usage: node scripts/apk-slice.mjs <package> <version> <Class#method|anchor> [--smali] [--json]');
    process.exit(2);
  }
  try {
    const res = sliceApkMethod(root, pkg, version, target, { smali, maxCallers, maxLines });
    console.log(asJson ? JSON.stringify(res, null, 2) : formatSlice(res));
    process.exit(res.found ? 0 : 1);
  } catch (err) {
    console.error(err instanceof Error ? err.message : String(err));
    process.exit(1);
  }
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) main();

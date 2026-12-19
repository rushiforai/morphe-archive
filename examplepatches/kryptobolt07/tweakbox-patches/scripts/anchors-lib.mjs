// @ts-check
/**
 * Zero-dependency extractor for Morphe Kotlin fingerprints, anchors, and extension hook calls.
 *
 * Parses `patches/src/main/kotlin/**\/*.kt` so specs can auto-generate their Fingerprints & Hooks
 * tables (`npm run docs:index`), `npm run check` can detect code/spec drift, and `npm run anchors`
 * can export machine-readable JSON or verify anchors against local decompiles under `analysis/`.
 */

import fs from 'node:fs';
import path from 'node:path';

/**
 * Find balanced-delimiter argument bodies following `pattern` matches (e.g. `Fingerprint(`).
 * Skips string literals and line/block comments so braces/parens inside strings or comments
 * never break parsing.
 * @param {string} text
 * @param {RegExp} startRe global regex whose match ends right after the opening `(`
 */
export function balancedCalls(text, startRe) {
  /** @type {Array<{ match: RegExpExecArray, index: number, body: string, args: string[], end: number }>} */
  const out = [];
  const re = new RegExp(startRe.source, startRe.flags.includes('g') ? startRe.flags : `${startRe.flags}g`);
  for (let m = re.exec(text); m; m = re.exec(text)) {
    let depth = 1;
    let i = m.index + m[0].length;
    let argStart = i;
    const args = [];
    let inTriple = false;
    let inStr = false;
    let inLineComment = false;
    let inBlockComment = false;
    for (; i < text.length && depth > 0; i++) {
      const c = text[i];
      const next = text[i + 1];
      if (inLineComment) {
        if (c === '\n') inLineComment = false;
        continue;
      }
      if (inBlockComment) {
        if (c === '*' && next === '/') {
          inBlockComment = false;
          i++;
        }
        continue;
      }
      if (inTriple) {
        if (c === '"' && next === '"' && text[i + 2] === '"') {
          inTriple = false;
          i += 2;
        }
        continue;
      }
      if (inStr) {
        if (c === '\\') {
          i++;
          continue;
        }
        if (c === '"') inStr = false;
        continue;
      }
      if (c === '/' && next === '/') {
        inLineComment = true;
        i++;
        continue;
      }
      if (c === '/' && next === '*') {
        inBlockComment = true;
        i++;
        continue;
      }
      if (c === '"' && next === '"' && text[i + 2] === '"') {
        inTriple = true;
        i += 2;
        continue;
      }
      if (c === '"') {
        inStr = true;
        continue;
      }
      if (c === '(' || c === '{' || c === '[') depth++;
      else if (c === ')' || c === '}' || c === ']') depth--;
      if ((c === ',' && depth === 1) || depth === 0) {
        const arg = stripComments(text.slice(argStart, i)).trim();
        if (arg) args.push(arg);
        argStart = i + 1;
      }
    }
    if (depth === 0) {
      out.push({ match: m, index: m.index, body: text.slice(m.index + m[0].length, i - 1), args, end: i });
    }
  }
  return out;
}

/** Strip line and block comments while preserving string literals. */
function stripComments(text) {
  let out = '';
  let inStr = false;
  let inTriple = false;
  for (let i = 0; i < text.length; i++) {
    const c = text[i];
    const next = text[i + 1];
    if (inTriple) {
      out += c;
      if (c === '"' && next === '"' && text[i + 2] === '"') {
        out += '""';
        i += 2;
        inTriple = false;
      }
      continue;
    }
    if (inStr) {
      out += c;
      if (c === '\\' && i + 1 < text.length) {
        out += next;
        i++;
      } else if (c === '"') inStr = false;
      continue;
    }
    if (c === '/' && next === '/') {
      while (i < text.length && text[i] !== '\n') i++;
      out += '\n';
      continue;
    }
    if (c === '/' && next === '*') {
      i += 2;
      while (i < text.length && !(text[i] === '*' && text[i + 1] === '/')) i++;
      i++;
      out += ' ';
      continue;
    }
    if (c === '"' && next === '"' && text[i + 2] === '"') {
      inTriple = true;
      out += '"""';
      i += 2;
      continue;
    }
    if (c === '"') inStr = true;
    out += c;
  }
  return out;
}

const lineOf = (/** @type {string} */ text, /** @type {number} */ index) => text.slice(0, index).split('\n').length;

/** Extract a concise first sentence from an immediately preceding KDoc or `//` comment block. */
function leadingDocRole(text, declIndex) {
  const before = text.slice(0, declIndex).replace(/[ \t]+$/, '');
  const kdoc = before.match(/\/\*\*([\s\S]*?)\*\/\s*$/);
  if (kdoc) {
    const lines = kdoc[1]
      .split('\n')
      .map((l) => l.replace(/^\s*\*?\s?/, '').trim())
      .filter((l) => l && !l.startsWith('@') && !/^https?:\/\//.test(l) && !/^See:?$/i.test(l));
    if (lines.length) {
      const joined = lines.join(' ').replace(/\s+/g, ' ').trim();
      return joined.length > 140 ? `${joined.slice(0, 137)}...` : joined;
    }
  }
  const slashBlock = before.match(/((?:^|\n)[ \t]*\/\/[^\n]*)+[ \t]*\n?$/);
  if (slashBlock) {
    const lines = slashBlock[0]
      .split('\n')
      .map((l) => l.replace(/^\s*\/\/\s?/, '').trim())
      .filter((l) => l && !/^(TODO|FIXME|@)/i.test(l));
    if (lines.length) {
      const joined = lines.join(' ').replace(/\s+/g, ' ').trim();
      return joined.length > 140 ? `${joined.slice(0, 137)}...` : joined;
    }
  }
  return '';
}

/** @param {string} raw */
function unescapeKotlinString(raw) {
  return raw.replace(/\\(["\\$ntr])/g, (_, c) => ({ '"': '"', '\\': '\\', n: '\n', t: '\t', r: '\r' }[c] ?? c));
}

/** @param {string} text */
function stringConstants(text) {
  const constants = new Map();
  for (const m of stripComments(text).matchAll(/\bconst\s+val\s+(\w+)\s*=\s*"((?:[^"\\]|\\.)*)"/g)) {
    constants.set(m[1], unescapeKotlinString(m[2]));
  }
  return constants;
}

/** @param {string | undefined} expr @param {Map<string, string>} constants */
function resolveString(expr, constants) {
  const quoted = expr?.match(/^"((?:[^"\\]|\\.)*)"$/);
  if (quoted) return unescapeKotlinString(quoted[1]);
  return expr ? constants.get(expr) ?? null : null;
}

/** Extract only the arguments of this call, excluding names inside nested filters.
 * @param {string[]} args
 */
function namedArguments(args) {
  const fields = new Map();
  for (const arg of args) {
    const field = arg.match(/^(\w+)\s*=\s*([\s\S]+)$/);
    if (field) fields.set(field[1], field[2]);
  }
  return fields;
}

/**
 * @typedef {{ kind: 'string' | 'literal' | 'resource' | 'definingClass' | 'methodCall' | 'fieldAccess' | 'opcode' | 'classFingerprint' | 'methodName', value: string, detail?: string }} Anchor
 * @typedef {{ name: string, file: string, line: number, role: string, definingClass: string | null, methodName: string | null, returnType: string | null, parameters: string[] | null, classFingerprint: string | null, hasCustom: boolean, anchors: Anchor[] }} FingerprintInfo
 * @typedef {{ file: string, line: number, fingerprint: string, patchName: string | null, extensionCalls: string[] }} HookInfo
 */

/**
 * Extract all `Fingerprint(...)` definitions from a single Kotlin file.
 * Supports `object FooFingerprint : Fingerprint(...)`, `val fooFingerprint = Fingerprint(...)`,
 * `val fooFingerprint = fingerprint(...)`, and inline `Fingerprint(...)` inside patches.
 * @param {string} rel
 * @param {string} text
 * @param {Map<string, string>} constants
 * @returns {FingerprintInfo[]}
 */
export function extractFingerprintsFromKotlin(rel, text, constants = stringConstants(text)) {
  /** @type {FingerprintInfo[]} */
  const fps = [];
  const calls = balancedCalls(text, /\b(?:Fingerprint|fingerprint)\s*\(/g);
  let anonCounter = 0;

  for (const { index, body, args } of calls) {
    // Check prefix right before `Fingerprint(` to infer declaration name and leading comment.
    const prefixStart = Math.max(0, index - 240);
    const prefix = text.slice(prefixStart, index);

    let name = '';
    let declStart = index;
    const objMatch = prefix.match(/(?:(?:internal|private|public)\s+)?(?:object|(?:open|abstract)\s+class)\s+(\w+)(?:\s*\([^()]*\))?\s*:\s*$/);
    const valMatch = prefix.match(/(?:(?:internal|private|public)\s+)?val\s+([A-Za-z0-9_]+)\s*(?::[^=]+)?=\s*$/);
    if (objMatch) {
      name = objMatch[1];
      declStart = prefixStart + (objMatch.index ?? 0);
    } else if (valMatch) {
      name = valMatch[1];
      declStart = prefixStart + (valMatch.index ?? 0);
    } else {
      anonCounter++;
      const base = path.posix.basename(rel, '.kt');
      name = `${base}#inline${anonCounter}`;
    }

    const clean = stripComments(body);
    const fields = namedArguments(args);
    const definingClass = resolveString(fields.get('definingClass'), constants);
    const methodName = resolveString(fields.get('name'), constants);
    const returnType = resolveString(fields.get('returnType'), constants);
    const classFingerprint = fields.get('classFingerprint') ?? null;
    const hasCustom = fields.has('custom');
    const listValues = (/** @type {string} */ key) => {
      const list = balancedCalls(fields.get(key) ?? '', /^listOf\s*\(/g)[0];
      return list?.args.map((arg) => resolveString(arg, constants)).filter((value) => value !== null) ?? null;
    };
    const parameters = listValues('parameters');

    /** @type {Anchor[]} */
    const anchors = [];
    if (definingClass) anchors.push({ kind: 'definingClass', value: definingClass });
    if (classFingerprint) anchors.push({ kind: 'classFingerprint', value: classFingerprint });
    if (methodName) anchors.push({ kind: 'methodName', value: methodName });
    for (const value of listValues('strings') ?? []) anchors.push({ kind: 'string', value });

    for (const c of balancedCalls(clean, /\bstring\s*\(/g)) {
      const str = c.body.match(/"((?:[^"\\]|\\.)*)"/)?.[1];
      if (str !== undefined) anchors.push({ kind: 'string', value: unescapeKotlinString(str) });
    }
    for (const c of balancedCalls(clean, /\bliteral\s*\(/g)) {
      const lit = c.body.match(/(?<![\w-])-?(?:0x[0-9a-f_]+|\d[\d_]*)L?\b/i)?.[0];
      if (lit) anchors.push({ kind: 'literal', value: lit });
    }
    for (const c of balancedCalls(clean, /\bresourceLiteral\s*\(/g)) {
      const parts = [...c.body.matchAll(/"((?:[^"\\]|\\.)*)"/g)].map((m) => m[1]);
      if (parts.length >= 2) anchors.push({ kind: 'resource', value: `${parts[0]}/${parts[1]}` });
      else if (parts.length === 1) anchors.push({ kind: 'resource', value: parts[0] });
    }
    for (const c of balancedCalls(clean, /\bmethodCall\s*\(/g)) {
      const method = namedArguments(c.args);
      const dc = resolveString(method.get('definingClass'), constants);
      const nm = resolveString(method.get('name'), constants);
      const smali = resolveString(method.get('smali'), constants);
      const val = smali || (dc && nm ? `${dc}->${nm}` : nm || dc);
      if (val) anchors.push({ kind: 'methodCall', value: val });
    }
    for (const c of balancedCalls(clean, /\bfieldAccess\s*\(/g)) {
      const field = namedArguments(c.args);
      const dc = resolveString(field.get('definingClass'), constants);
      const nm = resolveString(field.get('name'), constants);
      const ty = resolveString(field.get('type'), constants);
      const val = [dc, nm, ty].filter(Boolean).join(':');
      if (val) anchors.push({ kind: 'fieldAccess', value: val });
    }
    for (const c of balancedCalls(clean, /\bopcode\s*\(/g)) {
      const op = c.body.match(/Opcode\.([A-Z0-9_]+)/)?.[1];
      if (op) anchors.push({ kind: 'opcode', value: op });
    }

    fps.push({
      name,
      file: rel,
      line: lineOf(text, index),
      role: leadingDocRole(text, declStart),
      definingClass,
      methodName,
      returnType,
      parameters,
      classFingerprint,
      hasCustom,
      anchors,
    });
  }

  return fps;
}

/**
 * Extract patch hook usages and extension bridge calls from a Kotlin patch file.
 * Resolves `private const val EXTENSION_CLASS = "L...;"` and `$EXTENSION_CLASS->method(...)`
 * as well as direct `Lapp/tweakbox/extension/...;->method(...)` smali invocations.
 * @param {string} rel
 * @param {string} text
 * @returns {HookInfo[]}
 */
export function extractHooksFromKotlin(rel, text) {
  const consts = stringConstants(text);

  const patchName = text.match(/\bpatch\s*\([\s\S]*?\bname\s*=\s*"((?:[^"\\]|\\.)*)"/)?.[1] ?? null;

  /** @param {string} snippet */
  const findExtensionCalls = (snippet) => {
    const resolved = snippet.replace(/\$(?:\{(\w+)\}|(\w+))/g, (token, braced, plain) => consts.get(braced || plain) ?? token);
    const calls = new Set();
    for (const m of resolved.matchAll(/Lapp\/tweakbox\/extension\/([A-Za-z0-9_/$]+);->([A-Za-z0-9_$<>]+\([^)]*\)[^\s",;]*)/g)) {
      const cls = m[1].split('/').pop() ?? m[1];
      calls.add(`${cls}.${m[2]}`);
    }
    return [...calls];
  };

  /** @type {HookInfo[]} */
  const hooks = [];
  // A patch can retain a match to inspect its registers before injecting instructions.
  const aliases = new Map();
  for (const m of text.matchAll(/\bval\s+(\w+)\s*=\s*(\w+Fingerprint)\s*\.match\s*\(/g)) {
    aliases.set(m[1], m[2]);
  }
  // Both sides of an explicit version switch feed the same injection site.
  const variant = /\bval\s+(\w+)\s*=\s*if\s*\([^()\n]*\)\s*(\w+Fingerprint)\.match\(\)\s*else\s*(\w+Fingerprint)\.match\(\)/g;
  for (const m of text.matchAll(variant)) {
    aliases.set(m[1], m[2] + ' / ' + m[3]);
  }
  for (const m of text.matchAll(/\bval\s+(\w+)\s*=\s*(?:Fingerprint|fingerprint)\s*\(/g)) {
    aliases.set(m[1], m[1]);
  }
  const fpHookRe = /\b(\w+)\b\s*(?:\([^)]*\))?\s*\.(?:method|classDef|mutableClass|originalMethod)\s*\.\s*(addInstructions?|replaceInstructions?|removeInstructions?|addInstructionsWithLabels)\s*\(/g;
  for (const call of balancedCalls(text, fpHookRe)) {
    const receiver = call.match[1];
    const fpName = aliases.get(receiver) ?? (/^\w+Fingerprint$/.test(receiver) ? receiver : null);
    if (!fpName) continue;
    hooks.push({
      file: rel,
      line: lineOf(text, call.index),
      fingerprint: fpName,
      patchName,
      extensionCalls: findExtensionCalls(call.body),
    });
  }

  // Also capture inline Fingerprint(...).method.addInstruction(...) hooks
  const inlineHookRe = /\bFingerprint\s*\(/g;
  let inlineIdx = 0;
  for (const call of balancedCalls(text, inlineHookRe)) {
    const prefix = text.slice(Math.max(0, call.index - 80), call.index);
    if (/(?:object\s+\w+\s*:\s*|val\s+\w+\s*(?::[^=]+)?=\s*)$/.test(prefix)) continue;
    inlineIdx++;
    const after = text.slice(call.end, call.end + 400);
    const mod = after.match(/^\s*\.method\.(addInstructions?|replaceInstructions?|removeInstructions?|addInstructionsWithLabels)\s*\(/);
    if (mod) {
      const base = path.posix.basename(rel, '.kt');
      const bodyCall = balancedCalls(after, /\.(?:addInstructions?|replaceInstructions?|removeInstructions?|addInstructionsWithLabels)\s*\(/g)[0];
      hooks.push({
        file: rel,
        line: lineOf(text, call.index),
        fingerprint: `${base}#inline${inlineIdx}`,
        patchName,
        extensionCalls: findExtensionCalls(bodyCall?.body ?? ''),
      });
    }
  }

  return hooks;
}

/**
 * Resolve a list of repo-relative file or directory paths into all `.kt` files under them
 * (including sibling `Fingerprints.kt` in the same feature directory).
 * @param {string} root
 * @param {string[]} paths
 * @returns {string[]}
 */
export function resolveKotlinSources(root, paths) {
  /** @type {Set<string>} */
  const files = new Set();
  /** @param {string} rel */
  const addDir = (rel) => {
    const abs = path.join(root, rel);
    if (!fs.existsSync(abs)) return;
    for (const entry of fs.readdirSync(abs, { withFileTypes: true })) {
      const child = `${rel}/${entry.name}`;
      if (entry.isDirectory()) {
        if (entry.name !== 'build' && !entry.name.startsWith('.')) addDir(child);
      } else if (entry.name.endsWith('.kt')) {
        files.add(child);
      }
    }
  };

  for (const raw of paths) {
    const p = raw.replace(/\/$/, '');
    const abs = path.join(root, p);
    if (!fs.existsSync(abs)) continue;
    const st = fs.statSync(abs);
    if (st.isDirectory()) {
      addDir(p);
    } else if (p.endsWith('.kt')) {
      files.add(p);
      // Include sibling Fingerprints.kt in the same feature directory if present
      const dir = path.posix.dirname(p);
      const siblingFp = `${dir}/Fingerprints.kt`;
      if (fs.existsSync(path.join(root, siblingFp))) files.add(siblingFp);
    }
  }
  return [...files].sort();
}

/**
 * Collect all fingerprints and hooks from a list of repo-relative Kotlin files.
 * @param {string} root
 * @param {string[]} ktFiles
 * @returns {{ fingerprints: FingerprintInfo[], hooks: HookInfo[] }}
 */
export function extractCodeRef(root, ktFiles) {
  /** @type {FingerprintInfo[]} */
  const fingerprints = [];
  /** @type {HookInfo[]} */
  const hooks = [];
  const sources = new Map();
  const constantsByDir = new Map();
  for (const rel of ktFiles) {
    const abs = path.join(root, rel);
    if (!fs.existsSync(abs)) continue;
    const text = fs.readFileSync(abs, 'utf8');
    sources.set(rel, text);
    const dir = path.posix.dirname(rel);
    const constants = constantsByDir.get(dir) ?? new Map();
    for (const [key, value] of stringConstants(text)) constants.set(key, value);
    constantsByDir.set(dir, constants);
  }
  for (const [rel, text] of sources) {
    fingerprints.push(...extractFingerprintsFromKotlin(rel, text, constantsByDir.get(path.posix.dirname(rel))));
    hooks.push(...extractHooksFromKotlin(rel, text));
  }
  return { fingerprints, hooks };
}

/** Format a single anchor compactly for a Markdown table cell. @param {Anchor} a */
function formatAnchor(a) {
  switch (a.kind) {
    case 'string':
      return `string("${a.value}")`;
    case 'literal':
      return `literal(${a.value})`;
    case 'resource':
      return `resource(${a.value})`;
    case 'definingClass':
      return `class(${a.value})`;
    case 'classFingerprint':
      return `classFp(${a.value})`;
    case 'methodName':
      return `name(${a.value})`;
    case 'methodCall':
      // Knowledge docs use readable member names. Keep the raw descriptor in the JSON export.
      return `call(${a.value.replace(/^L([^;]+);->/, (_, type) => type.replaceAll('/', '.') + '.')})`;
    case 'fieldAccess':
      return `field(${a.value})`;
    case 'opcode':
      return `op(${a.value})`;
    default:
      return `${a.kind}(${a.value})`;
  }
}

const escCell = (/** @type {string} */ s) => s.replace(/\|/g, '\\|').replace(/\n/g, ' ').trim() || '—';

/**
 * Render the compact Markdown generated block for a spec's `<!-- code-ref:start -->` section.
 * Keeps prose minimal and derives anchors + extension bridge calls strictly from Kotlin sources.
 * @param {{ fingerprints: FingerprintInfo[], hooks: HookInfo[] }} ref
 */
export function renderCodeRefMarkdown(ref) {
  const lines = [];

  if (ref.fingerprints.length) {
    lines.push('### Fingerprints (from Kotlin)', '');
    lines.push('| Fingerprint | Source | Anchors |');
    lines.push('|---|---|---|');
    for (const fp of ref.fingerprints) {
      // Omit opcode-only noise when richer anchors exist, to keep tables compact and scannable
      const rich = fp.anchors.filter((a) => a.kind !== 'opcode');
      const shown = (rich.length ? rich : fp.anchors).map((a) => `\`${formatAnchor(a)}\``).join(', ');
      const sig = [fp.returnType ? `returns \`${fp.returnType}\`` : '', fp.hasCustom ? '`custom`' : '']
        .filter(Boolean)
        .join(', ');
      const anchorCell = [shown, sig].filter(Boolean).join('; ') || '—';
      lines.push(`| \`${escCell(fp.name)}\` | \`${fp.file}:${fp.line}\` | ${escCell(anchorCell)} |`);
    }
  } else {
    lines.push('_No fingerprints declared in Kotlin sources yet._');
  }

  if (ref.hooks.length) {
    lines.push('', '### Hooks & extension bridges (from Kotlin)', '');
    lines.push('| Fingerprint | Source | Extension calls |');
    lines.push('|---|---|---|');
    for (const h of ref.hooks) {
      const ext = h.extensionCalls.length ? h.extensionCalls.map((c) => `\`${c}\``).join(', ') : '—';
      lines.push(`| \`${escCell(h.fingerprint)}\` | \`${h.file}:${h.line}\` | ${escCell(ext)} |`);
    }
  }

  return lines.join('\n');
}

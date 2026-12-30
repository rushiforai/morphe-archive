#!/usr/bin/env node
// The settings menu's translations: finds every piece of menu text in the Java sources and keeps the
// language files in i18n/ in step with it.
//
//   node .github/scripts/i18n.mjs sync     add new strings to every language file (empty), drop gone ones
//   node .github/scripts/i18n.mjs check    list what each language is missing; exit 1 if a file is out of step
//   node .github/scripts/i18n.mjs pieces   list text glued together with +, which can't be translated as is
//   node .github/scripts/i18n.mjs keys     print every string found, with where it is
//
// A string is menu text when it is a literal in one of SOURCES that reads like words (see isText), outside
// log calls, preference keys and the like (see SKIP_CALLS), or any literal given to Tr.t, Tr.f or Tr.n.
// Literals joined with + are one string. A line ending in `// i18n: skip` is left out.

import { readFileSync, writeFileSync, readdirSync, statSync, existsSync } from 'node:fs';
import { join, relative, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';

const ROOT = join(dirname(fileURLToPath(import.meta.url)), '..', '..');
const I18N = join(ROOT, 'i18n');
const IG = 'extensions/instagram/src/main/java/app/southstar21/extension/instagram';
/** An app whose menu and bar are the shared ones, with a little text of its own. */
const app = name => `extensions/${name}/src/main/java/app/southstar21/extension/${name}`;
const YTM = 'extensions/youtubemusic/src/main/java/app/southstar21/extension/youtubemusic';

/** The menu and the pages, sheets and studios it opens. */
export const SOURCES = [
    'extensions/shared/src/main/java/app/southstar21/extension/shared/settings',
    `${IG}/menu`,
    `${IG}/settings`,
    `${IG}/community`,
    // Community and its reports: one for every app. Its themes are in Instagram's.
    'extensions/shared/src/main/java/app/southstar21/extension/shared/community',
    'extensions/instagram/src/main/java/app/southstar21/extension/shared/community',
    `${IG}/look`,
    `${IG}/liquidglass`,
    `${IG}/mascot`,
    `${IG}/compat`,
    `${IG}/preview`,
    `${IG}/ui`,
    `${IG}/ads`,
    `${IG}/navbuttons`,
    `${IG}/profilepicture`,
    `${IG}/reels`,
    `${IG}/tabs`,
    `${IG}/consciousgate`,
    `${IG}/signature`,
    `${IG}/Health.java`,
    `${IG}/Crashes.java`,
    `${IG}/PatchRegistry.java`,
    // YouTube Music's menu, and its patches' settings and notes.
    YTM,
    // The bar kit and the menu the other apps share, and what each adds to them.
    'extensions/shared/src/bar/java/app/southstar21/extension/shared/bar',
    'extensions/shared/src/menu/java/app/southstar21/extension/shared/menu',
    app('pinterest'),
    app('reddit'),
    app('x'),
    app('youtube'),
];

/** Files in SOURCES with no menu text: report bodies (sent in English), shaders, file formats. */
const SKIP_FILES = ['community/Diagnostics.java', 'community/Metadata.java', 'liquidglass/LiquidGlassDrawable.java',
    'liquidglass/LiquidGlassLens.java', 'look/LookEngine.java', 'look/RepostIcons.java', 'liquidglass/RenderLoop.java'];

/** Calls whose string arguments are never shown: logs, keys, reflection, comparisons. */
const SKIP_CALLS = new Set([
    'd', 'e', 'i', 'w', 'v', 'wtf', 'log', 'logD', 'logE', 'logW', 'debug', 'warn', 'error', 'trace',
    'getIdentifier', 'forName', 'loadClass', 'getMethod', 'getDeclaredMethod', 'getField', 'getDeclaredField',
    'findField', 'findMethod', 'findClass', 'getSystemService',
    'equals', 'equalsIgnoreCase', 'startsWith', 'endsWith', 'contains', 'indexOf', 'lastIndexOf', 'matches',
    'replace', 'replaceAll', 'split', 'compile', 'parseColor',
    'getString', 'putString', 'getInt', 'putInt', 'getBoolean', 'putBoolean', 'getLong', 'putLong',
    'getFloat', 'putFloat', 'remove', 'getStringSet', 'putStringSet', 'getSharedPreferences',
    'opt', 'optString', 'optInt', 'optLong', 'optBoolean', 'optDouble', 'optJSONObject', 'optJSONArray',
    'getJSONObject', 'getJSONArray', 'has', 'isNull', 'put', 'putOpt', 'accumulate',
    'setRequestProperty', 'addRequestProperty', 'setRequestMethod', 'call', 'get', 'post', 'patch',
    'setTag', 'findViewWithTag', 'getTag', 'setAction', 'putExtra', 'getStringExtra', 'parse',
    'createFromAsset', 'create', 'setFeatureSettings', 'setFontVariationSettings', 'Uri', 'File',
    'IllegalStateException', 'IllegalArgumentException', 'RuntimeException', 'Exception', 'Failure',
    'UnsupportedOperationException', 'IOException', 'AssertionError', 'NullPointerException',
    'Setting', 'BooleanSetting', 'IntSetting', 'ChoiceSetting', 'StringSetting', 'TimeSetting', 'ActionSetting',
    'nativeNamed', 'stopped', 'report', 'breadcrumb', 'note', 'mark', 'append', 'hook',
    'SuppressLint', 'SuppressWarnings', 'TargetApi', 'SimpleDateFormat', 'format', 'Thread', 'HandlerThread',
    'RenderNode', 'RuntimeShader', 'ofPattern', 'assertMain',
]);

/** Setting constructors: their first argument is the preference key, the rest is text. */
const KEYED = new Set(['BooleanSetting', 'IntSetting', 'ChoiceSetting', 'StringSetting', 'TimeSetting',
    'ActionSetting', 'PatchSettings']);

/** The maps of ready-made looks, by name. */
const LOOKS = new Set(['PRESETS', 'looks']);

function javaFiles(path) {
    const abs = join(ROOT, path);
    if (!existsSync(abs)) return [];
    if (statSync(abs).isFile()) return abs.endsWith('.java') ? [abs] : [];
    return readdirSync(abs).flatMap(name => javaFiles(join(path, name)));
}

/** Java source to tokens: strings (decoded), words, single characters; comments dropped. */
function tokens(src) {
    const out = [];
    let i = 0, line = 1;
    const n = src.length;
    while (i < n) {
        const c = src[i];
        if (c === '\n') { line++; i++; continue; }
        if (c === ' ' || c === '\t' || c === '\r') { i++; continue; }
        if (c === '/' && src[i + 1] === '/') {
            const end = src.indexOf('\n', i);
            const text = src.slice(i, end < 0 ? n : end);
            if (/i18n:\s*skip/.test(text)) out.push({ t: 'skip', line });
            i = end < 0 ? n : end;
            continue;
        }
        if (c === '/' && src[i + 1] === '*') {
            const end = src.indexOf('*/', i + 2);
            const body = src.slice(i, end < 0 ? n : end);
            line += (body.match(/\n/g) || []).length;
            i = end < 0 ? n : end + 2;
            continue;
        }
        if (c === '"' && src.startsWith('"""', i)) {
            // A text block: kept out, there are none in the menu.
            const end = src.indexOf('"""', i + 3);
            line += (src.slice(i, end).match(/\n/g) || []).length;
            i = end + 3;
            out.push({ t: 'block', line });
            continue;
        }
        if (c === '"' || c === '\'') {
            let j = i + 1, value = '';
            while (j < n && src[j] !== c) {
                if (src[j] === '\\') {
                    const e = src[j + 1];
                    if (e === 'u') { value += String.fromCharCode(parseInt(src.slice(j + 2, j + 6), 16)); j += 6; continue; }
                    if (/[0-7]/.test(e)) {
                        const m = /^[0-7]{1,3}/.exec(src.slice(j + 1, j + 4))[0];
                        value += String.fromCharCode(parseInt(m, 8)); j += 1 + m.length; continue;
                    }
                    value += { n: '\n', t: '\t', r: '\r', b: '\b', f: '\f', s: ' ', '0': '\0' }[e] ?? e;
                    j += 2;
                    continue;
                }
                value += src[j++];
            }
            out.push({ t: c === '"' ? 'str' : 'char', v: value, line });
            i = j + 1;
            continue;
        }
        if (/[A-Za-z_$]/.test(c)) {
            let j = i + 1;
            while (j < n && /[A-Za-z0-9_$]/.test(src[j])) j++;
            out.push({ t: 'word', v: src.slice(i, j), line });
            i = j;
            continue;
        }
        if (/[0-9]/.test(c)) {
            let j = i + 1;
            while (j < n && /[0-9a-zA-Z_.]/.test(src[j])) j++;
            out.push({ t: 'num', v: src.slice(i, j), line });
            i = j;
            continue;
        }
        out.push({ t: 'p', v: c, line });
        i++;
    }
    return out;
}

/** Reads like words a person sees, not a key, name, path or number. */
export function isText(s) {
    if (!/[A-Za-z]/.test(s)) return false;
    if (/^(https?:|mailto:|content:|file:|#|\/|\.)/.test(s)) return false;
    if (/^[a-z0-9_.$:\/-]+$/.test(s)) return false;            // keys, packages, paths
    if (/^[a-z]+[A-Z][A-Za-z0-9]*$/.test(s)) return false;     // camelCase names
    if (/^[A-Z][a-z]+[A-Z][A-Za-z0-9]*$/.test(s)) return false; // ClassNames, and names like HushGram
    if (/^[A-Z0-9_]+$/.test(s) && s.length > 1 && /_/.test(s)) return false; // CONSTANT_NAMES
    if (/^[A-Z]$/.test(s)) return false;                       // a letter: X, or a tag in a code
    if (/^L[\w/$]+;/.test(s)) return false;                    // type descriptors
    if (/^[A-Z0-9]{2,}$/.test(s) || /^X-/.test(s)) return false; // chunk names, headers
    if (/^[\w.$]+\.[A-Z]\w*$/.test(s)) return false;           // class names
    if (/^\s*$/.test(s.replace(/%[0-9$.]*[a-zA-Z]/g, ''))) return false;
    if (/&&|\|\||==|!=/.test(s)) return false;                 // filters, code
    if (/^M-?[\d.]+[ ,]-?[\d.]/.test(s)) return false;          // SVG paths
    if (/[{};]/.test(s) && /\n/.test(s)) return false;           // shader source
    if (/\s/.test(s.trim())) return true;
    return /^[A-Z][\p{L}'’.!?…-]*$/u.test(s);
}

/**
 * Every string in one file: { text, line, pieces } where pieces is true when the literal is glued to
 * something that isn't a literal (a number, a name), so the text shown is made at run time.
 */
export function extract(src) {
    const toks = tokens(src);
    const skipLines = new Set(toks.filter(t => t.t === 'skip').map(t => t.line));
    const found = [];
    const calls = []; // stack: { name, args } per open paren
    for (let k = 0; k < toks.length; k++) {
        const tk = toks[k];
        if (tk.t === 'p' && tk.v === '(') {
            const prev = toks[k - 1];
            const prev2 = toks[k - 2];
            let name = prev && prev.t === 'word' ? prev.v : null;
            if (name && prev2 && prev2.t === 'word' && prev2.v === 'new') name = name; // constructor
            if (name && ['if', 'while', 'for', 'switch', 'catch', 'synchronized', 'return'].includes(name)) name = null;
            // Tr.t("..."), Tr.f and Tr.n: always menu text, even a short word like "min".
            const tr = name && ['t', 'f', 'n'].includes(name) && prev2 && prev2.v === '.'
                && toks[k - 3] && toks[k - 3].v === 'Tr';
            // The ready-made looks: PRESETS.put("Clear", ...). Their names show under their tiles.
            const look = name === 'put' && prev2 && prev2.v === '.' && toks[k - 3] && LOOKS.has(toks[k - 3].v);
            calls.push({ name, arg: 0, tr, look });
            continue;
        }
        if (tk.t === 'p' && tk.v === ')') { calls.pop(); continue; }
        if (tk.t === 'p' && tk.v === ',' && calls.length) { calls[calls.length - 1].arg++; continue; }
        if (tk.t !== 'str') continue;
        // Join "a" + "b" + "c" across lines.
        let text = tk.v, j = k;
        while (toks[j + 1] && toks[j + 1].v === '+' && toks[j + 2] && toks[j + 2].t === 'str') {
            text += toks[j + 2].v;
            j += 2;
        }
        const before = toks[k - 1], after = toks[j + 1];
        const glued = (before && before.v === '+') || (after && after.v === '+');
        const line = tk.line;
        k = j;
        const top = calls[calls.length - 1];
        if (top && top.name && SKIP_CALLS.has(top.name) && !KEYED.has(top.name) && !(top.look && top.arg === 0)) continue;
        if (top && top.name && KEYED.has(top.name) && top.arg === 0) continue;
        if (before && before.t === 'word' && before.v === 'case') continue;
        if (before && before.v === '@') continue;
        if (skipLines.has(line)) continue;
        const forced = top && top.tr && (top.name === 'n' ? top.arg >= 1 : top.arg === 0);
        // "!Reels tab": a place a setting leaves alone (Setting.places); the chip shows it without the "!".
        if (/^![A-Z]/.test(text)) text = text.slice(1);
        if (!forced && !isText(text)) continue;
        if (!text.trim()) continue;
        found.push({ text, line, pieces: glued });
    }
    return found;
}

/** Every menu string in source order, first place it appears; and the glued pieces. */
export function scan() {
    const seen = new Map();
    const pieces = [];
    for (const dir of SOURCES) {
        for (const file of javaFiles(dir).sort()) {
            const rel = relative(ROOT, file);
            if (SKIP_FILES.some(f => rel.endsWith(f))) continue;
            for (const s of extract(readFileSync(file, 'utf8'))) {
                if (s.pieces) { pieces.push({ ...s, file: rel }); continue; }
                if (!seen.has(s.text)) seen.set(s.text, `${rel}:${s.line}`);
            }
        }
    }
    return { strings: seen, pieces };
}

function languages() {
    const meta = JSON.parse(readFileSync(join(I18N, 'languages.json'), 'utf8'));
    return Object.keys(meta);
}

function read(code) {
    const file = join(I18N, `${code}.json`);
    return existsSync(file) ? JSON.parse(readFileSync(file, 'utf8')) : {};
}

function write(code, table) {
    writeFileSync(join(I18N, `${code}.json`), JSON.stringify(table, null, 2) + '\n');
}

function sync() {
    const { strings } = scan();
    for (const code of languages()) {
        const old = read(code);
        const table = {};
        for (const key of strings.keys()) table[key] = old[key] ?? '';
        const dropped = Object.keys(old).filter(k => !strings.has(k));
        write(code, table);
        const done = Object.values(table).filter(Boolean).length;
        console.log(`${code}: ${done}/${strings.size} translated` + (dropped.length ? `, ${dropped.length} gone` : ''));
    }
}

/** The build's placeholder check (buildSrc Translations.kt): a translation that fails it shows the English. */
const PLACEHOLDER = /%(\d+\$)?[-#+0,(]*\d*(\.\d+)?[sdfxc%]/g;
export function placeholders(s) {
    return (s.match(PLACEHOLDER) || []).filter(p => p !== '%%').map(p => p.replace(/^%\d+\$/, '%')).sort().join(' ');
}

/** Names that stay exactly as they are in every language. */
export const NAMES = ['Liquid Glass', 'HushGram', 'Piko', 'Instagram', 'YouTube Music', 'YouTube', 'Pinterest', 'Reddit', 'X',
    'Morphe', 'GitHub', 'Google', 'Android', 'iOS', 'Material', 'southstar21', 'Navigation Bar'];

/** Whether {@code text} has {@code name}. X only as a word of its own: EXTRA isn't the app. */
const named = (text, name) => name.length > 1 ? text.includes(name) : new RegExp(`(?<![\\p{L}\\p{N}])${name}(?![\\p{L}\\p{N}])`, 'u').test(text);

/** What's wrong with {@code value} as a translation of {@code english}, or null. */
export function problem(english, value) {
    if (!value) return null;
    // "Navigation bar" (our patch's name) is written Navigation Bar in every language.
    const names = NAMES.filter(n => named(english, n === 'Navigation Bar' ? 'Navigation bar' : n)
        && !(n === 'Navigation Bar' && english.includes('> Navigation bar')));
    const lost = names.find(n => !named(value, n));
    if (lost) return `"${lost}" must stay as it is`;
    if (placeholders(english) !== placeholders(value)) return `placeholders differ (${placeholders(english) || 'none'})`;
    if (/^\s/.test(english) !== /^\s/.test(value) || /\s$/.test(english) !== /\s$/.test(value)) {
        return 'a space at the start or end differs from the English';
    }
    return null;
}

function check() {
    const { strings } = scan();
    let stale = false;
    for (const code of languages()) {
        const table = read(code);
        const keys = Object.keys(table);
        const added = [...strings.keys()].filter(k => !(k in table));
        const gone = keys.filter(k => !strings.has(k));
        const empty = keys.filter(k => strings.has(k) && !table[k]);
        const broken = keys.filter(k => strings.has(k) && problem(k, table[k]));
        if (added.length || gone.length || broken.length) stale = true;
        console.log(`${code}: ${strings.size - added.length - empty.length}/${strings.size} translated`
            + (added.length ? `, ${added.length} new not in the file` : '')
            + (gone.length ? `, ${gone.length} no longer used` : ''));
        for (const k of added) console.log(`  new: ${JSON.stringify(k)} (${strings.get(k)})`);
        for (const k of gone) console.log(`  gone: ${JSON.stringify(k)}`);
        for (const k of broken) console.log(`  problem, ${problem(k, table[k])}: ${JSON.stringify(k)}`);
    }
    if (stale) {
        console.log('\nRun `node .github/scripts/i18n.mjs sync` to bring the language files up to date, and fix any problem listed.');
        process.exit(1);
    }
}

const cmd = process.argv[1] === fileURLToPath(import.meta.url) ? process.argv[2] : null;
if (cmd === 'sync') sync();
else if (cmd === 'check') check();
else if (cmd === 'pieces') {
    for (const p of scan().pieces) console.log(`${p.file}:${p.line}  ${JSON.stringify(p.text)}`);
} else if (cmd === 'keys') {
    for (const [k, where] of scan().strings) console.log(`${where}\t${JSON.stringify(k)}`);
} else if (cmd) {
    console.error(`Unknown command ${cmd}: sync, check, pieces or keys.`);
    process.exit(2);
}

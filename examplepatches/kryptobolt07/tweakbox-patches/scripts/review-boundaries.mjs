// @ts-check
/** Review prompts are intentionally separate from repo-health failures. */
import fs from 'node:fs';
import path from 'node:path';
import { CODE_REF_START, CODE_REF_END, PARTS_START, PARTS_END } from './docs-lib.mjs';

/** Count authored UTF-8 bytes. The sync checks still inspect the entire document.
 * @param {string} text
 */
export function authoredBytes(text) {
  for (const [start, end] of [[PARTS_START, PARTS_END], [CODE_REF_START, CODE_REF_END]]) {
    const a = text.indexOf(start);
    const b = text.indexOf(end, a + start.length);
    if (a >= 0 && b >= 0) text = text.slice(0, a) + text.slice(b + end.length);
  }
  return Buffer.byteLength(text);
}

// Keep the evidence specific to the language. Using an injected service or
// importing a type alone does not indicate ownership of the work.
const jvm = {
  UI: /\b(?:setContentView|findViewById|setOnClickListener|onDraw|onCreateView|setVisibility)\s*\(|(?:\bextends\s+|:\s*|\bnew\s+)(?:android\.\w+\.)?(?:\w*View|ViewGroup|\w*Layout|Activity|Dialog|PopupMenu|\w*Button|EditText|BaseAdapter)\b/,
  storage: /\b(?:rawQuery|openOrCreateDatabase|getWritableDatabase|getReadableDatabase|getSharedPreferences|writeText|writeBytes|FileInputStream|FileOutputStream)\s*\(|\bSQLiteDatabase\s*\./,
  network: /\b(?:openConnection|newCall|OkHttpClient|Socket)\s*\(/,
  'worker lifecycle': /\bExecutors\s*\.\s*new\w+\s*\(|\b(?:Thread|HandlerThread|ThreadPoolExecutor|CoroutineScope)\s*\(/,
  'patch wiring': /\b(?:bytecodePatch|resourcePatch|addInstructions?|extendWith|Fingerprint)\s*\(/,
  'build configuration': /\b(?:tasks\s*\.\s*(?:register|create)|plugins\s*\{|dependencies\s*\{)/,
};

const javascript = {
  'file writes': /\b(?:writeFileSync|writeFile|createWriteStream|appendFileSync)\s*\(/,
  network: /\b(?:fetch|(?:http|https)\.(?:get|request|createServer))\s*\(/,
  'child processes': /\b(?:spawnSync|execFileSync|spawn|execFile|fork)\s*\(/,
  'browser UI': /\bdocument\.(?:querySelector|createElement|getElementById)\s*\(/,
};

const shell = {
  downloads: /(?:^|[;&|]\s*|\$\()\s*(?:curl|wget)\s/m,
  signing: /(?:^|[;&|]\s*)\s*(?:apksigner|jarsigner|keytool)\s/m,
  'device operations': /(?:^|[;&|]\s*)\s*adb\s/m,
};

// Mask quoted examples and comments while preserving source locations.
const quoted = /\/\/[^\n]*|\/\*[\s\S]*?\*\/|"""(?:\\[\s\S]|(?!""")[^\\])*"""|"(?:\\.|[^"\\\n])*"|'(?:\\.|[^'\\\n])*'|\x60(?:\\[\s\S]|[^\x60\\])*\x60/g;
const shellQuoted = /#[^\n]*|"(?:\\[\s\S]|[^"\\])*"|'[^']*'/g;

/** @param {string} file @param {string} text @returns {string[]} */
export function reviewSource(file, text) {
  const rules = file.endsWith('.sh') ? shell : /\.(java|kts?)$/.test(file) ? jvm : javascript;
  const code = text.replace(rules === shell ? shellQuoted : quoted, part => part.replace(/[^\n]/g, ' '));
  const roles = Object.entries(rules)
    .map(([name, pattern]) => ({ name, index: code.search(pattern) }))
    .filter(role => role.index >= 0);
  const hints = [];
  /** @param {number} offset */
  const site = offset => file + ':' + code.slice(0, offset).split('\n').length;
  // Preparing fixtures and launching the command under test is one integration-test job.
  const fixtureRun = /(?:^|\/)tests?\/|\.(?:test|spec)\.[cm]?js$/.test(file)
    && roles.length === 2 && roles[0].name === 'file writes' && roles[1].name === 'child processes';
  if (roles.length > 1 && !fixtureRun) {
    hints.push('code-focus: ' + site(roles[1].index) + ' combines ' + roles.map(r => r.name).join(' + ')
      + '. Check whether these responsibilities change independently.');
  }
  if (rules !== jvm) return hints;
  const surfaces = [...code.matchAll(/\bclass\s+(\w+)(?:\s*\([^{}]*?\))?\s*(?:extends\s+|:\s*)(?:android\.\w+\.)?(?:\w*View|\w*Layout|\w*Button|Dialog|Activity|Fragment)\b/g)];
  if (surfaces.length > 1) {
    const names = surfaces.slice(0, 3).map(m => m[1]).join(', ');
    const more = surfaces.length > 3 ? ' and ' + (surfaces.length - 3) + ' more' : '';
    hints.push('code-focus: ' + site(surfaces[1].index ?? 0) + ' defines ' + names + more
      + '. Separate independently changing screens or controls. Keep private parts of one widget together.');
  }
  return hints;
}

const excluded = new Set(['analysis', 'artifacts', 'node_modules', 'tools', 'vendor', 'third_party', 'build', 'dist', 'out', 'generated', 'coverage', 'fixtures', 'worktrees']);

/** Review first-party source files, including uncommitted work and tests.
 * Do not follow symlinks into other checkouts, build caches or the skills alias.
 * @param {string} root @param {string} [dir] @returns {string[]}
 */
export function reviewSources(root, dir = '') {
  const hints = [];
  for (const entry of fs.readdirSync(path.join(root, dir), { withFileTypes: true })) {
    const file = path.posix.join(dir, entry.name);
    if (entry.isDirectory()) {
      if (excluded.has(entry.name) || (entry.name.startsWith('.') && !['.github', '.agents'].includes(file))) continue;
      hints.push(...reviewSources(root, file));
    } else if (entry.isFile() && /\.(java|kts?|[cm]?js|sh)$/.test(file) && !file.endsWith('.min.js')) {
      hints.push(...reviewSource(file, fs.readFileSync(path.join(root, file), 'utf8')));
    }
  }
  return hints;
}

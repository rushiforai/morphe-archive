#!/usr/bin/env node
// @ts-check
/**
 * Scaffold a schema-compliant local research note under `analysis/<package>/<version>/notes/<topic>.md`.
 * Everything under `analysis/<package>/` is git-ignored; this keeps local reverse-engineering notes
 * consistent across sessions so `npm run anchors:check` and `npm run docs:find -- --local` can read them.
 *
 * Usage:
 *   node scripts/local-note.mjs <package> <version> <topic> [--force] [--root <dir>]
 */

import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const DEFAULT_ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');

/**
 * Create a local research note file. Returns the repo-relative path written.
 * @param {string} root
 * @param {string} pkg
 * @param {string} version
 * @param {string} topic
 * @param {{ force?: boolean }} [opts]
 */
export function createLocalNote(root, pkg, version, topic, opts = {}) {
  if (!/^[a-zA-Z0-9._-]+$/.test(pkg)) throw new Error(`invalid package name: ${pkg}`);
  if (!/^[a-zA-Z0-9._-]+$/.test(version)) throw new Error(`invalid version: ${version}`);
  if (!/^[a-z0-9-]+$/.test(topic)) throw new Error(`invalid topic slug (use lowercase kebab-case): ${topic}`);

  const rel = `analysis/${pkg}/${version}/notes/${topic}.md`;
  const abs = path.join(root, rel);
  if (fs.existsSync(abs) && !opts.force) {
    throw new Error(`${rel} already exists (pass --force to overwrite)`);
  }

  const today = new Date().toISOString().slice(0, 10);
  const title = topic
    .split('-')
    .map((w) => (w ? w[0].toUpperCase() + w.slice(1) : w))
    .join(' ');

  const content = `# ${title}

- **Topic:** \`${topic}\`
- **App:** \`${pkg}\`
- **Version:** \`${version}\`
- **Updated:** \`${today}\`
- **Status:** \`in-progress\`
- **Ref:** \`[note:${topic}]\`

Local-only research note (git-ignored). Raw smali, obfuscated names, and jadx paths stay here.
Distil durable, sanitized conclusions into the app dossier or spec and point back with \`[note:${topic}]\` and \`@v${version}\`.

## Anchors

Parsed by \`npm run anchors:check -- ${pkg} ${version}\` (\`Kind\` = \`string\`, \`resource\`, or \`literal\`).

| Role | Anchor | Kind | Count | Notes |
|---|---|---|---|---|

## Findings & evidence

- ...

## Dead ends

Prefix confirmed dead ends with \`DEAD_END:\` on a bullet for inline warnings in brief and apk:slice.
`;

  fs.mkdirSync(path.dirname(abs), { recursive: true });
  fs.writeFileSync(abs, content);
  return rel;
}

function main() {
  const args = process.argv.slice(2);
  const force = args.includes('--force');
  const rootIdx = args.indexOf('--root');
  const root = rootIdx >= 0 ? path.resolve(args[rootIdx + 1]) : DEFAULT_ROOT;
  const pos = [];
  for (let i = 0; i < args.length; i++) {
    if (args[i] === '--force') continue;
    if (args[i] === '--root') {
      i++;
      continue;
    }
    pos.push(args[i]);
  }
  const [pkg, version, topic] = pos;
  if (!pkg || !version || !topic) {
    console.error('usage: node scripts/local-note.mjs <package> <version> <topic> [--force]');
    process.exit(2);
  }
  try {
    const rel = createLocalNote(root, pkg, version, topic, { force });
    console.log(`created ${rel}`);
  } catch (err) {
    console.error(err instanceof Error ? err.message : String(err));
    process.exit(1);
  }
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) main();

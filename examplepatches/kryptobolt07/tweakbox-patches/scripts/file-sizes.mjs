#!/usr/bin/env node
// @ts-check
import { execFileSync } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';
import { pathToFileURL } from 'node:url';

// Deliberately soft. A single cohesive control can be longer than this.
const linesTarget = 500;
const bytesTarget = 32 * 1024;
const generated = /(?:^|\/)(?:generated|vendor|third_party|fixtures|build|dist|analysis|artifacts|node_modules)\/|\.min\.js$|^gradlew(?:\.bat)?$/;

/** @param {string} root @param {string[]} args */
function git(root, args) {
  return execFileSync('git', args, { cwd: root, encoding: 'utf8', stdio: ['ignore', 'pipe', 'ignore'] })
    .split('\0').filter(Boolean);
}

/** @param {string} root @param {string} file */
function measure(root, file) {
  const name = path.join(root, file);
  if (!fs.lstatSync(name, { throwIfNoEntry: false })?.isFile()) return;
  const data = fs.readFileSync(name);
  if (data.includes(0)) return;
  let lines = data.length && data[data.length - 1] !== 10 ? 1 : 0;
  for (const byte of data) if (byte === 10) lines++;
  return { file, lines, bytes: data.length };
}

/** @param {string} root */
export function audit(root) {
  return git(root, ['ls-files', '-co', '--exclude-standard', '-z'])
    .flatMap(file => measure(root, file) ?? [])
    .sort((a, b) => b.lines - a.lines || b.bytes - a.bytes);
}

/** Compare staged + unstaged work together. No checkout or unborn HEAD is OK.
 * @param {string} root
 */
export function growthReviews(root) {
  try {
    const changes = new Map();
    for (const row of git(root, ['diff', '--no-renames', '--numstat', '-z', 'HEAD', '--'])) {
      const match = /^(\d+)\t(\d+)\t([\s\S]+)$/.exec(row);
      if (match) changes.set(match[3], Number(match[1]) - Number(match[2]));
    }
    for (const file of git(root, ['ls-files', '-o', '--exclude-standard', '-z'])) changes.set(file, null);
    const hints = [];
    for (const [file, delta] of changes) {
      if (generated.test(file) || !/\.(java|kts?|[cm]?js|tsx?|sh|py|xml|ya?ml)$/.test(file)) continue;
      const size = measure(root, file);
      if (!size || (size.lines < linesTarget && size.bytes < bytesTarget)) continue;
      const added = delta ?? size.lines;
      let change = delta === null ? 'new' : `+${added} lines`;
      if (added <= 0) {
        if (size.bytes < bytesTarget) continue;
        const growth = size.bytes - Number(git(root, ['cat-file', '-s', 'HEAD:' + file])[0]);
        if (growth <= 0) continue;
        change = `+${growth} bytes`;
      }
      const unit = size.lines === 1 ? 'line' : 'lines';
      hints.push(`file-growth: ${file} (${size.lines} ${unit}, ${size.bytes} bytes, ${change}). `
        + 'Consider splitting independently changing work if useful.');
    }
    return hints;
  } catch {
    return []; // Advisory only, including when Git is unavailable.
  }
}

if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) {
  const args = process.argv.slice(2);
  const root = args.includes('--root') ? args[args.indexOf('--root') + 1] : process.cwd();
  if (args.includes('--growth')) {
    for (const hint of growthReviews(root)) console.log('review  ' + hint);
  } else {
    printAudit(audit(root), args.includes('--json'));
  }
}

/** @param {ReturnType<typeof audit>} sizes @param {boolean} json */
function printAudit(sizes, json) {
  if (json) console.log(JSON.stringify(sizes));
  else {
    console.log(`${sizes.length} text files. Lines, bytes, path (largest 25, --json for all)`);
    for (const row of sizes.slice(0, 25)) console.log(row.lines, row.bytes, row.file);
  }
}

#!/usr/bin/env node
// @ts-check
/**
 * Regenerate:
 *  1. Top-level index tables in docs/{decisions,journal,specs,apps}/README.md
 *  2. Hub child-parts tables (`<!-- parts:start -->`) in split dossiers and specs
 *  3. Kotlin-derived Fingerprints & Hooks blocks (`<!-- code-ref:start -->`) in specs
 *
 * `npm run check` fails whenever any generated block is stale.
 *
 * CLI: node scripts/docs-index.mjs [--root <dir>]
 */

import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import {
  applyCodeRef,
  applyIndex,
  applyParts,
  collectDocs,
  PARTS_START,
  renderIndexes,
  renderPartIndexes,
  renderSpecCodeRefs,
} from './docs-lib.mjs';

const args = process.argv.slice(2);
const rootIdx = args.indexOf('--root');
const root = rootIdx >= 0 ? path.resolve(args[rootIdx + 1]) : path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');

const docs = collectDocs(root);
let failed = false;

/** @param {string} rel @param {(before: string) => string | null} transform @param {string} kindLabel */
function syncFile(rel, transform, kindLabel) {
  const abs = path.join(root, rel);
  if (!fs.existsSync(abs)) {
    console.error(`missing ${rel}`);
    failed = true;
    return;
  }
  const before = fs.readFileSync(abs, 'utf8');
  const after = transform(before);
  if (after === null) {
    console.error(`${rel} has no ${kindLabel} markers`);
    failed = true;
  } else if (after !== before) {
    fs.writeFileSync(abs, after);
    console.log(`updated ${rel} (${kindLabel})`);
  }
}

for (const [rel, body] of Object.entries(renderIndexes(docs))) {
  syncFile(rel, (before) => applyIndex(before, body), 'index');
}

for (const [rel, body] of Object.entries(renderPartIndexes(docs))) {
  const abs = path.join(root, rel);
  if (!fs.existsSync(abs) || !fs.readFileSync(abs, 'utf8').includes(PARTS_START)) continue;
  syncFile(rel, (before) => applyParts(before, body), 'parts');
}

for (const [rel, body] of Object.entries(renderSpecCodeRefs(root, docs))) {
  syncFile(rel, (before) => applyCodeRef(before, body), 'code-ref');
}

process.exit(failed ? 1 : 0);

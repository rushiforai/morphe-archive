// Validate canonical insights documents before an apply materializes them.
//
// Each argv entry is a document JSON file. The script emits exactly one JSON
// line per document ({path, ok, error?}) with the path exactly as supplied,
// so callers can pass dataset-relative staged paths and get dataset-relative
// diagnostics back. Human-readable read/usage failures go to stderr.
//
// Exit codes: 0 when every document is valid, 1 when any document is invalid,
// 2 for usage, unreadable files, or unparsable JSON.

import { readFileSync } from 'node:fs';
import { validateDocument } from './validate';

const USAGE =
  'Usage: bun scripts/insights/validate-document.ts <document.json> [<document.json> ...]';

function messageFor(error: unknown): string {
  return error instanceof Error ? error.message : String(error);
}

function main(): number {
  const paths = process.argv.slice(2);
  if (paths.length === 0) {
    process.stderr.write(`${USAGE}\n`);
    return 2;
  }

  let invalid = false;
  let unreadable = false;
  for (const path of paths) {
    let input: unknown;
    try {
      input = JSON.parse(readFileSync(path, 'utf8'));
    } catch (error) {
      unreadable = true;
      process.stderr.write(
        `validate-document: ${path}: ${messageFor(error)}\n`,
      );
      continue;
    }

    try {
      validateDocument(input);
      process.stdout.write(`${JSON.stringify({ path, ok: true })}\n`);
    } catch (error) {
      invalid = true;
      process.stdout.write(
        `${JSON.stringify({ path, ok: false, error: messageFor(error) })}\n`,
      );
    }
  }

  if (unreadable) return 2;
  return invalid ? 1 : 0;
}

try {
  process.exitCode = main();
} catch (error) {
  process.stderr.write(`validate-document: ${messageFor(error)}\n`);
  process.exitCode = 2;
}

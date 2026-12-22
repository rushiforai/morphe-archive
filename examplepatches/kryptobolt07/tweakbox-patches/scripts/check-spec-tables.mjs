// @ts-check
import { childrenOf, firstWord, parseTable, plain, sectionBody, stripHtmlComments, versionTags } from './docs-lib.mjs';

/**
 * @param {ReturnType<typeof import('./docs-lib.mjs').collectDocs>} docs
 * @param {string[]} errors
 * @param {string[]} warnings
 */
export function checkSpecTables(docs, errors, warnings) {
  // M3: Dead ends non-empty when present on spec / specPart, and warn when entries lack @v<version> tags
  for (const d of docs.filter((x) => x.kind === 'spec' || x.kind === 'specPart')) {
    const raw = sectionBody(d.text, 'Dead ends');
    if (raw === null) continue;
    const cleaned = stripHtmlComments(raw);
    if (!cleaned.trim()) {
      errors.push(`dead-ends-empty: ${d.rel} has an empty "## Dead ends" section (add entries or omit the heading)`);
      continue;
    }
    for (const line of cleaned.split('\n')) {
      const trimmed = line.trim();
      if (!trimmed || trimmed.startsWith('#')) continue;
      if (versionTags(trimmed).length === 0) {
        const preview = trimmed.length > 70 ? `${trimmed.slice(0, 67)}...` : trimmed;
        warnings.push(`dead-ends-untagged: ${d.rel} "## Dead ends" entry has no @v<version> tag: "${preview}"`);
      }
    }
  }

  // The brief combines the hub and child rows into a single plan with shared step IDs.
  const EXEC_STATUSES = new Set(['todo', 'doing', 'done', 'dropped']);
  const planColumns = ['ID', 'Task', 'Files', 'Depends on', 'Verify', 'Status'];
  for (const spec of docs.filter((x) => x.kind === 'spec')) {
    const specStatus = firstWord(spec.meta.Status);
    const rows = [spec, ...childrenOf(docs, spec.rel)].flatMap(({ rel, text }) => {
      const raw = sectionBody(text, 'Execution plan');
      if (raw === null) return [];
      const steps = parseTable(stripHtmlComments(raw));
      if (!steps.length) {
        errors.push(`exec-plan-empty: ${rel} needs a step table or the "## Execution plan" heading removed`);
        return [];
      }
      const missing = planColumns.filter((column) => !Object.hasOwn(steps[0], column));
      if (missing.length) errors.push(`exec-plan-columns: ${rel} missing columns: ${missing.join(', ')}`);
      return steps.map((row) => ({ rel, row }));
    });

    /** @type {Set<string>} */
    const seenIds = new Set();
    for (const { rel, row } of rows) {
      const id = plain(row.ID);
      if (!/^[A-Z]\d{2}$/.test(id)) {
        errors.push(`exec-plan-ids: ${rel} has malformed execution plan ID "${id || '(empty)'}" (expected e.g. A01)`);
      } else if (seenIds.has(id)) {
        errors.push(`exec-plan-ids: ${rel} has duplicate execution plan ID "${id}"`);
      } else {
        seenIds.add(id);
      }
    }
    for (const { rel, row } of rows) {
      const rowId = plain(row.ID) || '(row)';
      if (!plain(row.Task)) errors.push(`exec-plan-task: ${rel} row ${rowId} has an empty Task cell`);
      const rawDeps = plain(row['Depends on']);
      if (rawDeps && rawDeps !== '—' && rawDeps !== '-') {
        for (const dep of rawDeps.split(',').map((s) => plain(s)).filter(Boolean)) {
          if (!seenIds.has(dep)) {
            errors.push(`exec-plan-deps: ${rel} row ${rowId} depends on unknown ID "${dep}"`);
          } else if (dep === rowId) {
            errors.push(`exec-plan-deps: ${rel} row ${rowId} depends on itself`);
          }
        }
      }
      const verify = plain(row.Verify);
      if (!verify || verify === '—' || verify === '-') {
        errors.push(`exec-plan-verify: ${rel} row ${rowId} has an empty Verify cell`);
      }
      const st = firstWord(row.Status).toLowerCase();
      if (!EXEC_STATUSES.has(st)) {
        errors.push(`exec-plan-status: ${rel} row ${rowId} has invalid Status "${st || '(empty)'}" (expected todo, doing, done, or dropped)`);
      } else if (specStatus === 'shipped' && st !== 'done' && st !== 'dropped') {
        errors.push(`exec-plan-shipped-open: ${rel} row ${rowId} is "${st}" while spec status is shipped`);
      }
    }
  }

  // M6: Interaction contract (ADR 0017). User-facing extension code needs planned behaviour, written before the code.
  const contractColumns = ['ID', 'Action', 'Expected result', 'Resets', 'Keeps', 'Budget', 'Check'];
  for (const spec of docs.filter((x) => x.kind === 'spec')) {
    const members = [spec, ...childrenOf(docs, spec.rel)];
    const sections = members
      .map(({ rel, text }) => ({ rel, raw: sectionBody(text, 'Interaction contract') }))
      .filter((m) => m.raw !== null);
    const status = firstWord(spec.meta.Status);
    const extension = plain(spec.meta.Extension ?? '');
    const userFacing = extension !== '' && !/^none\b/i.test(extension);
    if (!sections.length) {
      if (userFacing && (status === 'in-progress' || status === 'shipped')) {
        errors.push(`contract-missing: ${spec.rel} is ${status} with extension code but has no "## Interaction contract" (see ADR 0017)`);
      }
      continue;
    }
    /** @type {Set<string>} */
    const seen = new Set();
    for (const { rel, raw } of sections) {
      const rows = parseTable(stripHtmlComments(raw));
      if (!rows.length) {
        errors.push(`contract-empty: ${rel} needs a contract table or the "## Interaction contract" heading removed`);
        continue;
      }
      const missing = contractColumns.filter((column) => !Object.hasOwn(rows[0], column));
      if (missing.length) {
        errors.push(`contract-columns: ${rel} missing columns: ${missing.join(', ')}`);
        continue;
      }
      for (const row of rows) {
        const id = plain(row.ID);
        if (!/^I\d{2}$/.test(id)) errors.push(`contract-ids: ${rel} has malformed contract ID "${id || '(empty)'}" (expected e.g. I01)`);
        else if (seen.has(id)) errors.push(`contract-ids: ${rel} has duplicate contract ID "${id}"`);
        else seen.add(id);
        for (const column of ['Action', 'Expected result', 'Check']) {
          const value = plain(row[column]);
          if (!value || value === '—' || value === '-') errors.push(`contract-cell: ${rel} row ${id || '(row)'} has an empty ${column} cell`);
        }
      }
    }
  }

  // M5: Execution plan scope guard (disallowed in journal, decision, dossier, dossierPart)
  for (const d of docs.filter((x) => ['journal', 'decision', 'dossier', 'dossierPart'].includes(x.kind))) {
    if (sectionBody(d.text, 'Execution plan') !== null) {
      errors.push(`exec-plan-place: ${d.rel} must not contain "## Execution plan" (execution plans belong only in specs)`);
    }
  }
}

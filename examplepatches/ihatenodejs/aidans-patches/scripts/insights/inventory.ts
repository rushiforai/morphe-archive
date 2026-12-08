import { createHash } from 'node:crypto';
import { lstatSync, readdirSync, readFileSync } from 'node:fs';
import type { Stats } from 'node:fs';
import { isAbsolute, join } from 'node:path';
import { canonicalJson } from './canonical';
import { checkCoverageInputs, loadDataset } from './dataset';
import type { Dataset } from './dataset';
import { loadEnforcementPolicy, verifyPolicy } from './policy';
import type { EnforcementPolicy } from './policy';
import type { Coverage, InsightsDocument, ReviewDecision } from './types';

export interface MetadataInventory {
  version: string;
  targets: Array<{
    packageName: string;
    version: string | null;
    versionCodes: Record<string, number> | null;
    patchNames: string[];
  }>;
  universalPatchNames: string[];
  internalPatchNames: string[];
}
export interface ValidationReport {
  inventory: MetadataInventory;
  freshness: 'fresh-compiled' | 'committed-snapshot';
  diagnostics: Array<{
    code: string;
    severity: 'error' | 'warning';
    packageName: string | null;
    version: string | null;
    message: string;
    remediation: string;
  }>;
}

type Obj = Record<string, unknown>;
type Patch = {
  name: string;
  options: Obj[];
  packages: Array<{
    packageName: string;
    targets: Array<{
      version: string | null;
      versionCodes: Record<string, number> | null;
    }>;
  }> | null;
};
const cmp = (a: string, b: string) =>
  Buffer.compare(Buffer.from(a), Buffer.from(b));
const object = (x: unknown): x is Obj =>
  x !== null && typeof x === 'object' && !Array.isArray(x);
const text = (x: unknown): x is string =>
  typeof x === 'string' && x.trim().length > 0 && x.isWellFormed();
type ParsedMetadata = { inventory: MetadataInventory; patches: Patch[] };
function invalid(message: string): never {
  throw new Error(`Invalid patch metadata: ${message}`);
}
function internal(name: string, category: unknown): boolean {
  return (
    category === 'Internal' ||
    name.endsWith('(Internal Resource)') ||
    name.endsWith('(Internal Raw Resource)')
  );
}

function decode(bytes: Uint8Array): ParsedMetadata {
  let value: unknown;
  try {
    value = JSON.parse(new TextDecoder('utf-8', { fatal: true }).decode(bytes));
  } catch {
    return invalid('expected UTF-8 JSON');
  }
  if (!object(value) || !text(value.version) || !Array.isArray(value.patches))
    return invalid('version and patches are required');
  const patches: Patch[] = [];
  const universal: string[] = [];
  const internals: string[] = [];
  const targets = new Map<string, MetadataInventory['targets'][number]>();
  const identities = new Set<string>();
  for (const [index, raw] of value.patches.entries()) {
    if (
      !object(raw) ||
      !text(raw.name) ||
      !(raw.category === null || typeof raw.category === 'string') ||
      !Array.isArray(raw.options) ||
      !(
        raw.compatiblePackages === null || Array.isArray(raw.compatiblePackages)
      )
    )
      invalid(
        `patch ${index}: invalid name, category, options or compatiblePackages`,
      );
    const name = raw.name as string;
    const optionKeys = new Set<string>();
    for (const option of raw.options as unknown[]) {
      if (
        !object(option) ||
        !text(option.key) ||
        !text(option.type) ||
        !(option.values === null || object(option.values))
      )
        invalid(`${name}: invalid option`);
      if (optionKeys.has(option.key as string))
        invalid(`${name}: duplicate option ${option.key}`);
      optionKeys.add(option.key as string);
    }
    const isInternal = internal(name, raw.category);
    if (isInternal) internals.push(name);
    const packages: NonNullable<Patch['packages']> = [];
    if (raw.compatiblePackages === null) {
      if (!isInternal) universal.push(name);
    } else {
      const seenPackages = new Set<string>();
      for (const pkg of raw.compatiblePackages as unknown[]) {
        if (
          !object(pkg) ||
          !text(pkg.packageName) ||
          !Array.isArray(pkg.targets)
        )
          invalid(`${name}: invalid compatible package`);
        const packageName = pkg.packageName as string;
        if (seenPackages.has(packageName))
          invalid(`${name}: duplicate package ${packageName}`);
        seenPackages.add(packageName);
        const identity = JSON.stringify([packageName, name]);
        if (identities.has(identity))
          invalid(`${name}: ambiguous patch for ${packageName}`);
        identities.add(identity);
        const versions = new Set<string>();
        const parsedTargets: NonNullable<Patch['packages']>[number]['targets'] =
          [];
        for (const target of pkg.targets as unknown[]) {
          if (
            !object(target) ||
            !(target.version === null || text(target.version)) ||
            !(target.versionCodes === null || object(target.versionCodes))
          )
            invalid(`${name}/${packageName}: invalid target`);
          const version = target.version as string | null;
          const versionKey = JSON.stringify(version);
          if (versions.has(versionKey))
            invalid(`${name}/${packageName}: duplicate target ${versionKey}`);
          versions.add(versionKey);
          let versionCodes: Record<string, number> | null = null;
          if (target.versionCodes !== null) {
            const entries = Object.entries(target.versionCodes as Obj).sort(
              ([a], [b]) => cmp(a, b),
            );
            if (
              !entries.length ||
              entries.some(
                ([abi, code]) =>
                  !text(abi) ||
                  !Number.isSafeInteger(code) ||
                  (code as number) < 0,
              )
            )
              invalid(`${name}/${packageName}: invalid versionCodes`);
            versionCodes = Object.fromEntries(entries) as Record<
              string,
              number
            >;
          }
          parsedTargets.push({ version, versionCodes });
          if (!isInternal) {
            const key = JSON.stringify([packageName, version, versionCodes]);
            const entry = targets.get(key) ?? {
              packageName,
              version,
              versionCodes,
              patchNames: [],
            };
            entry.patchNames.push(name);
            targets.set(key, entry);
          }
        }
        packages.push({ packageName, targets: parsedTargets });
      }
    }
    patches.push({
      name,
      options: raw.options as Obj[],
      packages: raw.compatiblePackages === null ? null : packages,
    });
  }
  if (
    new Set(universal).size !== universal.length ||
    new Set(internals).size !== internals.length
  )
    invalid('duplicate universal or internal patch name');
  const sortedTargets = [...targets.values()];
  for (const target of sortedTargets) target.patchNames.sort(cmp);
  sortedTargets.sort(
    (a, b) =>
      cmp(a.packageName, b.packageName) ||
      cmp(JSON.stringify(a.version), JSON.stringify(b.version)) ||
      cmp(JSON.stringify(a.versionCodes), JSON.stringify(b.versionCodes)),
  );
  return {
    inventory: {
      version: value.version as string,
      targets: sortedTargets,
      universalPatchNames: universal.sort(cmp),
      internalPatchNames: internals.sort(cmp),
    },
    patches,
  };
}

/** Reads patch declarations, never the derived apps catalog. The generator omits internal patches. */
export function parseMetadata(bytes: Uint8Array): MetadataInventory {
  return decode(bytes).inventory;
}

function lastDecision(
  decisions: ReviewDecision[],
  id: string,
): ReviewDecision | undefined {
  const events = decisions.filter((decision) => decision.recordId === id);
  const predecessors = new Set(
    events
      .map((decision) => decision.previousDecision)
      .filter((value): value is string => value !== null),
  );
  const terminals = events.filter((decision) => !predecessors.has(decision.id));
  return terminals.length === 1 ? terminals[0] : undefined;
}

function evidenceIdentities(
  evidence: Extract<
    InsightsDocument,
    { documentType: 'observations' }
  >['observations'][number]['evidence'][number],
): string[] {
  switch (evidence.type) {
    // A commit-only citation may overlap any path in that commit.
    case 'git-commit':
    case 'git-blob':
    case 'docs-path':
      return [canonicalJson(['git-commit', evidence.commit])];
    case 'original-artifact-digest':
      return [canonicalJson(['artifact', evidence.digest])];
    case 'sanitized-report-digest':
      return [
        canonicalJson(['sanitized-report', evidence.digest]),
        canonicalJson(['artifact', evidence.inputArtifactDigest]),
      ];
  }
}

function descendsFrom(
  records: Map<
    string,
    Extract<
      InsightsDocument,
      { documentType: 'observations' }
    >['observations'][number]
  >,
  id: string,
  ancestor: string,
): boolean {
  const pending = [...(records.get(id)?.supersedes ?? [])];
  const visited = new Set<string>();
  while (pending.length) {
    const next = pending.pop()!;
    if (next === ancestor) return true;
    if (!visited.has(next)) {
      visited.add(next);
      pending.push(...(records.get(next)?.supersedes ?? []));
    }
  }
  return false;
}
function errorMessage(error: unknown): string {
  return error instanceof Error ? error.message : String(error);
}

/** Historical snapshots are opaque immutable bytes, not dataset documents. */
function historicalFiles(root: string): Map<string, Buffer> {
  const result = new Map<string, Buffer>();
  const visit = (relative: string) => {
    const path = join(root, relative);
    let stat: Stats;
    try {
      stat = lstatSync(path);
    } catch (error) {
      if ((error as NodeJS.ErrnoException).code === 'ENOENT') return;
      throw error;
    }
    if (stat.isSymbolicLink())
      throw new Error(`historical path is a symlink: ${relative}`);
    if (stat.isDirectory()) {
      for (const name of readdirSync(path).sort(cmp))
        visit(join(relative, name));
    } else if (stat.isFile()) result.set(relative, readFileSync(path));
    else throw new Error(`historical path is not a file: ${relative}`);
  };
  visit('historical');
  return result;
}

/** Compare immutable top-level collections; coverage permits only the documented set-once successor link. */
function compareHistory(
  previous: InsightsDocument,
  next: InsightsDocument,
): string | null {
  if (previous.documentType !== next.documentType)
    return 'document type changed';
  const oldObject = previous as unknown as Obj;
  const newObject = next as unknown as Obj;
  for (const [key, value] of Object.entries(oldObject)) {
    const updated = newObject[key];
    if (!Array.isArray(value)) {
      if (canonicalJson(value) !== canonicalJson(updated))
        return `${key}: document identity changed`;
      continue;
    }
    if (!Array.isArray(updated)) return `${key}: collection removed`;
    for (const oldEntry of value) {
      const before = oldEntry as Obj;
      const after =
        typeof before.id === 'string'
          ? updated.find((entry: Obj) => entry.id === before.id)
          : updated.find(
              (entry: unknown) =>
                canonicalJson(entry) === canonicalJson(before),
            );
      if (!after) return `${key}: existing record removed`;
      if (key === 'coverage' && previous.documentType === 'app-coverage') {
        const { supersededBy: oldPointer, ...oldRest } = before;
        const { supersededBy: newPointer, ...newRest } = after as Obj;
        if (
          canonicalJson(oldRest) !== canonicalJson(newRest) ||
          (oldPointer !== newPointer &&
            (oldPointer !== null ||
              typeof newPointer !== 'string' ||
              previous.coverage.some((entry) => entry.id === newPointer)))
        )
          return `${key}: illegal mutation of ${before.id}`;
      } else if (canonicalJson(before) !== canonicalJson(after))
        return `${key}: existing record edited`;
    }
    // Only append-only record collections carry sequenced IDs. Other array
    // fields can share these names (the taxonomy has a `coverage` vocabulary),
    // so the document type must select the collection.
    const sequencedRecords =
      (previous.documentType === 'observations' && key === 'observations') ||
      (previous.documentType === 'app-coverage' && key === 'coverage') ||
      (previous.documentType === 'coverage-candidates' && key === 'candidates');
    if (sequencedRecords) {
      const ids = new Set(value.map((entry: { id: string }) => entry.id));
      const sequence = (id: string) =>
        BigInt(id.slice(id.lastIndexOf('-') + 1));
      const max = value.reduce(
        (n: bigint, entry: { id: string }) =>
          sequence(entry.id) > n ? sequence(entry.id) : n,
        0n,
      );
      if (
        updated.some(
          (entry: { id: string }) =>
            !ids.has(entry.id) && sequence(entry.id) <= max,
        )
      )
        return `${key}: new sequence does not increase`;
    }
  }
  return null;
}

function coverageCompatibility(
  record: Coverage,
  patches: Patch[],
): string | null {
  const matches = patches.flatMap((patch) =>
    patch.name === record.patchId && patch.packages !== null
      ? patch.packages
          .filter((pkg) => pkg.packageName === record.packageName)
          .map((pkg) => ({ patch, pkg }))
      : [],
  );
  if (matches.length !== 1)
    return 'missing or ambiguous package-qualified patch';
  const { patch, pkg } = matches[0];
  if (
    record.appliesToVersions !== 'all-declared' &&
    record.appliesToVersions.some(
      (version) => !pkg.targets.some((target) => target.version === version),
    )
  )
    return 'coverage versions are not explicitly declared by this patch; a wildcard does not establish an enumerable version';
  for (const selection of record.optionPredicate ?? []) {
    const option = patch.options.find((entry) => entry.key === selection.key);
    if (!option) return `missing option ${selection.key}`;
    const type =
      option.type === 'kotlin.Boolean'
        ? 'boolean'
        : option.type === 'kotlin.String'
          ? 'string'
          : null;
    if (!type || typeof selection.value !== type)
      return `incompatible option ${selection.key}`;
    if (option.values !== null) {
      if (!object(option.values)) return `invalid values for ${selection.key}`;
      const allowed = Object.values(option.values);
      if (
        allowed.some((value) => typeof value !== type) ||
        !allowed.includes(selection.value)
      )
        return `incompatible option value ${selection.key}`;
    }
  }
  return null;
}

type EnforcementStage = 'historical' | 'strict';
type ParsedException = {
  scope:
    | { kind: 'path'; path: string }
    | { kind: 'record'; packageName: string; versionName: string };
  expiresAt: string;
  approver: string;
};

/** Exceptions bind exactly one document path or one exact package version, a
 * future expiry date and a named approver; broader or expired scopes fail
 * closed instead of silently exempting research from enforcement. */
function parseException(exception: unknown): ParsedException | string {
  if (!object(exception)) return 'exception is not an object';
  const entry = exception as Obj;
  const approver = entry.approver;
  const expiry = entry.expiry;
  const scope = entry.scope;
  if (!text(approver)) return 'exception has no named approver';
  if (!text(expiry) || !/^\d{4}-\d{2}-\d{2}$/.test(expiry))
    return 'exception expiry is not a valid ISO date';
  const [year, month, day] = expiry.split('-').map(Number);
  const date = new Date(Date.UTC(year!, month! - 1, day!));
  if (
    !Number.isInteger(year) ||
    !Number.isInteger(month) ||
    !Number.isInteger(day) ||
    date.getUTCFullYear() !== year ||
    date.getUTCMonth() !== month! - 1 ||
    date.getUTCDate() !== day
  )
    return 'exception expiry is not a valid ISO date';
  // Expiry is checked separately against today so a well-formed but past date
  // reports the exact expired-exception diagnostic instead of a shape error.
  if (!text(scope)) return 'exception scope is missing';
  const segments = scope.split('/');
  if (
    isAbsolute(scope) ||
    /[*?\\]/.test(scope) ||
    segments.some((part) => part.length === 0 || part === '.' || part === '..')
  )
    return 'exception scope is not one exact document path or one exact package version';
  if (scope.endsWith('.json'))
    return {
      scope: { kind: 'path', path: scope },
      expiresAt: expiry,
      approver,
    };
  if (segments.length === 3 && segments[0] === 'apps')
    return {
      scope: {
        kind: 'record',
        packageName: segments[1]!,
        versionName: segments[2]!,
      },
      expiresAt: expiry,
      approver,
    };
  return 'exception scope is not one exact document path or one exact package version';
}

/** Offline local checks only: neither freshness nor an empty warning list proves review or publication. */
export function validateResearch(options: {
  datasetRoot: string;
  metadataBytes: Uint8Array;
  freshness: 'fresh-compiled' | 'committed-snapshot';
  baseRoot?: string;
  baseMetadataBytes?: Uint8Array;
  historicalMetadata?: ReadonlyMap<string, Uint8Array>;
  policy?: EnforcementPolicy | null | 'auto';
}): ValidationReport {
  const diagnostics: ValidationReport['diagnostics'] = [];
  const add = (
    code: string,
    severity: 'error' | 'warning',
    packageName: string | null,
    version: string | null,
    message: string,
    remediation: string,
  ) =>
    diagnostics.push({
      code,
      severity,
      packageName,
      version,
      message,
      remediation,
    });
  let parsed: ParsedMetadata;
  try {
    parsed = decode(options.metadataBytes);
  } catch (error) {
    add(
      'INS001',
      'error',
      null,
      null,
      errorMessage(error),
      'Supply valid compiled patch metadata.',
    );
    return {
      inventory: {
        version: '',
        targets: [],
        universalPatchNames: [],
        internalPatchNames: [],
      },
      freshness: options.freshness,
      diagnostics,
    };
  }
  const { inventory } = parsed;
  const targetIdentity = (target: MetadataInventory['targets'][number]) =>
    JSON.stringify([target.packageName, target.version, target.versionCodes]);
  let baseTargets: Map<string, MetadataInventory['targets'][number]> | null =
    null;
  if (options.baseMetadataBytes !== undefined) {
    try {
      const baseInventory = decode(options.baseMetadataBytes).inventory;
      baseTargets = new Map(
        baseInventory.targets.map((target) => [targetIdentity(target), target]),
      );
      add(
        'INS014',
        'warning',
        null,
        null,
        'Base metadata is caller-supplied and is not evidence of an approved baseline.',
        'Authenticate the baseline and policy independently.',
      );
    } catch (error) {
      add(
        'INS001',
        'error',
        null,
        null,
        `Invalid base metadata: ${errorMessage(error)}`,
        'Supply the exact trusted base metadata.',
      );
    }
  }
  let policy: EnforcementPolicy | null;
  let policyFailure: string | null = null;
  let policyVerified = false;
  if (options.policy === undefined || options.policy === 'auto') {
    try {
      policy = loadEnforcementPolicy(options.datasetRoot);
    } catch (error) {
      policy = null;
      policyFailure = `Approved enforcement policy could not be loaded (${errorMessage(error)})`;
    }
  } else policy = options.policy;
  if (policy !== null && policyFailure === null) {
    const verification = verifyPolicy(
      policy,
      options.metadataBytes,
      options.datasetRoot,
    );
    if (verification.ok) policyVerified = true;
    else
      policyFailure = `Approved enforcement policy failed verification (${verification.reason})`;
  }
  if (policyFailure !== null)
    add(
      'INS014',
      'error',
      null,
      null,
      `${policyFailure}; enforcement stays off and this report cannot establish a gate.`,
      'Restore the exact approved enforcement policy and baseline bytes, or obtain a newly approved policy, then rerun.',
    );
  else if (policy === null)
    add(
      'INS014',
      'error',
      null,
      null,
      'Authenticated baseline and enforcement policy, trusted current source and release bindings, fingerprint freshness inputs, and target-bound carry-forward review are not integrated; this report cannot establish a gate.',
      'Integrate independently authenticated baseline and policy, exact source closure and metadata/release bindings, recomputed fingerprints, and accepted target-bound carry-forward with reviewed no-impact rationale where required.',
    );
  add(
    'INS013',
    'warning',
    null,
    null,
    `Metadata freshness is caller-labelled ${options.freshness}; internal patches are normally omitted by the generator.`,
    'Verify compiled provenance independently; inspect the compiled bundle separately for internal patches.',
  );
  let dataset: Dataset;
  try {
    dataset = loadDataset(options.datasetRoot);
  } catch (error) {
    add(
      'INS002',
      'error',
      null,
      null,
      errorMessage(error),
      'Correct the dataset structure, canonical bytes, references or semantic validation failure.',
    );
    return { inventory, freshness: options.freshness, diagnostics };
  }
  const stages = new Map<string, EnforcementStage>();
  if (policyVerified && policy !== null) {
    // policy.stages is deliberately not consumed: the frozen contract fixes
    // historical→warning and strict→error severities, which match the approved
    // record's values. A re-approval with different stage severities yields a
    // new policyFingerprint and is a wiring change requiring re-verification,
    // not silent inheritance. A recorded digest mismatching canonical bytes is
    // unreachable here: verifyPolicy fails closed on it before classification.
    const today = new Date().toISOString().slice(0, 10);
    const exceptions: ParsedException[] = [];
    let exceptionsFailClosed = false;
    for (const exception of policy.exceptions) {
      const parsedException = parseException(exception);
      if (typeof parsedException === 'string') {
        add(
          'INS015',
          'error',
          null,
          null,
          `Approved enforcement policy exception is not enforceable: ${parsedException}; enforcement fails closed.`,
          'Replace the exception with one exact document path or one exact package version, a future expiry date and a named approver, or remove it and re-approve the policy.',
        );
        exceptionsFailClosed = true;
      } else exceptions.push(parsedException);
    }
    for (const exception of exceptions) {
      if (exception.expiresAt < today) {
        add(
          'INS015',
          'error',
          null,
          null,
          `Approved enforcement policy exception expired ${exception.expiresAt}; expired exceptions fail closed.`,
          'Renew the exception with its exact scope and a named approver, or remove it and re-approve the policy.',
        );
        exceptionsFailClosed = true;
      }
    }
    if (exceptionsFailClosed) {
      // One unenforceable or expired exception voids every exemption in the
      // approved set: no downgrade applies and every document is held to the
      // strict standard.
      for (const docPath of dataset.documents.keys())
        stages.set(docPath, 'strict');
    } else {
      // Exception downgrades are exact: a path scope matches one document
      // path; a package/version scope matches that one observations document.
      for (const exception of exceptions) {
        for (const [docPath, doc] of dataset.documents) {
          const matches =
            exception.scope.kind === 'path'
              ? docPath === exception.scope.path
              : doc.documentType === 'observations' &&
                doc.packageName === exception.scope.packageName &&
                doc.versionName === exception.scope.versionName;
          if (matches) stages.set(docPath, 'historical');
        }
      }
      for (const [docPath, doc] of dataset.documents) {
        if (stages.has(docPath)) continue;
        const recorded = policy.baselineDocuments[docPath];
        const digest = createHash('sha256')
          .update(canonicalJson(doc), 'utf8')
          .digest('hex');
        stages.set(
          docPath,
          recorded !== undefined && recorded === digest
            ? 'historical'
            : 'strict',
        );
      }
    }
  }
  if (options.baseRoot !== undefined) {
    try {
      const oldSnapshots = historicalFiles(options.baseRoot);
      const newSnapshots = historicalFiles(options.datasetRoot);
      for (const [path, bytes] of oldSnapshots) {
        const next = newSnapshots.get(path);
        if (!next || !bytes.equals(next))
          add(
            'INS003',
            'error',
            null,
            null,
            `${path}: historical snapshot removed or edited`,
            'Restore its exact bytes and append a new snapshot.',
          );
      }
      const base = loadDataset(options.baseRoot);
      for (const [path, oldDocument] of base.documents) {
        const current = dataset.documents.get(path);
        const issue = current
          ? compareHistory(oldDocument, current)
          : 'document removed';
        if (issue)
          add(
            'INS003',
            'error',
            'packageName' in oldDocument ? oldDocument.packageName : null,
            oldDocument.documentType === 'observations'
              ? oldDocument.versionName
              : null,
            `${path}: ${issue}`,
            'Restore committed history and append a correction instead.',
          );
      }
    } catch (error) {
      add(
        'INS003',
        'error',
        null,
        null,
        `Cannot compare base dataset: ${errorMessage(error)}`,
        'Supply a valid trusted base dataset.',
      );
    }
  } else
    add(
      'INS003',
      'warning',
      null,
      null,
      'No base dataset supplied; append-only history cannot be verified.',
      'Compare against an independently selected trusted base dataset.',
    );
  const observations = new Map<
    string,
    Extract<InsightsDocument, { documentType: 'observations' }>
  >();
  for (const doc of dataset.documents.values())
    if (doc.documentType === 'observations')
      observations.set(JSON.stringify([doc.packageName, doc.versionName]), doc);
  const observationStages = new Map<string, EnforcementStage>();
  if (policyVerified)
    for (const [docPath, doc] of dataset.documents)
      if (doc.documentType === 'observations')
        observationStages.set(
          JSON.stringify([doc.packageName, doc.versionName]),
          stages.get(docPath) ?? 'strict',
        );
  const evidenceVersions = new Map<string, Set<string>>();
  for (const doc of observations.values()) {
    for (const observation of doc.observations)
      for (const evidence of observation.evidence) {
        for (const identity of evidenceIdentities(evidence)) {
          const key = JSON.stringify([doc.packageName, identity]);
          const versions = evidenceVersions.get(key) ?? new Set<string>();
          versions.add(doc.versionName);
          evidenceVersions.set(key, versions);
        }
      }
  }
  if (baseTargets !== null) {
    const currentTargets = new Map(
      inventory.targets.map((target) => [targetIdentity(target), target]),
    );
    for (const key of new Set([
      ...baseTargets.keys(),
      ...currentTargets.keys(),
    ])) {
      const before = baseTargets.get(key);
      const after = currentTargets.get(key);
      const added = (after?.patchNames ?? []).filter(
        (name) => !before?.patchNames.includes(name),
      );
      const removed = (before?.patchNames ?? []).filter(
        (name) => !after?.patchNames.includes(name),
      );
      if (added.length || removed.length) {
        const target = after ?? before!;
        add(
          'INS010',
          'warning',
          target.packageName,
          target.version,
          `Declared patch coverage changed for target ${JSON.stringify(target.versionCodes)}: added ${JSON.stringify(added)}, removed ${JSON.stringify(removed)}.`,
          'Review patch coverage and its source and release bindings independently of original observations.',
        );
      }
    }
  }
  for (const target of inventory.targets) {
    const changed =
      baseTargets !== null && !baseTargets.has(targetIdentity(target));
    const doc =
      target.version === null
        ? undefined
        : observations.get(
            JSON.stringify([target.packageName, target.version]),
          );
    const strictTarget =
      policyVerified &&
      doc !== undefined &&
      (observationStages.get(
        JSON.stringify([target.packageName, target.version]),
      ) ?? 'strict') === 'strict';
    // Severity axes (frozen v2): under a verified policy only the document
    // stage escalates — the verified metadata digest proves every declared
    // target existed at approval time. Without a verified policy a
    // caller-supplied base diff still escalates a newly declared target.
    const escalated = policyVerified ? strictTarget : changed;
    if (!doc || !doc.observations.length) {
      add(
        'INS004',
        !doc && policyVerified ? 'warning' : escalated ? 'error' : 'warning',
        target.packageName,
        target.version,
        target.version === null
          ? 'Wildcard target has no enumerable version-specific research.'
          : 'No version-specific observations exist for this target.',
        'Add version-specific evidence and independent review; do not infer facts from another version.',
      );
      continue;
    }
    const records = new Map(doc.observations.map((entry) => [entry.id, entry]));
    const allAccepted = doc.observations.filter(
      (entry) =>
        lastDecision(doc.decisions, entry.id)?.disposition === 'accepted',
    );
    const accepted = allAccepted.filter(
      (entry) =>
        !allAccepted.some(
          (other) =>
            other.id !== entry.id && descendsFrom(records, other.id, entry.id),
        ),
    );
    if (!accepted.length)
      add(
        'INS004',
        escalated ? 'error' : 'warning',
        target.packageName,
        target.version,
        'No independently accepted observations support this target; pending or rejected records are not adequate evidence.',
        'Obtain independent review of version-specific evidence.',
      );
    else {
      const hasExclusiveCitation = accepted.some((entry) =>
        entry.evidence.some((evidence) =>
          evidenceIdentities(evidence).every(
            (identity) =>
              evidenceVersions.get(JSON.stringify([doc.packageName, identity]))
                ?.size === 1,
          ),
        ),
      );
      if (!hasExclusiveCitation)
        add(
          'INS012',
          escalated ? 'error' : 'warning',
          target.packageName,
          target.version,
          'Accepted observations have no citation exclusive to this version; shared commits, reports, or input artifacts are conservatively treated as overlapping.',
          'Provide and independently review evidence specific to this exact version.',
        );
      else
        add(
          'INS012',
          'warning',
          target.packageName,
          target.version,
          'An exclusive citation does not establish independently version-specific evidence or support for this exact version.',
          'Independently review the cited sources for exact-version applicability.',
        );
    }
    if (
      target.versionCodes !== null &&
      doc.versionCode !== null &&
      !Object.values(target.versionCodes).includes(doc.versionCode)
    )
      add(
        'INS005',
        strictTarget ? 'error' : 'warning',
        target.packageName,
        target.version,
        `Documented version code ${doc.versionCode} is not declared in this target's variant map; its applicability to these variants is unknown.`,
        'Obtain and independently review variant-specific evidence; do not infer a contradiction or variant equivalence from the version code alone.',
      );
    if (target.versionCodes !== null && doc.versionCode === null)
      add(
        'INS005',
        'warning',
        target.packageName,
        target.version,
        'Target declares version codes but the documented version code is unknown.',
        'Record a supported code only with version-specific evidence; retain unknown otherwise.',
      );
    if (
      target.versionCodes !== null &&
      doc.versionCode !== null &&
      Object.values(target.versionCodes).includes(doc.versionCode)
    )
      add(
        'INS005',
        'warning',
        target.packageName,
        target.version,
        'Version code matches a declared code, but this does not establish an ABI or artifact variant.',
        'Independently establish the exact artifact digest and complete split set; review its relationship to the declared target.',
      );
    if (target.versionCodes !== null && doc.versionCode !== null) {
      const abis = Object.entries(target.versionCodes)
        .filter(([, code]) => code === doc.versionCode)
        .map(([abi]) => abi);
      if (abis.length > 1)
        add(
          'INS005',
          'warning',
          target.packageName,
          target.version,
          `Version code ${doc.versionCode} is ambiguous across declared variants: ${abis.join(', ')}.`,
          'Do not infer an ABI from the code; independently establish the exact variant.',
        );
    }
  }
  const digest = createHash('sha256')
    .update(options.metadataBytes)
    .digest('hex');
  for (const [path, doc] of dataset.documents) {
    const strictDocument =
      policyVerified && (stages.get(path) ?? 'strict') === 'strict';
    if (doc.documentType === 'observations') {
      for (const entry of doc.observations) {
        if (lastDecision(doc.decisions, entry.id)?.disposition !== 'accepted')
          add(
            'INS006',
            strictDocument ? 'error' : 'warning',
            doc.packageName,
            doc.versionName,
            `${entry.id}: observation is not independently accepted.`,
            'Obtain a valid independent decision for the exact evidence and fingerprint.',
          );
      }
      const accepted = doc.observations.filter(
        (entry) =>
          lastDecision(doc.decisions, entry.id)?.disposition === 'accepted',
      );
      const records = new Map(
        doc.observations.map((entry) => [entry.id, entry]),
      );
      for (const ancestor of accepted) {
        const descendants = accepted.filter(
          (entry) =>
            entry.id !== ancestor.id &&
            descendsFrom(records, entry.id, ancestor.id),
        );
        const terminals = descendants.filter(
          (entry) =>
            !descendants.some(
              (other) =>
                other.id !== entry.id &&
                descendsFrom(records, other.id, entry.id),
            ),
        );
        if (terminals.length > 1)
          add(
            'INS007',
            'error',
            doc.packageName,
            doc.versionName,
            `${ancestor.id}: conflicting accepted correction terminals ${terminals.map((entry) => entry.id).join(', ')}.`,
            'Append and independently accept a reconciliation of all conflicting terminals.',
          );
      }
      const effective = accepted.filter(
        (entry) =>
          !accepted.some(
            (other) =>
              other.id !== entry.id &&
              descendsFrom(records, other.id, entry.id),
          ),
      );
      for (let i = 0; i < effective.length; i++)
        for (let j = i + 1; j < effective.length; j++) {
          const a = effective[i],
            b = effective[j];
          if (
            a.implementationId === b.implementationId &&
            a.category === b.category &&
            a.party === b.party &&
            a.analysisScope === b.analysisScope &&
            canonicalJson(a.artifact) === canonicalJson(b.artifact) &&
            a.presence === b.presence
          ) {
            if (
              a.implementationId === null ||
              a.artifact === null ||
              a.artifact.artifactDigest === null
            )
              add(
                'INS007',
                'warning',
                doc.packageName,
                doc.versionName,
                `${a.id} and ${b.id}: possible duplicate accepted claims have unresolved identity.`,
                'Resolve implementation and artifact identity and review whether the claims overlap.',
              );
            else
              add(
                'INS007',
                'error',
                doc.packageName,
                doc.versionName,
                `${a.id} and ${b.id}: duplicate accepted claims require reconciliation.`,
                'Review the claims and append an explicit correction if they overlap.',
              );
          }
        }
    } else if (doc.documentType === 'app-coverage') {
      for (const record of doc.coverage) {
        if (lastDecision(doc.decisions, record.id)?.disposition !== 'accepted')
          add(
            'INS008',
            'warning',
            doc.packageName,
            null,
            `${record.id}: coverage is not independently accepted.`,
            'Obtain a claim decision independent of the author.',
          );
        if (
          lastDecision(
            doc.sourceDecisions,
            `source:${record.sourceRevision}:${record.closureFingerprint}`,
          )?.disposition !== 'accepted'
        )
          add(
            'INS008',
            'warning',
            doc.packageName,
            null,
            `${record.id}: source binding is not independently accepted.`,
            'Obtain an independent source-closure review.',
          );
        let bound = parsed;
        let boundBytes = options.metadataBytes;
        if (record.metadataSha256 !== digest) {
          const historical = options.historicalMetadata?.get(
            record.metadataSha256,
          );
          if (!historical) {
            add(
              'INS009',
              'error',
              doc.packageName,
              null,
              `${record.id}: its exact historical metadata snapshot is unavailable.`,
              'Supply and validate the exact release-bound snapshot at a trusted release boundary.',
            );
            continue;
          }
          if (
            createHash('sha256').update(historical).digest('hex') !==
            record.metadataSha256
          ) {
            add(
              'INS009',
              'error',
              doc.packageName,
              null,
              `${record.id}: supplied historical metadata does not match its digest.`,
              'Supply the exact bytes identified by the recorded digest.',
            );
            continue;
          }
          try {
            bound = decode(historical);
            boundBytes = historical;
          } catch (error) {
            add(
              'INS009',
              'error',
              doc.packageName,
              null,
              `${record.id}: invalid historical metadata: ${errorMessage(error)}`,
              'Supply valid metadata for the exact release-bound digest.',
            );
            continue;
          }
          add(
            'INS013',
            'warning',
            doc.packageName,
            null,
            `${record.id}: historical metadata bytes match the digest, but release provenance and published asset binding are not verified.`,
            'Verify the release manifest and published asset independently at the trusted publication boundary.',
          );
        }
        const issue =
          record.bundleVersion !== bound.inventory.version
            ? 'bundle version does not match metadata'
            : coverageCompatibility(record, bound.patches);
        if (issue)
          add(
            'INS010',
            'error',
            doc.packageName,
            null,
            `${record.id}: ${issue}.`,
            'Correct the claim against its exact metadata snapshot using an append-only revision.',
          );
        else if (
          record.optionPredicate === null &&
          record.appliesToVersions !== 'all-declared' &&
          record.appliesToVersions.length &&
          bound.patches.some(
            (patch) =>
              patch.name === record.patchId &&
              patch.packages?.some(
                (pkg) =>
                  pkg.packageName === record.packageName &&
                  pkg.targets.some(
                    (target) => target.version === record.appliesToVersions[0],
                  ),
              ),
          )
        ) {
          try {
            checkCoverageInputs(record, {
              metadataBytes: boundBytes,
              sourceRevision: record.sourceRevision,
              closureFingerprint: record.closureFingerprint,
              targetVersion: record.appliesToVersions[0],
            });
          } catch (error) {
            add(
              'INS010',
              'error',
              doc.packageName,
              record.appliesToVersions[0],
              `${record.id}: ${errorMessage(error)}`,
              'Correct the record against the bound metadata.',
            );
          }
        }
      }
    } else if (
      doc.documentType === 'coverage-candidates' &&
      doc.candidates.length
    ) {
      add(
        'INS011',
        'warning',
        doc.packageName,
        null,
        `${path}: documented candidates are not release-bound coverage or review.`,
        'Create separately bound and independently reviewed coverage when the required facts exist.',
      );
    }
  }
  return { inventory, freshness: options.freshness, diagnostics };
}

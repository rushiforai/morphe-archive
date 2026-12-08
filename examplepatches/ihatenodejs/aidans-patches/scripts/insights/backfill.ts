// Deterministic backfill-manifest construction over a historical DiscoveryReport.
// No inference, no model calls, no Git access:
// every fact is either copied from report evidence or reported as unresolved.
import { readFileSync } from 'node:fs';
import { canonicalJson } from './canonical';
import type {
  BackfillManifest,
  BackfillTarget,
  DeclarationEvidence,
  DiscoveryReport,
  DocsEvidence,
  InventorySnapshot,
  RepositoryScope,
  ScopedCommitEvidence,
  SupportInterval,
  TargetClassification,
  TargetProvenance,
  UnresolvedDiscoveryItem,
} from './historical-types';
import { packageSlug, versionSlug } from './ids';
import type { Channel } from './types';

const compareBytes = (a: string, b: string): number =>
  Buffer.compare(Buffer.from(a), Buffer.from(b));
const compareNullableBytes = (a: string | null, b: string | null): number => {
  if (a === null) return b === null ? 0 : -1;
  if (b === null) return 1;
  return compareBytes(a, b);
};
const compareProvenance = (a: TargetProvenance, b: TargetProvenance): number =>
  compareBytes(a.kind, b.kind) ||
  compareBytes(a.revision, b.revision) ||
  compareNullableBytes(a.path, b.path) ||
  compareBytes(a.note, b.note);
const compareIntervals = (a: SupportInterval, b: SupportInterval): number =>
  a.firstCommitIndex - b.firstCommitIndex ||
  compareBytes(a.firstRevision, b.firstRevision);
const compareTargets = (a: BackfillTarget, b: BackfillTarget): number =>
  compareBytes(a.packageName, b.packageName) || compareBytes(a.id, b.id);

type DraftUnresolved = Omit<UnresolvedDiscoveryItem, 'id'>;
const compareUnresolved = (a: DraftUnresolved, b: DraftUnresolved): number =>
  compareBytes(a.code, b.code) ||
  compareNullableBytes(a.packageName, b.packageName) ||
  compareNullableBytes(a.version, b.version) ||
  compareNullableBytes(a.revision, b.revision) ||
  compareBytes(a.reason, b.reason);

interface SnapshotDeclaration {
  snapshot: InventorySnapshot;
  revision: string;
  commitIndex: number;
}

interface Observation {
  blobOid: string;
  revision: string;
  commitIndex: number;
  /** Versions per package exactly as declared by the snapshot. */
  versions: Map<string, Set<string>>;
}

interface TargetAccumulator {
  packageName: string;
  version: string;
  snapshots: SnapshotDeclaration[];
  declarations: DeclarationEvidence[];
  docs: DocsEvidence[];
  scopedCommits: ScopedCommitEvidence[];
}

const VERSION_CHAR = /[0-9A-Za-z._+-]/u;

/** True when `version` appears in `text` bounded by non-version characters. */
function namesVersion(text: string, version: string): boolean {
  let from = 0;
  while (from <= text.length) {
    const at = text.indexOf(version, from);
    if (at < 0) return false;
    const before = at > 0 ? text[at - 1] : '';
    const after = text[at + version.length] ?? '';
    if (!VERSION_CHAR.test(before) && !VERSION_CHAR.test(after)) return true;
    from = at + 1;
  }
  return false;
}

function targetId(
  packageName: string,
  version: string,
  variant: string | null,
): string {
  const base = `bf-${packageSlug(packageName)}-${versionSlug(version)}`;
  return variant === null ? base : `${base}-${versionSlug(variant)}`;
}

function copyRepository(repository: RepositoryScope): RepositoryScope {
  return {
    headRevision: repository.headRevision,
    headTree: repository.headTree,
    shallow: repository.shallow,
    complete: repository.complete,
    commitCount: repository.commitCount,
    roots: [...repository.roots],
    heads: repository.heads.map((head) => ({
      name: head.name,
      oid: head.oid,
    })),
    tags: repository.tags.map((tag) => ({ name: tag.name, oid: tag.oid })),
    missingBlobCount: repository.missingBlobCount,
  };
}

function citation(path: string | null, revision: string | null): string | null {
  if (path !== null && revision !== null) return `${path}@${revision}`;
  return path ?? revision;
}

/** Build a manifest from discovery evidence only; identical reports yield identical bytes. */
export function buildManifest(report: DiscoveryReport): BackfillManifest {
  const commitByOid = new Map(
    report.commits.map((commit) => [commit.oid, commit]),
  );
  const requireCommit = (revision: string, source: string) => {
    const commit = commitByOid.get(revision);
    if (!commit)
      throw new Error(
        `Invalid discovery report: ${source} revision ${revision} is absent from commits`,
      );
    return commit;
  };

  // A snapshot is one observation at its first commit index. Repeated blob
  // occurrences are backmerges/release duplicates, not new support states.
  interface FirstOccurrence {
    revision: string;
    commitIndex: number;
  }
  const firstOccurrence = new Map<InventorySnapshot, FirstOccurrence>();
  const observations: Observation[] = [];
  for (const snapshot of report.snapshots) {
    if (snapshot.revisions.length === 0)
      throw new Error(
        `Invalid discovery report: snapshot ${snapshot.blobOid} has no revisions`,
      );
    let firstRevision = snapshot.revisions[0];
    let firstCommitIndex = requireCommit(firstRevision, 'snapshot').commitIndex;
    for (const revision of snapshot.revisions.slice(1)) {
      const commit = requireCommit(revision, 'snapshot');
      if (
        commit.commitIndex < firstCommitIndex ||
        (commit.commitIndex === firstCommitIndex &&
          compareBytes(revision, firstRevision) < 0)
      ) {
        firstRevision = revision;
        firstCommitIndex = commit.commitIndex;
      }
    }
    firstOccurrence.set(snapshot, {
      revision: firstRevision,
      commitIndex: firstCommitIndex,
    });
    // An unparseable inventory is an unknown state, not evidence of removal,
    // so it must not close support intervals.
    if (snapshot.apps !== null) {
      const versions = new Map<string, Set<string>>();
      for (const app of snapshot.apps)
        versions.set(app.packageName, new Set(app.versions));
      observations.push({
        blobOid: snapshot.blobOid,
        revision: firstRevision,
        commitIndex: firstCommitIndex,
        versions,
      });
    }
  }
  observations.sort(
    (a, b) =>
      a.commitIndex - b.commitIndex || compareBytes(a.blobOid, b.blobOid),
  );

  const accumulators = new Map<string, TargetAccumulator>();
  const accumulator = (packageName: string, version: string) => {
    const key = `${packageName}\u0000${version}`;
    let entry = accumulators.get(key);
    if (!entry) {
      entry = {
        packageName,
        version,
        snapshots: [],
        declarations: [],
        docs: [],
        scopedCommits: [],
      };
      accumulators.set(key, entry);
    }
    return entry;
  };

  for (const snapshot of report.snapshots) {
    const first = firstOccurrence.get(snapshot)!;
    for (const app of snapshot.apps ?? []) {
      for (const version of new Set(app.versions)) {
        accumulator(app.packageName, version).snapshots.push({
          snapshot,
          revision: first.revision,
          commitIndex: first.commitIndex,
        });
      }
    }
  }

  for (const declaration of report.declarations) {
    // Package-less declarations cannot be keyed by (package, version) without
    // inference; discovery reports them through DISCOVERY_DECLARATION_UNRESOLVED.
    if (declaration.packageName === null) continue;
    requireCommit(declaration.revision, 'declaration');
    for (const version of new Set(declaration.versions)) {
      accumulator(declaration.packageName, version).declarations.push(
        declaration,
      );
    }
  }

  for (const docs of report.docs) {
    // Documentation without a single package hint cannot be attributed to a
    // package without inference.
    if (docs.packageNameHint === null) continue;
    requireCommit(docs.revision, 'docs');
    for (const version of new Set(docs.versions)) {
      accumulator(docs.packageNameHint, version).docs.push(docs);
    }
  }

  for (const scoped of report.scopedCommits) {
    if (scoped.packageName === null) continue;
    requireCommit(scoped.oid, 'scoped commit');
    // Scoped commits carry no structured version. Attach one only when its
    // subject or a touched path names the exact version as a token; otherwise
    // the commit is package-level evidence and assigning it to a version would
    // be an inference that also corrupts chronology.
    for (const entry of accumulators.values()) {
      if (entry.packageName !== scoped.packageName) continue;
      if (
        namesVersion(scoped.subject, entry.version) ||
        scoped.paths.some((path) => namesVersion(path, entry.version))
      )
        entry.scopedCommits.push(scoped);
    }
  }

  const unresolved: DraftUnresolved[] = report.diagnostics.map(
    (diagnostic) => ({
      code: diagnostic.code,
      reason: diagnostic.message,
      evidence: citation(diagnostic.path, diagnostic.revision),
      revision: diagnostic.revision,
      packageName: null,
      version: null,
    }),
  );

  const targets: BackfillTarget[] = [];
  for (const entry of accumulators.values()) {
    const provenance: TargetProvenance[] = [];
    const declaringSnapshots = [...entry.snapshots].sort(
      (a, b) =>
        a.commitIndex - b.commitIndex || compareBytes(a.revision, b.revision),
    );
    for (const declaration of declaringSnapshots) {
      provenance.push({
        kind: 'generated-inventory',
        revision: declaration.revision,
        path: null,
        note: `Generated inventory ${declaration.snapshot.blobOid} declares ${entry.version}`,
      });
    }
    for (const declaration of entry.declarations) {
      provenance.push({
        kind: 'kotlin-declaration',
        revision: declaration.revision,
        path: declaration.path,
        note: `Compatibility declaration ${declaration.compatObject} declares ${entry.version}`,
      });
    }
    for (const docs of entry.docs) {
      provenance.push({
        kind: 'docs',
        revision: docs.revision,
        path: docs.path,
        note: `Documentation declares ${entry.version}`,
      });
    }
    for (const scoped of entry.scopedCommits) {
      const paths = [...scoped.paths].sort(compareBytes);
      const suffix = paths.length > 0 ? ` (${paths.join(', ')})` : '';
      provenance.push({
        kind: 'scoped-commit',
        revision: scoped.oid,
        path: null,
        note: `Scoped commit "${scoped.subject}"${suffix}`,
      });
    }
    provenance.sort(compareProvenance);

    const intervals: SupportInterval[] = [];
    let current: SupportInterval | null = null;
    for (const observation of observations) {
      const declared =
        observation.versions.get(entry.packageName)?.has(entry.version) ??
        false;
      if (declared) {
        if (current) {
          current.lastRevision = observation.revision;
          current.lastCommitIndex = observation.commitIndex;
        } else {
          current = {
            firstRevision: observation.revision,
            firstCommitIndex: observation.commitIndex,
            lastRevision: observation.revision,
            lastCommitIndex: observation.commitIndex,
          };
        }
      } else if (current) {
        intervals.push(current);
        current = null;
      }
    }
    if (current) {
      const lastObservation = observations.at(-1);
      if (
        lastObservation &&
        lastObservation.revision === current.lastRevision &&
        lastObservation.commitIndex === current.lastCommitIndex
      ) {
        current.lastRevision = null;
        current.lastCommitIndex = null;
      }
      intervals.push(current);
    }
    intervals.sort(compareIntervals);

    const channels = new Set<Channel>();
    for (const declaration of declaringSnapshots) {
      if (declaration.snapshot.channel)
        channels.add(declaration.snapshot.channel);
      for (const revision of declaration.snapshot.revisions) {
        const channel = commitByOid.get(revision)?.releaseChannel;
        if (channel) channels.add(channel);
      }
    }

    const codes: Array<{
      code: number;
      revision: string;
      commitIndex: number;
    }> = [];
    for (const declaration of declaringSnapshots) {
      const app = declaration.snapshot.apps?.find(
        (candidate) => candidate.packageName === entry.packageName,
      );
      const code = app?.versionCodes?.[entry.version];
      if (typeof code === 'number' && Number.isInteger(code) && code >= 0)
        codes.push({
          code,
          revision: declaration.revision,
          commitIndex: declaration.commitIndex,
        });
    }
    codes.sort(
      (a, b) =>
        a.commitIndex - b.commitIndex || compareBytes(a.revision, b.revision),
    );

    const evidenceRevisions: Array<{
      revision: string;
      commitIndex: number;
    }> = declaringSnapshots.map((declaration) => ({
      revision: declaration.revision,
      commitIndex: declaration.commitIndex,
    }));
    for (const declaration of entry.declarations)
      evidenceRevisions.push({
        revision: declaration.revision,
        commitIndex: requireCommit(declaration.revision, 'declaration')
          .commitIndex,
      });
    for (const docs of entry.docs)
      evidenceRevisions.push({
        revision: docs.revision,
        commitIndex: requireCommit(docs.revision, 'docs').commitIndex,
      });
    for (const scoped of entry.scopedCommits)
      evidenceRevisions.push({
        revision: scoped.oid,
        commitIndex: requireCommit(scoped.oid, 'scoped commit').commitIndex,
      });
    evidenceRevisions.sort(
      (a, b) =>
        a.commitIndex - b.commitIndex || compareBytes(a.revision, b.revision),
    );
    const oldest = evidenceRevisions[0];

    const distinctCodes = [...new Set(codes.map((entry) => entry.code))];
    let versionCode: number | null = null;
    if (distinctCodes.length === 1) versionCode = distinctCodes[0];
    else if (distinctCodes.length > 1) {
      const pairs = codes
        .map((code) => `${code.code} (${code.revision})`)
        .join(', ');
      unresolved.push({
        code: 'DISCOVERY_VERSION_CODE_UNRESOLVED',
        reason: `Conflicting version codes for ${entry.packageName} ${entry.version}: ${pairs}`,
        evidence: codes.map((code) => code.revision).join(', '),
        revision: codes[0].revision,
        packageName: entry.packageName,
        version: entry.version,
      });
    }

    const evidenceKinds = [
      ...new Set(provenance.map((item) => item.kind)),
    ].sort(compareBytes);
    const hasSnapshot = declaringSnapshots.length > 0;
    const hasDeclaration = entry.declarations.length > 0;
    const evidenceAvailability =
      hasSnapshot && hasDeclaration
        ? 'full'
        : provenance.length > 0
          ? 'partial'
          : 'none';
    const hasUnresolved = unresolved.some(
      (item) =>
        item.packageName === entry.packageName &&
        item.version === entry.version,
    );

    let classification: TargetClassification;
    if (evidenceAvailability === 'none' || hasUnresolved) {
      classification = 'unresolved';
    } else if (intervals.length > 1) {
      classification = 'reintroduced';
    } else if (intervals.length === 1 && intervals[0].lastRevision === null) {
      classification = 'current';
    } else {
      classification = 'historical';
    }

    const lastInterval = intervals.at(-1);
    targets.push({
      id: targetId(entry.packageName, entry.version, null),
      packageName: entry.packageName,
      version: entry.version,
      versionCode,
      variant: null,
      channels: [...channels].sort(compareBytes),
      sourceRevision: oldest.revision,
      snapshotBlobOid: declaringSnapshots[0]?.snapshot.blobOid ?? null,
      metadataSha256: declaringSnapshots[0]?.snapshot.metadataSha256 ?? null,
      chronology: {
        firstCommitIndex: oldest.commitIndex,
        lastCommitIndex:
          lastInterval === undefined ? null : lastInterval.lastCommitIndex,
        firstCommitTime: commitByOid.get(oldest.revision)?.commitTime ?? null,
      },
      predecessor: null,
      supportIntervals: intervals,
      evidenceKinds,
      evidenceAvailability,
      classification,
      provenance,
    });
  }

  const byPackage = new Map<string, BackfillTarget[]>();
  for (const target of targets) {
    const group = byPackage.get(target.packageName);
    if (group) group.push(target);
    else byPackage.set(target.packageName, [target]);
  }
  for (const group of byPackage.values()) {
    group.sort(
      (a, b) =>
        a.chronology.firstCommitIndex - b.chronology.firstCommitIndex ||
        compareBytes(a.version, b.version),
    );
    for (let index = 1; index < group.length; index++)
      group[index].predecessor = group[index - 1].version;
  }
  targets.sort(compareTargets);
  const targetIds = new Set<string>();
  for (const target of targets) {
    if (targetIds.has(target.id))
      throw new Error(`Backfill target id collision: ${target.id}`);
    targetIds.add(target.id);
  }

  unresolved.sort(compareUnresolved);
  const unresolvedItems: UnresolvedDiscoveryItem[] = unresolved.map(
    (item, index) => ({
      id: `unresolved-${String(index + 1).padStart(3, '0')}`,
      ...item,
    }),
  );

  return {
    kind: 'insights-backfill-manifest',
    manifestVersion: 1,
    repository: copyRepository(report.repository),
    targets,
    unresolved: unresolvedItems,
  };
}

const HEX_40 = /^[0-9a-f]{40}$/;
const HEX_64 = /^[0-9a-f]{64}$/;
const CHANNELS: Readonly<Record<string, true>> = {
  stable: true,
  dev: true,
};
const EVIDENCE_KINDS: Readonly<Record<string, true>> = {
  'release-metadata': true,
  'generated-inventory': true,
  'kotlin-declaration': true,
  docs: true,
  'scoped-commit': true,
};
const DIAGNOSTIC_CODES: Readonly<Record<string, true>> = {
  DISCOVERY_SHALLOW_HISTORY: true,
  DISCOVERY_MISSING_BLOBS: true,
  DISCOVERY_METADATA_UNPARSEABLE: true,
  DISCOVERY_DECLARATION_UNRESOLVED: true,
  DISCOVERY_RENAME_AMBIGUOUS: true,
  DISCOVERY_VERSION_CODE_UNRESOLVED: true,
};
const CLASSIFICATIONS: Readonly<Record<string, true>> = {
  current: true,
  historical: true,
  reintroduced: true,
  unresolved: true,
};
const AVAILABILITIES: Readonly<Record<string, true>> = {
  full: true,
  partial: true,
  none: true,
};

function fail(message: string): never {
  throw new Error(message);
}

function expectObject(value: unknown, label: string): Record<string, unknown> {
  if (typeof value !== 'object' || value === null || Array.isArray(value))
    fail(`${label} must be an object`);
  return value as Record<string, unknown>;
}

function expectKeys(
  value: Record<string, unknown>,
  keys: readonly string[],
  label: string,
): void {
  const actual = Object.keys(value);
  if (
    actual.length !== keys.length ||
    keys.some((key) => !Object.prototype.hasOwnProperty.call(value, key))
  )
    fail(`${label} has an unexpected shape`);
}

function expectString(value: unknown, label: string): string {
  if (typeof value !== 'string' || value.length === 0)
    fail(`${label} must be a non-empty string`);
  return value;
}

function expectNullableString(value: unknown, label: string): string | null {
  if (value === null) return null;
  return expectString(value, label);
}

function expectHex(value: unknown, label: string, length: 40 | 64): string {
  if (
    typeof value !== 'string' ||
    !(length === 40 ? HEX_40 : HEX_64).test(value)
  )
    fail(`${label} must be ${length} lowercase hexadecimal characters`);
  return value;
}

function expectNullableHex(
  value: unknown,
  label: string,
  length: 40 | 64,
): string | null {
  if (value === null) return null;
  return expectHex(value, label, length);
}

function expectInteger(
  value: unknown,
  label: string,
  nullable = false,
): number | null {
  if (value === null && nullable) return null;
  if (typeof value !== 'number' || !Number.isInteger(value) || value < 0)
    fail(`${label} must be a non-negative integer`);
  return value;
}

function expectStringArray(
  value: unknown,
  label: string,
  options: { sorted?: boolean } = {},
): string[] {
  if (!Array.isArray(value)) fail(`${label} must be an array`);
  const strings = value.map((item, index) =>
    expectString(item, `${label}[${index}]`),
  );
  if (options.sorted)
    for (let index = 1; index < strings.length; index++)
      if (compareBytes(strings[index - 1], strings[index]) >= 0)
        fail(`${label} is not sorted or contains duplicates`);
  return strings;
}

function expectRepository(value: unknown): void {
  const repository = expectObject(value, 'repository');
  expectKeys(
    repository,
    [
      'headRevision',
      'headTree',
      'shallow',
      'complete',
      'commitCount',
      'roots',
      'heads',
      'tags',
      'missingBlobCount',
    ],
    'repository',
  );
  expectHex(repository.headRevision, 'repository.headRevision', 40);
  expectHex(repository.headTree, 'repository.headTree', 40);
  for (const key of ['shallow', 'complete'] as const)
    if (typeof repository[key] !== 'boolean')
      fail(`repository.${key} must be a boolean`);
  expectInteger(repository.commitCount, 'repository.commitCount');
  expectStringArray(repository.roots, 'repository.roots');
  for (const key of ['heads', 'tags'] as const) {
    if (!Array.isArray(repository[key]))
      fail(`repository.${key} must be an array`);
    for (const [index, entry] of (repository[key] as unknown[]).entries()) {
      const object = expectObject(entry, `repository.${key}[${index}]`);
      expectKeys(object, ['name', 'oid'], `repository.${key}[${index}]`);
      expectString(object.name, `repository.${key}[${index}].name`);
      expectHex(object.oid, `repository.${key}[${index}].oid`, 40);
    }
  }
  expectInteger(repository.missingBlobCount, 'repository.missingBlobCount');
}

function expectChannelList(value: unknown, label: string): void {
  const channels = expectStringArray(value, label, { sorted: true });
  for (const channel of channels)
    if (!Object.hasOwn(CHANNELS, channel))
      fail(`${label} contains an unknown channel`);
}

function expectProvenanceList(value: unknown, label: string): void {
  if (!Array.isArray(value)) fail(`${label} must be an array`);
  const items: TargetProvenance[] = [];
  for (const [index, entry] of value.entries()) {
    const itemLabel = `${label}[${index}]`;
    const object = expectObject(entry, itemLabel);
    expectKeys(object, ['kind', 'revision', 'path', 'note'], itemLabel);
    const kind = expectString(object.kind, `${itemLabel}.kind`);
    if (!Object.hasOwn(EVIDENCE_KINDS, kind))
      fail(`${itemLabel}.kind is not a known evidence kind`);
    expectHex(object.revision, `${itemLabel}.revision`, 40);
    expectNullableString(object.path, `${itemLabel}.path`);
    expectString(object.note, `${itemLabel}.note`);
    items.push(object as unknown as TargetProvenance);
  }
  for (let index = 1; index < items.length; index++)
    if (compareProvenance(items[index - 1], items[index]) > 0)
      fail(`${label} is not sorted`);
}

function expectIntervalList(value: unknown, label: string): void {
  if (!Array.isArray(value)) fail(`${label} must be an array`);
  const intervals: SupportInterval[] = [];
  for (const [index, entry] of value.entries()) {
    const itemLabel = `${label}[${index}]`;
    const object = expectObject(entry, itemLabel);
    expectKeys(
      object,
      ['firstRevision', 'firstCommitIndex', 'lastRevision', 'lastCommitIndex'],
      itemLabel,
    );
    expectHex(object.firstRevision, `${itemLabel}.firstRevision`, 40);
    const firstCommitIndex = expectInteger(
      object.firstCommitIndex,
      `${itemLabel}.firstCommitIndex`,
    ) as number;
    const lastRevision = expectNullableHex(
      object.lastRevision,
      `${itemLabel}.lastRevision`,
      40,
    );
    const lastCommitIndex = expectInteger(
      object.lastCommitIndex,
      `${itemLabel}.lastCommitIndex`,
      true,
    );
    if ((lastRevision === null) !== (lastCommitIndex === null))
      fail(`${itemLabel} must have both or neither last fields`);
    if (lastCommitIndex !== null && lastCommitIndex < firstCommitIndex)
      fail(`${itemLabel} ends before it starts`);
    intervals.push(object as unknown as SupportInterval);
  }
  for (let index = 1; index < intervals.length; index++) {
    const previous = intervals[index - 1];
    const current = intervals[index];
    if (compareIntervals(previous, current) > 0) fail(`${label} is not sorted`);
    if (previous.lastRevision === null)
      fail(`${label} has an open interval before the end`);
    if (
      previous.lastCommitIndex !== null &&
      current.firstCommitIndex <= previous.lastCommitIndex
    )
      fail(`${label} has overlapping intervals`);
  }
}

function expectChronology(value: unknown, label: string): void {
  const object = expectObject(value, label);
  expectKeys(
    object,
    ['firstCommitIndex', 'lastCommitIndex', 'firstCommitTime'],
    label,
  );
  const first = expectInteger(
    object.firstCommitIndex,
    `${label}.firstCommitIndex`,
  ) as number;
  const last = expectInteger(
    object.lastCommitIndex,
    `${label}.lastCommitIndex`,
    true,
  );
  if (last !== null && last < first) fail(`${label} ends before it starts`);
  expectInteger(object.firstCommitTime, `${label}.firstCommitTime`, true);
}

function expectTarget(value: unknown, index: number): BackfillTarget {
  const label = `targets[${index}]`;
  const target = expectObject(value, label);
  expectKeys(
    target,
    [
      'id',
      'packageName',
      'version',
      'versionCode',
      'variant',
      'channels',
      'sourceRevision',
      'snapshotBlobOid',
      'metadataSha256',
      'chronology',
      'predecessor',
      'supportIntervals',
      'evidenceKinds',
      'evidenceAvailability',
      'classification',
      'provenance',
    ],
    label,
  );
  const packageName = expectString(target.packageName, `${label}.packageName`);
  const version = expectString(target.version, `${label}.version`);
  const variant = expectNullableString(target.variant, `${label}.variant`);
  let expectedId: string;
  try {
    expectedId = targetId(packageName, version, variant);
  } catch {
    fail(`${label} has an invalid package name or version`);
  }
  if (target.id !== expectedId)
    fail(`${label}.id does not match its package, version and variant`);
  expectInteger(target.versionCode, `${label}.versionCode`, true);
  expectChannelList(target.channels, `${label}.channels`);
  expectHex(target.sourceRevision, `${label}.sourceRevision`, 40);
  const blob = expectNullableHex(
    target.snapshotBlobOid,
    `${label}.snapshotBlobOid`,
    40,
  );
  const sha = expectNullableHex(
    target.metadataSha256,
    `${label}.metadataSha256`,
    64,
  );
  if ((blob === null) !== (sha === null))
    fail(`${label} must have both or neither snapshot fields`);
  expectChronology(target.chronology, `${label}.chronology`);
  expectNullableString(target.predecessor, `${label}.predecessor`);
  expectIntervalList(target.supportIntervals, `${label}.supportIntervals`);
  const kinds = expectStringArray(
    target.evidenceKinds,
    `${label}.evidenceKinds`,
    { sorted: true },
  );
  for (const kind of kinds)
    if (!Object.hasOwn(EVIDENCE_KINDS, kind))
      fail(`${label}.evidenceKinds contains an unknown kind`);
  if (
    typeof target.evidenceAvailability !== 'string' ||
    !Object.hasOwn(AVAILABILITIES, target.evidenceAvailability)
  )
    fail(`${label}.evidenceAvailability is not a known value`);
  if (
    typeof target.classification !== 'string' ||
    !Object.hasOwn(CLASSIFICATIONS, target.classification)
  )
    fail(`${label}.classification is not a known value`);
  expectProvenanceList(target.provenance, `${label}.provenance`);
  return target as unknown as BackfillTarget;
}

function expectUnresolved(value: unknown, index: number): void {
  const label = `unresolved[${index}]`;
  const item = expectObject(value, label);
  expectKeys(
    item,
    ['id', 'code', 'reason', 'evidence', 'revision', 'packageName', 'version'],
    label,
  );
  if (typeof item.id !== 'string' || !/^unresolved-[0-9]{3,}$/.test(item.id))
    fail(`${label}.id must match unresolved-<seq3>`);
  if (
    typeof item.code !== 'string' ||
    !Object.hasOwn(DIAGNOSTIC_CODES, item.code)
  )
    fail(`${label}.code is not a known diagnostic code`);
  expectString(item.reason, `${label}.reason`);
  expectNullableString(item.evidence, `${label}.evidence`);
  expectNullableHex(item.revision, `${label}.revision`, 40);
  const packageName = expectNullableString(
    item.packageName,
    `${label}.packageName`,
  );
  if (packageName !== null) {
    try {
      packageSlug(packageName);
    } catch {
      fail(`${label}.packageName is not an Android package name`);
    }
  }
  expectNullableString(item.version, `${label}.version`);
}

/** Validate a parsed manifest structurally and reject any non-canonical ordering. */
export function validateBackfillManifest(input: unknown): BackfillManifest {
  try {
    const manifest = expectObject(input, 'manifest');
    expectKeys(
      manifest,
      ['kind', 'manifestVersion', 'repository', 'targets', 'unresolved'],
      'manifest',
    );
    if (manifest.kind !== 'insights-backfill-manifest')
      fail('kind must be "insights-backfill-manifest"');
    if (manifest.manifestVersion !== 1) fail('manifestVersion must be 1');
    expectRepository(manifest.repository);
    if (!Array.isArray(manifest.targets)) fail('targets must be an array');
    const targets = manifest.targets.map((target, index) =>
      expectTarget(target, index),
    );
    const ids = new Set<string>();
    for (let index = 1; index < targets.length; index++)
      if (compareTargets(targets[index - 1], targets[index]) >= 0)
        fail('targets are not sorted by packageName and id');
    for (const target of targets) {
      if (ids.has(target.id)) fail(`duplicate target id: ${target.id}`);
      ids.add(target.id);
    }
    if (!Array.isArray(manifest.unresolved))
      fail('unresolved must be an array');
    const unresolved = manifest.unresolved as Array<Record<string, unknown>>;
    for (const [index, item] of unresolved.entries()) {
      expectUnresolved(item, index);
      if (item.id !== `unresolved-${String(index + 1).padStart(3, '0')}`)
        fail('unresolved ids are not assigned in stable sort order');
    }
    for (let index = 1; index < unresolved.length; index++) {
      const previous = unresolved[index - 1] as unknown as DraftUnresolved;
      const current = unresolved[index] as unknown as DraftUnresolved;
      if (compareUnresolved(previous, current) > 0)
        fail('unresolved is not sorted');
    }
    return manifest as unknown as BackfillManifest;
  } catch (error) {
    throw new Error(
      `Invalid backfill manifest: ${error instanceof Error ? error.message : String(error)}`,
    );
  }
}

/** Canonical, byte-stable serialization. */
export function serializeBackfillManifest(manifest: BackfillManifest): string {
  return canonicalJson(manifest);
}

/** Load a manifest only when its bytes are exactly canonical for its content. */
export function loadBackfillManifest(path: string): BackfillManifest {
  let bytes: Buffer;
  try {
    bytes = readFileSync(path);
  } catch (error) {
    throw new Error(
      `Invalid backfill manifest: cannot read ${path}: ${error instanceof Error ? error.message : String(error)}`,
    );
  }
  let text: string;
  try {
    text = new TextDecoder('utf-8', { fatal: true }).decode(bytes);
  } catch {
    throw new Error('Invalid backfill manifest: bytes are not valid UTF-8');
  }
  let parsed: unknown;
  try {
    parsed = JSON.parse(text);
  } catch (error) {
    throw new Error(
      `Invalid backfill manifest: bytes are not valid JSON: ${error instanceof Error ? error.message : String(error)}`,
    );
  }
  let canonical: string;
  try {
    canonical = canonicalJson(parsed);
  } catch (error) {
    throw new Error(
      `Invalid backfill manifest: content is not canonicalizable: ${error instanceof Error ? error.message : String(error)}`,
    );
  }
  if (text !== canonical)
    throw new Error(
      'Invalid backfill manifest: bytes are not canonical JSON for their content',
    );
  return validateBackfillManifest(parsed);
}

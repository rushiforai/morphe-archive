import { createHash } from 'node:crypto';
import { spawnSync } from 'node:child_process';
import { canonicalJson, fingerprint } from './canonical';
import type { Dataset } from './dataset';
import {
  coverageFingerprint,
  observationFingerprint,
  sourceManifestFingerprint,
  validateCarryForwardSource,
} from './fingerprints';
import type { SourceChange, SourceClosure } from './fingerprints';
import type {
  Coverage,
  CoverageDocument,
  Evidence,
  InsightsDocument,
  ManifestEntry,
  Observation,
} from './types';

export interface FreshnessRequest {
  dataset: Dataset;
  repositoryRoot: string;
  baseRevision: string;
  headRevision: string;
}
export interface FreshnessDiagnostic {
  code: string;
  path: string | null;
  message: string;
}
export interface FreshnessRecord {
  path: string;
  recordId: string;
  baseFingerprint: string | null;
  headFingerprint: string | null;
}
export interface FreshnessReport {
  baseRevision: string;
  headRevision: string;
  source: {
    base: SourceClosure;
    head: SourceClosure;
    changes: SourceChange[];
  } | null;
  observations: FreshnessRecord[];
  coverage: FreshnessRecord[];
  carryForwards: Array<{
    path: string;
    id: string;
    status: 'blocked';
    reason: string;
  }>;
  diagnostics: FreshnessDiagnostic[];
}

type TreeEntry = { mode: string; type: string; oid: string };
type Snapshot = {
  revision: string;
  tree: Map<string, TreeEntry>;
  blobs: Map<string, Buffer>;
};
const compare = (a: string, b: string): number =>
  Buffer.compare(Buffer.from(a), Buffer.from(b));
const digest = (bytes: Uint8Array): string =>
  createHash('sha256').update(bytes).digest('hex');
const commonPaths = [
  'insights/registry/providers.json',
  'insights/registry/implementations.json',
  'insights/registry/taxonomy.json',
  'insights/methodology.md',
  'insights/schema/contract.schema.json',
];
const requiredBuildPaths = [
  'settings.gradle.kts',
  'gradle.properties',
  'gradlew',
  'patches/build.gradle.kts',
];

function git(root: string, args: string[], input?: string): Buffer {
  const result = spawnSync('git', args, {
    cwd: root,
    input,
    maxBuffer: 256 * 1024 * 1024,
    env: {
      ...process.env,
      GIT_NO_REPLACE_OBJECTS: '1',
      GIT_OPTIONAL_LOCKS: '0',
      GIT_NO_LAZY_FETCH: '1',
    },
  });
  if (result.error || result.status !== 0)
    throw new Error(
      `Git read failed: ${result.error?.message ?? result.stderr.toString('utf8').trim()}`,
    );
  return result.stdout;
}
function snapshot(root: string, revision: string): Snapshot {
  if (!/^[0-9a-f]{40}$/.test(revision))
    throw new Error('Revision must be a full lowercase 40-hex Git commit ID');
  if (
    git(root, ['cat-file', '-t', revision]).toString('utf8').trim() !== 'commit'
  )
    throw new Error(`Not a commit: ${revision}`);
  const bytes = git(root, ['ls-tree', '-r', '-z', '--full-tree', revision]);
  const entries = new TextDecoder('utf-8', { fatal: true })
    .decode(bytes)
    .split('\0');
  const tree = new Map<string, TreeEntry>();
  for (const entry of entries) {
    if (!entry) continue;
    const match = /^(\d{6}) (\w+) ([0-9a-f]{40})\t([\s\S]+)$/.exec(entry);
    if (!match) throw new Error('Malformed Git tree entry');
    tree.set(match[4], { mode: match[1], type: match[2], oid: match[3] });
  }
  return { revision, tree, blobs: new Map() };
}
function blob(root: string, snap: Snapshot, path: string): Buffer {
  if (
    !path ||
    path.startsWith('/') ||
    path.split('/').some((p) => !p || p === '.' || p === '..') ||
    path.includes('\\')
  )
    throw new Error(`Unsafe Git path: ${path}`);
  const entry = snap.tree.get(path);
  if (
    !entry ||
    entry.type !== 'blob' ||
    !['100644', '100755'].includes(entry.mode)
  )
    throw new Error(
      `Missing regular tracked Git blob at ${snap.revision}: ${path}`,
    );
  let bytes = snap.blobs.get(entry.oid);
  if (!bytes) {
    bytes = git(root, ['cat-file', 'blob', entry.oid]);
    snap.blobs.set(entry.oid, bytes);
  }
  return bytes;
}
function manifest(
  root: string,
  snap: Snapshot,
  paths: string[],
): ManifestEntry[] {
  const sorted = [...new Set(paths)].sort(compare);
  const objects = new Set<string>();
  for (const path of sorted) {
    const entry = snap.tree.get(path);
    if (
      !entry ||
      entry.type !== 'blob' ||
      !['100644', '100755'].includes(entry.mode)
    )
      throw new Error(
        `Missing regular tracked Git blob at ${snap.revision}: ${path}`,
      );
    if (!snap.blobs.has(entry.oid)) objects.add(entry.oid);
  }
  if (objects.size) {
    const output = git(
      root,
      ['cat-file', '--batch'],
      `${[...objects].join('\n')}\n`,
    );
    let offset = 0;
    for (const oid of objects) {
      const end = output.indexOf(10, offset);
      if (end < 0) throw new Error('Malformed Git batch response');
      const header = /^([0-9a-f]{40}) blob (\d+)$/.exec(
        output.subarray(offset, end).toString('ascii'),
      );
      if (!header || header[1] !== oid)
        throw new Error('Missing Git batch blob');
      const size = Number(header[2]);
      const start = end + 1;
      if (
        !Number.isSafeInteger(size) ||
        start + size >= output.length ||
        output[start + size] !== 10
      )
        throw new Error('Truncated Git batch blob');
      snap.blobs.set(oid, output.subarray(start, start + size));
      offset = start + size + 1;
    }
    if (offset !== output.length)
      throw new Error('Unexpected Git batch output');
  }
  return sorted.map((path) => ({
    path,
    sha256: digest(blob(root, snap, path)),
  }));
}
// Whole tracked source trees deliberately over-approximate individual patches and
// transitive shared code. This does not establish dynamic or external inputs.
function sourcePath(path: string): boolean {
  if (
    /^(?:patches\/build|extensions\/[^/]+\/build|tools\/asset-prep\/target)(?:\/|$)/.test(
      path,
    )
  )
    return false;
  return (
    /^(?:patches|extensions|gradle)\//.test(path) ||
    /^(?:tools\/asset-prep\/|scripts\/asset-prep\.ts$)/.test(path) ||
    /^(?:build\.gradle(?:\.kts)?|settings\.gradle(?:\.kts)?|gradle\.properties|gradlew(?:\.bat)?|gradle\.lockfile|dependency-policy\.json|package(?:-lock)?\.json|bun\.lock)$/.test(
      path,
    )
  );
}
function closure(root: string, snap: Snapshot): SourceClosure {
  const entries = manifest(
    root,
    snap,
    [...snap.tree.keys()].filter(sourcePath),
  );
  return {
    revision: snap.revision,
    manifest: entries,
    fingerprint: sourceManifestFingerprint(entries),
    completeness: 'unverified',
  };
}
function requireSourceInputs(root: string, snap: Snapshot): void {
  for (const path of requiredBuildPaths) blob(root, snap, path);
  for (const prefix of ['patches/src/', 'extensions/', 'gradle/'])
    if (
      ![...snap.tree.keys()].some(
        (path) => path.startsWith(prefix) && sourcePath(path),
      )
    )
      throw new Error(
        `Missing tracked source tree at ${snap.revision}: ${prefix}`,
      );
}
function changes(base: SourceClosure, head: SourceClosure): SourceChange[] {
  const before = new Map(
    base.manifest.map(({ path, sha256 }) => [path, sha256]),
  );
  const after = new Map(
    head.manifest.map(({ path, sha256 }) => [path, sha256]),
  );
  return [...new Set([...before.keys(), ...after.keys()])]
    .sort(compare)
    .flatMap((path) => {
      const oldHash = before.get(path) ?? null;
      const newHash = after.get(path) ?? null;
      return oldHash === newHash
        ? []
        : [{ path, before: oldHash, after: newHash }];
    });
}

/** Read-only comparison of immutable Git trees. Results never establish acceptance,
 * evidence authenticity, complete dynamic closure, or release provenance. */
export function analyzeFreshness(request: FreshnessRequest): FreshnessReport {
  const { dataset, repositoryRoot, baseRevision, headRevision } = request;
  const report: FreshnessReport = {
    baseRevision,
    headRevision,
    source: null,
    observations: [],
    coverage: [],
    carryForwards: [],
    diagnostics: [],
  };
  const diagnostic = (
    code: string,
    path: string | null,
    message: string,
  ): void => {
    report.diagnostics.push({ code, path, message });
  };
  const snapshots = new Map<string, Snapshot>();
  const getSnapshot = (revision: string): Snapshot => {
    let result = snapshots.get(revision);
    if (!result) {
      result = snapshot(repositoryRoot, revision);
      snapshots.set(revision, result);
    }
    return result;
  };
  const attempt = <T>(
    path: string | null,
    code: string,
    action: () => T,
  ): T | null => {
    try {
      return action();
    } catch (error) {
      diagnostic(
        code,
        path,
        error instanceof Error ? error.message : String(error),
      );
      return null;
    }
  };
  diagnostic(
    'FRESHNESS_CLOSURE_UNVERIFIED',
    null,
    'Tracked source selection is conservative, but dynamic dependencies, external build inputs and immutable dependency digests require independent completeness review.',
  );
  diagnostic(
    'FRESHNESS_AUTHENTICITY_UNVERIFIED',
    null,
    'Git objects, local hashes and decision events do not authenticate reviewers, retained evidence, release provenance or publication.',
  );
  const base = attempt(null, 'FRESHNESS_REVISION', () =>
    getSnapshot(baseRevision),
  );
  const head = attempt(null, 'FRESHNESS_REVISION', () =>
    getSnapshot(headRevision),
  );
  if (!base || !head) return report;
  const baseInputs = attempt(null, 'FRESHNESS_SOURCE_INPUT', () => {
    requireSourceInputs(repositoryRoot, base);
    return true;
  });
  const headInputs = attempt(null, 'FRESHNESS_SOURCE_INPUT', () => {
    requireSourceInputs(repositoryRoot, head);
    return true;
  });
  const baseClosure = baseInputs
    ? attempt(null, 'FRESHNESS_SOURCE_INPUT', () =>
        closure(repositoryRoot, base),
      )
    : null;
  const headClosure = headInputs
    ? attempt(null, 'FRESHNESS_SOURCE_INPUT', () =>
        closure(repositoryRoot, head),
      )
    : null;
  const modeChanges = (
    before: Snapshot,
    after: Snapshot,
    extraPaths: string[] = [],
  ): void => {
    const paths = new Set(
      [...before.tree.keys(), ...after.tree.keys()].filter(sourcePath),
    );
    for (const path of extraPaths) paths.add(path);
    for (const path of [...paths].sort(compare)) {
      const oldEntry = before.tree.get(path);
      const newEntry = after.tree.get(path);
      if (oldEntry && newEntry && oldEntry.mode !== newEntry.mode)
        diagnostic(
          'FRESHNESS_SOURCE_MODE_CHANGE',
          path,
          `Source mode changed from ${oldEntry.mode} to ${newEntry.mode} between ${before.revision} and ${after.revision}; manifest hashes cover blob bytes only.`,
        );
    }
  };
  modeChanges(base, head);
  if (baseClosure && headClosure)
    report.source = {
      base: baseClosure,
      head: headClosure,
      changes: changes(baseClosure, headClosure),
    };

  const evidenceInputs = (refs: Evidence[]): unknown[] => {
    if (!refs.length) throw new Error('Evidence is required');
    const resolved: unknown[] = [];
    const gitRef = (ref: { commit: string; path?: string }): void => {
      const revision = getSnapshot(ref.commit);
      resolved.push(
        ref.path === undefined
          ? { commit: ref.commit }
          : {
              commit: ref.commit,
              path: ref.path,
              sha256: digest(blob(repositoryRoot, revision, ref.path)),
            },
      );
    };
    for (const ref of refs) {
      if (
        ref.type === 'git-commit' ||
        ref.type === 'git-blob' ||
        ref.type === 'docs-path'
      )
        gitRef(ref);
      else {
        gitRef(ref.retention.accessPolicyRef);
        gitRef(ref.retention.retentionPolicyRef);
        resolved.push({ type: ref.type, digest: ref.digest });
      }
    }
    return resolved;
  };
  const parseDocument = (
    snap: Snapshot,
    path: string,
  ): InsightsDocument | null => {
    if (!snap.tree.has(path)) return null;
    const document: unknown = JSON.parse(
      new TextDecoder('utf-8', { fatal: true }).decode(
        blob(repositoryRoot, snap, path),
      ),
    );
    if (!document || typeof document !== 'object' || Array.isArray(document))
      throw new Error(
        `Invalid document at ${snap.revision}: expected an object`,
      );
    const value = document as Record<string, unknown>;
    const arrays: Record<string, string[]> = {
      observations: ['observations', 'decisions'],
      'app-coverage': [
        'sourceBindings',
        'sourceDecisions',
        'releaseBindings',
        'coverage',
        'carryForwards',
        'decisions',
      ],
      'coverage-candidates': ['candidates'],
      'provider-registry': ['providers'],
      'implementation-registry': ['implementations'],
      taxonomy: [
        'categories',
        'presence',
        'coverage',
        'verification',
        'evidenceKinds',
      ],
    };
    const required =
      typeof value.documentType === 'string'
        ? arrays[value.documentType]
        : undefined;
    if (!required)
      throw new Error(
        `Invalid document at ${snap.revision}: unknown documentType`,
      );
    for (const key of required)
      if (!Array.isArray(value[key]))
        throw new Error(
          `Invalid document at ${snap.revision}: ${key} must be an array`,
        );
    for (const key of value.documentType === 'observations'
      ? ['observations']
      : value.documentType === 'app-coverage'
        ? ['coverage', 'carryForwards']
        : []) {
      for (const item of value[key] as unknown[]) {
        if (
          !item ||
          typeof item !== 'object' ||
          Array.isArray(item) ||
          typeof (item as Record<string, unknown>).id !== 'string' ||
          (key === 'carryForwards' &&
            typeof (item as Record<string, unknown>).recordId !== 'string')
        )
          throw new Error(
            `Invalid document at ${snap.revision}: ${key} contains an invalid record`,
          );
      }
    }
    return document as InsightsDocument;
  };
  const common = (snap: Snapshot): ManifestEntry[] =>
    manifest(repositoryRoot, snap, commonPaths);
  const observations = (record: Observation, snap: Snapshot): string =>
    fingerprint({
      observation: observationFingerprint(record),
      inputs: common(snap),
      evidence: evidenceInputs(record.evidence),
    });
  const boundClosure = (
    doc: CoverageDocument,
    revision: string,
    expected: string,
  ): SourceClosure => {
    const bindings = doc.sourceBindings.filter(
      (entry) =>
        entry.sourceRevision === revision &&
        entry.closureFingerprint === expected,
    );
    if (bindings.length !== 1)
      throw new Error(`Missing or ambiguous source binding for ${revision}`);
    const snap = getSnapshot(revision);
    requireSourceInputs(repositoryRoot, snap);
    const entries = manifest(
      repositoryRoot,
      snap,
      bindings[0].closureManifest.map((entry) => entry.path),
    );
    if (
      canonicalJson(entries) !== canonicalJson(bindings[0].closureManifest) ||
      sourceManifestFingerprint(entries) !== expected
    )
      throw new Error(
        `Source binding does not match tracked blobs at ${revision}`,
      );
    return {
      revision,
      manifest: entries,
      fingerprint: expected,
      completeness: 'unverified',
    };
  };
  const cover = (
    record: Coverage,
    snap: Snapshot,
    doc: CoverageDocument,
  ): string => {
    const bindings = doc.releaseBindings.filter(
      (entry) =>
        entry.metadataSha256 === record.metadataSha256 &&
        entry.sourceRevision === record.sourceRevision &&
        entry.bundleVersion === record.bundleVersion &&
        entry.channel === record.channel,
    );
    if (bindings.length !== 1)
      throw new Error(
        `Missing or ambiguous release binding for metadata ${record.metadataSha256}`,
      );
    const source = boundClosure(
      doc,
      record.sourceRevision,
      record.closureFingerprint,
    );
    const metadata = blob(
      repositoryRoot,
      getSnapshot(bindings[0].generatedRevision),
      'patches-list.json',
    );
    if (digest(metadata) !== record.metadataSha256)
      throw new Error('Release metadata bytes do not match coverage digest');
    return fingerprint({
      coverage: coverageFingerprint(record),
      inputs: common(snap),
      evidence: evidenceInputs(record.evidence),
      source: source.fingerprint,
      metadata: record.metadataSha256,
    });
  };
  const paths = new Set(
    [...dataset.documents.keys()].map((relative) => `insights/${relative}`),
  );
  for (const path of [...base.tree.keys(), ...head.tree.keys()])
    if (
      /^insights\/apps\/[^/]+\/(?:coverage(?:-candidates)?\.json|[^/]+\/observations\.json)$/.test(
        path,
      )
    )
      paths.add(path);
  for (const path of [...paths].sort(compare)) {
    const document = dataset.documents.get(path.slice('insights/'.length));
    const headDocument = attempt(path, 'FRESHNESS_DATASET_INPUT', () =>
      parseDocument(head, path),
    );
    const matchesHead =
      document !== undefined &&
      headDocument !== null &&
      canonicalJson(headDocument) === canonicalJson(document);
    if (!matchesHead)
      diagnostic(
        'FRESHNESS_DATASET_HEAD_MISMATCH',
        path,
        'Dataset document is missing from, or differs from, the exact head revision.',
      );
    const previous = attempt(path, 'FRESHNESS_DATASET_INPUT', () =>
      parseDocument(base, path),
    );
    const oldObservations =
      previous?.documentType === 'observations' ? previous.observations : [];
    const headObservations =
      headDocument?.documentType === 'observations'
        ? headDocument.observations
        : [];
    const datasetObservations =
      document?.documentType === 'observations' ? document.observations : [];
    const observationIds = new Set(
      [...oldObservations, ...headObservations, ...datasetObservations].map(
        (item) => item.id,
      ),
    );
    for (const id of [...observationIds].sort(compare)) {
      const old = oldObservations.find((item) => item.id === id);
      const current = headObservations.find((item) => item.id === id);
      if (old && !current && (headDocument !== null || !head.tree.has(path)))
        diagnostic(
          'FRESHNESS_RECORD_REMOVED',
          path,
          `Observation ${id} is missing from the head revision.`,
        );
      report.observations.push({
        path,
        recordId: id,
        baseFingerprint: old
          ? attempt(path, 'FRESHNESS_OBSERVATION_INPUT', () =>
              observations(old, base),
            )
          : null,
        headFingerprint:
          current && matchesHead
            ? attempt(path, 'FRESHNESS_OBSERVATION_INPUT', () =>
                observations(current, head),
              )
            : null,
      });
    }
    const oldCoverage =
      previous?.documentType === 'app-coverage' ? previous.coverage : [];
    const headCoverage =
      headDocument?.documentType === 'app-coverage'
        ? headDocument.coverage
        : [];
    const datasetCoverage =
      document?.documentType === 'app-coverage' ? document.coverage : [];
    const coverageIds = new Set(
      [...oldCoverage, ...headCoverage, ...datasetCoverage].map(
        (item) => item.id,
      ),
    );
    for (const id of [...coverageIds].sort(compare)) {
      const old = oldCoverage.find((item) => item.id === id);
      const current = headCoverage.find((item) => item.id === id);
      if (old && !current && (headDocument !== null || !head.tree.has(path)))
        diagnostic(
          'FRESHNESS_RECORD_REMOVED',
          path,
          `Coverage ${id} is missing from the head revision.`,
        );
      report.coverage.push({
        path,
        recordId: id,
        baseFingerprint:
          old && previous?.documentType === 'app-coverage'
            ? attempt(path, 'FRESHNESS_COVERAGE_INPUT', () =>
                cover(old, base, previous),
              )
            : null,
        headFingerprint:
          current &&
          matchesHead &&
          headDocument?.documentType === 'app-coverage'
            ? attempt(path, 'FRESHNESS_COVERAGE_INPUT', () =>
                cover(current, head, headDocument),
              )
            : null,
      });
    }
    if (headDocument?.documentType === 'app-coverage') {
      for (const carry of headDocument.carryForwards) {
        const record = headDocument.coverage.find(
          (item) => item.id === carry.recordId,
        );
        let reason = matchesHead
          ? 'A matching source comparison and coverage record are required'
          : 'Dataset document does not match the head revision';
        if (record && matchesHead) {
          try {
            evidenceInputs(carry.evidence);
            const source = boundClosure(
              headDocument,
              record.sourceRevision,
              record.closureFingerprint,
            );
            const target = boundClosure(
              headDocument,
              carry.targetSourceRevision,
              carry.targetClosureFingerprint,
            );
            modeChanges(
              getSnapshot(source.revision),
              getSnapshot(target.revision),
              [...source.manifest, ...target.manifest].map(
                (entry) => entry.path,
              ),
            );
            reason = validateCarryForwardSource({
              carry,
              record,
              decisions: headDocument.decisions,
              comparison: {
                base: source,
                target,
                changes: changes(source, target),
              },
            }).reason;
          } catch (error) {
            reason = error instanceof Error ? error.message : String(error);
          }
        }
        report.carryForwards.push({
          path,
          id: carry.id,
          status: 'blocked',
          reason,
        });
        diagnostic(
          'FRESHNESS_CARRY_FORWARD_BLOCKED',
          path,
          `${carry.id}: ${reason}`,
        );
      }
    }
  }
  return report;
}

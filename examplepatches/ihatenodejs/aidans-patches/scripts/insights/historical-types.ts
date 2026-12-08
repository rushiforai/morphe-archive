// Shared wire types for historical discovery.
// Frozen by the orchestrator before worker dispatch; implementations must not
// invent alternates. Structural constraints are enforced by the consuming
// modules' validation; string unions here do not encode bounds. All ordering
// is byte-order (Buffer.compare), all JSON serialization is canonicalJson.
import type { Dataset } from './dataset';
import type { Channel, LineRange } from './types';

export type DiscoveryEvidenceKind =
  | 'release-metadata'
  | 'generated-inventory'
  | 'kotlin-declaration'
  | 'docs'
  | 'scoped-commit';

export type DiscoveryDiagnosticCode =
  | 'DISCOVERY_SHALLOW_HISTORY'
  | 'DISCOVERY_MISSING_BLOBS'
  | 'DISCOVERY_METADATA_UNPARSEABLE'
  | 'DISCOVERY_DECLARATION_UNRESOLVED'
  | 'DISCOVERY_RENAME_AMBIGUOUS'
  | 'DISCOVERY_VERSION_CODE_UNRESOLVED';

export interface DiscoveryDiagnostic {
  code: DiscoveryDiagnosticCode;
  path: string | null;
  revision: string | null;
  message: string;
}

export interface RepositoryScope {
  /** Commit OID of the discovery head. */
  headRevision: string;
  /** Tree OID of the discovery head; never conflated with headRevision. */
  headTree: string;
  shallow: boolean;
  /** True only when history is complete: not shallow and no referenced blob missing. */
  complete: boolean;
  commitCount: number;
  roots: string[];
  heads: Array<{ name: string; oid: string }>;
  tags: Array<{ name: string; oid: string }>;
  missingBlobCount: number;
}

export interface CommitNode {
  oid: string;
  tree: string;
  parents: string[];
  subject: string;
  /** 0-based chronological position from `git rev-list --reverse --topo-order`. */
  commitIndex: number;
  /** Committer epoch seconds; chronology evidence, not an APK release date. */
  commitTime: number;
  isReleaseCommit: boolean;
  /** Version parsed from a `chore: Release <version> [skip ci]` subject. */
  releaseVersion: string | null;
  releaseChannel: Channel | null;
}

export interface InventoryApp {
  packageName: string;
  versions: string[];
  /** Version name → version code, exactly as declared in the snapshot. */
  versionCodes: Record<string, number> | null;
  patchNames: string[];
}

export interface InventorySnapshot {
  /** Blob OID of the metadata file; the dedup key across backmerges/release commits. */
  blobOid: string;
  metadataSha256: string;
  /** Every commit whose metadata blob equals blobOid, sorted by commitIndex. */
  revisions: string[];
  /** The snapshot's own `version` field (release version), null when unparseable. */
  version: string | null;
  channel: Channel | null;
  tagName: string | null;
  /** null when the blob could not be conservatively parsed; a diagnostic is emitted. */
  apps: InventoryApp[] | null;
}

export interface DeclarationEvidence {
  revision: string;
  path: string;
  lines: LineRange | null;
  compatObject: string;
  /** null when the package constant reference is unresolved in that tree. */
  packageName: string | null;
  versions: string[];
  unresolvedVersions: string[];
}

export interface DocsEvidence {
  revision: string;
  path: string;
  lines: LineRange | null;
  versions: string[];
  packageNameHint: string | null;
}

export interface ScopedCommitEvidence {
  oid: string;
  subject: string;
  packageName: string | null;
  kinds: string[];
  paths: string[];
  /** `old => new` rename pairs detected with diff-tree -M for the touched paths. */
  renames: Array<{ from: string; to: string }>;
}

export interface DiscoveryReport {
  repository: RepositoryScope;
  /** Every reachable commit, sorted by commitIndex ascending. */
  commits: CommitNode[];
  /** One entry per distinct metadata blob (deduplicated), sorted by first commitIndex. */
  snapshots: InventorySnapshot[];
  /** Kotlin compatibility declarations read at release snapshots and head, sorted. */
  declarations: DeclarationEvidence[];
  docs: DocsEvidence[];
  scopedCommits: ScopedCommitEvidence[];
  diagnostics: DiscoveryDiagnostic[];
}

export interface DiscoveryRequest {
  repositoryRoot: string;
  /** Full lowercase 40-hex commit OID to discover from. */
  headRevision: string;
  /** Repository-relative metadata path; default `patches-list.json`. */
  metadataPath?: string;
}

export type SupportInterval = {
  firstRevision: string;
  firstCommitIndex: number;
  /** null means still declared at the discovery head (open interval). */
  lastRevision: string | null;
  lastCommitIndex: number | null;
};

export type TargetClassification =
  'current' | 'historical' | 'reintroduced' | 'unresolved';

export interface TargetProvenance {
  kind: DiscoveryEvidenceKind;
  revision: string;
  path: string | null;
  note: string;
}

export interface BackfillTarget {
  /** `bf-<packageSlug>-<versionSlug>` plus `-<versionSlug(variant)>` when variant is known. */
  id: string;
  packageName: string;
  version: string;
  /** Known only from explicit evidence; null is unresolved, not zero. */
  versionCode: number | null;
  /** Artifact variant when known; discovery cannot establish it without artifacts. */
  variant: string | null;
  channels: Channel[];
  /** Oldest revision where the target is evidenced. */
  sourceRevision: string;
  snapshotBlobOid: string | null;
  metadataSha256: string | null;
  chronology: {
    firstCommitIndex: number;
    lastCommitIndex: number | null;
    firstCommitTime: number | null;
  };
  /** Previous distinct version of the same package by commitIndex, not semver. */
  predecessor: string | null;
  supportIntervals: SupportInterval[];
  evidenceKinds: DiscoveryEvidenceKind[];
  evidenceAvailability: 'full' | 'partial' | 'none';
  classification: TargetClassification;
  provenance: TargetProvenance[];
}

export interface UnresolvedDiscoveryItem {
  /** `unresolved-<seq3>` assigned in the manifest's stable sort order. */
  id: string;
  code: DiscoveryDiagnosticCode;
  reason: string;
  /** Exact evidence citation or null; never an inference. */
  evidence: string | null;
  revision: string | null;
  packageName: string | null;
  version: string | null;
}

export interface BackfillManifest {
  kind: 'insights-backfill-manifest';
  manifestVersion: 1;
  repository: RepositoryScope;
  targets: BackfillTarget[];
  unresolved: UnresolvedDiscoveryItem[];
}

export type PlanTaskStatus = 'missing' | 'stale' | 'up-to-date' | 'unresolved';

export interface PlanTask {
  targetId: string;
  packageName: string;
  version: string;
  status: PlanTaskStatus;
  /** Deterministic: an independently accepted decision exists for this target. */
  reviewed: boolean;
  /** Predecessor target IDs that must complete first. */
  dependencies: string[];
  /** True when the pending task has no pending dependency and no pending dependent. */
  independent: boolean;
  /** Deterministic heuristic unit count; never a token cost. */
  estimatedWorkUnits: number;
}

export interface PlanReport {
  manifestRepository: RepositoryScope;
  /** Always true: planning reports counts and estimates, never exact cost. */
  dryRun: true;
  tasks: PlanTask[];
  summary: {
    total: number;
    missing: number;
    stale: number;
    upToDate: number;
    unresolved: number;
    reviewed: number;
    unreviewed: number;
    independentBranches: number;
    estimatedWorkUnits: number;
  };
  limitation: string;
}

export interface PlanRequest {
  dataset: Dataset;
  manifest: BackfillManifest;
}

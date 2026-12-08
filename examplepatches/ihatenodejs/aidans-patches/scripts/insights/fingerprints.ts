import { createHash } from 'node:crypto';
import { spawnSync } from 'node:child_process';
import { fingerprint } from './canonical';
import type {
  CarryForward,
  Coverage,
  ManifestEntry,
  Observation,
  ReviewDecision,
} from './types';

const compare = (a: string, b: string): number =>
  Buffer.compare(Buffer.from(a), Buffer.from(b));

/** ADR-0004 hashes the complete authored observation, excluding only its hash. */
export function observationFingerprint(observation: Observation): string {
  const { scopeFingerprint: _scopeFingerprint, ...content } = observation;
  return fingerprint(content);
}

/** ADR-0003 deliberately excludes review events and historical linkage. */
export function coverageFingerprint(record: Coverage): string {
  const {
    packageName,
    patchId,
    metadataSha256,
    bundleVersion,
    channel,
    sourceRevision,
    closureFingerprint,
    optionPredicate,
    appliesToVersions,
    coverage,
    targetedCategories,
    verification,
    scopeNote,
    mitigationClaimScope,
    evidence,
  } = record;
  return fingerprint({
    packageName,
    patchId,
    metadataSha256,
    bundleVersion,
    channel,
    sourceRevision,
    closureFingerprint,
    optionPredicate,
    appliesToVersions,
    coverage,
    targetedCategories,
    verification,
    scopeNote,
    mitigationClaimScope,
    evidence,
  });
}

function safePath(path: string): void {
  // Match the wire contract, not the host's interpretation of path separators.
  if (
    typeof path !== 'string' ||
    path.length > 1024 ||
    !/^[A-Za-z0-9_@+.,~ -]+(?:\/[A-Za-z0-9_@+.,~ -]+)*(?![\s\S])/.test(path) ||
    path.split('/').some((part) => part === '.' || part === '..')
  )
    throw new Error(`Unsafe repository path: ${path}`);
}

/** Sort a copy, reject duplicate paths, and hash exact blob digests with JCS. */
export function sourceManifestFingerprint(entries: ManifestEntry[]): string {
  const sorted = entries
    .map(({ path, sha256 }) => {
      safePath(path);
      if (typeof sha256 !== 'string' || !/^[0-9a-f]{64}(?![\s\S])/.test(sha256))
        throw new Error(`Invalid SHA-256 for ${path}`);
      return { path, sha256 };
    })
    .sort((a, b) => compare(a.path, b.path));
  for (let i = 1; i < sorted.length; i++)
    if (sorted[i - 1].path === sorted[i].path)
      throw new Error(`Duplicate source path: ${sorted[i].path}`);
  return fingerprint(sorted);
}

export interface ObservationResearchInputs {
  registry: ManifestEntry[];
  methodologyAndSchema: ManifestEntry[];
  originalArtifacts: ManifestEntry[];
  historicalEvidence: ManifestEntry[];
}

export interface CoverageResearchInputs {
  registry: ManifestEntry[];
  methodologyAndSchema: ManifestEntry[];
  historicalEvidence: ManifestEntry[];
  sourceDependencies: ManifestEntry[];
  metadata: ManifestEntry[];
}

export interface ResearchInputFingerprint {
  fingerprint: string;
  completeness: 'unverified';
}

const registryPaths = new Set([
  'insights/registry/providers.json',
  'insights/registry/implementations.json',
  'insights/registry/taxonomy.json',
]);
const policyPaths = new Set([
  'insights/methodology.md',
  'insights/schema/contract.schema.json',
]);

function requireExactPaths(
  entries: ManifestEntry[],
  expected: Set<string>,
  category: string,
): void {
  if (
    entries.length !== expected.size ||
    entries.some((entry) => !expected.has(entry.path))
  )
    throw new Error(`Expected all ${category} paths`);
}

function requireCategory(
  entries: ManifestEntry[],
  allowed: (path: string) => boolean,
  category: string,
): void {
  for (const entry of entries)
    if (!allowed(entry.path))
      throw new Error(`Invalid ${category} input path: ${entry.path}`);
}

const historicalPath = (path: string): boolean =>
  path.startsWith('insights/historical/') &&
  !/(?:^|\/)(?:generated|reviews?|decisions?)(?:[/. -]|$)/i.test(path);
const artifactPath = (path: string): boolean =>
  /^(?:apk|artifacts)\/.+\.(?:apk|apkm|xapk|aab)$/.test(path);
const dependencyPath = (path: string): boolean =>
  !/(?:^|\/)(?:build|generated|reviews?|decisions?)(?:\/|$)/i.test(path) &&
  (/^(?:patches\/src\/|extensions\/[^/]+\/src\/|gradle\/)/.test(path) ||
    /^(?:patches\/build\.gradle\.kts|extensions\/[^/]+\/build\.gradle\.kts|build\.gradle\.kts|settings\.gradle\.kts|gradle\.properties|gradlew|gradlew\.bat|gradle\.lockfile)$/.test(
      path,
    ));

/**
 * Input freshness is distinct from the reviewed observation scope fingerprint.
 * Artifact paths are local logical paths and only their supplied digests are
 * hashed; artifact bytes are not copied into the dataset. Historical inputs
 * must be additive evidence snapshots, not observation or review documents.
 * Caller-supplied digests and selection still require independent verification.
 */
export function observationResearchInputFingerprint(
  inputs: ObservationResearchInputs,
): ResearchInputFingerprint {
  requireExactPaths(inputs.registry, registryPaths, 'registry');
  requireExactPaths(
    inputs.methodologyAndSchema,
    policyPaths,
    'methodology and schema',
  );
  if (!inputs.originalArtifacts.length && !inputs.historicalEvidence.length)
    throw new Error('Original artifact or historical evidence is required');
  requireCategory(inputs.originalArtifacts, artifactPath, 'original artifact');
  requireCategory(
    inputs.historicalEvidence,
    historicalPath,
    'historical evidence',
  );
  return {
    fingerprint: sourceManifestFingerprint([
      ...inputs.registry,
      ...inputs.methodologyAndSchema,
      ...inputs.originalArtifacts,
      ...inputs.historicalEvidence,
    ]),
    completeness: 'unverified',
  };
}

/**
 * Patch inputs and the exact compiled metadata are separate from observation
 * freshness. This conservative path selection is not proof of a complete
 * dependency closure or of the provenance of supplied digests.
 */
export function coverageResearchInputFingerprint(
  inputs: CoverageResearchInputs,
): ResearchInputFingerprint {
  requireExactPaths(inputs.registry, registryPaths, 'registry');
  requireExactPaths(
    inputs.methodologyAndSchema,
    policyPaths,
    'methodology and schema',
  );
  if (!inputs.sourceDependencies.length || !inputs.metadata.length)
    throw new Error('Coverage source dependencies and metadata are required');
  requireCategory(
    inputs.historicalEvidence,
    historicalPath,
    'historical evidence',
  );
  requireCategory(
    inputs.sourceDependencies,
    dependencyPath,
    'coverage source dependency',
  );
  requireCategory(
    inputs.metadata,
    (path) => path === 'patches-list.json' || /^metadata\/.+\.json$/.test(path),
    'compiled metadata',
  );
  return {
    fingerprint: sourceManifestFingerprint([
      ...inputs.registry,
      ...inputs.methodologyAndSchema,
      ...inputs.historicalEvidence,
      ...inputs.sourceDependencies,
      ...inputs.metadata,
    ]),
    completeness: 'unverified',
  };
}

/**
 * Explicit, conservative selection of tracked source inputs. Include the patch
 * implementation in requiredPaths, and whole shared source/build directories in
 * sharedDirectories. The caller must independently review these roots and all
 * external lockfile digests: this API cannot establish dependency completeness.
 */
export interface SourceClosureRequest {
  repositoryRoot: string;
  revision: string;
  requiredPaths: string[];
  sharedDirectories: string[];
}

export interface SourceClosure {
  revision: string;
  manifest: ManifestEntry[];
  fingerprint: string;
  completeness: 'unverified';
}

function git(root: string, args: string[]): Buffer {
  const result = spawnSync('git', args, {
    cwd: root,
    encoding: 'buffer',
    maxBuffer: 128 * 1024 * 1024,
    env: {
      ...process.env,
      GIT_NO_REPLACE_OBJECTS: '1',
      GIT_OPTIONAL_LOCKS: '0',
      GIT_NO_LAZY_FETCH: '1',
    },
  });
  if (result.error || result.status !== 0)
    throw new Error(
      `Git source read failed: ${result.error?.message ?? result.stderr.toString('utf8').trim()}`,
    );
  return result.stdout;
}

/** Read immutable Git objects, not the index or working tree; missing objects fail. */
export function calculateSourceClosure(
  request: SourceClosureRequest,
): SourceClosure {
  const { repositoryRoot, revision, requiredPaths, sharedDirectories } =
    request;
  if (!/^[0-9a-f]{40}(?![\s\S])/.test(revision))
    throw new Error('Expected full Git commit ID');
  if (!requiredPaths.length || !sharedDirectories.length)
    throw new Error(
      'Patch paths and conservative shared directories are required',
    );
  const unique = (paths: string[]): void => {
    const seen = new Set<string>();
    for (const path of paths) {
      safePath(path);
      if (seen.has(path)) throw new Error(`Duplicate source selector: ${path}`);
      seen.add(path);
    }
  };
  unique(requiredPaths);
  unique(sharedDirectories);
  if (
    git(repositoryRoot, ['cat-file', '-t', revision])
      .toString('utf8')
      .trim() !== 'commit'
  )
    throw new Error('Source revision is not a commit');
  const tree = git(repositoryRoot, [
    'ls-tree',
    '-r',
    '-z',
    '--full-tree',
    revision,
  ]);
  const records = tree.toString('utf8').split('\0');
  const selected = new Map<string, string>();
  const matchedDirectories = new Set<string>();
  for (const item of records) {
    if (!item) continue;
    const tab = item.indexOf('\t');
    if (tab < 0) throw new Error('Malformed Git tree entry');
    const header = /^(\d{6}) (\w+) ([0-9a-f]{40})$/.exec(item.slice(0, tab));
    if (!header) throw new Error('Malformed Git tree entry');
    const path = item.slice(tab + 1);
    const directories = sharedDirectories.filter((dir) =>
      path.startsWith(`${dir}/`),
    );
    if (!requiredPaths.includes(path) && !directories.length) continue;
    safePath(path);
    if (
      header[2] !== 'blob' ||
      (header[1] !== '100644' && header[1] !== '100755')
    )
      throw new Error(`Source is not a regular tracked blob: ${path}`);
    for (const directory of directories) matchedDirectories.add(directory);
    selected.set(path, header[3]);
  }
  for (const path of requiredPaths)
    if (!selected.has(path)) throw new Error(`Missing tracked source: ${path}`);
  for (const directory of sharedDirectories)
    if (!matchedDirectories.has(directory))
      throw new Error(`Missing tracked shared directory: ${directory}`);
  const manifest = [...selected]
    .sort(([a], [b]) => compare(a, b))
    .map(([path, object]) => ({
      path,
      sha256: createHash('sha256')
        .update(git(repositoryRoot, ['cat-file', 'blob', object]))
        .digest('hex'),
    }));
  return {
    revision,
    manifest,
    fingerprint: sourceManifestFingerprint(manifest),
    completeness: 'unverified',
  };
}

export interface SourceChange {
  path: string;
  before: string | null;
  after: string | null;
}
export interface SourceComparison {
  base: SourceClosure;
  target: SourceClosure;
  changes: SourceChange[];
}

/** Compare the same selectors at two exact revisions; deleted required files fail. */
export function compareSourceClosures(
  request: Omit<SourceClosureRequest, 'revision'> & {
    baseRevision: string;
    targetRevision: string;
  },
): SourceComparison {
  const { baseRevision, targetRevision, ...selection } = request;
  const base = calculateSourceClosure({ ...selection, revision: baseRevision });
  const target = calculateSourceClosure({
    ...selection,
    revision: targetRevision,
  });
  const before = new Map(
    base.manifest.map((entry) => [entry.path, entry.sha256]),
  );
  const after = new Map(
    target.manifest.map((entry) => [entry.path, entry.sha256]),
  );
  const paths = [...new Set([...before.keys(), ...after.keys()])].sort(compare);
  const changes = paths.flatMap((path) => {
    const oldDigest = before.get(path) ?? null;
    const newDigest = after.get(path) ?? null;
    return oldDigest === newDigest
      ? []
      : [{ path, before: oldDigest, after: newDigest }];
  });
  return { base, target, changes };
}

export interface CarryForwardSourceCheck {
  carry: CarryForward;
  record: Coverage;
  decisions: ReviewDecision[];
  comparison: SourceComparison;
}

/**
 * Check source-bound review prerequisites, never grant publication eligibility.
 * The wire contract cannot machine-prove manifest completeness or that cited
 * evidence actually assesses the diff, metadata and target applicability.
 */
export function validateCarryForwardSource(options: CarryForwardSourceCheck): {
  status: 'blocked';
  reason: string;
} {
  const { carry, record, decisions, comparison } = options;
  const { id, ...content } = carry;
  if (
    fingerprint(content) !== id ||
    carry.recordId !== record.id ||
    coverageFingerprint(record) !== record.scopeFingerprint
  )
    throw new Error('Carry-forward or coverage identity does not match');
  if (
    comparison.base.revision !== record.sourceRevision ||
    comparison.target.revision !== carry.targetSourceRevision ||
    sourceManifestFingerprint(comparison.base.manifest) !==
      record.closureFingerprint ||
    sourceManifestFingerprint(comparison.target.manifest) !==
      carry.targetClosureFingerprint ||
    comparison.base.fingerprint !== record.closureFingerprint ||
    comparison.target.fingerprint !== carry.targetClosureFingerprint
  )
    throw new Error(
      'Source comparison does not match the exact record and target',
    );
  const before = new Map(
    comparison.base.manifest.map(({ path, sha256 }) => [path, sha256]),
  );
  const after = new Map(
    comparison.target.manifest.map(({ path, sha256 }) => [path, sha256]),
  );
  const paths = [...new Set([...before.keys(), ...after.keys()])].sort(compare);
  const expectedChanges = paths.flatMap((path) => {
    const oldDigest = before.get(path) ?? null;
    const newDigest = after.get(path) ?? null;
    return oldDigest === newDigest
      ? []
      : [{ path, before: oldDigest, after: newDigest }];
  });
  if (fingerprint(comparison.changes) !== fingerprint(expectedChanges))
    throw new Error('Source comparison changes do not match the manifests');
  if (!carry.rationale.trim() || !carry.author.trim())
    throw new Error('Carry-forward rationale and author are required');
  // Require an explicit no-impact assertion; a reviewer must still establish
  // its meaning and whether it is supported by the cited evidence.
  if (
    (record.sourceRevision !== carry.targetSourceRevision ||
      record.closureFingerprint !== carry.targetClosureFingerprint) &&
    !/\b(?:no[ -]impact|does not affect|does not impact)\b/i.test(
      carry.rationale,
    )
  )
    throw new Error('Changed source requires an explicit no-impact rationale');
  const refs = carry.evidence.filter(
    (ref) =>
      (ref.type === 'git-commit' ||
        ref.type === 'git-blob' ||
        ref.type === 'docs-path') &&
      (ref.kind === 'git-history' || ref.kind === 'documented-source'),
  );
  for (const revision of [record.sourceRevision, carry.targetSourceRevision])
    if (!refs.some((ref) => 'commit' in ref && ref.commit === revision))
      throw new Error(
        `Source comparison evidence missing revision ${revision}`,
      );
  const chain = decisions.filter((event) => event.recordId === `carry:${id}`);
  const byId = new Map<string, ReviewDecision>();
  const successors = new Map<string, ReviewDecision>();
  let root: ReviewDecision | undefined;
  for (const event of chain) {
    const { id: eventId, ...eventContent } = event;
    if (
      fingerprint(eventContent) !== eventId ||
      byId.has(eventId) ||
      event.scopeFingerprint !== id ||
      !event.reviewer.trim() ||
      (event.disposition !== 'accepted' && event.disposition !== 'rejected') ||
      event.reviewer.trim().toLowerCase() ===
        carry.author.trim().toLowerCase() ||
      !/^\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d(?:\.\d{1,9})?Z$/.test(
        event.decidedAt,
      ) ||
      !Number.isFinite(Date.parse(event.decidedAt))
    )
      throw new Error('Invalid or non-independent carry-forward decision');
    byId.set(eventId, event);
    if (event.previousDecision === null) {
      if (root) throw new Error('Multiple carry-forward decision roots');
      root = event;
    } else {
      if (successors.has(event.previousDecision))
        throw new Error('Branched carry-forward decision chain');
      successors.set(event.previousDecision, event);
    }
  }
  if (!root) throw new Error('Carry-forward lacks independent review');
  let current = root;
  let count = 1;
  while (successors.has(current.id)) {
    const next = successors.get(current.id)!;
    if (
      Date.parse(next.decidedAt) < Date.parse(current.decidedAt) ||
      ++count > chain.length
    )
      throw new Error('Invalid carry-forward decision chronology');
    current = next;
  }
  if (count !== chain.length || current.disposition !== 'accepted')
    throw new Error(
      'Carry-forward decision chain is incomplete or not accepted',
    );
  return {
    status: 'blocked',
    reason:
      'Independent source-closure completeness and evidence of the actual comparison, target applicability and release provenance require trusted verification; hashes and review events alone do not establish them.',
  };
}

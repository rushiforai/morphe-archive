import { createHash } from 'node:crypto';
import { readFileSync } from 'node:fs';
import { canonicalJson } from './canonical';
import { loadDataset } from './dataset';
import type { Dataset } from './dataset';
import { versionSlug } from './ids';
import { parseMetadata } from './inventory';
import type { MetadataInventory } from './inventory';
import type {
  ArtifactIdentity,
  CarryForward,
  Channel,
  Coverage,
  CoverageDocument,
  CoverageLevel,
  Evidence,
  InsightsDocument,
  Observation,
  ObservationsDocument,
  OptionPredicate,
  ReviewDecision,
  Split,
  Verification,
} from './types';

export type ArtifactBinding =
  'variant-bound' | 'documented-only' | 'unresolved' | 'none';
export type TargetBindingStatus = 'variant-bound' | 'version-bound' | 'unbound';
export type CoverageBindingStatus =
  'bound' | 'missing' | 'unaccepted' | 'unbound-source' | 'not-applicable';

export interface BindingDiagnostic {
  code: string;
  message: string;
  remediation: string;
}
export interface TargetCoverageBinding {
  patchId: string;
  status: CoverageBindingStatus;
  recordIds: string[];
  carryForwardIds: string[];
  coverage: CoverageLevel | null;
  verification: Verification | null;
  bundleVersion: string | null;
  optionPredicate: OptionPredicate;
}
export interface TargetBinding {
  packageName: string;
  version: string | null;
  versionCodes: Record<string, number> | null;
  patches: string[];
  observations: {
    document: number;
    accepted: number;
    pending: number;
    rejected: number;
    evidenceVersionBound: boolean;
  };
  artifact: ArtifactBinding;
  versionResearch: {
    status: 'documented' | 'artifact-fields-consistent' | 'unbound';
    evidenceVersionExclusive: boolean;
  };
  variantEvidence: Array<{
    variant: string;
    versionCode: number;
    matched: boolean;
    evidenceVersionExclusive: boolean;
  }>;
  coverage: TargetCoverageBinding[];
  status: TargetBindingStatus;
  diagnostics: BindingDiagnostic[];
}
export interface TargetBindingReport {
  schemaVersion: 1;
  kind: 'insights-target-bindings';
  channel: Channel;
  metadataVersion: string;
  metadataSha256: string;
  metadataDigestKind: 'sha256-bytes';
  datasetDigest: string;
  limitations: string[];
  summary: {
    targets: number;
    bound: number;
    variantBound: number;
    versionBound: number;
    unbound: number;
    evidenceVersionUnbound: number;
    coverageBound: number;
    coverageMissing: number;
    coverageUnaccepted: number;
    coverageUnboundSource: number;
  };
  targets: TargetBinding[];
}

/** These are properties of the evidence and review model, not run-specific
 * caveats: changing them requires a different report kind, not a flag. */
const LIMITATIONS = [
  'Reviewer identity and reviewer attestation are not authenticated; accepted decisions are self-asserted records.',
  'Target status and gates are observation/artifact binding only; coverage is provenance-only, and missing coverage is unknown rather than evidence of absence.',
  'Documented-only binding may include observations whose presence is unknown; it is not artifact or variant verification.',
  'Variant-bound means an accepted artifact identity is metadata-compatible and internally consistent with the declared target; it is self-asserted, not artifact-byte, signer, or split verification.',
  'Version research and per-variant matches describe locally accepted, self-asserted fields only; they do not authenticate artifacts, sources, reviewers, or evidence.',
  'A version-exclusive citation is exclusive only within the local dataset; it does not establish that the citation actually applies to the claimed artifact or variant.',
  'Source closure completeness is unverified; manifests and fingerprints are caller-authored.',
  'The dataset digest is a local digest over loaded canonical documents, not a trusted revision.',
  'This report is diagnostic and does not authorize publication.',
] as const;

const cmp = (a: string, b: string) =>
  Buffer.compare(Buffer.from(a), Buffer.from(b));

function deepFreeze<T>(value: T): T {
  if (value !== null && typeof value === 'object' && !Object.isFrozen(value)) {
    Object.freeze(value);
    for (const child of Object.values(value as Record<string, unknown>))
      deepFreeze(child);
  }
  return value;
}

function copyOptionPredicate(value: OptionPredicate): OptionPredicate {
  return value === null ? null : value.map((selection) => ({ ...selection }));
}

/** Mirrors the observations decision chain: one record may have at most one
 * terminal event; no terminal is pending, and multiple terminals fail closed. */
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
  if (!events.length) return undefined;
  if (terminals.length !== 1)
    throw new Error(`Ambiguous decision chain for ${id}`);
  return terminals[0];
}

function descendsFrom(
  records: Map<string, Observation>,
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

/** Identity rule from inventory.ts; evidence objects that share an identity
 * are conservatively treated as overlapping the same source. */
function evidenceIdentities(evidence: Evidence): string[] {
  switch (evidence.type) {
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
    case 'patch-verification-report-digest':
      // Patch verification is output evidence, not a source citation for an
      // original-app observation; it contributes no version identity here.
      return [];
  }
}

function observationsDocument(
  dataset: Dataset,
  packageName: string,
  version: string | null,
): ObservationsDocument | undefined {
  if (version === null) return undefined;
  let candidate: InsightsDocument | undefined;
  try {
    candidate = dataset.documents.get(
      `apps/${packageName}/${versionSlug(version)}/observations.json`,
    );
  } catch {
    candidate = undefined;
  }
  if (
    candidate?.documentType === 'observations' &&
    candidate.packageName === packageName &&
    candidate.versionName === version
  )
    return candidate;
  for (const document of dataset.documents.values())
    if (
      document.documentType === 'observations' &&
      document.packageName === packageName &&
      document.versionName === version
    )
      return document;
  return undefined;
}

function coverageDocument(
  dataset: Dataset,
  packageName: string,
): CoverageDocument | undefined {
  const document = dataset.documents.get(`apps/${packageName}/coverage.json`);
  if (document?.documentType === 'app-coverage') return document;
  for (const candidate of dataset.documents.values())
    if (
      candidate.documentType === 'app-coverage' &&
      candidate.packageName === packageName
    )
      return candidate;
  return undefined;
}

function acceptedObservations(
  document: ObservationsDocument | undefined,
): ObservationsDocument['observations'] {
  if (!document) return [];
  const records = new Map(
    document.observations.map((observation) => [observation.id, observation]),
  );
  const allAccepted = document.observations.filter(
    (observation) =>
      lastDecision(document.decisions, observation.id)?.disposition ===
      'accepted',
  );
  return allAccepted.filter(
    (observation) =>
      !allAccepted.some(
        (other) =>
          other.id !== observation.id &&
          descendsFrom(records, other.id, observation.id),
      ),
  );
}

function splitSetComplete(splitSet: Split[] | null): boolean {
  if (!splitSet || splitSet.length === 0) return false;
  if (splitSet[0].kind !== 'base' || splitSet[0].name !== null) return false;
  let bases = 0;
  for (const split of splitSet) {
    if (split.kind === 'base') bases++;
    if (split.sha256 === null) return false;
    if (split.kind === 'split' && split.name === null) return false;
  }
  return bases === 1;
}

/** Why an accepted artifact does not establish the declared variant. The order
 * is deterministic and follows the binding prerequisites. */
function artifactFailure(
  artifact: ArtifactIdentity,
  versionCodes: Record<string, number> | null,
  packageName: string,
  versionName: string | null,
): string | null {
  if (
    artifact.packageName !== packageName ||
    artifact.versionName !== versionName
  )
    return 'artifact package or version does not match target';
  if (artifact.unresolved.length)
    return `unresolved identity ${artifact.unresolved.join(', ')}`;
  if (artifact.variant === null) return 'variant label unknown';
  if (artifact.versionCode === null) return 'artifact version code unknown';
  if (versionCodes === null) return 'target declares no variant version codes';
  const matches = Object.values(versionCodes).filter(
    (code) => code === artifact.versionCode,
  ).length;
  if (matches > 1)
    return `version code ${artifact.versionCode} is ambiguous across declared variants`;
  if (!Object.hasOwn(versionCodes, artifact.variant))
    return `variant ${artifact.variant} is not declared`;
  const declared = versionCodes[artifact.variant];
  if (declared !== artifact.versionCode)
    return `version code ${artifact.versionCode} does not match declared ${artifact.variant} code ${declared}`;
  if (!splitSetComplete(artifact.splitSet)) return 'split set incomplete';
  return null;
}

function classifyArtifact(
  accepted: ObservationsDocument['observations'],
  versionCodes: Record<string, number> | null,
  packageName: string,
  versionName: string | null,
  declaredVariants: Set<string>,
): { artifact: ArtifactBinding; failures: string[] } {
  if (!accepted.length) return { artifact: 'none', failures: [] };
  const artifacts = accepted.map((observation) => observation.artifact);
  if (artifacts.every((artifact) => artifact === null))
    return { artifact: 'documented-only', failures: [] };
  const failures: string[] = [];
  for (const observation of accepted) {
    if (!observation.artifact) continue;
    if (
      isOtherDeclaredVariant(
        observation.artifact,
        versionCodes,
        packageName,
        versionName,
        declaredVariants,
      )
    )
      continue;
    const reason = artifactFailure(
      observation.artifact,
      versionCodes,
      packageName,
      versionName,
    );
    if (reason) failures.push(`${observation.id}: ${reason}`);
  }
  if (versionCodes !== null) {
    for (const [variant, code] of Object.entries(versionCodes)) {
      if (
        !accepted.some(
          ({ artifact }) =>
            artifact !== null &&
            artifact.variant === variant &&
            artifact.versionCode === code &&
            artifactFieldsConsistent(artifact, packageName, versionName) &&
            artifactFailure(
              artifact,
              versionCodes,
              packageName,
              versionName,
            ) === null,
        )
      )
        failures.push(`missing complete artifact for ${variant} code ${code}`);
    }
  }
  if (failures.length) return { artifact: 'unresolved', failures };
  return { artifact: 'variant-bound', failures: [] };
}

function artifactFieldsConsistent(
  artifact: ArtifactIdentity,
  packageName: string,
  versionName: string | null,
): boolean {
  return (
    versionName !== null &&
    artifact.packageName === packageName &&
    artifact.versionName === versionName &&
    artifact.versionCode !== null &&
    artifact.artifactDigest !== null &&
    artifact.signerDigest !== null &&
    artifact.unresolved.length === 0 &&
    splitSetComplete(artifact.splitSet)
  );
}

function isOtherDeclaredVariant(
  artifact: ArtifactIdentity,
  versionCodes: Record<string, number> | null,
  packageName: string,
  versionName: string | null,
  declaredVariants: Set<string>,
): boolean {
  return (
    versionCodes !== null &&
    artifact.variant !== null &&
    artifact.versionCode !== null &&
    versionCodes[artifact.variant] !== artifact.versionCode &&
    declaredVariants.has(
      canonicalJson([artifact.variant, artifact.versionCode]),
    ) &&
    artifactFieldsConsistent(artifact, packageName, versionName)
  );
}

function versionResearchStatus(
  accepted: ObservationsDocument['observations'],
  versionCodes: Record<string, number> | null,
  packageName: string,
  versionName: string | null,
  declaredVariants: Set<string>,
): TargetBinding['versionResearch']['status'] {
  if (!accepted.length) return 'unbound';
  const artifacts = accepted.flatMap((entry) =>
    entry.artifact ? [entry.artifact] : [],
  );
  if (!artifacts.length) return 'documented';
  return artifacts.every(
    (artifact) =>
      isOtherDeclaredVariant(
        artifact,
        versionCodes,
        packageName,
        versionName,
        declaredVariants,
      ) ||
      (artifactFieldsConsistent(artifact, packageName, versionName) &&
        (versionCodes === null ||
          artifactFailure(artifact, versionCodes, packageName, versionName) ===
            null)),
  )
    ? 'artifact-fields-consistent'
    : 'unbound';
}

function variantEvidence(
  accepted: ObservationsDocument['observations'],
  versionCodes: Record<string, number> | null,
  packageName: string,
  versionName: string | null,
  versions: Map<string, Set<string>>,
): TargetBinding['variantEvidence'] {
  return Object.entries(versionCodes ?? {})
    .sort(([a], [b]) => cmp(a, b))
    .map(([variant, versionCode]) => {
      let matched = false;
      let evidenceVersionExclusive = false;
      for (const observation of accepted) {
        const { artifact } = observation;
        if (
          artifact !== null &&
          artifact.variant === variant &&
          artifact.versionCode === versionCode &&
          artifactFieldsConsistent(artifact, packageName, versionName) &&
          artifactFailure(artifact, versionCodes, packageName, versionName) ===
            null
        ) {
          matched = true;
          if (
            observationHasExclusiveCitation(observation, packageName, versions)
          ) {
            evidenceVersionExclusive = true;
            break;
          }
        }
      }
      return { variant, versionCode, matched, evidenceVersionExclusive };
    });
}

function evidenceVersionIndex(dataset: Dataset): Map<string, Set<string>> {
  const versions = new Map<string, Set<string>>();
  for (const document of dataset.documents.values()) {
    if (document.documentType !== 'observations') continue;
    for (const observation of document.observations)
      for (const evidence of observation.evidence)
        for (const identity of evidenceIdentities(evidence)) {
          const key = JSON.stringify([document.packageName, identity]);
          const seen = versions.get(key) ?? new Set<string>();
          seen.add(document.versionName);
          versions.set(key, seen);
        }
  }
  return versions;
}

function observationHasExclusiveCitation(
  observation: Observation,
  packageName: string,
  versions: Map<string, Set<string>>,
): boolean {
  return observation.evidence.some((evidence) => {
    const identities = evidenceIdentities(evidence);
    return (
      identities.length > 0 &&
      identities.every(
        (identity) =>
          versions.get(JSON.stringify([packageName, identity]))?.size === 1,
      )
    );
  });
}

function hasExclusiveCitation(
  accepted: ObservationsDocument['observations'],
  packageName: string,
  versions: Map<string, Set<string>>,
): boolean {
  return accepted.some((observation) =>
    observationHasExclusiveCitation(observation, packageName, versions),
  );
}

interface CoverageView {
  document: CoverageDocument;
  selected: Coverage[];
  effective: Coverage[];
  carriesByRecord: Map<string, CarryForward[]>;
}

function coverageView(
  document: CoverageDocument,
  channel: Channel,
  metadataSha256: string,
  inventoryVersion: string,
): CoverageView {
  const records = new Map(document.coverage.map((entry) => [entry.id, entry]));
  const carriesByRecord = new Map<string, CarryForward[]>();
  for (const carry of document.carryForwards) {
    if (carry.targetMetadataSha256 !== metadataSha256) continue;
    if (
      lastDecision(document.decisions, `carry:${carry.id}`)?.disposition !==
      'accepted'
    )
      continue;
    const carries = carriesByRecord.get(carry.recordId) ?? [];
    carries.push(carry);
    carriesByRecord.set(carry.recordId, carries);
  }
  const selected = document.coverage.filter(
    (entry) =>
      entry.channel === channel &&
      lastDecision(document.decisions, entry.id)?.disposition === 'accepted' &&
      ((entry.metadataSha256 === metadataSha256 &&
        entry.bundleVersion === inventoryVersion) ||
        (entry.metadataSha256 !== metadataSha256 &&
          (carriesByRecord.get(entry.id)?.length ?? 0) > 0)),
  );
  const selectedIds = new Set(selected.map((entry) => entry.id));
  const effective = selected.filter((entry) => {
    let next = entry.supersededBy;
    while (next !== null) {
      const successor = records.get(next);
      if (!successor) return false;
      if (selectedIds.has(successor.id)) return false;
      next = successor.supersededBy;
    }
    return true;
  });
  return { document, selected, effective, carriesByRecord };
}

function sourceAccepted(
  document: CoverageDocument,
  revision: string,
  closureFingerprint: string,
): boolean {
  return (
    lastDecision(
      document.sourceDecisions,
      `source:${revision}:${closureFingerprint}`,
    )?.disposition === 'accepted'
  );
}

function bindCoverage(
  view: CoverageView | null,
  target: { packageName: string; version: string | null },
  patchId: string,
  channel: Channel,
  metadataSha256: string,
  inventoryVersion: string,
  diagnostics: BindingDiagnostic[],
): TargetCoverageBinding {
  if (target.version === null)
    return {
      patchId,
      status: 'not-applicable',
      recordIds: [],
      carryForwardIds: [],
      coverage: null,
      verification: null,
      bundleVersion: null,
      optionPredicate: null,
    };
  const targetVersion = target.version;
  const applies = (record: Coverage) =>
    record.appliesToVersions === 'all-declared' ||
    record.appliesToVersions.includes(targetVersion);
  const document = view?.document;
  const patchRecords = document
    ? document.coverage.filter(
        (record) =>
          record.packageName === target.packageName &&
          record.patchId === patchId &&
          record.channel === channel &&
          applies(record),
      )
    : [];
  const carriesFor = (record: Coverage) =>
    view?.carriesByRecord.get(record.id) ?? [];
  const usable = patchRecords.filter(
    (record) =>
      record.metadataSha256 === metadataSha256 ||
      (record.metadataSha256 !== metadataSha256 &&
        carriesFor(record).length > 0),
  );
  if (!usable.length) {
    diagnostics.push({
      code: 'COVERAGE_MISSING',
      message: `Patch ${patchId} has no usable coverage record for channel ${channel} and metadata ${metadataSha256}.`,
      remediation:
        'Add an independently accepted coverage record bound to this exact package, patch, channel, metadata digest, and version applicability.',
    });
    return {
      patchId,
      status: 'missing',
      recordIds: [],
      carryForwardIds: [],
      coverage: null,
      verification: null,
      bundleVersion: null,
      optionPredicate: null,
    };
  }
  const mismatched = usable.filter(
    (record) =>
      record.metadataSha256 === metadataSha256 &&
      record.bundleVersion !== inventoryVersion,
  );
  const effectiveMatches = view
    ? view.effective.filter(
        (record) =>
          record.packageName === target.packageName &&
          record.patchId === patchId &&
          applies(record),
      )
    : [];
  const mismatchDiagnostic = (ids: string[]): BindingDiagnostic => ({
    code: 'COVERAGE_BUNDLE_MISMATCH',
    message: `Patch ${patchId} coverage records have bundleVersion different from metadata version ${inventoryVersion}: ${ids.join(', ')}.`,
    remediation:
      'Record coverage against the exact metadata bundle version or bind the historical record with an accepted carry-forward.',
  });
  if (!effectiveMatches.length) {
    if (mismatched.length) {
      const ids = mismatched.map((record) => record.id).sort(cmp);
      diagnostics.push(mismatchDiagnostic(ids));
      const representative = mismatched[0];
      return {
        patchId,
        status: 'unaccepted',
        recordIds: ids,
        carryForwardIds: [],
        coverage: representative.coverage,
        verification: representative.verification,
        bundleVersion: representative.bundleVersion,
        optionPredicate: copyOptionPredicate(representative.optionPredicate),
      };
    }
    const ids = usable.map((record) => record.id).sort(cmp);
    const representative = usable[0];
    diagnostics.push({
      code: 'COVERAGE_UNACCEPTED',
      message: `Patch ${patchId} has coverage records (${ids.join(', ')}) but none is an accepted effective record.`,
      remediation:
        'Obtain an independent accepted decision for a coverage record bound to this exact input.',
    });
    return {
      patchId,
      status: 'unaccepted',
      recordIds: ids,
      carryForwardIds: [],
      coverage: representative.coverage,
      verification: representative.verification,
      bundleVersion: representative.bundleVersion,
      optionPredicate: copyOptionPredicate(representative.optionPredicate),
    };
  }
  if (mismatched.length)
    diagnostics.push(
      mismatchDiagnostic(mismatched.map((record) => record.id).sort(cmp)),
    );
  const bound: Coverage[] = [];
  const carryForwardIds: string[] = [];
  for (const record of effectiveMatches) {
    if (
      document &&
      record.metadataSha256 === metadataSha256 &&
      record.bundleVersion === inventoryVersion &&
      sourceAccepted(document, record.sourceRevision, record.closureFingerprint)
    ) {
      bound.push(record);
      continue;
    }
    if (record.metadataSha256 !== metadataSha256) {
      const carries = carriesFor(record).filter(
        (carry) =>
          document !== undefined &&
          sourceAccepted(
            document,
            carry.targetSourceRevision,
            carry.targetClosureFingerprint,
          ),
      );
      if (carries.length) {
        bound.push(record);
        carryForwardIds.push(...carries.map((carry) => carry.id));
      }
    }
  }
  if (bound.length) {
    const representative = bound[0];
    return {
      patchId,
      status: 'bound',
      recordIds: bound.map((record) => record.id).sort(cmp),
      carryForwardIds: [...new Set(carryForwardIds)].sort(cmp),
      coverage: representative.coverage,
      verification: representative.verification,
      bundleVersion: representative.bundleVersion,
      optionPredicate: copyOptionPredicate(representative.optionPredicate),
    };
  }
  const acceptedIds = effectiveMatches.map((record) => record.id).sort(cmp);
  const unboundCarries = [
    ...new Set(
      effectiveMatches.flatMap((record) =>
        carriesFor(record).map((carry) => carry.id),
      ),
    ),
  ].sort(cmp);
  const representative = effectiveMatches[0];
  diagnostics.push({
    code: 'COVERAGE_SOURCE_UNBOUND',
    message: `Patch ${patchId} has accepted coverage (${acceptedIds.join(', ')}) without an accepted source binding.`,
    remediation:
      'Obtain an independent accepted decision for the exact source revision and closure fingerprint.',
  });
  return {
    patchId,
    status: 'unbound-source',
    recordIds: acceptedIds,
    carryForwardIds: unboundCarries,
    coverage: representative.coverage,
    verification: representative.verification,
    bundleVersion: representative.bundleVersion,
    optionPredicate: copyOptionPredicate(representative.optionPredicate),
  };
}

function datasetDigest(dataset: Dataset): string {
  const digest = createHash('sha256');
  const documents = [...dataset.documents].sort(([a], [b]) => cmp(a, b));
  for (const [path, document] of documents) {
    const fileSha256 = createHash('sha256')
      .update(canonicalJson(document))
      .digest('hex');
    digest.update(`${path}\0${fileSha256}\n`);
  }
  return digest.digest('hex');
}

/**
 * Bind compiled targets to dataset observations, coverage, and artifacts.
 *
 * `dataset` must be a `loadDataset` result; this function is not a general
 * dataset reader. The CLI is the supported entry point.
 * `metadataSha256` must be the lowercase SHA-256 of the exact metadata bytes.
 * No reviewer identity, source truth, or publication right is claimed.
 */
export function deriveTargetBindings(
  dataset: Dataset,
  inventory: MetadataInventory,
  channel: Channel,
  metadataSha256: string,
): TargetBindingReport {
  if (!/^[0-9a-f]{64}$/.test(metadataSha256))
    throw new Error(
      'metadataSha256 must be the lowercase SHA-256 of the exact metadata bytes',
    );
  const versions = evidenceVersionIndex(dataset);
  const coverageViews = new Map<string, CoverageView | null>();
  const coverageViewFor = (packageName: string): CoverageView | null => {
    const cached = coverageViews.get(packageName);
    if (cached !== undefined) return cached;
    const document = coverageDocument(dataset, packageName);
    const view = document
      ? coverageView(document, channel, metadataSha256, inventory.version)
      : null;
    coverageViews.set(packageName, view);
    return view;
  };
  const declaredVariantsByVersion = new Map<string, Set<string>>();
  for (const target of inventory.targets) {
    const key = canonicalJson([target.packageName, target.version]);
    const declared = declaredVariantsByVersion.get(key) ?? new Set<string>();
    for (const [variant, code] of Object.entries(target.versionCodes ?? {}))
      declared.add(canonicalJson([variant, code]));
    declaredVariantsByVersion.set(key, declared);
  }
  const targets: TargetBinding[] = [];
  for (const target of inventory.targets) {
    const document = observationsDocument(
      dataset,
      target.packageName,
      target.version,
    );
    const accepted = acceptedObservations(document);
    const declaredVariants = declaredVariantsByVersion.get(
      canonicalJson([target.packageName, target.version]),
    )!;
    const pending = document
      ? document.observations.filter(
          (observation) =>
            lastDecision(document.decisions, observation.id) === undefined,
        ).length
      : 0;
    const rejected = document
      ? document.observations.filter(
          (observation) =>
            lastDecision(document.decisions, observation.id)?.disposition ===
            'rejected',
        ).length
      : 0;
    const { artifact, failures } = classifyArtifact(
      accepted,
      target.versionCodes,
      target.packageName,
      target.version,
      declaredVariants,
    );
    const diagnostics: BindingDiagnostic[] = [];
    if (artifact === 'none')
      diagnostics.push({
        code: 'TARGET_NO_ACCEPTED_OBSERVATIONS',
        message:
          target.version === null
            ? `Wildcard target ${target.packageName} has no enumerable version-specific observations.`
            : `Target ${target.packageName} ${target.version} has no accepted observations.`,
        remediation:
          'Record version-specific observations and obtain an independent accepted decision; do not infer support from another version.',
      });
    if (artifact === 'unresolved')
      diagnostics.push({
        code: 'TARGET_ARTIFACT_UNRESOLVED',
        message: `Accepted artifact identities do not bind target ${target.packageName} ${target.version ?? '(wildcard)'}: ${failures.join('; ')}.`,
        remediation:
          'Establish the exact variant label, version code, artifact digest, and complete split set, then obtain independent review.',
      });
    if (artifact === 'documented-only')
      diagnostics.push({
        code: 'TARGET_DOCUMENTED_ONLY',
        message: `Target ${target.packageName} ${target.version ?? '(wildcard)'} is documented-only; no accepted observation establishes an artifact identity.`,
        remediation:
          'Acquire and independently review an original artifact identity to reach variant binding.',
      });
    const evidenceVersionBound = hasExclusiveCitation(
      accepted,
      target.packageName,
      versions,
    );
    if (accepted.length && !evidenceVersionBound)
      diagnostics.push({
        code: 'TARGET_EVIDENCE_NOT_VERSION_EXCLUSIVE',
        message: `Accepted observations for target ${target.packageName} ${target.version ?? '(wildcard)'} lack evidence exclusive to this dataset version.`,
        remediation:
          'Provide and independently review evidence specific to this exact version.',
      });
    const coverageViewForTarget = coverageViewFor(target.packageName);
    const patches = [...target.patchNames].sort(cmp);
    const coverage = patches.map((patchId) =>
      bindCoverage(
        coverageViewForTarget,
        target,
        patchId,
        channel,
        metadataSha256,
        inventory.version,
        diagnostics,
      ),
    );
    const variants = variantEvidence(
      accepted,
      target.versionCodes,
      target.packageName,
      target.version,
      versions,
    );
    const status: TargetBindingStatus =
      artifact === 'variant-bound' &&
      variants.length > 0 &&
      variants.every((entry) => entry.matched)
        ? 'variant-bound'
        : artifact === 'documented-only'
          ? 'version-bound'
          : 'unbound';
    targets.push({
      packageName: target.packageName,
      version: target.version,
      versionCodes: target.versionCodes ? { ...target.versionCodes } : null,
      patches,
      observations: {
        document: document?.observations.length ?? 0,
        accepted: accepted.length,
        pending,
        rejected,
        evidenceVersionBound,
      },
      artifact,
      versionResearch: {
        status: versionResearchStatus(
          accepted,
          target.versionCodes,
          target.packageName,
          target.version,
          declaredVariants,
        ),
        evidenceVersionExclusive: evidenceVersionBound,
      },
      variantEvidence: variants,
      coverage,
      status,
      diagnostics,
    });
  }
  targets.sort(
    (a, b) =>
      cmp(a.packageName, b.packageName) ||
      cmp(canonicalJson(a.version), canonicalJson(b.version)) ||
      cmp(canonicalJson(a.versionCodes), canonicalJson(b.versionCodes)),
  );
  const variantBound = targets.filter(
    (target) => target.status === 'variant-bound',
  ).length;
  const versionBound = targets.filter(
    (target) => target.status === 'version-bound',
  ).length;
  const unbound = targets.length - variantBound - versionBound;
  const evidenceVersionUnbound = targets.filter(
    (target) => !target.observations.evidenceVersionBound,
  ).length;
  const coverageEntries = targets.flatMap((target) => target.coverage);
  const coverageBound = coverageEntries.filter(
    (entry) => entry.status === 'bound',
  ).length;
  const coverageMissing = coverageEntries.filter(
    (entry) => entry.status === 'missing',
  ).length;
  const coverageUnaccepted = coverageEntries.filter(
    (entry) => entry.status === 'unaccepted',
  ).length;
  const coverageUnboundSource = coverageEntries.filter(
    (entry) => entry.status === 'unbound-source',
  ).length;
  const report: TargetBindingReport = {
    schemaVersion: 1,
    kind: 'insights-target-bindings',
    channel,
    metadataVersion: inventory.version,
    metadataSha256,
    metadataDigestKind: 'sha256-bytes',
    datasetDigest: datasetDigest(dataset),
    limitations: [...LIMITATIONS],
    summary: {
      targets: targets.length,
      bound: variantBound + versionBound,
      variantBound,
      versionBound,
      unbound,
      evidenceVersionUnbound,
      coverageBound,
      coverageMissing,
      coverageUnaccepted,
      coverageUnboundSource,
    },
    targets,
  };
  return deepFreeze(report);
}

const usage = `Usage: bun scripts/insights/binding.ts --metadata <path> --dataset <dir> --channel stable|dev [--require-bound] [--require-variant-bound]

  --metadata <path>          Patch metadata JSON to bind (required)
  --dataset <path>           Canonical insights dataset directory (required)
  --channel <stable|dev>     Channel whose coverage records are matched (required)
  --require-bound            Exit nonzero for any unbound target or unaccepted/
                             unbound-source coverage; missing coverage is allowed
  --require-variant-bound    Exit nonzero unless every target is variant-bound
                             with version-exclusive evidence; also applies the
                             --require-bound coverage rules
  --help                     Show this help

The report is a deterministic local diagnostic. It does not authenticate
reviewer identity, source truth, dataset revision, or publication approval.
Consumers must parse the stdout JSON; the exit status is the gate result.
Zero targets fail either requirement flag.
`;

class UsageError extends Error {}

interface Options {
  metadata: string;
  dataset: string;
  channel: Channel;
  requireBound: boolean;
  requireVariantBound: boolean;
}

function parseArgs(args: string[]): Options | null {
  if (args.length === 1 && args[0] === '--help') return null;
  const values = new Map<string, string>();
  const flags = new Set<string>();
  const valued: Record<string, true> = {
    '--metadata': true,
    '--dataset': true,
    '--channel': true,
  };
  const boolean: Record<string, true> = {
    '--require-bound': true,
    '--require-variant-bound': true,
  };
  for (let i = 0; i < args.length; i++) {
    const option = args[i];
    if (valued[option]) {
      const value = args[++i];
      if (!value || value.startsWith('--'))
        throw new UsageError(`Missing value for ${option}`);
      if (values.has(option))
        throw new UsageError(`Duplicate option: ${option}`);
      values.set(option, value);
    } else if (boolean[option]) {
      if (flags.has(option))
        throw new UsageError(`Duplicate option: ${option}`);
      flags.add(option);
    } else throw new UsageError(`Unknown option: ${option}`);
  }
  for (const required of ['--metadata', '--dataset', '--channel'] as const)
    if (!values.has(required))
      throw new UsageError(`Missing required option: ${required}`);
  const channel = values.get('--channel');
  if (channel !== 'stable' && channel !== 'dev')
    throw new UsageError('--channel must be stable or dev');
  return {
    metadata: values.get('--metadata')!,
    dataset: values.get('--dataset')!,
    channel,
    requireBound: flags.has('--require-bound'),
    requireVariantBound: flags.has('--require-variant-bound'),
  };
}

function main(): void {
  let options: Options | null;
  try {
    options = parseArgs(process.argv.slice(2));
  } catch (error) {
    const message = error instanceof Error ? error.message : String(error);
    process.stderr.write(`insights:bind: ${message}\n${usage}`);
    process.exitCode = 2;
    return;
  }
  if (!options) {
    process.stdout.write(usage);
    return;
  }
  let report: TargetBindingReport;
  try {
    const metadataBytes = readFileSync(options.metadata);
    const inventory = parseMetadata(metadataBytes);
    const dataset = loadDataset(options.dataset);
    const metadataSha256 = createHash('sha256')
      .update(metadataBytes)
      .digest('hex');
    report = deriveTargetBindings(
      dataset,
      inventory,
      options.channel,
      metadataSha256,
    );
  } catch (error) {
    const message = error instanceof Error ? error.message : String(error);
    process.stderr.write(`insights:bind: ${message}\n`);
    process.exitCode = 1;
    return;
  }
  process.stdout.write(canonicalJson(report));
  const {
    targets,
    unbound,
    versionBound,
    evidenceVersionUnbound,
    coverageUnaccepted,
    coverageUnboundSource,
  } = report.summary;
  const failures: string[] = [];
  if (options.requireBound || options.requireVariantBound) {
    if (!targets) failures.push('no targets');
    else {
      if (unbound) failures.push(`${unbound} unbound target(s)`);
      if (options.requireVariantBound && versionBound)
        failures.push(`${versionBound} version-bound target(s)`);
      if (options.requireVariantBound && evidenceVersionUnbound)
        failures.push(
          `${evidenceVersionUnbound} target(s) without version-exclusive evidence`,
        );
      if (options.requireVariantBound) {
        const incomplete = report.targets.filter(
          (target) =>
            target.variantEvidence.length === 0 ||
            target.variantEvidence.some(
              (entry) => !entry.matched || !entry.evidenceVersionExclusive,
            ),
        ).length;
        if (incomplete)
          failures.push(
            `${incomplete} target(s) without complete version-exclusive variant evidence`,
          );
      }
      if (coverageUnaccepted)
        failures.push(`${coverageUnaccepted} unaccepted coverage record(s)`);
      if (coverageUnboundSource)
        failures.push(
          `${coverageUnboundSource} coverage record(s) without an accepted source`,
        );
    }
  }
  if (failures.length) {
    process.stderr.write(
      `insights:bind: ${failures.join('; ')} (required binding level unmet)\n`,
    );
    process.exitCode = 1;
  }
}

if (import.meta.main) main();

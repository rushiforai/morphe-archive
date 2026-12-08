// Wire types for insights/schema/contract.schema.json. Structural constraints are
// authoritative in the schema; strings here do not encode patterns or bounds.
export type Category =
  | 'analytics'
  | 'diagnostics'
  | 'advertising'
  | 'attribution'
  | 'identifiers'
  | 'marketing'
  | 'consent'
  | 'integrity'
  | 'other';
export type Presence =
  | 'documented'
  | 'static-detected'
  | 'runtime-observed'
  | 'not-detected-in-scope'
  | 'unknown';
export type CoverageLevel =
  'targeted' | 'partial' | 'not-addressed' | 'unknown';
export type Verification =
  'documented' | 'application-tested' | 'scoped-behavior-tested' | 'unknown';
export type EvidenceKind =
  | 'documented-source'
  | 'git-history'
  | 'artifact-static'
  | 'artifact-dynamic'
  | 'device-observation'
  | 'patch-verification'
  | 'review-decision';
export type Channel = 'stable' | 'dev';
export type Party = 'first-party' | 'third-party' | 'unknown';
export type Ownership = 'provider' | 'first-party';
export interface Alias {
  type: 'provider' | 'implementation';
  value: string;
}
export interface LineRange {
  start: number;
  end: number;
}
export interface GitCommitEvidence {
  type: 'git-commit';
  commit: string;
  kind: EvidenceKind;
  asOf: string;
  note: string;
}
export interface GitBlobEvidence {
  type: 'git-blob' | 'docs-path';
  path: string;
  commit: string;
  lines: LineRange | null;
  kind: EvidenceKind;
  asOf: string;
  note: string;
}
export interface Retention {
  custodian: string;
  accessPolicyRef: GitBlobEvidence;
  retentionPolicyRef: GitBlobEvidence;
  retainedUntil: string | null;
}
export interface OriginalArtifactEvidence {
  type: 'original-artifact-digest';
  digest: string;
  retention: Retention;
  kind: EvidenceKind;
  asOf: string;
  note: string;
}
export interface SanitizedReportEvidence {
  type: 'sanitized-report-digest';
  digest: string;
  inputArtifactDigest: string;
  scope: string;
  retention: Retention;
  kind: EvidenceKind;
  asOf: string;
  note: string;
}
export interface OptionSelection {
  key: string;
  value: boolean | string;
}
export type OptionPredicate = OptionSelection[] | null;
export interface PatchVerificationEvidence {
  type: 'patch-verification-report-digest';
  digest: string;
  inputArtifactDigest: string;
  metadataSha256: string;
  bundleAssetSha256: string;
  packageName: string;
  patchId: string;
  optionPredicate: OptionPredicate;
  outputArtifactDigest: string;
  verification: 'application-tested' | 'scoped-behavior-tested';
  scope: string;
  retention: Retention;
  kind: 'patch-verification';
  asOf: string;
  note: string;
}
export type ObservationEvidence =
  | GitCommitEvidence
  | GitBlobEvidence
  | OriginalArtifactEvidence
  | SanitizedReportEvidence;
export type Evidence = ObservationEvidence | PatchVerificationEvidence;
export interface Split {
  kind: 'base' | 'split';
  name: string | null;
  sha256: string | null;
}
export type SplitSet = Split[] | null;
export interface ArtifactIdentity {
  packageName: string;
  versionName: string;
  versionCode: number | null;
  variant: string | null;
  splitSet: SplitSet;
  artifactDigest: string | null;
  signerDigest: string | null;
  unresolved: string[];
}
export interface ReviewDecision {
  id: string;
  recordId: string;
  scopeFingerprint: string;
  disposition: 'accepted' | 'rejected';
  reviewer: string;
  decidedAt: string;
  previousDecision: string | null;
}
export interface Observation {
  id: string;
  artifact: ArtifactIdentity | null;
  implementationId: string | null;
  category: Category;
  party: Party;
  presence: Presence;
  analysisScope: string;
  confidenceRationale: string;
  toolRevision: string | null;
  catalogRevision: string | null;
  observedAt: string | null;
  recordedAt: string;
  author: string;
  evidence: ObservationEvidence[];
  supersedes: string[];
  scopeFingerprint: string;
}
export interface ManifestEntry {
  path: string;
  sha256: string;
}
export interface SourceBinding {
  sourceRevision: string;
  closureManifest: ManifestEntry[];
  closureFingerprint: string;
  author: string;
}
export interface ReleaseBinding {
  channel: Channel;
  bundleVersion: string;
  sourceRevision: string;
  sourceTree: string;
  generatedRevision: string;
  metadataSha256: string;
  assetName: string;
  assetSha256: string;
  releaseTag: string;
  provenanceRef: Evidence;
}
export interface PublicationBinding {
  datasetRevision: string;
  release: ReleaseBinding;
  exportSha256: string;
}
export interface Coverage {
  id: string;
  packageName: string;
  patchId: string;
  metadataSha256: string;
  bundleVersion: string;
  channel: Channel;
  sourceRevision: string;
  closureFingerprint: string;
  optionPredicate: OptionPredicate;
  appliesToVersions: 'all-declared' | string[];
  coverage: CoverageLevel;
  targetedCategories: Category[];
  verification: Verification;
  scopeNote: string;
  mitigationClaimScope: string;
  evidence: Evidence[];
  historicalAliases: string[];
  author: string;
  scopeFingerprint: string;
  predecessor: string | null;
  supersededBy: string | null;
  promotedFrom: string | null;
}
export interface CarryForward {
  id: string;
  recordId: string;
  targetMetadataSha256: string;
  targetSourceRevision: string;
  targetClosureFingerprint: string;
  evidence: Evidence[];
  rationale: string;
  author: string;
}
export interface CorporateRelationship {
  with: string;
  kind:
    | 'parent'
    | 'subsidiary'
    | 'acquired-by'
    | 'acquired'
    | 'affiliate'
    | 'other';
  evidenceRef: ObservationEvidence;
  asOf: string;
}
export interface Provider {
  id: string;
  name: string;
  officialLinks: string[];
  aliases: Alias[];
  corporateRelationships: CorporateRelationship[];
}
export type Implementation = {
  id: string;
  category: Category;
  description: string;
  aliases: Alias[];
  signatureDigests: string[];
} & (
  | { providerId: string; ownership: 'provider' }
  | { providerId: null; ownership: 'first-party' }
);
export interface TaxonomyEntry {
  value: string;
  description: string;
}
export interface ProviderRegistry {
  documentType: 'provider-registry';
  schemaVersion: 1;
  providers: Provider[];
}
export interface ImplementationRegistry {
  documentType: 'implementation-registry';
  schemaVersion: 1;
  implementations: Implementation[];
}
export interface Taxonomy {
  documentType: 'taxonomy';
  schemaVersion: 1;
  categories: TaxonomyEntry[];
  presence: TaxonomyEntry[];
  coverage: TaxonomyEntry[];
  verification: TaxonomyEntry[];
  evidenceKinds: TaxonomyEntry[];
}
export interface ObservationsDocument {
  documentType: 'observations';
  schemaVersion: 1;
  packageName: string;
  versionName: string;
  versionCode: number | null;
  observations: Observation[];
  decisions: ReviewDecision[];
}
export interface CoverageDocument {
  documentType: 'app-coverage';
  schemaVersion: 1;
  packageName: string;
  sourceBindings: SourceBinding[];
  sourceDecisions: ReviewDecision[];
  releaseBindings: ReleaseBinding[];
  coverage: Coverage[];
  carryForwards: CarryForward[];
  decisions: ReviewDecision[];
}
export type CandidateEvidence = (GitCommitEvidence | GitBlobEvidence) & {
  kind: 'documented-source' | 'git-history';
};
export interface CoverageCandidate {
  id: string;
  packageName: string;
  targetVersion: string;
  patchId: string;
  optionPredicate: OptionPredicate;
  category: Category;
  coverage: CoverageLevel;
  verification: 'documented' | 'unknown';
  scopeNote: string;
  evidence: CandidateEvidence[];
  author: string;
  recordedAt: string;
  bundleVersion: string | null;
  channel: Channel | null;
  metadataSha256: string | null;
  sourceRevision: string | null;
  closureFingerprint: string | null;
  supersedes: string[];
}
export interface CoverageCandidatesDocument {
  documentType: 'coverage-candidates';
  schemaVersion: 1;
  packageName: string;
  candidates: CoverageCandidate[];
}
export type InsightsDocument =
  | ProviderRegistry
  | ImplementationRegistry
  | Taxonomy
  | ObservationsDocument
  | CoverageDocument
  | CoverageCandidatesDocument;

import { createHash } from 'node:crypto';
import { canonicalJson } from './canonical';
import type { Dataset } from './dataset';
import type { MetadataInventory } from './inventory';
import type { Channel } from './types';
import { checkCoverageInputs } from './dataset';
import { parseMetadata } from './inventory';
import { validateDocument } from './validate';
import type {
  Coverage,
  Observation,
  ReleaseBinding,
  ReviewDecision,
} from './types';

const compareUtf8 = (a: string, b: string): number =>
  Buffer.compare(Buffer.from(a, 'utf8'), Buffer.from(b, 'utf8'));

/** Quote every cell and reject spreadsheet formulas rather than changing data. */
function csvCell(value: string): string {
  if (
    /^[\p{White_Space}\p{Cc}\p{Cf}]*[=+\-@]/u.test(value.normalize('NFKC')) ||
    /^[\p{Cc}\p{Cf}]/u.test(value)
  )
    throw new Error('Cannot export a spreadsheet formula as CSV');
  return `"${value.replaceAll('"', '""')}"`;
}

/**
 * Produce a non-publishable metadata inventory, not a release or research view.
 * This interface has neither the exact metadata bytes nor a trusted published
 * asset/attestation and protected dataset revision. In particular, local review
 * events and release-shaped records cannot establish publication provenance.
 * Consequently no observations, coverage, candidates, evidence or review text are
 * exported, including when a caller supplies apparently accepted records.
 */
export function generatePublicExport(
  _dataset: Dataset,
  inventory: MetadataInventory,
  channel: Channel,
): { json: string; csv: string; sha256: string } {
  if (channel !== 'stable' && channel !== 'dev')
    throw new Error('Invalid insights export channel');

  // Rows represent metadata target entries, not reviewed or verified claims.
  // Retain null versions and ABI maps: neither implies an exact version.
  const targets = inventory.targets.map((target) => ({
    packageName: target.packageName,
    version: target.version,
    versionCodes:
      target.versionCodes === null
        ? null
        : Object.fromEntries(
            Object.entries(target.versionCodes).sort(([a], [b]) =>
              compareUtf8(a, b),
            ),
          ),
    patchCount: target.patchNames.length,
  }));
  targets.sort(
    (a, b) =>
      compareUtf8(a.packageName, b.packageName) ||
      compareUtf8(
        a.version === null ? '' : a.version,
        b.version === null ? '' : b.version,
      ) ||
      compareUtf8(canonicalJson(a), canonicalJson(b)),
  );

  const denominators = {
    targetEntries: targets.length,
    packages: new Set(targets.map((target) => target.packageName)).size,
    wildcardVersionEntries: targets.filter((target) => target.version === null)
      .length,
    universalPatchEntries: inventory.universalPatchNames.length,
    internalPatchEntries: inventory.internalPatchNames.length,
  };

  const json = canonicalJson({
    schemaVersion: 1,
    kind: 'metadata-inventory-only',
    channel,
    metadataVersion: inventory.version,
    publicationEligible: false,
    researchClaims: 'withheld-unverified-publication-provenance',
    denominators,
    targets,
  });

  const header = [
    'schemaVersion',
    'kind',
    'channel',
    'metadataVersion',
    'rowType',
    'publicationEligible',
    'researchClaims',
    'denominatorsJson',
    'packageName',
    'version',
    'versionIsWildcard',
    'versionCodesJson',
    'patchCount',
  ];
  const rows = targets.map((target) => [
    '1',
    'metadata-inventory-only',
    channel,
    inventory.version,
    'target',
    'false',
    'withheld-unverified-publication-provenance',
    JSON.stringify(denominators),
    target.packageName,
    target.version ?? '',
    String(target.version === null),
    target.versionCodes === null ? 'null' : JSON.stringify(target.versionCodes),
    String(target.patchCount),
  ]);
  const summary = [
    '1',
    'metadata-inventory-only',
    channel,
    inventory.version,
    'summary',
    'false',
    'withheld-unverified-publication-provenance',
    JSON.stringify(denominators),
    '',
    '',
    '',
    '',
    '',
  ];
  const csv =
    [header, summary, ...rows]
      .map((row) => row.map(csvCell).join(','))
      .join('\n') + '\n';
  const sha256 = createHash('sha256').update(json, 'utf8').digest('hex');
  return { json, csv, sha256 };
}

export interface ReleaseExportBinding {
  metadataBytes: Uint8Array;
  channel: Channel;
  datasetRevision: string;
  release: ReleaseBinding;
  /** Exact historical metadata bytes, keyed by SHA-256, for accepted carry-forwards. */
  historicalMetadata?: ReadonlyMap<string, Uint8Array>;
}

function accepted(decisions: ReviewDecision[], id: string): boolean {
  const events = decisions.filter((event) => event.recordId === id);
  const previous = new Set(events.map((event) => event.previousDecision));
  const terminals = events.filter((event) => !previous.has(event.id));
  if (events.length && terminals.length !== 1)
    throw new Error(`Ambiguous decision chain for ${id}`);
  return terminals[0]?.disposition === 'accepted';
}

function descendants(
  records: Map<string, Observation>,
  id: string,
): Set<string> {
  const result = new Set<string>();
  const pending = [...records.get(id)!.supersedes];
  while (pending.length) {
    const ancestor = pending.pop()!;
    if (result.has(ancestor)) continue;
    result.add(ancestor);
    pending.push(...records.get(ancestor)!.supersedes);
  }
  return result;
}

/**
 * Derive a locally validated, non-publishable projection for a caller-selected pair.
 * Neither the supplied revisions/manifest nor local decisions authenticate an
 * asset, attestation, protected dataset revision, or evidence. This result is
 * always non-publishable until an independent trusted publication boundary
 * verifies those facts and performs a complete redaction review.
 */
export function generateReleaseExport(
  dataset: Dataset,
  binding: ReleaseExportBinding,
): {
  json: string;
  csv: string;
  jsonSha256: string;
  csvSha256: string;
  publicationEligible: false;
} {
  const { metadataBytes, channel, datasetRevision, release } = binding;
  if (
    (channel !== 'stable' && channel !== 'dev') ||
    release.channel !== channel
  )
    throw new Error('Release export channel mismatch');
  if (!/^[0-9a-f]{40}(?![\s\S])/.test(datasetRevision))
    throw new Error('Release export requires a full dataset revision');
  // Reuse the document contract for the entire caller-supplied release object,
  // including provenance shape and forbidden evidence, without trusting it.
  validateDocument({
    documentType: 'app-coverage',
    schemaVersion: 1,
    packageName: 'export.invalid',
    sourceBindings: [],
    sourceDecisions: [],
    releaseBindings: [release],
    coverage: [],
    carryForwards: [],
    decisions: [],
  });
  const metadataSha256 = createHash('sha256')
    .update(metadataBytes)
    .digest('hex');
  const inventory = parseMetadata(metadataBytes);
  if (
    release.metadataSha256 !== metadataSha256 ||
    release.bundleVersion !== inventory.version
  )
    throw new Error('Release export metadata binding mismatch');
  const versionPattern =
    channel === 'stable'
      ? /^(?:0|[1-9]\d*)\.(?:0|[1-9]\d*)\.(?:0|[1-9]\d*)(?:\+[0-9A-Za-z-]+(?:\.[0-9A-Za-z-]+)*)?(?![\s\S])/
      : /^(?:0|[1-9]\d*)\.(?:0|[1-9]\d*)\.(?:0|[1-9]\d*)-dev\.(?:0|[1-9]\d*)(?:\+[0-9A-Za-z-]+(?:\.[0-9A-Za-z-]+)*)?(?![\s\S])/;
  if (!versionPattern.test(release.bundleVersion))
    throw new Error('Release export version/channel mismatch');

  const targetsByVersion = new Map<string, typeof inventory.targets>();
  for (const target of inventory.targets) {
    if (target.version === null) continue;
    const key = JSON.stringify([target.packageName, target.version]);
    const targets = targetsByVersion.get(key) ?? [];
    targets.push(target);
    targetsByVersion.set(key, targets);
  }
  const implementationIds = new Set(
    dataset.implementations.implementations.map((entry) => entry.id),
  );
  const observations: Array<{
    id: string;
    packageName: string;
    versionSha256: string;
    versionCode: number | null;
    declaredTargets: Array<{
      versionCodes: Record<string, number> | null;
      patchIdSha256: string[];
      applicability:
        | 'unrestricted-version-code'
        | 'version-code-mismatch'
        | 'variant-unresolved';
    }>;
    artifact: null | {
      versionCode: number | null;
      variantSha256: string | null;
      splitSet: null | Array<{
        kind: 'base' | 'split';
        nameSha256: string | null;
        sha256: string | null;
      }>;
      artifactDigest: string | null;
      signerDigest: string | null;
      unresolved: string[];
    };
    implementationId: string | null;
    category: Observation['category'];
    party: Observation['party'];
    presence: Observation['presence'];
    analysisScope: 'withheld-unreviewed';
  }> = [];
  const coverage: Array<{
    id: string;
    packageName: string;
    patchIdSha256: string;
    optionPredicateSha256: string | null;
    appliesToVersionSha256: string[];
    coverage: Coverage['coverage'];
    targetedCategories: Coverage['targetedCategories'];
    verification: Coverage['verification'];
    scope: 'withheld-unreviewed';
    carryForwardId: string | null;
  }> = [];
  const textDigest = (value: string): string =>
    createHash('sha256').update(value, 'utf8').digest('hex');

  for (const doc of dataset.documents.values()) {
    validateDocument(doc);
    if (doc.documentType === 'observations') {
      const records = new Map(
        doc.observations.map((entry) => [entry.id, entry]),
      );
      const reviewed = doc.observations.filter((entry) =>
        accepted(doc.decisions, entry.id),
      );
      const ancestors = new Map(
        reviewed.map((entry) => [entry.id, descendants(records, entry.id)]),
      );
      const effective = reviewed.filter(
        (entry) =>
          !reviewed.some((other) => ancestors.get(other.id)!.has(entry.id)),
      );
      for (const entry of reviewed) {
        const terminals = effective.filter((other) =>
          ancestors.get(other.id)!.has(entry.id),
        );
        if (terminals.length > 1)
          throw new Error(
            `${entry.id}: conflicting accepted observation corrections`,
          );
      }
      const declaredTargets = targetsByVersion.get(
        JSON.stringify([doc.packageName, doc.versionName]),
      );
      if (!declaredTargets) continue;
      for (const entry of effective) {
        if (
          entry.implementationId !== null &&
          !implementationIds.has(entry.implementationId)
        )
          throw new Error(`${entry.id}: unknown implementation`);
        observations.push({
          id: entry.id,
          packageName: doc.packageName,
          versionSha256: textDigest(doc.versionName),
          versionCode: doc.versionCode,
          declaredTargets: declaredTargets.map((target) => ({
            versionCodes: target.versionCodes,
            patchIdSha256: target.patchNames.map(textDigest).sort(compareUtf8),
            // A matching code does not establish the artifact's ABI.
            applicability:
              target.versionCodes === null
                ? 'unrestricted-version-code'
                : doc.versionCode !== null &&
                    !Object.values(target.versionCodes).includes(
                      doc.versionCode,
                    )
                  ? 'version-code-mismatch'
                  : 'variant-unresolved',
          })),
          artifact:
            entry.artifact === null
              ? null
              : {
                  versionCode: entry.artifact.versionCode,
                  variantSha256:
                    entry.artifact.variant === null
                      ? null
                      : textDigest(entry.artifact.variant),
                  splitSet:
                    entry.artifact.splitSet === null
                      ? null
                      : entry.artifact.splitSet.map((split) => ({
                          kind: split.kind,
                          nameSha256:
                            split.name === null ? null : textDigest(split.name),
                          sha256: split.sha256,
                        })),
                  artifactDigest: entry.artifact.artifactDigest,
                  signerDigest: entry.artifact.signerDigest,
                  unresolved: entry.artifact.unresolved,
                },
          implementationId: entry.implementationId,
          category: entry.category,
          party: entry.party,
          presence: entry.presence,
          analysisScope: 'withheld-unreviewed',
        });
      }
    } else if (doc.documentType === 'app-coverage') {
      const records = new Map(doc.coverage.map((entry) => [entry.id, entry]));
      const reviewed = doc.coverage.filter(
        (entry) =>
          entry.channel === channel && accepted(doc.decisions, entry.id),
      );
      const selected = reviewed.filter(
        (entry) =>
          entry.metadataSha256 === metadataSha256 ||
          doc.carryForwards.some(
            (carry) =>
              carry.recordId === entry.id &&
              carry.targetMetadataSha256 === metadataSha256 &&
              accepted(doc.decisions, `carry:${carry.id}`),
          ),
      );
      const selectedIds = new Set(selected.map((entry) => entry.id));
      const effective = selected.filter((entry) => {
        let next = entry.supersededBy;
        while (next !== null) {
          const successor = records.get(next)!;
          if (selectedIds.has(successor.id)) return false;
          next = successor.supersededBy;
        }
        return true;
      });
      const sourceAccepted = (revision: string, fingerprint: string) =>
        doc.sourceBindings.filter(
          (entry) =>
            entry.sourceRevision === revision &&
            entry.closureFingerprint === fingerprint,
        ).length === 1 &&
        accepted(doc.sourceDecisions, `source:${revision}:${fingerprint}`);
      const versionsFor = (record: Coverage, bytes: Uint8Array): string[] => {
        const parsed = parseMetadata(bytes);
        const matches = parsed.targets.filter(
          (target) =>
            target.packageName === record.packageName &&
            target.patchNames.includes(record.patchId),
        );
        if (
          !matches.length ||
          matches.some((target) => target.version === null)
        )
          throw new Error(
            `${record.id}: exact declared target versions are required`,
          );
        const versions = [
          ...new Set(matches.map((target) => target.version!)),
        ].sort(compareUtf8);
        return record.appliesToVersions === 'all-declared'
          ? versions
          : record.appliesToVersions;
      };
      const append = (
        record: Coverage,
        carryForwardId: string | null,
        versions: string[],
        sourceRevision: string,
        closureFingerprint: string,
      ) => {
        if (!sourceAccepted(sourceRevision, closureFingerprint))
          throw new Error(`${record.id}: missing or unaccepted source binding`);
        const selected: Coverage = {
          ...record,
          metadataSha256,
          bundleVersion: inventory.version,
          sourceRevision,
          closureFingerprint,
          appliesToVersions: versions,
        };
        if (!versions.length)
          throw new Error(`${record.id}: no exact target versions`);
        for (const targetVersion of versions)
          checkCoverageInputs(selected, {
            metadataBytes,
            sourceRevision,
            closureFingerprint,
            targetVersion,
          });
        coverage.push({
          id: record.id,
          packageName: record.packageName,
          patchIdSha256: textDigest(record.patchId),
          optionPredicateSha256:
            record.optionPredicate === null
              ? null
              : textDigest(canonicalJson(record.optionPredicate)),
          appliesToVersionSha256: versions.map(textDigest).sort(compareUtf8),
          coverage: record.coverage,
          targetedCategories: record.targetedCategories,
          verification: record.verification,
          scope: 'withheld-unreviewed',
          carryForwardId,
        });
      };
      for (const record of effective) {
        if (!sourceAccepted(record.sourceRevision, record.closureFingerprint))
          throw new Error(`${record.id}: missing or unaccepted source binding`);
        const matchingCarries = doc.carryForwards.filter(
          (entry) =>
            entry.recordId === record.id &&
            entry.targetMetadataSha256 === metadataSha256 &&
            accepted(doc.decisions, `carry:${entry.id}`),
        );
        if (
          matchingCarries.length > 1 ||
          (matchingCarries.length > 0 &&
            record.metadataSha256 === metadataSha256)
        )
          throw new Error(`${record.id}: ambiguous release projection`);
        if (record.metadataSha256 === metadataSha256) {
          if (
            record.bundleVersion !== release.bundleVersion ||
            record.sourceRevision !== release.sourceRevision ||
            !doc.releaseBindings.some(
              (entry) => canonicalJson(entry) === canonicalJson(release),
            )
          )
            throw new Error(`${record.id}: release binding mismatch`);
          append(
            record,
            null,
            versionsFor(record, metadataBytes),
            record.sourceRevision,
            record.closureFingerprint,
          );
        }
        for (const carry of matchingCarries) {
          // This API cannot supply the selected-source comparison and target-bound
          // no-impact proof; local review acceptance cannot substitute for them.
          throw new Error(
            `${record.id}: carry-forward ${carry.id} requires an exact source comparison and target-bound no-impact proof`,
          );
        }
      }
    }
  }
  observations.sort(
    (a, b) =>
      compareUtf8(a.packageName, b.packageName) ||
      compareUtf8(a.versionSha256, b.versionSha256) ||
      compareUtf8(a.id, b.id),
  );
  coverage.sort(
    (a, b) =>
      compareUtf8(a.packageName, b.packageName) ||
      compareUtf8(a.patchIdSha256, b.patchIdSha256) ||
      compareUtf8(a.id, b.id) ||
      compareUtf8(a.carryForwardId ?? '', b.carryForwardId ?? ''),
  );
  const denominators = {
    metadataTargetEntries: inventory.targets.length,
    metadataPackages: new Set(
      inventory.targets.map((target) => target.packageName),
    ).size,
    wildcardVersionEntries: inventory.targets.filter(
      (target) => target.version === null,
    ).length,
    observationClaims: observations.length,
    coverageClaims: coverage.length,
  };
  const releaseIdentity = {
    sourceRevision: release.sourceRevision,
    sourceTree: release.sourceTree,
    generatedRevision: release.generatedRevision,
    assetSha256: release.assetSha256,
  };
  const releaseManifestSha256 = textDigest(canonicalJson(release));
  const common = {
    schemaVersion: 1,
    kind: 'locally-reviewed-release-projection',
    channel,
    metadataVersion: inventory.version,
    metadataSha256,
    datasetRevision,
    releaseIdentity,
    releaseManifestSha256,
    publicationEligible: false,
    authentication: 'caller-supplied-unverified',
    denominators,
  };
  const json = canonicalJson({ ...common, observations, coverage });
  // JSON payload cells preserve nulls and structured claim fields.
  const csvRows = [
    [
      'schemaVersion',
      'kind',
      'channel',
      'metadataVersion',
      'metadataSha256',
      'datasetRevision',
      'releaseIdentityJson',
      'releaseManifestSha256',
      'publicationEligible',
      'authentication',
      'denominatorsJson',
      'rowType',
      'claimJson',
    ],
    ...[
      ['summary', ''],
      ...observations.map((row) => ['observation', canonicalJson(row)]),
      ...coverage.map((row) => ['coverage', canonicalJson(row)]),
    ].map(([type, claim]) => [
      '1',
      common.kind,
      channel,
      inventory.version,
      metadataSha256,
      datasetRevision,
      canonicalJson(releaseIdentity),
      releaseManifestSha256,
      'false',
      common.authentication,
      canonicalJson(denominators),
      type,
      claim,
    ]),
  ];
  const csv =
    csvRows.map((row) => row.map(csvCell).join(',')).join('\n') + '\n';
  return {
    json,
    csv,
    jsonSha256: createHash('sha256').update(json, 'utf8').digest('hex'),
    csvSha256: createHash('sha256').update(csv, 'utf8').digest('hex'),
    publicationEligible: false,
  };
}

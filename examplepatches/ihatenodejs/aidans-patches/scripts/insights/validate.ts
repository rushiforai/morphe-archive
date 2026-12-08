import { createHash } from 'node:crypto';
import { readFileSync } from 'node:fs';
import { isIP } from 'node:net';
import Ajv2020 from 'ajv/dist/2020.js';
import addFormats from 'ajv-formats';
import { canonicalJson, fingerprint } from './canonical';
import { packageSlug, versionSlug } from './ids';
import type {
  ArtifactIdentity,
  Evidence,
  InsightsDocument,
  OptionPredicate,
  ReviewDecision,
} from './types';

const schemaBytes = readFileSync(
  new URL('../../insights/schema/contract.schema.json', import.meta.url),
);
export const VALIDATE_DOCUMENT_SCHEMA_SHA256 = createHash('sha256')
  .update(schemaBytes)
  .digest('hex');
const schema = JSON.parse(schemaBytes.toString('utf8'));
const ajv = new Ajv2020({
  allErrors: true,
  strict: false,
  useDefaults: false,
  coerceTypes: false,
  removeAdditional: false,
  validateFormats: true,
});
addFormats(ajv);
const validate = ajv.compile(schema);
const compare = (a: string, b: string): number =>
  Buffer.compare(Buffer.from(a), Buffer.from(b));

function fail(message: string): never {
  throw new Error(`Invalid insights document: ${message}`);
}

function privateIpv4(bytes: number[]): boolean {
  return (
    bytes[0] === 0 ||
    bytes[0] === 10 ||
    bytes[0] === 127 ||
    (bytes[0] === 169 && bytes[1] === 254) ||
    (bytes[0] === 172 && bytes[1] >= 16 && bytes[1] <= 31) ||
    (bytes[0] === 192 && bytes[1] === 168)
  );
}

function validateOfficialLink(link: string, providerId: string): void {
  let url: URL;
  try {
    url = new URL(link);
  } catch {
    fail(`${providerId}: invalid official link`);
  }
  if (
    url.protocol !== 'https:' ||
    url.username ||
    url.password ||
    sensitiveText.test(link)
  )
    fail(`${providerId}: unsafe official link`);
  for (const [key, value] of url.searchParams) {
    if (
      value &&
      /^(?:password|passwd|token|secret|api[_-]?key|access[_-]?token|client[_-]?secret)$/i.test(
        key,
      )
    )
      fail(`${providerId}: official link contains credentials`);
  }
  const host = url.hostname
    .replace(/^\[|\]$/g, '')
    .replace(/\.$/, '')
    .toLowerCase();
  if (host === 'localhost' || host.endsWith('.localhost'))
    fail(`${providerId}: local official link`);
  const version = isIP(host);
  if (version === 4 && privateIpv4(host.split('.').map(Number)))
    fail(`${providerId}: private official link`);
  if (version === 6) {
    const halves = host.split('::');
    const left = halves[0] ? halves[0].split(':') : [];
    const right = halves[1] ? halves[1].split(':') : [];
    const words = (
      halves.length === 1
        ? left
        : [
            ...left,
            ...Array(8 - left.length - right.length).fill('0'),
            ...right,
          ]
    ).map((part) => parseInt(part, 16));
    const local =
      words.every((word) => word === 0) ||
      (words.slice(0, 7).every((word) => word === 0) && words[7] === 1) ||
      (words[0] & 0xfe00) === 0xfc00 ||
      (words[0] & 0xffc0) === 0xfe80 ||
      (words[0] & 0xffc0) === 0xfec0;
    const embeddedV4 =
      words.slice(0, 5).every((word) => word === 0) &&
      (words[5] === 0 || words[5] === 0xffff);
    const bytes = [
      words[6] >> 8,
      words[6] & 255,
      words[7] >> 8,
      words[7] & 255,
    ];
    if (local || (embeddedV4 && privateIpv4(bytes)))
      fail(`${providerId}: private official link`);
  }
}

function compareTimestamp(a: string, b: string): number {
  const seconds = compare(a.slice(0, 19), b.slice(0, 19));
  if (seconds) return seconds;
  const left = a.slice(19, -1).replace(/^\./, '').replace(/0+$/, '');
  const right = b.slice(19, -1).replace(/^\./, '').replace(/0+$/, '');
  return compare(
    left.padEnd(Math.max(left.length, right.length), '0'),
    right.padEnd(Math.max(left.length, right.length), '0'),
  );
}

function validSequenceId(id: string, prefix: string): boolean {
  if (!id.startsWith(prefix)) return false;
  const sequence = id.slice(prefix.length);
  if (!/^[0-9]{3,}(?![\s\S])/.test(sequence)) return false;
  return sequence === (sequence.replace(/^0+/, '') || '0').padStart(3, '0');
}

function orderedEvents<T extends { id: string }>(
  items: T[],
  time: (item: T) => string,
  context: string,
): void {
  for (let i = 1; i < items.length; i++) {
    const order = compareTimestamp(time(items[i - 1]), time(items[i]));
    if (order > 0 || (order === 0 && compare(items[i - 1].id, items[i].id) > 0))
      fail(`${context}: events are not in chronological order`);
  }
}

function predicate(value: OptionPredicate, context: string): void {
  if (value === null) return;
  for (let i = 1; i < value.length; i++) {
    if (compare(value[i - 1].key, value[i].key) >= 0)
      fail(`${context}: option keys must be unique and sorted`);
  }
}

function evidence(value: Evidence, context: string): void {
  const compatible: Record<Evidence['type'], string[]> = {
    'git-commit': ['documented-source', 'git-history', 'review-decision'],
    'git-blob': ['documented-source', 'git-history', 'review-decision'],
    'docs-path': ['documented-source', 'git-history', 'review-decision'],
    'original-artifact-digest': ['artifact-static'],
    'sanitized-report-digest': [
      'artifact-static',
      'artifact-dynamic',
      'device-observation',
    ],
    'patch-verification-report-digest': ['patch-verification'],
  };
  if (!compatible[value.type].includes(value.kind))
    fail(
      `${context}: incompatible evidence type ${value.type} and kind ${value.kind}`,
    );
  if (
    (value.type === 'git-blob' || value.type === 'docs-path') &&
    value.lines &&
    value.lines.start > value.lines.end
  )
    fail(`${context}: reversed line range`);
  if (
    (value.type === 'git-blob' || value.type === 'docs-path') &&
    /(?:\bAKIA[0-9A-Z]{16}\b|\bgh[pousr]_[A-Za-z0-9]{20,}\b|\bgithub_pat_[A-Za-z0-9_]{20,}\b)/.test(
      value.path,
    )
  )
    fail(`${context}: evidence path contains an apparent credential`);
  if (value.type === 'patch-verification-report-digest') {
    predicate(value.optionPredicate, context);
    if (
      value.inputArtifactDigest === value.outputArtifactDigest ||
      value.digest === value.inputArtifactDigest ||
      value.digest === value.outputArtifactDigest
    )
      fail(`${context}: contradictory input, output, or report digests`);
  }
  if (
    value.type === 'sanitized-report-digest' &&
    value.digest === value.inputArtifactDigest
  )
    fail(`${context}: report and original artifact digests must differ`);
}

const publicTextFields: Record<string, true> = {
  name: true,
  description: true,
  note: true,
  scope: true,
  scopeNote: true,
  mitigationClaimScope: true,
  analysisScope: true,
  confidenceRationale: true,
  rationale: true,
  custodian: true,
  author: true,
  reviewer: true,
  variant: true,
  value: true,
  historicalAliases: true,
};
const sensitiveText =
  /(?:-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----|\bAKIA[0-9A-Z]{16}\b|\bgh[pousr]_[A-Za-z0-9]{20,}\b|\bgithub_pat_[A-Za-z0-9_]{20,}\b|\bBearer\s+[A-Za-z0-9._~+/-]{16,}|(?:password|passwd|api[_-]?key|secret|access[_-]?token)\s*[:=]\s*["']?[^\s"']{8,}|(?:[A-Za-z0-9+/]{128,}={0,2})|(?:[0-9a-fA-F]{128,}))/i;

function walkEvidence(value: unknown, context = 'document'): void {
  if (!value || typeof value !== 'object') return;
  if (Array.isArray(value)) {
    value.forEach((entry, index) => walkEvidence(entry, `${context}/${index}`));
    return;
  }
  const object = value as Record<string, unknown>;
  if (
    typeof object.type === 'string' &&
    [
      'git-commit',
      'git-blob',
      'docs-path',
      'original-artifact-digest',
      'sanitized-report-digest',
      'patch-verification-report-digest',
    ].includes(object.type)
  )
    evidence(object as unknown as Evidence, context);
  for (const [key, child] of Object.entries(object)) {
    if (Object.hasOwn(publicTextFields, key)) {
      const texts = Array.isArray(child) ? child : [child];
      for (const text of texts)
        if (typeof text === 'string' && sensitiveText.test(text))
          fail(
            `${context}/${key}: public text contains apparent credentials or embedded bytes`,
          );
    }
    walkEvidence(child, `${context}/${key}`);
  }
}
function ordered<T>(
  items: T[],
  key: (item: T) => string,
  context: string,
): void {
  for (let i = 1; i < items.length; i++)
    if (compare(key(items[i - 1]), key(items[i])) > 0)
      fail(`${context}: array is not in canonical order`);
}

function orderedSets(value: unknown, context = 'document'): void {
  if (!value || typeof value !== 'object') return;
  if (Array.isArray(value)) {
    value.forEach((entry, index) => orderedSets(entry, `${context}/${index}`));
    return;
  }
  const object = value as Record<string, unknown>;
  const setFields = [
    'aliases',
    'officialLinks',
    'corporateRelationships',
    'signatureDigests',
    'evidence',
    'supersedes',
    'unresolved',
    'appliesToVersions',
    'targetedCategories',
    'historicalAliases',
  ];
  for (const [key, child] of Object.entries(object)) {
    if (setFields.includes(key) && Array.isArray(child))
      ordered(child, canonicalJson, `${context}/${key}`);
    orderedSets(child, `${context}/${key}`);
  }
}

function artifactIdentity(
  artifact: ArtifactIdentity,
  packageName: string,
  versionName: string,
  versionCode: number | null,
  context: string,
): void {
  if (
    artifact.packageName !== packageName ||
    artifact.versionName !== versionName
  )
    fail(`${context}: artifact package or version differs from document`);
  if (
    artifact.versionCode !== null &&
    versionCode !== null &&
    artifact.versionCode !== versionCode
  )
    fail(`${context}: artifact version code differs from document`);
  const expected: string[] = [];
  for (const key of [
    'versionCode',
    'variant',
    'splitSet',
    'artifactDigest',
    'signerDigest',
  ] as const)
    if (artifact[key] === null) expected.push(`/${key}`);
  if (artifact.splitSet) {
    const names = new Set<string>();
    for (let i = 0; i < artifact.splitSet.length; i++) {
      const split = artifact.splitSet[i];
      if (i === 0 && split.kind !== 'base')
        fail(`${context}: base split must be first`);
      if (split.kind === 'split') {
        if (split.name === null) expected.push(`/splitSet/${i}/name`);
        else if (names.has(split.name))
          fail(`${context}: duplicate split name ${split.name}`);
        else names.add(split.name);
      }
      if (split.sha256 === null) expected.push(`/splitSet/${i}/sha256`);
      if (i > 1) {
        const previous = artifact.splitSet[i - 1];
        const nullableCompare = (a: string | null, b: string | null): number =>
          a === null ? (b === null ? 0 : 1) : b === null ? -1 : compare(a, b);
        if (
          nullableCompare(previous.name, split.name) > 0 ||
          (previous.name === split.name &&
            nullableCompare(previous.sha256, split.sha256) > 0)
        )
          fail(`${context}: split set is not sorted`);
      }
    }
  }
  expected.sort(compare);
  if (
    expected.length !== artifact.unresolved.length ||
    expected.some((item, i) => item !== artifact.unresolved[i])
  )
    fail(
      `${context}: unresolved pointers do not exactly describe unknown fields in sorted order`,
    );
}

type ReviewTarget = { author: string; scopeFingerprint: string };
function reviewDecisions(
  decisions: ReviewDecision[],
  targets: Map<string, ReviewTarget>,
  context: string,
): void {
  const byId = new Map<string, ReviewDecision>();
  const roots = new Set<string>();
  const successors = new Set<string>();
  for (const decision of decisions) {
    const { id, ...content } = decision;
    if (fingerprint(content) !== id)
      fail(`${context}: decision ID does not match its content`);
    if (byId.has(decision.id))
      fail(`${context}: duplicate decision ${decision.id}`);
    byId.set(decision.id, decision);
    const target = targets.get(decision.recordId);
    if (!target)
      fail(
        `${context}: decision references unknown record ${decision.recordId}`,
      );
    if (decision.scopeFingerprint !== target.scopeFingerprint)
      fail(`${context}: decision scope does not match record`);
    if (
      decision.reviewer.trim().toLowerCase() ===
      target.author.trim().toLowerCase()
    )
      fail(`${context}: author cannot review their own record`);
    if (decision.previousDecision === null) {
      if (roots.has(decision.recordId))
        fail(`${context}: multiple decision roots`);
      roots.add(decision.recordId);
    } else {
      if (successors.has(decision.previousDecision))
        fail(`${context}: branched decision chain`);
      successors.add(decision.previousDecision);
    }
  }
  for (const decision of decisions)
    if (decision.previousDecision !== null) {
      const previous = byId.get(decision.previousDecision);
      if (
        !previous ||
        previous.recordId !== decision.recordId ||
        compareTimestamp(previous.decidedAt, decision.decidedAt) > 0
      )
        fail(`${context}: broken decision predecessor`);
    }
  // One root and at most one successor per event still permits a detached cycle.
  const visited = new Set<string>();
  for (const decision of decisions) {
    let current: ReviewDecision | undefined = decision;
    const path = new Set<string>();
    while (current && !visited.has(current.id)) {
      if (path.has(current.id)) fail(`${context}: cyclic decision chain`);
      path.add(current.id);
      current =
        current.previousDecision === null
          ? undefined
          : byId.get(current.previousDecision);
    }
    for (const id of path) visited.add(id);
  }
}

function graph(
  records: { id: string; links: string[] }[],
  context: string,
): void {
  const byId = new Map<string, { id: string; links: string[] }>();
  for (const record of records) {
    if (byId.has(record.id)) fail(`${context}: duplicate ID ${record.id}`);
    byId.set(record.id, record);
  }
  const states = new Map<string, number>();
  for (const record of records) {
    const stack: { id: string; exit: boolean }[] = [
      { id: record.id, exit: false },
    ];
    while (stack.length) {
      const item = stack.pop()!;
      if (item.exit) {
        states.set(item.id, 2);
        continue;
      }
      if (states.get(item.id) === 2) continue;
      if (states.get(item.id) === 1)
        fail(`${context}: cyclic reference at ${item.id}`);
      const current = byId.get(item.id);
      if (!current) fail(`${context}: dangling reference ${item.id}`);
      states.set(item.id, 1);
      stack.push({ id: item.id, exit: true });
      for (const link of current.links) stack.push({ id: link, exit: false });
    }
  }
}

/** Validate one document; external evidence and cross-document joins are not verified here. */
export function validateDocument(input: unknown): InsightsDocument {
  // Reject non-JSON values before Ajv sees JS objects or silently ignores properties.
  canonicalJson(input);
  if (!validate(input))
    fail(
      ajv.errorsText(validate.errors, { separator: '; ', dataVar: 'document' }),
    );
  const document = input as InsightsDocument;
  walkEvidence(document);
  orderedSets(document);
  if (document.documentType === 'taxonomy') {
    const fields = {
      categories: 'category',
      presence: 'presence',
      coverage: 'coverageLevel',
      verification: 'verification',
      evidenceKinds: 'evidenceKind',
    } as const;
    for (const [field, definition] of Object.entries(fields) as [
      keyof typeof fields,
      string,
    ][]) {
      ordered(document[field], (entry) => entry.value, `taxonomy ${field}`);
      const expected = new Set<string>(schema.$defs[definition].enum);
      const actual = document[field].map((entry) => entry.value);
      if (
        actual.length !== expected.size ||
        new Set(actual).size !== actual.length ||
        actual.some((entry) => !expected.has(entry))
      )
        fail(`taxonomy ${field} must contain each contract value exactly once`);
    }
  } else if (
    document.documentType === 'provider-registry' ||
    document.documentType === 'implementation-registry'
  ) {
    const entries =
      document.documentType === 'provider-registry'
        ? document.providers
        : document.implementations;
    ordered(entries, (entry) => entry.id, 'registry entries');
    const namespace =
      document.documentType === 'provider-registry'
        ? 'provider'
        : 'implementation';
    const names = new Map<string, string>();
    for (const entry of entries) {
      if (
        new Set(entry.aliases.map((alias) => alias.value)).size !==
        entry.aliases.length
      )
        fail(`${entry.id}: duplicate aliases`);
      const values = [
        entry.id,
        ...('name' in entry ? [entry.name] : []),
        ...entry.aliases.map((alias) => {
          if (
            alias.type !== namespace ||
            alias.value !== alias.value.trim().toLowerCase()
          )
            fail(`${entry.id}: invalid alias namespace or normalization`);
          return alias.value;
        }),
      ];
      for (const name of values) {
        const normalized = name.trim().toLowerCase();
        const owner = names.get(normalized);
        if (owner && owner !== entry.id)
          fail(`${namespace}: duplicate alias ${normalized}`);
        names.set(normalized, entry.id);
      }
    }
    if (new Set(entries.map((entry) => entry.id)).size !== entries.length)
      fail(`${namespace}: duplicate IDs`);
    if (document.documentType === 'provider-registry') {
      const ids = new Set(document.providers.map((entry) => entry.id));
      for (const provider of document.providers)
        for (const link of provider.officialLinks)
          validateOfficialLink(link, provider.id);
      for (const provider of document.providers)
        for (const relationship of provider.corporateRelationships) {
          if (!ids.has(relationship.with) || relationship.with === provider.id)
            fail(
              `${provider.id}: invalid corporate relationship target ${relationship.with}`,
            );
        }
    }
  } else if (document.documentType === 'observations') {
    const prefix = `obs-${packageSlug(document.packageName)}-${versionSlug(document.versionName)}-`;
    const targets = new Map<string, ReviewTarget>();
    const observations = new Map(
      document.observations.map((entry) => [entry.id, entry]),
    );
    orderedEvents(
      document.observations,
      (entry) => entry.recordedAt,
      'observations',
    );
    orderedEvents(
      document.decisions,
      (entry) => entry.decidedAt,
      'observation decisions',
    );
    for (const observation of document.observations) {
      if (!validSequenceId(observation.id, prefix))
        fail(
          `${observation.id}: ID does not match package and version or uses a noncanonical sequence`,
        );
      if (observation.artifact)
        artifactIdentity(
          observation.artifact,
          document.packageName,
          document.versionName,
          document.versionCode,
          observation.id,
        );
      const { scopeFingerprint, ...content } = observation;
      if (fingerprint(content) !== scopeFingerprint)
        fail(
          `${observation.id}: observation fingerprint does not match its content`,
        );
      const kinds = new Set(observation.evidence.map((ref) => ref.kind));
      if (
        observation.presence === 'documented' &&
        !kinds.has('documented-source') &&
        !kinds.has('git-history')
      )
        fail(`${observation.id}: documented presence needs source evidence`);
      if (
        observation.presence === 'static-detected' &&
        !observation.evidence.some(
          (ref) =>
            ref.type === 'sanitized-report-digest' &&
            ref.kind === 'artifact-static',
        )
      )
        fail(`${observation.id}: static detection needs a static report`);
      if (
        observation.presence === 'runtime-observed' &&
        !observation.evidence.some(
          (ref) =>
            ref.type === 'sanitized-report-digest' &&
            (ref.kind === 'artifact-dynamic' ||
              ref.kind === 'device-observation'),
        )
      )
        fail(
          `${observation.id}: runtime observation needs a dynamic or device report`,
        );
      if (
        observation.presence === 'not-detected-in-scope' &&
        !observation.evidence.some(
          (ref) =>
            ref.type === 'sanitized-report-digest' &&
            [
              'artifact-static',
              'artifact-dynamic',
              'device-observation',
            ].includes(ref.kind),
        )
      )
        fail(`${observation.id}: scoped non-detection needs a report`);
      if (
        [
          'static-detected',
          'runtime-observed',
          'not-detected-in-scope',
        ].includes(observation.presence) &&
        !observation.artifact?.artifactDigest
      )
        fail(
          `${observation.id}: artifact-derived presence needs a known original artifact digest`,
        );
      const inputs = new Set(
        observation.evidence.flatMap((ref) =>
          ref.type === 'original-artifact-digest'
            ? [ref.digest]
            : ref.type === 'sanitized-report-digest'
              ? [ref.inputArtifactDigest]
              : [],
        ),
      );
      if (inputs.size > 1)
        fail(
          `${observation.id}: evidence cites contradictory original artifacts`,
        );
      if (inputs.size && !observation.artifact?.artifactDigest)
        fail(
          `${observation.id}: artifact evidence contradicts unresolved original artifact identity`,
        );
      for (const ref of observation.evidence) {
        if (
          observation.artifact?.artifactDigest &&
          ((ref.type === 'original-artifact-digest' &&
            ref.digest !== observation.artifact.artifactDigest) ||
            (ref.type === 'sanitized-report-digest' &&
              ref.inputArtifactDigest !== observation.artifact.artifactDigest))
        )
          fail(
            `${observation.id}: evidence input differs from original artifact`,
          );
      }
      for (const id of observation.supersedes) {
        const earlier = observations.get(id);
        if (
          earlier &&
          compareTimestamp(earlier.recordedAt, observation.recordedAt) > 0
        )
          fail(`${observation.id}: correction predates its predecessor`);
      }
      targets.set(observation.id, observation);
    }
    if (
      document.versionCode !== null &&
      !document.observations.some((entry) =>
        entry.evidence.some(
          (ref) =>
            ref.kind === 'documented-source' || ref.kind === 'git-history',
        ),
      )
    )
      fail(
        'known document versionCode requires immutable documentation evidence',
      );
    graph(
      document.observations.map((entry) => ({
        id: entry.id,
        links: entry.supersedes,
      })),
      'observations',
    );
    reviewDecisions(document.decisions, targets, 'observations');
  } else if (document.documentType === 'coverage-candidates') {
    const prefix = `cand-${packageSlug(document.packageName)}-`;
    const candidates = new Map(
      document.candidates.map((entry) => [entry.id, entry]),
    );
    ordered(document.candidates, (entry) => entry.id, 'coverage candidates');
    for (const entry of document.candidates) {
      if (
        entry.packageName !== document.packageName ||
        !validSequenceId(entry.id, prefix)
      )
        fail(`${entry.id}: candidate ID or package does not match document`);
      predicate(entry.optionPredicate, entry.id);
      if (!entry.evidence.length)
        fail(`${entry.id}: candidate requires documented evidence`);
      for (const id of entry.supersedes) {
        const previous = candidates.get(id);
        if (
          previous &&
          compareTimestamp(previous.recordedAt, entry.recordedAt) > 0
        )
          fail(`${entry.id}: correction predates its predecessor`);
      }
    }
    graph(
      document.candidates.map((entry) => ({
        id: entry.id,
        links: entry.supersedes,
      })),
      'coverage candidates',
    );
  } else {
    const prefix = `cov-${packageSlug(document.packageName)}-`;
    const targets = new Map<string, ReviewTarget>();
    const coverage = new Map(
      document.coverage.map((entry) => [entry.id, entry]),
    );
    const sourceKeys = new Map<string, number>();
    for (const source of document.sourceBindings) {
      const key = JSON.stringify([
        source.sourceRevision,
        source.closureFingerprint,
      ]);
      sourceKeys.set(key, (sourceKeys.get(key) ?? 0) + 1);
    }
    const releaseKeys = new Map<string, typeof document.releaseBindings>();
    const targetReleaseKeys = new Map<string, number>();
    for (const release of document.releaseBindings) {
      const key = JSON.stringify([
        release.channel,
        release.bundleVersion,
        release.metadataSha256,
        release.sourceRevision,
      ]);
      const matches = releaseKeys.get(key) ?? [];
      matches.push(release);
      releaseKeys.set(key, matches);
      const target = JSON.stringify([
        release.channel,
        release.metadataSha256,
        release.sourceRevision,
      ]);
      targetReleaseKeys.set(target, (targetReleaseKeys.get(target) ?? 0) + 1);
    }
    ordered(document.coverage, (entry) => entry.id, 'coverage');
    ordered(document.carryForwards, (entry) => entry.id, 'carry-forwards');
    ordered(
      document.sourceBindings,
      (entry) => `${entry.sourceRevision}\0${entry.closureFingerprint}`,
      'source bindings',
    );
    ordered(
      document.releaseBindings,
      (entry) =>
        `${entry.channel}\0${entry.bundleVersion}\0${entry.metadataSha256}`,
      'release bindings',
    );
    orderedEvents(
      document.decisions,
      (entry) => entry.decidedAt,
      'coverage decisions',
    );
    orderedEvents(
      document.sourceDecisions,
      (entry) => entry.decidedAt,
      'source decisions',
    );
    for (const entry of document.coverage) {
      if (
        !validSequenceId(entry.id, prefix) ||
        entry.packageName !== document.packageName
      )
        fail(`${entry.id}: ID or package does not match document`);
      predicate(entry.optionPredicate, entry.id);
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
        coverage: level,
        targetedCategories,
        verification,
        scopeNote,
        mitigationClaimScope,
        evidence: refs,
      } = entry;
      if (
        fingerprint({
          packageName,
          patchId,
          metadataSha256,
          bundleVersion,
          channel,
          sourceRevision,
          closureFingerprint,
          optionPredicate,
          appliesToVersions,
          coverage: level,
          targetedCategories,
          verification,
          scopeNote,
          mitigationClaimScope,
          evidence: refs,
        }) !== entry.scopeFingerprint
      )
        fail(`${entry.id}: coverage fingerprint does not match its content`);
      const sourceCount =
        sourceKeys.get(JSON.stringify([sourceRevision, closureFingerprint])) ??
        0;
      const releases =
        releaseKeys.get(
          JSON.stringify([
            channel,
            bundleVersion,
            metadataSha256,
            sourceRevision,
          ]),
        ) ?? [];
      if (sourceCount !== 1 || releases.length !== 1)
        fail(
          `${entry.id}: coverage must have exactly one matching source and release binding`,
        );
      if (
        entry.verification === 'application-tested' ||
        entry.verification === 'scoped-behavior-tested'
      ) {
        const report = entry.evidence.find(
          (ref) =>
            ref.type === 'patch-verification-report-digest' &&
            ref.verification === entry.verification &&
            ref.packageName === entry.packageName &&
            ref.patchId === entry.patchId &&
            ref.metadataSha256 === entry.metadataSha256 &&
            ref.bundleAssetSha256 === releases[0].assetSha256 &&
            canonicalJson(ref.optionPredicate) ===
              canonicalJson(entry.optionPredicate),
        );
        if (!report)
          fail(
            `${entry.id}: tested verification needs a matching patch-verification report`,
          );
      }
      if (
        entry.verification === 'documented' &&
        !entry.evidence.some(
          (ref) =>
            ref.kind === 'documented-source' || ref.kind === 'git-history',
        )
      )
        fail(`${entry.id}: documented verification needs source evidence`);
      if (entry.predecessor !== null) {
        const previous = coverage.get(entry.predecessor);
        if (
          !previous ||
          previous.supersededBy !== entry.id ||
          previous.channel !== entry.channel
        )
          fail(`${entry.id}: invalid predecessor`);
      }
      if (
        entry.supersededBy !== null &&
        coverage.get(entry.supersededBy)?.predecessor !== entry.id
      )
        fail(`${entry.id}: invalid successor`);
      if (entry.promotedFrom !== null) {
        const source = coverage.get(entry.promotedFrom);
        if (!source || source.channel !== 'dev' || entry.channel !== 'stable')
          fail(`${entry.id}: invalid promotion`);
      }
      targets.set(entry.id, entry);
    }
    graph(
      document.coverage.map((entry) => ({
        id: entry.id,
        links: entry.predecessor === null ? [] : [entry.predecessor],
      })),
      'coverage',
    );
    for (const carry of document.carryForwards) {
      if (!coverage.has(carry.recordId))
        fail(`carry:${carry.id}: dangling coverage reference`);
      const { id: carryId, ...content } = carry;
      if (fingerprint(content) !== carryId)
        fail(`carry:${carry.id}: ID does not match its content`);
      const sourceCount =
        sourceKeys.get(
          JSON.stringify([
            carry.targetSourceRevision,
            carry.targetClosureFingerprint,
          ]),
        ) ?? 0;
      const releaseCount =
        targetReleaseKeys.get(
          JSON.stringify([
            coverage.get(carry.recordId)!.channel,
            carry.targetMetadataSha256,
            carry.targetSourceRevision,
          ]),
        ) ?? 0;
      if (sourceCount !== 1 || releaseCount !== 1 || !carry.evidence.length)
        fail(
          `carry:${carry.id}: missing or ambiguous target binding or evidence`,
        );
      const id = `carry:${carry.id}`;
      if (targets.has(id)) fail(`${id}: duplicate carry-forward`);
      targets.set(id, { author: carry.author, scopeFingerprint: carry.id });
    }
    const sourceTargets = new Map<string, ReviewTarget>();
    for (const source of document.sourceBindings) {
      if (fingerprint(source.closureManifest) !== source.closureFingerprint)
        fail(
          `source:${source.sourceRevision}: closure fingerprint does not match manifest`,
        );
      const id = `source:${source.sourceRevision}:${source.closureFingerprint}`;
      if (sourceTargets.has(id)) fail(`${id}: duplicate source binding`);
      sourceTargets.set(id, {
        author: source.author,
        scopeFingerprint: source.closureFingerprint,
      });
      for (let i = 1; i < source.closureManifest.length; i++)
        if (
          compare(
            source.closureManifest[i - 1].path,
            source.closureManifest[i].path,
          ) >= 0
        )
          fail(`${id}: source manifest paths must be unique and sorted`);
    }
    reviewDecisions(document.decisions, targets, 'coverage');
    reviewDecisions(
      document.sourceDecisions,
      sourceTargets,
      'source decisions',
    );
  }
  return document;
}

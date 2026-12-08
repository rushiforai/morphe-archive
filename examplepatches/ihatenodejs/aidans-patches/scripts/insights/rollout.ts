import { canonicalJson, fingerprint } from './canonical';

/** Complete original-artifact variant identity, not a descriptive variant label. */
export interface RolloutScope {
  packageName: string;
  versionName: string;
  versionCode: number | null;
  artifactSha256: string;
  splitSet: { kind: 'base' | 'split'; name: string | null; sha256: string }[];
}

export interface RolloutBaseline {
  targets: RolloutScope[];
  /** All known prior evidence digests, including removed historical targets. */
  evidence: { scope: RolloutScope; evidenceSha256: string }[];
}

export interface RolloutEvidence {
  scope: RolloutScope;
  researchDigest: string;
  evidenceSha256: string;
  author: string;
}

/** A claimed review, not proof of the reviewer's identity or authority. */
export interface RolloutReview {
  scopeFingerprint: string;
  baselineDigest: string;
  inputsDigest: string;
  reviewer: string;
  disposition: 'accepted' | 'rejected';
}

export interface RolloutTarget {
  scope: RolloutScope;
  tier: 'historical' | 'current';
  researchDigest: string;
  evidence: RolloutEvidence | null;
  review: RolloutReview | null;
}

export interface RolloutException {
  scope: RolloutScope;
  baselineDigest: string;
  inputsDigest: string;
  researchDigest: string;
  reason: string;
  expiresOn: string;
  author: string;
  review: RolloutReview;
}

export interface RolloutInput {
  baseline: RolloutBaseline;
  baselineDigest: string;
  targets: RolloutTarget[];
  inputsDigest: string;
  exceptions: RolloutException[];
  /** Explicit evaluation date; no clock or ambient state is consulted. */
  asOf: string;
}

export type RolloutCode =
  | 'ROLLOUT_BASELINE'
  | 'ROLLOUT_INPUT'
  | 'ROLLOUT_SCOPE'
  | 'ROLLOUT_DUPLICATE'
  | 'ROLLOUT_EVIDENCE'
  | 'ROLLOUT_REVIEW'
  | 'ROLLOUT_COPIED_EVIDENCE'
  | 'ROLLOUT_EXCEPTION';

export interface RolloutDiagnostic {
  code: RolloutCode;
  severity: 'error' | 'warning';
  scope: RolloutScope | null;
  message: string;
}

export interface RolloutResult {
  authority: 'candidate-only';
  publicationEligible: false;
  status: 'pass' | 'fail';
  diagnostics: RolloutDiagnostic[];
}

const compare = (a: string, b: string): number =>
  Buffer.compare(Buffer.from(a), Buffer.from(b));
const sorted = <T>(values: T[]): T[] =>
  [...values].sort((a, b) => compare(canonicalJson(a), canonicalJson(b)));
const sha256 = (value: unknown): value is string =>
  typeof value === 'string' && /^[0-9a-f]{64}$/.test(value);
const text = (value: unknown): value is string =>
  typeof value === 'string' &&
  value.length > 0 &&
  value.trim() === value &&
  // oxlint-disable-next-line no-control-regex
  !/[\u0000-\u001f\u007f]/.test(value);
const date = (value: unknown): value is string => {
  if (typeof value !== 'string' || !/^\d{4}-\d{2}-\d{2}$/.test(value))
    return false;
  const parsed = new Date(`${value}T00:00:00.000Z`);
  return (
    Number.isFinite(parsed.getTime()) &&
    parsed.toISOString().slice(0, 10) === value
  );
};

const exactFields = (value: unknown, fields: string[]): boolean =>
  !!value &&
  typeof value === 'object' &&
  !Array.isArray(value) &&
  Object.keys(value).length === fields.length &&
  fields.every((field) => Object.hasOwn(value, field));

/** Digests are calculations over caller-provided candidate data, not attestations. */
export function rolloutBaselineDigest(baseline: RolloutBaseline): string {
  return fingerprint({
    targets: sorted(baseline.targets),
    evidence: sorted(baseline.evidence),
  });
}

/** Evidence and decisions are excluded to avoid a review/input digest cycle. */
export function rolloutInputsDigest(targets: RolloutTarget[]): string {
  return fingerprint(
    sorted(
      targets.map(({ scope, tier, researchDigest }) => ({
        scope,
        tier,
        researchDigest,
      })),
    ),
  );
}

export function rolloutEvidenceDigest(evidence: RolloutEvidence): string {
  return fingerprint(evidence);
}

export function rolloutExceptionDigest(exception: RolloutException): string {
  const { review: _review, ...content } = exception;
  return fingerprint(content);
}

function validScope(scope: RolloutScope): boolean {
  if (
    !exactFields(scope, [
      'packageName',
      'versionName',
      'versionCode',
      'artifactSha256',
      'splitSet',
    ]) ||
    !text(scope.packageName) ||
    !/^[A-Za-z_][A-Za-z0-9_]*(?:\.[A-Za-z_][A-Za-z0-9_]*)+$/.test(
      scope.packageName,
    ) ||
    !text(scope.versionName) ||
    /[*?]/.test(scope.versionName) ||
    !(
      scope.versionCode === null ||
      (Number.isSafeInteger(scope.versionCode) && scope.versionCode >= 0)
    ) ||
    !sha256(scope.artifactSha256) ||
    !Array.isArray(scope.splitSet) ||
    scope.splitSet.length === 0
  )
    return false;
  const first = scope.splitSet[0];
  if (
    !exactFields(first, ['kind', 'name', 'sha256']) ||
    first.kind !== 'base' ||
    first.name !== null ||
    !sha256(first.sha256)
  )
    return false;
  let previous: string | null = null;
  for (const split of scope.splitSet.slice(1)) {
    if (
      !exactFields(split, ['kind', 'name', 'sha256']) ||
      split.kind !== 'split' ||
      !text(split.name) ||
      /[*?]/.test(split.name) ||
      !sha256(split.sha256) ||
      (previous !== null && compare(previous, split.name) >= 0)
    )
      return false;
    previous = split.name;
  }
  return true;
}

function reviewAccepted(
  review: RolloutReview | null,
  digest: string,
  author: string,
  input: RolloutInput,
): boolean {
  return (
    !!review &&
    exactFields(review, [
      'scopeFingerprint',
      'baselineDigest',
      'inputsDigest',
      'reviewer',
      'disposition',
    ]) &&
    review.disposition === 'accepted' &&
    text(review.reviewer) &&
    review.reviewer !== author &&
    review.scopeFingerprint === digest &&
    review.baselineDigest === input.baselineDigest &&
    review.inputsDigest === input.inputsDigest
  );
}

/**
 * Deterministic, offline candidate assessment only. Callers must separately
 * authenticate the baseline, inputs, evidence, reviewers and exception policy.
 * Passing this function cannot authorize enforcement or publication and must not
 * suppress INS014. Evidence bytes and substantive sufficiency are not verified.
 */
export function evaluateRollout(input: RolloutInput): RolloutResult {
  const diagnostics: RolloutDiagnostic[] = [];
  const add = (
    code: RolloutCode,
    severity: 'error' | 'warning',
    scope: RolloutScope | null,
    message: string,
  ): void => {
    diagnostics.push({ code, severity, scope, message });
  };
  const finish = (): RolloutResult => {
    diagnostics.sort((a, b) => compare(canonicalJson(a), canonicalJson(b)));
    return {
      authority: 'candidate-only',
      publicationEligible: false,
      status: diagnostics.some((item) => item.severity === 'error')
        ? 'fail'
        : 'pass',
      diagnostics,
    };
  };
  try {
    canonicalJson(input);
  } catch {
    add(
      'ROLLOUT_INPUT',
      'error',
      null,
      'Input must contain canonical JSON values.',
    );
    return finish();
  }
  if (
    !exactFields(input, [
      'baseline',
      'baselineDigest',
      'targets',
      'inputsDigest',
      'exceptions',
      'asOf',
    ]) ||
    !exactFields(input.baseline, ['targets', 'evidence']) ||
    !Array.isArray(input.baseline.targets) ||
    !Array.isArray(input.baseline.evidence) ||
    !Array.isArray(input.targets) ||
    !Array.isArray(input.exceptions)
  ) {
    add(
      'ROLLOUT_INPUT',
      'error',
      null,
      'Expected a baseline, targets and exceptions.',
    );
    return finish();
  }
  if (!date(input.asOf))
    add(
      'ROLLOUT_INPUT',
      'error',
      null,
      'Evaluation date must be an exact valid UTC date.',
    );
  try {
    if (
      !sha256(input.baselineDigest) ||
      rolloutBaselineDigest(input.baseline) !== input.baselineDigest
    )
      add(
        'ROLLOUT_BASELINE',
        'error',
        null,
        'Baseline digest does not match the supplied baseline.',
      );
    if (
      !sha256(input.inputsDigest) ||
      rolloutInputsDigest(input.targets) !== input.inputsDigest
    )
      add(
        'ROLLOUT_INPUT',
        'error',
        null,
        'Input digest does not match the supplied targets.',
      );
  } catch {
    add(
      'ROLLOUT_INPUT',
      'error',
      null,
      'Baseline and targets must contain canonical JSON values.',
    );
    return finish();
  }

  const baseline = new Set<string>();
  for (const scope of input.baseline.targets) {
    if (!validScope(scope)) {
      add(
        'ROLLOUT_SCOPE',
        'error',
        null,
        'Baseline contains an invalid or incomplete exact target scope.',
      );
      continue;
    }
    const key = fingerprint(scope);
    if (baseline.has(key))
      add(
        'ROLLOUT_DUPLICATE',
        'error',
        scope,
        'Baseline target is duplicated.',
      );
    baseline.add(key);
  }

  const targets = new Map<string, RolloutTarget>();
  const evidenceOwners = new Map<string, string>();
  for (const prior of sorted(input.baseline.evidence)) {
    if (
      !exactFields(prior, ['scope', 'evidenceSha256']) ||
      !validScope(prior.scope) ||
      !sha256(prior.evidenceSha256)
    ) {
      add(
        'ROLLOUT_BASELINE',
        'error',
        null,
        'Baseline evidence requires an exact scope and digest.',
      );
      continue;
    }
    const key = fingerprint(prior.scope);
    const owner = evidenceOwners.get(prior.evidenceSha256);
    if (owner && owner !== key)
      add(
        'ROLLOUT_COPIED_EVIDENCE',
        'error',
        prior.scope,
        'Baseline evidence digest is reused across targets.',
      );
    else evidenceOwners.set(prior.evidenceSha256, key);
  }
  const copied = new Set<string>();
  for (const target of sorted(input.targets)) {
    if (!target || typeof target !== 'object' || !validScope(target.scope)) {
      add(
        'ROLLOUT_SCOPE',
        'error',
        null,
        'Target has an invalid or incomplete exact scope.',
      );
      continue;
    }
    const key = fingerprint(target.scope);
    if (targets.has(key))
      add('ROLLOUT_DUPLICATE', 'error', target.scope, 'Target is duplicated.');
    else targets.set(key, target);
    if (
      !exactFields(target, [
        'scope',
        'tier',
        'researchDigest',
        'evidence',
        'review',
      ])
    )
      add(
        'ROLLOUT_INPUT',
        'error',
        target.scope,
        'Target must contain exactly the expected fields.',
      );
    if (
      (target.tier !== 'historical' && target.tier !== 'current') ||
      !sha256(target.researchDigest)
    )
      add(
        'ROLLOUT_INPUT',
        'error',
        target.scope,
        'Target tier or research digest is invalid.',
      );
    if (target.evidence && sha256(target.evidence.evidenceSha256)) {
      const owner = evidenceOwners.get(target.evidence.evidenceSha256);
      if (owner && owner !== key) {
        copied.add(owner);
        copied.add(key);
      } else evidenceOwners.set(target.evidence.evidenceSha256, key);
    }
  }

  const exceptions = new Map<string, RolloutException>();
  for (const exception of sorted(input.exceptions)) {
    if (
      !exception ||
      typeof exception !== 'object' ||
      !validScope(exception.scope)
    ) {
      add(
        'ROLLOUT_EXCEPTION',
        'error',
        null,
        'Exception must specify one complete exact target scope.',
      );
      continue;
    }
    const key = fingerprint(exception.scope);
    const target = targets.get(key);
    const unique = !exceptions.has(key);
    exceptions.set(key, exception);
    let digest = '';
    try {
      digest = rolloutExceptionDigest(exception);
    } catch {
      /* rejected below */
    }
    if (
      !exactFields(exception, [
        'scope',
        'baselineDigest',
        'inputsDigest',
        'researchDigest',
        'reason',
        'expiresOn',
        'author',
        'review',
      ]) ||
      !sha256(digest) ||
      !unique ||
      !target ||
      !sha256(exception.researchDigest) ||
      exception.researchDigest !== target.researchDigest ||
      exception.baselineDigest !== input.baselineDigest ||
      exception.inputsDigest !== input.inputsDigest ||
      !text(exception.reason) ||
      !text(exception.author) ||
      !date(exception.expiresOn) ||
      !date(input.asOf) ||
      exception.expiresOn < input.asOf ||
      !reviewAccepted(exception.review, digest, exception.author, input)
    ) {
      add(
        'ROLLOUT_EXCEPTION',
        'error',
        exception.scope,
        'Exception is duplicate, unbound, expired, malformed or lacks an independent current review.',
      );
      continue;
    }
    // An exception is solely a candidate for a missing-evidence gap, never a
    // substitute for a rejected, stale, copied or malformed submission.
    if (target.evidence !== null || target.review !== null) {
      add(
        'ROLLOUT_EXCEPTION',
        'error',
        exception.scope,
        'Exception applies only to a missing-evidence gap.',
      );
      continue;
    }
  }

  for (const [key, target] of targets) {
    const { scope, evidence, review } = target;
    const severity =
      target.tier === 'historical' && baseline.has(key) ? 'warning' : 'error';
    if (copied.has(key))
      add(
        'ROLLOUT_COPIED_EVIDENCE',
        'error',
        scope,
        'Evidence digest is reused for a different exact target.',
      );
    if (evidence === null && review === null) {
      const exception = exceptions.get(key);
      let exceptionValid = false;
      if (exception) {
        try {
          exceptionValid = !diagnostics.some(
            (d) =>
              d.code === 'ROLLOUT_EXCEPTION' &&
              d.scope !== null &&
              fingerprint(d.scope) === key,
          );
        } catch {
          exceptionValid = false;
        }
      }
      if (exceptionValid && exception) {
        add(
          'ROLLOUT_EXCEPTION',
          'warning',
          scope,
          `Candidate exception covers unresolved missing evidence and review; expires ${exception.expiresOn}.`,
        );
      } else {
        add(
          'ROLLOUT_EVIDENCE',
          severity,
          scope,
          'Target lacks version-specific evidence and review.',
        );
      }
      continue;
    }
    if (
      !evidence ||
      !exactFields(evidence, [
        'scope',
        'researchDigest',
        'evidenceSha256',
        'author',
      ]) ||
      !validScope(evidence.scope) ||
      fingerprint(evidence.scope) !== key ||
      evidence.researchDigest !== target.researchDigest ||
      !sha256(evidence.evidenceSha256) ||
      !text(evidence.author)
    ) {
      add(
        'ROLLOUT_EVIDENCE',
        'error',
        scope,
        'Evidence is malformed or not bound to this exact target and research digest.',
      );
      continue;
    }
    let digest = '';
    try {
      digest = rolloutEvidenceDigest(evidence);
    } catch {
      /* rejected below */
    }
    if (
      !sha256(digest) ||
      !reviewAccepted(review, digest, evidence.author, input)
    )
      add(
        'ROLLOUT_REVIEW',
        'error',
        scope,
        'Review is absent, rejected, self-authored or stale for the evidence, baseline or inputs.',
      );
  }
  return finish();
}

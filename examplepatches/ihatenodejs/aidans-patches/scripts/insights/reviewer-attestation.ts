import { createPublicKey, verify } from 'node:crypto';
import type { KeyObject } from 'node:crypto';
import { fingerprint } from './canonical';

export type ReviewerSignatureCheck = {
  principal: string;
  keyId: string;
  recordId: string;
  scopeFingerprint: string;
  verdict: 'accept' | 'reject' | 'defer';
};

const bindingKeys = [
  'principal',
  'taskKey',
  'recordId',
  'scopeFingerprint',
  'packetSha256',
  'proposalSha256',
  'evidenceIds',
  'modelId',
  'configSha256',
  'promptPolicySha256',
  'schemaPolicySha256',
  'toolPolicySha256',
  'providerId',
] as const;
const digestKeys = [
  'scopeFingerprint',
  'packetSha256',
  'proposalSha256',
  'configSha256',
  'promptPolicySha256',
  'schemaPolicySha256',
  'toolPolicySha256',
] as const;
const identifierKeys = [
  'principal',
  'taskKey',
  'recordId',
  'modelId',
  'providerId',
] as const;

function object(
  value: unknown,
  keys: readonly string[],
  name: string,
): Record<string, unknown> {
  if (
    value === null ||
    typeof value !== 'object' ||
    Array.isArray(value) ||
    (Object.getPrototypeOf(value) !== Object.prototype &&
      Object.getPrototypeOf(value) !== null)
  )
    throw new Error(`${name} must be a plain object`);
  const own = Reflect.ownKeys(value);
  if (
    own.length !== keys.length ||
    own.some((key) => typeof key !== 'string' || !keys.includes(key))
  )
    throw new Error(`${name} has unexpected or missing keys`);
  const snapshot: Record<string, unknown> = Object.create(null);
  for (const key of keys) {
    const descriptor = Object.getOwnPropertyDescriptor(value, key);
    if (!descriptor || !descriptor.enumerable || !('value' in descriptor))
      throw new Error(`${name} must contain enumerable data properties`);
    snapshot[key] = descriptor.value;
  }
  return snapshot;
}

function identifier(value: unknown, name: string): asserts value is string {
  if (
    typeof value !== 'string' ||
    !value.length ||
    value.length > 256 ||
    !value.isWellFormed() ||
    /[\p{Cc}\p{Cf}\p{Cs}\p{Zl}\p{Zp}]/u.test(value) ||
    !value.trim()
  )
    throw new Error(`Invalid ${name}`);
}

function digest(value: unknown, name: string): void {
  if (typeof value !== 'string' || !/^[0-9a-f]{64}(?![\s\S])/.test(value))
    throw new Error(`Invalid ${name}`);
}

function time(value: unknown, name: string): number {
  if (
    typeof value !== 'string' ||
    !/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(?:\.\d{3})?Z(?![\s\S])/.test(value)
  )
    throw new Error(`Invalid ${name}`);
  const milliseconds = Date.parse(value);
  if (!Number.isFinite(milliseconds)) throw new Error(`Invalid ${name}`);
  const canonical = new Date(milliseconds).toISOString();
  if (value !== canonical && value !== canonical.replace('.000Z', 'Z'))
    throw new Error(`Invalid ${name}`);
  return milliseconds;
}

function plainArray(value: unknown, name: string): unknown[] {
  if (!Array.isArray(value) || Object.getPrototypeOf(value) !== Array.prototype)
    throw new Error(`Invalid ${name}`);
  const lengthDescriptor = Object.getOwnPropertyDescriptor(value, 'length');
  const length = lengthDescriptor?.value;
  if (
    !Number.isInteger(length) ||
    length < 1 ||
    length > 1024 ||
    Reflect.ownKeys(value).length !== length + 1
  )
    throw new Error(`Invalid ${name}`);
  const snapshot: unknown[] = [];
  for (let index = 0; index < length; index++) {
    const descriptor = Object.getOwnPropertyDescriptor(value, String(index));
    if (!descriptor || !descriptor.enumerable || !('value' in descriptor))
      throw new Error(`Invalid ${name}`);
    snapshot[index] = descriptor.value;
  }
  Object.freeze(snapshot);
  return snapshot;
}

function stringList(
  value: unknown,
  name: string,
  validate: (item: unknown, name: string) => void,
  sorted = false,
): string[] {
  const items = plainArray(value, name);
  const seen = new Set<string>();
  let previous: string | undefined;
  for (const item of items) {
    validate(item, name);
    const text = item as string;
    if (
      seen.has(text) ||
      (sorted &&
        previous !== undefined &&
        Buffer.compare(Buffer.from(previous), Buffer.from(text)) >= 0)
    )
      throw new Error(`Invalid ${name} ordering or duplicate`);
    seen.add(text);
    previous = text;
  }
  return items as string[];
}

function binding(value: Record<string, unknown>): void {
  for (const key of identifierKeys) identifier(value[key], key);
  for (const key of digestKeys) digest(value[key], key);
  value.evidenceIds = stringList(
    value.evidenceIds,
    'evidenceIds',
    identifier,
    true,
  );
  Object.freeze(value);
}

/** Caller must independently authenticate the policy, recompute expected inputs, and supply a trusted clock.
 * An arbitrary matching policy only verifies a signature, not independent trust. A verdict is not evidence
 * truth, acceptance, or publication eligibility. */
export function verifyReviewerAttestation(
  envelope: unknown,
  policy: unknown,
  expected: unknown,
  now: string,
): ReviewerSignatureCheck {
  const current = time(now, 'now');
  const expectedValue = object(expected, bindingKeys, 'expected');
  binding(expectedValue);
  const outer = object(
    envelope,
    ['version', 'payload', 'signature'],
    'envelope',
  );
  if (outer.version !== 1) throw new Error('Invalid envelope version');
  const payload = object(
    outer.payload,
    [
      'kind',
      'version',
      'keyId',
      'issuedAt',
      'expiresAt',
      'verdict',
      ...bindingKeys,
    ],
    'payload',
  );
  if (payload.kind !== 'insights-reviewer-attestation' || payload.version !== 1)
    throw new Error('Invalid payload kind or version');
  identifier(payload.keyId, 'keyId');
  binding(payload);
  if (
    payload.verdict !== 'accept' &&
    payload.verdict !== 'reject' &&
    payload.verdict !== 'defer'
  )
    throw new Error('Invalid verdict');
  const issuedAt = time(payload.issuedAt, 'issuedAt');
  const expiresAt = time(payload.expiresAt, 'expiresAt');
  if (issuedAt > current || expiresAt <= current || expiresAt <= issuedAt)
    throw new Error('Attestation is not currently valid');
  for (const key of bindingKeys) {
    if (key === 'evidenceIds') {
      const actual = payload[key] as string[];
      const wanted = expectedValue[key] as string[];
      if (
        actual.length !== wanted.length ||
        actual.some((item, index) => item !== wanted[index])
      )
        throw new Error('Attestation binding mismatch');
    } else if (payload[key] !== expectedValue[key])
      throw new Error('Attestation binding mismatch');
  }

  const policyValue = object(policy, ['version', 'principals'], 'policy');
  if (policyValue.version !== 1) throw new Error('Invalid policy');
  const principals = plainArray(policyValue.principals, 'principals');
  const seen = new Set<string>();
  let enrolled:
    | {
        key: KeyObject;
        notBefore: number;
        notAfter: number;
        revoked: boolean;
        models: string[];
        configs: string[];
      }
    | undefined;
  for (const entry of principals) {
    const p = object(
      entry,
      [
        'principal',
        'keyId',
        'publicKeyPem',
        'allowedModelIds',
        'allowedConfigSha256',
        'notBefore',
        'notAfter',
        'revokedAt',
      ],
      'policy principal',
    );
    identifier(p.principal, 'principal');
    identifier(p.keyId, 'keyId');
    const pair = JSON.stringify([p.principal, p.keyId]);
    if (seen.has(pair)) throw new Error('Duplicate policy principal/keyId');
    seen.add(pair);
    const models = stringList(p.allowedModelIds, 'allowedModelIds', identifier);
    const configs = stringList(
      p.allowedConfigSha256,
      'allowedConfigSha256',
      digest,
    );
    const notBefore = time(p.notBefore, 'notBefore');
    const notAfter = time(p.notAfter, 'notAfter');
    if (notAfter <= notBefore) throw new Error('Invalid policy interval');
    if (p.revokedAt !== null) time(p.revokedAt, 'revokedAt');
    if (
      typeof p.publicKeyPem !== 'string' ||
      p.publicKeyPem.length > 256 ||
      !/^-----BEGIN PUBLIC KEY-----\n(?:[A-Za-z0-9+/]{64}\n)*[A-Za-z0-9+/]{1,64}={0,2}\n-----END PUBLIC KEY-----\n?(?![\s\S])/.test(
        p.publicKeyPem,
      )
    )
      throw new Error('Invalid public key PEM');
    const key = createPublicKey(p.publicKeyPem);
    if (
      key.type !== 'public' ||
      key.asymmetricKeyType !== 'ed25519' ||
      key.export({ type: 'spki', format: 'pem' }).trimEnd() !==
        p.publicKeyPem.trimEnd()
    )
      throw new Error('Invalid Ed25519 public key');
    if (p.principal === payload.principal && p.keyId === payload.keyId)
      enrolled = {
        key,
        notBefore,
        notAfter,
        revoked: p.revokedAt !== null,
        models,
        configs,
      };
  }
  if (
    !enrolled ||
    enrolled.revoked ||
    issuedAt < enrolled.notBefore ||
    expiresAt > enrolled.notAfter ||
    current < enrolled.notBefore ||
    current >= enrolled.notAfter ||
    !enrolled.models.includes(payload.modelId as string) ||
    !enrolled.configs.includes(payload.configSha256 as string)
  )
    throw new Error('Untrusted reviewer key or configuration');
  if (
    typeof outer.signature !== 'string' ||
    !/^[A-Za-z0-9_-]{86}(?![\s\S])/.test(outer.signature)
  )
    throw new Error('Invalid signature encoding');
  const signature = Buffer.from(outer.signature, 'base64url');
  if (
    signature.length !== 64 ||
    signature.toString('base64url') !== outer.signature ||
    !verify(
      null,
      Buffer.from(
        `insights-reviewer-attestation-v1\n${fingerprint(payload)}`,
        'utf8',
      ),
      enrolled.key,
      signature,
    )
  )
    throw new Error('Invalid attestation signature');
  return {
    principal: payload.principal as string,
    keyId: payload.keyId,
    recordId: payload.recordId as string,
    scopeFingerprint: payload.scopeFingerprint as string,
    verdict: payload.verdict,
  };
}

import { describe, expect, test } from 'bun:test';
import { generateKeyPairSync, sign } from 'node:crypto';
import { fingerprint } from './canonical';
import { verifyReviewerAttestation } from './reviewer-attestation';

const now = '2026-06-01T12:00:00Z';
const hex = (character: string) => character.repeat(64);

function fixture() {
  const { publicKey, privateKey } = generateKeyPairSync('ed25519');
  const expected = {
    principal: 'reviewer-1',
    taskKey: 'task-1',
    recordId: 'record-1',
    scopeFingerprint: hex('a'),
    packetSha256: hex('b'),
    proposalSha256: hex('c'),
    evidenceIds: ['evidence-a', 'evidence-b'],
    modelId: 'model-1',
    configSha256: hex('d'),
    promptPolicySha256: hex('e'),
    schemaPolicySha256: hex('f'),
    toolPolicySha256: hex('0'),
    providerId: 'provider-1',
  };
  const payload = {
    kind: 'insights-reviewer-attestation',
    version: 1,
    ...expected,
    keyId: 'key-1',
    issuedAt: '2026-06-01T11:00:00Z',
    expiresAt: '2026-06-01T13:00:00Z',
    verdict: 'accept',
  };
  const policy = {
    version: 1,
    principals: [
      {
        principal: expected.principal,
        keyId: payload.keyId,
        publicKeyPem: publicKey
          .export({ type: 'spki', format: 'pem' })
          .toString(),
        allowedModelIds: [expected.modelId],
        allowedConfigSha256: [expected.configSha256],
        notBefore: '2026-01-01T00:00:00Z',
        notAfter: '2027-01-01T00:00:00Z',
        revokedAt: null as string | null,
      },
    ],
  };
  const envelope = { version: 1, payload, signature: '' };
  const resign = () => {
    envelope.signature = sign(
      null,
      Buffer.from(`insights-reviewer-attestation-v1\n${fingerprint(payload)}`),
      privateKey,
    ).toString('base64url');
  };
  resign();
  return { envelope, payload, policy, expected, resign };
}

function check(f: ReturnType<typeof fixture>, at = now) {
  return verifyReviewerAttestation(f.envelope, f.policy, f.expected, at);
}

describe('reviewer attestation', () => {
  test('authenticates only the enrolled signer and bound bytes', () => {
    const f = fixture();
    expect(check(f)).toEqual({
      principal: 'reviewer-1',
      keyId: 'key-1',
      recordId: 'record-1',
      scopeFingerprint: hex('a'),
      verdict: 'accept',
    });
    f.payload.verdict = 'reject';
    f.resign();
    expect(check(f).verdict).toBe('reject');
  });

  test('verifies a fixed independently serialized and signed vector', () => {
    const f = fixture();
    expect(fingerprint(f.payload)).toBe(
      '102c48a44e4457289b3e9ac674490deee9a0e29c784dd90dcbde950f2c760c72',
    );
    f.policy.principals[0].publicKeyPem =
      '-----BEGIN PUBLIC KEY-----\nMCowBQYDK2VwAyEAWB3LtIIp9ACNq2A4VfSOrwFOWurM5+QKAHGgG2RmU1s=\n-----END PUBLIC KEY-----\n';
    const valid =
      'iWDsTbuaiZJNtschZWrldm8NjahSi2AkC0Sc2HG_3UiX77uj_mkjWovvkswyYUA96Xz1qKgt_q7K_uEEL642Aw';
    f.envelope.signature = valid;
    expect(check(f).verdict).toBe('accept');
    for (const signature of [
      // Wrong domain: "insights-reviewer-attestation-v2\n" plus the hex digest.
      'V_WMRBZEzhqe92kDlC8lp4OmQXBRWUluKBXe91m92zyUHJfzZCa2lK2exfIf6kBT4TpvchA0ONemiqyZKytNDw',
      // Wrong preimage: v1 domain plus canonical JSON instead of its hex digest.
      'BEzd-agT9FXQQJ-aht6UUfVC0jr02o7yE1xOzviBXHKPtW_lSddoI8s-bOjzIp97r4tz8tZhAXmb-0zpTwPEAQ',
    ]) {
      f.envelope.signature = signature;
      expect(() => check(f)).toThrow();
    }
    f.envelope.signature = valid;
    f.policy.principals[0].publicKeyPem = generateKeyPairSync('ed25519')
      .publicKey.export({ type: 'spki', format: 'pem' })
      .toString();
    expect(() => check(f)).toThrow();
  });

  test('rejects a forged key and signature, stale scope, and revocation on a fixed vector', () => {
    const f = fixture();
    f.policy.principals[0].publicKeyPem =
      '-----BEGIN PUBLIC KEY-----\nMCowBQYDK2VwAyEAWB3LtIIp9ACNq2A4VfSOrwFOWurM5+QKAHGgG2RmU1s=\n-----END PUBLIC KEY-----\n';
    const signature =
      'iWDsTbuaiZJNtschZWrldm8NjahSi2AkC0Sc2HG_3UiX77uj_mkjWovvkswyYUA96Xz1qKgt_q7K_uEEL642Aw';
    f.envelope.signature = signature;
    expect(check(f).verdict).toBe('accept');

    const enrolledKey = f.policy.principals[0].publicKeyPem;
    const forgedKey = Buffer.from(
      `302a300506032b6570032100${'00'.repeat(32)}`,
      'hex',
    ).toString('base64');
    f.policy.principals[0].publicKeyPem = `-----BEGIN PUBLIC KEY-----\n${forgedKey}\n-----END PUBLIC KEY-----\n`;
    expect(() => check(f)).toThrow('Invalid attestation signature');
    f.policy.principals[0].publicKeyPem = enrolledKey;

    f.envelope.signature = `A${signature.slice(1)}`;
    expect(() => check(f)).toThrow('Invalid attestation signature');
    f.envelope.signature = signature;
    f.expected.scopeFingerprint = hex('1');
    expect(() => check(f)).toThrow('Attestation binding mismatch');
    f.expected.scopeFingerprint = hex('a');
    f.policy.principals[0].revokedAt = '2027-01-01T00:00:00Z';
    expect(() => check(f)).toThrow('Untrusted reviewer key or configuration');
  });

  test('returns non-accept verdicts without changing their meaning', () => {
    for (const verdict of ['reject', 'defer']) {
      const f = fixture();
      f.payload.verdict = verdict;
      f.resign();
      expect(check(f).verdict).toBe(verdict);
    }
  });

  test('rejects payload or signature tampering and noncanonical encodings', () => {
    const f = fixture();
    f.payload.verdict = 'reject';
    expect(() => check(f)).toThrow();
    f.resign();
    f.envelope.signature = `${f.envelope.signature.slice(0, -1)}${f.envelope.signature.endsWith('A') ? 'B' : 'A'}`;
    expect(() => check(f)).toThrow();
    f.resign();
    f.envelope.signature += '=';
    expect(() => check(f)).toThrow();
    f.resign();
    f.envelope.signature += '\n';
    expect(() => check(f)).toThrow();
    f.envelope.signature = '!'.repeat(86);
    expect(() => check(f)).toThrow();
  });

  test('rejects unknown keys and self-asserted principals', () => {
    const f = fixture();
    f.payload.keyId = 'other';
    f.resign();
    expect(() => check(f)).toThrow();
    f.payload.keyId = 'key-1';
    f.payload.principal = 'self-asserted';
    f.expected.principal = 'self-asserted';
    f.resign();
    expect(() => check(f)).toThrow();
  });

  test('rejects replay against every changed trusted binding', () => {
    for (const key of [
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
    ] as const) {
      const f = fixture();
      if (key === 'evidenceIds') f.expected.evidenceIds = ['different'];
      else if (key.endsWith('Sha256') || key === 'scopeFingerprint')
        f.expected[key] = hex('1');
      else f.expected[key] = 'different';
      expect(() => check(f)).toThrow();
    }
  });

  test('requires exact objects and valid field types', () => {
    for (const target of [
      'envelope',
      'payload',
      'policy',
      'expected',
      'principal',
    ] as const) {
      const f = fixture();
      const value = target === 'principal' ? f.policy.principals[0] : f[target];
      Object.assign(value, { extra: true });
      expect(() => check(f)).toThrow();
    }
    const f = fixture();
    f.payload.scopeFingerprint = hex('A');
    f.resign();
    expect(() => check(f)).toThrow();
    expect(() =>
      verifyReviewerAttestation(null, f.policy, f.expected, now),
    ).toThrow();
  });

  test('rejects missing fields and incorrect kind or versions', () => {
    for (const target of [
      'envelope',
      'payload',
      'policy',
      'expected',
      'principal',
    ] as const) {
      const f = fixture();
      const value = target === 'principal' ? f.policy.principals[0] : f[target];
      delete (value as Record<string, unknown>)[Object.keys(value)[0]];
      expect(() => check(f)).toThrow();
    }
    for (const mutate of [
      (f: ReturnType<typeof fixture>) => {
        f.payload.kind = 'other';
      },
      (f: ReturnType<typeof fixture>) => {
        f.payload.version = 2;
      },
      (f: ReturnType<typeof fixture>) => {
        f.envelope.version = 2;
      },
      (f: ReturnType<typeof fixture>) => {
        f.policy.version = 2;
      },
    ]) {
      const f = fixture();
      mutate(f);
      expect(() => check(f)).toThrow();
    }
  });

  test('rejects trailing newlines in digests and identifiers', () => {
    for (const target of ['payload', 'expected', 'policy'] as const) {
      const f = fixture();
      if (target === 'payload') {
        f.payload.scopeFingerprint += '\n';
        f.expected.scopeFingerprint = f.payload.scopeFingerprint;
        f.resign();
      } else if (target === 'expected') {
        f.expected.scopeFingerprint += '\n';
      } else {
        f.policy.principals[0].allowedConfigSha256[0] += '\n';
      }
      expect(() => check(f)).toThrow();
    }
    const f = fixture();
    f.payload.principal += '\n';
    f.expected.principal = f.payload.principal;
    f.resign();
    expect(() => check(f)).toThrow();
  });

  test('requires nonempty unique UTF-8 sorted evidence on both sides', () => {
    for (const evidence of [
      [],
      ['same', 'same'],
      ['z', 'a'],
      ['é', 'z'],
      [''],
    ]) {
      const f = fixture();
      f.payload.evidenceIds = evidence;
      f.expected.evidenceIds = evidence;
      f.resign();
      expect(() => check(f)).toThrow();
    }
    const f = fixture();
    f.payload.evidenceIds = ['z', 'é'];
    f.expected.evidenceIds = ['z', 'é'];
    f.resign();
    expect(check(f).principal).toBe('reviewer-1');
  });

  test('rejects custom prototypes, overridden methods, accessors and exotic array properties', () => {
    const f = fixture();
    const forged = ['other-a', 'other-b'];
    const original = [...f.payload.evidenceIds];
    Object.setPrototypeOf(
      forged,
      Object.assign(Object.create(Array.prototype), {
        map: (callback: (value: string) => string) => original.map(callback),
      }),
    );
    f.payload.evidenceIds = forged;
    f.expected.evidenceIds = ['other-a', 'other-b'];
    expect(() => check(f)).toThrow();
    for (const change of [
      (items: string[]) => {
        Object.defineProperty(items, 'map', { value: Array.prototype.map });
      },
      (items: string[]) => {
        Object.defineProperty(items, '0', {
          get: () => 'evidence-a',
          enumerable: true,
        });
      },
      (items: string[]) => {
        Object.defineProperty(items, 'extra', { value: true });
      },
    ]) {
      const g = fixture();
      change(g.payload.evidenceIds);
      expect(() => check(g)).toThrow();
    }
    const g = fixture();
    Object.setPrototypeOf(g.policy.principals, Object.create(Array.prototype));
    expect(() => check(g)).toThrow();
  });

  test('snapshots proxy arrays before comparing bindings and hashing', () => {
    const f = fixture();
    const original = [...f.payload.evidenceIds];
    const forged = ['other-a', 'other-b'];
    f.payload.evidenceIds = new Proxy(forged, {
      get(target, property, receiver) {
        if (property === 'map')
          return (callback: (value: string) => string) =>
            original.map(callback);
        return Reflect.get(target, property, receiver);
      },
    });
    f.expected.evidenceIds = ['other-a', 'other-b'];
    expect(() => check(f)).toThrow();
  });

  test('uses captured property descriptors rather than later proxy reads', () => {
    const f = fixture();
    f.envelope.payload = new Proxy(f.payload, {
      getOwnPropertyDescriptor(target, property) {
        const descriptor = Reflect.getOwnPropertyDescriptor(target, property);
        return property === 'verdict' && descriptor
          ? { ...descriptor, value: 'reject' }
          : descriptor;
      },
    });
    expect(() => check(f)).toThrow();
  });

  test('rejects oversized lists, keys, and deeply nested non-string entries before serialization', () => {
    const oversized = Array.from(
      { length: 1025 },
      (_, index) => `evidence-${index}`,
    );
    const f = fixture();
    f.expected.evidenceIds = oversized;
    expect(() => check(f)).toThrow();
    const g = fixture();
    g.policy.principals = Array(1025).fill(g.policy.principals[0]);
    expect(() => check(g)).toThrow();
    const h = fixture();
    h.policy.principals[0].publicKeyPem = 'A'.repeat(10000);
    expect(() => check(h)).toThrow();
    let nested: unknown = 'leaf';
    for (let index = 0; index < 10000; index++) nested = [nested];
    const j = fixture();
    j.expected.evidenceIds = [nested] as string[];
    expect(() => check(j)).toThrow();
    const k = fixture();
    k.policy.principals[0].allowedModelIds = [nested] as string[];
    expect(() => check(k)).toThrow();
  });

  test('rejects malformed, duplicate, unauthorized, or wrong algorithm policies', () => {
    for (const mutate of [
      (f: ReturnType<typeof fixture>) => {
        f.policy.principals = [];
      },
      (f: ReturnType<typeof fixture>) => {
        f.policy.principals.push({ ...f.policy.principals[0] });
      },
      (f: ReturnType<typeof fixture>) => {
        f.policy.principals[0].publicKeyPem = 'not a key';
      },
      (f: ReturnType<typeof fixture>) => {
        f.policy.principals[0].publicKeyPem =
          f.policy.principals[0].publicKeyPem.replace(
            '=\n-----END',
            '==\n-----END',
          );
      },
      (f: ReturnType<typeof fixture>) => {
        f.policy.principals[0].publicKeyPem =
          f.policy.principals[0].publicKeyPem.replace(
            '=\n-----END',
            '\n-----END',
          );
      },
      (f: ReturnType<typeof fixture>) => {
        f.policy.principals[0].publicKeyPem += '\n';
      },
      (f: ReturnType<typeof fixture>) => {
        f.policy.principals[0].publicKeyPem = generateKeyPairSync('ec', {
          namedCurve: 'prime256v1',
        })
          .publicKey.export({ type: 'spki', format: 'pem' })
          .toString();
      },
      (f: ReturnType<typeof fixture>) => {
        f.policy.principals[0].allowedModelIds = ['other'];
      },
      (f: ReturnType<typeof fixture>) => {
        f.policy.principals[0].allowedConfigSha256 = [hex('1')];
      },
      (f: ReturnType<typeof fixture>) => {
        f.policy.principals[0].allowedModelIds = ['model-1', 'model-1'];
      },
      (f: ReturnType<typeof fixture>) => {
        f.policy.principals[0].notAfter = 'bad';
      },
    ]) {
      const f = fixture();
      mutate(f);
      expect(() => check(f)).toThrow();
    }
  });

  test('rejects expired, future, revoked, invalid, and out-of-enrollment times', () => {
    for (const mutate of [
      (f: ReturnType<typeof fixture>) => {
        f.payload.issuedAt = '2026-06-01T12:00:01Z';
      },
      (f: ReturnType<typeof fixture>) => {
        f.payload.expiresAt = now;
      },
      (f: ReturnType<typeof fixture>) => {
        f.payload.expiresAt = f.payload.issuedAt;
      },
      (f: ReturnType<typeof fixture>) => {
        f.payload.issuedAt = '2026-02-30T00:00:00Z';
      },
      (f: ReturnType<typeof fixture>) => {
        f.payload.issuedAt = '2026-06-01T11:00:00+00:00';
      },
      (f: ReturnType<typeof fixture>) => {
        f.policy.principals[0].revokedAt = '2026-12-01T00:00:00Z';
      },
      (f: ReturnType<typeof fixture>) => {
        f.policy.principals[0].notBefore = '2026-06-01T11:30:00Z';
      },
      (f: ReturnType<typeof fixture>) => {
        f.policy.principals[0].notAfter = '2026-06-01T12:30:00Z';
      },
    ]) {
      const f = fixture();
      mutate(f);
      f.resign();
      expect(() => check(f)).toThrow();
    }
    expect(() => check(fixture(), '2026-06-01T12:00:00+00:00')).toThrow();
  });

  test('rejects revocation before, at, or after the verification time', () => {
    for (const revokedAt of [
      '2026-05-01T00:00:00Z',
      now,
      '2026-12-01T00:00:00Z',
    ]) {
      const f = fixture();
      f.policy.principals[0].revokedAt = revokedAt;
      expect(() => check(f)).toThrow();
    }
  });
});

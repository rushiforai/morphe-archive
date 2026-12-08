import { describe, expect, test } from 'bun:test';
import { readFileSync } from 'node:fs';
import { canonicalJson } from './canonical';
import { createRegistry } from './registry';
import type { ImplementationRegistry, ProviderRegistry } from './types';
import { validateDocument } from './validate';

const readRegistry = (name: string) =>
  readFileSync(
    new URL(`../../insights/registry/${name}.json`, import.meta.url),
    'utf8',
  );
const providers = JSON.parse(readRegistry('providers')) as ProviderRegistry;
const implementations = JSON.parse(
  readRegistry('implementations'),
) as ImplementationRegistry;

describe('insights registry', () => {
  test('stored documents are canonical and conform to the contract', () => {
    for (const name of ['providers', 'implementations', 'taxonomy']) {
      const bytes = readRegistry(name);
      const document = JSON.parse(bytes);
      expect(canonicalJson(document)).toBe(bytes);
      expect(() => validateDocument(document)).not.toThrow();
    }
    expect(() => createRegistry(providers, implementations)).not.toThrow();
  });

  test('retains the intended inventory and taxonomy', () => {
    expect(providers.providers.map((entry) => entry.id)).toEqual([
      'adjoe',
      'adjust',
      'airship',
      'amazon',
      'amplitude',
      'applovin',
      'appsflyer',
      'bidmachine',
      'blaze',
      'braintree',
      'branch',
      'braze',
      'brightcove',
      'datadog',
      'digital-turbine',
      'fullstory',
      'gainsight',
      'google',
      'huawei',
      'inbrain',
      'instana',
      'ironsource',
      'iterable',
      'jailmonkey',
      'kochava',
      'meta',
      'microsoft',
      'mintegral',
      'mitek',
      'moloco',
      'mparticle',
      'new-relic',
      'noknok',
      'notifee',
      'onesignal',
      'onetrust',
      'pendo',
      'qualtrics',
      'rokt',
      'rootbeer',
      'segment',
      'sentry',
      'sidelineswap',
      'thanks',
      'threatmetrix',
      'unity',
      'vungle',
    ]);
    expect(implementations.implementations.map((entry) => entry.id)).toEqual([
      'adjoe',
      'adjust',
      'airship',
      'amazon-publisher-services',
      'amplitude',
      'appcenter',
      'applovin-max',
      'appsflyer',
      'bidmachine',
      'blaze',
      'braintree',
      'branch',
      'braze',
      'brightcove',
      'canvas-cookie-consent',
      'datadog-rum',
      'digital-turbine-fyber',
      'facebook-app-events',
      'firebase-analytics',
      'firebase-crashlytics',
      'firebase-performance',
      'fullstory',
      'gainsight-px',
      'google-advertising-id',
      'google-analytics',
      'google-install-referrer',
      'google-mobile-ads',
      'huawei-ad-id',
      'inbrain',
      'instana',
      'ironsource',
      'iterable',
      'jailmonkey',
      'kochava',
      'meta-audience-network',
      'mintegral',
      'misnap-iad',
      'moloco',
      'mparticle',
      'new-relic',
      'noknok-play-integrity',
      'notifee',
      'onesignal',
      'onetrust',
      'pandata',
      'pendo',
      'qualtrics',
      'rokt',
      'rootbeer',
      'segment',
      'sentry',
      'sidelineswap-analytics',
      'thanks',
      'threatmetrix',
      'tripledot-analytics',
      'unity-ads',
      'unity-analytics',
      'unity-levelplay',
      'vungle',
    ]);
    const taxonomy = JSON.parse(readRegistry('taxonomy'));
    expect(
      taxonomy.categories.map((entry: { value: string }) => entry.value),
    ).toEqual([
      'advertising',
      'analytics',
      'attribution',
      'consent',
      'diagnostics',
      'identifiers',
      'integrity',
      'marketing',
      'other',
    ]);
    expect(
      taxonomy.presence.map((entry: { value: string }) => entry.value),
    ).toEqual([
      'documented',
      'not-detected-in-scope',
      'runtime-observed',
      'static-detected',
      'unknown',
    ]);
    expect(
      taxonomy.coverage.map((entry: { value: string }) => entry.value),
    ).toEqual(['not-addressed', 'partial', 'targeted', 'unknown']);
    expect(
      taxonomy.verification.map((entry: { value: string }) => entry.value),
    ).toEqual([
      'application-tested',
      'documented',
      'scoped-behavior-tested',
      'unknown',
    ]);
    expect(
      taxonomy.evidenceKinds.map((entry: { value: string }) => entry.value),
    ).toEqual([
      'artifact-dynamic',
      'artifact-static',
      'device-observation',
      'documented-source',
      'git-history',
      'patch-verification',
      'review-decision',
    ]);
  });

  test('looks up exact normalized names in their namespaces', () => {
    const registry = createRegistry(providers, implementations);
    expect(registry.findProvider('  GOOGLE ').id).toBe('google');
    expect(registry.findProvider('  SidelineSwap  ').id).toBe('sidelineswap');
    expect(registry.findImplementation('  FIREBASE ANALYTICS ').id).toBe(
      'firebase-analytics',
    );
    expect(registry.findImplementation(' APP-MEASUREMENT ').id).toBe(
      'firebase-analytics',
    );
    expect(registry.findImplementation('AppMeasurement').id).toBe(
      'firebase-analytics',
    );
    expect(registry.findImplementation(' APP MEASUREMENT ').id).toBe(
      'firebase-analytics',
    );
    expect(registry.findImplementation('Android App Measurement').id).toBe(
      'firebase-analytics',
    );
    expect(registry.findImplementation('firebase-crashlytics').id).toBe(
      'firebase-crashlytics',
    );
    expect(registry.findImplementation('firebase-performance').id).toBe(
      'firebase-performance',
    );
    expect(() => registry.findImplementation('app_measurement')).toThrow(
      /unknown implementation/i,
    );
    expect(() => registry.findProvider('firebase analytics')).toThrow(
      /unknown provider/i,
    );
    expect(() => registry.lookup('unrecognized')).toThrow(/unknown/i);
  });

  test('rejects provider and implementation namespace collisions', () => {
    const conflictingProviders = structuredClone(providers);
    conflictingProviders.providers[1].aliases.push({
      type: 'provider',
      value: 'google',
    });
    expect(() => createRegistry(conflictingProviders, implementations)).toThrow(
      /provider.*(duplicate|collision)/i,
    );

    const conflictingImplementations = structuredClone(implementations);
    const conflicting = conflictingImplementations.implementations.find(
      (entry) => entry.id === 'firebase-crashlytics',
    )!;
    conflicting.aliases.push({
      type: 'implementation',
      value: 'firebase analytics',
    });
    conflicting.aliases.sort((a, b) =>
      a.type < b.type ? -1 : a.type > b.type ? 1 : a.value < b.value ? -1 : 1,
    );
    expect(() => createRegistry(providers, conflictingImplementations)).toThrow(
      /implementation.*(duplicate|collision)/i,
    );
  });

  test('returns typed candidates for cross-namespace ambiguity', () => {
    const ambiguous = structuredClone(implementations);
    const ambiguousImplementation = ambiguous.implementations.find(
      (entry) => entry.id === 'facebook-app-events',
    )!;
    ambiguousImplementation.aliases.push({
      type: 'implementation',
      value: 'google',
    });
    ambiguousImplementation.aliases.sort((a, b) =>
      a.type < b.type ? -1 : a.type > b.type ? 1 : a.value < b.value ? -1 : 1,
    );
    const registry = createRegistry(providers, ambiguous);
    expect(
      registry
        .lookup(' Google ')
        .map((candidate) => [candidate.type, candidate.value.id]),
    ).toEqual([
      ['provider', 'google'],
      ['implementation', 'facebook-app-events'],
    ]);
    expect(registry.findProvider('google').id).toBe('google');
    expect(registry.findImplementation('google').id).toBe(
      'facebook-app-events',
    );
  });

  test('rejects duplicate IDs, invalid aliases, and dangling provider references', () => {
    const duplicate = structuredClone(providers);
    duplicate.providers.splice(1, 0, structuredClone(duplicate.providers[0]));
    expect(() => createRegistry(duplicate, implementations)).toThrow(
      /duplicate/i,
    );

    const invalidAlias = structuredClone(implementations);
    invalidAlias.implementations[0].aliases.push({
      type: 'provider',
      value: 'wrong namespace',
    });
    expect(() => createRegistry(providers, invalidAlias)).toThrow();

    const dangling = structuredClone(implementations);
    dangling.implementations[0].providerId = 'missing';
    expect(() => createRegistry(providers, dangling)).toThrow(
      /unknown provider.*missing/i,
    );
  });

  test('rejects credentials and private destinations in provider links', () => {
    for (const url of [
      'https://user:password@example.com/',
      'https://localhost/',
      'https://127.0.0.1/',
      'https://10.0.0.1/',
      'https://192.168.1.1/',
      'https://[::1]/',
    ]) {
      const invalid = structuredClone(providers);
      invalid.providers[0].officialLinks = [url];
      expect(() => createRegistry(invalid, implementations)).toThrow();
    }
  });

  test('requires ownership consistent with provider identity', () => {
    const registry = createRegistry(providers, implementations);
    expect(registry.findImplementation('sidelineswap-analytics')).toMatchObject(
      {
        ownership: 'first-party',
        providerId: null,
      },
    );
    for (const ownership of ['first-party', 'unknown'] as const) {
      const invalid = structuredClone(implementations);
      invalid.implementations[0].ownership = ownership;
      expect(() => createRegistry(providers, invalid)).toThrow();
    }
    for (const ownership of ['provider', 'unknown'] as const) {
      const invalid = structuredClone(implementations);
      invalid.implementations[0].providerId = null;
      invalid.implementations[0].ownership = ownership;
      expect(() => createRegistry(providers, invalid)).toThrow();
    }
  });
});

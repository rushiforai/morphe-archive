import { describe, expect, test } from 'bun:test';
import { AuthStorage } from '@oh-my-pi/pi-coding-agent/session/auth-storage';
import {
  resolveMistralBrokerCredential,
  type MistralCredentialSelection,
} from './mistral-broker-credentials';

const key = 'synthetic-vibe-key';

async function withStorage(
  run: (storage: AuthStorage) => Promise<void>,
): Promise<void> {
  const storage = await AuthStorage.create(':memory:');
  try {
    await run(storage);
  } finally {
    storage.close();
  }
}

function selected(credentialId: number): MistralCredentialSelection {
  return {
    provider: 'mistral',
    source: 'login',
    credentialId,
    vibeLoginAttested: true,
  };
}

describe('Mistral broker credential selection', () => {
  test('uses only the attested login row despite cascade overrides and other credentials', async () => {
    await withStorage(async (storage) => {
      await storage.credentials.set('mistral', [
        { type: 'api_key', key: 'synthetic-other-key', source: 'login' },
        { type: 'api_key', key, source: 'login' },
      ]);
      const row = storage.credentials
        .list('mistral')
        .find(
          (entry) =>
            entry.credential.type === 'api_key' && entry.credential.key === key,
        )!;
      storage.keys.setRuntime('mistral', 'synthetic-runtime-override');
      storage.keys.setConfig('mistral', '!synthetic-helper');
      expect(resolveMistralBrokerCredential(storage, selected(row.id))).toEqual(
        { apiKey: key, billing: 'unverified' },
      );
    });
  });

  test('refuses bad selectors, other providers, and unattested rows', async () => {
    await withStorage(async (storage) => {
      await storage.credentials.set('other', {
        type: 'api_key',
        key,
        source: 'login',
      });
      const id = storage.credentials.list('other')[0]!.id;
      expect(() =>
        resolveMistralBrokerCredential(storage, selected(id)),
      ).toThrow();
      for (const change of [
        { provider: 'other' },
        { source: 'config' },
        { vibeLoginAttested: false },
        { credentialId: 0 },
        { credentialId: 1.5 },
      ]) {
        expect(() =>
          resolveMistralBrokerCredential(storage, {
            ...selected(id),
            ...change,
          } as MistralCredentialSelection),
        ).toThrow();
      }
    });
  });

  test('refuses OAuth, static keys, helpers and invalid direct values without network or refresh', async () => {
    await withStorage(async (storage) => {
      const originalFetch = globalThis.fetch;
      let requests = 0;
      globalThis.fetch = (async () => {
        requests++;
        throw new Error('unexpected network');
      }) as unknown as typeof fetch;
      try {
        for (const credential of [
          { type: 'api_key' as const, key: 'synthetic-static' },
          {
            type: 'api_key' as const,
            key: '!synthetic-helper',
            source: 'login' as const,
          },
          {
            type: 'api_key' as const,
            key: ' synthetic-helper',
            source: 'login' as const,
          },
          { type: 'api_key' as const, key: '', source: 'login' as const },
          {
            type: 'oauth' as const,
            access: 'synthetic-access',
            refresh: 'synthetic-refresh',
            expires: 0,
          },
        ]) {
          await storage.credentials.set('mistral', credential);
          const id = storage.credentials.list('mistral')[0]!.id;
          expect(() =>
            resolveMistralBrokerCredential(storage, selected(id)),
          ).toThrow();
        }
        expect(requests).toBe(0);
      } finally {
        globalThis.fetch = originalFetch;
      }
    });
  });
});

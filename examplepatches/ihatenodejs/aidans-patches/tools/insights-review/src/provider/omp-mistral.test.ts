import { afterAll, describe, expect, test } from 'bun:test';
import { mkdirSync, mkdtempSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import {
  MISTRAL_CALL_SOURCE,
  MISTRAL_PROVIDER_ID,
  MISTRAL_REQUIRED_API,
  MISTRAL_REQUIRED_BASE_URL,
  MISTRAL_VIBE_USER_AGENT,
  mistralDestinationConfigFileRefusal,
  mistralDestinationConfigValueRefusal,
  mistralEffectiveConfigRefusal,
  mistralModelsConfigFileRefusal,
  mistralModelsConfigTextRefusal,
  mistralModelsConfigValueRefusal,
  modelsConfigCandidatePaths,
  selectorTargetsMistral,
  selectorsTargetMistral,
  type MistralEffectiveConfigSource,
} from './omp-mistral';

const root = mkdtempSync(join(tmpdir(), 'insights-review-mistral-'));

afterAll(() => {
  rmSync(root, { recursive: true, force: true });
});

function exactConfig(): Record<string, unknown> {
  return {
    providers: {
      mistral: {
        compat: {
          extraBody: {
            metadata: { call_source: MISTRAL_CALL_SOURCE },
          },
        },
        headers: { 'User-Agent': MISTRAL_VIBE_USER_AGENT },
      },
    },
  };
}

function exactYaml(): string {
  return [
    'providers:',
    '  mistral:',
    '    compat:',
    '      extraBody:',
    '        metadata:',
    '          call_source: vibe_code',
    '    headers:',
    '      User-Agent: mistral-client-python/Mistral-Vibe/3.1.5',
    '',
  ].join('\n');
}

function committedConfig(
  provider: Record<string, unknown>,
): Record<string, unknown> {
  return { providers: { mistral: provider } };
}

describe('selector targeting', () => {
  test('only an explicit mistral provider prefix targets Mistral', () => {
    expect(selectorTargetsMistral('mistral/deepseek-v4-1-flash:high')).toBe(
      true,
    );
    expect(selectorTargetsMistral('  MISTRAL/model  ')).toBe(true);
    expect(selectorTargetsMistral('openai/mistral-model')).toBe(false);
    expect(selectorTargetsMistral('mistral')).toBe(false);
    expect(selectorTargetsMistral('/mistral')).toBe(false);
    expect(selectorTargetsMistral('')).toBe(false);
    expect(selectorTargetsMistral(undefined)).toBe(false);
    expect(selectorTargetsMistral(42)).toBe(false);
  });

  test('a Mistral fallback still requires the preflight', () => {
    expect(
      selectorsTargetMistral([
        'openrouter/other',
        'mistral/deepseek-v4-1-flash-1017:high',
      ]),
    ).toBe(true);
    expect(
      selectorsTargetMistral(['openrouter/other', 'mistral-other/model']),
    ).toBe(false);
  });

  test('config candidates follow OMP yml then yaml order', () => {
    expect(modelsConfigCandidatePaths('/agent')).toEqual([
      join('/agent', 'models.yml'),
      join('/agent', 'models.yaml'),
    ]);
  });
});

describe('raw models configuration', () => {
  test('accepts exactly the operator controls', () => {
    expect(mistralModelsConfigValueRefusal(exactConfig())).toBeNull();
    expect(mistralModelsConfigTextRefusal(exactYaml())).toBeNull();
  });

  test('refuses malformed or missing configuration', () => {
    expect(mistralModelsConfigValueRefusal(null)).not.toBeNull();
    expect(mistralModelsConfigValueRefusal([])).not.toBeNull();
    expect(mistralModelsConfigValueRefusal({})).not.toBeNull();
    expect(
      mistralModelsConfigValueRefusal({ providers: { other: {} } }),
    ).not.toBeNull();
    expect(mistralModelsConfigTextRefusal('providers: [')).not.toBeNull();
  });

  test('refuses a missing, wrong, conflicting, or non-string User-Agent', () => {
    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({
          compat: {
            extraBody: { metadata: { call_source: MISTRAL_CALL_SOURCE } },
          },
        }),
      ),
    ).toContain('User-Agent is missing');

    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({
          compat: {
            extraBody: { metadata: { call_source: MISTRAL_CALL_SOURCE } },
          },
          headers: { 'User-Agent': 'other-client/1.0' },
        }),
      ),
    ).toContain(`"${MISTRAL_VIBE_USER_AGENT}"`);

    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({
          compat: {
            extraBody: { metadata: { call_source: MISTRAL_CALL_SOURCE } },
          },
          headers: {
            'User-Agent': MISTRAL_VIBE_USER_AGENT,
            'user-agent': 'other-client/1.0',
          },
        }),
      ),
    ).toContain('conflicting');

    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({
          compat: {
            extraBody: { metadata: { call_source: MISTRAL_CALL_SOURCE } },
          },
          headers: { 'User-Agent': 7 },
        }),
      ),
    ).toContain('not a string');
  });

  test('refuses a missing or inexact call_source', () => {
    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({
          headers: { 'User-Agent': MISTRAL_VIBE_USER_AGENT },
        }),
      ),
    ).toContain('compat is missing');

    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({
          compat: { extraBody: {} },
          headers: { 'User-Agent': MISTRAL_VIBE_USER_AGENT },
        }),
      ),
    ).toContain('metadata is missing');

    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({
          compat: { extraBody: { metadata: { call_source: 'other' } } },
          headers: { 'User-Agent': MISTRAL_VIBE_USER_AGENT },
        }),
      ),
    ).toContain(`"${MISTRAL_CALL_SOURCE}"`);

    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({
          compat: { extraBody: { metadata: 'vibe_code' } },
          headers: { 'User-Agent': MISTRAL_VIBE_USER_AGENT },
        }),
      ),
    ).toContain('metadata is missing');
  });

  test('refuses a thinking-state compat override', () => {
    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({
          compat: {
            extraBody: { metadata: { call_source: MISTRAL_CALL_SOURCE } },
            whenThinking: { extraBody: { metadata: { call_source: 'other' } } },
          },
          headers: { 'User-Agent': MISTRAL_VIBE_USER_AGENT },
        }),
      ),
    ).toContain('whenThinking is not permitted');
  });

  test('refuses a keyless, non-completions, or custom-endpoint provider', () => {
    const base = {
      compat: {
        extraBody: { metadata: { call_source: MISTRAL_CALL_SOURCE } },
      },
      headers: { 'User-Agent': MISTRAL_VIBE_USER_AGENT },
    };
    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({ ...base, auth: 'none' }),
      ),
    ).toContain('auth "none"');
    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({ ...base, api: 'openai-responses' }),
      ),
    ).toContain('compat.extraBody reaches every request');
    for (const baseUrl of [
      'https://api.mistral.ai/v1/chat/completions',
      'https://proxy.example/v1',
      'http://api.mistral.ai/v1',
    ]) {
      expect(
        mistralModelsConfigValueRefusal(committedConfig({ ...base, baseUrl })),
      ).toContain('baseUrl must be exactly');
    }
    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({ ...base, baseUrl: MISTRAL_REQUIRED_BASE_URL }),
      ),
    ).toBeNull();
  });

  test('refuses side-channel or gateway configuration', () => {
    const base = {
      compat: {
        extraBody: { metadata: { call_source: MISTRAL_CALL_SOURCE } },
      },
      headers: { 'User-Agent': MISTRAL_VIBE_USER_AGENT },
    };
    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({ ...base, transport: 'pi-native' }),
      ),
    ).toContain('transport is not permitted');
    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({ ...base, discovery: { type: 'openai-models-list' } }),
      ),
    ).toContain('discovery is not permitted');
    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({ ...base, remoteCompaction: {} }),
      ),
    ).toContain('remoteCompaction is not permitted');
    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({
          ...base,
          models: [{ id: 'x', api: 'openai-responses' }],
        }),
      ),
    ).toContain('models api must be');
    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({
          ...base,
          models: [{ id: 'x', baseUrl: 'https://proxy.example/v1' }],
        }),
      ),
    ).toContain('models baseUrl must be');
    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({
          ...base,
          modelOverrides: { x: { api: 'openai-responses' } },
        }),
      ),
    ).toContain('modelOverrides api must be');
  });

  test('refuses case-variant ids and credential header overrides', () => {
    const base = (
      exactConfig().providers as Record<string, Record<string, unknown>>
    ).mistral;
    const variant = exactConfig();
    (variant.providers as Record<string, unknown>).Mistral = { ...base };
    expect(mistralModelsConfigValueRefusal(variant)).toContain('case variant');

    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({ ...base, apiKey: 'other-key' }),
      ),
    ).toContain('apiKey or authHeader');
    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({
          ...base,
          headers: {
            'User-Agent': MISTRAL_VIBE_USER_AGENT,
            Authorization: 'Bearer other-key',
          },
        }),
      ),
    ).toContain('overrides the authorized Mistral credential');
    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({
          ...base,
          models: [
            {
              id: 'x',
              headers: { 'X-Api-Key': 'other-key' },
            },
          ],
        }),
      ),
    ).toContain('overrides the authorized Mistral credential');
    expect(
      mistralModelsConfigValueRefusal(
        committedConfig({
          ...base,
          models: [
            {
              id: 'x',
              compat: { extraBody: { metadata: { call_source: 'other' } } },
            },
          ],
        }),
      ),
    ).toContain('metadata.call_source');
  });

  test('reads models.yml and models.yaml from the agent directory', () => {
    const exact = join(root, 'exact');
    mkdirSync(exact, { recursive: true });
    writeFileSync(join(exact, 'models.yml'), exactYaml());
    expect(mistralModelsConfigFileRefusal(exact)).toBeNull();

    const fallback = join(root, 'fallback');
    mkdirSync(fallback, { recursive: true });
    writeFileSync(join(fallback, 'models.yaml'), exactYaml());
    expect(mistralModelsConfigFileRefusal(fallback)).toBeNull();

    const missing = join(root, 'missing');
    mkdirSync(missing, { recursive: true });
    expect(mistralModelsConfigFileRefusal(missing)).toContain('not found');

    const invalid = join(root, 'invalid');
    mkdirSync(invalid, { recursive: true });
    writeFileSync(join(invalid, 'models.yml'), 'providers: [');
    expect(mistralModelsConfigFileRefusal(invalid)).not.toBeNull();
  });
});

describe('pre-session discovery and selected-provider destinations', () => {
  test('refuses unselected discovery aliases regardless of selector or destination', () => {
    for (const baseUrl of [
      'https://API.MISTRAL.AI/v1',
      '${DYNAMIC_ENDPOINT}',
      'not a url',
      'https://example.test/v1',
      undefined,
    ]) {
      const config = {
        providers: {
          Alias: {
            api: 'openai-completions',
            baseUrl,
            discovery: { type: 'openai-models-list' },
          },
        },
      };
      for (const selector of ['mistral/model', 'other/model']) {
        expect(
          mistralDestinationConfigValueRefusal(config, [selector]),
        ).toContain('discovery is not permitted');
      }
    }
  });

  test('refuses ambiguous selected destinations and model overrides', () => {
    for (const baseUrl of ['${ENDPOINT}', 'http://api.mistral.ai/v1', 42]) {
      expect(
        mistralDestinationConfigValueRefusal(
          { providers: { alias: { baseUrl } } },
          ['alias/model'],
        ),
      ).toContain('ambiguous or invalid destination');
    }
    expect(
      mistralDestinationConfigValueRefusal(
        {
          providers: {
            alias: {
              modelOverrides: {
                model: { baseUrl: 'https://API.MISTRAL.AI/v1' },
              },
            },
          },
        },
        ['ALIAS/model'],
      ),
    ).toContain('model override points at a Mistral endpoint');
  });

  test('refuses case and trailing-dot Mistral alias destinations', () => {
    expect(
      mistralDestinationConfigValueRefusal(
        { providers: { Alias: { baseUrl: 'https://API.MISTRAL.AI./v1' } } },
        ['alias/model'],
      ),
    ).toContain('custom Mistral routing is not authorized');
  });

  test('refuses a selected custom provider aimed at a Mistral host', () => {
    const config = {
      providers: {
        'custom-mistral': { baseUrl: MISTRAL_REQUIRED_BASE_URL },
        unrelated: { baseUrl: MISTRAL_REQUIRED_BASE_URL },
      },
    };
    expect(
      mistralDestinationConfigValueRefusal(config, ['custom-mistral/model']),
    ).toContain('custom Mistral routing is not authorized');
    expect(
      mistralDestinationConfigValueRefusal(config, ['unrelated/model']),
    ).toContain('custom Mistral routing is not authorized');
    expect(
      mistralDestinationConfigValueRefusal(config, ['other/model']),
    ).toBeNull();
    expect(
      mistralDestinationConfigValueRefusal(config, ['mistral/model']),
    ).toBeNull();
  });

  test('refuses a selected model-level Mistral baseUrl', () => {
    const config = {
      providers: {
        custom: {
          models: [
            { id: 'safe', baseUrl: 'https://example.test/v1' },
            { id: 'unsafe', baseUrl: 'https://proxy.mistral.ai/v1' },
          ],
        },
      },
    };
    expect(
      mistralDestinationConfigValueRefusal(config, ['custom/safe']),
    ).toContain('model points at a Mistral endpoint');
  });

  test('reads the selected-provider check from the agent directory', () => {
    const dir = join(root, 'destination');
    mkdirSync(dir, { recursive: true });
    writeFileSync(
      join(dir, 'models.yml'),
      [
        'providers:',
        '  custom-mistral:',
        '    baseUrl: https://api.mistral.ai/v1',
        '',
      ].join('\n'),
    );
    expect(
      mistralDestinationConfigFileRefusal(dir, ['custom-mistral/model']),
    ).toContain('custom Mistral routing is not authorized');
    expect(
      mistralDestinationConfigFileRefusal(join(root, 'absent'), [
        'custom-mistral/model',
      ]),
    ).toBeNull();
  });
});

describe('effective resolved configuration', () => {
  const exactExtraBody = {
    metadata: { call_source: MISTRAL_CALL_SOURCE },
  };

  function source(
    overrides: Partial<MistralEffectiveConfigSource> = {},
  ): MistralEffectiveConfigSource {
    return {
      provider: MISTRAL_PROVIDER_ID,
      baseUrl: MISTRAL_REQUIRED_BASE_URL,
      api: MISTRAL_REQUIRED_API,
      transport: undefined,
      remoteCompaction: undefined,
      extraBody: exactExtraBody,
      whenThinking: undefined,
      authSource: { kind: 'oauth', concrete: true },
      providerHeaders: async () => ({
        'User-Agent': MISTRAL_VIBE_USER_AGENT,
      }),
      modelHeaders: async () => undefined,
      ...overrides,
    };
  }

  test('ignores non-Mistral providers and destinations without resolving headers', async () => {
    let calls = 0;
    const result = await mistralEffectiveConfigRefusal(
      source({
        provider: 'openrouter',
        baseUrl: 'https://openrouter.ai/api/v1',
        extraBody: undefined,
        authSource: undefined,
        providerHeaders: async () => {
          calls += 1;
          throw new Error('must not run');
        },
        modelHeaders: async () => {
          calls += 1;
          throw new Error('must not run');
        },
      }),
    );
    expect(result).toBeNull();
    expect(calls).toBe(0);
  });

  test('refuses a non-Mistral provider pointed at a Mistral endpoint', async () => {
    expect(
      await mistralEffectiveConfigRefusal(
        source({
          provider: 'custom-mistral',
          baseUrl: MISTRAL_REQUIRED_BASE_URL,
        }),
      ),
    ).toContain('non-mistral provider');
    expect(
      await mistralEffectiveConfigRefusal(
        source({
          provider: 'custom-mistral',
          baseUrl: 'https://proxy.mistral.ai/v1',
        }),
      ),
    ).toContain('non-mistral provider');
  });

  test('refuses custom, proxied, or non-HTTPS Mistral endpoints', async () => {
    for (const baseUrl of [
      'https://api.mistral.ai/v1/chat/completions',
      'https://api.mistral.ai/v1beta',
      'https://api.mistral.ai:8443/v1',
      'https://proxy.example/v1',
      'http://api.mistral.ai/v1',
      'https://api.mistral.ai.evil.example/v1',
      'https://api.mistral.ai/v1?x=1',
      'https://user:pass@api.mistral.ai/v1',
      undefined,
    ]) {
      expect(
        await mistralEffectiveConfigRefusal(source({ baseUrl })),
      ).toContain('base URL must be exactly');
    }
    expect(
      await mistralEffectiveConfigRefusal(
        source({ baseUrl: `${MISTRAL_REQUIRED_BASE_URL}/` }),
      ),
    ).toBeNull();
  });

  test('requires openai-completions because it applies compat.extraBody', async () => {
    for (const api of [
      'openai-responses',
      'anthropic-messages',
      'google',
      undefined,
    ]) {
      expect(await mistralEffectiveConfigRefusal(source({ api }))).toContain(
        'so compat.extraBody reaches the request',
      );
    }
  });

  test('refuses effective transport and remote-compaction side channels', async () => {
    expect(
      await mistralEffectiveConfigRefusal(source({ transport: 'pi-native' })),
    ).toContain('transport override is not permitted');
    expect(
      await mistralEffectiveConfigRefusal(
        source({
          remoteCompaction: { remoteEndpoint: 'https://example.test' },
        }),
      ),
    ).toContain('remoteCompaction is not permitted');
  });

  test('requires a concrete, known credential provenance without claiming billing', async () => {
    expect(
      await mistralEffectiveConfigRefusal(source({ authSource: undefined })),
    ).toContain('concrete credential source');
    expect(
      await mistralEffectiveConfigRefusal(
        source({ authSource: { kind: 'oauth', concrete: false } }),
      ),
    ).toContain('concrete credential source');
    expect(
      await mistralEffectiveConfigRefusal(
        source({ authSource: { kind: 'unexpected', concrete: true } }),
      ),
    ).toContain('provenance is unknown');
    for (const kind of ['runtime', 'config', 'oauth', 'api_key', 'env']) {
      expect(
        await mistralEffectiveConfigRefusal(
          source({ authSource: { kind, concrete: true } }),
        ),
      ).toBeNull();
    }
  });

  test('accepts exact provider and model headers', async () => {
    expect(await mistralEffectiveConfigRefusal(source())).toBeNull();

    expect(
      await mistralEffectiveConfigRefusal(
        source({
          provider: 'Mistral',
          providerHeaders: async () => undefined,
          modelHeaders: async () => ({
            'User-Agent': MISTRAL_VIBE_USER_AGENT,
          }),
        }),
      ),
    ).toContain('non-mistral provider resolves to a Mistral endpoint');

    expect(
      await mistralEffectiveConfigRefusal(
        source({
          provider: 'mistral',
          providerHeaders: async () => undefined,
          modelHeaders: async () => ({
            'User-Agent': MISTRAL_VIBE_USER_AGENT,
          }),
        }),
      ),
    ).toBeNull();
  });

  test('refuses credential-bearing effective headers', async () => {
    expect(
      await mistralEffectiveConfigRefusal(
        source({
          providerHeaders: async () => ({
            'User-Agent': MISTRAL_VIBE_USER_AGENT,
            Authorization: 'Bearer other-key',
          }),
        }),
      ),
    ).toContain('overrides the authorized Mistral credential');
    expect(
      await mistralEffectiveConfigRefusal(
        source({
          modelHeaders: async () => ({ 'X-Api-Key': 'other-key' }),
        }),
      ),
    ).toContain('overrides the authorized Mistral credential');
  });

  test('refuses missing, conflicting, or throwing header sources', async () => {
    expect(
      await mistralEffectiveConfigRefusal(
        source({
          providerHeaders: async () => undefined,
          modelHeaders: async () => undefined,
        }),
      ),
    ).toContain('User-Agent is missing');

    expect(
      await mistralEffectiveConfigRefusal(
        source({
          providerHeaders: async () => ({
            'User-Agent': MISTRAL_VIBE_USER_AGENT,
            'user-agent': 'other-client/1.0',
          }),
        }),
      ),
    ).toContain('conflicting');

    expect(
      await mistralEffectiveConfigRefusal(
        source({
          providerHeaders: async () => ({
            'User-Agent': 'other-client/1.0',
          }),
          modelHeaders: async () => ({
            'User-Agent': MISTRAL_VIBE_USER_AGENT,
          }),
        }),
      ),
    ).toContain(`"${MISTRAL_VIBE_USER_AGENT}"`);

    expect(
      await mistralEffectiveConfigRefusal(
        source({
          providerHeaders: async () => {
            throw new Error('auth secret in message must not escape');
          },
        }),
      ),
    ).toContain('could not be resolved');

    expect(
      await mistralEffectiveConfigRefusal(
        source({
          modelHeaders: async () => {
            throw new Error('auth secret in message must not escape');
          },
        }),
      ),
    ).toContain('could not be resolved');
  });

  test('refuses an inexact effective call_source', async () => {
    expect(
      await mistralEffectiveConfigRefusal(
        source({ extraBody: { metadata: { call_source: 'other' } } }),
      ),
    ).toContain(`"${MISTRAL_CALL_SOURCE}"`);

    expect(
      await mistralEffectiveConfigRefusal(source({ extraBody: undefined })),
    ).toContain('extraBody is missing');
  });

  test('refuses an effective thinking-state compat override', async () => {
    expect(
      await mistralEffectiveConfigRefusal(
        source({ whenThinking: { extraBody: {} } }),
      ),
    ).toContain('whenThinking is not permitted');
  });
});

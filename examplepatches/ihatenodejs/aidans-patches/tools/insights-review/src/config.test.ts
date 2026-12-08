import { describe, expect, test } from 'bun:test';
import { mkdtempSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import {
  DEFAULT_LIMITS,
  loadConfig,
  resolveConfigPath,
  validateConfig,
} from './config';
import { assertAndroidPackageName, assertTargetId } from './paths';

type MutableObject = { [key: string]: unknown };

interface MutableConfig extends MutableObject {
  provider: MutableObject & {
    roles: {
      extractor: MutableObject;
      analyst: MutableObject;
      reviewer: MutableObject;
    };
  };
  limits: MutableObject & { reviewSampling: MutableObject };
  benchmarkGate: MutableObject | null;
  apply: MutableObject & { allowedPaths: unknown };
}

function validConfig(): MutableConfig {
  return {
    schemaVersion: 1,
    datasetPath: 'insights',
    manifestPath: 'insights/historical/backfill-manifest.json',
    storagePath: '.review-state/review.sqlite',
    provider: {
      kind: 'fake',
      roles: {
        extractor: { selector: 'test/extractor' },
        analyst: { selector: 'test/analyst', fallbacks: ['test/backup'] },
        reviewer: { selector: 'test/reviewer' },
      },
      workDir: '.review-state/work',
    },
    limits: {
      ...DEFAULT_LIMITS,
      reviewSampling: { ...DEFAULT_LIMITS.reviewSampling },
    },
    benchmarkGate: null,
    apply: {
      allowedPaths: [
        'apps/com.example.app/1.0.0/observations.json',
        'apps/com.example.app/coverage-candidates.json',
      ],
    },
  };
}

function mutate(mutator: (config: MutableConfig) => void): MutableConfig {
  const config = validConfig();
  mutator(config);
  return config;
}

describe('review config validation', () => {
  test('accepts a complete config and normalizes limits', () => {
    const config = validateConfig(validConfig());
    expect(config.schemaVersion).toBe(1);
    expect(config.limits.concurrency).toBeGreaterThanOrEqual(1);
    expect(config.apply.allowedPaths).toHaveLength(2);
  });

  test('preserves ordered explicit nested model selectors and effort suffixes', () => {
    const role = {
      selector: 'openrouter/openai/gpt-5.2:high',
      fallbacks: [
        'openrouter/anthropic/claude-sonnet-4.5:medium',
        'openai/gpt-5.1',
        'anthropic/claude-sonnet-4-5:high',
      ],
    };
    const config = validateConfig(
      mutate((c) => (c.provider.roles.analyst = role)),
    );
    expect(config.provider.roles.analyst).toEqual(role);
    expect(config.provider.roles.extractor).toEqual({
      selector: 'test/extractor',
    });
  });

  test('accepts SDK effort values and aliases without rewriting them', () => {
    for (const effort of [
      'off',
      'minimal',
      'low',
      'medium',
      'high',
      'xhigh',
      'max',
      'min',
      'med',
      'xhi',
      'ma',
    ]) {
      const selector = `provider/nested/model:${effort}`;
      const config = validateConfig(
        mutate((c) => (c.provider.roles.analyst = { selector })),
      );
      expect(config.provider.roles.analyst.selector).toBe(selector);
    }
    expect(() =>
      validateConfig(
        mutate(
          (c) =>
            (c.provider.roles.analyst = { selector: 'provider/model:auto' }),
        ),
      ),
    ).toThrow(/provider\/model/);
  });

  test('rejects invalid fallback chains and obsolete fallback fields', () => {
    for (const fallbacks of [
      [],
      Array.from({ length: 1 }),
      'test/backup',
      null,
      [null],
      ['test/backup', 'test/backup'],
      ['test/analyst'],
      ['auto'],
      ['provider/model:invalid'],
      ['provider/model:high:medium'],
      ['provider//model'],
    ]) {
      expect(() =>
        validateConfig(
          mutate((c) => {
            c.provider.roles.analyst = { selector: 'test/analyst', fallbacks };
          }),
        ),
      ).toThrow();
    }
    expect(() =>
      validateConfig(
        mutate((c) => {
          c.provider.roles.analyst = {
            selector: 'test/analyst',
            fallback: 'test/backup',
          };
        }),
      ),
    ).toThrow(/unknown field 'fallback'/);
  });

  test('rejects aliases and malformed primary selector effort suffixes', () => {
    for (const selector of [
      'auto',
      'default',
      'provider/model:',
      'provider/model:invalid',
      'provider/model:HIGH',
      'provider/model:high:medium',
      'provider:high/model',
      'provider//model',
      'provider/model/',
    ]) {
      expect(() =>
        validateConfig(
          mutate((c) => (c.provider.roles.analyst = { selector })),
        ),
      ).toThrow(/provider\/model/);
    }
  });

  test('requires benchmarkGate as null or a complete verified object', () => {
    expect(validateConfig(validConfig()).benchmarkGate).toBeNull();
    const gate = {
      approvedBy: 'release-ops',
      approvedAtIso: '2026-01-02T03:04:05Z',
      benchmarkReportPath: 'benchmarks/review-gate.json',
      benchmarkDigest: 'e'.repeat(64),
    };
    const accepted = mutate((c) => (c.benchmarkGate = { ...gate }));
    expect(validateConfig(accepted).benchmarkGate).toEqual(gate);
    const absolute = mutate(
      (c) =>
        (c.benchmarkGate = {
          ...gate,
          benchmarkReportPath: '/srv/benchmarks/review-gate.json',
        }),
    );
    expect(validateConfig(absolute).benchmarkGate?.benchmarkReportPath).toBe(
      '/srv/benchmarks/review-gate.json',
    );

    const missing = validConfig();
    Reflect.deleteProperty(missing, 'benchmarkGate');
    expect(() => validateConfig(missing)).toThrow(/benchmarkGate is required/);
  });

  test('rejects malformed benchmark gate shapes, timestamps, paths and digests', () => {
    const gate = {
      approvedBy: 'release-ops',
      approvedAtIso: '2026-01-02T03:04:05Z',
      benchmarkReportPath: 'benchmarks/review-gate.json',
      benchmarkDigest: 'e'.repeat(64),
    };
    const invalid: unknown[] = [
      'approved',
      {},
      { ...gate, approvedBy: '' },
      { ...gate, approvedAtIso: 'not-a-timestamp' },
      { ...gate, approvedAtIso: '2026-01-02' },
      { ...gate, benchmarkReportPath: 'benchmarks/../secret.json' },
      { ...gate, benchmarkReportPath: '' },
      { ...gate, benchmarkDigest: 'E'.repeat(64) },
      { ...gate, benchmarkDigest: 'e'.repeat(63) },
      { ...gate, extra: true },
    ];
    for (const value of invalid) {
      expect(() =>
        validateConfig(mutate((c) => (c.benchmarkGate = value as never))),
      ).toThrow();
    }
  });

  test('accepts optional waived selectors and validates their shape', () => {
    const gate = {
      approvedBy: 'release-ops',
      approvedAtIso: '2026-01-02T03:04:05Z',
      benchmarkReportPath: 'benchmarks/private-attestation.json',
      benchmarkDigest: 'e'.repeat(64),
    };
    const waivedSelectors = [
      {
        selector: 'commandcode/tencent/hy4:medium',
        reason: 'Command Code selector is temporarily unbenchmarkable',
      },
    ];
    const accepted = mutate(
      (c) => (c.benchmarkGate = { ...gate, waivedSelectors }),
    );
    expect(validateConfig(accepted).benchmarkGate).toEqual({
      ...gate,
      waivedSelectors,
    });
    const empty = mutate(
      (c) => (c.benchmarkGate = { ...gate, waivedSelectors: [] }),
    );
    expect(validateConfig(empty).benchmarkGate?.waivedSelectors).toEqual([]);

    const invalid: unknown[] = [
      { ...gate, waivedSelectors: 'commandcode/tencent/hy4' },
      { ...gate, waivedSelectors: [{}] },
      { ...gate, waivedSelectors: [{ selector: 'commandcode/tencent/hy4' }] },
      {
        ...gate,
        waivedSelectors: [{ selector: 'not a selector', reason: 'synthetic' }],
      },
      {
        ...gate,
        waivedSelectors: [{ selector: 'commandcode/tencent/hy4', reason: '' }],
      },
      {
        ...gate,
        waivedSelectors: [
          { selector: 'commandcode/tencent/hy4', reason: ' '.repeat(3) },
        ],
      },
      {
        ...gate,
        waivedSelectors: [
          { selector: 'commandcode/tencent/hy4', reason: 'x'.repeat(201) },
        ],
      },
      {
        ...gate,
        waivedSelectors: [
          { selector: 'commandcode/tencent/hy4', reason: 'first' },
          { selector: 'commandcode/tencent/hy4', reason: 'second' },
        ],
      },
      {
        ...gate,
        waivedSelectors: [
          { selector: 'commandcode/tencent/hy4', reason: 'x', extra: true },
        ],
      },
    ];
    for (const value of invalid) {
      expect(() =>
        validateConfig(mutate((c) => (c.benchmarkGate = value as never))),
      ).toThrow();
    }
  });

  test('accepts absolute config roots but rejects traversal in them', () => {
    const absolute = mutate((config) => {
      config.datasetPath = '/srv/insights';
      config.storagePath = '/var/lib/insights-review/state.sqlite';
      config.provider.workDir = '/var/lib/insights-review/work';
    });
    expect(validateConfig(absolute).datasetPath).toBe('/srv/insights');

    expect(() =>
      validateConfig(mutate((c) => (c.datasetPath = 'insights/../secret'))),
    ).toThrow(/must not contain '..'/);
    expect(() => validateConfig(mutate((c) => (c.manifestPath = '')))).toThrow(
      /non-empty path/,
    );
    expect(() =>
      validateConfig(mutate((c) => (c.storagePath = 'bad\\path'))),
    ).toThrow(/backslash/);
  });

  test('accepts null cost and a positive cost cap, rejects non-positive or non-finite', () => {
    expect(validateConfig(validConfig()).limits.maxCostUsdPerRun).toBeNull();
    expect(
      validateConfig(mutate((c) => (c.limits.maxCostUsdPerRun = 12.5))).limits
        .maxCostUsdPerRun,
    ).toBe(12.5);
    for (const value of [0, -1, Number.POSITIVE_INFINITY, Number.NaN]) {
      expect(() =>
        validateConfig(mutate((c) => (c.limits.maxCostUsdPerRun = value))),
      ).toThrow(/maxCostUsdPerRun/);
    }
  });

  test('rejects out-of-range numeric limits', () => {
    const cases: Array<[string, unknown]> = [
      ['concurrency', 0],
      ['concurrency', 5],
      ['concurrency', 1.5],
      ['maxRetriesPerTask', 4],
      ['maxRetriesPerTask', -1],
      ['maxTasksPerRun', 0],
      ['maxRequestsPerAttempt', 0],
      ['maxToolCallsPerAttempt', -1],
      ['maxInputTokensPerRequest', 0],
      ['maxOutputTokensPerRequest', 0],
      ['wallTimeMsPerRun', 0],
      ['wallTimeMsPerAttempt', -5],
    ];
    for (const [field, value] of cases) {
      expect(() =>
        validateConfig(mutate((c) => (c.limits[field] = value))),
      ).toThrow(new RegExp(`limits\\.${field}`));
    }
  });

  test('rejects invalid review sampling', () => {
    for (const rate of [-0.1, 1.1, Number.NaN]) {
      expect(() =>
        validateConfig(mutate((c) => (c.limits.reviewSampling.rate = rate))),
      ).toThrow(/reviewSampling\.rate/);
    }
    expect(() =>
      validateConfig(mutate((c) => (c.limits.reviewSampling.seed = ''))),
    ).toThrow(/reviewSampling\.seed/);
  });

  test('rejects credential-shaped fields anywhere', () => {
    expect(() =>
      validateConfig(mutate((c) => (c.provider.apiKey = 'sk-test'))),
    ).toThrow(/credential/i);
    expect(() =>
      validateConfig(
        mutate(
          (c) => (c.provider.roles.analyst = { selector: 'x/y', token: 'abc' }),
        ),
      ),
    ).toThrow(/credential/i);
    expect(() =>
      validateConfig(mutate((c) => (c.client_secret = 'abc'))),
    ).toThrow(/credential/i);
    expect(() =>
      validateConfig(mutate((c) => (c.anthropicApiKey = 'abc'))),
    ).toThrow(/credential/i);
  });

  test('rejects unknown fields instead of silently ignoring them', () => {
    expect(() => validateConfig(mutate((c) => (c.extra = true)))).toThrow(
      /unknown field 'extra'/,
    );
    expect(() => validateConfig(mutate((c) => (c.schemaVersion = 2)))).toThrow(
      /schemaVersion/,
    );
    expect(() =>
      validateConfig(
        mutate((c) =>
          (c.apply.allowedPaths as string[]).push(
            'apps/com.example.app/../x.json',
          ),
        ),
      ),
    ).toThrow(/\.\./);
  });

  test('rejects absolute, non-JSON, duplicate and malformed allowlist paths', () => {
    const invalid: unknown[] = [
      ['/apps/com.example.app/1.0/observations.json'],
      ['apps/com.example.app/1.0/observations.txt'],
      ['apps//com.example.app/1.0/observations.json'],
      ['apps/./com.example.app/1.0/observations.json'],
      ['apps/not-a-package/1.0/observations.json'],
      [
        'apps/com.example.app/1.0/observations.json',
        'apps/com.example.app/1.0/observations.json',
      ],
      'not-an-array',
    ];
    for (const allowedPaths of invalid) {
      expect(() =>
        validateConfig(mutate((c) => (c.apply.allowedPaths = allowedPaths))),
      ).toThrow();
    }
  });

  test('rejects bad provider selectors, empty work dir and bad kinds', () => {
    expect(() =>
      validateConfig(
        mutate((c) => (c.provider.roles.analyst = { selector: 'no-slash' })),
      ),
    ).toThrow(/provider\/model/);
    expect(() =>
      validateConfig(
        mutate(
          (c) =>
            (c.provider.roles.analyst = {
              selector: 'a/b',
              fallbacks: ['a/b'],
            }),
        ),
      ),
    ).toThrow(/differ/);
    expect(() =>
      validateConfig(mutate((c) => (c.provider.workDir = ''))),
    ).toThrow(/non-empty/);
    expect(() =>
      validateConfig(mutate((c) => (c.provider.kind = 'network'))),
    ).toThrow(/provider\.kind/);
  });
});

describe('config file loading', () => {
  test('loads and validates JSON from an explicit path', () => {
    const root = mkdtempSync(join(tmpdir(), 'insights-review-config-'));
    const path = join(root, 'review.json');
    writeFileSync(path, JSON.stringify(validConfig()));
    expect(loadConfig(path).provider.kind).toBe('fake');
  });

  test('reports missing, malformed and invalid files', () => {
    const root = mkdtempSync(join(tmpdir(), 'insights-review-config-'));
    expect(() => loadConfig(join(root, 'absent.json'))).toThrow(
      /Cannot read review config/,
    );
    const malformed = join(root, 'malformed.json');
    writeFileSync(malformed, '{');
    expect(() => loadConfig(malformed)).toThrow(/Invalid review config JSON/);
    const invalid = join(root, 'invalid.json');
    writeFileSync(invalid, JSON.stringify({ schemaVersion: 1 }));
    expect(() => loadConfig(invalid)).toThrow(/Invalid review config/);
  });

  test('defaults to the documented filename under cwd', () => {
    const previous = process.env.INSIGHTS_REVIEW_CONFIG;
    delete process.env.INSIGHTS_REVIEW_CONFIG;
    try {
      expect(resolveConfigPath()).toBe(
        join(process.cwd(), 'insights-review.config.json'),
      );
      expect(resolveConfigPath('/tmp/exact.json')).toBe('/tmp/exact.json');
      process.env.INSIGHTS_REVIEW_CONFIG = '/tmp/from-env.json';
      expect(resolveConfigPath()).toBe('/tmp/from-env.json');
    } finally {
      if (previous === undefined) delete process.env.INSIGHTS_REVIEW_CONFIG;
      else process.env.INSIGHTS_REVIEW_CONFIG = previous;
    }
  });
});

describe('shared identifier helpers', () => {
  test('Android package grammar matches taskkey expectations', () => {
    expect(assertAndroidPackageName('com.example.app', '--app')).toBe(
      'com.example.app',
    );
    expect(assertAndroidPackageName('Com.Example_1.App', '--app')).toBe(
      'Com.Example_1.App',
    );
    for (const value of [
      '',
      'com',
      '.com.example',
      'com..example',
      'com.example/app',
      '1com.example',
    ]) {
      expect(() => assertAndroidPackageName(value, '--app')).toThrow(
        /Android package name/,
      );
    }
  });

  test('target IDs are bf-* only', () => {
    expect(assertTargetId('bf-com.example.app-1.2.3')).toBe(
      'bf-com.example.app-1.2.3',
    );
    for (const value of ['tk-abc', 'bf-', 'BF-com.example', 'bf-com/example']) {
      expect(() => assertTargetId(value)).toThrow(/bf-\*/);
    }
  });
});

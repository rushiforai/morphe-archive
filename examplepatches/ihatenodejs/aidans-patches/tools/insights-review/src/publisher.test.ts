import { describe, expect, test } from 'bun:test';
import { createHash } from 'node:crypto';
import {
  existsSync,
  lstatSync,
  mkdirSync,
  mkdtempSync,
  readFileSync,
  readdirSync,
  symlinkSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join } from 'node:path';
import {
  applyDocuments,
  canonicalJson,
  parseApplyManifest,
  readJsonFile,
  writeDraftReport,
  compactCanonicalJson,
} from './publisher';
import { sha256Hex } from './paths';

const OBSERVATIONS = 'apps/com.example.app/1.0.0/observations.json';

function datasetRoot(): string {
  const root = join(
    mkdtempSync(join(tmpdir(), 'insights-review-publisher-')),
    'insights',
  );
  mkdirSync(root, { recursive: true });
  return root;
}

function writeDocument(
  root: string,
  relativePath: string,
  value: unknown,
): string {
  const target = join(root, ...relativePath.split('/'));
  mkdirSync(dirname(target), { recursive: true });
  const bytes = canonicalJson(value);
  writeFileSync(target, bytes);
  return sha256Hex(bytes);
}

describe('applyDocuments', () => {
  test('creates an allowlisted document and reports the change', () => {
    const root = datasetRoot();
    const result = applyDocuments({
      datasetPath: root,
      allowedPaths: [OBSERVATIONS],
      dryRun: false,
      documents: [
        {
          path: OBSERVATIONS,
          baseSha256: null,
          document: {
            documentType: 'observations',
            packageName: 'com.example.app',
          },
        },
      ],
    });
    expect(result.applied).toEqual([OBSERVATIONS]);
    expect(result.changes[0]?.status).toBe('create');
    const written = readFileSync(
      join(root, ...OBSERVATIONS.split('/')),
      'utf8',
    );
    expect(written).toBe(
      canonicalJson({
        documentType: 'observations',
        packageName: 'com.example.app',
      }),
    );
  });

  test('updates only when the base fingerprint matches', () => {
    const root = datasetRoot();
    const base = writeDocument(root, OBSERVATIONS, {
      documentType: 'observations',
      version: 1,
    });
    const result = applyDocuments({
      datasetPath: root,
      allowedPaths: [OBSERVATIONS],
      dryRun: false,
      documents: [
        {
          path: OBSERVATIONS,
          baseSha256: base,
          document: { documentType: 'observations', version: 2 },
        },
      ],
    });
    expect(result.changes[0]?.status).toBe('update');
    expect(result.applied).toEqual([OBSERVATIONS]);
    expect(
      JSON.parse(readFileSync(join(root, ...OBSERVATIONS.split('/')), 'utf8'))
        .version,
    ).toBe(2);
  });

  test('rejects a mismatched base fingerprint without writing anything', () => {
    const root = datasetRoot();
    const base = writeDocument(root, OBSERVATIONS, {
      documentType: 'observations',
      version: 1,
    });
    const original = readFileSync(
      join(root, ...OBSERVATIONS.split('/')),
      'utf8',
    );
    expect(() =>
      applyDocuments({
        datasetPath: root,
        allowedPaths: [
          OBSERVATIONS,
          'apps/com.example.app/2.0.0/observations.json',
        ],
        dryRun: false,
        documents: [
          {
            path: OBSERVATIONS,
            baseSha256: '0'.repeat(64),
            document: { documentType: 'observations', version: 99 },
          },
          {
            path: 'apps/com.example.app/2.0.0/observations.json',
            baseSha256: null,
            document: {},
          },
        ],
      }),
    ).toThrow(/base fingerprint mismatch/);
    expect(readFileSync(join(root, ...OBSERVATIONS.split('/')), 'utf8')).toBe(
      original,
    );
    expect(
      existsSync(join(root, 'apps/com.example.app/2.0.0/observations.json')),
    ).toBe(false);
    expect(base).toHaveLength(64);
  });

  test('rejects path traversal, absolute paths, non-allowlisted and symlinked targets', () => {
    const root = datasetRoot();
    writeDocument(root, OBSERVATIONS, { documentType: 'observations' });
    mkdirSync(join(root, 'outside'), { recursive: true });
    symlinkSync(join(root, 'outside'), join(root, 'apps/com.example.app/link'));

    const attempts = [
      '../evil.json',
      '/tmp/evil.json',
      'apps//com.example.app/1.0.0/observations.json',
      'apps/com.example.app/1.0.0/observations.txt',
    ];
    for (const path of attempts) {
      expect(() =>
        applyDocuments({
          datasetPath: root,
          allowedPaths: [path],
          dryRun: false,
          documents: [{ path, baseSha256: null, document: {} }],
        }),
      ).toThrow();
    }
    expect(() =>
      applyDocuments({
        datasetPath: root,
        allowedPaths: [
          OBSERVATIONS,
          'apps/com.example.app/link/observations.json',
        ],
        dryRun: false,
        documents: [
          {
            path: 'apps/com.example.app/link/observations.json',
            baseSha256: null,
            document: {},
          },
        ],
      }),
    ).toThrow(/symlink/);
    expect(lstatSync(join(root, 'outside')).isDirectory()).toBe(true);
  });

  test('dry run writes nothing and does not create staging directories', () => {
    const root = datasetRoot();
    const parentBefore = readdirSync(dirname(root)).sort();
    const result = applyDocuments({
      datasetPath: root,
      allowedPaths: [OBSERVATIONS],
      dryRun: true,
      documents: [
        {
          path: OBSERVATIONS,
          baseSha256: null,
          document: { documentType: 'observations' },
        },
      ],
    });
    expect(result.dryRun).toBe(true);
    expect(result.applied).toEqual([]);
    expect(result.changes[0]?.status).toBe('create');
    expect(existsSync(join(root, ...OBSERVATIONS.split('/')))).toBe(false);
    expect(readdirSync(dirname(root)).sort()).toEqual(parentBefore);
  });

  test('leaves no staging directory behind after a real apply', () => {
    const root = datasetRoot();
    const parent = dirname(root);
    applyDocuments({
      datasetPath: root,
      allowedPaths: [OBSERVATIONS],
      dryRun: false,
      documents: [
        {
          path: OBSERVATIONS,
          baseSha256: null,
          document: { documentType: 'observations' },
        },
      ],
    });
    expect(
      readdirSync(parent).filter((name) =>
        name.startsWith('.insights-review-apply-'),
      ),
    ).toEqual([]);
  });

  test('repeats as a no-op once the desired bytes are already present', () => {
    const root = datasetRoot();
    const document = {
      documentType: 'observations',
      packageName: 'com.example.app',
    };
    const first = applyDocuments({
      datasetPath: root,
      allowedPaths: [OBSERVATIONS],
      dryRun: false,
      documents: [{ path: OBSERVATIONS, baseSha256: null, document }],
    });
    const next = first.changes[0]!.nextSha256;
    const second = applyDocuments({
      datasetPath: root,
      allowedPaths: [OBSERVATIONS],
      dryRun: false,
      documents: [{ path: OBSERVATIONS, baseSha256: next, document }],
    });
    expect(second.changes[0]?.status).toBe('unchanged');
    expect(second.applied).toEqual([]);
  });
});

describe('apply manifest parsing', () => {
  test('accepts a canonical manifest and rejects unknown or unsafe input', () => {
    expect(
      parseApplyManifest({
        schemaVersion: 1,
        documents: [
          { path: OBSERVATIONS, baseSha256: null, document: { ok: true } },
        ],
      }).documents,
    ).toHaveLength(1);
    const invalid = [
      { schemaVersion: 2, documents: [] },
      { schemaVersion: 1, documents: [] },
      {
        schemaVersion: 1,
        documents: [{ path: '../x.json', baseSha256: null, document: {} }],
      },
      {
        schemaVersion: 1,
        documents: [{ path: 'a.json', baseSha256: 'nope', document: {} }],
      },
      {
        schemaVersion: 1,
        documents: [{ path: 'a.json', baseSha256: null, document: {} }],
        extra: 1,
      },
    ];
    for (const input of invalid)
      expect(() => parseApplyManifest(input)).toThrow();
  });
});

describe('draft publishing', () => {
  test('writes one draft report to the explicit path', () => {
    const root = mkdtempSync(join(tmpdir(), 'insights-review-draft-'));
    const output = join(root, 'draft.json');
    const written = writeDraftReport({
      outputPath: output,
      report: {
        kind: 'insights-review-draft-report',
        draft: true,
        z: 1,
        a: [2],
      },
    });
    expect(written.path).toBe(output);
    expect(written.sha256).toBe(sha256Hex(readFileSync(output)));
    expect(readJsonFile(output)).toEqual({
      a: [2],
      draft: true,
      kind: 'insights-review-draft-report',
      z: 1,
    });
    expect(readFileSync(output, 'utf8').endsWith('\n')).toBe(true);
  });

  test('refuses output inside the dataset or storage roots and missing directories', () => {
    const root = mkdtempSync(join(tmpdir(), 'insights-review-draft-'));
    const dataset = join(root, 'insights');
    mkdirSync(dataset);
    const storage = join(root, 'state.sqlite');
    expect(() =>
      writeDraftReport({
        outputPath: join(dataset, 'draft.json'),
        report: {},
        forbiddenRoots: [dataset, storage],
      }),
    ).toThrow(/must not be inside/);
    expect(() =>
      writeDraftReport({
        outputPath: join(root, 'missing', 'draft.json'),
        report: {},
      }),
    ).toThrow(/does not exist/);
  });
});

const CANONICAL_FIXTURES = join(
  import.meta.dir,
  '..',
  '..',
  'apk-lab',
  'tests',
  'fixtures',
  'insights',
);

function sha256Text(text: string): string {
  return createHash('sha256').update(text, 'utf8').digest('hex');
}

describe('compact canonical JSON', () => {
  test('matches the Rust encoder byte for byte', () => {
    const fixture = JSON.parse(
      readFileSync(
        join(CANONICAL_FIXTURES, 'canonical-sample-safe.json'),
        'utf8',
      ),
    ) as { document: unknown; canonical: string; digest: string };
    const canonical = compactCanonicalJson(fixture.document);
    expect(canonical).toBe(fixture.canonical);
    expect(sha256Text(canonical)).toBe(fixture.digest);
  });

  test('refuses an integer beyond exact IEEE-754 range', () => {
    const fixture = JSON.parse(
      readFileSync(join(CANONICAL_FIXTURES, 'canonical-sample.json'), 'utf8'),
    ) as { document: unknown };
    expect(() => compactCanonicalJson(fixture.document)).toThrow(
      /inexact integer/,
    );
  });
});

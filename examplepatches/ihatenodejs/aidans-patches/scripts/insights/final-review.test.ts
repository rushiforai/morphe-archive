import { afterEach, describe, expect, test } from 'bun:test';
import { mkdtempSync, mkdirSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, join } from 'node:path';
import { canonicalJson, fingerprint } from './canonical';
import { observationFingerprint } from './fingerprints';
import { validateResearch } from './inventory';
import type { ValidationReport } from './inventory';
import type {
  GitBlobEvidence,
  Observation,
  ObservationEvidence,
  ObservationsDocument,
  ReviewDecision,
} from './types';
import providers from '../../insights/schema/fixtures/valid/providers.json';
import documented from '../../insights/schema/fixtures/valid/documented-adobe-reader.json';

const roots: string[] = [];
afterEach(() => {
  for (const root of roots.splice(0))
    rmSync(root, { recursive: true, force: true });
});
const clone = <T>(value: T): T => structuredClone(value);
const entries = (values: string[]) =>
  values.sort().map((value) => ({ value, description: value }));
const taxonomy = {
  documentType: 'taxonomy',
  schemaVersion: 1,
  categories: entries([
    'analytics',
    'diagnostics',
    'advertising',
    'attribution',
    'identifiers',
    'marketing',
    'consent',
    'integrity',
    'other',
  ]),
  presence: entries([
    'documented',
    'static-detected',
    'runtime-observed',
    'not-detected-in-scope',
    'unknown',
  ]),
  coverage: entries(['targeted', 'partial', 'not-addressed', 'unknown']),
  verification: entries([
    'documented',
    'application-tested',
    'scoped-behavior-tested',
    'unknown',
  ]),
  evidenceKinds: entries([
    'documented-source',
    'git-history',
    'artifact-static',
    'artifact-dynamic',
    'device-observation',
    'patch-verification',
    'review-decision',
  ]),
};
const implementations = {
  documentType: 'implementation-registry',
  schemaVersion: 1,
  implementations: [
    {
      id: 'firebase-performance',
      providerId: 'example-provider',
      ownership: 'provider',
      category: 'diagnostics',
      description: 'Fixture',
      aliases: [{ type: 'implementation', value: 'performance' }],
      signatureDigests: [],
    },
  ],
};
function put(root: string, path: string, value: unknown) {
  const target = join(root, path);
  mkdirSync(dirname(target), { recursive: true });
  writeFileSync(target, canonicalJson(value));
}
function setup() {
  const root = mkdtempSync(join(tmpdir(), 'insights-final-review-'));
  roots.push(root);
  put(root, 'registry/providers.json', providers);
  put(root, 'registry/implementations.json', implementations);
  put(root, 'registry/taxonomy.json', taxonomy);
  return root;
}
const observation = () => clone(documented) as ObservationsDocument;
function save(root: string, doc: ObservationsDocument) {
  put(
    root,
    `apps/${doc.packageName}/${doc.versionName}/observations.json`,
    doc,
  );
}
function accept(entry: Observation): ReviewDecision {
  const content = {
    recordId: entry.id,
    scopeFingerprint: entry.scopeFingerprint,
    disposition: 'accepted' as const,
    reviewer: 'Independent fixture reviewer',
    decidedAt: '2026-11-27T00:00:00Z',
    previousDecision: null,
  };
  return { id: fingerprint(content), ...content };
}
function metadata(patchName: string, version = '26.9.2.50367') {
  return {
    version: '1.0.0',
    apps: [],
    patches: [
      {
        name: patchName,
        description: null,
        default: true,
        category: 'Privacy',
        dependencies: [],
        options: [],
        compatiblePackages: [
          {
            packageName: 'com.adobe.reader',
            name: 'Adobe Reader',
            description: null,
            apkFileType: 'APK',
            appIconColor: null,
            signatures: null,
            targets: [
              {
                version,
                versionCodes: null,
                isExperimental: false,
                minSdk: 23,
                description: null,
              },
            ],
          },
        ],
      },
    ],
  };
}
const bytes = (value: unknown) =>
  new TextEncoder().encode(JSON.stringify(value));
function report(root: string, head: unknown, base?: unknown) {
  return validateResearch({
    datasetRoot: root,
    metadataBytes: bytes(head),
    freshness: 'fresh-compiled',
    ...(base ? { baseMetadataBytes: bytes(base) } : {}),
  });
}
const targetDiagnostics = (
  result: ValidationReport,
  code: string,
  version = '26.9.2.50367',
) =>
  result.diagnostics.filter(
    (d) =>
      d.code === code &&
      d.packageName === 'com.adobe.reader' &&
      d.version === version,
  );
function artifact(doc: ObservationsDocument, digest: string) {
  return {
    packageName: doc.packageName,
    versionName: doc.versionName,
    versionCode: doc.versionCode,
    variant: 'fixture',
    splitSet: [{ kind: 'base' as const, name: null, sha256: digest }],
    artifactDigest: digest,
    signerDigest: null,
    unresolved:
      doc.versionCode === null
        ? ['/signerDigest', '/versionCode']
        : ['/signerDigest'],
  };
}

describe('final validation regressions', () => {
  test('patch-name changes do not make existing target observations newly stale', () => {
    const root = setup();
    const base = metadata('Old patch');
    const head = metadata('New patch');
    const missing = report(root, head, base);
    expect(missing.diagnostics.some((d) => d.code === 'INS002')).toBe(false);
    expect(targetDiagnostics(missing, 'INS004').map((d) => d.severity)).toEqual(
      ['warning'],
    );
    expect(
      targetDiagnostics(missing, 'INS010').some(
        (d) =>
          d.severity === 'warning' &&
          d.message.includes('Old patch') &&
          d.message.includes('New patch'),
      ),
    ).toBe(true);
    expect(
      missing.diagnostics.some(
        (d) => d.code === 'INS014' && d.severity === 'error',
      ),
    ).toBe(true);

    const doc = observation();
    doc.decisions = [accept(doc.observations[0])];
    save(root, doc);
    const accepted = report(root, head, base);
    expect(accepted.diagnostics.some((d) => d.code === 'INS002')).toBe(false);
    expect(targetDiagnostics(accepted, 'INS004')).toHaveLength(0);
    expect(
      targetDiagnostics(accepted, 'INS012').map((d) => d.severity),
    ).toEqual(['warning']);

    const newTarget = report(root, metadata('New patch', '27.0'), base);
    expect(
      targetDiagnostics(newTarget, 'INS004', '27.0').map((d) => d.severity),
    ).toEqual(['error']);
  });

  test('rejects reused original inputs across report and artifact provenance for different versions', () => {
    const policy = clone(
      documented.observations[0].evidence[0],
    ) as GitBlobEvidence;
    const retention = {
      custodian: 'Fixture custodian',
      accessPolicyRef: policy,
      retentionPolicyRef: policy,
      retainedUntil: null,
    };
    const shared = 'a'.repeat(64);
    const reportEvidence = (
      inputArtifactDigest: string,
      digest: string,
    ): ObservationEvidence => ({
      type: 'sanitized-report-digest',
      digest,
      inputArtifactDigest,
      scope: 'Synthetic analysis',
      retention,
      kind: 'artifact-static',
      asOf: '2026-01-01',
      note: 'Synthetic fixture',
    });
    const originalEvidence: ObservationEvidence = {
      type: 'original-artifact-digest',
      digest: shared,
      retention,
      kind: 'artifact-static',
      asOf: '2026-01-01',
      note: 'Synthetic fixture',
    };
    const makeDoc = (
      version: string,
      input: string,
      evidence: ObservationEvidence,
    ) => {
      const doc = observation();
      doc.versionName = version;
      doc.versionCode = null;
      const entry = doc.observations[0];
      entry.id = `obs-com-adobe-reader-${version}-001`;
      entry.presence = 'unknown';
      entry.artifact = artifact(doc, input);
      entry.evidence = [evidence];
      entry.scopeFingerprint = observationFingerprint(entry);
      doc.decisions = [accept(entry)];
      return doc;
    };
    for (const firstEvidence of [
      originalEvidence,
      reportEvidence(shared, 'b'.repeat(64)),
    ]) {
      const root = setup();
      save(root, makeDoc('26.9.2.50367', shared, firstEvidence));
      save(
        root,
        makeDoc('27.0', shared, reportEvidence(shared, 'c'.repeat(64))),
      );
      const reused = report(root, metadata('Patch', '27.0'), metadata('Patch'));
      expect(
        reused.diagnostics.some(
          (d) =>
            d.code === 'INS002' &&
            d.severity === 'error' &&
            d.message.includes('conflicting artifact variants'),
        ),
      ).toBe(true);

      const distinct = 'd'.repeat(64);
      save(
        root,
        makeDoc('27.0', distinct, reportEvidence(distinct, 'c'.repeat(64))),
      );
      const independent = report(
        root,
        metadata('Patch', '27.0'),
        metadata('Patch'),
      );
      expect(independent.diagnostics.some((d) => d.code === 'INS002')).toBe(
        false,
      );
      expect(
        targetDiagnostics(independent, 'INS012', '27.0').map((d) => d.severity),
      ).toEqual(['warning']);
    }
  });

  test('does not treat unknown mechanisms or artifacts as proven duplicate claims', () => {
    for (const unknown of ['implementation', 'artifact', 'neither'] as const) {
      const root = setup();
      const doc = observation();
      const first = doc.observations[0];
      first.artifact = artifact(doc, 'a'.repeat(64));
      if (unknown === 'implementation') first.implementationId = null;
      if (unknown === 'artifact') first.artifact = null;
      first.scopeFingerprint = observationFingerprint(first);
      const second = clone(first);
      second.id = second.id.replace(/001$/, '002');
      second.confidenceRationale =
        'A separate possible mechanism with an independently documented rationale.';
      second.scopeFingerprint = observationFingerprint(second);
      doc.observations.push(second);
      doc.decisions = [accept(first), accept(second)].sort((a, b) =>
        a.id.localeCompare(b.id),
      );
      save(root, doc);
      const result = report(root, metadata('Patch'));
      expect(result.diagnostics.some((d) => d.code === 'INS002')).toBe(false);
      const duplicates = targetDiagnostics(result, 'INS007');
      expect(duplicates).toHaveLength(1);
      expect(duplicates[0].severity).toBe(
        unknown === 'neither' ? 'error' : 'warning',
      );
      expect(duplicates[0].message).toContain(first.id);
      expect(duplicates[0].message).toContain(second.id);
    }
  });
});

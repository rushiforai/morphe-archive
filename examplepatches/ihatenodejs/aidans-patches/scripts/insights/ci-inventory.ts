import { execFileSync } from 'node:child_process';
import { createHash } from 'node:crypto';
import { existsSync, lstatSync, readFileSync, realpathSync } from 'node:fs';
import { isAbsolute, join, parse, relative, resolve, sep } from 'node:path';
import { validateBackfillManifest } from './backfill';
import { deriveTargetBindings } from './binding';
import type { TargetBindingReport } from './binding';
import { canonicalJson } from './canonical';
import { loadDataset } from './dataset';
import type { Dataset } from './dataset';
import { parseMetadata, validateResearch } from './inventory';
import type { BackfillManifest } from './historical-types';
import type { MetadataInventory, ValidationReport } from './inventory';
import type { Channel } from './types';

const usage =
  'Usage: bun scripts/insights/ci-inventory.ts --metadata <path> --dataset <path> ' +
  '[--manifest <path>] [--enforce-changed --base <40-hex-commit> ' +
  '--base-metadata <path> --base-metadata-revision <40-hex-commit> --channel stable|dev] ' +
  '[--historical-metadata <sha256>=<path> ...]';
const authorizationLimitation =
  'Authenticated baseline and enforcement policy, trusted current source and release bindings, fingerprint freshness inputs, and target-bound carry-forward review are not integrated; this report cannot establish a gate.';

/** Stable process exit codes: 0 clean, 1 blocking inconsistency, 2 usage. */
const exitCode = { clean: 0, blocking: 1, usage: 2 } as const;

class UsageError extends Error {}

interface EnforcementDiagnostic {
  code: string;
  targetId: string | null;
  packageName: string | null;
  version: string | null;
  message: string;
  bindingDiagnostics?: Array<{
    code: string;
    message: string;
    remediation: string;
  }>;
  remediation: string;
}

interface EnforcementReport {
  base: string;
  manifest: string;
  baseMetadata: string;
  baseMetadataRevision: string;
  compiledChanges: Array<{
    packageName: string;
    version: string | null;
    versionCodes: Record<string, number> | null;
    addedPatches: string[];
    candidateIds: string[];
    bindingStatus: string | null;
    bindingDiagnostics: Array<{
      code: string;
      message: string;
      remediation: string;
    }>;
    versionResearch:
      TargetBindingReport['targets'][number]['versionResearch'] | null;
    variantEvidence: TargetBindingReport['targets'][number]['variantEvidence'];
    kind: 'new-target' | 'variant-change' | 'patch-addition' | 'wildcard';
  }>;
  changedTargets: Array<{
    id: string;
    packageName: string;
    version: string;
    sourceRevision: string;
    metadataSha256: string | null;
    baseSourceRevision: string | null;
    baseMetadataSha256: string | null;
    status: 'research-present' | 'research-missing' | 'not-in-metadata';
  }>;
  blocking: number;
  ok: boolean;
  /** Set when enforcement cannot classify changes because the dataset is new. */
  skipped: 'pre-baseline-introduction' | null;
  warnings: Array<{
    code: string;
    message: string;
    remediation: string;
  }>;
  diagnostics: EnforcementDiagnostic[];
}

class EnforcementFailure extends Error {
  constructor(
    readonly code: string,
    message: string,
    readonly remediation: string,
  ) {
    super(message);
  }
}

function parseManifest(bytes: Uint8Array, label: string): BackfillManifest {
  try {
    const source = new TextDecoder('utf-8', { fatal: true }).decode(bytes);
    const value: unknown = JSON.parse(source);
    const manifest = validateBackfillManifest(value);
    if (source !== canonicalJson(value)) throw new Error('not canonical JSON');
    if (
      manifest.repository.shallow ||
      !manifest.repository.complete ||
      manifest.repository.missingBlobCount !== 0 ||
      manifest.repository.commitCount === 0 ||
      !manifest.repository.roots.length ||
      !manifest.repository.heads.length ||
      manifest.repository.roots.some((root) => !/^[0-9a-f]{40}$/.test(root))
    )
      throw new Error('repository scope is incomplete');
    return manifest;
  } catch (error) {
    throw new EnforcementFailure(
      'INS_ENFORCE_MANIFEST_INVALID',
      `${label} is invalid or incomplete: ${error instanceof Error ? error.message : String(error)}.`,
      'Regenerate the canonical manifest from complete, resolved history.',
    );
  }
}

/** Resolve symlinks when the path exists; keep the absolute form otherwise. */
function canonicalPath(path: string): string {
  const absolute = resolve(path);
  try {
    return realpathSync(absolute);
  } catch {
    return absolute;
  }
}

type BaseManifestRead =
  | { kind: 'manifest'; bytes: Uint8Array }
  | { kind: 'pre-baseline'; datasetPath: string };

/**
 * Repository-relative dataset directory when the manifest uses the canonical
 * `<dataset>/historical/backfill-manifest.json` layout; null otherwise.
 */
function baseDatasetPath(manifestPath: string): string | null {
  const segments = manifestPath.split(sep);
  if (
    segments.length < 3 ||
    segments[segments.length - 1] !== 'backfill-manifest.json' ||
    segments[segments.length - 2] !== 'historical'
  )
    return null;
  return segments.slice(0, -2).join(sep);
}

function gitCommitExists(root: string, revision: string): boolean {
  try {
    execFileSync('git', ['cat-file', '-e', `${revision}^{commit}`], {
      cwd: root,
      stdio: ['ignore', 'ignore', 'ignore'],
    });
    return true;
  } catch {
    return false;
  }
}

/** True when `path` exists in the base tree; throws when Git cannot tell. */
function basePathExists(root: string, revision: string, path: string): boolean {
  try {
    const output = execFileSync(
      'git',
      ['ls-tree', '-z', '--full-tree', revision, '--', path],
      {
        cwd: root,
        stdio: ['ignore', 'pipe', 'pipe'],
      },
    );
    return output.length > 0;
  } catch (error) {
    throw new EnforcementFailure(
      'INS_ENFORCE_BASE_MISSING',
      `Cannot inspect ${path} at ${revision}: ${error instanceof Error ? error.message : String(error)}; enforcement fails closed.`,
      'Fetch the full base history (fetch-depth: 0) and rerun against the exact event base.',
    );
  }
}

function readBaseManifest(
  base: string,
  manifestPath: string,
): BaseManifestRead {
  let root: string;
  try {
    root = canonicalPath(
      execFileSync('git', ['rev-parse', '--show-toplevel'], {
        cwd: process.cwd(),
        encoding: 'utf8',
        stdio: ['ignore', 'pipe', 'pipe'],
      }).trim(),
    );
  } catch {
    throw new EnforcementFailure(
      'INS_ENFORCE_GIT_UNAVAILABLE',
      'Changed-target enforcement needs a Git checkout to read the base manifest.',
      'Run the command inside the repository checkout or drop --enforce-changed.',
    );
  }
  // Canonicalize both sides: on macOS a temp checkout under /var is reported
  // as /private/var by Git, and a textual prefix check would reject a
  // manifest that is genuinely inside the repository.
  const path = relative(root, canonicalPath(manifestPath));
  if (!path || path === '..' || path.startsWith(`..${sep}`) || isAbsolute(path))
    throw new EnforcementFailure(
      'INS_ENFORCE_MANIFEST_INVALID',
      `Manifest ${manifestPath} is outside the repository ${root}.`,
      'Pass the repository-relative insights/historical/backfill-manifest.json.',
    );
  try {
    return {
      kind: 'manifest',
      bytes: execFileSync('git', ['show', `${base}:${path}`], {
        cwd: root,
        stdio: ['ignore', 'pipe', 'pipe'],
      }),
    };
  } catch {
    // A base that predates the dataset entirely has no manifest to compare
    // against. Only that exact shape is a pre-baseline introduction: an
    // existing dataset without a manifest, or an unavailable base commit,
    // still fails closed.
    const datasetPath = baseDatasetPath(path);
    if (!gitCommitExists(root, base))
      throw new EnforcementFailure(
        'INS_ENFORCE_BASE_MISSING',
        `Base commit ${base} is unavailable; enforcement cannot read or rule out the base manifest and fails closed.`,
        'Fetch the full base history (fetch-depth: 0) and rerun against the exact event base.',
      );
    if (datasetPath && !basePathExists(root, base, datasetPath))
      return { kind: 'pre-baseline', datasetPath };
    throw new EnforcementFailure(
      'INS_ENFORCE_BASE_MISSING',
      `Base manifest ${path} does not exist at ${base}; enforcement cannot classify changed targets and fails closed.`,
      'Fetch the full base commit (fetch-depth: 0) or regenerate the manifest at the merge base.',
    );
  }
}

/** Never follow a symlink in the caller-supplied base artifact path. */
function readBaseMetadata(path: string): MetadataInventory {
  let absolute = resolve(path);
  let part = parse(absolute).root;
  try {
    if (path.split(sep).includes('..'))
      throw new Error('parent path traversal is not allowed');
    // macOS exposes /var as the system alias for /private/var. Reject every
    // other symlink, including links beneath either spelling.
    if (
      process.platform === 'darwin' &&
      (absolute === '/var' || absolute.startsWith('/var/')) &&
      lstatSync('/var').isSymbolicLink() &&
      realpathSync('/var') === '/private/var'
    )
      absolute = `/private${absolute}`;
    for (const component of absolute
      .slice(part.length)
      .split(sep)
      .filter(Boolean)) {
      part = join(part, component);
      if (lstatSync(part).isSymbolicLink())
        throw new Error(`symlink traversal is not allowed: ${part}`);
    }
    const inventory = parseMetadata(readFileSync(absolute));
    if (
      !inventory.targets.length &&
      !inventory.universalPatchNames.length &&
      !inventory.internalPatchNames.length
    )
      throw new Error('metadata contains no patches');
    return inventory;
  } catch (error) {
    throw new EnforcementFailure(
      'INS_ENFORCE_BASE_METADATA_INVALID',
      `Caller-supplied base metadata ${path} is unreadable or invalid: ${error instanceof Error ? error.message : String(error)}.`,
      'Supply a nonempty compiled base metadata artifact without symlink traversal.',
    );
  }
}

const targetKey = (target: MetadataInventory['targets'][number]) =>
  JSON.stringify([target.packageName, target.version, target.versionCodes]);

function enforceChangedTargets(options: {
  base: string;
  manifestPath: string;
  report: ValidationReport;
  baseMetadataPath: string;
  baseMetadataRevision: string;
  dataset: string;
  channel: Channel;
  metadataBytes: Uint8Array;
}): EnforcementReport {
  const report: EnforcementReport = {
    base: options.base,
    baseMetadata: options.baseMetadataPath,
    baseMetadataRevision: options.baseMetadataRevision,
    compiledChanges: [],
    manifest: options.manifestPath,
    changedTargets: [],
    blocking: 0,
    ok: false,
    skipped: null,
    warnings: [],
    diagnostics: [],
  };
  let currentManifest: BackfillManifest;
  let baseManifest: BackfillManifest;
  let baseInventory: MetadataInventory;
  try {
    baseInventory = readBaseMetadata(options.baseMetadataPath);
    if (!existsSync(options.manifestPath))
      throw new EnforcementFailure(
        'INS_ENFORCE_MANIFEST_MISSING',
        `Current backfill manifest ${options.manifestPath} is missing; changed targets cannot be classified.`,
        'Regenerate the backfill manifest with insights:discover --write.',
      );
    currentManifest = parseManifest(
      readFileSync(options.manifestPath),
      options.manifestPath,
    );
    const baseRead = readBaseManifest(options.base, options.manifestPath);
    if (baseRead.kind === 'pre-baseline') {
      report.skipped = 'pre-baseline-introduction';
      report.warnings.push({
        code: 'INS_ENFORCE_PRE_BASELINE',
        message: `Base ${options.base} predates the insights dataset at ${baseRead.datasetPath}; this change introduces the dataset, so changed-target enforcement is skipped.`,
        remediation:
          'No action: changed-target enforcement applies once the dataset and its manifest exist at the base revision.',
      });
      report.ok = true;
      return report;
    }
    baseManifest = parseManifest(
      baseRead.bytes,
      `${options.base}:${options.manifestPath}`,
    );
  } catch (error) {
    const failure =
      error instanceof EnforcementFailure
        ? error
        : new EnforcementFailure(
            'INS_ENFORCE_MANIFEST_INVALID',
            error instanceof Error ? error.message : String(error),
            'Regenerate the backfill manifest with insights:discover --write.',
          );
    report.blocking = 1;
    report.diagnostics.push({
      code: failure.code,
      targetId: null,
      packageName: null,
      version: null,
      message: failure.message,
      remediation: failure.remediation,
    });
    return report;
  }
  const current = currentManifest.targets;
  const base = baseManifest.targets;
  for (const patch of options.report.inventory.universalPatchNames) {
    if (!baseInventory.universalPatchNames.includes(patch))
      report.diagnostics.push({
        code: 'INS_ENFORCE_UNIVERSAL_PATCH',
        targetId: null,
        packageName: null,
        version: null,
        message: `New or expanded universal patch ${patch} has unenumerable target scope.`,
        remediation:
          'Declare enumerable targets and bind their research and coverage; universal applicability cannot be inferred.',
      });
  }
  let loadedDataset: Dataset;
  const currentMetadataSha256 = createHash('sha256')
    .update(options.metadataBytes)
    .digest('hex');
  let bindings: TargetBindingReport;
  try {
    loadedDataset = loadDataset(options.dataset);
    bindings = deriveTargetBindings(
      loadedDataset,
      options.report.inventory,
      options.channel,
      currentMetadataSha256,
    );
  } catch (error) {
    report.diagnostics.push({
      code: 'INS_ENFORCE_BINDING_FAILED',
      targetId: null,
      packageName: null,
      version: null,
      message: `Cannot derive target bindings: ${error instanceof Error ? error.message : String(error)}.`,
      remediation:
        'Repair the dataset and metadata, then regenerate the binding report.',
    });
    report.blocking = report.diagnostics.length;
    return report;
  }
  const candidatesByPackage = new Map(
    [...loadedDataset.documents.values()]
      .filter((document) => document.documentType === 'coverage-candidates')
      .map((document) => {
        const superseded = new Set(
          document.candidates.flatMap((entry) => entry.supersedes),
        );
        return [
          document.packageName,
          document.candidates.filter((entry) => !superseded.has(entry.id)),
        ] as const;
      }),
  );
  const bindingsByTarget = new Map(
    bindings.targets.map((target) => [
      JSON.stringify([target.packageName, target.version, target.versionCodes]),
      target,
    ]),
  );
  for (const target of options.report.inventory.targets) {
    const sameVersion = baseInventory.targets.filter(
      (old) =>
        old.packageName === target.packageName &&
        old.version === target.version,
    );
    const addedPatches = target.patchNames.filter(
      (patch) =>
        !baseInventory.universalPatchNames.includes(patch) &&
        !sameVersion.some(
          (old) =>
            old.patchNames.includes(patch) &&
            (old.versionCodes === null
              ? target.versionCodes === null
              : target.versionCodes !== null &&
                Object.entries(target.versionCodes).every(
                  ([variant, code]) => old.versionCodes?.[variant] === code,
                )),
        ),
    );
    if (!addedPatches.length) continue;
    const expandedVariant = addedPatches.some((patch) =>
      sameVersion.some((old) => old.patchNames.includes(patch)),
    );
    const kind =
      target.version === null
        ? 'wildcard'
        : expandedVariant
          ? 'variant-change'
          : sameVersion.length
            ? 'patch-addition'
            : 'new-target';
    const candidateIds: string[] = [];
    const candidates = candidatesByPackage.get(target.packageName) ?? [];
    for (const patch of addedPatches) {
      const exact = candidates.filter(
        (candidate) =>
          candidate.targetVersion === target.version &&
          candidate.patchId === patch,
      );
      const defaults = exact.filter(
        (candidate) => candidate.optionPredicate === null,
      );
      const valid = defaults.filter(
        (candidate) =>
          candidate.verification === 'documented' &&
          candidate.coverage !== 'unknown' &&
          (candidate.channel === null ||
            candidate.channel === options.channel) &&
          (candidate.bundleVersion === null ||
            candidate.bundleVersion === options.report.inventory.version) &&
          (candidate.metadataSha256 === null ||
            candidate.metadataSha256 === currentMetadataSha256),
      );
      if (!defaults.length || valid.length !== defaults.length) {
        report.diagnostics.push({
          code: 'INS_ENFORCE_CANDIDATE_MISSING',
          targetId: null,
          packageName: target.packageName,
          version: target.version,
          message: `Patch ${patch} has no unambiguous documented candidate for the exact target and compiled-default scope; matching defaults=${defaults.length}, valid=${valid.length}, option-scoped=${exact.length - defaults.length}.`,
          remediation:
            'Add an unsuperseded documented coverage candidate for the exact package, version, patch and compiled-default scope with consistent channel and metadata claims.',
        });
      } else {
        const coverageByCategory = new Map<string, Set<string>>();
        for (const candidate of valid) {
          const levels =
            coverageByCategory.get(candidate.category) ?? new Set<string>();
          levels.add(candidate.coverage);
          coverageByCategory.set(candidate.category, levels);
        }
        const conflicts = [...coverageByCategory]
          .filter(([, levels]) => levels.size > 1)
          .map(
            ([category, levels]) =>
              `${category}: ${[...levels].sort().join(', ')}`,
          )
          .sort();
        if (conflicts.length) {
          report.diagnostics.push({
            code: 'INS_ENFORCE_CANDIDATE_CONFLICT',
            targetId: null,
            packageName: target.packageName,
            version: target.version,
            message: `Patch ${patch} has contradictory effective documented candidates for the compiled-default scope: ${conflicts.join('; ')}.`,
            remediation:
              'Append an explicit correction superseding the conflicting candidates; do not infer which claim is current.',
          });
        } else {
          candidateIds.push(...valid.map((candidate) => candidate.id));
        }
      }
    }
    const binding = bindingsByTarget.get(targetKey(target));
    report.compiledChanges.push({
      packageName: target.packageName,
      version: target.version,
      versionCodes: target.versionCodes,
      addedPatches,
      candidateIds,
      kind,
      bindingStatus: binding?.status ?? null,
      bindingDiagnostics: binding?.diagnostics ?? [],
      versionResearch: binding?.versionResearch ?? null,
      variantEvidence: binding?.variantEvidence ?? [],
    });
    const addedVariants =
      target.versionCodes === null
        ? []
        : Object.entries(target.versionCodes).filter(([variant, code]) =>
            addedPatches.some(
              (patch) =>
                !sameVersion.some(
                  (old) =>
                    old.patchNames.includes(patch) &&
                    old.versionCodes?.[variant] === code,
                ),
            ),
          );
    const variantsBound = addedVariants.every(([variant, code]) =>
      binding?.variantEvidence.some(
        (entry) =>
          entry.variant === variant &&
          entry.versionCode === code &&
          entry.matched &&
          entry.evidenceVersionExclusive,
      ),
    );
    const versionOnlyBound =
      target.versionCodes === null &&
      binding?.versionResearch.status !== 'unbound' &&
      binding?.versionResearch.evidenceVersionExclusive === true;
    if (
      target.version === null ||
      !binding ||
      !binding.observations.accepted ||
      (target.versionCodes === null
        ? !versionOnlyBound
        : binding.versionResearch.status === 'unbound') ||
      (expandedVariant && target.versionCodes === null) ||
      (addedVariants.length > 0 &&
        (!variantsBound || !binding.versionResearch.evidenceVersionExclusive))
    ) {
      report.diagnostics.push({
        code: 'INS_ENFORCE_COMPILED_TARGET_UNBOUND',
        targetId: null,
        packageName: target.packageName,
        version: target.version,
        bindingDiagnostics: binding?.diagnostics ?? [],
        message: `Changed compiled target ${target.packageName} ${target.version ?? '(wildcard)'} ${JSON.stringify(target.versionCodes)} (${kind}) is not sufficiently bound: ${target.version === null ? 'wildcard versions are unknown; ' : ''}${expandedVariant && target.versionCodes === null ? 'expanded variant scope is not enumerable; ' : ''}${addedVariants.length && !variantsBound ? `added or replaced variants lack matching accepted, version-exclusive evidence: ${JSON.stringify(addedVariants)}; ` : ''}binding=${binding?.status ?? 'missing'}, accepted observations=${binding?.observations.accepted ?? 0}.`,
        remediation:
          'Provide accepted version-specific observations for the exact compiled target; do not infer wildcard versions.',
      });
    }
  }
  const baseById = new Map(base.map((target) => [target.id, target]));
  const currentById = new Map(current.map((target) => [target.id, target]));
  for (const previous of base) {
    const next = currentById.get(previous.id);
    if (
      !next ||
      next.packageName !== previous.packageName ||
      next.version !== previous.version ||
      next.variant !== previous.variant
    ) {
      report.diagnostics.push({
        code: next
          ? 'INS_ENFORCE_MANIFEST_ID_REUSED'
          : 'INS_ENFORCE_MANIFEST_TARGET_REMOVED',
        targetId: previous.id,
        packageName: previous.packageName,
        version: previous.version,
        message: next
          ? `Manifest target ${previous.id} was reused for a different exact identity.`
          : `Base manifest target ${previous.id} was removed from the current manifest.`,
        remediation:
          'Preserve exact historical target identities and regenerate the complete manifest.',
      });
    }
  }
  const metadataTargets = new Set(
    options.report.inventory.targets.map((target) =>
      JSON.stringify([target.packageName, target.version]),
    ),
  );
  const missingResearch = new Set(
    options.report.diagnostics
      .filter((diagnostic) => diagnostic.code === 'INS004')
      .map((diagnostic) =>
        JSON.stringify([diagnostic.packageName, diagnostic.version]),
      ),
  );
  for (const target of current) {
    const before = baseById.get(target.id);
    const changed =
      before === undefined ||
      before.sourceRevision !== target.sourceRevision ||
      before.metadataSha256 !== target.metadataSha256;
    if (!changed) continue;
    const key = JSON.stringify([target.packageName, target.version]);
    const status = !metadataTargets.has(key)
      ? 'not-in-metadata'
      : missingResearch.has(key)
        ? 'research-missing'
        : 'research-present';
    report.changedTargets.push({
      id: target.id,
      packageName: target.packageName,
      version: target.version,
      sourceRevision: target.sourceRevision,
      metadataSha256: target.metadataSha256,
      baseSourceRevision: before?.sourceRevision ?? null,
      baseMetadataSha256: before?.metadataSha256 ?? null,
      status,
    });
    if (status === 'research-missing')
      report.diagnostics.push({
        code: 'INS_ENFORCE_CHANGED_TARGET_RESEARCH_MISSING',
        targetId: target.id,
        packageName: target.packageName,
        version: target.version,
        message: `Changed target ${target.id} (${target.packageName} ${target.version}) has no accepted version-specific research; sourceRevision ${target.sourceRevision} and metadataSha256 ${target.metadataSha256 ?? 'null'} differ from the base manifest.`,
        remediation:
          'Add version-specific evidence and an independent accepted decision for this exact target, then rerun.',
      });
  }
  const changedIdentities = [
    ...report.compiledChanges,
    ...report.changedTargets,
  ];
  for (const [label, manifest] of [
    ['base', baseManifest],
    ['current', currentManifest],
  ] as const) {
    for (const item of manifest.unresolved) {
      if (
        !changedIdentities.some(
          (target) =>
            (item.packageName === null ||
              item.packageName === target.packageName) &&
            (item.version === null ||
              target.version === null ||
              item.version === target.version),
        )
      )
        continue;
      report.diagnostics.push({
        code: 'INS_ENFORCE_DISCOVERY_UNRESOLVED',
        targetId: null,
        packageName: item.packageName,
        version: item.version,
        message: `${label} manifest discovery item ${item.id} (${item.code}) may affect changed target scope: ${item.reason}`,
        remediation:
          'Resolve the discovery ambiguity for the changed scope and regenerate the manifest.',
      });
    }
  }
  report.blocking = report.diagnostics.length;
  report.ok = report.blocking === 0;
  return report;
}

function main(): void {
  const args = process.argv.slice(2);
  const paths = new Map<string, string>();
  const historicalPaths = new Map<string, string>();
  let enforceChanged = false;
  for (let i = 0; i < args.length;) {
    const option = args[i];
    if (option === '--enforce-changed') {
      if (enforceChanged) throw new UsageError(usage);
      enforceChanged = true;
      i += 1;
      continue;
    }
    const value = args[i + 1];
    if (!value || value.startsWith('--')) throw new UsageError(usage);
    if (option === '--historical-metadata') {
      const separator = value.indexOf('=');
      const digest = value.slice(0, separator);
      const path = value.slice(separator + 1);
      if (separator < 0 || !/^[0-9a-f]{64}(?![\s\S])/.test(digest) || !path)
        throw new UsageError(
          '--historical-metadata must be <lowercase sha256>=<path>',
        );
      if (historicalPaths.has(digest))
        throw new UsageError(`Duplicate historical metadata digest: ${digest}`);
      historicalPaths.set(digest, path);
    } else {
      if (
        (option !== '--metadata' &&
          option !== '--dataset' &&
          option !== '--manifest' &&
          option !== '--base' &&
          option !== '--base-metadata' &&
          option !== '--base-metadata-revision' &&
          option !== '--channel') ||
        paths.has(option)
      )
        throw new UsageError(usage);
      paths.set(option, value);
    }
    i += 2;
  }
  const metadata = paths.get('--metadata');
  const dataset = paths.get('--dataset');
  if (!metadata || !dataset) throw new UsageError(usage);
  const base = paths.get('--base');
  if (enforceChanged && !base) throw new UsageError(usage);
  if (base && !enforceChanged) throw new UsageError(usage);
  if (base !== undefined && !/^[0-9a-f]{40}$/.test(base))
    throw new UsageError(
      '--base must be a full lowercase 40-hex commit; enforcement fails closed.',
    );
  const baseMetadataPath = paths.get('--base-metadata');
  const baseMetadataRevision = paths.get('--base-metadata-revision');
  const channel = paths.get('--channel');
  if (
    enforceChanged &&
    (!baseMetadataPath || !baseMetadataRevision || !channel)
  )
    throw new UsageError(
      'Enforcement requires --base-metadata, --base-metadata-revision and --channel stable|dev.',
    );
  if (!enforceChanged && (baseMetadataPath || baseMetadataRevision || channel))
    throw new UsageError(usage);
  if (
    baseMetadataRevision !== undefined &&
    (!/^[0-9a-f]{40}$/.test(baseMetadataRevision) ||
      baseMetadataRevision !== base)
  )
    throw new UsageError(
      '--base-metadata-revision must be the same full lowercase 40-hex SHA as --base; caller-supplied inputs do not authenticate provenance.',
    );
  if (channel !== undefined && channel !== 'stable' && channel !== 'dev')
    throw new UsageError('--channel must be stable or dev.');
  const manifestPath =
    paths.get('--manifest') ??
    join(dataset, 'historical', 'backfill-manifest.json');
  const historicalMetadata = new Map<string, Uint8Array>();
  for (const [digest, path] of historicalPaths) {
    const bytes = readFileSync(path);
    if (createHash('sha256').update(bytes).digest('hex') !== digest)
      throw new Error(`Historical metadata does not match digest: ${digest}`);
    historicalMetadata.set(digest, bytes);
  }
  const metadataBytes = readFileSync(metadata);
  const report = validateResearch({
    datasetRoot: dataset,
    metadataBytes,
    freshness: 'fresh-compiled',
    historicalMetadata,
  });
  const errors = report.diagnostics.filter(
    (diagnostic) => diagnostic.severity === 'error',
  ).length;
  const warnings = report.diagnostics.filter(
    (diagnostic) => diagnostic.severity === 'warning',
  ).length;
  const warningStageBlockingErrors = report.diagnostics.filter(
    (diagnostic) =>
      diagnostic.severity === 'error' &&
      !(
        diagnostic.code === 'INS014' &&
        diagnostic.packageName === null &&
        diagnostic.version === null &&
        diagnostic.message === authorizationLimitation
      ),
  ).length;
  const enforcement =
    enforceChanged &&
    base !== undefined &&
    baseMetadataPath &&
    baseMetadataRevision &&
    (channel === 'stable' || channel === 'dev')
      ? enforceChangedTargets({
          base,
          manifestPath,
          report,
          baseMetadataPath,
          baseMetadataRevision,
          dataset,
          channel,
          metadataBytes,
        })
      : null;
  process.stdout.write(
    canonicalJson({
      stage: enforcement
        ? 'changed-target-enforcement'
        : 'pre-baseline-inventory',
      limitations:
        'Warning-stage inventory only: the global INS014 authorization error remains an error and is excluded only from warning-stage blocking errors. INS014 remains blocking for normal commands. No baseline, policy, research, provenance, freshness, or publication eligibility is authenticated or accepted by this command; metadata freshness is caller-labelled.' +
        (enforcement
          ? ' Changed-target enforcement compares compiled targets and manifest revisions against caller-supplied base inputs; matching revisions do not authenticate base provenance. First historical provenance does not establish current source freshness. Candidate sourceRevision and closureFingerprint are unverified claims, not proof of source freshness or closure. Documented candidates describe only the compiled-default configuration and are not accepted coverage, human approval, publication eligibility or proof of source truth; null predicates do not prove other option selections. Binding records do not authenticate reviewer identity, evidence or source truth, source closure, final maintainer approval, or publication eligibility; version-level research is not artifact-byte or variant verification.'
          : ''),
      errors,
      warnings,
      warningStageBlockingErrors,
      ...(enforcement ? { enforcement } : {}),
      report,
    }),
  );
  if (warningStageBlockingErrors || (enforcement !== null && !enforcement.ok))
    process.exitCode = exitCode.blocking;
}

try {
  main();
} catch (error) {
  process.stderr.write(
    `insights pre-baseline inventory: ${error instanceof Error ? error.message : String(error)}\n`,
  );
  process.exitCode =
    error instanceof UsageError ? exitCode.usage : exitCode.blocking;
}

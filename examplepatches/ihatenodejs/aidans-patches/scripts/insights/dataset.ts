import {
  constants,
  closeSync,
  existsSync,
  lstatSync,
  mkdirSync,
  openSync,
  readFileSync,
  readdirSync,
  renameSync,
  rmdirSync,
  rmSync,
  unlinkSync,
  writeFileSync,
} from 'node:fs';
import { isAbsolute, join, relative, resolve, sep } from 'node:path';
import { createHash } from 'node:crypto';
import { canonicalJson } from './canonical';
import { packageSlug, versionSlug } from './ids';
import { createRegistry } from './registry';
import { validateDocument } from './validate';
import type {
  ArtifactIdentity,
  Coverage,
  CoverageDocument,
  Implementation,
  ImplementationRegistry,
  InsightsDocument,
  Provider,
  ProviderRegistry,
  Taxonomy,
} from './types';

/** Local consistency is not external authenticity, metadata applicability, freshness,
 * publication eligibility, or a comparison to a trusted Git base/head. */
export interface Dataset {
  providers: ProviderRegistry;
  implementations: ImplementationRegistry;
  taxonomy: Taxonomy;
  registry: {
    findProvider(query: string): Provider;
    findImplementation(query: string): Implementation;
    lookup(
      query: string,
    ): (
      | { type: 'provider'; value: Provider }
      | { type: 'implementation'; value: Implementation }
    )[];
  };
  documents: ReadonlyMap<string, InsightsDocument>;
}

function fail(message: string): never {
  throw new Error(`Invalid insights dataset: ${message}`);
}
function safeRelative(path: string): string {
  if (
    !path ||
    isAbsolute(path) ||
    path.includes('\\') ||
    path.split('/').some((part) => !part || part === '.' || part === '..')
  )
    fail(`unsafe path ${path}`);
  return path;
}
function checkPath(root: string, path: string, missing = false): string {
  safeRelative(path);
  let current = root;
  for (const part of path.split('/')) {
    current = join(current, part);
    try {
      if (lstatSync(current).isSymbolicLink()) fail(`symlink ${path}`);
    } catch (error) {
      if (missing && (error as NodeJS.ErrnoException).code === 'ENOENT') break;
      throw error;
    }
  }
  if (relative(root, current).startsWith(`..${sep}`))
    fail(`escaping path ${path}`);
  return join(root, ...path.split('/'));
}
function rootPath(path: string): string {
  const root = resolve(path);
  const stat = lstatSync(root);
  if (stat.isSymbolicLink() || !stat.isDirectory())
    fail('root must be a real directory');
  return root;
}
function entries(root: string, path: string): string[] {
  const target = checkPath(root, path, true);
  if (!existsSync(target)) return [];
  if (!lstatSync(target).isDirectory()) fail(`expected directory ${path}`);
  return readdirSync(target).sort();
}
function readDocument(root: string, path: string): InsightsDocument {
  const target = checkPath(root, path);
  const fd = openSync(target, constants.O_RDONLY | (constants.O_NOFOLLOW ?? 0));
  let bytes: string;
  try {
    bytes = readFileSync(fd, 'utf8');
  } finally {
    closeSync(fd);
  }
  let input: unknown;
  try {
    input = JSON.parse(bytes);
  } catch {
    return fail(`${path}: invalid JSON`);
  }
  const document = validateDocument(input);
  if (bytes !== canonicalJson(document)) fail(`${path}: non-canonical JSON`);
  return document;
}
function paths(root: string): string[] {
  const result = [
    'registry/providers.json',
    'registry/implementations.json',
    'registry/taxonomy.json',
  ];
  for (const pkg of entries(root, 'apps')) {
    packageSlug(pkg);
    const base = `apps/${pkg}`;
    for (const name of entries(root, base)) {
      const path = `${base}/${name}`;
      const stat = lstatSync(checkPath(root, path));
      if (stat.isDirectory()) {
        const names = entries(root, path);
        if (names.length !== 1 || names[0] !== 'observations.json')
          fail(`${path}: expected observations.json only`);
        result.push(`${path}/observations.json`);
      } else if (
        stat.isFile() &&
        (name === 'coverage.json' || name === 'coverage-candidates.json')
      )
        result.push(path);
      else fail(`unexpected dataset path ${path}`);
    }
  }
  return result;
}
function expectedPath(doc: InsightsDocument): string {
  switch (doc.documentType) {
    case 'provider-registry':
      return 'registry/providers.json';
    case 'implementation-registry':
      return 'registry/implementations.json';
    case 'taxonomy':
      return 'registry/taxonomy.json';
    case 'observations':
      return `apps/${doc.packageName}/${versionSlug(doc.versionName)}/observations.json`;
    case 'app-coverage':
      return `apps/${doc.packageName}/coverage.json`;
    case 'coverage-candidates':
      return `apps/${doc.packageName}/coverage-candidates.json`;
  }
}
function conflictingArtifacts(
  a: ArtifactIdentity,
  b: ArtifactIdentity,
): boolean {
  if (!a.artifactDigest || a.artifactDigest !== b.artifactDigest) return false;
  if (
    a.packageName !== b.packageName ||
    a.versionName !== b.versionName ||
    (a.versionCode !== null &&
      b.versionCode !== null &&
      a.versionCode !== b.versionCode)
  )
    return true;
  if (!a.splitSet || !b.splitSet) return false;
  const [baseA, ...splitsA] = a.splitSet;
  const [baseB, ...splitsB] = b.splitSet;
  if (baseA.sha256 && baseB.sha256 && baseA.sha256 !== baseB.sha256)
    return true;
  const knownA = new Map(
    splitsA
      .filter((split) => split.name !== null)
      .map((split) => [split.name, split.sha256]),
  );
  const knownB = new Map(
    splitsB
      .filter((split) => split.name !== null)
      .map((split) => [split.name, split.sha256]),
  );
  for (const [name, hash] of knownA) {
    const other = knownB.get(name);
    if (hash && other && hash !== other) return true;
  }
  if (knownA.size === splitsA.length && knownB.size === splitsB.length) {
    if (
      knownA.size !== knownB.size ||
      [...knownA.keys()].some((name) => !knownB.has(name))
    )
      return true;
  }
  return false;
}
function assemble(
  root: string,
  override?: { path: string; document: InsightsDocument },
): Dataset {
  const allPaths = new Set(paths(root));
  if (override) allPaths.add(override.path);
  const documents = new Map<string, InsightsDocument>();
  const packages = new Map<string, string>();
  const versions = new Map<string, string>();
  const ids = new Map<string, string>();
  for (const path of [...allPaths].sort()) {
    const document =
      override?.path === path ? override.document : readDocument(root, path);
    if (expectedPath(document) !== path)
      fail(
        `${path}: document/directory mismatch (expected ${expectedPath(document)})`,
      );
    if ('packageName' in document) {
      const slug = packageSlug(document.packageName);
      const previous = packages.get(slug);
      if (previous && previous !== document.packageName)
        fail(`package slug collision: ${previous} and ${document.packageName}`);
      packages.set(slug, document.packageName);
    }
    if (document.documentType === 'observations') {
      const key = `${document.packageName}/${versionSlug(document.versionName)}`;
      const previous = versions.get(key);
      if (previous && previous !== document.versionName)
        fail(`version slug collision at ${key}`);
      versions.set(key, document.versionName);
    }
    documents.set(path, document);
    const records =
      document.documentType === 'observations'
        ? [...document.observations, ...document.decisions]
        : document.documentType === 'app-coverage'
          ? [
              ...document.coverage,
              ...document.carryForwards,
              ...document.decisions,
            ]
          : document.documentType === 'coverage-candidates'
            ? document.candidates
            : [];
    for (const record of records) {
      const previous = ids.get(record.id);
      if (previous)
        fail(`duplicate ID ${record.id} in ${previous} and ${path}`);
      ids.set(record.id, path);
    }
  }
  const providers = documents.get('registry/providers.json');
  const implementations = documents.get('registry/implementations.json');
  const taxonomy = documents.get('registry/taxonomy.json');
  if (
    providers?.documentType !== 'provider-registry' ||
    implementations?.documentType !== 'implementation-registry' ||
    taxonomy?.documentType !== 'taxonomy'
  )
    fail('missing registry documents');
  const registry = createRegistry(providers, implementations);
  const providerIds = new Set(providers.providers.map((p) => p.id));
  const implementationIds = new Set(
    implementations.implementations.map((p) => p.id),
  );
  for (const implementation of implementations.implementations)
    if (
      implementation.providerId !== null &&
      !providerIds.has(implementation.providerId)
    )
      fail(
        `${implementation.id}: unknown provider ${implementation.providerId}`,
      );
  const artifacts = new Map<string, ArtifactIdentity[]>();
  for (const [path, doc] of documents)
    if (doc.documentType === 'observations') {
      for (const observation of doc.observations) {
        if (
          observation.implementationId !== null &&
          !implementationIds.has(observation.implementationId)
        )
          fail(
            `${observation.id}: unknown implementation ${observation.implementationId}`,
          );
        const artifact = observation.artifact;
        if (artifact?.artifactDigest) {
          const sameDigest = artifacts.get(artifact.artifactDigest) ?? [];
          if (sameDigest.some((other) => conflictingArtifacts(other, artifact)))
            fail(`${path}: conflicting artifact variants`);
          sameDigest.push(artifact);
          artifacts.set(artifact.artifactDigest, sameDigest);
        }
      }
    }
  return { providers, implementations, taxonomy, registry, documents };
}

/** Read canonical data without writing or requiring write access. The dataset
 * root and its ancestors must be trusted and not modifiable by unrelated
 * processes during the call: pathname checks are not race-proof. */
export function loadDataset(path: string): Dataset {
  return assemble(rootPath(path));
}

function appendOnly(previous: InsightsDocument, next: InsightsDocument): void {
  if (previous.documentType !== next.documentType)
    fail('document type cannot change');
  const oldObject = previous as unknown as Record<string, unknown>;
  const newObject = next as unknown as Record<string, unknown>;
  for (const [key, value] of Object.entries(oldObject)) {
    const updated = newObject[key];
    if (!Array.isArray(value)) {
      if (canonicalJson(value) !== canonicalJson(updated))
        fail(`${key}: existing document identity cannot change`);
      continue;
    }
    if (!Array.isArray(updated)) fail(`${key}: records removed`);
    // All persisted arrays at this level are collections of immutable records.
    for (const oldEntry of value) {
      const oldRecord = oldEntry as Record<string, unknown>;
      let match: unknown;
      if (typeof oldRecord.id === 'string')
        match = updated.find(
          (entry: Record<string, unknown>) => entry.id === oldRecord.id,
        );
      else
        match = updated.find(
          (entry: unknown) => canonicalJson(entry) === canonicalJson(oldEntry),
        );
      if (!match) fail(`${key}: existing record removed`);
      if (key === 'coverage' && previous.documentType === 'app-coverage') {
        const before = oldRecord;
        const after = match as Record<string, unknown>;
        const { supersededBy: oldPointer, ...oldRest } = before;
        const { supersededBy: newPointer, ...newRest } = after;
        if (
          canonicalJson(oldRest) !== canonicalJson(newRest) ||
          (oldPointer !== newPointer &&
            (oldPointer !== null ||
              typeof newPointer !== 'string' ||
              (previous as CoverageDocument).coverage.some(
                (record) => record.id === newPointer,
              )))
        )
          fail(`${key}: illegal mutation of ${before.id}`);
      } else if (canonicalJson(oldEntry) !== canonicalJson(match))
        fail(`${key}: existing record edited`);
    }
    // Record sequences never go backwards, even when display order differs.
    if (['observations', 'coverage', 'candidates'].includes(key)) {
      const seq = (record: { id: string }) =>
        BigInt(record.id.slice(record.id.lastIndexOf('-') + 1));
      const oldIds = new Set(value.map((entry: { id: string }) => entry.id));
      const max = value.reduce(
        (n: bigint, entry: { id: string }) => (seq(entry) > n ? seq(entry) : n),
        0n,
      );
      for (const entry of updated as { id: string }[])
        if (!oldIds.has(entry.id) && seq(entry) <= max)
          fail(`${key}: sequence must increase`);
    }
  }
}

/** Atomically publish one canonical document; writers serialize through a root
 * lock. The root and its ancestors must be trusted and not concurrently
 * modifiable by unrelated processes: lstat cannot prevent parent-symlink swaps.
 * This compares working files, not a trusted Git base or head.
 *
 * Staging stays inside the lock, outside scanned dataset trees. Every missing
 * directory subtree is fully prepared before atomic publication, so readers
 * never see an incomplete package or version. Rename requires staging and the
 * destination to share a filesystem; a cross-device error aborts. A crash can
 * leave a lock and staged files. Readers ignore them; writers fail closed.
 * Recovery is manual: first establish that no writer is running, inspect the
 * lock and destination, then remove the abandoned lock. Never remove a lock
 * merely because it appears old. No durability against power loss is claimed.
 *
 * onStaged is an optional trusted coordination hook; throwing aborts and cleans
 * the write. */
export function writeDatasetDocument(
  path: string,
  document: InsightsDocument,
  onStaged?: () => void,
): void {
  const root = rootPath(path);
  const lock = join(root, '.insights-write.lock');
  mkdirSync(lock);
  let temp: string | undefined;
  let stageDirectory: string | undefined;
  try {
    const valid = validateDocument(document);
    const targetPath = safeRelative(expectedPath(valid));
    const target = checkPath(root, targetPath, true);
    const before = assemble(root);
    const old = before.documents.get(targetPath);
    if (old) appendOnly(old, valid);
    if (
      old &&
      old.documentType === 'observations' &&
      valid.documentType === 'observations' &&
      old.versionName !== valid.versionName
    )
      fail('version slug collision');
    assemble(root, { path: targetPath, document: valid });
    const parts = targetPath.split('/');
    const parents = parts.slice(0, -1);
    const firstMissing = parents.findIndex(
      (_, index) => !existsSync(join(root, ...parents.slice(0, index + 1))),
    );
    const destination =
      firstMissing < 0
        ? target
        : join(root, ...parents.slice(0, firstMissing + 1));
    if (firstMissing < 0) {
      temp = join(lock, 'document.json');
    } else {
      stageDirectory = join(lock, 'tree');
      const nested = parents.slice(firstMissing + 1);
      mkdirSync(join(stageDirectory, ...nested), { recursive: true });
      temp = join(stageDirectory, ...nested, parts[parts.length - 1]);
    }
    writeFileSync(temp, canonicalJson(valid), {
      encoding: 'utf8',
      flag: 'wx',
      mode: 0o600,
    });
    checkPath(root, targetPath, true);
    onStaged?.();
    if (old) {
      if (canonicalJson(readDocument(root, targetPath)) !== canonicalJson(old))
        fail(`${targetPath}: changed during write`);
    } else if (existsSync(destination))
      fail(`${targetPath}: appeared during write`);
    renameSync(stageDirectory ?? temp, destination);
  } finally {
    // Cleanup failure retains the lock for inspection and recovery.
    if (stageDirectory && existsSync(stageDirectory))
      rmSync(stageDirectory, { recursive: true });
    else if (temp && existsSync(temp)) unlinkSync(temp);
    rmdirSync(lock);
  }
}

export interface CoverageInputs {
  metadataBytes: Uint8Array;
  sourceRevision: string;
  closureFingerprint: string;
  targetVersion: string;
  /** Optional caller-supplied identity; matching it does not authenticate an artifact. */
  targetAbi?: string;
  targetVersionCode?: number;
}

/** Checks exact metadata bytes and the selected target; source closure, artifact
 * identity, release authenticity, review, and publication remain unverified. */
export function checkCoverageInputs(
  record: Coverage,
  inputs: CoverageInputs | null,
): 'unverified' | 'metadata-matches-source-unverified' {
  if (inputs === null) return 'unverified';
  if (
    !/^[0-9a-f]{40}(?![\s\S])/.test(inputs.sourceRevision) ||
    !/^[0-9a-f]{64}(?![\s\S])/.test(inputs.closureFingerprint)
  )
    fail('invalid caller-provided coverage inputs');
  const digest = createHash('sha256')
    .update(inputs.metadataBytes)
    .digest('hex');
  if (
    record.metadataSha256 !== digest ||
    record.sourceRevision !== inputs.sourceRevision ||
    record.closureFingerprint !== inputs.closureFingerprint
  )
    fail(`${record.id}: stale coverage bindings`);
  let metadata: { version?: unknown; patches?: unknown };
  try {
    metadata = JSON.parse(
      new TextDecoder('utf-8', { fatal: true }).decode(inputs.metadataBytes),
    );
  } catch {
    return fail(`${record.id}: invalid metadata JSON`);
  }
  if (
    !metadata ||
    metadata.version !== record.bundleVersion ||
    !Array.isArray(metadata.patches)
  )
    fail(`${record.id}: invalid metadata version or patch list`);
  const matches: {
    patch: Record<string, unknown>;
    pkg: Record<string, unknown>;
  }[] = [];
  for (const patch of metadata.patches) {
    if (
      !patch ||
      typeof patch !== 'object' ||
      patch.name !== record.patchId ||
      !Array.isArray(patch.compatiblePackages)
    )
      continue;
    for (const pkg of patch.compatiblePackages)
      if (
        pkg &&
        typeof pkg === 'object' &&
        pkg.packageName === record.packageName
      )
        matches.push({ patch, pkg });
  }
  if (matches.length !== 1)
    fail(`${record.id}: missing or ambiguous package-qualified patch`);
  const { patch, pkg } = matches[0];
  if (
    !Array.isArray(pkg.targets) ||
    pkg.targets.some((target: unknown) => {
      if (
        !target ||
        typeof target !== 'object' ||
        Array.isArray(target) ||
        !('version' in target) ||
        !(
          target.version === null ||
          (typeof target.version === 'string' &&
            target.version.trim().length > 0 &&
            target.version.isWellFormed())
        ) ||
        !('versionCodes' in target)
      )
        return true;
      const codes = target.versionCodes;
      return (
        codes !== null &&
        (typeof codes !== 'object' ||
          Array.isArray(codes) ||
          Object.keys(codes).length === 0 ||
          Object.entries(codes).some(
            ([abi, code]) =>
              !abi.trim() ||
              !abi.isWellFormed() ||
              !Number.isSafeInteger(code) ||
              (code as number) < 0,
          ))
      );
    })
  )
    fail(`${record.id}: invalid metadata targets`);
  const targets: (string | null)[] = pkg.targets.map(
    (target: { version: string | null }) => target.version,
  );
  if (new Set(targets).size !== targets.length)
    fail(`${record.id}: ambiguous metadata targets`);
  if (
    !inputs.targetVersion.trim() ||
    !inputs.targetVersion.isWellFormed() ||
    !targets.includes(inputs.targetVersion) ||
    (record.appliesToVersions !== 'all-declared' &&
      (!record.appliesToVersions.includes(inputs.targetVersion) ||
        record.appliesToVersions.some((version) => !targets.includes(version))))
  )
    fail(`${record.id}: target version is not covered by bound metadata`);
  if (
    (inputs.targetAbi === undefined) !==
      (inputs.targetVersionCode === undefined) ||
    (inputs.targetAbi !== undefined &&
      (typeof inputs.targetAbi !== 'string' ||
        !inputs.targetAbi.trim() ||
        !inputs.targetAbi.isWellFormed() ||
        typeof inputs.targetVersionCode !== 'number' ||
        !Number.isSafeInteger(inputs.targetVersionCode) ||
        inputs.targetVersionCode < 0))
  )
    fail(`${record.id}: invalid caller-provided target identity`);
  if (inputs.targetAbi !== undefined) {
    const target = pkg.targets.find(
      (item: { version: string | null }) =>
        item.version === inputs.targetVersion,
    ) as { versionCodes: Record<string, number> | null };
    if (
      target.versionCodes !== null &&
      (!Object.hasOwn(target.versionCodes, inputs.targetAbi) ||
        target.versionCodes[inputs.targetAbi] !== inputs.targetVersionCode)
    )
      fail(
        `${record.id}: target version code is not covered by bound metadata`,
      );
  }
  if (record.optionPredicate !== null) {
    if (!Array.isArray(patch.options))
      fail(`${record.id}: missing patch options`);
    for (const selection of record.optionPredicate) {
      const options = patch.options.filter(
        (option: unknown) =>
          option &&
          typeof option === 'object' &&
          'key' in option &&
          option.key === selection.key,
      );
      if (options.length !== 1)
        fail(`${record.id}: missing or ambiguous option ${selection.key}`);
      const option = options[0] as { type?: unknown; values?: unknown };
      const type =
        option.type === 'kotlin.Boolean'
          ? 'boolean'
          : option.type === 'kotlin.String'
            ? 'string'
            : null;
      if (
        !type ||
        typeof selection.value !== type ||
        (option.values !== null &&
          (typeof option.values !== 'object' ||
            Array.isArray(option.values) ||
            Object.values(option.values).some(
              (value) => typeof value !== type,
            ) ||
            !Object.values(option.values).includes(selection.value)))
      )
        fail(`${record.id}: incompatible option ${selection.key}`);
    }
  }
  return 'metadata-matches-source-unverified';
}

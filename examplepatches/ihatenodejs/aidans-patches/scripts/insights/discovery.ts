// Read-only Git discovery for historical patch targets.
// Every value here is derived from committed Git objects; nothing is fetched, executed,
// inferred from the working tree, or produced by a model. Anything that cannot be
// parsed conservatively becomes a diagnostic instead of a guessed target.
import { createHash } from 'node:crypto';
import { spawnSync } from 'node:child_process';
import type {
  CommitNode,
  DeclarationEvidence,
  DiscoveryDiagnostic,
  DiscoveryDiagnosticCode,
  DiscoveryReport,
  DiscoveryRequest,
  DocsEvidence,
  InventoryApp,
  InventorySnapshot,
  RepositoryScope,
  ScopedCommitEvidence,
} from './historical-types';
import type { Channel, LineRange } from './types';

const METADATA_DEFAULT = 'patches-list.json';
const RELEASE_SUBJECT = /^chore: Release (\S+) \[skip ci\]$/;
const PATCHES_ROOT = 'patches/src/main/kotlin/';
const KOTLIN_SUFFIX = '.kt';
const CONSTANTS_SUFFIX = '/shared/Constants.kt';
const DOCS_FILE = /^docs\/[^/]+\/(?:patches|architecture)\.md$/;
const PACKAGE_NAME = /^[a-z][a-z0-9_]*(?:\.[A-Za-z][A-Za-z0-9_]*)+$/;
const VERSION_LITERAL_SOURCE = '\\d+(?:\\.\\d+)+(?:[-+][0-9A-Za-z.-]+)*';
const SCOPED_ROOTS = ['patches/src/main/kotlin/', 'docs/'];

const compare = (a: string, b: string): number =>
  Buffer.compare(Buffer.from(a), Buffer.from(b));
const compareNullable = (a: string | null, b: string | null): number =>
  a === b ? 0 : a === null ? -1 : b === null ? 1 : compare(a, b);

function git(root: string, args: string[], input?: string): Buffer {
  const result = spawnSync('git', args, {
    cwd: root,
    input,
    maxBuffer: 256 * 1024 * 1024,
    env: {
      ...process.env,
      GIT_NO_REPLACE_OBJECTS: '1',
      GIT_OPTIONAL_LOCKS: '0',
      GIT_NO_LAZY_FETCH: '1',
    },
  });
  if (result.error || result.status !== 0)
    throw new Error(
      `Git read failed: ${result.error?.message ?? result.stderr.toString('utf8').trim()}`,
    );
  return result.stdout;
}

interface CheckedObject {
  oid: string;
  type: string;
}

/** Resolve object names and detect absent or unreachable objects without reading content. */
function batchCheck(
  root: string,
  specs: string[],
): Array<CheckedObject | null> {
  if (specs.length === 0) return [];
  const output = git(
    root,
    ['cat-file', '--batch-check'],
    `${specs.join('\n')}\n`,
  ).toString('utf8');
  const lines = output.split('\n');
  return specs.map((spec, index) => {
    const line = lines[index];
    if (line === undefined || line === '' || line.endsWith(' missing'))
      return null;
    const parts = line.split(' ');
    if (
      parts.length !== 3 ||
      !/^[0-9a-f]{40}$/.test(parts[0]) ||
      !/^\d+$/.test(parts[2])
    )
      throw new Error(`Unexpected git cat-file output for ${spec}`);
    return { oid: parts[0], type: parts[1] };
  });
}

/** Read verified objects through one batch process, preserving raw bytes. */
function readBlobs(root: string, oids: string[]): Map<string, Buffer> {
  const blobs = new Map<string, Buffer>();
  if (oids.length === 0) return blobs;
  const output = git(root, ['cat-file', '--batch'], `${oids.join('\n')}\n`);
  let offset = 0;
  while (offset < output.length) {
    const newline = output.indexOf(0x0a, offset);
    if (newline < 0) throw new Error('Unexpected git cat-file batch output');
    const header = output.subarray(offset, newline).toString('utf8');
    const parts = header.split(' ');
    offset = newline + 1;
    if (parts.length !== 3 || !/^\d+$/.test(parts[2])) continue;
    const size = Number(parts[2]);
    const end = offset + size;
    if (!Number.isSafeInteger(size) || end > output.length)
      throw new Error('Unexpected git cat-file batch size');
    if (parts[1] === 'blob') blobs.set(parts[0], output.subarray(offset, end));
    offset = end + 1;
  }
  return blobs;
}

interface TreeEntry {
  mode: string;
  type: string;
  oid: string;
}
type Tree = Map<string, TreeEntry>;

function treeOf(root: string, revision: string): Tree {
  const bytes = git(root, ['ls-tree', '-r', '-z', '--full-tree', revision]);
  const entries = new TextDecoder('utf-8', { fatal: true })
    .decode(bytes)
    .split('\0');
  const tree: Tree = new Map();
  for (const entry of entries) {
    if (!entry) continue;
    const match = /^(\d{6}) (\w+) ([0-9a-f]{40})\t([\s\S]+)$/.exec(entry);
    if (!match) throw new Error('Malformed Git tree entry');
    tree.set(match[4], { mode: match[1], type: match[2], oid: match[3] });
  }
  return tree;
}

function commitsOf(root: string, headRevision: string): CommitNode[] {
  const output = git(root, [
    'log',
    '--reverse',
    '--topo-order',
    '--format=%H%x00%T%x00%P%x00%ct%x00%s',
    headRevision,
  ]).toString('utf8');
  return output
    .split('\n')
    .filter((line) => line.length > 0)
    .map((line, commitIndex) => {
      const fields = line.split('\0');
      if (fields.length !== 5) throw new Error('Malformed Git commit listing');
      const [oid, tree, parents, commitTime, subject] = fields;
      const release = RELEASE_SUBJECT.exec(subject);
      const releaseVersion = release ? release[1] : null;
      return {
        oid,
        tree,
        parents: parents ? parents.split(' ') : [],
        subject,
        commitIndex,
        commitTime: Number(commitTime),
        isReleaseCommit: release !== null,
        releaseVersion,
        releaseChannel:
          releaseVersion === null
            ? null
            : releaseVersion.includes('-dev')
              ? ('dev' as Channel)
              : ('stable' as Channel),
      };
    });
}

function refsOf(
  root: string,
  prefix: string,
): Array<{ name: string; oid: string }> {
  const output = git(root, [
    'for-each-ref',
    '--format=%(refname:short)%00%(objectname)%00%(*objectname)',
    prefix,
  ]).toString('utf8');
  return output
    .split('\n')
    .filter((line) => line.length > 0)
    .map((line) => {
      const [name, oid, peeled] = line.split('\0');
      return { name, oid: peeled ? peeled : oid };
    })
    .sort((a, b) => compare(a.name, b.name));
}

const lineOf = (text: string, offset: number): number => {
  let line = 1;
  for (let index = 0; index < offset; index++)
    if (text.charCodeAt(index) === 10) line += 1;
  return line;
};

function decodeKotlin(bytes: Buffer | undefined): string | null {
  if (!bytes) return null;
  try {
    return new TextDecoder('utf-8', { fatal: true }).decode(bytes);
  } catch {
    return null;
  }
}

/** Find the closing parenthesis of a Kotlin call, ignoring strings and comments. */
function matchingParen(text: string, open: number): number {
  let depth = 0;
  let quote: string | null = null;
  let lineComment = false;
  let blockComment = false;
  for (let index = open; index < text.length; index++) {
    const char = text[index];
    const next = text[index + 1];
    if (lineComment) {
      if (char === '\n') lineComment = false;
      continue;
    }
    if (blockComment) {
      if (char === '*' && next === '/') {
        blockComment = false;
        index += 1;
      }
      continue;
    }
    if (quote) {
      if (char === '\\') {
        index += 1;
        continue;
      }
      if (char === quote) quote = null;
      continue;
    }
    if (char === '/' && next === '/') {
      lineComment = true;
      index += 1;
      continue;
    }
    if (char === '/' && next === '*') {
      blockComment = true;
      index += 1;
      continue;
    }
    if (char === '"' || char === "'") {
      quote = char;
      continue;
    }
    if (char === '(') depth += 1;
    else if (char === ')') {
      depth -= 1;
      if (depth === 0) return index;
    }
  }
  return -1;
}

interface RawDeclaration {
  compatObject: string;
  packageExpr: string | null;
  versionExprs: Array<string | null>;
  lines: LineRange;
}

function extractDeclarations(text: string): RawDeclaration[] {
  const declarations: RawDeclaration[] = [];
  const pattern =
    /\b(?:const\s+)?val\s+(COMPATIBILITY_[A-Za-z0-9_]+)\s*=\s*Compatibility\s*\(/g;
  for (const match of text.matchAll(pattern)) {
    const open = match.index + match[0].length - 1;
    const close = matchingParen(text, open);
    if (close < 0) continue;
    const body = text.slice(open + 1, close);
    const packageField = /\bpackageName\s*=\s*([^,\n)]+)/.exec(body);
    const versionExprs: Array<string | null> = [];
    const targetPattern = /AppTarget\s*\(/g;
    for (const target of body.matchAll(targetPattern)) {
      const targetOpen = target.index + target[0].length - 1;
      const targetClose = matchingParen(body, targetOpen);
      if (targetClose < 0) {
        versionExprs.push(null);
        continue;
      }
      const targetBody = body.slice(targetOpen + 1, targetClose);
      const versionField = /\bversion\s*=\s*([^,\n)]+)/.exec(targetBody);
      versionExprs.push(versionField ? versionField[1].trim() : null);
    }
    declarations.push({
      compatObject: match[1],
      packageExpr: packageField ? packageField[1].trim() : null,
      versionExprs,
      lines: { start: lineOf(text, match.index), end: lineOf(text, close) },
    });
  }
  return declarations;
}

function constMapOf(text: string): Map<string, string | null> {
  const values = new Map<string, string | null>();
  const pattern =
    /\b(?:const\s+)?val\s+([A-Za-z_][A-Za-z0-9_]*)\s*(?::\s*String\s*)?=\s*"([^"\\\n]*)"/g;
  for (const match of text.matchAll(pattern)) {
    const [, name, value] = match;
    if (!values.has(name)) values.set(name, value);
    else if (values.get(name) !== value) values.set(name, null);
  }
  return values;
}

function resolveReference(
  expression: string,
  constants: Map<string, string | null>,
): string | null {
  const literal = /^"([^"\\]*)"$/.exec(expression);
  if (literal) return literal[1];
  if (/^[A-Za-z_][A-Za-z0-9_]*$/.test(expression)) {
    const value = constants.get(expression);
    return typeof value === 'string' ? value : null;
  }
  return null;
}

interface MetadataParse {
  version: string;
  apps: InventoryApp[];
  ambiguousCodes: Array<{
    packageName: string;
    version: string;
    codes: number[];
  }>;
}

type AccumulatedPackage = {
  codes: Map<string, Set<number>>;
  patchNames: Set<string>;
};

const isObject = (value: unknown): value is Record<string, unknown> =>
  value !== null && typeof value === 'object' && !Array.isArray(value);
const isText = (value: unknown): value is string =>
  typeof value === 'string' &&
  value.length > 0 &&
  /\S/u.test(value) &&
  value.isWellFormed();

function addTargets(entry: AccumulatedPackage, targets: unknown): boolean {
  if (!Array.isArray(targets)) return false;
  for (const target of targets) {
    if (!isObject(target) || !isText(target.version)) return false;
    const version = target.version as string;
    const codes = entry.codes.get(version) ?? new Set<number>();
    const rawCodes = target.versionCodes;
    if (rawCodes !== undefined && rawCodes !== null) {
      if (!isObject(rawCodes)) return false;
      for (const code of Object.values(rawCodes)) {
        if (!Number.isSafeInteger(code) || (code as number) < 0) return false;
        codes.add(code as number);
      }
    }
    entry.codes.set(version, codes);
  }
  return true;
}

/** Parse both generated inventory shapes; any other shape or malformed field is null. */
function parseMetadata(bytes: Buffer): MetadataParse | null {
  let value: unknown;
  try {
    value = JSON.parse(new TextDecoder('utf-8', { fatal: true }).decode(bytes));
  } catch {
    return null;
  }
  if (!isObject(value) || !isText(value.version)) return null;
  const version = value.version;
  const accumulated = new Map<string, AccumulatedPackage>();
  const ensure = (packageName: string): AccumulatedPackage => {
    const current = accumulated.get(packageName);
    if (current) return current;
    const created: AccumulatedPackage = {
      codes: new Map(),
      patchNames: new Set(),
    };
    accumulated.set(packageName, created);
    return created;
  };
  if (Array.isArray(value.apps)) {
    const seen = new Set<string>();
    for (const app of value.apps) {
      if (
        !isObject(app) ||
        !isText(app.packageName) ||
        !Array.isArray(app.targets)
      )
        return null;
      if (seen.has(app.packageName)) return null;
      seen.add(app.packageName);
      const entry = ensure(app.packageName);
      if (!addTargets(entry, app.targets)) return null;
      if (app.patchNames !== undefined) {
        if (
          !Array.isArray(app.patchNames) ||
          app.patchNames.some((name) => !isText(name))
        )
          return null;
        for (const name of app.patchNames as string[])
          entry.patchNames.add(name);
      }
    }
    if (value.patches !== undefined) {
      if (!Array.isArray(value.patches)) return null;
      for (const patch of value.patches) {
        if (!isObject(patch) || !isText(patch.name)) return null;
        if (patch.compatiblePackages === null) continue;
        if (!Array.isArray(patch.compatiblePackages)) return null;
        for (const pkg of patch.compatiblePackages) {
          if (!isObject(pkg) || !isText(pkg.packageName)) return null;
          const entry = accumulated.get(pkg.packageName);
          if (entry) entry.patchNames.add(patch.name as string);
        }
      }
    }
  } else if (Array.isArray(value.patches)) {
    for (const patch of value.patches) {
      if (!isObject(patch) || !isText(patch.name)) return null;
      if (patch.compatiblePackages === null) continue;
      if (!Array.isArray(patch.compatiblePackages)) return null;
      for (const pkg of patch.compatiblePackages) {
        if (
          !isObject(pkg) ||
          !isText(pkg.packageName) ||
          !Array.isArray(pkg.targets)
        )
          return null;
        const entry = ensure(pkg.packageName);
        entry.patchNames.add(patch.name as string);
        if (!addTargets(entry, pkg.targets)) return null;
      }
    }
  } else {
    return null;
  }
  const apps: InventoryApp[] = [];
  const ambiguousCodes: MetadataParse['ambiguousCodes'] = [];
  for (const packageName of [...accumulated.keys()].sort(compare)) {
    const entry = accumulated.get(packageName)!;
    const versions = [...entry.codes.keys()].sort(compare);
    const versionCodes: Record<string, number> = {};
    for (const version of versions) {
      const codes = [...(entry.codes.get(version) ?? [])].sort((a, b) => a - b);
      if (codes.length === 1) versionCodes[version] = codes[0];
      else if (codes.length > 1)
        ambiguousCodes.push({ packageName, version, codes });
    }
    apps.push({
      packageName,
      versions,
      versionCodes: Object.keys(versionCodes).length > 0 ? versionCodes : null,
      patchNames: [...entry.patchNames].sort(compare),
    });
  }
  ambiguousCodes.sort(
    (a, b) =>
      compare(a.packageName, b.packageName) || compare(a.version, b.version),
  );
  return { version, apps, ambiguousCodes };
}

interface DocsParse {
  versions: string[];
  packageNameHint: string | null;
  lines: LineRange | null;
}

function parseDocs(text: string, declared?: Set<string>): DocsParse {
  const lines = text.split(/\r?\n/);
  const versions = new Set<string>();
  const packages = new Set<string>();
  let start: number | null = null;
  let end: number | null = null;
  for (const [index, line] of lines.entries()) {
    for (const token of line.match(/`[^`\n]+`/g) ?? []) {
      const inner = token.slice(1, -1);
      if (!PACKAGE_NAME.test(inner)) continue;
      // Prefer package names declared by this revision's Kotlin sources when
      // available; docs also backtick library packages and decompiled symbols.
      if (declared && declared.size > 0 && !declared.has(inner)) continue;
      packages.add(inner);
    }
    const supports = /\bsupport(?:ed|s)?\b/i.test(line);
    const negated =
      supports &&
      /\b(?:not|no longer|never|unsupported|deprecated|removed)\b/i.test(line);
    if (!supports || negated) continue;
    const found = [
      ...line.matchAll(new RegExp(VERSION_LITERAL_SOURCE, 'g')),
    ].map((match) => match[0]);
    if (found.length === 0) continue;
    for (const version of found) versions.add(version);
    start = start ?? index + 1;
    end = index + 1;
  }
  return {
    versions: [...versions].sort(compare),
    packageNameHint: packages.size === 1 ? [...packages][0] : null,
    lines: start === null || end === null ? null : { start, end },
  };
}

interface RawScopeCommit {
  oid: string;
  paths: string[];
  renames: Array<{ from: string; to: string }>;
}

function rawScopedCommits(
  root: string,
  headRevision: string,
): RawScopeCommit[] {
  const output = git(root, [
    'log',
    '--reverse',
    '--topo-order',
    '--root',
    '--diff-merges=first-parent',
    '-M',
    '--name-status',
    '-z',
    '--format=%x01%H',
    headRevision,
  ]).toString('utf8');
  const commits: RawScopeCommit[] = [];
  for (const chunk of output.split('\x01').slice(1)) {
    const fields = chunk.split('\0');
    const oid = fields[0];
    const paths = new Set<string>();
    const renames: Array<{ from: string; to: string }> = [];
    let index = 1;
    while (index < fields.length) {
      let status = fields[index];
      index += 1;
      status = status.replace(/^\n+/, '');
      if (status === '') continue;
      if (/^[RC]/.test(status)) {
        const from = fields[index];
        const to = fields[index + 1];
        index += 2;
        if (!from || !to) throw new Error('Malformed Git rename entry');
        paths.add(from);
        paths.add(to);
        if (status.startsWith('R')) renames.push({ from, to });
      } else {
        const path = fields[index];
        index += 1;
        if (!path) throw new Error('Malformed Git name-status entry');
        paths.add(path);
      }
    }
    commits.push({ oid, paths: [...paths].sort(compare), renames });
  }
  return commits;
}

interface AppLocation {
  app: string;
  prefix: string;
}
const appLocationOf = (path: string): AppLocation | null => {
  if (!path.startsWith(PATCHES_ROOT)) return null;
  const rest = path.slice(PATCHES_ROOT.length);
  const marker = rest.indexOf('patches/');
  if (marker < 0) return null;
  const afterRoot = rest.slice(marker + 'patches/'.length);
  const slash = afterRoot.indexOf('/');
  if (slash <= 0) return null;
  const app = afterRoot.slice(0, slash);
  const prefix = `${PATCHES_ROOT}${rest.slice(0, marker + 'patches/'.length)}${app}/`;
  return { app, prefix };
};
const packageNamesOf = (
  text: string,
  constants: Map<string, string | null>,
): string[] => {
  const found = new Set<string>();
  for (const declaration of extractDeclarations(text)) {
    if (declaration.packageExpr === null) continue;
    const resolved = resolveReference(declaration.packageExpr, constants);
    if (resolved !== null) found.add(resolved);
  }
  return [...found].sort(compare);
};

interface DiagnosticInput {
  code: DiscoveryDiagnosticCode;
  path: string | null;
  revision: string | null;
  message: string;
}

function sortDiagnostics(
  diagnostics: DiagnosticInput[],
): DiscoveryDiagnostic[] {
  const unique = new Map<string, DiscoveryDiagnostic>();
  for (const diagnostic of diagnostics) {
    const key = JSON.stringify([
      diagnostic.code,
      diagnostic.path,
      diagnostic.revision,
      diagnostic.message,
    ]);
    if (!unique.has(key)) unique.set(key, { ...diagnostic });
  }
  return [...unique.values()].sort(
    (a, b) =>
      compare(a.code, b.code) ||
      compareNullable(a.revision, b.revision) ||
      compareNullable(a.path, b.path) ||
      compare(a.message, b.message),
  );
}

export function discoverHistory(request: DiscoveryRequest): DiscoveryReport {
  const root = request.repositoryRoot;
  const headRevision = request.headRevision;
  if (!/^[0-9a-f]{40}$/.test(headRevision))
    throw new Error('Revision must be a full lowercase 40-hex Git commit ID');
  if (
    git(root, ['cat-file', '-t', headRevision]).toString('utf8').trim() !==
    'commit'
  )
    throw new Error(`Not a commit: ${headRevision}`);
  const metadataPath = request.metadataPath ?? METADATA_DEFAULT;
  const commits = commitsOf(root, headRevision);
  const byOid = new Map(commits.map((commit) => [commit.oid, commit]));
  const headTree = git(root, ['rev-parse', `${headRevision}^{tree}`])
    .toString('utf8')
    .trim();
  const shallow =
    git(root, ['rev-parse', '--is-shallow-repository'])
      .toString('utf8')
      .trim() === 'true';
  const roots = git(root, ['rev-list', '--max-parents=0', headRevision])
    .toString('utf8')
    .trim()
    .split('\n')
    .filter((oid) => oid.length > 0)
    .sort(compare);
  const heads = refsOf(root, 'refs/heads/');
  const tags = refsOf(root, 'refs/tags/');
  const tagsByRevision = new Map<string, string[]>();
  for (const tag of tags) {
    const names = tagsByRevision.get(tag.oid) ?? [];
    names.push(tag.name);
    tagsByRevision.set(tag.oid, names);
  }
  for (const names of tagsByRevision.values()) names.sort(compare);

  // Every commit's metadata blob, used only for snapshot revision attribution.
  const metadataChecked = batchCheck(
    root,
    commits.map((commit) => `${commit.oid}:${metadataPath}`),
  );
  const metadataByCommit = new Map<string, string | null>();
  for (const [index, commit] of commits.entries()) {
    const object = metadataChecked[index];
    metadataByCommit.set(
      commit.oid,
      object && object.type === 'blob' ? object.oid : null,
    );
  }

  const evidence = commits.filter(
    (commit) => commit.isReleaseCommit || commit.oid === headRevision,
  );
  const trees = new Map<string, Tree>();
  for (const commit of evidence)
    trees.set(commit.oid, treeOf(root, commit.oid));

  const referenced = new Map<string, { revision: string; path: string }>();
  const noteReference = (oid: string, revision: string, path: string): void => {
    if (!referenced.has(oid)) referenced.set(oid, { revision, path });
  };
  const kotlinPaths = new Map<string, string[]>();
  const constantsPaths = new Map<string, string[]>();
  const docsPaths = new Map<string, string[]>();
  for (const commit of evidence) {
    const tree = trees.get(commit.oid)!;
    const paths = [...tree.keys()].sort(compare);
    const kotlin: string[] = [];
    const constants: string[] = [];
    const docs: string[] = [];
    for (const path of paths) {
      const entry = tree.get(path)!;
      if (entry.type !== 'blob') continue;
      if (path.startsWith(PATCHES_ROOT) && path.endsWith(KOTLIN_SUFFIX))
        kotlin.push(path);
      if (path.startsWith(PATCHES_ROOT) && path.endsWith(CONSTANTS_SUFFIX))
        constants.push(path);
      if (DOCS_FILE.test(path)) docs.push(path);
    }
    kotlinPaths.set(commit.oid, kotlin);
    constantsPaths.set(commit.oid, constants);
    docsPaths.set(commit.oid, docs);
    const metadata = tree.get(metadataPath);
    if (metadata && metadata.type === 'blob')
      noteReference(metadata.oid, commit.oid, metadataPath);
    for (const path of [...kotlin, ...docs]) {
      const entry = tree.get(path)!;
      noteReference(entry.oid, commit.oid, path);
    }
  }
  const referencedOids = [...referenced.keys()].sort(compare);
  const checked = batchCheck(root, referencedOids);
  const missingBlobs = new Set<string>();
  for (const [index, oid] of referencedOids.entries()) {
    const object = checked[index];
    if (!object || object.type !== 'blob') missingBlobs.add(oid);
  }
  const readableOids = referencedOids.filter((oid) => !missingBlobs.has(oid));
  const blobs = readBlobs(root, readableOids);
  const blobFor = (oid: string): Buffer | undefined => blobs.get(oid);

  const diagnostics: DiagnosticInput[] = [];
  for (const oid of [...missingBlobs].sort(compare)) {
    const reference = referenced.get(oid)!;
    diagnostics.push({
      code: 'DISCOVERY_MISSING_BLOBS',
      path: reference.path,
      revision: reference.revision,
      message: `Missing Git blob ${oid} for ${reference.path}`,
    });
  }
  if (shallow)
    diagnostics.push({
      code: 'DISCOVERY_SHALLOW_HISTORY',
      path: null,
      revision: headRevision,
      message: 'Repository history is shallow; discovery scope is incomplete',
    });

  // Metadata snapshots: one per distinct blob at a release commit or the head.
  const snapshotMap = new Map<
    string,
    {
      blobOid: string;
      metadataSha256: string;
      parsed: MetadataParse | null;
      evidenceRevision: string;
    }
  >();
  for (const commit of evidence) {
    const entry = trees.get(commit.oid)!.get(metadataPath);
    if (!entry || entry.type !== 'blob') continue;
    if (missingBlobs.has(entry.oid)) continue;
    const bytes = blobFor(entry.oid);
    if (!bytes) continue;
    if (snapshotMap.has(entry.oid)) continue;
    snapshotMap.set(entry.oid, {
      blobOid: entry.oid,
      metadataSha256: createHash('sha256').update(bytes).digest('hex'),
      parsed: parseMetadata(bytes),
      evidenceRevision: commit.oid,
    });
  }
  const snapshots: InventorySnapshot[] = [];
  for (const blobOid of [...snapshotMap.keys()].sort(compare)) {
    const snapshot = snapshotMap.get(blobOid)!;
    const revisions = commits
      .filter((commit) => metadataByCommit.get(commit.oid) === blobOid)
      .map((commit) => commit.oid);
    if (revisions.length === 0) continue;
    let tagName: string | null = null;
    for (const revision of revisions) {
      const names = tagsByRevision.get(revision);
      if (names && names.length > 0) {
        tagName = names[0];
        break;
      }
    }
    const version = snapshot.parsed ? snapshot.parsed.version : null;
    const channel: Channel | null =
      version === null ? null : version.includes('-dev') ? 'dev' : 'stable';
    snapshots.push({
      blobOid,
      metadataSha256: snapshot.metadataSha256,
      revisions,
      version,
      channel,
      tagName,
      apps: snapshot.parsed ? snapshot.parsed.apps : null,
    });
    if (!snapshot.parsed)
      diagnostics.push({
        code: 'DISCOVERY_METADATA_UNPARSEABLE',
        path: metadataPath,
        revision: snapshot.evidenceRevision,
        message: `Unparseable generated inventory at ${snapshot.evidenceRevision}`,
      });
    if (snapshot.parsed)
      for (const ambiguous of snapshot.parsed.ambiguousCodes)
        diagnostics.push({
          code: 'DISCOVERY_VERSION_CODE_UNRESOLVED',
          path: metadataPath,
          revision: snapshot.evidenceRevision,
          message: `Multiple version codes for ${ambiguous.packageName} ${ambiguous.version}: ${ambiguous.codes.join(', ')}`,
        });
  }
  snapshots.sort(
    (a, b) =>
      (byOid.get(a.revisions[0])?.commitIndex ?? 0) -
        (byOid.get(b.revisions[0])?.commitIndex ?? 0) ||
      compare(a.blobOid, b.blobOid),
  );

  const codeByPair = new Map<
    string,
    { code: number; packageName: string; version: string }
  >();
  for (const snapshot of snapshots) {
    if (!snapshot.apps) continue;
    for (const app of snapshot.apps) {
      if (!app.versionCodes) continue;
      for (const version of Object.keys(app.versionCodes).sort(compare)) {
        const code = app.versionCodes[version];
        const key = JSON.stringify([app.packageName, version]);
        const previous = codeByPair.get(key);
        if (!previous)
          codeByPair.set(key, {
            code,
            packageName: app.packageName,
            version,
          });
        else if (previous.code !== code)
          diagnostics.push({
            code: 'DISCOVERY_VERSION_CODE_UNRESOLVED',
            path: metadataPath,
            revision: snapshotMap.get(snapshot.blobOid)!.evidenceRevision,
            message: `Conflicting version codes for ${app.packageName} ${version}: ${previous.code} and ${code}`,
          });
      }
    }
  }

  // Kotlin compatibility declarations.
  const constMaps = new Map<string, Map<string, string | null>>();
  const constantsForRevision = (
    revision: string,
  ): Map<string, string | null> => {
    const cached = constMaps.get(revision);
    if (cached) return cached;
    const tree = trees.get(revision)!;
    const merged = new Map<string, string | null>();
    for (const path of kotlinPaths.get(revision) ?? []) {
      const entry = tree.get(path)!;
      const text = decodeKotlin(blobFor(entry.oid));
      if (text === null) continue;
      for (const [name, value] of constMapOf(text))
        if (!merged.has(name)) merged.set(name, value);
        else if (merged.get(name) !== value) merged.set(name, null);
    }
    constMaps.set(revision, merged);
    return merged;
  };
  const declarations: DeclarationEvidence[] = [];
  for (const commit of evidence) {
    const tree = trees.get(commit.oid)!;
    const constants = constantsForRevision(commit.oid);
    for (const path of constantsPaths.get(commit.oid) ?? []) {
      const entry = tree.get(path)!;
      if (missingBlobs.has(entry.oid)) continue;
      const text = decodeKotlin(blobFor(entry.oid));
      if (text === null) {
        diagnostics.push({
          code: 'DISCOVERY_DECLARATION_UNRESOLVED',
          path,
          revision: commit.oid,
          message: `Unreadable Kotlin source at ${path}`,
        });
        continue;
      }
      for (const declaration of extractDeclarations(text)) {
        const packageName =
          declaration.packageExpr === null
            ? null
            : resolveReference(declaration.packageExpr, constants);
        const versions: string[] = [];
        const unresolvedVersions: string[] = [];
        for (const expression of declaration.versionExprs) {
          if (expression === null) {
            unresolvedVersions.push('AppTarget');
            continue;
          }
          const resolved = resolveReference(expression, constants);
          if (resolved === null) unresolvedVersions.push(expression);
          else versions.push(resolved);
        }
        declarations.push({
          revision: commit.oid,
          path,
          lines: declaration.lines,
          compatObject: declaration.compatObject,
          packageName,
          versions: [...new Set(versions)].sort(compare),
          unresolvedVersions: [...new Set(unresolvedVersions)].sort(compare),
        });
        if (packageName === null)
          diagnostics.push({
            code: 'DISCOVERY_DECLARATION_UNRESOLVED',
            path,
            revision: commit.oid,
            message: `${declaration.compatObject}: package name reference is unresolved in this tree`,
          });
        if (unresolvedVersions.length > 0)
          diagnostics.push({
            code: 'DISCOVERY_DECLARATION_UNRESOLVED',
            path,
            revision: commit.oid,
            message: `${declaration.compatObject}: unresolved version references (${unresolvedVersions.join(', ')})`,
          });
      }
    }
  }
  declarations.sort(
    (a, b) =>
      (byOid.get(a.revision)?.commitIndex ?? 0) -
        (byOid.get(b.revision)?.commitIndex ?? 0) ||
      compare(a.path, b.path) ||
      compare(a.compatObject, b.compatObject) ||
      compare(a.revision, b.revision),
  );

  const declaredPackages = new Map<string, Set<string>>();
  for (const declaration of declarations) {
    if (declaration.packageName === null) continue;
    const names =
      declaredPackages.get(declaration.revision) ?? new Set<string>();
    names.add(declaration.packageName);
    declaredPackages.set(declaration.revision, names);
  }

  // Docs evidence.
  const docs: DocsEvidence[] = [];
  for (const commit of evidence) {
    const tree = trees.get(commit.oid)!;
    for (const path of docsPaths.get(commit.oid) ?? []) {
      const entry = tree.get(path)!;
      if (missingBlobs.has(entry.oid)) continue;
      const bytes = blobFor(entry.oid);
      if (!bytes) continue;
      let text: string;
      try {
        text = new TextDecoder('utf-8', { fatal: true }).decode(bytes);
      } catch {
        continue;
      }
      const parsed = parseDocs(text, declaredPackages.get(commit.oid));
      docs.push({
        revision: commit.oid,
        path,
        lines: parsed.lines,
        versions: parsed.versions,
        packageNameHint: parsed.packageNameHint,
      });
    }
  }
  docs.sort(
    (a, b) =>
      (byOid.get(a.revision)?.commitIndex ?? 0) -
        (byOid.get(b.revision)?.commitIndex ?? 0) ||
      compare(a.path, b.path) ||
      compare(a.revision, b.revision),
  );

  // Scoped commits touching patch sources or docs.
  const raws = rawScopedCommits(root, headRevision);
  const scopedCandidates: Array<{
    commit: CommitNode;
    paths: string[];
    renames: Array<{ from: string; to: string }>;
    apps: AppLocation[];
  }> = [];
  const lookupSpecs = new Set<string>();
  for (const raw of raws) {
    const commit = byOid.get(raw.oid);
    if (!commit || commit.isReleaseCommit) continue;
    const relevant = raw.paths.filter((path) =>
      SCOPED_ROOTS.some((scope) => path.startsWith(scope)),
    );
    if (relevant.length === 0) continue;
    const renames = raw.renames.filter((rename) =>
      SCOPED_ROOTS.some(
        (scope) => rename.from.startsWith(scope) || rename.to.startsWith(scope),
      ),
    );
    const locations = new Map<string, AppLocation>();
    for (const path of relevant) {
      const location = appLocationOf(path);
      if (location) locations.set(location.prefix, location);
    }
    const apps = [...locations.values()].sort((a, b) =>
      compare(a.prefix, b.prefix),
    );
    for (const location of apps)
      lookupSpecs.add(`${raw.oid}:${location.prefix}shared/Constants.kt`);
    scopedCandidates.push({
      commit,
      paths: relevant,
      renames,
      apps,
    });
  }
  const lookupList = [...lookupSpecs].sort(compare);
  const lookupChecked = batchCheck(root, lookupList);
  const lookupOid = new Map<string, string>();
  for (const [index, spec] of lookupList.entries()) {
    const object = lookupChecked[index];
    if (object && object.type === 'blob') lookupOid.set(spec, object.oid);
  }
  const lookupOids = [...new Set(lookupOid.values())].sort(compare);
  const lookupBlobs = readBlobs(
    root,
    lookupOids.filter((oid) => !missingBlobs.has(oid)),
  );
  const lookupText = (spec: string): string | null => {
    const oid = lookupOid.get(spec);
    return oid ? decodeKotlin(lookupBlobs.get(oid)) : null;
  };
  const packageForAppLocation = (
    oid: string,
    prefix: string,
  ): string | null => {
    const text = lookupText(`${oid}:${prefix}shared/Constants.kt`);
    if (text === null) return null;
    const constants = constMapOf(text);
    const names = packageNamesOf(text, constants);
    return names.length === 1 ? names[0] : null;
  };

  const scopedCommits: ScopedCommitEvidence[] = [];
  for (const candidate of scopedCandidates) {
    const { commit, paths, renames, apps } = candidate;
    const kotlinPackages = new Set<string>();
    for (const location of apps) {
      const packageName = packageForAppLocation(commit.oid, location.prefix);
      if (packageName !== null) kotlinPackages.add(packageName);
    }
    const packageName: string | null =
      kotlinPackages.size === 1 ? [...kotlinPackages][0] : null;
    const kinds: string[] = [];
    // Evidence tokens are the conventional type plus explicit scopes, never inferred.
    const conventional = /^([A-Za-z][A-Za-z0-9_-]*)(?:\(([^)\n]*)\))?!?:/.exec(
      commit.subject,
    );
    if (conventional) {
      kinds.push(conventional[1].toLowerCase());
      if (conventional[2])
        for (const part of conventional[2].split(',')) {
          const trimmed = part.trim();
          if (trimmed) kinds.push(trimmed);
        }
    }
    scopedCommits.push({
      oid: commit.oid,
      subject: commit.subject,
      packageName,
      kinds: [...new Set(kinds)].sort(compare),
      paths,
      renames: [...renames].sort(
        (a, b) => compare(a.from, b.from) || compare(a.to, b.to),
      ),
    });
    const reported = new Set<string>();
    for (const rename of renames) {
      if (!rename.to.endsWith(CONSTANTS_SUFFIX)) continue;
      const newApp = appLocationOf(rename.to);
      const oldApp = appLocationOf(rename.from);
      if (
        newApp === null ||
        (oldApp !== null && oldApp.prefix === newApp.prefix)
      )
        continue;
      if (packageForAppLocation(commit.oid, newApp.prefix) !== null) continue;
      const key = `${commit.oid}\0${newApp.prefix}`;
      if (reported.has(key)) continue;
      reported.add(key);
      diagnostics.push({
        code: 'DISCOVERY_RENAME_AMBIGUOUS',
        path: rename.to,
        revision: commit.oid,
        message: `Rename target ${newApp.app} has no resolvable package declaration`,
      });
    }
  }
  scopedCommits.sort(
    (a, b) =>
      (byOid.get(a.oid)?.commitIndex ?? 0) -
        (byOid.get(b.oid)?.commitIndex ?? 0) || compare(a.oid, b.oid),
  );

  const missingBlobCount = missingBlobs.size;
  const repository: RepositoryScope = {
    headRevision,
    headTree,
    shallow,
    complete: !shallow && missingBlobCount === 0,
    commitCount: commits.length,
    roots,
    heads,
    tags,
    missingBlobCount,
  };
  return {
    repository,
    commits,
    snapshots,
    declarations,
    docs,
    scopedCommits,
    diagnostics: sortDiagnostics(diagnostics),
  };
}

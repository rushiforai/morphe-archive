import { createHash } from 'node:crypto';
import {
  closeSync,
  constants,
  lstatSync,
  openSync,
  readFileSync,
} from 'node:fs';
import type { Stats } from 'node:fs';
import { isAbsolute, join, resolve } from 'node:path';
import { canonicalJson, fingerprint } from './canonical';

/** One scoped, dated, approver-bound exception recorded at approval time. */
export interface EnforcementPolicyException {
  scope: string;
  expiry: string;
  approver: string;
}

/** Enforcement severity per research class, as recorded at approval time. */
export interface EnforcementPolicyStages {
  historical: 'warning' | 'error';
  current: 'warning' | 'error';
  new: 'warning' | 'error';
}

/**
 * The approved enforcement policy record at `insights/policy/enforcement.json`.
 * It binds an immutable seed baseline by digest and stages strict research
 * enforcement; it proves nothing about provenance, review or publication by
 * itself.
 */
export interface EnforcementPolicy {
  kind: 'insights-enforcement-policy';
  policyVersion: number;
  approvedBy: string;
  approvedAt: string;
  approvalNote: string;
  baselineMetadataSha256: string;
  baselineDocuments: Record<string, string>;
  stages: EnforcementPolicyStages;
  exceptions: EnforcementPolicyException[];
}

const POLICY_KIND = 'insights-enforcement-policy';
const POLICY_VERSION = 1;
/** Record location inside the dataset root (`<repo>/insights/policy/...`). */
const RECORD_PATH = 'policy/enforcement.json';
const DIGEST_PATTERN = /^[0-9a-f]{64}$/;
const ISO_DATE_PATTERN = /^\d{4}-\d{2}-\d{2}$/;
const RECORD_FIELDS = [
  'kind',
  'policyVersion',
  'approvedBy',
  'approvedAt',
  'approvalNote',
  'baselineMetadataSha256',
  'baselineDocuments',
  'stages',
  'exceptions',
] as const;
const STAGE_FIELDS = ['current', 'historical', 'new'] as const;
const EXCEPTION_FIELDS = ['scope', 'expiry', 'approver'] as const;

function fail(message: string): never {
  throw new Error(`Invalid insights enforcement policy: ${message}`);
}
function errorMessage(error: unknown): string {
  return error instanceof Error ? error.message : String(error);
}
function todayIso(): string {
  const now = new Date();
  const month = `${now.getUTCMonth() + 1}`.padStart(2, '0');
  const day = `${now.getUTCDate()}`.padStart(2, '0');
  return `${now.getUTCFullYear()}-${month}-${day}`;
}
function isCalendarDate(value: string): boolean {
  const parts = value.split('-');
  const year = Number(parts[0]);
  const month = Number(parts[1]);
  const day = Number(parts[2]);
  if (
    !Number.isInteger(year) ||
    !Number.isInteger(month) ||
    !Number.isInteger(day)
  )
    return false;
  const date = new Date(Date.UTC(year, month - 1, day));
  return (
    date.getUTCFullYear() === year &&
    date.getUTCMonth() === month - 1 &&
    date.getUTCDate() === day
  );
}

function requirePlainObject(
  value: unknown,
  field: string,
): Record<string, unknown> {
  if (value === null || typeof value !== 'object' || Array.isArray(value))
    fail(`${field} must be a JSON object`);
  const prototype = Object.getPrototypeOf(value);
  if (prototype !== Object.prototype && prototype !== null)
    fail(`${field} must be a plain JSON object`);
  if (Reflect.ownKeys(value).some((key) => typeof key !== 'string'))
    fail(`${field} has a non-string field key`);
  return value as Record<string, unknown>;
}
function requireExactFields(
  object: Record<string, unknown>,
  expected: readonly string[],
  field: string,
): void {
  const present = new Set(Reflect.ownKeys(object).map(String));
  const unknown = [...present].filter((key) => !expected.includes(key));
  if (unknown.length)
    fail(
      `${field} has unknown field(s): ${unknown
        .map((key) => JSON.stringify(key))
        .sort()
        .join(', ')}`,
    );
  const missing = expected.filter((key) => !present.has(key));
  if (missing.length)
    fail(`${field} is missing field(s): ${missing.join(', ')}`);
}
function requireNonEmptyText(value: unknown, field: string): void {
  if (typeof value !== 'string' || value.trim().length === 0)
    fail(`${field} must be a nonempty string`);
}
function requireDigest(value: unknown, field: string): void {
  if (typeof value !== 'string' || !DIGEST_PATTERN.test(value))
    fail(`${field} must be a lowercase 64-hex SHA-256 digest`);
}
function assertIsoDate(value: unknown, field: string): void {
  if (
    typeof value !== 'string' ||
    !ISO_DATE_PATTERN.test(value) ||
    !isCalendarDate(value)
  )
    fail(`${field} must be an ISO YYYY-MM-DD calendar date`);
}
/** Exact dataset-relative path form; repository-level "insights/" prefixes are
 * rejected so one recorded path resolves to exactly one file under the root. */
function requireSafeRelative(value: unknown, field: string): void {
  if (
    typeof value !== 'string' ||
    value.length === 0 ||
    value.includes('\\') ||
    isAbsolute(value) ||
    value
      .split('/')
      .some((part) => part.length === 0 || part === '.' || part === '..')
  )
    fail(`${field} must be a safe dataset-relative path`);
  if (value === 'insights' || value.startsWith('insights/'))
    fail(
      `${field} must be dataset-relative; strip the repository-level "insights/" prefix and re-record the digest`,
    );
}
function requireExactScope(value: unknown, index: number): void {
  const field = `exceptions[${index}].scope`;
  if (typeof value !== 'string') fail(`${field} must be a string`);
  if (value.includes('*') || value.includes('?'))
    fail(`${field} must be an exact scope without wildcard characters`);
  requireSafeRelative(value, field);
}

/** Read the exact record bytes; null when the record file is absent. The root
 * must be a real directory and no path component may be a symlink. */
function readRecordBytes(datasetRoot: string): Buffer | null {
  const root = resolve(datasetRoot);
  let rootStat: Stats;
  try {
    rootStat = lstatSync(root);
  } catch (error) {
    if ((error as NodeJS.ErrnoException).code === 'ENOENT')
      fail(`dataset root ${datasetRoot} does not exist`);
    fail(`cannot inspect dataset root (${errorMessage(error)})`);
  }
  if (rootStat.isSymbolicLink() || !rootStat.isDirectory())
    fail('dataset root must be a real directory');
  let current = root;
  const parts = RECORD_PATH.split('/');
  for (let index = 0; index < parts.length; index++) {
    current = join(current, parts[index]!);
    const display = parts.slice(0, index + 1).join('/');
    let stat: Stats;
    try {
      stat = lstatSync(current);
    } catch (error) {
      if ((error as NodeJS.ErrnoException).code === 'ENOENT') return null;
      fail(`cannot inspect ${display} (${errorMessage(error)})`);
    }
    if (stat.isSymbolicLink()) fail(`${display} is a symlink`);
    if (index === parts.length - 1) {
      if (!stat.isFile()) fail(`${display} is not a regular file`);
    } else if (!stat.isDirectory()) fail(`${display} is not a directory`);
  }
  let fd: number;
  try {
    fd = openSync(current, constants.O_RDONLY | (constants.O_NOFOLLOW ?? 0));
  } catch (error) {
    fail(`cannot open ${RECORD_PATH} (${errorMessage(error)})`);
  }
  try {
    return readFileSync(fd);
  } catch (error) {
    fail(`cannot read ${RECORD_PATH} (${errorMessage(error)})`);
  } finally {
    closeSync(fd);
  }
}

type BaselineRead = { bytes: Buffer } | { problem: string };

/** Read one baseline document's exact bytes without following symlinks; every
 * environment problem is a failed verification, never an authorization. */
function readExactBytes(root: string, path: string): BaselineRead {
  let current = root;
  const parts = path.split('/');
  for (let index = 0; index < parts.length; index++) {
    current = join(current, parts[index]!);
    let stat: Stats;
    try {
      stat = lstatSync(current);
    } catch (error) {
      if ((error as NodeJS.ErrnoException).code === 'ENOENT')
        return { problem: 'baseline document is missing' };
      return { problem: `cannot inspect (${errorMessage(error)})` };
    }
    if (stat.isSymbolicLink())
      return { problem: 'baseline document path is a symlink' };
    if (index === parts.length - 1) {
      if (!stat.isFile())
        return { problem: 'baseline document is not a regular file' };
    } else if (!stat.isDirectory())
      return { problem: 'baseline document parent is not a directory' };
  }
  let fd: number;
  try {
    fd = openSync(current, constants.O_RDONLY | (constants.O_NOFOLLOW ?? 0));
  } catch (error) {
    return { problem: `cannot open (${errorMessage(error)})` };
  }
  try {
    return { bytes: readFileSync(fd) };
  } catch (error) {
    return { problem: `cannot read (${errorMessage(error)})` };
  } finally {
    closeSync(fd);
  }
}

function validateBaselineDocuments(value: unknown): void {
  const documents = requirePlainObject(value, 'baselineDocuments');
  for (const [path, digest] of Object.entries(documents)) {
    requireSafeRelative(path, `baselineDocuments key ${JSON.stringify(path)}`);
    requireDigest(digest, `baselineDocuments[${JSON.stringify(path)}]`);
  }
}
function validateStages(value: unknown): void {
  const stages = requirePlainObject(value, 'stages');
  requireExactFields(stages, STAGE_FIELDS, 'stages');
  for (const stage of STAGE_FIELDS) {
    const severity = stages[stage];
    if (severity !== 'warning' && severity !== 'error')
      fail(`stages.${stage} must be "warning" or "error"`);
  }
}
function validateExceptions(value: unknown): void {
  if (!Array.isArray(value)) fail('exceptions must be an array');
  value.forEach((entry, index) => {
    const exception = requirePlainObject(entry, `exceptions[${index}]`);
    requireExactFields(exception, EXCEPTION_FIELDS, `exceptions[${index}]`);
    requireExactScope(exception.scope, index);
    assertIsoDate(exception.expiry, `exceptions[${index}].expiry`);
    const expiry = exception.expiry as string;
    if (expiry < todayIso())
      fail(`exceptions[${index}].expiry ${expiry} has expired`);
    requireNonEmptyText(exception.approver, `exceptions[${index}].approver`);
  });
}
function validateRecord(input: unknown): EnforcementPolicy {
  const record = requirePlainObject(input, 'record');
  requireExactFields(record, RECORD_FIELDS, 'record');
  if (record.kind !== POLICY_KIND)
    fail(`kind must be ${JSON.stringify(POLICY_KIND)}`);
  if (
    typeof record.policyVersion !== 'number' ||
    !Number.isInteger(record.policyVersion) ||
    record.policyVersion !== POLICY_VERSION
  )
    fail(`policyVersion must be ${POLICY_VERSION}`);
  requireNonEmptyText(record.approvedBy, 'approvedBy');
  assertIsoDate(record.approvedAt, 'approvedAt');
  requireNonEmptyText(record.approvalNote, 'approvalNote');
  requireDigest(record.baselineMetadataSha256, 'baselineMetadataSha256');
  validateBaselineDocuments(record.baselineDocuments);
  validateStages(record.stages);
  validateExceptions(record.exceptions);
  return input as EnforcementPolicy;
}
function parseAndValidate(bytes: Buffer): EnforcementPolicy {
  let text: string;
  try {
    text = new TextDecoder('utf-8', { fatal: true }).decode(bytes);
  } catch {
    fail('record is not well-formed UTF-8');
  }
  let input: unknown;
  try {
    input = JSON.parse(text);
  } catch (error) {
    fail(`record is not valid JSON (${errorMessage(error)})`);
  }
  const policy = validateRecord(input);
  let canonical: Buffer;
  try {
    canonical = Buffer.from(canonicalJson(policy), 'utf8');
  } catch (error) {
    fail(`record cannot be canonically encoded (${errorMessage(error)})`);
  }
  if (!canonical.equals(bytes))
    fail(
      'record bytes are not canonical JSON (two-space indent, key-sorted, trailing newline)',
    );
  return policy;
}

/**
 * Load the approved enforcement record from `<datasetRoot>/policy/enforcement.json`
 * (the dataset root is the repository's `insights/` directory), or return null
 * when the record is absent. Any present record must be exact: canonical
 * storage bytes, the full field set, kind and version, well-formed digests and
 * ISO dates, exact unexpired exception scopes, and recorded severities. Every
 * violation fails closed by throwing; callers must keep enforcement off rather
 * than guessing around a malformed record.
 */
export function loadEnforcementPolicy(
  datasetRoot: string,
): EnforcementPolicy | null {
  const bytes = readRecordBytes(datasetRoot);
  return bytes === null ? null : parseAndValidate(bytes);
}

/**
 * Rehash the exact compiled metadata bytes and every baseline-listed dataset
 * document against the recorded digests. Byte verification is deterministic,
 * local and offline: a matching digest proves only that the approved bytes are
 * unchanged, not provenance, evidence sufficiency, review or publication.
 * Structurally unusable input fails closed by throwing; byte-level mismatches
 * and missing or unreadable files return a reason and keep enforcement off.
 */
export function verifyPolicy(
  policy: EnforcementPolicy,
  metadataBytes: Uint8Array,
  datasetRoot: string,
): { ok: true } | { ok: false; reason: string } {
  if (policy === null || typeof policy !== 'object' || Array.isArray(policy))
    fail('policy must be a loaded enforcement policy record');
  requirePlainObject(policy.baselineDocuments, 'policy baselineDocuments');
  requireDigest(policy.baselineMetadataSha256, 'policy baselineMetadataSha256');
  const baseline = policy.baselineDocuments as Record<string, string>;
  for (const [path, digest] of Object.entries(baseline)) {
    requireSafeRelative(
      path,
      `policy baselineDocuments key ${JSON.stringify(path)}`,
    );
    requireDigest(digest, `policy baselineDocuments[${JSON.stringify(path)}]`);
  }
  if (!(metadataBytes instanceof Uint8Array))
    fail('metadata bytes must be a Uint8Array');
  const metadataDigest = createHash('sha256')
    .update(metadataBytes)
    .digest('hex');
  if (metadataDigest !== policy.baselineMetadataSha256)
    return {
      ok: false,
      reason: `metadata sha256 ${metadataDigest} does not match approved baseline digest ${policy.baselineMetadataSha256}`,
    };
  const root = resolve(datasetRoot);
  const paths = Object.keys(baseline).sort((a, b) =>
    Buffer.compare(Buffer.from(a), Buffer.from(b)),
  );
  for (const path of paths) {
    const read = readExactBytes(root, path);
    if ('problem' in read)
      return { ok: false, reason: `${path}: ${read.problem}` };
    const digest = createHash('sha256').update(read.bytes).digest('hex');
    if (digest !== baseline[path])
      return {
        ok: false,
        reason: `${path}: sha256 ${digest} does not match approved baseline digest ${baseline[path]}`,
      };
  }
  return { ok: true };
}

/**
 * SHA-256 over the record's RFC 8785 canonical JSON, stable across key order
 * and storage whitespace, for referencing the policy itself in diagnostics and
 * approvals. Values that cannot be canonically encoded fail closed by throwing.
 */
export function policyFingerprint(policy: EnforcementPolicy): string {
  return fingerprint(policy);
}

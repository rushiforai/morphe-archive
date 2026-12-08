// Explicit, credential-free provisioning for one operator-attended Linux run.
// The file and its ancestors are trusted operator inputs, not worker inputs.
import {
  closeSync,
  constants,
  fstatSync,
  lstatSync,
  openSync,
  readSync,
  realpathSync,
} from 'node:fs';
import { dirname, isAbsolute, resolve } from 'node:path';
import type { LinuxHandoffOptions } from './linux-handoff';

export type LinuxHandoffProvision = Omit<
  LinuxHandoffOptions,
  'brokerSocketPath' | 'job' | 'timeoutMs' | 'signal'
>;
export interface LinuxHandoffOperatorConfig {
  brokerParentDirectory: string;
  linuxHandoff: LinuxHandoffProvision;
}

const PATH_FIELDS = [
  'sudoPath',
  'runtimePath',
  'handoffEntryPath',
  'guardPath',
  'codeRoot',
  'workerEntryPath',
  'brokerParentDirectory',
] as const;
const FIELDS = new Set<string>([...PATH_FIELDS, 'workerUid', 'workerGid']);
const MAX_BYTES = 16 * 1024;

function invalid(): never {
  throw new Error('Invalid or unprotected Linux handoff operator config');
}

/**
 * Read a mode-0600 broker-owned config through a non-symlink descriptor.
 * Parent directories must be root/broker-owned and not writable by others;
 * sticky root-owned ancestors such as /tmp are permitted. As with all Unix
 * mode checks, provisioning must also exclude permissive ACLs and untrusted
 * mounts. No secret fields are accepted.
 */
export function loadLinuxHandoffOperatorConfig(
  path: string,
): LinuxHandoffOperatorConfig {
  const uid = process.getuid?.();
  if (
    uid === undefined ||
    !isAbsolute(path) ||
    resolve(path) !== path ||
    realpathSync(path) !== path
  )
    invalid();
  let parent = dirname(path);
  let first = true;
  for (;;) {
    const st = lstatSync(parent);
    const stickyRoot = !first && st.uid === 0 && (st.mode & 0o1000) !== 0;
    if (
      !st.isDirectory() ||
      (st.uid !== 0 && st.uid !== uid) ||
      ((st.mode & 0o022) !== 0 && !stickyRoot)
    )
      invalid();
    const next = dirname(parent);
    if (next === parent) break;
    parent = next;
    first = false;
  }
  const original = lstatSync(path);
  if (
    !original.isFile() ||
    original.uid !== uid ||
    (original.mode & 0o7777) !== 0o600 ||
    original.size > MAX_BYTES
  )
    invalid();
  const fd = openSync(
    path,
    constants.O_RDONLY | constants.O_NOFOLLOW | constants.O_NONBLOCK,
  );
  let bytes: Buffer;
  try {
    const st = fstatSync(fd);
    if (
      !st.isFile() ||
      st.uid !== uid ||
      (st.mode & 0o7777) !== 0o600 ||
      st.dev !== original.dev ||
      st.ino !== original.ino ||
      st.size > MAX_BYTES
    )
      invalid();
    const buffer = Buffer.allocUnsafe(MAX_BYTES + 1);
    let size = 0;
    while (size < buffer.length) {
      const count = readSync(fd, buffer, size, buffer.length - size, null);
      if (count === 0) break;
      size += count;
    }
    if (size > MAX_BYTES) invalid();
    bytes = buffer.subarray(0, size);
  } finally {
    closeSync(fd);
  }
  let value: unknown;
  try {
    value = JSON.parse(new TextDecoder('utf-8', { fatal: true }).decode(bytes));
  } catch {
    invalid();
  }
  if (!value || typeof value !== 'object' || Array.isArray(value)) invalid();
  const input = value as Record<string, unknown>;
  if (
    Object.keys(input).length !== FIELDS.size ||
    Object.keys(input).some((key) => !FIELDS.has(key))
  )
    invalid();
  for (const key of PATH_FIELDS) {
    const field = input[key];
    if (
      typeof field !== 'string' ||
      field.includes('\0') ||
      !isAbsolute(field) ||
      resolve(field) !== field
    )
      invalid();
  }
  for (const key of ['workerUid', 'workerGid'] as const) {
    const value = input[key];
    if (
      typeof value !== 'number' ||
      !Number.isSafeInteger(value) ||
      value <= 0 ||
      value >= 0xffffffff
    )
      invalid();
  }
  if (input.workerUid === uid) invalid();
  const { brokerParentDirectory, ...linuxHandoff } = input;
  return {
    brokerParentDirectory: brokerParentDirectory as string,
    linuxHandoff: linuxHandoff as unknown as LinuxHandoffProvision,
  };
}

import { afterAll, describe, expect, test } from 'bun:test';
import {
  chmodSync,
  mkdtempSync,
  realpathSync,
  rmSync,
  symlinkSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { loadLinuxHandoffOperatorConfig } from './linux-handoff-config';

const root = realpathSync(mkdtempSync(join(tmpdir(), 'linux-handoff-config-')));
afterAll(() => rmSync(root, { recursive: true, force: true }));
const provision = {
  sudoPath: '/trusted/sudo',
  runtimePath: '/trusted/bun',
  handoffEntryPath: '/trusted/code/handoff.js',
  guardPath: '/trusted/guard',
  codeRoot: '/trusted/code',
  workerEntryPath: '/trusted/code/worker.js',
  brokerParentDirectory: '/trusted/broker',
  workerUid: (process.getuid?.() ?? 1000) + 1,
  workerGid: 1301,
};

describe('protected Linux handoff config', () => {
  test('accepts only a private, explicit credential-free configuration', () => {
    const path = join(root, 'good.json');
    writeFileSync(path, JSON.stringify(provision), { mode: 0o600 });
    const { brokerParentDirectory, ...linuxHandoff } = provision;
    expect(loadLinuxHandoffOperatorConfig(path)).toEqual({
      brokerParentDirectory,
      linuxHandoff,
    });
    chmodSync(path, 0o640);
    expect(() => loadLinuxHandoffOperatorConfig(path)).toThrow();
    chmodSync(path, 0o600);
    writeFileSync(
      path,
      JSON.stringify({ ...provision, apiKey: 'synthetic-secret' }),
    );
    expect(() => loadLinuxHandoffOperatorConfig(path)).toThrow();
    writeFileSync(
      path,
      JSON.stringify({ ...provision, runtimePath: '../relative' }),
    );
    expect(() => loadLinuxHandoffOperatorConfig(path)).toThrow();
    writeFileSync(
      path,
      JSON.stringify({ ...provision, workerUid: process.getuid?.() }),
    );
    expect(() => loadLinuxHandoffOperatorConfig(path)).toThrow();
  });

  test('refuses a symlink even when its target is private', () => {
    const path = join(root, 'target.json');
    const link = join(root, 'link.json');
    writeFileSync(path, JSON.stringify(provision), { mode: 0o600 });
    symlinkSync(path, link);
    expect(() => loadLinuxHandoffOperatorConfig(link)).toThrow();
  });
});

import { describe, expect, test } from 'bun:test';
import { spawn } from 'node:child_process';
import { join } from 'node:path';
import {
  assertLinuxHandoffIdentity,
  assertLinuxHandoffProcessStatus,
} from './linux-handoff';

const identity = { uid: 1201, gid: 1301, groups: [1301] };
const status = [
  'Uid:\t1201\t1201\t1201\t1201',
  'Gid:\t1301\t1301\t1301\t1301',
  'CapInh:\t0000000000000000',
  'CapPrm:\t0000000000000000',
  'CapEff:\t0000000000000000',
  'CapAmb:\t0000000000000000',
  'NoNewPrivs:\t1',
].join('\n');

describe('Linux handoff identity', () => {
  test('requires distinct unprivileged identities and only the dedicated group', () => {
    expect(() =>
      assertLinuxHandoffIdentity(1200, 1201, 1301, identity),
    ).not.toThrow();
    expect(() =>
      assertLinuxHandoffIdentity(1201, 1201, 1301, identity),
    ).toThrow();
    expect(() => assertLinuxHandoffIdentity(0, 1201, 1301, identity)).toThrow();
    expect(() =>
      assertLinuxHandoffIdentity(1200, 1201, 1301, { ...identity, uid: 1200 }),
    ).toThrow();
    expect(() =>
      assertLinuxHandoffIdentity(1200, 1201, 1301, { ...identity, gid: 1302 }),
    ).toThrow();
    expect(() =>
      assertLinuxHandoffIdentity(1200, 1201, 1301, {
        ...identity,
        groups: [1301, 1302],
      }),
    ).toThrow();
    expect(() =>
      assertLinuxHandoffIdentity(1200, 1201, 1301, {
        ...identity,
        groups: undefined,
      }),
    ).toThrow();
  });

  test('rejects saved root IDs, missing capability fields and retained capabilities', () => {
    expect(() =>
      assertLinuxHandoffProcessStatus(status, 1201, 1301),
    ).not.toThrow();
    expect(() =>
      assertLinuxHandoffProcessStatus(
        status.replace('NoNewPrivs:\t1', 'NoNewPrivs:\t0'),
        1201,
        1301,
      ),
    ).toThrow();
    expect(() =>
      assertLinuxHandoffProcessStatus(
        status.replace('1201\t1201\t1201\t1201', '1201\t1201\t0\t1201'),
        1201,
        1301,
      ),
    ).toThrow();
    expect(() =>
      assertLinuxHandoffProcessStatus(
        status.replace(
          'Gid:\t1301\t1301\t1301\t1301',
          'Gid:\t1301\t1301\t1301\t0',
        ),
        1201,
        1301,
      ),
    ).toThrow();
    expect(() =>
      assertLinuxHandoffProcessStatus(
        status.replace(
          'CapEff:\t0000000000000000',
          'CapEff:\t0000000000000001',
        ),
        1201,
        1301,
      ),
    ).toThrow();
    expect(() =>
      assertLinuxHandoffProcessStatus(
        status.replace('CapAmb:', 'Missing:'),
        1201,
        1301,
      ),
    ).toThrow();
  });

  test('worker entry refuses a forged same-UID handoff before opening a job', async () => {
    const uid = process.getuid?.() ?? 1;
    const child = spawn(
      process.execPath,
      [join(import.meta.dir, 'linux-handoff.ts'), '--linux-handoff-worker'],
      { stdio: ['pipe', 'pipe', 'pipe'] },
    );
    let output = '';
    child.stdout.setEncoding('utf8');
    child.stdout.on('data', (chunk: string) => {
      output += chunk;
    });
    child.stderr.resume();
    const { promise, resolve } = Promise.withResolvers<number | null>();
    child.once('close', resolve);
    child.stdin.end(
      `${JSON.stringify({ brokerUid: uid, workerUid: uid, workerGid: process.getgid?.() ?? 1 })}\n`,
    );
    expect(await promise).not.toBe(0);
    expect(output).toBe('');
  });
});

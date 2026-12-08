import { afterAll, describe, expect, test } from 'bun:test';
import {
  existsSync,
  mkdtempSync,
  readdirSync,
  readFileSync,
  rmSync,
  symlinkSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';

import {
  BROKER_ENTRY_JOB_FILE,
  BROKER_ENTRY_MAX_JOB_BYTES,
  BROKER_ENTRY_RESULT_FILE,
  runBrokerEntry,
} from './omp-broker-entry';

const root = mkdtempSync(join(tmpdir(), 'insights-broker-entry-'));
afterAll(() => rmSync(root, { recursive: true, force: true }));

function jobDir(): string {
  return mkdtempSync(join(root, 'job-'));
}

describe('broker worker entry', () => {
  test('missing job.json yields one atomic failed result and no temp files', async () => {
    const dir = jobDir();
    const outcome = await runBrokerEntry(dir);
    expect(outcome.result.status).toBe('failed');
    expect(outcome.result.terminal).toBe(false);
    expect(outcome.result.rawOutput).toBeNull();
    expect(outcome.result.usage.requests).toBe(0);
    expect(outcome.result.usage.costUnknown).toBe(true);
    const result = JSON.parse(
      readFileSync(join(dir, BROKER_ENTRY_RESULT_FILE), 'utf8'),
    ) as { status: string; error: string };
    expect(result.status).toBe('failed');
    expect(result.error).toBe('worker job is unreadable or invalid');
    expect(readdirSync(dir).filter((name) => name.endsWith('.tmp'))).toEqual(
      [],
    );
  });

  test('oversized job.json is refused before parsing', async () => {
    const dir = jobDir();
    writeFileSync(
      join(dir, BROKER_ENTRY_JOB_FILE),
      'x'.repeat(BROKER_ENTRY_MAX_JOB_BYTES + 1),
    );
    const outcome = await runBrokerEntry(dir);
    expect(outcome.result.status).toBe('failed');
    expect(outcome.result.error).toBe('worker job is unreadable or invalid');
    expect(existsSync(join(dir, BROKER_ENTRY_RESULT_FILE))).toBe(true);
  });

  test('symlinked job.json is refused', async () => {
    const dir = jobDir();
    const outside = join(root, `outside-${crypto.randomUUID()}.json`);
    writeFileSync(outside, JSON.stringify({ attended: true }));
    symlinkSync(outside, join(dir, BROKER_ENTRY_JOB_FILE));
    const outcome = await runBrokerEntry(dir);
    expect(outcome.result.status).toBe('failed');
    expect(readdirSync(dir).filter((name) => name.endsWith('.tmp'))).toEqual(
      [],
    );
  });

  test('an unattended or malformed job is refused before any SDK session', async () => {
    const cases = [
      { attended: false },
      {
        attended: true,
        socketPath: '',
        model: { provider: 'mistral', id: 'm' },
        selector: 'mistral/m:off',
        request: {},
      },
      {
        attended: true,
        socketPath: '/tmp/broker.sock',
        model: { provider: 'other', id: 'm' },
        selector: 'other/m:off',
        request: {},
      },
      {
        attended: true,
        socketPath: '/tmp/broker.sock',
        model: { provider: 'mistral', id: 'm' },
        selector: '',
        request: {},
      },
    ];
    for (const job of cases) {
      const dir = jobDir();
      writeFileSync(join(dir, BROKER_ENTRY_JOB_FILE), JSON.stringify(job));
      const outcome = await runBrokerEntry(dir);
      expect(outcome.result.status).toBe('failed');
      expect(outcome.result.rawOutput).toBeNull();
    }
  });
});

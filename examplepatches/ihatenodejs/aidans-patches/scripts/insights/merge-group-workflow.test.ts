import { afterAll, describe, expect, test } from 'bun:test';
import { spawnSync } from 'node:child_process';
import * as fs from 'node:fs';
import * as os from 'node:os';
import * as path from 'node:path';

interface Step {
  name: string;
  run?: string;
  with?: Record<string, string>;
}

const workflow = Bun.YAML.parse(
  fs.readFileSync(
    path.resolve(import.meta.dir, '../../.github/workflows/apk-lab-tests.yml'),
    'utf8',
  ),
) as {
  on: Record<string, { branches?: string[]; types?: string[] } | null>;
  jobs: Record<string, { name: string; steps: Step[] }>;
};
const steps = workflow.jobs['detect-changes']!.steps;
const baseStep = steps.find((step) => step.name === 'Determine Base Revision')!;
const directory = fs.mkdtempSync(
  path.join(os.tmpdir(), 'merge-group-workflow-'),
);
const output = path.join(directory, 'output');

function git(...args: string[]): string {
  const result = spawnSync('git', args, { cwd: directory, encoding: 'utf8' });
  if (result.status !== 0) throw new Error(result.stderr);
  return result.stdout.trim();
}

git('init', '-q');
git('config', 'user.name', 'Workflow Test');
git('config', 'user.email', 'workflow@example.invalid');
fs.writeFileSync(path.join(directory, 'tracked'), 'base\n');
git('add', 'tracked');
git('commit', '-qm', 'base');
const base = git('rev-parse', 'HEAD');
fs.writeFileSync(path.join(directory, 'tracked'), 'candidate\n');
git('commit', '-qam', 'candidate');
const candidate = git('rev-parse', 'HEAD');
git('update-ref', 'refs/remotes/origin/main', base);
const queueRef = 'refs/heads/gh-readonly-queue/main/pr-1-test';
const zero = '0'.repeat(40);

const unrelated = git(
  'commit-tree',
  git('rev-parse', 'HEAD^{tree}'),
  '-m',
  'unrelated',
);
afterAll(() => fs.rmSync(directory, { recursive: true, force: true }));

function runBase(overrides: Record<string, string>) {
  fs.writeFileSync(output, '');
  const result = spawnSync('bash', ['-c', baseStep.run!], {
    cwd: directory,
    encoding: 'utf8',
    env: {
      ...process.env,
      GITHUB_OUTPUT: output,
      EVENT_NAME: 'merge_group',
      PR_BASE_SHA: '',
      PR_BASE_REF: '',
      PUSH_BEFORE: '',
      PUSH_REF: '',
      GROUP_BASE_SHA: base,
      GROUP_BASE_REF: 'refs/heads/main',
      GROUP_HEAD_SHA: candidate,
      GROUP_HEAD_REF: queueRef,
      GITHUB_SHA: candidate,
      GITHUB_REF: queueRef,
      ...overrides,
    },
  });
  return { ...result, output: fs.readFileSync(output, 'utf8') };
}

describe('verification gate merge-group workflow', () => {
  test('uses the exact main group base for stable changed-target enforcement', () => {
    const result = runBase({});
    expect(result.status).toBe(0);
    expect(result.output).toBe(`sha=${base}\nhas_base=true\nchannel=stable\n`);
  });

  test('rejects missing, zero, ambiguous, mismatched, and non-ancestor group identities', () => {
    for (const overrides of [
      { GROUP_BASE_SHA: '' },
      { GROUP_BASE_SHA: zero },
      { GROUP_BASE_SHA: base.slice(0, 12) },
      { GROUP_BASE_SHA: candidate },
      { GROUP_HEAD_SHA: '' },
      { GROUP_HEAD_SHA: zero },
      { GROUP_HEAD_SHA: base },
      { GROUP_HEAD_REF: '' },
      { GROUP_HEAD_REF: 'refs/heads/other' },
      { GROUP_BASE_REF: '' },
      { GROUP_BASE_REF: 'refs/heads/dev' },
      { GROUP_HEAD_REF: 'refs/heads/other', GITHUB_REF: 'refs/heads/other' },
      {
        GROUP_HEAD_REF: 'refs/heads/gh-readonly-queue/dev/pr-1-test',
        GITHUB_REF: 'refs/heads/gh-readonly-queue/dev/pr-1-test',
      },
      {
        GROUP_HEAD_REF: 'refs/heads/gh-readonly-queue/main/invalid..ref',
        GITHUB_REF: 'refs/heads/gh-readonly-queue/main/invalid..ref',
      },
      { GITHUB_SHA: base },
      { GITHUB_REF: 'refs/heads/other' },
    ] as Record<string, string>[]) {
      expect(runBase(overrides).status).not.toBe(0);
    }
    try {
      git('update-ref', 'refs/remotes/origin/main', unrelated);
      expect(runBase({ GROUP_BASE_SHA: unrelated }).status).not.toBe(0);
    } finally {
      git('update-ref', 'refs/remotes/origin/main', base);
    }
  });

  test('rejects a missing or moved fetched main snapshot', () => {
    try {
      git('update-ref', 'refs/remotes/origin/main', candidate);
      expect(runBase({}).status).not.toBe(0);
      git('update-ref', '-d', 'refs/remotes/origin/main');
      expect(runBase({}).status).not.toBe(0);
    } finally {
      git('update-ref', 'refs/remotes/origin/main', base);
    }
  });

  test('rejects a checkout that differs from the event head', () => {
    try {
      git('checkout', '--detach', '-q', base);
      expect(runBase({}).status).not.toBe(0);
    } finally {
      git('checkout', '--detach', '-q', candidate);
    }
  });

  test('preserves PR, push, new-branch push, and manual base semantics', () => {
    for (const [event, ref, channel] of [
      ['pull_request', 'main', 'stable'],
      ['pull_request', 'dev', 'dev'],
      ['push', 'main', 'stable'],
      ['push', 'dev', 'dev'],
    ]) {
      const result = runBase({
        EVENT_NAME: event!,
        PR_BASE_SHA: base,
        PR_BASE_REF: ref!,
        PUSH_BEFORE: base,
        PUSH_REF: `refs/heads/${ref}`,
      });
      expect(result.status).toBe(0);
      expect(result.output).toBe(
        `sha=${base}\nhas_base=true\nchannel=${channel}\n`,
      );
    }
    expect(
      runBase({
        EVENT_NAME: 'pull_request',
        PR_BASE_SHA: '',
        PR_BASE_REF: 'main',
      }).status,
    ).not.toBe(0);
    for (const overrides of [
      { EVENT_NAME: 'push', PUSH_BEFORE: zero, PUSH_REF: 'refs/heads/dev' },
      { EVENT_NAME: 'workflow_dispatch' },
    ] as Record<string, string>[]) {
      const result = runBase(overrides);
      expect(result.status).toBe(0);
      expect(result.output).toBe('sha=\nhas_base=false\nchannel=\n');
    }
  });
});

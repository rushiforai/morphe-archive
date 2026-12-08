// Synthetic Git repository builder for insights tests covering
// renames, merges, prerelease/backmerge, stale generated JSON, constants
// indirection, reintroduced targets, shallow histories). Test infrastructure
// only; never imported by production modules. All commits use fixed author
// and committer dates so discovery output is byte-comparable across runs.
import { spawnSync } from 'node:child_process';
import {
  mkdtempSync,
  rmSync,
  writeFileSync,
  mkdirSync,
  unlinkSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';

const ENV_BASE = {
  GIT_AUTHOR_NAME: 'Fixture',
  GIT_AUTHOR_EMAIL: 'fixture@example.invalid',
  GIT_COMMITTER_NAME: 'Fixture',
  GIT_COMMITTER_EMAIL: 'fixture@example.invalid',
  GIT_NO_REPLACE_OBJECTS: '1',
  GIT_OPTIONAL_LOCKS: '0',
  HOME: tmpdir(),
};

export class FixtureRepo {
  readonly path: string;
  private sequence = 0;
  private closed = false;

  private constructor(path: string) {
    this.path = path;
  }

  static create(name: string): FixtureRepo {
    const dir = mkdtempSync(join(tmpdir(), `insights-fixture-${name}-`));
    const repo = new FixtureRepo(join(dir, 'repo'));
    rmSync(repo.path, { recursive: true, force: true });
    mkdirSync(repo.path, { recursive: true });
    repo.git(['init', '--initial-branch=main', '--quiet', repo.path]);
    return repo;
  }

  git(args: string[], dates?: { time: number }): Buffer {
    const time = dates?.time ?? 1_700_000_000;
    const result = spawnSync('git', args, {
      cwd: this.path,
      maxBuffer: 64 * 1024 * 1024,
      env: {
        ...ENV_BASE,
        GIT_AUTHOR_DATE: `@${time} +0000`,
        GIT_COMMITTER_DATE: `@${time} +0000`,
        ...process.env,
      },
    });
    if (result.error || result.status !== 0)
      throw new Error(
        `Fixture git failed: ${args.join(' ')}: ${result.error?.message ?? result.stderr.toString('utf8')}`,
      );
    return result.stdout;
  }

  /** Write a file (creating parent directories) into the worktree. */
  write(path: string, content: string): void {
    const target = join(this.path, path);
    mkdirSync(join(target, '..'), { recursive: true });
    writeFileSync(target, content);
  }

  remove(path: string): void {
    unlinkSync(join(this.path, path));
  }

  /** Stage everything (including deletions and renames) and commit. */
  commit(message: string, time?: number): string {
    this.git(['add', '-A']);
    this.git(['commit', '--quiet', '--allow-empty', '-m', message]);
    this.sequence += 1;
    if (time !== undefined)
      this.git(['commit', '--quiet', '--amend', '--no-edit', '--no-gpg-sign'], {
        time,
      });
    return this.git(['rev-parse', 'HEAD']).toString('utf8').trim();
  }

  merge(message: string, otherOid: string, time?: number): string {
    this.git([
      'merge',
      '--quiet',
      '--no-ff',
      '--no-edit',
      '-m',
      message,
      otherOid,
    ]);
    this.sequence += 1;
    if (time !== undefined)
      this.git(['commit', '--quiet', '--amend', '--no-edit'], { time });
    return this.git(['rev-parse', 'HEAD']).toString('utf8').trim();
  }

  branch(name: string, at?: string): void {
    this.git(['branch', name, ...(at ? [at] : [])]);
  }

  checkout(name: string): void {
    this.git(['checkout', '--quiet', name]);
  }

  tag(name: string, at?: string): void {
    this.git(['tag', name, ...(at ? [at] : [])]);
  }

  headOid(): string {
    return this.git(['rev-parse', 'HEAD']).toString('utf8').trim();
  }

  treeOid(revision: string): string {
    return this.git(['rev-parse', `${revision}^{tree}`])
      .toString('utf8')
      .trim();
  }

  /**
   * Produce a shallow clone (depth 1) of this repo in a sibling temp
   * directory and return its path. The original repo stays intact.
   */
  shallowClone(depth = 1): string {
    const dir = mkdtempSync(join(tmpdir(), 'insights-fixture-shallow-'));
    const target = join(dir, 'shallow');
    this.git([
      'clone',
      '--quiet',
      '--no-local',
      `--depth=${depth}`,
      this.path,
      target,
    ]);
    return target;
  }

  close(): void {
    if (this.closed) return;
    this.closed = true;
    rmSync(join(this.path, '..'), { recursive: true, force: true });
  }
}

export async function withFixtureRepo(
  name: string,
  run: (repo: FixtureRepo) => Promise<void> | void,
): Promise<void> {
  const repo = FixtureRepo.create(name);
  try {
    await run(repo);
  } finally {
    repo.close();
  }
}

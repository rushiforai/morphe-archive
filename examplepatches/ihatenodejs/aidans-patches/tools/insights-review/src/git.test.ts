import { afterAll, describe, expect, test } from 'bun:test';
import { spawnSync } from 'node:child_process';
import {
  mkdirSync,
  mkdtempSync,
  rmSync,
  symlinkSync,
  writeFileSync,
} from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import {
  assertFullCommit,
  blobExistsAt,
  commitExists,
  diffHunkForPath,
  diffPaths,
  isShallow,
  readBlobAt,
  readBlobAtBounded,
} from './git';

const root = mkdtempSync(join(tmpdir(), 'insights-review-git-'));

function git(args: string[], cwd = root): string {
  const result = spawnSync('git', args, {
    cwd,
    shell: false,
    env: { ...process.env, GIT_NO_LAZY_FETCH: '1', HOME: root },
  });
  if (result.status !== 0)
    throw new Error(`git ${args.join(' ')} failed: ${result.stderr}`);
  return result.stdout!.toString('utf8').trim();
}

git(['init', '-q', '-b', 'main']);
git(['config', 'user.email', 'test@example.invalid']);
git(['config', 'user.name', 'Test']);
mkdirSync(join(root, 'insights'), { recursive: true });
writeFileSync(join(root, 'insights', 'test.txt'), 'hello v1\n', 'utf8');
git(['add', '.']);
git(['commit', '-q', '-m', 'one']);
const base = git(['rev-parse', 'HEAD']);
writeFileSync(join(root, 'insights', 'test.txt'), 'hello v2\n', 'utf8');
writeFileSync(join(root, 'insights', 'new.txt'), 'new\n', 'utf8');
git(['add', '.']);
git(['commit', '-q', '-m', 'two']);
const head = git(['rev-parse', 'HEAD']);

afterAll(() => {
  rmSync(root, { recursive: true, force: true });
});

describe('git read-only helper', () => {
  test('reads exact blob bytes at a pinned commit', () => {
    expect(readBlobAt(root, base, 'insights/test.txt').toString('utf8')).toBe(
      'hello v1\n',
    );
    expect(readBlobAt(root, head, 'insights/test.txt').toString('utf8')).toBe(
      'hello v2\n',
    );
  });

  test('missing blobs throw instead of returning empty content', () => {
    expect(() => readBlobAt(root, head, 'insights/missing.txt')).toThrow(
      /missing object/,
    );
  });

  test('bounded reads preserve exact bytes and distinguish oversize and missing', () => {
    expect(
      readBlobAtBounded(root, head, 'insights/test.txt', 9).toString(),
    ).toBe('hello v2\n');
    expect(() => readBlobAtBounded(root, head, 'insights/test.txt', 8)).toThrow(
      /exceeds byte limit/,
    );
    expect(() =>
      readBlobAtBounded(root, head, 'insights/missing.txt', 9),
    ).toThrow(/missing object/);
    expect(readBlobAt(root, head, 'insights/test.txt').toString()).toBe(
      'hello v2\n',
    );
  });

  test('rejects mutable revisions and unsafe paths', () => {
    expect(() => assertFullCommit('main')).toThrow(/40-hex/);
    expect(() => assertFullCommit(head.slice(0, 8))).toThrow(/40-hex/);
    expect(() => readBlobAt(root, head, '../outside')).toThrow(/unsafe path/);
    expect(() => readBlobAt(root, head, '/abs')).toThrow(/unsafe path/);
  });

  test('blob and commit existence checks', () => {
    expect(blobExistsAt(root, head, 'insights/new.txt')).toBe(true);
    expect(blobExistsAt(root, base, 'insights/new.txt')).toBe(false);
    expect(commitExists(root, head)).toBe(true);
  });

  test('name-status diff reports added/modified/deleted', () => {
    const changes = diffPaths(root, base, head, 'insights');
    const byPath = new Map(changes.map((c) => [c.path, c.change]));
    expect(byPath.get('insights/test.txt')).toBe('modified');
    expect(byPath.get('insights/new.txt')).toBe('added');
  });

  test('shallow detection reports false for full clone', () => {
    expect(isShallow(root)).toBe(false);
  });

  test('rejects symlink entries and tree paths', () => {
    symlinkSync('test.txt', join(root, 'insights', 'link.txt'));
    git(['add', 'insights/link.txt']);
    git(['commit', '-q', '-m', 'link']);
    const linkHead = git(['rev-parse', 'HEAD']);
    expect(() => readBlobAt(root, linkHead, 'insights/link.txt')).toThrow(
      /not a regular file/,
    );
    expect(blobExistsAt(root, linkHead, 'insights/link.txt')).toBe(false);
    expect(() => readBlobAt(root, head, 'insights')).toThrow(
      /not a regular file/,
    );
    expect(blobExistsAt(root, head, 'insights')).toBe(false);
  });

  test('rejects tree and blob object IDs as revisions', () => {
    const treeOid = git(['rev-parse', `${head}^{tree}`]);
    const blobOid = git(['rev-parse', `${head}:insights/test.txt`]);
    expect(() => readBlobAt(root, treeOid, 'insights/test.txt')).toThrow(
      /not a commit object/,
    );
    expect(() => readBlobAt(root, blobOid, 'insights/test.txt')).toThrow(
      /not a commit object/,
    );
    expect(commitExists(root, treeOid)).toBe(false);
    expect(blobExistsAt(root, treeOid, 'insights/test.txt')).toBe(false);
    expect(() => diffPaths(root, treeOid, head)).toThrow(/not a commit object/);
    expect(() =>
      diffHunkForPath(root, base, treeOid, 'insights/test.txt', 4096),
    ).toThrow(/not a commit object/);
  });

  test('ignores replacement objects', () => {
    git(['replace', head, base]);
    try {
      expect(readBlobAt(root, head, 'insights/test.txt').toString('utf8')).toBe(
        'hello v2\n',
      );
      expect(blobExistsAt(root, head, 'insights/new.txt')).toBe(true);
      expect(commitExists(root, head)).toBe(true);
    } finally {
      git(['replace', '-d', head]);
    }
  });

  test('ignores inherited Git environment', () => {
    const previous = process.env.GIT_DIR;
    process.env.GIT_DIR = join(root, 'not-a-repository');
    try {
      expect(readBlobAt(root, head, 'insights/test.txt').toString('utf8')).toBe(
        'hello v2\n',
      );
    } finally {
      if (previous === undefined) delete process.env.GIT_DIR;
      else process.env.GIT_DIR = previous;
    }
  });
});

import { describe, expect, test } from 'bun:test';
import { createHmac, createVerify, generateKeyPairSync } from 'node:crypto';
import {
  GITHUB_API_ORIGIN,
  GitHubApiError,
  GitHubConfigurationError,
  GitHubPromotionClient,
  GitHubProtocolError,
  GitHubRateLimitError,
  GitHubTransportError,
  INSTALLATION_PERMISSIONS,
  PROMOTION_BASE_BRANCH,
  PROMOTION_CANDIDATE_BRANCH,
  PROMOTION_CHECK_NAME,
  WebhookVerificationError,
  createAppJwt,
  isMaintainerPermission,
  parseWebhookDelivery,
  verifyWebhookSignature,
} from './promotion-github';
import type {
  GitHubFetch,
  GitHubFetchResponse,
  HeaderSource,
} from './promotion-github';

const appId = 4242;
const installationId = 5150;
const repository = 'owner/repo';
const repositoryName = 'repo';
const tokenUrl = `${GITHUB_API_ORIGIN}/app/installations/${installationId}/access_tokens`;
const validToken = 'ghs_test_installation_token_0123456789';
const webhookSecret = 'webhook-secret-that-never-appears';
const deliveryId = '01234567-89ab-4cde-8f01-23456789abcd';
const headSha = 'a'.repeat(40);
const baseSha = 'b'.repeat(40);
const otherSha = 'c'.repeat(40);
const botUserId = 9001;
const botLogin = 'promotion-gate[bot]';

const { privateKey, publicKey } = generateKeyPairSync('rsa', {
  modulusLength: 2048,
});
const privateKeyPem = privateKey
  .export({ type: 'pkcs8', format: 'pem' })
  .toString();
const publicKeyPem = publicKey
  .export({ type: 'spki', format: 'pem' })
  .toString();

interface MutableClock {
  now(): number;
  advance(milliseconds: number): void;
}

function mutableClock(start = 1_700_000_000_000): MutableClock {
  let value = start;
  return {
    now: () => value,
    advance(milliseconds: number) {
      value += milliseconds;
    },
  };
}

interface RecordedCall {
  url: string;
  method: string;
  headers: Record<string, string>;
  body: string | undefined;
}

interface HarnessOptions {
  clock?: MutableClock;
  token?: (now: number) => unknown;
}

interface Harness {
  client: GitHubPromotionClient;
  calls: RecordedCall[];
  clock: MutableClock;
}

function responseJson(
  value: unknown,
  status = 200,
  headers: Record<string, string> = {},
): GitHubFetchResponse {
  return new Response(JSON.stringify(value), {
    status,
    headers: { 'content-type': 'application/json', ...headers },
  });
}

function responseText(value: string, status = 200): GitHubFetchResponse {
  return new Response(value, { status });
}

function harness(
  route: (
    call: RecordedCall,
  ) => GitHubFetchResponse | Promise<GitHubFetchResponse> | undefined,
  options: HarnessOptions = {},
): Harness {
  const clock = options.clock ?? mutableClock();
  const calls: RecordedCall[] = [];
  const fetch: GitHubFetch = async (url, init) => {
    const call: RecordedCall = {
      url,
      method: init.method,
      headers: { ...init.headers },
      body: init.body,
    };
    calls.push(call);
    if (call.url === tokenUrl && call.method === 'POST')
      return responseJson(
        options.token
          ? options.token(clock.now())
          : installationTokenPayload(clock.now() + 60 * 60 * 1000),
      );
    const response = await route(call);
    return response ?? responseJson({ message: 'not found' }, 404);
  };
  const client = new GitHubPromotionClient({
    appId,
    installationId,
    privateKeyPem,
    repository,
    fetch,
    now: clock.now,
  });
  return { client, calls, clock };
}

function installationTokenPayload(
  expiresAt: number,
  overrides: Record<string, unknown> = {},
): Record<string, unknown> {
  return {
    token: validToken,
    expires_at: new Date(expiresAt).toISOString(),
    permissions: { ...INSTALLATION_PERMISSIONS },
    repositories: [{ full_name: repository }],
    repository_selection: 'selected',
    ...overrides,
  };
}

function pathAndQuery(call: RecordedCall): string {
  const url = new URL(call.url);
  return `${url.pathname}${url.search}`;
}

function authorizationBearer(call: RecordedCall): string {
  const header = call.headers.authorization ?? '';
  expect(header.startsWith('Bearer ')).toBe(true);
  return header.slice('Bearer '.length);
}

function decodeJwt(jwt: string): {
  header: Record<string, unknown>;
  payload: Record<string, unknown>;
} {
  const [header, payload] = jwt.split('.');
  return {
    header: JSON.parse(Buffer.from(header, 'base64url').toString('utf8')),
    payload: JSON.parse(Buffer.from(payload, 'base64url').toString('utf8')),
  };
}

function verifyJwt(jwt: string): boolean {
  const [header, payload, signature] = jwt.split('.');
  return createVerify('RSA-SHA256')
    .update(`${header}.${payload}`)
    .verify(publicKeyPem, Buffer.from(signature, 'base64url'));
}

async function rejection(promise: Promise<unknown>): Promise<Error> {
  try {
    await promise;
  } catch (error) {
    if (error instanceof Error) return error;
    throw error;
  }
  throw new Error('Expected the operation to reject');
}

function syncError(operation: () => unknown): Error {
  try {
    operation();
  } catch (error) {
    if (error instanceof Error) return error;
    throw error;
  }
  throw new Error('Expected the operation to throw');
}

function webhookRejection(operation: () => unknown): WebhookVerificationError {
  const error = syncError(operation);
  if (!(error instanceof WebhookVerificationError)) throw error;
  return error;
}

function refFixture(): Record<string, unknown> {
  return {
    ref: 'refs/heads/dev',
    node_id: 'ref-node',
    object: { type: 'commit', sha: headSha, url: 'https://api.github.com/x' },
  };
}

function commitFixture(): Record<string, unknown> {
  return {
    sha: headSha,
    commit: {
      message: 'promotion candidate',
      tree: { sha: otherSha },
    },
    parents: [{ sha: baseSha }],
  };
}

function pullRequestFixture(
  overrides: Record<string, unknown> = {},
): Record<string, unknown> {
  return {
    number: 7,
    state: 'open',
    title: 'Promotion dashboard',
    body: 'dashboard body',
    draft: false,
    merged: false,
    head: { ref: 'dev', sha: headSha, repo: { full_name: repository } },
    base: { ref: 'main', sha: baseSha, repo: { full_name: repository } },
    user: { id: 1, login: 'maintainer', type: 'User' },
    html_url: 'https://github.com/owner/repo/pull/7',
    updated_at: '2026-12-03T00:00:00Z',
    ...overrides,
  };
}

function botUser(
  overrides: Record<string, unknown> = {},
): Record<string, unknown> {
  return { id: botUserId, login: botLogin, type: 'Bot', ...overrides };
}

function commentFixture(
  id: number,
  body: string,
  overrides: Record<string, unknown> = {},
): Record<string, unknown> {
  return {
    id,
    body,
    user: { id: 1, login: 'maintainer', type: 'User' },
    created_at: '2026-12-03T00:00:00Z',
    updated_at: '2026-12-03T00:00:00Z',
    html_url: `https://github.com/owner/repo/pull/7#issuecomment-${id}`,
    ...overrides,
  };
}

function checkRunFixture(
  overrides: Record<string, unknown> = {},
): Record<string, unknown> {
  return {
    id: 55,
    name: PROMOTION_CHECK_NAME,
    head_sha: headSha,
    status: 'in_progress',
    conclusion: null,
    html_url: 'https://github.com/owner/repo/runs/55',
    app: { id: appId, slug: 'promotion-gate' },
    output: { title: 'Gate', summary: 'Waiting for approval' },
    ...overrides,
  };
}

function permissionFixture(
  overrides: Record<string, unknown> = {},
): Record<string, unknown> {
  return {
    permission: 'write',
    role_name: 'maintain',
    user: {
      id: 1,
      login: 'maintainer',
      type: 'User',
      permissions: {
        admin: false,
        maintain: true,
        push: true,
        triage: false,
        pull: true,
      },
    },
    ...overrides,
  };
}

function pushPayload(
  overrides: Record<string, unknown> = {},
): Record<string, unknown> {
  return {
    ref: 'refs/heads/dev',
    before: baseSha,
    after: headSha,
    created: false,
    deleted: false,
    forced: false,
    repository: { full_name: repository },
    sender: { id: 1, login: 'maintainer', type: 'User' },
    ...overrides,
  };
}

function issueCommentPayload(
  overrides: Record<string, unknown> = {},
): Record<string, unknown> {
  return {
    action: 'created',
    issue: { number: 7, pull_request: { url: 'https://api.github.com/x' } },
    comment: {
      id: 101,
      body: '/insights-approve report=r1 fingerprint=abc',
      user: { id: 1, login: 'maintainer', type: 'User' },
      author_association: 'MEMBER',
    },
    repository: { full_name: repository },
    sender: { id: 1, login: 'maintainer', type: 'User' },
    ...overrides,
  };
}

function pullRequestPayload(
  overrides: Record<string, unknown> = {},
): Record<string, unknown> {
  return {
    action: 'synchronize',
    number: 7,
    pull_request: {
      number: 7,
      state: 'open',
      title: 'Promotion dashboard',
      body: null,
      draft: false,
      merged: false,
      merge_commit_sha: null,
      head: { ref: 'dev', sha: headSha, repo: { full_name: repository } },
      base: { ref: 'main', sha: baseSha, repo: { full_name: repository } },
      user: { id: 1, login: 'maintainer', type: 'User' },
    },
    repository: { full_name: repository },
    sender: { id: 1, login: 'maintainer', type: 'User' },
    ...overrides,
  };
}

function signatureFor(body: string, secret = webhookSecret): string {
  return `sha256=${createHmac('sha256', secret)
    .update(body, 'utf8')
    .digest('hex')}`;
}

function webhookHeaders(
  event: string,
  body: string,
  options: { delivery?: string; secret?: string } = {},
): Record<string, string> {
  return {
    'X-GitHub-Delivery': options.delivery ?? deliveryId,
    'X-GitHub-Event': event,
    'X-Hub-Signature-256': signatureFor(body, options.secret),
    'Content-Type': 'application/json',
  };
}

describe('GitHub App JWT', () => {
  test('mints short-lived RS256 claims signed by the supplied key', () => {
    const now = 1_700_000_123_456;
    const jwt = createAppJwt({ appId, privateKeyPem, now });
    const decoded = decodeJwt(jwt);
    expect(decoded.header).toEqual({ alg: 'RS256', typ: 'JWT' });
    expect(decoded.payload.iss).toBe(appId);
    expect(decoded.payload.iat).toBe(Math.floor(now / 1000) - 60);
    expect(decoded.payload.exp).toBe(Number(decoded.payload.iat) + 60 * 10);
    expect(verifyJwt(jwt)).toBe(true);
  });

  test('uses the injected clock and rejects non-RSA or short keys', () => {
    const first = decodeJwt(
      createAppJwt({ appId, privateKeyPem, now: 1_700_000_000_000 }),
    );
    const second = decodeJwt(
      createAppJwt({ appId, privateKeyPem, now: 1_800_000_000_000 }),
    );
    expect(second.payload.iat).not.toBe(first.payload.iat);

    const ec = generateKeyPairSync('ec', { namedCurve: 'prime256v1' });
    const nonRsa = syncError(() =>
      createAppJwt({
        appId,
        privateKeyPem: ec.privateKey
          .export({ type: 'pkcs8', format: 'pem' })
          .toString(),
        now: 1_700_000_000_000,
      }),
    );
    expect(nonRsa).toBeInstanceOf(GitHubConfigurationError);
    expect(nonRsa.message).not.toContain('BEGIN');

    const short = generateKeyPairSync('rsa', { modulusLength: 1024 });
    const shortKey = syncError(() =>
      createAppJwt({
        appId,
        privateKeyPem: short.privateKey
          .export({ type: 'pkcs8', format: 'pem' })
          .toString(),
        now: 1_700_000_000_000,
      }),
    );
    expect(shortKey).toBeInstanceOf(GitHubConfigurationError);
    expect(shortKey.message).not.toContain('BEGIN');

    expect(() =>
      createAppJwt({ appId, privateKeyPem: 'not a key', now: 0 }),
    ).toThrow(GitHubConfigurationError);
    expect(() => createAppJwt({ appId: 0, privateKeyPem, now: 0 })).toThrow(
      GitHubConfigurationError,
    );
  });
});

describe('installation tokens', () => {
  test('requests exactly one repository with least-privilege permissions and caches', async () => {
    const h = harness(() => undefined);
    const first = await h.client.installationToken();
    const second = await h.client.installationToken();

    expect(first).toBe(validToken);
    expect(second).toBe(validToken);
    expect(h.calls).toHaveLength(1);
    const call = h.calls[0];
    expect(call.url).toBe(tokenUrl);
    expect(call.method).toBe('POST');
    const jwt = authorizationBearer(call);
    expect(verifyJwt(jwt)).toBe(true);
    const claims = decodeJwt(jwt).payload;
    expect(claims.iss).toBe(appId);
    expect(claims.exp).toBe(Number(claims.iat) + 600);
    expect(JSON.parse(call.body ?? '')).toEqual({
      repositories: [repositoryName],
      permissions: INSTALLATION_PERMISSIONS,
    });
  });

  test('refreshes a token before it expires', async () => {
    const clock = mutableClock();
    const h = harness(() => undefined, {
      clock,
      token: (now) => installationTokenPayload(now + 10 * 60 * 1000),
    });
    expect(await h.client.installationToken()).toBe(validToken);
    clock.advance(8 * 60 * 1000);
    expect(await h.client.installationToken()).toBe(validToken);
    expect(h.calls.filter((call) => call.url === tokenUrl)).toHaveLength(2);
  });

  test('deduplicates concurrent token requests', async () => {
    const h = harness(() => undefined);
    const [first, second] = await Promise.all([
      h.client.installationToken(),
      h.client.installationToken(),
    ]);
    expect(first).toBe(validToken);
    expect(second).toBe(validToken);
    expect(h.calls.filter((call) => call.url === tokenUrl)).toHaveLength(1);
  });

  test('rejects tokens for another repository without echoing the token', async () => {
    const leaked = 'ghs_should_never_appear_in_an_error';
    const h = harness(() => undefined, {
      token: (now) =>
        installationTokenPayload(now + 60 * 60 * 1000, {
          token: leaked,
          repositories: [{ full_name: 'owner/other' }],
        }),
    });
    const error = await rejection(h.client.installationToken());
    expect(error).toBeInstanceOf(GitHubConfigurationError);
    expect(error.message).not.toContain(leaked);
  });

  test('rejects expired, long-lived, or under-scoped tokens', async () => {
    const expired = harness(() => undefined, {
      token: (now) => installationTokenPayload(now - 1000),
    });
    expect(await rejection(expired.client.installationToken())).toBeInstanceOf(
      GitHubProtocolError,
    );

    const longLived = harness(() => undefined, {
      token: (now) => installationTokenPayload(now + 3 * 60 * 60 * 1000),
    });
    expect(
      await rejection(longLived.client.installationToken()),
    ).toBeInstanceOf(GitHubProtocolError);

    const weak = harness(() => undefined, {
      token: (now) =>
        installationTokenPayload(now + 60 * 60 * 1000, {
          permissions: { ...INSTALLATION_PERMISSIONS, checks: 'read' },
        }),
    });
    expect(await rejection(weak.client.installationToken())).toBeInstanceOf(
      GitHubConfigurationError,
    );

    const extra = harness(() => undefined, {
      token: (now) =>
        installationTokenPayload(now + 60 * 60 * 1000, {
          permissions: {
            ...INSTALLATION_PERMISSIONS,
            administration: 'read',
          },
        }),
    });
    expect(await rejection(extra.client.installationToken())).toBeInstanceOf(
      GitHubConfigurationError,
    );
  });
});

describe('REST transport', () => {
  test('reads refs and commits with a bearer installation token', async () => {
    const h = harness((call) => {
      const path = new URL(call.url).pathname;
      if (call.method === 'GET' && path.endsWith('/git/ref/heads/dev'))
        return responseJson(refFixture());
      if (call.method === 'GET' && path.endsWith(`/commits/${headSha}`))
        return responseJson(commitFixture());
      return undefined;
    });

    const ref = await h.client.getBranchHead('dev');
    expect(ref).toEqual({
      ref: 'refs/heads/dev',
      nodeId: 'ref-node',
      object: { type: 'commit', sha: headSha },
    });

    const commit = await h.client.getCommit(headSha);
    expect(commit.sha).toBe(headSha);
    expect(commit.parents).toEqual([baseSha]);

    const apiCalls = h.calls.filter((call) => call.url !== tokenUrl);
    expect(apiCalls.map((call) => new URL(call.url).pathname)).toEqual([
      '/repos/owner/repo/git/ref/heads/dev',
      `/repos/owner/repo/commits/${headSha}`,
    ]);
    for (const call of apiCalls) {
      expect(authorizationBearer(call)).toBe(validToken);
      expect(call.headers.accept).toBe('application/vnd.github+json');
      expect(call.headers['x-github-api-version']).toBe('2022-11-28');
    }
  });

  test('compares a candidate with its base', async () => {
    const h = harness((call) => {
      if (
        call.method === 'GET' &&
        new URL(call.url).pathname === '/repos/owner/repo/compare/dev...main'
      )
        return responseJson({
          status: 'ahead',
          ahead_by: 2,
          behind_by: 0,
          total_commits: 2,
        });
      return undefined;
    });
    expect(await h.client.compareCommits('dev', 'main')).toEqual({
      status: 'ahead',
      aheadBy: 2,
      behindBy: 0,
      totalCommits: 2,
    });
  });

  const queuedPullRequest = (number: number, sha: string) => ({
    pullRequest: {
      number,
      state: 'OPEN',
      headRefName: 'dev',
      headRefOid: sha,
      baseRefName: 'main',
      headRepository: { nameWithOwner: repository },
      baseRepository: { nameWithOwner: repository },
      repository: { nameWithOwner: repository },
    },
  });

  test('reads every merge-queue entry without deduplicating', async () => {
    let graphqlCalls = 0;
    const h = harness((call) => {
      if (call.method !== 'POST' || call.url !== `${GITHUB_API_ORIGIN}/graphql`)
        return undefined;
      graphqlCalls += 1;
      expect(authorizationBearer(call)).toBe(validToken);
      const body = JSON.parse(call.body ?? '{}') as {
        query: string;
        variables: {
          owner: string;
          name: string;
          branch: string;
          cursor?: string;
        };
      };
      expect(body.query).toContain('pullRequest');
      expect(body.query).toContain('headRefOid');
      expect(body.query).not.toContain('headCommit');
      expect(body.variables.owner).toBe('owner');
      expect(body.variables.name).toBe('repo');
      expect(body.variables.branch).toBe('main');
      if (graphqlCalls === 1) {
        expect(body.variables.cursor).toBeUndefined();
        return responseJson({
          data: {
            repository: {
              mergeQueue: {
                entries: {
                  nodes: [queuedPullRequest(7, headSha)],
                  pageInfo: { hasNextPage: true, endCursor: 'page-2' },
                },
              },
            },
          },
        });
      }
      if (graphqlCalls === 2) {
        expect(body.variables.cursor).toBe('page-2');
        return responseJson({
          data: {
            repository: {
              mergeQueue: {
                entries: {
                  nodes: [
                    queuedPullRequest(8, otherSha),
                    queuedPullRequest(7, headSha),
                  ],
                  pageInfo: { hasNextPage: false, endCursor: null },
                },
              },
            },
          },
        });
      }
      return responseJson({
        data: { repository: { mergeQueue: null } },
      });
    });

    const entries = await h.client.getMergeQueueEntries('main');
    expect(entries.map((entry) => [entry.number, entry.headSha])).toEqual([
      [7, headSha],
      [8, otherSha],
      [7, headSha],
    ]);
    expect(entries[0]).toMatchObject({
      state: 'OPEN',
      headRef: 'dev',
      baseRef: 'main',
      headRepository: repository,
      baseRepository: repository,
      repository,
    });
    expect(
      await rejection(h.client.getMergeQueueEntries('main')),
    ).toBeInstanceOf(GitHubProtocolError);

    const degraded = harness(() =>
      responseJson({ errors: [{ message: 'unavailable' }] }),
    );
    const error = await rejection(degraded.client.getMergeQueueEntries('main'));
    if (!(error instanceof GitHubProtocolError)) throw error;
  });

  test('rejects incomplete queued pull request identity', async () => {
    const h = harness((call) => {
      if (call.url !== `${GITHUB_API_ORIGIN}/graphql`) return undefined;
      const entry = queuedPullRequest(7, headSha);
      return responseJson({
        data: {
          repository: {
            mergeQueue: {
              entries: {
                nodes: [
                  {
                    pullRequest: { ...entry.pullRequest, headRepository: null },
                  },
                ],
                pageInfo: { hasNextPage: false, endCursor: null },
              },
            },
          },
        },
      });
    });
    expect(
      await rejection(h.client.getMergeQueueEntries('main')),
    ).toBeInstanceOf(GitHubProtocolError);
  });

  test('fails closed instead of returning a truncated merge queue', async () => {
    let page = 0;
    const h = harness((call) => {
      if (call.method !== 'POST' || call.url !== `${GITHUB_API_ORIGIN}/graphql`)
        return undefined;
      page += 1;
      return responseJson({
        data: {
          repository: {
            mergeQueue: {
              entries: {
                nodes: [queuedPullRequest(7, headSha)],
                pageInfo: { hasNextPage: true, endCursor: `page-${page}` },
              },
            },
          },
        },
      });
    });
    const error = await rejection(h.client.getMergeQueueEntries('main'));
    if (!(error instanceof GitHubProtocolError)) throw error;
    expect(page).toBe(20);
  });

  test('surfaces HTTP failures without leaking the token or response body', async () => {
    const leakedBody = `${validToken} should not be logged`;
    const h = harness((call) => {
      if (
        call.method === 'GET' &&
        new URL(call.url).pathname.endsWith('/pulls/7')
      )
        return responseJson({ message: leakedBody }, 500);
      return undefined;
    });
    const error = await rejection(h.client.getPullRequest(7));
    if (!(error instanceof GitHubApiError)) throw error;
    const apiError = error;
    expect(apiError.status).toBe(500);
    expect(apiError.method).toBe('GET');
    expect(apiError.path).toBe('/repos/owner/repo/pulls/7');
    expect(apiError.message).not.toContain(validToken);
    expect(apiError.message).not.toContain('should not be logged');
  });

  test('classifies rate limits and preserves reset metadata', async () => {
    const reset = 1_700_003_600;
    const h = harness((call) => {
      if (
        call.method === 'GET' &&
        new URL(call.url).pathname.endsWith('/pulls/7')
      )
        return responseJson({}, 403, {
          'x-ratelimit-limit': '5000',
          'x-ratelimit-remaining': '0',
          'x-ratelimit-reset': String(reset),
          'retry-after': '60',
        });
      return undefined;
    });
    const error = await rejection(h.client.getPullRequest(7));
    if (!(error instanceof GitHubRateLimitError)) throw error;
    const rateLimit = error;
    expect(rateLimit.status).toBe(403);
    expect(rateLimit.rateLimit).toEqual({
      limit: 5000,
      remaining: 0,
      resetAt: new Date(reset * 1000).toISOString(),
      retryAfterSeconds: 60,
    });
    expect(rateLimit.message).not.toContain(validToken);
  });

  test('wraps network failures and malformed responses safely', async () => {
    const network = harness((call) => {
      if (
        call.method === 'GET' &&
        new URL(call.url).pathname.endsWith('/pulls/7')
      )
        throw new Error(`socket failed for ${validToken}`);
      return undefined;
    });
    const networkError = await rejection(network.client.getPullRequest(7));
    expect(networkError).toBeInstanceOf(GitHubTransportError);
    expect(networkError.message).not.toContain(validToken);

    const malformed = harness((call) => {
      if (
        call.method === 'GET' &&
        new URL(call.url).pathname.endsWith('/pulls/7')
      )
        return responseText('not-json');
      return undefined;
    });
    expect(await rejection(malformed.client.getPullRequest(7))).toBeInstanceOf(
      GitHubProtocolError,
    );
  });

  test('rejects unsafe configuration before any request', () => {
    expect(
      () =>
        new GitHubPromotionClient({
          appId,
          installationId,
          privateKeyPem,
          repository: 'owner/repo/extra',
        }),
    ).toThrow(GitHubConfigurationError);
    expect(
      () =>
        new GitHubPromotionClient({
          appId,
          installationId,
          privateKeyPem: 'not a key',
          repository,
        }),
    ).toThrow(GitHubConfigurationError);
  });
});

describe('collaborator permissions', () => {
  test('preserves the complete response and uses role flags, not legacy permission', async () => {
    const h = harness((call) => {
      if (
        call.method === 'GET' &&
        new URL(call.url).pathname ===
          '/repos/owner/repo/collaborators/maintainer/permission'
      )
        return responseJson(permissionFixture());
      return undefined;
    });
    const permission = await h.client.getRepositoryPermission('maintainer');
    expect(permission.permission).toBe('write');
    expect(permission.roleName).toBe('maintain');
    expect(permission.userPermissions?.maintain).toBe(true);
    expect(permission.raw.role_name).toBe('maintain');
    expect(isMaintainerPermission(permission)).toBe(true);
  });

  test('does not authorize legacy write or custom roles without flags', async () => {
    const h = harness((call) => {
      if (call.method !== 'GET') return undefined;
      if (
        new URL(call.url).pathname.endsWith('/collaborators/writer/permission')
      )
        return responseJson(
          permissionFixture({
            role_name: 'write',
            user: {
              id: 2,
              login: 'writer',
              type: 'User',
              permissions: {
                admin: false,
                maintain: false,
                push: true,
                triage: false,
                pull: true,
              },
            },
          }),
        );
      if (
        new URL(call.url).pathname.endsWith('/collaborators/custom/permission')
      )
        return responseJson(
          permissionFixture({
            role_name: 'Release Manager',
            permission: 'admin',
            user: {
              id: 3,
              login: 'custom',
              type: 'User',
              permissions: {
                admin: false,
                maintain: false,
                push: true,
                triage: false,
                pull: true,
              },
            },
          }),
        );
      return undefined;
    });

    expect(
      isMaintainerPermission(await h.client.getRepositoryPermission('writer')),
    ).toBe(false);
    expect(
      isMaintainerPermission(await h.client.getRepositoryPermission('custom')),
    ).toBe(false);
  });

  test('accepts an explicitly flagged custom role only through the flags', async () => {
    const h = harness((call) => {
      if (
        call.method === 'GET' &&
        new URL(call.url).pathname.endsWith('/collaborators/custom/permission')
      )
        return responseJson(
          permissionFixture({
            role_name: 'Release Manager',
            user: {
              id: 3,
              login: 'custom',
              type: 'User',
              permissions: {
                admin: false,
                maintain: true,
                push: true,
                triage: false,
                pull: true,
              },
            },
          }),
        );
      return undefined;
    });
    const permission = await h.client.getRepositoryPermission('custom');
    expect(permission.roleName).toBe('Release Manager');
    expect(isMaintainerPermission(permission)).toBe(true);
  });

  test('rejects a permission response without a user or known role', async () => {
    const h = harness((call) => {
      if (
        call.method === 'GET' &&
        new URL(call.url).pathname.endsWith('/collaborators/ghost/permission')
      )
        return responseJson({
          permission: 'admin',
          role_name: null,
          user: null,
        });
      return undefined;
    });
    const permission = await h.client.getRepositoryPermission('ghost');
    expect(isMaintainerPermission(permission)).toBe(false);
  });
});

describe('comments, checks, and dashboard', () => {
  test('upserts one marker comment instead of stacking duplicates', async () => {
    const marker = '<!-- insights-promotion-dashboard:v1 -->';
    let stored: Record<string, unknown> | null = null;
    let created = 0;
    let patched = 0;
    const h = harness((call) => {
      const path = pathAndQuery(call);
      const pathname = new URL(call.url).pathname;
      if (
        call.method === 'GET' &&
        pathname === '/repos/owner/repo/issues/7/comments'
      ) {
        expect(path).toBe(
          '/repos/owner/repo/issues/7/comments?per_page=100&page=1',
        );
        return responseJson(stored ? [stored] : []);
      }
      if (
        call.method === 'POST' &&
        pathname === '/repos/owner/repo/issues/7/comments'
      ) {
        const input = JSON.parse(call.body ?? '') as { body: string };
        stored = commentFixture(101, input.body, { user: botUser() });
        created += 1;
        return responseJson(stored, 201);
      }
      if (
        call.method === 'PATCH' &&
        pathname === '/repos/owner/repo/issues/comments/101'
      ) {
        const input = JSON.parse(call.body ?? '') as { body: string };
        stored = commentFixture(101, input.body, {
          user: botUser(),
          updated_at: '2026-12-03T01:00:00Z',
        });
        patched += 1;
        return responseJson(stored);
      }
      return undefined;
    });

    const first = await h.client.upsertPullRequestComment(
      7,
      marker,
      `${marker}\nfirst render`,
      botUserId,
    );
    expect(first.created).toBe(true);
    expect(first.comment.id).toBe(101);
    const second = await h.client.upsertPullRequestComment(
      7,
      marker,
      `${marker}\nsecond render`,
      botUserId,
    );
    expect(second.created).toBe(false);
    expect(second.comment.id).toBe(101);
    expect(created).toBe(1);
    expect(patched).toBe(1);
  });

  test('ignores foreign markers and updates only the trusted bot marker', async () => {
    const marker = '<!-- insights-promotion-dashboard:v1 -->';
    const foreign = commentFixture(201, `${marker}\nforeign`, {
      user: { id: 2, login: 'attacker', type: 'User' },
    });
    const owned = commentFixture(202, `${marker}\nprevious`, {
      user: botUser(),
    });
    const patchedPaths: string[] = [];
    const h = harness((call) => {
      const pathname = new URL(call.url).pathname;
      if (
        call.method === 'GET' &&
        pathname === '/repos/owner/repo/issues/7/comments'
      )
        return responseJson([foreign, owned]);
      if (
        call.method === 'PATCH' &&
        pathname.startsWith('/repos/owner/repo/issues/comments/')
      ) {
        patchedPaths.push(pathname);
        const input = JSON.parse(call.body ?? '') as { body: string };
        return responseJson(
          commentFixture(202, input.body, { user: botUser() }),
        );
      }
      return undefined;
    });

    const result = await h.client.upsertPullRequestComment(
      7,
      marker,
      `${marker}\nnext`,
      botUserId,
    );
    expect(result.created).toBe(false);
    expect(result.comment.id).toBe(202);
    expect(patchedPaths).toEqual(['/repos/owner/repo/issues/comments/202']);
  });

  test('creates an owned comment when only foreign markers exist', async () => {
    const marker = '<!-- insights-promotion-dashboard:v1 -->';
    const foreign = commentFixture(201, `${marker}\nforeign`, {
      user: { id: 2, login: 'attacker', type: 'User' },
    });
    let creates = 0;
    const h = harness((call) => {
      const pathname = new URL(call.url).pathname;
      if (
        call.method === 'GET' &&
        pathname === '/repos/owner/repo/issues/7/comments'
      )
        return responseJson([foreign]);
      if (
        call.method === 'POST' &&
        pathname === '/repos/owner/repo/issues/7/comments'
      ) {
        creates += 1;
        const input = JSON.parse(call.body ?? '') as { body: string };
        return responseJson(
          commentFixture(203, input.body, { user: botUser() }),
          201,
        );
      }
      return undefined;
    });

    const result = await h.client.upsertPullRequestComment(
      7,
      marker,
      `${marker}\nnew`,
      botUserId,
    );
    expect(result.created).toBe(true);
    expect(result.comment.id).toBe(203);
    expect(creates).toBe(1);
  });

  test('fails closed on duplicate trusted bot marker comments', async () => {
    const marker = '<!-- insights-promotion-dashboard:v1 -->';
    const first = commentFixture(301, `${marker}\nfirst`, {
      user: botUser(),
    });
    const second = commentFixture(302, `${marker}\nsecond`, {
      user: botUser(),
    });
    const h = harness((call) => {
      if (
        call.method === 'GET' &&
        new URL(call.url).pathname === '/repos/owner/repo/issues/7/comments'
      )
        return responseJson([first, second]);
      return undefined;
    });

    const error = await rejection(
      h.client.upsertPullRequestComment(
        7,
        marker,
        `${marker}\nnext`,
        botUserId,
      ),
    );
    expect(error).toBeInstanceOf(GitHubConfigurationError);
    expect(error.message).toContain('Multiple trusted bot comments');
  });

  test('updates only its own check run and refuses duplicates across apps', async () => {
    let status = 'in_progress';
    let patchedBody: Record<string, unknown> | null = null;
    const h = harness((call) => {
      const pathname = new URL(call.url).pathname;
      if (
        call.method === 'GET' &&
        pathname.endsWith(`/commits/${headSha}/check-runs`)
      )
        return responseJson({
          total_count: 1,
          check_runs: [
            checkRunFixture({
              status,
              conclusion: status === 'completed' ? 'success' : null,
            }),
          ],
        });
      if (
        call.method === 'PATCH' &&
        pathname === '/repos/owner/repo/check-runs/55'
      ) {
        patchedBody = JSON.parse(call.body ?? '') as Record<string, unknown>;
        status = 'completed';
        return responseJson(
          checkRunFixture({ status: 'completed', conclusion: 'success' }),
        );
      }
      if (call.method === 'POST' && pathname === '/repos/owner/repo/check-runs')
        return responseJson(checkRunFixture({ id: 56 }), 201);
      return undefined;
    });

    const result = await h.client.upsertCheckRun({
      name: PROMOTION_CHECK_NAME,
      headSha,
      status: 'completed',
      conclusion: 'success',
      output: { title: 'Gate', summary: 'Approved' },
    });
    expect(result.created).toBe(false);
    expect(result.checkRun.id).toBe(55);
    expect(patchedBody).toEqual({
      status: 'completed',
      conclusion: 'success',
      output: { title: 'Gate', summary: 'Approved' },
    });

    const foreign = harness((call) => {
      const pathname = new URL(call.url).pathname;
      if (
        call.method === 'GET' &&
        pathname.endsWith(`/commits/${headSha}/check-runs`)
      )
        return responseJson({
          total_count: 1,
          check_runs: [checkRunFixture({ app: { id: 999 } })],
        });
      if (call.method === 'POST' && pathname === '/repos/owner/repo/check-runs')
        return responseJson(checkRunFixture({ id: 56 }), 201);
      return undefined;
    });
    const created = await foreign.client.upsertCheckRun({
      name: PROMOTION_CHECK_NAME,
      headSha,
      status: 'queued',
    });
    expect(created.created).toBe(true);
    expect(created.checkRun.id).toBe(56);
  });

  test('accepts GitHub Actions checks with null output title and summary', async () => {
    const h = harness((call) => {
      const pathname = new URL(call.url).pathname;
      if (
        call.method === 'GET' &&
        pathname.endsWith(`/commits/${headSha}/check-runs`)
      )
        return responseJson({
          total_count: 1,
          check_runs: [
            checkRunFixture({
              id: 77,
              name: 'Test & Build Gate',
              app: { id: 15368, slug: 'github-actions' },
              status: 'completed',
              conclusion: 'success',
              output: { title: null, summary: null, text: null },
            }),
          ],
        });
      return undefined;
    });

    const runs = await h.client.listCheckRuns(headSha);
    expect(runs).toHaveLength(1);
    expect(runs[0]).toMatchObject({
      id: 77,
      name: 'Test & Build Gate',
      appId: 15368,
      conclusion: 'success',
      output: { title: '', summary: '' },
    });
  });

  test('publishes group failure without modifying a newer foreign success', async () => {
    const h = harness((call) => {
      const pathname = new URL(call.url).pathname;
      if (
        call.method === 'GET' &&
        pathname.endsWith(`/commits/${headSha}/check-runs`)
      )
        return responseJson({
          total_count: 2,
          check_runs: [
            checkRunFixture({
              id: 99,
              app: { id: 999 },
              status: 'completed',
              conclusion: 'success',
            }),
            checkRunFixture({ status: 'completed', conclusion: 'success' }),
          ],
        });
      if (
        call.method === 'PATCH' &&
        pathname === '/repos/owner/repo/check-runs/55'
      ) {
        expect(JSON.parse(call.body ?? '')).toMatchObject({
          status: 'completed',
          conclusion: 'failure',
        });
        return responseJson(
          checkRunFixture({ status: 'completed', conclusion: 'failure' }),
        );
      }
      return undefined;
    });
    const result = await h.client.upsertCheckRun({
      name: PROMOTION_CHECK_NAME,
      headSha,
      status: 'completed',
      conclusion: 'failure',
      output: { title: 'Gate', summary: 'Blocked' },
    });
    expect(result.created).toBe(false);
    expect(result.checkRun.id).toBe(55);
    expect(result.checkRun.conclusion).toBe('failure');
    expect(
      h.calls
        .filter((call) => call.method === 'PATCH')
        .map((call) => new URL(call.url).pathname),
    ).toEqual(['/repos/owner/repo/check-runs/55']);
  });

  test('reuses one dashboard pull request and leaves identical renders alone', async () => {
    const pr = pullRequestFixture();
    let current = pr;
    let patches = 0;
    let creates = 0;
    const h = harness((call) => {
      const url = new URL(call.url);
      if (call.method === 'GET' && url.pathname === '/repos/owner/repo/pulls') {
        expect(url.searchParams.get('state')).toBe('open');
        expect(url.searchParams.get('head')).toBe('owner:dev');
        expect(url.searchParams.get('base')).toBe('main');
        return responseJson([current]);
      }
      if (
        call.method === 'PATCH' &&
        url.pathname === '/repos/owner/repo/pulls/7'
      ) {
        const input = JSON.parse(call.body ?? '') as {
          title: string;
          body: string;
        };
        current = pullRequestFixture(input);
        patches += 1;
        return responseJson(current);
      }
      if (
        call.method === 'POST' &&
        url.pathname === '/repos/owner/repo/pulls'
      ) {
        creates += 1;
        return responseJson(pullRequestFixture(), 201);
      }
      return undefined;
    });

    const unchanged = await h.client.ensurePromotionDashboard({
      title: 'Promotion dashboard',
      body: 'dashboard body',
    });
    expect(unchanged.created).toBe(false);
    expect(unchanged.updated).toBe(false);
    expect(patches).toBe(0);
    expect(creates).toBe(0);

    const changed = await h.client.ensurePromotionDashboard({
      title: 'Promotion dashboard',
      body: 'new body',
    });
    expect(changed.created).toBe(false);
    expect(changed.updated).toBe(true);
    expect(patches).toBe(1);

    const empty = harness((call) => {
      const url = new URL(call.url);
      if (call.method === 'GET' && url.pathname === '/repos/owner/repo/pulls')
        return responseJson([]);
      if (
        call.method === 'POST' &&
        url.pathname === '/repos/owner/repo/pulls'
      ) {
        const input = JSON.parse(call.body ?? '') as Record<string, unknown>;
        expect(input.head).toBe(PROMOTION_CANDIDATE_BRANCH);
        expect(input.base).toBe(PROMOTION_BASE_BRANCH);
        expect(input.draft).toBe(false);
        return responseJson(pullRequestFixture(), 201);
      }
      return undefined;
    });
    const created = await empty.client.ensurePromotionDashboard({
      title: 'Promotion dashboard',
      body: 'created body',
    });
    expect(created.created).toBe(true);
  });

  test('fails closed on duplicate open dashboards', async () => {
    const h = harness((call) => {
      if (
        call.method === 'GET' &&
        new URL(call.url).pathname === '/repos/owner/repo/pulls'
      )
        return responseJson([
          pullRequestFixture({ number: 7 }),
          pullRequestFixture({ number: 8 }),
        ]);
      return undefined;
    });
    const error = await rejection(
      h.client.ensurePromotionDashboard({
        title: 'Promotion dashboard',
        body: 'body',
      }),
    );
    expect(error).toBeInstanceOf(GitHubConfigurationError);
  });
});

describe('webhook signatures and payloads', () => {
  test('verifies the exact raw body with a timing-safe digest', () => {
    const body = JSON.stringify(pushPayload());
    const signature = signatureFor(body);
    expect(verifyWebhookSignature(webhookSecret, body, signature)).toBe(true);
    expect(
      verifyWebhookSignature(
        webhookSecret,
        Buffer.from(body, 'utf8'),
        signature,
      ),
    ).toBe(true);
    expect(
      verifyWebhookSignature(
        webhookSecret,
        body.replace('refs/heads/dev', 'refs/heads/main'),
        signature,
      ),
    ).toBe(false);
    expect(
      verifyWebhookSignature(
        webhookSecret,
        body,
        signature.slice(0, -1) + (signature.endsWith('0') ? '1' : '0'),
      ),
    ).toBe(false);
    expect(verifyWebhookSignature('different-secret', body, signature)).toBe(
      false,
    );
    expect(verifyWebhookSignature(webhookSecret, body, 'sha1=abc')).toBe(false);
    expect(verifyWebhookSignature(webhookSecret, body, null)).toBe(false);
  });

  test('parses a signed push delivery exactly', () => {
    const body = JSON.stringify(pushPayload());
    const parsed = parseWebhookDelivery({
      secret: webhookSecret,
      headers: webhookHeaders('push', body),
      rawBody: body,
      repository,
    });
    expect(parsed.event).toBe('push');
    expect(parsed.deliveryId).toBe(deliveryId);
    if (parsed.event !== 'push') throw new Error('Expected a push event');
    expect(parsed.payload).toMatchObject({
      ref: 'refs/heads/dev',
      before: baseSha,
      after: headSha,
      created: false,
      deleted: false,
      forced: false,
      repository: { fullName: repository },
      sender: { login: 'maintainer', type: 'User' },
    });
  });

  test('parses issue_comment and pull_request deliveries', () => {
    const issueBody = JSON.stringify(issueCommentPayload());
    const issue = parseWebhookDelivery({
      secret: webhookSecret,
      headers: webhookHeaders('issue_comment', issueBody),
      rawBody: issueBody,
      repository,
    });
    if (issue.event !== 'issue_comment')
      throw new Error('Expected an issue_comment event');
    expect(issue.payload.issue.number).toBe(7);
    expect(issue.payload.issue.pullRequest).toBe(true);
    expect(issue.payload.comment.id).toBe(101);
    expect(issue.payload.comment.user.login).toBe('maintainer');

    const prBody = JSON.stringify(pullRequestPayload());
    const pr = parseWebhookDelivery({
      secret: webhookSecret,
      headers: webhookHeaders('pull_request', prBody),
      rawBody: prBody,
      repository,
    });
    if (pr.event !== 'pull_request')
      throw new Error('Expected a pull_request event');
    expect(pr.payload.number).toBe(7);
    expect(pr.payload.pullRequest.head).toEqual({
      ref: 'dev',
      sha: headSha,
      repository,
    });
    expect(pr.payload.pullRequest.base.ref).toBe('main');
  });

  test('parses a signed merge_group delivery without trusting its SHAs', () => {
    const body = JSON.stringify({
      action: 'checks_requested',
      merge_group: {
        head_ref: 'refs/heads/gh-readonly-queue/main/pr-42-feature',
        head_sha: headSha,
        base_ref: 'refs/heads/main',
        base_sha: baseSha,
      },
      repository: { full_name: repository },
      sender: { id: 1, login: 'maintainer', type: 'User' },
    });
    const parsed = parseWebhookDelivery({
      secret: webhookSecret,
      headers: webhookHeaders('merge_group', body),
      rawBody: body,
      repository,
    });
    if (parsed.event !== 'merge_group')
      throw new Error('Expected a merge_group event');
    expect(parsed.payload.action).toBe('checks_requested');
    expect(parsed.payload.mergeGroup).toEqual({
      headRef: 'refs/heads/gh-readonly-queue/main/pr-42-feature',
      headSha,
      baseRef: 'refs/heads/main',
      baseSha,
    });
    expect(parsed.payload.repository.fullName).toBe(repository);
  });

  test('rejects tampered signatures, secrets, and missing headers', () => {
    const body = JSON.stringify(pushPayload());
    const tampered = body.replace('refs/heads/dev', 'refs/heads/main');
    const tamperedError = webhookRejection(() =>
      parseWebhookDelivery({
        secret: webhookSecret,
        headers: webhookHeaders('push', body),
        rawBody: tampered,
        repository,
      }),
    );
    expect(tamperedError.reason).toBe('invalid-signature');
    expect(tamperedError.message).not.toContain(webhookSecret);

    const wrongSecret = webhookRejection(() =>
      parseWebhookDelivery({
        secret: webhookSecret,
        headers: webhookHeaders('push', body, {
          secret: 'another-secret',
        }),
        rawBody: body,
        repository,
      }),
    );
    expect(wrongSecret.reason).toBe('invalid-signature');

    const headers = webhookHeaders('push', body) as Record<string, string>;
    delete headers['X-Hub-Signature-256'];
    const missing = webhookRejection(() =>
      parseWebhookDelivery({
        secret: webhookSecret,
        headers: headers as HeaderSource,
        rawBody: body,
        repository,
      }),
    );
    expect(missing.reason).toBe('missing-header');
  });

  test('rejects malformed delivery metadata and unsupported events', () => {
    const body = JSON.stringify(pushPayload());
    const badDelivery = webhookRejection(() =>
      parseWebhookDelivery({
        secret: webhookSecret,
        headers: webhookHeaders('push', body, {
          delivery: 'not-a-guid',
        }),
        rawBody: body,
        repository,
      }),
    );
    expect(badDelivery.reason).toBe('malformed-delivery');

    const unsupported = webhookRejection(() =>
      parseWebhookDelivery({
        secret: webhookSecret,
        headers: webhookHeaders('fork', body),
        rawBody: body,
        repository,
      }),
    );
    expect(unsupported.reason).toBe('unsupported-event');

    const invalidJson = '{';
    const malformed = webhookRejection(() =>
      parseWebhookDelivery({
        secret: webhookSecret,
        headers: webhookHeaders('push', invalidJson),
        rawBody: invalidJson,
        repository,
      }),
    );
    expect(malformed.reason).toBe('malformed-payload');
    expect(malformed.message).not.toContain(webhookSecret);
  });

  test('rejects payloads for another repository and malformed event shapes', () => {
    const otherRepository = JSON.stringify(
      pushPayload({ repository: { full_name: 'owner/other' } }),
    );
    const mismatch = webhookRejection(() =>
      parseWebhookDelivery({
        secret: webhookSecret,
        headers: webhookHeaders('push', otherRepository),
        rawBody: otherRepository,
        repository,
      }),
    );
    expect(mismatch.reason).toBe('repository-mismatch');

    const missingAfter = JSON.stringify(pushPayload({ after: undefined }));
    const malformedPush = webhookRejection(() =>
      parseWebhookDelivery({
        secret: webhookSecret,
        headers: webhookHeaders('push', missingAfter),
        rawBody: missingAfter,
        repository,
      }),
    );
    expect(malformedPush.reason).toBe('malformed-payload');

    const zeroIssue = JSON.stringify(
      issueCommentPayload({
        issue: { number: 0, pull_request: {} },
      }),
    );
    const malformedIssue = webhookRejection(() =>
      parseWebhookDelivery({
        secret: webhookSecret,
        headers: webhookHeaders('issue_comment', zeroIssue),
        rawBody: zeroIssue,
        repository,
      }),
    );
    expect(malformedIssue.reason).toBe('malformed-payload');

    const inconsistent = JSON.stringify(pullRequestPayload({ number: 8 }));
    const malformedPr = webhookRejection(() =>
      parseWebhookDelivery({
        secret: webhookSecret,
        headers: webhookHeaders('pull_request', inconsistent),
        rawBody: inconsistent,
        repository,
      }),
    );
    expect(malformedPr.reason).toBe('malformed-payload');
    expect(malformedPr.message).not.toContain(webhookSecret);
  });

  test('honours an explicit event allowlist', () => {
    const body = JSON.stringify(issueCommentPayload());
    const error = webhookRejection(() =>
      parseWebhookDelivery({
        secret: webhookSecret,
        headers: webhookHeaders('issue_comment', body),
        rawBody: body,
        repository,
        events: ['push'],
      }),
    );
    expect(error.reason).toBe('unsupported-event');
  });
});

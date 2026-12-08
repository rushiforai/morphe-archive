// Operator-only GitHub App manifest setup for the Insights promotion gate.
//
// Two modes:
//   bun scripts/insights/github-app-setup.ts create
//   bun scripts/insights/github-app-setup.ts discover
//
// `create` starts a loopback-only server, opens GitHub's App manifest form and
// exchanges the one-time code. The App private key and webhook secret are
// written under a private directory outside the repository; they are never
// printed. `discover` uses the saved App key to find the single installation
// after the operator installs the App.
//
// Creating the App does not enable the promotion gate, install a required
// check, or publish anything.

import { createPrivateKey, createSign, randomBytes } from 'node:crypto';
import {
  chmodSync,
  existsSync,
  mkdirSync,
  readFileSync,
  writeFileSync,
} from 'node:fs';
import { homedir } from 'node:os';
import { join, resolve } from 'node:path';

const GITHUB_API = 'https://api.github.com';
const DEFAULT_DIR = join(homedir(), '.config', 'insights-promotion');
const DEFAULT_REPO = 'ihatenodejs/aidans-patches';
const APP_NAME = 'Insights Promotion Gate';

interface SavedApp {
  readonly appId: number;
  readonly slug: string;
  readonly clientId: string;
  readonly repository: string;
  readonly privateKeyPath: string;
  readonly webhookSecretPath: string;
  readonly createdAtIso: string;
  installationId?: number;
}

interface ManifestConversion {
  readonly id: number;
  readonly slug: string;
  readonly client_id: string;
  readonly pem: string;
  readonly webhook_secret: string;
}

function usage(): never {
  console.error(
    'Usage: bun scripts/insights/github-app-setup.ts create|discover|verify [--dir <private-dir>] [--repo <owner/name>]',
  );
  process.exit(2);
}

function arg(name: string, fallback: string): string {
  const index = process.argv.indexOf(name);
  if (index === -1) return fallback;
  const value = process.argv[index + 1];
  if (value === undefined || value.startsWith('--')) usage();
  return value;
}

function privateDir(): string {
  const dir = resolve(arg('--dir', DEFAULT_DIR));
  mkdirSync(dir, { recursive: true, mode: 0o700 });
  chmodSync(dir, 0o700);
  return dir;
}

function writePrivate(path: string, contents: string): void {
  writeFileSync(path, contents, { mode: 0o600, flag: 'wx' });
  chmodSync(path, 0o600);
}

function savePath(dir: string): string {
  return join(dir, 'github-app.json');
}

function loadSaved(dir: string): SavedApp {
  const path = savePath(dir);
  if (!existsSync(path))
    throw new Error(`GitHub App metadata not found: ${path}`);
  return JSON.parse(readFileSync(path, 'utf8')) as SavedApp;
}

function saveSaved(dir: string, value: SavedApp): void {
  const path = savePath(dir);
  writeFileSync(path, `${JSON.stringify(value, null, 2)}\n`, {
    mode: 0o600,
  });
  chmodSync(path, 0o600);
}

function base64url(value: string | Buffer): string {
  return Buffer.from(value)
    .toString('base64')
    .replace(/=/g, '')
    .replace(/\+/g, '-')
    .replace(/\//g, '_');
}

function appJwt(appId: number, privateKeyPath: string): string {
  const now = Math.floor(Date.now() / 1000);
  const header = base64url(JSON.stringify({ alg: 'RS256', typ: 'JWT' }));
  const payload = base64url(
    JSON.stringify({ iat: now - 60, exp: now + 540, iss: appId }),
  );
  const signingInput = `${header}.${payload}`;
  const key = createPrivateKey(readFileSync(privateKeyPath));
  const signer = createSign('RSA-SHA256');
  signer.update(signingInput);
  signer.end();
  return `${signingInput}.${base64url(signer.sign(key))}`;
}

async function api<T>(
  path: string,
  init: RequestInit & { token?: string } = {},
): Promise<T> {
  const { token, ...requestInit } = init;
  const headers = new Headers(requestInit.headers);
  headers.set('accept', 'application/vnd.github+json');
  headers.set('x-github-api-version', '2022-11-28');
  headers.set('user-agent', 'insights-promotion-app-setup');
  if (token !== undefined) headers.set('authorization', `Bearer ${token}`);
  const response = await fetch(`${GITHUB_API}${path}`, {
    ...requestInit,
    headers,
    redirect: 'error',
  });
  if (!response.ok) {
    throw new Error(`GitHub API ${path} failed with ${response.status}`);
  }
  return (await response.json()) as T;
}

async function discover(dir: string): Promise<number> {
  const saved = loadSaved(dir);
  const jwt = appJwt(saved.appId, saved.privateKeyPath);
  const installations = await api<
    Array<{
      id: number;
      account: { login: string } | null;
      repository_selection: string;
    }>
  >('/app/installations', { token: jwt });
  if (installations.length !== 1) {
    throw new Error(
      `expected exactly one installation, found ${installations.length}; install the App for the single repository first`,
    );
  }
  const installation = installations[0]!;
  saveSaved(dir, { ...saved, installationId: installation.id });
  console.log(
    JSON.stringify({
      status: 'discovered',
      appId: saved.appId,
      installationId: installation.id,
      repositorySelection: installation.repository_selection,
    }),
  );
  return installation.id;
}

async function verify(dir: string): Promise<void> {
  const saved = loadSaved(dir);
  if (saved.installationId === undefined) {
    throw new Error('installation is not discovered yet');
  }
  const jwt = appJwt(saved.appId, saved.privateKeyPath);
  const installation = await api<{
    permissions: Record<string, string>;
    repository_selection: string;
  }>(`/app/installations/${saved.installationId}`, { token: jwt });
  const token = await api<{ token: string }>(
    `/app/installations/${saved.installationId}/access_tokens`,
    { method: 'POST', token: jwt },
  );
  const repos = await api<{
    total_count: number;
    repositories: Array<{ full_name: string }>;
  }>('/installation/repositories', { token: token.token });
  const required: Record<string, string> = {
    checks: 'write',
    contents: 'read',
    issues: 'write',
    metadata: 'read',
    pull_requests: 'write',
  };
  const mismatches = Object.entries(required)
    .filter(([key, level]) => installation.permissions[key] !== level)
    .map(([key, level]) => `${key}:${level}`);
  if (
    repos.total_count !== 1 ||
    repos.repositories[0]?.full_name !== saved.repository
  ) {
    throw new Error(
      `expected exactly ${saved.repository}; installation sees ${repos.repositories.map((repo) => repo.full_name).join(', ') || 'none'}`,
    );
  }
  if (mismatches.length > 0) {
    throw new Error(
      `installation permissions differ: ${mismatches.join(', ')}`,
    );
  }
  console.log(
    JSON.stringify({
      status: 'verified',
      appId: saved.appId,
      installationId: saved.installationId,
      repository: saved.repository,
      permissions: installation.permissions,
    }),
  );
}

async function create(dir: string, repository: string): Promise<void> {
  const state = randomBytes(32).toString('hex');
  const server = Bun.serve({
    hostname: '127.0.0.1',
    port: 0,
    async fetch(request) {
      const url = new URL(request.url);
      if (request.method === 'GET' && url.pathname === '/') {
        const manifest = {
          name: APP_NAME,
          url: `https://github.com/${repository}`,
          redirect_url: `http://127.0.0.1:${server.port}/callback`,
          public: false,
          hook_attributes: {
            url: 'https://worker.patch.p0ntus.com/github/webhook',
            active: false,
          },
          default_permissions: {
            checks: 'write',
            contents: 'read',
            issues: 'write',
            metadata: 'read',
            pull_requests: 'write',
          },
          default_events: ['push', 'issue_comment', 'pull_request'],
        };
        const escaped = JSON.stringify(manifest)
          .replace(/&/g, '&amp;')
          .replace(/"/g, '&quot;')
          .replace(/</g, '&lt;')
          .replace(/>/g, '&gt;');
        return new Response(
          `<!doctype html><meta charset="utf-8"><title>Create ${APP_NAME}</title>
<body style="font-family:system-ui;max-width:42rem;margin:4rem auto;line-height:1.5">
<h1>Create ${APP_NAME}</h1>
<p>This submits a GitHub App manifest for <code>${repository}</code>. It requests checks/issues/PR write and contents/metadata read. The webhook uses an inactive placeholder URL and must be configured before use.</p>
<form method="post" action="https://github.com/settings/apps/new?state=${state}">
<input type="hidden" name="manifest" value="${escaped}">
<button type="submit" style="font-size:1rem;padding:.6rem 1rem">Create GitHub App</button>
</form>
</body>`,
          { headers: { 'content-type': 'text/html; charset=utf-8' } },
        );
      }
      if (request.method !== 'GET' || url.pathname !== '/callback') {
        return new Response('not found', { status: 404 });
      }
      if (url.searchParams.get('state') !== state) {
        return new Response('state mismatch', { status: 400 });
      }
      const code = url.searchParams.get('code');
      if (code === null) return new Response('missing code', { status: 400 });
      const conversion = await api<ManifestConversion>(
        `/app-manifests/${encodeURIComponent(code)}/conversions`,
        { method: 'POST' },
      );
      const privateKeyPath = join(dir, 'github-app-private-key.pem');
      const webhookSecretPath = join(dir, 'github-app-webhook-secret.txt');
      if (
        existsSync(privateKeyPath) ||
        existsSync(webhookSecretPath) ||
        existsSync(savePath(dir))
      ) {
        throw new Error(
          `refusing to overwrite existing App credentials under ${dir}`,
        );
      }
      writePrivate(privateKeyPath, conversion.pem);
      writePrivate(webhookSecretPath, conversion.webhook_secret);
      saveSaved(dir, {
        appId: conversion.id,
        slug: conversion.slug,
        clientId: conversion.client_id,
        repository,
        privateKeyPath,
        webhookSecretPath,
        createdAtIso: new Date().toISOString(),
      });
      const installUrl = `https://github.com/apps/${conversion.slug}/installations/new`;
      void server.stop(true);
      console.log(
        JSON.stringify({
          status: 'created',
          appId: conversion.id,
          slug: conversion.slug,
          metadataPath: savePath(dir),
          installUrl,
        }),
      );
      return new Response(
        `<!doctype html><meta charset="utf-8"><body style="font-family:system-ui;max-width:42rem;margin:4rem auto">
<h1>GitHub App created</h1><p>Credentials were saved under the private setup directory and were not printed.</p>
<p><a href="${installUrl}">Install the App for the single repository</a>, then run <code>discover</code>.</p>
</body>`,
        { headers: { 'content-type': 'text/html; charset=utf-8' } },
      );
    },
  });
  const url = `http://127.0.0.1:${server.port}/`;
  console.log(
    JSON.stringify({
      status: 'waiting',
      url,
      metadataPath: savePath(dir),
      note: 'Open the loopback URL, click Create GitHub App, then install it for the single repository.',
    }),
  );
  Bun.spawn(['open', url], { stdout: 'ignore', stderr: 'ignore' });
  const done = Promise.withResolvers<void>();
  const timer = setInterval(() => {
    if (!server.pending) {
      clearInterval(timer);
      done.resolve();
    }
  }, 250);
  await done.promise;
}

async function main(): Promise<void> {
  const command = process.argv[2];
  if (command !== 'create' && command !== 'discover' && command !== 'verify')
    usage();
  const dir = privateDir();
  if (command === 'create') {
    await create(dir, arg('--repo', DEFAULT_REPO));
  } else if (command === 'discover') {
    await discover(dir);
  } else {
    await verify(dir);
  }
}

if (import.meta.main) {
  try {
    await main();
  } catch (error) {
    console.error(
      `github app setup failed: ${error instanceof Error ? error.message : String(error)}`,
    );
    process.exitCode = 1;
  }
}

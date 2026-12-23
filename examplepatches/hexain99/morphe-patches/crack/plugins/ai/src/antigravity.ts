// Signing in to Google Antigravity with the antigravity-auth library
// (github.com/cortexkit/antigravity-auth), which copies Google's `agy` CLI. What the library decides
// comes from its package, so an update of the package updates it here: the OAuth client, the hosts,
// the CLI version the requests name, the model catalog, and which route a model and thinking level
// resolve to. antigravity-request.ts makes a model's request with it.
//
// The library's own sign-in, project lookup, and transport run on Node's sockets and files, which
// Crack's Hermes lacks, so those calls are made here on the plugin's HTTP, in the library's order
// (antigravity/oauth.ts and project.ts there). The library's entry point loads that file and socket
// code too, and its `exports` hide the modules that can run on Hermes, so they are imported one by
// one, by path.
//
// The sign-in's redirect goes to a localhost address that nothing on the phone serves, so the
// browser shows an error page there; the user copies that page's address into the app, as the
// library's paste sign-in does.
//
// Google's Antigravity terms forbid using its sign-in in other software, and Google may suspend the
// account's Antigravity access for it. The settings screen says so before signing in.
import { calculateTokenExpiry } from '../../node_modules/@cortexkit/antigravity-auth-core/dist/auth.js';
import {
  ANTIGRAVITY_CLIENT_ID as CLIENT_ID,
  ANTIGRAVITY_CLIENT_SECRET as CLIENT_SECRET,
  ANTIGRAVITY_DEFAULT_PROJECT_ID as DEFAULT_PROJECT,
  ANTIGRAVITY_ENDPOINT_FALLBACKS,
  ANTIGRAVITY_ENDPOINT_PROD as PROD,
  ANTIGRAVITY_REDIRECT_URI as REDIRECT_URI,
  ANTIGRAVITY_SCOPES as SCOPES,
} from '../../node_modules/@cortexkit/antigravity-auth-core/dist/constants.js';
import {
  buildAntigravityHarnessUserAgent,
  buildAntigravityLoadCodeAssistMetadata,
} from '../../node_modules/@cortexkit/antigravity-auth-core/dist/fingerprint.js';
import {
  getAgyNativeModel,
  getPublicModelDefinitions,
} from '../../node_modules/@cortexkit/antigravity-auth-core/dist/model-registry.js';
import { aggregateQuotaSummary } from '../../node_modules/@cortexkit/antigravity-auth-core/dist/quota-manager.js';
import { resolveModelWithVariant } from '../../node_modules/@cortexkit/antigravity-auth-core/dist/transform/model-resolver.js';
import { encode } from 'qss';
import { AbortError } from '@azure/abort-controller';
import type { AbortSignalLike } from '@azure/abort-controller';
import { timeoutSignal } from '../../lib/timeout.ts';
import type { CredentialOf } from './credentials.ts';
import { isRecord } from '../../lib/util.ts';

const TOKEN_URL = 'https://oauth2.googleapis.com/token';
/** Content goes to the daily host first, then production, as the CLI's do. */
export const ANTIGRAVITY_ENDPOINTS = ANTIGRAVITY_ENDPOINT_FALLBACKS;
/** The agy CLI the requests present themselves as: the library's version of it, on the Mac the library's captures are from. */
export const AGY_USER_AGENT = buildAntigravityHarnessUserAgent(undefined, 'darwin', 'arm64');

/**
 * The models, as [label, model]: the library's catalog. A model's thinking level is part of its
 * name on the wire, and a call picks it from its reasoning option (wireModel).
 */
export const ANTIGRAVITY_MODELS: Array<[label: string, model: string]> = Object.values(
  getPublicModelDefinitions(),
).map((model) => [model.name.replace(/ \(Antigravity\)$/, ''), model.id]);
export const ANTIGRAVITY_DEFAULT_MODEL = 'antigravity-gemini-4-neon';

const LEVELS: Partial<Record<string, 'low' | 'medium' | 'high' | 'xhigh'>> = {
  minimal: 'low',
  low: 'low',
  medium: 'medium',
  high: 'high',
  xhigh: 'xhigh',
  max: 'xhigh',
};

/**
 * The library's thinking level that a reasoning option names, or undefined for one that names none,
 * such as "off" or "default". Settings screens show this, so they show what a call does.
 */
export function thinkingLevel(
  reasoning: string | undefined,
): 'low' | 'medium' | 'high' | 'xhigh' | undefined {
  return LEVELS[(reasoning || '').trim().toLowerCase()];
}

/**
 * The route a model is called at, as the library resolves it: at the thinking level the reasoning
 * option names, or at the model's own default when it names none. XHigh is High for a model
 * without it.
 */
export function wireModel(model: string, reasoning: string | undefined): string {
  const level = thinkingLevel(reasoning);
  for (const thinkingLevel of level === 'xhigh'
    ? (['xhigh', 'high'] as const)
    : level
      ? [level]
      : []) {
    const route = resolveModelWithVariant(model, { thinkingLevel }).actualModel;
    if (getAgyNativeModel(route)) {
      return route;
    }
  }
  return resolveModelWithVariant(model).actualModel;
}

/** Every route a catalog model can be called at: its default, and each thinking level the library routes. */
function routesOf(model: string): Array<string> {
  const routes = [resolveModelWithVariant(model).actualModel];
  for (const thinkingLevel of ['low', 'medium', 'high', 'xhigh'] as const) {
    const route = resolveModelWithVariant(model, { thinkingLevel }).actualModel;
    if (getAgyNativeModel(route)) {
      routes.push(route);
    }
  }
  return routes;
}

/**
 * The catalog models a fetchAvailableModels answer offers, as their IDs. The answer maps routes,
 * such as "gemini-4-carbon-high", to their details, and lists only those the account can call.
 */
function offeredModels(answer: unknown): Array<string> {
  const routes = isRecord(answer) && isRecord(answer.models) ? answer.models : {};
  return ANTIGRAVITY_MODELS.map(([, id]) => id).filter((id) =>
    routesOf(id).some((route) => Object.prototype.hasOwnProperty.call(routes, route)),
  );
}

/** The catalog as [label, model], without the models a sign-in's account cannot call when it knows which. */
export function antigravityModels(
  credential?: Pick<CredentialOf<'antigravity'>, 'models'> | null,
): Array<[label: string, model: string]> {
  const offered = credential?.models.length ? credential.models : null;
  return offered ? ANTIGRAVITY_MODELS.filter(([, id]) => offered.includes(id)) : ANTIGRAVITY_MODELS;
}

/** Whether an Antigravity error says the account cannot call the model: a 404 of status NOT_FOUND (request-services.ts there). */
export function modelUnavailable(status: number, body: string | undefined): boolean {
  if (status !== 404 || !body) {
    return false;
  }
  let answer: unknown;
  try {
    answer = JSON.parse(body);
  } catch {
    return false;
  }
  // Some Google hosts wrap the error in a one-element array.
  const envelope: unknown = Array.isArray(answer) ? answer[0] : answer;
  return isRecord(envelope) && isRecord(envelope.error) && envelope.error.status === 'NOT_FOUND';
}

/** What a sign-in stores in its credential. */
export type AntigravityTokens = Pick<
  CredentialOf<'antigravity'>,
  'accessToken' | 'refreshToken' | 'expiresAt' | 'email' | 'projectId' | 'models'
>;

/** The sign-in page to open, and what finishing the sign-in checks the redirect against. */
export interface Authorization {
  url: string;
  state: string;
  verifier: string;
}

/** Bytes as base64, from the device. */
export interface Crypto {
  randomBytes(count: number): Promise<string>;
  /** The SHA-256 of a text's UTF-8 bytes. */
  sha256(text: string): Promise<string>;
}

const text = (value: unknown): string => (typeof value === 'string' ? value : '');
export const base64Url = (base64: string): string =>
  base64.replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');

type QuotaSummaryAnswer = Parameters<typeof aggregateQuotaSummary>[0];

/** Whether every group of an answer lists its buckets, which is all the library expects of it. */
const isQuotaSummary = (value: unknown): value is QuotaSummaryAnswer =>
  isRecord(value) &&
  Array.isArray(value.groups) &&
  value.groups.every((group: unknown) => isRecord(group) && Array.isArray(group.buckets));

function parse(body: string): Record<string, unknown> {
  try {
    const parsed: unknown = JSON.parse(body);
    return isRecord(parsed) ? parsed : {};
  } catch {
    return {};
  }
}

/** The Google sign-in page, with a PKCE challenge and a state that only this sign-in knows. */
export async function authorize(crypto: Crypto): Promise<Authorization> {
  const verifier = base64Url(await crypto.randomBytes(32));
  const state = base64Url(await crypto.randomBytes(16));
  const challenge = base64Url(await crypto.sha256(verifier));
  const query = encode({
    client_id: CLIENT_ID,
    response_type: 'code',
    redirect_uri: REDIRECT_URI,
    scope: SCOPES.join(' '),
    code_challenge: challenge,
    code_challenge_method: 'S256',
    state,
    access_type: 'offline',
    prompt: 'consent',
  });
  return { url: `https://accounts.google.com/o/oauth2/v2/auth?${query}`, state, verifier };
}

/** A query parameter's value, decoded. Hermes need not have URL. */
function param(query: string, name: string): string | null {
  for (const pair of query.split('&')) {
    const [key, value = ''] = pair.split('=');
    if (key === name) {
      return decodeURIComponent(value.replace(/\+/g, ' '));
    }
  }
  return null;
}

/**
 * The authorization code in what the user pasted: the address the browser was sent to, or the code
 * alone. Throws a message for the user when it is neither, or belongs to another sign-in.
 */
function codeFrom(pasted: string, authorization: Authorization): string {
  const input = pasted.trim();
  if (!input) {
    throw new Error('주소를 붙여넣을 것');
  }
  if (!/^https?:\/\//i.test(input)) {
    // Google's codes look like "4/0Ab...": a slash is fine, a broken address is not.
    if (input.startsWith('//') || /[\s:?#&\\]/.test(input)) {
      throw new Error('로그인 후 이동한 주소가 아님');
    }
    return input;
  }
  const query = input.replace(/#.*$/, '').split('?')[1] || '';
  const error = param(query, 'error');
  if (error) {
    throw new Error(`Google이 로그인을 거부함: ${error}`);
  }
  if (param(query, 'state') !== authorization.state) {
    throw new Error('다른 로그인의 주소임. 로그인을 다시 시작할 것');
  }
  const code = param(query, 'code');
  if (!code) {
    throw new Error('주소에 인증 코드가 없음');
  }
  return code;
}

/** What loadCodeAssist and onboardUser are sent with (fingerprint.ts). */
const bootstrapHeaders = (accessToken: string): Record<string, string> => ({
  'User-Agent': AGY_USER_AGENT,
  Authorization: `Bearer ${accessToken}`,
  'Content-Type': 'application/json',
});

function projectOf(value: unknown): string {
  return typeof value === 'string' ? value : isRecord(value) ? text(value.id) : '';
}

/**
 * The account's Cloud project: the one Antigravity has for it, or one it sets up for the account's
 * default tier (project.ts), or else the project Antigravity serves accounts without one.
 */
async function findProject(
  fetch: typeof globalThis.fetch,
  accessToken: string,
  wait: (ms: number) => Promise<void>,
  signal?: AbortSignalLike | null,
): Promise<string> {
  const headers = bootstrapHeaders(accessToken);
  let tier = 'free-tier';
  for (const base of ANTIGRAVITY_ENDPOINTS) {
    if (signal?.aborted) {
      throw new AbortError('aborted');
    }
    const r = await fetch(`${base}/v1internal:loadCodeAssist`, {
      method: 'POST',
      headers,
      body: JSON.stringify({ metadata: buildAntigravityLoadCodeAssistMetadata() }),
      signal: timeoutSignal(10_000, signal),
    }).catch(() => null);
    if (!r?.ok) {
      continue;
    }
    const answer = parse(await r.text());
    const project = projectOf(answer.cloudaicompanionProject);
    if (project) {
      return project;
    }
    const tiers = Array.isArray(answer.allowedTiers) ? answer.allowedTiers.filter(isRecord) : [];
    tier = text((tiers.find((t) => t.isDefault === true) || tiers[0] || {}).id) || tier;
    break;
  }
  // Setting up a project takes a few seconds, which onboardUser reports by answering not done.
  for (let attempt = 0; attempt < 5; attempt++) {
    if (signal?.aborted) {
      throw new AbortError('aborted');
    }
    const r = await fetch(`${PROD}/v1internal:onboardUser`, {
      method: 'POST',
      headers,
      body: JSON.stringify({ tierId: tier }),
      signal: timeoutSignal(10_000, signal),
    }).catch(() => null);
    if (!r?.ok) {
      break;
    }
    const answer = parse(await r.text());
    const project = isRecord(answer.response)
      ? projectOf(answer.response.cloudaicompanionProject)
      : '';
    if (answer.done === true && project) {
      return project;
    }
    await wait(3000);
  }
  return DEFAULT_PROJECT;
}

/**
 * Exchanges what the user pasted for tokens, and finds the account's email and project. Rejects with
 * a message for the user, or "aborted".
 */
export async function completeLogin(
  fetch: typeof globalThis.fetch,
  authorization: Authorization,
  pasted: string,
  options: {
    signal?: AbortSignalLike | null;
    wait: (ms: number) => Promise<void>;
    now?: () => number;
  },
): Promise<AntigravityTokens> {
  const { signal, wait } = options;
  const now = options.now || Date.now;
  const code = codeFrom(pasted, authorization);
  const started = now();
  const r = await fetch(TOKEN_URL, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8',
      'User-Agent': AGY_USER_AGENT,
    },
    body: encode({
      client_id: CLIENT_ID,
      client_secret: CLIENT_SECRET,
      code,
      grant_type: 'authorization_code',
      redirect_uri: REDIRECT_URI,
      code_verifier: authorization.verifier,
    }),
    signal: timeoutSignal(30_000, signal),
  });
  const body = await r.text();
  if (!r.ok) {
    throw new Error(`토큰 교환 실패 (HTTP ${r.status}) ${body.slice(0, 200).replace(/\n/g, ' ')}`);
  }
  const answer = parse(body);
  const accessToken = text(answer.access_token);
  const refreshToken = text(answer.refresh_token);
  if (!accessToken || !refreshToken) {
    throw new Error('토큰 교환의 응답에 토큰이 없음');
  }
  const user = await fetch('https://www.googleapis.com/oauth2/v1/userinfo?alt=json', {
    headers: { Authorization: `Bearer ${accessToken}`, 'User-Agent': AGY_USER_AGENT },
    signal: timeoutSignal(30_000, signal),
  }).catch(() => null);
  if (signal?.aborted) {
    throw new AbortError('aborted');
  }
  const projectId = await findProject(fetch, accessToken, wait, signal);
  const models = (await fetchAntigravityModels(fetch, accessToken, projectId, signal)) ?? [];
  return {
    accessToken,
    refreshToken,
    expiresAt: calculateTokenExpiry(started, answer.expires_in),
    email: user?.ok ? text(parse(await user.text()).email) : '',
    projectId,
    models,
  };
}

/**
 * The catalog models the account can call, as Antigravity lists them (fetchAvailableModels in the
 * library's quota-manager.ts), or null when no host answered.
 */
export async function fetchAntigravityModels(
  fetch: typeof globalThis.fetch,
  accessToken: string,
  projectId: string,
  signal?: AbortSignalLike | null,
): Promise<Array<string> | null> {
  const headers = bootstrapHeaders(accessToken);
  for (const base of ANTIGRAVITY_ENDPOINTS) {
    // A project that is not the account's is refused, and the account is then asked about without one.
    for (const body of projectId ? [{ project: projectId }, {}] : [{}]) {
      if (signal?.aborted) {
        return null;
      }
      const r = await fetch(`${base}/v1internal:fetchAvailableModels`, {
        method: 'POST',
        headers,
        body: JSON.stringify(body),
        signal: timeoutSignal(10_000, signal),
      }).catch(() => null);
      if (r?.ok) {
        return offeredModels(parse(await r.text()));
      }
      if (r?.status !== 403) {
        break;
      }
    }
  }
  return null;
}

/** What renewing a sign-in changes. */
export type RenewedTokens = Pick<
  CredentialOf<'antigravity'>,
  'accessToken' | 'refreshToken' | 'expiresAt'
>;

/** A new access token for a sign-in. Google keeps the refresh token unless it sends another. */
export async function refreshAntigravityTokens(
  fetch: typeof globalThis.fetch,
  credential: Pick<CredentialOf<'antigravity'>, 'refreshToken'>,
  now = Date.now(),
): Promise<RenewedTokens> {
  const r = await fetch(TOKEN_URL, {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: encode({
      grant_type: 'refresh_token',
      refresh_token: credential.refreshToken,
      client_id: CLIENT_ID,
      client_secret: CLIENT_SECRET,
    }),
    signal: timeoutSignal(45_000),
  });
  const body = await r.text();
  if (!r.ok) {
    throw new Error(`HTTP ${r.status} ${body.slice(0, 300).replace(/\n/g, ' ')}`);
  }
  const answer = parse(body);
  return {
    accessToken: text(answer.access_token),
    refreshToken: text(answer.refresh_token) || credential.refreshToken,
    expiresAt: calculateTokenExpiry(now, answer.expires_in),
  };
}

/**
 * What remains of one of the account's quota pools in one window. Antigravity reports a share of
 * the quota, not a count of tokens.
 */
export interface QuotaReading {
  /** The library's pool: "gemini", "non-gemini" (Claude and GPT-OSS), or "gemini-argon". */
  pool: string;
  window: '5h' | 'weekly';
  /** From 0 to 1. */
  remaining: number;
  /** ISO time the window starts over, when Antigravity says. */
  resetTime?: string;
}

/**
 * The account's quota, as the agy CLI reads it from retrieveUserQuotaSummary, by pool and window
 * with the shorter window first. Which buckets count toward which pool is the library's
 * (aggregateQuotaSummary). Resolves to null when Antigravity turns the access token away; rejects
 * with a message for the user, or "aborted".
 */
export async function fetchAntigravityQuota(
  fetch: typeof globalThis.fetch,
  credential: Pick<CredentialOf<'antigravity'>, 'accessToken' | 'projectId'>,
  signal?: AbortSignalLike | null,
): Promise<Array<QuotaReading> | null> {
  const body = JSON.stringify({ project: credential.projectId || DEFAULT_PROJECT });
  let failure = '';
  for (const base of ANTIGRAVITY_ENDPOINTS) {
    if (signal?.aborted) {
      throw new AbortError('aborted');
    }
    const r = await fetch(`${base}/v1internal:retrieveUserQuotaSummary`, {
      method: 'POST',
      headers: bootstrapHeaders(credential.accessToken),
      body,
      signal: timeoutSignal(10_000, signal),
    }).catch((error: unknown) => {
      failure = error instanceof Error ? error.message : String(error);
      return null;
    });
    if (signal?.aborted) {
      throw new AbortError('aborted');
    }
    if (r?.status === 401) {
      return null;
    }
    if (!r?.ok) {
      if (r) {
        failure = `HTTP ${r.status} ${(await r.text()).slice(0, 200).replace(/\n/g, ' ')}`;
      }
      continue;
    }
    // The library reads each bucket's fields with care, but expects every group to list its buckets.
    const list = (value: unknown): Array<Record<string, unknown>> =>
      Array.isArray(value) ? (value as Array<unknown>).filter(isRecord) : [];
    const summary: unknown = {
      groups: list(parse(await r.text()).groups).map((group) => ({
        ...group,
        buckets: list(group.buckets),
      })),
    };
    if (!isQuotaSummary(summary)) {
      continue;
    }
    const { groups } = aggregateQuotaSummary(summary);
    const readings: Array<QuotaReading> = [];
    for (const pool of Object.keys(groups).filter(
      (key): key is keyof typeof groups => key in groups,
    )) {
      for (const window of groups[pool]?.windows || []) {
        readings.push({
          pool,
          window: window.window,
          remaining: window.remainingFraction,
          ...(window.resetTime ? { resetTime: window.resetTime } : null),
        });
      }
    }
    return readings;
  }
  throw new Error(`사용량 조회 실패: ${failure.trim()}`);
}

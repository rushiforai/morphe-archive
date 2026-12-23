// Signing in to ChatGPT the way the Codex CLI's `codex login --device-auth` does
// (codex-rs/login/src/device_code_auth.rs): the app asks OpenAI for a one-time code, the user opens
// a page on any device, signs in and enters the code, and the app, polling meanwhile, gets an
// authorization code that it exchanges for tokens. Calls then go to ChatGPT's Codex backend with
// the access token, which the refresh token renews (codex-rs/login/src/auth/manager.rs).
import { encode } from 'qss';
import { AbortError } from '@azure/abort-controller';
import type { AbortSignalLike } from '@azure/abort-controller';
import { fromBase64Url, toBytes } from '../../lib/binary.ts';
import { timeoutSignal } from '../../lib/timeout.ts';
import type { CredentialOf } from './credentials.ts';
import { isRecord } from '../../lib/util.ts';

const ISSUER = 'https://auth.openai.com';
/** The Codex CLI's OAuth client. */
const CLIENT_ID = 'app_EMoamEEZ73f0CkXaXp7hrann';
/** How long a one-time code stays valid, as the Codex CLI waits for it. */
const CODE_LIFETIME_MS = 15 * 60 * 1000;

/** The models a ChatGPT sign-in offers through Codex, as [label, model]: the Codex CLI's list, newest first. */
export const CODEX_MODELS: Array<[label: string, model: string]> = [
  ['GPT-6.3 Astra', 'gpt-6.3-astra'],
  ['GPT-6.2 Sol', 'gpt-6.2-sol'],
  ['GPT-6.2 Astra', 'gpt-6.2-astra'],
  ['GPT-6.1 Sol', 'gpt-6.1-sol'],
  ['GPT-6.1 Terra', 'gpt-6.1-terra'],
  ['GPT-6 Astra', 'gpt-6-astra'],
  ['GPT-6 Sol', 'gpt-6-sol'],
  ['GPT-6 Luna', 'gpt-6-luna'],
  ['GPT-5.6 Sol', 'gpt-5.6-sol'],
  ['GPT-5.6 Terra', 'gpt-5.6-terra'],
  ['GPT-5.6 Luna', 'gpt-5.6-luna'],
  ['GPT-5.5', 'gpt-5.5'],
];
export const CODEX_DEFAULT_MODEL = 'gpt-6.2-sol';
/** Codex's backend requires instructions. */
export const CODEX_INSTRUCTIONS =
  "Follow the user's instructions exactly and answer with only what they ask for.";

/** What a sign-in stores in its credential. */
export type CodexTokens = Pick<
  CredentialOf<'codex'>,
  'accessToken' | 'refreshToken' | 'expiresAt' | 'accountId' | 'email'
>;

/** A one-time code for the user to enter at `verificationUrl`. */
export interface DeviceCode {
  verificationUrl: string;
  userCode: string;
  deviceAuthId: string;
  intervalMs: number;
}

const text = (value: unknown): string => (typeof value === 'string' ? value : '');

function parse(body: string): Record<string, unknown> {
  try {
    const parsed: unknown = JSON.parse(body);
    return isRecord(parsed) ? parsed : {};
  } catch {
    return {};
  }
}

/** A JWT's claims, unverified: the app only reads what its own sign-in was given. */
function claimsOf(token: string): Record<string, unknown> {
  try {
    const bytes = toBytes(fromBase64Url(token.split('.')[1] || ''));
    return parse(
      decodeURIComponent(
        Array.from(bytes, (byte) => `%${byte.toString(16).padStart(2, '0')}`).join(''),
      ),
    );
  } catch {
    return {};
  }
}

const authClaims = (claims: Record<string, unknown>): Record<string, unknown> => {
  const auth = claims['https://api.openai.com/auth'];
  return isRecord(auth) ? auth : {};
};

/**
 * The tokens an answer of the token endpoint holds, with the account and email its ID token names.
 * A refresh may leave any of them out, so each falls back to what the sign-in had before.
 */
function tokensFrom(
  answer: Record<string, unknown>,
  previous?: CodexTokens,
  now = Date.now(),
): CodexTokens {
  const accessToken = text(answer.access_token) || previous?.accessToken || '';
  const idClaims = claimsOf(text(answer.id_token));
  const accessClaims = claimsOf(accessToken);
  const profile = isRecord(idClaims['https://api.openai.com/profile'])
    ? idClaims['https://api.openai.com/profile']
    : {};
  const exp = typeof accessClaims.exp === 'number' ? accessClaims.exp * 1000 : 0;
  const expiresIn = typeof answer.expires_in === 'number' ? now + answer.expires_in * 1000 : 0;
  return {
    accessToken,
    refreshToken: text(answer.refresh_token) || previous?.refreshToken || '',
    expiresAt: exp || expiresIn || (text(answer.access_token) ? 0 : previous?.expiresAt || 0),
    accountId:
      text(authClaims(idClaims).chatgpt_account_id) ||
      text(authClaims(accessClaims).chatgpt_account_id) ||
      previous?.accountId ||
      '',
    email: text(idClaims.email) || text(profile.email) || previous?.email || '',
  };
}

const JSON_HEADERS = { 'Content-Type': 'application/json' };

/** Asks for a one-time code. Rejects with a message for the user. */
export async function requestDeviceCode(
  fetch: typeof globalThis.fetch,
  signal?: AbortSignalLike | null,
): Promise<DeviceCode> {
  const r = await fetch(`${ISSUER}/api/accounts/deviceauth/usercode`, {
    method: 'POST',
    headers: JSON_HEADERS,
    body: JSON.stringify({ client_id: CLIENT_ID }),
    signal: timeoutSignal(30_000, signal),
  });
  if (r.status === 404) {
    throw new Error('ChatGPT가 기기 코드 로그인을 받지 않음 (HTTP 404)');
  }
  if (!r.ok) {
    throw new Error(`코드 요청 실패 (HTTP ${r.status})`);
  }
  const answer = parse(await r.text());
  const userCode = text(answer.user_code) || text(answer.usercode);
  const deviceAuthId = text(answer.device_auth_id);
  if (!userCode || !deviceAuthId) {
    throw new Error('코드 요청의 응답을 읽지 못함');
  }
  // A number sent as text, which the Codex CLI reads as such.
  const interval =
    typeof answer.interval === 'number'
      ? answer.interval
      : Number.parseInt(text(answer.interval), 10);
  return {
    verificationUrl: `${ISSUER}/codex/device`,
    userCode,
    deviceAuthId,
    intervalMs: (interval > 0 ? interval : 5) * 1000,
  };
}

/**
 * Waits for the user to enter the code, then exchanges what that gives for tokens. Rejects with
 * "aborted" when `signal` aborts, and otherwise with a message for the user.
 */
export async function completeDeviceLogin(
  fetch: typeof globalThis.fetch,
  code: DeviceCode,
  options: {
    signal?: AbortSignalLike | null;
    wait: (ms: number) => Promise<void>;
    now?: () => number;
  },
): Promise<CodexTokens> {
  const { signal, wait } = options;
  const now = options.now || Date.now;
  const started = now();
  let grant: Record<string, unknown>;
  for (;;) {
    if (signal?.aborted) {
      throw new AbortError('aborted');
    }
    const r = await fetch(`${ISSUER}/api/accounts/deviceauth/token`, {
      method: 'POST',
      headers: JSON_HEADERS,
      body: JSON.stringify({ device_auth_id: code.deviceAuthId, user_code: code.userCode }),
      signal: timeoutSignal(30_000, signal),
    });
    if (r.ok) {
      grant = parse(await r.text());
      break;
    }
    // Not entered yet.
    if (r.status !== 403 && r.status !== 404) {
      throw new Error(`로그인 실패 (HTTP ${r.status})`);
    }
    if (now() - started >= CODE_LIFETIME_MS) {
      throw new Error('15분 안에 코드를 입력하지 않음');
    }
    await wait(code.intervalMs);
  }
  if (signal?.aborted) {
    throw new AbortError('aborted');
  }
  const form = encode({
    grant_type: 'authorization_code',
    client_id: CLIENT_ID,
    code: text(grant.authorization_code),
    redirect_uri: `${ISSUER}/deviceauth/callback`,
    code_verifier: text(grant.code_verifier),
  });
  const r = await fetch(`${ISSUER}/oauth/token`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
    body: form,
    signal: timeoutSignal(30_000, signal),
  });
  if (!r.ok) {
    throw new Error(`토큰 교환 실패 (HTTP ${r.status})`);
  }
  const tokens = tokensFrom(parse(await r.text()), undefined, now());
  if (!tokens.accessToken || !tokens.refreshToken) {
    throw new Error('토큰 교환의 응답에 토큰이 없음');
  }
  return tokens;
}

/** New tokens for a sign-in. A refresh token is good for one refresh, so the result must be stored. */
export async function refreshCodexTokens(
  fetch: typeof globalThis.fetch,
  credential: CodexTokens,
): Promise<CodexTokens> {
  const r = await fetch(`${ISSUER}/oauth/token`, {
    method: 'POST',
    headers: JSON_HEADERS,
    body: JSON.stringify({
      client_id: CLIENT_ID,
      grant_type: 'refresh_token',
      refresh_token: credential.refreshToken,
    }),
    signal: timeoutSignal(45_000),
  });
  const body = await r.text();
  if (!r.ok) {
    throw new Error(`HTTP ${r.status} ${body.slice(0, 300).replace(/\n/g, ' ')}`);
  }
  return tokensFrom(parse(body), credential);
}

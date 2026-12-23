// Signing in to OpenRouter with its OAuth PKCE (openrouter.ai/docs/guides/overview/auth/oauth), which
// gives an API key on the user's own account. Nothing on the phone can take a redirect, so the page
// opens without a callback_url, as OpenRouter's headless sign-in does: OpenRouter then shows the
// authorization code, and the user pastes it into the app.
import { encode } from 'qss';
import type { AbortSignalLike } from '@azure/abort-controller';
import { timeoutSignal } from '../../lib/timeout.ts';
import { base64Url } from './antigravity.ts';
import type { Crypto } from './antigravity.ts';
import { isRecord } from '../../lib/util.ts';

/** The OpenRouter page to open, and the verifier that exchanging its code proves the sign-in with. */
export interface OpenRouterAuthorization {
  url: string;
  verifier: string;
}

/** The OpenRouter page that creates a key for this app, with a PKCE challenge only this sign-in knows. */
export async function openRouterAuthorize(crypto: Crypto): Promise<OpenRouterAuthorization> {
  const verifier = base64Url(await crypto.randomBytes(32));
  const challenge = base64Url(await crypto.sha256(verifier));
  const query = encode({
    code_challenge: challenge,
    code_challenge_method: 'S256',
    key_label: 'Crack',
  });
  return { url: `https://openrouter.ai/auth?${query}`, verifier };
}

/** Exchanges the code the user pasted for an API key. Rejects with a message for the user. */
export async function exchangeOpenRouterCode(
  fetch: typeof globalThis.fetch,
  authorization: OpenRouterAuthorization,
  pasted: string,
  signal?: AbortSignalLike | null,
): Promise<string> {
  const code = pasted.trim();
  if (!code) {
    throw new Error('인증 코드를 붙여넣을 것');
  }
  if (/\s/.test(code)) {
    throw new Error('인증 코드가 아님');
  }
  const r = await fetch('https://openrouter.ai/api/v1/auth/keys', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      code,
      code_verifier: authorization.verifier,
      code_challenge_method: 'S256',
    }),
    signal: timeoutSignal(30_000, signal),
  });
  const body = await r.text();
  let answer: unknown;
  try {
    answer = JSON.parse(body);
  } catch {}
  if (!r.ok) {
    const said =
      isRecord(answer) && isRecord(answer.error) && typeof answer.error.message === 'string'
        ? answer.error.message
        : body.slice(0, 200).replace(/\n/g, ' ');
    // OpenRouter answers a wrong or expired code with 400 or 403; the challenge method is always right.
    if (r.status === 400 || r.status === 403) {
      throw new Error(`코드가 틀렸거나 만료됨 (10분). 로그인을 다시 시작할 것 (${said})`);
    }
    throw new Error(`키 발급 실패 (HTTP ${r.status}) ${said}`);
  }
  const key = isRecord(answer) && typeof answer.key === 'string' ? answer.key.trim() : '';
  if (!key) {
    throw new Error('키 발급의 응답에 키가 없음');
  }
  return key;
}

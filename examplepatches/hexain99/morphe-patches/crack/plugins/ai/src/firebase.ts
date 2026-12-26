// How requests go out for a Firebase AI Logic credential. provider.ts writes a request of the Gemini
// format; here it is sent as Firebase takes it, with the App Check token that Firebase gives in
// exchange for a debug token. The plugin issues the debug token, as Firebase's own debug provider
// does, and the user registers it for the app in the Firebase console.
import { isRecord } from '../../lib/util.ts';
import { isError, logged, post, refused } from './call.ts';
import type { Answered } from './call.ts';
import { SETTINGS_PLACE } from './place.ts';
import type { AiError } from './result.ts';
import type { Outgoing, Send } from './signin.ts';

const APP_CHECK_BASE = 'https://firebaseappcheck.googleapis.com/v1';
const EXCHANGE_TIMEOUT_MS = 30_000;
/** How long before its expiry an App Check token is exchanged for again. */
const RENEW_MARGIN_MS = 60 * 1000;

/** A new debug token: a version 4 UUID, which Firebase requires, of 16 random bytes given as base64. */
export function debugTokenOf(randomBase64: string): string {
  const bytes = Array.from(atob(randomBase64), (char) => char.charCodeAt(0));
  if (bytes.length !== 16) {
    throw new Error('A debug token takes 16 random bytes');
  }
  bytes[6] = (bytes[6] & 0x0f) | 0x40;
  bytes[8] = (bytes[8] & 0x3f) | 0x80;
  const hex = bytes.map((byte) => byte.toString(16).padStart(2, '0')).join('');
  return [
    hex.slice(0, 8),
    hex.slice(8, 12),
    hex.slice(12, 16),
    hex.slice(16, 20),
    hex.slice(20),
  ].join('-');
}

/**
 * Whether Firebase AI Logic turned a request away for its App Check token, missing or not taken. It
 * says "Firebase App Check token is invalid." either way, and a 401 for another reason says otherwise.
 */
const refusedByAppCheck = ({ status, text }: Answered): boolean =>
  status === 401 && /app check/i.test(text);

/** The app a debug token is registered for, from the credential's firebaseConfig. */
interface AppCheckApp {
  apiKey: string;
  projectId: string;
  appId: string;
}

/**
 * The App Check token of an app's debug token, or why there is none. Never rejects. `warn` is told
 * what Firebase wrote when it refused the debug token.
 */
type AppCheck = (
  app: AppCheckApp,
  debugToken: string,
  warn: (message: string) => void,
) => Promise<string | AiError>;

/**
 * Firebase limits how often a debug token is exchanged, so a token is kept until it is about to
 * expire, and the calls that need one while an exchange is under way share it. A caller's abort
 * does not end an exchange, which others may wait for.
 */
function createAppCheck(fetch: typeof globalThis.fetch): AppCheck {
  const tokens = new Map<string, { token: string; expiresAt: number }>();
  const exchanging = new Map<string, Promise<string | AiError>>();

  async function exchange(
    key: string,
    app: AppCheckApp,
    debugToken: string,
    warn: (message: string) => void,
  ): Promise<string | AiError> {
    const response = await post(
      fetch,
      {
        url: `${APP_CHECK_BASE}/projects/${encodeURIComponent(app.projectId)}/apps/${encodeURIComponent(app.appId)}:exchangeDebugToken`,
        headers: { 'content-type': 'application/json', 'x-goog-api-key': app.apiKey },
        body: JSON.stringify({ debugToken }),
      },
      EXCHANGE_TIMEOUT_MS,
    );
    if (isError(response)) {
      return response;
    }
    const { status } = response;
    if (!response.ok) {
      warn(`The App Check exchange was refused: HTTP ${status} ${logged(response.text)}`);
      return status === 400 || status === 401 || status === 403 || status === 404
        ? {
            code: 'authentication',
            message: `App Check 토큰 교환이 거부됨 (HTTP ${status}). Firebase 설정의 apiKey와 appId, 콘솔에 등록한 디버그 토큰을 확인할 것`,
            status,
            retryable: false,
          }
        : refused(status);
    }
    let body: unknown;
    try {
      body = JSON.parse(response.text);
    } catch {
      body = null;
    }
    if (!isRecord(body) || typeof body.token !== 'string' || !body.token) {
      warn(`The App Check answer cannot be read: ${logged(response.text)}`);
      return {
        code: 'invalid-response',
        message: 'App Check 응답 해석 실패',
        status,
        retryable: false,
      };
    }
    // A duration in seconds, such as "3600s". One that cannot be read keeps the token for this call only.
    const seconds = typeof body.ttl === 'string' ? Number.parseFloat(body.ttl) : Number.NaN;
    if (seconds > 0) {
      tokens.set(key, { token: body.token, expiresAt: Date.now() + seconds * 1000 });
    }
    return body.token;
  }

  return (app, debugToken, warn) => {
    const key = [app.projectId, app.appId, app.apiKey, debugToken].join('\n');
    const kept = tokens.get(key);
    if (kept && kept.expiresAt - Date.now() > RENEW_MARGIN_MS) {
      return Promise.resolve(kept.token);
    }
    let pending = exchanging.get(key);
    if (!pending) {
      pending = exchange(key, app, debugToken, warn);
      exchanging.set(key, pending);
      const forget = () => exchanging.delete(key);
      pending.then(forget, forget);
    }
    return pending;
  };
}

/** One store of App Check tokens for every call made through the same fetch, whichever kind of call it is. */
const appChecks = new WeakMap<typeof globalThis.fetch, AppCheck>();

function appCheckOf(fetch: typeof globalThis.fetch): AppCheck {
  let appCheck = appChecks.get(fetch);
  if (!appCheck) {
    appCheck = createAppCheck(fetch);
    appChecks.set(fetch, appCheck);
  }
  return appCheck;
}

/** Firebase AI Logic takes the thinking level in upper case. */
function firebaseRequest(request: Outgoing): Outgoing {
  const body: unknown = JSON.parse(request.body);
  const config = isRecord(body) && isRecord(body.generationConfig) ? body.generationConfig : {};
  const thinking = config.thinkingConfig;
  if (!isRecord(thinking) || typeof thinking.thinkingLevel !== 'string') {
    return request;
  }
  thinking.thinkingLevel = thinking.thinkingLevel.toUpperCase();
  return { ...request, body: JSON.stringify(body) };
}

/**
 * Sends through `send` with the App Check token of the credential's debug token. Without a debug
 * token the request carries none, which Firebase may turn away.
 */
export function firebaseSend(
  {
    fetch,
    warn,
    send,
  }: { fetch: typeof globalThis.fetch; warn: (message: string) => void; send: Send },
  app: AppCheckApp,
  debugToken: string,
): Send {
  return async (request) => {
    const outgoing = firebaseRequest(request);
    if (debugToken) {
      const token = await appCheckOf(fetch)(app, debugToken, warn);
      if (typeof token !== 'string') {
        return token;
      }
      outgoing.headers = { ...outgoing.headers, 'x-firebase-appcheck': token };
    }
    const response = await send(outgoing);
    if (isError(response) || !refusedByAppCheck(response)) {
      return response;
    }
    const { status } = response;
    warn(`App Check refused the request: HTTP ${status} ${logged(response.text)}`);
    return {
      code: 'authentication',
      message: debugToken
        ? `App Check가 요청을 거부함 (HTTP ${status}). Firebase 콘솔에서 이 앱의 디버그 토큰 등록을 확인할 것`
        : `App Check 디버그 토큰 필요 (HTTP ${status}). ${SETTINGS_PLACE}에서 발급해 Firebase 콘솔에 등록할 것`,
      status,
      retryable: false,
    };
  };
}

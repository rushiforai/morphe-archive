// Renewing the access token of a ChatGPT or Antigravity sign-in, for everything that calls with one.
import { fetchAntigravityModels, refreshAntigravityTokens } from './antigravity.ts';
import { refreshCodexTokens } from './codex.ts';
import type { Credential } from './credentials.ts';

/** How long before its expiry an access token is renewed. */
export const RENEW_MARGIN_MS = 60 * 1000;

/** The sign-in with a new access token. Rejects when the provider turns the refresh token away. */
export type Renew = (credential: Credential) => Promise<Credential>;

/** Whether the sign-in's access token is missing or about to expire. */
export const needsRenewal = (credential: Pick<Credential, 'accessToken' | 'expiresAt'>): boolean =>
  !credential.accessToken ||
  (!!credential.expiresAt && credential.expiresAt - Date.now() < RENEW_MARGIN_MS);

/**
 * `renewed` stores the tokens a sign-in was renewed with. A refresh token is good for one renewal,
 * so the calls that need one while it is under way share it.
 */
export function createRenew(
  fetch: typeof globalThis.fetch,
  renewed: (id: string, tokens: Partial<Credential>) => void,
): Renew {
  const renewing = new Map<string, Promise<Credential>>();
  return (credential) => {
    let pending = renewing.get(credential.id);
    if (!pending) {
      const refresh =
        credential.provider === 'antigravity'
          ? refreshAntigravityTokens(fetch, credential)
          : refreshCodexTokens(fetch, credential);
      pending = refresh.then((tokens) => {
        renewed(credential.id, tokens);
        // Which models the account can call changes with its plan, so each renewal asks again, without the call waiting.
        if (credential.provider === 'antigravity') {
          void fetchAntigravityModels(fetch, tokens.accessToken, credential.projectId).then(
            (models) => {
              if (models) renewed(credential.id, { models });
            },
          );
        }
        return { ...credential, ...tokens };
      });
      renewing.set(credential.id, pending);
      const forget = () => renewing.delete(credential.id);
      pending.then(forget, forget);
    }
    return pending;
  };
}

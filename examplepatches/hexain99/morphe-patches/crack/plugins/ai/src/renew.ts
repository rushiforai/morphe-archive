// Renewing the access token of a ChatGPT or Antigravity sign-in, for everything that calls with one.
import { fetchAntigravityModels, refreshAntigravityTokens } from './antigravity.ts';
import { refreshCodexTokens } from './codex.ts';
import type { CredentialOf, SignInCredential } from './credentials.ts';

/** How long before its expiry an access token is renewed. */
const RENEW_MARGIN_MS = 60 * 1000;

/** Gives a sign-in with a new access token. Rejects when the provider turns the refresh token away. */
export interface Renew {
  codex: (credential: CredentialOf<'codex'>) => Promise<CredentialOf<'codex'>>;
  antigravity: (credential: CredentialOf<'antigravity'>) => Promise<CredentialOf<'antigravity'>>;
}

/** Whether the sign-in's access token is missing or about to expire. */
export const needsRenewal = (
  credential: Pick<SignInCredential, 'accessToken' | 'expiresAt'>,
): boolean =>
  !credential.accessToken ||
  (!!credential.expiresAt && credential.expiresAt - Date.now() < RENEW_MARGIN_MS);

/** A refresh token is good for one renewal, so the calls that need one while it is under way share it. */
function shared<C extends SignInCredential>(
  renew: (credential: C) => Promise<C>,
): (credential: C) => Promise<C> {
  const renewing = new Map<string, Promise<C>>();
  return (credential) => {
    let pending = renewing.get(credential.id);
    if (!pending) {
      pending = renew(credential);
      renewing.set(credential.id, pending);
      const forget = () => renewing.delete(credential.id);
      pending.then(forget, forget);
    }
    return pending;
  };
}

/** `renewed` stores the tokens a sign-in was renewed with. */
export function createRenew(
  fetch: typeof globalThis.fetch,
  renewed: (id: string, tokens: Partial<SignInCredential>) => void,
): Renew {
  return {
    codex: shared(async (credential) => {
      const tokens = await refreshCodexTokens(fetch, credential);
      renewed(credential.id, tokens);
      return { ...credential, ...tokens };
    }),
    antigravity: shared(async (credential) => {
      const tokens = await refreshAntigravityTokens(fetch, credential);
      renewed(credential.id, tokens);
      // Which models the account can call changes with its plan, so each renewal asks again, without the call waiting.
      void fetchAntigravityModels(fetch, tokens.accessToken, credential.projectId).then(
        (models) => {
          if (models) {
            renewed(credential.id, { models });
          }
        },
      );
      return { ...credential, ...tokens };
    }),
  };
}

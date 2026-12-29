// Renewing the access token of a ChatGPT or Antigravity sign-in, for everything that calls with one.
import { fetchAntigravityModels, refreshAntigravityTokens } from './antigravity.ts';
import { isError } from './call.ts';
import { refreshCodexTokens } from './codex.ts';
import type { Credential, CredentialOf, SignInCredential } from './credentials.ts';
import type { AiError } from './result.ts';

/** How long before its expiry an access token is renewed. */
const RENEW_MARGIN_MS = 60 * 1000;

/**
 * Gives the sign-in as it is stored now, whatever tokens `credential` still has. It is renewed first
 * when its access token is about to expire or is `refused`, the one a server turned away. Resolves
 * to an error when the provider cannot be asked now, and rejects when it turns the refresh token away.
 */
export type RenewSignIn<C extends SignInCredential> = (
  credential: C,
  refused?: string,
) => Promise<C | AiError>;

export interface Renew {
  codex: RenewSignIn<CredentialOf<'codex'>>;
  antigravity: RenewSignIn<CredentialOf<'antigravity'>>;
}

/** Whether the sign-in's access token is missing or about to expire. */
export const needsRenewal = (
  credential: Pick<SignInCredential, 'accessToken' | 'expiresAt'>,
): boolean =>
  !credential.accessToken ||
  (!!credential.expiresAt && credential.expiresAt - Date.now() < RENEW_MARGIN_MS);

/**
 * A refresh token is good for one renewal, so only the stored one is used, and the calls that need a
 * renewal while it is under way share it.
 */
function shared<C extends SignInCredential>(
  stored: (id: string) => Credential | undefined,
  renew: (credential: C) => Promise<C | AiError>,
): RenewSignIn<C> {
  const renewing = new Map<string, Promise<C | AiError>>();
  return async (credential, refused) => {
    // A connection removed while a call is under way is stored no more: the call goes on with its copy.
    const current = { ...credential, ...stored(credential.id) };
    if (!needsRenewal(current) && current.accessToken !== refused) {
      return current;
    }
    let pending = renewing.get(credential.id);
    if (!pending) {
      pending = renew(current);
      renewing.set(credential.id, pending);
      const forget = () => renewing.delete(credential.id);
      pending.then(forget, forget);
    }
    return pending;
  };
}

/**
 * `stored` gives the credential with an ID as it is now, and `renewed` stores the tokens a sign-in was
 * renewed with, while the credential still has the refresh token `from`.
 */
export function createRenew(
  fetch: typeof globalThis.fetch,
  stored: (id: string) => Credential | undefined,
  renewed: (id: string, tokens: Partial<SignInCredential>, from: string) => void,
): Renew {
  return {
    codex: shared(stored, async (credential) => {
      const tokens = await refreshCodexTokens(fetch, credential);
      if (isError(tokens)) {
        return tokens;
      }
      renewed(credential.id, tokens, credential.refreshToken);
      return { ...credential, ...tokens };
    }),
    antigravity: shared(stored, async (credential) => {
      const tokens = await refreshAntigravityTokens(fetch, credential);
      if (isError(tokens)) {
        return tokens;
      }
      renewed(credential.id, tokens, credential.refreshToken);
      // Which models the account can call changes with its plan, so each renewal asks again, without the call waiting.
      void fetchAntigravityModels(fetch, tokens.accessToken, credential.projectId).then(
        (models) => {
          if (models) {
            renewed(credential.id, { models }, tokens.refreshToken);
          }
        },
      );
      return { ...credential, ...tokens };
    }),
  };
}

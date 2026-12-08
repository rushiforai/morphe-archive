import type {
  AuthStorage,
  StoredAuthCredential,
} from '@oh-my-pi/pi-coding-agent/session/auth-storage';

/** A trusted operator's selection in one already-loaded, local AuthStorage snapshot. */
export interface MistralCredentialSelection {
  provider: 'mistral';
  source: 'login';
  credentialId: number;
  /** The operator selected this exact row as their Mistral Vibe login. */
  vibeLoginAttested: true;
}

/**
 * Read one explicitly selected row, bypassing OMP's key cascade and all value
 * resolvers. The caller must supply a trusted, local, already-loaded storage,
 * keep its backing store unchanged between selection and this call, and retain
 * the result only in the broker. Never pass a remote backend or worker input.
 *
 * OMP records `source: login`, not which login flow minted the key. The
 * attestation is therefore not SDK proof of Vibe identity or billing: actual
 * billing requires separate operator verification after the call.
 */
export function resolveMistralBrokerCredential(
  storage: AuthStorage,
  selection: MistralCredentialSelection,
): { apiKey: string; billing: 'unverified' } {
  if (
    selection.provider !== 'mistral' ||
    selection.source !== 'login' ||
    selection.vibeLoginAttested !== true ||
    !Number.isSafeInteger(selection.credentialId) ||
    selection.credentialId <= 0
  ) {
    throw new Error('Mistral credential selection is not authorized');
  }

  // list() reads the loaded pool, not the cascade, a resolver, or refresh.
  // Backend exceptions may contain credential material; never expose them.
  let rows: StoredAuthCredential[];
  try {
    rows = storage.credentials.list('mistral');
  } catch {
    throw new Error('Mistral credential storage is unavailable');
  }
  const matches = rows.filter((row) => row.id === selection.credentialId);
  if (matches.length !== 1)
    throw new Error('Selected Mistral credential is unavailable');
  const row = matches[0]!;
  const credential = row.credential;
  if (
    row.provider !== 'mistral' ||
    row.disabledCause !== null ||
    credential.type !== 'api_key' ||
    credential.source !== 'login' ||
    typeof credential.key !== 'string' ||
    credential.key.length === 0 ||
    credential.key.startsWith('!') ||
    /\s|\p{Cc}/u.test(credential.key)
  ) {
    throw new Error(
      'Selected Mistral credential is not a direct login API key',
    );
  }
  return { apiKey: credential.key, billing: 'unverified' };
}

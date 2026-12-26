// The credentials: what it takes to reach a model provider. They are all this plugin stores. The
// user enters any number of them, several for one provider too, and each plugin that calls a model
// stores which one it uses, by ID. Which model a feature asks, and how hard the model should think,
// are that feature's own settings as well.
import * as v from 'valibot';
import { isRecord } from '../../lib/util.ts';
import { SETTINGS_PLACE } from './place.ts';
import { lineField, listById, record, textField } from './util.ts';

export const PROVIDERS = [
  'gemini',
  'deepseek',
  'anthropic',
  'openai-api',
  'openrouter',
  'openai',
  'firebase',
  'codex',
  'antigravity',
] as const;
/**
 * Gemini with an API key, DeepSeek, Claude with an Anthropic API key, OpenAI's own API (`openai-api`), OpenRouter,
 * an OpenAI-compatible server at a URL the user gives (`openai`), Gemini through Firebase AI Logic,
 * OpenAI's models through a ChatGPT account, signed in the way the Codex CLI signs in (codex.ts),
 * or Gemini and Claude through Google Antigravity, signed in the way the agy CLI signs in (antigravity.ts).
 */
export type Provider = v.InferOutput<typeof providerSchema>;
export const providerSchema = v.picklist(PROVIDERS);

/** How an OpenAI-compatible server is called: at the URL as typed, or at the path of one of three APIs under it. */
export type OpenAIFormat = 'custom' | 'chat_completions' | 'responses' | 'anthropic_messages';
/** Which Gemini API a Firebase project calls. */
const firebaseBackendSchema = v.picklist(['googleAI', 'vertexAI']);

/** The providers as a settings screen offers them, as [label, value]. */
export const PROVIDER_OPTIONS: Array<[label: string, value: Provider]> = [
  ['Gemini API Key', 'gemini'],
  ['DeepSeek', 'deepseek'],
  ['Anthropic API', 'anthropic'],
  ['OpenAI API', 'openai-api'],
  ['OpenRouter', 'openrouter'],
  ['OpenAI 호환', 'openai'],
  ['Firebase AI Logic', 'firebase'],
  ['ChatGPT (Codex)', 'codex'],
  ['Google Antigravity', 'antigravity'],
];

/** The provider's name as a settings screen shows it. */
export function providerLabel(provider: Provider): string {
  return PROVIDER_OPTIONS.find(([, value]) => value === provider)?.[0] ?? provider;
}

const COMMON = {
  /** Never changes, so a plugin's stored choice survives a rename. */
  id: v.string(),
  /** What the user calls it, as typed. */
  name: textField,
};

/** A sign-in's tokens, which a call renews when the access token runs out. */
const SIGN_IN = {
  accessToken: lineField,
  refreshToken: lineField,
  /** When the access token runs out, in milliseconds since 1970. 0 when unknown. */
  expiresAt: v.fallback(v.pipe(v.number(), v.gtValue(0)), 0),
  /** The signed-in account's email, for the user to tell sign-ins apart. */
  email: lineField,
};

/**
 * What each provider's credential holds. `provider` is set when the credential is added, and never
 * changed after. Any other field gets its default when it is missing or of another type, and one
 * the provider does not take is left out.
 */
const CREDENTIAL_SCHEMAS = {
  gemini: v.object({ ...COMMON, provider: v.literal('gemini'), key: lineField }),
  deepseek: v.object({ ...COMMON, provider: v.literal('deepseek'), key: lineField }),
  anthropic: v.object({ ...COMMON, provider: v.literal('anthropic'), key: lineField }),
  'openai-api': v.object({ ...COMMON, provider: v.literal('openai-api'), key: lineField }),
  openrouter: v.object({ ...COMMON, provider: v.literal('openrouter'), key: lineField }),
  openai: v.object({
    ...COMMON,
    provider: v.literal('openai'),
    key: lineField,
    /** The URL of the server. */
    baseUrl: lineField,
    format: v.fallback(
      v.pipe(
        v.string(),
        v.transform((format) => normalizeOpenAIFormat(format.trim() || 'custom')),
      ),
      'custom',
    ),
  }),
  firebase: v.object({
    ...COMMON,
    provider: v.literal('firebase'),
    /** The firebaseConfig object the Firebase console shows, as pasted: JSON or JavaScript. It holds the API key. */
    firebaseConfig: textField,
    firebaseBackend: v.fallback(firebaseBackendSchema, 'vertexAI'),
    /** The Vertex AI location. Empty means "global", which Gemini 3 and preview models need. */
    firebaseLocation: lineField,
    /**
     * The App Check debug token the plugin issued for this credential, which the user registers for
     * the firebaseConfig's app in the Firebase console and the requests' App Check tokens are
     * exchanged for (firebase.ts). Empty sends none.
     */
    firebaseDebugToken: lineField,
  }),
  codex: v.object({
    ...COMMON,
    ...SIGN_IN,
    provider: v.literal('codex'),
    /** The ChatGPT account (workspace) the calls are billed to, sent as ChatGPT-Account-ID. */
    accountId: lineField,
  }),
  antigravity: v.object({
    ...COMMON,
    ...SIGN_IN,
    provider: v.literal('antigravity'),
    /** The Google Cloud project the sign-in's calls name, which Antigravity gave the account. */
    projectId: lineField,
    /**
     * The Antigravity models the account can call, as catalog IDs, which Antigravity lists per account.
     * Empty while unknown, which offers them all. Members of another type are left out.
     */
    models: v.fallback(
      v.pipe(
        v.array(v.unknown()),
        v.transform((models) =>
          models.filter((model): model is string => typeof model === 'string'),
        ),
      ),
      () => [],
    ),
  }),
};

/** The credential of one provider, or of any of several. */
export type CredentialOf<P extends Provider> = v.InferOutput<(typeof CREDENTIAL_SCHEMAS)[P]>;
/** One way to reach one provider, which `provider` tells apart. */
export type Credential = CredentialOf<Provider>;
/** A credential that holds a sign-in's tokens in place of a key. */
export type SignInCredential = CredentialOf<'codex' | 'antigravity'>;

const credentialSchema = v.variant(
  'provider',
  PROVIDERS.map((provider) => CREDENTIAL_SCHEMAS[provider]),
);

/** A stored file of credentials. One without an ID of its own or a provider this plugin calls is left out. */
const credentialsFileSchema = v.pipe(
  record,
  v.object({
    credentials: listById(credentialSchema),
  }),
);

/** The document of the plugin's database that holds the credentials. */
export const CREDENTIALS_DOCUMENT = 'credentials';

function normalizeOpenAIFormat(format: string | undefined): OpenAIFormat {
  const raw = (format || '')
    .trim()
    .toLowerCase()
    .replace(/[\s-]+/g, '_');
  if (raw === 'custom' || raw === 'full_url' || raw === 'url') {
    return 'custom';
  }
  if (raw === 'responses' || raw === 'response') {
    return 'responses';
  }
  if (raw === 'anthropic_messages' || raw === 'anthropic' || raw === 'messages') {
    return 'anthropic_messages';
  }
  return 'chat_completions';
}

export function isProvider(value: unknown): value is Provider {
  return v.is(providerSchema, value);
}

const line = (value: unknown): string => (typeof value === 'string' ? value.trim() : '');

/** A credential with the fields given. What is missing or of another type gets its default. */
export function credentialOf<P extends Provider>(
  id: string,
  provider: P,
  fields: Record<string, unknown>,
): CredentialOf<P> {
  // Every other field falls back to its default, so only an ID or provider the types rule out fails.
  return v.parse(CREDENTIAL_SCHEMAS[provider], { ...fields, id, provider });
}

/** The credentials in a stored file. One without an ID of its own or a provider this plugin calls is left out. */
export function readCredentials(stored: unknown): Array<Credential> {
  const result = v.safeParse(credentialsFileSchema, stored);
  return result.success ? result.output.credentials : [];
}

/** What a credential shows as in a list: its name, or its provider's while it has none. */
export function credentialLabel(credential: Credential): string {
  return credential.name.trim() || providerLabel(credential.provider);
}

/** The firebaseConfig object that the Firebase console shows, pasted as JSON or as JavaScript. */
export function parseFirebaseConfig(input: string): Record<string, unknown> {
  const raw = input
    .trim()
    .replace(/^\s*(?:const|let|var)\s+firebaseConfig\s*=\s*/i, '')
    .replace(/;\s*$/, '')
    .trim();
  try {
    const parsed: unknown = JSON.parse(raw);
    if (isRecord(parsed)) {
      return parsed;
    }
  } catch {
    // Not JSON: read the keys one by one below.
  }
  const config: Record<string, string> = {};
  for (const key of [
    'apiKey',
    'authDomain',
    'projectId',
    'storageBucket',
    'messagingSenderId',
    'appId',
    'measurementId',
  ]) {
    // [\s\S] and not the `s` flag, which Hermes need not support.
    const match = raw.match(new RegExp(`["']?${key}["']?\\s*:\\s*(["'])([\\s\\S]*?)\\1`));
    if (match) {
      config[key] = match[2];
    }
  }
  return config;
}

/** What a Firebase AI Logic request takes from the pasted firebaseConfig. A value it lacks is empty. */
export function firebaseApp(firebaseConfig: string): {
  apiKey: string;
  projectId: string;
  appId: string;
} {
  const config = parseFirebaseConfig(firebaseConfig);
  return {
    apiKey: line(config.apiKey),
    projectId: line(config.projectId),
    appId: line(config.appId),
  };
}

/**
 * The address an OpenAI-compatible server's endpoints are under, from the URL its credential names,
 * which may be that of one endpoint. Only OpenAI's own bare host gets the `/v1` it lacks: another
 * server may have its endpoints at the root.
 */
export function openAIBase(baseUrl: string): string {
  const base = baseUrl
    .replace(/\/+$/, '')
    .replace(/\/(chat\/completions|responses|messages|embeddings)$/i, '');
  return /^https?:\/\/api\.openai\.com$/i.test(base) ? `${base}/v1` : base;
}

/**
 * Why a provider cannot be asked to write with a credential, for the user to read, or '' when it
 * can. Without a credential, where to add one.
 */
export function missingCredential(credential: Credential | undefined, provider: Provider): string {
  if (!credential) {
    return `${providerLabel(provider)} 연결 없음. ${SETTINGS_PLACE}에서 추가할 것.`;
  }
  switch (credential.provider) {
    case 'gemini':
      return credential.key ? '' : 'Gemini API 키 필요.';
    case 'deepseek':
      return credential.key ? '' : 'DeepSeek API 키 필요.';
    case 'anthropic':
      return credential.key ? '' : 'Anthropic API 키 필요.';
    case 'openai-api':
      return credential.key ? '' : 'OpenAI API 키 필요.';
    case 'openrouter':
      return credential.key ? '' : 'OpenRouter API 키 필요.';
    case 'openai':
      if (!credential.baseUrl) {
        return 'OpenAI 호환 URL 필요.';
      }
      return credential.key ? '' : 'OpenAI 호환 API 키 필요.';
    case 'firebase': {
      if (!credential.firebaseConfig.trim()) {
        return 'Firebase 설정(firebaseConfig) 필요.';
      }
      const app = firebaseApp(credential.firebaseConfig);
      if (!app.apiKey || !app.projectId) {
        return 'Firebase 설정에서 apiKey와 projectId를 찾지 못함.';
      }
      return credential.firebaseDebugToken && !app.appId
        ? 'App Check 디버그 토큰을 쓰려면 Firebase 설정에 appId가 필요함.'
        : '';
    }
    case 'codex':
      return credential.refreshToken ? '' : 'ChatGPT 로그인 필요.';
    case 'antigravity':
      return credential.refreshToken ? '' : 'Google 로그인 필요.';
  }
}

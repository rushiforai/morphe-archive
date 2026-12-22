// The ai plugin, assembled. What it needs from outside comes in as a platform, so the same
// assembly runs on the device (index.ts) and on fakes in tests.
import { uid } from 'uid/single';
import { AbortError, type AbortSignalLike } from '@azure/abort-controller';
import {
  type Authorization,
  authorize,
  completeLogin,
  type Crypto,
  fetchAntigravityQuota,
  type QuotaReading,
  refreshAntigravityTokens,
} from './antigravity.ts';
import { type AgentTranscript, createAgent } from './agent.ts';
import type { Ai, AiHelpers, AiPicker } from './api.ts';
import {
  type AiConnection,
  connectionOf,
  modelOf,
  modelsOf,
  offeredModel,
  resolveConnection,
} from './connections.ts';
import { createDecide } from './decide.ts';
import { createEmbed } from './embed.ts';
import { type AiFeatureRef, createFeatures, type RegisteredFeature } from './features.ts';
import { completeDeviceLogin, type DeviceCode, requestDeviceCode } from './codex.ts';
import {
  type Credential,
  credentialLabel,
  credentialOf,
  CREDENTIALS_DOCUMENT,
  type Provider,
  providerLabel,
  readCredentials,
} from './credentials.ts';
import { createGenerate } from './generate.ts';
import {
  type CustomModel,
  customModelOf,
  CUSTOM_MODELS_DOCUMENT,
  readCustomModels,
} from './models.ts';
import { createRenew, needsRenewal } from './renew.ts';
import type { AiResult } from './result.ts';
import { createUsageSummary, type UsageRow } from './usage.ts';
import {
  exchangeOpenRouterCode,
  type OpenRouterAuthorization,
  openRouterAuthorize,
} from './openrouter.ts';
import { type AgeBinary, decrypt, encrypt, isAgeArmor } from '../../lib/age.ts';
import { type Binary, fromBytes, toBytes } from '../../lib/binary.ts';
import type { Documents } from '../../lib/documents.ts';
import type { UserFiles } from '../../lib/user-files.ts';
import { errorMessage, isRecord, sleep } from '../../lib/util.ts';

export interface AiPlatform {
  /** The plugin's documents, in its database. */
  documents: Documents;
  fetch: typeof globalThis.fetch;
  /** For the PKCE of an Antigravity or OpenRouter sign-in. */
  crypto: Crypto;
  warn: (message: string) => void;
  /** How a sign-in waits between its checks. Default: a timer. */
  wait?: (ms: number) => Promise<void>;
  /** The wait before a model call's first retry. Default 1 second. */
  backoffMs?: number;
  /** Where an export is saved and opened from, and what encrypts it. Without them nothing can be exported or imported. */
  files?: {
    userFiles: UserFiles;
    binary: Pick<Binary, 'utf8Encode' | 'utf8Decode'> & AgeBinary;
  };
}

/** The format an export names, and the start of its file's name. */
export const EXPORT_FORMAT = 'ai-connections';
const EXPORT_VERSION = 1;
const NOT_AN_EXPORT = 'AI 연결 내보내기 파일이 아님';

/** How many tool runs' transcripts are kept. */
const KEPT_RUNS = 20;

/** What an export file holds. */
export interface CredentialsExport {
  /** When it was exported, in milliseconds since 1970, or 0 when the file does not say. */
  exportedAt: number;
  credentials: Credential[];
}

/** What other plugins get (Ai) apart from the helpers, and what only this plugin's own settings screen gets: the credentials and the means to change them. */
export interface AiStore extends Omit<Ai, keyof AiHelpers | keyof AiPicker> {
  /** The credentials as they are now, with what a request is made with. Other plugins get `connections()`. */
  credentials(): readonly Credential[];
  /** Adds an empty credential for the provider, named after it, and returns it. */
  add(provider: Provider): Credential;
  /** Stores a changed credential in place of the one with its ID. */
  change(credential: Credential): void;
  remove(id: string): void;
  /** Whether the platform can save an export and open one. */
  canExport: boolean;
  /**
   * Saves every credential, with its keys and sign-in tokens, to a file encrypted to the password
   * as an armored age file, and resolves to where it is and how many credentials it holds.
   */
  exportCredentials(password: string): Promise<{ where: string; count: number }>;
  /**
   * Lets the user pick an export file and reads it with the password, or resolves to null when
   * they back out. Changes nothing. Rejects, with why for the user, for anything else.
   */
  openExport(password: string): Promise<({ name: string } & CredentialsExport) | null>;
  /**
   * Stores the credentials of an export: each in place of the one with its ID, so the features
   * that chose it keep it, and the rest after the ones there are now. Resolves to how many were
   * added and how many replaced.
   */
  importCredentials(imported: readonly Credential[]): { added: number; replaced: number };
  /** The features the running plugins registered, each as its plugin describes it now. */
  features(): RegisteredFeature[];
  /** What the answers since the plugin started took, by connection, model, and feature. */
  usage(): readonly UsageRow[];
  /** The user-defined custom models as they are now. */
  customModels(): readonly CustomModel[];
  /** Adds an empty custom model definition for the provider and returns it. */
  addModel(provider: Provider): CustomModel;
  /** Stores a changed custom model definition in place of the one with its ID. */
  changeModel(model: CustomModel): void;
  removeModel(id: string): void;
  /**
   * Signs a ChatGPT credential in: shows the one-time code with `onCode`, waits for the user to
   * enter it, and stores the tokens. Rejects with a message for the user, or "aborted".
   */
  codexLogin(
    id: string,
    onCode: (code: DeviceCode) => void,
    signal: AbortSignalLike,
  ): Promise<void>;
  /** Starts an Antigravity sign-in: the Google page to open, and what finishing it checks against. */
  antigravityAuthorize(): Promise<Authorization>;
  /**
   * Finishes an Antigravity sign-in with the address the browser was sent to, as pasted, and stores
   * the tokens and the account's project. Rejects with a message for the user, or "aborted".
   */
  antigravityLogin(
    id: string,
    authorization: Authorization,
    pasted: string,
    signal: AbortSignalLike,
  ): Promise<void>;
  /**
   * What remains of a signed-in Antigravity credential's quota, renewing its access token when it
   * needs to. Rejects with a message for the user, or "aborted".
   */
  antigravityQuota(id: string, signal: AbortSignalLike): Promise<QuotaReading[]>;
  /** Starts an OpenRouter sign-in: the page to open, and the verifier finishing it proves the sign-in with. */
  openRouterAuthorize(): Promise<OpenRouterAuthorization>;
  /**
   * Finishes an OpenRouter sign-in with the code the page showed, as pasted, and stores the API key it
   * gives as the credential's key. Rejects with a message for the user, or "aborted".
   */
  openRouterLogin(
    id: string,
    authorization: OpenRouterAuthorization,
    pasted: string,
    signal: AbortSignalLike,
  ): Promise<void>;
}

export function createAi(platform: AiPlatform): AiStore {
  const { documents, fetch, crypto, warn } = platform;
  const wait = platform.wait || sleep;
  let credentials: readonly Credential[] = [];
  let saved = false;
  let customModels: readonly CustomModel[] = [];
  let savedModels = false;
  let writing: Promise<unknown> = Promise.resolve();
  const listeners = new Set<() => void>();
  /** The credentials as other plugins see them, made when first asked for after a change. */
  let connections: readonly AiConnection[] | undefined;

  function currentConnections(): readonly AiConnection[] {
    connections ??= Object.freeze(
      credentials.map((credential) => connectionOf(credential, customModels)),
    );
    return connections;
  }

  function changed(): void {
    connections = undefined;
    listeners.forEach((listener) => {
      try {
        listener();
      } catch (error) {
        warn(`A credentials listener failed: ${errorMessage(error)}`);
      }
    });
  }

  async function load(): Promise<void> {
    try {
      const text = await documents.read(CREDENTIALS_DOCUMENT);
      // Credentials saved while the file was being read are newer than the file.
      if (saved || text == null) return;
      credentials = readCredentials(JSON.parse(text));
      changed();
    } catch (error) {
      warn(`Cannot read the credentials: ${errorMessage(error)}`);
    }
  }

  async function loadCustomModels(): Promise<void> {
    try {
      const text = await documents.read(CUSTOM_MODELS_DOCUMENT);
      if (savedModels || text == null) return;
      customModels = readCustomModels(JSON.parse(text));
      changed();
    } catch (error) {
      warn(`Cannot read the custom models: ${errorMessage(error)}`);
    }
  }

  function save(next: readonly Credential[]): void {
    saved = true;
    credentials = next;
    const text = JSON.stringify({ credentials });
    writing = writing
      .then(() => documents.write(CREDENTIALS_DOCUMENT, text))
      .catch((error: unknown) => warn(`Cannot save the credentials: ${errorMessage(error)}`));
    changed();
  }

  function saveModels(next: readonly CustomModel[]): void {
    savedModels = true;
    customModels = next;
    const text = JSON.stringify({ models: customModels });
    writing = writing
      .then(() => documents.write(CUSTOM_MODELS_DOCUMENT, text))
      .catch((error: unknown) => warn(`Cannot save the custom models: ${errorMessage(error)}`));
    changed();
  }

  /** Stores a sign-in's tokens in its credential, leaving the rest as it is now: the user may have renamed it meanwhile. */
  function signedIn(id: string, tokens: Partial<Credential>): void {
    save(
      credentials.map((credential) =>
        credential.id === id ? { ...credential, ...tokens } : credential,
      ),
    );
  }

  /** One renewal for every call with a sign-in, whichever kind of call it is. */
  const renewSignIn = createRenew(fetch, signedIn);

  /** An ID not used by any item in `existing`. */
  function uniqueId(existing: readonly { id: string }[]): string {
    for (;;) {
      const id = uid(8);
      if (!existing.some((item) => item.id === id)) return id;
    }
  }

  /** Rejects with "aborted" once `signal` has aborted, where Crack's fetch rejects with "Aborted". */
  function unlessAborted<T>(promise: Promise<T>, signal: AbortSignalLike): Promise<T> {
    return promise.catch((error: unknown) => {
      throw signal.aborted ? new AbortError('aborted') : error;
    });
  }

  /** The provider's name, numbered from the second credential of a provider on. */
  function newName(provider: Provider): string {
    const names = new Set(credentials.map((credential) => credential.name.trim()));
    const label = providerLabel(provider);
    for (let n = 1; ; n++) {
      const name = n === 1 ? label : `${label} ${n}`;
      if (!names.has(name)) return name;
    }
  }

  const stored = (id: string) => credentials.find((credential) => credential.id === id);
  const features = createFeatures(warn);
  const usage = createUsageSummary();
  const transcripts: AgentTranscript[] = [];

  /**
   * A call as plugins make it: the answers the provider billed are counted, under the connection as
   * it is when the call starts and the feature the call names.
   */
  function counted<
    Args extends unknown[],
    Options extends { credential: string; feature?: AiFeatureRef },
    Value,
  >(
    call: (...args: [...Args, Options]) => Promise<AiResult<Value>>,
  ): (...args: [...Args, Options]) => Promise<AiResult<Value>> {
    return async (...args) => {
      const options = args[args.length - 1] as Options;
      const credential = stored(options.credential);
      const result = await call(...args);
      if (credential)
        usage.record(
          { id: credential.id, name: credentialLabel(credential) },
          options.feature,
          result.usage,
        );
      return result;
    };
  }

  const ready = Promise.all([load(), loadCustomModels()]).then(() => {});

  return {
    ready,
    credentials: () => credentials,
    connections: (operation) =>
      operation
        ? currentConnections().filter((connection) => connection.supports.includes(operation))
        : currentConnections(),
    resolve: (operation, choice) => resolveConnection(currentConnections(), operation, choice),
    models: (operation, of) => modelsOf(currentConnections(), customModels, operation, of),
    describeModel: (operation, of, id) =>
      modelOf(currentConnections(), customModels, operation, of, id),
    offeredModel: (operation, connection, model, from) =>
      offeredModel(currentConnections(), customModels, operation, connection, model, from),
    add(provider) {
      const credential = credentialOf(uniqueId(credentials), provider, { name: newName(provider) });
      save(credentials.concat(credential));
      return credential;
    },
    change(next) {
      save(credentials.map((credential) => (credential.id === next.id ? next : credential)));
    },
    remove(id) {
      save(credentials.filter((credential) => credential.id !== id));
    },
    canExport: !!platform.files,
    async exportCredentials(password) {
      const { files } = platform;
      if (!files) throw new Error('이 앱에서는 파일을 저장할 수 없음');
      if (!password) throw new Error('비밀번호 필요');
      await ready;
      const exported = credentials;
      const now = new Date();
      const bytes = async (text: string) => toBytes(await files.binary.utf8Encode(text));
      const text = await encrypt(
        files.binary,
        await bytes(password),
        await bytes(
          JSON.stringify({
            format: EXPORT_FORMAT,
            version: EXPORT_VERSION,
            exportedAt: now.getTime(),
            credentials: exported,
          }),
        ),
      );
      const two = (n: number) => String(n).padStart(2, '0');
      const stamp = `${now.getFullYear()}${two(now.getMonth() + 1)}${two(now.getDate())}-${two(now.getHours())}${two(now.getMinutes())}`;
      const where = await files.userFiles.saveText(
        `${EXPORT_FORMAT}-${stamp}.age.txt`,
        text,
        'text/plain',
      );
      return { where, count: exported.length };
    },
    async openExport(password) {
      const { files } = platform;
      if (!files) throw new Error('이 앱에서는 파일을 열 수 없음');
      if (!password) throw new Error('비밀번호 필요');
      const picked = await files.userFiles.openText();
      if (!picked) return null;
      if (!isAgeArmor(picked.text)) throw new Error(NOT_AN_EXPORT);
      const plain = await decrypt(
        files.binary,
        toBytes(await files.binary.utf8Encode(password)),
        picked.text,
      );
      let raw: unknown;
      try {
        raw = JSON.parse(await files.binary.utf8Decode(fromBytes(plain)));
      } catch {
        throw new Error(NOT_AN_EXPORT);
      }
      if (!isRecord(raw) || raw.format !== EXPORT_FORMAT) throw new Error(NOT_AN_EXPORT);
      if (raw.version !== EXPORT_VERSION)
        throw new Error(`이 버전에서 읽을 수 없는 파일 (버전 ${String(raw.version)})`);
      return {
        name: picked.name,
        exportedAt: typeof raw.exportedAt === 'number' ? raw.exportedAt : 0,
        credentials: readCredentials(raw),
      };
    },
    importCredentials(imported) {
      const byId = new Map(imported.map((credential) => [credential.id, credential]));
      const kept = credentials.map((credential) => byId.get(credential.id) ?? credential);
      const added = imported.filter((credential) => !stored(credential.id));
      save(kept.concat(added));
      return { added: added.length, replaced: imported.length - added.length };
    },
    customModels: () => customModels,
    addModel(provider) {
      const entry = customModelOf(uniqueId(customModels), provider, {});
      saveModels(customModels.concat(entry));
      return entry;
    },
    changeModel(next) {
      const normalized = customModelOf(next.id, next.provider, {
        model: next.model,
        label: next.label,
        reasoning: next.reasoning,
      });
      saveModels(customModels.map((entry) => (entry.id === next.id ? normalized : entry)));
    },
    removeModel(id) {
      saveModels(customModels.filter((entry) => entry.id !== id));
    },
    async codexLogin(id, onCode, signal) {
      const code = await unlessAborted(requestDeviceCode(fetch, signal), signal);
      onCode(code);
      signedIn(id, await unlessAborted(completeDeviceLogin(fetch, code, { signal, wait }), signal));
    },
    antigravityAuthorize: () => authorize(crypto),
    async antigravityLogin(id, authorization, pasted, signal) {
      signedIn(
        id,
        await unlessAborted(completeLogin(fetch, authorization, pasted, { signal, wait }), signal),
      );
    },
    async antigravityQuota(id, signal) {
      let credential = credentials.find((stored) => stored.id === id);
      if (!credential?.refreshToken) throw new Error('Google 로그인 필요');
      const renew = async (from: Credential): Promise<Credential> => {
        const tokens = await refreshAntigravityTokens(fetch, from).catch((error: unknown) => {
          throw new Error(`Google 로그인 갱신 실패. 다시 로그인할 것: ${errorMessage(error)}`);
        });
        signedIn(id, tokens);
        return { ...from, ...tokens };
      };
      if (needsRenewal(credential)) credential = await renew(credential);
      // An access token Antigravity no longer takes: renewed once, and asked again.
      const readings =
        (await fetchAntigravityQuota(fetch, credential, signal)) ||
        (await fetchAntigravityQuota(fetch, await renew(credential), signal));
      if (!readings) throw new Error('Google이 로그인을 받지 않음. 다시 로그인할 것');
      return readings;
    },
    openRouterAuthorize: () => openRouterAuthorize(crypto),
    async openRouterLogin(id, authorization, pasted, signal) {
      signedIn(id, {
        key: await unlessAborted(
          exchangeOpenRouterCode(fetch, authorization, pasted, signal),
          signal,
        ),
      });
    },
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
    registerFeatures: features.register,
    features: features.all,
    usage: usage.rows,
    generate: counted(
      createGenerate(fetch, stored, {
        renew: renewSignIn,
        backoffMs: platform.backoffMs,
        customModels: () => customModels,
        warn,
      }),
    ),
    decide: counted(createDecide(fetch, stored, { warn })),
    embed: counted(createEmbed(fetch, stored, { backoffMs: platform.backoffMs, warn })),
    agent: counted(
      createAgent(fetch, stored, renewSignIn, {
        customModels: () => customModels,
        warn,
        record(transcript) {
          transcripts.push(transcript);
          if (transcripts.length > KEPT_RUNS) transcripts.shift();
        },
      }),
    ),
    transcripts: () => [...transcripts],
  };
}

// The ai plugin, assembled. What it needs from outside comes in as a platform, so the same
// assembly runs on the device (index.ts) and on fakes in tests.
import { uid } from 'uid/single';
import { AbortError } from '@azure/abort-controller';
import type { AbortSignalLike } from '@azure/abort-controller';
import {
  authorize,
  completeLogin,
  fetchAntigravityQuota,
  refreshAntigravityTokens,
} from './antigravity.ts';
import type { Authorization, Crypto, QuotaReading } from './antigravity.ts';
import { createAgent } from './agent.ts';
import type { AgentTranscript } from './agent.ts';
import type { Ai, AiHelpers, AiPicker } from './api.ts';
import { connectionOf, modelOf, modelsOf, offeredModel, resolveConnection } from './connections.ts';
import type { AiConnection } from './connections.ts';
import { createDecide } from './decide.ts';
import { createEmbed } from './embed.ts';
import { createFeatures } from './features.ts';
import type { AiFeatureRef, RegisteredFeature } from './features.ts';
import { debugTokenOf } from './firebase.ts';
import { completeDeviceLogin, requestDeviceCode } from './codex.ts';
import type { DeviceCode } from './codex.ts';
import {
  credentialLabel,
  credentialOf,
  CREDENTIALS_DOCUMENT,
  providerLabel,
  readCredentials,
} from './credentials.ts';
import type { Credential, CredentialOf, Provider } from './credentials.ts';
import { createGenerate } from './generate.ts';
import { customModelOf, CUSTOM_MODELS_DOCUMENT, readCustomModels } from './models.ts';
import type { CustomModel } from './models.ts';
import { createRenew, needsRenewal } from './renew.ts';
import type { AiResult } from './result.ts';
import { createUsageSummary } from './usage.ts';
import type { UsageRow } from './usage.ts';
import { exchangeOpenRouterCode, openRouterAuthorize } from './openrouter.ts';
import type { OpenRouterAuthorization } from './openrouter.ts';
import { decrypt, encrypt, isAgeArmor } from '../../lib/age.ts';
import type { AgeBinary } from '../../lib/age.ts';
import { fromBytes, toBytes } from '../../lib/binary.ts';
import type { Binary } from '../../lib/binary.ts';
import type { Documents } from '../../lib/documents.ts';
import { createSettingsStore } from '../../lib/settings.ts';
import type { UserFiles } from '../../lib/user-files.ts';
import { errorMessage, isRecord, sleep } from '../../lib/util.ts';

export interface AiPlatform {
  /** The plugin's documents, in its database. */
  documents: Documents;
  fetch: typeof globalThis.fetch;
  /** For the PKCE of an Antigravity or OpenRouter sign-in, and a Firebase credential's debug token. */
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
const CANNOT_SAVE = '이 앱에서는 파일을 저장할 수 없음';

/** A time as a file's name has it, in the device's time zone, such as "20261221-1735". */
function fileStamp(at: Date): string {
  const two = (n: number) => String(n).padStart(2, '0');
  return `${at.getFullYear()}${two(at.getMonth() + 1)}${two(at.getDate())}-${two(at.getHours())}${two(at.getMinutes())}`;
}

/** How many tool runs' transcripts are kept. */
const KEPT_RUNS = 20;

/** What an export file holds. */
export interface CredentialsExport {
  /** When it was exported, in milliseconds since 1970, or 0 when the file does not say. */
  exportedAt: number;
  credentials: Array<Credential>;
}

/** What other plugins get (Ai) apart from the helpers, and what only this plugin's own settings screen gets: the credentials and the means to change them. */
export interface AiStore extends Omit<Ai, keyof AiHelpers | keyof AiPicker> {
  /** Calls back each time a tool run starts, its transcript grows, or it ends. Returns the unsubscribe. */
  onRunsChange: (listener: () => void) => () => void;
  /** Another number after each such change. The transcripts themselves change in place. */
  runsRevision: () => number;
  /** The credentials as they are now, with what a request is made with. Other plugins get `connections()`. */
  credentials(): ReadonlyArray<Credential>;
  /** Adds an empty credential for the provider, named after it, and returns it. */
  add<P extends Provider>(provider: P): CredentialOf<P>;
  /** Stores a changed credential in place of the one with its ID. */
  change(credential: Credential): void;
  remove(id: string): void;
  /**
   * Gives a Firebase credential a new App Check debug token, in place of the one it has, for the
   * user to register in the Firebase console.
   */
  issueFirebaseDebugToken(id: string): Promise<void>;
  /** Whether the platform can save an export and open one. */
  canExport: boolean;
  /** Saves a tool run's transcript as it is now to a JSON file, not encrypted, and resolves to where it is. */
  exportRun(run: AgentTranscript): Promise<string>;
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
  importCredentials(imported: ReadonlyArray<Credential>): { added: number; replaced: number };
  /** The features the running plugins registered, each as its plugin describes it now. */
  features(): Array<RegisteredFeature>;
  /** What the answers since the plugin started took, by connection, model, and feature. */
  usage(): ReadonlyArray<UsageRow>;
  /** The user-defined custom models as they are now. */
  customModels(): ReadonlyArray<CustomModel>;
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
  /** Starts an Antigravity sign-in: the page to open, and the verifier finishing it proves the sign-in with. */
  antigravityAuthorize(): Promise<Authorization>;
  /**
   * Finishes an Antigravity sign-in with the code its page showed, as pasted, and stores the tokens
   * and the account's project. Rejects with a message for the user, or "aborted".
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
  antigravityQuota(id: string, signal: AbortSignalLike): Promise<Array<QuotaReading>>;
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
  const storedCredentials = createSettingsStore<{ credentials: ReadonlyArray<Credential> }>({
    documents,
    name: CREDENTIALS_DOCUMENT,
    parse: (stored) => ({ credentials: readCredentials(stored) }),
    report: warn,
  });
  const storedModels = createSettingsStore<{ models: ReadonlyArray<CustomModel> }>({
    documents,
    name: CUSTOM_MODELS_DOCUMENT,
    parse: (stored) => ({ models: readCustomModels(stored) }),
    report: warn,
  });
  /** The two stored lists as they are now. */
  let { credentials } = storedCredentials.get();
  let customModels = storedModels.get().models;
  const listeners = new Set<() => void>();
  /** The credentials as other plugins see them, made when first asked for after a change. */
  let connections: ReadonlyArray<AiConnection> | undefined;

  function currentConnections(): ReadonlyArray<AiConnection> {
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

  storedCredentials.subscribe(() => {
    const next = storedCredentials.get().credentials;
    if (next !== credentials) {
      credentials = next;
      changed();
    }
  });
  storedModels.subscribe(() => {
    const next = storedModels.get().models;
    if (next !== customModels) {
      customModels = next;
      changed();
    }
  });

  /** Changes and stores the credentials. `update` runs again on the stored ones when they are read later. */
  function save(update: (current: ReadonlyArray<Credential>) => ReadonlyArray<Credential>): void {
    storedCredentials.change((stored) => ({ credentials: update(stored.credentials) }));
  }

  /** The same for the custom models. */
  function saveModels(
    update: (current: ReadonlyArray<CustomModel>) => ReadonlyArray<CustomModel>,
  ): void {
    storedModels.change((stored) => ({ models: update(stored.models) }));
  }

  /** Stores a sign-in's tokens in its credential, leaving the rest as it is now: the user may have renamed it meanwhile. */
  function signedIn(id: string, tokens: Partial<Credential>): void {
    save((current) =>
      current.map((credential) =>
        credential.id === id
          ? credentialOf(credential.id, credential.provider, { ...credential, ...tokens })
          : credential,
      ),
    );
  }

  const stored = (id: string) => credentials.find((credential) => credential.id === id);

  /** One renewal for every call with a sign-in, whichever kind of call it is. */
  const renewSignIn = createRenew(fetch, stored, signedIn);

  /** An ID not used by any item in `existing`. */
  function uniqueId(existing: ReadonlyArray<{ id: string }>): string {
    for (;;) {
      const id = uid(8);
      if (!existing.some((item) => item.id === id)) {
        return id;
      }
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
      if (!names.has(name)) {
        return name;
      }
    }
  }

  const features = createFeatures(warn);
  const usage = createUsageSummary();
  const transcripts: Array<AgentTranscript> = [];
  const runListeners = new Set<() => void>();
  let runsRevision = 0;
  function runsChanged() {
    runsRevision++;
    for (const listener of runListeners) {
      listener();
    }
  }

  /**
   * A call as plugins make it: the answers the provider billed are counted, under the connection as
   * it is when the call starts and the feature the call names.
   */
  function counted<Args extends Array<unknown>, Value>(
    call: (...args: Args) => Promise<AiResult<Value>>,
    optionsOf: (...args: Args) => { credential: string; feature?: AiFeatureRef },
  ): (...args: Args) => Promise<AiResult<Value>> {
    return async (...args) => {
      const options = optionsOf(...args);
      const credential = stored(options.credential);
      const result = await call(...args);
      if (credential) {
        usage.record(
          { id: credential.id, name: credentialLabel(credential) },
          options.feature,
          result.usage,
        );
      }
      return result;
    };
  }

  const ready = Promise.all([storedCredentials.settled(), storedModels.settled()]).then(() => {});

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
      save((current) => current.concat(credential));
      return credential;
    },
    change(next) {
      save((current) =>
        current.map((credential) => (credential.id === next.id ? next : credential)),
      );
    },
    remove(id) {
      save((current) => current.filter((credential) => credential.id !== id));
    },
    async issueFirebaseDebugToken(id) {
      const firebaseDebugToken = debugTokenOf(await crypto.randomBytes(16));
      // The credential as it is now: the user may have edited it while the bytes were made.
      save((current) =>
        current.map((credential) =>
          credential.id === id && credential.provider === 'firebase'
            ? { ...credential, firebaseDebugToken }
            : credential,
        ),
      );
    },
    canExport: !!platform.files,
    async exportRun(run) {
      const { files } = platform;
      if (!files) {
        throw new Error(CANNOT_SAVE);
      }
      // The ID tells apart the runs of one minute: before Android 10 a file replaces one of its name.
      return files.userFiles.saveText(
        `agent-run-${fileStamp(new Date(run.startedAt))}-${run.id}.json`,
        JSON.stringify(run, null, 2),
        'application/json',
      );
    },
    async exportCredentials(password) {
      const { files } = platform;
      if (!files) {
        throw new Error(CANNOT_SAVE);
      }
      if (!password) {
        throw new Error('비밀번호 필요');
      }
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
      const where = await files.userFiles.saveText(
        `${EXPORT_FORMAT}-${fileStamp(now)}.age.txt`,
        text,
        'text/plain',
      );
      return { where, count: exported.length };
    },
    async openExport(password) {
      const { files } = platform;
      if (!files) {
        throw new Error('이 앱에서는 파일을 열 수 없음');
      }
      if (!password) {
        throw new Error('비밀번호 필요');
      }
      const picked = await files.userFiles.openText();
      if (!picked) {
        return null;
      }
      if (!isAgeArmor(picked.text)) {
        throw new Error(NOT_AN_EXPORT);
      }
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
      if (!isRecord(raw) || raw.format !== EXPORT_FORMAT) {
        throw new Error(NOT_AN_EXPORT);
      }
      if (raw.version !== EXPORT_VERSION) {
        throw new Error(`이 버전에서 읽을 수 없는 파일 (버전 ${String(raw.version)})`);
      }
      return {
        name: picked.name,
        exportedAt: typeof raw.exportedAt === 'number' ? raw.exportedAt : 0,
        credentials: readCredentials(raw),
      };
    },
    importCredentials(imported) {
      const byId = new Map(imported.map((credential) => [credential.id, credential]));
      const added = imported.filter((credential) => !stored(credential.id)).length;
      save((current) => {
        const ids = new Set(current.map((credential) => credential.id));
        return current
          .map((credential) => byId.get(credential.id) ?? credential)
          .concat(imported.filter((credential) => !ids.has(credential.id)));
      });
      return { added, replaced: imported.length - added };
    },
    customModels: () => customModels,
    addModel(provider) {
      const entry = customModelOf(uniqueId(customModels), provider, {});
      saveModels((current) => current.concat(entry));
      return entry;
    },
    changeModel(next) {
      const normalized = customModelOf(next.id, next.provider, {
        model: next.model,
        label: next.label,
        reasoning: next.reasoning,
      });
      saveModels((current) => current.map((entry) => (entry.id === next.id ? normalized : entry)));
    },
    removeModel(id) {
      saveModels((current) => current.filter((entry) => entry.id !== id));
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
      const found = stored(id);
      if (found?.provider !== 'antigravity' || !found.refreshToken) {
        throw new Error('Google 로그인 필요');
      }
      let credential = found;
      const renew = async (from: typeof found): Promise<typeof found> => {
        const tokens = await refreshAntigravityTokens(fetch, from).catch((error: unknown) => {
          throw new Error(`Google 로그인 갱신 실패. 다시 로그인할 것: ${errorMessage(error)}`);
        });
        signedIn(id, tokens);
        return { ...from, ...tokens };
      };
      if (needsRenewal(credential)) {
        credential = await renew(credential);
      }
      // An access token Antigravity no longer takes: renewed once, and asked again.
      const readings =
        (await fetchAntigravityQuota(fetch, credential, signal)) ||
        (await fetchAntigravityQuota(fetch, await renew(credential), signal));
      if (!readings) {
        throw new Error('Google이 로그인을 받지 않음. 다시 로그인할 것');
      }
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
      (_prompt, options) => options,
    ),
    decide: counted(
      createDecide(fetch, stored, { warn }),
      (_state, _questions, options) => options,
    ),
    embed: counted(
      createEmbed(fetch, stored, { backoffMs: platform.backoffMs, warn }),
      (_texts, options) => options,
    ),
    agent: counted(
      createAgent(fetch, stored, renewSignIn, {
        customModels: () => customModels,
        warn,
        record(transcript) {
          transcripts.push(transcript);
          if (transcripts.length > KEPT_RUNS) {
            transcripts.shift();
          }
          runsChanged();
        },
        changed: runsChanged,
      }),
      (_prompt, options) => options,
    ),
    transcripts: () => [...transcripts],
    runsRevision: () => runsRevision,
    onRunsChange(listener) {
      runListeners.add(listener);
      return () => runListeners.delete(listener);
    },
  };
}

// Connections: the credentials as the plugins that call a model see them. A connection says who it
// is and what it can be asked, and holds nothing a request is made with: no key, token, URL, or
// sign-in. A plugin stores the ID of the one its user chose, and asks here which connection that
// choice stands for now. A choice of one that is gone stands for none: no other is taken in its place.
import type { OptionGroup } from '../../lib/kit.tsx';
import {
  credentialLabel,
  missingCredential,
  PROVIDER_OPTIONS,
  providerLabel,
} from './credentials.ts';
import type { Credential, Provider } from './credentials.ts';
import { decides, decisionProviderOf, defaultDecisionModel } from './decide.ts';
import type { DecisionProvider } from './decide.ts';
import { embeds } from './embed.ts';
import { defaultModel, describeModel, modelDescriptors, providerModels } from './models.ts';
import type { AiModel, CustomModel } from './models.ts';
import { SETTINGS_PLACE } from './place.ts';

/** What a connection can be asked: to write, to judge with a decision model, or for the vectors of texts. */
export type AiOperation = 'generate' | 'decide' | 'embed';

const OPERATIONS: ReadonlyArray<AiOperation> = ['generate', 'decide', 'embed'];

export interface AiConnection {
  /** Never changes, so a stored choice survives a rename. */
  id: string;
  /** What the user calls it, or its provider's name while it has none. */
  name: string;
  provider: Provider;
  /** The operations its provider has an API for. */
  supports: ReadonlyArray<AiOperation>;
  /** For each operation, why it cannot be asked for it now, for the user to read, or '' when it can. */
  availability: Readonly<Record<AiOperation, string>>;
  /** The writing models it offers, as the groups a picker shows. Empty when its model is a typed name. */
  models: Array<OptionGroup>;
  /** The writing model a call asks when it names none, or '' when the provider has no default. */
  defaultModel: string;
}

/**
 * Whom a plugin's stored settings choose. A setting that inherits another, such as "the same as the
 * writing connection", is worked out by its plugin first.
 * - `automatic`: none was chosen and the setting's empty value means the first one, of `provider`
 *   when it names one.
 * - `explicit`: the user chose the connection with `id`. With `provider`, it must be that provider's.
 * - `unselected`: none was chosen, and the feature asks nobody until one is.
 */
export type AiChoice =
  | { kind: 'automatic'; provider?: Provider }
  | { kind: 'explicit'; id: string; provider?: Provider }
  | { kind: 'unselected' };

/**
 * Why a choice stands for no connection that can be asked:
 * - `unselected`: the user has not chosen.
 * - `no-connections`: an automatic choice, and there is none to take.
 * - `missing-connection`: no connection has the chosen ID, such as one the user removed, or the one
 *   that has it is of another provider than the setting calls.
 * - `unsupported-operation`: the connection's provider has no API for the operation.
 * - `incomplete`: the connection lacks what the operation takes, such as a key or a sign-in.
 */
export type AiResolutionCode =
  | 'unselected'
  | 'no-connections'
  | 'missing-connection'
  | 'unsupported-operation'
  | 'incomplete';

/** The connection a choice stands for, or why there is none, with the connection that cannot be asked when there is one. */
export type AiResolution =
  | { ok: true; connection: AiConnection }
  | { ok: false; code: AiResolutionCode; reason: string; connection?: AiConnection };

const KEY_NEEDED: Record<DecisionProvider, string> = {
  gemini: 'Gemini API 키 필요.',
  openrouter: 'OpenRouter API 키 필요.',
  'openai-api': 'OpenAI API 키 필요.',
  openai: 'OpenAI 호환 API 키 필요.',
};

function availabilityOf(credential: Credential): Record<AiOperation, string> {
  const decide = !decides(credential)
    ? '판단 모델 API가 없는 연결.'
    : credential.provider === 'openai' && !credential.baseUrl
      ? 'OpenAI 호환 URL 필요.'
      : credential.key
        ? ''
        : KEY_NEEDED[credential.provider];
  const embed = !embeds(credential)
    ? '임베딩 API가 없는 연결.'
    : credential.provider === 'openai'
      ? credential.baseUrl
        ? ''
        : 'OpenAI 호환 URL 필요.'
      : credential.key
        ? ''
        : KEY_NEEDED[credential.provider];
  return { generate: missingCredential(credential, credential.provider), decide, embed };
}

/** A credential as other plugins see it. */
export function connectionOf(
  credential: Credential,
  customModels: ReadonlyArray<CustomModel> = [],
): AiConnection {
  const { provider } = credential;
  return Object.freeze({
    id: credential.id,
    name: credentialLabel(credential),
    provider,
    supports: Object.freeze(
      OPERATIONS.filter(
        (operation) =>
          operation === 'generate' ||
          (operation === 'decide' ? decides(credential) : embeds(credential)),
      ),
    ),
    availability: Object.freeze(availabilityOf(credential)),
    models: providerModels(
      provider,
      credential.provider === 'antigravity' ? credential : undefined,
      customModels,
    ),
    defaultModel: defaultModel(provider),
  });
}

/** What an automatic choice says when there is no connection to take. */
export function noneFor(operation: AiOperation, providers: ReadonlyArray<Provider> = []): string {
  if (providers.length) {
    return `${providers.map(providerLabel).join(' 또는 ')} 연결 없음. ${SETTINGS_PLACE}에서 추가할 것.`;
  }
  if (operation === 'decide') {
    return `판단 모델 API가 있는 연결(Gemini API Key, OpenAI API, OpenAI 호환, OpenRouter) 없음. ${SETTINGS_PLACE}에서 추가할 것.`;
  }
  if (operation === 'embed') {
    return `임베딩 API가 있는 연결(Gemini API Key, OpenAI API, OpenAI 호환) 없음. ${SETTINGS_PLACE}에서 추가할 것.`;
  }
  return `AI 연결 없음. ${SETTINGS_PLACE}에서 추가할 것.`;
}

/** The connection among `connections` that `choice` stands for when asked for `operation`, or why there is none. */
export function resolveConnection(
  connections: ReadonlyArray<AiConnection>,
  operation: AiOperation,
  choice: AiChoice,
): AiResolution {
  if (choice.kind === 'unselected') {
    return { ok: false, code: 'unselected', reason: '연결을 아직 고르지 않음.' };
  }
  let connection: AiConnection | undefined;
  if (choice.kind === 'automatic') {
    connection = connections.find(
      (each) =>
        (!choice.provider || each.provider === choice.provider) &&
        each.supports.includes(operation),
    );
    if (!connection) {
      return {
        ok: false,
        code: 'no-connections',
        reason: noneFor(operation, choice.provider && [choice.provider]),
      };
    }
  } else {
    connection = connections.find((each) => each.id === choice.id);
    if (!connection) {
      return { ok: false, code: 'missing-connection', reason: '고른 연결이 삭제됨. 다시 고를 것.' };
    }
    if (choice.provider && connection.provider !== choice.provider) {
      return {
        ok: false,
        code: 'missing-connection',
        reason: `고른 연결이 ${providerLabel(choice.provider)} 연결이 아님. 다시 고를 것.`,
      };
    }
  }
  const reason = connection.availability[operation];
  if (!reason) {
    return { ok: true, connection };
  }
  return {
    ok: false,
    code: connection.supports.includes(operation) ? 'incomplete' : 'unsupported-operation',
    reason,
    connection,
  };
}

/** Connections under their providers' names, for a choice among them. A plugin that offers it takes the provider to call from the one chosen. */
export function connectionGroups(connections: ReadonlyArray<AiConnection>): Array<OptionGroup> {
  return PROVIDER_OPTIONS.map(([label, provider]): OptionGroup => [
    label,
    connections
      .filter((connection) => connection.provider === provider)
      .map((connection) => [connection.name, connection.id]),
  ]).filter(([, options]) => options.length);
}

/**
 * Whose models to describe: those of the connection with the ID, which for a sign-in are the ones
 * its account can call, or a provider's while no connection is chosen. A connection that is gone
 * has none.
 */
export type AiModelsOf = { connection: string } | { provider: Provider };

/** The models to offer for an operation, in the order a picker shows them. */
export function modelsOf(
  connections: ReadonlyArray<AiConnection>,
  customModels: ReadonlyArray<CustomModel>,
  operation: AiOperation,
  of: AiModelsOf,
): Array<AiModel> {
  if ('provider' in of) {
    return modelDescriptors(operation, of.provider, customModels);
  }
  const connection = connections.find((each) => each.id === of.connection);
  return connection
    ? modelDescriptors(operation, connection.provider, customModels, connection.models)
    : [];
}

/** One model by its name, listed or typed, or undefined for a connection that is gone. */
export function modelOf(
  connections: ReadonlyArray<AiConnection>,
  customModels: ReadonlyArray<CustomModel>,
  operation: AiOperation,
  of: AiModelsOf,
  id: string,
): AiModel | undefined {
  if ('provider' in of) {
    return describeModel(operation, of.provider, id, customModels);
  }
  const connection = connections.find((each) => each.id === of.connection);
  return (
    connection && describeModel(operation, connection.provider, id, customModels, connection.models)
  );
}

/** The model of an operation a connection is asked when a call names none, or '' where there is no such model. */
export function defaultModelOf(
  operation: AiOperation,
  connection: Pick<AiConnection, 'provider' | 'defaultModel'>,
): string {
  if (operation === 'generate') {
    return connection.defaultModel;
  }
  const decisions = operation === 'decide' ? decisionProviderOf(connection.provider) : null;
  return decisions ? defaultDecisionModel(decisions) : '';
}

/**
 * The model to store once the connection with the ID is chosen: `model` when the connection can be
 * asked for it, and otherwise the connection's default, or its first model when it lacks that too.
 * A model gives way when the provider lists it and the connection's account cannot call it, as
 * between two sign-ins. A name the connection does not list is taken as typed and stays, unless it
 * was chosen under another provider (`from`), whose model it then is. An empty model, and any model
 * for a connection that is gone, stay as they are.
 */
export function offeredModel(
  connections: ReadonlyArray<AiConnection>,
  customModels: ReadonlyArray<CustomModel>,
  operation: AiOperation,
  id: string,
  model: string,
  from?: Provider,
): string {
  const connection = connections.find((each) => each.id === id);
  if (!connection || !model) {
    return model;
  }
  const described = modelOf(connections, customModels, operation, { connection: id }, model);
  if (described?.available && (described.listed || !from || from === connection.provider)) {
    return model;
  }
  const offered = modelsOf(connections, customModels, operation, { connection: id });
  const preferred = defaultModelOf(operation, connection);
  // A connection that lists nothing takes a typed name, and another provider's model is not one.
  if (!offered.length) {
    return from && from !== connection.provider ? '' : model;
  }
  return (offered.find((each) => each.id === preferred) ?? offered[0]).id;
}

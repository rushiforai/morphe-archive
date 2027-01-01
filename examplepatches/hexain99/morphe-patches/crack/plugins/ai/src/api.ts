// What the ai plugin offers the plugins that call a model, and the only file of the ai plugin they
// import. A plugin gets the API with getAi() in its init stage, which runs the ai plugin's own init
// first when that has not run yet. Everything else here is a type or a plain constant, so importing
// this file adds no provider's code to a plugin's script.
import type { OptionGroup } from '../../lib/kit.tsx';
import type { Agent, AgentTranscript } from './agent.ts';
import type {
  AiChoice,
  AiConnection,
  AiModelsOf,
  AiOperation,
  AiResolution,
  connectionGroups,
} from './connections.ts';
import type { isProvider, Provider } from './credentials.ts';
import type { Decide, decisionModels, decisionProviderOf, defaultDecisionModel } from './decide.ts';
import type { Embed } from './embed.ts';
import type { RegisterFeatures } from './features.ts';
import type { Generate } from './generate.ts';
import type { AiModel, defaultModel } from './models.ts';
import type { AiPicker } from './picker.tsx';
import type { effectiveReasoning } from './reasoning.ts';

export type {
  Agent,
  AgentOptions,
  AgentRun,
  AgentTool,
  AgentTranscript,
  TranscriptEntry,
} from './agent.ts';
export type {
  AiChoice,
  AiConnection,
  AiModelsOf,
  AiOperation,
  AiResolution,
  AiResolutionCode,
} from './connections.ts';
export type { Provider } from './credentials.ts';
export type { Decide, DecideOptions, DecisionProvider, NoulQuestion } from './decide.ts';
export type { Embed, EmbedOptions } from './embed.ts';
export type { AiFeature, AiFeatureRef, AiPluginRef, RegisterFeatures } from './features.ts';
export type { Generate, GenerateOptions, Usage } from './generate.ts';
export type { AiModel, CustomModel } from './models.ts';
export type {
  AiConnectionRowProps,
  AiInherited,
  AiModelPickerProps,
  AiModelRowProps,
  AiPicker,
  AiReasoningRowProps,
  AiPickerChoice,
  AiSelection,
} from './picker.tsx';
export type { AiBudget, AiReasoning } from './reasoning.ts';
export type {
  AiDecision,
  AiEmbedding,
  AiError,
  AiErrorCode,
  AiGeneration,
  AiResult,
} from './result.ts';
export { SETTINGS_PLACE, SETTINGS_TITLE } from './place.ts';

/**
 * The ai plugin's helpers: its model lists (including user-defined custom models) and how it
 * lists connections for a picker. Other plugins call these instead of importing them, so their
 * scripts do not carry their own copies of the model catalog and of Antigravity's library.
 */
export interface AiHelpers {
  /** The writing models of a provider, whichever connection calls it. A connection's own are its `models`. */
  providerModels: (provider: Provider) => Array<OptionGroup>;
  providerModelIds: (provider: Provider) => Array<string>;
  defaultModel: typeof defaultModel;
  /**
   * The value among a model's own that a call with a stored reasoning value acts as, for a settings
   * screen to show what a call does with a value the model does not take.
   */
  reasoningOf: typeof effectiveReasoning;
  isProvider: typeof isProvider;
  /** Connections under their providers' names, as the groups a picker shows. */
  connectionGroups: typeof connectionGroups;
  /** The Decisions API a credential's provider has, or null when it has none. */
  decisionProviderOf: typeof decisionProviderOf;
  /** The decision model a Decisions API is asked when a call names none. */
  defaultDecisionModel: typeof defaultDecisionModel;
  /** The decision models a Decisions API offers, as the groups a picker shows. */
  decisionModels: typeof decisionModels;
}

export interface Ai extends AiHelpers, AiPicker {
  /** Resolves once the stored connections and custom models are loaded, also when none are stored. Until then there are none. */
  ready: Promise<void>;
  /**
   * The connections as they are now, in the order the user has them, or only those whose provider
   * has an API for `operation`, for a plugin to offer the user the choice among them. A connection
   * holds no key, token, or URL. The user adds and edits them in this plugin's own settings. Do not
   * keep the list: ask again after `onChange` calls back.
   */
  connections: (operation?: AiOperation) => ReadonlyArray<AiConnection>;
  /**
   * The connection a stored choice stands for when asked for `operation`, or why there is none, for
   * the user to read. A choice of a connection that is gone stands for none.
   */
  resolve: (operation: AiOperation, choice: AiChoice) => AiResolution;
  /**
   * The models to offer for `operation`, in the order a picker shows them: those of a connection,
   * which for a sign-in are the ones its account can call, or a provider's while no connection is
   * chosen. Each says what to show and which reasoning values a call may name. Empty where the model
   * is a typed name, and for a connection that is gone.
   */
  models: (operation: AiOperation, of: AiModelsOf) => ReadonlyArray<AiModel>;
  /**
   * One model by its name: the listed one, or a name the user typed, with what every model of the
   * provider takes. `available` is false for a model the provider lists and the connection's account
   * cannot call. Undefined for a connection that is gone.
   */
  describeModel: (operation: AiOperation, of: AiModelsOf, id: string) => AiModel | undefined;
  /**
   * The model to store once the user chooses the connection with the ID: `model` when the connection
   * can be asked for it, and otherwise the connection's default, or its first model when its account
   * lacks that too. A name the connection does not list is a typed one and stays, unless `from` says
   * it was chosen under another provider, or null, under one that cannot be told while names are not
   * typed. `AiModelPicker` asks this itself; a plugin that keeps
   * several models on one connection asks it for each when `AiConnectionRow` reports a choice.
   */
  offeredModel: (
    operation: AiOperation,
    connection: string,
    model: string,
    from?: Provider | null,
  ) => string;
  /**
   * Calls back after the connections or the custom models change, and when stored ones have loaded.
   * Nothing is stored on a new install, so wait for `ready` to learn that loading is over. Returns
   * the undo, which a plugin calls in its cleanup.
   */
  onChange: (listener: () => void) => () => void;
  /**
   * Tells the plugin which features of the calling plugin ask a connection, for its settings screen
   * to list them under the connections they use and to name them before the user removes one.
   * `features` is asked each time the list is shown, so it describes the settings as they are then.
   * Returns the undo, which a plugin calls in its cleanup, so a plugin that stopped is not listed.
   * A call names its feature as its `feature`, which the session's usage counts its answers under.
   */
  registerFeatures: RegisterFeatures;
  /**
   * Asks a model of the connection whose ID the call names as its `credential` for a text. One that
   * is gone is not replaced. Like `decide` and `embed` it resolves to an `AiResult` and never
   * rejects: a failure has a code to branch on and a message for the user, and either way `usage`
   * lists every answer the provider billed.
   */
  generate: Generate;
  /**
   * Lets a model of the connection whose ID the call names call the caller's tools until it is done.
   * Resolves to an `AiResult` as `generate` does.
   */
  agent: Agent;
  /**
   * The transcripts of the newest tool runs since the app started, oldest first, those of every
   * plugin, and those that failed or still go on included. Kept in memory only.
   */
  transcripts: () => ReadonlyArray<AgentTranscript>;
  /** Asks the decision model of the connection whose ID the call names. */
  decide: Decide;
  /** Asks the embedding model of the connection whose ID the call names for the vectors of texts. */
  embed: Embed;
}

const AI_PLUGIN = 'ai';

/**
 * The ai plugin's API as it runs now. Throws an error that says why when the plugin is not in the
 * app, has stopped, or has not started yet.
 */
export function getAi(): Ai {
  const ai = palace.plugins.use<Ai>(AI_PLUGIN);
  if (ai === undefined) {
    const plugin = palace.plugins.list().find((each) => each.id === AI_PLUGIN);
    if (!plugin) {
      throw new Error(`The ${AI_PLUGIN} plugin is not in the app`);
    }
    if (plugin.stopped) {
      throw new Error(`The ${AI_PLUGIN} plugin has stopped`);
    }
    throw new Error(`The ${AI_PLUGIN} plugin has not started: call getAi() in init or later`);
  }
  return ai;
}

/**
 * The ai plugin's helpers, for code with no `Ai` at hand. Asks for the running plugin on every
 * call, so call it in or after init, never when a file loads, and do not keep what it returns: the
 * model lists follow the user's custom models, which a plugin that has stopped no longer has. Throws
 * as getAi() does.
 */
export function aiHelpers(): AiHelpers {
  return getAi();
}

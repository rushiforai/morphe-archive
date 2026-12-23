// Which features use each connection. A plugin that calls a model registers its features: what each
// is called, what it asks a connection for, whom its settings choose now, and what it sends. The
// settings screen lists them under the connections they choose, and names them before the user
// removes a connection. Only running plugins register, so the list says nothing about a plugin
// that is off. A call names the feature it is made for, and usage.ts counts its answers under it.
import { isFunction, isRecord } from '../../lib/util.ts';
import type { AiChoice, AiConnection, AiOperation, AiResolution } from './connections.ts';
import { resolveConnection } from './connections.ts';
import { isProvider } from './credentials.ts';

/** The plugin that registers features: its Palace ID, and the name its user knows it by. */
export interface AiPluginRef {
  id: string;
  name: string;
}

/** The feature a call is made for: the ID of the plugin that makes it and the ID it registered the feature with. */
export interface AiFeatureRef {
  plugin: string;
  feature: string;
}

/** One feature of a plugin that asks a connection for something, as its settings are now. */
export interface AiFeature {
  /** Unique within the plugin and the same in every version of it. The feature's calls name it. */
  id: string;
  /** What the user knows the feature by. */
  label: string;
  operation: AiOperation;
  /** Whom the settings choose, as the feature's calls resolve it, with what a setting inherits worked out. */
  choice: AiChoice;
  /** What the option reads when the choice is another setting's, such as "the same as the writing connection". */
  inherited?: string;
  /** The model asked, or '' for the connection's default. */
  model?: string;
  /** The kinds of data a call sends, each in a few words for the user, such as "the reply's last lines". */
  sends: ReadonlyArray<string>;
  /** False while the feature's own switch is off: the destination is configured and nothing is sent. Default true. */
  enabled?: boolean;
  /**
   * For a feature that sends only from the chats that turned it on: how many those are, when the
   * plugin can tell. Without it the feature sends wherever it is used.
   */
  chats?: { enabled?: number };
  /**
   * Where the user changes the choice: in words, and what opens that screen when it can open
   * without a chat. A screen that belongs to one chat is named and not opened.
   */
  settings?: { place?: string; open?: () => void };
}

/**
 * Registers a plugin's features, replacing what the plugin registered before. `features` is asked
 * each time the list is shown, so it reads the settings as they are and needs no call after a
 * change. Returns the undo, which the plugin calls in its cleanup.
 */
export type RegisterFeatures = (
  plugin: AiPluginRef,
  features: () => ReadonlyArray<AiFeature>,
) => () => void;

/** A feature with the plugin that registered it. */
export interface RegisteredFeature extends AiFeature {
  plugin: AiPluginRef;
}

/** A feature with the connection its choice stands for now, or why there is none. */
export interface FeatureUse {
  feature: RegisteredFeature;
  resolution: AiResolution;
}

const isOperation = (value: unknown): value is AiOperation =>
  value === 'generate' || value === 'decide' || value === 'embed';
const text = (value: unknown): string => (typeof value === 'string' ? value : '');

function choiceOf(value: unknown): AiChoice | null {
  if (!isRecord(value)) {
    return null;
  }
  const provider = isProvider(value.provider) ? { provider: value.provider } : {};
  if (value.kind === 'unselected') {
    return { kind: 'unselected' };
  }
  if (value.kind === 'automatic') {
    return { kind: 'automatic', ...provider };
  }
  return value.kind === 'explicit' && text(value.id)
    ? { kind: 'explicit', id: text(value.id), ...provider }
    : null;
}

/** What a plugin gave as a feature, with only the members a feature has, or null when it is none. */
function featureOf(plugin: AiPluginRef, value: unknown): RegisteredFeature | null {
  if (!isRecord(value)) {
    return null;
  }
  const choice = choiceOf(value.choice);
  if (!text(value.id) || !isOperation(value.operation) || !choice) {
    return null;
  }
  const chats = isRecord(value.chats)
    ? { chats: typeof value.chats.enabled === 'number' ? { enabled: value.chats.enabled } : {} }
    : {};
  const settings = isRecord(value.settings) ? value.settings : {};
  const open = settings.open;
  return {
    plugin,
    id: text(value.id),
    label: text(value.label) || text(value.id),
    operation: value.operation,
    choice,
    ...(text(value.inherited) ? { inherited: text(value.inherited) } : null),
    model: text(value.model),
    sends: Array.isArray(value.sends)
      ? value.sends.filter((each): each is string => typeof each === 'string' && !!each)
      : [],
    ...(value.enabled === false ? { enabled: false } : null),
    ...chats,
    settings: {
      ...(text(settings.place) ? { place: text(settings.place) } : null),
      ...(isFunction(open) ? { open: () => open() } : null),
    },
  };
}

export interface Features {
  register: RegisterFeatures;
  /** Every registered feature as its plugin describes it now, in the order the plugins registered. */
  all: () => Array<RegisteredFeature>;
}

/** The registrations of one running ai plugin. `warn` is told of a plugin whose features cannot be read. */
export function createFeatures(warn: (message: string) => void): Features {
  const registered = new Map<
    string,
    { plugin: AiPluginRef; features: () => ReadonlyArray<AiFeature> }
  >();

  return {
    register(plugin, features) {
      const id = text((plugin as AiPluginRef | undefined)?.id);
      if (!id || typeof features !== 'function') {
        throw new Error(
          'registerFeatures takes a plugin with an ID and a function that returns its features',
        );
      }
      const entry = { plugin: { id, name: text(plugin.name) || id }, features };
      // Registered again, a plugin moves to the end, as one that started again does.
      registered.delete(id);
      registered.set(id, entry);
      return () => {
        if (registered.get(id) === entry) {
          registered.delete(id);
        }
      };
    },
    all() {
      return [...registered.values()].flatMap(({ plugin, features }) => {
        try {
          const given: unknown = features();
          return Array.isArray(given)
            ? given.flatMap((each: unknown) => featureOf(plugin, each) ?? [])
            : [];
        } catch (error) {
          warn(
            `Cannot read the features of ${plugin.id}: ${error instanceof Error ? error.message : String(error)}`,
          );
          return [];
        }
      });
    },
  };
}

/** Each feature with the connection among `connections` that its choice stands for. */
export function featureUses(
  connections: ReadonlyArray<AiConnection>,
  features: ReadonlyArray<RegisteredFeature>,
): Array<FeatureUse> {
  return features.map((feature) => ({
    feature,
    resolution: resolveConnection(connections, feature.operation, feature.choice),
  }));
}

/**
 * The features the connection with the ID answers or is chosen for now, each with what its choice
 * stands for once that connection is removed: another connection for an automatic choice that has
 * one to move to, and otherwise none.
 */
export function affectedBy(
  connections: ReadonlyArray<AiConnection>,
  features: ReadonlyArray<RegisteredFeature>,
  id: string,
): Array<{ feature: RegisteredFeature; after: AiResolution }> {
  const rest = connections.filter((connection) => connection.id !== id);
  return featureUses(connections, features)
    .filter(({ resolution }) => resolution.connection?.id === id)
    .map(({ feature }) => ({
      feature,
      after: resolveConnection(rest, feature.operation, feature.choice),
    }));
}

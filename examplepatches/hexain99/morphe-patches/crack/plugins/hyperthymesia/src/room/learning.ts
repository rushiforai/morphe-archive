// How rooms learn from their completed turns, and the one of Palace's AI connections and model they
// all ask: stored settings every room shares, kept in memory. No room learns before the player chose
// a connection.
import { readSettings, storeSettings } from './consent.ts';
import type { Orm } from '../../../lib/database.ts';
import { errorMessage } from '../../../lib/util.ts';

/**
 * Whether rooms learn turns as they settle or only when the player asks, how many settled turns an
 * automatic request waits for, and whether a batch is learned with tools.
 */
export interface RoomLearning {
  auto: boolean;
  turns: number;
  agent: boolean;
}

/**
 * The AI connection every room learns with, by its ID, the model's name, '' for the connection's
 * default, and how hard the model thinks, with the thinking tokens for "budget".
 */
export interface LearnModel {
  credential: string;
  model: string;
  reasoning: string;
  reasoningBudget: number;
}

/** What a room learns with. */
export type LearnChoice = RoomLearning & LearnModel;

const CREDENTIAL = 'learn.credential';
const MODEL = 'learn.model';
const REASONING = 'learn.reasoning';
const REASONING_BUDGET = 'learn.reasoning_budget';
const AUTO = 'learn.auto';
const TURNS = 'learn.turns';
const AGENT = 'learn.agent';
const DEFAULTS: RoomLearning = { auto: true, turns: 4, agent: false };
const DEFAULT_REASONING = { reasoning: 'default', reasoningBudget: 2048 };

export interface Learning {
  /** Resolves once the stored settings are in memory. It never rejects: what cannot load counts as never set. */
  loaded: Promise<void>;
  /** What rooms learn with, or undefined before a model was chosen, also while the choices still load. */
  choice(): LearnChoice | undefined;
  /** How every room learns. */
  settings(): RoomLearning;
  /** The model every room learns with, or undefined before one was chosen. */
  model(): LearnModel | undefined;
  /** Stores how every room learns, then puts it in force. Rejects, with it as it was, when it cannot be stored. */
  setSettings(next: Partial<RoomLearning>): Promise<void>;
  /**
   * Stores the model every room learns with, then puts it in force. One given without a reasoning
   * thinks as it does by itself. Rejects, with it as it was, when it cannot be stored.
   */
  setModel(model: Pick<LearnModel, 'credential' | 'model'> & Partial<LearnModel>): Promise<void>;
  /** Calls back when how or with what rooms learn changed, or was loaded. Returns the undo. */
  onChange(listener: () => void): () => void;
}

/** `ready` resolves once the database can be read. */
export function createLearning(
  orm: Orm,
  ready: Promise<void>,
  warn: (message: string) => void,
): Learning {
  let settings = DEFAULTS;
  let chosen: LearnModel | undefined;
  /** What rooms learn with, the same object until it changes. */
  let choice: LearnChoice | undefined;
  const put = (next: { settings?: RoomLearning; chosen?: LearnModel }) => {
    settings = next.settings || settings;
    chosen = next.chosen || chosen;
    choice = chosen && { ...chosen, ...settings };
  };
  const listeners = new Set<() => void>();
  const notify = () => listeners.forEach((listener) => listener());

  const loaded = ready
    .then(() =>
      readSettings(orm, [CREDENTIAL, MODEL, REASONING, REASONING_BUDGET, AUTO, TURNS, AGENT]),
    )
    .then(
      (named) => {
        const number = (name: string, fallback: number) => {
          const value = Number.parseInt(named.get(name) ?? '', 10);
          return Number.isNaN(value) ? fallback : value;
        };
        const credential = named.get(CREDENTIAL);
        put({
          settings: {
            auto: (named.get(AUTO) ?? '1') === '1',
            turns: number(TURNS, DEFAULTS.turns),
            agent: named.get(AGENT) === '1',
          },
          chosen: credential
            ? {
                credential,
                model: named.get(MODEL) || '',
                reasoning: named.get(REASONING) || DEFAULT_REASONING.reasoning,
                reasoningBudget: number(REASONING_BUDGET, DEFAULT_REASONING.reasoningBudget),
              }
            : undefined,
        });
      },
      (error: unknown) =>
        warn(
          `Cannot read how chats learn from their turns, so they learn by default: ${errorMessage(error)}`,
        ),
    )
    .then(notify);

  return {
    loaded,
    choice: () => choice,
    settings: () => settings,
    model: () => chosen,
    async setSettings(next) {
      await loaded;
      const { auto, turns, agent } = next;
      await storeSettings(orm, {
        ...(auto === undefined ? null : { [AUTO]: auto ? '1' : '0' }),
        ...(turns === undefined ? null : { [TURNS]: String(turns) }),
        ...(agent === undefined ? null : { [AGENT]: agent ? '1' : '0' }),
      });
      // Another change may have been stored meanwhile.
      put({ settings: { ...settings, ...next } });
      notify();
    },
    async setModel(model) {
      await loaded;
      const next: LearnModel = { ...DEFAULT_REASONING, ...model };
      await storeSettings(orm, {
        [CREDENTIAL]: next.credential,
        [MODEL]: next.model,
        [REASONING]: next.reasoning,
        [REASONING_BUDGET]: String(next.reasoningBudget),
      });
      put({ chosen: next });
      notify();
    },
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
  };
}

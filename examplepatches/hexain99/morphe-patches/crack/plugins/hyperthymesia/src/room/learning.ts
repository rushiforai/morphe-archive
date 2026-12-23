// Whether rooms may have their completed turns read by a model, how they learn, and the one of
// Palace's AI connections and model every such room asks: stored settings every room shares, kept
// in memory. A room may turn learning on or off for itself; everything else is every room's.
import { createSwitch, readSettings, storeSettings } from './consent.ts';
import type { Orm } from '../../../lib/database.ts';
import { errorMessage } from '../../../lib/util.ts';

/**
 * Whether rooms learn turns as they settle or only when the player asks, how many of the newest
 * turns a run the player asks for leaves out, how many settled turns an automatic request waits for,
 * and whether a batch is learned with tools.
 */
export interface RoomLearning {
  auto: boolean;
  holdBack: number;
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
const HOLD_BACK = 'learn.hold_back';
const AGENT = 'learn.agent';
const DEFAULTS: RoomLearning = { auto: true, holdBack: 0, turns: 4, agent: false };
const DEFAULT_REASONING = { reasoning: 'default', reasoningBudget: 2048 };

export interface Learning {
  /** Resolves once the stored choices are in memory. It never rejects: what cannot load counts as never given. */
  loaded: Promise<void>;
  /** What the room learns with, or undefined when it may not or no model was chosen, also while the choices still load. */
  of(chatId: string): LearnChoice | undefined;
  /** Whether the room learns: its own choice, or else every room's. */
  given(chatId: string): boolean;
  /** Whether every room learns, unless it chose for itself. */
  common(): boolean;
  /** The room's own choice, or undefined when it follows every room's. */
  own(chatId: string): boolean | undefined;
  /** How every room learns. */
  settings(): RoomLearning;
  /** The model every room learns with, or undefined before one was chosen. */
  model(): LearnModel | undefined;
  /** Stores whether every room learns, then puts it in force. Rejects, with it as it was, when it cannot be stored. */
  setCommon(on: boolean): Promise<void>;
  /** Stores the room's own choice, or with null makes it follow every room's. Rejects, with it as it was, when it cannot be stored. */
  setOwn(chatId: string, on: boolean | null): Promise<void>;
  /** Stores how every room learns, then puts it in force. Rejects, with it as it was, when it cannot be stored. */
  setSettings(next: Partial<RoomLearning>): Promise<void>;
  /**
   * Stores the model every room learns with, then puts it in force. One given without a reasoning
   * thinks as it does by itself. Rejects, with it as it was, when it cannot be stored.
   */
  setModel(model: Pick<LearnModel, 'credential' | 'model'> & Partial<LearnModel>): Promise<void>;
  /** Calls back with the room whose own choice changed, and with null when the choices have loaded or every room's changed. */
  onChange(listener: (chatId: string | null) => void): () => void;
}

/** `ready` resolves once the database can be read. */
export function createLearning(
  orm: Orm,
  ready: Promise<void>,
  warn: (message: string) => void,
): Learning {
  const on = createSwitch(orm, ready, warn, 'learn');
  let settings = DEFAULTS;
  let chosen: LearnModel | undefined;
  /** What every room that learns learns with, the same object until it changes. */
  let choice: LearnChoice | undefined;
  const put = (next: { settings?: RoomLearning; chosen?: LearnModel }) => {
    settings = next.settings || settings;
    chosen = next.chosen || chosen;
    choice = chosen && { ...chosen, ...settings };
  };
  const listeners = new Set<(chatId: string | null) => void>();
  const notify = (chatId: string | null) => listeners.forEach((listener) => listener(chatId));

  const read = ready
    .then(() =>
      readSettings(orm, [
        CREDENTIAL,
        MODEL,
        REASONING,
        REASONING_BUDGET,
        AUTO,
        TURNS,
        HOLD_BACK,
        AGENT,
      ]),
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
            holdBack: number(HOLD_BACK, DEFAULTS.holdBack),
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
    );
  const loaded = Promise.all([on.loaded, read]).then(() => {});
  let started = false;
  on.onChange((chatId) => {
    if (started || chatId !== null) {
      notify(chatId);
    }
  });
  void loaded.then(() => {
    started = true;
    notify(null);
  });

  return {
    loaded,
    of: (chatId) => (on.given(chatId) ? choice : undefined),
    given: (chatId) => on.given(chatId),
    common: () => on.common(),
    own: (chatId) => on.own(chatId),
    settings: () => settings,
    model: () => chosen,
    setCommon: (value) => on.setCommon(value),
    setOwn: (chatId, value) => on.setOwn(chatId, value),
    async setSettings(next) {
      await loaded;
      const merged = { ...settings, ...next };
      await storeSettings(orm, {
        [AUTO]: merged.auto ? '1' : '0',
        [TURNS]: String(merged.turns),
        [HOLD_BACK]: String(merged.holdBack),
        [AGENT]: merged.agent ? '1' : '0',
      });
      put({ settings: merged });
      notify(null);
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
      notify(null);
    },
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
  };
}

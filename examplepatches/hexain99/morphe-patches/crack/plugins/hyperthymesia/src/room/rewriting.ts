// Whether a draft is turned into search queries, and the AI connection and model that write them when
// the player chose ones apart from those rooms learn with: stored settings every room shares, kept
// in memory. They load together, so no draft goes to the learning model before the choice is known.
import { readSettings, storeSettings } from './consent.ts';
import type { Switch } from './consent.ts';
import type { LearnModel } from './learning.ts';
import type { Orm } from '../../../lib/database.ts';
import { errorMessage } from '../../../lib/util.ts';

const ON = 'rewrite_queries';
const CREDENTIAL = 'rewrite.credential';
const MODEL = 'rewrite.model';
const REASONING = 'rewrite.reasoning';
const REASONING_BUDGET = 'rewrite.reasoning_budget';

export interface Rewriting extends Switch {
  /** Who writes the queries, or undefined for the model rooms learn with, also while the choice still loads. */
  model(): LearnModel | undefined;
  /** Stores who writes the queries, undefined for the model rooms learn with, then puts it in force. Rejects, with it as it was, when it cannot be stored. */
  setModel(model: LearnModel | undefined): Promise<void>;
}

/** `ready` resolves once the database can be read. */
export function createRewriting(
  orm: Orm,
  ready: Promise<void>,
  warn: (message: string) => void,
): Rewriting {
  let on = false;
  let chosen: LearnModel | undefined;
  const listeners = new Set<() => void>();
  const notify = () => listeners.forEach((listener) => listener());

  const loaded = ready
    .then(() => readSettings(orm, [ON, CREDENTIAL, MODEL, REASONING, REASONING_BUDGET]))
    .then(
      (named) => {
        on = named.get(ON) === '1';
        const credential = named.get(CREDENTIAL);
        chosen = credential
          ? {
              credential,
              model: named.get(MODEL) || '',
              reasoning: named.get(REASONING) || 'default',
              reasoningBudget: Number(named.get(REASONING_BUDGET)),
            }
          : undefined;
      },
      (error: unknown) =>
        warn(
          `Cannot read whether and with which model drafts become search queries, so none does: ${errorMessage(error)}`,
        ),
    )
    .then(notify);

  return {
    loaded,
    on: () => on,
    model: () => chosen,
    async set(next) {
      await loaded;
      await storeSettings(orm, { [ON]: next ? '1' : '0' });
      on = next;
      notify();
    },
    async setModel(model) {
      await loaded;
      await storeSettings(orm, {
        [CREDENTIAL]: model?.credential ?? '',
        [MODEL]: model?.model ?? '',
        [REASONING]: model?.reasoning ?? '',
        [REASONING_BUDGET]: String(model?.reasoningBudget ?? ''),
      });
      chosen = model;
      notify();
    },
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
  };
}

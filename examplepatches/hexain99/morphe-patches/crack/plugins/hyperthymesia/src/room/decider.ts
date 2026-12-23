// The one of Palace's AI connections every room's decision model checks ask, when the player chose
// one apart from the connection rooms learn with, and the decision model they ask when that
// connection offers more than one: stored settings, kept in memory.
import { inArray } from 'drizzle-orm/sql';
import { setting } from '../schema.ts';
import type { Orm } from '../../../lib/database.ts';
import { errorMessage } from '../../../lib/util.ts';

const CREDENTIAL = 'decide.credential';
const MODEL = 'decide.model';

export interface Decider {
  /** Resolves once the stored choices are in memory. It never rejects: what cannot load counts as never chosen. */
  loaded: Promise<void>;
  /** The chosen connection's ID, or '' for the connection a room learns with, also while the choice still loads. */
  credential(): string;
  /** The chosen decision model's name, or '' for the connection's default, also while the choice still loads. */
  model(): string;
  /** Stores the connection, '' for the one a room learns with, then puts it in force. Rejects, with it as it was, when it cannot be stored. */
  set(credential: string): Promise<void>;
  /** Stores the decision model, '' for the connection's default, then puts it in force. Rejects, with it as it was, when it cannot be stored. */
  setModel(model: string): Promise<void>;
  onChange(listener: () => void): () => void;
}

/** `ready` resolves once the database can be read. */
export function createDecider(
  orm: Orm,
  ready: Promise<void>,
  warn: (message: string) => void,
): Decider {
  const chosen = new Map<string, string>();
  const listeners = new Set<() => void>();
  const notify = () => listeners.forEach((listener) => listener());

  const loaded = ready
    .then(() =>
      orm
        .select()
        .from(setting)
        .where(inArray(setting.name, [CREDENTIAL, MODEL])),
    )
    .then(
      (rows) => {
        for (const row of rows) {
          chosen.set(row.name, row.value);
        }
        notify();
      },
      (error: unknown) =>
        warn(
          `Cannot read which AI connection and model check with a decision model, so the learning connection's default does: ${errorMessage(error)}`,
        ),
    );

  async function store(name: string, value: string) {
    await loaded;
    await orm
      .insert(setting)
      .values({ name, value })
      .onConflictDoUpdate({ target: setting.name, set: { value } });
    chosen.set(name, value);
    notify();
  }

  return {
    loaded,
    credential: () => chosen.get(CREDENTIAL) || '',
    model: () => chosen.get(MODEL) || '',
    set: (credential) => store(CREDENTIAL, credential),
    setModel: (model) => store(MODEL, model),
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
  };
}

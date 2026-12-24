// What the player changed in the prompts every room shares: for each, a text of their own in place
// of the plugin's, and instructions added to it. Stored settings, kept in memory. What a prompt
// must say for the code to read the answer is no part of either and is always sent: the template that
// makes each prompt holds it. Nothing here judges what the player wrote.
import { readSettings, storeSettings } from './room/consent.ts';
import type { NoulQuestion } from '../../ai/src/api.ts';
import type { Orm } from '../../lib/database.ts';
import { errorMessage } from '../../lib/util.ts';

/** Learning in both ways, the check of linked reminders, the check of replies, and the note a message's reminders start with. */
export const PROMPTS = ['learn', 'links', 'replies', 'note'] as const;
export type PromptName = (typeof PROMPTS)[number];

export interface PromptEdit {
  /** The player's text in place of the plugin's, or '' for the plugin's. */
  own: string;
  /** What the player added after either, or ''. */
  added: string;
}

export const UNEDITED: PromptEdit = { own: '', added: '' };

/** When a decision model answers yes and when no. */
export type Criteria = NoulQuestion['criteria'];

/** A check's criteria as the one text the player starts from. */
export const criteriaText = (criteria: Criteria): string =>
  `True when: ${criteria.true}\n\nFalse when: ${criteria.false}`;

export interface Prompts {
  /** Resolves once the stored edits are in memory. It never rejects: what cannot load counts as never edited. */
  loaded: Promise<void>;
  /** The player's edit of the prompt, the same object until it changes. */
  of(name: PromptName): PromptEdit;
  /** Stores the edit, then puts it in force. Rejects, with it as it was, when it cannot be stored. */
  set(name: PromptName, edit: PromptEdit): Promise<void>;
  /** Calls back with the prompt that changed, and with null when the edits have loaded. */
  onChange(listener: (name: PromptName | null) => void): () => void;
}

const ownKey = (name: PromptName) => `prompt.${name}.own`;
const addedKey = (name: PromptName) => `prompt.${name}.added`;

/** `ready` resolves once the database can be read. */
export function createPrompts(
  orm: Orm,
  ready: Promise<void>,
  warn: (message: string) => void,
): Prompts {
  const edits = new Map<PromptName, PromptEdit>();
  const listeners = new Set<(name: PromptName | null) => void>();
  const notify = (name: PromptName | null) => listeners.forEach((listener) => listener(name));

  const loaded = ready
    .then(() =>
      readSettings(
        orm,
        PROMPTS.flatMap((name) => [ownKey(name), addedKey(name)]),
      ),
    )
    .then(
      (named) => {
        for (const name of PROMPTS) {
          edits.set(name, {
            own: named.get(ownKey(name)) || '',
            added: named.get(addedKey(name)) || '',
          });
        }
        notify(null);
      },
      (error: unknown) =>
        warn(`Cannot read the player's prompts, so the plugin's are used: ${errorMessage(error)}`),
    );

  return {
    loaded,
    of: (name) => edits.get(name) || UNEDITED,
    async set(name, edit) {
      await loaded;
      await storeSettings(orm, { [ownKey(name)]: edit.own, [addedKey(name)]: edit.added });
      edits.set(name, edit);
      notify(name);
    },
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
  };
}

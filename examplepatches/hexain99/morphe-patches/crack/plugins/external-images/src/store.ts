// What the plugin keeps: each story's setup, which every chat of the story shares, a character
// chat's own, which AI connection drafts templates, and whether galleries prevent spoilers. Setups are read once and kept in memory, so
// a screen shows a chat's setup without waiting. Memory follows the database: a save or a reset that
// fails changes neither.
import type { AiChoice } from '../../ai/src/api.ts';
import type { ScreenChat } from '../../lib/chat-screen.ts';
import type { StoredDocuments } from '../../lib/documents.ts';
import { createSettingsStore } from '../../lib/settings.ts';
import { isRecord } from '../../lib/util.ts';
import { readSetup } from './template.ts';
import type { Setup } from './template.ts';

/**
 * The connection and model that draft templates: '' for the first connection that writes, and for
 * its default model. `reasoning` is how hard the model thinks, with the thinking tokens for "budget".
 * `instructions` is what the user adds to the prompt of every draft.
 */
export interface AiSettings {
  credential: string;
  model: string;
  reasoning: string;
  reasoningBudget: number;
  instructions: string;
}

export const draftChoice = (settings: AiSettings): AiChoice =>
  settings.credential ? { kind: 'explicit', id: settings.credential } : { kind: 'automatic' };

/** What the document `settings` holds. */
interface StoredSettings extends AiSettings {
  preventSpoilers: boolean;
}

function readSettings(stored: unknown): StoredSettings {
  const from = isRecord(stored) ? stored : {};
  return {
    credential: typeof from.credential === 'string' ? from.credential : '',
    model: typeof from.model === 'string' ? from.model : '',
    reasoning: typeof from.reasoning === 'string' ? from.reasoning : 'default',
    reasoningBudget: typeof from.reasoningBudget === 'number' ? from.reasoningBudget : 2048,
    instructions: typeof from.instructions === 'string' ? from.instructions : '',
    preventSpoilers: from.preventSpoilers === true,
  };
}

/** A chat, whose setup is its story's when it has one, or a story. */
export type Room = { chatId: string; storyId?: string } | { chatId?: undefined; storyId: string };

/** A story whose images were opened from its own page. Each visit from the page makes a new one. */
export interface StoryRoom {
  kind: 'episode';
  storyId: string;
  /** Whether the player has a chat of the story. */
  played: boolean;
  isAdult: boolean;
}

/** What the screens show the images of: a chat, opened from its settings, or a story, opened from its page. */
export type GalleryRoom = ScreenChat | StoryRoom;

export interface Store {
  /** The room's saved setup, or null when it has none. Rejects when it cannot be read; the next call reads again. */
  setup(room: Room): Promise<Setup | null>;
  /** The room's saved setup when it has been read or saved since the plugin started. */
  known(room: Room): Setup | null;
  /** Rejects when the setup could not be stored, and the room keeps the one it had. */
  save(room: Room, setup: Setup): Promise<void>;
  /** Rejects when the setup could not be removed, and the room keeps it. */
  clear(room: Room): Promise<void>;
  ai(): AiSettings;
  /** Stores the fields given, and leaves the others as they are stored. */
  setAi(change: Partial<AiSettings>): void;
  /** Whether galleries blur the images the chat has not shown yet. */
  preventSpoilers: () => boolean;
  setPreventSpoilers(on: boolean): void;
  /** Settles once the stored settings have been read, after which `ai` and `preventSpoilers` answer them. */
  settingsLoaded: Promise<void>;
  /** Calls back when `ai` or `preventSpoilers` may answer something else. Returns the unsubscribe. */
  onSettingsChange: (listener: () => void) => () => void;
  /** A draft the AI screen made for the room, handed to the editor once. */
  takeDraft(room: Room): Setup | null;
  offerDraft(room: Room, setup: Setup): void;
}

const nameOf = (room: Room) => (room.storyId ? `story:${room.storyId}` : `room:${room.chatId}`);

export function createStore(documents: StoredDocuments, warn: (message: string) => void): Store {
  const known = new Map<string, Setup | null>();
  const drafts = new Map<string, Setup>();
  const settings = createSettingsStore({ documents, parse: readSettings, report: warn });
  let writing: Promise<unknown> = Promise.resolve();
  /** Runs after the writes before it, whether or not they succeeded. */
  const write = (work: () => Promise<void>): Promise<void> => {
    const done = writing.then(work);
    writing = done.catch(() => {});
    return done;
  };

  return {
    settingsLoaded: settings.settled(),
    onSettingsChange: settings.subscribe,
    async setup(room) {
      const name = nameOf(room);
      if (!known.has(name)) {
        const text = await documents.read(name);
        // A save made while the read ran is newer than what was read.
        if (!known.has(name)) {
          known.set(name, text == null ? null : readSetup(JSON.parse(text)));
        }
      }
      return known.get(name) ?? null;
    },
    known: (room) => known.get(nameOf(room)) ?? null,
    save(room, setup) {
      const name = nameOf(room);
      const text = JSON.stringify(setup);
      return write(async () => {
        await documents.write(name, text);
        known.set(name, setup);
      });
    },
    clear(room) {
      const name = nameOf(room);
      return write(async () => {
        await documents.remove(name);
        known.set(name, null);
        drafts.delete(name);
      });
    },
    ai() {
      const { preventSpoilers: _, ...ai } = settings.get();
      return ai;
    },
    setAi: (change) => settings.change((current) => ({ ...current, ...change })),
    preventSpoilers: () => settings.get().preventSpoilers,
    setPreventSpoilers: (on) => settings.change((current) => ({ ...current, preventSpoilers: on })),
    takeDraft(room) {
      const name = nameOf(room);
      const draft = drafts.get(name) ?? null;
      drafts.delete(name);
      return draft;
    },
    offerDraft: (room, setup) => void drafts.set(nameOf(room), setup),
  };
}

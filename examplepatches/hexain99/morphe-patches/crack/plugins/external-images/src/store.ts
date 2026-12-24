// What the plugin keeps: each story's setup, which every chat of the story shares, a character
// chat's own, which AI connection drafts templates, and whether galleries prevent spoilers. Setups are read once and kept in memory, so
// a screen shows a chat's setup without waiting. Memory follows the database: a save or a reset that
// fails changes neither.
import type { AiChoice } from '../../ai/src/api.ts';
import type { ScreenChat } from '../../lib/chat-screen.ts';
import type { StoredDocuments } from '../../lib/documents.ts';
import { errorMessage, isRecord } from '../../lib/util.ts';
import { readSetup } from './template.ts';
import type { Setup } from './template.ts';

/**
 * The connection and model that draft templates: '' for the first connection that writes, and for
 * its default model. `reasoning` is how hard the model thinks, with the thinking tokens for "budget".
 */
export interface AiSettings {
  credential: string;
  model: string;
  reasoning: string;
  reasoningBudget: number;
}

export const draftChoice = (settings: AiSettings): AiChoice =>
  settings.credential ? { kind: 'explicit', id: settings.credential } : { kind: 'automatic' };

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
  setAi(settings: AiSettings): void;
  /** Whether galleries blur the images the chat has not shown yet. */
  preventSpoilers(): boolean;
  setPreventSpoilers(on: boolean): void;
  /** Settles once the stored settings have been read, after which `ai` and `preventSpoilers` answer them. */
  settingsLoaded: Promise<void>;
  /** A draft the AI screen made for the room, handed to the editor once. */
  takeDraft(room: Room): Setup | null;
  offerDraft(room: Room, setup: Setup): void;
}

const nameOf = (room: Room) => (room.storyId ? `story:${room.storyId}` : `room:${room.chatId}`);

export function createStore(documents: StoredDocuments, warn: (message: string) => void): Store {
  const rooms = new Map<string, Promise<Setup | null>>();
  const known = new Map<string, Setup | null>();
  const drafts = new Map<string, Setup>();
  let ai: AiSettings = { credential: '', model: '', reasoning: 'default', reasoningBudget: 2048 };
  let aiChosen = false;
  let preventSpoilers = false;
  let spoilersChosen = false;
  let writing: Promise<unknown> = Promise.resolve();
  /** Runs after the writes before it, whether or not they succeeded. */
  const write = (work: () => Promise<void>): Promise<void> => {
    const done = writing.then(work);
    writing = done.catch(() => {});
    return done;
  };

  const settingsLoaded = documents
    .read('settings')
    .then((text) => {
      const stored: unknown = text == null ? null : JSON.parse(text);
      if (!isRecord(stored)) {
        return;
      }
      // A choice made while the read ran is newer than what was read.
      if (!aiChosen) {
        ai = {
          credential: typeof stored.credential === 'string' ? stored.credential : '',
          model: typeof stored.model === 'string' ? stored.model : '',
          reasoning: typeof stored.reasoning === 'string' ? stored.reasoning : ai.reasoning,
          reasoningBudget:
            typeof stored.reasoningBudget === 'number'
              ? stored.reasoningBudget
              : ai.reasoningBudget,
        };
      }
      if (!spoilersChosen) {
        preventSpoilers = stored.preventSpoilers === true;
      }
    })
    .catch((error: unknown) => warn(`Cannot read the settings: ${errorMessage(error)}`));

  const saveSettings = () => {
    const text = JSON.stringify({ ...ai, preventSpoilers });
    write(() => documents.write('settings', text)).catch((error: unknown) =>
      warn(`Cannot save the settings: ${errorMessage(error)}`),
    );
  };

  const remember = (name: string, setup: Setup | null) => {
    known.set(name, setup);
    rooms.set(name, Promise.resolve(setup));
  };

  return {
    settingsLoaded,
    setup(room) {
      const name = nameOf(room);
      let reading = rooms.get(name);
      if (!reading) {
        const read: Promise<Setup | null> = documents
          .read(name)
          .then((text) => (text == null ? null : readSetup(JSON.parse(text))))
          .then(
            (setup) => {
              // A save made while the read ran is newer than what was read.
              const saved = known.get(name);
              if (saved !== undefined) {
                return saved;
              }
              known.set(name, setup);
              return setup;
            },
            (error: unknown) => {
              if (rooms.get(name) === read) {
                rooms.delete(name);
              }
              throw error;
            },
          );
        rooms.set(name, (reading = read));
      }
      return reading;
    },
    known: (room) => known.get(nameOf(room)) ?? null,
    save(room, setup) {
      const name = nameOf(room);
      const text = JSON.stringify(setup);
      return write(async () => {
        await documents.write(name, text);
        remember(name, setup);
      });
    },
    clear(room) {
      const name = nameOf(room);
      return write(async () => {
        await documents.remove(name);
        remember(name, null);
        drafts.delete(name);
      });
    },
    ai: () => ai,
    setAi(settings) {
      ai = settings;
      aiChosen = true;
      saveSettings();
    },
    preventSpoilers: () => preventSpoilers,
    setPreventSpoilers(on) {
      preventSpoilers = on;
      spoilersChosen = true;
      saveSettings();
    },
    takeDraft(room) {
      const name = nameOf(room);
      const draft = drafts.get(name) ?? null;
      drafts.delete(name);
      return draft;
    },
    offerDraft: (room, setup) => void drafts.set(nameOf(room), setup),
  };
}

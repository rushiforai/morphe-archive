// What the composer of each chat holds while a message is written: the draft, the entries the
// player picked with `@`, the ones they removed, and the automatic reminders, all of which settle
// into one preview. Everything here is in memory and reads only the room's prepared view and what
// was last read of the chat, so typing waits on nothing. A reminder that already shows stays until
// what is pending for the newer draft says whether it still applies, but no message takes it before
// then. In a room that orders what it finds, a decision model tells which reminders the reply needs
// most when they do not all fit, which it is asked once the draft has rested longer; until it answers,
// and when it cannot, they keep the order recall gave them, also in a message sent meanwhile. Send
// waits only for recall that is still pending for the draft, for at most SEND_WAIT_MS.
import type { Entry, RoomView } from '../store/view.ts';
import type { WeighFound } from './found.ts';
import { mentionAt, withoutMention } from './mention.ts';
import type { Mention } from './mention.ts';
import { LIST_ID, preview, SPEECH_ID } from './preview.ts';
import type { Pick, Preview } from './preview.ts';
import { claim, lastReplies, recall, sameClaim } from './recall.ts';
import type { ChatContext, Recalled, Turn } from './recall.ts';
import type { SemanticMatch as Near } from '../embed/semantic.ts';
import { rewriteInput, strongest } from './rewrite.ts';
import { repliesOf as repliesIn } from './scene.ts';
import { speechFor } from './speech.ts';

/** How long a draft rests before its automatic reminders are worked out again. */
export const SETTLE_MS = 150;
/** How much longer a rested draft waits before the decision model is asked about its reminders. */
export const CHECK_MS = 600;
/** How long Send waits for the draft's pending recall before the message goes out with what shows. */
const SEND_WAIT_MS = 2000;

export interface ComposerState {
  /** The `@` search the cursor is in, with what it found, or null. */
  search: { query: string; results: ReadonlyArray<Entry> } | null;
  /**
   * What shows for the draft, which may hold reminders of an older draft while recall is pending:
   * only `confirm` and `send` give what a message goes with. Null until the room's view is prepared.
   */
  preview: Preview | null;
  /** The stored message the player is picking for while they edit it, or null for a draft. */
  editing: string | null;
}

export interface Composer {
  /** The chat's state, the same object until something changes it. */
  state(chatId: string): ComposerState;
  onChange(listener: () => void): () => void;
  /** The draft or the cursor changed. Automatic reminders follow once the draft has rested. */
  edit(chatId: string, draft: string, cursor: number): void;
  /** Picks an entry of the search the cursor is in. Returns the draft without the search token. */
  pick(chatId: string, entry: Entry): string;
  /** Removes a chip. What it says stays out of automatic recall for this draft. */
  remove(chatId: string, nodeId: string): void;
  /**
   * The player started editing a stored message of theirs, with the entries it was sent with picked
   * as the room holds them now, or stopped (null). While they edit, the message's text is recalled for
   * as a draft is, against the chat as it was before the message; the draft's picks and removals are gone either way.
   */
  editing(
    chatId: string,
    edit: {
      messageId: string;
      picked: ReadonlyArray<{ nodeId: string; title: string }>;
      excluded: ReadonlyArray<string>;
    } | null,
  ): void;
  /**
   * The edit of a stored message is being confirmed. Returns what its text goes with, made as `send`
   * makes it: the picks, and the automatic reminders when they were worked out for this text, with
   * the node IDs of what the player took out. Null while no message is edited or the room's view is not in memory.
   */
  confirm(chatId: string): { messageId: string; preview: Preview; excluded: Array<string> } | null;
  /**
   * Works out what is still pending for the draft without waiting for it to rest: its reminders and its
   * semantic search. Resolves once neither is pending, or after SEND_WAIT_MS.
   */
  recalled(chatId: string): Promise<void>;
  /**
   * The player chose one of Crack's suggested replies, which goes out without passing the draft.
   * Recalls for its text as Send recalls for a draft, at once: by its words, by semantic search, or both,
   * and asks no decision model. Resolves once that is done, or
   * after SEND_WAIT_MS, when `send` of exactly that text goes with what was found by then.
   */
  choose(chatId: string, text: string): Promise<void>;
  /**
   * A message is going out. Returns the preview of exactly that text, made only of what the player
   * was shown: the picks, and the automatic reminders when they were worked out for this text.
   * A suggested reply the player chose goes with what `choose` found for it instead, and leaves the
   * draft as it is. Null while the room's view is not in memory or nothing was drafted in the chat.
   * The picks and removals leave with the message.
   */
  send(chatId: string, message: string): Preview | null;
  /**
   * The preview of a stored message's text with the entries it was sent with picked, as the room
   * holds them now, apart from every draft: what a reroll of the reply to it adds. A picked entry the
   * room no longer holds is stale. `recent` is the chat up to and including that message, and
   * `excluded` the node IDs of the entries the player took out of it, which are not recalled. Null while
   * the room's view is not in memory. In a room that finds by semantic search, the text and the replies
   * are searched that way, and recall only how the characters speak when they cannot be. `repaired` are the node IDs of entries
   * the player asked for from a continuity flag: automatic reminders ahead of what the text recalls.
   * In a room that orders what it finds, the decision model's answer about that text orders them when
   * it is still held, and none is asked for.
   */
  remind(
    chatId: string,
    text: string,
    picked: ReadonlyArray<{ nodeId: string; title: string }>,
    recent: ReadonlyArray<Turn>,
    excluded: ReadonlyArray<string>,
    repaired?: ReadonlyArray<string>,
  ): Promise<Preview | null>;
  /** The message that went out is stored: its picks and removals are done with. */
  delivered(chatId: string): void;
  /** The message that went out was refused: its picks and removals are the draft's again. */
  refused(chatId: string): void;
  /** The room's view or what was read of the chat changed. */
  refresh(chatId: string): void;
  /** The order of the standing list changed: shows what goes now, and asks for an order when the draft's reminders no longer all fit. */
  reorder(chatId: string): void;
  /** A setting recall follows changed: recalls again, and shows nothing recalled under the old one meanwhile. */
  reset(): void;
  /** Drops everything held for the chat. */
  close(chatId: string): void;
}

export interface ComposerDeps {
  /** The room's prepared view, or undefined while it is not in memory. */
  view(chatId: string): RoomView | undefined;
  context(chatId: string): ChatContext;
  /** The note a message's reminders start with. */
  note(): string;
  /** Runs `run` after `ms`. Returns the undo. */
  later(run: () => void, ms: number): () => void;
  /** The standing list in the order its memories get space in a message after `recent`, or null while those messages are not known. */
  standing?(
    chatId: string,
    view: RoomView,
    recent: ReadonlyArray<Turn> | null,
  ): ReadonlyArray<Entry>;
  /** Whether a decision model orders what the room finds when it does not all fit. */
  orders?(chatId: string): boolean;
  weigh?: WeighFound;
  rewriter?(
    chatId: string,
  ): ((input: string, signal: AbortSignal) => Promise<Array<string>>) | undefined;
  /**
   * The entries semantically close to the text, nearest first, worked out on the device after the
   * draft has rested. Null when the room's semantic search is off or a newer text was asked about.
   */
  near?(entries: ReadonlyArray<Entry>, text: string): Promise<ReadonlyArray<Near> | null>;
  /** Asks about a text `near` holds while it rests now. */
  hurry?(): void;
  /** Whether rooms find by semantic search, never by words. */
  semantic?(): boolean;
  /**
   * For each text, the entries close to it, nearest first, without taking the place of the draft
   * `near` asks about. Null when it cannot answer.
   */
  passages?(
    entries: ReadonlyArray<Entry>,
    texts: ReadonlyArray<string>,
  ): Promise<ReadonlyArray<ReadonlyArray<Near>> | null>;
}

/** What goes with a text besides the picks and the standing list. */
interface Found {
  automatic: ReadonlyArray<Recalled>;
  /** How the characters of the scene speak. */
  speech: ReadonlyArray<Recalled>;
}

const NOTHING: Found = { automatic: [], speech: [] };

interface Room extends Found {
  /** The stored message being edited, or null. */
  editing: string | null;
  draft: string;
  cursor: number;
  picks: Array<Pick>;
  /** What the player removed, as the entries read then. */
  excluded: Array<Entry>;
  /** The automatic reminders on screen: `automatic`, with those of an older draft that wait for an answer about this one. */
  shown: Array<Recalled>;
  /** The draft `automatic` was worked out for, or null while it follows an older draft. */
  settled: string | null;
  /** What left with the message that is going out, until Crack stores or refuses it. */
  leaving: { picks: Array<Pick>; excluded: Array<Entry> } | null;
  cancel: (() => void) | null;
  /**
   * What the decision model said of how probably a reply needs each reminder found, by revision, null
   * where it could not say, with the text and the reply before it that it was asked about. It outlives
   * the message, for a reroll of the reply to it.
   */
  weighed: { scene: string; chances: Map<number, number | null> } | null;
  rewritten: {
    input: string;
    queries: Array<string>;
    matches: ReadonlyArray<ReadonlyArray<Near>> | null;
  } | null;
  /** The question about that which waits for the draft to rest or for its answer, with what it is about. */
  weighing: { scene: string; cancel: () => void } | null;
  /** What is semantically close to the draft's words, once worked out for exactly those words, or empty when they could not be encoded. */
  near: { words: string; found: ReadonlyArray<Near> } | null;
  /** The semantic search of the draft's words, while it has not answered. */
  nearing: object | null;
  /** In a room that finds by semantic search, what is close to each of the replies recall searches, or empty when they could not be encoded. */
  heard: { replies: string; found: ReadonlyArray<ReadonlyArray<Near>> } | null;
  /** The semantic search of those replies, while it has not answered. */
  hearing: { replies: string } | null;
  /** The sends waiting for nothing to be pending. */
  waiters: Set<() => void>;
  /** The suggested reply the player chose, with what was recalled for it, until a message goes out. */
  chosen: (Found & { text: string }) | null;
  state: ComposerState;
}

/** What the standing list, and how the characters speak, are among the entries the player removed: they stay out of that message. */
const WHOLE: ReadonlyArray<Entry> = [LIST_ID, SPEECH_ID].map((nodeId) => ({
  revision: 0,
  nodeId,
  kind: 'state',
  title: '',
  body: '',
  source: '',
}));
const idsOf = (entries: ReadonlyArray<Entry>): Array<string> => entries.map((each) => each.nodeId);

const IDLE: ComposerState = { search: null, preview: null, editing: null };

/** The picks of entries by node, at the revision the room holds now, or a stale one when it holds none. */
const picksOf = (
  view: RoomView | undefined,
  picked: ReadonlyArray<{ nodeId: string; title: string }>,
): Array<Pick> =>
  picked.map(({ nodeId, title }) => ({
    nodeId,
    title,
    revision: view?.entries.find((entry) => entry.nodeId === nodeId)?.revision ?? -1,
  }));

const asDrafted = (message: string): string =>
  message.replace(/\(shortcut:[A-Za-z0-9_-]+:([^)]+)\)/g, '/$1');

/** Which entries automatic recall leaves out: the picks, and whatever says what a pick or a removed entry says. */
function skipping(
  view: RoomView,
  picks: ReadonlyArray<Pick>,
  excluded: ReadonlyArray<Entry>,
): (entry: Entry) => boolean {
  const picked = view.entries.filter((entry) =>
    picks.some((pick) => pick.revision === entry.revision),
  );
  return (entry) =>
    picks.some((pick) => pick.nodeId === entry.nodeId) ||
    [...picked, ...excluded].some((other) => sameClaim(other, entry));
}

export function createComposer(deps: ComposerDeps): Composer {
  const rooms = new Map<string, Room>();
  const listeners = new Set<() => void>();

  function room(chatId: string): Room {
    let held = rooms.get(chatId);
    if (!held) {
      held = {
        editing: null,
        draft: '',
        cursor: 0,
        picks: [],
        excluded: [],
        ...NOTHING,
        shown: [],
        settled: null,
        leaving: null,
        cancel: null,
        weighed: null,
        rewritten: null,
        weighing: null,
        near: null,
        nearing: null,
        heard: null,
        hearing: null,
        waiters: new Set(),
        chosen: null,
        state: IDLE,
      };
      rooms.set(chatId, held);
    }
    return held;
  }

  /** The preview of a text that goes out after `recent`, with the standing list in its order there. */
  const made = (
    chatId: string,
    view: RoomView,
    recent: ReadonlyArray<Turn> | null,
    text: string,
    picks: ReadonlyArray<Pick>,
    { automatic, speech }: Found,
    excluded: ReadonlyArray<string>,
  ): Preview => {
    const ordered = { ...view, standing: deps.standing?.(chatId, view, recent) ?? view.standing };
    const note = deps.note();
    const of = (replyHolds: boolean) =>
      preview(ordered, text, picks, automatic, speech, note, excluded, replyHolds);
    return { ...of(true), inMessage: () => of(false) };
  };

  /** How the characters of the scene speak that the text goes out in. */
  const spoken = (
    view: RoomView,
    text: string,
    { recent, persona }: ChatContext,
    skip: (entry: Entry) => boolean,
  ): Array<Recalled> =>
    speechFor(view, text, lastReplies(recent), persona).filter(({ entry }) => !skip(entry));

  const mention = (held: Room): Mention | null => mentionAt(held.draft, held.cursor);

  /** Works out the room's state from what it holds and tells the listeners. */
  function publish(chatId: string, held: Room): void {
    const view = deps.view(chatId);
    const found = mention(held);
    held.state = {
      search: view && found ? { query: found.query, results: view.find(found.query) } : null,
      preview: view
        ? made(
            chatId,
            view,
            contextOf(chatId, held).recent,
            held.draft,
            held.picks,
            held.draft.trim() ? { automatic: held.shown, speech: held.speech } : NOTHING,
            idsOf(held.excluded),
          )
        : null,
      editing: held.editing,
    };
    listeners.forEach((listener) => listener());
    wake(held);
  }

  /** Lets the sends that wait go once nothing is pending for the draft. */
  function wake(held: Room): void {
    if (!held.cancel && !held.nearing && !held.hearing) {
      held.waiters.forEach((done) => done());
    }
  }

  /** What the draft is recalled against: the chat, and for a message being edited, the chat before that message, or nothing of it when the messages read do not hold it. */
  function contextOf(chatId: string, held: Room): ChatContext {
    const context = deps.context(chatId);
    if (held.editing === null) {
      return context;
    }
    const at = context.recent ? context.recent.findIndex((turn) => turn.id === held.editing) : -1;
    return {
      ...context,
      recent: at < 0 ? null : (context.recent?.slice(0, at) ?? null),
    };
  }

  /**
   * The reminders on screen while the draft's are worked out: `held.automatic`, and those that
   * already show and wait for an answer. While the draft's words are searched, everything that shows
   * waits, and after that, a reminder of a reply waits for the replies' search. What was recalled by
   * words does not wait for semantic search.
   */
  function showing(held: Room, view: RoomView, words: string): Array<Recalled> {
    const semantic = deps.semantic?.() === true;
    const skip = skipping(view, held.picks, held.excluded);
    const waiting = held.shown.filter(
      ({ entry, why }) =>
        view.entries.some((each) => each.revision === entry.revision) &&
        !skip(entry) &&
        !(semantic && (why.by === 'words' || (why.by === 'reply' && why.words.length))),
    );
    if (semantic && held.nearing && held.near?.words !== words) {
      return waiting;
    }
    const replied = held.hearing
      ? waiting.filter(
          ({ entry, why }) =>
            why.by === 'reply' &&
            !held.automatic.some((each) => each.entry.revision === entry.revision),
        )
      : [];
    return held.automatic.concat(replied);
  }

  function stopWeighing(held: Room): void {
    held.weighing?.cancel();
    held.weighing = null;
  }

  /** What an order belongs to: the text, and the reply it goes out after. */
  const sceneOf = (recent: ReadonlyArray<Turn> | null, text: string): string =>
    JSON.stringify([text.trim(), repliesIn(recent ?? [])[0]]);

  /** What was found with what the reply needs most first, or in the order it was found while the decision model has not answered for all of it. */
  function ordered(
    held: Room | undefined,
    scene: string,
    found: ReadonlyArray<Recalled>,
  ): ReadonlyArray<Recalled> {
    const chances = held?.weighed?.scene === scene ? held.weighed.chances : null;
    const chance = ({ entry }: Recalled) => chances?.get(entry.revision) ?? null;
    return found.some((each) => chance(each) === null)
      ? found
      : [...found].sort((a, b) => (chance(b) ?? 0) - (chance(a) ?? 0));
  }

  /**
   * The entries the decision model is to be asked about to order what was found for the text: those it
   * was not asked about, or none when the room does not order or all that was found fits.
   */
  function unweighed(
    chatId: string,
    held: Room,
    view: RoomView,
    scene: string,
    text: string,
    recent: ReadonlyArray<Turn> | null,
    picks: ReadonlyArray<Pick>,
    found: ReadonlyArray<Recalled>,
  ): Array<Entry> {
    if (!deps.weigh || deps.orders?.(chatId) !== true || !text.trim()) {
      return [];
    }
    const { chips, problem } = preview(
      view,
      text,
      picks,
      found,
      [],
      deps.note(),
      [LIST_ID, ...idsOf(held.excluded)],
      true,
    );
    const going = new Set(
      chips.flatMap((chip) => (chip.status === 'in' ? [claim({ body: chip.statement })] : [])),
    );
    if (problem || found.every(({ entry }) => going.has(claim(entry)))) {
      return [];
    }
    const asked = held.weighed?.scene === scene ? held.weighed.chances : null;
    return found.flatMap(({ entry }) => (asked?.has(entry.revision) ? [] : [entry]));
  }

  /** Asks the decision model which of the draft's reminders the reply needs most, once all of them are found and the draft has rested longer. */
  function weigh(
    chatId: string,
    held: Room,
    view: RoomView,
    words: string,
    recent: ReadonlyArray<Turn> | null,
    found: ReadonlyArray<Recalled>,
  ): void {
    const rewrite =
      deps.semantic?.() && deps.passages && words.trim() && view.entries.length
        ? deps.rewriter?.(chatId)
        : undefined;
    const scene = rewrite ? rewriteInput(recent, words) : sceneOf(recent, words);
    if (held.weighing?.scene !== scene) {
      stopWeighing(held);
    }
    if (held.nearing || held.hearing) {
      return;
    }
    const cached = held.rewritten?.input === scene ? held.rewritten : null;
    const asked = rewrite
      ? []
      : unweighed(chatId, held, view, scene, words, recent, held.picks, found);
    const ask = deps.weigh;
    if (
      rewrite ? cached?.matches || held.near?.words !== words || !recent : !ask || !asked.length
    ) {
      return stopWeighing(held);
    }
    if (held.weighing) {
      return;
    }
    const controller = new AbortController();
    const stop = deps.later(() => {
      if (rewrite) {
        if (!deps.rewriter?.(chatId) || wordsOf(held) !== words) {
          return stopWeighing(held);
        }
        const { signal } = controller;
        const search = async () => {
          const queries =
            cached?.queries ??
            (await rewrite(scene, signal).catch(() => [])).filter((q) => q !== words.trim());
          if (signal.aborted) {
            return;
          }
          held.rewritten = { input: scene, queries, matches: null };
          const matches = queries.length
            ? await deps.passages?.(view.entries, queries).catch(() => null)
            : [];
          if (controller.signal.aborted) {
            return;
          }
          held.rewritten = { input: scene, queries, matches: matches ?? [] };
          held.weighing = null;
          work(chatId, held);
        };
        void search();
        return;
      }
      void ask?.(chatId, recent ?? [], words, asked, controller.signal).then((chances) => {
        if (controller.signal.aborted) {
          return;
        }
        held.weighing = null;
        if (held.weighed?.scene !== scene) {
          held.weighed = { scene, chances: new Map() };
        }
        for (const { revision } of asked) {
          held.weighed.chances.set(revision, chances?.get(revision) ?? null);
        }
        work(chatId, held);
      });
    }, CHECK_MS);
    held.weighing = {
      scene,
      cancel() {
        stop();
        controller.abort();
      },
    };
  }

  /** The draft's words: the draft less its search token. */
  function wordsOf(held: Room): string {
    const found = mention(held);
    return found ? withoutMention(held.draft, found) : held.draft;
  }

  /** What is close to each of the replies, as the draft's model works it out, a cloud model included. Asks once for them all and works the draft out again when it answers. */
  function hear(
    chatId: string,
    held: Room,
    view: RoomView,
    texts: ReadonlyArray<string>,
  ): ReadonlyArray<ReadonlyArray<Near>> {
    if (!texts.length || !deps.passages) {
      return [];
    }
    const replies = JSON.stringify(texts);
    if (held.heard?.replies === replies) {
      return held.heard.found;
    }
    if (held.hearing?.replies === replies) {
      return [];
    }
    const hearing = { replies };
    held.hearing = hearing;
    void deps.passages(view.entries, texts).then((found) => {
      if (held.hearing !== hearing) {
        return;
      }
      held.hearing = null;
      held.heard = { replies, found: found ?? [] };
      if (rooms.get(chatId) === held) {
        work(chatId, held);
      }
    });
    return [];
  }

  /**
   * Works out the automatic reminders of the draft as it is now, with what is known to be semantically
   * close to it. A room that finds by semantic search recalls nothing by words, also while the draft's
   * words wait for it or cannot be encoded. How the characters speak waits for none.
   */
  function work(chatId: string, held: Room): void {
    const view = deps.view(chatId);
    if (view) {
      const words = wordsOf(held);
      const context = contextOf(chatId, held);
      const replies = lastReplies(context.recent);
      const semantic = deps.semantic?.()
        ? {
            near: strongest(
              held.near?.words === words ? held.near.found : [],
              held.rewritten && held.rewritten.input === rewriteInput(context.recent, words)
                ? (held.rewritten.matches ?? [])
                : [],
            ),
            replies: hear(chatId, held, view, replies),
          }
        : undefined;
      const skip = skipping(view, held.picks, held.excluded);
      const found = recall(view, words, context, skip, replies, semantic);
      weigh(chatId, held, view, words, context.recent, found);
      held.automatic = [...ordered(held, sceneOf(context.recent, words), found)];
      held.speech = spoken(view, words, context, skip);
      held.shown = showing(held, view, words);
      held.settled = held.draft;
    } else {
      stopWeighing(held);
      Object.assign(held, NOTHING);
      held.shown = [];
      held.settled = null;
    }
    publish(chatId, held);
  }

  /** Works out the reminders now, and again when the draft was compared by semantic search. */
  function settle(chatId: string, held: Room): void {
    held.cancel?.();
    held.cancel = null;
    // What was taken out of a stored message stays out of it, whatever its edit holds meanwhile.
    if (!held.draft.trim() && held.editing === null) {
      held.excluded = [];
    }
    const view = deps.view(chatId);
    const words = wordsOf(held);
    const nearing = view && deps.near && words.trim() ? {} : null;
    held.nearing = nearing;
    work(chatId, held);
    if (!view || !deps.near || !nearing) {
      return;
    }
    const answered = (found: ReadonlyArray<Near> | null) => {
      if (held.nearing !== nearing) {
        return;
      }
      held.nearing = null;
      if (rooms.get(chatId) !== held) {
        return wake(held);
      }
      // A draft that moved on meanwhile gets its own answer: after it rests, or now when only the cursor moved.
      if (wordsOf(held) !== words) {
        return held.cancel ? wake(held) : settle(chatId, held);
      }
      const before = held.near;
      held.near = found ? { words, found } : null;
      const waited = held.shown.some((each) => !held.automatic.includes(each));
      if (found || before || waited || deps.orders?.(chatId)) {
        work(chatId, held);
      } else {
        wake(held);
      }
    };
    deps.near(view.entries, words).then(answered, () => answered(null));
  }

  /**
   * What a text going out apart from the draft recalls against the chat, before any decision model
   * is asked. In a room that finds by semantic search, the text and the replies are searched that way
   * only, and recall nothing when they cannot be.
   */
  async function recallApart(
    chatId: string,
    view: RoomView,
    drafted: string,
    context: ChatContext,
    skip: (entry: Entry) => boolean,
  ): Promise<Array<Recalled>> {
    const replies = lastReplies(context.recent);
    const close = async (texts: ReadonlyArray<string>) =>
      (texts.length && (await deps.passages?.(view.entries, texts))) || [];
    const cached = rooms.get(chatId)?.rewritten;
    const rewritten =
      cached && cached.input === rewriteInput(context.recent, drafted) ? cached : null;
    const semantic = deps.semantic?.()
      ? {
          near: strongest(
            (await close(drafted.trim() ? [drafted] : []))[0] ?? [],
            rewritten?.matches ?? (rewritten ? await close(rewritten.queries) : []),
          ),
          replies: await close(replies),
        }
      : undefined;
    return recall(view, drafted, context, skip, replies, semantic);
  }

  function refresh(chatId: string): void {
    const held = rooms.get(chatId);
    if (!held) {
      return;
    }
    stopWeighing(held);
    if (held.weighed && [...held.weighed.chances.values()].includes(null)) {
      held.weighed = null;
    }
    held.heard = null;
    if (held.rewritten) {
      held.rewritten.matches = null;
    }
    held.hearing = null;
    settle(chatId, held);
  }

  return {
    state: (chatId) => rooms.get(chatId)?.state || IDLE,

    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },

    edit(chatId, draft, cursor) {
      const held = room(chatId);
      if (held.draft === draft && held.cursor === cursor && held.state !== IDLE) {
        return;
      }
      const rewritten = held.draft !== draft || held.state === IDLE;
      held.draft = draft;
      held.cursor = cursor;
      // Crack empties the input as it sends, so what an emptied draft held stays until the send has read it.
      if (!draft.trim()) {
        held.shown = [];
      }
      if (rewritten) {
        stopWeighing(held);
        held.cancel?.();
        held.cancel = deps.later(() => settle(chatId, held), SETTLE_MS);
      }
      publish(chatId, held);
    },

    pick(chatId, entry) {
      const held = room(chatId);
      const found = mention(held);
      held.picks = held.picks
        .filter((pick) => pick.nodeId !== entry.nodeId)
        .concat({ nodeId: entry.nodeId, revision: entry.revision, title: entry.title });
      if (found) {
        held.draft = withoutMention(held.draft, found);
        held.cursor = found.start;
      }
      settle(chatId, held);
      return held.draft;
    },

    editing(chatId, edit) {
      const held = room(chatId);
      const messageId = edit?.messageId ?? null;
      if (held.editing === messageId) {
        return;
      }
      held.editing = messageId;
      held.shown = [];
      const view = deps.view(chatId);
      held.picks = edit ? picksOf(view, edit.picked) : [];
      held.excluded =
        edit && view
          ? [...WHOLE, ...view.entries].filter((entry) => edit.excluded.includes(entry.nodeId))
          : [];
      settle(chatId, held);
    },

    confirm(chatId) {
      const held = rooms.get(chatId);
      const view = deps.view(chatId);
      if (!held || held.editing === null || !view) {
        return null;
      }
      const settled = held.settled !== null && held.settled.trim() === held.draft.trim();
      return {
        messageId: held.editing,
        preview: made(
          chatId,
          view,
          contextOf(chatId, held).recent,
          held.draft,
          held.picks,
          settled && held.draft.trim() ? held : NOTHING,
          idsOf(held.excluded),
        ),
        excluded: idsOf(held.excluded),
      };
    },

    remove(chatId, nodeId) {
      const held = room(chatId);
      const entry =
        WHOLE.find((each) => each.nodeId === nodeId) ??
        deps.view(chatId)?.entries.find((each) => each.nodeId === nodeId);
      if (entry) {
        held.excluded.push(entry);
      }
      held.picks = held.picks.filter((pick) => pick.nodeId !== nodeId);
      settle(chatId, held);
    },

    recalled(chatId) {
      const held = rooms.get(chatId);
      if (!held) {
        return Promise.resolve();
      }
      return new Promise((resolve) => {
        let stop: (() => void) | null = null;
        const done = () => {
          if (!held.waiters.delete(done)) {
            return;
          }
          stop?.();
          resolve();
        };
        held.waiters.add(done);
        if (held.cancel) {
          settle(chatId, held);
        }
        if (held.nearing) {
          deps.hurry?.();
        }
        wake(held);
        if (held.waiters.has(done)) {
          stop = deps.later(done, SEND_WAIT_MS);
        }
      });
    },

    choose(chatId, text) {
      const held = room(chatId);
      const chosen: Room['chosen'] = { text, ...NOTHING };
      held.chosen = chosen;
      const view = deps.view(chatId);
      if (!view) {
        return Promise.resolve();
      }
      const drafted = asDrafted(text);
      const context = deps.context(chatId);
      const skip = () => false;
      chosen.speech = spoken(view, drafted, context, skip);
      const controller = new AbortController();
      return new Promise((resolve) => {
        const stop = deps.later(() => {
          controller.abort();
          resolve();
        }, SEND_WAIT_MS);
        void (async () => {
          chosen.automatic = await recallApart(chatId, view, drafted, context, skip);
        })()
          .catch(() => {})
          .then(() => {
            stop();
            resolve();
          });
      });
    },

    send(chatId, message) {
      const held = rooms.get(chatId);
      const view = deps.view(chatId);
      if (!held) {
        return null;
      }
      const chosen = held.chosen?.text === message ? held.chosen : null;
      held.chosen = null;
      if (chosen) {
        return view
          ? made(chatId, view, deps.context(chatId).recent, message, [], chosen, [])
          : null;
      }
      const settled = held.settled !== null && held.settled.trim() === asDrafted(message).trim();
      const sending = view
        ? made(
            chatId,
            view,
            deps.context(chatId).recent,
            message,
            held.picks,
            settled ? held : NOTHING,
            idsOf(held.excluded),
          )
        : null;
      held.leaving = { picks: held.picks, excluded: held.excluded };
      held.picks = [];
      held.excluded = [];
      settle(chatId, held);
      return sending;
    },

    async remind(chatId, text, picked, recent, excluded, repaired = []) {
      const view = deps.view(chatId);
      if (!view) {
        return null;
      }
      const picks = picksOf(view, picked);
      const drafted = asDrafted(text);
      const before = recent.slice(0, -1);
      const context = { ...deps.context(chatId), recent: before };
      const skip = skipping(
        view,
        picks,
        view.entries.filter((entry) => excluded.includes(entry.nodeId)),
      );
      const found = await recallApart(chatId, view, drafted, context, skip);
      const asked: Array<Recalled> = view.entries
        .filter((entry) => repaired.includes(entry.nodeId))
        .map((entry) => ({ entry, why: { by: 'repair' } }));
      const recalled = ordered(rooms.get(chatId), sceneOf(before, drafted), found).filter(
        (each) => !repaired.includes(each.entry.nodeId),
      );
      return made(
        chatId,
        view,
        before,
        text,
        picks,
        { automatic: asked.concat(recalled), speech: spoken(view, drafted, context, skip) },
        excluded,
      );
    },

    delivered(chatId) {
      const held = rooms.get(chatId);
      if (held) {
        held.leaving = null;
      }
    },

    refused(chatId) {
      const held = rooms.get(chatId);
      if (!held?.leaving) {
        return;
      }
      held.picks = held.leaving.picks.concat(
        held.picks.filter(
          (pick) => !held.leaving?.picks.some((left) => left.nodeId === pick.nodeId),
        ),
      );
      held.excluded = held.leaving.excluded.concat(held.excluded);
      held.leaving = null;
      settle(chatId, held);
    },

    refresh,

    reorder(chatId) {
      const held = rooms.get(chatId);
      if (held) {
        // A draft that has not rested is worked out once it has.
        (held.cancel ? publish : work)(chatId, held);
      }
    },

    reset() {
      for (const [chatId, held] of rooms) {
        held.shown = [];
        held.weighed = null;
        held.rewritten = null;
        held.near = null;
        refresh(chatId);
      }
    },

    close(chatId) {
      const held = rooms.get(chatId);
      if (!held) {
        return;
      }
      held.cancel?.();
      stopWeighing(held);
      rooms.delete(chatId);
      held.waiters.forEach((done) => done());
      listeners.forEach((listener) => listener());
    },
  };
}

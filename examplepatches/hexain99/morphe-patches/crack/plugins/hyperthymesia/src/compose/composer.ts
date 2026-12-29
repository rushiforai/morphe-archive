// What the composer of each chat holds while a message is written: the draft, the entries the
// player picked with `@`, the ones they removed, and the automatic reminders, all of which settle
// into one preview. Everything here is in memory and reads only the room's prepared view and what
// was last read of the chat, so typing waits on nothing. In a room that checks links, a reminder the
// graph links to the draft shows only once a decision model found the draft is about it, which it
// is asked once the draft has rested longer; until it answers, and when it cannot, none shows. A
// reminder that already shows stays until what is pending for the newer draft says whether it still
// applies, but no message takes it before then. Send waits for what is still pending for the draft,
// asked at once, for at most SEND_WAIT_MS.
import type { Entry, RoomView } from '../store/view.ts';
import { mentionAt, withoutMention } from './mention.ts';
import type { Mention } from './mention.ts';
import { LIST_ID, preview } from './preview.ts';
import type { Pick, Preview } from './preview.ts';
import { chatBefore, lastReply, recall, sameClaim } from './recall.ts';
import type { ChatContext, Near, Recalled, Turn } from './recall.ts';
import type { CheckLinks } from './relevance.ts';

/** How long a draft rests before its automatic reminders are worked out again. */
export const SETTLE_MS = 150;
/** How much longer a rested draft waits before the decision model is asked about its linked reminders. */
export const CHECK_MS = 600;
/** How long Send waits for the draft's pending recall before the message goes out with what shows. */
export const SEND_WAIT_MS = 2000;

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
   * Works out what is still pending for the draft without waiting for it to rest: its reminders, its
   * semantic search, and the decision model's answer. Resolves once nothing is pending, or after
   * SEND_WAIT_MS.
   */
  recalled(chatId: string): Promise<void>;
  /**
   * The player chose one of Crack's suggested replies, which goes out without passing the draft.
   * Recalls for its text as Send recalls for a draft, at once: by its words or by semantic search,
   * with the decision model's answer in a room that checks links. Resolves once that is done, or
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
   * the room's view is not in memory. In a room that finds by semantic search, the text and the reply
   * are searched that way only, and recall nothing when they cannot be. `repaired` are the node IDs of entries
   * the player asked for from a continuity flag: automatic reminders ahead of what the text recalls.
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
  /** A setting recall follows changed: recalls again, and shows nothing recalled under the old one meanwhile. */
  reset(chatId: string | null): void;
  /** Drops everything held for the chat. */
  close(chatId: string): void;
}

export interface ComposerDeps {
  /** The room's prepared view, or undefined while it is not in memory. */
  view(chatId: string): RoomView | undefined;
  context(chatId: string): ChatContext;
  /** The note a message's reminders start with. */
  note(): string;
  /** Whether the reply before a message holds what goes with it, not the message itself. */
  inReply?(): boolean;
  /** Runs `run` after `ms`. Returns the undo. */
  later(run: () => void, ms: number): () => void;
  /** Whether the room's linked reminders wait for the decision model. */
  checks?(chatId: string): boolean;
  /** Whether the room also recalls by the words of the story's last reply. */
  replies?(chatId: string): boolean;
  check?: CheckLinks;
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

interface Room {
  /** The stored message being edited, or null. */
  editing: string | null;
  draft: string;
  cursor: number;
  picks: Array<Pick>;
  /** What the player removed, as the entries read then. */
  excluded: Array<Entry>;
  automatic: Array<Recalled>;
  /** The automatic reminders on screen: `automatic`, with those of an older draft that wait for an answer about this one. */
  shown: Array<Recalled>;
  /** The draft `automatic` was worked out for, or null while it follows an older draft. */
  settled: string | null;
  /** What left with the message that is going out, until Crack stores or refuses it. */
  leaving: { picks: Array<Pick>; excluded: Array<Entry> } | null;
  cancel: (() => void) | null;
  /**
   * What the decision model said of a text's linked reminders: the revisions it was asked about, those
   * the text is about, and whether a question got no answer. It outlives the message, for a reroll of the reply to it.
   */
  judged: { draft: string; asked: Set<number>; relevant: Set<number>; failed: boolean } | null;
  /** The question to the decision model that waits for the draft to rest or for its answer, with the draft it is about. */
  checking: { draft: string; cancel: () => void; hurry: () => void } | null;
  /** What is semantically close to the draft's words, once worked out for exactly those words, or empty when they could not be encoded. */
  near: { words: string; found: ReadonlyArray<Near> } | null;
  /** The semantic search of the draft's words, while it has not answered. */
  nearing: object | null;
  /** In a room that finds by semantic search, what is close to the reply recall searches, or empty when it could not be encoded. */
  heard: { reply: string; found: ReadonlyArray<Near> } | null;
  /** The semantic search of that reply, while it has not answered. */
  hearing: { reply: string } | null;
  /** The sends waiting for nothing to be pending. */
  waiters: Set<() => void>;
  /** The suggested reply the player chose, with what was recalled for it, until a message goes out. */
  chosen: { text: string; automatic: Array<Recalled> } | null;
  state: ComposerState;
}

/** What the standing list is among the entries the player removed: it stays out of that message. */
const LIST: Entry = {
  revision: 0,
  nodeId: LIST_ID,
  kind: 'state',
  title: '',
  body: '',
  source: '',
};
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
  const inReply = (): boolean => deps.inReply?.() === true;

  function room(chatId: string): Room {
    let held = rooms.get(chatId);
    if (!held) {
      held = {
        editing: null,
        draft: '',
        cursor: 0,
        picks: [],
        excluded: [],
        automatic: [],
        shown: [],
        settled: null,
        leaving: null,
        cancel: null,
        judged: null,
        checking: null,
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

  const mention = (held: Room): Mention | null => mentionAt(held.draft, held.cursor);

  /** Works out the room's state from what it holds and tells the listeners. */
  function publish(chatId: string, held: Room): void {
    const view = deps.view(chatId);
    const found = mention(held);
    held.state = {
      search: view && found ? { query: found.query, results: view.find(found.query) } : null,
      preview: view
        ? preview(
            view,
            held.draft,
            held.picks,
            held.draft.trim() ? held.shown : [],
            deps.note(),
            idsOf(held.excluded),
            inReply(),
          )
        : null,
      editing: held.editing,
    };
    listeners.forEach((listener) => listener());
    wake(held);
  }

  /** Lets the sends that wait go once nothing is pending for the draft. */
  function wake(held: Room): void {
    if (!held.cancel && !held.nearing && !held.hearing && !held.checking) {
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
      ...chatBefore(context, held.editing),
      recent: at < 0 ? null : (context.recent?.slice(0, at) ?? null),
    };
  }

  /** The reply recall also searches in the room: the newest of the messages, when the room recalls by it. */
  const replyOf = (chatId: string, recent: ReadonlyArray<Turn> | null): string =>
    deps.replies?.(chatId) ? lastReply(recent) : '';

  const checks = (chatId: string): boolean =>
    deps.check !== undefined && deps.checks?.(chatId) === true;

  /** What the decision model said of the text's linked reminders, when it was asked about that text. */
  const judgedOf = (held: Room | undefined, text: string) =>
    held?.judged?.draft.trim() === text.trim() ? held.judged : null;

  /** The reminders that may show: in a room that checks links, a linked one only once the decision model found the text is about it. */
  function vetted(
    chatId: string,
    found: ReadonlyArray<Recalled>,
    relevant: ReadonlySet<number> | null | undefined,
  ): Array<Recalled> {
    return found.filter(
      (each) =>
        each.why.by !== 'link' || !checks(chatId) || relevant?.has(each.entry.revision) === true,
    );
  }

  /**
   * The reminders on screen while the draft's are worked out: `held.automatic`, and those that
   * already show and wait for an answer. While the draft's words are searched, everything that shows
   * waits. After that, a linked reminder waits for the decision model, and one of the reply for the
   * reply's search. What was recalled by words does not wait for semantic search.
   */
  function showing(
    chatId: string,
    held: Room,
    view: RoomView,
    words: string,
    recalled: ReadonlyArray<Recalled>,
  ): Array<Recalled> {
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
    const waits = (revision: number) => waiting.some((each) => each.entry.revision === revision);
    const judged = checks(chatId) ? judgedOf(held, words) : null;
    const shown = recalled.filter(
      (each) =>
        held.automatic.includes(each) ||
        (!judged?.asked.has(each.entry.revision) && waits(each.entry.revision)),
    );
    const replied = held.hearing
      ? waiting.filter(
          ({ entry, why }) =>
            why.by === 'reply' && !shown.some((each) => each.entry.revision === entry.revision),
        )
      : [];
    return shown.concat(replied);
  }

  function stopChecking(held: Room): void {
    held.checking?.cancel();
    held.checking = null;
  }

  /** Asks the decision model about the draft's linked reminders that it was not asked about, once the draft has rested longer. */
  function check(chatId: string, held: Room, words: string, found: ReadonlyArray<Recalled>): void {
    if (held.checking?.draft !== words) {
      stopChecking(held);
    }
    const judged = judgedOf(held, words);
    const waiting = found.filter(
      (each) => each.why.by === 'link' && !judged?.asked.has(each.entry.revision),
    );
    if (!checks(chatId) || !deps.check || held.checking || !waiting.length) {
      return;
    }
    const ask = deps.check;
    const controller = new AbortController();
    let resting = true;
    const run = () => {
      resting = false;
      stop = () => controller.abort();
      void ask(chatId, words, waiting, controller.signal).then((relevant) => {
        if (controller.signal.aborted) {
          return;
        }
        held.checking = null;
        const answered = judgedOf(held, words) || {
          draft: words,
          asked: new Set<number>(),
          relevant: new Set<number>(),
          failed: false,
        };
        answered.failed ||= !relevant;
        waiting.forEach((each) => answered.asked.add(each.entry.revision));
        relevant?.forEach((revision) => answered.relevant.add(revision));
        held.judged = answered;
        work(chatId, held);
      });
    };
    let stop = held.waiters.size ? () => {} : deps.later(run, CHECK_MS);
    const hurry = () => {
      if (!resting) {
        return;
      }
      stop();
      run();
    };
    held.checking = { draft: words, cancel: () => stop(), hurry };
    if (held.waiters.size) {
      run();
    }
  }

  /** The draft's words: the draft less its search token. */
  function wordsOf(held: Room): string {
    const found = mention(held);
    return found ? withoutMention(held.draft, found) : held.draft;
  }

  /** What is close to the reply, as the draft's model works it out, a cloud model included. Asks once per reply and works the draft out again when it answers. */
  function hear(chatId: string, held: Room, view: RoomView, reply: string): ReadonlyArray<Near> {
    if (!reply.trim() || !deps.passages) {
      return [];
    }
    if (held.heard?.reply === reply) {
      return held.heard.found;
    }
    if (held.hearing?.reply === reply) {
      return [];
    }
    const hearing = { reply };
    held.hearing = hearing;
    void deps.passages(view.entries, [reply]).then((found) => {
      if (held.hearing !== hearing) {
        return;
      }
      held.hearing = null;
      held.heard = { reply, found: found?.[0] ?? [] };
      if (rooms.get(chatId) === held) {
        work(chatId, held);
      }
    });
    return [];
  }

  /**
   * Works out the automatic reminders of the draft as it is now, with what is known to be semantically
   * close to it. A room that finds by semantic search recalls nothing by words, also while the draft's
   * words wait for it or cannot be encoded.
   */
  function work(chatId: string, held: Room): void {
    const view = deps.view(chatId);
    if (view) {
      const words = wordsOf(held);
      const context = contextOf(chatId, held);
      const reply = replyOf(chatId, context.recent);
      const semantic = deps.semantic?.()
        ? {
            near: held.near?.words === words ? held.near.found : [],
            reply: hear(chatId, held, view, reply),
          }
        : undefined;
      const recalled = recall(
        view,
        words,
        context,
        skipping(view, held.picks, held.excluded),
        reply,
        semantic,
      );
      check(chatId, held, words, recalled);
      held.automatic = vetted(chatId, recalled, judgedOf(held, words)?.relevant);
      held.shown = showing(chatId, held, view, words, recalled);
      held.settled = held.draft;
    } else {
      stopChecking(held);
      held.automatic = [];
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
      if (found?.length || before || waited) {
        work(chatId, held);
      } else {
        wake(held);
      }
    };
    deps.near(view.entries, words).then(answered, () => answered([]));
  }

  /**
   * What a text going out apart from the draft recalls against the chat, before any decision model
   * is asked. In a room that finds by semantic search, the text and the reply are searched that way
   * only, and recall nothing when they cannot be.
   */
  async function recallApart(
    chatId: string,
    view: RoomView,
    drafted: string,
    picks: ReadonlyArray<Pick>,
    context: ChatContext,
    excluded: ReadonlyArray<string>,
  ): Promise<Array<Recalled>> {
    const reply = replyOf(chatId, context.recent);
    const close = async (text: string) =>
      (text.trim() && (await deps.passages?.(view.entries, [text]))?.[0]) || [];
    const semantic = deps.semantic?.()
      ? { near: await close(drafted), reply: await close(reply) }
      : undefined;
    return recall(
      view,
      drafted,
      context,
      skipping(
        view,
        picks,
        view.entries.filter((entry) => excluded.includes(entry.nodeId)),
      ),
      reply,
      semantic,
    );
  }

  function refresh(chatId: string): void {
    const held = rooms.get(chatId);
    if (!held) {
      return;
    }
    stopChecking(held);
    if (held.judged?.failed) {
      held.judged = null;
    }
    held.heard = null;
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
        stopChecking(held);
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
          ? [LIST, ...view.entries].filter((entry) => edit.excluded.includes(entry.nodeId))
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
        preview: preview(
          view,
          held.draft,
          held.picks,
          settled && held.draft.trim() ? held.automatic : [],
          deps.note(),
          idsOf(held.excluded),
          inReply(),
        ),
        excluded: idsOf(held.excluded),
      };
    },

    remove(chatId, nodeId) {
      const held = room(chatId);
      const entry =
        nodeId === LIST_ID
          ? LIST
          : deps.view(chatId)?.entries.find((each) => each.nodeId === nodeId);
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
        held.checking?.hurry();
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
      const chosen = { text, automatic: [] as Array<Recalled> };
      held.chosen = chosen;
      const view = deps.view(chatId);
      if (!view) {
        return Promise.resolve();
      }
      const controller = new AbortController();
      return new Promise((resolve) => {
        const stop = deps.later(() => {
          controller.abort();
          resolve();
        }, SEND_WAIT_MS);
        const drafted = asDrafted(text);
        void (async () => {
          const found = await recallApart(chatId, view, drafted, [], deps.context(chatId), []);
          chosen.automatic = vetted(chatId, found, null);
          const linked = found.filter((each) => each.why.by === 'link');
          const relevant = await deps.check?.(chatId, drafted, linked, controller.signal);
          if (controller.signal.aborted) {
            return;
          }
          chosen.automatic = vetted(chatId, found, relevant);
          if (relevant) {
            const asked = new Set(linked.map((each) => each.entry.revision));
            held.judged = { draft: drafted, asked, relevant: new Set(relevant), failed: false };
          }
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
          ? preview(view, message, [], chosen.automatic, deps.note(), [], inReply())
          : null;
      }
      const settled = held.settled !== null && held.settled.trim() === asDrafted(message).trim();
      const sending = view
        ? preview(
            view,
            message,
            held.picks,
            settled ? held.automatic : [],
            deps.note(),
            idsOf(held.excluded),
            inReply(),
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
      const context = chatBefore(deps.context(chatId), recent[recent.length - 1]?.id);
      const found = await recallApart(
        chatId,
        view,
        drafted,
        picks,
        { ...context, recent: recent.slice(0, -1) },
        excluded,
      );
      const asked: Array<Recalled> = view.entries
        .filter((entry) => repaired.includes(entry.nodeId))
        .map((entry) => ({ entry, why: { by: 'repair' } }));
      const recalled = vetted(chatId, found, judgedOf(rooms.get(chatId), drafted)?.relevant).filter(
        (each) => !repaired.includes(each.entry.nodeId),
      );
      return preview(view, text, picks, asked.concat(recalled), deps.note(), excluded, inReply());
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

    reset(chatId) {
      for (const [id, held] of rooms) {
        if (chatId === null || id === chatId) {
          held.shown = [];
          held.judged = null;
          held.near = null;
          refresh(id);
        }
      }
    },

    close(chatId) {
      const held = rooms.get(chatId);
      if (!held) {
        return;
      }
      held.cancel?.();
      stopChecking(held);
      rooms.delete(chatId);
      held.waiters.forEach((done) => done());
      listeners.forEach((listener) => listener());
    },
  };
}

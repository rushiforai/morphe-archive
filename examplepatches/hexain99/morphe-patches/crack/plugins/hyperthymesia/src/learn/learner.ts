// Learns from a chat's completed turns in the background: one request to a model for every few
// turns, four unless the room chose otherwise, on the AI connection and model the player chose for
// every room. Nothing here runs while a message is typed or sent. A wake, at room entry and after
// each reply, reads the chat's newest messages, and when as many turns as the room chose, settled by
// a later message, are waiting, asks the model about them (contract.ts)
// and commits what the answer supports as one checkpoint (store/facts.ts). An answer the checks
// cannot use stores nothing, and the wake asks about the batch once more. It reads the chat and the
// settings again, and when the request is still the same, it adds the refused answer and why it was
// refused, for the model to correct. A second one in a row pauses the room until the player's own run. An answer that comes after the
// player changed a memory is dropped as well, but counts as no failure, and the wake asks again. A room whose player turned
// automatic learning off asks nothing on a wake. `all`, the player's own run, learns everything that
// is waiting, the newest turn included, less the newest turns the room holds back for it.
//
// An edit or a deletion of a stored message wakes the room only once the player has stopped
// changing the chat's messages for a while, so a run of them asks about the turns once, after the last.
//
// Before it learns, a wake puts the room's chain in line with the chat. When the player deleted
// messages it had learned from, and the chat reads as before without them, the room takes out what
// only they supported and keeps the rest, asking nothing. Otherwise a learned batch that the chat no
// longer matches means a message it read was edited, deleted, or replaced by a reroll: the room's
// chain starts again from the last checkpoint the chat still matches, and the turns after it wait to
// be learned again. A fork that learned nothing yet starts from the newest checkpoint, of the
// chats its copied messages are from, that matches those messages and ends at or before the last of
// them. Either way the room only gets a new head: no row is copied or changed, and no other room moves.
// A room that does not learn is read once, at its first wake, only to start a fork from that checkpoint.
//
// When the player chose to learn with tools, a batch is one run
// of a model that calls tools (agent.ts) in place of one request: the same request, which the model
// answers through a tool that checks it, after searching what the room knows if it needs to. The run
// commits the last answer it handed in, as one checkpoint, and only once it succeeded.
//
// `review`, which only the player asks for, learns no turn: it asks the model about every memory the
// room holds, a part at a time (review.ts), and then reads the learned messages from before the room
// kept how its characters speak to each other, for that alone (address.ts). It commits what the model
// decided as one checkpoint that covers the same messages as the last one, once every part is answered. So a rewind of later turns
// and a fork that copied the messages keep it. The same worker runs it, never beside a batch.
import type { AbortSignalLike } from '@azure/abort-controller';
import type { Agent, AgentTool, Ai } from '../../../ai/src/api.ts';
import { createRoomNotice } from '../embed/notice.ts';
import type { ChatNotice } from '../platform/crack.ts';
import type { HistoryReader } from '../platform/history.ts';
import { featureRef } from '../room/destinations.ts';
import type { LearnChoice } from '../room/learning.ts';
import type { Facts } from '../store/facts.ts';
import { isStaleHead, newId } from '../store/graph.ts';
import type { Graph, RoomHead } from '../store/graph.ts';
import { isOn, markOf } from '../store/view.ts';
import type { Known } from '../store/view.ts';
import { addressParts, addressTools, buildAddress, readAddressText } from './address.ts';
import type { Addressing } from './address.ts';
import { learningTools } from './agent.ts';
import type { Draft } from './agent.ts';
import { buildCorrection, buildRequest, KNOWN_LIMIT, readAnswer } from './contract.ts';
import {
  chainHash,
  completedTurns,
  copiedPrefix,
  coverage,
  cutShort,
  selectHistory,
} from './history.ts';
import type { Coverage, Line, StoredMessage } from './history.ts';
import type { Rank, Sources } from './lookup.ts';
import {
  buildReview,
  partRows,
  placedRows,
  readReviewText,
  reviewChanges,
  reviewParts,
  reviewTools,
  startReview,
} from './review.ts';
import type { Review } from './review.ts';
import type { PromptEdit } from '../prompts.ts';
import { errorMessage } from '../../../lib/util.ts';

/** How many completed turns one request reads: a run the player asks for always, an automatic one unless the room chose otherwise. */
const BATCH_TURNS = 4;
/** The most text one request reads, in code points. A batch over it takes fewer turns. */
const INPUT_LIMIT = 12_000;
/** How many of the newest messages a wake reads again. */
const WINDOW = 12;
/** After this many requests in a row that gave nothing usable, the room waits for the player. */
const FAILURES = 2;
/** How long the player's edits and deletions of a chat's messages pause before the room wakes for them, in milliseconds. */
export const SETTLE_MS = 5000;
/** The title of the notification Android shows while rooms learn. */
const NOTICE_TITLE = '기억 배우는 중';

export interface LearnStatus {
  /**
   * 'off' without permission or a model, 'idle' with nothing to ask yet, 'working' while a request
   * is out, 'paused' after repeated failures or without the connection, and 'blocked' when one turn
   * is too long to ask about.
   */
  state: 'off' | 'idle' | 'working' | 'paused' | 'blocked';
  /** The last message position learned. */
  through: number;
  /** How many completed turns wait. */
  waiting: number;
  /** Why the room is paused, for the player. */
  note: string;
  /**
   * While a run goes on, the player's from its start and an automatic one from its first request:
   * the turns it learned, of those it will, whether the player started it, and whether the player
   * stopped it. The player's run will learn what it found waiting, less the turns held back, and
   * an automatic one the whole batches that wait.
   */
  run: { learned: number; total: number; manual: boolean; stopped: boolean } | null;
  /** While the player's review of the memories goes on: the parts it read, of those it will, 0 until counted. */
  review: { done: number; total: number; stopped: boolean } | null;
}

/** What a run the player asked for did. */
export interface LearnReport {
  /** How many batches it committed. */
  batches: number;
  /** How many revisions those batches stored. */
  stored: number;
  seconds: number;
  /** Whether the player stopped it before it learned everything. */
  stopped: boolean;
}

/** What a review the player asked for did. Unless it ran to its end, it stored nothing. */
export type ReviewReport =
  | {
      state: 'done';
      /** How many memories it read. */
      read: number;
      /** How many characters it rewrote. */
      characters: number;
      /** How many memories of how one character speaks to another it filled in from the messages. */
      addresses: number;
      /** How many memories it put on the standing list, and how many it took off. */
      added: number;
      removed: number;
    }
  | { state: 'stopped' }
  | { state: 'failed'; why: string };

export interface Learner {
  /** The chat's composer shows: wakes the room once. */
  enter(chatId: string): void;
  /** Something may be waiting: a reply finished, or the permission changed. Resolves when the wake's work is done. */
  wake(chatId: string): Promise<void>;
  /**
   * The player edited a stored message, which may be older than a wake reads again: the room holds
   * the new text and wakes once the player's edits and deletions have paused for `SETTLE_MS`.
   * Resolves when that wake's work is done.
   */
  edited(chatId: string, messageId: string, content: string): Promise<void>;
  /**
   * The player deleted a stored message, which may be older than a wake reads again: once the
   * player's edits and deletions have paused for `SETTLE_MS`, the room takes out what only the
   * deleted messages supported and wakes. Resolves when that wake's work is done.
   */
  deleted(chatId: string, messageId: string): Promise<void>;
  /** Learns everything that waits, the newest turn too unless the room holds turns back. Resolves to what the run did. */
  all(chatId: string): Promise<LearnReport>;
  /**
   * Asks the model about every memory the room holds, and rewrites the characters and changes the
   * standing list as it says. It learns no turn and leaves the turns that wait waiting. Resolves to
   * what it did.
   */
  review(chatId: string): Promise<ReviewReport>;
  /**
   * Stops the run going on, the player's or an automatic one: cancels its request and drops the
   * answer, keeps the batches it committed, and asks nothing more until the room wakes again. A
   * review stores nothing.
   */
  stop(chatId: string): void;
  /**
   * The chat's selected history, whose positions the excerpts of its memories name: as last put in
   * line with what the room learned, or else read now. Rejects when Crack cannot be asked.
   */
  lines(chatId: string): Promise<ReadonlyArray<Line>>;
  /** The hashes of the messages of the selected history, oldest first, as last read. */
  hashes(chatId: string): ReadonlyArray<string>;
  status(chatId: string): LearnStatus;
  onChange(listener: () => void): () => void;
  /**
   * Calls back at once with the room whose memories learning changed: a batch was committed, or its
   * chain started again from an earlier checkpoint. Returns the undo.
   */
  onCommitted(listener: (chatId: string) => void): () => void;
  /** Drops what is held of the chat and cancels its request and its pending wake. */
  close(chatId: string): void;
  /** What rooms learn with changed: cancels the request of every room held and wakes it again. */
  restart(): void;
}

export interface LearnerDeps {
  /** Resolves once the database can be used. */
  ready: Promise<void>;
  /** A check that stays true while the room has used this plugin without a break. */
  uses(chatId: string): boolean;
  choice(chatId: string): LearnChoice | undefined;
  /** The player's edit of what a model is told to learn. */
  prompt(): PromptEdit;
  ai?: Pick<Ai, 'ready' | 'connections' | 'generate'>;
  /** The ai plugin's tool loop. Without it every room learns with one request a batch. */
  agent?: Agent;
  history?: HistoryReader;
  facts: Facts;
  graph: Pick<Graph, 'room' | 'rebase'>;
  /**
   * The exact text versions of this plugin before the chat plugin's record added to the messages of
   * a room, by message ID. Also asked for the rooms a fork's messages are from.
   */
  additions(chatId: string): Promise<ReadonlyMap<string, string>>;
  /**
   * What the player typed for a message of the room the chat plugin's records say holds blocks, also
   * for one a fork copied, or undefined.
   */
  typed(chatId: string, messageId: string, content: string): string | undefined;
  /** What the room learned and may show. */
  known(chatId: string): Promise<ReadonlyArray<Known>>;
  /**
   * The revisions of the known rows the texts are most about, best first, for a room that knows
   * more than a request tells, or null when they cannot be ranked now. Then, and without it, such a room
   * tells the rows the story changed last. Once
   * `signal` aborts, no more of the texts leave the device.
   */
  rank?: (
    known: ReadonlyArray<Known>,
    texts: ReadonlyArray<string>,
    signal: AbortSignalLike,
  ) => Promise<ReadonlyArray<number> | null>;
  warn(message: string): void;
  /** Records what a request took and which matches of its answer were not used. */
  log(message: string): void;
  /** Runs `run` after `ms` milliseconds. Returns what cancels it. */
  later(run: () => void, ms: number): () => void;
  /**
   * Shows the rooms whose runs asked the model in one notification, which keeps the app running
   * until the last of those runs ends. Without it no notification shows.
   */
  notice?: ChatNotice;
}

/** A room whose chain is in line with its chat, and what it asks the model with. */
interface Opened {
  ai: NonNullable<LearnerDeps['ai']>;
  history: HistoryReader;
  choice: LearnChoice;
  lines: Array<Line>;
  head: RoomHead;
  covered: Coverage;
  /** The completed turns it has not learned. */
  turns: ReturnType<typeof completedTurns>;
  /** What the room's status says of how far it has learned. */
  reached: Pick<LearnStatus, 'through' | 'waiting'>;
}

const OFF: LearnStatus = {
  state: 'off',
  through: 0,
  waiting: 0,
  note: '',
  run: null,
  review: null,
};

/** What a caller wants of a room's worker: a wake's whole batches, or everything that waits. */
type Demand = 'wake' | 'everything';

/** What the player's own run committed and whether the player stopped it. Every `all` that asks while it goes on shares it. */
interface ManualRun {
  batches: number;
  stored: number;
  stopped: boolean;
}

/** The player's review of the memories. Every `review` that asks while it goes on shares it. */
interface ReviewRun {
  /** Whether the worker has yet to begin it. */
  waits: boolean;
  done: number;
  total: number;
  /** Set once it has ended. */
  report: ReviewReport | null;
}

/** One worker's hold of a room, from the demand that started it until it has nothing left to do. */
interface Work {
  /** Resolves once the worker has let go of the room. */
  done: Promise<void>;
  /** What was asked for since the worker's round began. It goes round once more for it. */
  queued: Demand | null;
  /** The player's run going on, if any. */
  manual: ManualRun | null;
  /** Once the worker has asked the model: the turns it learned, of those it will. */
  progress: { learned: number; total: number } | null;
  /** The player's review waiting or going on, if any. */
  review: ReviewRun | null;
  /**
   * The last request whose answer the checks refused, the head of the room it was made at, and what
   * to ask in its place while both are the same. A change of the model or the prompt ends the worker,
   * and this with it.
   */
  refused: { request: string; head: number; correction: string } | null;
}

/**
 * Who owns the room's execution. `LearnStatus` is what the player is shown and is only derived
 * from this: nothing decides what runs by reading it.
 *
 * - idle: no worker. A demand starts one, in preparing.
 * - preparing: the worker reads, reconciles, or commits. Ranking for a request moves it to requesting,
 *   and the end of its last round to idle.
 * - requesting: the memories are ranked for a request, which may ask a cloud encoder, or the
 *   request is out. `abort` cancels either. The model's answer moves the worker to preparing.
 * - stopping: the player stopped the worker, which asks and commits nothing more this round. A
 *   demand queued since starts a new round, in preparing; otherwise the worker ends, in idle.
 * - closed: the room was dropped, from any state. A worker it had ends without touching it again.
 *
 * A demand on a room that has a worker is queued for that worker, never a second worker.
 */
type Execution =
  | { state: 'idle' }
  | { state: 'preparing'; work: Work }
  | { state: 'requesting'; work: Work; abort: () => void }
  | { state: 'stopping'; work: Work }
  | { state: 'closed' };

interface Room {
  execution: Execution;
  messages: Array<StoredMessage> | null;
  /**
   * What the player did to messages since the last read of the chat began, by message ID: the text
   * of an edit, or null for a deletion. That read may hold the messages as they were before.
   */
  changes: Map<string, string | null>;
  /** The selected history as last put in line with the room's chain. */
  lines: ReadonlyArray<Line> | null;
  /** The IDs of the messages the player deleted since. */
  deleted: Set<string>;
  /** How many requests in a row gave nothing usable. It outlasts workers: only the player's run or a commit clears it. */
  failures: number;
  /** The wake the player's edits and deletions wait for, and who awaits it. */
  settling: { cancel: () => void; waiters: Array<() => void> } | null;
  status: LearnStatus;
}

const workOf = (held: Room): Work | null => ('work' in held.execution ? held.execution.work : null);
/** How far the worker's run is, in turns, or in parts of a review. Null while it does nothing to show. */
const shownOf = (work: Work): { done: number; total: number } | null =>
  work.review && !work.review.waits
    ? work.review
    : work.manual || work.progress
      ? { done: work.progress?.learned ?? 0, total: work.progress?.total ?? 0 }
      : work.review;
const stateOf = (held: Room): Execution['state'] => held.execution.state;

const sizeOf = (lines: ReadonlyArray<Line>) =>
  lines.reduce((sum, line) => sum + Array.from(line.text).length, 0);

export function createLearner(deps: LearnerDeps): Learner {
  const rooms = new Map<string, Room>();
  const listeners = new Set<() => void>();
  const commitListeners = new Set<(chatId: string) => void>();
  const committed = (chatId: string) => commitListeners.forEach((listener) => listener(chatId));

  function room(chatId: string): Room {
    let held = rooms.get(chatId);
    if (!held) {
      held = {
        execution: { state: 'idle' },
        messages: null,
        changes: new Map(),
        lines: null,
        deleted: new Set(),
        failures: 0,
        settling: null,
        status: OFF,
      };
      rooms.set(chatId, held);
    }
    return held;
  }

  function report(held: Room, status: Partial<LearnStatus>): void {
    const work = workOf(held);
    const run =
      work && (work.manual || work.progress)
        ? {
            learned: work.progress?.learned ?? 0,
            total: work.progress?.total ?? 0,
            manual: !!work.manual,
            stopped: stateOf(held) === 'stopping',
          }
        : null;
    const review = work?.review
      ? {
          done: work.review.done,
          total: work.review.total,
          stopped: stateOf(held) === 'stopping',
        }
      : null;
    held.status = { ...held.status, note: '', ...status, run, review };
    listeners.forEach((listener) => listener());
  }

  const progressNotice = createRoomNotice(deps.notice, NOTICE_TITLE);

  function notice(): void {
    const shown = [...rooms].flatMap(([chatId, held]) => {
      const work = workOf(held);
      const far = work && shownOf(work);
      return far ? [{ chatId, ...far, reviews: far === work.review }] : [];
    });
    if (!shown.length) {
      return progressNotice.hide();
    }
    const done = shown.reduce((sum, each) => sum + each.done, 0);
    const total = shown.reduce((sum, each) => sum + each.total, 0);
    const others = shown.length > 1 ? ` 외 ${shown.length - 1}개 채팅` : '';
    const reviews = shown.filter((each) => each.reviews).length;
    const does =
      reviews === shown.length
        ? `기억 다시 살펴보기 ${done}/${total}`
        : total
          ? `${done}/${total}${reviews ? '' : '턴'}`
          : '배울 턴 확인 중';
    progressNotice.show(shown[0].chatId, done, total, (name) => `${name}${others} · ${does}`);
  }

  /** The chat's selected history: all of it the first time, then the newest messages read again. */
  async function read(chatId: string, held: Room, history: HistoryReader): Promise<Array<Line>> {
    const cached = held.messages;
    const anchor = cached && cached.length > WINDOW ? cached[cached.length - WINDOW].id : undefined;
    held.changes.clear();
    const fresh = await history.read(
      chatId,
      anchor === undefined ? undefined : (id) => id === anchor,
    );
    const listed =
      fresh.whole || !cached
        ? fresh.messages
        : cached.slice(0, cached.length - WINDOW).concat(fresh.messages);
    held.messages = listed.flatMap((message) => {
      const change = held.changes.get(message.id);
      return change === null ? [] : [{ ...message, content: change ?? message.content }];
    });
    return select(chatId, held.messages);
  }

  /** The selected history of the chat's messages, without what plugins added to them. */
  async function select(
    chatId: string,
    messages: ReadonlyArray<StoredMessage>,
  ): Promise<Array<Line>> {
    const additions = new Map<string, string>();
    for (const origin of new Set(messages.map((message) => message.origin).concat(chatId))) {
      (await deps.additions(origin)).forEach((addition, id) => additions.set(id, addition));
    }
    return selectHistory(messages, additions, (id, content) => deps.typed(chatId, id, content));
  }

  /** The newest checkpoint, of the chats a fork's copied messages are from, that matches those messages and ends within them. */
  async function shared(chatId: string, lines: ReadonlyArray<Line>): Promise<Coverage | null> {
    const copied = copiedPrefix(lines, chatId);
    if (!copied) {
      return null;
    }
    let best: Coverage | null = null;
    for (const origin of new Set(lines.slice(0, copied).map((line) => line.origin))) {
      const match = coverage(lines, await deps.facts.learned(origin), copied);
      if (match.checkpoint !== null && (!best || match.through > best.through)) {
        best = match;
      }
    }
    return best;
  }

  /**
   * When the chat reads as it did before but for messages the player deleted, takes out what only
   * those supported. Resolves to the room's new head and how far it has learned, or to null when
   * the chat changed otherwise.
   */
  async function forget(
    chatId: string,
    held: Room,
    head: RoomHead,
    lines: ReadonlyArray<Line>,
  ): Promise<{ head: RoomHead; covered: Coverage } | null> {
    const before = held.lines;
    const deleted = new Set(held.deleted);
    held.deleted.clear();
    if (!before || !deleted.size) {
      return null;
    }
    const was = coverage(before, await deps.facts.learned(chatId));
    if (!was.whole) {
      return null;
    }
    const read = before.slice(0, was.through);
    const kept = read.filter((line) => !deleted.has(line.id));
    if (
      kept.length === read.length ||
      kept.some((line, index) => lines[index]?.hash !== line.hash)
    ) {
      return null;
    }
    const through = kept.length;
    const hash = chainHash('', lines.slice(0, through));
    const unread = read.slice(0, was.unread).filter((line) => !deleted.has(line.id)).length;
    const gone = read.flatMap((line) => (deleted.has(line.id) ? [line.pos] : []));
    let next: RoomHead;
    try {
      next = await deps.facts.forget(
        chatId,
        head,
        kept.map((line) => line.hash),
        { through, inputHash: hash, unread, deleted: gone },
      );
    } catch (error) {
      if (isStaleHead(error)) {
        return null;
      }
      throw error;
    }
    deps.log(
      `Chat ${chatId} lost ${read.length - through} learned messages, so what only they supported is taken out`,
    );
    committed(chatId);
    return { head: next, covered: { through, hash, unread, checkpoint: next.head, whole: true } };
  }

  /**
   * Puts the room's chain in line with the chat's selected history. Resolves to the room's head and
   * how far it has learned, or to null when the chat cannot be told from what was read yet.
   */
  async function reconcile(
    chatId: string,
    held: Room,
    lines: ReadonlyArray<Line>,
  ): Promise<{ head: RoomHead; covered: Coverage } | null> {
    const { facts, graph } = deps;
    const head = await graph.room(chatId);
    const learned = await facts.learned(chatId);
    const own = coverage(lines, learned);
    if (head && own.whole && own.checkpoint !== null) {
      return { head, covered: own };
    }
    const forgotten = head && !own.whole ? await forget(chatId, held, head, lines) : null;
    if (forgotten) {
      return forgotten;
    }
    // A reply still being written hides what follows it, which is no sign that it is gone.
    if (
      !own.whole &&
      held.messages &&
      cutShort(held.messages) &&
      learned.some((batch) => batch.through > lines.length)
    ) {
      return null;
    }
    const covered = own.checkpoint === null ? ((await shared(chatId, lines)) ?? own) : own;
    if (head && own.whole && covered.checkpoint === null) {
      return { head, covered: own };
    }
    let next: RoomHead;
    try {
      next = await graph.rebase(chatId, head, covered.checkpoint, !own.whole);
    } catch (error) {
      if (isStaleHead(error)) {
        return null;
      }
      throw error;
    }
    if (!own.whole) {
      deps.log(
        `Chat ${chatId} no longer matches what was learned from it, so it learns again from message ${covered.through + 1}`,
      );
    } else if (covered.checkpoint !== null) {
      deps.log(
        `Chat ${chatId} starts from what was learned of its first ${covered.through} copied messages`,
      );
    }
    committed(chatId);
    return { head: next, covered: { ...covered, whole: true } };
  }

  /** A room without a head that does not learn: a fork starts from its shared checkpoint all the same. */
  async function link(
    chatId: string,
    held: Room,
    history: HistoryReader,
    ours: () => boolean,
  ): Promise<void> {
    await deps.ready;
    if (held.messages || (await deps.graph.room(chatId))) {
      return;
    }
    const found = await shared(chatId, await read(chatId, held, history));
    if (!found || stateOf(held) === 'closed' || !ours()) {
      return;
    }
    try {
      await deps.graph.rebase(chatId, null, found.checkpoint);
    } catch (error) {
      if (isStaleHead(error)) {
        return;
      }
      throw error;
    }
    deps.log(
      `Chat ${chatId} starts from what was learned of its first ${found.through} copied messages`,
    );
    committed(chatId);
  }

  /**
   * What the room learns with and its chat, with its chain put in line, for a worker to ask the
   * model. Null when it may not or cannot now, which the room's status says.
   */
  async function open(chatId: string, held: Room): Promise<Opened | null> {
    const { ai, history } = deps;
    const ours = () => deps.uses(chatId);
    const choice = deps.choice(chatId);
    if (!ours() || !choice || !ai || !history) {
      if (ours() && history) {
        await link(chatId, held, history, ours);
      }
      report(held, { state: 'off' });
      return null;
    }
    if (stateOf(held) === 'stopping') {
      return null;
    }
    await deps.ready;
    const lines = await read(chatId, held, history);
    if (stateOf(held) === 'closed') {
      return null;
    }
    const reconciled = await reconcile(chatId, held, lines);
    if (reconciled) {
      held.lines = lines;
    }
    if (!reconciled || stateOf(held) === 'closed' || !ours()) {
      report(held, { state: 'idle' });
      return null;
    }
    const { head, covered } = reconciled;
    const turns = completedTurns(lines.slice(covered.through));
    const reached = { through: covered.through, waiting: turns.length };
    const reviews = workOf(held)?.review?.waits === false;
    if (held.failures >= FAILURES && !reviews) {
      report(held, { ...reached, note: held.status.note });
      return null;
    }
    await ai.ready;
    if (!ai.connections().some((credential) => credential.id === choice.credential)) {
      report(held, { ...reached, state: 'paused', note: '고른 AI 연결이 없습니다.' });
      return null;
    }
    return { ai, history, choice, lines, head, covered, turns, reached };
  }

  /** The room's ranking for a tool that searches the memories, until `signal` aborts. */
  const searchUntil = (signal: AbortSignalLike): Rank | undefined => {
    const { rank } = deps;
    return rank && ((rows, texts) => rank(rows, texts, signal));
  };

  /** Where the memories of a room at `head` are from, for a tool that reads the messages of `lines`. */
  const sourcesOf = (lines: ReadonlyArray<Line>, head: RoomHead): Sources => ({
    lines: async () => lines,
    cited: (revisions) => deps.facts.cited(revisions, head.head),
  });

  /** Asks the model once, or with `tools` in one run. Resolves to its text, or to why there is none. */
  async function ask(
    ai: NonNullable<LearnerDeps['ai']>,
    chatId: string,
    head: RoomHead,
    choice: LearnChoice,
    signal: AbortSignalLike,
    prompt: string,
    tools: Record<string, AgentTool> | undefined,
  ): Promise<{ text: string } | { error: string }> {
    const asked = {
      credential: choice.credential,
      ...(choice.model ? { model: choice.model } : null),
      reasoning: choice.reasoning,
      reasoningBudget: choice.reasoningBudget,
      signal,
      feature: featureRef('learn'),
    };
    const ran = tools && deps.agent ? await deps.agent(prompt, { ...asked, tools }) : null;
    const answer =
      ran ??
      (await ai.generate(prompt, {
        ...asked,
        responseMimeType: 'application/json',
        scope: `hyperthymesia:${chatId}:${head.historyRev}`,
      }));
    for (const usage of answer.usage) {
      deps.log(
        `Learning request for chat ${chatId}: ${usage.model} ${usage.inTok} in, ${usage.outTok} out`,
      );
    }
    if (!answer.ok) {
      return { error: answer.error.message };
    }
    if (ran?.ok) {
      deps.log(
        `Learning run for chat ${chatId}: ${ran.value.steps} requests, ${ran.value.toolCalls} tool calls`,
      );
    }
    return { text: answer.value.text };
  }

  /**
   * One request's work. Resolves to whether the wake goes on: a batch was committed, or the batch is
   * asked about again, once when the answer could not be used, for the model to correct it, and each time the memories, or in the
   * player's run the chat, changed before it came.
   */
  async function pass(
    chatId: string,
    held: Room,
    work: Work,
    everything: boolean,
  ): Promise<boolean> {
    const { facts } = deps;
    const ours = () => deps.uses(chatId);
    const stopped = () => stateOf(held) === 'stopping';
    const closed = () => stateOf(held) === 'closed';
    const dropped = () => stopped() || closed() || !ours();
    const opened = await open(chatId, held);
    if (!opened) {
      return false;
    }
    const { ai, history, choice, lines, head, covered, turns, reached } = opened;
    const waiting = everything
      ? turns.slice(0, Math.max(0, turns.length - choice.holdBack))
      : choice.auto
        ? turns.filter((turn) => turn.settled)
        : [];
    const size = everything ? BATCH_TURNS : choice.turns;
    if (waiting.length < (everything ? 1 : size)) {
      report(held, { ...reached, state: 'idle' });
      return false;
    }
    const taken = waiting.slice(0, size);
    while (taken.length > 1 && sizeOf(taken.flatMap((turn) => turn.lines)) > INPUT_LIMIT) {
      taken.pop();
    }
    const batch = taken.flatMap((turn) => turn.lines);
    if (sizeOf(batch) > INPUT_LIMIT) {
      report(held, {
        ...reached,
        state: 'blocked',
        note: '한 턴이 너무 길어 배우지 못했습니다.',
      });
      return false;
    }
    const progress = (work.progress ??= { learned: 0, total: 0 });
    // An automatic run stops once fewer turns than a batch wait.
    progress.total = progress.learned + waiting.length - (everything ? 0 : waiting.length % size);
    notice();
    const through = batch[batch.length - 1].pos;
    const agent = choice.agent ? deps.agent : undefined;
    const before = completedTurns(lines.slice(0, covered.through));
    const context = before.length ? before[before.length - 1].lines : [];
    const ticket = newId();
    await facts.begin(chatId, through, ticket);
    const known = await deps.known(chatId);
    if (dropped()) {
      report(held, { state: 'idle' });
      return false;
    }
    const request = new AbortController();
    const { signal } = request;
    held.execution = { state: 'requesting', work, abort: () => request.abort() };
    const { rank } = deps;
    const ranked =
      (known.length > KNOWN_LIMIT && rank
        ? await rank(
            known,
            context.concat(batch).map((line) => line.text),
            signal,
          ).catch((error: unknown) => {
            deps.warn(`Cannot rank the memories of chat ${chatId}: ${errorMessage(error)}`);
            return null;
          })
        : null) ?? [];
    if (dropped()) {
      report(held, { state: 'idle' });
      return false;
    }
    report(held, { ...reached, state: 'working' });
    const failed = (why: string, unusable = false): boolean => {
      held.failures++;
      deps.warn(`Learning from chat ${chatId} failed: ${why}`);
      report(
        held,
        held.failures >= FAILURES
          ? { state: 'paused', note: `AI 응답을 쓰지 못했습니다: ${why.slice(0, 120)}` }
          : { state: 'idle' },
      );
      return unusable && held.failures < FAILURES;
    };
    const prompt = buildRequest(known, context, batch, ranked, !!agent, deps.prompt());
    const { refused } = work;
    const draft: Draft = {};
    const answer = await ask(
      ai,
      chatId,
      head,
      choice,
      signal,
      refused?.request === prompt && refused.head === head.head ? refused.correction : prompt,
      agent &&
        learningTools(
          batch,
          known,
          ranked,
          draft,
          newId,
          searchUntil(signal),
          sourcesOf(lines.slice(0, covered.through), head),
        ),
    );
    if (stateOf(held) === 'requesting') {
      held.execution = { state: 'preparing', work };
    }
    if (signal.aborted || !ours() || closed()) {
      if (stopped()) {
        report(held, { state: 'idle' });
      }
      return false;
    }
    if ('error' in answer) {
      return failed(answer.error);
    }
    const reading = agent
      ? draft.reading || { error: 'The model handed in no answer' }
      : readAnswer(answer.text, batch, known, newId, ranked);
    if ('error' in reading) {
      if (!agent) {
        work.refused = {
          request: prompt,
          head: head.head,
          correction: buildCorrection(prompt, answer.text, reading.error),
        };
      }
      return failed(reading.error, !agent);
    }
    reading.unmatched.forEach((why) => deps.log(`Stored as new in chat ${chatId}: ${why}`));
    reading.unlisted.forEach((why) => deps.log(`List of chat ${chatId} left as it was: ${why}`));
    const again = await read(chatId, held, history);
    if (
      batch.some((line) => again[line.pos - 1]?.hash !== line.hash) ||
      !coverage(again, await facts.learned(chatId)).whole
    ) {
      // An automatic run leaves the turns to the wake that the change of the chat brings.
      report(held, { state: 'idle' });
      return everything && !dropped();
    }
    if (dropped()) {
      report(held, { state: 'idle' });
      return false;
    }
    try {
      await facts.commit(chatId, head, ticket, {
        through,
        inputHash: chainHash(covered.hash, batch),
        unread: covered.unread,
        changes: reading.changes,
        confirmations: reading.confirmations,
        cause: everything ? 'learn_now' : 'learn',
        summary: reading.summary,
      });
    } catch (error) {
      if (isStaleHead(error)) {
        deps.log(
          `The memories of chat ${chatId} changed while the model answered, so it is asked again`,
        );
        report(held, { state: 'idle' });
        return !dropped();
      }
      throw error;
    }
    held.failures = 0;
    if (everything && work.manual) {
      work.manual.batches++;
      work.manual.stored += reading.changes.length + reading.confirmations.length;
    }
    progress.learned += taken.length;
    notice();
    report(held, { state: 'idle', through, waiting: turns.length - taken.length });
    committed(chatId);
    return true;
  }

  /**
   * Asks the model about one part of a review, a model without tools once more when its answer
   * cannot be used, as about a batch. With `corrects`, it is also asked once to correct the entries
   * left out, and what passed counts when it cannot. Resolves to what `asks` makes of the answer, to why it cannot
   * be used, or to null once the player stopped it or the room was dropped.
   */
  async function reviewPart<T extends object>(
    chatId: string,
    held: Room,
    work: Work,
    { ai, choice, lines, head, covered }: Opened,
    asks: {
      tools(draft: { value?: T }, rank?: Rank, sources?: Sources): Record<string, AgentTool>;
      prompt(tools?: Record<string, AgentTool>): string;
      read(answer: string): { value: T; left: Array<string> } | { error: string };
      corrects?: boolean;
    },
  ): Promise<{ value: T } | { error: string } | null> {
    const agentic = choice.agent && !!deps.agent;
    let error = '';
    let correction = '';
    let passed: { value: T } | null = null;
    for (let left = agentic ? 1 : FAILURES; left; left--) {
      const request = new AbortController();
      const { signal } = request;
      held.execution = { state: 'requesting', work, abort: () => request.abort() };
      const draft: { value?: T } = {};
      const tools = agentic
        ? asks.tools(draft, searchUntil(signal), sourcesOf(lines.slice(0, covered.through), head))
        : undefined;
      const prompt = asks.prompt(tools);
      const answer = await ask(ai, chatId, head, choice, signal, correction || prompt, tools);
      if (stateOf(held) === 'requesting') {
        held.execution = { state: 'preparing', work };
      }
      if (signal.aborted || !deps.uses(chatId) || stateOf(held) === 'closed') {
        return null;
      }
      if ('error' in answer) {
        return passed ?? answer;
      }
      if (tools) {
        return draft.value ? { value: draft.value } : { error: 'The model handed in no answer' };
      }
      const reading = asks.read(answer.text);
      if (!('error' in reading)) {
        reading.left.forEach((why) => deps.log(`Review of chat ${chatId} left out ${why}`));
        if (!asks.corrects || !reading.left.length) {
          return reading;
        }
        passed = reading;
        correction = buildCorrection(prompt, answer.text, reading.left.join('; '));
        continue;
      }
      ({ error } = reading);
    }
    return passed ?? { error };
  }

  /** The player's review: asks about each part of the memories, then commits what the model decided. */
  async function review(
    chatId: string,
    held: Room,
    work: Work,
    run: ReviewRun,
  ): Promise<ReviewReport> {
    const { facts } = deps;
    const dropped = () =>
      stateOf(held) === 'stopping' || stateOf(held) === 'closed' || !deps.uses(chatId);
    const { state, note } = held.status;
    const opened = await open(chatId, held);
    if (dropped()) {
      return { state: 'stopped' };
    }
    if (!opened) {
      return { state: 'failed', why: held.status.note || '이 채팅의 대화를 확인하지 못했습니다.' };
    }
    const { history, lines, head, covered, reached } = opened;
    /** Ends the review. A room that was paused or blocked stays so, since it learned none of the turns it stopped at. */
    const end = (ended: ReviewReport): ReviewReport => {
      const stands = held.failures >= FAILURES || state === 'blocked';
      report(held, { ...(stands ? { state, note } : { state: 'idle' }), ...reached });
      return ended;
    };
    const stored = await deps.known(chatId);
    const revisions = stored.map((row) => row.revision);
    const known = placedRows(stored, await facts.cited(revisions, head.head));
    const parts = reviewParts(known);
    const passages = addressParts(known, lines.slice(0, covered.unread));
    run.total = parts.length + passages.length;
    let decided = startReview(known);
    let addressing: Addressing = { rows: [], changes: [] };
    const memories = async (part: ReadonlyArray<string>) => {
      const before = decided;
      const told = partRows(before.rows, part);
      const next = await reviewPart<Review>(chatId, held, work, opened, {
        tools: (draft, rank, sources) => reviewTools(before, told, draft, rank, sources),
        prompt: (tools) => buildReview(told, run.done + 1, parts.length, deps.prompt(), tools),
        read: (answer) => readReviewText(answer, before, told),
      });
      if (next && 'value' in next) {
        decided = next.value;
      }
      return next;
    };
    const messages = async (part: ReadonlyArray<Line>) => {
      const before = addressing;
      const next = await reviewPart<Addressing>(chatId, held, work, opened, {
        tools: (draft, rank, sources) =>
          addressTools(part, known, before, newId, draft, rank, sources),
        prompt: (tools) => buildAddress(part, known, before, deps.prompt(), tools),
        read: (answer) => readAddressText(answer, part, known, before, newId),
        corrects: true,
      });
      if (next && 'value' in next) {
        addressing = next.value;
      }
      return next;
    };
    for (const step of [
      ...parts.map((part) => () => memories(part)),
      ...passages.map((part) => () => messages(part)),
    ]) {
      if (dropped()) {
        return end({ state: 'stopped' });
      }
      report(held, { state: 'working', ...reached });
      notice();
      const next = await step();
      if (!next || dropped()) {
        return end({ state: 'stopped' });
      }
      if ('error' in next) {
        deps.warn(`Reviewing the memories of chat ${chatId} failed: ${next.error}`);
        return end({
          state: 'failed',
          why: `AI 응답을 쓰지 못했습니다: ${next.error.slice(0, 120)}`,
        });
      }
      run.done++;
    }
    const { characters, marks } = reviewChanges(known, decided, covered.through);
    const changes = [...characters, ...addressing.changes, ...marks];
    // That the messages were read is kept also when they showed nothing, so no review sends them again.
    if (changes.length || passages.length) {
      const moved: ReviewReport = {
        state: 'failed',
        why: '살펴보는 동안 대화나 기억이 바뀌어 저장하지 않았습니다. 다시 눌러 주세요.',
      };
      const again = await read(chatId, held, history);
      if (!coverage(again, await facts.learned(chatId)).whole) {
        return end(moved);
      }
      const ticket = newId();
      await facts.begin(chatId, covered.through, ticket);
      if (dropped()) {
        return end({ state: 'stopped' });
      }
      try {
        await facts.commit(chatId, head, ticket, {
          through: covered.through,
          inputHash: chainHash(covered.hash, []),
          unread: passages.length ? 0 : covered.unread,
          changes,
          cause: 'review',
          summary: changes.length ? decided.summary : '',
        });
      } catch (error) {
        if (isStaleHead(error)) {
          return end(moved);
        }
        throw error;
      }
      committed(chatId);
    }
    const was = new Map(known.map((row) => [markOf(row.nodeId), row.list]));
    return end({
      state: 'done',
      read: parts.flat().length,
      characters: characters.length,
      addresses: addressing.rows.length,
      added: marks.filter((mark) => isOn(mark.value)).length,
      removed: marks.filter((mark) => !isOn(mark.value) && isOn(was.get(mark.nodeId))).length,
    });
  }

  function close(chatId: string): void {
    const held = rooms.get(chatId);
    if (held) {
      const { execution } = held;
      held.execution = { state: 'closed' };
      if (execution.state === 'requesting') {
        execution.abort();
      }
      held.settling?.cancel();
      held.settling?.waiters.forEach((resolve) => resolve());
      rooms.delete(chatId);
      listeners.forEach((listener) => listener());
    }
    notice();
  }

  /** The worker's rounds: one for the demand that started it, and one more for each queued since. */
  async function rounds(chatId: string, held: Room, work: Work): Promise<void> {
    while ((work.queued || work.review) && stateOf(held) !== 'closed') {
      if (!work.queued && work.review) {
        const run = work.review;
        run.waits = false;
        held.execution = { state: 'preparing', work };
        run.report = await review(chatId, held, work, run);
        work.review = null;
        continue;
      }
      const everything = work.queued === 'everything';
      work.queued = null;
      held.execution = { state: 'preparing', work };
      while ((await pass(chatId, held, work, everything)) && stateOf(held) !== 'closed') {
        // The pass committed a batch or asks about it once more.
      }
    }
  }

  /**
   * Asks the room's worker for `wanted`, starting one when the room is idle, for the player's
   * run when `manual` is given, and for the player's review when `review` is. Resolves once the worker has let go of the room.
   */
  function demand(
    chatId: string,
    wanted: Demand | null,
    manual: ManualRun | null,
    review: ReviewRun | null = null,
  ): Promise<void> {
    const held = room(chatId);
    const going = workOf(held);
    const work = going ?? {
      done: Promise.resolve(),
      queued: null,
      manual: null,
      progress: null,
      review: null,
      refused: null,
    };
    work.queued = work.queued === 'everything' ? work.queued : (wanted ?? work.queued);
    if (!going) {
      held.execution = { state: 'preparing', work };
    }
    if (manual || review) {
      work.manual = manual ?? work.manual;
      work.review = review ?? work.review;
      report(held, { note: held.status.note });
    }
    if (!going) {
      work.done = rounds(chatId, held, work)
        .catch((error: unknown) => {
          deps.warn(`Learning from chat ${chatId} stopped: ${errorMessage(error)}`);
          report(held, { state: 'idle' });
        })
        .then(() => {
          if (stateOf(held) === 'closed') {
            return;
          }
          held.execution = { state: 'idle' };
          notice();
          report(held, { note: held.status.note });
        });
    }
    return work.done;
  }

  /** Wakes the room once the player's edits and deletions have paused, putting off the wake an earlier one waits for. */
  function settle(chatId: string, held: Room): Promise<void> {
    return new Promise((resolve) => {
      const waiters = held.settling?.waiters || [];
      held.settling?.cancel();
      waiters.push(resolve);
      const cancel = deps.later(() => {
        held.settling = null;
        void demand(chatId, 'wake', null).then(() => waiters.forEach((each) => each()));
      }, SETTLE_MS);
      held.settling = { cancel, waiters };
    });
  }

  return {
    enter(chatId) {
      if (!rooms.has(chatId)) {
        void demand(chatId, 'wake', null);
      }
    },
    wake: (chatId) => demand(chatId, 'wake', null),
    edited(chatId, messageId, content) {
      const held = room(chatId);
      held.changes.set(messageId, content);
      const message = held.messages?.find((each) => each.id === messageId);
      if (message) {
        message.content = content;
      }
      return settle(chatId, held);
    },
    deleted(chatId, messageId) {
      const held = room(chatId);
      held.changes.set(messageId, null);
      if (held.messages) {
        held.messages = held.messages.filter((each) => each.id !== messageId);
      }
      held.deleted.add(messageId);
      return settle(chatId, held);
    },
    async all(chatId) {
      const held = room(chatId);
      const started = Date.now();
      held.failures = 0;
      const going = workOf(held)?.manual;
      const manual = going && !going.stopped ? going : { batches: 0, stored: 0, stopped: false };
      const done = demand(chatId, 'everything', manual);
      notice();
      await done;
      const { batches, stored, stopped } = manual;
      return { batches, stored, stopped, seconds: Math.round((Date.now() - started) / 1000) };
    },
    async review(chatId) {
      const run = workOf(room(chatId))?.review ?? { waits: true, done: 0, total: 0, report: null };
      const done = demand(chatId, null, null, run);
      notice();
      await done;
      return (
        run.report ??
        (rooms.has(chatId)
          ? { state: 'failed', why: '기억을 살펴보지 못했습니다. 다시 눌러 주세요.' }
          : { state: 'stopped' })
      );
    },
    stop(chatId) {
      const held = rooms.get(chatId);
      const execution = held?.execution;
      if (!held || (execution?.state !== 'preparing' && execution?.state !== 'requesting')) {
        return;
      }
      const { work } = execution;
      if (work.manual) {
        work.manual.stopped = true;
      }
      work.queued = null;
      if (work.review?.waits) {
        work.review.report = { state: 'stopped' };
        work.review = null;
      }
      held.execution = { state: 'stopping', work };
      if (execution.state === 'requesting') {
        execution.abort();
      }
      report(held, { note: held.status.note });
    },
    async lines(chatId) {
      const held = rooms.get(chatId);
      if (held?.lines) {
        return held.lines;
      }
      const messages = held?.messages ?? (await deps.history?.read(chatId))?.messages;
      return messages ? select(chatId, messages) : [];
    },
    hashes: (chatId) => rooms.get(chatId)?.lines?.map((line) => line.hash) || [],
    status: (chatId) => rooms.get(chatId)?.status || OFF,
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
    onCommitted(listener) {
      commitListeners.add(listener);
      return () => commitListeners.delete(listener);
    },
    close,
    restart() {
      // A copy, since close and demand change rooms while this loops.
      for (const chatId of Array.from(rooms.keys())) {
        close(chatId);
        void demand(chatId, 'wake', null);
      }
    },
  };
}

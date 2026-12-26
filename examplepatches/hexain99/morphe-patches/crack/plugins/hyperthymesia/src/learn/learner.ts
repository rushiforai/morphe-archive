// Learns from a chat's completed turns in the background: one request to a model for every few
// turns, four unless the room chose otherwise, on the AI connection and model the player chose for
// every room. Nothing here runs while a message is typed or sent. A wake, at room entry and after
// each reply, reads the chat's newest messages, and when as many turns as the room chose, settled by
// a later message, are waiting, asks the model about them (contract.ts)
// and commits what the answer supports as one checkpoint (store/facts.ts). An answer the checks
// cannot use stores nothing, and the wake asks about the batch once more as if for the first time:
// it reads the chat and the settings again, and the request tells nothing of the answer before. A
// second one in a row pauses the room until the player's own run. A room whose player turned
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
import type { AbortSignalLike } from '@azure/abort-controller';
import type { Agent, Ai } from '../../../ai/src/api.ts';
import type { BackgroundHold } from '../../../lib/background.ts';
import type { ChatNotice } from '../platform/crack.ts';
import type { HistoryReader } from '../platform/history.ts';
import { featureRef } from '../room/destinations.ts';
import type { LearnChoice } from '../room/learning.ts';
import type { Facts } from '../store/facts.ts';
import { isStaleHead, newId } from '../store/graph.ts';
import type { Graph, RoomHead } from '../store/graph.ts';
import type { Known } from '../store/view.ts';
import { learningTools } from './agent.ts';
import type { Draft } from './agent.ts';
import { buildRequest, CONTRACT, KNOWN_LIMIT, readAnswer } from './contract.ts';
import {
  chainHash,
  completedTurns,
  copiedPrefix,
  coverage,
  cutShort,
  hashText,
  selectHistory,
} from './history.ts';
import type { Coverage, Line, StoredMessage } from './history.ts';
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
  /** How many requests this room made since the app started. */
  requests: number;
  /** Why the room is paused, for the player. */
  note: string;
  /**
   * While a run goes on, the player's from its start and an automatic one from its first request:
   * the turns it learned, of those it will, whether the player started it, and whether the player
   * stopped it. The player's run will learn what it found waiting, less the turns held back, and
   * an automatic one the whole batches that wait.
   */
  run: { learned: number; total: number; manual: boolean; stopped: boolean } | null;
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
   * Stops the run going on, the player's or an automatic one: cancels its request and drops the
   * answer, keeps the batches it committed, and asks nothing more until the room wakes again.
   */
  stop(chatId: string): void;
  /**
   * The chat's selected history, whose positions the excerpts of its memories name: as last put in
   * line with what the room learned, or else read now. Rejects when Crack cannot be asked.
   */
  lines(chatId: string): Promise<ReadonlyArray<Line>>;
  /** The texts of the messages not learned yet, as last read. */
  tail(chatId: string): ReadonlyArray<string>;
  /** The hashes of the messages of the selected history, oldest first, as last read. */
  hashes(chatId: string): ReadonlyArray<string>;
  status(chatId: string): LearnStatus;
  onChange(listener: () => void): () => void;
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
  /** A batch was committed, or the room's chain started again from an earlier checkpoint. */
  committed(chatId: string): void;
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

const OFF: LearnStatus = { state: 'off', through: 0, waiting: 0, requests: 0, note: '', run: null };

/** What a caller wants of a room's worker: a wake's whole batches, or everything that waits. */
type Demand = 'wake' | 'everything';

/** What the player's own run committed and whether the player stopped it. Every `all` that asks while it goes on shares it. */
interface ManualRun {
  batches: number;
  stored: number;
  stopped: boolean;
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
  tail: ReadonlyArray<string>;
  /** How many requests in a row gave nothing usable. It outlasts workers: only the player's run or a commit clears it. */
  failures: number;
  /** The wake the player's edits and deletions wait for, and who awaits it. */
  settling: { cancel: () => void; waiters: Array<() => void> } | null;
  status: LearnStatus;
}

const workOf = (held: Room): Work | null => ('work' in held.execution ? held.execution.work : null);
const stateOf = (held: Room): Execution['state'] => held.execution.state;

const sizeOf = (lines: ReadonlyArray<Line>) =>
  lines.reduce((sum, line) => sum + Array.from(line.text).length, 0);

export function createLearner(deps: LearnerDeps): Learner {
  const rooms = new Map<string, Room>();
  const listeners = new Set<() => void>();

  function room(chatId: string): Room {
    let held = rooms.get(chatId);
    if (!held) {
      held = {
        execution: { state: 'idle' },
        messages: null,
        changes: new Map(),
        lines: null,
        deleted: new Set(),
        tail: [],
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
    held.status = { ...held.status, note: '', ...status, run };
    listeners.forEach((listener) => listener());
  }

  let hold: BackgroundHold | null = null;
  /** The chat whose page a tap on the notification opens. */
  let linked: string | null = null;
  const names = new Map<string, string>();

  function notice(): void {
    const { notice: platform } = deps;
    if (!platform) {
      return;
    }
    const shown = [...rooms].flatMap(([chatId, held]) => {
      const work = workOf(held);
      return work && (work.manual || work.progress)
        ? [{ chatId, learned: work.progress?.learned ?? 0, total: work.progress?.total ?? 0 }]
        : [];
    });
    if (!shown.length) {
      hold?.release();
      hold = linked = null;
      return;
    }
    hold ??= platform.keepRunning(NOTICE_TITLE);
    const [first] = shown;
    if (!names.has(first.chatId)) {
      names.set(first.chatId, '');
      void platform.title(first.chatId).then((name) => {
        names.set(first.chatId, name);
        notice();
      });
    }
    if (linked !== first.chatId) {
      linked = first.chatId;
      const current = hold;
      void platform.link(first.chatId).then((url) => {
        if (url && hold === current && linked === first.chatId) {
          current.link(url);
        }
      });
    }
    const learned = shown.reduce((sum, each) => sum + each.learned, 0);
    const total = shown.reduce((sum, each) => sum + each.total, 0);
    const name = names.get(first.chatId) || '채팅';
    const who = shown.length > 1 ? `${name} 외 ${shown.length - 1}개 채팅` : name;
    hold.progress(
      total ? `${who} · ${learned}/${total}턴` : `${who} · 배울 턴 확인 중`,
      learned,
      total,
    );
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
    let next: RoomHead;
    try {
      next = await deps.facts.forget(
        chatId,
        head,
        kept.map((line) => line.hash),
        { through, inputHash: hash },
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
    deps.committed(chatId);
    return { head: next, covered: { through, hash, checkpoint: next.head, whole: true } };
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
    deps.committed(chatId);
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
    deps.committed(chatId);
  }

  /**
   * One request's work. Resolves to whether the wake goes on: a batch was committed, or the answer
   * could not be used and the batch is asked about once more.
   */
  async function pass(
    chatId: string,
    held: Room,
    work: Work,
    everything: boolean,
  ): Promise<boolean> {
    const { ai, history, facts } = deps;
    const ours = () => deps.uses(chatId);
    const choice = deps.choice(chatId);
    if (!ours() || !choice || !ai || !history) {
      if (ours() && history) {
        await link(chatId, held, history, ours);
      }
      report(held, { state: 'off' });
      return false;
    }
    const stopped = () => stateOf(held) === 'stopping';
    const closed = () => stateOf(held) === 'closed';
    const dropped = () => stopped() || closed() || !ours();
    if (held.failures >= FAILURES || stopped()) {
      return false;
    }
    await deps.ready;
    await ai.ready;
    if (!ai.connections().some((credential) => credential.id === choice.credential)) {
      report(held, { state: 'paused', note: '고른 AI 연결이 없습니다.' });
      return false;
    }
    const lines = await read(chatId, held, history);
    if (closed()) {
      return false;
    }
    const reconciled = await reconcile(chatId, held, lines);
    if (reconciled) {
      held.lines = lines;
    }
    if (!reconciled || closed() || !ours()) {
      report(held, { state: 'idle' });
      return false;
    }
    const { head, covered } = reconciled;
    const turns = completedTurns(lines.slice(covered.through));
    held.tail = lines.slice(covered.through).map((line) => line.text);
    const waiting = everything
      ? turns.slice(0, Math.max(0, turns.length - choice.holdBack))
      : choice.auto
        ? turns.filter((turn) => turn.settled)
        : [];
    const size = everything ? BATCH_TURNS : choice.turns;
    if (waiting.length < (everything ? 1 : size)) {
      report(held, { state: 'idle', through: covered.through, waiting: turns.length });
      return false;
    }
    const taken = waiting.slice(0, size);
    while (taken.length > 1 && sizeOf(taken.flatMap((turn) => turn.lines)) > INPUT_LIMIT) {
      taken.pop();
    }
    const batch = taken.flatMap((turn) => turn.lines);
    if (sizeOf(batch) > INPUT_LIMIT) {
      report(held, {
        state: 'blocked',
        through: covered.through,
        waiting: turns.length,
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
    const claim = {
      ticket: newId(),
      batchKey: hashText(
        [
          head.head,
          head.historyRev,
          CONTRACT,
          choice.credential,
          choice.model,
          ...(agent ? ['agent'] : []),
          ...batch.map((line) => line.hash),
        ].join('\n'),
      ),
    };
    await facts.begin(chatId, through, claim.ticket, claim.batchKey);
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
    report(held, {
      state: 'working',
      through: covered.through,
      waiting: turns.length,
      requests: held.status.requests + 1,
    });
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
    const asked = {
      credential: choice.credential,
      ...(choice.model ? { model: choice.model } : null),
      reasoning: choice.reasoning,
      reasoningBudget: choice.reasoningBudget,
      signal,
      feature: featureRef('learn'),
    };
    const draft: Draft = {};
    const ran = agent
      ? await agent(prompt, {
          ...asked,
          tools: learningTools(
            batch,
            known,
            ranked,
            draft,
            newId,
            rank && (async (rows, texts) => (await rank(rows, texts, signal)) ?? []),
            {
              lines: async () => lines.slice(0, covered.through),
              cited: (revisions) => facts.cited(revisions, head.head),
            },
          ),
        })
      : null;
    const answer =
      ran ??
      (await ai.generate(prompt, {
        ...asked,
        responseMimeType: 'application/json',
        scope: `hyperthymesia:${chatId}:${head.historyRev}`,
      }));
    if (stateOf(held) === 'requesting') {
      held.execution = { state: 'preparing', work };
    }
    if (signal.aborted || !ours() || closed()) {
      if (stopped()) {
        report(held, { state: 'idle' });
      }
      return false;
    }
    for (const usage of answer.usage) {
      deps.log(
        `Learning request for chat ${chatId}: ${usage.model} ${usage.inTok} in, ${usage.outTok} out`,
      );
    }
    if (!answer.ok) {
      return failed(answer.error.message);
    }
    if (ran?.ok) {
      deps.log(
        `Learning run for chat ${chatId}: ${ran.value.steps} requests, ${ran.value.toolCalls} tool calls`,
      );
    }
    const reading = agent
      ? draft.reading || { error: 'The model handed in no answer' }
      : readAnswer(answer.value.text, batch, known, newId, ranked);
    if ('error' in reading) {
      return failed(reading.error, !agent);
    }
    reading.unmatched.forEach((why) => deps.log(`Stored as new in chat ${chatId}: ${why}`));
    const now = deps.choice(chatId);
    if (
      !now ||
      now.credential !== choice.credential ||
      now.model !== choice.model ||
      now.agent !== choice.agent
    ) {
      return false;
    }
    const again = await read(chatId, held, history);
    if (
      batch.some((line) => again[line.pos - 1]?.hash !== line.hash) ||
      !coverage(again, await facts.learned(chatId)).whole
    ) {
      report(held, { state: 'idle' });
      return false;
    }
    if (dropped()) {
      report(held, { state: 'idle' });
      return false;
    }
    try {
      await facts.commit(chatId, head, claim, {
        through,
        inputHash: chainHash(covered.hash, batch),
        changes: reading.changes,
        confirmations: reading.confirmations,
        manual: everything,
        summary: reading.summary,
      });
    } catch (error) {
      if (isStaleHead(error)) {
        return failed('the room changed while the model answered');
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
    held.tail = again.slice(through).map((line) => line.text);
    report(held, { state: 'idle', through, waiting: turns.length - taken.length });
    deps.committed(chatId);
    return true;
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
    while (work.queued && stateOf(held) !== 'closed') {
      const everything = work.queued === 'everything';
      work.queued = null;
      held.execution = { state: 'preparing', work };
      while ((await pass(chatId, held, work, everything)) && stateOf(held) !== 'closed') {
        // The pass committed a batch or asks about it once more.
      }
    }
  }

  /**
   * Asks the room's worker for `wanted`, starting one when the room is idle, and for the player's
   * run when `manual` is given. Resolves once the worker has let go of the room.
   */
  function demand(chatId: string, wanted: Demand, manual: ManualRun | null): Promise<void> {
    const held = room(chatId);
    const going = workOf(held);
    const work = going ?? { done: Promise.resolve(), queued: null, manual: null, progress: null };
    work.queued = work.queued === 'everything' ? work.queued : wanted;
    if (!going) {
      held.execution = { state: 'preparing', work };
    }
    if (manual) {
      work.manual = manual;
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
    tail: (chatId) => rooms.get(chatId)?.tail || [],
    hashes: (chatId) => rooms.get(chatId)?.lines?.map((line) => line.hash) || [],
    status: (chatId) => rooms.get(chatId)?.status || OFF,
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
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

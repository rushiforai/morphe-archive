// Holds the message Crack is about to send until its plan is ready. Both chat products send with
// Socket.IO: socket.emit("send", { chatId, message, prevMessageId, ... }, ack). A message whose plan
// needs no waiting goes out in the same call, as Crack made it. Any other is held and goes out
// once, with the planned text in place of the typed one and everything else as Crack passed it.
// A plan is confirmed in the call that sends it, so what a chat switched off while its message was
// held does not go out with it.
// Messages of one chat leave in the order they were typed; chats do not wait for each other.
// Every other event passes through.
//
// A message is in one phase at a time, and only `leave` and `over` move it on:
//
//   held --leave--> out --over--> over
//
// - held: its plan is not ready, or a message typed before it in its chat has not left.
// - out: it left, once, as planned or as typed, and Crack has not said what became of it.
// - over: Crack stored it or refused it, or said nothing of it while more messages of its chat
//   left after it than are waited for at once (`AWAITED`).
//
// Crack's server answers a stored message with "userMessageCreated" and the message's ID. That
// event is matched by its text to a message of the chat that is out, the newest when several read
// the same: an earlier one is most likely one Crack never stored, which the player sent again.
// Whether Crack stores a chat's messages in the order they went out is not known, so a message
// stays out, and can be matched, when one that left after it is stored first. What the message
// holds is then recorded (messages.ts), and each of its blocks is told once that it is stored. The
// server also sends "characterMessageGenerating" with each piece of the reply and
// "characterMessageGenerated" when the reply is written, which is when blocks leave their messages.
// These three events come in any order, and messages.ts keeps track of them for each message.
// "storyEventEntered" says that a story event's scene was added after the newest reply.
//
// A story chat's reroll is socket.emit("reroll", { chatId, ... }, ack), and a pull of the list or
// ▶ on an empty input is socket.emit("autoPlay", { chatId, ... }, ack). Neither names a message.
// Each is held while the message it answers is written for it, and its ack says whether Crack took
// it.
//
// Other plugins do not hook the socket themselves: what happens on it is told to the listeners of
// `onEvent`, each time after the records here are up to date, so a listener and a block's `stored`
// never race.
//
// The hooks themselves are running, draining, or stopped. When the plugin stops, the messages still
// held go out at once, as typed and in the order typed. While one that went out with blocks is not
// stored yet, the hooks drain: stored messages are still matched, for a while, so what it holds is
// recorded and taken out after the next start, and nothing else is followed. Then, or at once when
// there is none, they are stopped and follow nothing.
//
// The socket cannot ask the player anything. A message a problem holds goes out as typed, with a
// warning: the composer is where a held message stays in the input.
import type { ChatEvent, Draft, Room } from './api.ts';
import type { Plan } from './coordinator.ts';
import type { Exchange, Messages } from './messages.ts';
import { errorMessage, isFunction, isRecord } from '../../lib/util.ts';

type Emit = (...args: Array<unknown>) => unknown;

export interface SocketDeps {
  send(draft: Draft): Plan | Promise<Plan>;
  /** The plan as it may leave now. Must not throw. */
  confirm(plan: Plan): Plan;
  messages: Pick<
    Messages,
    | 'sending'
    | 'refused'
    | 'turn'
    | 'stored'
    | 'chunk'
    | 'replied'
    | 'entered'
    | 'reroll'
    | 'rerolled'
  >;
  warn(message: string): void;
}

export interface SocketHooks {
  /**
   * The replacement for Socket.prototype.emit, in the shape palace.patcher.instead takes: `this` is
   * the socket, `emit` continues to the real function.
   */
  emit: (this: unknown, args: Array<unknown>, emit: Emit) => unknown;
  /** What to call with the arguments of Socket.prototype.emitEvent, an event from the server, on the socket. */
  received: (this: unknown, args: Array<unknown>) => void;
  /** Calls back with what happens in the chats on the socket. Returns the undo. */
  onEvent: (listener: (event: ChatEvent) => void) => () => void;
  /** Keeps what writes on in the room from going out until the promise settles. */
  hold: (room: Room, until: Promise<unknown>) => void;
  /**
   * Sends the held messages as typed and holds no more. Calls `done` once `received` has nothing
   * left to match: at once, when every message that went out with blocks is stored, or after
   * `RECEIPT_MS`.
   */
  stop: (done: () => void) => void;
}

const MESSAGE_STORED = 'userMessageCreated';
const REPLY_PIECE = 'characterMessageGenerating';
const REPLY_FINISHED = 'characterMessageGenerated';
const EVENT_ENTERED = 'storyEventEntered';
/** The events of Crack's that ask its server to write on in a chat, each with the chat's ID. */
const WRITES_ON: ReadonlySet<unknown> = new Set([
  'send',
  'reroll',
  'autoPlay',
  'continue',
  'generateEpilogue',
  'enterStoryEvent',
]);
/** How many messages of one chat wait for their stored message at most. One Crack never answered gets none. */
const AWAITED = 4;
/** How long a stopped plugin still waits for the stored messages of what went out with blocks. */
export const RECEIPT_MS = 30_000;

/** The blocks a message went out with. */
interface Attempt {
  composition: NonNullable<Plan['composition']>;
  cleanup: Plan['cleanup'];
}

/** A message of the player's, from the call that sends it. */
interface Send {
  room: Room;
  original: string;
  /** Sends the message with `text` in place of what the player typed. */
  go(text: string): unknown;
  phase:
    | { at: 'held' }
    | {
        at: 'out';
        text: string;
        attempt: Attempt | undefined;
        /** Undefined when the record could not take note of the message. */
        exchange: Exchange | undefined;
      }
    | { at: 'over' };
}
type Out = Extract<Send['phase'], { at: 'out' }>;

/** Whether the hooks hold and follow messages, only wait for stored ones, or do nothing more. */
type Life =
  | { at: 'running' }
  | { at: 'draining'; timer: ReturnType<typeof setTimeout>; done: () => void }
  | { at: 'stopped' };

/** The arguments after an event's payload, with its ack, if any, also telling `answered` whether the server took the event. */
function withAnswer(rest: Array<unknown>, answered: (accepted: boolean) => void): Array<unknown> {
  const ack = rest.findIndex((each) => typeof each === 'function');
  const answer = rest[ack];
  if (!isFunction(answer)) {
    return rest;
  }
  const wrapped = rest.slice();
  wrapped[ack] = function (this: unknown, ...results: Array<unknown>) {
    const [result] = results;
    answered(isRecord(result) && result.result === 'success');
    return answer.apply(this, results);
  };
  return wrapped;
}

/** The chat a socket serves. Character chats use their own namespace; episode chats use "/v3/chats". */
const kindOf = (socket: unknown): Room['kind'] =>
  isRecord(socket) && typeof socket.nsp === 'string' && /character/i.test(socket.nsp)
    ? 'character'
    : 'episode';

export function createSocketHooks(deps: SocketDeps): SocketHooks {
  /** For each chat with held messages, what resolves when the last of them has gone out. */
  const leaving = new Map<string, Promise<void>>();
  /** For each chat a plugin holds, what resolves once it no longer does. */
  const holds = new Map<string, Promise<unknown>>();
  /** The held messages, in the order typed. */
  const held = new Set<Send>();
  /** For each chat, its messages that are out, in the order they left. */
  const out = new Map<string, Array<Send & { phase: Out }>>();
  /** The chat each socket entered. A character chat's events do not all name their chat. */
  const entered = new WeakMap<object, string>();
  const listeners = new Set<(event: ChatEvent) => void>();
  let life: Life = { at: 'running' };
  const publish = (event: ChatEvent) => {
    if (life.at !== 'running') {
      return;
    }
    listeners.forEach((listener) => {
      try {
        listener(event);
      } catch (error) {
        deps.warn(`A plugin could not follow a chat's ${event.kind}: ${errorMessage(error)}`);
      }
    });
  };

  const guarded = <T>(what: string, run: () => T): T | undefined => {
    try {
      return run();
    } catch (error) {
      deps.warn(`Following ${what} failed: ${errorMessage(error)}`);
      return undefined;
    }
  };

  /** held → out: the message leaves with the plan's text, or as typed without one. Nothing leaves twice. */
  function leave(send: Send, made: Plan | null): unknown {
    if (send.phase.at !== 'held') {
      return undefined;
    }
    held.delete(send);
    const plan = made && deps.confirm(made);
    if (plan && !plan.composition) {
      const plugins = [...new Set(plan.problems.map((problem) => problem.pluginId))].join(', ');
      deps.warn(`Sending the message as typed: what was picked cannot go with it (${plugins})`);
    }
    const composition = plan?.composition;
    const phase: Out = {
      at: 'out',
      text: composition?.text ?? send.original,
      attempt:
        plan && composition?.blocks.length ? { composition, cleanup: plan.cleanup } : undefined,
      exchange: guarded('a message going out', () => deps.messages.sending(send.room)),
    };
    const { chatId } = send.room;
    const waiting = out.get(chatId) ?? [];
    out.set(chatId, waiting);
    waiting.push(Object.assign(send, { phase }));
    if (waiting.length > AWAITED) {
      over(waiting[0], 'unanswered');
    }
    return send.go(phase.text);
  }

  /** out → over. Unless Crack stored the message, its reply is followed no more either. */
  function over(send: Send, how: 'stored' | 'refused' | 'unanswered'): void {
    if (send.phase.at !== 'out') {
      return;
    }
    const { exchange } = send.phase;
    const { chatId } = send.room;
    const waiting = (out.get(chatId) ?? []).filter((each) => each !== send);
    if (waiting.length) {
      out.set(chatId, waiting);
    } else {
      out.delete(chatId);
    }
    send.phase = { at: 'over' };
    if (how !== 'stored' && exchange) {
      guarded('a message Crack did not store', () => deps.messages.refused(exchange));
    }
  }

  const blocksOut = () =>
    [...out.values()].some((waiting) => waiting.some((send) => send.phase.attempt));

  /** draining → stopped. */
  function drained(): void {
    if (life.at !== 'draining') {
      return;
    }
    const { timer, done } = life;
    life = { at: 'stopped' };
    clearTimeout(timer);
    out.clear();
    done();
  }

  function received(this: unknown, args: Array<unknown>): void {
    const [event, payload] = args;
    if (
      (event !== MESSAGE_STORED &&
        event !== REPLY_PIECE &&
        event !== REPLY_FINISHED &&
        event !== EVENT_ENTERED) ||
      life.at === 'stopped' ||
      (life.at === 'draining' && event !== MESSAGE_STORED) ||
      !isRecord(payload) ||
      !isRecord(payload.data)
    ) {
      return;
    }
    const { _id: messageId, content, chatId: named, chunk } = payload.data;
    const chatId =
      typeof named === 'string' && named ? named : isRecord(this) ? entered.get(this) : undefined;
    if (chatId === undefined) {
      return;
    }
    const room: Room = { chatId, kind: kindOf(this) };
    if (event === REPLY_PIECE) {
      if (typeof chunk === 'string' && chunk.trim()) {
        guarded('a piece of a reply', () => deps.messages.chunk(room));
      }
      return;
    }
    if (event === EVENT_ENTERED) {
      return publish({ kind: 'staged', room });
    }
    if (event === REPLY_FINISHED) {
      guarded('a reply', () => deps.messages.replied(room));
      const ok = payload.result == null || payload.result === 'success';
      return publish({ kind: 'replied', room, ok, data: payload.data });
    }
    if (typeof messageId !== 'string' || typeof content !== 'string') {
      return;
    }
    guarded('a stored message', () => deps.messages.turn(room, messageId));
    recorded(room, messageId, content);
    publish({ kind: 'stored', room, messageId, content });
    if (!blocksOut()) {
      drained();
    }
  }

  /** Takes the stored message for the chat's newest one that is out with its text, whatever else of the chat is out, and tells each of its blocks. */
  function recorded(room: Room, messageId: string, content: string): void {
    const waiting = out.get(room.chatId) ?? [];
    // Crack's server trims the message it stores.
    const at = waiting.map((each) => each.phase.text.trim()).lastIndexOf(content.trim());
    if (at < 0) {
      return;
    }
    const send = waiting[at];
    const { attempt, exchange } = send.phase;
    over(send, 'stored');
    if (exchange) {
      guarded('a stored message', () =>
        deps.messages.stored(
          exchange,
          messageId,
          content,
          attempt && { original: send.original, ...attempt },
        ),
      );
    }
    for (const placed of attempt?.composition.blocks ?? []) {
      try {
        placed.block.stored?.({ kind: 'send', messageId });
      } catch (error) {
        deps.warn(`${placed.id} could not take note of its stored block: ${errorMessage(error)}`);
      }
    }
  }

  function emit(this: unknown, args: Array<unknown>, emit: Emit): unknown {
    const [event, payload] = args;
    if (life.at === 'running' && WRITES_ON.has(event) && isRecord(payload)) {
      const { chatId } = payload;
      if (typeof chatId === 'string' && chatId) {
        publish({ kind: 'leaving', room: { chatId, kind: kindOf(this) } });
        const holding = holds.get(chatId);
        if (holding) {
          void holding
            .then(() => goOut.call(this, args, emit))
            .catch((error: unknown) =>
              deps.warn(`Sending a held ${String(event)} failed: ${errorMessage(error)}`),
            );
          // emit returns the socket.
          return this;
        }
      }
    }
    return goOut.call(this, args, emit);
  }

  function goOut(this: unknown, args: Array<unknown>, emit: Emit): unknown {
    if (life.at !== 'running') {
      return emit(...args);
    }
    const [event, payload] = args;
    if (event === 'enter' && isRecord(payload) && isRecord(this)) {
      const entering = payload.chatId;
      if (typeof entering === 'string' && entering) {
        entered.set(this, entering);
        const room: Room = { chatId: entering, kind: kindOf(this) };
        guarded('a chat being entered', () => deps.messages.entered(room));
        publish({ kind: 'entered', room });
      }
    }
    if ((event === 'reroll' || event === 'autoPlay') && isRecord(payload)) {
      const answered = payload.chatId;
      if (typeof answered !== 'string' || !answered) {
        return emit(...args);
      }
      const room: Room = { chatId: answered, kind: kindOf(this) };
      publish({ kind: 'reroll', room, by: event });
      const holding = deps.messages.reroll(room, event);
      const rest = withAnswer(args.slice(2), (accepted) => {
        guarded(`the answer to a ${event}`, () => deps.messages.rerolled(room, accepted));
        publish({ kind: 'rerolled', room, by: event, accepted });
      });
      if (!holding) {
        return emit(event, payload, ...rest);
      }
      void holding
        .then(() => emit(event, payload, ...rest))
        .catch((error: unknown) => deps.warn(`Sending a ${event} failed: ${errorMessage(error)}`));
      // emit returns the socket.
      return this;
    }
    if (event !== 'send' || !isRecord(payload)) {
      return emit(...args);
    }
    const { chatId, message: original, prevMessageId } = payload;
    if (typeof chatId !== 'string' || !chatId || typeof original !== 'string' || !original) {
      return emit(...args);
    }

    const room: Room = { chatId, kind: kindOf(this) };
    const rest = withAnswer(args.slice(2), (accepted) => {
      if (!accepted) {
        over(send, 'refused');
        publish({ kind: 'refused', room });
      }
    });
    const send: Send = {
      room,
      original,
      go: (text) =>
        emit(event, text === original ? payload : { ...payload, message: text }, ...rest),
      phase: { at: 'held' },
    };

    let planned: Plan | Promise<Plan> | null = null;
    try {
      planned = deps.send({
        kind: 'send',
        room,
        original,
        prevMessageId:
          typeof prevMessageId === 'string' && prevMessageId ? prevMessageId : undefined,
      });
    } catch (error) {
      deps.warn(`Planning the message failed, sending it as typed: ${errorMessage(error)}`);
    }
    const earlier = leaving.get(chatId);
    if (!earlier && !(planned instanceof Promise)) {
      return leave(send, planned);
    }

    held.add(send);
    const gone: Promise<void> = (earlier ?? Promise.resolve())
      .then(() => planned)
      .catch((error: unknown) => {
        deps.warn(`Planning the message failed, sending it as typed: ${errorMessage(error)}`);
        return null;
      })
      .then((made) => void leave(send, made))
      .catch((error: unknown) => deps.warn(`Sending the message failed: ${errorMessage(error)}`))
      .then(() => {
        if (leaving.get(chatId) === gone) {
          leaving.delete(chatId);
        }
      });
    leaving.set(chatId, gone);
    // emit returns the socket.
    return this;
  }

  return {
    emit,
    received,
    onEvent(listener) {
      listeners.add(listener);
      return () => void listeners.delete(listener);
    },
    hold({ chatId }, until) {
      const release = () => {
        if (holds.get(chatId) === held) {
          holds.delete(chatId);
        }
      };
      const earlier = holds.get(chatId) ?? Promise.resolve();
      const held: Promise<unknown> = earlier.then(() => until).then(release, release);
      holds.set(chatId, held);
    },
    stop(done) {
      if (life.at !== 'running') {
        return;
      }
      life = { at: 'draining', timer: setTimeout(drained, RECEIPT_MS), done };
      for (const send of held) {
        try {
          leave(send, null);
        } catch (error) {
          deps.warn(`Sending the message failed: ${errorMessage(error)}`);
        }
      }
      if (!blocksOut()) {
        drained();
      }
    },
  };
}

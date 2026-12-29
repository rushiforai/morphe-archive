// Holds the message Crack is about to send until its plan is ready. Both chat products send with
// Socket.IO: socket.emit("send", { chatId, message, prevMessageId, ... }, ack). A message whose plan
// needs no waiting goes out in the same call, as Crack made it. Any other is held and goes out
// once, with the planned text in place of the typed one and everything else as Crack passed it.
// A plan is confirmed in the call that sends it, so what a chat switched off while its message was
// held does not go out with it.
// Messages of one chat leave in the order they were typed; chats do not wait for each other. A
// reroll, an autoPlay, or whatever else writes on in the chat waits for the messages held before it.
// Crack's server writes one reply at a time and refuses what comes meanwhile, and of two requests
// that reach it together it may take the later one. So what follows a held message waits until
// the server answered that message.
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
// "generationError" says that a reply failed, or, with status 409, that something was asked for
// while an earlier reply is still written, which goes on. "storyEventEntered" says that a story
// event's scene was added after the newest reply.
//
// The player stops a reply with socket.emit("stop", { chatId }, ack). Of a reply stopped before its
// first piece the server sends nothing more, so the ack is what says that it is over.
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
import type { ChatEvent, Draft, Room, WritesOn } from './api.ts';
import type { Plan } from './coordinator.ts';
import type { Exchange, Messages } from './messages.ts';
import type { StoryMessage } from '../../lib/crack-chat.ts';
import { errorMessage, isFunction } from '../../lib/util.ts';

/** What Crack sends with an event about a chat. Other events name no chat. */
interface Sent {
  chatId?: string;
  message?: string;
  prevMessageId?: string;
}

/** What comes with an event of the server's about a chat. */
interface Received {
  result?: string;
  /** The message the event is about, or a piece of a reply. A character chat's events do not all name their chat. */
  data?: StoryMessage & { chunk?: string };
  error?: { statusCode: number };
}

type EmitArgs = [event: string, payload?: Sent, ...rest: Array<unknown>];
type ReceivedArgs = [event: string, payload?: Received, ...rest: Array<unknown>];
type Emit = (...args: EmitArgs) => unknown;

/** Socket.IO's Socket, as far as the hooks need it. */
interface ClientSocket {
  /** The path of the socket's namespace. */
  nsp: string;
  emit: Emit;
  emitEvent(event: ReceivedArgs): void;
}

/** Socket.IO's client module. */
export interface SocketModule {
  Socket: { prototype: ClientSocket };
}

export interface SocketDeps {
  send(draft: Draft): Plan | Promise<Plan>;
  /** The plan as it may leave now. Must not throw. */
  confirm(plan: Plan): Plan;
  messages: Messages;
  warn(message: string): void;
}

export interface SocketHooks {
  /**
   * The replacement for Socket.prototype.emit, in the shape palace.patcher.instead takes: `this` is
   * the socket, `emit` continues to the real function.
   */
  emit: (this: ClientSocket, args: EmitArgs, emit: Emit) => unknown;
  /** What to call with the arguments of Socket.prototype.emitEvent, an event from the server, on the socket. */
  received: (this: ClientSocket, args: ReceivedArgs) => void;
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
const REPLY_FAILED = 'generationError';
const EVENT_ENTERED = 'storyEventEntered';
/** The events of Crack's that ask its server to write on in a chat, each with the chat's ID. */
const WRITES_ON: ReadonlySet<string> = new Set<WritesOn>([
  'send',
  'reroll',
  'autoPlay',
  'continue',
  'generateEpilogue',
  'enterStoryEvent',
]);
const writesOn = (event: string): event is WritesOn => WRITES_ON.has(event);
/** How many messages of one chat wait for their stored message at most. One Crack never answered gets none. */
const AWAITED = 4;
/** How long what follows a held message waits at most for the server's answer to it. */
export const ANSWER_MS = 5000;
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
  /** Lets what waits for the server's answer to the message go out. */
  answered(): void;
  phase:
    | { at: 'held' }
    | {
        at: 'out';
        text: string;
        attempt: Attempt | undefined;
        /** The blocks the reply before the message holds for it. */
        onReply: Plan['onReply'];
        exchange: Exchange;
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
  wrapped[ack] = function (this: unknown, ...results: [{ result: string }?]) {
    answered(results[0]?.result === 'success');
    return answer.apply(this, results);
  };
  return wrapped;
}

/** The chat a socket serves. Character chats use their own namespace; episode chats use "/v3/chats". */
const kindOf = (socket: ClientSocket): Room['kind'] =>
  /character/i.test(socket.nsp) ? 'character' : 'episode';

export function createSocketHooks(deps: SocketDeps): SocketHooks {
  /** For each chat with held messages, what resolves when the server has answered the last of them. */
  const leaving = new Map<string, Promise<void>>();
  /** For each chat a plugin holds, what resolves once it no longer does. */
  const holds = new Map<string, Promise<unknown>>();
  /** The held messages, in the order typed. */
  const held = new Set<Send>();
  /** For each chat, its messages that are out, in the order they left. */
  const out = new Map<string, Array<Send & { phase: Out }>>();
  /** The chat each socket entered. A character chat's events do not all name their chat. */
  const entered = new WeakMap<ClientSocket, string>();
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

  const guarded = (what: string, run: () => void): void => {
    try {
      run();
    } catch (error) {
      deps.warn(`Following ${what} failed: ${errorMessage(error)}`);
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
      onReply: plan?.onReply ?? [],
      exchange: deps.messages.sending(send.room),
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
    send.answered();
    if (how !== 'stored') {
      guarded('a message Crack did not store', () => deps.messages.refused(exchange));
    }
  }

  const blocksOut = () =>
    [...out.values()].some((waiting) =>
      waiting.some(({ phase }) => phase.attempt || phase.onReply.length),
    );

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

  function received(this: ClientSocket, [event, payload]: ReceivedArgs): void {
    if (
      (event !== MESSAGE_STORED &&
        event !== REPLY_PIECE &&
        event !== REPLY_FINISHED &&
        event !== REPLY_FAILED &&
        event !== EVENT_ENTERED) ||
      life.at === 'stopped' ||
      (life.at === 'draining' && event !== MESSAGE_STORED)
    ) {
      return;
    }
    const data = payload?.data;
    const chatId = data?.chatId || entered.get(this);
    if (chatId === undefined) {
      return;
    }
    const room: Room = { chatId, kind: kindOf(this) };
    if (event === REPLY_FAILED) {
      if (payload?.error?.statusCode !== 409) {
        guarded('a failed reply', () => deps.messages.replied(room));
      }
      return;
    }
    // Only a failed reply may come without data.
    if (!data) {
      return;
    }
    if (event === REPLY_PIECE) {
      if (data.chunk?.trim()) {
        guarded('a piece of a reply', () => deps.messages.chunk(room));
      }
      return;
    }
    if (event === EVENT_ENTERED) {
      return publish({ kind: 'staged', room });
    }
    if (event === REPLY_FINISHED) {
      guarded('a reply', () => deps.messages.replied(room));
      const ok = payload.result === undefined || payload.result === 'success';
      return publish({ kind: 'replied', room, ok, data });
    }
    const { _id: messageId, content = '' } = data;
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
    const { attempt, onReply, exchange } = send.phase;
    over(send, 'stored');
    guarded('a stored message', () =>
      deps.messages.stored(
        exchange,
        messageId,
        content,
        attempt && { original: send.original, ...attempt },
      ),
    );
    for (const placed of [...(attempt?.composition.blocks ?? []), ...onReply]) {
      try {
        placed.block.stored?.({ kind: 'send', messageId });
      } catch (error) {
        deps.warn(`${placed.id} could not take note of its stored block: ${errorMessage(error)}`);
      }
    }
  }

  function emit(this: ClientSocket, args: EmitArgs, emit: Emit): unknown {
    const [event, payload] = args;
    if (life.at === 'running' && writesOn(event)) {
      const { chatId, prevMessageId } = payload ?? {};
      if (chatId) {
        publish({
          kind: 'leaving',
          room: { chatId, kind: kindOf(this) },
          by: event,
          ...(prevMessageId ? { prevMessageId } : null),
        });
        // A message finds its own place behind the held ones, once its plan is asked for.
        const inTurn = () => {
          const typed = event === 'send' ? undefined : leaving.get(chatId);
          return typed
            ? typed.then(() => goOut.call(this, args, emit))
            : goOut.call(this, args, emit, !!holding);
        };
        const holding = holds.get(chatId);
        const gone = holding ? holding.then(inTurn) : inTurn();
        if (!(gone instanceof Promise)) {
          return gone;
        }
        gone.catch((error: unknown) =>
          deps.warn(`Sending a held ${event} failed: ${errorMessage(error)}`),
        );
        // emit returns the socket.
        return this;
      }
    }
    return goOut.call(this, args, emit);
  }

  /** `late` says that a plugin held the event, so what came after it may be about to go out too. */
  function goOut(this: ClientSocket, args: EmitArgs, emit: Emit, late = false): unknown {
    if (life.at !== 'running') {
      return emit(...args);
    }
    const [event, payload] = args;
    const chatId = payload?.chatId;
    if (!chatId) {
      return emit(...args);
    }
    const room: Room = { chatId, kind: kindOf(this) };
    if (event === 'enter') {
      entered.set(this, chatId);
      publish({ kind: 'entered', room });
      // Only once Crack let the player in does it tell of a reply that finishes.
      const rest = withAnswer(args.slice(2), (accepted) => {
        if (accepted) {
          guarded('a chat being entered', () => deps.messages.entered(room));
        }
      });
      return emit(event, payload, ...rest);
    }
    if (event === 'stop') {
      const rest = withAnswer(args.slice(2), (accepted) => {
        if (accepted) {
          guarded('a stopped reply', () => deps.messages.stopped(room));
        }
      });
      return emit(event, payload, ...rest);
    }
    if (event === 'reroll' || event === 'autoPlay') {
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
    const { message: original, prevMessageId } = payload;
    if (event !== 'send' || !original) {
      return emit(...args);
    }

    let answered = () => {};
    const answer = new Promise<void>((resolve) => {
      answered = resolve;
    });
    const rest = withAnswer(args.slice(2), (accepted) => {
      answered();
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
      answered,
      phase: { at: 'held' },
    };

    let planned: Plan | Promise<Plan> | null = null;
    try {
      planned = deps.send({
        kind: 'send',
        room,
        original,
        prevMessageId: prevMessageId || undefined,
      });
    } catch (error) {
      deps.warn(`Planning the message failed, sending it as typed: ${errorMessage(error)}`);
    }
    if (!rest.some(isFunction)) {
      answered();
    }
    const earlier = leaving.get(chatId);
    if (!earlier && !late && !(planned instanceof Promise)) {
      return leave(send, planned);
    }

    held.add(send);
    const gone: Promise<void> = (earlier ?? Promise.resolve())
      .then(() => planned)
      .catch((error: unknown) => {
        deps.warn(`Planning the message failed, sending it as typed: ${errorMessage(error)}`);
        return null;
      })
      .then((made) => {
        leave(send, made);
        const timer = setTimeout(answered, ANSWER_MS);
        return answer.then(() => clearTimeout(timer));
      })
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

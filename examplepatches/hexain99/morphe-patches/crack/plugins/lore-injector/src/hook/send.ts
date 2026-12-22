// Intercepts the message Crack is about to send. Both chat products send with Socket.IO:
// socket.emit("send", { chatId, message, prevMessageId, ... }, ack). The hook holds that emit,
// lets the injector rewrite the message, then emits; if the injector fails it emits the original.
//
// It also listens for the event that ends a reply. Both products receive
// "characterMessageGenerated" with the finished message when the story or character has written
// it, after a send, a reroll, or a continue alike (Crack 2.2.12, modules 7986 and 7003).
import type { Inject } from '../lore/inject.ts';
import { toMessage } from '../platform/crack.ts';
import type { ChatKind, ChatRef, RawChatMessage } from '../types.ts';
import { errorMessage, isRecord } from '../../../lib/util.ts';

type Emit = (...args: unknown[]) => unknown;

/** What Crack sends with an event about a chat. A "send" also has the message. */
interface ChatPayload extends Record<string, unknown> {
  chatId: string;
}

function isChatPayload(value: unknown): value is ChatPayload {
  return isRecord(value) && typeof value.chatId === 'string' && value.chatId !== '';
}

/** The chat a socket serves. Character chats use their own namespace; episode chats use "/v3/chats". */
function chatKindOf(socket: unknown): ChatKind {
  return isRecord(socket) && typeof socket.nsp === 'string' && /character/i.test(socket.nsp)
    ? 'character'
    : 'episode';
}

export interface SendHookDeps {
  inject: Inject;
  /** Called when Crack enters a chat, before any message is sent in it. */
  onEnterChat(chat: ChatRef): void;
  /** Called when the story or character has finished writing a reply. */
  onReply(chat: ChatRef, reply: RawChatMessage): void;
  /** Whether the chat's messages are this plugin's to hold. Without it every chat's are. */
  owns?(chatId: string): boolean;
  warn(message: string): void;
}

const REPLY_FINISHED = 'characterMessageGenerated';

export interface SocketHooks {
  /**
   * The replacement for Socket.prototype.emit, in the shape palace.patcher.instead takes: `this` is
   * the socket, `emit` continues to the real function.
   */
  emit: (this: unknown, args: unknown[], emit: Emit) => unknown;
  /** What to call with the arguments of Socket.prototype.emitEvent, an event from the server, on the socket. */
  received: (this: unknown, args: unknown[]) => void;
}

export function createSocketHooks(deps: SendHookDeps): SocketHooks {
  /** Resolves when every held send has gone out. Sends leave in the order they were typed. */
  let sent: Promise<void> = Promise.resolve();
  /** The chat each socket entered. A character chat's events do not all name their chat. */
  const entered = new WeakMap<object, string>();

  function received(this: unknown, args: unknown[]): void {
    const [event, payload] = args;
    if (event !== REPLY_FINISHED || !isRecord(payload) || !isRecord(payload.data)) return;
    if (payload.result != null && payload.result !== 'success') return;
    try {
      const reply = toMessage(payload.data);
      const chatId =
        typeof payload.data.chatId === 'string' && payload.data.chatId
          ? payload.data.chatId
          : isRecord(this)
            ? entered.get(this)
            : undefined;
      if (reply && chatId) deps.onReply({ chatId, kind: chatKindOf(this) }, reply);
    } catch (error) {
      deps.warn(`Handling a finished reply failed: ${errorMessage(error)}`);
    }
  }

  function emit(this: unknown, args: unknown[], emit: Emit): unknown {
    const [event, payload] = args;
    if (!isChatPayload(payload)) return emit(...args);
    const { chatId, message: original } = payload;
    if (event === 'enter') {
      if (isRecord(this)) entered.set(this, chatId);
      try {
        deps.onEnterChat({ chatId, kind: chatKindOf(this) });
      } catch (error) {
        deps.warn(`Entering chat ${chatId} failed: ${errorMessage(error)}`);
      }
    }
    // A message that already carries an out-of-character note is the user's own instruction: leave it alone.
    if (
      event !== 'send' ||
      typeof original !== 'string' ||
      !original.length ||
      original.includes('OOC:')
    ) {
      return emit(...args);
    }
    // Another plugin's chat: its message goes out now, ahead of any message held here.
    if (deps.owns && !deps.owns(chatId)) return emit(...args);
    const sendOriginal = () => emit(...args);
    let injected: Promise<string>;
    try {
      const prevMessageId =
        typeof payload.prevMessageId === 'string' && payload.prevMessageId
          ? payload.prevMessageId
          : undefined;
      injected = deps.inject({ chatId, kind: chatKindOf(this) }, original, prevMessageId);
    } catch (error) {
      deps.warn(`Lore injection failed, sending the message as typed: ${errorMessage(error)}`);
      return sendOriginal();
    }
    const ready: Promise<() => void> = injected.then(
      (message) =>
        message === original
          ? sendOriginal
          : () => emit(event, { ...payload, message }, ...args.slice(2)),
      (error) => {
        deps.warn(`Lore injection failed, sending the message as typed: ${errorMessage(error)}`);
        return sendOriginal;
      },
    );
    sent = sent
      .then(() => ready)
      .then((send) => {
        send();
      })
      .catch((error) => deps.warn(`Sending the message failed: ${errorMessage(error)}`));
    // emit returns the socket.
    return this;
  }

  return { emit, received };
}

/** Socket.IO's client module, as far as the hook needs it. */
interface SocketModule {
  /** `emitEvent` passes an event from the server to its listeners. A client without it gets no reply hook. */
  Socket: { prototype: { emit: Emit; emitEvent?: unknown } };
}

function isSocketModule(exports: unknown): exports is SocketModule {
  // socket.io-client exports its io function, with io, Manager, and Socket on it.
  if (typeof exports !== 'function' && !isRecord(exports)) return false;
  const Socket: unknown = Reflect.get(exports, 'Socket');
  if (typeof Socket !== 'function') return false;
  const prototype: unknown = Socket.prototype;
  return isRecord(prototype) && typeof prototype.emit === 'function';
}

/** Hooks Crack's Socket.IO client, now when its module has loaded or else when it loads. Returns the undo. */
export function installSendHook(deps: SendHookDeps): () => void {
  let unhook: (() => void) | null = null;
  const stopWaiting = palace.modules.getModules(
    palace.modules.withProps('io', 'Manager', 'Socket'),
    (exports) => {
      if (unhook || !isSocketModule(exports)) return;
      const hooks = createSocketHooks(deps);
      const prototype = exports.Socket.prototype;
      const unhookEmit = palace.patcher.instead(prototype, 'emit', hooks.emit);
      let unhookReceived = () => {};
      if (typeof prototype.emitEvent === 'function') {
        unhookReceived = palace.patcher.before(prototype, 'emitEvent', function (args) {
          // emitEvent takes one list: the event's name and what came with it.
          if (Array.isArray(args[0])) hooks.received.call(this, args[0]);
        });
      } else {
        deps.warn('This Socket.IO client has no emitEvent, so finished replies are not noticed');
      }
      unhook = () => {
        unhookEmit();
        unhookReceived();
      };
    },
  );
  return () => {
    stopWaiting();
    if (unhook) unhook();
  };
}

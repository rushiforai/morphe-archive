// Watches Crack's chat socket, and may replace the text of a message going out. Both chat products
// send with Socket.IO, socket.emit("send", { chatId, message }, ack), where the server answers ack
// with { result: "success" } or refuses the message. It then sends "userMessageCreated" with the
// stored message, "characterMessageGenerating" with each piece of the reply, and
// "characterMessageGenerated" when the reply is written, whose data says with isSummaryCreated
// that Crack rewrote its memory of the chat (Crack 2.2.12, module 7986). A story chat's reroll is
// socket.emit("reroll", { chatId, freeChatPassCampaignId, instruction }, ack), answered the same way,
// and is followed by the new reply's pieces; the watcher may hold it until it should go out. A pull
// of the list, or ▶ on an empty input, is socket.emit("autoPlay", { chatId, freeChatPassCampaignId,
// prevMessageId }, ack), which writes the next reply without a new message of the player's: the
// reply to their last message when it has none, as after its reply was deleted. It is held the same way.
import { errorMessage, isRecord } from '../../../lib/util.ts';

export interface SocketWatcher {
  /** A message is going out in the chat. Returns the text to send: the message itself to leave it as typed. */
  onSend(chatId: string, message: string): string;
  /** Crack's server refused the message that went out. */
  onRefused(chatId: string): void;
  /** Crack stored a message the player sent, and echoes it with its ID. */
  onStored(chatId: string, messageId: string, content: string): void;
  /** A reroll is going out in the chat. Returns a promise to hold it until it settles, or null. */
  onReroll(chatId: string): Promise<void> | null;
  /** Crack's server took the reroll, or refused it. */
  onRerolled(chatId: string, accepted: boolean): void;
  /** An autoPlay is going out in the chat. Returns a promise to hold it until it settles, or null. */
  onAutoPlay(chatId: string): Promise<void> | null;
  /** Crack's server took the autoPlay, or refused it. */
  onAutoPlayed(chatId: string, accepted: boolean): void;
  /** A piece of the reply that has text arrived. */
  onChunk(chatId: string): void;
  /** The story finished a reply. `reply` is the stored message, or null when the event does not hold it. */
  onReply(chatId: string, summarized: boolean, reply: { id: string; content: string } | null): void;
  warn(message: string): void;
}

const MESSAGE_STORED = 'userMessageCreated';
const REPLY_PIECE = 'characterMessageGenerating';
const REPLY_FINISHED = 'characterMessageGenerated';

/** Socket.IO's client module, as far as the watcher needs it. */
interface SocketModule {
  Socket: { prototype: { emit: unknown; emitEvent?: unknown } };
}

function isSocketModule(exports: unknown): exports is SocketModule {
  if (typeof exports !== 'function' && !isRecord(exports)) return false;
  const Socket: unknown = Reflect.get(exports, 'Socket');
  if (typeof Socket !== 'function') return false;
  const prototype: unknown = Socket.prototype;
  return isRecord(prototype) && typeof prototype.emit === 'function';
}

type Emit = (...args: unknown[]) => unknown;

/** The arguments after an event's payload, with its ack, if any, also telling `answered` whether the server took it. */
function withAnswer(rest: unknown[], answered: (accepted: boolean) => void): unknown[] {
  const ack = rest.findIndex((each) => typeof each === 'function');
  if (ack < 0) return rest;
  const answer = rest[ack] as (...results: unknown[]) => unknown;
  const wrapped = rest.slice();
  wrapped[ack] = function (this: unknown, ...results: unknown[]) {
    const [result] = results;
    answered(isRecord(result) && result.result === 'success');
    return answer.apply(this, results);
  };
  return wrapped;
}

const chatIdOf = (value: unknown): string | null =>
  isRecord(value) && typeof value.chatId === 'string' && value.chatId ? value.chatId : null;

/** Watches Crack's Socket.IO client, now when its module has loaded or else when it loads. Returns the undo. */
export function watchSocket(watcher: SocketWatcher): () => void {
  /** The chat each socket entered. Not every event names its chat. */
  const entered = new WeakMap<object, string>();
  const guarded = (what: string, run: () => void) => {
    try {
      run();
    } catch (error) {
      watcher.warn(`Watching ${what} failed: ${errorMessage(error)}`);
    }
  };
  let unhook: (() => void) | null = null;
  const stopWaiting = palace.modules.getModules(
    palace.modules.withProps('io', 'Manager', 'Socket'),
    (exports) => {
      if (unhook || !isSocketModule(exports)) return;
      const prototype = exports.Socket.prototype;
      const unhookEmit = palace.patcher.instead(
        prototype,
        'emit',
        function (this: unknown, args: unknown[], emit: Emit) {
          const [event, payload, ...rest] = args;
          const chatId = chatIdOf(payload);
          if (!chatId || !isRecord(payload)) return emit(...args);
          if (event === 'enter' && isRecord(this)) entered.set(this, chatId);
          if (event === 'reroll' || event === 'autoPlay') {
            const what = event === 'reroll' ? 'a reroll' : 'an autoPlay';
            let holding: Promise<void> | null = null;
            try {
              holding = event === 'reroll' ? watcher.onReroll(chatId) : watcher.onAutoPlay(chatId);
            } catch (error) {
              watcher.warn(`Watching ${what} failed: ${errorMessage(error)}`);
            }
            const answered = withAnswer(rest, (accepted) =>
              guarded(`the answer to ${what}`, () =>
                event === 'reroll'
                  ? watcher.onRerolled(chatId, accepted)
                  : watcher.onAutoPlayed(chatId, accepted),
              ),
            );
            if (!holding) return emit(event, payload, ...answered);
            void holding
              .catch((error: unknown) =>
                watcher.warn(`Holding ${what} failed: ${errorMessage(error)}`),
              )
              .then(() => emit(event, payload, ...answered));
            return this;
          }
          const { message } = payload;
          if (event !== 'send' || typeof message !== 'string') return emit(...args);
          let sending = message;
          guarded('a send', () => void (sending = watcher.onSend(chatId, message)));
          const answered = withAnswer(
            rest,
            (accepted) => accepted || guarded('a refused send', () => watcher.onRefused(chatId)),
          );
          return emit(
            event,
            sending === message ? payload : { ...payload, message: sending },
            ...answered,
          );
        },
      );
      let unhookReceived = () => {};
      if (typeof prototype.emitEvent === 'function') {
        unhookReceived = palace.patcher.before(prototype, 'emitEvent', function (args) {
          // emitEvent takes one list: the event's name and what came with it.
          const [event, payload] = Array.isArray(args[0]) ? (args[0] as unknown[]) : [];
          if (
            (event !== MESSAGE_STORED && event !== REPLY_PIECE && event !== REPLY_FINISHED) ||
            !isRecord(payload) ||
            !isRecord(payload.data)
          )
            return;
          const { data } = payload;
          const chatId = chatIdOf(data) || (isRecord(this) ? entered.get(this) : undefined);
          if (!chatId) return;
          if (event === MESSAGE_STORED) {
            const { _id: id, content } = data;
            if (typeof id === 'string' && typeof content === 'string')
              guarded('a stored message', () => watcher.onStored(chatId, id, content));
          } else if (event === REPLY_PIECE) {
            if (typeof data.chunk === 'string' && data.chunk.trim())
              guarded('a piece of a reply', () => watcher.onChunk(chatId));
          } else {
            const { _id: id, content } = data;
            const reply =
              payload.result !== undefined && payload.result !== 'success'
                ? null
                : typeof id === 'string' && typeof content === 'string' && content.trim()
                  ? { id, content }
                  : null;
            guarded('a reply', () =>
              watcher.onReply(chatId, data.isSummaryCreated === true, reply),
            );
          }
        });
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

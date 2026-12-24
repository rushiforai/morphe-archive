// Watches the player's edits and deletions of a story chat's stored messages, the player's own or
// the story's replies. Crack sends an edit with patchChatMessage({ chatId, messageId, message }), a
// PATCH of /v3/chats/<chatId>/messages/<messageId>, and a deletion with deleteChatMessage({ chatId,
// messageId }), a DELETE of the same path. Each resolves once the server stored the change and
// rejects when it refused it. A deletion can take other messages with it, such as those of a story
// event, and then resolves to their IDs as `cascadeDeletedMessageIds` (modules 8076,
// 8089, 8090, 8156, and 8157). This plugin's own edits go to Crack's API client directly and are
// not seen here.
import { errorMessage, isRecord } from '../../../lib/util.ts';

export interface EditWatcher {
  /** Crack stored the text the player edited a message to. */
  onEdited(chatId: string, messageId: string, content: string): void;
  /** Crack deleted a message: the one the player chose to delete, or one its deletion took with it. */
  onDeleted(chatId: string, messageId: string): void;
  warn(message: string): void;
}

/** Crack's requests that change a message, by export name. */
type Requests = Record<string, (params: object) => PromiseLike<unknown>>;

const isThenable = (value: unknown): value is PromiseLike<unknown> =>
  isRecord(value) && typeof value.then === 'function';

/** Calls `stored` with the parameters of a call of `name`, and what the promise it returned resolved to, once it resolves. Returns the undo. */
function watchCall(
  name: string,
  watcher: EditWatcher,
  stored: (params: Record<string, unknown>, answer: unknown) => void,
): () => void {
  let unhook: (() => void) | null = null;
  const stopWaiting = palace.modules.getModules(
    palace.modules.withProps<Requests>(name),
    (exports) => {
      if (unhook || typeof exports[name] !== 'function') {
        return;
      }
      unhook = palace.patcher.after(exports, name, (result, args) => {
        const [params] = args;
        if (!isRecord(params) || !isThenable(result)) {
          return undefined;
        }
        result.then(
          (answer) => {
            try {
              stored(params, answer);
            } catch (error) {
              watcher.warn(`Watching ${name} failed: ${errorMessage(error)}`);
            }
          },
          () => {},
        );
        return undefined;
      });
    },
  );
  return () => {
    stopWaiting();
    if (unhook) {
      unhook();
    }
  };
}

/** Watches patchChatMessage and deleteChatMessage, now when their modules have loaded or else when they load. Returns the undo. */
export function watchEdits(watcher: EditWatcher): () => void {
  const undo = [
    watchCall('patchChatMessage', watcher, ({ chatId, messageId, message }) => {
      if (
        typeof chatId === 'string' &&
        typeof messageId === 'string' &&
        typeof message === 'string'
      ) {
        watcher.onEdited(chatId, messageId, message);
      }
    }),
    watchCall('deleteChatMessage', watcher, ({ chatId, messageId }, answer) => {
      if (typeof chatId !== 'string' || typeof messageId !== 'string') {
        return;
      }
      const cascaded: Array<unknown> =
        isRecord(answer) && Array.isArray(answer.cascadeDeletedMessageIds)
          ? answer.cascadeDeletedMessageIds
          : [];
      for (const id of new Set([messageId, ...cascaded])) {
        if (typeof id === 'string') {
          watcher.onDeleted(chatId, id);
        }
      }
    }),
  ];
  return () => undo.forEach((each) => each());
}

// Watches the player's edits and deletions of a story chat's stored messages, the player's own or
// the story's replies. Crack sends an edit with patchChatMessage({ chatId, messageId, message }), a
// PATCH of /v3/chats/<chatId>/messages/<messageId>, which resolves once the server stored the change
// and rejects when it refused it (modules 8039, 8052, and 8053). This plugin's own edits go to
// Crack's API client directly and are not seen here.
import { watchDeletions } from '../../../lib/crack-chat.ts';
import { watchCrackCall } from '../../../lib/modules.ts';

export interface EditWatcher {
  /** Crack stored the text the player edited a message to. */
  onEdited(chatId: string, messageId: string, content: string): void;
  /** Crack deleted a message: the one the player chose to delete, or one its deletion took with it. */
  onDeleted(chatId: string, messageId: string): void;
  warn(message: string): void;
}

/** Watches patchChatMessage and deleteChatMessage, now when their modules have loaded or else when they load. Returns the undo. */
export function watchEdits(watcher: EditWatcher): () => void {
  const undo = [
    watchCrackCall<{ chatId: string; messageId: string; message: string }, unknown>(
      'patchChatMessage',
      (message) => watcher.warn(message),
      ({ chatId, messageId, message }) => watcher.onEdited(chatId, messageId, message),
    ),
    watchDeletions(
      (message) => watcher.warn(message),
      (chatId, messageId) => watcher.onDeleted(chatId, messageId),
    ),
  ];
  return () => undo.forEach((each) => each());
}

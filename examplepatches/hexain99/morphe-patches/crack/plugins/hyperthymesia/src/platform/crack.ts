// Crack's chat as this plugin reads it, on the reader the lore injector already has for Crack's
// chat API: the newest messages, and Crack's own memory of the chat by kind. Only story chats opt
// in, so every chat read here is an episode chat.
import type { BackgroundHold } from '../../../lib/background.ts';
import type { ChatReader } from '../room/session.ts';
import {
  createCrackChat,
  nativeCrackRequest,
  nativeShowMessage,
} from '../../../lore-injector/src/platform/crack.ts';

/** What an Android notification of chats this plugin works on needs from the app. */
export interface ChatNotice {
  /** Holds the app running, with a notification of that title, until the hold is released. */
  keepRunning(title: string): BackgroundHold;
  /** The chat's name, or '' when it cannot be read. */
  title(chatId: string): Promise<string>;
  /** The link that opens the chat in Crack, or null. */
  link(chatId: string): Promise<string | null>;
}

/** Crack's chat as this plugin writes it: one message edited, on the server and on screen. */
export interface ChatEditor {
  /** Replaces a stored message's text, which starts no reply. Resolves with whether Crack took the edit. */
  edit(
    chatId: string,
    messageId: string,
    text: string,
  ): Promise<{ ok: boolean; status: number; error?: string }>;
  /** Shows a message's new text in the chat on screen. */
  show(messageId: string, content: string): void;
}

export function crackChat(): ChatReader &
  ChatEditor &
  Pick<ReturnType<typeof createCrackChat>, 'title' | 'link'> {
  const chat = createCrackChat(nativeCrackRequest());
  const show = nativeShowMessage();
  return {
    edit(chatId, messageId, text) {
      chat.noteKind(chatId, 'episode');
      return chat.patchMessage(chatId, messageId, text);
    },
    show: (messageId, content) => void show(messageId, content),
    recent(chatId, count) {
      chat.noteKind(chatId, 'episode');
      return chat.fetchLogs(chatId, count);
    },
    memory(chatId) {
      chat.noteKind(chatId, 'episode');
      return chat.memories(chatId);
    },
    title(chatId) {
      chat.noteKind(chatId, 'episode');
      return chat.title(chatId);
    },
    link(chatId) {
      chat.noteKind(chatId, 'episode');
      return chat.link(chatId);
    },
  };
}

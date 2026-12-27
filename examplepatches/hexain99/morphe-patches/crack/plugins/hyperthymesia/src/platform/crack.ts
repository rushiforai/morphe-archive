// Crack's chat as this plugin reads it, on the reader the lore injector already has for Crack's
// chat API: the newest messages, and Crack's own memory of the chat by kind. Only story chats opt
// in, so every chat read here is an episode chat.
import type { BackgroundHold } from '../../../lib/background.ts';
import type { ChatReader } from '../room/session.ts';
import { createCrackChat, nativeCrackRequest } from '../../../lib/crack-chat.ts';

/** What an Android notification of chats this plugin works on needs from the app. */
export interface ChatNotice {
  /** Holds the app running, with a notification of that title, until the hold is released. */
  keepRunning(title: string): BackgroundHold;
  /** The chat's name, or '' when it cannot be read. */
  title(chatId: string): Promise<string>;
  /** The link that opens the chat in Crack, or null. */
  link(chatId: string): Promise<string | null>;
}

export function crackChat(): ChatReader &
  Pick<ReturnType<typeof createCrackChat>, 'title' | 'link' | 'listedName'> {
  const chat = createCrackChat(nativeCrackRequest());
  return {
    ...chat,
    recent: (chatId, count) => chat.fetchLogs(chatId, count),
    memory: (chatId) => chat.memories(chatId),
  };
}

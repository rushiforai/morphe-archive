// The Android notification that shows how far the work on a room is, and keeps the app running until
// it is hidden.
import type { BackgroundHold } from '../../../lib/background.ts';
import type { ChatNotice } from '../platform/crack.ts';

export interface RoomNotice {
  /** Shows the room: `text` of its name, and a bar filled `done` of `total`. A tap opens its chat. */
  show(chatId: string, done: number, total: number, text?: (name: string) => string): void;
  /** Takes the notification away and lets the app sleep again. */
  hide(): void;
}

/** Without `notice` no notification shows. */
export function createRoomNotice(notice: ChatNotice | undefined, title: string): RoomNotice {
  /** What the notification shows, with the hold that keeps the app running. Null while hidden. */
  let showing: { hold: BackgroundHold; chatId: string; again: () => void } | null = null;
  /** The rooms' names, by chat ID: '' until read, and when they cannot be read. */
  const names = new Map<string, string>();

  function show(
    chatId: string,
    done: number,
    total: number,
    text = (name: string) => `${name} · ${done}/${total}`,
  ): void {
    if (!notice) {
      return;
    }
    const hold = showing?.hold ?? notice.keepRunning(title);
    const moved = showing?.chatId !== chatId;
    showing = { hold, chatId, again: () => show(chatId, done, total, text) };
    if (moved) {
      void notice.link(chatId).then((url) => {
        if (url && showing?.hold === hold && showing.chatId === chatId) {
          hold.link(url);
        }
      });
    }
    if (!names.has(chatId)) {
      names.set(chatId, '');
      void notice.title(chatId).then((name) => {
        names.set(chatId, name);
        if (showing?.chatId === chatId) {
          showing.again();
        }
      });
    }
    hold.progress(text(names.get(chatId) || '채팅'), done, total);
  }

  return {
    show,
    hide() {
      showing?.hold.release();
      showing = null;
    },
  };
}
